// Run test(mode, "fixed") in an isolated reporter191 or reporter226 app.
// Open the corresponding HOME tab before running the fixture, including 104 (post history).
// The fixture uses the native deletion callback and removes its own test row.
rpc.exports.test = (expectedMode, expectation) => new Promise((resolve, reject) => Java.perform(() => {
    const J = name => Java.use(name);
    const app = J('android.app.ActivityThread').currentApplication();
    const packageName = String(app.getPackageName());
    const version = packageName.slice(-3);
    const old = version === '191';
    if (!/\.haiagaru\.reporter(191|226)$/.test(packageName)) {
        return reject(Error('Isolated 191 or 226 app required'));
    }
    const H = 'app.morphe.extension.chmate.';
    const History = J(H + 'BrowsingHistory');
    const Order = J(H + 'HomeThreadOrder');
    const Subjects = J(H + 'FavoriteThreads');
    const Home = J(old ? 'o.r8lambdaTb_p0z6z2AqSZIga1YhmAVmiTPk' : 'jp.syoboi.a2chMate.fragment.HomeFragment');
    const Adapter = J(old ? 'o.r8lambdaXZREaGE4vvLAA2ZOtsKBd3knAPA' : 'o.bea1');
    const Wrap = J(old ? 'o.onAdDisplayed$setBackgroundResource' : 'o.Yy2$CheckResult');
    const Row = J(old ? 'o.onAdDisplayed$setIcon' : 'o.Yy2$open');
    const Board = J(old ? 'jp.syoboi.a2chMate.client.BBSUrlInfo$BoardID' : 'jp.syoboi.a2chMate.client.BoardID');
    const List = J('java.util.List');
    const ArrayList = J('java.util.ArrayList');
    const Str = J('java.lang.String');
    const Long = J('java.lang.Long');
    const SQLite = J('android.database.sqlite.SQLiteDatabase');
    const System = J('java.lang.System');
    const get = (cls, key) => { const f = cls.getDeclaredField(key); f.setAccessible(true); return f; };
    const checks = [];
    const id = 1790813000 + Number(expectedMode) * 10;
    const when = Date.now() - 60_000;
    const title = 'Haiagaru isolated delete fixture ' + id;
    const rowKey = row => String(Order.key(row));
    let db, board, adapter, home, slotList = [], tracked, removedTracker;
    let ownedBookmark = false;
    let postHistoryRows = null;
    let removedTimeHeading = null, retainedTimeHeading = null;
    const preferences = app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config', 0);
    const groupKey = 'groupBrowsingHistoryByBoard';
    const hadGrouping = preferences.contains(groupKey);
    const grouped = preferences.getBoolean(groupKey, true);
    function check(ok, label) {
        if (!ok) throw Error(label);
        checks.push(label);
    }
    function usingMain(callback) { Java.scheduleOnMainThread(callback); }
    function scopeRows(visible) {
        const list = Java.cast(visible, List);
        const keys = [];
        for (let i = 0; i < list.size(); i++) keys.push(rowKey(list.get(i)));
        return keys;
    }
    function boardAt(url) {
        const info = J(H + 'OpenTabsRefresh').parseInfo(app, url);
        if (old) return Java.cast(info, J('jp.syoboi.a2chMate.client.BBSUrlInfo')).h();
        return Java.cast(get(info.getClass(), 'd').get(info), J('o.trN')).e();
    }
    function countBookmark() {
        const cursor = db.rawQuery('SELECT count(*) FROM bookmarks WHERE name=? AND created=?',
            Java.array('java.lang.String', [String(Java.cast(board, J('java.lang.Object')).toString()), String(id)]));
        try { cursor.moveToFirst(); return cursor.getInt(0); } finally { cursor.close(); }
    }
    function close() {
        if (removedTimeHeading) {
            const editor = preferences.edit();
            if (hadGrouping) editor.putBoolean(groupKey, grouped);
            else editor.remove(groupKey);
            editor.apply();
        }
        if (tracked && removedTracker) {
            let present = false;
            for (let i = 0; i < tracked.size(); i++) {
                const entry = tracked.get(i);
                const target = Java.cast(get(entry.getClass(), 'fragment').get(entry), J('java.lang.ref.WeakReference')).get();
                if (target && System.identityHashCode(target) === System.identityHashCode(home)) present = true;
            }
            if (!present) tracked.add(removedTracker);
        }
        for (const [field, value] of slotList) field.set(adapter, value);
        if (db) {
            if (ownedBookmark) db.execSQL('DELETE FROM bookmarks WHERE created=? AND title=?',
                Java.array('java.lang.Object', [Long.valueOf(id), Str.$new(title)]));
            db.close();
        }
    }
    let completed = false;
    function finish(error, result) {
        if (completed) return;
        completed = true;
        try { close(); } catch(e) { if (!error) error = e; }
        if (error) reject(Error(String(error.stack || error)));
        else resolve(result);
    }
    usingMain(() => {
        try {
            tracked = Java.retain(Java.cast(get(History.class, 'legacyFragments').get(null), List));
            for (let i = 0; i < tracked.size(); i++) {
                const entry = tracked.get(i);
                const candidate = Java.cast(get(entry.getClass(), 'fragment').get(entry), J('java.lang.ref.WeakReference')).get();
                if (!candidate) continue;
                const f = Java.cast(candidate, Home);
                const view = f.getView();
                if (!view || !view.isShown()) continue;
                home = Java.retain(f);
                removedTracker = Java.retain(entry);
                break;
            }
            check(!!home, 'Visible native HOME adapter is available');
            const mode = Order.mode(home);
            check(mode === Number(expectedMode), 'Expected HOME mode ' + expectedMode + ', found ' + mode);
            adapter = Java.retain(Java.cast(get(Home.class, old ? 'e' : 'i').get(home), Adapter));
            const rowFields = old ? ['g', 'i', 'j'] : ['g', 'd'];

            board = Java.retain(Java.cast(boardAt('https://egg.5ch.io/test/read.cgi/android/' + id + '/'), Board));
            const other = Java.cast(boardAt('https://egg.5ch.io/test/read.cgi/applism/' + id + '/'), Board);
            const fixture = ArrayList.$new();
            fixture.add(Row.$new(777, title, board, id, 1, 1, 1, when, 0, 0, 0, 0));
            fixture.add(Row.$new(778, 'Different board', other, id, 1, 1, 1, when, 0, 0, 0, 0));
            fixture.add(Row.$new(779, 'Next thread', board, id + 1, 1, 1, 1, when, 0, 0, 0, 0));
            let rating;
            for (let type = Row.class; type !== null && !rating; type = type.getSuperclass()) {
                try { rating = get(type, old ? 'b' : 'c'); } catch (_) { }
            }
            check(!!rating, 'Native favorite rating is available');
            for (let i = 0; i < fixture.size(); i++) {
                const type = String(rating.getType().getName());
                if (type === 'byte') rating.setByte(fixture.get(i), 1);
                else if (type === 'short') rating.setShort(fixture.get(i), 1);
                else rating.setInt(fixture.get(i), 1);
            }
            const keys = scopeRows(fixture);
            if (mode === 104) {
                const Post = J(old ? 'o.n7a' : 'o.setBorderWidth');
                const PostRow = J(old ? 'o.onAdDisplayed$Keep' : 'o.Yy2$ActivityResult');
                const Header = J(old ? 'o.onAdDisplayed$write' : 'o.Yy2$ComponentActivity');
                const url = 'https://egg.5ch.io/test/read.cgi/android/' + id + '/';
                const post = message => old ? Post.$new(url, '', '', '', message, '', '', '', '') :
                    Post.$new(url, '', '', '', '', message, 0, 0, '', '', '');
                const sent = post('Isolated sent message');
                get(Post.class, old ? 'a' : 'g').setLong(sent, when);
                const sentRow = PostRow.$new(sent, 21);
                const draftRow = PostRow.$new(post('Isolated draft'), 0);
                postHistoryRows = {
                    title: Java.retain(Header.$new('書き込んだスレ')),
                    sentHeader: Java.retain(Header.$new('送信済み')),
                    draftHeader: Java.retain(Header.$new('下書き')),
                    sent: Java.retain(sentRow),
                    draft: Java.retain(draftRow)
                };
                fixture.add(0, postHistoryRows.title);
                fixture.add(postHistoryRows.sentHeader);
                fixture.add(postHistoryRows.sent);
                fixture.add(postHistoryRows.draftHeader);
                fixture.add(postHistoryRows.draft);
            }
            if (mode === 100 || mode === 103) {
                preferences.edit().putBoolean(groupKey, false).apply();
                const Header = J(old ? 'o.onAdDisplayed$write' : 'o.Yy2$ComponentActivity');
                removedTimeHeading = Java.retain(Header.$new('1分前'));
                retainedTimeHeading = Java.retain(Header.$new('2分前'));
                fixture.add(0, removedTimeHeading);
                fixture.add(2, retainedTimeHeading);
            }
            check(new Set(keys).size === 3, 'Three distinct native row keys');
            db = Java.retain(SQLite.openDatabase.overload('java.lang.String','android.database.sqlite.SQLiteDatabase$CursorFactory','int')
                .call(SQLite, String(app.getDatabasePath('roidon.sqlite').getPath()), null, 0));
            check(countBookmark() === 0, 'Fixture does not overwrite a saved thread');
            db.execSQL('INSERT INTO bookmarks(name,created,title,access,flag,res_count,server_res_count,read_count,posted) VALUES(?,?,?,?,1,1,1,1,?)',
                Java.array('java.lang.Object', [Str.$new(String(Java.cast(board, J('java.lang.Object')).toString())), Long.valueOf(id), Str.$new(title), Long.valueOf(when), Long.valueOf(mode === 104 ? when : 0)]));
            ownedBookmark = true;
            for (const key of rowFields) {
                const f = get(Adapter.class, key);
                const before = f.get(adapter);
                slotList.push([Java.retain(f), before ? Java.retain(before) : null]);
                f.set(adapter, Wrap.$new(fixture));
            }
            // A reader can close before the HOME view is registered by its next native sort.
            // Confirm the exact native delete operation used by the reader confirmation.
            tracked.remove(removedTracker);
            if (old) J('o.nh').e().e.overload(Board.$className, 'long').call(J('o.nh').e(), board, id);
            else J('o.GNkYhp').c().b.overload(Board.$className, 'long').call(J('o.GNkYhp').c(), board, id);
            check(countBookmark() === 0, 'Native reader deletion removed the bookmark');

            const stale = Wrap.$new(fixture);
            const incoming = scopeRows(Subjects.legacyRows(home, stale));
            const current = rowFields[rowFields.length - 1];
            const hasTarget = () => scopeRows(get(Adapter.class, current).get(adapter)).includes(keys[0]);
            const selected = expectation === 'fixed';
            check(incoming.includes(keys[0]) !== selected, 'Stale snapshot behavior during native callback');
            const verifyPostHistory = (rows) => {
                if (!postHistoryRows) return;
                const list = Java.cast(rows, List);
                check(list.contains(postHistoryRows.sent) && list.contains(postHistoryRows.draft),
                    'Sent post and draft for the same deleted thread remain');
            };
            const verifyTimeHeadings = (rows) => {
                if (!removedTimeHeading || !selected) return;
                const list = Java.cast(rows, List);
                check(!list.contains(removedTimeHeading) && list.contains(retainedTimeHeading),
                    'Only the time heading for the deleted thread is removed');
            };
            if (postHistoryRows) {
                const lone = ArrayList.$new();
                lone.add(postHistoryRows.title);
                lone.add(fixture.get(1));
                lone.add(postHistoryRows.sentHeader);
                lone.add(postHistoryRows.sent);
                lone.add(postHistoryRows.draftHeader);
                lone.add(postHistoryRows.draft);
                const rows = Java.cast(Subjects.legacyRows(home, Wrap.$new(lone)), List);
                check(rows.contains(postHistoryRows.title) !== selected, 'Empty posted-thread heading follows the deletion');
                verifyPostHistory(rows);
            }
            setTimeout(() => usingMain(() => {
                try {
                    check(hasTarget() !== selected, 'Live HOME updates without switching tabs');
                    // A covered HOME can receive one final stale display snapshot before its resume.
                    get(Adapter.class, current).set(adapter, Wrap.$new(fixture));
                    J(H + 'GlobalSearchHome').resumed(home);
                    check(hasTarget() !== selected, 'Live HOME row after returning from the reader');
                    const finalRows = get(Adapter.class, current).get(adapter);
                    verifyPostHistory(finalRows);
                    verifyTimeHeadings(finalRows);
                    const seen = scopeRows(finalRows);
                    check(seen.includes(keys[1]) && seen.includes(keys[2]), 'Other board and neighboring thread stay visible');
                    finish(null, {version, mode, expectation, checks});
                } catch (e) { finish(e); }
            }), 250);
        } catch (e) { finish(e); }
    });
}));
