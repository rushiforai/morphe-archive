"""Enumerate actual class_data method definitions, not method_id references."""
from struct import unpack_from


def defined_protected(data, protected):
    def require(ok, message):
        if not ok:
            raise ValueError(message)
    def u32(p):
        require(0 <= p <= len(data)-4, 'Invalid DEX offset')
        return unpack_from('<I', data, p)[0]
    def u16(p):
        require(0 <= p <= len(data)-2, 'Invalid DEX offset')
        return unpack_from('<H', data, p)[0]
    def leb(p):
        value=0
        for shift in range(0,35,7):
            require(0 <= p < len(data), 'Truncated class data')
            b=data[p]; p+=1; value|=(b&127)<<shift
            if b<128:
                require(value<=0xffffffff, 'Invalid ULEB128')
                return value,p
        raise ValueError('Invalid ULEB128')
    require(len(data)>=112 and data[:4]==b'dex\n' and u32(32)==len(data) and u32(40)==0x12345678, 'Invalid DEX header')
    def table(h,w):
        n,p=u32(h),u32(h+4)
        require(n>0 and p>=112 and p+n*w<=len(data), 'Invalid DEX table')
        return n,p
    ns,sp=table(56,4); nt,tp=table(64,4); np,pp=table(72,12); nm,mp=table(88,8); nc,cp=table(96,32)
    strings={}; types={}; protos={}
    def string(i):
        require(i<ns, 'Invalid string id')
        if i not in strings:
            off=u32(sp+i*4); _,off=leb(off)
            end=data.find(b'\0',off); require(end>=off, 'Invalid DEX string')
            # Reviewed protected signatures are ASCII; non-ASCII names cannot match.
            strings[i]=data[off:end].decode('utf-8','replace')
        return strings[i]
    def typ(i):
        require(i<nt, 'Invalid type id')
        if i not in types: types[i]=string(u32(tp+4*i))
        return types[i]
    def proto(i):
        require(i<np, 'Invalid proto id')
        if i not in protos:
            p=pp+12*i; off=u32(p+8); count=u32(off) if off else 0
            require(not off or off+4+2*count<=len(data), 'Invalid type list')
            protos[i]='('+''.join(typ(u16(off+4+2*j)) for j in range(count))+')'+typ(u32(p+4))
        return protos[i]
    owners={s.split('->',1)[0] for s in protected}; result=set()
    for i in range(nc):
        p=cp+32*i; cls=u32(p); owner=typ(cls); off=u32(p+24)
        if owner not in owners or not off: continue
        counts=[]
        for _ in range(4): n,off=leb(off); counts.append(n)
        for _ in range(sum(counts[:2])*2): _,off=leb(off)
        for n in counts[2:]:
            idx=0
            for _ in range(n):
                delta,off=leb(off); idx+=delta; _,off=leb(off); _,off=leb(off)
                require(idx<nm, 'Invalid method id')
                p=mp+8*idx
                require(u16(p)==cls, 'Invalid method owner')
                sig=owner+'->'+string(u32(p+4))+proto(u16(p+2))
                if sig in protected:
                    require(sig not in result, 'Duplicate protected definition')
                    result.add(sig)
    return result
