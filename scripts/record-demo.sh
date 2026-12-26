#!/usr/bin/env bash
# Records the README demo GIFs into docs/: plays the scripted scenes in a game window, then encodes them.
# Needs a display and ffmpeg.
set -euo pipefail
cd "$(dirname "$0")/.."

frames=build/demo-frames
rm -rf "$frames"
./gradlew runClientGameTest -PrecordDemo

mkdir -p docs
for scene in step hover teleport; do
	ffmpeg -loglevel error -y -framerate 20 -i "$frames/$scene/%04d.png" \
		-vf "fps=20,scale=480:-1:flags=lanczos,split[a][b];[a]palettegen=stats_mode=diff[p];[b][p]paletteuse=dither=bayer:bayer_scale=4" \
		"docs/$scene.gif"
	echo "docs/$scene.gif $(du -h "docs/$scene.gif" | cut -f1)"
done
