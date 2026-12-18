#!/usr/bin/env python3
"""The contract audit must work in a clean checkout without a work/ pickle."""
import pathlib, shutil, subprocess, sys, tempfile
root = pathlib.Path(__file__).resolve().parent.parent
with tempfile.TemporaryDirectory() as tmp:
    target = pathlib.Path(tmp)
    for rel in ('scripts/audit_contracts.py', 'scripts/verify_runtime_ids.py',
                'data/module_index_355.10.json.gz', 'patches/src/main/resources/fifix/bootstrap.js'):
        dest = target / rel
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(root / rel, dest)
    assert not (target / 'work/bundle_exports.pkl').exists()
    run = subprocess.run([sys.executable, 'scripts/audit_contracts.py'], cwd=target, text=True, capture_output=True)
    assert run.returncode == 0, run.stdout + run.stderr
    assert 'contract pairs checked:' in run.stdout and 'cannot pass: 0' in run.stdout, run.stdout
    assert (target / 'work/bundle_exports.pkl').is_file(), 'clean-checkout cache was not created'
print('PASS: contract audit reconstructs its index in a clean checkout')
