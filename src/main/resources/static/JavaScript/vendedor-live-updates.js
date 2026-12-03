(() => {
  const panel = document.getElementById('resumen');
  const endpoint = panel?.dataset.liveCountUrl;
  if (!panel || !endpoint) return;

  let totalConocido = Number(panel.dataset.liveOrderCount || 0);
  let comprobando = false;
  let cambioPendiente = false;
  let aviso;

  const hayEdicionPendiente = () => {
    if (document.activeElement?.matches('input, textarea, select')) return true;
    return [...panel.querySelectorAll('form')].some((form) =>
      [...form.elements].some((control) => control.name && 'defaultValue' in control && control.value !== control.defaultValue)
    );
  };

  const mostrarAviso = (texto) => {
    if (!aviso) {
      aviso = document.createElement('div');
      aviso.className = 'seller-live-update-toast';
      aviso.setAttribute('role', 'status');
      aviso.setAttribute('aria-live', 'polite');
      document.body.append(aviso);
    }
    aviso.textContent = texto;
    aviso.classList.add('is-visible');
  };

  const aplicarActualizacion = () => {
    if (hayEdicionPendiente()) {
      cambioPendiente = true;
      mostrarAviso('Hay nuevos pedidos. Actualizaremos la bandeja al terminar tu edición.');
      return;
    }
    mostrarAviso('Nuevos pedidos recibidos. Actualizando la bandeja…');
    window.setTimeout(() => window.location.reload(), 650);
  };

  const consultar = async () => {
    if (comprobando || document.visibilityState === 'hidden') return;
    comprobando = true;
    try {
      const response = await fetch(endpoint, {
        method: 'GET',
        credentials: 'same-origin',
        cache: 'no-store',
        headers: { Accept: 'application/json' }
      });
      if (!response.ok) return;
      const data = await response.json();
      const nuevoTotal = Number(data.totalPedidos);
      if (!Number.isFinite(nuevoTotal)) return;
      if (nuevoTotal !== totalConocido) {
        totalConocido = nuevoTotal;
        cambioPendiente = true;
      }
      if (cambioPendiente) aplicarActualizacion();
    } catch (_) {
      // Una interrupción temporal no afecta el panel; se vuelve a intentar en el próximo intervalo.
    } finally {
      comprobando = false;
    }
  };

  window.setInterval(consultar, 12000);
  window.addEventListener('focusout', () => {
    if (cambioPendiente) window.setTimeout(consultar, 300);
  });
  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible') consultar();
  });
})();
