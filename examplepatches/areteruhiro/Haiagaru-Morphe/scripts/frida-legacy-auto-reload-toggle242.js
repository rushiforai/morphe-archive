// Run on the isolated reporter242 package with a loaded thread in the foreground.
rpc.exports.verify = function () {
    return new Promise((resolve, reject) => Java.perform(() => {
        const app = Java.use('android.app.ActivityThread').currentApplication();
        if (String(app.getPackageName()) !== 'jp.co.airfront.android.a2chMate.haiagaru.reporter242') {
            reject(new Error('Isolated reporter242 package required'));
            return;
        }
        const fragmentClass = 'jp.syoboi.a2chMate.ui.reslist.ResListFragment';
        const fragments = [];
        Java.choose(fragmentClass, {
            onMatch(fragment) { fragments.push(Java.retain(fragment)); },
            onComplete() {
                Java.scheduleOnMainThread(() => {
                    try {
                        resolve(verify(fragments.find(fragment => fragment.isResumed() && fragment.isVisible())));
                    } catch (error) { reject(error); }
                });
            }
        });
    }));
};

function verify(fragment) {
    if (!fragment) throw new Error('No foreground thread fragment');
    const key = 'legacyAutoReload242';
    const intervalKey = 'autoReloadInterval';
    const prefs = fragment.getActivity().getSharedPreferences("io.github.areteruhiro.chmate.haiagaru.ui-config", 0);
    const hadValue = prefs.contains(key);
    const prior = prefs.getBoolean(key, true);
    const hadInterval = prefs.contains(intervalKey);
    const priorInterval = prefs.getInt(intervalKey, 10);
    const feature = Java.use('app.morphe.extension.chmate.LegacyAutoReload');
    const View = Java.use('android.view.View');
    const button = View.$new(fragment.getActivity());
    button.setId(3);
    const list = Java.cast(nativeField(fragment, 'n').get(fragment), View);
    const lazy = Java.cast(nativeField(fragment, 't').get(fragment), Java.use('o.zzbvt'));
    const model = lazy.getValue();
    const controller = nativeField(model, 'ac').get(model);
    const minimum = nativeField(controller, 'j');
    let stockStarted = false;
    try {
        prefs.edit().remove(key).putInt(intervalKey, 81).apply();
        if (!feature.enabled242()) throw new Error('Default must be ON');
        fragment.onLongClick(button);
        if (!list.getKeepScreenOn()) throw new Error('Default must start the legacy session');
        const legacyMinimum = String(minimum.getLong(controller));
        fragment.onLongClick(button);
        if (list.getKeepScreenOn()) throw new Error('Second press must stop the legacy session');
        prefs.edit().putBoolean(key, false).apply();
        if (feature.enabled242()) throw new Error('Saved OFF must take effect');
        fragment.onLongClick(button);
        stockStarted = true;
        if (feature.stopLongPress(fragment, button) || String(minimum.getLong(controller)) === legacyMinimum) {
            throw new Error('OFF must use the native controller and its own interval');
        }
        // Stop native tailing before returning to the main loop.
        fragment.onLongClick(button);
        stockStarted = false;
        prefs.edit().putBoolean(key, true).apply();
        fragment.onLongClick(button);
        if (!list.getKeepScreenOn()) throw new Error('ON must restore legacy dispatch');
        return { defaultOn: true, secondPressStops: true, offNativeDispatch: true, reenable: true };
    } finally {
        if (stockStarted) fragment.onLongClick(button);
        feature.stop(fragment);
        const editor = prefs.edit();
        if (hadValue) editor.putBoolean(key, prior);
        else editor.remove(key);
        if (hadInterval) editor.putInt(intervalKey, priorInterval);
        else editor.remove(intervalKey);
        editor.apply();
    }
}

function nativeField(owner, name) {
    const field = owner.getClass().getDeclaredField(name);
    field.setAccessible(true);
    return field;
}
