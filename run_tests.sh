#!/bin/sh
# Compila el núcleo (Java puro) y corre las pruebas. Requiere JDK 21+.
set -e
rm -rf out && mkdir out
javac -Xlint:all -d out $(find src/main/java/limbusmod/core -name '*.java') core-tests/limbusmod/core/CoreTests.java
java -cp out limbusmod.core.CoreTests src/main/resources/data/limbusmod/ids/house_of_spiders_thumb_nursefather_rodion.json
