rpc.exports.check=()=>new Promise(resolve=>Java.perform(()=>Java.scheduleOnMainThread(()=>{try{
const H=Java.use('app.morphe.extension.chmate.Haiagaru'),c=H.applicationContextForExtension(),pkg=String(c.getPackageName()),v=pkg.slice(-3),old=v==='191',mid=v==='226';let checks=[];
function ok(x,n){if(!x)throw Error(n);checks.push(n);}
const P=Java.use(old||mid?'jp.syoboi.a2chMate.Prefs':'jp.syoboi.a2chMate.prefs.Prefs');let option;
if(old||mid){let f=P.class.getDeclaredField(old?'ax':'bc');f.setAccessible(true);option=f.get(null);}else option=P.at();
let readers=[];for(let m of P.class.getDeclaredMethods()){let ps=m.getParameterTypes();if(Java.use('java.lang.reflect.Modifier').isStatic(m.getModifiers())&&String(m.getReturnType().getName())==='int'&&ps.length===1&&ps[0].equals(option.getClass()))readers.push(m);}
ok(readers.length===1,'unique native preference reader '+readers.length);readers[0].setAccessible(true);let value=Number(readers[0].invoke(null,Java.array('java.lang.Object',[option])));ok(value===0||value===1,'native saved mode '+value);
const F=Java.use(old?'o.pa':'jp.syoboi.a2chMate.ui.reslist.ResListFragment');let command=F.class.getMethod(old||mid?'a':'d',Java.array('java.lang.Class',[Java.use('java.lang.Integer').TYPE.value]));ok(command!==null,'native display command available');
const I=Java.use('app.morphe.extension.chmate.ThreadDisplayInheritance');ok(I.class.getMethod('resume',Java.array('java.lang.Class',[Java.use('java.lang.Object').class]))!==null,'extension entry retained');
const prefs=c.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config',0);ok(prefs!==null,'shared settings available');
let fragments=[];Java.choose(old?'o.pa':'jp.syoboi.a2chMate.ui.reslist.ResListFragment',{onMatch(x){try{if(x.getView()!==null)fragments.push(Java.retain(x));}catch(e){}},onComplete(){}});
let details=[];for(let f of fragments)details.push({resumed:f.isResumed(),shown:f.getView().isShown()});
const active=fragments.find(f=>f.isResumed()&&f.getView().isShown());
if(!active){resolve({version:v,passed:checks,fragments:details,error:'No active reader'});return;}
const key='inheritThreadDisplayOrder',had=prefs.contains(key),saved=prefs.getBoolean(key,false);
const mapField=I.class.getDeclaredField('APPLIED');mapField.setAccessible(true);const map=Java.cast(mapField.get(null),Java.use('java.util.Map'));
let setter=null;for(let m of P.class.getDeclaredMethods()){let ps=m.getParameterTypes();if(Java.use('java.lang.reflect.Modifier').isStatic(m.getModifiers())&&String(m.getReturnType().getName())==='void'&&ps.length===2&&ps[0].equals(option.getClass())&&String(ps[1].getName())==='int'){if(setter!==null)throw Error('ambiguous setter');setter=m;}}
if(setter===null)throw Error('no native setter');setter.setAccessible(true);
function setMode(n){setter.invoke(null,Java.array('java.lang.Object',[option,Java.use('java.lang.Integer').valueOf(n)]));}
const nativeCommand=F[old||mid?'a':'d'].overload('int');let invoked=[];
nativeCommand.implementation=function(n){invoked.push(n);return nativeCommand.call(this,n);};
try{
 prefs.edit().putBoolean(key,true).commit();
 for(let mode of [0,1]){setMode(mode);map.remove(active);I.resume(active);ok(invoked[invoked.length-1]===(mode===0?300:301),'inherit native command '+mode);ok(map.containsKey(active),'successful apply tracked '+mode);let n=invoked.length;I.resume(active);ok(invoked.length===n,'no repeat apply '+mode);}
 prefs.edit().putBoolean(key,false).commit();map.remove(active);let n=invoked.length;I.resume(active);ok(invoked.length===n,'OFF leaves native mode alone');
}finally{
 nativeCommand.implementation=null;setMode(value);command.invoke(active,Java.array('java.lang.Object',[Java.use('java.lang.Integer').valueOf(value===0?300:301)]));map.remove(active);
 let edit=prefs.edit();if(had)edit.putBoolean(key,saved);else edit.remove(key);edit.commit();
}
resolve({version:v,passed:checks,fragments:details,restored:true});
}catch(e){resolve({error:String(e),stack:e.stack});}})));
