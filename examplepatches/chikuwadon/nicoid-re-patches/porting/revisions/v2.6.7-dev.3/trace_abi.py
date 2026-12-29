"""Signature projection of the actual public-parent app ABI.

The canonical build must derive the same seed from its full parent ABI and
its actual production D8 donor. CodeQL compiles real source with this small
signature-only input, never a precompiled application payload. Any ABI drift
or missing source fails the build/trace instead of being silently accepted.
"""
import importlib.util
import json
from pathlib import Path

HERE = Path(__file__).resolve().parent
REV = HERE.parent
ROOT = REV.parents[1]
BASE = REV / 'v2.6.5-dev.12'
LOCK = HERE / 'codeql-abi.json'


def _load_seed_tool():
    path = BASE / 'codeql_seed.py'
    spec = importlib.util.spec_from_file_location('public_abi_trace_seed', path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def read_seed():
    def unique(pairs):
        result = dict(pairs)
        if len(result) != len(pairs):
            raise ValueError('duplicate trace ABI owner')
        return result

    seed = json.loads(LOCK.read_text(encoding='utf-8'), object_pairs_hook=unique)
    if not isinstance(seed, dict) or not seed or any(
        not isinstance(lines, list) or not lines or
        not all(isinstance(line, str) for line in lines) for lines in seed.values()
    ):
        raise ValueError('invalid public ABI projection')
    return seed


def verify_seed(abi, donor):
    expected = read_seed()
    actual = _load_seed_tool().derive(abi, donor)
    if actual != expected:
        raise ValueError('CodeQL projection does not match the actual public ABI and compiled owners')
    print('PASS verified CodeQL signature projection:', len(actual), 'owners')


def stage(root):
    read_seed()
    _load_seed_tool().stage(LOCK, root)
