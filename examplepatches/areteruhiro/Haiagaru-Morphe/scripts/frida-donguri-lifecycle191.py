import json
import subprocess
import sys
import threading
from pathlib import Path

import frida

serial = "d5497008"
package = "jp.co.airfront.android.a2chMate.haiagaru.settingsdirectreview191"
subprocess.run(["adb","-s",serial,"shell","monkey","-p",package,"1"], check=True, capture_output=True)
device = frida.get_device(serial, timeout=10)
pid = subprocess.check_output(["adb", "-s", serial, "shell", "pidof", package], text=True).split()[0]
session = device.attach(int(pid))
finished = threading.Event()
results = []
bundle = Path("build/frida-verification/frida-settings-ui-route.bundle.js")
bridge = bundle.read_text(encoding="utf-8").split("\n", 3)[3]
script = session.create_script(bridge + r"""
Java.perform(() => {

    const clock = Java.use('android.os.SystemClock');
    const ctx = Java.use('android.app.ActivityThread').currentApplication();
    const loader = Java.use('dalvik.system.DexClassLoader').$new(
        '/data/local/tmp/haiagaru-patrol-lock-v3.dex', ctx.getCodeCacheDir().getPath(), null, ctx.getClassLoader());
    const lockThread = Java.ClassFactory.get(loader).use('fixture.DonguriPatrolLockFixture');
    const ownerType = Java.use('o.pa');
    const callbackType = Java.use('o.pa$1');
    const unsafeType = Java.use('sun.misc.Unsafe');
    const unsafeField = unsafeType.class.getDeclaredField('theUnsafe');
    unsafeField.setAccessible(true);
    const unsafe = Java.cast(unsafeField.get(null), unsafeType);
    const owner = unsafe.allocateInstance(ownerType.class);
    const callback = unsafe.allocateInstance(callbackType.class);
    const boardType = Java.use('jp.syoboi.a2chMate.client.BBSUrlInfo');
    const info = boardType.c.overload('java.lang.String').call(boardType,
        'https://egg.5ch.io/test/read.cgi/android/1712886789/');
    if (!info.m()) throw new Error('Fixture did not select a Donguri board');
    const ownerField = callbackType.class.getDeclaredField('a');
    ownerField.setAccessible(true);
    ownerField.set(callback, owner);
    const boardField = ownerType.class.getDeclaredField('W');
    boardField.setAccessible(true);
    boardField.set(owner, info);
    const preflight = callbackType.class.getDeclaredMethod('e', Java.array('java.lang.Class', []));
    preflight.setAccessible(true);
    Java.scheduleOnMainThread(() => {
        const lock = lockThread.$new(Java.use('o.lo').s.overload().call(Java.use('o.lo')));
        const retained = Java.retain(lock);
        setTimeout(() => Java.perform(() => send({event: 'waiter', thread: retained.waiter().toString()})), 2200);
        lock.start();
        if (!lock.awaitLock()) throw new Error('Fixture did not acquire the patrol monitor');
        const start = clock.elapsedRealtime();
        preflight.invoke(callback, Java.array('java.lang.Object', []));
        send({event: 'returned', ms: clock.elapsedRealtime() - start});
        Java.scheduleOnMainThread(() => send({event: 'next-main', ms: clock.elapsedRealtime() - start}));
    });
});
""")
def on_message(message, data):
    print(json.dumps(message), flush=True)
    if message["type"] == "error":
        finished.set()
    if message["type"] == "send":
        results.append(message["payload"])
        if len(results) == 3:
            finished.set()
script.on("message", on_message)
script.load()
finished.wait(15)
session.detach()
values = {r["event"]: r for r in results}
assert len(values) == 3, values
if sys.argv[1] == "before":
    assert values["waiter"]["thread"] == "main" and values["returned"]["ms"] >= 1300, values
else:
    assert values["waiter"]["thread"] == "Haiagaru-DonguriRefresh" and values["returned"]["ms"] < 350, values
    assert values["next-main"]["ms"] < 500, values
print("PASS", sys.argv[1])
