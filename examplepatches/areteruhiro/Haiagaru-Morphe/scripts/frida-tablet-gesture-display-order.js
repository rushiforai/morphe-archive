// Isolated tablet test. Opens loopback thread fixtures, dispatches the native
// gesture callbacks, then closes the fixtures and restores the group preferences.
rpc.exports.verify = () => new Promise((resolve, reject) => Java.perform(() => {
    const Tablet = Java.use('jp.syoboi.a2chMate.activity.TabletHomeActivity');
    const candidates = [];
    Java.choose(Tablet.$className, {
        onMatch(host) { candidates.push(Java.retain(host)); },
        onComplete() { verify(candidates).then(resolve, reject); }
    });
}));

async function verify(candidates) {
    const main = fn => new Promise((resolve, reject) => Java.perform(() => Java.scheduleOnMainThread(() => {
        try { resolve(fn()); } catch (err) { reject(Error(String(err.stack || err))); }
    })));
    const wait = () => new Promise(resolve => setTimeout(resolve, 500));
    const H = 'app.morphe.extension.chmate.';
    const J = name => Java.use(name);
    const Bridge = J(H + 'NativeThreadTabBridge'), Tab = J(H + 'NativeThreadTabBridge$Tab');
    const Groups = J(H + 'NativeTabGroups'), Strip = J(H + 'NativeThreadTabAdapter');
    const Fragment = J('androidx.fragment.app.Fragment'), Box = J('java.lang.Boolean');
    const ArrayType = J('java.lang.reflect.Array');
    const key = 'threadTabGroupsEnabled', dataKey = 'threadTabGroupsState';
    const tests = [], fixtureUrls = [];
    let activity, prefs, version, previous, previousData, hadData, hadKey, enabled;
    let pane, page, position, opener, gesture, gestureField, right;
    let previousGroupingDisabled = false;
    const fields = (object, name) => {
        for (let owner = object.getClass(); owner; owner = owner.getSuperclass()) {
            try { const f = owner.getDeclaredField(name); f.setAccessible(true); return f; }
            catch (_) { }
        }
        throw Error('Missing field ' + name);
    };
    const field = (object, name) => fields(object, name).get(object);
    const check = (value, label) => { if (!value) throw Error(label); tests.push(label); };
    const snapshot = () => Bridge.read(activity);
    const tabs = () => {
        const rows = Java.cast(field(snapshot(), 'tabs'), J('java.util.List'));
        return Array.from(rows.toArray(), item => Java.cast(item, Tab));
    };
    const byUrl = url => tabs().find(item => String(item.key.value) === url);
    const active = () => fields(snapshot(), 'current').getInt(snapshot());
    const currentPage = () => {
        const s = snapshot(), pages = Java.cast(field(s, 'pages'), J('java.util.List'));
        const index = fields(s, 'current').getInt(s);
        return index < 0 || index >= pages.size() ? null : Java.retain(pages.get(index));
    };
    function prepare() {
        activity = candidates.find(candidate => candidate.getWindow().getDecorView().isShown() && !candidate.isFinishing());
        if (!activity) throw Error('Open the isolated tablet activity first');
        version = String(activity.getPackageName()).match(/\.haiagaru\.reporter(191|226|242)$/)?.[1];
        if (!version) throw Error('Isolated reporter package required');
        prefs = Java.retain(activity.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config', 0));
        hadKey = prefs.contains(key);
        enabled = prefs.getBoolean(key, false);
        previous = currentPage();
        const old = version === '191', middle = version === '226';
        const host = activity.getClass();
        pane = Java.retain(old ? field(activity, 'I') : ArrayType.get(field(activity, middle ? 'r' : 'w'), 1));
        const Page = J(old ? 'o.MediationServiceImpldExternalSyntheticLambda0' : middle ? 'o.Kjv' : 'o.zzeq');
        page = Page;
        const Pos = J(old ? 'jp.syoboi.a2chMate.activity.TabletHomeActivity$write' : middle ? 'o.fWG' : 'o.zzfc');
        const positionField = Pos.class.getDeclaredField(old ? 'a' : 'b');
        positionField.setAccessible(true);
        position = Java.retain(positionField.get(null));
        const args = [Page.class, Box.TYPE.value, pane.getClass(), Pos.class, Box.TYPE.value,
            old ? J('o.r8lambdahIGIGCNpKpFqE0lgDli724UCuDM').class : Fragment.class];
        opener = Java.retain(host.getDeclaredMethod(old || middle ? 'c' : 'b', Java.array('java.lang.Class', args)));
        opener.setAccessible(true);
        gesture = J(old ? 'o.qgExternalSyntheticLambda1$write' : middle ?
            'o.TTVideoLandingPageActivity$RemoteActionCompatParcelizer' : 'o.zzbfh$RemoteActionCompatParcelizer');
        right = old ? 'e' : middle ? 'c' : 'd';
        gestureField = old ? 'b' : middle ? 'e' : 'd';
        prefs.edit().putBoolean(key, false).apply();
        Groups.resume(activity);
        previousGroupingDisabled = true;
    }
    function open(index) {
        const address = 'http://127.0.0.1:9/test/read.cgi/haiagaru-tab-fixture/' + (1780006410 + index) + '/';
        if (byUrl(address)) throw Error('Fixture URL already open');
        fixtureUrls.push(address);
        const args = J('android.os.Bundle').$new();
        args.putString('_data', address);
        args.putString('android.intent.extra.TITLE', 'Haiagaru gesture fixture ' + index);
        const value = page.$new(2, args);
        opener.invoke(activity, Java.array('java.lang.Object', [value, Box.TRUE.value, pane, position, Box.TRUE.value, null]));
    }
    function hostForGrouping() {
        const f = Groups.class.getDeclaredField('HOSTS');
        f.setAccessible(true);
        const hosts = Java.cast(f.get(null), J('java.util.Map'));
        const views = Java.cast(field(snapshot(), 'paneViews'), J('java.util.List'));
        for (const view of views.toArray()) {
            const ref = hosts.get(view);
            if (!ref) continue;
            const groupHost = Java.cast(ref, J('java.lang.ref.WeakReference')).get();
            if (groupHost && activity.equals(field(groupHost, 'activity'))) return Java.cast(groupHost, Groups);
        }
        throw Error('Grouped tab strip unavailable');
    }
    function navigate(from, direction, to, label) {
        const first = byUrl(from), expected = byUrl(to);
        if (!first || !expected) throw Error('Missing gesture fixture page');
        snapshot().select(first);
        const row = byUrl(from);
        const target = field(row, 'fragment') || fields(row.page.value, version === '191' ? 'c' : version === '226' ? 'b' : 'd')
            .get(row.page.value);
        if (!target || !Fragment.class.isInstance(target)) throw Error('Native fixture fragment unavailable');
        const value = gesture.$new();
        fields(value, gestureField).setInt(value, direction > 0 ? 1 : 0);
        const method = activity[direction > 0 ? right : 'b'].overload(Fragment.$className, gesture.$className);
        method.call(activity, Java.cast(target, Fragment), value);
        check(active() === expected.index.value, label + ' (got native index ' + active() + ', expected ' + expected.index.value + ')');
    }
    try {
        await main(prepare);
        await wait();
        await main(() => { hadData = prefs.contains(dataKey); previousData = prefs.getString(dataKey, ''); });
        for (let i = 0; i < 4; i++) { await main(() => open(i)); await wait(); }
        await main(() => {
            check(fixtureUrls.every(url => !!byUrl(url)), 'Four native fixture tabs opened');
            prefs.edit().remove(dataKey).putBoolean(key, true).apply();
            Groups.resume(activity);
        });
        await wait();
        await main(() => {
            const host = hostForGrouping();
            const state = Java.cast(field(host, 'state'), J(H + 'ThreadTabGroups'));
            const adapter = Java.cast(field(host, 'adapter'), Strip);
            const [a,b,c,d] = [...fixtureUrls].sort((u,v) => byUrl(u).index.value - byUrl(v).index.value);
            const str = value => J('java.lang.String').$new(value);
            const members = J('java.util.ArrayList').$new();
            members.add(str(b)); members.add(str(c));
            const group = state.create(members, 'Fixture');
            check(state.reorderTop(str(d), str(a)), 'Move the last native tab before the first fixture');
            adapter.rebuild();
            navigate(d, 1, a, 'Right from native edge follows reordered strip');
            navigate(a, -1, d, 'Left reverses the reordered movement');
            navigate(b, -1, a, 'Selected hidden member moves from its collapsed heading');
            check(state.reorderMember(c, b), 'Reorder the two group members');
            adapter.expand(group.id.value);
            navigate(a, 1, c, 'Right enters expanded group in displayed order');
            navigate(c, 1, b, 'Right follows reordered group members');
            navigate(b, -1, c, 'Left follows reordered group members');
        });
        return { version, tests };
    } finally {
        if (previousGroupingDisabled) {
            await main(() => { prefs.edit().putBoolean(key, false).apply(); Groups.resume(activity); });
            await wait();
            await main(() => {
                for (const url of fixtureUrls.slice().reverse()) {
                    const tab = byUrl(url);
                    if (!tab) continue;
                    const f = field(tab, 'fragment');
                    if (version === '191' && f)
                        activity.e.overload(Fragment.$className, 'boolean').call(activity, Java.cast(f, Fragment), false);
                    else if (version === '226' || version === '242') {
                        const lazy = field(activity, 'g');
                        const getter = lazy.getClass().getMethod(version === '226' ? 'e' : 'getValue',
                            Java.array('java.lang.Class', []));
                        getter.setAccessible(true);
                        const state = getter.invoke(lazy, Java.array('java.lang.Object', []));
                        if (version === '226' && f) {
                            const model = Java.cast(state, J('o.mc'));
                            model.a.overload(Fragment.$className, 'boolean').call(model, Java.cast(f, Fragment), false);
                        }
                        if (version === '242') {
                            const model = Java.cast(state, J('jp.syoboi.a2chMate.feature.tabletmode.TabletHomeViewModel'));
                            model.d.overload(page.$className, 'boolean').call(model, tab.page.value, false);
                        }
                    }
                }
            });
            await wait();
            await main(() => {
                const edit = prefs.edit();
                if (hadKey) edit.putBoolean(key, enabled); else edit.remove(key);
                if (hadData) edit.putString(dataKey, previousData); else edit.remove(dataKey);
                edit.apply();
                if (previous) {
                    const s = snapshot(), pages = Java.cast(field(s, 'pages'), J('java.util.List'));
                    const index = pages.indexOf(previous);
                    if (index >= 0) s.selectIndex(index);
                }
                Groups.resume(activity);
            });
        }
    }
}
