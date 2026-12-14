import argparse
import re
from pathlib import Path

HELPER = "Ldev/romphe/extension/AmazonHelper;"
IGNORED_PREFIXES = (".line", ".local", ".param", ".prologue", ".end local", ".restart local")


def classes(directory):
    result = {}
    for dex in directory.glob("smali*"):
        for path in dex.rglob("*.smali"):
            text = path.read_text()
            match = re.search(r"(?m)^\.class (?:.* )?(L[^;]+;)$", text)
            assert match, f"No class descriptor in {path}"
            descriptor = match.group(1)
            assert descriptor not in result, f"Duplicate class: {descriptor}"
            result[descriptor] = text
    assert result, f"No disassembled classes in {directory}"
    return result


def methods(text):
    text = re.sub(r"(?ms)^\s*\.annotation .*?^\s*\.end annotation$", "", text)
    found = re.findall(r"(?ms)^\.method (.*?)\n(.*?)^\.end method$", text)
    return [
        (header, "\n".join(line for line in body.splitlines() if not line.strip().startswith(IGNORED_PREFIXES)))
        for header, body in found
    ]


def instructions(body):
    return [line.strip() for line in body.splitlines() if line.strip() and not line.strip().startswith(IGNORED_PREFIXES)]


def method_by_suffix(text, suffix):
    matches = [body for header, body in methods(text) if header.endswith(suffix)]
    assert len(matches) == 1, f"Expected one method ending {suffix}, found {len(matches)}"
    return matches[0]


def first_instructions(patched, owner, suffix, count=4):
    assert owner in patched, f"{owner} missing in patched APK"
    return instructions(method_by_suffix(patched[owner], suffix))[:count]


def first_instructions_containing(patched, owner, needle, count=4):
    assert owner in patched, f"{owner} missing in patched APK"
    matches = [body for header, body in methods(patched[owner]) if needle in header]
    assert len(matches) == 1, f"Expected one method containing {needle}, found {len(matches)}"
    return instructions(matches[0])[:count]


def check(original, patched):
    checks = []

    # Extension module embedded.
    assert "Ldev/romphe/extension/AmazonHelper;" in patched, "AmazonHelper extension class missing"
    assert "Ldev/romphe/extension/AmazonUrls;" in patched, "AmazonUrls extension class missing"
    checks.append("extension dex")

    # Remove ads + price charts share the WebViewClient onPageFinished hook.
    client = "Lcom/amazon/mShop/web/MShopWebViewClient;"
    body = instructions(method_by_suffix(patched[client], "onPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V"))
    assert any(f"{HELPER}->injectAdBlock" in line for line in body), "WebViewClient ad block missing"
    assert any(f"{HELPER}->injectPriceCharts" in line for line in body), "WebViewClient price charts missing"
    original_body = instructions(method_by_suffix(original[client], "onPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V"))
    assert all(line in body for line in original_body), "WebViewClient onPageFinished original body not preserved"
    checks.append("WebViewClient hooks")

    fragment = "Lcom/amazon/mShop/web/InteractionWebFragment;"
    body = instructions(method_by_suffix(patched[fragment], "setWebView(Lcom/amazon/mShop/web/MShopWebView;)V"))
    assert any(f"{HELPER}->injectAdBlock" in line for line in body), "setWebView ad block missing"
    checks.append("setWebView hook")

    # Dark mode: WebView CSS at end of onPageFinished, icon tint at getTabIcon returns.
    container = "Lcom/amazon/mShop/web/MShopWebViewContainer;"
    body = instructions(method_by_suffix(patched[container], "onPageFinished(Ljava/lang/String;)V"))
    assert any(f"{HELPER}->injectDarkMode" in line for line in body), "Dark mode WebView injection missing"
    last = body[-1]
    assert last == "return-void", "Dark mode injection must sit at the final return"
    checks.append("dark mode WebView")

    tabs = "Lcom/amazon/mShop/chrome/bottomtabs/BaseTabController;"
    body = instructions(method_by_suffix(patched[tabs], "getTabIcon()Landroid/widget/ImageView;"))
    assert sum(f"{HELPER}->tintTabIconIfDark" in line for line in body) >= 1, "Tab icon tint missing"
    checks.append("tab icon tint")

    # Video autoplay blocked at the top of MShopWebView.initialize.
    webview = "Lcom/amazon/mShop/web/MShopWebView;"
    head = first_instructions(patched, webview, "initialize()V", 5)
    joined = "\n".join(head)
    assert "const/4 v1, 0x1" in joined and "setMediaPlaybackRequiresUserGesture" in joined, f"Autoplay block missing: {head}"
    checks.append("video autoplay")

    # Search suggestions tracking: setEvent returns immediately.
    builder = "Lcom/amazon/search/resources/dependency/client/suggestions/SearchSuggestionsV2Request$Builder;"
    head = first_instructions_containing(patched, builder, "setEvent", 2)
    assert head[0].startswith("return-object"), f"setEvent not no-op'd: {head}"
    checks.append("search tracking")

    # Rufus tab hidden: isEnabled forced false.
    savx = "Lcom/amazon/mShop/chrome/bottomtabs/SavXTabController;"
    head = first_instructions(patched, savx, "isEnabled()Z", 3)
    assert head[0] == "const/4 v0, 0x0" and head[1].startswith("return"), f"Rufus isEnabled not forced false: {head}"
    checks.append("hide Rufus")

    # Open links externally in shouldOverrideUrlLoading.
    head = first_instructions_containing(patched, client, "shouldOverrideUrlLoading", 8)
    assert any(f"{HELPER}->openExternally" in line for line in head), f"openExternally missing: {head}"
    checks.append("open links")

    # Jumpstarted price charts hook.
    head = first_instructions(patched, fragment, "onFragmentPostShown()V", 6)
    assert any(f"{HELPER}->injectPriceCharts" in line for line in head), f"Jumpstarted price charts missing: {head}"
    checks.append("jumpstarted charts")

    return checks


def main():
    parser = argparse.ArgumentParser(description="Verify the Amazon Shopping patch suite for 32.21.0.100.")
    parser.add_argument("original", type=Path)
    parser.add_argument("patched", type=Path)
    arguments = parser.parse_args()
    original = classes(arguments.original)
    patched = classes(arguments.patched)
    checks = check(original, patched)
    styles = arguments.patched / "res" / "values" / "styles.xml"
    if styles.exists():
        assert re.search(r'name="android:forceDarkAllowed">true<', styles.read_text()), "forceDarkAllowed not enabled"
        checks.append("forceDarkAllowed")
    print(f"PASS: {len(checks)} checks: {', '.join(checks)}")


if __name__ == "__main__":
    main()
