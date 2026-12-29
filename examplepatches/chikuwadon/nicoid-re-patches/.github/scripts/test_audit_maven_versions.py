import json, tempfile, unittest
from pathlib import Path
from urllib.error import HTTPError
import audit_maven_versions as m

def xml(versions,release=''):
    return ('<metadata><versioning><release>'+release+'</release><versions>'+''.join('<version>'+s+'</version>' for s in versions)+'</versions></versioning></metadata>').encode()

class Sources(unittest.TestCase):
 def test_origin(self):
    for g in ['androidx.core','com.android.tools','com.google.android.gms','com.google.android.material','com.google.firebase']:
      self.assertEqual(m.registries(g)[0],m.GOOGLE)
    for g in ['com.google.code.gson','com.androidx.fake','com.google.android.materials','org.jetbrains.kotlin','com.google.android.annotations']:
      self.assertEqual(m.registries(g)[0],m.CENTRAL)
 def test_order_and_fallback(self):
    def fixture(group,sources):
      calls=[]
      def read(url):
        base=next(k for k in [m.CENTRAL,m.GOOGLE] if url.startswith(k+'/'));calls.append(base)
        if base not in sources: raise HTTPError(url,404,'Not found',{},None)
        return sources[base]
      return m.lookup((group,'common'),read),calls
    new=xml(['9.5.3','10.0.0-alpha01','9.4.2'],'9.4.2')
    old=xml(['2.3.0'])
    both={m.GOOGLE:new,m.CENTRAL:old}
    self.assertEqual(fixture('com.android.tools',both)[0][0],'9.5.3')
    self.assertEqual(fixture('com.android.tools',both)[1],[m.GOOGLE])
    self.assertEqual(fixture('org.example',both)[1],[m.CENTRAL])
    self.assertEqual(fixture('org.example',{m.GOOGLE:new})[1],[m.CENTRAL,m.GOOGLE])
    row,seq=fixture('com.android.tools',{m.CENTRAL:old});self.assertEqual((row[0],seq),('2.3.0',[m.GOOGLE,m.CENTRAL]));self.assertIn('404',row[2])
    row,seq=fixture('org.example',{});self.assertEqual(row[:2],('',''));self.assertEqual(row[2].count('404'),2)
    for data in [b'bad',xml(['1.0.0-rc01','1.0.0-dev1','1.0.0-M1','1.0.0-eap3'])]:
      row,seq=fixture('com.android.tools',{m.GOOGLE:data,m.CENTRAL:old});self.assertEqual(row[0],'2.3.0');self.assertTrue(row[2])
 def test_stable(self):
    self.assertEqual(m.latest(xml(['2.9.9','2.10.1','2.9.12'])),'2.10.1')
    self.assertEqual(m.latest(xml(['2.0.0-jre','3.0.0-rc1','2.1.0-jre'],'2.1.0-jre')),'2.1.0-jre')
    self.assertEqual(m.latest(xml([])),'')
 def test_legacy_antlr_date(self):
    data=xml(['2.7.6','20030911','2.7.7','2.7.8-rc1'],'20030911')
    self.assertEqual(m.lookup(('antlr','antlr'),lambda _:data)[0],'2.7.7')
    self.assertEqual(m.lookup(('example','antlr'),lambda _:data)[0],'20030911')
    self.assertEqual(m.latest(xml(['20030911']),('antlr','antlr')),'20030911')
    self.assertEqual(m.latest(xml(['20030911','2.7.8']),('antlr','antlr')),'2.7.8')
 def test_receipt(self):
    with tempfile.TemporaryDirectory() as d:
      root=Path(d); calls=[];root.joinpath('snap.json').write_text(json.dumps({'manifests':{'build':{'resolved':{str(k):{'package_url':f'pkg:maven/com.android.tools/common@{k}'} for k in [1,2]}}}}))
      def read(url): calls.append(url);return xml(['2'])
      rows=m.report(root,read)
      self.assertEqual(len(rows),2);self.assertEqual(len(calls),1);self.assertIn('dl.google.com',calls[0])
      root.joinpath('snap.json').unlink()
      with self.assertRaises(ValueError):m.report(root,read)
 def test_whole_configuration_graph(self):
    with tempfile.TemporaryDirectory() as directory:
      r=Path(directory); one=r/'summaries'; one.mkdir()
      gav={'group':'io.github.morpheapp','name':'morphe-patcher','version':'2.9.2'}
      edge={'selected':gav,'parent':{'project':'private:file:///ignored'},'constraint':False,'requested':'do not publish this'}
      key='project:patches/compileClasspath'; inv={'configurations':{key:{'status':'resolved','edges':[edge,edge]},'project:/usage':{'status':'not-resolvable'}},'failures':[]}
      snap={'manifests':{'build':{'resolved':{'x':{'package_url':'pkg:maven/io.github.morpheapp/morphe-patcher@2.9.2'}}}}}
      f=r/'graph.json'; f.write_text(json.dumps(inv)); (one/'snapshot.json').write_text(json.dumps(snap))
      calls=[]
      def read(url): calls.append(url);return xml(['2.9.2'])
      rows=m.report(one,read,f,'2.9.2');self.assertEqual((len(rows),len(calls)),(1,1))
      lines=(one/'configuration-versions.csv').read_text()
      self.assertEqual(lines.count(',morphe-patcher,'),1); self.assertIn('not-resolvable',lines)
      self.assertNotIn('private:',lines);self.assertNotIn('do not publish',lines)
      with self.assertRaisesRegex(ValueError,'Patcher catalog'):m.report(one,read,f,'2.9.1')
      inv['failures']=['failed']; f.write_text(json.dumps(inv))
      with self.assertRaisesRegex(ValueError,'Incomplete'):m.report(one,read,f,'2.9.2')
      inv['failures']=[]; inv['configurations']['https://bad/path']=inv['configurations'].pop(key); f.write_text(json.dumps(inv))
      with self.assertRaisesRegex(ValueError,'identifier'):m.report(one,read,f,'2.9.2')
if __name__=='__main__': unittest.main()
