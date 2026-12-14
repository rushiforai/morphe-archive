#!/usr/bin/env python3
"""In-memory diagnostic cache, never used for release or mandatory checks."""
from collections import OrderedDict
import hashlib
import json
import re
import sys
from pathlib import Path
from compact_log import summarize

class DiagnosticCache:
    def __init__(self, max_entries=16):
        if max_entries < 1:
            raise ValueError('max_entries must be positive')
        self.max_entries = max_entries
        self.entries = OrderedDict()
        self.tool_identity = (
            hashlib.sha256(Path(__file__).read_bytes()).hexdigest(),
            hashlib.sha256(Path(sys.modules[summarize.__module__].__file__).read_bytes()).hexdigest(),
        )

    def report(self, path, sha, limit=20):
        if not re.fullmatch(r"[0-9a-f]{40}", sha):
            raise ValueError("full commit SHA required")
        path = Path(path)
        with path.open('rb') as stream:
            digest = hashlib.file_digest(stream, 'sha256').hexdigest()
        key = (digest, sha, limit, sys.version,
               self.tool_identity)
        if key in self.entries:
            self.entries.move_to_end(key)
            return json.loads(self.entries[key]), True
        report = summarize(path, limit)
        if report["sha256"] != digest:
            raise ValueError("input changed during analysis")
        self.entries[key] = json.dumps(report)
        while len(self.entries) > self.max_entries:
            self.entries.popitem(last=False)
        return report, False
