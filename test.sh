#!/bin/sh
# Fuehrt alle JUnit-5-Tests aus.
set -e
cd "$(dirname "$0")"
JUNIT=$(ls lib/junit-platform-console-standalone*.jar 2>/dev/null | head -1)
if [ -z "$JUNIT" ]; then
  echo "JUnit-Jar fehlt: bitte junit-platform-console-standalone*.jar in lib/ ablegen." >&2
  exit 1
fi
rm -rf out-test && mkdir -p out-test
javac -encoding UTF-8 -cp "$JUNIT" -d out-test $(find src/catcher/logic test -name "*.java")
java -jar "$JUNIT" execute --class-path out-test --scan-class-path --disable-banner
