// Check unread sort retention and native cycling of other HOME tabs.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
 let prefs,settings,oldValues,oldEnabled,hadEnabled,stateField,nativeState,nativeValue,states,oldState,fragment,sorter;
 try{
  const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());
  if(!/^app\.haiagaru\.verify\.parityaudit(191|226|242)$/.test(pkg))throw Error('isolated package required');
  const v=pkg.slice(-3),T=Java.use('app.morphe.extension.chmate.HomeTabSort'),ObjectClass=Java.use('java.lang.Object'),Integer=Java.use('java.lang.Integer');
  prefs=app.getSharedPreferences('haiagaru.home.tab-sort',0);settings=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0);
  const keys=[v+':100',v+':101'];oldValues=keys.map(k=>[k,prefs.contains(k),prefs.getInt(k,0)]);
  hadEnabled=settings.contains('homeTabSortMemoryEnabled');oldEnabled=settings.getBoolean('homeTabSortMemoryEnabled',true);
  settings.edit().putBoolean('homeTabSortMemoryEnabled',true).commit();prefs.edit().putInt(keys[0],0).putInt(keys[1],1).commit();
  const check=(ok,label)=>{if(!ok)throw Error(label);};
  if(v==='242'){
   sorter=ObjectClass.$new();check(T.modern(sorter,101,0)===1,'restore unread sort');
   T.modernChoice(101,3);check(T.modern(sorter,101,0)===3,'reselect keeps chosen sort');
   check(T.modern(sorter,100,0)===0,'other tab sort');check(T.modern(sorter,101,0)===3,'return restores unread');
  }else{
   const type=v==='191'?'o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk':'jp.syoboi.a2chMate.fragment.HomeFragment';
   Java.choose(type,{onMatch(f){if(!fragment)fragment=Java.retain(f);},onComplete(){}});
   check(!!fragment,'native home fragment');
   const field=T.class.getDeclaredField('LEGACY');field.setAccessible(true);states=Java.cast(field.get(null),Java.use('java.util.Map'));oldState=states.remove(fragment);
   const method=T.class.getDeclaredMethod('legacyState',Java.array('java.lang.Class',[ObjectClass.class]));method.setAccessible(true);
   nativeState=method.invoke(null,Java.array('java.lang.Object',[fragment]));stateField=nativeState.getClass().getDeclaredField(v==='191'?'y':'s');stateField.setAccessible(true);nativeValue=stateField.getInt(nativeState);
   check(!T.legacyEnter(fragment,101,true)&&stateField.getInt(nativeState)===1,'restore unread sort');
   T.legacyTabClick(fragment,101);check(T.legacyTabIncrement(fragment,1,1)===1&&!T.legacyTabToggle(101,true),'unread click keeps its sort');
   T.legacyTabClick(fragment,102);check(T.legacyTabIncrement(fragment,1,1)===2&&T.legacyTabToggle(102,true),'thread click cycles its sort');
   T.legacyTabClick(fragment,107);check(T.legacyTabIncrement(fragment,1,1)===2&&T.legacyTabToggle(107,true),'board click cycles its sort');
   check(T.legacyEnter(fragment,101,true)&&stateField.getInt(nativeState)===1,'explicit sort request preserved');
   check(!T.legacyEnter(fragment,100,true)&&stateField.getInt(nativeState)===0,'other tab sort');
   check(!T.legacyEnter(fragment,101,true)&&stateField.getInt(nativeState)===1,'return restores unread');
   settings.edit().putBoolean('homeTabSortMemoryEnabled',false).commit();
   check(T.legacyTabIncrement(fragment,1,1)===2&&T.legacyTabToggle(101,true),'disabled native click behavior');
  }
  resolve({version:v,reselectPreserved:true});
 }catch(e){reject(Error(String(e.stack||e)));}finally{
  if(stateField&&nativeState&&nativeValue!==undefined)stateField.setInt(nativeState,nativeValue);
  if(states&&fragment){states.remove(fragment);if(oldState)states.put(fragment,oldState);}
  if(prefs&&oldValues){const e=prefs.edit();for(const [k,had,val] of oldValues)if(had)e.putInt(k,val);else e.remove(k);e.commit();}
  if(settings&&hadEnabled!==undefined){const e=settings.edit();if(hadEnabled)e.putBoolean('homeTabSortMemoryEnabled',oldEnabled);else e.remove('homeTabSortMemoryEnabled');e.commit();}
  if(sorter){const f=Tfield();if(f)f.remove(sorter);}
 }
 function Tfield(){try{const c=Java.use('app.morphe.extension.chmate.HomeTabSort').class.getDeclaredField('MODERN');c.setAccessible(true);return Java.cast(c.get(null),Java.use('java.util.Map'));}catch(e){return null;}}
})));}};
