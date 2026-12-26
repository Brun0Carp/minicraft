// Prueba del APK firmado en un emulador: lo instala, lo maneja por el puerto de depuración del WebView y guarda capturas.
import { execSync, spawnSync } from 'node:child_process'; import { writeFileSync, mkdirSync } from 'node:fs'; import http from 'node:http'; import crypto from 'node:crypto';
const PKG = 'io.github.brun0carp.linkcraft', OUT = process.argv[3], APK = process.argv[2]; mkdirSync(OUT, { recursive: true });
const log = []; const say = (...a) => { const t = a.map((x) => (typeof x === 'string' ? x : JSON.stringify(x))).join(' '); log.push(t); console.log(t); writeFileSync(`${OUT}/resultado.txt`, log.join('\n') + '\n'); };
const adb = (...a) => { const r = spawnSync('adb', a, { encoding: 'utf8', maxBuffer: 1 << 28 }); return (r.stdout + r.stderr).trim(); }, sh = (c) => adb('shell', c), sleep = (s) => new Promise((r) => setTimeout(r, s * 1000));
const shot = (n) => { const r = spawnSync('adb', ['exec-out', 'screencap', '-p'], { maxBuffer: 1 << 28 }); writeFileSync(`${OUT}/${n}.png`, r.stdout); };
let ws, id = 0; const wait = new Map(), errs = [];
async function connect(tries = 60) {
  for (let i = 0; i < tries; i++) { try {
    const pid = sh(`pidof ${PKG}`).split(/\s+/)[0]; if (!/^\d+$/.test(pid)) throw 0; adb('forward', 'tcp:9333', `localabstract:webview_devtools_remote_${pid}`);
    const l = await (await fetch('http://127.0.0.1:9333/json')).json(), p = l.find((q) => q.type === 'page'); if (!p) throw 0;
    ws = new WebSocket(p.webSocketDebuggerUrl); await new Promise((r, j) => { ws.onopen = r; ws.onerror = j; });
    ws.onmessage = (m) => { const d = JSON.parse(m.data); if (d.id && wait.has(d.id)) { wait.get(d.id)(d); wait.delete(d.id); } if (d.method === 'Runtime.exceptionThrown') errs.push(d.params.exceptionDetails.exception?.description?.slice(0, 300) || d.params.exceptionDetails.text); };
    await cmd('Runtime.enable'); return true; } catch { await sleep(2); } }
  return false;
}
const cmd = (method, params = {}) => new Promise((r) => { const i = ++id; wait.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); setTimeout(() => { if (wait.delete(i)) r({ timeout: true }); }, 60000); });
const ev = async (e) => { const r = await cmd('Runtime.evaluate', { expression: e, awaitPromise: true, returnByValue: true }); return r.timeout ? 'TIMEOUT' : r.result?.exceptionDetails ? 'EXC ' + (r.result.exceptionDetails.exception?.description || '').slice(0, 200) : r.result?.result?.value; };
const until = async (e, s = 120) => { for (let i = 0; i < s; i++) { if ((await ev(e)) === true) return true; await sleep(1); } return false; };
const start = () => sh(`am start -W -n ${PKG}/.MainActivity`), front = () => sh('dumpsys activity activities').includes(`${PKG}/.MainActivity`) && /(mResumedActivity|topResumedActivity|ResumedActivity).*linkcraft/.test(sh('dumpsys activity activities'));

// servidor WebSocket mínimo en ws://10.0.2.2 (el equipo visto desde el emulador): prueba la red local
let lan = 0; const srv = http.createServer(); srv.on('upgrade', (q, s) => { lan++; s.on('error', () => {}); s.write('HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: ' + crypto.createHash('sha1').update(q.headers['sec-websocket-key'] + '258EAFA5-E914-47DA-95CA-C5AB0DC85B11').digest('base64') + '\r\n\r\n'); }); srv.listen(18080, '0.0.0.0');

say('Android', sh('getprop ro.build.version.release'), 'API', sh('getprop ro.build.version.sdk'), sh('getprop ro.product.cpu.abi'), '· WebView', (sh('dumpsys webviewupdate').match(/Current WebView package[^\n]*/) || ['?'])[0]);
say('INSTALAR', adb('install', '-r', APK)); sh('settings put secure immersive_mode_confirmations confirmed'); sh('settings put secure show_ime_with_hard_keyboard 1'); sh('svc wifi disable'); sh('svc data disable'); sh('cmd connectivity airplane-mode enable'); await sleep(3);
adb('logcat', '-c'); say('ABRIR', start().replace(/\s+/g, ' ')); 
if (!(await connect(45))) { await sleep(5); shot('sin_webview'); say('SIN DEPURACION: puede ser el aviso de WebView antiguo', sh('uiautomator dump /sdcard/u.xml >/dev/null; cat /sdcard/u.xml').match(/text="[^"]{5,}"/g)); writeFileSync(`${OUT}/logcat.txt`, adb('logcat', '-d', '-t', '400')); say('FIN'); process.exit(0); }
say('MENU sin internet:', await until("!!window.__game && document.querySelector('.screen.show')?.id === 'mainMenu'", 90), await ev('document.title'), await ev("navigator.userAgent.match(/Chrome\\/[\\d.]+/)[0]"), 'puente', await ev('!!window.LinkCraftApp'), 'errores', errs);
await sleep(4); shot('1_menu'); say('fuentes', await ev("Promise.all(['16px Caveat','16px \"Pixelify Sans\"'].map(f=>document.fonts.load(f,'a'))).then(r=>r.map(x=>x.length))"), 'webgl2', await ev("!!document.createElement('canvas').getContext('webgl2')"), 'pantalla', await ev('[innerWidth,innerHeight,devicePixelRatio]'), 'botones ocultos', await ev("['btnInstall','fsMenuBtn'].map(i=>getComputedStyle(document.getElementById(i)).display)"));
sh('cmd statusbar collapse');
// crear un mundo tocando los botones de verdad
const tap = async (sel) => { const r = await ev(`(()=>{const b=document.querySelector(${JSON.stringify(sel)});if(!b||!b.offsetParent)return null;b.scrollIntoView({block:'center'});const r=b.getBoundingClientRect(),d=devicePixelRatio;return [Math.round((r.x+r.width/2)*d),Math.round((r.y+r.height/2)*d)]})()`); if (!Array.isArray(r)) { say('NO ESTA', sel, r); return false; } sh(`input tap ${r[0]} ${r[1]}`); await sleep(2); return true; };
// en un emulador lento un toque puede contar como pulsación larga: se repite hasta que haga efecto
const go = async (sel, cond) => { for (let i = 0; i < 6; i++) { await tap(sel); if (await until(cond, 4)) return true; say('se repite el toque', sel); } return false; };
await ev("__dbg.applyPreset50('bajo')"); await go('#btnPlay', "document.querySelector('.screen.show')?.id==='worldsScreen'"); say('controles táctiles', await ev("document.body.classList.contains('touch')")); say('pantalla', await ev("document.querySelector('.screen.show').id"));
await ev("[...document.querySelectorAll('#worldsScreen button')].find(b=>/nuevo|crear/i.test(b.textContent)).id='zNew'"); await go('#zNew', "document.querySelector('.screen.show')?.id==='createScreen'"); say('pantalla', await ev("document.querySelector('.screen.show').id"));
await tap('#wName'); await ev("document.querySelector('#wName').select()"); await sleep(3); sh('input text Prueba'); await sleep(1); shot('2_teclado'); say('teclado: alto de la página', await ev('innerHeight'), 'nombre', await ev("document.querySelector('#wName')?.value")); sh('input keyevent 4'); await sleep(3); say('sin teclado', await ev('innerHeight'), await ev("document.querySelector('.screen.show').id"));
await go('#createGo', "document.querySelector('.screen.show')?.id!=='createScreen'");
say('JUGANDO', await until("__game.state==='playing'", 180), 'errores', errs); await sleep(12); shot('3_juego'); 
say('fps', await ev("new Promise(r=>{let n=0,t=performance.now();const f=()=>{n++;performance.now()-t>4000?r((n/4).toFixed(1)):requestAnimationFrame(f)};requestAnimationFrame(f)})"), 'audio', await ev("(()=>{try{return __dbg.sfx?.ctx?.state||'-'}catch(e){return '-'}})()"));
await ev("__game.player.inv.slots[0]={id:4,count:33,dmg:0}"); const pos = await ev('[__game.player.pos.x,__game.player.pos.y,__game.player.pos.z].map(v=>+v.toFixed(1))');
sh('input keyevent 4'); await sleep(2); say('ATRAS en juego ->', await ev("__game.state+' '+(document.querySelector('.screen.show')||{}).id")); shot('4_pausa'); sh('input keyevent 4'); await sleep(2); say('ATRAS en pausa ->', await ev('__game.state'));
// girar la pantalla
sh('settings put system accelerometer_rotation 0'); sh('settings put system user_rotation 1'); await sleep(5); shot('5_girado'); say('girado', await ev('[innerWidth,innerHeight]'), await ev('__game.state'), 'mismo juego', await ev('__game.player.inv.slots[0].count')); sh('settings put system user_rotation 0'); await sleep(4);
// salir al inicio y volver
sh('input keyevent 3'); await sleep(5); say('en segundo plano, oculto:', await ev('document.hidden')); start(); await sleep(4); say('vuelve:', await ev('__game.state'), await ev('document.hidden'));
await ev("(__game.state==='playing'&&__game.pause(),1)"); await sleep(4); sh(`am force-stop ${PKG}`); await sleep(2); start(); ws = null; say('REABIERTO', await connect(), await until("document.querySelector('.screen.show')?.id==='mainMenu'", 90));
await go('#btnPlay', "document.querySelector('.screen.show')?.id==='worldsScreen'"); await sleep(2); shot('6_mundos'); say('mundos guardados', await ev("document.querySelector('#worldsScreen').textContent.includes('Prueba')"));
const wid = await ev("(async()=>{const b=[...document.querySelectorAll('#worldsScreen button')].find(b=>/^\\s*Jugar/.test(b.textContent));b.click();return 1})()"); say('RETOMAR', wid, await until("__game.state==='playing'", 180), 'objetos', await ev('__game.player.inv.slots[0]'), 'posición', pos, await ev('[__game.player.pos.x,__game.player.pos.y,__game.player.pos.z].map(v=>+v.toFixed(1))'));
// red local, portapapeles, exportar
sh('cmd connectivity airplane-mode disable'); sh('svc wifi enable'); sh('svc data enable'); await sleep(12);
say('ws:// en red local', await ev("new Promise(r=>{const w=new WebSocket('ws://10.0.2.2:18080');w.onopen=()=>r('ABRE');w.onerror=()=>r('ERROR');setTimeout(()=>r('NADA'),9000)})"), lan, '· copiar', await ev("navigator.clipboard.writeText('hola').then(()=>'ok',()=>'no')"));
// exportar todos los mundos con el selector de archivos del sistema y volver a importarlos
const uiTap = async (re, n = 14) => { for (let i = 0; i < n; i++) { const x = sh('uiautomator dump /sdcard/u.xml >/dev/null; cat /sdcard/u.xml'), m = [...x.matchAll(/text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"/g)].find((q) => re.test(q[1])); if (m) { sh(`input tap ${(+m[2] + +m[4]) / 2 | 0} ${(+m[3] + +m[5]) / 2 | 0}`); await sleep(4); return m[1]; } await sleep(2); } return null; };
await ev("__game.quitToMenu()"); await until("document.querySelector('.screen.show')?.id==='mainMenu'", 30); await sleep(3); await go('#btnPlay', "document.querySelector('.screen.show')?.id==='worldsScreen'");
await tap('#btnExportAll'); await sleep(5); shot('7_exportar'); const sv = front() ? 'directo' : await uiTap(/^(save|guardar)$/i);
say('EXPORTAR', sv, sh('ls -l /sdcard/Download')); const cards = "[...document.querySelectorAll('#worldsScreen button')].filter(b=>/^\\s*Jugar/.test(b.textContent)).length", n0 = await ev(cards);
sh('am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Download'); await tap('#btnImport'); await sleep(5); shot('8_importar'); const im = await uiTap(/linkcraft-mundos/i); await sleep(6); say('IMPORTAR', im, 'mundos antes', n0, 'después', await ev(cards), '· sigue abierto', front()); shot('81_importado');
// atrás hasta salir
if (await ev("document.querySelector('.screen.show')?.id") !== 'mainMenu') { sh('input keyevent 4'); await sleep(3); } say('menu', await ev("document.querySelector('.screen.show')?.id")); sh('input keyevent 4'); await sleep(.4); sh('input keyevent 4'); await sleep(3); say('ATRAS x2 cierra la app:', !front());
// versión nueva: con la página publicada no debe romper nada
start(); ws = null; say('ABRE con internet', await connect(), await until("document.querySelector('.screen.show')?.id==='mainMenu'", 90)); await sleep(15); say('título', await ev('document.title'), 'archivos', sh(`run-as ${PKG} ls -l files 2>&1 | head -3`), 'root', adb('root')); await sleep(4); adb('wait-for-device'); say('datos', sh(`ls -l /data/data/${PKG}/files`), sh(`cat /data/data/${PKG}/shared_prefs/app.xml`).replace(/\s+/g, ' '));
sh(`am force-stop ${PKG}`); sh('cmd connectivity airplane-mode enable'); await sleep(3); start(); ws = null; say('SEGUNDA VEZ, sin internet', await connect(), await until("document.querySelector('.screen.show')?.id==='mainMenu'", 90), await ev('document.title')); await sleep(3); say('arranque confirmado', sh(`cat /data/data/${PKG}/shared_prefs/app.xml`).replace(/\s+/g, ' ')); sh('cmd connectivity airplane-mode disable');
// icono en la pantalla de aplicaciones
sh('input keyevent 3'); await sleep(2); const [w, h] = sh('wm size').match(/(\d+)x(\d+)/).slice(1).map(Number); sh(`input swipe ${w / 2} ${h * .8 | 0} ${w / 2} ${h * .15 | 0} 250`); await sleep(4); shot('91_icono');
const lc = adb('logcat', '-d'); writeFileSync(`${OUT}/logcat.txt`, lc.split('\n').filter((l) => /linkcraft|AndroidRuntime|FATAL|chromium.*(ERROR|CONSOLE)|Verifier/i.test(l)).slice(-300).join('\n')); say('CIERRES INESPERADOS:', (lc.match(/FATAL EXCEPTION[\s\S]{0,400}/g) || []).filter((t) => t.includes(PKG))); say('ERRORES JS', errs); say('FIN'); process.exit(0);
