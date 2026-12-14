// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Net;
using System.Text;
using BaconReader.FakeReddit.World;
using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Http;

namespace BaconReader.FakeReddit.Endpoints;

/// <summary>
/// Subreddits' wiki pages, <c>www.reddit.com/r/&lt;sub&gt;/wiki/&lt;page&gt;</c> (<c>index</c> without a page), which
/// "Subreddit wikis" opens in BaconReader's browser: the fake's own plain pages (<see cref="World.Wiki"/>), not
/// Reddit's website. A page the wiki doesn't have answers 404 with Reddit's <c>"&lt;page&gt;" does not exist</c>.
/// </summary>
internal static class Wikis
{
    public static void Map(WebApplication app, RedditWorld world)
    {
        app.MapGet("/r/{subreddit}/wiki", (string subreddit) => Page(world, subreddit, "index"));
        app.MapGet("/r/{subreddit}/wiki/{page}", (string subreddit, string page) => Page(world, subreddit, page));
    }

    private static IResult Page(RedditWorld world, string subreddit, string page)
    {
        var content = world.Wiki.Find(subreddit, page);
        var html = new StringBuilder();
        html.Append("<!DOCTYPE html><html><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width\">");
        html.Append($"<title>{WebUtility.HtmlEncode(page)}</title></head><body>");
        if (content is null)
        {
            html.Append($"<h1>{WebUtility.HtmlEncode(World.Wiki.Missing(page))}</h1></body></html>");
            return Results.Content(html.ToString(), "text/html; charset=utf-8", statusCode: StatusCodes.Status404NotFound);
        }

        html.Append($"<h1>{WebUtility.HtmlEncode(page)}</h1>");
        foreach (var line in content.Lines)
        {
            html.Append($"<p>{WebUtility.HtmlEncode(line)}</p>");
        }

        foreach (var link in content.Links)
        {
            html.Append($"<p><a href=\"{WebUtility.HtmlEncode(link.Address)}\">{WebUtility.HtmlEncode(link.Text)}</a></p>");
        }

        if (world.Wiki.ShowsAppBar(subreddit))
        {
            html.Append(AppBar);
        }

        html.Append("</body></html>");
        return Results.Content(html.ToString(), "text/html; charset=utf-8");
    }

    // Reddit's "View in Reddit App" bar, as its website builds it for logged-in visitors (seen on the owner's phone on
    // 2026-12-11): a component, #xpromo-bottom-sheet, whose shadow root draws a fixed backdrop over the whole page,
    // which dims it and takes its taps, and the bar's panel at its bottom, into which the page's own close button
    // (an icon only), text and "Open" button are slotted. The page's scroll is locked while it shows. The close
    // button closes it.
    private const string AppBar = """
        <div id="xpromo-bottom-sheet" class="rpl-bottom-sheet">
          <div class="relative w-full box-border">
            <div class="flex justify-between box-border">
              <div class="flex items-center">
                <button class="button-small button-secondary"><span class="flex items-center justify-center"><span class="flex"><svg rpl="" fill="currentColor" height="16" icon-name="close" viewBox="0 0 20 20" width="16"><path d="M4 4L16 16M16 4L4 16" stroke="currentColor" stroke-width="2"></path></svg></span></span></button>
                <span class="text-16 font-bold">View in Reddit App</span>
              </div>
              <button class="button-medium button-primary">Open</button>
            </div>
          </div>
        </div>
        <script>
          (function () {
            var sheet = document.getElementById('xpromo-bottom-sheet');
            document.body.classList.add('rpl-scroll-lock');
            document.body.style.overflow = 'hidden';
            sheet.attachShadow({ mode: 'open' }).innerHTML =
              '<div class="dialog state-normal dialog-open" style="position:fixed;inset:0;background:rgba(0,0,0,.6);z-index:10">' +
              '<div class="dialog-panel" style="position:fixed;left:0;right:0;bottom:0;padding:12px;background:#222;color:#fff">' +
              '<slot></slot></div></div>';
            sheet.querySelector('button').addEventListener('click', function () {
              sheet.remove();
              document.body.classList.remove('rpl-scroll-lock');
              document.body.style.overflow = '';
            });
          })();
        </script>
        """;
}
