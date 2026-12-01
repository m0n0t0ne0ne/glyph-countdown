#!/usr/bin/env bash
# Renders the website's clips (docs/media) from the app's own drawing code.
# Needs a JDK, python3 with Pillow, and ffmpeg. Run from the repository root: tools/render-clips/render.sh
set -euo pipefail
ROOT=$(pwd); T=$(mktemp -d); OUT=docs/media
mkdir -p "$T/src" "$T/cls" "$OUT/faces" "$OUT/timesup"
A=app/src/com/glyphcountdown/app
cp $A/MatrixRenderer.java $A/CountdownStyles.java $A/DraftStyles.java $A/MorphEngine.java $A/DraftAnims.java "$T/src/"
cp tools/render-clips/Render.java "$T/src/"
cp tools/render-clips/TimerStateStub.java "$T/src/TimerState.java"   # the real TimerState needs Android
javac -d "$T/cls" "$T"/src/*.java
run(){ java -cp "$T/cls" com.glyphcountdown.app.Render "$@"; }
enc(){ ffmpeg -v error -y -framerate 30 -i "$1/f%04d.png" -c:v libx264 -pix_fmt yuv420p -crf 26 -preset slow -movflags +faststart -an "$2"
       ffmpeg -v error -y -i "$1/f${3:-0000}.png" -q:v 3 "${2%.mp4}.jpg"; rm -rf "$1"; }
run "$T/hero" hero Ring 25 720 15 12 && enc "$T/hero" $OUT/hero-ring.mp4
for s in Ring Pie Iris Tide Spokes Ticks Radar Protractor Depth Plan; do
  f=$(echo $s | tr A-Z a-z); run "$T/$f" face $s 25 400 6 1500 && enc "$T/$f" $OUT/faces/$f.mp4; done
run "$T/r13" face Ring 13 400 6 1500 && enc "$T/r13" $OUT/faces/ring-13.mp4
run "$T/p13" face Protractor 13 400 6 1500 && enc "$T/p13" $OUT/faces/protractor-13.mp4
for s in Default Kaleido Tide Totem Lattice Moiré Weave Glyph Knot Explode Ruler; do
  f=$(echo "$s" | tr A-Z a-z | sed 's/é/e/'); L=8; [ $s = Totem ] && L=12; [ $s = Default ] && L=4
  run "$T/$f" anim "$s" 25 400 $L && enc "$T/$f" $OUT/timesup/$f.mp4 0040; done
for th in dark light; do python3 tools/render-clips/widget_clip.py "$T/w$th" $th && enc "$T/w$th" $OUT/widget-2x2-$th.mp4; done
rm -rf "$T"; echo "clips written to $OUT"
