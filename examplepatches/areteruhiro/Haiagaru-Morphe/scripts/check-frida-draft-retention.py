"""Verify the native post-history writer with isolated Android stores and Frida."""
import pathlib
import subprocess
import sys
import time
import frida
import frida_tools

serial, version = sys.argv[1:]
assert version in ("191", "226", "242")
pkg = "jp.co.airfront.android.a2chMate.haiagaru.synczeroreview" + version
device = frida.get_device(serial, timeout=15)
subprocess.run(["adb", "-s", serial, "shell", "am", "force-stop", pkg], check=True)
pid = device.spawn([pkg])
session = device.attach(pid)
bridge = (pathlib.Path(frida_tools.__file__).parent / "bridges" / "java.js").read_text(encoding="utf8")
script = session.create_script(bridge + "\nconst Java=bridge;\n" + r"""
rpc.exports.checkretention = () => new Promise((resolve, reject) => Java.perform(() => {
    const app = Java.use('android.app.ActivityThread').currentApplication();
    const pkg = String(app.getPackageName());
    if (!/\.synczeroreview(191|226|242)$/.test(pkg)) return reject(Error('Isolated APK required'));
    const old = pkg.endsWith('191'), middle = pkg.endsWith('226');
    const Post = Java.use(old ? 'o.n7' : middle ? 'o.setBorderWidth' : 'jp.syoboi.a2chMate.postdata.PostData');
    const Store = Java.use(old ? 'o.n9' : middle ? 'o.getTileModeX' : 'o.PackageSignatureVerifier');
    const File = Java.use('java.io.File');
    const file = File.$new(app.getCacheDir(),'frida-draft-retention-'+Date.now()+'.json');
    const filePath = String(file.getAbsolutePath());
    const prefs = Java.use('android.preference.PreferenceManager').getDefaultSharedPreferences(app);
    const key = 'postDataListCount';
    const had = prefs.contains(key), original = prefs.getInt(key,100);
    const Wrapped = (old || middle) ? Java.registerClass({
        name: 'app.haiagaru.test.RetentionContext'+Date.now(),
        superClass: Java.use('android.content.ContextWrapper'),
        methods: {
            $init: [{returnType:'void',argumentTypes:['android.content.Context'],implementation:function(base){this.$super.$init(base);}}],
            getFileStreamPath: [{returnType:'java.io.File',argumentTypes:['java.lang.String'],
                implementation:function(name){
                    if (String(name) !== 'postDataList.json') throw Error('Unexpected file');
                    return File.$new(filePath);
                }}]
        }
    }) : null;
    const context = Wrapped ? Wrapped.$new(app) : null;
    const open = limit => context ? Store.$new.overload('android.content.Context','int').call(Store,context,limit) : Store.$new(file);
    const path = id => 'https://egg.5ch.io/test/read.cgi/android/' + (1799800400+id) + '/';
    const row = (id, body, sent) => {
        const timestamp = sent ? 1000+id : 0;
        if (!old) return Post.$new(path(id),'fixture','','',body,'',1234,timestamp,'','','');
        const data = Post.$new();
        data.l.value=path(id); data.b.value=body; data.f.value=1234; data.j.value=timestamp;
        return data;
    };
    const lookupName = old ? 'd' : middle ? 'a' : 'c';
    const writeName = old ? 'd' : middle ? 'c' : 'b';
    const lookup = store => store[lookupName].overload('java.lang.String');
    const hasBody = (data, body) => {
        if (!data) return false;
        const fields = data.getClass().getDeclaredFields();
        for (let i=0; i<fields.length; i++){
            if (String(fields[i].getType().getName()) !== 'java.lang.String') continue;
            fields[i].setAccessible(true);
            if (String(fields[i].get(data)) === body) return true;
        }
        return false;
    };
    try {
        for (const count of [0,1,3]) {
            file.delete();
            prefs.edit().putInt(key,count).commit();
            const store = open(count), write=store[writeName].overload(Post.$className);
            for (const [id,body,sent] of [[1,'draft-one',false],[2,'sent-old',true],[3,'draft-two',false],[4,'sent-new',true]]) {
                write.call(store, row(id,body,sent));
            }
            const persisted = open(count);
            const read = lookup(persisted);
            if (!hasBody(read.call(persisted,path(1)),'draft-one') || !hasBody(read.call(persisted,path(3)),'draft-two'))
                throw Error('Draft missing after reopening the native store, limit='+count);
            const field = Store.class.getDeclaredField(old ? 'd' : middle ? 'b' : 'e');
            field.setAccessible(true);
            const rows = Java.cast(field.get(persisted), Java.use('java.util.ArrayList'));
            let oldFound = false, newFound = false;
            for (let i = 0; i < rows.size(); i++) {
                oldFound = oldFound || hasBody(rows.get(i), 'sent-old');
                newFound = newFound || hasBody(rows.get(i), 'sent-new');
            }
            if (oldFound !== (count >= 2) || newFound !== (count >= 1))
                throw Error('Sent retention mismatch, limit='+count);
        }
        resolve('PASS limits 0/1/3: both drafts and their bodies persisted; only sent entries pruned');
    } catch (error) { reject(error); }
    finally {
        const edit = prefs.edit();
        if (had) edit.putInt(key,original); else edit.remove(key);
        edit.commit();
        file.delete();
    }
}));
""")
try:
    script.load()
    device.resume(pid)
    time.sleep(3)
    print(version, script.exports_sync.checkretention())
finally:
    session.detach()
