"""Build the mini-player close candidate from the pinned v2.5.1-dev.1 MPP."""

from pathlib import Path
from runpy import run_path

HERE = Path(__file__).resolve().parent

if __name__ == '__main__':
    build = run_path(str(HERE.parent / 'v2.5.1-dev.1' / 'build.py'))['build']
    build(base_version='2.5.1-dev.1',
          baseline_hash='e14514b17a0d3f7a41a6fa78848f6cad8c95246a66a435bed9eeae2441401703',
          version='2.5.1-dev.2', patch=HERE / 'close-mini-player.patch',
          changed_classes={'e/e/a/PlaybackBar221.smali'})
