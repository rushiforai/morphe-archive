#!/usr/bin/env python3
"""Checks that keep the README homepage and the GitHub Pages site honest."""
import os, re, unittest
from html.parser import HTMLParser
import _test_support as ts

ROOT = str(ts.ROOT)
_VOID_HTML_TAGS = frozenset({"area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "param", "source", "track", "wbr"})
headings = lambda md: [m.group(1).strip() for m in re.finditer(r"^#{2,3} +(.+)$", md, re.M)]
github_slug = lambda h: re.sub(r"[^\w\- ]", "", h.strip().lower()).replace(" ", "-")


def css_tokens(html):
    tokens = {}
    for name, value in re.findall(r"--([a-z-]+):\s*(#(?:[0-9A-Fa-f]{6}|[0-9A-Fa-f]{3})\b)", html): tokens.setdefault(name, value)
    return tokens


def contrast(a, b):
    def lum(hx):
        h = hx.lstrip("#"); h = "".join(c * 2 for c in h) if len(h) == 3 else h
        lin = [c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4 for c in (int(h[i:i + 2], 16) / 255 for i in (0, 2, 4))]
        return 0.2126 * lin[0] + 0.7152 * lin[1] + 0.0722 * lin[2]
    la, lb = sorted((lum(a), lum(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)


class _SiteParser(HTMLParser):
    def __init__(self): super().__init__(); self.tags = []
    def handle_starttag(self, tag, attrs): self.tags.append((tag, dict(attrs)))


class _TablistParser(HTMLParser):
    def __init__(self): super().__init__(); self._stack, self.empty_tablists = [], []
    def handle_starttag(self, tag, attrs):
        am = dict(attrs); is_tl = "tablist" in set((am.get("role") or "").split())
        if "tab" in set((am.get("role") or "").split()):
            for f in reversed(self._stack):
                if f[1]: f[2] = True; break
        if tag in _VOID_HTML_TAGS:
            if is_tl: self.empty_tablists.append((tag, am))
            return
        self._stack.append([tag, is_tl, False, am])
    def handle_endtag(self, tag):
        for idx in range(len(self._stack) - 1, -1, -1):
            if self._stack[idx][0] == tag:
                while len(self._stack) > idx:
                    if (f := self._stack.pop())[1] and not f[2]: self.empty_tablists.append((f[0], f[3]))
                break
    def close(self):
        super().close()
        while self._stack:
            if (f := self._stack.pop())[1] and not f[2]: self.empty_tablists.append((f[0], f[3]))


class ReadmeHomepageTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text, cls.site_text = ts.read_text("README.md"), ts.read_text("docs/index.html")
        cls.heads = headings(cls.text)
        m = re.search(r"^version\s*=\s*([^\s#]+)", ts.read_text("gradle.properties"), re.M)
        cls.current_tag = f"v{m.group(1)}" if m else None

    def test_banner_comes_first(self):
        self.assertIn('src="docs/banner.svg"', self.text.lstrip().splitlines()[0]); self.assertTrue(os.path.isfile(os.path.join(ROOT, "docs", "banner.svg")))
    def test_badges_for_ci_static_suite_release_and_licence(self):
        for needle in ("docs/badge-release.svg", "docs/badge-stars.svg", "docs/badge-forks.svg",
                       "docs/badge-license.svg", "docs/badge-ci.svg", "docs/badge-tests.svg"):
            self.assertIn(needle, self.text)
        # The download counter is no longer a committed SVG: the README points at the live badge
        # endpoint so the number is current on every load. Either form satisfies the contract.
        self.assertTrue("docs/badge-downloads.svg" in self.text or "/muhib-karim/Rambler-Bangla.svg" in self.text)
        self.assertNotIn("stats-card.svg", self.text)
    def test_required_sections_exist(self):
        for s in ("Install", "3-Keyboard Bangla Dictation", "Features", "Where Settings Live", "How it works", "Safety: fail-closed by design",
                  "Device-free CI", "Build from source", "Official releases & source-only repository", "FAQ", "Roadmap", "Links"):
            self.assertIn(s, self.heads, f"README is missing the '{s}' section")
    def test_architecture_mermaid_runs_guard_patch_runtime_verify(self):
        blocks = re.findall(r"```mermaid\n(.*?)```", self.text, re.S); self.assertTrue(blocks)
        pos = [blocks[0].find(s) for s in ("Fingerprint guard", "Smali patch", "Policy runtime", "Verify")]
        self.assertNotIn(-1, pos); self.assertEqual(pos, sorted(pos))
    def test_source_only_and_legal_note_are_explicit(self):
        low = self.text.lower()
        for needle in ("source-only", "zero apks", "not affiliated with google"): self.assertIn(needle, low)
    def test_latest_release_is_current(self):
        self.assertIsNotNone(self.current_tag); self.assertIn(self.current_tag, self.text); self.assertIn(self.current_tag, self.text.splitlines()[0] + "\n" + self.text[:3000])
    def test_relative_links_resolve(self):
        slugs, missing = {github_slug(h) for h in self.heads}, []
        for target in re.findall(r"\]\(([^)\s]+)\)|(?:href|src)=\"([^\"]+)\"", self.text):
            link = next(t for t in target if t)
            if link.startswith("#"):
                if link[1:] not in slugs: missing.append(link)
            elif not link.startswith(("http://", "https://", "mailto:")) and (path := link.split("#", 1)[0]) and not os.path.exists(os.path.join(ROOT, path)): missing.append(link)
        self.assertEqual(missing, [])
    def test_quoted_unit_test_count_matches_suite(self):
        count = unittest.TestLoader().discover(os.path.dirname(__file__)).countTestCases()
        self.assertEqual({int(n) for n in re.findall(r"(\d+) Python unit tests", self.text)}, {count})
    def test_quoted_static_suite_count_matches_run_tests(self):
        count = len(re.findall(r"check \$\?", ts.read_text("tests/run_tests.sh"))); self.assertGreater(count, 0)
        pats = (r"[Ss]tatic suite\*{0,2},?\s*(\d+) checks", r"(\d+) end-to-end checks", r"TEST SUITE: (\d+) passed, 0 failed")
        for name, text in (("README.md", self.text), ("docs/index.html", self.site_text)):
            self.assertEqual({int(n) for pat in pats for n in re.findall(pat, text)}, {count}, f"{name} mismatch")


class PagesSiteTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.html = ts.read_text("docs/index.html")
        p = _SiteParser(); p.feed(cls.html); cls.tags = p.tags

    def test_mobile_first_document_basics(self):
        self.assertRegex(self.html, r"<html lang=\"en\">")
        self.assertIn("width=device-width,initial-scale=1", [a.get("content", "").replace(" ", "") for t, a in self.tags if t == "meta" and a.get("name") == "viewport"])

    def test_no_external_scripts_styles_or_trackers(self):
        for tag, attrs in self.tags:
            if tag == "script": self.fail("the site must not load any script")
            if tag == "link" and attrs.get("href", "").startswith(("http://", "https://", "//")) and "canonical" not in (attrs.get("rel") or "").split(): self.fail("remote link")
            if tag in ("img", "iframe", "source"): self.assertFalse(attrs.get("src", "").startswith(("http://", "https://", "//")))
        for tr in ("google-analytics", "googletagmanager", "gtag(", "plausible", "matomo", "clarity.ms", "hotjar", "segment.io", "fonts.googleapis"):
            self.assertNotIn(tr, self.html)
        self.assertNotRegex(self.html, r"@import|url\(\s*['\"]?(https?:)?//")

    def test_colour_tokens_meet_wcag_aa(self):
        tokens = css_tokens(self.html)
        for fg, bg in (("text", "bg"), ("muted", "bg"), ("accent", "bg"), ("text", "surface"), ("muted", "surface"), ("on-accent", "accent")):
            self.assertIn(fg, tokens); self.assertIn(bg, tokens)
            self.assertGreaterEqual(contrast(tokens[fg], tokens[bg]), 4.5, f"--{fg} on --{bg} is below 4.5:1")

    def test_same_content_as_readme(self):
        ids = {a.get("id") for _, a in self.tags if a.get("id")}
        for sec in ("install", "layouts", "features", "how", "ci", "build", "safety", "releases", "faq", "roadmap", "links"): self.assertIn(sec, ids)
        self.assertIn("Not affiliated with Google", self.html)
        self.assertNotIn("stats-card.svg", self.html)
        self.assertNotIn('id="traction"', self.html)
        m = re.search(r"^version\s*=\s*([^\s#]+)", ts.read_text("gradle.properties"), re.M)
        self.assertIsNotNone(m); self.assertIn(f"v{m.group(1)}", self.html)

    def test_has_skip_link_and_landmarks(self):
        self.assertRegex(self.html, r'<a class="skip" href="#main">')
        names = {t for t, _ in self.tags}
        for lm in ("header", "nav", "main", "footer"): self.assertIn(lm, names)

    def test_local_assets_exist(self):
        for tag, attrs in self.tags:
            ref = attrs.get("src") or (attrs.get("href") if tag == "link" else None)
            if ref and not ref.startswith(("http", "#", "//", "data:")): self.assertTrue(os.path.exists(os.path.join(ROOT, "docs", ref)), ref)

    def test_no_tablist_without_tab_children(self):
        p = _TablistParser(); p.feed(self.html); p.close(); self.assertEqual(p.empty_tablists, [])

    def test_open_graph_and_twitter_meta_tags(self):
        metas = [a for t, a in self.tags if t == "meta"]
        og = {m.get("property"): (m.get("content") or "").strip() for m in metas if m.get("property")}
        for key in ("og:type", "og:url", "og:image:alt"): self.assertTrue(og.get(key))
        self.assertTrue(any((m.get("content") or "").strip() for m in metas if m.get("name") == "twitter:card" or m.get("property") == "twitter:card"))


if __name__ == "__main__":
    unittest.main()
