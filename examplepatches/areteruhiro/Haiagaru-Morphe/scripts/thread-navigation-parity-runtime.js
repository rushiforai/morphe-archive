/* Check routing boundaries without issuing requests. */
rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>{
 try{
  const app=Java.use('android.app.ActivityThread').currentApplication(),pkg=String(app.getPackageName());
  if(!/^app[.]haiagaru[.]verify[.]parityaudit(191|226|242)$/.test(pkg))throw Error('isolated package required');
  const loader=app.getClassLoader(), S=Java.use('java.lang.String'), F=Java.use('java.io.File');
  const A=Java.use('java.lang.Class').forName('app.morphe.extension.chmate.ArchivedThreadImporter',false,loader);
  const H=Java.use('java.lang.Class').forName('app.morphe.extension.chmate.Haiagaru',false,loader);
  const talk=A.getDeclaredMethod('isTalkThreadUrl',Java.array('java.lang.Class',[S.class]));
  const load=H.getDeclaredMethod('loadLiveTalkDat',Java.array('java.lang.Class',[S.class,F.class]));
  talk.setAccessible(true);load.setAccessible(true);
  const B=Java.use('java.lang.Boolean');
  const isTalk=url=>Java.cast(talk.invoke(null,Java.array('java.lang.Object',[S.$new(url)])),B).booleanValue();
  const file=F.$new(app.getCacheDir(),'unused-parity-destination.dat'),checks=[];
  function check(ok,label){if(!ok)throw Error(label);checks.push(label);}
  for(const url of ['https://talk.jp/boards/news/1790000000','https://talk.jp/test/read.cgi/news/1790000000/'])
   check(isTalk(url),'Talk route recognized');
  for(const url of ['https://egg.5ch.io/test/read.cgi/android/1790000000/','https://bbs.eddibb.cc/test/read.cgi/liveedge/1790000000/']){
   check(!isTalk(url),'non-Talk route retained');
   check(!Java.cast(load.invoke(null,Java.array('java.lang.Object',[S.$new(url),file])),B).booleanValue(),'non-Talk does not use Talk downloader');
  }
  check(!file.exists(),'no file created for non-Talk routes');
  resolve({checks,networkRequests:0});
 }catch(e){reject(Error(String(e.stack||e)));}
}));}};
