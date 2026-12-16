// Builds database/erd.drawio from the table list below (kept in step with database/schema.sql).
const fs = require('fs');
const out = process.argv[2];
const W = 330, HEAD = 34, ROW = 24;
// [column, type, key]  key: PK, FK, UQ, PK/FK ...
const T = {
  audit_logs: { x: 20, y: 70, cols: [['id','BIGINT','PK'],['event_type','VARCHAR(50)',''],['entity_type','VARCHAR(50)',''],['entity_id','BIGINT',''],['actor_user_id','BIGINT','FK'],['details','VARCHAR(1000)',''],['created_at','TIMESTAMP','']] },
  otp_codes: { x: 20, y: 640, note: 'Stands alone: a sign-up code is sent before the account exists, so it is linked by email, not a foreign key.',
    cols: [['id','BIGINT','PK'],['email','VARCHAR(255)',''],['code','VARCHAR(6)',''],['type','VARCHAR(10)','CHK'],['expires_at','TIMESTAMP',''],['is_used','BOOLEAN',''],['created_at','TIMESTAMP','']] },
  users: { x: 420, y: 250, cols: [['id','BIGINT','PK'],['full_name','VARCHAR(255)',''],['student_id','VARCHAR(20)','UQ'],['birth_date','DATE',''],['program','VARCHAR(150)',''],['year_level','INTEGER','CHK'],['email','VARCHAR(255)','UQ'],['password','VARCHAR(255)',''],['role','VARCHAR(20)','CHK'],['is_verified','BOOLEAN',''],['is_demo_account','BOOLEAN',''],['organization_id','BIGINT','FK'],['created_at','TIMESTAMP',''],['updated_at','TIMESTAMP','']] },
  applications: { x: 860, y: 20, hl: true, cols: [['id','BIGINT','PK'],['user_id','BIGINT','FK'],['organization_id','BIGINT','FK'],['contact_number','VARCHAR(20)',''],['reason_for_joining','TEXT',''],['skills','TEXT',''],['previous_experience','TEXT',''],['facebook_link','VARCHAR(500)',''],['status','VARCHAR(20)','CHK'],['submitted_at','TIMESTAMP',''],['reviewed_at','TIMESTAMP',''],['reviewed_by','BIGINT','FK'],['review_notes','VARCHAR(500)','']] },
  organization_officers: { x: 860, y: 450, cols: [['id','BIGINT','PK'],['user_id','BIGINT','FK'],['organization_id','BIGINT','FK'],['position','VARCHAR(100)',''],['date_elected','DATE',''],['created_at','TIMESTAMP','']] },
  articles: { x: 860, y: 680, cols: [['id','BIGINT','PK'],['organization_id','BIGINT','FK'],['author_id','BIGINT','FK'],['title','VARCHAR(255)',''],['content','TEXT',''],['category','VARCHAR(20)','CHK'],['image_url','VARCHAR(500)',''],['source_url','VARCHAR(500)',''],['published_at','TIMESTAMP',''],['created_at','TIMESTAMP',''],['updated_at','TIMESTAMP','']] },
  organizations: { x: 1300, y: 330, cols: [['id','BIGINT','PK'],['name','VARCHAR(255)','UQ'],['description','TEXT',''],['category','VARCHAR(20)','CHK'],['logo_url','VARCHAR(500)',''],['created_at','TIMESTAMP',''],['updated_at','TIMESTAMP','']] },
  registration_periods: { x: 1740, y: 120, cols: [['id','BIGINT','PK'],['organization_id','BIGINT','FK'],['start_date','TIMESTAMP',''],['end_date','TIMESTAMP','CHK'],['is_active','BOOLEAN',''],['description','VARCHAR(500)',''],['created_at','TIMESTAMP',''],['updated_at','TIMESTAMP','']] },
  events: { x: 1740, y: 560, cols: [['id','BIGINT','PK'],['organization_id','BIGINT','FK'],['title','VARCHAR(255)',''],['description','TEXT',''],['location','VARCHAR(255)',''],['event_date','TIMESTAMP',''],['created_at','TIMESTAMP','']] },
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
// Relationships: parent (one) -> child (many). parentEnd: ERmandOne when the FK is NOT NULL, ERzeroToOne when it may be NULL.
// Edges leave from the row that holds the key, so each line points at its own column.
let n = 0;
function rel(parent, pcol, child, ccol, required, label, points) {
  const p = `${parent}.${pcol}`, c = `${child}.${ccol}`;
  const routing = points ? "edgeStyle=orthogonalEdgeStyle;exitX=0;exitY=0.5;entryX=1;entryY=0.5;" : "edgeStyle=entityRelationEdgeStyle;";
  const style = `${routing}html=1;endArrow=ERzeroToMany;startArrow=${required ? 'ERmandOne' : 'ERzeroToOne'};endSize=14;startSize=14;strokeWidth=1.6;strokeColor=#3b3a5a;fontSize=11;fontColor=#3b3a5a;labelBackgroundColor=#FFFFFF;rounded=0;`;
  cells.push(`<mxCell id="r${++n}" value="${esc(label)}" style="${style}" edge="1" parent="1" source="${p}" target="${c}"><mxGeometry relative="1" as="geometry">${points ? `<Array as="points">${points.map(([x, y]) => `<mxPoint x="${x}" y="${y}"/>`).join("")}</Array>` : ""}</mxGeometry></mxCell>`);
}
rel('users', 'id', 'applications', 'user_id', true, 'applies');
rel('users', 'id', 'applications', 'reviewed_by', false, 'reviews');
rel('organizations', 'id', 'applications', 'organization_id', true, 'receives');
rel('users', 'id', 'organization_officers', 'user_id', true, 'holds position');
rel('organizations', 'id', 'organization_officers', 'organization_id', true, 'has officers');
rel('users', 'id', 'articles', 'author_id', false, 'writes');
rel('organizations', 'id', 'articles', 'organization_id', false, 'publishes');
rel('organizations', 'id', 'users', 'organization_id', false, 'managed by (PIO / Editor-in-Chief)', [[1270, 376], [1270, 405], [800, 405], [800, 560]]);
rel('organizations', 'id', 'registration_periods', 'organization_id', true, 'opens');
rel('organizations', 'id', 'events', 'organization_id', false, 'holds');
rel('users', 'id', 'audit_logs', 'actor_user_id', false, 'performs');
// Title and legend
cells.push(`<mxCell id="title" value="&lt;b&gt;UEP SORS — Entity Relationship Diagram&lt;/b&gt;&lt;br&gt;&lt;span style=&quot;font-size:13px;color:#55536a&quot;&gt;9 tables · Third Normal Form · crow's-foot notation&lt;/span&gt;" style="text;html=1;align=left;verticalAlign=top;fontSize=22;fontColor=#131045;" vertex="1" parent="1"><mxGeometry x="20" y="-80" width="700" height="60" as="geometry"/></mxCell>`);
const legend = '<b>Legend</b><br>PK primary key &nbsp;·&nbsp; FK foreign key &nbsp;·&nbsp; UQ unique &nbsp;·&nbsp; CHK check rule<br>Line ends: ┼ exactly one &nbsp;·&nbsp; o┼ zero or one &nbsp;·&nbsp; o&lt; zero or many<br>applications (gold) joins a student to an organization';
cells.push(`<mxCell id="legend" value="${esc(legend)}" style="text;html=1;align=left;verticalAlign=top;fontSize=12.5;fontColor=#131045;fillColor=#F7F6FB;strokeColor=#D9D6E6;rounded=1;spacing=10;" vertex="1" parent="1"><mxGeometry x="1300" y="-85" width="770" height="80" as="geometry"/></mxCell>`);
const xml = `<mxfile host="drawio-skill" type="device"><diagram id="erd" name="ERD"><mxGraphModel dx="1600" dy="1000" grid="0" gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="0" pageScale="1" pageWidth="2200" pageHeight="1200" math="0" shadow="0"><root><mxCell id="0"/><mxCell id="1" parent="0"/>${cells.join('')}</root></mxGraphModel></diagram></mxfile>`;
fs.writeFileSync(out, xml);
console.log('written', out, cells.length, 'cells');
