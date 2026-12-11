const fs = require('fs');
const path = require('path');

// 1) صلاحيات المانيفست
const f = 'android/app/src/main/AndroidManifest.xml';
let x = fs.readFileSync(f, 'utf8');
const perms = ['POST_NOTIFICATIONS','SCHEDULE_EXACT_ALARM','USE_EXACT_ALARM','RECEIVE_BOOT_COMPLETED','VIBRATE','WAKE_LOCK']
  .filter(p => !x.includes('android.permission.' + p))
  .map(p => '    <uses-permission android:name="android.permission.' + p + '" />\n').join('');
x = x.replace('<application', perms + '    <application');
fs.writeFileSync(f, x);
console.log('manifest patched');

// 2) صوت المنبه: ملف raw/alarm.wav بيتولد وقت البناء (قناة الإشعارات بتشاور عليه بالاسم)
const sr = 22050, dur = 1.6, n = Math.floor(sr * dur);
const buf = Buffer.alloc(44 + n * 2);
buf.write('RIFF', 0); buf.writeUInt32LE(36 + n * 2, 4); buf.write('WAVE', 8);
buf.write('fmt ', 12); buf.writeUInt32LE(16, 16); buf.writeUInt16LE(1, 20);
buf.writeUInt16LE(1, 22); buf.writeUInt32LE(sr, 24); buf.writeUInt32LE(sr * 2, 28);
buf.writeUInt16LE(2, 32); buf.writeUInt16LE(16, 34);
buf.write('data', 36); buf.writeUInt32LE(n * 2, 40);
for (let i = 0; i < n; i++) {
  const t = i / sr;
  const seg = Math.floor(t / 0.2);
  const phase = t % 0.2;
  const freq = (seg % 4 < 2) ? 880 : 1175;
  let v = 0;
  if (seg % 2 === 0) {
    const env = Math.min(1, phase / 0.01) * Math.min(1, (0.2 - phase) / 0.03);
    v = Math.sin(2 * Math.PI * freq * t) * env * 0.7;
  }
  buf.writeInt16LE(Math.max(-32768, Math.min(32767, Math.round(v * 32767))), 44 + i * 2);
}
const rawDir = path.join('android', 'app', 'src', 'main', 'res', 'raw');
fs.mkdirSync(rawDir, { recursive: true });
fs.writeFileSync(path.join(rawDir, 'alarm.wav'), buf);
console.log('alarm.wav written (' + buf.length + ' bytes)');
