// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

using System.Drawing;
using System.Net.WebSockets;
using System.Text;
using System.Text.Json;
using BaconReader.E2E.Infrastructure.Device;
using OpenQA.Selenium.Appium.Android;

namespace BaconReader.E2E.Infrastructure.Phone.Chrome;

/// <summary>
/// Reads the page Chrome shows through its DevTools connection, which Chrome offers over adb on a phone with USB
/// debugging on (what <c>chrome://inspect</c> uses): adb forwards a local port to it, and each read evaluates a
/// JavaScript expression in the page. Chrome 158 (2026-12-03) no longer hands UiAutomator a page's contents, only an empty
/// "Web View", so a page's text and links are read here; taps still land on the screen.
/// </summary>
public static class ChromeDevTools
{
    // The socket Chrome's DevTools listen on, on the phone.
    private const string Socket = "localabstract:chrome_devtools_remote";

    // Chrome's toolbar, above the page while it shows: it slides away once the page scrolls down.
    private static readonly OpenQA.Selenium.By Toolbar = Locate.ChromeId("toolbar");

    // Where Chrome draws the page, the toolbar's place included.
    private static readonly OpenQA.Selenium.By PageArea = Locate.ChromeId("compositor_view_holder");

    private static readonly HttpClient Http = new(new HttpClientHandler { UseProxy = false }) { Timeout = TimeSpan.FromSeconds(10) };

    /// <summary>
    /// The value of <paramref name="expression"/> in the page Chrome shows (its visible tab), or <c>default</c> when no
    /// page is shown, Chrome doesn't answer yet (it is starting), or the expression gives nothing.
    /// </summary>
    public static T? EvaluateInShownPage<T>(string expression) =>
        EvaluateInShownPageAsync<T>(expression).GetAwaiter().GetResult();

    /// <summary>Whether the page Chrome shows has <paramref name="text"/> in it.</summary>
    public static bool ShowsText(string text) =>
        EvaluateInShownPage<bool>($"document.body.textContent.includes({JsonSerializer.Serialize(text)})");

    /// <summary>
    /// Where the center of the element <paramref name="element"/> finds (a JavaScript expression that gives the element,
    /// or null) is on the screen, in pixels, or null when the page shows none. The page's top is under Chrome's toolbar
    /// while it shows, else at the top of where Chrome draws (measured with a tap's touch event, 2026-12-13).
    /// </summary>
    public static Point? CenterOnScreen(AndroidDriver driver, string element)
    {
        var expression = $$"""
            (() => {
              const element = ({{element}});
              if (!element) return null;
              const r = element.getBoundingClientRect();
              return { X: r.x + r.width / 2, Y: r.y + r.height / 2, Ratio: devicePixelRatio };
            })()
            """;
        if (EvaluateInShownPage<CenterInPage>(expression) is not { } center)
        {
            return null;
        }

        var toolbar = driver.FindElements(Toolbar).FirstOrDefault(shown => shown.Displayed);
        var top = toolbar is not null ? toolbar.Location.Y + toolbar.Size.Height : driver.FindElement(PageArea).Location.Y;
        return new Point((int)Math.Round(center.X * center.Ratio), top + (int)Math.Round(center.Y * center.Ratio));
    }

    private static async Task<T?> EvaluateInShownPageAsync<T>(string expression)
    {
        var port = (await Commands.AdbAsync("forward", "tcp:0", Socket)).Trim();
        try
        {
            using var targets = JsonDocument.Parse(await Http.GetStringAsync(new Uri($"http://127.0.0.1:{port}/json")));
            var shownOnly = $"document.visibilityState === 'visible' ? ({expression}) : undefined";
            foreach (var target in targets.RootElement.EnumerateArray())
            {
                if (target.GetProperty("type").GetString() != "page"
                    || !target.TryGetProperty("webSocketDebuggerUrl", out var socket)
                    || socket.GetString() is not { } address)
                {
                    continue;
                }

                if (await EvaluateAsync(new Uri(address), shownOnly) is { } value)
                {
                    return value.Deserialize<T>();
                }
            }

            return default;
        }
        catch (Exception unreachable) when (unreachable is HttpRequestException or WebSocketException or JsonException or OperationCanceledException)
        {
            // Chrome is starting, or the page is changing: nothing to read yet.
            return default;
        }
        finally
        {
            await Commands.RunAsync("adb", "-s", E2EDevice.AdbSerial, "forward", "--remove", $"tcp:{port}");
        }
    }

    // Evaluates the expression in the page behind the socket, and returns its value, or null when it gives none.
    private static async Task<JsonElement?> EvaluateAsync(Uri page, string expression)
    {
        using var socket = new ClientWebSocket();
        socket.Options.Proxy = null;
        using var timeout = new CancellationTokenSource(TimeSpan.FromSeconds(10));
        await socket.ConnectAsync(page, timeout.Token);
        var request = JsonSerializer.Serialize(new
        {
            id = 1,
            method = "Runtime.evaluate",
            @params = new { expression, returnByValue = true },
        });
        await socket.SendAsync(Encoding.UTF8.GetBytes(request), WebSocketMessageType.Text, endOfMessage: true, timeout.Token);
        while (true)
        {
            using var answer = JsonDocument.Parse(await ReceiveAsync(socket, timeout.Token));
            if (!answer.RootElement.TryGetProperty("id", out var id) || id.GetInt32() != 1)
            {
                continue;
            }

            await socket.CloseOutputAsync(WebSocketCloseStatus.NormalClosure, "", timeout.Token);
            return answer.RootElement.TryGetProperty("result", out var result)
                && result.TryGetProperty("result", out var evaluated)
                && evaluated.TryGetProperty("value", out var value)
                && value.ValueKind != JsonValueKind.Null
                    ? value.Clone()
                    : null;
        }
    }

    // An element's center in the page, in CSS pixels, and the screen pixels a CSS pixel takes.
    private sealed record CenterInPage(double X, double Y, double Ratio);

    private static async Task<string> ReceiveAsync(ClientWebSocket socket, CancellationToken cancellation)
    {
        var buffer = new byte[64 * 1024];
        using var message = new MemoryStream();
        WebSocketReceiveResult received;
        do
        {
            received = await socket.ReceiveAsync(buffer, cancellation);
            message.Write(buffer, 0, received.Count);
        }
        while (!received.EndOfMessage);
        return Encoding.UTF8.GetString(message.ToArray());
    }
}
