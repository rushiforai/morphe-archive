#!/usr/bin/env python3
"""Check native UI targets and preservation controls in stock/patched apktool output.

Usage: python3 tests/twitch/verify_interface_emitted.py stock-apktool patched-apktool
The classes and fields the patches match come from the patched output's locators (assets/lurk/locators.json); a
missing one ends the run. Every other class R8 renamed is a preservation control: one whose code changed must be
named by a locator or call into Lurk. The account menu's Turbo string IDs come from the stock output's public.xml.
"""
from pathlib import Path
import re
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from locators import Locators  # noqa: E402

def source(root, relative):
    candidates = list(root.glob("smali*/" + relative))
    assert len(candidates) == 1, (relative, candidates)
    return candidates[0].read_text()

def method(text, signature):
    candidates = [body for declaration, body in re.findall(r"^\.method ([^\n]+)\n(.*?)^\.end method", text, re.M | re.S)
                  if declaration.endswith(signature)]
    assert len(candidates) == 1, signature
    return candidates[0]

def executable_source(text):
    # Dex rewriting can move debug line markers across instruction boundaries. Preserve every
    # instruction, field, annotation and label while ignoring that non-executable metadata.
    return "\n".join(line.strip() for line in text.splitlines()
                     if line.strip() and not line.strip().startswith(".line "))

def main():
    stock, patched = map(Path, sys.argv[1:])
    loc = Locators(patched)
    print(loc.describe())
    helper = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchInterface;"
    states = [(loc.type("twitch.match.chat_toolbar_state") + ".smali", loc.fields("twitch.ui_flag.chat_toolbar_state")),
              (loc.type("twitch.match.one_chat_state") + ".smali", loc.fields("twitch.ui_flag.one_chat_state"))]
    for filename, flags in states:
        original = source(stock, filename)
        emitted = source(patched, filename)
        assert helper not in original, "Stock negative unexpectedly contains Lurk"
        assert emitted.count(helper + "->bitsVisible(Z)Z") == len(flags), filename
        constructor = next(body for declaration, body in re.findall(r"^\.method ([^\n]+)\n(.*?)^\.end method", emitted, re.M | re.S)
                           if declaration.startswith("public constructor <init>"))
        instructions = [line.strip() for line in constructor.splitlines()
                        if line.strip() and not line.lstrip().startswith((".", "#", ":"))]
        for flag in flags:
            position = next(i for i, line in enumerate(instructions) if line.endswith(f"->{flag}:Z") and line.startswith("iput-boolean"))
            register = instructions[position].split()[1].rstrip(",")
            assert instructions[position - 1] == f"move-result {register}"
            assert "->bitsVisible(Z)Z" in instructions[position - 2]
        assert constructor.count("return-void") == 1, "UI-state constructor exit changed"
    # The chat header's buttons state: Get Bits through bitsVisible (Hide Bits tipping), Upgrade and the
    # subscription state (Subscribe, Gift A Sub) through the subscription upsell helpers, each right before its store.
    header = loc.type("twitch.match.chat_header_buttons_state") + ".smali"
    assert helper not in source(stock, header), "Stock chat header state unexpectedly contains Lurk"
    constructor = next(body for declaration, body in re.findall(r"^\.method ([^\n]+)\n(.*?)^\.end method",
                                                                source(patched, header), re.M | re.S)
                       if declaration.startswith("public constructor <init>"))
    instructions = [line.strip() for line in constructor.splitlines()
                    if line.strip() and not line.lstrip().startswith((".", "#", ":"))]
    for key, call in [("twitch.ui_flag.chat_header_buttons_state.is_bits_button_enabled", "->bitsVisible(Z)Z"),
                      ("twitch.ui_flag.chat_header_buttons_state.can_show_upgrade_button", "->subscriptionUpsellVisible(Z)Z"),
                      ("twitch.hide_subscription_upsells.chat_header_subscription_state",
                       "->subscriptionButtons(Ljava/lang/Enum;)Ljava/lang/Enum;")]:
        field = loc.field(key)
        store = next(i for i, line in enumerate(instructions) if line.startswith("iput") and f"->{field}:" in line)
        register = instructions[store].split()[1].rstrip(",")
        # An object result is cast back to the field's type between the move and the store.
        cast = 1 if instructions[store - 1].startswith("check-cast") else 0
        assert instructions[store - 1 - cast] == ("move-result-object " if cast else "move-result ") + register, key
        assert call in instructions[store - 2 - cast], key
        assert constructor.count(helper + call) == 1, key
    assert constructor.count("return-void") == 1, "Chat header state constructor exit changed"
    profile = source(patched, loc.type("twitch.match.profile_tab_routes") + ".smali")
    assert helper + "->clipTabs(Ljava/lang/Object;Landroid/os/Bundle;)Ljava/lang/Object;" in profile
    assert re.search(r"invoke-static \{p1, p4\}, " + re.escape(helper) +
                     r"->clipTabs\(Ljava/lang/Object;Landroid/os/Bundle;\)Ljava/lang/Object;", profile), "Profile tabs lost original Bundle context"
    assert "check-cast p1, Lkotlin/enums/EnumEntries;" in profile or "check-cast v" in profile
    owner, signature = loc.method("twitch.hide_subscription_upsells.subscribe_renderer")
    subscribe = loc.type("twitch.match.subscribe_state")
    gift = loc.type("twitch.match.gift_state")
    renderer = method(source(patched, owner + ".smali"), signature)
    assert re.search(rf"instance-of [vp]\d+, [vp]\d+, L{subscribe};", renderer)
    assert re.search(rf"instance-of [vp]\d+, [vp]\d+, L{gift};", renderer)
    assert "->setVisibility(I)V" in renderer and "hide_subscription_upsells" in renderer
    assert "hide_subscription_upsells" not in method(source(stock, owner + ".smali"), signature)
    # The account's entitlement and the two button states are preservation controls.
    for filename in ["tv/twitch/android/models/UserModel.smali", subscribe + ".smali", gift + ".smali"]:
        assert executable_source(source(stock, filename)) == executable_source(source(patched, filename)), filename + " changed unexpectedly"
    route = loc.type("twitch.hide_subscription_upsells.turbo_dialog_route")
    assert "hide_subscription_upsells" in source(patched, route + ".smali"), "Turbo app-start route was not guarded"
    account = source(patched, loc.type("twitch.match.account_subscriptions_section") + ".smali")
    public = (stock / "res/values/public.xml").read_text()
    turbo, upsell = (re.search(rf'type="string" name="{name}" id="(0x[0-9a-f]+)"', public)[1]
                     for name in ("viewer_account_menu_turbo", "viewer_account_menu_turbo_upsell"))
    account_section = next(body for declaration, body in re.findall(r"^\.method ([^\n]+)\n(.*?)^\.end method", account, re.M | re.S)
                           if turbo in body and upsell in body)
    assert "hide_subscription_upsells" in account_section, "Native account Turbo promotion remains"
    assert re.search(r"move/from16 v\d+, p0", account_section), "Must retain actual Turbo subscription input"
    for filename in [loc.type("twitch.match.turbo_app_start_action") + ".smali",
                     "tv/twitch/android/feature/discovery/feed/rn/bridge/TwitchRNHostNavigationModule.smali"]:
        assert executable_source(source(stock, filename)) == executable_source(source(patched, filename)), filename + " changed unexpectedly"
    # Everything else R8 renamed is a preservation control: a class whose code changed is one a locator names, or
    # one that now calls into Lurk (a call site a patch found by scanning). Nothing changes on the side.
    named = loc.classes()
    stock_files = {path.name: path for directory in stock.glob("smali*") for path in directory.glob("*.smali")}
    changed = unhooked = 0
    for directory in patched.glob("smali*"):
        for path in directory.glob("*.smali"):
            before = stock_files.get(path.name)
            assert before is not None, path.name + " is a new class in Twitch's own package"
            if before.stat().st_size == path.stat().st_size and before.read_bytes() == path.read_bytes():
                continue
            after = path.read_text(errors="replace")
            if executable_source(before.read_text(errors="replace")) == executable_source(after):
                continue
            changed += 1
            if path.stem not in named:
                assert "Lio/github/jordanwoodson/extension/" in after, path.name + " changed without a locator or a call into Lurk"
                unhooked += 1
    assert changed > 0
    print(f"{changed} of {len(stock_files)} renamed classes changed: {changed - unhooked} named by a locator, "
          f"{unhooked} call sites without one")
    print("PASS: native UI flag writes, profile tabs, selective subscription renderer, Turbo route and stock preservation controls")

if __name__ == "__main__":
    main()
