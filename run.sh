#!/usr/bin/env bash
# Компіляція і запуск (потрібен JDK 11+)
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out src/ua/edu/nested/*.java
echo ">>> MAIN"
java -Dfile.encoding=UTF-8 -cp out ua.edu.nested.Main
echo
echo ">>> TESTS"
java -Dfile.encoding=UTF-8 -cp out ua.edu.nested.Tests
