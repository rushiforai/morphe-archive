#!/usr/bin/env python3
"""
KazeXor REA Query CLI — Fast SQLite query interface for AI Coding Agents & Developers.

Usage examples:
  python scripts/rea_query.py --app locket --classes "Camera"
  python scripts/rea_query.py --app messenger --methods "onCreate" --limit 25
  python scripts/rea_query.py --app photos --strings "pixel"
  python scripts/rea_query.py --app instagram --resources "settings"
  python scripts/rea_query.py --app netflix --native
  python scripts/rea_query.py --app zalo --entry-points
  python scripts/rea_query.py --all --stats
"""
from __future__ import annotations

import argparse
import json
import pathlib
import sqlite3
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
REA_APPS = ROOT / "rea" / "apps"


def query_db(db_path: pathlib.Path, sql: str, params: tuple) -> list:
    conn = sqlite3.connect(str(db_path))
    conn.row_factory = sqlite3.Row
    rows = [dict(r) for r in conn.execute(sql, params).fetchall()]
    conn.close()
    return rows


def main() -> int:
    ap = argparse.ArgumentParser(description="Query KazeXor REA SQLite indexes")
    ap.add_argument("--app", help="App slug (e.g. locket, instagram, zalo)")
    ap.add_argument("--all", action="store_true", help="Run across all indexed apps")
    ap.add_argument("--stats", action="store_true", help="Show index stats")
    ap.add_argument("--classes", help="Search classes by substring")
    ap.add_argument("--methods", help="Search methods by name or short_id substring")
    ap.add_argument("--fields", help="Search fields by name or type substring")
    ap.add_argument("--strings", help="Search DEX strings by substring")
    ap.add_argument("--resources", help="Search resource names or IDs")
    ap.add_argument("--xrefs", help="Search cross-references by target class substring")
    ap.add_argument("--native", action="store_true", help="List native .so libraries")
    ap.add_argument("--entry-points", action="store_true", help="List Android components")
    ap.add_argument("--limit", type=int, default=30)
    ap.add_argument("--json", action="store_true", help="Output JSON")
    args = ap.parse_args()

    slugs = []
    if args.all:
        slugs = sorted(d.name for d in REA_APPS.iterdir() if d.is_dir() and (d / "indexes" / "rea_index.sqlite").is_file())
    elif args.app:
        slugs = [args.app]
    else:
        ap.error("Specify --app <slug> or --all")

    out = {}
    for slug in slugs:
        db = REA_APPS / slug / "indexes" / "rea_index.sqlite"
        if not db.is_file():
            print(f"ERROR: Index not found for {slug}: {db}", file=sys.stderr)
            return 1
        like = lambda s: f"%{s}%"
        if args.stats:
            s_file = REA_APPS / slug / "indexes" / "summary.json"
            out[slug] = json.loads(s_file.read_text(encoding="utf-8")) if s_file.is_file() else {}
        elif args.classes:
            out[slug] = query_db(db, "SELECT full_name, super_class, obfuscated, methods, fields FROM classes WHERE full_name LIKE ? LIMIT ?", (like(args.classes), args.limit))
        elif args.methods:
            out[slug] = query_db(db, "SELECT cls, name, short_id, ret, access FROM methods WHERE name LIKE ? OR short_id LIKE ? LIMIT ?", (like(args.methods), like(args.methods), args.limit))
        elif args.fields:
            out[slug] = query_db(db, "SELECT cls, name, type, access FROM fields WHERE name LIKE ? OR type LIKE ? LIMIT ?", (like(args.fields), like(args.fields), args.limit))
        elif args.strings:
            out[slug] = query_db(db, "SELECT value, category FROM strings WHERE value LIKE ? LIMIT ?", (like(args.strings), args.limit))
        elif args.resources:
            out[slug] = query_db(db, "SELECT res_id, res_type, res_name FROM resources WHERE res_name LIKE ? OR res_id LIKE ? LIMIT ?", (like(args.resources), like(args.resources), args.limit))
        elif args.xrefs:
            out[slug] = query_db(db, "SELECT target, use_in_count, sample_callers FROM xrefs WHERE target LIKE ? ORDER BY use_in_count DESC LIMIT ?", (like(args.xrefs), args.limit))
        elif args.native:
            out[slug] = query_db(db, "SELECT abi, lib_name, size_bytes, elf_arch, jni_exports FROM native_libs ORDER BY size_bytes DESC LIMIT ?", (args.limit,))
        elif args.entry_points:
            out[slug] = query_db(db, "SELECT component_type, name, exported, intent_actions FROM entry_points LIMIT ?", (args.limit,))
        else:
            ap.error("Specify a query mode (--stats, --classes, --methods, --fields, --strings, --resources, --xrefs, --native, --entry-points)")

    if args.json:
        print(json.dumps(out, ensure_ascii=False, indent=2))
    else:
        for slug, rows in out.items():
            print(f"=== {slug} ===")
            if isinstance(rows, dict):
                ic = rows.get("indexCounts", {})
                print(f"  v={rows.get('versionName')} ({rows.get('versionCode')}) | cls={ic.get('classes')} mth={ic.get('methods')} str={ic.get('strings')} res={ic.get('resources')} so={ic.get('native_libs')} | risk={rows.get('compatibilityRisk')}")
            else:
                print(f"  matches: {len(rows)}")
                for r in rows[:args.limit]:
                    print("  ", json.dumps(r, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    sys.exit(main())
