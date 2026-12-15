package app.morphed.extension.twitch.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.morphed.extension.twitch.settings.PatchSettings;

/** The Interface script follows the switches, and leaves out only the test ids of those that are on. */
public class InterfacePreludeTest {
    @Test
    public void everyRuleIsASwitchOfTheInterfacePageAndATestIdOfAKind() {
        for (String[] rule : InterfacePrelude.RULES) {
            assertTrue(rule[0], PatchSettings.INTERFACE.contains(rule[0]));
            assertTrue("a rule leaves something out", rule.length > 1);
            for (int i = 1; i < rule.length; i++) {
                assertTrue(rule[i], rule[i].length() > 1 && "=^~\">".indexOf(rule[i].charAt(0)) >= 0);
            }
        }
    }

    @Test
    public void allOffLeavesNothingOut() {
        PatchSettings.setForTest(true, false);
        assertTrue(InterfacePrelude.on().isEmpty());
        String script = InterfacePrelude.script(InterfacePrelude.on(), false);
        assertTrue(script.contains("forEach") && script.contains("[].forEach"));
        assertTrue(script.contains("STARTS=[],HAS=[]"));
        assertTrue(script.contains("DEBUG=false"));
    }

    @Test
    public void theSwitchesOnAreTheRulesInTheScript() {
        PatchSettings.setForTest(true, false);
        try {
            PatchSettings.set(PatchSettings.HIDE_STORIES, true);
            PatchSettings.set(PatchSettings.HIDE_CELEBRATIONS, true);
            PatchSettings.set(PatchSettings.HIDE_PLAYER_GIFTS, true);
            List<String> on = new ArrayList<>();
            for (String[] rule : InterfacePrelude.on()) on.add(rule[0]);
            assertEquals(List.of(PatchSettings.HIDE_STORIES, PatchSettings.HIDE_PLAYER_GIFTS, PatchSettings.HIDE_CELEBRATIONS), on);

            String script = InterfacePrelude.script(InterfacePrelude.on(), true);
            assertTrue(script.contains("['feed-shelf-content','column-chat-video-overlay-buttons'].forEach"));
            assertTrue(script.contains("STARTS=['chat-message-effect-']"));
            assertTrue(script.contains("HAS=['celebration']"));
            assertTrue(script.contains("DEBUG=true"));
            assertFalse("chat's banners stay", script.contains("chat-top-of-chat"));
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    @Test
    public void theScriptChangesOnlyWithTheSwitches() {
        PatchSettings.setForTest(true, false);
        String off = InterfacePrelude.script(InterfacePrelude.on(), false);
        assertEquals(off, InterfacePrelude.script(Collections.emptyList(), false));
        try {
            PatchSettings.set(PatchSettings.HIDE_CHAT_TOP, true);
            assertFalse(off.equals(InterfacePrelude.script(InterfacePrelude.on(), false)));
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    @Test
    public void quotesAreJsStringLiterals() {
        assertEquals("'chat-top-of-chat'", InterfacePrelude.quote("chat-top-of-chat"));
        assertEquals("'a\\'b\\\\c'", InterfacePrelude.quote("a'b\\c"));
        assertEquals("'x\\u000ay\\u00e9'", InterfacePrelude.quote("x\nyé"));
    }

    /** As React Native runs it: Metro's define set after it, modules made, elements created through React and JSX. */
    @Test
    public void theScriptLeavesOutTheElementsOfTheSwitchesOn() {
        PatchSettings.setForTest(true, false);
        try {
            PatchSettings.set(PatchSettings.HIDE_CHAT_TOP, true);
            PatchSettings.set(PatchSettings.HIDE_CELEBRATIONS, true);
            String result = run(InterfacePrelude.script(InterfacePrelude.on(), true), String.join("\n",
                    "var mods={};function define(f,id){mods[id]={f:f};}",
                    "function req(id){var m=mods[id];if(!m.e){var mo={exports:{}};m.f(globalThis,req,null,null,mo,mo.exports,[]);m.e=mo.exports;}return m.e;}",
                    "globalThis.__d=define;",
                    // the JSX runtime; React, its exports replaced in its factory; a frozen look-alike
                    "__d(function(g,r,d,a,module,exports){exports.jsx=function(t,p){return {t:t,p:p};};exports.jsxs=exports.jsx;},1);",
                    "__d(function(g,r,d,a,module){module.exports={createElement:function(t,c){return {t:t,c:c};},cloneElement:function(){},Component:function(){}};},2);",
                    "__d(function(g,r,d,a,module){module.exports=Object.freeze({jsx:function(){return 'frozen';},jsxs:function(){}});},3);",
                    "var j=req(1),R=req(2),F=req(3);",
                    "__d(function(g,r,d,a,module){module.exports=j;},4);req(4);", // (the same exports seen again: wrapped once)
                    "var out=[j.jsx('View',{testID:'chat-top-of-chat'}),j.jsxs('View',{testID:'chat-message-region'}),",
                    "  j.jsx('View',{testID:'onscreen-celebration-layer'}),j.jsx('View',{testID:'chat-message-effect-cosmic-abyss-video'}),",
                    "  R.createElement('View',{testID:'chat-top-banner-carousel'}),R.createElement('View',null),j.jsx('View',{}),",
                    "  j.jsx('Text',{testID:'feed-shelf-content'}),F.jsx('View',{testID:'chat-top-of-chat'})];",
                    "out.map(function(e){return e===null?'-':(typeof e==='string'?e:e.t);}).join(',')+'|'+(j.jsx.__morphed===true)+'|'+logs.length"));
            String[] parts = result.split("\\|");
            // left out: the banners and the celebrations; kept: chat, elements without a test id, the stories (off)
            assertEquals("-,View,-,-,-,View,View,Text,frozen", parts[0]);
            assertEquals("true", parts[1]);
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    /** The chat mode message: as a toast through ToastAndroid, a snackbar given it as a prop, or a text child. */
    @Test
    public void theChatModeMessageIsShownNeitherAsAToastNorAsAnElement() {
        PatchSettings.setForTest(true, false);
        try {
            PatchSettings.set(PatchSettings.HIDE_CHAT_MODE_MESSAGE, true);
            String result = run(InterfacePrelude.script(InterfacePrelude.on(), false), String.join("\n",
                    "var mods={};function define(f,id){mods[id]={f:f};}",
                    "function req(id){var m=mods[id];if(!m.e){var mo={exports:{}};m.f(globalThis,req,null,null,mo,mo.exports,[]);m.e=mo.exports;}return m.e;}",
                    "globalThis.__d=define;var shown=[];",
                    "__d(function(g,r,d,a,module){module.exports={SHORT:0,show:function(m){shown.push(m);},showWithGravity:function(m){shown.push(m);}};},1);",
                    "__d(function(g,r,d,a,module,exports){exports.default={show:function(m){shown.push('d:'+m);},showWithGravity:function(){}};},2);",
                    "__d(function(g,r,d,a,module,exports){exports.jsx=function(t,p){return {t:t,p:p};};exports.jsxs=exports.jsx;},3);",
                    "__d(function(g,r,d,a,module){module.exports={createElement:function(t){return {t:t};},cloneElement:function(){},Component:function(){}};},4);",
                    "var T=req(1),D=req(2).default,j=req(3),R=req(4);",
                    "T.show('Changed to No Chat',0);T.showWithGravity('Changed to Column Chat',0,0);T.show('Copied',0);D.show('Changed to Chat Overlay');",
                    "var out=[j.jsx('Snackbar',{message:'Changed to No Chat'}),j.jsx('Text',{children:'Changed to Column Chat'}),",
                    "  R.createElement('Text',null,'Changed to Chat Overlay'),j.jsx('Text',{children:'No Chat'}),R.createElement('Text',null,'hi')];",
                    "shown.join(',')+'|'+out.map(function(e){return e===null?'-':e.t;}).join(',')"));
            assertEquals("Copied|-,-,-,Text,Text", result);
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    @Test
    public void theChatModeMessagesSnackbarGoesWithItAndOtherSnackbarsStay() {
        PatchSettings.setForTest(true, false);
        try {
            PatchSettings.set(PatchSettings.HIDE_CHAT_MODE_MESSAGE, true);
            String result = run(InterfacePrelude.script(InterfacePrelude.on(), false), String.join("\n",
                    "var mods={};function define(f,id){mods[id]={f:f};}",
                    "function req(id){var m=mods[id];if(!m.e){var mo={exports:{}};m.f(globalThis,req,null,null,mo,mo.exports,[]);m.e=mo.exports;}return m.e;}",
                    "globalThis.__d=define;",
                    "__d(function(g,r,d,a,module,exports){exports.jsx=function(t,p){return {t:t,p:p};};exports.jsxs=exports.jsx;},1);",
                    "var j=req(1);",
                    // (as Twitch draws a snackbar: its action, icon and message, then the box holding them)
                    "function snackbar(text,between){var made=[j.jsx('Pressable',{testID:'snackbar-action'}),",
                    "  j.jsx('Icon',{testID:'snackbar-toast-icon'}),j.jsx('Text',{testID:'snackbar-toast-message',children:text})];",
                    "  for(var i=0;i<between;i++)made.push(j.jsx('View',{}));",
                    "  made.push(j.jsxs('View',{testID:'snackbar-toast',children:made.slice()}));",
                    "  return made.map(function(e){return e===null?'-':e.t;}).join(',');}",
                    "[snackbar('Changed to No Chat',0),snackbar('Copied to clipboard',0),snackbar('Changed to Column Chat',9),",
                    "  snackbar('Copied to clipboard',0)].join('|')+'|'+logs.filter(function(l){return /box/.test(l);}).length"));
            assertEquals("Pressable,Icon,-,-"
                    + "|Pressable,Icon,Text,View"
                    + "|Pressable,Icon,-,View,View,View,View,View,View,View,View,View,View" // (too far after it: not its box)
                    + "|Pressable,Icon,Text,View"
                    + "|1", result);
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    private static String run(String script, String then) {
        org.mozilla.javascript.Context js = org.mozilla.javascript.Context.enter();
        try {
            js.setLanguageVersion(org.mozilla.javascript.Context.VERSION_ES6);
            org.mozilla.javascript.Scriptable scope = js.initStandardObjects();
            js.evaluateString(scope, "var globalThis=this;var logs=[];this.nativeLoggingHook=function(m){logs.push(m);};",
                    "setup", 1, null);
            js.evaluateString(scope, script, InterfacePrelude.SOURCE_URL, 1, null);
            return org.mozilla.javascript.Context.toString(js.evaluateString(scope, then, "twitch", 1, null));
        } finally {
            org.mozilla.javascript.Context.exit();
        }
    }

    /** A React Native host: counts its restarts. */
    public static final class Host {
        public int reloads;

        public Object reload(String reason) {
            reloads++;
            return null;
        }
    }

    @Test
    public void closingThePageRestartsOnlyTheHostsThatStartedWithOtherSwitches() {
        PatchSettings.setForTest(true, false);
        try {
            PatchSettings.set(PatchSettings.HIDE_STORIES, true);
            Host same = new Host(), other = new Host();
            InterfacePrelude.started(same, InterfacePrelude.key(InterfacePrelude.on()));
            InterfacePrelude.started(other, "");
            InterfacePrelude.applyChanges();
            assertEquals(0, same.reloads);
            assertEquals(1, other.reloads);
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    @Test
    public void keysAndExactIdsFollowTheRules() {
        List<String[]> rules = List.of(InterfacePrelude.RULES);
        assertEquals("", InterfacePrelude.key(Collections.emptyList()));
        assertTrue(InterfacePrelude.exactIds(rules).contains("chat-top-of-chat"));
        assertFalse("only exact ids", InterfacePrelude.exactIds(rules).contains("celebration"));
        assertEquals("IllegalStateException: no", InterfacePrelude.describe(new IllegalStateException("no")));
    }

    @Test
    public void aFailedStartIsRetriedOnlyWhenTheSwitchesChange() {
        PatchSettings.setForTest(true, false);
        try {
            Host failed = new Host();
            InterfacePrelude.started(failed, InterfacePrelude.FAILED + InterfacePrelude.key(InterfacePrelude.on()));
            InterfacePrelude.applyChanges();
            assertEquals(0, failed.reloads);
            PatchSettings.set(PatchSettings.HIDE_STORIES, true);
            InterfacePrelude.applyChanges();
            assertEquals(1, failed.reloads);
        } finally {
            PatchSettings.setForTest(true, false);
        }
    }

    @Test
    public void aScreenNoteShowsAndClearsWhenItsCauseGoes() {
        InterfacePrelude.report("Twitch still shows x: its hiding didn't take");
        assertEquals("Twitch still shows x: its hiding didn't take", InterfacePrelude.problem());
        InterfacePrelude.cleared("Twitch still shows ");
        assertNull(InterfacePrelude.problem());
    }
}
