/* Inspect the actual settings view trees in an isolated build. */
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{
 try {
  const app=Java.use('android.app.ActivityThread').currentApplication();
  if(!/^app[.]haiagaru[.]verify[.]parityaudit(191|226|242)$/.test(String(app.getPackageName())))throw Error('isolated package required');
  let activity;
  Java.choose('app.morphe.extension.chmate.HaiagaruSettingsActivity',{onMatch(a){if(!a.isFinishing())activity=Java.retain(a);},onComplete(){}});
  if(!activity)throw Error('settings activity not open');
  const H=Java.use('app.morphe.extension.chmate.Haiagaru'),G=Java.use('android.view.ViewGroup'),S=Java.use('android.widget.Switch'),
   B=Java.use('android.widget.Button'),Spinner=Java.use('android.widget.Spinner'),Edit=Java.use('android.widget.EditText');
  const categories='GENERAL LANGUAGE TABLET NOTIFICATIONS EXTERNAL DISPLAY THEME POSTING MEDIA UPLOAD SOCIAL CHECKER NG HISTORY ARCHIVE BACKUP ADVANCED EXPERT'.split(' '),catalog={};
  for(const category of categories){
   const root=H.settingsCategory(activity,category),rows=[],controls=[];
   function visit(v,path){
    if(S.class.isInstance(v)){const s=Java.cast(v,S);rows.push({label:String(s.getText()),checked:s.isChecked(),enabled:s.isEnabled(),visibility:s.getVisibility()});}
    else if(B.class.isInstance(v)){const b=Java.cast(v,B);controls.push({type:'button',label:String(b.getText()),enabled:b.isEnabled(),visibility:b.getVisibility()});}
    else if(Spinner.class.isInstance(v)){const s=Java.cast(v,Spinner),a=s.getAdapter(),items=[];if(a)for(let i=0;i<a.getCount();i++)items.push(String(a.getItem(i)));controls.push({type:'spinner',items,selected:s.getSelectedItemPosition(),enabled:s.isEnabled()});}
    else if(Edit.class.isInstance(v)){const e=Java.cast(v,Edit);controls.push({type:'input',hint:String(e.getHint()||''),enabled:e.isEnabled()});}
    if(G.class.isInstance(v)){const g=Java.cast(v,G);for(let i=0;i<g.getChildCount();i++)visit(g.getChildAt(i),path+'/'+i);}
   }
   visit(root,'');catalog[category]=rows;catalog[category+'_controls']=controls;
  }
  resolve({version:String(app.getPackageName()).slice(-3),catalog});
 }catch(e){reject(Error(String(e.stack||e)));}
})));}};
