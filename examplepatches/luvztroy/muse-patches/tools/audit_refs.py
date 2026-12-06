#!/usr/bin/env python3
"""Audit smali replacement references against an APK.

Every method/field reference in the given smali files must resolve to a
member defined in the APK (walking superclasses/interfaces), in the
replacement set itself, or in a framework class outside the APK.
References into app classes (LX/, Lcom/facebook/, ...) that do not
resolve are reported and the exit code is nonzero.

Usage: audit_refs.py <apk> <smali-file-or-dir> [...]
"""
import re
import struct
import sys
import zipfile
from pathlib import Path

OBJECT_METHODS = {
    ("<init>", "()V"), ("clone", "()Ljava/lang/Object;"),
    ("equals", "(Ljava/lang/Object;)Z"), ("finalize", "()V"),
    ("getClass", "()Ljava/lang/Class;"), ("hashCode", "()I"),
    ("notify", "()V"), ("notifyAll", "()V"),
    ("toString", "()Ljava/lang/String;"), ("wait", "()V"),
    ("wait", "(J)V"), ("wait", "(JI)V"),
}
EXTERNAL_PREFIXES = (
    "Ljava/", "Ljavax/", "Landroid/", "Ldalvik/", "Lsun/", "Ljdk/",
    "Lorg/apache/", "Lorg/json/", "Lorg/w3c/", "Lorg/xml/", "Lorg/intellij/",
)


def uleb128(data, off):
    result = shift = 0
    while True:
        byte = data[off]
        off += 1
        result |= (byte & 0x7F) << shift
        if not byte & 0x80:
            return result, off
        shift += 7


class Dex:
    def __init__(self, data):
        self.data = data
        u32 = lambda off: struct.unpack_from("<I", data, off)[0]
        self.string_ids = self._table(u32(56), u32(60), 4)
        self.type_ids = self._table(u32(64), u32(68), 4)
        self.proto_ids = self._table(u32(72), u32(76), 12)
        self.field_ids = self._table(u32(80), u32(84), 8)
        self.method_ids = self._table(u32(88), u32(92), 8)
        self.class_defs = self._table(u32(96), u32(100), 32)
        self._strings = [None] * len(self.string_ids)

    def _table(self, size, off, item):
        return [off + i * item for i in range(size)]

    def string(self, idx):
        if self._strings[idx] is None:
            off = struct.unpack_from("<I", self.data, self.string_ids[idx])[0]
            _, off = uleb128(self.data, off)
            end = self.data.index(b"\x00", off)
            self._strings[idx] = self.data[off:end].decode("utf-8", "replace")
        return self._strings[idx]

    def type_name(self, idx):
        return self.string(struct.unpack_from("<I", self.data, self.type_ids[idx])[0])

    def proto(self, idx):
        off = self.proto_ids[idx]
        return_idx, params_off = struct.unpack_from("<II", self.data, off + 4)
        params = ""
        if params_off:
            size = struct.unpack_from("<I", self.data, params_off)[0]
            params = "".join(
                self.type_name(struct.unpack_from("<H", self.data, params_off + 4 + 2 * i)[0])
                for i in range(size)
            )
        return f"({params}){self.type_name(return_idx)}"

    def field_ref(self, idx):
        class_idx, type_idx, name_idx = struct.unpack_from("<HHI", self.data, self.field_ids[idx])
        return self.type_name(class_idx), self.string(name_idx), self.type_name(type_idx)

    def method_ref(self, idx):
        class_idx, proto_idx, name_idx = struct.unpack_from("<HHI", self.data, self.method_ids[idx])
        return self.type_name(class_idx), self.string(name_idx), self.proto(proto_idx)

    def classes(self):
        """Yield (name, superclass, interfaces, methods, fields)."""
        for off in self.class_defs:
            class_idx, _, super_idx, interfaces_off, _, _, class_data_off, _ = \
                struct.unpack_from("<8I", self.data, off)
            name = self.type_name(class_idx)
            superclass = None if super_idx == 0xFFFFFFFF else self.type_name(super_idx)
            interfaces = []
            if interfaces_off:
                size = struct.unpack_from("<I", self.data, interfaces_off)[0]
                interfaces = [
                    self.type_name(struct.unpack_from("<H", self.data, interfaces_off + 4 + 2 * i)[0])
                    for i in range(size)
                ]
            methods, fields = set(), set()
            if class_data_off:
                pos = class_data_off
                counts = []
                for _ in range(4):
                    value, pos = uleb128(self.data, pos)
                    counts.append(value)
                for count in counts[:2]:
                    idx = 0
                    for _ in range(count):
                        diff, pos = uleb128(self.data, pos)
                        _, pos = uleb128(self.data, pos)
                        idx += diff
                        _, fname, ftype = self.field_ref(idx)
                        fields.add((fname, ftype))
                for count in counts[2:]:
                    idx = 0
                    for _ in range(count):
                        diff, pos = uleb128(self.data, pos)
                        _, pos = uleb128(self.data, pos)
                        _, pos = uleb128(self.data, pos)
                        idx += diff
                        _, mname, proto = self.method_ref(idx)
                        methods.add((mname, proto))
            yield name, superclass, interfaces, methods, fields


def load_apk(path):
    classes = {}
    with zipfile.ZipFile(path) as apk:
        for entry in apk.namelist():
            if re.fullmatch(r"classes\d*\.dex", entry):
                for name, superclass, interfaces, methods, fields in Dex(apk.read(entry)).classes():
                    classes[name] = (superclass, interfaces, methods, fields)
    return classes


TYPE = r"(?:\[*(?:L[\w/$]+;|[ZBCSIJFDV]))"
METHOD_REF = re.compile(r"(L[\w/$]+;)->([\w$<>]+)(\([^)]*\)" + TYPE + r")")
FIELD_REF = re.compile(r"(L[\w/$]+;)->([\w$]+):(" + TYPE + r")")
CLASS_DEF = re.compile(r"^\.class\s+(?:[\w-]+\s+)*(L[\w/$]+;)", re.M)
SUPER_DEF = re.compile(r"^\.super\s+(L[\w/$]+;)", re.M)
METHOD_DEF = re.compile(r"^\.method\s+(?:[\w-]+\s+)*([\w$<>]+)(\([^)]*\)\S+)", re.M)
FIELD_DEF = re.compile(r"^\.field\s+(?:[\w-]+\s+)*([\w$]+):(\S+)", re.M)


def load_java(paths):
    """Classes defined by extension Java sources; matched by method name."""
    defined = {}
    for path in paths:
        path = Path(path)
        files = sorted(path.rglob("*.java")) if path.is_dir() else [path]
        for file in files:
            text = file.read_text(errors="replace")
            package = re.search(r"^\s*package\s+([\w.]+);", text, re.M)
            for cls in re.finditer(r"\bclass\s+(\w+)", text):
                name = "L" + (package.group(1).replace(".", "/") + "/" if package else "") \
                    + cls.group(1) + ";"
                methods = {(m, None) for m in re.findall(r"\b(\w+)\s*\([^)]*\)\s*\{", text)}
                defined[name] = ("Ljava/lang/Object;", [], methods, set())
    return defined


def load_smali(paths):
    files = []
    for path in paths:
        path = Path(path)
        files += sorted(path.rglob("*.smali")) if path.is_dir() else [path]
    defined, refs = {}, []
    for file in files:
        text = file.read_text(errors="replace")
        match = CLASS_DEF.search(text)
        if match:
            superclass = SUPER_DEF.search(text)
            defined[match.group(1)] = (
                superclass.group(1) if superclass else None,
                [],
                set(METHOD_DEF.findall(text)),
                set(FIELD_DEF.findall(text)),
            )
        for cls, name, proto in METHOD_REF.findall(text):
            refs.append((file, cls, name, proto, "method"))
        for cls, name, ftype in FIELD_REF.findall(text):
            refs.append((file, cls, name, ftype, "field"))
    return defined, refs


def resolve(classes, cls, name, sig, kind):
    """Return 'ok', 'external' (cannot verify), or 'dangling'."""
    seen, stack, external_super = set(), [cls], False
    while stack:
        current = stack.pop()
        if current in seen:
            continue
        seen.add(current)
        entry = classes.get(current)
        if entry is None:
            if current == "Ljava/lang/Object;":
                if kind == "method" and (name, sig) in OBJECT_METHODS:
                    return "ok"
            elif current.startswith(EXTERNAL_PREFIXES):
                external_super = True
            continue
        superclass, interfaces, methods, fields = entry
        members = methods if kind == "method" else fields
        if (name, sig) in members or (name, None) in members:
            return "ok"
        if superclass:
            stack.append(superclass)
        stack += interfaces
    return "external" if external_super else "dangling"


def main():
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    classes = load_apk(sys.argv[1])
    defined, refs = load_smali(sys.argv[2:])
    classes.update(load_java(sys.argv[2:]))
    for name, (superclass, interfaces, methods, fields) in defined.items():
        # Replacement smali swaps method bodies into the original class,
        # so its members merge with the APK class instead of replacing it.
        if name in classes:
            old_super, old_interfaces, old_methods, old_fields = classes[name]
            classes[name] = (old_super, old_interfaces,
                             old_methods | methods, old_fields | fields)
        else:
            classes[name] = (superclass, interfaces, methods, fields)
    dangling, external, ok = [], 0, 0
    for file, cls, name, sig, kind in refs:
        if cls not in classes and not cls.startswith(EXTERNAL_PREFIXES):
            dangling.append((file, cls, name, sig, "missing class"))
            continue
        result = resolve(classes, cls, name, sig, kind)
        if result == "dangling":
            dangling.append((file, cls, name, sig, kind))
        elif result == "external":
            external += 1
        else:
            ok += 1
    for file, cls, name, sig, kind in sorted(set(dangling), key=str):
        print(f"DANGLING {kind}: {cls}->{name}{sig if kind == 'method' else ':' + sig}  ({file})")
    print(f"{ok} resolved, {external} external/unverifiable, {len(set(dangling))} dangling")
    sys.exit(1 if dangling else 0)


if __name__ == "__main__":
    main()
