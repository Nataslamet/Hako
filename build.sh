#!/bin/bash
# Build Hako release APK (dulu NataScrape).
#
# Jalur utama di repo ini adalah build manual (aapt2 + javac + R8 +
# zipalign + apksigner) karena Gradle tidak bisa mengunduh
# dependensi di VM ini. Dependensi eksternal (sejak v2.1.0:
# OkHttp 5.4.0 + Media3/ExoPlayer 1.11.2, Apache 2.0) diambil
# dari repo resmi (Maven Central / Google Maven) dengan curl,
# checksum SHA-256 terkunci di deps.lock, disimpan di libs/
# (tidak masuk repo). Project Gradle tetap disertakan untuk
# mesin normal: ./build.sh --gradle
#
# Prasyarat: JDK 17 (JAVA_HOME atau java di PATH), Android SDK
# platform 36 (compileSdk library) + build-tools 36.0.0
# (ANDROID_HOME), curl, unzip, python3.
# Signing: isi env KEYSTORE_PASSWORD (dan opsional KEY_ALIAS/
# KEY_PASSWORD, KEYSTORE_FILE). Kalau file keystore belum ada,
# script membuatnya. Keystore dan password tidak boleh masuk repo.
set -e
cd "$(dirname "$0")"
PROJECT_DIR="$PWD"
VERSION_NAME="2.1.0"
VERSION_CODE="38"

if [ -z "${JAVA_HOME:-}" ] && [ -x "$HOME/workspace/tools/jdk17/bin/javac" ]; then
  JAVA_HOME="$HOME/workspace/tools/jdk17"
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
BUILD_TOOLS="$ANDROID_HOME/build-tools/36.0.0"
[ -d "$BUILD_TOOLS" ] || BUILD_TOOLS="$ANDROID_HOME/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-36/android.jar"
[ -f "$ANDROID_JAR" ] || ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
AAPT2="$BUILD_TOOLS/aapt2"
ZIPALIGN="$BUILD_TOOLS/zipalign"
APKSIGNER="$BUILD_TOOLS/apksigner"
R8_JAR="$ANDROID_HOME/cmdline-tools/latest/lib/r8.jar"
[ -f "$R8_JAR" ] || R8_JAR="$BUILD_TOOLS/lib/d8.jar"

if [ "${1:-}" = "--gradle" ]; then
  shift
  [ -f local.properties ] || echo "sdk.dir=$ANDROID_HOME" > local.properties
  GRADLE=./gradlew
  [ -x "$GRADLE" ] || GRADLE=gradle
  "$GRADLE" --no-daemon assembleRelease "$@"
  cp app/build/outputs/apk/release/app-release.apk "./Hako-v$VERSION_NAME.apk"
  ls -lh "./Hako-v$VERSION_NAME.apk"
  exit 0
fi

if [ -z "${KEYSTORE_PASSWORD:-}" ]; then
  echo "Isi env KEYSTORE_PASSWORD dulu untuk menandatangani APK." >&2
  exit 1
fi
KEYSTORE_FILE="${KEYSTORE_FILE:-$PROJECT_DIR/natascrape-release.keystore}"
KEY_ALIAS="${KEY_ALIAS:-natascrape}"
KEY_PASSWORD="${KEY_PASSWORD:-$KEYSTORE_PASSWORD}"

echo "== dependensi (deps.lock, checksum terkunci) =="
mkdir -p libs
while read -r name url sha; do
  case "$name" in ''|'#'*) continue;; esac
  if [ ! -f "libs/$name" ]; then
    echo "unduh $name"
    curl -fsSL -o "libs/$name.tmp" "$url"
    mv "libs/$name.tmp" "libs/$name"
  fi
  actual="$(python3 -c "import hashlib,sys;print(hashlib.sha256(open(sys.argv[1],'rb').read()).hexdigest())" "libs/$name")"
  if [ "$actual" != "$sha" ]; then
    echo "SHA-256 tidak cocok: $name" >&2
    echo "  terkunci: $sha" >&2
    echo "  aktual  : $actual" >&2
    exit 1
  fi
done < deps.lock
echo "dependensi terverifikasi: $(grep -vc '^#' deps.lock) artefak"

echo "== ekstrak AAR =="
rm -rf build
mkdir -p build/res build/gen build/classes build/dex build/deps build/assets
cp -r app/src/main/res/. build/res/
# Resource library yang benar-benar dirujuk kode library:
# string exo_download_* Media3 (values default saja, tanpa
# 80+ locale demi ukuran) digabung ke res aplikasi; R library
# dibuat aapt2 lewat --extra-packages.
mkdir -p build/aar/media3-exoplayer
unzip -qo libs/media3-exoplayer-1.11.2.aar 'res/values/*' \
  -d build/aar/media3-exoplayer
cp build/aar/media3-exoplayer/res/values/values.xml \
  build/res/values/media3_values.xml
# Aset PublicSuffixDatabase.list OkHttp SENGAJA tidak dikemas
# (hemat ~133 KB kuota): Hako memakai cookie jar sendiri
# (HttpHeaders) dan tidak pernah memanggil topPrivateDomain/
# CookieJar OkHttp, satu-satunya jalur yang membaca aset itu.
# Bila suatu saat cookie scoping domain OkHttp dipakai, aset
# ini wajib dikembalikan.
DEP_JARS=""
for f in libs/*.jar; do DEP_JARS="$DEP_JARS $f"; done
for f in libs/*.aar; do
  base="$(basename "$f" .aar)"
  mkdir -p "build/deps/$base"
  unzip -qo "$f" classes.jar -d "build/deps/$base"
  DEP_JARS="$DEP_JARS build/deps/$base/classes.jar"
done
# Aturan consumer ProGuard/R8 dari tiap AAR.
cat proguard-rules.pro > build/r8-rules.pro
for f in libs/*.aar; do
  if unzip -l "$f" proguard.txt >/dev/null 2>&1; then
    echo "# consumer rules: $(basename "$f")" >> build/r8-rules.pro
    unzip -p "$f" proguard.txt >> build/r8-rules.pro
    echo >> build/r8-rules.pro
  fi
done

echo "== siapkan manifest =="
# Manifest sumber tanpa atribut package (gaya AGP namespace);
# aapt2 manual butuh package, jadi disisipkan ke salinan build.
# Manifest library TIDAK digabung: izin WAKE_LOCK Media3 dan
# provider App Startup OkHttp sengaja tidak dideklarasikan
# (wake mode tidak dipakai; inisialisasi OkHttp tidak butuh
# provider untuk jalur yang dipakai Hako).
sed '0,/<manifest /s//<manifest package="com.nata.scraper" /' \
  app/src/main/AndroidManifest.xml > build/AndroidManifest.xml

echo "== aapt2 compile + link =="
"$AAPT2" compile --dir build/res -o build/compiled.zip
"$AAPT2" link -o build/app-unaligned.apk \
  --manifest build/AndroidManifest.xml \
  -I "$ANDROID_JAR" \
  -R build/compiled.zip \
  --auto-add-overlay \
  --java build/gen \
  --extra-packages androidx.media3.exoplayer \
  --min-sdk-version 26 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME"

echo "== javac =="
find build/gen app/src/main/java -name "*.java" > build/sources.txt
DEP_CP="$(echo $DEP_JARS | tr ' ' ':')"
javac -encoding UTF-8 -source 11 -target 11 \
  -cp "$ANDROID_JAR:$DEP_CP" \
  -d build/classes @build/sources.txt

echo "== R8 (shrink + dex, tanpa obfuscate) =="
jar --create --file build/classes.jar -C build/classes .
java -cp "$R8_JAR" com.android.tools.r8.R8 \
  --release --min-api 26 \
  --lib "$ANDROID_JAR" \
  --pg-conf build/r8-rules.pro \
  --output build/dex \
  build/classes.jar $DEP_JARS
ls -lh build/dex/

echo "== kemas dex + aset =="
(cd build/dex && zip -q "$PROJECT_DIR/build/app-unaligned.apk" classes*.dex)
# Kotlin builtins dibutuhkan runtime Kotlin (OkHttp/Media3);
# resource lain dari R8 (pom/proguard/module-info) tidak dikemas.
if [ -d build/dex/kotlin ]; then
  (cd build/dex && zip -qr "$PROJECT_DIR/build/app-unaligned.apk" kotlin)
fi
if [ -d build/assets ]; then
  (cd build && zip -qr "$PROJECT_DIR/build/app-unaligned.apk" assets)
fi

echo "== zipalign + tanda tangan =="
"$ZIPALIGN" -f -p 4 build/app-unaligned.apk build/app-aligned.apk
if [ ! -f "$KEYSTORE_FILE" ]; then
  keytool -genkeypair -v -keystore "$KEYSTORE_FILE" -alias "$KEY_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KEYSTORE_PASSWORD" -keypass "$KEY_PASSWORD" \
    -dname "CN=Hako, OU=Hako, O=Nata, L=Banjarnegara, ST=Jawa Tengah, C=ID"
fi
"$APKSIGNER" sign --ks "$KEYSTORE_FILE" \
  --ks-pass "pass:$KEYSTORE_PASSWORD" --key-pass "pass:$KEY_PASSWORD" \
  --out build/Hako-signed.apk build/app-aligned.apk

echo "== verifikasi =="
"$APKSIGNER" verify --verbose build/Hako-signed.apk
"$ZIPALIGN" -c -p 4 build/Hako-signed.apk && echo "zipalign OK"
# resources.arsc wajib Stored (tidak terkompresi): targetSdk 34
# menolak APK yang melanggar ini saat install.
python3 -c "import zipfile,sys; z=zipfile.ZipFile('build/Hako-signed.apk'); i=z.getinfo('resources.arsc'); sys.exit(0 if i.compress_type==zipfile.ZIP_STORED else 'resources.arsc tidak Stored!')" && echo "resources.arsc Stored OK"
"$AAPT2" dump badging build/Hako-signed.apk | head -n 8
cp build/Hako-signed.apk "./Hako-v$VERSION_NAME.apk"
ls -lh "./Hako-v$VERSION_NAME.apk"
echo "BUILD OK"
