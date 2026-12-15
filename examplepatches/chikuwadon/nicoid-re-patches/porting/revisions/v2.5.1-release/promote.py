"""Stamp the verified dev.3 payload with the stable version."""
from pathlib import Path
from runpy import run_path

build = run_path(str(Path(__file__).resolve().parent.parent / 'v2.5.1-dev.1/build.py'))['build']
build(base_version='2.5.1-dev.3',
      baseline_hash='41179da1437e49adeadbb99aa66f1454740d5b9cb1054da397e0bfcc3830727c',
      version='2.5.1', patch=None, changed_classes=set())
