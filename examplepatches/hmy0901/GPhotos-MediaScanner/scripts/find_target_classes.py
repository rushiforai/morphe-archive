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

def analyze_dex(dex_bytes, target_substrings):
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
        s_idx = struct.unpack_from('<I', dex_bytes, type_off + t_idx * 4)[0]
        return strings[s_idx]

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

    def get_method(m_idx):
        c_idx, p_idx, n_idx = struct.unpack_from('<HHI', dex_bytes, method_off + m_idx * 8)
        return get_type(c_idx), strings[n_idx], get_proto(p_idx)

    # Pre-filter matching string indices
    matching_str_indices = {}
    for idx, s in enumerate(strings):
        for sub in target_substrings:
            if sub in s:
                matching_str_indices.setdefault(idx, []).append((sub, s))

    results = []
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
                matched_in_method = []
                while j < insns_size:
                    word = struct.unpack_from('<H', dex_bytes, insns_start + j * 2)[0]
                    opcode = word & 0xFF
                    if opcode == 0x1a: # const-string vAA, string@BBBB
                        if j + 1 < insns_size:
                            s_idx = struct.unpack_from('<H', dex_bytes, insns_start + (j + 1) * 2)[0]
                            if s_idx in matching_str_indices:
                                matched_in_method.extend(matching_str_indices[s_idx])
                        j += 2
                    elif opcode == 0x1b: # const-string/jumbo vAA, string@BBBBBBBB
                        if j + 2 < insns_size:
                            s_idx = struct.unpack_from('<I', dex_bytes, insns_start + (j + 1) * 2)[0]
                            if s_idx in matching_str_indices:
                                matched_in_method.extend(matching_str_indices[s_idx])
                        j += 3
                    else:
                        j += 1
                if matched_in_method:
                    _, m_name, m_proto = get_method(m_idx)
                    results.append((c_type, m_name, m_proto, matched_in_method))
    return results

def main():
    targets = [
        ' inCameraFolder',
        'Missing required properties:',
        '/mars_files/',
        '/dcim',
        'com.google.android.apps.photos.NEXUS_PRELOAD',
        'AccountValidityMonitor',
        'ProvideFrctAccountTask',
        'Google Play Services not available',
        '((media_type = 1 OR media_type = 3) AND (bucket_id IS NOT NULL OR _data IS NOT NULL))',
        "bucket_display_name = 'Camera'",
        'mediastore_sync',
        'LocalMediaInsert',
        'LocalMediaFingerprintOnlyInsert',
        'Failed to add file to MediaStore',
        'MediaStoreClearedRcv',
        'Dedup key not found for MediaStore URI',
    ]
    apk_path = sys.argv[1] if len(sys.argv) > 1 else os.environ.get('GPHOTOS_APK', '')
    if not apk_path or not os.path.isfile(apk_path):
        raise SystemExit('Usage: python find_target_classes.py <path-to-google-photos.apk> (or set GPHOTOS_APK)')
    with zipfile.ZipFile(apk_path) as z:
        for i in range(1, 11):
            dex_name = 'classes.dex' if i == 1 else f'classes{i}.dex'
            if dex_name not in z.namelist():
                continue
            res = analyze_dex(z.read(dex_name), targets)
            if res:
                print(f'=== {dex_name} ===')
                for c_type, m_name, m_proto, hits in res:
                    uniq = sorted(set((k, v[:80]) for k, v in hits))
                    print(f'  {c_type}->{m_name}{m_proto}: {uniq}')

if __name__ == '__main__':
    main()
