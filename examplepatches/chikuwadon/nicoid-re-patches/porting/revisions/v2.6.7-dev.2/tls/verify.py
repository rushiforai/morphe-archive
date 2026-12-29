"""Fail closed if this research-only TLS revision changes the approved policy.

The exact tested dev.1 material DEX contains all TLS, WebView routing, and
credential owners. Exact equality preserves those owners, including the
cancel-first callback and the dev.1 opt-in read-only system CA diagnostics.
Exact resource archive equality also preserves every manifest, trust config,
qualifier, resource ID and certificate byte on all Android versions.
"""
from hashlib import sha256
from io import BytesIO
from pathlib import Path
import sys
from zipfile import ZipFile

# Approved compressed MPP and independently reproduced raw MPP, respectively.
PARENTS={
    '9b8d708429ae87dd4d43778995b367ad0e76e8f803328042bdd14e11c18f25dd',
    '7b26951cd43520a5e3b02950127e5868842675fd6735a3619634d6ba6f49e145',
}
MEMBERS={
    'nicoid/material-slider.mpe': '063019d6a7fe94ef56030ca37c568d2fa9a4c61ac9b9fe73b791697f473e3c80',
    'nicoid/material-stable.mpe': '26339d4a040e49b547708d63956ffdbdac09889c1c6beda4e1dd345c8d028766',
    'nicoid/resources.zip': '3b4d0b821f8a92e11cc6fefbc70d74e73006e351f8a1e7b850ceab6d7beac14d',
}
RESOURCES={
    'AndroidManifest.xml': '7ab4de0a0fd61f4b675ada39cacc67d8046272827e49922a7cf19d9f9eed5848',
    'resources.arsc': '778dfc14fd04253aeb1f0afb432bc5dca8a6884ef274c275b6ebf2b8b55718c9',
    'res/xml/network_security_config.xml': '5324375f6cfebe5ea1cab0bccc896164e76879c03b8b474ee1019d9c38b3f2f6',
}


def need(ok, message):
    if not ok:
        raise ValueError(message)


def digest(data):
    return sha256(data).hexdigest()


def verify(base, candidate, cache):
    need(base != candidate and not candidate.is_relative_to(cache),
         'keep private MPP out of public input cache; use distinct files')
    need(digest(base.read_bytes()) in PARENTS, 'unverified dev.1 parent')
    with ZipFile(base) as old, ZipFile(candidate) as new:
        for z in (old,new):
            names=z.namelist()
            need(len(names)==len(set(names)), 'duplicate MPP entry')
        for name, expected in MEMBERS.items():
            before, after=old.read(name),new.read(name)
            need(digest(before)==expected, 'unverified parent owner '+name)
            need(before==after, 'TLS/resource policy changed without approval: '+name)
        for z in (old,new):
            with ZipFile(BytesIO(z.read('nicoid/resources.zip'))) as resources:
                names=resources.namelist()
                need([n for n in names if 'network_security_config' in n.lower()]
                     ==['res/xml/network_security_config.xml'], 'unexpected NSC qualifier')
                for name,expected in RESOURCES.items():
                    need(digest(resources.read(name))==expected, 'resource policy changed: '+name)
    print('PASS exact approved dev.1 WebView TLS/credential owner DEXs and all resources; no CA or trust policy change')


if __name__=='__main__':
    if len(sys.argv)!=4:
        raise SystemExit('usage: verify.py BASE CANDIDATE CACHE')
    verify(*(Path(arg).resolve() for arg in sys.argv[1:]))
