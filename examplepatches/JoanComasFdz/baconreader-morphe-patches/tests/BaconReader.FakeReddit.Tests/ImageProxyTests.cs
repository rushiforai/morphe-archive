// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Net;
using BaconReader.FakeReddit.Tests.Support;
using BaconReader.FakeReddit.World;

namespace BaconReader.FakeReddit.Tests;

/// <summary>
/// The image proxies "Imgur proxy" fetches Imgur's images through: DuckDuckGo's, which "E2E fake Reddit" moves to
/// <c>/_duckduckgo/iu/?u=…</c>, and a custom one, <c>/_proxy/&lt;address&gt;</c>.
/// </summary>
public sealed class ImageProxyTests(FakeRedditFixture fixture) : FakeRedditTest(fixture)
{
    [Fact]
    public void An_Imgur_image_post_links_its_image_at_Imgurs_own_address()
    {
        var post = World.AddPost("e2e", "Imgur photo", build => build.WithImgurImage());

        Assert.Matches("^https://i\\.imgur\\.com/e2e[a-z0-9]+\\.jpg$", post.Url);
        Assert.StartsWith($"{Server.Url}/_media/b.thumbs.redditmedia.com/", post.Thumbnail);
        Assert.StartsWith($"{Server.Url}/_media/preview.redd.it/", Assert.Single(post.PreviewImages));
    }

    [Fact]
    public async Task DuckDuckGo_serves_an_Imgur_image_by_its_encoded_address()
    {
        var post = World.AddPost("e2e", "Imgur photo", build => build.WithImgurImage());

        using var response = await Client.GetAsync($"/_duckduckgo/iu/?u={Uri.EscapeDataString(post.Url!)}", TestContext.Current.CancellationToken);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal("image/jpeg", response.Content.Headers.ContentType?.MediaType);
        Assert.Equal(MediaAsset.Jpeg.Bytes, await response.Content.ReadAsByteArrayAsync(TestContext.Current.CancellationToken));
    }

    [Fact]
    public async Task The_custom_proxy_serves_an_Imgur_image_by_its_address_after_its_path()
    {
        var post = World.AddPost("e2e", "Imgur photo", build => build.WithImgurImage());

        using var response = await Client.GetAsync($"/_proxy/{post.Url}", TestContext.Current.CancellationToken);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal(MediaAsset.Jpeg.Bytes, await response.Content.ReadAsByteArrayAsync(TestContext.Current.CancellationToken));
        Assert.Contains(World.Requests, request => request.Path == $"/_proxy/{post.Url}" && request.Status == 200);
    }

    [Fact]
    public async Task A_proxy_serves_the_media_stores_images_too()
    {
        var post = World.AddPost("e2e", "Reddit photo", build => build.WithImage());
        var address = post.Url!.Replace($"{Server.Url}/_media/", "https://", StringComparison.Ordinal);

        using var response = await Client.GetAsync($"/_duckduckgo/iu/?u={Uri.EscapeDataString(address)}", TestContext.Current.CancellationToken);

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
    }

    [Fact]
    public async Task An_image_the_world_doesnt_have_is_unhandled()
    {
        using var response = await Client.GetAsync($"/_duckduckgo/iu/?u={Uri.EscapeDataString("https://i.imgur.com/missing.jpg")}", TestContext.Current.CancellationToken);

        Assert.Equal(HttpStatusCode.NotFound, response.StatusCode);
        Assert.Contains(World.Unhandled, request => request.Path == "/_duckduckgo/iu/");
    }
}
