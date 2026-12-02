// بيدّي المفتاح السري لصفحة التطبيق بس (مش لأي موقع تاني)
const { contextBridge } = require('electron');
const arg = process.argv.find(a => a.startsWith('--kheir-key=')) || '';
const key = arg.slice('--kheir-key='.length);
const HOME = 'https://ihabali300-png.github.io/alban-elkheir/';
contextBridge.exposeInMainWorld('KheirDesk', { getKey: () => (location.href.startsWith(HOME) ? key : '') });
