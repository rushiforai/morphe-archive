// Native Sync2ch importer fixture, entirely offline on the isolated 242 app.
rpc.exports.test = mode => new Promise((resolve, reject) => Java.perform(() => Java.scheduleOnMainThread(() => {
    const app = Java.use('android.app.ActivityThread').currentApplication();
    if (!String(app.getPackageName()).endsWith('.reporter242')) return reject(Error('Isolated 242 required'));
    try {
        const importer = Java.use('o.BatchResultToken').$new(app, Java.use('o.getConnectionResult$read').$new());
        function field(object, name) {
            const field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }
        const repository = Java.cast(field(importer, 'a').get(importer), Java.use('o.initView'));
        const manager = Java.cast(field(repository, 'f').get(repository), Java.use('o.VN21'));
        const id = mode === 'baseline' ? 1890000011 : 1890000013;
        const otherId = 1890000012;
        const address = 'https://egg.5ch.io/test/read.cgi/android/' + id + '/';
        const urlInfo = Java.use('jp.syoboi.a2chMate.client.BBSUrlInfo');
        const url = urlInfo.d.overload('java.lang.String').call(urlInfo, address);
        const boardType = Java.use('jp.syoboi.a2chMate.client.BoardID');
        const board = Java.cast(Java.cast(field(url, 'c').get(url), Java.use('o.zzbvt')).getValue(), boardType);
        const cache = manager.b.overload(boardType.$className).call(manager, board);
        const read = manager.a.overload(boardType.$className, 'long', 'int');
        const set = cache.c.overload('long', 'int');
        const rowType = Java.use('o.setSkipInvisiable$r8lambdavCwjfXDiSGcirCy4I008VOiJ_lw');
        const parser = Java.use('android.util.Xml').newPullParser();
        parser.setInput(Java.use('java.io.StringReader').$new('<thread/>'));
        parser.nextTag();
        const row = rowType.$new(parser);
        field(row, 'd').set(row, 'a');
        field(row, 'h').set(row, address);
        field(row, 'j').set(row, 'Sync2ch unread badge fixture');
        field(row, 'c').setInt(row, 12);
        field(row, 'a').setInt(row, 2);
        field(row, 'e').setInt(row, 0);
        const apply = importer.c.overload(rowType.$className, 'int');
        const sql = Java.use('android.database.sqlite.SQLiteDatabase');
        const database = sql.openDatabase.overload('java.lang.String', 'android.database.sqlite.SQLiteDatabase$CursorFactory', 'int').call(sql,
            String(app.getDatabasePath('roidon.sqlite').getPath()), null, 1);
        const args = Java.array('java.lang.String', [String(board.toString()), String(id)]);
        const checks = [];
        function require(value, label) { if (!value) throw Error(label); checks.push(label); }
        function counts() {
            const cursor = database.rawQuery('SELECT read_count,server_res_count FROM bookmarks WHERE name=? AND created=?', args);
            try { return cursor.moveToFirst() ? [cursor.getInt(0), cursor.getInt(1)] : null; }
            finally { cursor.close(); }
        }
        function after(ms, next) {
            setTimeout(() => Java.perform(() => Java.scheduleOnMainThread(() => {
                try { next(); } catch (error) { database.close(); reject(error); }
            })), ms);
        }
        try {
            require(counts() === null, 'fixture bookmark is unused');
            apply.call(importer, row, 1);
            require(counts()[0] === 2 && counts()[1] === 12, 'native import stores 10 unread');
            after(150, () => {
                set.call(cache, id, 2);
                set.call(cache, otherId, 7);
                field(row, 'd').set(row, 'u');
                field(row, 'a').setInt(row, 12);
                apply.call(importer, row, 1);
                require(counts()[0] === 12 && counts()[1] === 12, 'native import persists all read');
                after(300, () => {
                    const effective = read.call(manager, board, id, counts()[0]);
                    require(effective === (mode === 'baseline' ? 2 : 12),
                        mode === 'baseline' ? 'stale HOME count reproduced' : 'HOME uses the synced count');
                    require(read.call(manager, board, otherId, 11) === 7, 'unrelated cached read state preserved');
                    database.close();
                    resolve(checks);
                });
            });
        } catch (error) { database.close(); reject(error); }
    } catch (error) { reject(error); }
})));
