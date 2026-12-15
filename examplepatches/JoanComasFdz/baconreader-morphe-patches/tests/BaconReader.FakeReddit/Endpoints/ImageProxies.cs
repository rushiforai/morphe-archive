// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Text.RegularExpressions;
using BaconReader.FakeReddit.World;
using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Http;

namespace BaconReader.FakeReddit.Endpoints;

/// <summary>
/// The image proxies "Imgur proxy" fetches Imgur's images through:
/// <list type="bullet">
/// <item>DuckDuckGo's, <c>https://external-content.duckduckgo.com/iu/?u=&lt;address, encoded&gt;</c>, which "E2E fake
/// Reddit" moves to <c>/_duckduckgo/iu/</c>;</item>
/// <item>a custom one, <c>/_proxy/&lt;address&gt;</c>, which a scenario types in "Custom proxy URL": its address goes
/// after it as it is.</item>
/// </list>
/// Each serves an image the world has at that address: one of the media store's, or an Imgur image at Imgur's own
/// address. Anything else is unhandled, as a test sent an address it didn't make.
/// </summary>
internal static partial class ImageProxies
{
    /// <summary>Where "E2E fake Reddit" moves DuckDuckGo's image proxy, <c>https://external-content.duckduckgo.com/</c>.</summary>
    public const string DuckDuckGoPath = "/_duckduckgo/iu/";

    /// <summary>The custom proxy's path: the image's address follows it.</summary>
    public const string CustomPath = "/_proxy/";

    public static void Map(WebApplication app, RedditWorld world)
    {
        app.MapMethods(DuckDuckGoPath.TrimEnd('/'), [HttpMethods.Get, HttpMethods.Head], (HttpContext context) =>
            Serve(context, world, context.Request.Query["u"].ToString()));

        app.MapMethods(CustomPath + "{**address}", [HttpMethods.Get, HttpMethods.Head], (HttpContext context) =>
            Serve(context, world, context.Request.Path.Value![CustomPath.Length..] + context.Request.QueryString.Value));
    }

    // A path can lose one of an address's slashes on its way: "https:/i.imgur.com/…".
    [GeneratedRegex("^(https?):/+")]
    private static partial Regex Scheme();

    private static IResult Serve(HttpContext context, RedditWorld world, string address)
    {
        if (Uri.TryCreate(Scheme().Replace(address, "$1://"), UriKind.Absolute, out var uri))
        {
            var path = uri.AbsolutePath.TrimStart('/');
            lock (world.Sync)
            {
                if (world.FindMedia($"{uri.Host}/{path}") is { } file)
                {
                    return Results.File(file.Bytes, file.ContentType, enableRangeProcessing: true);
                }

                if (uri.Host == Imgur.ImagesHost && world.Imgur.FindImageFile(path) is { } image)
                {
                    return Results.File(image.Bytes, image.ContentType, enableRangeProcessing: true);
                }
            }
        }

        context.Items[FakeRedditServer.Unhandled] = true;
        return Results.NotFound();
    }
}
