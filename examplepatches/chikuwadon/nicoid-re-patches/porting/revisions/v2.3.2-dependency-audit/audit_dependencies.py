#!/usr/bin/env python3
"""Read-only DEX declaration and reference-table audit for the reviewed dev.6 MPP.

DEX ID tables are conservative reference inventories, not caller-level liveness
proof. Namespace-normalized declarations are not executable equivalence.
"""
import argparse
import collections
import hashlib
import io
import json
import struct
import zipfile
import zlib
from pathlib import Path

BASE = 'e0f7101164ff4c8fa26ec8c67a8b633c5364abc55b488880cbb195cee0b92188'
SDK = '8bd21cfbcea1a38d2117e0306d818e9e92071d64ce805352c1e7c5240c2d35f5'
VENDOR = 'Lapp/nicoid/castvendor/'
PARTS = ('entrypoints.dex', 'sdk-1.dex', 'sdk-2.dex', 'sdk-3.dex')

def require(ok, message):
    if not ok:
        raise ValueError(message)

def sha(data):
    return hashlib.sha256(data).hexdigest()

def norm(value):
    return value.replace(VENDOR, 'L')

class Dex:
    def __init__(self, data):
        self.data = data
        require(len(data) >= 112 and data[:4] == b'dex\n', 'Bad DEX magic')
        require(self.u32(32) == len(data) and self.u32(36) == 112 and self.u32(40) == 0x12345678, 'Bad DEX layout')
        require(self.u32(8) == zlib.adler32(data[12:]) and data[12:32] == hashlib.sha1(data[32:]).digest(), 'Bad DEX checksum')
        self.strings = []
        for off in self.table(56, 4):
            _, start = self.uleb(self.u32(off))
            end = data.index(0, start)
            # DEX MUTF-8 can include encoded NUL and surrogate pairs. Type and
            # member descriptors in these audited DEXs are ASCII; retain other
            # bytes losslessly as surrogate escapes for conservative inventory.
            self.strings.append(data[start:end].decode('utf-8', 'surrogateescape'))
        self.types = [self.strings[self.u32(off)] for off in self.table(64, 4)]
        self.protos = ['(' + ''.join(self.type_list(self.u32(off+8))) + ')' + self.types[self.u32(off+4)] for off in self.table(72, 12)]
        self.fields = [(self.types[self.u16(off)], self.strings[self.u32(off+4)] + ':' + self.types[self.u16(off+2)]) for off in self.table(80, 8)]
        self.methods = [(self.types[self.u16(off)], self.strings[self.u32(off+4)] + self.protos[self.u16(off+2)]) for off in self.table(88, 8)]
        self.classes = {}
        for off in self.table(96, 32):
            cls, flags, parent, interfaces, source, annotations, class_data, static_values = struct.unpack_from('<8I', data, off)
            name = self.types[cls]
            require(name not in self.classes, 'Duplicate class definition')
            row = {'flags': flags, 'parent': None if parent == 0xffffffff else self.types[parent], 'interfaces': self.type_list(interfaces), 'annotations': bool(annotations), 'static_values': bool(static_values), 'fields': {}, 'methods': {}, 'code_units': 0, 'debug_methods': 0}
            if class_data:
                pos = class_data
                sizes = []
                for _ in range(4):
                    n, pos = self.uleb(pos); sizes.append(n)
                for group, size in enumerate(sizes):
                    idx = 0
                    for _ in range(size):
                        diff, pos = self.uleb(pos); idx += diff
                        access, pos = self.uleb(pos)
                        table = self.fields if group < 2 else self.methods
                        owner, sig = table[idx]
                        require(owner == name, 'Class data owner mismatch')
                        target = row['fields'] if group < 2 else row['methods']
                        require(sig not in target, 'Duplicate member')
                        if group < 2:
                            target[sig] = [access, group]
                        else:
                            code, pos = self.uleb(pos)
                            units = 0
                            if code:
                                require(code % 4 == 0 and code + 16 <= len(data), 'Bad code item')
                                units = self.u32(code+12)
                                require(code + 16 + units*2 <= len(data), 'Truncated code item')
                                row['code_units'] += units
                                row['debug_methods'] += bool(self.u32(code+8))
                            target[sig] = [access, group, units]
            self.classes[name] = row
        require(len(self.classes) == self.u32(96), 'Class count mismatch')

    def u32(self, off):
        return struct.unpack_from('<I', self.data, off)[0]

    def u16(self, off):
        return struct.unpack_from('<H', self.data, off)[0]

    def table(self, header, width):
        count, off = self.u32(header), self.u32(header+4)
        require((count == 0 or off >= 112) and off + count*width <= len(self.data), 'Invalid ID table')
        return range(off, off+count*width, width)

    def uleb(self, off):
        value = 0
        for i in range(5):
            b = self.data[off+i]
            value |= (b & 127) << (7*i)
            if b < 128:
                require(value <= 0xffffffff, 'ULEB overflow')
                return value, off+i+1
        raise ValueError('Invalid ULEB')

    def type_list(self, off):
        if not off:
            return []
        return [self.types[self.u16(off+4+i*2)] for i in range(self.u32(off))]

    def inventory(self):
        return {'bytes':len(self.data), 'classes':len(self.classes), 'type_ids':len(self.types), 'field_ids':len(self.fields), 'method_ids':len(self.methods), 'defined_methods':sum(len(x['methods']) for x in self.classes.values()), 'defined_fields':sum(len(x['fields']) for x in self.classes.values())}

def shape(row, normalize):
    f = norm if normalize else lambda v:v
    fields = {f(k):v for k,v in row['fields'].items()}
    methods = {f(k):v[:2] for k,v in row['methods'].items()}
    require(len(fields)==len(row['fields']) and len(methods)==len(row['methods']), 'Ambiguous normalized member')
    return {'flags':row['flags'], 'parent':f(row['parent']) if row['parent'] else None,
            'interfaces': [f(v) for v in row['interfaces']], 'fields':fields, 'methods':methods}

def audit(base):
    require(sha(base)==BASE, 'Unexpected dev.6 MPP hash')
    with zipfile.ZipFile(io.BytesIO(base)) as z:
        require(z.testzip() is None and len(z.namelist())==len(set(z.namelist())), 'Bad MPP ZIP')
        sdk=z.read('nicoid/cast-sdk.zip'); require(sha(sdk)==SDK,'Unexpected SDK hash')
        ext={k:Dex(z.read(k)) for k in ('nicoid/helpers.mpe','nicoid/method-delta.dex')}
        res=z.read('nicoid/resources.zip')
    with zipfile.ZipFile(io.BytesIO(sdk)) as z:
        require(tuple(z.namelist())==PARTS and z.testzip() is None,'Bad SDK ZIP')
        ds={k:Dex(z.read(k)) for k in PARTS}
    sdk_classes={}; sdk_owner={}
    for part in PARTS[1:]:
        for name,row in ds[part].classes.items():
            require(name not in sdk_classes,'Duplicate SDK definition')
            sdk_classes[name]=row; sdk_owner[name]=part
    helper=ext['nicoid/helpers.mpe'].classes
    delta=ext['nicoid/method-delta.dex'].classes
    overlaps=[]
    relocated=collections.Counter()
    for name,row in sorted(sdk_classes.items()):
        if not name.startswith(VENDOR):continue
        old=norm(name)
        group='/'.join(old[1:].split('/')[:2]) if old.startswith('Landroidx/') else old[1:].split('/')[0]
        relocated[group]+=1
        if old not in helper and old not in delta:continue
        app=helper.get(old) or delta[old]
        x,y=shape(row,True),shape(app,False)
        f1,f2=set(x['fields']),set(y['fields']);m1,m2=set(x['methods']),set(y['methods'])
        overlaps.append({'cast':name,'app':old,'part':sdk_owner[name],'group':group,
          'declarations_equal':x==y,'flags_equal':x['flags']==y['flags'],
          'inheritance_equal':(x['parent'],x['interfaces'])==(y['parent'],y['interfaces']),
          'fields_only_cast':sorted(f1-f2),'fields_only_app':sorted(f2-f1),
          'field_access_differences':sorted(k for k in f1&f2 if x['fields'][k]!=y['fields'][k]),
          'methods_only_cast':sorted(m1-m2),'methods_only_app':sorted(m2-m1),
          'method_access_differences':sorted(k for k in m1&m2 if x['methods'][k]!=y['methods'][k]),
          'cast_code_units':row['code_units'],'app_code_units':app['code_units'],
          'native':any(v[0]&0x100 for v in row['methods'].values()) or any(v[0]&0x100 for v in app['methods'].values()),
          'annotations_or_static_values':any(v['annotations'] or v['static_values'] for v in (row,app)),
          'delta_overlay':old in delta,'reference_parts':[]})
    for item in overlaps:
        pair={item['cast'],item['app']}
        for part,dex in {**ds,**ext}.items():
            types={t.lstrip('[') for t in dex.types}
            found=pair&types
            if found:
                item['reference_parts'].append({'part':part,'types':sorted(found)})
    same=[x for x in overlaps if x['declarations_equal']]
    direct_collisions=sorted(set(sdk_classes)&(set(helper)|set(delta)))
    # Class name occurrences in resource contents are conservative roots. Check
    # both original and relocated full binary names in UTF-8 and UTF-16LE.
    name_to_items=collections.defaultdict(list)
    for item in overlaps:
        item['resource_name_mentions']=[]
        for d in (item['cast'],item['app']):
            for v in (d,d[1:-1],d[1:-1].replace('/','.')):name_to_items[v].append(item)
    with zipfile.ZipFile(io.BytesIO(res)) as z:
        require(z.testzip() is None,'Bad resource ZIP')
        for filename in z.namelist():
            raw=z.read(filename)
            for value,items in name_to_items.items():
                if value in filename or value.encode() in raw or value.encode('utf-16le') in raw:
                    for item in items:
                        if filename not in item['resource_name_mentions']:item['resource_name_mentions'].append(filename)
    return {'baseline_mpp_sha256':BASE,'sdk_sha256':SDK,'sdk_bytes':len(sdk),
            'dex_inventory':{p:d.inventory() for p,d in {**ds,**ext}.items()},
            'relocated_by_group':dict(sorted(relocated.items())), 'counterpart_count':len(overlaps),
            'counterparts_by_group':dict(collections.Counter(x['group'] for x in overlaps)),
            'equal_normalized_declarations':len(same),'different_normalized_declarations':len(overlaps)-len(same),
            'identical_descriptor_collisions':direct_collisions,
            'equal_declaration_pairs':[x['cast'] for x in same],
            'counterpart_inventory':overlaps,'merge_authorized':False,
            'scope':'DEX declaration/reference tables and resource names only; no stock APK, no runtime identity or executable equivalence proof; no changes to application or MPP'}

def main():
    p=argparse.ArgumentParser();p.add_argument('mpp',type=Path);p.add_argument('report',type=Path);a=p.parse_args()
    data=a.mpp.read_bytes()
    if sha(data)!=BASE:
        with zipfile.ZipFile(io.BytesIO(data)) as z:
            require(z.namelist()==['nicoid-re-v2.3.2-dev.6.mpp'],'Unexpected artifact inventory')
            data=z.read(z.namelist()[0])
    report=audit(data)
    a.report.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({k:v for k,v in report.items() if k!='counterpart_inventory'},indent=2))

if __name__=='__main__':main()
