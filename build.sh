#!/usr/bin/env bash
# Build from local tools only. Print the location of the products last.
set -euo pipefail
umask 077
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to the SDK directory}"
work=$(mktemp -d "${TMPDIR:-/tmp}/tallyfold.XXXXXXXX")
export TMPDIR="$work" GOCACHE="$work/go-cache" GOPATH="$work/go" GOENV=off
export GOTOOLCHAIN=local CGO_ENABLED=0 GOPROXY=off GOSUMDB=off
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -XX:-UsePerfData -Djava.io.tmpdir='$work' -Duser.home='$work'"
mkdir -p "$work"/{classes,android,tests,gen,dex,screenshots}
platform="$ANDROID_HOME/platforms/android-36/android.jar"
bt="$ANDROID_HOME/build-tools/36.0.0"
compile() { javac -encoding UTF-8 -Xlint:-options "$@"; }
compile --release 8 -d "$work/classes" shared/tallyfold/*.java desktop/tallyfold/*.java
compile --release 8 -cp "$work/classes" -d "$work/tests" tests/tallyfold/*.java
for suite in WordsTest CoreTest SwingTest RestartTest; do
    java -Djava.awt.headless=true -ea -cp "$work/classes:$work/tests" "tallyfold.$suite"
    echo "$suite passed"
done
jar cfe "$work/TallyFold.jar" tallyfold.TallyFold -C "$work/classes" .

"$bt/aapt2" compile --dir android/res -o "$work/resources.zip"
"$bt/aapt2" link -I "$platform" --manifest android/AndroidManifest.xml \
    --java "$work/gen" -o "$work/package.apk" "$work/resources.zip"
compile -source 8 -target 8 -bootclasspath "$platform" -cp "$bt/core-lambda-stubs.jar" \
    -d "$work/android" shared/tallyfold/*.java android/src/tallyfold/*.java "$work/gen/com/xinlym/tallyfold/R.java"
compile --release 8 -cp "$platform:$work/android" -d "$work/tests" tests/android/AndroidCheck.java
java -ea -cp "$platform:$work/android:$work/tests" tallyfold.AndroidCheck
echo 'AndroidCheck passed'
jar cf "$work/android.jar" -C "$work/android" .
"$bt/d8" --release --min-api 26 --lib "$platform" --output "$work/dex" "$work/android.jar"
jar uf "$work/package.apk" -C "$work/dex" classes.dex
apk="$work/TallyFold-unsigned.apk"
"$bt/zipalign" 4 "$work/package.apk" "$apk"
"$bt/zipalign" -c 4 "$apk"
"$bt/aapt2" dump badging "$apk" > "$work/badging.txt"
grep -E "package: name='com.xinlym.tallyfold'.*versionName='1.0.0'" "$work/badging.txt"
grep -E "(minS|s)dkVersion:'26'" "$work/badging.txt"
grep "targetSdkVersion:'36'" "$work/badging.txt"
if grep -q 'uses-permission' "$work/badging.txt"; then echo 'Unexpected Android permission' >&2; exit 1; fi

go test launcher/*.go
GOOS=windows GOARCH=amd64 go build -trimpath -ldflags='-s -w -H=windowsgui' -o "$work/TallyFold.exe" launcher/main.go
for arch in amd64 arm64; do
    GOOS=darwin GOARCH="$arch" go build -trimpath -ldflags='-s -w' -o "$work/TallyFold-$arch" launcher/main.go
done
printf '%s\n' "$work"
