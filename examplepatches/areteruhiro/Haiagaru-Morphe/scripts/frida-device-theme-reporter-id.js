rpc.exports.test = () => new Promise((resolve, reject) => Java.perform(() => Java.scheduleOnMainThread(() => {
    const J = name => Java.use(name);
    const prefix = 'app.morphe.extension.chmate.';
    const app = J('android.app.ActivityThread').currentApplication();
    const checks = [];
    const check = (ok, label) => {
        if (!ok) throw Error(label);
        checks.push(label);
    };
    try {
        const pkg = String(app.getPackageName());
        check(/\.haiagaru\.reporter(191|226|242)$/.test(pkg), 'Isolated test app');
        const version = pkg.slice(-3);
        const Theme = J(prefix + 'NativeThemeSync');
        const Colors = J(prefix + 'NativeThemeColors');
        const prefs = J(prefix + 'FeatureSwitches').prefs(app);
        const config = app.getResources().getConfiguration();
        const mode = config.uiMode.value;
        const keys = ['themeFollowDevice', 'themeAmoledBlack', 'themeDeviceDay', 'themeDeviceNight'];
        const original = keys.map((key, i) => prefs.contains(key) ?
            (i < 2 ? prefs.getBoolean(key, false) : prefs.getString(key, '')) : null);
        const palette = () => Array.from(Colors.colors(app));
        let ownedTheme = null;
        try {
            prefs.edit().putBoolean(keys[0], false).putBoolean(keys[1], false).apply();
            check(String(Theme.selected('gray')) === 'gray', 'OFF passes through native choice');
            prefs.edit().putBoolean(keys[0], true).putString(keys[2], 'day').putString(keys[3], 'night').apply();
            config.uiMode.value = (mode & ~0x30) | 0x10;
            check(String(Theme.selected('gray')) === 'day', 'Device light selects day');
            const day = palette();
            config.uiMode.value = (mode & ~0x30) | 0x20;
            check(String(Theme.selected('gray')) === 'night', 'Device dark selects night');
            const night = palette();
            check(day.length === 7 && night.length === 7 && day[0] !== night[0], 'Native cache and palette follow system');
            const File = J('java.io.File');
            const directory = File.$new(J(prefix + 'HaiagaruSyncSnapshot').externalRoot(app), 'theme');
            directory.mkdirs();
            const custom = File.$new(directory, 'HaiagaruDeviceThemeFixture.night.txt');
            check(custom.createNewFile(), 'No existing theme overwritten');
            ownedTheme = custom;
            const output = J('java.io.FileOutputStream').$new(custom);
            try {
                output.write(J('java.lang.String').$new('{"windowBackgroundColor":-15658477}').getBytes('UTF-8'));
            } finally { output.close(); }
            prefs.edit().putString(keys[3], 'custom:' + custom.getName()).apply();
            check(palette()[0] === -15658477, 'Imported night theme uses the native loader');
            prefs.edit().putString(keys[3], 'custom:MissingHaiagaruFixture.night.txt').apply();
            check(palette()[0] === night[0], 'Missing imported theme falls back to night');
            prefs.edit().putString(keys[3], 'night').apply();
            Theme.writeBlack(app);
            prefs.edit().putBoolean(keys[1], true).apply();
            check(String(Theme.selected('gray')).endsWith('haiagaru-amoled.night.txt'), 'AMOLED overrides day/night');
            const black = palette();
            check(black[0] === -16777216 && black[3] === -16777216 && black[6] === -16777216,
                'Native window, dialog and list backgrounds are black: ' + black);
            const type = J(version === '191' ? 'o.r8lambda0m18vyepBPbBImKp0mAya80YXc8' :
                version === '226' ? 'o.addConnectException' : 'o.onTextChanged');
            const native = type[version === '191' ? 'd' : version === '226' ? 'b' : 'a']
                .overload('android.content.Context').call(type, app);
            const field = type.class.getDeclaredField(version === '191' ? 'bV' : version === '226' ? 'bO' : 'bG');
            field.setAccessible(true);
            const toolbar = field.get(native);
            let blackFields = 0;
            for (const value of toolbar.getClass().getDeclaredFields()) {
                if (String(value.getType().getName()) !== 'int') continue;
                value.setAccessible(true);
                if (value.getInt(toolbar) === -16777216) blackFields++;
            }
            check(blackFields >= 2, 'Native toolbar background is black');
            prefs.edit().putBoolean(keys[1], false).apply();
            check(palette()[0] === night[0], 'Turning off AMOLED restores night palette');
        } finally {
            config.uiMode.value = mode;
            const editor = prefs.edit();
            keys.forEach((key, i) => {
                if (original[i] === null) editor.remove(key);
                else if (i < 2) editor.putBoolean(key, original[i]);
                else editor.putString(key, original[i]);
            });
            editor.apply();
            palette();
            if (ownedTheme) ownedTheme.delete();
        }
        const Post = J(prefix + 'ReporterOpeningId');
        const JString = J('java.lang.String');
        const title = 'Isolated reporter thread [testabcd★]';
        check(String(Post.parse('sender<><>2026/12/09 ID:Hga42X+v.net<>body ID:other678<>title')) === 'Hga42X+v.net',
            'Only opening DAT header supplies the ID');
        check(Post.parse('ID:fake1234<><>2026/12/09<>body ID:another<>title') === null, 'Missing ID remains empty');
        check(Post.parse('<html>error</html>') === null, 'Ignore non-DAT response');
        Post.remember('kenmo:poverty', 1796817171, title);
        check(Post.target(JString.$new('kenmo.org/poverty'), title) !== null, 'Exact known title resolves the thread');
        Post.remember('kenmo:poverty', 1796817172, title);
        check(Post.target(JString.$new('kenmo.org/poverty'), title) === null, 'Duplicate titles do not choose a thread');
        resolve({version, checks});
    } catch (error) { reject(Error(String(error.stack || error))); }
})));

rpc.exports.register = () => new Promise((resolve, reject) => Java.perform(() => {
    const J = name => Java.use(name);
    const H = 'app.morphe.extension.chmate.';
    const checks = [];
    const check = (value, label) => {
        if (!value) throw Error(label);
        checks.push(label);
    };
    const Dialog = J(H + 'HaiagaruDialog');
    const fileName = 1796000242;
    const fixtureId = 'HgV19fxZ9.test';
    const token = '[TESTHgX8★]';
    let file, ownedFile = false, threadStore, idStore, dialog, submissionPrefs;
    let restoreConsent = false;
    const read = (store, pattern) => {
        const entries = store.entries();
        for (let index = 0; index < entries.size(); index++) {
            const item = Java.cast(entries.get(index), J(H + 'NativeNgStore$Entry'));
            if (String(item.pattern.value) === pattern) return item;
        }
        return null;
    };
    const safe = (work) => Java.scheduleOnMainThread(() => {
        try { work(); } catch (e) { finish(e); }
    });
    let ownedRules = false;
    const finish = (error) => {
        try {
            if (dialog) dialog.dismiss();
            if (ownedRules) {
                const reporter = read(threadStore, token);
                if (reporter) threadStore.update(reporter.nativeItem.value, null);
                const id = read(idStore, fixtureId);
                if (id) idStore.update(id.nativeItem.value, null);
            }
            if (ownedFile) file.delete();
            if (restoreConsent) submissionPrefs.edit().putBoolean("consent", true).apply();
        } catch (cleanup) { if (!error) error = cleanup; }
        if (error) reject(Error(String(error.stack || error)));
        else resolve({checks});
    };
    function open(activity, board, target, on, callback) {
        const Runnable = Java.registerClass({
            name: 'app.haiagaru.ReporterFixtureDone' + Math.floor(Math.random() * 1e8),
            implements: [J('java.lang.Runnable')],
            methods: {run() {}}
        });
        J(H + 'EdgeReporterHistory').confirm(activity, token, board, 0, target, Runnable.$new());
        setTimeout(() => safe(() => {
            const specField = Dialog.class.getDeclaredField('spec');
            specField.setAccessible(true);
            const viewField = J(H + 'HaiagaruDialog$Builder').class.getDeclaredField('view');
            viewField.setAccessible(true);
            Java.choose(H + 'HaiagaruDialog', {
                onMatch(candidate) {
                    if (!candidate.isShowing()) return;
                    const view = viewField.get(specField.get(candidate));
                    if (!view || !J('android.widget.LinearLayout').class.isInstance(view)) return;
                    const content = Java.cast(view, J('android.widget.LinearLayout'));
                    const child = content.getChildAt(0);
                    if (!child || !J('android.widget.Switch').class.isInstance(child)) return;
                    const toggle = Java.cast(child, J('android.widget.Switch'));
                    if (!String(toggle.getText()).includes('レス1の投稿者ID')) return;
                    dialog = Java.retain(candidate);
                    return 'stop';
                },
                onComplete() {}
            });
            check(!!dialog && dialog.isShowing(), 'Reporter confirmation opens');
            const content = Java.cast(viewField.get(specField.get(dialog)), J('android.widget.LinearLayout'));
            const toggle = Java.cast(content.getChildAt(0), J('android.widget.Switch'));
            check(toggle.isEnabled() && !toggle.isChecked(), 'Opening ID toggle starts OFF');
            if (on) toggle.performClick();
            dialog.getButton(-1).performClick();
            setTimeout(() => safe(callback), 750);
        }), 300);
    }
    safe(() => {
        const app = J('android.app.ActivityThread').currentApplication();
        const pkg = String(app.getPackageName());
        check(/\.haiagaru\.reporter(191|226|242)$/.test(pkg), 'Isolated test app');
        const version = String(J(H + 'RuntimeVersion').get(app));
        const activity = J(H + 'Haiagaru').toolbarActivity(null);
        check(!!activity, 'Foreground activity');
        const target = J(H + 'ThreadWatchRules').fromParts('kenmo.org', 'poverty', J('java.lang.Long').valueOf(fileName));
        const parsed = J(H + 'OpenTabsRefresh').parseInfo(app, 'https://kenmo.org/test/read.cgi/poverty/' + fileName + '/');
        const board = String(J('java.lang.String').valueOf.overload('java.lang.Object')
            .call(J('java.lang.String'), J(H + 'RefreshTargets').nativeBoard(parsed, version)));
        check(!/[\\/]|\.\./.test(board), 'Safe native board key');
        const File = J('java.io.File');
        const folder = File.$new(J(H + 'HaiagaruSyncSnapshot').externalRoot(app), 'dat');
        folder.mkdirs();
        file = Java.retain(File.$new(folder, board + '_' + fileName + '.dat'));
        check(file.createNewFile(), 'No existing DAT overwritten');
        ownedFile = true;
        const out = J('java.io.FileOutputStream').$new(file);
        try {
            out.write(J('java.lang.String').$new('name<><>2026/12/09 ID:' + fixtureId + '<>body<>title\n').getBytes('US-ASCII'));
        } finally { out.close(); }
        threadStore = Java.retain(J(H + 'NativeNgStore').$new(app, 'THREAD'));
        idStore = Java.retain(J(H + 'NativeNgStore').$new(app, 'ID'));
        check(!read(threadStore, token) && !read(idStore, fixtureId), 'No existing rules overwritten');
        submissionPrefs = Java.retain(app.getSharedPreferences('haiagaru.personal-ng-submissions', 0));
        restoreConsent = submissionPrefs.getBoolean('consent', false);
        if (restoreConsent) submissionPrefs.edit().putBoolean('consent', false).apply();
        ownedRules = true;
        open(activity, board, target, false, () => {
            const rule = read(threadStore, token);
            check(!!rule && !read(idStore, fixtureId), 'OFF registers reporter only');
            threadStore.update(rule.nativeItem.value, null);
            dialog = null;
            open(activity, board, target, true, () => {
                const reporter = read(threadStore, token);
                const id = read(idStore, fixtureId);
                check(!!reporter && !!id && String(reporter.board.value) === board && String(id.board.value) === board,
                    'ON registers two native rules for the correct board');
                finish(null);
            });
        });
    });
}));
