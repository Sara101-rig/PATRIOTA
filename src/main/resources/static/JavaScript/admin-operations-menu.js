(() => {
  const button = document.querySelector('.admin-menu-toggle');
  const sidebar = document.querySelector('.admin-rail');
  if (!button || !sidebar) return;

  const mobile = window.matchMedia('(max-width: 760px)');
  const collapsedKey = 'patriota-admin-nav-collapsed';
  const backdrop = document.createElement('button');
  backdrop.type = 'button';
  backdrop.className = 'admin-menu-backdrop';
  backdrop.hidden = true;
  backdrop.setAttribute('aria-label', 'Cerrar menú administrativo');
  document.body.append(backdrop);

  let collapsed = false;
  try { collapsed = localStorage.getItem(collapsedKey) === 'true'; } catch (_) { /* almacenamiento opcional */ }

  const setMobileOpen = (open) => {
    document.body.classList.remove('admin-nav-collapsed');
    document.body.classList.toggle('admin-nav-mobile-open', open);
    sidebar.inert = !open;
    sidebar.setAttribute('aria-hidden', String(!open));
    backdrop.hidden = !open;
    button.setAttribute('aria-expanded', String(open));
    button.setAttribute('aria-label', open ? 'Cerrar menú' : 'Abrir menú');
    button.title = open ? 'Cerrar menú' : 'Abrir menú';
  };

  const setDesktopCollapsed = (isCollapsed) => {
    collapsed = isCollapsed;
    document.body.classList.toggle('admin-nav-collapsed', isCollapsed);
    sidebar.inert = false;
    sidebar.removeAttribute('aria-hidden');
    button.setAttribute('aria-expanded', String(!isCollapsed));
    button.setAttribute('aria-label', isCollapsed ? 'Expandir menú' : 'Contraer menú');
    button.title = isCollapsed ? 'Expandir menú' : 'Contraer menú';
    try { localStorage.setItem(collapsedKey, String(isCollapsed)); } catch (_) { /* almacenamiento opcional */ }
  };

  if (mobile.matches) setMobileOpen(false);
  else setDesktopCollapsed(collapsed);

  button.addEventListener('click', () => {
    if (mobile.matches) setMobileOpen(!document.body.classList.contains('admin-nav-mobile-open'));
    else setDesktopCollapsed(!document.body.classList.contains('admin-nav-collapsed'));
  });
  backdrop.addEventListener('click', () => setMobileOpen(false));
  sidebar.querySelectorAll('nav a').forEach((link) => link.addEventListener('click', () => {
    if (mobile.matches) setMobileOpen(false);
  }));
  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && document.body.classList.contains('admin-nav-mobile-open')) {
      setMobileOpen(false);
      button.focus();
    }
  });
  mobile.addEventListener('change', (event) => {
    document.body.classList.remove('admin-nav-mobile-open');
    if (event.matches) setMobileOpen(false);
    else setDesktopCollapsed(collapsed);
  });
})();
