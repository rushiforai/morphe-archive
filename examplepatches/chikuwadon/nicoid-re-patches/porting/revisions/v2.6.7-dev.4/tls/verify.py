"""Verify the actual dev.4 MPP: scoped trust only, no policy/credential DEX drift."""
from pathlib import Path
from io import BytesIO
from zipfile import ZipFile
import subprocess
import tempfile
import sys
import change

PUBLIC='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
# Exact previously approved TLS, WebView, route and credential owners.
MEMBERS={
    'nicoid/material-slider.mpe':'063019d6a7fe94ef56030ca37c568d2fa9a4c61ac9b9fe73b791697f473e3c80',
    'nicoid/material-stable.mpe':'26339d4a040e49b547708d63956ffdbdac09889c1c6beda4e1dd345c8d028766',
}


def verify(base,candidate,cache):
    base,candidate,cache=(Path(x).resolve() for x in (base,candidate,cache))
    change.need(base!=candidate and not candidate.is_relative_to(cache),'unsafe private output placement')
    change.need(change.sha(base.read_bytes())==PUBLIC,'unverified public input')
    with ZipFile(base) as old,ZipFile(candidate) as new:
        for z in (old,new):change.need(len(z.infolist())==len(set(z.namelist())),'duplicate MPP entry')
        for n,h in MEMBERS.items():change.need(change.sha(new.read(n))==h,'TLS/credential/navigation owner drift '+n)
        orig,res=old.read(change.MEMBER),new.read(change.MEMBER)
        change.verify_archive(orig,res)
        with ZipFile(BytesIO(res)) as z:
            root=z.read(change.prior.CERT)
            change.need(change.sha(z.read('AndroidManifest.xml'))=='7ab4de0a0fd61f4b675ada39cacc67d8046272827e49922a7cf19d9f9eed5848',
                        'manifest trust or app policy drift')
            change.need(z.read(change.prior.DEFAULT)==z.read(change.prior.V34),'modern/default NSC bytes changed')
    # Reuse the prior actual public chain fixture and all 12 cryptographic
    # assertions without duplicating fixture certificates or injecting any CA.
    with tempfile.TemporaryDirectory(prefix='tls-chain-') as tmp:
        cert=Path(tmp)/'r46.der';cert.write_bytes(root)
        code=('import sys,pathlib;sys.path.insert(0,sys.argv[1]);'
              'import verify;verify.verify_chain(pathlib.Path(sys.argv[2]).read_bytes())')
        subprocess.run([sys.executable,'-I','-B','-c',code,str(change.PREV),str(cert)],check=True,timeout=60)
    print('PASS exact legacy-only Niconico DNS scope resource archive, old manifest, untouched TLS/navigation/credential owners; modern NSC unchanged')


if __name__=='__main__':
    if len(sys.argv)!=4:raise SystemExit('usage: verify.py PUBLIC CANDIDATE CACHE')
    verify(*sys.argv[1:])
