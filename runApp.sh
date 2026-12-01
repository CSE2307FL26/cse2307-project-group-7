#!/bin/bash
set -e

cd "$(dirname "$0")"

mkdir -p out/app
javac -d out/app src/main/*.java
java -cp out/app main.MainMenu
