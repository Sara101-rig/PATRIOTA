(() => {
  const carousel = document.querySelector('[data-home-carousel]');
  if (!carousel) return;

  const slides = [...carousel.querySelectorAll('[data-home-slide]')];
  const dots = [...carousel.querySelectorAll('[data-home-dot]')];
  if (slides.length < 2) return;

  let current = 0;
  let timer;
  const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  const show = (index) => {
    current = (index + slides.length) % slides.length;
    slides.forEach((slide, i) => {
      const active = i === current;
      slide.hidden = !active;
      slide.classList.toggle('is-active', active);
      slide.setAttribute('aria-hidden', String(!active));
    });
    dots.forEach((dot, i) => {
      const active = i === current;
      dot.classList.toggle('is-active', active);
      dot.setAttribute('aria-pressed', String(active));
    });
  };

  const stop = () => window.clearInterval(timer);
  const start = () => {
    stop();
    if (!reducedMotion) timer = window.setInterval(() => show(current + 1), 7000);
  };

  carousel.querySelector('[data-home-prev]')?.addEventListener('click', () => { show(current - 1); start(); });
  carousel.querySelector('[data-home-next]')?.addEventListener('click', () => { show(current + 1); start(); });
  dots.forEach((dot) => dot.addEventListener('click', () => { show(Number(dot.dataset.homeDot)); start(); }));
  carousel.addEventListener('mouseenter', stop);
  carousel.addEventListener('mouseleave', start);
  carousel.addEventListener('focusin', stop);
  carousel.addEventListener('focusout', (event) => {
    if (!carousel.contains(event.relatedTarget)) start();
  });
  carousel.addEventListener('keydown', (event) => {
    if (event.key === 'ArrowLeft') { event.preventDefault(); show(current - 1); start(); }
    if (event.key === 'ArrowRight') { event.preventDefault(); show(current + 1); start(); }
  });
  document.addEventListener('visibilitychange', () => document.hidden ? stop() : start());

  start();
})();
