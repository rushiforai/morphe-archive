"""Exercise HOME star category projection and persisted manual placement, with no database writes."""
import pathlib, subprocess, sys, time
import frida, frida_tools
serial, version = sys.argv[1:]
assert version in ("226", "242")
pkg = "jp.co.airfront.android.a2chMate.haiagaru.synczeroreview" + version
device = frida.get_device(serial, timeout=15)
subprocess.run(["adb","-s",serial,"shell","am","force-stop",pkg],check=True)
pid = device.spawn([pkg])
session = device.attach(pid)
bridge=(pathlib.Path(frida_tools.__file__).parent/"bridges/java.js").read_text(encoding="utf8")
script=session.create_script(bridge+"\nconst Java=bridge;\n"+r"""
rpc.exports.checkstars=()=>new Promise((resolve,reject)=>Java.perform(()=>{
    try {
    const app=Java.use('android.app.ActivityThread').currentApplication();
    const pkg=String(app.getPackageName());
    if(!/\.synczeroreview(226|242)$/.test(pkg))return reject(Error('Isolated test package required'));
    const mid=pkg.endsWith('226');
    const O=Java.use('app.morphe.extension.chmate.HomeThreadOrder');
    const Row=Java.use(mid?'o.Yy2$open':'o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ');
    const Heading=Java.use(mid?'o.Yy2$write':'o.getAvailabilityStatus$RemoteActionCompatParcelizer');
    const Unsafe=Java.use('sun.misc.Unsafe');
    const f=Unsafe.class.getDeclaredField('theUnsafe');f.setAccessible(true);

    const field = name => {
        for(let c=Row.class;c!==null;c=c.getSuperclass()){
            try {const f=c.getDeclaredField(name);f.setAccessible(true);return f;}catch(e){}
        }
        throw Error(name);
    };
    const board = mid
        ? Java.use('jp.syoboi.a2chMate.client.BoardID').b('android')
        : Java.use('jp.syoboi.a2chMate.client.BoardID$RemoteActionCompatParcelizer').c('android');
    const row=mid ? Java.cast(f.get(null),Unsafe).allocateInstance(Row.class) : Row.$new(0, 'Star placement fixture', board, 1799801201, 17, 17, 11, Date.now(), 0, 0, 0, 0, null, null);
    field(mid?'b':'e').set(row,board);
    field(mid?'g':'b').setLong(row,1799801201);
    const star=field(mid?'c':'h');
    const rate=n=>mid?star.setByte(row,n):star.setInt(row,n);
    const p=app.getSharedPreferences('haiagaru.home-thread-order',0);
    const keys=['order:102','categories:102','favoriteCategoryOverrides'];
    const previous=keys.map(k=>p.getString(k,null));
    const head0=Heading.$new('☆');
    const head3=Heading.$new('★★★');
    const other=Heading.$new('履歴');
    const list=Java.use('java.util.ArrayList');
    const listOf=items=>{const r=list.$new();for(const item of items)r.add(item);return r;};
    const apply=rows=>O.apply.overload('java.util.List','int').call(O,rows,102);
    const id=String(O.key(row));
    const section=String(head0.getClass().getName())+'\n☆';
    function place(base){
        p.edit().putString(keys[0],JSON.stringify([id]))
          .putString(keys[1],JSON.stringify({[id]:section}))
          .putString(keys[2],JSON.stringify(base===null?{}:{[id]:base})).commit();
    }
    function below(rows,heading){
        const i=rows.indexOf(row);
        return i>0 && rows.get(i-1).equals(heading);
    }
    try{
        rate(2); place(2);
        if(!below(apply(listOf([head0,head3,row])),head0))throw Error('Manual position was lost before any rating change');
        rate(3);
        if(!below(apply(listOf([head0,head3,row])),head3))throw Error('Manual position overrode the current native rating');
        if(JSON.parse(String(p.getString(keys[1],'{}')))[id]!==undefined)throw Error('Stale placement persisted');
        place(null);
        if(!below(apply(listOf([head0,other,row])),other))throw Error('Old star-zero placement survived promotion');
        resolve('PASS manual placement, native rating change, old ☆ placement migration');
    }catch(e){reject(e);}
    finally{
        const edit=p.edit();keys.forEach((key,i)=>previous[i]===null?edit.remove(key):edit.putString(key,previous[i]));edit.commit();
    }
    } catch (error) { reject(error); }
}));
""")
try:
    script.on('message', lambda msg, data: print(msg, flush=True))
    script.load()
    device.resume(pid)
    time.sleep(3)
    print(version, script.exports_sync.checkstars())
finally:
    session.detach()
