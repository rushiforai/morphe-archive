#!/usr/bin/env python3
"""Host-only test; no APK or Android device required."""
from pathlib import Path
import subprocess
here = Path(__file__).resolve().parent
root = here.parents[1]
out = root / 'build/motion-cues-tests'
source = root / 'extensions/motion-cues/src/main/java/xyz/urro/motioncues'
out.mkdir(parents=True, exist_ok=True)
subprocess.run(['javac', '-d', str(out), str(source / 'Ride.java'), str(source / 'Sample.java'), str(here / 'RideTest.java')], check=True)
subprocess.run(['java', '-cp', str(out), 'xyz.urro.motioncues.RideTest'], check=True)
