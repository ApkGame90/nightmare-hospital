#!/bin/sh
# Minimal POSIX launcher that invokes system Gradle or informs user to run gradle wrapper
if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
fi
if [ -f "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" ]; then
    exec java -jar "$(dirname "$0")/gradle/wrapper/gradle-wrapper.jar" "$@"
fi
echo "Gradle is not installed locally and gradle-wrapper.jar is absent. Run 'gradle wrapper' or build via GitHub Actions." >&2
exit 1
