#!/bin/sh
set -e
mkdir -p out
javac -encoding UTF-8 -d out src/university/*.java
java -cp out university.Main "$@"
