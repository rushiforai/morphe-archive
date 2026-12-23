"use strict";
const h = require("../harness.js");
const { open, ok } = h;

module.exports = [
  {
    name: "dec20-patches-live-rows-and-values-without-stories",
    report: "Dec 20: new Morphe settings lost their page in localised builds, and new choices lacked a New badge or offered an unrelated preview.",
    async run() {
      const nav = { type: "boolean", default: false, screenTitle: "Général", subScreenTitle: "Barre de navigation" };
      const meta = {
        morphe_hide_shorts_button: { ...nav, title: "Masquer Shorts" },
        morphe_test_live_nav: { ...nav, title: "Nouvelle option" },
        morphe_test_live_sub: { ...nav, title: "Nouvelle section", subScreenTitle: "Un nouvel écran" },
        morphe_test_live_feed: { ...nav, title: "Fresh option", screenTitle: "Feed", subScreenTitle: "" },
        morphe_test_live_action: { ...nav, type: "action", title: "Launch native editor" },
        morphe_feed_card_layout: { type: "enum", default: "DEFAULT", title: "Style", screenTitle: "Accueil", entries: [["Default", "DEFAULT"], ["Experimental", "EXPERIMENTAL"]] },
      };
      const values = Object.fromEntries(Object.entries(meta).filter(([, m]) => m.type !== "action").map(([k, m]) => [k, m.default]));
      const { ctx, p, errors } = await open("app/index.html", { touch: true, ...h.fakeApp({ values, meta }) });
      try {
        const r = await p.evaluate(() => {
          const nav = "morphe_test_live_nav", sub = "morphe_test_live_sub", feed = "morphe_test_live_feed", layout = "morphe_feed_card_layout";
          return {
            nav: sectionOf(nav) === sectionOf("morphe_hide_shorts_button") && PREF[nav].subScreen === "morphe_navigation_bar_screen",
            parent: PREF[sub].screen === "GENERAL" && !PREF[sub].subScreen && sectionOf(sub) !== "misc",
            feed: PREF[feed].screen === "FEED",
            plain: isNewKey(nav) && newKeys().includes(nav) && unsupported(nav) && !newOrigin(nav),
            action: !unsupported("morphe_test_live_action"),
            newValue: isNewVal(layout, "EXPERIMENTAL") && unsupported(layout, "EXPERIMENTAL") && !hintOk(layout, "EXPERIMENTAL"),
            known: !isNewVal(layout, "DEFAULT") && !unsupported(layout, "DEFAULT") && hintOk(layout, "DEFAULT"),
          };
        });
        ok(Object.values(r).every(Boolean), JSON.stringify(r));
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    },
  },
  {
    name: "dec20-patches-release-age-is-independent-of-story-support",
    report: "Dec 20: a New badge expiring must not turn an unreviewed setting or value into a supported preview.",
    async run() {
      const { ctx, p, errors } = await open("app/index.html", { touch: true, ...h.fakeApp({ values: { morphe_feed_card_layout: "DEFAULT" }, meta: {
        morphe_feed_card_layout: { type: "enum", default: "DEFAULT", title: "Layout" },
      } }) });
      try {
        const r = await p.evaluate(() => {
          const k = "morphe_feed_card_layout", v = "CARDS_WITH_AVATAR_GLOW", fresh = "morphe_test_expired";
          PREF[fresh] = { key: fresh, type: "boolean", widget: "SwitchPreference" };
          CAT.newSince.keys.push(fresh);
          newFresh = () => false;
          newOf = null;
          return {
            expired: !isNewKey(fresh) && !isNewVal(k, v),
            plain: unsupported(fresh) && unsupported(k, v) && !hintOk(k, v),
            defaultOK: !unsupported(k, "DEFAULT") && hintOk(k, "DEFAULT"),
            drawn: hintOk("morphe_searchbar_type", "WIDE"),
          };
        });
        ok(Object.values(r).every(Boolean), JSON.stringify(r));
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    },
  },
];
