#!/usr/bin/env python3
"""Synthetic diagnostic comparison; not a release or device benchmark."""
import hashlib
import io
import json
from pathlib import Path
import statistics
import tempfile
import time
import tracemalloc

from compact_log import summarize, summarize_stream

def measure(fn):
    times, peaks = [], []
    for _ in range(5):
        start = time.perf_counter()
        result = fn()
        times.append(time.perf_counter() - start)
    tracemalloc.start()
    try:
        result = fn()
        peaks.append(tracemalloc.get_traced_memory()[1])
    finally:
        tracemalloc.stop()
    return result, {"median_ms": statistics.median(times)*1000, "peak_python_bytes": max(peaks)}

def main():
    with tempfile.TemporaryDirectory() as directory:
        path = Path(directory) / "synthetic.log"
        path.write_bytes(b"12-12 01:00:00.001 E/test: error\nwarning repeated\n" * 20000)
        def before():
            raw = path.read_bytes()
            log = io.TextIOWrapper(io.BytesIO(raw)).read()
            report = summarize(path)
            if report["sha256"] != hashlib.sha256(raw).hexdigest():
                raise ValueError("input changed")
            return len(log), report
        def after():
            raw = path.read_bytes()
            log = io.TextIOWrapper(io.BytesIO(raw)).read()
            return len(log), summarize_stream(io.BytesIO(raw))
        old, old_stats = measure(before)
        new, new_stats = measure(after)
        if old != new:
            raise ValueError("diagnostic results differ")
        print(json.dumps({"synthetic": True, "input_bytes": path.stat().st_size,
                          "output_bytes": len(json.dumps(new[1]).encode()),
                          "before": old_stats, "after": new_stats}, indent=2))

if __name__ == "__main__":
    main()
