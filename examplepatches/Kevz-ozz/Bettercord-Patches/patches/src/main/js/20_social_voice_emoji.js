    // Discord design-system parts traced in the pinned HBC98 bundle. Demand-loaded at
    // render/action time only; no extra Metro factories are wrapped for them.
    const reviewExports=new Map();
    let reviewParts=null;
    function reviewUI() {
        // Once every part has loaded, reuse the same object: this runs on every render.
        if (reviewParts) return reviewParts;
        // Keep successful exports, never a partially initialized UI snapshot.
        // Missing exports must be retried when Metro finishes initializing them.
        const x=(id,key) => {
            const slot=id+":"+key;
            if (reviewExports.has(slot)) return reviewExports.get(slot);
            const value=inspectedExport(id,key);
            if (value != null) reviewExports.set(slot,value);
            return value;
        };
        let tokens=null;
        try { const t=safeRequire(575); tokens=t && (t.default || t); } catch (_) { void _; }
        const parts={TableRow:x(6857,"TableRow"),TableRowGroup:nativeRowGroup || x(6948,"TableRowGroup"),TableSwitchRow:nativeSwitchRow || x(7712,"TableSwitchRow"),
            Stack:x(5761,"Stack"),Card:x(6859,"Card"),FormRow:x(8253,"FormRow"),FormLabel:x(8253,"FormLabel"),FormSubLabel:x(8253,"FormSubLabel"),
            TextInput:x(6970,"TextInput"),Send:x(5969,"SendMessageIcon"),ActionSheet:x(7709,"ActionSheet"),Header:x(7652,"BottomSheetTitleHeader"),
            Close:x(7710,"ActionSheetCloseButton"),sheets:x(5671,"default"),showSheet:x(5671,"showActionSheet"),simpleSheet:x(7706,"showSimpleActionSheet"),clipboard:x(7704,"Clipboard"),
            alerts:x(5670,"default"),toasts:x(5953,"default"),pushModal:x(5415,"pushModal"),popModal:x(5415,"popModal"),OAuth:oauthModal || x(7898,"default"),
            createStyles:x(5244,"createStyles"),theme:x(5261,"useThemeContext"),colors:tokens && tokens.colors};
        if (Object.keys(parts).every(key => parts[key] != null)) reviewParts=parts;
        return parts;
    }
    let reviewToastSeq = 0;
    // Discord's own toasts carry an icon for what just happened; IconComponent is optional (bettercordIcon).
    function reviewToast(ui,content,IconComponent) { showToast(ui,"bettercord-toast:" + (++reviewToastSeq),tr(content),IconComponent); }
    // 352.17's ToastActionCreators (4904) is open(key, {text, icon}), as its presentCopiedToClipboard calls it. The old
    // open({key, content, IconComponent}) queued a toast with no options, and ToastContainer (14287) then crashed Discord
    // reading its position.
    function showToast(ui,key,text,icon) {
        // Only Bettercord's own messages are written out. User activity notifications and Removed alerts show other people's names and
        // what they wrote, so those only say that one was shown.
        if (settings.debugLog) try {
            const kind=String(key).split(":")[0];
            dlog("I","shown",DLOG_TOAST_TEXT.has(kind) && typeof text==="string" ? "toast " + JSON.stringify(text.slice(0,160)) : "toast (" + kind + ", text left out)");
        } catch (_) { void _; }
        try { if (ui.toasts && typeof ui.toasts.open==="function") ui.toasts.open(key,icon ? {text,icon} : {text}); } catch (_) { void _; }
    }
    function hideReviewSheet(ui,key) { try { if (ui.sheets && typeof ui.sheets.hideActionSheet==="function") ui.sheets.hideActionSheet(key); } catch (_) { void _; } }
    // Styles from Discord's createStyles: semantic tokens resolve
    // per theme. Decided once so a mounted card never changes its hook count.
    let reviewStyleHook, reviewStylesTried=false;
    function useReviewStyles(ui) {
        if (!reviewStylesTried) {
            reviewStylesTried=true;
            const c=ui.colors;
            if (typeof ui.createStyles==="function" && c) try {
                reviewStyleHook=ui.createStyles({card:{backgroundColor:c.CARD_BACKGROUND_DEFAULT,borderRadius:16,padding:8},
                    row:{backgroundColor:c.CARD_SECONDARY_BG},divider:{backgroundColor:c.BORDER_SUBTLE},text:{color:c.TEXT_DEFAULT},muted:{color:c.TEXT_MUTED},
                    placeholder:{color:c.INPUT_PLACEHOLDER_TEXT_DEFAULT}});
            } catch (_) { reviewStyleHook=null; }
        }
        let styles=null;
        if (reviewStyleHook) try { styles=reviewStyleHook(); } catch (_) { void _; }
        return styles || {card:{borderRadius:16,padding:8},row:{},divider:{backgroundColor:"#ffffff0f"},text:{},muted:{color:"#949ba4"},placeholder:{}};
    }
    function ReviewSettings() {
        useReviews();
        useSettings("reviewDB");
        useLanguage();
        const ui=reviewUI();
        if (!React || !RN || !ui.TableRow) return null;
        const authenticated=!!reviewAuth(), pending=reviewAuthState==="exchanging", on=enabled("reviewDB");
        const Group=ui.TableRowGroup || RN.View, Switch=ui.TableSwitchRow;
        const me=currentUser(), myName=me && (me.globalName || me.global_name || me.username);
        const groups=[
            !on ? offCard("status",bcIcon(12004,"ThumbsUpIcon"), "reviewDB") :
                // Signed out, the Sign in row below says it all; signed in, the card shows who you are.
                authenticated ? statusCard("status","You can read, write, delete and report reviews.",
                    {title:myName ? tr("Signed in as {name}",{name:myName}) : tr("Signed in"),
                        IconComponent:bcIcon(12004,"ThumbsUpIcon"),leading:me ? avatarBubble(me,40) : null}) : null,
            // One row: the action you can take now.
            el(Group,{key:"auth",title:tr("Account")},
                authenticated ? el(ui.TableRow,{key:"logout",label:tr("Sign out of ReviewDB"),icon:rowIcon(13872,"DoorExitIcon"),variant:"danger",onPress:clearReviewAuth,
                    subLabel:tr("ReviewDB stays in Discord's Authorized Apps until you remove it there.")}) :
                el(ui.TableRow,{key:"login",label:tr(pending ? "Signing in…" : "Sign in to ReviewDB"),icon:rowIcon(7339,"KeyIcon"),
                    arrow:true,disabled:!on || pending,onPress:authenticateReviews,subLabel:reviewAuthError || tr("Needed to post, delete or report reviews. Never uses your Discord token.")})),
            el(Group,{key:"settings",title:tr("Display")},
                switchRow(Switch,"reviewWarning","Show the be-respectful note","ReviewDB's reminder to be kind, shown above reviews.",rowIcon(10895, "ShieldIcon"))),
            footnote("note","Reviews come from manti.vendicated.dev. Opening reviews sends that profile's or server's ID to ReviewDB.")];
        return settingsBody(ui,groups);
    }
    // A live chat preview: Alex's edited message with earlier versions faded and crossed out above it, and Sam's kept
    // deleted message outlined in your deleted highlight color. Toggling Show edit history updates it live.
    function NoDeletePreview(props) {
        const s=useChatPreviewStyles(), k=usePreviewChrome();
        const red=highlightColorHex(settings.noDeleteColor,"#f23f43"), alpha=highlightAlpha(settings.noDeleteBrightness);
        const bar=(features.messageHighlight && enabled("messageHighlight") ? settings.messageHighlightThickness : 1)*2;
        const versions=[tr("See you at 6"),tr("See you at 7"),tr("See you at 8")];
        const history=props.edits ? versions.slice(0,2) : [];
        return el(RN.View,{key:"preview"},
            previewScreen(s,"preview","Deleted messages preview",[
            el(RN.View,{key:"edited"},
                previewMessage(s,"edited","Alex","#3ba55c",tr("Today at 4:01 PM"),el(RN.View,null,
                    history.length ? popIn("history",el(RN.View,{style:[s.quote,{marginTop:0,marginBottom:4}]},
                        history.map((text,i) => el(RN.Text,{key:i,style:[s.faded,{fontSize:12}]},text)),
                        el(RN.Text,{style:s.link},tr("Remove edit history")))) : null,
                    el(RN.Text,{style:s.text},versions[2],el(RN.Text,{style:s.muted}," "+tr("(edited)")))))),
            el(RN.View,{key:"deleted",style:{backgroundColor:red+alpha}},
                el(RN.View,{style:{position:"absolute",left:0,top:0,bottom:0,width:bar,backgroundColor:red}}),
                previewMessage(s,"msg","Sam","#eb459e",tr("Today at 4:03 PM"),el(RN.View,null,
                    el(RN.Text,{style:s.text},tr("Oops, wrong chat. Deleting this.")),
                    el(RN.View,{style:{flexDirection:"row",alignItems:"center",gap:4,marginTop:4}},
                        el(bcIcon(6986,"EyeIcon"),{size:"xxs",color:s.muted.color}),
                        el(RN.Text,{style:[s.muted,{flexShrink:1}]},tr("This message was deleted")+" \u2022 ",el(RN.Text,{style:s.link},tr("Dismiss message")))))))],
            {header:previewHeader(k,{title:"general"}),footer:previewInput(k,s,{placeholder:tr("Message {channel}",{channel:"#general"})})}));
    }
    // Keep up to: three sizes and No limit (0), plus any other number.
    const NODELETE_LIMITS = [500, 1000, 5000, 0];
    function NoDeleteSettings() {
        useSettings();
        useLanguage();
        const nav=useBettercordNav();
        const [hexOpen, setHexOpen]=React.useState(false), [hexDraft, setHexDraft]=React.useState(""), card=highlightCardStyle();
        React.useEffect(() => { if (settings.noDelete) logReady(logs.messages); }, [settings.noDelete]);
        const ui=reviewUI();
        if (!React || !RN) return null;
        const Group=ui.TableRowGroup || RN.View, Switch=ui.TableSwitchRow, on=!!settings.noDelete;
        const cleanHex=String(hexDraft || "").trim(), validHex=/^#?[0-9a-fA-F]{6}$/.test(cleanHex);
        const applyHex=() => { if (!on || !validHex) return; setSetting("noDeleteColor",(cleanHex.startsWith("#") ? cleanHex : "#"+cleanHex).toLowerCase()); setHexOpen(false); setHexDraft(""); };
        const look=settings.noDeleteColor!=="default" || settings.noDeleteBrightness!==50;
        const kept=deleted.size, changed=edits.size, hasKept=kept>0 || changed>0;
        const summary=hasKept ? tr(settings.noDeleteSave ? "{deleted} and {edited} kept, saved on this phone." : "{deleted} and {edited} kept until Discord restarts.",
            {deleted:count(kept,"deleted message"),edited:count(changed,"edited message")}) : "";
        const choices=[["noDeleteLogDeleted",tr("Deleted messages"),tr("What they said, who sent them and where."),rowIcon(5978,"TrashIcon"),tr("Deletions")],
            ["noDeleteLogEdits",tr("Edits"),tr("The text before and after each edit."),rowIcon(10051,"PencilIcon"),tr("Edits")],
            ["noDeleteLogOwn",tr("Your own messages"),tr("Also log what you delete or edit yourself."),rowIcon(10686,"UserCircleIcon"),tr("Your own")],
            ["noDeleteLogBots",tr("Bots"),tr("Also log messages from bots and apps."),rowIcon(19818,"PuzzlePieceIcon"),tr("Bots")]];
        const groups=[
            !settings.noDelete ? offCard("status",bcIcon(5978,"TrashIcon"), "noDelete") : hasKept ? statusCard("status",summary,{title:pl(kept+changed,"{n} message kept","{n} messages kept"),
                IconComponent:bcIcon(5978,"TrashIcon")}) : null,
            el(NoDeletePreview,{key:"preview",edits:!!settings.noDeleteEdits,on:!!settings.noDelete}),
            el(Group,{key:"log",title:tr("Log")},
                logOpenRow(ui,nav,"open",tr("Message log"),logs.messages,rowIcon(5980,"ClockIcon"),on),
                logChoicesRow(ui,"choices","noDelete",choices,on)),
            el(Group,{key:"options",title:tr("In chat")},
                toggle("noDeleteEdits","Show edit history","What a message said before it was edited, faded and crossed out above it. Up to 10 versions each.",rowIcon(10051,"PencilIcon")),
                toggle("noDeleteSave","Keep after restarting","Deleted and edited messages survive closing Discord. Saved only on this phone, for this account.",rowIcon(5973,"DownloadIcon"))),
            el(RN.View,{key:"look",style:{gap:8}},
                groupTitle("title","Look"),
                el(RN.View,{style:card},
                    highlightColorPicker({setting:"noDeleteColor",title:"Color",choices:HIGHLIGHT_DELETED_CHOICES,defaultHex:"#f23f43",on,value:settings.noDeleteColor,
                        onNoPicker:() => { setHexOpen(true); setHexDraft(settings.noDeleteColor.startsWith("#") ? settings.noDeleteColor : ""); }}),
                    hexOpen ? inputWithButton(ui,"hex",{value:hexDraft,label:tr("Hex color"),autoCapitalize:"none",autoCorrect:false,maxLength:7,placeholder:"#f23f43",
                        onSubmitEditing:applyHex,returnKeyType:"done",editable:on,isDisabled:!on},text => setHexDraft(String(text || "")),"Use",applyHex,!on || !validHex) : null)),
            el(PresetOrCustom,{key:"brightness",title:"Brightness",value:settings.noDeleteBrightness,disabled:!on,min:0,max:100,placeholder:50,
                inputLabel:tr("Brightness, 0 to 100"),format:n => tr("{n}%",{n}),onChange:value => setSetting("noDeleteBrightness",value),
                presets:BRIGHTNESS_STEPS.map(n => ({value:n,label:tr("{n}%",{n})})),hint:"0% leaves only the bar."}),
            el(PresetOrCustom,{key:"limit",title:"Keep up to",value:settings.noDeleteLimit,disabled:!on,min:1,max:MAX_DELETED,placeholder:1000,
                inputLabel:tr("Messages, 1 to {max}",{max:MAX_DELETED}),format:n => serverNumber(n),onChange:value => setSetting("noDeleteLimit",value),
                presets:NODELETE_LIMITS.map(n => ({value:n,label:n ? serverNumber(n) : tr("No limit")})),
                hint:settings.noDeleteLimit ? "When it's full, the oldest is removed first." : null}),
            hasKept || look ? el(Group,{key:"clear",title:tr("Manage")},
                look ? actionRow(ui,"look","Reset the look","Red at 50% brightness, as Discord draws a highlight.",() => { setSetting("noDeleteColor","default"); setSetting("noDeleteBrightness",50); setHexOpen(false); },!on) : null,
                hasKept ? actionRow(ui,"clear","Clear kept messages","Removes every deleted message and edit history Bettercord kept, from chat and from this phone. The message log stays.",
                    () => confirmAction("Clear kept messages?","Every deleted message and edit history Bettercord kept is removed. This can't be undone.","Clear",forgetKept),false,true) : null) : null,
            footnote("note","Tap Dismiss message under a deleted message, or Remove edit history above an edited one, to clear it without restarting.")];
        return settingsBody(ui,groups);
        function toggle(key,label,subLabel,icon) { return switchRow(Switch,key,label,subLabel,icon); }
    }
    // Discord's settings stack, for opening a page from a row inside a page. Looked up once, so every render calls the same hooks.
    function useBettercordNav() {
        if (stackNavigation === undefined) stackNavigation = inspectedExport(1506, "useStackNavigation") || null;
        return stackNavigation ? stackNavigation() : null;
    }
    function openBettercordScreen(navigation, screen) {
        if (!navigation || !screen) {
            if (settings.debugLog) try { dlog("W", "nav", "openBettercordScreen missing " + (!navigation ? "navigation" : "screen")); } catch (_) { void _; }
            return;
        }
        try {
            const navMod = safeRequire(16755);
            if (navMod && typeof navMod.onRouteSettingOnPress === "function") {
                navMod.onRouteSettingOnPress({navigation, screen});
                return;
            }
        } catch (_) { void _; }
        try {
            if (typeof navigation.navigate === "function") navigation.navigate(screen.route);
        } catch (err) {
            if (settings.debugLog) try { dlog("W", "nav", "openBettercordScreen failed for " + String(screen.route) + ": " + err); } catch (_) { void _; }
        }
    }
    // "Message log · 1,204 entries": the row that opens a log.
    function logOpenRow(ui, nav, key, label, log, icon, on) {
        const n = log.entries.length;
        const sub = log.state === "loading" ? tr("Loading\u2026") : n ? serverCount(n, "{n} entry", "{n} entries") : tr("Nothing logged yet");
        return ui.TableRow ? el(ui.TableRow, {key, label, subLabel:sub, icon, arrow:true, disabled:!on,
            onPress:() => openBettercordScreen(nav, logScreens[log.name])}) : null;
    }
    // "What to log": one row, its choices in a sheet, so the page stays short. Choices: [key, label, description, icon, short name].
    function logChoicesRow(ui, key, feature, choices, on) {
        const picked = choices.filter(choice => settings[choice[0]]).map(choice => choice[4]);
        return ui.TableRow ? el(ui.TableRow, {key, label:tr("What to log"), subLabel:picked.length ? picked.join(", ") : tr("Nothing"),
            icon:rowIcon(17102, "FiltersHorizontalIcon"), arrow:true, disabled:!on, onPress:() => openLogChoices(feature, choices)}) : null;
    }
    const LOG_CHOICES_SHEET = "BettercordLogChoices";
    function LogChoicesSheet(props) {
        useSettings(props.feature);
        useLanguage();
        const ui = reviewUI(), Check = inspectedExport(6856, "TableCheckboxRow"), Group = ui.TableRowGroup || RN.View;
        const flip = key => { haptic("SELECTION"); setSetting(key, !settings[key]); };
        return el(ui.ActionSheet, {header:ui.Header ? el(ui.Header, {title:tr("What to log"),
                trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, LOG_CHOICES_SHEET)}) : undefined}) : undefined},
            el(RN.View, {style:{gap:12}},
                el(Group, null, props.choices.map(([key, label, sub, icon]) => Check ?
                    el(Check, {key, label, subLabel:sub, icon, checked:!!settings[key], onPress:() => flip(key)}) :
                    ui.TableRow ? el(ui.TableRow, {key, label:(settings[key] ? "\u2713 " : "") + label, subLabel:sub, icon, onPress:() => flip(key)}) : null)),
                footnote("note", "Saved only on this phone, for this account. Nothing is uploaded.")));
    }
    function openLogChoices(feature, choices) {
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function") return;
        try { ui.showSheet({key:LOG_CHOICES_SHEET, content:el(LogChoicesSheet, {feature, choices}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // --- The log pages: newest first, by day, each day one rounded card like Discord's own lists.
    const LOG_PAGE = 50;
    const LOG_DARK = {card:{backgroundColor:"#2b2d31", borderRadius:16, overflow:"hidden"}, divider:{height:1, marginLeft:64, backgroundColor:"#ffffff0f"},
        pill:{flexDirection:"row", alignItems:"center", gap:5, paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#4e50584d"},
        quote:{borderLeftWidth:3, borderColor:"#4e5058", paddingLeft:10, marginTop:6}, pressed:{backgroundColor:"#ffffff0a"}};
    function useLogStyles() {
        return useThemed("bettercordLog", c => ({card:cloneRecord(LOG_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            divider:cloneRecord(LOG_DARK.divider, {backgroundColor:c.BORDER_SUBTLE}), pill:cloneRecord(LOG_DARK.pill, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            quote:cloneRecord(LOG_DARK.quote, {borderColor:c.BORDER_STRONG}), pressed:{backgroundColor:c.BACKGROUND_MOD_SUBTLE}}), LOG_DARK);
    }
    function logLine(value, variant, color, lines, style) {
        const Text = inspectedExport(5762, "Text");
        return Text ? el(Text, {variant, color, lineClamp:lines, style}, value) :
            el(RN.Text, {numberOfLines:lines, style:[{color:color === "text-muted" ? "#949ba4" : "#dbdee1", fontSize:/text-xs/.test(variant) ? 12 : /text-sm/.test(variant) ? 14 : 16}, style]}, value);
    }
    function logTime(t) {
        try { const text = new Date(t).toLocaleTimeString(uiLanguage(), {hour:"numeric", minute:"2-digit"}); if (text && /\d/.test(text)) return text; } catch (_) { void _; }
        const d = new Date(t); return d.getHours() + ":" + (d.getMinutes() < 10 ? "0" : "") + d.getMinutes();
    }
    function logDay(t) {
        const start = d => new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime();
        const days = Math.round((start(new Date()) - start(new Date(t))) / 86400000);
        return days === 0 ? tr("Today") : days === 1 ? tr("Yesterday") : serverDate(t);
    }
    function logWhere(entry) {
        // A one-on-one DM is named after the person, who is already the row's title.
        if (entry.dm) return entry.cn && entry.cn !== entry.u.n ? entry.cn : tr("DM");
        const channel = entry.cn ? "#" + entry.cn : "";
        return channel && entry.gn ? channel + " \u00b7 " + entry.gn : channel || entry.gn || "";
    }
    function logMatches(entry, query) {
        const fields = [entry.u && entry.u.n, entry.u && entry.u.h, entry.x, entry.b, entry.cn, entry.gn];
        for (let i = 0; i < fields.length; i++) if (typeof fields[i] === "string" && fields[i].toLowerCase().indexOf(query) >= 0) return true;
        return false;
    }
    function logDot(color) { return el(RN.View, {style:{width:8, height:8, borderRadius:4, backgroundColor:color}}); }
    function logBody(entry, s) {
        const files = entry.f ? pl(entry.f, "{n} attachment", "{n} attachments") : "";
        switch (entry.k) {
        case "d": {
            const red = highlightColorHex(settings.noDeleteColor, "#f23f43");
            return el(RN.View, {style:[s.quote, {borderColor:red}]},
                entry.x ? logLine(entry.x, "text-md/normal", "text-default", 8) : null,
                files ? logLine(files, "text-sm/medium", "text-muted", 1) : !entry.x ? logLine(tr("(no text)"), "text-sm/medium", "text-muted", 1) : null);
        }
        case "e":
            return el(RN.View, {style:[s.quote, {gap:4}]},
                logLine(entry.b || tr("(no text)"), "text-sm/medium", "text-muted", 6, {textDecorationLine:"line-through"}),
                logLine(entry.x || tr("(no text)"), "text-md/normal", "text-default", 8));
        case "s":
            return el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6, marginTop:4}},
                logDot(STATUS_HEX[entry.p] || STATUS_HEX.offline), logLine(userNotifStatusName(entry.p), "text-sm/medium", "text-muted", 1),
                logLine("\u2192", "text-sm/medium", "text-muted", 1),
                logDot(STATUS_HEX[entry.s] || STATUS_HEX.offline), logLine(userNotifStatusName(entry.s), "text-sm/semibold", "text-default", 1));
        case "m":
            return entry.x || files ? el(RN.View, {style:s.quote},
                entry.x ? logLine(entry.x, "text-md/normal", "text-default", 6) : null, files ? logLine(files, "text-sm/medium", "text-muted", 1) : null) : null;
        default: return null;
        }
    }
    const LOG_KINDS = {d:["Deleted", "#f23f43"], e:["Edited", "#5865f2"], m:["Message", "#5865f2"], t:["Typing", "#949ba4"]};
    function logEntryRow(log, entry, s, divider) {
        const Press = RN.Pressable || RN.View, kind = LOG_KINDS[entry.k];
        const color = entry.k === "d" ? highlightColorHex(settings.noDeleteColor, "#f23f43") : kind ? kind[1] : STATUS_HEX[entry.s] || STATUS_HEX.offline;
        const label = entry.k === "d" ? tr("Deleted") : entry.k === "e" ? tr("Edited") : entry.k === "m" ? tr("Message") : entry.k === "t" ? tr("Typing") : tr("Status");
        const where = logWhere(entry);
        const user = {id:entry.u.id, username:entry.u.h || entry.u.n, globalName:entry.u.n, avatar:entry.u.a || null};
        return el(RN.View, {key:entry.t + ":" + (entry.m || entry.u.id) + ":" + entry.k},
            divider ? el(RN.View, {style:s.divider}) : null,
            el(Press, {accessibilityRole:"button", onPress:() => logEntryMenu(log, entry), android_ripple:{color:"#ffffff14"},
                style:state => [{flexDirection:"row", gap:12, paddingHorizontal:14, paddingVertical:12}, state && state.pressed ? s.pressed : null]},
                avatarBubble(user, 38),
                el(RN.View, {style:{flex:1, minWidth:0}},
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                        el(RN.View, {style:{flexShrink:1}}, logLine(entry.u.n, "text-md/semibold", "text-strong", 1)),
                        entry.u.b ? el(RN.View, {style:{paddingHorizontal:4, borderRadius:4, backgroundColor:"#5865f2"}}, logLine(tr("APP"), "text-xxs/bold", "always-white", 1, {color:"#ffffff"})) : null,
                        logLine(logTime(entry.t), "text-xs/medium", "text-muted", 1),
                        el(RN.View, {style:{flex:1}}),
                        el(RN.View, {style:s.pill}, logDot(color), logLine(label, "text-xs/semibold", "text-muted", 1))),
                    where ? logLine(where, "text-xs/medium", "text-muted", 1) : null,
                    logBody(entry, s))));
    }
    function logEntryMenu(log, entry) {
        const ui = reviewUI(), text = entry.x || entry.b || "", options = [];
        if (text) options.push({label:tr("Copy Text"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => {
            try { (ui.clipboard || RN.Clipboard).setString(text); } catch (_) { void _; }
            reviewToast(ui, "Message copied", bcIcon(5971, "CopyIcon"));
        }});
        if (entry.c && entry.k !== "s") options.push({label:entry.m ? tr("Go to message") : tr("Go to chat"), IconComponent:bcIcon(10714, "ArrowSmallRightIcon"), onPress:() => logGo(entry)});
        options.push({label:tr("Remove from log"), IconComponent:bcIcon(5978, "TrashIcon"), isDestructive:true, onPress:() => logRemove(log, entry)});
        const title = entry.u.n;
        if (typeof ui.simpleSheet === "function") try { ui.simpleSheet({key:"BettercordLogEntry", header:{title, onClose:() => hideReviewSheet(ui, "BettercordLogEntry")}, options}); return; } catch (_) { void _; }
        if (RN.Alert) RN.Alert.alert(title, undefined, options.map(o => ({text:o.label, style:o.isDestructive ? "destructive" : "default", onPress:o.onPress})).concat([{text:tr("Cancel"), style:"cancel"}]));
    }
    // Settings sits on top of the chat (the root "settings" screen openSettings opens), so it's closed first.
    function logGo(entry) {
        try {
            const ref = inspectedExport(5416, "getRootNavigationRef"), nav = ref && ref();
            const state = nav && typeof nav.getRootState === "function" ? nav.getRootState() : null, top = state && state.routes && state.routes[state.index];
            if (top && top.name === "settings" && typeof nav.goBack === "function") nav.goBack();
        } catch (_) { void _; }
        const go = inspectedExport(1099, "transitionTo");
        if (typeof go === "function") later(() => { try { go("/channels/" + (entry.g || "@me") + "/" + entry.c + (entry.m ? "/" + entry.m : "")); } catch (_) { void _; } }, 250);
    }
    function BettercordLogPage(props) {
        const log = props.log;
        useSettings(log.feature);
        useLanguage();
        const [filter, setFilter] = React.useState("all"), [query, setQuery] = React.useState(""), [limit, setLimit] = React.useState(LOG_PAGE);
        React.useEffect(() => { logReady(log); }, []);
        const s = useLogStyles(), ui = reviewUI();
        if (!RN) return null;
        const Group = ui.TableRowGroup || RN.View, SearchField = inspectedExport(7421, "SearchBar"), Button = inspectedExport(5776, "Button");
        const choice = props.filters.find(f => f[0] === filter) || props.filters[0], kinds = choice[2];
        const curSel = filter === "chat" ? (() => { try { const s = inspectedExport(5147, "default"); return s && typeof s.getChannelId === "function" ? String(s.getChannelId() || "") : ""; } catch (_) { return ""; } })() : "";
        const text = typeof query === "string" ? query.trim().toLowerCase() : "", entries = log.entries;
        // Newest first, only as many as are shown: a log of 100,000 entries costs the same to draw as one of 50.
        const shown = [];
        let more = false;
        for (let i = entries.length - 1; i >= 0; i--) {
            const entry = entries[i];
            if (filter === "chat" && (!curSel || String(entry.c || "") !== curSel)) continue;
            if (kinds && kinds.indexOf(entry.k) < 0 || text && !logMatches(entry, text)) continue;
            if (shown.length >= limit) { more = true; break; }
            shown.push(entry);
        }
        const days = [];
        shown.forEach(entry => { const day = logDay(entry.t), last = days[days.length - 1]; if (last && last.day === day) last.items.push(entry); else days.push({day, items:[entry]}); });
        const on = enabled(log.feature), loading = log.state === "loading" && !entries.length;
        const search = entries.length > 0 ? (SearchField ? el(SearchField, {key:"search", placeholder:tr("Search the log"), value:query, onChange:t => { setQuery(String(t || "")); setLimit(LOG_PAGE); }}) :
            ui.TextInput ? el(ui.TextInput, {key:"search", placeholder:tr("Search the log"), value:query, onChange:t => { setQuery(String(t || "")); setLimit(LOG_PAGE); }}) : null) : null;
        const groups = [
            !on ? offCard("off", props.icon, log.feature, true) : null,
            entries.length ? el(RN.View, {key:"top", style:{gap:12}},
                bettercordSegmented({key:"filter:" + log.name, value:filter, onChange:value => { setFilter(value); setLimit(LOG_PAGE); }, items:props.filters.map(f => ({value:f[0], label:f[1]}))}),
                search) : null,
            loading ? statusCard("loading", "Loading\u2026") :
            !shown.length ? el(BettercordStatusCard, {key:"empty", IconComponent:props.icon, title:entries.length ? tr("No matching entries") : tr("Nothing logged yet"),
                body:entries.length ? tr("Try another filter or search.") : props.empty}) : null,
            ...days.map(day => el(RN.View, {key:"day:" + day.day, style:{gap:8}},
                groupTitle("title", day.day),
                el(RN.View, {style:s.card}, day.items.map((entry, i) => logEntryRow(log, entry, s, i > 0))))),
            more ? el(RN.View, {key:"more", style:{alignItems:"center"}},
                Button ? el(Button, {text:tr("Show older"), variant:"secondary", size:"md", onPress:() => setLimit(limit + LOG_PAGE * 2)}) : null) : null,
            entries.length ? el(Group, {key:"manage", title:tr("Manage")},
                actionRow(ui, "export", "Export shown entries", "Shares or copies the currently filtered log entries as text.", () => {
                    const out = shown.map(e => "[" + new Date(e.t).toLocaleString() + "] " + (e.u && e.u.n || "Unknown") + " (" + logWhere(e) + "): " + (e.b ? e.b + " -> " : "") + (e.x || "")).join("\n\n");
                    if (!out) return;
                    if (RN && RN.Share && typeof RN.Share.share === "function") Promise.resolve().then(() => RN.Share.share({message:out})).catch(() => saveMediaCopyUrl("Log copied", out));
                    else saveMediaCopyUrl("Log copied", out);
                }, false, false),
                actionRow(ui, "clear", "Clear log", props.clearHint,
                    () => confirmAction("Clear the log?", "Every entry is removed from this phone. This can't be undone.", "Clear", () => { logClear(log); reviewToast(ui, "Log cleared", bcIcon(5978, "TrashIcon")); }), false, true)) : null,
            footnote("note", "Saved only on this phone, for this account. Nothing is uploaded. Tap an entry to copy it, open it or remove it.")];
        return settingsBody(ui, groups, {keyboardShouldPersistTaps:"handled"});
    }
    function MessageLogPage() {
        useLanguage();
        return el(BettercordLogPage, {log:logs.messages, icon:bcIcon(5980, "ClockIcon"), clearHint:tr("Removes every entry from this phone. Kept messages stay in chat."), empty:tr("Deleted and edited messages show up here as they happen."),
            filters:[["all", tr("All"), null], ["d", tr("Deleted"), ["d"]], ["e", tr("Edited"), ["e"]], ["chat", tr("This Chat"), null]]});
    }
    function ActivityLogPage() {
        useLanguage();
        return el(BettercordLogPage, {log:logs.activity, icon:bcIcon(5980, "ClockIcon"), clearHint:tr("Removes every entry from this phone."), empty:tr("What the people you watch do shows up here as it happens."),
            filters:[["all", tr("All"), null], ["s", tr("Status"), ["s"]], ["m", tr("Messages"), ["m"]], ["t", tr("Typing"), ["t"]]]});
    }
    // Clear kept messages: every kept deletion leaves chat and the saved file, and so does edit history.
    // Removals go through Discord's own dispatch, bound before Bettercord hooked it, so they aren't kept again.
    function forgetKept() {
        const events=Array.from(deleted.values());
        deleted.clear(); deletedByChannel.clear(); edits.clear(); invalidateDeleted();
        dispatchRemovals(events); persistDeleted(); notify("noDelete");
        reviewToast(reviewUI(),"Kept messages cleared",bcIcon(5978,"TrashIcon"));
    }
    function authenticateReviews() {
        if (!enabled("reviewDB") || reviewAuthState==="exchanging") return;
        const ui=reviewUI();
        if (typeof ui.pushModal!=="function" || typeof ui.popModal!=="function" || !ui.OAuth) {RN.Alert.alert("ReviewDB",tr("Discord's authorization screen is unavailable. Reopen this page and try again."));return;}
        const accountId=currentId();
        if (!accountId) {RN.Alert.alert("ReviewDB",tr("Discord hasn't loaded your account yet. Try again in a moment."));return;}
        const attempt=++reviewAuthAttempt, key="oauth2-authorize";
        let closed=false;
        reviewAuthError="";notify("reviewDB");
        const live=() => enabled("reviewDB") && attempt===reviewAuthAttempt && currentId()===accountId;
        const close=() => { if (closed) return; closed=true; try { ui.popModal(key); } catch (_) { void _; } };
        function fail(error) {
            if (!live()) return;
            reviewAuthState="idle";reviewAuthError=String(error && error.message || error);notify("reviewDB");
            reviewToast(ui,tr("Couldn't sign in: {problem}",{problem:reviewAuthError}),bcIcon(6980,"CircleXIcon"));
        }
        ui.pushModal({key,modal:{key,modal:ui.OAuth,animation:"slide-up",shouldPersistUnderModals:false,closable:true,props:{
            clientId:"915703782174752809",redirectUri:REVIEW_API+"/auth",scopes:["identify"],responseType:"code",permissions:BigInt(0),cancelCompletesFlow:false,
            // Traced in 347.12, 349.9 and 352.17 (useOAuth2AuthorizeForm, fn50476): after Authorize the form calls
            // dismissOAuthModal FIRST, waits 100 ms, and only THEN calls callback({location}).
            // Dismissal is never a cancellation; treating it as one discarded every sign-in.
            dismissOAuthModal:close,
            callback:result => {
                close();
                if (!live() || !result || result.canceled===true) return;
                let url;
                try { url=authorizationUrl(result); } catch (error) { fail(error); return; }
                if (!url) return;
                reviewAuthState="exchanging";notify("reviewDB");
                reviewJson(url,{method:"GET"},"ReviewDB took too long to authorize. Try again.").then(auth => {
                    if (!live()) return;
                    if (auth.success!==true || typeof auth.token!=="string" || !auth.token.trim() || auth.token.length>8192) throw new Error(auth.message || "ReviewDB did not return a token");
                    reviewToken=auth.token;reviewAccount=accountId;reviewAuthState="idle";reviewAuthError="";reviewCache.clear();
                    save();notify("reviewDB");reviewToast(ui,"Signed in to ReviewDB",bcIcon(7683,"CircleCheckIcon"));
                }).catch(fail);
            }}}});
    }
    function reviewsFor(userId, refresh) {
        if (!/^\d{17,20}$/.test(userId)) return Promise.reject(new Error("Invalid profile ID"));
        const cached = reviewCache.get(userId);
        if (!refresh && cached && cached.expires>Date.now()) return cached.promise;
        // Refreshing a cached profile replaces it in place; only a new profile evicts the oldest one.
        if (cached) reviewCache.delete(userId);
        else if (reviewCache.size>=32) reviewCache.delete(reviewCache.keys().next().value);
        const promise=reviewRequest("/users/"+userId+"/reviews").then(result=>{
            if (!Array.isArray(result.reviews)) throw new Error("Invalid review list");
            return result.reviews.slice(0,100).filter(review=>review && review.sender && typeof review.comment==="string");
        }).catch(error=>{
            // A newer request for this profile owns the slot; only drop our own failed entry.
            const current=reviewCache.get(userId);
            if (current && current.promise===promise) reviewCache.delete(userId);
            throw error;
        });
        reviewCache.set(userId,{promise,expires:Date.now()+60000});return promise;
    }
    function reviewAuth() {
        const current=currentId();
        // Only an actual account switch invalidates the token; an unloaded store at startup does not.
        if (reviewToken && reviewAccount && current && current!==reviewAccount) {
            reviewAuthAttempt++;reviewToken="";reviewAccount=null;reviewAuthState="idle";reviewCache.clear();save();
        }
        return reviewToken;
    }
    let reviewAdminsLoaded=false;
    const reviewAdmins=new Set();
    function loadReviewAdmins() {
        if (reviewAdminsLoaded || typeof global.fetch!=="function") return;
        reviewAdminsLoaded=true;
        reviewJson("https://manti.vendicated.dev/admins",{method:"GET"}).then(list => {
            if (Array.isArray(list)) list.forEach(id => { if (typeof id==="string") reviewAdmins.add(id); });
        },() => {reviewAdminsLoaded=false;});
    }
    const reviewImage=uri => typeof uri==="string" && /^https:\/\//.test(uri);
    function reviewActions(review, owner, ui, refetch) {
        const system=review.type===3, me=currentId(), sender=review.sender || {};
        function confirm(title, content, onConfirm) {
            if (ui.alerts && typeof ui.alerts.show==="function") try { ui.alerts.show({title,body:content,confirmText:tr("Yes"),cancelText:tr("No"),onConfirm}); return; } catch (_) { void _; }
            RN.Alert.alert(title,content,[{text:tr("No"),style:"cancel"},{text:tr("Yes"),style:"destructive",onPress:onConfirm}]);
        }
        function mutate(path, method, body, done) {
            reviewRequest(path,method,body).then(result => {reviewCache.delete(owner);refetch();reviewToast(ui,result && result.message || done,bcIcon(7683,"CircleCheckIcon"));},
                error => reviewToast(ui,String(error && error.message || error),bcIcon(6980,"CircleXIcon")));
        }
        const options=[{label:tr("Copy Text"),onPress:() => {
            try { (ui.clipboard || RN.Clipboard).setString(review.comment); } catch (_) { void _; }
            reviewToast(ui,"Review copied",bcIcon(5971,"CopyIcon"));
        }}];
        if (reviewAuth() && !system) {
            if (sender.discordID===me || owner===me || reviewAdmins.has(me)) options.push({label:tr("Delete review"),isDestructive:true,
                onPress:() => confirm(tr("Delete review"),tr("Are you sure you want to delete this review?"),() => mutate("/users/"+owner+"/reviews","DELETE",{reviewid:review.id},"Review deleted"))});
            options.push({label:tr("Report review"),isDestructive:true,
                onPress:() => confirm(tr("Report review"),tr("Are you sure you want to report this review?"),() => mutate("/reports","PUT",{reviewid:review.id},"Review reported"))});
        }
        const title=system ? tr("ReviewDB System Message") : tr("Review by {name}",{name:String(sender.username || "Unknown")});
        if (typeof ui.simpleSheet==="function") try {
            ui.simpleSheet({key:"ReviewOverflow",header:{title,onClose:() => hideReviewSheet(ui,"ReviewOverflow")},options});return;
        } catch (_) { void _; }
        RN.Alert.alert(title,undefined,options.map(option => ({text:option.label,style:option.isDestructive ? "destructive" : "default",onPress:option.onPress}))
            .concat([{text:tr("Cancel"),style:"cancel"}]));
    }
    function ReviewRow(props) {
        const review=props.review, ui=props.ui, styles=props.styles, sender=review.sender;
        const timestamp=review.type!==3 && Number.isFinite(review.timestamp) ? new Date(review.timestamp*1000).toLocaleDateString() : "";
        const badges=(Array.isArray(sender.badges) ? sender.badges.slice(0,8) : []).filter(badge => badge && reviewImage(badge.icon));
        const label=el(RN.View,{style:{flexDirection:"row",alignItems:"center"}},
            el(ui.FormLabel,{text:String(sender.username || "Unknown"),style:styles.text}),
            el(RN.View,{style:{flexDirection:"row",alignItems:"center"}},badges.map((badge,index) =>
                el(RN.Pressable,{key:String(index),style:{marginLeft:4},onPress:() => reviewToast(ui,String(badge.name || ""))},
                    el(RN.Image,{source:{uri:badge.icon,width:16,height:16},style:{width:16,height:16}})))),
            el(ui.FormLabel,{text:timestamp,style:[styles.muted,{marginLeft:5}]}));
        // ReviewDB's be-respectful note is a quiet line above the reviews, not a review of its own.
        if (review.type===3) return el(RN.Pressable,{onLongPress:() => reviewActions(review,props.owner,ui,props.refetch),
            style:{flexDirection:"row",alignItems:"center",gap:8,paddingHorizontal:8,paddingVertical:4}},
            el(bcIcon(10895, "ShieldIcon"),{size:"xs",color:styles.muted.color}),
            el(RN.Text,{style:[styles.muted,{flex:1,fontSize:13}]},review.comment));
        // Every review is a row of one card, with the reviewer's picture (or first letter) like Discord's own lists.
        return el(ui.FormRow,{label,
            subLabel:el(ui.FormSubLabel,{text:review.comment,style:styles.text}),
            leading:reviewImage(sender.profilePhoto) ? el(RN.Image,{style:{height:36,width:36,borderRadius:18},source:{uri:sender.profilePhoto}}) :
                avatarBubble({id:String(sender.discordID || sender.username || "?"),username:String(sender.username || "?")},36),
            onLongPress:() => reviewActions(review,props.owner,ui,props.refetch)});
    }
    let reviewThemeHook, reviewThemeTried=false;
    function ReviewInput(props) {
        const ui=props.ui, styles=props.styles;
        const [text,setText]=React.useState(""), [busy,setBusy]=React.useState(false);
        // Like the style hook, choose once. Retrying missing UI exports must not
        // add a theme hook to an input which already mounted without one.
        if (!reviewThemeTried) {reviewThemeTried=true;reviewThemeHook=typeof ui.theme==="function" ? ui.theme : null;}
        // 352.17 useThemeContext (fn32051) throws outside its Provider. Reviews
        // on a server are not a user profile; keep the hook call but use the
        // standard send color when that optional context is absent.
        let theme=null;
        if (reviewThemeHook) try {theme=reviewThemeHook();} catch (_) { void _; }
        const authenticated=!!reviewAuth(), canSend=authenticated && !busy && text.trim().length>0;
        // Signed out, a button that signs in right here, instead of a box that can't be typed in and points to settings.
        if (!authenticated) {
            const Button=inspectedExport(5776,"Button"), pending=reviewAuthState==="exchanging", label=tr(pending ? "Signing in…" : "Sign in to write a review");
            return el(RN.View,{style:{paddingHorizontal:8,paddingVertical:4}},Button ?
                el(Button,{text:label,size:"md",variant:"secondary",disabled:pending,onPress:authenticateReviews}) :
                el(RN.Pressable,{accessibilityRole:"button",accessibilityLabel:label,disabled:pending,onPress:authenticateReviews,
                    style:{height:40,borderRadius:20,alignItems:"center",justifyContent:"center",backgroundColor:"#4e505899"}},
                    el(RN.Text,{style:[styles.text,{fontWeight:"600"}]},label)));
        }
        const placeholder=tr(props.shouldEdit ? "Tap to edit your review" : "Tap to add a review");
        function send() {
            if (!canSend || !text.trim()) return;
            setBusy(true);
            reviewRequest("/users/"+props.userId+"/reviews","PUT",{comment:text.trim()}).then(result => {
                setText("");props.refetch();reviewToast(ui,result && result.message || "Review posted",bcIcon(7683,"CircleCheckIcon"));
            },error => reviewToast(ui,String(error && error.message || error),bcIcon(6980,"CircleXIcon"))).then(() => setBusy(false));
        }
        const input=ui.TextInput ?
            el(ui.TextInput,{style:[{flex:1,fontSize:16},styles.text],isDisabled:!authenticated,placeholder,placeholderTextColor:styles.placeholder.color,
                value:text,onChange:setText,maxLength:1000}) :
            el(RN.TextInput,{style:[{flex:1,fontSize:16},styles.text],editable:authenticated,placeholder,placeholderTextColor:styles.placeholder.color,
                value:text,onChangeText:setText,maxLength:1000});
        const color=theme && theme.primaryColor || "#5865f2";
        return el(RN.View,{style:{flexDirection:"row",alignItems:"center",gap:8,paddingHorizontal:8,paddingVertical:4}},
            el(RN.View,{style:{flex:1}},input),
            el(RN.Pressable,{accessibilityRole:"button",accessibilityLabel:tr(props.shouldEdit ? "Update review" : "Send review"),disabled:!canSend,onPress:send,
                style:{minHeight:40,minWidth:40,borderRadius:999,alignItems:"center",justifyContent:"center",backgroundColor:color,opacity:canSend ? 1 : 0.25}},
                ui.Send ? el(ui.Send,{size:"sm",color:"#ffffff"}) : el(RN.Text,{style:{color:"#ffffff",fontWeight:"700"}},">")));
    }
    function ReviewSection(props) {
        useReviews();
        const ui=reviewUI(), styles=useReviewStyles(ui), userId=props.userId;
        const [reviews,setReviews]=React.useState(null), [generation,reload]=React.useState(0), [error,setError]=React.useState("");
        const valid=typeof userId==="string" && /^\d{17,20}$/.test(userId);
        React.useEffect(() => {
            let live=true;
            if (!enabled("reviewDB") || !valid) return;
            setReviews(null);setError("");loadReviewAdmins();
            reviewsFor(userId,generation>0).then(list => {if (live) setReviews(list);},failure => {
                if (live) {setReviews(null);setError(String(failure && failure.message || failure).slice(0,512));}
            });
            return () => {live=false;};
        },[userId,generation,settings.reviewDB]);
        const Card=props.standalone ? RN && RN.View : ui.Card;
        if (!enabled("reviewDB") || !valid || !RN || !Card || !ui.FormRow) return null;
        const list=reviews || [], me=currentId();
        const shown=settings.reviewWarning ? list : list.filter(review => review.type!==3);
        const refetch=() => {reviewCache.delete(userId);reload(n => n+1);};
        const rows=error ? el(RN.View,{style:{gap:8}},
            el(RN.Text,{accessibilityRole:"alert",style:styles.text},tr("Couldn't load reviews: {problem}",{problem:error})),
            reviewRetry(refetch)) :
            reviews===null ? el(RN.Text,{accessibilityLiveRegion:"polite",style:[styles.muted,{paddingHorizontal:8,paddingVertical:4}]},tr("Loading reviews…")) :
            !shown.length ? el(RN.Text,{style:[styles.muted,{paddingHorizontal:8,paddingVertical:4}]},tr("No reviews yet.")) :
            el(RN.View,null,shown.map((review,index) => el(React.Fragment,{key:(review.id==null ? "" : String(review.id))+":"+index},
                index && review.type!==3 && shown[index-1].type!==3 ? el(RN.View,{style:[{height:1,marginLeft:56},styles.divider]}) : null,
                el(ReviewRow,{review,owner:userId,ui,styles,refetch}))));
        return el(RN.View,{style:[styles.card]},
            el(Card,props.standalone ? {accessibilityLabel:tr("Reviews")} : {title:tr("Reviews")},
                el(RN.View,{style:{gap:8}},rows),
                el(ReviewInput,{userId,ui,styles,refetch,shouldEdit:list.some(review => review.type!==3 && review.sender.discordID===me)})));
    }
    // Discord's own small secondary button (Button 5282), or a themed pill if it hasn't loaded.
    function reviewRetry(onPress) {
        const Button=inspectedExport(5776,"Button");
        if (Button) return el(RN.View,{style:{alignSelf:"flex-start"}},
            el(Button,{text:tr("Retry"),size:"sm",variant:"secondary",accessibilityLabel:tr("Retry reviews"),onPress}));
        return el(RN.Pressable,{accessibilityRole:"button",accessibilityLabel:tr("Retry reviews"),onPress,
            style:{alignSelf:"flex-start",paddingHorizontal:16,height:32,borderRadius:16,justifyContent:"center",backgroundColor:"#4e505899"}},
            el(RN.Text,{style:{color:"#ffffff",fontWeight:"600"}},tr("Retry")));
    }
    function ReviewSheet(props) {
        useLanguage();
        const ui=reviewUI();
        return el(ui.ActionSheet,{header:ui.Header ? el(ui.Header,{title:tr("Reviews"),trailing:ui.Close ? el(ui.Close,{onPress:() => hideReviewSheet(ui,props.sheetKey)}) : undefined}) : undefined},
            el(RN.View,null,el(RN.ScrollView,{style:{gap:12,marginBottom:12}},el(ReviewSection,{userId:props.userId,standalone:true}))));
    }
    function openReviewSheet(userId) {
        if (!enabled("reviewDB") || !React || !RN || typeof userId!=="string" || !/^\d{17,20}$/.test(userId)) return;
        const ui=reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet!=="function") { reviewToast(ui,"Reviews are unavailable. Reopen the server menu and try again.",bcIcon(6980,"CircleXIcon")); return; }
        // 4801's NAMED showActionSheet (HBC fn32121) takes an already-created
        // element, then schedules SHOW_ACTION_SHEET through Dispatcher.wait.
        // Reviews are bundled, not lazy imports: avoid openLazy's detached Promise
        // chain entirely. The inspected store (fn31181) accepts "stack".
        const key="BettercordReviews:"+userId;
        try { ui.showSheet({key,content:el(ReviewSheet,{userId,sheetKey:key}),stackingBehavior:"stack"}); }
        catch (error) { reviewToast(ui,tr("Couldn't open reviews: {problem}",{problem:String(error && error.message || error)}),bcIcon(6980,"CircleXIcon")); }
    }
    // Profiles: reviews go in as the LAST card of the profile card stack
    // (after the note). In 352.17 UserProfileNote (14101) is that last card in the normal, bot,
    // tabbed and You-screen layouts, so reviews render directly beneath it.
    function reviewNote(orig,self,args) {
        const tree=orig.apply(self,args), userId=args[0] && args[0].userId;
        if (!React || !RN || !features.reviewDB || typeof userId!=="string") return tree;
        return el(React.Fragment,null,tree,el(ReviewSection,{key:"bettercord-reviews:"+userId,userId}));
    }
    // The server sheet already supplies its native scrolling/presentation context
    // (GuildActionSheet fn60681). Expand content there instead of spawning a second
    // dialog. No detached dispatcher callback, new portal or nested RN ScrollView.
    function ServerReviews(props) {
        useReviews();
        const [open,setOpen]=React.useState(false), ui=reviewUI();
        React.useEffect(() => {setOpen(false);},[props.guildId]);
        if (!enabled("reviewDB") || !RN || !ui.TableRow) return null;
        return el(RN.View,null,
            el(ui.TableRowGroup || RN.View,null,el(ui.TableRow,{label:tr("Reviews"),icon:rowIcon(12004,"ThumbsUpIcon"),arrow:!open,
                accessibilityState:{expanded:open},onPress:() => {if (enabled("reviewDB")) setOpen(value => !value);}})),
            open ? el(ReviewSection,{key:props.guildId,userId:props.guildId,standalone:true}) : null);
    }
    function reviewGuild(orig,self,args) {
        if (React) { useSettings("reviewDB"); useSettings("hideAnything"); }
        const props=args[0] || {}, guild=props.guild, ui=reviewUI();
        if (!enabled("reviewDB") || !React || !RN || !guild || !/^\d{17,20}$/.test(guild.id) || !ui.TableRow) return React ? el(orig,props) : orig.apply(self,args);
        // Remove anything: the Reviews row can be removed from the server menu like Discord's own rows.
        if (spotHidden("guild.reviews")) return el(orig,props);
        const row = el(ServerReviews,{key:guild.id,guildId:guild.id});
        return hideEditing() ? hideMarkedRow(row, "guild.reviews") : row;
    }
    // User long-press context menu gets a "Reviews" item.
    function reviewMenu(orig,self,args) {
        const props=args[0], menu=props && props.menu, id=menu && menu.key;
        if (!enabled("reviewDB") || !menu || !Array.isArray(menu.items) || menu.items.length!==3 || typeof id!=="string" || !/^\d{17,20}$/.test(id)) return orig.apply(self,args);
        const next=Array.from(args);
        next[0]=cloneRecord(props, {menu:cloneRecord(menu, {items:menu.items.concat([{label:tr("Reviews"),action:() => openReviewSheet(id)}])})});
        return orig.apply(self,next);
    }
    // Server info (#77, based on ServerInfo by fshin): hold a server icon in the server list and its menu
    // (getGuildsBarGuildMenuItems 17433) gets a Server info row. It opens a sheet that reads everything from Discord's own
    // stores and redraws live: who's online, channels, roles, emojis, stickers, events, boost level with how far the next
    // one is, which friends are there (with their status), the owner, when you joined and copyable details.
    const SERVER_INFO_STORES = [5177, 5526, 5218, 5212, 5236, 5248, 6058, 1388];
    const SERVER_BOOST_LEVELS = [0, 2, 7, 14];
    // Discord's verification levels 0-4, as words.
    function serverVerification(level) { return [tr("None"), tr("Low"), tr("Medium"), tr("High"), tr("Highest")][Math.max(0, Math.min(4, level))]; }
    const SERVER_BADGES = [["VERIFIED", () => tr("Verified")], ["PARTNERED", () => tr("Partner")], ["COMMUNITY", () => tr("Community")], ["DISCOVERABLE", () => tr("Discoverable")]];
    const SERVER_STATUS_RANK = {online:0, streaming:0, dnd:1, idle:2};
    // members counts changes to any store but presence (5207), so a status-only tick skips the friend membership walk.
    const serverInfo = {asked:new Map(), fetched:new Set(), members:0, friendsKey:"", friends:[]};
    function serverStore(id) { const store = inspectedExport(id, "default"); return store && typeof store === "object" ? store : null; }
    function serverCall(store, name, a, b) {
        if (!store || typeof store[name] !== "function") return undefined;
        try { return store[name](a, b); } catch (_) { return undefined; }
    }
    function serverSize(value) {
        if (!value) return 0;
        if (typeof value.length === "number") return value.length;
        if (typeof value.size === "number") return value.size;
        return typeof value === "object" ? Object.keys(value).length : 0;
    }
    // 1284 -> "1,284" in the language Bettercord is shown in, when Hermes has Intl; plain digits otherwise.
    function serverNumber(n) {
        if (typeof n !== "number" || !isFinite(n)) return "\u2014";
        try { const text = n.toLocaleString(uiLanguage()); if (typeof text === "string" && /\d/.test(text)) return text; } catch (_) { void _; }
        return String(Math.round(n));
    }
    // "{n} members" with the number grouped, still using the language's plural form for it.
    function serverCount(n, one, other, vars) { return pl(n, one, other, vars).replace(String(n), serverNumber(n)); }
    function serverDate(ms) {
        if (!isFinite(ms)) return tr("Unavailable");
        try { const text = new Date(ms).toLocaleDateString(uiLanguage(), {year:"numeric", month:"long", day:"numeric"}); if (text) return text; } catch (_) { void _; }
        return backupDate(ms);
    }
    // The largest whole unit since then: "3 years ago", "5 months ago", "12 days ago".
    function serverAge(ms) {
        if (!isFinite(ms)) return "";
        const diff = Math.max(0, Date.now() - ms), day = 86400000;
        if (diff < day) return tr("just now");
        const time = diff >= 365 * day ? pl(Math.floor(diff / (365 * day)), "{n} year", "{n} years") :
            diff >= 30 * day ? pl(Math.floor(diff / (30 * day)), "{n} month", "{n} months") : pl(Math.floor(diff / day), "{n} day", "{n} days");
        return tr("{time} ago", {time});
    }
    function serverIconUri(guild, size) {
        if (guild && typeof guild.icon === "string" && guild.icon.indexOf(SERVER_EDIT_ICON) === 0) return serverEdit.icons.get(guild.icon) || null;
        return guild && typeof guild.icon === "string" && guild.icon ? "https://cdn.discordapp.com/icons/" + guild.id + "/" + guild.icon + ".png?size=" + (size || 128) : null;
    }
    function serverBannerUri(guild) {
        const hash = guild && (guild.banner || guild.splash);
        return typeof hash === "string" && hash ? "https://cdn.discordapp.com/" + (guild.banner ? "banners/" : "splashes/") + guild.id + "/" + hash + ".png?size=600" : null;
    }
    function serverAcronym(name) {
        const words = String(name || "?").trim().split(/\s+/).filter(Boolean);
        return (words.length > 1 ? words.slice(0, 3).map(w => w[0]).join("") : String(name || "?").slice(0, 2)).toUpperCase();
    }
    // Boost level and how far the next one is: {level, boosts, next, need, share}.
    function serverBoost(guild) {
        const boosts = Math.max(0, Number(guild && guild.premiumSubscriberCount) || 0);
        let level = Math.max(0, Math.min(3, Number(guild && guild.premiumTier) || 0));
        if (!level) for (let i = 3; i > 0; i--) if (boosts >= SERVER_BOOST_LEVELS[i]) { level = i; break; }
        if (level >= 3) return {level, boosts, next:0, need:0, share:1};
        const from = SERVER_BOOST_LEVELS[level], to = SERVER_BOOST_LEVELS[level + 1];
        return {level, boosts, next:level + 1, need:Math.max(1, to - boosts), share:Math.max(0, Math.min(1, (boosts - from) / (to - from)))};
    }
    function serverFeature(guild, name) {
        const list = guild && guild.features;
        try { return !!list && (typeof list.has === "function" ? list.has(name) : Array.isArray(list) && list.indexOf(name) >= 0); } catch (_) { return false; }
    }
    // Everything the sheet shows, read once per render from Discord's stores. A store that isn't there leaves its part out.
    function serverSnapshot(guildId) {
        const guild = serverCall(serverStore(5115), "getGuild", guildId);
        if (!guild) return null;
        const counts = serverStore(5622), members = serverStore(5156), channels = serverCall(serverStore(5174), "getChannels", guildId) || {};
        const textCount = serverSize(channels.SELECTABLE), voiceCount = serverSize(channels.VOCAL);
        const roles = serverCall(serverStore(5150), "getNumRoles", guildId);
        const events = serverCall(serverStore(5872), "getGuildScheduledEventsForGuild", guildId);
        const me = currentUser(), joined = serverCall(members, "getSelfMemberJoinedAt", guildId);
        const memberCount = serverCall(counts, "getMemberCount", guildId), online = serverCall(counts, "getOnlineCount", guildId);
        return {guild, id:guildId, name:guild.name || "", description:typeof guild.description === "string" ? guild.description.trim() : "",
            members:typeof memberCount === "number" ? memberCount : typeof guild.memberCount === "number" ? guild.memberCount : null,
            online:typeof online === "number" ? online : null,
            text:textCount, voice:voiceCount, channels:textCount + voiceCount,
            // Discord counts @everyone as a role; nobody thinks of it as one.
            roles:typeof roles === "number" ? Math.max(0, roles - 1) : null,
            emojis:serverSize(serverCall(serverStore(6119), "getGuildEmojis", guildId)),
            stickers:serverSize(serverCall(serverStore(6160), "getStickersByGuildId", guildId)),
            events:Array.isArray(events) ? events.length : 0,
            boost:serverBoost(guild), created:snowflakeMs(guildId),
            joined:joined && typeof joined.getTime === "function" ? joined.getTime() : typeof joined === "number" ? joined : NaN,
            ownerId:typeof guild.ownerId === "string" ? guild.ownerId : null, mine:!!(me && guild.ownerId === me.id),
            vanity:typeof guild.vanityURLCode === "string" && guild.vanityURLCode ? guild.vanityURLCode : "",
            verification:Number(guild.verificationLevel) || 0, locale:typeof guild.preferredLocale === "string" ? guild.preferredLocale : "",
            badges:SERVER_BADGES.filter(entry => serverFeature(guild, entry[0])).map(entry => entry[1]())};
    }
    function serverRank(status) { const rank = SERVER_STATUS_RANK[status]; return rank == null ? 3 : rank; }
    // Your friends who are members, online ones first, each with their status and server nickname. Who's here (one
    // getMember per friend) only changes with the member, user or friend stores, so it's kept, sorted by name, until
    // one of them changes; a presence tick (up to ~3/s) just re-reads their statuses and stable-sorts by rank
    // (1.63 ms -> 70 us for 300 friends, 60 here).
    function serverFriends(guildId) {
        const ids = serverCall(serverStore(5186), "getFriendIDs") || [], members = serverStore(5156), presence = serverStore(5623);
        if (!members || !ids.length) return [];
        const key = guildId + ":" + ids.length + ":" + serverInfo.members;
        let list = serverInfo.friends;
        if (serverInfo.friendsKey !== key) {
            list = [];
            for (let i = 0; i < ids.length; i++) {
                const id = ids[i], member = serverCall(members, "getMember", guildId, id);
                if (!member) continue;
                const user = userStore && serverCall(userStore, "getUser", id) || {id};
                list.push({id, user, name:String(member.nick || user.globalName || user.global_name || user.username || id)});
            }
            list.sort((a, b) => a.name.localeCompare(b.name));
            serverInfo.friendsKey = key; serverInfo.friends = list;
        }
        const out = new Array(list.length);
        for (let i = 0; i < list.length; i++) {
            const f = list[i], status = serverCall(presence, "getStatus", f.id) || "offline";
            out[i] = {id:f.id, user:f.user, name:f.name, status, rank:serverRank(status), at:i};
        }
        return out.sort((a, b) => a.rank - b.rank || a.at - b.at);
    }
    // Asks Discord once every few minutes which of your friends are members (the request its own member list makes).
    function serverAskFriends(guildId) {
        if (!settings.serverInfoFriends) return false;
        const last = serverInfo.asked.get(guildId) || 0, ids = serverCall(serverStore(5186), "getFriendIDs") || [];
        if (!ids.length || Date.now() - last < 5 * 60000) return false;
        const actions = serverStore(6635);
        if (!actions || typeof actions.requestMembersById !== "function") return false;
        if (serverInfo.asked.size >= 64) serverInfo.asked.clear();
        serverInfo.asked.set(guildId, Date.now());
        try { for (let i = 0; i < ids.length; i += 100) actions.requestMembersById(guildId, ids.slice(i, i + 100)); return true; } catch (_) { return false; }
    }
    // The owner isn't always loaded; Discord's own getUser (8579) fetches them once and adds them to UserStore.
    function serverOwner(snap) {
        if (!snap.ownerId) return null;
        const user = userStore && serverCall(userStore, "getUser", snap.ownerId);
        if (!user && !serverInfo.fetched.has(snap.ownerId)) {
            if (serverInfo.fetched.size >= 64) serverInfo.fetched.clear();
            serverInfo.fetched.add(snap.ownerId);
            const getUser = inspectedExport(7862, "getUser");
            if (typeof getUser === "function") Promise.resolve().then(() => getUser(snap.ownerId)).catch(() => {});
        }
        const member = serverCall(serverStore(5156), "getMember", snap.id, snap.ownerId);
        return {id:snap.ownerId, user, name:member && member.nick || user && (user.globalName || user.global_name || user.username) || null,
            handle:user && user.username ? "@" + user.username : "", status:serverCall(serverStore(5623), "getStatus", snap.ownerId) || null};
    }
    function serverOpenProfile(userId, guildId) {
        const show = inspectedExport(5813, "default");
        if (typeof show !== "function" || !userId) return;
        haptic("SELECTION");
        try { show({userId, guildId}); } catch (_) { void _; }
    }
    function serverCopy(text, toast) {
        const ui = reviewUI();
        try { (ui.clipboard || RN.Clipboard).setString(text); } catch (_) { return; }
        haptic("SELECTION");
        reviewToast(ui, toast, bcIcon(5971, "CopyIcon"));
    }
    // Redraws when any store it reads changes, at most about three times a second (presence changes all the time).
    function useServerStores(guildId) {
        const [, tick] = React.useState(0);
        React.useEffect(() => {
            let pending, live = true;
            const bump = () => { if (pending !== undefined || !live) return; pending = later(() => { pending = undefined; if (live) tick(n => n + 1); }, 300, false); };
            const changed = () => { serverInfo.members++; bump(); }, presence = serverStore(5623);
            const stores = SERVER_INFO_STORES.map(serverStore).filter(store => store && typeof store.addChangeListener === "function");
            const listen = store => store === presence ? bump : changed;
            stores.forEach(store => { try { store.addChangeListener(listen(store)); } catch (_) { void _; } });
            serverInfo.members++;
            return () => { live = false; stores.forEach(store => { try { store.removeChangeListener(listen(store)); } catch (_) { void _; } });
                if (pending !== undefined && global.clearTimeout) global.clearTimeout(pending); };
        }, [guildId]);
    }
    const SERVER_INFO_DARK = {banner:{height:112, backgroundColor:"#4e50584d"}, ring:{borderColor:"#232428", backgroundColor:"#2b2d31"},
        card:{backgroundColor:"#97979f1f", borderRadius:16, paddingHorizontal:16, paddingVertical:14, gap:10},
        tile:{flexGrow:1, flexBasis:"30%", minWidth:96, backgroundColor:"#97979f1f", borderRadius:16, paddingHorizontal:12, paddingVertical:12, gap:4},
        chip:{flexDirection:"row", alignItems:"center", gap:4, paddingHorizontal:8, paddingVertical:3, borderRadius:10, backgroundColor:"#4e50584d"},
        acronym:{backgroundColor:"#5865f2"}};
    function useServerInfoStyles() {
        return useThemed("serverInfo", c => ({banner:cloneRecord(SERVER_INFO_DARK.banner, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            ring:{borderColor:c.MOBILE_ACTIONSHEET_BACKGROUND || c.BACKGROUND_BASE_LOW, backgroundColor:c.CARD_BACKGROUND_DEFAULT},
            // The sheet itself is CARD_BACKGROUND_DEFAULT, so cards on it take the subtle tint that shows on any surface.
            card:cloneRecord(SERVER_INFO_DARK.card, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            tile:cloneRecord(SERVER_INFO_DARK.tile, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            chip:cloneRecord(SERVER_INFO_DARK.chip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            acronym:{backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}}), SERVER_INFO_DARK);
    }
    function serverText(value, variant, color, fallback, extra) {
        const Text = inspectedExport(5762, "Text");
        return Text ? el(Text, Object.assign({variant, color}, extra), value) : el(RN.Text, Object.assign({style:fallback}, extra), value);
    }
    function serverBoostIcon(level) {
        return level >= 3 ? bcIcon(14203, "BoostTier3Icon") : level === 2 ? bcIcon(18519, "BoostTier2Icon") : bcIcon(13616, "BoostTier1Icon");
    }
    // The top of the sheet: banner, the server's icon over it, name, badges, description and who's online.
    function serverHero(s, snap) {
        const icon = serverIconUri(snap.guild, 160), banner = serverBannerUri(snap.guild);
        const dot = (color, label) => el(RN.View, {key:label, style:{flexDirection:"row", alignItems:"center", gap:6}},
            el(RN.View, {style:{width:10, height:10, borderRadius:5, backgroundColor:color}}),
            serverText(label, "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14}));
        // A server without a banner starts with its icon, not an empty grey block.
        const art = banner && RN.Image;
        return el(RN.View, {key:"hero"},
            art ? el(RN.View, {style:[s.banner, {borderRadius:16, overflow:"hidden"}]},
                el(RN.Image, {source:{uri:banner}, style:{width:"100%", height:"100%"}, resizeMode:"cover"})) : null,
            el(RN.View, {style:{paddingHorizontal:art ? 16 : 4, marginTop:art ? -40 : 0, gap:8}},
                popIn("icon:" + snap.id, el(RN.View, {style:[s.ring, {width:84, height:84, borderRadius:28, borderWidth:4, overflow:"hidden", alignItems:"center", justifyContent:"center"}]},
                    icon && RN.Image ? el(RN.Image, {source:{uri:icon}, style:{width:76, height:76}}) :
                        el(RN.View, {style:[s.acronym, {width:76, height:76, alignItems:"center", justifyContent:"center"}]},
                            el(RN.Text, {style:{color:"#ffffff", fontSize:24, fontWeight:"700"}}, serverAcronym(snap.name))))),
                serverText(snap.name, "heading-xl/bold", "text-strong", {color:"#f2f3f5", fontSize:22, fontWeight:"700"}, {numberOfLines:2, selectable:true}),
                snap.badges.length ? el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}}, snap.badges.map(label =>
                    el(RN.View, {key:label, style:s.chip}, el(bcIcon(7683, "CircleCheckIcon"), {size:"xxs"}),
                        serverText(label, "text-xs/semibold", "text-strong", {color:"#f2f3f5", fontSize:12, fontWeight:"600"})))) : null,
                snap.description ? serverText(snap.description, "text-sm/medium", "text-default", {color:"#dbdee1", fontSize:14}, {selectable:true}) : null,
                el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:16}},
                    snap.online != null ? dot(STATUS_HEX.online, tr("{count} online", {count:serverNumber(snap.online)})) : null,
                    snap.members != null ? dot(STATUS_HEX.offline, serverCount(snap.members, "{n} member", "{n} members")) : null)));
    }
    // A grid of what's in the server; parts Discord hasn't loaded are left out rather than shown as zero. Boosts have
    // their own card below, with the level and a bar.
    function serverTiles(s, snap) {
        const tile = (key, Icon, value, label, sub) => el(RN.View, {key, style:s.tile, accessible:true, accessibilityLabel:label + ": " + serverNumber(value)},
            el(Icon, {size:"sm"}),
            serverText(serverNumber(value), "heading-lg/bold", "text-strong", {color:"#f2f3f5", fontSize:20, fontWeight:"700"}),
            serverText(label, "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12}, {numberOfLines:1}),
            sub ? serverText(sub, "text-xxs/medium", "text-muted", {color:"#949ba4", fontSize:12}, {numberOfLines:1}) : null);
        const tiles = [
            snap.channels ? tile("channels", bcIcon(17968, "HashmarkIcon"), snap.channels, tr("Channels"), tr("{text} text, {voice} voice", {text:snap.text, voice:snap.voice})) : null,
            snap.roles != null ? tile("roles", bcIcon(9235, "ShieldUserIcon"), snap.roles, tr("Roles")) : null,
            tile("emojis", bcIcon(9528, "ReactionIcon"), snap.emojis, tr("Emojis")),
            tile("stickers", bcIcon(10965, "StickerIcon"), snap.stickers, tr("Stickers")),
            snap.events ? tile("events", bcIcon(9278, "CalendarIcon"), snap.events, tr("Events")) : null];
        return el(RN.View, {key:"tiles", style:{flexDirection:"row", flexWrap:"wrap", gap:8}}, tiles.filter(Boolean));
    }
    // Boost level, with a bar to the next one.
    function serverBoostCard(s, snap) {
        const b = snap.boost, Icon = serverBoostIcon(b.level);
        return el(RN.View, {key:"boost", style:s.card, accessible:true},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:12}},
                el(Icon, {size:"md"}),
                el(RN.View, {style:{flex:1, gap:2}},
                    serverText(b.level ? tr("Level {level}", {level:b.level}) : tr("No boost level yet"), "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                    serverText(serverCount(b.boosts, "{n} boost", "{n} boosts"), "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14}))),
            el(BettercordProgress, {key:"bar", value:b.share}),
            serverText(b.next ? pl(b.need, "{n} more boost for Level {level}", "{n} more boosts for Level {level}", {level:b.next}) : tr("Highest level reached"),
                "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12}));
    }
    function ServerInfoSheet(props) {
        useSettings("serverInfo"); useServerStores(props.guildId); useLanguage();
        const ui = reviewUI(), s = useServerInfoStyles(), guildId = props.guildId;
        const [looking, setLooking] = React.useState(false), [all, setAll] = React.useState(false);
        React.useEffect(() => {
            if (!serverAskFriends(guildId)) return undefined;
            setLooking(true);
            const timer = later(() => setLooking(false), 2500, false);
            return () => { if (timer !== undefined && global.clearTimeout) global.clearTimeout(timer); };
        }, [guildId]);
        const snap = serverSnapshot(guildId);
        const header = ui.Header ? el(ui.Header, {title:tr("Server info"), trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, props.sheetKey)}) : undefined}) : undefined;
        if (!snap) return el(ui.ActionSheet || RN.View, {header}, el(RN.View, {style:{padding:24}},
            serverText(tr("This server isn't available right now."), "text-md/medium", "text-muted", {color:"#949ba4", fontSize:16})));
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, friends = serverFriends(guildId), owner = serverOwner(snap);
        const shown = all ? friends : friends.slice(0, 5), ring = s.ring.borderColor;
        const friendRow = friend => Row ? el(Row, {key:friend.id, label:friend.name,
            subLabel:friend.user.username && friend.user.username !== friend.name ? "@" + friend.user.username : undefined,
            icon:avatarBubble(friend.user, 32, friend.status, ring), arrow:true, onPress:() => serverOpenProfile(friend.id, guildId)}) : null;
        const friendsTitle = friends.length ? serverCount(friends.length, "{n} friend here", "{n} friends here") :
            tr(looking ? "Looking for friends\u2026" : "None of your friends are here");
        // Rows you can tap to copy carry Discord's copy icon, so it shows without a note at the bottom.
        const detail = (key, label, value, id, name, onPress) => Row ? el(Row, {key, label:tr(label), subLabel:value, icon:rowIcon(id, name), onPress,
            trailing:onPress ? el(bcIcon(5971, "CopyIcon"), {size:"sm"}) : undefined}) : null;
        const body = [
            serverHero(s, snap),
            serverTiles(s, snap),
            serverBoostCard(s, snap),
            // With friends here, the title counts them and the rows are them; the summary row only stays to say there are none.
            el(Group, {key:"friends", title:friends.length ? friendsTitle : tr("Friends")},
                !friends.length && Row ? el(Row, {key:"summary", label:friendsTitle, icon:rowIcon(5956, "FriendsIcon"),
                    subLabel:!settings.serverInfoFriends ? tr("Only friends Discord has already loaded show here.") : undefined}) : null,
                shown.map(friendRow),
                friends.length > 5 && Row ? el(Row, {key:"more", label:all ? tr("Show fewer") : tr("Show all {n}", {n:friends.length}), arrow:!all,
                    onPress:() => { animateLayout(); haptic("SELECTION"); setAll(v => !v); }}) : null),
            owner && Row ? el(Group, {key:"owner", title:tr("Owner")},
                el(Row, {key:"owner", label:snap.mine ? tr("You own this server") : owner.name || tr("Loading\u2026"), subLabel:snap.mine ? undefined : owner.handle || undefined,
                    icon:owner.user ? avatarBubble(owner.user, 32, owner.status, ring) : rowIcon(10656, "CrownIcon"), arrow:!snap.mine,
                    trailing:el(bcIcon(10656, "CrownIcon"), {size:"sm", color:"#f0b232"}),
                    onPress:snap.mine ? undefined : () => serverOpenProfile(owner.id, guildId)})) : null,
            el(Group, {key:"details", title:tr("Details")},
                detail("created", "Created", serverDate(snap.created) + " \u00b7 " + serverAge(snap.created), 9278, "CalendarIcon"),
                isFinite(snap.joined) ? detail("joined", "You joined", serverDate(snap.joined) + " \u00b7 " + serverAge(snap.joined), 5961, "UserPlusIcon") : null,
                snap.vanity ? detail("vanity", "Invite link", "discord.gg/" + snap.vanity, 5967, "LinkIcon", () => serverCopy("https://discord.gg/" + snap.vanity, "Link copied")) : null,
                detail("verification", "Verification", serverVerification(snap.verification), 10895, "ShieldIcon"),
                snap.locale ? detail("locale", "Language", languageName(snap.locale), 9225, "GlobeEarthIcon") : null,
                detail("id", "Server ID", snap.id, 11485, "IdIcon", () => serverCopy(snap.id, "Server ID copied")))];
        const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:20}}, body.filter(Boolean));
        // Discord's own long sheets (channel picker, forum tags) pass scrollable and scroll with the sheet's
        // BottomSheetScrollView (6584). A plain RN ScrollView fought the sheet's drag: swiping up either scrolled the
        // page or dragged the sheet, and the sheet couldn't be pulled down from the middle of the page.
        const Scroll = inspectedExport(6996, "BottomSheetScrollView");
        return Scroll ? el(ui.ActionSheet || RN.View, {header, scrollable:true}, el(Scroll, null, content)) :
            el(ui.ActionSheet || RN.View, {header}, RN.ScrollView ? el(RN.ScrollView, null, content) : content);
    }
    function openServerInfo(guildId) {
        if (!enabled("serverInfo") || !React || !RN || typeof guildId !== "string") return;
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function") { reviewToast(ui, "Server info is unavailable right now.", bcIcon(6980, "CircleXIcon")); return; }
        const key = "BettercordServerInfo:" + guildId;
        try { ui.showSheet({key, content:el(ServerInfoSheet, {guildId, sheetKey:key}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // The server icon's hold menu: Server info goes last, after Discord's own rows, in the same shape.
    function serverInfoMenu(orig, self, args) {
        const items = orig.apply(self, args), guildId = args[0] == null ? null : String(args[0]);
        if (!enabled("serverInfo") || !Array.isArray(items) || !guildId || !/^\d{17,20}$/.test(guildId)) return items;
        patchHit("serverInfo");
        return items.concat([{IconComponent:bcIcon(5975, "CircleInformationIcon"), label:tr("Server info"), action:() => openServerInfo(guildId)}]);
    }
    // Edit servers locally (#114, based on EditServers by mwittrien): your own name and icon for any server, only on this
    // phone. GuildStore (2090) hands out a copy of the server's record with the name and icon swapped, so everywhere Discord
    // draws a server (the server list, headers, menus, Server info) shows them. The icon becomes a token that
    // AvatarUtils.getGuildIconURL (1417) turns into your picture. Discord's own server settings (8910, 8911, 18678) are given
    // the real store, so a local name or icon can never be saved to the server.
    const SERVER_EDIT_ICON = "bettercord-icon:", SERVER_EDIT_MAX = 500, SERVER_EDIT_NAME = 100, SERVER_EDIT_BYTES = 8 * 1024 * 1024;
    const serverEdits = new Map();
    const serverEdit = {dirty:false, version:0, tokens:new Map(), icons:new Map(), copies:new WeakMap(), lists:null, store:null, orig:null, real:null};
    function serverEditFile(uri) { return typeof uri === "string" && uri.length <= 2048 && /^file:\/\/\/\S*\/bettercord-server-\d{17,20}-\d+\.(png|jpe?g|webp|gif)$/i.test(uri); }
    function serverEditLink(uri) { return typeof uri === "string" && uri.length <= 2048 && /^https:\/\/[^\s"<>]+\.[^\s"<>]+$/i.test(uri); }
    function serverEditName(text) { return typeof text === "string" ? text.replace(/\s+/g, " ").trim().slice(0, SERVER_EDIT_NAME) : ""; }
    // Saved edits, from the settings file or a backup. A backup never brings a picture file from another phone.
    function serverEditClean(raw, fromBackup) {
        const out = new Map();
        if (!raw || typeof raw !== "object" || Array.isArray(raw)) return out;
        Object.keys(raw).slice(0, SERVER_EDIT_MAX).forEach(id => {
            const v = raw[id];
            if (!/^\d{17,20}$/.test(id) || !v || typeof v !== "object") return;
            const name = serverEditName(v.n), icon = serverEditLink(v.i) || !fromBackup && serverEditFile(v.i) ? v.i : "";
            if (name || icon) out.set(id, {name, icon});
        });
        return out;
    }
    function serverEditData(forBackup) {
        const out = {};
        serverEdits.forEach((edit, id) => {
            const icon = forBackup && !serverEditLink(edit.icon) ? "" : edit.icon;
            if (edit.name || icon) out[id] = icon ? {n:edit.name, i:icon} : {n:edit.name};
        });
        return out;
    }
    function serverEditLoad(map) {
        serverEdits.clear();
        map.forEach((edit, id) => serverEdits.set(id, edit));
        serverEditTokens();
    }
    // A fresh token on every change, so Discord's image cache never shows the picture an icon had before.
    function serverEditTokens() {
        serverEdit.version++;
        serverEdit.tokens.clear(); serverEdit.icons.clear(); serverEdit.lists = null;
        serverEdits.forEach((edit, id) => {
            if (!edit.icon) return;
            const token = SERVER_EDIT_ICON + id + ":" + serverEdit.version;
            serverEdit.tokens.set(id, token); serverEdit.icons.set(token, edit.icon);
        });
    }
    function serverEditEmit() {
        const store = serverEdit.store;
        serverEdit.lists = null;
        if (store && typeof store.emitChange === "function") try { store.emitChange(); } catch (_) { void _; }
    }
    function serverEditChanged() { serverEditTokens(); save(); notify("serverEdit"); serverEditEmit(); }
    function serverEditRemoveFile(uri) {
        if (!serverEditFile(uri) || !files || typeof files.removeFile !== "function") return;
        try { Promise.resolve(files.removeFile(decodeURIComponent(uri.replace(/^file:\/\//, "")))).catch(() => {}); } catch (_) { void _; }
    }
    // Saves one server's edit; with nothing left in it, the server goes back to its real name and icon. A picture from the
    // phone that's no longer used is deleted.
    function serverEditSet(id, edit) {
        const old = serverEdits.get(id), name = serverEditName(edit && edit.name);
        const icon = edit && (serverEditLink(edit.icon) || serverEditFile(edit.icon)) ? edit.icon : "";
        if (old && old.icon && old.icon !== icon) serverEditRemoveFile(old.icon);
        if (name || icon) serverEdits.set(id, {name, icon}); else serverEdits.delete(id);
        serverEdit.dirty = true; serverEditChanged();
    }
    function serverEditReset() {
        serverEdits.forEach(edit => serverEditRemoveFile(edit.icon));
        serverEdits.clear(); serverEdit.dirty = true; serverEditChanged();
    }
    // One copy per server record and edit: records are replaced when the server changes, so a copy is never stale, and
    // Discord's memoized rows keep getting the same object.
    function serverEditDisplay(record) {
        if (!record || typeof record !== "object") return record;
        const edit = serverEdits.get(record.id);
        if (!edit) return record;
        const known = serverEdit.copies.get(record);
        if (known && known.v === serverEdit.version) return known.copy;
        const d = Object.getOwnPropertyDescriptors(record), token = serverEdit.tokens.get(record.id);
        if (edit.name) d.name = {value:edit.name, writable:true, enumerable:true, configurable:true};
        if (token) d.icon = {value:token, writable:true, enumerable:true, configurable:true};
        let copy = record;
        try { copy = Object.create(Object.getPrototypeOf(record), d); } catch (_) { void _; }
        serverEdit.copies.set(record, {v:serverEdit.version, copy});
        return copy;
    }
    function serverEditOn() { return serverEdits.size > 0 && enabled("serverEdit"); }
    function serverEditGetGuild(orig, self, args) { const guild = orig.apply(self, args); return serverEditOn() ? serverEditDisplay(guild) : guild; }
    serverEditGetGuild.call1 = (orig, self, id) => { const guild = orig.call(self, id); return serverEditOn() ? serverEditDisplay(guild) : guild; };
    // getGuilds (servers by ID) and getGuildsArray: one swapped list per list Discord hands out, until it or an edit changes.
    // getGuilds() and getGuildsArray() take no argument and are read all over the server list: the no-argument call skips
    // the arguments object and apply (Hermes HBC98: 39.1 -> 19.0 us per 100 calls, 2.05x).
    const serverEditMapHook = (orig, self, args) => serverEditSwap(orig.apply(self, args), false);
    serverEditMapHook.call0 = (orig, self) => serverEditSwap(orig.call(self), false);
    const serverEditArrayHook = (orig, self, args) => serverEditSwap(orig.apply(self, args), true);
    serverEditArrayHook.call0 = (orig, self) => serverEditSwap(orig.call(self), true);
    function serverEditSwap(list, array) {
        if (!list || typeof list !== "object" || !serverEditOn()) return list;
        const cache = serverEdit.lists || (serverEdit.lists = {}), slot = array ? "array" : "map", hit = cache[slot];
        if (hit && hit.source === list && hit.v === serverEdit.version) return hit.out;
        let out = list;
        if (array) { if (Array.isArray(list)) out = list.map(serverEditDisplay); }
        else { out = {}; for (const id in list) out[id] = serverEditDisplay(list[id]); }
        cache[slot] = {source:list, v:serverEdit.version, out};
        return out;
    }
    function serverEditHookStore(exports) {
        const store = exports.default;
        if (!store || typeof store.getGuild !== "function" || serverEdit.store) return exports;
        serverEdit.orig = {getGuild:store.getGuild, getGuilds:store.getGuilds, getGuildsArray:store.getGuildsArray};
        let hooked = hookExport(store, "getGuild", serverEditGetGuild);
        hooked = hookExport(hooked, "getGuilds", serverEditMapHook);
        hooked = hookExport(hooked, "getGuildsArray", serverEditArrayHook);
        serverEdit.store = hooked;
        return hooked === store ? exports : replaceValue(exports, "default", hooked);
    }
    // What Discord's server settings import instead of GuildStore: the same store, answering with the real servers. It may be
    // imported before the hooks are in, so each call looks up the original method then.
    function serverEditRealResult(result) {
        const real = result.default || result;
        if (!real || typeof real.getGuild !== "function") return result;
        if (!serverEdit.real || Object.getPrototypeOf(serverEdit.real) !== real) {
            const facade = Object.create(real);
            ["getGuild", "getGuilds", "getGuildsArray"].forEach(key => {
                facade[key] = function () { const o = serverEdit.orig, fn = o && o[key] || real[key]; return fn.apply(real, arguments); };
            });
            serverEdit.real = facade;
        }
        return result.default ? cloneWith(result, "default", serverEdit.real) : serverEdit.real;
    }
    function serverEditHookAvatars(exports) {
        const utils = exports && exports.default;
        if (!utils || typeof utils.getGuildIconURL !== "function") return exports;
        // Discord 352.17 builds the icon link two ways: getGuildIconURL returns a string, while
        // getGuildIconSource (used by GuildIcon, the server bar and the drawer) builds its own CDN
        // link without calling getGuildIconURL. Both have to turn the token into the picture,
        // otherwise the token becomes a broken CDN link and the tile shows up blank.
        const tokenOf = guild => { const icon = guild && guild.icon; return typeof icon === "string" && icon.indexOf(SERVER_EDIT_ICON) === 0 ? icon : null; };
        // Every server icon drawn goes through these with one argument: it skips the arguments object and apply
        // (Hermes HBC98: 62.5 -> 42.0 us per 100 getGuildIconURL calls, 1.49x; 66.4 -> 45.9 us for getGuildIconSource, 1.36x).
        const urlHook = (orig, self, args) => { const icon = tokenOf(args[0]); return icon ? serverEdit.icons.get(icon) || null : orig.apply(self, args); };
        urlHook.call1 = (orig, self, guild) => { const icon = tokenOf(guild); return icon ? serverEdit.icons.get(icon) || null : orig.call(self, guild); };
        const sourceFor = icon => { const uri = serverEdit.icons.get(icon); return uri ? {uri} : null; };
        const sourceHook = (orig, self, args) => { const icon = tokenOf(args[0]); return icon ? sourceFor(icon) : orig.apply(self, args); };
        sourceHook.call1 = (orig, self, guild) => { const icon = tokenOf(guild); return icon ? sourceFor(icon) : orig.call(self, guild); };
        let hooked = hookExport(utils, "getGuildIconURL", urlHook);
        if (typeof hooked.getGuildIconSource === "function") hooked = hookExport(hooked, "getGuildIconSource", sourceHook);
        return hooked === utils ? exports : replaceValue(exports, "default", hooked);
    }
    function serverEditReal(id) {
        const o = serverEdit.orig, store = serverEdit.store || serverStore(5115);
        try { return o && store ? o.getGuild.call(store, id) : serverCall(store, "getGuild", id) || null; } catch (_) { return null; }
    }
    function serverEditRealList() {
        const o = serverEdit.orig, store = serverEdit.store || serverStore(5115);
        let all = null;
        try { all = o && store && typeof o.getGuilds === "function" ? o.getGuilds.call(store) : serverCall(store, "getGuilds"); } catch (_) { void _; }
        return all && typeof all === "object" ? Object.keys(all).map(id => all[id]).filter(g => g && typeof g.id === "string") : [];
    }
    // The picture a server shows: the edit's, else its real icon (never a token).
    function serverEditIconUri(guild, edit, size) {
        if (edit && edit.icon) return edit.icon;
        const icon = guild && guild.icon;
        return typeof icon === "string" && icon && icon.indexOf(SERVER_EDIT_ICON) !== 0 ? "https://cdn.discordapp.com/icons/" + guild.id + "/" + icon + ".png?size=" + (size || 128) : null;
    }
    // Android's picker, then a copy in Discord's own files (keepLocalCopy), so the icon stays when the original is deleted.
    function serverEditPick(guildId) {
        const pick = inspectedExport(11025, "pick"), keep = inspectedExport(11025, "keepLocalCopy"), types = inspectedExport(11025, "types");
        if (!files || typeof pick !== "function" || typeof keep !== "function") return Promise.reject(new Error("unreadable"));
        return Promise.resolve().then(() => pick({type:[types && types.images || "image/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
            const file = Array.isArray(picked) ? picked[0] : picked;
            if (!file || typeof file.uri !== "string") throw new Error("cancel");
            if (typeof file.size === "number" && file.size > SERVER_EDIT_BYTES) throw new Error("too-large");
            const m = /\.(png|jpe?g|webp|gif)$/i.exec(file.name || "") || /image\/(png|jpe?g|webp|gif)/i.exec(file.type || "");
            const ext = m ? m[1].toLowerCase().replace("jpeg", "jpg") : "png";
            return keep({files:[{uri:file.uri, fileName:"bettercord-server-" + guildId + "-" + Date.now() + "." + ext}], destination:"documentDirectory"});
        }).then(copies => {
            const copy = Array.isArray(copies) ? copies[0] : copies;
            if (!copy || copy.status !== "success" || typeof copy.localUri !== "string") throw new Error("unreadable");
            const uri = copy.localUri.indexOf("file://") === 0 ? copy.localUri : "file://" + copy.localUri;
            if (!serverEditFile(uri)) throw new Error("unreadable");
            return uri;
        });
    }
    const SERVER_EDIT_DARK = {hero:{alignItems:"center", gap:10, paddingVertical:20, paddingHorizontal:16, borderRadius:20, backgroundColor:"#97979f1f"},
        chip:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:4, borderRadius:12, backgroundColor:"#4e50584d"},
        ring:{padding:4, borderRadius:34, backgroundColor:"#2b2d31"}, acronym:{backgroundColor:"#5865f2"}, error:{color:"#f23f43"}};
    function useServerEditStyles() {
        return useThemed("serverEdit", c => ({hero:cloneRecord(SERVER_EDIT_DARK.hero, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            chip:cloneRecord(SERVER_EDIT_DARK.chip, {backgroundColor:c.BACKGROUND_MOD_NORMAL || c.BACKGROUND_MOD_SUBTLE}),
            ring:cloneRecord(SERVER_EDIT_DARK.ring, {backgroundColor:c.MOBILE_ACTIONSHEET_BACKGROUND || c.BACKGROUND_BASE_LOW}),
            acronym:{backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}, error:{color:c.TEXT_FEEDBACK_CRITICAL || "#f23f43"}}), SERVER_EDIT_DARK);
    }
    // A server's icon, or its initials when it has none or the picture won't load.
    function ServerEditIcon(props) {
        const [broken, setBroken] = React.useState(""), s = useServerEditStyles(), size = props.size || 40;
        const uri = props.uri && broken !== props.uri ? props.uri : null;
        const box = {width:size, height:size, borderRadius:Math.round(size * 0.32), overflow:"hidden", alignItems:"center", justifyContent:"center"};
        return uri && RN.Image ? el(RN.Image, {source:{uri}, style:box, accessibilityIgnoresInvertColors:true,
                onError:() => { setBroken(uri); if (props.onError) props.onError(uri); }}) :
            el(RN.View, {style:[box, s.acronym]}, el(RN.Text, {style:{color:"#ffffff", fontSize:Math.round(size * 0.34), fontWeight:"700"}, numberOfLines:1}, serverAcronym(props.name)));
    }
    function serverEditScroll(ui, header, content) {
        const Scroll = inspectedExport(6996, "BottomSheetScrollView");
        return Scroll ? el(ui.ActionSheet || RN.View, {header, scrollable:true}, el(Scroll, null, content)) :
            el(ui.ActionSheet || RN.View, {header}, RN.ScrollView ? el(RN.ScrollView, {keyboardShouldPersistTaps:"handled"}, content) : content);
    }
    // The sheet: the server as it will look at the top, then its name and icon. Nothing changes until Save.
    function ServerEditSheet(props) {
        useSettings("serverEdit");
        useLanguage();
        const ui = reviewUI(), s = useServerEditStyles(), guildId = props.guildId, real = serverEditReal(guildId);
        const saved = serverEdits.get(guildId) || {name:"", icon:""};
        const [name, setName] = React.useState(saved.name), [icon, setIcon] = React.useState(saved.icon);
        const [link, setLink] = React.useState(null), [broken, setBroken] = React.useState(""), [busy, setBusy] = React.useState(false);
        const picked = React.useRef(null);
        if (!picked.current) picked.current = new Set();
        // Pictures picked here but never saved are deleted once the sheet closes.
        React.useEffect(() => () => picked.current.forEach(uri => { const now = serverEdits.get(guildId); if (!now || now.icon !== uri) serverEditRemoveFile(uri); }), [guildId]);
        const close = () => hideReviewSheet(ui, props.sheetKey);
        const header = ui.Header ? el(ui.Header, {title:tr("Edit locally"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : undefined;
        if (!real) return el(ui.ActionSheet || RN.View, {header}, el(RN.View, {style:{padding:24}},
            serverText(tr("This server isn't available right now."), "text-md/medium", "text-muted", {color:"#949ba4", fontSize:16})));
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Button = inspectedExport(5776, "Button");
        const draft = {name:serverEditName(name), icon}, realName = real.name || "", shown = draft.name || realName;
        const uri = serverEditIconUri(real, draft, 160), failed = !!uri && broken === uri;
        const changed = draft.name !== saved.name || draft.icon !== saved.icon, edited = !!(saved.name || saved.icon);
        const pickPhone = () => {
            if (busy) return;
            setBusy(true);
            serverEditPick(guildId).then(next => {
                picked.current.add(next); animateLayout(); haptic("SELECTION");
                setIcon(next); setBroken(""); setLink(null); setBusy(false);
            }, error => {
                setBusy(false);
                if (pickerCancelled(error) || error && error.message === "cancel") return;
                showProblem("Couldn't import", tr(error && error.message === "too-large" ? "That picture is too large. Pick one under 8 MB." : "That file couldn't be opened."));
            });
        };
        const useLink = () => {
            const value = String(link || "").trim();
            if (!serverEditLink(value)) { showProblem("Couldn't use that link", tr("That isn't a picture link. Picture links start with https://.")); return; }
            animateLayout(); haptic("SELECTION"); setIcon(value); setBroken(""); setLink(null);
        };
        const commit = next => { serverEditSet(guildId, next); haptic("SELECTION"); reviewToast(ui, next ? "Saved on this phone" : "Back to the real name and icon", bcIcon(7683, "CircleCheckIcon")); close(); };
        const button = (key, text, onPress, variant, disabled) => Button ? el(Button, {key, text, size:"lg", variant, disabled:!!disabled, onPress}) :
            el(RN.Pressable || RN.View, {key, onPress:disabled ? undefined : onPress, accessibilityRole:"button", accessibilityLabel:text,
                style:{height:48, borderRadius:24, alignItems:"center", justifyContent:"center", backgroundColor:variant === "primary" ? "#5865f2" : "#4e5058", opacity:disabled ? 0.5 : 1}},
                el(RN.Text, {style:{color:"#ffffff", fontWeight:"600"}}, text));
        const linkShown = serverEditLink(icon) ? icon.replace(/^https:\/\//i, "").replace(/[?#].*$/, "") : "";
        const body = [
            el(RN.View, {key:"hero", style:s.hero},
                el(RN.View, {style:s.ring}, el(ServerEditIcon, {key:uri || "none", uri, name:shown, size:84, onError:setBroken})),
                serverText(shown, "heading-lg/bold", "text-strong", {color:"#f2f3f5", fontSize:20, fontWeight:"700", textAlign:"center"}, {numberOfLines:2, style:{textAlign:"center"}}),
                draft.name && draft.name !== realName ? serverText(tr("Real name: {name}", {name:realName}), "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14}, {numberOfLines:1}) : null,
                failed ? serverText(tr("Couldn't load that picture."), "text-sm/semibold", "text-feedback-critical", Object.assign({fontSize:14, fontWeight:"600"}, s.error)) :
                    el(RN.View, {style:s.chip}, el(bcIcon(6820, "LockIcon"), {size:"xxs"}),
                        serverText(tr("Only you see this"), "text-xs/semibold", "text-default", {color:"#dbdee1", fontSize:12, fontWeight:"600"}))),
            el(RN.View, {key:"name", style:{gap:8}},
                groupTitle("nameTitle", "Name"),
                ui.TextInput ? el(ui.TextInput, {value:name, onChange:text => setName(String(text || "")), placeholder:realName, maxLength:SERVER_EDIT_NAME,
                    autoCorrect:false, returnKeyType:"done", accessibilityLabel:tr("Name")}) :
                    el(RN.TextInput, {value:name, onChangeText:setName, placeholder:realName, maxLength:SERVER_EDIT_NAME, style:{fontSize:16, padding:12, color:"#f2f3f5"}})),
            el(RN.View, {key:"icon", style:{gap:8}},
                el(Group, {key:"iconRows", title:tr("Icon")},
                    Row ? el(Row, {key:"phone", label:tr(busy ? "Opening\u2026" : "Choose from your phone"), subLabel:serverEditFile(icon) ? tr("Using a picture from your phone") : tr("PNG, JPG, WebP or GIF, up to 8 MB."),
                        icon:rowIcon(19129, "ImagePlusIcon"), arrow:true, disabled:busy, onPress:pickPhone}) : null,
                    Row ? el(Row, {key:"link", label:tr("Use a link"), subLabel:linkShown || undefined, icon:rowIcon(5967, "LinkIcon"), arrow:link == null,
                        onPress:() => { animateLayout(); haptic("SELECTION"); setLink(link == null ? (serverEditLink(icon) ? icon : "") : null); }}) : null,
                    icon && Row ? el(Row, {key:"real", label:tr("Use the server's icon"), icon:rowIcon(13933, "RefreshIcon"),
                        onPress:() => { animateLayout(); haptic("SELECTION"); setIcon(""); setBroken(""); setLink(null); }}) : null),
                link != null ? inputWithButton(ui, "linkInput", {value:link, placeholder:"https://", autoCapitalize:"none", autoCorrect:false, keyboardType:"url",
                    autoFocus:true, returnKeyType:"done", onSubmitEditing:useLink, accessibilityLabel:tr("Use a link")}, text => setLink(String(text || "")), "Use", useLink, !String(link).trim()) : null),
            el(RN.View, {key:"buttons", style:{gap:10, paddingTop:4}},
                button("save", tr("Save"), () => commit(draft), "primary", !changed || failed),
                edited ? button("reset", tr("Use the real name and icon"), () => commit(null), "secondary") : null)];
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:20}}, body.filter(Boolean)));
    }
    function openServerEdit(guildId) {
        if (!enabled("serverEdit") || !React || !RN || typeof guildId !== "string") return;
        patchHit("serverEdit");
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function") return;
        const key = "BettercordServerEdit:" + guildId;
        try { ui.showSheet({key, content:el(ServerEditSheet, {guildId, sheetKey:key}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // Every server you're in, to pick one to edit, with a search box.
    function ServerPickSheet(props) {
        useSettings("serverEdit");
        useLanguage();
        const ui = reviewUI(), [query, setQuery] = React.useState("");
        const close = () => hideReviewSheet(ui, props.sheetKey);
        const header = ui.Header ? el(ui.Header, {title:tr("Pick a server"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : undefined;
        const words = searchFold(query).split(/\s+/).filter(Boolean), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const list = serverEditRealList().map(guild => ({guild, edit:serverEdits.get(guild.id)}))
            .filter(x => { const hay = searchFold((x.guild.name || "") + " " + (x.edit && x.edit.name || "")); return words.every(w => hay.indexOf(w) >= 0); })
            .sort((a, b) => String(a.edit && a.edit.name || a.guild.name || "").localeCompare(String(b.edit && b.edit.name || b.guild.name || ""))).slice(0, 200);
        const rows = list.map(({guild, edit}) => Row ? el(Row, {key:guild.id, label:edit && edit.name || guild.name || guild.id,
            subLabel:edit && edit.name && edit.name !== guild.name ? tr("Real name: {name}", {name:guild.name}) : undefined,
            icon:el(ServerEditIcon, {uri:serverEditIconUri(guild, edit, 64), name:edit && edit.name || guild.name, size:32}), arrow:true,
            onPress:() => { haptic("SELECTION"); close(); later(() => openServerEdit(guild.id), 250); }}) : null);
        const content = el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:16}},
            ui.TextInput ? el(ui.TextInput, {key:"search", value:query, onChange:text => setQuery(String(text || "")), placeholder:tr("Search servers"), autoCorrect:false}) : null,
            rows.length ? el(Group, {key:"list"}, rows) :
                el(RN.View, {key:"none", style:{padding:24, alignItems:"center"}}, serverText(tr("No servers found"), "text-md/medium", "text-muted", {color:"#949ba4", fontSize:16})));
        return serverEditScroll(ui, header, content);
    }
    function openServerPicker() {
        if (!enabled("serverEdit") || !React || !RN) return;
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function") return;
        try { ui.showSheet({key:"BettercordServerPick", content:el(ServerPickSheet, {sheetKey:"BettercordServerPick"}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // The server icon's hold menu: Edit locally after Discord's own rows (and before Server info).
    function serverEditMenu(orig, self, args) {
        const items = orig.apply(self, args), guildId = args[0] == null ? null : String(args[0]);
        if (!enabled("serverEdit") || !Array.isArray(items) || !guildId || !/^\d{17,20}$/.test(guildId)) return items;
        return items.concat([{IconComponent:bcIcon(10051, "PencilIcon"), label:tr("Edit locally"), action:() => openServerEdit(guildId)}]);
    }
    // Rewrites a component's props before Discord's own render, through memo and forwardRef wrappers.
    // The change runs inside the render, so it may use hooks, and it always runs, so the hook count never changes.
    function propsComponent(component, change) {
        if (typeof component === "function") {
            const patched = function (props, second) {
                const next = change(props), n = arguments.length;
                if (n <= 1) return component.call(this, next);
                if (n === 2) return component.call(this, next, second);
                const args = Array.from(arguments); args[0] = next;
                return component.apply(this, args);
            };
            if (component.displayName) patched.displayName = component.displayName;
            return patched;
        }
        if (component && typeof component === "object" && component.$$typeof) for (const key of ["type", "render"]) {
            const inner = data(component, key);
            if (!inner || typeof inner !== "function" && typeof inner !== "object") continue;
            const patched = propsComponent(inner, change);
            if (patched !== inner) return cloneWith(component, key, patched);
        }
        return component;
    }
    // Unlock app icons: lets you pick any Discord app icon in Settings -> App Icon without Nitro, stops
    // AppIconPremiumManager (18444) from resetting the icon on app state changes, and removes the "Unlock all
    // icons with Nitro" upsell button and "Nitro" section heading on the App Icon screen (16589 / 16590).
    const appIconCache = new WeakMap();
    function appIconObject(icon) {
        if (!enabled("appIcons") || !icon || typeof icon !== "object" || !icon.isPremium) return icon;
        let cached = appIconCache.get(icon);
        if (!cached) appIconCache.set(icon, cached = cloneRecord(icon, {isPremium:false}));
        return cached;
    }
    function appIconsList(orig, self, args) {
        const list = orig.apply(self, args);
        if (enabled("appIcons") && Array.isArray(list)) { patchHit("appIcons"); return list.map(appIconObject); }
        return list;
    }
    function hookAppIconConstants(exports) {
        if (!exports) return exports;
        exports = hookExport(exports, "getIconById", (orig, self, args) => appIconObject(orig.apply(self, args)));
        exports = hookExport(exports, "getIcons", appIconsList);
        exports = hookExport(exports, "getOfficialAlternateIcons", appIconsList);
        return hookExport(exports, "getLimitedAlternateIcons", appIconsList);
    }
    function hookAppIconPremiumManager(exports) {
        const mgr = exports && exports.default;
        if (!mgr) return exports;
        const shouldBlock = () => enabled("appIcons") || (features.appIcons && (status.storage === "waiting" || status.storage === "loading"));
        let patched = hookExport(mgr, "validateAndResetIfNeeded", function (orig, self, args) {
            if (shouldBlock()) { if (enabled("appIcons")) patchHit("appIcons"); return Promise.resolve(); }
            return orig.apply(self, args);
        });
        patched = hookExport(patched, "resetIcon", function (orig, self, args) {
            if (shouldBlock()) { if (enabled("appIcons")) patchHit("appIcons"); return; }
            return orig.apply(self, args);
        });
        return replaceValue(exports, "default", patched);
    }
    function withoutAppIconUpsell(node, depth, UpsellButton, TableRow) {
        if (!node || typeof node !== "object" || depth > 8) return node;
        if (Array.isArray(node)) {
            let changed = false;
            const out = [];
            for (let i = 0; i < node.length; i++) {
                const child = withoutAppIconUpsell(node[i], depth + 1, UpsellButton, TableRow);
                if (child !== node[i]) changed = true;
                if (child !== null) out.push(child);
            }
            return changed ? out : node;
        }
        if (typeof node.type === "function" && (node.type.name === "AppIconRows" || node.type.displayName === "AppIconRows")) {
            try { return withoutAppIconUpsell(node.type(node.props || {}), depth + 1, UpsellButton, TableRow); } catch (_) { void _; }
        }
        if (!node.props) return node;
        if (UpsellButton && (node.type === UpsellButton || node.type && node.type.type === UpsellButton)) return null;
        if (typeof node.props.text === "string" && typeof node.props.onPress === "function" &&
            node.type !== TableRow) return null;
        let props = node.props;
        // AppIconRows (16590) sets title="Nitro" on the alternate icons TableRowGroup when !hasNitro.
        if (typeof props.title === "string" && /nitro/i.test(props.title))
            props = cloneRecord(props, {title:undefined});
        const children = props.children, next = withoutAppIconUpsell(children, depth + 1, UpsellButton, TableRow);
        if (next !== children) {
            if (next === null || Array.isArray(next) && !next.length && props.style && !props.label && !props.icon) return null;
            props = cloneRecord(props, {children:next});
        }
        return props === node.props ? node : React.cloneElement(node, props);
    }
    // Unlock Nitro themes: Discord's gradient themes are a Nitro perk. The capability check (PremiumUtils 4864
    // canUseClientThemes, ProductCatalog 15066 CLIENT_THEMES) says yes for you, the theme picker (16326) is told the themes
    // aren't locked, and ClientThemesBackgroundStore (5032) stops treating a chosen gradient as a preview it throws away.
    // Only this phone changes: a gradient theme is a local look, and nobody else ever sees it.
    function hookThemeBackgroundStore(exports) {
        const themeStore = exports && exports.default;
        if (!themeStore || typeof themeStore !== "object") return exports;
        const overrideGetter = (prop, unlockedVal) => {
            let holder = themeStore, own = null;
            while (holder && !(own = Object.getOwnPropertyDescriptor(holder, prop))) holder = Object.getPrototypeOf(holder);
            if (own && typeof own.get === "function") {
                const get = own.get;
                try {
                    safeDefineProperty(themeStore, prop, {configurable:true, enumerable:false,
                        get() { if (enabled("nitroThemes")) { patchHitOnce("nitroThemes"); return unlockedVal; } return get.call(this); }});
                } catch (e) { dlog("W", "nitroThemes", "getter " + prop + ": " + dlogText(e)); }
            } else if (own && typeof own.value === "function") {
                const fn = own.value;
                try {
                    safeDefineProperty(themeStore, prop, {configurable:true, enumerable:false, writable:true,
                        value() { if (enabled("nitroThemes")) { patchHitOnce("nitroThemes"); return unlockedVal; } return fn.apply(this, arguments); }});
                } catch (e) { dlog("W", "nitroThemes", "method " + prop + ": " + dlogText(e)); }
            }
        };
        overrideGetter("isPreview", false);
        overrideGetter("canUseClientThemes", true);
        overrideGetter("isLocked", false);
        overrideGetter("locked", false);
        return exports;
    }
    // ClientThemesBackgroundStore keeps its own "locked" flag next to isPreview, set from canUseClientThemes when it
    // initializes and recomputed only when UserStore changes (handleUserStoreChange, a syncWith on UserStore 1392). On a
    // cold start that runs before the settings file is read, so the flag stayed locked: with "Same as device" (per-mode
    // theming) the gradientPreset getter then returned nothing, the light and dark mode gradients never showed outside
    // the picker, every pick was treated as a throwaway preview, and reset() cleared it. A UserStore change makes the store
    // read the capability again; it is sent once the settings are read and whenever the switch changes.
    function nitroThemeRecheck() {
        later(() => {
            try { if (userStore && typeof userStore.emitChange === "function") userStore.emitChange(); } catch (_) { void _; }
            try {
                const ts = inspectedExport(5268, "default");
                if (ts && typeof ts.emitChange === "function") ts.emitChange();
            } catch (_) { void _; }
        }, 0);
    }
    // Why the theme fell back to Dark: picking a gradient saves it to your account (saveClientTheme 5260 ->
    // PreloadedUserSettingsActionCreators.updateAsync("appearance") 2049), and Discord's servers drop a gradient an account
    // without Nitro isn't allowed. The next settings sync (USER_SETTINGS_PROTO_UPDATE) or reconnect (CONNECTION_OPEN)
    // then replaced the local copy with the server's, so the gradient vanished and the theme went back to Dark.
    // Now the gradient and its base theme are kept on this phone (nitroThemes in the settings file), stripped from what
    // is sent to Discord, and laid back over every copy of your settings that comes in, before any store reads it.
    // Accounts that really have Nitro are left alone: their gradient syncs like before.
    //
    // Each account keeps its own (users[id]). 1.20.0 kept one for the whole phone, and switching accounts lost it: the
    // CONNECTION_OPEN of the account you switch to reaches the interceptor before UserStore knows that account, so the
    // Nitro check read the account you were leaving, and the first appearance save on an account whose copy had no
    // gradient (Discord saves one while signing in) wrote "no gradient" over the one you picked. The check now reads the
    // account in the payload, and only taking a gradient off (it was there before the change) forgets it.
    //
    // Same theme on every account (accountSwitcherShare): one entry for every account (shared), and the base theme
    // follows you too, on accounts with Nitro as well. Only on this phone.
    const nitroTheme = {attached:false, users:Object.create(null), shared:null, legacy:null};
    const NITRO_THEME_USERS = 50;
    function nitroThemeClean(raw) {
        if (!raw || typeof raw !== "object") return null;
        const preset = Number.isInteger(raw.preset) && raw.preset >= 0 && raw.preset < 1000 ? raw.preset : null;
        const theme = Number.isInteger(raw.theme) && raw.theme >= 0 && raw.theme < 100 ? raw.theme : null;
        return preset == null && theme == null ? null : {preset, theme};
    }
    function nitroThemeSharing() { return !!(features.accountSwitcher && enabled("accountSwitcher") && settings.accountSwitcherShare); }
    function nitroThemeHasAny() { return !!(nitroTheme.shared || nitroTheme.legacy || Object.keys(nitroTheme.users).length); }
    function nitroThemeEntry(userId) {
        if (nitroThemeSharing()) return nitroTheme.shared;
        if (!userId) return null;
        let entry = nitroTheme.users[userId];
        // 1.20.0's one gradient for the phone goes to the first account that signs in after updating.
        if (!entry && nitroTheme.legacy) { entry = nitroTheme.users[userId] = nitroTheme.legacy; nitroTheme.legacy = null; save(); }
        return entry || null;
    }
    function nitroThemeSet(userId, raw) {
        const entry = nitroThemeClean(raw), same = (a, b) => (a && a.preset) === (b && b.preset) && (a && a.theme) === (b && b.theme) && !a === !b;
        if (nitroThemeSharing()) {
            if (same(entry, nitroTheme.shared)) return;
            nitroTheme.shared = entry;
        } else {
            if (!userId || same(entry, nitroTheme.users[userId] || null)) return;
            delete nitroTheme.users[userId];
            if (entry) {
                nitroTheme.users[userId] = entry;
                const ids = Object.keys(nitroTheme.users);
                if (ids.length > NITRO_THEME_USERS) delete nitroTheme.users[ids[0]];
            }
        }
        save();
    }
    function nitroThemeData() {
        const out = {};
        if (Object.keys(nitroTheme.users).length) out.users = Object.assign({}, nitroTheme.users);
        if (nitroTheme.shared) out.shared = nitroTheme.shared;
        if (nitroTheme.legacy) out.legacy = nitroTheme.legacy;
        return out;
    }
    function nitroThemeLoad(loaded) {
        // New saves use nitroThemeData; older ones wrote the data over the nitroThemes switch, so an object there is still read.
        const data = loaded && (loaded.nitroThemeData && typeof loaded.nitroThemeData === "object" ? loaded.nitroThemeData : loaded.nitroThemes);
        if (data && typeof data === "object") {
            if (data.users && typeof data.users === "object")
                Object.keys(data.users).slice(0, NITRO_THEME_USERS).forEach(id => {
                    const entry = nitroThemeClean(data.users[id]);
                    if (entry && /^\d{17,20}$/.test(id)) nitroTheme.users[id] = entry;
                });
            nitroTheme.shared = nitroThemeClean(data.shared);
            nitroTheme.legacy = nitroThemeClean(data.legacy);
        } else if (loaded) {
            const legacy = loaded.nitroTheme;
            nitroTheme.legacy = legacy && Number.isInteger(legacy.preset) ? nitroThemeClean(legacy) : null;
        }
    }
    // Whether the account can use gradients by itself (Nitro). A raw gateway user has premium_type, not premiumType.
    function nitroThemeHasNitro(user) {
        if (!user) return false;
        const record = user.premiumType === undefined && user.premium_type !== undefined ? cloneRecord(user, {premiumType:user.premium_type}) : user;
        try {
            if (typeof premiumOriginal.canUseClientThemes === "function") return !!capability("canUseClientThemes", record);
            const gate = inspectedExport(12183, "canUseClientThemes");
            if (typeof gate === "function") {
                nativeCapabilities++;
                try { return !!gate(record); } finally { nativeCapabilities--; }
            }
        } catch (_) { void _; }
        return record.premiumType === 2;
    }
    // Bettercord keeps this account's look: a gradient unlocked without Nitro, or the look shared to every account.
    function nitroThemeKeeps(user) { return !!user && (nitroThemeSharing() || enabled("nitroThemes") && !nitroThemeHasNitro(user)); }
    // Discord drops a gradient from accounts without Nitro, so for those it's left out of what is sent.
    function nitroThemeStrips(user) { return !!user && enabled("nitroThemes") && !nitroThemeHasNitro(user); }
    function nitroThemeProtoTypes() {
        const A = inspectedExport(1197, "AppearanceSettings"), C = inspectedExport(1197, "ClientThemeSettings"), U = inspectedExport(1228, "UInt32Value");
        return A && C && U && typeof A.create === "function" && typeof C.create === "function" && typeof U.create === "function" ? {A, C, U} : null;
    }
    // A new appearance message: everything the given one had, plus the gradient and theme kept for this account.
    function nitroThemeAppearance(appearance, user) {
        const types = nitroThemeProtoTypes(), entry = types && nitroThemeKeeps(user) ? nitroThemeEntry(user.id) : null;
        if (!entry) return null;
        const gradient = entry.preset != null && (enabled("nitroThemes") || nitroThemeHasNitro(user));
        const theme = typeof entry.theme === "number" && (gradient || nitroThemeSharing());
        if (!gradient && !theme) return null;
        const fields = Object.assign({}, appearance || {});
        if (theme) fields.theme = entry.theme;
        if (gradient) fields.clientThemeSettings = types.C.create({backgroundGradientPresetId:types.U.create({value:entry.preset})});
        try { return types.A.create(fields); } catch (_) { return null; }
    }
    function nitroThemeSettingsType() {
        const types = inspectedExport(1081, "UserSettingsTypes");
        return types && typeof types.PRELOADED_USER_SETTINGS === "number" ? types.PRELOADED_USER_SETTINGS : 1;
    }
    // Flux interceptor (Dispatcher 584): runs before every store, so ThemeStore and ClientThemesBackgroundStore only ever
    // see your look. Returns false so the action always goes on to Discord.
    function nitroThemeIntercept(action) {
        if (!action) return false;
        try {
            if (action.type === "UPDATE_BACKGROUND_GRADIENT_PRESET" && enabled("nitroThemes") && typeof action.presetId === "number") {
                const me = currentUser();
                if (me && !nitroThemeHasNitro(me)) {
                    const prev = nitroThemeEntry(me.id);
                    dlog("I", "nitroThemes", "selected presetId=" + action.presetId + " theme=" + String(prev ? prev.theme : null));
                    nitroThemeSet(me.id, {preset:action.presetId, theme:prev ? prev.theme : null});
                }
                return false;
            }
            if (action.type === "UPDATE_SYNCED_CLIENT_THEME" && enabled("nitroThemes") && action.clientThemeSettings) {
                const me = currentUser();
                const pid = action.clientThemeSettings.backgroundGradientPresetId;
                if (me && typeof pid === "number" && !nitroThemeHasNitro(me)) {
                    const prev = nitroThemeEntry(me.id);
                    nitroThemeSet(me.id, {preset:pid, theme:prev ? prev.theme : null});
                }
                return false;
            }
            if (action.type !== "CONNECTION_OPEN" && action.type !== "USER_SETTINGS_PROTO_UPDATE" || !nitroThemeHasAny()) return false;
            if (action.type === "CONNECTION_OPEN") {
                // The account in the payload: while switching accounts, UserStore still holds the one you're leaving.
                const proto = action.userSettingsProto, user = action.user && action.user.id ? action.user : null;
                if (proto && typeof proto === "object" && user) {
                    const appearance = nitroThemeAppearance(proto.appearance, user);
                    if (appearance) proto.appearance = appearance;
                }
                return false;
            }
            const incoming = action.settings;
            if (!incoming || incoming.type !== nitroThemeSettingsType() || !incoming.proto || typeof incoming.proto !== "object") return false;
            const proto = incoming.proto;
            // A partial update without appearance leaves the appearance already shown alone.
            if (action.partial && !proto.appearance) return false;
            const appearance = nitroThemeAppearance(proto.appearance, currentUser());
            if (!appearance) return false;
            // Never change the proto object itself: for a local edit it is also what gets sent to Discord.
            const PreloadedUserSettings = inspectedExport(1197, "PreloadedUserSettings");
            let copy = null;
            try { copy = PreloadedUserSettings && typeof PreloadedUserSettings.create === "function" ? PreloadedUserSettings.create(cloneRecord(proto, {appearance})) : null; }
            catch (e) { dlog("W", "nitroThemes", "PreloadedUserSettings.create failed: " + dlogText(e)); copy = null; }
            if (!copy) copy = cloneRecord(proto, {appearance});
            dlog("I", "nitroThemes", "applied preset=" + String(appearance && appearance.clientThemeSettings && appearance.clientThemeSettings.backgroundGradientPresetId && appearance.clientThemeSettings.backgroundGradientPresetId.value) + " theme=" + String(appearance && appearance.theme));
            action.settings = cloneRecord(incoming, {proto:copy});
        } catch (_) { void _; }
        return false;
    }
    function nitroThemeAttach(dispatcher) {
        if (nitroTheme.attached || !dispatcher || typeof dispatcher.addInterceptor !== "function") return;
        nitroTheme.attached = true;
        try { dispatcher.addInterceptor(nitroThemeIntercept); } catch (_) { nitroTheme.attached = false; }
    }
    function nitroThemePresetOf(appearance) {
        const themeSettings = appearance && appearance.clientThemeSettings, id = themeSettings && themeSettings.backgroundGradientPresetId;
        return id && typeof id === "object" ? (typeof id.value === "number" ? id.value : null) : typeof id === "number" ? id : null;
    }
    // Every appearance edit goes through updateAsync with a function that changes a copy of your appearance settings.
    // Afterwards, the look in it is kept for this account, and a gradient is left out of what Discord receives when
    // Discord would drop it anyway.
    function nitroThemeUpdateAsync(orig, self, args) {
        const me = currentUser();
        if (args[0] !== "appearance" || typeof args[1] !== "function" || !nitroThemeKeeps(me)) return orig.apply(self, args);
        const change = args[1];
        const next = Array.from(args);
        next[1] = function (appearance) {
            let before = null, beforeTheme;
            try { before = nitroThemePresetOf(appearance); beforeTheme = appearance && appearance.theme; } catch (_) { void _; }
            const result = change.apply(this, arguments);
            try {
                if (appearance && typeof appearance === "object") {
                    const after = nitroThemePresetOf(appearance), saved = nitroThemeEntry(me.id), touched = after != null || before != null || appearance.theme !== beforeTheme;
                    // Only a gradient taken off (it was there before the change) is forgotten: a copy that never had one, like
                    // the one Discord saves as an account signs in, leaves the kept gradient and theme alone.
                    const preset = after != null ? after : before != null ? null : saved ? saved.preset : null;
                    const theme = touched || !saved ? appearance.theme : saved.theme;
                    nitroThemeSet(me.id, preset == null && !nitroThemeSharing() ? null : {preset, theme});
                    if (after != null && nitroThemeStrips(me)) appearance.clientThemeSettings = undefined;
                }
            } catch (_) { void _; }
            return result;
        };
        return orig.apply(self, next);
    }
    // Shows the kept look again without asking Discord: a local partial settings update that the interceptor fills in.
    // Used when the settings file finishes loading after Discord already applied the server's copy.
    function nitroThemeReapply() {
        const me = currentUser();
        if (!nitroTheme.attached || !me || !nitroThemeKeeps(me) || !nitroThemeEntry(me.id)) return;
        try {
            const creators = inspectedExport(5073, "PreloadedUserSettingsActionCreators");
            const current = creators && typeof creators.getCurrentValue === "function" ? creators.getCurrentValue() : null;
            const PreloadedUserSettings = inspectedExport(1197, "PreloadedUserSettings");
            const dispatcher = inspectedExport(572, "default");
            if (!current || !PreloadedUserSettings || !dispatcher) return;
            const proto = PreloadedUserSettings.create({appearance:current.appearance});
            dispatcher.dispatch({type:"USER_SETTINGS_PROTO_UPDATE", local:true, partial:true, settings:{type:nitroThemeSettingsType(), proto}});
        } catch (_) { void _; }
    }
    // Turning the feature off takes the gradients away right here; Discord's own settings show again after the next sync.
    // A shared base theme stays: it belongs to Same theme on every account.
    function nitroThemeTurnedOff() {
        const ids = Object.keys(nitroTheme.users), sharedGradient = nitroTheme.shared && nitroTheme.shared.preset != null;
        if (!ids.length && !nitroTheme.legacy && !sharedGradient) return;
        ids.forEach(id => { delete nitroTheme.users[id]; });
        nitroTheme.legacy = null;
        if (sharedGradient) nitroTheme.shared = nitroThemeClean({preset:null, theme:nitroTheme.shared.theme});
        save();
        try {
            const reset = inspectedExport(17335, "resetBackgroundGradientPreset");
            if (typeof reset === "function") reset();
        } catch (_) { void _; }
    }
    // Same theme on every account turned on: the look this account shows now becomes every account's. Turned off, each
    // account goes back to its own kept look from its next sync.
    function nitroThemeShareChanged(on) {
        if (!on) return;
        const me = currentUser();
        let preset = null, theme = null;
        try {
            const creators = inspectedExport(5073, "PreloadedUserSettingsActionCreators");
            const current = creators && typeof creators.getCurrentValue === "function" ? creators.getCurrentValue() : null;
            const appearance = current && current.appearance;
            if (appearance) { preset = nitroThemePresetOf(appearance); theme = typeof appearance.theme === "number" ? appearance.theme : null; }
        } catch (_) { void _; }
        const own = me && nitroTheme.users[me.id];
        if (preset == null && own) { preset = own.preset; if (own.theme != null) theme = own.theme; }
        nitroTheme.shared = nitroThemeClean({preset, theme});
        save();
    }
    function nitroThemePicker(orig, self, args) {
        useSettings("nitroThemes");
        const props = args[0];
        if (!enabled("nitroThemes") || !props) return orig.apply(self, args);
        const sel = props.themeSelector;
        const fixSel = sel === "upsell";
        if (!fixSel && !props.isNitroGated && !props.locked && !props.isLocked && !props.showUpsell) {
            return orig.apply(self, args);
        }
        patchHit("nitroThemes");
        const patched = Object.assign({}, props);
        if (fixSel) patched.themeSelector = "nitro";
        if ("isNitroGated" in props) patched.isNitroGated = false;
        if ("locked" in props) patched.locked = false;
        if ("isLocked" in props) patched.isLocked = false;
        if ("showUpsell" in props) patched.showUpsell = false;
        const next = Array.from(args); next[0] = patched;
        return orig.apply(self, next);
    }
    function nitroThemeGatedFalse(orig, self, args) {
        if (enabled("nitroThemes")) { patchHitOnce("nitroThemes"); return false; }
        return orig.apply(self, args);
    }
    // Vice City (HexagonCampaign) client theme is gated separately from standard Nitro themes via
    // HexagonCampaignPerkAvailability (module 5218). Unlock only CLIENT_THEME when nitroThemes is on.
    function hookHexagonCampaignTheme(exports) {
        if (!exports || typeof exports !== "object") return exports;
        exports = hookExport(exports, "isHexagonCampaignPerkExpiredForCurrentUser", function(orig, self, args) {
            if (enabled("nitroThemes") && args && args[0] === "client_theme") { patchHitOnce("nitroThemes"); return false; }
            return orig.apply(self, args);
        });
        exports = hookExport(exports, "getHexagonCampaignPerkAvailabilityForCurrentUser", function(orig, self, args) {
            if (enabled("nitroThemes") && args && args[0] === "client_theme") { patchHitOnce("nitroThemes"); return "selectable"; }
            return orig.apply(self, args);
        });
        exports = hookExport(exports, "useHexagonCampaignPerkAvailability", function(orig, self, args) {
            const res = orig.apply(self, args);
            if (enabled("nitroThemes") && args && args[0] === "client_theme") { patchHitOnce("nitroThemes"); return "selectable"; }
            return res;
        });
        exports = hookExport(exports, "useHexagonCampaignPerkAvailabilityIgnoringExperiment", function(orig, self, args) {
            const res = orig.apply(self, args);
            if (enabled("nitroThemes") && args && args[0] === "client_theme") { patchHitOnce("nitroThemes"); return "selectable"; }
            return res;
        });
        return exports;
    }
    function appIconsScreen(orig, self, args) {
        useSettings("appIcons");
        const rendered = orig.apply(self, args);
        return enabled("appIcons") && React ? withoutAppIconUpsell(rendered, 0, inspectedExport(10079, "default"), inspectedExport(6857, "TableRow") || null) : rendered;
    }
    // Remove anything: buttons you never use, removed right where they are. Each removable button is a "spot". Removal mode
    // (hideEdit.on, never saved) marks every spot on screen with a dashed outline and a red X; a tap on the X asks first, then the
    // spot is added to hideAnythingSpots and disappears at once. Bettercord -> Remove anything lists them to bring back.
    // Spots are matched by Discord's own components and icons, never by translated text.
    const HIDE_SPOTS = [
        ["chat.voice", "chat", 12665, "MicrophoneIcon"], ["chat.attach", "chat", 10064, "AttachmentIcon"], ["chat.apps", "chat", 6831, "AppsIcon"],
        ["chat.gift", "chat", 12617, "GiftIcon"], ["dm.call", "dm", 9115, "PhoneCallIcon"], ["dm.video", "dm", 10963, "VideoIcon"],
        ["dm.search", "dm", 7422, "MagnifyingGlassIcon"], ["messages.search", "messages", 7422, "MagnifyingGlassIcon"],
        ["messages.requests", "messages", 7451, "EnvelopeIcon"], ["messages.addFriend", "messages", 5961, "UserPlusIcon"],
        ["messages.newDM", "messages", 10074, "PlusLargeIcon"], ["profile.call", "profile", 9115, "PhoneCallIcon"],
        ["attach.apps", "attach", 6831, "AppsIcon"], ["attach.polls", "attach", 11498, "PollsIcon"], ["attach.photos", "attach", 6812, "ImageIcon"],
        ["you.quests", "you", 14656, "QuestsIcon"], ["you.shop", "you", 13141, "ShopIcon"], ["you.nitro", "you", 8765, "NitroWheelIcon"],
        ["you.questBanner", "you", 6984, "EyeSlashIcon"],
        ["menu.mainProfile", "menu", 7913, "MoreHorizontalIcon"], ["menu.serverProfile", "menu", 7913, "MoreHorizontalIcon"],
        ["menu.nickname", "menu", 7913, "MoreHorizontalIcon"], ["menu.invite", "menu", 7913, "MoreHorizontalIcon"],
        ["menu.ring", "menu", 7913, "MoreHorizontalIcon"], ["menu.copyUsername", "menu", 7913, "MoreHorizontalIcon"],
        ["menu.copyLink", "menu", 7913, "MoreHorizontalIcon"], ["menu.copyId", "menu", 7913, "MoreHorizontalIcon"],
        ["menu.copyInfo", "menu", 7913, "MoreHorizontalIcon"], ["menu.apps", "menu", 7913, "MoreHorizontalIcon"],
        ["menu.shopLook", "menu", 7913, "MoreHorizontalIcon"], ["menu.removeFromGroup", "menu", 7913, "MoreHorizontalIcon"],
        ["menu.ignore", "menu", 7913, "MoreHorizontalIcon"], ["menu.block", "menu", 7913, "MoreHorizontalIcon"],
        ["menu.report", "menu", 7913, "MoreHorizontalIcon"],
        ["profile.guildTag", "profile", 8875, "TagIcon"], ["profile.addFriend", "profile", 5961, "UserPlusIcon"], ["profile.message", "profile", 6796, "ChatIcon"],
        ["profile.activity", "profile", 7924, "GameControllerIcon"], ["profile.wishlist", "profile", 12617, "GiftIcon"],
        ["profile.more", "profile", 7913, "MoreHorizontalIcon"], ["profile.badges", "profile", 9891, "StarIcon"], ["profile.mutuals", "profile", 10799, "ServerIcon"],
        ["profile.discordJoined", "profile", 10569, "ClydeIcon"], ["profile.serverJoined", "profile", 9278, "CalendarIcon"], ["profile.roles", "profile", 9235, "ShieldUserIcon"],
        ["profile.connections", "profile", 19818, "PuzzlePieceIcon"], ["profile.note", "profile", 14719, "PaperIcon"],
        ["server.search", "server", 7422, "MagnifyingGlassIcon"], ["server.invite", "server", 5961, "UserPlusIcon"], ["server.events", "server", 9278, "CalendarIcon"],
        ["guild.community", "guild", 9225, "GlobeEarthIcon"], ["guild.boost", "guild", 10144, "BoostGemIcon"], ["guild.invite", "guild", 5961, "UserPlusIcon"],
        ["guild.notifications", "guild", 9269, "BellIcon"], ["guild.markRead", "guild", 16967, "ChatCheckIcon"], ["guild.channelsRoles", "guild", 20654, "ListBulletsIcon"],
        ["guild.serverProfile", "guild", 10051, "PencilIcon"], ["guild.showAll", "guild", 6986, "EyeIcon"], ["guild.hideMuted", "guild", 6984, "EyeSlashIcon"],
        ["guild.dms", "guild", 7451, "EnvelopeIcon"], ["guild.requests", "guild", 6796, "ChatIcon"], ["guild.report", "guild", 11192, "FlagIcon"],
        ["guild.leave", "guild", 13872, "DoorExitIcon"], ["guild.emoji", "guild", 9528, "ReactionIcon"],
        ["chat.emoji", "chat", 9528, "ReactionIcon"], ["dm.options", "dm", 10750, "SettingsIcon"], ["dm.mute", "dm", 9269, "BellIcon"],
        ["dm.deauthorize", "dm", 13872, "DoorExitIcon"], ["dm.reportSpam", "dm", 11192, "FlagIcon"],
        ["details.search", "details", 7422, "MagnifyingGlassIcon"], ["details.mute", "details", 9269, "BellIcon"], ["details.settings", "details", 10750, "SettingsIcon"],
        ["details.more", "details", 7913, "MoreHorizontalIcon"], ["details.members", "details", 6814, "GroupIcon"], ["details.media", "details", 6812, "ImageIcon"],
        ["details.pins", "details", 10899, "PinIcon"], ["details.links", "details", 5967, "LinkIcon"], ["details.files", "details", 6799, "FolderIcon"],
        ["details.newGroup", "details", 12191, "ChatPlusIcon"], ["profile.pronouns", "profile", 6805, "TextIcon"],
        ["server.memberCount", "server", 6814, "GroupIcon"], ["server.community", "server", 9225, "GlobeEarthIcon"],
        ["guild.icon", "guild", 10799, "ServerIcon"], ["guild.online", "guild", 10686, "UserCircleIcon"], ["guild.members", "guild", 6814, "GroupIcon"],
        ["guild.reviews", "guild", 9891, "StarIcon"], ["guild.serverTag", "guild", 8875, "TagIcon"],
        ["you.status", "you", 6796, "ChatIcon"], ["you.friends", "you", 6814, "GroupIcon"], ["you.orbs", "you", 8769, "OrbsIcon"],
        ["message.reactions", "message", 9528, "ReactionIcon"], ["message.edit", "message", 10051, "PencilIcon"], ["message.reply", "message", 12134, "ArrowAngleLeftUpIcon"],
        ["message.forward", "message", 9086, "ArrowAngleRightUpIcon"], ["message.thread", "message", 6798, "ThreadIcon"], ["message.translate", "message", 9628, "LanguageIcon"], ["message.localEdit", "message", 10051, "PencilIcon"], ["message.viewRaw", "message", 10984, "FileIcon"],
        ["message.copyText", "message", 5971, "CopyIcon"], ["message.markUnread", "message", 10908, "ChatMarkUnreadIcon"], ["message.pin", "message", 10899, "PinIcon"],
        ["message.bookmark", "message", 12142, "BookmarkOutlineIcon"], ["message.reminder", "message", 5980, "ClockIcon"], ["message.apps", "message", 6831, "AppsIcon"],
        ["message.mention", "message", 6815, "AtIcon"], ["message.copyLink", "message", 5967, "LinkIcon"], ["message.copyId", "message", 11485, "IdIcon"],
        ["message.save", "message", 5973, "DownloadIcon"], ["message.copyMedia", "message", 5967, "LinkIcon"], ["message.publish", "message", 6819, "AnnouncementsIcon"],
        ["message.removeEmbeds", "message", 11838, "XSmallBoldIcon"], ["message.removeReactions", "message", 9528, "ReactionIcon"], ["message.report", "message", 11192, "FlagIcon"],
        ["message.delete", "message", 5978, "TrashIcon"], ["message.select", "message", 7683, "CircleCheckIcon"]];
    // Spots that are Discord's own buttons and rows are named with Discord's own message (any language); English if it's missing.
    const DISCORD_SPOTS = {"profile.guildTag":["2QmKZ2", "Server Tag"], "profile.addFriend":["7815ae", "Add Friend"], "profile.message":["zROXEV", "Message"],
        "profile.activity":["chq59f", "Activity"], "profile.wishlist":["7lZ31J", "Wishlist"], "profile.badges":["l6w3Vj", "Badges"],
        "profile.more":["PdRCRg", "More Options"], "profile.mutuals":["4lTDZq", "Mutual Servers"], "profile.roles":["LPJmL/", "Roles"],
        "profile.connections":["3fe7U5", "Connections"], "profile.note":["mQKv+v", "Note (only visible to you)"], "server.search":["5h0QOP", "Search"], "server.invite":["VINpSK", "Invite"],
        "server.events":["tlopTM", "Events"], "guild.community":["K7iRig", "Community Server"], "guild.boost":["Uj0md3", "Boost"], "guild.invite":["VINpSK", "Invite"],
        "guild.notifications":["HcoRu0", "Notifications"], "guild.markRead":["e6RscS", "Mark as Read"], "guild.channelsRoles":["h9mGOP", "Channels & Roles"],
        "guild.serverProfile":["PKQB/H", "Edit Per-server Profile"], "guild.showAll":["FB2ZZV", "Show All Channels"], "guild.hideMuted":["UwOLJO", "Hide Muted Channels"],
        "guild.dms":["KXNTgb", "Allow Direct Messages"], "guild.requests":["7UgSGP", "Allow Message Requests"], "guild.report":["Aen9eh", "Report Server"],
        "guild.leave":["J2TBi3", "Leave Server"], "guild.emoji":["Q60n1E", "Server Emoji"],
        "dm.options":["+1H47t", "Options"], "dm.mute":["w4m945", "Mute"], "dm.deauthorize":["xUqheM", "Deauthorize"], "dm.reportSpam":["HHZmDn", "Report Spam"],
        "details.search":["5h0QOP", "Search"], "details.mute":["w4m945", "Mute"], "details.settings":["3D5yo/", "Settings"], "details.more":["UKOtz+", "More"],
        "details.members":["9Oq93m", "Members"], "details.media":["Aw9+/M", "Media"], "details.pins":["/MoGoB", "Pins"], "details.links":["DFSvTt", "Links"],
        "details.files":["WgVYR/", "Files"], "details.newGroup":["3hF1W4", "New Group"], "profile.pronouns":["+T3RI/", "Pronouns"],
        "server.community":["1g9A/f", "Community"], "guild.serverTag":["2QmKZ2", "Server Tag"], "you.friends":["TdEu5X", "Friends"], "you.orbs":["gGtZpz", "Orbs Balance"]};
    // The profile's ⋯ menu (UserProfileOverflowMenu 13092) labels its items with Discord's own messages; these are their
    // message keys (both states for items that flip, like Block / Unblock). The label Discord shows is matched, in any language.
    const MENU_SPOTS = {"menu.mainProfile":["GISTta"], "menu.serverProfile":["DisZzB"], "menu.nickname":["BGYkaH", "8pOYUE"], "menu.invite":["Sd8Ixw"],
        "menu.ring":["bHa9kN", "ygslb0"], "menu.copyUsername":["y5MwJy"], "menu.copyLink":["WqhZss"], "menu.copyId":["/AXYnE"], "menu.copyInfo":["QvQeLv"],
        "menu.apps":["PHjkRE"], "menu.shopLook":["xNdRDO"], "menu.removeFromGroup":["n5zMI+"], "menu.ignore":["ytCpKs", "8wXU9B"],
        "menu.block":["l4Emac", "XyHpKH"], "menu.report":["wqHXNt", "TbHyMG", "jhJzez"]};
    const MENU_FALLBACK = {"menu.mainProfile":"View Main Profile", "menu.serverProfile":"View Per-server Profile", "menu.nickname":"Add Friend Nickname",
        "menu.invite":"Invite to Server", "menu.ring":"Ring", "menu.copyUsername":"Copy Username", "menu.copyLink":"Copy Link", "menu.copyId":"Copy User ID",
        "menu.copyInfo":"Copy User Info", "menu.apps":"Apps", "menu.shopLook":"Shop This Look", "menu.removeFromGroup":"Remove from Group",
        "menu.ignore":"Ignore", "menu.block":"Block", "menu.report":"Report User Profile"};
    // A message's hold menu (LongPressMessageActionSheet 9978) labels its rows with Discord's own messages; these are their keys
    // (every state for rows that flip, like Pin / Unpin, or that change with the attachment, like Save Image / Video / File).
    const MESSAGE_SPOTS = {"message.edit":["fsBWmS"], "message.reply":["5IEsGx"], "message.forward":["I3ltXO"], "message.thread":["rBIGBL", "39d0Wj"],
        "message.copyText":["JrGD7E"], "message.markUnread":["RpE9k7"], "message.pin":["CvQ18w", "Bse+F/"], "message.bookmark":["tpxJto", "SvXS1Z"],
        "message.reminder":["mJ3P0N", "vrbqs1"], "message.apps":["PHjkRE"], "message.mention":["P8tvKG"], "message.copyLink":["Xrt5Po"], "message.copyId":["zBoHlf"],
        "message.save":["S/xNKV", "JVuuz3", "vbAEaA"], "message.copyMedia":["8xHmxo", "92CPQ+"], "message.publish":["MFGE51"], "message.removeEmbeds":["wUIMqa", "4sxKOb"],
        "message.removeReactions":["ZbtGBm"], "message.report":["n5EBAJ", "+78Pfm"], "message.delete":["xwMqD7"]};
    const MESSAGE_FALLBACK = {"message.edit":"Edit Message", "message.reply":"Reply", "message.forward":"Forward", "message.thread":"Create Thread",
        "message.copyText":"Copy Text", "message.markUnread":"Mark Unread", "message.pin":"Pin Message", "message.bookmark":"Bookmark Message",
        "message.reminder":"Create Reminder", "message.apps":"Apps", "message.mention":"Mention", "message.copyLink":"Copy Message Link", "message.copyId":"Copy Message ID",
        "message.save":"Save Image", "message.copyMedia":"Copy Media Link", "message.publish":"Publish", "message.removeEmbeds":"Remove Embeds",
        "message.removeReactions":"Remove All Reactions", "message.report":"Report to Discord", "message.delete":"Delete Message"};
    // Rows Bettercord adds to that menu, by the key it gives them.
    const MESSAGE_BETTERCORD_ROWS = {"bettercord-translate":"message.translate", "bettercord-local-edit":"message.localEdit", "bettercord-bulk-delete":"message.select", "bettercord-view-raw":"message.viewRaw"};
    // A message in Discord's language (intl 1126), or "" when it isn't there.
    function discordText(hash) {
        try { const m = safeRequire(1113), msg = m && m.t && m.t[hash]; return msg != null && m.intl ? String(m.intl.string(msg) || "") : ""; } catch (_) { return ""; }
    }
    // Rows on Discord's Settings screen and Bettercord's lists (settings.KEY) and switches on Bettercord option pages (row.key) are spots too.
    // Features and Remove anything themselves can't be removed, so there is always a way back.
    // Most setting keys are CONSTANT_CASE, but some of Discord's are plain names ("Stack", "Tag Group", "Form Primitives" under
    // Design Systems), so any key without a comma (the list's separator) counts.
    const HIDE_DYNAMIC = /^(?:settings\.[A-Za-z0-9_][A-Za-z0-9_ .\-]{1,79}|row\.[A-Za-z0-9]{2,60})$/;
    function settingRemovable(key) { return typeof key === "string" && /^[A-Za-z0-9_][A-Za-z0-9_ .\-]{1,79}$/.test(key) && key !== "BETTERCORD_PLUGINS" && key.indexOf("HIDEANYTHING") < 0; }
    const rowLabels = new Map();
    // The English labels of removed switches, saved with the settings so the Remove anything page can name them before
    // their own page has been opened this session.
    function hideRowLabels() {
        const out = {};
        let any = false;
        hiddenSpots().forEach(key => { if (/^row\./.test(key) && rowLabels.has(key.slice(4))) { out[key.slice(4)] = rowLabels.get(key.slice(4)); any = true; } });
        return any ? out : null;
    }
    const HIDE_PLACES = ["chat", "attach", "message", "dm", "details", "messages", "profile", "menu", "server", "guild", "you"];
    const HIDE_SPOT_KEYS = Object.create(null);
    HIDE_SPOTS.forEach(spot => { HIDE_SPOT_KEYS[spot[0]] = spot; });
    // Modules hooked for it (also selected in targetModules).
    const HIDE_HOOKED = {15773:1, 16754:1, 16755:1, 11401:1, 17236:1, 17340:1, 13230:1, 13236:1, 13240:1, 13253:1, 13254:1, 14738:1, 15987:1, 16541:1, 18330:1, 9632:1,
        15539:1, 9286:1, 9288:1, 14837:1, 13287:1, 15460:1, 15466:1, 15389:1, 15474:1,
        13653:1, 13654:1, 15980:1, 14847:1, 7697:1, 15951:1, 15866:1, 18329:1, 18434:1,
        13497:1, 13067:1, 14824:1, 19798:1, 17911:1, 18436:1, 19717:1, 19703:1, 12169:1, 12091:1, 12130:1};
    const hideEdit = {on:false, top:false, last:null};
    // Labels of the profile menu's removable items while removal mode draws them (ContextMenuItem only gets the label).
    const hideMenuLabels = new Map();
    // Written out so every label is a plain tr() call the language check can see.
    function hideSpotTitle(key) {
        if (MENU_SPOTS[key]) { for (const hash of MENU_SPOTS[key]) { const text = discordText(hash); if (text) return text; } return MENU_FALLBACK[key]; }
        if (MESSAGE_SPOTS[key]) { for (const hash of MESSAGE_SPOTS[key]) { const text = discordText(hash); if (text) return text; } return MESSAGE_FALLBACK[key]; }
        if (DISCORD_SPOTS[key]) return discordText(DISCORD_SPOTS[key][0]) || DISCORD_SPOTS[key][1];
        if (/^settings\./.test(key)) return settingTitle(key.slice(9));
        if (/^row\./.test(key)) { const label = rowLabels.get(key.slice(4)); return label ? tr(label) : key.slice(4); }
        switch (key) {
            case "chat.voice": return tr("Voice message button");
            case "chat.attach": return tr("Attach button");
            case "chat.apps": return tr("Apps button");
            case "chat.gift": return tr("Gift and thread button");
            case "dm.call": return tr("Voice call button");
            case "dm.video": return tr("Video call button");
            case "dm.search": case "messages.search": return tr("Search button");
            case "messages.requests": return tr("Message requests");
            case "messages.addFriend": return tr("Add Friends button");
            case "messages.newDM": return tr("New message button");
            case "profile.call": return tr("Call button");
            case "profile.discordJoined": return tr("Discord join date");
            case "profile.serverJoined": return tr("Server join date");
            case "you.quests": return tr("Quests button");
            case "you.shop": return tr("Shop button");
            case "you.nitro": return tr("Nitro button");
            case "you.questBanner": return tr("Quests banner");
            case "attach.apps": return tr("Apps");
            case "attach.polls": return tr("Polls");
            case "attach.photos": return tr("Photos");
            case "chat.emoji": return tr("Emoji button");
            case "you.status": return tr("Status bubble");
            case "guild.icon": return tr("Server icon");
            case "guild.online": return tr("Online count");
            case "guild.members": case "server.memberCount": return tr("Member count");
            case "guild.reviews": return tr("Reviews");
            case "message.reactions": return tr("Quick reactions");
            case "message.translate": return tr("Translate");
            case "message.localEdit": return tr("Edit locally");
            case "message.viewRaw": return tr("View raw data");
            case "message.select": return tr("Select Messages");
        }
        return key;
    }
    function hidePlaceTitle(place) {
        return place === "message" ? tr("Message menu") : place === "menu" ? tr("Profile menu") : place === "settings" ? tr("Settings") : place === "options" ? tr("Bettercord options") : place === "chat" ? tr("Message bar") : place === "attach" ? tr("Attach menu") : place === "dm" ? tr("Direct messages") : place === "messages" ? tr("Messages tab") :
            place === "profile" ? tr("Other people's profiles") : place === "server" ? tr("Channel list") : place === "guild" ? tr("Server menu") : place === "details" ? tr("Channel details") : tr("Your profile");
    }
    function hideSpotsText(raw) {
        if (typeof raw !== "string" || raw.length > 8000) return undefined;
        const keys = [];
        raw.split(",").forEach(part => { const key = part.trim(); if ((HIDE_SPOT_KEYS[key] || HIDE_DYNAMIC.test(key)) && keys.indexOf(key) < 0) keys.push(key); });
        return keys.join(",");
    }
    let hideSpotCache = null;
    function hiddenSpots() {
        const text = settings.hideAnythingSpots || "";
        if (!hideSpotCache || hideSpotCache.text !== text) hideSpotCache = {text, set:new Set(text ? text.split(",") : [])};
        return hideSpotCache.set;
    }
    function spotHidden(key) { const hit = !!settings.hideAnythingSpots && enabled("hideAnything") && hiddenSpots().has(key); if (hit) patchHit("hideAnything"); return hit; }
    function hideEditing() { return hideEdit.on && enabled("hideAnything"); }
    function setHideEdit(on) {
        on = !!on && enabled("hideAnything");
        if (hideEdit.on === on) return;
        hideEdit.on = on; hideEdit.last = null;
        if (!on) hideMenuLabels.clear();
        animateLayout();
        notify("hideAnythingEdit");
        pokeSettingsList();
    }
    function setSpotHidden(key, hide) {
        const keys = Array.from(hiddenSpots()).filter(entry => entry !== key);
        if (hide) keys.push(key);
        hideEdit.last = hide ? {key, at:Date.now()} : null;
        animateLayout();
        setSetting("hideAnythingSpots", keys.join(","));
        pokeSettingsList();
    }
    function restoreAllSpots() { hideEdit.last = null; animateLayout(); haptic("SELECTION"); setSetting("hideAnythingSpots", ""); pokeSettingsList(); }
    // Asks first, in Discord's own alert, then removes it right away.
    function askRemoveSpot(key) {
        haptic("IMPACT_LIGHT");
        const name = hideSpotTitle(key), title = tr("Remove this button?");
        const body = tr("{name} disappears right away. You can bring it back any time in Bettercord, under Remove anything.", {name});
        const confirm = () => { setSpotHidden(key, true); haptic("IMPACT_MEDIUM"); };
        const alerts = inspectedExport(5670, "default");
        if (alerts && typeof alerts.show === "function") {
            try { alerts.show({title, body, confirmText:tr("Remove"), cancelText:tr("Cancel"), onConfirm:confirm}); return; } catch (_) { void _; }
        }
        try { if (RN && RN.Alert) RN.Alert.alert(title, body, [{text:tr("Cancel"), style:"cancel"}, {text:tr("Remove"), style:"destructive", onPress:confirm}], {cancelable:true}); } catch (_) { void _; }
    }
    // The mark drawn over a removable button in removal mode: a dashed red outline around the whole button and a red X in its
    // corner. The button itself keeps working (menus open, Block blocks); only the X asks to remove it. The wrapper takes the
    // button's own flex and margins, so the row keeps its layout.
    const HIDE_LAYOUT_KEYS = ["flex", "flexGrow", "flexShrink", "flexBasis", "alignSelf", "margin", "marginLeft", "marginRight", "marginTop", "marginBottom",
        "marginHorizontal", "marginVertical", "marginStart", "marginEnd", "position", "top", "left", "right", "bottom"];
    const HIDE_MARK = {cover:{position:"absolute", top:-3, left:-3, right:-3, bottom:-3, borderRadius:14, borderWidth:2, borderStyle:"dashed",
            borderColor:"#f23f43", backgroundColor:"#f23f431f"},
        badge:{position:"absolute", top:-8, right:-8, width:22, height:22, borderRadius:11, alignItems:"center", justifyContent:"center",
            backgroundColor:"#f23f43", borderWidth:2, borderColor:"#ffffff", elevation:6, shadowColor:"#000000", shadowOpacity:0.3, shadowRadius:3,
            shadowOffset:{width:0, height:1}},
        x:{color:"#ffffff", fontSize:12, lineHeight:14, fontWeight:"700", includeFontPadding:false, textAlign:"center"}};
    const HIDE_INSET = {cover:{position:"absolute", top:2, left:2, right:2, bottom:2, borderRadius:12, borderWidth:2, borderStyle:"dashed",
            borderColor:"#f23f43", backgroundColor:"#f23f431a"},
        badge:{position:"absolute", top:"50%", marginTop:-11, right:12, width:22, height:22, borderRadius:11, alignItems:"center", justifyContent:"center",
            backgroundColor:"#f23f43", borderWidth:2, borderColor:"#ffffff", elevation:6}};
    // The red X on its own: the one place a tap asks to remove the spot. before() runs first (the profile menu closes itself).
    function HideBadge(props) {
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View, X = inspectedExport(11838, "XSmallBoldIcon");
        const ask = () => { if (props.before) try { props.before(); } catch (_) { void _; } askRemoveSpot(props.spot); };
        return el(Press, {style:props.style, onPress:ask, hitSlop:{top:12, bottom:12, left:12, right:12}, accessibilityRole:"button",
            accessibilityLabel:tr("Remove: {name}", {name:hideSpotTitle(props.spot)})},
            X ? el(X, {size:"xxs", color:"#ffffff"}) : el(RN.Text, {style:HIDE_MARK.x}, "\u2715"));
    }
    // A full-width strip at the top of a sheet (the message menu's quick reactions): the outline and X stay inside the sheet,
    // which can clip anything drawn past its edges.
    const HIDE_HEAD = {cover:cloneRecord(HIDE_MARK.cover, {top:-4, left:8, right:8, bottom:4}),
        badge:cloneRecord(HIDE_MARK.badge, {top:-10, right:0})};
    // Rows with a switch or a picture at the end keep their X clear of it.
    const HIDE_TRAIL = {right:76};
    const HIDE_ARROW = {right:44};
    // Icon-only buttons packed side by side at the top of a screen (a channel's details, a DM's header): the outline hugs the
    // button and the X sits just inside its corner, so it is never cut off by the screen's top edge or drawn over the next button.
    const HIDE_COMPACT = {cover:cloneRecord(HIDE_MARK.cover, {top:0, left:0, right:0, bottom:0, borderRadius:12}),
        badge:cloneRecord(HIDE_MARK.badge, {top:-2, right:-2, width:20, height:20, borderRadius:10})};
    // Text tabs packed edge to edge (a channel's Members, Media, Pins, Links and Files): the outline stays inside the tab so
    // neighbours never overlap, and the X sits centered on its top edge, above the label instead of over its last letters.
    const HIDE_TAB = {cover:cloneRecord(HIDE_MARK.cover, {top:0, left:1, right:1, bottom:0, borderRadius:10}),
        badge:cloneRecord(HIDE_MARK.badge, {top:-9, right:undefined, left:"50%", marginLeft:-9, width:18, height:18, borderRadius:9, borderWidth:1.5})};
    const HIDE_COMPACT_SPOTS = {"details.search":1, "details.mute":1, "details.settings":1, "details.more":1,
        "dm.call":1, "dm.video":1, "dm.search":1, "dm.options":1};
    function HideMark(props) {
        const base = props.base, key = props.spot;
        // Only once it's laid out with a size: a button that draws nothing (a tag someone doesn't have) gets no floating X.
        const [shown, setShown] = React.useState(false);
        let layout = null;
        try {
            const flat = base && base.props && base.props.style && RN.StyleSheet ? RN.StyleSheet.flatten(base.props.style) : null;
            if (flat) for (const name of HIDE_LAYOUT_KEYS) if (flat[name] !== undefined) (layout || (layout = {}))[name] = flat[name];
        } catch (_) { void _; }
        // Discord's own grow / shrink props (Add Friends, the server menu's buttons) set the flex the button had in its row.
        if (base && base.props && base.props.grow === true) (layout || (layout = {})).flexGrow = 1;
        if (base && base.props && base.props.shrink === true) (layout || (layout = {})).flexShrink = 1;
        // A button that measures itself (a tab, for the line under the selected one) keeps doing so from here, where it sits.
        const own = base && base.props && typeof base.props.onLayout === "function" ? base.props.onLayout : null;
        const onLayout = event => {
            if (own) try { own(event); } catch (_) { void _; }
            const size = event && event.nativeEvent && event.nativeEvent.layout, next = !!size && size.width > 1 && size.height > 1;
            if (next !== shown) setShown(next);
        };
        const badge = props.inset ? (props.trail ? [HIDE_INSET.badge, HIDE_TRAIL] : props.arrow ? [HIDE_INSET.badge, HIDE_ARROW] : HIDE_INSET.badge) :
            props.head ? HIDE_HEAD.badge : props.compact ? HIDE_COMPACT.badge : HIDE_MARK.badge;
        const cover = props.inset ? HIDE_INSET.cover : props.head ? HIDE_HEAD.cover : props.compact ? HIDE_COMPACT.cover : HIDE_MARK.cover;
        return el(RN.View, {style:layout ? [{position:"relative"}, layout] : {position:"relative"}, collapsable:false, onLayout},
            own ? React.cloneElement(base, {onLayout:undefined}) : base,
            shown ? el(RN.View, {pointerEvents:"none", style:cover,
                importantForAccessibility:"no-hide-descendants", accessibilityElementsHidden:true}) : null,
            shown ? el(HideBadge, {spot:key, before:props.before, style:badge}) : null);
    }
    function hideMarked(node, key) { return el(HideMark, {key:node && node.key != null ? node.key : key, spot:key, base:node}); }
    function hideMarkedRow(node, key) { return el(HideMark, {key:node && node.key != null ? node.key : key, spot:key, base:node, inset:true}); }
    // Rows in the server menu get the row mark (their X at the end, clear of a switch); buttons get the corner mark.
    const HIDE_ROW_SPOTS = {"guild.markRead":1, "guild.serverTag":1, "guild.channelsRoles":1, "guild.report":1, "guild.leave":1,
        "guild.serverProfile":2, "guild.showAll":2, "guild.hideMuted":2, "guild.dms":2, "guild.requests":2};
    function hideMarkFor(node, key) {
        // A message menu row is a row too; one with a chevron (Create Reminder, Apps) keeps its X clear of it.
        const row = HIDE_ROW_SPOTS[key] || (key !== "message.reactions" && key.indexOf("message.") === 0 ? (node && node.props && node.props.arrow ? 3 : 1) : 0);
        return el(HideMark, {key:node && node.key != null ? node.key : key, spot:key, base:node, inset:!!row, trail:row === 2, arrow:row === 3,
            compact:!row && !!HIDE_COMPACT_SPOTS[key]});
    }
    // Discord's Settings list (SettingsList 15733) reads its rows through toSettingListItems (15736) and redraws when its
    // blocklist (SettingBlocklistStore 15601) changes, so removed rows are left out there and a fresh blocklist redraws it.
    function settingTitle(key) {
        try { const get = inspectedExport(16565, "getCachedSettingTitle"), title = typeof get === "function" ? get(key) : null; if (typeof title === "string" && title) return title; } catch (_) { void _; }
        const words = key.replace(/^BETTERCORD_/, "").replace(/_ROW$/, "").toLowerCase().replace(/_/g, " ");
        return words.charAt(0).toUpperCase() + words.slice(1);
    }
    function pokeSettingsList() {
        try {
            const store = inspectedExport(16566, "default"), state = store && typeof store.getState === "function" ? store.getState() : null;
            if (state && typeof store.setState === "function") store.setState({blocklist:new Set(state.blocklist || [])});
        } catch (_) { void _; }
    }
    // toSettingListItems(node, b) runs for every settings screen render and nearly always passes straight through: the
    // two-argument call (Discord 352.17) skips the arguments object and apply when nothing is removed
    // (Hermes HBC98: 33.7 -> 13.7 us per 100 calls, 2.46x).
    settingListItems.call2 = (orig, self, node, b) => {
        if (!node || !Array.isArray(node.sections) || !settings.hideAnythingSpots || !enabled("hideAnything")) return orig.call(self, node, b);
        return settingListItems(orig, self, [node, b]);
    };
    function settingListItems(orig, self, args) {
        const node = args[0];
        if (!node || !Array.isArray(node.sections) || !settings.hideAnythingSpots || !enabled("hideAnything")) return orig.apply(self, args);
        const hidden = hiddenSpots();
        let changed = false;
        const sections = node.sections.map(section => {
            if (!section || !Array.isArray(section.settings)) return section;
            const kept = section.settings.filter(key => !(typeof key === "string" && settingRemovable(key) && hidden.has("settings." + key)));
            if (kept.length === section.settings.length) return section;
            changed = true;
            return cloneWith(section, "settings", kept);
        });
        if (!changed) return orig.apply(self, args);
        const next = Array.from(args); next[0] = cloneWith(node, "sections", sections);
        return orig.apply(self, next);
    }
    // Each row Discord draws (renderSettingItem 15735) gets the mark in removal mode.
    function settingMarked(rendered, props) {
        const key = props && props.setting;
        return rendered && hideEditing() && settingRemovable(key) ? hideMarkedRow(rendered, "settings." + key) : rendered;
    }
    // renderSettingItem runs once per settings row and takes one argument: the one-argument call skips the arguments
    // object and apply (Hermes HBC98: 32.2 -> 15.4 us per 100 calls, 2.10x).
    function settingItemMark(orig, self, args) { return settingMarked(orig.apply(self, args), args[0]); }
    settingItemMark.call1 = (orig, self, props) => settingMarked(orig.call(self, props), props);
    // The profile's ⋯ menu: removed items are left out (an empty group goes too); in removal mode each removable item gets
    // the same dashed outline and red X as every other button (drawn by menuItemMark); the item itself still does what it does.
    function menuItems(items, labels, edit) {
        if (!Array.isArray(items)) return items;
        let changed = false;
        const out = [];
        for (const item of items) {
            if (Array.isArray(item)) {
                const next = menuItems(item, labels, edit);
                if (next !== item) changed = true;
                if (next.length) out.push(next); else changed = true;
                continue;
            }
            const key = item && typeof item.label === "string" ? labels.get(item.label) : null;
            if (!key) { out.push(item); continue; }
            if (spotHidden(key)) { changed = true; continue; }
            if (!edit) { out.push(item); continue; }
            hideMenuLabels.set(item.label, key);
            out.push(item);
        }
        return changed ? out : items;
    }
    // The profile menu's labels in Discord's language, built once and rebuilt only when that language changes (one probe
    // lookup per render instead of 21): Hermes HBC98 13.67 -> 0.39 us per render (35x).
    let profileLabels = null;
    function profileMenuLabels() {
        const probe = discordText("GISTta");
        if (profileLabels && profileLabels.probe === probe) return profileLabels.map;
        const map = new Map();
        Object.keys(MENU_SPOTS).forEach(key => MENU_SPOTS[key].forEach(hash => { const text = discordText(hash); if (text) map.set(text, key); }));
        profileLabels = {probe, map};
        return map;
    }
    function profileMenu(orig, self, args) {
        useSettings("hideAnything");
        const rendered = orig.apply(self, args);
        if (!React || !enabled("hideAnything")) return rendered;
        if (spotHidden("profile.more")) return null;
        const edit = hideEditing();
        if (!edit && !settings.hideAnythingSpots) return rendered;
        const Menu = inspectedExport(10052, "ContextMenu");
        if (!Menu) return rendered;
        const labels = profileMenuLabels();
        if (edit) hideMenuLabels.clear();
        let empty = false;
        const tree = cloneTree(rendered, (node, props) => {
            if (node.type !== Menu || !Array.isArray(props.items)) return props;
            const items = menuItems(props.items, labels, edit);
            if (!items.length) empty = true;
            const next = items === props.items ? props : cloneRecord(props, {items});
            if (!edit || typeof props.children !== "function") return next;
            const render = props.children;
            return cloneRecord(next, {children:function () { const out = render.apply(this, arguments); return out ? hideMarked(out, "profile.more") : out; }});
        }, 0);
        // Nothing left in this person's menu: the ⋯ button goes too. Someone whose menu still has items keeps theirs.
        return empty ? null : tree;
    }
    // Switches on Bettercord's option pages (switchRow): gone once removed, marked in removal mode.
    function HideRow(props) {
        useSettings("hideAnything");
        if (spotHidden(props.spot)) return null;
        return hideEditing() ? hideMarkedRow(props.child, props.spot) : props.child;
    }
    // A component that is one spot: gone when removed, marked in removal mode. Discord's render always runs, so its hooks
    // never change between renders.
    function hideWhole(key) {
        const finish = rendered => {
            if (!rendered || !enabled("hideAnything")) return rendered;
            try {
                if (spotHidden(key)) return null;
                return hideEditing() ? hideMarked(rendered, key) : rendered;
            } catch (e) { recordRuntimeError("hideWhole:" + key, e); return rendered; }
        };
        // React calls a component as (props) or (props, ref): those calls skip the arguments object and apply
        // (Hermes HBC98: 84.0 -> 63.5 us per 100 renders, 1.32x).
        const operation = function (orig, self, args) { useSettings("hideAnything"); return finish(orig.apply(self, args)); };
        operation.bcName = "hideWhole:" + String(key);
        operation.call1 = (orig, self, a) => { useSettings("hideAnything"); return finish(orig.call(self, a)); };
        operation.call2 = (orig, self, a, b) => { useSettings("hideAnything"); return finish(orig.call(self, a, b)); };
        return operation;
    }
    // A component holding several spots: classify(node) names the spot an element is. Removed ones are left out, and a
    // wrapper that only held removed buttons goes too, so nothing keeps empty space.
    function hideWalk(node, depth, classify, edit, gone) {
        if (!node || typeof node !== "object" || depth > 14) return node;
        if (Array.isArray(node)) {
            // Runs on every render of a hooked component, and in nearly every array nothing changes: copy only once a child does
            // (1.61x faster on Hermes than mapping every array).
            let next = null;
            for (let i = 0; i < node.length; i++) {
                const child = node[i], value = hideWalk(child, depth + 1, classify, edit, gone);
                if (value !== child && next === null) next = node.slice(0, i);
                if (next !== null) next.push(value);
            }
            if (next === null) return node;
            const kept = next.filter(child => child !== null);
            // A badge dot drawn beside a removed button (hidden from screen readers, no content of its own) goes with it.
            return kept.length && kept.every(child => child && child.props && child.props.accessibilityElementsHidden === true && child.props.children == null) ? [] : kept;
        }
        if (!node.props) return node;
        const key = classify(node);
        if (key) return (gone ? gone(key) : spotHidden(key)) ? null : edit ? hideMarkFor(node, key) : node;
        const children = node.props.children;
        if (children == null || typeof children !== "object") return node;
        const next = hideWalk(children, depth + 1, classify, edit, gone);
        if (next === children) return node;
        if (next === null || Array.isArray(next) && !next.length) return null;
        return React.cloneElement(node, {children:next});
    }
    // prepare() runs on every render (it may use hooks) and can return its own "is this spot gone" check.
    function hideTree(classify, prepare) {
        const finish = (rendered, gone) => {
            if (!React || !enabled("hideAnything")) return rendered;
            try {
                const edit = hideEditing();
                return edit || settings.hideAnythingSpots ? hideWalk(rendered, 0, classify, edit, gone) : rendered;
            } catch (e) { recordRuntimeError("hideTree:" + (classify && classify.name || "spot"), e); return rendered; }
        };
        // Same (props) / (props, ref) fast paths as hideWhole (Hermes HBC98: 56.6 -> 36.1 us per 100 renders, 1.57x).
        const operation = function (orig, self, args) {
            useSettings("hideAnything");
            let gone = null;
            if (prepare) try { gone = prepare(); } catch (e) { recordRuntimeError("hideTree:prepare", e); }
            return finish(orig.apply(self, args), gone);
        };
        operation.call1 = (orig, self, a) => {
            useSettings("hideAnything");
            let gone = null;
            if (prepare) try { gone = prepare(); } catch (e) { recordRuntimeError("hideTree:prepare", e); }
            return finish(orig.call(self, a), gone);
        };
        operation.call2 = (orig, self, a, b) => {
            useSettings("hideAnything");
            let gone = null;
            if (prepare) try { gone = prepare(); } catch (e) { recordRuntimeError("hideTree:prepare", e); }
            return finish(orig.call(self, a, b), gone);
        };
        operation.bcName = "hideTree:" + String(classify && classify.name || "spot");
        return operation;
    }
    // A message's hold menu (LongPressMessageActionSheet 9978): each row is an ActionSheetRow with Discord's own label, matched
    // by message key in any language, and the rows Bettercord adds by their keys. A group whose rows are all gone goes too. The
    // quick reactions above them are their own component (EmojiRow 13759).
    let messageLabels = null;
    function messageMenuLabels() {
        const probe = discordText("5IEsGx");
        if (messageLabels && messageLabels.probe === probe) return messageLabels.map;
        const map = new Map();
        Object.keys(MESSAGE_SPOTS).forEach(key => MESSAGE_SPOTS[key].forEach(hash => { const text = discordText(hash); if (text && !map.has(text)) map.set(text, key); }));
        messageLabels = {probe, map};
        return map;
    }
    function messageSpot(node) {
        const props = node.props;
        if (typeof props.label !== "string" || typeof props.onPress !== "function") return null;
        if (node.key != null && MESSAGE_BETTERCORD_ROWS[node.key]) return MESSAGE_BETTERCORD_ROWS[node.key];
        return messageMenuLabels().get(props.label) || null;
    }
    function quickReactions(orig, self, args) {
        useSettings("hideAnything");
        const rendered = orig.apply(self, args);
        if (!rendered || !enabled("hideAnything")) return rendered;
        if (spotHidden("message.reactions")) return null;
        return hideEditing() ? el(HideMark, {key:rendered.key != null ? rendered.key : "message.reactions", spot:"message.reactions", base:rendered, head:true}) : rendered;
    }
    // The sheet itself always stays (its quick reactions sit in its header): with every row removed, only the rows go.
    const messageMenuTree = hideTree(messageSpot);
    function messageMenu(orig, self, args) {
        let root = null;
        const out = messageMenuTree(function () { return root = orig.apply(this, arguments); }, self, args);
        return out === null && root && root.props ? React.cloneElement(root, {children:null}) : out;
    }
    // The DM header (PrivateChannelButtons 13780): pressables holding the call (or hang up / join), video and search icons.
    let hideDmIcons = null;
    function dmIconSpots() {
        if (hideDmIcons && hideDmIcons.size >= 7) return hideDmIcons;
        const map = new Map();
        [[9115, "PhoneCallIcon", "dm.call"], [9117, "PhoneHangUpIcon", "dm.call"], [6826, "VoiceNormalIcon", "dm.call"], [10963, "VideoIcon", "dm.video"],
            [14763, "VideoDenyIcon", "dm.video"], [7422, "MagnifyingGlassIcon", "dm.search"], [10750, "SettingsIcon", "dm.options"]].forEach(([id, name, key]) => { const Icon = inspectedExport(id, name); if (Icon) map.set(Icon, key); });
        return hideDmIcons = map;
    }
    function iconSpot(node, depth, icons) {
        if (!node || typeof node !== "object" || depth > 2) return null;
        if (Array.isArray(node)) { for (const child of node) { const key = iconSpot(child, depth, icons); if (key) return key; } return null; }
        if (node.type && icons.has(node.type)) return icons.get(node.type);
        return node.props ? iconSpot(node.props.icon, depth + 1, icons) || iconSpot(node.props.children, depth + 1, icons) : null;
    }
    function dmSpot(node) { return typeof node.props.onPress === "function" ? iconSpot(node.props.children, 0, dmIconSpots()) : null; }
    // Someone's profile (UserProfileContactButtons 14204): Message and Call carry ChatIcon / PhoneCallIcon (as a Button or an
    // IconButton), and Add Friend is the FriendRequestButton, the one element given a ButtonComponent.
    function profileSpot(node) {
        const props = node.props, icon = props.icon, type = icon && typeof icon === "object" ? icon.type : null;
        if (type && type === inspectedExport(9115, "PhoneCallIcon")) return "profile.call";
        if (type && type === inspectedExport(6796, "ChatIcon")) return "profile.message";
        return props.ButtonComponent && props.user && "hasCustomProfileTheme" in props ? "profile.addFriend" : null;
    }
    // The Messages tab header (MessagesHeader 17157): search and new message are IconButtons (new message's icon is
    // PlusLargeIcon), Add Friends is the only Button, and message requests is its own component (17158).
    function messagesSpot(node) {
        const type = node.type;
        if (!type || typeof type === "string") return null;
        if (type === inspectedExport(8106, "IconButton")) {
            const icon = node.props.icon;
            return icon && typeof icon === "object" && icon.type === inspectedExport(10074, "PlusLargeIcon") ? "messages.newDM" : "messages.search";
        }
        if (type === inspectedExport(5776, "Button")) return "messages.addFriend";
        if (type === inspectedExport(18331, "default")) return "messages.requests";
        return null;
    }
    // The message bar's actions (ChatInputActions 12892) hold the attach button next to Apps and gift/thread, which are
    // their own components and hooked as their own spots. The attach button is Discord's action button with the media
    // keyboard icon, or the ContextMenu wrapped around it; the gallery button (ImageIcon) counts as attaching too.
    function chatAttachSpot(node) {
        const type = node.type;
        if (!type || typeof type === "string") return null;
        if (type === inspectedExport(10052, "ContextMenu")) return "chat.attach";
        const Icon = node.props.IconComponent;
        return Icon && (Icon === inspectedExport(13235, "MediaKeyboardButtonIcon") || Icon === inspectedExport(6812, "ImageIcon")) ? "chat.attach" : null;
    }
    // Your profile's floating pill (YouBannerDecorations 9419) keys its buttons by name, like Hide extra buttons reads them.
    function youSpot(node) { const k = node.key; return k === "quests" || k === "shop" || k === "nitro" ? "you." + k : null; }
    // The ⋯ menu's rows are drawn by ContextMenuItem (14279), which only gets each item's label: the ones profileMenu marked
    // get the dashed outline and the X. Tapping the X closes the menu first, so the "Remove this button?" alert is on top.
    function closeContextMenu() { try { const hide = inspectedExport(10054, "hideContextMenu"); if (typeof hide === "function") hide(); } catch (_) { void _; } }
    // Every row of every context menu renders through this: (props) and (props, ref) calls skip the arguments object and
    // apply (Hermes HBC98: 38.1 -> 20.5 us per 100 rows, 1.86x).
    function menuItemMarked(rendered, props) {
        if (!rendered || !hideMenuLabels.size || !props || typeof props.label !== "string" || !hideEditing()) return rendered;
        const key = hideMenuLabels.get(props.label);
        return key && !spotHidden(key) ? el(HideMark, {key:"hide:" + key, spot:key, base:rendered, inset:true, before:closeContextMenu}) : rendered;
    }
    function menuItemMark(orig, self, args) { return menuItemMarked(orig.apply(self, args), args[0]); }
    menuItemMark.call1 = (orig, self, props) => menuItemMarked(orig.call(self, props), props);
    menuItemMark.call2 = (orig, self, props, ref) => menuItemMarked(orig.call(self, props, ref), props);
    // A tab measures where it sits for the line under the selected one, so its mark is drawn inside it instead of around it.
    function markInside(rendered, key, look) {
        if (!rendered || !rendered.props) return rendered;
        const kids = rendered.props.children, mark = look || HIDE_MARK;
        const cover = el(RN.View, {key:"hide-cover", pointerEvents:"none", style:mark.cover, importantForAccessibility:"no-hide-descendants", accessibilityElementsHidden:true});
        const badge = el(HideBadge, {key:"hide-x", spot:key, style:mark.badge});
        const children = typeof kids === "function" ? function () { return [kids.apply(this, arguments), cover, badge]; } : [kids, cover, badge];
        return React.cloneElement(rendered, {style:[rendered.props.style, {position:"relative", overflow:"visible"}], children});
    }
    // A profile's tabs (UserProfileContent 13190) are {id, label, page} items for useSegmentedControlState (8805), Main always
    // first: removed tabs are left out of the items, so the tab bar and its pages close up together.
    const PROFILE_TABS = Object.assign(Object.create(null), {activity:"profile.activity", wishlist:"profile.wishlist"});
    // A channel's details (the DM's Members, Media, Pins, Links and Files tabs) are SearchTabsLayout's {label, id, page, count} items.
    const SEARCH_TAB_SPOTS = Object.assign(Object.create(null), {members:"details.members", media:"details.media", pins:"details.pins", links:"details.links", files:"details.files"});
    function profileTabItems(items) { return Array.isArray(items) && items.length > 0 && !!items[0] && items[0].id === "main" && "page" in items[0]; }
    const hideTabCache = new WeakMap();
    function segmentedState(orig, self, args) {
        const options = args[0];
        if (!options || typeof options !== "object" || !profileTabItems(options.items)) return orig.apply(self, args);
        // Main stays the first tab for the profile's whole life, so this hook is always called there and nowhere else.
        useSettings("hideAnything");
        if (!settings.hideAnythingSpots || !enabled("hideAnything")) return orig.apply(self, args);
        const text = settings.hideAnythingSpots;
        let entry = hideTabCache.get(options.items);
        if (!entry || entry.text !== text) {
            const kept = options.items.filter(item => !(item && PROFILE_TABS[item.id] && spotHidden(PROFILE_TABS[item.id])));
            entry = {text, items:kept.length === options.items.length ? options.items : kept};
            hideTabCache.set(options.items, entry);
        }
        if (entry.items === options.items) return orig.apply(self, args);
        const next = Array.from(args);
        next[0] = cloneRecord(options, {items:entry.items});
        if (typeof options.defaultIndex === "number" && options.defaultIndex >= entry.items.length) next[0].defaultIndex = 0;
        return orig.apply(self, next);
    }
    // Each tab (TabItem 11679 on profiles, SegmentedControlItem 9052 elsewhere) knows its index into state.items, so Activity
    // and Wishlist are found by id.
    // Every tab of every profile and search tab bar: same call1/call2 fast paths (Hermes HBC98: 35.2 -> 18.8 us per 100 tabs, 1.87x).
    function segmentedItemMarked(rendered, props) {
        if (!rendered || !props || !props.state || !Array.isArray(props.state.items) || !hideEditing()) return rendered;
        const item = props.state.items[props.index];
        const key = !item ? null : profileTabItems(props.state.items) ? PROFILE_TABS[item.id] : "page" in item && "count" in item ? SEARCH_TAB_SPOTS[item.id] : null;
        return key ? markInside(rendered, key, key.indexOf("details.") === 0 ? HIDE_TAB : null) : rendered;
    }
    function segmentedItemMark(orig, self, args) { return segmentedItemMarked(orig.apply(self, args), args[0]); }
    segmentedItemMark.call1 = (orig, self, props) => segmentedItemMarked(orig.call(self, props), props);
    segmentedItemMark.call2 = (orig, self, props, ref) => segmentedItemMarked(orig.call(self, props, ref), props);
    // The server tag next to someone's name (UserProfilePrimaryInfo 10858) is its local GuildTag, the one element given a
    // primaryGuildOverride without badges. Someone without a tag draws nothing there, so HideMark shows no outline.
    // Message requests (MessageRequestsButton 17158) only draws while there are some, so the header counts them too.
    function messageRequestCount() {
        try {
            const a = inspectedExport(5430, "default"), b = inspectedExport(5431, "default");
            return (a && typeof a.getMessageRequestsCount === "function" ? a.getMessageRequestsCount() || 0 : 0) +
                (b && typeof b.getSpamChannelsCount === "function" ? b.getSpamChannelsCount() || 0 : 0);
        } catch (_) { return 0; }
    }
    function useMessageRequestCount() {
        const [count, setCount] = React.useState(messageRequestCount);
        React.useEffect(() => {
            const stores = [inspectedExport(5430, "default"), inspectedExport(5431, "default")].filter(store => store && typeof store.addChangeListener === "function");
            const update = () => setCount(messageRequestCount());
            stores.forEach(store => store.addChangeListener(update));
            update();
            return () => stores.forEach(store => { try { store.removeChangeListener(update); } catch (_) { void _; } });
        }, []);
        return count;
    }
    // Every button under "Messages" gone (message requests too, or none to show): the row goes, not just its buttons.
    function messagesHeaderEmpty(requests) {
        return spotHidden("messages.search") && spotHidden("messages.addFriend") && spotHidden("messages.newDM") && (spotHidden("messages.requests") || !requests);
    }
    function messagesGone() {
        const count = useMessageRequestCount();
        return messagesHeaderEmpty(count) ? key => key === "messages.requests" || spotHidden(key) : null;
    }
    // The Messages list sits under a header of a measured height (useMessagesSpecs 17156: headerSize, and listTop = safe area +
    // headerSize). getMessagesHeaderHeight is 16 (top padding) + the title's line height + 8 (the title row's own paddingBottom)
    // + SMALL_BUTTON_HEIGHT + the bottom padding. Only the button row goes: the title row and its 8 dp stay, so only
    // SMALL_BUTTON_HEIGHT comes off. Taking the 8 off too left the list 8 dp over the bottom of "Messages".
    const specsCache = new WeakMap();
    function messagesSpecs(orig, self, args) {
        useSettings("hideAnything");
        const count = useMessageRequestCount();
        const specs = orig.apply(self, args);
        if (!specs || typeof specs !== "object" || typeof specs.headerSize !== "number" || !enabled("hideAnything") || !messagesHeaderEmpty(count)) return specs;
        let entry = specsCache.get(specs);
        if (!entry) {
            const button = inspectedExport(5781, "SMALL_BUTTON_HEIGHT"), row = typeof button === "number" ? button : 32;
            entry = cloneRecord(specs, {headerSize:Math.max(0, specs.headerSize - row)});
            if (typeof specs.listTop === "number") entry.listTop = Math.max(0, specs.listTop - row);
            specsCache.set(specs, entry);
        }
        return entry;
    }
    // A server's channel list keeps room for its Search row (useRedesignGuildHeaderHeight 17263: SMALL_BUTTON_HEIGHT plus
    // SEARCH_BAR_MARGIN_BOTTOM). With Search, Invite and Events all removed the row is gone, so its room goes too.
    function serverHeaderEmpty() { return spotHidden("server.search") && spotHidden("server.invite") && spotHidden("server.events"); }
    // useRedesignGuildHeaderHeight(guild) is read on every server header render: the one-argument call skips the arguments
    // object and apply (Hermes HBC98: 60.6 -> 43.0 us per 100 calls, 1.41x).
    function guildHeaderHeightFinish(height, guild) {
        if (typeof height !== "number" || !enabled("hideAnything") || !serverHeaderEmpty()) return height;
        // Only real servers have the row (not Favorites).
        if (!guild || typeof guild.id !== "string" || !/^\d{15,}$/.test(guild.id)) return height;
        const button = inspectedExport(5781, "SMALL_BUTTON_HEIGHT"), margin = inspectedExport(5799, "SEARCH_BAR_MARGIN_BOTTOM");
        return Math.max(0, height - (typeof button === "number" ? button : 32) - (typeof margin === "number" ? margin : 0));
    }
    function guildHeaderHeight(orig, self, args) {
        useSettings("hideAnything");
        return guildHeaderHeightFinish(orig.apply(self, args), args[0]);
    }
    guildHeaderHeight.call1 = (orig, self, guild) => { useSettings("hideAnything"); return guildHeaderHeightFinish(orig.call(self, guild), guild); };
    // A profile's tab bar (Tabs 12364) with only Main left is just a label: it goes, and Main's page shows on its own.
    function profileTabsBar(orig, self, args) {
        const rendered = orig.apply(self, args), props = args[0], items = props && props.state && props.state.items;
        if (!rendered || !profileTabItems(items) || items.length !== 1 || hideEditing()) return rendered;
        return spotHidden("profile.activity") || spotHidden("profile.wishlist") ? null : rendered;
    }
    // Badges (ProfileBadgeRows) beside the server tag in UserProfilePrimaryInfo 10858: the one element with badges and catalogBadges.
    function profilePrimarySpot(node) {
        const props = node.props;
        if ("badges" in props && "catalogBadges" in props && "userId" in props) return "profile.badges";
        return profileTagSpot(node);
    }
    // Member Since (UserProfileAboutMeCard 10939) is its local MemberJoinDates: a heading, then the Discord date (ClydeIcon) and
    // the server date (the server's icon) with a dot between. It's swapped for a wrapper that draws Discord's and leaves out what
    // was removed: the dot goes with either date, and the heading goes when no date is left.
    function joinDateSpot(node) {
        const props = node.props, icon = props.icon;
        if (!icon || typeof icon !== "object" || !("themeType" in props) || !("accessibilityLabel" in props)) return null;
        if (icon.type && icon.type === inspectedExport(10569, "ClydeIcon")) return "profile.discordJoined";
        return icon.props && "guild" in icon.props ? "profile.serverJoined" : null;
    }
    function isBullet(node) { return !!node && !!node.props && node.props.accessibilityElementsHidden === true && typeof node.props.children === "string" && node.props.children.trim().length <= 2; }
    function dropLoneBullets(node, depth) {
        if (!node || typeof node !== "object" || depth > 12) return node;
        if (Array.isArray(node)) {
            const mapped = node.map(child => dropLoneBullets(child, depth + 1));
            const real = mapped.filter(child => child && typeof child === "object" && !isBullet(child)).length;
            return real <= 1 ? mapped.filter(child => !isBullet(child)) : mapped;
        }
        if (!node.props || node.props.children == null || typeof node.props.children !== "object") return node;
        const next = dropLoneBullets(node.props.children, depth + 1);
        return next === node.props.children ? node : React.cloneElement(node, {children:next});
    }
    function countJoinDates(node, depth) {
        if (!node || typeof node !== "object" || depth > 14) return 0;
        if (Array.isArray(node)) return node.reduce((sum, child) => sum + countJoinDates(child, depth + 1), 0);
        if (!node.props) return 0;
        if (joinDateSpot(node) || node.props.spot === "profile.discordJoined" || node.props.spot === "profile.serverJoined") return 1;
        return countJoinDates(node.props.children, depth + 1);
    }
    function joinDatesTree(out) {
        if (!out || !enabled("hideAnything")) return out;
        const discord = spotHidden("profile.discordJoined"), server = spotHidden("profile.serverJoined"), edit = hideEditing();
        if (!edit && !discord && !server) return out;
        let tree = hideWalk(out, 0, joinDateSpot, edit, null);
        if (discord || server) tree = dropLoneBullets(tree, 0);
        return countJoinDates(tree, 0) ? tree : null;
    }
    const joinWrappers = new WeakMap();
    function joinDatesType(type) {
        let Wrapped = joinWrappers.get(type);
        if (!Wrapped) {
            Wrapped = function MemberJoinDates(props) { useSettings("hideAnything"); return joinDatesTree(type(props)); };
            joinWrappers.set(type, Wrapped);
        }
        return Wrapped;
    }
    function isJoinDates(node) {
        const props = node.props;
        return typeof node.type === "function" && "guildId" in props && "userId" in props && "themeType" in props && !("displayProfile" in props) && !("pendingBio" in props);
    }
    function swapJoinDates(node, depth) {
        if (!node || typeof node !== "object" || depth > 8) return node;
        if (Array.isArray(node)) {
            let changed = false;
            const next = node.map(child => { const value = swapJoinDates(child, depth + 1); if (value !== child) changed = true; return value; });
            return changed ? next : node;
        }
        if (!node.props) return node;
        if (isJoinDates(node)) return el(joinDatesType(node.type), Object.assign({key:node.key}, node.props));
        const children = node.props.children;
        if (children == null || typeof children !== "object") return node;
        const next = swapJoinDates(children, depth + 1);
        return next === children ? node : React.cloneElement(node, {children:next});
    }
    // Always swapped (the wrapper is the same every time), so turning things off and on never remounts the card.
    function stripJoinDates(node, depth) {
        if (!node || typeof node !== "object" || depth > 8) return node;
        if (Array.isArray(node)) return node.map(child => stripJoinDates(child, depth + 1));
        if (!node.props) return node;
        if (isJoinDates(node)) return null;
        const children = node.props.children;
        if (children == null || typeof children !== "object") return node;
        const next = stripJoinDates(children, depth + 1);
        return next === children ? node : React.cloneElement(node, {children:next});
    }
    function hasChildren(root) {
        const kids = root && root.props ? root.props.children : null, list = Array.isArray(kids) ? kids : [kids];
        return list.some(kid => kid != null && kid !== false && kid !== "");
    }
    function aboutMeCard(orig, self, args) {
        useSettings("hideAnything");
        const rendered = orig.apply(self, args), props = args[0] || {};
        if (!React || !rendered) return rendered;
        // Both dates gone (or the only one there is): Member Since goes, and the card with it when nothing else is in it.
        if (enabled("hideAnything") && !hideEditing() && spotHidden("profile.discordJoined") && (spotHidden("profile.serverJoined") || !props.guildId)) {
            const stripped = stripJoinDates(rendered, 0);
            return hasChildren(stripped) ? stripped : null;
        }
        return swapJoinDates(rendered, 0);
    }
    // Roles (UserProfileRolesCard 7158) on a profile; the card a new member sees after onboarding isn't a profile and stays.
    // Built once, not on every render of the card, and (props) / (props, ref) calls skip the arguments object and apply
    // (Hermes HBC98: 128.9 -> 75.2 us per 100 renders, 1.71x).
    const rolesWhole = hideWhole("profile.roles");
    const isRolesProps = props => !!props && ("user" in props || "userId" in props || "guildMember" in props);
    function rolesCard(orig, self, args) { return isRolesProps(args[0]) ? rolesWhole(orig, self, args) : orig.apply(self, args); }
    rolesCard.call1 = (orig, self, props) => isRolesProps(props) ? rolesWhole.call1(orig, self, props) : orig.call(self, props);
    rolesCard.call2 = (orig, self, props, ref) => isRolesProps(props) ? rolesWhole.call2(orig, self, props, ref) : orig.call(self, props, ref);
    // The note (UserProfileNote 14101). With User and server reviews on, Bettercord draws Reviews right after it: only the note goes.
    function noteSpot(orig, self, args) {
        useSettings("hideAnything");
        const rendered = orig.apply(self, args);
        if (!rendered || !React || !enabled("hideAnything")) return rendered;
        const hidden = spotHidden("profile.note"), edit = hideEditing();
        if (!hidden && !edit) return rendered;
        const kids = rendered.type === React.Fragment && rendered.props && Array.isArray(rendered.props.children) ? rendered.props.children : null;
        if (kids && kids.length > 1 && kids[1] && kids[1].key != null && String(kids[1].key).indexOf("bettercord-reviews:") === 0) {
            const next = kids.slice();
            next[0] = hidden ? null : hideMarked(kids[0], "profile.note");
            return React.cloneElement(rendered, {children:next});
        }
        return hidden ? null : hideMarked(rendered, "profile.note");
    }
    function profileTagSpot(node) {
        const props = node.props;
        return "primaryGuildOverride" in props && "showToastOnPress" in props && !("badges" in props) && !("userId" in props) ? "profile.guildTag" : null;
    }
    // The top of a server's channel list (GuildSearchAndInvite 12942): Search is its only Button (or the pressable around
    // SearchButtonContent), Invite is the IconButton with onPressDisabled, Events the other IconButton.
    function serverHeaderSpot(node) {
        const type = node.type, props = node.props;
        if (!type || typeof type === "string") return null;
        if (type === inspectedExport(8106, "IconButton")) return "onPressDisabled" in props ? "server.invite" : "server.events";
        if (type === inspectedExport(5776, "Button")) return "server.search";
        return typeof props.onPressIn === "function" && typeof props.onPressOut === "function" ? "server.search" : null;
    }
    // GuildSearchAndInvite's default is a memo of a connector that only draws the module's own (local) GuildSearchAndInvite,
    // the component that holds the buttons. That element's type is swapped for a wrapper that draws Discord's and walks it.
    const innerWraps = new WeakMap();
    function wrapInner(type, classify) {
        let Wrapped = innerWraps.get(type);
        if (!Wrapped) {
            Wrapped = function (props) {
                useSettings("hideAnything");
                const rendered = isClassComponent(type) ? el(type, props) : type(props);
                if (!rendered || !React || !enabled("hideAnything")) return rendered;
                const edit = hideEditing();
                return edit || settings.hideAnythingSpots ? hideWalk(rendered, 0, classify, edit, null) : rendered;
            };
            Wrapped.displayName = type.displayName || type.name || "Wrapped";
            innerWraps.set(type, Wrapped);
        }
        return Wrapped;
    }
    function serverHeaderOuter(orig, self, args) {
        const rendered = orig.apply(self, args);
        if (!rendered || !React || typeof rendered.type !== "function" || isClassComponent(rendered.type) || !rendered.props || !("guildId" in rendered.props)) return rendered;
        return el(wrapInner(rendered.type, serverHeaderSpot), Object.assign({key:rendered.key}, rendered.props));
    }
    // The server menu (GuildActionSheet 14211). Its header's Community Server pill is the one element given guildVisibility.
    // The server's icon is the one element given guild, size and animate; the online and member counts are MemberCount (12868),
    // given a type ("online" or not) and a count.
    function guildHeaderSpot(node) {
        const props = node.props;
        if ("guildVisibility" in props && !("guild" in props)) return "guild.community";
        if ("guild" in props && "animate" in props && "size" in props) return "guild.icon";
        if ("count" in props && typeof props.type === "string" && !("guild" in props) && !("children" in props)) return props.type === "online" ? "guild.online" : "guild.members";
        return null;
    }
    // Boost, Invite and Notifications (GuildActionSheetTabItems 14994) are IconButtons: Boost by its gem icon (its label can be
    // a count), the others by Discord's own label.
    function guildTabSpot(node) {
        if (node.type !== inspectedExport(8106, "IconButton")) return null;
        const icon = node.props.icon, label = node.props.label;
        if (icon && typeof icon === "object" && icon.type && icon.type === inspectedExport(10144, "BoostGemIcon")) return "guild.boost";
        if (typeof label !== "string" || !label) return null;
        // One probe lookup per button instead of up to three intl lookups; the table is rebuilt only when Discord's language
        // changes, and the first entry wins like the old ternary chain (Hermes HBC98 6.10 -> 4.39 us per 6 buttons, 1.39x).
        const probe = discordText("VINpSK");
        if (!guildTabCache || guildTabCache.probe !== probe) {
            const map = new Map();
            [["VINpSK", "guild.invite"], ["HcoRu0", "guild.notifications"], ["Uj0md3", "guild.boost"]].forEach(entry => {
                const text = discordText(entry[0]);
                if (text && !map.has(text)) map.set(text, entry[1]);
            });
            guildTabCache = {probe, map};
        }
        return guildTabCache.map.get(label) || null;
    }
    let guildTabCache = null;
    // Its rows (GuildUnreadAction and GuildActionSheetSecondaryActions, 14925): plain rows by Discord's own label, and the
    // module's own option components by name, since they draw their rows themselves.
    const GUILD_ROW_NAMES = Object.assign(Object.create(null), {BrowseChannelsOption:"guild.channelsRoles", ChangeIdentityOption:"guild.serverProfile",
        HideMutedChannelsOption:"guild.hideMuted", RestrictedGuildPrivacyOption:"guild.dms", MessageRequestRestrictedGuildPrivacyOption:"guild.requests", ServerTagOption:"guild.serverTag"});
    const GUILD_ROW_LABELS = {"guild.markRead":["e6RscS"], "guild.showAll":["FB2ZZV"], "guild.report":["Aen9eh"], "guild.leave":["J2TBi3", "Dv8gFT"]};
    let guildLabelCache = null;
    function guildRowLabels() {
        const probe = discordText("e6RscS");
        if (guildLabelCache && guildLabelCache.probe === probe) return guildLabelCache.map;
        const map = new Map();
        Object.keys(GUILD_ROW_LABELS).forEach(key => GUILD_ROW_LABELS[key].forEach(hash => { const text = discordText(hash); if (text) map.set(text, key); }));
        guildLabelCache = {probe, map};
        return map;
    }
    function componentName(type) {
        const inner = typeof type === "function" ? type : type && typeof type === "object" ? type.type || type.render : null;
        return typeof inner === "function" ? String(inner.displayName || inner.name || "") : "";
    }
    function guildRowSpot(node) {
        const type = node.type;
        if (!type || typeof type === "string" || typeof type === "symbol") return null;
        const named = GUILD_ROW_NAMES[componentName(type)];
        if (named) return named;
        const label = node.props.label;
        return typeof label === "string" && label ? guildRowLabels().get(label) || null : null;
    }
    // Swaps the elements test() picks for swap(node), anywhere in a drawn tree.
    function swapWhere(node, depth, test, swap) {
        if (!node || typeof node !== "object" || depth > 14) return node;
        if (Array.isArray(node)) {
            let changed = false;
            const next = node.map(child => { const value = swapWhere(child, depth + 1, test, swap); if (value !== child) changed = true; return value; });
            return changed ? next : node;
        }
        if (!node.props) return node;
        if (test(node)) return swap(node);
        const kids = node.props.children;
        if (kids == null || typeof kids !== "object") return node;
        const next = swapWhere(kids, depth + 1, test, swap);
        return next === kids ? node : React.cloneElement(node, {children:next});
    }
    // Pronouns beside the username (UserTagAndPronouns, local to UserProfilePrimaryInfo 10858): removed by drawing it with no
    // pronouns (it then leaves them out, as for someone without any); in removal mode the pronouns get the mark.
    const primaryInfoTree = hideTree(profilePrimarySpot);
    const pronounWraps = new WeakMap();
    function pronounsNode(node) {
        const props = node.props;
        return typeof node.type === "function" && !isClassComponent(node.type) && "userTag" in props && "pronouns" in props && typeof props.pronouns === "string" && props.pronouns.length > 0;
    }
    function pronounsText(children, pronouns) { return children === pronouns || Array.isArray(children) && children.indexOf(pronouns) >= 0; }
    function pronounsType(type) {
        let Wrapped = pronounWraps.get(type);
        if (!Wrapped) {
            Wrapped = function UserTagAndPronouns(props) {
                const out = isClassComponent(type) ? el(type, props) : type(props);
                return out ? hideWalk(out, 0, node => pronounsText(node.props.children, props.pronouns) ? "profile.pronouns" : null, true, () => false) : out;
            };
            pronounWraps.set(type, Wrapped);
        }
        return Wrapped;
    }
    function primaryInfo(orig, self, args) {
        const out = primaryInfoTree(orig, self, args);
        if (!out || !React || !enabled("hideAnything")) return out;
        const hidden = spotHidden("profile.pronouns"), edit = hideEditing();
        if (!hidden && !edit) return out;
        return swapWhere(out, 0, pronounsNode, node => hidden ? React.cloneElement(node, {pronouns:""}) :
            el(pronounsType(node.type), Object.assign({key:node.key}, node.props)));
    }
    // The start of a DM (ChatBeginningRow 13151): a bot's Mute, Deauthorize and Report Spam buttons are the module's own
    // MuteAppButton, DeauthorizeAppButton and DMSpamButton, drawn by its local ChatBeginningRowDMGuard -> ChatBeginningRowDM.
    // Those two are swapped for wrappers that draw Discord's and walk what it drew.
    const BEGIN_PASS = Object.assign(Object.create(null), {ChatBeginningRowDMGuard:1, ChatBeginningRowDM:1});
    const BEGIN_SPOTS = Object.assign(Object.create(null), {MuteAppButton:"dm.mute", DeauthorizeAppButton:"dm.deauthorize", DMSpamButton:"dm.reportSpam"});
    function beginSpot(node) { const type = node.type; return type && typeof type !== "string" ? BEGIN_SPOTS[componentName(type)] || null : null; }
    const beginWraps = new WeakMap();
    function beginType(type) {
        let Wrapped = beginWraps.get(type);
        if (!Wrapped) {
            Wrapped = function (props) { useSettings("hideAnything"); return beginTree(type(props)); };
            Wrapped.displayName = componentName(type);
            beginWraps.set(type, Wrapped);
        }
        return Wrapped;
    }
    function beginTree(out) {
        if (!out || !React) return out;
        // Always swapped (the wrapper is the same every time), so turning things off and on never remounts the row.
        out = swapWhere(out, 0, node => typeof node.type === "function" && BEGIN_PASS[componentName(node.type)] === 1,
            node => el(beginType(node.type), Object.assign({key:node.key}, node.props)));
        if (!enabled("hideAnything")) return out;
        const edit = hideEditing();
        if (!edit && !settings.hideAnythingSpots) return out;
        // Someone who isn't a bot gets Report Spam handed to RelationshipButtons as its reportButton.
        out = swapWhere(out, 0, node => !!node.props.reportButton && typeof node.props.reportButton === "object", node => {
            const button = hideWalk(node.props.reportButton, 0, beginSpot, edit, null);
            return button === node.props.reportButton ? node : React.cloneElement(node, {reportButton:button});
        });
        return hideWalk(out, 0, beginSpot, edit, null);
    }
    function chatBeginning(orig, self, args) { useSettings("hideAnything"); return beginTree(orig.apply(self, args)); }
    // The status bubble on your own profile (UserProfileCustomStatusBubble 10838 with editEnabled), "What have you been playing?"
    // until you set one. Other people's statuses stay.
    const statusWhole = hideWhole("you.status");
    function statusBubble(orig, self, args) { const props = args[0]; return props && props.editEnabled ? statusWhole(orig, self, args) : orig.apply(self, args); }
    statusBubble.call1 = (orig, self, props) => props && props.editEnabled ? statusWhole.call1(orig, self, props) : orig.call(self, props);
    statusBubble.call2 = (orig, self, props, ref) => props && props.editEnabled ? statusWhole.call2(orig, self, props, ref) : orig.call(self, props, ref);
    // Under a server's name in the channel list (ChannelListStickyHeader 17265): the member count, a dot, then "Community".
    // The dot goes with either of them.
    function stickySubheader(node, depth, Text, community, edit) {
        if (!node || typeof node !== "object" || depth > 14) return node;
        if (Array.isArray(node)) {
            let changed = false;
            const next = node.map(child => { const value = stickySubheader(child, depth + 1, Text, community, edit); if (value !== child) changed = true; return value; });
            return changed ? next : node;
        }
        if (!node.props) return node;
        const kids = node.props.children;
        if (Array.isArray(kids)) {
            const at = kids.findIndex(kid => !!kid && !!kid.props && kid.type === Text && kid.props.children === community);
            if (at >= 0) {
                const next = kids.slice(), isText = kid => !!kid && !!kid.props && kid.type === Text;
                const isDot = kid => !!kid && !!kid.props && kid.type !== Text && kid.props.children == null;
                const countAt = at >= 2 && isText(kids[at - 2]) && isDot(kids[at - 1]) ? at - 2 : -1;
                const goneCommunity = spotHidden("server.community"), goneCount = countAt >= 0 && spotHidden("server.memberCount");
                next[at] = goneCommunity ? null : edit ? hideMarked(kids[at], "server.community") : kids[at];
                if (countAt >= 0) {
                    next[countAt] = goneCount ? null : edit ? hideMarked(kids[countAt], "server.memberCount") : kids[countAt];
                    if (goneCount || goneCommunity) next[countAt + 1] = null;
                }
                return React.cloneElement(node, {children:next});
            }
        }
        if (kids == null || typeof kids !== "object") return node;
        const next = stickySubheader(kids, depth + 1, Text, community, edit);
        return next === kids ? node : React.cloneElement(node, {children:next});
    }
    function channelStickyHeader(orig, self, args) {
        useSettings("hideAnything");
        const out = orig.apply(self, args);
        if (!out || !React || !enabled("hideAnything")) return out;
        const edit = hideEditing();
        if (!edit && !spotHidden("server.memberCount") && !spotHidden("server.community")) return out;
        const Text = inspectedExport(5762, "Text"), community = discordText("1g9A/f");
        return Text && community ? stickySubheader(out, 0, Text, community, edit) : out;
    }
    // A channel's details (ChannelDetailsNavigationBar 17881): its TransitionGroup draws NavigationHeader through renderItem,
    // and NavigationHeader holds the module's own SearchButton, MuteButton and SettingsButton, plus MoreButton (17500).
    const DETAILS_BUTTONS = Object.assign(Object.create(null), {SearchButton:"details.search", MuteButton:"details.mute", SettingsButton:"details.settings", MoreButton:"details.more"});
    function detailsButtonSpot(node) { const type = node.type; return type && typeof type !== "string" ? DETAILS_BUTTONS[componentName(type)] || null : null; }
    const renderItemWraps = new WeakMap();
    function detailsRenderItem(render) {
        let Wrapped = renderItemWraps.get(render);
        if (!Wrapped) {
            Wrapped = function () {
                const out = render.apply(this, arguments);
                return out && out.props && typeof out.type === "function" && componentName(out.type) === "NavigationHeader" ?
                    el(wrapInner(out.type, detailsButtonSpot), Object.assign({key:out.key}, out.props)) : out;
            };
            renderItemWraps.set(render, Wrapped);
        }
        return Wrapped;
    }
    function detailsBar(orig, self, args) {
        const out = orig.apply(self, args);
        if (!out || !React) return out;
        return swapWhere(out, 0, node => typeof node.props.renderItem === "function" && Array.isArray(node.props.items),
            node => React.cloneElement(node, {renderItem:detailsRenderItem(node.props.renderItem)}));
    }
    // The details' tabs (useSearchSegmentedControlState 17869): removed tabs are left out of both its items and visibleTabs,
    // so the tab bar and its pages close up together.
    const searchTabCache = new WeakMap(), searchVisibleCache = new WeakMap();
    function searchTabGone(id) { return !!SEARCH_TAB_SPOTS[id] && spotHidden(SEARCH_TAB_SPOTS[id]); }
    function keptCached(cache, list, text, gone) {
        let entry = cache.get(list);
        if (!entry || entry.text !== text) {
            const kept = list.filter(item => !gone(item));
            entry = {text, list:kept.length && kept.length !== list.length ? kept : list};
            cache.set(list, entry);
        }
        return entry.list;
    }
    function searchTabsState(orig, self, args) {
        useSettings("hideAnything");
        const options = args[0];
        if (!options || typeof options !== "object" || !Array.isArray(options.items) || !settings.hideAnythingSpots || !enabled("hideAnything")) return orig.apply(self, args);
        const text = settings.hideAnythingSpots, items = keptCached(searchTabCache, options.items, text, item => !!item && searchTabGone(item.id));
        if (items === options.items) return orig.apply(self, args);
        const next = Array.from(args);
        next[0] = cloneRecord(options, {items});
        if (Array.isArray(options.visibleTabs)) next[0].visibleTabs = keptCached(searchVisibleCache, options.visibleTabs, text, searchTabGone);
        return orig.apply(self, next);
    }
    // New Group above a DM's members (useMemberListAction 11164, the row it hands the member list to draw).
    function memberListAction(orig, self, args) {
        useSettings("hideAnything");
        const out = orig.apply(self, args), options = args[0], channel = options && options.channel;
        let dm = false;
        try { dm = !!channel && typeof channel.isDM === "function" && channel.isDM(); } catch (_) { void _; }
        const mode = !out || !dm || !enabled("hideAnything") ? null : spotHidden("details.newGroup") ? "gone" : hideEditing() ? "edit" : null;
        return React.useMemo(() => {
            if (!mode || typeof out.listActionRenderer !== "function") return out;
            if (mode === "gone") return cloneRecord(out, {listActionRenderer:() => null, listActionHeight:() => 0});
            const render = out.listActionRenderer;
            return cloneRecord(out, {listActionRenderer:function () { return newGroupMarked(render.apply(this, arguments)); }});
        }, [out, mode]);
    }
    // Discord draws New Group inside a wrapper whose paddingTop is the gap above the member list, so the mark goes on the row
    // inside it: around the wrapper it reached far above the row. Its X stays clear of the row's chevron.
    function newGroupMarked(row) {
        if (!row || !row.props) return row;
        const child = row.props.children;
        const mark = node => el(HideMark, {key:node.key != null ? node.key : "details.newGroup", spot:"details.newGroup", base:node, inset:true, arrow:true});
        if (child && typeof child === "object" && !Array.isArray(child) && child.props) return React.cloneElement(row, {children:mark(child)});
        return mark(row);
    }
    // With the voice message button removed, the send button acts as it does where voice messages aren't allowed.
    function withoutVoiceButton(props) {
        useSettings("hideAnything");
        return props && props.canSendVoiceMessage && !hideEditing() && spotHidden("chat.voice") ? cloneRecord(props, {canSendVoiceMessage:false}) : props;
    }
    // The attach menu's buttons (MediaKeyboardBottomSheetActions 10331) are {text, IconComponent, onPress} in a row where each
    // grows to fill it, so the ones left share the width. In removal mode a marked button's icon carries the red X and a tap
    // asks to remove it. Matched by Discord's own icon, never by translated text; Files always stays, so the row is never empty.
    const ATTACH_SPOTS = [[6831, "AppsIcon", "attach.apps"], [11498, "PollsIcon", "attach.polls"], [6812, "ImageIcon", "attach.photos"]];
    const attachMarks = new Map();
    function attachMarked(Icon, key) {
        let Marked = attachMarks.get(key);
        if (!Marked || Marked.base !== Icon) {
            Marked = function (props) {
                return el(RN.View, {style:{position:"relative"}}, el(Icon, props),
                    el(HideBadge, {spot:key, style:[HIDE_MARK.badge, {top:-8, right:-12}]}));
            };
            Marked.base = Icon; attachMarks.set(key, Marked);
        }
        return Marked;
    }
    function attachMenuSpots(props) {
        useSettings("hideAnything");
        const list = props && props.overflowButtons;
        if (!Array.isArray(list) || !enabled("hideAnything")) return props;
        const edit = hideEditing();
        if (!edit && !settings.hideAnythingSpots) return props;
        const icons = new Map();
        ATTACH_SPOTS.forEach(([id, name, key]) => { const Icon = inspectedExport(id, name); if (Icon) icons.set(Icon, key); });
        let changed = false;
        const out = [];
        for (const button of list) {
            const key = button && icons.get(button.IconComponent);
            if (!key) { out.push(button); continue; }
            if (spotHidden(key)) { changed = true; continue; }
            if (!edit) { out.push(button); continue; }
            changed = true;
            out.push(cloneRecord(button, {IconComponent:attachMarked(button.IconComponent, key)}));
        }
        return changed && out.length ? cloneRecord(props, {overflowButtons:out}) : props;
    }
    // The bar that floats over Discord while removal mode is on. It sits beside the whole app (AppContainer 15590),
    // outside Discord's theme, so it only uses plain views and text; a boundary keeps any failure in it from reaching Discord.
    let HideSafe = null;
    function hideSafe() {
        if (HideSafe || !React || !React.Component) return HideSafe;
        HideSafe = class extends React.Component {
            constructor(props) { super(props); this.state = {failed:false}; }
            static getDerivedStateFromError() { return {failed:true}; }
            componentDidCatch(error, info) {
                dlog("E", "ui", "Remove anything's floating bar failed and was hidden: " + dlogText(error) +
                    (info && typeof info.componentStack === "string" ? "\nin components:" + info.componentStack.slice(0, 1500) : ""));
            }
            render() { return this.state.failed ? null : this.props.children; }
        };
        return HideSafe;
    }
    const HIDE_BAR = {wrap:{position:"absolute", left:12, right:12, alignItems:"center", zIndex:9999, elevation:30},
        pill:{flexDirection:"row", alignItems:"center", gap:10, maxWidth:460, paddingLeft:14, paddingRight:6, paddingVertical:6, borderRadius:28,
            backgroundColor:"#111214f2", borderWidth:1, borderColor:"#ffffff1f", shadowColor:"#000000", shadowOpacity:0.35, shadowRadius:12,
            shadowOffset:{width:0, height:4}},
        dot:{width:10, height:10, borderRadius:5, backgroundColor:"#f23f43"},
        title:{color:"#ffffff", fontSize:14, lineHeight:18, fontFamily:"ggsans-Bold", fontWeight:"700", includeFontPadding:false},
        sub:{color:"#b5bac1", fontSize:12, lineHeight:16, fontFamily:"ggsans-Medium", includeFontPadding:false},
        round:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#ffffff14"},
        roundText:{color:"#ffffff", fontSize:15, includeFontPadding:false},
        ghost:{height:36, paddingHorizontal:12, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#ffffff14"},
        done:{height:36, paddingHorizontal:16, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f2"},
        doneText:{color:"#ffffff", fontSize:14, fontFamily:"ggsans-Semibold", fontWeight:"600", includeFontPadding:false}};
    function HideEditBar() {
        useSettings("hideAnything");
        const [, tick] = React.useState(0), last = hideEdit.last, fresh = !!last && Date.now() - last.at < 8000;
        React.useEffect(() => {
            if (!fresh) return undefined;
            const timer = setTimeout(() => tick(n => n + 1), 8000 - (Date.now() - last.at));
            return () => clearTimeout(timer);
        }, [last, fresh]);
        if (!RN || !hideEditing()) return null;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View, n = hiddenSpots().size;
        const sub = fresh ? tr("Removed: {name}", {name:hideSpotTitle(last.key)}) : n ? pl(n, "{n} button removed", "{n} buttons removed") : tr("Tap \u2715 on any button to remove it");
        const button = (key, style, text, textStyle, onPress, label) => el(Press, {key, style, onPress, accessibilityRole:"button", accessibilityLabel:label || text,
            hitSlop:{top:6, bottom:6, left:4, right:4}}, el(RN.Text, {style:textStyle}, text));
        return el(RN.View, {pointerEvents:"box-none", style:[HIDE_BAR.wrap, hideEdit.top ? {top:52} : {bottom:136}]},
            el(RN.View, {style:HIDE_BAR.pill, accessibilityLiveRegion:"polite"},
                el(RN.View, {style:HIDE_BAR.dot}),
                el(RN.View, {style:{flexShrink:1, minWidth:0}},
                    el(RN.Text, {style:HIDE_BAR.title, numberOfLines:1}, tr("Removal mode")),
                    el(RN.Text, {style:HIDE_BAR.sub, numberOfLines:1}, sub)),
                fresh ? button("undo", HIDE_BAR.ghost, tr("Undo"), HIDE_BAR.doneText, () => { haptic("SELECTION"); setSpotHidden(last.key, false); }) : null,
                button("move", HIDE_BAR.round, hideEdit.top ? "\u25BC" : "\u25B2", HIDE_BAR.roundText,
                    () => { haptic("SELECTION"); hideEdit.top = !hideEdit.top; animateLayout(); notify("hideAnythingEdit"); }, tr("Move this bar")),
                button("done", HIDE_BAR.done, tr("Done"), HIDE_BAR.doneText, () => { haptic("SELECTION"); setHideEdit(false); })));
    }
    function appWithHideBar(orig, self, args) {
        const rendered = orig.apply(self, args), Safe = hideSafe();
        // Always the same shape, so turning removal mode on never remounts Discord.
        return el(React.Fragment, null, rendered, Safe ? el(Safe, null, el(HideEditBar)) : el(HideEditBar));
    }
    function hideAnythingHooks(id, exports) {
        if (!exports) return exports;
        switch (id) {
            case 13230: return hookComponent(exports, hideTree(chatAttachSpot));
            case 13236: return hookComponent(exports, hideWhole("chat.apps"));
            case 13240: return hookComponent(exports, hideWhole("chat.gift"));
            case 13254: return hookComponent(exports, hideWhole("chat.voice"));
            case 13253: return exports.default ? replaceValue(exports, "default", propsComponent(exports.default, withoutVoiceButton)) : exports;
            case 14738: return hookComponent(exports, hideTree(dmSpot));
            case 15987: return hookComponent(exports, hideTree(profileSpot));
            case 18330: return hookComponent(exports, hideTree(messagesSpot, messagesGone));
            case 18329: return exports && typeof exports.default === "function" ? hookExport(exports, "default", messagesSpecs) : exports;
            case 18434: return hookExport(exports, "useRedesignGuildHeaderHeight", guildHeaderHeight);
            case 13653: return hookComponent(exports, profileTabsBar, "Tabs");
            case 13654: return hookComponent(exports, segmentedItemMark, "TabItem");
            case 15980: return hookComponent(exports, hideWhole("profile.mutuals"));
            case 14847: return hookComponent(exports, aboutMeCard);
            case 7697: return hookComponent(exports, rolesCard);
            case 15951: return hookComponent(exports, hideWhole("profile.connections"), "UserProfileAccountConnectionsCard");
            case 15866: return hookComponent(exports, noteSpot);
            case 9632: return hookComponent(exports, hideTree(youSpot));
            case 16541: return hookComponent(exports, appWithHideBar);
            case 15773: return hookComponent(exports, profileMenu);
            case 16754: return hookExport(exports, "renderSettingItem", settingItemMark);
            case 16755: return hookExport(exports, "toSettingListItems", settingListItems);
            case 11401: return exports.default ? replaceValue(exports, "default", propsComponent(exports.default, attachMenuSpots)) : exports;
            case 15539: return hookComponent(exports, menuItemMark, "ContextMenuItem");
            case 9286: return hookExport(exports, "useSegmentedControlState", segmentedState);
            case 9288: return hookComponent(exports, segmentedItemMark, "SegmentedControlItem");
            case 14837: return hookComponent(exports, primaryInfo);
            case 13287: return hookComponent(exports, serverHeaderOuter);
            case 15460: return hookComponent(exports, hideTree(guildHeaderSpot));
            case 15466: return hookComponent(exports, hideTree(guildTabSpot));
            case 15389: return hookComponent(hookComponent(exports, hideTree(guildRowSpot), "GuildUnreadAction"), hideTree(guildRowSpot), "GuildActionSheetSecondaryActions");
            case 15474: return hookComponent(exports, hideWhole("guild.emoji"));
            case 13497: return hookComponent(exports, chatBeginning);
            case 13067: return hookComponent(exports, hideWhole("chat.emoji"));
            case 14824: return hookComponent(exports, statusBubble);
            case 19798: return hookComponent(exports, hideWhole("you.friends"));
            case 17911: return hookComponent(exports, hideWhole("you.orbs"));
            case 18436: return hookComponent(exports, channelStickyHeader);
            case 19717: return hookComponent(exports, detailsBar);
            case 19703: return hookExport(exports, "useSearchSegmentedControlState", searchTabsState);
            case 12169: return exports && typeof exports.default === "function" ? hookExport(exports, "default", memberListAction) : exports;
            case 12091: return hookComponent(exports, messageMenu);
            case 12130: return hookComponent(exports, quickReactions);
            case 17236: return hideQuestHooks(exports);
            case 17340: return hideQuestDock(exports);
        }
        return exports;
    }
    // Starting removal mode from Bettercord closes Settings, so you land back in Discord with every button marked.
    function startRemoving() {
        haptic("SELECTION");
        setHideEdit(true);
        try {
            const ref = inspectedExport(5416, "getRootNavigationRef"), nav = ref && ref();
            const state = nav && typeof nav.getRootState === "function" ? nav.getRootState() : null, route = state && state.routes && state.routes[state.index];
            if (route && /settings/i.test(String(route.name))) nav.dispatch({type:"POP", payload:{count:1}, target:state.key});
        } catch (_) { void _; }
    }
    const HIDE_HERO_DARK = {card:{backgroundColor:"#2b2d31", borderRadius:16, padding:16, gap:14},
        badge:{width:44, height:44, borderRadius:22, alignItems:"center", justifyContent:"center", backgroundColor:"#f23f4329"}, icon:{color:"#f23f43"}};
    function HideAnythingHero(props) {
        const s = useThemed("hideHero", c => ({card:cloneRecord(HIDE_HERO_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            badge:HIDE_HERO_DARK.badge, icon:HIDE_HERO_DARK.icon}), HIDE_HERO_DARK);
        const Text = inspectedExport(5762, "Text"), Button = inspectedExport(5776, "Button"), X = bcIcon(10653, "XLargeIcon"), editing = hideEditing();
        const line = (value, variant, color, fallback) => Text ? el(Text, {variant, color}, value) : el(RN.Text, {style:fallback}, value);
        const press = editing ? () => { haptic("SELECTION"); setHideEdit(false); } : startRemoving;
        const label = editing ? tr("Stop removing") : tr("Start removing");
        return el(RN.View, {style:s.card},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:14}},
                popIn("hero:" + editing, el(RN.View, {style:s.badge}, el(X, {size:"md", color:s.icon.color}))),
                el(RN.View, {style:{flex:1, gap:2}},
                    line(editing ? tr("Removal mode is on") : tr("Removal mode"), "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"}),
                    line(tr("Go anywhere in Discord: every button you can remove gets a red \u2715. Tap it, say yes, and it's gone."),
                        "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:14}))),
            Button ? el(Button, {text:label, variant:editing ? "secondary" : "primary", size:"md", grow:true, disabled:!props.on, onPress:press}) :
                el(RN.Text, {onPress:props.on ? press : undefined, style:{color:"#00a8fc", fontWeight:"600"}}, label));
    }
    function HideAnythingSettings() {
        useSettings("hideAnything");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("hideAnything"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow, Button = inspectedExport(5776, "Button");
        const hidden = hiddenSpots(), removed = HIDE_SPOTS.filter(spot => hidden.has(spot[0])).concat(Array.from(hidden).filter(key => !HIDE_SPOT_KEYS[key])
            .map(key => [key, /^settings\./.test(key) ? "settings" : "options", 10750, "SettingsIcon"]));
        const icon = spot => rowIcon(spot[2], spot[3]);
        const groups = [
            on ? null : offCard("status", bcIcon(10653, "XLargeIcon"), "hideAnything"),
            el(HideAnythingHero, {key:"hero", on}),
            removed.length && Row ? el(Group, {key:"removed", title:pl(removed.length, "{n} button removed", "{n} buttons removed")},
                removed.map(spot => el(Row, {key:spot[0], label:hideSpotTitle(spot[0]), subLabel:hidePlaceTitle(spot[1]), icon:icon(spot), disabled:!on,
                    trailing:Button ? el(Button, {text:tr("Bring back"), size:"sm", variant:"secondary", disabled:!on, onPress:() => { haptic("SELECTION"); setSpotHidden(spot[0], false); }}) : undefined,
                    onPress:() => { haptic("SELECTION"); setSpotHidden(spot[0], false); }})).concat(removed.length > 1 ? [el(Row, {key:"all", label:tr("Bring everything back"),
                    icon:rowIcon(17257, "UndoIcon"), disabled:!on, onPress:restoreAllSpots})] : [])) : null]
            .concat(HIDE_PLACES.map(place => el(Group, {key:"place:" + place, title:hidePlaceTitle(place)},
                HIDE_SPOTS.filter(spot => spot[1] === place).map(spot => Switch ? el(Switch, {key:spot[0], label:hideSpotTitle(spot[0]), icon:icon(spot),
                    value:hidden.has(spot[0]), disabled:!on, onValueChange:value => setSpotHidden(spot[0], value)}) : null))))
            .concat([footnote("note", "Switched on means removed. Buttons are only removed on this phone, and the ones left close up with no gap.")]);
        return settingsBody(ui, groups);
    }
    // Discord's own "no Quest to show" answer, so the dock, the space kept for it and its tracking all go away together.
    let noQuestDock = null;
    function questDockHidden() { useSettings("hideAnything"); return spotHidden("you.questBanner"); }
    function hideQuestHooks(exports) {
        const types = inspectedExport(6113, "AdCreativeType");
        if (!types || types.NO_FILL === undefined) return exports;
        noQuestDock = Object.freeze({type:types.NO_FILL});
        // These hooks take no argument and run on every render of the dock: the no-argument call skips the arguments
        // object and apply (Hermes HBC98: 33.7 -> 14.7 us per 100 calls, 2.3x).
        const questHook = (hidden) => {
            const hook = (orig, self, args) => { const value = orig.apply(self, args); return questDockHidden() ? hidden : value; };
            hook.call0 = (orig, self) => { const value = orig.call(self); return questDockHidden() ? hidden : value; };
            return hook;
        };
        exports = hookExport(exports, "useMobileQuestDock", questHook(noQuestDock));
        exports = hookExport(exports, "useMobileQuestDockHeight", questHook(0));
        const questFlag = questHook(false);
        for (const key of ["useIsMobileQuestDockRendered", "useIsMobileQuestDockRenderedBase", "useIsMobileQuestDockVisibleToUser"])
            exports = hookExport(exports, key, questFlag);
        return exports;
    }
    // The dock itself sits in its own component, so switching it off unmounts it instead of changing its hooks.
    function hideQuestDock(exports) {
        const Dock = exports && exports.default;
        if (!Dock) return exports;
        const HiddenQuestDock = function (props) { if (questDockHidden()) return null; const dock = el(Dock, props); return hideEditing() ? hideMarked(dock, "you.questBanner") : dock; };
        HiddenQuestDock.displayName = "QuestDock";
        return replaceValue(exports, "default", HiddenQuestDock);
    }
    // React Native emojis (reaction lists, statuses, the emoji grid) draw a Unicode emoji with the phone's
    // font when forceTextEmoji is set. Only Unicode emojis: custom ones have a CDN picture and a word for a name.
    function systemEmojiProps(props) {
        // A word is a custom emoji's name. Keycaps (#\uFE0F\u20E3, 1\uFE0F\u20E3...) start with a digit or # but
        // are Unicode emojis too, and used to keep Discord's picture.
        if (!emojiInUse || !features.systemEmoji || settings.masterPause || safeModeState.active || !props || props.forceTextEmoji || typeof props.name !== "string" || !props.name ||
            /[A-Za-z_:]/.test(props.name) || /[0-9#*]/.test(props.name) && !/^[0-9#*]\uFE0F?\u20E3$/.test(props.name)) return props;
        const src = props.src, uri = src && typeof src === "object" ? src.uri : src;
        if (uri != null && !(typeof uri === "string" && /^asset:/.test(uri))) return props;
        // An imported emoji font is registered natively as the BettercordEmoji family; asking for it draws React Native emojis with it too.
        patchHit("systemEmoji");
        if (emojiSourceInUse === "file") return cloneRecord(props, {forceTextEmoji:true,
            textEmojiStyle:[props.textEmojiStyle, {fontFamily:"BettercordEmoji"}]});
        return cloneRecord(props, {forceTextEmoji:true});
    }
    function cloneWith(object, key, value) {
        // ES module markers, React tags, symbols and lazy getters are not necessarily enumerable.
        // Object.assign loses them and Metro imports the exports object as a component.
        const descriptors = Object.getOwnPropertyDescriptors(object);
        const old = descriptors[key];
        descriptors[key] = { value, writable: true, configurable: true, enumerable: old ? old.enumerable : true };
        try { return Object.create(Object.getPrototypeOf(object), descriptors); }
        catch (_) { const patch = {}; patch[key] = value; return cloneRecord(object, patch); }
    }
    function replaceValue(object, key, value) {
        const descriptor = Object.getOwnPropertyDescriptor(object, key);
        // Flux/store methods live on prototypes. Shadow them on the same instance:
        // cloning a live store would split dispatch state, subscriptions or private fields.
        if (!descriptor && Object.isExtensible(object)) {
            safeDefineProperty(object, key, {value, writable:true, configurable:true, enumerable:true});
            return object;
        }
        if (descriptor && descriptor.configurable) {
            safeDefineProperty(object, key, { value, writable: true, configurable: true, enumerable: descriptor.enumerable });
            return object;
        }
        if (descriptor && "value" in descriptor && descriptor.writable) { object[key] = value; return object; }
        return cloneWith(object, key, value);
    }
    let hookTagSeq = 0;
    function nextHookTag(prefix, key, operation) {
        hookTagSeq++;
        const label = operation && (operation.bcName || operation.name) ? (operation.bcName || operation.name) : "hook";
        return prefix + ":" + String(key) + ":" + label + "#" + hookTagSeq;
    }
    function runGuardedHook(tag, operation, orig, self, args, isComponent) {
        const entry = debugLog.runtimeErrors.get(tag);
        if (entry && entry.tripped) return orig.apply(self, args);
        let origCalled = false, origResult, origThrew = false, origError;
        const trackedOrig = function () {
            origCalled = true;
            try {
                origResult = orig.apply(this, arguments);
                return origResult;
            } catch (e) {
                origThrew = true;
                origError = e;
                throw e;
            }
        };
        try {
            return operation(trackedOrig, self, args);
        } catch (err) {
            // Never swallow stock Discord errors or React Suspense promises.
            if ((origThrew && err === origError) || (err && typeof err.then === "function")) throw err;
            recordRuntimeError(tag, err);
            // Rules of Hooks: never invoke a React component orig twice in the same render.
            if (origCalled) return origResult;
            return isComponent ? orig.apply(self, args) : orig.apply(self, args);
        }
    }
    function hookExport(exports, key, operation) {
        const orig = exports && exports[key];
        if (typeof orig !== "function") {
            if (settings.debugLog) try {
                dlog("W", "hooks", "couldn't change " + String(key) + ": it's " + (orig === undefined ? "missing" : "a " + (orig === null ? "null" : typeof orig)) +
                    (exports ? " (the module has " + Object.keys(exports).slice(0, 10).join(", ") + ")" : " (no module)"));
            } catch (_) { void _; }
            return exports;
        }
        // Never wrap Reanimated UI-thread worklets (stripping __workletHash/__initData crashes Reanimated) or React class constructors.
        if (orig.__workletHash || orig.__initData || isClassComponent(orig)) {
            if (settings.debugLog) try {
                dlog("W", "hooks", "refused unsafe hook on " + String(key) + (orig.__workletHash || orig.__initData ? " (worklet)" : " (class component)"));
            } catch (_) { void _; }
            return exports;
        }
        // Hot two-argument hooks (permission checks, message lookups) can declare operation.call2(orig, self, a, b):
        // passing `arguments` on to apply is ~3x the cost of the call itself on Hermes.
        // One-argument hooks (RowGenerator.generate) can declare operation.call1(orig, self, a) the same way.
        // Three-argument calls (getMobileOptimizedSrc(src, w, h), the avatar URL builders) can declare
        // operation.call3(orig, self, a, b, c) the same way.
        // Store getters called with no argument or one (getChannelId(), getChannelId(guildId)) declare call0 and call1.
        const tag = nextHookTag("export", key, operation);
        const call3 = operation.call3, call2 = operation.call2, call1 = operation.call1, call0 = operation.call0;
        const patched = typeof call0 === "function" && typeof call1 === "function" ?
            function (a) {
                const ent = debugLog.runtimeErrors.get(tag), n = arguments.length;
                if (ent && ent.tripped) return n === 0 ? orig.call(this) : n === 1 ? orig.call(this, a) : orig.apply(this, arguments);
                try { return n === 0 ? call0(orig, this) : n === 1 ? call1(orig, this, a) : runGuardedHook(tag, operation, orig, this, arguments, false); }
                catch (err) { if (err && typeof err.then === "function") throw err; recordRuntimeError(tag, err); return n === 0 ? orig.call(this) : n === 1 ? orig.call(this, a) : orig.apply(this, arguments); }
            } :
            typeof call0 === "function" ?
            function () {
                const ent = debugLog.runtimeErrors.get(tag);
                if (ent && ent.tripped) return arguments.length === 0 ? orig.call(this) : orig.apply(this, arguments);
                try { return arguments.length === 0 ? call0(orig, this) : runGuardedHook(tag, operation, orig, this, arguments, false); }
                catch (err) { if (err && typeof err.then === "function") throw err; recordRuntimeError(tag, err); return arguments.length === 0 ? orig.call(this) : orig.apply(this, arguments); }
            } :
            typeof call3 === "function" ?
            function (a, b, c) {
                const ent = debugLog.runtimeErrors.get(tag);
                if (ent && ent.tripped) return arguments.length === 3 ? orig.call(this, a, b, c) : orig.apply(this, arguments);
                try { return arguments.length === 3 ? call3(orig, this, a, b, c) : runGuardedHook(tag, operation, orig, this, arguments, false); }
                catch (err) { if (err && typeof err.then === "function") throw err; recordRuntimeError(tag, err); return arguments.length === 3 ? orig.call(this, a, b, c) : orig.apply(this, arguments); }
            } :
            typeof call2 === "function" && typeof call1 === "function" ?
            function (a, b) {
                const ent = debugLog.runtimeErrors.get(tag), n = arguments.length;
                if (ent && ent.tripped) return n === 1 ? orig.call(this, a) : n === 2 ? orig.call(this, a, b) : orig.apply(this, arguments);
                try { return n === 1 ? call1(orig, this, a) : n === 2 ? call2(orig, this, a, b) : runGuardedHook(tag, operation, orig, this, arguments, false); }
                catch (err) { if (err && typeof err.then === "function") throw err; recordRuntimeError(tag, err); return n === 1 ? orig.call(this, a) : n === 2 ? orig.call(this, a, b) : orig.apply(this, arguments); }
            } :
            typeof call2 === "function" ?
            function (a, b) {
                const ent = debugLog.runtimeErrors.get(tag);
                if (ent && ent.tripped) return arguments.length === 2 ? orig.call(this, a, b) : orig.apply(this, arguments);
                try { return arguments.length === 2 ? call2(orig, this, a, b) : runGuardedHook(tag, operation, orig, this, arguments, false); }
                catch (err) { if (err && typeof err.then === "function") throw err; recordRuntimeError(tag, err); return arguments.length === 2 ? orig.call(this, a, b) : orig.apply(this, arguments); }
            } :
            typeof call1 === "function" ?
            function (a) {
                const ent = debugLog.runtimeErrors.get(tag);
                if (ent && ent.tripped) return arguments.length === 1 ? orig.call(this, a) : orig.apply(this, arguments);
                try { return arguments.length === 1 ? call1(orig, this, a) : runGuardedHook(tag, operation, orig, this, arguments, false); }
                catch (err) { if (err && typeof err.then === "function") throw err; recordRuntimeError(tag, err); return arguments.length === 1 ? orig.call(this, a) : orig.apply(this, arguments); }
            } :
            function () { return runGuardedHook(tag, operation, orig, this, arguments, false); };
        copyStatics(patched, orig);
        return replaceValue(exports, key, patched);
    }
    // A wrapper must keep the static members of the function it replaces: resolveAssetSource (81) carries
    // addCustomSourceTransformer and pickScale, which BundleUpdater calls at launch, and Image (328) carries getSize,
    // prefetch and resolveAssetSource. Losing them crashed Discord on start with "undefined is not a function".
    function copyStatics(target, source) {
        const names = Object.getOwnPropertyNames(source);
        for (let i = 0; i < names.length; i++) {
            const name = names[i];
            if (name === "prototype" || name === "arguments" || name === "caller") continue;
            const descriptor = Object.getOwnPropertyDescriptor(source, name);
            if (descriptor) try { safeDefineProperty(target, name, descriptor); } catch (_) { void _; }
        }
        return target;
    }
    // Hook a component export (plain function, or memo/forwardRef object) without breaking React tags.
    function hookComponent(exports, operation, key) {
        key = key || "default";
        const component = exports && exports[key];
        if (component && typeof component === "object" && component.$$typeof) {
            const inner = typeof component.type === "function" ? "type" : typeof component.render === "function" ? "render" : null;
            if (!inner) return exports;
            const orig = component[inner], call2 = operation.call2, call1 = operation.call1;
            if (isClassComponent(orig)) {
                if (settings.debugLog) try { dlog("W", "hooks", "refused class component hook on " + String(key) + " (." + inner + ")"); } catch (_) { void _; }
                return exports;
            }
            const tag = nextHookTag("comp", key, operation);
            const patched = typeof call2 === "function" ?
                function (a, b) {
                    const ent = debugLog.runtimeErrors.get(tag);
                    if (ent && ent.tripped) return arguments.length === 2 ? orig.call(this, a, b) : orig.apply(this, arguments);
                    return runGuardedHook(tag, operation, orig, this, arguments, true);
                } :
                typeof call1 === "function" ?
                function (a) {
                    const ent = debugLog.runtimeErrors.get(tag);
                    if (ent && ent.tripped) return arguments.length === 1 ? orig.call(this, a) : orig.apply(this, arguments);
                    return runGuardedHook(tag, operation, orig, this, arguments, true);
                } :
                function () { return runGuardedHook(tag, operation, orig, this, arguments, true); };
            copyStatics(patched, orig);
            return replaceValue(exports, key, cloneWith(component, inner, patched));
        }
        if (typeof component === "function") {
            if (isClassComponent(component)) {
                if (settings.debugLog) try { dlog("W", "hooks", "refused class component hook on " + String(key)); } catch (_) { void _; }
                return exports;
            }
            const tag = nextHookTag("comp", key, operation);
            const patched = function () { return runGuardedHook(tag, operation, component, this, arguments, true); };
            copyStatics(patched, component);
            return replaceValue(exports, key, patched);
        }
        return hookExport(exports, key, operation);
    }
    // Fix unknown mentions (based on ValidUser by fshin, o.oer and kmmiio99o): a mention of someone Discord hasn't
    // loaded shows as @unknown-user. Instead of a "Fix mentions" button on every message, messages are checked as
    // they arrive or load. Unknown IDs are looked up one at a time with Discord's own getUser (GET /users/:id, which
    // adds the user to UserStore), and each affected message is redrawn so the mention shows the name.
    const MENTION_ID = /<@!?(\d{17,20})>/g;
    const VALID_EVENTS = ["MESSAGE_CREATE", "MESSAGE_UPDATE", "LOAD_MESSAGES_SUCCESS", "LOAD_MESSAGES_AROUND_SUCCESS", "LOCAL_MESSAGES_LOADED"];
    const valid = {dispatcher:null, queue:[], queued:new Set(), tried:new Set(), waiting:new Map(), running:false, refreshing:new Set(), generation:0};
    function mentionIds(text, out) {
        // Most text has no mention at all: one indexOf, no regex run.
        if (typeof text !== "string" || text.indexOf("<@") < 0) return;
        MENTION_ID.lastIndex = 0;
        let match;
        while ((match = MENTION_ID.exec(text))) out.add(match[1]);
    }
    function componentIds(components, out, depth) {
        if (!components || !components.length || depth > 6 || !Array.isArray(components)) return;
        for (let i = 0; i < components.length; i++) {
            const component = components[i];
            if (component) {
                mentionIds(component.content, out);
                if (component.components && component.components.length) componentIds(component.components, out, depth + 1);
            }
        }
    }
    // Every place a raw (server-shaped) message can mention someone: text, embeds, components and forwards.
    function messageMentionIds(message, out) {
        const content = message.content;
        if (typeof content === "string" && content.indexOf("<@") >= 0) mentionIds(content, out);
        const embeds = message.embeds;
        if (embeds && embeds.length && Array.isArray(embeds)) for (let i = 0; i < embeds.length; i++) {
            const embed = embeds[i];
            if (embed) {
                mentionIds(embed.title, out); mentionIds(embed.description, out);
                mentionIds(embed.rawTitle, out); mentionIds(embed.rawDescription, out);
                if (embed.footer) mentionIds(embed.footer.text, out);
                const fields = embed.fields;
                if (fields && fields.length && Array.isArray(fields)) for (let j = 0; j < fields.length; j++) {
                    const field = fields[j];
                    if (field) {
                        mentionIds(field.name, out); mentionIds(field.value, out); mentionIds(field.rawName, out); mentionIds(field.rawValue, out);
                    }
                }
            }
        }
        const comps = message.components;
        if (comps && comps.length) componentIds(comps, out, 0);
        const snapshots = message.message_snapshots || message.messageSnapshots;
        if (snapshots && snapshots.length && Array.isArray(snapshots)) for (let k = 0; k < snapshots.length; k++) {
            const inner = snapshots[k] && snapshots[k].message;
            if (inner) { mentionIds(inner.content, out); if (inner.components && inner.components.length) componentIds(inner.components, out, 0); }
        }
        return out;
    }
    function knownUser(id) { try { return !!(userStore && userStore.getUser(id)); } catch (_) { return true; } }
    function validInit(dispatcher) {
        if (valid.dispatcher || !dispatcher || typeof dispatcher.subscribe !== "function") return;
        valid.dispatcher = dispatcher;
        VALID_EVENTS.forEach(type => dispatcher.subscribe(type, validEvent));
        dispatcher.subscribe("LOGOUT", validReset);
    }
    function validReset() {
        valid.generation++; valid.queue.length = 0; valid.queued.clear(); valid.tried.clear(); valid.waiting.clear(); valid.running = false;
    }
    // One reused set per check: a channel load hands over 50 messages at once.
    const validScratch = new Set();
    function validEvent(event) {
        if (!enabled("validUser") || !event || !userStore) return;
        patchHit("validUser");
        const channelId = event.channelId;
        if (event.message) validMessage(event.message, event.message.channel_id || channelId);
        const msgs = event.messages;
        if (msgs && msgs.length && Array.isArray(msgs)) for (let i = 0; i < msgs.length; i++) {
            const message = msgs[i];
            if (message) validMessage(message, message.channel_id || channelId);
        }
    }
    function validMessage(message, channelId) {
        if (!message || !message.id || !channelId || valid.refreshing.size && valid.refreshing.has(message.id)) return;
        if (validScratch.size) validScratch.clear();
        messageMentionIds(message, validScratch);
        if (!validScratch.size) return;
        const missing = [];
        validScratch.forEach(id => { if (!valid.tried.has(id) && !knownUser(id)) missing.push(id); });
        validScratch.clear();
        if (!missing.length) return;
        // Remember the raw message so it can be redrawn once its people are known.
        const key = channelId + ":" + message.id;
        let entry = valid.waiting.get(key);
        if (!entry) {
            if (valid.waiting.size >= 300) valid.waiting.delete(valid.waiting.keys().next().value);
            valid.waiting.set(key, entry = {channelId, id:message.id, ids:new Set()});
        }
        entry.content = typeof message.content === "string" ? message.content : "";
        entry.embeds = Array.isArray(message.embeds) ? message.embeds : null;
        entry.components = Array.isArray(message.components) ? message.components : null;
        missing.forEach(id => {
            entry.ids.add(id);
            if (!valid.queued.has(id)) { valid.queued.add(id); valid.queue.push(id); }
        });
        // Never dispatch in the middle of Discord's own dispatch.
        if (!valid.running) { valid.running = true; later(validNext, 250); }
    }
    function deletedUser(id) {
        return {id, username:"Deleted User", global_name:null, discriminator:"0000", avatar:null, avatar_decoration_data:null, bot:false, system:false, public_flags:0};
    }
    function validNext() {
        const generation = valid.generation;
        if (!enabled("validUser")) { valid.running = false; return; }
        const id = valid.queue.shift();
        if (id === undefined) { valid.running = false; return; }
        valid.queued.delete(id);
        if (valid.tried.size >= 5000) valid.tried.delete(valid.tried.values().next().value);
        valid.tried.add(id);
        const getUser = inspectedExport(7862, "getUser");
        let wait = 400;
        Promise.resolve().then(() => {
            if (knownUser(id)) return;
            if (typeof getUser !== "function") throw new Error("getUser unavailable");
            return getUser(id);
        }).catch(error => {
            const code = error && (error.status || error.statusCode), body = error && error.body;
            // Only a real "Unknown User" answer means the account is gone; anything else is retried later.
            if (code === 404 || body && body.code === 10013) {
                if (valid.dispatcher) valid.dispatcher.dispatch({type:"USER_UPDATE", user:deletedUser(id)});
            } else {
                valid.tried.delete(id);
                if (code === 429) {
                    const retry = Number(body && body.retry_after);
                    wait = Math.min(60000, Math.max(1000, Number.isFinite(retry) ? retry * 1000 : 5000));
                    if (!valid.queued.has(id)) { valid.queued.add(id); valid.queue.unshift(id); }
                }
            }
        }).then(() => {
            if (generation !== valid.generation) return;
            validRefresh();
            later(validNext, wait);
        });
    }
    // Redraw each waiting message whose people are all known now. Discord keeps a row until its message record
    // changes, so its text is changed for a moment (a zero-width space) and then put back, like ValidUser does.
    function validRefresh() {
        if (!valid.dispatcher) return;
        for (const [key, entry] of Array.from(valid.waiting)) {
            let pending = false;
            entry.ids.forEach(id => { if (!knownUser(id) && (valid.queued.has(id) || !valid.tried.has(id))) pending = true; });
            if (pending) continue;
            valid.waiting.delete(key);
            if (!Array.from(entry.ids).some(knownUser)) continue;
            validRedraw(entry);
        }
    }
    function validRedraw(entry) {
        const dispatch = message => { try { valid.dispatcher.dispatch({type:"MESSAGE_UPDATE", message}); } catch (_) { void _; } };
        const restore = {id:entry.id, channel_id:entry.channelId};
        if (entry.embeds && entry.embeds.length) restore.embeds = entry.embeds.slice();
        if (entry.components && entry.components.length) restore.components = entry.components.slice();
        if (entry.content) restore.content = entry.content;
        valid.refreshing.add(entry.id);
        if (entry.content) {
            const temp = {id:entry.id, channel_id:entry.channelId, content:entry.content + "\u200b"};
            if (restore.embeds) temp.embeds = entry.embeds.slice();
            if (restore.components) temp.components = entry.components.slice();
            dispatch(temp);
            later(() => { dispatch(restore); valid.refreshing.delete(entry.id); }, 120);
        } else {
            // Cloned embed and component arrays make a new record reference by themselves.
            if (restore.embeds || restore.components) dispatch(restore);
            valid.refreshing.delete(entry.id);
        }
    }

    // User activity notifications (based on UserNotif by cywrx and coder.gg): shows a toast when chosen friends or
    // people by user ID change status, start typing or send a message. Friends can be watched all at once or picked
    // one by one from the friend picker, and non-friends who share a server can be added by user ID as a backup.
    // Leaving the app on Android normally closes Discord's Gateway socket (GatewayConnectionStore 5757 ->
    // GatewaySocketSingleton 14713 socket.close(true)) and lets Android suspend timers. While a Quest is running or
    // background push notifications are enabled, keep the socket open and hold Discord's ForegroundServiceManager
    // (10002) wake lock so Quests finish and activity notifications arrive outside the app.
    const BACKGROUND_SERVICE_KEY = "bettercord-background";
    const bgKeepAlive = {active:false, title:"", content:"", socketHooked:false, pauseHooked:false, fg:null, setIsPaused:null};
    function isAppActive() {
        const store = inspectedExport(2124, "default");
        try {
            if (store && typeof store.getState === "function") return store.getState() === "active";
        } catch (_) { void _; }
        try {
            const state = RN && RN.AppState && RN.AppState.currentState;
            if (typeof state === "string" && state) return state === "active";
        } catch (_) { void _; }
        return true;
    }
    function userNotifHasTargets() {
        return !!(enabled("userNotif") && (settings.userNotifStatus || settings.userNotifMessages || settings.userNotifTyping ||
            settings.userNotifLogStatus || settings.userNotifLogMessages || settings.userNotifLogTyping) &&
            (settings.userNotifFriends || userNotif.ids.size > 0));
    }
    function backgroundNeeded() {
        const questBusy = !!(enabled("quests") && (quest.running || quest.enrolling));
        const badgeBusy = !!(enabled("badges") && (badges.current && badgeNeedsGame() || badges.granting));
        const pushListening = !!(settings.userNotifPush && userNotifHasTargets()) || removedPushing();
        return questBusy || badgeBusy || pushListening;
    }
    function inVoiceCall() {
        try {
            const sel = inspectedExport(5147, "default");
            if (sel && typeof sel.getVoiceChannelId === "function" && sel.getVoiceChannelId()) return true;
        } catch (_) { void _; }
        try {
            const rtc = inspectedExport(5449, "default");
            if (rtc && typeof rtc.isConnected === "function" && rtc.isConnected()) return true;
        } catch (_) { void _; }
        return false;
    }
    function bgKeepAliveWatchAppState() {
        if (bgKeepAlive.appWatch || !RN || !RN.AppState || typeof RN.AppState.addEventListener !== "function") return;
        bgKeepAlive.appWatch = true;
        try { RN.AppState.addEventListener("change", () => backgroundSync()); } catch (_) { void _; }
    }
    function unpauseGateway() {
        let fn = bgKeepAlive.setIsPaused;
        if (typeof fn !== "function") {
            const named = inspectedExport(15616, "setIsPaused");
            if (typeof named === "function") fn = named;
        }
        try { if (typeof fn === "function") fn(false); } catch (_) { void _; }
    }
    function bgKeepAliveDetach() {
        const fg = bgKeepAlive.fg || inspectedExport(11077, "default");
        if (!bgKeepAlive.active) return;
        bgKeepAlive.active = false; bgKeepAlive.title = ""; bgKeepAlive.content = "";
        try { if (fg && typeof fg.removeServiceHandler === "function") fg.removeServiceHandler(BACKGROUND_SERVICE_KEY); } catch (_) { void _; }
    }
    function backgroundSync() {
        bgKeepAliveWatchAppState();
        const questBusy = !!(enabled("quests") && (quest.running || quest.enrolling));
        const badgeBusy = !!(enabled("badges") && (badges.current && badgeNeedsGame() || badges.granting));
        const pushListening = !!(settings.userNotifPush && userNotifHasTargets()) || removedPushing();
        const needed = questBusy || badgeBusy || pushListening;
        if (needed) unpauseGateway();
        const fg = bgKeepAlive.fg || inspectedExport(11077, "default");
        // Never hold a dataSync (type 0) ForegroundService while the app is foregrounded or in a voice call:
        // Android 15-17 dataSync timeout/type collisions stop ForegroundService (Lvb/c.b = null), which breaks mobile screenshare!
        if (!needed || isAppActive() || inVoiceCall()) {
            bgKeepAliveDetach();
            return;
        }
        const title = tr("Bettercord");
        const content = questBusy && quest.running ? tr("Now: {name}.", {name:quest.running.name}) :
            questBusy ? tr("Quest Completer") :
            badgeBusy && badges.current ? tr("Playing {name}", {name:badges.current.game.name}) :
            badgeBusy ? tr("Completing badges") : tr("Activity notifications");
        if (bgKeepAlive.active && bgKeepAlive.title === title && bgKeepAlive.content === content && fg) return;
        if (fg && typeof fg.updateServiceHandler === "function") {
            bgKeepAlive.active = true; bgKeepAlive.title = title; bgKeepAlive.content = content;
            try { fg.updateServiceHandler(BACKGROUND_SERVICE_KEY, {title, content, priority:2, type:0, usesGateway:true}); } catch (_) { void _; }
        }
    }
    function hookPauseGateway(exports) {
        if (!exports || bgKeepAlive.pauseHooked) return exports;
        bgKeepAlive.pauseHooked = true;
        const target = typeof exports.setIsPaused === "function" ? exports :
            exports.default && typeof exports.default.setIsPaused === "function" ? exports.default : null;
        if (!target) return exports;
        const origSet = target.setIsPaused;
        bgKeepAlive.setIsPaused = v => origSet.call(target, v);
        let patched = hookExport(target, "setIsPaused", (orig, self, args) => {
            if (args[0] === true && !isAppActive() && backgroundNeeded()) return orig.call(self, false);
            return orig.apply(self, args);
        });
        if (typeof target.getIsPaused === "function") {
            patched = hookExport(patched, "getIsPaused", (orig, self, args) => {
                if (!isAppActive() && backgroundNeeded()) return false;
                return orig.apply(self, args);
            });
        }
        return target === exports ? patched : replaceValue(exports, "default", patched);
    }
    function hookGatewaySocket(exports) {
        const socket = exports && exports.socket;
        if (!socket || typeof socket.close !== "function" || bgKeepAlive.socketHooked) return exports;
        bgKeepAlive.socketHooked = true;
        const origClose = socket.close;
        replaceValue(socket, "close", function (clean) {
            if (clean === true && !isAppActive() && backgroundNeeded()) {
                unpauseGateway();
                return;
            }
            return origClose.apply(this, arguments);
        });
        return exports;
    }
    // Typing repeats every ~9 s while someone keeps typing, so it gets a longer quiet time than status changes.
    const USER_NOTIF_MAX_IDS = 500, USER_NOTIF_COOLDOWN_MS = 8000, USER_NOTIF_TYPING_MS = 60000;
    const USER_NOTIF_EVENTS = ["PRESENCE_UPDATES", "PRESENCE_UPDATE", "MESSAGE_CREATE", "TYPING_START", "CONNECTION_OPEN",
        "CONNECTION_OPEN_SUPPLEMENTAL", "PRESENCES_REPLACE", "OVERLAY_INITIALIZE", "RELATIONSHIP_ADD", "RELATIONSHIP_UPDATE",
        "CONNECTION_RESUMED", "GUILD_CREATE", "IDLE", "LOGOUT"];
    // subscribedGuilds: servers asked for presences on this connection, so each is asked once, not on every event.
    const userNotif = {dispatcher:null, subscribed:false, relationships:null, guilds:null, ids:new Set(), dirty:false,
        statuses:new Map(), cooldowns:new Map(), shown:0, last:null, permissionGranted:null, subscribedGuilds:new Set(), seedQueued:false, subscribeQueued:false};
    // Discord loads this as a TurboModule ("NativePermissionManagerModule", module 7772), so it is not in
    // NativeModules. Looking it up there found nothing and every check reported "allowed", even with
    // Android's notifications switched off for Discord, so the pushes were lost without any warning.
    function userNotifNativePerm() {
        const turbo = inspectedExport(6596, "default");
        if (turbo && typeof turbo.getNotificationAuthorizationStatus === "function") return turbo;
        const native = RN && RN.NativeModules;
        return native && (native.NativePermissionManagerModule || native.NativePermissionManager) || null;
    }
    // The warning row comes from the last check, so coming back from Android's settings (where it was just
    // fixed) has to check again, or the row keeps saying notifications are off.
    function userNotifWatchPermission() {
        if (userNotif.permWatch || !RN || !RN.AppState || typeof RN.AppState.addEventListener !== "function") return;
        try {
            userNotif.permWatch = RN.AppState.addEventListener("change", state => {
                if (state !== "active") return;
                const users = enabled("userNotif") && settings.userNotifPush, removing = enabled("removedAlerts") && settings.removedAlertsPush;
                if (!users && !removing) return;
                const before = userNotif.permissionGranted;
                userNotifCheckPermissions().then(() => { if (removing && before !== userNotif.permissionGranted) notify("removedAlerts"); });
            });
        } catch (_) { void _; }
    }
    function userNotifCheckPermissions() {
        userNotifWatchPermission();
        const perm = userNotifNativePerm();
        if (perm && typeof perm.getNotificationAuthorizationStatus === "function") {
            return Promise.resolve().then(() => perm.getNotificationAuthorizationStatus()).then(code => {
                const ok = code === 2 || code === "authorized" || code === true;
                userNotif.permissionGranted = ok; notify("userNotif");
                return ok;
            }, () => true);
        }
        return Promise.resolve(true);
    }
    function userNotifRequestPermissions(showFeedback) {
        const ui = reviewUI(), pushMod = inspectedExport(13422, "default"), perm = userNotifNativePerm();
        const openSystemSettings = () => {
            try { if (pushMod && typeof pushMod.openNotificationSettings === "function") { pushMod.openNotificationSettings(); return; } } catch (_) { void _; }
            try { if (perm && typeof perm.openSettings === "function") perm.openSettings(); } catch (_) { void _; }
        };
        const askEnableInSystem = () => {
            userNotif.permissionGranted = false; notify("userNotif");
            confirmAction("Allow Discord notifications?",
                "Android notifications are off for Discord. Turn them on in your phone's settings to get alerts while Discord is closed.",
                "Open settings", openSystemSettings);
        };
        const checkStatus = () => userNotifCheckPermissions().then(ok => {
            if (!ok) askEnableInSystem();
            else if (showFeedback) reviewToast(ui, "Notification permission granted", bcIcon(7683,"CircleCheckIcon"));
            return ok;
        });
        if (perm && typeof perm.requestNotificationAuthorization === "function") {
            return Promise.resolve().then(() => perm.requestNotificationAuthorization()).then(() => checkStatus(), () => checkStatus());
        }
        const permsAndroid = RN && RN.PermissionsAndroid;
        if (permsAndroid && typeof permsAndroid.request === "function") {
            const postNotif = permsAndroid.PERMISSIONS && permsAndroid.PERMISSIONS.POST_NOTIFICATIONS || "android.permission.POST_NOTIFICATIONS";
            return Promise.resolve().then(() => permsAndroid.request(postNotif)).then(res => {
                const granted = !res || res === "granted" || (permsAndroid.RESULTS && res === permsAndroid.RESULTS.GRANTED);
                userNotif.permissionGranted = granted; notify("userNotif");
                if (!granted) askEnableInSystem();
                else if (showFeedback) reviewToast(ui, "Notification permission granted", bcIcon(7683,"CircleCheckIcon"));
                return granted;
            }, () => checkStatus());
        }
        return checkStatus();
    }
    // Android's native renderer (NotificationRenderer.displayLocal) builds the notification tag from
    // userInfo.channel_id + userInfo.message_id and posts every local push under notification id 0.
    // Top-level channelId/messageId keys are never read, so pushes used to share one tag and each new
    // one silently replaced the one before it. A unique message_id inside userInfo keeps them all.
    let pushCounter = 0;
    function bettercordPush(title, body) {
        const pushMod = inspectedExport(13422, "default");
        if (!pushMod || typeof pushMod.presentLocalNotification !== "function") return false;
        const mid = "bettercord-" + Date.now().toString(36) + "-" + (++pushCounter);
        try {
            pushMod.presentLocalNotification({alertTitle:title, alertBody:body, userInfo:{message_id:mid}});
            return true;
        } catch (_) { return false; }
    }
    function userNotifPushSend(content, title) {
        if (!settings.userNotifPush || isAppActive()) return;
        bettercordPush(title || tr("Activity notifications"), content);
    }
    function userNotifFriendIds() {
        const store = userNotif.relationships || (userNotif.relationships = inspectedExport(5186, "default"));
        try {
            const list = store && typeof store.getFriendIDs === "function" ? store.getFriendIDs() : null;
            return Array.isArray(list) ? list.filter(id => typeof id === "string" && /^\d{17,20}$/.test(id)) : [];
        } catch (_) { return []; }
    }
    function userNotifIsFriend(id) {
        const store = userNotif.relationships || (userNotif.relationships = inspectedExport(5186, "default"));
        try {
            if (store && typeof store.isFriend === "function") return !!store.isFriend(id);
            if (store && typeof store.getFriendIDs === "function") {
                const list = store.getFriendIDs();
                return Array.isArray(list) && list.includes(id);
            }
        } catch (_) { void _; }
        return false;
    }
    // Called for every presence update Discord receives (hundreds a second in big servers): cheapest checks first. IDs
    // were checked when they were added and friend IDs come from Discord, so no pattern test here.
    function userNotifWatched(id) {
        if (typeof id !== "string" || !(userNotif.ids.has(id) || settings.userNotifFriends && userNotifIsFriend(id))) return false;
        const me = currentUser();
        return !(me && me.id === id);
    }
    // The chat you're looking at right now, while Discord is open: its messages and typing are already on screen.
    function userNotifInView(channelId) {
        if (!channelId || !isAppActive()) return false;
        const store = inspectedExport(5147, "default");
        try {
            const current = store && (typeof store.getCurrentlySelectedChannelId === "function" ? store.getCurrentlySelectedChannelId() :
                typeof store.getChannelId === "function" ? store.getChannelId() : null);
            return current != null && String(current) === String(channelId);
        } catch (_) { return false; }
    }
    function userNotifPersonName(id, fallbackUser) {
        const store = userNotif.relationships || (userNotif.relationships = inspectedExport(5186, "default"));
        try {
            const nick = store && typeof store.getNickname === "function" && store.getNickname(id);
            if (typeof nick === "string" && nick.trim()) return nick.trim();
        } catch (_) { void _; }
        let user = fallbackUser;
        try { if ((!user || !user.username && !user.globalName && !user.global_name) && userStore) user = userStore.getUser(id) || user; } catch (_) { void _; }
        const name = user && (user.globalName || user.global_name || user.username);
        return typeof name === "string" && name.trim() ? name.trim() : id;
    }
    function userNotifStatusName(statusValue) {
        return statusValue === "online" ? tr("Online") : statusValue === "idle" ? tr("Idle") :
            statusValue === "dnd" ? tr("Do Not Disturb") : tr("Offline");
    }
    function userNotifPlace(channelId, guildId) {
        const channel = channelId ? receivedChannel(channelId) : null;
        const gId = guildId || channel && (channel.guild_id || channel.guildId);
        const guilds = userNotif.guilds || (userNotif.guilds = inspectedExport(5115, "default"));
        const guild = guilds && gId && typeof guilds.getGuild === "function" ? guilds.getGuild(gId) : null;
        const raw = channel && typeof channel.name === "string" ? channel.name : "";
        const shownName = raw && features.cleanChannels ? channelNameFormat(channel, raw) : raw;
        const cName = shownName && shownName.trim() ? shownName.trim() : "";
        const gName = guild && typeof guild.name === "string" && guild.name.trim() ? guild.name.trim() : "";
        const isDm = !gId && (!channel || channel.type === 1 || channel.type === 3);
        return {isDm:!!isDm, cName, gName};
    }
    function userNotifSubscribeGuild(guildId, subFn) {
        if (typeof guildId !== "string" || !/^\d{17,20}$/.test(guildId) || userNotif.subscribedGuilds.has(guildId)) return;
        userNotif.subscribedGuilds.add(guildId);
        const sub = subFn !== undefined ? subFn : inspectedExport(12167, "subscribeGuild");
        try {
            if (typeof sub === "function") { sub(guildId); return; }
        } catch (_) { void _; }
        const d = userNotif.dispatcher;
        try { if (d && typeof d.dispatch === "function") d.dispatch({type:"GUILD_SUBSCRIPTIONS", guildId}); } catch (_) { void _; }
    }
    // Discord sends friends' presences by itself; only people who aren't friends need their servers subscribed. Many
    // events ask for this at once (connect, resume, idle, a settings change), so it runs once after them.
    function userNotifSubscribeGuilds() {
        if (userNotif.subscribeQueued) return;
        userNotif.subscribeQueued = true;
        later(() => { userNotif.subscribeQueued = false; userNotifSubscribeGuildsNow(); }, 0);
    }
    function userNotifStrangers() {
        const out = [];
        userNotif.ids.forEach(id => { if (!userNotifIsFriend(id)) out.push(id); });
        return out;
    }
    function userNotifSubscribeGuildsNow() {
        if (!userNotifHasTargets()) return;
        const strangers = userNotifStrangers();
        if (!strangers.length) return;
        const members = inspectedExport(5156, "default"), isMember = members && typeof members.isMember === "function" ? members : null;
        const guilds = userNotif.guilds || (userNotif.guilds = inspectedExport(5115, "default"));
        if (!guilds) return;
        let ids = null;
        try {
            if (typeof guilds.getGuildIds === "function") ids = guilds.getGuildIds();
            else if (typeof guilds.getGuilds === "function") {
                const map = guilds.getGuilds();
                if (map && typeof map === "object") ids = Object.keys(map);
            }
        } catch (_) { void _; }
        if (!Array.isArray(ids)) return;
        const sub = inspectedExport(12167, "subscribeGuild");
        let asked = 0;
        for (let i = 0; i < ids.length && asked < 200; i++) {
            const guildId = ids[i];
            if (userNotif.subscribedGuilds.has(guildId)) continue;
            // Only servers one of them is known to be in; with no member list loaded yet, every server, as before.
            if (isMember) {
                let shared = false, known = false;
                for (let j = 0; j < strangers.length && !shared; j++) {
                    try { const r = isMember.isMember(guildId, strangers[j]); if (r) shared = true; else if (r === false) known = true; } catch (_) { void _; }
                }
                if (!shared && known) continue;
            }
            userNotifSubscribeGuild(guildId, sub);
            asked++;
        }
    }
    function userNotifAllowed(id, kind, quietMs) {
        const now = Date.now(), key = id + ":" + kind, prev = userNotif.cooldowns.get(key) || 0;
        if (now - prev < (quietMs || USER_NOTIF_COOLDOWN_MS)) return false;
        if (userNotif.cooldowns.size >= 500) userNotif.cooldowns.delete(userNotif.cooldowns.keys().next().value);
        userNotif.cooldowns.set(key, now);
        return true;
    }
    function userNotifShow(text, vars) {
        userNotif.shown++;
        userNotif.last = {text, vars};
        const content = tr(text, vars);
        const ui = reviewUI(), Icon = bcIcon(9269, "BellIcon");
        try {
            showToast(ui, "bettercord-user-notif:" + userNotif.shown, content, Icon);
        } catch (_) { void _; }
        userNotifPushSend(content, vars && typeof vars.name === "string" ? vars.name : "");
        notify("userNotif");
    }
    // Every server that loads at startup used to walk the whole friends list again; now it's done once after them.
    // One line in the Activity log; the name is the one you see for them (friend nickname first).
    function userNotifLog(kind, id, user, channelId, guildId, extra) {
        let known = null;
        try { known = userStore && userStore.getUser(id); } catch (_) { void _; }
        const entry = {k:kind, t:Date.now(), u:logUser(known || user, id, userNotifPersonName(id, known || user))};
        if (channelId) logPlace(entry, channelId, guildId);
        if (extra) for (const key in extra) if (extra[key] !== undefined) entry[key] = extra[key];
        logAdd(logs.activity, entry);
    }
    function userNotifSeedSoon() {
        if (userNotif.seedQueued) return;
        userNotif.seedQueued = true;
        later(() => { userNotif.seedQueued = false; userNotifSeedStatuses(true); }, 0);
    }
    function userNotifSeedStatuses(includeOffline) {
        if (!presenceStore || typeof presenceStore.getStatus !== "function") return;
        const seedId = id => {
            if (userNotif.statuses.has(id)) return;
            try {
                const current = presenceStore.getStatus(id);
                if (typeof current === "string" && current && (includeOffline !== false || current !== "offline" && current !== "invisible"))
                    userNotif.statuses.set(id, current);
            } catch (_) { void _; }
        };
        userNotif.ids.forEach(seedId);
        if (!settings.userNotifFriends) return;
        const store = userNotif.relationships || (userNotif.relationships = inspectedExport(5186, "default"));
        try {
            const list = store && typeof store.getFriendIDs === "function" ? store.getFriendIDs() : null;
            if (Array.isArray(list)) for (let i = 0; i < list.length; i++) {
                const id = list[i];
                if (typeof id === "string" && /^\d{17,20}$/.test(id)) seedId(id);
            }
        } catch (_) { void _; }
    }
    function userNotifPresence(update) {
        if (!update || !enabled("userNotif") || !(settings.userNotifStatus || settings.userNotifLogStatus)) return;
        const user = update.user, id = user && user.id || update.userId;
        const nextStatus = typeof update.status === "string" ? update.status : "";
        if (!id || !nextStatus || !userNotifWatched(id)) return;
        let prev = userNotif.statuses.get(id);
        if (prev === undefined && presenceStore && typeof presenceStore.getStatus === "function") {
            try {
                const stored = presenceStore.getStatus(id);
                if (typeof stored === "string" && stored && stored !== nextStatus) prev = stored;
            } catch (_) { void _; }
        }
        // Flux stores update before dispatcher.subscribe listeners run: if a watched friend was offline (never seeded
        // or not yet in statuses) and just came online/idle/dnd, PresenceStore.getStatus(id) already equals nextStatus.
        // Discord sends every friend's presence when it connects, so an unknown friend really was offline. For someone
        // added by ID it only means their presence hadn't arrived yet: learn it quietly instead of saying they came online.
        if (prev === undefined && nextStatus !== "offline" && nextStatus !== "invisible" && userNotifIsFriend(id)) prev = "offline";
        if (userNotif.statuses.size >= 2000 && !userNotif.statuses.has(id))
            userNotif.statuses.delete(userNotif.statuses.keys().next().value);
        userNotif.statuses.set(id, nextStatus);
        if (!prev || prev === nextStatus) return;
        if (settings.userNotifLogStatus) userNotifLog("s", id, user, null, null, {s:nextStatus, p:prev});
        if (!settings.userNotifStatus || !userNotifAllowed(id, "status:" + nextStatus)) return;
        userNotifShow("{name} is now {status}", {name:userNotifPersonName(id, user), status:userNotifStatusName(nextStatus)});
    }
    function userNotifMessage(event) {
        if (!enabled("userNotif") || !(settings.userNotifMessages || settings.userNotifLogMessages) || !event || event.optimistic) return;
        const message = event.message;
        if (!message || message.state === "SENDING") return;
        const author = message.author, id = author && author.id;
        const channelId = message.channel_id || message.channelId || event.channelId;
        if (!id || !userNotifWatched(id)) return;
        // They sent it, so the next time they start typing is news again.
        userNotif.cooldowns.delete(id + ":typing:" + channelId); userNotif.cooldowns.delete(id + ":logTyping:" + channelId);
        if (settings.userNotifLogMessages) userNotifLog("m", id, author, channelId, message.guild_id || message.guildId || event.guildId,
            {m:String(message.id || ""), x:logClip(message.content), f:Array.isArray(message.attachments) && message.attachments.length || undefined});
        if (!settings.userNotifMessages || userNotifInView(channelId) || !userNotifAllowed(id, "message")) return;
        const name = userNotifPersonName(id, author);
        const place = userNotifPlace(channelId, message.guild_id || message.guildId || event.guildId);
        if (place.isDm) userNotifShow("{name} sent you a DM", {name});
        else if (place.cName && place.gName) userNotifShow("{name} sent a message in #{channel} ({server})", {name, channel:place.cName, server:place.gName});
        else if (place.cName) userNotifShow("{name} sent a message in #{channel}", {name, channel:place.cName});
        else userNotifShow("{name} sent a message", {name});
    }
    function userNotifTyping(event) {
        if (!enabled("userNotif") || !(settings.userNotifTyping || settings.userNotifLogTyping) || !event) return;
        const id = event.userId || event.user && event.user.id, channelId = event.channelId || event.channel_id;
        if (!id || !userNotifWatched(id)) return;
        if (settings.userNotifLogTyping && userNotifAllowed(id, "logTyping:" + channelId, USER_NOTIF_TYPING_MS))
            userNotifLog("t", id, event.user, channelId, event.guildId || event.guild_id, null);
        if (!settings.userNotifTyping || userNotifInView(channelId) || !userNotifAllowed(id, "typing:" + channelId, USER_NOTIF_TYPING_MS)) return;
        const name = userNotifPersonName(id, event.user);
        const place = userNotifPlace(channelId, event.guildId || event.guild_id);
        if (place.isDm) userNotifShow("{name} is typing in your DM", {name});
        else if (place.cName && place.gName) userNotifShow("{name} is typing in #{channel} ({server})", {name, channel:place.cName, server:place.gName});
        else if (place.cName) userNotifShow("{name} is typing in #{channel}", {name, channel:place.cName});
        else userNotifShow("{name} is typing", {name});
    }
    function userNotifEvent(event) {
        if (!event || !enabled("userNotif")) return;
        switch (event.type) {
        case "PRESENCE_UPDATES":
            if ((settings.userNotifStatus || settings.userNotifLogStatus) && Array.isArray(event.updates)) for (let i = 0; i < event.updates.length; i++) userNotifPresence(event.updates[i]);
            return;
        case "PRESENCE_UPDATE": userNotifPresence(event); return;
        case "MESSAGE_CREATE": userNotifMessage(event); return;
        case "TYPING_START": userNotifTyping(event); return;
        case "CONNECTION_OPEN":
            // A new connection starts with no subscriptions, so every server can be asked again.
            userNotif.statuses.clear(); userNotif.subscribedGuilds.clear(); userNotifSeedStatuses(false); userNotifSubscribeGuilds(); return;
        case "CONNECTION_OPEN_SUPPLEMENTAL":
        case "PRESENCES_REPLACE":
        case "OVERLAY_INITIALIZE":
            userNotifSeedSoon();
            userNotifSubscribeGuilds();
            return;
        case "RELATIONSHIP_ADD":
        case "RELATIONSHIP_UPDATE":
            userNotifSeedSoon();
            return;
        case "CONNECTION_RESUMED":
        case "IDLE":
            userNotifSubscribeGuilds();
            return;
        case "GUILD_CREATE":
            // A server joined or loaded later: its members may include someone added by ID.
            if (event.guild && event.guild.id) { userNotif.subscribedGuilds.delete(String(event.guild.id)); userNotifSubscribeGuilds(); }
            return;
        case "LOGOUT":
            userNotif.statuses.clear(); userNotif.cooldowns.clear(); userNotif.subscribedGuilds.clear(); userNotif.shown = 0; userNotif.last = null; logForget(logs.activity); notify("userNotif");
            return;
        }
    }
    function userNotifSync() {
        const d = userNotif.dispatcher;
        if (!d || typeof d.subscribe !== "function") return;
        const active = enabled("userNotif");
        if (active && !userNotif.subscribed) {
            userNotif.subscribed = true;
            userNotifSeedStatuses();
            userNotifSubscribeGuilds();
            USER_NOTIF_EVENTS.forEach(type => d.subscribe(type, userNotifEvent));
        } else if (!active && userNotif.subscribed) {
            userNotif.subscribed = false;
            if (typeof d.unsubscribe === "function") USER_NOTIF_EVENTS.forEach(type => d.unsubscribe(type, userNotifEvent));
            userNotif.statuses.clear(); userNotif.cooldowns.clear(); userNotif.subscribedGuilds.clear();
        } else if (active) {
            userNotifSeedStatuses();
            userNotifSubscribeGuilds();
        }
    }
    function userNotifInit(d) {
        if (userNotif.dispatcher || !d || typeof d.subscribe !== "function") return;
        userNotif.dispatcher = d;
        userNotifSync();
    }
    function userNotifSetId(id, wanted) {
        if (typeof id !== "string" || !/^\d{17,20}$/.test(id)) return false;
        if (wanted) {
            if (userNotif.ids.has(id)) return true;
            if (userNotif.ids.size >= USER_NOTIF_MAX_IDS) userNotif.ids.delete(userNotif.ids.values().next().value);
            userNotif.ids.add(id);
            if (presenceStore && typeof presenceStore.getStatus === "function") {
                try { const s = presenceStore.getStatus(id); if (typeof s === "string" && s) userNotif.statuses.set(id, s); } catch (_) { void _; }
            }
        } else if (!userNotif.ids.delete(id)) return true;
        userNotif.dirty = true;
        save();
        backgroundSync();
        notify("userNotif");
        return true;
    }
    function userNotifClearIds() {
        if (!userNotif.ids.size && settings.userNotifFriends) return;
        userNotif.ids.clear();
        userNotif.dirty = true;
        if (!settings.userNotifFriends) {
            settings.userNotifFriends = true;
            dirty.add("userNotifFriends");
            userNotifSeedStatuses();
        }
        save();
        if (enabled("userNotif")) userNotifSubscribeGuilds();
        backgroundSync();
        notify("userNotif");
        reviewToast(reviewUI(), "People list reset", bcIcon(7683,"CircleCheckIcon"));
    }
    function userNotifAvatarUri(user, size) {
        if (!user) return null;
        let uri = null;
        const avatars = inspectedExport(1416, "default");
        try { if (avatars && typeof avatars.getUserAvatarURL === "function") uri = avatars.getUserAvatarURL(user, false, size || 64); } catch (_) { void _; }
        if ((typeof uri !== "string" || !/^https?:\/\//.test(uri)) && typeof user.id === "string" && typeof user.avatar === "string" && user.avatar)
            uri = "https://cdn.discordapp.com/avatars/" + user.id + "/" + user.avatar + ".png?size=" + (size || 64);
        return typeof uri === "string" && /^https?:\/\//.test(uri) ? uri : null;
    }
    // A round avatar like Discord's lists: the picture, or the first letter on a color of its own, with an optional
    // status dot cut out of the corner (ringColor is whatever is behind it, so the cut-out blends in).
    const AVATAR_TINTS = ["#5865f2", "#3ba55c", "#faa61a", "#ed4245", "#eb459e", "#00a8fc", "#9b59b6"];
    function avatarBubble(user, size, statusValue, ringColor) {
        if (!RN) return undefined;
        size = size || 32;
        const uri = RN.Image ? userNotifAvatarUri(user, size >= 40 ? 128 : 64) : null;
        const name = user && (user.globalName || user.global_name || user.username) || "?";
        const id = user && typeof user.id === "string" ? user.id : name;
        let hash = 0; for (let i = 0; i < id.length; i++) hash = (hash * 31 + id.charCodeAt(i)) | 0;
        const face = uri ? el(RN.Image, {source:{uri}, style:{width:size, height:size, borderRadius:size / 2}}) :
            el(RN.View, {style:{width:size, height:size, borderRadius:size / 2, backgroundColor:AVATAR_TINTS[Math.abs(hash) % AVATAR_TINTS.length], alignItems:"center", justifyContent:"center"}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:Math.round(size * 0.42), fontWeight:"700"}}, name.slice(0, 1).toUpperCase()));
        if (!statusValue) return face;
        const dot = Math.max(10, Math.round(size * 0.34));
        return el(RN.View, {style:{width:size, height:size}}, face,
            el(RN.View, {style:{position:"absolute", right:-2, bottom:-2, width:dot + 4, height:dot + 4, borderRadius:(dot + 4) / 2,
                backgroundColor:ringColor || "#2b2d31", alignItems:"center", justifyContent:"center"}},
                el(RN.View, {style:{width:dot, height:dot, borderRadius:dot / 2, backgroundColor:STATUS_HEX[statusValue] || STATUS_HEX.offline}})));
    }
    // Up to four overlapping avatars of the people being watched, like Discord's avatar piles.
    function avatarPile(users, ringColor) {
        if (!users.length || !RN) return null;
        const shown = users.slice(0, 4);
        return el(RN.View, {style:{flexDirection:"row", alignItems:"center"}},
            shown.map((user, i) => el(RN.View, {key:user.id || String(i), style:{marginLeft:i ? -10 : 0, borderRadius:15, borderWidth:2, borderColor:ringColor || "#2b2d31"}},
                avatarBubble(user, 26))));
    }
    // Who is watched right now: every friend while All friends is on, plus the people picked or added by ID.
    function userNotifWatchedIds() {
        const out = settings.userNotifFriends ? userNotifFriendIds() : [];
        userNotif.ids.forEach(id => { if (!out.includes(id)) out.push(id); });
        return out;
    }
    function userNotifAnyEvent() { return !!(settings.userNotifStatus || settings.userNotifMessages || settings.userNotifTyping); }
    function userNotifSummaryTitle() {
        if (!enabled("userNotif")) return tr("Turned off");
        const watched = userNotifWatchedIds().length;
        // All friends with nobody in it: the friends list hasn't loaded (or is empty), not "no one chosen".
        if (!watched) return settings.userNotifFriends ? tr("No friends found") : tr("No one chosen yet");
        if (!userNotifAnyEvent()) return tr("Nothing to notify about");
        // People picked earlier stay saved for People I pick; while they're all friends anyway, it's still "all friends".
        return settings.userNotifFriends && watched === userNotifFriendIds().length ? pl(watched, "Watching {n} friend", "Watching all {n} friends") :
            pl(watched, "Watching {n} person", "Watching {n} people");
    }
    function userNotifSummary() {
        if (!enabled("userNotif")) return tr("Turned off. Switch it on in Features to start.");
        if (!userNotifWatchedIds().length) return settings.userNotifFriends ? tr("Open your friends list once if Discord hasn't loaded it yet.") : tr("Choose who to watch below.");
        if (!userNotifAnyEvent()) return tr("Turn on at least one thing to be notified about.");
        const countLine = userNotif.shown ? pl(userNotif.shown, "Shown {n} notification since Discord opened.", "Shown {n} notifications since Discord opened.") :
            tr("No notifications since Discord opened.");
        return userNotif.last ? countLine + "\n" + tr("Last: {name}", {name:tr(userNotif.last.text, userNotif.last.vars)}) : countLine;
    }
    const USER_NOTIF_DARK = {ring:{backgroundColor:"#2b2d31"}, row:{backgroundColor:"#2b2d31"},
        button:{width:32, height:32, borderRadius:16, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"}};
    function UserNotifSettings() {
        useSettings("userNotif");
        useLanguage();
        const nav = useBettercordNav();
        React.useEffect(() => { if (settings.userNotif) logReady(logs.activity); }, [settings.userNotif]);
        const ui = reviewUI();
        const [query, setQuery] = React.useState(""), [idDraft, setIdDraft] = React.useState(""), [, redraw] = React.useState(0);
        React.useEffect(() => {
            const stores = [userStore, presenceStore, userNotif.relationships || (userNotif.relationships = inspectedExport(5186, "default"))].filter(Boolean);
            const wake = () => redraw(n => n + 1);
            stores.forEach(s => { try { if (typeof s.addChangeListener === "function") s.addChangeListener(wake); } catch (_) { void _; } });
            return () => stores.forEach(s => { try { if (typeof s.removeChangeListener === "function") s.removeChangeListener(wake); } catch (_) { void _; } });
        }, []);
        const theme = useThemed("userNotif", c => ({ring:{backgroundColor:c.CARD_BACKGROUND_DEFAULT}, row:{backgroundColor:c.CARD_BACKGROUND_DEFAULT},
            button:cloneRecord(USER_NOTIF_DARK.button, {backgroundColor:c.BACKGROUND_MOD_SUBTLE})}), USER_NOTIF_DARK);
        if (!React || !RN) return null;
        const ringColor = theme.ring && theme.ring.backgroundColor, rowColor = theme.row && theme.row.backgroundColor;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow, Press = RN.Pressable || RN.View;
        const CheckboxRow = inspectedExport(6856, "TableCheckboxRow"), SearchField = inspectedExport(7421, "SearchBar");
        const on = enabled("userNotif"), allFriends = !!settings.userNotifFriends;
        const friends = userNotifFriendIds(), friendSet = new Set(friends);
        const lookup = id => {
            let user = null, st = "offline";
            try { if (userStore) user = userStore.getUser(id); } catch (_) { void _; }
            try { if (presenceStore && typeof presenceStore.getStatus === "function") st = presenceStore.getStatus(id) || "offline"; } catch (_) { void _; }
            return {id, user, name:userNotifPersonName(id, user), username:user && user.username || "", status:st};
        };
        const friendEntries = friends.map(lookup).sort((a, b) => {
            const aPicked = allFriends || userNotif.ids.has(a.id), bPicked = allFriends || userNotif.ids.has(b.id);
            if (aPicked !== bPicked) return aPicked ? -1 : 1;
            const aOnline = a.status && a.status !== "offline", bOnline = b.status && b.status !== "offline";
            if (aOnline !== bOnline) return aOnline ? -1 : 1;
            return a.name.localeCompare(b.name);
        });
        const searchText = typeof query === "string" ? query : "", cleanQuery = searchText.trim().toLowerCase(), idText = typeof idDraft === "string" ? idDraft : "";
        const filteredFriends = cleanQuery ? friendEntries.filter(f => f.name.toLowerCase().includes(cleanQuery) || f.username.toLowerCase().includes(cleanQuery) || f.id.includes(cleanQuery)) : friendEntries;
        const shownFriends = filteredFriends.slice(0, 60);
        const customIds = [];
        userNotif.ids.forEach(id => { if (!friendSet.has(id)) customIds.push(id); });
        let pickedFriendsCount = 0;
        userNotif.ids.forEach(id => { if (friendSet.has(id)) pickedFriendsCount++; });
        // Unticking one friend while All friends is on starts from everyone, minus that friend.
        const toggleFriend = id => {
            if (!on) return;
            if (allFriends) {
                userNotif.ids.clear();
                friends.forEach(fId => { if (fId !== id && userNotif.ids.size < USER_NOTIF_MAX_IDS) userNotif.ids.add(fId); });
                customIds.forEach(cId => { if (userNotif.ids.size < USER_NOTIF_MAX_IDS) userNotif.ids.add(cId); });
                userNotif.dirty = true;
                setSetting("userNotifFriends", false);
                return;
            }
            userNotifSetId(id, !userNotif.ids.has(id));
        };
        // Switching to "People I pick" keeps everyone who was watched ticked, so nothing goes quiet by surprise.
        const setWho = value => {
            if (!on || (value === "all") === allFriends) return;
            if (value === "all") { setSetting("userNotifFriends", true); return; }
            if (!pickedFriendsCount) {
                friends.forEach(fId => { if (userNotif.ids.size < USER_NOTIF_MAX_IDS) userNotif.ids.add(fId); });
                userNotif.dirty = true;
            }
            setSetting("userNotifFriends", false);
        };
        const handle = entry => entry.username && entry.username !== entry.name ? "@" + entry.username : "";
        const personSub = entry => [handle(entry), userNotifStatusName(entry.status)].filter(Boolean).join(" \u00b7 ");
        const friendRow = entry => {
            const checked = allFriends || userNotif.ids.has(entry.id);
            const avatar = avatarBubble(entry.user || {id:entry.id, username:entry.name}, 32, entry.status, rowColor);
            if (CheckboxRow) return el(CheckboxRow, {key:entry.id, label:entry.name, subLabel:personSub(entry), icon:avatar, checked, disabled:!on, onPress:() => toggleFriend(entry.id)});
            return Row ? el(Row, {key:entry.id, label:(checked ? "\u2713 " : "") + entry.name, subLabel:personSub(entry), icon:avatar, disabled:!on, onPress:() => toggleFriend(entry.id)}) : null;
        };
        const searchBox = friends.length > 5 ? (SearchField ?
            el(SearchField, {key:"search", placeholder:tr("Search friends"), value:searchText, onChange:text => setQuery(String(text || "")), isDisabled:!on}) :
            ui.TextInput ? el(ui.TextInput, {key:"search", placeholder:tr("Search friends"), value:searchText, onChange:text => setQuery(String(text || "")), isDisabled:!on, editable:on}) : null) : null;
        const friendRows = !friends.length ? [Row ? el(Row, {key:"empty", label:tr("No friends found"), subLabel:tr("Open your friends list once if Discord hasn't loaded it yet."), disabled:true}) : null] :
            !shownFriends.length ? [Row ? el(Row, {key:"none", label:tr("No matching friends"), disabled:true}) : null] :
            shownFriends.map(friendRow);
        if (filteredFriends.length > shownFriends.length && Row)
            friendRows.push(el(Row, {key:"more", label:tr("Search to see {n} more", {n:filteredFriends.length - shownFriends.length}), disabled:true}));
        const onIdText = text => setIdDraft(String(text || "").replace(/[^0-9]/g, "").slice(0, 20));
        const validDraft = /^\d{17,20}$/.test(idText);
        const addById = () => {
            if (!on || !validDraft) return;
            const me = currentUser();
            if (me && me.id === idText) { reviewToast(ui, "That's your own user ID", bcIcon(5975,"CircleInformationIcon")); return; }
            userNotifSetId(idText, true);
            const getUser = inspectedExport(7862, "getUser");
            if (!knownUser(idText) && typeof getUser === "function") try { Promise.resolve(getUser(idText)).catch(() => {}); } catch (_) { void _; }
            setIdDraft("");
        };
        const idInput = inputWithButton(ui, "input", {value:idText, keyboardType:"number-pad", maxLength:20, placeholder:tr("User ID"),
            onSubmitEditing:addById, returnKeyType:"done", editable:on, isDisabled:!on}, onIdText, "Add", addById, !on || !validDraft);
        const removeButton = id => el(Press, {style:[theme.button, {opacity:on ? 1 : 0.5}], accessibilityRole:"button", accessibilityLabel:tr("Stop watching"),
            disabled:!on, hitSlop:{top:6, bottom:6, left:6, right:6}, onPress:on ? () => userNotifSetId(id, false) : undefined}, el(bcIcon(6941, "XSmallIcon"), {size:"sm"}));
        const customRows = customIds.map(id => {
            const entry = lookup(id), known = entry.name !== id;
            const sub = known ? [handle(entry), userNotifStatusName(entry.status)].filter(Boolean).join(" \u00b7 ") : tr("Not loaded yet");
            return Row ? el(Row, {key:"id:" + id, label:entry.name, subLabel:sub, icon:avatarBubble(entry.user || {id, username:"#"}, 32, known ? entry.status : null, rowColor),
                trailing:removeButton(id), disabled:!on}) : null;
        });
        // Someone added by ID who hasn't loaded yet is a "#" here too, like their own row, not the first digit of the ID.
        const watchedUsers = userNotifWatchedIds().slice(0, 4).map(lookup).map(e => e.user || {id:e.id, username:e.name !== e.id ? e.name : "#"});
        const groups = [
            on ? el(BettercordStatusCard, {key:"status", title:userNotifSummaryTitle(), IconComponent:bcIcon(9269, "BellIcon"),
                leading:userNotifAnyEvent() && watchedUsers.length ? avatarPile(watchedUsers, ringColor) : null, body:userNotifSummary()}) :
                offCard("status", bcIcon(9269, "BellIcon"), "userNotif"),
            el(Group, {key:"events", title:tr("Notify me when they")},
                switchRow(Switch, "userNotifStatus", "Change status", "Online, Idle, Do Not Disturb or Offline.", rowIcon(10686, "UserCircleIcon")),
                switchRow(Switch, "userNotifMessages", "Send a message", "In DMs or in any server channel your client receives.", rowIcon(6796, "ChatIcon")),
                switchRow(Switch, "userNotifTyping", "Start typing", "In DMs or in a channel you have open.", rowIcon(11534, "KeyboardIcon"))),
            el(Group, {key:"push", title:tr("Outside Discord")},
                switchRow(Switch, "userNotifPush", "Phone notifications", "Also notify you while Discord is closed. Keeps Discord connected, which uses more battery.", rowIcon(7341, "MobilePhoneIcon")),
                settings.userNotifPush && userNotif.permissionGranted === false && Row ?
                    el(Row, {key:"perm", label:tr("Allow notification permission"), subLabel:tr("Android notifications are turned off for Discord. Tap to check or open system settings."),
                        icon:rowIcon(10912, "BellSlashIcon"), variant:"danger", arrow:true, disabled:!on, onPress:() => userNotifRequestPermissions(true)}) : null),
            el(Group, {key:"log", title:tr("Log")},
                logOpenRow(ui, nav, "open", tr("Activity log"), logs.activity, rowIcon(5980, "ClockIcon"), on),
                logChoicesRow(ui, "choices", "userNotif", [
                    ["userNotifLogStatus", tr("Status changes"), tr("Online, Idle, Do Not Disturb or Offline."), rowIcon(10686, "UserCircleIcon"), tr("Status")],
                    ["userNotifLogMessages", tr("Messages"), tr("What they send, and where."), rowIcon(6796, "ChatIcon"), tr("Messages")],
                    ["userNotifLogTyping", tr("Typing"), tr("Once a minute per person and chat."), rowIcon(11534, "KeyboardIcon"), tr("Typing")]], on)),
            el(RN.View, {key:"who", style:{gap:8}},
                groupTitle("title", "Who to watch"),
                bettercordSegmented({key:"choice", value:allFriends ? "all" : "picked", disabled:!on, onChange:setWho,
                    items:[{value:"all", label:tr("All friends")}, {value:"picked", label:tr("People I pick")}]}),
                // The pill and the card at the top already say who's watched, so just what "all" means.
                allFriends ? footnote("allHint", "Everyone on your friends list, new friends too.") : null),
            allFriends ? null : el(RN.View, {key:"friends", style:{gap:8}},
                searchBox,
                el(Group, {title:pickedFriendsCount ? pl(pickedFriendsCount, "Friends \u00b7 {n} picked", "Friends \u00b7 {n} picked") : tr("Friends")}, friendRows)),
            // The caveat sits under the group it's about, not at the bottom of the page.
            el(RN.View, {key:"ids", style:{gap:8}},
                el(Group, {title:tr("People who aren't your friends")},
                    el(RN.View, {key:"input", style:{padding:12}}, idInput),
                    customRows),
                footnote("idsHint", "Discord only sends what they do in servers you share.")),
            // Only when there's someone to clear: with nobody chosen, the switch above already turns All friends back on.
            userNotif.ids.size ? el(Group, {key:"manage", title:tr("Manage")},
                // With All friends already on, resetting only forgets who was picked or added by ID.
                actionRow(ui, "reset", "Reset chosen people", allFriends ? pl(userNotif.ids.size, "Clears {n} person you picked or added by ID.", "Clears {n} people you picked or added by ID.") :
                    tr("Switches All friends back on and clears {count}.", {count:pl(userNotif.ids.size, "{n} chosen person", "{n} chosen people")}),
                    () => confirmAction("Reset chosen people?", allFriends ? "The people you picked and added by ID will be cleared." :
                        "Your picked friends and custom user IDs will be cleared, and All friends will be turned back on.", "Reset", userNotifClearIds),
                    false, true)) : null];
        return settingsBody(ui, groups, {keyboardShouldPersistTaps:"handled"});
    }

    // Settings button on the profile bar ("You bar"), next to the notifications bell. Same button Discord uses for
    // its own bar buttons (YouBarButton 17537), with Discord's settings icon, opening Discord's own settings.
    let youBarParts = null;
    function resolveYouBarParts() {
        if (youBarParts) return youBarParts;
        const Button = inspectedExport(18780, "default"), Icon = inspectedExport(10750, "SettingsIcon");
        if (!Button || !Icon) return null;
        const size = inspectedExport(17245, "YOU_BAR_BUTTON_ICON_SIZE") || 20;
        youBarParts = {Button, Icon, style:{width:size, height:size}};
        return youBarParts;
    }
    function openYouBarQuickSheet() {
        haptic("SELECTION");
        openSimpleSheet("BettercordYouBarSheet", inAppBrandLabel(), [
            {label:tr("Open Bettercord Hub"), IconComponent:bcIcon(18032, "SparklesIcon"), onPress:() => openSettings("BETTERCORD_HUB")},
            features.betterSettingsNav ? {label:tr("Quick Jump palette"), IconComponent:bcIcon(12323, "SpeedometerIcon"), onPress:() => openBettercordQuickJump(null)} : null,
            {label:tr("Quick presets & actions"), IconComponent:bcIcon(17764, "WrenchIcon"), onPress:openPresetsSheet},
            features.materialYou ? {label:tr("Material You"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => openSettings("BETTERCORD_MATERIALYOU")} : (features.customThemes ? {label:tr("Custom Themes"), IconComponent:bcIcon(6812, "ImageIcon"), onPress:() => openSettings("BETTERCORD_CUSTOMTHEMES")} : null),
            {label:tr("Features & patches"), IconComponent:bcIcon(10750, "SettingsIcon"), onPress:() => openSettings("BETTERCORD_PLUGINS")}
        ].filter(Boolean));
    }
    const YOUBAR_BADGE_DARK = {backgroundColor:"#23a55a"};
    function YouBarSettingsButton(props) {
        useSettings("youBarSettings");
        useSettings("reload");
        useSettings("quests");
        useSettings("questRewardsBadge");
        const badgeBg = useThemed("youBarBadge", c => ({backgroundColor:c.TEXT_POSITIVE || c.BACKGROUND_BRAND || "#23a55a"}), YOUBAR_BADGE_DARK);
        if (!enabled("youBarSettings") || !RN) return null;
        const parts = resolveYouBarParts();
        if (!parts) return null;
        const nameplate = !!(props && props.hasNameplate);
        const qReady = features.questRewardsBadge && enabled("questRewardsBadge") ? questClaimableList().length : 0;
        patchHit("youBarSettings");
        const btn = el(parts.Button, {hasNameplate:nameplate, hasBadge:pendingReload.reasons.size > 0 || qReady > 0, accessibilityLabel:tr("Bettercord settings"), onPress:openSettings, onLongPress:openYouBarQuickSheet,
            icon:el(parts.Icon, {size:"custom", style:parts.style, color:nameplate ? "white" : undefined})});
        if (!qReady || !RN.View || !RN.Text) return btn;
        return el(RN.View, {style:{position:"relative"}},
            btn,
            el(RN.View, {pointerEvents:"none", style:[{position:"absolute", top:-2, right:-2, minWidth:16, height:16, borderRadius:8, alignItems:"center", justifyContent:"center", paddingHorizontal:3}, badgeBg]},
                el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700", includeFontPadding:false}}, qReady > 9 ? "9+" : String(qReady))));
    }
    // Opens Bettercord settings, not Discord's. openUserSettings (6801) opens the settings navigator on the screen it's
    // given, and every settings route node, BETTERCORD_PLUGINS too, is one of that navigator's screens (15736
    // getSettingScreens), so Back goes to Discord's settings like when you open Bettercord from there.
    function openSettings(target) {
        ensureFiles();
        // Ensure SettingsRendererConfig (15602) and SettingListRenderer (15733) are initialized before
        // opening SettingsNavigator so BETTERCORD_PLUGINS is registered even on first tap after app restart
        // and SettingsList is non-null so the page never renders a blank black screen (#58).
        if (!status.menu) inspectedExport(16567, "SETTING_RENDERER_CONFIG");
        if (!SettingsList) SettingsList = resolveSettingsList();
        const screen = status.menu ? (typeof target === "string" ? target : "BETTERCORD_HUB") : undefined;
        const open = inspectedExport(8274, "openUserSettings");
        try { if (typeof open === "function") { open(screen ? {screen} : undefined); return; } } catch (_) { void _; }
        try { const ref = inspectedExport(5416, "getRootNavigationRef"); const nav = ref && ref(); if (nav) { nav.navigate("settings", screen ? {screen} : undefined); return; } } catch (_) { void _; }
        if (typeof openBettercordQuickJump === "function") { try { openBettercordQuickJump(null); return; } catch (_) { void _; } }
        openYouBarQuickSheet();
    }
    function youBarButtons(orig, self, args) {
        // Always the same shape, so switching it on or off never remounts the bell.
        const nameplate = args[0] && args[0].hasNameplate;
        let baseBtn = null;
        try { baseBtn = orig.apply(self, args); } catch (_) { baseBtn = null; }
        const children = baseBtn ? [baseBtn] : [];
        if (features.accountSwitcher) children.push(el(YouBarAccountSwitcherButton, {hasNameplate:nameplate}));
        if (features.betterSettingsNav) children.push(el(YouBarQuickJumpButton, {hasNameplate:nameplate}));
        if (features.youBarSettings) children.push(el(YouBarSettingsButton, {hasNameplate:nameplate}));
        return children.length ? el.apply(null, [React.Fragment, null].concat(children)) : baseBtn;
    }

    // Account switcher: unlocks Discord's built-in mobile multi-account engine (MultiAccountStore 13074,
    // MultiAccountActionCreators 13078, YouAccountActionSheet 16836 and ManageAccountsModal 17520), which Discord
    // hides behind isStaffFromRawUser (13076) on mobile. Also places an optional button on the bottom profile bar
    // (YouBarNotificationsButton 17538 / YouBarButton 17537).
    const ACCOUNT_SWITCHER_DEFAULT_LIMIT = 5, ACCOUNT_SWITCHER_RAISED_LIMIT = 50;
    const accountSwitcher = {store:null, origUsers:null, origValidUsers:null, realMaxAccounts:ACCOUNT_SWITCHER_DEFAULT_LIMIT,
        youBarParts:null, registering:false, pushOnlyCurrent:false, pushSyncActive:false, syncing:false, checking:null, invalidTokens:{}, logAt:{}};
    function accountSwitcherLog(key, msg) {
        const now = Date.now();
        if (now - (accountSwitcher.logAt[key] || 0) < 10000) return;
        accountSwitcher.logAt[key] = now;
        dlog("I", "accountSwitcher", msg);
    }
    function multiAccountLimit() {
        // MultiAccountStore (13074) and PushNotificationActionCreators (12128) read MAX_ACCOUNTS /
        // MAX_PUSH_SYNC_ACCOUNTS once at module evaluation time during startup (before bettercord-settings.json
        // finishes restoring settings.accountSwitcher) and permanently cache the number in a closure slot.
        // Always return the raised limit when the patch is built in so CONNECTION_OPEN never splices >5 accounts.
        return features.accountSwitcher ?
            ACCOUNT_SWITCHER_RAISED_LIMIT : accountSwitcher.realMaxAccounts;
    }
    function multiAccountConstants(exports) {
        if (!exports || typeof exports !== "object") return;
        for (const key of ["MAX_ACCOUNTS", "MAX_PUSH_SYNC_ACCOUNTS"]) {
            const desc = Object.getOwnPropertyDescriptor(exports, key);
            if (!desc || !desc.configurable) continue;
            if (typeof desc.value === "number" && desc.value > 0) accountSwitcher.realMaxAccounts = desc.value;
            safeDefineProperty(exports, key, {get:multiAccountLimit, enumerable:desc.enumerable, configurable:true});
        }
    }
    function accountSwitcherCurrentEntry() {
        const me = currentUser();
        if (!me || !me.id) return null;
        const statuses = inspectedExport(13429, "MultiAccountTokenStatus");
        const validStatus = statuses && typeof statuses.VALID === "number" ? statuses.VALID : 2;
        return {id:me.id, avatar:me.avatar || null, username:me.username || "", discriminator:me.discriminator || "0", tokenStatus:validStatus};
    }
    function accountSwitcherWithCurrent(list, validOnly) {
        const base = Array.isArray(list) ? list : [];
        if (!enabled("accountSwitcher")) return base;
        const entry = accountSwitcherCurrentEntry();
        if (!entry) return base;
        const statuses = inspectedExport(13429, "MultiAccountTokenStatus");
        const invalidStatus = statuses && typeof statuses.INVALID === "number" ? statuses.INVALID : 0;
        const filtered = validOnly ? base.filter(u => u && u.tokenStatus !== invalidStatus) : base;
        if (filtered.some(u => u && u.id === entry.id)) return filtered;
        return [entry].concat(filtered);
    }
    function accountSwitcherStore() {
        return accountSwitcher.store || (accountSwitcher.store = inspectedExport(13429, "default"));
    }
    function accountSwitcherUsers() {
        const store = accountSwitcherStore();
        let list = [];
        try {
            if (store && typeof store.getUsers === "function") list = store.getUsers() || [];
            else if (accountSwitcher.origUsers) list = accountSwitcher.origUsers() || [];
        } catch (_) { void _; }
        return accountSwitcherWithCurrent(list, false);
    }
    // Discord's saved data (Storage 510/511) is read asynchronously at startup. Until it has loaded, the saved
    // account list and tokens look empty, so nothing may be written yet.
    function accountSwitcherStorageReady() {
        const storage = inspectedExport(510, "Storage");
        return !storage || storage.hasLoaded !== false;
    }
    function accountSwitcherSync() {
        if (accountSwitcher.syncing || accountSwitcher.checking) return;
        accountSwitcher.syncing = true;
        try {
        const store = accountSwitcherStore();
        // MultiAccountStore is a PersistedStore: initializeIfNeeded() reads the saved list once and then never again.
        // Calling it (or initialize + asyncPersist) before Discord loaded its storage and signed in, as happens on a
        // cold start, read an empty list and saved it over every account (#63). Only Discord initializes the store;
        // Bettercord adds the signed-in account afterwards, and only when it is missing.
        // A PersistedStore saves itself on every change (its constructor adds a change listener that calls
        // asyncPersist), whether or not it has read its saved state yet. Before that, getState() is the empty list
        // the module starts with, so even a bare emitChange() on a cold start saved [] over every account (#69).
        // Nothing here touches the store until Discord has loaded its storage and initialized the store itself.
        const storeReady = !!store && store._isInitialized === true && accountSwitcherStorageReady();
        const me = enabled("accountSwitcher") && storeReady ? currentUser() : null;
        if (me && me.id) {
            const rawTokenMod = safeRequire(1098);
            const tokenMgr = rawTokenMod && typeof rawTokenMod.setToken === "function" ? rawTokenMod :
                rawTokenMod && rawTokenMod.default && typeof rawTokenMod.default.setToken === "function" ? rawTokenMod.default : null;
            try {
                if (tokenMgr && typeof tokenMgr.getToken === "function") {
                    const activeToken = tokenMgr.getToken();
                    // While an account switch is under way, the active token already belongs to the next account but
                    // UserStore still shows the last one. Saving it under the wrong id signs that account out, so
                    // only save a token no other saved account already uses.
                    const users = typeof store.getState === "function" && store.getState() && store.getState().users;
                    const usedByOther = Array.isArray(users) && users.some(u => u && u.id && u.id !== me.id && tokenMgr.getToken(u.id) === activeToken);
                    // A brand-new account (Add account, Create a new account) has no saved token yet, so the check above
                    // can't catch a switch to it. AuthenticationStore (502) only knows who the token signed in as once
                    // the gateway answered: the switch's LOGOUT clears its id, CONNECTION_OPEN sets the new one. Saving
                    // only when that id is the account UserStore shows keeps the next account's token from being filed
                    // under the last one, which made switching back connect as the wrong account and marked it expired.
                    const auth = inspectedExport(502, "default");
                    let session = null;
                    try { session = auth && typeof auth.getId === "function" ? auth.getId() : null; } catch (_) { void _; }
                    if (typeof activeToken === "string" && activeToken && session === me.id && !tokenMgr.getToken(me.id) && !usedByOther) {
                        accountSwitcherLog("setToken", "setToken for active user=" + me.id);
                        tokenMgr.setToken(activeToken, me.id);
                    }
                }
            } catch (_) { void _; }
            try {
                if (typeof store.initialize === "function" && typeof store.getState === "function") {
                    const state = store.getState() || {};
                    const saved = Array.isArray(state.users) ? state.users : [];
                    if (!saved.some(u => u && u.id === me.id)) {
                        store.initialize(cloneRecord(state, {users:accountSwitcherWithCurrent(saved, false), canUseMultiAccountMobile:true}));
                        if (typeof store.asyncPersist === "function") store.asyncPersist();
                    }
                }
            } catch (_) { void _; }
        }
        try { if (storeReady && typeof store.emitChange === "function") store.emitChange(); } catch (_) { void _; }
        notify("accountSwitcher");
        } finally { accountSwitcher.syncing = false; }
    }
    function hookMultiAccountStore(exports) {
        const store = exports && exports.default;
        if (!store) return exports;
        accountSwitcher.store = store;
        if (!accountSwitcher.origUsers && typeof store.getUsers === "function")
            accountSwitcher.origUsers = store.getUsers.bind(store);
        if (!accountSwitcher.origValidUsers && typeof store.getValidUsers === "function")
            accountSwitcher.origValidUsers = store.getValidUsers.bind(store);
        // getCanUseMultiAccountMobile() and getHasLoggedInAccounts() take no argument and are read on every account
        // screen: the no-argument call skips the arguments object and apply (Hermes HBC98: 36.1 -> 16.4 us per 100 calls, 2.2x).
        const canUseMulti = function (orig, self, args) {
            return enabled("accountSwitcher") ? true : orig.apply(self, args);
        };
        canUseMulti.call0 = function (orig, self) { return enabled("accountSwitcher") ? true : orig.call(self); };
        // getUsers() and getValidUsers() are no-argument reads too (Hermes HBC98: 18.0 -> 9.5 us per 25 rounds of both, switcher off).
        const usersAnswer = res => enabled("accountSwitcher") ? accountSwitcherWithCurrent(res, false) : res;
        const usersHook = (orig, self, args) => usersAnswer(orig.apply(self, args));
        usersHook.call0 = (orig, self) => usersAnswer(orig.call(self));
        const validAnswer = res => {
            if (!enabled("accountSwitcher")) return res;
            let list = accountSwitcherWithCurrent(res, true);
            if (accountSwitcher.pushSyncActive) {
                const tokens = accountTokens();
                list = list.filter(u => {
                    if (!u || !u.id) return false;
                    const bad = accountSwitcher.invalidTokens[u.id];
                    if (!bad) return true;
                    try { const cur = tokens && typeof tokens.getToken === "function" ? tokens.getToken(u.id) : null; return cur !== bad; } catch (_) { return true; }
                });
            }
            // A push sync with Notifications from every account off: only the signed-in account (see accountSwitcherPushSync).
            if (accountSwitcher.pushOnlyCurrent) { const me = currentUser(); return me ? list.filter(u => u && u.id === me.id) : list; }
            return list;
        };
        const validHook = (orig, self, args) => validAnswer(orig.apply(self, args));
        validHook.call0 = (orig, self) => validAnswer(orig.call(self));
        const hasAccounts = function (orig, self, args) {
            const res = orig.apply(self, args);
            return enabled("accountSwitcher") ? (res || accountSwitcherUsers().length > 0) : res;
        };
        hasAccounts.call0 = function (orig, self) {
            const res = orig.call(self);
            return enabled("accountSwitcher") ? (res || accountSwitcherUsers().length > 0) : res;
        };
        let patched = hookExport(store, "getCanUseMultiAccountMobile", canUseMulti);
        patched = hookExport(patched, "getUsers", usersHook);
        patched = hookExport(patched, "getValidUsers", validHook);
        patched = hookExport(patched, "getHasLoggedInAccounts", hasAccounts);
        const out = replaceValue(exports, "default", patched);
        if (enabled("accountSwitcher")) accountSwitcherSync();
        return out;
    }
    // Notifications from every account (#126). Discord already has multi-account push: with
    // canUseMultiAccountNotifications (MultiAccountStore 13074, true once Account switcher unlocks multi-account),
    // NotificationTokenManager (15471) registers the phone through PushNotificationActionCreators.syncDevice (13073),
    // a PUT /users/@me/devices/sync carrying a push_sync_token for each saved account (getValidUsers, current first).
    // The server replaces the phone's list on every sync, and Android labels a notification with its account. With the
    // switch off the same sync sends only the signed-in account, so the others stop notifying here. syncDevice reads
    // getValidUsers synchronously, before its first await, so the flag only has to hold for the call itself.
    function accountSwitcherPushSync(orig, self, args) {
        if (!enabled("accountSwitcher")) return orig.apply(self, args);
        const onlyCurrent = settings.accountSwitcherNotify === false;
        accountSwitcher.pushSyncActive = true;
        if (onlyCurrent) accountSwitcher.pushOnlyCurrent = true;
        try { return orig.apply(self, args); }
        finally { accountSwitcher.pushSyncActive = false; if (onlyCurrent) accountSwitcher.pushOnlyCurrent = false; }
    }
    // Switching sends the account's saved token to Discord's gateway. When it has stopped working since it was last
    // checked (changed password, signed out elsewhere, an old export), the gateway closes with 4004 and
    // AuthenticationStore (502) signs you out of everything, not just that account (#137). Every switch (Bettercord
    // settings, Discord's own account sheet, a notification from another account) goes through
    // MultiAccountActionCreators.switchAccount (13078), so the token is checked there first, the way
    // validateMultiAccountTokens does: GET /users/@me with it, and the same account has to answer. A token Discord
    // refuses is marked expired (Discord's own MULTI_ACCOUNT_VALIDATE_TOKEN_FAILURE) and Add account opens to sign in
    // again; no answer at all (offline) switches as before.
    function accountSwitchCheck(userId, token) {
        const http = inspectedExport(1287, "HTTP"), endpoints = inspectedExport(1071, "Endpoints");
        if (!http || typeof http.get !== "function") return Promise.resolve("unknown");
        let status = 0;
        // Its own interceptResponse: Discord's global one (captcha, MFA screens) never sees this check.
        const interceptResponse = (response, retry, cancel) => {
            if (!response || response.ok || typeof cancel !== "function") return false;
            status = response.status;
            const error = new Error("HTTP " + response.status); error.status = response.status;
            cancel(error);
            return true;
        };
        const url = endpoints && endpoints.ME || "/users/@me";
        return Promise.resolve().then(() => http.get({url, headers:{authorization:token}, interceptResponse})).then(
            res => res && res.body && typeof res.body.id === "string" ? (res.body.id === userId ? "valid" : "invalid") : "unknown",
            error => { const code = status || error && error.status; return code === 401 || code === 403 ? "invalid" : "unknown"; });
    }
    function accountSwitchChecked(orig, self, args) {
        const userId = args[0];
        if (!enabled("accountSwitcher") || typeof userId !== "string" || !userId) return orig.apply(self, args);
        const me = currentUser();
        if (me && me.id === userId) return orig.apply(self, args);
        const tokens = accountTokens();
        let token = null;
        try { token = tokens && typeof tokens.getToken === "function" ? tokens.getToken(userId) : null; } catch (_) { void _; }
        // No saved token: Discord's own switchAccount already refuses and marks the account expired.
        if (typeof token !== "string" || !token) return orig.apply(self, args);
        if (accountSwitcher.checking === userId) return Promise.resolve();
        accountSwitcher.checking = userId;
        return accountSwitchCheck(userId, token).then(result => {
            accountSwitcher.checking = null;
            const now = currentUser();
            if (now && now.id === userId) return undefined;
            let still = null;
            try { still = tokens.getToken(userId); } catch (_) { void _; }
            accountSwitcherLog("check:" + userId, "accountSwitchCheck user=" + userId + " result=" + result);
            // Signed in to it again while the check ran: switch with the new token.
            if (result !== "invalid" || still !== token) {
                if (result === "valid" || still !== token) delete accountSwitcher.invalidTokens[userId];
                return orig.apply(self, args);
            }
            accountSwitcher.invalidTokens[userId] = token;
            accountSwitcherLog("fail:" + userId, "MULTI_ACCOUNT_VALIDATE_TOKEN_FAILURE user=" + userId);
            const d = inspectedExport(572, "default");
            try { if (d && typeof d.dispatch === "function") d.dispatch({type:"MULTI_ACCOUNT_VALIDATE_TOKEN_FAILURE", userId}); } catch (_) { void _; }
            notify("accountSwitcher");
            openAddAccountModal();
            return undefined;
        }, () => { accountSwitcher.checking = null; return orig.apply(self, args); });
    }
    // Removing a saved account runs TokenManager.removeToken(id) (MultiAccountStore 13074), which also clears the active
    // sign-in when that account's saved token is the one in use. A list left with the active token under another
    // account (the import and mid-switch mix-ups above, or Discord's own token collisions) then signed you out on the
    // next start for removing someone else. The account still goes; your own sign-in is put back.
    function accountRemoveKeepingSession(orig, self, args) {
        const userId = args[0], me = currentUser(), tokens = accountTokens();
        if (!enabled("accountSwitcher") || !tokens || typeof tokens.getToken !== "function" || !me || me.id === userId) return orig.apply(self, args);
        let active = null;
        try { active = tokens.getToken(); } catch (_) { void _; }
        try { return orig.apply(self, args); }
        finally {
            try { if (typeof active === "string" && active && tokens.getToken() !== active) tokens.setToken(active); } catch (_) { void _; }
        }
    }
    function hookMultiAccountActions(exports) {
        const hooks = [["switchAccount", accountSwitchChecked], ["removeAccount", accountRemoveKeepingSession]];
        for (const [key, hook] of hooks) {
            if (exports && typeof exports[key] === "function") exports = hookExport(exports, key, hook);
            if (exports && exports.default && typeof exports.default[key] === "function") exports = replaceValue(exports, "default", hookExport(exports.default, key, hook));
        }
        return exports;
    }
    function hookPushNotificationActions(exports) {
        const actions = exports && exports.default;
        if (actions && typeof actions.syncDevice === "function") hookExport(actions, "syncDevice", accountSwitcherPushSync);
        return exports;
    }
    // Sync again right away when the switch changes, instead of at Discord's next start.
    function accountSwitcherPushResync() {
        const manager = inspectedExport(16387, "default");
        try { if (manager && manager.token && manager.canSync && typeof manager.registerToken === "function") manager.registerToken(); } catch (_) { void _; }
    }
    function hookIsStaffForMultiAccount(exports) {
        if (!exports) return exports;
        // isStaff(user) is asked on many renders: the one-argument call skips the arguments object and apply
        // (Hermes HBC98: 40.0 -> 22.5 us per 100 calls, 1.78x).
        const answer = (res, user) => {
            if (res || !enabled("accountSwitcher")) return res;
            const me = currentUser();
            if (!me) return res;
            if (user && user.id === me.id) return true;
            const store = accountSwitcherStore();
            try { if (store && typeof store.getCanUseMultiAccountMobile === "function" && !store.getCanUseMultiAccountMobile()) return true; } catch (_) { void _; }
            return res;
        };
        const wrap = (orig, self, args) => answer(orig.apply(self, args), args[0]);
        wrap.call1 = (orig, self, user) => answer(orig.call(self, user), user);
        if (typeof exports.default === "function") exports = hookExport(exports, "default", wrap);
        if (typeof exports.isStaffFromRawUser === "function") exports = hookExport(exports, "isStaffFromRawUser", wrap);
        return exports;
    }
    function openAccountSwitcherSheet() {
        accountSwitcherSync();
        const showSheet = inspectedExport(18758, "showYouAccountActionSheet");
        try { if (typeof showSheet === "function") { showSheet(false); return; } } catch (_) { void _; }
        openManageAccounts();
    }
    function openManageAccounts(screen) {
        accountSwitcherSync();
        if (!screen) {
            const screens = inspectedExport(18765, "ManageAccountsScreens");
            screen = screens && screens.MANAGE_ACCOUNTS || "manage_accounts";
        }
        const openModal = inspectedExport(18763, "default");
        try { if (typeof openModal === "function") { openModal(screen); return; } } catch (_) { void _; }
    }
    function openAddAccountModal() {
        const screens = inspectedExport(18765, "ManageAccountsScreens");
        const loginRoute = screens && screens.LOGIN || "login";
        openManageAccounts(loginRoute);
    }
    // Create a new account (#86): Discord's Add account screen (Login 6900 with isMultiAccount) only signs in, and
    // ManageAccountsModal (17520) only registers four screens (MANAGE_ACCOUNTS, LOGIN, MFA,
    // ACCOUNT_DISABLED_OR_DELETION_SCHEDULED). The Add account screen gets a "Create a new account" link drawn with
    // Discord's own LinkButton, next to "Forgot your password?", so the screen keeps Discord's look. The modal also
    // mounts Discord's sign-up screens (REGISTER_IDENTITY, REGISTER_DISPLAY_NAME, REGISTER_ACCOUNT_INFORMATION,
    // VERIFY_PHONE, AGE_GATE…) from RegistrationStepsUtils.getAllAuthScreens (17064) inside
    // TrackRegistrationContext (17062). When registerFull (17076) succeeds, its REGISTER_SUCCESS token goes to
    // switchAccountToken (6186) instead of replacing the signed-in token, so the new account is added next to the
    // others.
    // AuthStates (1087) values of Discord's sign-up steps, including the screens they open along the way.
    const REGISTRATION_ROUTES = ["REGISTER_IDENTITY", "REGISTER_DISPLAY_NAME", "REGISTER_ACCOUNT_INFORMATION", "VERIFY_PHONE",
        "AGE_GATE", "AGE_GATE_UNDERAGE", "COUNTRY_SELECT", "EXTERNAL_LINK"];
    function resetMultiAccountRegistration() {
        const resetReg = inspectedExport(18234, "resetRegistration");
        try { if (typeof resetReg === "function") resetReg(); } catch (_) { void _; }
    }
    function registerIdentityRoute() {
        return "register_identity";
    }
    function addAccountLogin(orig, self, args) {
        // Login itself calls useNavigation; calling it here too, before any early return, keeps the hook order
        // stable when Account switcher is toggled. Inside the Add account modal it's the modal's own stack.
        const useNav = inspectedExport(1506, "useNavigation");
        let nav = null;
        try { if (typeof useNav === "function") nav = useNav(); } catch (_) { void _; }
        const rendered = orig.apply(self, args);
        const props = args[0];
        if (!enabled("accountSwitcher") || !props || !props.isMultiAccount || !React) return rendered;
        const LinkButton = inspectedExport(7323, "LinkButton");
        if (typeof LinkButton !== "function" && !(LinkButton && LinkButton.$$typeof)) return rendered;
        const onRegister = () => {
            resetMultiAccountRegistration();
            const route = registerIdentityRoute();
            try { if (nav && typeof nav.navigate === "function") { nav.navigate(route); return; } } catch (_) { void _; }
            openManageAccounts(route);
        };
        try {
            let added = false;
            const isLink = child => child && typeof child === "object" && child.type === LinkButton;
            const withRegister = cloneTree(rendered, function (node, nodeProps) {
                if (added) return nodeProps;
                const kids = nodeProps.children;
                const list = Array.isArray(kids) ? kids : [kids];
                let last = -1;
                for (let i = 0; i < list.length; i++) if (isLink(list[i])) last = i;
                if (last < 0) return nodeProps;
                added = true;
                const next = list.slice();
                next.splice(last + 1, 0, el(LinkButton, {key:"bettercord-register", text:tr("Create a new account"), onPress:onRegister}));
                return cloneRecord(nodeProps, {children:next});
            }, 0, () => added);
            return withRegister;
        } catch (e) {
            dlog("W", "accountSwitcher", e);
            return rendered;
        }
    }
    // One screen per sign-up step. Built in its own function: the pinned hermesc compiles let/const in a loop body
    // as one shared variable, so closures made inside the loop all saw the last screen (COMPANION_REMOTE_AUTH, the
    // endless "Connecting…" page) instead of their own.
    function registrationScreen(screenType, routeName, cfg, parts) {
        const options = routeProps => {
            const nav = routeProps && routeProps.navigation;
            const opts = {headerTitle:typeof cfg.headerTitle === "function" ? cfg.headerTitle : () => null};
            if (cfg.headerShown === false) opts.headerShown = false;
            if (parts.HeaderBackImage && parts.BackButtonWithTracking && nav && typeof nav.goBack === "function") {
                const backImage = () => el(parts.HeaderBackImage, {});
                opts.headerLeft = headerProps => {
                    const backProps = cloneRecord(headerProps, {backImage});
                    return typeof cfg.headerLeft === "function" ? cfg.headerLeft(backProps) : el(parts.BackButtonWithTracking, backProps);
                };
            }
            return opts;
        };
        const screenProps = {key:"bettercord-auth:" + routeName, name:routeName, options};
        if (typeof cfg.render === "function") screenProps.children = p => cfg.render(p && p.route && p.route.params, p && p.navigation);
        else screenProps.component = cfg.screen;
        return el(screenType, screenProps);
    }
    function manageAccountsModalWithRegister(orig, self, args) {
        const rendered = orig.apply(self, args);
        if (!enabled("accountSwitcher") || !rendered || !React) return rendered;
        const getAllAuthScreens = inspectedExport(18233, "getAllAuthScreens");
        if (typeof getAllAuthScreens !== "function") return rendered;
        let authScreens = null;
        try { authScreens = getAllAuthScreens(); } catch (_) { void _; }
        if (!authScreens || typeof authScreens !== "object") return rendered;
        const parts = {BackButtonWithTracking:inspectedExport(18241, "BackButtonWithTracking"), HeaderBackImage:inspectedExport(6885, "HeaderBackImage")};
        const TrackRegistrationContext = inspectedExport(18231, "TrackRegistrationContext");
        const getTrackRegTransition = inspectedExport(18241, "getTrackRegTransition");
        let patched = false;
        const tree = cloneTree(rendered, function (node, nodeProps) {
            if (patched) return nodeProps;
            const kids = nodeProps.children;
            if (!Array.isArray(kids) || kids.length < 2) return nodeProps;
            let screenType = null;
            const existingNames = new Set();
            for (let i = 0; i < kids.length; i++) {
                const k = kids[i];
                if (k && typeof k === "object" && k.props && typeof k.props.name === "string" && (k.props.component || k.props.children)) {
                    screenType = k.type;
                    existingNames.add(k.props.name);
                }
            }
            if (!screenType || (!existingNames.has("login") && !existingNames.has("LOGIN"))) return nodeProps;
            patched = true;
            const next = kids.slice();
            const keys = Object.keys(authScreens);
            for (let i = 0; i < keys.length; i++) {
                const routeName = keys[i];
                // Only the sign-up steps: Welcome, Log in with Meta Horizon and the rest stay out of the Add account modal.
                if (existingNames.has(routeName) || REGISTRATION_ROUTES.indexOf(routeName) < 0) continue;
                const cfg = authScreens[routeName];
                if (!cfg || (typeof cfg.render !== "function" && !cfg.screen)) continue;
                next.push(registrationScreen(screenType, routeName, cfg, parts));
            }
            return cloneRecord(nodeProps, {children:next});
        }, 0, () => patched);
        if (TrackRegistrationContext && typeof getTrackRegTransition === "function") {
            let trackVal = null;
            try { trackVal = getTrackRegTransition({current:undefined}); } catch (_) { void _; }
            if (trackVal) return el(TrackRegistrationContext.Provider || TrackRegistrationContext, {value:trackVal}, tree);
        }
        return tree;
    }
    function hookRegisterForMultiAccount(exports) {
        if (!exports || typeof exports !== "object") return exports;
        const wrapRegister = function (orig, self, args) {
            if (!enabled("accountSwitcher") || !currentUser() || accountSwitcher.registering) return orig.apply(self, args);
            accountSwitcherSync();
            const d = inspectedExport(572, "default");
            const authActions = inspectedExport(5910, "default");
            if (!d || typeof d.dispatch !== "function" || !authActions || typeof authActions.switchAccountToken !== "function") {
                return orig.apply(self, args);
            }
            // registerFull dispatches REGISTER_SUCCESS {token}; AuthenticationStore would then swap the signed-in
            // token in place. Hold it back and switch to the new account the way Add account does.
            const realDispatch = d.dispatch;
            let capturedToken = null;
            accountSwitcher.registering = true;
            d.dispatch = function (event) {
                if (event && event.type === "REGISTER_SUCCESS" && typeof event.token === "string" && event.token) {
                    capturedToken = event.token;
                    return Promise.resolve();
                }
                return realDispatch.apply(this, arguments);
            };
            const restore = () => { accountSwitcher.registering = false; if (d.dispatch !== realDispatch) d.dispatch = realDispatch; };
            let res;
            try {
                res = orig.apply(self, args);
            } catch (err) {
                restore();
                throw err;
            }
            return Promise.resolve(res).then(val => {
                restore();
                // A token equal to the signed-in one would only reconnect to the same account; never switch to it.
                const tokenMgr = inspectedExport(1098, "getToken") ? safeRequire(1098) : null;
                let activeToken = null;
                try { activeToken = tokenMgr ? tokenMgr.getToken() : null; } catch (_) { void _; }
                if (capturedToken && capturedToken !== activeToken) {
                    try { authActions.switchAccountToken(capturedToken, true); } catch (_) { void _; }
                }
                return val;
            }, err => {
                restore();
                throw err;
            });
        };
        if (typeof exports.registerFull === "function") exports = hookExport(exports, "registerFull", wrapRegister);
        if (typeof exports.default === "function") exports = hookExport(exports, "default", wrapRegister);
        return exports;
    }
    // Every request carries the signed-in account's token (superagentPatch adds Authorization unless the request sets
    // it). Discord's Add account login sends authorization:"" for that reason, but its sign-up requests never had to:
    // signed in, POST /auth/register and /auth/register/phone ran as the current account, the token that came back
    // was that account's own, and the switch reconnected to the same account ("Switch failed, sorry :("). Sign-up
    // requests made while signed in now go out signed out, like the Add account login.
    function isSignUpUrl(url) {
        if (typeof url !== "string") return false;
        const endpoints = inspectedExport(1071, "Endpoints");
        const register = endpoints && endpoints.REGISTER || "/auth/register";
        const registerPhone = endpoints && endpoints.REGISTER_PHONE || "/auth/register/phone";
        return url === register || url === registerPhone;
    }
    function signUpSignedOut(orig, self, args) {
        const options = args[0];
        if (!enabled("accountSwitcher") || !options || typeof options !== "object" || !isSignUpUrl(options.url) || !currentUser())
            return orig.apply(self, args);
        const next = Array.prototype.slice.call(args);
        next[0] = cloneRecord(options, {headers:cloneRecord(options.headers || {}, {authorization:""})});
        return orig.apply(self, next);
    }
    function hookTrackedHttpForSignUp(exports) {
        const http = exports && exports.default;
        if (http && typeof http.post === "function") hookExport(http, "post", signUpSignedOut);
        return exports;
    }
    function switchToAccount(userId) {
        if (typeof userId !== "string" || !userId) return;
        const me = currentUser();
        if (me && me.id === userId) return;
        accountSwitcherSync();
        const rawActions = safeRequire(13433);
        const actions = rawActions && typeof rawActions.switchAccount === "function" ? rawActions : rawActions && rawActions.default;
        const locs = inspectedExport(13430, "MultiAccountSwitchLocation");
        const location = locs && (locs.MANAGE_ACCOUNTS_MODAL || locs.YOU_ACCOUNT_ACTION_SHEET) || "manage_accounts_modal";
        try {
            if (actions && typeof actions.switchAccount === "function") {
                actions.switchAccount(userId, undefined, location);
                return;
            }
        } catch (_) { void _; }
    }
    function removeSavedAccount(userId) {
        if (typeof userId !== "string" || !userId) return;
        const me = currentUser();
        if (me && me.id === userId) return;
        const rawActions = safeRequire(13433);
        const actions = rawActions && typeof rawActions.removeAccount === "function" ? rawActions : rawActions && rawActions.default;
        try { if (actions && typeof actions.removeAccount === "function") actions.removeAccount(userId); } catch (_) { void _; }
        notify("accountSwitcher");
    }
    function YouBarAccountSwitcherButton(props) {
        useSettings("accountSwitcher");
        useSettings("accountSwitcherYouBar");
        if (!enabled("accountSwitcher") || !settings.accountSwitcherYouBar || !RN) return null;
        if (!accountSwitcher.youBarParts) {
            const Button = inspectedExport(18780, "default"), Icon = inspectedExport(6814, "GroupIcon") || inspectedExport(10686, "UserCircleIcon");
            if (!Button || !Icon) return null;
            const size = inspectedExport(17245, "YOU_BAR_BUTTON_ICON_SIZE") || 20;
            accountSwitcher.youBarParts = {Button, Icon, style:{width:size, height:size}};
        }
        const nameplate = !!(props && props.hasNameplate);
        return el(accountSwitcher.youBarParts.Button, {hasNameplate:nameplate, hasBadge:false,
            accessibilityLabel:tr("Switch accounts"), onPress:openAccountSwitcherSheet, onLongPress:() => openManageAccounts(),
            icon:el(accountSwitcher.youBarParts.Icon, {size:"custom", style:accountSwitcher.youBarParts.style, color:nameplate ? "white" : undefined})});
    }
    // Export and import accounts (#111): the saved accounts and their sign-ins (TokenManager 1113) go to a file, so another
    // phone or a fresh install gets them back without signing in again. Kept out of Backup and restore on purpose: the file
    // signs in to every account in it, so it is only made after a warning. Importing follows the MultiAccountStore rules
    // above: nothing is written until Discord has loaded its storage and initialized the store, accounts already saved are
    // left alone, and Discord's own validateMultiAccountTokens then checks every new sign-in.
    const ACCOUNTS_KIND = "bettercord-accounts", ACCOUNTS_FORMAT = 1, ACCOUNT_ID = /^\d{17,20}$/;
    function accountTokens() {
        const raw = safeRequire(1098);
        return raw && typeof raw.setToken === "function" ? raw : raw && raw.default && typeof raw.default.setToken === "function" ? raw.default : null;
    }
    function accountsReady() {
        const store = accountSwitcherStore();
        return enabled("accountSwitcher") && !!store && store._isInitialized === true && accountSwitcherStorageReady() && typeof store.getState === "function" ? store : null;
    }
    function accountsExportList() {
        const tokens = accountTokens();
        if (!tokens || typeof tokens.getToken !== "function") return [];
        accountSwitcherSync();
        const me = currentUser(), out = [];
        accountSwitcherUsers().forEach(acc => {
            if (!acc || !ACCOUNT_ID.test(String(acc.id)) || out.some(a => a.id === acc.id)) return;
            let token = null;
            try { token = tokens.getToken(acc.id) || (me && me.id === acc.id ? tokens.getToken() : null); } catch (_) { void _; }
            if (typeof token === "string" && token) out.push({id:acc.id, username:acc.username || "", discriminator:acc.discriminator || "0", avatar:acc.avatar || null, token});
        });
        return out;
    }
    function accountsExport() {
        const accounts = accountsExportList();
        if (!accounts.length) { showProblem("Couldn't export accounts", tr("Try again in a moment.")); return; }
        confirmAction("Export accounts?", "The file signs in to every saved account. Anyone who gets it can use them, so keep it private and never send it to anyone.", "Export", () => {
            const text = JSON.stringify({app:BACKUP_APP, kind:ACCOUNTS_KIND, format:ACCOUNTS_FORMAT, created:Date.now(), accounts});
            const toClipboard = () => {
                const clip = reviewUI().clipboard || RN && RN.Clipboard;
                try { clip.setString(text); } catch (_) { showProblem("Couldn't export accounts", tr("Try again in a moment.")); return; }
                reviewToast(reviewUI(), "Accounts copied", bcIcon(5971, "CopyIcon"));
            };
            const saveDocuments = inspectedExport(11025, "saveDocuments"), dir = cacheDir();
            if (!files || typeof saveDocuments !== "function" || !dir) { toClipboard(); return; }
            const name = "bettercord-accounts-" + backupDate(Date.now()) + ".json", path = dir + "/" + name;
            const cleanup = () => { try { if (typeof files.removeFile === "function") files.removeFile(path); else files.writeFile("cache", name, "", "utf8"); } catch (_) { void _; } };
            Promise.resolve().then(() => files.writeFile("cache", name, text, "utf8"))
                .then(() => saveDocuments({sourceUris:["file://" + path], fileName:name, mimeType:"application/json"}))
                .then(result => {
                    const first = Array.isArray(result) ? result[0] : result;
                    if (first && first.error) throw new Error(String(first.error));
                    cleanup();
                    reviewToast(reviewUI(), "Accounts exported", bcIcon(7683, "CircleCheckIcon"));
                }).catch(error => { cleanup(); if (!pickerCancelled(error)) showProblem("Couldn't export accounts", tr("Try again in a moment.")); });
        });
    }
    // Adds every valid account from an export that isn't saved yet; returns how many were added, or a reason it couldn't.
    function accountsImportText(text) {
        let data = null;
        try { data = typeof text === "string" && text.length <= BACKUP_MAX_BYTES ? JSON.parse(text) : null; } catch (_) { data = null; }
        if (!data || data.kind !== ACCOUNTS_KIND || typeof data.format !== "number" || data.format > ACCOUNTS_FORMAT || !Array.isArray(data.accounts))
            return {error:tr("That isn't a Bettercord accounts export.")};
        const store = accountsReady(), tokens = accountTokens();
        if (!store || !tokens || typeof store.initialize !== "function") return {error:tr("Try again in a moment.")};
        const state = store.getState() || {}, saved = Array.isArray(state.users) ? state.users.slice() : [];
        const me = currentUser(), statuses = inspectedExport(13429, "MultiAccountTokenStatus");
        const checking = statuses && typeof statuses.VALIDATING === "number" ? statuses.VALIDATING : 1;
        // TokenManager.setToken(token, userId) makes that token the active sign-in too (it sets the main token before
        // saving the per-account copy), and saves it. Importing used to leave the last imported account's token as the
        // active one: requests went out as that account, and the next reconnect (coming back after Discord was in the
        // background or closed) sent it to the gateway. An old export's token is often expired, so Discord answered
        // 4004 and signed you out (#137). Keep the signed-in account's own token active after every save.
        let active = null;
        try { active = tokens.getToken(); } catch (_) { void _; }
        if (typeof active !== "string" || !active || !me) return {error:tr("Try again in a moment.")};
        let added = 0, full = false;
        data.accounts.slice(0, 200).forEach(acc => {
            if (!acc || typeof acc !== "object" || !ACCOUNT_ID.test(String(acc.id)) || typeof acc.token !== "string" || !acc.token || acc.token.length > 512 || /\s/.test(acc.token)) return;
            if ((me && me.id === acc.id) || saved.some(u => u && u.id === acc.id)) return;
            if (acc.token === active) return;
            if (accountSwitcherWithCurrent(saved, false).length >= multiAccountLimit()) { full = true; return; }
            try { tokens.setToken(acc.token, acc.id); } catch (_) { return; }
            // No user id: only the main token is written back, the imported account keeps its own saved copy.
            finally { try { if (tokens.getToken() !== active) tokens.setToken(active); } catch (_) { void _; } }
            saved.push({id:acc.id, avatar:typeof acc.avatar === "string" ? acc.avatar : null, username:typeof acc.username === "string" ? acc.username.slice(0, 64) : "",
                discriminator:typeof acc.discriminator === "string" ? acc.discriminator.slice(0, 4) : "0", tokenStatus:checking});
            added++;
        });
        if (!added) return {error:full ? tr("There's no room for more accounts.") : tr("Every account in it is already saved.")};
        try {
            store.initialize(cloneRecord(state, {users:accountSwitcherWithCurrent(saved, false), canUseMultiAccountMobile:true}));
            if (typeof store.asyncPersist === "function") store.asyncPersist();
            if (typeof store.emitChange === "function") store.emitChange();
        } catch (_) { return {error:tr("Try again in a moment.")}; }
        const validate = inspectedExport(13433, "validateMultiAccountTokens");
        try { if (typeof validate === "function") validate(); } catch (_) { void _; }
        notify("accountSwitcher");
        return {added};
    }
    function accountsImportDone(text) {
        const result = accountsImportText(text);
        if (result.error) showProblem("Couldn't import accounts", result.error);
        else reviewToast(reviewUI(), pl(result.added, "{n} account added", "{n} accounts added"), bcIcon(7683, "CircleCheckIcon"));
    }
    function accountsImport() {
        const pick = inspectedExport(11025, "pick"), keep = inspectedExport(11025, "keepLocalCopy"), types = inspectedExport(11025, "types");
        if (!files || typeof pick !== "function" || typeof keep !== "function") {
            const clip = reviewUI().clipboard || RN && RN.Clipboard;
            if (!clip || typeof clip.getString !== "function") return;
            Promise.resolve().then(() => clip.getString()).then(accountsImportDone, () => accountsImportDone(""));
            return;
        }
        Promise.resolve().then(() => pick({type:[types && types.allFiles || "*/*"], allowMultiSelection:false, mode:"import"})).then(picked => {
            const file = Array.isArray(picked) ? picked[0] : picked;
            if (!file || typeof file.uri !== "string") throw new Error("cancel");
            if (typeof file.size === "number" && file.size > BACKUP_MAX_BYTES) throw new Error(tr("That file couldn't be opened."));
            return Promise.resolve(keep({files:[{uri:file.uri, fileName:"bettercord-accounts-import.json"}], destination:"cachesDirectory"})).then(copies => {
                const copy = Array.isArray(copies) ? copies[0] : copies;
                if (!copy || copy.status !== "success" || typeof copy.localUri !== "string") throw new Error(tr("That file couldn't be opened."));
                const local = decodeURIComponent(copy.localUri.replace(/^file:\/\//, ""));
                return Promise.resolve(files.readFile(local, "utf8")).then(text => {
                    try { if (typeof files.removeFile === "function") files.removeFile(local); } catch (_) { void _; }
                    return text;
                });
            });
        }).then(accountsImportDone).catch(error => {
            if (!pickerCancelled(error)) showProblem("Couldn't import accounts", String(error && error.message && !/^[A-Z_]+$/.test(error.message) ? error.message : tr("That file couldn't be opened.")));
        });
    }
    function accountSwitcherSummary() {
        if (!enabled("accountSwitcher")) return tr("Turned off. Switch it on in Features to start.");
        const accounts = accountSwitcherUsers();
        const me = currentUser();
        const limit = multiAccountLimit();
        // The card's title already gives the count, so the details say who you are and how many fit.
        const room = pl(limit, "You can save up to {n} account.", "You can save up to {n} accounts.");
        const activeName = me && (me.globalName || me.global_name || me.username);
        return activeName ? tr("Signed in as {name}.", {name:activeName}) + "\n" + room : room;
    }
    function AccountSwitcherSettings() {
        useSettings("accountSwitcher");
        useLanguage();
        const [, forceUpdate] = React.useState(0);
        const ui = reviewUI();
        React.useEffect(() => {
            accountSwitcherSync();
            const validate = inspectedExport(13433, "validateMultiAccountTokens");
            try { if (enabled("accountSwitcher") && typeof validate === "function") validate(); } catch (_) { void _; }
            const wake = () => forceUpdate(n => n + 1);
            const stores = [userStore, accountSwitcherStore()].filter(Boolean);
            stores.forEach(s => { try { if (typeof s.addChangeListener === "function") s.addChangeListener(wake); } catch (_) { void _; } });
            return () => stores.forEach(s => { try { if (typeof s.removeChangeListener === "function") s.removeChangeListener(wake); } catch (_) { void _; } });
        }, []);
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow;
        const on = enabled("accountSwitcher");
        const me = currentUser(), myId = me && me.id;
        const accounts = accountSwitcherUsers();
        const statuses = inspectedExport(13429, "MultiAccountTokenStatus");
        const invalidStatus = statuses && typeof statuses.INVALID === "number" ? statuses.INVALID : 0;
        const validatingStatus = statuses && typeof statuses.VALIDATING === "number" ? statuses.VALIDATING : 1;
        const accountRows = accounts.length ? accounts.map(acc => {
            if (!acc || !acc.id || !Row) return null;
            const active = myId && acc.id === myId;
            const fullUser = (active ? me : userStore && userStore.getUser(acc.id)) || acc;
            const displayName = fullUser && (fullUser.globalName || fullUser.global_name || fullUser.username) || acc.username || acc.id;
            const handle = acc.username && acc.username !== displayName ? "@" + acc.username + " \u00b7 " : "";
            const statusText = active ? tr("Signed in") :
                acc.tokenStatus === invalidStatus ? tr("Session expired \u00b7 Tap to sign in again") :
                acc.tokenStatus === validatingStatus ? tr("Checking session…") : tr("Tap to switch");
            return el(Row, {key:"acc:" + acc.id, label:displayName, subLabel:handle + statusText,
                icon:avatarBubble(fullUser, 32, active ? "online" : acc.tokenStatus === invalidStatus ? "dnd" : null), disabled:!on,
                trailing:active ? popIn("on:" + acc.id, el(bcIcon(7636, "CheckmarkSmallIcon"), {size:"md"})) : undefined,
                onPress:() => {
                    if (active) { openAccountSwitcherSheet(); return; }
                    if (acc.tokenStatus === invalidStatus) { openAddAccountModal(); return; }
                    switchToAccount(acc.id);
                },
                onLongPress:!active ? () => confirmAction("Remove account?",
                    tr("Remove {name} from this phone's account switcher? You can add it again anytime.", {name:displayName}),
                    "Remove", () => removeSavedAccount(acc.id)) : undefined});
        }) : [];
        const groups = [
            on ? statusCard("status", accountSwitcherSummary(), {title:accounts.length > 1 ? pl(accounts.length, "{n} account", "{n} accounts") : accounts.length ? tr("One account so far") : tr("No saved accounts yet"),
                IconComponent:bcIcon(6814, "GroupIcon"), leading:accounts.length ? avatarPile(accounts.slice(0, 4).map(acc => (myId && acc.id === myId ? me : userStore && userStore.getUser(acc.id)) || acc)) : null}) :
                offCard("status", bcIcon(6814, "GroupIcon"), "accountSwitcher"),
            el(Group, {key:"accounts", title:tr("Accounts")},
                accountRows,
                Row ? el(Row, {key:"add", label:tr("Add account"), subLabel:tr("Sign in to another Discord account on this phone."), icon:rowIcon(5961, "UserPlusIcon"),
                    arrow:true, disabled:!on || accounts.length >= multiAccountLimit(), onPress:openAddAccountModal}) : null,
                Row ? el(Row, {key:"export", label:tr("Export accounts"), subLabel:tr("Save your accounts and their sign-ins to a file, for another phone or a fresh install."), icon:rowIcon(5973, "DownloadIcon"),
                    arrow:true, disabled:!on || !accounts.length, onPress:accountsExport}) : null,
                Row ? el(Row, {key:"import", label:tr("Import accounts"), subLabel:tr("Add accounts from an export, without signing in again."), icon:rowIcon(10140, "UploadIcon"),
                    arrow:true, disabled:!on || accounts.length >= multiAccountLimit(), onPress:accountsImport}) : null,
                Row ? el(Row, {key:"manage", label:tr("Manage accounts"), subLabel:tr("Open Discord's account manager to reorder or remove accounts."), icon:rowIcon(10750, "SettingsIcon"),
                    arrow:true, disabled:!on, onPress:() => openManageAccounts()}) : null,
                null),
            el(Group, {key:"shortcuts", title:tr("Shortcuts")},
                switchRow(Switch, "accountSwitcherYouBar", "Button on the profile bar", "Shows a Switch accounts button next to the notifications bell on the bottom bar.", rowIcon(10686, "UserCircleIcon"))),
            el(Group, {key:"shared", title:tr("Every account")},
                switchRow(Switch, "accountSwitcherNotify", "Notifications from every account", "Get notifications for all your saved accounts, not just the one you're using. Each one shows which account it's for.", rowIcon(9269, "BellIcon")),
                switchRow(Switch, "accountSwitcherShare", "Same theme on every account", "Your theme and Nitro theme follow you when you switch. Bettercord settings are always shared.", rowIcon(17445, "PaintPaletteIcon"))),
            footnote("note", "Tap your avatar on the You tab, or hold the You tab, to switch from anywhere. Hold an account above to remove it.")];
        return settingsBody(ui, groups);
    }

    // Send messages longer than the limit (based on SplitLargeMessages by sunnie): the message box accepts
    // any length, and a long message is sent as several, each within Discord's limit.
    const SPLIT_UNLIMITED = 1 << 30;
    const realLimits = {normal:2000, premium:4000};
    const split = {generation:0, premium:null, canBypassSlowmode:null};
    function messageLimit() {
        const user = currentUser();
        if (!user) return realLimits.normal;
        try {
            const premium = split.premium || (split.premium = inspectedExport(2180, "default"));
            const check = premium && premium.canUseIncreasedMessageLength;
            if (typeof check === "function") return check.call(premium, user) ? realLimits.premium : realLimits.normal;
        } catch (_) { void _; }
        return user.premiumType === 2 ? realLimits.premium : realLimits.normal;
    }
    // Splits at the last line break, else the last space, else anywhere. Formatting cut in two is closed at the end of one
    // part and opened again at the start of the next: a code block (with its language), inline code, a spoiler, and a
    // ">>> " quote, which runs to the end of the message. An unclosed spoiler used to show its text in the clear, with
    // literal || marks, and every part after the first lost the quote.
    const SPLIT_MARKS = /```([^\s`]{0,20})|`|\|\|/g;
    const SPLIT_QUOTE = /(?:^|\n)>>> /;
    // Discord's SILENT_RE (7367): "@silent" at the very start, followed by whitespace or the end.
    const SPLIT_SILENT = /^@silent(?:\s|$)/;
    // What is still open at the end of a piece: a code block (with its language and where it opened), inline code, a
    // spoiler. Inside a code block only ``` counts and inside inline code only `, like Discord's parser.
    function splitMarks(piece) {
        const state = {fence:false, language:"", opened:-1, inline:false, spoiler:false};
        if (piece.indexOf("`") < 0 && piece.indexOf("||") < 0) return state;
        let match;
        SPLIT_MARKS.lastIndex = 0;
        while ((match = SPLIT_MARKS.exec(piece))) {
            const mark = match[0];
            if (state.fence) { if (mark.length >= 3) state.fence = false; continue; }
            if (state.inline) { if (mark === "`") state.inline = false; continue; }
            if (mark === "||") state.spoiler = !state.spoiler;
            else if (mark.length >= 3) { state.fence = true; state.language = match[1]; state.opened = match.index; }
            else state.inline = true;
        }
        return state;
    }
    // Things a cut must not land inside: a mention, channel, role, slash command, timestamp or custom emoji (<...>), a masked
    // link ([text](url)) and a plain link. One cut in two showed as raw text in both parts (half an emoji was ":123…>tail").
    const SPLIT_TOKENS = /<a?:\w+:\d+>|<(?:@[!&]?|#)\d+>|<\/[^<>\n]+:\d+>|<t:-?\d+(?::[tTdDfFR])?>|<id:\w+>|\[[^\]\n]*\]\([^)\s]*\)|https?:\/\/[^\s<]+/g;
    // Moves a cut back so it lands between whole characters and outside every token above. Joined emoji (ZWJ families,
    // skin tones, flags' variation selectors) used to be cut into pieces that showed as two or three separate emoji.
    function splitRegional(low) { return low >= 0xDDE6 && low <= 0xDDFF; }
    function splitSafeCut(text, start, cut) {
        const windowFrom = Math.max(start, cut - 2048);
        if (text.indexOf("<", windowFrom) >= 0 || text.indexOf("[", windowFrom) >= 0 || text.indexOf("://", windowFrom) >= 0) {
            SPLIT_TOKENS.lastIndex = windowFrom;
            let match;
            while ((match = SPLIT_TOKENS.exec(text)) && match.index < cut) {
                const end = match.index + match[0].length;
                // Only when the token fits on its own: a link longer than a whole part still has to be cut somewhere.
                if (end > cut && match.index > start) { cut = match.index; break; }
            }
        }
        for (let steps = 0; steps < 64 && cut - 1 > start; steps++) {
            const next = text.charCodeAt(cut), prev = text.charCodeAt(cut - 1), after = text.charCodeAt(cut + 1);
            // Skin tones (U+1F3FB-1F3FF), tag characters of subdivision flags (U+E0020-E007F) and combining accents
            // belong to the character before them.
            const joined = next === 0xD83C && after >= 0xDFFB && after <= 0xDFFF || next === 0xDB40 && after >= 0xDC20 && after <= 0xDC7F ||
                next >= 0x0300 && next <= 0x036F;
            if (next >= 0xDC00 && next <= 0xDFFF || next === 0x200D || prev === 0x200D || next === 0xFE0F || next === 0x20E3 || joined) cut--;
            else break;
        }
        // A country flag is two regional indicators (U+1F1E6-1F1FF): cutting after an odd number of them splits a flag.
        if (text.charCodeAt(cut) === 0xD83C && splitRegional(text.charCodeAt(cut + 1))) {
            let count = 0;
            for (let at = cut - 2; at >= start && text.charCodeAt(at) === 0xD83C && splitRegional(text.charCodeAt(at + 1)); at -= 2) count++;
            if (count % 2 && cut - 2 > start) cut -= 2;
        }
        return cut;
    }
    function splitContent(text, limit) {
        const chunks = [];
        const quoteMatch = SPLIT_QUOTE.exec(text);
        const quoteFrom = quoteMatch ? quoteMatch.index + (quoteMatch[0].charCodeAt(0) === 10 ? 1 : 0) : -1;
        let start = 0, prefix = "";
        while (prefix.length + (text.length - start) > limit) {
            // Room for what a part may need to close: "\n```" or "`", then "||".
            const budget = limit - prefix.length - 6;
            if (budget < 16) return null;
            const searchEnd = start + budget;
            let cut = text.lastIndexOf("\n", searchEnd);
            if (cut - start < budget / 2) {
                const space = text.lastIndexOf(" ", searchEnd);
                if (space > cut) cut = space;
            }
            if (cut <= start) cut = searchEnd;
            cut = splitSafeCut(text, start, cut);
            const from = start;
            let piece = prefix + text.slice(start, cut);
            start = cut;
            if (text[start] === "\n" || text[start] === " ") start++;
            let marks = splitMarks(piece);
            // A code block that opens right where the part ends would be an empty box here and start for real in the next
            // part: move the whole block to the next part instead.
            if (marks.fence && marks.opened > prefix.length && !piece.slice(marks.opened + 3 + marks.language.length).trim()) {
                start = from + marks.opened - prefix.length;
                piece = piece.slice(0, marks.opened);
                marks = splitMarks(piece);
            }
            if (piece.charCodeAt(piece.length - 1) === 13) piece = piece.slice(0, -1); // the \r of a \r\n line break
            // A spoiler or inline code that would close straight away has nothing left in this part: leave it to the next.
            if (marks.fence) piece += "\n```"; else if (marks.inline) piece += "`";
            if (marks.spoiler) piece += "||";
            prefix = (quoteFrom >= 0 && quoteFrom < start ? ">>> " : "") + (marks.spoiler ? "||" : "") +
                (marks.fence ? "```" + marks.language + "\n" : marks.inline ? "`" : "");
            if (piece.trim()) chunks.push(piece);
        }
        const last = prefix + (start ? text.slice(start) : text);
        if (last.trim() && last.trim() !== prefix.trim()) chunks.push(last);
        return chunks;
    }
    function splitGapMs(channelId) {
        const channel = receivedChannel(channelId);
        const slowmode = channel && Number(channel.rateLimitPerUser) || 0;
        if (slowmode <= 0) return 1000;
        const canBypass = split.canBypassSlowmode || (split.canBypassSlowmode = inspectedExport(9048, "canBypassSlowmode"));
        try { if (typeof canBypass === "function" && canBypass(channel)) return 1000; } catch (_) { void _; }
        return Math.max(1000, slowmode * 1000 + 500);
    }
    function splitFollowUpOptions(options) {
        if (!options || typeof options !== "object") return {};
        const next = {};
        if (options.location !== undefined) next.location = options.location;
        if (options.flags !== undefined) next.flags = options.flags;
        if (options.allowedMentions !== undefined) next.allowedMentions = options.allowedMentions;
        if (options.eagerDispatch !== undefined) next.eagerDispatch = options.eagerDispatch;
        if (options.doNotNotifyOnError !== undefined) next.doNotNotifyOnError = options.doNotNotifyOnError;
        return next;
    }
    function splitSend(orig, self, args) {
        const channelId = args[0], waitForReady = args[2], options = args[3];
        let message = args[1];
        // Hot path: every send that fits goes straight through after one length check (and, with Nitro links, one "<" check:
        // a message just under the limit can grow past it once its Nitro emojis become links).
        if (!message || typeof message.content !== "string" || message.content.length <= 2000 && (!features.freeNitro || message.content.indexOf("<") < 0) ||
            !enabled("splitMessages")) return orig.apply(self, args);
        // Never split scheduled messages: createScheduledMessage (297457) schedules a single server payload.
        if (options && options.scheduledTimestamp != null) return orig.apply(self, args);
        // Nitro emojis become links before splitting, so a part never grows past the limit after it's cut. Each part used to be
        // converted on its own, and one the links made too long was sent as written: its Nitro emojis showed as :name: text.
        if (features.freeNitro) message = emojiMessage(message, channelId, true);
        const limit = messageLimit();
        if (message.content.length <= limit) {
            if (message === args[1]) return orig.apply(self, args);
            const next = Array.from(args); next[1] = message;
            return orig.apply(self, next);
        }
        const chunks = splitContent(message.content, limit);
        if (!chunks || chunks.length < 2) return orig.apply(self, args);
        const generation = split.generation, author = currentUser(), authorId = author && author.id;
        // Every later part is still sent by the account that wrote the message: switching accounts (Account switcher) or
        // signing out while parts wait used to post the rest under the next account.
        const stillOn = () => { const user = currentUser(); return enabled("splitMessages") && split.generation === generation && !!user && user.id === authorId; };
        const first = Array.from(args); first[1] = cloneRecord(message, {content:chunks[0]});
        const result = orig.apply(self, first);
        const gap = splitGapMs(channelId);
        const followOptions = splitFollowUpOptions(options);
        // _sendMessage turns a leading "@silent" into SUPPRESS_NOTIFICATIONS (parseContentForSuppressNotifications, 7367), but
        // only the first part starts with it: without the flag every later part pinged everyone the message mentioned.
        if (SPLIT_SILENT.test(message.content)) followOptions.flags = (Number(followOptions.flags) || 0) | 4096;
        const followMessageBase = {tts:!!message.tts, invalidEmojis:message.invalidEmojis || [],
            validNonShortcutEmojis:message.validNonShortcutEmojis || []};
        // The rest follow one at a time, without the reply or attachments, only after the previous part succeeds.
        // sendMessage rejects when a part fails (rate limit, AutoMod, no connection): the parts after it were dropped
        // without a word, so the end of a long message was lost. Now you're told, and can copy what wasn't sent.
        let sent = 0;
        let chain = Promise.resolve(result).then(res => { if (res && res.hasErr) return false; sent++; return true; }, () => false);
        for (let i = 1; i < chunks.length; i++) {
            const content = chunks[i];
            chain = chain.then(ok => {
                if (!ok || !stillOn()) return false;
                return new Promise(resolve => later(resolve, gap)).then(() => {
                    if (!stillOn()) return false;
                    return orig.call(self, channelId, Object.assign({content}, followMessageBase), waitForReady, Object.assign({}, followOptions));
                }).then(res => { if (res && res.hasErr) return false; sent++; return true; }, () => false);
            });
        }
        // Only when a part really failed: turning the feature off on purpose, or switching account, stops quietly.
        chain.then(() => { if (sent < chunks.length && stillOn()) splitUnsent(chunks.slice(sent)); }, () => {});
        return result;
    }
    // Picking a sticker sends it with whatever is typed in the box (handleSelectSticker, 12848): it passes Discord's length
    // check (chatInputValidateContentLength asks getMaxMessageLength, unlimited while this is on), then sendStickers(channelId,
    // stickerIds, {content, tts}, options) goes straight to _sendMessage, never through sendMessage. Typed text over the limit
    // went out as one message and the server refused both the sticker and the text. The sticker now goes with the first part
    // (it keeps the reply); the other parts follow one at a time, as written, like the rest of a long message.
    function splitStickers(orig, self, args) {
        const message = args[2];
        const content = typeof message === "string" ? message : message && typeof message.content === "string" ? message.content : "";
        if (content.length <= 2000 || !enabled("splitMessages")) return orig.apply(self, args);
        patchHit("splitMessages");
        const limit = messageLimit();
        if (content.length <= limit) return orig.apply(self, args);
        const chunks = splitContent(content, limit);
        if (!chunks || chunks.length < 2) return orig.apply(self, args);
        const first = Array.from(args);
        first[2] = typeof message === "string" ? chunks[0] : cloneRecord(message, {content:chunks[0]});
        const result = orig.apply(self, first);
        const channelId = args[0], options = args[3];
        const followOptions = splitFollowUpOptions(options);
        if (SPLIT_SILENT.test(content)) followOptions.flags = (Number(followOptions.flags) || 0) | 4096;
        const generation = split.generation, author = currentUser(), authorId = author && author.id;
        const stillOn = () => { const user = currentUser(); return enabled("splitMessages") && split.generation === generation && !!user && user.id === authorId; };
        const gap = splitGapMs(channelId);
        // Each part already fits and carries its reopened formatting, so it goes out as written: joining the parts and
        // splitting again would open a code block, quote or spoiler twice.
        const base = {tts:!!(message && typeof message === "object" && message.tts), invalidEmojis:[], validNonShortcutEmojis:[]};
        let sent = 0;
        let chain = Promise.resolve(result).then(res => { if (res && res.hasErr) return false; sent++; return true; }, () => false);
        for (let i = 1; i < chunks.length; i++) {
            const part = chunks[i];
            chain = chain.then(ok => {
                if (!ok || !stillOn()) return false;
                return new Promise(resolve => later(resolve, gap)).then(() => {
                    const send = msgActions && msgActions.sendMessage;
                    if (!stillOn() || typeof send !== "function") return false;
                    return send.call(msgActions, channelId, Object.assign({content:part}, base), true, Object.assign({}, followOptions));
                }).then(res => { if (res && res.hasErr) return false; sent++; return true; }, () => false);
            });
        }
        chain.then(() => { if (sent < chunks.length && stillOn()) splitUnsent(chunks.slice(sent)); }, () => {});
        return result;
    }
    // An edit replaces one message, so it can't be split. The message box allows any length while this is on, and Discord
    // ends editing as soon as it saves (handleSaveEditing, 11665), so an edit over the limit was refused and its text lost.
    // Now it isn't sent: you're told why and can copy it.
    function splitEdit(orig, self, args) {
        const edit = args[2];
        if (!edit || typeof edit.content !== "string" || edit.content.length <= 2000 || !enabled("splitMessages")) return orig.apply(self, args);
        const limit = messageLimit();
        if (edit.content.length <= limit) return orig.apply(self, args);
        const text = edit.content, ui = reviewUI();
        const copy = () => {
            try { (ui.clipboard || RN.Clipboard).setString(text); } catch (_) { return; }
            reviewToast(ui, "Copied your edit", bcIcon(5971, "CopyIcon"));
        };
        const title = tr("This edit is too long");
        const body = tr("Edits can't be sent in parts, so they have to fit in one message: {count} of {limit} characters. Copy your edit to shorten it or send it as a new message.",
            {count:serverNumber(text.length), limit:serverNumber(limit)});
        later(() => {
            if (ui.alerts && typeof ui.alerts.show === "function") try {
                ui.alerts.show({title, body, confirmText:tr("Copy edit"), cancelText:tr("Not now"), onConfirm:copy}); return;
            } catch (_) { void _; }
            try { RN.Alert.alert(title, body, [{text:tr("Not now"), style:"cancel"}, {text:tr("Copy edit"), onPress:copy}]); } catch (_) { void _; }
        }, 0);
        return Promise.resolve();
    }
    // The parts that didn't go out, joined back as they were split, so pasting them into the box sends them again.
    function splitUnsent(rest) {
        const text = rest.join("\n"), ui = reviewUI();
        const copy = () => {
            try { (ui.clipboard || RN.Clipboard).setString(text); } catch (_) { return; }
            reviewToast(ui, "Copied the rest of your message", bcIcon(5971, "CopyIcon"));
        };
        const title = tr("Your long message didn't finish sending");
        const body = pl(rest.length, "{n} part wasn't sent. Copy it to paste it into the message box and send it again.",
            "{n} parts weren't sent. Copy them to paste them into the message box and send them again.");
        if (ui.alerts && typeof ui.alerts.show === "function") try {
            ui.alerts.show({title, body, confirmText:tr("Copy the rest"), cancelText:tr("Not now"), onConfirm:copy}); return;
        } catch (_) { void _; }
        try { RN.Alert.alert(title, body, [{text:tr("Not now"), style:"cancel"}, {text:tr("Copy the rest"), onPress:copy}]); } catch (_) { void _; }
    }
    // useMessageMaxLength (9561): the message box, its counter and the "too long" check all ask it.
    // Its internal useStateFromStores closure (101129 / 101130) reads MAX_MESSAGE_LENGTH / MAX_MESSAGE_LENGTH_PREMIUM
    // from lexical environment slots [2, 4] and [2, 5] captured once when 9255's factory ran, so lengthConstants
    // always returns SPLIT_UNLIMITED when features.splitMessages is built in, and maxLengthModule restores the real
    // limit when the toggle is off.
    // getMaxMessageLength() and useMessageMaxLength() take no argument and run on every chat input render: the
    // no-argument call skips the arguments object and apply (Hermes HBC98: 80.1 -> 43.0 us per 100 calls of both, 1.86x).
    function maxLengthResult(value) {
        if (enabled("splitMessages")) return SPLIT_UNLIMITED;
        return value === SPLIT_UNLIMITED ? messageLimit() : value;
    }
    function maxLengthModule(exports) {
        const big = (orig, self, args) => maxLengthResult(orig.apply(self, args));
        big.call0 = (orig, self) => maxLengthResult(orig.call(self));
        exports = hookExport(exports, "getMaxMessageLength", big);
        const useBig = (orig, self, args) => {
            if (React) useSettings("splitMessages");
            return maxLengthResult(orig.apply(self, args));
        };
        useBig.call0 = (orig, self) => {
            if (React) useSettings("splitMessages");
            return maxLengthResult(orig.call(self));
        };
        return exports && typeof exports.default === "function" ? hookExport(exports, "default", useBig) : exports;
    }
    // The forum post composer (ForumComposer 9995) and the scheduled message editor (ScheduledMessageEditContentModal 13811)
    // also ask useMessageMaxLength, but neither sends through sendMessage: a forum post goes out with the thread
    // (POST /channels/:id/threads) and a scheduled edit replaces one message, so neither can be sent in parts. Given the
    // unlimited length they skipped Discord's "too long" check and the server refused the post or edit. They import
    // useMessageMaxLength through this facade instead, which answers with the real limit. decorateDefine picks the two
    // modules by ID itself: it runs before the core is loaded, so it can't read a table declared here.
    let splitRealFacade = null, splitRealSource = null;
    function splitRealLength(value) { return value >= SPLIT_UNLIMITED ? messageLimit() : value; }
    function splitRealImport(importer) {
        if (typeof importer !== "function") return importer;
        return function () {
            const result = importer.apply(this, arguments);
            if (arguments[0] !== 11157 || !result || typeof result !== "object") return result;
            try {
                if (splitRealSource !== result) {
                    splitRealSource = result;
                    // Read at call time: the hooks on 9561 are only added once Discord's environment is ready.
                    splitRealFacade = Object.create(result, {
                        default:{enumerable:true, value:function () { return splitRealLength(result.default.apply(this, arguments)); }},
                        getMaxMessageLength:{enumerable:true, value:function () { return splitRealLength(result.getMaxMessageLength.apply(this, arguments)); }}
                    });
                }
                return splitRealFacade;
            } catch (_) { return result; }
        };
    }
    // Constants (1087): DraftStore (7239) and useMessageMaxLength (9561) both read MAX_MESSAGE_LENGTH and
    // MAX_MESSAGE_LENGTH_PREMIUM once at module evaluation time during startup (before bettercord-settings.json finishes
    // loading settings.splitMessages) and cache the numbers in closure environment slots. Always return
    // SPLIT_UNLIMITED while features.splitMessages is built in so DraftStore never truncates long drafts to 4500
    // characters and 8602's closure slots hold SPLIT_UNLIMITED.
    function lengthConstants(exports) {
        if (!exports) return exports;
        for (const [key, slot] of [["MAX_MESSAGE_LENGTH", "normal"], ["MAX_MESSAGE_LENGTH_PREMIUM", "premium"]]) {
            const descriptor = Object.getOwnPropertyDescriptor(exports, key);
            if (!descriptor || !("value" in descriptor) || typeof descriptor.value !== "number" || !descriptor.configurable) continue;
            realLimits[slot] = descriptor.value;
            const value = descriptor.value;
            safeDefineProperty(exports, key, {configurable:true, enumerable:descriptor.enumerable,
                get:() => features.splitMessages ? SPLIT_UNLIMITED : value, set:() => {}});
        }
        return exports;
    }

    // Fix link previews: links to posts on sites whose previews Discord can't build (X, Instagram, TikTok, Tumblr...) are
    // sent through an embed service that can: x.com/... becomes fixupx.com/..., and the post shows with its text, picture
    // or video. Only the address changes: Bettercord fetches nothing, and nothing happens until you send.
    // Each site: [id, name, brand color, icon (module, export) or letters, hosts, post path (or one per host), services, options].
    // A service is [id, name, {from host: to host}, extra], or [id, name, "template"] for one that takes the whole link:
    // {url} is the link, encoded; {host} and {path} are its parts. A "*.tumblr.com" host matches any blog's own address and
    // keeps the blog's name ("staff.tumblr.com" becomes "staff.tpmblr.com"). extra.dark: the query that asks for a dark post.
    // extra.styles: the subdomain that asks for each look ("g." gallery, "t." text, "d." the file itself; "full" when the full
    // post needs one too). extra.lang: how the service translates a post ("fx" and "vx" add /ja after it, "pixiv" puts it in
    // front), and extra.at: the post addresses it can be added to.
    // Options: group (where the site is listed), off (starts off: Discord already shows a fair preview), sub (blog addresses).
    // Every service here was checked with Discord's own link crawler against real posts.
    // Built only when a link is first sent or the page opens, never while Discord starts.
    // The X addresses a language can be added to: a post, or one of its pictures or videos (/photo/2).
    const FIX_X_POST = /^\/(?:[A-Za-z0-9_]{1,15}|i(?:\/web)?)\/status(?:es)?\/\d+(?:\/(?:photo|video)\/\d)?\/?$/;
    const FIX_PIXIV_POST = /^\/(?:[a-z]{2}(?:_[a-z]{2})?\/)?artworks\/\d+/;
    // Every X address goes to the service's x.com host, except twitter.com links, which keep their own.
    function fixMirror(x, twitter) {
        const out = {"twitter.com":twitter};
        ["x.com", "nitter.net", "xcancel.com", "nitter.poast.org", "nitter.privacyredirect.com", "nitter.space", "nitter.tiekoetter.com", "lightbrd.com"].forEach(host => { out[host] = x; });
        return out;
    }
    function fixSiteRows() {
        const FIXEMBED = ["fixembed", "FixEmbed", "https://fixembed.app/embed?url={url}"];
        return [
            // FxTwitter and vxTwitter translate a post when its link ends in a language (/status/20/ja), and FxTwitter can show
            // just the media (g.), just the text (t.) or the file itself (d.).
            ["x", "X (Twitter)", "#000000", [8587, "XNeutralIcon"], ["x.com", "twitter.com", "nitter.net", "xcancel.com", "nitter.poast.org", "nitter.privacyredirect.com",
                "nitter.space", "nitter.tiekoetter.com", "lightbrd.com"], /^\/(?:[A-Za-z0-9_]{1,15}|i(?:\/web)?)\/status(?:es)?\/\d+/,
                [["fxtwitter", "FxTwitter", fixMirror("fixupx.com", "fxtwitter.com"), {styles:{gallery:"g.", text:"t.", media:"d."}, lang:"fx", at:FIX_X_POST}],
                 ["vxtwitter", "vxTwitter", fixMirror("fixvx.com", "vxtwitter.com"), {styles:{media:"d."}, lang:"vx", at:FIX_X_POST}], FIXEMBED], {group:"social"}],
            ["instagram", "Instagram", "#e1306c", [8591, "InstagramNeutralIcon"], ["instagram.com"], /^\/(?:(?:[\w.]+\/)?(?:p|reels?|tv|share(?:\/(?:p|reels?))?)\/[\w-]+|stories\/[\w.]+\/\d+)/,
                [["oginstagram", "OGInstagram", {"instagram.com":"oginstagram.com"}], ["instafix", "InstaFix", {"instagram.com":"eeinstagram.com"}],
                 ["kkinstagram", "KKInstagram", {"instagram.com":"kkinstagram.com"}], ["vxinstagram", "vxInstagram", {"instagram.com":"vxinstagram.com"}], FIXEMBED], {group:"social"}],
            ["tiktok", "TikTok", "#ee1d52", [13347, "TiktokNeutralIcon"], ["tiktok.com", "vm.tiktok.com", "vt.tiktok.com"],
                {"tiktok.com":/^\/(?:@[\w.-]+\/(?:video|photo)\/\d+|t\/\w+)/, "vm.tiktok.com":/^\/\w+/, "vt.tiktok.com":/^\/\w+/},
                [["fxtiktok", "fxTikTok", {"tiktok.com":"tnktok.com", "vm.tiktok.com":"vm.tnktok.com", "vt.tiktok.com":"vt.tnktok.com"}, {styles:{full:"a.", gallery:"", media:"d."}}],
                 ["tiktxk", "tiktxk", {"tiktok.com":"tiktxk.com", "vm.tiktok.com":"vm.tiktxk.com", "vt.tiktok.com":"vt.tiktxk.com"}], FIXEMBED], {group:"video"}],
            ["reddit", "Reddit", "#ff4500", [9603, "RedditNeutralIcon"], ["reddit.com", "redd.it"], {"reddit.com":/^\/(?:r|u|user)\/[\w-]+\/(?:comments|s)\/\w+/, "redd.it":/^\/\w{5,10}(?:$|[\/?#])/},
                [["vxreddit", "vxReddit", {"reddit.com":"vxreddit.com", "redd.it":"vxreddit.com"}], ["fixreddit", "FixReddit", {"reddit.com":"fxreddit.seria.moe", "redd.it":"fxreddit.seria.moe"}],
                 ["rxddit", "rxddit", {"reddit.com":"rxddit.com", "redd.it":"rxddit.com"}], FIXEMBED],
                {group:"social"}],
            ["bluesky", "Bluesky", "#1185fe", [9601, "BlueskyNeutralIcon"], ["bsky.app"], /^\/profile\/[^\/\s]+\/post\/\w+/,
                [["fxbsky", "FxBluesky", {"bsky.app":"fxbsky.app"}, {styles:{gallery:"g.", text:"t.", media:"d."}, lang:"bsky", at:/^\/profile\/[^\/\s?#]+\/post\/\w+(?:\/photo\/\d+)?\/?$/}],
                 ["vixbluesky", "VixBluesky", {"bsky.app":"bskx.app"}, {styles:{media:"r."}}], ["fixbluesky", "FixBluesky", {"bsky.app":"bsyy.app"}],
                 ["bskye", "bskye", {"bsky.app":"bskye.app"}]], {group:"social"}],
            ["threads", "Threads", "#101010", "@", ["threads.net", "threads.com"], /^\/@[\w.]+\/post\/[\w-]+/,
                [FIXEMBED, ["fixthreads", "FixThreads", {"threads.net":"fixthreads.seria.moe", "threads.com":"fixthreads.seria.moe"}]], {group:"social"}],
            // Tumblr (#87): fxtumblr shows the whole post, drawn as a picture, and can draw it dark.
            ["tumblr", "Tumblr", "#001935", "t", ["tumblr.com"], {"tumblr.com":/^\/[\w-]+\/\d+/, "*.tumblr.com":/^\/post\/\d+/},
                [["fxtumblr", "fxtumblr", {"tumblr.com":"tpmblr.com", "*.tumblr.com":"*.tpmblr.com"}, {dark:"dark"}], FIXEMBED], {group:"social", sub:true}],
            ["facebook", "Facebook", "#0866ff", [8589, "FacebookNeutralIcon"], ["facebook.com"],
                /^\/(?:reel\/\d+|watch\/?\?|share\/[rvp]\/\w+|[\w.]+\/(?:videos|posts)\/[\w.-]+|story\.php|permalink\.php|groups\/[\w.]+\/(?:posts|permalink)\/\w+)/,
                [["facebed", "facebed", {"facebook.com":"facebed.com"}]], {group:"social"}],
            ["mastodon", "Mastodon", "#6364ff", "M", ["mastodon.social", "mstdn.social", "mastodon.online", "mastodon.world", "mas.to", "mstdn.jp", "fosstodon.org",
                "hachyderm.io", "infosec.exchange", "techhub.social", "mastodon.art", "mastodon.cloud"], /^\/@[\w.]+(?:@[\w.-]+)?\/\d+/,
                [["fxmastodon", "FxMastodon", "https://fxmas.to/{host}{path}"]], {group:"social", off:true}],
            ["ptt", "PTT", "#1f1f1f", "PTT", ["ptt.cc"], /^\/bbs\/\w+\/M\.\d+\.A\.\w+\.html/,
                [["fxptt", "fxptt", {"ptt.cc":"fxptt.seria.moe"}]], {group:"social"}],
            ["youtube", "YouTube", "#ff0033", [9599, "YoutubeNeutralIcon"], ["youtube.com", "youtu.be", "music.youtube.com"],
                {"youtube.com":/^\/(?:watch\?(?:[^#]*&)?v=[\w-]{11}|shorts\/[\w-]{11}|live\/[\w-]{11})/, "youtu.be":/^\/[\w-]{11}/, "music.youtube.com":/^\/watch\?(?:[^#]*&)?v=[\w-]{11}/},
                [["koutube", "Koutube", {"youtube.com":"koutube.com", "youtu.be":"koutu.be", "music.youtube.com":"music.koutube.com"}], FIXEMBED], {group:"video", off:true}],
            ["twitch", "Twitch clips", "#9146ff", [9605, "TwitchNeutralIcon"], ["twitch.tv", "clips.twitch.tv"],
                {"twitch.tv":/^\/(?:[\w-]+\/)?clip\/[\w-]+/, "clips.twitch.tv":/^\/(?!embed\b)[\w-]{3,}/},
                [["fxtwitch", "fxtwitch", {"twitch.tv":"fxtwitch.seria.moe", "clips.twitch.tv":"fxtwitch.seria.moe/clip"}], FIXEMBED], {group:"video"}],
            ["bilibili", "Bilibili", "#fb7299", "B", ["bilibili.com", "b23.tv"], {"bilibili.com":/^\/video\/\w+/, "b23.tv":/^\/\w+/},
                [["bilifix", "BiliFix", {"bilibili.com":"vxbilibili.com", "b23.tv":"vxb23.tv"}], ["fxbilibili", "fxbilibili", {"bilibili.com":"fxbilibili.seria.moe", "b23.tv":"fxbilibili.seria.moe/b23"}],
                 FIXEMBED], {group:"video"}],
            ["spotify", "Spotify", "#1db954", [18385, "SpotifyNeutralIcon"], ["open.spotify.com"], /^\/(?:intl-[\w-]+\/)?track\/\w+/,
                [["fxspotify", "FxSpotify", {"open.spotify.com":"fxspotify.com"}]], {group:"video", off:true}],
            // phixiv shows the title and tags in English, Chinese or Korean when the link starts with the language (/en/artworks/...).
            ["pixiv", "pixiv", "#0096fa", "P", ["pixiv.net"], /^\/(?:(?:[a-z]{2}(?:_[a-z]{2})?\/)?artworks\/\d+|member_illust\.php\?(?:[^#]*&)?illust_id=\d+)/,
                [["phixiv", "phixiv", {"pixiv.net":"phixiv.net"}, {styles:{gallery:"c."}, lang:"pixiv", at:FIX_PIXIV_POST}],
                 ["ppxiv", "ppxiv", {"pixiv.net":"ppxiv.net"}, {styles:{gallery:"c."}, lang:"pixiv", at:FIX_PIXIV_POST}], FIXEMBED], {group:"art"}],
            ["deviantart", "DeviantArt", "#00c853", "D", ["deviantart.com"], /^\/[\w-]+\/art\/[\w-]+-\d+/,
                [["fixdeviantart", "fixDeviantArt", {"deviantart.com":"fixdeviantart.com"}], FIXEMBED], {group:"art"}],
            ["furaffinity", "Fur Affinity", "#2e3b41", "FA", ["furaffinity.net"], /^\/(?:view|full)\/\d+/,
                [["xfuraffinity", "xfuraffinity", {"furaffinity.net":"xfuraffinity.net"}]], {group:"art"}],
            ["pinterest", "Pinterest", "#e60023", "P", ["pinterest.com"], /^\/pin\/\d+/,
                [FIXEMBED, ["embedez", "EmbedEZ", {"pinterest.com":"pinterestez.com"}]], {group:"art", off:true}],
            // Discord shows Imgur's own pictures (i.imgur.com), but not posts and albums.
            ["imgur", "Imgur", "#1bb76e", "i", ["imgur.com"], /^\/(?:(?:gallery|a)\/[\w-]+|[A-Za-z0-9]{7}(?=$|[?#]))/,
                [["embedez", "EmbedEZ", {"imgur.com":"imgurez.com"}]], {group:"art"}],
            ["newgrounds", "Newgrounds", "#f7931e", "NG", ["newgrounds.com"], /^\/(?:art\/view\/[\w-]+\/[\w-]+|portal\/view\/\d+)/,
                [["embedez", "EmbedEZ", {"newgrounds.com":"newgroundsez.com"}]], {group:"art"}]];
    }
    // Share and tracking parameters each site adds when you copy a link: who shared it, from which app, and when. They're
    // removed from links Bettercord fixes, so neither the embed service nor anyone who taps the link sees them. utm_*, si and fbclid go everywhere.
    function fixTrackingTable() {
        return {x:/^(?:s|t|a|ref_src|ref_url)$/, instagram:/^(?:igsh|igshid|img_index)$/,
            tiktok:/^(?:_r|_t|_d|is_from_webapp|sender_device|sender_web_id|web_id|share_app_id|share_link_id|u_code|preview_pb|timestamp|checksum|tt_from|enter_from|source|social_share_type|share_item_id|user_id|sec_user_id)$/,
            reddit:/^(?:share_id|rdt|context|ref|ref_source|ref_campaign)$/, threads:/^(?:xmt|slof)$/, facebook:/^(?:mibextid|rdid|sfnsn|extid|ref|__tn__)$/,
            bilibili:/^(?:spm_id_from|vd_source|share_source|share_medium|share_plat|share_session_id|share_tag|timestamp|unique_k|up_id|bbid|ts)$/,
            tumblr:/^(?:source|ref)$/, youtube:/^(?:feature|pp|ab_channel|embeds_\w+)$/, spotify:/^(?:context|nd|go|dl_branch)$/, twitch:/^(?:tt_\w+|filter|range|sort)$/,
            pinterest:/^(?:invite_code|sender|sfo|mweb_unauth_id)$/, deviantart:/^(?:ga_\w+|_gl)$/};
    }
    const FIX_TRACKING_ANY = /^(?:utm_\w+|si|fbclid|gclid|mc_cid|mc_eid)$/;
    const fixEmbeds = {hosts:null, sites:null, rows:null, tracking:null, parsed:null, parsedFrom:null, options:null, optionsFrom:null, count:0, pending:0};
    // One host lookup per link instead of a regex per site.
    function fixTables() {
        const hosts = Object.create(null), sites = Object.create(null), rows = fixSiteRows();
        rows.forEach(row => {
            const opts = row[7] || {}, services = row[6].map(s => { const extra = s[3] || {};
                return {id:s[0], name:s[1], to:s[2], dark:extra.dark || null, styles:extra.styles || null, lang:extra.lang || null, at:extra.at || null}; });
            const site = {id:row[0], name:row[1], color:row[2], icon:row[3], hosts:row[4], path:row[5], services, group:opts.group || "social", sub:!!opts.sub,
                start:opts.off ? "off" : services[0].id};
            sites[site.id] = site;
            site.hosts.forEach(host => { hosts[host] = site; });
        });
        fixEmbeds.hosts = hosts; fixEmbeds.sites = sites; fixEmbeds.rows = rows; fixEmbeds.tracking = fixTrackingTable();
    }
    function fixRows() { if (!fixEmbeds.rows) fixTables(); return fixEmbeds.rows; }
    function fixSite(id) { if (!fixEmbeds.sites) fixTables(); return fixEmbeds.sites[id] || null; }
    // fixEmbedsSites keeps only what differs from how each site starts (its first service, or off for sites that start off):
    // "x:vxtwitter,threads:off,youtube:koutube".
    function fixChoices(raw) {
        if (fixEmbeds.parsedFrom === raw && fixEmbeds.parsed) return fixEmbeds.parsed;
        if (!fixEmbeds.sites) fixTables();
        const out = Object.create(null);
        String(raw || "").split(",").forEach(part => {
            const at = part.indexOf(":"), id = part.slice(0, at), choice = part.slice(at + 1), site = at > 0 && fixEmbeds.sites[id];
            if (site && (choice === "off" || site.services.some(s => s.id === choice)) && choice !== site.start) out[id] = choice;
        });
        fixEmbeds.parsedFrom = raw; fixEmbeds.parsed = out;
        return out;
    }
    function fixChoicesText(choices) { return fixRows().filter(row => choices[row[0]]).map(row => row[0] + ":" + choices[row[0]]).join(","); }
    // The choices written the one way they're saved; unknown sites or services are dropped. Undefined for anything else.
    function fixSitesText(raw) { return typeof raw === "string" && raw.length <= 800 ? fixChoicesText(fixChoices(raw)) : undefined; }
    function fixService(site) {
        const choice = fixChoices(settings.fixEmbedsSites)[site.id] || site.start;
        return choice === "off" ? null : site.services.find(s => s.id === choice) || site.services[0];
    }
    function fixSetChoice(siteId, choice) {
        const site = fixSite(siteId);
        if (!site) return;
        const choices = Object.assign({}, fixChoices(settings.fixEmbedsSites));
        if (choice === site.start) delete choices[siteId]; else choices[siteId] = choice;
        setSetting("fixEmbedsSites", fixChoicesText(choices));
    }
    // Each site's own settings, saved as only what differs from how every site starts: tracking removed, dark posts where the
    // service can draw them, the full post and no translation. "x:style=gallery;lang=ja,tumblr:dark=0,reddit:clean=0".
    // A setting the site's service can't use is kept but does nothing, so switching back to a service that can brings it back.
    const FIX_OPTION_DEFAULTS = {style:"full", clean:true, dark:true, lang:"off"}, FIX_OPTION_NAMES = ["style", "clean", "dark", "lang"];
    function fixOptionValue(name, value) {
        if (name === "style") return FIX_STYLES.includes(value) && value !== "full" ? value : undefined;
        if (name === "clean" || name === "dark") return value === "0" ? false : undefined;
        if (name === "lang") return value === "discord" || value === "phone" || TRANSLATE_LANGUAGES.includes(value) ? value : undefined;
        return undefined;
    }
    function fixOptionsParse(raw) {
        if (fixEmbeds.optionsFrom === raw && fixEmbeds.options) return fixEmbeds.options;
        if (!fixEmbeds.sites) fixTables();
        const out = Object.create(null);
        String(raw || "").split(",").forEach(part => {
            const at = part.indexOf(":"), id = part.slice(0, at);
            if (at <= 0 || !fixEmbeds.sites[id]) return;
            part.slice(at + 1).split(";").forEach(pair => {
                const eq = pair.indexOf("="), name = pair.slice(0, eq), value = eq > 0 ? fixOptionValue(name, pair.slice(eq + 1)) : undefined;
                if (value !== undefined) (out[id] || (out[id] = {}))[name] = value;
            });
        });
        fixEmbeds.optionsFrom = raw; fixEmbeds.options = out;
        return out;
    }
    function fixOptionsText(all) {
        return fixRows().map(row => {
            const own = all[row[0]];
            const pairs = own ? FIX_OPTION_NAMES.filter(name => owns(own, name) && own[name] !== FIX_OPTION_DEFAULTS[name]).map(name => name + "=" + (own[name] === false ? "0" : own[name])) : [];
            return pairs.length ? row[0] + ":" + pairs.join(";") : "";
        }).filter(Boolean).join(",");
    }
    // The options written the one way they're saved; unknown sites or values are dropped. Undefined for anything else.
    function fixOptionsClean(raw) { return typeof raw === "string" && raw.length <= 1200 ? fixOptionsText(fixOptionsParse(raw)) : undefined; }
    function fixOptions(site) { return Object.assign({}, FIX_OPTION_DEFAULTS, fixOptionsParse(settings.fixEmbedsOptions)[site.id]); }
    function fixOptionsChanged(site) { return !!fixOptionsParse(settings.fixEmbedsOptions)[site.id]; }
    function fixSetOption(siteId, name, value) {
        const all = Object.assign({}, fixOptionsParse(settings.fixEmbedsOptions)), own = Object.assign({}, all[siteId]);
        if (value === FIX_OPTION_DEFAULTS[name]) delete own[name]; else own[name] = value;
        all[siteId] = own;
        setSetting("fixEmbedsOptions", fixOptionsText(all));
    }
    function fixResetOptions(siteId) {
        const all = Object.assign({}, fixOptionsParse(settings.fixEmbedsOptions));
        delete all[siteId];
        setSetting("fixEmbedsOptions", fixOptionsText(all));
    }
    // Settings from before 1.21.0: one Post style, Translate posts, Dark Tumblr posts and Remove tracking for every site.
    function fixOptionsFromGlobal(raw) {
        if (!fixEmbeds.sites) fixTables();
        const all = Object.create(null), mode = raw.fixEmbedsTranslate;
        const lang = mode === "custom" ? (TRANSLATE_LANGUAGES.includes(raw.fixEmbedsLanguage) ? raw.fixEmbedsLanguage : null) : mode === "discord" || mode === "phone" ? mode : null;
        fixRows().forEach(row => {
            const site = fixEmbeds.sites[row[0]], own = {}, can = test => site.services.some(test);
            if (raw.fixEmbedsClean === false) own.clean = false;
            if (raw.fixEmbedsDark === false && can(service => service.dark)) own.dark = false;
            if (FIX_STYLES.includes(raw.fixEmbedsStyle) && raw.fixEmbedsStyle !== "full" && can(service => service.styles && owns(service.styles, raw.fixEmbedsStyle))) own.style = raw.fixEmbedsStyle;
            if (lang && can(service => service.lang)) own.lang = lang;
            all[site.id] = own;
        });
        return fixOptionsText(all);
    }
    // Where a service sends links, for the list: "fixupx.com".
    function fixServiceHost(site, service) {
        const to = typeof service.to === "string" ? service.to.replace(/^https:\/\//, "") : service.to[site.hosts[0]] || "";
        // With the site's post style, so the row shows where links really go: "g.fixupx.com".
        const host = to.split("/")[0].replace("*.", "");
        return (typeof service.to === "string" ? "" : fixStylePrefix(site, service, host)) + host;
    }
    function fixClean(site, query) {
        const own = fixEmbeds.tracking[site.id], kept = query.split("&").filter(pair => {
            if (!pair) return false;
            const at = pair.indexOf("="), name = at < 0 ? pair : pair.slice(0, at);
            return !FIX_TRACKING_ANY.test(name) && !(own && own.test(name));
        });
        return kept.length ? "?" + kept.join("&") : "";
    }
    // The subdomain that asks the service for the look you picked ("g.fixupx.com"). Only on the service's own two-part host:
    // vm.tnktok.com or fxreddit.seria.moe can't take one. Looks a service doesn't have send the full post.
    function fixStylePrefix(site, service, to) {
        const styles = service.styles, style = fixOptions(site).style;
        if (!styles || to.split("/")[0].split(".").length !== 2) return "";
        return owns(styles, style) ? styles[style] : styles.full || "";
    }
    // The language a site's posts are translated into (its lang option), as a Google code like Translate messages uses, or null.
    function fixTargetLanguage(mode) {
        if (TRANSLATE_LANGUAGES.includes(mode)) return mode;
        if (mode !== "discord" && mode !== "phone") return null;
        const parts = localeCode(mode).split("-"), base = parts[0].toLowerCase();
        return base === "zh" ? (/^(TW|HK|MO|Hant)$/i.test(parts[1] || "") ? "zh-TW" : "zh-CN") : base === "nb" || base === "nn" ? "no" : base === "iw" ? "he" : base;
    }
    // Each service's name for that language, checked against their own translations; null where it has none.
    // phixiv only has English, Chinese and Korean (Japanese is pixiv's own).
    const FIX_LANGUAGE_CODES = {fx:{"zh-CN":"zh-cn", "zh-TW":"zh-tw", fil:"tl"}, vx:{"zh-CN":"zh-hans", "zh-TW":"zh-hant", no:"nb", fil:"tl", pt:null, km:null},
        bsky:{no:"nb", fil:null, "zh-CN":"zh-cn", "zh-TW":"zh-tw"}, pixiv:{en:"en", "zh-CN":"zh", "zh-TW":"zh_tw", ko:"ko"}};
    function fixLanguageFor(site, service) {
        if (!service.lang) return null;
        const code = fixTargetLanguage(fixOptions(site).lang);
        if (!code) return null;
        const table = FIX_LANGUAGE_CODES[service.lang];
        if (owns(table, code)) return table[code];
        return service.lang === "pixiv" ? null : code;
    }
    // One link: {site, service, link}, or null when it isn't a post on a site you fix. A closing ")" or "." stays outside it.
    const FIX_TAIL = /[.,!?:;'")\]}*_~]+$/, FIX_SUBDOMAIN = /^(?:www|m|mobile|old|new|web)\./, FIX_BLOG = /^[a-z0-9-]{1,32}$/;
    const fixDarkReCache = new Map();
    function fixLink(host, rest, clean) {
        if (!fixEmbeds.hosts) fixTables();
        let bare = host.toLowerCase(), key, blog = "";
        if (FIX_SUBDOMAIN.test(bare)) bare = bare.slice(bare.indexOf(".") + 1);
        let site = fixEmbeds.hosts[bare];
        if (site) key = bare;
        else {
            // A blog's own address: staff.tumblr.com.
            const dot = bare.indexOf("."), parent = dot > 0 ? fixEmbeds.hosts[bare.slice(dot + 1)] : null;
            if (!parent || !parent.sub || !FIX_BLOG.test(bare.slice(0, dot))) return null;
            site = parent; blog = bare.slice(0, dot); key = "*." + bare.slice(dot + 1);
        }
        const tail = FIX_TAIL.exec(rest), body = tail ? rest.slice(0, tail.index) : rest;
        const path = site.path instanceof RegExp ? site.path : site.path[key];
        if (!path || !path.test(body)) return null;
        const service = fixService(site);
        if (!service) return null;
        const options = fixOptions(site);
        let address = body;
        const hash = address.indexOf("#"), fragment = hash < 0 ? "" : address.slice(hash);
        let noHash = hash < 0 ? address : address.slice(0, hash);
        if (clean !== false && options.clean) {
            const q = noHash.indexOf("?");
            if (q >= 0) noHash = noHash.slice(0, q) + fixClean(site, noHash.slice(q + 1));
        }
        // Translated posts: FxTwitter, vxTwitter and FxBluesky add the language after the post (/status/20/ja), phixiv in front.
        const language = fixLanguageFor(site, service);
        if (language) {
            const q = noHash.indexOf("?"), path = q < 0 ? noHash : noHash.slice(0, q), query = q < 0 ? "" : noHash.slice(q);
            if (service.at && service.at.test(path)) noHash = (service.lang === "pixiv" ? path.replace(/^\/(?:[a-z]{2}(?:_[a-z]{2})?\/)?/, "/" + language + "/") :
                path.replace(/\/$/, "") + "/" + language) + query;
        }
        // Dark posts (#87): fxtumblr draws the post on a dark background.
        if (service.dark && options.dark) {
            let dkRe = fixDarkReCache.get(service.dark);
            if (!dkRe) { dkRe = new RegExp("[?&]" + service.dark + "(?:[=&]|$)"); if (fixDarkReCache.size < 16) fixDarkReCache.set(service.dark, dkRe); }
            if (!dkRe.test(noHash)) noHash += (noHash.indexOf("?") < 0 ? "?" : "&") + service.dark;
        }
        address = noHash + fragment;
        let fixed;
        if (typeof service.to === "string") fixed = service.to.replace(/\{(url|host|path)\}/g, (_, part) =>
            part === "url" ? encodeURIComponent("https://" + bare + address) : part === "host" ? bare : address);
        else {
            const to = service.to[key].replace("*", blog);
            fixed = "https://" + fixStylePrefix(site, service, to) + to + address;
        }
        return {site, service, link:fixed + (tail ? tail[0] : "")};
    }
    // Code, escaped text and <links in angle brackets> (Discord's way to send a link without a preview) are left as written.
    const FIX_SCAN = /```[\s\S]*?(?:```|$)|``[^\n]*?(?:``|$)|`[^`\n]*(?:`|$)|\\[\s\S]|<https?:\/\/[^\s>]*>|https?:\/\/([A-Za-z0-9.-]+)([\/?#][^\s<>|]*)/g;
    function fixContent(content) {
        // A message without a link costs one indexOf.
        if (typeof content !== "string" || content.indexOf("://") < 0) return content;
        let changed = 0;
        const out = content.replace(FIX_SCAN, (match, host, rest) => {
            if (!host) return match;
            const fixed = fixLink(host, rest);
            if (!fixed) return match;
            changed++;
            return fixed.link;
        });
        if (!changed) return content;
        fixEmbeds.pending = changed;
        return out;
    }
    // Counted only once the fixed text is really what's sent, not when it's sent as written because it got too long.
    function fixCounted() {
        if (!fixEmbeds.pending) return;
        fixEmbeds.count += fixEmbeds.pending; fixEmbeds.pending = 0;
        later(() => notify("fixEmbeds"), 0);
    }
    // Longer links never make a message too long to send: it goes as written instead, unless Send long messages splits it.
    // An edit is never split, so it always has to fit.
    function fixFits(content, edit) {
        if (!edit && features.splitMessages && enabled("splitMessages")) return true;
        const user = currentUser();
        return content.length <= (user && user.premiumType === 2 ? 4000 : 2000);
    }
    // MessageActionCreators (7445) sendMessage(channelId, message) and editMessage(channelId, messageId, {content}).
    function fixEmbedsSend(orig, self, args) {
        const message = args[1];
        if (!message || typeof message.content !== "string" || message.content.indexOf("://") < 0 || !enabled("fixEmbeds")) return orig.apply(self, args);
        patchHit("fixEmbeds");
        const content = fixContent(message.content);
        if (content === message.content || !fixFits(content)) return orig.apply(self, args);
        fixCounted();
        const next = Array.from(args); next[1] = cloneRecord(message, {content});
        return orig.apply(self, next);
    }
    function fixEmbedsEdit(orig, self, args) {
        const edit = args[2];
        if (!edit || typeof edit.content !== "string" || edit.content.indexOf("://") < 0 || !enabled("fixEmbeds")) return orig.apply(self, args);
        const content = fixContent(edit.content);
        if (content === edit.content || !fixFits(content, true)) return orig.apply(self, args);
        fixCounted();
        const next = Array.from(args); next[2] = cloneRecord(edit, {content});
        return orig.apply(self, next);
    }

    // Voice channel options (#103). One Flux listener (the dispatcher, module 584) serves the first two parts, and each part
    // acts on the next tick because Flux can't start a dispatch from inside a listener.
    // Volume when joining: VOICE_CHANNEL_SELECT carries the new channelId, null on leaving. Only a join from no channel
    // counts, so switching channels doesn't undo a volume changed in the call. It sets Discord's output volume
    // (AudioActionCreators 5343, the same action as the slider in Voice settings, 100 being Discord's default).
    // Audio output when joining: once the voice connection is up (RTC_CONNECTION_STATE, RTC_CONNECTED), the chosen device is
    // picked from AudioManagerStore (9059) with Discord's own action, the one the output sheet in the voice panel uses
    // (AudioManagerActionCreator 9068). Devices are told apart by simpleDeviceType (AudioDeviceType, 9060). A device that
    // isn't connected leaves Discord's choice alone, and so does one that's already in use.
    const VOICE_OUTPUTS = ["default", "speaker", "earpiece", "bluetooth", "wired"];
    const VOICE_OUTPUT_TYPES = {speaker:"SPEAKERPHONE", earpiece:"EARPIECE", bluetooth:"BLUETOOTH_HEADSET", wired:"WIRED_HEADSET"};
    const voiceOptions = {dispatcher:null, joined:false, channelId:null, leaving:false, asked:false};
    function voiceOptionsInit(dispatcher) {
        if (voiceOptions.dispatcher || !dispatcher || typeof dispatcher.subscribe !== "function") return;
        voiceOptions.dispatcher = dispatcher;
        dispatcher.subscribe("VOICE_CHANNEL_SELECT", voiceOptionsSelect);
        dispatcher.subscribe("RTC_CONNECTION_STATE", voiceOptionsState);
        dispatcher.subscribe("LOGOUT", () => { voiceOptions.joined = false; });
    }
    function voiceOptionsSelect(event) {
        const joined = !!(event && event.channelId), joining = joined && !voiceOptions.joined;
        voiceOptions.joined = joined; voiceOptions.channelId = joined ? event.channelId : null;
        if (joining && enabled("voiceOptions") && settings.voiceOptionsVolume) later(voiceVolumeApply, 0);
    }
    function voiceVolumeApply() {
        if (!enabled("voiceOptions") || !settings.voiceOptionsVolume) return;
        const audio = inspectedExport(5602, "default");
        if (audio && typeof audio.setOutputVolume === "function") try { audio.setOutputVolume(settings.voiceOptionsVolumeLevel); } catch (_) { void _; }
    }
    function voiceOptionsState(event) {
        if (!event || !enabled("voiceOptions") || settings.voiceOptionsOutput === "default") return;
        const states = inspectedExport(1071, "RTCConnectionStates"), contexts = inspectedExport(5451, "MediaEngineContextTypes");
        if (!states || event.state !== states.CONNECTED || contexts && event.context !== contexts.DEFAULT) return;
        later(voiceOutputApply, 0);
    }
    function voiceOutputApply() {
        if (!enabled("voiceOptions") || settings.voiceOptionsOutput === "default") return;
        const store = inspectedExport(9306, "default"), choose = inspectedExport(9315, "setAudioOutputDevice"), types = inspectedExport(9307, "AudioDeviceType");
        if (!store || typeof choose !== "function" || !types || typeof store.getAudioDevices !== "function") return;
        try {
            const devices = store.getAudioDevices(), wanted = types[VOICE_OUTPUT_TYPES[settings.voiceOptionsOutput]];
            const device = Array.isArray(devices) && wanted !== undefined ? devices.find(entry => entry && entry.simpleDeviceType === wanted) : null;
            if (!device) return;
            const active = typeof store.getActiveAudioDevice === "function" ? store.getActiveAudioDevice() : null;
            if (!active || active.deviceId !== device.deviceId) choose(device);
        } catch (_) { void _; }
    }
    // Join and leave sounds: Discord's voice panel plays them through playSound (SoundUtils 11372) by name, the way every
    // in-app sound plays. Turned off, the call is skipped. Quieter, the sound's volume (0 to 1, MobileAudioSound 11376) is
    // set from the moment it's made until it plays: both happen inside this one synchronous call, so the level only ever
    // reaches these two sounds.
    const VOICE_SOUNDS = {user_join:"voiceOptionsJoinSound", user_leave:"voiceOptionsLeaveSound"};
    let voiceSoundLevel = null, voiceSoundPatched = false;
    function voiceSoundPlay(orig, self, args) {
        const key = VOICE_SOUNDS[args[0]];
        if (!key || !enabled("voiceOptions")) return orig.apply(self, args);
        if (!settings[key]) return Promise.resolve();
        if (settings.voiceOptionsSoundVolume >= 100 || !voiceSoundPatch()) return orig.apply(self, args);
        voiceSoundLevel = settings.voiceOptionsSoundVolume / 100;
        try { return orig.apply(self, args); } finally { voiceSoundLevel = null; }
    }
    function voiceSoundPatch() {
        if (voiceSoundPatched) return true;
        const Sound = inspectedExport(10954, "MobileAudioSound"), proto = Sound && Sound.prototype;
        if (!proto || typeof proto.play !== "function" || typeof proto.playWithListener !== "function") return false;
        ["play", "playWithListener"].forEach(name => {
            const orig = proto[name];
            proto[name] = function () { if (voiceSoundLevel !== null) try { this.volume = voiceSoundLevel; } catch (_) { void _; } return orig.apply(this, arguments); };
        });
        return voiceSoundPatched = true;
    }
    // Soundboard sound when you leave: Discord sends a soundboard sound with a plain request to the channel (HTTP.post of
    // Endpoints.SEND_SOUNDBOARD_SOUND, VoiceChannelEffectsActionCreators 7058), and the server plays it for everyone in the
    // channel, so it still plays after you've gone. The Disconnect button (SelectedChannelActionCreators 6145, disconnect)
    // waits for that request to finish, at most a moment, before it really leaves, so the leave can't beat the sound to the
    // server. Needs Nitro, like Discord's own sounds from other servers: with it off, nothing is sent and leaving is
    // untouched. The saved sound is "guildId:soundId"; sounds come from SoundboardStore (5528).
    const VOICE_SOUND_ID = /^[\w-]{1,24}:[\w-]{1,24}$/;
    function voiceNitro() {
        const user = currentUser();
        return !!user && (user.premiumType === 1 || user.premiumType === 2);
    }
    function voiceLeave(orig, self, args) {
        const channelId = voiceOptions.channelId, saved = settings.voiceOptionsExitSound;
        if (!channelId || voiceOptions.leaving || !enabled("voiceOptions") || !settings.voiceOptionsExit || !VOICE_SOUND_ID.test(saved) || !voiceNitro()) return orig.apply(self, args);
        patchHit("voiceOptions");
        const http = inspectedExport(1287, "HTTP"), endpoints = inspectedExport(1071, "Endpoints");
        if (!http || typeof http.post !== "function" || !endpoints || typeof endpoints.SEND_SOUNDBOARD_SOUND !== "function") return orig.apply(self, args);
        const cut = saved.indexOf(":"), guildId = saved.slice(0, cut), body = {sound_id:saved.slice(cut + 1)};
        if (guildId !== String(inspectedExport(6745, "DEFAULT_SOUND_GUILD_ID"))) body.source_guild_id = guildId;
        let sent = null;
        try { sent = http.post({url:endpoints.SEND_SOUNDBOARD_SOUND(channelId), body}); } catch (_) { void _; }
        if (!sent || typeof sent.then !== "function") return orig.apply(self, args);
        voiceOptions.leaving = true;
        let done = false;
        const leave = () => { if (done) return; done = true; voiceOptions.leaving = false; try { orig.apply(self, args); } catch (_) { void _; } };
        sent.then(leave, leave);
        later(leave, 1500);
    }
    // The sound picker on the options page, laid out like Discord's own soundboard and emoji pickers: a row that shows the sound
    // you picked opens a sheet over the page with a search box, a strip of servers and a grid of sounds with their emoji.
    // Tapping a sound picks it and closes the sheet; tapping the picked one again clears it.
    const VOICE_SHEET = "BettercordVoiceSounds", VOICE_TILE_MIN = 150, VOICE_GAP = 8, VOICE_PEEK = 3;
    const VOICE_SOUND_DARK = {top:{backgroundColor:"#2b2d31", paddingHorizontal:16, paddingBottom:12},
        chip:{height:44, borderRadius:14, alignItems:"center", justifyContent:"center", overflow:"hidden", borderWidth:2, borderColor:"transparent", backgroundColor:"#35373c"},
        chipOn:{borderColor:"#5865f2"}, initials:{color:"#dbdee1", fontSize:14, fontWeight:"700"},
        tile:{flexDirection:"row", alignItems:"center", gap:8, height:46, paddingHorizontal:10, borderRadius:10, borderWidth:2, borderColor:"transparent", backgroundColor:"#35373c"},
        tileOn:{borderColor:"#5865f2", backgroundColor:"#5865f229"}, name:{color:"#f2f3f5", fontSize:14, fontWeight:"600", flexShrink:1},
        head:{flexDirection:"row", alignItems:"center", gap:4, paddingVertical:2}};
    // Every sound the store has loaded, one list per server with Discord's own first. Each is {id, name, emojiId, emojiName}.
    function voiceSoundLists() {
        const store = inspectedExport(5448, "default"), defaultId = String(inspectedExport(6745, "DEFAULT_SOUND_GUILD_ID")), guilds = inspectedExport(5115, "default");
        let raw = null;
        try { raw = store && typeof store.getSounds === "function" ? store.getSounds() : null; } catch (_) { void _; }
        const lists = new Map();
        const add = (key, sounds) => {
            const items = Array.isArray(sounds) ? sounds : sounds && typeof sounds === "object" ? Object.keys(sounds).map(id => sounds[id]) : [];
            for (let i = 0; i < items.length && i < 100; i++) {
                const sound = items[i];
                if (!sound || sound.soundId == null || typeof sound.name !== "string" || sound.available === false) continue;
                const guild = String(sound.guildId != null ? sound.guildId : key), id = guild + ":" + sound.soundId;
                if (!VOICE_SOUND_ID.test(id)) continue;
                const emojiId = sound.emojiId != null ? String(sound.emojiId) : "";
                let list = lists.get(guild); if (!list) lists.set(guild, list = []);
                list.push({id, name:sound.name, emojiId:/^\d{1,24}$/.test(emojiId) ? emojiId : "", emojiName:typeof sound.emojiName === "string" ? sound.emojiName : ""});
            }
        };
        if (raw instanceof Map) raw.forEach((sounds, key) => add(String(key), sounds));
        else if (raw && typeof raw === "object") Object.keys(raw).forEach(key => add(key, raw[key]));
        const guildOf = guild => { try { return guilds && typeof guilds.getGuild === "function" ? guilds.getGuild(guild) : null; } catch (_) { return null; } };
        const name = guild => guild === defaultId ? tr("Default sounds") : (guildOf(guild) || {}).name || guild;
        const order = Array.from(lists.keys()).sort((a, b) => a === defaultId ? -1 : b === defaultId ? 1 : name(a).localeCompare(name(b))).slice(0, 40);
        return {lists, order, defaultId, guildOf, name};
    }
    // Asks Discord for the sounds once, and redraws whenever its store has more.
    function useVoiceSounds() {
        const [, refresh] = React.useState(0);
        React.useEffect(() => {
            const store = inspectedExport(5448, "default"), fetchSounds = inspectedExport(11863, "maybeFetchSoundboardSounds");
            if (!voiceOptions.asked && typeof fetchSounds === "function") { voiceOptions.asked = true; try { fetchSounds(); } catch (_) { void _; } }
            if (!store || typeof store.addChangeListener !== "function") return undefined;
            const fn = () => refresh(n => n + 1);
            store.addChangeListener(fn);
            return () => { try { store.removeChangeListener(fn); } catch (_) { void _; } };
        }, []);
        return voiceSoundLists();
    }
    // The sound's own emoji (a custom one is an image, a standard one is text), or Discord's soundboard icon.
    function VoiceSoundEmoji(props) {
        const Icon = bcIcon(13559, "SoundboardIcon"), sound = props.sound;
        if (sound.emojiId) return el(RN.Image, {style:{width:24, height:24}, source:{uri:"https://cdn.discordapp.com/emojis/" + sound.emojiId + ".webp?size=64&quality=lossless"}, accessible:false});
        if (sound.emojiName) return el(RN.Text, {style:{fontSize:20, width:24, textAlign:"center"}, accessible:false}, sound.emojiName);
        return el(RN.View, {style:{width:24, alignItems:"center"}}, el(Icon, {size:"sm", color:props.color}));
    }
    function openVoiceSounds() {
        const ui = reviewUI();
        if (!ui.ActionSheet || typeof ui.showSheet !== "function") return;
        try { ui.showSheet({key:VOICE_SHEET, content:el(VoiceSoundSheet, null), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // On the page: one row with the picked sound (its emoji, name and server). It opens the sheet.
    function VoiceSoundPicker(props) {
        const ui = reviewUI(), Group = ui.TableRowGroup || RN.View, Chevron = bcIcon(7720, "ChevronSmallRightIcon"), data = useVoiceSounds(), saved = settings.voiceOptionsExitSound;
        let current = null, currentGuild = "";
        data.lists.forEach((list, guild) => { const found = list.find(sound => sound.id === saved); if (found) { current = found; currentGuild = guild; } });
        return el(Group, {key:"sound"}, ui.TableRow ? el(ui.TableRow, {key:"current", label:current ? current.name : tr("Choose a sound"), subLabel:current ? data.name(currentGuild) : undefined,
            icon:current && (current.emojiId || current.emojiName) ? el(VoiceSoundEmoji, {sound:current}) : rowIcon(13559, "SoundboardIcon"),
            trailing:el(Chevron, {size:"sm"}), onPress:() => { if (!props.on) return; haptic("SELECTION"); openVoiceSounds(); }, disabled:!props.on}) : null);
    }
    function VoiceSoundSheet() {
        useLanguage();
        const [query, setQuery] = React.useState(""), [server, setServer] = React.useState(""), [width, setWidth] = React.useState(0);
        const ui = reviewUI(), Text = inspectedExport(5762, "Text"), SearchField = inspectedExport(7421, "SearchBar"), Scroll = inspectedExport(6996, "BottomSheetScrollView");
        const Press = RN.Pressable || RN.TouchableOpacity, Icon = bcIcon(13559, "SoundboardIcon");
        const s = useThemed("voiceSounds", c => ({top:cloneRecord(VOICE_SOUND_DARK.top, {backgroundColor:c.MOBILE_ACTIONSHEET_BACKGROUND || c.BACKGROUND_SURFACE_HIGH}),
            chip:cloneRecord(VOICE_SOUND_DARK.chip, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}), chipOn:{borderColor:c.BACKGROUND_BRAND},
            initials:cloneRecord(VOICE_SOUND_DARK.initials, {color:c.TEXT_DEFAULT}),
            tile:cloneRecord(VOICE_SOUND_DARK.tile, {backgroundColor:c.BACKGROUND_MOD_SUBTLE}),
            tileOn:{borderColor:c.BACKGROUND_BRAND, backgroundColor:c.MENTION_BACKGROUND}, name:cloneRecord(VOICE_SOUND_DARK.name, {color:c.TEXT_STRONG}),
            head:VOICE_SOUND_DARK.head}), VOICE_SOUND_DARK);
        const data = useVoiceSounds(), saved = settings.voiceOptionsExitSound;
        const pick = sound => { haptic("SELECTION"); setSetting("voiceOptionsExitSound", sound.id === saved ? "" : sound.id); hideReviewSheet(ui, VOICE_SHEET); };
        const needle = searchFold(query.trim()), inner = width - 32, columns = Math.max(2, Math.floor((inner + VOICE_GAP) / (VOICE_TILE_MIN + VOICE_GAP)));
        const tileWidth = Math.floor((inner - VOICE_GAP * (columns - 1)) / columns);
        const tile = sound => el(Press, {key:sound.id, onPress:() => pick(sound), accessibilityRole:"button", accessibilityLabel:sound.name, accessibilityState:{selected:sound.id === saved},
            style:[s.tile, sound.id === saved ? s.tileOn : null, {width:tileWidth}]}, el(VoiceSoundEmoji, {sound}),
            Text ? el(Text, {variant:"text-sm/semibold", color:"text-strong", lineClamp:1, style:{flexShrink:1}}, sound.name) : el(RN.Text, {numberOfLines:1, style:s.name}, sound.name));
        const chip = (guild, label, content, wide) => el(Press, {key:"chip:" + guild, onPress:() => { haptic("SELECTION"); animateLayout(); setServer(guild); }, accessibilityRole:"button",
            accessibilityLabel:label, accessibilityState:{selected:server === guild}, style:[s.chip, wide ? {minWidth:44, paddingHorizontal:12} : {width:44}, server === guild ? s.chipOn : null]}, content);
        const initials = label => String(label).split(/\s+/).filter(Boolean).slice(0, 2).map(word => Array.from(word)[0]).join("").toUpperCase();
        const search = SearchField ? el(SearchField, {key:"search", placeholder:tr("Search sounds"), value:query, onChange:text => setQuery(String(text || ""))}) :
            ui.TextInput ? el(ui.TextInput, {key:"search", placeholder:tr("Search sounds"), value:query, onChange:text => setQuery(String(text || ""))}) : null;
        const strip = data.order.length > 1 && !needle ? el(RN.ScrollView, {key:"servers", horizontal:true, showsHorizontalScrollIndicator:false,
            style:{marginTop:12, flexGrow:0}, contentContainerStyle:{gap:VOICE_GAP}},
            [chip("", tr("All"), el(RN.Text, {numberOfLines:1, style:s.initials}, tr("All")), true)].concat(data.order.map(guild => {
                const uri = guild === data.defaultId ? null : serverIconUri(data.guildOf(guild), 96), label = data.name(guild);
                return chip(guild, label, guild === data.defaultId ? el(Icon, {size:"md"}) : uri ? el(RN.Image, {style:{width:40, height:40}, source:{uri}}) :
                    el(RN.Text, {style:s.initials}, initials(label)));
            }))) : null;
        const sections = [];
        data.order.forEach(guild => {
            if (server && !needle && guild !== server) return;
            const all = data.lists.get(guild).filter(sound => !needle || searchFold(sound.name).includes(needle));
            if (!all.length) return;
            const capped = !server && !needle && all.length > columns * VOICE_PEEK;
            sections.push(el(RN.View, {key:"section:" + guild, style:{gap:8}},
                el(Press, {onPress:capped ? () => { haptic("SELECTION"); animateLayout(); setServer(guild); } : undefined, disabled:!capped, accessibilityRole:capped ? "button" : undefined,
                    accessibilityLabel:data.name(guild), style:s.head},
                    Text ? el(Text, {variant:"text-sm/semibold", color:"text-muted", lineClamp:1, style:{flexShrink:1}}, data.name(guild)) :
                        el(RN.Text, {numberOfLines:1, style:{color:"#949ba4", fontSize:13, fontWeight:"600", flexShrink:1}}, data.name(guild)),
                    capped ? el(bcIcon(7720, "ChevronSmallRightIcon"), {size:"xs"}) : null),
                el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:VOICE_GAP}}, (capped ? all.slice(0, columns * VOICE_PEEK) : all.slice(0, 60)).map(tile))));
        });
        const empty = !data.order.length ? footnote("empty", "Your sounds show up here once Discord has loaded them. Open the soundboard in a voice channel if the list is empty.") :
            !sections.length ? footnote("none", "No matching sounds") : null;
        const header = ui.Header ? el(ui.Header, {title:tr("Choose a sound"), trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, VOICE_SHEET)}) : undefined}) : undefined;
        // The search box and the servers stay at the top while the sounds scroll under them.
        const body = [el(RN.View, {key:"top", style:s.top}, search, strip),
            el(RN.View, {key:"sounds", style:{paddingHorizontal:16, paddingBottom:24, gap:16}, onLayout:event => { const w = event && event.nativeEvent && event.nativeEvent.layout && event.nativeEvent.layout.width;
                if (w && Math.abs(w - width) > 0.5) setWidth(w); }}, width ? (empty ? null : sections) : null, empty)];
        const scrollProps = {stickyHeaderIndices:[0], keyboardShouldPersistTaps:"handled"};
        return Scroll ? el(ui.ActionSheet || RN.View, {header, scrollable:true}, el(Scroll, scrollProps, body)) :
            el(ui.ActionSheet || RN.View, {header}, RN.ScrollView ? el(RN.ScrollView, scrollProps, body) : body);
    }
    // Bring back Tenor GIFs (#83): Discord's GIF picker asks Discord's API for /gifs/search, /gifs/trending and the rest
    // (GIFPickerActionCreators 10035 through HTTP.get, 1297), and since Tenor's API closed to Discord those answers come from
    // Klipy. Bettercord answers the same requests from Tenor's public v1 API, in the exact shape the picker's store (9731) reads,
    // so Tenor GIFs show in Discord's own picker: no new tab or button. "Tenor and Discord's GIFs" puts Tenor first and
    // mixes in Discord's own; "Only Tenor" uses Tenor for everything. If Tenor doesn't answer, Discord's own GIFs show.
    // GIFs are sent as tenor.com links, which Discord still turns into a playing GIF for everyone.
    const TENOR_API = "https://g.tenor.com/v1/", TENOR_KEY = "3Z0688EVWYKH";
    // Only the sizes the picker draws: tinywebp tiles (animated, ~5x smaller than tinygif), tinymp4 when Discord asks for
    // video, and the full gif for favourites. A 50-GIF page is ~70 KB of JSON instead of ~250 KB with every format.
    const TENOR_MEDIA = "tinywebp,tinygif,gif,tinymp4";
    const tenor = {cache:new Map(), ids:new Set(), down:false};
    // Discord's "en-US" is Tenor's "en_US".
    function tenorLocale(locale) { return typeof locale === "string" && /^[a-z]{2,3}(?:[-_][A-Za-z]{2,4})?$/.test(locale) ? locale.replace("-", "_") : "en_US"; }
    function tenorHealth(up) {
        if (tenor.down === !up) return;
        tenor.down = !up;
        later(() => notify("tenorGifs"), 0);
    }
    // Every answer is kept for 10 minutes, so scrolling further (a bigger limit), reopening the picker or going back to a
    // search reuses the pages it already has. contentfilter=medium matches Discord's own picker (no adult results).
    function tenorRequest(path, params) {
        let url = TENOR_API + path + "?key=" + TENOR_KEY + "&contentfilter=medium";
        for (const name in params) if (params[name] != null && params[name] !== "") url += "&" + name + "=" + encodeURIComponent(params[name]);
        const now = Date.now(), hit = tenor.cache.get(url);
        if (hit && hit.until > now) return hit.promise;
        if (typeof global.fetch !== "function") return Promise.reject(new Error("Bettercord: no fetch"));
        const Abort = global.AbortController, controller = typeof Abort === "function" ? new Abort() : null;
        const timer = controller ? later(() => controller.abort(), 6000, false) : undefined;
        const done = () => { if (timer !== undefined && global.clearTimeout) global.clearTimeout(timer); };
        const promise = Promise.resolve().then(() => global.fetch(url, Object.assign({method:"GET", credentials:"omit", headers:{Accept:"application/json"}},
            controller ? {signal:controller.signal} : {})))
            .then(res => { if (!res || !res.ok) throw new Error("Tenor " + (res && res.status)); return res.json(); })
            .then(body => { done(); tenorHealth(true); return body; }, error => { done(); tenor.cache.delete(url); tenorHealth(false); throw error; });
        tenor.cache.set(url, {promise, until:now + 600000});
        if (tenor.cache.size > 80) tenor.cache.delete(tenor.cache.keys().next().value);
        return promise;
    }
    // One Tenor result as the store's item: {id, url, src, gif_src, width, height}. url is what gets sent.
    function tenorItem(result, video) {
        const media = result && Array.isArray(result.media) ? result.media[0] : null;
        if (!media || typeof result.itemurl !== "string") return null;
        const thumb = video && media.tinymp4 || media.tinywebp || media.tinygif || media.gif, full = media.gif || media.tinygif || thumb;
        if (!thumb || typeof thumb.url !== "string") return null;
        const dims = Array.isArray(thumb.dims) ? thumb.dims : [];
        const id = String(result.id);
        if (tenor.ids.size > 4000) tenor.ids.clear();
        tenor.ids.add(id);
        return {id, url:result.itemurl, src:thumb.url, gif_src:full.url, width:dims[0] || 0, height:dims[1] || 0};
    }
    // Pages of 50 (Tenor's most), fetched until the picker's limit is reached: the same page URLs every time, so they cache.
    function tenorList(path, params, limit, format) {
        const want = Math.max(1, Math.min(200, Number(limit) || 50)), video = /mp4|webm/.test(String(format || "")), out = [], seen = new Set();
        const step = (pos, pages) => tenorRequest(path, cloneRecord(params, {limit:50, pos, media_filter:TENOR_MEDIA})).then(body => {
            const results = body && Array.isArray(body.results) ? body.results : [];
            for (let i = 0; i < results.length && out.length < want; i++) {
                const item = tenorItem(results[i], video);
                if (item && !seen.has(item.id)) { seen.add(item.id); out.push(item); }
            }
            const next = body && typeof body.next === "string" ? body.next : "";
            return out.length < want && results.length && next && next !== pos && next !== "0" && pages < 4 ? step(next, pages + 1) : out;
        });
        return step("", 1);
    }
    // Category tiles: Tenor sends each as a tinygif (~100 KB); the same GIF as a tinywebp is the same picture at ~8 KB.
    function tenorCategoryImage(src) { return typeof src === "string" ? src.replace(/^(https:\/\/media\d*\.tenor\.com\/[\w-]+?)AAAAM(\/[^/?#]+)\.gif$/, "$1AAAA1$2.webp") : src; }
    // Tenor first, then one of each: a page reads as one mixed list, and a bigger limit only adds to the end of it.
    function tenorMix(mine, theirs, limit) {
        const a = Array.isArray(mine) ? mine : [], b = Array.isArray(theirs) ? theirs : [], want = Math.max(1, Number(limit) || a.length + b.length), out = [];
        for (let i = 0; out.length < want && (i < a.length || i < b.length); i++) {
            if (i < a.length) out.push(a[i]);
            if (i < b.length && out.length < want) out.push(b[i]);
        }
        return out;
    }
    function tenorWords(mine, theirs, limit) {
        const out = [], seen = new Set(), want = Math.max(1, Number(limit) || 20);
        [mine, theirs].forEach(list => { if (Array.isArray(list)) list.forEach(word => {
            const key = typeof word === "string" ? word.trim().toLowerCase() : "";
            if (key && !seen.has(key) && out.length < want) { seen.add(key); out.push(word); } }); });
        return out;
    }
    // What Tenor answers for one picker request, or null to leave it to Discord.
    function tenorAnswer(url, query) {
        const locale = tenorLocale(query.locale), q = typeof query.q === "string" ? query.q.trim() : "";
        switch (url) {
            case "/gifs/search": return q ? {list:true, limit:query.limit, load:() => tenorList("search", {q, locale}, query.limit, query.media_format)} : null;
            case "/gifs/trending-gifs": return {list:true, limit:query.limit, load:() => tenorList("trending", {locale}, query.limit, query.media_format)};
            case "/gifs/trending-search": return {words:true, limit:20, load:() => tenorRequest("trending_terms", {locale, limit:20}).then(body => body && body.results || [])};
            case "/gifs/suggest": return q ? {words:true, limit:query.limit || 10, load:() =>
                tenorRequest("search_suggestions", {q, locale, limit:Math.min(20, Number(query.limit) || 10)}).then(body => body && body.results || [])} : null;
            // The categories screen: Tenor's featured searches, and its top trending GIF on the Trending tile.
            case "/gifs/trending": return {whole:true, load:() => Promise.all([tenorRequest("categories", {type:"featured", locale}),
                tenorList("trending", {locale}, 1, query.media_format)]).then(([body, top]) => {
                const tags = body && Array.isArray(body.tags) ? body.tags : [];
                const categories = tags.filter(tag => tag && typeof tag.searchterm === "string" && typeof tag.image === "string")
                    .map(tag => ({name:tag.searchterm, src:tenorCategoryImage(tag.image)}));
                if (!categories.length || !top.length) throw new Error("Tenor: no categories");
                return {categories, gifs:[{src:top[0].src}]};
            })};
            default: return null;
        }
    }
    function tenorResponse(body, base) { return Object.assign({ok:true, status:200, headers:{}}, base && typeof base === "object" ? base : null, {body}); }
    // HTTP.get(options) from HTTPUtils (1297): the picker's requests are the ones whose url starts with /gifs/.
    function tenorGet(orig, self, args) {
        const options = args[0], url = options && options.url;
        if (typeof url !== "string" || url.charCodeAt(1) !== 103 || url.indexOf("/gifs/") !== 0 || !enabled("tenorGifs")) return orig.apply(self, args);
        patchHit("tenorGifs");
        const answer = tenorAnswer(url, options.query && typeof options.query === "object" ? options.query : {});
        if (!answer) return orig.apply(self, args);
        const theirs = () => orig.apply(self, args);
        // Only Tenor, and the categories screen in both: Discord is asked only if Tenor doesn't answer.
        if (answer.whole || settings.tenorGifsSource === "tenor") return answer.load().then(body => tenorResponse(answer.words ? tenorWords(body, null, answer.limit) : body), () => theirs());
        // Both: one list from the two answers. If one fails the other still shows; only both failing is an error.
        const failed = {};
        return Promise.all([answer.load().then(body => body, () => failed),
            Promise.resolve().then(theirs).then(res => res, error => ({failed:error}))]).then(([mine, res]) => {
            const discord = res && res.failed === undefined && res !== failed ? res : null;
            if (mine === failed && !discord) throw res.failed;
            const body = discord ? discord.body : null, own = mine === failed ? [] : mine;
            return tenorResponse(answer.words ? tenorWords(own, body, answer.limit) : tenorMix(own, body, answer.limit), discord);
        });
    }
    // Picking a GIF reports it to Discord (POST /gifs/select) for Klipy's rankings. A Tenor GIF isn't Klipy's, so that's skipped.
    function tenorPost(orig, self, args) {
        const options = args[0];
        if (!options || options.url !== "/gifs/select" || !enabled("tenorGifs")) return orig.apply(self, args);
        const body = options.body, id = body && body.id != null ? String(body.id) : "";
        return id && tenor.ids.has(id) ? Promise.resolve(tenorResponse({}, {status:204})) : orig.apply(self, args);
    }
    // Discord's search box names Klipy (GifProvider 10036). It says Tenor in Only Tenor, and just GIFs while both show.
    function tenorPlaceholder(orig, self, args) {
        return enabled("tenorGifs") ? tr(settings.tenorGifsSource === "tenor" ? "Search Tenor" : "Search GIFs") : orig.apply(self, args);
    }

    // Translate messages: every message on screen that isn't in your language is shown translated, with a note
    // saying from what. Google Translate's free, keyless endpoint (the one its browser extension uses) translates
    // and detects the language in one go, and takes many messages per request: messages are sent in batches, only
    // once each, and only when they're drawn. Mentions, emojis, links, code and timestamps are never sent as text:
    // they're replaced by numbered tags the translator keeps in place, and put back as they were.
    const TRANSLATE_HOSTS = ["https://translate.googleapis.com", "https://clients5.google.com"];
    const TRANSLATE_PATH = "/translate_a/t?client=dict-chrome-ex&sl=auto&tl=";
    // Per request: Google accepts more, but smaller requests fail less and look like the extension's.
    const TRANSLATE_BATCH = 40, TRANSLATE_BATCH_CHARS = 6000, TRANSLATE_MAX_TEXT = 4500, TRANSLATE_CACHE = 2000;
    // Up to three requests at once, each with its own timeout: one slow answer no longer holds up the rest.
    // Translations are saved on the phone, so a chat opened again after a restart needs no request at all.
    const TRANSLATE_PARALLEL = 3, TRANSLATE_TIMEOUT_MS = 8000, TRANSLATE_FILE = "bettercord-translations.json", TRANSLATE_SAVED = 1500, TRANSLATE_SAVED_BYTES = 2 * 1024 * 1024;
    // Formatting whose words are translated. Every other node (mentions, emojis, links, code, timestamps) is kept as it is.
    const TRANSLATE_GROUPS = new Set(["strong", "em", "u", "s", "spoiler", "blockQuote", "subtext", "heading", "paragraph", "link"]);
    // Letters of any script, but not digits, punctuation or emojis (surrogates): those need no translating.
    const TRANSLATE_LETTER = /[A-Za-z\u00C0-\u024F\u0370-\u1FFF\u2C00-\uD7FF\uF900-\uFDFF\uFE70-\uFEFF\uFF21-\uFF5A\uFF66-\uFFDC]/g;
    const LANGUAGE_NAMES = {af:"Afrikaans", ar:"Arabic", bg:"Bulgarian", bn:"Bengali", ca:"Catalan", cs:"Czech", cy:"Welsh", da:"Danish", de:"German",
        el:"Greek", en:"English", eo:"Esperanto", es:"Spanish", et:"Estonian", fa:"Persian", fi:"Finnish", fil:"Filipino", tl:"Filipino", fr:"French",
        ga:"Irish", gl:"Galician", gu:"Gujarati", he:"Hebrew", hi:"Hindi", hr:"Croatian", hu:"Hungarian", hy:"Armenian", id:"Indonesian", is:"Icelandic",
        it:"Italian", ja:"Japanese", jv:"Javanese", ka:"Georgian", kk:"Kazakh", km:"Khmer", ko:"Korean", la:"Latin", lt:"Lithuanian", lv:"Latvian",
        mk:"Macedonian", ml:"Malayalam", mn:"Mongolian", mr:"Marathi", ms:"Malay", my:"Burmese", ne:"Nepali", nl:"Dutch", no:"Norwegian", pa:"Punjabi",
        pl:"Polish", pt:"Portuguese", ro:"Romanian", ru:"Russian", sk:"Slovak", sl:"Slovenian", sq:"Albanian", sr:"Serbian", sv:"Swedish", sw:"Swahili",
        ta:"Tamil", te:"Telugu", th:"Thai", tr:"Turkish", uk:"Ukrainian", ur:"Urdu", uz:"Uzbek", vi:"Vietnamese", zh:"Chinese"};
    const translate = {dispatcher:null, cache:new Map(), queue:[], shown:new Map(), timer:undefined, active:0,
        host:0, pausedUntil:0, failures:0, translated:0, error:"", generation:0, version:0, layouts:new WeakMap(), refreshing:new Set(),
        restored:false, restoring:false, saveTimer:undefined, saving:false,
        // Your choice for single messages from the hold menu: true translates it, false keeps the original.
        // With "Only when you ask", only messages set to true are translated.
        choice:new Map(), asked:new Set(),
        // Chats translated as a whole from the translate bar (#82), in "Only when you ask". A message's own choice still wins.
        // Like Telegram: kept while Discord is open, so leaving and coming back still translates. Never saved, so after
        // Discord restarts every chat asks again.
        channels:new Set(),
        // Chats with a message you could translate: one Google already said isn't in your language. Only those show the bar.
        foreign:new Map()};
    const TRANSLATE_CHOICES = 1000, TRANSLATE_FOREIGN = 200, TRANSLATE_CHANNELS = 200;
    // What a message does when you haven't chosen for it: translated, unless you only translate when you ask and its chat isn't on.
    function translateDefault(channelId) { return settings.translateMode !== "manual" || translateChatOn(channelId); }
    // A chat you translated from the bar. Only while the bar is one of the ways you ask, so choosing "Message menu" never
    // leaves chats translated with no bar to turn them back.
    function translateChatOn(channelId) { return settings.translateAsk !== "menu" && translate.channels.has(channelId); }
    // Whether a message is likely not in the language you translate into, decided on the phone without sending it
    // anywhere (#82): it only decides whether the translate bar shows. The writing system tells most languages apart
    // (Cyrillic, Arabic, Hangul...). For Latin text against a Latin language, it takes letters that language doesn't
    // use, or at least two everyday words of another one, so a stray accent or a word like "die" never shows the bar.
    const TRANSLATE_SCRIPTS = [["cyrl", /[\u0400-\u04ff]/], ["arab", /[\u0600-\u06ff]/], ["hebr", /[\u0590-\u05ff]/], ["deva", /[\u0900-\u097f]/],
        ["thai", /[\u0e00-\u0e7f]/], ["hang", /[\uac00-\ud7af]/], ["kana", /[\u3040-\u30ff]/], ["hani", /[\u4e00-\u9fff]/], ["grek", /[\u0370-\u03ff]/]];
    const TRANSLATE_SCRIPT_OF = {ru:"cyrl", uk:"cyrl", bg:"cyrl", sr:"cyrl", mk:"cyrl", kk:"cyrl", mn:"cyrl", ar:"arab", fa:"arab", ur:"arab", he:"hebr",
        hi:"deva", mr:"deva", ne:"deva", th:"thai", ko:"hang", ja:"kana", zh:"hani", el:"grek"};
    // Letters each Latin language writes with, beyond a-z. Anything else in a message is another language's.
    const LATIN_LETTERS = {en:"", de:"\u00e4\u00f6\u00fc\u00df", fr:"\u00e0\u00e2\u00e6\u00e7\u00e9\u00e8\u00ea\u00eb\u00ee\u00ef\u00f4\u0153\u00f9\u00fb\u00fc\u00ff",
        es:"\u00e1\u00e9\u00ed\u00f1\u00f3\u00fa\u00fc", it:"\u00e0\u00e8\u00e9\u00ec\u00ed\u00f2\u00f3\u00f9\u00fa", pt:"\u00e0\u00e1\u00e2\u00e3\u00e7\u00e9\u00ea\u00ed\u00f3\u00f4\u00f5\u00fa",
        nl:"\u00e9\u00eb\u00ef\u00f6", sv:"\u00e5\u00e4\u00f6", no:"\u00e5\u00e6\u00f8", da:"\u00e5\u00e6\u00f8", fi:"\u00e4\u00f6\u00e5",
        pl:"\u0105\u0107\u0119\u0142\u0144\u00f3\u015b\u017a\u017c", cs:"\u00e1\u010d\u010f\u00e9\u011b\u00ed\u0148\u00f3\u0159\u0161\u0165\u00fa\u016f\u00fd\u017e",
        sk:"\u00e1\u00e4\u010d\u010f\u00e9\u00ed\u013a\u013e\u0148\u00f3\u00f4\u0155\u0161\u0165\u00fa\u00fd\u017e", hu:"\u00e1\u00e9\u00ed\u00f3\u00f6\u0151\u00fa\u00fc\u0171",
        ro:"\u0103\u00e2\u00ee\u0219\u021b\u015f\u0163", tr:"\u00e7\u011f\u0131\u00f6\u015f\u00fc", hr:"\u010d\u0107\u0111\u0161\u017e", sl:"\u010d\u0161\u017e",
        lt:"\u0105\u010d\u0119\u0117\u012f\u0161\u0173\u016b\u017e", lv:"\u0101\u010d\u0113\u0123\u012b\u0137\u013c\u0146\u0161\u016b\u017e", et:"\u00e4\u00f5\u00f6\u00fc\u0161\u017e",
        vi:"\u00e0\u00e1\u00e2\u00e3\u00e8\u00e9\u00ea\u00ec\u00ed\u00f2\u00f3\u00f4\u00f5\u00f9\u00fa\u00fd\u0103\u0111\u0129\u0169\u01a1\u01b0\u1ea1-\u1ef9",
        ca:"\u00e0\u00e7\u00e8\u00e9\u00ed\u00ef\u00f2\u00f3\u00fa\u00fc", is:"\u00e1\u00e6\u00e9\u00ed\u00f0\u00f3\u00f6\u00fa\u00fd\u00fe", ga:"\u00e1\u00e9\u00ed\u00f3\u00fa",
        sq:"\u00e7\u00eb", eo:"\u0109\u011d\u0125\u0135\u015d\u016d", gl:"\u00e1\u00e9\u00ed\u00f1\u00f3\u00fa"};
    // Everyday words that are only one language's (none of them an English word), to tell Latin languages apart.
    const LATIN_WORDS = {
        en:["the", "and", "you", "what", "with", "this", "that", "have", "just", "about", "from", "your", "they", "would", "there", "their", "don't", "can't", "it's", "that's"],
        es:["que", "qu\u00e9", "los", "las", "del", "una", "uno", "por", "para", "con", "sin", "pero", "como", "c\u00f3mo", "m\u00e1s", "muy", "todo", "toda", "todos", "todas", "nada", "algo", "aqu\u00ed", "ah\u00ed", "all\u00ed", "este", "esta", "esto", "estos", "estas", "ese", "esa", "eso", "est\u00e1", "est\u00e1s", "est\u00e1n", "estoy", "eres", "somos", "tengo", "tienes", "tiene", "puede", "puedo", "hacer", "hace", "decir", "dice", "dijo", "cuando", "donde", "d\u00f3nde", "quien", "qui\u00e9n", "porque", "porqu\u00e9", "tambi\u00e9n", "siempre", "nunca", "ahora", "antes", "despu\u00e9s", "bueno", "buena", "buenos", "buenas", "bien", "mal", "hola", "ola", "gracias", "usted", "nosotros", "ellos", "ellas", "mis", "tus", "sus", "nuestro", "claro", "claramente", "verdad", "hermano", "amigo", "brochachon", "tradujiste", "traducir", "noche"],
        de:["und", "nicht", "ich", "ist", "auch", "aber", "wir", "das", "noch", "schon", "danke", "ein", "eine", "einen", "einem", "mit", "auf", "f\u00fcr", "von", "sich", "sie", "dem", "den", "des", "dass", "wenn", "oder", "nur", "wie", "kann", "sind", "haben", "wird", "wurde", "werden", "jetzt", "immer", "alles", "etwas", "nichts", "warum", "hall\u00f6chen", "guten", "bitte", "gerne", "heute", "morgen", "wirklich"],
        fr:["les", "des", "est", "pas", "avec", "pour", "dans", "plus", "mais", "sur", "sont", "cette", "tout", "tous", "toute", "faire", "fait", "comme", "\u00eatre", "avoir", "nous", "vous", "ils", "elles", "leur", "leurs", "m\u00eame", "aussi", "tr\u00e8s", "bien", "peut", "suis", "sais", "veux", "quand", "comment", "pourquoi", "bonjour", "salut", "merci", "oui", "alors", "donc", "rien", "quelque", "toujours", "jamais", "aujourd'hui", "c'est", "qu'il", "j'ai", "n'est"],
        it:["che", "non", "sono", "per", "una", "con", "del", "della", "dei", "degli", "delle", "nel", "nella", "sul", "sulla", "questo", "questa", "questi", "queste", "quello", "quella", "anche", "come", "pi\u00f9", "molto", "tutto", "tutti", "fare", "fatto", "essere", "avere", "abbiamo", "hanno", "pu\u00f2", "sono", "stato", "quando", "dove", "perch\u00e9", "ciao", "grazie", "prego", "buongiorno", "sempre", "mai", "adesso", "ancora", "allora", "per\u00f2"],
        pt:["n\u00e3o", "nao", "voc\u00ea", "voce", "voc\u00eas", "com", "para", "por", "uma", "dos", "das", "nos", "nas", "pelo", "pela", "isso", "isto", "aquilo", "esse", "essa", "este", "esta", "mais", "muito", "tudo", "todos", "todas", "como", "quando", "onde", "porque", "porqu\u00ea", "est\u00e1", "estou", "est\u00e3o", "tenho", "tem", "pode", "fazer", "feito", "dizer", "disse", "tamb\u00e9m", "sempre", "nunca", "agora", "ent\u00e3o", "mas", "bom", "boa", "ol\u00e1", "ola", "oi", "obrigado", "obrigada", "valeu", "gente", "cara"],
        nl:["een", "het", "van", "dat", "niet", "voor", "met", "zijn", "ook", "maar", "naar", "bij", "nog", "wel", "geen", "meer", "deze", "hebben", "heeft", "heb", "kan", "worden", "wordt", "wat", "hoe", "waarom", "wanneer", "alles", "iets", "niets", "altijd", "nooit", "goed", "heel", "echt", "bedankt", "dank", "alsjeblieft"],
        sv:["och", "att", "det", "som", "f\u00f6r", "p\u00e5", "med", "inte", "har", "den", "till", "fr\u00e5n", "n\u00e4r", "kan", "ska", "vill", "alla", "mycket", "bara", "eller", "men", "h\u00e4r", "d\u00e4r", "varf\u00f6r", "n\u00e5got", "inget", "alltid", "aldrig", "jag", "dig", "mig", "\u00e4r", "hej", "tack"],
        pl:["jest", "nie", "tak", "czy", "si\u0119", "dzi\u0119ki", "ale", "jak", "dla", "tego", "tylko", "jeszcze", "bardzo", "wszystko", "kiedy", "gdzie", "dlaczego", "mo\u017ce", "mam", "masz", "mamy", "by\u0107", "by\u0142", "by\u0142a", "b\u0119dzie", "cze\u015b\u0107", "dobrze", "prosz\u0119"],
        tr:["bir", "ve", "bu", "ne", "\u00e7ok", "te\u015fekk\u00fcrler", "i\u00e7in", "ile", "ama", "daha", "gibi", "var", "yok", "ben", "sen", "biz", "siz", "onlar", "olan", "olarak", "kadar", "sonra", "\u00f6nce", "\u015fimdi", "neden", "nas\u0131l", "nerede", "merhaba", "selam", "evet", "hay\u0131r", "iyi", "g\u00fczel"],
        id:["yang", "dan", "tidak", "ini", "itu", "aku", "kamu", "terima", "untuk", "dengan", "dari", "pada", "dalam", "bisa", "akan", "sudah", "belum", "lagi", "juga", "saja", "kalau", "karena", "tapi", "atau", "apa", "siapa", "dimana", "kapan", "kenapa", "bagaimana", "banyak", "semua", "sangat", "sekali", "kasih", "halo", "baik", "enggak", "gak", "udah", "banget"],
        ro:["este", "sunt", "pentru", "care", "dar", "mai", "foarte", "doar", "c\u00e2nd", "unde", "cum", "dac\u0103", "fost", "avea", "face", "spune", "bine", "mul\u021bumesc", "salut", "nimic", "totul"],
        cs:["jsem", "jsi", "jsou", "nen\u00ed", "ale", "jako", "pro", "kdy\u017e", "kde", "jak", "pro\u010d", "velmi", "v\u0161echno", "nic", "n\u011bco", "dobr\u00fd", "d\u00edky", "ahoj", "pros\u00edm"],
        hu:["hogy", "nem", "van", "egy", "meg", "csak", "m\u00e9g", "m\u00e1r", "mint", "vagy", "lesz", "volt", "nagyon", "minden", "semmi", "valami", "mikor", "hol", "mi\u00e9rt", "hogyan", "k\u00f6sz\u00f6n\u00f6m", "szia", "igen"],
        fi:["ett\u00e4", "ei", "ole", "oli", "mutta", "kun", "jos", "niin", "vain", "my\u00f6s", "kuin", "mit\u00e4", "miss\u00e4", "milloin", "miksi", "miten", "kaikki", "jotain", "hyv\u00e4", "kiitos", "hei", "moi"],
        vi:["c\u1ee7a", "v\u00e0", "l\u00e0", "c\u00f3", "kh\u00f4ng", "\u0111\u01b0\u1ee3c", "trong", "cho", "v\u1edbi", "n\u00e0y", "\u0111\u00f3", "nh\u1eefng", "m\u1ed9t", "c\u00e1c", "ng\u01b0\u1eddi", "nh\u01b0", "khi", "th\u00ec", "m\u00e0", "r\u1ea5t", "nhi\u1ec1u", "c\u1ea3m", "\u01a1n", "xin", "ch\u00e0o"]};
    // Per target language, worked out once: the letters it doesn't use, and every other language's everyday words that
    // aren't its own. translateLooksForeign runs for rows and on every message change in a chat, so it no longer builds a
    // RegExp and walks ~550 listed words for each message.
    // Don't translate (#124): languages you read, saved as sorted codes ("de,es"). Their messages are still sent once, since
    // only Google can tell a message's language, but they're shown as written unless you translate one from its menu. The
    // translation stays saved, so taking a language off the list shows its messages translated again with no new request.
    function translateSkipText(raw) {
        if (typeof raw !== "string" || raw.length > 600) return undefined;
        const codes = new Set();
        raw.split(",").forEach(part => { const code = part.trim(); if (TRANSLATE_LANGUAGES.includes(code)) codes.add(code); });
        return Array.from(codes).sort().join(",");
    }
    const translateSkipCache = {text:null, list:[], bases:new Set(), scripts:new Set(), latin:""};
    function translateSkipInfo() {
        const text = settings.translateSkip || "";
        if (translateSkipCache.text === text) return translateSkipCache;
        const list = text ? text.split(",") : [], bases = new Set(), scripts = new Set();
        let latin = "";
        list.forEach(code => {
            const base = languageBase(code);
            if (base !== "zh") bases.add(base);
            const script = TRANSLATE_SCRIPT_OF[base];
            if (script) scripts.add(script); else if (LATIN_LETTERS[base] !== undefined) latin += LATIN_LETTERS[base];
        });
        return Object.assign(translateSkipCache, {text, list, bases, scripts, latin});
    }
    // A language Google detected ("iw", "zh-TW"...) that you don't want translated. Both Chinese scripts can be picked apart.
    function translateSkipped(language) {
        if (!language || !settings.translateSkip) return false;
        const info = translateSkipInfo(), base = languageBase(language);
        if (base === "zh") return info.list.includes(/^zh[-_](TW|HK|MO|Hant)/i.test(language) ? "zh-TW" : "zh-CN") || language === "zh" && info.list.includes("zh-CN");
        return info.bases.has(base);
    }
    // The language you translate into is never translated anyway, so it isn't offered.
    function translateSameLanguage(code, target) {
        return code === target || languageBase(code) !== "zh" && languageBase(code) === languageBase(target);
    }
    // A message drawn lately that has a translation but is shown as written anyway: its language is one you don't
    // translate, or it's a word Google may have guessed wrong. Its menu offers Translate.
    function translateSkipsMessage(id) {
        const shown = translate.shown.get(id), entry = shown && shown.key && translate.cache.get(shown.key);
        return !!entry && entry.state === "done" && (translateSkipped(entry.language) || translateUnsure(entry));
    }
    const translateForeignPlans = new Map();
    function translateForeignPlan(base) {
        const skip = translateSkipInfo(), slot = base + "|" + skip.text;
        if (translateForeignPlans.has(slot)) return translateForeignPlans.get(slot);
        const own = LATIN_LETTERS[base] === undefined ? undefined : LATIN_LETTERS[base] + skip.latin;
        let plan = null;
        if (own !== undefined) {
            const ownWords = new Set(LATIN_WORDS[base] || []), foreign = new Set();
            for (const code in LATIN_WORDS) if (code !== base && skip.bases.has(code)) for (const word of LATIN_WORDS[code]) ownWords.add(word);
            for (const code in LATIN_WORDS) if (code !== base && !skip.bases.has(code)) for (const word of LATIN_WORDS[code]) if (!ownWords.has(word)) foreign.add(word);
            plan = {allowed:new RegExp("[^a-z'" + own + "]"), foreign};
        }
        if (translateForeignPlans.size >= 16) translateForeignPlans.clear();
        translateForeignPlans.set(slot, plan);
        return plan;
    }
    function translateLooksForeign(text) {
        if (typeof text !== "string" || text.length < 2) return false;
        const target = translateTarget(), base = languageBase(target), want = TRANSLATE_SCRIPT_OF[base] || null;
        if (/[\u00a1\u00bf]/.test(text) && base !== "es" && base !== "gl" && base !== "ca") return true;
        let found = null;
        for (let i = 0; i < TRANSLATE_SCRIPTS.length && !found; i++) if (TRANSLATE_SCRIPTS[i][1].test(text)) found = TRANSLATE_SCRIPTS[i][0];
        // Japanese is written with kanji too, so kanji alone never shows the bar to a Japanese reader.
        if (found === "hani" && base === "ja") return false;
        if (found) return found !== want && !translateSkipInfo().scripts.has(found);
        const words = text.toLowerCase().replace(/https?:\/\/\S+|<[^>]*>|:[\w~]+:/g, " ").match(/[a-z\u00c0-\u024f\u1e00-\u1eff']+/g);
        if (!words || !words.some(word => word.length > 2)) return false;
        // Latin text for someone reading a non-Latin language.
        if (want) return true;
        const plan = translateForeignPlan(base);
        if (!plan) return false;
        let marked = 0;
        for (const word of words) if (plan.allowed.test(word) && ++marked >= 1 && (marked >= 2 || words.length <= 6)) return true;
        // Everyday words of other languages, looked up per word of the message, not per word of every list.
        let other = marked, english = 0;
        const wordSet = new Set(words);
        wordSet.forEach(word => { if (plan.foreign.has(word)) other++; });
        if (other >= 2 || other >= 1 && words.length <= 6) return true;
        if (base === "en") {
            for (const word of LATIN_WORDS.en) if (wordSet.has(word)) english++;
            // Longer Latin sentence with zero common English words and typical Romance/Germanic morphology.
            if (!english && words.length >= 3 && words.some(w => /(?:mente|ci\u00f3n|si\u00f3n|ando|iendo|aste|iste|aron|ieron|ch\u00f6n|ung|keit|heit|lich|isch|aux|eux|oir|aient|zione|ggi|nho|lho|zinho|\u00e3o|\u00f5es)$/.test(w))) return true;
        }
        return false;
    }
    // A row in "Only when you ask" that the bar could translate: remembered per chat, and the bar shows from then on.
    function translateNoticeForeign(channelId, text) {
        if (!channelId || translate.foreign.get(channelId) === true || settings.translateAsk === "menu" || !translateLooksForeign(text)) return;
        if (translate.foreign.size >= TRANSLATE_FOREIGN) translate.foreign.delete(translate.foreign.keys().next().value);
        translate.foreign.set(channelId, true);
        // Rows are generated while Discord renders the list; the bar updates right after, never during it.
        later(() => notify("translate"), 0);
    }
    function translateWanted(id, channelId) {
        const choice = translate.choice.get(id);
        return choice === undefined ? translateDefault(channelId) : choice;
    }
    // The translate bar: translate a whole chat, or show it as written again. Every row on screen from it is redrawn.
    // Discord replaces a chat's message collection whenever anything in it changes, so a scan of the same collection, for the
    // same language and account, gives the same answer. The bar asks on every render and on every message store change (from
    // any chat), so only a collection it hasn't seen is walked. force: a full walk anyway.
    const translateScans = new Map();
    function translateScanChannel(channelId, force) {
        if (!channelId || !msgStore || typeof msgStore.getMessages !== "function") return false;
        let msgs;
        try { msgs = msgStore.getMessages(channelId); } catch (_) { return false; }
        const me = currentUser(), myId = me && me.id, target = translateTarget(), last = translateScans.get(channelId);
        if (!force && last && last.msgs === msgs && last.target === target && last.myId === myId) return last.result;
        const list = msgs && (Array.isArray(msgs._array) ? msgs._array : typeof msgs.toArray === "function" ? msgs.toArray() : null);
        if (!Array.isArray(list) || !list.length) return false;
        let foundForeign = false;
        for (let i = list.length - 1; i >= 0; i--) {
            const msg = list[i];
            if (!msg || !msg.id) continue;
            const contentSource = translateContentSource(msg);
            const text = contentSource && contentSource.content;
            if (typeof text !== "string" || !text) continue;
            translateSeen(msg, channelId, msg.id, null);
            const authorId = (msg.author && msg.author.id) || msg.authorId || msg.author_id;
            if (!foundForeign && (!myId || authorId !== myId) && translateLooksForeign(text)) foundForeign = true;
        }
        if (foundForeign && translate.foreign.get(channelId) !== true) {
            if (translate.foreign.size >= TRANSLATE_FOREIGN) translate.foreign.delete(translate.foreign.keys().next().value);
            translate.foreign.set(channelId, true);
        }
        if (!last && translateScans.size >= TRANSLATE_FOREIGN) translateScans.delete(translateScans.keys().next().value);
        translateScans.set(channelId, {msgs, target, myId, result:foundForeign});
        return foundForeign;
    }
    function translateChannel(channelId, on) {
        if (!channelId || translate.channels.has(channelId) === !!on) return;
        if (on) {
            if (translate.channels.size >= TRANSLATE_CHANNELS) translate.channels.delete(translate.channels.values().next().value);
            translate.channels.add(channelId);
        } else translate.channels.delete(channelId);
        translateScanChannel(channelId, true);
        notify("translate");
        const ids = new Set();
        translate.shown.forEach((entry, id) => { if (entry.channelId === channelId) ids.add(id); });
        translateRedraw(ids);
    }
    function translateInit(dispatcher) {
        if (translate.dispatcher || !dispatcher || typeof dispatcher.dispatch !== "function") return;
        translate.dispatcher = dispatcher;
        if (typeof dispatcher.subscribe === "function") dispatcher.subscribe("LOGOUT", () => {
            translate.generation++; translate.cache.clear(); translate.queue.length = 0; translate.shown.clear(); translate.choice.clear(); translate.asked.clear(); translate.channels.clear(); translate.foreign.clear(); translateScans.clear();
            // Another account's messages must never be shown from this one's translations.
            if (files) Promise.resolve().then(() => files.writeFile("documents", TRANSLATE_FILE, "{\"version\":1,\"entries\":[]}", "utf8")).catch(() => {});
        });
    }
    // Saved translations: only finished ones, newest last, read once when Discord opens. A damaged file is ignored.
    function translateRestore() {
        if (translate.restored || translate.restoring || !files || !features.translate) return;
        let constants;
        try { constants = typeof files.getConstants === "function" ? files.getConstants() : files; } catch (_) { constants = null; }
        const directory = constants && constants.DocumentsDirPath;
        if (typeof directory !== "string") { translate.restored = true; return; }
        const path = directory.replace(/\/$/, "") + "/" + TRANSLATE_FILE, generation = translate.generation;
        translate.restoring = true;
        Promise.resolve().then(() => files.fileExists(path)).then(exists => exists ? files.readFile(path, "utf8") : null).then(text => {
            if (!text || text.length > TRANSLATE_SAVED_BYTES || generation !== translate.generation) return;
            const saved = safeJsonParse(text, null);
            if (!saved || saved.version !== 1 || !Array.isArray(saved.entries)) return;
            let restored = 0, dropped = 0;
            // Messages you translated, or kept original, from the hold menu. A choice made since Discord opened wins.
            if (Array.isArray(saved.choices)) saved.choices.slice(-TRANSLATE_CHOICES).forEach(item => {
                if (Array.isArray(item) && item.length === 2 && typeof item[0] === "string" && /^\d{1,20}$/.test(item[0]) && typeof item[1] === "boolean" &&
                    !translate.choice.has(item[0])) { translate.choice.set(item[0], item[1]); restored++; }
            });
            saved.entries.slice(-TRANSLATE_SAVED).forEach(item => {
                if (!Array.isArray(item) || item.length !== 4 || !item.every(part => typeof part === "string")) return;
                const [target, text, translated, language] = item, key = translateKey(target, text), known = translate.cache.get(key);
                // Earlier versions saved blank answers and English given back unchanged as translations: they're asked for again.
                if (translateVerdict(text, translated, language, target) !== "done") { dropped++; return; }
                if (known && known.state !== "queued") return;
                if (known) { known.state = "done"; known.translated = translated; known.language = language; known.layout = null; known.ids.clear(); known.restored = true; restored++; return; }
                translateRemember(key, {state:"done", text, target, translated, language, layout:null, ids:new Set(), restored:true});
                restored++;
            });
            if (restored) translateChanged();
            if (dropped) translatePersist();
        }).catch(() => {}).then(() => { translate.restoring = false; translate.restored = true; if (enabled("translate")) translateSchedule(0); });
    }
    function translatePersist() {
        if (!files || translate.saveTimer !== undefined) return;
        translate.saveTimer = later(() => {
            translate.saveTimer = undefined;
            if (translate.saving) { translatePersist(); return; }
            const entries = [];
            translate.cache.forEach(entry => { if (entry.state === "done" && typeof entry.translated === "string") entries.push([entry.target, entry.text, entry.translated, entry.language || ""]); });
            const choices = Array.from(translate.choice.entries());
            const extra = entries => Object.assign({version:1, entries}, choices.length ? {choices} : null);
            let text = JSON.stringify(extra(entries.slice(-TRANSLATE_SAVED)));
            // Too big to read back: keep the newest half instead.
            if (text.length > TRANSLATE_SAVED_BYTES) text = JSON.stringify(extra(entries.slice(-Math.floor(TRANSLATE_SAVED / 2))));
            translate.saving = true;
            Promise.resolve().then(() => files.writeFile("documents", TRANSLATE_FILE, text, "utf8")).catch(() => {}).then(() => { translate.saving = false; });
        }, 3000, false);
    }
    // Discord's language (Settings -> Language) or the phone's, as a Google language code.
    function localeCode(kind) {
        let value = null;
        try { value = localeStore && (kind === "phone" ? localeStore.systemLocale : localeStore.locale); } catch (_) { void _; }
        if (typeof value !== "string" || !/^[A-Za-z]{2,3}([-_][A-Za-z0-9]{2,8})*$/.test(value)) value = kind === "phone" ? localeCode("discord") : "en-US";
        return value.replace("_", "-");
    }
    function translateTarget() {
        // Another language (#79): already a Google code, whatever Discord's or the phone's language is.
        if (settings.translateTarget === "custom" && TRANSLATE_LANGUAGES.includes(settings.translateLanguage)) return settings.translateLanguage;
        const mode = settings.translateTarget === "phone" ? "phone" : "discord";
        let raw = null;
        try { raw = localeStore && (mode === "phone" ? localeStore.systemLocale || localeStore.locale : localeStore.locale); } catch (_) { void _; }
        if (mode === translate.targetMode && raw === translate.targetRaw && translate.targetCode) return translate.targetCode;
        const locale = localeCode(mode);
        const parts = locale.split("-"), base = parts[0].toLowerCase();
        const out = base === "zh" ? (/^(TW|HK|MO|Hant)$/i.test(parts[1] || "") ? "zh-TW" : "zh-CN") : (base === "nb" || base === "nn") ? "no" : base;
        translate.targetMode = mode;
        translate.targetRaw = raw;
        translate.targetCode = out;
        return out;
    }
    // "iw" and "zh-CN" from Google, "he" and "zh-TW" from Discord: the same language either way.
    function languageBase(code) {
        const base = String(code || "").split("-")[0].toLowerCase();
        return ({iw:"he", jw:"jv", nb:"no", nn:"no", tl:"fil"})[base] || base;
    }
    // Language names in the language Bettercord is shown in.
    const languageNames = new Map();
    // The language Translate messages writes in, by name: Discord's, the phone's or the one you picked (#79).
    function translateTargetName() {
        return settings.translateTarget === "custom" ? translateLanguageName(translateTarget()) : languageName(localeCode(settings.translateTarget === "phone" ? "phone" : "discord"));
    }
    // Both Chinese scripts can be picked, so they need names that tell them apart.
    function translateLanguageName(code) {
        return code === "zh-CN" ? tr("Chinese (Simplified)") : code === "zh-TW" ? tr("Chinese (Traditional)") : languageName(code);
    }
    function languageName(code) {
        // The language actually shown: English until the chosen one has loaded, so a line never mixes two.
        const chosen = uiLanguage(), pack = i18n.packs.get(chosen);
        const base = languageBase(code), ui = chosen === "en" || pack && pack !== EMPTY_PACK ? chosen : "en";
        if (!languageNames.has(ui)) {
            let names = null;
            try { if (global.Intl && typeof global.Intl.DisplayNames === "function") names = new global.Intl.DisplayNames([ui, "en"], {type:"language"}); } catch (_) { void _; }
            languageNames.set(ui, names);
        }
        const names = languageNames.get(ui);
        try { const name = names && names.of(code); if (typeof name === "string" && name && name !== code) return name; } catch (_) { void _; }
        return tr(LANGUAGE_NAMES[base] || "another language");
    }
    const ESCAPE_TRANSLATE_RE = /[&<>]/;
    function escapeTranslate(text) { return ESCAPE_TRANSLATE_RE.test(text) ? text.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;") : text; }
    // The row's content as text to translate: plain text stays text, formatting becomes <g i=N>...</g> around
    // the words it covers, and everything that must not change (mentions, emojis, code...) becomes <a i=N/>.
    // Worked out once per content array: rows are generated again for every change in the chat.
    function translateLayout(content) {
        let layout = translate.layouts.get(content);
        if (layout !== undefined) return layout;
        const nodes = [];
        let letters = 0, lines = false, failed = false;
        function walk(list, depth) {
            let out = "";
            if (depth > 8) { failed = true; return out; }
            for (let i = 0; i < list.length; i++) {
                const node = list[i];
                if (!node || typeof node !== "object") continue;
                const type = node.type;
                if (type === "text" && typeof node.content === "string") {
                    // A zero-width space is how a message is redrawn: never let it make a new translation.
                    const raw = node.content;
                    const text = raw.indexOf("\u200b") >= 0 ? raw.replace(/\u200b/g, "") : raw;
                    if (letters < 3) {
                        TRANSLATE_LETTER.lastIndex = 0;
                        while (letters < 3 && TRANSLATE_LETTER.exec(text)) letters++;
                    }
                    out += escapeTranslate(text);
                } else if (type === "br" || type === "newline") { lines = true; out += "\n"; }
                else if (TRANSLATE_GROUPS.has(type) && Array.isArray(node.content)) {
                    const index = nodes.push(node) - 1;
                    out += "<g i=" + index + ">" + walk(node.content, depth + 1) + "</g>";
                } else { const index = nodes.push(node) - 1; out += "<a i=" + index + "/>"; }
            }
            return out;
        }
        const text = Array.isArray(content) ? walk(content, 0) : "";
        // Nothing to translate: emojis, links, code or a word or two of letters ("ok", "xd").
        layout = failed || letters < 3 || text.length > TRANSLATE_MAX_TEXT ? null : {text, nodes, lines};
        translate.layouts.set(content, layout);
        return layout;
    }
    const UNESCAPE_TRANSLATE_RE = /&#39;|&#x27;|&quot;/;
    function unescapeTranslate(text) { return UNESCAPE_TRANSLATE_RE.test(text) ? text.replace(/&#39;|&#x27;/g, "'").replace(/&quot;/g, "\"") : text; }
    // The translation back as Discord's own nodes. Every tag must come back exactly once and nested the same way,
    // or the original is shown: a mention can never be lost, doubled or turned into text.
    const TRANSLATE_TAG = /<a\s+i\s*=\s*"?(\d+)"?\s*\/>|<g\s+i\s*=\s*"?(\d+)"?\s*>|<\/g\s*>/g;
    const TRANSLATE_TAG_ANY = /<a\s+i\s*=\s*"?\d+"?\s*\/>|<g\s+i\s*=\s*"?\d+"?\s*>|<\/g\s*>/g;
    const TRANSLATE_HAS_LETTER = new RegExp(TRANSLATE_LETTER.source);
    function translateNodes(translated, layout) {
        const used = new Set(), root = [], stack = [{children:root, index:-1}];
        const text = value => {
            if (!value) return;
            const children = stack[stack.length - 1].children;
            if (!layout.lines) { children.push({type:"text", content:value}); return; }
            value.split("\n").forEach((part, i) => { if (i) children.push({type:"br"}); if (part) children.push({type:"text", content:part}); });
        };
        TRANSLATE_TAG.lastIndex = 0;
        let last = 0, match;
        while ((match = TRANSLATE_TAG.exec(translated))) {
            text(unescapeTranslate(translated.slice(last, match.index)));
            last = TRANSLATE_TAG.lastIndex;
            if (match[1] !== undefined || match[2] !== undefined) {
                const index = Number(match[1] !== undefined ? match[1] : match[2]), node = layout.nodes[index];
                const group = match[2] !== undefined;
                // A tag must come back as what it was sent as: <g> for formatting around words, <a/> for the rest.
                if (!node || used.has(index) || group !== (TRANSLATE_GROUPS.has(node.type) && Array.isArray(node.content))) return null;
                used.add(index);
                if (group) stack.push({children:[], index});
                else stack[stack.length - 1].children.push(node);
            } else {
                if (stack.length < 2) return null;
                const done = stack.pop();
                stack[stack.length - 1].children.push(Object.assign({}, layout.nodes[done.index], {content:done.children}));
            }
        }
        text(unescapeTranslate(translated.slice(last)));
        if (stack.length !== 1 || used.size !== layout.nodes.length) return null;
        return root;
    }
    function translateKey(target, text) { return target + "\u0000" + text; }
    function translateRemember(key, entry) {
        if (translate.cache.has(key)) translate.cache.delete(key);
        else if (translate.cache.size >= TRANSLATE_CACHE) translate.cache.delete(translate.cache.keys().next().value);
        translate.cache.set(key, entry);
    }
    function translateContentSource(message) {
        if (!message || typeof message !== "object") return null;
        if (typeof message.getContentMessage === "function") try { const inner = message.getContentMessage(); if (inner && typeof inner === "object") return inner; } catch (_) { void _; }
        const snapshots = message.messageSnapshots || message.message_snapshots;
        if (Array.isArray(snapshots) && snapshots[0] && snapshots[0].message && typeof snapshots[0].message === "object") return snapshots[0].message;
        return message;
    }
    // MessageRowGenerator hook: a translated message's content, note and (if asked) original, or the message as it is.
    // Translations are kept by text, but drawn per message: "hi @A" and "hi @B" share one translation, not one mention.
    function translateRow(message, source, channelId, id) {
        const contentSource = translateContentSource(source);
        if (!message || !Array.isArray(message.content) || !contentSource || typeof contentSource.content !== "string" || !channelId || !id) return message;
        // Not wanted (most rows in "Only when you ask") needs no user lookup (1.44x).
        const choice = translate.choice.get(id);
        if (choice === false || choice === undefined && settings.translateMode === "manual" && !translateChatOn(channelId)) {
            translateSeen(source, channelId, id, null);
            // Your own messages never count: you wrote them in a language you read.
            if (choice === undefined && translate.foreign.get(channelId) !== true) {
                const author = source && source.author && source.author.id || message.authorId, me = currentUser();
                if (!me || author !== me.id) translateNoticeForeign(channelId, contentSource.content);
            }
            return message;
        }
        // Your own messages are already in a language you read, unless you ask for one from the hold menu.
        if (choice !== true) {
            const author = source && source.author && source.author.id || message.authorId, me = currentUser();
            if (me && author === me.id) { translateSeen(source, channelId, id, null); return message; }
        }
        const layout = translateLayout(message.content);
        if (!layout) { translateSeen(source, channelId, id, null); translateNothing(id); return message; }
        const target = translateTarget(), key = translateKey(target, layout.text);
        translateSeen(source, channelId, id, key);
        let entry = translate.cache.get(key);
        if (!entry) {
            entry = {state:"queued", text:layout.text, layout, target, ids:new Set()};
            translateRemember(key, entry);
            // Newest first: the message that just arrived, or the bottom of a chat you opened, is what you're reading.
            translate.queue.unshift(key);
            translateSchedule(60);
        }
        if (entry.state === "queued" || entry.state === "sending") { entry.ids.add(id); return message; }
        // Only "same" means it's already in your language; a translation that broke a mention or emoji just isn't shown.
        if (entry.state !== "done") { if (entry.state === "same") translateNothing(id); else translate.asked.delete(id); return message; }
        translate.asked.delete(id);
        // Don't translate (#124): a language you read stays as written, unless you translated this one from its menu.
        // So does a word Google may have guessed wrong (translateUnsure).
        if (choice !== true && (translateSkipped(entry.language) || translateUnsure(entry))) return message;
        if (layout.view === undefined || layout.viewOf !== entry || layout.viewVersion !== translate.version) {
            layout.viewOf = entry; layout.viewVersion = translate.version;
            layout.view = translateView(entry, layout, message.content);
        }
        return layout.view ? cloneRecord(message, {content:layout.view}) : message;
    }
    // A message you asked to translate from the hold menu that has nothing to translate says so, once.
    function translateNothing(id) {
        if (!translate.asked.delete(id)) return;
        later(() => reviewToast(reviewUI(), "This message is already in your language", bcIcon(9628,"LanguageIcon")), 0);
    }
    // The message a reply quotes, above the reply. It was always shown as written, even when that message was
    // shown translated in chat (#51). It now gets the same translation, without the note or the original, since
    // the preview is one short line. Translations are kept by text, so this never costs a second request.
    function translateReply(message, source, channelId, id) {
        const quoted = message.referencedMessage && message.referencedMessage.message;
        if (!quoted || !Array.isArray(quoted.content) || !channelId || !id) return message;
        const reference = source && (source.messageReference || source.message_reference);
        const quotedId = quoted.id || reference && (reference.message_id || reference.messageId);
        // Known as the reply's row, so the reply is redrawn once its quote is translated or toggled.
        if (source) translateSeen(source, channelId, id, null, null, quotedId);
        // The same order as translateRow: the choice first, the current user only when it can matter.
        if (!quotedId) return message;
        const choice = translate.choice.get(quotedId);
        if (choice === false || choice === undefined && settings.translateMode === "manual" && !translateChatOn(channelId)) return message;
        if (choice !== true) { const me = currentUser(); if (me && quoted.authorId === me.id) return message; }
        const layout = translateLayout(quoted.content);
        if (!layout) return message;
        const target = translateTarget(), key = translateKey(target, layout.text);
        if (source) translateSeen(source, channelId, id, null, key, quotedId);
        let entry = translate.cache.get(key);
        if (!entry) {
            entry = {state:"queued", text:layout.text, layout, target, ids:new Set()};
            translateRemember(key, entry);
            translate.queue.unshift(key);
            translateSchedule(60);
        }
        if (entry.state === "queued" || entry.state === "sending") { entry.ids.add(id); return message; }
        if (entry.state !== "done" || translate.choice.get(quotedId) !== true && (translateSkipped(entry.language) || translateUnsure(entry))) return message;
        if (layout.preview === undefined || layout.previewOf !== entry) { layout.previewOf = entry; layout.preview = translateNodes(entry.translated, layout); }
        if (!layout.preview || !layout.preview.length) return message;
        return cloneRecord(message, {referencedMessage:cloneRecord(message.referencedMessage,
            {message:cloneRecord(quoted, {content:layout.preview})})});
    }
    // Hold a message: "Translate" or "Show original", for just that message.
    function translateToggle(message) {
        const id = message && message.id;
        if (!id || !enabled("translate")) return;
        const wanted = !translateShownFor(message), channelId = message.channel_id || message.channelId;
        translate.choice.delete(id);
        // Back to what the mode (or the chat's translate bar) does anyway, and not your own message: nothing to remember.
        const mine = currentUser() && message.author && message.author.id === currentUser().id;
        if (wanted !== translateDefault(channelId) || mine || wanted && translateSkipsMessage(id)) {
            if (translate.choice.size >= TRANSLATE_CHOICES) translate.choice.delete(translate.choice.keys().next().value);
            translate.choice.set(id, wanted);
        }
        if (wanted) translate.asked.add(id); else translate.asked.delete(id);
        translatePersist();
        if (channelId) translateSeen(message, channelId, id, null);
        // Every row showing this message or quoting it.
        const ids = new Set([id]);
        translate.shown.forEach((entry, shownId) => { if (entry.quotes === id) ids.add(shownId); });
        translateRedraw(ids);
    }
    // Whether this message is (or will be) shown translated: your own only when you asked.
    function translateShownFor(message) {
        const mine = currentUser() && message.author && message.author.id === currentUser().id;
        if (mine) return translate.choice.get(message.id) === true;
        const choice = translate.choice.get(message.id);
        if (choice === undefined && translateSkipsMessage(message.id)) return false;
        return translateWanted(message.id, message.channel_id || message.channelId);
    }
    // LongPressMessageActionSheet (9978): one more row, after Discord's own, styled like them.
    function translateSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        const contentSource = translateContentSource(message);
        if (!enabled("translate") || !React || !tree || !message || !message.id || !contentSource || typeof contentSource.content !== "string" || !contentSource.content.trim()) return tree;
        const shownNow = translateShownFor(message);
        // "Top bar" only: the menu is for showing one message's original in a chat you translated, not for asking.
        if (settings.translateMode === "manual" && settings.translateAsk === "bar" && !shownNow && !translateChatOn(message.channel_id || message.channelId)) return tree;
        const label = shownNow ? tr("Show original") : tr("Translate");
        let added = false;
        const Icon = bcIcon(9628, "LanguageIcon");
        return cloneTree(tree, function (node, nodeProps) {
            if (added || !Array.isArray(nodeProps.children)) return nodeProps;
            const rows = nodeProps.children.filter(child => child && child.props && typeof child.props.label === "string" && typeof child.props.onPress === "function");
            if (!rows.length || nodeProps.children.some(child => child && child.key === "bettercord-translate")) return nodeProps;
            added = true;
            const template = rows[rows.length - 1], icon = template.props.icon;
            const row = React.cloneElement(template, {key:"bettercord-translate", label, arrow:false, variant:undefined, disabled:false,
                icon:icon && icon.props && "IconComponent" in icon.props ? React.cloneElement(icon, {IconComponent:Icon}) : icon,
                onPress:function () {
                    const sheets = reviewUI().sheets;
                    try { if (sheets && typeof sheets.hideActionSheet === "function") sheets.hideActionSheet("MessageLongPressActionSheet"); } catch (_) { void _; }
                    if (typeof props.onClose === "function") try { props.onClose(); } catch (_) { void _; }
                    translateToggle(message);
                }});
            const index = nodeProps.children.indexOf(template) + 1;
            return cloneRecord(nodeProps, {children:nodeProps.children.slice(0, index).concat([row], nodeProps.children.slice(index))});
        }, 0, () => added);
    }
    // Messages drawn lately, so switching on or changing an option can redraw them. Never while a redraw has
    // its zero-width space in, or that space would be put back for good.
    function translateSeen(source, channelId, id, key, quoteKey, quotedId) {
        if (!source || !channelId || !id || translate.refreshing.size && translate.refreshing.has(id)) return;
        const existing = translate.shown.get(id);
        const reference = source.messageReference || source.message_reference;
        const nextQuotes = quotedId || (reference ? reference.message_id || reference.messageId : existing && existing.quotes) || null;
        if (existing && existing.source === source && existing.channelId === channelId &&
            (!key || existing.key === key) && (!quoteKey || existing.quoteKey === quoteKey) && existing.quotes === nextQuotes) return;
        let raw = source.content;
        const hasRaw = typeof raw === "string" && raw.length > 0;
        // A forward has no text of its own: what's translated is the forwarded message inside it.
        let forward = false;
        if (!hasRaw) {
            raw = "";
            const contentSource = translateContentSource(source);
            forward = !!(contentSource && contentSource !== source && typeof contentSource.content === "string" && contentSource.content);
            if (!forward) return;
        }
        let entry = existing;
        if (entry) translate.shown.delete(id);
        else if (translate.shown.size >= 300) translate.shown.delete(translate.shown.keys().next().value);
        if (!entry) entry = {channelId, id, source, raw, forward, key:key || null, quoteKey:quoteKey || null, quotes:nextQuotes};
        else {
            entry.source = source; entry.raw = raw; entry.forward = forward;
            if (key) entry.key = key;
            if (quoteKey) entry.quoteKey = quoteKey;
            entry.quotes = nextQuotes;
        }
        translate.shown.set(id, entry);
    }
    function translateView(entry, layout, original) {
        let view = translateNodes(entry.translated, layout);
        // Never a message with only the note under it.
        if (!view || !view.length) return null;
        if (settings.translateNote || settings.translateOriginal) view = view.concat([{type:"br"}, {type:"subtext", content:[{type:"text",
            content:tr(settings.translateOriginal ? "Translated from {language}. Original:" : "Translated from {language}", {language:languageName(entry.language)})}]}]);
        // A quote can't hold a quote or a code block, so those originals just follow on the next line.
        if (settings.translateOriginal) view = view.concat(layout.nodes.some(node => node.type === "blockQuote" || node.type === "codeBlock") ?
            [{type:"br"}].concat(original) : [{type:"blockQuote", content:original}]);
        return view;
    }
    function translateSchedule(ms) {
        if (translate.timer !== undefined || translate.active >= TRANSLATE_PARALLEL || !translate.queue.length) return;
        // The first request waits for the saved translations, so nothing on screen is asked for twice.
        if (!translate.restored) { if (!files) translate.restored = true; else { translateRestore(); if (!translate.restored) return; } }
        const wait = Math.max(ms, translate.pausedUntil - Date.now());
        translate.timer = later(() => { translate.timer = undefined; translateNext(); }, wait, false);
    }
    // Drops what is no longer worth asking for: switched off, target changed, or long gone from the cache.
    function translateBatch() {
        const keys = [], target = translateTarget();
        let chars = 0;
        // After a batch failed more than once, try smaller ones: one bad text can't keep the rest waiting.
        const most = translate.failures > 1 ? Math.max(1, TRANSLATE_BATCH >> Math.min(5, translate.failures - 1)) : TRANSLATE_BATCH;
        while (translate.queue.length && keys.length < most) {
            const key = translate.queue[0], entry = translate.cache.get(key);
            if (!entry || entry.state !== "queued" || entry.target !== target) { translate.queue.shift(); if (entry && entry.state === "queued") translate.cache.delete(key); continue; }
            const size = encodeURIComponent(entry.text).length;
            if (keys.length && chars + size > TRANSLATE_BATCH_CHARS) break;
            translate.queue.shift(); keys.push(key); chars += size;
        }
        return {keys, target};
    }
    async function translateRequest(texts, target, host) {
        if (typeof global.fetch !== "function") throw new Error("networking is unavailable");
        const controller = typeof global.AbortController === "function" ? new global.AbortController() : null;
        let timer;
        const body = texts.map(text => "q=" + encodeURIComponent(text)).join("&");
        const url = TRANSLATE_HOSTS[(host === undefined ? translate.host : host) % TRANSLATE_HOSTS.length] + TRANSLATE_PATH + encodeURIComponent(target);
        const task = Promise.resolve().then(async () => {
            const response = await global.fetch(url, Object.assign({method:"POST", credentials:"omit",
                headers:{accept:"application/json", "content-type":"application/x-www-form-urlencoded;charset=UTF-8"}, body},
                controller ? {signal:controller.signal} : {}));
            if (!response.ok) { const error = new Error("HTTP " + response.status); error.status = response.status; throw error; }
            const result = await response.json();
            if (!Array.isArray(result)) throw new Error("unreadable answer");
            // One text comes back as [text, language] in an array of one; several as one pair each. A lone flat pair is
            // read as one text too. Any other count is never matched up by position: a text Google left out would hand
            // every message after it the next one's translation, so the batch is asked for again, in smaller parts.
            const items = texts.length === 1 && result.length === 2 && typeof result[0] === "string" && typeof result[1] === "string" ? [result] : result;
            if (items.length !== texts.length) { if (texts.length === 1) return [null]; throw new Error("unreadable answer"); }
            return items.map(translateAnswer);
        });
        const timeout = new Promise((resolve, reject) => {
            if (global.setTimeout) timer = global.setTimeout(() => { reject(new Error("no answer")); if (controller) controller.abort(); }, TRANSLATE_TIMEOUT_MS);
        });
        try { return await Promise.race([task, timeout]); }
        finally { if (timer !== undefined && global.clearTimeout) global.clearTimeout(timer); }
    }
    // One text of Google's answer: {text, language}, or null when it holds no text at all. A missing translation used
    // to be read as "", which showed a blank message with only "Translated from another language" under it.
    function translateAnswer(item) {
        for (let depth = 0; Array.isArray(item) && Array.isArray(item[0]) && depth < 3; depth++) item = item[0];
        if (typeof item === "string") return {text:item, language:""};
        if (!Array.isArray(item) || typeof item[0] !== "string") return null;
        const language = typeof item[1] === "string" && /^[A-Za-z]{2,3}([-_][A-Za-z0-9]{2,8})?$/.test(item[1]) ? item[1] : "";
        return {text:item[0], language};
    }
    // What a translation is worth showing as: "done", "same" (already in your language, or given back as it was) or
    // "failed" (nothing readable came back). Google often hands short English back unchanged but "detected" as another
    // language ("Ppt" from Malay), or with only its case or spacing changed: those are the same message, never a translation.
    function translateVerdict(text, translated, language, target) {
        if (typeof translated !== "string") return "failed";
        if (translated === text || language && languageBase(language) === languageBase(target)) return "same";
        // An empty answer, or one with no letters left, would draw the message blank.
        if (!TRANSLATE_HAS_LETTER.test(translated.replace(TRANSLATE_TAG_ANY, ""))) return "failed";
        return translateFold(translated) === translateFold(text) ? "same" : "done";
    }
    // A text with tags, case, spacing, punctuation and stretched letters ("sameee") taken out, to compare two of them.
    function translateFold(text) {
        return unescapeTranslate(text.replace(TRANSLATE_TAG_ANY, " ")).replace(/&lt;/g, "<").replace(/&gt;/g, ">").replace(/&amp;/g, "&").toLowerCase()
            .replace(/[\s!-\/:-@\[-`{-~\u00a1\u00bf\u2018-\u201f\u2026\u3001\u3002\uff01\uff0c\uff1f]+/g, "").replace(/(.)\1+/g, "$1");
    }
    // A one-word Latin message that the phone doesn't see as another language (#82's check): Google's guess for those is
    // often wrong ("copium" from Latin, "bruh" from Indonesian), so it stays as written unless you translate it from its
    // menu. Words the check knows ("hola", "obrigado"), longer messages and other scripts still translate.
    function translateUnsure(entry) {
        const slot = entry.target + "|" + (settings.translateSkip || "");
        if (entry.unsureFor === slot) return entry.unsure;
        let unsure = false;
        if (typeof entry.text === "string" && LATIN_LETTERS[languageBase(entry.target)] !== undefined) {
            const plain = unescapeTranslate(entry.text.replace(TRANSLATE_TAG_ANY, " ")).replace(/&lt;/g, "<").replace(/&gt;/g, ">").replace(/&amp;/g, "&");
            if (!TRANSLATE_SCRIPTS.some(script => script[1].test(plain))) {
                const words = plain.toLowerCase().replace(/https?:\/\/\S+|:[\w~]+:/g, " ").match(/[a-z\u00c0-\u024f\u1e00-\u1eff']+/g) || [];
                unsure = words.length <= 1 && !translateLooksForeign(plain);
            }
        }
        entry.unsureFor = slot; entry.unsure = unsure;
        return unsure;
    }
    function translateNext() {
        if (!enabled("translate")) return;
        // translateSchedule's timer already waited out any pause.
        while (translate.active < TRANSLATE_PARALLEL && translate.queue.length) {
            const {keys, target} = translateBatch();
            if (!keys.length) break;
            translateSend(keys, target);
        }
        if (translate.queue.length) translateSchedule(0);
    }
    function translateSend(keys, target) {
        const generation = translate.generation, host = translate.host;
        translate.active++;
        keys.forEach(key => { translate.cache.get(key).state = "sending"; });
        translateRequest(keys.map(key => translate.cache.get(key).text), target, host).then(results => {
            if (generation !== translate.generation) return;
            translate.failures = 0; translate.error = "";
            const redraw = new Set();
            keys.forEach((key, i) => {
                const entry = translate.cache.get(key), result = results[i];
                if (!entry) return;
                const ids = entry.ids; entry.ids = new Set();
                // Missing from the answer: asked for again once, then given up on until Discord restarts.
                if (!result && (entry.tries = (entry.tries || 0) + 1) < 2) { entry.state = "queued"; entry.ids = ids; translate.queue.push(key); return; }
                const verdict = result ? translateVerdict(entry.text, result.text, result.language, target) : "failed";
                // Already in your language, or given back unchanged: nothing to show, and it's never asked for again.
                // The row isn't redrawn, so a message you asked for from the hold menu says so now instead of never.
                if (verdict === "same") { entry.state = "same"; entry.layout = null; ids.forEach(translateNothing); return; }
                // Nothing readable, or a translation that lost, doubled or moved a mention or emoji out of its formatting, is never shown.
                if (verdict !== "done" || !translateNodes(result.text, entry.layout)) { entry.state = "failed"; entry.layout = null; ids.forEach(id => translate.asked.delete(id)); return; }
                entry.translated = result.text; entry.language = result.language; entry.state = "done"; entry.layout = null; translate.translated++;
                // Only rows that change are redrawn: one in your language looks the same as before.
                ids.forEach(id => redraw.add(id));
            });
            translateRedraw(redraw);
            translatePersist();
        }, error => {
            if (generation !== translate.generation) return;
            // Back in front, in the same order, and on the other Google server next time.
            keys.slice().reverse().forEach(key => { const entry = translate.cache.get(key); if (entry) { entry.state = "queued"; translate.queue.unshift(key); } });
            translate.failures++;
            if (translate.host === host) translate.host++;
            // Asked to slow down: wait 15 s, longer each time, up to 10 minutes. A timeout or a dropped connection
            // is usually the network: the other server is tried in a moment, and only after a few in a row does it wait.
            const limited = error && error.status === 429;
            const wait = limited ? Math.min(600000, 15000 * Math.pow(2, Math.min(6, translate.failures - 1))) :
                translate.failures < 3 ? 500 * translate.failures : Math.min(120000, 5000 * Math.pow(2, Math.min(5, translate.failures - 3)));
            translate.pausedUntil = Math.max(translate.pausedUntil, Date.now() + wait);
            translate.error = translate.failures < 3 && !limited ? "" : (limited ? tr("Google Translate asked to slow down.") : tr("Google Translate isn't answering ({problem}).", {problem:String(error && error.message || error)})) +
                " " + tr("Trying again in {n} s.", {n:Math.max(1, Math.round(wait / 1000))});
        }).then(() => {
            translate.active--;
            if (generation === translate.generation && translate.queue.length) translateSchedule(translate.failures ? 0 : 30);
            notify("translate");
        });
    }
    // Discord keeps a row until its message record changes, so its text is changed for a moment (a zero-width
    // space) and then put back, like Fix unknown mentions does. The translation ignores that space.
    // Only content is ever sent, forwards included: a forward's own (empty) text changes, which is enough for Discord to
    // redraw the row and read the forwarded message again. Forwards used to be redrawn by sending back a copy of the
    // forwarded message, but that copy was already in Discord's drawn shape, and MESSAGE_UPDATE treats message_snapshots as
    // raw API data: their embeds came out without color, title, description, fields, images or thumbnails, and Discord
    // saved them that way on the phone. Translating any message redraws every one shown, so every forward was hit (#142).
    function translateRedraw(ids) {
        if (!translate.dispatcher) return;
        const entries = [];
        ids.forEach(id => {
            const entry = translate.shown.get(id);
            if (entry && (typeof entry.raw === "string" && entry.raw || entry.forward) && !translate.refreshing.has(id)) entries.push(entry);
        });
        if (!entries.length) return;
        const dispatch = message => { try { translate.dispatcher.dispatch({type:"MESSAGE_UPDATE", message}); } catch (_) { void _; } };
        const update = (entry, suffix) => ({id:entry.id, channel_id:entry.channelId, content:(entry.raw || "") + suffix});
        entries.forEach(entry => { translate.refreshing.add(entry.id); dispatch(update(entry, "\u200b")); });
        later(() => entries.forEach(entry => { dispatch(update(entry, "")); translate.refreshing.delete(entry.id); }), 120);
    }
    // Switched on or off, or a different language or option: redraw what's on screen.
    // Only messages that are (or were) shown translated are redrawn.
    function translateChanged() {
        translate.version++;
        translate.foreign.clear(); translateScans.clear();
        if (enabled("translate")) translateSchedule(0);
        // Messages known to be in your language, or that failed, look the same either way unless they quote a message that doesn't.
        const ids = new Set();
        translate.shown.forEach((entry, id) => {
            const cached = entry.key && translate.cache.get(entry.key);
            const quoted = entry.quoteKey && translate.cache.get(entry.quoteKey);
            if (!cached || cached.state !== "same" && cached.state !== "failed" ||
                entry.quotes && (!quoted || quoted.state !== "same" && quoted.state !== "failed")) ids.add(id);
        });
        translateRedraw(ids);
    }
    function translateRelabel() {
        translate.version++;
        const ids = new Set();
        translate.shown.forEach((entry, id) => { const cached = entry.key && translate.cache.get(entry.key); if (cached && cached.state === "done") ids.add(id); });
        translateRedraw(ids);
    }
    function translateStatus() {
        if (translate.error) return translate.error;
        const waiting = translate.queue.length;
        return pl(translate.translated, "Translated {n} message since Discord opened.", "Translated {n} messages since Discord opened.") +
            (waiting ? " " + tr("{n} waiting.", {n:waiting}) : "");
    }
    // A message in Spanish shown the way Translate messages shows it, following the Display switches.
    // While on, it plays: Lucía writes in Spanish and it turns into your language on its own, from the bar, or after you
    // hold it and tap Translate in Discord's message menu (whichever you chose below).
    const TRANSLATE_SAMPLE = "\u00a1Hola a todos! \u00bfQui\u00e9n viene esta noche?";
    // A message's long-press menu (LongPressMessageActionSheet 9978 + EmojiRow 12834): 5 quick reactions + Add Reaction, and a rounded card of actions.
    function previewSheet(k, s, rows, pulse) {
        const Press = RN.Pressable || RN.View, AddReaction = bcIcon(9528, "ReactionIcon");
        return el(RN.View, {key:"sheet", style:[k.sheet, {marginTop:6}]},
            el(RN.View, {style:{alignSelf:"center", width:36, height:4, borderRadius:2, backgroundColor:"#80848e66", marginBottom:8}}),
            el(RN.View, {style:{flexDirection:"row", justifyContent:"space-between", paddingHorizontal:16, paddingBottom:10}},
                ["\ud83d\udc4d", "\u2764\ufe0f", "\ud83d\ude02", "\ud83d\ude2e", "\ud83d\ude22"].map(e => el(RN.View, {key:e, style:k.emojiBtn}, el(RN.Text, {style:{fontSize:20}}, e))),
                el(RN.View, {key:"more", style:k.emojiBtn}, el(AddReaction, {size:"sm", color:k.icon.color}))),
            el(RN.View, {style:[k.sheetRow, {marginHorizontal:16, marginBottom:8, borderRadius:16, overflow:"hidden"}]},
                rows.map(([key, Icon, label, onPress], i) => el(Press, {key, onPress, accessibilityRole:onPress ? "button" : undefined,
                    style:[{flexDirection:"row", alignItems:"center", gap:12, paddingHorizontal:16, height:48}, i ? {borderTopWidth:1, borderTopColor:k.sheetRow.borderColor} : null]},
                    el(Icon, {size:"sm", color:k.icon.color}), el(RN.Text, {style:[s.text, {fontSize:15, fontWeight:"500"}]}, label), tapRipple(pulse, key, {left:8, top:7})))));
    }
    // The translate bar as it looks in chat (TranslateBar): the same compact 32 dp pill, centered, with its divider and cog,
    // drawn with the preview's own colors. It used to be a full-width bar with the cog at the far edge, which the real bar isn't.
    // The translate bar as it looks in chat: the very same pill (translatePill), floating over the top of the chat.
    function previewTranslateBar(s, done, target, onPress, pulse) {
        const label = done ? tr("Show original") : tr("Translate to {language}", {language:target});
        return el(RN.View, {key:"bar", style:{alignItems:"center", paddingHorizontal:12, paddingTop:8, paddingBottom:4}},
            translatePill(s, done, label, onPress, null, null, tapRipple(pulse, "bar", {left:"40%", top:-2})));
    }
    function TranslatePreview(props) {
        useSettings("translate");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), barStyles = useTranslateBarStyles(), on = !!props.on;
        const blank = {shown:true, done:false, busy:false, menu:false, held:false, pulse:null};
        const [state, setState] = React.useState(blank), watching = on, manual = settings.translateMode === "manual";
        // The translate bar (#82) is shown, and is how Watch asks, whenever "How you ask" includes it.
        const barAsk = manual && settings.translateAsk !== "menu";
        const update = change => setState(st => Object.assign({}, st, typeof change === "function" ? change(st) : change));
        const target = translateTargetName();
        const story = useStory(watching, () => {
            const steps = [[0, () => setState(blank), tr("Luc\u00eda writes in Spanish")]];
            if (barAsk) steps.push([1400, () => update({pulse:{who:"bar", id:"tap"}}), tr("You tap the bar at the top of the chat")],
                [600, () => update({busy:true})]);
            else if (manual) steps.push([1400, () => update({pulse:{who:"msg", id:"hold"}, held:true}), tr("You hold the message to open its menu")],
                [700, () => update({menu:true})],
                [1800, () => update({pulse:{who:"translate", id:"tap"}}), tr("And tap Translate")],
                [600, () => update({menu:false, held:false, busy:true})]);
            else steps.push([1400, () => update({busy:true}), tr("Bettercord sees it's not in {language} and translates it on its own", {language:target})]);
            steps.push([1600, () => update({busy:false, done:true}), tr("Now it reads in {language}", {language:target})]);
            if (settings.translateNote || settings.translateOriginal) steps.push([300, () => {},
                tr(settings.translateOriginal ? "The note under it says what it was in, with the original quoted below" : "The small note under it says what language it was in")]);
            steps.push([800, () => {}]);
            return steps;
        }, [manual, barAsk, settings.translateNote, settings.translateOriginal, target]);
        const translated = on ? state.done : true;
        const Lang = bcIcon(9628, "LanguageIcon");
        const body = state.busy ? el(RN.View, null, el(RN.Text, {style:s.text}, TRANSLATE_SAMPLE),
                el(RN.Text, {style:[s.muted, {marginTop:2}]}, tr("Translating\u2026"))) :
            !translated ? el(RN.Text, {style:s.text}, TRANSLATE_SAMPLE) : el(RN.View, null,
                popIn("tr", el(RN.Text, {style:s.text}, tr("Hi everyone! Who's coming tonight?"))),
                // Like chat (translateView): the note shows when either switch is on, and says "Original:" over the quote.
                settings.translateNote || settings.translateOriginal ? el(RN.Text, {style:[s.muted, {marginTop:2}]}, settings.translateOriginal ? tr("Translated from {language}. Original:", {language:languageName("es")}) :
                    tr("Translated from {language}", {language:languageName("es")})) : null,
                settings.translateOriginal ? el(RN.View, {style:s.quote}, el(RN.Text, {style:s.muted}, TRANSLATE_SAMPLE)) : null);
        const bar = barAsk ? previewTranslateBar(barStyles, state.done, target, null, state.pulse) : null;
        const msgView = el(RN.View, {key:"msg", style:state.held ? k.selected : null},
            popIn("msg", previewMessage(s, "msg", "Luc\u00eda", "#faa61a", tr("Today at 4:01 PM"), body)), tapRipple(state.pulse, "msg"));
        const message = msgView;
        const actionLabel = tr(state.done ? "Show original" : "Translate");
        const sheet = watching && state.menu ? el(RN.View, {key:"overlay", style:[k.scrim, {position:"absolute", left:0, right:0, top:0, bottom:0, justifyContent:"flex-end"}]},
            el(RN.View, {style:{flex:1}}),
            popIn("sheet", previewSheet(k, s, [
                ["reply", bcIcon(12134, "ArrowAngleLeftUpIcon"), tr("Reply"), null],
                ["copy", bcIcon(5971, "CopyIcon"), tr("Copy Text"), null],
                ["translate", Lang, actionLabel, null]], state.pulse))) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Translation preview",
                // Steady while you watch or tap (#82), but taller when the original is quoted under the translation, so the quote never
                // pushes the message bar out of the stage.
                [el(RN.View, {key:"stage", style:{height:settings.translateOriginal ? 256 : 228, justifyContent:"space-between", overflow:"hidden"}},
                    el(RN.View, {key:"chat", style:{paddingTop:4}}, bar, message),
                    previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#general"})}),
                    sheet)],
                {header:previewHeader(k, {title:"general"}),
                 footer:watching ? storyStrip(k, s, story) : null}));
    }
    // The translate bar (#82), like Telegram's: in "Only when you ask", a slim bar appears at the top of a chat once a
    // message in it is in another language. Tap it to translate the chat, and every message you see in it; the bar
    // stays, so one more tap shows it as written. The chat stays translated when you leave and come back, until
    // Discord restarts. Single messages still have Translate and Show original in their menu. The cog opens these settings.
    // ChatViewWrapper renders on every chat update as (props) or (props, ref): those calls skip the arguments object, apply and
    // the argument copy (Hermes HBC98: 183.6 -> 125.0 us per 100 renders, 1.47x).
    function translateBarProps(props) {
        // The bar is always in the tree and draws nothing unless it's wanted, so switching options never remounts the chat.
        // Appended after ChatViewWrapper's children (like JumpToPresentButton) so it sits above DCDChatList's native
        // GestureDetector on Android and receives touches directly.
        const bar = el(TranslateBar, {key:"bettercord-translate-bar", channelId:props.channelId});
        const children = Array.isArray(props.children) ? props.children.concat([bar]) : [props.children, bar];
        // Discord's own sticky header (the blue "25+ new messages" bar, thread and safety banners) is measured, so the
        // pill always sits just under whatever Discord shows there instead of on top of it (#82).
        // Only a header Discord already passes is wrapped: StickyWrapper (10380) fills the chat with its header box on Android,
        // so adding one where there was none could take touches from the messages.
        return Object.assign({}, props, props.stickyHeader ? {children, stickyHeader:el(TranslateHeaderMeasure, {channelId:props.channelId}, props.stickyHeader)} : {children});
    }
    function translateBarHeader(orig, self, args) {
        const props = args[0];
        if (!props || !props.channelId || !React || !RN) return orig.apply(self, args);
        const next = translateBarProps(props);
        return args.length === 1 ? orig.call(self, next) : orig.apply(self, [next].concat(Array.prototype.slice.call(args, 1)));
    }
    translateBarHeader.call1 = (orig, self, props) => !props || !props.channelId || !React || !RN ? orig.call(self, props) : orig.call(self, translateBarProps(props));
    translateBarHeader.call2 = (orig, self, props, ref) => !props || !props.channelId || !React || !RN ? orig.call(self, props, ref) : orig.call(self, translateBarProps(props), ref);
    // How tall Discord's sticky header is right now, per channel. Only the bar listens, so a change never redraws the chat.
    const translateHeader = {heights:new Map(), listeners:new Set()};
    function TranslateHeaderMeasure(props) {
        const channelId = props.channelId;
        React.useEffect(() => () => { if (translateHeader.heights.delete(channelId)) translateHeader.listeners.forEach(fn => fn()); }, [channelId]);
        const onLayout = event => {
            const h = Math.max(0, Math.round(event && event.nativeEvent && event.nativeEvent.layout ? event.nativeEvent.layout.height : 0));
            if (translateHeader.heights.get(channelId) === h) return;
            translateHeader.heights.set(channelId, h);
            translateHeader.listeners.forEach(fn => fn());
        };
        // box-none: the wrapper itself never takes a touch, so Discord's banners work exactly as before.
        return el(RN.View, {pointerEvents:"box-none", onLayout, collapsable:false}, props.children);
    }
    function useTranslateHeaderHeight(channelId) {
        const [h, setH] = React.useState(() => translateHeader.heights.get(channelId) || 0);
        React.useEffect(() => {
            const fn = () => setH(translateHeader.heights.get(channelId) || 0);
            translateHeader.listeners.add(fn); fn();
            return () => { translateHeader.listeners.delete(fn); };
        }, [channelId]);
        return h;
    }
    // A floating pill, centered, 36 dp: a round brand badge with the language icon, what a tap does, and a cog.
    // Once the chat is translated the badge turns quiet and the label says how to go back.
    const TRANSLATE_BAR_DARK = {bar:{flexDirection:"row", alignItems:"center", height:36, paddingLeft:4, paddingRight:4, borderRadius:18,
        backgroundColor:"#2b2d31", borderWidth:1, borderColor:"#ffffff14",
        shadowColor:"#000000", shadowOpacity:0.28, shadowRadius:10, shadowOffset:{width:0, height:4}, elevation:8},
        badge:{width:28, height:28, borderRadius:14, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f2"},
        badgeOn:{width:28, height:28, borderRadius:14, alignItems:"center", justifyContent:"center", backgroundColor:"#4e505899"},
        badgeIcon:{color:"#ffffff"}, text:{color:"#f2f3f5"}, muted:{color:"#b5bac1"},
        cog:{width:28, height:28, borderRadius:14, alignItems:"center", justifyContent:"center"},
        divider:{width:1, height:16, marginHorizontal:4, backgroundColor:"#ffffff1f"}};
    function useTranslateBarStyles() {
        return useThemed("translateBar", c => ({
            bar:cloneRecord(TRANSLATE_BAR_DARK.bar, {backgroundColor:c.BACKGROUND_SURFACE_HIGHEST || c.MOBILE_FLOATING_ACCESSORY_BACKGROUND || c.CARD_BACKGROUND_DEFAULT,
                borderColor:c.BORDER_SUBTLE}),
            badge:cloneRecord(TRANSLATE_BAR_DARK.badge, {backgroundColor:c.BACKGROUND_BRAND}),
            badgeOn:cloneRecord(TRANSLATE_BAR_DARK.badgeOn, {backgroundColor:c.BACKGROUND_MOD_STRONG || c.BACKGROUND_MOD_NORMAL}),
            badgeIcon:{color:c.CONTROL_BRAND_FOREGROUND_NEW || c.WHITE || "#ffffff"}, text:{color:c.TEXT_STRONG}, muted:{color:c.TEXT_MUTED},
            cog:TRANSLATE_BAR_DARK.cog, divider:cloneRecord(TRANSLATE_BAR_DARK.divider, {backgroundColor:c.BORDER_SUBTLE})}), TRANSLATE_BAR_DARK);
    }
    // The pill's insides, shared by chat and the settings preview so both always look the same.
    function translatePill(s, on, label, onPress, onCog, Press, extra) {
        Press = Press || RN.View;
        const Lang = bcIcon(9628, "LanguageIcon"), Cog = bcIcon(17102, "FiltersHorizontalIcon", bcIcon(10750, "SettingsIcon"));
        const Text = inspectedExport(5762, "Text");
        return el(RN.View, {style:s.bar},
            el(Press, {style:{flexDirection:"row", alignItems:"center", gap:8, height:34, paddingRight:6, flexShrink:1},
                accessibilityRole:onPress ? "button" : undefined, accessibilityLabel:label, accessibilityState:{checked:on}, onPress, hitSlop:{top:6, bottom:6, left:6}},
                popIn("badge:" + on, el(RN.View, {style:on ? s.badgeOn : s.badge}, el(Lang, {size:"xs", color:on ? s.muted.color : s.badgeIcon.color}))),
                popIn("label:" + on, Text ? el(Text, {variant:"text-sm/semibold", style:on ? s.muted : s.text, lineClamp:1}, label) :
                    el(RN.Text, {numberOfLines:1, style:[{fontSize:14, fontWeight:"600"}, on ? s.muted : s.text]}, label)),
                extra || null),
            el(RN.View, {style:s.divider}),
            el(onCog ? Press : RN.View, {style:s.cog, accessibilityRole:onCog ? "button" : undefined, accessibilityLabel:tr("Translate messages"), onPress:onCog,
                hitSlop:{top:6, bottom:6, left:4, right:6}}, el(Cog, {size:"xs", color:s.muted.color})));
    }
    function translateBarShown(channelId) {
        if (!enabled("translate") || settings.translateMode !== "manual" || settings.translateAsk === "menu" || !channelId || hiddenChannel(channelId)) return false;
        if (translate.channels.has(channelId) || translate.foreign.get(channelId) === true) return true;
        return translateScanChannel(channelId);
    }
    function TranslateBar(props) {
        useSettings("translate");
        useSettings("expandBar");
        const [, bump] = React.useState(0);
        const channelId = props.channelId, headerHeight = useTranslateHeaderHeight(channelId);
        React.useEffect(() => {
            if (!channelId || !enabled("translate") || settings.translateMode !== "manual" || settings.translateAsk === "menu") return undefined;
            if (!msgStore) msgStore = inspectedExport(6168, "default");
            if (!msgStore || typeof msgStore.addChangeListener !== "function" || typeof msgStore.removeChangeListener !== "function") return undefined;
            const check = () => {
                if (translate.foreign.get(channelId) !== true && translateScanChannel(channelId)) bump(n => n + 1);
            };
            check();
            msgStore.addChangeListener(check);
            return () => msgStore.removeChangeListener(check);
        }, [channelId, settings.translate, settings.translateMode, settings.translateAsk, settings.translateTarget, settings.translateLanguage]);
        const s = useTranslateBarStyles();
        if (!translateBarShown(channelId) || expandBar.expanded) return null;
        const on = translate.channels.has(channelId), Press = inspectedExport(6866, "PressableOpacity") || RN.TouchableOpacity || RN.Pressable || RN.View;
        const label = on ? tr("Show original") : tr("Translate to {language}", {language:translateTargetName()});
        const tap = () => { haptic("SELECTION"); animateLayout(); translateChannel(channelId, !on); };
        // A plain view placed with layout (top), never a native-driven transform or popIn wrapper: on Android those draw the
        // pill where it belongs but leave its touch area behind, so taps did nothing (#82). Only the pill takes touches.
        return el(RN.View, {pointerEvents:"box-none", style:{position:"absolute", top:headerHeight, left:0, right:0, alignItems:"center", paddingHorizontal:12, paddingTop:8,
                zIndex:100, elevation:8}},
            translatePill(s, on, label, tap, openTranslateSettings, Press));
    }
    function openTranslateSettings() {
        haptic("SELECTION");
        if (!status.menu) inspectedExport(16567, "SETTING_RENDERER_CONFIG");
        if (!SettingsList) SettingsList = resolveSettingsList();
        const open = inspectedExport(8274, "openUserSettings");
        try { if (typeof open === "function") { open({screen:status.menu ? "BETTERCORD_TRANSLATE" : undefined}); return; } } catch (_) { void _; }
        openSettings();
    }
    // A language in its own words (TRANSLATE_NATIVE); the list shows Bettercord's name for it under it when that's different.
    function translateNativeName(code) { return TRANSLATE_NATIVE[code] || translateLanguageName(code); }
    // Another language (#79): one row that says which language, and opens the list only when you want to change it.
    // Each language is listed in its own words with Bettercord's name for it under it (#82), with Discord's search field.
    // Picking one closes the list again, so the rest of the page is never pushed far down.
    function TranslateLanguagePicker(props) {
        useSettings(props.feature || "translate");
        // value and onChange instead of a setting: Fix link previews keeps each site's language inside one setting.
        const key = props.setting || "translateLanguage", value = props.onChange ? props.value : settings[key];
        const [query, setQuery] = React.useState(""), [open, setOpen] = React.useState(false), ui = reviewUI(), on = !!props.on;
        const RadioGroup = inspectedExport(6946, "TableRadioGroup"), RadioRow = inspectedExport(6949, "TableRadioRow");
        const SearchField = inspectedExport(7421, "SearchBar"), Group = ui.TableRowGroup || RN.View;
        const shownIn = i18n.shownIn;
        const all = React.useMemo(() => TRANSLATE_LANGUAGES.map(code => {
            const local = translateLanguageName(code), own = translateNativeName(code);
            const english = code === "zh-CN" ? "Chinese Simplified" : code === "zh-TW" ? "Chinese Traditional" : LANGUAGE_NAMES[languageBase(code)] || "";
            return {code, label:own, sub:local !== own ? local : undefined, search:searchFold(own + " " + local + " " + english + " " + code)};
        }).sort((a, b) => a.label.localeCompare(b.label)), [shownIn, i18n.version]);
        const needle = searchFold(query.trim());
        const shown = needle ? all.filter(entry => entry.search.includes(needle)) : all;
        const toggle = () => { if (!on) return; haptic("SELECTION"); animateLayout(); setOpen(!open); setQuery(""); };
        const pick = next => {
            if (next !== value) { haptic("SELECTION"); if (props.onChange) props.onChange(next); else setSetting(key, next); }
            animateLayout(); setOpen(false); setQuery("");
        };
        const current = all.find(entry => entry.code === value);
        const Chevron = bcIcon(open ? 12956 : 7720, open ? "ChevronSmallDownIcon" : "ChevronSmallRightIcon");
        const subLabel = props.note ? (current && current.sub ? current.sub + " \u00b7 " : "") + props.note : current && current.sub;
        const head = ui.TableRow ? el(ui.TableRow, {key:"current", label:current ? current.label : value, subLabel,
            icon:rowIcon(9628, "LanguageIcon"), trailing:el(Chevron, {size:"sm"}), onPress:toggle, disabled:!on,
            accessibilityHint:tr(open ? "Close the list" : "Choose a language")}) : null;
        const title = props.title === null ? undefined : tr(props.title || "Language");
        if (!open) return el(Group, {key:"language", title}, head);
        const search = SearchField ? el(SearchField, {key:"search", placeholder:tr("Search languages"), value:query, onChange:text => setQuery(String(text || "")), isDisabled:!on}) :
            ui.TextInput ? el(ui.TextInput, {key:"search", placeholder:tr("Search languages"), value:query, onChange:text => setQuery(String(text || "")), editable:on}) : null;
        const rows = !shown.length ? (ui.TableRow ? el(ui.TableRow, {key:"none", label:tr("No matching languages"), disabled:true}) : null) :
            RadioGroup && RadioRow ? el(RadioGroup, {key:"list", value, onChange:pick},
                shown.map(entry => el(RadioRow, {key:entry.code, value:entry.code, label:entry.label, subLabel:entry.sub, disabled:!on}))) :
            el(Group, {key:"list"}, shown.map(entry => ui.TableRow && el(ui.TableRow, {key:entry.code, label:entry.label, subLabel:entry.sub,
                trailing:entry.code === value ? el(bcIcon(7636, "CheckmarkSmallIcon"), {size:"sm"}) : undefined, disabled:!on, onPress:() => pick(entry.code)})));
        return el(RN.View, {key:"language", style:{gap:12}}, el(Group, {key:"head", title}, head),
            el(RN.View, {style:{paddingHorizontal:16}}, search), rows);
    }
    function TranslateSettings() {
        useSettings("translate");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, on = enabled("translate");
        const name = kind => languageName(localeCode(kind));
        let saved = 0; translate.cache.forEach(entry => { if (entry.state === "done") saved++; });
        const groups = [
            // While on, the card only speaks up when there's news (a count or an error): "Into English" alone repeats Translate into below.
            on ? (translate.error || translate.translated ? statusCard("status", translateStatus(), {title:tr("Into {language}", {language:translateTargetName()}), IconComponent:bcIcon(9628, "LanguageIcon")}) : null) :
                offCard("status", bcIcon(9628, "LanguageIcon"), "translate"),
            el(TranslatePreview, {key:"preview", on}),
            radioGroup(ui, "mode", "When to translate", "translateMode", on, [["auto", "Automatically", "Every message on screen in another language.", rowIcon(18032, "SparklesIcon")],
                ["manual", "Only when you ask", "From the bar at the top of a chat, or a message's menu. Nothing else is sent.", rowIcon(9528, "ReactionIcon")]]),
            // How you ask (#82): one choice, so there's always a way to translate. Only shown when it matters.
            settings.translateMode === "manual" ? el(RN.View, {key:"ask", style:{gap:8}},
                groupTitle("title", "How you ask"),
                bettercordSegmented({key:"ask:choice", value:settings.translateAsk, disabled:!on, onChange:value => setSetting("translateAsk", value),
                    items:[{value:"both", label:tr("Both")}, {value:"bar", label:tr("Top bar")}, {value:"menu", label:tr("Message menu")}]}),
                footnote("hint", settings.translateAsk === "bar" ? "Chats with messages in another language show a bar at the top. Tap it to translate the chat until Discord restarts. Hold a message there to see its original." :
                    settings.translateAsk === "menu" ? "Hold a message and tap Translate. No bar at the top of chats." :
                    "Chats with messages in another language show a bar at the top. Tap it to translate the chat until Discord restarts, or hold one message and tap Translate.")) : null,
            radioGroup(ui, "target", "Translate into", "translateTarget", on, [["discord", tr("Discord's language"), tr("{language}. Change it in Discord's Language settings.", {language:name("discord")}), rowIcon(15177, "ChatSmileIcon")],
                ["phone", tr("Your phone's language"), name("phone") + ".", rowIcon(7341, "MobilePhoneIcon")],
                ["custom", tr("Another language"), translateLanguageName(settings.translateLanguage) + ".", rowIcon(9628, "LanguageIcon")]], true),
            settings.translateTarget === "custom" ? el(TranslateLanguagePicker, {key:"language", on}) : null,
            el(TranslateSkipPicker, {key:"skip", on}),
            el(Group, {key:"show", title:tr("Display")},
                // The quoted original always comes with its "Translated from" line, so while it's on that switch shows on and
                // can't be turned off, instead of reading off while the line still shows in chat.
                settings.translateOriginal && Switch ? el(Switch, {key:"translateNote", label:tr("Show the original language"), icon:rowIcon(9225, "GlobeEarthIcon"),
                    subLabel:tr("Always shown with the original text."), value:true, disabled:true, onValueChange:() => {}}) :
                    switchRow(Switch, "translateNote", "Show the original language", "A small \"Translated from Spanish\" line under each translation.", rowIcon(9225, "GlobeEarthIcon")),
                switchRow(Switch, "translateOriginal", "Show the original text", "The untranslated message, in a quote under the translation.", rowIcon(15023, "QuoteIcon"))),
            // Only once something is saved: a greyed-out "Nothing saved yet" row has nothing to offer.
            saved ? el(Group, {key:"clear", title:tr("Manage")}, actionRow(ui, "clear", "Clear saved translations",
                tr("{count} kept on this phone, so chats you reopen show them at once.", {count:count(saved, "translation")}),
                () => confirmAction("Clear saved translations?", "Messages on screen will be translated again.", "Clear", translateForget), false, true)) : null,
            footnote("note", settings.translateMode === "manual" ? "Only messages you choose, or chats you translate from the bar, are sent to Google Translate, once each, without your Discord account." :
                "Only messages on screen are sent to Google Translate, once each, without your Discord account. Hold a message to show its original, or translate your own.")];
        return settingsBody(ui, groups);
    }
    // Don't translate (#124): the languages you read, each a row with its own remove button, and Add a language, which
    // opens a searchable checklist to tick several at once. The list stays in alphabetical order while you tick, so
    // nothing jumps under your finger. The language you translate into isn't offered: it's never translated anyway.
    function TranslateSkipPicker(props) {
        useSettings("translateSkip");
        const [open, setOpen] = React.useState(false), [query, setQuery] = React.useState("");
        const ui = reviewUI(), on = !!props.on, Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const CheckboxRow = inspectedExport(6856, "TableCheckboxRow"), SearchField = inspectedExport(7421, "SearchBar");
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const shownIn = i18n.shownIn;
        const all = React.useMemo(() => TRANSLATE_LANGUAGES.map(code => {
            const local = translateLanguageName(code), own = translateNativeName(code);
            const english = code === "zh-CN" ? "Chinese Simplified" : code === "zh-TW" ? "Chinese Traditional" : LANGUAGE_NAMES[languageBase(code)] || "";
            return {code, label:own, sub:local !== own ? local : undefined, search:searchFold(own + " " + local + " " + english + " " + code)};
        }).sort((a, b) => a.label.localeCompare(b.label)), [shownIn, i18n.version]);
        if (!Row) return null;
        const byCode = new Map(all.map(entry => [entry.code, entry]));
        const picked = translateSkipInfo().list.filter(code => byCode.has(code)), pickedSet = new Set(picked), target = translateTarget();
        const toggle = code => {
            if (!on) return;
            haptic("SELECTION"); animateLayout();
            setSetting("translateSkip", (pickedSet.has(code) ? picked.filter(c => c !== code) : picked.concat(code)).join(","));
        };
        const flip = () => { if (!on) return; haptic("SELECTION"); animateLayout(); setOpen(!open); setQuery(""); };
        const Remove = bcIcon(6941, "XSmallIcon");
        const rows = picked.map(code => {
            const entry = byCode.get(code);
            return el(Row, {key:code, label:entry.label, subLabel:entry.sub, disabled:!on,
                trailing:el(Press, {onPress:() => toggle(code), disabled:!on, hitSlop:12, accessibilityRole:"button",
                    accessibilityLabel:tr("Remove: {name}", {name:entry.label})}, el(Remove, {size:"sm"}))});
        });
        const addRow = el(Row, {key:"add", label:tr(open ? "Done" : "Add a language"), onPress:flip, disabled:!on,
            subLabel:!open && !picked.length ? tr("Languages you read stay as written, even when translating automatically.") : undefined,
            icon:open ? rowIcon(7636, "CheckmarkSmallIcon") : rowIcon(10074, "PlusLargeIcon"),
            accessibilityHint:tr(open ? "Close the list" : "Choose a language")});
        const head = el(Group, {key:"head", title:tr("Don't translate")}, rows.concat([addRow]));
        if (!open) return el(RN.View, {key:"skip", style:{gap:8}}, head,
            picked.length ? footnote("hint", "Messages in these languages show as written. Hold one and tap Translate to translate it anyway.") : null);
        const needle = searchFold(query.trim());
        const offered = all.filter(entry => !translateSameLanguage(entry.code, target) && (!needle || entry.search.includes(needle)));
        const onSearch = text => setQuery(String(text || ""));
        const search = SearchField ? el(SearchField, {key:"search", placeholder:tr("Search languages"), value:query, onChange:onSearch, isDisabled:!on}) :
            ui.TextInput ? el(ui.TextInput, {key:"search", placeholder:tr("Search languages"), value:query, onChange:onSearch, editable:on}) : null;
        const list = !offered.length ? el(Row, {key:"none", label:tr("No matching languages"), disabled:true}) :
            offered.map(entry => CheckboxRow ? el(CheckboxRow, {key:entry.code, label:entry.label, subLabel:entry.sub, checked:pickedSet.has(entry.code), disabled:!on, onPress:() => toggle(entry.code)}) :
                el(Row, {key:entry.code, label:(pickedSet.has(entry.code) ? "\u2713 " : "") + entry.label, subLabel:entry.sub, disabled:!on, onPress:() => toggle(entry.code)}));
        return el(RN.View, {key:"skip", style:{gap:12}}, head, el(RN.View, {key:"searchBox", style:{paddingHorizontal:16}}, search), el(Group, {key:"list"}, list));
    }
    // Clear saved translations: forgets every translation, on the phone too, and translates what's on screen again.
    function translateForget() {
        translate.generation++; translate.cache.clear(); translate.queue.length = 0; translate.translated = 0; translate.error = ""; translate.choice.clear(); translate.asked.clear(); translate.channels.clear(); translate.foreign.clear(); translateScans.clear();
        if (files) Promise.resolve().then(() => files.writeFile("documents", TRANSLATE_FILE, "{\"version\":1,\"entries\":[]}", "utf8")).catch(() => {});
        translateChanged(); notify("translate");
        reviewToast(reviewUI(), "Saved translations cleared", bcIcon(5978, "TrashIcon"));
    }

    // Custom themes: installs Revenge / Vendetta JSON themes from links and compiles their rawColors,
    // semanticColors, plus extensions and optional background alpha straight into Discord's native color token
    // tables (RawColors 591 and SemanticColors 589) once when a theme is picked or toggled. Render-time color
    // lookups (resolveSemanticColor 587, useToken 4818 and createStyles 5191) run Discord's unmodified native
    // bytecode and Map caches with zero wrapper functions and zero per-render work, and optional background
    // wallpapers render as a single static native Image layer behind ChatViewWrapper (10692) outside the message list.
    const THEMES_FILE = "bettercord-themes.json", THEMES_MAX = 40, THEMES_MAX_BYTES = 512 * 1024, THEMES_TIMEOUT_MS = 10000;
    const THEME_SLOTS = ["dark", "light", "darker", "midnight"];
    // Maps Vendetta / Revenge legacy semantic color names to Discord 352.17's Mana SemanticColors (589) keys.
    const LEGACY_SEMANTIC_ALIASES = {
        BACKGROUND_PRIMARY: ["BACKGROUND_BASE_LOWER", "CHANNEL_BACKGROUND_DEFAULT", "STANDALONE_CHANNEL_CONTENT_BACKGROUND", "PANEL_BG", "MOBILE_KEYBOARD_GAP_BACKGROUND", "MOBILE_TYPING_INDICATOR_BACKGROUND_DEFAULT"],
        BACKGROUND_MOBILE_PRIMARY: ["BACKGROUND_BASE_LOWER", "CHANNEL_BACKGROUND_DEFAULT", "STANDALONE_CHANNEL_CONTENT_BACKGROUND", "PANEL_BG"],
        BG_BASE_PRIMARY: ["PANEL_BG", "BACKGROUND_BASE_LOWER", "CHANNEL_BACKGROUND_DEFAULT", "STANDALONE_CHANNEL_CONTENT_BACKGROUND"],
        CHAT_BACKGROUND: ["CHANNEL_BACKGROUND_DEFAULT", "STANDALONE_CHANNEL_CONTENT_BACKGROUND", "BACKGROUND_BASE_LOWER"],
        HOME_BACKGROUND: ["BACKGROUND_BASE_LOWER", "BACKGROUND_BASE_LOW"],
        BACKGROUND_SECONDARY: ["BACKGROUND_BASE_LOW", "BACKGROUND_SURFACE_HIGH", "CARD_BACKGROUND_DEFAULT", "TAB_BAR_BACKGROUND", "MOBILE_FLOATINGBAR_BACKGROUND", "MOBILE_COMMAND_BAR_BACKGROUND"],
        BACKGROUND_MOBILE_SECONDARY: ["BACKGROUND_BASE_LOW", "BACKGROUND_SURFACE_HIGH", "CARD_BACKGROUND_DEFAULT", "TAB_BAR_BACKGROUND"],
        BG_BASE_SECONDARY: ["BACKGROUND_BASE_LOW", "TAB_BAR_BACKGROUND"],
        BACKGROUND_SECONDARY_ALT: ["BACKGROUND_SECONDARY_ALT", "MOBILE_FLOATINGBAR_BACKGROUND_HIGHER"],
        BACKGROUND_TERTIARY: ["BACKGROUND_BASE_LOWEST", "ANDROID_NAVIGATION_BAR_BACKGROUND", "MOBILE_VOICE_PANEL_BACKGROUND", "USER_PROFILE_GRADIENT_BACKGROUND"],
        BG_BASE_TERTIARY: ["BACKGROUND_BASE_LOWEST", "ANDROID_NAVIGATION_BAR_BACKGROUND"],
        KEYBOARD: ["MOBILE_KEYBOARD_PANEL_BACKGROUND", "MOBILE_KEYBOARD_GAP_BACKGROUND", "MOBILE_EXPRESSION_PICKER_BACKGROUND_DEFAULT"],
        BACKGROUND_FLOATING: ["BACKGROUND_SURFACE_HIGHEST", "MODAL_BACKGROUND", "MODAL_FOOTER_BACKGROUND", "MOBILE_ACTIONSHEET_BACKGROUND", "MOBILE_ALERT_BACKGROUND_DEFAULT", "MOBILE_TOAST_BACKGROUND_DEFAULT"],
        BACKGROUND_NESTED_FLOATING: ["BACKGROUND_SURFACE_HIGHEST", "MODAL_BACKGROUND", "MOBILE_ACTIONSHEET_BACKGROUND"],
        BG_SURFACE_OVERLAY: ["BACKGROUND_SURFACE_HIGH", "MODAL_BACKGROUND", "MOBILE_ACTIONSHEET_BACKGROUND", "MOBILE_EXPRESSION_PICKER_BACKGROUND_DEFAULT"],
        BG_SURFACE_OVERLAY_TMP: ["BACKGROUND_SURFACE_HIGH", "MODAL_BACKGROUND", "MOBILE_ACTIONSHEET_BACKGROUND"],
        BG_SURFACE_RAISED: ["BG_SURFACE_RAISED", "BACKGROUND_SURFACE_HIGH", "CARD_BACKGROUND_DEFAULT"],
        CARD_PRIMARY_BG: ["CARD_BACKGROUND_DEFAULT", "BACKGROUND_SURFACE_HIGH", "EMBED_BACKGROUND", "MOBILE_EMBED_BACKGROUND_DEFAULT"],
        CARD_SECONDARY_BG: ["CARD_SECONDARY_BG", "CARD_SECONDARY_BACKGROUND_DEFAULT", "EMBED_BACKGROUND_ALTERNATE"],
        REDESIGN_ACTIVITY_CARD_BACKGROUND: ["CARD_BACKGROUND_DEFAULT", "CARD_SECONDARY_BACKGROUND_DEFAULT"],
        CHANNELTEXTAREA_BACKGROUND: ["CHANNELTEXTAREA_BACKGROUND", "REDESIGN_CHAT_INPUT_BACKGROUND", "CHAT_INPUT_BACKGROUND", "MOBILE_CHATINPUT_BACKGROUND_DEFAULT", "MOBILE_CHATINPUT_BACKGROUND_ACTIVE"],
        REDESIGN_CHAT_INPUT_BACKGROUND: ["REDESIGN_CHAT_INPUT_BACKGROUND", "CHAT_INPUT_BACKGROUND", "MOBILE_CHATINPUT_BACKGROUND_DEFAULT", "MOBILE_CHATINPUT_BACKGROUND_ACTIVE", "CHANNELTEXTAREA_BACKGROUND"],
        INPUT_BACKGROUND: ["INPUT_BACKGROUND_DEFAULT", "MOBILE_CHATINPUT_BACKGROUND_DEFAULT"],
        BACKGROUND_MODIFIER_ACCENT: ["BACKGROUND_MOD_MUTED", "BORDER_SUBTLE", "BORDER_MUTED", "BORDER_NORMAL"],
        BACKGROUND_MODIFIER_HOVER: ["BACKGROUND_MOD_SUBTLE", "INTERACTIVE_BACKGROUND_HOVER"],
        BACKGROUND_MODIFIER_ACTIVE: ["BACKGROUND_MOD_NORMAL", "INTERACTIVE_BACKGROUND_ACTIVE", "TABLEROW_BACKGROUND_PRESSED"],
        BACKGROUND_MODIFIER_SELECTED: ["BACKGROUND_MOD_STRONG", "INTERACTIVE_BACKGROUND_SELECTED", "MOBILE_CHANNEL_ITEM_BACKGROUND_SELECTED"],
        BG_MOD_FAINT: ["BACKGROUND_MOD_MUTED"],
        BG_MOD_SUBTLE: ["BACKGROUND_MOD_SUBTLE", "TABLEROW_BACKGROUND_DEFAULT"],
        BG_MOD_STRONG: ["BACKGROUND_MOD_STRONG"],
        BORDER_FAINT: ["BORDER_MUTED", "BORDER_SUBTLE"],
        BACKGROUND_MENTIONED: ["MESSAGE_MENTIONED_BACKGROUND_DEFAULT", "MENTION_BACKGROUND"],
        BACKGROUND_MENTIONED_HOVER: ["MESSAGE_MENTIONED_BACKGROUND_HOVER"],
        BACKGROUND_MESSAGE_HOVER: ["MESSAGE_BACKGROUND_HOVER"],
        HEADER_PRIMARY: ["TEXT_STRONG", "MOBILE_TEXT_HEADING_PRIMARY", "REDESIGN_CHANNEL_NAME_TEXT", "USER_PROFILE_ABOUT_ME_HEADING_TEXT", "NAVIGATOR_HEADER_TINT", "MOBILE_HEADER_ICON_DEFAULT"],
        HEADER_SECONDARY: ["TEXT_SUBTLE", "TEXT_MUTED", "REDESIGN_CHANNEL_NAME_MUTED_TEXT"],
        TEXT_NORMAL: ["TEXT_DEFAULT", "INPUT_TEXT_DEFAULT", "ICON_DEFAULT"],
        TEXT_PRIMARY: ["INPUT_TEXT_DEFAULT", "TEXT_DEFAULT", "TEXT_STRONG"],
        TEXT_MUTED: ["TEXT_MUTED", "ICON_MUTED", "REDESIGN_CHANNEL_NAME_MUTED_TEXT", "INPUT_PLACEHOLDER_TEXT_DEFAULT"],
        INPUT_PLACEHOLDER_TEXT: ["INPUT_PLACEHOLDER_TEXT_DEFAULT"],
        CHANNEL_TEXT_AREA_PLACEHOLDER: ["INPUT_PLACEHOLDER_TEXT_DEFAULT"],
        REDESIGN_CHANNEL_CATEGORY_NAME_TEXT: ["TEXT_MUTED", "CHANNELS_DEFAULT"],
        INTERACTIVE_NORMAL: ["INTERACTIVE_TEXT_DEFAULT", "INTERACTIVE_ICON_DEFAULT", "CHANNELS_DEFAULT", "CHANNEL_ICON", "MESSAGES_ITEM_CHANNEL_TEXT_DEFAULT", "CHAT_INPUT_ICON_DEFAULT_TINT"],
        INTERACTIVE_HOVER: ["INTERACTIVE_TEXT_HOVER", "INTERACTIVE_ICON_HOVER"],
        INTERACTIVE_ACTIVE: ["INTERACTIVE_TEXT_ACTIVE", "INTERACTIVE_ICON_ACTIVE", "TEXT_STRONG", "TABLEROW_ICON_COLOR_DEFAULT", "CHAT_INPUT_ACTION_ICON_ACTIVE_TINT"],
        INTERACTIVE_MUTED: ["INTERACTIVE_MUTED", "ICON_MUTED"],
        ANDROID_RIPPLE: ["MOBILE_ANDROID_BUTTON_BACKGROUND_RIPPLE"],
        BG_BACKDROP: ["BACKGROUND_SCRIM", "CONTEXT_MENU_BACKDROP_BACKGROUND"],
        TEXT_DANGER: ["TEXT_FEEDBACK_CRITICAL", "ICON_FEEDBACK_CRITICAL"],
        TEXT_POSITIVE: ["TEXT_FEEDBACK_POSITIVE", "STATUS_POSITIVE_TEXT"],
        TEXT_WARNING: ["TEXT_FEEDBACK_WARNING", "STATUS_WARNING_TEXT"],
        STATUS_DND: ["ICON_STATUS_DND", "TEXT_STATUS_DND"],
        STATUS_IDLE: ["ICON_STATUS_IDLE", "TEXT_STATUS_IDLE"],
        STATUS_OFFLINE: ["ICON_STATUS_OFFLINE", "TEXT_STATUS_OFFLINE"],
        STATUS_ONLINE: ["STATUS_ONLINE", "ICON_STATUS_ONLINE", "TEXT_STATUS_ONLINE"],
        REDESIGN_BUTTON_PRIMARY_BACKGROUND: ["CONTROL_PRIMARY_BACKGROUND_DEFAULT", "BACKGROUND_BRAND", "CHAT_INPUT_SEND_BUTTON_ACTIVE_BACKGROUND", "SWITCH_BACKGROUND_SELECTED_DEFAULT", "CHECKBOX_BACKGROUND_SELECTED_DEFAULT"],
        REDESIGN_BUTTON_PRIMARY_PRESSED_BACKGROUND: ["CONTROL_PRIMARY_BACKGROUND_ACTIVE"],
        REDESIGN_BUTTON_SECONDARY_BACKGROUND: ["CONTROL_SECONDARY_BACKGROUND_DEFAULT", "MOBILE_LEGACY_BUTTON_SECONDARY_BACKGROUND_DEFAULT"],
        REDESIGN_BUTTON_SECONDARY_OVERLAY_PRESSED_BACKGROUND: ["CONTROL_SECONDARY_BACKGROUND_ACTIVE", "CONTROL_OVERLAY_SECONDARY_BACKGROUND_ACTIVE"],
        REDESIGN_BUTTON_SECONDARY_BORDER: ["CONTROL_SECONDARY_BORDER_DEFAULT", "MOBILE_LEGACY_BUTTON_SECONDARY_BORDER_DEFAULT"],
        // 1.16.0: keys found in published themes that had no 349.9 target (checked against the decoded tables).
        TEXT_SECONDARY: ["TEXT_SUBTLE"],
        TEXT_LINK_LOW_SATURATION: ["TEXT_LINK"],
        TEXT_BRAND: ["ICON_BRAND"],
        TEXTBOX_MARKDOWN_SYNTAX: ["TEXT_CODE"],
        LOGO_PRIMARY: ["ICON_BRAND"],
        BADGE_BRAND_TEXT: ["BADGE_TEXT_BRAND"],
        BG_BRAND: ["BACKGROUND_BRAND", "BADGE_BACKGROUND_BRAND"],
        FOCUS_PRIMARY: ["BORDER_FOCUS"],
        DIVIDER_STRONG: ["BORDER_STRONG"],
        TYPING_INDICATOR_BG: ["MOBILE_TYPING_INDICATOR_BACKGROUND_DEFAULT"],
        CHANNEL_TEXT_AREA_BACKGROUND: ["CHAT_INPUT_BACKGROUND", "MOBILE_CHATINPUT_BACKGROUND_DEFAULT", "MOBILE_CHATINPUT_BACKGROUND_ACTIVE"],
        BACKGROUND_MESSAGE_AUTOMOD: ["MESSAGE_AUTOMOD_BACKGROUND_DEFAULT"],
        BACKGROUND_MESSAGE_AUTOMOD_HOVER: ["MESSAGE_AUTOMOD_BACKGROUND_HOVER"],
        ACTIVITY_CARD_BACKGROUND: ["CARD_BACKGROUND_DEFAULT"],
        REDESIGN_ACTIVITY_CARD_BACKGROUND_PRESSED: ["CARD_PRIMARY_PRESSED_BG"],
        STATUS_DANGER_TEXT: ["CONTROL_CRITICAL_PRIMARY_TEXT_DEFAULT"],
        STATUS_DANGER_BACKGROUND: ["CONTROL_CRITICAL_PRIMARY_BACKGROUND_DEFAULT", "BACKGROUND_FEEDBACK_NOTIFICATION"],
        INFO_DANGER_BACKGROUND: ["BACKGROUND_FEEDBACK_CRITICAL"],
        INFO_DANGER_FOREGROUND: ["ICON_FEEDBACK_CRITICAL", "BORDER_FEEDBACK_CRITICAL"],
        INFO_DANGER_TEXT: ["TEXT_FEEDBACK_CRITICAL"],
        INFO_WARNING_BACKGROUND: ["BACKGROUND_FEEDBACK_WARNING"],
        INFO_WARNING_FOREGROUND: ["ICON_FEEDBACK_WARNING", "BORDER_FEEDBACK_WARNING"],
        INFO_WARNING_TEXT: ["TEXT_FEEDBACK_WARNING"],
        INFO_POSITIVE_BACKGROUND: ["BACKGROUND_FEEDBACK_POSITIVE"],
        INFO_POSITIVE_FOREGROUND: ["ICON_FEEDBACK_POSITIVE", "BORDER_FEEDBACK_POSITIVE"],
        INFO_POSITIVE_TEXT: ["TEXT_FEEDBACK_POSITIVE"],
        INFO_HELP_BACKGROUND: ["BACKGROUND_FEEDBACK_INFO"],
        INFO_HELP_FOREGROUND: ["ICON_FEEDBACK_INFO", "BORDER_FEEDBACK_INFO"],
        INFO_HELP_TEXT: ["TEXT_FEEDBACK_INFO"],
        BUTTON_OUTLINE_DANGER_BORDER: ["CONTROL_CRITICAL_SECONDARY_BORDER_DEFAULT"],
        REDESIGN_BUTTON_DANGER_BACKGROUND: ["CONTROL_CRITICAL_PRIMARY_BACKGROUND_DEFAULT"],
        REDESIGN_BUTTON_DESTRUCTIVE_BACKGROUND: ["CONTROL_CRITICAL_PRIMARY_BACKGROUND_DEFAULT"],
        REDESIGN_BUTTON_DESTRUCTIVE_TEXT: ["CONTROL_CRITICAL_PRIMARY_TEXT_DEFAULT"],
        REDESIGN_BUTTON_PRIMARY_TEXT: ["CONTROL_PRIMARY_TEXT_DEFAULT", "CONTROL_BRAND_FOREGROUND", "CONTROL_BRAND_FOREGROUND_NEW"],
        REDESIGN_BUTTON_SECONDARY_TEXT: ["CONTROL_SECONDARY_TEXT_DEFAULT", "MOBILE_LEGACY_BUTTON_SECONDARY_TEXT_DEFAULT"],
        REDESIGN_BUTTON_SECONDARY_PRESSED_BACKGROUND: ["CONTROL_SECONDARY_BACKGROUND_ACTIVE"],
        REDESIGN_BUTTON_SECONDARY_ALT_BACKGROUND: ["CARD_SECONDARY_BACKGROUND_DEFAULT"],
        REDESIGN_BUTTON_SECONDARY_ALT_PRESSED_BACKGROUND: ["CARD_SECONDARY_BACKGROUND_ACTIVE"],
        REDESIGN_BUTTON_ACTIVE_TEXT: ["CONTROL_PRIMARY_TEXT_DEFAULT"],
        REDESIGN_BUTTON_SECONDARY_OVERLAY_BACKGROUND: ["CONTROL_OVERLAY_SECONDARY_BACKGROUND_DEFAULT"],
        REDESIGN_BUTTON_SECONDARY_OVERLAY_TEXT: ["CONTROL_OVERLAY_SECONDARY_TEXT_DEFAULT"],
        POLLS_NORMAL_FILL_HOVER: ["POLLS_VOTED_FILL"],
        // Pressed and disabled states that kept their old names in themes, and a common misspelling.
        BACKGROUND_PRIMRARY: ["BACKGROUND_BASE_LOWER", "CHANNEL_BACKGROUND_DEFAULT", "STANDALONE_CHANNEL_CONTENT_BACKGROUND", "PANEL_BG"],
        SWITCH_INACTIVE: ["SWITCH_BACKGROUND_DEFAULT"],
        REDESIGN_BUTTON_ACTIVE_PRESSED_BACKGROUND: ["CONTROL_PRIMARY_BACKGROUND_ACTIVE"],
        REDESIGN_BUTTON_DESTRUCTIVE_PRESSED_BACKGROUND: ["CONTROL_CRITICAL_PRIMARY_BACKGROUND_ACTIVE"],
        REDESIGN_BUTTON_PRIMARY_OVERLAY_TEXT: ["CONTROL_OVERLAY_PRIMARY_TEXT_DEFAULT"],
        BUTTON_SECONDARY_BACKGROUND_ACTIVE: ["CONTROL_SECONDARY_BACKGROUND_ACTIVE"],
        BUTTON_SECONDARY_BACKGROUND_HOVER: ["CONTROL_SECONDARY_BACKGROUND_ACTIVE"],
        BUTTON_OUTLINE_PRIMARY_BORDER_ACTIVE: ["CONTROL_SECONDARY_BORDER_ACTIVE"],
        BUTTON_OUTLINE_PRIMARY_BACKGROUND_ACTIVE: ["CONTROL_SECONDARY_BACKGROUND_ACTIVE"],
        DEPRECATED_TEXT_INPUT_BORDER_HOVER: ["INPUT_BORDER_ACTIVE"],
        DEPRECATED_TEXT_INPUT_BORDER_DISABLED: ["INPUT_BORDER_DEFAULT"],
        BACKGROUND_MODIFIER_ACCEPT: ["CONTROL_CONNECTED_BACKGROUND_DEFAULT"],
        BACKGROUND_MODIFIER_ACCEPT_HOVER: ["CONTROL_CONNECTED_BACKGROUND_ACTIVE"],
        CONTROL_EXPRESSIVE_BACKGROUND_ACTIVE: ["CONTROL_EXPRESSIVE_BACKGROUND_DEFAULT"]
    };
    // Keys mobile Discord stopped reading long before themes were written for it: the plain key always wins over them, and
    // they only fill in when a theme doesn't set it. A theme that sets both BACKGROUND_PRIMARY and CHAT_BACKGROUND or
    // BACKGROUND_MOBILE_SECONDARY looked like the plain key in Revenge, which colors by exact name; the variants mostly
    // repeat it, and where they don't (Pyontheme's near-black #0f0e18 and #161621) its own screenshots never show them.
    const LEGACY_ALIAS_VARIANT = {BACKGROUND_MOBILE_PRIMARY:1, BACKGROUND_MOBILE_SECONDARY:1, BG_BASE_PRIMARY:1, BG_BASE_SECONDARY:1, BG_BASE_TERTIARY:1, HOME_BACKGROUND:1, CHAT_BACKGROUND:1,
        INFO_POSITIVE_TEXT:1, INFO_WARNING_TEXT:1, INFO_DANGER_TEXT:1, INFO_HELP_TEXT:1, BUTTON_SECONDARY_BACKGROUND_HOVER:1, BUTTON_OUTLINE_PRIMARY_BACKGROUND_ACTIVE:1,
        DEPRECATED_TEXT_INPUT_BORDER_HOVER:1, DEPRECATED_TEXT_INPUT_BORDER_DISABLED:1, REDESIGN_ACTIVITY_CARD_BACKGROUND:1, BG_SURFACE_OVERLAY_TMP:1,
        REDESIGN_BUTTON_ACTIVE_PRESSED_BACKGROUND:1, CONTROL_EXPRESSIVE_BACKGROUND_ACTIVE:1};
    // Chat surface tokens that take a theme's background.color.
    const CHAT_SURFACE_TOKENS = [
        "CHANNEL_BACKGROUND_DEFAULT",
        "STANDALONE_CHANNEL_CONTENT_BACKGROUND",
        "BACKGROUND_BASE_LOWER",
        "PANEL_BG",
        "MOBILE_TYPING_INDICATOR_BACKGROUND_DEFAULT",
        "MOBILE_KEYBOARD_GAP_BACKGROUND"
    ];
    // What sits between a theme's wallpaper and the messages: ChatView (10364) hands its "chat" style
    // ({backgroundColor:CHANNEL_BACKGROUND_DEFAULT}) to the native message list, the view Revenge finds by
    // HACK_fixModalInteraction. Nothing else in 352.17 reads that token (the other two exist only in the table), so
    // making it see-through shows the wallpaper without turning sheets, modals and settings (BACKGROUND_BASE_LOWER,
    // PANEL_BG) see-through too.
    const CHAT_WALLPAPER_TOKENS = ["CHANNEL_BACKGROUND_DEFAULT", "MOBILE_TYPING_INDICATOR_BACKGROUND_DEFAULT", "MOBILE_KEYBOARD_GAP_BACKGROUND"];
    // Maps Vendetta Theme Plus (plus.icons) status keys to Discord's RawColors (591) and SemanticColors (589) tokens.
    const PLUS_STATUS_ICON_MAP = {
        StatusOnline: {raw:["GREEN_360"], sem:["STATUS_ONLINE", "ICON_STATUS_ONLINE", "TEXT_STATUS_ONLINE"]},
        StatusMobileOnline: {raw:["GREEN_360"], sem:["STATUS_ONLINE", "ICON_STATUS_ONLINE"]},
        StatusIdle: {raw:["YELLOW_300"], sem:["ICON_STATUS_IDLE", "TEXT_STATUS_IDLE"]},
        StatusDND: {raw:["RED_400"], sem:["ICON_STATUS_DND", "TEXT_STATUS_DND"]},
        StatusOffline: {raw:["PRIMARY_400"], sem:["ICON_STATUS_OFFLINE", "TEXT_STATUS_OFFLINE"]},
        StatusStreaming: {raw:["PLATFORM_TWITCH"], sem:[]}
    };
    // Maps Discord's Neutral & Plum raw tokens to the corresponding legacy Primary / Brand / Neutral shades
    // so themes that mainly customize rawColors (PRIMARY_600..800, PRIMARY_100..400, BRAND_500, etc.) also
    // theme Discord 352.17's Mana Neutral/Blurple palette without any runtime indirection.
    // For every semantic token Discord has moved off the legacy palettes (PRIMARY, PLUM, BRAND, WHITE, BLACK) onto
    // NEUTRAL / OPACITY / BLURPLE, the legacy raw color it last read in each slot and the opacity it read it at, in
    // THEME_SLOTS order: [raw, opacity] x 4, null where there is none. A theme that recolors PRIMARY_600 then recolors
    // exactly the tokens PRIMARY_600 used to color, so cards stay lighter than the page under them, as the author saw.
    // Generated by scripts/hbc/legacy_colors.py from Discord's own tables over time.
    const LEGACY_TOKEN_RAWS = {
        ACTIVITY_TIMEBAR_PROGRESS_BACKGROUND:["WHITE", 1, "PRIMARY_860", 1, "PLUM_1", 1, "PLUM_3", 1],
        APP_FRAME_BORDER:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "PLUM_11", 0.24],
        BACKGROUND_APP_LAUNCHER_CARD_DEFAULT:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        BACKGROUND_APP_LAUNCHER_ROW_DEFAULT:["PRIMARY_600", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        BACKGROUND_BASE_LOW:["PRIMARY_600", 1, "WHITE", 1, "PLUM_20", 1, "BLACK", 1],
        BACKGROUND_BASE_LOWER:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        BACKGROUND_BASE_LOWEST:["PRIMARY_660", 1, "PRIMARY_160", 1, "PLUM_23", 1, "BLACK", 1],
        BACKGROUND_BRAND:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        BACKGROUND_MOD_MUTED:["PRIMARY_500", 0.3, "PRIMARY_400", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.16],
        BACKGROUND_MOD_NORMAL:["PRIMARY_500", 0.16, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.2],
        BACKGROUND_MOD_STRONG:["PRIMARY_500", 0.54, "PRIMARY_400", 0.24, "PLUM_11", 0.24, "PLUM_11", 0.18],
        BACKGROUND_MOD_SUBTLE:["PRIMARY_500", 0.48, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.12],
        BACKGROUND_SCRIM:["BLACK", 0.7, "BLACK", 0.54, "BLACK", 0.7, "PLUM_19", 0.75],
        BACKGROUND_SCRIM_LIGHTBOX:["BLACK", 0.92, "BLACK", 0.92, "BLACK", 0.92, "BLACK", 0.92],
        BACKGROUND_SURFACE_HIGH:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        BACKGROUND_SURFACE_HIGHEST:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        BACKGROUND_VOICE_MUTED:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        BADGE_BACKGROUND_BRAND:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        BADGE_BACKGROUND_DEFAULT:["PRIMARY_500", 0.16, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.2],
        BADGE_TEXT_DEFAULT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        BORDER_MUTED:["WHITE", 0.03, "BLACK", 0.04, "PLUM_11", 0.06, "PLUM_11", 0.08],
        BORDER_STRONG:["WHITE", 0.16, "BLACK", 0.16, "PLUM_11", 0.22, "PLUM_11", 0.24],
        BORDER_SUBTLE:["WHITE", 0.08, "BLACK", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.14],
        BORDER_VOICE_MUTED:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CARD_BACKGROUND_DEFAULT:["PRIMARY_600", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        CARD_BORDER_DEFAULT:["WHITE", 0.08, "BLACK", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.14],
        CARD_MUTED_BG:["PRIMARY_500", 0.3, "PRIMARY_400", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.16],
        CARD_MUTED_PRESSED_BG:["PRIMARY_500", 0.48, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.12],
        CARD_SECONDARY_BACKGROUND_ACTIVE:["PRIMARY_645", 1, "PRIMARY_160", 1, "PLUM_21", 1, "PLUM_26", 1],
        CARD_SECONDARY_BACKGROUND_DEFAULT:["PRIMARY_630", 1, "WHITE", 1, "PLUM_19", 1, "PLUM_25", 1],
        CARD_SECONDARY_BG:["PRIMARY_630", 1, "WHITE", 1, "PLUM_19", 1, "PLUM_25", 1],
        CHANNELS_DEFAULT:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_9", 1, "PLUM_9", 1],
        CHANNEL_BACKGROUND_DEFAULT:["PRIMARY_600", 1, "WHITE", 1, "PLUM_20", 1, "BLACK", 1],
        CHANNEL_ICON:["PRIMARY_400", 1, "PRIMARY_430", 1, "PLUM_10", 1, "PLUM_10", 1],
        CHAT_BANNER_BG:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        CHAT_BORDER:["PRIMARY_700", 1, "PRIMARY_200", 1, "PLUM_20", 1, "PLUM_20", 1],
        CHAT_INPUT_ACTION_BUTTON_BACKGROUND:["PRIMARY_660", 1, "BLACK", 0.08, "PLUM_11", 0.12, "BRAND_300", 0.1],
        CHAT_INPUT_ACTION_BUTTON_ICON_DEFAULT_TINT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        CHAT_INPUT_ACTION_ICON_ACTIVE_TINT:["BRAND_360", 1, "BRAND_530", 1, "BRAND_360", 1, "BRAND_400", 1],
        CHAT_INPUT_BACKGROUND:["PRIMARY_700", 1, "BLACK", 0.08, "PLUM_11", 0.12, "BRAND_300", 0.1],
        CHAT_INPUT_ICON_DEFAULT_TINT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        CHAT_INPUT_SEND_BUTTON_ACTIVE_BACKGROUND:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        CHAT_INPUT_SEND_BUTTON_ICON_ACTIVE_TINT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CHECKBOX_BACKGROUND_SELECTED_DEFAULT:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        CHECKBOX_BORDER_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        CHECKBOX_BORDER_SELECTED_DEFAULT:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        CHECKBOX_ICON_ACTIVE:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CONTEXT_MENU_BACKDROP_BACKGROUND:["BLACK", 0.7, "BLACK", 0.54, "BLACK", 0.7, null, 0],
        CONTROL_CONNECTED_TEXT_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CONTROL_CRITICAL_PRIMARY_TEXT_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CONTROL_CRITICAL_SECONDARY_BACKGROUND_ACTIVE:["PRIMARY_500", 0.54, "PRIMARY_400", 0.24, "PLUM_11", 0.24, "PLUM_11", 0.18],
        CONTROL_CRITICAL_SECONDARY_BACKGROUND_DEFAULT:["PRIMARY_500", 0.48, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.12],
        CONTROL_CRITICAL_SECONDARY_BORDER_ACTIVE:["WHITE", 0.03, "BLACK", 0.04, "PLUM_11", 0.06, "PLUM_11", 0.08],
        CONTROL_CRITICAL_SECONDARY_BORDER_DEFAULT:["WHITE", 0.03, "BLACK", 0.04, "PLUM_11", 0.06, "PLUM_11", 0.08],
        CONTROL_ICON_ONLY_BACKGROUND_ACTIVE:["PRIMARY_500", 0.54, "PRIMARY_400", 0.24, "PLUM_11", 0.24, "PLUM_11", 0.18],
        CONTROL_ICON_ONLY_ICON_ACTIVE:["PRIMARY_130", 1, "PRIMARY_860", 1, "PLUM_4", 1, "PLUM_5", 1],
        CONTROL_ICON_ONLY_ICON_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_9", 1, "PLUM_9", 1],
        CONTROL_OVERLAY_PRIMARY_BACKGROUND_ACTIVE:["PRIMARY_230", 1, "PRIMARY_230", 1, "PLUM_4", 1, "PLUM_4", 1],
        CONTROL_OVERLAY_PRIMARY_BACKGROUND_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CONTROL_OVERLAY_PRIMARY_BORDER_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CONTROL_OVERLAY_PRIMARY_TEXT_DEFAULT:["PRIMARY_860", 1, "PRIMARY_860", 1, "PLUM_25", 1, "PLUM_25", 1],
        CONTROL_OVERLAY_SECONDARY_BACKGROUND_ACTIVE:["BLACK", 0.64, "BLACK", 0.64, "BLACK", 0.64, "BLACK", 0.64],
        CONTROL_OVERLAY_SECONDARY_BACKGROUND_DEFAULT:["BLACK", 0.54, "BLACK", 0.54, "BLACK", 0.54, "BLACK", 0.54],
        CONTROL_OVERLAY_SECONDARY_BORDER_DEFAULT:["BLACK", 0.54, "BLACK", 0.54, "BLACK", 0.54, "BLACK", 0.54],
        CONTROL_OVERLAY_SECONDARY_TEXT_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CONTROL_PRIMARY_BACKGROUND_ACTIVE:["BRAND_560", 1, "BRAND_560", 1, "BRAND_560", 1, "BRAND_560", 1],
        CONTROL_PRIMARY_BACKGROUND_DEFAULT:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        CONTROL_PRIMARY_BORDER_ACTIVE:["BRAND_560", 1, "BRAND_560", 1, "BRAND_560", 1, "BRAND_560", 1],
        CONTROL_PRIMARY_BORDER_DEFAULT:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        CONTROL_PRIMARY_TEXT_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        CONTROL_SECONDARY_BACKGROUND_ACTIVE:["PRIMARY_500", 1, "PRIMARY_130", 1, "PLUM_13", 1, "PLUM_15", 1],
        CONTROL_SECONDARY_BACKGROUND_DEFAULT:["PRIMARY_460", 1, "WHITE", 1, "PLUM_15", 1, "PLUM_17", 1],
        CONTROL_SECONDARY_BORDER_ACTIVE:["WHITE", 0.03, "BLACK", 0.04, "PLUM_11", 0.06, "PLUM_11", 0.08],
        CONTROL_SECONDARY_BORDER_DEFAULT:["WHITE", 0.08, "BLACK", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.14],
        CONTROL_SECONDARY_TEXT_DEFAULT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        CUSTOM_STATUS_BUBBLE_BG:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        EMBED_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_18", 1, "PLUM_23", 1],
        EMBED_BACKGROUND_ALTERNATE:["PRIMARY_600", 1, "PRIMARY_200", 1, "PLUM_18", 1, "PLUM_23", 1],
        GUILD_FOLDER_BACKGROUND:["PRIMARY_500", 0.3, "PRIMARY_400", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.16],
        GUILD_PROFILE_BANNER_BACKGROUND_DEFAULT:["PRIMARY_660", 1, null, 0, "PLUM_23", 1, "BLACK", 1],
        ICON_DEFAULT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        ICON_MUTED:["PRIMARY_400", 1, "PRIMARY_400", 1, "PLUM_11", 1, "PLUM_12", 1],
        ICON_STATUS_OFFLINE:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_9", 1, "PLUM_9", 1],
        ICON_STRONG:["PRIMARY_130", 1, "PRIMARY_860", 1, "PLUM_4", 1, "PLUM_5", 1],
        ICON_SUBTLE:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_9", 1, "PLUM_9", 1],
        INPUT_BACKGROUND_DEFAULT:["PRIMARY_700", 1, "BLACK", 0.08, "PLUM_24", 0.85, "BRAND_300", 0.1],
        INPUT_BORDER_ACTIVE:["WHITE", 0.16, "BLACK", 0.16, "PLUM_11", 0.22, "PLUM_11", 0.24],
        INPUT_BORDER_DEFAULT:["PLUM_11", 0.32, "PLUM_11", 0.32, "PLUM_11", 0.32, "PLUM_11", 0.32],
        INPUT_ICON_DEFAULT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        INPUT_PLACEHOLDER_TEXT_DEFAULT:["PRIMARY_400", 1, "PRIMARY_460", 1, "PLUM_10", 1, "PLUM_9", 1],
        INPUT_TEXT_DEFAULT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        INPUT_TEXT_ERROR_DEFAULT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        INTERACTIVE_ACCENT_BACKGROUND_DEFAULT:["PRIMARY_500", 0.48, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.12],
        INTERACTIVE_BACKGROUND_ACTIVE:["PRIMARY_500", 0.48, "PRIMARY_400", 0.2, "PLUM_13", 0.48, "PLUM_13", 0.48],
        INTERACTIVE_BACKGROUND_HOVER:["PRIMARY_500", 0.3, "PRIMARY_400", 0.16, "PLUM_13", 0.3, "PLUM_13", 0.3],
        INTERACTIVE_BACKGROUND_SELECTED:["PRIMARY_500", 0.6, "PRIMARY_400", 0.24, "PLUM_13", 0.6, "PLUM_13", 0.6],
        INTERACTIVE_ICON_ACTIVE:["WHITE", 1, "PRIMARY_860", 1, "PLUM_1", 1, "PLUM_3", 1],
        INTERACTIVE_ICON_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        INTERACTIVE_ICON_HOVER:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_4", 1, "PLUM_4", 1],
        INTERACTIVE_TEXT_ACTIVE:["WHITE", 1, "PRIMARY_860", 1, "PLUM_1", 1, "PLUM_3", 1],
        INTERACTIVE_TEXT_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        INTERACTIVE_TEXT_HOVER:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_4", 1, "PLUM_4", 1],
        KEYWORD_HIGHLIGHT_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        MENTION_BACKGROUND:["BRAND_500", 0.3, "BRAND_500", 0.15, "BRAND_500", 0.5, "BRAND_500", 0.5],
        MENTION_FOREGROUND:["BRAND_260", 1, "BRAND_560", 1, "BRAND_230", 1, "BRAND_230", 1],
        MESSAGES_ITEM_CHANNEL_TEXT_DEFAULT:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_10", 1, "PLUM_10", 1],
        MESSAGE_BACKGROUND_HOVER:["PRIMARY_900", 0.06, "PRIMARY_900", 0.03, "PLUM_21", 1, "PLUM_21", 1],
        MESSAGE_HIGHLIGHT_BACKGROUND_DEFAULT:["BRAND_360", 0.08, "BRAND_360", 0.1, "BRAND_360", 0.08, "BRAND_360", 0.08],
        MESSAGE_HIGHLIGHT_BACKGROUND_HOVER:["BRAND_360", 0.06, "BRAND_360", 0.2, "BRAND_360", 0.06, "BRAND_360", 0.06],
        MOBILE_ACTIONSHEET_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_ACTIONSHEET_GRADIENT_BACKGROUND_DEFAULT:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_ALERT_BACKGROUND_DEFAULT:["PRIMARY_600", 1, "WHITE", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_CHANNEL_ITEM_BACKGROUND_SELECTED:["PRIMARY_500", 0.3, "PRIMARY_400", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.16],
        MOBILE_CHATINPUT_BACKGROUND_ACTIVE:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_CHATINPUT_BACKGROUND_DEFAULT:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_CHATINPUT_BORDER_ACTIVE:["WHITE", 0.08, "BLACK", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.14],
        MOBILE_CHATINPUT_BORDER_DEFAULT:["WHITE", 0.08, "BLACK", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.14],
        MOBILE_COACHMARK_BACKGROUND_DEFAULT:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_COACHMARK_BORDER_DEFAULT:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_COMMAND_BAR_BACKGROUND:["PRIMARY_700", 1, "PRIMARY_230", 1, "PRIMARY_700", 1, "PRIMARY_700", 1],
        MOBILE_COMMAND_BAR_DIVIDER:["PRIMARY_800", 1, "PRIMARY_300", 1, "PRIMARY_800", 1, "PRIMARY_800", 1],
        MOBILE_COMMAND_CATEGORIES_BACKGROUND:["PRIMARY_660", 1, "PRIMARY_160", 1, "PLUM_23", 1, "BLACK", 1],
        MOBILE_EMBED_BACKGROUND_DEFAULT:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        MOBILE_EMOJI_BUTTON_BACKGROUND:["PRIMARY_500", 0.54, "PRIMARY_400", 0.24, "PLUM_11", 0.24, "PLUM_11", 0.18],
        MOBILE_EXPRESSION_PICKER_BACKGROUND_DEFAULT:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_FLOATINGBAR_BACKGROUND:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_FLOATINGBAR_BACKGROUND_HIGHER:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_FLOATINGBAR_BACKGROUND_NAMEPLATE:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_FLOATINGBAR_BACKGROUND_SCRIM:["PRIMARY_600", 1, "WHITE", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_FLOATING_ACCESSORY_BACKGROUND:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        MOBILE_FLOATING_ACCESSORY_BORDER:["WHITE", 0.08, "BLACK", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.14],
        MOBILE_GUILDBAR_ICON_BACKGROUND_DEFAULT:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        MOBILE_GUILDBAR_ICON_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        MOBILE_HEADER_BORDER:["WHITE", 0.08, "BLACK", 0.08, "PLUM_11", 0.12, "PLUM_11", 0.14],
        MOBILE_HEADER_ICON_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        MOBILE_KEYBOARD_GAP_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_KEYBOARD_PANEL_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_SEARCHBAR_GRADIENT_BACKGROUND:["PRIMARY_660", 1, "PRIMARY_160", 1, "PLUM_23", 1, "BLACK", 1],
        MOBILE_SEGMENTED_CONTROL_BACKGROUND:["PRIMARY_700", 1, "BLACK", 0.08, "PLUM_24", 0.85, "BRAND_300", 0.1],
        MOBILE_SEGMENTED_CONTROL_INDICATOR_BACKGROUND:["PRIMARY_645", 1, "WHITE", 1, "PLUM_16", 1, "PLUM_17", 1],
        MOBILE_TEXT_HEADING_PRIMARY:["PRIMARY_130", 1, "PRIMARY_860", 1, "PLUM_3", 1, "PLUM_2", 1],
        MOBILE_THREAD_EMBED_BACKGROUND:["PRIMARY_500", 0.48, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.12],
        MOBILE_TOAST_BACKGROUND_DEFAULT:["PRIMARY_800", 1, "WHITE", 1, "PLUM_17", 1, "PLUM_19", 1],
        MOBILE_TYPING_INDICATOR_BACKGROUND_DEFAULT:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        MOBILE_UNREADBAR_TEXT_DEFAULT:["BRAND_360", 1, "BRAND_530", 1, "BRAND_360", 1, "BRAND_400", 1],
        MOBILE_VOICE_MESSAGE_RECORDING_SPINNER_COLOR:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        MOBILE_VOICE_MESSAGE_RECORDING_WAVEFORM_BAR_BACKGROUND:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        MOBILE_VOICE_PANEL_BACKGROUND:["PRIMARY_660", 1, "PRIMARY_160", 1, "PLUM_23", 1, "BLACK", 1],
        MOBILE_VOICE_PANEL_BADGE_BACKGROUND:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        MODAL_BACKGROUND:["PRIMARY_600", 1, "WHITE", 1, "PLUM_16", 1, "PLUM_16", 1],
        MODAL_FOOTER_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_17", 1, "PLUM_17", 1],
        PANEL_BG:["PRIMARY_600", 1, "WHITE", 1, "PLUM_20", 1, "PLUM_24", 1],
        PROGRESSBAR_INDICATOR_BACKGROUND:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        PROGRESSBAR_TRACK_BACKGROUND:["PRIMARY_500", 0.54, "PRIMARY_400", 0.24, "PLUM_11", 0.24, "PLUM_11", 0.18],
        RADIO_BORDER_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        REACTION_BACKGROUND_DEFAULT:["PRIMARY_500", 0.54, "PRIMARY_400", 0.24, "PLUM_11", 0.24, "PLUM_11", 0.18],
        REACTION_BACKGROUND_REACTED_DEFAULT:["BRAND_500", 0.15, "BRAND_500", 0.15, "BRAND_500", 0.15, "BRAND_500", 0.15],
        REACTION_BORDER_DEFAULT:["WHITE", 0.16, "BLACK", 0.16, "PLUM_11", 0.22, "PLUM_11", 0.24],
        REACTION_BORDER_REACTED_DEFAULT:["BRAND_560", 1, "BRAND_560", 1, "BRAND_560", 1, "BRAND_560", 1],
        REACTION_TEXT_ACTIVE:["WHITE", 1, "PRIMARY_860", 1, "PLUM_1", 1, "PLUM_3", 1],
        REACTION_TEXT_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        REACTION_TEXT_HOVER:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_4", 1, "PLUM_4", 1],
        REACTION_TEXT_REACTED_DEFAULT:["BRAND_200", 1, "BRAND_560", 1, "BRAND_200", 1, "BRAND_200", 1],
        REDESIGN_BUTTON_TERTIARY_BACKGROUND:["PRIMARY_660", 1, "BLACK", 0.08, "PLUM_11", 0.12, "BRAND_300", 0.1],
        REDESIGN_BUTTON_TERTIARY_PRESSED_BACKGROUND:["PRIMARY_560", 1, "BLACK", 0.16, "PLUM_11", 0.2, "PLUM_11", 0.2],
        REDESIGN_BUTTON_TERTIARY_TEXT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        REDESIGN_CHANNEL_NAME_MUTED_TEXT:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_10", 1, "PLUM_10", 1],
        REDESIGN_CHANNEL_NAME_TEXT:["PRIMARY_130", 1, "PRIMARY_860", 1, "PLUM_3", 1, "PLUM_2", 1],
        REDESIGN_CHAT_INPUT_BACKGROUND:[null, 0, null, 0, null, 0, "BRAND_300", 0.1],
        SHARE_CHAT_INPUT_BACKGROUND:["PRIMARY_700", 1, "BLACK", 0.08, "PLUM_11", 0.12, "BRAND_300", 0.1],
        SPINE_DEFAULT:["PRIMARY_530", 1, "PRIMARY_430", 1, "PLUM_15", 1, "PLUM_17", 1],
        SPOILER_HIDDEN_BACKGROUND:["PRIMARY_700", 1, "PRIMARY_200", 1, "PLUM_14", 1, "PLUM_14", 1],
        STAGE_CARD_PILL_BG:["PRIMARY_630", 1, "WHITE", 1, "PLUM_19", 1, "PLUM_25", 1],
        STANDALONE_CHANNEL_CONTENT_BACKGROUND:["PRIMARY_600", 1, "WHITE", 1, "PLUM_20", 1, "BLACK", 1],
        STANDALONE_CHANNEL_HEADER_BORDER:["WHITE", 0.16, "BLACK", 0.16, "PLUM_11", 0.22, "PLUM_11", 0.24],
        SWITCH_BACKGROUND_DEFAULT:["PRIMARY_500", 0.16, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.2],
        SWITCH_BACKGROUND_SELECTED_DEFAULT:["BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1, "BRAND_500", 1],
        SWITCH_BORDER_DEFAULT:["PRIMARY_500", 0.16, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.2],
        SWITCH_BORDER_SELECTED_DEFAULT:["PRIMARY_500", 0.16, "PRIMARY_400", 0.16, "PLUM_11", 0.16, "PLUM_11", 0.2],
        SWITCH_THUMB_BACKGROUND_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        SWITCH_THUMB_BACKGROUND_SELECTED_DEFAULT:["WHITE", 1, "WHITE", 1, "WHITE", 1, "WHITE", 1],
        TABLEROW_BACKGROUND_DEFAULT:["PRIMARY_600", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        TABLEROW_BACKGROUND_PRESSED:["PRIMARY_645", 1, "PRIMARY_160", 1, "PLUM_19", 1, "PLUM_25", 1],
        TABLEROW_ICON_COLOR_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        TAB_BAR_BACKGROUND:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        TAB_LABEL_TEXT_DEFAULT:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_6", 1, "PLUM_6", 1],
        TAB_LABEL_TEXT_FOCUSED:["WHITE", 1, "PRIMARY_860", 1, "PLUM_1", 1, "PLUM_3", 1],
        TEXT_BRAND:["BRAND_360", 1, "BRAND_530", 1, "BRAND_360", 1, "BRAND_400", 1],
        TEXT_DEFAULT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        TEXT_MUTED:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_10", 1, "PLUM_10", 1],
        TEXT_STATUS_OFFLINE:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_9", 1, "PLUM_9", 1],
        TEXT_STRONG:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        TEXT_SUBTLE:["PRIMARY_330", 1, "PRIMARY_500", 1, "PLUM_9", 1, "PLUM_8", 1],
        USER_PROFILE_ABOUT_ME_HEADING_TEXT:["PRIMARY_230", 1, "PRIMARY_600", 1, "PLUM_6", 1, "PLUM_4", 1],
        USER_PROFILE_CONTAINER_BACKGROUND:["PRIMARY_800", 1, "WHITE", 1, "PLUM_18", 1, "PLUM_23", 1],
        USER_PROFILE_GRADIENT_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        VOICE_CHANNEL_USER_LIMIT_ACCENT_BACKGROUND:["PRIMARY_660", 1, "PRIMARY_160", 1, "PLUM_23", 1, "BLACK", 1],
        VOICE_CHANNEL_USER_LIMIT_BACKGROUND:["PRIMARY_630", 1, "PRIMARY_130", 1, "PLUM_20", 1, "BLACK", 1],
        VOICE_CHANNEL_USER_LIMIT_ICON:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_9", 1, "PLUM_9", 1],
        VOICE_CHANNEL_USER_LIMIT_TEXT:["PRIMARY_360", 1, "PRIMARY_460", 1, "PLUM_9", 1, "PLUM_9", 1]
    };
    // Old theme files write WHITE and BLACK under either name.
    const LEGACY_RAW_RE = /^(PRIMARY|PLUM|BRAND)_\d|^(WHITE|BLACK)/;
    // Where each slot (THEME_SLOTS order) looks for a legacy raw: its own list, then the other dark slots'. Light only
    // reads its own: a dark palette there would turn it dark.
    const LEGACY_SLOT_ORDER = [[0, 2, 3], [1], [2, 0, 3], [3, 2, 0]];
    const LEGACY_RAW_OTHER_NAME = {WHITE:"WHITE_500", BLACK:"BLACK_500"};
    const LEGACY_RAW_BRIDGES = [
        ["NEUTRAL_100", ["PLUM_24", "PLUM_23", "PRIMARY_830", "PRIMARY_800", "BLACK"]],
        ["NEUTRAL_96", ["PLUM_23", "PLUM_22", "PRIMARY_800", "PRIMARY_730"]],
        ["NEUTRAL_92", ["PLUM_22", "PLUM_20", "PRIMARY_730", "PRIMARY_700"]],
        ["NEUTRAL_88", ["PLUM_20", "PLUM_19", "PRIMARY_700", "PRIMARY_660"]],
        ["NEUTRAL_86", ["PLUM_20", "PLUM_18", "PRIMARY_600", "PRIMARY_630"]],
        ["NEUTRAL_82", ["PLUM_19", "PLUM_17", "PRIMARY_630", "PRIMARY_660"]],
        ["NEUTRAL_79", ["PLUM_18", "PLUM_17", "PRIMARY_630", "PRIMARY_660", "PRIMARY_600"]],
        ["NEUTRAL_76", ["PLUM_17", "PLUM_16", "PRIMARY_660", "PRIMARY_630"]],
        ["NEUTRAL_73", ["PLUM_16", "PLUM_15", "PRIMARY_660", "PRIMARY_700"]],
        ["NEUTRAL_69", ["PRIMARY_600", "PLUM_18"]],
        ["NEUTRAL_66", ["PRIMARY_630", "PLUM_17"]],
        ["NEUTRAL_64", ["PRIMARY_630", "PRIMARY_660", "PLUM_16"]],
        ["NEUTRAL_60", ["PRIMARY_560", "PRIMARY_600", "PLUM_15"]],
        ["NEUTRAL_35", ["PLUM_11", "PLUM_10", "PRIMARY_360", "PRIMARY_400"]],
        ["NEUTRAL_31", ["PLUM_11", "PRIMARY_400"]],
        ["NEUTRAL_29", ["PLUM_10", "PLUM_11", "PRIMARY_360", "PRIMARY_400"]],
        ["NEUTRAL_23", ["PLUM_9", "PLUM_10", "PRIMARY_330", "PRIMARY_360"]],
        ["NEUTRAL_16", ["PRIMARY_300", "PLUM_9"]],
        ["NEUTRAL_12", ["PLUM_6", "PRIMARY_200", "PRIMARY_100"]],
        ["NEUTRAL_10", ["PLUM_6", "PLUM_3", "PRIMARY_100", "PRIMARY_200"]],
        ["NEUTRAL_8", ["PLUM_6", "PRIMARY_200"]],
        ["NEUTRAL_5", ["PLUM_4", "PLUM_3", "PRIMARY_200", "PRIMARY_100"]],
        ["NEUTRAL_4", ["PRIMARY_160", "PRIMARY_200", "PLUM_3"]],
        ["NEUTRAL_2", ["PLUM_3", "PRIMARY_100", "WHITE_500", "WHITE"]],
        ["NEUTRAL_1", ["PRIMARY_100", "WHITE_500", "WHITE"]],
        ["BLURPLE_50", ["BRAND_500", "BRAND_560"]],
        ["BLURPLE_36", ["BRAND_360", "BRAND_500"]],
        ["BLURPLE_26", ["BRAND_260", "BRAND_360"]],
        ["BLURPLE_19", ["BRAND_260", "BRAND_360", "BRAND_500"]],
        ["BLUE_NEW_37", ["BLUE_345", "BLUE_330", "BRAND_260"]]
    ];
    const THEME_BG_WRAP_STYLE = {flex:1, overflow:"hidden", backgroundColor:"#0e0f12"};
    const THEME_BG_LAYER_STYLE = {position:"absolute", top:0, left:0, right:0, bottom:0};
    const customThemes = {
        rawTable:null, origRaw:null, semTable:null, origSem:null, expTable:null, origExp:null, themeStore:null, themeContextMod:null,
        list:[], active:"", loaded:false, loading:false, installing:false, error:"", revision:0, editCounter:0, appliedKey:""
    };
    function parseAlphaValue(rawAlpha) {
        if (rawAlpha === undefined || rawAlpha === null || rawAlpha === "") return 1;
        const s = String(rawAlpha).trim();
        const a = s.endsWith("%") ? parseFloat(s) / 100 : parseFloat(s);
        if (!Number.isFinite(a)) return null;
        return Math.max(0, Math.min(1, a));
    }
    // Accepts #rgb, #rgba, #rrggbb, #rrggbbaa (with or without leading # for 6/8-digit hex), or
    // rgb()/rgba()/hsl()/hsla() strings and converts them to {hex:"#rrggbb", opacity:0..1} once at theme compile
    // time so Discord's chroma/color tables never see malformed strings.
    // Themes repeat the same few dozen colors hundreds of times; each distinct string is parsed once. Results are
    // frozen because callers share them.
    const parsedColorCache = new Map();
    function parseThemeColor(value) {
        if (typeof value !== "string") return null;
        let hit = parsedColorCache.get(value);
        if (hit !== undefined) return hit;
        hit = parseThemeColorUncached(value);
        if (hit) Object.freeze(hit);
        if (parsedColorCache.size > 4096) parsedColorCache.clear();
        parsedColorCache.set(value, hit);
        return hit;
    }
    const HEX6_CLEAN_RE = /^#[0-9a-f]{6}$/;
    const HEX8_CLEAN_RE = /^#[0-9a-f]{8}$/;
    const WHITESPACE_RE = /\s/;
    function parseThemeColorUncached(value) {
        const len = value.length;
        if (len === 7 && value.charCodeAt(0) === 35 && HEX6_CLEAN_RE.test(value)) return {hex:value, opacity:1};
        if (len === 9 && value.charCodeAt(0) === 35 && HEX8_CLEAN_RE.test(value)) {
            const aFast = parseInt(value.slice(7, 9), 16) / 255;
            return {hex:value.slice(0, 7), opacity:Math.round(aFast * 10000) / 10000};
        }
        const s = value.trim();
        if (!s) return null;
        // Hex and keywords never contain spaces, so a value that a theme author wrapped across lines
        // ("#66006\n\n64d") or wrote as "#transparent" still reads as the color they meant.
        const compact = WHITESPACE_RE.test(s) ? s.replace(/\s+/g, "") : s;
        if (/^#?transparent$/i.test(compact)) return {hex:"#000000", opacity:0};
        let m = /^#([0-9a-f]{3,8})$/i.exec(compact) || /^([0-9a-f]{6}|[0-9a-f]{8})$/i.exec(compact);
        if (m) {
            const hex = m[1].toLowerCase();
            if (hex.length === 3) return {hex:"#" + hex[0] + hex[0] + hex[1] + hex[1] + hex[2] + hex[2], opacity:1};
            if (hex.length === 4) {
                const a = parseInt(hex[3] + hex[3], 16) / 255;
                return {hex:"#" + hex[0] + hex[0] + hex[1] + hex[1] + hex[2] + hex[2], opacity:Math.round(a * 10000) / 10000};
            }
            if (hex.length === 6) return {hex:"#" + hex, opacity:1};
            if (hex.length === 8) {
                const a = parseInt(hex.slice(6, 8), 16) / 255;
                return {hex:"#" + hex.slice(0, 6), opacity:Math.round(a * 10000) / 10000};
            }
            return null;
        }
        m = /^rgba?\(\s*([0-9.]+%?)\s*(?:,\s*|\s+)([0-9.]+%?)\s*(?:,\s*|\s+)([0-9.]+%?)(?:\s*[,/]\s*([0-9.]+%?))?\s*\)$/i.exec(s);
        if (m) {
            const chan = part => {
                const v = part.endsWith("%") ? parseFloat(part) * 2.55 : parseFloat(part);
                return Math.max(0, Math.min(255, Math.round(v))).toString(16).padStart(2, "0");
            };
            const a = parseAlphaValue(m[4]);
            if (a === null) return null;
            return {hex:"#" + chan(m[1]) + chan(m[2]) + chan(m[3]), opacity:Math.round(a * 10000) / 10000};
        }
        m = /^hsla?\(\s*(-?[0-9.]+)(?:deg)?\s*(?:,\s*|\s+)([0-9.]+)%\s*(?:,\s*|\s+)([0-9.]+)%(?:\s*[,/]\s*([0-9.]+%?))?\s*\)$/i.exec(s);
        if (m) {
            const h = (((parseFloat(m[1]) % 360) + 360) % 360) / 360;
            const sat = Math.max(0, Math.min(1, parseFloat(m[2]) / 100));
            const lig = Math.max(0, Math.min(1, parseFloat(m[3]) / 100));
            const a = parseAlphaValue(m[4]);
            if (a === null) return null;
            const q = lig < 0.5 ? lig * (1 + sat) : lig + sat - lig * sat;
            const p = 2 * lig - q;
            const hue2rgb = t => {
                if (t < 0) t += 1;
                if (t > 1) t -= 1;
                if (t < 1 / 6) return p + (q - p) * 6 * t;
                if (t < 1 / 2) return q;
                if (t < 2 / 3) return p + (q - p) * (2 / 3 - t) * 6;
                return p;
            };
            const toHex = c => Math.max(0, Math.min(255, Math.round(c * 255))).toString(16).padStart(2, "0");
            const r = sat === 0 ? lig : hue2rgb(h + 1 / 3);
            const g = sat === 0 ? lig : hue2rgb(h);
            const b = sat === 0 ? lig : hue2rgb(h - 1 / 3);
            return {hex:"#" + toHex(r) + toHex(g) + toHex(b), opacity:Math.round(a * 10000) / 10000};
        }
        return null;
    }
    function formatThemeColor(parsed) {
        return parsed.opacity < 1 ? parsed.hex + Math.round(parsed.opacity * 255).toString(16).padStart(2, "0") : parsed.hex;
    }
    function normalizeThemeUrl(input) {
        if (typeof input !== "string") return "";
        let url = input.trim();
        if (!/^https?:\/\//i.test(url)) return "";
        // Convert GitHub blob links and Gist page links to their raw JSON URLs automatically.
        url = url.replace(/^https?:\/\/github\.com\/([^/]+)\/([^/]+)\/blob\/(.+)$/i, "https://raw.githubusercontent.com/$1/$2/$3");
        url = url.replace(/^https?:\/\/gist\.github\.com\/([^/]+)\/([0-9a-f]+)\/?$/i, "https://gist.githubusercontent.com/$1/$2/raw");
        return url;
    }
    function sanitizeThemeBackground(bgIn) {
        if (!bgIn || typeof bgIn !== "object" || Array.isArray(bgIn)) return null;
        // github.com/.../blob/... pages become raw.githubusercontent.com, so the image loads without a redirect.
        const url = typeof bgIn.url === "string" && /^https?:\/\/\S+$/i.test(bgIn.url.trim()) ? normalizeThemeUrl(bgIn.url.trim()).slice(0, 1024) : "";
        const colorParsed = parseThemeColor(bgIn.color);
        const color = colorParsed ? formatThemeColor(colorParsed) : "";
        if (!url && !color) return null;
        // Revenge / Vendetta: alpha is how much of the wallpaper shows through chat (1 or missing = all of it), and
        // anything above 1 counts as 1. "50%" and "0.5" both read as half.
        const parsedAlpha = typeof bgIn.alpha === "string" || typeof bgIn.alpha === "number" ? parseAlphaValue(bgIn.alpha) : 1;
        const alpha = parsedAlpha === null ? 1 : Number(parsedAlpha.toFixed(4));
        // blur is Image's blurRadius in pixels, as Revenge passes it. Past 25 nothing is recognizable anyway.
        const rawBlur = Number(bgIn.blur);
        const blur = Number.isFinite(rawBlur) ? Math.max(0, Math.min(25, Number(rawBlur.toFixed(4)))) : 0;
        const out = {url, alpha, blur};
        if (color) out.color = color;
        return out;
    }
    function sanitizeThemePlus(plusIn) {
        if (!plusIn || typeof plusIn !== "object" || Array.isArray(plusIn)) return null;
        const out = {};
        let hasAny = false;
        for (const key of ["mentionLineColor", "unreadBadgeColor"]) {
            const v = plusIn[key];
            const str = Array.isArray(v) ? v[0] : v;
            const parsed = parseThemeColor(str);
            if (parsed) { out[key] = formatThemeColor(parsed); hasAny = true; }
        }
        const iconsIn = plusIn.icons;
        if (iconsIn && typeof iconsIn === "object" && !Array.isArray(iconsIn)) {
            const icons = {};
            for (const rawKey of Object.keys(iconsIn)) {
                const key = rawKey.trim();
                if (!/^[A-Za-z0-9_-]{1,80}$/.test(key)) continue;
                const v = iconsIn[rawKey];
                const arr = Array.isArray(v) ? v : typeof v === "string" ? [v] : null;
                if (!arr || !arr.length) continue;
                const cleaned = arr.slice(0, 4).map(item => {
                    const p = parseThemeColor(item);
                    return p ? formatThemeColor(p) : null;
                });
                if (cleaned.some(Boolean)) { icons[key] = cleaned; hasAny = true; }
            }
            if (Object.keys(icons).length) out.icons = icons;
        }
        if (typeof plusIn.iconpack === "string" && plusIn.iconpack.trim()) {
            out.iconpack = normalizeIconPackId(plusIn.iconpack.trim().slice(0, 120));
            hasAny = true;
        }
        if (plusIn.customOverlays === true) { out.customOverlays = true; hasAny = true; }
        return hasAny ? out : null;
    }
    function sanitizeThemeSpec(data, sourceUrl) {
        if (!data || typeof data !== "object" || Array.isArray(data)) throw new Error(tr("That link didn't return a JSON theme."));
        const rawIn = data.rawColors && typeof data.rawColors === "object" && !Array.isArray(data.rawColors) ? data.rawColors : {};
        const semIn = data.semanticColors && typeof data.semanticColors === "object" && !Array.isArray(data.semanticColors) ? data.semanticColors : {};
        const rawColors = {}, semanticColors = {};
        let count = 0;
        // "INTERACTIVE_NORMAL " with a stray space is the same key; an exact spelling elsewhere in the file wins.
        const tidyKey = (key, table) => {
            const k = typeof key === "string" ? key.trim() : "";
            if (!/^[A-Z0-9_]{1,80}$/.test(k)) return "";
            return k !== key && Object.prototype.hasOwnProperty.call(table, k) ? "" : k;
        };
        for (const rawKey of Object.keys(rawIn)) {
            const key = tidyKey(rawKey, rawIn);
            if (!key) continue;
            const parsed = parseThemeColor(rawIn[rawKey]);
            if (parsed) { rawColors[key] = formatThemeColor(parsed); count++; }
        }
        for (const rawKey of Object.keys(semIn)) {
            const key = tidyKey(rawKey, semIn);
            if (!key) continue;
            const val = semIn[rawKey];
            const arr = Array.isArray(val) ? val : typeof val === "string" ? [val] : null;
            if (!arr || !arr.length) continue;
            const cleaned = arr.slice(0, 4).map(v => {
                if (typeof v !== "string") return null;
                const parsed = parseThemeColor(v);
                return parsed ? formatThemeColor(parsed) : null;
            });
            if (cleaned.some(Boolean)) { semanticColors[key] = cleaned; count++; }
        }
        const background = sanitizeThemeBackground(data.background);
        const plus = sanitizeThemePlus(data.plus);
        if (background) count++;
        if (plus) count++;
        if (!count) throw new Error(tr("That JSON file has no semanticColors or rawColors."));
        let name = typeof data.name === "string" ? data.name.trim().slice(0, 80) : "";
        if (!name && typeof sourceUrl === "string") {
            const tail = sourceUrl.split(/[?#]/)[0].split("/").filter(Boolean).pop() || "";
            name = decodeURIComponent(tail.replace(/\.json$/i, "")).slice(0, 80);
        }
        if (!name) name = tr("Custom theme");
        const description = typeof data.description === "string" ? data.description.trim().slice(0, 200) : "";
        const authors = Array.isArray(data.authors) ? data.authors.map(a => a && typeof a.name === "string" ? a.name.trim() : typeof a === "string" ? a.trim() : "").filter(Boolean).slice(0, 5).join(", ").slice(0, 100) : "";
        const spec = {
            id: sourceUrl || ("theme:" + name.toLowerCase()),
            url: typeof sourceUrl === "string" ? sourceUrl : "",
            name,
            description,
            authors,
            rawColors,
            semanticColors
        };
        if (background) spec.background = background;
        if (plus) spec.plus = plus;
        return spec;
    }
    function snapshotColorTables() {
        if (customThemes.rawTable && !customThemes.origRaw) {
            customThemes.origRaw = Object.assign({}, customThemes.rawTable);
        }
        if (customThemes.semTable && !customThemes.origSem) {
            const copy = {}, sem = customThemes.semTable;
            for (const k in sem) {
                if (!owns(sem, k)) continue;
                const entry = sem[k];
                if (!entry || typeof entry !== "object") continue;
                const snap = {};
                for (let i = 0; i < THEME_SLOTS.length; i++) {
                    const slot = THEME_SLOTS[i], sObj = entry[slot];
                    if (sObj && typeof sObj === "object")
                        snap[slot] = {raw:sObj.raw, opacity:sObj.opacity};
                }
                if ("gradient" in entry) snap.gradient = entry.gradient;
                if ("userProfileThemes" in entry) snap.userProfileThemes = entry.userProfileThemes;
                copy[k] = snap;
            }
            customThemes.origSem = copy;
        }
        // SemanticColorExperiments (590): {token: {experiment: {theme: {raw, opacity}}}}. resolveSemanticColor (587)
        // reads it before SemanticColors whenever an experiment like mobile-visual-refresh is on.
        if (customThemes.expTable && !customThemes.origExp) {
            const copy = [];
            eachExperimentSlot((token, slot) => copy.push([slot, slot.raw, slot.opacity]));
            customThemes.origExp = copy;
        }
    }
    function eachExperimentSlot(fn) {
        const table = customThemes.expTable;
        if (!table || typeof table !== "object") return;
        for (const token in table) {
            if (!owns(table, token)) continue;
            const byExperiment = table[token];
            if (!byExperiment || typeof byExperiment !== "object") continue;
            for (const experiment in byExperiment) {
                if (!owns(byExperiment, experiment)) continue;
                const byTheme = byExperiment[experiment];
                if (!byTheme || typeof byTheme !== "object") continue;
                for (let i = 0; i < THEME_SLOTS.length; i++) {
                    const theme = THEME_SLOTS[i], slot = byTheme[theme];
                    if (slot && typeof slot === "object") fn(token, slot, theme);
                }
            }
        }
    }
    // Every write compile makes is journaled, so turning a theme off or switching themes undoes only the ~200 keys
    // it touched instead of walking all 1707 raw colors and 414 tokens (that full walk was two thirds of a switch).
    function restoreOriginalColorTables(keepSynthetic) {
        const journal = customThemes.journal;
        if (journal && customThemes.origRaw && customThemes.origSem) {
            const raw = customThemes.rawTable, sem = customThemes.semTable, origRaw = customThemes.origRaw, origSem = customThemes.origSem;
            // When one theme replaces another, synthetic __BETTERCORD_ keys stay for the next theme to overwrite in place
            // (nothing reads them once their tokens point back at Discord's keys). Turning themes off removes them.
            const kept = [];
            journal.raw.forEach(k => {
                if (owns(origRaw, k)) raw[k] = origRaw[k];
                else if (keepSynthetic && k.startsWith("__BETTERCORD_")) kept.push(k);
                else delete raw[k];
            });
            journal.sem.forEach(k => {
                const entry = sem[k], snap = origSem[k];
                if (!entry || !snap) return;
                for (let i = 0; i < THEME_SLOTS.length; i++) {
                    const slot = THEME_SLOTS[i], sn = snap[slot], en = entry[slot];
                    if (sn && en && typeof en === "object") { en.raw = sn.raw; en.opacity = sn.opacity; }
                    else if (sn) entry[slot] = {raw:sn.raw, opacity:sn.opacity};
                }
            });
            journal.raw.clear();
            for (let i = 0; i < kept.length; i++) journal.raw.add(kept[i]);
            journal.sem.clear();
            if (journal.exp) {
                for (let i = 0; i < journal.exp.length; i += 3) {
                    const s = journal.exp[i]; s.raw = journal.exp[i + 1]; s.opacity = journal.exp[i + 2];
                }
                journal.exp.length = 0;
            } else if (customThemes.origExp) customThemes.origExp.forEach(([slot, raw, opacity]) => { slot.raw = raw; slot.opacity = opacity; });
            return;
        }
        if (customThemes.rawTable && customThemes.origRaw) {
            for (const k of Object.keys(customThemes.rawTable)) {
                if (k.startsWith("__BETTERCORD_")) delete customThemes.rawTable[k];
            }
            Object.assign(customThemes.rawTable, customThemes.origRaw);
        }
        if (customThemes.semTable && customThemes.origSem) {
            const origSem = customThemes.origSem;
            for (const k in origSem) {
                if (!owns(origSem, k)) continue;
                const entry = customThemes.semTable[k], snap = origSem[k];
                if (!entry || !snap) continue;
                for (let i = 0; i < THEME_SLOTS.length; i++) {
                    const slot = THEME_SLOTS[i], sn = snap[slot];
                    if (sn) {
                        if (entry[slot] && typeof entry[slot] === "object") {
                            entry[slot].raw = sn.raw;
                            entry[slot].opacity = sn.opacity;
                        } else entry[slot] = {raw:sn.raw, opacity:sn.opacity};
                    }
                }
                if ("gradient" in snap) entry.gradient = snap.gradient;
                if ("userProfileThemes" in snap) entry.userProfileThemes = snap.userProfileThemes;
            }
        }
        if (customThemes.origExp) customThemes.origExp.forEach(([slot, raw, opacity]) => { slot.raw = raw; slot.opacity = opacity; });
        if (customThemes.origRaw && customThemes.origSem) customThemes.journal = {raw:new Set(), sem:new Set(), exp:[]};
    }
    function compileThemeIntoTables(theme) {
        const rawTable = customThemes.rawTable, sem = customThemes.semTable;
        if (!rawTable || !sem) return;
        snapshotColorTables();
        if (customThemes.journal && (customThemes.journal.rawTable !== rawTable || customThemes.journal.semTable !== sem)) customThemes.journal = null;
        restoreOriginalColorTables(!!theme);
        if (!theme) return;
        const journal = customThemes.journal;
        if (journal) { journal.rawTable = rawTable; journal.semTable = sem; }
        const touchedRaw = journal ? journal.raw : new Set(), touchedSem = journal ? journal.sem : new Set();
        const setRaw = (k, v) => { touchedRaw.add(k); rawTable[k] = v; };
        const rawIn = theme.rawColors || {}, semIn = theme.semanticColors || {}, plus = theme.plus, bg = theme.background;
        // 1. Apply rawColors directly onto Discord's RawColors table (hex only; alpha is carried on semantic slots).
        for (const key in rawIn) {
            if (!owns(rawIn, key)) continue;
            const parsed = parseThemeColor(rawIn[key]);
            if (parsed) setRaw(key, parsed.hex);
        }
        // 2. Bridge legacy PRIMARY / PLUM / BRAND raw colors to Discord 352.17's NEUTRAL / BLURPLE raw tokens
        // whenever the theme didn't already set the NEUTRAL / BLURPLE key directly.
        for (let i = 0; i < LEGACY_RAW_BRIDGES.length; i++) {
            const target = LEGACY_RAW_BRIDGES[i][0], sources = LEGACY_RAW_BRIDGES[i][1];
            if (rawIn[target]) continue;
            for (let j = 0; j < sources.length; j++) {
                const src = sources[j];
                if (rawIn[src]) {
                    const parsed = parseThemeColor(rawIn[src]);
                    if (parsed) { setRaw(target, parsed.hex); break; }
                }
            }
        }
        // 2b. Tokens that moved off the legacy palettes follow the legacy raw they used to read (LEGACY_TOKEN_RAWS),
        // unless the theme set the token's current raw itself (then it was made for this Discord). A slot with no
        // legacy raw of its own in the theme borrows the other dark slots' (LEGACY_SLOT_ORDER), so a theme that only
        // recolored PLUM (the old Dark/Midnight ramp) colors Ash the same way. Semantic keys below still win.
        let anyLegacy = false;
        for (const key in rawIn) if (LEGACY_RAW_RE.test(key) && owns(rawIn, key)) { anyLegacy = true; break; }
        if (anyLegacy) for (const token in LEGACY_TOKEN_RAWS) {
            const cells = LEGACY_TOKEN_RAWS[token], entry = sem[token];
            if (!entry) continue;
            for (let j = 0; j < 4; j++) {
                const slot = THEME_SLOTS[j], now = entry[slot];
                if (!now || typeof now !== "object" || rawIn[now.raw]) continue;
                const order = LEGACY_SLOT_ORDER[j];
                for (let o = 0; o < order.length; o++) {
                    const name = cells[order[o] * 2];
                    if (!name) continue;
                    const value = rawIn[name] || rawIn[LEGACY_RAW_OTHER_NAME[name]], parsed = value && parseThemeColor(value);
                    if (!parsed) continue;
                    const syntheticKey = "__BETTERCORD_" + token + "_" + slot, op = cells[order[o] * 2 + 1];
                    setRaw(syntheticKey, parsed.hex);
                    touchedSem.add(token);
                    now.raw = syntheticKey;
                    now.opacity = op === 1 ? parsed.opacity : Math.round(parsed.opacity * op * 10000) / 10000;
                    break;
                }
            }
        }
        // 3. Apply semanticColors onto Discord's SemanticColors table.
        // Helper that writes a parsed color into a SemanticColors[targetKey] entry across all 4 theme slots.
        // Revenge semanticColors arrays are [dark, light, amoled/midnight]:
        // - dark & darker (Ash) use index 0
        // - light uses index 1 (or falls back to index 0 when the theme is single-palette)
        // - midnight (Onyx) uses index 2 (or falls back to index 0)
        const directWritten = new Set();
        function writeSemanticTarget(targetKey, arr, isDirect) {
            const entry = sem[targetKey];
            if (!entry || typeof entry !== "object") return;
            if (!isDirect && directWritten.has(targetKey)) return;
            if (isDirect) directWritten.add(targetKey);
            touchedSem.add(targetKey);
            // A slot the array doesn't reach (single-palette themes) borrows index 0. A slot the theme wrote as
            // false (stored as null) means "keep Discord's color here", as in Revenge: [false, false, "#fff"]
            // only recolors Onyx.
            const len = arr.length;
            const c0 = parseThemeColor(arr[0]);
            const c1 = len > 1 ? parseThemeColor(arr[1]) : c0;
            const c2 = len > 2 ? parseThemeColor(arr[2]) : c0;
            const c3 = len > 3 ? parseThemeColor(arr[3]) : c0;
            const orig = isDirect && customThemes.origSem && customThemes.origSem[targetKey];
            const prefix = "__BETTERCORD_" + targetKey + "_";
            for (let i = 0; i < 4; i++) {
                const slot = THEME_SLOTS[i];
                const picked = i === 0 ? c0 : i === 1 ? c1 : i === 2 ? c3 : c2;
                if (!picked) {
                    // The theme's own key said false here: undo any legacy alias that reached this slot first.
                    if (orig && orig[slot] && entry[slot] && typeof entry[slot] === "object") {
                        entry[slot].raw = orig[slot].raw;
                        entry[slot].opacity = orig[slot].opacity;
                    }
                    continue;
                }
                const syntheticKey = prefix + slot;
                setRaw(syntheticKey, picked.hex);
                if (entry[slot] && typeof entry[slot] === "object") {
                    entry[slot].raw = syntheticKey;
                    entry[slot].opacity = picked.opacity;
                } else entry[slot] = {raw:syntheticKey, opacity:picked.opacity};
            }
        }
        // First pass: aliases (so explicit Mana semantic keys in the same theme win over legacy aliases). When two
        // legacy keys feed one token, the key that names it more exactly wins (its alias list puts the token
        // earlier), not whichever key the theme happened to write last: CHAT_BACKGROUND over BACKGROUND_PRIMARY
        // for the chat surface, KEYBOARD over BACKGROUND_PRIMARY for the keyboard gap.
        const aliasRank = new Map();
        for (const key in semIn) {
            if (!owns(semIn, key)) continue;
            const arr = semIn[key];
            if (!Array.isArray(arr) || !arr.length || sem[key]) continue;
            const targets = LEGACY_SEMANTIC_ALIASES[key];
            if (!targets) continue;
            const variant = LEGACY_ALIAS_VARIANT[key] || 0;
            for (let i = 0; i < targets.length; i++) {
                const was = aliasRank.get(targets[i]);
                if (!was || variant < was.variant || variant === was.variant && (i < was.rank || i === was.rank && targets.length < was.width))
                    aliasRank.set(targets[i], {rank:i, variant, width:targets.length, arr});
            }
        }
        aliasRank.forEach((pick, target) => writeSemanticTarget(target, pick.arr, false));
        // Second pass: direct Mana semantic keys.
        for (const key in semIn) {
            if (!owns(semIn, key)) continue;
            const arr = semIn[key];
            if (!Array.isArray(arr) || !arr.length) continue;
            if (sem[key]) writeSemanticTarget(key, arr, true);
        }
        // 4. Apply declarative Vendetta Theme Plus (plus) extensions into the native token tables.
        if (plus && typeof plus === "object") {
            if (plus.mentionLineColor) {
                const mc = parseThemeColor(plus.mentionLineColor);
                if (mc && sem.BACKGROUND_MENTIONED_FEEDBACK) writeSemanticTarget("BACKGROUND_MENTIONED_FEEDBACK", [formatThemeColor(mc)], false);
                if (mc && !semIn.BACKGROUND_MENTIONED && !semIn.MESSAGE_MENTIONED_BACKGROUND_DEFAULT) {
                    const tint = {hex:mc.hex, opacity:Math.round(Math.min(0.25, mc.opacity * 0.16) * 10000) / 10000};
                    writeSemanticTarget("MESSAGE_MENTIONED_BACKGROUND_DEFAULT", [formatThemeColor(tint)], false);
                }
            }
            if (plus.unreadBadgeColor) {
                writeSemanticTarget("CHANNEL_UNREAD_PILL_CAP_BG", [plus.unreadBadgeColor], false);
                writeSemanticTarget("MOBILE_CHAT_NEW_MESSAGE_BORDER", [plus.unreadBadgeColor], false);
                writeSemanticTarget("MOBILE_CHAT_NEW_MESSAGE_TEXT", [plus.unreadBadgeColor], false);
            }
            if (plus.icons && typeof plus.icons === "object") {
                for (const iconKey in PLUS_STATUS_ICON_MAP) {
                    if (!owns(PLUS_STATUS_ICON_MAP, iconKey)) continue;
                    const arr = plus.icons[iconKey];
                    if (!Array.isArray(arr) || !arr.length) continue;
                    const mapping = PLUS_STATUS_ICON_MAP[iconKey];
                    const first = parseThemeColor(arr[0]);
                    if (first) for (let i = 0; i < mapping.raw.length; i++) setRaw(mapping.raw[i], first.hex);
                    for (let i = 0; i < mapping.sem.length; i++) writeSemanticTarget(mapping.sem[i], arr, false);
                }
            }
        }
        // 5. Apply background color & wallpaper alpha to chat surfaces when background image is enabled.
        if (bg && typeof bg === "object") {
            const showBg = !!settings.customThemesBackground;
            if (bg.color && !semIn.CHAT_BACKGROUND && !semIn.CHANNEL_BACKGROUND_DEFAULT && !semIn.BACKGROUND_PRIMARY && !semIn.BACKGROUND_MOBILE_PRIMARY && !semIn.BG_BASE_PRIMARY) {
                for (let i = 0; i < CHAT_SURFACE_TOKENS.length; i++) writeSemanticTarget(CHAT_SURFACE_TOKENS[i], [bg.color], false);
            }
            // Like Revenge and Vendetta, chat keeps (1 - alpha) of its color over the wallpaper: alpha 1 shows all of it.
            const keep = showBg && bg.url ? 1 - Math.max(0, Math.min(1, Number.isFinite(bg.alpha) ? bg.alpha : 1)) : 1;
            if (keep < 1) {
                for (let i = 0; i < CHAT_WALLPAPER_TOKENS.length; i++) {
                    const entry = sem[CHAT_WALLPAPER_TOKENS[i]];
                    if (!entry || typeof entry !== "object") continue;
                    touchedSem.add(CHAT_WALLPAPER_TOKENS[i]);
                    for (let j = 0; j < THEME_SLOTS.length; j++) {
                        const s = entry[THEME_SLOTS[j]];
                        if (s && typeof s === "object") {
                            const cur = Number.isFinite(s.opacity) ? s.opacity : 1;
                            s.opacity = Math.round(cur * keep * 10000) / 10000;
                        }
                    }
                }
            }
        }
        // 6. An experiment override (590) would win over a themed token, so it follows every token the theme changed.
        // Only tokens in touchedSem can differ from origSem, so index expTable[token] directly instead of walking all ~400 tokens.
        const expTable = customThemes.expTable, expJournal = journal && journal.exp;
        if (expTable && typeof expTable === "object") touchedSem.forEach(token => {
            const byExperiment = expTable[token], semEntry = sem[token], wasEntry = customThemes.origSem && customThemes.origSem[token];
            if (!byExperiment || typeof byExperiment !== "object" || !semEntry || !wasEntry) return;
            for (const experiment in byExperiment) {
                if (!owns(byExperiment, experiment)) continue;
                const byTheme = byExperiment[experiment];
                if (!byTheme || typeof byTheme !== "object") continue;
                for (let i = 0; i < THEME_SLOTS.length; i++) {
                    const theme = THEME_SLOTS[i];
                    const slot = byTheme[theme], themed = semEntry[theme], was = wasEntry[theme];
                    if (slot && typeof slot === "object" && themed && was && (themed.raw !== was.raw || themed.opacity !== was.opacity)) {
                        if (expJournal) expJournal.push(slot, slot.raw, slot.opacity);
                        slot.raw = themed.raw; slot.opacity = themed.opacity;
                    }
                }
            }
        });
    }
    // The theme the color tables follow: an installed custom theme wins (you picked it on purpose), then built-in AMOLED, then Material You.
    function colorThemeEntry() {
        const base = customThemesActiveEntry() || (features.amoledPreset && enabled("amoledPreset") ? amoledThemeSpec() : null) || (features.materialYou ? myThemeSpec() : null);
        if (features.customWallpaper && enabled("customWallpaper") && customWallpaperActiveForCurrent()) {
            const wp = customWallpaperThemeSpec();
            if (!base) return wp;
            if (!(base.background && base.background.url)) {
                return cloneRecord(base, {
                    id:base.id + "+wp",
                    semanticColors:Object.assign({}, base.semanticColors || {}, wp.semanticColors)
                });
            }
        }
        return base;
    }
    const BUILTIN_THEMES = [
        {id:"builtin-catppuccin", name:"Catppuccin Mocha", authors:"Bettercord", rawColors:{PRIMARY_600:"#1e1e2e", PRIMARY_630:"#181825", PRIMARY_660:"#11111b", PRIMARY_700:"#11111b", BRAND_500:"#cba6f7"},
            semanticColors:{BACKGROUND_PRIMARY:["#1e1e2e"], BACKGROUND_SECONDARY:["#181825"], BACKGROUND_TERTIARY:["#11111b"], BACKGROUND_MOBILE_PRIMARY:["#1e1e2e"], BACKGROUND_MOBILE_SECONDARY:["#181825"], CHAT_BACKGROUND:["#1e1e2e"], CARD_BACKGROUND_DEFAULT:["#181825"], TEXT_NORMAL:["#cdd6f4"], TEXT_MUTED:["#a6adc8"], HEADER_PRIMARY:["#cdd6f4"]}},
        {id:"builtin-nord", name:"Nord Frost", authors:"Bettercord", rawColors:{PRIMARY_600:"#2e3440", PRIMARY_630:"#272c36", PRIMARY_660:"#242933", PRIMARY_700:"#242933", BRAND_500:"#88c0d0"},
            semanticColors:{BACKGROUND_PRIMARY:["#2e3440"], BACKGROUND_SECONDARY:["#272c36"], BACKGROUND_TERTIARY:["#242933"], BACKGROUND_MOBILE_PRIMARY:["#2e3440"], BACKGROUND_MOBILE_SECONDARY:["#272c36"], CHAT_BACKGROUND:["#2e3440"], CARD_BACKGROUND_DEFAULT:["#3b4252"], TEXT_NORMAL:["#eceff4"], TEXT_MUTED:["#d8dee9"], HEADER_PRIMARY:["#eceff4"]}},
        {id:"builtin-tokyo", name:"Tokyo Night", authors:"Bettercord", rawColors:{PRIMARY_600:"#1a1b26", PRIMARY_630:"#16161e", PRIMARY_660:"#13131a", PRIMARY_700:"#13131a", BRAND_500:"#7aa2f7"},
            semanticColors:{BACKGROUND_PRIMARY:["#1a1b26"], BACKGROUND_SECONDARY:["#16161e"], BACKGROUND_TERTIARY:["#13131a"], BACKGROUND_MOBILE_PRIMARY:["#1a1b26"], BACKGROUND_MOBILE_SECONDARY:["#16161e"], CHAT_BACKGROUND:["#1a1b26"], CARD_BACKGROUND_DEFAULT:["#24283b"], TEXT_NORMAL:["#c0caf5"], TEXT_MUTED:["#9aa5ce"], HEADER_PRIMARY:["#c0caf5"]}},
        {id:"builtin-rosepine", name:"Rose Pine", authors:"Bettercord", rawColors:{PRIMARY_600:"#191724", PRIMARY_630:"#1f1d2e", PRIMARY_660:"#14121d", PRIMARY_700:"#14121d", BRAND_500:"#ebbcba"},
            semanticColors:{BACKGROUND_PRIMARY:["#191724"], BACKGROUND_SECONDARY:["#1f1d2e"], BACKGROUND_TERTIARY:["#14121d"], BACKGROUND_MOBILE_PRIMARY:["#191724"], BACKGROUND_MOBILE_SECONDARY:["#1f1d2e"], CHAT_BACKGROUND:["#191724"], CARD_BACKGROUND_DEFAULT:["#26233a"], TEXT_NORMAL:["#e0def4"], TEXT_MUTED:["#908caa"], HEADER_PRIMARY:["#e0def4"]}},
        {id:"builtin-gruvbox", name:"Gruvbox Dark", authors:"Bettercord", rawColors:{PRIMARY_600:"#1d2021", PRIMARY_630:"#282828", PRIMARY_660:"#17191a", PRIMARY_700:"#17191a", BRAND_500:"#fabd2f"},
            semanticColors:{BACKGROUND_PRIMARY:["#1d2021"], BACKGROUND_SECONDARY:["#282828"], BACKGROUND_TERTIARY:["#17191a"], BACKGROUND_MOBILE_PRIMARY:["#1d2021"], BACKGROUND_MOBILE_SECONDARY:["#282828"], CHAT_BACKGROUND:["#1d2021"], CARD_BACKGROUND_DEFAULT:["#32302f"], TEXT_NORMAL:["#ebdbb2"], TEXT_MUTED:["#a89984"], HEADER_PRIMARY:["#fbf1c7"]}},
        {id:"builtin-solarized", name:"Solarized Dark", authors:"Bettercord", rawColors:{PRIMARY_600:"#002b36", PRIMARY_630:"#073642", PRIMARY_660:"#00212b", PRIMARY_700:"#00212b", BRAND_500:"#268bd2"},
            semanticColors:{BACKGROUND_PRIMARY:["#002b36"], BACKGROUND_SECONDARY:["#073642"], BACKGROUND_TERTIARY:["#00212b"], BACKGROUND_MOBILE_PRIMARY:["#002b36"], BACKGROUND_MOBILE_SECONDARY:["#073642"], CHAT_BACKGROUND:["#002b36"], CARD_BACKGROUND_DEFAULT:["#073642"], TEXT_NORMAL:["#93a1a1"], TEXT_MUTED:["#839496"], HEADER_PRIMARY:["#eee8d5"]}}
    ];
    function customThemesActiveEntry() {
        if (!features.customThemes || !enabled("customThemes") || !customThemes.active) return null;
        return customThemes.list.find(t => t && t.id === customThemes.active) ||
            BUILTIN_THEMES.find(t => t.id === customThemes.active) || null;
    }
    function customThemesBumpFallbackContextKey() {
        const mod = customThemes.themeContextMod || (customThemes.themeContextMod = safeRequire(5261));
        const fb = mod && mod.FALLBACK_THEME_CONTEXT_VALUE;
        if (fb && typeof fb === "object" && typeof fb.key === "string") {
            const base = fb.key.split("#v")[0];
            try { fb.key = customThemes.revision > 0 ? base + "#v" + customThemes.revision : base; } catch (_) { void _; }
        }
    }
    function customThemesApply() {
        if (!customThemes.rawTable || !customThemes.semTable) {
            const m592 = safeRequire(579);
            const m590 = safeRequire(577);
            if (m592 && m592._private && m592._private.RawColors) customThemes.rawTable = m592._private.RawColors;
            if (m590 && m590._private && m590._private.SemanticColors) customThemes.semTable = m590._private.SemanticColors;
            const mExp = safeRequire(578);
            if (!customThemes.expTable && mExp && mExp._private && mExp._private.SemanticColorExperiments) customThemes.expTable = mExp._private.SemanticColorExperiments;
        }
        if (!customThemes.rawTable || !customThemes.semTable) return;
        snapshotColorTables();
        const active = colorThemeEntry();
        const nextKey = active ? active.id + ":" + customThemes.editCounter + ":" + (settings.customThemesBackground ? "1" : "0") + ":" + (settings.amoledPresetPalette || "") + ":" + (settings.amoledPresetAccent || "") + ":" + (settings.amoledPresetCustomHex || "") + ":" + (settings.amoledPresetElevation || "") + ":" + (settings.amoledPresetStatusStyle || "") + ":" + (settings.customWallpaper ? settings.customWallpaperScope + ":" + settings.customWallpaperBrightness + ":" + settings.customWallpaperTint + ":" + (settings.customWallpaperTintHex || "") : "") + ":" + (active === materialYou.spec ? materialYou.specKey : "") : "";
        if (nextKey === customThemes.appliedKey && (nextKey !== "" || customThemes.origRaw)) return;
        customThemes.appliedKey = nextKey;
        compileThemeIntoTables(active);
        customThemes.revision++;
        customThemesBumpFallbackContextKey();
        // Notify ThemeStore (1207) so RootThemeContextProvider re-evaluates createThemedContext (4926) with the new
        // revision key, invalidating createStyles (5191) and useToken (4818) caches once and keeping O(1) lookups.
        const store = customThemes.themeStore || (customThemes.themeStore = inspectedExport(1193, "default"));
        try { if (store && typeof store.emitChange === "function") store.emitChange(); } catch (_) { void _; }
        if (features.iconPacks && enabled("iconPacks")) iconPacksApply();
        if (features.materialYou || features.customThemes || features.amoledPreset) myNativeSync(active);
        notify("customThemes");
    }
    function hookRawColorsModule(exports) {
        const raw = exports && exports._private && exports._private.RawColors;
        if (raw && typeof raw === "object") {
            customThemes.rawTable = raw;
            snapshotColorTables();
            if (customThemes.semTable && (enabled("customThemes") || enabled("amoledPreset") || enabled("materialYou"))) customThemesApply();
        }
        return exports;
    }
    function hookSemanticColorsModule(exports) {
        const sem = exports && exports._private && exports._private.SemanticColors;
        if (sem && typeof sem === "object") {
            customThemes.semTable = sem;
            snapshotColorTables();
            if (customThemes.rawTable && (enabled("customThemes") || enabled("amoledPreset") || enabled("materialYou"))) customThemesApply();
        }
        return exports;
    }
    function hookExperimentColorsModule(exports) {
        const table = exports && exports._private && exports._private.SemanticColorExperiments;
        if (table && typeof table === "object") {
            customThemes.expTable = table;
            if (customThemes.rawTable && customThemes.semTable) {
                snapshotColorTables();
                if (enabled("customThemes") || enabled("amoledPreset") || enabled("materialYou")) { customThemes.appliedKey = null; customThemesApply(); }
            }
        }
        return exports;
    }
    const SWATCH_GUARD_TOKENS = new Set(["BACKGROUND_BASE_LOWER", "BORDER_STRONG", "ICON_STRONG"]);
    function hookUseTokenSwatchGuard(exports) {
        if (!exports || typeof exports.useToken !== "function") return exports;
        return hookExport(exports, "useToken", (orig, self, args) => {
            const res = orig.apply(self, args);
            const slotArg = args && args.length >= 2 && typeof args[1] === "string" ? args[1] : "";
            if (!slotArg || !(enabled("amoledPreset") || enabled("customThemes") || enabled("materialYou"))) return res;
            if (!customThemes.origSem || !customThemes.origRaw) return res;
            try {
                const c575 = safeRequire(575);
                const internal = c575 && c575.internal;
                if (!internal || typeof internal.getSemanticColorName !== "function") return res;
                const name = internal.getSemanticColorName(args[0]);
                if (!name || !SWATCH_GUARD_TOKENS.has(name)) return res;
                const origEntry = customThemes.origSem[name];
                if (!origEntry) return res;
                const slot = origEntry[slotArg] || (slotArg === "ash" ? origEntry.darker : slotArg === "onyx" ? origEntry.midnight : null);
                const hex = slot && slot.raw && customThemes.origRaw[slot.raw];
                if (typeof hex !== "string" || !/^#[0-9a-f]{6}/i.test(hex)) return res;
                if (typeof slot.opacity === "number" && slot.opacity < 1 && hex.length === 7) {
                    const a = Math.max(0, Math.min(255, Math.round(slot.opacity * 255))).toString(16).padStart(2, "0");
                    return hex + a;
                }
                return hex;
            } catch (_) { return res; }
        });
    }
    // Discord's root providers (11577) build the theme context once and keep it in a memo keyed on theme, flags and
    // so on, never on our revision. Re-keying the value they hand down makes createStyles and useToken read fresh.
    // The provider re-renders with the app: (props) and (props, ref) calls skip the arguments object and apply
    // (Hermes HBC98: 37.1 -> 20.5 us per 100 renders, 1.81x).
    function rootThemePrepare() {
        // customThemesApply ends with notify("customThemes") whenever the tables change, Material You's included, so the
        // whole app re-renders once per real change, never for a Material You option that leaves the colors as they are.
        if (features.customThemes || features.amoledPreset || features.materialYou) useSettings("customThemes");
        if (features.iconPacks) useSettings("iconPacks");
        // Switching Light, Ash, Dark or Onyx re-renders this provider: the native table follows the new appearance.
        try {
            const activeTheme = colorThemeEntry();
            if ((features.customThemes || features.amoledPreset) && materialYou.nativeSlot && activeTheme && activeTheme !== materialYou.spec && nativeThemeSlot() !== materialYou.nativeSlot) myNativeSync(activeTheme);
        } catch (e) { dlog("W", "themes.root", e); }
    }
    function safeThemeRekey(tree) {
        try { return themeContextRekey(tree); } catch (e) { dlog("W", "themes.rekey", e); return tree; }
    }
    function rootThemeContextProvider(orig, self, args) { rootThemePrepare(); return safeThemeRekey(orig.apply(self, args)); }
    rootThemeContextProvider.call1 = (orig, self, props) => { rootThemePrepare(); return safeThemeRekey(orig.call(self, props)); };
    rootThemeContextProvider.call2 = (orig, self, props, ref) => { rootThemePrepare(); return safeThemeRekey(orig.call(self, props, ref)); };
    // The server list (Guilds) and DMs (MainTabs) sit under a second ThemeContextProvider (4934) that memoizes its own
    // value on its props and the parent's theme, flags and so on, never on the parent's key. On a cold start they mount
    // before the saved theme is read, so that memo kept the key from before it and createStyles kept serving Discord's
    // colors there (#110). Re-keyed the same way, they recolor with the rest of Discord.
    // Same fast paths (Hermes HBC98: 30.3 -> 12.0 us per 100 renders, 2.5x).
    function nestedThemeContextProvider(orig, self, args) {
        return themeContextRekey(orig.apply(self, args));
    }
    nestedThemeContextProvider.call1 = (orig, self, props) => themeContextRekey(orig.call(self, props));
    nestedThemeContextProvider.call2 = (orig, self, props, ref) => themeContextRekey(orig.call(self, props, ref));
    // One re-keyed copy per memoized value and revision, so a provider that re-renders with the same value hands down
    // the same object and doesn't re-render every consumer under it.
    const themeContextRekeyed = new WeakMap();
    function themeContextRekey(tree) {
        if (customThemes.revision <= 0 || !tree || !tree.props || !tree.props.value || typeof tree.props.value !== "object" || typeof tree.props.value.key !== "string") return tree;
        const value = tree.props.value, key = value.key.split("#v")[0] + "#v" + customThemes.revision;
        if (value.key === key) return tree;
        let copy = themeContextRekeyed.get(value);
        if (!copy || copy.key !== key) { copy = cloneRecord(value, {key}); themeContextRekeyed.set(value, copy); }
        return React.cloneElement(tree, {value:copy});
    }
    function hookCreateThemedContext(exports) {
        if (!exports) return exports;
        customThemes.themeContextMod = exports;
        customThemesBumpFallbackContextKey();
        if (typeof exports.createThemedContext !== "function") return exports;
        return hookExport(exports, "createThemedContext", function (orig, self, args) {
            const ctx = orig.apply(self, args);
            if (customThemes.revision > 0 && ctx && typeof ctx.key === "string")
                ctx.key = ctx.key.split("#v")[0] + "#v" + customThemes.revision;
            return ctx;
        });
    }
    // Most theme wallpapers that "don't load" are Discord attachment links: Discord's CDN now only serves them with a
    // fresh signature, so the bare links in older themes answer 404. Discord signs them again the way it does for old
    // links in chat (POST /attachments/refresh-urls), and the signed link is reused until it expires.
    const THEME_WALLPAPER_CDN_RE = /^https:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\/attachments\/\d+\/\d+\/[^?#\s]+/i;
    const themeWallpapers = new Map();
    function themeWallpaperUri(url) {
        if (typeof url !== "string" || !THEME_WALLPAPER_CDN_RE.test(url)) return url;
        const hit = themeWallpapers.get(url);
        if (hit && (hit.pending || hit.expires > Date.now() + 60000)) return hit.uri;
        // Until it's signed, draw no image rather than a broken one; the theme's own background color still shows.
        const entry = {uri:hit && hit.uri || "", pending:true, expires:0};
        if (themeWallpapers.size > 32) themeWallpapers.clear();
        themeWallpapers.set(url, entry);
        const http = inspectedExport(1287, "HTTP");
        const sent = http && typeof http.post === "function" ? Promise.resolve().then(() => http.post({url:"/attachments/refresh-urls",
            body:{attachment_urls:[url]}, interceptResponse:questIntercept})) : Promise.reject(new Error("no client"));
        sent.then(response => {
            const list = response && response.body && response.body.refreshed_urls;
            const fresh = Array.isArray(list) && list[0] && typeof list[0].refreshed === "string" ? list[0].refreshed : "";
            // ex= is the expiry in hex seconds; without one, ask again in an hour.
            const ex = /[?&]ex=([0-9a-f]+)/i.exec(fresh);
            entry.uri = /^https:\/\//i.test(fresh) ? fresh : url;
            entry.expires = ex ? parseInt(ex[1], 16) * 1000 : Date.now() + 3600000;
        }, () => { entry.uri = url; entry.expires = Date.now() + 600000; }).then(() => {
            entry.pending = false;
            notify("customThemes");
        });
        return entry.uri;
    }
    // Some image hosts refuse okhttp's default agent, which is what React Native's image loader sends.
    const THEME_WALLPAPER_HEADERS = {"User-Agent":"Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"};
    const themeWallpaperSources = new Map();
    // One frozen source object per link, so Image never sees a new source on re-render and never reloads.
    function themeWallpaperSource(uri) {
        let source = themeWallpaperSources.get(uri);
        if (!source) {
            if (themeWallpaperSources.size > 16) themeWallpaperSources.clear();
            source = Object.freeze({uri, headers:THEME_WALLPAPER_HEADERS});
            themeWallpaperSources.set(uri, source);
        }
        return source;
    }
    // Same call1/call2 fast paths as the other ChatViewWrapper hooks (Hermes HBC98: 48.8 -> 31.3 us per 100 renders, 1.56x,
    // background off).
    function chatViewWrapperThemeBackground(orig, self, args) { useSettings("customThemes"); useSettings("customWallpaper"); return chatThemeBackground(orig.apply(self, args), args && args[0]); }
    chatViewWrapperThemeBackground.call1 = (orig, self, props) => { useSettings("customThemes"); useSettings("customWallpaper"); return chatThemeBackground(orig.call(self, props), props); };
    chatViewWrapperThemeBackground.call2 = (orig, self, props, ref) => { useSettings("customThemes"); useSettings("customWallpaper"); return chatThemeBackground(orig.call(self, props, ref), props); };
    function chatThemeBackground(tree, props) {
        if (!React || !RN || !RN.Image || !tree) return tree;
        if (features.customWallpaper && enabled("customWallpaper")) {
            try {
                const cid = props && props.channelId ? String(props.channelId) : selectedChannelId();
                const ch = cid && channelStore && typeof channelStore.getChannel === "function" ? channelStore.getChannel(cid) : null;
                const gid = props && props.guildId ? String(props.guildId) : (ch && ch.guild_id ? String(ch.guild_id) : "");
                const cw = customWallpaperConfigFor(cid, gid);
                if (cw && cw.uri) {
                    patchHit("customWallpaper");
                    return customWallpaperRenderLayer(cw, tree);
                }
            } catch (e) { dlog("W", "customWallpaper.chat", e); }
        }
        try {
            if (!enabled("customThemes") || !settings.customThemesBackground) return tree;
            const active = customThemesActiveEntry();
            const bg = active && active.background;
            if (!bg || !bg.url) return tree;
            const uri = themeWallpaperUri(bg.url);
            if (!uri) return tree;
            // blurRadius in pixels, as Revenge passes it, so a theme looks the same as it did there.
            const blur = Number.isFinite(bg.blur) && bg.blur > 0 ? bg.blur : 0;
            const bgColor = bg.color ? (parseThemeColor(bg.color) || {}).hex : undefined;
            return el(RN.View, {style:bgColor ? [THEME_BG_WRAP_STYLE, {backgroundColor:bgColor}] : THEME_BG_WRAP_STYLE},
                el(RN.Image, {
                    pointerEvents:"none",
                    source:themeWallpaperSource(uri),
                    resizeMode:"cover",
                    blurRadius:blur,
                    fadeDuration:0,
                    style:THEME_BG_LAYER_STYLE
                }),
                tree);
        } catch (e) { dlog("W", "customThemes.chat", e); return tree; }
    }
    function customThemesPersist() {
        if (!files || !customThemes.loaded) return;
        const payload = JSON.stringify({version:1, active:customThemes.active || "", themes:customThemes.list.slice(0, THEMES_MAX)});
        if (payload.length > THEMES_MAX_BYTES) return;
        Promise.resolve().then(() => files.writeFile("documents", THEMES_FILE, payload, "utf8")).catch(() => {});
    }
    function customThemesRestore() {
        if (customThemes.loaded || customThemes.loading || !files) return;
        let constants;
        try { constants = typeof files.getConstants === "function" ? files.getConstants() : files; } catch (_) { constants = {}; }
        const dir = constants && constants.DocumentsDirPath;
        if (typeof dir !== "string") { customThemes.loaded = true; return; }
        const path = dir.replace(/\/$/, "") + "/" + THEMES_FILE;
        customThemes.loading = true;
        Promise.resolve().then(() => files.fileExists(path)).then(exists => exists ? files.readFile(path, "utf8") : null).then(text => {
            if (text && text.length <= THEMES_MAX_BYTES) {
                const parsed = safeJsonParse(text, null);
                if (parsed && typeof parsed === "object" && Array.isArray(parsed.themes)) {
                    const loadedList = [];
                    parsed.themes.slice(0, THEMES_MAX).forEach(item => {
                        try {
                            const clean = sanitizeThemeSpec(item, item && typeof item.url === "string" ? item.url : item && typeof item.id === "string" ? item.id : "");
                            if (item && typeof item.id === "string" && item.id) clean.id = item.id;
                            if (!loadedList.some(x => x.id === clean.id)) loadedList.push(clean);
                        } catch (_) { void _; }
                    });
                    if (!customThemes.list.length) customThemes.list = loadedList;
                    if (!customThemes.active && typeof parsed.active === "string" &&
                        (customThemes.list.some(t => t.id === parsed.active) || BUILTIN_THEMES.some(t => t.id === parsed.active)))
                        customThemes.active = parsed.active;
                }
            }
        }).catch(() => {}).then(() => {
            customThemes.loading = false;
            customThemes.loaded = true;
            if (enabled("customThemes")) customThemesApply();
            notify("customThemes");
        });
    }
    function customThemesInstallFromUrl(rawUrl, onDone) {
        const url = normalizeThemeUrl(rawUrl);
        if (!url) {
            customThemes.error = tr("Enter a valid https:// or http:// link to a theme .json file.");
            notify("customThemes");
            return Promise.resolve(false);
        }
        if (typeof global.fetch !== "function") {
            customThemes.error = tr("Can't reach the internet right now. Try again in a moment.");
            notify("customThemes");
            return Promise.resolve(false);
        }
        customThemes.installing = true;
        customThemes.error = "";
        notify("customThemes");
        let timer;
        const timeout = new Promise((_, reject) => {
            timer = later(() => reject(new Error(tr("Theme download timed out."))), THEMES_TIMEOUT_MS, false);
        });
        return Promise.race([
            Promise.resolve().then(() => global.fetch(url, {method:"GET", headers:{Accept:"application/json, text/plain, */*"}})).then(res => {
                if (!res || !res.ok) throw new Error(tr("Couldn't download theme (HTTP {status}).", {status:res && res.status || "error"}));
                return res.text();
            }),
            timeout
        ]).then(text => {
            if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
            if (typeof text !== "string" || !text.trim()) throw new Error(tr("The link returned an empty file."));
            if (text.length > THEMES_MAX_BYTES) throw new Error(tr("That theme file is too large."));
            let json;
            try { json = JSON.parse(text); } catch (_) { throw new Error(tr("That link didn't return valid JSON.")); }
            const spec = sanitizeThemeSpec(json, url);
            customThemes.loaded = true;
            customThemes.editCounter++;
            const existingIdx = customThemes.list.findIndex(t => t.id === spec.id || t.url && t.url === spec.url);
            if (existingIdx >= 0) customThemes.list[existingIdx] = spec;
            else {
                if (customThemes.list.length >= THEMES_MAX) customThemes.list.pop();
                customThemes.list.unshift(spec);
            }
            customThemes.active = spec.id;
            customThemes.installing = false;
            customThemes.error = "";
            customThemesPersist();
            customThemesApply();
            reviewToast(reviewUI(), tr("Applied {name}", {name:spec.name}), bcIcon(7683, "CircleCheckIcon"));
            if (typeof onDone === "function") onDone();
            return true;
        }).catch(err => {
            if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
            customThemes.installing = false;
            customThemes.error = String(err && err.message || err);
            notify("customThemes");
            return false;
        });
    }
    function customThemesRemove(id) {
        customThemes.loaded = true;
        const idx = customThemes.list.findIndex(t => t.id === id);
        if (idx < 0) return;
        const removed = customThemes.list[idx];
        customThemes.list.splice(idx, 1);
        if (customThemes.active === id) customThemes.active = "";
        customThemesPersist();
        customThemesApply();
        reviewToast(reviewUI(), tr("Removed {name}", {name:removed.name}), bcIcon(5978, "TrashIcon"));
    }
    function customThemesClearAll() {
        customThemes.loaded = true;
        customThemes.list = [];
        customThemes.active = "";
        customThemes.error = "";
        customThemesPersist();
        customThemesApply();
        reviewToast(reviewUI(), "Themes cleared", bcIcon(5978, "TrashIcon"));
    }
    // A theme's own colors: the first key it sets wins, in Discord's newer names first.
    function themeColorOf(item, keys) {
        for (const key of keys) {
            const raw = item.rawColors && item.rawColors[key], sem = item.semanticColors && item.semanticColors[key];
            const value = typeof raw === "string" ? raw : Array.isArray(sem) ? sem[0] : null;
            if (typeof value === "string" && /^#[0-9a-f]{6}/i.test(value)) return value.slice(0, 7);
        }
        return null;
    }
    // Discord's own dark colors, fixed: a theme rewrites the live tokens in place, so they can't be read back here.
    const THEME_DISCORD_COLORS = {bg:"#313338", card:"#2b2d31", accent:"#5865f2", text:"#dbdee1", strong:"#f2f3f5"};
    function themePalette(item) {
        if (!item) return THEME_DISCORD_COLORS;
        const D = THEME_DISCORD_COLORS;
        return {bg:themeColorOf(item, ["BACKGROUND_PRIMARY", "BACKGROUND_BASE_LOWER", "BG_BASE_PRIMARY", "CHAT_BACKGROUND", "PRIMARY_600"]) || D.bg,
            card:themeColorOf(item, ["BACKGROUND_SECONDARY", "BACKGROUND_BASE_LOW", "CARD_PRIMARY_BG", "BACKGROUND_TERTIARY", "PRIMARY_630"]) || D.card,
            accent:themeColorOf(item, ["BRAND_500", "BRAND_EXPERIMENT", "BACKGROUND_BRAND", "TEXT_BRAND", "BLURPLE_50", "BRAND_360"]) || D.accent,
            text:themeColorOf(item, ["TEXT_NORMAL", "TEXT_DEFAULT", "TEXT_PRIMARY", "PRIMARY_230"]) || D.text,
            strong:themeColorOf(item, ["HEADER_PRIMARY", "TEXT_STRONG", "TEXT_PRIMARY", "PRIMARY_100"]) || D.strong};
    }
    // A tiny chat drawn in a theme's own colors: someone's message, your reply bubble and a button in the accent.
    function themeMiniChat(p) {
        const bar = (width, color, opacity) => el(RN.View, {style:{width, height:6, borderRadius:3, backgroundColor:color, opacity}});
        return el(RN.View, {style:{height:84, borderRadius:12, backgroundColor:p.bg, padding:10, gap:6, overflow:"hidden"}},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                el(RN.View, {style:{width:16, height:16, borderRadius:8, backgroundColor:p.accent}}), bar("45%", p.strong, 0.95)),
            el(RN.View, {style:{paddingLeft:22, gap:5}}, bar("85%", p.text, 0.6), bar("60%", p.text, 0.6)),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6, marginTop:"auto"}},
                el(RN.View, {style:{flex:1, height:16, borderRadius:8, backgroundColor:p.card}}),
                el(RN.View, {style:{width:16, height:16, borderRadius:8, backgroundColor:p.accent}})));
    }
    const THEME_TILE_DARK = {tile:{width:"48%", borderRadius:16, padding:4, borderWidth:2, borderColor:"transparent", backgroundColor:"#2b2d31"},
        on:{borderColor:"#5865f2"}, check:{position:"absolute", top:10, right:10, width:22, height:22, borderRadius:11, alignItems:"center", justifyContent:"center", backgroundColor:"#5865f2"},
        add:{width:"48%", borderRadius:16, borderWidth:2, borderStyle:"dashed", borderColor:"#4e5058", alignItems:"center", justifyContent:"center", padding:12, gap:8, minHeight:132},
        addIcon:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"}};
    function useThemeTileStyles() {
        return useThemed("themeTile", c => ({tile:cloneRecord(THEME_TILE_DARK.tile, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            on:{borderColor:c.BACKGROUND_BRAND || "#5865f2"}, check:cloneRecord(THEME_TILE_DARK.check, {backgroundColor:c.BACKGROUND_BRAND || "#5865f2"}),
            add:cloneRecord(THEME_TILE_DARK.add, {borderColor:c.BORDER_STRONG || c.BACKGROUND_MOD_STRONG || "#4e5058"}),
            addIcon:cloneRecord(THEME_TILE_DARK.addIcon, {backgroundColor:c.BACKGROUND_MOD_SUBTLE})}), THEME_TILE_DARK);
    }
    // One theme in the gallery: its mini chat, its name and one short line. The one in use has a ring and a check.
    function themeTile(s, opts) {
        const Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.View, Check = bcIcon(7636, "CheckmarkSmallIcon");
        const line = (value, variant, color, fallback) => Text ? el(Text, {variant, color, lineClamp:1, numberOfLines:1}, value) :
            el(RN.Text, {style:fallback, numberOfLines:1}, value);
        return el(Press, {key:opts.key, style:[s.tile, opts.selected ? s.on : null, {opacity:opts.disabled ? 0.5 : 1}],
            accessibilityRole:"radio", accessibilityLabel:opts.name, accessibilityHint:opts.sub || undefined,
            accessibilityState:{selected:!!opts.selected, disabled:!!opts.disabled}, disabled:!!opts.disabled,
            onPress:opts.onPress, onLongPress:opts.onLongPress, delayLongPress:400},
            themeMiniChat(opts.palette),
            opts.selected ? el(RN.View, {style:s.check, pointerEvents:"none"}, popIn("check:" + opts.key, el(Check, {size:"xs", color:"#ffffff"}))) : null,
            el(RN.View, {style:{paddingHorizontal:8, paddingTop:8, paddingBottom:6, gap:1}},
                line(opts.name, "text-sm/semibold", "text-strong", {color:"#f2f3f5", fontSize:14, fontWeight:"600"}),
                opts.sub ? line(opts.sub, "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12}) : null));
    }
    // SAF Storage Access Framework helper (#38 / #43): shared local folder link via Diagnostics.kt.
    const safState = {linked:false, name:"", loading:false, files:[]};
    function safCall(op, payload) {
        return diagCall("saf:" + op, payload ? JSON.stringify(payload) : undefined)
            .then(raw => safeJsonParse(raw, {ok:false}))
            .catch(() => ({ok:false}));
    }
    function safRefreshList() {
        safState.loading = true;
        return safCall("list").then(res => {
            safState.loading = false;
            safState.linked = !!(res && res.linked);
            safState.name = String((res && res.name) || "");
            safState.files = res && Array.isArray(res.files) ? res.files : [];
            notify("customThemes"); notify("customAddons"); notify("systemFont");
            return res;
        });
    }
    function customThemesSyncFromSaf(onDone) {
        return safCall("list").then(res => {
            if (!res || !res.linked) { showProblem("No folder linked", tr("Pick a Bettercord local folder first.")); return; }
            const list = Array.isArray(res.files) ? res.files : [];
            const themeFiles = list.filter(f => f && /\.(?:theme\.)?json$/i.test(f.name) && (f.folder === "" || f.folder === "themes"));
            const fontFiles = list.filter(f => f && /\.(?:ttf|otf|ttc)$/i.test(f.name) && (f.folder === "" || f.folder === "fonts"));
            let imported = 0, copiedFonts = 0;
            return themeFiles.reduce((p, f) => p.then(() => safCall("readText", {docId:f.docId}).then(r => {
                if (!r || !r.ok || !r.text) return;
                try {
                    const parsed = JSON.parse(r.text);
                    const spec = sanitizeThemeSpec(parsed, "saf:" + f.docId);
                    spec.id = "saf:" + f.name.replace(/[^\w.-]+/g, "_");
                    if (!spec.name || spec.name === "Custom theme") spec.name = f.name.replace(/\.(?:theme\.)?json$/i, "");
                    const idx = customThemes.list.findIndex(t => t.id === spec.id);
                    if (idx >= 0) customThemes.list[idx] = spec;
                    else customThemes.list.unshift(spec);
                    imported++;
                } catch (_) { void _; }
            })), Promise.resolve()).then(() => fontFiles.slice(0, 1).reduce((p, f) => p.then(() => safCall("copyFont", {docId:f.docId, name:f.name}).then(r => {
                if (r && r.ok) {
                    copiedFonts++;
                    if (features.systemFont && r.path) {
                        const labelName = String(r.name || f.name || "Imported font").replace(/\.(ttf|otf|ttc)$/i, "").slice(0, 120);
                        return fontFileCall("font", "import:" + JSON.stringify({path:r.path, name:labelName})).then(infoJson => {
                            fontFiles.font = fontFileInfo(infoJson);
                            notify("systemFont");
                        }).catch(() => {});
                    }
                }
            })), Promise.resolve())).then(() => {
                if (imported > 0) {
                    customThemes.loaded = true;
                    customThemes.editCounter++;
                    customThemesPersist();
                    customThemesApply();
                }
                if (copiedFonts > 0 && features.systemFont) { fontFiles.font = undefined; fontFileRefresh("font"); }
                reviewToast(reviewUI(), tr("Synced {t} theme(s), {f} font(s)", {t:imported, f:copiedFonts}), bcIcon(7683, "CircleCheckIcon"));
                if (typeof onDone === "function") onDone();
            });
        });
    }
    const THEME_EDITOR_GROUPS = [
        {key:"bg", label:"Backgrounds", slots:[["BACKGROUND_PRIMARY", "Primary surface", "#1e1e2e"], ["BACKGROUND_SECONDARY", "Sidebar & tabs", "#181825"], ["BACKGROUND_TERTIARY", "Base / Behind bars", "#11111b"], ["CHAT_BACKGROUND", "Chat canvas", "#1e1e2e"]]},
        {key:"surface", label:"Surfaces & Cards", slots:[["CARD_BACKGROUND_DEFAULT", "Cards & rows", "#181825"], ["BG_BASE_SECONDARY", "Modals & drawers", "#14141f"], ["BACKGROUND_MOD_SUBTLE", "Inputs & chips", "#2b2d31"], ["BACKGROUND_MENTIONED", "Mention tint", "#f0b232"]]},
        {key:"text", label:"Text & Headers", slots:[["TEXT_NORMAL", "Body text", "#cdd6f4"], ["TEXT_MUTED", "Muted & meta", "#a6adc8"], ["HEADER_PRIMARY", "Channel & screen headers", "#ffffff"]]},
        {key:"accent", label:"Accents & Status", slots:[["BRAND_500", "Primary Blurple / Accent", "#5865f2"], ["TEXT_LINK", "Links & mentions", "#7983f5"], ["TEXT_POSITIVE", "Positive / Online", "#23a55a"], ["TEXT_DANGER", "Danger / Errors", "#f23f43"]]}
    ];
    const THEME_STUDIO_STARTERS = [
        {label:"Obsidian OLED", palette:{BACKGROUND_PRIMARY:"#000000", BACKGROUND_SECONDARY:"#0a0a0c", BACKGROUND_TERTIARY:"#000000", CHAT_BACKGROUND:"#000000", CARD_BACKGROUND_DEFAULT:"#0c0c10", BG_BASE_SECONDARY:"#08080b", BACKGROUND_MOD_SUBTLE:"#16161c", BACKGROUND_MENTIONED:"#5865F2", TEXT_NORMAL:"#f2f3f5", TEXT_MUTED:"#8e9297", HEADER_PRIMARY:"#ffffff", BRAND_500:"#5865F2", TEXT_LINK:"#7983f5", TEXT_POSITIVE:"#23A55A", TEXT_DANGER:"#F23F43"}},
        {label:"Midnight Blurple", palette:{BACKGROUND_PRIMARY:"#181b2c", BACKGROUND_SECONDARY:"#121524", BACKGROUND_TERTIARY:"#0d101b", CHAT_BACKGROUND:"#181b2c", CARD_BACKGROUND_DEFAULT:"#1e2238", BG_BASE_SECONDARY:"#101320", BACKGROUND_MOD_SUBTLE:"#272c48", BACKGROUND_MENTIONED:"#5865F2", TEXT_NORMAL:"#e2e8f0", TEXT_MUTED:"#94a3b8", HEADER_PRIMARY:"#ffffff", BRAND_500:"#5865F2", TEXT_LINK:"#8ea1ff", TEXT_POSITIVE:"#45d483", TEXT_DANGER:"#f57376"}},
        {label:"Cyberpunk Neon", palette:{BACKGROUND_PRIMARY:"#0e0a1a", BACKGROUND_SECONDARY:"#150f29", BACKGROUND_TERTIARY:"#090612", CHAT_BACKGROUND:"#0e0a1a", CARD_BACKGROUND_DEFAULT:"#1a1333", BG_BASE_SECONDARY:"#110c21", BACKGROUND_MOD_SUBTLE:"#251b47", BACKGROUND_MENTIONED:"#ff2a85", TEXT_NORMAL:"#f5f0ff", TEXT_MUTED:"#b39ddb", HEADER_PRIMARY:"#ffffff", BRAND_500:"#00e5ff", TEXT_LINK:"#ff4ecd", TEXT_POSITIVE:"#00f59b", TEXT_DANGER:"#ff3864"}},
        {label:"Nord Frost", palette:{BACKGROUND_PRIMARY:"#2e3440", BACKGROUND_SECONDARY:"#272c36", BACKGROUND_TERTIARY:"#242933", CHAT_BACKGROUND:"#2e3440", CARD_BACKGROUND_DEFAULT:"#3b4252", BG_BASE_SECONDARY:"#242933", BACKGROUND_MOD_SUBTLE:"#434c5e", BACKGROUND_MENTIONED:"#88c0d0", TEXT_NORMAL:"#eceff4", TEXT_MUTED:"#d8dee9", HEADER_PRIMARY:"#ffffff", BRAND_500:"#88c0d0", TEXT_LINK:"#81a1c1", TEXT_POSITIVE:"#a3be8c", TEXT_DANGER:"#bf616a"}},
        {label:"Dracula Classic", palette:{BACKGROUND_PRIMARY:"#282a36", BACKGROUND_SECONDARY:"#21222c", BACKGROUND_TERTIARY:"#191a21", CHAT_BACKGROUND:"#282a36", CARD_BACKGROUND_DEFAULT:"#343746", BG_BASE_SECONDARY:"#21222c", BACKGROUND_MOD_SUBTLE:"#44475a", BACKGROUND_MENTIONED:"#bd93f9", TEXT_NORMAL:"#f8f8f2", TEXT_MUTED:"#9ea8d6", HEADER_PRIMARY:"#ffffff", BRAND_500:"#bd93f9", TEXT_LINK:"#8be9fd", TEXT_POSITIVE:"#50fa7b", TEXT_DANGER:"#ff5555"}},
        {label:"Sakura Rose", palette:{BACKGROUND_PRIMARY:"#231924", BACKGROUND_SECONDARY:"#1b131c", BACKGROUND_TERTIARY:"#130d14", CHAT_BACKGROUND:"#231924", CARD_BACKGROUND_DEFAULT:"#2c1f2e", BG_BASE_SECONDARY:"#1b131c", BACKGROUND_MOD_SUBTLE:"#39293b", BACKGROUND_MENTIONED:"#eb459e", TEXT_NORMAL:"#f7e7ef", TEXT_MUTED:"#c49eb2", HEADER_PRIMARY:"#ffffff", BRAND_500:"#EB459E", TEXT_LINK:"#f472b6", TEXT_POSITIVE:"#45d483", TEXT_DANGER:"#f57376"}},
        {label:"Emerald Terminal", palette:{BACKGROUND_PRIMARY:"#0d1712", BACKGROUND_SECONDARY:"#08110d", BACKGROUND_TERTIARY:"#050b08", CHAT_BACKGROUND:"#0d1712", CARD_BACKGROUND_DEFAULT:"#12211a", BG_BASE_SECONDARY:"#08110d", BACKGROUND_MOD_SUBTLE:"#1b3126", BACKGROUND_MODIFIER_SELECTED:"#1b3126", BACKGROUND_MENTIONED:"#23a55a", TEXT_NORMAL:"#d8f5e3", TEXT_MUTED:"#78b38d", HEADER_PRIMARY:"#ffffff", BRAND_500:"#23A55A", TEXT_LINK:"#45d483", TEXT_POSITIVE:"#45d483", TEXT_DANGER:"#f57376"}}
    ];
    function themeWcagRatio(fgHex, bgHex) {
        const lum = hex => {
            const [r, g, b] = parseHexRgb(hex);
            const c = v => { const s = v / 255; return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4); };
            return 0.2126 * c(r) + 0.7152 * c(g) + 0.0722 * c(b);
        };
        const l1 = lum(fgHex), l2 = lum(bgHex);
        return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
    }
