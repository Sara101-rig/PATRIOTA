import * as THREE from 'https://cdn.jsdelivr.net/npm/three@0.187.0/build/three.module.js';
import { OrbitControls } from 'https://cdn.jsdelivr.net/npm/three@0.187.0/examples/jsm/controls/OrbitControls.js';
import { GLTFLoader } from 'https://cdn.jsdelivr.net/npm/three@0.187.0/examples/jsm/loaders/GLTFLoader.js';

const items = [
  { name: 'Sudadera táctica', category: 'SUDADERAS TÁCTICAS', ref: 'DEMO-01', kind: 'hoodie' },
  { name: 'Chaqueta de campaña', category: 'CHAQUETAS MILITARES', ref: 'DEMO-02', kind: 'jacket' },
  { name: 'Camiseta deportiva', category: 'CAMISETAS DEPORTIVAS', ref: 'DEMO-03', kind: 'shirt' },
  { name: 'Uniforme de combate', category: 'UNIFORMES DE COMBATE', ref: 'DEMO-04', kind: 'combat' },
  { name: 'Licra térmica', category: 'LICRAS TÉRMICAS', ref: 'DEMO-05', kind: 'thermal' },
  { name: 'Camiseta manga larga', category: 'CAMISETAS MANGA LARGA', ref: 'DEMO-06', kind: 'long' },
  { name: 'Conjunto deportivo', category: 'CONJUNTOS DEPORTIVOS', ref: 'DEMO-07', kind: 'set' }
];
const canvas = document.querySelector('#patriota-carousel');
const modal = document.querySelector('[data-vitrina-modal]');
if (!canvas || !modal) throw new Error('No se encontró la vitrina 3D.');

const palette = new THREE.Color('#4d5937');
const loader = new GLTFLoader();
const scene = new THREE.Scene();
const camera = new THREE.PerspectiveCamera(30, 1, 0.1, 100);
camera.position.set(0, .78, 6.2);
const renderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: true });
renderer.setPixelRatio(Math.min(devicePixelRatio, 1.8));
renderer.outputColorSpace = THREE.SRGBColorSpace;
renderer.toneMapping = THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = 1.12;
scene.add(new THREE.HemisphereLight(0xe5e1ce, 0x171a14, 2.0));
const key = new THREE.DirectionalLight(0xffe7aa, 3.1); key.position.set(-3, 6, 6); scene.add(key);
const rim = new THREE.DirectionalLight(0xc2d0e7, 2.4); rim.position.set(4, 3, -5); scene.add(rim);
const floor = new THREE.Mesh(new THREE.CircleGeometry(6, 64), new THREE.MeshStandardMaterial({ color: 0x24271f, roughness: .77, metalness: .12, transparent: true, opacity: .24 }));
floor.rotation.x = -Math.PI / 2; floor.position.y = -1.25; floor.scale.set(1, .42, 1); scene.add(floor);
const carousel = new THREE.Group(); scene.add(carousel);
let currentModel = null;
let outgoingModels = [];

function fabric(color = palette) { return new THREE.MeshStandardMaterial({ color, roughness: .76, metalness: .02 }); }
function addBox(parent, material, size, position, bevel = false) {
  const geometry = bevel ? new THREE.BoxGeometry(...size, 3, 3, 3) : new THREE.BoxGeometry(...size);
  const mesh = new THREE.Mesh(geometry, material); mesh.position.set(...position); parent.add(mesh); return mesh;
}
function makeGarment(item, color) {
  const root = new THREE.Group();
  const cloth = fabric(color);
  const trim = new THREE.MeshStandardMaterial({ color: 0x20231d, roughness: .62, metalness: .12 });
  const gold = new THREE.MeshStandardMaterial({ color: 0xc2a64e, metalness: .55, roughness: .35 });
  const shirt = ['shirt', 'thermal', 'long'].includes(item.kind);
  const torsoShape = new THREE.Shape();
  torsoShape.moveTo(-.47, -.73); torsoShape.lineTo(.47, -.73); torsoShape.lineTo(.45, .42);
  torsoShape.lineTo(.26, .66); torsoShape.lineTo(.16, .73); torsoShape.lineTo(-.16, .73);
  torsoShape.lineTo(-.26, .66); torsoShape.lineTo(-.45, .42); torsoShape.closePath();
  const bodyGeometry = new THREE.ExtrudeGeometry(torsoShape, { depth: .3, bevelEnabled: true, bevelSegments: 3, steps: 1, bevelSize: .035, bevelThickness: .035 });
  bodyGeometry.translate(0, 0, -.15);
  const body = new THREE.Mesh(bodyGeometry, cloth); body.position.y = .08; root.add(body);
  const sleeveLength = item.kind === 'shirt' ? .68 : .9;
  for (const side of [-1, 1]) {
    const sleeve = new THREE.Mesh(new THREE.CylinderGeometry(.115, .145, sleeveLength, 20, 1), cloth);
    sleeve.position.set(side * .53, -.02, 0); sleeve.rotation.z = -side * .18; root.add(sleeve);
    const cuff = new THREE.Mesh(new THREE.CylinderGeometry(.13, .13, .11, 20), trim);
    cuff.position.set(side * .61, -.47, 0); cuff.rotation.z = -side * .18; root.add(cuff);
    if (item.kind === 'combat' || item.kind === 'jacket') {
      const pocket = addBox(root, trim, [.17, .18, .035], [side * .29, .23, .19]);
      pocket.material = trim;
      addBox(root, gold, [.105, .014, .018], [side * .29, .18, .215]);
    }
  }
  const collar = new THREE.Mesh(new THREE.TorusGeometry(.19, .045, 10, 32), trim);
  collar.rotation.x = Math.PI / 2; collar.position.set(0, .79, 0); root.add(collar);
  if (!shirt) {
    const hood = new THREE.Mesh(new THREE.SphereGeometry(.22, 24, 18), cloth);
    hood.scale.set(1, .82, .74); hood.position.set(0, .73, -.2); root.add(hood);
  }
  if (item.kind !== 'shirt' && item.kind !== 'thermal') {
    addBox(root, trim, [.025, 1.1, .025], [0, .05, .19]);
    for (const side of [-1, 1]) addBox(root, trim, [.24, .18, .045], [side * .25, -.36, .2]);
  }
  if (item.kind === 'set' || item.kind === 'combat') {
    const legGeometry = new THREE.CylinderGeometry(.18, .15, .72, 20);
    for (const side of [-1, 1]) { const leg = new THREE.Mesh(legGeometry, cloth); leg.position.set(side * .25, -1.27, 0); root.add(leg); }
    addBox(root, trim, [.48, .11, .31], [0, -.84, 0]);
    if (item.kind === 'combat') { for (const side of [-1, 1]) addBox(root, trim, [.16, .18, .04], [side * .25, -1.12, .18]); }
  }
  // Insignia provisional, sin texto comercial definitivo.
  const badge = new THREE.Mesh(new THREE.BoxGeometry(.15, .15, .025), gold); badge.position.set(.23, .38, .19); root.add(badge);
  const star = new THREE.Mesh(new THREE.OctahedronGeometry(.052, 0), trim); star.position.set(.23, .38, .211); root.add(star);
  cloth.userData.patriotaFabric = true;
  root.userData.cloth = cloth;
  return root;
}
function makeModel(item, color, onReady) {
  const model = new THREE.Group();
  if (item.model) {
    loader.load(item.model, gltf => { model.clear(); model.add(gltf.scene); onReady?.(model); }, undefined, () => model.add(makeGarment(item, color)));
  } else model.add(makeGarment(item, color));
  return model;
}
const controls = new OrbitControls(camera, canvas);
controls.enableRotate = false; controls.enablePan = false; controls.enableDamping = true; controls.dampingFactor = .075;
controls.minDistance = 3.8; controls.maxDistance = 9.5; controls.target.set(0, -.08, 0);
let current = 0, targetRotation = 0, pointerDown = false, previousX = 0;
let lastInteraction = performance.now();
const selectedColors = items.map(() => "#4d5937");
const reducedMotion = matchMedia('(prefers-reduced-motion: reduce)').matches;
function updateCaption() {
  const item = items[current];
  document.querySelector('[data-vitrina-name]').textContent = item.name;
  document.querySelector('[data-vitrina-category]').textContent = item.category;
  document.querySelector('[data-vitrina-description]').textContent = 'Modelo provisional de demostración. Explora su forma y selecciona un color.';
  document.querySelector('[data-vitrina-reference]').textContent = 'REF. ' + item.ref;
  document.querySelector('[data-vitrina-current]').textContent = String(current + 1).padStart(2, '0');
  document.querySelectorAll('[data-vitrina-product]').forEach(button => {
    const selected = Number(button.dataset.vitrinaProduct) === current;
    button.classList.toggle('is-selected', selected);
    button.setAttribute('aria-pressed', String(selected));
  });
  document.querySelectorAll('[data-vitrina-color]').forEach(b => b.classList.toggle('is-selected', b.dataset.vitrinaColor.toLowerCase() === selectedColors[current].toLowerCase()));
}
function installModel(item, color) {
  if (currentModel) {
    currentModel.userData.transitionStart = performance.now();
    currentModel.userData.transitionOut = true;
    outgoingModels.push(currentModel);
  }
  currentModel = makeModel(item, new THREE.Color(color));
  currentModel.rotation.y = targetRotation;
  currentModel.scale.setScalar(.84);
  currentModel.position.y = -.12;
  currentModel.userData.transitionStart = performance.now();
  currentModel.userData.transitionOut = false;
  carousel.add(currentModel);
}
function selectItem(index) {
  current = (index + items.length) % items.length;
  targetRotation = 0;
  installModel(items[current], selectedColors[current]);
  updateCaption();
  lastInteraction = performance.now();
}
function step(dir) { selectItem(current + dir); }
document.querySelector('[data-vitrina-prev]').addEventListener('click', () => step(-1));
document.querySelector('[data-vitrina-next]').addEventListener('click', () => step(1));
document.querySelectorAll('[data-vitrina-product]').forEach(button => button.addEventListener('click', () => selectItem(Number(button.dataset.vitrinaProduct))));
canvas.addEventListener('pointerdown', e => { pointerDown = true; previousX = e.clientX; lastInteraction = performance.now(); canvas.setPointerCapture(e.pointerId); });
canvas.addEventListener('pointermove', e => { if (!pointerDown || !currentModel) return; const dx = e.clientX - previousX; previousX = e.clientX; targetRotation += dx * .009; lastInteraction = performance.now(); });
canvas.addEventListener('pointerup', () => { pointerDown = false; });
canvas.addEventListener('pointercancel', () => { pointerDown = false; });
canvas.addEventListener('keydown', e => { if (e.key === 'ArrowLeft') { e.preventDefault(); step(-1); } if (e.key === 'ArrowRight') { e.preventDefault(); step(1); } });
function resize(r, c, cam) { const box = c.getBoundingClientRect(); if (!box.width || !box.height) return; r.setSize(box.width, box.height, false); cam.aspect = box.width / box.height; cam.updateProjectionMatrix(); }
function applyColor(hex) {
  selectedColors[current] = hex;
  installModel(items[current], hex);
  updateCaption();
}
document.querySelectorAll('[data-vitrina-color]').forEach(button => button.addEventListener('click', () => {
  document.querySelectorAll('[data-vitrina-color]').forEach(b => b.classList.toggle('is-selected', b === button));
  applyColor(button.dataset.vitrinaColor);
}));
selectItem(0);
let detailRenderer, detailScene, detailCamera, detailControls, detailGarment;
const detailCanvas = document.querySelector('#patriota-detail');
function openDetail() {
  const item = items[current]; document.querySelector('[data-vitrina-modal-name]').textContent = item.name;
  modal.showModal();
  if (!detailRenderer) {
    detailScene = new THREE.Scene(); detailCamera = new THREE.PerspectiveCamera(36, 1, .1, 100); detailCamera.position.set(0, .7, 5.5);
    detailRenderer = new THREE.WebGLRenderer({ canvas: detailCanvas, alpha: true, antialias: true }); detailRenderer.setPixelRatio(Math.min(devicePixelRatio, 1.8)); detailRenderer.outputColorSpace = THREE.SRGBColorSpace; detailRenderer.toneMapping = THREE.ACESFilmicToneMapping;
    detailScene.add(new THREE.HemisphereLight(0xf4e8c9, 0x20231a, 2.3)); const l1 = new THREE.DirectionalLight(0xffe9b1, 3.4); l1.position.set(-3, 5, 5); detailScene.add(l1); const l2 = new THREE.DirectionalLight(0xaab9d0, 2); l2.position.set(4, 2, -4); detailScene.add(l2);
    detailControls = new OrbitControls(detailCamera, detailCanvas); detailControls.enableDamping = true; detailControls.dampingFactor = .06; detailControls.enablePan = false; detailControls.minDistance = 3.2; detailControls.maxDistance = 8; detailControls.target.set(0, -.05, 0);
  }
  if (detailGarment) detailScene.remove(detailGarment);
  detailGarment = makeModel(item, new THREE.Color(selectedColors[current])); detailScene.add(detailGarment); detailControls.reset();
  requestAnimationFrame(() => resize(detailRenderer, detailCanvas, detailCamera));
}
document.querySelector('[data-vitrina-open]').addEventListener('click', openDetail);
document.querySelector('[data-vitrina-close]').addEventListener('click', () => modal.close());
modal.addEventListener('click', e => { if (e.target === modal) modal.close(); });
const zoomButton = document.querySelector('[data-vitrina-zoom]');
let zoomed = false;
zoomButton.addEventListener('click', () => { zoomed = !zoomed; camera.zoom = zoomed ? 1.25 : 1; camera.updateProjectionMatrix(); zoomButton.setAttribute('aria-pressed', String(zoomed)); zoomButton.textContent = zoomed ? 'Alejar' : 'Acercar'; lastInteraction = performance.now(); });
const fullscreenButton = document.querySelector('[data-vitrina-fullscreen]');
fullscreenButton.addEventListener('click', async () => { try { if (document.fullscreenElement) await document.exitFullscreen(); else await canvas.parentElement.requestFullscreen(); } catch (error) { console.warn('No se pudo activar la pantalla completa.', error); } });
document.addEventListener('fullscreenchange', () => { fullscreenButton.textContent = document.fullscreenElement ? '⛶  Salir de pantalla completa' : '⛶  Ver en pantalla completa'; resize(renderer, canvas, camera); });
const ro = new ResizeObserver(() => { resize(renderer, canvas, camera); if (detailRenderer && modal.open) resize(detailRenderer, detailCanvas, detailCamera); });
ro.observe(canvas.parentElement);
function animate() {
  requestAnimationFrame(animate);
  const now = performance.now();
  if (currentModel) {
    currentModel.rotation.y = THREE.MathUtils.lerp(currentModel.rotation.y, targetRotation, reducedMotion ? .34 : .12);
    const progress = THREE.MathUtils.clamp((now - currentModel.userData.transitionStart) / (reducedMotion ? 0 : 360), 0, 1);
    const eased = 1 - (1 - progress) ** 3;
    currentModel.scale.setScalar(.84 + .16 * eased);
    currentModel.position.y = -.12 + .12 * eased + Math.sin(now * .0014) * .025;
  }
  outgoingModels = outgoingModels.filter(model => {
    const progress = THREE.MathUtils.clamp((now - model.userData.transitionStart) / (reducedMotion ? 0 : 260), 0, 1);
    model.scale.setScalar(Math.max(.001, 1 - progress));
    if (progress >= 1) { carousel.remove(model); return false; }
    return true;
  });
  controls.update(); renderer.render(scene, camera);
  if (detailRenderer && modal.open) { detailControls.update(); detailRenderer.render(detailScene, detailCamera); }
}
try { resize(renderer, canvas, camera); animate(); }
catch (error) { console.error(error); canvas.insertAdjacentHTML('afterend', '<p class="vitrina3d__error">No se pudo iniciar la vista 3D en este navegador.</p>'); }



