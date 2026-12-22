#!/bin/bash
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
d=app/src/main/java/com/scarface/hexstrikemobile
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out" "$d"/{ChatMemory,KnowledgeNotes}.java tests/ChatPatchTest.java
java -ea -cp "$out" com.scarface.hexstrikemobile.ChatPatchTest
