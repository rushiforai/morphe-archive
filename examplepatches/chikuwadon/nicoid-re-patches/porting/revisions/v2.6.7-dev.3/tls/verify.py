"""Verify actual integrated resource bytes and public chain regression offline."""
from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
import base64
import hashlib
import json
import subprocess
import tempfile
import sys
import time
import change

PARENTS={
    'e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063',
    '36064ea892be53325199eddbde4d0bbd07e93f8f4c72d303279c4c68f73e2aaf',
    '312829e2d389ed743b0e57ca60c976f5895b2990107a2674f078e5d9e2c2086e',
}
# These are independently approved dev.2 DEXs containing the complete TLS,
# WebView routing and credential owners and cancel-first SSL refusal helper.
MEMBERS={
    'nicoid/material-slider.mpe':'063019d6a7fe94ef56030ca37c568d2fa9a4c61ac9b9fe73b791697f473e3c80',
    'nicoid/material-stable.mpe':'26339d4a040e49b547708d63956ffdbdac09889c1c6beda4e1dd345c8d028766',
}
FIXTURES={
    'leaf':'4a17711e99bc0b2491ea60557e4d9cf9c96ed1f9c05f0bdc851a54ac7bd84c41',
    'intermediate':'b59410f367b986e98e53a9789a6580553a74be515211d9f6ecb6e8a11e83aeaa',
    'cross':'a63c1398b5f8dd2d432fbe4c2c19142bea6d5d0221fae794718ae7597acca96d',
    'r3':'cbb522d7b7f127ad6a0113865bdf1cd4102e7d0759af635a7cf4720dc963c53b',
}


def pem(der):
    b=base64.b64encode(der).decode('ascii')
    return ('-----BEGIN CERTIFICATE-----\n'+'\n'.join(b[i:i+64] for i in range(0,len(b),64))+'\n-----END CERTIFICATE-----\n').encode()


def run_openssl(*args):
    return subprocess.run(['openssl',*map(str,args)],capture_output=True,timeout=20,check=False)


def verify_chain(root):
    rows=json.loads((change.HERE/'public-chain-fixtures.json').read_text(encoding='utf-8'))
    change.need(set(rows)==set(FIXTURES),'unexpected chain fixture inventory')
    with tempfile.TemporaryDirectory(prefix='tls-path-') as tmp:
        w=Path(tmp);files={}
        for name,pin in FIXTURES.items():
            b=base64.b64decode(rows[name]['der_base64'],validate=True)
            change.need(rows[name]['sha256']==pin==change.sha(b),'unverified public chain fixture '+name)
            files[name]=w/(name+'.pem');files[name].write_bytes(pem(b))
        files['r46']=w/'r46.pem';files['r46'].write_bytes(pem(root))
        cross_chain=w/'cross-chain.pem';cross_chain.write_bytes(files['intermediate'].read_bytes()+files['cross'].read_bytes())
        t=1798456579  # independently observed 2026-12-28T11:16:19Z, not current time
        count=0
        def checked(args,ok):
            nonlocal count
            result=run_openssl(*args)
            change.need((result.returncode==0)==ok,'unexpected certificate verification result: '+str(args[:2]))
            count+=1
        def check(anchor,untrusted,leaf,host='blog.nicovideo.jp',now=t,ok=True):
            args=['verify','-no-CApath','-no-CAstore','-CAfile',anchor,'-attime',now,'-purpose','sslserver','-verify_hostname',host]
            if untrusted is not None:args+=['-untrusted',untrusted]
            checked([*args,leaf],ok)
        # Public root self signature and cross signer authenticity, using
        # explicit anchors (no ambient trust). The actual AOSP full inventory
        # test was done separately; R3-only illustrates the missing-root path.
        checked(['verify','-no-CApath','-no-CAstore','-check_ss_sig','-CAfile',files['r46'],'-attime',t,files['r46']],True)
        checked(['verify','-no-CApath','-no-CAstore','-CAfile',files['r3'],'-attime',t,files['cross']],True)
        check(files['r3'],files['intermediate'],files['leaf'],ok=False)
        check(files['r46'],files['intermediate'],files['leaf'])
        check(files['r3'],cross_chain,files['leaf'])
        for anchor,chain in ((files['r46'],files['intermediate']),(files['r3'],cross_chain)):
            check(anchor,chain,files['leaf'],host='example.org',ok=False)
            check(anchor,chain,files['leaf'],now=1830300000,ok=False)
        # Even a self-signed leaf with the intended exact SAN must not pass.
        rogue=w/'rogue.pem';key=w/'rogue.key'
        checked(['req','-new','-x509','-newkey','ec','-pkeyopt','ec_paramgen_curve:P-256',
                 '-nodes','-days','1','-subj','/CN=blog.nicovideo.jp','-addext',
                 'subjectAltName=DNS:blog.nicovideo.jp','-addext','basicConstraints=critical,CA:FALSE',
                 '-keyout',key,'-out',rogue],True)
        check(files['r46'],None,rogue,now=int(time.time()),ok=False)
        # Cryptographic SPKI identity cross check, independent of subject string.
        r46_key=run_openssl('x509','-in',files['r46'],'-pubkey','-noout')
        cross_key=run_openssl('x509','-in',files['cross'],'-pubkey','-noout')
        change.need(r46_key.returncode==cross_key.returncode==0 and r46_key.stdout==cross_key.stdout,
                    'cross certificate key mismatch')
        count+=1
        print(f'TLS public chain {count} expected certificate/path outcomes; no device CT or TLS result claimed')


def verify(base,candidate,cache):
    base,candidate,cache=(Path(x).resolve() for x in (base,candidate,cache))
    change.need(base!=candidate and not candidate.is_relative_to(cache),'unsafe private output placement')
    change.need(change.sha(base.read_bytes()) in PARENTS,'unverified public/approved input')
    with ZipFile(base) as old,ZipFile(candidate) as new:
        for z in (old,new):change.need(len(z.infolist())==len(set(z.namelist())),'duplicate MPP entry')
        for n,h in MEMBERS.items():change.need(change.sha(new.read(n))==h,'TLS/credential/navigation DEX drift '+n)
        orig,res=old.read(change.MEMBER),new.read(change.MEMBER)
        change.need(change.sha(res)==change.NEW,'unreviewed resource output')
        change.verify_archive(orig,res)
        with ZipFile(BytesIO(res)) as z:
            root=z.read(change.CERT)
            change.need(change.sha(z.read('AndroidManifest.xml'))=='7ab4de0a0fd61f4b675ada39cacc67d8046272827e49922a7cf19d9f9eed5848',
                        'manifest trust or app policy drift')
            change.need(z.read(change.DEFAULT)==z.read(change.V34),'modern/default NSC bytes changed')
    verify_chain(root)
    print('PASS exact manifest, all old resource bytes/streams, legacy-only NSC, official root and all prior TLS/credential owners')


if __name__=='__main__':
    if len(sys.argv)!=4:raise SystemExit('usage: verify.py BASE CANDIDATE CACHE')
    verify(*sys.argv[1:])
