(() => {
  const items = document.querySelectorAll('[data-page-reveal], [data-about-reveal]');
  const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  if (reduced || !('IntersectionObserver' in window)) {
    items.forEach((item) => item.classList.add('is-in-view', 'is-visible'));
    return;
  }
  document.body.classList.add('patriota-page-reveal-ready', 'patriota-about-reveal-ready');
  const observer = new IntersectionObserver((entries, current) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return;
      entry.target.classList.add('is-in-view', 'is-visible');
      current.unobserve(entry.target);
    });
  }, { threshold: 0.12, rootMargin: '0px 0px -48px 0px' });
  items.forEach((item) => observer.observe(item));
})();
