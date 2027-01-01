var Ti = (e, t) => () => (t || e((t = {
    exports: {}
}).exports, t), t.exports);
import {
    B as X,
    a0 as Tt,
    ah as Bs,
    C as K,
    r as f,
    c as u,
    o as a,
    f as k,
    d as p,
    b as h,
    w as y,
    a as o,
    F as I,
    h as N,
    i as $,
    t as d,
    T as O,
    n as A,
    l as Ce,
    p as ae,
    v as Fe,
    _ as Q,
    X as Ci,
    j as _,
    U as zt,
    k as q,
    m as U,
    R as Vt,
    q as bt,
    J as Ws,
    al as os,
    a4 as kt,
    a1 as Be,
    am as Si
} from "./vendor-Em-S4C9I.js";
import {
    A as B,
    q as pe,
    di as wt,
    af as Ct,
    dj as as,
    a6 as Us,
    l as Pi,
    v as R,
    h as Z,
    dn as Oi,
    dl as Mi,
    P as Ae,
    dp as Ii,
    X as We,
    bP as W,
    f as Ve,
    bG as Ai,
    bw as $t,
    a3 as lt,
    S as G,
    bF as te,
    e as ce,
    dN as Ei,
    dO as Yt,
    d3 as _i,
    ce as Di,
    dP as js,
    F as Fs,
    C as Li,
    bV as rs,
    O as ls,
    D as zs,
    c_ as Ri,
    ar as Vs,
    ah as qi,
    au as Ni,
    dd as Hi,
    bB as Bi,
    K as F,
    u as Wi,
    du as Ue,
    dD as Ui,
    Y as Ee,
    b0 as me,
    g as xt,
    dQ as ji,
    d2 as Fi,
    d as Te,
    aV as se,
    cd as Wt,
    b9 as x,
    aw as dt,
    dR as us,
    dS as ds,
    cT as hs,
    aU as ps,
    dT as Ut,
    cb as zi,
    r as Gt,
    cn as Me,
    Z as Xt,
    dI as Kt,
    dU as cs,
    ca as Qt,
    dV as Vi,
    dW as Ys,
    d0 as H,
    dr as ms,
    dX as Yi,
    t as Gs,
    I as Xs,
    bS as Gi,
    c as St,
    aq as Xi,
    ag as Ki,
    dh as Qi,
    ac as Jt,
    dm as Ji,
    a2 as es,
    dH as fs,
    bU as gs,
    dY as Pt,
    $ as Zi,
    dZ as ht,
    ba as Ks,
    d_ as xi,
    d$ as Ye,
    d8 as Qs,
    e0 as en,
    dA as j,
    e1 as vs,
    e2 as ys,
    cr as ws,
    bv as bs,
    bb as ks,
    bE as $s,
    o as Ts,
    be as Cs,
    bd as Ss,
    an as Ot,
    dL as tn,
    e3 as sn,
    b as nn,
    bl as on,
    bR as Ps,
    dw as Os,
    br as an,
    bQ as rn,
    by as Ms,
    bx as ln,
    aS as un,
    bi as dn,
    e4 as hn,
    e5 as Mt,
    e6 as Js,
    e7 as Zs,
    e8 as xs,
    e9 as pn,
    ea as ei,
    eb as ti,
    a as z
} from "./itemids-Dv7CypPg.js";
import {
    p as J,
    c as ne,
    K as Ge,
    L as ze,
    T as P,
    P as T,
    N as pt,
    O as si,
    J as ii,
    W as ct,
    s as Is,
    Q as As,
    a as ee,
    S as cn,
    R as mn,
    d as fn,
    U as gn,
    V as vn,
    X as yn,
    w as jt,
    Y as je,
    Z as ut,
    _ as wn,
    r as bn,
    $ as Es,
    a0 as ni,
    a1 as _s,
    A as kn
} from "./touch-manager-B3kKWPpQ.js";
var Ac = Ti((Kc, Ie) => {
    (function() {
        try {
            var e = typeof window < "u" ? window : typeof global < "u" ? global : typeof globalThis < "u" ? globalThis : typeof self < "u" ? self : {};
            e.SENTRY_RELEASE = {
                id: "e7a89f8562fd90de33e32889d1bee56355e48c87"
            }
        } catch {}
    })();
    try {
        (function() {
            var e = typeof window < "u" ? window : typeof global < "u" ? global : typeof globalThis < "u" ? globalThis : typeof self < "u" ? self : {},
                t = new e.Error().stack;
            t && (e._sentryDebugIds = e._sentryDebugIds || {}, e._sentryDebugIds[t] = "379b08e9-e63d-4407-bf83-2e87381850c7", e._sentryDebugIdIdentifier = "sentry-dbid-379b08e9-e63d-4407-bf83-2e87381850c7")
        })()
    } catch {}
    var $n = Object.getOwnPropertyDescriptor,
        Tn = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? $n(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = l(n) || n);
            return n
        };
    let Zt = class extends X {
        constructor() {
            super(...arguments), this.version = window.APP_VERSION, this.scene = "title", this.email = "", this.logincode = "", this.loading = !1, this.helpOpen = !1, this.currentError = "", this.needsLanguage = localStorage.getItem("lang") == null, this.playerTokens = null, this.LANGUAGES = B.LANGUAGES_EXPANDED, this.EARLY_ACCESS = B.EARLY_ACCESS
        }
        get hasPlayerTokens() {
            return this.playerTokens && Object.keys(this.playerTokens).length > 0
        }
        loadPlayerTokens() {
            this.playerTokens = pe.getTokens()
        }
        get sortedPlayerTokens() {
            const t = Object.values(this.playerTokens).map(r => r.uuid),
                s = [],
                i = wt.get();
            i.filter(r => t.includes(r)).forEach(r => {
                s.push([!0, this.playerTokens[r]])
            });
            const n = Object.entries(this.playerTokens).filter(([r, l]) => !i.includes(r)).map(([r, l]) => [!1, l]);
            return [].concat(s, n)
        }
        created() {
            this.loadPlayerTokens(), this.needsLanguage && (this.scene = "lang")
        }
        mounted() {
            this.connectGame(), Tt("Title", {}), Ct.play("title", !0), this.signals.on(as, this.loadPlayerTokens)
        }
        unmounted() {
            this.signals.off(as, this.loadPlayerTokens)
        }
        connectGame() {
            var t;
            (t = Us) == null || t.connectGame()
        }
        setLanguage(t) {
            Pi(t.key), localStorage.setItem("lang", t.key), this.changeScene("title")
        }
        changeScene(t) {
            this.scene = null, console.log("Changing scene to " + t), setTimeout(() => {
                this.scene = t
            }, 500)
        }
        newGame() {
            this.scene = null, setTimeout(() => {
                R.scene = "newgame"
            }, 1e3)
        }
        submitRecoveryEmail() {
            if (!this.email) {
                this.currentError = this.$i18n.t("Please complete all fields");
                return
            }
            this.loading = !0, Z(Oi, {
                email: this.email
            }).then(t => {
                this.loading = !1, t.data.success && this.changeScene("logincode")
            })
        }
        activateToken(t) {
            let s = pe.getDeviceId(),
                i = {
                    token: t.token,
                    d: s,
                    c: Bs.HmacSHA512(t.token + s, B.S).toString()
                };
            this.loading = !0, Z(Mi, i).then(n => {
                n.data.success ? (pe.put(n.data.sessionid), R.scene = "world", this.signals.send(Ae)) : n.data.forget && (pe.forgetPlayerToken(t), this.loading = !1, this.loadPlayerTokens())
            })
        }
        submitRecoveryCode() {
            if (!this.logincode) {
                this.currentError = this.$i18n.t("Please enter a valid recovery code");
                return
            }
            this.loading = !0, Z(Ii, {
                logincode: this.logincode,
                d: pe.getDeviceId()
            }).then(t => {
                if (this.loading = !1, t.data.success) {
                    for (const s of t.data.result) pe.putPlayerWithToken(s);
                    this.loadPlayerTokens(), this.changeScene("load"), this.showMessage(this.$i18n.t("Recovery code activated"))
                } else this.showError(t.data.message)
            })
        }
        toggleFavourite(t) {
            wt.get().includes(t.uuid) ? wt.remove(t.uuid) : wt.add(t.uuid), this.loadPlayerTokens()
        }
    };
    Zt = Tn([K], Zt);
    const Cn = {
            class: "avalon-title-screen"
        },
        Sn = {
            key: 0,
            class: "avalon-title-tab"
        },
        Pn = {
            class: "language-wrap"
        },
        On = ["onClick"],
        Mn = {
            key: 0,
            class: "language-meta"
        },
        In = {
            key: 0,
            class: "avalon-title-tab"
        },
        An = {
            class: "avalon-title-title"
        },
        En = {
            class: "avalon-title-menu"
        },
        _n = {
            key: 1,
            class: "avalon-title-footer"
        },
        Dn = {
            key: 0,
            class: "avalon-title-tab"
        },
        Ln = {
            key: 0,
            class: "avalon-title-tab"
        },
        Rn = ["onClick"],
        qn = {
            class: "load-game-option-sprite"
        },
        Nn = {
            class: "load-game-option-name"
        },
        Hn = {
            class: "load-game-option-meta"
        },
        Bn = ["onClick"],
        Wn = {
            key: 0,
            class: "avalon-title-tab"
        },
        Un = {
            class: "form"
        },
        jn = {
            key: 0,
            class: "errors"
        },
        Fn = {
            class: "form-row"
        },
        zn = ["placeholder"],
        Vn = {
            class: "buttons-flex"
        },
        Yn = {
            class: "text-center"
        },
        Gn = {
            class: "form"
        },
        Xn = {
            key: 0,
            class: "errors"
        },
        Kn = {
            class: "pane padded"
        },
        Qn = {
            class: "form-row"
        },
        Jn = ["placeholder"],
        Zn = {
            class: "button-rail"
        };

    function xn(e, t, s, i, n, r) {
        const l = f("top-loader"),
            c = f("sprite"),
            g = f("language-selector"),
            w = f("orna-footer"),
            v = f("btn"),
            E = f("help");
        return a(), u("div", Cn, [e.loading ? (a(), k(l, {
            key: 0
        })) : p("", !0), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.scene == "lang" ? (a(), u("div", Sn, [o("div", Pn, [(a(!0), u(I, null, N((e.LANGUAGES ?? []).filter(m => m.enabled), m => (a(), u("div", {
                class: "language",
                onClick: C => e.setLanguage(m),
                key: m.key
            }, [h(c, {
                src: m.icon
            }, null, 8, ["src"]), o("div", null, [$(d(m.name), 1), m.meta ? (a(), u("div", Mn, d(m.meta), 1)) : p("", !0)])], 8, On))), 128))])])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.scene == "title" ? (a(), u("div", In, [o("div", An, [t[12] || (t[12] = o("div", {
                class: "avalon-logo-outer"
            }, [o("div", {
                class: "avalon-logo-background"
            }), o("div", {
                class: "avalon-logo-foreground"
            })], -1)), o("div", En, [o("div", {
                class: "avalon-title-menu-button",
                onClick: t[0] || (t[0] = (...m) => e.newGame && e.newGame(...m))
            }, d(e.$t("New game")), 1), o("div", {
                class: A(["avalon-title-menu-button", {
                    "avalon-title-menu-button-disabled": !e.hasPlayerTokens
                }]),
                onClick: t[1] || (t[1] = m => e.changeScene("load"))
            }, d(e.$t("Load game")), 3), o("div", {
                class: "avalon-title-menu-button",
                onClick: t[2] || (t[2] = m => e.changeScene("recover"))
            }, d(e.$t("Recover character")), 1), t[11] || (t[11] = o("hr", null, null, -1)), h(g)])])])) : p("", !0)]),
            _: 1
        }), e.scene == "title" ? (a(), u("div", _n, [t[13] || (t[13] = o("div", null, "© Northern Forge Studios", -1)), o("div", null, "v" + d(e.version), 1)])) : p("", !0), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.scene == "new" ? (a(), u("div", Dn)) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.scene == "load" ? (a(), u("div", Ln, [h(w, {
                onOnClick: t[3] || (t[3] = m => e.changeScene("title"))
            }), (a(!0), u(I, null, N(e.sortedPlayerTokens, ([m, C]) => (a(), u("div", {
                class: "load-game-option",
                onClick: L => e.activateToken(C)
            }, [o("div", qn, [h(c, {
                src: C.sprite
            }, null, 8, ["src"])]), o("div", null, [o("div", Nn, d(C.username), 1), o("div", Hn, d(C.job) + " • " + d(e.$t("Level")) + " " + d(C.level), 1)]), e.sortedPlayerTokens.length >= 3 ? (a(), u("div", {
                key: 0,
                class: "load-game-option-action",
                onClick: Ce(L => e.toggleFavourite(C), ["stop"])
            }, [m ? (a(), k(c, {
                key: 1,
                class: "sprite-32 favourited",
                src: "img/icons/heart.png"
            })) : (a(), k(c, {
                key: 0,
                class: "sprite-32 unfavourited",
                src: "img/icons/heart_outline.png"
            }))], 8, Bn)) : p("", !0)], 8, Rn))), 256))])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.scene == "recover" ? (a(), u("div", Wn, [o("div", Un, [e.currentError ? (a(), u("div", jn, d(e.currentError), 1)) : p("", !0), o("article", null, d(e.$t("Enter your email address or username below. An email will be sent to the character's email address containing a code to recover your character.")), 1), o("div", Fn, [ae(o("input", {
                type: "text",
                "onUpdate:modelValue": t[4] || (t[4] = m => e.email = m),
                placeholder: e.$t("Username or email address")
            }, null, 8, zn), [
                [Fe, e.email]
            ])]), o("div", Vn, [h(v, {
                onOnClick: t[5] || (t[5] = m => e.changeScene("logincode")),
                "is-block": "",
                "is-large": ""
            }, {
                default: y(() => [$(d(e.$t("Enter a code")), 1)]),
                _: 1
            }), h(v, {
                onOnClick: e.submitRecoveryEmail,
                disabled: e.loading || e.email.length < 4,
                "is-primary": "",
                "is-large": "",
                "is-block": ""
            }, {
                default: y(() => [$(d(e.$t("Submit")), 1)]),
                _: 1
            }, 8, ["onOnClick", "disabled"])])]), t[14] || (t[14] = o("div", {
                class: "spacer"
            }, null, -1)), o("div", Yn, [h(v, {
                onOnClick: t[6] || (t[6] = m => e.helpOpen = !0)
            }, {
                default: y(() => [$(d(e.$t("Get help")), 1)]),
                _: 1
            })]), h(w, {
                onOnClick: t[7] || (t[7] = m => e.changeScene("title"))
            })])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.scene == "logincode" ? (a(), u("div", {
                key: 0,
                class: A(["avalon-title-tab", {
                    "orna-ui-unavailable": e.loading
                }])
            }, [o("div", Gn, [e.currentError ? (a(), u("div", Xn, d(e.currentError), 1)) : p("", !0), o("div", Kn, [o("div", null, d(e.$t("If a character matches the username or email given, an email will be sent to the recovery email address registered to that character.")), 1), t[15] || (t[15] = o("hr", null, null, -1)), o("div", null, d(e.$t("If you do not receive an email, then it is likely that no recovery email was attached to the character. Please reach out to support at for help attaching an email address to a lost character:")) + " help@playorna.com", 1)]), o("article", null, d(e.$t("Enter the character recovery code that your received via email below.")), 1), o("div", Qn, [ae(o("input", {
                type: "text",
                "onUpdate:modelValue": t[8] || (t[8] = m => e.logincode = m),
                ref: "recovery-code",
                placeholder: e.$t("Code")
            }, null, 8, Jn), [
                [Fe, e.logincode]
            ])]), o("div", Zn, [h(v, {
                onOnClick: e.submitRecoveryCode,
                disabled: e.logincode.length != 12 || e.loading,
                "is-primary": "",
                "is-large": "",
                "is-block": ""
            }, {
                default: y(() => [$(d(e.$t("Submit")), 1)]),
                _: 1
            }, 8, ["onOnClick", "disabled"])])]), h(w, {
                onOnClick: t[9] || (t[9] = m => e.changeScene("recover"))
            })], 2)) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.helpOpen ? (a(), k(E, {
                key: 0,
                onOnClose: t[10] || (t[10] = m => e.helpOpen = !1)
            })) : p("", !0)]),
            _: 1
        })])
    }
    const eo = Q(Zt, [
        ["render", xn]
    ]);
    var to = Object.defineProperty,
        so = Object.getOwnPropertyDescriptor,
        gt = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? so(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && to(t, s, n), n
        };
    const Ds = "codex_prompt2";
    let _e = class extends X {
        constructor() {
            super(...arguments), this.localPreferencesStore = We, this.autohealTimeout = null, this.autohealing = !1, this.loading = !1, this.storyStore = W, this.gameContext = Ve, this.astraltreeOpen = !1, this.APP_VERSION = window.APP_VERSION, this.STATIC_URL = B.STATIC_URL, this.APP_CONFIG = B, this.codexPrompt = localStorage.getItem(Ds) == null, this.viewState = R, this.friendStore = Ai, this.shouldShowMonsterHintOverworld = !1
        }
        created() {
            this.registeredReqKeys = new Set([])
        }
        get movementMode() {
            return We.movement
        }
        get clansEnabled() {
            return this.user.level >= this.user.clan_level
        }
        get inTower() {
            var t;
            return !!((t = $t.session) != null && t.tower)
        }
        get town() {
            return J.place && J.place.type == "town" ? J.place : null
        }
        get playerHpPercentage() {
            return (this.user.current_hp / this.user.hp * 100).toFixed(2) + "%"
        }
        get playerManaPercentage() {
            return (this.user.current_mana / this.user.mana * 100).toFixed(2) + "%"
        }
        get unreads() {
            let t = 0;
            return t += lt.unreads.clan || 0, t += lt.unreads.party || 0, t
        }
        get frunreads() {
            let t = 0;
            for (let [s, i] of Object.entries(lt.unreads)) s.startsWith("friend:") && (t += i);
            return t
        }
        openMessages() {
            G.play("click"), R.messageCenterOpen = !0
        }
        openQuests() {
            te.pushIntent("open_quests"), G.play("click"), R.questLogOpen = !0
        }
        openCodex() {
            te.pushIntent("open_codex"), G.play("click"), this.codexPrompt && (this.codexPrompt = !1, localStorage.setItem(Ds, "1")), R.codex = {
                entry: null,
                open: !0
            }
        }
        openAstraltree() {
            G.play("click"), this.astraltreeOpen = !0
        }
        openChat() {
            te.pushIntent("open_chat"), G.play("click"), lt.chatOpen = !0
        }
        openStatus() {
            te.pushIntent("open_status"), G.play("click"), R.statusOpen = !0, ce.emit(Ei)
        }
        openQuickHeal() {
            te.pushIntent("open_quickheal"), G.play("click"), R.quickhealOpen = !0
        }
        openGigaQuickHacks() { //GIGA: Open standalone Quick Hacks menu
            G.play("click"), window.openGigaQuickHacks && window.openGigaQuickHacks()
        }
        resetCamera() {
            ne.resetOffset()
        }
        returnIntent() {
            this.town ? this.signals.send(Yt) : this.inDeepDungeon ? this.signals.send(_i) : $t.session && ($t.session = null, R.scene = R.lastScene)
        }
        openClans() {
            G.play("click"), R.clanOpen = !0
        }
        openTower() {
            R.towerStatusOpen = !0
        }
        openOverview() {
            G.play("click"), te.pushIntent("open_overview"), this.town ? R.townMapOpen = !0 : R.overviewMapOpen = !0
        }
        openRaid(t) {
            t.preventDefault(), R.flags = "raids", R.clanOpen = !0
        }
        openClanGauntlet(t) {
            t.preventDefault(), R.flags = "gauntlet", R.clanOpen = !0
        }
        openClanWar(t) {
            t.preventDefault(), R.flags = "war", R.clanOpen = !0
        }
        resetAutohealAnim() {
            this.$refs.autohealButton && this.$refs.autohealButton.classList.remove("animating")
        }
        startAutoheal(t) {
            t.stopPropagation(), this.autohealTimeout && clearTimeout(this.autohealTimeout), this.$refs.autohealButton.classList.add("animating"), this.autohealTimeout = window.setTimeout(() => {
                G.play("buzz"), this.signals.send(Di), this.autohealing = !0, setTimeout(() => {
                    this.resetAutohealAnim(), this.autohealing = !1
                }, 500)
            }, 1e3)
        }
        stopAutoheal() {
            this.autohealTimeout && clearTimeout(this.autohealTimeout), this.$refs.autohealButton && this.$refs.autohealButton.classList.remove("animating"), this.resetAutohealAnim()
        }
        metaHintClicked(t) {
            this.$emit("clicked-metahint", t)
        }
        registerIfNewReqHint(t) {
            return this.registeredReqKeys.has(t.req_key) ? !1 : (this.registeredReqKeys.add(t.req_key), !0)
        }
        updated() {
            this.registeredReqKeys.clear()
        }
        get questMonstersSprite() {
            return js(W.metaHints.map(s => {
                if (s.req_meta_hint.cls_key == "monsters") return s.req_meta_hint
            }).filter(s => s && s.amount.num_acquired < s.amount.num_required).map(s => s.monster_sprite))[0]
        }
        isValidTimeToShowReturnTour() {
            var s;
            return this.town ? this.$refs.leaveAreaBtn == null ? (console.log("no leave area button", (s = this.$refs.leaveAreaBtn) == null ? void 0 : s.toString()), !1) : W.metaHints.filter(i => i.town_hint && i.town_hint.town_id == this.town.uuid).length > 0 ? (console.log("at least one quest for this town"), !1) : !0 : (console.log("no town"), !1)
        }
        shouldShowEquippingTour() {
            return Fs.perUserGet(this.user, "can-start-tour-equippingring__1", null) != null
        }
    };
    gt([_()], _e.prototype, "user", 2);
    gt([_()], _e.prototype, "place", 2);
    gt([_()], _e.prototype, "autoPathDestination", 2);
    gt([_()], _e.prototype, "inDeepDungeon", 2);
    _e = gt([K], _e);
    const io = Ci(_e),
        no = {
            key: 3,
            class: "beta-banner beta"
        },
        oo = {
            key: 4,
            class: "beta-banner alpha"
        },
        ao = {
            class: "playerbar-top-right"
        },
        ro = {
            key: 0
        },
        lo = {
            class: "playerbar-top-left"
        },
        uo = {
            class: "playerbar-activity-name"
        },
        ho = {
            key: 1,
            class: "playerbar-activity extra-muted"
        },
        po = {
            class: "playerbar-activity-name"
        },
        co = {
            key: 0,
            class: "badge"
        },
        mo = {
            class: "playerbar-activity-meta"
        },
        fo = {
            key: 1,
            class: "badge"
        },
        go = {
            key: 3,
            class: "playerbar-activity extra-muted"
        },
        vo = {
            class: "playerbar-activity-name"
        },
        yo = {
            key: 0,
            class: "badge"
        },
        wo = {
            class: "playerbar-activity-name"
        },
        bo = {
            key: 0,
            class: "badge"
        },
        ko = {
            class: "playerbar-activity-name"
        },
        $o = {
            class: "badge"
        },
        To = {
            class: "playerbar-activity-name"
        },
        Co = {
            class: "playerbar-activity-name"
        },
        So = {
            key: 0,
            class: "playerbar-activity-badge"
        },
        Po = {
            class: "playerbar-activity-name"
        },
        Oo = {
            key: 6,
            class: "playerbar-bottom"
        },
        Mo = {
            class: "playerbar-row"
        },
        Io = {
            key: 0,
            class: "metas"
        },
        Ao = {
            key: 1,
            class: "playerbar-item-name"
        },
        Eo = {
            key: 2,
            class: "playerbar-item-name"
        },
        _o = {
            class: "playerbar-item-name"
        },
        Do = {
            class: "playerbar-item-name"
        },
        Lo = {
            key: 0,
            class: "badge"
        },
        Ro = {
            class: "playerbar-item player",
            id: "player-bar-item-player"
        },
        qo = {
            key: 0,
            class: "anguish-level"
        },
        No = {
            class: "orna-player-bars"
        },
        Ho = {
            class: "hp-bar-inner"
        },
        Bo = {
            class: "mana-bar-inner"
        },
        Wo = {
            class: "playerbar-item-name"
        },
        Uo = {
            class: "playerbar-item-name"
        },
        jo = {
            key: 0,
            class: "playerbar-item-floating-sprite"
        },
        Fo = {
            class: "playerbar-item-name"
        },
        zo = {
            key: 7,
            class: "playerbar-items directional"
        },
        Vo = {
            class: "playerbar-item player"
        },
        Yo = {
            key: 0,
            class: "anguish-level"
        },
        Go = {
            class: "orna-player-bars"
        },
        Xo = {
            class: "hp-bar-inner"
        },
        Ko = {
            class: "mana-bar-inner"
        },
        Qo = {
            key: 0,
            class: "metas"
        },
        Jo = {
            key: 1,
            class: "playerbar-item-name"
        },
        Zo = {
            key: 2,
            class: "playerbar-item-name"
        },
        xo = {
            class: "playerbar-item-name"
        },
        ea = {
            class: "playerbar-item-name"
        },
        ta = {
            class: "playerbar-item-name"
        },
        sa = {
            class: "playerbar-item-name"
        },
        ia = {
            class: "playerbar-item-name"
        };

    function na(e, t, s, i, n, r) {
        const l = f("codex"),
            c = f("layer-selector"),
            g = f("experience-bar"),
            w = f("story-hint"),
            v = f("sprite"),
            E = f("tour"),
            m = f("playericon"),
            C = f("job-favorites-popup"),
            L = f("astraltree");
        return a(), u("div", {
            class: A(["playerbar", {
                unloading: e.viewState.unloading
            }])
        }, [h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.viewState.codex.open ? (a(), k(l, {
                key: 0,
                user: e.user,
                entry: e.viewState.codex.entry,
                onOnClose: t[0] || (t[0] = b => e.viewState.codex = {
                    entry: null,
                    open: !1
                })
            }, null, 8, ["user", "entry"])) : p("", !0)]),
            _: 1
        }), e.user.level >= 75 ? (a(), k(c, {
            key: 0,
            ref: "layerSelector",
            user: e.user
        }, null, 8, ["user"])) : p("", !0), e.user.anguish_karma ? (a(), k(g, {
            key: "anguish",
            levelExp: 0,
            user: e.user,
            nextLevelExp: 100,
            theme: "anguish",
            userExperience: e.user.anguish_karma
        }, null, 8, ["user", "userExperience"])) : e.user.level < 250 ? (a(), k(g, {
            levelExp: e.user.prev_level_experience,
            user: e.user,
            key: "xp",
            nextLevelExp: e.user.next_level_experience,
            userExperience: e.user.experience
        }, null, 8, ["levelExp", "user", "nextLevelExp", "userExperience"])) : p("", !0), e.APP_VERSION.endsWith("beta") ? (a(), u("div", no, "BETA")) : p("", !0), e.APP_VERSION.endsWith("alpha") ? (a(), u("div", oo, "ALPHA")) : p("", !0), h(O, {
            name: "fade"
        }, {
            default: y(() => [e.localPreferencesStore.hints == "on" && e.storyStore.metaHints && e.storyStore.metaHints.length > 0 && e.user ? (a(), u("div", {
                key: 0,
                class: A(["game-hints", {
                    "game-hints-shifted": e.movementMode == "directional"
                }])
            }, [(a(!0), u(I, null, N(e.storyStore.metaHints, (b, V) => (a(), k(w, {
                key: V,
                metahint: b,
                onClickedMetahint: e.metaHintClicked,
                "is-first-req-key": e.registerIfNewReqHint(b),
                onLearnedHintMonsters: t[1] || (t[1] = M => e.shouldShowMonsterHintOverworld = !0),
                userLevel: e.user.level
            }, null, 8, ["metahint", "onClickedMetahint", "is-first-req-key", "userLevel"]))), 128))], 2)) : p("", !0)]),
            _: 1
        }), e.inDeepDungeon ? p("", !0) : (a(), u(I, {
            key: 5
        }, [t[36] || (t[36] = o("div", {
            class: "playerbar-relief playerbar-relief-left playerbar-relief-compact"
        }, null, -1)), t[37] || (t[37] = o("div", {
            class: "playerbar-relief playerbar-relief-right playerbar-relief-compact"
        }, null, -1)), t[38] || (t[38] = o("div", {
            class: "playerbar-relief playerbar-relief-bottom"
        }, null, -1))], 64)), o("div", ao, [e.user.active_items ? (a(), u("div", ro, [(a(!0), u(I, null, N(e.user.active_items, b => (a(), u(I, {
            key: b.id
        }, [b.expires != null || b.stat_factor_progress ? (a(), k(v, {
            key: 0,
            src: b.icon,
            className: ["status", {
                charging: b.stat_factor_progress && b.stat_factor_progress > 0 && b.stat_factor_progress < 100,
                full: b.stat_factor_progress === 100,
                empty: b.stat_factor_progress === 0
            }]
        }, null, 8, ["src", "className"])) : p("", !0)], 64))), 128))])) : p("", !0)]), o("div", lo, [e.town || e.inDeepDungeon ? (a(), u("div", {
            key: 0,
            class: "playerbar-activity leave-area-btn",
            onClick: t[2] || (t[2] = (...b) => e.returnIntent && e.returnIntent(...b)),
            ref: "leaveAreaBtn"
        }, [h(v, {
            src: "img/playerbar/exit.png"
        }), o("div", uo, d(e.$t("Leave Area")), 1), e.user.level > 5 && e.isValidTimeToShowReturnTour() ? (a(), k(E, {
            key: 0,
            id: "returntoworldmap"
        })) : p("", !0)], 512)) : p("", !0), e.user.level < 3 ? (a(), u("div", ho, [h(v, {
            src: "img/useables/plain_lock.png"
        }), o("div", po, d(e.$t("Level")) + " 3", 1)])) : (a(), u("div", {
            key: 2,
            class: "playerbar-activity bigger",
            onClick: t[3] || (t[3] = b => e.viewState.friendsOpen = !0)
        }, [e.friendStore.messages ? (a(), u("div", co, "!")) : p("", !0), h(v, {
            src: "img/friends.png"
        }), o("div", mo, d(e.$filters.numberFormat(e.friendStore.online)), 1), e.frunreads ? (a(), u("div", fo, d(e.$filters.numberFormat(e.frunreads)), 1)) : p("", !0)])), e.user.level < 5 ? (a(), u("div", go, [h(v, {
            src: "img/useables/plain_lock.png"
        }), o("div", vo, d(e.$t("Level")) + " 5", 1), e.unreads ? (a(), u("div", yo, d(e.unreads | e.number - e.format), 1)) : p("", !0)])) : (a(), u(I, {
            key: 4
        }, [e.user.party || e.user.clan || !e.user.settings.regional_chat_off ? (a(), u("div", {
            key: 0,
            class: "playerbar-activity",
            onClick: t[4] || (t[4] = (...b) => e.openChat && e.openChat(...b))
        }, [h(v, {
            src: "img/icons/chat.png"
        }), o("div", wo, d(e.$t("Chat")), 1), e.unreads ? (a(), u("div", bo, d(e.$filters.numberFormat(e.unreads)), 1)) : p("", !0)])) : p("", !0), e.gameContext.inbox > 0 ? (a(), u("div", {
            key: 1,
            class: "playerbar-activity",
            onClick: t[5] || (t[5] = (...b) => e.openMessages && e.openMessages(...b))
        }, [h(v, {
            src: "img/icons/bell.png"
        }), o("div", ko, d(e.$t("Inbox")), 1), o("div", $o, d(e.gameContext.inbox.toLocaleString()), 1)])) : p("", !0)], 64)), e.user.level >= 25 ? (a(), u("div", {
            key: 5,
            class: "playerbar-activity",
            onClick: t[6] || (t[6] = (...b) => e.openCodex && e.openCodex(...b))
        }, [h(v, {
            src: "img/icons/codex.png"
        }), o("div", To, d(e.$t("Codex")), 1)])) : p("", !0), e.user.astraltree_level && e.user.level >= e.user.astraltree_level ? (a(), u("div", {
            key: 6,
            class: "playerbar-activity",
            id: "player-bar-item-astraltree",
            onClick: t[7] || (t[7] = (...b) => e.openAstraltree && e.openAstraltree(...b))
        }, [h(v, {
            src: "img/icons/astraltree.png"
        }), o("div", Co, d(e.$t("Astraltree")), 1), e.gameContext.favorstones > 0 ? (a(), u("div", So, d(e.gameContext.favorstones.toLocaleString()), 1)) : p("", !0)])) : p("", !0), e.user.astraltree_level && e.user.level >= e.user.astraltree_level && !e.user.level_up ? (a(), k(E, {
            key: 7,
            id: "astraltreeunlocked"
        })) : p("", !0), t[39] || (t[39] = o("div", {
            class: "spacer"
        }, null, -1)), ae(o("div", {
            class: "playerbar-activity",
            onClick: t[8] || (t[8] = b => e.$emit("on-resume-auto-path"))
        }, [h(v, {
            src: "img/map_mark.png"
        }), o("div", Po, d(e.$t("Resume Journey")), 1)], 512), [
            [zt, e.autoPathDestination && !e.town]
        ])]), o("div", {
            id: "giga-right-bar",
            style: {
                position: "fixed",
                top: "100px",
                left: "unset",
                right: "0.5rem",
                opacity: 0,
                "pointer-events": "none",
                "text-align": "right",
                "max-width": "40vw"
            }
        }, []), e.movementMode == "classic" ? (a(), u("div", Oo, [o("div", Mo, [e.clansEnabled ? (a(), u("div", {
            key: 0,
            class: A(["playerbar-item", {
                "orna-ui-unavailable": e.inTower
            }]),
            onClick: t[12] || (t[12] = (...b) => e.openClans && e.openClans(...b))
        }, [e.user.clan ? (a(), k(v, {
            key: 0,
            src: e.user.clan.banner.icon
        }, null, 8, ["src"])) : e.clansEnabled ? (a(), k(v, {
            key: 2,
            src: "img/playerbar/clan.png"
        })) : (a(), k(v, {
            key: 1,
            src: "img/useables/plain_lock.png"
        })), e.inTower ? p("", !0) : (a(), u(I, {
            key: 3
        }, [e.user.clan ? (a(), u("div", Io, [e.user.clan && e.user.clan.raid ? (a(), u("div", {
            key: 0,
            onClick: t[9] || (t[9] = (...b) => e.openRaid && e.openRaid(...b))
        }, [h(v, {
            className: "clan-activity-raid",
            src: e.user.clan.raid.sprite
        }, null, 8, ["src"])])) : p("", !0), e.user.clan && e.user.clan.gauntlet ? (a(), u("div", {
            key: 1,
            onClick: t[10] || (t[10] = (...b) => e.openClanGauntlet && e.openClanGauntlet(...b))
        }, [h(v, {
            className: "clan-activity-raid",
            src: e.user.clan.gauntlet.sprite
        }, null, 8, ["src"])])) : p("", !0), e.user.clan.war ? (a(), u("div", {
            key: 2,
            onClick: t[11] || (t[11] = (...b) => e.openClanWar && e.openClanWar(...b))
        }, [h(v, {
            className: "clan-activity-war",
            src: "img/icons/battle.png"
        })])) : p("", !0)])) : e.clansEnabled ? (a(), u("div", Eo, d(e.$t("Kingdoms")), 1)) : (a(), u("div", Ao, d(e.$t("Level")) + " " + d(e.user.clan_level), 1))], 64))], 2)) : (a(), u("div", {
            key: 1,
            class: "playerbar-item",
            id: "player-bar-item-codex",
            onClick: t[13] || (t[13] = (...b) => e.openCodex && e.openCodex(...b))
        }, [h(v, {
            src: "img/icons/codex.png"
        }), o("div", _o, d(e.$t("Codex")), 1)])), o("div", {
            class: "playerbar-item",
            id: "player-bar-item-quests",
            onClick: t[14] || (t[14] = (...b) => e.openQuests && e.openQuests(...b))
        }, [h(v, {
            src: "img/icons/story.png"
        }), o("div", Do, d(e.$t("Quests")), 1), e.gameContext.goals_satisfied > 0 ? (a(), u("div", Lo, d(e.gameContext.goals_satisfied), 1)) : p("", !0)]), h(C, {
            "long-press": "",
            user: e.user,
            layout: "horizontal",
            onClick: e.openStatus
        }, {
            default: y(() => [o("div", Ro, [e.user.anguish_level ? (a(), u("div", qo, d(e.user.anguish_level), 1)) : p("", !0), h(m, {
                player: e.user,
                size: 48
            }, null, 8, ["player"]), o("div", No, [o("div", {
                class: A(["hp-bar", {
                    low: e.user.current_hp < e.user.hp / 4
                }])
            }, [o("div", Ho, [o("div", {
                class: "hp-bar-inner-bar",
                style: q({
                    width: e.playerHpPercentage
                })
            }, null, 4)])], 2), o("div", {
                class: A(["mana-bar", {
                    low: e.user.current_mana < e.user.mana / 4
                }])
            }, [o("div", Bo, [o("div", {
                class: "mana-bar-inner-bar",
                style: q({
                    width: e.playerManaPercentage
                })
            }, null, 4)])], 2)])])]),
            _: 1
        }, 8, ["user", "onClick"]), o("div", {
            class: A(["playerbar-item items", {
                "orna-ui-unavailable": e.autohealing
            }]),
            id: "player-bar-item-items",
            onClick: t[15] || (t[15] = (...b) => e.openQuickHeal && e.openQuickHeal(...b)),
            onMousedown: t[16] || (t[16] = (...b) => e.startAutoheal && e.startAutoheal(...b)),
            onMouseup: t[17] || (t[17] = (...b) => e.stopAutoheal && e.stopAutoheal(...b)),
            onTouchstart: t[18] || (t[18] = (...b) => e.startAutoheal && e.startAutoheal(...b)),
            onTouchend: t[19] || (t[19] = (...b) => e.stopAutoheal && e.stopAutoheal(...b)),
            ref: "autohealButton"
        }, [h(v, {
            src: "img/playerbar/items.png"
        }), o("div", Wo, d(e.$t("Items")), 1)], 34), e.inTower ? (a(), u("div", {
            key: 2,
            class: "playerbar-item tower",
            onClick: t[20] || (t[20] = (...b) => e.openTower && e.openTower(...b))
        }, [h(v, {
            src: "img/icons/tower.png"
        }), o("div", Uo, d(e.$t("Tower")), 1)])) : (a(), u("div", {
            key: 3,
            class: "playerbar-item overview-map-button",
            id: "player-bar-item-map",
            onClick: t[21] || (t[21] = (...b) => e.openOverview && e.openOverview(...b))
        }, [h(v, {
            src: "img/playerbar/map.png"
        }), e.questMonstersSprite ? (a(), u("div", jo, [h(v, {
            src: e.questMonstersSprite
        }, null, 8, ["src"])])) : p("", !0), o("div", Fo, d(e.$t("Map")), 1)]))])])) : p("", !0), e.movementMode == "directional" ? (a(), u("div", zo, [o("div", Vo, [e.user.anguish_level ? (a(), u("div", Yo, d(e.user.anguish_level), 1)) : p("", !0), h(C, {
            "long-press": "",
            user: e.user,
            layout: "vertical",
            onClick: e.openStatus
        }, {
            default: y(() => [h(m, {
                player: e.user,
                size: 48
            }, null, 8, ["player"])]),
            _: 1
        }, 8, ["user", "onClick"]), o("div", Go, [o("div", {
            class: A(["hp-bar", {
                low: e.user.current_hp < e.user.hp / 4
            }])
        }, [o("div", Xo, [o("div", {
            class: "hp-bar-inner-bar",
            style: q({
                width: e.playerHpPercentage
            })
        }, null, 4)])], 2), o("div", {
            class: A(["mana-bar", {
                low: e.user.current_mana < e.user.mana / 4
            }])
        }, [o("div", Ko, [o("div", {
            class: "mana-bar-inner-bar",
            style: q({
                width: e.playerManaPercentage
            })
        }, null, 4)])], 2)])]), e.clansEnabled ? (a(), u("div", {
            key: 0,
            class: A(["playerbar-item", {
                "orna-ui-unavailable": e.inTower
            }]),
            onClick: t[25] || (t[25] = (...b) => e.openClans && e.openClans(...b))
        }, [e.user.clan ? (a(), k(v, {
            key: 0,
            src: e.user.clan.banner.icon
        }, null, 8, ["src"])) : e.clansEnabled ? (a(), k(v, {
            key: 2,
            src: "img/playerbar/clan.png"
        })) : (a(), k(v, {
            key: 1,
            src: "img/useables/plain_lock.png"
        })), e.inTower ? p("", !0) : (a(), u(I, {
            key: 3
        }, [e.user.clan ? (a(), u("div", Qo, [e.user.clan && e.user.clan.raid ? (a(), u("div", {
            key: 0,
            onClick: t[22] || (t[22] = (...b) => e.openRaid && e.openRaid(...b))
        }, [h(v, {
            className: "clan-activity-raid",
            src: e.user.clan.raid.sprite
        }, null, 8, ["src"])])) : p("", !0), e.user.clan && e.user.clan.gauntlet ? (a(), u("div", {
            key: 1,
            onClick: t[23] || (t[23] = (...b) => e.openClanGauntlet && e.openClanGauntlet(...b))
        }, [h(v, {
            className: "clan-activity-raid",
            src: e.user.clan.gauntlet.sprite
        }, null, 8, ["src"])])) : p("", !0), e.user.clan.war ? (a(), u("div", {
            key: 2,
            onClick: t[24] || (t[24] = (...b) => e.openClanWar && e.openClanWar(...b))
        }, [h(v, {
            className: "clan-activity-war",
            src: "img/icons/battle.png"
        })])) : p("", !0)])) : e.clansEnabled ? (a(), u("div", Zo, d(e.$t("Kingdoms")), 1)) : (a(), u("div", Jo, d(e.$t("Level")) + " " + d(e.user.clan_level), 1))], 64))], 2)) : (a(), u("div", {
            key: 1,
            class: A(["playerbar-item", {
                "playerbar-item-highlight": e.codexPrompt
            }]),
            onClick: t[26] || (t[26] = (...b) => e.openCodex && e.openCodex(...b))
        }, [h(v, {
            src: "img/icons/codex.png"
        }), o("div", xo, d(e.$t("Codex")), 1)], 2)), o("div", {
            class: "playerbar-item",
            onClick: t[27] || (t[27] = (...b) => e.openQuests && e.openQuests(...b))
        }, [h(v, {
            src: "img/icons/story.png"
        }), o("div", ea, d(e.$t("Quests")), 1)]), o("div", {
            class: A(["playerbar-item items", {
                "orna-ui-unavailable": e.autohealing
            }]),
            onClick: t[28] || (t[28] = (...b) => e.openQuickHeal && e.openQuickHeal(...b)),
            onMousedown: t[29] || (t[29] = (...b) => e.startAutoheal && e.startAutoheal(...b)),
            onMouseup: t[30] || (t[30] = (...b) => e.stopAutoheal && e.stopAutoheal(...b)),
            onTouchstart: t[31] || (t[31] = (...b) => e.startAutoheal && e.startAutoheal(...b)),
            onTouchend: t[32] || (t[32] = (...b) => e.stopAutoheal && e.stopAutoheal(...b)),
            ref: "autohealButton"
        }, [h(v, {
            src: "img/playerbar/items.png"
        }), o("div", ta, d(e.$t("Items")), 1)], 34), e.inTower ? (a(), u("div", {
            key: 2,
            onClick: t[33] || (t[33] = (...b) => e.openTower && e.openTower(...b))
        }, [h(v, {
            src: "img/icons/tower.png"
        }), o("div", sa, d(e.$t("Tower")), 1)])) : (a(), u("div", {
            key: 3,
            class: "playerbar-item overview-map-button",
            onClick: t[34] || (t[34] = (...b) => e.openOverview && e.openOverview(...b))
        }, [h(v, {
            src: "img/playerbar/map.png"
        }), o("div", ia, d(e.$t("Map")), 1)]))])) : p("", !0), h(O, {
            name: "fade"
        }, {
            default: y(() => [e.astraltreeOpen ? (a(), k(L, {
                key: 0,
                user: e.user,
                onOnClose: t[35] || (t[35] = b => e.astraltreeOpen = !1)
            }, null, 8, ["user"])) : p("", !0)]),
            _: 1
        })], 2)
    }
    const oa = Q(io, [
        ["render", na]
    ]);
    var aa = Object.defineProperty,
        ra = Object.getOwnPropertyDescriptor,
        Rt = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? ra(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && aa(t, s, n), n
        };
    const nt = B.STATIC_URL;
    let Xe = class extends X {
        constructor() {
            super(...arguments), this.STATIC_URL = nt, this.activeTab = null, this.activeCharacterTab = "character", this.activeCharacterTabIntent = "character", this.focusedActiveItem = null, this.helpOpen = !1, this.codexOpen = !1, this.loading = !1, this.confirmReturn = !1, this.eventHubOpen = !1, this.gameContext = Ve, this.confirmLeave = !1, this.runeshopIntent = null, this.focusedMember = null, this.viewState = R, this.itemIcon = "img/icons/curatives.png", this.shopIcon = "img/icons/shop.png", this.archpathsIcon = "img/useables/latchkey.png", this.optionsIcon = "img/icons/options.png", this.classIcon = "img/icons/class.png", this.armorIcon = "img/icons/armor.png", this.skillsIcon = "img/icons/skills.png", this.messagesIcon = nt + "img/icons/bell.png", this.rewardsIcon = "img/icons/trophy.png", this.followerIcon = "img/icons/follower.png", this.appearanceIcon = "img/icons/mirror.png", this.worldIcon = nt + "img/icons/world.png", this.goldIcon = nt + "img/items/gold.png", this.ornsIcon = nt + "img/items/orns.png", this.runeshopTokensIcon = Li.runeshoptokens.icon, this.statsIcon = "img/icons/stats.png", this.closeMenuAfterClose = !1, this.debugClicks = 0
        }
        onActiveCharacterTabIntent() {
            this.activeCharacterTabIntent != this.activeCharacterTab && (this.activeCharacterTab = null, localStorage.setItem("menutab", this.activeCharacterTabIntent), window.setTimeout(() => {
                this.activeCharacterTab = this.activeCharacterTabIntent
            }, 250))
        }
        created() {
            this.activeTab = R.initialCharMenuTab, R.initialCharMenuTab = null
        }
        mounted() {
            this.signals.on(rs, this.onRuneshopIntent), this.signals.on(ls, this.openSkillsTabThenClose), this.startingTab != null && this.changeTab(this.startingTab)
        }
        unmounted() {
            this.signals.off(rs, this.onRuneshopIntent), this.signals.off(ls, this.openSkillsTabThenClose)
        }
        openSkillsTabThenClose() {
            this.changeTab("skills"), this.closeMenuAfterClose = !0
        }
        openEquipmentTab() {
            this.changeTab("equipment")
        }
        get runeshopTokens() {
            return zs.counts[Ri] || 0
        }
        get activeTabLabel() {
            return this.activeTab == null ? this.user.party ? this.$i18n.t("Party") : this.$i18n.t("Character") : {
                respec: this.$i18n.t("Character"),
                character: this.$i18n.t("Character"),
                follower: this.$i18n.t("Follower"),
                equipment: this.$i18n.t("Equipment"),
                inventory: this.$i18n.t("Inventory"),
                runeshop: this.$i18n.t("Runeshop"),
                options: this.$i18n.t("Options"),
                skills: this.user.is_mage ? this.$i18n.t("Spells") : this.$i18n.t("Skills"),
                stats: this.$i18n.t("Status"),
                codex: this.$i18n.t("Codex"),
                party: this.$i18n.t("Party")
            } [this.activeTab]
        }
        onRuneshopIntent() {
            this.changeTab("runeshop")
        }
        defaultTab() {
            this.user.party ? this.changeTab("party") : this.changeTab("character")
        }
        changeTab(t) {
            this.activeTab = t
        }
        get showReview() {
            return localStorage.getItem("review_prompted") == null
        }
        onEquipmentTab() {
            this.changeTab("equipment")
        }
        returnToMenu() {
            Vs()
        }
        onCloseButton() {
            !this.closeMenuAfterClose && this.activeTab ? this.changeTab(null) : (R.statusOpen = !1, this.closeMenuAfterClose = !1)
        }
        openMember(t) {
            this.focusedMember = t, this.changeTab("member")
        }
        openReview() {
            qi()
        }
        leaveParty() {
            Z(Ni, {
                action: "leave"
            }).then(t => {
                t.data.success && this.signals.send(Ae, () => {
                    this.confirmLeave = !1, this.showMessage(this.$i18n.t("You have left the party")), this.changeTab("character"), this.signals.send(Hi), this.signals.send(Bi)
                })
            })
        }
        enableDebug() {
            this.debugClicks += 1, this.debugClicks > 20 && (this.viewState.clientDebug = !0)
        }
    };
    Rt([_()], Xe.prototype, "user", 2);
    Rt([_()], Xe.prototype, "startingTab", 2);
    Rt([U("activeCharacterTabIntent")], Xe.prototype, "onActiveCharacterTabIntent", 1);
    Xe = Rt([K], Xe);
    const la = {
            class: "charmenu"
        },
        ua = {
            class: "charmenu-header"
        },
        da = {
            class: "charmenu-top-right"
        },
        ha = {
            key: 0,
            class: "badge"
        },
        pa = {
            class: "with-sprite"
        },
        ca = ["src"],
        ma = {
            key: 0,
            class: "charmenu-passives"
        },
        fa = ["onClick"],
        ga = {
            key: 0,
            class: "emph"
        },
        va = {
            key: 1,
            class: "emph"
        },
        ya = {
            class: "charmenu-top-left"
        },
        wa = ["href"],
        ba = {
            key: 0,
            class: "charmenu-top-item",
            href: "https://patreon.com/northernforge"
        },
        ka = {
            class: "charmenu-menu"
        },
        $a = {
            class: "charmenu-menu-row"
        },
        Ta = {
            class: "charmenu-menu-item-name"
        },
        Ca = {
            class: "charmenu-menu-item-name"
        },
        Sa = {
            class: "charmenu-menu-item-name"
        },
        Pa = {
            class: "charmenu-menu-item-name"
        },
        Oa = {
            class: "charmenu-menu-row"
        },
        Ma = {
            class: "charmenu-menu-item-name"
        },
        Ia = {
            class: "charmenu-menu-item-name"
        },
        Aa = {
            class: "charmenu-menu-row"
        },
        Ea = {
            key: 0,
            class: "charmenu-menu-item-name"
        },
        _a = {
            key: 1,
            class: "charmenu-menu-item-name"
        },
        Da = {
            class: "charmenu-menu-item-name"
        },
        La = {
            class: "charmenu-menu-item-name"
        },
        Ra = {
            key: 0,
            class: "orna-modal"
        },
        qa = {
            class: "orna-header-nav-top-left"
        },
        Na = {
            key: 0,
            class: "with-sprite"
        },
        Ha = ["src"],
        Ba = {
            class: "with-sprite"
        },
        Wa = ["src"],
        Ua = {
            class: "with-sprite"
        },
        ja = ["src"],
        Fa = {
            class: "orna-header-nav"
        },
        za = {
            key: 0
        },
        Va = {
            key: 1
        },
        Ya = {
            class: "archpath-text"
        },
        Ga = {
            key: 0,
            class: "archpath-count"
        },
        Xa = {
            key: 0,
            class: "orna-modal-content"
        },
        Ka = {
            key: 0,
            class: "margined charmenu-companions"
        },
        Qa = {
            key: 0,
            class: "orna-modal-content"
        },
        Ja = {
            key: 0,
            class: "orna-modal-content"
        },
        Za = {
            key: 0,
            class: "orna-modal-content"
        },
        xa = {
            key: 0,
            class: "orna-modal-content"
        },
        er = {
            key: 0,
            class: "orna-modal-content"
        },
        tr = {
            key: 0,
            class: "orna-modal-content"
        },
        sr = {
            key: 0,
            class: "orna-modal-content"
        },
        ir = {
            key: 0,
            class: "orna-modal-content"
        },
        nr = {
            key: 0,
            class: "orna-modal-content"
        },
        or = {
            key: 0,
            class: "orna-modal-content"
        },
        ar = {
            key: 0,
            class: "orna-modal-content"
        },
        rr = {
            key: 0,
            class: "orna-modal-content"
        },
        lr = {
            key: 0,
            class: "party-menu"
        },
        ur = {
            class: "party-menu-member-details"
        },
        dr = {
            class: "party-menu-member-details-meta"
        },
        hr = {
            key: 0,
            class: "passive-effects"
        },
        pr = ["onClick"],
        cr = {
            key: 0,
            class: "passive-effect-timer"
        },
        mr = {
            key: 1,
            class: "emph"
        },
        fr = {
            key: 1,
            class: "callout"
        },
        gr = ["onClick"],
        vr = {
            class: "party-menu-member-details"
        },
        yr = {
            key: 0,
            class: "party-menu-member-details-meta"
        },
        wr = {
            class: "button-rail"
        },
        br = {
            key: 1,
            class: "margined charmenu-companions"
        },
        kr = {
            key: 2,
            class: "padded"
        },
        $r = {
            class: "text-center"
        },
        Tr = {
            key: 3,
            class: "margined"
        },
        Cr = {
            class: "decorative"
        },
        Sr = {
            key: 0
        },
        Pr = {
            key: 1
        },
        Or = {
            key: 2
        },
        Mr = {
            key: 3,
            class: "item-stat-diff"
        },
        Ir = {
            class: "trait"
        };

    function Ar(e, t, s, i, n, r) {
        const l = f("orna-footer"),
            c = f("currencies"),
            g = f("btn"),
            w = f("sprite"),
            v = f("stars"),
            E = f("help"),
            m = f("orna-header"),
            C = f("companions-band"),
            L = f("character-stats"),
            b = f("follower-stats"),
            V = f("inventory"),
            M = f("equipment"),
            Y = f("appearance"),
            Pe = f("skills"),
            be = f("respec"),
            ke = f("rewards"),
            Ze = f("runeshop"),
            xe = f("archpath-list"),
            et = f("character-options"),
            tt = f("party-member-stats"),
            qe = f("playericon"),
            st = f("anguish-karma"),
            Oe = f("orna-dialog"),
            Ne = f("codex"),
            $e = f("card"),
            Bt = f("event-hub");
        return a(), u("div", la, [t[42] || (t[42] = o("div", {
            class: "charmenu-shade"
        }, null, -1)), h(l, {
            onOnClick: e.onCloseButton
        }, null, 8, ["onOnClick"]), o("div", ua, [t[39] || (t[39] = o("div", null, null, -1)), o("div", null, [h(c, {
            gold: e.user.gold,
            orns: e.user.orns,
            labelled: !1
        }, null, 8, ["gold", "orns"])])]), o("div", da, [h(g, {
            "is-small": "",
            onOnClick: t[0] || (t[0] = S => e.viewState.messageCenterOpen = !0)
        }, {
            default: y(() => [e.gameContext.inbox ? (a(), u("div", ha, d(e.gameContext.inbox), 1)) : p("", !0), o("div", pa, [o("img", {
                src: e.messagesIcon
            }, null, 8, ca), $(d(e.$t("Inbox")), 1)])]),
            _: 1
        })]), e.user.active_items && e.user.active_items.length > 0 ? (a(), u("div", ma, [(a(!0), u(I, null, N(e.user.active_items, S => (a(), u("div", {
            class: "with-sprite-inline",
            key: S.id,
            onClick: yt => e.focusedActiveItem = S
        }, [h(w, {
            class: "sprite-16",
            src: S.icon
        }, null, 8, ["src"]), o("span", null, [S.expires ? (a(), u("span", ga, d(e.$filters.clockFormat(S.expires)), 1)) : p("", !0), S.stat_factor_progress ? (a(), u("span", va, d(S.stat_factor_progress) + "%", 1)) : p("", !0)])], 8, fa))), 128))])) : p("", !0), o("div", ya, [o("a", {
            class: "charmenu-top-item",
            onClick: t[1] || (t[1] = S => e.confirmReturn = !0)
        }, [h(w, {
            src: "img/playerbar/exit.png"
        }), $(d(e.$t("Main Menu")), 1)]), o("a", {
            class: "charmenu-top-item",
            href: e.CONFIG.DISCORD_URI
        }, [h(w, {
            src: "img/social/discord.png"
        }), $(d(e.$t("Discord")), 1)], 8, wa), e.user.level > 3 ? (a(), u("a", ba, [h(w, {
            src: "img/social/patreon.png"
        }), $(d(e.$t("Patreon")), 1)])) : p("", !0), o("a", {
            class: "charmenu-top-item",
            onClick: t[2] || (t[2] = S => e.codexOpen = !0)
        }, [h(w, {
            src: "img/icons/codex.png"
        }), $(d(e.$t("Codex")), 1)]), o("a", {
            class: "charmenu-top-item",
            onClick: t[3] || (t[3] = S => e.helpOpen = !0)
        }, [h(w, {
            src: "img/icons/chat.png"
        }), $(d(e.$t("Get help")), 1)]), o("a", {
            class: "charmenu-top-item",
            onClick: t[4] || (t[4] = S => e.changeTab("options"))
        }, [h(w, {
            src: e.optionsIcon
        }, null, 8, ["src"]), $(d(e.$t("Options")), 1)]), e.gameContext.primary_event ? (a(), u("a", {
            key: 1,
            class: "charmenu-top-item",
            onClick: t[5] || (t[5] = S => e.eventHubOpen = !0)
        }, [h(w, {
            src: e.gameContext.primary_event.icon
        }, null, 8, ["src"]), $(d(e.$t("Event Hub")), 1)])) : p("", !0)]), o("div", ka, [o("div", $a, [e.user.level > 5 ? (a(), u("div", {
            key: 0,
            class: "charmenu-menu-item",
            onClick: t[6] || (t[6] = S => e.changeTab("appearance"))
        }, [h(w, {
            src: e.appearanceIcon
        }, null, 8, ["src"]), o("div", Ta, d(e.$t("Appearance")), 1)])) : p("", !0), o("div", {
            class: "charmenu-menu-item",
            onClick: t[7] || (t[7] = S => e.changeTab("runeshop"))
        }, [h(w, {
            src: e.shopIcon
        }, null, 8, ["src"]), o("div", Ca, d(e.$t("Runeshop")), 1)]), e.user.level > 5 ? (a(), u("div", {
            key: 1,
            class: "charmenu-menu-item",
            onClick: t[8] || (t[8] = S => e.changeTab("archpaths"))
        }, [h(w, {
            src: e.archpathsIcon
        }, null, 8, ["src"]), o("div", Sa, d(e.$t("Archpaths")), 1)])) : p("", !0), e.user.level > 5 ? (a(), u("div", {
            key: 2,
            class: "charmenu-menu-item",
            onClick: t[9] || (t[9] = S => e.changeTab("rewards"))
        }, [h(w, {
            src: e.rewardsIcon
        }, null, 8, ["src"]), o("div", Pa, d(e.$t("Achievements")), 1)])) : p("", !0)]), o("div", Oa, [e.user.level > 5 ? (a(), u("div", {
            key: 0,
            class: "charmenu-menu-item",
            onClick: t[10] || (t[10] = S => e.changeTab("respec"))
        }, [h(w, {
            src: e.classIcon
        }, null, 8, ["src"]), o("div", Ma, d(e.$t("Change Class")), 1)])) : p("", !0), e.user.level > 5 ? (a(), u("div", {
            key: 1,
            class: "charmenu-menu-item",
            onClick: t[11] || (t[11] = S => e.changeTab("inventory"))
        }, [h(w, {
            src: e.itemIcon
        }, null, 8, ["src"]), o("div", Ia, d(e.$t("Inventory")), 1)])) : p("", !0)]), o("div", Aa, [o("div", {
            class: "charmenu-menu-item",
            onClick: t[12] || (t[12] = S => e.changeTab("skills"))
        }, [h(w, {
            src: e.skillsIcon
        }, null, 8, ["src"]), e.user.is_mage ? (a(), u("div", Ea, d(e.$t("Spells")), 1)) : (a(), u("div", _a, d(e.$t("Skills")), 1))]), o("div", {
            class: "charmenu-menu-item",
            onClick: t[14] || (t[14] = S => e.changeTab(e.user.party ? "party" : "character"))
        }, [h(w, {
            src: e.user.sprite
        }, null, 8, ["src"]), o("div", Da, d(e.$t("Status")), 1), o("div", {
            class: "charmenu-menu-item-name below",
            onClick: t[13] || (t[13] = (...S) => e.enableDebug && e.enableDebug(...S))
        }, [$(d(e.$t("Level")) + " " + d(e.user.level) + " ", 1), h(v, {
            value: e.user.tier
        }, null, 8, ["value"])])]), o("div", {
            class: "charmenu-menu-item equipment",
            onClick: t[15] || (t[15] = S => e.changeTab("equipment"))
        }, [h(w, {
            src: e.armorIcon
        }, null, 8, ["src"]), o("div", La, d(e.$t("Equipment")), 1)])])]), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.helpOpen ? (a(), k(E, {
                key: 0,
                user: e.user,
                onOnClose: t[16] || (t[16] = S => e.helpOpen = !1)
            }, null, 8, ["user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.activeTab != null ? (a(), u("div", Ra, [h(m, {
                title: e.activeTabLabel,
                gold: e.user.gold,
                orns: e.user.orns
            }, {
                content: y(() => [o("div", null, [o("div", qa, [e.activeTab == "runeshop" && e.runeshopTokens > 0 ? (a(), u("div", Na, [o("img", {
                    src: e.runeshopTokensIcon
                }, null, 8, Ha), $(d(e.runeshopTokens), 1)])) : (a(), u(I, {
                    key: 1
                }, [o("div", Ba, [o("img", {
                    src: e.goldIcon
                }, null, 8, Wa), $(d(e.$filters.supercapped(e.user.gold)), 1)]), o("div", Ua, [o("img", {
                    src: e.ornsIcon
                }, null, 8, ja), $(d(e.$filters.supercapped(e.user.orns)), 1)])], 64))]), o("div", Fa, [o("div", {
                    class: A(["orna-header-nav-entry", {
                        "orna-header-nav-entry-active": e.activeTab == "character" || e.activeTab == "party"
                    }]),
                    onClick: t[17] || (t[17] = (...S) => e.defaultTab && e.defaultTab(...S))
                }, [h(w, {
                    src: e.user.sprite
                }, null, 8, ["src"]), e.user.party ? (a(), u("span", za, d(e.$t("Party")), 1)) : (a(), u("span", Va, d(e.$t("Status")), 1))], 2), o("div", {
                    class: A(["orna-header-nav-entry", {
                        "orna-header-nav-entry-active": e.activeTab == "inventory"
                    }]),
                    onClick: t[18] || (t[18] = S => e.changeTab("inventory"))
                }, [h(w, {
                    src: e.itemIcon
                }, null, 8, ["src"]), $(d(e.$t("Inventory")), 1)], 2), o("div", {
                    class: A(["orna-header-nav-entry", {
                        "orna-header-nav-entry-active": e.activeTab == "equipment"
                    }]),
                    onClick: t[19] || (t[19] = S => e.changeTab("equipment"))
                }, [h(w, {
                    src: e.armorIcon
                }, null, 8, ["src"]), $(d(e.$t("Equipment")), 1)], 2), e.gameContext.archpaths.length > 0 ? (a(), u("div", {
                    key: 0,
                    class: A(["orna-header-nav-entry", {
                        "orna-header-nav-entry-active": e.activeTab == "archpaths"
                    }]),
                    onClick: t[20] || (t[20] = S => e.changeTab("archpaths"))
                }, [h(w, {
                    src: "img/useables/latchkey.png"
                }), o("span", Ya, d(e.$t("Archpaths")), 1), e.gameContext.archpaths_v2 && e.gameContext.archpaths.length > 1 ? (a(), u("span", Ga, d(e.gameContext.archpaths.length), 1)) : p("", !0)], 2)) : p("", !0), o("div", {
                    class: A(["orna-header-nav-entry", {
                        "orna-header-nav-entry-active": e.activeTab == "runeshop"
                    }]),
                    onClick: t[21] || (t[21] = S => e.changeTab("runeshop"))
                }, [h(w, {
                    src: e.shopIcon
                }, null, 8, ["src"]), $(d(e.$t("Runeshop")), 1)], 2)])])]),
                _: 1
            }, 8, ["title", "gold", "orns"]), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "character" ? (a(), u("div", Xa, [h(L, {
                    user: e.user,
                    onOnClose: t[22] || (t[22] = S => e.changeTab(null))
                }, {
                    default: y(() => [!e.user.party && e.user.companions_enabled ? (a(), u("div", Ka, [h(C, {
                        user: e.user,
                        boxed: ""
                    }, null, 8, ["user"])])) : p("", !0)]),
                    _: 1
                }, 8, ["user"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "follower" ? (a(), u("div", Qa, [h(b, {
                    user: e.user,
                    onOnClose: t[23] || (t[23] = S => e.changeTab(null))
                }, null, 8, ["user"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "inventory" ? (a(), u("div", Ja, [h(V, {
                    user: e.user,
                    onOnClose: t[24] || (t[24] = S => e.changeTab(null)),
                    openEquipmentTab: e.openEquipmentTab
                }, null, 8, ["user", "openEquipmentTab"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "equipment" ? (a(), u("div", Za, [h(M, {
                    onOnClose: t[25] || (t[25] = S => e.changeTab(null)),
                    user: e.user
                }, null, 8, ["user"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "appearance" ? (a(), u("div", xa, [h(Y, {
                    onOnClose: t[26] || (t[26] = S => e.changeTab(null)),
                    user: e.user
                }, null, 8, ["user"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "skills" ? (a(), u("div", er, [h(Pe, {
                    user: e.user,
                    onOnClose: e.onCloseButton
                }, null, 8, ["user", "onOnClose"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "respec" ? (a(), u("div", tr, [h(be, {
                    user: e.user,
                    onOnClose: t[27] || (t[27] = S => e.changeTab(null))
                }, null, 8, ["user"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "quick-fade"
            }, {
                default: y(() => [e.activeTab == "rewards" ? (a(), u("div", sr, [h(ke, {
                    user: e.user,
                    onOnClose: t[28] || (t[28] = S => e.changeTab(null))
                }, null, 8, ["user"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "runeshop" ? (a(), u("div", ir, [h(Ze, {
                    user: e.user,
                    onOnClose: e.onCloseButton,
                    onOnAuras: t[29] || (t[29] = S => e.changeTab("appearance"))
                }, null, 8, ["user", "onOnClose"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "quick-fade"
            }, {
                default: y(() => [e.activeTab == "archpaths" ? (a(), u("div", nr, [h(l, {
                    onOnClick: e.onCloseButton
                }, null, 8, ["onOnClick"]), h(xe, {
                    user: e.user,
                    uuids: e.gameContext.archpaths
                }, null, 8, ["user", "uuids"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "options" ? (a(), u("div", or, [h(l, {
                    onOnClick: e.onCloseButton
                }, null, 8, ["onOnClick"]), h(et, {
                    user: e.user
                }, null, 8, ["user"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "member" ? (a(), u("div", ar, [h(tt, {
                    user: e.user,
                    member: e.focusedMember,
                    onOnClose: t[30] || (t[30] = S => e.changeTab("party"))
                }, null, 8, ["user", "member"])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.activeTab == "party" ? (a(), u("div", rr, [h(l, {
                    onOnClick: e.onCloseButton
                }, null, 8, ["onOnClick"]), e.user.party ? (a(), u("div", lr, [o("div", {
                    class: "party-menu-member",
                    onClick: t[31] || (t[31] = S => e.changeTab("character"))
                }, [h(qe, {
                    player: e.user,
                    size: 48
                }, null, 8, ["player"]), o("div", ur, [o("div", {
                    class: A(["party-menu-member-details-name", {
                        "party-menu-member-details-is-leader": e.user.party.is_owner
                    }])
                }, d(e.user.username), 3), o("div", dr, [$(d(e.$t("Level")) + " " + d(e.user.level) + " " + d(e.user.job), 1), e.user.subjob ? (a(), u(I, {
                    key: 0
                }, [$(" • " + d(e.user.subjob), 1)], 64)) : p("", !0)])])]), e.user && e.user.active_items && e.user.active_items.length > 0 ? (a(), u("div", hr, [(a(!0), u(I, null, N(e.user.active_items, S => (a(), u("div", {
                    class: "passive-effect",
                    key: S.id,
                    onClick: yt => e.focusedActiveItem = S
                }, [h(w, {
                    src: S.icon
                }, null, 8, ["src"]), S.expires ? (a(), u("span", cr, d(e.$filters.clockFormat(S.expires)), 1)) : p("", !0), S.stat_factor_progress ? (a(), u("span", mr, d(S.stat_factor_progress) + "%", 1)) : p("", !0)], 8, pr))), 128))])) : p("", !0), e.user.party.members.length == 0 ? (a(), u("div", fr, d(e.$t("You do not have any party members. Invite your allies to a party to share experience and fight battles together.")), 1)) : (a(!0), u(I, {
                    key: 2
                }, N((e.user.party.members ?? []).filter(S => S.uuid != e.user.uuid), S => (a(), u("div", {
                    class: "party-menu-member",
                    onClick: yt => e.openMember(S.uuid),
                    key: S.uuid
                }, [h(qe, {
                    player: S,
                    size: 48
                }, null, 8, ["player"]), o("div", vr, [o("div", {
                    class: A(["party-menu-member-details-name", {
                        "party-menu-member-details-is-leader": S.is_owner
                    }])
                }, d(S.username), 3), S.level ? (a(), u("div", yr, [$(d(e.$t("Level")) + " " + d(S.level) + " " + d(S.job), 1), S.subjob ? (a(), u(I, {
                    key: 0
                }, [$(" • " + d(S.subjob), 1)], 64)) : p("", !0)])) : p("", !0)])], 8, gr))), 128)), o("div", wr, [e.user.party.is_owner ? (a(), k(g, {
                    key: 0,
                    "is-danger": "",
                    "is-small": "",
                    onOnClick: t[32] || (t[32] = S => e.confirmLeave = !0)
                }, {
                    default: y(() => [$(d(e.$t("Disband party")), 1)]),
                    _: 1
                })) : (a(), k(g, {
                    key: 1,
                    "is-danger": "",
                    "is-small": "",
                    onOnClick: t[33] || (t[33] = S => e.confirmLeave = !0)
                }, {
                    default: y(() => [$(d(e.$t("Leave party")), 1)]),
                    _: 1
                }))])])) : p("", !0), e.user.companions_enabled ? (a(), u("div", br, [h(C, {
                    user: e.user,
                    boxed: ""
                }, null, 8, ["user"])])) : p("", !0), e.user.level >= 5 && !e.user.email ? (a(), u("div", kr, [o("div", $r, d(e.$t("You do not have a recovery email address assigned to this character. To prevent losing this character due to device change or loss of on-device memory, please set a recovery email address in the Options menu.")), 1)])) : p("", !0), e.user.anguish_karma > 0 ? (a(), u("div", Tr, [h(st, {
                    user: e.user
                }, null, 8, ["user"])])) : p("", !0), e.confirmLeave ? (a(), k(Oe, {
                    key: 4
                }, {
                    title: y(() => [$(d(e.$t("Leave party")), 1)]),
                    message: y(() => [$(d(e.$t("Are you sure you would like to leave this party?")), 1)]),
                    buttons: y(() => [h(g, {
                        onOnClick: t[34] || (t[34] = S => e.confirmLeave = !1)
                    }, {
                        default: y(() => [$(d(e.$t("No")), 1)]),
                        _: 1
                    }), h(g, {
                        onOnClick: e.leaveParty,
                        "is-danger": ""
                    }, {
                        default: y(() => [$(d(e.$t("Yes")), 1)]),
                        _: 1
                    }, 8, ["onOnClick"])]),
                    _: 1
                })) : p("", !0)])) : p("", !0)]),
                _: 1
            })])) : p("", !0)]),
            _: 1
        }), e.confirmReturn ? (a(), k(Oe, {
            key: 1
        }, {
            title: y(() => [$(d(e.$t("Leave")), 1)]),
            message: y(() => [$(d(e.$t("Are you sure you would like to return to the main menu?")), 1)]),
            buttons: y(() => [h(g, {
                onOnClick: t[35] || (t[35] = S => e.confirmReturn = null)
            }, {
                default: y(() => [$(d(e.$t("No")), 1)]),
                _: 1
            }), h(g, {
                onOnClick: e.returnToMenu
            }, {
                default: y(() => [$(d(e.$t("Yes")), 1)]),
                _: 1
            }, 8, ["onOnClick"])]),
            _: 1
        })) : p("", !0), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.codexOpen ? (a(), k(Ne, {
                key: 0,
                user: e.user,
                onOnClose: t[36] || (t[36] = S => e.codexOpen = !1)
            }, null, 8, ["user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.focusedActiveItem ? (a(), k($e, {
                key: 0,
                "hide-buttons": !0,
                "show-close-button": !0,
                onOnClose: t[37] || (t[37] = S => e.focusedActiveItem = null)
            }, {
                content: y(() => [o("h2", Cr, d(e.focusedActiveItem.name), 1), o("div", null, [h(w, {
                    class: "orna-card-sprite",
                    src: e.focusedActiveItem.icon
                }, null, 8, ["src"])]), e.focusedActiveItem.description ? (a(), u("div", Sr, d(e.focusedActiveItem.description), 1)) : p("", !0), e.focusedActiveItem.stat_factor && e.focusedActiveItem.stat_factor_progress ? (a(), u("div", Pr, [t[40] || (t[40] = o("hr", null, null, -1)), $(d(e.$t("Current bonus:")) + " " + d(e.focusedActiveItem.stat_factor_progress) + "% ", 1), e.focusedActiveItem.stat_factor ? (a(), u(I, {
                    key: 0
                }, [$("(" + d(e.$t("All stats")) + " +" + d(e.focusedActiveItem.stat_factor * 100) + "%)", 1)], 64)) : p("", !0)])) : p("", !0), e.focusedActiveItem.expires ? (a(), u("div", Or, [t[41] || (t[41] = o("hr", null, null, -1)), $(d(e.$t("Time left:")) + " " + d(e.$filters.clockFormat(e.focusedActiveItem.expires)), 1)])) : p("", !0), e.focusedActiveItem.traits ? (a(), u("div", Mr, [(a(!0), u(I, null, N(e.focusedActiveItem.traits, S => (a(), u("div", Ir, d(S.description), 1))), 256))])) : p("", !0)]),
                _: 1
            })) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.eventHubOpen ? (a(), k(Bt, {
                key: 0,
                user: e.user,
                onOnClose: t[38] || (t[38] = S => e.eventHubOpen = !1)
            }, null, 8, ["user"])) : p("", !0)]),
            _: 1
        })])
    }
    const Er = Q(Xe, [
        ["render", Ar]
    ]);
    var _r = Object.defineProperty,
        Dr = Object.getOwnPropertyDescriptor,
        oi = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Dr(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && _r(t, s, n), n
        };
    let It = class extends X {
        constructor() {
            super(...arguments), this.h = 0, this.gameContext = Ve
        }
        get rotation() {
            return -(F.time * 15.208333333333334) + 260
        }
        get weatherIcon() {
            if (F.weather != null) {
                if (F.weather == 0) return "img/weather/icons/sun.png";
                if (F.weather == 1) return "img/weather/icons/rain.png";
                if (F.weather == 2) return "img/weather/icons/snow.png";
                if (F.weather == 9) return "img/weather/icons/moon.png";
                if (F.weather == 10) return "img/weather/icons/chaos.png";
                if (F.weather == 11) return "img/weather/icons/crimson_chaos.png"
            }
            return F.nighttime ? "img/weather/icons/moon.png" : null
        }
        openEventHub() {
            R.eventHubOpen = !0
        }
        mounted() {
            this.h = new Date().getHours(), this.clock = window.setInterval(() => {
                this.h = new Date().getHours()
            }, 6e4)
        }
        unmounted() {
            window.clearInterval(this.clock)
        }
    };
    oi([_()], It.prototype, "user", 2);
    It = oi([K], It);
    const Lr = {
            class: "world-clock-wrap"
        },
        Rr = {
            key: 0,
            class: "weather-indicator"
        };

    function qr(e, t, s, i, n, r) {
        const l = f("sprite");
        return a(), u("div", Lr, [e.weatherIcon ? (a(), u("div", Rr, [h(l, {
            src: e.weatherIcon
        }, null, 8, ["src"])])) : p("", !0), o("div", {
            class: "world-clock",
            style: q({
                transform: "rotate(" + e.rotation + "deg)"
            })
        }, null, 4), t[1] || (t[1] = o("div", {
            class: "world-clock-hand"
        }, null, -1)), e.gameContext.primary_event ? (a(), u("div", {
            key: 1,
            class: "world-clock-event-button",
            onClick: t[0] || (t[0] = (...c) => e.openEventHub && e.openEventHub(...c))
        }, [h(l, {
            class: "world-clock-event-icon",
            src: e.gameContext.primary_event.icon
        }, null, 8, ["src"]), o("div", {
            class: "world-clock-event-name",
            style: q({
                color: e.gameContext.primary_event.color,
                fontFamily: e.gameContext.primary_event.font
            })
        }, d(e.gameContext.primary_event.name), 5)])) : p("", !0)])
    }
    const Nr = Q(It, [
        ["render", qr]
    ]);
    var Hr = Object.defineProperty,
        Br = Object.getOwnPropertyDescriptor,
        ai = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Br(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && Hr(t, s, n), n
        };
    let At = class extends X {
        constructor() {
            super(...arguments), this.confirmReturn = !1, this.loading = !1
        }
        get owner() {
            var t, s, i;
            return ((i = (s = (t = this.user) == null ? void 0 : t.vessel) == null ? void 0 : s.config) == null ? void 0 : i.owner) ?? null
        }
        endVessel() {
            this.loading = !0, Z(Wi, {
                action: "endvessel"
            }).then(t => {
                this.signals.send(Ae, () => {
                    this.loading = !1, this.confirmReturn = !1
                })
            }).catch(() => {
                this.loading = !1
            })
        }
    };
    ai([_()], At.prototype, "user", 2);
    At = ai([K], At);
    const Wr = {
        key: 0
    };

    function Ur(e, t, s, i, n, r) {
        const l = f("sprite"),
            c = f("btn"),
            g = f("orna-dialog");
        return e.owner ? (a(), u("div", Wr, [o("div", {
            class: "vessel-banner",
            onClick: t[0] || (t[0] = w => e.confirmReturn = !0)
        }, [h(l, {
            class: "sprite-16",
            src: "img/icons/wayvessel.png"
        }), o("span", null, d(e.$t("{username}'s World", {
            username: e.owner.username
        })), 1)]), e.confirmReturn ? (a(), k(g, {
            key: 0
        }, {
            title: y(() => [$(d(e.$t("Leave Vessel")), 1)]),
            message: y(() => [o("div", null, d(e.$t("Return to your own world?")), 1)]),
            buttons: y(() => [h(c, {
                disabled: e.loading,
                onOnClick: t[1] || (t[1] = w => e.confirmReturn = !1)
            }, {
                default: y(() => [$(d(e.$t("No")), 1)]),
                _: 1
            }, 8, ["disabled"]), h(c, {
                disabled: e.loading,
                onOnClick: e.endVessel
            }, {
                default: y(() => [$(d(e.$t("Yes")), 1)]),
                _: 1
            }, 8, ["disabled", "onOnClick"])]),
            _: 1
        })) : p("", !0)])) : p("", !0)
    }
    const jr = Q(At, [
        ["render", Ur]
    ]);
    var Fr = Object.defineProperty,
        zr = Object.getOwnPropertyDescriptor,
        ts = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? zr(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && Fr(t, s, n), n
        };
    let mt = class extends X {
        constructor() {
            super(...arguments), this.open = !1
        }
        onOpen() {
            G.play("click")
        }
        get state() {
            return Ue.value
        }
        get layersHidden() {
            let t = 0;
            for (let s of Object.values(Ue.value)) s == "hidden" && t++;
            return t
        }
        layerClicked(t, s) {
            t.stopPropagation(), Ue.value[s] = Ue.value[s] == "visible" ? "hidden" : "visible", Ui(this.user)
        }
    };
    ts([_()], mt.prototype, "user", 2);
    ts([U("open")], mt.prototype, "onOpen", 1);
    mt = ts([K], mt);
    const Vr = {
            key: 0,
            class: "new-badge"
        },
        Yr = {
            key: 0,
            class: "itembag-outer"
        },
        Gr = {
            class: "itembag-inner itembag-inner-smaller"
        },
        Xr = {
            class: "itembag-inner-inner"
        },
        Kr = {
            class: "itembag-heading"
        },
        Qr = {
            class: "layer-selector"
        },
        Jr = {
            class: "layer-check"
        },
        Zr = {
            class: "layer-check"
        },
        xr = {
            class: "layer-check"
        },
        el = {
            class: "layer-check"
        },
        tl = {
            class: "layer-check"
        },
        sl = {
            class: "layer-check"
        },
        il = {
            class: "layer-check"
        };

    function nl(e, t, s, i, n, r) {
        const l = f("sprite"),
            c = f("orna-footer");
        return a(), u("div", null, [o("div", {
            class: "layer-selector-button",
            onClick: t[0] || (t[0] = g => e.open = !0)
        }, [h(l, {
            src: "img/playerbar/layers.png"
        }), e.layersHidden > 0 ? (a(), u("span", Vr, d(e.layersHidden), 1)) : p("", !0)]), h(O, {
            name: "slide-fade"
        }, {
            default: y(() => [e.open ? (a(), u("div", Yr, [o("div", Gr, [o("div", Xr, [o("div", Kr, d(e.$t("Map Options")), 1), o("div", Qr, [o("div", {
                class: A(["layer-selection", {
                    selected: e.state.player != "hidden"
                }]),
                onClick: t[1] || (t[1] = g => e.layerClicked(g, "player"))
            }, [o("div", Jr, [e.state.player != "hidden" ? (a(), u(I, {
                key: 0
            }, [$("✓")], 64)) : p("", !0)]), $(d(e.$t("Show player")), 1)], 2), o("div", {
                class: A(["layer-selection", {
                    selected: e.state.monsters != "hidden"
                }]),
                onClick: t[2] || (t[2] = g => e.layerClicked(g, "monsters"))
            }, [o("div", Zr, [e.state.monsters != "hidden" ? (a(), u(I, {
                key: 0
            }, [$("✓")], 64)) : p("", !0)]), $(d(e.$t("Show monsters")), 1)], 2), o("div", {
                class: A(["layer-selection", {
                    selected: e.state.bosses != "hidden"
                }]),
                onClick: t[3] || (t[3] = g => e.layerClicked(g, "bosses"))
            }, [o("div", xr, [e.state.bosses != "hidden" ? (a(), u(I, {
                key: 0
            }, [$("✓")], 64)) : p("", !0)]), $(d(e.$t("Show bosses")), 1)], 2), o("div", {
                class: A(["layer-selection", {
                    selected: e.state.npcs != "hidden"
                }]),
                onClick: t[4] || (t[4] = g => e.layerClicked(g, "npcs"))
            }, [o("div", el, [e.state.npcs != "hidden" ? (a(), u(I, {
                key: 0
            }, [$("✓")], 64)) : p("", !0)]), $(d(e.$t("Show NPCs")), 1)], 2), e.user.tier >= 6 ? (a(), u("div", {
                key: 0,
                class: A(["layer-selection", {
                    selected: e.state.events != "hidden"
                }]),
                onClick: t[5] || (t[5] = g => e.layerClicked(g, "events"))
            }, [o("div", tl, [e.state.events != "hidden" ? (a(), u(I, {
                key: 0
            }, [$("✓")], 64)) : p("", !0)]), $(d(e.$t("Show Raids")), 1)], 2)) : p("", !0), o("div", {
                class: A(["layer-selection", {
                    selected: e.state.items != "hidden"
                }]),
                onClick: t[6] || (t[6] = g => e.layerClicked(g, "items"))
            }, [o("div", sl, [e.state.items != "hidden" ? (a(), u(I, {
                key: 0
            }, [$("✓")], 64)) : p("", !0)]), $(d(e.$t("Show items")), 1)], 2), t[9] || (t[9] = o("hr", null, null, -1)), o("div", {
                class: A(["layer-selection", {
                    selected: e.state.compass != "hidden"
                }]),
                onClick: t[7] || (t[7] = g => e.layerClicked(g, "compass"))
            }, [o("div", il, [e.state.compass != "hidden" ? (a(), u(I, {
                key: 0
            }, [$("✓")], 64)) : p("", !0)]), $(d(e.$t("Show compass")), 1)], 2)])])]), h(c, {
                onOnClick: t[8] || (t[8] = g => e.open = !1)
            })])) : p("", !0)]),
            _: 1
        })])
    }
    const ol = Q(mt, [
        ["render", nl],
        ["__scopeId", "data-v-b11c531c"]
    ]);
    var al = Object.defineProperty,
        rl = Object.getOwnPropertyDescriptor,
        ve = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? rl(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && al(t, s, n), n
        };
    let Ls = .5;
    const Ft = "ontouchstart" in window;
    let re = class extends X {
        constructor() {
            super(...arguments), this.placeName = Ge, this.clickedTown = null, this.clickedPlace = null, this.clickedTile = null, this.clickedRegion = null, this.isTownListOpen = !1, this.loading = !1, this.APP_CONFIG = B, this.regionsHighlighted = [], this.poisHighlighted = [], this.questTargets = [], this.dungeonCooldowns = {}, this.riftbreaks = [], this.fog = null, this.scale = .5, this.ctrlPressed = !1
        }
        get scaledMapWidth() {
            return Math.floor(ze * this.scale)
        }
        get scaledMapHeight() {
            return Math.floor(ze * this.scale)
        }
        get nextTravel() {
            return this.world.next_travel ? Ee(Math.ceil((this.world.next_travel - Date.now() / 1e3) / 60), 0) : 0
        }
        onWorldTilePath() {
            this.updatePathLine()
        }
        project(t) {
            return {
                x: t.x * P * this.scale,
                y: t.y * P * this.scale
            }
        }
        posToCssTranslate(t) {
            let s = this.project(t);
            return `translate(${s.x}px, ${s.y}px)`
        }
        get userSprite() {
            return me.getCached(this.user.sprite)
        }
        get towns() {
            return Object.values(T).filter(t => t.tier <= this.user.tier && t.type == "town" && t.worldmap_tile).map(t => [t, this.posToCssTranslate(t.worldmap_tile)])
        }
        get regions() {
            const t = s => ({
                x: s.left + (s.right - s.left) / 2,
                y: s.top + (s.bottom - s.top) / 2
            });
            return Object.values(T).filter(s => s.tier <= this.user.tier && s.type == "region").map(s => [s, this.posToCssTranslate(t(s.bounds[0]))])
        }
        get dungeons() {
            return Object.values(T).filter(t => t.tier <= this.user.tier && t.type == "poi" && t.worldmap_tile).map(t => [t, this.posToCssTranslate(t.worldmap_tile)])
        }
        get waygates() {
            return Object.values(T).filter(t => t.tier <= this.user.tier && t.type == "waygate" && this.world.waygates.includes(t.uuid) && t.worldmap_tile).map(t => [t, this.posToCssTranslate(t.worldmap_tile)])
        }
        get riftbreakLocations() {
            return this.riftbreaks.map(t => [t, this.posToCssTranslate(t)])
        }
        onClose() {
            if (this.clickedTown) {
                this.clickedTown = null;
                return
            }
            if (this.clickedPlace) {
                this.clickedPlace = null, this.clickedTile = null;
                return
            }
            if (this.clickedTile) {
                this.clickedTile = null;
                return
            }
            if (this.isTownListOpen) {
                this.isTownListOpen = !1;
                return
            }
            R.overviewMapOpen = !1
        }
        onDebugKeyDown(t) {
            !this.ctrlPressed && t.ctrlKey && (this.ctrlPressed = !0)
        }
        onDebugKeyUp(t) {
            this.ctrlPressed && !t.ctrlKey && (this.ctrlPressed = !1)
        }
        setUpDebugKeyHandler() {
            this.$refs.innerMap, document.removeEventListener("keydown", this.onDebugKeyDown), document.removeEventListener("keyup", this.onDebugKeyUp), document.addEventListener("keydown", this.onDebugKeyDown), document.addEventListener("keyup", this.onDebugKeyUp)
        }
        updatePathLine() {
            const t = this.mapCanvasContext;
            if (t != null && !(this.worldTilePath == null || this.worldTilePath.length == 0)) {
                t.canvas.width = this.scaledMapWidth, t.canvas.height = this.scaledMapHeight, t.beginPath(), t.moveTo(this.project(this.location).x + P * this.scale, this.project(this.location).y + P * this.scale);
                for (let s = 0; s < this.worldTilePath.length; s++) {
                    if (s % 2 == 0) continue;
                    const i = this.worldTilePath[s];
                    let n = this.project(i);
                    t.beginPath(), t.arc(n.x + P * this.scale, n.y + P * this.scale, P * this.scale / 2, 0, 2 * Math.PI, !1), t.fillStyle = "#6Cc389", t.fill()
                }
            }
        }
        travelToTown() {
            if (!this.clickedTown) return;
            let {
                worldmap_tile: t
            } = this.clickedTown;
            t != null && (this.clickedTown.basename == "Forgotten Forest" && (t.y += 2), this.pathfinder({
                destination: t,
                force: this.ctrlPressed,
                isAutoPath: !0
            }), this.user.tier == 1 && setTimeout(() => {
                R.overviewMapOpen = !1
            }, 2e3), this.clickedTown = null)
        }
        travelToTile() {
            this.clickedTile && (this.pathfinder({
                destination: this.clickedTile,
                force: this.ctrlPressed,
                isAutoPath: !0
            }), this.user.tier == 1 && setTimeout(() => {
                R.overviewMapOpen = !1
            }, 2e3), this.clickedTile = null, this.clickedPlace = null)
        }
        fastTravel(t) {
            t.worldmap_tile != null && this.$emit("on-fast-travel", {
                x: t.worldmap_tile.x,
                y: t.worldmap_tile.y
            })
        }
        get townLastVisited() {
            if (!this.hasVisitedTown || this.clickedTown == null) return "";
            let s = this.world.towns_last_visited[this.clickedTown.uuid],
                i = new Date,
                n = new Date(Date.parse(s));
            return n.getDate() != i.getDate() ? n.toLocaleTimeString() : n.toLocaleDateString()
        }
        get questgiversForClickedTown() {
            return this.clickedTown == null ? [] : Object.values(W.questgivers).filter(t => t.questgiver_ref_id === null || t.questgiver_ref_id === this.clickedTown.uuid)
        }
        questgiversForTown(t) {
            return Object.values(W.questgivers).filter(s => s.questgiver_ref_id === t)
        }
        get hasVisitedTown() {
            return this.clickedTown == null ? !1 : this.world.towns_last_visited[this.clickedTown.uuid] !== void 0
        }
        checkHasVistedTown(t) {
            return this.world.towns_last_visited[t.uuid] !== void 0
        }
        placeClicked(t) {
            this.clickedTown = null, this.clickedPlace = null, this.clickedTile = null, t.type == "town" ? this.clickedTown = t : this.clickedPlace = t, this.isTownListOpen = !1
        }
        mapClicked(t) {
            let s = {
                x: Math.floor(t.layerX / (P * this.scale)),
                y: Math.floor(t.layerY / (P * this.scale))
            };
            this.checkCollisionTile(s) || (this.clickedTile = s, this.clickedPlace = null, this.clickedTown = null, this.isTownListOpen = !1, this.setRegion())
        }
        setRegion() {
            if (this.clickedTile) {
                for (const t of Object.values(T))
                    if (t.type == "region" && t.bounds) {
                        for (let s of t.bounds)
                            if (this.clickedTile.x >= s.left && this.clickedTile.x <= s.right && this.clickedTile.y >= s.top && this.clickedTile.y <= s.bottom) {
                                this.clickedRegion = t;
                                return
                            }
                    } this.clickedRegion = null
            }
        }
        checkCollisionTile(t) {
            return pt(t) ? !0 : si(t, this.user.tier) ? (this.showMessage(this.$i18n.t("You are not ready to venture forth.")), !0) : !1
        }
        onTouchStop(t) {
            this.lastPinch = null, this.touchManager.onTouchStop(t), Ft && this.queuedEvent && (this.queuedEvent = null)
        }
        onTouchStart(t) {
            this.lastPinch = null, this.touchManager.touchMap(t), Ft && (this.queuedEvent = t)
        }
        onTouchMove(t) {
            if (Ft)
                if (t.targetTouches && t.targetTouches.length == 1) this.lastPinch = null;
                else {
                    const s = (i, n) => {
                        const r = se(i, n),
                            l = Math.abs(r - this.touchManager.touchDistance);
                        this.onPinch(l)
                    };
                    this.touchManager.dragMap(t, this.scale, s)
                }
        }
        onPinch(t) {
            if (this.lastPinch == null) {
                this.lastPinch = t;
                return
            }
            let s = t - this.lastPinch;
            Math.abs(s) < 2 || (this.zoomInMap(s / 200), this.lastPinch = t)
        }
        onWheel(t) {
            console.log(t.deltaY), !(Math.abs(t.deltaY) < 3) && (t.deltaY > 0 ? this.zoomInMap(-.25) : this.zoomInMap(.25))
        }
        zoomInMap(t) {
            let s = this.$refs.outerMap,
                i = {
                    x: (s.scrollLeft + window.innerWidth / 2) / this.scale / P,
                    y: (s.scrollTop + window.innerHeight / 2) / this.scale / P
                };
            this.scale = Ee(this.scale + t, .25, 2);
            let n = this.project(i);
            s.scrollTo({
                left: n.x - window.innerWidth / 2,
                top: n.y - window.innerHeight / 2
            })
        }
        findMe(t = !1) {
            let s = this.$refs.playerPosition;
            s && s.scrollIntoView({
                behavior: t ? "instant" : "smooth",
                block: "center",
                inline: "center"
            })
        }
        openTownList() {
            this.clickedPlace = null, this.clickedTown = null, this.clickedTile = null, this.isTownListOpen = !0
        }
        findLocation(t) {
            let s = {
                x: t.x * P * this.scale,
                y: t.y * P * this.scale
            };
            this.$refs.outerMap.scrollTo({
                top: s.y - window.innerHeight / 2,
                left: s.x - window.innerWidth / 2,
                behavior: "smooth"
            })
        }
        created() {
            this.scale = Ls
        }
        activated() {
            this.clickedPlace = null, this.clickedTown = null, this.clickedTile = null, this.clickedRegion = null, this.isTownListOpen = !1, this.init()
        }
        init() {
            this.fog = this.user.tier < 10 ? B.STATIC_URL + `img/avalon/fog/${this.user.tier}/mini.png` : "", this.load();
            let t = this.$refs.mapCanvas;
            this.mapCanvasContext = t.getContext("2d"), this.findMe(!0), this.updatePathLine()
        }
        mounted() {
            this.onTouchMove = Vt(this.onTouchMove, 10), this.touchManager = new ii, window.DEBUG && this.setUpDebugKeyHandler()
        }
        unmounted() {
            Ls = this.scale
        }
        load() {
            xt(ji).then(t => {
                t.data.success && (this.regionsHighlighted = t.data.result.regions_highlighted, this.questTargets = t.data.result.quest_targets, this.poisHighlighted = Fi(this.questTargets.map(s => s.pois)), this.dungeonCooldowns = t.data.result.dungeon_cooldowns, this.riftbreaks = t.data.result.riftbreaks)
            })
        }
        monsterSpritesInRegion(t) {
            return this.questTargets.filter(i => i.regions.indexOf(t) != -1).map(i => i.sprite)
        }
        findRegionById(t) {
            const s = Object.values(T).filter(l => t.regions.includes(l.uuid)),
                i = Te(s);
            if (i === void 0) {
                console.warn("region is not found");
                return
            }
            if (!i.bounds) return;
            const n = Te(i.bounds),
                r = {
                    x: Math.floor((n.left + n.right) / 2),
                    y: Math.floor((n.top + n.bottom) / 2)
                };
            this.findLocation(r)
        }
    };
    ve([_()], re.prototype, "user", 2);
    ve([_()], re.prototype, "world", 2);
    ve([_()], re.prototype, "location", 2);
    ve([_()], re.prototype, "pathfinder", 2);
    ve([_()], re.prototype, "worldTilePath", 2);
    ve([_()], re.prototype, "playerPopulation", 2);
    ve([_()], re.prototype, "dirtyKey", 2);
    ve([U("worldTilePath")], re.prototype, "onWorldTilePath", 1);
    re = ve([K], re);
    const ll = ["onClick"],
        ul = {
            key: 0,
            class: "destination-pane-meta"
        },
        dl = {
            class: "emph"
        },
        hl = {
            key: 1,
            class: "overview-shop-wrap"
        },
        pl = {
            class: "overview-shop"
        },
        cl = {
            key: 2,
            class: "buttons-flex"
        },
        ml = {
            key: 3,
            class: "buttons-flex"
        },
        fl = {
            key: 0,
            class: "destination-pane-meta"
        },
        gl = {
            key: 0,
            class: "errors"
        },
        vl = {
            class: "buttons-flex"
        },
        yl = {
            class: "emph"
        },
        wl = {
            class: "buttons-flex"
        },
        bl = {
            key: 0,
            class: "destination-pane"
        },
        kl = {
            key: 1,
            class: "destination-pane-title"
        },
        $l = {
            key: 2,
            class: "destination-pane-meta"
        },
        Tl = {
            class: "buttons-flex"
        },
        Cl = ["src"],
        Sl = ["src", "data-dirty"],
        Pl = {
            class: "region-sprites"
        },
        Ol = {
            class: "region-type-tag"
        },
        Ml = {
            class: "region-type-tag"
        },
        Il = {
            class: "region-type-tag"
        },
        Al = {
            class: "region-type-tag"
        },
        El = ["onClick"],
        _l = {
            class: "region-type-tag"
        },
        Dl = {
            class: "overview-map-place-overlay-meta"
        },
        Ll = {
            class: "with-sprite"
        },
        Rl = {
            class: "with-sprite-inline"
        },
        ql = ["onClick"],
        Nl = {
            class: "overview-map-legend"
        },
        Hl = {
            class: "decorative"
        },
        Bl = {
            class: "overview-map-legend-section"
        },
        Wl = ["onClick"],
        Ul = {
            class: "with-sprite"
        },
        jl = {
            class: "overview-map-legend-section"
        },
        Fl = ["onClick"],
        zl = {
            key: 0,
            class: "overview-map-legend-item-metas"
        },
        Vl = {
            class: "with-sprite"
        },
        Yl = {
            class: "emph"
        },
        Gl = {
            class: "overview-map-legend-section"
        },
        Xl = ["onClick"],
        Kl = {
            key: 0,
            class: "overview-map-legend-item-metas"
        },
        Ql = {
            class: "with-sprite"
        },
        Jl = {
            class: "emph"
        },
        Zl = ["onClick"],
        xl = {
            key: 0,
            class: "overview-map-legend-item-metas"
        },
        eu = {
            class: "with-sprite"
        },
        tu = {
            class: "emph"
        };

    function su(e, t, s, i, n, r) {
        const l = f("top-loader"),
            c = f("sprite"),
            g = f("stars"),
            w = f("hold-btn"),
            v = f("tour"),
            E = f("orna-footer");
        return a(), u("div", {
            class: "overview-map-outer",
            ref: "outerMap",
            onTouchstart: t[7] || (t[7] = (...m) => e.onTouchStart && e.onTouchStart(...m)),
            onTouchend: t[8] || (t[8] = (...m) => e.onTouchStop && e.onTouchStop(...m)),
            onTouchmove: t[9] || (t[9] = (...m) => e.onTouchMove && e.onTouchMove(...m))
        }, [e.loading ? (a(), k(l, {
            key: 0
        })) : p("", !0), e.questTargets && e.questTargets.length ? (a(), u("div", {
            key: 1,
            class: "overview-map-targets",
            onClick: t[0] || (t[0] = m => e.findRegionById(e.questTargets[0]))
        }, [(a(!0), u(I, null, N(e.questTargets, m => (a(), u("div", {
            class: "overview-map-target",
            onClick: C => e.findRegionById(m)
        }, [h(c, {
            src: m.sprite
        }, null, 8, ["src"])], 8, ll))), 256))])) : p("", !0), h(O, {
            name: "slide-fade"
        }, {
            default: y(() => [e.clickedTown ? (a(), u("div", {
                class: "destination-pane",
                key: e.clickedTown.uuid
            }, [o("div", {
                class: A(["destination-pane-title", {
                    "long-title": e.placeName(e.clickedTown).length > 15
                }])
            }, d(e.placeName(e.clickedTown)), 3), e.clickedTown.tier && e.clickedTown.tier > 1 ? (a(), u("div", ul, [h(g, {
                value: e.clickedTown.tier
            }, null, 8, ["value"])])) : p("", !0), o("div", dl, d(e.clickedTown.description), 1), e.hasVisitedTown && e.clickedTown.uuid != "home" ? (a(), u("div", hl, [(a(!0), u(I, null, N(e.clickedTown.shops, m => (a(), u("div", pl, "• " + d(m.name), 1))), 256))])) : p("", !0), t[10] || (t[10] = o("hr", null, null, -1)), e.clickedTown.uuid == "home" ? (a(), u("div", cl, [h(w, {
                disabled: e.loading,
                onOnFinish: t[1] || (t[1] = m => e.fastTravel(e.clickedTown)),
                time: 501
            }, {
                default: y(() => [$(d(e.$t("Warp here")), 1)]),
                _: 1
            }, 8, ["disabled"])])) : (a(), u("div", ml, [h(w, {
                disabled: e.loading,
                onOnFinish: e.travelToTown,
                time: 501
            }, {
                default: y(() => [$(d(e.$t("Travel here")), 1)]),
                _: 1
            }, 8, ["disabled", "onOnFinish"])]))])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "slide-fade"
        }, {
            default: y(() => [e.clickedPlace ? (a(), u("div", {
                class: "destination-pane",
                key: e.clickedPlace.uuid
            }, [o("div", {
                class: A(["destination-pane-title", {
                    "long-title": e.clickedPlace.name.length > 15
                }])
            }, d(e.clickedPlace.name), 3), e.clickedPlace.tier && e.clickedPlace.tier > 1 ? (a(), u("div", fl, [h(g, {
                value: e.clickedPlace.tier
            }, null, 8, ["value"])])) : p("", !0), e.clickedPlace.type == "waygate" ? (a(), u(I, {
                key: 1
            }, [o("div", null, d(e.$t("Waygates found in the world may be returned to at will.")), 1), e.nextTravel > 0 ? (a(), u("div", gl, d(e.$t("Can be used in:")) + " " + d(e.$filters.timeFormat(e.nextTravel)), 1)) : p("", !0), o("div", vl, [h(w, {
                disabled: e.loading || e.nextTravel > 0,
                "is-primary": "",
                onOnFinish: t[2] || (t[2] = m => e.fastTravel(e.clickedPlace)),
                time: 500
            }, {
                default: y(() => [$(d(e.$t("Warp here")), 1)]),
                _: 1
            }, 8, ["disabled"])])], 64)) : (a(), u(I, {
                key: 2
            }, [o("div", yl, d(e.clickedPlace.description), 1), t[11] || (t[11] = o("hr", null, null, -1)), o("div", wl, [h(w, {
                disabled: e.loading,
                onOnFinish: e.travelToTile,
                time: 500
            }, {
                default: y(() => [$(d(e.$t("Travel here")), 1)]),
                _: 1
            }, 8, ["disabled", "onOnFinish"])])], 64))])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "slide-fade"
        }, {
            default: y(() => [e.clickedTile ? (a(), u("div", bl, [e.clickedRegion ? (a(), u("div", {
                key: 0,
                class: A(["destination-pane-title", {
                    "long-title": e.clickedRegion.name.length > 15
                }])
            }, d(e.clickedRegion.name), 3)) : (a(), u("div", kl, d(e.$t("The Wilds")), 1)), e.clickedRegion && e.clickedRegion.tier && e.clickedRegion.tier > 1 ? (a(), u("div", $l, [h(g, {
                value: e.clickedRegion.tier
            }, null, 8, ["value"])])) : p("", !0), o("div", null, d(e.$t("A region of Aethric between towns.")), 1), t[12] || (t[12] = o("hr", null, null, -1)), o("div", Tl, [h(w, {
                disabled: e.loading,
                onOnFinish: e.travelToTile,
                time: 500
            }, {
                default: y(() => [$(d(e.$t("Travel here")), 1)]),
                _: 1
            }, 8, ["disabled", "onOnFinish"])])])) : p("", !0)]),
            _: 1
        }), o("div", {
            class: "overview-map-inner",
            style: q({
                width: e.scaledMapWidth + "px",
                height: e.scaledMapHeight + "px"
            })
        }, [o("div", {
            class: "overview-map-background",
            style: q({
                width: e.scaledMapWidth + "px",
                height: e.scaledMapHeight + "px"
            }),
            onClick: t[3] || (t[3] = Ce((...m) => e.mapClicked && e.mapClicked(...m), ["self"]))
        }, null, 4), e.fog ? (a(), u("div", {
            key: 0,
            class: "overview-map-fog",
            style: q({
                backgroundImage: "url(" + e.fog + ")",
                width: e.scaledMapWidth + "px",
                height: e.scaledMapHeight + "px"
            })
        }, null, 4)) : p("", !0), o("canvas", {
            class: "overview-map-canvas",
            ref: "mapCanvas",
            style: q({
                width: e.scaledMapWidth + "px",
                height: e.scaledMapHeight + "px"
            })
        }, null, 4), t[13] || (t[13] = o("div", {
            class: "overview-map-vignette"
        }, null, -1)), o("img", {
            class: "overview-map-player",
            style: q({
                transform: e.posToCssTranslate(e.location)
            }),
            src: e.userSprite,
            ref: "playerPosition"
        }, null, 12, Cl), e.playerPopulation ? (a(!0), u(I, {
            key: 1
        }, N(Object.keys(e.playerPopulation.nodes), m => (a(), u("img", {
            class: "overview-map-player",
            style: q({
                transform: e.posToCssTranslate(e.playerPopulation.nodes[m].location)
            }),
            src: e.APP_CONFIG.STATIC_URL + e.playerPopulation.nodes[m].entity.sprite,
            "data-dirty": e.dirtyKey + "__" + m
        }, null, 12, Sl))), 256)) : p("", !0), e.regionsHighlighted.length > 0 ? (a(), k(v, {
            key: 2,
            id: "worldmap-highlight"
        })) : (a(), k(v, {
            key: 3,
            id: "worldmap"
        })), (a(!0), u(I, null, N(e.regions, ([m, C], L) => (a(), u("div", {
            class: A(["overview-map-region-overlay", {
                "overview-map-region-overlay-highlighted": e.regionsHighlighted.includes(m.uuid),
                first: e.regionsHighlighted.indexOf(m.uuid) == 0
            }]),
            key: m.uuid,
            style: q({
                transform: C
            })
        }, [$(d(m.name), 1), o("div", Pl, [(a(!0), u(I, null, N(e.monsterSpritesInRegion(m.uuid), b => (a(), k(c, {
            class: "region-sprite",
            key: b,
            src: b
        }, null, 8, ["src"]))), 128))])], 6))), 128)), (a(!0), u(I, null, N(e.dungeons, ([m, C], L) => (a(), u("div", {
            class: A(["overview-map-region-overlay", {
                "overview-map-region-overlay-highlighted": e.poisHighlighted.includes(m.uuid)
            }]),
            key: m.uuid + "poi-highlight",
            style: q({
                transform: C
            })
        }, null, 6))), 128)), (a(!0), u(I, null, N((e.dungeons ?? []).filter(m => m[0].poi_type == "dungeon"), ([m, C]) => (a(), u("div", {
            class: "overview-map-dungeon-overlay",
            key: m.uuid,
            style: q({
                transform: C
            })
        }, [$(d(m.name), 1), o("div", Ol, [h(c, {
            class: "sprite-16 region-type-sprite",
            src: "img/icons/dungeon.png"
        }), o("div", null, d(e.$t("Dungeon")), 1)])], 4))), 128)), (a(!0), u(I, null, N((e.dungeons ?? []).filter(m => m[0].poi_type == "arena"), ([m, C]) => (a(), u("div", {
            class: "overview-map-dungeon-overlay",
            key: m.uuid,
            style: q({
                transform: C
            })
        }, [$(d(m.name), 1), o("div", Ml, [h(c, {
            class: "sprite-16 region-type-sprite",
            src: "img/useables/arena_token.png"
        }), o("div", null, d(e.$t("Arena")), 1)])], 4))), 128)), (a(!0), u(I, null, N((e.dungeons ?? []).filter(m => m[0].poi_type == "tower" && e.user.tier >= 9), ([m, C]) => (a(), u("div", {
            class: "overview-map-dungeon-overlay",
            key: m.uuid,
            style: q({
                transform: C
            })
        }, [$(d(m.name), 1), o("div", Il, [h(c, {
            class: "sprite-16 region-type-sprite",
            src: "img/useables/tower_key.png"
        }), o("div", null, d(e.$t("Tower")), 1)])], 4))), 128)), (a(!0), u(I, null, N((e.dungeons ?? []).filter(m => m[0].poi_type == "monument" && e.user.tier >= m[0].tier), ([m, C]) => (a(), u("div", {
            class: "overview-map-dungeon-overlay",
            key: m.uuid,
            style: q({
                transform: C
            })
        }, [$(d(m.name), 1), o("div", Al, [h(c, {
            class: "sprite-16 region-type-sprite",
            src: "img/icons/dungeon.png"
        }), o("div", null, d(e.$t("Monument")), 1)])], 4))), 128)), (a(!0), u(I, null, N(e.towns, ([m, C]) => (a(), u("div", {
            class: "overview-map-place-overlay",
            key: m.uuid,
            style: q({
                transform: C
            }),
            onClick: L => e.placeClicked(m)
        }, [o("div", _l, [h(c, {
            class: "sprite-16 region-type-sprite",
            src: "img/shops/residence_clip.png"
        }), o("div", null, d(e.$t("Town")), 1)]), $(d(e.placeName(m)), 1), o("div", Dl, [(a(!0), u(I, null, N(e.questgiversForTown(m.uuid), L => (a(), u("div", Ll, [h(c, {
            src: L.sprite
        }, null, 8, ["src"]), o("span", null, d(L.name), 1)]))), 256))])], 12, El))), 128)), e.clickedTile ? (a(), u("div", {
            class: "overview-map-clicked-tile-pos",
            key: "clickedTile",
            style: q({
                transform: e.posToCssTranslate(e.clickedTile)
            })
        }, [o("div", Rl, [h(c, {
            class: "sprite-32",
            src: "img/map_mark.png"
        })])], 4)) : p("", !0), (a(!0), u(I, null, N(e.waygates, ([m, C]) => (a(), u("div", {
            class: "overview-map-waygate",
            key: m.uuid,
            style: q({
                transform: C
            }),
            onClick: L => e.placeClicked(m)
        }, null, 12, ql))), 128)), (a(!0), u(I, null, N(e.riftbreakLocations, ([m, C]) => (a(), u("div", {
            class: "overview-map-riftbreak",
            key: m.uuid + "__" + C.x + ":" + C.y,
            style: q({
                transform: C,
                background: "radial-gradient(" + m.color + " 0%, transparent 70%)"
            })
        }, d(m.name), 5))), 128))], 4), ae(o("div", {
            class: "overview-map-legend-button",
            onClick: t[4] || (t[4] = (...m) => e.openTownList && e.openTownList(...m))
        }, null, 512), [
            [zt, !e.isTownListOpen]
        ]), h(O, {
            name: "slide-right"
        }, {
            default: y(() => [ae(o("div", Nl, [o("h3", Hl, d(e.$t("Aethric")), 1), o("div", {
                class: "overview-map-legend-close-button",
                onClick: t[5] || (t[5] = m => e.isTownListOpen = !1)
            }), e.user.party && e.user.party.members.length > 0 ? (a(), u(I, {
                key: 0
            }, [o("div", Bl, d(e.$t("Party")), 1), (a(!0), u(I, null, N(e.user.party.members, m => (a(), u(I, null, [e.playerPopulation.nodes[m.uuid] ? (a(), u("div", {
                class: "overview-map-legend-item",
                onClick: C => e.findLocation({
                    y: e.playerPopulation.nodes[m.uuid].entity.location[0],
                    x: e.playerPopulation.nodes[m.uuid].entity.location[1]
                }),
                key: m.uuid
            }, [o("div", Ul, [h(c, {
                class: "sprite-16",
                src: m.sprite
            }, null, 8, ["src"]), o("span", null, d(m.username), 1)])], 8, Wl)) : p("", !0)], 64))), 256))], 64)) : p("", !0), o("div", jl, d(e.$t("Towns")), 1), (a(!0), u(I, null, N(e.towns, ([m, C]) => (a(), u(I, {
                key: m.uuid
            }, [m.uuid == "home" || e.checkHasVistedTown(m) && m.visible ? (a(), u("div", {
                key: 0,
                class: "overview-map-legend-item",
                onClick: L => e.findLocation(m.worldmap_tile)
            }, [$(d(e.placeName(m)), 1), e.questgiversForTown(m.uuid).length > 0 ? (a(), u("div", zl, [(a(!0), u(I, null, N(e.questgiversForTown(m.uuid), L => (a(), u("div", Vl, [h(c, {
                class: "sprite-16",
                src: L.sprite
            }, null, 8, ["src"]), o("span", Yl, d(L.name), 1)]))), 256))])) : p("", !0)], 8, Fl)) : p("", !0)], 64))), 128)), o("div", Gl, d(e.$t("Dungeons")), 1), (a(!0), u(I, null, N(e.dungeons, ([m, C]) => (a(), u(I, {
                key: m.uuid
            }, [m.tier <= e.user.tier && ["dungeon", "monument"].includes(m.poi_type) ? (a(), u("div", {
                key: 0,
                class: "overview-map-legend-item",
                onClick: L => e.findLocation(m.worldmap_tile)
            }, [$(d(m.name), 1), m.uuid in e.dungeonCooldowns ? (a(), u("div", Kl, [o("div", Ql, [h(c, {
                src: "img/icons/time.png"
            }), o("div", Jl, d(e.$filters.fromNow(e.dungeonCooldowns[m.uuid])), 1)])])) : p("", !0)], 8, Xl)) : p("", !0)], 64))), 128)), e.user.tier >= 9 ? (a(!0), u(I, {
                key: 1
            }, N((e.dungeons ?? []).filter(m => m && m[0].poi_type == "tower"), ([m, C]) => (a(), u("div", {
                class: "overview-map-legend-item",
                onClick: L => e.findLocation(m.worldmap_tile)
            }, [$(d(m.name), 1), m.uuid in e.dungeonCooldowns ? (a(), u("div", xl, [o("div", eu, [h(c, {
                src: "img/icons/time.png"
            }), o("div", tu, d(e.$filters.fromNow(e.dungeonCooldowns[m.uuid])), 1)])])) : p("", !0)], 8, Zl))), 256)) : p("", !0)], 512), [
                [zt, e.isTownListOpen]
            ])]),
            _: 1
        }), h(E, {
            onOnClick: e.onClose
        }, {
            right: y(() => [o("div", {
                class: "orna-footer-button destination",
                onClick: t[6] || (t[6] = m => e.findMe(!1))
            })]),
            _: 1
        }, 8, ["onOnClick"])], 544)
    }
    const iu = Q(re, [
        ["render", su]
    ]);

    function nu(e) {
        return [{
            name: window.app.$t("Worker"),
            sprite: "img/npcs/townfolk/loton/man1.png",
            conversations: [
                [window.app.$t("Be careful when traveling at night."), window.app.$t("Different foes will show themselves.")]
            ],
            places: [T.loton.uuid, T.vinland.uuid, T.avalon.uuid, T.home.uuid]
        }, {
            name: window.app.$t("Villager"),
            sprite: "img/npcs/townfolk/loton/girl2.png",
            conversations: [
                [window.app.$t("Is it raining outside of town?"), window.app.$t("I heard you may encounter different monsters when the weather is different.")]
            ],
            places: [T.loton.uuid, T.svarga.uuid, T.vinland.uuid, T.avalon.uuid, T.home.uuid]
        }, {
            name: window.app.$t("Helpful Bard"),
            sprite: "img/npcs/townfolk/loton/bard2.png",
            conversations: [
                [window.app.$t("If you see treasure chests on the ground, make sure you open them before your friends do.")]
            ],
            places: [T.loton.uuid, T.vinland.uuid, T.athantia.uuid, T.home.uuid]
        }, {
            name: window.app.$t("Noble"),
            sprite: "img/npcs/townfolk/loton/mayor1.png",
            conversations: [
                [window.app.$t("Find a piece of armor you like? The Blacksmith will make it the best it can be. Alchemists and Jewellers can add adornments to it.")]
            ],
            places: [T.loton.uuid, T.vinland.uuid, T.home.uuid]
        }, {
            name: window.app.$t("Svargan"),
            sprite: "img/npcs/townfolk/svarga/svargan1.png",
            conversations: [
                [window.app.$t("Welcome to Svarga, our town on the Svarga River.")]
            ],
            places: [T.svarga.uuid]
        }, {
            name: window.app.$t("Svargan"),
            sprite: "img/npcs/townfolk/svarga/svargan2.png",
            conversations: [
                [window.app.$t("The elves of Lythryn lies to the North of here."), window.app.$t("To be honest, they don't appreciate outsiders.")]
            ],
            places: [T.svarga.uuid]
        }, {
            name: window.app.$t("Athantian"),
            sprite: "img/npcs/townfolk/athantia/athantian1.png",
            conversations: [
                [window.app.$t("Hi! Welcome to Athantia."), window.app.$t("Pay a visit to our temple while you're here.")]
            ],
            places: [T.athantia.uuid]
        }, {
            name: window.app.$t("Athantian"),
            sprite: "img/npcs/townfolk/athantia/athantian2.png",
            conversations: [
                [window.app.$t("That Pythia...What a weird lady."), window.app.$t("I wonder why she's here.")]
            ],
            places: [T.athantia.uuid]
        }, {
            name: window.app.$t("Athantian"),
            sprite: "img/npcs/townfolk/athantia/athantian3.png",
            conversations: [
                [window.app.$t("Please visit our temple every day.")]
            ],
            places: [T.athantia.uuid]
        }, {
            name: window.app.$t("Athantian"),
            sprite: "img/npcs/townfolk/athantia/athantian4.png",
            conversations: [
                [window.app.$t("Hi!")]
            ],
            places: [T.athantia.uuid]
        }, {
            name: window.app.$t("Angler"),
            sprite: "img/npcs/townfolk/svarga/angler.png",
            conversations: [
                [window.app.$t("Heilsa. Welcome to my humble shop."), window.app.$t("Us Svargans only accept coral for our goods. Bring me your best catch and I can reward you plenty.")]
            ],
            places: [T.fishing_hut.uuid]
        }, {
            name: window.app.$t("Lythryn Elf"),
            sprite: "img/npcs/townfolk/lythryn/elf1.png",
            conversations: [
                [window.app.$t("Welcome to Lythryn.")],
                [window.app.$t("..."), window.app.$t("We don't see many humans here.")]
            ],
            places: [T.lythryn.uuid]
        }, {
            name: window.app.$t("Lythryn Elf"),
            sprite: "img/npcs/townfolk/lythryn/elf2.png",
            conversations: [
                [window.app.$t("How did you make it through our forest?")]
            ],
            places: [T.lythryn.uuid]
        }, {
            name: window.app.$t("Lythryn Elf"),
            sprite: "img/npcs/townfolk/lythryn/elf3.png",
            conversations: [
                [window.app.$t("...")]
            ],
            places: [T.lythryn.uuid]
        }, {
            name: window.app.$t("Lythryn Elf"),
            sprite: "img/npcs/townfolk/lythryn/elf4.png",
            conversations: [
                [window.app.$t("...")]
            ],
            places: [T.lythryn.uuid]
        }, {
            name: window.app.$t("Citizen"),
            sprite: "img/npcs/townfolk/avalon/avalon1.png",
            conversations: [
                [window.app.$t("This is the Kingdom of Avalon."), window.app.$t("It was once a great Kingdom, before the Fallen took most of our people."), window.app.$t("And our dear King...")]
            ],
            places: [T.avalon.uuid]
        }, {
            name: window.app.$t("Squire"),
            sprite: "img/npcs/townfolk/avalon/avalon2.png",
            conversations: [
                [window.app.$t("Some day, I will be a great Knight of Avalon."), window.app.$t("Just like Sir Balin.")]
            ],
            places: [T.avalon.uuid]
        }, {
            name: window.app.$t("Aspiring Court Mage"),
            sprite: "img/npcs/townfolk/avalon/avalon3.png",
            conversations: [
                [window.app.$t("Our Arcanist learns new spells quite often."), window.app.$t("Visit Merlin's Apprentices every day if you are looking to learn something new.")]
            ],
            places: [T.avalon.uuid]
        }, {
            name: window.app.$t("Court Mage"),
            sprite: "img/npcs/townfolk/avalon/avalon4.png",
            conversations: [
                [window.app.$t("I was once a Court Mage of Arthus's court."), window.app.$t("He was a great King, honestly.")]
            ],
            places: [T.avalon.uuid]
        }, {
            name: window.app.$t("Jotunn"),
            sprite: "img/npcs/townfolk/jotunheim/jotunheim1.png",
            conversations: [
                [window.app.$t("Well met."), window.app.$t("Welcome to what is left of the Kingdom of Jotunheim"), window.app.$t("We Jotunns are followers of the great giants."), window.app.$t("They are but a memory now.")]
            ],
            places: [T.jotunheim.uuid]
        }, {
            name: window.app.$t("Jotunn"),
            sprite: "img/npcs/townfolk/jotunheim/jotunheim2.png",
            conversations: [
                [window.app.$t("Well met.")]
            ],
            places: [T.jotunheim.uuid]
        }, {
            name: window.app.$t("Jotunn"),
            sprite: "img/npcs/townfolk/jotunheim/jotunheim3.png",
            conversations: [
                [window.app.$t("Visit our Arcanist while you are here. They may be able to teach you a trick or two.")]
            ],
            places: [T.jotunheim.uuid]
        }, {
            name: window.app.$t("Jotunn"),
            sprite: "img/npcs/townfolk/jotunheim/jotunheim4.png",
            conversations: [
                [window.app.$t("The Giant's Abyss can be found East of here."), window.app.$t("'tis a dangerous dungeon created by our ancestors.")]
            ],
            places: [T.jotunheim.uuid]
        }, {
            name: window.app.$t("Merchant"),
            sprite: "img/npcs/townfolk/suddun/suddun1.png",
            conversations: [
                [window.app.$t("Suddun is a land of trade."), window.app.$t("There isn't much for agriculture in the desert, but we've got plenty else to offer to our neighbors in Aethric.")]
            ],
            places: [T.suddun.uuid]
        }, {
            name: window.app.$t("Merchant"),
            sprite: "img/npcs/townfolk/suddun/suddun2.png",
            conversations: [
                [window.app.$t("Have coin? You've come to the right place. Visit the Bazaar often to see its unique wares.")]
            ],
            places: [T.suddun.uuid]
        }, {
            name: window.app.$t("Wandering One"),
            sprite: "img/npcs/townfolk/suddun/suddun3.png",
            conversations: [
                [window.app.$t("Well, hello.")]
            ],
            places: [T.suddun.uuid]
        }, {
            name: window.app.$t("Lost Memory"),
            sprite: "img/npcs/townfolk/balor/memory1.png",
            memory: !0,
            conversations: [
                [window.app.$t("...")]
            ],
            places: [T.balor.uuid]
        }, {
            name: window.app.$t("Lost Memory"),
            sprite: "img/npcs/townfolk/balor/memory2.png",
            memory: !0,
            conversations: [
                [window.app.$t("...")]
            ],
            places: [T.balor.uuid]
        }, {
            name: window.app.$t("Lost Memory"),
            sprite: "img/npcs/townfolk/balor/memory3.png",
            memory: !0,
            conversations: [
                [window.app.$t("...")]
            ],
            places: [T.balor.uuid]
        }, {
            name: window.app.$t("Lost Memory"),
            sprite: "img/npcs/townfolk/balor/memory4.png",
            memory: !0,
            conversations: [
                [window.app.$t("...")]
            ],
            places: [T.balor.uuid]
        }, {
            name: window.app.$t("Demonsmith"),
            sprite: "img/npcs/townfolk/balor/smith.png",
            conversations: [
                [window.app.$t("If ye gold the materials, I can Demonforge any Masterforged gear ye might 've."), window.app.$t("But it'll cost ye."), window.app.$t("And if ye don't have the gold, I've no use for ye."), window.app.$t("Ye ain't of our kind.")]
            ],
            places: [T.balor.uuid]
        }, {
            name: window.app.$t("Nothren Villager"),
            sprite: "img/npcs/townfolk/nothren/nothren1.png",
            conversations: [
                [window.app.$t("It is rumored that we Nothren came here from the far east, atop ships of great height and stature."), window.app.$t("Contrary to our name, we are not from the North.")]
            ],
            places: [T.nothren.uuid]
        }, {
            name: window.app.$t("Nothren Valkyrie"),
            sprite: "img/npcs/townfolk/nothren/nothren2.png",
            conversations: [
                [window.app.$t("The Nothren are a long line of those who tame beasts."), window.app.$t("If you are to learn our ways, your bond with your follower will grow quite strong.")]
            ],
            places: [T.nothren.uuid]
        }, {
            name: window.app.$t("Nothren Berserker"),
            sprite: "img/npcs/townfolk/nothren/nothren3.png",
            conversations: [
                [window.app.$t("'ve no time for you.")]
            ],
            places: [T.nothren.uuid]
        }, {
            name: window.app.$t("Nothren Villager"),
            sprite: "img/npcs/townfolk/nothren/nothren4.png",
            conversations: [
                [window.app.$t("Aye. Welcome to Nothren, traveler.")]
            ],
            places: [T.nothren.uuid]
        }, {
            name: window.app.$t("Dog"),
            sprite: "img/npcs/townfolk/dogs/dog1.png",
            sfx: "dog1",
            conversations: [
                [{
                    type: "branch",
                    key: "petdog",
                    message: window.app.$t("(Pet the dog?)"),
                    items: [{
                        choice: "n",
                        label: window.app.$t("No"),
                        tree: [],
                        action: "none"
                    }, {
                        choice: "y",
                        label: window.app.$t("Yes"),
                        action: "none",
                        tree: [window.app.$t("(You pet the dog.)"), window.app.$t("(The dog happily wags its tail.)")]
                    }]
                }]
            ],
            places: [T.loton.uuid, T.home.uuid, T.vinland.uuid, T.svarga.uuid]
        }, {
            name: window.app.$t("Dog"),
            sprite: "img/npcs/townfolk/dogs/dog2.png",
            sfx: "dog2",
            conversations: [
                [{
                    type: "branch",
                    key: "petdog",
                    message: window.app.$t("(Pet the dog?)"),
                    items: [{
                        choice: "n",
                        label: window.app.$t("No"),
                        tree: [],
                        action: "none"
                    }, {
                        choice: "y",
                        label: window.app.$t("Yes"),
                        action: "none",
                        tree: [window.app.$t("(You pet the dog.)"), window.app.$t("(The dog happily wags its tail.)")]
                    }]
                }]
            ],
            places: [T.loton.uuid, T.home.uuid, T.vinland.uuid, T.svarga.uuid]
        }, {
            name: window.app.$t("Direwolf"),
            sprite: "img/npcs/townfolk/dogs/direwolf.png",
            sfx: "dog1",
            conversations: [
                [{
                    type: "branch",
                    key: "petdog",
                    message: window.app.$t("(Pet the wolf?)"),
                    items: [{
                        choice: "n",
                        label: window.app.$t("No"),
                        tree: [],
                        action: "none"
                    }, {
                        choice: "y",
                        label: window.app.$t("Yes"),
                        action: "none",
                        tree: [window.app.$t("(You pet the wolf.)"), window.app.$t("(The wolf does not seem happy.)")]
                    }]
                }]
            ],
            places: [T.nothren.uuid]
        }, {
            name: window.app.$t("Direwolf"),
            sprite: "img/npcs/townfolk/dogs/direwolf.png",
            sfx: "dog1",
            conversations: [
                [{
                    type: "branch",
                    key: "petdog",
                    message: window.app.$t("(Pet the wolf?)"),
                    items: [{
                        choice: "n",
                        label: window.app.$t("No"),
                        tree: [],
                        action: "none"
                    }, {
                        choice: "y",
                        label: window.app.$t("Yes"),
                        action: "none",
                        tree: [window.app.$t("(You pet the wolf.)"), window.app.$t("(The wolf seems happy.)")]
                    }]
                }]
            ],
            places: [T.nothren.uuid]
        }, {
            name: window.app.$t("Direwolf"),
            sprite: "img/npcs/townfolk/dogs/direwolf.png",
            sfx: "dog1",
            conversations: [
                [{
                    type: "branch",
                    key: "petdog",
                    message: window.app.$t("(Pet the wolf?)"),
                    items: [{
                        choice: "n",
                        label: window.app.$t("No"),
                        tree: [],
                        action: "none"
                    }, {
                        choice: "y",
                        label: window.app.$t("Yes"),
                        action: "none",
                        tree: [window.app.$t("(You pet the wolf.)"), window.app.$t("(The wolf seems happy.)")]
                    }]
                }]
            ],
            places: [T.nothren.uuid]
        }, {
            name: window.app.$t("Wolf"),
            sprite: "img/npcs/townfolk/dogs/wolf.png",
            sfx: "dog3",
            conversations: [
                [{
                    type: "branch",
                    key: "petdog",
                    message: window.app.$t("(Pet the wolf?)"),
                    items: [{
                        choice: "n",
                        label: window.app.$t("No"),
                        tree: [],
                        action: "none"
                    }, {
                        choice: "y",
                        label: window.app.$t("Yes"),
                        action: "none",
                        tree: [window.app.$t("(You pet the wolf.)"), window.app.$t("(It bit you.)")]
                    }]
                }]
            ],
            places: [T.nothren.uuid]
        }].filter(s => s.places.includes(e))
    }
    var ou = Object.defineProperty,
        au = Object.getOwnPropertyDescriptor,
        vt = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? au(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && ou(t, s, n), n
        };
    let De = class extends X {
        constructor() {
            super(...arguments), this.town = J.place, this.placeName = Ge, this.loading = !1, this.shopStore = Wt, this.townState = null, this.storyStore = W, this.viewStateStore = R, this.targetState = x, this.environmentStore = F, this.STATIC_URL = B.STATIC_URL, this.WALK_SPEED = ct, this.openConversation = null, this.builder = null, this.buildingCollisionMap = {}, this.crowdMembers = new Set, this.emoteAnchor = null, this.playerTilePos = null, this.isHome = !1, this.mapScrollPos = null, this.questgiverCacheBuster = [Date.now(), 0]
        }
        created() {
            this.isHome = this.town.uuid == "home"
        }
        onSprite() {
            var e, t;
            (t = (e = this.scene) == null ? void 0 : e.player) == null || t.setSprite(this.user.sprite), Is.refresh("town")
        }
        onFollowerSprite() {
            var e, t;
            this.crowd ? (this.crowd.updateAppearance(this.user.uuid, this.user), Is.refresh("town")) : (t = (e = this.scene) == null ? void 0 : e.player) == null || t.setFollower(this.followerConfig ?? null)
        }
        mounted() {
            window.gigaTown = this;
            var i, n, r;
            //GIGA: Potion Refill: expose the town and its shops
            const gigaTownSelf = this;
            window.gigaTownApi = {
                uuid: () => gigaTownSelf.town ? gigaTownSelf.town.uuid : null,
                loaded: () => !!gigaTownSelf.townState,
                shops: () => {
                    if (!gigaTownSelf.townState) return [];
                    const out = [];
                    for (const b of gigaTownSelf.townState.buildings || []) out.push({
                        uuid: b.uuid,
                        name: b.name,
                        shop_type: b.shop_type,
                        type: b.type,
                        level: b.level
                    });
                    for (const s of Object.values(gigaTownSelf.town.shops || {})) out.push({
                        uuid: s.uuid,
                        name: s.name,
                        shop_type: s.shop_type,
                        type: s.type,
                        level: s.level
                    });
                    return out;
                },
                openShop: b => {
                    if (b && b.uuid) Kt({
                        uuid: b.uuid,
                        name: b.name
                    });
                },
                //GIGA: Origin Town builder: place a building the way the build menu does (same
                //GIGA: placement rules as validateTilePlacement), searching outward from the entrance
                build: (id, type, cb) => {
                    const town = gigaTownSelf.town;
                    const done = (ok, data) => { cb && cb(ok, data) };
                    if (!town || town.uuid !== "home" || !town.collision_set) { done(!1, { message: "Not in Origin Town" }); return }
                    me.get(town.map, (src, img) => {
                        const w = Math.floor(img.width / P), hgt = Math.floor(img.height / P);
                        const player = gigaTownSelf.playerTilePos, entrance = town.entrance_tile;
                        const shops = Object.values(town.shops || {});
                        const built = (gigaTownSelf.townState && gigaTownSelf.townState.buildings) || [];
                        const free = c => {
                            if (c.x < 2 || c.y < 2 || c.x > w - 3 || c.y > hgt - 3) return !1;
                            for (let i = -1; i <= 1; i++)
                                for (let n = -1; n <= 1; n++)
                                    if (town.collision_set.has(ni(c.x + i, c.y + n, w))) return !1;
                            if (player && se(c, player) < 4) return !1;
                            if (entrance && se(c, entrance) < 6) return !1;
                            for (const s of shops) if (s.uuid != "home:house" && s.doorway && se(c, s.doorway) < 4) return !1;
                            for (const b of built) if (b.doorway && se(c, b.doorway) <= 5) return !1;
                            return !0
                        };
                        const from = entrance || player || { x: Math.floor(w / 2), y: Math.floor(hgt / 2) };
                        let spot = null;
                        for (let r = 6; r <= 40 && !spot; r++)
                            for (let dx = -r; dx <= r && !spot; dx++)
                                for (const dy of [-r, r]) if (!spot && free({ x: from.x + dx, y: from.y + dy })) spot = { x: from.x + dx, y: from.y + dy };
                        if (!spot) { done(!1, { message: "No free spot to build" }); return }
                        Z(ms, {
                            x: spot.x - 4,
                            y: spot.y - 4,
                            town: town.uuid,
                            uuid: id,
                            type: type
                        }).then(n => {
                            const ok = !!(n.data && n.data.success);
                            if (ok && typeof gigaTownSelf.load === "function") gigaTownSelf.load();
                            done(ok, n.data)
                        }).catch(() => done(!1, null))
                    })
                },
                leave: () => gigaTownSelf.leave()
            };
            As(this.town, []), Tt("Town", {}), this.isHome && (F.hometown = !0), this.signals.on(dt, this.load), this.signals.on(Yt, this.leave), this.signals.on(us, this.onCameraDrawn), this.signals.on(ds, this.onCameraDrawn);
            const e = this.$refs.sceneContainer;
            let t = this.town.uuid;
            this.town.uuid === "home" && (t = `home:${((r=(n=(i=this.user.vessel)==null?void 0:i.config)==null?void 0:n.owner)==null?void 0:r.uuid)??this.user.uuid}`), ee.playerChangedPlace(t, this.town.entrance_tile);
            let s = null;
            this.environmentStore.weather === 10 ? s = "scene-map-chaos" : this.environmentStore.weather === 11 && (s = "scene-map-crimsonchaos"), this.scene = new cn({
                container: e,
                map: this.town.map,
                overlay: this.town.overlay,
                entrance: this.town.entrance_tile,
                collision: this.town.collision_set,
                partyTransitions: !0,
                mapclass: s,
                callbacks: {
                    onConversation: l => {
                        this.openConversation = l
                    },
                    onPlayerPositionUpdated: l => {
                        var c;
                        this.playerTilePos = l, (c = this.crowd) == null || c.update({
                            position: l
                        })
                    },
                    onPlayerInteract: l => {
                        this.crowd && (this.emoteAnchor = l.element)
                    }
                }
            }, () => {
                this.load(!0), this.renderMainCharacters(), this.joinTownCrowd()
            }), this.isHome || this.startCrowd(), this.town.music && Ct.play(this.town.music, !0)
        }
        startCrowd() {
            var e;
            this.scene.clearParty(), this.scene.showParty = !1, (e = this.scene.player) == null || e.setFollower(null), this.crowd = new mn(this.scene, "town", this.user.uuid, {
                onMember: t => this.crowdMembers.add(t.uuid),
                onLeft: t => this.crowdMembers.delete(t),
                onSelfLeft: () => {
                    this.isHome && this.stopCrowd()
                }
            }, `town:${this.town.uuid}`)
        }
        stopCrowd() {
            var e;
            if (this.crowd) {
                for (const t of this.crowdMembers) this.crowd.remove(t);
                this.crowd.leave(), this.crowd = null, this.crowdMembers.clear(), this.emoteAnchor = null, this.scene.showParty = !0, (e = this.scene.player) == null || e.setFollower(this.followerConfig ?? null)
            }
        }
        joinTownCrowd() {
            this.crowd && this.scene.player && (this.crowd.updateAppearance(this.user.uuid, this.user), this.crowd.join({
                position: this.scene.player.position
            }, this.town.uuid))
        }
        onEmote(e) {
            var t;
            (t = this.crowd) == null || t.emote(e)
        }
        onJoystickClick() {
            this.scene.player.stop(), this.removeOffset()
        }
        get followerConfig() {
            var s, i;
            const e = this.user.follower;
            if (!e) return;
            const t = ((i = (s = this.scene) == null ? void 0 : s.player) == null ? void 0 : i.position) ?? this.town.entrance_tile;
            return {
                name: e.name,
                sprite: e.sprite,
                uuid: "follower",
                position: {
                    x: t.x,
                    y: t.y + 1
                },
                freewalk: !1,
                scale: 1,
                disableBounds: !0
            }
        }
        renderMainCharacters() {
            this.scene.createCharacter({
                name: this.user.username,
                sprite: this.user.sprite,
                uuid: this.user.uuid,
                position: this.town.entrance_tile,
                scale: 1,
                freewalk: !1,
                conversation: null,
                renderLayer: fn,
                follower: this.crowd ? void 0 : this.followerConfig
            }, !0), Object.keys(W.questgivers).length > 0 && this.renderQuestgivers()
        }
        get townQuestgivers() {
            return Object.values(W.questgivers).filter(e => {
                var t;
                return e.questgiver_ref_id == null || e.questgiver_ref_id == ((t = this.town) == null ? void 0 : t.uuid)
            })
        }
        renderQuestgivers() {
            const e = this.town.meeting_post_tile ? this.town.meeting_post_tile : this.town.entrance_tile;
            for (let t of Object.values(W.questgivers)) {
                if (t.questgiver_ref_id != null && t.questgiver_ref_id != this.town.uuid) continue;
                let s = null;
                const i = [];
                for (let r = e.y - 7; r < e.y + 7; r++)
                    for (let l = e.x - 7; l < e.x + 7; l++) s = {
                        x: l,
                        y: r
                    }, this.scene.collides(s) || i.push(s);
                hs(ps(this.user.party ? this.user.party.uuid : this.user.uuid) + ps(t.uuid));
                const n = Ut(0, i.length);
                if (s = i[n], this.scene.createCharacter({
                        name: t.name,
                        sprite: t.sprite,
                        uuid: t.uuid,
                        position: s,
                        scale: 1,
                        freewalk: !0,
                        icon: t.icon,
                        interaction: () => zi(t.uuid)
                    }), t.autointeract) {
                    const r = `storyinit:${this.user.id}:${t.uuid}`;
                    localStorage.getItem(r) != "1" && (W.focusedQuestgiver = t, W.conversationOpen = !0, t.conversation_id ? Ve.instrumented_conversations.includes(t.conversation_id) ? bt.track(`conversation_start__${t.conversation_id}`) : console.warn("no conversation_id isnt instrumented for questgiver", t.conversation_id) : console.warn("no conversation id for questgiver", t), localStorage.setItem(r, "1"))
                }
            }
        }
        async renderAdditionalCharacters() {
            var s;
            const {
                x: e,
                y: t
            } = this.scene.player.position;
            if (this.townState.critters) {
                const i = new TextEncoder;
                for (let n of this.townState.critters) {
                    const r = i.encode(n.name).reduce((l, c) => l + c, 0);
                    hs(r);
                    for (let l = 0; l < 50; l++) {
                        const c = Ut(e - 30, e + 30),
                            g = Ut(t - 30, t + 30),
                            w = {
                                x: Ee(c, 0, this.scene.xTiles),
                                y: Ee(g, 0, this.scene.yTiles)
                            };
                        if (!this.scene.collides(w)) {
                            const v = Gt();
                            this.scene.createCharacter({
                                name: n.name,
                                sprite: n.sprite,
                                uuid: v,
                                position: w,
                                scale: n.scale,
                                freewalk: !0
                            });
                            break
                        }
                    }
                }
            }
            if (!(this.isHome && this.townState.buildings.filter(i => i.shop_type == 20).length < 2))
                for (let i of nu(this.town.uuid))
                    for (let n = 0; n < 50; n++) {
                        const r = {
                            x: Me(1, this.scene.xTiles),
                            y: Me(1, this.scene.yTiles)
                        };
                        if ((s = this.town) != null && s.entrance_tile && Xt(r, this.town.entrance_tile) < 15 || this.scene.collides(r)) continue;
                        const l = Gt();
                        this.scene.createCharacter({
                            name: i.name,
                            sprite: i.sprite,
                            uuid: l,
                            position: r,
                            sfx: i.sfx,
                            gfx: i.memory ? "ghost" : void 0,
                            scale: 1,
                            freewalk: !0,
                            conversation: Te(i.conversations)
                        });
                        break
                    }
        }
        renderPOIs() {
            this.town.exit_tile && this.scene.createPOI({
                uuid: "exit",
                name: this.$i18n.t("Return to World Map"),
                position: this.town.exit_tile,
                immersed: !1,
                onInteract: e => {
                    this.leave()
                }
            });
            for (let e of Object.values(this.town.shops)) this.scene.createPOI({
                uuid: e.uuid,
                name: e.name,
                position: e.doorway,
                immersed: !1,
                onInteract: t => {
                    Kt(t)
                }
            });
            if (this.townState.buildings.length) {
                for (let e of this.townState.buildings) this.scene.createPOI({
                    uuid: e.uuid,
                    name: e.name,
                    position: e.doorway,
                    offset: {
                        x: 0,
                        y: e.type == "tower" ? 6 : 0
                    },
                    immersed: e.type == "decor",
                    onInteract: t => {
                        Kt(t)
                    }
                }), this.scene.createBuilding({
                    uuid: e.uuid,
                    name: e.name,
                    position: e.doorway,
                    sprite: e.sprite
                });
                this.scene.setCollision()
            }
        }
        renderNPCs() {
            for (let e of this.townState.npcs)
                for (let t = 0; t < 50; t++) {
                    const s = {
                        x: Me(1, this.scene.xTiles),
                        y: Me(1, this.scene.yTiles)
                    };
                    if (!this.scene.collides(s)) {
                        let i = "";
                        (e.has_active_quests || e.has_new_quests) && (i = "!"), this.scene.createCharacter({
                            name: e.name,
                            sprite: e.sprite,
                            uuid: e.uuid,
                            position: s,
                            scale: 1,
                            freewalk: !0,
                            caption: i,
                            interaction: () => {
                                x.npc = e
                            }
                        });
                        break
                    }
                }
            for (let e of this.townState.adventurers)
                for (let t = 0; t < 50; t++) {
                    const s = {
                        x: Me(1, this.scene.xTiles),
                        y: Me(1, this.scene.yTiles)
                    };
                    if (!this.scene.collides(s)) {
                        this.scene.createCharacter({
                            name: e.name,
                            sprite: e.sprite,
                            uuid: e.uuid,
                            position: s,
                            scale: 1,
                            freewalk: !0,
                            caption: "!",
                            interaction: () => {
                                x.adventurer = e
                            }
                        });
                        break
                    }
                }
        }
        leave() {
            var e;
            te.pushIntent("leave_town"), R.unloading = !0, Z(cs, {
                town_uuid: this.town.uuid,
                action: "exited"
            }), (e = this.crowd) == null || e.leave(), this.crowd = null, this.scene.unload(() => {
                this.$emit("on-close"), this.scene.destroy(), J.place = null, J.buildings = null, Wt.shop = null, Wt.intent = null, Qt("world")
            })
        }
        onCameraDrawn() {
            this.scene.guide && this.scene.guide.determinePosition();
            const e = this.scene.outer.scrollTop,
                t = this.scene.outer.scrollLeft;
            this.mapScrollPos = {
                x: t,
                y: e
            }
        }
        highlightedTile() {
            const t = (W.metaHints ?? []).filter(s => (s.req_key == "meet_npc" || s.req_key == "build") && s.town_hint.town_id == this.town.uuid && s.questgiver_hint);
            if (t.length > 0) {
                const s = t[0];
                if (!(s.questgiver_hint.questgiver_uuid in this.scene.characters)) return console.warn(`expected questgiver ("${s.questgiver_hint.questgiver_uuid}") is not in scene. pathing to exit instead`), console.warn("re-searching for character because itll get loaded in via server, instead of already being present in scene on load"), this.town.exit_tile;
                const i = this.scene.characters[s.questgiver_hint.questgiver_uuid];
                let [n, r] = this.scene.getPath(this.scene.player.position, i.position);
                return r ? (console.error("pathfind to questgiver not successful"), this.town.exit_tile) : i.position
            } else console.log("no metahints to highlight, pathing to exit");
            return this.town.exit_tile
        }
        unmounted() {
            if (window.gigaTown === this) window.gigaTown = null;
            var e;
            //GIGA: Potion Refill: clear the town bridge
            window.gigaTownApi = null;
            (e = this.crowd) == null || e.leave(), this.crowd = null, this.scene.destroy(), this.signals.off(dt, this.load), this.signals.off(Yt, this.leave), this.signals.off(us, this.onCameraDrawn), this.signals.off(ds, this.onCameraDrawn), this.isHome && (F.hometown = !1), Tt("Map", {})
        }
        load(e = !1) {
            this.loading = !0, Z(Vi, {
                town_uuid: this.town.uuid
            }).then(t => {
                this.townState = t.data.result, this.loading = !1, As(this.town, t.data.result.buildings), Z(cs, {
                    town_uuid: this.town.uuid,
                    action: "entered"
                });
                for (const s of Object.values(this.scene.pois)) try {
                    s.remove()
                } catch {}
                for (const s of Object.values(this.scene.buildings)) try {
                    s.remove()
                } catch {}
                this.onLoaded(e)
            })
        }
        removeOffset() {
            ne.resetOffset()
        }
        onMovementJoystick(e) {
            this.scene.applyJoystick(e)
        }
        clickedMetaHint(e) {
            switch (console.log(e, "clicked with req_key", e.req_key, "and req_meta_hint", e.req_meta_hint), e.req_key) {
                case "monsters":
                    this.openCodexForMonster(e.req_meta_hint.amount.thing);
                    break;
                case "meet_npc":
                    this.autoPathToMetaHint(e);
                    break;
                case "items":
                    this.autoPathToMetaHint(e);
                    break;
                case "build":
                    this.autoPathToMetaHint(e);
                    break;
                case "follower":
                    this.autoPathToMetaHint(e);
                    break;
                default:
                    Ys(e.req_key)
            }
        }
        openCodexForMonster(e) {
            te.pushIntent("open_codex"), G.play("click"), R.codex = {
                entry: e,
                open: !0
            }
        }
        autoPathToMetaHint(e) {
            if (!e.town_hint) {
                console.warn("no town hint in metahint");
                return
            }
            if (!e.questgiver_hint) {
                console.warn("no questgiver hint in metahint");
                return
            }
            if (e.town_hint.town_id != this.town.uuid) {
                console.log("not in the same town");
                let [n, r] = this.scene.getPath(this.scene.player.position, this.town.exit_tile);
                if (r) {
                    console.error("pathfind to town exit not successful");
                    return
                }
                n.pop(), this.scene.player.setPath(n);
                return
            }
            if (!(e.questgiver_hint.questgiver_uuid in this.scene.characters)) {
                console.log("questgiver not in scene");
                return
            }
            const t = this.scene.characters[e.questgiver_hint.questgiver_uuid];
            let [s, i] = this.scene.getPath(this.scene.player.position, t.position);
            if (i) {
                console.error("pathfind to questgiver not successful");
                return
            }
            s.pop(), this.scene.player.setPath(s)
        }
        onLoaded(e = !1) {
            if (this.renderPOIs(), this.renderNPCs(), this.isHome && this.scene.player && (this.townState.crowd && !this.crowd ? (this.startCrowd(), this.joinTownCrowd()) : this.townState.crowd || this.stopCrowd()), e) {
                for (let t of this.townState.players)
                    for (let s = 0; s < 20; s++) t.uuid != this.user.uuid;
                this.renderAdditionalCharacters(), setTimeout(() => {
                    this.scene.validate()
                }, 1e3)
            }
        }
        onBuilderProvided(e) {
            this.builder = e, this.scene.createCharacter(e)
        }
        updatePartyLocations(e, t) {
            const s = t;
            if (s.uuid != this.user.uuid)
                if (s.uuid in this.scene.characters) {
                    if (s.location == null) {
                        this.scene.characters[s.uuid].remove();
                        return
                    } else if (!this.scene.characters[s.uuid].walking) {
                        let [i, n] = this.scene.getPath(this.scene.characters[s.uuid].position, s.location);
                        this.scene.characters[s.uuid].setPath(i)
                    }
                } else this.scene.createCharacter({
                    name: "",
                    sprite: s.sprite,
                    uuid: s.uuid,
                    position: s.location,
                    scale: 1,
                    freewalk: !1,
                    interaction: () => {
                        R.playerProfile = s.uuid
                    }
                })
        }
        onStoryProvided() {
            return this.highlightedTile()
        }
    };
    vt([_()], De.prototype, "user", 2);
    vt([U("user.sprite")], De.prototype, "onSprite", 1);
    vt([U("user.follower", {
        deep: !0
    })], De.prototype, "onFollowerSprite", 1);
    vt([U("storyStore.questgivers")], De.prototype, "renderQuestgivers", 1);
    De = vt([K({
        emits: ["on-close"]
    })], De);
    const ru = {
            ref: "sceneContainer"
        },
        lu = {
            key: 3,
            class: "playerbar-floating"
        },
        uu = {
            class: "playerbar-item-name"
        },
        du = {
            class: "scene-ui"
        },
        hu = {
            class: "area-name"
        };

    function pu(e, t, s, i, n, r) {
        var Oe, Ne;
        const l = f("top-loader"),
            c = f("townmap"),
            g = f("conversation"),
            w = f("story-provider"),
            v = f("gameorbs"),
            E = f("home-builder"),
            m = f("sprite"),
            C = f("shop-router"),
            L = f("itembag"),
            b = f("weather-nighttime"),
            V = f("weather-sun"),
            M = f("weather-rain"),
            Y = f("weather-snow"),
            Pe = f("weather-moon"),
            be = f("weather-chaos"),
            ke = f("adventurer"),
            Ze = f("npc"),
            xe = f("avalon-playerbar"),
            et = f("avalon-character-menu"),
            tt = f("joystick"),
            qe = f("avalon-world-clock"),
            st = f("emote-picker");
        return a(), u("div", null, [e.loading ? (a(), k(l, {
            key: 0,
            delayed: "",
            text: e.$t("Loading town...")
        }, null, 8, ["text"])) : p("", !0), o("div", null, [o("div", ru, null, 512)]), o("div", null, [h(O, {
            name: "map-zoom"
        }, {
            default: y(() => [e.townState && e.viewStateStore.townMapOpen ? (a(), k(c, {
                key: 0,
                user: e.user,
                scene: e.scene,
                position: e.playerTilePos || e.scene.player.position,
                town: e.town,
                buildings: e.townState.buildings,
                entranceTile: e.town.entrance_tile,
                exitTile: e.town.exit_tile
            }, null, 8, ["user", "scene", "position", "town", "buildings", "entranceTile", "exitTile"])) : p("", !0)]),
            _: 1
        })]), e.openConversation ? (a(), k(g, {
            key: 1,
            tree: e.openConversation.conversation,
            speaker: {
                name: e.openConversation.name,
                sprite: e.openConversation.sprite,
                conversation: null,
                uuid: e.openConversation.uuid
            },
            user: e.user,
            onOnFinish: t[0] || (t[0] = $e => e.openConversation = null)
        }, null, 8, ["tree", "speaker", "user"])) : p("", !0), h(w, {
            user: e.user,
            onOnProvided: e.onStoryProvided
        }, null, 8, ["user", "onOnProvided"]), h(v, {
            user: e.user,
            questgivers: e.townQuestgivers,
            "questgivers-only": ""
        }, null, 8, ["user", "questgivers"]), e.isHome && e.townState && e.townState.build_enabled ? (a(), k(E, {
            key: 2,
            onOnCharacterProvided: e.onBuilderProvided,
            onOnComplete: e.load,
            user: e.user,
            town: e.town,
            buildings: e.townState.buildings,
            playerTilePos: e.playerTilePos || e.scene.player.position,
            scene: e.scene
        }, null, 8, ["onOnCharacterProvided", "onOnComplete", "user", "town", "buildings", "playerTilePos", "scene"])) : p("", !0), e.builder && e.isHome && e.townState && e.townState.build_enabled && !e.openConversation ? (a(), u("div", lu, [o("div", {
            class: "playerbar-item",
            onClick: t[1] || (t[1] = $e => e.openConversation = e.builder)
        }, [h(m, {
            src: e.builder.sprite
        }, null, 8, ["src"]), o("div", uu, d(e.$t("Build")), 1)])])) : p("", !0), h(C, {
            user: e.user
        }, null, 8, ["user"]), h(L, {
            user: e.user
        }, null, 8, ["user"]), e.environmentStore.nighttime ? (a(), k(b, {
            key: 4
        })) : p("", !0), e.environmentStore.weather === 0 ? (a(), k(V, {
            key: 5
        })) : p("", !0), e.environmentStore.weather === 1 ? (a(), k(M, {
            key: 6
        })) : p("", !0), e.environmentStore.weather === 2 ? (a(), k(Y, {
            key: 7
        })) : p("", !0), e.environmentStore.weather === 9 ? (a(), k(Pe, {
            key: 8
        })) : p("", !0), e.environmentStore.weather === 10 || e.environmentStore.weather === 11 ? (a(), k(be, {
            key: 9
        })) : p("", !0), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.adventurer ? (a(), k(ke, {
                key: 0,
                user: e.user,
                adventurer: e.targetState.adventurer,
                onOnClose: t[2] || (t[2] = $e => e.targetState.adventurer = null)
            }, null, 8, ["user", "adventurer"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.npc ? (a(), k(Ze, {
                key: 0,
                user: e.user,
                npc: e.targetState.npc,
                onOnClose: t[3] || (t[3] = $e => e.targetState.npc = null)
            }, null, 8, ["user", "npc"])) : p("", !0)]),
            _: 1
        }), h(xe, {
            place: e.town,
            user: e.user,
            ref: "playerBar",
            onOnReturn: e.leave,
            onClickedMetahint: e.clickedMetaHint
        }, null, 8, ["place", "user", "onOnReturn", "onClickedMetahint"]), e.viewStateStore.statusOpen ? (a(), k(et, {
            key: 10,
            ref: "menu",
            user: e.user
        }, null, 8, ["user"])) : p("", !0), h(tt, {
            onOnMove: e.onMovementJoystick,
            onOnRelease: e.onJoystickClick
        }, null, 8, ["onOnMove", "onOnRelease"]), h(qe, {
            user: e.user
        }, null, 8, ["user"]), h(st, {
            anchor: e.emoteAnchor,
            onOnEmote: e.onEmote,
            onOnClose: t[4] || (t[4] = $e => e.emoteAnchor = null)
        }, null, 8, ["anchor", "onOnEmote"]), o("div", du, [e.town ? (a(), u("div", {
            key: 0,
            class: A(["location-overlay", {
                "location-overlay-vessel": (Ne = (Oe = e.user.vessel) == null ? void 0 : Oe.config) == null ? void 0 : Ne.owner
            }])
        }, [o("div", hu, d(e.placeName(e.town)), 1)], 2)) : p("", !0)])])
    }
    const cu = Q(De, [
        ["render", pu]
    ]);
    var mu = Object.defineProperty,
        fu = Object.getOwnPropertyDescriptor,
        ye = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? fu(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && mu(t, s, n), n
        };
    let le = class extends X {
        constructor() {
            super(...arguments), this.viewStateStore = R, this.storyStore = W, this.placeName = Ge, this.STATIC_URL = B.STATIC_URL, this.width = null, this.height = null
        }
        positionUpdated() {
            this.centerOnPlayer()
        }
        centerOnPlayer() {
            this.$el.scrollTo({
                top: this.position.y * 16 - window.innerHeight / 2,
                left: this.position.x * 16 - window.innerWidth / 2
            })
        }
        mounted() {
            me.get(this.town.map, (e, t) => {
                this.width = t.width, this.height = t.height, setTimeout(this.centerOnPlayer, 50)
            })
        }
        tileToPixel(e) {
            return {
                x: e.x * 16,
                y: e.y * 16
            }
        }
        pixelToCss(e) {
            return {
                x: `${e.x}px`,
                y: `${e.y}px`
            }
        }
        getBuildingMapStyleParams(e) {
            let t = e.type == "decor" ? 16 : 128,
                s = e.type == "decor" ? 16 : 128,
                i = this.pixelToCss(this.tileToPixel(e.tile));
            return {
                width: t + "px",
                height: s + "px",
                left: i.x,
                top: i.y
            }
        }
        getShopMapStyleParams(e) {
            console.log("this.town.npcs", this.town.npcs);
            let t = this.pixelToCss(this.tileToPixel(e.doorway));
            return {
                left: t.x,
                top: t.y,
                position: "absolute",
                transform: "translate(-50%, 100%)"
            }
        }
        getQuestgiverMapStyleParams(e) {
            if (this.scene == null) return console.log("no scene"), {};
            const t = this.scene.characters[e.uuid] || null;
            if (t == null) return console.log("no character for questgiver", e), {};
            let s = this.pixelToCss(this.tileToPixel(t.position));
            return {
                left: s.x,
                top: s.y,
                position: "absolute",
                transform: "translate(-50%, 100%)",
                "text-align": "center"
            }
        }
        get questgivers() {
            return Object.values(W.questgivers).filter(e => e.questgiver_ref_id != null && e.questgiver_ref_id == this.town.uuid)
        }
        getEntryExitMapStyleParams(e) {
            let t = this.pixelToCss(this.tileToPixel(e));
            return {
                left: t.x,
                top: t.y
            }
        }
        clickedMap(e) {
            const t = H.create(e.offsetX, e.offsetY).map(i => i / 16).map(Math.floor);
            this.scene.collides(t) || this.scene.planWalk(t)
        }
    };
    ye([_()], le.prototype, "user", 2);
    ye([_()], le.prototype, "town", 2);
    ye([_()], le.prototype, "buildings", 2);
    ye([_()], le.prototype, "position", 2);
    ye([_()], le.prototype, "scene", 2);
    ye([_()], le.prototype, "entranceTile", 2);
    ye([_()], le.prototype, "exitTile", 2);
    ye([U("position")], le.prototype, "positionUpdated", 1);
    le = ye([K], le);
    const gu = {
            class: "town-overview-map"
        },
        vu = ["src"],
        yu = {
            class: "town-map-building-name"
        },
        wu = {
            class: "town-map-building-name"
        },
        bu = {
            class: "scene-ui"
        },
        ku = {
            class: "area-name"
        };

    function $u(e, t, s, i, n, r) {
        var g, w;
        const l = f("orna-footer"),
            c = f("sprite");
        return a(), u("div", gu, [h(l, {
            onOnClick: t[0] || (t[0] = v => e.viewStateStore.townMapOpen = !1)
        }), e.width && e.height ? (a(), u("div", {
            key: 0,
            class: "town-overview-inner-wrap",
            style: q({
                width: e.width + "px",
                height: e.height + "px"
            })
        }, [o("img", {
            onClick: t[1] || (t[1] = (...v) => e.clickedMap && e.clickedMap(...v)),
            src: e.STATIC_URL + e.town.map,
            style: q({
                width: e.width + "px",
                height: e.height + "px"
            })
        }, null, 12, vu), h(c, {
            class: "town-map-player",
            src: e.user.sprite,
            style: q({
                top: e.position.y * 16 + "px",
                left: e.position.x * 16 + "px"
            })
        }, null, 8, ["src", "style"]), e.buildings ? (a(!0), u(I, {
            key: 0
        }, N(e.buildings, v => (a(), u("div", {
            class: "town-map-building",
            style: q(e.getBuildingMapStyleParams(v))
        }, [h(c, {
            src: v.sprite
        }, null, 8, ["src"]), o("div", yu, d(v.name), 1)], 4))), 256)) : p("", !0), (a(!0), u(I, null, N(e.town.shops, v => (a(), u("div", {
            style: q(e.getShopMapStyleParams(v))
        }, [o("div", wu, d(v.name), 1)], 4))), 256)), (a(!0), u(I, null, N(e.questgivers, v => (a(), u("div", {
            style: q(e.getQuestgiverMapStyleParams(v))
        }, [h(c, {
            src: v.sprite
        }, null, 8, ["src"]), o("div", null, d(v.name), 1)], 4))), 256)), e.exitTile ? (a(), u("div", {
            key: 1,
            class: "town-map-exit",
            style: q(e.getEntryExitMapStyleParams(e.exitTile))
        }, d(e.$t("Return to World Map")), 5)) : p("", !0)], 4)) : p("", !0), o("div", bu, [e.town ? (a(), u("div", {
            key: 0,
            class: A(["location-overlay", {
                "location-overlay-vessel": (w = (g = e.user.vessel) == null ? void 0 : g.config) == null ? void 0 : w.owner
            }])
        }, [o("div", ku, d(e.placeName(e.town)), 1)], 2)) : p("", !0)])])
    }
    const Tu = Q(le, [
        ["render", $u]
    ]);
    var Cu = Object.defineProperty,
        Su = Object.getOwnPropertyDescriptor,
        Le = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Su(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && Cu(t, s, n), n
        };
    let fe = class extends X {
        constructor() {
            super(...arguments), this.buildOpen = !1, this.loading = !1, this.openTab = "buildings", this.buildables = [], this.intent = null, this.arranging = !1, this.renaming = !1, this.townName = "", this.placeName = Ge, this.STATIC_URL = B.STATIC_URL, this.gof = null
        }
        onBuildOpen() {
            this.buildOpen && this.load()
        }
        mounted() {
            const t = "gof:met2";
            let s = [{
                type: "branch",
                key: "buildchoice",
                message: this.$i18n.t("Am I building something today?"),
                items: [{
                    choice: "n",
                    label: this.$i18n.t("No"),
                    tree: [],
                    action: "none"
                }, {
                    choice: "y",
                    label: this.$i18n.t("Yes"),
                    tree: [],
                    action: () => {
                        this.buildOpen = !1, this.buildOpen = !0
                    }
                }]
            }];
            localStorage.getItem(t) == null && (localStorage.setItem(t, "1"), s = [this.$i18n.t("Aye, traveler."), this.$i18n.t("Pleasure to meet ye."), this.$i18n.t("The name's Gofannon. Samson says you'll need my help building out your Origin Town."), this.$i18n.t("An Unfelled's home is of dire importance. Here, we can build buildings of many a use."), this.$i18n.t("I'll help ye. I'll even build ye your first Shop for free. But ye free ride ends there, I'm afraid."), {
                type: "branch",
                key: "buildchoice",
                message: this.$i18n.t("Shall we get started, then?"),
                items: [{
                    choice: "n",
                    label: this.$i18n.t("No"),
                    tree: [],
                    action: "none"
                }, {
                    choice: "y",
                    label: this.$i18n.t("Yes"),
                    tree: [],
                    action: () => {
                        this.buildOpen = !0
                    }
                }]
            }]), this.gof = {
                name: this.$i18n.t("Gofannon"),
                sprite: "img/npcs/gof.png",
                position: {
                    x: 26,
                    y: 48
                },
                uuid: "gof",
                scale: 1,
                freewalk: !0,
                conversation: s,
                icon: "img/icons/build.png"
            }, Gt(), this.gofAnimId = setInterval(() => {
                const i = W.metaHints.map(l => l.req_key).find(l => l == "build");
                if (this.scene == null) {
                    console.log("no scene");
                    return
                }
                if (this.gof == null) {
                    console.log("no gof");
                    return
                }
                const n = this.scene.characters[this.gof.uuid];
                if (!n) return;
                const r = n.wrap.querySelector(".scene-character-icon");
                if (r == null) {
                    console.log("no caption el");
                    return
                }
                i == null && (r.classList.remove("shake-small-1"), r.innerHTML = ""), r.classList.contains("shake-small-1") ? r.classList.remove("shake-small-1") : r.classList.add("shake-small-1")
            }, 1e3), this.$emit("on-character-provided", this.gof)
        }
        unmounted() {
            clearInterval(this.gofAnimId)
        }
        load() {
            this.loading = !0, xt(ms).then(t => {
                if (t.data.success) {
                    this.buildables = t.data.result;
                    const s = W.metaHints.filter(i => i.req_key == "build").map(i => i.req_meta_hint.cls_key != "build" ? (console.log("invalid hintmeta", i), null) : i.req_meta_hint.amount.thing).filter(i => i != null);
                    this.buildables.forEach(i => {
                        s.includes(i.shop_type) && (i.is_quest = !0)
                    }), this.buildables.sort((i, n) => {
                        const r = s.includes(i.shop_type),
                            l = s.includes(n.shop_type);
                        return r && !l ? -1 : !r && l ? 1 : 0
                    }), this.loading = !1
                }
            })
        }
        renameTown() {
            if (this.townName.trim().length < 3) {
                this.showError(this.$i18n.t("New town name is too short"));
                return
            }
            this.loading = !0, Z(Yi, {
                name: this.townName
            }).then(t => {
                this.loading = !1, t.data.success && (gn.name = t.data.name, this.renaming = !1, this.townName = "", this.showMessage(this.$i18n.t("Town has been renamed")), this.signals.send(Ae))
            })
        }
        save(t) {
            this.loading = !0;
            const s = this.intent.id,
                i = this.intent.type;
            this.intent = null, Z(ms, {
                x: t.x,
                y: t.y,
                town: this.town.uuid,
                uuid: s,
                type: i
            }).then(n => {
                n.data.success && (this.loading = !1, Gs.stack.push(n.data.result), this.$emit("on-complete"), this.load(), this.buildOpen = !1, this.signals.send(Ae), this.signals.send(Xs), this.signals.send(Gi))
            })
        }
    };
    Le([_()], fe.prototype, "user", 2);
    Le([_()], fe.prototype, "town", 2);
    Le([_()], fe.prototype, "buildings", 2);
    Le([_()], fe.prototype, "playerTilePos", 2);
    Le([_()], fe.prototype, "scene", 2);
    Le([U("buildOpen")], fe.prototype, "onBuildOpen", 1);
    fe = Le([K], fe);
    const Pu = {
            key: 0,
            class: "orna-modal"
        },
        Ou = {
            class: "orna-tabs"
        },
        Mu = {
            class: "orna-modal-content"
        },
        Iu = {
            key: 0,
            class: "orna-tab-content"
        },
        Au = {
            class: "margined"
        },
        Eu = {
            class: "section-header"
        },
        _u = {
            class: "inventory"
        },
        Du = {
            class: "inventory-section"
        },
        Lu = {
            class: "inventory-item-icon-wrap"
        },
        Ru = {
            class: "inventory-item-name"
        },
        qu = {
            class: "inventory-item-icon-wrap"
        },
        Nu = {
            class: "inventory-item-name"
        },
        Hu = {
            key: 0,
            class: "orna-tab-content"
        },
        Bu = {
            class: "home-builder-option-wrap"
        },
        Wu = {
            class: "home-builder-option-info"
        },
        Uu = {
            key: 0,
            class: "float-right"
        },
        ju = {
            class: "home-builder-option-name"
        },
        Fu = {
            class: "home-builder-option-description emph"
        },
        zu = {
            class: "button-rail"
        },
        Vu = {
            class: "quest-guide"
        },
        Yu = {
            key: 0,
            class: "orna-tab-content"
        },
        Gu = {
            class: "home-builder-option-wrap"
        },
        Xu = {
            class: "home-builder-option-info"
        },
        Ku = {
            class: "home-builder-option-name"
        },
        Qu = {
            class: "home-builder-option-description emph"
        },
        Ju = {
            class: "button-rail"
        },
        Zu = {
            key: 0,
            class: "orna-modal"
        },
        xu = {
            class: "orna-modal-content"
        },
        ed = {
            class: "form"
        },
        td = {
            class: "form-row"
        },
        sd = ["placeholder"];

    function id(e, t, s, i, n, r) {
        const l = f("top-loader"),
            c = f("orna-header"),
            g = f("orna-footer"),
            w = f("sprite"),
            v = f("stars"),
            E = f("currencies"),
            m = f("btn"),
            C = f("building-place"),
            L = f("hold-btn"),
            b = f("orna-dialog"),
            V = f("building-arrange");
        return a(), u("div", null, [h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.buildOpen ? (a(), u("div", Pu, [e.loading ? (a(), k(l, {
                key: 0
            })) : p("", !0), h(c, {
                title: e.$t("Town Development"),
                subtitle: e.placeName(e.town),
                gold: e.user.gold
            }, null, 8, ["title", "subtitle", "gold"]), h(g, {
                onOnClick: t[0] || (t[0] = M => e.buildOpen = !1)
            }), o("div", Ou, [o("div", {
                class: A(["orna-tab", {
                    active: e.openTab == "buildings"
                }]),
                href: "#",
                onClick: t[1] || (t[1] = Ce(M => e.openTab = "buildings", ["prevent"]))
            }, d(e.$t("Buildings")), 3), e.buildables.length > 1 ? (a(), u("div", {
                key: 0,
                class: A(["orna-tab", {
                    active: e.openTab == "decor"
                }]),
                href: "#",
                onClick: t[2] || (t[2] = Ce(M => e.openTab = "decor", ["prevent"]))
            }, d(e.$t("Decorations")), 3)) : p("", !0), o("div", {
                class: A(["orna-tab", {
                    active: e.openTab == "town"
                }]),
                href: "#",
                onClick: t[3] || (t[3] = Ce(M => e.openTab = "town", ["prevent"]))
            }, d(e.$t("Town")), 3)]), o("div", Mu, [h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.openTab == "town" ? (a(), u("div", Iu, [o("div", Au, [o("section", null, [o("div", Eu, d(e.$t("Town")), 1), o("div", _u, [o("div", Du, [o("div", {
                    class: "inventory-item",
                    onClick: t[4] || (t[4] = M => e.arranging = !0)
                }, [o("div", Lu, [h(w, {
                    src: "img/icons/rearrange.png",
                    className: "inventory-item-icon"
                }), o("div", Ru, d(e.$t("Re-arrange")), 1)])]), o("div", {
                    class: "inventory-item",
                    onClick: t[5] || (t[5] = M => e.renaming = !0)
                }, [o("div", qu, [h(w, {
                    src: "img/icons/slate.png",
                    className: "inventory-item-icon"
                }), o("div", Nu, d(e.$t("Rename town")), 1)])])])])])])])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.openTab == "buildings" ? (a(), u("div", Hu, [(a(!0), u(I, null, N((e.buildables ?? []).filter(M => M.type == "building"), M => (a(), u("div", {
                    class: "home-builder-option-row",
                    key: M.id
                }, [o("div", Bu, [h(w, {
                    class: "home-builder-option-sprite",
                    src: M.sprite
                }, null, 8, ["src"]), o("div", Wu, [M.tier > 1 ? (a(), u("div", Uu, [h(v, {
                    value: M.tier
                }, null, 8, ["value"])])) : p("", !0), o("div", ju, d(M.name), 1), o("div", Fu, d(M.description), 1)])]), h(E, {
                    label: e.$t("Costs:"),
                    gold: M.price.gold,
                    orns: M.price.orns,
                    wood: M.price.wood,
                    stone: M.price.stone,
                    runestone: M.price.runestone,
                    large: !1,
                    hide: M.price.hide,
                    affordance: M.affordance
                }, null, 8, ["label", "gold", "orns", "wood", "stone", "runestone", "hide", "affordance"]), o("div", zu, [M.is_quest && (M.can_afford === !0 || M.can_afford === void 0) ? (a(), u(I, {
                    key: 0
                }, [o("div", Vu, [h(w, {
                    class: "quest-guide-sprite",
                    src: "img/hand.png"
                })]), h(m, {
                    class: "animated-complete-btn",
                    "is-primary": "",
                    disabled: e.loading || !(M.can_afford === !0 || M.can_afford === void 0),
                    onOnClick: Y => e.intent = M
                }, {
                    default: y(() => [$(d(e.$t("Build")), 1)]),
                    _: 2
                }, 1032, ["disabled", "onOnClick"])], 64)) : (a(), k(m, {
                    key: 1,
                    class: "whitespacetofillspace",
                    "is-primary": "",
                    disabled: e.loading || !(M.can_afford === !0 || M.can_afford === void 0),
                    onOnClick: Y => e.intent = M
                }, {
                    default: y(() => [$(d(e.$t("Build")), 1)]),
                    _: 2
                }, 1032, ["disabled", "onOnClick"]))])]))), 128))])) : p("", !0)]),
                _: 1
            }), h(O, {
                name: "tab-fade"
            }, {
                default: y(() => [e.openTab == "decor" ? (a(), u("div", Yu, [(a(!0), u(I, null, N((e.buildables ?? []).filter(M => M.type == "decor"), M => (a(), u("div", {
                    class: "home-builder-option-row",
                    key: M.id
                }, [o("div", Gu, [h(w, {
                    class: "home-builder-option-sprite",
                    src: M.sprite
                }, null, 8, ["src"]), o("div", Xu, [o("div", Ku, d(M.name), 1), o("div", Qu, d(M.description), 1)])]), h(E, {
                    label: e.$t("Costs:"),
                    decor: M.price.tokens
                }, null, 8, ["label", "decor"]), o("div", Ju, [h(m, {
                    "is-primary": "",
                    disabled: e.loading,
                    onOnClick: Y => e.intent = M
                }, {
                    default: y(() => [$(d(e.$t("Build")), 1)]),
                    _: 2
                }, 1032, ["disabled", "onOnClick"])])]))), 128))])) : p("", !0)]),
                _: 1
            })])])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.intent ? (a(), u("div", Zu, [o("div", xu, [h(C, {
                onOnClose: t[6] || (t[6] = M => e.intent = null),
                onOnLocation: e.save,
                shop: e.intent,
                user: e.user,
                playerTilePos: e.playerTilePos
            }, null, 8, ["onOnLocation", "shop", "user", "playerTilePos"])])])) : p("", !0)]),
            _: 1
        }), e.renaming ? (a(), k(b, {
            key: 0
        }, {
            title: y(() => [$(d(e.$t("Rename town")), 1)]),
            message: y(() => [o("div", null, d(e.$t("Enter a new name for your town below.")), 1), t[11] || (t[11] = o("hr", null, null, -1)), o("div", ed, [o("div", td, [ae(o("input", {
                type: "text",
                maxlength: "40",
                placeholder: e.placeName(e.town),
                "onUpdate:modelValue": t[7] || (t[7] = M => e.townName = M)
            }, null, 8, sd), [
                [Fe, e.townName]
            ])])])]),
            buttons: y(() => [h(m, {
                disabled: e.loading,
                onOnClick: t[8] || (t[8] = M => e.renaming = !1)
            }, {
                default: y(() => [$(d(e.$t("Cancel")), 1)]),
                _: 1
            }, 8, ["disabled"]), h(L, {
                disabled: !e.townName || e.loading,
                "is-primary": "",
                onOnFinish: e.renameTown,
                time: 1e3
            }, {
                default: y(() => [$(d(e.$t("Rename")), 1)]),
                _: 1
            }, 8, ["disabled", "onOnFinish"])]),
            _: 1
        })) : p("", !0), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.arranging ? (a(), k(V, {
                key: 0,
                onOnClose: t[9] || (t[9] = M => e.arranging = !1),
                onOnComplete: t[10] || (t[10] = M => e.$emit("on-complete")),
                playerTilePos: e.playerTilePos
            }, null, 8, ["playerTilePos"])) : p("", !0)]),
            _: 1
        })])
    }
    const nd = Q(fe, [
        ["render", id]
    ]);
    var od = Object.defineProperty,
        ad = Object.getOwnPropertyDescriptor,
        qt = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? ad(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && od(t, s, n), n
        };
    let Ke = class extends X {
        constructor() {
            super(...arguments), this.step = null, this.username = "", this.email = "", this.promoCode = "", this.classChoice = 0, this.sandbox = !1, this.sandboxEnabled = B.SANDBOX, this.android = Us, this.appState = St, this.showPromoCode = !Xi, this.promoCodeInputVisible = !1, this.loading = !1, this.currentError = null, this.treatmentsFromSignup = void 0
        }
        onStep() {
            this.step !== null && (Ki(`onboarding_step_${this.step}`, {}), bt.track(`onboarding_step_${this.step}`))
        }
        onUsername() {
            this.currentError = "", this.username = this.username.replace(/[@.'"]/g, "")
        }
        get nextEnabled() {
            return !(this.step == null || this.step == 3)
        }
        get cancelEnabled() {
            return !(this.step == 3 || this.step == 4)
        }
        get buttonsEnabled() {
            return this.step != 3
        }
        mounted() {
            this.step = 0
        }
        next() {
            if (this.step != null)
                if (this.step == 0) this.loading = !0, Z(Qi, {
                    username: this.username
                }).then(e => {
                    if (this.loading = !1, !e.data.success) {
                        this.currentError = e.data.errors;
                        return
                    }
                    this.currentError = "", this.nextStep()
                }).catch(() => {
                    this.loading = !1, this.nextStep()
                });
                else {
                    if (this.step == 4) {
                        this.signals.send(Ae);
                        return
                    }
                    this.nextStep()
                }
        }
        nextStep() {
            let e = this.step;
            this.step = null, setTimeout(() => {
                this.step = (e ?? 0) + 1, this.step == 3 && this.saveSignup()
            }, 500)
        }
        playClassSFX() {
            this.classChoice == 0 ? G.play("attack") : this.classChoice == 1 ? G.play("heal") : this.classChoice == 2 && G.play("multi_attack")
        }
        saveSignup() {
            let e = {
                username: this.username.trim(),
                job: this.classChoice,
                d: pe.getDeviceId(),
                promo: this.promoCode,
                sandbox: this.sandbox.toString(),
                appversion: window.APP_VERSION,
                v: "3",
                xp: JSON.stringify(Jt.value)
            };
            e.email = this.email, e.c = Bs.HmacSHA512(e.username, B.S).toString(), e.username.length || (this.step = 0), Z(Ji, e).then(t => {
                t.data.success ? (pe.put(t.data.sessionid), this.treatmentsFromSignup = t.data.user.treatments ?? {}, Jt.value = t.data.user.treatments, t.data.user && t.data.user.token && pe.putPlayerWithToken(t.data.user), this.next(), bt.identify(t.data.user.uuid), bt.people.set_once({
                    username: t.data.user.username
                })) : (this.currentError = t.data.errors, t.data.key == "email" ? this.step = 1 : this.step = 0)
            })
        }
        leave() {
            R.scene = "charmenu"
        }
        generateName() {
            const e = ["Fierce", "Brave", "Swift", "Valiant", "Noble", "Stormy", "Shadow", "Iron", "Wild", "Silver", "Golden", "Dark", "Mystic", "Crimson", "Ghostly", "Thunder", "Savage", "Eternal", "Frozen", "Radiant"],
                t = ["Mighty", "Cunning", "Stealthy", "Bold", "Wise", "Clever", "Fearless", "Silent", "Vicious", "Fierce", "Ancient", "Loyal", "Brutal", "Majestic", "Grim", "Resolute", "Vengeful", "Powerful", "Vast"],
                s = ["Explorer", "Adventurer", "Wanderer", "Seeker", "Pioneer", "Nomad", "Maverick", "Voyager", "Roamer", "Trailblazer", "Journeyman", "Pathfinder", "Wayfarer", "Discoverer", "Globetrotter", "Rover", "Ranger", "Scavenger", "Outsider", "Surveyor"],
                i = e[Math.floor(Math.random() * e.length)],
                n = t[Math.floor(Math.random() * t.length)],
                r = s[Math.floor(Math.random() * s.length)],
                l = Math.min(999, Math.floor(Math.random() * 1e3) + 100),
                c = `${i}${n}${r}${l}`;
            this.username = c
        }
    };
    qt([U("step")], Ke.prototype, "onStep", 1);
    qt([U("username")], Ke.prototype, "onUsername", 1);
    qt([U("classChoice")], Ke.prototype, "playClassSFX", 1);
    Ke = qt([K], Ke);
    const rd = {
            class: "introduction"
        },
        ld = {
            key: 0,
            class: "template"
        },
        ud = {
            class: "errors"
        },
        dd = {
            class: "flex-center"
        },
        hd = {
            class: "form"
        },
        pd = {
            class: "form-row flex-x"
        },
        cd = ["placeholder"],
        md = {
            key: 0,
            class: "form-row"
        },
        fd = {
            class: "checkbox"
        },
        gd = {
            class: "desc"
        },
        vd = {
            class: "emph"
        },
        yd = {
            target: "_blank",
            href: "https://ornarpg.com/privacy/"
        },
        wd = {
            target: "_blank",
            href: "https://ornarpg.com/terms/"
        },
        bd = {
            class: "form"
        },
        kd = {
            class: "form-row"
        },
        $d = {
            class: "form"
        },
        Td = {
            class: "form-row"
        },
        Cd = {
            class: "checkbox"
        },
        Sd = ["checked"],
        Pd = {
            style: {
                opacity: "0.7"
            }
        },
        Od = {
            key: 0,
            class: "form"
        },
        Md = {
            class: "form-row"
        },
        Id = {
            class: "class-choice-name red"
        },
        Ad = {
            class: "with-sprite-inline"
        },
        Ed = {
            class: "class-stat-single"
        },
        _d = {
            class: "class-stat-row"
        },
        Dd = {
            class: "class-stat-hp"
        },
        Ld = {
            class: "class-stat-single"
        },
        Rd = {
            class: "class-stat-atk"
        },
        qd = {
            class: "class-stat-single"
        },
        Nd = {
            class: "class-stat-mag"
        },
        Hd = {
            class: "class-stat-single"
        },
        Bd = {
            class: "class-choice-description"
        },
        Wd = {
            class: "class-choice-name blue"
        },
        Ud = {
            class: "with-sprite-inline"
        },
        jd = {
            class: "class-stat-single"
        },
        Fd = {
            class: "class-stat-row"
        },
        zd = {
            class: "class-stat-hp"
        },
        Vd = {
            class: "class-stat-single"
        },
        Yd = {
            class: "class-stat-atk"
        },
        Gd = {
            class: "class-stat-single"
        },
        Xd = {
            class: "class-stat-mag"
        },
        Kd = {
            class: "class-stat-single"
        },
        Qd = {
            class: "class-choice-description"
        },
        Jd = {
            class: "class-choice-name green"
        },
        Zd = {
            class: "with-sprite-inline"
        },
        xd = {
            class: "class-stat-row"
        },
        eh = {
            class: "class-stat-hp"
        },
        th = {
            class: "class-stat-single"
        },
        sh = {
            class: "class-stat-atk"
        },
        ih = {
            class: "class-stat-single"
        },
        nh = {
            class: "class-stat-mag"
        },
        oh = {
            class: "class-stat-single"
        },
        ah = {
            class: "class-choice-description"
        },
        rh = {
            class: "flex-center"
        },
        lh = {
            key: 1,
            class: "introduction-step-buttons"
        };

    function uh(e, t, s, i, n, r) {
        const l = f("sprite"),
            c = f("typewriter"),
            g = f("btn"),
            w = f("stars"),
            v = f("body-loader");
        return a(), u("div", rd, [e.currentError ? (a(), u("div", ld, [o("div", ud, d(e.currentError), 1), t[10] || (t[10] = o("hr", null, null, -1))])) : p("", !0), h(O, {
            name: "scene-fade"
        }, {
            default: y(() => [e.step == 0 ? (a(), u("div", {
                class: "introduction-step",
                key: e.step
            }, [o("div", dd, [h(l, {
                class: "sprite-64",
                src: "img/npcs/samson.png"
            })]), t[13] || (t[13] = o("hr", null, null, -1)), h(c, {
                value: e.$t("My name is Samson. And what is yours, traveler?")
            }, null, 8, ["value"]), t[14] || (t[14] = o("br", null, null, -1)), o("div", hd, [o("div", pd, [ae(o("input", {
                type: "text",
                "onUpdate:modelValue": t[0] || (t[0] = E => e.username = E),
                maxlength: "40",
                placeholder: e.$t("New character name")
            }, null, 8, cd), [
                [Fe, e.username]
            ]), h(g, {
                class: "introduction-button",
                "is-small": "",
                onOnClick: e.generateName,
                style: {
                    padding: "0.5rem"
                }
            }, {
                default: y(() => [h(l, {
                    class: "sprite-24",
                    src: "img/icons/die.png",
                    style: {
                        width: "24px",
                        height: "24px"
                    }
                })]),
                _: 1
            }, 8, ["onOnClick"])]), e.sandboxEnabled ? (a(), u("div", md, [o("label", fd, [ae(o("input", {
                "onUpdate:modelValue": t[1] || (t[1] = E => e.sandbox = E),
                name: "sfx",
                type: "checkbox"
            }, null, 512), [
                [Ws, e.sandbox]
            ]), $(" " + d(e.$t("Sandbox mode")), 1), t[11] || (t[11] = o("span", {
                class: "indicator"
            }, null, -1)), o("div", gd, d(e.$t("Start at level 250 with a large inventory")), 1)])])) : p("", !0)]), t[15] || (t[15] = o("div", {
                class: "spacer"
            }, null, -1)), o("div", vd, [$(d(e.$t("By continuing, you verify that you are at least 13 years of age and agree to the:")) + " ", 1), o("a", yd, d(e.$t("privacy policy")), 1), t[12] || (t[12] = $(", ")), o("a", wd, d(e.$t("terms of service")), 1)])])) : e.step == 1 ? (a(), u("div", {
                class: "introduction-step",
                key: e.step
            }, [h(c, {
                value: e.$t("If you would like to attach an email address to your character, you can enter it below. We will only use your email address for character recovery options.")
            }, null, 8, ["value"]), t[18] || (t[18] = o("hr", null, null, -1)), o("div", bd, [o("div", kd, [o("label", null, d(e.$t("Email address (optional)")), 1), ae(o("input", {
                type: "text",
                "onUpdate:modelValue": t[2] || (t[2] = E => e.email = E),
                placeholder: "you@example.com"
            }, null, 512), [
                [Fe, e.email]
            ])])]), e.showPromoCode ? (a(), u(I, {
                key: 0
            }, [t[17] || (t[17] = o("br", null, null, -1)), o("div", $d, [o("div", Td, [o("label", Cd, [o("input", {
                checked: e.promoCodeInputVisible,
                type: "checkbox",
                onClick: t[3] || (t[3] = E => e.promoCodeInputVisible = !e.promoCodeInputVisible)
            }, null, 8, Sd), o("span", Pd, d(e.$t("Promo code (optional)")), 1), t[16] || (t[16] = o("span", {
                class: "indicator"
            }, null, -1))])])]), e.promoCodeInputVisible ? (a(), u("div", Od, [o("div", Md, [ae(o("input", {
                type: "text",
                "onUpdate:modelValue": t[4] || (t[4] = E => e.promoCode = E)
            }, null, 512), [
                [Fe, e.promoCode]
            ])])])) : p("", !0)], 64)) : p("", !0)])) : e.step == 2 ? (a(), u("div", {
                class: "introduction-step",
                key: e.step
            }, [h(c, {
                value: e.$t("When encountering a foe in combat, which of the following are you?")
            }, null, 8, ["value"]), t[19] || (t[19] = o("hr", null, null, -1)), o("div", {
                class: A(["class-choice", {
                    "class-choice-selected": e.classChoice == 0
                }]),
                onClick: t[5] || (t[5] = E => e.classChoice = 0)
            }, [o("div", null, [h(l, {
                class: A(e.classChoice == 0 ? "masterforged" : "muted"),
                src: "img/packs/starter1/2_m.png"
            }, null, 8, ["class"])]), o("div", null, [o("div", Id, [o("div", Ad, [o("span", Ed, d(e.$t("The Warrior")), 1), e.classChoice == 0 ? (a(), k(l, {
                key: 0,
                style: {
                    width: "16px",
                    height: "16px"
                },
                src: "img/weapons/avalon_great_sword.png"
            })) : p("", !0)])]), o("div", _d, [o("div", Dd, [o("span", Ld, d(e.$t("HP")), 1), h(w, {
                value: "3"
            })]), o("div", Rd, [o("span", qd, d(e.$t("Attack")), 1), h(w, {
                value: "3"
            })]), o("div", Nd, [o("span", Hd, d(e.$t("Skills")), 1), h(w, {
                value: "1"
            })])]), o("div", Bd, d(e.$t("A melee class who favors physical attacks and brute strength over magic.")), 1)])], 2), o("div", {
                class: A(["class-choice", {
                    "class-choice-selected": e.classChoice == 1
                }]),
                onClick: t[6] || (t[6] = E => e.classChoice = 1)
            }, [o("div", null, [h(l, {
                class: A(e.classChoice == 1 ? "legendary" : "muted"),
                src: "img/packs/starter1/1_m.png"
            }, null, 8, ["class"])]), o("div", null, [o("div", Wd, [o("div", Ud, [o("span", jd, d(e.$t("The Mage")), 1), e.classChoice == 1 ? (a(), k(l, {
                key: 0,
                style: {
                    width: "16px",
                    height: "16px"
                },
                src: "img/weapons/black_witch_staff.png"
            })) : p("", !0)])]), o("div", Fd, [o("div", zd, [o("span", Vd, d(e.$t("HP")), 1), h(w, {
                value: "1"
            })]), o("div", Yd, [o("span", Gd, d(e.$t("Attack")), 1), h(w, {
                value: "1"
            })]), o("div", Xd, [o("span", Kd, d(e.$t("Spells")), 1), h(w, {
                value: "3"
            })])]), o("div", Qd, d(e.$t("A skilled individual who favors magic over strength.")), 1)])], 2), o("div", {
                class: A(["class-choice", {
                    "class-choice-selected": e.classChoice == 2
                }]),
                onClick: t[7] || (t[7] = E => e.classChoice = 2)
            }, [o("div", null, [h(l, {
                class: A(e.classChoice == 2 ? "rare" : "muted"),
                src: "img/packs/starter1/3_m.png"
            }, null, 8, ["class"])]), o("div", null, [o("div", Jd, [o("div", Zd, [$(d(e.$t("The Thief")), 1), e.classChoice == 2 ? (a(), k(l, {
                key: 0,
                style: {
                    width: "16px",
                    height: "16px"
                },
                src: "img/items/loot.png"
            })) : p("", !0)])]), o("div", xd, [o("div", eh, [o("span", th, d(e.$t("HP")), 1), h(w, {
                value: "2"
            })]), o("div", sh, [o("span", ih, d(e.$t("Attack")), 1), h(w, {
                value: "3"
            })]), o("div", nh, [o("span", oh, d(e.$t("Skills")), 1), h(w, {
                value: "2"
            })])]), o("div", ah, d(e.$t("A tricky fighting class that favors speed and damage over defense.")), 1)])], 2)])) : e.step == 3 ? (a(), u("div", {
                class: "introduction-step",
                key: e.step
            }, [h(v)])) : e.step == 4 ? (a(), u("div", {
                class: "introduction-step",
                key: e.step
            }, [o("div", rh, [h(l, {
                class: "sprite-32 storybob",
                src: "img/icons/story.png"
            }), h(l, {
                class: "sprite-64",
                src: "img/npcs/samson.png"
            })]), t[20] || (t[20] = o("hr", null, null, -1)), e.treatmentsFromSignup && e.treatmentsFromSignup.skip_rats == "skip_rats" ? (a(), k(c, {
                key: 0,
                value: e.$t("Your Origin Town is your home base in the game. It is where you will start your journey and where you will return to after your travels.")
            }, null, 8, ["value"])) : (a(), k(c, {
                key: 1,
                value: e.$t("Meet me in Loton, traveler.")
            }, null, 8, ["value"]))])) : p("", !0)]),
            _: 1
        }), e.buttonsEnabled ? (a(), u("div", lh, [o("div", {
            class: A(["introduction-step-button", {
                "introduction-step-button-disabled": !e.cancelEnabled
            }]),
            onClick: t[8] || (t[8] = (...E) => e.leave && e.leave(...E))
        }, d(e.$t("Cancel")), 3), o("div", {
            class: A(["introduction-step-button", {
                "introduction-step-button-disabled": !e.nextEnabled
            }]),
            onClick: t[9] || (t[9] = (...E) => e.next && e.next(...E))
        }, d(e.$t("Continue")), 3)])) : p("", !0)])
    }
    const dh = Q(Ke, [
            ["render", uh]
        ]),
        He = Date.now,
        hh = 4e3,
        ph = 9e3,
        ch = 120,
        mh = 300;
    class ri {
        constructor(t, s) {
            this.container = t, this.position = s.initial ? s.initial : s.position, this.scale = s.scale, this.render(s.context, s.rotation, s.delay), s.initial && setTimeout(() => {
                this.update(s.position)
            }, 50)
        }
        setScale(t) {
            this.scale = t, this.setSize(), this.setTransform()
        }
        setSize() {
            this.icon.style.width = P * this.scale + "px", this.icon.style.height = P * this.scale + "px", this.element.style.width = P * this.scale + "px", this.element.style.height = P * this.scale + "px"
        }
        render(t, s, i) {
            this.element = document.createElement("div"), this.element.classList.add("world-path-marker"), this.element.classList.add(`world-path-marker-${t}`), this.icon = document.createElement("div"), this.icon.classList.add("world-path-marker-icon"), this.icon.style.rotate = s, this.icon.style.animationDelay = i + "ms", this.element.appendChild(this.icon), this.setSize(), this.setTransform(), this.container.appendChild(this.element)
        }
        update(t) {
            this.position = t, this.setTransform()
        }
        setTransform() {
            const t = this.position.x * P * this.scale,
                s = this.position.y * P * this.scale;
            this.element.style.transform = `translate(${t}px, ${s}px)`
        }
        remove() {
            try {
                this.container.removeChild(this.element)
            } catch {}
        }
    }
    class Et {
        constructor(t, s, i, n = null, r = !1) {
            this.isPlayer = !1, this.walking = !1, this.wantsToStop = !1, this.scale = 2, this.collisionCount = 0, this.walkSpeed = ct, this.direction = null, this._touchStartTime = null, this._longPressTimeout = null, this.isTouchDevice = !0, this.follower = null, this.removed = !1, this.townAnimation = null, this.pendingTownPath = null, this.leavingOverworld = !1, this.speech = null, this.speechTimeout = null, this.config = i, this.entity = t, this.isPlayer = r, this.destinationMark = null, this.stepId = 1, this.scale = s, this.size = i.size ? [i.size, i.size] : t.sprite_size ?? [32, 32], this.location = {
                x: t.location[1],
                y: t.location[0]
            }, this.path = [], this.isTouchDevice = "ontouchstart" in window || navigator.maxTouchPoints > 0 || navigator.msMaxTouchPoints > 0, this.setFollower(n), this.element = null, this.hasRendered = !1, this.render(t)
        }
        say(t, s) {
            if (this.clearSpeech(), this.removed || this.leavingOverworld || !this.hasRendered || !this.element) return;
            const i = document.createElement("div");
            i.classList.add("scene-speech"), i.style.width = `${this.getSize()[0]}px`, i.style.zIndex = vn.toString(), i.style.transform = this.element.style.transform, this.speech = i;
            const n = document.createElement("div");
            if (n.classList.add("scene-speech-bubble"), s) {
                const l = document.createElement("img");
                l.alt = s.id, l.classList.add("scene-speech-reaction"), me.get(s.icon, c => {
                    this.speech == i && (l.src = c)
                }), n.appendChild(l)
            } else n.textContent = t;
            i.appendChild(n), this.config.element.appendChild(i);
            const r = s ? yn : Math.min(ph, Math.max(hh, t.length * ch));
            this.speechTimeout = window.setTimeout(() => {
                this.speech == i && (i.classList.add("scene-speech-leaving"), this.speechTimeout = window.setTimeout(() => this.clearSpeech(), mh))
            }, r)
        }
        clearSpeech() {
            this.speechTimeout != null && window.clearTimeout(this.speechTimeout), this.speechTimeout = null, this.speech && this.config.element.removeChild(this.speech), this.speech = null
        }
        cancelTownAnimation() {
            var s;
            const t = this.townAnimation;
            this.townAnimation = null, this.pendingTownPath = null, this.leavingOverworld = !1, t && (t.onfinish = null, t.cancel()), (s = this.follower) == null || s.cancelTownAnimation()
        }
        flyToTown(t, s) {
            var g, w;
            if (this.cancelTownAnimation(), this.removed) return;
            if (this.stepId++, this.path = [], this.direction = null, this.setWalking(!1), this.leavingOverworld = !!s, this.clearSpeech(), (g = this.follower) == null || g.flyToTown(t), !((w = this.element) != null && w.animate)) {
                this.leavingOverworld = !1, s == null || s();
                return
            }
            const i = this.element,
                {
                    x: n,
                    y: r
                } = this.pixelPosition,
                l = [{
                    transform: `translate(${n}px, ${r}px) scale(1)`,
                    opacity: 1
                }, {
                    transform: `translate(${t.x}px, ${t.y}px) scale(0.05)`,
                    opacity: 0
                }],
                c = i.animate(l, {
                    duration: 350,
                    easing: "ease-in",
                    fill: "forwards"
                });
            this.townAnimation = c, c.onfinish = () => {
                var E;
                if (this.townAnimation != c || this.removed || this.element != i) return;
                const v = this.pendingTownPath;
                this.cancelTownAnimation(), s ? s() : (this.setTransform(this.location), (E = this.follower) == null || E.setTransform(this.follower.location), v && this.setPath(v))
            }
        }
        setFollower(t) {
            var r;
            if (this.removed) return;
            if (!t) {
                (r = this.follower) == null || r.remove(), this.follower = null;
                return
            }
            if (this.follower) {
                this.follower.entity.sprite != t.sprite && this.follower.setSprite(t.sprite), Object.assign(this.follower.entity, t);
                return
            }
            const {
                entity: s,
                config: i,
                scale: n
            } = this;
            this.follower = new Et({
                name: t.name,
                uuid: t.uuid,
                level: s.level,
                tier: s.tier,
                sprite: t.sprite,
                location: [this.location.y - 1, this.location.x]
            }, n, {
                element: i.element,
                animated: !0,
                walk: !1,
                aggressive: !1,
                size: i.size,
                scale: i.scale,
                shadow: i.shadow,
                layer: i.layer,
                levels: !1,
                interactionrange: 2,
                bridge: i.bridge
            })
        }
        setSpeed(t) {
            this.walkSpeed = Math.ceil(ct * t)
        }
        setScale(t) {
            this.scale = t, this.hasRendered && (this.setTransform(this.location), this.setSize(), this.follower && this.follower.setScale(t), this.destinationMark && this.destinationMark.setScale(this.scale))
        }
        setWalking(t) {
            if (this.walking = t, this.sprite == null) {
                console.warn("sprite is null, cant setWalking");
                return
            }
            t ? this.sprite.classList.add("walking") : this.sprite.classList.remove("walking")
        }
        moveTo(t) {
            var s, i;
            this.stepId++, this.setWalking(!1), this.path = [], this.location = t, this.setTransform(this.location), (i = (s = this.config).onLocationUpdated) == null || i.call(s, this.location, !0)
        }
        walk(t, s, i, n, r) {
            if (this.removed || this.stepId != n) return;
            this.hasRendered == !1 && this.render(this.entity);
            const l = He(),
                c = Math.abs(t.x - s.x) + Math.abs(t.y - s.y) > 1;
            let g = (l - i) / (c ? this.walkSpeed * 1.4 : this.walkSpeed);
            g = g > 1 ? 1 : g;
            const w = {
                x: t.x + (s.x - t.x) * g,
                y: t.y + (s.y - t.y) * g
            };
            this.setTransform(w), w.x == s.x && w.y == s.y ? r == null || r(n) : requestAnimationFrame(() => {
                this.walk(t, s, i, n, r)
            })
        }
        initWalk() {
            var t, s, i;
            if (!this.removed && this.path.length > 0) {
                this.setWalking(!0);
                const n = this.path.splice(0, 1)[0];
                if ((s = (t = this.config).collider) != null && s.call(t, n)) {
                    this.stop();
                    return
                }
                if (!n) return;
                n.x > this.location.x ? this.flipped = !0 : n.x < this.location.x && (this.flipped = !1);
                const r = this.direction;
                (i = this.follower) == null || i.setPath([{
                    ...this.location
                }]), this.walk(this.location, n, He(), this.stepId, l => {
                    var c, g, w;
                    l == this.stepId && (this.location = n, this.wantsToStop && (this.wantsToStop = !1, this.stop()), this.config.onLocationUpdated && this.isPlayer && ((g = (c = this.config).onLocationUpdated) == null || g.call(c, n, this.path.length == 0)), this.path.length == 0 ? this.direction ? this.pushPath(r) && this.initWalk() : (this.setWalking(!1), (w = this.destinationMark) == null || w.remove(), this.destinationMark = null) : this.initWalk())
                })
            }
        }
        stop() {
            var t;
            this.setWalking(!1), this.setPath(this.path.slice(0, 1) ?? []), this.setTransform(this.location), this.stepId++, this.collisionCount = 0, this.direction = null, (t = this.destinationMark) == null || t.remove()
        }
        setPath(t) {
            if (!(this.removed || this.leavingOverworld)) {
                if (this.townAnimation) {
                    this.pendingTownPath = t;
                    return
                }
                this.cancelTownAnimation(), this.direction = null, this.walking && this.path.length > 0 ? this.path = [this.path[0]].concat(t) : this.path = t, this.path.length > 0 && (this.walking || this.initWalk(), this.isPlayer && this.drawDestination())
            }
        }
        setDirection(t) {
            if (this.removed) return;
            const s = this.direction;
            this.direction = t, this.walking || (this.pushPath(s), this.initWalk())
        }
        pushPath(t) {
            var i, n, r, l;
            if (!this.direction) return !1;
            let s = [];
            ["u"].includes(this.direction) && s.push({
                x: this.location.x,
                y: this.location.y - 1
            }), ["ur"].includes(this.direction) && s.push({
                x: this.location.x + 1,
                y: this.location.y - 1
            }), ["ul"].includes(this.direction) ? s.push({
                x: this.location.x - 1,
                y: this.location.y - 1
            }) : ["d"].includes(this.direction) ? s.push({
                x: this.location.x,
                y: this.location.y + 1
            }) : ["dr"].includes(this.direction) ? s.push({
                x: this.location.x + 1,
                y: this.location.y + 1
            }) : ["dl"].includes(this.direction) ? s.push({
                x: this.location.x - 1,
                y: this.location.y + 1
            }) : ["l", "lu", "ld"].includes(this.direction) ? s.push({
                x: this.location.x - 1,
                y: this.location.y
            }) : ["r", "ru", "rd"].includes(this.direction) && s.push({
                x: this.location.x + 1,
                y: this.location.y
            }), (n = (i = this.config).collider) != null && n.call(i, s[0]) ? this.direction == "u" ? s = [{
                x: this.location.x + 1,
                y: this.location.y
            }, {
                x: this.location.x - 1,
                y: this.location.y
            }].sort(() => Math.random() - .5) : this.direction == "d" ? s = [{
                x: this.location.x + 1,
                y: this.location.y
            }, {
                x: this.location.x - 1,
                y: this.location.y
            }].sort(() => Math.random() - .5) : this.direction == "l" ? s = [{
                x: this.location.x,
                y: this.location.y - 1
            }, {
                x: this.location.x,
                y: this.location.y + 1
            }].sort(() => Math.random() - .5) : this.direction == "r" ? s = [{
                x: this.location.x,
                y: this.location.y - 1
            }, {
                x: this.location.x,
                y: this.location.y + 1
            }].sort(() => Math.random() - .5) : this.direction == "ul" ? s = [{
                x: this.location.x - 1,
                y: this.location.y
            }] : this.direction == "ur" ? s = [{
                x: this.location.x + 1,
                y: this.location.y
            }] : this.direction == "dl" ? s = [{
                x: this.location.x - 1,
                y: this.location.y
            }] : this.direction == "dr" ? s = [{
                x: this.location.x + 1,
                y: this.location.y
            }] : this.direction == "ld" ? s = [{
                x: this.location.x - 1,
                y: this.location.y + 1
            }] : this.direction == "lu" ? s = [{
                x: this.location.x - 1,
                y: this.location.y - 1
            }] : this.direction == "rd" ? s = [{
                x: this.location.x + 1,
                y: this.location.y + 1
            }] : this.direction == "ru" && (s = [{
                x: this.location.x + 1,
                y: this.location.y - 1
            }]) : this.collisionCount = Ee(this.collisionCount - 2, 0, 100);
            for (const c of s)
                if ((l = (r = this.config).collider) != null && l.call(r, c)) {
                    if (this.collisionCount = this.collisionCount + 3, this.collisionCount >= 20) return this.stop(), !1
                } else return this.collisionCount++, this.path.push(c), !0;
            return this.stop(), !1
        }
        drawDestination() {
            var t;
            this.path.length > 0 ? this.destinationMark ? this.destinationMark.update(this.path[this.path.length - 1]) : this.destinationMark = new ri(this.config.element, {
                position: this.path[this.path.length - 1],
                initial: this.path[0],
                scale: this.scale,
                context: "final",
                rotation: "0deg",
                delay: 0
            }) : ((t = this.destinationMark) == null || t.remove(), this.destinationMark = null)
        }
        getInteractionRange() {
            const t = this.config.bridge.getViewDistance();
            return this.config.interactionrange + Math.floor(t / 50)
        }
        onLongPress() {
            var s, i;
            const t = this.config.bridge.getOrigin();
            if (!this.animating && this.element) {
                if (se(t, this.location) > this.getInteractionRange()) {
                    //GIGA: Interaction Range hack: walk up to it, then long-press it
                    if (window.removeInteraction && window.gigaSceneApi) {
                        window.gigaSceneApi.interactFar(this, () => this.onLongPress());
                        return
                    }
                    this.element && (this.element.style.opacity = "0.5", window.setTimeout(() => {
                        this.element && (this.element.style.opacity = "1.0")
                    }, 200)), this.config.bridge.onInteractionError();
                    return
                }(i = (s = this.config).onLongPress) == null || i.call(s, this.entity)
            }
        }
        onClick() {
            var s, i;
            const t = this.config.bridge.getOrigin();
            if (!this.animating) {
                if (!this.element) {
                    console.warn("no element to handle clicking");
                    return
                }
                if (se(t, this.location) > this.getInteractionRange()) {
                    //GIGA: Interaction Range hack: walk up to it, then tap it
                    if (window.removeInteraction && window.gigaSceneApi) {
                        window.gigaSceneApi.interactFar(this, () => this.onClick());
                        return
                    }
                    this.element.style.opacity = "0.5", window.setTimeout(() => {
                        this.element && (this.element.style.opacity = "1.0")
                    }, 200), this.config.bridge.onInteractionError();
                    return
                }
                if (this.config.consumed) {
                    this.animating = !0, this.element.style.transition = "none", this.bgSprite && (this.bgSprite.style.display = "none");
                    let n = He(),
                        r = 0;
                    const l = 500,
                        c = {
                            x: this.location.x,
                            y: this.location.y
                        },
                        g = () => {
                            var v, E;
                            (E = (v = this.config).onClick) == null || E.call(v, this.entity)
                        },
                        w = () => {
                            const v = He();
                            if (this.sprite == null) return;
                            r += v - n, n = v;
                            const E = en(r / l);
                            if (r >= l) {
                                g();
                                return
                            }
                            this.sprite != null && (this.sprite.style.transform = `scale(${1.5-r/l})`);
                            const m = Ye(Qs(c, t), 1),
                                C = {
                                    x: m.x * E,
                                    y: m.y * E
                                },
                                L = ht(C, c);
                            this.location = L, this.setTransform(L), requestAnimationFrame(w)
                        };
                    requestAnimationFrame(w)
                } else(i = (s = this.config).onClick) == null || i.call(s, this.entity)
            }
        }
        getSize() {
            const t = [this.size[0] * this.scale, this.size[1] * this.scale];
            return this.entity.scale && (t[0] *= this.entity.scale, t[1] *= this.entity.scale), t
        }
        setSize() {
            const t = this.getSize();
            this.element && (this.element.style.width = t[0] + "px", this.element.style.height = t[1] + "px", this.speech && (this.speech.style.width = t[0] + "px"), this.element.style.setProperty("--marker-base-width", this.size[0] * this.scale + "px"), this.sprite != null && (this.sprite.width = t[0], this.sprite.height = t[1]), this.shadowSprite && (this.shadowSprite.width = t[0], this.shadowSprite.height = t[1]), this.bgSprite && (this.bgSprite.width = t[0], this.bgSprite.height = t[1]))
        }
        render(t) {
            if (this.hasRendered = !0, !this.element) {
                if (this.element = document.createElement("div"), this.element.classList.add("world-map-marker"), t.is_gleaming && this.element.classList.add("world-map-marker-gleaming"), t.is_hunting_site && this.element.classList.add("world-map-marker-hunting-site"), this.element.style.width = this.getSize() + "px", this.element.style.height = this.getSize() + "px", this.element.classList.add(`layer-${this.config.layer}`), this.wrap = document.createElement("div"), this.config.consumed && (this.wrap.classList.add("shimmer"), this.bgSprite = document.createElement("img"), this.bgSprite.width = this.size[0] * this.scale, this.bgSprite.height = this.size[1] * this.scale, this.bgSprite.style.position = "absolute", this.bgSprite.style.filter = "brightness(12.0)", me.get(t.sprite, n => {
                        this.bgSprite != null && (this.bgSprite.src = n)
                    }), this.element.append(this.bgSprite)), this.sprite = document.createElement("img"), me.get(t.sprite, n => {
                        this.sprite != null && (this.sprite.src = n)
                    }), this.config.shadow && (this.shadowSprite = document.createElement("img"), this.shadowSprite.src = B.STATIC_URL + "img/shadow_32.png", this.shadowSprite.classList.add("world-map-marker-shadow")), this.config.animated && this.sprite.classList.add("world-map-marker-animated"), this.entity.is_raid && this.sprite.classList.add("raid"), this.entity.is_berserk && this.sprite.classList.add("berserk"), this.entity.is_arisen && this.sprite.classList.add("arisen"), this.entity.is_superboss && this.sprite.classList.add("superboss"), this.config.levels && this.entity.level) {
                    const n = document.createElement("div");
                    n.innerText = this.entity.level.toString(), n.classList.add("world-map-marker-level"), this.element.appendChild(n)
                }
                this.caption = document.createElement("div"), this.caption.classList.add("world-map-marker-caption"), this.element.appendChild(this.caption), this.config.shadow && this.shadowSprite != null && this.element.append(this.shadowSprite), this.wrap.append(this.sprite), this.element.appendChild(this.wrap), this.bounds = document.createElement("div"), this.bounds.classList.add("world-map-marker-bounds"), this.isPlayer && this.bounds.classList.add("world-map-marker-bounds-for-player"), this.bounds.addEventListener("click", n => {
                    n.preventDefault(), !(this.config.onLongPress && this._touchStartTime && He() - this._touchStartTime >= 750) && this.onClick()
                });
                let s = "touchstart",
                    i = "touchend";
                this.isTouchDevice || (s = "mousedown", i = "mouseup"), this.bounds.addEventListener(s, this.onTouchStart.bind(this), {
                    passive: !0
                }), this.bounds.addEventListener(i, this.onTouchEnd.bind(this), {
                    passive: !0
                }), this.element.appendChild(this.bounds)
            }
            this.setSize(), this.setTransform(this.location), this.setCaption(), this.config.element.appendChild(this.element)
        }
        onTouchStart(t) {
            return this._touchStartTime = He(), this._longPressTimeout && clearTimeout(this._longPressTimeout), this._longPressTimeout = window.setTimeout(() => {
                this.onLongPress()
            }, 750), !0
        }
        onTouchEnd(t) {
            return this._longPressTimeout && clearTimeout(this._longPressTimeout), !0
        }
        setSprite(t) {
            me.get(t, (s, i) => {
                if (this.sprite == null) {
                    console.warn("cant set a sprite src if the sprite element is null");
                    return
                }
                this.sprite.src = s
            })
        }
        //GIGA: The monster panel lists each objective, including completed guild quests
        // that are absent from story hints. The map caption is output, not quest state.
        needsQuestKill() {
            if (!this.entity.is_quest) return false;
            const quests = this.entity.quests;
            const counts = [];
            for (const label of Array.isArray(quests) ? quests : [quests]) {
                if (typeof label !== "string") continue;
                for (const [, done, total] of label.matchAll(/\(\s*(\d+)\s*\/\s*(\d+)\s*\)/g)) {
                    if (Number(total) > 0) counts.push({
                        done: Number(done),
                        required: Number(total)
                    })
                }
            }
            if (counts.length) return counts.some(({
                done,
                required
            }) => {
                if (done >= required) return false;
                // A last-kill event precedes the next map snapshot. Its goal alone
                // cannot identify the quest if two objectives have the same goal.
                if (done + 1 !== required || !this.gigaCompleted?.has(required)) return true;
                return counts.filter(count => count.required === required).length > 1
            });
            // No readable counts: prefer any open matching hint, then the server flag.
            let completed = !!this.gigaCompleted;
            for (const hint of W.metaHints ?? []) {
                const meta = hint?.req_meta_hint;
                if (hint?.req_key !== "monsters" || meta?.cls_key !== "monsters" || meta.amount?.thing != this.entity.type_id) continue;
                if (!xi(meta.amount)) return true;
                completed = true
            }
            return !completed
        }
        setCaption() {
            let t = "";
            if (this.entity.has_active_quests) t = "?";
            else if (this.entity.has_new_quests) t = "!";
            else if (this.needsQuestKill()) t = "!";
            this.caption ? this.caption.innerText = t : console.warn(`caption element, is null. cant set caption: '${t}'`)
        }
        setIcon(t) {
            if (t) this.icon ? this.icon.src = B.STATIC_URL + t : this.element != null && (this.icon = document.createElement("img"), this.icon.src = B.STATIC_URL + t, this.icon.classList.add("world-map-marker-icon"), this.element.appendChild(this.icon));
            else if (this.icon && this.element) {
                try {
                    this.element.removeChild(this.icon)
                } catch {}
                this.icon = null
            }
        }
        setTransform(t) {
            if (this.element == null || this.townAnimation) return;
            let s = t.x - (this.entity.scale ?? 0),
                i = t.y - (this.entity.scale ?? 0);
            if (s *= P * this.scale, i *= P * this.scale, this.pixelPosition = {
                    x: s,
                    y: i
                }, this.element.style.transform = `translate(${s}px, ${i}px)`, this.speech && (this.speech.style.transform = this.element.style.transform), this.isPlayer && ne.update({
                    x: s,
                    y: i
                }, !0), this.wrap == null) {
                console.log("wrap is null, cant setTransform");
                return
            }
            this.flipped ? this.wrap.style.transform = "scaleX(-1)" : this.wrap.style.transform = ""
        }
        update(t) {
            t.location_hash != this.entity.location_hash && (this.location = {
                x: t.location[1],
                y: t.location[0]
            }, this.setPath([this.location])), t.sprite != this.entity.sprite && this.setSprite(t.sprite);
            const refreshQuest = this.entity.is_quest || t.is_quest;
            this.entity = t;
            if (refreshQuest) {
                this.gigaCompleted = null;
                if (this.caption) this.setCaption()
            }
        }
        unrender() {
            this.clearSpeech(), this.hasRendered = !1, this.element != null && this.config.element.removeChild(this.element)
        }
        disable() {
            this.element != null && this.element.classList.add("orna-ui-unavailable")
        }
        remove() {
            var t, s;
            if (this.clearSpeech(), this.cancelTownAnimation(), this.removed = !0, this.stepId++, this.path = [], this.direction = null, this.walking = !1, (t = this.follower) == null || t.remove(), this.follower = null, this.hasRendered = !1, this.element) {
                try {
                    (s = this.destinationMark) == null || s.remove();
                    try {
                        this.config.element.removeChild(this.element)
                    } catch {}
                } catch {}
                this.element.innerHTML = "", this.element = null, this.bounds = null, this.wrap = null, this.bgSprite = null, this.sprite = null, this.shadowSprite = null, this.caption = null
            }
        }
    }
    class ie {
        constructor(t) {
            this.scale = 2, this.config = t, this.nodes = {}, this.scale = t.scale ?? 2, this.interval = window.setInterval(() => {
                !St.paused && this.config.walk && !es.battle && !R.statusOpen && !R.overviewMapOpen && !J.place && this.cullWalkAndAgress()
            }, 3e3), this.onPartyBattle = this.onPartyBattle.bind(this), this.onRefreshMonsterQuestStatus = this.onRefreshMonsterQuestStatus.bind(this), ce.on(fs, this.onPartyBattle), ce.on(gs, this.onRefreshMonsterQuestStatus)
        }
        onRefreshMonsterQuestStatus(t) {
            const {
                amount
            } = t;
            for (const node of Object.values(this.nodes)) {
                if (!node.entity.is_quest || node.entity.type_id != amount.thing) continue;
                if (xi(amount)) {
                    node.gigaCompleted ??= new Set();
                    node.gigaCompleted.add(Number(amount.num_required))
                }
                if (node.caption) node.setCaption()
            }
        }
        cullWalkAndAgress() {
            const t = Object.values(this.nodes),
                s = this.config.bridge.getOrigin(),
                i = this.config.bridge.getAggression(),
                n = 1500;
            if (t.length > n) {
                const r = t.map(c => [c, Xt(c.location, s)]);
                r.sort((c, g) => c[1] - g[1]);
                let l = 0;
                for (const c of r) {
                    const g = c[0];
                    l < n ? g.hasRendered || g.render(g.entity) : g.hasRendered && g.unrender(), l += 1
                }
            } else
                for (const r of t) {
                    const l = Xt(r.location, s);
                    if (window.removeRenderingRange ? (!r.hasRendered) : (l < 30 && !r.hasRendered)) {
                        r.render(r.entity);
                        continue
                    } else if (!window.removeRenderingRange && l > 40 && r.hasRendered) {
                        r.unrender();
                        continue
                    }
                    if (r.hasRendered) {
                        const c = Math.random();
                        if (l < 10 && this.config.aggressive && i > 0 && c < .4) {
                            if (this.aggressMonster(r, s, i)) break
                        } else if (c < .04) {
                            const g = {
                                x: Te([r.location.x - 1, 0, r.location.x, r.location.x + 1]),
                                y: Te([r.location.y - 1, 0, r.location.y, r.location.y + 1])
                            };
                            if (pt(g)) continue;
                            r.setPath([g])
                        }
                    }
                }
        }
        walkAndAgress() {
            const t = Math.random(),
                s = this.config.bridge.getAggression();
            if (this.config.aggressive && s > 0 && t > .04) {
                const i = this.config.bridge.getOrigin(),
                    n = os(this.nodes, 25);
                for (const r of n)
                    if (Math.abs(r.location.x - i.x) + Math.abs(r.location.y - i.y) < 30 && this.aggressMonster(r, i, s)) break
            } else if (t < .04) {
                const i = os(this.nodes, 5);
                for (const n of i) {
                    const r = {
                        x: Te([n.location.x - 1, 0, n.location.x, n.location.x + 1]),
                        y: Te([n.location.y - 1, 0, n.location.y, n.location.y + 1])
                    };
                    pt(r) || n.setPath([r])
                }
            }
        }
        aggressMonster(t, s, i) {
            const n = Pt(Zi(t.location, s), Math.sign),
                r = ht(t.location, Pt(n, l => l * i));
            return !pt(r) && (t.setPath([r]), se(s, r) <= 1) ? (setTimeout(() => {
                te.pushIntent("monster_aggressed");
                const c = t.entity.battlespec;
                if (!c) {
                    console.warn("No battlespec for entity", t.entity.name), kt(`No battlespec for entity: ${t.entity.name}, skipping battle`);
                    return
                }
                Ks({
                    type: c,
                    uuid: t.entity.uuid,
                    params: {
                        ambushed: !0
                    }
                }, () => {}, () => {})
            }, 100), !0) : !1
        }
        add(t, s = null, i = !1) {
            return this.nodes[t.uuid] = new Et(t, this.scale, this.config, s, i), this.nodes[t.uuid]
        }
        update(t) {
            const s = [];
            for (const [i, n] of Object.entries(t ?? {})) s.push(i), i in this.nodes ? this.nodes[i].update(n) : this.nodes[i] = new Et(n, this.scale, this.config);
            for (const [i, n] of Object.entries(this.nodes)) s.includes(i) || (n.remove(), delete this.nodes[i])
        }
        setScale(t) {
            this.scale = t;
            for (const [s, i] of Object.entries(this.nodes)) i.setScale(t)
        }
        onPartyBattle(t) {
            t[0] in this.nodes && (t[1] ? this.nodes[t[0]].setIcon("img/icons/battle.png") : this.nodes[t[0]].setIcon(null))
        }
        remove(t) {
            t in this.nodes && (this.nodes[t].remove(), delete this.nodes[t])
        }
        disable(t) {
            t in this.nodes && this.nodes[t].disable()
        }
        destroy() {
            window.clearInterval(this.interval);
            for (const t of Object.values(this.nodes)) t.remove();
            ce.off(fs, this.onPartyBattle), ce.off(gs, this.onRefreshMonsterQuestStatus)
        }
    }
    var fh = Object.defineProperty,
        gh = Object.getOwnPropertyDescriptor,
        de = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? gh(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && fh(t, s, n), n
        };
    const vh = 10,
        Rs = "battlewon",
        ot = e => 2 * Math.floor(e / 2),
        yh = {
            x: 187,
            y: 259
        },
        wh = {
            x: 192,
            y: 259
        },
        bh = {
            x: 183,
            y: 249
        };
    let oe = class extends X {
        constructor() {
            super(...arguments), this.viewState = R, this.targetState = x, this.placeName = Ge, this.environmentStore = F, this.locationStore = j, this.activityStore = $t, this.gameContextStore = Ve, this.mapReady = !1, this.mapTargetStore = x, this.player = null, this.autoPathDestination = null, this.place = null, this.nearestTown = null, this.noisyPoi = null, this.noisyTimeout = null, this.openPoi = null, this.unlockedWaygate = null, this.riftbreaks = [], this.riftbreak = null, this.stepBuffer = 0, this.shadeOpen = !1, this.compass = null, this.offsetX = null, this.offsetY = null, this.zoomTimeout = null, this.revealing = !1, this.MAP_SIZE = ze, this.WALK_SPEED = ct, this.clock = null, this.world = null, this.battleLoading = !1, this.zooming = !1, this.mapScrollPos = null, this.dirtyKey = 0, this.disableCameraResetForNewPlayer = !1, this.openGiver = null, this.openConversation = null, this.showChest = !1, this.debugCollisionMarkers = []
        }
        updateRegionIfClosedConversation(e, t) {
            e === null && t !== null && this.populate()
        }
        onPlace(e, t) {
            e !== null && this.world != null && (e.type == "waygate" && !e.to && e.tier <= this.user.tier && (this.world.waygates.includes(e.uuid) || Z(vs, {
                gate_id: e.uuid,
                action: "waygate"
            }).then(s => {
                var i;
                s.data.success && (this.unlockedWaygate = e, (i = this.world) == null || i.waygates.push(e.uuid))
            })), e.type == "region" && (this.populate(), e.music && !es.battle && Ct.play(e.music, !0)))
        }
        onPoi(e, t) {
            this.newPlaceOpened(e, t)
        }
        onTier(e, t) {
            t !== void 0 && this.user.level < 250 && (this.revealing = !0)
        }
        onActiveItems(e, t) {
            var s;
            (s = this.player) == null || s.setSpeed(this.walkBonus)
        }
        onSprite(e) {
            var t;
            (t = this.player) == null || t.setSprite(e)
        }
        onFollowerSprite(e) {
            var t;
            (t = this.player) == null || t.setFollower(e ?? null)
        }
        onViewDistance() {
            this.user && (ne.boundSize = this.getViewDistance())
        }
        clearAutoPathDestOnArrival() {
            this.autoPathDestination != null && ys(j.location, this.autoPathDestination) && this.onAutopathArrival()
        }
        onAutopathArrival() {
            this.viewState.overviewMapOpen && (this.viewState.overviewMapOpen = !1)
        }
        get scale() {
            return jt.scale
        }
        get fogctx() {
            return this.user.tier < 10 ? `img/avalon/fog/${this.user.tier}/maptiles/` : null
        }
        get finalDestination() {
            return this.player == null ? null : this.player.path.length > 0 ? this.player.path[this.player.path.length - 1] : null
        }
        get walkBonus() {
            let e = 1;
            for (let t of this.user.active_items) t.speed_bonus && (e = e * t.speed_bonus);
            return e
        }
        get overlaySize() {
            const s = ot(window.innerWidth) + 80;
            return s < 520 ? 520 : s < 1e3 ? s : 1e3
        }
        get mapElement() {
            const e = this.$refs.worldMap;
            return e || kt("Map element not found"), e
        }
        get showCompass() {
            return Ue.value.compass == "visible"
        }
        get layerStateClasses() {
            const e = [];
            for (const [t, s] of Object.entries(Ue.value)) e.push(`layer-${t}-${s}`);
            return e
        }
        get riftbreakOverlays() {
            const e = [];
            for (const t of this.riftbreaks) {
                const s = P * this.scale * t.x - 240,
                    i = P * this.scale * t.y - 240;
                e.push([t, `translate(${s}px, ${i}px)`])
            }
            return e
        }
        get placeIntents() {
            var t, s, i, n, r, l;
            let e = [];
            for (let c of Object.values(T))
                if (c.worldmap_tile && !(c.uuid == "home" && this.user.level == 1)) {
                    if (c.type == "town") {
                        let g = P * this.scale * c.worldmap_tile.x,
                            w = P * this.scale * c.worldmap_tile.y - 90;
                        const v = Object.values(W.questgivers).filter(m => m.questgiver_ref_id === null || m.questgiver_ref_id === c.uuid),
                            E = Ve.conquerors_version > 0 && c.uuid != "home" && c.worldmap_tile != null;
                        e.push({
                            uuid: c.uuid,
                            function: this.enterTown,
                            translate: `translate(calc(${g}px - 50%), calc(${w}px - 50%)`,
                            label: this.$i18n.t("Tap to enter"),
                            name: Ge(c),
                            tier: c.tier,
                            active: c.uuid == ((t = this.nearestTown) == null ? void 0 : t.uuid),
                            type: "town",
                            settlement: E,
                            overlaidSprite: v.length > 0 ? v[0].sprite : null
                        })
                    }
                    if (c.type == "poi") {
                        let g = P * this.scale * c.worldmap_tile.x,
                            w = P * this.scale * c.worldmap_tile.y - 160,
                            v = this.$i18n.t("Tap to enter");
                        c.poi_type == "signpost" && (g = P * this.scale * c.worldmap_tile.x, w = P * this.scale * c.worldmap_tile.y - 80, v = this.$i18n.t("Tap to read")), e.push({
                            uuid: c.uuid,
                            function: this.enterPoi,
                            translate: `translate(calc(${g}px - 50%), calc(${w}px - 50%)`,
                            label: v,
                            name: c.name,
                            tier: c.tier,
                            settlement: !1,
                            active: c.uuid == ((s = this.place) == null ? void 0 : s.uuid),
                            type: "poi",
                            poiType: c.poi_type
                        })
                    }
                    if (c.type == "waygate" && c.tier <= this.user.tier) {
                        let g = ((i = c.poi_offset) == null ? void 0 : i.x) || 0,
                            w = ((n = c.poi_offset) == null ? void 0 : n.y) || 0,
                            v = P * this.scale * (c.worldmap_tile.x + g),
                            E = P * this.scale * (c.worldmap_tile.y + w);
                        c.to ? e.push({
                            uuid: c.uuid,
                            function: this.enterWaygate,
                            translate: `translate(calc(${v}px - 50%), calc(${E}px - 50%)`,
                            label: this.$i18n.t("Tap to enter"),
                            name: c.name,
                            tier: c.tier,
                            settlement: !1,
                            active: c.uuid == ((r = this.place) == null ? void 0 : r.uuid),
                            type: "waygate"
                        }) : e.push({
                            uuid: c.uuid,
                            function: () => {
                                this.viewState.overviewMapOpen = !0, G.play("click")
                            },
                            translate: `translate(calc(${v}px - 50%), calc(${E}px - 50%)`,
                            label: this.$i18n.t("View"),
                            name: c.name,
                            tier: c.tier,
                            settlement: !1,
                            active: c.uuid == ((l = this.place) == null ? void 0 : l.uuid),
                            type: "waygate"
                        })
                    }
                } return e
        }
        newPlaceOpened(e, t) {
            var s, i, n;
            if (this.player != null) {
                if (e === null) {
                    t !== null && ee.playerChangedPlace("overworld", this.player.location);
                    return
                } else if (this.placeIsArea(e)) {
                    let r = e.uuid;
                    r === "home" && (r = `${r}:${((n=(i=(s=this.user.vessel)==null?void 0:s.config)==null?void 0:i.owner)==null?void 0:n.uuid)??this.player.entity.uuid}`), ee.playerChangedPlace(r, this.player.location)
                }
            }
        }
        getViewDistance() {
            return 150 + Ee(this.user.view_distance - 250, 0)
        }
        clickedMetaHint(e) {
            switch (console.log(e, "clicked with req_key", e.req_key, "and req_meta_hint", e.req_meta_hint), e.req_key) {
                case "monsters":
                    e.req_meta_hint !== null && e.req_meta_hint.cls_key == "monsters" && this.openCodexForMonster(e.req_meta_hint.amount.thing);
                    break;
                case "items":
                    this.autoPathToMetaHint(e);
                    break;
                case "meet_npc":
                    this.autoPathToMetaHint(e);
                    break;
                case "follower":
                    console.warn("follower metahint clicked");
                    break;
                case "build":
                    this.autoPathToMetaHint(e);
                    break;
                case "generic":
                    console.warn("generic metahint clicked");
                    break;
                default:
                    e.town_hint ? this.autoPathToMetaHint(e) : Ys(e.req_key)
            }
        }
        openCodexForMonster(e) {
            console.log("opening codex for monster", e), te.pushIntent("open_codex"), G.play("click"), R.codex = {
                entry: e,
                open: !0
            }, console.log("codex opened for monster", e)
        }
        autoPathToMetaHint(e) {
            if (!e.town_hint) {
                console.log("no town hint in metahint");
                return
            }
            const t = T[e.town_hint.town_id];
            if (!t) {
                console.error(`could not find ${e.town_hint.town_id} in PLACES`);
                return
            }
            if (t.worldmap_tile) this.pathfind({
                destination: t.worldmap_tile
            });
            else {
                let s = null,
                    i = null;
                if (!t.bounds) {
                    console.error("town has no bounds", t.uuid);
                    return
                }
                for (const n of t.bounds) {
                    const r = {
                        x: Math.floor(n.left + (n.right - n.left) / 2),
                        y: Math.floor(n.top + (n.bottom - n.top) / 2)
                    };
                    let l = r,
                        c = j.location;
                    if (c == null) {
                        kt("tileOrigin is null while trying to path to metahint");
                        return
                    }
                    let g = ut(),
                        [w, v] = je(c, l, g);
                    if (v) {
                        console.warn("pathfinding ended early, trying next bounds");
                        continue
                    }
                    if (w == null) {
                        kt("no valid path while trying to path to metahint");
                        return
                    }(s === null || w.length < s.length) && (s = w, i = r)
                }
                s && i != null ? this.pathfind({
                    destination: i
                }) : i == null ? console.error("target dest is null trying to autopath to metahint", e.hint_text) : console.error("could not find a path to the center of the area")
            }
        }
        mounted() {
            window.gigaScene = this;
            //GIGA: Map bridge for Auto Battle: live positions, walking and engaging a mob
            const gigaSelf = this;
            const gigaNode = id => {
                const gp = gigaSelf.populations;
                const gn = gp && (gp.monsters.nodes[id] || gp.bosses.nodes[id]);
                return gn && !gn.removed ? gn : null
            };
            //GIGA: A tile the hero may stand on: the same test as checkCollisionTile (water, cliffs,
            // tiles above the hero's tier) without its "not ready" message.
            const gigaWalkable = loc => !!loc && Number.isInteger(loc.x) && Number.isInteger(loc.y) && loc.x >= 0 && loc.y >= 0 &&
                !pt(loc) && !si(loc, gigaSelf.user && typeof gigaSelf.user.tier === "number" ? gigaSelf.user.tier : 0);
            // Nearest such tile, ring by ring around the target; null when none is within reach.
            const gigaNearestWalkable = (loc, reach = 12) => {
                if (!loc || typeof loc.x !== "number" || typeof loc.y !== "number") return null;
                const cx = Math.round(loc.x),
                    cy = Math.round(loc.y);
                if (gigaWalkable({
                        x: cx,
                        y: cy
                    })) return {
                    x: cx,
                    y: cy
                };
                for (let r = 1; r <= reach; r++) {
                    let best = null,
                        bestD = Infinity;
                    for (let dx = -r; dx <= r; dx++)
                        for (let dy = -r; dy <= r; dy++) {
                            if (Math.max(Math.abs(dx), Math.abs(dy)) !== r) continue;
                            const tile = {
                                    x: cx + dx,
                                    y: cy + dy
                                },
                                d = dx * dx + dy * dy;
                            if (d < bestD && gigaWalkable(tile)) {
                                best = tile;
                                bestD = d
                            }
                        }
                    if (best) return best;
                }
                return null
            };
            window.gigaSceneApi = {
                origin: () => j.location ? {
                    x: j.location.x,
                    y: j.location.y
                } : null,
                // Where the server has the mob (markers wander on screen; the server checks this spot)
                mob: id => {
                    const gn = gigaNode(id),
                        gl = gn && gn.entity.location;
                    return gl ? {
                        x: gl[1],
                        y: gl[0]
                    } : gn && gn.location ? {
                        x: gn.location.x,
                        y: gn.location.y
                    } : null
                },
                walkable: gigaWalkable,
                nearestWalkable: gigaNearestWalkable,
                // Never into water: both go to the nearest walkable tile, or nowhere (false).
                walkTo: loc => {
                    const to = gigaNearestWalkable(loc);
                    return to ? gigaSelf.pathfind({
                        destination: to
                    }) : false
                },
                teleportTo: loc => {
                    const to = gigaNearestWalkable(loc);
                    if (!to) return false;
                    gigaSelf.forceLocation(to);
                    return true
                },
                // The battle request carries no position: the server checks the one the last
                // populate sent, so send the current one first.
                engage: (id, ok, fail) => {
                    const gn = gigaNode(id);
                    if (!gn || !gn.entity.battlespec) {
                        fail && fail();
                        return
                    }
                    // Same request as the Battle button (an ambush makes the server send a whole pack)
                    //GIGA: the server refuses about 1 in 9 position refreshes (success: false, seen live):
                    //GIGA: populate then never calls back, so the battle request also goes out after 1 s
                    let gigaSent = !1;
                    const gigaFight = () => {
                        if (gigaSent) return;
                        gigaSent = !0;
                        // The refresh may be the first snapshot reflecting the last kill.
                        if (window.autoBattleQuestOnly && !gigaNode(id)?.needsQuestKill()) return;
                        Ks({
                            type: gn.entity.battlespec,
                            uuid: gn.entity.uuid
                        }, () => {
                            setTimeout(() => {
                                x.monster = null
                            }, 500), St.battleLoading = !1, ok && ok()
                        }, () => {
                            St.battleLoading = !1, fail && fail()
                        })
                    };
                    gigaSelf.populate(gigaFight);
                    setTimeout(gigaFight, 1e3)
                },
                questNeeds: id => !!gigaNode(id)?.needsQuestKill(),
                chests: () => {
                    const gc = gigaSelf.populations && gigaSelf.populations.chests;
                    return gc ? Object.entries(gc.nodes).filter(([, gn]) => !gn.removed && !gn.animating && gn.location).map(([gid, gn]) => ({
                        id: gid,
                        x: gn.location.x,
                        y: gn.location.y
                    })) : []
                },
                // Interaction Range hack: walk (or teleport) next to a far map marker, tell the server
                // where the hero is, then run the tap. The server only accepts it next to the target.
                interactFar: (gn, act) => {
                    if (!gn || !gn.location) return;
                    const dest = {
                        x: gn.location.x,
                        y: gn.location.y
                    };
                    const done = () => gigaSelf.populate(() => {
                        gn.removed || act()
                    });
                    window.clearInterval(window.gigaInteractTimer);
                    if (window.alwaysTeleport) {
                        gigaSelf.forceLocation(dest);
                        window.setTimeout(done, 300);
                        return
                    }
                    gigaSelf.setDestination(dest);
                    const started = Date.now();
                    window.gigaInteractTimer = window.setInterval(() => {
                        if (gn.removed || Date.now() - started > 30000) {
                            window.clearInterval(window.gigaInteractTimer);
                            return
                        }
                        if (j.location && gn.location && se(j.location, gn.location) <= 1.5) {
                            window.clearInterval(window.gigaInteractTimer);
                            done()
                        }
                    }, 300)
                },
                hero: () => gigaSelf.user,
                hasChest: id => {
                    const gc = gigaSelf.populations && gigaSelf.populations.chests;
                    return !!(gc && gc.nodes[id] && !gc.nodes[id].removed)
                },
                // Same as tapping the chest; the server checks the last position sent, so send it first
                openChest: id => {
                    const gc = gigaSelf.populations && gigaSelf.populations.chests;
                    const gn = gc && gc.nodes[id];
                    gn && !gn.removed && gigaSelf.populate(() => {
                        const gn2 = gc.nodes[id];
                        gn2 && !gn2.removed && gn2.element && gn2.onClick()
                    })
                },
                //GIGA: Potion Refill: travel to a town's world-map tile and enter it
                goToTown: (uuid, ok, fail) => {
                    const town = T[uuid];
                    if (!town || town.type !== "town" || !town.worldmap_tile) {
                        fail && fail();
                        return
                    }
                    if (!gigaSelf.nearestTown || gigaSelf.nearestTown.uuid !== uuid) {
                        gigaSelf.forceLocation({
                            x: town.worldmap_tile.x,
                            y: town.worldmap_tile.y
                        });
                    }
                    gigaSelf.populate(() => {
                        if (gigaSelf.nearestTown && gigaSelf.nearestTown.uuid === uuid) {
                            gigaSelf.enterTown();
                            ok && ok();
                        } else {
                            fail && fail();
                        }
                    });
                },
                //GIGA: Auto Quests: live quest mobs, town entry and region centres
                mobs: () => {
                    const out = [];
                    for (const kind of ["monsters", "bosses"]) {
                        const gp = gigaSelf.populations && gigaSelf.populations[kind];
                        if (!gp) continue;
                        for (const [id, gn] of Object.entries(gp.nodes)) {
                            if (gn.removed || !gn.entity || !gn.entity.battlespec) continue;
                            const gl = gn.entity.location;
                            const loc = gl ? {
                                x: gl[1],
                                y: gl[0]
                            } : gn.location;
                            if (!loc) continue;
                            out.push({
                                id,
                                x: loc.x,
                                y: loc.y,
                                type_id: gn.entity.type_id,
                                is_quest: !!gn.entity.is_quest,
                                needsQuest: !!gn.needsQuestKill(),
                                name: gn.entity.name,
                                //GIGA: Prefer Level-Matched Monsters / Skip Arisen Mobs
                                level: gn.entity.level,
                                tier: gn.entity.tier,
                                is_arisen: !!gn.entity.is_arisen,
                                is_berserk: !!gn.entity.is_berserk,
                                is_boss: !!gn.entity.is_boss
                            });
                        }
                    }
                    return out;
                },
                //GIGA: Tour All Towns: traveling traders (shops in the ephemeral layer) near the hero
                traders: () => {
                    const out = [];
                    const gp = gigaSelf.populations && gigaSelf.populations.ephemeral;
                    for (const [id, gn] of Object.entries(gp ? gp.nodes : {})) {
                        if (gn.removed || !gn.entity || gn.entity.type !== "shop") continue;
                        const gl = gn.entity.location;
                        const loc = gl ? {
                            x: gl[1],
                            y: gl[0]
                        } : gn.location;
                        if (!loc) continue;
                        out.push({
                            id: gn.entity.uuid || id,
                            name: gn.entity.name,
                            x: loc.x,
                            y: loc.y
                        });
                    }
                    return out;
                },
                enterTown: (uuid, walkOnly) => {
                    const place = T[uuid];
                    if (!place || place.type !== "town" || !place.worldmap_tile) return false;
                    // On foot: only when the hero already stands at the gate (findPlace's range).
                    if (walkOnly) {
                        if (!j.location || se(j.location, place.worldmap_tile) > vh) return false;
                    } else gigaSelf.forceLocation({
                        x: place.worldmap_tile.x,
                        y: place.worldmap_tile.y
                    });
                    gigaSelf.nearestTown = place;
                    gigaSelf.enterTown();
                    return true;
                },
                townTile: uuid => {
                    const place = T[uuid];
                    return place && place.type === "town" && place.worldmap_tile ? {
                        x: place.worldmap_tile.x,
                        y: place.worldmap_tile.y
                    } : null
                },
                towns: () => Object.entries(T).filter(([, p]) => p && p.type === "town" && p.worldmap_tile)
                    .map(([key, p]) => ({
                        uuid: key,
                        name: p.name,
                        tier: typeof p.tier === "number" ? p.tier : 0,
                        x: p.worldmap_tile.x,
                        y: p.worldmap_tile.y
                    })),
                // World-map NPCs and whether they offer ("!") or hold ("?") quests, plus travelers:
                // other players' Adventurer's Guild quests (their card always offers one; skip your own).
                npcs: () => {
                    const out = [];
                    const gp = gigaSelf.populations && gigaSelf.populations.npcs;
                    for (const [id, gn] of Object.entries(gp ? gp.nodes : {})) {
                        if (gn.removed || !gn.entity) continue;
                        const gl = gn.entity.location;
                        const loc = gl ? {
                            x: gl[1],
                            y: gl[0]
                        } : gn.location;
                        if (!loc) continue;
                        out.push({
                            id,
                            uuid: gn.entity.uuid || id,
                            name: gn.entity.name,
                            x: loc.x,
                            y: loc.y,
                            hasNew: !!gn.entity.has_new_quests,
                            hasActive: !!gn.entity.has_active_quests,
                            kind: "npc"
                        });
                    }
                    const ga = gigaSelf.populations && gigaSelf.populations.adventurers;
                    for (const [id, gn] of Object.entries(ga ? ga.nodes : {})) {
                        if (gn.removed || !gn.entity || gn.entity.is_author) continue;
                        const gl = gn.entity.location;
                        const loc = gl ? {
                            x: gl[1],
                            y: gl[0]
                        } : gn.location;
                        if (!loc) continue;
                        out.push({
                            id,
                            uuid: gn.entity.uuid || id,
                            name: gn.entity.name,
                            x: loc.x,
                            y: loc.y,
                            hasNew: true,
                            hasActive: false,
                            kind: "adventurer"
                        });
                    }
                    return out;
                },
                refresh: cb => gigaSelf.populate(cb),
                //GIGA: Auto World Raid: raid markers on the map with their tap range
                raids: () => {
                    const out = [];
                    const gp = gigaSelf.populations && gigaSelf.populations.raids;
                    for (const gn of Object.values(gp ? gp.nodes : {})) {
                        if (!gn || gn.removed || !gn.entity || !gn.entity.uuid) continue;
                        const e = gn.entity, gl = e.location;
                        const loc = gl ? { x: gl[1], y: gl[0] } : gn.location;
                        if (!loc) continue;
                        out.push({
                            uuid: e.uuid,
                            context: e.context,
                            name: e.name,
                            tier: e.tier,
                            level: e.level,
                            is_berserk: !!e.is_berserk,
                            x: loc.x,
                            y: loc.y,
                            range: typeof gn.getInteractionRange === "function" ? gn.getInteractionRange() : 15
                        });
                    }
                    return out;
                },
                //GIGA: Fight range: the marker's own tap range (interactionrange + view distance / 50)
                fightRange: id => {
                    const gn = gigaNode(id);
                    return gn && typeof gn.getInteractionRange === "function" ? gn.getInteractionRange() : 0;
                },
                //GIGA: XP Region: every map region with its tier and the name the player sees
                //GIGA: Battle Dungeons: dungeon (and other) points of interest, and opening one the
                //GIGA: way Tap to enter does (openPoi mounts the dungeon screen)
                pois: () => Object.entries(T).filter(([, p]) => p && p.type === "poi" && p.worldmap_tile)
                    .map(([key, p]) => {
                        let name = p.name;
                        try {
                            name = window.app && window.app.$t ? window.app.$t(p.name) : p.name
                        } catch (e) {}
                        return {
                            uuid: key,
                            name: name,
                            tier: typeof p.tier === "number" ? p.tier : 0,
                            poi_type: p.poi_type || null,
                            mode: p.dungeon_info && p.dungeon_info.dungeon_mode || null,
                            fixed: !!p.dungeon_info,
                            x: p.worldmap_tile.x,
                            y: p.worldmap_tile.y
                        };
                    }),
                enterPoi: uuid => {
                    const place = T[uuid];
                    if (!place || place.type !== "poi") return false;
                    gigaSelf.stopDestination();
                    gigaSelf.openPoi = place;
                    return true;
                },
                regions: () => Object.entries(T).filter(([, p]) => p && p.type === "region" && Array.isArray(p.bounds) && p.bounds.length)
                    .map(([key, p]) => {
                        let name = p.name;
                        try {
                            name = window.app && window.app.$t ? window.app.$t(p.name) : p.name
                        } catch (e) {}
                        return {
                            uuid: key,
                            name: name,
                            tier: typeof p.tier === "number" ? p.tier : 0
                        };
                    }),
                regionCenter: uuid => {
                    const place = T[uuid];
                    const bound = place && place.bounds && place.bounds[0];
                    if (!bound) return null;
                    return {
                        x: Math.floor(bound.left + (bound.right - bound.left) / 2),
                        y: Math.floor(bound.top + (bound.bottom - bound.top) / 2)
                    };
                },
                // Walking through a quest region: every rectangle of it, a fresh populate (the server
                // reports only the mobs around the position sent) and whether the hero is still walking.
                regionBounds: uuid => {
                    const place = T[uuid];
                    if (!place || place.type !== "region" || !Array.isArray(place.bounds)) return [];
                    return place.bounds.map(b => ({
                        left: b.left,
                        right: b.right,
                        top: b.top,
                        bottom: b.bottom
                    }));
                },
                scan: () => gigaSelf.populate(),
                moving: () => !!(gigaSelf.player && gigaSelf.player.path && gigaSelf.player.path.length > 0),
                // Codex "Found in:" lists localized region names; T keeps English names shown through $t.
                // Keeps the codex order, skips non-regions and regions above the hero's tier.
                regionsNamed: names => {
                    const norm = v => String(v == null ? "" : v).trim().toLowerCase();
                    const tr = v => {
                        try {
                            return window.app && window.app.$t ? window.app.$t(v) : v
                        } catch (e) {
                            return v
                        }
                    };
                    const heroTier = gigaSelf.user && typeof gigaSelf.user.tier === "number" ? gigaSelf.user.tier : null;
                    const out = [];
                    for (const name of names || []) {
                        const wanted = norm(name);
                        if (!wanted) continue;
                        for (const [key, place] of Object.entries(T)) {
                            if (!place || place.type !== "region" || !place.bounds || !place.bounds.length) continue;
                            if (heroTier !== null && typeof place.tier === "number" && place.tier > heroTier) continue;
                            const uuid = key;
                            if (out.includes(uuid)) continue;
                            if (norm(tr(place.name)) === wanted || norm(place.name) === wanted || norm(place.basename) === wanted) out.push(uuid);
                        }
                    }
                    return out;
                }
            };
            if (!j.location) {
                let e = null;
                if (this.user.location) {
                    if (e = {
                            y: this.user.location.latitude,
                            x: this.user.location.longitude
                        }, this.checkCollisionTile(e) || e.x < 0 || e.y < 0) {
                        const t = T.home.worldmap_tile;
                        e = {
                            x: t.x,
                            y: t.y
                        }
                    }
                } else Jt.value.skip_rats == "skip_rats" ? (e = {
                    ...bh
                }, J.place = T.home, Qt("town")) : (e = {
                    ...yh
                }, this.disableCameraResetForNewPlayer = !0, setTimeout(() => {
                    this.pathfind({
                        destination: wh
                    }), ne.applyOffset({
                        x: 150,
                        y: -1
                    })
                }, 1e3));
                j.location = e
            }
            this.load(() => {
                setTimeout(() => {
                    this.initialize()
                }, 100)
            }), this._populate = Vt(() => {
                setTimeout(() => {
                    this.populate()
                }, 5e3)
            }, 3e4), this.clock = window.setInterval(this.setTime, 6e4), this.drainInertiaBuffer = Vt(this.drainInertiaBuffer, 5), this.setTime(), this.signals.on(ws, this.onPlayerDefeated), this.signals.on(bs, this.onWorldEntityDefeated), this.signals.on(ks, this.onHuntingSiteCleared), this.signals.on(dt, this.populate), this.signals.on($s, this.populate), this.signals.on(Ts, this.populate), ce.on(Cs, this.onPartyChatSpoken), ce.on(Ss, this.onPartyChatReacted), Ot.registerScope(Rs, this.clearDefeatedMonsters), Tt("Map", {}), this.setWindowRatio(), window.addEventListener("resize", this.onResizeSetWindowRatio), Ct.play("world", !0), window.DEBUG && Object.entries(T).filter(([t, s]) => s.type == "area_giver_chest").forEach(([t, s]) => {
                if (!s.worldmap_tile) {
                    console.warn("no worldmap tile for area giver", s);
                    return
                }
            })
        }
        onResizeSetWindowRatio() {
            this.setWindowRatio()
        }
        unmounted() {
            window.gigaScene = null;
            window.gigaSceneApi = null;
            var e, t;
            if ((e = this.player) == null || e.stop(), (t = this.player) == null || t.clearSpeech(), ne.detach(), this.clock != null && window.clearInterval(this.clock), this.signals.off(bs, this.onWorldEntityDefeated), this.signals.off(ks, this.onHuntingSiteCleared), this.signals.off(ws, this.onPlayerDefeated), this.signals.off(dt, this.populate), this.signals.off($s, this.populate), this.signals.off(Ts, this.populate), ce.off(Cs, this.onPartyChatSpoken), ce.off(Ss, this.onPartyChatReacted), Ot.clearScope(Rs), ee.off("member:entered-scene", this.partyMemberEnteredOverworld), ee.off("member:left-scene", this.partyMemberLeftOverworld), ee.off("member:moved", this.partyMemberMoved), ee.off("member:metadata", this.partyMemberMetadataChanged), ee.off("member:state-change", this.partyMemberStateChanged), this.populations)
                for (let s of Object.values(this.populations)) s.destroy();
            window.removeEventListener("resize", this.onResizeSetWindowRatio), window.DEBUG && window.addEventListener("keyup", this.windowDebugKeyup)
        }
        partyChatPlayer(e) {
            var s, i;
            if (this.openPoi && this.placeIsArea(this.openPoi)) return null;
            const t = e == this.user.uuid ? this.player : (i = (s = this.populations) == null ? void 0 : s.party) == null ? void 0 : i.nodes[e];
            return t && t.hasRendered && !t.removed && !t.leavingOverworld ? t : null
        }
        onPartyChatSpoken(e) {
            var t;
            e.key == "party" && ((t = this.partyChatPlayer(e.user_uuid)) == null || t.say(e.message))
        }
        onPartyChatReacted(e) {
            var s;
            if (e.key != "party") return;
            const t = wn[e.reaction];
            t && ((s = this.partyChatPlayer(e.reactor_uuid)) == null || s.say("", t))
        }
        placeIsArea(e) {
            return ["poi", "town", "region"].includes(e.type) ? e.type === "poi" ? e.poi_type == null ? (console.error("poi place has no poi_type", e), !1) : ["deep_dungeon", "tower"].includes(e.poi_type) : !0 : !1
        }
        onBattleIntent(e) {
            if (te.pushIntent("start_world_monster_battle"), e.battlespec == null) {
                console.error("monster.battlespec is undefined", e.battlespec);
                return
            }
            Ks({
                type: e.battlespec,
                uuid: e.uuid
            }, () => {
                e && setTimeout(() => {
                    x.monster = null
                }, 500), St.battleLoading = !1
            }, () => {
                St.battleLoading = !1
            })
        }
        onLocationUpdated(e, t) {
            j.location = e, this.stepBuffer++, this.user.party && ee.playerMoved(j.location), this.findPlace(), this._populate(), t && We.unassisted_camera == "off" && (this.disableCameraResetForNewPlayer ? this.disableCameraResetForNewPlayer = !1 : this.removeOffset())
        }
        clearDefeatedMonsters(e, t) {
            const s = t;
            s.uuid != this.user.uuid && this.populations && (this.populations.monsters.remove(s.entityId), this.populations.bosses.remove(s.entityId))
        }
        setTime() {
            let t = new Date().getUTCMinutes(),
                s = 60 / 24;
            F.time = t / s, F.time > 8 && F.time < 18 ? F.nighttime = !0 : F.nighttime && (F.nighttime = !1)
        }
        load(e) {
            xt(vs, {
                tz: Intl.DateTimeFormat().resolvedOptions().timeZone
            }).then(t => {
                this.world = t.data.result, e == null || e()
            }).catch(() => {
                setTimeout(() => {
                    this.load(e)
                }, 2e3)
            })
        }
        onScroll(e) {
            const t = e.target,
                s = t.scrollTop,
                i = t.scrollLeft;
            this.mapScrollPos = {
                x: i,
                y: s
            }
        }
        recenter() {
            const {
                x: e,
                y: t
            } = this.convertTilePosToPixelPos(j.location);
            this.mapElement.scrollTo({
                top: t - window.innerHeight / 2,
                left: e - window.innerWidth / 2
            })
        }
        initialize() {
            var s;
            const e = this.$refs.populationsContainer,
                t = {
                    getViewDistance: () => this.user.view_distance,
                    getOrigin: () => j.location,
                    getAggression: () => this.place && this.place.tier >= 3 ? Be.clamp(this.place.tier - this.user.tier, 0, 2) : 0,
                    onInteractionError: () => {
                        this.showMessage(this.$i18n.t("You must move closer."))
                    }
                };
            this.populations = {
                player: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !0,
                    walk: !1,
                    layer: "player",
                    aggressive: !1,
                    size: 16,
                    shadow: !1,
                    interactionrange: 20,
                    bridge: t,
                    collider: this.checkCollisionTile,
                    onLocationUpdated: this.onLocationUpdated,
                    onClick: i => {
                        this.removeOffset()
                    }
                }),
                monsters: new ie({
                    element: e,
                    levels: this.user.settings.monster_levels,
                    scale: this.scale,
                    animated: !0,
                    layer: "monsters",
                    walk: !0,
                    shadow: !1,
                    aggressive: !0,
                    size: 16,
                    interactionrange: 20,
                    bridge: t,
                    onClick: i => {
                        x.monster = i
                    },
                    onLongPress: i => {
                        this.onBattleIntent(i)
                    }
                }),
                bosses: new ie({
                    element: e,
                    levels: this.user.settings.monster_levels,
                    scale: this.scale,
                    animated: !1,
                    layer: "bosses",
                    aggressive: !0,
                    walk: !0,
                    shadow: !1,
                    size: 16,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        x.monster = i
                    },
                    onLongPress: i => {
                        this.onBattleIntent(i)
                    }
                }),
                huntingSites: new ie({
                    element: e,
                    levels: this.user.settings.monster_levels,
                    scale: this.scale,
                    animated: !1,
                    layer: "bosses",
                    aggressive: !1,
                    walk: !1,
                    shadow: !1,
                    size: 16,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        x.huntingSite = i
                    }
                }),
                raids: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !1,
                    aggressive: !1,
                    layer: "events",
                    walk: !1,
                    shadow: !1,
                    size: 16,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        x.raid = i
                    }
                }),
                chests: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !1,
                    aggressive: !1,
                    walk: !1,
                    shadow: !1,
                    layer: "items",
                    size: 24,
                    interactionrange: 15,
                    consumed: !0,
                    bridge: t,
                    onClick: i => {
                        tn(i.uuid, () => {
                            this.populations.chests.remove(i.uuid)
                            //GIGA: Drop the opened chest from the left list too
                            const gigaChestEl = document.getElementById(i.uuid);
                            gigaChestEl && gigaChestEl.getAttribute('giga') && gigaChestEl.remove();
                        })
                    }
                }),
                npcs: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !0,
                    aggressive: !1,
                    shadow: !1,
                    layer: "npcs",
                    walk: !0,
                    size: 16,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        x.npc = i
                    }
                }),
                adventurers: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !0,
                    aggressive: !1,
                    shadow: !0,
                    layer: "npcs",
                    walk: !0,
                    size: 16,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        x.adventurer = i
                    }
                }),
                party: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !0,
                    walk: !0,
                    layer: "player",
                    shadow: !1,
                    aggressive: !1,
                    size: 16,
                    interactionrange: 40,
                    bridge: t,
                    onClick: i => {
                        R.playerProfile = i.uuid
                    }
                }),
                memories: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !1,
                    aggressive: !1,
                    layer: "items",
                    shadow: !1,
                    walk: !1,
                    size: 64,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        x.memory = i
                    }
                }),
                ephemeral: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !1,
                    aggressive: !1,
                    layer: "items",
                    shadow: !1,
                    walk: !1,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        i.type === "tower" && (x.tower = i), i.type === "monument" && (x.monument = i), i.type === "shop" && Kt(i)
                    }
                }),
                interactables: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !1,
                    aggressive: !1,
                    layer: "items",
                    shadow: !1,
                    walk: !1,
                    size: 64,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        Z(B.SERVER_URI + i.endpoint, {
                            action: "interactable",
                            uuid: i.uuid,
                            type: i.type
                        }).then(n => {
                            n.data.success ? (this.signals.send(Xs), this.signals.send(Ae), Gs.stack.push(n.data.result)) : this.showError(this.$i18n.t("You are unable to interact with this object at this time.")), this.populations.interactables.disable(i.uuid)
                        })
                    }
                }),
                areaGivers: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !0,
                    aggressive: !1,
                    layer: "player",
                    shadow: !0,
                    walk: !0,
                    size: 16,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        this.onAreaGiverClick(i)
                    }
                }),
                areaGiverChests: new ie({
                    element: e,
                    levels: !1,
                    scale: this.scale,
                    animated: !1,
                    aggressive: !1,
                    layer: "player",
                    shadow: !1,
                    walk: !1,
                    size: 32,
                    interactionrange: 15,
                    bridge: t,
                    onClick: i => {
                        this.onAreaGiverChestClick(i)
                    }
                })
            }, this.player = this.populations.player.add({
                name: this.user.username,
                uuid: this.user.uuid,
                level: this.user.level,
                sprite: this.user.sprite,
                tier: this.user.tier,
                location: [j.location.y, j.location.x]
            }, this.user.follower, !0), (s = this.player) == null || s.setSpeed(this.walkBonus), this.recenter(), this.findPlace(), bn.onAuth(() => {
                let i = "overworld";
                this.openPoi && this.placeIsArea(this.openPoi) && (i = this.openPoi.uuid), ee.playerChangedPlace(i, this.player.location);
                for (const n of ee.membersInSamePlace()) this.partyMemberEnteredOverworld({
                    member: n
                })
            }), ee.on("member:entered-scene", this.partyMemberEnteredOverworld, this), ee.on("member:left-scene", this.partyMemberLeftOverworld, this), ee.on("member:moved", this.partyMemberMoved, this), ee.on("member:metadata", this.partyMemberMetadataChanged, this), ee.on("member:state-change", this.partyMemberStateChanged, this), window.DEBUG && window.addEventListener("keyup", this.windowDebugKeyup), this.populate(), window.setTimeout(() => {
                ne.attach(this.mapElement, this.convertTilePosToPixelPos(j.location), ct * this.walkBonus * 2, this.getViewDistance()), this.onViewDistance()
            }, 100), this.mapReady = !0
        }
        drawDebugCollisionMarkers(e, t) {
            const s = this.$refs.populationsContainer;
            for (let i = e.x - t; i < e.x + t; i++)
                for (let n = e.y - t; n < e.y + t; n++) {
                    const r = {
                        x: i,
                        y: n
                    };
                    if (!this.checkCollisionTile(r)) continue;
                    let l = new ri(s, {
                        position: r,
                        scale: 2,
                        context: "final",
                        rotation: "0deg",
                        delay: 0
                    });
                    this.debugCollisionMarkers.push(l)
                }
        }
        debugClearDebugCollisionMarkers() {
            for (this.debugCollisionMarkers.map(e => e.remove()); this.debugCollisionMarkers.length > 0;) this.debugCollisionMarkers.pop()
        }
        windowDebugKeyup(e) {
            if (!(R.overviewMapOpen || R.scene == "deep_dungeon" || lt.chatOpen)) {
                if (e.target.tagName.toLowerCase() == "input") {
                    console.log("input is focused, debug keys ignored");
                    return
                }
                if (e.keyCode == 87) this.debugCollisionMarkers.length > 0 ? this.debugClearDebugCollisionMarkers() : this.drawDebugCollisionMarkers(this.player.location, 10);
                else if (e.keyCode == 81) this.debugClearDebugCollisionMarkers();
                else if (e.keyCode != 69)
                    if (e.keyCode == 74) this.revealing = !0;
                    else if (e.keyCode == 75) this.revealing = !1;
                else if (e.keyCode == 76) this.user.level_up = !0;
                else if (e.keyCode == 82) document.body.querySelectorAll("img").forEach(t => {
                    let s = t.src;
                    const i = () => {
                        t.src = null, t.src = s
                    };
                    fetch(s, {
                        cache: "reload",
                        mode: "no-cors"
                    }).then(i)
                }), console.log("forcing browser to reload all images in DOM");
                else if (e.keyCode == 186) this.user.level_up = !1;
                else if (e.keyCode == 88) this.user.experience = this.user.experience + 200;
                else if (e.keyCode == 90) this.user.experience = this.user.experience - 200;
                else if (e.keyCode == 80) {
                    const t = [];
                    console.log("starting");
                    for (let n = 0; n < 25; n++) {
                        const r = Date.now();
                        let l = ut();
                        je({
                            x: 5,
                            y: 160
                        }, {
                            x: 494,
                            y: 503
                        }, l);
                        const c = Date.now();
                        t.push(c - r)
                    }
                    const i = t.reduce((n, r) => n + r, 0) / t.length;
                    console.log(`pathfinding took ${i}ms`)
                } else e.keyCode == 65 && this.populations.areaGivers.add({
                    name: this.$i18n.t("Chest"),
                    scale: 2,
                    sprite: "img/monuments/chest.png",
                    uuid: "discovery-chest",
                    data: {
                        quest_uuid: "123213"
                    },
                    location: [this.player.location.y + 2, this.player.location.x + 2]
                })
            }
        }
        get currentlyInPlace() {
            return this.place ? this.place : this.openPoi ? this.openPoi : this.nearestTown ? this.nearestTown : null
        }
        partyMemberStateChanged(e) {
            if (!(e.playerUuid in this.populations.party.nodes)) return;
            const t = this.populations.party.nodes[e.playerUuid];
            switch (e.state) {
                case Es.NORMAL:
                    t.setIcon(null);
                    break;
                case Es.IN_BATTLE:
                    t.setIcon("img/icons/battle.png");
                    break
            }
        }
        partyTownMarker(e) {
            if (!e) return null;
            const t = T[e.startsWith("home:") ? "home" : e];
            return (t == null ? void 0 : t.type) != "town" || !t.worldmap_tile ? null : {
                x: P * this.scale * t.worldmap_tile.x,
                y: P * this.scale * t.worldmap_tile.y - 90
            }
        }
        partyMemberEnteredOverworld(e) {
            var t;
            if (!(this.openPoi && this.placeIsArea(this.openPoi)) && e.member.uuid != this.user.uuid && (e.member.uuid in this.populations.party.nodes ? (e.previousPlace !== void 0 && this.populations.party.nodes[e.member.uuid].cancelTownAnimation(), this.partyMemberMetadataChanged(e), e.previousPlace === void 0 && this.populations.party.nodes[e.member.uuid].setPath([e.member.position])) : (console.log("adding member to party", e.member.username), this.populations.party.add({
                    name: e.member.username,
                    sprite: e.member.sprite,
                    uuid: e.member.uuid,
                    location: [e.member.position.y, e.member.position.x]
                }, e.member.follower)), e.previousPlace !== void 0)) {
                const s = this.populations.party.nodes[e.member.uuid];
                s.moveTo(e.member.position), (t = s.follower) == null || t.moveTo({
                    x: e.member.position.x,
                    y: e.member.position.y - 1
                });
                const i = this.partyTownMarker(e.previousPlace);
                i && s.flyToTown(i)
            }
        }
        partyMemberMetadataChanged(e) {
            const t = this.populations.party.nodes[e.member.uuid];
            t && (t.entity.sprite != e.member.sprite && (t.setSprite(e.member.sprite), t.entity.sprite = e.member.sprite), t.setFollower(e.member.follower))
        }
        partyMemberLeftOverworld(e) {
            if (console.log("PM LEFT OVW", e, this.currentlyInPlace), this.openPoi && this.placeIsArea(this.openPoi)) return;
            const t = this.populations.party,
                s = t.nodes[e.member.uuid],
                i = e.previousPlace !== void 0 ? this.partyTownMarker(e.member.placeUuid) : null;
            s && i ? s.flyToTown(i, () => {
                t.nodes[e.member.uuid] == s && t.remove(e.member.uuid)
            }) : t.remove(e.member.uuid)
        }
        partyMemberMoved(e) {
            e.member.uuid in this.populations.party.nodes && (this.populations.party.nodes[e.member.uuid].setPath([e.member.position]), this.dirtyKey = Math.random())
        }
        populate(e = void 0) {
            j.location && Z(sn, {
                x: j.location.x,
                y: j.location.y,
                steps: this.stepBuffer,
                t: F.time
            }).then(t => {
                var n;
                if (!t.data.success) return;
                F.weather = t.data.weather, this.populations.monsters.update(t.data.monsters), this.populations.bosses.update(t.data.bosses), this.populations.raids.update(t.data.raids), this.populations.chests.update(t.data.chests), this.populations.npcs.update(t.data.npcs), this.populations.ephemeral.update(t.data.ephemeral), this.populations.huntingSites.update(t.data.hunting_sites ?? {});
                const s = Object.values(W.questgivers).map(r => r.quest_uuid),
                    i = Object.entries(t.data.areagivers ?? []).filter(([r, l]) => s.includes(l.data.quest_uuid));
                this.populations.areaGivers.update(Object.fromEntries(i));
                for (const [r, l] of i) {
                    const c = this.populations.areaGivers.nodes[r];
                    if (!c) {
                        console.log("CANT adding area giver", c, r, l);
                        continue
                    }
                    const g = document.createElement("img");
                    g.classList.add("sprite", "sprite-24", "disc-scroll-icon", "shimmer"), g.src = nn + "img/icons/discovery_quest_icon.png", (n = c.element) == null || n.appendChild(g)
                }
                this.populations.areaGiverChests.update(t.data.areagiver_chests), this.populations.adventurers.update(t.data.adventurers), this.populations.memories.update(t.data.memories), t.data.updates.exp && (this.user.experience += t.data.updates.exp), t.data.updates.hp && (this.user.current_hp += t.data.updates.hp), t.data.updates.mana && (this.user.current_mana += t.data.updates.mana), t.data.updates.steps && (this.stepBuffer = Be.clamp(this.stepBuffer - t.data.updates.steps, 0)), this.riftbreaks = t.data.riftbreaks, this.riftbreaks.length > 0 && this.populations.interactables.update(this.riftbreaks[0].interactables), on.value = t.data.compass;
                //GIGA: Add chests/npcs/raids/memories to left side
                //GIGA: Clear the old entries once; clearing per kind left only the last kind (chests vanished)
                //GIGA: No player bar (scene switching, e.g. into a dungeon): skip the list. Throwing here
                //GIGA: also skipped refreshMobBar and the populate callback below.
                const gigaLeftBar = document.getElementsByClassName('playerbar-top-left')[0];
                [...(gigaLeftBar || {
                    children: []
                }).children].forEach(ele => {
                    if (ele.getAttribute('giga')) ele.remove();
                });;
                gigaLeftBar && ['chests', 'npcs', 'raids', 'memories'].forEach(kind => {
                    const dataset = t.data[kind];
                    if (dataset == null) return;
                    for (const key in dataset) {
                        if (!dataset.hasOwnProperty(key)) continue;
                        if (document.getElementById(key) != null) continue;
                        const value = dataset[key];
                        const div = document.createElement('div');
                        div.classList.add('playerbar-activity');
                        div.setAttribute('id', key);
                        div.setAttribute('giga', true);
                        const img = document.createElement('img');
                        img.src = value.sprite;
                        const text = document.createElement('div');
                        text.innerHTML = kind == 'memories' ? 'Memory' : (value.name || kind);
                        text.style.fontWeight = 'bold';
                        text.style.color = {
                            chests: 'white',
                            npcs: 'aqua',
                            raids: 'darkorange',
                            memories: 'chartreuse'
                        } [kind];
                        text.classList.add('playerbar-activity-name');
                        div.appendChild(img);
                        div.appendChild(text);
                        div.addEventListener('click', () => {
                            const ele2 = document.querySelector(`div[uuid='${value.uuid}']`);
                            ele2 && ele2.getElementsByClassName('world-map-marker-bounds')[0].click();
                        });
                        gigaLeftBar.appendChild(div);
                    }
                });
                this.refreshMobBar();
                e == null || e()
            })
        }
        //GIGA: Apply changed filters to the current map without moving or querying the server.
        refreshMobBar() {
            const rightBar = document.getElementById('giga-right-bar');
            if (rightBar) rightBar.replaceChildren();
            if (window.hideMobs || !this.populations) return;
            const {
                monsters,
                bosses
            } = this.populations;
            if (!monsters || !bosses) return;
            const topLeft = document.getElementsByClassName('playerbar-top-left')[0];
            const level = window.currentUser ? window.currentUser.level : null;
            for (const population of [monsters, bosses]) {
                Object.entries(population.nodes).forEach(([key, node]) => {
                    if (node.removed) return;
                    const value = node.entity;
                    const timeNow = Date.now();
                    let ignore = false;
                    (window.battleToIgnore || []).forEach((mob, index) => {
                        if (mob.uuid == key && window.autoExit) {
                            if (timeNow - mob.timestamp > 3600000) window.battleToIgnore.splice(index, 1);
                            else ignore = true;
                        }
                    });
                    const forceSkip = (window.blackMobList || []).includes(value.name);
                    const forceAdd = (window.codexMobList || []).includes(value.name);
                    if (forceSkip) return;
                    if (forceAdd) {
                        window.shouldPartyBattle = true;
                        window.partyBattleMob = key;
                        if (topLeft && document.getElementById(key) == null) {
                            const codexDiv = document.createElement('div');
                            codexDiv.classList.add('playerbar-activity');
                            codexDiv.setAttribute('id', key);
                            codexDiv.setAttribute('giga', true);
                            const codexImg = document.createElement('img');
                            codexImg.src = value.sprite;
                            const codexText = document.createElement('div');
                            codexText.innerHTML = `${value.name} lv${value.level}`;
                            codexText.style.fontWeight = 'bold';
                            codexText.style.color = 'chartreuse';
                            codexText.classList.add('playerbar-activity-name');
                            codexDiv.appendChild(codexImg);
                            codexDiv.appendChild(codexText);
                            codexDiv.addEventListener('click', () => {
                                //GIGA: Fight the codex mob (the server still wants the hero next to it)
                                if (value.battlespec) Ks({
                                    type: value.battlespec,
                                    uuid: value.uuid
                                }, () => {}, () => {});
                            });
                            topLeft.appendChild(codexDiv);
                        }
                    }
                    if ((ignore && !forceAdd) || rightBar == null) return;
                    if (!forceAdd && (window.mobsToIgnore || []).includes(value.name)) return;
                    const isMob = (value.battlespec || '').includes("monster");
                    const isBoss = (value.battlespec || '').includes("boss");
                    let allowed = false;
                    if ((isMob && window.onlyQuest != 1) || (isMob && value.is_quest && window.onlyQuest == 1)) allowed = true;
                    if (isBoss && window.onlyBosses < 2) allowed = true;
                    if (level != null) {
                        //GIGA: XP Region's deeper waves lower this floor 20 levels at a time when
                        //GIGA: every region is cleared (gigaMinBelowNow); otherwise Show Below Level
                        const gigaBelow = typeof window.gigaMinBelowNow === 'function' ? window.gigaMinBelowNow() : parseInt(window.minBelow);
                        if (window.minBelow != 0 && value.level < level - gigaBelow) allowed = false;
                        if (window.maxAbove != 0 && value.level > level + parseInt(window.maxAbove)) allowed = false;
                    }
                    if (window.onlyBosses == 3 && isBoss) allowed = true;
                    if (!isBoss && window.onlyQuest == 3 && value.is_quest) allowed = true;
                    if (window.onlyBosses == 2 && isBoss) allowed = false;
                    if (!isBoss && window.onlyQuest == 2 && value.is_quest) allowed = false;
                    if (!isBoss && window.onlyBosses == 1) allowed = false;
                    if (value.is_berserk && window.ignoreBerserk) allowed = false;
                    if (!allowed && !forceAdd) return;
                    const div = document.createElement('div');
                    div.classList.add('playerbar-activity');
                    div.setAttribute('id', key);
                    div.setAttribute('giga', true);
                    div.setAttribute('isMob', true);
                    div.setAttribute('data-name', value.name || 'Monster');
                    div.setAttribute('data-level', value.level || '');
                    //GIGA: Store distance from the player (tiles) so auto-battle can pick the nearest mob
                    try {
                        if (value.location && j.location) {
                            var gdx = value.location[1] - j.location.x,
                                gdy = value.location[0] - j.location.y;
                            div.setAttribute('data-dist', Math.round(Math.sqrt(gdx * gdx + gdy * gdy)));
                        }
                    } catch (gigaDistErr) {}
                    const img = document.createElement('img');
                    img.src = value.sprite;
                    const text = document.createElement('div');
                    text.innerHTML = `${value.name || 'Monster'} lv${value.level || ''}`;
                    text.style.fontWeight = 'bold';
                    text.style.color = 'red';
                    text.classList.add('playerbar-activity-name');
                    div.appendChild(img);
                    div.appendChild(text);
                    div.addEventListener('click', () => {
                        //GIGA: Fight the mob (the server still wants the hero next to it; Auto Battle walks there first)
                        if (value.battlespec) Ks({
                            type: value.battlespec,
                            uuid: value.uuid
                        }, () => {}, () => {});
                    });
                    rightBar.appendChild(div);
                });
            }
        }
        getPixelPosFromTouch(e) {
            let t = e;
            e.targetTouches && (t = e.targetTouches[0]);
            let {
                clientX: s,
                clientY: i
            } = t, {
                scrollLeft: n,
                scrollTop: r
            } = this.mapElement;
            return {
                x: s + n,
                y: i + r
            }
        }
        getTileFromTouch(e) {
            const t = this.getPixelPosFromTouch(e);
            return {
                x: Math.floor(t.x / P / this.scale),
                y: Math.floor(t.y / P / this.scale)
            }
        }
        convertTilePosToPixelPos({
            x: e,
            y: t
        }) {
            return {
                x: e * this.scale * P,
                y: t * this.scale * P
            }
        }
        convertPixelPosToTilePos({
            x: e,
            y: t
        }) {
            return {
                x: Math.floor(e / this.scale / P),
                y: Math.floor(t / this.scale / P)
            }
        }
        onTouchStop(e) {
            this.interaction && We.movement == "classic" && !this.interaction.moved && this.mapClicked(e), this.interaction = null
        }
        onTouchStart(e) {
            this.zooming || (this.interaction = {
                timestamp: Date.now(),
                moved: !1,
                ...this.getPixelPosFromTouch(e)
            }, this.inertiabuffer = {
                x: 0,
                y: 0
            }, We.movement == "directional" && setTimeout(() => {
                this.interaction && !this.interaction.moved && (G.play("buzz"), this.mapClicked(e))
            }, 400))
        }
        onTouchMove(e) {
            if (!this.zooming && this.interaction && this.inertiabuffer) {
                const t = this.getPixelPosFromTouch(e);
                this.inertiabuffer.x += this.interaction.x - t.x, this.inertiabuffer.y += this.interaction.y - t.y, (Math.abs(this.inertiabuffer.x) > 0 || Math.abs(this.inertiabuffer.y) > 0) && (this.interaction.moved = !0, this.interaction.timestamp = Date.now(), this.drainInertiaBuffer())
            }
        }
        onZoomOut(e) {
            let t = Be.clamp(this.scale - e, 1.25, 5);
            if (this.populations)
                for (let s of Object.values(this.populations)) s.setScale(t);
            jt.scale = t, e > .001 ? (this.zooming = !0, clearTimeout(this.zoomTimeout), this.zoomTimeout = window.setTimeout(() => this.onZoomOut(e * .85), 15)) : this.zooming = !1
        }
        onZoomIn(e) {
            let t = Be.clamp(this.scale + e, 1, 4);
            if (this.populations)
                for (let s of Object.values(this.populations)) s.setScale(t);
            jt.scale = t, e > .001 ? (this.zooming = !0, clearTimeout(this.zoomTimeout), this.zoomTimeout = window.setTimeout(() => this.onZoomIn(e * .85), 15)) : this.zooming = !1
        }
        onJoystickRelease() {
            this.player && (this.player.wantsToStop = !0), this.removeOffset()
        }
        removeOffset() {
            ne.resetOffset(), this.interaction = null
        }
        onMovementJoystick(e) {
            if (this.player == null) {
                console.error("player is null, cannot move based on joystick");
                return
            }
            e == "stop" ? this.player.walking && (this.player.wantsToStop = !0) : (this.player.wantsToStop = !1, this.player.setDirection(e))
        }
        onCameraJoystick(e) {
            ne.applyOffset({
                x: e.x * 5,
                y: e.y * 5
            })
        }
        drainInertiaBuffer() {
            ne.applyOffset(this.inertiabuffer) && (this.inertiabuffer = {
                x: 0,
                y: 0
            })
        }
        mapClicked(e, t = !1) {
            //GIGA: XP Region: a tap on the map is the player's own move; hold XP Region travel for a while
            window.gigaManualMoveAt = Date.now();
            const s = B.DEBUG && (e.ctrlKey || e.metaKey);
            te.pushIntent("map_clicked");
            let i;
            e.targetTouches ? i = this.getTileFromTouch(e) : i = this.convertPixelPosToTilePos({
                x: e.layerX,
                y: e.layerY
            }), (window.alwaysTeleport || s) ? this.forceLocation(i) : this.setDestination(i, t)
        }
        forceLocation(e) {
            this.player.moveTo(e), this.findPlace(), this.populate()
        }
        onFastTravel(e) {
            this.stopDestination(), this.player.moveTo(e), this.populate(), ne.forceCurrentPositionTo(Ye(e, P * this.scale)), setTimeout(() => {
                R.overviewMapOpen = !1
            }, 100)
        }
        async findPlace() {
            for (const e of Object.values(T))
                if (["town", "poi", "waygate"].includes(e.type) && e.worldmap_tile && se(j.location, e.worldmap_tile) <= vh)
                    if (te.pushIntent("near_town_poi_waygate"), e.type == "town") this.nearestTown = e;
                    else {
                        this.place = e;
                        return
                    } for (const e of Object.values(T))
                if (e.type == "region" && e.bounds) {
                    for (let t of e.bounds)
                        if (j.location.x >= t.left && j.location.x <= t.right && j.location.y >= t.top && j.location.y <= t.bottom) {
                            te.pushIntent("near_region"), this.place = e;
                            return
                        }
                } te.pushIntent("near_nothing"), this.place = null
        }
        setWindowRatio() {
            const e = window.innerHeight,
                t = window.innerWidth;
            e > t ? (this.offsetY = ot((e - this.overlaySize) / 2), this.offsetX = ot((t - this.overlaySize) / 2)) : (this.offsetX = ot((t - this.overlaySize) / 2), this.offsetY = ot((e - this.overlaySize) / 2))
        }
        get stepsDestination() {
            var n;
            let e = js(W.metaHints.map(r => {
                if (r.req_meta_hint.cls_key == "monsters") return r.req_meta_hint
            }).filter(r => r && r.amount.num_acquired < r.amount.num_required).map(r => r.monster_regions));
            const t = e.findIndex(([r, l]) => r === "redmist_warren");
            t != -1 && e.unshift(e.splice(t, 1)[0]);
            let s = null;
            for (const [r, [l, c]] of e)
                if (r != ((n = this.place) == null ? void 0 : n.uuid)) {
                    s = H.create(l, c);
                    break
                } if (s) return s;
            const i = W.metaHints.filter(r => r && r.req_key == "meet_npc" || r.town_hint).map(r => r.town_hint);
            if (i.length > 0) {
                const l = i[0].town_id;
                if (l) {
                    const c = T[l];
                    c != null && c.worldmap_tile && (s = H.create(c.worldmap_tile.x, c.worldmap_tile.y))
                }
            }
            return s
        }
        checkCollisionTile(e) {
            return pt(e) ? !0 : si(e, this.user.tier) ? (this.showMessage(this.$i18n.t("You are not ready to venture forth.")), !0) : !1
        }
        onHuntingSiteCleared(e) {
            var t;
            (t = this.populations.huntingSites) == null || t.remove(e)
        }
        onWorldEntityDefeated(e) {
            var s, i, n, r;
            const t = e.entityId;
            if ((s = this.populations.monsters.nodes[t]) != null && s.entity.is_quest) {
                const l = (i = this.populations.monsters.nodes[t]) == null ? void 0 : i.entity;
                this.signals.send(Ps, {
                    monsterUuid: l.type_id
                })
            }
            //GIGA: Drop the defeated mob from the mob bars so Auto Battle does not pick it again
            document.querySelectorAll('[giga]').forEach(gigaEl => {
                gigaEl.id === t && gigaEl.remove()
            });
            if (this.populations.monsters.remove(t), this.populations.bosses.remove(t), (n = this.populations.bosses.nodes[t]) != null && n.entity.is_quest) {
                const l = (r = this.populations.bosses.nodes[t]) == null ? void 0 : r.entity;
                this.signals.send(Ps, {
                    monsterUuid: l.type_id
                })
            }
            x.monster = null
        }
        onPlayerDefeated() {
            //GIGA: Auto Battle: where the hero fell, to go back there after the move to the last town
            const gigaDefeatSpot = j.location ? {
                x: j.location.x,
                y: j.location.y
            } : null;
            typeof window.gigaNoteDefeat === "function" && window.gigaNoteDefeat(gigaDefeatSpot);
            this.stopDestination();
            let e = "home",
                t = new Date("1995-12-17T03:24:00");
            for (const [s, i] of Object.entries(this.world.towns_last_visited)) {
                let n = new Date(Date.parse(i));
                n > t && (e = s, t = n)
            }
            this.player.moveTo({
                ...T[e].worldmap_tile
            }), this.openPoi = null, this.recenter(), this.populate()
        }
        enterTown() {
            this.nearestTown && this.nearestTown.type == "town" && (this.player.stop(), J.place = this.nearestTown, Qt("town"))
        }
        enterPoi() {
            this.place && this.place.type == "poi" && (this.stopDestination(), this.openPoi = this.place)
        }
        enterWaygate() {
            this.place && this.place.type == "waygate" && this.place.to && (this.stopDestination(), this.shadeOpen = !0, setTimeout(() => {
                this.removeOffset(), this.player.moveTo(T[this.place.to].worldmap_tile), setTimeout(() => {
                    this.shadeOpen = !1
                }, 2e3)
            }, 2e3))
        }
        openSettlement(e) {
            x.settlement = e
        }
        pathfind(e) {
            var l, c;
            if (!this.player) return !1;
            if (e.force) return this.forceLocation(e.destination), !1;
            let t = e.destination,
                s = j.location;
            if (((l = this.player.path) == null ? void 0 : l.length) > 0 && (s = this.player.path[0]), s == null || t == null) return !1;
            if (ys(s, t)) return console.warn("this.location and destination are the same. skipping pathfinding"), this.noisyPoi = (c = this.nearestTown) == null ? void 0 : c.uuid, clearTimeout(this.noisyTimeout), this.noisyTimeout = setTimeout(() => this.noisyPoi = null, 500), !1;
            if (this.checkCollisionTile(t)) return !1;
            e.isAutoPath && (this.autoPathDestination = t);
            let i = ut(),
                [n, r] = je(s, t, i);
            if (!r && n != null) {
                if (n = n.splice(1), e.limit && n.length > e.limit) return !1;
                let g = !1;
                return n.length >= 2 && (g = Qs(s, n[0]).x > 0), e.moved || We.graphics_mode == "default" && n.length >= 2 && this.spawnDustAsMarkerMoves(s, g), this.player.setPath(n), !0
            }
            return !1
        }
        getPath(e, t) {
            let s = ut();
            console.log("get path");
            let [i, n] = je(e, t, s);
            return n ? [] : i
        }
        setDestination(e, t = !1) {
            t || G.play(Te(["step1", "step2", "step3", "step4"])), this.pathfind({
                destination: e
            })
        }
        stopDestination() {
            this.player.setPath([])
        }
        returnToMenu() {
            Vs()
        }
        spawnDustAsMarkerMoves(e, t) {
            if (!this.mapElement) return;
            const s = 16;
            let i = e.x * P * this.scale;
            t && (i += P * this.scale / 2);
            const n = (e.y + 1) * P * this.scale,
                r = document.createElement("img");
            r.src = B.STATIC_URL + "img/dust.png", r.width = s, r.height = s, r.classList.add("dust"), r.style.transform = `translate(${i}px, ${n}px)`;
            let l = P * this.scale * Os(.5, 1.25);
            t && (l *= -1);
            const c = P * this.scale * Os(-.5, .5);
            let g = 360;
            g += Me(-150, 150), t && (g *= -1), this.mapElement.appendChild(r), setTimeout(() => {
                r.style.opacity = "0.5", r.style.transform = `translate(${i+l}px, ${n+c}px) rotate(${g}deg)`, setTimeout(() => {
                    try {
                        this.mapElement.removeChild(r)
                    } catch {}
                }, 1e3)
            }, 50)
        }
        onStoryProvided(e) {
            return this.stepsDestination
        }
        onAreaGiverClick(e) {
            this.openGiver = e;
            const t = W.questgivers[e.uuid];
            if (e.uuid == "discovery-chest") {
                this.showChest = !0;
                return
            }
            if (t == null) {
                this.populations.areaGivers.remove(e.data.quest_uuid), this.showMessage(this.$i18n.t("Quest Completed"));
                return
            }
            this.openConversation = t.conversation
        }
        onAreaGiverChestClick(e) {
            if (e.type != "area_giver_chest") {
                console.log(`type instead: ${e.type}`);
                return
            }
            this.showChest = !0
        }
        onConversationFinish() {
            this.openConversation = null
        }
        onConversationChoiceMade(e) {
            const [t, s, i, n] = e;
            Z(an, {
                action: "choice",
                uuid: i.quest_uuid,
                key: t,
                value: s
            }).then(r => {
                r.data.success && n(r.data), setTimeout(() => {
                    i.quest_uuid == "a653b09c-0fcc-4dd9-a4e2-6ee878addd88" && Fs.perUserPut(this.user, "can-start-tour-equippingring__1", 1)
                }, 2e3), this.signals.send(dt), this.signals.send(rn)
            })
        }
    };
    de([_()], oe.prototype, "user", 2);
    de([U("openConversation")], oe.prototype, "updateRegionIfClosedConversation", 1);
    de([U("place")], oe.prototype, "onPlace", 1);
    de([U("openPoi")], oe.prototype, "onPoi", 1);
    de([U("user.tier")], oe.prototype, "onTier", 1);
    de([U("user.active_items")], oe.prototype, "onActiveItems", 1);
    de([U("user.sprite")], oe.prototype, "onSprite", 1);
    de([U("user.follower", {
        deep: !0
    })], oe.prototype, "onFollowerSprite", 1);
    de([U("user.view_distance")], oe.prototype, "onViewDistance", 1);
    de([U("locationStore.location", {
        deep: !0
    })], oe.prototype, "clearAutoPathDestOnArrival", 1);
    oe = de([K], oe);
    const kh = {
            key: 0,
            class: "world-map-shade"
        },
        $h = {
            class: "area-name"
        },
        Th = ["onClick"],
        Ch = {
            key: 0,
            class: "place-overlay-type-tag"
        },
        Sh = {
            class: "emph"
        },
        Ph = {
            key: 1,
            class: "place-overlay-type-tag"
        },
        Oh = {
            class: "emph"
        },
        Mh = {
            key: 2,
            class: "place-overlay-type-tag"
        },
        Ih = {
            class: "emph"
        },
        Ah = {
            key: 3,
            class: "place-overlay-type-tag"
        },
        Eh = {
            class: "emph"
        },
        _h = {
            class: "decorative"
        },
        Dh = {
            class: "emph"
        },
        Lh = ["onClick"],
        Rh = {
            ref: "populationsContainer"
        };

    function qh(e, t, s, i, n, r) {
        const l = f("top-loader"),
            c = f("daily-provider"),
            g = f("game-context-provider"),
            w = f("tour"),
            v = f("tilemap"),
            E = f("avalon-world-clock"),
            m = f("riftbreak"),
            C = f("compass"),
            L = f("fog-reveal"),
            b = f("sprite"),
            V = f("avalon-playerbar"),
            M = f("joystick"),
            Y = f("gameorbs"),
            Pe = f("memory"),
            be = f("weather-nighttime"),
            ke = f("weather-sun"),
            Ze = f("weather-rain"),
            xe = f("weather-snow"),
            et = f("weather-moon"),
            tt = f("weather-chaos"),
            qe = f("itembag"),
            st = f("shop-router"),
            Oe = f("avalon-character-menu"),
            Ne = f("overview-map"),
            $e = f("npc"),
            Bt = f("adventurer"),
            S = f("raid"),
            yt = f("hunting-site"),
            hi = f("enemy"),
            pi = f("turul"),
            ci = f("dungeon"),
            is = f("tower-preflight"),
            ns = f("monument-preflight"),
            mi = f("settlement"),
            fi = f("signpost"),
            gi = f("world-arena"),
            vi = f("btn"),
            yi = f("card"),
            wi = f("popup-slot"),
            bi = f("conversation"),
            ki = f("story-provider"),
            $i = f("discovery-chest");
        return a(), u("div", null, [e.world ? p("", !0) : (a(), k(l, {
            key: 0,
            delayed: "",
            text: e.$t("Contacting game servers...")
        }, null, 8, ["text"])), e.user ? (a(), k(c, {
            key: 1,
            user: e.user
        }, null, 8, ["user"])) : p("", !0), h(g, {
            user: e.user
        }, null, 8, ["user"]), h(w, {
            id: "heroofaethric",
            english: ""
        }), h(O, {
            name: "slow-fade"
        }, {
            default: y(() => [e.shadeOpen ? (a(), u("div", kh)) : p("", !0)]),
            _: 1
        }), e.world && e.locationStore.location ? (a(), u("div", {
            key: 2,
            class: A(["world-map", {
                unloading: e.viewState.unloading
            }]),
            ref: "worldMap",
            onScroll: t[21] || (t[21] = (...D) => e.onScroll && e.onScroll(...D))
        }, [h(v, {
            ctx: "img/avalon/maptiles/",
            lowResBackground: "img/avalon/map_lowres.png",
            scale: e.scale,
            location: e.locationStore.location,
            onInteractionstop: e.onTouchStop,
            onInteractionstart: e.onTouchStart,
            onInteractionmove: e.onTouchMove,
            onZoomout: e.onZoomOut,
            onZoomin: e.onZoomIn,
            class: A({
                "scene-map-chaos": e.environmentStore.weather === 10,
                "scene-map-crimsonchaos": e.environmentStore.weather === 11
            })
        }, null, 8, ["scale", "location", "onInteractionstop", "onInteractionstart", "onInteractionmove", "onZoomout", "onZoomin", "class"]), e.fogctx ? (a(), k(v, {
            key: 0,
            ctx: e.fogctx,
            scale: e.scale,
            location: e.locationStore.location,
            noninteractable: "",
            animated: ""
        }, null, 8, ["ctx", "scale", "location"])) : p("", !0), h(E, {
            user: e.user
        }, null, 8, ["user"]), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.riftbreak ? (a(), k(m, {
                key: 0,
                user: e.user,
                riftbreak: e.riftbreak,
                onOnClose: t[0] || (t[0] = D => e.riftbreak = null)
            }, null, 8, ["user", "riftbreak"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "slow-fade"
        }, {
            default: y(() => {
                var D, it;
                return [e.place ? (a(), u("div", {
                    class: A(["location-overlay", {
                        "location-overlay-warning": e.place.tier >= 3 && e.place.tier > e.user.tier,
                        "location-overlay-vessel": (it = (D = e.user.vessel) == null ? void 0 : D.config) == null ? void 0 : it.owner
                    }]),
                    key: e.place.uuid
                }, [o("div", $h, d(e.placeName(e.place)), 1), e.riftbreaks.length > 0 ? (a(), u("div", {
                    key: 0,
                    class: "riftbreak-name",
                    style: q({
                        color: e.riftbreaks[0].color
                    }),
                    onClick: t[1] || (t[1] = Ec => e.riftbreak = e.riftbreaks[0])
                }, d(e.riftbreaks[0].name), 5)) : p("", !0)], 2)) : p("", !0)]
            }),
            _: 1
        }), e.showCompass ? (a(), k(C, {
            key: 1,
            size: e.overlaySize,
            offsetX: e.offsetX,
            offsetY: e.offsetY,
            rotation: 0
        }, null, 8, ["size", "offsetX", "offsetY"])) : p("", !0), h(O, {
            name: "big-zoom"
        }, {
            default: y(() => [e.revealing ? (a(), k(L, {
                key: 0,
                tier: e.user.tier,
                onOnFinished: t[2] || (t[2] = D => e.revealing = !1)
            }, null, 8, ["tier"])) : p("", !0)]),
            _: 1
        }), (a(!0), u(I, null, N(e.placeIntents, D => (a(), u(I, {
            key: "overlay" + D.uuid
        }, [D.active ? (a(), u("div", {
            key: 0,
            class: "place-overlay",
            style: q({
                transform: D.translate
            })
        }, [o("div", {
            class: A(["place-overlay-inner", {
                "place-overlay-noisy": D.uuid == e.noisyPoi
            }]),
            onClick: Ce(D.function, ["stop"])
        }, [D.type == "town" ? (a(), u("div", Ch, [h(b, {
            class: "sprite-16 place-overlay-type-sprite",
            src: "img/shops/residence_clip.png"
        }), o("div", Sh, d(e.$t("Town")), 1)])) : D.poiType == "dungeon" ? (a(), u("div", Ph, [h(b, {
            class: "sprite-16 place-overlay-type-sprite",
            src: "img/icons/dungeon.png"
        }), o("div", Oh, d(e.$t("Dungeon")), 1)])) : D.poiType == "arena" ? (a(), u("div", Mh, [h(b, {
            class: "sprite-16 place-overlay-type-sprite",
            src: "img/useables/arena_token.png"
        }), o("div", Ih, d(e.$t("Arena")), 1)])) : D.poiType == "tower" ? (a(), u("div", Ah, [h(b, {
            class: "sprite-16 place-overlay-type-sprite",
            src: "img/useables/tower_key.png"
        }), o("div", Eh, d(e.$t("Tower")), 1)])) : p("", !0), o("div", _h, d(D.name), 1), o("div", Dh, d(D.label), 1), D.overlaidSprite ? (a(), k(b, {
            key: 4,
            class: "sprite-32 place-overlay-sprite",
            src: D.overlaidSprite
        }, null, 8, ["src"])) : p("", !0)], 10, Th), e.gameContextStore.conquerors_version > 0 && D.settlement ? (a(), u("div", {
            class: "settlement-overlay",
            key: "settlement" + D.uuid
        }, [o("div", {
            class: "settlement-indicator",
            onClick: Ce(it => e.openSettlement(D), ["stop"])
        }, null, 8, Lh)])) : p("", !0)], 4)) : p("", !0), D.tier <= e.user.tier + 1 && D.type == "town" ? (a(), u("div", {
            class: "place-heading",
            key: "heading" + D.uuid,
            style: q({
                transform: D.translate
            })
        }, d(D.name), 5)) : p("", !0)], 64))), 128)), (a(!0), u(I, null, N(e.riftbreakOverlays, ([D, it]) => (a(), u("div", {
            class: "riftbreak-overlay",
            key: "riftbreak" + D.uuid,
            style: q({
                transform: it,
                color: D.color
            })
        }, d(D.name), 5))), 128)), o("div", {
            class: A(e.layerStateClasses)
        }, [o("div", Rh, null, 512)], 2), h(v, {
            class: "world-map-overlay",
            ctx: "img/avalon/overlay_maptiles/",
            scale: e.scale,
            location: e.locationStore.location,
            noninteractable: ""
        }, null, 8, ["scale", "location"]), h(V, {
            place: e.place,
            user: e.user,
            ref: "playerBar",
            autoPathDestination: e.autoPathDestination,
            onOnResumeAutoPath: t[3] || (t[3] = D => e.pathfind({
                destination: e.autoPathDestination
            })),
            onClickedMetahint: e.clickedMetaHint
        }, null, 8, ["place", "user", "autoPathDestination", "onClickedMetahint"]), e.viewState.townMapOpen ? p("", !0) : (a(), k(M, {
            key: 2,
            "show-prompt": "",
            onOnMove: e.onMovementJoystick,
            onOnRelease: e.onJoystickRelease
        }, null, 8, ["onOnMove", "onOnRelease"])), h(Y, {
            user: e.user
        }, null, 8, ["user"]), h(O, {
            name: "fade"
        }, {
            default: y(() => [e.targetState.memory ? (a(), k(Pe, {
                key: 0,
                memory: e.targetState.memory,
                user: e.user,
                onOnClose: t[4] || (t[4] = D => e.targetState.memory = null)
            }, null, 8, ["memory", "user"])) : p("", !0)]),
            _: 1
        }), o("div", {
            class: A(["map-overlay", {
                sunny: e.environmentStore.weather == 0,
                rainy: e.environmentStore.weather == 1,
                snowy: e.environmentStore.weather == 2,
                moony: e.environmentStore.weather == 9,
                chaos: e.environmentStore.weather == 10 || e.environmentStore.weather == 11
            }])
        }, null, 2), e.environmentStore.nighttime ? (a(), k(be, {
            key: 3
        })) : p("", !0), e.environmentStore.weather === 0 ? (a(), k(ke, {
            key: 4
        })) : p("", !0), e.environmentStore.weather === 1 ? (a(), k(Ze, {
            key: 5
        })) : p("", !0), e.environmentStore.weather === 2 ? (a(), k(xe, {
            key: 6
        })) : p("", !0), e.environmentStore.weather === 9 ? (a(), k(et, {
            key: 7
        })) : p("", !0), e.environmentStore.weather === 10 || e.environmentStore.weather === 11 ? (a(), k(tt, {
            key: 8
        })) : p("", !0), h(qe, {
            user: e.user
        }, null, 8, ["user"]), h(st, {
            user: e.user
        }, null, 8, ["user"]), e.viewState.statusOpen ? (a(), k(Oe, {
            key: 9,
            ref: "menu",
            user: e.user
        }, null, 8, ["user"])) : p("", !0), h(O, {
            name: "fade"
        }, {
            default: y(() => [(a(), k(Si, null, [e.viewState.overviewMapOpen ? (a(), k(Ne, {
                key: 0,
                ref: "overviewMap",
                location: e.locationStore.location,
                world: e.world,
                worldTilePath: e.player ? e.player.path : [],
                pathfinder: e.pathfind,
                user: e.user,
                onOnFastTravel: e.onFastTravel,
                playerPopulation: e.populations ? e.populations.party : null,
                dirtyKey: e.dirtyKey
            }, null, 8, ["location", "world", "worldTilePath", "pathfinder", "user", "onOnFastTravel", "playerPopulation", "dirtyKey"])) : p("", !0)], 1024))]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.npc ? (a(), k($e, {
                key: 0,
                user: e.user,
                npc: e.targetState.npc,
                onOnClose: t[5] || (t[5] = D => e.targetState.npc = null)
            }, null, 8, ["user", "npc"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.adventurer ? (a(), k(Bt, {
                key: 0,
                user: e.user,
                adventurer: e.targetState.adventurer,
                onOnClose: t[6] || (t[6] = D => e.targetState.adventurer = null)
            }, null, 8, ["user", "adventurer"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.raid ? (a(), k(S, {
                key: 0,
                user: e.user,
                raid: e.targetState.raid,
                subtitle: e.place ? e.placeName(e.place) : null,
                onOnClose: t[7] || (t[7] = D => e.targetState.raid = null)
            }, null, 8, ["user", "raid", "subtitle"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.huntingSite ? (a(), k(yt, {
                key: 0,
                site: e.targetState.huntingSite,
                user: e.user,
                onOnClose: t[8] || (t[8] = D => e.targetState.huntingSite = null)
            }, null, 8, ["site", "user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.monster ? (a(), k(hi, {
                key: e.viewState.groupVersion,
                monster: e.targetState.monster,
                user: e.user,
                onOnBattle: e.onBattleIntent,
                onOnClose: t[9] || (t[9] = D => e.targetState.monster = null)
            }, null, 8, ["monster", "user", "onOnBattle"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.user && e.activityStore.session && e.activityStore.session.turul ? (a(), k(pi, {
                key: 0,
                onOnClose: t[10] || (t[10] = D => e.activityStore.session = null),
                user: e.user
            }, null, 8, ["user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.openPoi && (e.openPoi.poi_type == "dungeon" || e.openPoi.poi_type == "deep_dungeon") ? (a(), k(ci, {
                key: 0,
                scope: e.openPoi.uuid,
                user: e.user,
                onOnClose: t[11] || (t[11] = D => e.openPoi = null),
                name: e.openPoi.name,
                dungeon_info: e.openPoi.dungeon_info
            }, null, 8, ["scope", "user", "name", "dungeon_info"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.openPoi && e.openPoi.poi_type == "tower" ? (a(), k(is, {
                key: 0,
                tower: e.openPoi,
                user: e.user,
                onOnClose: t[12] || (t[12] = D => e.openPoi = null)
            }, null, 8, ["tower", "user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.mapTargetStore.tower ? (a(), k(is, {
                key: 0,
                tower: e.mapTargetStore.tower,
                user: e.user,
                onOnClose: t[13] || (t[13] = D => e.mapTargetStore.tower = null)
            }, null, 8, ["tower", "user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.openPoi && e.openPoi.poi_type == "monument" ? (a(), k(ns, {
                key: 0,
                monument: e.openPoi,
                user: e.user,
                onOnClose: t[14] || (t[14] = D => e.openPoi = null)
            }, null, 8, ["monument", "user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.mapTargetStore.monument ? (a(), k(ns, {
                key: 0,
                monument: e.mapTargetStore.monument,
                user: e.user,
                onOnClose: t[15] || (t[15] = D => e.mapTargetStore.monument = null)
            }, null, 8, ["monument", "user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.targetState.settlement ? (a(), k(mi, {
                key: 0,
                settlement: e.targetState.settlement,
                user: e.user,
                onOnClose: t[16] || (t[16] = D => e.targetState.settlement = null)
            }, null, 8, ["settlement", "user"])) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.openPoi && e.openPoi.poi_type == "signpost" ? (a(), k(fi, {
                key: 0,
                onOnClose: t[17] || (t[17] = D => e.openPoi = null)
            }, {
                content: y(() => [$(d(e.openPoi.description), 1)]),
                _: 1
            })) : p("", !0)]),
            _: 1
        }), h(O, {
            name: "scene-fade"
        }, {
            default: y(() => [e.openPoi && e.openPoi.poi_type == "arena" ? (a(), k(gi, {
                key: 0,
                place: e.openPoi,
                user: e.user,
                onOnClose: t[18] || (t[18] = D => e.openPoi = null)
            }, null, 8, ["place", "user"])) : p("", !0)]),
            _: 1
        }), h(wi, {
            "popup-key": "waygate",
            kind: "progression",
            active: !!e.unlockedWaygate
        }, {
            default: y(() => [e.unlockedWaygate ? (a(), k(yi, {
                key: 0,
                onOnClose: t[20] || (t[20] = D => e.unlockedWaygate = null),
                "delayed-buttons": !0
            }, {
                content: y(() => [o("div", null, d(e.unlockedWaygate.name), 1), o("h3", null, d(e.$t("Waygate Found")), 1), o("div", null, [h(b, {
                    className: "orna-card-sprite power",
                    src: "img/avalon/icons/waygate.png"
                })]), o("article", null, d(e.$t("You can now freely return to this place from your world map.")), 1)]),
                buttons: y(() => [h(vi, {
                    onOnClick: t[19] || (t[19] = D => e.unlockedWaygate = null),
                    "is-primary": "",
                    "is-large": ""
                }, {
                    default: y(() => [$(d(e.$t("Continue")), 1)]),
                    _: 1
                })]),
                _: 1
            })) : p("", !0)]),
            _: 1
        }, 8, ["active"]), e.openConversation ? (a(), k(bi, {
            key: 10,
            tree: e.openConversation,
            speaker: {
                name: e.openGiver.name,
                sprite: e.openGiver.sprite,
                conversation: null,
                uuid: e.openGiver.uuid,
                quest_uuid: e.openGiver.data.quest_uuid
            },
            user: e.user,
            onOnFinish: e.onConversationFinish,
            onOnChoice: e.onConversationChoiceMade
        }, null, 8, ["tree", "speaker", "user", "onOnFinish", "onOnChoice"])) : p("", !0), h(ki, {
            user: e.user,
            onOnProvided: e.onStoryProvided
        }, null, 8, ["user", "onOnProvided"])], 34)) : p("", !0), t[23] || (t[23] = o("div", {
            id: "tower-minigames-elm-node"
        }, null, -1)), e.showChest ? (a(), k($i, {
            key: 3,
            onOnClaimChest: e.populate,
            onOnClose: t[22] || (t[22] = D => e.showChest = !1),
            user: e.user
        }, null, 8, ["onOnClaimChest", "user"])) : p("", !0)])
    }
    const Nh = Q(oe, [
        ["render", qh]
    ]);
    var Hh = Object.defineProperty,
        Bh = Object.getOwnPropertyDescriptor,
        ss = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Bh(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && Hh(t, s, n), n
        };
    const Wh = B.STATIC_URL;
    let ft = class extends X {
        constructor() {
            super(...arguments), this.lobbyId = null, this.loading = !1, this.arenaState = null, this.openTab = "spar", this.equipmentOpen = !1, this.arenaBattleLoading = !1, this.ascensionDisabled = !1, this.battleIcon = Wh + "img/icons/battle.png"
        }
        get tokens() {
            return zs.counts[Ms] || 0
        }
        get canArenaBattle() {
            return !this.user.flagged && this.user.level >= 10
        }
        get showEquipmentWarning() {
            if (this.user.loadouts && this.user.loadouts.pvp && this.user.loadouts.pvp.enabled_for_equipment) {
                let t = this.user.loadouts.pvp;
                return !t.head || !t.torso || !t.legs || !t.weapon
            }
            return !1
        }
        get showSkillsWarning() {
            var t;
            return this.user.loadouts && this.user.loadouts.pvp && this.user.loadouts.pvp.enabled_for_spells ? ((t = this.user.spell_loadouts.pvp) == null ? void 0 : t.filter(s => s).length) == 0 : !1
        }
        mounted() {
            this.loading = !0, this.loadArenaState(), G.play("arena")
        }
        loadArenaState() {
            this.arenaState = null, this.loading = !0, Z(ln).then(t => {
                this.loading = !1, t.data.success && (this.arenaState = t.data.result)
            })
        }
        startLobby() {
            Ot.requestLobby({
                type: "arena"
            }, t => {
                this.lobbyId = t
            })
        }
        startArenaBattle() {
            this.arenaBattleLoading = !0, Ot.requestBattle({
                type: "spar",
                ranked: !1,
                params: {
                    ascension_disabled: this.ascensionDisabled
                }
            }, (t, s) => {
                t ? (un(s, () => {
                    es.battle = null, this.loadArenaState()
                }), this.arenaBattleLoading = !1, this.loadArenaState(), dn.consume(this, Ms, 1)) : this.arenaBattleLoading = !1
            }, () => {
                this.arenaBattleLoading = !1
            })
        }
    };
    ss([_()], ft.prototype, "user", 2);
    ss([_()], ft.prototype, "place", 2);
    ft = ss([K({
        emits: ["on-close"]
    })], ft);
    const Uh = {
            class: "preflight"
        },
        jh = {
            class: "preflight-top-meta"
        },
        Fh = {
            class: "with-sprite"
        },
        zh = {
            key: 0,
            class: "preflight-details"
        },
        Vh = {
            class: "preflight-icon"
        },
        Yh = {
            class: "preflight-inner"
        },
        Gh = {
            class: "emph"
        },
        Xh = {
            class: "decorative"
        },
        Kh = {
            class: "preflight-info"
        },
        Qh = {
            key: 0,
            class: "preflight-info errors"
        },
        Jh = {
            key: 1,
            class: "preflight-info errors"
        },
        Zh = {
            class: "preflight-info emph"
        },
        xh = {
            class: "preflight-actions"
        },
        ep = {
            class: "buttons-flex"
        },
        tp = {
            class: "form wrap"
        },
        sp = {
            class: "form-row"
        },
        ip = {
            class: "checkbox"
        },
        np = {
            class: "desc"
        },
        op = {
            class: "help"
        };

    function ap(e, t, s, i, n, r) {
        const l = f("preflight-shade"),
            c = f("sprite"),
            g = f("quick-buy"),
            w = f("orna-footer"),
            v = f("quick-equip"),
            E = f("currencies"),
            m = f("hold-btn");
        return a(), u("div", Uh, [h(l, {
            scene: "arena"
        }), o("div", jh, [o("div", Fh, [h(c, {
            src: "img/useables/arena_token.png"
        }), $(d(e.tokens), 1)])]), h(g, {
            icon: "img/useables/arena_token.png",
            label: "+25",
            "sku-id": "tokens",
            user: e.user
        }, null, 8, ["user"]), h(w, {
            onOnClick: t[1] || (t[1] = C => e.$emit("on-close"))
        }, {
            right: y(() => [o("div", {
                class: "orna-footer-button grid",
                onClick: t[0] || (t[0] = C => e.equipmentOpen = !0)
            })]),
            _: 1
        }), h(O, {
            name: "quick-fade"
        }, {
            default: y(() => [e.equipmentOpen ? (a(), k(v, {
                key: 0,
                user: e.user,
                loadout: "pvp",
                onOnClose: t[2] || (t[2] = C => e.equipmentOpen = !1)
            }, null, 8, ["user"])) : p("", !0)]),
            _: 1
        }), !e.loading && e.arenaState ? (a(), u("div", zh, [o("div", Vh, [h(c, {
            src: "img/icons/battle.png"
        })]), o("div", Yh, [o("div", Gh, d(e.$t("Training Arena")), 1), o("h3", Xh, d(e.place.name), 1), o("div", Kh, d(e.$t("Practice combat, collect souls, earn gold, and find unique items by sparring with AI controlled characters in this practice arena.")), 1), e.showEquipmentWarning ? (a(), u("div", Qh, d(e.$t("Warning:")) + " " + d(e.$t("Your PvP equipment loadout appears to be missing a weapon or armor.")), 1)) : p("", !0), e.showSkillsWarning ? (a(), u("div", Jh, d(e.$t("Warning:")) + " " + d(e.$t("Your PvP equipment loadout appears to be missing skills or spells.")), 1)) : p("", !0), o("div", Zh, d(e.$t("Opponents available:")) + " " + d(e.arenaState.available), 1)])])) : p("", !0), o("div", xh, [t[6] || (t[6] = o("hr", null, null, -1)), h(E, {
            tokens: 1,
            label: e.$t("Costs:")
        }, null, 8, ["label"]), o("div", ep, [h(m, {
            disabled: e.arenaBattleLoading || !e.arenaState || e.tokens == 0 || e.arenaState.available == 0 || !e.canArenaBattle,
            "is-primary": "",
            "is-block": "",
            "is-large": "",
            onOnFinish: e.startArenaBattle
        }, {
            default: y(() => [$(d(e.$t("Hold to Spar")), 1)]),
            _: 1
        }, 8, ["disabled", "onOnFinish"])]), e.user.tier >= 10 ? (a(), u(I, {
            key: 0
        }, [t[5] || (t[5] = o("hr", null, null, -1)), o("div", tp, [o("div", sp, [o("label", ip, [ae(o("input", {
            "onUpdate:modelValue": t[3] || (t[3] = C => e.ascensionDisabled = C),
            value: "default",
            type: "checkbox"
        }, null, 512), [
            [Ws, e.ascensionDisabled]
        ]), $(d(e.$t("Disable Ascension Levels")), 1), t[4] || (t[4] = o("span", {
            class: "indicator"
        }, null, -1)), o("div", np, d(e.$t("Disable Ascension Levels for both your party and all opponents.")), 1)])])])], 64)) : p("", !0), t[7] || (t[7] = o("hr", null, null, -1)), o("div", op, d(e.$t("In this arena, you will be matched against AI controlled players that are at similar level in the game as yourself. If you find them to be challenging, you may need to upgrade your equipment.")), 1)])])
    }
    const rp = Q(ft, [
        ["render", ap]
    ]);
    var lp = Object.defineProperty,
        up = Object.getOwnPropertyDescriptor,
        Nt = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? up(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && lp(t, s, n), n
        };
    let Qe = class extends X {
        constructor() {
            super(...arguments), this.loading = !1, this.mapbox = null, this.tile = null, this.REALM = B.REALM, this.STATIC_URL = B.STATIC_URL, this.width = null, this.height = null, this.src = null, this.placeStore = J, this.lastTouchedPos = null, this.lastTouchResult = null
        }
        mounted() {
            this.initialize()
        }
        initialize() {
            const t = this.$refs.townBuildMap;
            me.get(J.place.map, (s, i) => {
                this.width = i.width, this.height = i.height, this.src = s, setTimeout(() => {
                    t.scrollTo(ne.currentPos.x / 4 + 50, ne.currentPos.y / 4 + 250)
                }, 100)
            })
        }
        getBuildingPosition(t) {
            return {
                top: t.y * 16 + "px",
                left: t.x * 16 + "px"
            }
        }
        attemptPlacingBuilding(t) {
            const s = this.setTile(t);
            this.lastTouchedPos = this.calcTouchInsideViewport(t), this.lastTouchResult = s, s === "success" ? console.log("success") : console.log("failure", s)
        }
        calcTouchInsideTilemap(t) {
            var r;
            let s, i;
            if ((r = t.targetTouches) != null && r.length) {
                var n = t.target.getBoundingClientRect();
                s = event.targetTouches[0].clientX - n.x, i = event.targetTouches[0].clientY - n.y
            } else t instanceof MouseEvent && (s = t.offsetX, i = t.offsetY);
            return H.create(s, i)
        }
        calcTouchInsideViewport(t) {
            var n;
            let s, i;
            return (n = t.targetTouches) != null && n.length ? (s = event.targetTouches[0].clientX, i = event.targetTouches[0].clientY) : t instanceof MouseEvent && (s = t.clientX, i = t.clientY), H.create(s, i)
        }
        canPlaceBuilding(t) {
            return this.tile != null
        }
        isValidOffsetPlacement(t, s) {
            if (!this.tile) return !1;
            const i = H.create(t, s),
                n = ht(this.tile, {
                    x: 4,
                    y: 4
                }),
                r = H.create(n).add(i);
            return this.validateTilePlacement(r) === "success"
        }
        validateTilePlacement(t) {
            for (let i = -1; i <= 1; i++)
                for (let n = -1; n <= 1; n++) {
                    const r = H.create(i, n),
                        l = t.add(r),
                        c = ni(l.x, l.y, this.width / P);
                    if (J.place.collision_set.has(c)) return "naturals_collision"
                }
            if (this.playerTilePos && se(t, this.playerTilePos) < 4) return "too_close_to_player";
            if (se(t, J.place.entrance_tile) < 6) return "too_close_to_entrance";
            for (let i of Object.values(J.place.shops))
                if (i.uuid != "home:house" && se(t, i.doorway) < 4) return "too_close_to_shop";
            for (let i of Object.values(J.buildings))
                if (se(t, i.doorway) <= 5) return "too_close_to_building";
            return "success"
        }
        setTile(t) {
            t.stopPropagation(), t.preventDefault();
            const i = this.calcTouchInsideTilemap(t).map(l => Math.floor(l / 16)),
                n = this.validateTilePlacement(i);
            if (n != "success") return n;
            const r = ht(i, {
                x: -4,
                y: -4
            });
            return this.tile = r, "success"
        }
        moveTile(t, s) {
            if (!this.tile) return;
            const i = H.create(t, s),
                n = H.create(this.tile).add(i),
                r = ht(n, {
                    x: 4,
                    y: 4
                }),
                l = this.validateTilePlacement(H.create(r));
            if (l != "success") return l;
            this.tile = n
        }
        save() {
            this.$emit("on-location", this.tile)
        }
    };
    Nt([_()], Qe.prototype, "shop", 2);
    Nt([_()], Qe.prototype, "user", 2);
    Nt([_()], Qe.prototype, "playerTilePos", 2);
    Qe = Nt([K({
        emits: ["on-close"]
    })], Qe);
    const dp = {
            class: "orna-modal"
        },
        hp = {
            class: "town-build-map",
            ref: "townBuildMap"
        },
        pp = ["src", "width", "height"],
        cp = ["src"],
        mp = ["src"],
        fp = {
            class: "conversation-window"
        },
        gp = {
            key: 0,
            class: "fullscreen-dpad"
        },
        vp = {
            class: "conversation-window-buttons"
        };

    function yp(e, t, s, i, n, r) {
        const l = f("building-place-feedback");
        return a(), u("div", dp, [o("div", hp, [e.src ? (a(), u("img", {
            key: 0,
            class: "town-build-map-underlay",
            src: e.src,
            width: e.width,
            height: e.height,
            onClick: t[0] || (t[0] = (...c) => e.attemptPlacingBuilding && e.attemptPlacingBuilding(...c)),
            onTouchmove: t[1] || (t[1] = c => e.tile ? e.setTile : void 0)
        }, null, 40, pp)) : p("", !0), e.tile ? (a(), u("img", {
            key: 1,
            class: "town-build-map-sprite-preview",
            src: e.STATIC_URL + e.shop.sprite,
            style: q(e.getBuildingPosition(e.tile))
        }, null, 12, cp)) : p("", !0), (a(!0), u(I, null, N(e.placeStore.buildings, c => (a(), u("img", {
            class: "town-build-map-sprite-existing",
            src: e.STATIC_URL + c.sprite,
            style: q(e.getBuildingPosition(c.tile))
        }, null, 12, mp))), 256))], 512), e.lastTouchedPos != null && e.lastTouchResult ? (a(), k(l, {
            key: 0,
            touchPos: e.lastTouchedPos,
            result: e.lastTouchResult
        }, null, 8, ["touchPos", "result"])) : p("", !0), o("div", fp, [e.tile ? (a(), u("div", gp, [o("div", {
            class: A(["fullscreen-dpad-button fullscreen-dpad-button-left", {
                faded: !e.isValidOffsetPlacement(-1, 0)
            }]),
            onClick: t[2] || (t[2] = c => e.moveTile(-1, 0))
        }, null, 2), o("div", {
            class: A(["fullscreen-dpad-button fullscreen-dpad-button-up", {
                faded: !e.isValidOffsetPlacement(0, -1)
            }]),
            onClick: t[3] || (t[3] = c => e.moveTile(0, -1))
        }, null, 2), o("div", {
            class: A(["fullscreen-dpad-button fullscreen-dpad-button-right", {
                faded: !e.isValidOffsetPlacement(1, 0)
            }]),
            onClick: t[4] || (t[4] = c => e.moveTile(1, 0))
        }, null, 2), o("div", {
            class: A(["fullscreen-dpad-button fullscreen-dpad-button-down", {
                faded: !e.isValidOffsetPlacement(0, 1)
            }]),
            onClick: t[5] || (t[5] = c => e.moveTile(0, 1))
        }, null, 2)])) : p("", !0), o("div", null, d(e.$t("Where should it go? Tap the map to place this building.")), 1), o("div", vp, [e.tile ? (a(), u("div", {
            key: 1,
            class: "conversation-window-button",
            onClick: t[7] || (t[7] = c => e.tile = null)
        }, d(e.$t("Move Map")), 1)) : (a(), u("div", {
            key: 0,
            class: "conversation-window-button",
            onClick: t[6] || (t[6] = c => e.$emit("on-close"))
        }, d(e.$t("Cancel Build")), 1)), o("div", {
            class: A(["conversation-window-button", {
                "conversation-window-button-disabled": !e.tile || e.loading
            }]),
            onClick: t[8] || (t[8] = (...c) => e.save && e.save(...c))
        }, d(e.$t("Continue")), 3)])])])
    }
    const wp = Q(Qe, [
        ["render", yp]
    ]);
    var bp = Object.defineProperty,
        kp = Object.getOwnPropertyDescriptor,
        li = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? kp(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && bp(t, s, n), n
        };
    const $p = "home:house",
        qs = 4,
        Tp = 6,
        Cp = 4,
        Sp = 5,
        Pp = 4,
        Op = 2.5;
    let _t = class extends X {
        constructor() {
            super(...arguments), this.loading = !1, this.mapSrc = null, this.mapWidth = 0, this.mapHeight = 0, this.buildings = [], this.original = {}, this.scale = 1, this.panX = 0, this.panY = 0, this.dragging = null, this.pointers = {}, this.pinchDistance = null
        }
        get moved() {
            return this.buildings.filter(t => {
                const s = this.original[t.uuid];
                return s.x != t.doorway.x || s.y != t.doorway.y
            })
        }
        get hasChanges() {
            return this.moved.length > 0
        }
        get stageStyle() {
            return {
                width: this.mapWidth + "px",
                height: this.mapHeight + "px",
                transform: `translate(${this.panX}px, ${this.panY}px) scale(${this.scale})`
            }
        }
        mounted() {
            me.get(J.place.map, (t, s) => {
                this.mapSrc = t, this.mapWidth = s.width, this.mapHeight = s.height;
                const i = this.playerTilePos ?? J.place.entrance_tile;
                this.centerOn(i.x * P, i.y * P)
            });
            for (const t of J.buildings ?? []) {
                const s = {
                    uuid: t.uuid,
                    src: "",
                    width: 0,
                    height: 0,
                    doorway: {
                        ...t.doorway
                    }
                };
                this.buildings.push(s), this.original[t.uuid] = {
                    ...t.doorway
                }, me.get(t.sprite, (i, n) => {
                    const r = this.buildings.find(l => l.uuid == s.uuid);
                    r.src = i, r.width = n.width, r.height = n.height
                })
            }
        }
        buildingStyle(t) {
            const s = t.doorway.x * P - t.width / 2 + P / 2,
                i = t.doorway.y * P - t.height / 2;
            return {
                left: s + "px",
                top: i + "px",
                width: t.width + "px",
                height: t.height + "px",
                zIndex: Math.round(i + t.height)
            }
        }
        validate(t, s) {
            const i = J.place,
                n = this.mapWidth / P,
                r = this.mapHeight / P;
            if (s.x < 1 || s.y < 1 || s.x >= n - 1 || s.y >= r - 1) return !1;
            for (let l = -1; l <= 1; l++)
                for (let c = -1; c <= 1; c++) {
                    const g = ni(s.x + l, s.y + c, n);
                    if (i.collision_set.has(g)) return !1
                }
            if (se(s, i.entrance_tile) < Tp) return !1;
            for (const l of Object.values(i.shops))
                if (l.uuid != $p && se(s, l.doorway) < Cp) return !1;
            for (const l of this.buildings)
                if (l.uuid != t && se(s, l.doorway) <= Sp) return !1;
            return !(this.playerTilePos && se(s, this.playerTilePos) < Pp)
        }
        toMap(t) {
            const s = this.$refs.viewport.getBoundingClientRect();
            return {
                x: (t.x - s.left - this.panX) / this.scale,
                y: (t.y - s.top - this.panY) / this.scale
            }
        }
        onPointerDown(t) {
            var r;
            this.$refs.viewport.setPointerCapture(t.pointerId);
            const i = {
                    x: t.clientX,
                    y: t.clientY
                },
                n = (r = t.target.dataset) == null ? void 0 : r.uuid;
            if (n && !this.dragging && Object.keys(this.pointers).length == 0) {
                const l = this.buildings.find(g => g.uuid == n),
                    c = this.toMap(i);
                this.dragging = {
                    uuid: n,
                    pointerId: t.pointerId,
                    grab: {
                        x: l.doorway.x * P - c.x,
                        y: l.doorway.y * P - c.y
                    },
                    blocked: !1
                };
                return
            }
            this.dragging || (this.pointers[t.pointerId] = i, this.pinchDistance = null)
        }
        onPointerMove(t) {
            const s = {
                x: t.clientX,
                y: t.clientY
            };
            if (this.dragging) {
                t.pointerId == this.dragging.pointerId && this.dragBuilding(s);
                return
            }
            const i = this.pointers[t.pointerId];
            if (!i) return;
            const n = Object.keys(this.pointers);
            if (n.length == 1) this.panBy(s.x - i.x, s.y - i.y);
            else if (n.length == 2) {
                const r = this.pointers[Number(n.find(w => Number(w) != t.pointerId))],
                    l = Math.hypot(s.x - r.x, s.y - r.y),
                    c = {
                        x: (s.x + r.x) / 2,
                        y: (s.y + r.y) / 2
                    },
                    g = {
                        x: (i.x + r.x) / 2,
                        y: (i.y + r.y) / 2
                    };
                this.pinchDistance && this.zoomAround(c, this.scale * (l / this.pinchDistance)), this.panBy(c.x - g.x, c.y - g.y), this.pinchDistance = l
            }
            this.pointers[t.pointerId] = s
        }
        onPointerUp(t) {
            var s;
            if (((s = this.dragging) == null ? void 0 : s.pointerId) == t.pointerId) {
                this.dragging = null;
                return
            }
            delete this.pointers[t.pointerId], this.pinchDistance = null
        }
        onWheel(t) {
            const s = Math.exp(-t.deltaY * (t.ctrlKey ? .01 : .002));
            this.zoomAround({
                x: t.clientX,
                y: t.clientY
            }, this.scale * s)
        }
        dragBuilding(t) {
            const s = this.buildings.find(r => r.uuid == this.dragging.uuid),
                i = this.toMap(t),
                n = {
                    x: Math.round((i.x + this.dragging.grab.x) / P),
                    y: Math.round((i.y + this.dragging.grab.y) / P)
                };
            if (n.x == s.doorway.x && n.y == s.doorway.y) {
                this.dragging.blocked = !1;
                return
            }
            this.validate(s.uuid, n) ? (s.doorway = n, this.dragging.blocked = !1) : this.dragging.blocked = !0
        }
        getMinScale() {
            const t = this.$refs.viewport;
            return !t || !this.mapWidth ? .5 : Math.min(t.clientWidth / this.mapWidth, t.clientHeight / this.mapHeight, 1)
        }
        zoomAround(t, s) {
            const i = this.toMap(t),
                n = this.$refs.viewport.getBoundingClientRect();
            this.scale = Math.min(Math.max(s, this.getMinScale()), Op), this.panX = t.x - n.left - i.x * this.scale, this.panY = t.y - n.top - i.y * this.scale, this.clampPan()
        }
        panBy(t, s) {
            this.panX += t, this.panY += s, this.clampPan()
        }
        centerOn(t, s) {
            const i = this.$refs.viewport;
            this.panX = i.clientWidth / 2 - t * this.scale, this.panY = i.clientHeight / 2 - s * this.scale, this.clampPan()
        }
        clampPan() {
            const t = this.$refs.viewport,
                s = (i, n, r) => {
                    const l = r * this.scale;
                    return l <= n ? (n - l) / 2 : Math.min(0, Math.max(n - l, i))
                };
            this.panX = s(this.panX, t.clientWidth, this.mapWidth), this.panY = s(this.panY, t.clientHeight, this.mapHeight)
        }
        save() {
            if (!this.hasChanges || this.loading) return;
            const t = {};
            for (const s of this.moved) t[s.uuid] = [s.doorway.x - qs, s.doorway.y - qs];
            this.loading = !0, Z(hn, {
                positions: JSON.stringify(t)
            }).then(s => {
                this.loading = !1, s.data.success && (this.showMessage(this.$i18n.t("Buildings moved")), this.$emit("on-complete"), this.$emit("on-close"))
            })
        }
    };
    li([_()], _t.prototype, "playerTilePos", 2);
    _t = li([K({
        emits: ["on-close", "on-complete"]
    })], _t);
    const Mp = {
            class: "orna-modal"
        },
        Ip = ["src", "width", "height"],
        Ap = ["src", "width", "height"],
        Ep = ["data-uuid"],
        _p = {
            class: "conversation-window"
        },
        Dp = {
            class: "conversation-window-buttons"
        };

    function Lp(e, t, s, i, n, r) {
        return a(), u("div", Mp, [o("div", {
            class: "town-arrange-viewport",
            ref: "viewport",
            onPointerdown: t[0] || (t[0] = (...l) => e.onPointerDown && e.onPointerDown(...l)),
            onPointermove: t[1] || (t[1] = (...l) => e.onPointerMove && e.onPointerMove(...l)),
            onPointerup: t[2] || (t[2] = (...l) => e.onPointerUp && e.onPointerUp(...l)),
            onPointercancel: t[3] || (t[3] = (...l) => e.onPointerUp && e.onPointerUp(...l)),
            onWheel: t[4] || (t[4] = Ce((...l) => e.onWheel && e.onWheel(...l), ["prevent"]))
        }, [e.mapSrc ? (a(), u("div", {
            key: 0,
            class: "town-arrange-stage",
            style: q(e.stageStyle)
        }, [o("img", {
            class: "town-arrange-map",
            src: e.mapSrc,
            width: e.mapWidth,
            height: e.mapHeight,
            draggable: "false"
        }, null, 8, Ip), (a(!0), u(I, null, N(e.buildings, l => (a(), u("div", {
            class: A(["town-arrange-building", {
                "town-arrange-building-blocked": e.dragging && e.dragging.uuid == l.uuid && e.dragging.blocked
            }]),
            key: l.uuid,
            style: q(e.buildingStyle(l))
        }, [o("img", {
            src: l.src,
            width: l.width,
            height: l.height,
            draggable: "false"
        }, null, 8, Ap), o("div", {
            class: "town-arrange-building-handle",
            "data-uuid": l.uuid
        }, null, 8, Ep)], 6))), 128))], 4)) : p("", !0)], 544), o("div", _p, [o("div", null, d(e.$t("Drag your buildings to rearrange your town.")), 1), o("div", Dp, [o("div", {
            class: "conversation-window-button",
            onClick: t[5] || (t[5] = l => e.$emit("on-close"))
        }, d(e.$t("Cancel")), 1), o("div", {
            class: A(["conversation-window-button", {
                "conversation-window-button-disabled": !e.hasChanges || e.loading
            }]),
            onClick: t[6] || (t[6] = (...l) => e.save && e.save(...l))
        }, d(e.$t("Save")), 3)])])])
    }
    const Rp = Q(_t, [
        ["render", Lp]
    ]);
    var qp = Object.defineProperty,
        Np = Object.getOwnPropertyDescriptor,
        Ht = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Np(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && qp(t, s, n), n
        };
    let Je = class extends X {
        constructor() {
            super(...arguments), this.timeoutId = null, this.isActive = !1
        }
        mounted() {
            this.activate()
        }
        activate() {
            this.result != "success" && (this.isActive = !0, clearTimeout(this.timeoutId), this.timeoutId = setTimeout(() => {
                this.isActive = !1
            }, 100))
        }
        onTouchPosChange() {
            this.activate()
        }
        tileStyle() {
            const t = this.touchPos.map(i => Math.floor(i / 16) * 16);
            return {
                top: t.y + "px",
                left: t.x + "px"
            }
        }
    };
    Ht([_()], Je.prototype, "result", 2);
    Ht([_()], Je.prototype, "touchPos", 2);
    Ht([U("touchPos")], Je.prototype, "onTouchPosChange", 1);
    Je = Ht([K], Je);

    function Hp(e, t, s, i, n, r) {
        return a(), u("div", null, [o("div", {
            class: A(["building-place-tile", {
                visible: e.isActive
            }]),
            id: "ASD",
            style: q(e.tileStyle())
        }, null, 6)])
    }
    const Bp = Q(Je, [
        ["render", Hp]
    ]);
    var Wp = Object.defineProperty,
        Up = Object.getOwnPropertyDescriptor,
        Re = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Up(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && Wp(t, s, n), n
        };
    const jp = e => e <= 999 ? ("00" + e).slice(-3) : e.toString();
    let ge = class extends X {
        constructor() {
            super(...arguments), this.isTouchDevice = "ontouchstart" in window, this.lastPinch = null, this.touchManager = null
        }
        get mapSize() {
            return ze * this.scale + "px"
        }
        get tileSize() {
            return _s * this.scale
        }
        get tiles() {
            let e = [],
                t = Math.floor(this.location.y * P * this.scale / this.tileSize),
                s = Math.floor(this.location.x * P * this.scale / this.tileSize);
            const i = Math.ceil(ze * this.scale / this.tileSize),
                n = {
                    x: s,
                    y: t
                };
            for (let r = 0; r < i; ++r)
                for (let l = 0; l < i; ++l)
                    if (se({
                            x: r,
                            y: l
                        }, n) < 2) {
                        let c = jp(l * (ze / _s) + r),
                            g = `${B.STATIC_URL}${this.ctx}${c}.png`;
                        e.push({
                            id: c.toString(),
                            x: r * this.tileSize,
                            y: l * this.tileSize,
                            src: g
                        })
                    } return e
        }
        get backgroundImageStyle() {
            return this.lowResBackground == null ? "" : `url(${B.STATIC_URL+this.lowResBackground}) center center no-repeat`
        }
        mounted() {
            this.onTouchMove = Be.throttle(this.onTouchMove, 10), this.onPinch = Be.throttle(this.onPinch, 50), this.touchManager = new ii
        }
        resetAnimations() {
            this.animated && this.$refs.tilemap.getAnimations({
                subtree: !0
            }).map(e => e.startTime = 0)
        }
        onMouseDown(e) {
            this.isTouchDevice || this.$emit("interactionstart", e)
        }
        onMouseUp(e) {
            this.isTouchDevice || this.$emit("interactionstop", e)
        }
        onMouseMove(e) {
            this.isTouchDevice || this.$emit("interactionmove", e)
        }
        onTouchStop(e) {
            this.lastPinch = null, this.touchManager.onTouchStop(e), this.isTouchDevice && this.queuedEvent && (this.$emit("interactionstop", this.queuedEvent), this.queuedEvent = null)
        }
        onTouchStart(e) {
            this.lastPinch = null, this.touchManager.touchMap(e), this.isTouchDevice && (this.queuedEvent = e, this.$emit("interactionstart", e))
        }
        onTouchMove(e) {
            if (this.isTouchDevice)
                if (e.targetTouches && e.targetTouches.length == 1) this.lastPinch = null, this.$emit("interactionmove", e);
                else {
                    const t = (s, i) => {
                        const n = se(s, i),
                            r = Math.abs(n - this.touchManager.touchDistance);
                        this.onPinch(r)
                    };
                    this.touchManager.dragMap(e, this.scale, t)
                }
        }
        onPinch(e) {
            if (this.lastPinch == null) {
                this.lastPinch = e;
                return
            }
            let t = this.lastPinch - e;
            if (Math.abs(t) < 4) return;
            const s = Math.abs(t) / 100;
            let i = "zoomout";
            t < 0 && (i = "zoomin"), this.$emit(i, s), this.lastPinch = e
        }
        onWheel(e) {
            e.deltaY > 0 ? this.$emit("zoomout", .25) : this.$emit("zoomin", .25)
        }
    };
    Re([_()], ge.prototype, "ctx", 2);
    Re([_({
        default: null
    })], ge.prototype, "lowResBackground", 2);
    Re([_()], ge.prototype, "scale", 2);
    Re([_()], ge.prototype, "location", 2);
    Re([_({
        type: Boolean,
        default: !1
    })], ge.prototype, "noninteractable", 2);
    Re([_({
        type: Boolean,
        default: !1
    })], ge.prototype, "animated", 2);
    ge = Re([K({
        emits: ["interactionstart", "interactionstop", "interactionmove"]
    })], ge);
    const Fp = ["src"];

    function zp(e, t, s, i, n, r) {
        return a(), u("div", {
            class: A(["tilemap", {
                noninteractable: e.noninteractable
            }]),
            ref: "tilemap",
            style: q({
                width: e.mapSize,
                height: e.mapSize,
                background: e.backgroundImageStyle,
                backgroundSize: "contain"
            }),
            onMousedown: t[0] || (t[0] = (...l) => e.onMouseDown && e.onMouseDown(...l)),
            onMouseup: t[1] || (t[1] = (...l) => e.onMouseUp && e.onMouseUp(...l)),
            onMousemove: t[2] || (t[2] = (...l) => e.onMouseMove && e.onMouseMove(...l)),
            onMouseleave: t[3] || (t[3] = (...l) => e.onMouseUp && e.onMouseUp(...l)),
            onTouchstart: t[4] || (t[4] = (...l) => e.onTouchStart && e.onTouchStart(...l)),
            onTouchend: t[5] || (t[5] = (...l) => e.onTouchStop && e.onTouchStop(...l)),
            onTouchmove: t[6] || (t[6] = (...l) => e.onTouchMove && e.onTouchMove(...l)),
            onWheel: t[7] || (t[7] = (...l) => e.onWheel && e.onWheel(...l))
        }, [(a(!0), u(I, null, N(e.tiles, l => (a(), u("img", {
            class: "tile",
            src: l.src,
            key: l.id,
            style: q({
                left: l.x + "px",
                top: l.y + "px",
                width: e.tileSize + "px",
                height: e.tileSize + "px"
            })
        }, null, 12, Fp))), 128))], 38)
    }
    const Vp = Q(ge, [
        ["render", zp]
    ]);
    var Yp = Object.defineProperty,
        Gp = Object.getOwnPropertyDescriptor,
        ui = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Gp(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && Yp(t, s, n), n
        };
    let Dt = class extends X {
        get map() {
            return B.STATIC_URL + "img/avalon/map_lowres.png"
        }
        get currentfog() {
            return this.tier < 10 ? B.STATIC_URL + `img/avalon/fog/${this.tier}/mini.png` : null
        }
        get lastfog() {
            return B.STATIC_URL + `img/avalon/fog/${this.tier-1}/mini.png`
        }
        mounted() {
            setTimeout(() => {
                this.$emit("on-finished")
            }, 8e3)
        }
    };
    ui([_()], Dt.prototype, "tier", 2);
    Dt = ui([K], Dt);
    const Xp = {
            class: "fog-reveal"
        },
        Kp = ["src"],
        Qp = ["src"],
        Jp = ["src"];

    function Zp(e, t, s, i, n, r) {
        return a(), u("div", Xp, [o("img", {
            class: "fog-reveal-map",
            src: e.map
        }, null, 8, Kp), e.lastfog ? (a(), u("img", {
            key: 0,
            class: "fog-reveal-fog",
            src: e.currentfog
        }, null, 8, Qp)) : p("", !0), o("img", {
            class: "fog-reveal-fog fog-revealing",
            src: e.lastfog
        }, null, 8, Jp)])
    }
    const xp = Q(Dt, [
        ["render", Zp]
    ]);
    var ec = Object.defineProperty,
        tc = Object.getOwnPropertyDescriptor,
        we = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? tc(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && ec(t, s, n), n
        };
    const sc = [{
            duration: 1500,
            angle: 10,
            randA: 2301,
            randB: 49297,
            randC: 233280,
            lengthScale: 1
        }, {
            duration: 1900,
            angle: 80,
            randA: 1301,
            randB: 49297,
            randC: 233280,
            lengthScale: .5
        }, {
            duration: 1800,
            angle: 50,
            randA: 1301,
            randB: 49297,
            randC: 233280,
            lengthScale: .75
        }],
        ic = [{
            duration: 900,
            angle: 10,
            randA: 2301,
            randB: 49297,
            randC: 233280,
            lengthScale: .55
        }, {
            duration: 700,
            angle: 40,
            randA: 9301,
            randB: 59297,
            randC: 233280,
            lengthScale: .35
        }, {
            duration: 1200,
            angle: 20,
            randA: 9201,
            randB: 49297,
            randC: 933280,
            lengthScale: .05
        }],
        nc = H.create(0, 0),
        oc = H.create(0, -1),
        ac = H.create(0, 1),
        rc = H.create(-1, 0),
        lc = H.create(1, 0),
        uc = H.create(-1, -1),
        dc = H.create(1, -1),
        hc = H.create(-1, 1),
        pc = H.create(1, 1);

    function cc(e) {
        return Math.floor(255 * .5 * (1 - e)).toString(16).padStart(2, "0")
    }

    function di(e, t) {
        const s = t * Math.PI / 180,
            i = Math.cos(s),
            n = Math.sin(s);
        return H.create(e.x * i - e.y * n, e.x * n + e.y * i)
    }
    const Lt = "#ffd600";

    function mc(e, t, s, i, {
        duration: n,
        lengthScale: r,
        randA: l,
        randB: c,
        randC: g,
        angle: w
    }) {
        const v = t % n / n;
        let E = i.mag() * r * v;
        const m = i.rescale(E),
            C = Math.floor(t / n),
            L = ti(C, n, l, c, g),
            b = di(m, w * L),
            V = s.add(b),
            M = Math.floor(255 * (1 - v)).toString(16).padStart(2, "0");
        e.fillStyle = Lt + M, e.strokeStyle = Lt + M, e.save();
        const Y = 10 * (1 - v);
        e.translate(V.x + Y / 2, V.y + Y / 2), e.rotate(Math.PI / 2 * v * 2.5), e.fillRect(0, 0, Y, Y), e.restore()
    }

    function fc(e, t, s, i, n, r, {
        duration: l,
        lengthScale: c,
        randA: g,
        randB: w,
        randC: v,
        angle: E
    }) {
        e.beginPath();
        const m = l * n,
            C = t % m / m,
            L = r * 2 * C;
        let b = Ee(i.mag() * c * C, L, r * 3);
        const V = i.rescale(b),
            M = Math.floor(t / m),
            Y = ti(M, m, g, w, v),
            Pe = di(V, E * Y),
            be = s.add(Pe),
            ke = cc(C);
        e.fillStyle = Lt + ke, e.strokeStyle = Lt + ke, e.lineWidth = (5 + 4 * Y) * (1 - C), e.moveTo(s.x, s.y), e.lineTo(be.x, be.y), e.closePath(), e.stroke()
    }
    const Ns = 10,
        at = 200;
    let ue = class extends X {
        constructor() {
            super(...arguments), this.shouldRender = !0, this.autoRender = !0, this.isDirty = !0, this.state = {
                stepTiles: []
            }, this.footstepImageLoaded = !1, this.canvas = null, this.lastTick = 0, this.dt = 0, this.totalRuntime = 0
        }
        onPlayerPositionChanged() {
            if (this.isDirty = !0, !this.targetTile) {
                window.DEBUG && console.warn("no target tile, so we are not pathfinding to anything"), this.state.stepTiles = [];
                return
            }
            W.metaHints, this.isDirty = !0;
            const t = ut(),
                [s, i] = je(this.playerTile, this.targetTile, t);
            if (i) {
                console.error("pathfinding ended early");
                return
            }
            this.state.stepTiles = s.map(H.create)
        }
        onMapScrollPosChanged() {
            this.isDirty = !0
        }
        tileToCanvas(t) {
            const s = this.canvas.offsetLeft,
                i = this.canvas.offsetTop,
                n = Js(s, i);
            let r = Pt(Mt(n, this.mapScrollPos), Math.abs);
            r = Ye(r, 1 / P / this.scale);
            let l = Mt(t, r);
            return Ye(l, P * this.scale)
        }
        renderEffectForClosestEnemy(t, s, i) {
            const n = P * this.scale,
                r = i.sub(s);
            t.lineCap = "round";
            const l = s.add(r.rescale(n / 2));
            for (const g of sc) mc(t, this.lastTick, l, r, g);
            const c = 2;
            for (const g of ic) fc(t, this.lastTick, s, r, c, n, g)
        }
        drawSteps(t) {
            const s = [],
                i = this.state.stepTiles;
            for (let g = 0; g < i.length - 1; g++) s.push(Zs(i[g], i[g + 1]));
            const n = Math.floor(this.lastTick / at % Ns);
            let r = this.lastTick % at / at,
                l = this.lastTick % at / at;
            r > .5 && (r = 1 - r), r += .5, t.fillStyle = "blue";
            let c = 0;
            for (const g of i) {
                if (c <= 0 || c != n) {
                    c++;
                    continue
                }
                let w = this.tileToCanvas(g);
                if (t.save(), c > Ns) break;
                const v = Math.min(this.totalRuntime, 2e3) / 2e3;
                t.globalAlpha = r * .7 * Math.min(v, 1);
                let E = s[c] ? xs(s[c]) : 0,
                    m = nc;
                switch (s[c]) {
                    case "up": {
                        m = oc;
                        break
                    }
                    case "down": {
                        m = ac;
                        break
                    }
                    case "left": {
                        m = rc;
                        break
                    }
                    case "right": {
                        m = lc;
                        break
                    }
                    case "up-left": {
                        m = uc;
                        break
                    }
                    case "up-right": {
                        m = dc;
                        break
                    }
                    case "down-left": {
                        m = hc;
                        break
                    }
                    case "down-right": {
                        m = pc;
                        break
                    }
                }
                const C = 16,
                    L = C / 2,
                    b = 1e6 + g.x / g.y,
                    V = ei(b, 1111, 22222, 3333),
                    M = H.create(w.x + V * L, w.y + V * L).add(m.rescale(l * 2));
                if (t.translate(M.x + L, M.y + L), t.rotate(E), n % 2 == 0 && (t.scale(-1, 1), t.translate(C, 0)), this.footstepImageLoaded) try {
                    t.drawImage(this.$refs.footstep, -C, -C)
                } catch (Y) {
                    console.error(Y), t.restore();
                    break
                } else break;
                c++, t.restore()
            }
        }
        _updateCanvas() {
            const t = this.canvas.getContext("2d");
            t.imageSmoothingEnabled = !1, t.clearRect(0, 0, this.canvas.width, this.canvas.height), t.setTransform(1, 0, 0, 1, 0, 0);
            let s = window.screen.availWidth / document.documentElement.clientWidth;
            s = window.devicePixelRatio >= s ? window.devicePixelRatio : s, t.scale(s, s);
            const i = Object.values(this.playerPopulations.nodes)[0],
                n = H.create(i.pixelPosition).scale(1 / P / this.scale);
            this.tileToCanvas(n);
            const l = W.metaHints.map(v => {
                    if (v.req_meta_hint.cls_key == "monsters") return v.req_meta_hint
                }).filter(v => v && v.amount.num_acquired < v.amount.num_required).map(v => v.amount.thing),
                c = Object.values(this.monsterPopulations.nodes).filter(v => l.includes(v.entity.type_id)),
                g = n.map(Math.floor);
            if (c.reduce((v, E) => {
                    const m = pn(g, E.location);
                    return v === null ? {
                        squaredDistance: m,
                        node: E
                    } : m < v.squaredDistance ? {
                        squaredDistance: m,
                        node: E
                    } : v
                }, null) == null) {
                this.drawSteps(t);
                return
            }
        }
        render2(t) {
            this.lastTick === 0 ? (this.lastTick = t, this.dt = 1e3 / 30) : (this.dt = t - this.lastTick, this.lastTick = t), this.totalRuntime += this.dt, !(!this.shouldRender && !this.autoRender) && ((this.isDirty || this.autoRender) && (this._updateCanvas(), this.isDirty = !1), requestAnimationFrame(s => {
                var n;
                const i = (n = Ie == null ? void 0 : Ie.hot) == null ? void 0 : n.status();
                (i == "idle" || i == null) && this.render2(s)
            }))
        }
        mounted() {
            this.canvas = this.$refs.effectsCanvas, console.assert(this.canvas, "effects canvas not found"), console.assert(this.monsterPopulations, "monster populations not found");
            const t = this.$refs.footstep;
            t.onload = () => {
                this.footstepImageLoaded = !0
            };
            const s = window.devicePixelRatio || 1;
            this.canvas.style.width = window.innerWidth + "px", this.canvas.style.height = window.innerHeight + "px", this.canvas.width = window.innerWidth * s, this.canvas.height = window.innerHeight * s, this.shouldRender = !0, this.isDirty = !0, this.onPlayerPositionChanged(), this.render2(0)
        }
        unmounted() {
            this.shouldRender = !1, this.autoRender = !1, this.footstepImageLoaded = !1
        }
    };
    we([_({
        required: !0
    })], ue.prototype, "playerTile", 2);
    we([_({
        required: !1
    })], ue.prototype, "targetTile", 2);
    we([_({
        required: !0
    })], ue.prototype, "mapScrollPos", 2);
    we([_({
        required: !0
    })], ue.prototype, "scale", 2);
    we([_({
        required: !0
    })], ue.prototype, "monsterPopulations", 2);
    we([_({
        required: !0
    })], ue.prototype, "playerPopulations", 2);
    we([U("playerTile")], ue.prototype, "onPlayerPositionChanged", 1);
    we([U("mapScrollPos")], ue.prototype, "onMapScrollPosChanged", 1);
    ue = we([K], ue);
    const gc = {
            class: "effects-canvas"
        },
        vc = {
            id: "effects-canvas",
            ref: "effectsCanvas"
        },
        yc = {
            class: "image-cache",
            style: {
                position: "fixed",
                left: "-1000px",
                top: "-1000px",
                width: "1px",
                height: "1px",
                opacity: "0.01"
            }
        },
        wc = ["src"];

    function bc(e, t, s, i, n, r) {
        return a(), u("div", gc, [o("canvas", vc, null, 512), o("div", yc, [o("img", {
            class: "image-cache-item",
            ref: "footstep",
            src: e.publishUrl("img/icons/steps_outline.png")
        }, null, 8, wc)])])
    }
    const kc = Q(ue, [
        ["render", bc]
    ]);
    var $c = Object.defineProperty,
        Tc = Object.getOwnPropertyDescriptor,
        Se = (e, t, s, i) => {
            for (var n = i > 1 ? void 0 : i ? Tc(t, s) : t, r = e.length - 1, l; r >= 0; r--)(l = e[r]) && (n = (i ? l(t, s, n) : l(n)) || n);
            return i && n && $c(t, s, n), n
        };
    const Hs = 10,
        rt = 200;
    let he = class extends X {
        constructor() {
            super(...arguments), this.shouldRender = !0, this.autoRender = !0, this.isDirty = !0, this.canvas = null, this.lastTick = 0, this.dt = 0, this.totalRuntime = 0, this.isMounted = !1, this.state = {
                tiles: []
            }
        }
        onPlayerPositionChanged() {
            this.isDirty = !0
        }
        onMapScrollPosChanged() {
            this.isDirty = !0
        }
        tileToCanvas(t) {
            const s = this.canvas.offsetLeft,
                i = this.canvas.offsetTop,
                n = Js(s, i);
            let r = Pt(Mt(n, this.mapScrollPos), Math.abs);
            r = Ye(r, 1 / P / 2);
            const l = Mt(t, r);
            return Ye(l, P * 2)
        }
        onPlayerTileChanged() {
            W.metaHints, this.isDirty = !0;
            const [t, s] = je(this.playerTile, this.highlightedTile, this.scene.buildPathConfig());
            if (s) {
                console.error("pathfinding ended early");
                return
            }
            this.state.tiles = t.map(H.create)
        }
        _updateCanvas() {
            const t = this.canvas.getContext("2d");
            t.imageSmoothingEnabled = !1, t.clearRect(0, 0, this.canvas.width, this.canvas.height), t.setTransform(1, 0, 0, 1, 0, 0);
            let s = window.screen.availWidth / document.documentElement.clientWidth;
            s = window.devicePixelRatio >= s ? window.devicePixelRatio : s, t.scale(s, s);
            const i = [],
                n = this.state.tiles;
            for (let w = 0; w < n.length - 1; w++) i.push(Zs(n[w], n[w + 1]));
            const r = Math.floor(this.lastTick / rt % Hs);
            let l = this.lastTick % rt / rt,
                c = this.lastTick % rt / rt;
            l > .5 && (l = 1 - l), l += .5, t.fillStyle = "blue";
            let g = 0;
            for (const w of n) {
                if (g <= 0 || g != r) {
                    g++;
                    continue
                }
                let v = this.tileToCanvas(w);
                if (t.save(), g > Hs) break;
                const E = Math.min(this.totalRuntime, 2e3) / 2e3;
                t.globalAlpha = l * .7 * Math.min(E, 1);
                let m = i[g] ? xs(i[g]) : 0,
                    C = H.create(0, 0);
                switch (i[g]) {
                    case "up": {
                        C = H.create(0, -1);
                        break
                    }
                    case "down": {
                        C = H.create(0, 1);
                        break
                    }
                    case "left": {
                        C = H.create(-1, 0);
                        break
                    }
                    case "right": {
                        C = H.create(1, 0);
                        break
                    }
                    case "up-left": {
                        C = H.create(-1, -1);
                        break
                    }
                    case "up-right": {
                        C = H.create(1, -1);
                        break
                    }
                    case "down-left": {
                        C = H.create(-1, 1);
                        break
                    }
                    case "down-right": {
                        C = H.create(1, 1);
                        break
                    }
                }
                const L = 16,
                    b = 1e6 + w.x / w.y,
                    V = ei(b, 1111, 22222, 3333),
                    M = H.create(v).add(H.create(V * L * .5, V * L * .5)).add(C.rescale(c * 2));
                t.translate(M.x + L / 2, M.y + L / 2), t.rotate(m), r % 2 == 0 && (t.scale(-1, 1), t.translate(L, 0));
                try {
                    t.drawImage(this.$refs.footstep, -L, -L)
                } catch (Y) {
                    console.error("footstep image not loaded yet", Y)
                }
                g++, t.restore()
            }
        }
        render2(t) {
            if (this.lastTick === 0 ? (this.lastTick = t, this.dt = 1e3 / 30) : (this.dt = t - this.lastTick, this.lastTick = t), this.totalRuntime += this.dt, !this.isMounted) {
                console.log("not mounted");
                return
            }
            if (!this.shouldRender && !this.autoRender) {
                console.log("not rendering", this.shouldRender, this.autoRender);
                return
            }(this.isDirty || this.autoRender) && (this._updateCanvas(), this.isDirty = !1), requestAnimationFrame(s => {
                var n;
                const i = (n = Ie == null ? void 0 : Ie.hot) == null ? void 0 : n.status();
                (i == "idle" || i == null) && this.render2(s)
            })
        }
        mounted() {
            this.canvas = this.$refs.effectsCanvas, console.assert(this.canvas, "effects canvas not found");
            const t = window.devicePixelRatio || 1;
            this.canvas.style.width = window.innerWidth + "px", this.canvas.style.height = window.innerHeight + "px", this.canvas.width = window.innerWidth * t, this.canvas.height = window.innerHeight * t, this.shouldRender = !0, this.isDirty = !0, this.onPlayerTileChanged(), this.isMounted = !0, this.render2(0)
        }
        beforeUnmount() {
            this.isMounted = !1, this.shouldRender = !1
        }
    };
    Se([_({
        required: !0
    })], he.prototype, "playerTile", 2);
    Se([_({
        required: !0
    })], he.prototype, "mapScrollPos", 2);
    Se([_({
        required: !0
    })], he.prototype, "highlightedTile", 2);
    Se([_({
        required: !0
    })], he.prototype, "scene", 2);
    Se([U("playerPosition")], he.prototype, "onPlayerPositionChanged", 1);
    Se([U("mapScrollPos")], he.prototype, "onMapScrollPosChanged", 1);
    Se([U("playerTile")], he.prototype, "onPlayerTileChanged", 1);
    he = Se([K], he);
    const Cc = {
            class: "effects-canvas"
        },
        Sc = {
            id: "effects-canvas",
            ref: "effectsCanvas"
        },
        Pc = {
            class: "image-cache",
            style: {
                display: "none"
            }
        },
        Oc = ["src"];

    function Mc(e, t, s, i, n, r) {
        return a(), u("div", Cc, [o("canvas", Sc, null, 512), o("div", Pc, [o("img", {
            class: "image-cache-item",
            ref: "footstep",
            src: e.publishUrl("img/icons/steps.png")
        }, null, 8, Oc)])])
    }
    const Ic = Q(he, [
        ["render", Mc]
    ]);
    z.component("avalon-entry-point", kn);
    z.component("avalon-title-screen", eo);
    z.component("avalon-playerbar", oa);
    z.component("avalon-character-menu", Er);
    z.component("avalon-world-clock", Nr);
    z.component("avalon-vessel-banner", jr);
    z.component("layer-selector", ol);
    z.component("overview-map", iu);
    z.component("town", cu);
    z.component("townmap", Tu);
    z.component("home-builder", nd);
    z.component("introduction-v1", dh);
    z.component("world", Nh);
    z.component("world-arena", rp);
    z.component("building-place", wp);
    z.component("building-arrange", Rp);
    z.component("building-place-feedback", Bp);
    z.component("tilemap", Vp);
    z.component("fog-reveal", xp);
    z.component("world-effects-canvas", kc);
    z.component("scene-effects-canvas", Ic)
});
export default Ac();
//# sourceMappingURL=avalon-XcJQ-eLl.js.map