#!/bin/bash
set -e

cd "$(dirname "$0")"

mkdir -p out/tests

JUNIT="test-lib/junit-platform-console-standalone-6.1.3.jar"

javac -cp "$JUNIT" -d out/tests src/main/*.java src/test/*.java

java -jar "$JUNIT" execute --class-path out/tests --scan-class-path --fail-if-no-tests
