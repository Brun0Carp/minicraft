// LinkCraft: permite abrir el juego sin conexión. Con internet siempre se usa la versión más nueva.
const CACHE = 'linkcraft-1';
const CDN = 'https://cdn.jsdelivr.net/npm/three@0.160.0/';
const LIBS = ['build/three.module.js', 'examples/jsm/controls/PointerLockControls.js', 'examples/jsm/utils/BufferGeometryUtils.js'].map((f) => CDN + f);
const FONTS = 'https://fonts.googleapis.com/css2?family=Pixelify+Sans:wght@400;600;700&family=Caveat:wght@500;700&display=swap';
const LOCAL = ['./', 'manifest.webmanifest', 'icons/icon-192.png', 'icons/icon-512.png', 'icons/apple-touch-icon.png'];
self.addEventListener('install', (e) => {
  self.skipWaiting();
  e.waitUntil(caches.open(CACHE).then(async (c) => {
    await c.addAll([...LOCAL, ...LIBS]);
    // las fuentes son opcionales: si fallan, el juego usa las del sistema
    try { const r = await fetch(FONTS); if (r.ok) { const css = await r.clone().text(); await c.put(FONTS, r); await Promise.all([...css.matchAll(/url\((https:[^)]+)\)/g)].map((m) => c.add(m[1]).catch(() => {}))); } } catch {}
  }));
});
self.addEventListener('activate', (e) => e.waitUntil(caches.keys().then((k) => Promise.all(k.filter((n) => n.startsWith('linkcraft-') && n !== CACHE).map((n) => caches.delete(n)))).then(() => self.clients.claim())));
self.addEventListener('fetch', (e) => {
  const r = e.request, u = new URL(r.url); if (r.method !== 'GET' || u.pathname.endsWith('.apk')) return;
  const page = r.mode === 'navigate';
  if (page || u.origin === location.origin) {      // primero la red (5 s como máximo); si falla, lo guardado
    e.respondWith((async () => {
      const c = await caches.open(CACHE), key = page ? './' : r;
      const net = fetch(r).then((q) => { if (q.ok) e.waitUntil(c.put(key, q.clone())); return q; });
      net.catch(() => {});
      const old = await c.match(key); if (!old) return net;
      return Promise.race([net.then((q) => (q.ok ? q : old)).catch(() => old), new Promise((f) => setTimeout(() => f(old), 5000))]);
    })());
  } else if (u.href.startsWith(CDN) || /(^|\.)(googleapis|gstatic)\.com$/.test(u.hostname)) {
    e.respondWith(caches.open(CACHE).then(async (c) => { const old = await c.match(r.url); if (old) return old; const q = await fetch(r); if (q.ok) e.waitUntil(c.put(r.url, q.clone())); return q; }));
  }
});
