// Isolated settings and timer inputs only; no network or scrolling.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>{
 const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());
 if(!/^app[.]haiagaru[.]verify[.]parityaudit(191|226|242)$/.test(pkg)){reject(Error('isolated package required'));return;}
 const prefs=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0);
 const key='autoReloadInterval',had=prefs.contains(key),saved=prefs.getInt(key,10);
 const H=Java.use('app.morphe.extension.chmate.Haiagaru'),T=Java.use('app.morphe.extension.chmate.LegacyAutoReload');
 let checks=0;function check(ok,label){if(!ok)throw Error(label);checks++;}
 function set(n){prefs.edit().putInt(key,n).commit();}
 function minimum(n){return Number(String(T.nativeMinimumMillis(n)));}
 try{
  prefs.edit().remove(key).commit();check(H.autoReloadIntervalSeconds()===10,'default seconds');
  check(minimum(10000)===10000&&minimum(30000)===30000,'default preserves native minimum');
  set(60);check(H.autoReloadIntervalSeconds()===60,'saved seconds');
  check(minimum(10000)===60000&&minimum(90000)===90000,'configured minimum respects native minimum');
  if(pkg.endsWith('191')){
   const type=app.getClassLoader().loadClass('o.loadThirdPartyMediatedAd'),Unsafe=Java.use('sun.misc.Unsafe');
   const singleton=Unsafe.class.getDeclaredField('theUnsafe');singleton.setAccessible(true);
   const timer=Java.cast(singleton.get(null),Unsafe).allocateInstance(type);
   const Long=Java.use('java.lang.Long'),start=type.getDeclaredMethod('c',Java.array('java.lang.Class',[Long.TYPE.value]));
   start.setAccessible(true);start.invoke(timer,Java.array('java.lang.Object',[Long.valueOf(10000)]));
   const field=type.getDeclaredField('c');field.setAccessible(true);
   check(Number(String(field.getLong(timer)))===60000,'native timer receives configured minimum');
  }
  check(minimum(0)===0,'disabled native interval retained');
  set(1);check(H.autoReloadIntervalSeconds()===10,'lower bound');
  set(9999);check(H.autoReloadIntervalSeconds()===1800&&minimum(10000)===1800000,'upper bound');
  resolve({version:pkg.slice(-3),checks,networkRequests:0});
 }catch(e){reject(Error(String(e.stack||e)));}
 finally{const edit=prefs.edit();if(had)edit.putInt(key,saved);else edit.remove(key);edit.commit();}
}));}};
