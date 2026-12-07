# Map log strings in liborbit to the virtual functions that reference them and their vtable slots.
import sys, struct, bisect
from elftools.elf.elffile import ELFFile
from elftools.elf.relocation import RelocationSection
path = sys.argv[1]
f = open(path, 'rb'); data = f.read(); elf = ELFFile(open(path, 'rb'))
def v2o(v):
    for s in elf.iter_segments():
        if s['p_type'] == 'PT_LOAD' and s['p_vaddr'] <= v < s['p_vaddr'] + s['p_filesz']:
            return v - s['p_vaddr'] + s['p_offset']
def o2v(o):
    for s in elf.iter_segments():
        if s['p_type'] == 'PT_LOAD' and s['p_offset'] <= o < s['p_offset'] + s['p_filesz']:
            return o - s['p_offset'] + s['p_vaddr']
text = elf.get_section_by_name('.text')
tlo, thi = text['sh_addr'], text['sh_addr'] + text['sh_size']
# relative relocations: slot -> target
rel = {}
for sec in elf.iter_sections():
    if isinstance(sec, RelocationSection):
        for r in sec.iter_relocations():
            if r['r_info_type'] == 1027:
                rel[r['r_offset']] = r['r_addend']
targets = sorted(set(a for a in rel.values() if tlo <= a < thi))
slots_of = {}
for s, a in rel.items(): slots_of.setdefault(a, []).append(s)
print("relative relocs", len(rel), "text targets", len(targets))
# string addresses
def straddr(s):
    b = s.encode() + b'\0'; i = data.find(b'\0' + b) + 1; out=[]
    while i > 0:
        out.append(o2v(i)); i = data.find(b'\0' + b, i) + 1
    return out
# ADRP/ADD scan of .text
toff = text['sh_offset']; n = text['sh_size'] // 4
words = struct.unpack_from('<%dI' % n, data, toff)
want = {}
for s in sys.argv[2:]:
    for a in straddr(s): want[a] = s
hits = []
for i in range(n):
    w = words[i]
    if (w & 0x9F000000) != 0x90000000: continue
    rd = w & 31
    immlo = (w >> 29) & 3; immhi = (w >> 5) & 0x7FFFF
    imm = ((immhi << 2) | immlo); imm = imm - (1 << 21) if imm & (1 << 20) else imm
    pc = tlo + i * 4; page = (pc & ~0xFFF) + (imm << 12)
    for j in range(1, 6):
        if i + j >= n: break
        w2 = words[i + j]
        if (w2 & 0xFFC00000) == 0x91000000 and ((w2 >> 5) & 31) == rd:
            addr = page + ((w2 >> 10) & 0xFFF)
            if addr in want: hits.append((pc, want[addr]))
            break
for pc, s in hits:
    k = bisect.bisect_right(targets, pc) - 1
    fn = targets[k] if k >= 0 else None
    print(hex(pc), "in fn", hex(fn) if fn else None, "+%#x" % (pc - fn) if fn else "", "slots", [hex(x) for x in slots_of.get(fn, [])][:6], "|", s[:50])
