#!/usr/bin/env python3
"""Prepare release files for semantic-release; publication is handled separately."""
import datetime
import json
import os
from pathlib import Path
import re
import subprocess
import sys
from set_release_version import PROP
from prepare_release_metadata import bundle_version, prepare

VERSION = re.compile(r'(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)(?:-dev\.(0|[1-9][0-9]*))?\Z')

def replace_version(text, target):
    new=VERSION.fullmatch(target)
    matches=list(PROP.finditer(text))
    if not new or len(matches)!=1: raise ValueError('Invalid version or version property')
    match=matches[0]; old=VERSION.fullmatch(match.group(2))
    if not old: raise ValueError('Invalid existing version')
    def key(m):
        major,minor,patch,pre=m.groups()
        return (int(major),int(minor),int(patch), 1 if pre is None else 0, int(pre or 0))
    if key(new)<=key(old): raise ValueError('Release version must be newer than source version')
    return text[:match.start(2)]+target+text[match.end(2):]

def refresh_readme():
    subprocess.run([sys.executable, 'tools/generate_patches_readme.py',
                    'ginDoki19/gin-patches', 'source', 'patches-list.json', 'README.md'], check=True)

def main():
    if len(sys.argv)!=2 or not VERSION.fullmatch(sys.argv[1]): raise ValueError('Expected valid release version')
    prerelease='-dev.' in sys.argv[1]
    is_dev=os.environ.get('CI_COMMIT_BRANCH') in ('dev','integration/dev')
    if prerelease != is_dev: raise ValueError('Version does not match release branch')
    v=sys.argv[1]; props=Path('gradle.properties')
    with props.open('r',encoding='utf-8',newline='') as f: old=f.read()
    new=replace_version(old,v)
    with props.open('w',encoding='utf-8',newline='') as f:f.write(new)
    gradle=str(Path.cwd()/'gradlew.bat') if os.name=='nt' else './gradlew'
    subprocess.run([gradle,':patches:generatePatchesList','--no-daemon','--max-workers=1','-Dorg.gradle.parallel=false','-Pkotlin.compiler.execution.strategy=in-process'],check=True)
    bundle=Path('patches/build/libs')/f'patches-{v}.mpp'
    if bundle_version(bundle)!=v:raise ValueError('Bundle version mismatch')
    patch_list=json.loads(Path('patches-list.json').read_text(encoding='utf8'))
    if patch_list.get('version')!=v or not patch_list.get('patches'):raise ValueError('Generated patch list version mismatch')
    package='gin-integration-release' if os.environ.get('CI_COMMIT_BRANCH','').startswith('integration/') else 'gin-patches'
    url=f'https://gitlab.com/api/v4/projects/ginDoki19%2Fgin-patches/packages/generic/{package}/{v}/patches-{v}.mpp'
    metadata=prepare(bundle,url,f'Gin Patches {v}. See the GitLab release for details.',datetime.datetime.now(datetime.timezone.utc).isoformat())
    Path('patches-bundle.json').write_text(json.dumps(metadata,indent=2,ensure_ascii=False)+'\n',encoding='utf8')
    refresh_readme()
    print('Prepared bundle and metadata for',v)

if __name__=='__main__':
    try:main()
    except (ValueError,OSError,KeyError,subprocess.CalledProcessError) as exc:
        print('Release preparation failed:',str(exc),file=sys.stderr);sys.exit(1)
