(() => {
  const input = document.getElementById('foto');
  const zone = document.getElementById('fall-upload-zone');
  const name = document.getElementById('fall-upload-name');
  const hint = document.getElementById('fall-upload-hint');
  if (!input || !zone || !name || !hint) return;

  const showFile = (file) => {
    if (!file) {
      name.textContent = 'Seleccionar archivo';
      hint.textContent = 'o arrastra tu imagen aquí';
      return;
    }
    name.textContent = file.name;
    hint.textContent = `${(file.size / 1024 / 1024).toFixed(2)} MB · Foto lista para enviar`;
  };

  input.addEventListener('change', () => showFile(input.files[0]));
  ['dragenter', 'dragover'].forEach((eventName) => zone.addEventListener(eventName, (event) => {
    event.preventDefault();
    zone.classList.add('is-dragging');
  }));
  ['dragleave', 'drop'].forEach((eventName) => zone.addEventListener(eventName, (event) => {
    event.preventDefault();
    zone.classList.remove('is-dragging');
  }));
  zone.addEventListener('drop', (event) => {
    const [file] = event.dataTransfer.files;
    if (!file) return;
    const allowed = ['image/jpeg', 'image/png', 'image/webp'];
    if (!allowed.includes(file.type) || file.size > 8 * 1024 * 1024) {
      name.textContent = 'Archivo no válido';
      hint.textContent = 'Usa JPG, PNG o WEBP de máximo 8 MB.';
      return;
    }
    const transfer = new DataTransfer();
    transfer.items.add(file);
    input.files = transfer.files;
    showFile(file);
  });
})();
