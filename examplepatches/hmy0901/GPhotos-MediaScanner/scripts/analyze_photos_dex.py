import os
import sys
import zipfile
import struct
import re
import json

def parse_dex_strings_and_classes(dex_bytes):
    (
        magic, checksum, sig, file_size, header_size, endian, link_size, link_off, map_off,
        str_size, str_off, type_size, type_off, proto_size, proto_off, field_size, field_off,
        method_size, method_off, class_size, class_off, data_size, data_off
    ) = struct.unpack('<8sI20sIIIIIIIIIIIIIIIIIIII', dex_bytes[:112])

    strings = []
    for i in range(str_size):
        off = struct.unpack_from('<I', dex_bytes, str_off + i * 4)[0]
        p = off
        while dex_bytes[p] & 0x80:
            p += 1
        p += 1
        end = dex_bytes.index(0, p)
        strings.append(dex_bytes[p:end].decode('utf-8', 'replace'))

    def get_type(t_idx):
        if t_idx < 0 or t_idx >= type_size:
            return "?"
        s_idx = struct.unpack_from('<I', dex_bytes, type_off + t_idx * 4)[0]
        return strings[s_idx]

    classes = []
    for i in range(class_size):
        c_idx, access, super_idx, interfaces_off, src_idx, annot_off, data_off_c, static_off = struct.unpack_from(
            '<IIIIIIII', dex_bytes, class_off + i * 32
        )
        c_type = get_type(c_idx)
        src_file = strings[src_idx] if src_idx != 0xFFFFFFFF and src_idx < len(strings) else None
        classes.append((c_type, src_file, data_off_c))

    return strings, classes

def main():
    apk_path = sys.argv[1] if len(sys.argv) > 1 else os.environ.get('GPHOTOS_APK', '')
    if not apk_path or not os.path.isfile(apk_path):
        raise SystemExit('Usage: python analyze_photos_dex.py <path-to-google-photos.apk> (or set GPHOTOS_APK)')
    keywords = [
        'inCameraFolder',
        '/mars_files/',
        'bucket_id',
        'bucket_display_name',
        'generation_modified',
        'media_store_id',
        'dedup_key',
        'local_media',
        'content://media/',
        'MediaStore',
        'scanFile',
        'LocalMedia',
        'backup_queue',
    ]
    with zipfile.ZipFile(apk_path) as z:
        for i in range(1, 11):
            dex_name = 'classes.dex' if i == 1 else f'classes{i}.dex'
            if dex_name not in z.namelist():
                continue
            data = z.read(dex_name)
            strings, classes = parse_dex_strings_and_classes(data)
            hits = {}
            for kw in keywords:
                matched = [s for s in strings if kw in s and len(s) < 200]
                if matched:
                    hits[kw] = matched[:15]
            photo_classes = [c for c, src, _ in classes if 'photos' in c and ('local' in c.lower() or 'media' in c.lower() or 'backup' in c.lower() or 'scanner' in c.lower() or 'folder' in c.lower() or 'mars' in c.lower())]
            print(f'=== {dex_name} (classes={len(classes)}, strings={len(strings)}) ===')
            for kw, m in hits.items():
                print(f'  [{kw}] ({len(m)} sample): {m[:5]}')
            if photo_classes:
                print(f'  Named photo classes ({len(photo_classes)}): {photo_classes[:20]}')

if __name__ == '__main__':
    main()
