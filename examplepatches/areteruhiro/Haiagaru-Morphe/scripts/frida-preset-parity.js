// Run only against the isolated Haiagaru verification packages.
Java.perform(function () {
    const app = Java.use('android.app.ActivityThread').currentApplication();
    const pkg = String(app.getPackageName());
    if (!/^app\.haiagaru\.verify\.bugfix(191|226|242)$/.test(pkg)) throw Error('Verification package required');
    Java.classFactory.loader = app.getClassLoader();
    const Profiles = Java.use('app.morphe.extension.chmate.SettingsProfiles');
    const Presets = Java.use('app.morphe.extension.chmate.MinimalSetup');
    const Haiagaru = Java.use('app.morphe.extension.chmate.Haiagaru');
    Java.scheduleOnMainThread(function () {
        try {
            const activity = Haiagaru.toolbarActivity(null);
            if (activity === null) throw Error('Open the verification HOME first');
            const prefs = Profiles.prefs(activity);
            const groups = Profiles.factoryChanges(activity);
            let registered = 0;
            const entries = groups.values().iterator();
            while (entries.hasNext()) registered += Java.cast(entries.next(), Java.use('java.util.Map')).size();
            console.log('REGISTERED ' + registered + ' entries / ' + groups.size() + ' stores');
            function check(condition, label) {
                if (!condition) throw Error(label);
                console.log('PASS ' + label);
            }
            const bakusai = activity.getSharedPreferences('haiagaru.site-boards', 0);
            function seed() {
                bakusai.edit().putInt('bakusaiThreadTimeoutSeconds', 345).putBoolean('blockBakusaiCookies', true).commit();
                prefs.edit().putBoolean('threadCommandsEnabled', false).putBoolean('refreshCellularNetwork', false)
                    .putBoolean('bypassPostPreflight', false).putInt('ipPostWarningNetworks', 3)
                    .putFloat('postEditorCustomTextSizeSp', 22.5).putInt('searchHistoryCount', 12).commit();
                activity.getSharedPreferences('haiagaru_imgur_web', 0).edit().putBoolean('showUploadsMenu', true).commit();
                activity.getSharedPreferences('haiagaru.registered-image-ng', 0).edit().putBoolean('enabled', true).commit();
                prefs.edit().putString('fixtureCredential', 'preserve').commit();
            }
            function verify(profile, adsOnly) {
                Profiles.catalog(activity);
                const custom = Profiles.customizedKeys(activity);
                const marked = [];
                const it = custom.iterator();
                while (it.hasNext()) marked.push(String(it.next()));
                console.log('MARKERS ' + profile + ' ' + custom.size() + ' ' + marked.join(','));
                if (marked.length) {
                    const expected=Profiles.presetBaseline(profile);
                    const observed=Profiles.ROW_VALUES.value;
                    for (const key of marked) console.log('DIFF '+key+' expected='+String(expected.get(key))+' saved='+String(prefs.getAll().get(key))+' row='+String(observed.get(key)));
                }
                check(custom.isEmpty(), profile + ' has zero changed settings');
                check(String(Profiles.currentBaselineProfile(activity)) === profile, profile + ' selected');
                check(bakusai.getInt('bakusaiThreadTimeoutSeconds',120) === 120, profile + ' Bakusai timeout reset');
                check(!bakusai.getBoolean('blockBakusaiCookies',false), profile + ' Bakusai cookie option reset');
                check(prefs.getInt('ipPostWarningNetworks', 0) === 0, profile + ' posting warning reset');
                check(prefs.getFloat('postEditorCustomTextSizeSp', 0) === 0, profile + ' posting font reset');
                check(prefs.getInt('searchHistoryCount', 50) === 50, profile + ' search history count reset');
                check(prefs.getBoolean('threadCommandsEnabled', true) !== adsOnly, profile + ' posting default');
                check(String(prefs.getString('fixtureCredential', '')) === 'preserve', profile + ' preserves unrelated data');
                prefs.edit().putBoolean('threadCommandsEnabled', adsOnly).commit();
                Profiles.catalog(activity);
                check(Profiles.customizedKeys(activity).contains('threadCommandsEnabled'), profile + ' manual change marked');
            }
            seed(); check(Profiles.resetDefaults(activity), 'factory applied'); verify('factory', false);
            seed(); Presets.applyPreset(activity, false); verify('recommended', false);
            seed(); Presets.applyPreset(activity, true); verify('adsOnly', true);
            check(Profiles.resetDefaults(activity), 'factory restored');
            prefs.edit().remove('fixtureCredential').commit();
            console.log('PRESET_PARITY_COMPLETE ' + pkg);
        } catch (error) { console.log('FAIL ' + error.stack); }
    });
});
