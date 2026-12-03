(() => {
  const filterButtons = [...document.querySelectorAll('.seller-filters [data-filter]')];
  const rows = [...document.querySelectorAll('.seller-order-row')];
  const search = document.getElementById('pedido-search');
  const noResults = document.querySelector('.seller-no-results');
  const details = [...document.querySelectorAll('.seller-detail-card')];
  const pageSummary = document.getElementById('seller-page-summary');
  const pageNumber = document.getElementById('seller-page-number');
  const previousPage = document.getElementById('seller-page-prev');
  const nextPage = document.getElementById('seller-page-next');
  const pagination = document.querySelector('.seller-pagination');
  const pageSize = 4;
  let currentPage = 1;

  const applyFilter = (filter, resetPage = true) => {
    if (resetPage) currentPage = 1;
    filterButtons.forEach((button) => button.classList.toggle('is-active', button.dataset.filter === filter));
    const query = (search?.value || '').trim().toLocaleLowerCase('es');
    const matchingRows = rows.filter((row) => {
      const typeMatches = filter === 'TODOS'
        || (filter === 'MAYORISTA' ? row.dataset.kind === 'MAYORISTA' : row.dataset.status === filter);
      const textMatches = (row.dataset.search || '').toLocaleLowerCase('es').includes(query);
      return typeMatches && textMatches;
    });
    const pageCount = Math.max(1, Math.ceil(matchingRows.length / pageSize));
    currentPage = Math.min(currentPage, pageCount);
    const firstIndex = (currentPage - 1) * pageSize;
    const visibleRows = new Set(matchingRows.slice(firstIndex, firstIndex + pageSize));
    rows.forEach((row) => { row.hidden = !visibleRows.has(row); });
    const firstVisibleButton = matchingRows[firstIndex]?.querySelector('[data-detail-target]');
    if (firstVisibleButton) {
      const targetId = firstVisibleButton.dataset.detailTarget;
      details.forEach((detail) => detail.classList.toggle('is-selected', detail.id === targetId));
      rows.forEach((row) => row.classList.toggle('is-selected', row.contains(firstVisibleButton)));
      document.querySelectorAll('[data-detail-target]').forEach((button) => button.setAttribute('aria-pressed', String(button === firstVisibleButton)));
    }
    if (noResults) noResults.hidden = matchingRows.length !== 0;
    if (pageSummary) pageSummary.textContent = matchingRows.length
      ? `Mostrando ${firstIndex + 1} - ${Math.min(firstIndex + pageSize, matchingRows.length)} de ${matchingRows.length} pedidos`
      : 'No hay pedidos para mostrar';
    if (pageNumber) pageNumber.textContent = String(currentPage);
    if (previousPage) previousPage.disabled = currentPage <= 1;
    if (nextPage) nextPage.disabled = currentPage >= pageCount;
    if (pagination) pagination.hidden = matchingRows.length <= pageSize;
  };

  filterButtons.forEach((button) => button.addEventListener('click', () => applyFilter(button.dataset.filter)));
  const requestedFilter = new URLSearchParams(window.location.search).get('estado');
  if (requestedFilter && filterButtons.some((button) => button.dataset.filter === requestedFilter)) {
    applyFilter(requestedFilter);
  }
  search?.addEventListener('input', () => {
    const active = document.querySelector('.seller-filters [data-filter].is-active');
    applyFilter(active?.dataset.filter || 'TODOS');
  });
  previousPage?.addEventListener('click', () => {
    if (currentPage <= 1) return;
    currentPage -= 1;
    const active = document.querySelector('.seller-filters [data-filter].is-active');
    applyFilter(active?.dataset.filter || 'TODOS', false);
  });
  nextPage?.addEventListener('click', () => {
    currentPage += 1;
    const active = document.querySelector('.seller-filters [data-filter].is-active');
    applyFilter(active?.dataset.filter || 'TODOS', false);
  });

  document.querySelectorAll('[data-filter-link]').forEach((link) => link.addEventListener('click', () => {
    const filter = link.dataset.filterLink;
    if (filter) applyFilter(filter);
  }));

  document.querySelectorAll('[data-focus-search]').forEach((link) => link.addEventListener('click', () => {
    window.setTimeout(() => search?.focus(), 0);
  }));

  document.querySelectorAll('[data-detail-target]').forEach((button) => button.addEventListener('click', () => {
    const targetId = button.dataset.detailTarget;
    details.forEach((detail) => detail.classList.toggle('is-selected', detail.id === targetId));
    const workspace = button.closest('.seller-workspace');
    const detailPanel = workspace?.querySelector('.seller-details');
    if (detailPanel?.classList.contains('seller-details--hidden')) {
      detailPanel.classList.remove('seller-details--hidden');
      detailPanel.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
    document.querySelectorAll('[data-detail-target]').forEach((other) => {
      other.setAttribute('aria-pressed', String(other === button));
      other.closest('tr')?.classList.toggle('is-selected', other === button);
    });
  }));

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

  const firstButton = document.querySelector('[data-detail-target]');
  if (firstButton) firstButton.closest('tr')?.classList.add('is-selected');
})();
