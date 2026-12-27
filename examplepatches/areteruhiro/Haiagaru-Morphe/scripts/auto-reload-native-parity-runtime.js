// Compare the 242 timer model with fresh native 191/226 timer instances.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>{
 let stage='model';
 try{
  const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());
  if(!/^app[.]haiagaru[.]verify[.]parityaudit(191|226|242)$/.test(pkg))throw Error('isolated package required');
  const version=pkg.slice(-3);let first=10000,backedOff=13000;
  if(version==='242'){
   const load=name=>Java.use('java.lang.Class').forName(name,false,app.getClassLoader());
   const modelType=load('jp.syoboi.a2chMate.ui.reslist.ResListFragmentViewModel');
   const flowType=modelType.getDeclaredField('af').getType();
   flowType.getDeclaredMethod('d',Java.array('java.lang.Class',[]));
   const board=load('jp.syoboi.a2chMate.client.BBSUrlInfo');
   const limit=load('o.kUGNk$write').getDeclaredMethod('b',Java.array('java.lang.Class',[Java.use('android.content.Context').class,board]));
   if(String(limit.getReturnType().getName())!=='int')throw Error('board limit binding');
   stage='board limit';
   limit.setAccessible(true);
   const str=Java.use('java.lang.String'),integer=Java.use('java.lang.Integer'),long=Java.use('java.lang.Long');
   const ctor=board.getDeclaredConstructor(Java.array('java.lang.Class',[str.class,str.class,long.class,integer.TYPE.value,integer.class,str.class]));
   ctor.setAccessible(true);
   const sample=ctor.newInstance(Java.array('java.lang.Object',[str.$new('board'),str.$new('thread'),null,integer.valueOf(0),null,null]));
   const unlimited=Number(String(limit.invoke(null,Java.array('java.lang.Object',[app,sample]))));
   if(unlimited!==2147483647)throw Error('default board limit '+unlimited);
   stage='model';
   const T=Java.use('app.morphe.extension.chmate.LegacyAutoReloadTiming');
   const model=T.$new(10000);model.start(100000,95000);model.reading();
   if(model.due(104999)||!model.due(105000))throw Error('deadline while reading');
   model.loading();model.completed(true,125000);
   if(Number(String(model.intervalMillis()))!==10000)throw Error('first completion');
   model.loading();model.completed(true,155000);
   first=Number(String(model.intervalMillis()));
   model.loading();model.completed(false,176000);model.loading();model.completed(false,197000);
   backedOff=Number(String(model.intervalMillis()));
  }
  if(first!==10000||backedOff!==13000)throw Error('model intervals');
  let native=null;
  if(version!=='242'){
   stage='native class';
   const I=Java.use('java.lang.Boolean'),U=Java.use('sun.misc.Unsafe');
   const uf=U.class.getDeclaredField('theUnsafe');uf.setAccessible(true);
   const type=Java.use('java.lang.Class').forName(version==='191'?'o.loadThirdPartyMediatedAd':'o.accessgetAndroidLevel',false,app.getClassLoader());
   stage='allocate';
   const obj=Java.cast(uf.get(null),U).allocateInstance(type);
   stage='fields';
   const names=version==='191'?['a','c','d','b','j']:['c','d','b','e','j'];
   const fields=names.map(n=>{const f=type.getDeclaredField(n);f.setAccessible(true);return f;});
   fields[0].setBoolean(obj,true);fields[1].setLong(obj,10000);fields[2].setLong(obj,10000);
   stage='timestamp';
   fields[3].setLong(obj,Number(String(Java.use('java.lang.System').currentTimeMillis()))-30000);fields[4].setInt(obj,0);
   const sample=type.getDeclaredField(version==='191'?'e':'a');sample.setAccessible(true);sample.setLong(obj,1);
   stage='method';
   const update=type.getDeclaredMethod('c',Java.array('java.lang.Class',[I.TYPE.value]));update.setAccessible(true);
   stage='invoke';
   update.invoke(obj,Java.array('java.lang.Object',[I.valueOf(true)]));const a=Number(String(fields[2].getLong(obj)));
   update.invoke(obj,Java.array('java.lang.Object',[I.valueOf(false)]));
   update.invoke(obj,Java.array('java.lang.Object',[I.valueOf(false)]));const b=Number(String(fields[2].getLong(obj)));
   if(Math.abs(a-first)>1000||Math.abs(b-backedOff)>1300)throw Error('native intervals '+a+' / '+b);
   native=[a,b];
  }
  resolve({version,model:[first,backedOff],native});
 }catch(e){reject(Error(stage+': '+String(e.stack||e)));}
}));}};
