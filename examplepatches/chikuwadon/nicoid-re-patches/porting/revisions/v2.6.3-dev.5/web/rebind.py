"""Update only Manager and desktop's exact Material asset hash and exclusive cap."""
from pathlib import Path
from zipfile import ZipFile
import hashlib, struct, sys
base,mpe,manager,out=map(lambda p:Path(p).resolve(),sys.argv[1:])
z=ZipFile(base); before=z.read('nicoid/material-slider.mpe'); after=mpe.read_bytes()
old=hashlib.sha256(before).hexdigest(); new=hashlib.sha256(after).hexdigest()
assert old=='444e06c78bac5a71b2ccb77018d62eb3b130cebf913de20fdead5c62c761f7ce' and new!=old
key='app/nicoid/patches/MaterialPilotExtension'
oldcap=885053;newcap=len(after)+1
# Match a validated constant pool entry only (not arbitrary instruction bytes).
b=bytearray(z.read(key+'.class'));assert b[:4]==bytes.fromhex('cafebabe')
n=struct.unpack_from('>H',b,8)[0];i=1;p=10; nh=nc=0
while i<n:
    k=b[p];p+=1
    if k==1:
        l=struct.unpack_from('>H',b,p)[0];p+=2
        if b[p:p+l]==old.encode():b[p:p+l]=new.encode();nh+=1
        p+=l
    elif k in (3,4,9,10,11,12,17,18):
        if k==3 and struct.unpack_from('>i',b,p)[0]==oldcap:struct.pack_into('>i',b,p,newcap);nc+=1
        p+=4
    elif k in (5,6):p+=8;i+=1
    elif k in (7,8,16,19,20):p+=2
    elif k==15:p+=3
    else:raise ValueError(k)
    i+=1
assert (nh,nc)==(1,1),(nh,nc)
f=manager/(key+'.smali');s=f.read_text();a='const v8, '+hex(oldcap)
assert s.count(old)==2 and s.count(a)==1
f.write_text(s.replace(old,new).replace(a,'const v8, '+hex(newcap)))
out.write_bytes(b)
print('Matched Manager + desktop Material hash; exclusive payload cap',newcap)
