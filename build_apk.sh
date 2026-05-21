#!/bin/bash
# ============================================================
# GalleryApp APK Build Script
# ============================================================
# Requirements:
#   - Android SDK installed (ANDROID_HOME or ANDROID_SDK_ROOT set)
#   - Java 17+ (JAVA_HOME set)
#   - Internet connection (for Gradle dependencies)
#
# Usage:
#   ./build_apk.sh [debug|release]
#
# Output APKs will be in:
#   app/build/outputs/apk/

set -e

BUILD_TYPE=${1:-debug}
echo "=== Building GalleryApp ($BUILD_TYPE) ==="

# Check Java
if ! command -v java &>/dev/null; then
  echo "ERROR: Java not found. Install JDK 17+"
  exit 1
fi
echo "Java: $(java -version 2>&1 | head -1)"

# Check Android SDK
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
  echo "WARNING: ANDROID_HOME not set."
  echo "  Set it with: export ANDROID_HOME=/path/to/android-sdk"
fi

# Build
if [ "$BUILD_TYPE" = "release" ]; then
  ./gradlew assembleRelease --stacktrace
  echo ""
  echo "=== Release APKs ==="
  find app/build/outputs/apk/release -name "*.apk" -exec ls -lh {} \;
else
  ./gradlew assembleDebug --stacktrace
  echo ""
  echo "=== Debug APK ==="
  find app/build/outputs/apk/debug -name "*.apk" -exec ls -lh {} \;
fi

echo ""
echo "=== Build complete! ==="
