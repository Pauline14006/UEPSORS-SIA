/* ============================================================
   UEP SORS — Shared JS
   Handles guest mode, user state, and reaction gating
   ============================================================ */

// ── Phone layout: load mobile.css last so it overrides each page's own styles ──
(function loadMobileCss() {
  if (document.getElementById('sors-mobile-css')) return;
  const link = document.createElement('link');
  link.id = 'sors-mobile-css';
  link.rel = 'stylesheet';
  link.href = 'mobile.css';
  document.head.appendChild(link);
})();

// ── User State ──
function getUser() {
  return localStorage.getItem('sors_user') || 'guest';
}

function isGuest() {
  return getUser() === 'guest';
}

function isStudent() {
  return getUser() === 'student';
}

// Signed in, but as an officer (PIO or Editor-in-Chief) or the admin: they run organizations, they don't apply to them.
function isStaff() {
  return !isGuest() && !isStudent();
}

// "a PIO", "The Pillar's Editor-in-Chief", "the administrator": for messages such as "You're signed in as ..."
function staffLabel() {
  const role = (localStorage.getItem('sors_role') || '').replace('ROLE_', '');
  return { ADMIN: 'the administrator', PIO: 'a PIO', EDITOR_IN_CHIEF: "The Pillar's Editor-in-Chief" }[role] || 'an officer';
}

// The page each kind of account starts on.
function homePage() {
  const role = (localStorage.getItem('sors_role') || '').replace('ROLE_', '');
  if (role === 'ADMIN') return 'adminreg.html';
  if (role === 'PIO' || role === 'EDITOR_IN_CHIEF') return 'pio-dashboard.html';
  return 'dashboard.html';
}

// A friendly box for "this page is for another kind of account" (safe text only).
function wrongAccountBox(title, message) {
  return '<div style="max-width:560px;margin:40px auto;padding:32px;background:#fff;border-radius:16px;'
    + 'box-shadow:0 4px 20px rgba(0,0,0,0.06);text-align:center;font-family:inherit;">'
    + '<div style="font-size:40px;margin-bottom:8px;">🔒</div>'
    + '<h2 style="margin:0 0 10px;color:#131045;">' + escapeHtml(title) + '</h2>'
    + '<p style="margin:0 0 22px;color:#555;line-height:1.6;">' + escapeHtml(message) + '</p>'
    + '<a href="' + homePage() + '" style="display:inline-block;padding:12px 28px;background:#FFD700;color:#131045;'
    + 'border-radius:999px;font-weight:700;text-decoration:none;">Go to my dashboard</a></div>';
}

// ── Slow server notice ──
// The free hosting plan puts the server to sleep when nobody uses it; the first request then takes up to a
// minute. Instead of a page that seems stuck, say what is happening whenever a request takes over 3 seconds.
(function slowServerNotice() {
  if (!window.fetch || window.__sorsSlowNotice) return;
  window.__sorsSlowNotice = true;
  const realFetch = window.fetch.bind(window);
  let pending = 0, timer = null, box = null;
  function show() {
    timer = null;
    if (box || pending === 0 || !document.body) return;
    box = document.createElement('div');
    box.setAttribute('role', 'status');
    box.style.cssText = 'position:fixed;left:50%;bottom:24px;transform:translateX(-50%);z-index:10000;max-width:92vw;'
      + 'background:#131045;color:#fff;padding:12px 20px;border-radius:999px;font-size:14px;'
      + 'box-shadow:0 6px 24px rgba(0,0,0,0.25);border:2px solid #FFD700;text-align:center;';
    box.textContent = '⏳ Waking up the server… the first visit after a quiet while can take up to a minute.';
    document.body.appendChild(box);
  }
  function done() {
    pending = Math.max(0, pending - 1);
    if (pending > 0) return;
    if (timer) { clearTimeout(timer); timer = null; }
    if (box) { box.remove(); box = null; }
  }
  window.fetch = function () {
    pending++;
    if (!timer && !box) timer = setTimeout(show, 3000);
    return realFetch.apply(window, arguments).then(r => { done(); return r; }, e => { done(); throw e; });
  };
})();

// Gumagawa ng login link na may ?redirect= para bumalik sa kasalukuyang page
function loginUrl() {
  const page = window.location.pathname.split('/').pop() || 'dashboard.html';
  if (page === 'login.html' || page === 'signup.html') return 'login.html';
  return 'login.html?redirect=' + encodeURIComponent(page + window.location.search);
}

// ── Guest Gate ──
// Call this on pages that require login (apphistory, register)
function requireLogin(redirectMsg) {
  if (isGuest()) {
    showGuestModal(redirectMsg || 'You need to be logged in to access this page.');
    return true;
  }
  return false;
}

// ── Guest Modal ──
function showGuestModal(message) {
  // Remove existing modal if any
  const existing = document.getElementById('guest-modal');
  if (existing) existing.remove();

  const modal = document.createElement('div');
  modal.id = 'guest-modal';
  modal.style.cssText = `
    position: fixed; inset: 0;
    background: rgba(19,16,69,0.75);
    display: flex; justify-content: center; align-items: center;
    z-index: 9999; padding: 20px;
  `;

  modal.innerHTML = `
    <div style="
      background: #fff; border-radius: 20px; padding: 40px 36px;
      max-width: 400px; width: 100%; text-align: center;
      box-shadow: 0 24px 64px rgba(0,0,0,0.3);
    ">
      <div style="font-size: 40px; margin-bottom: 16px;">🔒</div>
      <h2 style="font-family:'Playfair Display',serif; font-size:22px; color:#131045; margin-bottom:10px;">Login Required</h2>
      <p style="font-size:14px; color:#666; line-height:1.7; margin-bottom:28px;">${message}</p>
      <div style="display:flex; gap:12px; justify-content:center;">
        <button onclick="window.location.href='org.html'" style="
          font-family:'Poppins',sans-serif; font-size:14px; font-weight:600;
          color:#131045; background:#f7f7f9; border:2px solid #e2e2e8;
          border-radius:50px; padding:11px 24px; cursor:pointer;
                ">Maybe Later</button>
        <a href="${loginUrl()}" style="
          font-family:'Poppins',sans-serif; font-size:14px; font-weight:700;
          color:#131045; background:#FFD700; border:none;
          border-radius:50px; padding:11px 24px; cursor:pointer;
          text-decoration:none; display:inline-block;
        ">Sign In</a>
      </div>
    </div>
  `;

  document.body.appendChild(modal);
}

// ── Reaction Gate ──
// Wraps the react() function — shows modal if guest
function reactGated(articleId, type, btn) {
  if (isGuest()) {
    showGuestModal('Please sign in to react to this article.');
    return;
  }
  react(articleId, type, btn);
}

// ── Navbar User Indicator (guest) / Sidebar (naka-login) ──
document.addEventListener('DOMContentLoaded', function() {
  const currentPage = window.location.pathname.split('/').pop();
  if (currentPage === 'login.html' || currentPage === 'signup.html') return;

  if (isGuest()) {
    const navbar = document.querySelector('.navbar');
    if (!navbar) return;
    if (document.getElementById('sors-user-indicator')) return;

    const indicator = document.createElement('div');
    indicator.id = 'sors-user-indicator';
    indicator.style.cssText = `
      display: flex; align-items: center; gap: 8px;
      font-family: 'Poppins', sans-serif; font-size: 12px; font-weight: 600;
    `;
    indicator.innerHTML = `
      <span style="color:#666;">Browsing as Guest</span>
      <a href="${loginUrl()}" style="
        background:#FFD700; color:#131045; border-radius:50px;
        padding:6px 16px; text-decoration:none; font-weight:700;
        font-size:12px; transition:background 0.2s;
      ">Sign In</a>
    `;
    navbar.appendChild(indicator);
    return;
  }

  // Naka-login: sidebar lang
  const studentNum = localStorage.getItem('sors_studentNumber') || '';
  const fullName = localStorage.getItem('sors_fullName') || studentNum || 'UEP User';
  buildSidebar(fullName);
});

// ── Logout ──
function logout() {
  ['sors_user', 'sors_studentNumber', 'sors_fullName', 'sors_token',
   'sors_role', 'sors_orgId', 'sors_admin_token'].forEach(k => localStorage.removeItem(k));
  window.location.href = 'login.html';
}

// ── Sidebar ──
function escapeHtml(text) {
  return String(text).replace(/[&<>"']/g, c => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]));
}

function getSidebarLinks() {
  const role = localStorage.getItem('sors_role') || '';
  if (role === 'ROLE_ADMIN' || role === 'ADMIN') {
    return [['Home', 'dashboard.html'], ['Applications', 'adminreg.html'], ['News', 'news.html'], ['My Account', 'account.html']];
  }
  // PIOs and the publication's Editor-in-Chief both run one organization, so they share the same menu.
  if (role === 'ROLE_PIO' || role === 'PIO' || role === 'ROLE_EDITOR_IN_CHIEF' || role === 'EDITOR_IN_CHIEF') {
    return [['Dashboard', 'dashboard.html'], ['My Org', 'pio-dashboard.html'], ['Post Article', 'post-article.html'], ['News', 'news.html'], ['My Account', 'account.html']];
  }
  return [['Home', 'dashboard.html'], ['Organizations', 'org.html'], ['News', 'news.html'], ['My Applications', 'apphistory.html'], ['My Account', 'account.html']];
}

function buildSidebar(fullName) {
  if (document.getElementById('sors-sidebar')) return;
  // Pages link sidebar.css in their <head>. If one does not, load it first and build the
  // menu only once it has arrived, so the menu never shows unstyled on page load.
  if (!document.getElementById('sors-sidebar-css')) {
    const link = document.createElement('link');
    link.id = 'sors-sidebar-css';
    link.rel = 'stylesheet';
    link.href = 'sidebar.css';
    link.onload = link.onerror = () => buildSidebar(fullName);
    document.head.appendChild(link);
    return;
  }
  document.body.classList.add('sors-has-menu');
  const page = window.location.pathname.split('/').pop() || 'dashboard.html';
  const links = getSidebarLinks().map(([label, href]) =>
    `<a href="${href}" class="${href === page ? 'active' : ''}">${label}</a>`
  ).join('');

  const toggle = document.createElement('button');
  toggle.id = 'sors-menu-toggle';
  toggle.setAttribute('aria-label', 'Toggle menu');
  toggle.textContent = '☰';
  toggle.onclick = toggleSidebar;

  const overlay = document.createElement('div');
  overlay.id = 'sors-sidebar-overlay';
  overlay.onclick = toggleSidebar;

  const sidebar = document.createElement('aside');
  sidebar.id = 'sors-sidebar';
  sidebar.innerHTML = `
    <div class="sors-sidebar-head">
      <div class="sors-sidebar-name">👤 ${escapeHtml(fullName)}</div>
    </div>
    <nav>${links}</nav>
    <button class="sors-sidebar-logout" onclick="logout()">Log Out</button>
  `;

  document.body.appendChild(overlay);
  document.body.appendChild(sidebar);
  document.body.appendChild(toggle);
}

function toggleSidebar() {
  const sidebar = document.getElementById('sors-sidebar');
  const overlay = document.getElementById('sors-sidebar-overlay');
  const toggle = document.getElementById('sors-menu-toggle');
  if (!sidebar) return;
  const isOpen = sidebar.classList.toggle('open');
  if (overlay) overlay.classList.toggle('open', isOpen);
  if (toggle) toggle.textContent = isOpen ? '✕' : '☰';
}

document.addEventListener('keydown', function(e) {
  if (e.key === 'Escape') {
    const sidebar = document.getElementById('sors-sidebar');
    if (sidebar && sidebar.classList.contains('open')) toggleSidebar();
  }
});
/* ============================================================
   Form feedback (sign-up, login, application, Create Officer Account)
   A field with a problem turns red with a short reason under it:
   checked when you leave the field, live while you fix it, and
   again on submit. Server answers ({errors: {field: message}})
   are shown on the same fields. Rules match the server's.
   ============================================================ */
const SorsForm = (() => {
  const css = `
    .sors-invalid { border-color: #d93025 !important; background-color: #fff6f5 !important; }
    .sors-invalid:focus { box-shadow: 0 0 0 3px rgba(217,48,37,0.15) !important; }
    .sors-field-error { color: #d93025; font-family: 'Poppins', sans-serif; font-size: 12px; font-weight: 500;
      line-height: 1.4; margin-top: 6px; display: flex; gap: 6px; align-items: flex-start; text-align: left; }
    .sors-field-error::before { content: '!'; flex: 0 0 16px; height: 16px; border-radius: 50%; background: #d93025;
      color: #fff; font-size: 11px; font-weight: 700; display: flex; align-items: center; justify-content: center; margin-top: 1px; }
    .sors-field-error button { background: none; border: none; padding: 0; margin-left: 4px; color: #131045; font: inherit;
      font-weight: 700; text-decoration: underline; cursor: pointer; }
    .sors-field-error.sors-field-hint { color: #131045; }
    .sors-field-error.sors-field-hint::before { content: '?'; background: #131045; }
    .sors-readonly { background: #f0f0f4 !important; color: #555 !important; cursor: not-allowed; }`;
  const style = document.createElement('style');
  style.id = 'sors-form-css';
  style.textContent = css;
  document.head.appendChild(style);

  const COMMON_DOMAINS = ['gmail.com', 'yahoo.com', 'outlook.com', 'hotmail.com', 'icloud.com', 'uep.edu.ph', 'ymail.com'];

  /** Edit distance, to spot "gmial.com" and suggest "gmail.com". */
  function distance(a, b) {
    const d = Array.from({ length: a.length + 1 }, (_, i) => [i, ...Array(b.length).fill(0)]);
    for (let j = 1; j <= b.length; j++) d[0][j] = j;
    for (let i = 1; i <= a.length; i++)
      for (let j = 1; j <= b.length; j++)
        d[i][j] = Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + (a[i - 1] === b[j - 1] ? 0 : 1));
    return d[a.length][b.length];
  }

  function suggestEmail(email) {
    const at = email.lastIndexOf('@');
    if (at < 1) return null;
    const domain = email.slice(at + 1).toLowerCase();
    if (COMMON_DOMAINS.includes(domain)) return null;
    const near = COMMON_DOMAINS.find(d => distance(domain, d) <= 2);
    return near ? email.slice(0, at + 1) + near : null;
  }

  const EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$/;
  const NAME = /^[\p{L}][\p{L} .'-]*[\p{L}.]\s+[\p{L}][\p{L} .'-]*$/u;

  /** Each rule returns '' when the value is fine, or a short reason. */
  const rules = {
    fullName: v => !v.trim() ? 'Enter your full name'
      : v.trim().length > 100 ? 'Full name must be at most 100 characters'
      : !NAME.test(v.trim()) ? 'Enter your first and last name using letters only' : '',
    studentId: v => !v.trim() ? 'Enter your student ID'
      : !/^\d{6}$/.test(v.trim()) ? 'Student ID must be exactly 6 digits' : '',
    age: v => v === '' ? 'Enter your age'
      : !/^\d+$/.test(v) ? 'Age must be a whole number'
      : +v < 16 ? 'You must be at least 16 years old' : +v > 60 ? 'Age must be 60 or below' : '',
    // Age is worked out from the birth date (the database stores birth_date, not age).
    birthDate: v => {
      if (!v) return 'Enter your birth date';
      const d = new Date(v + 'T00:00:00'), now = new Date();
      if (isNaN(d)) return 'Enter a valid birth date';
      let age = now.getFullYear() - d.getFullYear();
      if (now < new Date(now.getFullYear(), d.getMonth(), d.getDate())) age--;
      return age < 16 ? 'You must be at least 16 years old' : age > 60 ? 'Enter a valid birth date' : '';
    },
    program: v => !v ? 'Choose your program' : '',
    yearLevel: v => !v ? 'Choose your year level' : '',
    email: v => {
      const e = v.trim();
      if (!e) return 'Enter your email address';
      if (/\s/.test(e)) return 'Email address cannot contain spaces';
      if (!e.includes('@')) return 'Email address needs an @, like juan@gmail.com';
      if (!EMAIL.test(e) || e.includes('..')) return 'Enter a valid email address, like juan@gmail.com';
      return '';
    },
    password: v => !v ? 'Create a password'
      : v.length < 8 ? 'Password must be at least 8 characters'
      : !/[A-Z]/.test(v) ? 'Add at least one uppercase letter'
      : !/[0-9]/.test(v) ? 'Add at least one number'
      : !/[^A-Za-z0-9]/.test(v) ? 'Add at least one special character, like ! or @' : '',
    confirmPassword: (v, form) => !v ? 'Re-enter your password'
      : v !== (form.password ? form.password.value : '') ? 'Passwords do not match' : '',
    loginId: v => !v.trim() ? 'Enter your student ID or email'
      : /^\d+$/.test(v.trim()) ? (/^\d{6}$/.test(v.trim()) ? '' : 'Student ID must be exactly 6 digits')
      : !EMAIL.test(v.trim()) ? 'Enter your 6-digit student ID or a valid email' : '',
    loginPassword: v => !v ? 'Enter your password' : '',
    contactNumber: v => !v.trim() ? 'Enter your mobile number'
      : !/^09\d{9}$/.test(v.trim()) ? 'Enter an 11-digit mobile number starting with 09' : '',
    reasonForJoining: v => v.trim().length < 10 ? 'Write at least 10 characters' : '',
    skills: v => v.trim().length < 10 ? 'Write at least 10 characters' : '',
    facebookLink: v => !v.trim() || /^https?:\/\/(www\.|m\.|web\.)?(facebook\.com|fb\.com)\/\S+$/i.test(v.trim()) ? ''
      : 'Paste your Facebook profile link, like https://facebook.com/yourname',
    organizationId: v => !v ? 'Choose the organization' : '',
  };

  /** Where the message goes: after the password box wrapper when there is one. */
  function anchorOf(el) {
    const wrap = el.closest('.password-container, .password-wrapper, .input-wrapper');
    return wrap || el;
  }

  function show(el, message, extra, hint) {
    clear(el);
    if (!message) return;
    if (!hint) {
      el.classList.add('sors-invalid');
      el.setAttribute('aria-invalid', 'true');
    }
    const box = document.createElement('div');
    box.className = hint ? 'sors-field-error sors-field-hint' : 'sors-field-error';
    box.id = el.id + '-error';
    box.setAttribute('role', 'alert');
    const text = document.createElement('span');
    text.textContent = message;
    if (extra) text.appendChild(extra);
    box.appendChild(text);
    el.setAttribute('aria-describedby', box.id);
    anchorOf(el).insertAdjacentElement('afterend', box);
  }

  function clear(el) {
    el.classList.remove('sors-invalid');
    el.removeAttribute('aria-invalid');
    const old = document.getElementById(el.id + '-error');
    if (old) old.remove();
  }

  /**
   * fields: { elementId: ruleName or function(value, form) }. Returns { validate(), showServer(errors, map) }.
   * The form object passed to rules maps rule names to elements (for "passwords match").
   */
  function attach(fields) {
    const entries = Object.entries(fields).map(([id, rule]) => ({
      el: document.getElementById(id), rule: typeof rule === 'function' ? rule : rules[rule], name: rule,
    })).filter(f => f.el);
    const form = {};
    entries.forEach(f => { if (typeof f.name === 'string') form[f.name] = f.el; });

    function check(f) {
      if (f.el.disabled || f.el.readOnly || !f.el.isConnected) return true;
      const message = f.rule(f.el.value, form);
      let extra = null;
      if (!message && f.name === 'email') {
        const better = suggestEmail(f.el.value.trim());
        if (better) {
          // Not an error, but likely a typo: offer the fix (login codes go to this address).
          extra = document.createElement('button');
          extra.type = 'button';
          extra.textContent = ' Use ' + better + '?';
          extra.onclick = () => { f.el.value = better; check(f); f.el.focus(); };
          show(f.el, 'Did you mean ' + better.slice(better.indexOf('@') + 1) + '?', extra, true);
          return true;
        }
      }
      show(f.el, message);
      return !message;
    }

    entries.forEach(f => {
      f.touched = false;
      f.el.addEventListener('blur', () => { if (f.el.value !== '' || f.touched) { f.touched = true; check(f); } });
      f.el.addEventListener('input', () => { if (f.touched || f.el.classList.contains('sors-invalid')) check(f); });
      f.el.addEventListener('change', () => { f.touched = true; check(f); });
    });
    // Re-check "confirm password" while the first password changes.
    if (form.password && form.confirmPassword) {
      form.password.addEventListener('input', () => {
        const c = entries.find(f => f.name === 'confirmPassword');
        if (c && c.touched) check(c);
      });
    }

    return {
      /** Checks every field; scrolls to and focuses the first problem. */
      validate() {
        let first = null;
        entries.forEach(f => { f.touched = true; if (!check(f) && !first) first = f.el; });
        if (first) { first.scrollIntoView({ behavior: 'smooth', block: 'center' }); first.focus({ preventScroll: true }); }
        return !first;
      },
      /** Shows the server's per-field errors; map translates server names to element ids. Returns true if any shown. */
      showServer(errors, map) {
        if (!errors) return false;
        let first = null;
        Object.entries(errors).forEach(([field, message]) => {
          const el = document.getElementById((map && map[field]) || field);
          if (el) { show(el, message); if (!first) first = el; }
        });
        if (first) { first.scrollIntoView({ behavior: 'smooth', block: 'center' }); first.focus({ preventScroll: true }); }
        return !!first;
      },
      show(id, message) { const el = document.getElementById(id); if (el) show(el, message); },
      clearAll() { entries.forEach(f => clear(f.el)); },
    };
  }

  /** Fills a <select> with the official UEP programs, grouped by college. */
  async function loadPrograms(select, selected) {
    select.innerHTML = '<option value="">Loading programs…</option>';
    try {
      const res = await fetch(`${SORS_CONFIG.API_BASE}/programs`);
      const data = await res.json();
      select.innerHTML = '<option value="">Select your program</option>';
      data.data.forEach(c => {
        const group = document.createElement('optgroup');
        group.label = c.college;
        c.programs.forEach(p => {
          const o = document.createElement('option');
          o.value = p; o.textContent = p;
          if (p === selected) o.selected = true;
          group.appendChild(o);
        });
        select.appendChild(group);
      });
    } catch (e) {
      select.innerHTML = '<option value="">Could not load programs. Refresh the page</option>';
    }
  }

  return { attach, rules, loadPrograms, suggestEmail };
})();


/* ── Article reading view ─────────────────────────────────────────
   Makes long articles easier to read: a larger first paragraph, quotes
   set apart with a gold bar, an "N min read" label next to the date and
   a thin progress bar at the top of the screen. News pages call it
   automatically; article.html calls it after the article loads. */
const SorsReading = (function () {
  function injectCss() {
    if (document.getElementById('sors-reading-css')) return;
    const s = document.createElement('style');
    s.id = 'sors-reading-css';
    s.textContent = `
      .sors-reading p { margin: 0 0 1.3em; }
      .sors-reading p.sors-lead { font-size: 1.13em; line-height: 1.65; color: #131045; }
      .sors-reading p.sors-quote { position: relative; margin: 1.7em 0; padding: 2px 0 2px 20px;
        border-left: 4px solid #FFD700; font-style: italic; font-size: 1.07em; color: #131045; text-align: left; }
      .sors-read-time { white-space: nowrap; }
      #sors-read-progress { position: fixed; top: 0; left: 0; height: 3px; width: 0; z-index: 2000;
        background: #FFD700; box-shadow: 0 0 6px rgba(255,215,0,0.6); transition: width 0.1s linear; pointer-events: none; }
    `;
    document.head.appendChild(s);
  }

  function enhance(body, meta) {
    if (!body || body.dataset.sorsReading) return;
    body.dataset.sorsReading = '1';
    injectCss();
    body.classList.add('sors-reading');

    const paras = [...body.querySelectorAll('p')].filter(p => p.textContent.trim());
    if (paras.length > 1) paras[0].classList.add('sors-lead');
    paras.slice(1).forEach(p => {
      const t = p.textContent.trim();
      if (/^["\u201C]/.test(t) && t.length < 450) p.classList.add('sors-quote');
    });

    const words = body.textContent.trim().split(/\s+/).filter(Boolean).length;
    if (meta && words > 80 && !meta.querySelector('.sors-read-time')) {
      const span = document.createElement('span');
      span.className = 'sors-read-time';
      const sep = meta.textContent.includes('\u2022') ? ' \u2022 ' : ' \u00A0\u00B7\u00A0 ';
      span.textContent = sep + Math.max(1, Math.round(words / 200)) + ' min read';
      meta.appendChild(span);
    }

    const bar = document.createElement('div');
    bar.id = 'sors-read-progress';
    bar.setAttribute('aria-hidden', 'true');
    document.body.appendChild(bar);
    let queued = false;
    const update = () => {
      queued = false;
      const end = body.getBoundingClientRect().bottom + window.scrollY - window.innerHeight;
      const pct = end <= 0 ? 100 : Math.min(100, Math.max(0, window.scrollY / end * 100));
      bar.style.width = pct + '%';
    };
    const onScroll = () => { if (!queued) { queued = true; requestAnimationFrame(update); } };
    window.addEventListener('scroll', onScroll, { passive: true });
    window.addEventListener('resize', onScroll);
    update();
  }

  function auto() {
    const body = document.querySelector('.article-body');
    if (body) enhance(body, document.querySelector('.article-meta'));
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', auto);
  else auto();

  return { enhance };
})();


/* ── Article cards (home page, All Articles, organization pages) ──
   Styles are in news.css. The byline is the organization that posted the story; the date is
   when it was first published. A story without a photo shows its organization's logo. */
const SorsNews = (function () {
  const esc = v => String(v == null ? '' : v).replace(/[&<>"']/g,
    c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  let logos = {};
  let orgsPromise = null;

  /** Loads the organizations once (for logos and the filters) and returns them. */
  function loadOrgs() {
    if (!orgsPromise) {
      orgsPromise = fetch(SORS_CONFIG.ORGS_API).then(r => r.json()).then(orgs => {
        orgs = Array.isArray(orgs) ? orgs : [];
        logos = Object.fromEntries(orgs.map(o => [o.id, o.logoUrl]));
        return orgs;
      }).catch(() => []);
    }
    return orgsPromise;
  }

  async function loadArticles() {
    const res = await fetch(SORS_CONFIG.API_BASE + '/articles');
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const list = await res.json();
    return Array.isArray(list) ? list : [];
  }

  const date = a => new Date(a.publishedAt || a.createdAt)
    .toLocaleDateString('en-US', { year: 'numeric', month: 'long', day: 'numeric' });
  const byline = a => a.organizationName || a.authorName || 'UEP SORS';
  const pillClass = c => 'pill-' + ({ news: 'news', event: 'event', events: 'event', achievement: 'achievement',
    announcement: 'announcement', announcements: 'announcement' }[String(c || '').toLowerCase()] || 'news');
  const isImage = u => typeof u === 'string' && /^(https?:\/\/|imgs\/)/i.test(u);

  function excerpt(a) {
    const first = String(a.content || '').split(/\r?\n/).map(s => s.trim()).find(Boolean) || '';
    return first.length > 230 ? first.slice(0, 227).replace(/\s+\S*$/, '') + '\u2026' : first;
  }

  function card(a, featured) {
    const photo = isImage(a.imageUrl) ? a.imageUrl : null;
    const src = photo || logos[a.organizationId] || 'imgs/logo.png';
    const pill = a.category ? `<span class="news-pill ${pillClass(a.category)}">${esc(a.category)}</span>` : '';
    return `<a class="${featured ? 'news-featured' : 'news-card'}" href="article.html?id=${encodeURIComponent(a.id)}">
      <div class="news-img${photo ? '' : ' is-logo'}"><img src="${esc(src)}" alt="" loading="lazy"
        onerror="this.onerror=null;this.src='imgs/logo.png';this.parentElement.classList.add('is-logo')">${featured ? '' : pill}</div>
      <div class="news-body">
        ${featured ? `<div class="news-featured-top"><span class="news-eyebrow">Latest story</span>${pill}</div>` : ''}
        <div class="news-meta">${a.category ? `<span class="news-cat-inline">${esc(a.category)} \u00B7 </span>` : ''}<span class="news-org">${esc(byline(a))}</span> \u00B7 ${esc(date(a))}</div>
        <h3 class="news-title">${esc(a.title)}</h3>
        <p class="news-excerpt">${esc(excerpt(a))}</p>
        <span class="news-more">Read story \u2192</span>
      </div>
    </a>`;
  }

  return { esc, loadOrgs, loadArticles, card, date, byline, pillClass, isImage };
})();
