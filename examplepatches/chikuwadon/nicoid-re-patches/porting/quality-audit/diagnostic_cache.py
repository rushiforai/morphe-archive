#!/usr/bin/env python3
"""Content-verified, process-local LRU. Never used for mandatory gates."""
from collections import OrderedDict
import hashlib
import json
import os
from pathlib import Path
import re
import sys

import compact_log


def identity(st):
    return st.st_dev, st.st_ino, st.st_size, st.st_mtime_ns, st.st_ctime_ns


class DiagnosticCache:
    def __init__(self, max_entries=16, max_bytes=4*1024*1024):
        if min(max_entries, max_bytes) < 1:
            raise ValueError('positive entry and serialized-byte bounds required')
        self.max_entries, self.max_bytes = max_entries, max_bytes
        self.entries = OrderedDict()
        self.retained_bytes = 0
        self.tool_identity = tuple(hashlib.sha256(Path(p).read_bytes()).hexdigest()
                                   for p in (__file__, compact_log.__file__))

    def report(self, path, sha, limit=20, max_distinct=compact_log.MAX_DISTINCT):
        if not re.fullmatch(r"[0-9a-f]{40}", sha):
            raise ValueError("full commit SHA required")
        path = Path(path)
        config = (sha, limit, max_distinct, sys.version, self.tool_identity)
        with path.open('rb') as stream:
            signature = identity(os.fstat(stream.fileno()))
            def stable():
                if identity(os.fstat(stream.fileno())) != signature or identity(path.stat()) != signature:
                    raise ValueError("input changed during analysis")
            # A new configuration needs only one source scan. Otherwise verify
            # content before a hit. A changed file can need two scans, of the
            # SAME open descriptor; never trust inode, size, mtime or pathname alone.
            digest = None
            if any(other == config for _, other in self.entries):
                digest = hashlib.file_digest(stream, 'sha256').hexdigest()
                stable()
                key = (digest, config)
                if key in self.entries:
                    self.entries.move_to_end(key)
                    return json.loads(self.entries[key]), True
                stream.seek(0)
            report = compact_log.summarize_stream(stream, limit, max_distinct)
            stable()
            if digest is not None and report["sha256"] != digest:
                raise ValueError("input changed during analysis")
        key = (report['sha256'], config)
        encoded = json.dumps(report, separators=(',', ':')).encode()
        if len(encoded) <= self.max_bytes:
            self.entries[key] = encoded
            self.retained_bytes += len(encoded)
            while len(self.entries) > self.max_entries or self.retained_bytes > self.max_bytes:
                self.retained_bytes -= len(self.entries.popitem(last=False)[1])
        return report, False
