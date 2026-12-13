// Only isolated reporter packages. No network or saved user rows are used.
rpc.exports.verify = () => new Promise((resolve, reject) => Java.perform(() => {
    Java.scheduleOnMainThread(() => {
        try { resolve(verify()); }
        catch (error) { reject(Error(String(error.stack || error))); }
    });
}));

function verify() {
    const J = name => Java.use(name);
    const app = J('android.app.ActivityThread').currentApplication();
    const pkg = String(app.getPackageName());
    const version = pkg.match(/\.haiagaru\.reporter(191|226|242)$/)?.[1];
    if (!version) throw Error('Isolated reporter package required');
    const ext = 'app.morphe.extension.chmate.';
    const del = J(ext + 'PostedHistoryDeletion');
    const order = J(ext + 'HomeThreadOrder');
    const preferences = app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config', 0);
    const key = 'keepBrowsingHistoryOnPostedThreadDelete';
    const hadValue = preferences.contains(key);
    const prior = preferences.getBoolean(key, false);
    const SQLite = J('android.database.sqlite.SQLiteDatabase');
    const id = 1790814419;
    const info = J(ext + 'OpenTabsRefresh').parseInfo(app, 'https://egg.5ch.io/test/read.cgi/android/' + id + '/');
    const modern = version === '242';
    const old = version === '191';
    const board = old ? Java.cast(info, J('jp.syoboi.a2chMate.client.BBSUrlInfo')).h()
        : modern ? Java.cast(field(info, 'c'), J('o.zzbvt')).getValue()
        : Java.cast(field(info, 'd'), J('o.trN')).e();
    const name = String(Java.cast(board, J('java.lang.Object')).toString());
    const table = old ? J('o.nh').e() : modern ? J('o.setLayoutParams').b(app) : J('o.GNkYhp').c();
    const postedHome = J('java.lang.Object').$new();
    const readHome = J('java.lang.Object').$new();
    order.selected(postedHome, 104);
    order.selected(readHome, 103);
    let postedSource = postedHome;
    if (modern) {
        const args = J('android.os.Bundle').$new();
        del.markDialog(args, postedHome);
        if (!args.getBoolean(key)) throw Error('242 dialog arguments lost the source mode');
        const map = J('java.util.HashMap').$new();
        map.put(J('java.lang.String').$new(key), J('java.lang.Boolean').TRUE.value);
        postedSource = J('java.lang.Object').$new();
        del.bindDialog(postedSource, J('o.isUserConsentSet').$new(map));
        order.selected(postedHome, 103);
    }
    const db = SQLite.openDatabase.overload('java.lang.String','android.database.sqlite.SQLiteDatabase$CursorFactory','int')
        .call(SQLite, String(app.getDatabasePath('roidon.sqlite').getPath()), null, 0);
    const criteria = Java.array('java.lang.String', [name, String(id)]);
    function snapshot() {
        const cursor = db.rawQuery('SELECT title,access,posted,res_count,read_count,flag FROM bookmarks WHERE name=? AND created=?', criteria);
        try {
            return cursor.moveToFirst() ? [String(cursor.getString(0)), Number(cursor.getLong(1)),
                Number(cursor.getLong(2)), cursor.getInt(3), cursor.getInt(4), cursor.getInt(5)] : null;
        } finally { cursor.close(); }
    }
    let inserted = false;
    try {
        if (snapshot()) throw Error('Refusing to overwrite an existing thread');
        const title = 'Haiagaru isolated posted-history deletion';
        const Long = J('java.lang.Long'), StringClass = J('java.lang.String');
        const now = Date.now();
        db.execSQL('INSERT INTO bookmarks(name,created,title,access,posted,res_count,read_count,flag) VALUES(?,?,?,?,?,17,11,1)',
            Java.array('java.lang.Object',[StringClass.$new(name),Long.valueOf(id),StringClass.$new(title),Long.valueOf(now),Long.valueOf(now)]));
        inserted = true;
        preferences.edit().remove(key).apply();
        if (del.remove(postedSource, table, board, id) || snapshot()[2] !== now) throw Error('Default OFF must use native deletion');
        preferences.edit().putBoolean(key, true).apply();
        if (del.remove(readHome, table, board, id) || snapshot()[2] !== now) throw Error('Browsing-history delete must use native deletion');
        if (!del.remove(postedSource, table, board, id)) throw Error('Posted-history action not accepted');
        const result = snapshot();
        if (JSON.stringify(result) !== JSON.stringify([title, now, 0, 17, 11, 1])) {
            throw Error('Only the posted timestamp should be cleared: ' + JSON.stringify(result));
        }
        const checks = {version, defaultOff: true, browsingActionUnchanged: true,
            postedTimestampCleared: true, browsingRecordPreserved: true};
        if (modern) {
            verifyTimeHeadings(preferences, board, id, now);
            checks.emptyTimeHeadingRemoved = true;
        }
        return checks;
    } finally {
        if (inserted) db.delete('bookmarks', 'name=? AND created=?', criteria);
        db.close();
        const editor = preferences.edit();
        if (hadValue) editor.putBoolean(key, prior);
        else editor.remove(key);
        editor.apply();
    }
}

function verifyTimeHeadings(preferences, board, id, now) {
    const J = name => Java.use(name);
    const history = J('app.morphe.extension.chmate.BrowsingHistory');
    const key = 'groupBrowsingHistoryByBoard';
    const hadValue = preferences.contains(key);
    const previous = preferences.getBoolean(key, true);
    const Row = J('o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ');
    const Header = J('o.getAvailabilityStatus$RemoteActionCompatParcelizer');
    const source = J('java.util.ArrayList').$new();
    const removed = Header.$new('1分前');
    const retained = Header.$new('2分前');
    const row = thread => Row.$new(0, 'Isolated heading fixture', board, thread, 17, 17, 11, now, 0, 0, 0, 0, null, null);
    source.add(removed);
    source.add(row(id));
    source.add(retained);
    const neighbor = row(id + 1);
    source.add(neighbor);
    try {
        preferences.edit().putBoolean(key, true).apply();
        const display = history.transform(source, 103);
        if (!display.contains(removed) || !display.contains(retained)) throw Error('Fixture headings were not displayed');
        history.removeDeletedHistoryThread(String(Java.cast(board, J('java.lang.Object')).toString()), id, now);
        if (!display.contains(removed) || !display.contains(retained) || !display.contains(neighbor)) {
            throw Error('A submitted snapshot was modified in place');
        }
        const refreshed = history.transform(source, 103);
        if (refreshed.contains(removed) || !refreshed.contains(retained) || !refreshed.contains(neighbor))
            throw Error('Refresh did not remove only the now-empty time heading');
    } finally {
        const editor = preferences.edit();
        if (hadValue) editor.putBoolean(key, previous);
        else editor.remove(key);
        editor.apply();
    }
}

function field(target, name) {
    const member = target.getClass().getDeclaredField(name);
    member.setAccessible(true);
    return member.get(target);
}
