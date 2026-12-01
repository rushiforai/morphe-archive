#!/bin/sh
# Run from the repo root (~/morphe-x).
set -e
rm -rf patches/src/main/kotlin/app/template/patches/example
rm -f extensions/extension/src/main/java/app/template/extension/extension/ExamplePatch.java
git add -A
git commit -qm "Add X swipe-to-fullscreen patch" || true
echo "OK: files applied. Now push this repo to your GitHub and run the 'Build X patch' workflow."
