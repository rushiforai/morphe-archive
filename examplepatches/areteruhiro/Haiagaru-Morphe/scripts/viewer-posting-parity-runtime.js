rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
 try {
  const app=Java.use('android.app.ActivityThread').currentApplication();
  if(!/^app[.]haiagaru[.]verify[.]parityaudit(191|226|242)$/.test(String(app.getPackageName())))throw Error('isolated package required');
  let activity;Java.choose('app.morphe.extension.chmate.HaiagaruSettingsActivity',{onMatch(a){if(!a.isFinishing())activity=Java.retain(a);},onComplete(){}});
  if(!activity)throw Error('settings activity not open');
  const H=Java.use('app.morphe.extension.chmate.Haiagaru'),G=Java.use('android.view.ViewGroup'),S=Java.use('android.widget.Switch'),V=Java.use('android.view.View');
  const prefs=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0),checks=[];
  function check(ok,label){if(!ok)throw Error(label);checks.push(label);}
  function find(v,label){if(S.class.isInstance(v)&&String(Java.cast(v,S).getText())===label)return Java.cast(v,S);
   if(G.class.isInstance(v)){const g=Java.cast(v,G);for(let i=0;i<g.getChildCount();i++){const x=find(g.getChildAt(i),label);if(x)return x;}}return null;}
  const warning='「端末情報以外にも何か書いてください」を非表示',bottom='画像ビューア下部の「共有・保存・回転」を隠す';
  for(const [category,label,key,initial] of [['POSTING',warning,'hideDeviceInfoOnlyWarning',true],['MEDIA',bottom,'imageViewerHideBottomActions',false]]){
   const had=prefs.contains(key),old=prefs.getBoolean(key,initial),control=find(H.settingsCategory(activity,category),label);
   check(!!control,category+' switch exists');check(control.isEnabled(),category+' switch enabled');
   try{
    for(const state of [false,true]){
     control.setChecked(state);check(prefs.getBoolean(key,initial)===state,category+' saves '+state);
     if(category==='POSTING')check(H.hideDeviceInfoOnlyWarning()===state,'warning use site '+state);
     else {const view=V.$new(activity),R=Java.use('app.morphe.extension.chmate.ImageViewerRotationButton');
      check(R.hideBottomActions(view)===state,'bottom action use site '+state);
      check(view.getVisibility()===(state?8:0),'bottom visibility '+state);}
     check(find(H.settingsCategory(activity,category),label).isChecked()===state,category+' reopens '+state);
    }
   }finally{control.setChecked(old);const e=prefs.edit();if(had)e.putBoolean(key,old);else e.remove(key);e.commit();}
  }
  resolve({checks});
 }catch(e){reject(Error(String(e.stack||e)));}
})));}};
