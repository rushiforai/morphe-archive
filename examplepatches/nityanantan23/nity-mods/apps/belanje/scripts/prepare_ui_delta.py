#!/usr/bin/env python3
"""Create an exact-build Hermes UI delta. Requires hermes-dec==0.1.8 and the original APK."""
import argparse, ctypes, gzip, hashlib, json, re, struct, zipfile
from io import BytesIO
from pathlib import Path
from hermes_dec.parsers.hbc_file_parser import HBCReader
from hermes_dec.parsers.hbc_bytecode_parser import parse_hbc_bytecode

ROOT=Path(__file__).resolve().parents[1]
BASE_SHA='39583ecec5b86d9433aed9158f0261d17435d5d19ae8a2932a10000e5df91158'

def prepare(original, *, expected_sha=BASE_SHA, targets=None, payload_override=None):
    assert hashlib.sha256(original).hexdigest()==expected_sha, 'Unsupported original bundle'
    r=HBCReader();r.read_whole_file(BytesIO(original))
    assert r.header.version==96
    byname={inst.name:(opcode,inst) for opcode,inst in r.parser_module._opcode_to_instruction.items()}
    def emit(name,*args):
        opcode,inst=byname[name];s=inst.structure()
        for i,value in enumerate(args):setattr(s,'arg'+str(i+1),value)
        return bytes([opcode])+bytes(s)
    payload=(ROOT/'ui/nity-mods.js').read_text() if payload_override is None else payload_override
    payload=payload.encode('ascii','backslashreplace').decode()
    sources=[payload.encode('ascii'),b'__NITY_MODS_2__']
    st=128+r.header.functionCount*16
    r.file_buffer=BytesIO(original);r.file_buffer.seek(st)
    kind_start=st;r.read_string_kinds();r.read_identifier_hashes();r.read_small_string_table()
    small_end=r.file_buffer.tell();r.read_overflow_string_table();overflow_end=r.file_buffer.tell()
    storage_start=overflow_end;storage_end=storage_start+r.header.stringStorageSize
    append_kind=r.string_kinds[-1].name!='String'
    small_entries=[];overflow_entries=[];storage=bytearray()
    for i,source in enumerate(sources):
        small_entries.append(struct.pack('<I',((r.header.overflowStringCount+i)<<1)|(255<<24)))
        overflow_entries.append(struct.pack('<II',r.header.stringStorageSize+len(storage),len(source)))
        storage.extend(source)
    storage.extend(bytes(-len(storage)%4))
    insertions=([(kind_start+r.header.stringKindCount*4,struct.pack('<I',len(sources)))] if append_kind else [])+[(small_end,b''.join(small_entries)),(overflow_end,b''.join(overflow_entries)),(storage_end,bytes(storage))]
    def mapped(pos):return pos+sum(len(data) for at,data in insertions if at<=pos)
    segments=[];body=bytearray();previous=0
    for at,data in insertions:
        segments.append((0,previous,at-previous));body.extend(original[previous:at])
        segments.append((1,data));body.extend(data);previous=at
    segments.append((0,previous,len(original)-20-previous));body.extend(original[previous:-20])
    writes=[]
    def write(at,data):body[at:at+len(data)]=data;writes.append((at,bytes(data)))
    def edit(fid,insert_at=None,kind=None,hook_at=None,hook_register=None):
        header=r.function_headers[fid]
        assert not header.hasDebugInfo
        parsed=list(parse_hbc_bytecode(header,r))
        assert not any('Switch' in i.inst.name for i in parsed)
        extra={}
        if kind is not None:
            assert any(i.inst.name in ('Call2','Call3','Call4') or i.inst.name in ('Call','CallLong') and i.arg3>=2 for i in parsed), 'Injected call requires existing outgoing argument space'
        if insert_at is not None:extra[insert_at]=bytes.fromhex('7309cf523f0509ee')
        if kind is not None:
            for ins in parsed:
                if (hook_at is None and ins.inst.name=='Ret') or ins.original_pos==hook_at:
                    target_register=ins.arg1 if hook_register is None else hook_register
                    a=0;b=1;c=2;d=3
                    init=emit('TryGetById',d,a,header.highestReadCacheIndex+1,r.strings.index('eval'))+\
                        emit('LoadConstStringLongIndex',c,r.header.stringCount)+emit('Call2',b,d,a,c)
                    jump_size=byname['JmpTrue'][1].binary_size
                    extra[ins.original_pos]=emit('GetGlobalObject',a)+\
                        emit('LoadConstStringLongIndex',c,r.header.stringCount+1)+emit('GetByVal',b,a,c)+\
                        emit('JmpTrue',jump_size+len(init),b)+init+\
                        emit('GetById',b,b,header.highestReadCacheIndex+2,r.strings.index(kind))+\
                        emit('Call2',target_register+4,b,a,target_register+4)
        current=[i.inst.name for i in parsed]
        def positions():
            mapping={};at=0
            for ins,name in zip(parsed,current):
                mapping[ins.original_pos]=at
                at+=len(extra.get(ins.original_pos,b''))+byname[name][1].binary_size
            mapping[header.bytecodeSizeInBytes]=at
            return mapping
        for _ in range(20):
            pos=positions();changed=False
            for n,ins in enumerate(parsed):
                match=re.search(r'<Addr(8|32):',repr(ins))
                if not match:continue
                delta=pos[ins.original_pos+ins.arg1]-(pos[ins.original_pos]+len(extra.get(ins.original_pos,b'')))
                if match[1]=='8' and not current[n].endswith('Long') and not -128<=delta<=127:
                    assert ins.inst.name+'Long' in byname,ins.inst.name
                    current[n]=ins.inst.name+'Long';changed=True
            if not changed:break
        else:raise AssertionError('Branch layout did not stabilize')
        result=bytearray();pos=positions()
        for ins,name in zip(parsed,current):
            result.extend(extra.get(ins.original_pos,b''))
            args=[getattr(ins,'arg'+str(i)) for i in range(1,7) if hasattr(ins,'arg'+str(i))]
            # Add locals at the beginning, keeping outgoing call arguments at
            # the end of the expanded frame. The final six slots are VM metadata.
            if kind is not None:
                for index,operand in enumerate(ins.inst.operands):
                    if operand.operand_type.name.startswith('Reg'):
                        args[index]+=4
            if re.search(r'<Addr(8|32):',repr(ins)):
                args[0]=pos[ins.original_pos+ins.arg1]-len(result)
            result.extend(emit(name,*args))
        return bytes(result),pos,4 if kind is not None else 0
    modified={}
    default_targets=targets is None
    if default_targets:targets=[(59587,'more'),(64292,'reminder'),(51436,'bill'),(25831,'premium',0x146,11),(30845,'limit')]
    for target in targets:
        fid,kind=target[:2]
        modified[fid]=edit(fid,kind=kind,**(dict(hook_at=target[2],hook_register=target[3]) if len(target)==4 else {}))
    if default_targets:modified[64298]=edit(64298,insert_at=198)
    append=bytearray();new_locations={}
    append_start=len(body)
    for fid,(code,positions,frames) in modified.items():
        append.extend(bytes(-(append_start+len(append))%4))
        new_offset=append_start+len(append);append.extend(code)
        info=None
        if r.function_headers[fid].hasExceptionHandler:
            append.extend(bytes(-(append_start+len(append))%4));info=append_start+len(append)
            handlers=r.function_id_to_exc_handlers[fid];append.extend(struct.pack('<I',len(handlers)))
            for e in handlers:append.extend(struct.pack('<III',positions[e.start],positions[e.end],positions[e.target]))
        new_locations[fid]=(new_offset,len(code),info,frames)
    append.extend(bytes(20))
    segments.append((1,bytes(append)));body.extend(append)
    small_type=r.get_small_func_header_reader();large_type=r.get_large_func_header_reader()
    for fid in range(r.header.functionCount):
        at=128+fid*16;small=small_type.from_buffer_copy(original[at:at+16])
        is_large=bool(small.overflowed)
        old_large=(small.infoOffset<<16)|small.offset if is_large else None
        full=large_type.from_buffer_copy(bytes(r.function_headers[fid])) if is_large else small
        full.offset=mapped(full.offset)
        if full.infoOffset:full.infoOffset=mapped(full.infoOffset)
        if fid in new_locations:
            location,size,info,frames=new_locations[fid]
            full.offset=location;full.bytecodeSizeInBytes=size;full.frameSize+=frames
            if frames:full.highestReadCacheIndex+=2
            if info is not None:full.infoOffset=info
            assert full.frameSize<128 and full.bytecodeSizeInBytes<32768
        if is_large:
            write(mapped(old_large),bytes(full))
            pointer=mapped(old_large);small.offset=pointer&0xffff;small.infoOffset=pointer>>16
        write(at,bytes(small))
    head=r.get_header_reader(96).from_buffer_copy(bytes(r.header))
    head.fileLength=len(body);head.stringCount+=len(sources);head.overflowStringCount+=len(sources)
    head.stringStorageSize+=len(storage);head.debugInfoOffset=mapped(head.debugInfoOffset)
    if append_kind:head.stringKindCount+=1
    write(0,bytes(head))
    lastkind=kind_start+(r.header.stringKindCount-1)*4
    count=struct.unpack_from('<I',original,lastkind)[0]
    if not append_kind:
        assert count>>31==0
        write(lastkind,struct.pack('<I',count+len(sources)))
    write(len(body)-20,hashlib.sha1(body[:-20]).digest())
    target=bytes(body)
    # Delta stores original-file copy spans, custom insertions, and changed metadata.
    delta=bytearray(b'NITYD2\0\0'+hashlib.sha256(original).digest()+hashlib.sha256(target).digest())
    delta.extend(struct.pack('>II',len(target),len(segments)))
    for segment in segments:
        delta.append(segment[0])
        if segment[0]==0:delta.extend(struct.pack('>II',segment[1],segment[2]))
        else:delta.extend(struct.pack('>I',len(segment[1]))+segment[1])
    delta.extend(struct.pack('>I',len(writes)))
    for at,data in writes:delta.extend(struct.pack('>II',at,len(data))+data)
    return target,gzip.compress(bytes(delta),mtime=0),list(modified)

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('apk',type=Path);p.add_argument('--patched-bundle',type=Path);args=p.parse_args()
    with zipfile.ZipFile(args.apk) as z:original=z.read('assets/index.android.bundle')
    target,delta,modified=prepare(original)
    output=ROOT/'patches/src/main/resources/belanje/nity-ui.delta.gz';output.write_bytes(delta)
    (output.parent/'nity-ui.manifest.json').write_text(json.dumps({
        'uiSha256':hashlib.sha256((ROOT/'ui/nity-mods.js').read_bytes()).hexdigest(),
        'deltaSha256':hashlib.sha256(delta).hexdigest(),
        'targetSha256':hashlib.sha256(target).hexdigest(),
        'changedFunctions':modified,
    },indent=2)+'\n')
    if args.patched_bundle:args.patched_bundle.write_bytes(target)
    print(json.dumps({'deltaBytes':len(delta),'bundleBytes':len(target),'changedFunctions':modified,'sha256':hashlib.sha256(target).hexdigest()}))
if __name__=='__main__':main()
