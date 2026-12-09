rpc.exports.test = () => new Promise((resolve, reject) => Java.perform(() => {
    try {
        const app = Java.use('android.app.ActivityThread').currentApplication();
        const packageName = String(app.getPackageName());
        if (!/\.haiagaru\.reporter(191|226|242)$/.test(packageName)) {
            throw Error('Isolated Haiagaru app required');
        }
        const prefix = 'app.morphe.extension.chmate.';
        const Importer = Java.use(prefix + 'ArchivedThreadImporter');
        const Info = Java.use(prefix + 'ArchivedThreadImporter$ThreadInfo');
        const Haiagaru = Java.use(prefix + 'Haiagaru');
        const Cleanup = Java.use(prefix + 'EmojiTextCleanup');
        const StringClass = Java.use('java.lang.String');
        const saved = Cleanup.enabled.value;
        let checks = 0;
        function check(condition, label) {
            if (!condition) throw Error(label);
            checks++;
        }
        try {
            const nonSelectors = '漢\u{e0100} 🧑\u200d💻\n末尾';
            const variants = '\ufe0e\ufe0f&#65038;&#065039;&#x0FE0F;';
            const draft = variants + nonSelectors;
            Cleanup.enabled.value = true;
            check(String(Haiagaru.cleanOutgoingBody(draft)) === nonSelectors, 'standard outgoing text');
            check(String(Haiagaru.prepareExternalEmojiBody('https://bbs.eddibb.cc/liveedge/', draft))
                === nonSelectors.replace('\u200d', '&#8205;'), 'external outgoing text');
            Cleanup.enabled.value = false;
            check(String(Haiagaru.cleanOutgoingBody(draft)) === draft, 'selector toggle off');
            check(String(Haiagaru.cleanOutgoingBody('a\ufffd&#xFFFD;b')) === 'ab', 'replacement cleanup independent');
        } finally {
            Cleanup.enabled.value = saved;
        }

        const info = Info.parse('https://talk.jp/boards/tvd/1753284221/');
        const response = JSON.stringify({ data: { title: '確認', comments: [
            {body: '一行\r\n二行\n\n三行<br>四行\r五行'},
            {body: '次のレス\n続き'}
        ] } });
        const data = Importer.convertTalkJson(info, response);
        const text = String(StringClass.$new(data, 'MS932'));
        check(text.includes('一行<br>二行<br><br>三行<br>四行<br>五行'), 'Talk keeps CRLF, LF, CR and BR');
        check(text.includes('次のレス<br>続き'), 'Talk keeps line breaks in later posts');
        check(text.trimEnd().split('\n').length === 2, 'DAT stores one line per post');
        check(String(Importer.datMessage.overload('java.lang.String').call(Importer, '一行\n二行')) === '一行 二行',
            'archive HTML source wrapping still collapses');
        check(String(Importer.datMessage.overload('java.lang.String').call(Importer, '一行<br>\n二行')) === '一行<br>二行',
            'archive HTML BR does not double');
        resolve({packageName, checks});
    } catch (e) {
        reject(Error(String(e.stack || e)));
    }
}));
