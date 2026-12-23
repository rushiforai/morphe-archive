package dexdiff;

import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Browser.*;
import static dexdiff.Comments.*;
import static dexdiff.Contracts.*;
import static dexdiff.FeedPage.*;
import static dexdiff.HoldToRepost.*;
import static dexdiff.Messages.*;
import static dexdiff.MetaAi.*;
import static dexdiff.Names.*;
import static dexdiff.Notifications.*;
import static dexdiff.PhotoMetadata.*;
import static dexdiff.PostFilters.*;
import static dexdiff.Prints.*;
import static dexdiff.PureBlack.*;
import static dexdiff.PushRegistration.*;
import static dexdiff.RecentSearches.*;
import static dexdiff.Registers.*;
import static dexdiff.ReturnRefresh.*;
import static dexdiff.SaveMedia.*;
import static dexdiff.SettingsRow.*;
import static dexdiff.ShareLinks.*;
import static dexdiff.ShareSuggestions.*;
import static dexdiff.Structure.*;
import static dexdiff.SuggestedUsers.*;
import static dexdiff.Support.*;
import static dexdiff.Trends.*;
import static dexdiff.Trust.*;
import static dexdiff.VideoAutoplay.*;
import static dexdiff.VideoLooping.*;

/** Which feature contracts apply to a build, and the scoped rules they share. */
final class Features {
    static void featureOmitted(String feature, Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        switch (feature) {
            case "hideSuggestedUsers": featureOmittedSuggested(clean, patched, cleanApk, patchedApk); break;
            case "hideLiveChats": break;
            case "hideAds":
                featureFalseStub(patched, ADS + "isAd(Ljava/lang/Object;)Z", true);
                String post = featurePost().type();
                featurePreserveTargets(clean, patched, m -> m.getDefiningClass().equals(post)
                        || m.getReturnType().equals("Z") && instructions(m).stream().anyMatch(i -> i instanceof WideLiteralInstruction
                                && (int) ((WideLiteralInstruction) i).getWideLiteral() == 0x8669a9b0)
                        || m.getDefiningClass().equals(PERMALINK_ADS_SOURCE));
                featureHostCalls(patched, PERMALINK_ADS, Map.of());
                break;
            case "sanitizeSharingLinks":
                featureHostCalls(patched, CLEAN_LINK, Map.of());
                featureHostCalls(patched, POST_LINK, Map.of());
                featureHostCalls(patched, IN_APP_LINK, Map.of());
                featureHostCalls(patched, STORY_LINK, Map.of());
                featureHostCalls(patched, REMEMBER_POST, Map.of());
                featureHostCalls(patched, REMEMBERED_POST, Map.of());
                featurePreserveTargets(clean, patched, m -> holds(m, "permalink", "XDTPermalinkResponse")
                        || m.getDefiningClass().equals(PERMALINK_REPOSITORY));
                break;
            case "openLinksExternally":
                featureHostCalls(patched, OPEN_LINK, Map.of());
                Method browserLauncher = featureTarget(clean, m -> holds(m, LAUNCHER_MESSAGE), "omitted browser launcher");
                BrowserSites browsers = featureBrowserSites(clean, browserLauncher);
                Set<String> browserMethods = new HashSet<>(List.of(featureSig(browserLauncher), featureSig(browserEntry(clean, browserLauncher))));
                for (BrowserSite site : browsers.hooks()) browserMethods.add(featureSig(site.stock()));
                for (Method kept : browsers.kept()) browserMethods.add(featureSig(kept));
                featurePreserveTargets(clean, patched, m -> browserMethods.contains(featureSig(m)));
                break;
            case "skipBatchAlarm": featureOmittedSkipBatchAlarm(clean, patched); break;
            case "disableAnalytics":
                featureHostCalls(patched, ENDPOINT, Map.of());
                featureOmittedNativeUploads(clean, patched);
                if (patched.containsKey(STATUS + "analyticsAddressMask()I")) requireFeature(featureConstant(patched, "analyticsAddressMask", "I") == 0,
                        "omitted analytics feature has nonzero address coverage");
                featurePreserveTargets(clean, patched, m -> holds(m, "/pigeon_nest", "/logging_client_events") || holds(m, LOGGING_URL)
                        || m.getName().equals("<init>") && holds(m, "analytics_endpoint"));
                break;
            case "disableVideoLooping": featureOmittedVideoLooping(clean, patched); break;
            case "fixPushRegistration": featureOmittedPushRegistration(clean, patched); break;
            case "holdToRepost": featureOmittedHoldToRepost(clean, patched); break;
            case "stripPhotoMetadata": featureOmittedPhotoMetadata(clean, patched); break;
            case "dontSaveRecentSearches": featureOmittedRecentSearches(clean, patched); break;
            case "hideTyping": featureOmittedTyping(clean, patched); break;
            case "hideSeen": featureOmittedSeen(clean, patched); break;
            case "hideNotificationPrompts": featureOmittedNotificationPrompts(clean, patched); break;
            case "hideTrends": featureOmittedTrends(clean, patched); break;
            case "hideActivitySuggestions": featureOmittedActivitySuggestions(clean, patched); break;
            case "hideShareSuggestions": featureOmittedShareSuggestions(clean, patched); break;
            case "restoreTrust":
                featureHostCalls(patched, SIGNERS, Map.of());
                featureHostCalls(patched, OPEN_REFUSED_TILE, Map.of());
                featurePreserveTargets(clean, patched, m -> !callSites(m, "Landroid/content/pm/SigningInfo;->getApkContentsSigners()[Landroid/content/pm/Signature;").isEmpty()
                        && !callSites(m, "Landroid/content/pm/SigningInfo;->getSigningCertificateHistory()[Landroid/content/pm/Signature;").isEmpty());
                Set<String> tiles = new HashSet<>();
                for (Method tile : featureShareTileLambdas(clean).lambdas()) tiles.add(featureSig(tile));
                featurePreserveTargets(clean, patched, m -> tiles.contains(featureSig(m)));
                break;
            case "returnRefresh": featureOmittedReturnRefresh(clean, patched); break;
            case "disableVideoAutoplay": featureOmittedVideoAutoplay(clean, patched); break;
            case "pureBlack": featureOmittedPureBlack(clean, patched); break;
            case "saveMedia": featureOmittedSaveMedia(clean, patched); break;
            case "filterComments": featureOmittedComments(patched); break;
            // Nothing of its own in Threads' code: its reads are the extension's, which Filter
            // comments writes too, and the feed filter's calls are checked below.
            case "filterFeedPosts": break;
            // Its two reads stay the extension's stubs, answering nothing; the feed filter's calls
            // are checked below. Hide AI-labeled posts and Filter feed posts ask for the reposted
            // post as well.
            case "hideReposts":
                boolean asked = false;
                for (String flag : List.of("hideAiLabeledPosts", "filterFeedPosts")) {
                    asked |= patched.containsKey(STATUS + flag + "()Z") && featureConstant(patched, flag, "Z") == 1;
                }
                if (!asked) featureFalseStub(patched, REPOSTED_POST, true);
                featureFalseStub(patched, POST_AUTHOR, true);
                break;
            case "hideAiLabeledPosts":
                featureFalseStub(patched, AI_LABEL_TEXT, true);
                featureFalseStub(patched, AI_DETECTION, true);
                break;
            case "hideMetaAi": featureOmittedMetaAi(patched); break;
            case "settingsRow": featureOmittedSettingsRow(clean, patched); break;
            default: throw new IllegalArgumentException("Unknown omitted feature " + feature);
        }
        if (feature.equals("hideAds") || feature.equals("hideSuggestedUsers") || feature.equals("hideLiveChats")
                || feature.equals("hideTrends")) {
            // The feed filter stays in while any family that rides it is selected: Hide reposts, Hide
            // AI-labeled posts and Filter feed posts use the same boundary, with Hide ads and Hide
            // suggested users both left out.
            boolean feed = false;
            for (String flag : List.of("hideAds", "hideSuggestedUsers", "hideLiveChats", "hideTrends", "hideReposts", "hideAiLabeledPosts", "filterFeedPosts")) if (patched.containsKey(STATUS + flag + "()Z")) feed |= featureConstant(patched, flag, "Z") == 1;
            if (!feed) {
                featureHostCalls(patched, FILTER_PAGE, Map.of());
                featureFalseStub(patched, ADS + "itemMedia(Ljava/lang/Object;)Ljava/lang/Object;", true);
                featurePreserveTargets(clean, patched, m -> m.getDefiningClass().equals(FEED));
            }
            boolean unit = false;
            for (String flag : List.of("hideAds", "hideLiveChats", "hideTrends")) if (patched.containsKey(STATUS + flag + "()Z")) unit |= featureConstant(patched, flag, "Z") == 1;
            if (!unit) {
                featureFalseStub(patched, ADS + "itemUnitType(Ljava/lang/Object;)Ljava/lang/Object;", true);
            }
        }
    }

    static List<String> checkThreadsFeatures(File cleanApk, File patchedApk, Set<String> rules,
            Set<String> selected) throws Exception {
        Map<String, List<Method>> patched = featureMethods(patchedApk, null);
        Map<String, List<Method>> clean = null;
        Map<String, String> parents = new HashMap<>();
        boolean hasPayload = patched.keySet().stream().anyMatch(s -> s.startsWith(ADS)
                || s.startsWith(ENDPOINT.substring(0, ENDPOINT.indexOf("->") + 2))
                || s.startsWith(CLEAN_LINK.substring(0, CLEAN_LINK.indexOf("->") + 2))
                || s.startsWith(SIGNERS.substring(0, SIGNERS.indexOf("->") + 2)));
        List<String> findings = new ArrayList<>();
        if (selected != null) for (String feature : selected) if (!rules.contains(feature))
            findings.add("contract: selected feature has no contract: " + feature);
        for (String feature : rules) {
            try {
                // The settings row has no status: HushThreads settings adds it, and every other patch
                // depends on that one (verify-injected-registers.ps1 counts a selected patch's
                // dependencies as selected). Without a selection, the row belongs to every bundle
                // whose extension carries it, and a bundle whose extension has none came before the
                // row and is read as leaving it out, the way bundles from before Open links in browser are.
                if (feature.equals("settingsRow")) {
                    if (selected == null && !hasPayload) {
                        System.out.println("[diff] threads-feature " + feature + ": no feature payload");
                        continue;
                    }
                    boolean on = selected != null ? selected.contains(feature) : patched.containsKey(ADD_ROW);
                    if (on || hasPayload) {
                        if (clean == null) clean = featureMethods(cleanApk, parents);
                        if (on) featureSettingsRow(clean, patched, patchedApk);
                        else featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    }
                    System.out.println("[diff] threads-feature " + feature + ": " + (on ? "verified" : "omitted"));
                    continue;
                }
                boolean hasStatus = patched.containsKey(STATUS + feature + "()Z");
                if (!hasStatus && selected != null && !selected.contains(feature)) {
                    if (hasPayload) {
                        if (clean == null) clean = featureMethods(cleanApk, parents);
                        featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    }
                    System.out.println("[diff] threads-feature " + feature + ": omitted");
                    continue;
                }
                // Historical bundles predate these independently selectable families. Existing
                // families still require their statuses whenever an extension payload exists.
                if (!hasStatus && selected == null && (feature.equals("hideSuggestedUsers") || feature.equals("openLinksExternally")
                        || feature.equals("returnRefresh") || feature.equals("disableVideoAutoplay") || feature.equals("pureBlack")
                        || feature.equals("saveMedia") || LATER_FEATURES.contains(feature))) {
                    if (hasPayload) {
                        if (clean == null) clean = featureMethods(cleanApk, parents);
                        featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    }
                    System.out.println("[diff] threads-feature " + feature + ": omitted");
                    continue;
                }
                if (!hasStatus && selected == null && !hasPayload) {
                    System.out.println("[diff] threads-feature " + feature + ": no feature payload");
                    continue;
                }
                int flag = featureConstant(patched, feature, "Z");
                requireFeature(flag == 0 || flag == 1, feature + " status is not boolean");
                if (selected != null) requireFeature((flag == 1) == selected.contains(feature), feature + " status disagrees with the selected patches");
                if (flag == 0) {
                    if (clean == null) clean = featureMethods(cleanApk, parents);
                    featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    System.out.println("[diff] threads-feature " + feature + ": omitted");
                    continue;
                }
                if (clean == null) clean = featureMethods(cleanApk, parents);
                switch (feature) {
                    case "hideAds": featureFeed(clean, patched); break;
                    case "hideSuggestedUsers": featureSuggested(clean, patched, cleanApk, patchedApk); break;
                    case "hideLiveChats": featureLiveChats(clean, patched); break;
                    case "sanitizeSharingLinks": featureLinks(clean, patched, parents); break;
                    case "openLinksExternally": featureBrowser(clean, patched); break;
                    case "skipBatchAlarm": featureSkipBatchAlarm(clean, patched); break;
                    case "disableAnalytics": featureAnalytics(clean, patched); break;
                    case "restoreTrust": featureTrust(clean, patched); break;
                    case "disableVideoLooping": featureVideoLooping(clean, patched); break;
                    case "fixPushRegistration": featurePushRegistration(clean, patched); break;
                    case "holdToRepost": featureHoldToRepost(clean, patched); break;
                    case "stripPhotoMetadata": featurePhotoMetadata(clean, patched); break;
                    case "dontSaveRecentSearches": featureRecentSearches(clean, patched); break;
                    case "hideTyping": featureTyping(clean, patched); break;
                    case "hideSeen": featureSeen(clean, patched); break;
                    case "hideNotificationPrompts": featureNotificationPrompts(clean, patched); break;
                    case "hideTrends": featureTrends(clean, patched); break;
                    case "hideActivitySuggestions": featureActivitySuggestions(clean, patched); break;
                    case "hideShareSuggestions": featureShareSuggestions(clean, patched); break;
                    case "returnRefresh": featureReturnRefresh(clean, patched); break;
                    case "disableVideoAutoplay": featureVideoAutoplay(clean, patched); break;
                    case "pureBlack": featurePureBlack(clean, patched); break;
                    case "saveMedia": featureSaveMedia(clean, patched, cleanApk, patchedApk); break;
                    case "filterComments": featureComments(clean, patched); break;
                    case "filterFeedPosts": featureFeedPosts(clean, patched); break;
                    case "hideReposts": featureReposts(clean, patched); break;
                    case "hideAiLabeledPosts": featureAiLabels(clean, patched); break;
                    case "hideMetaAi": featureMetaAi(patched); break;
                    default: throw new IllegalArgumentException("Unknown feature " + feature);
                }
                featureScopedRules(feature, patched, cleanApk);
                System.out.println("[diff] threads-feature " + feature + ": verified");
            } catch (IllegalArgumentException | ClassCastException | IndexOutOfBoundsException ex) {
                findings.add("contract: " + feature + ": " + ex.getMessage());
            }
        }
        return findings;
    }

    /**
     * The features added after v0.0.19, whose status a bundle from before them doesn't have: without
     * a selection, such a bundle is read as leaving them out.
     */
    static final Set<String> LATER_FEATURES = Set.of("hideLiveChats", "skipBatchAlarm", "disableVideoLooping", "fixPushRegistration", "dontSaveRecentSearches",
            "hideTyping", "hideSeen", "stripPhotoMetadata", "holdToRepost", "hideNotificationPrompts", "filterFeedPosts", "hideReposts", "hideAiLabeledPosts", "hideMetaAi", "hideTrends", "hideActivitySuggestions", "hideShareSuggestions");

    /**
     * Holds the rules the contract file scopes to [feature] to a build its check found the feature
     * in, read off the patched build's methods the way structuralPass reads the others: a start-call,
     * next-call, sole-call or once-call rule picks its method among the host's by its strings and
     * shape, and a first-call outside rule reads the first call its method makes.
     */
    static void featureScopedRules(String feature, Map<String, List<Method>> patched, File cleanApk) throws Exception {
        List<Contract> rules = SCOPED_RULES.getOrDefault(feature, List.of());
        if (rules.isEmpty()) return;
        List<Contract> picking = new ArrayList<>();
        Map<Contract, List<Holder>> holders = new LinkedHashMap<>();
        Set<String> strings = new HashSet<>();
        Map<String, List<String>> callers = new HashMap<>();
        for (Contract rule : rules) {
            if (!rule.picks()) continue;
            picking.add(rule);
            holders.put(rule, new ArrayList<>());
            strings.addAll(rule.strings);
            callers.put(rule.callee, new ArrayList<>());
        }
        if (!picking.isEmpty()) for (Map.Entry<String, List<Method>> e : patched.entrySet()) for (Method m : e.getValue()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            Tells tells = Tells.of(m);
            if (strings.stream().noneMatch(tells::mayLoad) && callers.keySet().stream().noneMatch(tells::mayCall)) continue;
            recordHolders(e.getKey(), m, picking, strings, holders);
            for (Instruction i : m.getImplementation().getInstructions()) {
                if (!(i instanceof ReferenceInstruction) || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
                List<String> calling = callers.get(((ReferenceInstruction) i).getReference().toString());
                if (calling != null && !calling.contains(e.getKey())) calling.add(e.getKey());
            }
        }
        List<String> findings = new ArrayList<>();
        for (Contract rule : rules) {
            if (rule.picks()) {
                checkPicked(rule, holders.get(rule), callers.get(rule.callee), cleanApk, findings);
                continue;
            }
            List<Method> stub = patched.getOrDefault(rule.callee, List.of());
            String call = stub.size() == 1 ? firstCallOutside(stub.get(0), rule.target) : null;
            String described = "contract first-call " + rule.callee + " outside " + rule.target;
            if (call == null) {
                System.out.println("[diff] " + described + ": " + stub.size() + " definitions");
                findings.add("contract: " + rule.callee + " has " + stub.size() + " definitions in the APK, not one");
            } else if (call.isEmpty()) {
                System.out.println("[diff] " + described + ": no call outside it before its first return");
                findings.add("contract: " + rule.callee + " returns before it calls a method outside " + rule.target
                        + ", so the patch didn't fill it");
            } else {
                System.out.println("[diff] " + described + ": calls " + call + " before its first return");
            }
        }
        requireFeature(findings.isEmpty(), String.join("; ", findings));
    }
}
