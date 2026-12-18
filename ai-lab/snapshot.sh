#!/bin/sh
# Freeze the current jar and res/ into DIR so a long A/B run is not broken by rebuilding or by new .ai profiles.
# Usage: ai-lab/snapshot.sh DIR   then   FORGE_JAR=DIR/forge.jar FORGE_CWD=DIR python3 ai-lab/ab_test.py ...
set -e
ROOT=$(cd "$(dirname "$0")/.." && pwd)
DIR=$1
rm -rf "$DIR"; mkdir -p "$DIR"
cp -al "$ROOT/forge-gui/res" "$DIR/res"     # hard links: card scripts are never edited in place
rm -rf "$DIR/res/ai"; cp -r "$ROOT/forge-gui/res/ai" "$DIR/res/ai"   # profiles: real copies
cp "$ROOT/forge-gui-desktop/target/forge.jar" "$DIR/forge.jar"
echo "snapshot $DIR"
