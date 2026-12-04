package app.template.patches.acode

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourceFile

private const val MAIN_JS = "assets/www/build/main.js"

/** Quick-tools layout Acode 1.13.5 creates by default; only this exact layout is migrated. */
private const val STOCK_QUICKTOOLS_LAYOUT =
    "2,1,5,3,4,18,6,7,8,9,10,11,12,13,14,15,0,33,21,20,16,19,17,23,24,25,26,27,28,29,30,31"

/**
 * Appended to main.js. Pastes the clipboard into the visible terminal tab and returns true,
 * or returns false so Acode's normal editor paste runs.
 */
private const val TERMINAL_PASTE_HOOK = """
;globalThis.zevroPaste=function(){try{
const all=acode.require("terminal").getAll();
const list=all instanceof Map?[...all.values()]:Object.values(all||{});
const term=list.find(x=>x&&x.container&&x.container.isConnected&&x.container.getBoundingClientRect().width>0);
const clip=globalThis.cordova&&cordova.plugins&&cordova.plugins.clipboard;
if(!term||!clip)return false;
clip.paste(s=>{if(s){term.component.terminal.paste(s);term.component.terminal.focus&&term.component.terminal.focus();}},()=>{});
return true;}catch(e){return false}};
"""

/**
 * Adds Paste to the default quick-tools row, migrates only the untouched stock layout,
 * and routes Paste to the active terminal tab.
 *
 * Acode's release bundle is minified, so source-level names (function actions,
 * setQuicktoolsUsed, getActiveTerminalComponent, ...) do not exist in main.js. Every edit
 * below anchors on text that survives minification and must match exactly once, so a
 * changed bundle fails the patch instead of corrupting main.js. All edits are expressions,
 * never statements, because they land inside minified comma chains.
 */
val acodePasteQuickToolPatch = rawResourcePatch(
    name = "Make Paste a default quick-tool",
    description = "Adds Paste to the default quick-tools layout, migrates the old default layout without changing custom layouts, and supports pasting into terminal tabs.",
) {
    compatibleWith(acodeCompatibility)

    execute {
        val file = resourceFile(MAIN_JS)
        var source = file.readText()

        // 1) Built-in default layout: the last slot becomes Paste (item 47) instead of "!" (31).
        val defaultPattern = Regex("""quicktoolsItems:\[((?:\d+,){31})31\]""")
        check(defaultPattern.findAll(source).count() == 1) {
            "Expected one Acode default quick-tool list in main.js."
        }
        source = defaultPattern.replace(source) { match ->
            "quicktoolsItems:[${match.groupValues[1]}47]"
        }

        // 2) Existing installs saved the old default in settings.json. Where Acode reads a
        // slot, swap item 31 for Paste in slot 31, but only if the saved list is exactly the
        // stock layout. Custom layouts and the saved file are left untouched.
        val slotReader = Regex("""(\w+)=((?:\w+\.)+)value\.quicktoolsItems\[(\w+)\]""")
        check(slotReader.findAll(source).count() == 1) {
            "Expected one Acode quick-tools slot reader in main.js."
        }
        source = slotReader.replace(source) { match ->
            val (target, owner, index) = match.destructured
            "$target=((l,i)=>Array.isArray(l)&&l.length===32&&l.join()===\"$STOCK_QUICKTOOLS_LAYOUT\"" +
                "&&i===31?47:l[i])(${owner}value.quicktoolsItems,$index)"
        }

        // 3) Terminal tabs: let the command handler offer "paste" to the terminal hook first.
        val commandCase = Regex("""case"command":\{let (\w+)="string"==typeof (\w+)\?\2:String\(null!=\2\?\2:""\);""")
        check(commandCase.findAll(source).count() == 1) {
            "Expected one Acode quick-tools command handler in main.js."
        }
        source = commandCase.replace(source) { match ->
            val value = match.groupValues[2]
            match.value.replaceFirst("{", "{if($value===\"paste\"&&globalThis.zevroPaste?.())return!0;")
        }
        source += "\n" + TERMINAL_PASTE_HOOK

        file.writeText(source)
    }
}
