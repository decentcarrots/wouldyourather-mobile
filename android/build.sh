#!/bin/bash
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root"
sdk=${ANDROID_HOME:-$HOME/Android}
tools=$sdk/build-tools/36.1.0
jar=$sdk/platforms/android-36/android.jar
key=$HOME/.config/wyr/android
install -d -m700 "$key"
if [ ! -f "$key/release.p12" ]; then
 (umask 077; openssl rand -hex 32 >"$key/pass"
 keytool -genkeypair -alias wyr -keystore "$key/release.p12" -storepass:file "$key/pass" -keyalg RSA -keysize 3072 -validity 12000 -dname "CN=Would You Rather")
fi
build=$(mktemp -d)
trap 'rm -rf "$build"' EXIT
mkdir "$build/classes"
"$tools/aapt2" compile --dir android/res -o "$build/res.zip"
"$tools/aapt2" link -I "$jar" --manifest android/AndroidManifest.xml -o "$build/base.apk" "$build/res.zip"
javac --release 8 -classpath "$jar" -d "$build/classes" android/Main.java
"$tools/d8" --min-api 26 --lib "$jar" --output "$build" "$build"/classes/uk/reuben/wouldyourather/*.class
(cd "$build"; zip -q base.apk classes.dex)
"$tools/zipalign" -f 4 "$build/base.apk" "$build/aligned.apk"
"$tools/apksigner" sign --ks "$key/release.p12" --ks-pass "file:$key/pass" --out "$build/WouldYouRather.apk" "$build/aligned.apk"
"$tools/apksigner" verify --verbose "$build/WouldYouRather.apk"
cp "$build/WouldYouRather.apk" WouldYouRather.apk
