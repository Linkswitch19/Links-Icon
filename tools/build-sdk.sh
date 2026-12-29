#!/usr/bin/env bash
# Build an unsigned release with Android SDK tools, without Gradle.
set -euo pipefail
cd "$(dirname "$0")/.."
sdk="${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
export PATH="$sdk/build-tools/35.0.0:$PATH"
jar="$sdk/platforms/android-35/android.jar"
src=app/src/main
mkdir -p build
test -e build/sign.jar || curl -fsSL https://dl.google.com/dl/android/maven2/com/android/tools/build/apksig/4.2.2/apksig-4.2.2.jar -o build/sign.jar
echo "632690bf641b429dcb31650e6b2f6a2e87c4ac8afd45a6ba3cbc99fb1612178f  build/sign.jar" | sha256sum -c -
out="$(mktemp -d "$PWD/build/sdk.XXXXXX")"
mkdir -p "$out/classes"
aapt2 compile --no-crunch --dir "$src/res" -o "$out/resources.zip"
sed 's/[$]{applicationId}/it.linkswitch19.linksicon/g;s/<manifest /<manifest package="it.arcana.sakura.chibi" /' "$src/AndroidManifest.xml" > "$out/AndroidManifest.xml"
code=$(awk '$1=="versionCode"{print $2}' app/build.gradle)
version=$(awk '$1=="versionName"{print $2}' app/build.gradle | tr -d '"')
aapt2 link -I "$jar" --rename-resources-package it.linkswitch19.linksicon --rename-manifest-package it.linkswitch19.linksicon --manifest "$out/AndroidManifest.xml" --min-sdk-version 26 --target-sdk-version 35 --version-code "$code" --version-name "$version" --java "$out/src" -A "$src/assets" -o "$out/base.apk" "$out/resources.zip"
java com.sun.tools.javac.Main -cp build/sign.jar -source 8 -target 8 -bootclasspath "$jar:$sdk/build-tools/35.0.0/core-lambda-stubs.jar" -encoding UTF-8 -d "$out/classes" "$src"/java/it/arcana/sakura/chibi/*.java "$out"/src/it/arcana/sakura/chibi/R.java
d8 build/sign.jar --min-api 26 --lib "$jar" --output "$out" "$out"/classes/it/arcana/sakura/chibi/*.class
(cd "$out" && zip -q -0 base.apk classes.dex)
zipalign -f 4 "$out/base.apk" build/arcana-unsigned.apk
zipalign -c 4 build/arcana-unsigned.apk
