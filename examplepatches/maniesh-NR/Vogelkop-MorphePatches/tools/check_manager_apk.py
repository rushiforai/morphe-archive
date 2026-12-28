"""Offline check of Android share filters. No app execution or signature verification."""
import argparse
import io
import struct
import zipfile
from xml.etree import ElementTree as ET

def decode(buf):
    def u32(i):
        return struct.unpack_from('<I', buf, i)[0]
    def u16(i):
        return struct.unpack_from('<H', buf, i)[0]
    def string(p, utf8):
        def length(pos, short):
            high = 128 if short else 32768
            read = (lambda i: buf[i]) if short else u16
            step = 1 if short else 2
            n = read(pos)
            pos += step
            if n & high:
                n = (n-high)*(high*2)+read(pos)
                pos += step
            return n, pos
        count, p = length(p, utf8)
        if utf8:
            count, p = length(p, True)
            return buf[p:p+count].decode('utf8', errors='replace')
        return buf[p:p+2*count].decode('utf-16-le', errors='replace')
    if u16(0) != 3 or u32(4) != len(buf):
        raise ValueError('Expected binary Android XML')
    pool = []
    pos = u16(2)
    stack = [ET.Element('root')]
    while pos < len(buf):
        kind, header, size = struct.unpack_from('<HHI', buf, pos)
        if not 8 <= header <= size <= len(buf)-pos:
            raise ValueError('Bad chunk')
        if kind == 1:
            if header < 28 or header + 4*u32(pos+8) > size:
                raise ValueError('Bad string pool header')
            base = pos + u32(pos+20)
            utf8 = bool(u32(pos+16) & 256)
            if u32(pos+8) > size//4:
                raise ValueError('Bad pool')
            pool = [string(base+u32(pos+header+4*i), utf8) for i in range(u32(pos+8))]
        elif kind == 258:
            ext = pos + header
            node = ET.SubElement(stack[-1], pool[u32(ext+4)])
            stack.append(node)
            start, stride, count = struct.unpack_from('<HHH',buf,ext+8)
            if stride < 20 or header+start+stride*count > size:
                raise ValueError('Bad attributes')
            for i in range(count):
                off = ext+start+i*stride
                ns, key, raw, _, _, typ, val = struct.unpack_from('<IIIHBBI',buf,off)
                if ns != 0xffffffff and pool[ns] != 'http://schemas.android.com/apk/res/android':
                    continue
                value = pool[val] if typ == 3 else str(bool(val)).lower() if typ == 18 else str(val)
                node.set(pool[key], value)
        elif kind == 259:
            if len(stack)<2 or stack.pop().tag != pool[u32(pos+header+4)]:
                raise ValueError('Bad closing element')
        pos += size
    if len(stack)!=1 or len(stack[0])!=1:
        raise ValueError('Incomplete manifest')
    return stack[0][0]

def targets(root):
    app = root.find('application')
    if app is None or app.get('enabled','true') != 'true':
        return
    for node in app:
        if node.tag not in ('activity','activity-alias') or node.get('exported')!='true':
            continue
        if node.get('enabled','true')!='true' or node.get('permission',app.get('permission')):
            continue
        for rule in node.findall('intent-filter'):
            names = lambda tag: {e.get('name') for e in rule.findall(tag)}
            if 'android.intent.action.SEND' not in names('action'):
                continue
            if 'android.intent.category.DEFAULT' not in names('category'):
                continue
            data = rule.findall('data')
            if any(d.get('scheme') for d in data):
                continue
            for d in data:
                if d.get('mimeType') in ('text/plain','text/*','*/*'):
                    yield node.get('name'), d.get('mimeType'), node.get('targetActivity',node.get('name'))

def manifest(z):
    if z.getinfo('AndroidManifest.xml').file_size > 8*1024**2:
        raise ValueError('Manifest too large')
    return decode(z.read('AndroidManifest.xml'))

def inspect(path):
    with zipfile.ZipFile(path) as z:
        if 'base.apk' not in z.namelist():
            return manifest(z)
        roots = []
        for name in sorted(z.namelist()):
            if not name.endswith('.apk'):
                continue
            if z.getinfo(name).file_size > 256*1024**2:
                raise ValueError('APK too large')
            with zipfile.ZipFile(io.BytesIO(z.read(name))) as split:
                roots.append(manifest(split))
        base = roots[0]
        if base.get('split') or len({r.get('split') for r in roots}) != len(roots):
            raise ValueError('Unexpected base or duplicate split')
        if any((r.get('package'),r.get('versionCode')) != (base.get('package'),base.get('versionCode')) for r in roots):
            raise ValueError('Mixed packages or versions')
        print('Consistent package and version across',len(roots),'APKs')
        return base

if __name__=='__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('path')
    args = parser.parse_args()
    root = inspect(args.path)
    print(root.get('package'), root.get('versionName'), root.get('versionCode'))
    if root.get('package') not in ('idm.internet.download.manager', 'com.dv.adm'):
        raise SystemExit('Not a configured manager')
    matches = list(targets(root))
    if not matches:
        raise SystemExit('No matching static filter found. Check device resolution.')
    for name, mime, target in matches:
        print('ACTION_SEND candidate:',name,mime,'->',target)
