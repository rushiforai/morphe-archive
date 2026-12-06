// Reporter builds only; no network, posting, NG deletion or preference changes.
rpc.exports = { test() { return new Promise((resolve,reject)=>Java.perform(()=>{
 try {
  const app=Java.use('android.app.ActivityThread').currentApplication();
  const pkg=String(app.getPackageName());
  if(!/\.reporter(191|226|242)$/.test(pkg))throw Error('Isolated reporter required');
  const R=Java.use('app.morphe.extension.chmate.NativeRegexCache');
  const a=R.compile.overload('java.lang.String').call(R,'a+');
  const b=R.compile.overload('java.lang.String').call(R,'a+');
  if(!a.equals(b)||!a.matcher('aaa').matches())throw Error('Pattern reuse/semantics');
  const L=Java.use('java.util.ArrayList'),S=Java.use('app.morphe.extension.chmate.NativeListSnapshot');
  const input=L.$new();input.add('keep');const copy=S.copy(input);input.clear();
  if(copy.size()!=1)throw Error('Diff snapshot changed');
  Java.use('app.morphe.extension.chmate.GifAutoFetch');
  Java.use('app.morphe.extension.chmate.NativeNgStore');
  resolve({package:pkg,checks:4,posted:false,settingsChanged:false});
 }catch(e){reject(String(e));}
 })); }};
