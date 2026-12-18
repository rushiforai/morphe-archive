"""Offline Sync2ch request and response fixture for an isolated ChMate build."""
import subprocess
import sys
import time
from pathlib import Path

import frida

serial, version = sys.argv[1:3]
check_boards = "--boards" in sys.argv[3:]
package = "jp.co.airfront.android.a2chMate.haiagaru.synczeroreview" + version
def adb(*args):
    return subprocess.check_output(["adb", "-s", serial, *args], timeout=25)

adb("shell", "monkey", "-p", package, "1")
device = frida.get_device(serial, timeout=15)
for attempt in range(8):
    try:
        pid = int(adb("shell", "pidof", package).split()[0])
        session = device.attach(pid)
        break
    except (subprocess.CalledProcessError, frida.ProcessNotFoundError):
        if attempt == 7:
            raise
        time.sleep(1)
bridge = Path("build/frida-verification/frida-settings-ui-route.bundle.js").read_text(encoding="utf8").split("\n", 3)[3]
script = session.create_script(bridge + r"""
rpc.exports.checkhistory = (checkBoards) => new Promise((resolve, reject) => Java.perform(() => {
    try {
        const app = Java.use('android.app.ActivityThread').currentApplication();
        if (!String(app.getPackageName()).includes('.synczeroreview')) throw Error('Isolated APK required');
        const History = Java.use('app.morphe.extension.chmate.Sync2chHistory');
        const Snapshot = Java.use('app.morphe.extension.chmate.SikiSyncSnapshot');
        const Profiles = Java.use('app.morphe.extension.chmate.SettingsProfiles');
        const Prefs = Profiles.prefs(app);
        const boardKey = 'sync2chSelectedBoards';
        const oldBoards = Prefs.getStringSet(boardKey, null);
        const key = 'sync2chIncludeUnstarredHistory';
        const had = Prefs.contains(key);
        const restore = Prefs.getBoolean(key, false);
        const db = Java.use('android.database.sqlite.SQLiteDatabase').openDatabase.overload(
            'java.lang.String', 'android.database.sqlite.SQLiteDatabase$CursorFactory', 'int'
        ).call(Java.use('android.database.sqlite.SQLiteDatabase'), app.getDatabasePath('roidon.sqlite').getPath(), null, 0);
        const request = Java.use('java.io.StringWriter');
        const file = Java.use('java.io.File').$new(app.getCacheDir(), 'sync-zero-fixture.xml');
        const Build = Java.use('java.lang.String');
        const id = 1799800753;
        let board = null;
        let url = null;
        let inserted = false;
        let boardInserted = false;
        try {
            board = 'haiagaru_sync_zero_fixture';
            url = 'https://egg.5ch.io/test/read.cgi/' + board + '/' + id + '/';
            db.execSQL("INSERT INTO boards(name,server,title,category,is_external,flag) VALUES('haiagaru_sync_zero_fixture','egg.5ch.io','Sync fixture','Fixture',0,0)");
            boardInserted = true;
            const args = Java.array('java.lang.String', [board, String(id)]);
            const query = () => db.rawQuery('SELECT flag,read_count,access FROM bookmarks WHERE name=? AND created=?', args);
            const empty = () => {
                const row = query();
                try { return !row.moveToFirst(); } finally { row.close(); }
            };
            if (!empty()) throw Error('Fixture thread already exists');
            const out = Java.use('java.io.FileOutputStream').$new(file);
            try {
                const xml = '<sync2ch_response sync_number="1"><thread_group category="history"><thread s="a" url="' +
                    url + '" title="Haiagaru fixture" read="12" /></thread_group></sync2ch_response>';
                out.write.overload('[B').call(out, Build.$new(xml).getBytes('UTF-8'));
            } finally { out.close(); }
            Prefs.edit().remove(key).remove(boardKey).commit();
            const disabled = request.$new();
            History.write(disabled);
            History.receive(file);
            if (String(disabled.toString()) || !empty()) throw Error('Default OFF changed sync');
            Prefs.edit().putBoolean(key, true).commit();
            if (checkBoards) {
                const Boards = Java.use('app.morphe.extension.chmate.Sync2chBoards');
                const selected = Java.use('java.util.HashSet').$new();
                const str = (value) => Build.$new(value);
                selected.add(str('https://egg.5ch.io/test/read.cgi/unrelated/'));
                Prefs.edit().putStringSet(boardKey, selected).commit();
                History.receive(file);
                if (!empty() || Boards.allowsIncoming(url)) throw Error('Unselected board entered Sync2ch');
                const allowed = Java.use('java.util.HashSet').$new();
                allowed.add(str(url.substring(0, url.lastIndexOf('/', url.length - 2) + 1)));
                allowed.add(str('native:' + board));
                Prefs.edit().putStringSet(boardKey, allowed).commit();
                if (!Boards.allowsIncoming(url) || Boards.allowsIncoming('https://egg.5ch.io/test/read.cgi/unrelated/' + id + '/'))
                    throw Error('Board whitelist not enforced');
                const version = String(app.getPackageName()).slice(-3);
                const rowClass = Java.use({
                    '191': 'o.isReady', '226': 'o.MessageInflater', '242': 'o.TopLayoutDislike22'
                }[version]);
                const field = rowClass.class.getDeclaredField(version === '226' ? 'c' : 'd');
                field.setAccessible(true);
                const Unsafe = Java.use('sun.misc.Unsafe');
                const singleton = Unsafe.class.getDeclaredField('theUnsafe');
                singleton.setAccessible(true);
                const unsafe = Java.cast(singleton.get(null), Unsafe);
                const favorite = unsafe.allocateInstance(rowClass.class);
                const unrelated = unsafe.allocateInstance(rowClass.class);
                field.set(favorite, str(board));
                field.set(unrelated, str('unrelated'));
                const list = Java.use('java.util.ArrayList').$new();
                list.add(favorite);
                list.add(unrelated);
                Boards.filterFavorites(list);
                if (list.size() !== 1 || !favorite.equals(list.get(0))) throw Error('Native favorites selection was not respected');
            }
            inserted = true;
            History.receive(file);
            const row = query();
            try {
                const exists = row.moveToFirst();
                if (!exists || row.getInt(0) !== 0 || row.getInt(1) !== 12 || Number(row.getLong(2)) <= 0)
                    throw Error('History and read count were not restored at star zero');
            } finally { row.close(); }
            const enabled = request.$new();
            History.write(enabled);
            const sent = String(enabled.toString());
            if (!sent.includes('category="history"') || !sent.includes(url) || !sent.includes('read="12"'))
                throw Error('Unstarred history was not exported');
            Prefs.edit().remove(key).commit();
            const disabledWithHistory = request.$new();
            History.write(disabledWithHistory);
            if (String(disabledWithHistory.toString())) throw Error('Default OFF exported existing history');
            Prefs.edit().putBoolean(key, true).commit();
            db.execSQL("UPDATE bookmarks SET flag=3, read_count=30 WHERE name='haiagaru_sync_zero_fixture' AND created=" + id);
            History.receive(file);
            const existing = query();
            try {
                if (!existing.moveToFirst() || existing.getInt(0) !== 3 || existing.getInt(1) !== 30)
                    throw Error('Import changed an existing star or decreased read count');
            } finally { existing.close(); }
            const excluded = request.$new();
            History.write(excluded);
            if (String(excluded.toString()).includes(url)) throw Error('Starred thread exported as history');
            resolve('PASS default OFF, star zero import, read count, history export, existing star preserved');
        } finally {
            if (inserted) db.delete('bookmarks', 'name=? AND created=?', Java.array('java.lang.String', [board, String(id)]));
            if (boardInserted) db.delete("boards", "name=?", Java.array("java.lang.String", [board]));
            file.delete();
            db.close();
            if (oldBoards === null) Prefs.edit().remove(boardKey).commit();
            else Prefs.edit().putStringSet(boardKey, oldBoards).commit();
            if (had) Prefs.edit().putBoolean(key, restore).commit();
            else Prefs.edit().remove(key).commit();
        }
    } catch (error) { reject(error); }
}));
""")
try:
    script.on("message", lambda message, data: print(message, flush=True))
    script.load()
    print(version, script.exports_sync.checkhistory(check_boards))
finally:
    session.detach()
