#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_BUILD_TOOLS:-../NaviBuildToolchain/sdk}"
SDK="$(realpath "$SDK")"; out="$PWD/build"; mkdir -p "$out/classes" "$out/dex" dist
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -proc:none -cp "$SDK/android.jar" -d "$out/classes" src/ru/jeronimo701/evoruler/*.java
"$SDK/aapt2" compile --dir res -o "$out/res.zip"
"$SDK/aapt2" link -I "$SDK/android.jar" --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 34 --version-code 13 --version-name 0.1.12 -o "$out/base.apk" "$out/res.zip"
(cd "$out/classes" && zip -qr "$out/app.jar" .)
java -cp "$SDK/lib/d8.jar" com.android.tools.r8.D8 --release --min-api 26 --lib "$SDK/android.jar" --output "$out/dex" "$out/app.jar"
cp "$out/base.apk" "$out/unsigned.apk"
(cd "$out/dex" && zip -q -0 "$out/unsigned.apk" classes.dex)
"$SDK/zipalign" -f 4 "$out/unsigned.apk" "$out/aligned.apk"
