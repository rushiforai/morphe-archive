package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Dex.*;
import static dexdiff.DexBodies.*;

/** Runs the mutation contracts' rules over one patched APK. */
final class FeatureCheck extends CloseupRules {
    FeatureCheck(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    List<String> normalized(Method m, FeatureEdits e) {
        List<String> out = new ArrayList<>();
        if (m == null || m.getImplementation() == null) return out;
        Layout layout = new Layout(m.getImplementation());
        Map<Integer, Integer> positions = new HashMap<>();
        int position = 0;
        for (int at = 0; at < layout.instructions.size(); at++) {
            positions.put(layout.addresses.get(at), position);
            if ((e == null || !e.removed.contains(at)) && layout.instructions.get(at).getOpcode() != Opcode.NOP) position++;
        }
        positions.put(layout.size, position);
        Map<Integer, Integer> switches = new HashMap<>();
        for (int at = 0; at < layout.instructions.size(); at++) {
            Instruction i = layout.instructions.get(at);
            if ((i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) && i instanceof OffsetInstruction)
                switches.put(layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset(), layout.addresses.get(at));
        }
        for (int at = 0; at < layout.instructions.size(); at++) {
            if (e != null && e.removed.contains(at)) continue;
            Instruction i = e == null ? layout.instructions.get(at) : e.replacements.getOrDefault(at, layout.instructions.get(at));
            if (i.getOpcode() == Opcode.NOP) continue;
            String text = render(i).replace("const-string/jumbo", "const-string");
            if (e != null) text = gmsCoreOriginal(i, text);
            if (i instanceof OffsetInstruction) {
                String raw = String.format("%+d", ((OffsetInstruction) i).getCodeOffset());
                int target = layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset();
                text = text.replace(", " + raw + " |maxreg=", ", target=" + originalTarget(m, layout, e, positions, target) + " |maxreg=");
                if (i.getOpcode().name.startsWith("goto")) text = text.replaceFirst("goto(?:/16|/32)?", "goto");
            }
            if (i instanceof SwitchPayload) {
                text = i.getOpcode().name;
                Integer owner = switches.get(layout.addresses.get(at));
                for (SwitchElement element : ((SwitchPayload) i).getSwitchElements()) text += " " + element.getKey() + "->" + (owner == null ? "missing" : originalTarget(m, layout, e, positions, owner + element.getOffset()));
            }
            out.add(text);
        }
        for (TryBlock<? extends ExceptionHandler> block : m.getImplementation().getTryBlocks()) {
            String text = "try " + positions.get(block.getStartCodeAddress()) + ":" + positions.get(block.getStartCodeAddress() + block.getCodeUnitCount());
            for (ExceptionHandler handler : block.getExceptionHandlers()) text += " " + handler.getExceptionType() + "->" + originalTarget(m, layout, e, positions, handler.getHandlerCodeAddress());
            out.add(text);
        }
        return out;
    }

    /**
     * GmsCore support renames Play services strings in every method, hooked ones included
     * (Firebase's token request is one Fix push notifications hooks). Installed, its
     * app.revanced or app.morphe text, whichever microG-RE the build was patched for, reads as
     * the com.google text it replaced, so only that exact swap passes and any other changed
     * string still fails.
     */
    String gmsCoreOriginal(Instruction i, String text) {
        if (!flag("gmsCoreSupport") || !(i instanceof ReferenceInstruction)) return text;
        Reference r = ((ReferenceInstruction) i).getReference();
        if (!(r instanceof StringReference)) return text;
        String s = ((StringReference) r).getString();
        String was = null;
        for (String scheme : List.of("", "content://"))
            for (String vendor : List.of("app.revanced", "app.morphe"))
                if (s.startsWith(scheme + vendor)) was = scheme + "com.google" + s.substring((scheme + vendor).length());
        return was == null ? text : text.replace(", " + s + " |maxreg=", ", " + was + " |maxreg=");
    }

    Integer originalTarget(Method m, Layout layout, FeatureEdits e, Map<Integer, Integer> positions, int target) {
        if (e != null) {
            int index = layout.addresses.indexOf(target);
            if (index > 0 && e.removed.contains(index) && e.removed.contains(index - 1))
                fail(m + " routes an original branch or handler into the middle of an injected block");
        }
        return positions.get(target);
    }

    void run(List<Contract> rules) {
        ClassDef status = patched.classes.get(STATUS);
        if (status == null || !AccessFlags.PUBLIC.isSet(status.getAccessFlags())) fail("compiled SettingsStatus class is absent or inaccessible");
        Set<String> names = new HashSet<>();
        names.add("HushPinterest settings");
        // The patcher reports an unnamed dependency by its class's simple name: Patch for
        // patcher 2.9's patch(), BytecodePatch and ResourcePatch for the builders before it.
        names.add("Patch");
        names.add("BytecodePatch");
        names.add("ResourcePatch");
        for (Contract c : rules) if (c.kind.equals("family")) {
            if (!names.add(c.target) || flags.containsKey(c.callee)) { fail("duplicate family " + c.target); continue; }
            readFlag(c.callee);
            if (c.strings.get(0).isEmpty()) wholeFamilies.add(c.callee);
            for (String cap : c.strings.get(0).split(",")) {
                if (cap.isEmpty()) continue;
                if (owners.putIfAbsent(cap, c.callee) != null) fail("duplicate capability " + cap);
                readFlag(cap);
                if (!flag(c.callee) && flag(cap)) fail(cap + " is installed without " + c.callee);
            }
            if (selected != null) {
                boolean selectedFamily = selected.contains(c.target);
                boolean optionalAbsent = c.callee.equals("disableUpdateNag") && updateTargets().isEmpty()
                        && !playCoreUpdates();
                if (flag(c.callee) != (selectedFamily && !optionalAbsent)) fail(c.target + " installed flag disagrees with selected patches and clean capability");
            }
        }
        if (selected != null) for (String name : selected) if (!names.contains(name)) fail("unknown selected patch " + name);
        if (status != null) for (Method m : status.getMethods()) if (descriptor(m).equals("()Z") && !flags.containsKey(m.getName()))
            fail("compiled status flag has no family contract: " + m.getName());
        Set<String> coveredCapabilities = new HashSet<>();
        for (Contract c : rules) if (c.kind.equals("mutation")) {
            for (String cap : c.callee.split(",")) {
                coveredCapabilities.add(cap);
                if (!owners.containsKey(cap) && !cap.equals("settings") && !wholeFamilies.contains(cap)) fail("unowned mutation capability " + cap);
            }
            if (!active(c)) continue;
            featureControls = !c.target.equals("settings");
            switch (c.target) {
                case "feed": feed(c); break;
                case "views": views(c); break;
                case "guard": simpleGuard(c); break;
                case "refresh": refresh(c); break;
                case "draw": draw(c); break;
                case "drawWash": draw(c); break;
                case "builtView": builtView(c); break;
                case "navigation": navigation(c); break;
                case "menu": menu(c); break;
                case "downloads": downloads(c); break;
                case "longPress": longPress(c); break;
                case "longPressChoices": longPressChoices(c); break;
                case "longPressView": longPressAdded(c, "MAXIMIZE", "View"); break;
                case "longPressCopy": longPressAdded(c, "COPY_TO_CLIPBOARD", "Copy"); break;
                case "longPressDelete": longPressDelete(c); break;
                case "longPressStays": longPressStays(c); break;
                case "savedElsewhere": savedElsewhere(c); break;
                case "homeBack": homeBack(c); break;
                case "comments": comments(c); break;
                case "closeupModule": closeupModule(c); break;
                case "links": links(c); break;
                case "analytics": analytics(c); break;
                case "answers": answers(c); break;
                case "browserId": browserId(c); break;
                case "signInFailure": signInFailure(c); break;
                case "saveAndDownload": saveAndDownload(c); break;
                case "homePage": homePage(c); break;
                case "seenPins": seenPins(c); break;
                case "blockedPeople": blockedPeople(c); break;
                case "firebaseCertificate": firebaseCertificate(c); break;
                case "ownAuthorities": ownAuthorities(c); break;
                case "reportedPackage": reportedPackage(c); break;
                case "fontResource": fontResource(c); break;
                case "holidayLaunch": holidayLaunch(c); break;
                case "windowWatch": windowWatch(c); break;
                case "listPages": listPages(c); break;
                case "messagesTab": messagesTab(c); break;
                case "imageOrder": imageOrder(c); break;
                case "closeupImage": closeupImage(c); break;
                case "pageImage": pageImage(c); break;
                case "originalRetry": originalRetry(c); break;
                case "topicSuggestions": topicSuggestions(c); break;
                case "inboxUpdates": inboxUpdates(c); break;
                case "feedbackFlyout": feedbackFlyout(c); break;
                case "recentSearchRows": recentSearchRows(c); break;
                case "recentSearchHeading": recentSearchHeading(c); break;
                case "closeupButtons": closeupButtons(c); break;
                case "closeupSearchLabel": closeupSearchLabel(c); break;
                case "closeupRemix": closeupRemix(c); break;
                case "closeupShuffles": closeupShuffles(c); break;
                case "closeupRemixedFrom": closeupRemixedFrom(c); break;
                case "closeupActionBar": closeupRows(c, false); break;
                case "closeupVisitSite": closeupRows(c, true); break;
                case "closeupSaveButton": closeupSaveButton(c); break;
                case "blackButtons": blackButtons(c); break;
                case "blackSearchGuides": blackSearchGuides(c); break;
                case "blackSettingsCard": blackSettingsCard(c); break;
                case "blackSearchBubbles": blackSearchBubbles(c); break;
                case "postedDate": postedDate(c); break;
                case "closeupGate": closeupGate(c); break;
                case "highlightRing": highlightRing(c); break;
                case "screenSleep": screenSleep(c); break;
                case "visualSearchThumbnails": visualSearchThumbnails(c); break;
                case "relatedPinsFold": relatedPinsFold(c); break;
                case "saveSheet": saveSheet(c); break;
                case "blackSheets": blackSheets(c); break;
                case "blackBoards": blackBoards(c); break;
                case "suggestedBoard": suggestedBoard(c); break;
                case "creatorHub": creatorHub(c); break;
                case "aiLabel": aiLabel(c); break;
                case "aiLabelFirst": aiLabelFirst(c); break;
                case "blurredPins": blurredPins(c); break;
                case "gridTitles": gridTitles(c); break;
                case "gridMenuButton": gridMenuButton(c); break;
                case "boardSaveSound": boardSaveSound(c); break;
                case "boardSavePause": boardSavePause(c); break;
                case "boardListHeight": boardListHeight(c); break;
                case "boardOrder": boardOrder(c); break;
                case "alwaysAsk": alwaysAsk(c); break;
                case "savesFirst": savesFirst(c); break;
                case "pinVideoAutoplay": pinVideoAutoplay(c); break;
                case "pinVideoSound": pinVideoSound(c); break;
                case "pinchZoom": pinchZoom(c); break;
                case "boardMenu": boardMenu(c); break;
                case "surveyPrompts": surveyPrompts(c); break;
                case "popupBanners": popupBanners(c); break;
                case "offlineBanner": offlineBanner(c); break;
                case "refreshPill": refreshPill(c); break;
                case "relatedPins": relatedPins(c); break;
                case "creatorName": creatorName(c); break;
                case "saveSound": saveSound(c); break;
                case "pinInvites": pinInvites(c); break;
                case "likeHistory": likeHistory(c); break;
                case "commentHistory": commentHistory(c); break;
                case "earlierLikes": earlierLikes(c); break;
                case "downloadToasts": downloadToasts(c); break;
                case "blackToasts": blackToasts(c); break;
                case "homeTabs": homeTabs(c); break;
                case "dealBoardTab": dealBoardTab(c); break;
                case "searchLanding": searchLanding(c); break;
                case "searchSuggestions": searchSuggestions(c); break;
                case "experimentGroup": experimentGroup(c); break;
                case "pinPageArrows": pinPageArrows(c); break;
                case "volumeKeys": volumeKeys(c); break;
                case "loadAhead": loadAhead(c); break;
                case "swipeBetweenPins": swipeBetweenPins(c); break;
                case "pinPageFullScreen": pinPageFullScreen(c); break;
                case "historyReturn": historyReturn(c); break;
                case "silentSaveTaps": silentSaveTaps(c); break;
                case "searchKeyboard": searchKeyboard(c); break;
                case "navBadge": navBadge(c); break;
                case "landingTab": landingTab(c); break;
                case "barNames": barNames(c); break;
                case "tips": tips(c); break;
                case "pinMenuRows": pinMenuRows(c); break;
                case "boardTabHeader": boardTabHeader(c); break;
                case "boardTabCovers": boardTabCovers(c); break;
                case "settings": settings(c); break;
                default: fail("unknown mutation kind " + c.target);
            }
        }
        for (String cap : owners.keySet()) if (!coveredCapabilities.contains(cap)) fail("capability has no compiled mutation contract: " + cap);
        for (Map.Entry<String, List<FeatureSite>> entry : patched.ownCalls.entrySet()) for (FeatureSite site : entry.getValue())
            if (!claimed.contains(site.key())) fail("unselected, duplicated or misrouted call " + entry.getKey() + " in " + site.method);
        for (Map.Entry<String, FeatureEdits> entry : edits.entrySet()) {
            Method original = clean.methods.get(entry.getKey());
            Method changed = patched.methods.get(entry.getKey());
            if (original != null && !normalized(original, null).equals(normalized(changed, entry.getValue())))
                fail(entry.getKey() + " changed original instructions, branches or exception ranges beyond its validated mutations");
        }
    }
}
