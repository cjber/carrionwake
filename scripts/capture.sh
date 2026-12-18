#!/usr/bin/env bash
# Rebuild docs/screenshots in and around a plains village of a fixed seed with the mod loaded.
# Needs Java 25 or newer and Xvfb. Runs the client on its own display and
# leaves the user's desktop alone. Removes the local capture world first.
set -euo pipefail
cd "$(dirname "$0")/.."

if [ -z "${JAVA_HOME:-}" ] && [ -x /usr/lib/jvm/java-27-openjdk/bin/java ]; then
  export JAVA_HOME=/usr/lib/jvm/java-27-openjdk
fi

shots=(feral-zombie feral-outbreak blighted-corpse countdown-hint harvest-loot grave-salt
  burning-corpse floating-corpse config-in-use ferals-farm ferals-mounts ferals-wild marrow-and-broth)
rm -rf run/saves/carrionwake-capture
mkdir -p run/config run/screenshots docs/screenshots
for shot in "${shots[@]}"; do
  rm -f "run/screenshots/${shot}.png"
  rm -f "docs/screenshots/${shot}.png"
done

cat > run/config/carrionwake.json <<'EOF'
{
  "harvestSeconds": 30,
  "feralZombieSpeed": 0.32,
  "babyAnimalsLeaveCorpses": true,
  "tamedAnimalsLeaveCorpses": true,
  "fireCooksCorpses": true,
  "showCountdown": true,
  "feralsHuntAnimals": true,
  "blightedSeconds": 20
}
EOF

pid=
cleanup() {
  set +e
  trap - EXIT INT TERM
  if [ -n "$pid" ]; then
    kill -- -"$pid" 2>/dev/null
    sleep 1
    kill -9 -- -"$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
  fi
}
trap cleanup EXIT INT TERM

setsid env CARRIONWAKE_CAPTURE=1 LIBGL_ALWAYS_SOFTWARE=1 ALSOFT_DRIVERS=null SDL_AUDIODRIVER=dummy \
  timeout --signal=TERM --kill-after=15s 900s \
  xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1600x900x24" nice ./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :fabric:1.21.1:runCaptureClient --console=plain \
  > run/capture.log 2>&1 &
pid=$!
if ! wait "$pid"; then
  tail -n 80 run/capture.log >&2
  exit 1
fi
pid=

if ! grep -q 'Carrionwake screenshots captured' run/capture.log; then
  tail -n 80 run/capture.log >&2
  echo "Capture run did not finish" >&2
  exit 1
fi

for shot in "${shots[@]}"; do
  if [ ! -s "run/screenshots/${shot}.png" ]; then
    echo "Missing capture run/screenshots/${shot}.png" >&2
    exit 1
  fi
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
