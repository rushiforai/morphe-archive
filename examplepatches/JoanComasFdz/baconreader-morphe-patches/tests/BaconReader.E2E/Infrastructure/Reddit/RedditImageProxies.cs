// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Collections.Immutable;
using System.Text.RegularExpressions;
using BaconReader.FakeReddit.World;

namespace BaconReader.E2E.Infrastructure.Reddit;

/// <summary>
/// The image proxies "Imgur proxy" fetches Imgur's images through, which the fake Reddit answers too, in the Gherkins'
/// words: DuckDuckGo's, which "E2E fake Reddit" moves to <c>/_duckduckgo/iu/?u=&lt;address, encoded&gt;</c>, and the
/// custom one, <c>/_proxy/&lt;address&gt;</c>, whose address a scenario types in "Custom proxy URL".
/// </summary>
public sealed partial class Reddit
{
    private const string DuckDuckGoPath = "/_duckduckgo/iu";

    private const string CustomProxyPath = "/_proxy/";

    // How many of its requests for an image a proxy had served when a scenario last read them: "again" is since then.
    private readonly Dictionary<string, int> proxyRequestsSeen = [];

    /// <summary>
    /// "Reddit has an image post "&lt;title&gt;" in r/&lt;subreddit&gt; whose image is on Imgur": a JPEG on Imgur, linked at
    /// Imgur's own address, <c>https://i.imgur.com/&lt;id&gt;.jpg</c>, with Reddit's preview and thumbnail of it.
    /// </summary>
    public void HasAnImagePostWhoseImageIsOnImgur(string title, string subreddit) => world.AddPost(subreddit, title, post => post.WithImgurImage());

    /// <summary>"the fake image proxy's address": the custom proxy's, what goes before an image's address.</summary>
    public string TheFakeImageProxysAddress => world.BaseUrl + CustomProxyPath;

    /// <summary>
    /// "DuckDuckGo's image proxy served the image of "&lt;title&gt;"", or nothing for it: its requests for the image post's
    /// image, each one's status.
    /// </summary>
    public ImageProxyRequestsSnapshot ReadRequestsToDuckDuckGoForTheImageOf(string title) =>
        Checked<ImageProxyRequestsSnapshot>(ProxyRequests("DuckDuckGo's image proxy", title, DuckDuckGoRequests), title);

    /// <summary>
    /// "the custom image proxy served the image of "&lt;title&gt;"" (again): its requests for the image post's image, each
    /// one's status, and how many of them came since the last time this was read.
    /// </summary>
    public ImageProxyRequestsSnapshot ReadRequestsToTheCustomImageProxyForTheImageOf(string title) =>
        Checked<ImageProxyRequestsSnapshot>(ProxyRequests("the custom image proxy", title, CustomProxyRequests), title);

    /// <summary>Waits until DuckDuckGo's image proxy served the image of the post "&lt;title&gt;".</summary>
    public Task WaitUntilDuckDuckGoServedTheImageOfAsync(string title) =>
        WaitUntilAsync(
            () => DuckDuckGoRequests(PostTitled(title).Url!).Contains(200),
            TimeSpan.FromSeconds(15),
            $"DuckDuckGo's image proxy didn't serve the image of \"{title}\" within 15 s.");

    /// <summary>Waits until the custom image proxy served the image of the post "&lt;title&gt;" since the last time it was read.</summary>
    public Task WaitUntilTheCustomImageProxyServedTheImageOfAsync(string title)
    {
        var seen = proxyRequestsSeen.GetValueOrDefault(SeenKey("the custom image proxy", title));
        return WaitUntilAsync(
            () => CustomProxyRequests(PostTitled(title).Url!).Count(status => status == 200) > seen,
            TimeSpan.FromSeconds(15),
            $"The custom image proxy didn't serve the image of \"{title}\" within 15 s.");
    }

    private ImageProxyRequestsSnapshot ProxyRequests(string proxy, string title, Func<string, ImmutableArray<int>> requests)
    {
        var statuses = requests(PostTitled(title).Url!);
        var served = statuses.Count(status => status == 200);
        var key = SeenKey(proxy, title);
        var since = served - proxyRequestsSeen.GetValueOrDefault(key);
        proxyRequestsSeen[key] = served;
        return new ImageProxyRequestsSnapshot(proxy, $"the image of \"{title}\"", statuses, since);
    }

    private static string SeenKey(string proxy, string title) => $"{proxy}\n{title}";

    // DuckDuckGo's requests for the address: it comes encoded in "u".
    private ImmutableArray<int> DuckDuckGoRequests(string address) =>
        [.. world.Requests
            .Where(request => request.Method == "GET" && request.Path.TrimEnd('/') == DuckDuckGoPath
                && Uri.UnescapeDataString(request.Query).Contains($"u={address}", StringComparison.Ordinal))
            .Select(request => request.Status)];

    // The custom proxy's requests for the address: it comes after its path, as it is.
    private ImmutableArray<int> CustomProxyRequests(string address) =>
        [.. world.Requests
            .Where(request => request.Method == "GET" && request.Path.StartsWith(CustomProxyPath, StringComparison.Ordinal)
                && Scheme().Replace(request.Path[CustomProxyPath.Length..], "$1://") == address)
            .Select(request => request.Status)];

    // A path can lose one of an address's slashes on its way: "https:/i.imgur.com/…".
    [GeneratedRegex("^(https?):/+")]
    private static partial Regex Scheme();
}

/// <summary>
/// What an image proxy (<c>Proxy</c>: "DuckDuckGo's image proxy") got for one image (<c>What</c>: "the image of
/// "Imgur photo""): each request's status, and how many it served since the scenario last read them.
/// </summary>
public sealed record ImageProxyRequestsSnapshot(string Proxy, string What, ImmutableArray<int> Statuses, int ServedSinceLastRead);
