#!/bin/bash
set -e
export KS_PASS=${KS_PASS:-android}
# Needs Android build-tools 35 and platform 34 (from the Android SDK) and a JDK.
BT=${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.1}; AJ=${ANDROID_JAR:-$ANDROID_HOME/platforms/android-34/android.jar}
cd "$(dirname "$0")"; rm -rf build; mkdir -p build/res build/classes build/dex
$BT/aapt2 compile --dir res -o build/res/res.zip
$BT/aapt2 link -o build/base.apk -I $AJ --manifest AndroidManifest.xml -A assets build/res/res.zip --java build/gen --min-sdk-version 26 --target-sdk-version 34 --version-code 4 --version-name 1.3
javac -source 8 -target 8 -nowarn -bootclasspath $AJ:$BT/core-lambda-stubs.jar -classpath $AJ -d build/classes $(find src build/gen -name '*.java') 2>&1 | grep -v "^warning\|JAVA_TOOL\|_JAVA_OPTIONS\|bootstrap" || true
$BT/d8 --release --min-api 26 --lib $AJ --output build/dex $(find build/classes -name '*.class')
cp build/base.apk build/unsigned.apk
(cd build/dex && zip -q -u ../unsigned.apk classes.dex)
$BT/zipalign -f -p 4 build/unsigned.apk build/aligned.apk
# Signing: set KEYSTORE and KS_PASS, or a throwaway debug key is made for you.
KEYSTORE=${KEYSTORE:-debug.jks}
if [ ! -f "$KEYSTORE" ]; then
  KS_PASS=${KS_PASS:-android}
  keytool -genkeypair -keystore "$KEYSTORE" -alias dot -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" -dname "CN=Dot Theme debug" 2>/dev/null
fi
$BT/apksigner sign --ks "$KEYSTORE" --ks-pass env:KS_PASS --key-pass env:KS_PASS --out build/DotTheme.apk build/aligned.apk
$BT/apksigner verify build/DotTheme.apk && ls -la build/DotTheme.apk
