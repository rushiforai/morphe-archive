// Run only in an isolated reporter app. Briefly stalls its main looper without input events.
rpc.exports.test = () => new Promise((resolve, reject) => Java.perform(() => {
    const J = name => Java.use(name);
    const prefix = 'app.morphe.extension.chmate.';
    const app = J('android.app.ActivityThread').currentApplication();
    if (!/\.haiagaru\.reporter(191|226|242)$/.test(String(app.getPackageName()))) {
        reject(Error('Isolated reporter required'));
        return;
    }
    const Logs = J(prefix + 'AnrLogs');
    const Sampler = J(prefix + 'AnrMainThreadSampler');
    const File = J('java.io.File');
    const AtomicFile = J('android.util.AtomicFile');
    const System = J('java.lang.System');
    const pid = J('android.os.Process').myPid();
    const fixturePid = 900000 + pid;
    const directory = File.$new(app.getNoBackupFilesDir(), 'haiagaru-anr-samples');
    const real = AtomicFile.$new(File.$new(directory, pid + '.sample'));
    const fixture = AtomicFile.$new(File.$new(directory, fixturePid + '.sample'));
    const checks = [];
    let ownedFixture = false;
    const check = (ok, label) => {
        if (!ok) throw Error(label);
        checks.push(label);
    };
    const render = (trace, sample) => {
        const report = J('java.lang.StringBuilder').$new();
        Logs.appendTrace(report, trace, fixturePid, sample);
        return String(report.toString());
    };
    function formatTests(sample) {
        const unrelated = '----- pid 99 at 2026 -----\n"main" prio=5 tid=1\n  at other.Thread.run(Other.java:1)\n';
        const opener = '----- pid ' + fixturePid + ' at 2026 -----\n';
        const header = '"main" prio=5 tid=1\n';
        const nativeStack = '  native: #00 libbinder.so\n';
        const javaStack = '  at fixture.Main.run(Main.java:12)\n';
        const exit = J('android.app.ApplicationExitInfo');
        const userExit = exit.REASON_USER_REQUESTED.value;
        check(Logs.isAnrExit(exit.REASON_ANR.value, '', fixturePid),
            'Android-confirmed ANR is kept without a trace');
        check(Logs.isAnrExit(userExit, opener + header + javaStack, fixturePid),
            'User-requested exit keeps the matching prior Android ANR trace');
        check(!Logs.isAnrExit(userExit, unrelated, fixturePid) && !Logs.isAnrExit(userExit, '', fixturePid)
            && !Logs.isAnrExit(userExit, header + javaStack, fixturePid)
            && !Logs.isAnrExit(exit.REASON_CRASH_NATIVE.value, opener + header + javaStack, fixturePid),
            'Ordinary exits, unrelated processes and native tombstones are not imported as ANR');
        const longPrefix = 'x'.repeat(25000) + '\n';
        const android = render(longPrefix + unrelated + opener + header + nativeStack + javaStack + '"worker" tid=2\n', sample);
        const uploaded = android.slice(0, 24000);
        check(uploaded.includes('fixture.Main.run') && !uploaded.includes('other.Thread.run'),
            'Android main stack for the matching process fits into the upload limit');
        check(!uploaded.includes('Haiagaru sample during a stall'), 'Android Java frames take priority');
        const noTrace = render('', sample);
        check(noTrace.includes('Haiagaru sample during a stall') && noTrace.includes('Sample time:'),
            'Missing Android trace uses persisted sample');
        const nativeOnly = render(opener + header + nativeStack, sample);
        check(nativeOnly.includes('libbinder.so') && nativeOnly.includes('Haiagaru sample during a stall'),
            'Native-only Android trace includes the Java sample');
        check(render(unrelated, null).includes('Main-thread Java stack unavailable.'),
            'Missing sample and mismatched process remain explicit');
    }

    Java.scheduleOnMainThread(() => J('android.os.SystemClock').sleep(6200));
    setTimeout(() => Java.perform(() => {
        try {
            const input = J('java.io.DataInputStream').$new(real.openRead());
            let timestamp, delay, stack;
            try {
                check(input.readInt() === 1, 'Sampler wrote the expected file format');
                timestamp = Number(input.readLong());
                delay = Number(input.readLong());
                stack = String(input.readUTF());
            } finally { input.close(); }
            check(delay >= 4000 && stack.includes('android.os.SystemClock.sleep'),
                'Worker recorded the stalled Android main looper stack');
            check(!File.$new(directory, fixturePid + '.sample').exists(), 'Fixture uses an unused PID');
            const stream = fixture.startWrite();
            ownedFixture = true;
            const output = J('java.io.DataOutputStream').$new(stream);
            output.writeInt(1);
            output.writeLong(timestamp);
            output.writeLong(delay);
            output.writeUTF(stack);
            fixture.finishWrite(stream);
            const sample = Sampler.forExit(app, fixturePid, System.currentTimeMillis());
            check(sample !== null, 'Next-start reader can recover the recent sample for the same PID');
            check(Sampler.forExit(app, fixturePid, timestamp - 1) === null
                && Sampler.forExit(app, fixturePid, timestamp + 120001) === null
                && Sampler.forExit(app, pid, timestamp + 50) === null,
            'Future, expired and current-process samples are ignored');
            formatTests(sample);
            resolve({app: String(app.getPackageName()), checks});
        } catch (error) {
            reject(Error(String(error.stack || error)));
        } finally {
            if (ownedFixture) fixture.delete();
            real.delete();
        }
    }), 7000);
}));
