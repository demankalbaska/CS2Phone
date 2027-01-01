#!/usr/bin/env bash
# Build CS2Phone APK without Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner.
# Used by CI; mirrors scripts/build-apk.ps1. Needs JDK 17, Android SDK build-tools 35.0.0,
# platform android-35, python3.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
VERSION="${VERSION:-1.1.0}"
VERSION_CODE="${VERSION_CODE:-2}"
BUILD_TOOLS_VERSION="${BUILD_TOOLS_VERSION:-35.0.0}"
PLATFORM="${PLATFORM:-android-35}"

die() { echo "ERROR: $*" >&2; exit 1; }

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK" || ! -d "$SDK/build-tools" ]]; then
  for c in "$HOME/Android/Sdk" "$HOME/android-sdk" /usr/local/lib/android/sdk /opt/android-sdk "$ROOT/.android-sdk"; do
    if [[ -d "$c/build-tools" ]]; then SDK="$c"; break; fi
  done
fi
[[ -n "$SDK" && -d "$SDK/build-tools" ]] || die "Android SDK not found (set ANDROID_HOME)."

BT="$SDK/build-tools/$BUILD_TOOLS_VERSION"
if [[ ! -x "$BT/aapt2" ]]; then
  BT="$(find "$SDK/build-tools" -maxdepth 1 -mindepth 1 -type d -exec test -x '{}/aapt2' ';' -print | sort -V | tail -n 1)"
fi
[[ -n "$BT" && -x "$BT/aapt2" ]] || die "aapt2 not found under $SDK/build-tools"
for tool in zipalign apksigner d8; do
  [[ -x "$BT/$tool" ]] || die "Missing $tool in $BT"
done

JAR="$SDK/platforms/$PLATFORM/android.jar"
if [[ ! -f "$JAR" ]]; then
  JAR="$(find "$SDK/platforms" -maxdepth 2 -name android.jar 2>/dev/null | sort -V | tail -n 1)"
fi
[[ -f "$JAR" ]] || die "android.jar not found under $SDK/platforms"

command -v javac >/dev/null || die "javac not found"
command -v keytool >/dev/null || die "keytool not found"
command -v python3 >/dev/null || die "python3 not found"

BUILD="$ROOT/build"
DIST="$ROOT/dist"
GEN="$BUILD/gen"
CLASSES="$BUILD/classes"
DEX="$BUILD/dex"
rm -rf "$BUILD" "$DIST"
mkdir -p "$GEN" "$CLASSES" "$DEX" "$DIST"

echo "SDK: $SDK"
echo "Build-tools: $BT"
echo "Platform: $JAR"

# aapt2 compile
"$BT/aapt2" compile --dir "$ROOT/app/src/main/res" -o "$BUILD/res.zip"

# aapt2 link (also packs config/ as APK assets)
"$BT/aapt2" link \
  -I "$JAR" \
  --manifest "$ROOT/app/src/main/AndroidManifest.xml" \
  -A "$ROOT/config" \
  --java "$GEN" \
  --min-sdk-version 29 \
  --target-sdk-version 35 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION" \
  --auto-add-overlay \
  -o "$BUILD/base.apk" \
  "$BUILD/res.zip"

R_JAVA="$(find "$GEN" -name R.java | head -n 1)"
[[ -n "$R_JAVA" ]] || die "aapt2 did not generate R.java"

# javac
mapfile -t SOURCES < <(find "$ROOT/app/src/main/java/com/cs2phone/app" -name '*.java' | sort)
javac --release 11 -Xlint:-options -encoding UTF-8 -classpath "$JAR" -d "$CLASSES" "$R_JAVA" "${SOURCES[@]}"

# d8
mapfile -t CLASS_FILES < <(find "$CLASSES" -name '*.class' | sort)
[[ ${#CLASS_FILES[@]} -gt 0 ]] || die "javac produced no .class files"
"$BT/d8" --release --min-api 29 --lib "$JAR" --output "$DEX" "${CLASS_FILES[@]}"
[[ -f "$DEX/classes.dex" ]] || die "d8 did not produce classes.dex"

# merge classes.dex into APK
python3 "$ROOT/scripts/merge_dex.py" "$BUILD/base.apk" "$DEX" "$BUILD/unsigned.apk"

# zipalign
"$BT/zipalign" -f -p 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"

# sign (debug keystore; regenerated on CI because keystore/ is gitignored)
KEYSTORE="$ROOT/keystore/debug.keystore"
if [[ ! -f "$KEYSTORE" ]]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  keytool -genkeypair -keystore "$KEYSTORE" -alias androiddebugkey \
    -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US"
fi

OUT="$DIST/CS2Phone-$VERSION.apk"
"$BT/apksigner" sign \
  --ks "$KEYSTORE" --ks-key-alias androiddebugkey \
  --ks-pass pass:android --key-pass pass:android \
  --out "$OUT" "$BUILD/aligned.apk"

"$BT/apksigner" verify --verbose "$OUT"
"$BT/aapt2" dump badging "$OUT" | head -n 3
echo ""
echo "APK: $OUT ($(du -k "$OUT" | cut -f1) KB)"
