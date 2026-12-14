Java.perform(() => {
    const j = name => Java.use('app.morphe.extension.chmate.' + name);
    const application = Java.use('android.app.ActivityThread').currentApplication();
    const version = (String(application.getPackageName()).match(/\.(?:reporter|settingsdirectreview)(191|226|242)$/) || [])[1];
    if (!version) throw Error('isolated reporter required');
    const boardProtocol = j('SiteBoardProtocol');
    const menu = j('SiteBoardMenuProtocol');
    const nativeData = j('SiteNativeData');
    const post = j('SitePostProtocol');
    const tanuki = j('TanukiProtocol');
    const catalog = j('SiteBoardCatalog');
    const id = '1797028049';
    const index = 'https://b.2ch2.net/zatsudan/i/';
    const target = 'https://b.2ch2.net/test/read.cgi/zatsudan/' + id + '/';
    const form = '<form action="/test/bbs.cgi?guid=on" method="post" accept-charset="UTF-8">' +
        '<input type=hidden name=bbs value=zatsudan><input type=hidden name=key value=' + id + '>' +
        '<input type=hidden name=session value=fixture><input name=FROM><input name=mail>' +
        '<textarea name=MESSAGE></textarea><input type=submit name=submit value=投稿></form>';
    const row = (n, body) => '<div><font><a href="' + target + n + '">' + n + '</a>:名無し 12/13 19:20 ID:test</font><br>' + body + '<hr></div>';
    function check(value, label) { if (!value) throw Error(label); }
    function rejected(fn, label) {
        let failed = false;
        try { fn(); } catch (error) { failed = true; }
        check(failed, label);
    }
    try {
        const board = boardProtocol.address(index);
        const gateway = j('SiteBoardGateway');
        const response = j('SiteBoardGateway$Response');
        if (typeof LIVE_BOARD_ENABLED === 'undefined')
            check(!gateway.get(application).siteEnabled('tanuki'), 'experimental board starts disabled');
        const Key = gateway.KEY_PATTERN.value;
        check(new RegExp('^' + Key + '$').test(String(catalog.key(board))), 'native board alias');
        check(String(board.indexUrl()) === index && String(board.replyFormUrl(id)) === target + '1-', 'HTTP routes');
        check(String(boardProtocol.address(target + '3').thread.value) === id, 'thread and anchor recognized');
        rejected(() => boardProtocol.address('https://b.2ch2.net.evil.test/zatsudan/'), 'other origin refused');
        check(menu.parse('tanuki', '').size() === 2, 'board can be registered without fetching contents');
        const entries = boardProtocol.topics.overload('app.morphe.extension.chmate.SiteBoardProtocol$Board','java.lang.String')
            .call(boardProtocol, board, '<a href="' + target + 'i"><i>NEW</i> テスト (3)</a><a href="' + target + 'i">重複 (4)</a>');
        check(entries.size() === 1, 'duplicate topic ID removed');
        const initial = '<title>スレ名 - 雑談たぬき</title><font>1/1頁 (3件)</font>' +
            row(1,'最初のレス') + row(2,'あぼーん') +
            row(3,'<a resnum="1">1</a><br>二行目<script>discard()</script>');
        const thread = tanuki.thread(board, id, initial, null);
        check(thread.entries.value.size() === 3, 'all numbered responses are present');
        const entryClass = j('SiteBoardProtocol$Entry');
        const first = Java.cast(thread.entries.value.get(0), entryClass);
        const third = Java.cast(thread.entries.value.get(2), entryClass);
        const body = String(third.body.value);
        check(String(first.original.value) === '1' && String(third.original.value) === '3' &&
            body.includes('&gt;&gt;1<br>二行目') && !body.includes('discard()'),
            'parsed response keeps number, anchor and line break: ' + first.original.value + ',' + third.original.value + ',' + JSON.stringify(body));
        const fragment = Java.use('java.lang.String').$new(row(3, '日本語の返信'));
        const source = response.$new(200, fragment.getBytes('windows-31j'), 'text/html; charset=UTF-8', null);
        check(String(source.text(true)) === String(fragment), 'mislabelled AJAX reply decoded on Android');
        const correctlyLabelled = response.$new(200, fragment.getBytes('UTF-8'), 'text/html; charset=UTF-8', null);
        check(String(correctlyLabelled.text(true)) === String(fragment), 'UTF-8 replies stay intact');
        const plan = post.reply(board,id,form,'投稿者','sage','>>1\n返信','');
        const fields = plan.fields.value;
        check(String(fields.get('key')) === id && String(fields.get('session')) === 'fixture' &&
            String(fields.get('MESSAGE')) === '>>1\n返信', 'trusted native reply fields');
        rejected(() => post.reply(board,id,form.replace('/test/bbs.cgi','https://example.org/test/bbs.cgi'),'','','返信',''), 'posting cross-site refused');
        rejected(() => post.reply(board,id,form.replace('value='+id,'value=1797020000'),'','','返信',''), 'another thread refused');
        rejected(() => post.reply(board,id,form.replace('session','missing'),'','','返信',''), 'missing real session refused');
        check(post.success(board,id,200,null,'success:4') && !post.success(board,id,403,null,'success:4') && !post.success(board,id,200,null,'<html>確認</html>'), 'confirmed success only');
        const noharaId = '1781151116';
        const noharaUrl = 'https://v.2ch2.net/test/read.cgi/nohara/' + noharaId + '/';
        const nohara = boardProtocol.address(noharaUrl + 'i');
        check(String(nohara.thread.value) === noharaId && String(nohara.threadUrl(noharaId)) === noharaUrl,
            'requested mobile thread URL stays on nohara');
        check(String(catalog.key(nohara)) !== String(catalog.key(board)), 'independent native board');
        const boardKey = String(catalog.key(board)), noharaKey = String(catalog.key(nohara));
        const stored = JSON.stringify([
            {key: boardKey, url: String(board.url.value), name: '雑談たぬき'},
            {key: noharaKey, url: String(nohara.url.value), name: 'たぬき（nohara）'},
            {key: 'hx' + 'f'.repeat(32), url: String(nohara.url.value)}
        ]);
        const restored = gateway.readSavedBoards(stored).boards.value;
        check(restored.size() === 2 && restored.containsKey(boardKey) && restored.containsKey(noharaKey),
            'both Tanuki registrations survive startup; invalid aliases are rejected');
        const noharaForm = form.replace('zatsudan','nohara').replace(id,noharaId);
        const noharaPlan = post.reply(nohara,noharaId,noharaForm,'','','reply','');
        check(String(noharaPlan.url.value).startsWith('https://v.2ch2.net/'), 'reply host');
        const splitForm = "<meta charset='Shift_JIS'><table><form action='/test/bbs.cgi' method='post'>" +
            "<tr><td><textarea name=MESSAGE></textarea></td></tr></table>" +
            "<input type=hidden name=bbs value=nohara><input type=hidden name=key value=" + noharaId + ">" +
            "<input type=hidden name=session value=fixture></form>";
        const splitPlan = post.reply(nohara,noharaId,splitForm,'','','test','');
        check(String(splitPlan.fields.value.get('session')) === 'fixture' &&
            String(splitPlan.charset.value) === 'windows-31j', 'form-owned controls and Shift_JIS');
        const mobilePlan = post.reply(nohara,noharaId,splitForm.replace('<form ', '<form id=form1 '),'','','日本語の返信 😀','');
        const wire = Java.use('java.lang.String').$new(post.encoded(mobilePlan,'Haiagaru-fixture'), 'US-ASCII');
        check(String(mobilePlan.charset.value) === 'UTF-8' &&
            String(mobilePlan.fields.value.get('mode')) === 'ajax' &&
            String(Java.use('java.net.URLDecoder').decode(wire, 'UTF-8')).includes('MESSAGE=日本語の返信 😀'),
            'mobile composer encodes a Japanese reply and emoji');
        rejected(() => post.reply(nohara,noharaId,noharaForm.replace('/test/bbs.cgi',
            'https://b.2ch2.net/test/bbs.cgi'),'','','reply',''), 'POST to another Tanuki host refused');
        send({pass:true, version, transport:'fixtures only'});
    } catch (error) {
        send({pass:false,version,error:String(error.stack||error)});
    }
});
