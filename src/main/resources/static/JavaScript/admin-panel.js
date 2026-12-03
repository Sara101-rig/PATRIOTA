(() => {
  const menuButton = document.querySelector('.seller-menu-toggle');
  const sidebar = document.querySelector('.seller-sidebar');
  const backdrop = document.querySelector('.seller-sidebar-backdrop');
  const closeButton = document.querySelector('[data-sidebar-close]');
  const compactViewport = window.matchMedia('(max-width: 860px)');
  const setMobileMenu = (open) => {
    sidebar?.classList.toggle('is-open', open);
    backdrop?.classList.toggle('is-visible', open);
    menuButton?.setAttribute('aria-expanded', String(open));
    menuButton?.setAttribute('aria-label', open ? 'Cerrar menú' : 'Abrir menú');
  };
  const setDesktopMenuState = () => {
    const isCollapsed = document.body.classList.contains('is-sidebar-collapsed');
    menuButton?.setAttribute('aria-expanded', String(!isCollapsed));
    menuButton?.setAttribute('aria-label', isCollapsed ? 'Expandir menú' : 'Contraer menú');
  };
  if (compactViewport.matches) setMobileMenu(false);
  else setDesktopMenuState();
  menuButton?.addEventListener('click', () => {
    if (compactViewport.matches) {
      setMobileMenu(!sidebar?.classList.contains('is-open'));
      return;
    }
    const isCollapsed = document.body.classList.toggle('is-sidebar-collapsed');
    menuButton.setAttribute('aria-expanded', String(!isCollapsed));
    menuButton.setAttribute('aria-label', isCollapsed ? 'Expandir menú' : 'Contraer menú');
  });
  backdrop?.addEventListener('click', () => setMobileMenu(false));
  closeButton?.addEventListener('click', () => setMobileMenu(false));
  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && sidebar?.classList.contains('is-open')) {
      setMobileMenu(false);
      menuButton?.focus();
    }
  });
  sidebar?.querySelectorAll('.seller-nav a').forEach((link) => link.addEventListener('click', () => {
    if (compactViewport.matches) setMobileMenu(false);
  }));
  window.addEventListener('resize', () => {
    if (compactViewport.matches) {
      setMobileMenu(false);
      return;
    }
    sidebar?.classList.remove('is-open');
    backdrop?.classList.remove('is-visible');
    setDesktopMenuState();
  }, { passive: true });
})();
