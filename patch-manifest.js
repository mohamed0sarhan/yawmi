const fs = require('fs');
const path = require('path');

// 1) copy native Java sources into the generated Android project
const dest = 'android/app/src/main/java/com/yawmi/planner';
fs.mkdirSync(dest, { recursive: true });
for (const f of fs.readdirSync('native')) {
  if (f.endsWith('.java')) fs.copyFileSync(path.join('native', f), path.join(dest, f));
}

// 2) patch the manifest: permissions + alarm components
const mf = 'android/app/src/main/AndroidManifest.xml';
let x = fs.readFileSync(mf, 'utf8');
const perms = ['POST_NOTIFICATIONS', 'SCHEDULE_EXACT_ALARM', 'USE_EXACT_ALARM', 'USE_FULL_SCREEN_INTENT',
  'RECEIVE_BOOT_COMPLETED', 'VIBRATE', 'WAKE_LOCK', 'FOREGROUND_SERVICE', 'FOREGROUND_SERVICE_MEDIA_PLAYBACK']
  .filter(p => !x.includes('android.permission.' + p))
  .map(p => '    <uses-permission android:name="android.permission.' + p + '" />\n').join('');
x = x.replace('<application', perms + '    <application');

const comps = `
        <receiver android:name="com.yawmi.planner.AlarmReceiver" android:exported="false" />
        <receiver android:name="com.yawmi.planner.BootReceiver" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
            </intent-filter>
        </receiver>
        <service android:name="com.yawmi.planner.AlarmService" android:exported="false"
            android:foregroundServiceType="mediaPlayback" />
        <activity android:name="com.yawmi.planner.AlarmActivity" android:exported="false"
            android:showWhenLocked="true" android:turnScreenOn="true"
            android:launchMode="singleInstance" android:excludeFromRecents="true"
            android:taskAffinity="" />
    `;
x = x.replace('</application>', comps + '</application>');
fs.writeFileSync(mf, x);
console.log('manifest patched');
