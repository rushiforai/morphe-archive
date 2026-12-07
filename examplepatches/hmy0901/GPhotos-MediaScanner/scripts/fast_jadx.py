import struct
import subprocess
import os
import sys
import zlib

def filter_dex(src_dex_path, dst_dex_path, keep_descriptors):
    with open(src_dex_path, 'rb') as f:
        data = bytearray(f.read())
    str_size, str_off, type_size, type_off, _, _, _, _, _, _, class_size, class_off = struct.unpack_from('<IIIIIIIIIIII', data, 56)
    def read_str(idx):
        off = struct.unpack_from('<I', data, str_off + idx * 4)[0]
        p = off
        while data[p] & 0x80:
            p += 1
        p += 1
        return data[p:data.index(0, p)].decode('utf-8', 'replace')
    def read_type(idx):
        return read_str(struct.unpack_from('<I', data, type_off + idx * 4)[0])

    kept = []
    for i in range(class_size):
        entry_off = class_off + i * 32
        c_idx = struct.unpack_from('<I', data, entry_off)[0]
        desc = read_type(c_idx)
        base_desc = desc.split('$')[0] + ';' if '$' in desc else desc
        if desc in keep_descriptors or base_desc in keep_descriptors:
            kept.append(bytes(data[entry_off:entry_off + 32]))

    for idx, entry in enumerate(kept):
        dst_off = class_off + idx * 32
        data[dst_off:dst_off + 32] = entry
    struct.pack_into('<I', data, 96, len(kept))
    # Also update map_list TYPE_CLASS_DEF_ITEM (0x0006) count and Adler32 checksum
    map_off = struct.unpack_from('<I', data, 52)[0]
    map_size = struct.unpack_from('<I', data, map_off)[0]
    for i in range(map_size):
        entry_off = map_off + 4 + i * 12
        t = struct.unpack_from('<H', data, entry_off)[0]
        if t == 0x0006:
            struct.pack_into('<I', data, entry_off + 4, len(kept))
    struct.pack_into('<I', data, 8, zlib.adler32(data[12:]) & 0xFFFFFFFF)
    with open(dst_dex_path, 'wb') as f:
        f.write(data)
    return len(kept)

if __name__ == '__main__':
    dex_path = sys.argv[1]
    out_dir = sys.argv[2]
    classes = set(f"L{c.strip('L;')};" for c in sys.argv[3:])
    tmp_dex = dex_path + '.filtered.dex'
    count = filter_dex(dex_path, tmp_dex, classes)
    print(f"Filtered {dex_path} -> {count} classes")
    if count > 0:
        repo_root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
        jadx = os.environ.get('JADX_BIN') or os.path.join(repo_root, 'tools', 'jadx', 'bin', 'jadx.bat' if os.name == 'nt' else 'jadx')
        subprocess.run([jadx, '--show-bad-code', '-d', out_dir, tmp_dex], check=False)
    if os.path.exists(tmp_dex):
        os.remove(tmp_dex)
