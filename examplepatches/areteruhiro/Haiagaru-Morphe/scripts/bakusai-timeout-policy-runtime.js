// Exercise native timeout policy with an isolated in-memory gateway; no server is opened.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>{
 let instanceField,oldInstance,ports,portWasPresent=false;const port=49155;let prefs;
 try {
  const app=Java.use('android.app.ActivityThread').currentApplication();
  if(!/^app[.]haiagaru[.]verify[.]parityaudit(191|226|242)$/.test(String(app.getPackageName())))throw Error('isolated package required');
  const P='app.morphe.extension.chmate.',G=Java.use(P+'SiteBoardGateway'),H=Java.use(P+'HttpsTransport');
  const U=Java.use('sun.misc.Unsafe'),uf=U.class.getDeclaredField('theUnsafe');uf.setAccessible(true);
  const gateway=Java.cast(Java.cast(uf.get(null),U).allocateInstance(G.class),G);
  function field(name){const f=G.class.getDeclaredField(name);f.setAccessible(true);return f;}
  instanceField=field('instance');const previous=instanceField.get(null);oldInstance=previous?Java.retain(previous):null;
  const p=field('port'),pf=field('prefs'),bf=field('boards');
  prefs=app.getSharedPreferences('haiagaru.parity.bakusai',0);prefs.edit().clear().commit();
  const boards=Java.use('java.util.HashMap').$new(),str=Java.use('java.lang.String');
  const board=Java.use(P+'SiteBoardProtocol$Board').$new('bakusai','https://bakusai.com/yamibaito/','bakusai.com','yamibaito/',null);
  const key='h'+'a'.repeat(32);boards.put(str.$new(key),board);
  p.setInt(gateway,port);pf.set(gateway,prefs);bf.set(gateway,boards);
  portWasPresent=H.isSiteBoardEndpoint(port);H.siteBoardServerListening(port,true);
  instanceField.set(null,gateway);
  const base='http://127.0.0.1:'+port+'/'+key+'/',list=base+'subject.txt',thread=base+'dat/1790000000.dat';
  let checks=0;function check(v,label){if(!v)throw Error(label);checks++;}
  check(G.bakusaiReadTimeout(list,10000)===10000,'list default');
  check(G.bakusaiReadTimeout(thread,10000)===150000,'thread default plus response grace');
  check(G.bakusaiReadTimeout(thread,0)===0,'infinite native timeout preserved');
  prefs.edit().putBoolean('extendBakusaiListTimeout',true).putInt('bakusaiThreadTimeoutSeconds',240).commit();
  check(G.bakusaiReadTimeout(list,10000)===120000,'list extension');
  check(G.bakusaiReadTimeout(list,180000)===180000,'list never shortened');
  check(G.bakusaiReadTimeout(thread,10000)===270000,'configured thread deadline');
  const policy=Java.use(P+'NativeUpdatePolicy');
  check(Number(String(policy.timeoutNanos('GET',thread)))===270000000000,'overall call deadline extended');
  check(G.bakusaiReadTimeout('https://bakusai.com/thr_res/',10000)===10000,'external URL unchanged');
  check(G.bakusaiReadTimeout(base+'SETTING.TXT',10000)===10000,'board settings unchanged');
  check(G.bakusaiReadTimeout('http://127.0.0.1:1/'+key+'/dat/1790000000.dat',10000)===10000,'other port unchanged');
  prefs.edit().putBoolean('extendBakusaiThreadTimeout',false).putInt('bakusaiThreadTimeoutSeconds',9999).commit();
  check(G.bakusaiReadTimeout(thread,10000)===10000,'thread extension disabled');
  prefs.edit().putBoolean('extendBakusaiThreadTimeout',true).commit();
  check(G.bakusaiReadTimeout(thread,10000)===630000,'thread maximum clamped');
  prefs.edit().putInt('bakusaiThreadTimeoutSeconds',0).commit();
  check(G.bakusaiReadTimeout(thread,10000)===31000,'thread minimum clamped');
  resolve({version:String(app.getPackageName()).slice(-3),checks,networkRequests:0});
 }catch(e){reject(Error(String(e.stack||e)));}
 finally{
  try{if(instanceField)instanceField.set(null,oldInstance);if(!portWasPresent)Java.use('app.morphe.extension.chmate.HttpsTransport').siteBoardServerListening(port,false);if(prefs)prefs.edit().clear().commit();}catch(e){console.log('cleanup '+e);}
 }
}));}};
