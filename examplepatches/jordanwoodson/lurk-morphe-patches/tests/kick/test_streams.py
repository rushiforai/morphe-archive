#!/usr/bin/env python3
"""Hide streams on Kick: run the production interceptor (KickHttp, KickStreams, StreamFilter) on answers shaped like
Kick's API gave them on 2026-12-22 (names and numbers made up).

Usage: python3 tests/kick/test_streams.py
Requires the configured JDK; no APK, Android SDK or device. bin/test-kick-chat runs one list through the app's real
OkHttp on ART.

With the switch on, streams, videos and clips of a hidden channel or category, or with a hidden word in the title,
the translated title or a tag, are left out of Home, Browse, category pages and search; hidden categories lose their
tiles. Everything else in the answer (order, cursors, unknown fields, nulls, large IDs) stays. On one category's own
page the category hides nothing. Following, a channel's own pages, the channels and categories a search finds, other
hosts, failed answers and answers that aren't JSON pass through as the same object. With the switch off, or on with
empty lists, nothing is read. A change applies to the next answer without a new client.
"""
import json
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parent))
from test_http import DOUBLES, HELPERS, JSON_DOUBLE, run  # noqa: E402


def stream(slug, category, title, tags=(), **more):
    return {'id': '01a29e9c-5030-710a-8280-4117d856b09d', 'title': title, 'viewer_count': 5369,
            'channel': {'id': 96701063, 'slug': slug, 'username': slug.replace('-', '_').title()},
            'category': {'id': 8, 'name': category, 'slug': category.lower().replace(' ', '-')},
            'tags': list(tags), 'is_mature': False, 'end': None} | more


def category(name, ident):
    return {'id': ident, 'name': name, 'slug': name.lower().replace(' ', '-'), 'tags': ['spoiler'], 'description': None,
            'category': {'id': 2, 'name': 'Slots', 'slug': 'slots'}}


STREAMS = [
    stream('alpha', 'Just Chatting', 'Hello'),
    stream('bad-guy', 'Just Chatting', 'Hi'),
    stream('beta', 'Slots', 'Win big'),
    stream('gamma', 'Chess', 'No SPOILER here'),
    stream('delta', 'Chess', 'Spoilers ahead'),
    stream('epsilon', 'Chess', 'Opening', ['English', 'spoiler']),
    stream('zeta', 'Chess', 'こんにちは', translated_title='A spoiler, translated'),
    stream('eta', 'Chess', 'Quiet', ['English'], viewer_count=9007199254740993),
]
LEFT = ['alpha', 'delta', 'eta']
LIST = {'data': {'livestreams': STREAMS, 'pagination': {'next_cursor': 'eyJvIjoyNH0'}}, 'message': 'Success'}
SEARCH = {'data': {
    'categories': [{'name': 'Slots', 'slug': 'slots', 'is_mature': False}],
    'channels': [{'slug': 'bad-guy', 'username': 'Bad_Guy', 'is_live': True}],
    # Suggestions: the channel is only a slug beside the title.
    'livestreams': [{'slug': 'bad-guy', 'title': 'Hi', 'language': 'en'}, {'slug': 'alpha', 'title': 'Hello', 'language': 'en'}],
}, 'message': 'success'}
CATEGORIES = [category('Slots', 28), category('Chess', 30)]
PAGE = {'current_page': 1, 'data': CATEGORIES, 'next_page_url': None}

M, W, K, S = 'https://mobile.kick.com', 'https://web.kick.com', 'https://kick.com', 'https://search.kick.com'


def only(answer, slugs, key='livestreams'):
    inner = answer['data'] | {key: [s for s in answer['data'][key] if (s.get('channel') or s)['slug'] in slugs]}
    return answer | {'data': inner}


# url, answer, what is left (None: the very same response)
CASES = [
    (f'{M}/api/v1/livestreams?limit=24&sort=viewer_count_desc', LIST, only(LIST, LEFT)),
    (f'{W}/api/v1/livestreams/featured?language=en', LIST, only(LIST, LEFT)),
    (f'{M}/api/v1/recommendations/livestreams?lang_code=en', LIST, only(LIST, LEFT)),
    (f'{M}/api/v1/recommendations/livestreams/list?limit=24', LIST, only(LIST, LEFT)),
    (f'{S}/api/v1/search/enriched?query=x', LIST, only(LIST, LEFT)),
    # Nested one level deeper, as a list of sections would be.
    (f'{M}/api/v1/recommendations/livestreams', {'data': [LIST['data']]}, {'data': [only(LIST, LEFT)['data']]}),
    # One category's page: its own name hides nothing, channels and words still do.
    (f'{M}/api/v1/livestreams?category_id=28&limit=24', LIST, only(LIST, LEFT + ['beta'])),
    (f'{M}/api/v1/categories/28/clips?sort=views', {'data': {'clips': STREAMS, 'cursor': 'x'}},
     only({'data': {'clips': STREAMS, 'cursor': 'x'}}, LEFT + ['beta'], 'clips')),
    (f'{M}/api/v1/clips?sort=views&time=day', {'data': {'clips': STREAMS, 'cursor': 'x'}},
     only({'data': {'clips': STREAMS, 'cursor': 'x'}}, LEFT, 'clips')),
    (f'{S}/api/v1/search?query=b', SEARCH, only(SEARCH, ['alpha'])),
    (f'{K}/api/v1/categories/top', CATEGORIES, CATEGORIES[1:]),
    (f'{K}/api/v1/subcategories?limit=32&page=1', PAGE, PAGE | {'data': CATEGORIES[1:]}),
    # Nothing hidden in it.
    (f'{M}/api/v1/livestreams?limit=24', only(LIST, LEFT), None),
    (f'{K}/api/v1/categories/top', CATEGORIES[1:], None),
    # Not lists Hide streams covers.
    (f'{K}/api/v2/channels/followed-page', LIST, None),
    (f'{M}/api/v1/channels/96701063/videos', {'data': STREAMS}, None),
    (f'{M}/api/v1/channels/96701063/clips?sort=views', {'data': {'clips': STREAMS}}, None),
    (f'{K}/api/v1/subcategories/slots', category('Slots', 28), None),
    (f'{K}/api/v1/categories/search?query=slots', {'data': CATEGORIES}, None),
    (f'{M}/api/v1/categories/28/events', LIST, None),
    ('https://example.com/api/v1/livestreams', LIST, None),
    ('https://notkick.com/api/v1/livestreams', LIST, None),
    # Odd answers.
    (f'{M}/api/v1/livestreams', {'data': {'livestreams': None}}, None),
    (f'{M}/api/v1/livestreams', {'data': {'livestreams': ['bad-guy', 5, None, {}, {'title': 'spoiler'}]}}, None),
]

PROBE = r'''
import io.github.jordanwoodson.extension.shared.kick.KickHttp;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import java.io.IOException;
import java.nio.file.*;
import okhttp3.*;
import org.json.*;

public class KickStreamsProbe {
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static Response ask(Interceptor interceptor, String url, Response answer) throws IOException {
        Request request = new Request("GET", url);
        return interceptor.intercept(new Interceptor.Chain() {
            public Request request() { return request; }
            public Response proceed(Request r) { check(r == request, "the request is passed on unchanged"); return answer; }
        });
    }

    static Interceptor interceptor() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        KickHttp.withInterceptor(builder);
        return builder.interceptors.isEmpty() ? null : builder.interceptors.get(0);
    }

    public static void main(String[] args) throws Exception {
        check(interceptor() == null, "no interceptor without the patch");
        Settings.values.put("stream_filter", "false");
        Settings.values.put("stream_blocked_channels", "@Bad-Guy");
        Settings.values.put("stream_blocked_categories", "slots");
        Settings.values.put("stream_blocked_words", "spoiler");
        Interceptor interceptor = interceptor();
        check(interceptor != null, "the patch adds the interceptor even while the switch is off, for a change without a restart");
        JSONArray cases = new JSONArray(new String(Files.readAllBytes(Paths.get(args[0])), "UTF-8"));
        for (String state : new String[] {"off", "on", "empty"}) {
            Settings.values.put("stream_filter", state.equals("off") ? "false" : "true");
            if (state.equals("empty")) for (String list : new String[] {"channels", "categories", "words"}) Settings.values.put("stream_blocked_" + list, " , ");
            for (int i = 0; i < cases.length(); i++) {
                JSONArray each = cases.getJSONArray(i);
                String url = each.getString(0);
                Response answer = new Response(each.getString(1));
                Response got = ask(interceptor, url, answer);
                if (!state.equals("on") || each.isNull(2)) {
                    check(got == answer && !answer.source.closed, state + ": " + url + " should pass unchanged, got " + got.body);
                    continue;
                }
                String expected = new JSONTokener(each.getString(2)).nextValue().toString();
                check(got.body.equals(expected), url + "\n  expected " + expected + "\n  got      " + got.body);
                check(answer.source.closed && got.source.contentType() == answer.source.contentType(), url + ": the first body is closed, its type kept");
            }
            String list = "https://mobile.kick.com/api/v1/livestreams";
            for (Response odd : new Response[] {new Response("<html>bad-guy</html>"), new Response(""), new Response("[1,"),
                    new Response(ResponseBody.create(null, cases.getJSONArray(0).getString(1)), false)}) {
                check(ask(interceptor, list, odd) == odd, state + ": a failed or unreadable answer passes unchanged: " + odd.body);
            }
        }
        System.out.println("PASS: Hide streams on Kick: " + cases.length() + " answers with the switch off, on, and on with empty lists");
    }
}
'''

if __name__ == '__main__':
    import tempfile
    with tempfile.NamedTemporaryFile('w', suffix='.json', encoding='utf-8') as fixtures:
        json.dump([[url, json.dumps(answer, ensure_ascii=False), None if left is None else json.dumps(left, ensure_ascii=False)]
                   for url, answer, left in CASES], fixtures, ensure_ascii=False)
        fixtures.flush()
        run('KickStreamsProbe', HELPERS, PROBE, [fixtures.name], extra=JSON_DOUBLE | DOUBLES)
