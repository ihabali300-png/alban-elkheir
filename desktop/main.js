// ألبان الخير — نسخة الكمبيوتر: نافذة مستقلة بتفتح التطبيق، وبياناتها محفوظة لوحدها (مش في المتصفح)
const { app, BrowserWindow, shell, Menu } = require('electron');
const HOME = 'https://ihabali300-png.github.io/alban-elkheir/';
const OWN = 'ihabali300-png.github.io';
let KEY = ''; try { KEY = require('./key.js'); } catch (_) {} // بيتعمل وقت البناء من GitHub Secrets

if (!app.requestSingleInstanceLock()) { app.quit(); }

let win;
function offlinePage() {
  return 'data:text/html;charset=utf-8,' + encodeURIComponent(`<!DOCTYPE html><html dir="rtl"><body style="background:#050f08;color:#e7f5e9;font-family:Tahoma;display:flex;align-items:center;justify-content:center;height:100vh;margin:0;text-align:center">
  <div><div style="font-size:60px">🥛</div><h2 style="color:#a3e635">ألبان الخير</h2><p>أول مرة لازم يكون فيه نت عشان البرنامج يتحفظ على الجهاز.<br>بعد كده بيشتغل من غير نت عادي.</p>
  <button onclick="location.href='${HOME}'" style="background:#a3e635;border:0;border-radius:12px;padding:12px 24px;font-size:16px;font-weight:bold;cursor:pointer">🔄 حاول تاني</button></div></body></html>`);
}
function create() {
  win = new BrowserWindow({
    width: 1300, height: 820, minWidth: 380, minHeight: 600,
    backgroundColor: '#050f08', title: 'ألبان الخير', icon: __dirname + '/icon.png',
    autoHideMenuBar: true,
    webPreferences: { partition: 'persist:kheir', contextIsolation: true, spellcheck: false, preload: __dirname + '/preload.js', additionalArguments: ['--kheir-key=' + KEY] }
  });
  Menu.setApplicationMenu(null);
  win.webContents.setWindowOpenHandler(({ url }) => { shell.openExternal(url); return { action: 'deny' }; });
  win.webContents.on('will-navigate', (e, url) => {
    try { const u = new URL(url); if (u.protocol === 'data:' || u.hostname === OWN) return; } catch (_) {}
    e.preventDefault(); shell.openExternal(url);
  });
  win.webContents.on('did-fail-load', (e, code, desc, url, isMain) => { if (isMain && code !== -3) win.loadURL(offlinePage()); });
  win.webContents.on('before-input-event', (e, i) => { if (i.type === 'keyDown' && (i.key === 'F5' || (i.control && i.key.toLowerCase() === 'r'))) win.webContents.reload(); });
  win.loadURL(HOME);
}
app.on('second-instance', () => { if (win) { if (win.isMinimized()) win.restore(); win.focus(); } });
app.whenReady().then(create);
app.on('window-all-closed', () => app.quit());
