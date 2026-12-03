(() => {
  const stage = document.querySelector('.vitrina3d__stage--interactive');
  if (!stage) return;

  const items = [
    {
      name: 'Camiseta Deportiva',
      category: 'BLANCO / ROJO',
      reference: 'PAT-001',
      price: '$ 20.000',
      color: 'Blanco / Rojo',
      colorValue: '#e8e5dd',
      description: 'Camiseta deportiva con franja roja y detalles negros, confeccionada para entrenar.'
    },
    {
      name: 'Polo Táctico Militar',
      category: 'VERDE MILITAR / CAMUFLADO',
      reference: 'PAT-002',
      price: '$ 30.000',
      color: 'Verde militar / camuflado',
      colorValue: '#263b27',
      description: 'Polo verde militar de manga larga con mangas estampadas en camuflado.'
    }
  ];

  const buttons = [...stage.querySelectorAll('[data-vitrina-item]')];
  const viewer = stage.querySelector('.vitrina3d__viewer--interactive');
  const garment = stage.querySelector('[data-vitrina-drag]');
  const details = {
    reference: stage.querySelector('[data-vitrina-reference]'),
    name: stage.querySelector('[data-vitrina-name]'),
    category: stage.querySelector('[data-vitrina-category]'),
    description: stage.querySelector('[data-vitrina-description]'),
    price: stage.querySelector('[data-vitrina-price]'),
    color: stage.querySelector('[data-vitrina-color-name]'),
    swatch: stage.querySelector('.vitrina3d__color-chip i'),
    current: stage.querySelector('[data-vitrina-current]'),
    catalog: stage.querySelector('[data-vitrina-catalog-link]')
  };
  if (!viewer || !garment) return;

  let selected = 0;
  let transitionTimer;
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  function choose(index) {
    index = (index + items.length) % items.length;
    if (index === selected) return;
    const direction = index > selected || (selected === items.length - 1 && index === 0) ? 1 : -1;
    selected = index;
    const item = items[index];
    window.clearTimeout(transitionTimer);
    viewer.classList.remove('is-arriving', 'is-leaving', 'is-flashing');

    buttons.forEach((button, buttonIndex) => {
      const active = buttonIndex === index;
      button.classList.toggle('is-selected', active);
      button.setAttribute('aria-pressed', String(active));
    });

    const updateDetails = () => {
      viewer.dataset.activeItem = String(index);
      details.reference.textContent = `REF. ${item.reference}`;
      details.name.textContent = item.name;
      details.category.textContent = item.category;
      details.description.textContent = item.description;
      details.price.textContent = item.price;
      details.color.textContent = item.color;
      details.swatch.style.setProperty('--vitrina-swatch', item.colorValue);
      details.catalog.href = `/catalogo?q=${encodeURIComponent(item.reference)}`;
      details.current.textContent = String(index + 1).padStart(2, '0');
    };

    if (reduceMotion) {
      updateDetails();
      viewer.classList.add('is-flashing');
      return;
    }
    viewer.style.setProperty('--vitrina-exit-x', `${direction * -54}px`);
    viewer.style.setProperty('--vitrina-enter-x', `${direction * 54}px`);
    viewer.classList.add('is-leaving');
    transitionTimer = window.setTimeout(() => {
      updateDetails();
      viewer.classList.remove('is-leaving');
      viewer.classList.add('is-arriving', 'is-flashing');
      requestAnimationFrame(() => {
        requestAnimationFrame(() => viewer.classList.remove('is-arriving'));
      });
      window.setTimeout(() => viewer.classList.remove('is-flashing'), 650);
    }, 250);
  }

  buttons.forEach(button => button.addEventListener('click', () => choose(Number(button.dataset.vitrinaItem))));
  stage.querySelector('[data-vitrina-prev]')?.addEventListener('click', () => choose(selected - 1));
  stage.querySelector('[data-vitrina-next]')?.addEventListener('click', () => choose(selected + 1));

})();
