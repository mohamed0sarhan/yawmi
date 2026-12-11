const fs = require('fs');

// Patches the generated android/app/build.gradle so the release build is signed
// with the pinned yawmi keystore instead of a throwaway debug key.
// Values come from the environment (GitHub Actions secrets); no secret is ever
// written into the repo.

const gradlePath = 'android/app/build.gradle';
let x = fs.readFileSync(gradlePath, 'utf8');

const keystore = process.env.YAWMY_KEYSTORE_PATH;
if (!keystore || !fs.existsSync(keystore)) {
  throw new Error('keystore not found at YAWMY_KEYSTORE_PATH: ' + keystore);
}
for (const key of ['YAWMY_STORE_PASSWORD', 'YAWMY_KEY_ALIAS', 'YAWMY_KEY_PASSWORD']) {
  if (!process.env[key]) throw new Error('missing env var ' + key);
}
if (x.includes('signingConfigs')) {
  throw new Error('build.gradle already contains a signingConfigs block; refusing to patch twice');
}

const signingBlock = `    signingConfigs {
        release {
            storeFile file(System.getenv("YAWMY_KEYSTORE_PATH"))
            storePassword System.getenv("YAWMY_STORE_PASSWORD")
            keyAlias System.getenv("YAWMY_KEY_ALIAS")
            keyPassword System.getenv("YAWMY_KEY_PASSWORD")
        }
    }

`;

const bt = x.match(/\n([ \t]*)buildTypes\s*\{/);
if (!bt) throw new Error('could not find buildTypes block in ' + gradlePath);
const at = bt.index + 1;
x = x.slice(0, at) + signingBlock + x.slice(at);

const before = x;
x = x.replace(/(buildTypes\s*\{\s*release\s*\{)/, '$1\n            signingConfig signingConfigs.release');
if (x === before) throw new Error('could not attach signingConfig to the release build type');

const version = (process.env.YAWMY_VERSION || '').trim();
const m = version.match(/^v?(\d+)\.(\d+)\.(\d+)/);
if (m) {
  const code = Number(m[1]) * 10000 + Number(m[2]) * 100 + Number(m[3]);
  const name = m[1] + '.' + m[2] + '.' + m[3];
  x = x.replace(/versionCode\s+\d+/, 'versionCode ' + code);
  x = x.replace(/versionName\s+"[^"]*"/, 'versionName "' + name + '"');
  console.log('version set to ' + name + ' (versionCode ' + code + ')');
}

fs.writeFileSync(gradlePath, x);

const start = x.indexOf('    signingConfigs');
const end = x.indexOf('repositories {');
console.log('--- patched android block ---');
console.log(x.slice(start, end > start ? end : start + 700));
console.log('signing wired to release build type: ok');
