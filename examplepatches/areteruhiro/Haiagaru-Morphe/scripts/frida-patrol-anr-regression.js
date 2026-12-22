// Run against an isolated 191 package. Native row fixtures never change history or contact a board.
rpc.exports.test = function (expectWorker) {
    return new Promise((resolve, reject) => Java.perform(() => {
        const app = Java.use('android.app.ActivityThread').currentApplication();
        if (!/\.haiagaru\.(reporter191|patrolanr191)$/.test(String(app.getPackageName()))) {
            reject(Error('Isolated 191 package required'));
            return;
        }
        const status = Java.use('app.morphe.extension.chmate.DroppedThreadStatus');
        const address = status.rowUrl.overload('java.lang.Object', 'android.content.Context');
        const Looper = Java.use('android.os.Looper');
        let mainAddressCalls = 0;
        let workerAddressCalls = 0;
        address.implementation = function () {
            if (Looper.myLooper()?.equals(Looper.getMainLooper())) mainAddressCalls++;
            else workerAddressCalls++;
            return null;
        };
        Java.openClassFile('/data/local/tmp/haiagaru-patrol-anr-fixture.dex').load();
        const fixture = Java.use('app.morphe.extension.chmate.HistoryDropRegression');
        Java.scheduleOnMainThread(() => {
            try {
                const result = String(fixture.run(app));
                if (expectWorker && mainAddressCalls !== 0) throw Error('Native URL resolution on main thread');
                resolve({ result, mainAddressCalls, workerAddressCalls });
            } catch (error) {
                reject(Error(String(error.stack || error)));
            } finally {
                address.implementation = null;
            }
        });
    }));
};
