(() => {
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  document.querySelectorAll('.seller-nav').forEach((nav) => {
    const pill = nav.querySelector('.seller-nav-pill');
    const links = [...nav.querySelectorAll('a')];
    if (!pill || links.length === 0) return;

    const activeLink = () => nav.querySelector('a.is-active') || links[0];
    const movePill = (link) => {
      if (!link) return;
      pill.style.height = `${link.offsetHeight}px`;
      pill.style.transform = `translateY(${link.offsetTop}px)`;
    };

    requestAnimationFrame(() => movePill(activeLink()));
    links.forEach((link) => {
      link.addEventListener('pointerenter', () => movePill(link));
      link.addEventListener('focus', () => movePill(link));
      link.addEventListener('click', () => {
        if (link.getAttribute('href')?.startsWith('#')) {
          links.forEach((item) => item.classList.toggle('is-active', item === link));
          movePill(link);
        }
      });
    });
    nav.addEventListener('pointerleave', () => movePill(activeLink()));
    nav.addEventListener('focusout', (event) => {
      if (!nav.contains(event.relatedTarget)) movePill(activeLink());
    });
    window.addEventListener('resize', () => movePill(activeLink()), { passive: true });
  });

  document.querySelectorAll('[data-count]').forEach((node) => {
    const target = Number((node.textContent || '0').replace(/[^0-9-]/g, ''));
    if (!Number.isFinite(target)) return;
    if (reduceMotion) {
      node.textContent = String(target);
      return;
    }
    const duration = 680;
    const start = performance.now();
    const tick = (now) => {
      const progress = Math.min(1, (now - start) / duration);
      const eased = 1 - Math.pow(1 - progress, 3);
      node.textContent = String(Math.round(target * eased));
      if (progress < 1) requestAnimationFrame(tick);
    };
    requestAnimationFrame(tick);
  });

  document.querySelectorAll('[data-chart-line]').forEach((line) => {
    const chart = line.closest('.dashboard-chart');
    const area = chart?.querySelector('[data-chart-area]');
    const dots = chart?.querySelectorAll('.dashboard-chart-dot');
    if (reduceMotion || typeof line.getTotalLength !== 'function') {
      if (area) area.style.opacity = '1';
      dots?.forEach((dot) => { dot.style.opacity = '1'; });
      return;
    }
    const length = line.getTotalLength();
    line.style.strokeDasharray = String(length);
    line.style.strokeDashoffset = String(length);
    if (area) area.style.transition = 'opacity .8s .25s ease';
    requestAnimationFrame(() => {
      line.style.transition = 'stroke-dashoffset 1.35s cubic-bezier(.2,.9,.2,1)';
      line.style.strokeDashoffset = '0';
      if (area) area.style.opacity = '1';
      dots?.forEach((dot, index) => {
        window.setTimeout(() => { dot.style.opacity = '1'; }, 220 + index * 70);
      });
    });
  });

  document.querySelectorAll('[data-status-bar]').forEach((bar, index) => {
    const value = Number(bar.dataset.value || 0);
    const total = Number(bar.dataset.total || 0);
    const width = total > 0 ? Math.min(100, Math.max(0, value / total * 100)) : 0;
    if (reduceMotion) {
      bar.style.width = `${width}%`;
      return;
    }
    window.setTimeout(() => { bar.style.width = `${width}%`; }, 120 + index * 100);
  });

  const kanban = document.querySelector('.dashboard-kanban');
  const toast = document.querySelector('.dashboard-toast');
  let toastTimer;
  const showToast = (message) => {
    if (!toast) return;
    toast.textContent = message;
    toast.classList.add('is-visible');
    window.clearTimeout(toastTimer);
    toastTimer = window.setTimeout(() => toast.classList.remove('is-visible'), 2600);
  };
  const escapeSelectorValue = (value) => window.CSS && typeof window.CSS.escape === 'function'
    ? window.CSS.escape(String(value))
    : String(value).replace(/[^a-zA-Z0-9_-]/g, '');
  const refreshLanes = () => {
    kanban?.querySelectorAll('.dashboard-lane').forEach((lane) => {
      const cards = lane.querySelectorAll('.dashboard-order-card');
      const count = lane.querySelector('[data-lane-count]');
      const empty = lane.querySelector('[data-lane-empty]');
      if (count) count.textContent = String(cards.length);
      if (empty) empty.hidden = cards.length > 0;
    });
  };
  const submitStatus = (orderId, nextStatus) => {
    if (!kanban || !orderId || !nextStatus) return;
    const escapedId = escapeSelectorValue(orderId);
    const card = kanban.querySelector(`[data-order-id="${escapedId}"]`);
    const currentStatus = card?.dataset.status;
    if (!card || currentStatus === nextStatus) return;
    if (card.dataset.locked === 'true') {
      showToast('Administración debe aprobar esta solicitud mayorista primero.');
      return;
    }
    if (currentStatus === 'ENTREGADO') {
      showToast('Un pedido entregado no puede retroceder.');
      return;
    }
    if (nextStatus === 'ENTREGADO' && currentStatus !== 'ENVIADO') {
      showToast('Primero marca el pedido como enviado.');
      return;
    }
    if (nextStatus === 'PENDIENTE' && currentStatus !== 'PENDIENTE') {
      showToast('El seguimiento no permite regresar a Por atender.');
      return;
    }
    const form = document.querySelector(`[data-followup-id="${escapedId}"]`);
    const submit = form?.querySelector('button[type="submit"]');
    const state = form?.querySelector('[name="estado"]');
    if (!form || !submit || submit.disabled || !state) {
      showToast('Este pedido aún no está habilitado para cambiar de estado.');
      return;
    }
    state.value = nextStatus;
    form.requestSubmit();
  };

  kanban?.querySelectorAll('.dashboard-order-card').forEach((card) => {
    card.addEventListener('dragstart', (event) => {
      if (card.dataset.locked === 'true') {
        event.preventDefault();
        showToast('Administración debe aprobar esta solicitud mayorista primero.');
        return;
      }
      event.dataTransfer?.setData('text/plain', card.dataset.orderId || '');
      if (event.dataTransfer) event.dataTransfer.effectAllowed = 'move';
      card.classList.add('is-dragging');
    });
    card.addEventListener('dragend', () => card.classList.remove('is-dragging'));
  });
  kanban?.querySelectorAll('.dashboard-lane').forEach((lane) => {
    lane.addEventListener('dragover', (event) => {
      event.preventDefault();
      lane.classList.add('is-drop-target');
      if (event.dataTransfer) event.dataTransfer.dropEffect = 'move';
    });
    lane.addEventListener('dragleave', (event) => {
      if (!lane.contains(event.relatedTarget)) lane.classList.remove('is-drop-target');
    });
    lane.addEventListener('drop', (event) => {
      event.preventDefault();
      lane.classList.remove('is-drop-target');
      submitStatus(event.dataTransfer?.getData('text/plain'), lane.dataset.lane);
    });
  });
  kanban?.querySelectorAll('[data-advance-order]').forEach((button) => {
    button.addEventListener('click', () => {
      const card = kanban.querySelector(`[data-order-id="${escapeSelectorValue(button.dataset.advanceOrder)}"]`);
      const next = card?.dataset.status === 'PENDIENTE' ? 'ENVIADO' : 'ENTREGADO';
      submitStatus(button.dataset.advanceOrder, next);
    });
  });
  refreshLanes();
})();
