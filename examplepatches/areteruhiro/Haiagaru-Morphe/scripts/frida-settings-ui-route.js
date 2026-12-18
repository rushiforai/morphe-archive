// Run from the HOME screen of an isolated settingsdirectreview APK.
// The companion runner taps the actual ChMate settings row via accessibility.
const STOCK = 'jp.syoboi.a2chMate.activity.SettingActivity';
const HAIAGARU = 'app.morphe.extension.chmate.HaiagaruSettingsActivity';
const PREFS = 'haiagaru.settings.appearance';

function onMain(action) {
    return new Promise((resolve, reject) => Java.perform(() => Java.scheduleOnMainThread(() => {
        try { resolve(action(Java.use('android.app.ActivityThread').currentApplication())); }
        catch (error) { reject(error); }
    })));
}

rpc.exports = {
    open(renderer) {
        return onMain(app => {
            const pkg = String(app.getPackageName());
            if (!/\.settingsdirectreview(191|226|242)$/.test(pkg)) throw Error('Isolated APK required');
            if (!['chmate', 'haiagaru'].includes(renderer)) throw Error('Invalid renderer');
            const intent = Java.use('android.content.Intent').$new();
            intent.setClassName(pkg, STOCK);
            intent.addFlags(0x10000000);
            app.getSharedPreferences('haiagaru.settings-introduction', 0).edit()
                .putBoolean('automaticBackupOfferedV1', true).putBoolean('supportOffered', true).apply();
            app.getSharedPreferences('haiagaru_crash_reporting', 0).edit().putLong('consent_at', -1).apply();
            app.getSharedPreferences('io.github.areteruhiro.chmate.haiagaru.ui-config', 0).edit()
                .putBoolean('minimalSetupPromptV1', true).apply();
            app.getSharedPreferences(PREFS, 0).edit().putString('renderer', renderer).apply();
            app.startActivity(intent);
        });
    },
    search(query) {
        return onMain(() => {
            const host = Java.use('app.morphe.extension.chmate.Haiagaru').toolbarActivity(null);
            const textTag = Java.use('java.lang.String').$new('haiagaru.settings.inlineSearch');
            const field = Java.cast(host.getWindow().getDecorView().findViewWithTag(textTag), Java.use('android.widget.EditText'));
            const value = Java.use('java.lang.String').$new(query);
            const buffer = Java.use('android.widget.TextView$BufferType').NORMAL.value;
            field.setText.overload('java.lang.CharSequence', 'android.widget.TextView$BufferType').call(field, value, buffer);
        });
    },
    unread() {
        return onMain(app => {
            const version = String(app.getPackageName()).slice(-3);
            const nativeVersion = '0.8.10.' + version + ' dev';
            const Url = Java.use('jp.syoboi.a2chMate.client.BBSUrlInfo');
            const parse = Url[version === '242' ? 'd' : 'c'].overload('java.lang.String');
            const thread = parse.call(Url, 'https://fixture.invalid/test/read.cgi/android/1790002801/');
            const sameNumber = parse.call(Url, 'https://fixture.invalid/test/read.cgi/news/1790002801/');
            const targets = Java.use('app.morphe.extension.chmate.RefreshTargets');
            const Row = Java.use(version === '191' ? 'o.onAdDisplayed$setIcon' : version === '226'
                ? 'o.Yy2$open' : 'o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ');
            function make(info) {
                const board = targets.nativeBoard(info, nativeVersion);
                if (version === '242')
                    return Row.$new.overload('long', 'java.lang.String', 'jp.syoboi.a2chMate.client.BoardID',
                        'long', 'int', 'int', 'int', 'long', 'int', 'int', 'int', 'long',
                        'jp.syoboi.a2chMate.postdata.PostData', 'android.content.Intent')
                        .call(Row, 1, 'Unread fixture', board, 1790002801, 0, 0, 0,
                            1790002800000, 0, 1, 0, 0, null, null);
                const boardType = version === '191'
                    ? 'jp.syoboi.a2chMate.client.BBSUrlInfo$BoardID' : 'jp.syoboi.a2chMate.client.BoardID';
                return Row.$new.overload('long', 'java.lang.String', boardType, 'long', 'int', 'int', 'int',
                    'long', 'int', 'byte', 'int', 'long')
                    .call(Row, 1, 'Unread fixture', board, 1790002801, 0, 0, 0,
                        1790002800000, 0, 1, 0, 0);
            }
            const rows = Java.use('java.util.ArrayList').$new();
            rows.add(make(thread));
            rows.add(make(sameNumber));
            const host = Java.use('app.morphe.extension.chmate.Haiagaru').toolbarActivity(null);
            const visibility = Java.use('app.morphe.extension.chmate.UnreadThreadVisibility');
            const key = String(targets.menuKey(host, thread));
            const prefs = app.getSharedPreferences('haiagaru.unread-thread-visibility', 0);
            const check = (pass, label) => { if (!pass) throw Error(label); };
            check(visibility.screenAction(host, thread, 'https://fixture.invalid/test/read.cgi/android/1790002801/',
                'Unread fixture') !== null, 'unified visibility action available');
            const old = prefs.getString(key, null);
            const postedKey = 'posted:fixture.invalid/test/read.cgi/android/1790002801';
            const oldPosted = prefs.getString(postedKey, null);
            try {
                prefs.edit().putString(key, 'Unread fixture').putString(postedKey, 'Posted fixture').apply();
                const result = visibility.filter(rows, 101);
                check(result.size() === 1 && result.get(0).equals(rows.get(1)), 'Unread only removes matching board and number');
                check(visibility.filter(rows, 102).size() === 2, 'favorites remain');
                check(visibility.filter(rows, 103).size() === 2 && rows.size() === 2, 'source and history remain');
                check(visibility.filter(rows, 104).size() === 1, 'posting history summaries use thread URL identity');
                prefs.edit().remove(postedKey).apply();
                check(visibility.filter(rows, 104).size() === 2, 'unread setting alone leaves both posted rows');
                check(visibility.filter(rows, 101).size() === 1, 'unread setting still applies after posted scope removal');
            } finally {
                const edit = prefs.edit();
                if (old === null) edit.remove(key); else edit.putString(key, old);
                if (oldPosted === null) edit.remove(postedKey); else edit.putString(postedKey, oldPosted);
                edit.apply();
            }
            check(visibility.filter(rows, 101).size() === 2, 'restore hidden thread');
            return 'PASS unread hide, board scope, favorites, history and restore';
        });
    },
    stock() {
        return onMain(app => app.getSharedPreferences(PREFS, 0).edit()
            .putString('renderer', 'chmate').apply());
    },
    clear() { return true; },
    dispose() { return true; },
    assertdirect() {
        return new Promise((resolve, reject) => Java.perform(() => {
            let resumed = false;
            Java.choose(HAIAGARU, { onMatch(activity) { if (activity.isResumed()) resumed = true; },
                onComplete() { if (resumed) resolve('Haiagaru UI resumed'); else reject(Error('Haiagaru UI is not resumed')); } });
        }));
    },
    assertstock() {
        return new Promise((resolve, reject) => Java.perform(() => {
            let resumed = false;
            Java.choose(STOCK, { onMatch(activity) { if (activity.isResumed()) resumed = true; },
                onComplete() { if (resumed) resolve('ChMate settings UI resumed'); else reject(Error('ChMate settings UI is not resumed')); } });
        }));
    }
};
