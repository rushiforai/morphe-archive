"""Use Android binary XML directly from applied APK; no resource name guesses."""
from argparse import ArgumentParser
from zipfile import ZipFile
import struct

def elements(b):
    h=lambda p:struct.unpack_from('<H',b,p)[0]
    u=lambda p:struct.unpack_from('<I',b,p)[0]
    assert h(0)==3 and u(4)==len(b)
    p=h(2);s=[];stack=[];out=[]
    while p<len(b):
        typ,hs,n=h(p),h(p+2),u(p+4);q=p+hs
        assert hs>=8 and n>=hs and p+n<=len(b)
        if typ==1:
            count,_,flags,start,_=struct.unpack_from('<5I',b,p+8)
            for k in range(count):
                a=p+start+u(q+k*4)
                if flags&256:
                    def l(x):return (((b[x]&127)<<8)|b[x+1],x+2) if b[x]&128 else (b[x],x+1)
                    _,a=l(a);m,a=l(a);s.append(b[a:a+m].decode('utf-8'))
                else:
                    m=h(a);a+=2;s.append(b[a:a+m*2].decode('utf-16le'))
        elif typ==0x102:
            _,name,off,asz,num=struct.unpack_from('<IIHHH',b,q)
            a={}
            for k in range(num):
                _,key,raw,_,_,code,val=struct.unpack_from('<IIIHBBI',b,q+off+k*asz)
                a[s[key]]=s[raw] if raw!=0xffffffff else s[val] if code==3 else val
            node=(s[name],a,stack[-1] if stack else None)
            stack.append(len(out));out.append(node)
        elif typ==0x103:
            assert stack;stack.pop()
        p+=n
    assert not stack
    return out

def check(file, ref=None):
    paths=('res/layout/video_list_item.xml','res/layout/video_list_item_hd.xml')
    with ZipFile(file) as z:
        for name in paths:
            data=z.read(name)
            if ref:
                with ZipFile(ref) as old: assert data==old.read(name),(name,"native layout changed")
            nodes=elements(data)
            ids={a['id']:(i,a,parent) for i,(_,a,parent) in enumerate(nodes) if type(a.get('id')) is int}
            art,attrs,parent=ids[0x7f0800cd]
            assert attrs['layout_width']==0x7c01 and attrs['layout_height']==0x4601,'thumbnail !=124x70dp'
            assert ids[0x7f0801b2][2]==art
            time,t,container=ids[0x7f0800df]
            assert container==art and t['layout_alignParentRight']!=0 and t['layout_alignParentBottom']!=0
            rank,r,container=ids[0x7f080165]
            assert container!=art and nodes[container][1]['id']==0x7f080167 and nodes[nodes[container][2]][1]['id']==0x7f0800d0
            print(name,'124×70dp thumbnail, right-bottom time, rank in separate metadata column')
        app=next(a for n,a,_ in elements(z.read('AndroidManifest.xml')) if n=='application')
        print('supportsRtl attribute:',app.get('supportsRtl','absent (default false)'))
if __name__=='__main__':
    ap=ArgumentParser();ap.add_argument('apk');ap.add_argument('--baseline-apk')
    a=ap.parse_args();check(a.apk,a.baseline_apk)
