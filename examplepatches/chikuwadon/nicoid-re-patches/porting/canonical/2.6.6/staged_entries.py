"""Private, one-pass archive entry staging between the two immutable recipes.

Only the designated intermediate path is virtual. A real ZipFile still
serializes the complete raw MPP, which must match its historical SHA-256.
"""

from copy import copy
from zipfile import ZipFile, ZipInfo


class EntryStage:
    def __init__(self, path):
        self.path = path
        self.entries = {}
        self.infos = []
        self.comment = b''
        self.mode = None
        self.written = self.consumed = False

    def open(self, file, mode='r', *args, **kwargs):
        if file != self.path:
            return ZipFile(file, mode, *args, **kwargs)
        if (args or kwargs or self.mode is not None or self.consumed
                or not ((mode == 'x' and not self.written) or
                        (mode == 'r' and self.written))):
            raise ValueError('unexpected intermediate archive operation')
        self.mode = mode
        return self

    def __enter__(self):
        return self

    def __exit__(self, exc_type, *_):
        if exc_type is None:
            if self.mode == 'x':
                self.written = True
            elif self.mode == 'r':
                self.consumed = True
        self.mode = None

    def writestr(self, info, data, *, compresslevel):
        if (self.mode != 'x' or not isinstance(info, ZipInfo)
                or not isinstance(data, bytes) or info.filename in self.entries):
            raise ValueError('invalid staged archive entry')
        self.infos.append(copy(info))
        self.entries[info.filename] = data

    def infolist(self):
        if self.mode != 'r':
            raise ValueError('unexpected intermediate archive read')
        return self.infos

    def read(self, info):
        if self.mode != 'r':
            raise ValueError('unexpected intermediate archive read')
        return self.entries[info if isinstance(info, str) else info.filename]


def compose_raw(delta, cache, base, work, out):
    stage = EntryStage(work/'cache.mpp')
    old = delta.ZipFile, delta.prior.ZipFile
    if old != (ZipFile, ZipFile):
        raise ValueError('unexpected source recipe archive interface')
    # Use the immutable mutation/check code unchanged. Its first archive
    # loop stores entries, and its second loop writes the real raw MPP.
    delta.ZipFile = delta.prior.ZipFile = stage.open
    try:
        delta.raw(cache, base, work, out)
    finally:
        delta.ZipFile, delta.prior.ZipFile = old
    if not stage.consumed or stage.path.exists():
        raise ValueError('source recipe did not compose the expected intermediate')
