"""Build the local audit candidate from the verified v2.5.1-dev.2 MPP."""

from pathlib import Path
from runpy import run_path

HERE = Path(__file__).resolve().parent

if __name__ == '__main__':
    build = run_path(str(HERE.parent / 'v2.5.1-dev.1' / 'build.py'))['build']
    build(base_version='2.5.1-dev.2',
          baseline_hash='b39cc39bd0e6dc19b8f0bfb466c9d50c49c534975705aa04665b1de730717f3d',
          version='2.5.1-dev.3', patch=HERE / 'cache.patch',
          changed_classes={'e/e/a/ImageDiskCache.smali', 'e/e/a/PageCache.smali'})
