"""Shared cached loaders and test helpers for tests/python."""
from __future__ import annotations

import contextlib, functools, importlib.util, io, json, os, subprocess, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPTS_DIR = ROOT / "scripts"
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))


@functools.lru_cache(maxsize=None)
def load_module(name: str, rel_path: str):
    spec = importlib.util.spec_from_file_location(name, ROOT / rel_path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


@functools.lru_cache(maxsize=None)
def read_text(rel_path: str) -> str:
    return (ROOT / rel_path).read_text(encoding="utf-8")


@functools.lru_cache(maxsize=None)
def load_json(rel_path: str):
    return json.loads(read_text(rel_path))


@functools.lru_cache(maxsize=None)
def load_jsonl_dicts(rel_path: str) -> tuple[dict, ...]:
    return tuple(json.loads(s) for raw in read_text(rel_path).splitlines() if (s := raw.strip()))


@functools.lru_cache(maxsize=1)
def tracked_files() -> tuple[str, ...]:
    if (ROOT / ".git").exists():
        return tuple(l.strip() for l in subprocess.check_output(["git", "-C", str(ROOT), "ls-files"], text=True, encoding="utf-8").splitlines() if l.strip())
    collected = []
    for dp, dns, fns in os.walk(ROOT):
        dns[:] = [d for d in dns if d != ".git"]
        collected.extend(os.path.relpath(os.path.join(dp, fn), ROOT) for fn in fns)
    return tuple(collected)


@functools.lru_cache(maxsize=1)
def load_bangla_lexicon():
    return load_module("ml_java_emit", "scripts/ml_java_emit.py").load_valid_lexicon()


@functools.lru_cache(maxsize=1)
def load_english_lexicon():
    return load_module("score_dictation", "scripts/score_dictation.py").load_english_lexicon()


@functools.lru_cache(maxsize=1)
def load_loan_repair_refs():
    b = load_module("build_bangla_loan_repair", "scripts/build_bangla_loan_repair.py")
    ov, cu, co, nh = b.parse_loan_spell_java()
    return {"valid_bn": load_bangla_lexicon(), "spoken_bn": b.load_spoken_lexicon(), "ov": ov, "cu": cu, "co": co, "nh": nh, "bench_tokens": b.load_benchmark_expected_tokens()}


def clone_slice(cases, count: int) -> list[dict]:
    return [dict(c) for c in cases[:count]]


def check_dup_id(tc, scorer, base):
    c = clone_slice(base, 4); c[1]["id"] = c[0]["id"]
    tc.assertTrue(any("duplicate id" in e for e in scorer.validate_benchmark(c)))


def check_dup_mode_input(tc, scorer, base):
    c = clone_slice(base, 4); c[1]["mode"] = c[0]["mode"]; c[1]["input"] = c[0]["input"]
    tc.assertTrue(any("duplicate (mode, input)" in e for e in scorer.validate_benchmark(c)))


def check_eval_overlap(tc, scorer, base, field="expected", msg="leaks/overlaps"):
    c = clone_slice(base, 4)
    tc.assertTrue(any(msg in e for e in scorer.validate_benchmark(c, [{"id": "bn-01", "lang": "bn", "say": c[0][field]}])))


def check_vacuous_non_exact(tc, scorer, base):
    c = clone_slice(base, 4); c[0].update(exact=False, must_contain=[], must_not_contain=[])
    tc.assertTrue(any("exact=false requires" in e for e in scorer.validate_benchmark(c)))


def check_malformed_bengali(tc, scorer, base, exp_key="expected"):
    tc.assertTrue(scorer.is_well_formed_bengali("বাংলা ভাষায় কথা বলছি।"))
    for bad in ("\u09beবাংলা", "বা\u09dc\u09bcি", "ব\u09cd\u09dfাপার", "ব\u09cd\u09af\u09bcাপার", "বাংলা\u09cd "):
        tc.assertFalse(scorer.is_well_formed_bengali(bad))
    c = clone_slice(base, 4); c[0][exp_key] = "বা\u09dcি"
    if exp_key == "expected":
        c[0]["must_contain"] = []
    tc.assertTrue(any("not Unicode NFC" in e for e in scorer.validate_benchmark(c)))


def run_inproc(main_fn, argv: list[str], stdin: str | None = None) -> tuple[int, str, str]:
    out, err, old_stdin = io.StringIO(), io.StringIO(), sys.stdin
    try:
        if stdin is not None:
            sys.stdin = io.StringIO(stdin)
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
            rc = main_fn(argv)
    finally:
        sys.stdin = old_stdin
    return rc, out.getvalue(), err.getvalue()


def run_subproc(script_path: Path, *args: str, stdin: str | None = None, env=None) -> subprocess.CompletedProcess:
    return subprocess.run([sys.executable, str(script_path), *args], cwd=str(ROOT), capture_output=True, text=True, input=stdin, env=env, check=False)
