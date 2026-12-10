rpc.exports.test = () => new Promise((resolve, reject) => Java.perform(() => {
    try {
        const pkg = String(Java.use('android.app.ActivityThread').currentApplication().getPackageName());
        const version = pkg.slice(-3);
        if (!/\.haiagaru\.reporter(191|226|242)$/.test(pkg)) throw Error('Isolated ChMate required');
        const H = Java.use('app.morphe.extension.chmate.Haiagaru');
        const html = Java.use('android.text.Html');
        const text = '日本語 🪽\u200b\n次の行';
        const encoded = '日本語 &#x1fabd;&#x200b;\n次の行';
        const checks = [];
        function check(value, label) {
            if (!value) throw Error(label);
            checks.push(label);
        }
        for (const host of ['kenmo.org', '00c.org']) {
            const url = 'https://' + host + '/poverty/';
            check(String(H.prepareExternalEmojiBody(url, text)) === encoded, host + ' body');
            check(String(H.prepareLegacyKenmoSubject(url, text)) === encoded, host + ' subject');
        }
        const JString = Java.use('java.lang.String');
        const javaText = JString.$new(encoded);
        const wire = javaText.getBytes('windows-31j');
        const decoded = Java.use('java.lang.String').$new(wire, 'windows-31j');
        check(String(JString.valueOf.overload('java.lang.Object').call(JString, html.fromHtml(decoded, 0))) === text.replace('\n', ' '), 'MS932 and entity round-trip');
        check(String(H.prepareExternalEmojiBody('https://kenmo.org/poverty/', encoded)) === encoded, 'No double escaping');
        for (const host of ['egg.5ch.io', 'bbs.eddibb.cc', 'kenmo.org.example']) {
            const url = 'https://' + host + '/test/';
            check(String(H.prepareExternalEmojiBody(url, text)) === text, host + ' unchanged');
        }
        if (version !== '191') {
            const type = Java.use(version === '226' ? 'o.setBorderWidth' : 'jp.syoboi.a2chMate.postdata.PostData');
            const original = type.$new('https://kenmo.org/poverty/', 'secondary', 'name', 'mail', text, text, 123, 456, 'a', 'b', 'c');
            function field(object, name) {
                const field = type.class.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(object);
            }
            const subject = version === '226' ? 'h' : 'g';
            const body = version === '226' ? 'e' : 'd';
            const copy = H.prepareExternalEmojiPost(original);
            check(String(field(copy, subject)) === encoded, 'Native subject field');
            check(String(field(copy, body)) === encoded, 'Native MESSAGE field');
            check(String(field(original, subject)) === text && String(field(original, body)) === text,
                'Original draft remains intact');
        } else {
            const url = 'http://kenmo.org/poverty/';
            check(String(H.prepareExternalEmojiBodyFromPostFields(url, text, 'name', 'mail', text, '', '', '', '')) === encoded,
                'Legacy outgoing constructor body');
        }
        resolve({version, checks});
    } catch (e) {
        reject(Error(String(e.stack || e)));
    }
}));
