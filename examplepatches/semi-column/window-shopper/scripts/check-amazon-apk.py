#!/usr/bin/env python3
import hashlib
import re
import subprocess
import sys

if len(sys.argv) != 4:
    raise SystemExit("Usage: check-amazon-apk.py /path/to/dexdump /path/to/original-base.apk /path/to/patched.apk")

shopping = "Lapp/windowshopper/extension/amazon/Shopping;"
settings = "Lapp/windowshopper/extension/amazon/Settings;"
expected = {
    "com.amazon.mShop.MShopApplication.onCreate:()V",
    "com.amazon.mobile.ssnap.SsnapFragmentImpl.onViewCreated:(Landroid/view/View;Landroid/os/Bundle;)V",
    "com.amazon.mShop.savX.manager.proactivecue.SavXProactiveCueManager.onProactiveSignal$lambda$0:"
    "(Lcom/amazon/mShop/savX/service/SavXTabBarService;Lcom/amazon/mShop/savX/manager/proactivecue/SavXProactiveCueManager;)V",
    "com.amazon.mShop.bottomsheetframework.screenshot.ScreenshotHelper.onScreenshot:()V",
    "com.amazon.mShop.bottomTabs.ConfigurableTabFactory.createControllerAndGenerator:"
    "(Lcom/amazon/mShop/configchrome/BottomNavItem;I)Lkotlin/Pair;",
    "com.amazon.mShop.chrome.bottomtabs.BaseTabController.isVisible:()Z",
    "com.google.android.material.tabs.AmazonTabLayout.isRufusIngressTab:"
    "(Lcom/google/android/material/tabs/TabLayout$Tab;)Z",
    "com.amazon.mShop.web.MShopWebView.initialize:()V",
    "com.amazon.mShop.webview.ConfigurableWebView.initializeGlobalWebSettings:()V",
    *{
        f"com.amazon.mShop.{owner}.{method}:{signature}"
        for owner in ("web.MShopWebViewClient", "webview.ConfigurableWebViewClient")
        for method, signature in (
            ("onPageStarted", "(Landroid/webkit/WebView;Ljava/lang/String;Landroid/graphics/Bitmap;)V"),
            ("onPageFinished", "(Landroid/webkit/WebView;Ljava/lang/String;)V"),
        )
    },
}


def methods(apk):
    process = subprocess.Popen(
        [sys.argv[1], "-d", apk], stdout=subprocess.PIPE,
        text=True, encoding="utf-8", errors="replace",
    )
    hashes, hooks = {}, {}
    name = None
    for line in process.stdout:
        header = re.search(r"\] ([^:]+):(\(\S+)", line)
        if header:
            name = ":".join(header.groups())
            digest = hashlib.sha256()
            code = []
        elif name and re.search(r"\|[0-9a-f]+:", line):
            instruction = line.split("|", 1)[1].split(" // ", 1)[0].strip()
            digest.update((instruction + "\n").encode())
            if name in expected or name.startswith("app.windowshopper.extension.amazon."):
                code.append(instruction)
        elif name and "catches       :" in line:
            assert name not in hashes, f"Duplicate method: {name}"
            hashes[name] = digest.digest()
            if code:
                hooks[name] = code
            name = None
    if process.wait():
        raise SystemExit(f"dexdump failed for {apk}")
    return hashes, hooks


original, _ = methods(sys.argv[2])
patched, hooks = methods(sys.argv[3])
assert original.keys() <= patched.keys(), "Original methods missing"
changed = {name for name, digest in original.items() if patched[name] != digest}
assert changed == expected, f"Unexpected changed methods: {changed ^ expected}"
assert all(name.startswith("app.windowshopper.extension.amazon.")
           for name in patched.keys() - original.keys()), "Unexpected added classes"

for name in expected:
    code = hooks[name]
    if ".onScreenshot:" in name or ".onProactiveSignal$lambda$0:" in name:
        predicate = "hideScreenshotSharing" if ".onScreenshot:" in name else "quietRufus"
        assert settings + "." + predicate + ":()Z" in code[0], f"Settings gate missing: {name}"
        assert "if-eqz v0," in code[2] and code[3].endswith("return-void"), f"Conditional UI suppression missing: {name}"
        target = int(re.search(r"if-eqz v0, ([0-9a-f]+)", code[2]).group(1), 16)
        assert target == int(code[4].split(":", 1)[0], 16), f"Disabled patch cannot reach native behavior: {name}"
    elif name == "com.amazon.mShop.MShopApplication.onCreate:()V":
        assert settings + ".initialize:" in code[0], "Settings initialization missing"
    elif name.startswith("com.amazon.mobile.ssnap."):
        assert "Lapp/windowshopper/extension/amazon/SettingsUi;.addMenuEntry:" in code[0], "Menu entry hook missing"
    elif ".onPageStarted:" in name:
        assert shopping + ".onPageStarted:" in code[0], f"Navigation policy hook missing: {name}"
    elif ".onPageFinished:" in name:
        assert "Lapp/windowshopper/extension/amazon/Search;.onPageFinished:" in code[0], f"Content hook missing: {name}"
    elif name.endswith((".initialize:()V", ".initializeGlobalWebSettings:()V")):
        assert "Lapp/windowshopper/extension/amazon/Search;.install:" in code[0], f"Pre-navigation hook missing: {name}"
    elif ".isVisible:()Z" in name:
        assert shopping + ".showController:" in code[0], "Legacy Tab visibility hook missing"
        assert len(code) == 3 and code[1].endswith("move-result v0") and code[2].endswith("return v0")
    elif ".isRufusIngressTab:" in name:
        assert "WeblabHelper;.isConfigurableBottomTabsEnabled:()Z" in code[0]
        assert code[2].endswith("nop") and "RUFUS_INGRESS:" in code[3], "Positional Rufus detection still reachable"
        assert any("TabLayout$Tab;.getTag:()Ljava/lang/Object;" in instruction for instruction in code[3:10])
        assert any("Ljava/lang/String;.equals:(Ljava/lang/Object;)Z" in instruction for instruction in code[3:10])
    else:
        assert "BottomNavItem;.getType:" in code[0] and shopping + ".hideTab:" in code[2]
        assert "if-eqz v0," in code[4] and code[6].endswith("return-object v0")
        target = int(re.search(r"if-eqz v0, ([0-9a-f]+)", code[4]).group(1), 16)
        assert target == int(code[7].split(":", 1)[0], 16), "Native tab creation not reachable"

for marker, value in (("hideRufusTab", "1"), ("hidePayTab", "0")):
    code = hooks[f"app.windowshopper.extension.amazon.Shopping.{marker}:()Z"]
    assert re.search(rf"const/4 v0, #int {value}\b", code[0]), f"Unexpected default: {marker}"
for marker in ("hideAdsEnabled", "sortEnabled", "hideSubcategoriesEnabled", "hideNowTrayEnabled"):
    code = hooks[f"app.windowshopper.extension.amazon.Search.{marker}:()Z"]
    assert re.search(r"const/4 v0, #int 1\b", code[0]), f"Core patch not enabled: {marker}"
assert re.search(r"const/4 v0, #int 1\b",
                 hooks["app.windowshopper.extension.amazon.Cart.enabled:()Z"][0]), "Cart patch not enabled"
for marker in ("quietRufusAvailable", "screenshotSharingAvailable", "tapToPlayAvailable", "optionalTabsAvailable"):
    code = hooks[f"app.windowshopper.extension.amazon.Settings.{marker}:()Z"]
    assert re.search(r"const/4 v0, #int 1\b", code[0]), f"Settings availability missing: {marker}"
print(f"PASS: nine Amazon patches and runtime settings; exactly thirteen original methods changed out of {len(original)}; "
      "all other original method instructions preserved, including authentication, payment and integrity code")
