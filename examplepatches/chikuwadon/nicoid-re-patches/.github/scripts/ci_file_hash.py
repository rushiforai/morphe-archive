"""Bounded memory SHA-256 for local CI inputs and candidate outputs."""
import hashlib


def sha256_path(path):
    # Work with supported Python 3.9+ as well as JDK runner host defaults. Keep
    # one bounded buffer per worker; memoryview slices don't copy the final tail.
    with path.open("rb") as stream:
        digest = hashlib.sha256()
        buf = bytearray(256 * 1024)
        view = memoryview(buf)
        while (count := stream.readinto(buf)) != 0:
            digest.update(view[:count])
        return digest.hexdigest()
