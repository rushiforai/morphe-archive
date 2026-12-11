/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.extension.lemonde;

/**
 * Adds a script to the HTML templates of the article pages. On an article for subscribers, the
 * script puts a button under the paywall's "Voir plus" that opens the article on archive.is:
 * https://archive.is/YYYYMMDD/&lt;article URL&gt;, with the date of the tap (archive.is then
 * shows the snapshot closest to that date, or offers to make one).
 */
@SuppressWarnings("unused")
public final class ArchiveLink {
    /**
     * The paywall block of an article page (#bloc_paywall) and its "Voir plus" button
     * (.paywall-view-more); the article's public URL is in the og:url meta tag of the page.
     */
    private static final String SCRIPT = "<script>(function () {"
            + "function addArchiveLink() {"
            + "  var more = document.querySelector('#bloc_paywall .paywall-view-more');"
            + "  var meta = document.querySelector('meta[property=\"og:url\"]');"
            + "  if (!more || !meta || !meta.content || document.getElementById('morphe-archive-link')) return;"
            + "  var url = meta.content.split('#')[0].split('?')[0];"
            + "  var link = document.createElement('a');"
            + "  link.id = 'morphe-archive-link';"
            + "  link.textContent = 'Lire sur archive.is';"
            + "  link.href = 'https://archive.is/' + url;"
            + "  link.style.cssText = 'display:block;margin:16px auto;padding:12px 24px;width:fit-content;"
            + "border:1px solid currentColor;border-radius:4px;font-family:Marr Sans,sans-serif;"
            + "font-weight:500;text-align:center;text-decoration:none;color:inherit;';"
            + "  link.addEventListener('click', function () {"
            + "    var now = new Date();"
            + "    var two = function (n) { return (n < 10 ? '0' : '') + n; };"
            + "    link.href = 'https://archive.is/' + now.getFullYear() + two(now.getMonth() + 1)"
            + "        + two(now.getDate()) + '/' + url;"
            + "  });"
            + "  more.parentNode.insertBefore(link, more.nextSibling);"
            + "}"
            + "if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', addArchiveLink);"
            + "else addArchiveLink();"
            + "})();</script>";

    private ArchiveLink() {
    }

    /**
     * Called with the HTML of every template of the configuration. Only the templates that already
     * run scripts (the article, live and snippet pages) get it; the e-mail template is left alone.
     */
    public static String addToTemplate(String html) {
        if (html == null || !html.contains("<script")) return html;
        int end = html.lastIndexOf("</body>");
        if (end < 0) return html;
        return html.substring(0, end) + SCRIPT + html.substring(end);
    }
}
