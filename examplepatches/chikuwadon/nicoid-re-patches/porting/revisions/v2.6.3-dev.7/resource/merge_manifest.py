"""Append exactly one aapt2-compiled provider subtree to binary XML.
All old XML node chunks stay byte-identical; the original string table and
resource-map indices are retained. New indices are appended, never reordered.
"""
import struct as s
U16=lambda b,o=0:s.unpack_from('<H',b,o)[0]
U32=lambda b,o=0:s.unpack_from('<I',b,o)[0]
NO=0xffffffff
def need(c,m):
 if not c:raise ValueError(m)
def chunks(b,start=0):
 pos=start
 while pos<len(b):
  t,h,n=s.unpack_from('<HHI',b,pos);need(8<=h<=n<=len(b)-pos,'invalid XML chunk')
  yield t,b[pos:pos+n];pos+=n
 need(pos==len(b),'XML chunk alignment')
def read_len(b,at,unit):
 v=b[at] if unit==1 else U16(b,at);at+=unit;mask=1<<(8*unit-1)
 if v&mask:
  w=b[at] if unit==1 else U16(b,at);at+=unit;v=((v&~mask)<<(8*unit))+w
 return v,at
def put_len(n,unit):
 mask=1<<(8*unit-1);need(n<mask<<(8*unit),'XML string length')
 if n<mask:return n.to_bytes(unit,'little')
 return ((n>>(unit*8))|mask).to_bytes(unit,'little')+(n&((1<<(unit*8))-1)).to_bytes(unit,'little')
def stringblock(b):
 t,h,n,count,styles,flags,off,styleoff=s.unpack_from('<HHIIIIII',b)
 need(t==1 and h==28 and n==len(b) and styles==0 and styleoff==0,'unexpected styled XML pool')
 need(off>=28+count*4,'XML pool offset')
 out=[];raw=[]
 for i in range(count):
  start=off+U32(b,28+4*i)
  if flags&256:
   chars,pos=read_len(b,start,1);length,pos=read_len(b,pos,1)
   st=b[pos:pos+length].decode('utf-8');end=pos+length+1;need(b[end-1]==0,'XML UTF8 terminator')
  else:
   length,pos=read_len(b,start,2);st=b[pos:pos+length*2].decode('utf-16le');end=pos+length*2+2;need(b[end-2:end]==b'\0\0','XML UTF16 terminator')
  raw.append(b[start:end]);out.append(st)
 return out,raw,flags
def packpool(raw,flags):
 data=b''.join(raw);off=28+4*len(raw);offsets=[];p=0
 for b in raw:offsets.append(p);p+=len(b)
 pad=b'\0'*((-len(data))%4)
 # Appended strings invalidate sorted flag if originally present.
 return s.pack('<HHIIIIII',1,28,off+len(data)+len(pad),len(raw),0,flags&~1,off,0)+s.pack('<'+'I'*len(raw),*offsets)+data+pad
def parse(b):
 need(U16(b)==3 and U16(b,2)==8 and U32(b,4)==len(b),'binary XML header')
 c=list(chunks(b,8));need(c[0][0]==1,'missing XML string pool')
 ss,raw,flag=stringblock(c[0][1]);i=1;resids=[]
 if c[1][0]==0x180:
  rb=c[1][1];need(U16(rb,2)==8,'resource map header');resids=list(s.unpack_from('<'+'I'*((len(rb)-8)//4),rb,8));i+=1
 need(len(resids)<=len(ss),'resource map overflow')
 resids.extend([0]*(len(ss)-len(resids)))
 return ss,raw,flag,resids,c[i:]
def assemble(base,donor):
 ss,raw,flag,ri,nodes=parse(base);ds,_,_,di,dnodes=parse(donor)
 # Map donor text/attr ID identities, preserving original string indices.
 m={(v,ri[i]):i for i,v in reversed(list(enumerate(ss)))}
 def index(i):
  if i==NO:return NO
  key=(ds[i],di[i]);found=m.get(key)
  if found is not None:return found
  found=len(ss);m[key]=found;ss.append(key[0]);ri.append(key[1]);u=key[0].encode('utf-16le');chars=len(u)//2
  if flag&256:
   v=key[0].encode();raw.append(put_len(chars,1)+put_len(len(v),1)+v+b'\0')
  else:raw.append(put_len(chars,2)+u+b'\0\0')
  return found
 def remap(c):
  t,h,n=s.unpack_from('<HHI',c);need(h==16 and t in (0x102,0x103),'unexpected provider XML node')
  b=bytearray(c)
  def rem(off):s.pack_into('<I',b,off,index(U32(b,off)))
  rem(12);rem(16);rem(20)
  if t==0x102:
   off=16+U16(b,24);sz=U16(b,26);ct=U16(b,28);need(sz==20 and off+ct*sz==n,'attribute structure')
   for k in range(ct):
    p=off+k*sz;rem(p);rem(p+4);rem(p+8)
    if b[p+15]==3:rem(p+16)
  return bytes(b)
 level=0;selected=[];inside=False
 for t,b in dnodes:
  if t==0x102:
   name=ds[U32(b,20)]
   if name=='provider':
    need(not inside and not selected,'multiple donor providers');inside=True
   if inside:level+=1;selected.append(remap(b))
  elif t==0x103 and inside:
   selected.append(remap(b));level-=1
   if not level:inside=False
 need(selected and not inside,'invalid donor provider subtree')
 at=[i for i,(t,b) in enumerate(nodes) if t==0x103 and ss[U32(b,20)]=='application']
 need(len(at)==1,'application close ambiguous')
 # New map uses exactly the same old entries with trailing newly assigned
 # framework attr IDs; aapt2 can resolve every appended attribute.
 while ri and not ri[-1]:ri.pop()
 pool=packpool(raw,flag);rm=s.pack('<HHI',0x180,8,8+4*len(ri))+s.pack('<'+'I'*len(ri),*ri)
 body=pool+rm+b''.join(b for t,b in nodes[:at[0]])+b''.join(selected)+b''.join(b for t,b in nodes[at[0]:])
 return s.pack('<HHI',3,8,8+len(body))+body
