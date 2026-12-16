// Builds database/erd.drawio from the table list below (kept in step with database/schema.sql).
const fs = require('fs');
const out = process.argv[2];
const W = 330, HEAD = 34, ROW = 24;
// [column, type, key]  key: PK, FK, UQ, PK/FK ...
const T = {
  audit_logs: { x: 0, y: 58, cols: [['id','BIGINT','PK'],['event_type','VARCHAR(50)',''],['entity_type','VARCHAR(50)',''],['entity_id','BIGINT',''],['actor_user_id','BIGINT','FK'],['details','VARCHAR(1000)',''],['created_at','DATETIME','']] },
  otp_codes: { x: 0, y: 600, note: 'Stands alone: a sign-up code is sent before the account exists, so it is linked by email, not a foreign key.',
    cols: [['id','BIGINT','PK'],['email','VARCHAR(255)',''],['code','VARCHAR(6)',''],['type','VARCHAR(10)','CHK'],['expires_at','DATETIME',''],['is_used','BOOLEAN',''],['created_at','DATETIME','']] },
  users: { x: 530, y: 100, cols: [['id','BIGINT','PK'],['full_name','VARCHAR(255)',''],['student_id','VARCHAR(20)','UQ'],['birth_date','DATE',''],['program','VARCHAR(150)',''],['year_level','INTEGER','CHK'],['email','VARCHAR(255)','UQ'],['password','VARCHAR(255)',''],['role','VARCHAR(20)','CHK'],['is_verified','BOOLEAN',''],['is_demo_account','BOOLEAN',''],['organization_id','BIGINT','FK'],['created_at','DATETIME',''],['updated_at','DATETIME','']] },
  applications: { x: 1060, y: 0, hl: true, cols: [['id','BIGINT','PK'],['user_id','BIGINT','FK'],['organization_id','BIGINT','FK'],['contact_number','VARCHAR(20)',''],['reason_for_joining','TEXT',''],['skills','TEXT',''],['previous_experience','TEXT',''],['facebook_link','VARCHAR(500)',''],['status','VARCHAR(20)','CHK'],['submitted_at','DATETIME',''],['reviewed_at','DATETIME',''],['reviewed_by','BIGINT','FK'],['review_notes','VARCHAR(500)','']] },
  organization_officers: { x: 1060, y: 420, cols: [['id','BIGINT','PK'],['user_id','BIGINT','FK'],['organization_id','BIGINT','FK'],['position','VARCHAR(100)',''],['date_elected','DATE',''],['created_at','DATETIME','']] },
  articles: { x: 1060, y: 670, cols: [['id','BIGINT','PK'],['organization_id','BIGINT','FK'],['author_id','BIGINT','FK'],['title','VARCHAR(255)',''],['content','TEXT',''],['category','VARCHAR(20)','CHK'],['image_url','VARCHAR(500)',''],['source_url','VARCHAR(500)',''],['published_at','DATETIME',''],['created_at','DATETIME',''],['updated_at','DATETIME','']] },
  organizations: { x: 1590, y: 420, cols: [['id','BIGINT','PK'],['name','VARCHAR(255)','UQ'],['description','TEXT',''],['category','VARCHAR(20)','CHK'],['logo_url','VARCHAR(500)',''],['created_at','DATETIME',''],['updated_at','DATETIME','']] },
  registration_periods: { x: 2120, y: 200, cols: [['id','BIGINT','PK'],['organization_id','BIGINT','FK'],['start_date','DATETIME',''],['end_date','DATETIME','CHK'],['is_active','BOOLEAN',''],['description','VARCHAR(500)',''],['created_at','DATETIME',''],['updated_at','DATETIME','']] },
  events: { x: 2120, y: 700, cols: [['id','BIGINT','PK'],['organization_id','BIGINT','FK'],['title','VARCHAR(255)',''],['description','TEXT',''],['location','VARCHAR(255)',''],['event_date','DATETIME',''],['created_at','DATETIME','']] },
};
const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
const cells = [];
for (const [name, t] of Object.entries(T)) {
  t.h = HEAD + t.cols.length * ROW;
  const head = t.hl ? '#8a6400' : '#131045';
  cells.push(`<mxCell id="${name}" value="${esc(name)}" style="swimlane;fontStyle=1;childLayout=stackLayout;horizontal=1;startSize=${HEAD};horizontalStack=0;resizeParent=1;collapsible=0;marginBottom=0;fillColor=${head};fontColor=#FFFFFF;strokeColor=${head};fontSize=15;fontFamily=Helvetica;swimlaneFillColor=#FFFFFF;rounded=1;arcSize=4;" vertex="1" parent="1"><mxGeometry x="${t.x}" y="${t.y}" width="${W}" height="${t.h}" as="geometry"/></mxCell>`);
  t.cols.forEach(([c, type, key], i) => {
    const isPk = key.includes('PK'), isFk = key.includes('FK');
    const label = `<table style="width:100%;border-collapse:collapse;font-size:12.5px"><tr><td style="width:38px;font-weight:bold;color:${isPk ? '#8a6400' : isFk ? '#1d4ed8' : '#6b6880'}">${esc(key)}</td><td style="${isPk ? 'font-weight:bold;text-decoration:underline;' : ''}${isFk ? 'font-style:italic;' : ''}color:#131045">${esc(c)}&nbsp;&nbsp;</td><td style="text-align:right;color:#55536a">${esc(type)}</td></tr></table>`;
    cells.push(`<mxCell id="${name}.${c}" value="${esc(label)}" style="text;html=1;align=left;verticalAlign=middle;spacingLeft=8;spacingRight=8;overflow=hidden;whiteSpace=wrap;fillColor=${isPk ? '#FFF7D6' : '#FFFFFF'};strokeColor=#E2E2E8;fontSize=12;" vertex="1" parent="${name}"><mxGeometry y="${HEAD + i * ROW}" width="${W}" height="${ROW}" as="geometry"/></mxCell>`);
  });
  if (t.note) cells.push(`<mxCell id="${name}.note" value="${esc(t.note)}" style="text;html=1;whiteSpace=wrap;align=left;verticalAlign=top;fontSize=12;fontStyle=2;fontColor=#55536a;" vertex="1" parent="1"><mxGeometry x="${t.x}" y="${t.y + t.h + 8}" width="${W}" height="50" as="geometry"/></mxCell>`);
}
// Relationships: parent (one) -> child (many). Every line is placed by hand so that no two lines cross:
// it leaves the parent table at its own height (exitY), runs in its own vertical lane (x), and enters
// the child at the row that holds the foreign key. Labels are separate text placed beside the lines.
// Parent end: ERmandOne when the FK is NOT NULL, ERzeroToOne when it may be NULL.
let n = 0;
const rowY = (t, col) => T[t].y + HEAD + T[t].cols.findIndex(c => c[0] === col) * ROW + ROW / 2;
function rel(parent, side, exitAt, child, ccol, required, lane) {
  const P = T[parent], ty = rowY(child, ccol);
  // Enter the child on the side the line arrives from (a bottom route arrives from its lane).
  const intoLeft = side === 'bottom' ? lane[1] < T[child].x : T[child].x > P.x;
  let exit, pts = [];
  if (side === 'bottom') {                            // exitAt = x on the bottom edge; lane = [y below, x beside child]
    exit = `exitX=${(exitAt - P.x) / W};exitY=1;`;
    pts = [[exitAt, lane[0]], [lane[1], lane[0]], [lane[1], ty]];
  } else {                                            // exitAt = y on the left/right edge
    exit = `exitX=${side === 'right' ? 1 : 0};exitY=${(exitAt - P.y) / P.h};`;
    if (exitAt !== ty) pts = [[lane, exitAt], [lane, ty]];
  }
  const style = `edgeStyle=orthogonalEdgeStyle;${exit}exitPerimeter=0;entryX=${intoLeft ? 0 : 1};entryY=0.5;entryPerimeter=0;html=1;endArrow=ERzeroToMany;startArrow=${required ? 'ERmandOne' : 'ERzeroToOne'};endSize=14;startSize=14;strokeWidth=1.6;strokeColor=#3b3a5a;rounded=0;`;
  cells.push(`<mxCell id="r${++n}" value="" style="${style}" edge="1" parent="1" source="${parent}" target="${child}.${ccol}"><mxGeometry relative="1" as="geometry">${pts.length ? `<Array as="points">${pts.map(([x, y]) => `<mxPoint x="${x}" y="${y}"/>`).join('')}</Array>` : ''}</mxGeometry></mxCell>`);
}
function label(text, x, y, w) {
  cells.push(`<mxCell id="l${++n}" value="${esc(text)}" style="text;html=1;align=center;verticalAlign=middle;fontSize=12;fontStyle=2;fontColor=#3b3a5a;" vertex="1" parent="1"><mxGeometry x="${x}" y="${y}" width="${w}" height="16" as="geometry"/></mxCell>`);
}
// users (right side) -> middle column
rel('users', 'right', 140, 'applications', 'user_id', true, 1000);           label('applies', 870, 120, 120);
rel('users', 'right', rowY('applications', 'reviewed_by'), 'applications', 'reviewed_by', false); label('reviews', 870, 290, 120);
rel('users', 'right', 420, 'organization_officers', 'user_id', true, 1020);   label('holds position', 866, 400, 140);
rel('users', 'right', 450, 'articles', 'author_id', false, 960);              label('writes', 966, 744, 90);
// organizations (left side) -> middle column
rel('organizations', 'left', 450, 'applications', 'organization_id', true, 1500); label('receives', 1396, 74, 100);
rel('organizations', 'left', rowY('organization_officers', 'organization_id'), 'organization_officers', 'organization_id', true); label('has officers', 1404, 494, 110);
rel('organizations', 'left', 600, 'articles', 'organization_id', false, 1460); label('publishes', 1470, 580, 110);
// organizations (right side) -> right column
rel('organizations', 'right', 440, 'registration_periods', 'organization_id', true, 2020); label('opens', 2026, 250, 90);
rel('organizations', 'right', 600, 'events', 'organization_id', false, 2020); label('holds', 2026, 750, 90);
// users (left side) -> audit_logs, straight across
rel('users', 'left', rowY('audit_logs', 'actor_user_id'), 'audit_logs', 'actor_user_id', false); label('performs', 340, 180, 180);
// organizations (bottom) -> users.organization_id: under the middle column, up the lane left of users
rel('organizations', 'bottom', 1755, 'users', 'organization_id', false, [1010, 480]); label('managed by (PIO / Editor-in-Chief)', 900, 1016, 300);
// Title and legend
cells.push(`<mxCell id="title" value="&lt;b&gt;UEP SORS — Entity Relationship Diagram&lt;/b&gt;&lt;br&gt;&lt;span style=&quot;font-size:13px;color:#55536a&quot;&gt;9 tables · Third Normal Form · crow's-foot notation&lt;/span&gt;" style="text;html=1;align=left;verticalAlign=top;fontSize=22;fontColor=#131045;" vertex="1" parent="1"><mxGeometry x="0" y="-95" width="700" height="60" as="geometry"/></mxCell>`);
const legend = '<b>Legend</b><br>PK primary key &nbsp;·&nbsp; FK foreign key &nbsp;·&nbsp; UQ unique &nbsp;·&nbsp; CHK check rule<br>Line ends: ┼ exactly one &nbsp;·&nbsp; o┼ zero or one &nbsp;·&nbsp; o&lt; zero or many<br>applications (gold) joins a student to an organization';
cells.push(`<mxCell id="legend" value="${esc(legend)}" style="text;html=1;align=left;verticalAlign=top;fontSize=12.5;fontColor=#131045;fillColor=#F7F6FB;strokeColor=#D9D6E6;rounded=1;spacing=10;" vertex="1" parent="1"><mxGeometry x="1890" y="-95" width="560" height="80" as="geometry"/></mxCell>`);
const xml = `<mxfile host="drawio-skill" type="device"><diagram id="erd" name="ERD"><mxGraphModel dx="1600" dy="1000" grid="0" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="0" pageScale="1" pageWidth="2200" pageHeight="1200" math="0" shadow="0"><root><mxCell id="0"/><mxCell id="1" parent="0"/>${cells.join('')}</root></mxGraphModel></diagram></mxfile>`;
fs.writeFileSync(out, xml);
console.log('written', out, cells.length, 'cells');
