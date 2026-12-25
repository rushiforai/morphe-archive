"""Rebuild isolated, official Material R8 donor against verified dev7 MPP.
Only hash-addressed source AAR/JAR cache required, never stock APK."""
import argparse,subprocess as S,pathlib as P,hashlib,json,sys,os
q=argparse.ArgumentParser()
for arg in ('mpp','tools','sdk','aapt2','out'):q.add_argument(arg,type=P.Path)
q.add_argument('--lock',type=P.Path,default=P.Path(__file__).with_name('inputs.lock.json'))
q.add_argument('--cache',nargs='+',type=P.Path,required=True)
q.add_argument('--families',nargs='+',default=['linear','progress','switch','checkbox','probe-pure'])
q.add_argument('--api-versions',type=P.Path)
a=q.parse_args();src=P.Path(__file__).resolve().parent;o=a.out.resolve();o.mkdir(parents=True,exist_ok=True);assert not any(o.iterdir()),'fresh output directory required';d=o/'work';d.mkdir()
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
must={'deps/ecj.jar':'3f3b20eb897228435ed74d7f15de7a2ca637af3156a46e1000a61230bde70562','deps/r8.jar':'1b6a1ae2e088c7821256c71e1e5df7b0d0b1e4ed397bede779bfe116754895ac','new/antlr-runtime.jar':'68bf9f5a33dfcb34033495c587e6236bef4e37aa6612919f5b1e843b90669fb9','new/antlr.jar':'d0a819afddbd837b278649eb7ff17b15259d5acc49c58af614f03468a291bd7c','new/guava.jar':'97b79ec3f2c0a6313a0c2df51ce1abdf8907e6531803467b81efcaaf99b35161','new/jcommander.jar':'fa7552d2831a2b20778d86851d093edca68fbc0a77f792b6223110e4fae67a70','new/smali-baksmali.jar':'7d6578dfe5c44f1984b64268e91834432b0942d49e08186a501039dd92b58213','new/smali-dexlib2.jar':'688dee6a46962a4dd1774b64be926534b0b6504bfd5d5c9f89c0f5af284f50c1','new/smali-util.jar':'cc2ef8349765644e4b15371f2c9f77d69b5412a094a38fe5fd992a124b7322fe','new/smali.jar':'b54c34f7a1b769b1e637f8a26909c68f399c273f3e5cde3e308e91107c135305','new/stringtemplate.jar':'f66ce72e965e5301cb0f020e54d2ba6ad76feb91b3cbfc30dbbf00c06a6df6d7'}
assert sha(a.mpp)=='6c86b8dee0656030134743b9abd3438dca41f9ba844ba1d8182d087a3625743d','dev7 baseline hash'
assert a.families==['linear','progress','switch','checkbox','probe-pure'],'frozen dev8 family scope'
api_versions=a.api_versions or a.sdk.parent/'data/api-versions.xml'
assert sha(api_versions)=='03553ed82088a2764877aad933ca195891f4807ba4d2bfdac6ea03f8cd38b03b','API37.2 metadata hash'
for n,h in must.items():assert sha(a.tools/n)==h,'tool hash '+n
assert sha(a.sdk)=='2507cf762abe2171a8cb3c289837fc71f2e66e598f396f1cc10bb7dc10020329','API37.2 SDK hash'
assert sha(a.aapt2)=='d0c30c343c61bfdc837abd02e195741dba7407bcb61ca34e037bcc1dc26ea06c','AAPT2 hash'
def run(script,*params,env=None):S.run([sys.executable,str(src/script),*map(str,params)],check=True,env=env)
run('prepare_program.py',a.mpp,a.aapt2,d/'program','--lock',a.lock,'--cache',*a.cache)
for fam in a.families:
 env=os.environ.copy()
 if fam in ('switch','checkbox','probe-pure'):
  run('thin_program.py',d/'program',fam);env['MATERIAL_THIN']='1';env['MATERIAL_HEAP']={'switch':'340m','checkbox':'420m','probe-pure':'270m'}[fam]
 else:env.pop('MATERIAL_THIN',None)
 run('compile_families.py',d/'program',a.tools,a.sdk,fam,env=env)
 assert list((d/fam/'unrelocated').rglob('*.smali')),'R8 output absent '+fam
run('overlay.py',a.mpp,a.tools,d,o,*a.families)
run('verify_arrays.py',d/'program',o/'base',o/'roundtrip',*[f for f in a.families if f!='probe-pure'])
run('verify_sdk.py',o/'base',o/'roundtrip',api_versions,o/'sdk-api-delta.tsv')
run('notices.py',a.mpp,d/'program',o,*[str(p)for p in a.cache])
run('report_provenance.py',a.mpp,d/'program',o)
assert sha(o/'material-slider.mpe')=='ae923dc6b4ffb36d661c097e790d62ff943805f5225143da4070d544b1c452e6','frozen Material DEX SHA'
assert sha(o/'material-plan.json')=='69fb67b8e34cf3d3fa417f1e24f60d79b0fc6d2f9b71f243ffe0bed9292700af','frozen Material plan SHA'
print('Material candidate',sha(o/'material-slider.mpe'),sha(o/'material-plan.json'),flush=True)
