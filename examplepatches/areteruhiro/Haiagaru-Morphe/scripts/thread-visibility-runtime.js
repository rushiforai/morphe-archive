// Verify the actual thread action and its settings switch in an isolated app.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
 const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());
 if(!/^app\.haiagaru\.verify\.parityaudit(191|226|242)$/.test(pkg)){reject(Error('isolated app required'));return;}
 const P='app.morphe.extension.chmate.',H=Java.use(P+'Haiagaru'),T=Java.use(P+'ThreadTitleActions'),V=Java.use(P+'UnreadThreadVisibility');
 const prefs=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0),key='threadScreenVisibilityEnabled',had=prefs.contains(key),old=prefs.getBoolean(key,true);
 let fragment,checks=0;
 function check(ok,label){if(!ok)throw Error(label);checks++;}
 function field(o,k){const f=o.getClass().getDeclaredField(k);f.setAccessible(true);return f.get(o);}
 function find(v){const S=Java.use('android.widget.Switch'),G=Java.use('android.view.ViewGroup');if(S.class.isInstance(v)&&String(Java.cast(v,S).getText())==='スレを一覧から非表示にする機能')return Java.cast(v,S);
  if(G.class.isInstance(v)){const g=Java.cast(v,G);for(let i=0;i<g.getChildCount();i++){const found=find(g.getChildAt(i));if(found)return found;}}return null;}
 try{
  Java.choose(pkg.endsWith('191')?'o.pa':'jp.syoboi.a2chMate.ui.reslist.ResListFragment',{onMatch(f){const v=f.getView();if(v&&v.isShown()&&v.hasWindowFocus())fragment=Java.retain(f);},onComplete(){}});
  check(!!fragment,'visible thread required');const activity=fragment.getActivity();
  const C=Java.use(P+'NativeThreadContext'),version=String(app.getPackageManager().getPackageInfo(pkg,0).versionName.value);
  const info=C.board(fragment,version),url=C.url(info,version,1);check(!!info&&!!url,'native thread identity');
  const action=V.class.getDeclaredMethod('screenAction',Java.array('java.lang.Class',[Java.use('android.app.Activity').class,Java.use('java.lang.Object').class,Java.use('java.lang.String').class,Java.use('java.lang.String').class]));action.setAccessible(true);
  function available(){return action.invoke(null,Java.array('java.lang.Object',[activity,info,Java.use('java.lang.String').$new(String(url)),Java.use('java.lang.String').$new('fixture')]))!==null;}
  prefs.edit().remove(key).commit();check(available(),'default action available');
  let toggle=find(H.settingsCategory(activity,'DISPLAY'));check(!!toggle&&toggle.isChecked(),'settings default ON');
  toggle.setChecked(false);check(!prefs.getBoolean(key,true)&&!available(),'OFF removes action');
  toggle=find(H.settingsCategory(activity,'DISPLAY'));check(!!toggle&&!toggle.isChecked(),'reopened setting remains OFF');
  toggle.setChecked(true);check(prefs.getBoolean(key,false)&&available(),'ON restores action');
  resolve({version:pkg.slice(-3),checks});
 }catch(e){reject(Error(String(e.stack||e)));}
 finally{const e=prefs.edit();if(had)e.putBoolean(key,old);else e.remove(key);e.commit();}
})));}};
