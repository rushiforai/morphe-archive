"""Read-only verification router for the current stable promotion; never publishes."""
import argparse
import os
from pathlib import Path
import subprocess

from current_build import ROOT, PY, checked, digest, load, need


def layout(root):
    c, _, _ = load(root)
    v = c['version']
    need('-' not in v, 'stable verification requires a stable contract')
    rel = 'porting/revisions/v'+v+'-release/'
    pin = checked(root, rel+'stable.sha256').read_text()
    name = 'patches-'+v+'.mpp'
    need(pin == c['sha256']+'  '+name+'\n', 'promotion pin differs from source contract')
    return v, c['sha256'], checked(root,'.github/scripts/prepare-v'+v+'-mpp.sh'), [
        checked(root, rel+f) for f in ('verify.py','reproduce.py','online-metadata.py')], root/'patches/build/libs'/name


def run(root, op, env):
    v, pin, script, sources, bundle = layout(root)
    def call(*argv, settings=None):
        subprocess.run(argv, cwd=root, env=settings or env, check=True)
    if op == 'lint':
        call('bash','-n',script)
        for s in sources:
            compile(s.read_bytes(),str(s),'exec')
    elif op == 'prepare':
        need(env.get('GITHUB_ACTIONS')=='true' and env.get('GITHUB_REF')=='refs/heads/main',
             'verification preparation requires main on Actions')
        call('bash', script, settings={**env,'NICOID_OFFICIAL_RELEASE_APPROVED':'VERIFY'})
    else:
        checked(root, bundle.relative_to(root))
        need(digest(bundle)==pin, 'staged stable differs from reviewed source contract')
        if op == 'check':
            call(*PY,'.github/scripts/verify-release-mpp.py','check',v,bundle)
        else:
            jdk=env['JAVA_HOME_21_X64']
            path=Path(env['RUNNER_TEMP'])
            call(*PY,'porting/patcher-compat/ci/canary.py','--mode','full','--mpp',bundle,
                 '--sha256',pin,'--cache',path/'stable-patcher-hosts','--work',path/'stable-patcher-canary',
                 settings={**env,'JAVA_HOME':jdk,'PATH':jdk+'/bin:'+env['PATH']})


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('operation',choices=('lint','prepare','check','hosts'))
    run(ROOT, p.parse_args().operation, dict(os.environ))
