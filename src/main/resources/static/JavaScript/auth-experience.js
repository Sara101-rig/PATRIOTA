(() => {
  document.querySelectorAll('[data-toggle-password]').forEach((button) => {
    button.addEventListener('click', () => {
      const input = document.getElementById(button.dataset.togglePassword);
      if (!input) return;
      const reveal = input.type === 'password';
      input.type = reveal ? 'text' : 'password';
      button.setAttribute('aria-label', reveal ? 'Ocultar contraseña' : 'Mostrar contraseña');
      button.setAttribute('aria-pressed', String(reveal));
    });
  });

  const turnOn = () => document.body.classList.add('on');
  const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const isLoginPage = document.body.classList.contains('auth-page--login');
  const intro = document.getElementById('patriota-awakening');

  if (intro) {
    const pageContent = document.querySelectorAll('[data-awakening-content]');
    const loginError = document.querySelector('.auth-message--error');
    const skipIntro = reducedMotion || loginError;

    const revealPage = () => {
      turnOn();
      pageContent.forEach((element) => element.removeAttribute('inert'));
    };

    if (skipIntro) {
      intro.remove();
      revealPage();
    } else {
      pageContent.forEach((element) => element.setAttribute('inert', ''));
      intro.hidden = false;
      window.requestAnimationFrame(() => document.body.classList.add('awakening-running'));
      window.setTimeout(() => {
        turnOn();
        intro.classList.add('is-exiting');
        window.setTimeout(() => {
          intro.remove();
          pageContent.forEach((element) => element.removeAttribute('inert'));
        }, 1000);
      }, 5200);
    }
  } else if (isLoginPage) {
    turnOn();
  } else {
    document.querySelector('.auth-cord')?.addEventListener('click', turnOn);
    if (reducedMotion) turnOn();
    else window.setTimeout(turnOn, 1500);
  }
})();
