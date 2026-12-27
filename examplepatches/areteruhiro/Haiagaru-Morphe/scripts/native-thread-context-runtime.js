// Read-only native context and Intent preparation. No posting, NG registration or sending.
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>Java.scheduleOnMainThread(()=>{let prefs,had,old,fragmentForCleanup,position;try{
 const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());if(!pkg.includes('.haiagaru.'))throw Error('isolated app required');
 const version=String(app.getPackageManager().getPackageInfo(pkg,0).versionName.value),Extra=Java.use('app.morphe.extension.chmate.ExtraQuickFilters'),Context=Java.use('app.morphe.extension.chmate.NativeThreadContext');
 const f=Extra.class.getDeclaredField('OWNERS');f.setAccessible(true);const refs=Java.cast(f.get(null),Java.use('java.util.List'));let fragment,activity;
 function call(o,name){return Extra.call(o,name,Java.array('java.lang.Class',[]),Java.array('java.lang.Object',[]));}
 for(let i=0;i<refs.size();i++){const raw=Java.cast(refs.get(i),Java.use('java.lang.ref.WeakReference')).get();if(!raw)continue;const view=call(raw,'getView'),root=view&&Java.cast(view,Java.use('android.view.View'));if(root&&root.isShown()&&root.hasWindowFocus()){fragment=raw;activity=Java.cast(call(raw,'getActivity'),Java.use('android.app.Activity'));}}
 if(!fragment)throw Error('visible thread required');const checks=[];
 function check(ok,label){if(!ok)throw Error(label);checks.push(label);}
 function field(obj,name){const x=obj.getClass().getDeclaredField(name);x.setAccessible(true);return x.get(obj);}
 const Frame=Java.use('android.widget.FrameLayout'),ListView=Java.use('android.widget.ListView'),filters=Java.use('app.morphe.extension.chmate.FilterPosition'),unattached=Frame.$new(activity),hidden=ListView.$new(activity);hidden.setVisibility(8);unattached.addView(hidden);
 check(filters.findList(unattached)===null,'active-list lookup ignores a hidden list');check(filters.findListForBinding(unattached).equals(hidden),'binding lookup can attach before first layout');
 const board=Context.board(fragment,version),url=String(Context.url(board,version,1)),uri=Java.use('android.net.Uri').parse(url),segments=uri.getPathSegments();check(board!==null&&segments.size()>=4,'native board resolves current thread');
 const five=String(segments.get(0))==='test',bbs=String(segments.get(0))==='bbs';
 check((five||bbs)&&String(segments.get(1))==='read.cgi','native read.cgi shape retained');
 const searchClass=app.getClassLoader().loadClass('app.morphe.extension.chmate.HissiWacchoiSearchController');
 const toolbar=searchClass.getDeclaredMethod('toolbarIntent',Java.array('java.lang.Class',[Java.use('android.app.Activity').class,Java.use('java.lang.Object').class,Java.use('java.lang.Boolean').TYPE.value]));toolbar.setAccessible(true);
 function intentFor(f,upper){return Java.cast(toolbar.invoke(null,Java.array('java.lang.Object',[activity,f,Java.use('java.lang.Boolean').valueOf(upper)])),Java.use('android.content.Intent'));}
 for(const upper of [false,true]){const intent=intentFor(fragment,upper);
  if(five){check(String(intent.getStringExtra('haiagaru.wacchoi.host'))===String(uri.getHost()),'toolbar host '+upper);check(String(intent.getStringExtra('haiagaru.wacchoi.board'))===String(segments.get(2)),'toolbar board '+upper);}
  else check(!intent.hasExtra('haiagaru.wacchoi.host')&&!intent.hasExtra('haiagaru.wacchoi.board'),'unsupported board does not become a 5ch board');
  check(String(intent.getStringExtra('app.morphe.extension.chmate.WACCHOI_HALF'))===(upper?'upper':'lower'),'toolbar half '+upper);}
 const plain=intentFor(null,true);check(!plain.hasExtra('haiagaru.wacchoi.host')&&!plain.hasExtra('haiagaru.wacchoi.board'),'generic search has no unrelated board');
 const Position=Java.use('app.morphe.extension.chmate.ReadingPosition'),sessions=Position.class.getDeclaredField('SESSIONS');sessions.setAccessible(true);
 const key='readingPositionRecovery';prefs=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0);had=prefs.contains(key);old=prefs.getBoolean(key,false);position=Position;fragmentForCleanup=fragment;
 prefs.edit().putBoolean(key,true).commit();Position.register(fragment);
 const session=Java.cast(sessions.get(null),Java.use('java.util.Map')).get(fragment);check(session!==null,'position observer attached with recovery enabled');
 const method=session.getClass().getDeclaredMethod('anchor',Java.array('java.lang.Class',[]));method.setAccessible(true);const anchor=method.invoke(session,Java.array('java.lang.Object',[]));check(anchor!==null,'visible response anchor resolved');
 check(String(field(anchor,'url'))===url.replace(/\/1\/?$/,'/'),'position anchor uses same thread URL');
 const shared=Java.use('app.morphe.extension.chmate.ProgrammableNgController').captureSharedReportSource(activity),rows=Java.cast(shared[0],Java.use('java.util.List'));check(rows.size()>0,'shared-NG source contains displayed thread responses');
 check(String(shared[1]).includes('/'+String(segments.get(2))+'/'),'shared-NG source board agrees with toolbar');
 resolve({version,checks:checks.length,passed:checks});
}catch(e){console.log('THREAD_CONTEXT_ERROR '+String(e.stack||e));reject(Error(String(e.stack||e)));}
 finally{if(prefs){const e=prefs.edit();if(had)e.putBoolean('readingPositionRecovery',old);else e.remove('readingPositionRecovery');e.commit();if(position&&fragmentForCleanup)position.register(fragmentForCleanup);}}
 })));}};
