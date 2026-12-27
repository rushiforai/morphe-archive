"""Reversible ordering for the reviewed compiled resource ZIP; no member is deleted."""
import hashlib
import io
import struct
import zipfile

SOURCE = 'b48925994f2f622107606ccd39b85693fe51b2a779794bf93545e14eb5e3918a'
ORDERED = '3b4d0b821f8a92e11cc6fefbc70d74e73006e351f8a1e7b850ceab6d7beac14d'


def sha(data):
    return hashlib.sha256(data).hexdigest()


def require(ok, message):
    if not ok:
        raise ValueError(message)


def records(data):
    """Read ordinary, unsplit, descriptor-free ZIPs; retain complete record bytes."""
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        items = archive.infolist()
        require(items and items[0].header_offset == 0, 'unsupported prefix or empty archive')
        offsets = [i.header_offset for i in items] + [archive.start_dir]
        require(offsets == sorted(offsets), 'central and local ordering differ')
        central_pos = archive.start_dir
        rows = {}
        for item, end in zip(items, offsets[1:]):
            name = item.filename
            require(not item.is_dir() and name not in rows and '\\' not in name
                    and all(v not in ('', '.', '..') for v in name.split('/')), 'duplicate or noncanonical path')
            require(not item.flag_bits and item.compress_type in (0, 8), 'unsupported encoding')
            local = data[item.header_offset:end]
            central = data[central_pos:central_pos+46]
            require(local[:4] == b'PK\x03\x04' and central[:4] == b'PK\x01\x02', 'unexpected ZIP records')
            nlen, extra = struct.unpack_from('<HH', local, 26)
            lengths = struct.unpack_from('<HHH', central, 28)
            require(30 + nlen + extra + item.compress_size == len(local), 'hidden data or data descriptor')
            central = data[central_pos:central_pos + 46 + sum(lengths)]
            central_pos += len(central)
            require(local[30:30+nlen] == central[46:46+lengths[0]] == name.encode('ascii'), 'member name mismatch')
            require(struct.unpack_from('<I', central, 42)[0] == item.header_offset, 'member offset mismatch')
            rows[name] = (local, central, sha(archive.read(item)), item)
        trailer = data[central_pos:]
        require(trailer[:4] == b'PK\x05\x06' and len(trailer) == 22 + len(archive.comment), 'unsupported ZIP trailer')
        return rows, trailer


def serialize(rows, trailer, order):
    local = bytearray()
    central = bytearray()
    for name in order:
        member, entry, _, _ = rows[name]
        entry = bytearray(entry)
        struct.pack_into('<I', entry, 42, len(local))
        local += member
        central += entry
    trailer = bytearray(trailer)
    struct.pack_into('<I', trailer, 16, len(local))
    return bytes(local + central + trailer)


def _key(name):
    path = name.split('/')
    directory = path[-2] if len(path) > 1 else ''
    return directory.partition('-')[0], path[-1], directory


def reorder(data):
    """Retain every local record. Fail closed on any new resource contents/layout."""
    require(sha(data) == SOURCE, 'resource archive is not the reviewed input')
    rows, trailer = records(data)
    names = set(rows)
    require(len(names) == 1773 and len({n.casefold() for n in names}) == len(names), 'name collision')
    require(not any('/'.join(parts[:i]) in names for n in names for parts in [n.split('/')]
                    for i in range(1, len(parts))), 'file/directory conflict')
    groups = {}
    for name, (_, _, digest, _) in rows.items():
        groups.setdefault(digest, []).append(name)
    keys = {digest:min(map(_key, members)) for digest, members in groups.items()}
    order = sorted(rows, key=lambda name: (keys[rows[name][2]], _key(name)))
    result = serialize(rows, trailer, order)
    require(sha(result) == ORDERED, 'unreviewed ordering')
    restored, tail = records(result)
    require(serialize(restored, tail, list(rows)) == data, 'not exactly reversible')
    return result
