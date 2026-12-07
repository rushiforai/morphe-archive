import os
import sys
import zipfile
import struct

def read_uleb128(data, pos):
    result = 0
    shift = 0
    while True:
        b = data[pos]
        pos += 1
        result |= (b & 0x7f) << shift
        if (b & 0x80) == 0:
            break
        shift += 7
    return result, pos

def scan_method_calls(dex_bytes, target_class, target_methods):
    (
        magic, checksum, sig, file_size, header_size, endian, link_size, link_off, map_off,
        str_size, str_off, type_size, type_off, proto_size, proto_off, field_size, field_off,
        method_size, method_off, class_size, class_off, data_size, data_off
    ) = struct.unpack('<8sI20sIIIIIIIIIIIIIIIIIIII', dex_bytes[:112])

    strings = []
    for i in range(str_size):
        off = struct.unpack_from('<I', dex_bytes, str_off + i * 4)[0]
        _, p = read_uleb128(dex_bytes, off)
        end = dex_bytes.index(0, p)
        strings.append(dex_bytes[p:end].decode('utf-8', 'replace'))

    def get_type(t_idx):
        return strings[struct.unpack_from('<I', dex_bytes, type_off + t_idx * 4)[0]]

    def get_proto(p_idx):
        shorty_idx, return_type_idx, params_off = struct.unpack_from('<III', dex_bytes, proto_off + p_idx * 12)
        ret = get_type(return_type_idx)
        params = []
        if params_off != 0:
            sz = struct.unpack_from('<I', dex_bytes, params_off)[0]
            for j in range(sz):
                t = struct.unpack_from('<H', dex_bytes, params_off + 4 + j * 2)[0]
                params.append(get_type(t))
        return f"({''.join(params)}){ret}"

    target_m_indices = {}
    for m_idx in range(method_size):
        c_idx, p_idx, n_idx = struct.unpack_from('<HHI', dex_bytes, method_off + m_idx * 8)
        c_name = get_type(c_idx)
        m_name = strings[n_idx]
        if c_name == target_class and m_name in target_methods:
            target_m_indices[m_idx] = f"{m_name}{get_proto(p_idx)}"

    if not target_m_indices:
        return []

    callers = []
    for i in range(class_size):
        c_idx, access, super_idx, interfaces_off, src_idx, annot_off, class_data_off, static_off = struct.unpack_from(
            '<IIIIIIII', dex_bytes, class_off + i * 32
        )
        if class_data_off == 0:
            continue
        c_type = get_type(c_idx)
        pos = class_data_off
        sf_size, pos = read_uleb128(dex_bytes, pos)
        if_size, pos = read_uleb128(dex_bytes, pos)
        dm_size, pos = read_uleb128(dex_bytes, pos)
        vm_size, pos = read_uleb128(dex_bytes, pos)
        for _ in range(sf_size + if_size):
            _, pos = read_uleb128(dex_bytes, pos)
            _, pos = read_uleb128(dex_bytes, pos)
        for m_count in (dm_size, vm_size):
            m_idx = 0
            for _ in range(m_count):
                diff, pos = read_uleb128(dex_bytes, pos)
                m_idx += diff
                m_access, pos = read_uleb128(dex_bytes, pos)
                code_off, pos = read_uleb128(dex_bytes, pos)
                if code_off == 0:
                    continue
                insns_size = struct.unpack_from('<I', dex_bytes, code_off + 12)[0]
                insns_start = code_off + 16
                j = 0
                hits = []
                while j < insns_size:
                    word = struct.unpack_from('<H', dex_bytes, insns_start + j * 2)[0]
                    opcode = word & 0xFF
                    # invoke-virtual (0x6e), invoke-super (0x6f), invoke-direct (0x70), invoke-static (0x71), invoke-interface (0x72)
                    # and /range variants (0x74..0x78)
                    if opcode in (0x6e, 0x6f, 0x70, 0x71, 0x72, 0x74, 0x75, 0x76, 0x77, 0x78):
                        if j + 2 < insns_size:
                            called_m = struct.unpack_from('<H', dex_bytes, insns_start + (j + 1) * 2)[0]
                            if called_m in target_m_indices:
                                hits.append(target_m_indices[called_m])
                        j += 3
                    else:
                        j += 1
                if hits:
                    _, p_idx, n_idx = struct.unpack_from('<HHI', dex_bytes, method_off + m_idx * 8)
                    callers.append((c_type, strings[n_idx], get_proto(p_idx), hits))
    return callers

def main():
    target_methods = {
        'query', 'openInputStream', 'openFileDescriptor',
        'openAssetFileDescriptor', 'openTypedAssetFileDescriptor',
        'getType', 'registerContentObserver', 'notifyChange'
    }
    apk_path = sys.argv[1] if len(sys.argv) > 1 else os.environ.get('GPHOTOS_APK', '')
    if not apk_path or not os.path.isfile(apk_path):
        raise SystemExit('Usage: python find_resolver_calls.py <path-to-google-photos.apk> (or set GPHOTOS_APK)')
    with zipfile.ZipFile(apk_path) as z:
        for i in range(1, 11):
            name = 'classes.dex' if i == 1 else f'classes{i}.dex'
            res = scan_method_calls(z.read(name), 'Landroid/content/ContentResolver;', target_methods)
            print(f'=== {name} ({len(res)} callers) ===')
            for c_type, m_name, m_proto, hits in res:
                print(f'  {c_type}->{m_name}{m_proto}: {hits}')

if __name__ == '__main__':
    main()
