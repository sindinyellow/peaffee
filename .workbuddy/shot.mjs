// CDP-based screenshot helper (no extra deps, uses system Chrome)
import { spawn } from 'node:child_process';
import { mkdirSync } from 'node:fs';
import { setTimeout as sleep } from 'node:timers/promises';

const CHROME = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const URL = process.argv[2] || 'http://127.0.0.1:5178/';
const OUT = process.argv[3] || 'D:\\work\\MuseSkin\\.workbuddy\\screenshots';
const WIDTH = parseInt(process.argv[4] || '1440', 10);
const HEIGHT = parseInt(process.argv[5] || '900', 10);
const TAG = process.argv[6] || 'desktop';

mkdirSync(OUT, { recursive: true });

const port = 9222 + Math.floor(Math.random() * 300);
const chrome = spawn(CHROME, [
  '--headless=new',
  '--disable-gpu',
  '--hide-scrollbars',
  '--force-device-scale-factor=1',
  '--no-first-run',
  '--no-default-browser-check',
  `--remote-debugging-port=${port}`,
  `--window-size=${WIDTH},${HEIGHT}`,
  'about:blank',
], { stdio: 'ignore' });

async function getWs() {
  for (let i = 0; i < 60; i++) {
    try {
      const r = await fetch(`http://127.0.0.1:${port}/json/version`);
      if (r.ok) return (await r.json()).webSocketDebuggerUrl;
    } catch {}
    await sleep(300);
  }
  throw new Error('chrome debug port not ready');
}

const wsUrl = await getWs();
const ws = new WebSocket(wsUrl);
await new Promise((res, rej) => { ws.onopen = res; ws.onerror = rej; });

let id = 0;
const pending = new Map();
ws.onmessage = (e) => {
  const msg = JSON.parse(e.data);
  if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg); pending.delete(msg.id); }
};
const send = (method, params = {}, sessionId) => new Promise((res, rej) => {
  const mid = ++id;
  pending.set(mid, (m) => m.error ? rej(new Error(method + ': ' + JSON.stringify(m.error))) : res(m.result));
  ws.send(JSON.stringify({ id: mid, method, params, sessionId }));
});

const { targetId } = await send('Target.createTarget', { url: 'about:blank' });
const { sessionId } = await send('Target.attachToTarget', { targetId, flatten: true });
const S = (m, p) => send(m, p, sessionId);

await S('Page.enable');
await S('Runtime.enable');
await S('Emulation.setDeviceMetricsOverride', {
  width: WIDTH, height: HEIGHT, deviceScaleFactor: 1, mobile: TAG === 'mobile',
});
await S('Page.navigate', { url: URL });
await sleep(6000);

// force reveal-on-scroll elements visible so nothing is blank
await S('Runtime.evaluate', { expression: `
  document.querySelectorAll('.reveal-on-scroll').forEach(el => el.classList.add('is-visible','revealed','visible'));
  const lo = document.getElementById('loading-overlay'); if (lo) lo.classList.add('hidden');
  window.scrollTo(0,0);
` , awaitPromise: false });
await sleep(1500);

const doc = await S('Page.getLayoutMetrics');
const fullH = Math.min(Math.ceil(doc.contentSize.height), 30000);

// full page
{
  const r = await S('Page.captureScreenshot', { format: 'png', captureBeyondViewport: true, clip: { x: 0, y: 0, width: WIDTH, height: fullH, scale: 1 } });
  const { writeFileSync } = await import('node:fs');
  writeFileSync(`${OUT}\\${TAG}-full.png`, Buffer.from(r.data, 'base64'));
  console.log(`${TAG}-full.png  ${WIDTH}x${fullH}`);
}

// viewport slices
const slices = Math.min(Math.ceil(fullH / HEIGHT), 14);
const { writeFileSync } = await import('node:fs');
for (let i = 0; i < slices; i++) {
  const y = i * HEIGHT;
  await S('Emulation.setScrollbarsHidden', { hidden: true }).catch(() => {});
  await S('Runtime.evaluate', { expression: `window.scrollTo(0, ${y});` });
  await sleep(700);
  const r = await S('Page.captureScreenshot', { format: 'png', captureBeyondViewport: false });
  writeFileSync(`${OUT}\\${TAG}-${String(i + 1).padStart(2, '0')}.png`, Buffer.from(r.data, 'base64'));
  console.log(`${TAG}-${String(i + 1).padStart(2, '0')}.png  y=${y}`);
}

ws.close();
chrome.kill();
process.exit(0);
