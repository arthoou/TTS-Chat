#!/usr/bin/env bash
# Runs a target's dev server and a dev client (on a virtual display) that joins it and checks the mod
# end to end: /tts, the chat becoming speech on the client, the voice synthesis and the menu.
# Optional: put other mods (Simple Voice Chat, Plasmo Voice, Fabric/Forge builds for the target) in
# EXTRA_MODS=<dir>; they are copied into both run folders' mods/.
# Usage: tools/client-run.sh <target>        e.g. 1.21.1-neoforge
set -uo pipefail
target="$1"
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"
case "$target" in
    26.*) gradle=(./gradlew -p modern); srv="modern/versions/$target/run"; cli="modern/versions/$target/run-client" ;;
    *) gradle=(./gradlew); srv="versions/$target/run"; cli="versions/$target/run-client" ;;
esac
mkdir -p "$srv" "$cli"
rm -f "$srv/ttschat-smoke.done" "$srv/world/ttschat-players.json"
echo "eula=true" > "$srv/eula.txt"
port=$((25600 + RANDOM % 300))
cat > "$srv/server.properties" <<PROPS
online-mode=false
level-type=flat
generate-structures=false
view-distance=4
simulation-distance=4
enforce-secure-profile=false
server-port=$port
PROPS
if [ -n "${EXTRA_MODS:-}" ]; then
    mkdir -p "$srv/mods" "$cli/mods"
    cp "$EXTRA_MODS"/*.jar "$srv/mods/"
    cp "$EXTRA_MODS"/*.jar "$cli/mods/"
fi
slog="$(mktemp)"; clog="$(mktemp)"
TTSCHAT_SMOKE=client timeout 1200 "${gradle[@]}" "-Psu.targets=$target" ":$target:runServer" > "$slog" 2>&1 &
server=$!
while kill -0 "$server" 2>/dev/null && ! grep -q "TTSCHAT SMOKE READY" "$slog"; do sleep 2; done
status=1
if grep -q "TTSCHAT SMOKE READY" "$slog"; then
    env -u WAYLAND_DISPLAY TTSCHAT_SMOKE_CLIENT=1 TTSCHAT_SMOKE_PORT=$port LIBGL_ALWAYS_SOFTWARE=1 \
        xvfb-run -a --server-args="-screen 0 1280x720x24" \
        timeout 900 "${gradle[@]}" "-Psu.targets=$target" "-Psu.joinPort=$port" ":$target:runClient" > "$clog" 2>&1
    grep -E "TTSCHAT CLIENT" "$clog"
    grep -qE "TTSCHAT CLIENT: SUMMARY speak=true menuRequested=true menuRendered=true synth=[0-9]" "$clog" && status=0
    echo "-- server side:"; grep -E "TtsPlayer|ttschat|TTS Chat" "$slog" | head -8
    echo "-- client problems:"; grep -E "Exception|Mixin apply|Caused by|NoClassDef|ttschat.*(ERROR|WARN)" "$clog" | grep -v "OpenAL\|audio\|Sound\|sound" | head -10
else
    echo "server never became ready"; tail -20 "$slog"
fi
touch "$srv/ttschat-smoke.done"
wait "$server" 2>/dev/null
cp "$clog" "/tmp/claude-1000/client-$target.log" 2>/dev/null; cp "$slog" "/tmp/claude-1000/server-$target.log" 2>/dev/null
rm -f "$slog" "$clog"
exit $status
