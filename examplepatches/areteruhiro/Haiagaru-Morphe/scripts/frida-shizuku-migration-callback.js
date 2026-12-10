// Test the real connection callback with a local Binder for the isolated app's own storage.
rpc.exports.test = () => new Promise((resolve, reject) => Java.perform(() => Java.scheduleOnMainThread(() => {
    const J = name => Java.use(name);
    const migration = 'app.morphe.extension.shizuku.migration.';
    let sources, button;
    const finish = (error) => {
        if (sources && button) sources.remove(button);
        if (error) reject(Error(String(error.stack || error)));
        else resolve({callback: true, listDialog: true, copiedFiles: false});
    };
    try {
        const app = J('android.app.ActivityThread').currentApplication();
        const pkg = String(app.getPackageName());
        if (!/\.haiagaru\.reporter226$/.test(pkg)) throw Error('Isolated reporter226 required');
        const activity = J('app.morphe.extension.chmate.Haiagaru').toolbarActivity(null);
        if (!activity) throw Error('Foreground app required');
        const client = J(migration + 'PackageDataMigration');
        const sourceField = client.class.getDeclaredField('SOURCES');
        sourceField.setAccessible(true);
        sources = Java.retain(Java.cast(sourceField.get(null), J('java.util.Map')));
        button = Java.retain(J('android.widget.Button').$new(activity));
        sources.put(button, J('java.lang.String').$new(pkg));
        const service = J(migration + 'LegacyDataMigrationService');
        const component = J('android.content.ComponentName').$new(activity, service.class);
        const args = J('rikka.shizuku.Shizuku$UserServiceArgs').$new(component);
        const callbackType = J(migration + 'PackageDataMigration$1');
        const constructor = callbackType.class.getDeclaredConstructors()[0];
        constructor.setAccessible(true);
        const callback = Java.cast(constructor.newInstance(Java.array('java.lang.Object', [
            button, activity, args, app.getCacheDir()
        ])), callbackType);
        callback.onServiceConnected(component, service.$new());
        setTimeout(() => Java.perform(() => Java.scheduleOnMainThread(() => {
            try {
                const dialogType = J('android.app.AlertDialog');
                const alertField = dialogType.class.getDeclaredField('mAlert');
                alertField.setAccessible(true);
                let shown = false;
                Java.choose('android.app.AlertDialog', {
                    onMatch(dialog) {
                        if (!dialog.isShowing()) return;
                        const alert = alertField.get(dialog);
                        const titleField = alert.getClass().getDeclaredField('mTitle');
                        titleField.setAccessible(true);
                        if (String(titleField.get(alert)) !== '移行するフォルダ・ファイルを選択') return;
                        shown = true;
                        dialog.dismiss();
                        return 'stop';
                    },
                    onComplete() {}
                });
                if (!shown) throw Error('Migration item picker did not appear');
                finish(null);
            } catch (error) { finish(error); }
        })), 750);
    } catch (error) { finish(error); }
})));
