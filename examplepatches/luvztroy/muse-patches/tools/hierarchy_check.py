#!/usr/bin/env python3
"""Dex hierarchy/linkage check on a patched APK.

Patch --validate does not catch linkage errors that crash on launch:
- wrong-kind hierarchy references (the Muse 20 crash: a lambda superclass
  name that was an interface in that build),
- a method overriding a final superclass method (the Muse 21 / bundle
  1.3.4 crash: the patch added AuraMainActivity.onActivityResult, but
  FragmentActivity.onActivityResult became final in Muse 21),
- extending a final class,
- a field access whose receiver register has the wrong static type
  (the Muse 21 / bundle 1.3.5 VerifyError: iget LX/17S;->A00 from the
  menu-item parameter register instead of this).
Run this on the patched APK; exit nonzero on any violation or duplicate
class definition. References to classes outside the APK (framework) are
counted as unresolved, not violations.

Usage: hierarchy_check.py [--baseline <stock.apk>] <apk> [...]

With --baseline, the field-receiver verifier skips methods whose code
is byte-identical to the stock APK (unchanged stock code already
passed ART verification when it shipped); every changed or new method
is still checked. Without it, every method is checked (slow on a
full APK, but the calibration mode for stock APKs).
"""
import hashlib
import re
import struct
import sys
import zipfile

ACC_PUBLIC = 0x0001
ACC_PRIVATE = 0x0002
ACC_PROTECTED = 0x0004
ACC_STATIC = 0x0008
ACC_FINAL = 0x0010
ACC_INTERFACE = 0x0200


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
        self.string_ids = [u32(60) + 4 * i for i in range(u32(56))]
        self.type_ids = [u32(68) + 4 * i for i in range(u32(64))]
        self.proto_ids = u32(76)
        self.method_ids = u32(92)
        self.field_ids = u32(84)
        self.class_defs = [u32(100) + 32 * i for i in range(u32(96))]
        self._strings = [None] * len(self.string_ids)
        self._type_names = {}
        self._field_refs = {}
        self._method_refs = {}
        self._method_sigs = {}

    def string(self, idx):
        if self._strings[idx] is None:
            off = struct.unpack_from("<I", self.data, self.string_ids[idx])[0]
            _, off = uleb128(self.data, off)
            end = self.data.index(b"\x00", off)
            self._strings[idx] = self.data[off:end].decode("utf-8", "replace")
        return self._strings[idx]

    def type_name(self, idx):
        name = self._type_names.get(idx)
        if name is None:
            name = self.string(struct.unpack_from("<I", self.data, self.type_ids[idx])[0])
            self._type_names[idx] = name
        return name

    def proto_params(self, idx):
        # proto_id_item: shorty_idx, return_type_idx, parameters_off.
        # Full descriptor incl. return type: same name+params with a
        # different return type is a different JVM method, not an override
        # (stock APKs carry such pairs; matching params only false-positives).
        _, return_idx, params_off = struct.unpack_from(
            "<III", self.data, self.proto_ids + 12 * idx)
        if not params_off:
            params = "()"
        else:
            size = struct.unpack_from("<I", self.data, params_off)[0]
            params = "(" + "".join(
                self.type_name(struct.unpack_from("<H", self.data, params_off + 4 + 2 * i)[0])
                for i in range(size)
            ) + ")"
        return params + self.type_name(return_idx)

    def method_sig(self, idx):
        sig = self._method_sigs.get(idx)
        if sig is None:
            # method_id_item: class_idx, proto_idx, name_idx
            _, proto_idx, name_idx = struct.unpack_from(
                "<HHI", self.data, self.method_ids + 8 * idx)
            sig = self.string(name_idx) + self.proto_params(proto_idx)
            self._method_sigs[idx] = sig
        return sig

    def field_ref(self, idx):
        ref = self._field_refs.get(idx)
        if ref is None:
            class_idx, type_idx, name_idx = struct.unpack_from(
                "<HHI", self.data, self.field_ids + 8 * idx)
            ref = (self.type_name(class_idx), self.string(name_idx),
                   self.type_name(type_idx))
            self._field_refs[idx] = ref
        return ref

    def method_ref(self, idx):
        cached = self._method_refs.get(idx)
        if cached is not None:
            return cached
        class_idx, proto_idx, name_idx = struct.unpack_from(
            "<HHI", self.data, self.method_ids + 8 * idx)
        _, return_idx, params_off = struct.unpack_from(
            "<III", self.data, self.proto_ids + 12 * proto_idx)
        params = []
        if params_off:
            size = struct.unpack_from("<I", self.data, params_off)[0]
            params = [self.type_name(struct.unpack_from(
                "<H", self.data, params_off + 4 + 2 * i)[0]) for i in range(size)]
        ref = (self.type_name(class_idx), self.string(name_idx), params,
               self.type_name(return_idx))
        self._method_refs[idx] = ref
        return ref

    def methods_with_code(self, class_data_off):
        """Yield (sig, access_flags, code_off) for declared methods."""
        if not class_data_off:
            return
        off = class_data_off
        counts = []
        for _ in range(4):
            count, off = uleb128(self.data, off)
            counts.append(count)
        for _ in range(counts[0] + counts[1]):
            _, off = uleb128(self.data, off)
            _, off = uleb128(self.data, off)
        for count in counts[2:]:
            idx = 0
            for _ in range(count):
                diff, off = uleb128(self.data, off)
                idx += diff
                access, off = uleb128(self.data, off)
                code_off, off = uleb128(self.data, off)
                yield self.method_sig(idx), access, code_off

    def code_key(self, code_off):
        """Hash of a code_item header, instructions and try table."""
        _regs, _ins, _outs, tries, _dbg, insns_size = struct.unpack_from(
            "<HHHHII", self.data, code_off)
        end = code_off + 16 + 2 * insns_size
        if tries:
            end += (2 if insns_size % 2 else 0) + 8 * tries
        return hashlib.sha256(self.data[code_off:end]).digest()

    def classes_with_code(self):
        """Yield (name, [(sig, access_flags, code_off), ...])."""
        for off in self.class_defs:
            class_idx = struct.unpack_from("<I", self.data, off)[0]
            class_data_off = struct.unpack_from("<I", self.data, off + 24)[0]
            yield self.type_name(class_idx), list(
                self.methods_with_code(class_data_off))

    def declared_methods(self, class_data_off):
        """Yield (sig, access_flags) for methods declared by one class."""
        if not class_data_off:
            return
        off = class_data_off
        counts = []
        for _ in range(4):
            count, off = uleb128(self.data, off)
            counts.append(count)
        for _ in range(counts[0] + counts[1]):  # static + instance fields
            _, off = uleb128(self.data, off)
            _, off = uleb128(self.data, off)
        for count in counts[2:]:  # direct, then virtual methods
            idx = 0
            for _ in range(count):
                diff, off = uleb128(self.data, off)
                idx += diff
                access, off = uleb128(self.data, off)
                _, off = uleb128(self.data, off)  # code_off
                yield self.method_sig(idx), access

    def classes(self):
        """Yield (name, access_flags, superclass, interfaces, methods)."""
        for off in self.class_defs:
            class_idx, access, super_idx, interfaces_off = struct.unpack_from("<4I", self.data, off)
            class_data_off = struct.unpack_from("<I", self.data, off + 24)[0]
            name = self.type_name(class_idx)
            superclass = None if super_idx == 0xFFFFFFFF else self.type_name(super_idx)
            interfaces = []
            if interfaces_off:
                size = struct.unpack_from("<I", self.data, interfaces_off)[0]
                interfaces = [
                    self.type_name(struct.unpack_from("<H", self.data, interfaces_off + 4 + 2 * i)[0])
                    for i in range(size)
                ]
            yield name, access, superclass, interfaces, dict(self.declared_methods(class_data_off))


# --- Field-receiver verifier check -------------------------------------
# Bundle 1.3.5 crashed on Muse 21 with VerifyError: the JSON click hook
# read LX/17S;->A00 from v14, but invoke(Object) has regs=15/ins=2, so
# v14 is p1 (the LX/0Ql menu item) and p0/this is v13. Hierarchy/linkage
# checks cannot see that; ART's verifier can. This is a small register
# type tracker: it flags iget/iput where the receiver register's
# statically tracked type is a class in the APK that is not assignable
# to the field owner class. Unknown/external/interface receivers are
# not flagged, so stock APKs pass; a wrong-register field read like
# 1.3.5's does not.

def _insn_len(op):
    if op in (0x02, 0x05, 0x08, 0x13, 0x15, 0x16, 0x19, 0x1A, 0x1C,
              0x1F, 0x20, 0x22, 0x23, 0x29, 0xE7, 0xE8):
        return 2
    if op in (0x03, 0x06, 0x09, 0x14, 0x17, 0x1B, 0x24, 0x25, 0x26,
              0x2A, 0x2B, 0x2C, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x74,
              0x75, 0x76, 0x77, 0x78, 0xE5, 0xE6):
        return 3
    if op == 0x18:
        return 5
    if op in (0xE3, 0xE4):
        return 4
    if 0x2D <= op <= 0x3D or 0x44 <= op <= 0x6D or 0x90 <= op <= 0xAF \
            or 0xD0 <= op <= 0xE2:
        return 2
    if op >= 0xF0:  # quick opcodes (odex only); invoke-quick is 3 units
        return 3 if op in (0xF6, 0xF7, 0xF8, 0xF9) else 2
    if op in (0x3E, 0x3F, 0x40, 0x41, 0x42, 0x43, 0x73, 0x79, 0x7A) \
            or 0xE9 <= op <= 0xEF:
        return None  # unused opcode: bail out of this method
    return 1


class _Verifier:
    # Register types are small ints: 0 unknown, 1 primitive, 2 wide,
    # 3 null, >=4 interned reference type names.
    def __init__(self, classes):
        self.classes = classes  # name -> (access, superclass, interfaces, methods)
        self._ancestors = {}
        self._assignable = {}
        self._tids = {"?": 0, "P": 1, "W": 2, "N": 3}
        self._tnames = ["?", "P", "W", "N"]
        self._join_type_cache = {}
        self._join_state_cache = {}

    def tid(self, name):
        tid = self._tids.get(name)
        if tid is None:
            tid = len(self._tnames)
            self._tids[name] = tid
            self._tnames.append(name)
        return tid

    def ancestors(self, name):
        if name not in self._ancestors:
            seen, order, queue = set(), [], [name]
            head = 0
            while head < len(queue):
                cur = queue[head]
                head += 1
                if cur in seen:
                    continue
                seen.add(cur)
                order.append(cur)
                info = self.classes.get(cur)
                if info:
                    if info[1]:
                        queue.append(info[1])
                    queue.extend(info[2])
            if "Ljava/lang/Object;" not in seen:
                order.append("Ljava/lang/Object;")
            self._ancestors[name] = order
        return self._ancestors[name]

    def assignable(self, src, dst):
        key = (src, dst)
        if key not in self._assignable:
            self._assignable[key] = dst == "Ljava/lang/Object;" or \
                dst in self.ancestors(src)
        return self._assignable[key]

    def join_type(self, a, b):
        if a == b:
            return a
        key = (a, b)
        joined = self._join_type_cache.get(key)
        if joined is not None:
            return joined
        an, bn = self._tnames[a], self._tnames[b]
        if a == 3 and bn[:1] in ("L", "["):
            joined = b
        elif b == 3 and an[:1] in ("L", "["):
            joined = a
        elif an.startswith("L") and bn.startswith("L"):
            if self.assignable(an, bn):
                joined = b
            elif self.assignable(bn, an):
                joined = a
            else:
                joined = self.tid("Ljava/lang/Object;")
                for anc in self.ancestors(an):
                    if anc.startswith("L") and self.assignable(bn, anc):
                        joined = self.tid(anc)
                        break
        else:
            joined = 0
        self._join_type_cache[key] = joined
        return joined

    def join_state(self, a, b):
        if a is None:
            return b
        if b is None or a == b:
            return a
        key = (a, b)
        joined = self._join_state_cache.get(key)
        if joined is None:
            joined = tuple(x if x == y else self.join_type(x, y)
                           for x, y in zip(a, b))
            self._join_state_cache[key] = joined
        return joined

    def check_method(self, dex, class_name, sig, access, code_off):
        """Return FIELD-RECEIVER-TYPE violations in one method.

        Only registers that can flow into an iget/iput receiver are
        tracked, and the CFG is compressed to instructions that write
        such a register, access a field, or branch. That keeps a full
        50k-class APK check practical in pure Python.
        """
        data = dex.data
        regs, ins, _outs, tries, _dbg, insns_size = struct.unpack_from(
            "<HHHHII", data, code_off)
        units = struct.unpack_from("<%dH" % insns_size, data, code_off + 16)
        ops = [-2] * insns_size
        lens = [0] * insns_size
        off = 0
        while off < insns_size:
            unit = units[off]
            op = unit & 0xFF
            if op == 0 and unit >> 8:  # payload pseudo-instruction
                if unit == 0x0100:
                    length = 4 + 2 * units[off + 1]
                elif unit == 0x0200:
                    length = 2 + 4 * units[off + 1]
                elif unit == 0x0300:
                    width = units[off + 1]
                    size = units[off + 2] | (units[off + 3] << 16)
                    length = 4 + (size * width + 1) // 2
                else:
                    return []
                ops[off] = -1
                lens[off] = length
                off += length
                continue
            length = _insn_len(op)
            if length is None or off + length > insns_size:
                return []
            ops[off] = op
            lens[off] = length
            off += length
        offsets = [o for o in range(insns_size) if ops[o] >= 0]
        if not any(0x52 <= ops[o] <= 0x5F for o in offsets):
            return []

        def dest_reg(o):
            op, unit = ops[o], units[o]
            if op in (0x01, 0x04, 0x07, 0x12, 0x20, 0x21, 0x23) or \
                    0x52 <= op <= 0x58 or 0x7B <= op <= 0x8F or \
                    0xB0 <= op <= 0xE2:
                return (unit >> 8) & 0xF
            if 0x44 <= op <= 0x4A:  # aget* 23x: dest is the full byte
                return unit >> 8
            if op in (0x02, 0x05, 0x08, 0x0A, 0x0B, 0x0C, 0x0D, 0x13,
                      0x14, 0x15, 0x16, 0x17, 0x18, 0x19, 0x1A, 0x1B,
                      0x1C, 0x1F, 0x22) or 0x2D <= op <= 0x31 or \
                    0x60 <= op <= 0x66 or 0x90 <= op <= 0xAF or \
                    op in (0xE7, 0xE8):
                return unit >> 8
            if op in (0x03, 0x06, 0x09):
                return units[o + 1]
            return None

        def move_source(o):
            op, unit = ops[o], units[o]
            if op in (0x01, 0x04, 0x07):
                return unit >> 12
            if op in (0x02, 0x05, 0x08):
                return units[o + 1]
            if op in (0x03, 0x06, 0x09):
                return units[o + 2]
            if op == 0x46:  # aget-object 23x: array register is B
                return units[o + 1] & 0xFF
            return None

        dests = [dest_reg(o) for o in range(insns_size)]
        sources = [move_source(o) for o in range(insns_size)]
        # Registers that can flow into a field receiver.
        relevant = {units[o] >> 12 for o in offsets if 0x52 <= ops[o] <= 0x5F}
        flow = {}
        for o in offsets:
            if dests[o] is not None and sources[o] is not None:
                flow.setdefault(dests[o], []).append(sources[o])
        work = list(relevant)
        while work:
            reg = work.pop()
            for src in flow.get(reg, ()):
                if src not in relevant:
                    relevant.add(src)
                    work.append(src)
        slot = {reg: i for i, reg in enumerate(sorted(relevant))}
        pending_slot = len(slot)

        def is_node(o):
            op = ops[o]
            if 0x52 <= op <= 0x5F or 0x32 <= op <= 0x3D or \
                    op in (0x28, 0x29, 0x2A, 0x2B, 0x2C, 0x0E, 0x0F,
                           0x10, 0x11, 0x27):
                return True
            if dests[o] in relevant:
                return True
            # invoke/filled-new-array only matters if its result is
            # moved into a relevant register next.
            if op in (0x24, 0x25, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x74,
                      0x75, 0x76, 0x77, 0x78):
                nxt = o + lens[o]
                return nxt < insns_size and ops[nxt] in (0x0A, 0x0B, 0x0C) \
                    and dests[nxt] in relevant
            return False

        nodes = {o for o in offsets if is_node(o)}
        # Exception handler entries are nodes (state seeded unknown).
        handlers = set()
        if tries:
            tries_off = code_off + 16 + 2 * insns_size + (2 if insns_size % 2 else 0)
            list_off = tries_off + 8 * tries
            count, p = uleb128(data, list_off)
            for _ in range(count):
                n, p = self._sleb128(data, p)
                for _ in range(abs(n)):
                    _, p = uleb128(data, p)
                    addr, p = uleb128(data, p)
                    handlers.add(addr)
                if n <= 0:
                    addr, p = uleb128(data, p)
                    handlers.add(addr)
            nodes.update(h for h in handlers if h < insns_size and ops[h] >= 0)

        nxt_node = [None] * (insns_size + 1)
        for o in range(insns_size - 1, -1, -1):
            if ops[o] == -1:
                nxt_node[o] = nxt_node[o + lens[o]] if o + lens[o] <= insns_size else None
            elif ops[o] >= 0:
                if o in nodes:
                    nxt_node[o] = o
                elif ops[o] in (0x0E, 0x0F, 0x10, 0x11, 0x27, 0x28, 0x29, 0x2A):
                    nxt_node[o] = None
                else:
                    nxt_node[o] = nxt_node[o + lens[o]]
            else:
                nxt_node[o] = nxt_node[o + 1]

        def next_node(o):
            return nxt_node[o] if 0 <= o < insns_size else None

        def successors(o):
            op = ops[o]
            fall = next_node(o + lens[o])
            fall = [fall] if fall is not None else []
            if op == 0x28:
                delta = struct.unpack("<b", bytes([units[o] >> 8]))[0]
                target = next_node(o + delta)
                return [target] if target is not None else []
            if op == 0x29:
                delta = struct.unpack("<h", struct.pack("<H", units[o + 1]))[0]
                target = next_node(o + delta)
                return [target] if target is not None else []
            if op == 0x2A:
                delta = units[o + 1] | (units[o + 2] << 16)
                if delta >= 0x80000000:
                    delta -= 0x100000000
                target = next_node(o + delta)
                return [target] if target is not None else []
            if 0x32 <= op <= 0x3D:
                delta = struct.unpack("<h", struct.pack("<H", units[o + 1]))[0]
                target = next_node(o + delta)
                return fall + ([target] if target is not None else [])
            if op in (0x2B, 0x2C):
                delta = units[o + 1] | (units[o + 2] << 16)
                if delta >= 0x80000000:
                    delta -= 0x100000000
                payload = o + delta
                targets = []
                if 0 <= payload < insns_size:
                    size = units[payload + 1]
                    base = payload + (4 if op == 0x2B else 2 + 2 * size)
                    for k in range(size):
                        t = units[base + 2 * k] | (units[base + 2 * k + 1] << 16)
                        if t >= 0x80000000:
                            t -= 0x100000000
                        target = next_node(o + t)
                        if target is not None:
                            targets.append(target)
                return fall + targets
            if op in (0x0E, 0x0F, 0x10, 0x11, 0x27):
                return []
            return fall

        succ = {o: successors(o) for o in nodes}

        # Initial types for relevant parameter registers. Params occupy
        # the last `ins` registers; p0 is `this` for instance methods.
        params = sig[sig.index("(") + 1:sig.index(")")]
        param_types, i = [], 0
        while i < len(params):
            if params[i] == "L":
                end = params.index(";", i)
                param_types.append(params[i:end + 1])
                i = end + 1
            elif params[i] == "[":
                j = i
                while params[j] == "[":
                    j += 1
                if params[j] == "L":
                    end = params.index(";", j)
                    param_types.append(params[i:end + 1])
                    i = end + 1
                else:
                    param_types.append(params[i:j + 1])
                    i = j + 1
            else:
                param_types.append(params[i])
                i += 1
        init = [0] * (len(slot) + 1)
        reg = regs - ins
        if not access & ACC_STATIC:
            if reg in slot:
                init[slot[reg]] = self.tid(class_name)
            reg += 1
        for ptype in param_types:
            if ptype in ("J", "D"):
                if reg in slot:
                    init[slot[reg]] = 2
                reg += 2
            elif ptype.startswith(("L", "[")):
                if reg in slot:
                    init[slot[reg]] = self.tid(ptype)
                reg += 1
            else:
                if reg in slot:
                    init[slot[reg]] = 1
                reg += 1

        def transfer(o, state, collect):
            op, unit = ops[o], units[o]
            a_low, a_high, a_byte = (unit >> 8) & 0xF, unit >> 12, unit >> 8
            st = list(state)
            pending = st[pending_slot]
            st[pending_slot] = 0
            violations = []

            def set_reg(r, typ):
                if r in slot:
                    st[slot[r]] = typ if isinstance(typ, int) else self.tid(typ)

            def get_reg(r):
                return st[slot[r]] if r in slot else 0

            if 0x52 <= op <= 0x5F:  # iget*/iput* 22c
                field = dex.field_ref(units[o + 1])
                receiver = get_reg(a_high)
                rname = self._tnames[receiver] if receiver >= 4 else ""
                if collect and rname.startswith("L") and field[0].startswith("L") \
                        and rname in self.classes and field[0] in self.classes \
                        and not self.classes[rname][0] & ACC_INTERFACE \
                        and not self.classes[field[0]][0] & ACC_INTERFACE \
                        and not self.assignable(rname, field[0]):
                    violations.append(
                        f"FIELD-RECEIVER-TYPE {class_name}->{sig} @{o:#x} "
                        f"v{a_high}:{rname} accesses {field[0]}->{field[1]}:{field[2]}")
                if op <= 0x58:
                    set_reg(a_low, field[2] if op == 0x54 else
                            "W" if op == 0x53 else "P")
            elif op in (0x01, 0x04, 0x07):
                set_reg(a_low, get_reg(a_high))
            elif op in (0x02, 0x05, 0x08):
                set_reg(a_byte, get_reg(units[o + 1]))
            elif op in (0x03, 0x06, 0x09):
                set_reg(units[o + 1], get_reg(units[o + 2]))
            elif op in (0x0A, 0x0B, 0x0C):
                set_reg(a_byte, pending)
            elif op == 0x0D:
                set_reg(a_byte, "Ljava/lang/Throwable;")
            elif op == 0x12:
                set_reg(a_low, "N" if a_high == 0 else "P")
            elif op in (0x13, 0x14, 0x15):
                set_reg(a_byte, "P")
            elif op in (0x16, 0x17, 0x18, 0x19):
                set_reg(a_byte, "W")
            elif op in (0x1A, 0x1B):
                set_reg(a_byte, "Ljava/lang/String;")
            elif op == 0x1C:
                set_reg(a_byte, "Ljava/lang/Class;")
            elif op == 0x1F:
                set_reg(a_byte, dex.type_name(units[o + 1]))
            elif op in (0x20, 0x21):
                set_reg(a_low, "P")
            elif op in (0x22, 0x23):
                set_reg(a_low if op == 0x23 else a_byte,
                        dex.type_name(units[o + 1]))
            elif op in (0x24, 0x25):
                st[pending_slot] = self.tid(dex.type_name(units[o + 1]))
            elif 0x2D <= op <= 0x31:
                set_reg(a_byte, "P")
            elif 0x44 <= op <= 0x4A:
                if op == 0x46:
                    arr = get_reg(units[o + 1] & 0xFF)
                    arr_name = self._tnames[arr] if arr >= 4 else ""
                    comp = arr_name[1:] if arr_name.startswith("[") else "Ljava/lang/Object;"
                    set_reg(a_byte, comp if comp.startswith(("L", "[")) else "P")
                else:
                    set_reg(a_byte, "W" if op == 0x45 else "P")
            elif 0x60 <= op <= 0x66:
                field = dex.field_ref(units[o + 1])
                set_reg(a_byte, field[2] if op == 0x62 else
                        "W" if op == 0x61 else "P")
            elif op in (0x6E, 0x6F, 0x70, 0x71, 0x72, 0x74, 0x75, 0x76,
                        0x77, 0x78):
                ret = dex.method_ref(units[o + 1])[3]
                st[pending_slot] = self.tid(ret) if ret.startswith(("L", "[")) else \
                    2 if ret in ("J", "D") else 1 if ret != "V" else 0
            elif 0x7B <= op <= 0x8F:
                set_reg(a_low, "W" if op in (0x7D, 0x7E, 0x80, 0x81, 0x83,
                                              0x86, 0x88, 0x89) else "P")
            elif 0x90 <= op <= 0xAF:
                set_reg(a_byte, "W" if 0x9B <= op <= 0xA5 or op >= 0xAB else "P")
            elif 0xB0 <= op <= 0xCF:
                set_reg(a_low, "W" if 0xBB <= op <= 0xC5 or op >= 0xCB else "P")
            elif 0xD0 <= op <= 0xE2:
                set_reg(a_low, "P")
            elif op in (0xE7, 0xE8):
                set_reg(a_byte, "?")
            return tuple(st), violations

        states = {}
        entry = next_node(0)
        if entry is not None:
            states[entry] = tuple(init)
        for handler in handlers:
            if handler in nodes:
                states[handler] = self.join_state(
                    states.get(handler), tuple([0] * (len(slot) + 1)))
        work = list(states)
        in_work = set(work)
        while work:
            o = work.pop()
            in_work.discard(o)
            out_state, _ = transfer(o, states[o], False)
            for target in succ[o]:
                joined = self.join_state(states.get(target), out_state)
                if joined != states.get(target):
                    states[target] = joined
                    if target not in in_work:
                        work.append(target)
                        in_work.add(target)
        violations = []
        for o, state in states.items():
            violations.extend(transfer(o, state, True)[1])
        return violations

    @staticmethod
    def _sleb128(data, off):
        result = shift = 0
        while True:
            byte = data[off]
            off += 1
            result |= (byte & 0x7F) << shift
            shift += 7
            if not byte & 0x80:
                if byte & 0x40:
                    result -= 1 << shift
                return result, off


def package_of(name):
    return name.rsplit("/", 1)[0] if "/" in name else ""


def load_baseline(path):
    """(class, sig) -> {(access, code hash)} for a stock APK."""
    keys = {}
    with zipfile.ZipFile(path) as apk:
        for entry in sorted(apk.namelist()):
            if re.fullmatch(r"classes\d*\.dex", entry):
                dex = Dex(apk.read(entry))
                for class_name, methods in dex.classes_with_code():
                    for sig, access, code_off in methods:
                        if code_off:
                            keys.setdefault((class_name, sig), set()).add(
                                (access, dex.code_key(code_off)))
    return keys


def check(path, baseline=None):
    classes = {}
    duplicates = []
    dexes = []
    with zipfile.ZipFile(path) as apk:
        for entry in sorted(apk.namelist()):
            if re.fullmatch(r"classes\d*\.dex", entry):
                dex = Dex(apk.read(entry))
                dexes.append(dex)
                for name, access, superclass, interfaces, methods in dex.classes():
                    if name in classes:
                        duplicates.append(name)
                    classes[name] = (access, superclass, interfaces, methods)
    violations = []
    unresolved_super = unresolved_iface = 0
    for name, (access, superclass, interfaces, methods) in classes.items():
        if superclass is not None:
            target = classes.get(superclass)
            if target is None:
                unresolved_super += 1
            elif target[0] & ACC_INTERFACE:
                violations.append(f"SUPERCLASS-IS-INTERFACE {name} extends {superclass}")
            elif target[0] & ACC_FINAL:
                violations.append(f"EXTENDS-FINAL-CLASS {name} extends {superclass}")
        for iface in interfaces:
            target = classes.get(iface)
            if target is None:
                unresolved_iface += 1
            elif not target[0] & ACC_INTERFACE:
                violations.append(f"INTERFACE-IS-CLASS {name} implements {iface}")
        # Final-override: a declared method must not override/hide a final
        # method inherited from a superclass in the APK. Constructors and
        # private methods never override; a private superclass method is
        # not inherited; a package-private superclass method is only
        # inherited within its package.
        for sig, method_access in methods.items():
            if method_access & (ACC_PRIVATE | ACC_STATIC) or sig.startswith(("<init>", "<clinit>")):
                continue
            ancestor_name = superclass
            seen = set()
            while ancestor_name in classes and ancestor_name not in seen:
                seen.add(ancestor_name)
                ancestor = classes[ancestor_name]
                ancestor_access = ancestor[3].get(sig)
                if ancestor_access is not None and not ancestor_access & ACC_PRIVATE:
                    inherited = (
                        ancestor_access & (ACC_PUBLIC | ACC_PROTECTED)
                        or package_of(ancestor_name) == package_of(name)
                    )
                    if inherited:
                        # Static hiding a final static is legal at runtime
                        # (stock APKs do it); only virtual override links fail.
                        if ancestor_access & ACC_FINAL and not ancestor_access & ACC_STATIC:
                            violations.append(
                                f"OVERRIDES-FINAL {name}->{sig} overrides final "
                                f"{ancestor_name}->{sig}")
                        break  # nearest inherited declaration decides
                ancestor_name = ancestor[1]
    verifier = _Verifier(classes)
    verified = skipped = 0
    for dex in dexes:
        for class_name, methods in dex.classes_with_code():
            for sig, method_access, code_off in methods:
                if not code_off:
                    continue
                if baseline is not None and (method_access, dex.code_key(code_off)) \
                        in baseline.get((class_name, sig), ()):
                    skipped += 1
                    continue
                verified += 1
                violations.extend(verifier.check_method(
                    dex, class_name, sig, method_access, code_off))
    for line in sorted(set(violations)):
        print(line)
    for name in sorted(set(duplicates)):
        print(f"DUPLICATE-CLASS {name}")
    print(f"{path}: {len(classes)} classes checked, "
          f"{len(set(violations))} linkage violations, "
          f"{len(set(duplicates))} duplicate classes, "
          f"{unresolved_super} unresolved superclasses, "
          f"{unresolved_iface} unresolved interfaces (framework/external), "
          f"{verified} methods verifier-checked, {skipped} unchanged from baseline")
    return 1 if violations or duplicates else 0


if __name__ == "__main__":
    args = sys.argv[1:]
    baseline = None
    if args[:1] == ["--baseline"]:
        if len(args) < 3:
            sys.exit(__doc__)
        baseline = load_baseline(args[1])
        args = args[2:]
    if not args:
        sys.exit(__doc__)
    sys.exit(max(check(path, baseline) for path in args))
