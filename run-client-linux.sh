#!/usr/bin/env bash
set -e
cd "$(dirname "$0")/EduTrack-Client"
mkdir -p out
javac -d out src/main/java/com/marvellous/edutrack/client/Main.java
java -cp out com.marvellous.edutrack.client.Main
