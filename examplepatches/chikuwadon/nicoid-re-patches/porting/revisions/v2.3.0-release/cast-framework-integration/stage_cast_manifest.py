"""Append only the required Cast declarations to the binary app manifest."""
from pathlib import Path
from struct import pack, pack_into, unpack_from
import sys

POOL = 0x0001
XML = 0x0003
IDS = 0x0180
START = 0x0102
END = 0x0103
NO_INDEX = 0xffffffff
STRING = 3
ANDROID_NAME = 0x01010003
ANDROID_EXPORTED = 0x01010010


def chunks(data):
    tag, start, size = unpack_from("<HHI", data)
    assert tag == XML and start == 8 and size == len(data)
    while start < size:
        kind, _, length = unpack_from("<HHI", data, start)
        assert length >= 8 and start + length <= size
        yield kind, bytearray(data[start:start + length])
        start += length


def read_pool(data):
    tag, header, _ = unpack_from("<HHI", data)
    count, styles, flags, start, style_start = unpack_from("<IIIII", data, 8)
    assert tag == POOL and header == 28 and styles == style_start == flags == 0
    strings = []
    for index in range(count):
        offset = start + unpack_from("<I", data, header + 4 * index)[0]
        units = unpack_from("<H", data, offset)[0]
        assert units < 0x8000
        end = offset + 2 + 2 * units
        assert data[end:end + 2] == b"\x00\x00"
        strings.append(data[offset + 2:end].decode("utf-16le"))
    return strings


def pack_pool(strings):
    offsets, data = [], bytearray()
    for text in strings:
        offsets.append(len(data))
        encoded = text.encode("utf-16le")
        count = len(encoded) // 2
        assert count < 0x8000
        data.extend(pack("<H", count) + encoded + b"\x00\x00")
    data.extend(bytes(-len(data) % 4))
    start = 28 + len(offsets) * 4
    return pack("<HHIIIIII", POOL, 28, start + len(data), len(offsets), 0, 0, start, 0) + pack(
        f"<{len(offsets)}I", *offsets
    ) + data


def parse(path):
    (pool, strings), (index, ids), *nodes = list(chunks(path.read_bytes()))
    assert pool == POOL and index == IDS
    entries = list(unpack_from(f"<{(len(ids) - 8) // 4}I", ids, 8))
    return read_pool(strings), entries, nodes


def attributes(node, ids):
    header = unpack_from("<H", node, 2)[0]
    offset, size, count = unpack_from("<HHH", node, header + 8)
    assert header == 16 and size == 20 and offset == 20
    for position in range(header + offset, header + offset + count * size, size):
        name = unpack_from("<I", node, position + 4)[0]
        yield position, ids[name] if name < len(ids) else 0


def elements(nodes, strings, ids):
    stack, result = [], {}
    for index, (kind, data) in enumerate(nodes):
        if kind == START:
            label = strings[unpack_from("<I", data, 20)[0]]
            name = next((strings[unpack_from("<I", data, offset + 16)[0]]
                         for offset, rid in attributes(data, ids)
                         if rid == ANDROID_NAME and data[offset + 15] == STRING), None)
            stack.append((label, name, index))
        elif kind == END:
            label, name, start = stack.pop()
            assert strings[unpack_from("<I", data, 20)[0]] == label
            key = (stack[-1][0] if stack else None, label, name)
            if key in result:
                # Repeated actions and filters are never copied by this tool.
                assert label in {"meta-data", "action", "category", "data", "intent-filter"}
            result[key] = (start, index)
    assert not stack
    return result


base, donor, output = map(Path, sys.argv[1:])
base_names, base_ids, base_nodes = parse(base)
donor_names, donor_ids, donor_nodes = parse(donor)
base_elements = elements(base_nodes, base_names, base_ids)
donor_elements = elements(donor_nodes, donor_names, donor_ids)
common = {(name, base_ids[index] if index < len(base_ids) else 0): index
          for index, name in enumerate(base_names)}


def map_index(value, resource=False):
    if value == NO_INDEX:
        return NO_INDEX
    rid = donor_ids[value] if resource and value < len(donor_ids) else 0
    key = (donor_names[value], rid)
    if key not in common:
        index = len(base_names)
        common[key] = index
        base_names.append(key[0])
        if rid:
            base_ids.extend([0] * (index + 1 - len(base_ids)))
            base_ids[index] = rid
    return common[key]


def copy_element(parent, tag, name):
    key = parent, tag, name
    assert key not in base_elements, key
    first, last = donor_elements[key]
    result = []
    for kind, raw in donor_nodes[first:last + 1]:
        assert kind in (START, END)
        node = raw.copy()
        for field in (12, 16, 20):
            value = unpack_from("<I", raw, field)[0]
            pack_into("<I", node, field, map_index(value))
        if kind == START:
            for offset, rid in attributes(raw, donor_ids):
                value_type = raw[offset + 15]
                if rid == ANDROID_EXPORTED:
                    assert unpack_from("<I", raw, offset + 16)[0] == 0
                for field in (offset, offset + 4, offset + 8):
                    value = unpack_from("<I", raw, field)[0]
                    pack_into("<I", node, field, map_index(value, resource=field == offset + 4))
                if value_type == STRING:
                    value = unpack_from("<I", raw, offset + 16)[0]
                    pack_into("<I", node, offset + 16, map_index(value))
        result.append(node)
    return result


components = {
    "com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME": "meta-data",
    "com.google.android.gms.cast.framework.media.MediaIntentReceiver": "receiver",
    "com.google.android.gms.cast.framework.ReconnectionService": "service",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery": "service",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService": "service",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver": "receiver",
}
app_additions = [node for name, tag in components.items() for node in copy_element("application", tag, name)]
permission = "com.sauzask.nicoid.hls.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
root_additions = [node for tag, name in (("queries", None), ("permission", permission), ("uses-permission", permission))
                  for node in copy_element("manifest", tag, name)]
root_start = base_elements[None, "manifest", None][0]
app_end, = (end for (parent, tag, _), (_, end) in base_elements.items()
            if (parent, tag) == ("manifest", "application"))
nodes = [raw for _, raw in base_nodes]
assert root_start < app_end
nodes[app_end:app_end] = app_additions
nodes[root_start + 1:root_start + 1] = root_additions
encoded_ids = pack("<HHI", IDS, 8, 8 + 4 * len(base_ids)) + pack(f"<{len(base_ids)}I", *base_ids)
body = pack_pool(base_names) + encoded_ids + b"".join(nodes)
output.write_bytes(pack("<HHI", XML, 8, 8 + len(body)) + body)
print("Staged required Cast manifest nodes and exact donor-supplied attributes")
