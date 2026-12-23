#!/usr/bin/env bash
# Runs a target's dev server and joins it with a vanilla bot (tools/client-smoke) to check /tts and the chat.
# Usage: tools/smoke.sh <target>          e.g. 1.21.1-neoforge (26.2-* targets use the modern/ build)
set -uo pipefail
target="$1"
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"
case "$target" in
    26.*) gradle=(./gradlew -p modern); run="modern/versions/$target/run" ;;
    *) gradle=(./gradlew); run="versions/$target/run" ;;
esac
mc="${target%-*}"
mkdir -p "$run"
rm -f "$run/ttschat-smoke.done" "$run/world/ttschat-players.json"
echo "eula=true" > "$run/eula.txt"
port=$((25600 + RANDOM % 300))
cat > "$run/server.properties" <<PROPS
online-mode=false
level-type=flat
generate-structures=false
view-distance=4
simulation-distance=4
enforce-secure-profile=false
server-port=$port
PROPS
log="$(mktemp)"
TTSCHAT_SMOKE=client timeout 900 "${gradle[@]}" "-Psu.targets=$target" ":$target:runServer" > "$log" 2>&1 &
server=$!
while kill -0 "$server" 2>/dev/null && ! grep -q "TTSCHAT SMOKE READY" "$log"; do sleep 2; done
status=1
if grep -q "TTSCHAT SMOKE READY" "$log"; then
    (cd tools/client-smoke && timeout 300 node bot.js "$mc" "$port")
    status=$?
    # What the server did with the chat line, as the log shows it.
    grep -E "TtsBot" "$log" | head -12
else
    echo "server never became ready"; tail -20 "$log"
fi
touch "$run/ttschat-smoke.done"
wait "$server" 2>/dev/null
rm -f "$log"
exit $status
