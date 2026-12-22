/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.linkedin.extension;

import android.content.Context;

import app.jigar.extension.JigarSwitches;
import app.jigar.extension.MenuInfo;
import app.jigar.extension.SplitwiseFeatures;

import java.util.List;

/**
 * The app's own pages on the Jigar Morphe screen, for every app except LinkedIn (whose pages are its feature
 * switches). Each page reads what the patches wrote into the manifest, so it only appears, and only says
 * "unlocked" or "hidden", when that patch really ran. These patches have no switches of their own: what they
 * do is chosen in Manager, so the pages report status.
 */
final class HostPages {
    private HostPages() {
    }

    static void add(Context context, List<SettingsActivity.Page> pages) {
        String pkg = context.getPackageName();
        boolean splitwise = pkg.startsWith("com.Splitwise.SplitwiseMobile");
        boolean truecaller = pkg.startsWith("com.truecaller");
        boolean docScanner = pkg.startsWith("com.cv.docscanner");
        boolean mx = pkg.startsWith("com.mxtech.videoplayer");
        boolean tasker = pkg.startsWith("net.dinglisch.android.taskerm");
        boolean photos = pkg.startsWith("com.google.android.apps.photos");
        boolean imo = pkg.startsWith("com.imo.android.imoimhd");
        boolean chatgpt = pkg.startsWith("com.openai.chatgpt");
        boolean gboard = pkg.startsWith("com.google.android.inputmethod.latin");
        boolean gemini = pkg.startsWith("com.google.android.googlequicksearchbox");
        boolean chess = pkg.startsWith("com.chess");

        if (on(context, "app.jigar.menu.premium")) pages.add(premium(splitwise, truecaller, docScanner, tasker));
        if (splitwise && on(context, "app.jigar.menu.amoled")) pages.add(appearance(context));
        if (truecaller && on(context, "app.jigar.menu.aftercall")) pages.add(calls(context));
        if (truecaller && on(context, "app.jigar.menu.tctabs")) pages.add(truecallerTabs(context));
        if (photos && on(context, "app.jigar.menu.cleanshare")) pages.add(photosSharing(context));
        if (photos && (on(context, "app.jigar.menu.pixelspoof") || on(context, "app.jigar.menu.backupdoctor")
                || on(context, "app.jigar.menu.storageaudit") || on(context, "app.jigar.menu.removable"))) {
            pages.add(backup(context));
        }
        if (mx && (on(context, "app.jigar.menu.license") || on(context, "app.jigar.menu.codec"))) {
            pages.add(player(context));
        }
        if (chatgpt) {
            for (SettingsActivity.Page page : new SettingsActivity.Page[] {chatgptPrivacy(context), chatgptChats(context)}) {
                if (page != null) pages.add(page);
            }
        }
        if (gemini) {
            pages.add(geminiPage(context));
        }
        if (gboard) {
            for (SettingsActivity.Page page : new SettingsActivity.Page[] {gboardPage(context)}) {
                if (page != null) pages.add(page);
            }
        }
        if (!chatgpt && !gboard && (on(context, "app.jigar.menu.ads") || on(context, "app.jigar.menu.analytics")
                || on(context, "app.jigar.menu.adid") || on(context, "app.jigar.menu.proads")
                || on(context, "app.jigar.menu.hideads") || (imo && on(context, "app.jigar.menu.screenshots"))
                || (truecaller && on(context, "app.jigar.menu.anonview")))) {
            pages.add(privacy(context));
        }
        if (imo) {
            // Same topics as the other apps: what the screen looks like, what you send, calls. Screenshots sit in Privacy.
            for (SettingsActivity.Page page : new SettingsActivity.Page[] {
                    imoAppearance(context), imoChats(context), imoCalls(context)}) {
                if (page != null) pages.add(page);
            }
        }
        if (chess && on(context, "app.jigar.menu.chessstockfish")) pages.add(chessPage(context));
        if (on(context, "app.jigar.menu.gmscore")) pages.add(signIn(truecaller));
        if (on(context, "app.jigar.menu.clone")) pages.add(clone(context));
    }

    /** Gboard: the three groups of features, each a switch the patched keyboard reads on every flag lookup. */
    private static SettingsActivity.Page gboardPage(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Keyboard", IconDrawable.WRENCH);
        imoToggle(context, page, "app.jigar.menu.gboardfeatures", "Pixel features",
                "Grammar check, Scan Text, Writing Tools and Rambler voice typing.", "gboard_features", true);
        imoToggle(context, page, "app.jigar.menu.gboardlook", "Pixel look",
                "Rounded keys, Google Sans and bigger emoji.", "gboard_look", true);
        imoToggle(context, page, "app.jigar.menu.gboardclipboard", "Clipboard history",
                "Keep unpinned clips from 1 hour up to 30 days or forever (set it in Gboard's clipboard settings).", "gboard_clipboard", true);
        imoToggle(context, page, "app.jigar.menu.gboardclipboard", "Clipboard search",
                "Turns on Gboard's built-in search bar inside clipboard history (off by default).",
                "gboard_clipboard_search", false);
        imoToggle(context, page, "app.jigar.menu.gboardlook", "Hide proactive suggestions",
                "Turns off unsolicited proactive suggestion prompts and tooltips in the strip (off by default).",
                "gboard_hide_proactive", false);
        imoToggle(context, page, "app.jigar.menu.gboardfeatures", "Developer options",
                "Shows Gboard's hidden developer/debug settings menu when supported by your version (off by default).",
                "gboard_dev_options", false);
        imoToggle(context, page, "app.jigar.menu.gboardclipboard", "Delete copied passwords after 1 hour",
                "Passwords and codes copied from password managers or bank apps leave the clipboard after an hour, whatever the keep setting.",
                app.jigar.extension.GboardClipboard.SENSITIVE, true);
        imoToggle(context, page, "app.jigar.menu.gboardclipboard", "Clean links when copied",
                "Removes trackers (utm_, fbclid, si, X's s and t, Amazon ref) from links you copy, using ClearURLs' rules. "
                        + "Works while Gboard (Jigar) is your keyboard.", app.jigar.extension.GboardLinks.SWITCH, true);
        imoToggle(context, page, "app.jigar.menu.gboardclipboard", "Update link rules daily",
                "Once a day, fetches ClearURLs' newest rules (37 KB, only when they changed). Off keeps the built-in copy.",
                app.jigar.extension.GboardLinks.UPDATE, true);
        imoToggle(context, page, "app.jigar.menu.gboardfeatures", "Pass as a Pixel 9 Pro",
                "Gboard tells Google it runs on a Pixel 9 Pro, so Writing Tools and Rambler are offered. Only Gboard sees it.",
                app.jigar.extension.GboardDevice.SWITCH, true);
        imoToggle(context, page, "app.jigar.menu.gboardfeatures", "Writing Tools always through Google's server",
                "Off: phones with Google's on-device AI (AICore) use it, all others use Google's server. On: always the server.",
                app.jigar.extension.GboardGenAi.SERVER, false);
        imoToggle(context, page, "app.jigar.menu.gboardbtmic", "Bluetooth microphone",
                "Dictation uses a connected Bluetooth headset's microphone automatically, and the phone's own when it "
                        + "disconnects. Car kits are skipped: their microphone is across the cabin.",
                app.jigar.extension.GboardBluetooth.SWITCH, true);
        imoToggle(context, page, "app.jigar.menu.gboardsilent", "Silent voice typing",
                "No start or stop tone when voice typing or Rambler begins; the listening animation is the only sign. "
                        + "Off plays Gboard's two tones.", app.jigar.extension.GboardVoiceSound.SWITCH, true);
        imoToggle(context, page, "app.jigar.menu.gboardincognito", "Always incognito",
                "Gboard learns nothing you type and keeps no history. Turns voice typing and Rambler off.", "gboard_incognito", false);
        if (context instanceof SettingsActivity) {
            SettingsActivity screen = (SettingsActivity) context;
            if (on(context, "app.jigar.menu.gboardclipboard")) {
                page.shown("Clips in history",
                        () -> "Recent clips shown: " + app.jigar.extension.GboardClipboard.countLabel(
                                app.jigar.extension.GboardClipboard.count(context)) + ". Pinned clips: up to 100.",
                        screen::pickClipCount, SettingsActivity.YES);
            }
            if (on(context, "app.jigar.menu.gboardincognito")) {
                page.shown("Incognito in chosen apps", () -> {
                    int count = app.jigar.extension.GboardIncognito.apps(context).size();
                    return count == 0 ? "None. Tap to pick apps such as banking or chat apps."
                            : count + (count == 1 ? " app. Voice typing works everywhere else." : " apps. Voice typing works everywhere else.");
                }, screen::pickIncognitoApps, SettingsActivity.YES);
            }
            if (on(context, "app.jigar.menu.gboardramblerstop")) {
                page.shown("Rambler auto-stop",
                        () -> "Stop listening after: " + app.jigar.extension.GboardRambler.label(
                                app.jigar.extension.GboardRambler.seconds(context)),
                        screen::pickRamblerStop, SettingsActivity.YES);
            }
            page.act("Back up learned words", "Saves the words Gboard learned and your personal dictionary to a file.",
                    screen::backupGboardWords);
            page.act("Restore learned words", "Puts the words from a backup back. Replaces Gboard's current words.",
                    screen::restoreGboardWords);
        }
        return page.rows.isEmpty() ? null : page;
    }

    /** One IMO switch: shown only when its patch is in this install, stored where the patched code reads it. */
    private static void imoToggle(Context context, SettingsActivity.Page page, String flag, String title, String note,
                                  String key, boolean byDefault) {
        if (!on(context, flag)) return;
        page.toggle(title, note, new SettingsActivity.Toggle() {
            public boolean get() {
                return JigarSwitches.imo(key, byDefault);
            }

            public void set(boolean on) {
                JigarSwitches.set(context, key, on);
            }
        }, true); // IMO reads these when it starts, so the screen offers a restart after a change.
    }

    /** ChatGPT: each switch is shown only when its patch is in this install. */
    private static SettingsActivity.Page chatgptPrivacy(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Privacy", IconDrawable.SHIELD);
        imoToggle(context, page, "app.jigar.menu.hideads", "Hide ads",
                "Removes sponsored cards under answers and in search.", "chatgpt_ads", true);
        imoToggle(context, page, "app.jigar.menu.telemetry", "Block telemetry",
                "Stops crash reports, usage tracking and app events being sent.",
                "chatgpt_telemetry", true);
        imoToggle(context, page, "app.jigar.menu.tempchat", "Temporary chats by default",
                "New chats are not saved to history or used for training.",
                "chatgpt_tempchat", true);
        return page.rows.isEmpty() ? null : page;
    }

    private static SettingsActivity.Page chatgptChats(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Chats", IconDrawable.CHAT);
        imoToggle(context, page, "app.jigar.menu.promos", "Hide upgrade prompts",
                "Hides Try Plus and trial pop-ups and the Upgrade rows and banners.",
                "chatgpt_promos", true);
        imoToggle(context, page, "app.jigar.menu.followups", "Hide follow-up suggestions",
                "Hides the suggested next questions under answers.", "chatgpt_followups", true);
        imoToggle(context, page, "app.jigar.menu.plaincopy", "Copy as plain text",
                "Copied answers come without ** stars, # headings or link marks. Code is kept as is.",
                "chatgpt_plaincopy", true);
        imoToggle(context, page, "app.jigar.menu.extbrowser", "Open links in your browser",
                "Links open in your own browser app instead of ChatGPT's built-in tab.", "chatgpt_browser", true);
        if (on(context, "app.jigar.menu.mdexport")) {
            page.toggle("Share after export", "After Export as Markdown (in a chat's ⋮ menu) saves the file to "
                    + "Downloads/ChatGPT, opens the Share sheet.", new SettingsActivity.Toggle() {
                public boolean get() {
                    return JigarSwitches.imo("chatgpt_exportshare", true);
                }

                public void set(boolean on) {
                    JigarSwitches.set(context, "chatgpt_exportshare", on);
                }
            }, false);
        }
        return page.rows.isEmpty() ? null : page;
    }

    /** What IMO's screens show. A switch that is off puts IMO back to how it behaves unpatched. */
    private static SettingsActivity.Page imoAppearance(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Appearance", IconDrawable.PALETTE);
        imoToggle(context, page, "app.jigar.menu.hidevoice", "Hide voice rooms tab",
                "Removes the voice rooms tab from the top bar, so only Chats and Contacts are left. Off: the tab "
                        + "comes back.", "imo_hide_voice", true);
        imoToggle(context, page, "app.jigar.menu.hidepremium", "Hide Premium on Me page",
                "Removes the paid Premium entry from the Me page. Off: it comes back.", "imo_hide_premium", false);
        return page.rows.isEmpty() ? null : page;
    }

    private static SettingsActivity.Page imoChats(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Chats", IconDrawable.CHAT);
        imoToggle(context, page, "app.jigar.menu.hidesuggest", "Hide emoji suggestions",
                "Removes the row of emojis (dice, lips, rose...) above the chat box, so a stray tap no longer sends "
                        + "one. Off: the row comes back.", "imo_hide_suggestions", true);
        imoToggle(context, page, "app.jigar.menu.sendapk", "Allow sending apps",
                "Shows the Apps option in the chat attachment menu. Off: IMO decides, as usual.",
                "imo_send_apk", true);
        imoToggle(context, page, "app.jigar.menu.burn", "Disappearing messages",
                "Turns on IMO's own disappearing-message option when you send in private and group chats. "
                        + "IMO's servers decide whether the other person gets it.", "imo_burn", false);
        return page.rows.isEmpty() ? null : page;
    }

    private static SettingsActivity.Page imoCalls(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Calls", IconDrawable.PHONE);
        imoToggle(context, page, "app.jigar.menu.storycall", "Allow story recording during calls",
                "Lets you record and post a story while a call is going on. Off: IMO decides, as usual.",
                "imo_story_call", true);
        return page.rows.isEmpty() ? null : page;
    }

    private static SettingsActivity.Page premium(boolean splitwise, boolean truecaller, boolean docScanner,
                                                 boolean tasker) {
        SettingsActivity.Page page = new SettingsActivity.Page("Premium", IconDrawable.STAR);
        if (splitwise) {
            page.info("Splitwise Pro", () -> "Unlocked");
            page.info("Pro checks answered", () -> SplitwiseFeatures.premiumGrants > 0
                    ? SplitwiseFeatures.premiumGrants + " so far in this session"
                    : "None yet - open a group or tap scan, then come back");
            page.info("Included", () -> "Unlimited expenses, receipt scanning, charts, search, currency "
                    + "conversion, itemization, default splits, totals history and export.");
        } else if (truecaller) {
            page.info("Truecaller Premium", () -> "Unlocked");
            page.info("Included", () -> "Premium badge, incognito, ghost call, extended spam blocking, "
                    + "call recording and announce call.");
            page.info("Server features", () -> "Who viewed me and who searched for me list whoever Truecaller's "
                    + "servers send to this account. Caller ID for unknown numbers and fraud insurance also depend on "
                    + "Truecaller's servers. Call Assistant and Family sharing stay off.");
        } else if (docScanner) {
            page.info("Full version", () -> "Activated");
        } else if (tasker) {
            page.info("Tasker licence", () -> "Unlocked");
            page.info("Included", () -> "No trial limit and no purchase prompt: the licence check reports Licensed, "
                    + "and the saved licence status is Licensed too, so it stays that way offline and after a "
                    + "restart. Plugins such as AutoApps have their own licences and are not covered.");
        } else {
            page.info("Premium", () -> "Unlocked");
        }
        return page;
    }

    private static SettingsActivity.Page appearance(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Appearance", IconDrawable.PALETTE);
        page.toggle("AMOLED black", "Real black instead of dark grey in dark mode. AMOLED screens switch black "
                + "pixels off, which saves battery. Restart Splitwise to apply.", new SettingsActivity.Toggle() {
            public boolean get() {
                return JigarSwitches.get(context, "amoled_black");
            }

            public void set(boolean on) {
                JigarSwitches.set(context, "amoled_black", on);
            }
        }, true);
        page.toggle("Material You", "Dark mode takes the neutral colours Android derives from your wallpaper "
                + "instead of Splitwise's greys. Android 12 and newer. With AMOLED black also on, backgrounds stay "
                + "black and cards take the wallpaper's tone. Restart Splitwise to apply.", new SettingsActivity.Toggle() {
            public boolean get() {
                return JigarSwitches.get(context, "material_you");
            }

            public void set(boolean on) {
                JigarSwitches.set(context, "material_you", on);
            }
        }, false);
        return page;
    }

    private static SettingsActivity.Page calls(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Calls", IconDrawable.PHONE);
        page.toggle("Hide after-call screen", "Skips the screen Truecaller shows when a call ends, for contacts "
                + "and unknown numbers. Off: Truecaller decides, as usual.", new SettingsActivity.Toggle() {
            public boolean get() {
                return JigarSwitches.get(context, "hide_after_call");
            }

            public void set(boolean on) {
                JigarSwitches.set(context, "hide_after_call", on);
            }
        });
        page.info("Caller ID", () -> "Unchanged - the popup still shows who is calling");
        return page;
    }

    /** Truecaller's bottom bar: one switch per tab. Truecaller builds the bar when it starts, so a change offers a restart. */
    private static SettingsActivity.Page truecallerTabs(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Tabs", IconDrawable.PHONE_NAV);
        String flag = "app.jigar.menu.tctabs";
        imoToggle(context, page, flag, "Hide Premium tab", "Off: the tab comes back.",
                app.jigar.extension.TruecallerTabs.PREMIUM_KEY, true);
        imoToggle(context, page, flag, "Hide Assistant tab", "Off: the tab comes back.",
                app.jigar.extension.TruecallerTabs.ASSISTANT_KEY, true);
        imoToggle(context, page, flag, "Hide Scam feed tab", "Off: the tab comes back.",
                app.jigar.extension.TruecallerTabs.SCAM_FEED_KEY, true);
        imoToggle(context, page, flag, "Hide Family tab", "Off: the tab comes back.",
                app.jigar.extension.TruecallerTabs.FAMILY_KEY, true);
        imoToggle(context, page, flag, "Hide Invite tab", "Off: the tab comes back.",
                app.jigar.extension.TruecallerTabs.INVITE_KEY, true);
        imoToggle(context, page, flag, "Hide Messages tab", "For people who use another SMS app. Off: the tab "
                + "comes back.", app.jigar.extension.TruecallerTabs.MESSAGES_KEY, false);
        imoToggle(context, page, flag, "Always show You tab", "Keeps the You tab even when Truecaller's own "
                + "experiment turns it off. Off: Truecaller decides.", app.jigar.extension.TruecallerTabs.YOU_KEY, false);
        page.info("Calls", () -> "Always kept. At least two tabs always stay.");
        return page;
    }

    /** Truecaller's profile switches, shown at the top of Privacy (as LinkedIn's anonymous viewing is). */
    private static void profileRows(Context context, SettingsActivity.Page page) {
        page.toggle("Anonymous profile viewing", "Opening someone's profile does not tell them you looked. "
                + "Off: Truecaller reports the view, as usual.", new SettingsActivity.Toggle() {
            public boolean get() {
                return JigarSwitches.get(context, "anonymous_profile_view");
            }

            public void set(boolean on) {
                JigarSwitches.set(context, "anonymous_profile_view", on);
            }
        });
        page.toggle("Anonymous search", "Searching someone's number does not tell them you searched. "
                + "Off: Truecaller reports the search, as usual.", new SettingsActivity.Toggle() {
            public boolean get() {
                return JigarSwitches.get(context, "anonymous_search");
            }

            public void set(boolean on) {
                JigarSwitches.set(context, "anonymous_search", on);
            }
        });
    }

    private static SettingsActivity.Page player(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Player", IconDrawable.STAR);
        if (on(context, "app.jigar.menu.license")) {
            page.info("MX Player Pro", () -> "Licensed - the Google Play check is skipped");
        }
        if (on(context, "app.jigar.menu.codec")) {
            page.info("All codecs", () -> "Built in - MX Player's own decoder is replaced by the 1.87.0 codec pack, "
                    + "so AC3, E-AC3, DTS, DTS-HD, TrueHD and MLP audio play");
            page.info("Check", () -> "MX Player \u203a Settings \u203a Decoder \u203a Custom codec reads 1.87.0");
        }
        return page;
    }

    /** Google Photos: what a share carries. Read at every share, so a change applies at once. */
    private static SettingsActivity.Page photosSharing(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Sharing", IconDrawable.SHIELD);
        page.toggle("Clean shares", "Photos you share go out without metadata, like MIUI's share: no location, and with "
                + "\"Remove all details\" no camera, date or other details either. Only the copy that is sent; your "
                + "originals keep everything. Links lose tracking parameters.", new SettingsActivity.Toggle() {
            public boolean get() {
                return JigarSwitches.get(context, app.jigar.extension.PhotosCleanShare.SWITCH);
            }

            public void set(boolean on) {
                JigarSwitches.set(context, app.jigar.extension.PhotosCleanShare.SWITCH, on);
            }
        }, false);
        page.toggle("Remove all details", "On: location, camera, date and every other detail are removed (the photo "
                + "stays upright). Off: only the location is removed.", new SettingsActivity.Toggle() {
            public boolean get() {
                return app.jigar.extension.PhotosCleanShare.allMetadata(context);
            }

            public void set(boolean on) {
                app.jigar.extension.PhotosCleanShare.setAllMetadata(context, on);
            }
        }, false);
        page.info("Formats", () -> "JPEG photos are cleaned without losing quality; Motion Photos go out as still "
                + "photos. PNG and WebP lose their location. HEIC photos and videos go out unchanged.");
        page.info("Not covered", () -> "Sharing as a Google Photos link or into a shared album sends Google's copy; "
                + "use Photos \u203a Settings \u203a Sharing \u203a Remove geo location for those.");
        return page;
    }

    private static SettingsActivity.Page backup(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Backup", IconDrawable.CLOUD);
        if (context instanceof SettingsActivity) {
            SettingsActivity screen = (SettingsActivity) context;
            if (on(context, "app.jigar.menu.backupdoctor") || on(context, "app.jigar.menu.storageaudit")) {
                page.shown("Backup & storage", () -> {
                    int moving = 0;
                    for (app.jigar.extension.PhotosFreeMove.Job j : app.jigar.extension.PhotosFreeMove.snapshot(context)) {
                        if (j.state < app.jigar.extension.PhotosFreeMove.DONE) moving++;
                    }
                    return moving > 0 ? "Making " + moving + " photos free \u00b7 open to see progress"
                            : "What is backed up, what uses your Google storage, and making charged photos free";
                }, () -> screen.openPhotosPage(SettingsActivity.STORAGE), SettingsActivity.YES);
                page.toggle("Keep a copy on the phone", "When a photo that is on this phone is made free: on, the free "
                        + "copy stays on the phone in the old folder with the old name; off, it stays only in Google "
                        + "Photos (like Free up space).", new SettingsActivity.Toggle() {
                    public boolean get() {
                        return JigarSwitches.get(context, app.jigar.extension.PhotosFreeMove.KEEP);
                    }

                    public void set(boolean on) {
                        JigarSwitches.set(context, app.jigar.extension.PhotosFreeMove.KEEP, on);
                    }
                });
            }
        }
        if (on(context, "app.jigar.menu.pixelspoof")) {
            page.toggle("Unlimited backup (Pixel XL)", "Photos reads this phone as a Pixel XL, the device with unlimited "
                    + "original-quality backup that does not count towards your Google storage. Off: the phone answers "
                    + "as itself again and uploads count as usual.", new SettingsActivity.Toggle() {
                public boolean get() {
                    return JigarSwitches.get(context, "pixel_spoof");
                }

                public void set(boolean on) {
                    JigarSwitches.set(context, "pixel_spoof", on);
                }
            }, true);
            page.info("Check", () -> "Photos \u203a Settings \u203a Backup should read \"unlimited photos & videos at no charge\"");
            page.info("Uploads", () -> "Every upload says Pixel XL (Google marlin), so Google marks it free: swipe up on a "
                    + "newly backed-up photo and it reads \"doesn't take up space in your account storage\". "
                    + "Switch changes apply after restarting Photos");
        }
        if (on(context, "app.jigar.menu.dcimcamera")) {
            page.toggle("Only real camera photos count as Camera", "Photos treats everything under DCIM as Camera, "
                    + "so screenshots and other apps' DCIM folders upload with it. On: only DCIM/Camera counts, and "
                    + "the rest become normal folders you choose in Photos \u203a Backup \u203a Backup device folders. "
                    + "Off: Photos' own rule.", new SettingsActivity.Toggle() {
                public boolean get() {
                    return JigarSwitches.get(context, "photos_camera_only");
                }

                public void set(boolean on) {
                    JigarSwitches.set(context, "photos_camera_only", on);
                }
            }, false);
        }
        if (on(context, "app.jigar.menu.removable")) {
            page.toggle("Back up SD card and USB photos", "Off: photos on an SD card or USB drive show in Photos (view, "
                    + "share, edit a copy) but are never backed up, even DCIM on the card. On: Photos' own rules again, "
                    + "so camera folders and folders you pick are backed up.", new SettingsActivity.Toggle() {
                public boolean get() {
                    return app.jigar.extension.PhotosRemovable.backupOn(context);
                }

                public void set(boolean on) {
                    app.jigar.extension.PhotosRemovable.setBackup(context, on);
                }
            }, false);
            page.info("SD card and USB", () -> {
                java.util.List<app.jigar.extension.PhotosRemovable.Volume> volumes = app.jigar.extension.PhotosRemovable.volumes(context);
                if (volumes.isEmpty()) return "None connected";
                StringBuilder out = new StringBuilder();
                for (app.jigar.extension.PhotosRemovable.Volume v : volumes) {
                    if (out.length() > 0) out.append("\n");
                    out.append(v.name).append(": ");
                    if (v.indexed) {
                        out.append(v.photos).append(" photos, ").append(v.videos).append(" videos in Photos")
                                .append(app.jigar.extension.PhotosRemovable.backupOn(context) ? "" : ", not backed up");
                    } else {
                        out.append("Android has not indexed this drive, so Photos cannot show it");
                    }
                }
                return out.toString();
            });
        }
        if (on(context, "app.jigar.menu.pixelspoof")) {
            page.info("Not covered", () -> "Creations Google renders on its servers (memories, collages) still use your quota");
        }
        return page;
    }


    private static SettingsActivity.Page privacy(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Privacy", IconDrawable.SHIELD);
        if (context.getPackageName().startsWith("com.truecaller") && on(context, "app.jigar.menu.anonview")) {
            profileRows(context, page);
        }
        if (context.getPackageName().startsWith("com.imo.android.imoimhd")) {
            imoToggle(context, page, "app.jigar.menu.screenshots", "Allow screenshots",
                    "Screenshots and screen recording work everywhere in IMO, including protected chat media and "
                            + "profile photos. Off: IMO blocks them where it normally does.", "imo_screenshots", true);
        }
        if (on(context, "app.jigar.menu.proads")) page.info("Pro ads and upsells", () -> "Hidden");
        // An app's own Hide ads patch (Truecaller, Doc Scanner) or the universal one: either removes them.
        // Only what is applied is listed, as on LinkedIn; Patch status shows what is not applied.
        if (on(context, "app.jigar.menu.hideads") || on(context, "app.jigar.menu.ads")) {
            page.info("Ads", () -> "Removed");
        }
        if (on(context, "app.jigar.menu.analytics")) page.info("Analytics and crash reporting", () -> "Turned off");
        if (on(context, "app.jigar.menu.adid")) page.info("Advertising ID", () -> "Removed");
        return page;
    }

    private static SettingsActivity.Page signIn(boolean truecaller) {
        SettingsActivity.Page page = new SettingsActivity.Page(truecaller ? "Sign-in & backup" : "Sign-in",
                IconDrawable.KEY);
        page.info("Google sign-in", () -> "Through MicroG-RE");
        if (truecaller) page.info("Google Drive backup", () -> "Through MicroG-RE");
        page.info("How to use it", () -> "Install MicroG-RE, add your Google account there, then sign in here.");
        return page;
    }

    private static SettingsActivity.Page clone(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Clone", IconDrawable.COPY);
        page.info("Package", context::getPackageName);
        page.info("Installed", () -> "Next to the original app, which stays untouched");
        return page;
    }

    private static boolean on(Context context, String flag) {
        return MenuInfo.on(context, flag);
    }

    /** Chess.com: single clean, zero-bloat Stockfish 19 HUD page inside Jigar Morphe. */
    private static SettingsActivity.Page chessPage(final Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Stockfish 19", IconDrawable.EXTENSION);
        page.info("Engine", () -> app.jigar.extension.ChessOverlay.statusSummary(context));
        page.toggle("Enable HUD",
                "Shows Stockfish 19 best-move arrow and compact floating readout on the board.",
                new SettingsActivity.Toggle() {
                    @Override public boolean get() { return app.jigar.extension.ChessPrefs.enabled(context); }
                    @Override public void set(boolean v) {
                        app.jigar.extension.ChessPrefs.setEnabled(context, v);
                        app.jigar.extension.ChessOverlay.triggerReanalyze();
                    }
                });
        page.shown("Strength", () -> app.jigar.extension.ChessPrefs.powerTierLabel(context),
                () -> app.jigar.extension.ChessPages.cyclePowerTier(context), () -> true);
        page.toggle("Skip opponent's turn",
                "Only calculate on your turn to save CPU and battery.",
                new SettingsActivity.Toggle() {
                    @Override public boolean get() { return app.jigar.extension.ChessPrefs.onlyMyTurn(context); }
                    @Override public void set(boolean v) {
                        app.jigar.extension.ChessPrefs.setOnlyMyTurn(context, v);
                        app.jigar.extension.ChessOverlay.triggerReanalyze();
                    }
                });
        page.shown("Playing color", () -> app.jigar.extension.ChessPages.playingColorLabel(context),
                () -> app.jigar.extension.ChessPages.cyclePlayingColor(context), () -> true);
        page.shown("Theme", () -> app.jigar.extension.ChessPrefs.theme(context),
                () -> app.jigar.extension.ChessPages.cycleTheme(context), () -> true);
        page.toggle("Keep screen awake", "Prevents display timeout while a board is open.",
                new SettingsActivity.Toggle() {
                    @Override public boolean get() { return app.jigar.extension.ChessPrefs.keepScreenOn(context); }
                    @Override public void set(boolean v) {
                        app.jigar.extension.ChessPrefs.setKeepScreenOn(context, v);
                        app.jigar.extension.ChessOverlay.refreshVisibility();
                    }
                });
        page.act("Open Stockfish controls", "Good / Best / Beast presets, turn filter & appearance.",
                () -> app.jigar.extension.ChessPages.openCustomizer(context));
        page.act("Copy FEN", "Copies the current board position FEN to clipboard.",
                () -> app.jigar.extension.ChessPages.copyFen(context));
        page.act("Copy PGN", "Copies the tracked game moves as PGN to clipboard.",
                () -> app.jigar.extension.ChessPages.copyPgn(context));
        page.act("Reset HUD position", "Moves the floating readout back to its default corner.",
                () -> app.jigar.extension.ChessPages.resetHudPos(context));
        return page;
    }

    /** Gemini: live switches for web tools, all-region unlocks, media generation, mode picker, and clean UI. */
    private static SettingsActivity.Page geminiPage(Context context) {
        SettingsActivity.Page page = new SettingsActivity.Page("Gemini", IconDrawable.EXTENSION);
        imoToggle(context, page, "app.jigar.menu.geminiweb", "Web features",
                "Canvas, Deep Research, Deep Zoom, Scheduled Actions, Projects, Storybook, Learning Mode, Temp Chat & Agent Mode.",
                app.jigar.extension.GeminiFlags.GROUP_WEB, true);
        imoToggle(context, page, "app.jigar.menu.geminiregion", "All-region unlock",
                "Personal Context, Memory Page, Saved Info, Imports, Notebooks, Gems & Skills, Live Translation, Likeness & no upload caps.",
                app.jigar.extension.GeminiFlags.GROUP_REGION, true);
        imoToggle(context, page, "app.jigar.menu.geminimedia", "Media generation tools",
                "Image templates & styles, Video Gen, Music Gen, Audio Overview, Podcasts & Video Trimmer.",
                app.jigar.extension.GeminiFlags.GROUP_MEDIA, true);
        imoToggle(context, page, "app.jigar.menu.geminimodepicker", "Mode picker",
                "Shows the model/mode picker in both the chat header and composer bar on mobile.",
                app.jigar.extension.GeminiFlags.GROUP_MODE_PICKER, true);
        imoToggle(context, page, "app.jigar.menu.geminiclean", "Hide disclaimers & upsells",
                "Hides bottom AI disclaimer banners, upgrade prompts, and deprecation banners.",
                app.jigar.extension.GeminiFlags.GROUP_CLEAN, true);
        return page;
    }
}
