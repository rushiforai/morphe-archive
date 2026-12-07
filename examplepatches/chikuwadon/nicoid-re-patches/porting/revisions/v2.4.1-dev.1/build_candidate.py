#!/usr/bin/env python3
"""Build the first 2.4.1 candidate from the verified 2.4.0 release."""
import argparse
import copy
import io
import re
import runpy
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile

REVISION = Path(__file__).resolve().parent
promote = runpy.run_path(str(REVISION.parent / "v2.4.0-release/promote.py"))
m, previous, compare = (promote[k] for k in ("m", "prev", "base269"))
OLD = "2.4.0"
VERSIONS = ("2.4.1-dev.1", "2.4.1-dev.2", "2.4.1-dev.3", "2.4.1-dev.4", "2.4.1-dev.5", "2.4.1-dev.6", "2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10")
PLAYER_ACTION_CLASSES = {
    f"Le/e/a/PlayerActions281{suffix};" for suffix in ("", "$CastIcon", "$ControlRipple", "$OpenPicker")
}
BASE = "1a7522b45ca9a7007cd7409d9d926a08b88a85202e0b834a767c78507ebdb639"
ACTIONS = "Le/e/a/PlayerActions281;"
LEGACY = "Landroidx/mediarouter/media/MediaRouterParams$Builder;"
RELOCATED = "Lapp/nicoid/castvendor/" + LEGACY[1:]


def replace(raw, before, after, count=1):
    m.require(raw.count(before) == count, f"Unexpected anchor: {before!r}")
    return raw.replace(before, after)


def call(signature, registers):
    return f"    invoke-static {{{registers}}}, {ACTIONS}->{signature}\n"


def before(raw, anchor, extra):
    return replace(raw, anchor, extra + "\n" + anchor)


def method(raw, signature, transform):
    start = raw.index(signature + "\n")
    end = raw.index("\n.end method", start)
    return raw[:start] + transform(raw[start:end]) + raw[end:]


def helper_changes(classes, version):
    changed = {}

    def edit(name, transform):
        descriptor = "Le/e/a/" + name + ";"
        original = changed.get(descriptor, classes[descriptor][1])
        changed[descriptor] = transform(original)

    def append(raw, field, value):
        anchor = f"    sput-object v0, Le/e/a/{field}\n"
        return before(raw, anchor, f'    const-string v1, "{value}"\n\n'
                      + call("append([Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;", "v0, v1")
                      + "\n    move-result-object v0\n")

    def customization(raw):
        return method(raw, ".method static constructor <clinit>()V", lambda body:
            before(body, "    return-void", """
    sget-object v0, Le/e/a/PlayerButtons193;->IDS:[Ljava/lang/String;
    const-string v1, "cast"
    invoke-static {v0, v1}, Le/e/a/PlayerActions281;->append([Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;
    move-result-object v0
    sput-object v0, Le/e/a/PlayerButtons193;->IDS:[Ljava/lang/String;

    sget-object v0, Le/e/a/PlayerButtons193;->LABELS:[Ljava/lang/String;
    const-string v1, "Cast"
    invoke-static {v0, v1}, Le/e/a/PlayerActions281;->append([Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;
    move-result-object v0
    sput-object v0, Le/e/a/PlayerButtons193;->LABELS:[Ljava/lang/String;
"""))

    edit("PlayerButtons193", customization)
    edit("PlayerControls194", lambda raw: append(raw, "PlayerControls194;->IDS:[Ljava/lang/String;", "cast"))
    edit("PlayerControls194", lambda raw: method(raw,
         ".method public static arrange(Landroid/widget/LinearLayout;Landroid/view/View;)V", lambda body:
         before(replace(body, "    .registers 14\n", "    .registers 14\n\n" + call("ensure(Landroid/widget/LinearLayout;)V", "p0")),
                "    invoke-interface {v1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z",
                call("feedback(Landroid/view/View;)V", "v4"))))
    edit("PlayerControls194", lambda raw: method(raw,
         ".method static button(Landroid/view/View;Ljava/lang/String;)Landroid/view/View;", lambda body:
         before(body, "    .line 8\n", """
    const-string v0, "cast"
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :non_cast
    invoke-static {p0}, Le/e/a/PlayerActions281;->find(Landroid/view/View;)Landroid/view/View;
    move-result-object v0
    return-object v0
    :non_cast
""")))
    edit("FullscreenScreen203$State", lambda raw: before(
         raw, "    const/4 p4, 0x0\n\n    :goto_2",
         '    const-string v2, "cast"\n'
         + call("append([Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;", "p3, v2")
         + "    move-result-object p3\n"))
    edit("PopupControl222", lambda raw: method(raw, ".method public static bind(Le/e/a/PopupControls193;)V",
         lambda body: before(body, "    return-void", """
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v4
    invoke-static {v4}, Le/e/a/PlayerActions281;->castButton(Landroid/content/Context;)Landroid/view/View;
    move-result-object v2
    const-string v1, "cast"
    invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
""")))
    edit("PopupControl222", lambda raw: method(raw,
         ".method public static hidden(Landroid/content/SharedPreferences;)Ljava/util/Set;", lambda body:
         before(body, "    return-object v1", '    const-string v0, "player_button_order_v1"\n'
                + call("defaultHidden(Landroid/content/SharedPreferences;Ljava/util/Set;Ljava/lang/String;)V", "p0, v1, v0"))))
    edit("PopupControl222", lambda raw: method(raw, ".method public static reset(Ljava/util/Set;)V", lambda body:
         before(body, "    return-void", '    const-string v0, "cast"\n'
                "    invoke-interface {p0, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z\n")))
    edit("PlayerButtonModes221", lambda raw: method(raw,
         ".method static hidden(Landroid/content/SharedPreferences;Z)Ljava/util/Set;", lambda body:
         before(body, "    return-object v2", '    const-string v0, "player_popup_button_order_v1"\n'
                + call("defaultHidden(Landroid/content/SharedPreferences;Ljava/util/Set;Ljava/lang/String;)V", "p0, v2, v0"))))
    edit("PlayerButtonSample221", lambda raw: before(raw, '    const-string v2, "speed"', """
    const-string v2, "cast"
    invoke-virtual {v2, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :sample_not_cast
    invoke-static {}, Le/e/a/PlayerActions281;->castIcon()Landroid/graphics/drawable/Drawable;
    move-result-object v2
    goto/16 :goto_2
    :sample_not_cast
"""))
    def player_ripple(body):
        first = body.index("    new-instance v0, Landroid/util/TypedValue;")
        last = body.index("    new-instance v1, Le/e/a/PlayerIcons$Icon;", first)
        body = body[:first] + "    const/4 v3, 0x1\n\n" + body[last:]
        first = body.index("    new-instance v2, Landroid/graphics/drawable/GradientDrawable;")
        last = body.index("    const/4 v3, 0x0", first)
        body = body[:first] + body[last:]
        body = body.replace("    const/high16 v5, 0x55000000\n\n    const v6, 0xffffff\n\n", "")
        for content in ("v3", "v1"):
            first = body.index("    new-instance p1, Landroid/graphics/drawable/RippleDrawable;")
            last = body.index("    invoke-static {p0, p1}, Le/e/a/FlatUi191;->playerBackground236", first)
            body = body[:first] + call(
                "ripple(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;",
                f"p0, {content}") + "    move-result-object p1\n\n" + body[last:]
        return body

    edit("PlayerIcons", lambda raw: method(raw, ".method private static apply(Landroid/view/View;Ljava/lang/String;)V",
         player_ripple))
    edit("PlayerIcons", lambda raw: method(raw, ".method public static attach(Landroid/view/View;)V",
         lambda body: before(body, "    if-nez v6, :cond_3",
         call("feedback(Landroid/view/View;)V", "v5"))))
    edit("PopupControls193", lambda raw: before(before(raw,
         "    invoke-virtual {v4, v5}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V",
         call("feedback(Landroid/view/View;)V", "v5")),
         "    :try_end_0\n    .catchall {:try_start_0 .. :try_end_0} :catchall_0\n\n    .line 75",
         call("feedback(Landroid/view/View;)V", "v2")))
    if version in {"2.4.1-dev.4", "2.4.1-dev.5", "2.4.1-dev.6", "2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
        for owner, declaration in (
            ("PlayerButtons193", ".method static orderKey(Landroid/content/SharedPreferences;Ljava/lang/String;)Ljava/util/List;"),
            ("PlayerControls194", ".method static order(Landroid/content/SharedPreferences;)Ljava/util/List;"),
        ):
            edit(owner, lambda raw: method(raw, declaration, lambda body: before(
                body, f"    sget-object p0, Le/e/a/{owner};->IDS:[Ljava/lang/String;",
                call("placeNewCast(Ljava/util/List;)V", "v0"))))
    if version in {"2.4.1-dev.5", "2.4.1-dev.6", "2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
        edit("PlayerIcons$Icon", lambda raw: method(raw,
             ".method public draw(Landroid/graphics/Canvas;)V", lambda body: before(body, ("    iget-object v2, p0, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;\n\n"
                 "    invoke-virtual {v2}, Ljava/lang/String;->hashCode()I"), """
    const-string v2, "cast"
    iget-object v3, p0, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :other_glyph
    iget-object v2, p0, Le/e/a/PlayerIcons$Icon;->paint:Landroid/graphics/Paint;
    invoke-static {p1, v2}, Le/e/a/CastGlyph282;->draw(Landroid/graphics/Canvas;Landroid/graphics/Paint;)V
    nop
    invoke-virtual {p1, v10}, Landroid/graphics/Canvas;->restoreToCount(I)V
    return-void
    :other_glyph
""")))
    if version in {"2.4.1-dev.6", "2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
        def footer_ripple(body):
            # The viewport reconstructs these controls on fullscreen entry.
            # Scale the glyph inside a ripple whose mask keeps the button's bounds.
            return """
.method private static flatIcon(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
    .registers 6
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;
    move-result-object v1
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v2
    invoke-virtual {v2}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
    move-result-object v2
    const-string v3, "id"
    const-string v0, "infobutton"
    invoke-virtual {v1, v0, v3, v2}, Landroid/content/res/Resources;->getIdentifier(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)I
    move-result v0
    invoke-virtual {p0}, Landroid/view/View;->getId()I
    move-result v2
    const-string v1, "commentpost"
    if-ne v0, v2, :glyph
    const-string v1, "info"
    :glyph
    const/4 v2, 0x0
    new-instance v3, Le/e/a/PlayerIcons$Icon;
    invoke-direct {v3, v1, v2}, Le/e/a/PlayerIcons$Icon;-><init>(Ljava/lang/String;Z)V
    new-instance v0, Le/e/a/FullscreenViewport209$Glyph;
    invoke-direct {v0, v3}, Le/e/a/FullscreenViewport209$Glyph;-><init>(Landroid/graphics/drawable/Drawable;)V
    invoke-static {p0, v0}, Le/e/a/PlayerActions281;->ripple(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
    move-result-object v0
    return-object v0""".lstrip()

        edit("FullscreenViewport209", lambda raw: method(raw,
             ".method private static flatIcon(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;",
             footer_ripple) + """

.method static isFooterRipple(Landroid/graphics/drawable/Drawable;)Z
    .registers 3
    instance-of v0, p0, Landroid/graphics/drawable/RippleDrawable;
    if-eqz v0, :no
    check-cast p0, Landroid/graphics/drawable/RippleDrawable;
    invoke-virtual {p0}, Landroid/graphics/drawable/RippleDrawable;->getNumberOfLayers()I
    move-result v0
    if-eqz v0, :no
    const/4 v1, 0x0
    invoke-virtual {p0, v1}, Landroid/graphics/drawable/RippleDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;
    move-result-object v0
    instance-of v0, v0, Le/e/a/FullscreenViewport209$Glyph;
    return v0
    :no
    const/4 v0, 0x0
    return v0
.end method
""")

        def footer_bind(body):
            start = body.index("    instance-of v7, v6, Le/e/a/FullscreenViewport209$Glyph;")
            end = body.index("    :cond_b", start)
            return body[:start] + """    invoke-static {v6}, Le/e/a/FullscreenViewport209;->isFooterRipple(Landroid/graphics/drawable/Drawable;)Z
    move-result v7
    if-nez v7, :cond_b
    # invokes: Le/e/a/FullscreenViewport209;->flatIcon(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
    invoke-static {v5, v6}, Le/e/a/FullscreenViewport209;->access$3(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;
    move-result-object v6
    invoke-virtual {v5, v6}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

""" + body[end:]

        edit("FullscreenViewport209$Session", lambda raw:
             method(raw, ".method bottomIcons()V", footer_bind))
    if version in {"2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
        def preserve_explicit_search(body):
            describe = ("    invoke-static {p1}, Le/e/a/MultiTabs227;->describe(Landroid/app/Activity;)Le/e/a/SavedTabs227$Tab;\n"
                        "\n    move-result-object v1")
            body = replace(body, describe, "    move-object v1, v5")
            # describe() classifies the native keyword and tag routes as kind 0.
            # Keep the existing first-host restore for ordinary list launches.
            restore = ("""    sget-boolean v2, Le/e/a/MultiTabs227;->restoreFirstHost:Z

    const-string v4, "nicoid_saved_tab_id"

    if-eqz v2, :cond_5""")
            return replace(body, restore, """    const-string v4, "nicoid_saved_tab_id"

    invoke-static {p1}, Le/e/a/MultiTabs227;->describe(Landroid/app/Activity;)Le/e/a/SavedTabs227$Tab;
    move-result-object v5
    iget v2, v5, Le/e/a/SavedTabs227$Tab;->kind:I
    if-eqz v2, :cond_5

    sget-boolean v2, Le/e/a/MultiTabs227;->restoreFirstHost:Z

    if-eqz v2, :cond_5""")

        edit("MultiTabs227$Host", lambda raw:
             method(raw, ".method constructor <init>(Landroid/app/Activity;)V", preserve_explicit_search))
    if version in {"2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
        for owner, target in (
            ("PopupPinchLayout", "    .line 31\n"),
            ("NicoliveFloatingMini206", "    .line 96\n"),
            ("NicolivePlayerFrame", "    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I"),
        ):
            edit(owner, lambda raw: method(raw, ".method public dispatchTouchEvent(Landroid/view/MotionEvent;)Z",
                lambda body: before(body, target,
                    "    invoke-static/range {p0 .. p1}, Le/e/a/FloatingInertia;->observe(Landroid/view/View;Landroid/view/MotionEvent;)V\n")))
        edit("PopupTouch125", lambda raw: method(raw,
            ".method private static forward(Ljava/lang/Object;Landroid/view/View;Landroid/view/MotionEvent;)V",
            lambda body: before(body, "    invoke-interface {v0, p1, p2}, Landroid/view/View$OnTouchListener;->onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z",
                "    invoke-static {p0, p1, p2}, Le/e/a/FloatingInertia;->videoPopup(Ljava/lang/Object;Landroid/view/View;Landroid/view/MotionEvent;)V\n")))
        edit("NicolivePlayerFrame", lambda raw: method(raw,
             ".method public dispatchTouchEvent(Landroid/view/MotionEvent;)Z", lambda body: before(body, "    .line 163",
                "    invoke-static {p0, p1}, Le/e/a/FloatingInertia;->livePopup(Le/e/a/NicolivePlayerFrame;Landroid/view/MotionEvent;)V\n")))
        edit("NicoliveFloatingMini206", lambda raw: replace(method(raw,
            ".method public onTouchEvent(Landroid/view/MotionEvent;)Z", lambda body: replace(body,
                "    :cond_a\n    iget-boolean p1, p0, Le/e/a/NicoliveFloatingMini206;->dragged:Z",
                """    :cond_a
    invoke-static {p0, p1}, Le/e/a/FloatingInertia;->liveMini(Le/e/a/NicoliveFloatingMini206;Landroid/view/MotionEvent;)V

    iget-boolean p1, p0, Le/e/a/NicoliveFloatingMini206;->dragged:Z""")),
            ".method private layoutAt(IFF)V", ".method layoutAt(IFF)V"))

        def video_mini(raw):
            for field in ("final panel:Landroid/widget/FrameLayout;", "initialLeft:I", "initialTop:I",
                          "width:I", "downX:F", "downY:F"):
                raw = replace(raw, ".field private " + field, ".field " + field)
            raw = replace(raw, ".method private commitTranslation()V", ".method commitTranslation()V")

            def touch(body):
                body = before(body, "    .line 374", """    move-object v8, p2
    invoke-static {p0, p2}, Le/e/a/FloatingInertia;->videoMiniInput(Le/e/a/VideoMiniPlayer$Gestures;Landroid/view/MotionEvent;)V
""")
                return replace(body, """    invoke-direct {p0}, Le/e/a/VideoMiniPlayer$Gestures;->commitTranslation()V

    .line 436""", """    invoke-static {p0, v8}, Le/e/a/FloatingInertia;->videoMiniRelease(Le/e/a/VideoMiniPlayer$Gestures;Landroid/view/MotionEvent;)Z
    move-result v0
    if-nez v0, :cond_12
    invoke-virtual {p0}, Le/e/a/VideoMiniPlayer$Gestures;->commitTranslation()V

    .line 436""")

            raw = method(raw, ".method public onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z", touch)
            return raw.replace("invoke-direct {p0}, Le/e/a/VideoMiniPlayer$Gestures;->commitTranslation()V",
                               "invoke-virtual {p0}, Le/e/a/VideoMiniPlayer$Gestures;->commitTranslation()V")

        edit("VideoMiniPlayer$Gestures", video_mini)
        # Package-visible methods are virtual in DEX. Rewrite every call inside the original owner.
        edit("NicoliveFloatingMini206", lambda raw: re.sub(
            r"invoke-direct (\{[^\n]+\}, Le/e/a/NicoliveFloatingMini206;->layoutAt\(IFF\)V)",
            r"invoke-virtual \1", raw))
        if version == "2.4.1-dev.8":
            edit("DetailSettings", lambda raw: method(raw, ".method public static install(Landroid/preference/PreferenceActivity;)V",
                lambda body: before(body, "    return-void",
                    "    invoke-static {p0}, Le/e/a/FloatingInertia;->install(Landroid/preference/PreferenceActivity;)V\n")))
        edit("SettingsBackup", lambda raw: replace(raw, """    const-string v1, "popup_double_tap_seek"

    const-string v2, "boolean"

    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;""",
            """    const-string v1, "popup_double_tap_seek"

    const-string v2, "boolean"

    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    const-string v1, "floating_player_inertia"

    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"""))
    if version in {"2.4.1-dev.9", "2.4.1-dev.10"}:
        def floating_settings(raw):
            # Stable keys determine placement even when titles use another language.
            def locate(body):
                lookup = """    invoke-virtual {p0}, Landroid/preference/Preference;->getKey()Ljava/lang/String;

    move-result-object v0"""
                return replace(body, lookup, lookup + """

    const-string v1, "floating_player_inertia"

    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :other_setting

    const/16 v1, 0x9
    const/16 v2, 0xa
    filled-new-array {v1, v2}, [I
    move-result-object v1
    return-object v1

    :other_setting""")

            raw = method(raw, ".method private static locate(Landroid/preference/Preference;)[I", locate)
            install = "Le/e/a/FloatingInertia;->install(Landroid/preference/PreferenceActivity;)V"
            raw = method(raw, ".method public static apply(Landroid/preference/PreferenceActivity;)V",
                lambda body: before(body, "    new-instance v3, Ljava/util/ArrayList;",
                    f"    invoke-static {{v0}}, {install}\n"))
            raw = method(raw, ".method public static updateLanguage(Landroid/preference/PreferenceActivity;)V",
                lambda body: before(body, "    invoke-static {p0}, Le/e/a/TemporaryCache221;->refreshLabels(Landroid/preference/PreferenceActivity;)V",
                    f"    invoke-static {{p0}}, {install}\n"))
            # Append the tag preference to the video-list row rather than the display row.
            old_tag = ("    invoke-static {v9}, Le/e/a/VideoTags224;->categoryItems([Ljava/lang/String;)[Ljava/lang/String;\n"
                       "\n    move-result-object v9\n\n")
            raw = replace(raw, old_tag, "")
            return replace(raw, "    move-result-object v16\n\n    .line 56", """    move-result-object v16

    invoke-static/range {v16 .. v16}, Le/e/a/VideoTags224;->categoryItems([Ljava/lang/String;)[Ljava/lang/String;
    move-result-object v16

    .line 56""")

        edit("SettingsCategories241", floating_settings)
    if version == "2.4.1-dev.10":
        def tag_localization(raw):
            declaration = ".method private static ownedTitle(Landroid/preference/Preference;)Z"
            raw = method(raw, declaration, lambda body: before(body,
                '    const-string v1, "nicoid_popup_corner_radius"', """    const-string v1, "nicoid_video_tag_chips"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :cond_0
"""))
            return method(raw, ".method public static updateLanguage(Landroid/preference/PreferenceActivity;)V",
                lambda body: before(body, "    invoke-static {p0}, Le/e/a/TemporaryCache221;->refreshLabels(Landroid/preference/PreferenceActivity;)V",
                    "    invoke-static {p0}, Le/e/a/VideoTags224;->settings(Landroid/preference/PreferenceActivity;)V\n"))

        def refresh_tag_setting(body):
            body = replace(body, "    if-nez v1, :cond_0", """    if-eqz v1, :create_tag_setting

    instance-of v0, v1, Landroid/preference/CheckBoxPreference;
    if-eqz v0, :cond_0
    check-cast v1, Landroid/preference/CheckBoxPreference;
    const/4 v4, 0x0
    goto :tag_labels

    :create_tag_setting
    const/4 v4, 0x1""")
            body = replace(body, "    .registers 5", "    .registers 6")
            body = replace(body, "    .line 69", "    :tag_labels\n    .line 69")
            return replace(body, "    .line 71", "    if-eqz v4, :cond_0\n\n    .line 71")

        edit("SettingsCategories241", tag_localization)
        edit("VideoTags224", lambda raw: method(raw, ".method public static settings(Landroid/preference/PreferenceActivity;)V",
            refresh_tag_setting))

        def popup_layout(body):
            start = body.index('    const-string v10, "p"')
            end = body.index("    invoke-static {v8, v9, v12}, Le/e/a/PopupDrag195;->clamp(III)I", start)
            return body[:start] + """    invoke-static {v9}, Le/e/a/FloatingInertia;->videoPopupHeight(Ljava/lang/Object;)I
    move-result v9

""" + body[end:]

        edit("PopupLayout236", lambda raw: method(raw, ".method static layout(Le/e/a/PopupControls193;Z)V",
            popup_layout))
    for name in previous.VERSIONS:
        raw = classes[name][1]
        m.require(OLD in raw, "Version marker missing")
        changed[name] = raw.replace(OLD, version)
    return changed


def assemble(classes, directory, cp, changed, added=None):
    for descriptor, raw in changed.items():
        classes[descriptor][0].write_text(raw)
    added = added or {}
    for path, raw in added.values():
        target = directory / path.relative_to(directory.parent / "new-helpers")
        m.require(not target.exists(), f"Existing helper: {target.name}")
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(raw)
    dex = directory.with_name(directory.name + "-out.dex")
    subprocess.run(["java", "-Xmx1300m", "-cp", cp, "org.jf.smali.Main", "assemble",
                    "-j", "1", "-a", "28", "-o", str(dex), str(directory)], check=True, timeout=150)
    data = dex.read_bytes()
    audited = m.disassemble(data, directory.with_name(directory.name + "-audit"), cp)
    all_classes = classes | added
    m.require(audited.keys() == all_classes.keys(), "Class inventory changed")
    for name, (_, raw) in audited.items():
        expected = changed.get(name, all_classes[name][1])
        if previous.norm(raw) != previous.norm(expected):
            compare.compare(expected, raw, name, [])
    return data


VENDOR = "Lapp/nicoid/castvendor/"
PRIVATE_TYPES = ("Landroidx/", "Landroid/support/", "Lkotlin/", "Lkotlinx/")
PRIVATE_DESCRIPTOR = re.compile(r'L(?:androidx|android/support|kotlin|kotlinx)/[^;\s"<>]+;')


def normalize_cast_namespace(data, work, cp, late_helpers):
    """Relocate missed type operands using the definitions in the exact SDK payload."""
    output = io.BytesIO()
    with ZipFile(io.BytesIO(data)) as before, ZipFile(output, "w") as after:
        entries = {info.filename: before.read(info) for info in before.infolist()}
        definitions = set.union(*(m.dex_inventory(dex)["names"] for dex in entries.values()))
        relocated = {
            "L" + name.removeprefix(VENDOR): name
            for name in definitions if name.startswith(VENDOR)
        }
        for info in before.infolist():
            name = info.filename
            payload = entries[name]
            if name != "entrypoints.dex":
                path = work / name.removesuffix(".dex")
                classes = m.disassemble(payload, path, cp)
                changed = {}
                for owner, (_, raw) in classes.items():
                    new = PRIVATE_DESCRIPTOR.sub(lambda match: relocated.get(match[0], match[0]), raw)
                    if new != raw:
                        changed[owner] = new
                payload = assemble(classes, path, cp, changed, late_helpers if name == "sdk-3.dex" else None)
                types = {kind.lstrip("[") for kind in m.dex_inventory(payload)["types"]}
                missed = sorted(kind for kind in types if kind.startswith(PRIVATE_TYPES))
                missing = sorted(kind for kind in types if kind.startswith(VENDOR) and kind not in definitions)
                m.require(not missed, f"Unrelocated SDK types in {name}: {missed}")
                m.require(not missing, f"Undefined relocated types in {name}: {missing}")
                print(f"PASS {name}: normalized type references in {len(changed)} classes", flush=True)
            after.writestr(copy.copy(info), payload)
    return output.getvalue()


def repair_cast(data, work, cp, late_helpers, version):
    if version in {"2.4.1-dev.3", "2.4.1-dev.4", "2.4.1-dev.5", "2.4.1-dev.6", "2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
        return normalize_cast_namespace(data, work, cp, late_helpers)
    changes = {
        "sdk-2.dex": {RELOCATED: 1},
        "sdk-3.dex": {"Lcom/google/android/gms/internal/cast/zzbx;": 2},
    }
    result = io.BytesIO()
    with ZipFile(io.BytesIO(data)) as original, ZipFile(result, "w") as output:
        for info in original.infolist():
            payload = original.read(info)
            if info.filename in changes:
                dir_name = work / info.filename.removesuffix(".dex")
                classes = m.disassemble(payload, dir_name, cp)
                payload = assemble(classes, dir_name, cp, {
                    name: replace(classes[name][1], LEGACY, RELOCATED, count)
                    for name, count in changes[info.filename].items()
                }, late_helpers if info.filename == "sdk-3.dex" else None)
            m.require(LEGACY not in m.dex_inventory(payload)["types"], "Stale MediaRouter ABI")
            output.writestr(copy.copy(info), payload)
    return result.getvalue()


def share_cast_glyph(added):
    added.pop("Le/e/a/PlayerActions281$CastIcon;")
    path, raw = added[ACTIONS]
    raw = method(raw, ".method static castButton(Landroid/content/Context;)Landroid/view/View;", lambda body: replace(
        body, """    new-instance v1, Le/e/a/PlayerActions281$CastIcon;

    invoke-direct {v1}, Le/e/a/PlayerActions281$CastIcon;-><init>()V

    invoke-virtual {v0, v1}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V""",
        """    const-string v1, "cast"
    invoke-static {v0, v1}, Le/e/a/PlayerIcons;->symbol(Landroid/view/View;Ljava/lang/String;)V"""))
    raw = method(raw, ".method static castIcon()Landroid/graphics/drawable/Drawable;", lambda _: """
.method static castIcon()Landroid/graphics/drawable/Drawable;
    .registers 3
    new-instance v0, Le/e/a/PlayerIcons$Icon;
    const-string v1, "cast"
    const/4 v2, 0x0
    invoke-direct {v0, v1, v2}, Le/e/a/PlayerIcons$Icon;-><init>(Ljava/lang/String;Z)V
    return-object v0""".lstrip())
    raw = replace(raw, "        Le/e/a/PlayerActions281$CastIcon;,\n", "")
    m.require("Le/e/a/PlayerActions281$CastIcon;" not in raw, "Residual standalone Cast icon reference")
    added[ACTIONS] = path, raw


def build(base, tools, new_helpers, output, version):
    m.require(m.sha(base.read_bytes()) == BASE, "Expected exact published v2.4.0 MPP")
    cp = ":".join(str(jar) for jar in sorted(tools.rglob("*.jar")))
    with tempfile.TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp)
        promote["verify_bundle"](original, OLD)
        classes = m.disassemble(original.read(previous.HELPERS), work / "helpers", cp)
        delta = m.dex_inventory(original.read("nicoid/method-delta.dex"))["names"]
        changed = helper_changes(classes, version)
        added = m.disassemble(new_helpers.read_bytes(), work / "new-helpers", cp)
        m.require(not delta & (changed.keys() | added.keys()), "Protected delta overlap")
        expected = PLAYER_ACTION_CLASSES
        if version in {"2.4.1-dev.6", "2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
            expected = expected | {"Le/e/a/PlayerActions281$DeviceRows;"}
        if version in {"2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
            expected = expected | {f"Le/e/a/FloatingInertia{suffix};" for suffix in ("", "$Gesture", "$Flight")}
        if version in {"2.4.1-dev.5", "2.4.1-dev.6", "2.4.1-dev.7", "2.4.1-dev.8", "2.4.1-dev.9", "2.4.1-dev.10"}:
            m.require(added.keys() == expected | {"Le/e/a/CastGlyph282;"}, "Unexpected player helper inputs")
            share_cast_glyph(added)
            expected = expected - {"Le/e/a/PlayerActions281$CastIcon;"} | {"Le/e/a/CastGlyph282;"}
        m.require(added.keys() == expected, "Unexpected player helper inventory")
        # Cast installation runs after audited pruning and safely registers late classes.
        early_helpers = added if version == "2.4.1-dev.1" else {}
        late_helpers = {} if early_helpers else added
        manifest = original.read(previous.MANIFEST)
        updates = {
            previous.HELPERS: assemble(classes, work / "helpers", cp, changed, early_helpers),
            "nicoid/cast-sdk.zip": repair_cast(original.read("nicoid/cast-sdk.zip"), work, cp, late_helpers, version),
            previous.MANIFEST: replace(manifest, b"Version: 2.4.0\r\n", f"Version: {version}\r\n".encode()),
        }
        if version == "2.4.1-dev.10":
            name = "nicoid/method-delta.dex"
            delta_classes = m.disassemble(original.read(name), work / "method-delta", cp)
            owner = "Lcom/sauzask/nicoid/NicoidPopupViewService;"
            raw = delta_classes[owner][1]
            vertical = """    iget v1, p0, Lcom/sauzask/nicoid/NicoidPopupViewService;->p:I

    iget v2, p0, Lcom/sauzask/nicoid/NicoidPopupViewService;->l:I

    sub-int/2addr v1, v2

    invoke-static {v9, v1, p1}, Le/e/a/PopupDrag195;->clamp(III)I"""
            visible = """    invoke-static {p0}, Le/e/a/FloatingInertia;->videoPopupHeight(Ljava/lang/Object;)I
    move-result v1

    invoke-static {v9, v1, p1}, Le/e/a/PopupDrag195;->clamp(III)I"""
            raw = method(raw, ".method public onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z",
                lambda body: replace(body, vertical, visible))
            updates[name] = assemble(delta_classes, work / "method-delta", cp, {owner: raw})
        with ZipFile(output, "x") as candidate:
            for info in original.infolist():
                candidate.writestr(copy.copy(info), updates.get(info.filename, original.read(info)))
        with ZipFile(output) as candidate:
            m.require(candidate.namelist() == original.namelist() and candidate.testzip() is None,
                      "Candidate archive changed")
            for name in original.namelist():
                m.require(candidate.read(name) == updates.get(name, original.read(name)), f"Unexpected change: {name}")
    print(f"PASS {version} source overlay and Cast ABI round trip: {m.sha(output.read_bytes())}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    for name in ("baseline", "smali_tools", "helper_dex", "output"):
        parser.add_argument(name, type=Path)
    parser.add_argument("--version", choices=VERSIONS, default=VERSIONS[0])
    args = parser.parse_args()
    build(args.baseline, args.smali_tools, args.helper_dex, args.output, args.version)
