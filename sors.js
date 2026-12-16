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
    return [['Home', 'dashboard.html'], ['Applications', 'adminreg.html']];
  }
  if (role === 'ROLE_PIO' || role === 'PIO') {
    return [['Dashboard', 'dashboard.html'], ['My Org', 'pio-dashboard.html'], ['Post Article', 'post-article.html']];
  }
  if (role === 'ROLE_EDITOR_IN_CHIEF' || role === 'EDITOR_IN_CHIEF') {
    return [['Home', 'dashboard.html'], ['Post Article', 'post-article.html']];
  }
  return [['Home', 'dashboard.html'], ['Organizations', 'org.html'], ['My Applications', 'apphistory.html']];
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