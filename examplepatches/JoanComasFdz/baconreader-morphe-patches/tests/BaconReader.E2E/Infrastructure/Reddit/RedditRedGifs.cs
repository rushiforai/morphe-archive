// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Collections.Immutable;
using BaconReader.FakeReddit.World;

namespace BaconReader.E2E.Infrastructure.Reddit;

/// <summary>
/// RedGIFs, which the fake Reddit answers too ("E2E fake Reddit" moves RedGIFs' API to it), in the Gherkins' words.
/// Posts link a video at RedGIFs' own address, <c>https://www.redgifs.com/watch/&lt;id&gt;</c>, with no thumbnail of
/// Reddit's unless the Given says so: BaconReader and "Fix list thumbnails" know a RedGIFs video by that address and ask
/// RedGIFs for it.
/// </summary>
public sealed partial class Reddit
{
    /// <summary>"Reddit has a RedGIFs post "&lt;title&gt;" in r/&lt;subreddit&gt;": a link post to a video RedGIFs has.</summary>
    public void HasARedGifsPost(string title, string subreddit) =>
        world.AddPost(subreddit, title, post => post.LinkingTo(world.RedGifs.AddGif().Link));

    /// <summary>
    /// "Reddit has a RedGIFs post "&lt;title&gt;" in r/&lt;subreddit&gt; with a thumbnail": a link post to a video
    /// RedGIFs has, with a thumbnail of Reddit's, which "Fix list thumbnails" loads first.
    /// </summary>
    public void HasARedGifsPostWithAThumbnail(string title, string subreddit) =>
        world.AddPost(subreddit, title, post => post.LinkingTo(world.RedGifs.AddGif().Link).WithAThumbnail());

    /// <summary>"Reddit has a RedGIFs post "&lt;title&gt;" in r/&lt;subreddit&gt; whose video was deleted": RedGIFs answers it 410.</summary>
    public void HasARedGifsPostWhoseVideoWasDeleted(string title, string subreddit) =>
        world.AddPost(subreddit, title, post => post.LinkingTo(world.RedGifs.AddGif(RedGifState.Deleted).Link));

    /// <summary>"Reddit has a RedGIFs post "&lt;title&gt;" in r/&lt;subreddit&gt; whose video RedGIFs never had": RedGIFs answers it 404.</summary>
    public void HasARedGifsPostWhoseVideoRedGifsNeverHad(string title, string subreddit) =>
        world.AddPost(subreddit, title, post => post.LinkingTo("https://www.redgifs.com/watch/neverthereatall"));

    /// <summary>
    /// "the phone joins another network": RedGIFs ties a token to the phone's address, so it refuses each token it gave
    /// (401 Unauthorized) until BaconReader asks for a new one. The phone's network doesn't change: the fake RedGIFs
    /// answers as RedGIFs does once it has.
    /// </summary>
    public void ThePhoneJoinsAnotherNetwork()
    {
        tokensBeforeTheNetworkChanged = world.RedGifs.Requests.Count(request => request.Kind == RedGifsRequestKind.TemporaryToken);
        world.RedGifs.ForgetTokens();
        world.NoteOnSetupPage(tokensBeforeTheNetworkChanged == 1
            ? "The phone joined another network: RedGIFs refuses the temporary token it gave"
            : $"The phone joined another network: RedGIFs refuses the {tokensBeforeTheNetworkChanged} temporary tokens it gave");
    }

    /// <summary>
    /// "the phone joins a network that gives each connection its own address": RedGIFs refuses each token it gave, as
    /// once the phone joins another network, and then takes a token only on the connection it gave it on, since each
    /// connection comes from another address. The phone's network doesn't change: the fake RedGIFs answers as RedGIFs
    /// does on such a network.
    /// </summary>
    public void ThePhoneJoinsANetworkThatGivesEachConnectionItsOwnAddress()
    {
        world.RedGifs.GiveEachConnectionItsOwnAddress();
        world.NoteOnSetupPage("The phone joined a network that gives each connection its own address: RedGIFs takes a token only on the connection it gave it on");
    }

    /// <summary>
    /// "RedGIFs answered the video of "&lt;title&gt;" to BaconReader's temporary token and User-Agent" and "… to a token
    /// it gave on the same connection": the lookups of the RedGIFs post's video, each with its status, whether its token
    /// was one RedGIFs gave, its User-Agent, and whether it came on the connection its token was given on.
    /// </summary>
    public RedGifsLookupsSnapshot ReadRedGifsLookupsOfTheVideoOf(string title)
    {
        var id = RedGifOf(title);
        var requests = world.RedGifs.Requests;
        var tokenConnections = requests
            .Where(request => request.Kind == RedGifsRequestKind.TemporaryToken && request.Token is not null)
            .ToDictionary(request => request.Token!, request => request.Connection);
        return Checked<RedGifsLookupsSnapshot>(new(title, [.. requests
            .Where(request => request.Kind == RedGifsRequestKind.Gif && request.GifId == id)
            .Select(request => new RedGifsLookup(
                request.Status,
                request.Token is not null,
                request.UserAgent,
                request.Token is not null && tokenConnections.TryGetValue(request.Token, out var given) && given == request.Connection))]), title);
    }

    /// <summary>
    /// "BaconReader asked RedGIFs for a new temporary token": how many temporary tokens BaconReader asked for, before
    /// and since the phone joined another network.
    /// </summary>
    public RedGifsTokensSnapshot ReadRedGifsTemporaryTokens()
    {
        var all = world.RedGifs.Requests.Count(request => request.Kind == RedGifsRequestKind.TemporaryToken);
        return Checked<RedGifsTokensSnapshot>(new(tokensBeforeTheNetworkChanged ?? all, all - (tokensBeforeTheNetworkChanged ?? all)));
    }

    /// <summary>"RedGIFs served the thumbnail of "&lt;title&gt;"": the requests for the RedGIFs post's video's thumbnail, each one's status.</summary>
    public RedGifsThumbnailRequestsSnapshot ReadRequestsForTheRedGifsThumbnailOf(string title)
    {
        var path = new Uri(world.RedGifs.FindGif(RedGifOf(title))!.Thumbnail).AbsolutePath;
        return Checked<RedGifsThumbnailRequestsSnapshot>(new(title, [.. world.Requests.Where(request => request.Method == "GET" && request.Path == path).Select(request => request.Status)]), title);
    }

    /// <summary>Waits until RedGIFs served the thumbnail of the RedGIFs post "&lt;title&gt;": "Fix list thumbnails" asks for it as the list shows the post.</summary>
    public Task WaitUntilTheRedGifsThumbnailOfThePostIsServedAsync(string title) =>
        WaitUntilAsync(
            () => ReadRequestsForTheRedGifsThumbnailOf(title).Statuses.Contains(200),
            TimeSpan.FromSeconds(15),
            $"RedGIFs didn't serve the thumbnail of \"{title}\" within 15 s.");

    /// <summary>
    /// "… is RedGIFs' HD video of "&lt;title&gt;"": the sizes of the RedGIFs post's HD video and of its SD one, which
    /// differ, as the fake RedGIFs serves them.
    /// </summary>
    public RedGifsVideoSnapshot ReadRedGifsVideoOf(string title)
    {
        var gif = world.RedGifs.FindGif(RedGifOf(title))!;
        long Size(string url) =>
            world.Media(new Uri(url).AbsolutePath["/_media/".Length..])?.Bytes.Length
            ?? throw new InvalidOperationException($"The fake RedGIFs doesn't serve {url}.");
        return Checked<RedGifsVideoSnapshot>(new(title, Size(gif.Hd), Size(gif.Sd)), title);
    }

    private int? tokensBeforeTheNetworkChanged;

    // The id of the video a RedGIFs post links: the last part of its address, https://www.redgifs.com/watch/<id>.
    private string RedGifOf(string title) =>
        PostTitled(title).Url?.Split('/')[^1] ?? throw new InvalidOperationException($"\"{title}\" isn't a RedGIFs post.");
}

/// <summary>
/// A lookup of a RedGIFs video: the status RedGIFs answered, whether it carried a token RedGIFs gave, its User-Agent, and
/// whether it came on the connection its token was given on.
/// </summary>
public sealed record RedGifsLookup(int Status, bool WithAToken, string UserAgent, bool OnItsTokensConnection);

/// <summary>The lookups of the video of the RedGIFs post titled <c>Title</c>, oldest first.</summary>
public sealed record RedGifsLookupsSnapshot(string Title, ImmutableArray<RedGifsLookup> Lookups);

/// <summary>How many temporary tokens BaconReader asked RedGIFs for, before and since the phone joined another network.</summary>
public sealed record RedGifsTokensSnapshot(int Before, int Since);

/// <summary>The requests for the thumbnail of the video of the RedGIFs post titled <c>Title</c>, each one's status.</summary>
public sealed record RedGifsThumbnailRequestsSnapshot(string Title, ImmutableArray<int> Statuses);

/// <summary>The video of the RedGIFs post titled <c>Title</c>: the sizes of its HD and SD files, in bytes.</summary>
public sealed record RedGifsVideoSnapshot(string Title, long HdSize, long SdSize);
