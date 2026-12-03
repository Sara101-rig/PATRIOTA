(() => {
  document.querySelectorAll('[data-digits-only]').forEach((field) => {
    const maximum = Number(field.dataset.digitsOnly) || 10;
    field.addEventListener('input', () => {
      const digits = field.value.replace(/\D/g, '').slice(0, maximum);
      if (field.value !== digits) field.value = digits;
    });
  });
})();
