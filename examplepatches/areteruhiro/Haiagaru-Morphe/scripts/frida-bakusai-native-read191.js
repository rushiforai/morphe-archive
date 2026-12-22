// Read-only native Bakusai smoke test in the isolated 191 app. No posting calls.
rpc.exports.test = function (mode) {
    return new Promise((resolve, reject) => Java.perform(() => {
        const app = Java.use('android.app.ActivityThread').currentApplication();
        if (!String(app.getPackageName()).endsWith('.reporter191')) {
            reject(new Error('Isolated 191 required'));
            return;
        }
        const root = 'app.morphe.extension.chmate.';
        const gatewayType = Java.use(root + 'SiteBoardGateway');
        const gateway = gatewayType.get(app);
        const protocol = Java.use(root + 'SiteBoardProtocol');
        const http = Java.use(root + 'SiteBoardGateway$HttpTransport');
        const response = Java.use(root + 'SiteBoardGateway$Response');
        const nativeChain = Java.use('o.putShortArray');
        const ctor = nativeChain.$init.overload('o.putFloat', 'java.util.List', 'int', 'o.putCharArray',
            'o.r8lambda17vlhACr7B0IDgCdn1Q67LKhir8', 'int', 'int', 'int');
        const request = http.get.overload('java.lang.String', root + 'BakusaiReadProgress');
        const clock = Java.use('android.os.SystemClock');
        const toast = Java.use('android.widget.Toast').makeText.overload('android.content.Context', 'java.lang.CharSequence', 'int');
        const popup = Java.use('android.widget.PopupWindow').showAtLocation.overload('android.view.View', 'int', 'int', 'int');
        const dismiss = Java.use('android.widget.PopupWindow').dismiss.overload();
        const picker = Java.use(root + 'BoardUrlPicker');
        const textView = Java.use('android.widget.TextView');
        const javaString = Java.use('java.lang.String');
        const threadId = mode === 'live' ? '13429181' : '1999999999';
        const address = 'https://bakusai.com/thr_res/acode=3/ctgid=123/bid=1122/tid=' + threadId + '/';
        const observations = {mode, timeouts: [], fetches: [], toasts: [], banner: null, rowsSent: null, dismissed: false};
        let starting = null;
        let restored = false;

        function restore() {
            if (restored) return;
            restored = true;
            for (const method of [ctor, request, toast, popup, dismiss, send]) method.implementation = null;
        }
        function complete() {
            restore();
            observations.elapsedMs = Number(clock.elapsedRealtime()) - starting;
            resolve(observations);
        }
        function isBanner(window) {
            const content = window.getContentView();
            return content && textView.class.isInstance(content) &&
                String(Java.cast(content, textView).getText()).includes('爆サイのスレ本文');
        }
        function fixture(older) {
            const title = '<title>試験｜4レス｜爆サイ.com</title><h1 id=title_thr>試験</h1>';
            const article = older ? '<div id=thr_pager><a href="/old">前スレ</a></div>' : '先頭レス';
            const first = older ? 1 : 3;
            return title + '<div class=thr_id>' + threadId + '</div><div id=threadBody>' + article +
                '</div><div id=res_list>' + [first, first + 1].map(n =>
                    '<div class=res_list_article id=res' + n + '><div class=resbody>試験本文' + n + '</div></div>'
                ).join('') + '</div><a href="' + address + 'p=2/tp=1/">次</a>';
        }

        const send = gatewayType.send.overload('java.net.Socket', 'int', 'java.lang.String', '[B');
        ctor.implementation = function (call, interceptors, index, exchange, req, connect, read, write) {
            ctor.call(this, call, interceptors, index, exchange, req, connect, read, write);
            const url = String(req.f.value);
            if (url.startsWith('http://127.0.0.1:')) observations.timeouts.push({path: url.replace(/^http:[^/]*[/][/][^/]+/, ''), readMs: Number(this.a.value)});
        };
        toast.implementation = function (context, text, duration) {
            if (starting !== null) {
                const message = String(text);
                if (/timeout|timed out|タイムアウト|新着/i.test(message)) observations.toasts.push(message);
            }
            return toast.call(this, context, text, duration);
        };
        popup.implementation = function (anchor, gravity, x, y) {
            if (isBanner(this)) observations.banner = String(Java.cast(this.getContentView(), textView).getText());
            return popup.call(this, anchor, gravity, x, y);
        };
        dismiss.implementation = function () {
            if (isBanner(this)) observations.dismissed = true;
            return dismiss.call(this);
        };
        request.implementation = function (url, progress) {
            const value = String(url);
            if (!value.startsWith(address)) return request.call(this, url, progress);
            observations.fetches.push(Number(clock.elapsedRealtime()) - starting);
            if (mode === 'live') return request.call(this, url, progress);
            const older = value.includes('/p=2/');
            if (older) Java.use('java.lang.Thread').sleep(33000);
            const bytes = javaString.$new(fixture(older)).getBytes('UTF-8');
            return response.$new(200, bytes, 'text/html; charset=UTF-8', null, null);
        };
        send.implementation = function (socket, code, type, bytes) {
            if (starting !== null && code === 200 && String(type).includes('Shift_JIS')) {
                const text = String(javaString.$new(bytes, 'windows-31j'));
                if (text.includes('<>') && !text.includes('.dat<>'))
                    observations.rowsSent = text.trimEnd().split('\n').length;
            }
            return send.call(this, socket, code, type, bytes);
        };
        Java.scheduleOnMainThread(() => {
            try {
                const board = protocol.address(address);
                const key = gateway.register(String(board.url.value), '爆サイ動作確認');
                gateway.boardEnabled.overload('java.lang.String', 'boolean').call(gateway, key, true);
                const local = gateway.nativeUrl(key, threadId);
                const intent = picker.destination(app, local, true);
                intent.addFlags(0x10000000);
                starting = Number(clock.elapsedRealtime());
                app.startActivity(intent);
                setTimeout(() => Java.perform(complete), mode === 'live' ? 57000 : 39500);
            } catch (error) { restore(); reject(error); }
        });
    }));
};
