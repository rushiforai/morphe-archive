// Read-only network and UI checks in the isolated ChMate builds.
rpc.exports.test = mode => new Promise((resolve, reject) => Java.perform(() => {
    const app = Java.use('android.app.ActivityThread').currentApplication();
    const pkg = String(app.getPackageName());
    if (!/\.reporter(191|226|242)$/.test(pkg)) return reject(Error('Isolated ChMate required'));
    const root = 'app.morphe.extension.chmate.';
    const Gateway = Java.use(root + 'SiteBoardGateway');
    const H = Java.use(root + 'Haiagaru');
    const gateway = Gateway.get(app);
    const TextView = Java.use('android.widget.TextView');
    const Group = Java.use('android.view.ViewGroup');
    const Switch = Java.use('android.widget.Switch');
    function find(view, label) {
        if (TextView.class.isInstance(view) && String(Java.cast(view, TextView).getText()) === label) return view;
        if (!Group.class.isInstance(view)) return null;
        const group = Java.cast(view, Group);
        for (let i = 0; i < group.getChildCount(); i++) {
            const found = find(group.getChildAt(i), label);
            if (found) return found;
        }
        return null;
    }
    if (mode === 'settings' || mode === 'pacing-settings') {
        Java.scheduleOnMainThread(() => {
            const checks = [];
            function check(value, label) { if (!value) throw Error(label); checks.push(label); }
            try {
                const expected = app.getResources().getIdentifier('haiagaru_response_select', 'drawable', pkg);
                const menus = Java.use(root + 'ResponseMenuSettings');
                check(expected !== 0 && menus.selectionIcon(app) === expected, 'selection resolves bundled checkbox vector');
                check(String(app.getDrawable(expected).getClass().getName()) === 'android.graphics.drawable.VectorDrawable',
                    'checkbox allocated as a vector');
                const activity = H.toolbarActivity(null);
                check(menus.icon(0x4847382) === expected, 'response toolbar catalog uses the same vector');
                const popupMenu = Java.use('android.widget.PopupMenu').$new(activity, activity.getWindow().getDecorView());
                const menu = popupMenu.getMenu();
                Java.use(root + 'ResponseMultiSelection').add(menu, 0x4847382, '選択', null);
                check(String(menu.findItem(0x4847382).getIcon().getClass().getName()) ===
                    'android.graphics.drawable.VectorDrawable', 'native menu item uses the vector');
                const page = H.settingsCategory(activity, 'EXTERNAL');
                const login = find(page, '爆サイにログイン（Zauth）');
                const toggle = find(page, '爆サイのCookieをブロックする');
                check(login && toggle, 'both controls in Haiagaru external board settings');
                const prefsField = Gateway.class.getDeclaredField('prefs');
                prefsField.setAccessible(true);
                const prefs = Java.cast(prefsField.get(gateway), Java.use('android.content.SharedPreferences'));
                const key = 'blockBakusaiCookies';
                const wasPresent = prefs.contains(key);
                const old = prefs.getBoolean(key, false);
                try {
                    Java.cast(toggle, Switch).setChecked(!old);
                    check(prefs.getBoolean(key, old) === !old, 'toggle updates gateway cookie policy');
                    const other = Java.use('android.widget.LinearLayout').$new(activity);
                    Java.use(root + 'SiteBoardSettingsActivity').addBakusaiControls(activity, other);
                    check(Java.cast(find(other, '爆サイのCookieをブロックする'), Switch).isChecked() === !old,
                        'both entries read the same stored setting');
                } finally {
                    if (wasPresent) prefs.edit().putBoolean(key, old).commit();
                    else prefs.edit().remove(key).commit();
                }
                if (mode === 'pacing-settings') {
                    const form = Java.use(root + 'SettingsFormKt').settingsRows.overload('android.view.ViewGroup');
                    const group = Java.use('android.widget.LinearLayout').$new(activity);
                    Java.use(root + 'SiteBoardSettingsActivity').addBakusaiControls(activity, group);
                    const bound = form.call(Java.use(root + 'SettingsFormKt'), group);
                    const BoundSetting = Java.use(root + 'BoundSetting');
                    const rows = new Map();
                    for (let i = 0; i < bound.size(); i++) {
                        const row = Java.cast(bound.get(i), BoundSetting);
                        rows.set(String(row.getLabel()), row);
                    }
                    for (const [title, effect] of [
                        ['爆サイのCookieをブロックする', '受信したCookieも保存しません'],
                        ['爆サイのスレ一覧のタイムアウトを延長', '120秒'],
                        ['爆サイのスレ本文のタイムアウトを延長', '1〜600秒'],
                        ['爆サイで取得できたレスを読み込み中にプレビュー', 'NG判定前'],
                        ['爆サイのスレ一覧の取得間隔を空ける', '一覧の間隔待ちを省きます'],
                    ]) {
                        check(rows.has(title) && String(rows.get(title).getDescription()).includes(effect),
                            'effect is in the option summary: ' + title);
                    }
                    const timeout = Java.cast(rows.get('爆サイのスレ本文のタイムアウト（秒）').getControl(),
                        Java.use('android.widget.EditText'));
                    const extension = Java.cast(rows.get('爆サイのスレ本文のタイムアウトを延長').getControl(), Switch);
                    const saved = prefs.getAll();
                    const enableKey = 'extendBakusaiThreadTimeout';
                    const timeoutKey = 'bakusaiThreadTimeoutSeconds';
                    try {
                        extension.setChecked(true);
                        TextView.setText.overload('java.lang.CharSequence').call(timeout, '180');
                        check(gateway.configuredBakusaiThreadTimeoutSeconds() === 180, 'body timeout persists');
                        extension.setChecked(false);
                        check(!timeout.isEnabled(), 'body timeout field is disabled with the option off');
                    } finally {
                        const editor = prefs.edit();
                        if (saved.containsKey(enableKey)) editor.putBoolean(enableKey, String(saved.get(enableKey)) === 'true');
                        else editor.remove(enableKey);
                        if (saved.containsKey(timeoutKey)) editor.putInt(timeoutKey, Number(String(saved.get(timeoutKey))));
                        else editor.remove(timeoutKey);
                        editor.commit();
                    }
                    const pace = Java.cast(find(page, '爆サイのスレ一覧の取得間隔を空ける'), Switch);
                    const EditText = Java.use('android.widget.EditText');
                    function findDelay(view) {
                        if (EditText.class.isInstance(view) && String(Java.cast(view, EditText).getHint()) === '2500')
                            return Java.cast(view, EditText);
                        if (!Group.class.isInstance(view)) return null;
                        const group = Java.cast(view, Group);
                        for (let i = 0; i < group.getChildCount(); i++) {
                            const found = findDelay(group.getChildAt(i));
                            if (found) return found;
                        }
                        return null;
                    }
                    const delay = findDelay(page);
                    const paceKey = 'paceBakusaiList';
                    const msKey = 'bakusaiListIntervalMs';
                    const originalPace = prefs.contains(paceKey) ? prefs.getBoolean(paceKey, true) : null;
                    const originalMs = prefs.contains(msKey) ? prefs.getInt(msKey, 2500) : null;
                    try {
                        pace.setChecked(true);
                        TextView.setText.overload('java.lang.CharSequence').call(delay, '725');
                        check(gateway.bakusaiListInterval() === 725, 'the input persists the requested milliseconds');
                        pace.setChecked(false);
                        check(!delay.isEnabled() && gateway.bakusaiListInterval() === 0,
                            'the toggle disables list pacing and the delay field');
                        pace.setChecked(true);
                        check(delay.isEnabled() && gateway.bakusaiListInterval() === 725,
                            're-enabling restores the saved delay');
                    } finally {
                        const editor = prefs.edit();
                        if (originalPace === null) editor.remove(paceKey);
                        else editor.putBoolean(paceKey, originalPace);
                        if (originalMs === null) editor.remove(msKey);
                        else editor.putInt(msKey, originalMs);
                        editor.commit();
                    }
                }
                resolve(checks);
            } catch (error) { reject(error); }
        });
        return;
    }
    const address = 'https://bakusai.com/thr_tl/acode=7/ctgid=148/bid=1548/';
    const showAt = Java.use('android.widget.PopupWindow').showAtLocation
        .overload('android.view.View', 'int', 'int', 'int');
    const dismiss = Java.use('android.widget.PopupWindow').dismiss.overload();
    const upstream = Java.use(root + 'SiteBoardGateway$HttpTransport').get.overload('java.lang.String', root + 'BakusaiReadProgress');
    const send = Gateway.send.overload('java.net.Socket', 'int', 'java.lang.String', '[B');
    const result = { banner: null, dismissed: false, count: null };
    function unhook() { for (const method of [showAt, dismiss, upstream, send]) method.implementation = null; }
    function label(window) {
        const content = window.getContentView();
        return content && TextView.class.isInstance(content) ? String(Java.cast(content, TextView).getText()) : '';
    }
    showAt.implementation = function (anchor, gravity, x, y) {
        const text = label(this);
        if (text.includes('爆サイのスレ一覧')) result.banner = text;
        return showAt.call(this, anchor, gravity, x, y);
    };
    dismiss.implementation = function () {
        if (label(this).includes('爆サイのスレ一覧')) result.dismissed = true;
        return dismiss.call(this);
    };
    upstream.implementation = function (url, progress) {
        if (String(url).includes('/ctgid=148/bid=1548/')) Java.use('java.lang.Thread').sleep(1800);
        return upstream.call(this, url, progress);
    };
    send.implementation = function (socket, status, type, bytes) {
        if (status === 200 && String(type).includes('Shift_JIS')) {
            const text = String(Java.use('java.lang.String').$new(bytes, 'windows-31j'));
            if (/\.dat<>/.test(text)) result.count = text.trim().split('\n').length;
        }
        return send.call(this, socket, status, type, bytes);
    };
    Java.scheduleOnMainThread(() => {
        try {
            const key = gateway.register(address, '奈良天気・災害');
            gateway.boardEnabled.overload('java.lang.String', 'boolean').call(gateway, key, true);
            const local = gateway.nativeUrl(key, null);
            const intent = Java.use('android.content.Intent').$new('android.intent.action.VIEW',
                Java.use('android.net.Uri').parse(local));
            intent.setClassName(pkg, 'jp.syoboi.a2chMate.activity.ThreadListActivity');
            intent.addFlags(0x10000000);
            app.startActivity(intent);
            setTimeout(() => Java.perform(() => {
                unhook();
                if (!result.banner || !result.dismissed || !result.count) return reject(Error(JSON.stringify(result)));
                resolve(result);
            }), 11000);
        } catch (error) { unhook(); reject(error); }
    });
}));
