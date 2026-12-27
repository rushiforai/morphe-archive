rpc.exports={test(){return new Promise((resolve,reject)=>Java.perform(()=>{
const app=Java.use('android.app.ActivityThread').currentApplication();if(!String(app.getPackageName()).includes('.haiagaru.')){reject('test app required');return;}
const loader=app.getClassLoader(),P='app.morphe.extension.chmate.',ObjectClass=Java.use('java.lang.Object').class;
const R=loader.loadClass(P+'RedIdAutoNg'),poster=loader.loadClass(P+'PosterHighlight').getDeclaredMethod('handle',Java.array('java.lang.Class',[ObjectClass]));
poster.setAccessible(true);
function handle(item){return Java.cast(poster.invoke(null,Java.array('java.lang.Object',[item])),Java.use('java.lang.Boolean')).booleanValue();}
const pref=app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0),key='autoNgRedIdExclusions',had=pref.contains(key),old=pref.getString(key,'');
Java.scheduleOnMainThread(()=>{try{
const anchor=Java.use('android.view.View').$new(app);
const menu=Java.use('android.widget.PopupMenu').$new(app,anchor).getMenu();
const item=menu.add.overload('int','int','int','java.lang.CharSequence').call(menu,0,0x7e484b02,0,'fixture');
const f=R.getDeclaredField('MENU_IDS');f.setAccessible(true);const targets=Java.cast(f.get(null),Java.use('java.util.Map'));targets.put(item,Java.use('java.lang.String').$new('FixtureExclusion00'));
pref.edit().putString(key,'ExistingFixture00').commit();if(!handle(item))throw Error('handler bypassed');let result=String(pref.getString(key,''));if(result!=='ExistingFixture00\nFixtureExclusion00')throw Error('literal append mismatch');handle(item);if(String(pref.getString(key,''))!==result)throw Error('duplicate added');if(!handle(item))throw Error('repeat handler');resolve({literalAdd:true,preservedExisting:true,duplicateIgnored:true,normalNgUntouched:true});
}catch(e){console.log('MENU_TEST_ERROR '+String(e.stack||e));reject(Error(String(e.stack||e)));}finally{const e=pref.edit();if(had)e.putString(key,old);else e.remove(key);e.commit();}});
}));}};
