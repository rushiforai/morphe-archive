// Exercise the actual native row identities used by the thread visibility menu and HOME.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
 let prefs,settings,backup,oldEnabled,hadEnabled,key,localBackup;try{
  const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());
  if(!/^app\.haiagaru\.verify\.(parityaudit|bugfix)(191|226|242)$/.test(pkg))throw Error('isolated package required');
  const version=pkg.slice(-3),P='app.morphe.extension.chmate.',U=Java.use(P+'UnreadThreadVisibility'),R=Java.use(P+'RefreshTargets'),
    F=Java.use(P+'NativeFields'),Unsafe=Java.use('sun.misc.Unsafe');
  const uf=Unsafe.class.getDeclaredField('theUnsafe');uf.setAccessible(true);const unsafe=Java.cast(uf.get(null),Unsafe);
  const cls=Java.use('java.lang.Class'),str=Java.use('java.lang.String'),Long=Java.use('java.lang.Long');
  const info=unsafe.allocateInstance(cls.forName('jp.syoboi.a2chMate.client.BBSUrlInfo',false,app.getClassLoader()));
  function field(o,n){const f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f;}
  const names=version==='191'?['i','b','e']:version==='226'?['g','f','c']:['f','g','e'];
  field(info,names[0]).set(info,str.$new('egg.5ch.io'));field(info,names[1]).set(info,str.$new('android'));
  field(info,names[2]).set(info,Long.valueOf('1790000000'));
  const board=R.nativeBoard(info,version+' dev');if(!board)throw Error('native board missing');
  const types={191:['o.onAdDisplayed$setIcon','g','h'],226:['o.Yy2$open','b','g'],242:['o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ','e','b']};
  const [type,b,id]=types[version],row=unsafe.allocateInstance(cls.forName(type,false,app.getClassLoader()));
  field(row,b).set(row,board);field(row,id).setLong(row,1790000000);
  const order=cls.forName(P+'HomeThreadOrder',false,app.getClassLoader());
  const keyMethod=order.getDeclaredMethod('key',Java.array('java.lang.Class',[Java.use('java.lang.Object').class]));
  keyMethod.setAccessible(true);
  const menuKey=String(board)+'\n'+String(Long.valueOf('1790000000')),rowKey=keyMethod.invoke(null,Java.array('java.lang.Object',[row]));
  if(String(menuKey)!==String(rowKey))throw Error('menu and native row identities differ: '+menuKey+' / '+rowKey);
  key=String(menuKey);prefs=app.getSharedPreferences('haiagaru.unread-thread-visibility',0);
  settings=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0);
  const keys=[key,'history:'+key,'threads:'+key];backup=keys.map(k=>[k,prefs.contains(k),String(prefs.getString(k,''))]);
  hadEnabled=settings.contains('threadScreenVisibilityEnabled');oldEnabled=settings.getBoolean('threadScreenVisibilityEnabled',true);
  settings.edit().putBoolean('threadScreenVisibilityEnabled',true).commit();
  // Local boards may have no server (for example Android). The menu and
  // the HOME projection must still use the same native BoardID.
  const local=unsafe.allocateInstance(cls.forName('jp.syoboi.a2chMate.client.BBSUrlInfo',false,app.getClassLoader()));
  field(local,names[1]).set(local,str.$new('android'));
  field(local,names[2]).set(local,Long.valueOf('1790000001'));
  if(version==='242')field(local,'h').setInt(local,1);
  const localBoard=R.nativeBoard(local,version+' dev');
  if(!localBoard)throw Error('local native board missing');
  const localRow=unsafe.allocateInstance(cls.forName(type,false,app.getClassLoader()));
  field(localRow,b).set(localRow,localBoard);field(localRow,id).setLong(localRow,1790000001);
  const localKey=String(localBoard)+'\n1790000001';
  if(String(keyMethod.invoke(null,Java.array('java.lang.Object',[localRow])))!==localKey)throw Error('local row identity mismatch');
  let activity=null;
  Java.choose('jp.syoboi.a2chMate.activity.HomeActivity',{onMatch(a){activity=Java.retain(a);},onComplete(){}});
  if(!activity)throw Error('home activity missing');
  const action=U.class.getDeclaredMethod('screenAction',Java.array('java.lang.Class',[
    Java.use('android.app.Activity').class,Java.use('java.lang.Object').class,str.class,str.class]));
  action.setAccessible(true);
  if(!action.invoke(null,Java.array('java.lang.Object',[activity,local,null,str.$new('local audit')])))throw Error('local visibility action missing');
  localBackup=[localKey,prefs.contains(localKey),String(prefs.getString(localKey,''))];
  const localList=Java.use('java.util.ArrayList').$new();localList.add(localRow);
  prefs.edit().putString(localKey,'audit').commit();
  if(U.filter(localList,101).size()!==0)throw Error('local thread not hidden');
  prefs.edit().remove(localKey).commit();
  if(U.filter(localList,101).size()!==1)throw Error('local thread not restored');
  const list=Java.use('java.util.ArrayList').$new();list.add(row);const checks=[];
  const historyMode=version==='242'?103:100;
  for(const [mode,prefix] of [[101,''],[historyMode,'history:'],[102,'threads:']]){
   prefs.edit().putString(prefix+key,'audit').commit();if(U.filter(list,mode).size()!==0)throw Error('not hidden in '+mode);
   prefs.edit().remove(prefix+key).commit();if(U.filter(list,mode).size()!==1)throw Error('not restored in '+mode);
   if(version!=='226')for(const alias of ['egg.5ch.net%2Fandroid\n1790000000','greta.5ch.io/android\n1790000000']){
    const stored=prefix+alias;
    if(!backup.some(entry=>entry[0]===stored))backup.push([stored,prefs.contains(stored),String(prefs.getString(stored,''))]);
    prefs.edit().putString(stored,'old 5ch board identity').commit();
    if(U.filter(list,mode).size()!==0)throw Error('legacy 5ch identity not hidden: '+mode+' '+alias);
    prefs.edit().remove(stored).commit();if(U.filter(list,mode).size()!==1)throw Error('legacy 5ch identity not restored: '+mode);
   }
   checks.push(mode);
  }
  // Search takes a different ordering path. Check the complete projection
  // with a native search action as well as the native thread row.
  const clsType=cls.forName(P+'GlobalSearchHome',false,app.getClassLoader());
  const typeMethod=clsType.getDeclaredMethod('type',Java.array('java.lang.Class',[Java.use('android.content.Context').class]));
  typeMethod.setAccessible(true);const searchType=typeMethod.invoke(null,Java.array('java.lang.Object',[app]));
  const make=searchType.getClass().getDeclaredMethod('make',Java.array('java.lang.Class',[str.class,str.class,str.class]));
  make.setAccessible(true);
  const marker=make.invoke(searchType,Java.array('java.lang.Object',[str.$new('audit'),str.$new('audit'),str.$new('LOCAL')]));
  const source=Java.use('java.util.ArrayList').$new();source.add(row);source.add(marker);
  const history=cls.forName(P+'BrowsingHistory',false,app.getClassLoader());
  const batch=cls.forName(P+'HomeThreadOrder$ProjectionBatch',false,app.getClassLoader());
  const transform=history.getDeclaredMethod('transformValues',Java.array('java.lang.Class',[
    Java.use('java.util.List').class,Java.use('java.lang.Integer').TYPE.value,batch,Java.use('java.lang.Boolean').TYPE.value]));
  transform.setAccessible(true);
  const Int=Java.use('java.lang.Integer'),Bool=Java.use('java.lang.Boolean'),List=Java.use('java.util.List');
  for(const [mode,prefix] of [[101,''],[historyMode,'history:'],[102,'threads:']]){
   prefs.edit().putString(prefix+key,'audit').commit();
   for(const legacy of [false,true]){
    const result=Java.cast(transform.invoke(null,Java.array('java.lang.Object',[source,Int.valueOf(mode),null,Bool.valueOf(legacy)])),List);
    if(result.contains(row))throw Error('search bypassed visibility '+mode+' '+legacy);
   }
   prefs.edit().remove(prefix+key).commit();
  }
  prefs.edit().putString(key,'audit').commit();settings.edit().putBoolean('threadScreenVisibilityEnabled',false).commit();
  if(U.filter(list,101).size()!==1)throw Error('disabled setting still hides');
  settings.edit().putBoolean('threadScreenVisibilityEnabled',true).commit();
  // Posted history uses a different native row and URL identity than thread lists.
  const postedTypes={191:['o.onAdDisplayed$Keep','o.n7a','b','g'],226:['o.Yy2$ActivityResult','o.setBorderWidth','d','n'],242:['o.getAvailabilityStatus$read','jp.syoboi.a2chMate.postdata.PostData','d','n']};
  const [rowType,postType,postField,urlField]=postedTypes[version];
  const postedRow=unsafe.allocateInstance(cls.forName(rowType,false,app.getClassLoader()));
  const post=unsafe.allocateInstance(cls.forName(postType,false,app.getClassLoader()));
  field(postedRow,postField).set(postedRow,post);
  const identity=U.class.getDeclaredMethod('postedIdentity',Java.array('java.lang.Class',[str.class]));identity.setAccessible(true);
  const postedKeys=[];
  for(const url of ['https://egg.5ch.io/test/read.cgi/android/1790000000/','https://jbbs.shitaraba.net/bbs/read.cgi/computer/45040/1795601857/']){
   field(post,urlField).set(post,str.$new(url+'1-'));const id=identity.invoke(null,Java.array('java.lang.Object',[str.$new(url)]));
   if(!id)throw Error('posted identity missing '+url);
   const pk='posted:'+String(id);postedKeys.push([pk,prefs.contains(pk),String(prefs.getString(pk,''))]);
   const postedList=Java.use('java.util.ArrayList').$new();postedList.add(postedRow);
   prefs.edit().putString(pk,'audit').commit();if(U.filter(postedList,104).size()!==0)throw Error('posted history not hidden '+url);
   prefs.edit().remove(pk).commit();if(U.filter(postedList,104).size()!==1)throw Error('posted history not restored '+url);
  }
  if(version!=='226'){
   field(post,urlField).set(post,str.$new('https://egg.5ch.io/test/read.cgi/android/1790000000/'));
   const postedList=Java.use('java.util.ArrayList').$new();postedList.add(postedRow);
   for(const saved of ['posted:null/test/read.cgi/android/1790000000','posted:greta.5ch.net/test/read.cgi/android/1790000000']){
    if(!backup.some(entry=>entry[0]===saved))backup.push([saved,prefs.contains(saved),String(prefs.getString(saved,''))]);
    prefs.edit().putString(saved,'old posted URL').commit();
    if(U.filter(postedList,104).size()!==0)throw Error('legacy posted identity not hidden '+saved);
    prefs.edit().remove(saved).commit();if(U.filter(postedList,104).size()!==1)throw Error('legacy posted identity not restored '+saved);
   }
  }
  for(const [pk,has,value] of postedKeys){if(has)prefs.edit().putString(pk,value).commit();else prefs.edit().remove(pk).commit();}
  resolve({version,localBoard:true,scopes:checks,postedScopes:postedKeys.length,searchProjectionChecks:checks.length*2,disabledRestores:true});
 }catch(e){reject(Error(String(e.stack||e)));}finally{
  if(prefs&&backup){const edit=prefs.edit();for(const [k,has,value] of backup){if(has)edit.putString(k,value);else edit.remove(k);}edit.commit();}
  if(prefs&&localBackup){const [k,has,value]=localBackup;const edit=prefs.edit();if(has)edit.putString(k,value);else edit.remove(k);edit.commit();}
  if(settings&&hadEnabled!==undefined){const edit=settings.edit();if(hadEnabled)edit.putBoolean('threadScreenVisibilityEnabled',oldEnabled);else edit.remove('threadScreenVisibilityEnabled');edit.commit();}
 }
})));}};
