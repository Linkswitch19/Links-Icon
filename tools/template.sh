#!/bin/bash
set -eu
cd "$(dirname "$0")/.."
t=$(mktemp -d)
trap 'rm -rf "$t"' EXIT
mkdir -p "$t/res/"{xml,drawable-nodpi}
for x in appfilter drawable; do echo '<resources/>' > "$t/res/xml/$x.xml"; done
for i in {0..511}; do echo 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAAIGNIUk0AAHomAACAhAAA+gAAAIDoAAB1MAAA6mAAADqYAAAXcJy6UTwAAAAGYktHRAD/AP8A/6C9p5MAAAALSURBVAjXY2AAAgAABQAB4iYFmwAAACV0RVh0ZGF0ZTpjcmVhdGUAMjAyNi0xMi0yOVQxMzoxMTozMyswMDowMNcXu+QAAAAldEVYdGRhdGU6bW9kaWZ5ADIwMjYtMTItMjlUMTM6MTE6MzMrMDA6MDCmSgNYAAAAKHRFWHRkYXRlOnRpbWVzdGFtcAAyMDI2LTEyLTI5VDEzOjExOjMzKzAwOjAw8V8ihwAAAABJRU5ErkJggg=='|base64 -d > "$t/res/drawable-nodpi/p$i.png"; done
cp app/src/main/res/drawable-nodpi/arcana.png "$t/res/drawable-nodpi/"
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
aapt2 compile --no-crunch --dir "$t/res" -o "$t/res.zip"
aapt2 link -I "$ANDROID_HOME/platforms/android-35/android.jar" --manifest pack/AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 35 --version-code 1 --version-name 1 -o app/src/main/assets/template.bin "$t/res.zip"
unzip -p app/src/main/assets/template.bin resources.arsc >app/src/main/assets/table.bin
