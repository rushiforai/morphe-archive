"""Generalize the reviewed legacy R46 scope to the Niconico DNS family only.

Reuse the immutable dev.3 source editor, official CA lock, ARSC and archive
verification rather than copying build tooling or a private MPP. Only legacy
compiled XML policy changes relative to dev.3. Current build starts at v2.6.6.
"""
from pathlib import Path
from zipfile import ZipFile
from io import BytesIO
import importlib.util
import json
import os
import subprocess
import sys
import time

HERE=Path(__file__).resolve().parent
PREV=HERE.parents[1]/'v2.6.7-dev.3'/'tls'
spec=importlib.util.spec_from_file_location('tls3_build_shared',PREV/'change.py')
prior=importlib.util.module_from_spec(spec);spec.loader.exec_module(prior)
MEMBER=prior.MEMBER
OLD=prior.OLD
NEW_XML='fca199a95970db87dd7db63ed90bc37b112cdccd644d7a63b48d42ce7b62f558'
NEW='652e88cd1960c1bae52c1cfb0781d2af466ee56625ac3052360f03e04683b887'
# This isolated module instance changes only the expected XML digest. The
# historical dev.3 file and its root/resource/ZIP safety checks remain intact.
prior.NEW_XML=NEW_XML
prior.NEW=NEW
need,sha,ensure_jar=prior.need,prior.sha,prior.ensure_jar
DOMAIN='nicovideo.jp'
GADGET='api.gadget.nicovideo.jp'
BLOG='blog.nicovideo.jp'


def expected_xml(old,new):
    def attr(name,typ,value):return {'name':name,'id':0,'data_type':typ,'data':value}
    def el(name,attrs=None,nodes=None):
        o={'node_type':'element','name':name,'line':0}
        if attrs:o['attributes']=attrs
        if nodes:o['nodes']=nodes
        return o
    def dom(h,children):
        return el('domain',[attr('includeSubdomains','BOOLEAN',children)],
                  [{'node_type':'text','line':0,'value':h}])
    want=json.loads(json.dumps(old));root=want['nodes'][0];old_group=root['nodes'][0]
    old_hosts=[x['nodes'][0]['value'] for x in old_group['nodes']]
    need(len(old_hosts)==12 and all(x['attributes']==[attr('includeSubdomains','BOOLEAN',True)] for x in old_group['nodes']),
         'unreviewed old host rules')
    old_group['nodes']=[x for x in old_group['nodes'] if x['nodes'][0]['value'] not in (DOMAIN,GADGET)]
    need(len(old_group['nodes'])==10,'unreviewed old app scope')
    root['nodes'].append(el('domain-config',[attr('cleartextTrafficPermitted','BOOLEAN',True)],[
        dom(DOMAIN,True),dom(GADGET,True),
        el('trust-anchors',nodes=[
            el('certificates',[attr('overridePins','BOOLEAN',False),attr('src','STRING','system')]),
            el('certificates',[attr('overridePins','BOOLEAN',False),attr('src','REFERENCE',0x7f0e0001)])]),
        el('domain-config',[attr('cleartextTrafficPermitted','BOOLEAN',False)],[dom(BLOG,False)])]))
    need(want==new,'compiled XML violated approved domain/cleartext/trust scope')

    # Reproduce the AOSP exact / longest-subdomain selector for the actual
    # decoder output, not a guessed hand-written XML; include inherited values.
    def flatten(doc):
        rules={}
        def attrs(e):return {a['name']:a['data'] for a in e.get('attributes',[])}
        def parse(group,clear=False,anchors=('system',)):
            clear=attrs(group).get('cleartextTrafficPermitted',clear)
            group_nodes=group.get('nodes',[])
            for node in group_nodes:
                if node.get('name')=='trust-anchors':
                    entries=[attrs(c) for c in node['nodes']]
                    need(all(e.get('overridePins')==False for e in entries),'pin override')
                    anchors=tuple('R46' if e['src']==0x7f0e0001 else e['src'] for e in entries)
            for node in group_nodes:
                if node.get('name')=='domain':
                    host=node['nodes'][0]['value'];need(host not in rules,'duplicate domain')
                    rules[host]=(attrs(node)['includeSubdomains'],clear,anchors)
                elif node.get('name')=='domain-config':parse(node,clear,anchors)
        for g in doc['nodes'][0]['nodes']:parse(g)
        return rules
    prev_rules,next_rules=flatten(old),flatten(new)
    def get(rules,h):
        h=h.lower().removesuffix('.')
        if h in rules:return rules[h][1:]
        hits=[name for name,(sub,_,_) in rules.items() if sub and h.endswith('.'+name)]
        return rules[max(hits,key=len)][1:] if hits else (False,('system',))
    hosts=set(old_hosts+['x.'+h for h in old_hosts]+[
        BLOG,'x.'+BLOG,'BLOG.NICOVIDEO.JP.','NICOVIDEO.JP.',DOMAIN,GADGET,
        'koken.nicovideo.jp','inform.nicovideo.jp','sp.live.nicovideo.jp','sp.ch.nicovideo.jp',
        'creator-support.nicovideo.jp','nicoad.nicovideo.jp','emotion.nicovideo.jp','gift.nicovideo.jp',
        'account.nicovideo.jp','evilnicovideo.jp','nicovideo.jp.evil.org','blog.nicovideo.jp.evil.org',
        'nicovideo.jp.example','evil.com','www.nicovideo.jp.evil','nico.ms.evil.org','badnicovideo.jp'])
    count=0
    for api in range(24,38):
        for h in sorted(hosts):
            legacy=26<=api<=33;norm=h.lower().removesuffix('.')
            in_domain=norm==DOMAIN or norm.endswith('.'+DOMAIN)
            old_policy=get(prev_rules,h)
            actual=get(next_rules if legacy else prev_rules,h)
            expected=(False if legacy and norm==BLOG else old_policy[0],
                      ('system','R46') if legacy and in_domain else old_policy[1])
            need(actual==expected,'unexpected effective policy API'+str(api)+' '+h)
            count+=1
    print(f'TLS host/API policy {count} cases; exact legacy blog cleartext denial, no other changes',flush=True)


def verify_archive(old,new):
    need(sha(new)==NEW,'unreviewed broad TLS resource member')
    prior.verify_archive(old,new)


def generate(old,cache,work,run):
    need(sha(old)==OLD,'unreviewed public resource member')
    work=Path(work)/'tls-resources';work.mkdir()
    with ZipFile(BytesIO(old)) as z:
        (work/'old.arsc').write_bytes(z.read(prior.TABLE));(work/'old.xml').write_bytes(z.read(prior.DEFAULT))
    jar=prior.ensure_jar(cache);classes=work/'classes';classes.mkdir()
    run('java','-jar',Path(cache)/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',jar,
        '-d',classes,PREV/'ResourceTool.java',HERE/'BroadTlsConfig.java')
    cp=os.pathsep.join((str(classes),str(jar)))
    args=[work/'old.arsc',work/'old.xml',work/'new.arsc',work/'new.xml']
    run('java','-Xmx256m','-cp',cp,'BroadTlsConfig',*args[:3],work/'dev3.xml',args[3])
    need(sha((work/'dev3.xml').read_bytes())=='90c6f93868ce9b175d2fc09e324d16151f784cadd3d56dbd122c923eae1a3fde',
         'prior approved XML staging drift')
    output=subprocess.check_output(['java','-Xmx384m','-cp',cp,'ResourceTool','verify',*map(str,args)],text=True,timeout=60)
    lines=output.splitlines();expected_xml(json.loads(next(x[4:] for x in lines if x.startswith('OLD '))),
                                          json.loads(next(x[4:] for x in lines if x.startswith('NEW '))))
    print(lines[-1],flush=True)
    # Same independently pinned compressor and exactly same table content;
    # no preceding private MPP or resource binary is ever consumed.
    tool=work/'compressor';tool.mkdir()
    run(sys.executable,'-I','-B',prior.COMPRESSOR/'prepare_compressor.py','--cache',Path(cache)/'compressor','--extract',tool)
    code=('import sys,runpy,pathlib;sys.path.insert(0,sys.argv[1]);'
          'm=runpy.run_path(sys.argv[2]);'
          'pathlib.Path(sys.argv[4]).write_bytes(m["deflate"](pathlib.Path(sys.argv[3]).read_bytes()))')
    start=time.monotonic()
    run(sys.executable,'-I','-B','-c',code,tool,prior.COMPRESSOR/'repack_zopfli.py',args[2],work/'table.deflate')
    print(f'TLS ARSC compression {time.monotonic()-start:.3f}s',flush=True)
    result=prior.new_archive_bytes(old,args[2].read_bytes(),args[3].read_bytes(),(work/'table.deflate').read_bytes())
    verify_archive(old,result)
    return result


def apply(z,changes,cache,work,run):
    need(MEMBER not in changes,'another owner already changed TLS resources')
    return {MEMBER:generate(z.read(MEMBER),cache,work,run)}
