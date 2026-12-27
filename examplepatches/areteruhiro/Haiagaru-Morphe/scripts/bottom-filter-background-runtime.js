// Check the actual settings switch and bottom panel in an isolated verification app.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
 const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());
 if(!/^app\.haiagaru\.verify\.parityaudit(191|226|242)$/.test(pkg)){reject(Error('isolated app required'));return;}
 const P='app.morphe.extension.chmate.',prefs=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0);
 const keys=['bottomQuickFilterBlack','bottomQuickFilterTransparent'],old=keys.map(k=>[k,prefs.contains(k),prefs.getBoolean(k,false)]);
 let activity,checks=0;
 function check(v,msg){if(!v)throw Error(msg);checks++;}
 function find(v,label){const S=Java.use('android.widget.Switch'),G=Java.use('android.view.ViewGroup');
  if(S.class.isInstance(v)&&String(Java.cast(v,S).getText())===label)return Java.cast(v,S);
  if(G.class.isInstance(v)){const g=Java.cast(v,G);for(let i=0;i<g.getChildCount();i++){const x=find(g.getChildAt(i),label);if(x)return x;}}return null;}
 try{
  const thread=Java.use('android.app.ActivityThread').currentActivityThread();
  const activities=thread.getClass().getDeclaredField('mActivities');activities.setAccessible(true);
  const it=Java.cast(activities.get(thread),Java.use('java.util.Map')).values().iterator();
  while(it.hasNext()){const rec=it.next(),f=rec.getClass().getDeclaredField('activity');f.setAccessible(true);const a=f.get(rec);
   if(a){const current=Java.cast(a,Java.use('android.app.Activity'));if(!current.isFinishing()&&!current.isDestroyed())activity=Java.retain(current);}}
  check(!!activity,'activity');prefs.edit().remove(keys[0]).remove(keys[1]).commit();
  const layout=Java.use('android.widget.LinearLayout').$new(activity),Options=Java.use(P+'QuickFilterOptions');Options.addSettings(layout,activity);
  const toggle=find(layout,'下部フィルターの背景を黒にする');check(!!toggle&&!toggle.isChecked(),'black setting defaults off');
  const cls=Java.use('java.lang.Class'),panelClass=cls.forName(P+'ExtraQuickFilters$BottomControls',false,app.getClassLoader());
  const ctor=panelClass.getDeclaredConstructors().find(c=>c.getParameterTypes().length===3);check(!!ctor,'panel constructor');ctor.setAccessible(true);
  const panel=Java.cast(ctor.newInstance(Java.array('java.lang.Object',[activity,null,null])),Java.use('android.view.View'));
  const Color=Java.use('android.graphics.drawable.ColorDrawable');
  const update=panelClass.getDeclaredMethod('updateBackground',Java.array('java.lang.Class',[]));update.setAccessible(true);
  function redraw(){update.invoke(panel,Java.array('java.lang.Object',[]));}
  const initial=Java.cast(panel.getBackground(),Color).getColor();
  toggle.setChecked(true);redraw();check(prefs.getBoolean(keys[0],false),'setting saved');
  check(Java.cast(panel.getBackground(),Color).getColor()===-16777216,'black panel');
  prefs.edit().putBoolean(keys[1],true).commit();redraw();check(panel.getBackground()===null,'transparency takes precedence');
  toggle.setChecked(false);prefs.edit().putBoolean(keys[1],false).commit();redraw();
  check(Java.cast(panel.getBackground(),Color).getColor()===initial,'theme restored');
  resolve({version:pkg.slice(-3),checks});
 }catch(e){reject(Error(String(e.stack||e)));}finally{const e=prefs.edit();for(const [k,has,v] of old){if(has)e.putBoolean(k,v);else e.remove(k);}e.commit();}
})));}};
