"""Parallel independent compression streams, using the unchanged reference ZIP writer."""
import argparse
from concurrent.futures import ProcessPoolExecutor
import hashlib
import importlib.metadata
import importlib.util
import io
import multiprocessing
import os
from pathlib import Path
import time
from zipfile import ZipFile

spec = importlib.util.spec_from_file_location(
    'reference', Path(__file__).resolve().parent.parent/'revisions/v2.6.4-dev.19/compression/repack_zopfli.py')
ref = importlib.util.module_from_spec(spec)
spec.loader.exec_module(ref)
ORIGINAL = ref.deflate


def digest(data):
    return hashlib.sha256(data).hexdigest()


def compress(data):
    return ORIGINAL(data)


def inputs(source):
    with ZipFile(io.BytesIO(source)) as z:
        for info in z.infolist():
            plain = z.read(info)
            if info.filename == ref.CAST:
                yield from inputs(plain)
            elif len(plain) >= 4096:
                yield plain


def repack(source, expected, workers):
    with ProcessPoolExecutor(max_workers=workers,
                             mp_context=multiprocessing.get_context('fork')) as pool:
        futures = {}
        # Longest first; outer Cast depends on the nested results.
        for plain in sorted(inputs(source),key=len,reverse=True):
            key = digest(plain)
            if key not in futures:
                futures[key] = pool.submit(compress,plain)

        def use(data):
            key = digest(data)
            if key not in futures:
                futures[key] = pool.submit(compress,data)
            return futures[key].result()

        ref.deflate = use
        try:
            result, rows = ref.repackage(source)
        finally:
            ref.deflate = ORIGINAL
    ref.need(digest(result)==expected,'parallel compression digest')
    return result, rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('source',type=Path)
    parser.add_argument('output',type=Path)
    parser.add_argument('--expected-source-sha',required=True)
    parser.add_argument('--expected-output-sha',required=True)
    a = parser.parse_args()
    ref.need(importlib.metadata.version('zopfli')==ref.VERSION,'compressor version')
    ref.need(a.source.resolve()!=a.output.resolve(),'no overwrite')
    source = a.source.read_bytes()
    ref.need(digest(source)==a.expected_source_sha,'source digest')
    started = time.monotonic()
    result, rows = repack(source,a.expected_output_sha,min(4,os.cpu_count() or 1))
    a.output.write_bytes(result)
    print(f'Parallel compression {time.monotonic()-started:.3f}s, {len(rows)} encodings; SHA-256 {digest(result)}',flush=True)


if __name__=='__main__':
    main()
