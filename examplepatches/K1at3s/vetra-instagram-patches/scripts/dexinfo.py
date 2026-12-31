"""Reads just enough of an APK's dex files to compare classes between versions and to find references to nothing."""
import io
import os
import re
import struct
import zipfile
from concurrent.futures import ProcessPoolExecutor

OBFUSCATED = re.compile(r'LX/[^;]+;')
SHORT_NAME = re.compile(r'[A-Za-z]?[0-9A-Za-z]{1,3}$')


def open_base(path):
    """The APK itself, or the base.apk inside an .apkm/.apks bundle."""
    bundle = zipfile.ZipFile(path)
    if 'base.apk' in bundle.namelist():
        return zipfile.ZipFile(io.BytesIO(bundle.read('base.apk')))
    return bundle


def _read_dex(job):
    path, name = job
    data = open_base(path).read(name)
    u4 = lambda at: struct.unpack_from('<I', data, at)[0]

    def leb(at):
        result = shift = 0
        while True:
            byte = data[at]
            at += 1
            result |= (byte & 0x7f) << shift
            if byte < 0x80:
                return result, at
            shift += 7

    string_offsets = struct.unpack_from(f'<{u4(0x38)}I', data, u4(0x3c))
    strings = {}

    def string(index):
        if index not in strings:
            _, start = leb(string_offsets[index])
            strings[index] = data[start:data.index(0, start)].decode('utf8', 'replace')
        return strings[index]

    types = [string(i) for i in struct.unpack_from(f'<{u4(0x40)}I', data, u4(0x44))]

    def type_list(at):
        return [types[i] for i in struct.unpack_from(f'<{u4(at)}H', data, at + 4)] if at else []

    protos = []
    for i in range(u4(0x48)):
        _, returned, parameters = struct.unpack_from('<III', data, u4(0x4c) + 12 * i)
        protos.append('(' + ''.join(type_list(parameters)) + ')' + types[returned])
    fields = [(types[c], string(n) + ':' + types[t]) for c, t, n in
              struct.iter_unpack('<HHI', data[u4(0x54):u4(0x54) + 8 * u4(0x50)])]
    methods = [(types[c], string(n) + protos[p]) for c, p, n in
               struct.iter_unpack('<HHI', data[u4(0x5c):u4(0x5c) + 8 * u4(0x58)])]

    classes = {}
    for i in range(u4(0x60)):
        kind, access, parent, interfaces, _, _, members, _ = struct.unpack_from('<8I', data, u4(0x64) + 32 * i)
        own_fields, own_methods = [], []
        if members:
            sizes = []
            for _ in range(4):
                size, members = leb(members)
                sizes.append(size)
            for group, size in enumerate(sizes):
                index = 0
                for _ in range(size):
                    step, members = leb(members)
                    index += step
                    flags, members = leb(members)
                    if group < 2:
                        own_fields.append((flags, fields[index][1]))
                    else:
                        _, members = leb(members)
                        own_methods.append((flags, methods[index][1]))
        classes[types[kind]] = (access, types[parent] if parent != 0xffffffff else None,
                                tuple(type_list(interfaces)), own_fields, own_methods)

    # What this dex already settles by itself isn't worth sending back.
    refs = []
    for owner, member in fields + methods:
        if not owner.startswith('LX/'):
            continue
        known = classes.get(owner)
        if known is None or all(member != m for _, m in known[3] + known[4]):
            refs.append((owner, member))
    return classes, refs


class Apk:
    def __init__(self, path):
        self.path = path
        base = open_base(path)
        self.flags = base.read('assets/params_map.txt').decode('utf8') if 'assets/params_map.txt' in base.namelist() else ''
        dexes = [n for n in base.namelist() if re.fullmatch(r'classes\d*\.dex', n)]
        self.classes, self.refs = {}, set()
        with ProcessPoolExecutor(max(2, min(6, (os.cpu_count() or 4) - 2))) as pool:
            for classes, refs in pool.map(_read_dex, [(path, n) for n in dexes]):
                for kind, info in classes.items():
                    self.classes.setdefault(kind, info)
                self.refs.update(refs)

    def shape(self, kind):
        """What a class looks like once the names that change with every build are masked."""
        access, parent, interfaces, fields, methods = self.classes[kind]
        mask = lambda t: OBFUSCATED.sub('X', t or '')

        def member(flags, text):
            cut = min(i for i in (text.find('('), text.find(':')) if i >= 0)
            name = text[:cut]
            return f"{flags} {'' if SHORT_NAME.match(name) else name}{mask(text[cut:])}"

        return [f'{access} {mask(parent)} {sorted(map(mask, interfaces))}',
                *sorted(member(*f) for f in fields), *sorted(member(*m) for m in methods)]

    def dangling(self):
        """References to members of obfuscated classes that no class in the APK declares."""
        members = {}

        def declares(kind, member):
            info = self.classes.get(kind)
            if info is None:
                # A framework or library parent: can't be told from here.
                return not kind.startswith('LX/')
            if kind not in members:
                members[kind] = {m for _, m in info[3] + info[4]}
            if member in members[kind]:
                return True
            return any(p and p != 'Ljava/lang/Object;' and declares(p, member) for p in (info[1], *info[2])) \
                or member in OBJECT_METHODS

        return sorted(f'{owner}->{member}' for owner, member in self.refs
                      if not declares(owner, member))


OBJECT_METHODS = {'hashCode()I', 'equals(Ljava/lang/Object;)Z', 'toString()Ljava/lang/String;', 'notify()V',
                  'getClass()Ljava/lang/Class;', 'notifyAll()V', 'wait()V', 'wait(J)V', 'clone()Ljava/lang/Object;'}
