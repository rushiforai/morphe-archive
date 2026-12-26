    function LiveThemeStudioModal(props) {
        useLanguage();
        const ui = reviewUI();
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
        const seed = props.initial || {name:"My Custom Theme", bg:"#1e1e2e", sec:"#181825", ter:"#11111b", chat:"#1e1e2e", text:"#cdd6f4", muted:"#a6adc8", header:"#ffffff", accent:"#5865f2", link:"#7983f5"};
        const slotDefaults = {
            BACKGROUND_PRIMARY:themeColorOf(seed, ["BACKGROUND_PRIMARY", "PRIMARY_600"]) || "#1e1e2e",
            BACKGROUND_SECONDARY:themeColorOf(seed, ["BACKGROUND_SECONDARY", "PRIMARY_630"]) || "#181825",
            BACKGROUND_TERTIARY:themeColorOf(seed, ["BACKGROUND_TERTIARY", "PRIMARY_660"]) || "#11111b",
            CHAT_BACKGROUND:themeColorOf(seed, ["CHAT_BACKGROUND", "BACKGROUND_PRIMARY"]) || "#1e1e2e",
            CARD_BACKGROUND_DEFAULT:themeColorOf(seed, ["CARD_BACKGROUND_DEFAULT", "BACKGROUND_SECONDARY"]) || "#181825",
            BG_BASE_SECONDARY:themeColorOf(seed, ["BG_BASE_SECONDARY", "BACKGROUND_SECONDARY"]) || "#14141f",
            BACKGROUND_MOD_SUBTLE:themeColorOf(seed, ["BACKGROUND_MOD_SUBTLE", "CHANNELTEXTAREA_BACKGROUND"]) || "#2b2d31",
            BACKGROUND_MENTIONED:themeColorOf(seed, ["BACKGROUND_MENTIONED", "BRAND_500"]) || "#5865f2",
            TEXT_NORMAL:themeColorOf(seed, ["TEXT_NORMAL"]) || "#cdd6f4",
            TEXT_MUTED:themeColorOf(seed, ["TEXT_MUTED"]) || "#a6adc8",
            HEADER_PRIMARY:themeColorOf(seed, ["HEADER_PRIMARY"]) || "#ffffff",
            BRAND_500:themeColorOf(seed, ["BRAND_500"]) || "#5865f2",
            TEXT_LINK:themeColorOf(seed, ["TEXT_LINK"]) || "#7983f5",
            TEXT_POSITIVE:themeColorOf(seed, ["TEXT_POSITIVE"]) || "#23a55a",
            TEXT_DANGER:themeColorOf(seed, ["TEXT_DANGER"]) || "#f23f43"
        };
        const [name, setName] = React.useState(String(seed.name || "My Bettercord Theme"));
        const [palette, setPalette] = React.useState(slotDefaults);
        const [bgUrl, setBgUrl] = React.useState(String((seed.background && seed.background.url) || ""));
        const [bgAlpha, setBgAlpha] = React.useState(() => {
            const a = seed.background && Number(seed.background.alpha);
            return Number.isFinite(a) ? Math.max(20, Math.min(100, Math.round(a * 100))) : 75;
        });
        const [undoStack, setUndoStack] = React.useState([]);
        const [groupKey, setGroupKey] = React.useState("bg");
        const [slotKey, setSlotKey] = React.useState("BACKGROUND_PRIMARY");
        const curHex = (palette[slotKey] || "#5865F2").toUpperCase();
        const [hexInput, setHexInput] = React.useState(curHex);
        React.useEffect(() => { setHexInput(curHex); }, [curHex, slotKey]);
        const updateSlot = (k, nextHex) => {
            const clean = /^#?[0-9a-fA-F]{6}$/.test(String(nextHex || "").trim()) ? ("#" + String(nextHex).trim().replace(/^#/, "")).toUpperCase() : null;
            if (!clean || clean === palette[k]) return;
            setUndoStack(prev => prev.concat([palette]).slice(-15));
            setPalette(prev => cloneRecord(prev, {[k]:clean}));
        };
        const autoFixContrast = () => {
            setUndoStack(prev => prev.concat([palette]).slice(-15));
            const [br, bg, bb] = parseHexRgb(palette.CHAT_BACKGROUND);
            const isLight = (br * 299 + bg * 587 + bb * 114) / 1000 > 135;
            setPalette(prev => cloneRecord(prev, {
                TEXT_NORMAL:isLight ? "#1a1c22" : "#f2f3f5",
                HEADER_PRIMARY:isLight ? "#060607" : "#ffffff",
                TEXT_MUTED:isLight ? "#4e5058" : "#b5bac1"
            }));
            reviewToast(ui, "Adjusted text contrast cleanly", bcIcon(7683, "CircleCheckIcon"));
        };
        const makeOled = () => {
            setUndoStack(prev => prev.concat([palette]).slice(-15));
            setPalette(prev => cloneRecord(prev, {
                BACKGROUND_PRIMARY:"#000000", BACKGROUND_SECONDARY:"#08080a", BACKGROUND_TERTIARY:"#000000",
                CHAT_BACKGROUND:"#000000", CARD_BACKGROUND_DEFAULT:"#0c0c10", BG_BASE_SECONDARY:"#060608",
                BACKGROUND_MOD_SUBTLE:"#16161c", TEXT_NORMAL:"#f2f3f5", HEADER_PRIMARY:"#ffffff"
            }));
            reviewToast(ui, "Applied pitch-black OLED surfaces", bcIcon(17540, "EyeDropperIcon"));
        };
        const pasteJsonFromClipboard = () => {
            const clip = ui.clipboard || RN && RN.Clipboard;
            if (!clip || typeof clip.getString !== "function") return;
            Promise.resolve(clip.getString()).then(raw => {
                const parsed = safeJsonParse(String(raw || "").trim(), null);
                if (!parsed || typeof parsed !== "object" || (!parsed.semanticColors && !parsed.rawColors)) {
                    reviewToast(ui, "Clipboard has no valid theme JSON", bcIcon(8104, "WarningIcon"));
                    return;
                }
                setUndoStack(prev => prev.concat([palette]).slice(-15));
                if (parsed.name) setName(String(parsed.name).slice(0, 40));
                if (parsed.background && parsed.background.url) setBgUrl(String(parsed.background.url));
                const next = Object.assign({}, palette);
                Object.keys(next).forEach(sk => { const c = themeColorOf(parsed, [sk]); if (c) next[sk] = c; });
                setPalette(next);
                reviewToast(ui, "Loaded theme JSON into Studio", bcIcon(7683, "CircleCheckIcon"));
            }).catch(() => {});
        };
        const [r, g, b] = parseHexRgb(curHex);
        const stepRgb = (idx, delta) => {
            const arr = [r, g, b]; arr[idx] = Math.max(0, Math.min(255, arr[idx] + delta));
            updateSlot(slotKey, rgbToHexStr(arr[0], arr[1], arr[2]));
        };
        const buildSpec = () => {
            const out = {
                id:"studio-" + name.toLowerCase().replace(/[^a-z0-9]+/g, "-").slice(0, 24),
                name:name.trim() || "My Bettercord Theme",
                authors:"Bettercord Theme Studio",
                rawColors:{PRIMARY_600:palette.BACKGROUND_PRIMARY, PRIMARY_630:palette.BACKGROUND_SECONDARY, PRIMARY_660:palette.BACKGROUND_TERTIARY, BRAND_500:palette.BRAND_500},
                semanticColors:{
                    BACKGROUND_PRIMARY:[palette.BACKGROUND_PRIMARY], BACKGROUND_MOBILE_PRIMARY:[palette.BACKGROUND_PRIMARY],
                    BACKGROUND_SECONDARY:[palette.BACKGROUND_SECONDARY], BACKGROUND_MOBILE_SECONDARY:[palette.BACKGROUND_SECONDARY],
                    BACKGROUND_TERTIARY:[palette.BACKGROUND_TERTIARY], CHAT_BACKGROUND:[palette.CHAT_BACKGROUND],
                    BG_BASE_PRIMARY:[palette.BACKGROUND_PRIMARY], BG_BASE_SECONDARY:[palette.BG_BASE_SECONDARY],
                    CARD_BACKGROUND_DEFAULT:[palette.CARD_BACKGROUND_DEFAULT], CARD_PRIMARY_BG:[palette.CARD_BACKGROUND_DEFAULT],
                    BACKGROUND_MOD_SUBTLE:[palette.BACKGROUND_MOD_SUBTLE], CHANNELTEXTAREA_BACKGROUND:[palette.BACKGROUND_MOD_SUBTLE],
                    BACKGROUND_MENTIONED:[palette.BACKGROUND_MENTIONED], TEXT_NORMAL:[palette.TEXT_NORMAL],
                    TEXT_MUTED:[palette.TEXT_MUTED], HEADER_PRIMARY:[palette.HEADER_PRIMARY], TEXT_LINK:[palette.TEXT_LINK],
                    TEXT_POSITIVE:[palette.TEXT_POSITIVE], TEXT_DANGER:[palette.TEXT_DANGER]
                }
            };
            const u = bgUrl.trim();
            if (/^https?:\/\//i.test(u)) out.background = {url:u, alpha:Math.max(0.2, Math.min(1, bgAlpha / 100))};
            return out;
        };
        const saveAndApply = () => {
            const spec = sanitizeThemeSpec(buildSpec(), "studio:" + name);
            customThemes.loaded = true;
            customThemes.editCounter++;
            const idx = customThemes.list.findIndex(t => t.id === spec.id);
            if (idx >= 0) customThemes.list[idx] = spec; else customThemes.list.unshift(spec);
            customThemes.active = spec.id;
            customThemesPersist();
            customThemesApply();
            reviewToast(ui, tr("Saved & applied {name}", {name:spec.name}), bcIcon(7683, "CircleCheckIcon"));
            if (props.onDone) props.onDone();
        };
        const exportJson = () => {
            const jsonText = JSON.stringify(buildSpec(), null, 2);
            const fname = (name.trim() || "bettercord-theme").replace(/[^\w.-]+/g, "_") + ".theme.json";
            safCall("status").then(st => {
                if (st && st.linked) return safCall("writeText", {name:fname, subDir:"themes", mime:"application/json", content:jsonText})
                    .then(() => reviewToast(ui, tr("Saved {name} to local folder", {name:fname}), bcIcon(7683, "CircleCheckIcon")));
                (ui.clipboard || RN.Clipboard).setString(jsonText);
                reviewToast(ui, tr("Theme JSON copied"), bcIcon(5971, "CopyIcon"));
            }).catch(() => {
                (ui.clipboard || RN.Clipboard).setString(jsonText);
                reviewToast(ui, tr("Theme JSON copied"), bcIcon(5971, "CopyIcon"));
            });
        };
        const activeGroup = THEME_EDITOR_GROUPS.find(grp => grp.key === groupKey) || THEME_EDITOR_GROUPS[0];
        const contrastRatio = themeWcagRatio(palette.TEXT_NORMAL, palette.CHAT_BACKGROUND);
        const lowContrast = contrastRatio < 4.5;
        const preview = el(RN.View, {key:"live-mock", style:{borderRadius:14, borderWidth:1, borderColor:lowContrast ? "#f2a93b" : "rgba(255,255,255,0.14)", overflow:"hidden", backgroundColor:palette.BACKGROUND_TERTIARY}},
            el(RN.View, {style:{flexDirection:"row", height:142}},
                el(RN.View, {style:{width:42, backgroundColor:palette.BACKGROUND_TERTIARY, alignItems:"center", paddingTop:10, gap:8}},
                    el(RN.View, {style:{width:26, height:26, borderRadius:10, backgroundColor:palette.BRAND_500}}),
                    el(RN.View, {style:{width:24, height:24, borderRadius:12, backgroundColor:palette.BACKGROUND_SECONDARY}})),
                el(RN.View, {style:{flex:1, backgroundColor:palette.CHAT_BACKGROUND, padding:10, justifyContent:"space-between"}},
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", backgroundColor:palette.BACKGROUND_SECONDARY, borderRadius:8, paddingHorizontal:8, paddingVertical:4}},
                        el(RN.Text, {style:{color:palette.HEADER_PRIMARY, fontSize:12, fontWeight:"700"}}, "# theme-preview"),
                        el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:4}},
                            el(RN.View, {style:{paddingHorizontal:6, paddingVertical:2, borderRadius:6, backgroundColor:lowContrast ? "rgba(242,169,59,0.24)" : "rgba(35,165,90,0.24)"}},
                                el(RN.Text, {style:{color:lowContrast ? "#f2a93b" : "#45d483", fontSize:12, fontWeight:"700"}}, (lowContrast ? "\u26A0 " : "AA ") + contrastRatio.toFixed(1) + ":1")),
                            el(RN.View, {style:{paddingHorizontal:6, paddingVertical:2, borderRadius:6, backgroundColor:palette.BRAND_500}},
                                el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, "LIVE")))),
                    el(RN.View, {style:{gap:4}},
                        el(RN.Text, {style:{color:palette.HEADER_PRIMARY, fontSize:12, fontWeight:"700"}}, "Bettercord Preview"),
                        el(RN.Text, {style:{color:palette.TEXT_NORMAL, fontSize:12}}, "Check readability & ", el(RN.Text, {style:{color:palette.TEXT_LINK}}, "discord.gg/theme"), "!"),
                        el(RN.Text, {style:{color:palette.TEXT_MUTED, fontSize:12}}, "Today at 4:20 PM")),
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:6}},
                        el(RN.View, {style:{flex:1, height:24, borderRadius:12, backgroundColor:palette.BACKGROUND_MOD_SUBTLE || palette.BACKGROUND_PRIMARY, borderWidth:1, borderColor:palette.CARD_BACKGROUND_DEFAULT || palette.BACKGROUND_SECONDARY, justifyContent:"center", paddingHorizontal:8}},
                            el(RN.Text, {style:{color:palette.TEXT_MUTED, fontSize:12}}, "Message #theme-preview")),
                        el(RN.View, {style:{width:24, height:24, borderRadius:12, backgroundColor:palette.BRAND_500}})))));
        return el(RN.View, {key:"studio", style:{padding:12, gap:10, backgroundColor:"#18191d", borderRadius:14, borderWidth:1, borderColor:"rgba(255,255,255,0.08)"}},
            preview,
            lowContrast ? el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between", gap:8}},
                el(RN.Text, {style:{flex:1, color:"#f2a93b", fontSize:12, fontWeight:"600"}}, tr("Low text contrast ({ratio}:1 < 4.5:1) — lighten Body Text or darken Chat Canvas.", {ratio:contrastRatio.toFixed(1)})),
                el(Press, {onPress:autoFixContrast, style:{paddingHorizontal:10, paddingVertical:5, borderRadius:8, backgroundColor:"#f0b23233", borderWidth:1, borderColor:"#f0b232"}},
                    el(RN.Text, {style:{color:"#f2a93b", fontSize:12, fontWeight:"700"}}, tr("Fix Contrast")))) : null,
            el(RN.ScrollView || RN.View, {horizontal:true, showsHorizontalScrollIndicator:false, contentContainerStyle:{flexDirection:"row", gap:6}},
                el(Press, {key:"act-oled", onPress:makeOled, style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"#000", borderWidth:1, borderColor:"rgba(255,255,255,0.22)"}},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, tr("OLED Black"))),
                el(Press, {key:"act-paste", onPress:pasteJsonFromClipboard, style:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"#23252a", borderWidth:1, borderColor:"rgba(255,255,255,0.16)"}},
                    el(RN.Text, {style:{color:"#c9cdfb", fontSize:12, fontWeight:"700"}}, tr("Paste JSON"))),
                THEME_STUDIO_STARTERS.map(st => el(Press, {key:st.label, onPress:() => {
                    setUndoStack(prev => prev.concat([palette]).slice(-15));
                    setName(st.label);
                    setPalette(prev => Object.assign({}, prev, st.palette));
                }, style:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"#23252a", borderWidth:1, borderColor:"rgba(255,255,255,0.1)"}},
                    el(RN.View, {style:{width:10, height:10, borderRadius:5, backgroundColor:st.palette.BRAND_500}}),
                    el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"600"}}, tr(st.label))))),
            ui.TextInput ? el(ui.TextInput, {value:name, onChange:t => setName(String(t || "")), placeholder:tr("Theme name"), maxLength:40}) :
                el(RN.TextInput, {value:name, onChangeText:t => setName(String(t || "")), placeholder:tr("Theme name"), maxLength:40, style:{color:"#f2f3f5", fontSize:15, paddingVertical:6}}),
            el(RN.View, {style:{flexDirection:"row", gap:6, flexWrap:"wrap"}},
                THEME_EDITOR_GROUPS.map(grp => el(Press, {key:grp.key, onPress:() => { setGroupKey(grp.key); setSlotKey(grp.slots[0][0]); },
                    style:{paddingHorizontal:10, paddingVertical:6, borderRadius:10, backgroundColor:groupKey === grp.key ? "#5865F2" : "#2b2d31"}},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, tr(grp.label))))),
            el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}},
                activeGroup.slots.map(([k, lbl]) => el(Press, {key:k, onPress:() => setSlotKey(k),
                    style:{flexDirection:"row", alignItems:"center", gap:6, paddingHorizontal:9, paddingVertical:6, borderRadius:10, backgroundColor:slotKey === k ? "rgba(88,101,242,0.28)" : "#23252a", borderWidth:1, borderColor:slotKey === k ? "#5865F2" : "rgba(255,255,255,0.08)"}},
                    el(RN.View, {style:{width:14, height:14, borderRadius:7, backgroundColor:palette[k], borderWidth:1, borderColor:"rgba(255,255,255,0.35)"}}),
                    el(RN.Text, {style:{color:"#f2f3f5", fontSize:12, fontWeight:"600"}}, tr(lbl))))),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                el(RN.View, {style:{width:26, height:26, borderRadius:8, backgroundColor:curHex, borderWidth:1, borderColor:"rgba(255,255,255,0.3)"}}),
                el(RN.View, {style:{flex:1}}, ui.TextInput ? el(ui.TextInput, {value:hexInput, onChange:t => setHexInput(String(t || "").toUpperCase()), maxLength:7}) :
                    el(RN.TextInput, {value:hexInput, onChangeText:t => setHexInput(String(t || "").toUpperCase()), maxLength:7, style:{color:"#f2f3f5", fontSize:14}})),
                el(Press, {onPress:() => {
                    const clip = ui.clipboard || (RN && RN.Clipboard);
                    if (!clip || typeof clip.getString !== "function") return;
                    Promise.resolve(clip.getString()).then(raw => {
                        const hexMatch = String(raw || "").trim().match(/#?([0-9a-fA-F]{6})/);
                        if (!hexMatch) { reviewToast(ui, tr("Clipboard has no 6-digit hex color"), bcIcon(8104, "WarningIcon")); return; }
                        const hx = "#" + hexMatch[1].toUpperCase();
                        setHexInput(hx); updateSlot(slotKey, hx);
                    }).catch(() => {});
                }, style:{paddingHorizontal:10, paddingVertical:6, borderRadius:8, backgroundColor:palette.BACKGROUND_SECONDARY}},
                    el(RN.Text, {style:{color:"#dbdee1", fontSize:12, fontWeight:"700"}}, tr("Paste"))),
                el(Press, {onPress:() => updateSlot(slotKey, hexInput), style:{paddingHorizontal:10, paddingVertical:6, borderRadius:8, backgroundColor:"#5865F2"}},
                    el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, tr("Set")))),
            el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", gap:6}},
                ["#000000", "#11111b", "#1e1e2e", "#2b2d31", "#313338", "#5865F2", "#23A55A", "#EB459E", "#ED4245", "#F2F3F5"].map(sw =>
                    el(Press, {key:sw, onPress:() => updateSlot(slotKey, sw), style:{width:24, height:24, borderRadius:12, backgroundColor:sw, borderWidth:curHex === sw ? 2 : 1, borderColor:curHex === sw ? "#fff" : "rgba(255,255,255,0.22)"}}))),
            el(RN.View, {style:{flexDirection:"row", justifyContent:"space-between", gap:6}},
                [["R", 0, r], ["G", 1, g], ["B", 2, b]].map(([cLbl, idx, val]) =>
                    el(RN.View, {key:cLbl, style:{flex:1, flexDirection:"row", alignItems:"center", justifyContent:"space-between", backgroundColor:"#23252a", borderRadius:8, paddingHorizontal:6, paddingVertical:4}},
                        el(Press, {onPress:() => stepRgb(idx, -16)}, el(RN.Text, {style:{color:"#b5bac1", fontWeight:"700", paddingHorizontal:4}}, "-")),
                        el(RN.Text, {style:{color:"#f2f3f5", fontSize:12, fontWeight:"700"}}, cLbl + " " + val),
                        el(Press, {onPress:() => stepRgb(idx, 16)}, el(RN.Text, {style:{color:"#b5bac1", fontWeight:"700", paddingHorizontal:4}}, "+"))))),
            el(RN.View, {style:{gap:6, paddingTop:4, borderTopWidth:1, borderTopColor:"rgba(255,255,255,0.06)"}},
                el(RN.Text, {style:{color:"#b5bac1", fontSize:12, fontWeight:"700"}}, tr("Theme background image (optional)")),
                ui.TextInput ? el(ui.TextInput, {value:bgUrl, onChange:t => setBgUrl(String(t || "")), placeholder:"https://.../wallpaper.png", maxLength:512}) :
                    el(RN.TextInput, {value:bgUrl, onChangeText:t => setBgUrl(String(t || "")), placeholder:"https://.../wallpaper.png", maxLength:512, style:{color:"#f2f3f5", fontSize:13, paddingVertical:4}}),
                /^https?:\/\//i.test(bgUrl.trim()) ? el(RN.View, {style:{flexDirection:"row", alignItems:"center", justifyContent:"space-between"}},
                    el(RN.Text, {style:{color:"#dbdee1", fontSize:12}}, tr("Background visibility: {n}%", {n:bgAlpha})),
                    el(RN.View, {style:{flexDirection:"row", gap:6}},
                        el(Press, {onPress:() => setBgAlpha(a => Math.max(20, a - 10)), style:{paddingHorizontal:8, paddingVertical:3, borderRadius:6, backgroundColor:palette.BACKGROUND_SECONDARY}}, el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, "-10%")),
                        el(Press, {onPress:() => setBgAlpha(a => Math.min(100, a + 10)), style:{paddingHorizontal:8, paddingVertical:3, borderRadius:6, backgroundColor:palette.BACKGROUND_SECONDARY}}, el(RN.Text, {style:{color:"#fff", fontSize:12, fontWeight:"700"}}, "+10%")))) : null),
            el(RN.View, {style:{flexDirection:"row", gap:8, marginTop:4}},
                el(Press, {disabled:!undoStack.length, onPress:() => { const prev = undoStack[undoStack.length - 1]; if (prev) { setUndoStack(u => u.slice(0, -1)); setPalette(prev); } },
                    style:{paddingHorizontal:12, paddingVertical:9, borderRadius:10, backgroundColor:palette.BACKGROUND_SECONDARY, opacity:undoStack.length ? 1 : 0.45}},
                    el(RN.Text, {style:{color:"#f2f3f5", fontWeight:"700", fontSize:12}}, tr("Undo"))),
                el(Press, {onPress:exportJson, style:{paddingHorizontal:12, paddingVertical:9, borderRadius:10, backgroundColor:palette.BACKGROUND_SECONDARY}},
                    el(RN.Text, {style:{color:"#f2f3f5", fontWeight:"700", fontSize:12}}, tr("Export JSON"))),
                el(Press, {onPress:saveAndApply, style:{flex:1, alignItems:"center", paddingVertical:9, borderRadius:10, backgroundColor:"#5865F2"}},
                    el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:12}}, tr("Save & Apply"))))
        );
    }
    function customThemesUse(id) {
        if (!enabled("customThemes") || customThemes.installing || customThemes.active === id) return;
        haptic("SELECTION"); animateLayout();
        customThemes.loaded = true;
        customThemes.active = id;
        customThemes.error = "";
        customThemesPersist();
        customThemesApply();
    }
    function CustomThemesSettings() {
        useSettings("customThemes");
        useLanguage();
        const [urlDraft, setUrlDraft] = React.useState("");
        const [studioOpen, setStudioOpen] = React.useState(false);
        const [studioSeed, setStudioSeed] = React.useState(null);
        React.useEffect(() => { safCall("status").then(st => { if (st && st.linked) safRefreshList(); }); }, []);
        const ui = reviewUI();
        React.useEffect(() => {
            if (enabled("customThemes")) customThemesRestore();
        }, []);
        if (!React || !RN) return null;
        const s = useThemeTileStyles();
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.View;
        const on = enabled("customThemes"), busy = customThemes.installing;
        const canInstall = on && !busy && /^https?:\/\/\S+/i.test(urlDraft.trim());
        const onInstall = () => {
            if (!canInstall) return;
            customThemesInstallFromUrl(urlDraft, () => setUrlDraft(""));
        };
        const onPaste = () => {
            if (!on || busy) return;
            const clip = ui.clipboard || RN.Clipboard;
            if (!clip || typeof clip.getString !== "function") return;
            Promise.resolve().then(() => clip.getString()).then(str => {
                if (typeof str === "string" && str.trim()) setUrlDraft(str.trim());
            }).catch(() => {});
        };
        const inputProps = {
            value:urlDraft,
            autoCapitalize:"none",
            autoCorrect:false,
            keyboardType:"url",
            placeholder:tr("https://.../theme.json"),
            onSubmitEditing:onInstall,
            returnKeyType:"go",
            editable:on && !busy,
            isDisabled:!on || busy
        };
        // One field and one button: Paste while the box is empty, Install once it has a link.
        const empty = !urlDraft.trim();
        const urlInput = inputWithButton(ui, "input", Object.assign({label:tr("Theme JSON link")}, inputProps), text => setUrlDraft(String(text || "")),
            busy ? "Installing…" : empty ? "Paste" : "Install", empty ? onPaste : onInstall, empty ? !on || busy : !canInstall);
        const text = (value, variant, color, fallback) => Text ? el(Text, {variant, color}, value) : el(RN.Text, {style:fallback}, value);
        // The gallery: Discord's own colors first, then every installed theme, then a tile to find more.
        const active = customThemesActiveEntry();
        const tiles = [themeTile(s, {key:"discord", name:tr("Discord's colors"), sub:!active ? tr("In use") : tr("Default"), palette:THEME_DISCORD_COLORS,
            selected:on && !active, disabled:!on || busy, onPress:() => customThemesUse("")})];
        BUILTIN_THEMES.forEach(item => {
            const selected = !!active && active.id === item.id;
            tiles.push(themeTile(s, {key:item.id, name:item.name, sub:selected ? tr("In use") : tr("Built-in"), palette:themePalette(item),
                selected, disabled:!on || busy, onPress:() => customThemesUse(item.id),
                onLongPress:() => openSimpleSheet("BettercordThemeBuiltin", item.name, [
                    {label:tr("Clone & edit in Theme Studio"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordThemeBuiltin");
                        setStudioSeed(cloneRecord(item, {name:item.name + " Copy"}));
                        setStudioOpen(true);
                    }}
                ])}));
        });
        customThemes.list.forEach(item => {
            if (!item) return;
            const selected = !!active && active.id === item.id;
            const sub = selected ? tr("In use") : item.authors ? tr("by {author}", {author:item.authors}) : item.background && item.background.url ? tr("Background image") : "";
            tiles.push(themeTile(s, {key:"theme:" + item.id, name:item.name, sub, palette:themePalette(item), selected, disabled:!on || busy,
                onPress:() => customThemesUse(item.id),
                onLongPress:() => openSimpleSheet("BettercordThemeItem", item.name, [
                    {label:tr("Edit in Theme Studio"), IconComponent:bcIcon(10051, "PencilIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordThemeItem");
                        setStudioSeed(item);
                        setStudioOpen(true);
                    }},
                    {label:tr("Duplicate theme"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordThemeItem");
                        setStudioSeed(cloneRecord(item, {name:item.name + " Copy"}));
                        setStudioOpen(true);
                    }},
                    {label:tr("Copy theme JSON"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordThemeItem");
                        saveMediaCopyUrl("Theme JSON copied", JSON.stringify(item, null, 2));
                    }},
                    {label:tr("Remove theme"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => {
                        hideReviewSheet(ui, "BettercordThemeItem");
                        confirmAction("Remove theme?", tr("Remove {name} from this phone?", {name:item.name}), "Remove", () => customThemesRemove(item.id));
                    }}
                ])}));
        });
        const Link = bcIcon(12505, "LinkExternalSmallIcon"), StudioIcon = bcIcon(17445, "PaintPaletteIcon");
        tiles.push(el(Press, {key:"create-studio", style:s.add, accessibilityRole:"button", accessibilityLabel:tr("Create Theme in Studio"),
            disabled:!on, onPress:() => { setStudioSeed(null); setStudioOpen(true); }},
            el(RN.View, {style:s.addIcon}, el(StudioIcon, {size:"sm"})),
            Text ? el(Text, {variant:"text-sm/semibold", color:"text-default", style:{textAlign:"center"}}, tr("Create in Studio")) :
                el(RN.Text, {style:{color:"#dbdee1", fontSize:14, fontWeight:"600", textAlign:"center"}}, tr("Create in Studio"))));
        tiles.push(el(Press, {key:"browse", style:s.add, accessibilityRole:"link", accessibilityLabel:tr("Browse Revenge themes"),
            onPress:() => openLink("https://plugins-list.pages.dev/Themes/")},
            el(RN.View, {style:s.addIcon}, el(Link, {size:"sm"})),
            Text ? el(Text, {variant:"text-sm/semibold", color:"text-default", style:{textAlign:"center"}}, tr("Browse Revenge themes")) :
                el(RN.Text, {style:{color:"#dbdee1", fontSize:14, fontWeight:"600", textAlign:"center"}}, tr("Browse Revenge themes"))));
        const gallery = el(RN.View, {key:"themes", style:{gap:8}},
            groupTitle("title", "Themes"),
            el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", justifyContent:"space-between", rowGap:12}, accessibilityRole:"radiogroup"}, tiles));
        // A failed install is said right under the field it came from, in red, instead of at the top of the page.
        const problem = on && customThemes.error ? el(RN.View, {key:"error", style:{paddingHorizontal:12, paddingBottom:12, gap:2}, accessibilityLiveRegion:"polite"},
            text(tr("Couldn't install the theme"), "text-sm/semibold", "text-feedback-critical", {color:"#f23f43", fontSize:14, fontWeight:"600"}),
            text(customThemes.error, "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12})) : null;
        const groups = [
            el(ReloadBanner, {key:"reload"}),
            on ? null : offCard("status", bcIcon(17540, "EyeDropperIcon"), "customThemes"),
            gallery,
            el(Group, {key:"install", title:tr("Add from link"), description:tr("Downloads the theme once and keeps it on this phone.")},
                el(RN.View, {key:"input", style:{padding:12}}, urlInput), problem),
            el(Group, {key:"saf", title:tr("Local Bettercord Folder (SAF)")},
                actionRow(ui, "saf-pick", safState.linked ? tr("Folder: {name}", {name:safState.name || "Bettercord"}) : tr("Link local folder"),
                    safState.linked ? tr("Tap to switch folder for local themes & fonts.") : tr("Pick a folder on your phone to store offline themes, fonts & custom mods."),
                    () => safCall("pickTree").then(r => { if (r && r.linked) safRefreshList(); }), !on),
                safState.linked ? actionRow(ui, "saf-sync", tr("Sync local themes & fonts now"),
                    tr("Imports .json themes and copies .ttf/.otf fonts from your linked folder."), () => customThemesSyncFromSaf(), !on || safState.loading) : null),
            el(Group, {key:"studio-grp", title:tr("Visual Theme Studio")},
                actionRow(ui, "studio-tog", studioOpen ? tr("Hide Live Theme Studio") : tr("Create / Edit Theme Visually"),
                    tr("Live preview editor with color slots, starter presets, contrast guard, and JSON export."), () => { if (!studioOpen) setStudioSeed(null); setStudioOpen(v => !v); }, !on),
                studioOpen ? el(LiveThemeStudioModal, {key:"studio-view", initial:studioSeed || active || BUILTIN_THEMES[0], onDone:() => { setStudioSeed(null); setStudioOpen(false); }}) : null),
            el(Group, {key:"display", title:tr("Display")},
                switchRow(Switch, "customThemesBackground", "Show theme background image", "Shows the wallpaper behind chat, for themes that come with one.", rowIcon(6812, "ImageIcon"))),
            customThemes.list.length ? el(Group, {key:"manage", title:tr("Manage")},
                actionRow(ui, "clear", "Clear installed themes",
                    pl(customThemes.list.length, "Removes {n} saved theme and restores Discord's default colors.", "Removes {n} saved themes and restores Discord's default colors."),
                    () => confirmAction("Clear installed themes?", "Every installed theme will be removed from this phone and Discord's default colors will be restored.", "Clear", customThemesClearAll),
                    !on, true)) : null,
            customThemes.list.length ? footnote("note", "Hold a theme to remove it.") : null];
        return settingsBody(ui, groups, {keyboardShouldPersistTaps:"handled"});
    }
    // HCT (hue, chroma, tone): the color space Material You builds its palettes in. A small port of Google's
    // material-color-utilities (Apache-2.0): Cam16 for reading a color, HctSolver for making one at a given tone.
    const HCT_WHITE = [95.047, 100.0, 108.883];
    function hctLinear(c) { const n = c / 255; return (n <= 0.040449936 ? n / 12.92 : Math.pow((n + 0.055) / 1.055, 2.4)) * 100; }
    function hctDelinear(c) { const n = c / 100, d = n <= 0.0031308 ? n * 12.92 : 1.055 * Math.pow(n, 1 / 2.4) - 0.055; return Math.max(0, Math.min(255, Math.round(d * 255))); }
    function hctLabF(t) { return t > 216 / 24389 ? Math.cbrt(t) : (24389 / 27 * t + 16) / 116; }
    function hctLabInv(ft) { const c = ft * ft * ft; return c > 216 / 24389 ? c : (116 * ft - 16) / (24389 / 27); }
    function hctYFromTone(tone) { return 100 * hctLabInv((tone + 16) / 116); }
    function hctToneOf(rgb) { return 116 * hctLabF((0.2126 * hctLinear(rgb[0]) + 0.7152 * hctLinear(rgb[1]) + 0.0722 * hctLinear(rgb[2])) / 100) - 16; }
    const HCT_VC = (() => {
        const w = HCT_WHITE, La = 200 / Math.PI * hctYFromTone(50) / 100, f = 1, c = 0.69;
        const rW = w[0] * 0.401288 + w[1] * 0.650173 + w[2] * -0.051461, gW = w[0] * -0.250268 + w[1] * 1.204414 + w[2] * 0.045854,
            bW = w[0] * -0.002079 + w[1] * 0.048952 + w[2] * 0.953127;
        const d = Math.max(0, Math.min(1, f * (1 - 1 / 3.6 * Math.exp((-La - 42) / 92))));
        const rgbD = [d * 100 / rW + 1 - d, d * 100 / gW + 1 - d, d * 100 / bW + 1 - d];
        const k = 1 / (5 * La + 1), k4 = k * k * k * k, k4F = 1 - k4, fl = k4 * La + 0.1 * k4F * k4F * Math.cbrt(5 * La);
        const n = hctYFromTone(50) / w[1], z = 1.48 + Math.sqrt(n), nbb = 0.725 / Math.pow(n, 0.2);
        const af = [rW, gW, bW].map((v, i) => Math.pow(fl * rgbD[i] * v / 100, 0.42)), a = af.map(v => 400 * v / (v + 27.13));
        return {n, aw:(2 * a[0] + a[1] + 0.05 * a[2]) * nbb, nbb, ncb:nbb, c, nc:f, rgbD, fl, z};
    })();
    // Hue (degrees), chroma and tone of an sRGB color.
    function hctFromRgb(rgb) {
        const V = HCT_VC, r = hctLinear(rgb[0]), g = hctLinear(rgb[1]), b = hctLinear(rgb[2]);
        const x = 0.41233895 * r + 0.35762064 * g + 0.18051042 * b, y = 0.2126 * r + 0.7152 * g + 0.0722 * b, z = 0.01932141 * r + 0.11916382 * g + 0.95034478 * b;
        const cone = [0.401288 * x + 0.650173 * y - 0.051461 * z, -0.250268 * x + 1.204414 * y + 0.045854 * z, -0.002079 * x + 0.048952 * y + 0.953127 * z];
        const ad = cone.map((v, i) => { const d = V.rgbD[i] * v, p = Math.pow(V.fl * Math.abs(d) / 100, 0.42); return Math.sign(d) * 400 * p / (p + 27.13); });
        const A = (11 * ad[0] - 12 * ad[1] + ad[2]) / 11, B = (ad[0] + ad[1] - 2 * ad[2]) / 9, u = (20 * ad[0] + 20 * ad[1] + 21 * ad[2]) / 20, p2 = (40 * ad[0] + 20 * ad[1] + ad[2]) / 20;
        const hue = ((Math.atan2(B, A) * 180 / Math.PI) % 360 + 360) % 360;
        const j = 100 * Math.pow(p2 * V.nbb / V.aw, V.c * V.z), huePrime = hue < 20.14 ? hue + 360 : hue;
        const t = 50000 / 13 * 0.25 * (Math.cos(huePrime * Math.PI / 180 + 2) + 3.8) * V.nc * V.ncb * Math.sqrt(A * A + B * B) / (u + 0.305);
        const chroma = Math.pow(t, 0.9) * Math.pow(1.64 - Math.pow(0.29, V.n), 0.73) * Math.sqrt(j / 100);
        return {hue, chroma, tone:hctToneOf(rgb)};
    }
    const HCT_DISCOUNT = [[0.001200833568784504, 0.002389694492170889, 0.0002795742885861124], [0.0005891086651375999, 0.0029785502573438758, 0.0003270666104008398],
        [0.00010146692491640572, 0.0005364214359186694, 0.0032979401770712076]];
    const HCT_UNDISCOUNT = [[1373.2198709594231, -1100.4251190754821, -7.278681089101213], [-271.815969077903, 559.6580465940733, -32.46047482791194],
        [1.9622899599665666, -57.173814538844006, 308.7233197812385]];
    const HCT_Y = [0.2126, 0.7152, 0.0722];
    function hctMul(row, m) { return [row[0] * m[0][0] + row[1] * m[0][1] + row[2] * m[0][2], row[0] * m[1][0] + row[1] * m[1][1] + row[2] * m[1][2], row[0] * m[2][0] + row[1] * m[2][1] + row[2] * m[2][2]]; }
    function hctRgbFromLinear(l) { return [hctDelinear(l[0]), hctDelinear(l[1]), hctDelinear(l[2])]; }
    function hctAdapt(c) { const a = Math.pow(Math.abs(c), 0.42); return Math.sign(c) * 400 * a / (a + 27.13); }
    function hctHueOf(lin) { const s = hctMul(lin, HCT_DISCOUNT), r = hctAdapt(s[0]), g = hctAdapt(s[1]), b = hctAdapt(s[2]); return Math.atan2((r + g - 2 * b) / 9, (11 * r - 12 * g + b) / 11); }
    function hctRad(a) { return (a + Math.PI * 8) % (Math.PI * 2); }
    function hctCyclic(a, b, c) { return hctRad(b - a) < hctRad(c - a); }
    function hctVertex(y, n) {
        const A = n % 4 <= 1 ? 0 : 100, B = n % 2 === 0 ? 0 : 100, ok = v => v >= 0 && v <= 100;
        if (n < 4) { const r = (y - A * HCT_Y[1] - B * HCT_Y[2]) / HCT_Y[0]; return ok(r) ? [r, A, B] : null; }
        if (n < 8) { const g = (y - B * HCT_Y[0] - A * HCT_Y[2]) / HCT_Y[1]; return ok(g) ? [B, g, A] : null; }
        const b = (y - A * HCT_Y[0] - B * HCT_Y[1]) / HCT_Y[2]; return ok(b) ? [A, B, b] : null;
    }
    function hctTrueDelinear(c) { const n = c / 100; return (n <= 0.0031308 ? n * 12.92 : 1.055 * Math.pow(n, 1 / 2.4) - 0.055) * 255; }
    // The most colorful color of this hue at this lightness, when the asked-for chroma is out of the sRGB gamut.
    function hctBisect(y, hue) {
        let left = null, right = null, lh = 0, rh = 0, uncut = true;
        for (let n = 0; n < 12; n++) {
            const mid = hctVertex(y, n);
            if (!mid) continue;
            const mh = hctHueOf(mid);
            if (!left) { left = right = mid; lh = rh = mh; continue; }
            if (uncut || hctCyclic(lh, mh, rh)) {
                uncut = false;
                if (hctCyclic(lh, hue, mh)) { right = mid; rh = mh; } else { left = mid; lh = mh; }
            }
        }
        lh = hctHueOf(left);
        for (let axis = 0; axis < 3; axis++) {
            if (left[axis] === right[axis]) continue;
            let lp, rp;
            if (left[axis] < right[axis]) { lp = Math.floor(hctTrueDelinear(left[axis]) - 0.5); rp = Math.ceil(hctTrueDelinear(right[axis]) - 0.5); }
            else { lp = Math.ceil(hctTrueDelinear(left[axis]) - 0.5); rp = Math.floor(hctTrueDelinear(right[axis]) - 0.5); }
            for (let i = 0; i < 8 && Math.abs(rp - lp) > 1; i++) {
                const mp = Math.floor((lp + rp) / 2), coord = hctLinear(mp + 0.5), t = (coord - left[axis]) / (right[axis] - left[axis]);
                const mid = [left[0] + (right[0] - left[0]) * t, left[1] + (right[1] - left[1]) * t, left[2] + (right[2] - left[2]) * t], mh = hctHueOf(mid);
                if (hctCyclic(lh, hue, mh)) { right = mid; rp = mp; } else { left = mid; lh = mh; lp = mp; }
            }
        }
        return [(left[0] + right[0]) / 2, (left[1] + right[1]) / 2, (left[2] + right[2]) / 2];
    }
    function hctInverseAdapt(a) { const abs = Math.abs(a), base = Math.max(0, 27.13 * abs / (400 - abs)); return Math.sign(a) * Math.pow(base, 1 / 0.42); }
    function hctByJ(hue, chroma, y) {
        const V = HCT_VC, tInner = 1 / Math.pow(1.64 - Math.pow(0.29, V.n), 0.73), p1 = 0.25 * (Math.cos(hue + 2) + 3.8) * (50000 / 13) * V.nc * V.ncb;
        const hSin = Math.sin(hue), hCos = Math.cos(hue);
        let j = Math.sqrt(y) * 11;
        for (let round = 0; round < 5; round++) {
            const jn = j / 100, alpha = chroma === 0 || j === 0 ? 0 : chroma / Math.sqrt(jn), t = Math.pow(alpha * tInner, 1 / 0.9);
            const p2 = V.aw * Math.pow(jn, 1 / V.c / V.z) / V.nbb, gamma = 23 * (p2 + 0.305) * t / (23 * p1 + 11 * t * hCos + 108 * t * hSin);
            const a = gamma * hCos, b = gamma * hSin;
            const lin = hctMul([hctInverseAdapt((460 * p2 + 451 * a + 288 * b) / 1403), hctInverseAdapt((460 * p2 - 891 * a - 261 * b) / 1403),
                hctInverseAdapt((460 * p2 - 220 * a - 6300 * b) / 1403)], HCT_UNDISCOUNT);
            if (lin[0] < 0 || lin[1] < 0 || lin[2] < 0) return null;
            const fnj = HCT_Y[0] * lin[0] + HCT_Y[1] * lin[1] + HCT_Y[2] * lin[2];
            if (fnj <= 0) return null;
            if (round === 4 || Math.abs(fnj - y) < 0.002) return lin[0] > 100.01 || lin[1] > 100.01 || lin[2] > 100.01 ? null : hctRgbFromLinear(lin);
            j = j - (fnj - y) * j / (2 * fnj);
        }
        return null;
    }
    // An sRGB color with this hue and tone, as close to the chroma as the gamut allows.
    function hctToRgb(hueDeg, chroma, tone) {
        if (chroma < 0.0001 || tone < 0.0001 || tone > 99.9999) { const v = hctDelinear(hctYFromTone(tone)); return [v, v, v]; }
        const hue = ((hueDeg % 360) + 360) % 360 / 180 * Math.PI, y = hctYFromTone(tone);
        return hctByJ(hue, chroma, y) || hctRgbFromLinear(hctBisect(y, hue));
    }
    // Material You colors (#90): Discord in your phone's wallpaper palette, or in one color you pick, the way Android 12+
    // colors its own apps. It builds Material 3 tonal palettes (HCT, above) and hands them to Custom themes' compiler, so
    // a change is one table write and turning it off restores Discord exactly:
    // - every gray ramp Discord draws with (NEUTRAL, PRIMARY, PLUM and the translucent grays) is redrawn in the neutral
    //   palette at the same tone, so each of Discord's appearances keeps its contrast (Light stays light, Darker dark,
    //   Midnight black) and only gains the tint;
    // - Blurple becomes the accent palette at the same tone, so every brand-colored detail follows it;
    // - controls get Material 3's pairs: buttons, switches and checkboxes in primary with on-primary text and icons, the
    //   chosen channel and segmented pill in secondary container, links and brand text in primary.
    // Status colors (online, idle, Do Not Disturb, danger) stay Discord's, so they keep meaning what they mean.
    const MY_PRESETS = [["blue", "Blue", "#4a6fd8"], ["teal", "Teal", "#00877a"], ["green", "Green", "#4b7d2b"],
        ["pink", "Pink", "#c2407e"], ["purple", "Purple", "#7b52c4"]];
    const MY_TINTS = ["subtle", "balanced", "vivid"];
    const MY_TINT_SCALE = {subtle:0.45, balanced:1, vivid:2.4};
    const MY_BRIDGE = "bettercord-monet-v1:";
    const materialYou = {system:null, asked:false, asking:false, spec:null, specKey:"", appState:null, nativeSent:null, source:null, sourceFor:null, sourceKey:""};
    function myIsColor(value) { return value === "wallpaper" || MY_PRESETS.some(p => p[0] === value) || typeof value === "string" && /^#[0-9a-f]{6}$/i.test(value); }
    function myRgb(hex) { const n = hexInt(hex); return n == null ? [88, 101, 242] : [n >> 16 & 255, n >> 8 & 255, n & 255]; }
    function myHex(rgb) { return "#" + rgb.map(v => v.toString(16).padStart(2, "0")).join(""); }
    // Android's own palettes (system_accent1..3 and system_neutral1..2), read by the Material You extension. Their
    // 500 shade (index 6) carries each palette's hue and chroma, so every tone Discord needs comes out as Android's.
    function mySystemSource() {
        const sys = materialYou.system;
        if (!sys || !sys.accent1) return null;
        // Read on every page render and every apply: the palette object only changes when the phone sends a new one.
        if (materialYou.sourceFor === sys) return materialYou.source;
        materialYou.sourceFor = sys;
        materialYou.sourceKey = "w:" + JSON.stringify(sys);
        return materialYou.source = mySystemSourceOf(sys);
    }
    function mySystemSourceOf(sys) {
        // A tonal palette's chroma is a request the gamut clips at the extremes and often at 500 too (a vivid cyan at tone
        // 50 holds less chroma than at tone 80), so the most colorful shade from 50 to 800 carries it best: tones then land
        // within 3 of 255 of Android's own shades, where the 500 shade alone missed light tones by up to 144.
        const pick = name => {
            const list = sys[name];
            if (!Array.isArray(list)) return null;
            let best = null;
            for (let i = 2; i <= 10; i++) {
                const hex = list[i];
                if (typeof hex !== "string" || !/^#[0-9a-f]{6}$/i.test(hex)) return null;
                const hct = hctFromRgb(myRgb(hex));
                if (!best || hct.chroma > best.chroma) best = hct;
            }
            return best;
        };
        const a1 = pick("accent1"), a2 = pick("accent2"), a3 = pick("accent3"), n1 = pick("neutral1"), n2 = pick("neutral2");
        if (!a1 || !a2 || !n1 || !n2) return null;
        return {a1, a2, a3:a3 || a2, n1, n2};
    }
    // Material 3's tonal spot scheme from one color: the style Android itself uses by default.
    function mySeedSource(hex) {
        const seed = hctFromRgb(myRgb(hex));
        return {a1:{hue:seed.hue, chroma:Math.max(seed.chroma, 36)}, a2:{hue:seed.hue, chroma:16}, a3:{hue:(seed.hue + 60) % 360, chroma:24},
            n1:{hue:seed.hue, chroma:6}, n2:{hue:seed.hue, chroma:8}};
    }
    // What's used: the wallpaper while the phone shares it, else the color you picked, else Blue.
    function mySource() {
        const choice = settings.materialYouColor;
        if (choice === "wallpaper") {
            const sys = mySystemSource();
            if (sys) return {src:sys, key:materialYou.sourceKey};
            // Until the phone has answered once, nothing changes, so a cold start never flashes Blue first.
            if (!materialYou.asked) return null;
        }
        const preset = MY_PRESETS.find(p => p[0] === choice);
        const hex = preset ? preset[2] : /^#[0-9a-f]{6}$/i.test(choice || "") ? choice.toLowerCase() : MY_PRESETS[0][2];
        return {src:mySeedSource(hex), key:"s:" + hex};
    }
    function myTone(p, tone) { return myHex(hctToRgb(p.hue, p.chroma, tone)); }
    // Background tint scales how much color the grays take; accents stay as Android draws them.
    function myScheme(src) {
        const scale = MY_TINT_SCALE[settings.materialYouTint] || 1;
        return {a1:src.a1, a2:src.a2, a3:src.a3, n1:{hue:src.n1.hue, chroma:Math.min(24, src.n1.chroma * scale)}, n2:{hue:src.n2.hue, chroma:Math.min(28, src.n2.chroma * scale)}};
    }
    const MY_NEUTRAL_RAW = /^(NEUTRAL|PRIMARY|PLUM)_\d+$|^OPACITY_\d+$/, MY_ACCENT_RAW = /^(BLURPLE|BRAND)_\d+$|^OPACITY_BLURPLE_\d+$/;
    // Material 3 roles as [palette, tone] per Discord appearance: [dark, light, midnight, darker].
    const MY_ROLES = {
        // Filled controls stay deep enough for white: Discord draws white text and icons on brand fills in many places it
        // doesn't theme (badges, pills, check marks), and white on Material's pastel dark primary would be 1.7:1.
        primary:[["a1", 45], ["a1", 40], ["a1", 45], ["a1", 45]], onPrimary:[["a1", 100], ["a1", 100], ["a1", 100], ["a1", 100]],
        pressed:[["a1", 35], ["a1", 30], ["a1", 35], ["a1", 35]], brandText:[["a1", 80], ["a1", 40], ["a1", 80], ["a1", 80]],
        mention:[["a1", 90], ["a1", 30], ["a1", 90], ["a1", 90]], secondary:[["a2", 40], ["a2", 88], ["a2", 30], ["a2", 36]]
    };
    const MY_SEMANTIC = {
        primary:["BACKGROUND_BRAND", "CONTROL_PRIMARY_BACKGROUND_DEFAULT", "SWITCH_BACKGROUND_SELECTED_DEFAULT", "CHECKBOX_BACKGROUND_SELECTED_DEFAULT",
            "CHAT_INPUT_SEND_BUTTON_ACTIVE_BACKGROUND", "INTERACTIVE_ACCENT_BACKGROUND_SELECTED", "PROGRESSBAR_INDICATOR_BACKGROUND", "INPUT_BORDER_ACTIVE",
            "TOGGLEBUTTON_BORDER_SELECTED", "REACTION_BORDER_REACTED_DEFAULT", "BADGE_BACKGROUND_BRAND", "ACTIVITY_TIMEBAR_PROGRESS_BACKGROUND",
            "REDESIGN_INPUT_CONTROL_SELECTED", "MOBILE_VOICE_MESSAGE_RECORDING_LOCK_BACKGROUND_ACTIVE", "BUTTON_OUTLINE_BRAND_BACKGROUND_HOVER",
            "BUTTON_OUTLINE_BRAND_BORDER_ACTIVE", "POLLS_VOTED_FILL", "SWITCH_THUMB_ICON_ACTIVE"],
        onPrimary:["CONTROL_PRIMARY_TEXT_DEFAULT", "CHAT_INPUT_SEND_BUTTON_ICON_ACTIVE_TINT", "CHECKBOX_ICON_ACTIVE", "BADGE_TEXT_BRAND"],
        pressed:["CONTROL_PRIMARY_BACKGROUND_ACTIVE", "INTERACTIVE_ACCENT_BACKGROUND_ACTIVE"],
        brandText:["TEXT_BRAND", "ICON_BRAND", "CONTROL_BRAND_FOREGROUND", "CONTROL_BRAND_FOREGROUND_NEW", "TEXT_LINK"],
        mention:["MENTION_FOREGROUND", "REACTION_TEXT_REACTED_DEFAULT"],
        secondary:["MOBILE_CHANNEL_ITEM_BACKGROUND_SELECTED", "MOBILE_SEGMENTED_CONTROL_INDICATOR_BACKGROUND"]
    };
    // MY_ROLES' array order, as Discord's slot names.
    const MY_SLOT_ORDER = ["dark", "light", "midnight", "darker"];
    function myWithAlpha(hex, slot) {
        const a = slot && Number.isFinite(slot.opacity) ? slot.opacity : 1;
        return a >= 1 ? hex : hex + Math.max(0, Math.round(a * 255)).toString(16).padStart(2, "0");
    }
    // The theme Custom themes' compiler applies, built once per palette, color and tint.
    function myThemeSpec() {
        if (!enabled("materialYou") || !customThemes.origRaw || !customThemes.origSem) return null;
        const source = mySource();
        if (!source) return null;
        const specKey = source.key + "|" + settings.materialYouTint;
        if (materialYou.spec && materialYou.specKey === specKey) return materialYou.spec;
        const p = myScheme(source.src), rawColors = {}, semanticColors = {}, orig = customThemes.origRaw;
        for (const name in orig) {
            if (!owns(orig, name)) continue;
            const neutral = MY_NEUTRAL_RAW.test(name), accent = !neutral && MY_ACCENT_RAW.test(name);
            const value = orig[name];
            if (!neutral && !accent || typeof value !== "string" || !/^#[0-9a-f]{6}/i.test(value)) continue;
            // Translucent grays draw muted text, borders and pressed states: the neutral variant palette, as in Material 3.
            const palette = accent ? p.a1 : /^OPACITY_/.test(name) ? p.n2 : p.n1;
            rawColors[name] = myTone(palette, hctToneOf(myRgb(value.slice(0, 7))));
        }
        // A token Discord draws translucent (the voted bar of a poll is Blurple at 20% under the answer's text) keeps its
        // own opacity, or a solid fill buries that text (2.1:1 in Light). Only secondary containers turn solid, as
        // Material 3 draws them.
        const origSem = customThemes.origSem;
        for (const role in MY_SEMANTIC) {
            const slots = MY_ROLES[role].map(pair => myTone(p[pair[0]], pair[1]));
            MY_SEMANTIC[role].forEach(token => {
                const was = role === "secondary" ? null : origSem[token];
                semanticColors[token] = was ? slots.map((hex, i) => myWithAlpha(hex, was[MY_SLOT_ORDER[i]])) : slots;
            });
        }
        materialYou.spec = {id:"bettercord:materialYou", name:"Material You", rawColors, semanticColors};
        materialYou.specKey = specKey;
        return materialYou.spec;
    }
    // A small palette for the preview tiles, as Discord's Light or Dark would look.
    function myPalette(light) {
        const p = myScheme((mySource() || {src:mySeedSource(MY_PRESETS[0][2])}).src);
        return light ? {bg:myTone(p.n1, 98), card:myTone(p.n1, 92), accent:myTone(p.a1, 40), text:myTone(p.n2, 30), strong:myTone(p.n1, 10)} :
            {bg:myTone(p.n1, 20), card:myTone(p.n1, 28), accent:myTone(p.a1, 45), text:myTone(p.n2, 80), strong:myTone(p.n1, 95)};
    }
    // Asks the extension for the phone's palettes: at start, on this page, and whenever Discord comes back to the front
    // (the wallpaper may have changed meanwhile). Nothing is redrawn when they're the same.
    function myReadSystem() {
        if (!features.materialYou || !files || typeof files.getFileHash !== "function" || materialYou.asking) return;
        materialYou.asking = true;
        Promise.resolve().then(() => files.getFileHash(MY_BRIDGE + "colors", "", 0)).then(text => {
            const parsed = safeJsonParse(text, null);
            const next = parsed && Array.isArray(parsed.accent1) ? {accent1:parsed.accent1, accent2:parsed.accent2, accent3:parsed.accent3, neutral1:parsed.neutral1, neutral2:parsed.neutral2} : null;
            // Coming back to Discord asks again; an unchanged answer keeps the same object, so nothing is rebuilt or saved.
            if (JSON.stringify(next) === JSON.stringify(materialYou.system)) return false;
            materialYou.system = next;
            save();
            return true;
        }).catch(() => false).then(changed => {
            const first = !materialYou.asked;
            materialYou.asking = false; materialYou.asked = true;
            if (!changed && !first) return;
            if (enabled("materialYou")) customThemesApply();
            notify("materialYou");
        });
    }
    // Discord's native views (the chat list, voice overlay, reactions, notifications) take their colors from Android
    // resources that hold the same values as RawColors, so the native side swaps each Discord color for the one this
    // palette gives it: "rrggbbRRGGBB" pairs sorted by Discord's color. It saves them, so the next launch is colored from
    // the first frame. Grays are matched before translucent grays, so a shared value takes the solid gray's tone.
    function myNativeTable(spec) {
        const orig = customThemes.origRaw, pairs = new Map();
        const names = Object.keys(spec.rawColors).sort((a, b) => (/^OPACITY_/.test(a) ? 1 : 0) - (/^OPACITY_/.test(b) ? 1 : 0) || (a < b ? -1 : a > b ? 1 : 0));
        for (const name of names) {
            const from = typeof orig[name] === "string" ? orig[name].slice(1, 7).toLowerCase() : "", to = spec.rawColors[name].slice(1, 7).toLowerCase();
            if (/^[0-9a-f]{6}$/.test(from) && /^[0-9a-f]{6}$/.test(to) && from !== to && !pairs.has(from)) pairs.set(from, to);
        }
        return Array.from(pairs.keys()).sort((a, b) => parseInt(a, 16) - parseInt(b, 16)).map(k => k + pairs.get(k)).join("");
    }
    // The semantic tokens Discord's native views read (DiscordThemeObject getters, most used first). A custom theme
    // recolors them by token rather than by raw color, so the native side gets each one's color in the appearance in
    // use: TEXT_DEFAULT's Discord color becomes the theme's TEXT_NORMAL, and so on. Pure white and black are left out,
    // because Discord draws icons and text on brand fills with them too.
    const NATIVE_THEME_TOKENS = ["TEXT_DEFAULT", "INTERACTIVE_TEXT_DEFAULT", "TEXT_MUTED", "MOBILE_TEXT_HEADING_PRIMARY", "BACKGROUND_SURFACE_HIGH",
        "TEXT_SUBTLE", "BACKGROUND_BASE_LOWEST", "TEXT_LINK", "BACKGROUND_MOD_NORMAL", "BORDER_SUBTLE", "SPOILER_HIDDEN_BACKGROUND",
        "INTERACTIVE_TEXT_ACTIVE", "BACKGROUND_MOD_MUTED", "ICON_FEEDBACK_CRITICAL", "BACKGROUND_MOD_STRONG", "TEXT_BRAND",
        "MOBILE_LEGACY_BUTTON_SECONDARY_BACKGROUND_DEFAULT", "CONTROL_PRIMARY_BACKGROUND_DEFAULT", "TEXT_FEEDBACK_CRITICAL",
        "CONTROL_SECONDARY_TEXT_DEFAULT", "BACKGROUND_BASE_LOW", "EMBED_BACKGROUND", "CONTROL_SECONDARY_BACKGROUND_DEFAULT",
        "BACKGROUND_SURFACE_HIGHEST", "BACKGROUND_BASE_LOWER", "CHANNEL_BACKGROUND_DEFAULT", "TEXT_STRONG", "SPINE_DEFAULT",
        "INTERACTIVE_BACKGROUND_SELECTED", "CONTROL_SECONDARY_BORDER_DEFAULT", "BORDER_NORMAL", "BORDER_STRONG", "BACKGROUND_CODE",
        "TEXT_CODE", "MOBILE_THREAD_EMBED_BACKGROUND", "MESSAGE_HIGHLIGHT_BACKGROUND_DEFAULT", "INTERACTIVE_ICON_DEFAULT",
        "INPUT_BORDER_DEFAULT", "INPUT_BACKGROUND_DEFAULT", "ICON_DEFAULT", "ICON_MUTED", "MOBILE_ANDROID_BUTTON_BACKGROUND_RIPPLE"];
    // Tokens only Discord's Android views have (no SemanticColors entry, so no JS table to write): the raw color each
    // appearance draws them with, [dark, light, darker, midnight] as THEME_SLOTS orders them. A theme naming one of these
    // gets it through the native swap table. Code-block colors are the syntax highlighting in messages.
    const NATIVE_ONLY_TOKENS = {
        CHAT_SWIPE_TO_REPLY_BACKGROUND: ["PRIMARY_660", "PRIMARY_160", "PLUM_22", "PLUM_22"],
        TEXT_CODE_ADDITION: ["GREEN_NEW_14", "GREEN_NEW_65", "GREEN_NEW_23", "GREEN_NEW_32"],
        TEXT_CODE_BUILTIN: ["YELLOW_NEW_29", "YELLOW_NEW_75", "YELLOW_NEW_51", "YELLOW_NEW_56"],
        TEXT_CODE_COMMENT: ["NEUTRAL_21", "NEUTRAL_42", "NEUTRAL_28", "NEUTRAL_33"],
        TEXT_CODE_DELETION: ["RED_NEW_10", "RED_NEW_63", "RED_NEW_21", "RED_NEW_30"],
        TEXT_CODE_KEYWORD: ["RED_NEW_10", "RED_NEW_60", "RED_NEW_21", "RED_NEW_30"],
        TEXT_CODE_PROPERTY: ["TEAL_NEW_15", "TEAL_NEW_63", "TEAL_NEW_25", "TEAL_NEW_34"],
        TEXT_CODE_STRING: ["GREEN_NEW_15", "GREEN_NEW_62", "GREEN_NEW_25", "GREEN_NEW_33"],
        TEXT_CODE_TITLE: ["BLURPLE_13", "BLURPLE_62", "BLURPLE_23", "BLURPLE_33"],
        TEXT_CODE_TYPE: ["PINK_13", "PINK_70", "PINK_29", "PINK_46"]
    };
    // Which appearance Discord shows: ThemeStore's theme is the slot key the color tables use.
    function nativeThemeSlot() {
        const store = customThemes.themeStore || (customThemes.themeStore = inspectedExport(1193, "default"));
        let theme = "";
        try { theme = store && typeof store.theme === "string" ? store.theme : ""; } catch (_) { void _; }
        return THEME_SLOTS.indexOf(theme) >= 0 ? theme : "dark";
    }
    function customNativeTable(slot) {
        const raw = customThemes.rawTable, sem = customThemes.semTable, origRaw = customThemes.origRaw, origSem = customThemes.origSem, pairs = new Map();
        if (!raw || !sem || !origRaw || !origSem) return "";
        const hex6 = v => typeof v === "string" && /^#[0-9a-f]{6}/i.test(v) ? v.slice(1, 7).toLowerCase() : "";
        // Native-only keys the theme names itself come first: nothing else can reach them.
        const active = colorThemeEntry(), semIn = active && active.semanticColors || {}, slotIndex = THEME_SLOTS.indexOf(slot);
        const arrIndex = slot === "light" ? 1 : slot === "midnight" ? 2 : slot === "darker" ? 3 : 0;
        for (const token in NATIVE_ONLY_TOKENS) {
            const arr = semIn[token];
            if (!Array.isArray(arr) || !arr.length) continue;
            const value = arrIndex < arr.length ? arr[arrIndex] : arr[0], parsed = parseThemeColor(value);
            const from = hex6(origRaw[NATIVE_ONLY_TOKENS[token][slotIndex]]);
            if (parsed && from && !pairs.has(from)) pairs.set(from, parsed.hex.slice(1));
        }
        for (let i = 0; i < NATIVE_THEME_TOKENS.length; i++) {
            const token = NATIVE_THEME_TOKENS[i], was = origSem[token] && origSem[token][slot], now = sem[token] && sem[token][slot];
            if (!was || !now) continue;
            const from = hex6(origRaw[was.raw]), to = hex6(raw[now.raw]);
            if (from && to && from !== to && from !== "ffffff" && from !== "000000" && !pairs.has(from)) pairs.set(from, to);
        }
        // Then every raw color the theme changed (PRIMARY_*, BRAND_*, the NEUTRAL bridges), as Material You does.
        const journal = customThemes.journal, names = journal ? Array.from(journal.raw) : Object.keys(raw);
        names.sort((a, b) => (/^OPACITY_/.test(a) ? 1 : 0) - (/^OPACITY_/.test(b) ? 1 : 0) || (a < b ? -1 : a > b ? 1 : 0));
        for (let i = 0; i < names.length; i++) {
            const name = names[i];
            if (!owns(origRaw, name)) continue;
            const from = hex6(origRaw[name]), to = hex6(raw[name]);
            if (from && to && from !== to && from !== "ffffff" && from !== "000000" && !pairs.has(from)) pairs.set(from, to);
        }
        return Array.from(pairs.keys()).sort((a, b) => parseInt(a, 16) - parseInt(b, 16)).slice(0, 1024).map(k => k + pairs.get(k)).join("");
    }
    function myNativeSync(active) {
        if (!files || typeof files.getFileHash !== "function") return;
        let request;
        if (active && active === materialYou.spec) request = "map:" + myNativeTable(active);
        else if (active) request = "map:" + customNativeTable(materialYou.nativeSlot = nativeThemeSlot());
        // Still waiting for the palette or Discord's colors: keep what the native side already shows.
        else if (enabled("materialYou") && !active) return;
        // Same before the saved themes have been read: a cold start must not drop the colors saved for the theme in use.
        else if (enabled("customThemes") && !customThemes.loaded) return;
        else request = "off";
        if (request === "map:") request = "off";
        if (request === materialYou.nativeSent) return;
        materialYou.nativeSent = request;
        Promise.resolve().then(() => files.getFileHash(MY_BRIDGE + request, "", 0)).catch(() => { materialYou.nativeSent = null; });
    }
    function myStart() {
        if (!features.materialYou) return;
        if (!materialYou.appState && RN && RN.AppState && typeof RN.AppState.addEventListener === "function")
            try { materialYou.appState = RN.AppState.addEventListener("change", state => { if (state === "active" && enabled("materialYou")) myReadSystem(); }); } catch (_) { void _; }
        myReadSystem();
    }
    // Material You page: what Discord will look like (Light and Dark side by side in the palette), where the colors come
    // from, and how strongly backgrounds take the tint.
    function MaterialYouSettings() {
        useSettings("materialYou");
        useLanguage();
        if (features.customThemes) useSettings("customThemes");
        React.useEffect(() => { if (features.materialYou) myReadSystem(); }, []);
        const ui = reviewUI(), s = useThemeTileStyles(), card = highlightCardStyle();
        const sw = useThemed("myPicker", c => ({ring:{borderColor:c.TEXT_STRONG}, dashed:{borderColor:c.TEXT_MUTED}}), {ring:{borderColor:"#f2f3f5"}, dashed:{borderColor:"#949ba4"}});
        if (!React || !RN) return null;
        const Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.View, Check = bcIcon(7636, "CheckmarkSmallIcon"), Dropper = bcIcon(17540, "EyeDropperIcon");
        const Wall = bcIcon(6812, "ImageIcon");
        const on = enabled("materialYou"), choice = settings.materialYouColor, sys = mySystemSource();
        const overridden = on && !!customThemesActiveEntry();
        const text = (value, variant, color, fallback) => Text ? el(Text, {variant, color}, value) : el(RN.Text, {style:fallback}, value);
        // The preview: Discord's Light and Dark looks side by side, in the colors you'd get.
        const tile = (key, label, light) => el(RN.View, {key, style:s.tile, accessible:true, accessibilityLabel:label},
            themeMiniChat(myPalette(light)),
            el(RN.View, {style:{paddingHorizontal:8, paddingTop:8, paddingBottom:6}}, text(label, "text-sm/semibold", "text-strong", {color:"#f2f3f5", fontSize:14, fontWeight:"600"})));
        const preview = el(RN.View, {key:"preview", style:{gap:8}}, groupTitle("previewTitle", "Preview"),
            el(RN.View, {style:{flexDirection:"row", justifyContent:"space-between", opacity:on ? 1 : 0.6}}, tile("light", tr("Light"), true), tile("dark", tr("Dark"), false)));
        // Colors: your wallpaper first, five Material colors, then any color from Discord's own picker.
        const pick = value => { if (on && value !== choice) { haptic("SELECTION"); setSetting("materialYouColor", value); } };
        const pickAny = () => {
            if (!on) return;
            const current = /^#/.test(choice) ? choice : (MY_PRESETS.find(p => p[0] === choice) || MY_PRESETS[0])[2];
            highlightPickColor(current, MY_PRESETS, hex => setSetting("materialYouColor", hex));
        };
        const tick = (key, hex) => popIn("tick:" + key, el(Check, {size:"sm", color:isLightHex(hex) ? "#000000" : "#ffffff"}));
        const swatch = (key, label, fill, selected, onPress, disabled) => el(RN.View, {key, style:{flex:1, alignItems:"center"}},
            el(Press, {accessible:true, accessibilityRole:"radio", accessibilityLabel:label, accessibilityState:{selected, disabled:!on || !!disabled}, disabled:!on || !!disabled, onPress,
                hitSlop:{top:4, bottom:4, left:2, right:2},
                style:[{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", borderWidth:2, borderColor:"transparent"}, selected ? sw.ring : null, {opacity:on && !disabled ? 1 : 0.4}]},
                fill));
        const dot = (hex, inner) => el(RN.View, {style:[{width:30, height:30, borderRadius:15, alignItems:"center", justifyContent:"center", backgroundColor:hex || "transparent"},
            hex ? null : [{borderWidth:2, borderStyle:"dashed"}, sw.dashed]]}, inner);
        // The wallpaper swatch is split like Android's own wallpaper colors: the accent on top, the two softer ones below.
        const wallTop = sys ? myTone(sys.a1, 70) : null;
        const wallFill = sys ? el(RN.View, {style:{width:30, height:30, borderRadius:15, overflow:"hidden"}},
            el(RN.View, {style:{height:15, backgroundColor:wallTop}}),
            el(RN.View, {style:{flexDirection:"row", height:15}}, el(RN.View, {style:{flex:1, backgroundColor:myTone(sys.a2, 80)}}), el(RN.View, {style:{flex:1, backgroundColor:myTone(sys.a3, 70)}})),
            choice === "wallpaper" ? el(RN.View, {style:{position:"absolute", left:0, right:0, top:0, bottom:0, alignItems:"center", justifyContent:"center"}}, tick("wallpaper", wallTop)) : null) :
            dot(null, el(Wall, {size:"xs"}));
        const custom = /^#/.test(choice || "");
        const swatches = [swatch("wallpaper", tr("Wallpaper"), wallFill, choice === "wallpaper", () => pick("wallpaper"), !sys)]
            .concat(MY_PRESETS.map(([value, label, hex]) => swatch(value, tr(label), dot(hex, choice === value ? tick(value, hex) : null), choice === value, () => pick(value))))
            .concat([swatch("custom", tr("Any color"), dot(custom ? choice : null, custom ? tick(choice, choice) : el(Dropper, {size:"xs"})), custom, pickAny)]);
        const fallback = choice === "wallpaper" && !sys;
        const named = fallback ? tr("Blue") : choice === "wallpaper" ? tr("Wallpaper") : custom ? choice.toUpperCase() : tr((MY_PRESETS.find(p => p[0] === choice) || MY_PRESETS[0])[1]);
        const colors = el(RN.View, {key:"colors", style:{gap:8}}, groupTitle("colorsTitle", "Colors"),
            el(RN.View, {style:card},
                el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                    el(RN.View, {style:{flex:1}}, text(tr("Based on"), "text-md/semibold", "text-strong", {color:"#f2f3f5", fontSize:16, fontWeight:"600"})),
                    text(named, "text-sm/medium", "text-muted", {color:"#949ba4", fontSize:13})),
                el(RN.View, {style:{flexDirection:"row", alignItems:"center"}, accessibilityRole:"radiogroup"}, swatches),
                fallback && materialYou.asked ? text(tr("Your phone doesn't share its wallpaper colors (that needs Android 12 or newer), so Blue is used."),
                    "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12}) : null));
        const tint = el(RN.View, {key:"tint", style:{gap:8}}, groupTitle("tintTitle", "Background tint"),
            bettercordSegmented({key:"tintSeg", value:settings.materialYouTint, disabled:!on, onChange:value => setSetting("materialYouTint", value),
                items:[{value:"subtle", label:tr("Subtle")}, {value:"balanced", label:tr("Balanced")}, {value:"vivid", label:tr("Vivid")}]}));
        const groups = [
            el(ReloadBanner, {key:"reload"}),
            on ? null : offCard("status", bcIcon(17445, "PaintPaletteIcon"), "materialYou"),
            overridden ? statusCard("override", "Your custom theme's colors show instead. Pick Discord's colors in Custom themes to see these.",
                {title:tr("A custom theme is in use"), IconComponent:bcIcon(17540, "EyeDropperIcon")}) : null,
            preview, colors, tint,
            footnote("note", "Light or dark follows your Appearance setting in Discord.")];
        return settingsBody(ui, groups);
    }
    // Icon packs (#61): replaces Discord's icons across the app with community icon packs (Themes+ / Rosiecord / MD3 /
    // Solar / Deco / Material Two Tone / Iconsax) or any custom icon pack URL, and applies per-icon tint overrides from
    // the active theme's plus.icons table. Instead of building path strings and scanning manifest arrays on every
    // <Image> render, Bettercord compiles a dense O(1) lookup table indexed by numeric assetId once when the active pack or
    // theme changes, so BaseIconImage (4912), RN.Image (328) and resolveAssetSource (81) do a single array read.
    const ICONPACKS_FILE = "bettercord-iconpacks.json", ICONPACKS_MAX_CUSTOM = 20, ICONPACKS_MAX_BYTES = 1024 * 1024, ICONPACKS_TIMEOUT_MS = 10000;
    const ICONPACKS_LIST_URL = "https://raw.githubusercontent.com/nexpid/ThemesPlus/main/iconpacks/list.json";
    const ICONPACKS_TREE_BASE = "https://raw.githubusercontent.com/nexpid/ThemesPlus/iconpack-trees/";
    const ICONPACK_REDESIGN_DIR = "design/components/Icon/native/redesign/generated/images";
    const ICONPACK_LEGACY_DIR = "images/native/icons";
    const ICONPACK_TRANSPARENT_URI = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAAC0lEQVQI12NgAAIAAAUAAeImBZsAAAAASUVORK5CYII=";
    // Built-in community icon packs from Themes+, embedded so the gallery works straight away offline.
    const BUILTIN_ICONPACKS = [
        {id:"rosiecord-plumpy", name:"Rosiecord Plumpy", description:"Icons8 Plumpy icons", authors:"Rosie & Rairof", load:"https://raw.githubusercontent.com/Rairof/discord-iconpacks/main/Packs/Plumpy/", suffix:""},
        {id:"rosiecord-iconsax", name:"Rosiecord Iconsax", description:"Iconsax linear icons", authors:"Rosie, Lemon & Jay", load:"https://raw.githubusercontent.com/mudrhiod/discord-iconpacks/master/plus/iconsax/", suffix:"@2x"},
        {id:"md3", name:"MD3 (Rounded)", description:"Material Design 3 rounded icons", authors:"Google & Hurricane", load:"https://codeberg.org/panbread/iconpackrepo/raw/branch/main/packs/MaterialDesign3/", suffix:""},
        {id:"md3legacy", name:"MD3 (Legacy)", description:"Classic Material Design 3 icons", authors:"Google & Hurricane", load:"https://codeberg.org/panbread/iconpackrepo/raw/branch/main/packs/MaterialDesign3Legacy/", suffix:""},
        {id:"solar", name:"Solar", description:"Solar bold icons", authors:"480 Design & WalkQuackBack", load:"https://raw.githubusercontent.com/mudrhiod/discord-iconpacks/master/plus/solar/", suffix:""},
        {id:"solarduotone", name:"Solar (Duotone)", description:"Solar two-tone shaded icons", authors:"480 Design & WalkQuackBack", load:"https://raw.githubusercontent.com/mudrhiod/discord-iconpacks/master/plus/solar-duotone/", suffix:""},
        {id:"solarbroken", name:"Solar (Dashed)", description:"Solar broken-line icons", authors:"480 Design & WalkQuackBack", load:"https://raw.githubusercontent.com/mudrhiod/discord-iconpacks/master/plus/solar-broken/", suffix:""},
        {id:"deco", name:"Deco", description:"Clean geometric line icons", authors:"doraa", load:"https://raw.githubusercontent.com/dora727/doraa-pyoncordstuff/master/Packs/Deco/", suffix:""},
        {id:"materialtwotone", name:"Material Two Tone", description:"Two-tone Material icons", authors:"Google & doraa", load:"https://raw.githubusercontent.com/dora727/doraa-pyoncordstuff/master/Packs/MaterialTwoTone/", suffix:""},
        {id:"iconsaxbulk", name:"Iconsax Bulk", description:"Iconsax filled bulk icons", authors:"Iconsax & doraa", load:"https://raw.githubusercontent.com/dora727/doraa-pyoncordstuff/master/Packs/IconsaxBulk/", suffix:""}
    ];
    // Common theme plus.iconpack spellings/typos mapped to canonical pack IDs.
    const ICONPACK_ID_ALIASES = {
        "plumpy":"rosiecord-plumpy", "rosiecord_plumpy":"rosiecord-plumpy",
        "iconsax":"rosiecord-iconsax", "rosiecord_iconsax":"rosiecord-iconsax",
        "md3-rounded":"md3", "md3_rounded":"md3", "materialdesign3":"md3",
        "md3-legacy":"md3legacy", "md3_legacy":"md3legacy", "materialdesign3legacy":"md3legacy",
        "solar-duotone":"solarduotone", "solar_duotone":"solarduotone", "solar-duotune":"solarduotone", "solarduotune":"solarduotone",
        "solar-broken":"solarbroken", "solar_broken":"solarbroken", "solar-dashed":"solarbroken", "solardashed":"solarbroken",
        "material-two-tone":"materialtwotone", "material_two_tone":"materialtwotone",
        "iconsax-bulk":"iconsaxbulk", "iconsax_bulk":"iconsaxbulk"
    };
    // Maps Discord 352.17 redesign icon names to older redesign and legacy icon paths shipped by community icon packs,
    // so icons Discord renamed or split since older builds still match across every pack.
    const ICONPACK_NAME_ALIASES = {
        ArrowAngleRightUpIcon:["LinkExternalSmallIcon", "@ic_open_in_browser"],
        ArrowLargeRightIcon:["ArrowSmallRightIcon", "@ic_arrow_forward_24px"],
        ArrowLargeUpIcon:["ArrowSmallUpIcon", "@ic_chevron_up_24px"],
        ArrowSmallLeftIcon:["ChevronSmallLeftIcon", "@ic_arrow_back_24px"],
        ArrowSmallRightIcon:["ChevronSmallRightIcon", "@ic_arrow_forward_24px"],
        ArrowsLeftRightIcon:["ArrowsUpDownIcon", "@ic_sync_24px"],
        BellZIcon:["BellSlashIcon", "@ic_mute_channel_24px"],
        BillIcon:["ReceiptIcon", "@ic_file_text"],
        BookmarkIcon:["@ic_stamp"],
        BookmarkOutlineIcon:["BookmarkIcon", "@ic_stamp"],
        BoostGemIcon:["@ic_settings_boost_24px", "@ic_nitro_wheel"],
        BoostGemOutlineIcon:["BoostGemIcon", "@ic_settings_boost_24px"],
        BoostGemSlashIcon:["BoostGemSlashIcon-primary", "BoostGemIcon"],
        BugIcon:["@ic_feedback", "WarningIcon"],
        BurgerIcon:["MenuIcon", "@ic_menu_24px"],
        CarIcon:["TravelIcon"],
        ChannelListPlusIcon:["PlusLargeIcon", "@ic_add_24px"],
        ChannelsFollowedIcon:["AnnouncementsIcon", "@ic_megaphone_16px"],
        ChatArrowRightIcon:["ChatIcon", "@ic_chat_bubble_16px"],
        ChatDotsIcon:["ChatIcon", "@ic_chat_bubble_16px"],
        ChatMarkUnreadIcon:["MarkUnreadIcon"],
        ChatSmileIcon:["ChatIcon", "SmileIcon"],
        ChatWarningIcon:["ChatAlertIcon", "WarningIcon"],
        ChatXIcon:["ChatIcon", "@ic_close_24px"],
        CheckmarkLargeBoldIcon:["CheckmarkBoldIcon", "CheckmarkLargeIcon", "@ic_check_24px"],
        ChevronLargeUpIcon:["ChevronSmallUpIcon", "@ic_chevron_up_24px"],
        CircleCheckIcon:["CircleCheckIcon-primary", "@ic_radio_circle_checked"],
        CircleErrorIcon:["CircleWarningIcon", "CircleExclamationPointIcon", "CircleWarningIcon-primary", "CircleExclamationPointIcon-primary", "@ic_warning_24px"],
        "CircleErrorIcon-primary":["CircleWarningIcon-primary", "CircleExclamationPointIcon-primary", "CircleWarningIcon", "CircleExclamationPointIcon"],
        "CircleErrorIcon-secondary":["CircleWarningIcon-secondary", "CircleExclamationPointIcon-secondary"],
        "CirclePlayIcon-primary":["PlayIcon", "@ic_play"],
        ClipboardCheckIcon:["ClipboardListIcon", "CopyIcon"],
        CompassIcon:["@discovery_20px", "GlobeEarthIcon"],
        CreditCardIcon:["TicketDollarIcon", "BillIcon"],
        CrownIcon:["@ic_crown_16px"],
        DenyIcon:["CircleXIcon", "@ic_ban_24px"],
        DiceIcon:["#modules/hang_status/native/images/DiceIcon.png"],
        DoubleCheckmarkIcon:["CheckmarkLargeIcon", "@ic_check_24px"],
        EducationIcon:["BookCheckIcon", "@ic_rulebook"],
        EmbedIcon:["FileIcon", "@ic_file_text"],
        EyeSlashIcon:["@ic_hide_24px", "@ic_hide_password"],
        FileWarningIcon:["FileIcon", "WarningIcon"],
        FlashIcon:["SparklesIcon", "@ic_wand"],
        FolderPlusIcon:["FolderIcon", "@ic_folder_add_24px"],
        FullscreenEnterIcon:["MaximizeIcon", "@ic_pip"],
        GamesIcon:["ActivitiesIcon", "GameControllerIcon", "@ic_controller_24px"],
        GridSquareIcon:["AppsIcon", "@ic_grid_24px"],
        GroupPlusIcon:["GroupIcon", "@ic_new_group"],
        HashmarkIcon:["TextIcon", "ChannelsTextIcon", "@ic_text_channel_16px"],
        HeartOutlineIcon:["HeartIcon"],
        HourglassIcon:["TimerIcon", "@ic_timer_24px"],
        ImageBrokenIcon:["ExperimentalImageBrokenIcon", "ImageWarningIcon"],
        ImagePlusIcon:["ImageIcon", "@ic_image_upload"],
        ImageSparkleIcon:["ImagePlusIcon", "ImageIcon"],
        ImagesIcon:["ImageIcon", "@ic_image"],
        InboxIcon:["@ic_mail", "BellIcon"],
        LettersIcon:["@settings/ic_locale_24px", "LanguageIcon"],
        LinkExternalMediumIcon:["LinkExternalSmallIcon", "@ic_open_in_browser"],
        LinkPlusIcon:["LinkIcon", "@ic_link_24px"],
        ListViewIcon:["MenuIcon", "@ic_forum_channel_list_view_24px"],
        MagicDoorIcon:["DoorEnterIcon", "DoorExitIcon", "@ic_leave_24px"],
        MedalIcon:["TrophyIcon", "@ic_trophy_filled"],
        MenuIcon:["@ic_menu_24px", "MoreHorizontalIcon"],
        MobilePhoneDenyIcon:["MobilePhoneIcon", "@ic_mobile_device"],
        MobilePhoneSettingsIcon:["MobilePhoneIcon", "@settings/ic_phonelink_24px"],
        MobilePhoneShareIcon:["ScreenIcon", "@ic_screen_share_24px"],
        MoreVerticalIcon:["MoreHorizontalIcon", "@ic_more_android", "@ic_overflow_android"],
        NewUserIcon:["NewUserLargeIcon", "UserCircleNewIcon", "UserPlusIcon"],
        OrbsIcon:["SparklesIcon", "@ic_nitro_wheel"],
        PaintbrushThinIcon:["PaintPaletteIcon", "@ic_paint_brush"],
        PaperIcon:["FileIcon", "@ic_file_text"],
        PaperPlusIcon:["FileUpIcon", "FileIcon"],
        PhoneIcon:["PhoneCallIcon", "@voice_calls/voice_bar_phone"],
        PiggyBankIcon:["TicketDollarIcon", "ShopIcon"],
        PollsIcon:["AnalyticsIcon", "@ic_analytics_bubble_24px"],
        QrCodeIcon:["QrCodeCameraIcon", "@settings/ic_qr_code_24px"],
        QuestsIcon:["CompassIcon", "TrophyIcon", "@discovery_20px"],
        QuoteIcon:["ChatIcon", "@ic_reply_24px"],
        ReactionIcon:["SmileIcon", "@ic_emoji_24px"],
        RedoIcon:["RetryIcon", "@ic_sync_24px"],
        RefreshIcon:["RetryIcon", "@ic_sync_24px"],
        ScienceIcon:["ScienceDefaultIcon", "@settings/ic_progress_wrench_24px"],
        ShieldLockIcon:["ShieldIcon", "@ic_shield_24px"],
        ShopIcon:["ShopSparkleIcon", "@ic_gift"],
        SignPostIcon:["@ic_sign_post", "@ic_channel_browse"],
        SlashIcon:["SlashBoxIcon", "@ic_application_command_24px"],
        SpeedometerIcon:["TimerIcon", "@ic_timer_24px"],
        StampXIcon:["StampIcon", "@ic_stamp"],
        StickerIcon:["StickerWinkIcon", "StickerWink2Icon", "@ic_sticker_24px"],
        StickerPlusIcon:["StickerIcon", "StickerWinkIcon", "@ic_sticker_24px"],
        StopIcon:["PauseIcon", "@ic_stop_stream_24px"],
        SuperReactionIcon:["AddSuperReactionIcon", "ReactionIcon", "SmilePlusIcon"],
        TagIcon:["BadgeIcon"],
        TagsIcon:["TagIcon", "BadgeIcon"],
        TextControllerIcon:["GameControllerIcon", "@ic_controller_24px"],
        ThreadLockIcon:["ThreadIcon", "@ic_thread_private_24px"],
        ThreadMinusIcon:["ThreadIcon", "@ic_thread_normal_24px"],
        ThumbsDownIcon:["HandRequestDenyIcon", "ReactionIcon"],
        ThumbsUpIcon:["HandRequestSpeakIcon", "ReactionIcon"],
        TimerIcon:["@ic_timer_24px", "ClockIcon"],
        TvIcon:["ScreenIcon", "@ic_monitor"],
        UndoIcon:["@ic_undo", "RetryIcon"],
        UnknownGameIcon:["GameControllerIcon", "@ic_controller_24px"],
        UnsendIcon:["@ic_undo", "ArrowAngleLeftUpIcon"],
        UserCheckIcon:["UserIcon", "@ic_friend_request_accepted"],
        UserClockIcon:["UserIcon", "@ic_clock_timeout_16px"],
        UserPlatformIcon:["LaptopPhoneIcon", "@settings/ic_phonelink_24px"],
        VideoDenyIcon:["VideoSlashIcon", "VideoIcon", "@user_profile/ic_video_disabled"],
        VideoSelfieIcon:["VideoIcon", "@ic_video"],
        WarningIcon:["TriangleExclamationPointIcon", "@ic_warning_24px"],
        WaveformIcon:["SoundboardIcon", "@ic_soundboard"],
        WebhookPlusIcon:["WebhookIcon", "@ic_webhook_24px"],
        WindowLaunchIcon:["LinkExternalSmallIcon", "@ic_open_in_browser"],
        XLargeBoldIcon:["CloseLargeBoldIcon", "CloseLargeIcon", "@ic_close_24px"],
        XLargeIcon:["CloseLargeIcon", "@ic_close_24px", "@ic_close"],
        XNeutralIcon:["TwitterIcon", "TwitterNeutralIcon"],
        XSmallBoldIcon:["CloseSmallBoldIcon", "CloseSmallIcon", "@ic_close_16px"],
        XSmallIcon:["CloseSmallIcon", "@ic_close_16px", "@ic_close"]
    };
    const iconPacks = {
        registry:null, table:null, ctx:null, hasActive:false, appliedKey:"",
        active:"", custom:[], trees:new Map(), loadingTrees:new Set(), treeTries:new Map(),
        loaded:false, loading:false, installing:false, error:""
    };
    function normalizeIconPackId(raw) {
        if (typeof raw !== "string") return "";
        const id = raw.trim();
        if (!id) return "";
        const lower = id.toLowerCase();
        return ICONPACK_ID_ALIASES[lower] || lower;
    }
    function sanitizeCustomIconPack(item) {
        if (!item || typeof item !== "object" || Array.isArray(item)) return null;
        let load = typeof item.load === "string" ? item.load.trim() : typeof item.url === "string" ? item.url.trim() : "";
        if (!/^https?:\/\/\S+/i.test(load)) return null;
        load = normalizeThemeUrl(load).replace(/\/?$/, "/");
        const suffix = typeof item.suffix === "string" ? item.suffix.trim().slice(0, 16) : "";
        let name = typeof item.name === "string" ? item.name.trim().slice(0, 80) : "";
        if (!name) {
            const parts = load.replace(/\/+$/, "").split("/").filter(Boolean);
            name = decodeURIComponent(parts[parts.length - 1] || "Custom pack").slice(0, 80);
        }
        const id = typeof item.id === "string" && item.id.trim() ? normalizeIconPackId(item.id) : "custom:" + load.toLowerCase();
        const description = typeof item.description === "string" ? item.description.trim().slice(0, 160) : "";
        const authors = Array.isArray(item.authors) ? item.authors.map(a => a && typeof a.name === "string" ? a.name.trim() : typeof a === "string" ? a.trim() : "").filter(Boolean).slice(0, 4).join(", ").slice(0, 80) :
            typeof item.authors === "string" ? item.authors.trim().slice(0, 80) : "";
        const out = {id, name, description, authors, load, suffix, custom:true};
        if (Array.isArray(item.tree) && item.tree.length) {
            const tree = item.tree.filter(p => typeof p === "string" && p.length <= 240).slice(0, 4000);
            if (tree.length) iconPacks.trees.set(id, new Set(tree));
        }
        return out;
    }
    function iconPackCatalog() {
        return BUILTIN_ICONPACKS.concat(iconPacks.custom);
    }
    function iconPackById(id) {
        if (!id) return null;
        const norm = normalizeIconPackId(id);
        return BUILTIN_ICONPACKS.find(p => p.id === norm) || iconPacks.custom.find(p => p.id === norm || p.id === id) || null;
    }
    // Which icon pack is active right now: the one you picked, or the active theme's plus.iconpack when "Follow theme's icon pack" is on.
    function iconPacksActiveEntry() {
        if (!enabled("iconPacks")) return null;
        if (settings.iconPacksTheme && features.customThemes && enabled("customThemes")) {
            const theme = customThemesActiveEntry();
            const themePackId = theme && theme.plus && theme.plus.iconpack;
            if (themePackId) {
                const fromTheme = iconPackById(themePackId);
                if (fromTheme) return fromTheme;
            }
        }
        return iconPackById(iconPacks.active);
    }
    function expandIconAlias(entry) {
        if (entry.charCodeAt(0) === 64) return ICONPACK_LEGACY_DIR + "/" + entry.slice(1) + ".png";
        if (entry.charCodeAt(0) === 35) return entry.slice(1);
        return ICONPACK_REDESIGN_DIR + "/" + entry + ".png";
    }
    function iconPackCandidates(name, relDir, type) {
        const base = relDir ? relDir + "/" + name + "." + type : name + "." + type;
        const list = [base];
        if (type !== "png") return list;
        if (relDir === ICONPACK_REDESIGN_DIR) {
            if (name.endsWith("-primary")) list.push(ICONPACK_REDESIGN_DIR + "/" + name.slice(0, -8) + ".png");
            if (name.endsWith("NeutralIcon")) list.push(ICONPACK_REDESIGN_DIR + "/" + name.slice(0, -11) + "Icon.png");
            if (name === "TiktokNeutralIcon") list.push(ICONPACK_REDESIGN_DIR + "/TikTokIcon.png");
            else if (name === "YoutubeNeutralIcon") list.push(ICONPACK_REDESIGN_DIR + "/YouTubeIcon.png");
            const aliases = ICONPACK_NAME_ALIASES[name];
            if (aliases) for (let i = 0; i < aliases.length; i++) list.push(expandIconAlias(aliases[i]));
        } else if (relDir.startsWith(ICONPACK_LEGACY_DIR)) {
            if (name === "ic_close_24px" || name === "ic_close") list.push(ICONPACK_REDESIGN_DIR + "/XLargeIcon.png", ICONPACK_REDESIGN_DIR + "/CloseLargeIcon.png");
            else if (name === "ic_close_16px") list.push(ICONPACK_REDESIGN_DIR + "/XSmallIcon.png", ICONPACK_REDESIGN_DIR + "/CloseSmallIcon.png");
            else if (name === "ic_check_24px" || name === "ic_checkmark") list.push(ICONPACK_REDESIGN_DIR + "/CheckmarkLargeIcon.png");
            else if (name === "ic_search" || name === "ic_search_24px") list.push(ICONPACK_REDESIGN_DIR + "/MagnifyingGlassIcon.png");
            else if (name === "ic_trash_24px" || name === "ic_trash_filled") list.push(ICONPACK_REDESIGN_DIR + "/TrashIcon.png");
            else if (name === "ic_cog_24px" || name === "ic_gear") list.push(ICONPACK_REDESIGN_DIR + "/SettingsIcon.png");
            else if (name === "ic_add_24px") list.push(ICONPACK_REDESIGN_DIR + "/PlusLargeIcon.png");
        }
        return list;
    }
    function withPackSuffix(path, suffix) {
        if (!suffix) return path;
        const dot = path.lastIndexOf(".");
        return dot > 0 ? path.slice(0, dot) + suffix + path.slice(dot) : path + suffix;
    }
    // Discord registers an asset only when its module first loads (none at launch, ~1.4k images once every screen has
    // been opened), so a one-time scan of AssetRegistry (84) caught a partial list or nothing and most icons never
    // changed. Each asset ID is resolved the first time it's drawn instead, then cached in iconPacks.table.
    const ICONPACK_MISS = Object.freeze({source:null, tint:""});
    function iconPacksAsset(id) {
        const reg = iconPacks.registry || (iconPacks.registry = safeRequire(84));
        let a = null;
        try { a = reg && typeof reg.getAssetByID === "function" ? reg.getAssetByID(id) : null; } catch (_) { void _; }
        if (!a || a.type !== "png" && a.type !== "jpg" && a.type !== "webp" && a.type !== "gif") return null;
        const name = typeof a.name === "string" ? a.name : "";
        if (!name) return null;
        const loc = typeof a.httpServerLocation === "string" ? a.httpServerLocation : "";
        const rel = loc.split("/").slice(2).join("/").replace(/^\.\.\//, "_/");
        return {id, name, rel, type:a.type, width:a.width || 24, height:a.height || 24, candidates:iconPackCandidates(name, rel, a.type),
            secondaryOf:rel === ICONPACK_REDESIGN_DIR && name.endsWith("-secondary") ? name.slice(0, -10) : ""};
    }
    function iconPacksResolveEntry(id) {
        const ctx = iconPacks.ctx, a = ctx ? iconPacksAsset(id) : null;
        if (!a) return ICONPACK_MISS;
        const uri = ctx.pack ? iconPacksResolveAssetUri(a, ctx.pack, ctx.tree) : "";
        const tint = iconPacksResolvePlusTint(a.name, ctx.plusIcons);
        if (!uri && !tint) return ICONPACK_MISS;
        return Object.freeze({source:uri ? Object.freeze({__bettercordIcon:true, uri, width:a.width, height:a.height}) : null, tint});
    }
    // O(1) after the first draw of each icon: one array read per render.
    function iconPacksEntry(id) {
        if (typeof id !== "number") return ICONPACK_MISS;
        const table = iconPacks.table, hit = table[id];
        return hit !== undefined ? hit : table[id] = iconPacksResolveEntry(id);
    }
    function iconPacksFetchTree(pack) {
        if (!pack || pack.custom || iconPacks.trees.has(pack.id) || iconPacks.loadingTrees.has(pack.id) || typeof global.fetch !== "function") return;
        const id = pack.id;
        iconPacks.loadingTrees.add(id);
        Promise.resolve().then(() => fetchWithTimeout(ICONPACKS_TREE_BASE + encodeURIComponent(id) + ".txt", {method:"GET"}, 12000, "Icon pack fetch timed out"))
            .then(res => res && res.ok ? res.text() : "")
            .then(text => {
                const lines = typeof text === "string" ? text.split(/\r?\n/).map(s => s.trim()).filter(Boolean) : [];
                if (!lines.length) throw new Error("empty");
                iconPacks.trees.set(id, new Set(lines));
                iconPacks.treeTries.delete(id);
                iconPacksPersist();
                if (enabled("iconPacks")) { iconPacks.appliedKey = ""; iconPacksApply(); }
            }).catch(() => {
                // Offline or a GitHub hiccup: try again a little later (3 times) instead of keeping Discord's icons until
                // the pack is picked again.
                const tries = (iconPacks.treeTries.get(id) || 0) + 1;
                iconPacks.treeTries.set(id, tries);
                if (tries <= 3) later(() => { if (enabled("iconPacks") && iconPacksActiveEntry() === pack) iconPacksFetchTree(pack); }, 15000 * tries, false);
            }).then(() => {
                iconPacks.loadingTrees.delete(id);
                notify("iconPacks");
            });
    }
    function iconPacksResolveAssetUri(asset, pack, tree) {
        const load = pack.load, suffix = pack.suffix || "";
        const cands = asset.candidates;
        if (tree && tree.size) {
            for (let i = 0; i < cands.length; i++) {
                const rel = withPackSuffix(cands[i], suffix);
                if (tree.has(rel)) return load + rel;
                if (suffix && tree.has(cands[i])) return load + cands[i];
            }
            // Multi-layer icon (CircleCheckIcon, CircleXIcon, CircleInformationIcon, CircleQuestionIcon, CircleErrorIcon,
            // CirclePlusIcon, CircleMinusIcon, CirclePlayIcon): when a pack provides the primary/base icon without a
            // separate -secondary background layer, replace -secondary with a 1x1 transparent pixel so Discord's stock
            // circle doesn't clash behind the custom icon.
            if (asset.secondaryOf) {
                const primCands = iconPackCandidates(asset.secondaryOf + "-primary", asset.rel, asset.type)
                    .concat(iconPackCandidates(asset.secondaryOf, asset.rel, asset.type));
                for (let i = 0; i < primCands.length; i++) {
                    const rel = withPackSuffix(primCands[i], suffix);
                    if (tree.has(rel) || suffix && tree.has(primCands[i])) return ICONPACK_TRANSPARENT_URI;
                }
            }
            return "";
        }
        // A built-in pack waits for its file list: a guessed path is missing for 31-52% of 349.9's icons in every one of
        // them, and those drew as blank squares. Discord's own icon stays until the list says the pack has one.
        if (!pack.custom) return "";
        // A custom pack without a file list can only be guessed.
        if (asset.rel === ICONPACK_REDESIGN_DIR || asset.rel.startsWith(ICONPACK_LEGACY_DIR)) {
            if (asset.secondaryOf) return "";
            return load + withPackSuffix(cands[0], suffix);
        }
        return "";
    }
    function iconPacksResolvePlusTint(name, plusIcons) {
        if (!plusIcons) return "";
        const direct = plusIcons[name] || (name.endsWith("-primary") ? plusIcons[name.slice(0, -8)] : null);
        const arr = Array.isArray(direct) ? direct : typeof direct === "string" ? [direct] : null;
        if (!arr || !arr.length) return "";
        const p = parseThemeColor(arr[0]);
        return p ? formatThemeColor(p) : "";
    }
    // What every icon is resolved against; a new pack, tint choice or theme starts a fresh cache.
    function iconPacksSetContext(pack, plusIcons) {
        const tree = pack ? iconPacks.trees.get(pack.id) || null : null;
        if (pack && !tree && !pack.custom) iconPacksFetchTree(pack);
        iconPacks.ctx = {pack, tree, plusIcons};
        iconPacks.table = [];
        iconPacks.hasActive = true;
    }
    function iconPacksBumpThemeRevision() {
        customThemes.revision++;
        customThemesBumpFallbackContextKey();
        const store = customThemes.themeStore || (customThemes.themeStore = inspectedExport(1193, "default"));
        try { if (store && typeof store.emitChange === "function") store.emitChange(); } catch (_) { void _; }
    }
    function iconPacksApply() {
        const on = enabled("iconPacks");
        const pack = on ? iconPacksActiveEntry() : null;
        const theme = features.customThemes && enabled("customThemes") ? customThemesActiveEntry() : null;
        const plusIcons = on && theme && theme.plus && theme.plus.icons || null;
        const treeSize = pack && iconPacks.trees.has(pack.id) ? iconPacks.trees.get(pack.id).size : 0;
        const nextKey = on ? (pack ? pack.id + ":" + pack.load + ":" + pack.suffix + ":" + treeSize : "none") +
            "|p:" + (theme && plusIcons ? theme.id + ":" + customThemes.editCounter : "") : "";
        if (nextKey === iconPacks.appliedKey) return;
        iconPacks.appliedKey = nextKey;
        if (!on || (!pack && !plusIcons)) {
            iconPacks.ctx = null;
            iconPacks.table = null;
            iconPacks.hasActive = false;
        } else iconPacksSetContext(pack, plusIcons);
        iconPacksBumpThemeRevision();
        notify("iconPacks");
    }
    // BaseIconImage (4912) is used by all 375 generated design-system icons. Replacing props.source with our frozen
    // {uri, width, height} object invalidates React Compiler's memo slot (c[11] !== source) whenever the pack changes.
    // Previews draw each pack's own icons, so a sample that falls back to Discord's (the "Discord's icons" tile, or an
    // icon a pack lacks) renders inside iconPacksOriginal, which BaseIconImage reads to keep Discord's real icon there.
    let ICONPACK_ORIGINAL_CTX = null;
    function iconPacksOriginalContext() {
        return ICONPACK_ORIGINAL_CTX || (React && React.createContext ? ICONPACK_ORIGINAL_CTX = React.createContext(false) : null);
    }
    function iconPacksKeepOriginal() {
        // useContext only reads a value (it keeps no hook state), so calling it only while a pack is on is safe.
        const ctx = iconPacksOriginalContext();
        if (!ctx || !React.useContext) return false;
        try { return React.useContext(ctx) === true; } catch (_) { return false; }
    }
    // Discord's own image for an icon, already resolved: the Image and resolveAssetSource hooks only swap numeric
    // asset IDs, so this one stays Discord's even while a pack is on.
    function iconPacksOriginalProps(props) {
        const id = props.source, resolve = iconPacks.resolveOriginal;
        if (typeof id !== "number" || typeof resolve !== "function") return props;
        let src = null;
        try { src = resolve(id); } catch (_) { void _; }
        return src && typeof src === "object" ? cloneRecord(props, {source:src}) : props;
    }
    function baseIconImageHook(orig, self, args) {
        if (!iconPacks.hasActive) return orig.apply(self, args);
        const props = args[0];
        if (!props) return orig.apply(self, args);
        if (iconPacksKeepOriginal()) return orig.call(self, iconPacksOriginalProps(props));
        const entry = iconPacksEntry(props.source);
        if (entry === ICONPACK_MISS) return orig.apply(self, args);
        patchHitOnce("iconPacks");
        const next = Object.assign({}, props);
        if (entry.source) next.source = entry.source;
        if (entry.tint) next.color = entry.tint;
        return orig.call(self, next);
    }
    baseIconImageHook.call1 = (orig, self, props) => {
        if (!iconPacks.hasActive || !props) return orig.call(self, props);
        if (iconPacksKeepOriginal()) return orig.call(self, iconPacksOriginalProps(props));
        const entry = iconPacksEntry(props.source);
        if (entry === ICONPACK_MISS) return orig.call(self, props);
        patchHitOnce("iconPacks");
        const next = Object.assign({}, props);
        if (entry.source) next.source = entry.source;
        if (entry.tint) next.color = entry.tint;
        return orig.call(self, next);
    };
    // Direct <RN.Image source={assetId} /> and resolveAssetSource(assetId) callers (legacy ic_* icons, illustrations, status icons).
    function resolveAssetSourceHook(orig, self, args) {
        if (iconPacks.hasActive) {
            const entry = iconPacksEntry(args[0]);
            if (entry.source) return entry.source;
        }
        return orig.apply(self, args);
    }
    resolveAssetSourceHook.call1 = (orig, self, srcId) => {
        if (iconPacks.hasActive) {
            const entry = iconPacksEntry(srcId);
            if (entry.source) return entry.source;
        }
        return orig.call(self, srcId);
    };
    // Every <Image> in Discord (avatars, attachments, emojis, icons) renders through this while a pack is on, and most
    // aren't replaced, so the miss path matters. React calls a function component as (props, secondArg): call2 skips
    // passing arguments on, and a hit no longer copies args (2.16x on Hermes).
    function imageHook(orig, self, args) {
        const props = args[0];
        if (!iconPacks.hasActive || !props) return orig.apply(self, args);
        const entry = iconPacksEntry(props.source);
        if (!entry.source) return orig.apply(self, args);
        const nextArgs = Array.from(args);
        nextArgs[0] = iconPacksImageProps(props, entry);
        return orig.apply(self, nextArgs);
    }
    imageHook.call2 = (orig, self, props, second) => {
        if (!iconPacks.hasActive || !props) return orig.call(self, props, second);
        const entry = iconPacksEntry(props.source);
        return entry.source ? orig.call(self, iconPacksImageProps(props, entry), second) : orig.call(self, props, second);
    };
    imageHook.call1 = (orig, self, props) => imageHook.call2(orig, self, props, undefined);
    function iconPacksImageProps(props, entry) {
        const next = cloneRecord(props, {source:entry.source});
        if (entry.tint) next.style = next.style ? [next.style, {tintColor:entry.tint}] : {tintColor:entry.tint};
        return next;
    }
    function hookImageModule(exports) {
        return exports && exports.default ? hookComponent(exports, imageHook) : exports;
    }
    function hookAssetRegistryModule(exports) {
        if (exports && typeof exports.getAssetByID === "function") {
            iconPacks.registry = exports;
            if (enabled("iconPacks")) { iconPacks.appliedKey = ""; iconPacksApply(); }
        }
        return exports;
    }
    function iconPacksPersist() {
        if (!files || !iconPacks.loaded) return;
        // Only the pack in use keeps its file list on the phone (~40-90 KB); others download again when picked. Keeping
        // every list (558 KB for the 10 built-in packs) neared the 1 MB cap, past which nothing was saved, not even your pick.
        const treesObj = {}, inUse = iconPacksActiveEntry(), keepId = inUse && !inUse.custom ? inUse.id : "", keep = keepId && iconPacks.trees.get(keepId);
        if (keep && keep.size && keep.size <= 4000) treesObj[keepId] = Array.from(keep);
        const payload = JSON.stringify({
            version:1,
            active:iconPacks.active || "",
            custom:iconPacks.custom.slice(0, ICONPACKS_MAX_CUSTOM),
            trees:treesObj
        });
        if (payload.length > ICONPACKS_MAX_BYTES) return;
        Promise.resolve().then(() => files.writeFile("documents", ICONPACKS_FILE, payload, "utf8")).catch(() => {});
    }
    function iconPacksRestore() {
        if (iconPacks.loaded || iconPacks.loading || !files) return;
        let constants;
        try { constants = typeof files.getConstants === "function" ? files.getConstants() : files; } catch (_) { constants = {}; }
        const dir = constants && constants.DocumentsDirPath;
        if (typeof dir !== "string") { iconPacks.loaded = true; return; }
        const path = dir.replace(/\/$/, "") + "/" + ICONPACKS_FILE;
        iconPacks.loading = true;
        Promise.resolve().then(() => files.fileExists(path)).then(exists => exists ? files.readFile(path, "utf8") : null).then(text => {
            if (text && text.length <= ICONPACKS_MAX_BYTES) {
                const parsed = safeJsonParse(text, null);
                if (parsed && typeof parsed === "object") {
                    if (parsed.trees && typeof parsed.trees === "object" && !Array.isArray(parsed.trees)) {
                        for (const id of Object.keys(parsed.trees)) {
                            const arr = parsed.trees[id];
                            if (Array.isArray(arr) && arr.length) iconPacks.trees.set(id, new Set(arr.filter(x => typeof x === "string")));
                        }
                    }
                    if (Array.isArray(parsed.custom) && !iconPacks.custom.length) {
                        const list = [];
                        parsed.custom.slice(0, ICONPACKS_MAX_CUSTOM).forEach(item => {
                            const clean = sanitizeCustomIconPack(item);
                            if (clean && !list.some(x => x.id === clean.id)) list.push(clean);
                        });
                        iconPacks.custom = list;
                    }
                    if (!iconPacks.active && typeof parsed.active === "string" && parsed.active) {
                        iconPacks.active = normalizeIconPackId(parsed.active);
                    }
                }
            }
        }).catch(() => {}).then(() => {
            iconPacks.loading = false;
            iconPacks.loaded = true;
            if (enabled("iconPacks")) { iconPacks.appliedKey = ""; iconPacksApply(); }
            notify("iconPacks");
        });
    }
    function iconPacksInstallFromUrl(rawUrl, onDone) {
        const input = typeof rawUrl === "string" ? rawUrl.trim() : "";
        if (!/^https?:\/\/\S+/i.test(input)) {
            iconPacks.error = tr("Enter a valid https:// or http:// link to an icon pack.");
            notify("iconPacks");
            return Promise.resolve(false);
        }
        const url = normalizeThemeUrl(input);
        // If the link is a folder base URL (doesn't end in .json), add it directly as a custom icon pack base URL.
        if (!/\.json(?:[?#]|$)/i.test(url)) {
            const spec = sanitizeCustomIconPack({load:url});
            if (!spec) {
                iconPacks.error = tr("Enter a valid https:// or http:// link to an icon pack.");
                notify("iconPacks");
                return Promise.resolve(false);
            }
            iconPacks.loaded = true;
            const idx = iconPacks.custom.findIndex(p => p.id === spec.id || p.load === spec.load);
            if (idx >= 0) iconPacks.custom[idx] = spec;
            else {
                if (iconPacks.custom.length >= ICONPACKS_MAX_CUSTOM) iconPacks.custom.pop();
                iconPacks.custom.unshift(spec);
            }
            iconPacks.active = spec.id;
            iconPacks.error = "";
            iconPacksPersist();
            iconPacks.appliedKey = "";
            iconPacksApply();
            reviewToast(reviewUI(), tr("Applied {name}", {name:spec.name}), bcIcon(7683, "CircleCheckIcon"));
            if (typeof onDone === "function") onDone();
            return Promise.resolve(true);
        }
        if (typeof global.fetch !== "function") {
            iconPacks.error = tr("Can't reach the internet right now. Try again in a moment.");
            notify("iconPacks");
            return Promise.resolve(false);
        }
        iconPacks.installing = true;
        iconPacks.error = "";
        notify("iconPacks");
        let timer;
        const timeout = new Promise((_, reject) => {
            timer = later(() => reject(new Error(tr("Icon pack download timed out."))), ICONPACKS_TIMEOUT_MS, false);
        });
        return Promise.race([
            Promise.resolve().then(() => global.fetch(url, {method:"GET", headers:{Accept:"application/json, text/plain, */*"}})).then(res => {
                if (!res || !res.ok) throw new Error(tr("Couldn't download icon pack (HTTP {status}).", {status:res && res.status || "error"}));
                return res.text();
            }),
            timeout
        ]).then(text => {
            if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
            if (typeof text !== "string" || !text.trim()) throw new Error(tr("The link returned an empty file."));
            if (text.length > ICONPACKS_MAX_BYTES) throw new Error(tr("That icon pack file is too large."));
            let json;
            try { json = JSON.parse(text); } catch (_) { throw new Error(tr("That link didn't return valid JSON.")); }
            const spec = sanitizeCustomIconPack(Object.assign({url}, json));
            if (!spec) throw new Error(tr("That JSON file has no icon pack load URL."));
            iconPacks.loaded = true;
            const idx = iconPacks.custom.findIndex(p => p.id === spec.id || p.load === spec.load);
            if (idx >= 0) iconPacks.custom[idx] = spec;
            else {
                if (iconPacks.custom.length >= ICONPACKS_MAX_CUSTOM) iconPacks.custom.pop();
                iconPacks.custom.unshift(spec);
            }
            iconPacks.active = spec.id;
            iconPacks.installing = false;
            iconPacks.error = "";
            iconPacksPersist();
            iconPacks.appliedKey = "";
            iconPacksApply();
            reviewToast(reviewUI(), tr("Applied {name}", {name:spec.name}), bcIcon(7683, "CircleCheckIcon"));
            if (typeof onDone === "function") onDone();
            return true;
        }).catch(err => {
            if (timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timer);
            iconPacks.installing = false;
            iconPacks.error = String(err && err.message || err);
            notify("iconPacks");
            return false;
        });
    }
    function iconPacksUse(id) {
        if (!enabled("iconPacks") || iconPacks.installing) return;
        const norm = id ? normalizeIconPackId(id) : "";
        if (iconPacks.active === norm) return;
        haptic("SELECTION"); animateLayout();
        iconPacks.loaded = true;
        iconPacks.active = norm;
        iconPacks.error = "";
        const pack = iconPackById(norm);
        if (pack && !pack.custom && !iconPacks.trees.has(pack.id)) iconPacksFetchTree(pack);
        iconPacksPersist();
        iconPacks.appliedKey = "";
        iconPacksApply();
    }
    function iconPacksRemoveCustom(id) {
        iconPacks.loaded = true;
        const idx = iconPacks.custom.findIndex(p => p.id === id);
        if (idx < 0) return;
        const removed = iconPacks.custom[idx];
        iconPacks.custom.splice(idx, 1);
        iconPacks.trees.delete(id);
        if (iconPacks.active === id) iconPacks.active = "";
        iconPacksPersist();
        iconPacks.appliedKey = "";
        iconPacksApply();
        reviewToast(reviewUI(), tr("Removed {name}", {name:removed.name}), bcIcon(5978, "TrashIcon"));
    }
    function iconPacksClearCustom() {
        iconPacks.loaded = true;
        iconPacks.custom.forEach(p => iconPacks.trees.delete(p.id));
        iconPacks.custom = [];
        if (iconPacks.active && !BUILTIN_ICONPACKS.some(p => p.id === iconPacks.active)) iconPacks.active = "";
        iconPacks.error = "";
        iconPacksPersist();
        iconPacks.appliedKey = "";
        iconPacksApply();
        reviewToast(reviewUI(), "Custom icon packs cleared", bcIcon(5978, "TrashIcon"));
    }
    // Six icons that exist in every built-in pack and represent Discord's core surfaces: Chat, Notifications, Friends,
    // Reactions, Settings and Voice. Each tile in the gallery renders these 6 icons directly from that pack's URLs.
    const ICONPACK_SHOWCASE = [
        [6796, "ChatIcon"],
        [9269, "BellIcon"],
        [5956, "FriendsIcon"],
        [9528, "ReactionIcon"],
        [10750, "SettingsIcon"],
        [12665, "MicrophoneIcon"]
    ];
    // The pack's own image for a design-system icon, or "" when its file list says it has none (then Discord's stays).
    function iconPackSampleUri(pack, iconName) {
        if (!pack) return "";
        const rel = withPackSuffix(ICONPACK_REDESIGN_DIR + "/" + iconName + ".png", pack.suffix || ""), tree = iconPacks.trees.get(pack.id);
        return tree && tree.size && !tree.has(rel) ? "" : pack.load + rel;
    }
    // One icon as it looks with this pack: the pack's image in the given color, or Discord's own icon when the pack
    // doesn't have it or the image fails to load, so a preview never shows an empty box.
    function PackIcon(props) {
        const [failed, setFailed] = React.useState(""), uri = props.pack ? iconPackSampleUri(props.pack, props.name) : "", px = props.px || 22;
        if (uri && uri !== failed && RN.Image) return el(RN.Image, {source:{uri, width:px, height:px}, fadeDuration:0, resizeMode:"contain",
            style:{width:px, height:px, tintColor:props.color || undefined}, onError:() => setFailed(uri)});
        const icon = el(bcIcon(props.id, props.name), {size:px >= 22 ? "sm" : "xs", color:props.color});
        const ctx = iconPacksOriginalContext();
        return ctx ? el(ctx.Provider, {value:true}, icon) : icon;
    }
    // A mini icon showcase inside each gallery tile: 6 icons in a 3x2 grid on a soft themed surface.
    function iconPackMiniGrid(pack, k, tintColor) {
        return el(RN.View, {style:{height:84, borderRadius:12, backgroundColor:k.segTrack.backgroundColor, paddingHorizontal:12, paddingVertical:10,
            flexDirection:"row", flexWrap:"wrap", alignItems:"center", justifyContent:"space-between", rowGap:10}},
            ICONPACK_SHOWCASE.map(([modId, iconName]) => el(RN.View, {key:iconName, style:{width:"30%", alignItems:"center", justifyContent:"center"}},
                el(PackIcon, {pack, id:modId, name:iconName, color:tintColor}))));
    }
    // Live preview at the top of the Icon packs page: shows a channel header, a message with quick actions, a message bar
    // and Discord's bottom tab bar, all using the active icon pack and updating immediately when you tap any pack below.
    function IconPacksPreview(props) {
        useSettings("iconPacks");
        if (features.customThemes) useSettings("customThemes");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = !!props.on, active = props.active;
        const packLabel = active ? active.name : tr("Discord's icons");
        // Drawn from the active pack directly, so the preview changes the moment you tap a pack (Discord's own icons only
        // switch once the pack's file list has loaded) and falls back to Discord's icon for one the pack lacks.
        const pack = on ? active : null;
        const TabIcon = (modId, name, selected) => el(RN.View, {key:name, style:{flex:1, alignItems:"center", justifyContent:"center", paddingVertical:8, gap:3}},
            el(PackIcon, {pack, id:modId, name, color:selected ? s.name.color : k.iconMuted.color}),
            el(RN.View, {style:{width:selected ? 16 : 0, height:3, borderRadius:1.5, backgroundColor:k.brandFg.color}}));
        const body = el(RN.View, {key:"body", style:{paddingVertical:2}},
            previewMessage(s, "msg", "Sam", "#5865f2", tr("Today at 4:01 PM"),
                el(RN.View, {style:{gap:6}},
                    el(RN.Text, {style:s.text}, tr("Switched to {pack} — every icon updates at once!", {pack:packLabel})),
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8, marginTop:2}},
                        [[9528, "ReactionIcon", "3"], [12134, "ArrowAngleLeftUpIcon", tr("Reply")], [5971, "CopyIcon", tr("Copy Text")], [9891, "StarIcon", ""]].map(([id, name, label]) =>
                            el(RN.View, {key:name, style:{flexDirection:"row", alignItems:"center", height:28, borderRadius:14, paddingHorizontal:9, gap:5, backgroundColor:k.headerPill.backgroundColor}},
                                el(PackIcon, {pack, id, name, px:16, color:k.icon.color}),
                                label ? el(RN.Text, {style:[s.muted, {fontSize:12, fontWeight:"600"}]}, label) : null))))));
        const tabs = el(RN.View, {key:"tabs", style:[k.strip, {flexDirection:"row", alignItems:"center", paddingHorizontal:8}]},
            TabIcon(6796, "ChatIcon", true),
            TabIcon(5956, "FriendsIcon", false),
            TabIcon(9269, "BellIcon", false),
            TabIcon(10750, "SettingsIcon", false));
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Icon packs preview", [body], {
                header:previewHeader(k, {title:"design", icons:[[10899, "PinIcon"], [9269, "BellIcon"], [7422, "MagnifyingGlassIcon"]]}),
                footer:el(RN.View, {key:"foot"},
                    previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#design"})}),
                    tabs,
                    !on ? null : previewCaption(s, active ? tr("{name} is active across Discord.", {name:active.name}) : tr("Tap any icon pack below to try it live.")))
            }));
    }
    function IconPacksSettings() {
        useSettings("iconPacks");
        useLanguage();
        if (features.customThemes) useSettings("customThemes");
        const [urlDraft, setUrlDraft] = React.useState("");
        const ui = reviewUI();
        React.useEffect(() => {
            if (enabled("iconPacks")) iconPacksRestore();
        }, []);
        if (!React || !RN) return null;
        const s = useThemeTileStyles(), k = usePreviewChrome();
        const Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.View, Check = bcIcon(7636, "CheckmarkSmallIcon");
        const on = enabled("iconPacks"), busy = iconPacks.installing;
        const canInstall = on && !busy && /^https?:\/\/\S+/i.test(urlDraft.trim());
        const onInstall = () => {
            if (!canInstall) return;
            iconPacksInstallFromUrl(urlDraft, () => setUrlDraft(""));
        };
        const onPaste = () => {
            if (!on || busy) return;
            const clip = ui.clipboard || RN.Clipboard;
            if (!clip || typeof clip.getString !== "function") return;
            Promise.resolve().then(() => clip.getString()).then(str => {
                if (typeof str === "string" && str.trim()) setUrlDraft(str.trim());
            }).catch(() => {});
        };
        const empty = !urlDraft.trim();
        const urlInput = inputWithButton(ui, "input", {
            label:tr("Icon pack link"),
            value:urlDraft,
            autoCapitalize:"none",
            autoCorrect:false,
            keyboardType:"url",
            placeholder:tr("https://.../pack/ or config.json"),
            onSubmitEditing:onInstall,
            returnKeyType:"go",
            editable:on && !busy,
            isDisabled:!on || busy
        }, text => setUrlDraft(String(text || "")), busy ? "Installing…" : empty ? "Paste" : "Install", empty ? onPaste : onInstall, empty ? !on || busy : !canInstall);
        const line = (value, variant, color, fallback) => Text ? el(Text, {variant, color, lineClamp:1, numberOfLines:1}, value) :
            el(RN.Text, {style:fallback, numberOfLines:1}, value);
        const text = (value, variant, color, fallback) => Text ? el(Text, {variant, color}, value) : el(RN.Text, {style:fallback}, value);
        const active = iconPacksActiveEntry();
        const activeTheme = features.customThemes && enabled("customThemes") ? customThemesActiveEntry() : null;
        const themePack = activeTheme && activeTheme.plus && activeTheme.plus.iconpack ? iconPackById(activeTheme.plus.iconpack) : null;
        const followingTheme = !!(on && settings.iconPacksTheme && themePack);
        const makeTile = opts => el(Press, {
            key:opts.key,
            style:[s.tile, opts.selected ? s.on : null, {opacity:opts.disabled ? 0.5 : 1}],
            accessibilityRole:"radio",
            accessibilityLabel:opts.name,
            accessibilityHint:opts.sub || undefined,
            accessibilityState:{selected:!!opts.selected, disabled:!!opts.disabled},
            disabled:!!opts.disabled,
            onPress:opts.onPress,
            onLongPress:opts.onLongPress,
            delayLongPress:400
        },
        iconPackMiniGrid(opts.pack, k, k.icon.color),
        opts.selected ? el(RN.View, {style:s.check, pointerEvents:"none"}, popIn("check:" + opts.key, el(Check, {size:"xs", color:"#ffffff"}))) : null,
        el(RN.View, {style:{paddingHorizontal:8, paddingTop:8, paddingBottom:6, gap:1}},
            line(opts.name, "text-sm/semibold", "text-strong", {color:"#f2f3f5", fontSize:14, fontWeight:"600"}),
            opts.sub ? line(opts.sub, "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12}) : null));
        const tiles = [makeTile({
            key:"discord",
            pack:null,
            name:tr("Discord's icons"),
            sub:on && !active ? tr("In use") : tr("Default"),
            selected:on && !active,
            disabled:!on || busy,
            onPress:() => { if (followingTheme) setSetting("iconPacksTheme", false); iconPacksUse(""); }
        })];
        iconPackCatalog().forEach(pack => {
            if (!pack) return;
            const selected = !!(on && active && active.id === pack.id);
            const isLoading = iconPacks.loadingTrees.has(pack.id);
            const sub = selected ? (isLoading ? tr("Loading icons…") : followingTheme && themePack && themePack.id === pack.id ? tr("From theme") : tr("In use")) :
                pack.authors ? tr("by {author}", {author:pack.authors}) : pack.description || "";
            tiles.push(makeTile({
                key:"pack:" + pack.id,
                pack,
                name:pack.name,
                sub,
                selected,
                disabled:!on || busy,
                onPress:() => { if (followingTheme && themePack && themePack.id !== pack.id) setSetting("iconPacksTheme", false); iconPacksUse(pack.id); },
                onLongPress:pack.custom ? () => confirmAction("Remove icon pack?", tr("Remove {name} from this phone?", {name:pack.name}), "Remove", () => iconPacksRemoveCustom(pack.id)) : undefined
            }));
        });
        const gallery = el(RN.View, {key:"packs", style:{gap:8}},
            groupTitle("title", "Icon packs"),
            el(RN.View, {style:{flexDirection:"row", flexWrap:"wrap", justifyContent:"space-between", rowGap:12}, accessibilityRole:"radiogroup"}, tiles));
        const problem = on && iconPacks.error ? el(RN.View, {key:"error", style:{paddingHorizontal:12, paddingBottom:12, gap:2}, accessibilityLiveRegion:"polite"},
            text(tr("Couldn't install the icon pack"), "text-sm/semibold", "text-feedback-critical", {color:"#f23f43", fontSize:14, fontWeight:"600"}),
            text(iconPacks.error, "text-xs/medium", "text-muted", {color:"#949ba4", fontSize:12})) : null;
        // A built-in pack whose file list couldn't be downloaded keeps Discord's icons; say why and offer to try again,
        // instead of the pack looking picked but doing nothing.
        const stuck = on && active && !active.custom && !iconPacks.trees.has(active.id) && !iconPacks.loadingTrees.has(active.id) &&
            (iconPacks.treeTries.get(active.id) || 0) > 0;
        const RetryButton = stuck ? inspectedExport(5776, "Button") : null;
        const retry = () => { haptic("SELECTION"); iconPacks.treeTries.delete(active.id); iconPacksFetchTree(active); notify("iconPacks"); };
        const groups = [
            el(ReloadBanner, {key:"reload"}),
            on ? null : offCard("status", bcIcon(12325, "ImageSparkleIcon"), "iconPacks"),
            stuck ? statusCard("status", "Can't reach the internet right now. Try again in a moment.", {title:active.name, IconComponent:bcIcon(12325, "ImageSparkleIcon"),
                trailing:RetryButton ? el(RetryButton, {text:tr("Retry"), size:"sm", variant:"secondary", onPress:retry}) : null}) : null,
            el(IconPacksPreview, {key:"preview", on, active}),
            gallery,
            // Its only row needs Custom themes; without it the group was an empty "Display" title.
            features.customThemes ? el(Group, {key:"display", title:tr("Display")},
                switchRow(Switch, "iconPacksTheme", "Follow theme's icon pack", "Uses the icon pack recommended by your active custom theme, when it sets one.", rowIcon(17540, "EyeDropperIcon"))) : null,
            el(Group, {key:"install", title:tr("Add from link"), description:tr("Paste a custom icon pack folder URL or config.json link.")},
                el(RN.View, {key:"input", style:{padding:12}}, urlInput), problem),
            iconPacks.custom.length ? el(Group, {key:"manage", title:tr("Manage")},
                actionRow(ui, "clear", "Clear custom icon packs",
                    pl(iconPacks.custom.length, "Removes {n} custom icon pack from this phone.", "Removes {n} custom icon packs from this phone."),
                    () => confirmAction("Clear custom icon packs?", "Every custom icon pack you added will be removed from this phone.", "Clear", iconPacksClearCustom),
                    !on, true)) : null,
            footnote("note", iconPacks.custom.length ? "Hold a custom icon pack to remove it. Icons change right away, with no restart." : "Icons change across Discord right away, with no restart.")
        ];
        return settingsBody(ui, groups, {keyboardShouldPersistTaps:"handled"});
    }
    // Message highlights settings: a live chat preview, the bar width as a segmented choice, and a row of color
    // swatches per highlight, with Discord's own color picker (showCustomColorPickerActionSheet 15613) for any color.
    const HIGHLIGHT_PING_CHOICES = [["default", "Yellow", "#f0b232"], ["blurple", "Blurple", "#5865f2"], ["cyan", "Cyan", "#00a8fc"],
        ["green", "Green", "#23a55a"], ["pink", "Pink", "#eb459e"], ["purple", "Purple", "#9b59b6"]];
    const HIGHLIGHT_DELETED_CHOICES = [["default", "Red", "#f23f43"], ["orange", "Orange", "#e67e22"], ["yellow", "Yellow", "#f0b232"],
        ["pink", "Pink", "#eb459e"], ["purple", "Purple", "#9b59b6"], ["cyan", "Cyan", "#00a8fc"]];
    const HIGHLIGHT_DARK = {chat:{borderRadius:16, overflow:"hidden", backgroundColor:"#1a1a1e", borderWidth:1, borderColor:"#ffffff14", paddingVertical:8},
        name:{color:"#f2f3f5", fontSize:15, fontWeight:"600"}, text:{color:"#dbdee1", fontSize:15, lineHeight:20}, muted:{color:"#949ba4", fontSize:12},
        spine:{borderColor:"#4e5058"}, mention:{backgroundColor:"#5865f24d", color:"#c9cdfb", fontWeight:"600"},
        card:{backgroundColor:"#2b2d31", borderRadius:16, paddingHorizontal:16, paddingVertical:16, gap:16}, divider:{height:1, backgroundColor:"#ffffff14"},
        ring:{borderColor:"#f2f3f5"}, dashed:{borderColor:"#949ba4"}};
    // The rounded card the color pickers sit on, in the theme's card color.
    function highlightCardStyle() {
        return useThemed("highlightCard", c => ({card:cloneRecord(HIGHLIGHT_DARK.card, {backgroundColor:c.CARD_BACKGROUND_DEFAULT}),
            divider:{height:1, backgroundColor:c.BORDER_SUBTLE}}), HIGHLIGHT_DARK).card;
    }
    // Discord's own color picker sheet, the one its role and profile colors use. Returns false when it can't open.
    function highlightPickColor(current, presets, onPick) {
        const show = inspectedExport(12508, "default");
        if (typeof show !== "function") return false;
        try {
            show({color:hexInt(current), suggestedColors:presets.map(choice => choice[2]), onSelect:value => {
                const hex = typeof value === "string" ? (hexInt(value) != null ? intHex(hexInt(value)) : null) : intHex(value);
                if (hex) onPick(hex);
            }});
            return true;
        } catch (_) { return false; }
    }
    // Keyed on the color and width, so it mounts again only when one of them changes. It glows only when the page
    // says that highlight just changed (props.fresh), never on the page's first draw.
    function HighlightGlow(props) {
        const A = motion(), ref = React.useRef(null);
        if (!ref.current && A) ref.current = new A.Value(props.fresh && !reduceMotion ? 1 : 0);
        React.useEffect(() => {
            const value = ref.current;
            if (!value || !props.fresh || reduceMotion) return undefined;
            const run = A.timing(value, {toValue:0, duration:900, easing:easeOut(), useNativeDriver:true});
            run.start();
            return () => run.stop();
        }, []);
        return ref.current ? el(A.View, {pointerEvents:"none", style:{position:"absolute", left:0, right:0, top:0, bottom:0, backgroundColor:props.hex + "40", opacity:ref.current}}) : null;
    }
    function highlightPreview(props) {
        const s = useThemed("highlightPreview", c => ({chat:cloneRecord(HIGHLIGHT_DARK.chat, {backgroundColor:c.CHANNEL_BACKGROUND_DEFAULT || c.BACKGROUND_BASE_LOWER, borderColor:c.BORDER_SUBTLE}),
            name:cloneRecord(HIGHLIGHT_DARK.name, {color:c.TEXT_STRONG}), text:cloneRecord(HIGHLIGHT_DARK.text, {color:c.TEXT_DEFAULT}),
            muted:cloneRecord(HIGHLIGHT_DARK.muted, {color:c.TEXT_MUTED}), spine:{borderColor:c.INTERACTIVE_MUTED || c.BORDER_STRONG},
            mention:cloneRecord(HIGHLIGHT_DARK.mention, {backgroundColor:c.MENTION_BACKGROUND, color:c.MENTION_FOREGROUND})}), HIGHLIGHT_DARK);
        const me = props.me, myName = me && (me.globalName || me.global_name || me.username) || tr("you");
        const uri = userNotifAvatarUri(me, 80), bar = props.bar;
        const face = size => uri && RN.Image ? el(RN.Image, {source:{uri}, style:{width:size, height:size, borderRadius:size / 2}}) :
            el(RN.View, {style:{width:size, height:size, borderRadius:size / 2, backgroundColor:"#5865f2", alignItems:"center", justifyContent:"center"}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:Math.round(size * 0.42), fontWeight:"700"}}, myName.slice(0, 1).toUpperCase()));
        const letter = (char, color) => el(RN.View, {style:{width:40, height:40, borderRadius:20, backgroundColor:color, alignItems:"center", justifyContent:"center"}},
            el(RN.Text, {style:{color:"#ffffff", fontSize:16, fontWeight:"700"}}, char));
        const header = (name, time) => el(RN.View, {style:{flexDirection:"row", alignItems:"baseline", marginBottom:2}},
            el(RN.Text, {style:s.name, numberOfLines:1}, name), el(RN.Text, {style:[s.muted, {marginLeft:8}]}, time));
        // A highlight that just changed glows once, like a new mention arriving, then settles to its normal tint.
        // props.count shows only the first few messages (while Watch plays), props.beats replays one's glow, props.ripple
        // marks a tap, and props.onPress makes a highlighted message tappable.
        const Press = RN.Pressable || RN.View, count = props.count == null ? 3 : props.count;
        const message = (key, hex, children) => {
            const beat = props.beats && props.beats[key] || 0;
            const alpha = key === "reply" ? props.pingAlpha || "1a" : key === "deleted" ? props.deletedAlpha || "1a" : "1a";
            const body = el(RN.View, {key, style:{paddingHorizontal:12, paddingVertical:6, backgroundColor:hex ? hex + alpha : undefined}},
                hex ? el(HighlightGlow, {key:"glow:" + hex + ":" + bar + ":" + beat, hex, fresh:!!(props.fresh && props.fresh[key])}) : null,
                hex && bar > 0 ? el(RN.View, {style:{position:"absolute", left:0, top:0, bottom:0, width:bar, backgroundColor:hex}}) : null, children,
                props.ripple ? props.ripple(key) : null);
            return hex && props.onPress ? el(Press, {key, onPress:() => props.onPress(key), accessibilityRole:"button", accessibilityHint:tr("Tap to see it light up again")}, body) : body;
        };
        const question = tr("Did everyone see the new update?");
        return el(RN.View, {key:props.key, style:[s.chat, {paddingVertical:0}], accessible:true, accessibilityLabel:tr("Message highlight preview")},
            props.header || null,
            el(RN.View, {style:{paddingVertical:4}},
                message("plain", null, el(RN.View, {style:{flexDirection:"row", gap:12}}, face(40),
                    el(RN.View, {style:{flex:1}}, header(myName, tr("Today at 4:01 PM")), el(RN.Text, {style:s.text}, question)))),
                count < 2 ? null : message("reply", props.ping, el(RN.View, null,
                    el(RN.View, {style:{flexDirection:"row", alignItems:"center", marginBottom:4}},
                        el(RN.View, {style:[{width:28, height:10, marginLeft:19, marginRight:4, marginTop:8, borderLeftWidth:2, borderTopWidth:2, borderTopLeftRadius:6}, s.spine]}),
                        el(RN.View, {style:{marginRight:4}}, face(16)),
                        el(RN.Text, {style:[s.muted, {fontWeight:"600", marginRight:4}], numberOfLines:1}, myName),
                        el(RN.Text, {style:[s.muted, {flex:1}], numberOfLines:1}, question)),
                    el(RN.View, {style:{flexDirection:"row", gap:12}}, letter("S", "#eb459e"),
                        el(RN.View, {style:{flex:1}}, header("Sam", tr("Today at 4:03 PM")),
                            el(RN.Text, {style:s.text}, el(RN.Text, {style:s.mention}, "@" + myName), " " + tr("Yes, it looks great!")))))),
                props.deleted && count >= 3 ? el(RN.View, {style:{height:4}}) : null,
                props.deleted && count >= 3 ? message("deleted", props.pending ? null : props.deleted, el(RN.View, {style:{flexDirection:"row", gap:12}}, letter("A", "#3ba55c"),
                    el(RN.View, {style:{flex:1}}, header("Alex", tr("Today at 4:05 PM")),
                        el(RN.Text, {style:s.text}, tr("Oops, wrong chat. Deleting this."))))) : null,
                props.tip || null),
            props.caption ? previewCaption(s, props.caption) : null, props.footer || null);
    }
    // A live chat preview: your question, Sam's reply mentioning you (highlighted in your reply color), and Alex's kept
    // deleted message (highlighted in your deleted color). Changing the colors or bar width below lights up the matching message right away.
    function HighlightPreview(props) {
        useSettings("messageHighlight");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), given = props.fresh || {};
        return el(RN.View, {key:"preview"},
            highlightPreview({key:"chat", me:props.me, bar:props.bar, ping:props.ping, pingAlpha:props.pingAlpha, deleted:props.deleted, deletedAlpha:props.deletedAlpha,
                fresh:{reply:!!given.reply, deleted:!!given.deleted},
                header:previewHeader(k, {title:"general"}),
                footer:previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#general"})})}));
    }
    // One highlight's colors: its name and current color, then a row of swatches and a last one for any color.
    function highlightColorPicker(props) {
        const s = useThemed("highlightPicker", c => ({ring:{borderColor:c.TEXT_STRONG}, dashed:{borderColor:c.TEXT_MUTED}}), HIGHLIGHT_DARK);
        const Text = inspectedExport(5762, "Text"), Press = RN.Pressable || RN.View, Check = bcIcon(7636, "CheckmarkSmallIcon"), Dropper = bcIcon(17540, "EyeDropperIcon");
        const value = props.value, on = props.on, custom = typeof value === "string" && value.startsWith("#");
        const active = props.choices.find(choice => choice[0] === value), activeHex = highlightColorHex(value, props.defaultHex);
        const activeName = active ? tr(active[1]) : activeHex.toUpperCase();
        const swatch = (key, label, hex, selected, onPress, inner) => el(RN.View, {key, style:{flex:1, alignItems:"center"}},
            el(Press, {accessible:true, accessibilityRole:"radio", accessibilityLabel:label, accessibilityState:{selected, disabled:!on}, disabled:!on, onPress,
                hitSlop:{top:4, bottom:4, left:2, right:2},
                style:[{width:40, height:40, borderRadius:20, alignItems:"center", justifyContent:"center", borderWidth:2, borderColor:"transparent"}, selected ? s.ring : null, {opacity:on ? 1 : 0.4}]},
                el(RN.View, {style:[{width:30, height:30, borderRadius:15, alignItems:"center", justifyContent:"center", backgroundColor:hex || "transparent"},
                    hex ? null : [{borderWidth:2, borderStyle:"dashed"}, s.dashed]]}, inner)));
        const tick = hex => el(Check, {size:"sm", color:isLightHex(hex) ? "#000000" : "#ffffff"});
        const pickAny = () => { if (on && !highlightPickColor(activeHex, props.choices, hex => setSetting(props.setting, hex)) && props.onNoPicker) props.onNoPicker(); };
        return el(RN.View, {key:props.setting, style:{gap:12}},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", gap:8}},
                el(RN.View, {style:{flex:1}}, Text ? el(Text, {variant:"text-md/semibold", color:"text-strong"}, tr(props.title)) :
                    el(RN.Text, {style:{color:"#f2f3f5", fontSize:16, fontWeight:"600"}}, tr(props.title))),
                el(RN.View, {style:{width:10, height:10, borderRadius:5, backgroundColor:activeHex}}),
                Text ? el(Text, {variant:"text-sm/medium", color:"text-muted"}, activeName) : el(RN.Text, {style:{color:"#949ba4", fontSize:13}}, activeName)),
            el(RN.View, {style:{flexDirection:"row", alignItems:"center"}, accessibilityRole:"radiogroup"},
                props.choices.map(([choice, label, hex]) => swatch(choice, tr(label), hex, value === choice, () => { if (on && value !== choice) { haptic("SELECTION"); setSetting(props.setting, choice); } },
                    value === choice ? popIn("tick:" + choice, tick(hex)) : null)),
                swatch("custom", tr("Any color"), custom ? value : null, custom, pickAny, custom ? popIn("tick:" + value, tick(value)) : el(Dropper, {size:"xs"}))));
    }
    function MessageHighlightSettings() {
        useSettings("messageHighlight");
        useLanguage();
        const ui = reviewUI();
        const [hexDraft, setHexDraft] = React.useState(""), [hexOpen, setHexOpen] = React.useState(false);
        // What the preview last showed, so only the highlight you just changed glows.
        const shown = React.useRef(null), card = highlightCardStyle();
        if (!React || !RN) return null;
        const on = enabled("messageHighlight"), showDeleted = !!features.noDelete;
        const pingHex = on ? highlightColorHex(settings.messageHighlightPingColor, "#f0b232") : "#f0b232";
        // Kept deleted messages show here as Keep deleted messages draws them, so the bar width can be judged on both.
        const delHex = highlightColorHex(settings.noDeleteColor, "#f23f43"), delAlpha = highlightAlpha(settings.noDeleteBrightness);
        const hlStyle = settings.messageHighlightStyle === "row" ? "row" : "bar";
        const barWidth = hlStyle === "row" ? 0 : (on ? settings.messageHighlightThickness : 1) * 2, last = shown.current;
        const pingAlpha = on ? highlightAlpha(settings.messageHighlightBrightness) : "1a";
        const fresh = last ? {reply:last.ping !== pingHex || last.bar !== barWidth || last.alpha !== pingAlpha, deleted:last.bar !== barWidth} : null;
        shown.current = {ping:pingHex, bar:barWidth, alpha:pingAlpha};
        const changed = settings.messageHighlightThickness !== 2 || settings.messageHighlightPingColor !== "default" || settings.messageHighlightBrightness !== 50 || hlStyle !== "bar";
        const resetAll = () => {
            setSetting("messageHighlightThickness", 2); setSetting("messageHighlightPingColor", "default"); setSetting("messageHighlightBrightness", 50);
            setSetting("messageHighlightStyle", "bar");
            setHexOpen(false); reviewToast(ui, "Highlights reset", bcIcon(7683,"CircleCheckIcon"));
        };
        // When Discord's color picker can't open, a hex box opens under the colors instead.
        const cleanHex = String(hexDraft || "").trim(), validHex = /^#?[0-9a-fA-F]{6}$/.test(cleanHex);
        const applyHex = () => {
            if (!on || !validHex) return;
            setSetting("messageHighlightPingColor", (cleanHex.startsWith("#") ? cleanHex : "#" + cleanHex).toLowerCase());
            setHexOpen(false); setHexDraft("");
        };
        const groups = [
            on ? null : offCard("status", bcIcon(18966, "PaintbrushThinIcon"), "messageHighlight"),
            el(HighlightPreview, {key:"preview", on, me:currentUser(), bar:barWidth, ping:pingHex, pingAlpha, deleted:showDeleted ? delHex : null, deletedAlpha:delAlpha, fresh}),
            radioGroup(ui, "hlstyle", "Highlight style", "messageHighlightStyle", on, [
                ["bar", "Side bar + tint (Default)", "Draws the vertical accent bar alongside the row background tint."],
                ["row", "Full-row tint (No bar)", "Borderless full-row highlight without the vertical side bar."]
            ]),
            el(RN.View, {key:"thickness", style:{gap:8}},
                groupTitle("title", "Left bar width"),
                bettercordSegmented({key:"choice", value:settings.messageHighlightThickness, disabled:!on || hlStyle === "row", onChange:value => setSetting("messageHighlightThickness", value),
                    items:HIGHLIGHT_THICKNESSES.map(n => ({value:n, label:n === 0 ? tr("None") : tr("{n} dp", {n:n * 2})}))})),
            el(RN.View, {key:"colors", style:{gap:8}},
                groupTitle("title", "Look"),
                el(RN.View, {style:card},
                    highlightColorPicker({setting:"messageHighlightPingColor", title:"Replies and mentions", choices:HIGHLIGHT_PING_CHOICES, defaultHex:"#f0b232", on,
                        value:settings.messageHighlightPingColor, onNoPicker:() => { setHexOpen(true); setHexDraft(settings.messageHighlightPingColor.startsWith("#") ? settings.messageHighlightPingColor : ""); }}),
                    hexOpen ? inputWithButton(ui, "hex", {value:hexDraft, label:tr("Hex color"), autoCapitalize:"none", autoCorrect:false, maxLength:7, placeholder:"#5865f2",
                        onSubmitEditing:applyHex, returnKeyType:"done", editable:on, isDisabled:!on}, text => setHexDraft(String(text || "")), "Use", applyHex, !on || !validHex) : null)),
            el(PresetOrCustom, {key:"brightness", title:"Brightness", value:settings.messageHighlightBrightness, disabled:!on, min:0, max:100, placeholder:50,
                inputLabel:tr("Brightness, 0 to 100"), format:n => tr("{n}%", {n}), onChange:value => setSetting("messageHighlightBrightness", value),
                presets:BRIGHTNESS_STEPS.map(n => ({value:n, label:tr("{n}%", {n})})), hint:"50% is how Discord draws it."}),
            // Only while something differs from the defaults: a greyed-out Reset that can't do anything is just clutter.
            changed ? el(ui.TableRowGroup || RN.View, {key:"manage", title:tr("Manage")},
                actionRow(ui, "reset", "Reset to defaults", "A 4 dp bar, yellow at 50% brightness.", resetAll, !on)) : null,
            footnote("note", showDeleted ? "Changes show in chat right away, with no restart. Deleted messages have their own color in Keep deleted messages." :
                "Changes show in chat right away, with no restart.")
        ];
        return settingsBody(ui, groups, {keyboardShouldPersistTaps:"handled"});
    }
    // Unlock Discord experiments (#96, from Experiments by maisy): Discord shows Dev Tools (and its Experiments screen)
    // to staff. While on, isStaffEnv (1403) says yes for the signed-in account, so DeveloperExperimentStore (7674)
    // turns isDeveloper on, and ExperimentStore (5112) gets its OVERLAY_INITIALIZE handler again with a copy of you
    // carrying the STAFF flag, which is when it starts honoring overrides. Your real user object is never changed, and
    // nothing leaves the phone. Discord keeps both stores unlocked until it reopens, so turning it off offers that.
    const experiments = {dispatcher:null, unlocked:false};
    const EXPERIMENT_STORES = new Set(["ExperimentStore", "DeveloperExperimentStore"]);
    function experimentsMe() {
        const store = userStore || inspectedExport(1389, "default");
        try { return store && typeof store.getCurrentUser === "function" ? store.getCurrentUser() : null; } catch (_) { return null; }
    }
    function hookStaffEnv(exports) {
        // Hermes HBC98: 40.0 -> 23.0 us per 100 calls (1.74x) with the one-argument fast path.
        const answer = (real, user) => {
            if (real || !enabled("experiments")) return real;
            const me = experimentsMe();
            return !!(user && me && user.id === me.id);
        };
        const check = (orig, self, args) => answer(orig.apply(self, args), args[0]);
        check.call1 = (orig, self, user) => answer(orig.call(self, user), user);
        return hookExport(exports, "isStaffEnv", check);
    }
    function experimentsInit(dispatcher) {
        if (experiments.dispatcher || !dispatcher || typeof dispatcher.subscribe !== "function") return;
        experiments.dispatcher = dispatcher;
        dispatcher.subscribe("CONNECTION_OPEN", () => { if (enabled("experiments")) experimentsEnable(); });
    }
    function experimentsEnable() {
        const d = experiments.dispatcher || inspectedExport(572, "default"), me = experimentsMe();
        const store = inspectedExport(5660, "default"), flags = inspectedExport(1071, "UserFlags");
        if (!d || !me || !store || typeof store.getSerializedState !== "function" || !flags || typeof flags.STAFF !== "number") return false;
        let handlers = null;
        try { handlers = d._actionHandlers.getOrderedActionHandlers({type:"OVERLAY_INITIALIZE"}); } catch (_) { return false; }
        if (!handlers || typeof handlers.forEach !== "function") return false;
        const action = {type:"OVERLAY_INITIALIZE", serializedExperimentStore:store.getSerializedState(), user:cloneRecord(me, {flags:(me.flags | 0) | flags.STAFF})};
        handlers.forEach(entry => {
            if (!entry || !EXPERIMENT_STORES.has(entry.name) || typeof entry.actionHandler !== "function") return;
            try { entry.actionHandler(action); experiments.unlocked = true; } catch (_) { void _; }
        });
        [store, inspectedExport(9743, "default")].forEach(changed => { try { if (changed && typeof changed.emitChange === "function") changed.emitChange(); } catch (_) { void _; } });
        return experiments.unlocked;
    }
    function experimentsAskReopen() {
        if (!RN || settings.experiments) return;
        const title = tr("Unlock Discord experiments"), body = tr("Discord needs to reopen to hide Dev Tools and experiments again.");
        const reopen = () => { reopenDiscord(); };
        const ui = reviewUI();
        if (ui.alerts && typeof ui.alerts.show === "function") try {
            ui.alerts.show({title, body, confirmText:tr("Reopen now"), cancelText:tr("Later"), onConfirm:reopen}); return;
        } catch (_) { void _; }
        if (RN.Alert) RN.Alert.alert(title, body, [{text:tr("Later"), style:"cancel"}, {text:tr("Reopen now"), onPress:reopen}]);
    }
    // Hide blocked or ignored messages (#91, from Rain): filters hidden messages out of the stream createChannelStream
    // (12809) walks, before Discord groups messages or builds BLOCKED_GROUP / IGNORED_GROUP rows. MessageStore itself is
    // untouched, adjacent messages around a hidden one join into one group, and toggling an option redraws the open chat.
    const hideBlocked = {relationships:null, references:null, version:0, dispatcher:null, lastErrAt:0, checked:0, blockedHits:0, ignoredHits:0};
    function hideBlockedAuthorBlocked(msg) {
        if (!msg || typeof msg !== "object") return false;
        if (msg.blocked === true) return true;
        const rel = hideBlocked.relationships || (hideBlocked.relationships = inspectedExport(5186, "default"));
        if (!rel) return false;
        try {
            if (typeof rel.isBlockedForMessage === "function" && rel.isBlockedForMessage(msg)) return true;
            const authorId = (msg.author && msg.author.id) || msg.authorId || msg.author_id;
            if (authorId && typeof rel.isBlocked === "function" && rel.isBlocked(authorId)) return true;
        } catch (err) { bcWarnOnce("hideBlocked.blocked", err); }
        return false;
    }
    function hideBlockedAuthorIgnored(msg) {
        if (!msg || typeof msg !== "object") return false;
        if (msg.ignored === true) return true;
        const rel = hideBlocked.relationships || (hideBlocked.relationships = inspectedExport(5186, "default"));
        if (!rel) return false;
        try {
            if (typeof rel.isIgnoredForMessage === "function" && rel.isIgnoredForMessage(msg)) return true;
            const authorId = (msg.author && msg.author.id) || msg.authorId || msg.author_id;
            if (authorId && typeof rel.isIgnored === "function" && rel.isIgnored(authorId)) return true;
            if (authorId && typeof rel.isUserIgnored === "function" && rel.isUserIgnored(authorId)) return true;
            if (authorId && typeof rel.getRelationshipType === "function" && rel.getRelationshipType(authorId) === 6) return true;
        } catch (err) {
            const now = Date.now();
            if (now - hideBlocked.lastErrAt > 15000) {
                hideBlocked.lastErrAt = now;
                dlog("W", "hideBlocked", "ignored check failed: " + dlogText(err));
            }
        }
        return false;
    }
    function hideBlockedReferencedMessage(msg) {
        if (!msg || typeof msg !== "object") return null;
        const direct = msg.referencedMessage || msg.referenced_message;
        if (direct && typeof direct === "object") return direct.message && typeof direct.message === "object" ? direct.message : direct;
        const ref = msg.messageReference || msg.message_reference;
        if (!ref || typeof ref !== "object") return null;
        const refId = ref.messageId || ref.message_id;
        const refChannelId = ref.channelId || ref.channel_id || msg.channel_id || msg.channelId;
        if (!refId) return null;
        const store = hideBlocked.references || (hideBlocked.references = inspectedExport(8439, "default"));
        if (store) {
            try {
                const entry = typeof store.getMessage === "function" && refChannelId ? store.getMessage(refChannelId, refId) :
                    typeof store.getMessageByReference === "function" ? store.getMessageByReference(ref) : null;
                if (entry && entry.message && typeof entry.message === "object") return entry.message;
            } catch (_) { void _; }
        }
        if (msgStore && typeof msgStore.getMessage === "function" && refChannelId) {
            try {
                const found = msgStore.getMessage(refChannelId, refId);
                if (found && typeof found === "object") return found;
            } catch (_) { void _; }
        }
        return null;
    }
    function hideBlockedShouldHide(msg) {
        if (!msg || typeof msg !== "object") return false;
        hideBlocked.checked++;
        if (settings.hideBlockedBlocked && hideBlockedAuthorBlocked(msg)) { hideBlocked.blockedHits++; return true; }
        if (settings.hideBlockedIgnored && hideBlockedAuthorIgnored(msg)) { hideBlocked.ignoredHits++; return true; }
        if (settings.hideBlockedReplies) {
            const replied = hideBlockedReferencedMessage(msg);
            if (replied) {
                if (hideBlockedAuthorBlocked(replied)) { hideBlocked.blockedHits++; return true; }
                if (hideBlockedAuthorIgnored(replied)) { hideBlocked.ignoredHits++; return true; }
            }
        }
        return false;
    }
    // Runs every time the chat list is built. The usual one-argument call skips the arguments object and apply
    // (Hermes HBC98: 43.0 -> 22.0 us per 100 calls with Hide blocked messages off, 1.96x).
    // Preserve Discord record prototypes (e.g. Message/User methods called by isNewMessageGroup / insertMessage).
    function cloneRecord(rec, patch) {
        if (!rec || typeof rec !== "object") return rec;
        try {
            const proto = Object.getPrototypeOf(rec);
            let out;
            if (typeof Object.getOwnPropertyDescriptors === "function") {
                out = Object.create(proto, Object.getOwnPropertyDescriptors(rec));
            } else {
                out = Object.create(proto);
                Object.assign(out, rec);
            }
            if (patch && typeof patch === "object") {
                const keys = Object.keys(patch);
                for (let i = 0; i < keys.length; i++) {
                    const k = keys[i];
                    Object.defineProperty(out, k, {value:patch[k], enumerable:true, configurable:true, writable:true});
                }
            }
            return out;
        } catch (e) {
            dlog("E", "chat.clone", "cloneRecord fallback: " + dlogText(e));
            return rec;
        }
    }
    function hideBlockedChannelStream(orig, self, args) { return hideBlockedChannelStream.call1(orig, self, args[0]); }
    hideBlockedChannelStream.call1 = (orig, self, params) => {
        if (!params || typeof params !== "object") return orig.call(self, params);
        const blockedActive = features.hideBlocked && enabled("hideBlocked") && (settings.hideBlockedBlocked || settings.hideBlockedIgnored || settings.hideBlockedReplies);
        const sysActive = features.hideSystemMessages && enabled("hideSystemMessages") && (settings.hideSystemMessagesJoin || settings.hideSystemMessagesBoost || settings.hideSystemMessagesPin || settings.hideSystemMessagesThread || settings.hideSystemMessagesPoll);
        const wordActive = features.wordFilter && enabled("wordFilter") && !!wordFilterTerms().length;
        const cleanActive = features.cleanUsernames && enabled("cleanUsernames");
        const nickMap = features.localNicknames && enabled("localNicknames") ? parseUserMapSetting(settings.localNicknamesMap) : null;
        const tzMap = features.userTimezones && enabled("userTimezones") ? parseUserMapSetting(settings.userTimezonesMap) : null;
        const ver = (blockedActive ? "b" + hideBlocked.version + ":" + (settings.hideBlockedBlocked ? 1 : 0) + (settings.hideBlockedIgnored ? 1 : 0) + (settings.hideBlockedReplies ? 1 : 0) : "") +
            "|s" + (sysActive ? (settings.hideSystemMessagesJoin ? 1 : 0) + "" + (settings.hideSystemMessagesBoost ? 1 : 0) + (settings.hideSystemMessagesPin ? 1 : 0) + (settings.hideSystemMessagesThread ? 1 : 0) + (settings.hideSystemMessagesPoll ? 1 : 0) : "") +
            "|w" + (wordActive ? settings.wordFilterMode + ":" + wordFilterTerms().length : "") +
            "|u" + (cleanActive ? (settings.cleanUsernamesTags ? 1 : 0) + "" + (settings.cleanUsernamesFlair ? 1 : 0) : "") +
            "|n" + (nickMap ? settings.localNicknamesMap : "") +
            "|z" + (tzMap ? settings.userTimezonesMap + ":" + (settings.userTimezones24h ? 1 : 0) : "") +
            "|c" + chatStreamVersion;
        const mgr = params.chatManager;
        let force = false;
        if (mgr && typeof mgr === "object") {
            if (mgr.__bettercordHideBlockedVer !== undefined && mgr.__bettercordHideBlockedVer !== ver) force = true;
            mgr.__bettercordHideBlockedVer = ver;
        }
        const messages = params.messages;
        if ((!blockedActive && !sysActive && !wordActive && !cleanActive && !nickMap && !tzMap) || !messages || typeof messages.forEach !== "function") {
            if (!force) return orig.call(self, params);
            return orig.call(self, cloneRecord(params, {forceRender:true}));
        }
        const wrapped = Object.create(messages);
        wrapped.forEach = function (fn, thisArg) {
            let hitWord = false, hitClean = false, hitNick = false, hitTz = false;
            const res = messages.forEach(function (msg, index, collection) {
                if (blockedActive && hideBlockedShouldHide(msg)) return;
                if (sysActive && hideSystemMessageShouldDropMsg(msg)) return;
                if (wordActive && msg && typeof msg.content === "string" && msg.content.length && wordFilterMatch(msg.content)) {
                    wordFilterState.count++;
                    hitWord = true;
                    if (settings.wordFilterMode === "hide") return;
                    msg = cloneRecord(msg, {content:"||" + msg.content + "||"});
                }
                if (msg && msg.author && (cleanActive || nickMap || tzMap)) {
                    const uid = msg.author.id;
                    let a = msg.author, changed = false;
                    if (cleanActive && settings.cleanUsernamesTags && (a.clan || a.primaryGuild)) {
                        a = cloneRecord(a, {clan:null, primaryGuild:null}); changed = true; hitClean = true;
                    }
                    if (cleanActive && settings.cleanUsernamesFlair && a.collectibles && a.collectibles.nameplate) {
                        a = cloneRecord(a, {collectibles: cloneRecord(a.collectibles, {nameplate:null})}); changed = true; hitClean = true;
                    }
                    if (nickMap && uid && nickMap[uid]) {
                        a = cloneRecord(a, {globalName:nickMap[uid], username:nickMap[uid]}); changed = true; hitNick = true;
                    }
                    if (tzMap && uid && tzMap[uid]) {
                        const tzStr = formatUserTimezone(tzMap[uid]);
                        if (tzStr) {
                            const base = a.globalName || a.username || "";
                            a = cloneRecord(a, {globalName:base + " \u00b7 " + tzStr}); changed = true; hitTz = true;
                        }
                    }
                    if (changed) msg = cloneRecord(msg, {author:a});
                }
                fn.call(thisArg, msg, index, collection);
            });
            if (hitWord) patchHit("wordFilter");
            if (hitClean) patchHit("cleanUsernames");
            if (hitNick) patchHit("localNicknames");
            if (hitTz) patchHit("userTimezones");
            return res;
        };
        return orig.call(self, cloneRecord(params, {messages:wrapped, forceRender:force || params.forceRender}));
    };
    // Close their DM (based on RemoveBlockedUsers): when you block someone, RelationshipStore gets RELATIONSHIP_ADD (or _UPDATE
    // for a friend) with type 2. Bettercord then closes your DM with them through Discord's own closePrivateChannel (7290), the
    // same as Close DM in its menu: the chat leaves the Messages list and nothing is deleted. Open on that chat, you're
    // taken back to Friends first.
    function hideBlockedInit(d) {
        if (hideBlocked.dispatcher || !d || typeof d.subscribe !== "function") return;
        hideBlocked.dispatcher = d;
        const onBlock = event => {
            const rel = event && event.relationship;
            if (!rel || rel.type !== 2 || typeof rel.id !== "string" || !enabled("hideBlocked") || !settings.hideBlockedCloseDms) return;
            later(() => hideBlockedCloseDm(rel.id), 0);
        };
        d.subscribe("RELATIONSHIP_ADD", onBlock);
        d.subscribe("RELATIONSHIP_UPDATE", onBlock);
    }
    function hideBlockedCloseDm(userId) {
        try {
            const store = channelStore || inspectedExport(5093, "default");
            const channelId = store && typeof store.getDMFromUserId === "function" ? store.getDMFromUserId(userId) : null;
            const actions = channelId && inspectedExport(8017, "default");
            if (!actions || typeof actions.closePrivateChannel !== "function") return;
            const selected = inspectedExport(5147, "default");
            const open = !!(selected && typeof selected.getChannelId === "function" && selected.getChannelId() === channelId);
            const done = actions.closePrivateChannel(channelId, open, false);
            if (done && typeof done.catch === "function") done.catch(() => {});
        } catch (_) { void _; }
    }
    function hideBlockedChanged() {
        hideBlocked.version++;
        if (!msgStore) msgStore = inspectedExport(6168, "default");
        try { if (msgStore && typeof msgStore.emitChange === "function") msgStore.emitChange(); } catch (_) { void _; }
    }
    const HIDE_BLOCKED_DARK = {row:{flexDirection:"row", alignItems:"center", gap:12, marginHorizontal:12, marginVertical:4, paddingHorizontal:12, paddingVertical:10,
        borderRadius:12, backgroundColor:"#2b2d31", borderWidth:1, borderColor:"#ffffff14"},
        badge:{width:28, height:28, borderRadius:14, alignItems:"center", justifyContent:"center", backgroundColor:"#4e50584d"},
        pill:{paddingHorizontal:10, paddingVertical:5, borderRadius:12, backgroundColor:"#4e505866"},
        spine:{width:28, height:10, marginLeft:19, marginRight:4, marginTop:8, borderLeftWidth:2, borderTopWidth:2, borderTopLeftRadius:6, borderColor:"#4e5058"}};
    function HideBlockedPreview(props) {
        useSettings("hideBlocked");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = !!props.on;
        const b = useThemed("hideBlockedPreview", c => ({
            row:cloneRecord(HIDE_BLOCKED_DARK.row, {backgroundColor:c.BACKGROUND_MOD_SUBTLE || c.CARD_BACKGROUND_DEFAULT, borderColor:c.BORDER_SUBTLE}),
            badge:cloneRecord(HIDE_BLOCKED_DARK.badge, {backgroundColor:c.BACKGROUND_MOD_NORMAL || c.BACKGROUND_BASE_LOW}),
            pill:cloneRecord(HIDE_BLOCKED_DARK.pill, {backgroundColor:c.CONTROL_SECONDARY_BACKGROUND_DEFAULT || c.BACKGROUND_MOD_STRONG}),
            spine:cloneRecord(HIDE_BLOCKED_DARK.spine, {borderColor:c.INTERACTIVE_MUTED || c.BORDER_STRONG})}), HIDE_BLOCKED_DARK);
        const hideB = on && settings.hideBlockedBlocked, hideI = on && settings.hideBlockedIgnored, hideR = on && settings.hideBlockedReplies;
        const Shield = bcIcon(10895, "ShieldIcon"), EyeSlash = bcIcon(6984, "EyeSlashIcon");
        const collapsedRow = (key, Icon, label) => popIn(key, el(RN.View, {key, style:b.row},
            el(RN.View, {style:b.badge}, el(Icon, {size:"xs", color:s.muted.color})),
            el(RN.Text, {style:[s.muted, {flex:1, fontSize:13, fontWeight:"600"}], numberOfLines:1}, label),
            el(RN.View, {style:b.pill}, el(RN.Text, {style:[s.text, {fontSize:12, fontWeight:"600"}]}, tr("Show")))));
        const replyRow = popIn("reply", el(RN.View, {key:"reply", style:{paddingHorizontal:12, paddingVertical:6}},
            el(RN.View, {style:{flexDirection:"row", alignItems:"center", marginBottom:4}},
                el(RN.View, {style:b.spine}),
                el(RN.View, {style:{width:16, height:16, borderRadius:8, backgroundColor:"#80848e", alignItems:"center", justifyContent:"center", marginRight:4}},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, "M")),
                el(RN.Text, {style:[s.muted, {fontWeight:"600", marginRight:4}], numberOfLines:1}, "Max"),
                el(RN.Text, {style:[s.muted, {flex:1, fontStyle:"italic"}], numberOfLines:1}, tr("Blocked message"))),
            el(RN.View, {style:{flexDirection:"row", gap:12}},
                el(RN.View, {style:{width:40, height:40, borderRadius:20, backgroundColor:"#eb459e", alignItems:"center", justifyContent:"center"}},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:16, fontWeight:"700"}}, "S")),
                el(RN.View, {style:{flex:1}},
                    el(RN.View, {style:{flexDirection:"row", alignItems:"baseline", marginBottom:2}},
                        el(RN.Text, {style:s.name, numberOfLines:1}, "Sam"),
                        el(RN.Text, {style:[s.muted, {marginLeft:8}]}, tr("Today at 4:03 PM"))),
                    el(RN.Text, {style:s.text}, tr("Wait, what did they say?"))))));
        const rows = [
            previewMessage(s, "alex", "Alex", "#3ba55c", tr("Today at 4:01 PM"), el(RN.Text, {style:s.text}, tr("Are we still playing tonight?"))),
            hideB ? null : collapsedRow("blocked", Shield, pl(2, "{n} blocked message", "{n} blocked messages")),
            hideR ? null : replyRow,
            hideI ? null : collapsedRow("ignored", EyeSlash, pl(1, "{n} ignored message", "{n} ignored messages")),
            previewMessage(s, "jordan", "Jordan", "#5865f2", tr("Today at 4:05 PM"), el(RN.Text, {style:s.text}, tr("Count me in!")))
        ];
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Blocked and ignored messages preview", [el(RN.View, {key:"chat"}, rows)],
                {header:previewHeader(k, {title:"general"}),
                 footer:previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#general"})})}));
    }
    function HideBlockedSettings() {
        useSettings("hideBlocked");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("hideBlocked"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(10895, "ShieldIcon");
        const hasAny = !!(settings.hideBlockedBlocked || settings.hideBlockedIgnored || settings.hideBlockedReplies || settings.hideBlockedCloseDms);
        const groups = [
            !on ? offCard("status", Icon, "hideBlocked") : !hasAny ? statusCard("status", "Turn on at least one option below.",
                {title:tr("Nothing hidden"), IconComponent:Icon}) : null,
            el(HideBlockedPreview, {key:"preview", on}),
            el(Group, {key:"what", title:tr("Hide in chat")},
                switchRow(Switch, "hideBlockedBlocked", "Blocked messages", "Hides the \"blocked messages\" row and the messages inside it.", rowIcon(5965, "UserMinusIcon")),
                switchRow(Switch, "hideBlockedIgnored", "Ignored messages", "Hides the \"ignored messages\" row from people you've ignored.", rowIcon(6984, "EyeSlashIcon")),
                switchRow(Switch, "hideBlockedReplies", "Replies to them", "Also hides messages that reply to someone you've blocked or ignored.", rowIcon(12134, "ArrowAngleLeftUpIcon"))),
            el(Group, {key:"block", title:tr("When you block someone")},
                switchRow(Switch, "hideBlockedCloseDms", "Close their DM", "Your DM with them leaves the Messages list. No messages are deleted.", rowIcon(6796, "ChatIcon"))),
            footnote("note", "Changes show in chat right away, with no restart.")
        ];
        return settingsBody(ui, groups);
    }
    // Staff tags: Discord's own chat tag (the BOT chip) on server owners, admins, managers and moderators.
    // Row by row, on the way to the native message: nothing is stored on the message and nothing is sent.
    // Who counts is worked out from the roles you can see: the server's owner, then the Administrator permission,
    // then the manage permissions, then the moderation ones. The highest one a person has is the one that shows.
    const STAFF_TAG_KINDS = ["owner", "admin", "manager", "mod"];
    const STAFF_TAG_COLORS = {owner:"#d9951a", admin:"#e5393d", manager:"#5865f2", mod:"#1e9a52"};
    const staffTag = {guilds:null, members:null, roles:null, cache:new Map(), masks:null, errAt:new Map()};
    function staffTagLogErr(key, err) {
        try {
            const now = Date.now(), prev = staffTag.errAt.get(key) || 0;
            if (now - prev < 30000) return;
            staffTag.errAt.set(key, now);
            if (staffTag.errAt.size > 20) staffTag.errAt.clear();
            dlog("E", "staffTag", key + ": " + dlogText(err));
        } catch (_) { void _; }
    }
    function staffTagLabel(kind) {
        return kind === "owner" ? tr("Owner") : kind === "admin" ? tr("Admin") : kind === "manager" ? tr("Manager") : tr("Mod");
    }
    function staffTagText(kind) {
        return kind === "owner" && settings.staffTagCrown ? "\ud83d\udc51 " + staffTagLabel(kind) : staffTagLabel(kind);
    }
    function staffTagBits(value) {
        if (value == null) return null;
        try { return typeof value === "bigint" ? value : BigInt(value); } catch (_) { return null; }
    }
    function staffTagKind(guildId, authorId) {
        const key = guildId + ":" + authorId, now = Date.now(), hit = staffTag.cache.get(key);
        // A role or permission can change at any time, so what was found is only kept for half a minute.
        if (hit && now - hit.at < 30000) return hit.kind;
        let kind = null;
        try {
            const guilds = staffTag.guilds || (staffTag.guilds = inspectedExport(5115, "default"));
            const members = staffTag.members || (staffTag.members = inspectedExport(5156, "default"));
            const roles = staffTag.roles || (staffTag.roles = inspectedExport(5150, "default"));
            const guild = guilds && typeof guilds.getGuild === "function" ? guilds.getGuild(guildId) : null;
            if (guild && String(guild.ownerId) === String(authorId)) kind = "owner";
            else if (guild && members && roles && typeof members.getMember === "function" && typeof roles.getRole === "function") {
                const member = members.getMember(guildId, authorId);
                const masks = staffTag.masks || (staffTag.masks = {admin:BigInt(8), manager:BigInt(16) | BigInt(32) | BigInt(268435456),
                    mod:BigInt(2) | BigInt(4) | BigInt(8192) | BigInt(1099511627776), none:BigInt(0)});
                let bits = masks.none;
                const list = member && member.roles;
                if (list && typeof list.length === "number" && list.length) for (let i = 0; i < list.length; i++) {
                    const role = roles.getRole(guildId, list[i]);
                    const value = role && typeof role === "object" ? staffTagBits(role.permissions) : null;
                    if (value != null) bits |= value;
                }
                if ((bits & masks.admin) !== masks.none) kind = "admin";
                else if ((bits & masks.manager) !== masks.none) kind = "manager";
                else if ((bits & masks.mod) !== masks.none) kind = "mod";
            }
        } catch (e) { staffTagLogErr("kind", e); kind = null; }
        if (staffTag.cache.size > 2000) staffTag.cache.clear();
        staffTag.cache.set(key, {kind, at:now});
        return kind;
    }
    // Called for every chat row, so a message with nothing to tag comes back untouched, not copied.
    function staffTagMessage(message, source) {
        if (!message || !message.guildId || !message.authorId || message.tagText != null || source && source.webhookId) return message;
        if (typeof highlightProcess !== "function") return message;
        const kind = staffTagKind(message.guildId, message.authorId);
        if (!kind || !settings["staffTag" + kind.charAt(0).toUpperCase() + kind.slice(1)]) return message;
        const color = STAFF_TAG_COLORS[kind], text = highlightProcess(color), tint = highlightProcess(color + "33");
        if (text == null || tint == null) return message;
        const label = staffTagText(kind);
        return cloneRecord(message, {
            tagText: label,
            tagAccessibilityLabel: label,
            tagType: "staff",
            tagVerified: false,
            tagTextColor: text,
            tagBackgroundColor: tint
        });
    }
    // Switched on or off, or an option changed: redraw the chat that's open, the way Message highlights does.
    function staffTagChanged() {
        staffTag.cache.clear();
        const selected = inspectedExport(5147, "default"), store = msgStore || (msgStore = inspectedExport(6168, "default"));
        const channelId = selected && typeof selected.getChannelId === "function" ? selected.getChannelId() : null;
        if (!channelId || !store || typeof store.getMessages !== "function") return;
        let messages = null;
        try { messages = store.getMessages(channelId); } catch (_) { void _; }
        const ids = [];
        try {
            const arr = messages && Array.isArray(messages._array) ? messages._array : null;
            if (arr) for (let i = 0; i < arr.length; i++) { if (arr[i] && arr[i].id) ids.push(String(arr[i].id)); }
        } catch (_) { void _; }
        try {
            if (typeof bulkDeleteRedrawIds === "function") bulkDeleteRedrawIds(channelId, ids);
        } catch (e) { staffTagLogErr("changed", e); }
    }
    function StaffTagPreview(props) {
        useSettings("staffTag");
        const s = useChatPreviewStyles(), k = usePreviewChrome(), on = !!props.on;
        const sample = [["owner", "Alex", "#3ba55c", tr("Today at 4:01 PM"), tr("Are we still playing tonight?")], ["admin", "Sam", "#eb459e", tr("Today at 4:02 PM"), tr("Yes, see you there!")],
            ["manager", "Jordan", "#5865f2", tr("Today at 4:03 PM"), tr("Count me in!")], ["mod", "Riley", "#faa61a", tr("Today at 4:04 PM"), tr("I'm in!")],
            [null, "Max", "#80848e", tr("Today at 4:05 PM"), tr("Great, it starts at 6 AM!")]];
        const rows = sample.map(([kind, who, color, time, text]) => {
            const shown = on && kind && settings["staffTag" + kind.charAt(0).toUpperCase() + kind.slice(1)];
            const chip = shown ? popIn("tag:" + kind + ":" + staffTagText(kind), el(RN.View, {style:{paddingHorizontal:5, paddingVertical:1, borderRadius:4, marginTop:1,
                backgroundColor:STAFF_TAG_COLORS[kind] + "33"}}, el(RN.Text, {style:{color:STAFF_TAG_COLORS[kind], fontSize:12, fontWeight:"700"}, numberOfLines:1}, staffTagText(kind)))) : null;
            return previewMessage(s, kind || "none", who, color, time, el(RN.Text, {style:s.text}, text), {badges:chip});
        });
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Owner and mod labels preview", [el(RN.View, {key:"chat"}, rows)],
                {header:previewHeader(k, {title:"general"}),
                 footer:previewInput(k, s, {placeholder:tr("Message {channel}", {channel:"#general"})})}));
    }
    function StaffTagSettings() {
        useSettings("staffTag");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("staffTag"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(10656, "CrownIcon");
        const hasAny = !!(settings.staffTagOwner || settings.staffTagAdmin || settings.staffTagManager || settings.staffTagMod);
        const groups = [
            !on ? offCard("status", Icon, "staffTag") : !hasAny ? statusCard("status", "Turn on at least one option below.",
                {title:tr("Nobody is tagged"), IconComponent:Icon}) : null,
            el(StaffTagPreview, {key:"preview", on}),
            el(Group, {key:"who", title:tr("Who gets a tag")},
                switchRow(Switch, "staffTagOwner", "Owners", "Whoever owns the server.", rowIcon(10656, "CrownIcon")),
                // The crown belongs to the Owner tag, so it sits right under it, only while owners are tagged, and its
                // subtitle shows the tag as chat draws it (already translated, so switchRow's tr() leaves it as is).
                settings.staffTagOwner ? switchRow(Switch, "staffTagCrown", "Crown for owners",
                    tr("Shows the tag as {tag}.", {tag:"\ud83d\udc51 " + staffTagLabel("owner")}), rowIcon(10656, "CrownIcon")) : null,
                switchRow(Switch, "staffTagAdmin", "Admins", "Anyone with the Administrator permission.", rowIcon(10895, "ShieldIcon")),
                switchRow(Switch, "staffTagManager", "Managers", "Anyone who can manage the server, its roles or its channels.", rowIcon(17764, "WrenchIcon")),
                switchRow(Switch, "staffTagMod", "Moderators", "Anyone who can kick, ban, time out or delete messages.", rowIcon(9235, "ShieldUserIcon"))),
            footnote("note", "Tags come from the roles you can see, and each person only gets their highest one. Bots keep their own tags.")
        ];
        return settingsBody(ui, groups);
    }
    // Removed connection alerts (#108, based on RemovedConnectionAlerts by iyu46): a banner when a friend removes you or a
    // server drops you. Discord says nothing when it happens, so Bettercord keeps the list of friends and servers it saw, tells a
    // real removal (RELATIONSHIP_REMOVE, GUILD_DELETE) from one you did yourself (the action creators mark the id for 30 s),
    // and on every new connection looks for anything that went missing while Discord was closed or offline.
    const REMOVED_EVENTS = ["CONNECTION_OPEN", "RELATIONSHIP_ADD", "RELATIONSHIP_UPDATE", "RELATIONSHIP_REMOVE", "GUILD_CREATE", "GUILD_UPDATE", "GUILD_DELETE", "LOGOUT"];
    const REMOVED_KEEP = 20, REMOVED_MAX_FRIENDS = 2000, REMOVED_MAX_GUILDS = 600, REMOVED_BATCH = 3, REMOVED_MINE_MS = 30000, REMOVED_COOLDOWN_MS = 10000;
    const removed = {dispatcher:null, subscribed:false, friends:new Map(), guilds:new Map(), saved:null, history:[], mine:new Map(), cooldowns:new Map(),
        user:null, shown:0, refreshQueued:false, checkQueued:false, rels:null, guildStore:null};
    function removedRels() { return removed.rels || (removed.rels = inspectedExport(5186, "default")); }
    function removedGuildStore() { return removed.guildStore || (removed.guildStore = inspectedExport(5115, "default")); }
    function removedMyId() { const me = currentUser(); return me && typeof me.id === "string" ? me.id : null; }
    function removedUserName(id) {
        const rels = removedRels();
        try { const nick = rels && typeof rels.getNickname === "function" && rels.getNickname(id); if (typeof nick === "string" && nick.trim()) return nick.trim().slice(0, 40); } catch (_) { void _; }
        let user = null;
        try { user = userStore && userStore.getUser(id); } catch (_) { void _; }
        const name = user && (user.globalName || user.global_name || user.username);
        return typeof name === "string" ? name.trim().slice(0, 40) : "";
    }
    // Every friend Discord has loaded, as id -> name. null when the store isn't there to ask.
    function removedLiveFriends() {
        const rels = removedRels(), out = new Map();
        try {
            const ids = rels && typeof rels.getFriendIDs === "function" ? rels.getFriendIDs() : null;
            if (!Array.isArray(ids)) return null;
            for (let i = 0; i < ids.length && out.size < REMOVED_MAX_FRIENDS; i++) {
                const id = ids[i];
                if (typeof id !== "string" || !/^\d{17,20}$/.test(id)) continue;
                out.set(id, removed.friends.get(id) || removedUserName(id));
            }
        } catch (_) { return null; }
        return out;
    }
    function removedLurking(id) {
        const store = inspectedExport(5177, "default");
        try { return !!(store && typeof store.isLurking === "function" && store.isLurking(id)); } catch (_) { return false; }
    }
    function removedUnavailable(id) {
        const store = inspectedExport(6099, "default");
        try { return !!(store && typeof store.isUnavailable === "function" && store.isUnavailable(id)); } catch (_) { return false; }
    }
    // Every server you belong to, as id -> name. Servers you're only previewing (lurking) don't count.
    function removedLiveGuilds() {
        const store = removedGuildStore(), out = new Map();
        try {
            let ids = store && typeof store.getGuildIds === "function" ? store.getGuildIds() : null;
            if (!Array.isArray(ids) && store && typeof store.getGuilds === "function") ids = Object.keys(store.getGuilds() || {});
            if (!Array.isArray(ids)) return null;
            for (let i = 0; i < ids.length && out.size < REMOVED_MAX_GUILDS; i++) {
                const id = ids[i];
                if (typeof id !== "string" || removedLurking(id)) continue;
                const guild = store.getGuild(id);
                if (guild && typeof guild.name === "string") out.set(id, guild.name.slice(0, 60));
            }
        } catch (_) { return null; }
        return out;
    }
    function removedMarkMine(id) {
        if (id == null) return;
        if (removed.mine.size >= 50) removed.mine.delete(removed.mine.keys().next().value);
        removed.mine.set(String(id), Date.now());
    }
    function removedMine(id) {
        const at = removed.mine.get(id);
        if (at === undefined) return false;
        removed.mine.delete(id);
        return Date.now() - at < REMOVED_MINE_MS;
    }
    function removedAllowed(id) {
        const now = Date.now(), prev = removed.cooldowns.get(id) || 0;
        if (now - prev < REMOVED_COOLDOWN_MS) return false;
        if (removed.cooldowns.size >= 200) removed.cooldowns.delete(removed.cooldowns.keys().next().value);
        removed.cooldowns.set(id, now);
        return true;
    }
    // One line for the banner, the notification and the Recent list. entry: {k:"friend"|"guild"|"batch", n:name, c:count, t:time}
    function removedLabel(entry) {
        if (entry.k === "batch") return pl(entry.c || 0, "{n} connection was removed while Discord was closed.", "{n} connections were removed while Discord was closed.");
        if (entry.k === "guild") return tr("You're no longer in {server}", {server:entry.n || tr("Someone")});
        return tr("{name} is no longer your friend", {name:entry.n || tr("Someone")});
    }
    function removedAgo(ms) {
        const diff = Math.max(0, Date.now() - ms), minute = 60000, hour = 60 * minute, day = 24 * hour;
        if (diff < minute) return tr("just now");
        return tr("{time} ago", {time:diff < hour ? pl(Math.floor(diff / minute), "{n} minute", "{n} minutes") :
            diff < day ? pl(Math.floor(diff / hour), "{n} hour", "{n} hours") : pl(Math.floor(diff / day), "{n} day", "{n} days")});
    }
    function removedPushing() {
        return !!(enabled("removedAlerts") && settings.removedAlertsPush && (settings.removedAlertsFriends || settings.removedAlertsServers));
    }
    function removedPushSend(text) {
        if (!settings.removedAlertsPush || isAppActive()) return;
        bettercordPush(tr("Connection removed"), text);
    }
    function removedShow(entry) {
        removed.shown++;
        entry.t = Date.now();
        removed.history.unshift(entry);
        if (removed.history.length > REMOVED_KEEP) removed.history.length = REMOVED_KEEP;
        const text = removedLabel(entry);
        try { showToast(reviewUI(), "bettercord-removed:" + removed.shown, text, bcIcon(5965, "UserMinusIcon")); } catch (_) { void _; }
        removedPushSend(text);
        save();
        notify("removedAlerts");
    }
    // Keeps what Discord has loaded for the next comparison. Only ever adds: removals come from events and removedCheck.
    function removedRefresh() {
        removed.refreshQueued = false;
        if (!enabled("removedAlerts")) return;
        const friends = removedLiveFriends(), guilds = removedLiveGuilds();
        let changed = false;
        if (friends) friends.forEach((name, id) => { if (removed.friends.get(id) !== name) { removed.friends.set(id, name); changed = true; } });
        if (guilds) guilds.forEach((name, id) => { if (removed.guilds.get(id) !== name) { removed.guilds.set(id, name); changed = true; } });
        const me = removedMyId();
        if (me && removed.user !== me) { removed.user = me; changed = true; }
        if (changed) { save(); notify("removedAlerts"); }
    }
    function removedRefreshSoon() {
        if (removed.refreshQueued) return;
        removed.refreshQueued = true;
        later(removedRefresh, 1500);
    }
    // Friends and servers that are in the remembered lists but not in what Discord has now. Runs a few seconds after
    // each new connection, once Discord has filled its stores. A list that looks empty or mostly gone is a loading
    // hiccup or an outage, not a removal, so it's left alone.
    function removedCheck() {
        removed.checkQueued = false;
        if (!enabled("removedAlerts") || status.storage === "loading" || status.storage === "waiting") return;
        const me = removedMyId();
        if (!me) return;
        if (removed.user && removed.user !== me) { removedReset(); removed.user = me; }
        if (removed.saved && removed.saved.user === me) {
            removed.saved.friends.forEach((name, id) => { if (!removed.friends.has(id)) removed.friends.set(id, name); });
            removed.saved.guilds.forEach((name, id) => { if (!removed.guilds.has(id)) removed.guilds.set(id, name); });
        }
        removed.saved = null;
        removed.user = me;
        const friends = removedLiveFriends(), guilds = removedLiveGuilds(), gone = [];
        if (friends && !(friends.size === 0 && removed.friends.size >= 3)) {
            removed.friends.forEach((name, id) => { if (!friends.has(id)) gone.push({k:"friend", n:name, id}); });
            gone.forEach(entry => removed.friends.delete(entry.id));
        }
        if (guilds && guilds.size > 0) {
            const missing = [];
            removed.guilds.forEach((name, id) => { if (!guilds.has(id) && !removedUnavailable(id)) missing.push({k:"guild", n:name, id}); });
            if (!(removed.guilds.size >= 6 && missing.length > removed.guilds.size / 2)) {
                missing.forEach(entry => { removed.guilds.delete(entry.id); gone.push(entry); });
            }
        }
        removedRefresh();
        if (!settings.removedAlertsClosed) return;
        const wanted = gone.filter(entry => entry.k === "friend" ? settings.removedAlertsFriends : settings.removedAlertsServers);
        if (!wanted.length) return;
        if (wanted.length > REMOVED_BATCH) removedShow({k:"batch", c:wanted.length});
        else wanted.forEach(entry => removedShow({k:entry.k, n:entry.n}));
    }
    function removedCheckSoon() {
        if (removed.checkQueued) return;
        removed.checkQueued = true;
        later(removedCheck, 4000);
    }
    function removedFriendGone(id, name) {
        const known = removed.friends.get(id);
        removed.friends.delete(id);
        save();
        if (removedMine(id) || !settings.removedAlertsFriends || !removedAllowed("f:" + id)) return;
        removedShow({k:"friend", n:known || name || removedUserName(id)});
    }
    function removedGuildGone(id) {
        const name = removed.guilds.get(id);
        if (name === undefined) return;
        removed.guilds.delete(id);
        save();
        if (removedMine(id) || !settings.removedAlertsServers || !removedAllowed("g:" + id)) return;
        removedShow({k:"guild", n:name});
    }
    function removedReset() {
        removed.friends.clear(); removed.guilds.clear(); removed.mine.clear(); removed.cooldowns.clear(); removed.history.length = 0; removed.saved = null; removed.user = null;
    }
    function removedEvent(event) {
        if (!event || typeof event.type !== "string") return;
        switch (event.type) {
        case "CONNECTION_OPEN": removedRefreshSoon(); removedCheckSoon(); return;
        case "RELATIONSHIP_REMOVE": {
            const rel = event.relationship;
            if (rel && rel.type === 1 && typeof rel.id === "string") removedFriendGone(rel.id);
            return;
        }
        case "RELATIONSHIP_ADD":
        case "RELATIONSHIP_UPDATE": {
            const rel = event.relationship;
            // A friend who blocks you, or turns into something else, is gone from the list too.
            if (rel && typeof rel.id === "string" && rel.type !== 1 && removed.friends.has(rel.id)) removedFriendGone(rel.id);
            else removedRefreshSoon();
            return;
        }
        case "GUILD_CREATE":
        case "GUILD_UPDATE": {
            const guild = event.guild;
            if (guild && typeof guild.id === "string" && typeof guild.name === "string" && !guild.unavailable && removed.guilds.size < REMOVED_MAX_GUILDS &&
                (removed.guilds.has(guild.id) || !removedLurking(guild.id))) removed.guilds.set(guild.id, guild.name.slice(0, 60));
            removedRefreshSoon();
            return;
        }
        case "GUILD_DELETE": {
            const guild = event.guild;
            // A server outage arrives the same way, marked unavailable. It's not a removal.
            if (guild && typeof guild.id === "string" && !guild.unavailable) removedGuildGone(guild.id);
            return;
        }
        case "LOGOUT": removedReset(); notify("removedAlerts"); return;
        }
    }
    function removedSync() {
        const d = removed.dispatcher;
        if (!d || typeof d.subscribe !== "function") return;
        const active = enabled("removedAlerts");
        if (active && !removed.subscribed) {
            removed.subscribed = true;
            REMOVED_EVENTS.forEach(type => d.subscribe(type, removedEvent));
            removedRefreshSoon(); removedCheckSoon();
        } else if (!active && removed.subscribed) {
            removed.subscribed = false;
            if (typeof d.unsubscribe === "function") REMOVED_EVENTS.forEach(type => d.unsubscribe(type, removedEvent));
            removed.friends.clear(); removed.guilds.clear(); removed.mine.clear(); removed.cooldowns.clear();
        }
    }
    function removedInit(d) {
        if (removed.dispatcher || !d || typeof d.subscribe !== "function") return;
        removed.dispatcher = d;
        removedSync();
    }
    function removedTurnedOn() {
        removed.saved = null;
        later(() => { removedRefresh(); removedCheckSoon(); }, 0);
    }
    function removedSeenData() {
        if (!removed.user || !removed.friends.size && !removed.guilds.size && !removed.history.length) return null;
        const friends = {}, guilds = {};
        removed.friends.forEach((name, id) => { friends[id] = name; });
        removed.guilds.forEach((name, id) => { guilds[id] = name; });
        return {user:removed.user, friends, guilds, history:removed.history.map(entry => ({k:entry.k, n:entry.n || "", c:entry.c || 0, t:entry.t}))};
    }
    // Validates what was saved: ids, short names and the recent list, nothing else.
    function removedLoad(seen) {
        if (!seen || typeof seen !== "object" || typeof seen.user !== "string" || !/^\d{17,20}$/.test(seen.user)) return;
        const read = (source, max) => {
            const out = new Map();
            if (source && typeof source === "object" && !Array.isArray(source)) {
                const ids = Object.keys(source);
                for (let i = 0; i < ids.length && out.size < max; i++) if (/^\d{17,20}$/.test(ids[i]) && typeof source[ids[i]] === "string") out.set(ids[i], source[ids[i]].slice(0, 60));
            }
            return out;
        };
        removed.saved = {user:seen.user, friends:read(seen.friends, REMOVED_MAX_FRIENDS), guilds:read(seen.guilds, REMOVED_MAX_GUILDS)};
        removed.user = seen.user;
        removed.history = (Array.isArray(seen.history) ? seen.history : []).filter(entry => entry && (entry.k === "friend" || entry.k === "guild" || entry.k === "batch") &&
            typeof entry.t === "number" && isFinite(entry.t)).slice(0, REMOVED_KEEP).map(entry => ({k:entry.k, n:typeof entry.n === "string" ? entry.n.slice(0, 60) : "",
            c:typeof entry.c === "number" && isFinite(entry.c) ? Math.max(0, Math.min(9999, Math.floor(entry.c))) : 0, t:entry.t}));
    }
    // Anything you do yourself (unfriend, block, leave, delete) is marked first, so its event isn't taken for a removal.
    function hookRemovedMine(exports, keys) {
        const target = exports && exports.default;
        if (!target) return exports;
        let patched = target;
        keys.forEach(key => { patched = hookExport(patched, key, (orig, self, args) => { removedMarkMine(args[0]); return orig.apply(self, args); }); });
        return patched === target ? exports : replaceValue(exports, "default", patched);
    }
    const REMOVED_RED = "#f23f43";
    function removedBanner(s, key, text, on) {
        const Icon = bcIcon(5965, "UserMinusIcon");
        const body = el(RN.View, {style:{flexDirection:"row", gap:12, alignItems:"center", marginHorizontal:12, marginVertical:6, padding:12, borderRadius:12,
            backgroundColor:REMOVED_RED + "1f", borderWidth:1, borderColor:REMOVED_RED + "47", opacity:on ? 1 : 0.45}},
            el(RN.View, {style:{width:36, height:36, borderRadius:18, alignItems:"center", justifyContent:"center", backgroundColor:REMOVED_RED + "33"}},
                el(Icon, {size:"md", color:REMOVED_RED})),
            el(RN.View, {style:{flex:1, gap:2}},
                el(RN.Text, {style:[s.name, {fontSize:14}], numberOfLines:2}, text),
                el(RN.Text, {style:s.muted}, tr("just now"))));
        return on ? popIn(key + ":" + text, body) : body;
    }
    function RemovedAlertsPreview(props) {
        useSettings("removedAlerts");
        const s = useChatPreviewStyles(), on = !!props.on;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "preview", "Removal alerts preview", [
                removedBanner(s, "friend", removedLabel({k:"friend", n:"Alex"}), on && settings.removedAlertsFriends),
                removedBanner(s, "guild", removedLabel({k:"guild", n:"Pixel Garden"}), on && settings.removedAlertsServers)]));
    }
    function RemovedAlertsSettings() {
        useSettings("removedAlerts");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("removedAlerts"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, Row = ui.TableRow;
        const Icon = bcIcon(5965, "UserMinusIcon");
        const watching = !!(settings.removedAlertsFriends || settings.removedAlertsServers || settings.removedAlertsClosed);
        const groups = [
            !on ? offCard("status", Icon, "removedAlerts") : el(BettercordStatusCard, {key:"status", IconComponent:Icon, accent:true,
                title:watching ? tr("Watching for removals") : tr("Nothing is watched"),
                body:!watching ? tr("Turn on at least one option below.") : !removed.friends.size && !removed.guilds.size ? tr("Starts once Discord has loaded your friends and servers.") :
                    tr("Remembers {friends} and {servers} on this phone, so it can tell when one is gone.",
                    {friends:pl(removed.friends.size, "{n} friend", "{n} friends"), servers:pl(removed.guilds.size, "{n} server", "{n} servers")})}),
            el(RemovedAlertsPreview, {key:"preview", on}),
            el(Group, {key:"when", title:tr("Alert me when")},
                switchRow(Switch, "removedAlertsFriends", "A friend removes you", "They unfriend you.", rowIcon(5965, "UserMinusIcon")),
                switchRow(Switch, "removedAlertsServers", "A server removes you", "You're kicked or banned, or the server is deleted. Never when you leave yourself.", rowIcon(10799, "ServerIcon")),
                switchRow(Switch, "removedAlertsClosed", "Catch up when Discord opens", "Also tells you about removals that happened while Discord was closed or offline.", rowIcon(5980, "ClockIcon"))),
            el(Group, {key:"push", title:tr("Outside Discord")},
                switchRow(Switch, "removedAlertsPush", "Phone notifications", "Get these even while Discord is closed. Keeps Discord connected in the background, which uses more battery.", rowIcon(7341, "MobilePhoneIcon")),
                settings.removedAlertsPush && userNotif.permissionGranted === false && Row ?
                    el(Row, {key:"perm", label:tr("Allow notification permission"), subLabel:tr("Android notifications are turned off for Discord. Tap to check or open system settings."),
                        icon:rowIcon(10912, "BellSlashIcon"), variant:"danger", arrow:true, disabled:!on,
                        onPress:() => Promise.resolve(userNotifRequestPermissions(true)).then(() => notify("removedAlerts"))}) : null),
            el(Group, {key:"recent", title:tr("Recent")},
                removed.history.length && Row ? removed.history.map((entry, i) => el(Row, {key:"h" + i + ":" + entry.t, label:removedLabel(entry), subLabel:removedAgo(entry.t),
                    icon:rowIcon(entry.k === "guild" ? 10799 : 5965, entry.k === "guild" ? "ServerIcon" : "UserMinusIcon")})) :
                    Row ? el(Row, {key:"none", label:tr("No removals yet"), disabled:true}) : null),
            removed.history.length ? el(Group, {key:"manage", title:tr("Manage")},
                actionRow(ui, "clear", "Clear recent alerts", "Empties the list above.", () => { removed.history.length = 0; save(); notify("removedAlerts"); }, false, true)) : null,
            footnote("note", "Bettercord compares your friends and servers with what it saw last time. Anything you remove or leave on this phone never alerts you, and servers you're only previewing don't count.")];
        return settingsBody(ui, groups);
    }
    // Load full-quality images (#108, based on Uncompressed Discord Images by Knewest). The BetterDiscord plugin swaps each
    // thumbnail for the uploaded file by editing the page; Android has no page to edit. Here the app builds every picture's address
    // in ImageUtils.getMobileOptimizedSrc (1498): for an upload it takes the proxy address and adds Discord's resize parameters
    // (width, height, format=webp). For pictures people uploaded, Bettercord answers with the address of the original file instead.
    // The chat row and the full-screen viewer share that function; calls made while MediaSourceUtil (8666) builds the viewer's
    // pictures are counted, so each place has its own switch. Pictures too big for a phone to hold keep Discord's copy.
    const FULL_IMAGE_URL = /^(https:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net))(\/attachments\/[^?#\s]+)(?:\?([^#\s]*))?$/;
    const FULL_IMAGE_RESIZE = /^(?:width|height|format|quality|animated)=/;
    const FULL_IMAGE_SIDE = 4096, FULL_IMAGE_PIXELS = 16000000;
    const FULL_IMAGE_VIEWER_CALLS = ["extractMediaSourcesFromMessage", "extractMediaSourcesFromEmbed", "extractMediaSourcesFromComponent",
        "extractMediaFromAttachment", "extractMediaFromEmbed", "extractMediaFromMessageComponents"];
    const fullImages = {viewer:0};
    // The address of the uploaded file for a resized one, or null to leave the picture to Discord.
    function fullImageUrl(src, width, height, gifs) {
        if (typeof src !== "string" || src.length > 2048 || src.indexOf("/attachments/") < 0) return null;
        const match = FULL_IMAGE_URL.exec(src), ext = match && /\.(png|jpe?g|webp|gif)$/i.exec(match[2]);
        if (!ext || (ext[1].toLowerCase() === "gif" && !gifs)) return null;
        const w = Number(width), h = Number(height);
        if (!(w > 0 && h > 0) || w > FULL_IMAGE_SIDE || h > FULL_IMAGE_SIDE || w * h > FULL_IMAGE_PIXELS) return null;
        const kept = match[3] ? match[3].split("&").filter(part => part && !FULL_IMAGE_RESIZE.test(part)) : [];
        return match[1] + match[2] + (kept.length ? "?" + kept.join("&") : "");
    }
    // Asked for every picture drawn in chat: the usual three-argument call skips the arguments object and apply
    // (Hermes HBC98: 38.1 -> 17.6 us per 100 calls, 2.17x).
    function fullImagesUrl(src, width, height) {
        if (enabled("fullImages") && (fullImages.viewer > 0 ? settings.fullImagesViewer : settings.fullImagesChat)) {
            patchHit("fullImages");
            try { return fullImageUrl(src, width, height, settings.fullImagesGifs); } catch (_) { void _; }
        }
        return null;
    }
    function fullImagesSrc(orig, self, args) { return fullImagesUrl(args[0], args[1], args[2]) || orig.apply(self, args); }
    fullImagesSrc.call3 = (orig, self, src, width, height) => fullImagesUrl(src, width, height) || orig.call(self, src, width, height);
    function hookFullImagesViewer(exports) {
        FULL_IMAGE_VIEWER_CALLS.forEach(key => {
            exports = hookExport(exports, key, (orig, self, args) => {
                fullImages.viewer++;
                try { return orig.apply(self, args); } finally { fullImages.viewer--; }
            });
        });
        return exports;
    }
    // High-res profile pictures (based on HighResProfileImages by Kawtious): AvatarUtils (1417) asks the CDN for an avatar or
    // banner only as big as it's drawn (size=64, 128...), which blurs in profiles and full screen. Bettercord asks for at least 512
    // (avatars) or 1024 (banners) instead: still powers of two the CDN accepts, and small enough for long member lists.
    const FULL_AVATAR_CALLS = ["getUserAvatarURL", "getGuildMemberAvatarURL", "getGuildMemberAvatarURLSimple", "getUserAvatarSource",
        "getGuildMemberAvatarSource", "getUserBannerURL", "getGuildMemberBannerURL"];
    const FULL_AVATAR_URL = /^https:\/\/(?:cdn\.discordapp\.com|media\.discordapp\.net)\/(?:avatars|banners|guilds)\//;
    const FULL_AVATAR_SIZE = /([?&])size=(\d+)/;
    function fullAvatarUrl(url, banner) {
        if (typeof url !== "string" || url.length > 2048 || !FULL_AVATAR_URL.test(url)) return url;
        const want = banner ? 1024 : 512;
        return url.replace(FULL_AVATAR_SIZE, (all, sep, n) => Number(n) >= want ? all : sep + "size=" + want);
    }
    // Every avatar and banner in chat and member lists goes through these: the usual three-argument call skips the
    // arguments object and apply (Hermes HBC98: 29.8 -> 10.7 us per 100 calls, 2.8x).
    function fullAvatarHook(banner) {
        const finish = out => {
            if (!settings.fullImagesAvatars || !enabled("fullImages")) return out;
            try {
                if (typeof out === "string") return fullAvatarUrl(out, banner);
                if (out && typeof out === "object" && !Array.isArray(out) && typeof out.uri === "string") {
                    const uri = fullAvatarUrl(out.uri, banner);
                    return uri === out.uri ? out : cloneRecord(out, {uri});
                }
            } catch (_) { void _; }
            return out;
        };
        const operation = (orig, self, args) => finish(orig.apply(self, args));
        operation.call3 = (orig, self, a, b, c) => finish(orig.call(self, a, b, c));
        return operation;
    }
    function hookFullAvatars(exports) {
        const hookAll = target => { if (!target) return target; FULL_AVATAR_CALLS.forEach(name => { if (typeof target[name] === "function") target = hookExport(target, name, fullAvatarHook(name.indexOf("Banner") >= 0)); }); return target; };
        exports = hookAll(exports);
        if (exports && exports.default && typeof exports.default === "object") {
            const inner = hookAll(exports.default);
            if (inner !== exports.default) exports = replaceValue(exports, "default", inner);
        }
        return exports;
    }
    // Always trust links and files (based on AlwaysTrust by zt and Trwy): MaskedLinkStore.isTrustedDomain (8766) decides
    // whether a link asks "Leaving Discord", and SuspiciousDownloadUtils.isSuspiciousDownload (8537) whether a file link
    // warns it may be dangerous. Domains Discord blocks outright are a separate check and stay blocked.
    // isTrustedDomain(url) runs once per link Discord draws: the one-argument call skips the arguments object and apply
    // (Hermes HBC98: 34.7 -> 15.4 us per 100 calls, 2.10x).
    function alwaysTrustDomain(orig, self, args) {
        return enabled("alwaysTrust") && settings.alwaysTrustLinks ? (patchHit("alwaysTrust"), true) : orig.apply(self, args);
    }
    alwaysTrustDomain.call1 = (orig, self, url) => enabled("alwaysTrust") && settings.alwaysTrustLinks ? true : orig.call(self, url);
    // isSuspiciousDownload(name) runs once per attachment: the one-argument call skips the arguments object and apply
    // (Hermes HBC98: 36.1 -> 16.4 us per 100 calls, 2.21x).
    function alwaysTrustFile(orig, self, args) {
        return enabled("alwaysTrust") && settings.alwaysTrustFiles ? null : orig.apply(self, args);
    }
    alwaysTrustFile.call1 = (orig, self, name) => enabled("alwaysTrust") && settings.alwaysTrustFiles ? null : orig.call(self, name);
    // Reply without pinging (#128): every way Discord starts a reply (Reply in a message's menu, swipe to reply, Double-tap to
    // reply, the notification center and ICYMI) goes through PendingReplyActionCreators (9990), and PendingReplyStore (7633)
    // turns the ping on whenever shouldMention isn't false. So the reply simply starts with shouldMention:false where you
    // asked for it. Discord's own @ ON/OFF toggle on the reply bar still flips it for that one reply, and a reply that
    // already starts quiet (your own message, a one-on-one DM) is left as Discord made it.
    function quietReplyCreate(orig, self, args) {
        const params = args[0];
        if (!params || params.shouldMention === false || !enabled("quietReplies") || !quietReplyWanted(params.channel, params.message, params.messageId))
            return orig.apply(self, args);
        patchHit("quietReplies");
        const next = Array.from(args);
        next[0] = cloneRecord(params, {shouldMention:false});
        return orig.apply(self, next);
    }
    function quietReplyWanted(channel, message, messageId) {
        if (!channel) return false;
        let group = false;
        try { group = typeof channel.isGroupDM === "function" ? !!channel.isGroupDM() : channel.type === 3; } catch (_) { void _; }
        // A one-on-one DM never needs a ping (Discord already starts those quiet); servers and group DMs follow their switch.
        if (channel.guild_id ? !settings.quietRepliesGuilds : group && !settings.quietRepliesGroups) return false;
        return !(settings.quietRepliesMentioned && quietReplyMentionsMe(channel, message, messageId));
    }
    // Whether the message being replied to pinged you: @you, @everyone or one of your roles (MessageRecord.mentioned),
    // or your ID in its mentions when Discord hasn't worked that out.
    function quietReplyMentionsMe(channel, message, messageId) {
        let msg = message;
        if (!msg && messageId) {
            const store = msgStore || inspectedExport(6168, "default");
            try { msg = store && typeof store.getMessage === "function" ? store.getMessage(channel.id, messageId) : null; } catch (_) { msg = null; }
        }
        if (!msg) return false;
        if (msg.mentioned === true) return true;
        const me = currentUser(), list = msg.mentions;
        if (!me || !list || typeof list.length !== "number") return false;
        for (let i = 0; i < list.length && i < 100; i++) {
            const entry = list[i];
            if (entry === me.id || entry && entry.id === me.id) return true;
        }
        return false;
    }
    // The preview: a server chat where you reply to Sam. With the ping off for servers it plays out, the reply bar showing
    // @ OFF and the sent reply quoting "Sam" with no @; otherwise it stays on Discord's own reply bar, @ ON.
    function QuietRepliesPreview(props) {
        useSettings("quietReplies");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const quiet = !!props.on && !!settings.quietRepliesGuilds;
        const blank = {replying:false, draft:"", sent:false};
        const [state, setState] = React.useState(blank);
        const update = change => setState(st => Object.assign({}, st, change));
        const story = useStory(quiet, () => {
            const steps = [[0, () => setState(blank), tr("Sam asks if anyone wants to play")],
                [1200, () => { animateLayout(); update({replying:true}); }, tr("You reply to Sam")],
                [900, () => {}, tr("The ping starts off, so Sam won't get a notification")]];
            typeSteps(tr("I'm in!"), text => update({draft:text}), 110).forEach(step => steps.push(step));
            steps.push([600, () => { animateLayout(); update({replying:false, draft:"", sent:true}); }, tr("Sent without a ping")], [1600, () => {}]);
            return steps;
        }, []);
        const view = quiet ? state : {replying:true, draft:"", sent:false};
        const Spine = {borderColor:k.iconMuted.color};
        const quote = el(RN.View, {style:{flexDirection:"row", alignItems:"center", paddingHorizontal:12, paddingTop:4, marginBottom:-2}},
            el(RN.View, {style:[{width:28, height:10, marginLeft:19, marginRight:4, marginTop:6, borderLeftWidth:2, borderTopWidth:2, borderTopLeftRadius:6}, Spine]}),
            el(RN.View, {style:{width:16, height:16, borderRadius:8, backgroundColor:"#eb459e", alignItems:"center", justifyContent:"center", marginRight:4}},
                el(RN.Text, {style:{color:"#ffffff", fontSize:12, fontWeight:"700"}}, "S")),
            el(RN.Text, {style:[s.muted, {fontWeight:"600", marginRight:4}], numberOfLines:1}, "Sam"),
            el(RN.Text, {style:[s.muted, {flex:1}], numberOfLines:1}, tr("Anyone up for a game later?")));
        const picked = view.replying;
        const theirs = el(RN.View, {key:"theirs", style:picked ? {backgroundColor:"#5865f21f"} : null},
            picked ? el(RN.View, {style:{position:"absolute", left:0, top:0, bottom:0, width:2, backgroundColor:"#5865f2"}}) : null,
            previewMessage(s, "theirs", "Sam", "#eb459e", tr("Today at 4:01 PM"), el(RN.Text, {style:s.text}, tr("Anyone up for a game later?"))));
        const mine = view.sent ? el(RN.View, {key:"mine"}, popIn("mine", el(RN.View, null, quote,
            previewMessage(s, "mine", tr("You"), "#5865f2", tr("Today at 4:02 PM"), el(RN.Text, {style:s.text}, tr("I'm in!")))))) : null;
        const bar = view.replying ? previewBar(k, s, null, tr("Replying to {name}", {name:"Sam"}), null, "bar", quiet ? "off" : true) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "chat", "Reply pings preview", [theirs, mine],
                {header:previewHeader(k, {title:"general"}),
                 footer:el(RN.View, {key:"foot"}, previewInput(k, s, {bar, text:view.draft, placeholder:tr("Message {channel}", {channel:"#general"})}),
                    quiet ? storyStrip(k, s, story) : null)}));
    }
    function QuietRepliesSettings() {
        useSettings("quietReplies");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("quietReplies"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(10912, "BellSlashIcon");
        const any = !!(settings.quietRepliesGuilds || settings.quietRepliesGroups);
        const groups = [
            !on ? offCard("status", Icon, "quietReplies") : !any ? statusCard("status", "Turn on at least one option below.", {title:tr("Every reply pings"), IconComponent:Icon}) : null,
            el(QuietRepliesPreview, {key:"preview", on}),
            el(Group, {key:"where", title:tr("Turn the ping off in")},
                switchRow(Switch, "quietRepliesGuilds", "Servers", "Replies in server channels and threads.", rowIcon(10799, "ServerIcon")),
                switchRow(Switch, "quietRepliesGroups", "Group DMs", "Replies in group DMs. Discord already does this in one-on-one DMs.", rowIcon(6814, "GroupIcon"))),
            el(Group, {key:"keep", title:tr("Keep the ping")},
                switchRow(Switch, "quietRepliesMentioned", "When they mentioned you", "Replying to a message that mentions you still pings them, so they see your answer.", rowIcon(6815, "AtIcon"))),
            footnote("note", "Tap @ on the reply bar to ping someone for just one reply.")];
        return settingsBody(ui, groups);
    }
    // Compress big files (#136): a photo, video or sound over Discord's file size limit is made smaller to fit as you send it,
    // instead of being refused. The limit is Discord's own for this chat and account (UploadTargets 8057 getMaxFileSize, which
    // already counts Nitro and boosts), so a file that fits, and anyone whose limit is bigger, is never touched.
    //  - Gate: CloudUploader (9999) turns a file away before it is prepared, from getPreCompressionFileSize (10006). For a kind that
    //    can be made smaller that size is capped at the limit, so the file goes on to be prepared; anything else is refused as before.
    //  - Photos and sound: after Discord has prepared the file (CloudUpload 8023 reactNativeCompressAndExtractData), what is still
    //    too big goes to the native extension (extensions/compress, reached through FileModule.removeFile with a private prefix).
    //    Photos keep every pixel while quality 88 or better fits, then shrink a little at a time; sound is re-saved as AAC at the best
    //    bitrate that fits.
    //  - Video: Discord's own transcoder does the work and Bettercord only picks its numbers (VideoUploadUtils 8046): the bitrate that
    //    fills the limit for this length, and, only when that is too few bits per pixel for a clean picture, a smaller size. Both
    //    come from the source video, not from Discord's quality tier: calculateOptimalBitrate is min(max(floor, source), tier) and
    //    the free tiers stop at 0.8-2.25 Mbps and 360-720p, so taking the smaller of Discord's and Bettercord's numbers sent a long
    //    video at ~3 MB when 20 MB was allowed. A result over the limit is made again lower; one far under it, again higher.
    const COMPRESS_PREFIX = "bettercord-compress-v1:", COMPRESS_FILL = {image:0.95, audio:0.96, video:0.94};
    const COMPRESS_KEYS = {image:"compressUploadsPhotos", video:"compressUploadsVideos", audio:"compressUploadsAudio"};
    const COMPRESS_MAX = {image:268435456, audio:1073741824, video:4294967296};
    // Phone H.264 encoders (MediaCodec, what Discord's transcoder uses) need noticeably more bits than x264 for the same picture.
    const COMPRESS_BPP = 0.05, COMPRESS_HEIGHTS = [1080, 720, 540, 480, 360, 270, 240], COMPRESS_MAX_BITRATE = 20000000;
    const compressInstrumented = new WeakSet(), videoSeen = new WeakMap(), compressVideoState = {shrink:1, capped:false};
    let videoChain = Promise.resolve();
    const imageName = /\.(jpe?g|png|webp|heic|heif|bmp)$/i, videoName = /\.(mp4|m4v|mov|mkv|webm|3gp|3gpp)$/i;
    function compressEven(n) { return Math.max(2, Math.round(n / 2) * 2); }
    // The video's bitrate and size for a limit, or null when it can't be made to fit (too long for a watchable picture).
    // Bits go to the picture first: keep the size while there are at least COMPRESS_BPP bits per pixel per frame (measured with x264 and SSIM:
    // below about 0.02 a smaller picture scores as well or better, above 0.035 the full size is clearly better), otherwise take the biggest standard height that gets there.
    // The frame rate Discord's transcoder will encode at (convertVideo): the source's on Android 15+, else at most its default.
    function compressFps(meta) {
        const source = meta && meta.frameRate > 0 ? meta.frameRate : 30;
        let api = 0;
        try { api = Number(RN && RN.Platform && RN.Platform.Version) || 0; } catch (_) { void _; }
        if (api > 34) return Math.min(120, source);
        const config = inspectedExport(6605, "DEFAULT_VIDEO_ENCODING_CONFIG"), most = config && config.frameRate > 0 ? config.frameRate : 30;
        return Math.min(most, source);
    }
    function compressVideoPlan(meta, limit, width, height) {
        const seconds = meta && meta.durationMs > 0 ? meta.durationMs / 1000 : 0;
        if (!(seconds > 0.5) || !(width > 0) || !(height > 0) || !(limit > 0)) return null;
        // Room for the sound Discord keeps (AAC, usually ~128 kbps), never more than a quarter of the file.
        const bits = limit * COMPRESS_FILL.video * 8, audio = Math.min(132000, Math.max(24000, bits / seconds * 0.25));
        const video = Math.floor(bits / seconds - audio);
        if (!(video >= 100000)) return null;
        // Never past 1080p: a phone's encoder may refuse more, and nothing bigger is worth its bits at this size.
        let w = width, h = height;
        const start = Math.min(w, h);
        if (start > COMPRESS_HEIGHTS[0]) { const f = COMPRESS_HEIGHTS[0] / start; w = compressEven(w * f); h = compressEven(h * f); }
        const bpp = video / (compressFps(meta) * w * h);
        if (bpp < COMPRESS_BPP) {
            const short = Math.min(w, h), reach = short * Math.sqrt(bpp / COMPRESS_BPP);
            let target = COMPRESS_HEIGHTS[COMPRESS_HEIGHTS.length - 1];
            for (let i = 0; i < COMPRESS_HEIGHTS.length; i++) if (COMPRESS_HEIGHTS[i] <= reach) { target = COMPRESS_HEIGHTS[i]; break; }
            if (target < short) { const f = target / short; w = compressEven(w * f); h = compressEven(h * f); }
        }
        return {width:w, height:h, bitrate:video};
    }
    function compressKind(upload) {
        if (!upload) return null;
        const item = upload.item || {};
        // Voice messages carry their length and waveform; re-saving them would break both.
        if (item.waveform || upload.waveform || item.durationSecs || upload.durationSecs) return null;
        const mime = String(upload.mimeType || item.mimeType || "").toLowerCase().split(";")[0].trim();
        const name = String(upload.filename || item.filename || "");
        if (mime.startsWith("image/")) return mime === "image/gif" ? null : "image";
        if (mime.startsWith("video/")) return audioOnlyName.test(name) ? "audio" : "video";
        if (mime.startsWith("audio/") || AUDIO_APPLICATION_TYPES.has(mime)) return "audio";
        if (mime && mime !== "application/octet-stream" && mime !== "binary/octet-stream") return null;
        return imageName.test(name) ? "image" : videoName.test(name) ? "video" : audioName.test(name) ? "audio" : null;
    }
    function compressLimit(item, channelId) {
        try {
            const get = inspectedExport(6618, "getUploadTarget"), target = typeof get === "function" ? get(item && item.target) : null;
            if (target && typeof target.getMaxFileSize === "function") {
                const value = target.getMaxFileSize(channelId);
                if (Number.isFinite(value) && value > 0) return value;
            }
        } catch (_) { void _; }
        const free = inspectedExport(6606, "FREE_UPLOAD_LIMIT_BYTES");
        return Number.isFinite(free) && free > 0 ? free : 20971520;
    }
    function selectedChannelId() {
        const selected = inspectedExport(5147, "default");
        try { return selected && typeof selected.getChannelId === "function" ? selected.getChannelId() : undefined; } catch (_) { return undefined; }
    }
    // The gate: what can be made smaller is let through to be prepared; the rest is refused exactly as Discord always did.
    function compressPreSize(orig, self, args) {
        const item = args[0];
        return Promise.resolve(orig.apply(self, args)).then(size => {
            if (!enabled("compressUploads") || !Number.isFinite(size)) return size;
            const kind = compressKind({item});
            if (!kind || !enabled(COMPRESS_KEYS[kind]) || size > COMPRESS_MAX[kind]) return size;
            const limit = compressLimit(item, selectedChannelId());
            if (size > limit) { patchHit("compressUploads"); return limit; }
            return size;
        });
    }
    function compressSkipCheck(orig, self, args) {
        const meta = args[1], size = args[2], limit = args[3];
        if (enabled("compressUploads") && enabled("compressUploadsVideos") && meta && typeof meta === "object" && typeof size === "number" &&
            typeof limit === "number" && size > limit)
            videoSeen.set(meta, {limit, plan:null});
        return orig.apply(self, args);
    }
    // Planned from the source's own size; Discord's answer (already cut to its quality tier) is only the fallback.
    function compressDimensions(orig, self, args) {
        const out = orig.apply(self, args), meta = args[0], seen = meta && typeof meta === "object" ? videoSeen.get(meta) : null;
        if (!seen || !out || !(out.width > 0) || !(out.height > 0)) return out;
        const sourceSized = meta.width > 0 && meta.height > 0;
        seen.plan = compressVideoPlan(meta, seen.limit, sourceSized ? meta.width : out.width, sourceSized ? meta.height : out.height);
        return seen.plan ? {width:seen.plan.width, height:seen.plan.height} : out;
    }
    function compressBitrate(orig, self, args) {
        const out = orig.apply(self, args), meta = args[0], seen = meta && typeof meta === "object" ? videoSeen.get(meta) : null;
        if (!seen) return out;
        const plan = seen.plan || compressVideoPlan(meta, seen.limit, meta.width, meta.height);
        if (!plan) return out;
        // More than the source had only adds size, not quality.
        const wanted = Math.min(COMPRESS_MAX_BITRATE, Math.floor(plan.bitrate * compressVideoState.shrink));
        const source = meta.bitRate > 0 ? meta.bitRate : Infinity;
        compressVideoState.capped = source <= wanted;
        return Math.max(100000, Math.floor(Math.min(wanted, source)));
    }
    function hookCompressVideo(exports) {
        return hookExport(hookExport(hookExport(exports, "canSkipVideoTranscode", compressSkipCheck), "calculateTargetDimensions", compressDimensions),
            "calculateOptimalBitrate", compressBitrate);
    }
    function nativeCompress(action, id, uri, kind, limit, budget) {
        if (!files || typeof files.removeFile !== "function") return Promise.reject(new Error("Discord file bridge has not loaded"));
        return Promise.resolve().then(() => files.removeFile(COMPRESS_PREFIX + JSON.stringify({action, id, uri, kind, limit, budget}), ""));
    }
    function compressSizeOf(uri) {
        if (typeof uri !== "string" || !files || typeof files.getSize !== "function") return Promise.resolve(NaN);
        return Promise.resolve().then(() => files.getSize(uri)).then(value => {
            const bytes = typeof value === "number" || typeof value === "string" && value.trim() ? Number(value) : NaN;
            return Number.isFinite(bytes) && bytes >= 0 ? bytes : NaN;
        }, () => NaN);
    }
    function compressUri(upload) { return upload && (upload.item && upload.item.uri || upload.uri); }
    function compressCancelled(upload, job) { return job.cancelled || typeof upload.isCancelled === "function" && upload.isCancelled(); }
    function compressName(name, extension) { return String(name || "file").replace(/\.[^./\\]+$/, "") + "." + extension; }
    function compressToast(text) { showToast(reviewUI(), "bettercord-toast:" + (++reviewToastSeq), text, bcIcon(12454, "FileUpIcon")); }
    function compressDoneToast(from, to) {
        if (Number.isFinite(from) && Number.isFinite(to) && to < from) compressToast(tr("Made smaller: {from} to {to}", {from:formatSize(from), to:formatSize(to)}));
    }
    // Photos and sound: what Discord left too big goes to the native extension.
    function compressNative(upload, job, limit) {
        const uri = compressUri(upload);
        if (typeof uri !== "string" || !/^(content|file):\/\//.test(uri)) return Promise.resolve();
        return compressSizeOf(uri).then(size => {
            if (!(size > limit) || compressCancelled(upload, job)) return undefined;
            compressToast(tr("Making it smaller to fit\u2026"));
            job.native = true;
            return nativeCompress("prepare", job.id, uri, job.kind, limit, Math.floor(limit * COMPRESS_FILL[job.kind])).then(text => {
                const result = safeJsonParse(text, null);
                if (!result || result.changed === false) return undefined;
                if (typeof result.uri !== "string" || !result.uri.startsWith("file://") || typeof result.mimeType !== "string" ||
                    typeof result.extension !== "string" || !/^[a-z0-9]{1,5}$/.test(result.extension) ||
                    !Number.isSafeInteger(result.size) || !(result.size > 0) || result.size > limit)
                    throw new Error("Native compression returned invalid metadata");
                if (compressCancelled(upload, job)) { releaseCompress(upload, false); return undefined; }
                const item = upload.item || {}, filename = compressName(upload.filename || item.filename, result.extension);
                const changes = {uri:result.uri, mimeType:result.mimeType, filename, size:result.size};
                if (result.width > 0 && result.height > 0) { changes.width = result.width; changes.height = result.height; }
                upload.item = Object.assign({}, item, changes);
                upload.uri = result.uri;
                upload.mimeType = result.mimeType;
                upload.filename = filename;
                upload.currentSize = result.size;
                upload.postCompressionSize = result.size;
                if (upload.uploadAnalytics && typeof upload.uploadAnalytics === "object") upload.uploadAnalytics.convertedMimeType = result.mimeType;
                compressDoneToast(size, result.size);
                return undefined;
            });
        });
    }
    // Video: made by Discord's transcoder with Bettercord's numbers (compressBitrate). Encoders miss their bitrate, so the result is
    // checked: over the limit, it is made again lower; under 60% of the aim (with room left in the source), again higher, and
    // that second try is only kept when it still fits. At most two encodes.
    function compressRestore(upload, from) { Object.keys(from).forEach(key => { try { upload[key] = from[key]; } catch (_) { void _; } }); }
    function compressVideo(orig, upload, args, job, limit) {
        const aim = limit * COMPRESS_FILL.video;
        const go = () => compressSizeOf(compressUri(upload)).then(first => {
            if (first > limit) compressToast(tr("Making it smaller to fit\u2026"));
            const encode = shrink => {
                compressVideoState.shrink = shrink; compressVideoState.capped = false;
                return Promise.resolve(orig.apply(upload, args)).then(result => {
                    const capped = compressVideoState.capped;
                    compressVideoState.shrink = 1;
                    return compressSizeOf(compressUri(upload)).then(size => ({result, size, capped}));
                }, error => { compressVideoState.shrink = 1; throw error; });
            };
            const before = Object.assign({}, upload);
            return encode(1).then(one => {
                const over = one.size > limit, under = one.size < aim * 0.6 && !one.capped;
                if (!(one.size > 0) || !(over || under) || compressCancelled(upload, job)) { compressDoneToast(first, one.size); return one.result; }
                const kept = Object.assign({}, upload);
                compressRestore(upload, before);
                const shrink = over ? Math.max(0.3, aim * 0.97 / one.size) : Math.min(1.8, aim * 0.95 / one.size);
                return encode(shrink).then(two => {
                    // A higher try that no longer fits, or a lower one that came out bigger, gives way to the first.
                    if (!over && !(two.size <= limit) || over && !(two.size < one.size)) { compressRestore(upload, kept); compressDoneToast(first, one.size); return one.result; }
                    compressDoneToast(first, two.size);
                    return two.result;
                }, () => { compressRestore(upload, kept); compressDoneToast(first, one.size); return one.result; });
            });
        });
        const next = videoChain.then(go, go);
        videoChain = next.then(() => undefined, () => undefined);
        return next;
    }
    function compressUpload(orig, upload, args) {
        const old = compressJobs.get(upload);
        if (old) return old.promise;
        const kind = enabled("compressUploads") ? compressKind(upload) : null;
        if (!kind || !enabled(COMPRESS_KEYS[kind])) return orig.apply(upload, args);
        const job = {id:"c" + Date.now().toString(36) + "-" + (++compressCounter), kind, cancelled:false, released:false, native:false};
        const limit = compressLimit(upload.item, upload.channelId);
        const done = result => compressSizeOf(compressUri(upload)).then(size => {
            // Still too big: Discord turns the file away next, so say why and what to do.
            if (size > limit && !compressCancelled(upload, job))
                showProblem("Couldn't make it small enough", tr("It can't be made small enough without losing too much quality. Try a shorter clip or a smaller file, or get Nitro for a bigger limit."));
            return result;
        });
        const promise = (kind === "video" ? compressVideo(orig, upload, args, job, limit) :
            Promise.resolve(orig.apply(upload, args)).then(result => compressNative(upload, job, limit).then(() => result, () => result))).then(done);
        // A failed attempt is forgotten, so Discord's Retry prepares the file again instead of getting the same failure back.
        promise.catch(() => { if (compressJobs.get(upload) === job) compressJobs.delete(upload); });
        job.promise = promise;
        compressJobs.set(upload, job);
        return promise;
    }
    function releaseCompress(upload, cancelInflight) {
        const job = compressJobs.get(upload);
        if (!job) return;
        if (cancelInflight && !job.cancelled) { job.cancelled = true; nativeCompress("cancel", job.id).catch(() => {}); }
        if (job.native && !job.released) { job.released = true; nativeCompress("release", job.id).catch(() => {}); }
    }
    function instrumentCompressUpload(CloudUpload) {
        if (!features.compressUploads || typeof CloudUpload !== "function" || !CloudUpload.prototype || compressInstrumented.has(CloudUpload.prototype)) return;
        const prototype = CloudUpload.prototype, orig = prototype.reactNativeCompressAndExtractData;
        if (typeof orig !== "function") return;
        compressInstrumented.add(prototype);
        prototype.reactNativeCompressAndExtractData = function () { return compressUpload(orig, this, arguments); };
        // One function scope per method (see instrumentCloudUpload).
        function stopFirst(key, cancelInflight) {
            const method = prototype[key];
            if (typeof method !== "function") return;
            prototype[key] = function () { releaseCompress(this, cancelInflight); return method.apply(this, arguments); };
        }
        stopFirst("_cancel", true); stopFirst("cancel", true); stopFirst("removeFromMsgDraft", true);
        stopFirst("delete", true); stopFirst("handleComplete", false); stopFirst("handleError", false);
    }
    // The preview: a 25 MB video in the message box, over the limit, shrinks to just under it and is sent.
    const COMPRESS_PREVIEW = {big:25 * 1048576, fit:19.2 * 1048576, limit:20 * 1048576};
    function compressCard(k, s, bytes, bar) {
        const over = bytes > COMPRESS_PREVIEW.limit, Video = bcIcon(10963, "VideoIcon");
        const percent = Math.min(100, Math.round(bytes / COMPRESS_PREVIEW.limit * 100));
        return el(RN.View, {key:"card", style:[k.card, {flexDirection:"row", alignItems:"center", gap:10, padding:10, borderRadius:8, borderWidth:1, marginTop:4}]},
            el(RN.View, {style:[k.secondary, {width:36, height:36, borderRadius:8, alignItems:"center", justifyContent:"center"}]}, el(Video, {size:"md", color:k.icon.color})),
            el(RN.View, {style:{flex:1, gap:4}},
                el(RN.View, {style:{flexDirection:"row", alignItems:"baseline", justifyContent:"space-between"}},
                    el(RN.Text, {style:[s.name, {fontSize:14, flexShrink:1}], numberOfLines:1}, "holiday.mp4"),
                    el(RN.Text, {style:[s.muted, over ? {color:"#f23f43", fontWeight:"700"} : {fontWeight:"600"}]}, formatSize(bytes))),
                bar ? el(RN.View, {style:[k.track, {height:4, borderRadius:2, overflow:"hidden"}]},
                    el(RN.View, {style:[over ? {backgroundColor:"#f23f43"} : k.fill, {height:4, width:percent + "%"}]})) : null));
    }
    function CompressUploadsPreview(props) {
        useSettings("compressUploads");
        const s = useChatPreviewStyles(), k = usePreviewChrome();
        const active = !!props.on && !!(settings.compressUploadsPhotos || settings.compressUploadsVideos || settings.compressUploadsAudio);
        const start = {phase:0, bytes:COMPRESS_PREVIEW.big};
        const [state, setState] = React.useState(start);
        const story = useStory(active, () => {
            const steps = [[0, () => setState(start), tr("You attach a video over the size limit")], [900, () => {}, tr("Bettercord makes it smaller to fit")]];
            for (let i = 1; i <= 6; i++) {
                const bytes = COMPRESS_PREVIEW.big - (COMPRESS_PREVIEW.big - COMPRESS_PREVIEW.fit) * i / 6;
                steps.push([170, () => setState({phase:1, bytes})]);
            }
            steps.push([700, () => { animateLayout(); setState({phase:2, bytes:COMPRESS_PREVIEW.fit}); }, tr("Sent, just under the limit")], [1700, () => {}]);
            return steps;
        }, []);
        const view = active ? state : start;
        const theirs = previewMessage(s, "theirs", "Sam", "#eb459e", tr("Today at 4:01 PM"), el(RN.Text, {style:s.text}, tr("Anyone up for a game later?")));
        const mine = view.phase === 2 ? el(RN.View, {key:"mine"}, popIn("mine", el(RN.View, null,
            previewMessage(s, "mine", tr("You"), "#5865f2", tr("Today at 4:02 PM"), compressCard(k, s, view.bytes, false))))) : null;
        const chip = view.phase < 2 ? el(RN.View, {key:"chip", style:{paddingHorizontal:12, paddingBottom:4}}, compressCard(k, s, view.bytes, true)) : null;
        return el(RN.View, {key:"preview"},
            previewScreen(s, "chat", "File size preview", [theirs, mine],
                {header:previewHeader(k, {title:"general"}),
                 footer:el(RN.View, {key:"foot"}, previewInput(k, s, {above:chip, text:"", placeholder:tr("Message {channel}", {channel:"#general"})}),
                    active ? storyStrip(k, s, story) : null)}));
    }
    function CompressUploadsSettings() {
        useSettings("compressUploads");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("compressUploads"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(12454, "FileUpIcon");
        const any = !!(settings.compressUploadsPhotos || settings.compressUploadsVideos || settings.compressUploadsAudio);
        const groups = [
            !on ? offCard("status", Icon, "compressUploads") : !any ? statusCard("status", "Turn on at least one option below.", {title:tr("Nothing is made smaller"), IconComponent:Icon}) : null,
            el(CompressUploadsPreview, {key:"preview", on}),
            el(Group, {key:"what", title:tr("What to make smaller")},
                switchRow(Switch, "compressUploadsPhotos", "Photos", "Keeps the picture whole and sharp, and only shrinks it when nothing else fits.", rowIcon(6812, "ImageIcon")),
                switchRow(Switch, "compressUploadsVideos", "Videos", "Picks the best quality that fits, and lowers the resolution only for long videos.", rowIcon(10963, "VideoIcon")),
                switchRow(Switch, "compressUploadsAudio", "Audio", "Re-saves the sound as AAC at the best quality that fits.", rowIcon(10643, "MusicIcon"))),
            footnote("note", "Files under the limit are never touched. Nitro and boosted servers raise the limit, so they need less or no compression.")];
        return settingsBody(ui, groups);
    }
    // Show timeout duration (#125, after ShowTimeoutDuration): Discord marks a timed-out person with a small clock that
    // says nothing about how long. Their member record (GuildMemberStore 2128) keeps communicationDisabledUntil, so their
    // messages get the same native tag Discord draws for BOT and Bettercord draws for staff: "Timed out · 2h 14m", with the
    // exact end time for screen readers. Rows aren't drawn again on their own, so while a tag shows, the open chat is
    // redrawn once a minute: the tag counts down, and goes away when the timeout ends.
    const timeoutTag = {members:null, shown:new Map(), timer:undefined, due:0};
    function timeoutUntil(guildId, userId) {
        const members = timeoutTag.members || (timeoutTag.members = inspectedExport(5156, "default"));
        let member = null;
        try { member = members && typeof members.getMember === "function" ? members.getMember(String(guildId), String(userId)) : null; } catch (_) { void _; }
        const raw = member && member.communicationDisabledUntil, until = raw ? Date.parse(raw) : NaN;
        return Number.isFinite(until) && until > Date.now() ? until : 0;
    }
    // 45m, 3h 20m, 2d 5h: the two biggest units, rounded up so it never says 0m while the timeout is still on. The last
    // minute counts down in seconds: in minutes a 1 minute timeout said 1m the whole time (#145).
    function timeoutLeft(ms) {
        if (ms <= 60000) return tr("{n} s", {n:Math.max(1, Math.ceil(ms / 1000))});
        const minutes = Math.max(1, Math.ceil(ms / 60000)), days = Math.floor(minutes / 1440), hours = Math.floor(minutes % 1440 / 60), mins = minutes % 60;
        if (days) return hours ? tr("{d}d {h}h", {d:days, h:hours}) : tr("{n}d", {n:days});
        if (hours) return mins ? tr("{h}h {m}m", {h:hours, m:mins}) : tr("{n}h", {n:hours});
        return tr("{n}m", {n:mins});
    }
    // When it ends: the time today, or the date and time when that's another day.
    function timeoutWhen(until) {
        if (new Date(until).toDateString() === new Date().toDateString()) return logTime(until);
        try { const text = new Date(until).toLocaleString(uiLanguage(), {month:"short", day:"numeric", hour:"numeric", minute:"2-digit"}); if (text && /\d/.test(text)) return text; } catch (_) { void _; }
        return new Date(until).toISOString().slice(0, 16).replace("T", " ");
    }
    function timeoutTagMessage(message, source) {
        if (!message || !message.guildId || !message.authorId || source && source.webhookId) return message;
        const until = timeoutUntil(message.guildId, message.authorId);
        if (!until) return message;
        if (typeof highlightProcess !== "function") return message;
        const text = highlightProcess("#f23f43"), tint = highlightProcess("#f23f4329");
        if (text == null || tint == null) return message;
        const copy = cloneRecord(message, {
            tagText: tr("Timed out \u00b7 {time}", {time:timeoutLeft(until - Date.now())}),
            tagAccessibilityLabel: tr("Timed out until {time}", {time:timeoutWhen(until)}),
            tagType: "timeout",
            tagVerified: false,
            tagTextColor: text,
            tagBackgroundColor: tint
        });
        const channelId = String(message.channelId || source && (source.channel_id || source.channelId) || ""), id = String(message.id || source && source.id || "");
        if (channelId && id) timeoutTagSeen(channelId, id, until);
        return copy;
    }
    // The chat is drawn again right when the soonest tag's text changes: the next whole minute (rounded up, so 2m turns 1m
    // as the time left drops to 60 s), or the next second in the last minute. A fixed minute from when the tag first
    // showed could lag behind by almost a minute.
    function timeoutTagSeen(channelId, id, until) {
        let ids = timeoutTag.shown.get(channelId);
        if (!ids) { if (timeoutTag.shown.size > 20) timeoutTag.shown.clear(); timeoutTag.shown.set(channelId, ids = new Set()); }
        if (ids.size < 200) ids.add(id);
        const left = Math.max(0, (until || 0) - Date.now()), step = left <= 60000 ? 1000 : 60000;
        const due = Date.now() + Math.max(250, left % step || step) + 30;
        if (timeoutTag.timer !== undefined && timeoutTag.due <= due) return;
        if (timeoutTag.timer !== undefined && typeof global.clearTimeout === "function") global.clearTimeout(timeoutTag.timer);
        timeoutTag.due = due;
        timeoutTag.timer = later(timeoutTagTick, due - Date.now(), false);
    }
    function timeoutTagTick() {
        timeoutTag.timer = undefined; timeoutTag.due = 0;
        if (!enabled("timeoutDuration") || !timeoutTag.shown.size) return;
        patchHit("timeoutDuration");
        const selected = inspectedExport(5147, "default");
        let channelId = null;
        try { channelId = selected && typeof selected.getChannelId === "function" ? String(selected.getChannelId()) : null; } catch (_) { void _; }
        const ids = channelId && timeoutTag.shown.get(channelId);
        timeoutTag.shown.clear();
        // Drawing them again puts back only the tags still timed out, which keeps the clock going.
        if (ids && ids.size) bulkDeleteRedrawIds(channelId, Array.from(ids));
    }
    // After the language changes (or its file finishes loading), the open chat's timeout tags and Download buttons are
    // drawn again in it: Discord keeps a native row until something about it changes.
    function chatAdditionsRelabel() {
        const selected = inspectedExport(5147, "default");
        let channelId = null;
        try { channelId = selected && typeof selected.getChannelId === "function" ? String(selected.getChannelId()) : null; } catch (_) { void _; }
        if (!channelId) return;
        const ids = new Set();
        [timeoutTag.shown.get(channelId), voiceDownload.shown.get(channelId)].forEach(set => { if (set) set.forEach(id => ids.add(id)); });
        if (ids.size) bulkDeleteRedrawIds(channelId, Array.from(ids));
    }
    // Banners in Do Not Disturb (#125): Discord keeps its in-app banners (the message that slides down at the top) away
    // while you're on Do Not Disturb, in one place: NotificationTextUtils.shouldNotify (13511) asks SelfPresenceStore
    // (6015) for your status and stops at DND. While it decides, your status reads as online, so the banner shows the way
    // it does for anyone else, with every other rule kept (muted chats, blocked people, Focus mode, the chat you have
    // open). Its sound (playInAppMessageSound 13523) stays off: Do Not Disturb still means quiet. Push notifications come
    // from Discord's servers and are never touched.
    const dndBanners = {presence:null};
    function dndIsOn() {
        const store = dndBanners.presence || (dndBanners.presence = inspectedExport(7802, "default"));
        try { return !!store && typeof store.getStatus === "function" && store.getStatus() === "dnd"; } catch (_) { return false; }
    }
    function dndShouldNotify(orig, self, args) {
        if (features.quietHours && enabled("quietHours") && quietHoursActive() && settings.quietHoursMode === "both") {
            patchHit("quietHours");
            return false;
        }
        if (!enabled("dndBanners") || !dndIsOn()) return orig.apply(self, args);
        patchHit("dndBanners");
        const store = dndBanners.presence, own = Object.prototype.hasOwnProperty.call(store, "getStatus") ? store.getStatus : undefined;
        let swapped = false;
        try { store.getStatus = function () { return "online"; }; swapped = true; } catch (_) { void _; }
        try { return orig.apply(self, args); }
        finally { if (swapped) try { if (own === undefined) delete store.getStatus; else store.getStatus = own; } catch (_) { void _; } }
    }
    // playInAppMessageSound(message) takes one argument (Discord 352.17) and runs for every in-app message sound: the
    // one-argument call skips the arguments object and apply (Hermes HBC98: 44.9 -> 24.4 us per 100 calls, 1.84x).
    function dndBannerSound(orig, self, args) {
        if (features.quietHours && enabled("quietHours") && quietHoursActive()) { patchHit("quietHours"); return undefined; }
        return enabled("dndBanners") && dndIsOn() ? undefined : orig.apply(self, args);
    }
    dndBannerSound.call1 = (orig, self, message) => {
        if (features.quietHours && enabled("quietHours") && quietHoursActive()) { patchHit("quietHours"); return undefined; }
        return enabled("dndBanners") && dndIsOn() ? undefined : orig.call(self, message);
    };
    // Full-screen chat in landscape (#125): Discord puts chat beside the server and channel lists whenever the window is
    // 600dp wide or more (useChatLayout 5075, from useWindowSizeClassifier), so turning a phone sideways squeezes the chat
    // into what's left. On a phone held sideways (its shorter side under 600dp) Bettercord reports the phone layout instead:
    // the chat takes the whole width, and the lists slide in from the left edge, like the member list from the right.
    // Tablets keep Discord's side-by-side layout.
    const LANDSCAPE_PHONE_LAYOUT = Object.freeze({isChatBesideChannelList:false, isChatLockedOpen:false});
    function landscapePhone() {
        if (!enabled("landscapeFull") || !RN || !RN.Dimensions) return false;
        try { const d = RN.Dimensions.get("window"); return d.width > d.height && d.height < 600; } catch (_) { return false; }
    }
    // useChatLayout() and getChatLayout() take no argument and are read on every screen render: the no-argument call skips the
    // arguments object and apply (Hermes HBC98: 66.4 -> 48.8 us per 100 calls, 1.36x).
    function landscapeChatLayout(orig, self, args) {
        const layout = orig.apply(self, args);
        return layout && layout.isChatBesideChannelList && landscapePhone() ? (patchHit("landscapeFull"), LANDSCAPE_PHONE_LAYOUT) : layout;
    }
    landscapeChatLayout.call0 = (orig, self) => {
        const layout = orig.call(self);
        return layout && layout.isChatBesideChannelList && landscapePhone() ? (patchHit("landscapeFull"), LANDSCAPE_PHONE_LAYOUT) : layout;
    };
    // useChatLayout is a hook: Discord's screens only call it again when the window changes size. Without subscribing
    // here, flipping the switch changed nothing until the next rotation or restart, so every change showed up one step
    // late: turning it on seemed to do nothing, and turning it off kept the full-screen chat. The same subscription also
    // redraws once the saved settings finish loading, after Discord's first frame. Always called, so the hook count is stable.
    function landscapeChatLayoutHook(orig, self, args) {
        try { if (React) useSettings("landscapeFull"); } catch (_) { void _; }
        return landscapeChatLayout(orig, self, args);
    }
    landscapeChatLayoutHook.call0 = (orig, self) => {
        try { if (React) useSettings("landscapeFull"); } catch (_) { void _; }
        return landscapeChatLayout.call0(orig, self);
    };
    // Download voice messages (#125, after VoiceDownload): a voice message gets a Download button of its own, right under its
    // waveform: the native call-to-action button Discord's message view already draws (Message.ctaButton, the one under
    // age-verification DMs), so it looks and feels like the rest of the chat and needs no hold menu. Its tap reaches
    // MessagesHandlers.handleTapCtaButton with the callback Bettercord gave it. The file is saved by Discord's own downloader
    // (NativeMediaManagerModule.downloadMediaAssetWithContentType 1447 -> Android's DownloadManager), the same one the
    // full-screen viewer's Save uses, so it lands in Downloads with the system's download notification. It stays the
    // original Ogg Opus file: every Android music app plays it, and nothing is re-encoded or lost.
    const VOICE_DOWNLOAD_CALLBACK = "bettercord-voice-download";
    const voiceDownload = {buttons:new Map(), busy:new Set(), shown:new Map()};
    function voiceDownloadAttachment(source) {
        if (!source) return null;
        const flags = Number(source.flags) || 0, list = source.attachments;
        if (!(flags & 8192) || !list || typeof list.length !== "number" || !list.length) return null;
        const file = list[0];
        return file && typeof file.url === "string" && /^https:\/\//.test(file.url) ? file : null;
    }
    // The button in the theme in use: a quiet grey one, like Discord's secondary buttons.
    function voiceDownloadButton() {
        const slot = nativeThemeSlot(), light = slot === "light", key = slot + "\u0000" + tr("Download");
        const hit = voiceDownload.buttons.get(key);
        if (hit) return hit;
        const textColor = highlightProcess(light ? "#313338" : "#dbdee1"), backgroundColor = highlightProcess(light ? "#0000000f" : "#ffffff14");
        if (textColor == null || backgroundColor == null) return null;
        const button = Object.freeze({text:tr("Download"), textColor, backgroundColor, callback:VOICE_DOWNLOAD_CALLBACK});
        voiceDownload.buttons.clear();
        voiceDownload.buttons.set(key, button);
        return button;
    }
    function voiceDownloadMessage(message, source) {
        if (!message || message.ctaButton || !voiceDownloadAttachment(source)) return message;
        const button = voiceDownloadButton();
        if (!button) return message;
        const channelId = String(message.channelId || source.channel_id || source.channelId || ""), id = String(message.id || source.id || "");
        if (channelId && id) {
            let ids = voiceDownload.shown.get(channelId);
            if (!ids) { if (voiceDownload.shown.size > 20) voiceDownload.shown.clear(); voiceDownload.shown.set(channelId, ids = new Set()); }
            if (ids.size < 200) ids.add(id);
        }
        return cloneRecord(message, {ctaButton:button});
    }
    function voiceDownloadTap(event) {
        if (!enabled("voiceDownload")) return false;
        patchHit("voiceDownload");
        let data = event && event.nativeEvent;
        if (!data || data.callback == null) {
            const read = inspectedExport(11950, "getNativeSyntheticEventData");
            try { data = typeof read === "function" ? read(event) : data; } catch (_) { void _; }
        }
        if (!data || data.callback !== VOICE_DOWNLOAD_CALLBACK) return false;
        const store = msgStore || (msgStore = inspectedExport(6168, "default"));
        let message = null;
        try { message = store && typeof store.getMessage === "function" ? store.getMessage(String(data.channelId), String(data.messageId)) : null; } catch (_) { void _; }
        voiceDownloadSave(voiceDownloadAttachment(message), String(data.messageId));
        return true;
    }
    function voiceDownloadName(file) {
        const name = typeof file.filename === "string" && file.filename ? file.filename : "voice-message.ogg";
        return /\.[a-z0-9]{2,4}$/i.test(name) ? name : name + ".ogg";
    }
    function voiceDownloadSave(file, id) {
        const ui = reviewUI(), icon = bcIcon(5973, "DownloadIcon");
        if (!file) { showToast(ui, "bettercord-voice-download", tr("Couldn't download the voice message."), icon); return; }
        if (voiceDownload.busy.has(id)) return;
        const media = inspectedExport(1445, "default");
        if (!media || typeof media.downloadMediaAssetWithContentType !== "function") { showToast(ui, "bettercord-voice-download", tr("Couldn't download the voice message."), icon); return; }
        haptic("IMPACT_LIGHT");
        voiceDownload.busy.add(id);
        showToast(ui, "bettercord-voice-download", tr("Downloading voice message…"), icon);
        const done = ok => {
            voiceDownload.busy.delete(id);
            showToast(ui, "bettercord-voice-download", ok ? tr("Saved to Downloads as {name}", {name:voiceDownloadName(file)}) : tr("Couldn't download the voice message."), icon);
        };
        Promise.resolve().then(() => media.downloadMediaAssetWithContentType(file.url, 0, file.content_type || file.contentType || "audio/ogg"))
            .then(() => done(true), () => done(false));
    }
    // Clone emojis and stickers (#125, after ExpressionCloner): tapping a custom emoji or a server sticker in chat opens
    // Discord's own sheet for it (MessageEmojiActionSheet 9839, StickerDetailActionSheet 10078); Bettercord adds one button at
    // its bottom, "Add to a server". It opens a sheet listing only the servers where you can add expressions
    // (CREATE_GUILD_EXPRESSIONS or MANAGE_GUILD_EXPRESSIONS), each with how many free slots it has, and a name you can
    // change first. The upload goes through Discord's own action creators (EmojiActionCreators.uploadEmoji 9845,
    // StickersActionCreators.createGuildSticker 10058), so its stores update and errors come back the usual way.
    const CLONE_SHEET = "BettercordCloneExpression";
    function cloneName(text, sticker) {
        const raw = String(text || "").replace(/^:|:$/g, "");
        if (sticker) return raw.replace(/\s+/g, " ").trim().slice(0, 30) || "sticker";
        const clean = raw.replace(/[^\w]/g, "_").replace(/_+/g, "_").slice(0, 32);
        return clean.length >= 2 ? clean : "emoji";
    }
    // Servers you can add it to, with their free slots for this kind of expression.
    function cloneTargets(kind, animated) {
        const guildStore = inspectedExport(5115, "default"), perms = permissions || inspectedExport(5176, "default");
        const P = inspectedExport(1082, "Permissions");
        if (!guildStore || !perms || !P) return [];
        let guilds = {};
        try { guilds = guildStore.getGuilds() || {}; } catch (_) { void _; }
        const emojiStore = inspectedExport(6118, "default"), stickerStore = inspectedExport(6159, "default");
        const maxEmoji = inspectedExport(8515, "getMaxEmojiSlots"), maxStickers = inspectedExport(8515, "getTotalStickerCountForTier");
        const out = [];
        Object.keys(guilds).forEach(id => {
            const guild = guilds[id];
            let allowed = false;
            try { allowed = (P.CREATE_GUILD_EXPRESSIONS != null && perms.can(P.CREATE_GUILD_EXPRESSIONS, guild)) || (P.MANAGE_GUILD_EXPRESSIONS != null && perms.can(P.MANAGE_GUILD_EXPRESSIONS, guild)); } catch (_) { void _; }
            if (!allowed) return;
            let used = 0, max = 0;
            try {
                if (kind === "emoji") {
                    const list = emojiStore && typeof emojiStore.getGuildEmoji === "function" ? emojiStore.getGuildEmoji(id) || [] : [];
                    used = list.filter(e => e && !!e.animated === !!animated).length;
                    max = typeof maxEmoji === "function" ? maxEmoji(guild) : 50;
                } else {
                    const list = stickerStore && typeof stickerStore.getStickersByGuildId === "function" ? stickerStore.getStickersByGuildId(id) || [] : [];
                    used = list.length;
                    max = typeof maxStickers === "function" ? maxStickers(guild.premiumTier || 0) : 5;
                }
            } catch (_) { void _; }
            out.push({id, guild, name:guild.name || id, free:Math.max(0, (Number(max) || 0) - used), max:Number(max) || 0});
        });
        return out.sort((a, b) => (b.free > 0) - (a.free > 0) || a.name.localeCompare(b.name));
    }
    function cloneDataUri(url, type) {
        return fetchWithTimeout(url, undefined, 15000, "Expression fetch timed out").then(response => {
            if (!response.ok) throw new Error("HTTP " + response.status);
            return response.blob();
        }).then(blob => new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = () => resolve(String(reader.result).replace(/^data:[^;,]*/, "data:" + type));
            reader.onerror = () => reject(new Error("read"));
            reader.readAsDataURL(blob);
        }));
    }
    function cloneError(error) {
        const body = error && error.body, text = body && (body.message || body.errors && JSON.stringify(body.errors));
        return typeof text === "string" && text ? text.slice(0, 160) : tr("Try again in a moment.");
    }
    function cloneUpload(item, guildId, name) {
        if (item.kind === "emoji") {
            const upload = inspectedExport(11169, "uploadEmoji");
            if (typeof upload !== "function") return Promise.reject(new Error("unavailable"));
            return cloneDataUri(item.url, item.animated ? "image/gif" : "image/png").then(image => upload({guildId, image, name, roles:[]}));
        }
        const create = inspectedExport(11226, "createGuildSticker");
        if (typeof create !== "function") return Promise.reject(new Error("unavailable"));
        return Promise.resolve(create({guildId, name, tags:item.tags || name, description:item.description || "", uri:item.url, mimeType:item.mimeType, platform:"mobile"}));
    }
    function CloneSheet(props) {
        useSettings("cloneExpressions");
        useLanguage();
        const ui = reviewUI(), item = props.item, Group = ui.TableRowGroup || RN.View, Text = inspectedExport(5762, "Text");
        const [name, setName] = React.useState(item.name), [busy, setBusy] = React.useState(""), targets = React.useMemo(() => cloneTargets(item.kind, item.animated), []);
        const iconUrl = inspectedExport(1416, "default");
        const pick = target => {
            if (busy || !target.free) return;
            const clean = cloneName(name, item.kind === "sticker");
            haptic("IMPACT_LIGHT"); setBusy(target.id);
            cloneUpload(item, target.id, clean).then(() => {
                hideReviewSheet(ui, CLONE_SHEET);
                showToast(ui, "bettercord-clone", tr("Added to {server}", {server:target.name}), bcIcon(7683, "CircleCheckIcon"));
            }, error => {
                setBusy("");
                showToast(ui, "bettercord-clone", tr("Couldn't add it: {reason}", {reason:cloneError(error)}), bcIcon(6980, "CircleXIcon"));
            });
        };
        const preview = el(RN.View, {style:{alignItems:"center", gap:8, paddingTop:4}},
            el(RN.Image, {source:{uri:item.url}, style:{width:item.kind === "sticker" ? 96 : 56, height:item.kind === "sticker" ? 96 : 56}, resizeMode:"contain"}),
            Text ? el(Text, {variant:"text-sm/medium", color:"text-muted"}, item.kind === "sticker" ? tr("Sticker") : item.animated ? tr("Animated emoji") : tr("Emoji")) : null);
        const nameField = ui.TextInput ? el(ui.TextInput, {label:tr("Name"), value:name, onChange:setName, maxLength:item.kind === "sticker" ? 30 : 32, autoCorrect:false, isClearable:true}) : null;
        const rows = targets.map(target => {
            let src = null;
            try { const uri = iconUrl && iconUrl.getGuildIconURL({id:target.id, icon:target.guild.icon, size:64}); src = uri ? {uri} : null; } catch (_) { void _; }
            const icon = el(RN.View, {style:{width:32, height:32, borderRadius:12, overflow:"hidden", alignItems:"center", justifyContent:"center", backgroundColor:"#5865f233"}},
                src ? el(RN.Image, {source:src, style:{width:32, height:32}}) : el(RN.Text, {style:{color:"#ffffff", fontWeight:"700", fontSize:12}}, target.name.split(/\s+/).map(w => w[0]).join("").slice(0, 3)));
            const sub = !target.free ? tr("No free slots") : busy === target.id ? tr("Adding…") : pl(target.free, "{n} free slot", "{n} free slots");
            return ui.TableRow ? el(ui.TableRow, {key:target.id, label:target.name, subLabel:sub, icon, disabled:!target.free || !!busy && busy !== target.id, arrow:!!target.free, onPress:() => pick(target)}) : null;
        });
        const empty = statusCard("empty", item.kind === "sticker" ? "You can't add stickers to any of your servers. You need the Create Expressions permission." :
            "You can't add emojis to any of your servers. You need the Create Expressions permission.", {title:tr("No servers to add it to"), IconComponent:bcIcon(10799, "ServerIcon")});
        const Sheet = ui.ActionSheet || RN.View;
        return el(Sheet, {startExpanded:true},
            ui.Header ? el(ui.Header, {title:tr("Add to a server"), trailing:ui.Close ? el(ui.Close, {onPress:() => hideReviewSheet(ui, CLONE_SHEET)}) : undefined}) : null,
            el(RN.View, {style:{paddingHorizontal:16, paddingBottom:24, gap:16}},
                preview, targets.length ? nameField : null,
                targets.length ? el(Group, {title:tr("Your servers")}, rows) : empty));
    }
    function cloneOpen(item) {
        const ui = reviewUI();
        if (!enabled("cloneExpressions") || typeof ui.showSheet !== "function") return;
        patchHit("cloneExpressions");
        haptic("SELECTION");
        try { ui.showSheet({key:CLONE_SHEET, content:el(CloneSheet, {item}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    // The button at the bottom of Discord's sheet, in its own secondary style.
    // A component of its own, so it follows Bettercord's language inside Discord's sheet.
    function CloneButton({item}) {
        useLanguage();
        useSettings("cloneExpressions");
        useSettings("saveExpressions");
        const Button = inspectedExport(5776, "Button");
        const showClone = features.cloneExpressions && enabled("cloneExpressions") && item.canClone !== false;
        const showSave = features.saveExpressions && enabled("saveExpressions") && !!item.url;
        if (!Button || (!showClone && !showSave)) return null;
        return el(RN.View, {style:{paddingHorizontal:16, paddingTop:12, paddingBottom:8, gap:8}},
            showClone ? el(Button, {key:"clone", text:tr("Add to a server"), variant:"secondary", size:"md", grow:true, onPress:() => cloneOpen(item)}) : null,
            showSave ? el(RN.View, {key:"save-row", style:{flexDirection:"row", gap:8}},
                el(Button, {key:"dl", text:tr("Save to phone"), variant:"primary", size:"md", grow:true, onPress:() => saveMediaDownload(item.kind === "sticker" ? "Sticker saved" : "Emoji saved", item.url, "saveExpressions")}),
                el(Button, {key:"copy", text:tr("Copy link"), variant:"secondary", size:"md", grow:true, onPress:() => { patchHit("saveExpressions"); saveMediaCopyUrl("Expression link copied", item.url); }})) : null);
    }
    function cloneButton(item) { return el(CloneButton, {key:"bettercord-clone", item}); }
    function cloneIntoSheet(tree, item, inner) {
        if (!tree || !item || !React) return tree;
        let added = false;
        const next = cloneTree(tree, (node, nodeProps) => {
            if (added || nodeProps.startExpanded === undefined) return nodeProps;
            added = true;
            const kids = Array.isArray(nodeProps.children) ? nodeProps.children : [nodeProps.children];
            return cloneRecord(nodeProps, {children:kids.concat([cloneButton(item)])});
        }, 0, () => added);
        return added || inner ? next : cloneIntoInner(tree, item);
    }
    // MessageEmojiActionSheet doesn't draw the sheet itself: it returns MessageCustomEmojiActionSheet (or the standard
    // one), a component of its own, so the sheet wasn't in its tree and custom emojis never got the button (#145; the
    // sticker sheet draws its own, which is why stickers had it). That inner component is swapped for one that draws it
    // and then adds the button to what it drew. One stable wrapper per component, so React keeps its state.
    const cloneInnerTypes = new WeakMap();
    function cloneIntoInner(tree, item) {
        const type = tree && typeof tree === "object" && !Array.isArray(tree) ? tree.type : null;
        const memo = type && typeof type === "object" && typeof type.type === "function" ? type : null, render = memo ? memo.type : type;
        if (typeof render !== "function" || render.prototype && render.prototype.isReactComponent) return tree;
        let wrapped = cloneInnerTypes.get(render);
        if (!wrapped) {
            wrapped = function BettercordCloneSheet(props) {
                const inner = Object.assign({}, props), next = inner.bettercordCloneItem;
                delete inner.bettercordCloneItem;
                const out = render(inner);
                // Discord's BottomSheet is itself a function component, so what the inner sheet drew is always searched (the
                // first version skipped any element whose type was a function, which is every sheet, and the button never
                // showed). inner=true stops it from wrapping a second level.
                return next && out && typeof out === "object" ? cloneIntoSheet(out, next, true) : out;
            };
            if (render.displayName || render.name) wrapped.displayName = render.displayName || render.name;
            cloneInnerTypes.set(render, wrapped);
        }
        return React.createElement(wrapped, cloneRecord(tree.props, {key:tree.key, ref:tree.ref || undefined, bettercordCloneItem:item}));
    }
    function cloneEmojiSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], node = props && props.emojiNode;
        const cloneOn = features.cloneExpressions && enabled("cloneExpressions");
        const saveOn = features.saveExpressions && enabled("saveExpressions");
        if ((!cloneOn && !saveOn) || !node || !node.id || !/^\d{17,20}$/.test(String(node.id))) return tree;
        const store = inspectedExport(6118, "default");
        let custom = null;
        try { custom = store && typeof store.getCustomEmojiById === "function" ? store.getCustomEmojiById(String(node.id)) : null; } catch (_) { void _; }
        const animated = !!(custom && custom.animated) || /\.gif|animated=true/.test(String(node.src || ""));
        return cloneIntoSheet(tree, {kind:"emoji", id:String(node.id), animated, canClone:true, name:cloneName(custom && custom.name || node.alt || "emoji"),
            url:"https://cdn.discordapp.com/emojis/" + node.id + (animated ? ".gif?size=512&quality=lossless" : ".png?size=512&quality=lossless")});
    }
    function cloneStickerSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], shown = props && (props.renderableSticker || props.sticker);
        const cloneOn = features.cloneExpressions && enabled("cloneExpressions");
        const saveOn = features.saveExpressions && enabled("saveExpressions");
        if ((!cloneOn && !saveOn) || !shown || !shown.id) return tree;
        const store = inspectedExport(6159, "default");
        let sticker = shown;
        try { sticker = store && typeof store.getStickerById === "function" && store.getStickerById(String(shown.id)) || shown; } catch (_) { void _; }
        const format = Number(sticker.format_type != null ? sticker.format_type : sticker.formatType);
        // Lottie stickers (3) only exist in Discord's own packs; servers can't upload them, though users can still copy the JSON link.
        const canClone = !(format === 3 || !sticker.guild_id && sticker.pack_id);
        if (!canClone && !saveOn) return tree;
        const gif = format === 4, lottie = format === 3;
        const url = lottie ? ("https://cdn.discordapp.com/stickers/" + sticker.id + ".json") :
            (gif ? "https://media.discordapp.net/stickers/" : "https://cdn.discordapp.com/stickers/") + sticker.id + (gif ? ".gif?size=512" : ".png?size=512");
        return cloneIntoSheet(tree, {kind:"sticker", id:String(sticker.id), canClone, name:cloneName(sticker.name, true), tags:sticker.tags || "", description:sticker.description || "",
            mimeType:gif ? "image/gif" : "image/png", url});
    }
    function AlwaysTrustSettings() {
        useSettings("alwaysTrust");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("alwaysTrust"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const Icon = bcIcon(10895, "ShieldIcon");
        const any = !!(settings.alwaysTrustLinks || settings.alwaysTrustFiles);
        const groups = [
            !on ? offCard("status", Icon, "alwaysTrust") : !any ? statusCard("status", "Turn on at least one option below.", {IconComponent:Icon}) : null,
            el(Group, {key:"what", title:tr("Skip the warning for")},
                switchRow(Switch, "alwaysTrustLinks", "Links", "No \"Leaving Discord\" before opening links to other sites.", rowIcon(12505, "LinkExternalSmallIcon")),
                switchRow(Switch, "alwaysTrustFiles", "Downloads", "No \"potentially dangerous download\" before opening files.", rowIcon(5973, "DownloadIcon"))),
            footnote("note", "Links Discord knows are harmful stay blocked.")];
        return settingsBody(ui, groups);
    }
    // Leave group DMs silently (based on SilentLeave by coder.gg): Discord's own closePrivateChannel (ChannelActionCreators
    // 7290) takes (channelId, navigate, silent) and sends DELETE /channels/<id>?silent=true when silent is set, the way its
    // "leave without telling anyone" path for a blocked member does. Bettercord sets it for group DMs (type 3) only; a plain DM
    // close has no message to hide. Every way of leaving goes through it: the channel menu, the chat header and /leave.
    function silentLeaveClose(orig, self, args) {
        if (!enabled("silentLeave") || !args.length) return orig.apply(self, args);
        let channel = null;
        try { const store = channelStore || inspectedExport(5093, "default"); channel = store && typeof store.getChannel === "function" ? store.getChannel(args[0]) : null; } catch (_) { channel = null; }
        if (!channel || channel.type !== 3) return orig.apply(self, args);
        const next = Array.from(args);
        while (next.length < 2) next.push(undefined);
        next[2] = true;
        patchHit("silentLeave");
        return orig.apply(self, next);
    }
    // Preview servers without joining (based on GuildLurk by fshin): Discord's own lurker mode, the one its server discovery
    // uses. joinGuild(id, {lurker:true}) (GuildActionCreators 6377) opens the server as a lurker: you can read it, you're not
    // a member, you aren't in its member list and LurkingStore (4846) drops it when you leave. Discord only allows it for
    // servers with previews on (Discoverable communities); anything else is refused and Bettercord says so. The page keeps the
    // last servers you previewed (guildLurkIds, IDs only) so you can open them again in one tap.
    const GUILD_LURK_MAX = 30;
    function guildLurkText(raw) {
        if (typeof raw !== "string" || raw.length > 1200) return undefined;
        const out = [];
        raw.split(",").forEach(id => { id = id.trim(); if (/^\d{17,20}$/.test(id) && !out.includes(id) && out.length < GUILD_LURK_MAX) out.push(id); });
        return out.join(",");
    }
    function guildLurkList() { return settings.guildLurkIds ? settings.guildLurkIds.split(",") : []; }
    // A server ID, a discord.gg / discord.com/invite link or bare invite code, or a discord.com/channels/<server> link.
    function guildLurkParse(text) {
        const value = String(text || "").trim();
        if (!value) return null;
        if (/^\d{17,20}$/.test(value)) return {id:value};
        const channel = /discord(?:app)?\.com\/channels\/(\d{17,20})/i.exec(value);
        if (channel) return {id:channel[1]};
        const invite = /^(?:https?:\/\/)?(?:www\.|canary\.|ptb\.)?(?:discord(?:app)?\.com\/invite|discord\.gg)\/([A-Za-z0-9-]{2,32})\/?(?:[?#].*)?$/i.exec(value);
        if (invite) return {code:invite[1]};
        return /^[A-Za-z0-9-]{2,32}$/.test(value) ? {code:value} : null;
    }
    function guildLurkGuild(id) {
        const guilds = inspectedExport(5115, "default");
        try { return guilds && typeof guilds.getGuild === "function" ? guilds.getGuild(id) || null : null; } catch (_) { return null; }
    }
    function guildLurkIsLurking(id) {
        const lurking = inspectedExport(5177, "default");
        try { return !!(lurking && typeof lurking.isLurking === "function" && lurking.isLurking(id)); } catch (_) { return false; }
    }
    // An invite's server, through Discord's own HTTP client (1297); null when the invite is invalid or expired.
    function guildLurkInvite(code) {
        const http = inspectedExport(1287, "HTTP");
        if (!http || typeof http.get !== "function") return Promise.resolve(null);
        return Promise.resolve().then(() => http.get({url:"/invites/" + encodeURIComponent(code)})).then(response => {
            const body = response && response.body, id = body && (body.guild && body.guild.id || body.guild_id);
            return typeof id === "string" && /^\d{17,20}$/.test(id) ? id : null;
        }, () => null);
    }
    // Closes Settings (like starting removal mode) and opens the server.
    function guildLurkGo(id) {
        try {
            const ref = inspectedExport(5416, "getRootNavigationRef"), nav = ref && ref();
            const state = nav && typeof nav.getRootState === "function" ? nav.getRootState() : null, route = state && state.routes && state.routes[state.index];
            if (route && /settings/i.test(String(route.name))) nav.dispatch({type:"POP", payload:{count:1}, target:state.key});
        } catch (_) { void _; }
        later(() => {
            try {
                const actions = inspectedExport(6635, "default");
                if (actions && typeof actions.transitionToGuildSync === "function") actions.transitionToGuildSync(id);
                else { const go = inspectedExport(1099, "transitionToGuild"); if (typeof go === "function") go(id); }
            } catch (_) { void _; }
        }, 0);
    }
    // joinGuild's promise settles when the HTTP call returns, but the server itself arrives a moment later over the
    // gateway (GUILD_CREATE). Opening it before then landed on an empty screen, so this waits (up to 6 s) until Discord
    // has the server or lists it as one you're previewing. The original plugin waited a fixed 100 ms.
    function guildLurkReady(id) {
        return new Promise(resolve => {
            const start = Date.now();
            const check = () => {
                if (guildLurkGuild(id) || guildLurkIsLurking(id)) { resolve(true); return; }
                if (Date.now() - start > 6000) { resolve(false); return; }
                later(check, 150);
            };
            check();
        });
    }
    function guildLurkRemember(id) { setSetting("guildLurkIds", [id].concat(guildLurkList().filter(other => other !== id)).join(",")); }
    function guildLurkForget(id) { haptic("SELECTION"); animateLayout(); setSetting("guildLurkIds", guildLurkList().filter(other => other !== id).join(",")); }
    function guildLurkOpen(target) {
        const ui = reviewUI(), info = bcIcon(5975, "CircleInformationIcon");
        if (!enabled("guildLurk") || !target) return Promise.resolve(false);
        haptic("SELECTION");
        return Promise.resolve(target.id || guildLurkInvite(target.code)).then(id => {
            if (!id) { reviewToast(ui, "That invite doesn't work", info); return false; }
            // Already a member, or already previewing it: just open it.
            if (guildLurkGuild(id) || guildLurkIsLurking(id)) { guildLurkRemember(id); guildLurkGo(id); return true; }
            return guildLurkJoin(id).then(done => done ? guildLurkReady(id).then(() => { guildLurkGo(id); return true; }) : false);
        }).catch(() => { reviewToast(ui, "This server doesn't allow previews", info); return false; });
    }
    // Joins as a lurker (Discord's own joinGuild with lurker:true), remembers the server, and says so when Discord refuses.
    function guildLurkJoin(id) {
        const ui = reviewUI(), info = bcIcon(5975, "CircleInformationIcon");
        if (!enabled("guildLurk")) return Promise.resolve(false);
        if (guildLurkGuild(id) || guildLurkIsLurking(id)) { guildLurkRemember(id); return Promise.resolve(true); }
        const actions = inspectedExport(6635, "default");
        if (!actions || typeof actions.joinGuild !== "function") { reviewToast(ui, "This server doesn't allow previews", info); return Promise.resolve(false); }
        haptic("SELECTION");
        return Promise.resolve().then(() => actions.joinGuild(id, {lurker:true})).then(() => { guildLurkRemember(id); return true; },
            () => { reviewToast(ui, "This server doesn't allow previews", info); return false; });
    }
    // The join screen of an invite (InviteDetails 13422) draws Accept and Decline in Discord's ButtonGroup (6214). Bettercord adds
    // a Preview button there, made with Discord's own Button (5479) at the same size as Accept, for servers that allow
    // previews (PREVIEW_ENABLED or DISCOVERABLE in the invite's guild features). It opens the server as a lurker, closes the
    // invite screen and takes you there. Not shown when you're already a member or the invite was accepted.
    function invitePreviewable(invite) {
        const guild = invite && invite.guild, id = guild && guild.id;
        if (typeof id !== "string" || !/^\d{17,20}$/.test(id) || invite.state === "ACCEPTED" || invite.state === "ACCEPTING") return null;
        const list = guild.features;
        const features = Array.isArray(list) ? list : list && typeof list.has === "function" ? Array.from(list) : null;
        return !features || features.includes("PREVIEW_ENABLED") || features.includes("DISCOVERABLE") ? id : null;
    }
    function InvitePreviewButton(props) {
        const [busy, setBusy] = React.useState(false);
        const Button = inspectedExport(5776, "Button");
        if (!Button) return null;
        const press = () => {
            if (busy) return;
            setBusy(true);
            guildLurkJoin(props.guildId).then(done => done ? guildLurkReady(props.guildId).then(() => true) : false).then(done => {
                setBusy(false);
                if (!done) return;
                try { if (typeof props.onClose === "function") props.onClose(); } catch (_) { void _; }
                guildLurkGo(props.guildId);
            });
        };
        // Text only, like Accept and No Thanks next to it. An icon component here isn't drawn (Discord's Button takes an asset
        // source or an element), but its empty slot pushed "Preview" about 20 dp right of center (#145).
        return el(Button, {variant:"secondary", size:props.size || "lg", text:tr("Preview"), accessibilityLabel:tr("Preview servers without joining"),
            onPress:press, loading:busy, disabled:busy});
    }
    function invitePreviewDetails(orig, self, args) {
        const result = orig.apply(self, args), props = args[0];
        if (!enabled("guildLurk") || !React || !props || props.isGuildMember || props.isRegistration) return result;
        patchHit("guildLurk");
        const guildId = invitePreviewable(props.invite), Group = inspectedExport(6092, "ButtonGroup");
        if (!guildId || !Group || !result) return result;
        let added = false;
        return cloneTree(result, (node, nodeProps) => {
            if (added || node.type !== Group) return nodeProps;
            const kids = React.Children.toArray(nodeProps.children);
            if (!kids.length) return nodeProps;
            added = true;
            const first = kids[0] && kids[0].props || {};
            kids.splice(1, 0, el(InvitePreviewButton, {key:"bettercord-preview", guildId, size:first.size, onClose:props.onPressClose}));
            return cloneRecord(nodeProps, {children:kids});
        }, 0, () => added);
    }
    function GuildLurkSettings() {
        useSettings("guildLurk");
        useLanguage();
        const [draft, setDraft] = React.useState(""), [busy, setBusy] = React.useState(false);
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("guildLurk"), Group = ui.TableRowGroup || RN.View, Row = ui.TableRow;
        const Press = RN.Pressable || RN.TouchableOpacity || RN.View, Remove = bcIcon(6941, "XSmallIcon");
        const target = guildLurkParse(draft);
        const open = next => {
            if (!on || !next || busy) return;
            setBusy(true);
            guildLurkOpen(next).then(done => { setBusy(false); if (done) setDraft(""); });
        };
        const rows = Row ? guildLurkList().map(id => {
            const guild = guildLurkGuild(id), name = guild && guild.name ? String(guild.name) : "";
            return el(Row, {key:id, label:name || id, subLabel:name ? id : tr("Not loaded yet"), disabled:!on || busy, onPress:() => open({id}),
                trailing:el(Press, {onPress:() => guildLurkForget(id), disabled:!on, hitSlop:12, accessibilityRole:"button",
                    accessibilityLabel:tr("Remove: {name}", {name:name || id})}, el(Remove, {size:"sm"}))});
        }) : [];
        const groups = [
            on ? null : offCard("status", bcIcon(6986, "EyeIcon"), "guildLurk"),
            el(RN.View, {key:"open", style:{gap:8}}, groupTitle("title", "Preview a server"),
                el(RN.View, {style:{paddingHorizontal:4}}, inputWithButton(ui, "input", {value:draft, placeholder:tr("Server ID or invite link"), autoCapitalize:"none", autoCorrect:false,
                    returnKeyType:"go", onSubmitEditing:() => open(target), editable:on && !busy, isDisabled:!on || busy}, text => setDraft(String(text || "")), "Preview", () => open(target), !on || !target || busy))),
            rows.length ? el(Group, {key:"saved", title:tr("Previewed servers")}, rows) : null,
            footnote("note", "Only servers that allow previews, like Discoverable communities, open this way. You won't show in the member list, and you join to send messages.")];
        return settingsBody(ui, groups);
    }
    // Silent edit, Silent delete and Local edit (issues #46 and #129, based on the Silent Edit, Silentdeletee and localedit
    // plugins). Silent edit sends the edited text as a new message and deletes the old one, so nothing says "(edited)";
    // that only makes sense for the newest message in a chat, which is the one the new message lands right under.
    // Silent delete blanks your message first, so a message logger that reads the edit, not the delete, sees nothing.
    // Local edit changes how one message reads on this phone only: the row is drawn from a copy with your text.
    const silentRemoving = new Set();
    // Gateway deletes caused by these two aren't kept by Keep deleted messages: they were meant to vanish.
    function silentRemovingKey(key) { silentRemoving.add(key); later(() => silentRemoving.delete(key), 20000, false); }
    function httpCall(method, request) {
        const http = inspectedExport(1287, "HTTP"), send = http && http[method];
        if (typeof send !== "function") return Promise.reject(new Error("Discord's network client isn't ready"));
        return Promise.resolve().then(() => send.call(http, request));
    }
    function ownMessage(message) {
        const me = currentUser(), author = message && message.author;
        return !!(me && author && author.id === me.id);
    }
    function silentNonce() { return String(Math.floor((Date.now() - 1420070400000) * 4194304)); }
    // Why an edit can't be silent, or "" when it can.
    function silentEditBlocker(channelId, message, content) {
        if (!message || !message.id || !ownMessage(message)) return "mine";
        if (message.type !== 0 && message.type !== 19) return "kind";
        if (content === message.content) return "same";
        if (message.poll || Array.isArray(message.components) && message.components.length || Array.isArray(message.stickerItems) && message.stickerItems.length ||
            Array.isArray(message.messageSnapshots) && message.messageSnapshots.length) return "files";
        if (Array.isArray(message.attachments) && message.attachments.length) return "files";
        let list = null;
        try { list = msgStore && typeof msgStore.getMessages === "function" ? msgStore.getMessages(channelId) : null; } catch (_) { list = null; }
        const last = list && typeof list.last === "function" ? list.last() : null;
        if (!last || String(last.id) !== String(message.id) || list.hasMoreAfter) return "latest";
        return "";
    }
    // editMessage(channelId, messageId, {content}): the hook sits under the other edit hooks, so it gets their final text.
    function silentEdit(orig, self, args) {
        if (!enabled("silentEdit")) return orig.apply(self, args);
        patchHit("silentEdit");
        const edit = args[2], channelId = String(args[0]), messageId = String(args[1]);
        const content = edit && typeof edit.content === "string" ? edit.content : null;
        if (content === null || !content.trim() || content.length > 2000) return orig.apply(self, args);
        let message = null;
        try { message = msgStore && typeof msgStore.getMessage === "function" ? msgStore.getMessage(channelId, messageId) : null; } catch (_) { message = null; }
        const blocker = silentEditBlocker(channelId, message, content);
        if (blocker) {
            if (settings.silentEditNotice && (blocker === "latest" || blocker === "files")) later(() => reviewToast(reviewUI(),
                blocker === "latest" ? "Edited the normal way: only your latest message can be edited silently" :
                    "Edited the normal way: a message with files can't be edited silently", bcIcon(10051, "PencilIcon")), 0);
            return orig.apply(self, args);
        }
        const body = {content, tts:false, nonce:silentNonce(), allowed_mentions:{parse:[], replied_user:false}};
        const flags = Number(message.flags) & (4 | 4096);
        if (flags) body.flags = flags;
        const reference = message.messageReference || message.message_reference;
        const quoted = reference && (reference.message_id || reference.messageId);
        if (quoted) body.message_reference = {message_id:String(quoted), channel_id:String(reference.channel_id || reference.channelId || channelId),
            guild_id:reference.guild_id || reference.guildId || undefined};
        return httpCall("post", {url:"/channels/" + channelId + "/messages", body}).then(response => {
            silentRemovingKey(deletedKey(channelId, messageId));
            return httpCall("del", {url:"/channels/" + channelId + "/messages/" + messageId}).then(() => response, () => response);
        }, () => orig.apply(self, args));
    }
    // deleteMessage(channelId, messageId): your own message is made blank, then deleted a moment later.
    function silentDelete(orig, self, args) {
        if (!enabled("silentDelete")) return orig.apply(self, args);
        patchHit("silentDelete");
        const channelId = String(args[0]), messageId = String(args[1]), key = deletedKey(channelId, messageId);
        let channel = null;
        if (!settings.silentDeleteDms) {
            try { channel = channelStore && typeof channelStore.getChannel === "function" ? channelStore.getChannel(channelId) : null; } catch (_) { void _; }
            if (channel && (channel.type === 1 || channel.type === 3 || typeof channel.isPrivate === "function" && channel.isPrivate())) return orig.apply(self, args);
        }
        let message = null;
        try { message = msgStore && typeof msgStore.getMessage === "function" ? msgStore.getMessage(channelId, messageId) : null; } catch (_) { message = null; }
        if (!message || !ownMessage(message) || features.noDelete && deleted.has(key) || message.type !== 0 && message.type !== 19) return orig.apply(self, args);
        silentRemovingKey(key);
        const url = "/channels/" + channelId + "/messages/" + messageId;
        return httpCall("patch", {url, body:{content:"\u200b", embeds:[], attachments:[]}}).then(() => null, () => null).then(() =>
            new Promise(resolve => later(() => resolve(orig.apply(self, args)), 350)));
    }
    function SilentDeleteSettings() {
        useSettings("silentDelete");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("silentDelete"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            riskCard("risk", "Edits your message to blank before deleting it, creating extra rapid API calls for every delete."),
            on ? null : offCard("status", bcIcon(5978, "TrashIcon"), "silentDelete"),
            el(Group, {key:"opts", title:tr("Where")},
                switchRow(Switch, "silentDeleteDms", "Also in DMs", "Blank your own message in DMs and group DMs before deleting it.", rowIcon(6796, "ChatIcon"))),
            footnote("note", "Blanks your own text messages before deleting them so message loggers in servers keep nothing.")]);
    }
    // Channel, thread and post menus are a thin component (channelId, onClose) that renders the real sheet one level down, so
    // the rows only exist in that inner component's output. rowsFor(tree, props) adds rows to a tree that has them; when the
    // tree is just the inner element, it is swapped for a twin that renders the original and then adds the rows.
    function sheetInnerHook(rowsFor) {
        const types = new WeakMap();
        function sheetInner(orig, self, args) {
            const tree = orig.apply(self, args);
            if (!React || !tree || typeof tree !== "object") return tree;
            let direct = tree;
            try { direct = rowsFor(tree, args[0]); } catch (_) { direct = tree; }
            if (direct !== tree) return direct;
            const type = tree.type, props = tree.props;
            if (typeof type !== "function" || !props || !(props.channel || props.thread || props.channelId)) return tree;
            let twin = types.get(type);
            if (!twin) {
                twin = function SheetInner(innerProps) {
                    const out = type.apply(this, arguments);
                    try { return rowsFor(out, innerProps); } catch (_) { return out; }
                };
                if (type.displayName || type.name) twin.displayName = type.displayName || type.name;
                types.set(type, twin);
            }
            return React.createElement(twin, tree.key == null ? props : cloneRecord(props, {key:tree.key}));
        }
        sheetInner._rowsFor = rowsFor;
        return sheetInner;
    }
    function sheetInnerPipeline(ops) {
        const steps = ops.map(op => op && typeof op._rowsFor === "function" ? op._rowsFor : (typeof op === "function" ? (tree, props) => op(() => tree, null, [props]) : null)).filter(Boolean);
        return sheetInnerHook(function (tree, props) {
            let cur = tree;
            for (let i = 0; i < steps.length; i++) {
                try { cur = steps[i](cur, props) || cur; } catch (e) { recordRuntimeError("sheetPipe:" + i, e); }
            }
            return cur;
        });
    }
    function composeAfterHooks(ops) {
        return function composedMenuHook(orig, self, args) {
            let cur = orig.apply(self, args);
            for (let i = 0; i < ops.length; i++) {
                const fn = ops[i];
                if (typeof fn !== "function") continue;
                try { cur = fn(() => cur, self, args); } catch (e) { recordRuntimeError("menuPipe:" + (fn.name || i), e); }
            }
            return cur;
        };
    }
    function composeMethodPipeline(tag, ops) {
        return function composedMethodHook(orig, self, args) {
            function step(i, curArgs) {
                while (i >= 0) {
                    const fn = ops[i--];
                    if (typeof fn !== "function") continue;
                    let calledNext = false;
                    const nextIdx = i;
                    try {
                        return fn(function () {
                            calledNext = true;
                            return step(nextIdx, arguments);
                        }, self, curArgs);
                    } catch (e) {
                        recordRuntimeError(tag + ":" + (fn.name || (nextIdx + 1)), e);
                        if (calledNext) throw e;
                    }
                }
                return orig.apply(self, curArgs);
            }
            return step(ops.length - 1, args);
        };
    }
    // One new row in a message's hold menu (LongPressMessageActionSheet 12633), styled like Discord's own rows.
    function sheetAddRow(tree, props, key, label, IconComponent, onPress, sheetKey, variant) {
        let added = false;
        return cloneTree(tree, function (node, nodeProps) {
            if (added || !Array.isArray(nodeProps.children)) return nodeProps;
            const rows = nodeProps.children.filter(child => child && child.props && typeof child.props.label === "string" && typeof child.props.onPress === "function");
            if (!rows.length || nodeProps.children.some(child => child && child.key === key)) return nodeProps;
            added = true;
            const template = rows[rows.length - 1], icon = template.props.icon;
            const row = React.cloneElement(template, {key, label, arrow:false, variant:variant, disabled:false,
                trailing:undefined, subLabel:undefined, badge:undefined, hint:undefined,
                icon:icon && icon.props && "IconComponent" in icon.props ? React.cloneElement(icon, {IconComponent}) : icon,
                onPress:function () {
                    const sheets = reviewUI().sheets;
                    try { if (sheets && typeof sheets.hideActionSheet === "function") sheets.hideActionSheet(sheetKey || "MessageLongPressActionSheet"); } catch (_) { void _; }
                    if (props && typeof props.onClose === "function") try { props.onClose(); } catch (_) { void _; }
                    later(onPress, 60);
                }});
            const index = nodeProps.children.indexOf(template) + 1;
            return cloneRecord(nodeProps, {children:nodeProps.children.slice(0, index).concat([row], nodeProps.children.slice(index))});
        }, 0, () => added);
    }
    // Shared #17772 server menu helper: args[0] is a guildId string in Discord 352.17.
    function resolveGuildArg(arg) {
        if (arg == null) return null;
        if (typeof arg === "object" && arg.guild && arg.guild.id) return arg.guild;
        if (typeof arg === "object" && arg.id && (arg.name != null || arg.icon !== undefined)) return arg;
        const id = typeof arg === "string" ? arg : String(arg.guildId || arg.id || "");
        if (!/^\d{15,21}$/.test(id)) return null;
        const gStore = inspectedExport(5115, "default");
        return gStore && typeof gStore.getGuild === "function" ? gStore.getGuild(id) : {id};
    }
    // Shared #14283 UserProfileOverflowMenu helper: clones #9793 ContextMenu's items array cleanly.
    function profileMenuAddItem(rendered, markerKey, label, action) {
        const Menu = inspectedExport(10052, "ContextMenu");
        if (!Menu || !React || !rendered) return rendered;
        const item = {label, action:() => later(action, 60)};
        item[markerKey] = true;
        return cloneTree(rendered, (node, nodeProps) => {
            if (node.type !== Menu || !Array.isArray(nodeProps.items)) return nodeProps;
            const flat = nodeProps.items.some(Array.isArray) ? nodeProps.items.flat() : nodeProps.items;
            if (flat.some(entry => entry && entry[markerKey])) return nodeProps;
            const items = nodeProps.items, last = items[items.length - 1];
            const danger = Array.isArray(last) && last.some(entry => entry && (entry.variant === "destructive" || entry.variant === "danger"));
            const grouped = items.some(Array.isArray);
            const next = !grouped ? items.concat([item]) : danger ? items.slice(0, -1).concat([[item], last]) : items.concat([[item]]);
            return cloneRecord(nodeProps, {items:next});
        }, 0);
    }
    const LOCAL_EDIT_MAX = 300, LOCAL_EDIT_TEXT = 4000, LOCAL_EDIT_SHEET = "BettercordLocalEdit";
    // "channel:message" -> the text you gave it, oldest first.
    const localEdits = new Map(), localEditCopies = new WeakMap();
    function localEditLoad(raw) {
        if (!raw || typeof raw !== "object" || Array.isArray(raw)) return;
        Object.keys(raw).slice(-LOCAL_EDIT_MAX).forEach(key => {
            if (/^\d{17,20}:\d{17,20}$/.test(key) && typeof raw[key] === "string" && raw[key].length <= LOCAL_EDIT_TEXT && !localEdits.has(key)) localEdits.set(key, raw[key]);
        });
    }
    function localEditData() { const out = {}; localEdits.forEach((text, key) => { out[key] = text; }); return out; }
    // A copy of an object with one own property replaced, keeping its prototype (message records are classes).
    function copyWith(object, key, value) {
        let copy = null;
        try { copy = Object.create(Object.getPrototypeOf(object), Object.getOwnPropertyDescriptors(object)); }
        catch (_) { const patch = {}; patch[key] = value; return cloneRecord(object, patch); }
        safeDefineProperty(copy, key, {value, enumerable:true, configurable:true, writable:true});
        return copy;
    }
    // generate(row): the row, or a copy whose message reads as you wrote it.
    function localEditRow(row) {
        if (!row || row.rowType !== 1 || !row.message || !localEdits.size || !enabled("localEdit")) return row;
        patchHit("localEdit");
        const message = row.message, key = (message.channel_id || message.channelId) + ":" + message.id, text = localEdits.get(key);
        if (text === undefined) return row;
        const shown = settings.localEditMark ? text + "\n-# " + tr("Edited on this phone") : text;
        let hit = localEditCopies.get(message);
        if (!hit || hit.shown !== shown) { hit = {shown, row:null}; localEditCopies.set(message, hit); }
        if (!hit.row || hit.source !== row) { hit.source = row; hit.row = copyWith(row, "message", copyWith(message, "content", shown)); }
        return hit.row;
    }
    // A row is drawn again only when its message changes, so the message is updated twice, to what it is.
    function localEditRedraw(channelId, id) {
        const d = dispatcher;
        if (typeof d !== "function") return;
        let live = null;
        try { live = msgStore && typeof msgStore.getMessage === "function" ? msgStore.getMessage(channelId, id) : null; } catch (_) { live = null; }
        const content = live && typeof live.content === "string" ? live.content : null;
        if (content === null) return;
        const update = value => { try { d({type:"MESSAGE_UPDATE", message:{id, channel_id:channelId, content:value}}); } catch (_) { void _; } };
        update(content + "\u200b"); later(() => update(content), 80);
    }
    function localEditSet(channelId, id, text) {
        const key = channelId + ":" + id;
        if (text === undefined) localEdits.delete(key);
        else { localEdits.delete(key); if (localEdits.size >= LOCAL_EDIT_MAX) localEdits.delete(localEdits.keys().next().value); localEdits.set(key, text); }
        save(); notify("localEdit"); localEditRedraw(channelId, id);
    }
    function localEditClear() {
        const keys = Array.from(localEdits.keys());
        localEdits.clear(); save(); notify("localEdit");
        keys.forEach(key => { const at = key.indexOf(":"); localEditRedraw(key.slice(0, at), key.slice(at + 1)); });
    }
    function localEditSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("localEdit") || !React || !tree || !message || !message.id) return tree;
        const channelId = String(message.channel_id || message.channelId || props.channel && props.channel.id || "");
        if (!channelId || message.type !== 0 && message.type !== 19) return tree;
        const text = typeof message.content === "string" ? message.content : "";
        if (!text.trim() && !localEdits.has(channelId + ":" + message.id)) return tree;
        const id = String(message.id), name = message.author && (message.author.globalName || message.author.username) || "";
        return sheetAddRow(tree, props, "bettercord-local-edit", tr("Edit locally"), bcIcon(10051, "PencilIcon"),
            () => localEditOpen(channelId, id, text, String(name)));
    }
    function localEditOpen(channelId, id, original, name) {
        const ui = reviewUI();
        if (!enabled("localEdit") || typeof ui.showSheet !== "function") return;
        try { ui.showSheet({key:LOCAL_EDIT_SHEET, content:el(LocalEditSheet, {channelId, id, original, name}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    function LocalEditSheet(props) {
        useSettings("localEdit");
        useLanguage();
        const ui = reviewUI(), Button = inspectedExport(5776, "Button"), key = props.channelId + ":" + props.id;
        const saved = localEdits.get(key), start = saved !== undefined ? saved : props.original;
        const [text, setText] = React.useState(start);
        const changed = text !== start && String(text).trim().length > 0;
        const close = () => hideReviewSheet(ui, LOCAL_EDIT_SHEET);
        const save = () => {
            if (!changed) return;
            haptic("IMPACT_LIGHT");
            const clean = String(text).slice(0, LOCAL_EDIT_TEXT);
            localEditSet(props.channelId, props.id, clean === props.original ? undefined : clean);
            close();
            reviewToast(ui, "Edited on this phone", bcIcon(10051, "PencilIcon"));
        };
        const restore = () => {
            haptic("IMPACT_LIGHT"); localEditSet(props.channelId, props.id, undefined); close();
            reviewToast(ui, "Original message back", bcIcon(17257, "UndoIcon"));
        };
        const button = (id, label, onPress, variant, disabled) => Button ? el(Button, {key:id, text:label, variant, size:"lg", grow:true, disabled:!!disabled, onPress}) : null;
        const header = ui.Header ? el(ui.Header, {title:tr("Edit locally"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const input = ui.TextInput ? el(ui.TextInput, {value:text, onChange:value => setText(String(value == null ? "" : value)), multiline:true, numberOfLines:6, autoFocus:true,
                maxLength:LOCAL_EDIT_TEXT, accessibilityLabel:tr("Message")}) :
            el(RN.TextInput, {value:text, onChangeText:setText, multiline:true, maxLength:LOCAL_EDIT_TEXT, style:{fontSize:16, padding:12, minHeight:120, color:"#f2f3f5"}});
        const body = [props.name ? groupTitle("who", tr("Message from {name}", {name:props.name})) : null, el(RN.View, {key:"input"}, input),
            footnote("note", "Only you see this, on this phone. Nobody else sees the change, and the message stays as it was on Discord."),
            el(RN.View, {key:"buttons", style:{gap:10, paddingTop:4}}, button("save", tr("Save"), save, "primary", !changed),
                saved !== undefined ? button("restore", tr("Restore original"), restore, "secondary") : null)];
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:16}}, body.filter(Boolean)));
    }
    function SilentEditSettings() {
        useSettings("silentEdit");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("silentEdit"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const groups = [
            riskCard("risk", "Re-sends your edited text as a brand-new message and deletes the original, changing the message ID and making extra API calls."),
            on ? null : offCard("status", bcIcon(10051, "PencilIcon"), "silentEdit"),
            statusCard("limit", "Only works when your message is the latest in the chat. Edit an older message and it's edited the normal way, with (edited).",
                {title:tr("Latest message only"), IconComponent:bcIcon(8104, "WarningIcon")}),
            el(Group, {key:"opts", title:tr("When it can't be silent")},
                switchRow(Switch, "silentEditNotice", "Tell me", "A short message says the edit was sent the normal way.", rowIcon(5975, "CircleInformationIcon"))),
            footnote("note", "Bettercord sends your new text as a message and deletes the old one, so it has a new time and loses its reactions. Messages with files, stickers or polls are always edited the normal way.")];
        return settingsBody(ui, groups);
    }
    function LocalEditSettings() {
        useSettings("localEdit");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("localEdit"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow, n = localEdits.size;
        const groups = [
            on ? null : offCard("status", bcIcon(10051, "PencilIcon"), "localEdit"),
            statusCard("count", n ? pl(n, "{n} message reads differently on this phone.", "{n} messages read differently on this phone.") :
                "Hold any message in a chat and tap Edit locally to change how it reads here.", {IconComponent:bcIcon(10051, "PencilIcon")}),
            el(Group, {key:"opts", title:tr("In chat")},
                switchRow(Switch, "localEditMark", "Mark edited messages", "A small line under the message says you changed it.", rowIcon(5975, "CircleInformationIcon"))),
            n ? el(Group, {key:"clear"}, actionRow(ui, "restore", "Restore all messages", "Every message goes back to what was sent.",
                () => confirmAction("Restore all messages?", "Every message you edited locally goes back to what was sent.", "Restore all", localEditClear), !on, true, rowIcon(17257, "UndoIcon"))) : null,
            footnote("note", "Only you see these changes, and only on this phone. Nothing is sent to Discord.")];
        return settingsBody(ui, groups);
    }

    // Clean tracking links: strips tracking parameters from outgoing, copied and opened URLs.
    const TRACKER_PARAMS_GLOBAL = new Set(["utm_source", "utm_medium", "utm_campaign", "utm_content", "utm_term", "utm_id", "utm_name", "utm_reader", "utm_viz_id", "utm_pubreferrer", "utm_swu", "fbclid", "gclid", "dclid", "gbraid", "wbraid", "mc_cid", "mc_eid", "igshid", "igsh", "_hsenc", "_hsmi", "ref_src", "ref_url", "mibextid", "trk", "scid", "yclid", "oly_enc_id", "oly_anon_id", "__s", "vero_id", "vero_conv", "mkt_tok", "wickedid", "epik", "ttclid", "li_fat_id", "s_kwcid", "msclkid", "irclickid", "_ga", "_gl", "gad_source", "srsltid", "ei", "ved", "usg", "opi", "_openstat", "spm", "scm", "sfnsn", "fb_action_ids", "fb_action_types", "fb_source", "_bhlid", "s_cid"]);
    const CLEAN_LINKS_SCAN = /```[\s\S]*?(?:```|$)|``[^\n]*?(?:``|$)|`[^`\n]*(?:`|$)|\\[\s\S]|<(https?:\/\/[^\s>]+)>|(https?:\/\/[^\s<>|]+)/g;
    const cleanLinksState = {count:0, draftStore:null, draftActions:null, clipboardSetOrig:null};
    function cleanLinksHost(url) {
        const m = /^https?:\/\/([^\/?#:]+)/i.exec(url);
        return m ? m[1].toLowerCase().replace(/^www\./, "") : "";
    }
    function cleanLinksUrl(rawUrl) {
        if (typeof rawUrl !== "string" || !/^https?:\/\//i.test(rawUrl)) return rawUrl;
        const tailMatch = /[.,!?;:)\]]+$/.exec(rawUrl);
        const tail = tailMatch ? tailMatch[0] : "";
        let bare = tail ? rawUrl.slice(0, rawUrl.length - tail.length) : rawUrl;
        let unwrapped = false;
        try {
            const gMatch = /^https?:\/\/(?:www\.)?google\.com\/url\?[^#]*\bq=([^&#]+)/i.exec(bare);
            if (gMatch && gMatch[1]) { const inner = decodeURIComponent(gMatch[1]); if (/^https?:\/\//i.test(inner)) { bare = inner; unwrapped = true; } }
            const igMatch = /^https?:\/\/l\.instagram\.com\/\?[^#]*\bu=([^&#]+)/i.exec(bare);
            if (igMatch && igMatch[1]) { const inner = decodeURIComponent(igMatch[1]); if (/^https?:\/\//i.test(inner)) { bare = inner; unwrapped = true; } }
        } catch (_) { void _; }
        const hashAt = bare.indexOf("#"), noHash = hashAt < 0 ? bare : bare.slice(0, hashAt), frag = hashAt < 0 ? "" : bare.slice(hashAt);
        const qAt = noHash.indexOf("?");
        if (qAt < 0) return unwrapped ? (bare + tail) : rawUrl;
        const base = noHash.slice(0, qAt), query = noHash.slice(qAt + 1), host = cleanLinksHost(base);
        if (!query) return base + frag + tail;
        const yt = host === "youtu.be" || host === "youtube.com" || host === "m.youtube.com" || host === "music.youtube.com";
        const sp = host === "open.spotify.com";
        const ig = host === "instagram.com" || host.endsWith(".instagram.com") || host === "threads.net" || host === "threads.com";
        const tw = host === "x.com" || host === "twitter.com" || host === "fxtwitter.com" || host === "vxtwitter.com" || host === "fixupx.com";
        const amz = host === "amazon.com" || host.endsWith(".amazon.com") || host.startsWith("amazon.");
        const tt = host === "tiktok.com" || host.endsWith(".tiktok.com");
        const rd = host === "reddit.com" || host.endsWith(".reddit.com") || host === "redd.it";
        const kept = [];
        let dropped = false;
        query.split("&").forEach(part => {
            if (!part) return;
            const eq = part.indexOf("="), rawKey = eq < 0 ? part : part.slice(0, eq);
            let k = rawKey.toLowerCase();
            try { k = decodeURIComponent(rawKey).toLowerCase(); } catch (_) { void _; }
            const isSiteTracker = (k === "si" && (yt || sp)) || (k === "pp" && yt) || (k === "feature" && yt) ||
                (sp && (k === "pt" || k === "nd" || k === "dlsi" || k === "context")) ||
                (ig && (k === "xmt" || k === "img_index")) ||
                ((k === "s" || k === "t" || k === "twclid") && tw) ||
                (amz && (k === "tag" || k === "linkcode" || k === "psc" || k === "ref_" || k === "qid" || k === "sr" || k === "dib" || k === "dib_tag" || k === "sprefix" || k === "crid" || k === "dchild" || k === "pd_rd_r" || k === "pd_rd_w" || k === "pd_rd_wg" || k === "pf_rd_p" || k === "pf_rd_r")) ||
                (tt && (k === "_t" || k === "_r" || k === "checksum" || k === "sec_uid" || k === "is_from_webapp" || k === "sender_device" || k === "u_code" || k === "preview_pb" || k === "sharer_language" || k === "social_sharing" || k === "ug_btm")) ||
                (rd && (k === "rdt" || k === "share_id" || k === "utm_name"));
            if (TRACKER_PARAMS_GLOBAL.has(k) || k.indexOf("utm_") === 0 || k.indexOf("trk_") === 0 || k.indexOf("oly_") === 0 || k.indexOf("hsa_") === 0 || isSiteTracker) dropped = true;
            else kept.push(part);
        });
        if (!dropped) return rawUrl;
        cleanLinksState.count++;
        return base + (kept.length ? "?" + kept.join("&") : "") + frag + tail;
    }
    function cleanLinksText(content) {
        if (typeof content !== "string" || content.indexOf("://") < 0) return content;
        let out = content.replace(CLEAN_LINKS_SCAN, (match, angleUrl, bareUrl) => {
            if (angleUrl) return "<" + cleanLinksUrl(angleUrl) + ">";
            if (bareUrl) return cleanLinksUrl(bareUrl);
            return match;
        });
        return out;
    }
    function cleanLinksSend(orig, self, args) {
        const message = args[1];
        if (!enabled("cleanLinks") || !settings.cleanLinksSend || !message || typeof message.content !== "string") return orig.apply(self, args);
        patchHit("cleanLinks");
        const content = cleanLinksText(message.content);
        if (content === message.content) return orig.apply(self, args);
        notify("cleanLinks");
        const next = Array.from(args); next[1] = cloneRecord(message, {content});
        return orig.apply(self, next);
    }
    function cleanLinksEdit(orig, self, args) {
        const edit = args[2];
        if (!enabled("cleanLinks") || !settings.cleanLinksSend || !edit || typeof edit.content !== "string") return orig.apply(self, args);
        const content = cleanLinksText(edit.content);
        if (content === edit.content) return orig.apply(self, args);
        notify("cleanLinks");
        const next = Array.from(args); next[2] = cloneRecord(edit, {content});
        return orig.apply(self, next);
    }
    function cleanLinksCopyHook(orig, self, args) {
        if (!enabled("cleanLinks") || !settings.cleanLinksCopy || typeof args[0] !== "string") return orig.apply(self, args);
        const text = args[0], cleaned = cleanLinksText(text);
        if (cleaned === text) return orig.apply(self, args);
        notify("cleanLinks");
        const next = Array.from(args); next[0] = cleaned;
        return orig.apply(self, next);
    }
    function cleanLinksOpenUrl(orig, self, args) {
        if (!enabled("cleanLinks") || !settings.cleanLinksOpen) return orig.apply(self, args);
        const next = Array.from(args);
        if (typeof next[0] === "string" && /^https?:\/\//i.test(next[0])) next[0] = cleanLinksUrl(next[0]);
        else if (next[0] && typeof next[0] === "object" && typeof next[0].url === "string" && /^https?:\/\//i.test(next[0].url))
            next[0] = Object.assign({}, next[0], {url:cleanLinksUrl(next[0].url)});
        return orig.apply(self, next);
    }
    function CleanLinksSettings() {
        useSettings("cleanLinks");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("cleanLinks"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(5967, "LinkIcon"), "cleanLinks"),
            cleanLinksState.count ? statusCard("count", pl(cleanLinksState.count, "{n} link cleaned this session.", "{n} links cleaned this session."), {IconComponent:bcIcon(5967, "LinkIcon")}) : null,
            el(Group, {key:"opts", title:tr("When")},
                switchRow(Switch, "cleanLinksSend", "Links I send and edit", "Removes tracking parameters before messages leave this phone.", rowIcon(5969, "SendMessageIcon")),
                switchRow(Switch, "cleanLinksCopy", "Links I copy", "Strips tracking parameters whenever links are copied to the clipboard.", rowIcon(5971, "CopyIcon")),
                switchRow(Switch, "cleanLinksOpen", "Links I open", "Cleans tracking tokens before opening links in your browser.", rowIcon(12505, "LinkExternalSmallIcon"))),
            footnote("note", "Strips utm_*, fbclid, gclid, igsh, YouTube and Spotify si tokens and X tracking parameters.")]);
    }

    // Hide Nitro and Shop upsells: blocks prompt sheets and banners cleanly while preserving React hook counts & optional Get Nitro CTA.
    function hideUpsellsAllows(scopeKey) {
        if (!enabled("hideUpsells")) return false;
        if (scopeKey === "shop") return settings.hideUpsellsShop !== false;
        if (scopeKey === "profile") return settings.hideUpsellsProfile !== false;
        if (scopeKey === "coachmark") return settings.hideUpsellsCoachmarks !== false;
        return settings.hideUpsellsPopups !== false;
    }
    function hideUpsellsFalseHook(orig, self, args) {
        const res = orig.apply(self, args);
        return hideUpsellsAllows("popup") ? false : res;
    }
    function hideUpsellsNoop(orig, self, args) {
        return hideUpsellsAllows("popup") ? undefined : orig.apply(self, args);
    }
    function hideUpsellsBannerFor(scopeKey) {
        return function (orig, self, args) {
            try {
                const res = orig.apply(self, args);
                if (scopeKey === "button") {
                    return enabled("hideUpsells") && settings.hideUpsellsKeepGetNitro === false ? null : res;
                }
                return hideUpsellsAllows(scopeKey) ? null : res;
            } catch (err) {
                dlog("W", "hideUpsells", err);
                return null;
            }
        };
    }
    const hideUpsellsBanner = hideUpsellsBannerFor("popup");
    const hideUpsellsShopBanner = hideUpsellsBannerFor("shop");
    const hideUpsellsProfileBanner = hideUpsellsBannerFor("profile");
    const hideUpsellsNitroButtonHook = hideUpsellsBannerFor("button");
    const hideUpsellsCoachmark = hideUpsellsBannerFor("coachmark");
    function hideUpsellsCoachmarkAnchor(orig, self, args) {
        if (hideUpsellsAllows("coachmark") && args && args[0] && args[0].children !== undefined) {
            patchHit("hideUpsells");
            return args[0].children;
        }
        return hideUpsellsCoachmark(orig, self, args);
    }
    function hideUpsellsCoachmarkFalse(orig, self, args) {
        const res = orig.apply(self, args);
        if (!res || !hideUpsellsAllows("coachmark")) return res;
        patchHit("hideUpsells");
        return false;
    }
    function HideUpsellsSettings() {
        useSettings("hideUpsells", "hideAnything");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        const on = enabled("hideUpsells"), Group = ui.TableRowGroup || RN.View, Switch = ui.TableSwitchRow;
        const hiddenNitro = !!(settings.hideAnythingSpots && String(settings.hideAnythingSpots).indexOf("you.nitro") >= 0);
        return settingsBody(ui, [
            on ? null : offCard("status", bcIcon(18032, "SparklesIcon"), "hideUpsells"),
            el(Group, {key:"opts", title:tr("What to hide")},
                switchRow(Switch, "hideUpsellsKeepGetNitro", "Keep Get Nitro button & subscribe screen", "Preserves the Get Nitro button in Settings and Nitro Home while still blocking annoying popups.", rowIcon(8765, "NitroWheelIcon")),
                switchRow(Switch, "hideUpsellsPopups", "Hide Nitro popups, reaction & emoji promos", "Blocks pop-up Nitro prompts, Super Reaction upsells, and server cap banners.", rowIcon(18032, "SparklesIcon")),
                switchRow(Switch, "hideUpsellsShop", "Hide Shop Nitro promo banners", "Hides Shop Nitro discount promo strips while keeping Shop items visible.", rowIcon(13141, "ShopIcon")),
                switchRow(Switch, "hideUpsellsProfile", "Hide profile & Try Nitro cards", "Removes floating Try Nitro & profile upgrade promo cards.", rowIcon(10686, "UserCircleIcon")),
                switchRow(Switch, "hideUpsellsCoachmarks", "Hide feature popups & coachmarks", "Suppresses onboarding tooltips, Nitro badge coachmarks, and Orb wallet promos.", rowIcon(5975, "CircleInformationIcon"))),
            hiddenNitro ? el(Group, {key:"restore", title:tr("Remove Anything")},
                actionRow(ui, "restore-nitro", tr("Restore hidden Nitro button"), tr("You previously hid the Nitro button in Remove Anything."), () => {
                    const next = String(settings.hideAnythingSpots || "").split(",").map(s => s.trim()).filter(s => s && s !== "you.nitro").join(",");
                    setSetting("hideAnythingSpots", next);
                    reviewToast(ui, tr("Restored Nitro button"), bcIcon(7683, "CircleCheckIcon"));
                }, false)) : null,
            footnote("note", "Play Billing Shop price fallback remains active automatically so Shop cards and Get Nitro never get stuck loading on patched APKs.")
        ].filter(Boolean));
    }
    // Shop & Nitro resilience (#40): prevent Play Billing failures on re-signed builds from turning Shop card text/prices
    // into infinite loading placeholders, hiding unsynced cards, crashing useNativeIAPPayments destructuring, or hanging Get Nitro (9161).
    const shopState = {homeStore:null, actions:null, iapStore:null, billingStartAt:0};
    function shopIapUnavailable() {
        try {
            const st = shopState.iapStore || inspectedExport(6040, "default");
            if (!st) return false;
            if (typeof st.hasConnectionError === "function" && st.hasConnectionError()) return true;
            if (typeof st.getProducts === "function") {
                const prods = st.getProducts();
                const size = prods && (typeof prods.size === "number" ? prods.size : typeof prods === "object" ? Object.keys(prods).length : 0);
                if (!size) return true;
            }
        } catch (_) { void _; }
        return false;
    }
    function shopIapHasLoadedProducts() {
        try {
            const st = shopState.iapStore || inspectedExport(6040, "default");
            if (!st || typeof st.getProducts !== "function") return false;
            const prods = st.getProducts();
            const size = prods && (typeof prods.size === "number" ? prods.size : typeof prods === "object" ? Object.keys(prods).length : 0);
            return size > 0;
        } catch (_) { return false; }
    }
    function shopExtractPriceFallbackHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (res != null) return res;
        try {
            const webUtils = inspectedExport(8364);
            if (webUtils && typeof webUtils.extractPriceByPurchaseTypes === "function") return webUtils.extractPriceByPurchaseTypes.apply(webUtils, args);
        } catch (err) { dlog("W", "shopPrice", err); }
        return res;
    }
    function shopPriceFallbackHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (res) return res;
        try {
            const webUtils = inspectedExport(8364);
            const product = args && args[0], pType = args && args[1], isMobile = args && args[2];
            if (webUtils && typeof webUtils.getFormattedPriceForCollectiblesProduct === "function") {
                const direct = webUtils.getFormattedPriceForCollectiblesProduct.apply(webUtils, args);
                if (direct) return direct;
                if (isMobile) {
                    const desktopFallback = webUtils.getFormattedPriceForCollectiblesProduct(product, pType, false);
                    if (desktopFallback) return desktopFallback;
                }
            }
            if (webUtils && typeof webUtils.extractPriceByPurchaseTypes === "function") {
                const extracted = webUtils.extractPriceByPurchaseTypes(product, pType);
                if (extracted && extracted.amount != null) {
                    const priceUtils = inspectedExport(6030);
                    if (priceUtils && typeof priceUtils.formatPrice === "function") {
                        return priceUtils.formatPrice(extracted.amount, extracted.currency || "USD");
                    }
                    return String(extracted.amount);
                }
            }
        } catch (err) { dlog("W", "shopPrice", err); }
        return res;
    }
    function shopGPlaySyncedHook(orig, self, args) {
        const res = orig.apply(self, args);
        if (res) return true;
        return shopIapUnavailable() ? true : res;
    }
    function shopFilterCategoriesHook(orig, self, args) {
        const res = orig.apply(self, args);
        const input = args && args[0];
        if (Array.isArray(res) && res.length === 0 && input && shopIapUnavailable()) {
            try { return typeof input.values === "function" ? Array.from(input.values()) : Array.isArray(input) ? input : res; } catch (_) { void _; }
        }
        return res;
    }
    function shopUnsyncedFilterHook(orig, self, args) {
        const filterFn = orig.apply(self, args);
        if (typeof filterFn !== "function") return filterFn;
        return function (input) {
            if (Array.isArray(input)) {
                try {
                    const res = filterFn.apply(this, arguments);
                    if (Array.isArray(res)) {
                        if (res.length < input.length && shopIapUnavailable()) return input;
                        return res;
                    }
                    return res ? input : (shopIapUnavailable() ? input : []);
                } catch (err) {
                    dlog("W", "shopUnsynced", err);
                    return input;
                }
            }
            try { if (filterFn.apply(this, arguments)) return true; } catch (err) { dlog("W", "shopUnsynced", err); }
            return shopIapUnavailable();
        };
    }
    function shopIapFetchingFix(orig, self, args) {
        const res = orig.apply(self, args);
        if (!res) { shopState.billingStartAt = 0; return res; }
        try {
            const st = self || shopState.iapStore;
            if (st && typeof st.hasConnectionError === "function" && st.hasConnectionError()) return false;
            if (!shopState.billingStartAt) shopState.billingStartAt = Date.now();
            if (Date.now() - shopState.billingStartAt > 3500 && !shopIapHasLoadedProducts()) return false;
        } catch (_) { void _; }
        return res;
    }
    function shopRetryLoad() {
        try {
            const act = shopState.actions || inspectedExport(8351);
            const store = shopState.homeStore || inspectedExport(8394, "default");
            let fetched = false;
            if (act && typeof act.fetchCollectiblesShopHome === "function") {
                Promise.resolve(act.fetchCollectiblesShopHome({includeBundles:true, includeDynamicBlocks:true})).catch(() => {});
                fetched = true;
            }
            if (act && typeof act.fetchCollectiblesCategories === "function") {
                Promise.resolve(act.fetchCollectiblesCategories({})).catch(() => {});
                fetched = true;
            }
            if (act && typeof act.fetchCollectiblesMarketings === "function") {
                Promise.resolve(act.fetchCollectiblesMarketings({})).catch(() => {});
                fetched = true;
            }
            if (!fetched && act && typeof act.openCollectiblesShopMobile === "function") act.openCollectiblesShopMobile({});
            if (store && typeof store.emitChange === "function") store.emitChange();
        } catch (err) { dlog("W", "shopRetry", err); }
    }
    function shopBillingSafeObj(orig, self, args) {
        try {
            const res = orig.apply(self, args);
            if (!res || typeof res !== "object") return {isFetchingGoogleSkus:false, fetchError:null};
            const st = shopState.iapStore || inspectedExport(6040, "default");
            const connErr = st && typeof st.hasConnectionError === "function" && st.hasConnectionError();
            if ((res.fetchError || (connErr && res.isFetchingGoogleSkus)) && shopIapUnavailable()) {
                return cloneRecord(res, {isFetchingGoogleSkus:false, fetchError:null});
            }
            return res;
        } catch (err) { dlog("W", "shopBilling", err); return {isFetchingGoogleSkus:false, fetchError:null}; }
    }
    function shopBillingSafeSet(orig, self, args) {
        const req = args && args[0];
        try {
            const res = orig.apply(self, args);
            if (res && typeof res.has === "function") {
                if (res.size === 0 && Array.isArray(req) && req.length > 0 && shopIapUnavailable()) {
                    return new Set(req);
                }
                return res;
            }
            if (Array.isArray(res)) return new Set(res);
        } catch (err) { dlog("W", "shopBilling", err); }
        return new Set(Array.isArray(req) && shopIapUnavailable() ? req : []);
    }
    function shopBillingSafeStoreFront(orig, self, args) {
        try { const res = orig.apply(self, args); return res && typeof res === "object" ? res : {country:"", currency:"USD"}; }
        catch (err) { dlog("W", "shopBilling", err); return {country:"", currency:"USD"}; }
    }
    function shopBillingSafeNativePayments(orig, self, args) {
        const fallback = {nativePaymentsConnected:false, storeFront:{country:"", currency:"USD"}, canMakePayments:false};
        try {
            const res = orig.apply(self, args);
            if (!res || typeof res !== "object") return fallback;
            if (!res.nativePaymentsConnected) {
                if (!shopState.billingStartAt) shopState.billingStartAt = Date.now();
                const st = shopState.iapStore || inspectedExport(6040, "default");
                const connErr = st && typeof st.hasConnectionError === "function" && st.hasConnectionError();
                if ((connErr || (Date.now() - shopState.billingStartAt > 3500)) && !shopIapHasLoadedProducts()) {
                    return cloneRecord(res, {nativePaymentsConnected:true, canMakePayments:true, storeFront:res.storeFront || fallback.storeFront});
                }
            }
            return res;
        } catch (err) { dlog("W", "shopBilling", err); return fallback; }
    }
    let ShopErrorBoundaryCls = null;
    function getShopErrorBoundary() {
        if (ShopErrorBoundaryCls || !React || !React.Component) return ShopErrorBoundaryCls;
        ShopErrorBoundaryCls = class extends React.Component {
            constructor(props) { super(props); this.state = {err:null, retryTick:0}; }
            static getDerivedStateFromError(err) { return {err:err || new Error("Render failed")}; }
            componentDidCatch(err) { dlog("W", "shopPage", err); }
            render() {
                if (this.state.err) {
                    const Press = (RN && (RN.Pressable || RN.TouchableOpacity || RN.View)) || "View";
                    const title = this.props.fallbackTitle || tr("Shop failed to load");
                    const errMsg = this.state.err && this.state.err.message ? String(this.state.err.message) : "";
                    const baseDesc = this.props.fallbackDesc || tr("Tap Retry Shop Load below to reload categories and collectibles.");
                    const desc = !this.props.fallbackDesc && errMsg ? baseDesc + " (" + errMsg + ")" : baseDesc;
                    const retryLabel = this.props.retryLabel || tr("Retry Shop Load");
                    return el(RN.View, {key:"bc-shop-err", style:{flex:1, alignItems:"center", justifyContent:"center", padding:24}},
                        el(RN.Text, {style:{color:"#f2f3f5", fontSize:16, fontWeight:"700", marginBottom:6, textAlign:"center"}}, title),
                        el(RN.Text, {style:{color:"#b5bac1", fontSize:13, textAlign:"center", marginBottom:16}}, desc),
                        el(RN.View, {style:{flexDirection:"row", gap:10}},
                            el(Press, {key:"bc-shop-retry", accessibilityRole:"button",
                                onPress:() => {
                                    haptic("SELECTION");
                                    if (typeof this.props.onRetry === "function") this.props.onRetry(); else shopRetryLoad();
                                    this.setState(s => ({err:null, retryTick:s.retryTick + 1}));
                                },
                                style:{paddingHorizontal:18, paddingVertical:10, borderRadius:18, backgroundColor:"#5865F2"}},
                                el(RN.Text, {style:{color:"#ffffff", fontSize:14, fontWeight:"700"}}, retryLabel)),
                            typeof this.props.onClose === "function" ? el(Press, {key:"bc-shop-close", accessibilityRole:"button",
                                onPress:() => { haptic("SELECTION"); this.props.onClose(); },
                                style:{paddingHorizontal:18, paddingVertical:10, borderRadius:18, backgroundColor:"#4e5058"}},
                                el(RN.Text, {style:{color:"#ffffff", fontSize:14, fontWeight:"700"}}, tr("Close"))) : null));
                }
                return this.props.children;
            }
        };
        return ShopErrorBoundaryCls;
    }
    function shopPageResilienceHook(orig, self, args) {
        if (!React || !RN) return orig.apply(self, args);
        const p = args && args[0];
        if (p && p.fetchShopHomeError) {
            const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
            return el(RN.View, {key:"bc-shop-err", style:{flex:1, alignItems:"center", justifyContent:"center", padding:24}},
                el(RN.Text, {style:{color:"#f2f3f5", fontSize:16, fontWeight:"700", marginBottom:6}}, tr("Shop failed to load")),
                el(RN.Text, {style:{color:"#b5bac1", fontSize:13, textAlign:"center", marginBottom:12}}, tr("Tap Retry Shop Load below to reload categories and collectibles.")),
                el(Press, {key:"bc-shop-retry", accessibilityRole:"button",
                    onPress:() => { haptic("SELECTION"); shopRetryLoad(); },
                    style:{alignSelf:"center", paddingHorizontal:18, paddingVertical:10, borderRadius:18, backgroundColor:"#5865F2"}},
                    el(RN.Text, {style:{color:"#ffffff", fontSize:14, fontWeight:"700"}}, tr("Retry Shop Load"))));
        }
        const Boundary = getShopErrorBoundary();
        const child = el(orig, Object.assign({}, p || {}));
        return Boundary ? el(Boundary, {key:"bc-shop-boundary"}, child) : child;
    }
    function NitroScreenTimeoutGuard(props) {
        const OrigComp = props.OrigComp;
        const origProps = props.origProps;
        const retryState = React.useState(0);
        const stalledState = React.useState(false);
        const retryTick = retryState[0], setRetryTick = retryState[1];
        const stalled = stalledState[0], setStalled = stalledState[1];
        React.useEffect(() => {
            let alive = true;
            const checkBilling = () => {
                if (!alive) return;
                try {
                    if (shopIapHasLoadedProducts()) return;
                    const st = shopState.iapStore || inspectedExport(6040, "default");
                    const connErr = st && typeof st.hasConnectionError === "function" && st.hasConnectionError();
                    if (connErr || !shopIapHasLoadedProducts()) setStalled(true);
                } catch (_) { if (alive) setStalled(true); }
            };
            const st = shopState.iapStore || inspectedExport(6040, "default");
            if (st && typeof st.hasConnectionError === "function" && st.hasConnectionError() && !shopIapHasLoadedProducts()) {
                setStalled(true);
                return () => { alive = false; };
            }
            const timer = typeof setTimeout === "function" ? setTimeout(checkBilling, 4000) : null;
            return () => { alive = false; if (timer && typeof clearTimeout === "function") clearTimeout(timer); };
        }, [retryTick]);
        if (stalled && !shopIapHasLoadedProducts()) {
            const Press = RN.Pressable || RN.TouchableOpacity || RN.View;
            const onClose = origProps && typeof origProps.onClose === "function" ? origProps.onClose : null;
            return el(RN.View, {key:"bc-nitro-unavail", style:{flex:1, alignItems:"center", justifyContent:"center", padding:24}},
                el(RN.Text, {style:{color:"#f2f3f5", fontSize:17, fontWeight:"700", marginBottom:8, textAlign:"center"}}, "Nitro Store Unavailable"),
                el(RN.Text, {style:{color:"#b5bac1", fontSize:13, textAlign:"center", marginBottom:18}},
                    "Google Play Billing cannot load subscriptions on re-signed APK builds. You can retry or close this screen."),
                el(RN.View, {style:{flexDirection:"row", gap:10}},
                    el(Press, {key:"bc-nitro-retry", accessibilityRole:"button",
                        onPress:() => {
                            haptic("SELECTION");
                            try {
                                const st = shopState.iapStore || inspectedExport(6040, "default");
                                if (st && typeof st.init === "function") st.init();
                            } catch (_) { void _; }
                            setStalled(false);
                            setRetryTick(n => n + 1);
                        },
                        style:{paddingHorizontal:18, paddingVertical:10, borderRadius:18, backgroundColor:"#5865F2"}},
                        el(RN.Text, {style:{color:"#ffffff", fontSize:14, fontWeight:"700"}}, tr("Retry"))),
                    onClose ? el(Press, {key:"bc-nitro-close", accessibilityRole:"button",
                        onPress:() => { haptic("SELECTION"); onClose(); },
                        style:{paddingHorizontal:18, paddingVertical:10, borderRadius:18, backgroundColor:"#4e5058"}},
                        el(RN.Text, {style:{color:"#ffffff", fontSize:14, fontWeight:"700"}}, tr("Close"))) : null));
        }
        return el(OrigComp, Object.assign({key:"nitro-" + retryTick}, origProps || {}));
    }
    function nitroScreenFallbackHook(orig, self, args) {
        if (!React || !RN) return orig.apply(self, args);
        const origProps = (args && args[0]) || {};
        const Boundary = getShopErrorBoundary();
        const guard = el(NitroScreenTimeoutGuard, {OrigComp:orig, origProps});
        return Boundary ? el(Boundary, {
            key:"bc-nitro-boundary",
            fallbackTitle:"Nitro screen failed to load",
            fallbackDesc:"Google Play Billing or a Nitro animation threw an error on this patched build.",
            retryLabel:tr("Retry"),
            onRetry:() => {
                try {
                    const st = shopState.iapStore || inspectedExport(6040, "default");
                    if (st && typeof st.init === "function") st.init();
                } catch (_) { void _; }
            },
            onClose:typeof origProps.onClose === "function" ? origProps.onClose : undefined
        }, guard) : guard;
    }
    function hideUpsellsShowCallback(orig, self, args) {
        const res = orig.apply(self, args);
        if (!enabled("hideUpsells") || !res || typeof res !== "object") return res;
        const sv = res.shouldShowUpsell;
        if (sv && typeof sv === "object") {
            try {
                const cur = typeof sv.get === "function" ? sv.get() : sv.value;
                if (cur) { if (typeof sv.set === "function") sv.set(false); else sv.value = false; }
            } catch (_) { void _; }
            return cloneRecord(res, {onShowNitroUpsell:() => {}});
        }
        return cloneRecord(res, {shouldShowUpsell:false, onShowNitroUpsell:() => {}});
    }

    // Local message bookmarks: offline per-device bookmarks up to BOOKMARKS_MAX, stored in bettercord-settings.json.
    const BOOKMARKS_MAX = 300;
    const localBookmarksMap = new Map();
    const bookmarksUi = {query:"", filter:"all"};
    function localBookmarksSanitize(list) {
        const out = [];
        if (!Array.isArray(list)) return out;
        list.slice(-BOOKMARKS_MAX).forEach(item => {
            if (!item || typeof item !== "object") return;
            const ch = typeof item.channelId === "string" && /^\d{17,20}$/.test(item.channelId) ? item.channelId : "";
            const id = typeof item.id === "string" && /^\d{17,20}$/.test(item.id) ? item.id : "";
            if (!ch || !id) return;
            const key = ch + ":" + id;
            if (out.some(x => x.key === key)) return;
            out.push({
                key, channelId:ch, id,
                guildId:typeof item.guildId === "string" && /^\d{17,20}$/.test(item.guildId) ? item.guildId : "@me",
                author:typeof item.author === "string" ? item.author.slice(0, 80) : "",
                channelName:typeof item.channelName === "string" ? item.channelName.slice(0, 80) : "",
                guildName:typeof item.guildName === "string" ? item.guildName.slice(0, 80) : "",
                content:typeof item.content === "string" ? item.content.slice(0, 2000) : "",
                savedAt:typeof item.savedAt === "number" && Number.isFinite(item.savedAt) ? item.savedAt : Date.now()
            });
        });
        return out;
    }
    function localBookmarksLoad(raw) {
        localBookmarksMap.clear();
        localBookmarksSanitize(raw).forEach(item => localBookmarksMap.set(item.key, item));
    }
    function localBookmarksData() { return Array.from(localBookmarksMap.values()); }
    function localBookmarksToggle(channelId, message, channelProp) {
        const id = String(message.id), key = channelId + ":" + id;
        const ui = reviewUI();
        if (localBookmarksMap.has(key)) {
            localBookmarksMap.delete(key);
            save(); notify("localBookmarks"); haptic("IMPACT_LIGHT");
            reviewToast(ui, "Bookmark removed", bcIcon(12142, "BookmarkOutlineIcon"));
            return;
        }
        let ch = channelProp || null;
        if (!ch && channelStore && typeof channelStore.getChannel === "function") try { ch = channelStore.getChannel(channelId); } catch (_) { void _; }
        const guildId = ch && ch.guild_id ? String(ch.guild_id) : "@me";
        let guildName = "";
        if (guildId !== "@me") {
            try { const gs = inspectedExport(5115, "default"); const g = gs && typeof gs.getGuild === "function" ? gs.getGuild(guildId) : null; guildName = g && g.name ? String(g.name) : ""; } catch (_) { void _; }
        }
        const author = message.author && (message.author.globalName || message.author.username) || "";
        const content = typeof message.content === "string" ? message.content : "";
        const attachCount = Array.isArray(message.attachments) ? message.attachments.length : 0;
        const summary = content.trim() ? content : (attachCount ? pl(attachCount, "{n} attachment", "{n} attachments") : tr("Message"));
        localBookmarksMap.delete(key);
        if (localBookmarksMap.size >= BOOKMARKS_MAX) localBookmarksMap.delete(localBookmarksMap.keys().next().value);
        localBookmarksMap.set(key, {
            key, channelId, id, guildId,
            author:String(author).slice(0, 80),
            channelName:ch && ch.name ? String(ch.name).slice(0, 80) : "",
            guildName:guildName.slice(0, 80),
            content:summary.slice(0, 2000),
            savedAt:Date.now()
        });
        save(); notify("localBookmarks"); haptic("IMPACT_LIGHT");
        reviewToast(ui, "Message bookmarked locally", bcIcon(11621, "BookmarkIcon"));
    }
    function localBookmarksClear() {
        localBookmarksMap.clear(); save(); notify("localBookmarks");
        reviewToast(reviewUI(), "Bookmarks cleared", bcIcon(5978, "TrashIcon"));
    }
    function localBookmarksJump(entry) {
        try {
            const go = inspectedExport(1099, "transitionToGuild");
            if (typeof go === "function") go(entry.guildId || "@me", entry.channelId, entry.id);
        } catch (_) { void _; }
    }
    function localBookmarksSheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("localBookmarks") || !React || !tree || !message || !message.id) return tree;
        patchHit("localBookmarks");
        const channelId = String(message.channel_id || message.channelId || props.channel && props.channel.id || "");
        if (!channelId) return tree;
        const saved = localBookmarksMap.has(channelId + ":" + message.id);
        return sheetAddRow(tree, props, "bettercord-bookmark", tr(saved ? "Remove local bookmark" : "Bookmark locally"),
            bcIcon(saved ? 11621 : 12142, saved ? "BookmarkIcon" : "BookmarkOutlineIcon"),
            () => localBookmarksToggle(channelId, message, props.channel));
    }
    function LocalBookmarksSettings() {
        useSettings("localBookmarks");
        useLanguage();
        const ui = reviewUI();
        if (!React || !RN) return null;
        if (stackNavigation === undefined) stackNavigation = inspectedExport(1506, "useStackNavigation") || null;
        const nav = stackNavigation ? stackNavigation() : null;
        const on = enabled("localBookmarks"), Group = ui.TableRowGroup || RN.View, n = localBookmarksMap.size;
        const groups = [
            on ? null : offCard("status", bcIcon(11621, "BookmarkIcon"), "localBookmarks"),
            statusCard("count", n ? pl(n, "{n} message bookmarked on this phone.", "{n} messages bookmarked on this phone.") :
                "Hold any message in a chat and tap Bookmark locally to save it here without Nitro.", {IconComponent:bcIcon(11621, "BookmarkIcon")}),
            el(Group, {key:"list"},
                el(ui.TableRow, {key:"open", label:tr("Browse bookmarks"), subLabel:n ? pl(n, "{n} saved message", "{n} saved messages") : tr("Search and jump back to saved messages."),
                    icon:rowIcon(11621, "BookmarkIcon"), arrow:true, onPress:() => openBettercordScreen(nav, logScreens.bookmarks)})),
            n ? el(Group, {key:"clear"}, actionRow(ui, "clear", "Clear all bookmarks", "Removes every saved bookmark from this phone.",
                () => confirmAction("Clear all bookmarks?", "Removes every local bookmark from this phone.", "Clear all", localBookmarksClear), !on, true, rowIcon(5978, "TrashIcon"))) : null,
            footnote("note", "Stored offline in your settings file and included when you create a backup.")];
        return settingsBody(ui, groups);
    }
    function BookmarksListPage() {
        useSettings("localBookmarks");
        useLanguage();
        const ui = reviewUI(), [, bump] = React.useState(0);
        const [query, setQuery] = React.useState("");
        if (!React || !RN) return null;
        const Group = ui.TableRowGroup || RN.View, Row = ui.TableRow, Text = inspectedExport(5762, "Text");
        const SearchField = inspectedExport(7421, "SearchBar");
        const items = Array.from(localBookmarksMap.values()).reverse().filter(entry => {
            if (!query.trim()) return true;
            const q = query.trim().toLowerCase();
            return (entry.content + " " + entry.author + " " + entry.channelName + " " + entry.guildName).toLowerCase().indexOf(q) >= 0;
        });
        const rows = items.map(entry => {
            const where = entry.guildName ? entry.guildName + (entry.channelName ? " · #" + entry.channelName : "") : (entry.channelName ? "#" + entry.channelName : "DM");
            const title = (entry.author || tr("Message")) + (where ? " · " + where : "");
            return el(Row, {key:entry.key, label:title, subLabel:entry.content, arrow:true,
                icon:rowIcon(11621, "BookmarkIcon"),
                onPress:() => {
                    haptic("IMPACT_LIGHT");
                    const opened = openSimpleSheet("BettercordBookmarkActions", title, [
                        {label:tr("Jump to message"), IconComponent:bcIcon(11828, "ArrowLargeUpIcon"), onPress:() => localBookmarksJump(entry)},
                        {label:tr("Copy text"), IconComponent:bcIcon(5971, "CopyIcon"), onPress:() => { try { (ui.clipboard || RN.Clipboard).setString(entry.content); } catch (_) { void _; } reviewToast(ui, "Copied to clipboard", bcIcon(7683, "CircleCheckIcon")); }},
                        {label:tr("Remove bookmark"), isDestructive:true, IconComponent:bcIcon(5978, "TrashIcon"), onPress:() => { localBookmarksMap.delete(entry.key); save(); notify("localBookmarks"); bump(x => x + 1); }}
                    ]);
                    if (!opened) localBookmarksJump(entry);
                }});
        });
        const onSearch = v => setQuery(typeof v === "string" ? v : (v && v.nativeEvent && typeof v.nativeEvent.text === "string" ? v.nativeEvent.text : ""));
        return settingsBody(ui, [
            SearchField ? el(RN.View, {key:"search", style:{paddingBottom:4}}, el(SearchField, {value:query, onChange:onSearch, onChangeText:onSearch, placeholder:tr("Search bookmarks")})) : null,
            (items.length && Row) ? el(Group, {key:"bm-actions"},
                el(Row, {key:"bm-copy-all", label:tr("Copy all bookmarks ({n})", {n:items.length}), subLabel:tr("Copies all saved bookmarks as readable text to your clipboard."),
                    icon:rowIcon(5971, "CopyIcon"), onPress:() => {
                        const text = items.map(e => "[" + (e.author || "User") + "] " + (e.content || "(no text)")).join("\n\n");
                        saveMediaCopyUrl("Bookmarks copied", text);
                    }})) : null,
            items.length ? el(Group, {key:"items"}, rows) : statusCard("empty", query.trim() ? "No bookmarks match your search." : "No saved bookmarks yet. Hold any message and tap Bookmark locally.", {IconComponent:bcIcon(12142, "BookmarkOutlineIcon")})
        ].filter(Boolean));
    }

    // Selective copy and quote: select substrings from a message or copy/insert Markdown quote.
    const PARTIAL_COPY_SHEET = "BettercordPartialCopy";
    function partialCopySheet(orig, self, args) {
        const tree = orig.apply(self, args), props = args[0], message = props && props.message;
        if (!enabled("partialCopy") || !React || !tree || !message || !message.id) return tree;
        patchHit("partialCopy");
        const text = typeof message.content === "string" ? message.content : "";
        if (!text.trim()) return tree;
        const channelId = String(message.channel_id || message.channelId || props.channel && props.channel.id || "");
        const author = message.author && (message.author.globalName || message.author.username) || "";
        return sheetAddRow(tree, props, "bettercord-partial-copy", tr("Copy part / Quote"), bcIcon(15023, "QuoteIcon"),
            () => partialCopyOpen(channelId, text, String(author)));
    }
    function partialCopyOpen(channelId, text, author) {
        const ui = reviewUI();
        if (!enabled("partialCopy") || typeof ui.showSheet !== "function") return;
        try { ui.showSheet({key:PARTIAL_COPY_SHEET, content:el(PartialCopySheet, {channelId, text, author}), stackingBehavior:"stack"}); } catch (_) { void _; }
    }
    function PartialCopySheet(props) {
        useLanguage();
        const ui = reviewUI(), Button = inspectedExport(5776, "Button");
        const [draft, setDraft] = React.useState(props.text);
        const close = () => hideReviewSheet(ui, PARTIAL_COPY_SHEET);
        const clip = ui.clipboard || RN.Clipboard;
        const quoteLine = (props.author ? "**" + props.author + "**:\n" : "") + String(draft).split("\n").map(line => "> " + line).join("\n") + "\n";
        const copyAll = () => {
            try { if (clip && clip.setString) clip.setString(String(draft)); } catch (_) { void _; }
            haptic("IMPACT_LIGHT"); close();
            reviewToast(ui, "Copied to clipboard", bcIcon(7683, "CircleCheckIcon"));
        };
        const copyQuote = () => {
            try { if (clip && clip.setString) clip.setString(quoteLine); } catch (_) { void _; }
            haptic("IMPACT_LIGHT"); close();
            reviewToast(ui, "Quote copied", bcIcon(15023, "QuoteIcon"));
        };
        const insertQuote = () => {
            if (props.channelId) {
                try {
                    const prev = betterComposerReadDraft(props.channelId);
                    if (betterComposerWriteDraft(props.channelId, (prev ? prev + "\n" : "") + quoteLine, {focus:true})) {
                        haptic("IMPACT_LIGHT"); close();
                        reviewToast(ui, "Quote added to draft", bcIcon(15023, "QuoteIcon"));
                        return;
                    }
                } catch (_) { void _; }
            }
            copyQuote();
        };
        const copyCode = () => {
            try { if (clip && clip.setString) clip.setString("```\n" + String(draft) + "\n```"); } catch (_) { void _; }
            haptic("IMPACT_LIGHT"); close();
            reviewToast(ui, "Code block copied", bcIcon(7683, "CircleCheckIcon"));
        };
        const header = ui.Header ? el(ui.Header, {title:tr("Copy part / Quote"), trailing:ui.Close ? el(ui.Close, {onPress:close}) : undefined}) : null;
        const input = ui.TextInput ? el(ui.TextInput, {value:draft, onChange:v => setDraft(String(v == null ? "" : v)), multiline:true, numberOfLines:6, accessibilityLabel:tr("Message")}) :
            el(RN.TextInput, {value:draft, onChangeText:setDraft, multiline:true, style:{fontSize:16, padding:12, minHeight:120, color:"#f2f3f5"}});
        const btn = (id, label, onPress, variant) => Button ? el(Button, {key:id, text:label, variant, size:"md", grow:true, onPress}) : null;
        const body = [
            props.author ? groupTitle("who", tr("Message from {name}", {name:props.author})) : null,
            el(RN.View, {key:"input"}, input),
            footnote("hint", "Hold or drag over the text above to select and copy just the part you want."),
            el(RN.View, {key:"btns", style:{gap:8, paddingTop:4}},
                btn("quote-insert", tr("Insert quote in chat"), insertQuote, "primary"),
                btn("quote-copy", tr("Copy Markdown quote"), copyQuote, "secondary"),
                btn("copy-code", tr("Copy as code block"), copyCode, "secondary"),
                btn("copy-all", tr("Copy full text"), copyAll, "secondary"))
        ];
        return serverEditScroll(ui, header, el(RN.View, {style:{paddingHorizontal:12, paddingBottom:24, gap:14}}, body.filter(Boolean)));
    }

