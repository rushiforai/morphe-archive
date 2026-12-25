#!/usr/bin/env python3
"""Compact diagnostic output; never substitutes for a verification result."""
import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import re

PATTERN = re.compile(r"\b(?:fatal|exception|error|failed|failure|warning|warn|anr)\b|\b[EW]/|\s[EW]\s", re.I)

TIMESTAMP = re.compile(r'^(?:\d{4}-)?\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d+\s+')

THREADTIME = re.compile(r'^(\d+)\s+(\d+)\s+([VDIWEFAS])\s+([^:]+):\s?')

TRACE = re.compile(r'^\s*(?:at\s+|Caused by:|Suppressed:|\.\.\. \d+ more)')

def summarize(path, limit=20, max_distinct=10000):
    with path.open('rb') as stream:
        return summarize_stream(stream, limit, max_distinct)


def summarize_stream(stream, limit=20, max_distinct=10000):
    if limit < 0:
        raise ValueError('limit must be nonnegative')
    if max_distinct < 1 or limit > max_distinct:
        raise ValueError('max_distinct must be positive and at least limit')
    overflow = matched = 0
    counts = Counter()
    examples = {}
    digest = hashlib.sha256()
    lines = size = 0
    active = None
    active_source = None
    traces = {}
    trace_counts = Counter()
    for raw in stream:
        digest.update(raw)
        size += len(raw)
        lines += 1
        line = raw.decode("utf-8", errors="replace").rstrip()
        normalized = TIMESTAMP.sub('', line)
        thread = THREADTIME.match(normalized)
        trace_text = normalized[thread.end():] if thread else normalized
        source = (thread[1], thread[2], thread[4].strip()) if thread else None
        if thread:
            normalized = f'{thread[3]}/{thread[4].strip()}: {trace_text}'
        if active is not None and source == active_source and TRACE.match(trace_text):
            if active in examples:
                trace_counts[active] += 1
                if len(traces[active]) < 8:
                    traces[active].append({'line': lines, 'text': trace_text[:500], 'truncated': len(trace_text)>500})
            continue
        else:
            active = None
        if PATTERN.search(line):
            key = normalized
            matched += 1
            active = key
            active_source = source
            if key not in counts and len(counts) >= max_distinct:
                overflow += 1
                continue
            counts[key] += 1
            if len(examples) < limit and key not in examples:
                examples[key] = lines
                traces[key] = []
    return {"sha256": digest.hexdigest(), "bytes": size, "lines": lines,
            "matched_lines": matched, "distinct_matches": len(counts) if not overflow else None,
            "distinct_matches_lower_bound": len(counts) + bool(overflow),
            "untracked_matched_lines": overflow, "distinct_limit": max_distinct,
            "omitted_distinct_matches": len(counts)-len(examples) if not overflow else None,
            "examples": [{"line": n, "count": counts[k], "text": k[:500],
                          "truncated": len(k)>500, "trace": traces[k], "trace_lines": trace_counts[k], "omitted_trace_lines": trace_counts[k]-len(traces[k])} for k,n in examples.items()],
            "diagnostic_only": True}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("log", type=Path)
    parser.add_argument("--limit", type=int, default=20)
    parser.add_argument("--max-distinct", type=int, default=10000)
    args = parser.parse_args()
    if args.limit < 0:
        parser.error("--limit must be nonnegative")
    if args.max_distinct < 1 or args.limit > args.max_distinct:
        parser.error("--max-distinct must be positive and at least --limit")
    print(json.dumps(summarize(args.log, args.limit, args.max_distinct), ensure_ascii=True, indent=2))

if __name__ == "__main__":
    main()
