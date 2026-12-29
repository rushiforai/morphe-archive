"""Current cumulative comment regressions without regenerating a private parent.

The only previous-MPP dependency in the dev.2 verifier is the unrebased
ScrollingTimeline267$Entry baseline. The independently reviewed public v2.6.6
and accepted dev.1 Entry disassemblies are byte-identical (Baksmali 28,
SHA-256 f0ac97d65694fb001b17783fdebc0407902348951400b12e891cb5a6203a04f1).
Pin the public input as a whole, then run all existing dev.2 actual regression
and equal-condition coordinate comparisons directly against the final MPP.
"""
from pathlib import Path
import hashlib
import importlib.util
import sys


PUBLIC_SHA='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
PUBLIC_BYTES=11512850


def main():
    if len(sys.argv)!=4:
        raise SystemExit('usage: verify.py PUBLIC_V266_MPP CURRENT_MPP PUBLIC_TOOL_CACHE')
    public=Path(sys.argv[1]).resolve(strict=True)
    if public.stat().st_size!=PUBLIC_BYTES or hashlib.sha256(public.read_bytes()).hexdigest()!=PUBLIC_SHA:
        raise ValueError('unverified public baseline for comment clock regression')
    previous=Path(__file__).resolve().parents[2]/'v2.6.7-dev.2/comment/verify.py'
    spec=importlib.util.spec_from_file_location('accepted_comment_verifier',previous)
    module=importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    module.main()


if __name__=='__main__':
    main()
