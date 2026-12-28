"""Verify exact member ownership, mandatory registries and Morphe API/linkage."""
import argparse,json
from pathlib import Path
from zipfile import ZipFile
import reproduce as r
def main():
 a=argparse.ArgumentParser()
 for x in ('base','candidate','cache'):a.add_argument('--'+x,type=Path,required=True)
 opts=a.parse_args();base=opts.base.resolve();mpp=opts.candidate.resolve();cache=opts.cache.resolve()
 lock=json.loads((r.HERE/'candidate.json').read_text())
 r.need(r.sha(base)==r.BASE and r.sha(mpp)==lock['mpp'],'pin mismatch')
 r.verify_delta(base,mpp,lock)
 r.run('python3','-B',r.ROOT/'.github/scripts/verify_android_mpp.py',mpp,r.VERSION)
 r.run('python3','-B',r.ROOT/'porting/tests/test_mpp_archive_checks.py',mpp,r.VERSION)
 if lock['added']:
  r.module('registryreview265',r.REV/'v2.6.4-dev.20/qa/root_review20.py').review_root(base,mpp,cache,{'added':set(lock['added'])},r.REV/'v2.6.4-dev.9/qa')
 audit=r.module('mpplink265',r.REV/'v2.6.5-dev.1/audit_linkage.py')
 ba,after=(audit.inventory(z) for z in (base,mpp))
 for mode in ('jvm','manager_dex'):
  for item in ('morphe_member_refs','morphe_method_refs','inspected_names'):
   if item in ba[mode]:r.need(ba[mode][item]==after[mode][item],f'linkage drift: {mode}/{item}')
 r.need(set(ba['jvm']['owners'])==set(after['jvm']['owners']),'new/removed patch owner')
 for name,old in ba['jvm']['owners'].items():
  new=after['jvm']['owners'][name]
  for k in ('morphe_refs','inspected_names'):r.need(old[k]==new[k],'changed JVM Patcher edge or inspection name '+name+'/'+k)
 print('PASS same Morphe API/member/reflection inventory; exact mandatory registry and ZIP delta')
if __name__=='__main__':main()
