#!/bin/bash
set -eu
cd "$(dirname "$0")/.."
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
t=$(mktemp -d)
trap 'rm -rf "$t"' EXIT
keytool -genkeypair -alias test -keyalg RSA -keysize 2048 -dname CN=Test -keystore "$t/test.p12" -storepass testpass
java com.sun.tools.javac.Main -cp build/sign.jar -d "$t" app/src/main/java/it/arcana/sakura/chibi/Pack.java tests/PackTest.java
java -cp "$t:build/sign.jar" it.arcana.sakura.chibi.PackTest "$t"
for a in all one; do
  apksigner verify "$t/$a.apk"
  zipalign -c 4 "$t/$a.apk"
  aapt dump xmltree "$t/$a.apk" res/xml/appfilter.xml > "$t/xml"
  test "$(grep -c 'A: component=' "$t/xml")" = "$(unzip -p "$t/$a.apk" assets/appfilter.xml | grep -c 'component=')"
done
aapt dump resources "$t/all.apk" > "$t/res"
aapt dump xmltree "$t/all.apk" res/xml/drawable.xml > "$t/names"
for key in ic_amazon_luna ic_firefox ic_teams ic_twitch; do
  grep -Fq ":drawable/$key:" "$t/res"
  grep -Fq "$key" "$t/names"
  unzip -p "$t/all.apk" assets/appfilter.xml | grep -F "$key" >/dev/null
done
java com.sun.tools.javac.Main -cp "$t:build/sign.jar" -d "$t" app/src/main/java/it/arcana/sakura/chibi/ReferenceKit.java tests/ReferenceKitTest.java
java -cp "$t:build/sign.jar" it.arcana.sakura.chibi.ReferenceKitTest
echo OK
java com.sun.tools.javac.Main -d "$t" app/src/main/java/it/arcana/sakura/chibi/PackUpdate.java tests/PackUpdateTest.java
java -cp "$t" it.arcana.sakura.chibi.PackUpdateTest
java com.sun.tools.javac.Main -d "$t" app/src/main/java/it/arcana/sakura/chibi/ApkDownload.java tests/ApkDownloadTest.java
java -cp "$t" it.arcana.sakura.chibi.ApkDownloadTest
java com.sun.tools.javac.Main -d "$t" app/src/main/java/it/arcana/sakura/chibi/Luna.java tests/LunaTest.java
java -cp "$t" it.arcana.sakura.chibi.LunaTest
python3 tests/check_language.py
