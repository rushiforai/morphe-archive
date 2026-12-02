from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
from hashlib import file_digest
from sys import argv
payload,host,out=map(Path,argv[1:4])
version=argv[4]
manifest='\r\n'.join(['Manifest-Version: 1.0','Name: nicoid Re Patches','Description: nicoid Re 6.49 modernization patches',
    f'Version: {version}','Timestamp: 1795499743411','Source: https://github.com/chikuwadon/nicoid-re-patches',
    'Author: chikuwadon','Contact: na','Website: na','License: GPLv3','Patcher-Version: 2.5.0','',''])
entries={'META-INF/MANIFEST.MF':manifest.encode(),'classes.dex':(host/'d8/classes.dex').read_bytes()}
for root in (payload,host/'classes'):
    for file in sorted(root.rglob('*')):
        if file.is_file():
            key=file.relative_to(root).as_posix()
            if key in entries: raise ValueError(key)
            entries[key]=file.read_bytes()
with ZipFile(out,'x') as z:
    for key in sorted(entries,key=lambda n:(n!='META-INF/MANIFEST.MF',n)):
        info=ZipInfo(key,(2026,11,27,0,0,0)); info.compress_type=ZIP_DEFLATED; info.external_attr=0o100644<<16
        z.writestr(info,entries[key],compresslevel=9)
with ZipFile(out) as z: assert z.testzip() is None
with out.open('rb') as stream: print(file_digest(stream,'sha256').hexdigest(),out.stat().st_size)
