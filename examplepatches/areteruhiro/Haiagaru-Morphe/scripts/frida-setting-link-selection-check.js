// Run against an isolated reporter191/226/242 package with SettingLinkActivity open.
// Confirms per-option link selection and long-press command copy without changing preferences.
Java.perform(function () {
  const ActivityThread = Java.use('android.app.ActivityThread');
  const Activity = Java.use('android.app.Activity');
  const Intent = Java.use('android.content.Intent');
  const TextView = Java.use('android.widget.TextView');
  const ViewGroup = Java.use('android.view.ViewGroup');
  const CheckBox = Java.use('android.widget.CheckBox');
  const Switch = Java.use('android.widget.Switch');
  const EditText = Java.use('android.widget.EditText');
  const Clipboard = Java.use('android.content.ClipboardManager');
  const app = ActivityThread.currentApplication();
  const pkg = String(app.getPackageName());
  if (!/\.reporter(191|226|242)$/.test(pkg)) throw new Error('Isolated reporter package required: ' + pkg);

  const wanted = 'スレ内検索にIDを含める';
  const key = 'threadSearchIncludeId';
  const prefsName = String(Java.use('app.morphe.extension.chmate.WacchoiSearchOptions').PREFS.value);
  const prefs = app.getSharedPreferences(prefsName, 0);
  const before = String(prefs.getAll().toString());

  function field(object, name) {
    const f = object.getClass().getDeclaredField(name);
    f.setAccessible(true);
    return f.get(object);
  }
  function walk(view, out) {
    out.push(view);
    if (ViewGroup.class.isInstance(view)) {
      const group = Java.cast(view, ViewGroup);
      for (let i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), out);
    }
    return out;
  }
  function activeSettingActivity() {
    const iterator = ActivityThread.currentActivityThread().mActivities.value.values().iterator();
    while (iterator.hasNext()) {
      const record = Java.cast(iterator.next(), Java.use('android.app.ActivityThread$ActivityClientRecord'));
      const activity = Java.cast(record.activity.value, Activity);
      if (!activity.isFinishing() && !record.paused.value &&
          String(activity.getClass().getName()).endsWith('.SettingLinkActivity')) return Java.retain(activity);
    }
    return null;
  }
  function fail(error) { console.log('FAIL setting link selection: ' + error); }
  function run() {
    Java.perform(function () {
      try {
        const activity = activeSettingActivity();
        if (!activity) throw new Error('SettingLinkActivity is not resumed');
        Java.scheduleOnMainThread(function () {
          try {
            const search = Java.cast(field(activity, 'search'), EditText);
            search.getText().clear();
            search.append(Java.use('java.lang.String').$new('スレ内検索にID'));
            setTimeout(function () { Java.perform(function () {
              try {
                Java.scheduleOnMainThread(function () {
                  try {
                    const list = Java.cast(field(activity, 'list'), ViewGroup);
                    let views = walk(list, []);
                    let label = views.find(v => TextView.class.isInstance(v) &&
                      String(Java.cast(v, TextView).getText()) === wanted);
                    if (!label) throw new Error('filtered option row is missing');
                    let row = Java.cast(label.getParent(), ViewGroup).getParent();
                    let parts = walk(Java.cast(row, ViewGroup), []);
                    let include = parts.find(v => CheckBox.class.isInstance(v) &&
                      String(Java.cast(v, CheckBox).getText()) === 'リンクに含める');
                    let target = parts.find(v => Switch.class.isInstance(v));
                    if (!include || !target) throw new Error('per-option include and ON/OFF controls are missing');
                    Java.cast(target, Switch).setChecked(false);
                    views = walk(list, []);
                    label = views.find(v => TextView.class.isInstance(v) &&
                      String(Java.cast(v, TextView).getText()) === wanted);
                    if (!Java.cast(label, TextView).performLongClick()) throw new Error('OFF long press was not handled');
                    const clipService = Java.cast(app.getSystemService('clipboard'), Clipboard);
                    let command = String(clipService.getPrimaryClip().getItemAt(0).coerceToText(app));
                    const Request = Java.use('app.morphe.extension.chmate.SettingLinkRequest');
                    let parsed = Request.parse(command);
                    if (!command.endsWith('.false') || String(parsed.name.value) !== wanted)
                      throw new Error('OFF setting string was incorrect: ' + command);
                    views = walk(list, []);
                    label = views.find(v => TextView.class.isInstance(v) &&
                      String(Java.cast(v, TextView).getText()) === wanted);
                    row = Java.cast(label.getParent(), ViewGroup).getParent();
                    parts = walk(Java.cast(row, ViewGroup), []);
                    include = parts.find(v => CheckBox.class.isInstance(v) &&
                      String(Java.cast(v, CheckBox).getText()) === 'リンクに含める');
                    target = parts.find(v => Switch.class.isInstance(v));
                    Java.cast(target, Switch).setChecked(true);
                    views = walk(list, []);
                    label = views.find(v => TextView.class.isInstance(v) &&
                      String(Java.cast(v, TextView).getText()) === wanted);
                    row = Java.cast(label.getParent(), ViewGroup).getParent();
                    parts = walk(Java.cast(row, ViewGroup), []);
                    include = parts.find(v => CheckBox.class.isInstance(v) &&
                      String(Java.cast(v, CheckBox).getText()) === 'リンクに含める');
                    Java.cast(include, CheckBox).setChecked(true);
                    const selected = Java.cast(field(activity, 'selected'), Java.use('java.util.Map'));
                    if (selected.size() !== 1) throw new Error('selected setting count was not 1');
                    const chosen = Java.cast(selected.values().iterator().next(),
                      Java.use('app.morphe.extension.chmate.SettingLinkRequest'));
                    if (String(chosen.value.value) !== 'true') throw new Error('selected target was not ON');
                    views = walk(list, []);
                    label = views.find(v => TextView.class.isInstance(v) &&
                      String(Java.cast(v, TextView).getText()) === wanted);
                    if (!Java.cast(label, TextView).performLongClick()) throw new Error('long press was not handled');
                    command = String(clipService.getPrimaryClip().getItemAt(0).coerceToText(app));
                    parsed = Request.parse(command);
                    if (!command.endsWith('.true') || String(parsed.name.value) !== wanted)
                      throw new Error('copied setting string does not describe the selected setting: ' + command);
                    if (String(prefs.getAll().toString()) !== before) throw new Error('settings were changed while creating the link');
                    console.log('PASS OFF and ON values copy the corresponding setting string');
                    console.log('PASS per-option selection and ON/OFF control');
                    console.log('PASS long press copied: ' + command);
                    console.log('PASS copy did not change preferences (' + pkg + ')');
                    activity.finish();
                  } catch (error) { fail(error); }
                });
              } catch (error) { fail(error); }
            }); }, 500);
          } catch (error) { fail(error); }
        });
      } catch (error) { fail(error); }
    });
  }
  run();
});
