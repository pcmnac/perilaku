#!/usr/bin/env bash
# Builds and runs the JMH benchmarks. Extra arguments go to JMH, e.g. ./run.sh -f 1 -wi 3 -i 5 BehaviorBenchmark.
set -euo pipefail
cd "$(dirname "$0")"
../mvnw -B -ntp -q -f pom.xml compile dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
exec java -cp "target/classes:$(cat target/classpath.txt)" org.openjdk.jmh.Main "$@"
