// Exercise the production Bakusai transport with synthetic responses and no upstream traffic.
rpc.exports.test = () => new Promise((resolve, reject) => Java.perform(() => {
    const app = Java.use('android.app.ActivityThread').currentApplication();
    if (!/\.reporter(191|226|242)$/.test(String(app.getPackageName()))) return reject(Error('Isolated ChMate required'));
    const root = 'app.morphe.extension.chmate.';
    const Gateway = Java.use(root + 'SiteBoardGateway');
    const Transport = Java.use(root + 'SiteBoardGateway$HttpTransport');
    const Response = Java.use(root + 'SiteBoardGateway$Response');
    const clock = Java.use('android.os.SystemClock');
    const prefs = app.getSharedPreferences('haiagaru.test.bakusai-list-pacing', 0);
    const gateway = Gateway.$new.overload('android.content.SharedPreferences', root + 'SiteBoardGateway$Transport')
        .call(Gateway, prefs, null);
    const field = Gateway.class.getDeclaredField('transport');
    field.setAccessible(true);
    const transport = Java.cast(field.get(gateway), Transport);
    const request = Transport.request.overload('java.lang.String', '[B', 'java.lang.String',
        'java.lang.String', 'java.lang.String', root + 'SiteBoardProtocol$Board', 'java.lang.String', 'int');
    const listing = 'https://bakusai.com/thr_tl/acode=7/ctgid=148/bid=1548/';
    const thread = 'https://bakusai.com/thr_res/acode=7/ctgid=148/bid=1548/tid=13429181/';
    const checks = [];
    const starts = [];
    let limited = false;
    function check(condition, label) { if (!condition) throw Error(label); checks.push(label); }
    request.implementation = function (url, body, type, referrer, ua, board, id, readTimeout) {
        if (!this.equals(transport)) return request.call(this, url, body, type, referrer, ua, board, id, readTimeout);
        if (body !== null) throw Error('Unexpected write request');
        starts.push(Number(clock.elapsedRealtime()));
        return Response.$new(limited ? 429 : 200, Java.array('byte', []),
            'text/html; charset=UTF-8', null, limited ? '65' : null);
    };
    try {
        check(gateway.bakusaiListInterval() === 0, 'pacing is initially off');
        check(gateway.configuredBakusaiListInterval() === 2500, 'default configured interval is 2500 ms');
        prefs.edit().putInt('bakusaiListIntervalMs', 600).putBoolean('paceBakusaiList', true).commit();
        transport.get(listing);
        transport.get(listing);
        check(starts[1] - starts[0] >= 575, 'custom list delay applies between requests (' + (starts[1] - starts[0]) + ' ms)');
        prefs.edit().putBoolean('paceBakusaiList', false).commit();
        transport.get(listing);
        transport.get(listing);
        check(starts[3] - starts[2] < 450, 'list delay is skipped when switched off');
        transport.get(thread);
        check(starts[4] - starts[3] >= 2475, 'thread body still uses 2500 ms (' + (starts[4] - starts[3]) + ' ms)');
        transport.get(listing);
        check(starts[5] - starts[4] < 450, 'list does not inherit the previous thread interval');
        limited = true;
        try { transport.get(listing); } catch (expected) { /* The 429 is surfaced immediately. */ }
        const before = starts.length;
        let suppressed = false;
        try { transport.get(listing); } catch (expected) { suppressed = true; }
        check(suppressed && starts.length === before, 'the shared cooldown blocks the next request after 429');
        resolve(checks);
    } catch (error) { reject(error); }
    finally {
        request.implementation = null;
        prefs.edit().remove('bakusaiListIntervalMs').remove('paceBakusaiList').commit();
    }
}));
