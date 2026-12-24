#!/usr/bin/env bash
# Run this checkout's self-test and stop the server afterwards.
#   scripts/selftest.sh [port]
# A PRODUCTION Fabric server (gradle runSelfTest: intermediary names, the remapped jar, Fabric API and, when it has
# been built, the CityWorld jar at gradle.properties' cityworld_jar), as a player's server loads them.
# The server is killed by job-control process group, then by its run directory: never by a name pattern.
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; cd "$ROOT"
PORT="${1:-25575}"
MC=$(grep '^minecraft_version=' gradle.properties | cut -d= -f2); RUN="run-mc$MC-fabric"
if [ -z "${JAVA_HOME:-}" ]; then
    case "$MC" in 1.2*) JDK=jdk21 ;; *) JDK=jdk25 ;; esac
    export JAVA_HOME="$ROOT/../../CityWorld-ReForged/tools/$JDK"
fi
export PATH="$JAVA_HOME/bin:$PATH"
mkdir -p "$RUN"; echo "eula=true" > "$RUN/eula.txt"
[ -f "$RUN/server.properties" ] || printf 'level-seed=8675309\nonline-mode=false\nmax-tick-time=-1\npause-when-empty-seconds=0\n' > "$RUN/server.properties"
sed -i "/^server-port=/d" "$RUN/server.properties"; echo "server-port=$PORT" >> "$RUN/server.properties"
rm -rf "$RUN/world" "$RUN/logs/latest.log"
LOG="$ROOT/build/selftest.log"; mkdir -p build
set -m; ./gradlew runSelfTest --console=plain > "$LOG" 2>&1 & PID=$!; set +m
for _ in $(seq 1 200); do
    grep -qE "Zoo SelfTest: (ALL PASSED|FAILURES ABOVE)" "$RUN/logs/latest.log" 2>/dev/null && break
    kill -0 "$PID" 2>/dev/null || break
    sleep 5
done
grep -a "SelfTest" "$RUN/logs/latest.log" 2>/dev/null | sed 's/^.*\]: /  /'
RESULT=$(grep -aoE "Zoo SelfTest: (ALL PASSED|FAILURES ABOVE)" "$RUN/logs/latest.log" 2>/dev/null | tail -1)
kill -TERM "-$PID" 2>/dev/null; sleep 8; kill -KILL "-$PID" 2>/dev/null; wait "$PID" 2>/dev/null
for p in $(pgrep -x java); do [ "$(readlink /proc/$p/cwd)" = "$ROOT/$RUN" ] && kill "$p"; done
echo "$(basename "$ROOT") $MC: ${RESULT:-NO RESULT (see $LOG)}"
