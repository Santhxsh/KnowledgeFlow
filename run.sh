#!/usr/bin/env bash
set -e
mkdir -p bin
javac -d bin $(find src -name '*.java')
java -cp bin com.knowledgeflow.Main
