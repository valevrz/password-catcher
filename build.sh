#!/bin/sh
# Kompiliert das Projekt und erzeugt passwort-catcher.jar (inkl. Sounds)
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
[ -d resources ] && cp -r resources/. out/
jar --create --file passwort-catcher.jar --main-class catcher.Main -C out .
echo "Fertig: passwort-catcher.jar  (Start: java -jar passwort-catcher.jar)"
