#!/usr/bin/env python3
"""Bounded diagnostic summary. Original input and mandatory validation stay authoritative."""
import argparse
from collections import Counter, OrderedDict
import hashlib
import json
from pathlib import Path
import re

MAX_LINE = 65536                 # data bytes, excluding LF
MAX_KEY = 512                    # characters stored directly in counters
MAX_SOURCES = 512
MAX_DISTINCT = 10000
LEVEL = frozenset("EWF")
MESSAGE = re.compile(r"\b(?:fatal|exception|error|failed|failure|warning|warn|anr)\b", re.I)
STAMP = re.compile(r'^(?:\d{4}-)?\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d+\s+')
THREAD = re.compile(r'^(\d+)\s+(\d+)\s+([VDIWEFAS])\s+([^:]+):\s?', re.I)
BRIEF = re.compile(r'^([VDIWEFAS])/([^:(]+)(?:\(\s*(\d+)\s*\)\s*)?:\s?', re.I)
TRACE = re.compile(r'^\s*(?:at\s+|Caused by:|Suppressed:|\.\.\. \d+ more)', re.I)


def bounded_lines(stream, digest):
    """Yield (line bytes without LF or None if oversized, original on-wire size)."""
    while raw := stream.readline(MAX_LINE + 1):
        digest.update(raw)
        size = len(raw)
        if size <= MAX_LINE or raw.endswith(b'\n'):
            yield raw.removesuffix(b'\n'), size
            continue
        while tail := stream.readline(MAX_LINE + 1):
            digest.update(tail)
            size += len(tail)
            if tail.endswith(b'\n'):
                break
        yield None, size


def key_for(value):
    return value if len(value) <= MAX_KEY else hashlib.sha256(value.encode('utf-8')).digest()


class Summary:
    def __init__(self, limit=20, max_distinct=MAX_DISTINCT):
        if not 0 <= limit <= max_distinct <= MAX_DISTINCT or max_distinct < 1:
            raise ValueError(f'require 0 <= limit <= max_distinct <= {MAX_DISTINCT}, max_distinct positive')
        self.limit, self.maximum = limit, max_distinct
        self.counts = Counter()
        self.examples = {}
        self.active = OrderedDict()
        self.previous = None
        self.lines = self.size = self.matched = self.overflow = 0
        self.trace_lines = self.orphan = self.evicted = self.large = self.invalid = self.long_keys = 0

    def feed(self, raw, size):
        self.lines += 1
        self.size += size
        if raw is None:
            self.large += 1
            self.active.clear()
            self.previous = None
            return
        try:
            line = raw.decode('utf-8').rstrip()
        except UnicodeDecodeError:
            self.invalid += 1
            # Preserve distinct malformed byte values internally; examples are escaped at output.
            line = raw.decode('utf-8', 'backslashreplace').rstrip()
        prefix = STAMP.match(line)
        body = line[prefix.end():] if prefix else line
        thread = THREAD.match(body) if ':' in body else None
        brief = BRIEF.match(body) if not thread and ':' in body else None
        level = ''
        source = ('plain',)
        if thread:
            pid, tid, level, tag = thread.groups()
            tag = tag.strip()
            source = ('thread', key_for(pid), key_for(tid), key_for(tag))
            body = body[thread.end():]
        elif brief:
            level, tag, pid = brief.groups()
            tag = tag.strip()
            source = ('brief', key_for(pid or ''), key_for(tag))
            body = body[brief.end():]
        if TRACE.match(body):
            # Unprefixed continuations can follow a plain/brief header immediately,
            # never inherit a PID/TID across an intervening source or an unknown line.
            if source == ('plain',) and self.previous and self.previous[0] == 'brief':
                source = self.previous
            self.trace_lines += 1
            eligible = source != ('plain',) or self.previous == source
            if eligible and source in self.active:
                active = self.active[source]
                self.active.move_to_end(source)
                if active in self.examples:
                    row = self.examples[active]
                    row['trace_lines'] += 1
                    if len(row['trace']) < 8:
                        row['trace'].append({'line': self.lines, 'text': body[:500], 'truncated': len(body) > 500})
            else:
                self.orphan += 1
            self.previous = source
            return
        self.previous = source
        if level.upper() not in LEVEL and not MESSAGE.search(body):
            self.active.pop(source, None)
            return
        self.matched += 1
        text = f'{level.upper()}/{tag}: {body}' if level else body
        key = key_for(text)
        self.long_keys += isinstance(key, bytes)
        if key in self.counts or len(self.counts) < self.maximum:
            self.counts[key] += 1
            if len(self.examples) < self.limit and key not in self.examples:
                self.examples[key] = {'line': self.lines, 'text': text[:500], 'truncated': len(text) > 500,
                                      'trace': [], 'trace_lines': 0}
        else:
            self.overflow += 1
        self.active[source] = key
        self.active.move_to_end(source)
        if len(self.active) > MAX_SOURCES:
            self.active.popitem(last=False)
            self.evicted += 1

    def result(self, digest):
        n = len(self.counts)
        return {"sha256": digest, "bytes": self.size, "lines": self.lines,
                "matched_lines": self.matched, "distinct_matches": n if not self.overflow and not self.large else None,
                "distinct_matches_lower_bound": n + bool(self.overflow),
                "untracked_matched_lines": self.overflow, "distinct_limit": self.maximum,
                "omitted_distinct_matches": None if self.overflow or self.large else n - len(self.examples),
                "examples": [dict(row, count=self.counts[k], omitted_trace_lines=row['trace_lines']-len(row['trace']))
                             for k, row in self.examples.items()],
                "trace_lines": self.trace_lines, "orphan_trace_lines": self.orphan,
                "evicted_source_contexts": self.evicted, "unclassified_oversize_lines": self.large,
                "invalid_utf8_lines": self.invalid, "hashed_key_lines": self.long_keys,
                "classification_complete": not (self.large or self.invalid), "diagnostic_only": True}


def summarize(path, limit=20, max_distinct=MAX_DISTINCT):
    with path.open('rb') as stream:
        return summarize_stream(stream, limit, max_distinct)


def summarize_stream(stream, limit=20, max_distinct=MAX_DISTINCT):
    digest = hashlib.sha256()
    state = Summary(limit, max_distinct)
    for raw, size in bounded_lines(stream, digest):
        state.feed(raw, size)
    return state.result(digest.hexdigest())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("log", type=Path)
    parser.add_argument("--limit", type=int, default=20)
    parser.add_argument("--max-distinct", type=int, default=MAX_DISTINCT)
    args = parser.parse_args()
    try:
        report = summarize(args.log, args.limit, args.max_distinct)
    except ValueError as error:
        parser.error(str(error))
    print(json.dumps(report, ensure_ascii=True, indent=2))


if __name__ == "__main__":
    main()
