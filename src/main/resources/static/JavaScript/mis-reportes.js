(() => {
  const tabs = [...document.querySelectorAll('[data-failure-filter]')];
  const cards = [...document.querySelectorAll('.my-failure-card')];
  const panel = document.getElementById('failure-list');
  const empty = document.getElementById('failure-filter-empty');
  if (!tabs.length || !panel) return;

  tabs.forEach((tab) => tab.addEventListener('click', () => {
    const historyOnly = tab.dataset.failureFilter === 'history';
    tabs.forEach((item) => {
      const active = item === tab;
      item.classList.toggle('is-active', active);
      item.setAttribute('aria-selected', String(active));
    });
    panel.setAttribute('aria-labelledby', tab.id);
    let visible = 0;
    cards.forEach((card) => {
      const show = !historyOnly || card.dataset.reportState === 'RESPONDIDO';
      card.hidden = !show;
      if (show) visible++;
    });
    if (empty) empty.hidden = visible !== 0;
  }));
})();
