"""Compact dev.6 compiled resources for a doubly DEFLATE-packaged MPP.

Both the source and destination are pinned. Only the inner ZIP encoding changes;
Morphe's streaming loader receives the same inputs in the same order.
"""
from __future__ import annotations

from copy import copy
from hashlib import sha256
from io import BytesIO
from zipfile import ZIP_DEFLATED, ZIP_STORED, ZipFile


SOURCE_SHA256 = "71f57a3a77d5c8f449931f9109c79e0dbf37e59952654b49781b22712f5b0c83"
RESULT_SHA256 = "b48925994f2f622107606ccd39b85693fe51b2a779794bf93545e14eb5e3918a"
ROOT_DEFLATED = frozenset(("AndroidManifest.xml", "resources.arsc"))


def repack(source: bytes) -> bytes:
    if sha256(source).hexdigest() != SOURCE_SHA256:
        raise ValueError("unexpected source compiled-resource ZIP")
    out = BytesIO()
    with ZipFile(BytesIO(source)) as original, ZipFile(out, "w") as result:
        result.comment = original.comment
        for entry in original.infolist():
            dest = copy(entry)
            dest.compress_type = ZIP_DEFLATED if entry.filename in ROOT_DEFLATED else ZIP_STORED
            result.writestr(dest, original.read(entry), compresslevel=9)
    data = out.getvalue()
    if sha256(data).hexdigest() != RESULT_SHA256:
        raise ValueError("non-reproducible compact compiled-resource ZIP")
    return data
