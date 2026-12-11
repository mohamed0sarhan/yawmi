const fs = require('fs');
const f = 'android/app/src/main/AndroidManifest.xml';
let x = fs.readFileSync(f, 'utf8');
const perms = ['POST_NOTIFICATIONS','SCHEDULE_EXACT_ALARM','USE_EXACT_ALARM','RECEIVE_BOOT_COMPLETED','VIBRATE','WAKE_LOCK']
  .filter(p => !x.includes('android.permission.' + p))
  .map(p => '    <uses-permission android:name="android.permission.' + p + '" />\n').join('');
x = x.replace('<application', perms + '    <application');
fs.writeFileSync(f, x);
console.log('manifest patched');
