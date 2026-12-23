package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** The feed page: ads, live chats, item types and a post's ads page. */
final class FeedPage {
    /**
     * The merge's parameters, each a type or the start of one, as the patch's fingerprint names them.
     * 455 added the Set after the page, which renamed its lambda $2$2, and 458 a second Function0
     * after the first.
     */
    static final List<String> MERGE_PARAMETERS = List.of("L", "Ljava/lang/Integer;", "Ljava/lang/String;", "Ljava/lang/String;",
            "Ljava/util/List;", "Ljava/util/Set;", "L", FUNCTION0, FUNCTION0, "Lkotlin/jvm/functions/Function3;", "Z");

    static Method featureMerge(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> m.getDefiningClass().equals(FEED)
                && m.getReturnType().equals("Ljava/lang/Object;") && m.getParameterTypes().size() == MERGE_PARAMETERS.size()
                && java.util.stream.IntStream.range(0, MERGE_PARAMETERS.size())
                        .allMatch(n -> m.getParameterTypes().get(n).toString().startsWith(MERGE_PARAMETERS.get(n)))
                && instructions(m).stream().anyMatch(i -> reference(i).startsWith(FEED.substring(0, FEED.length() - 1)
                        + "$addAndSaveItemsFromFeedFetchSuccess$2$2;-><init>(")), "feed merge");
    }

    /**
     * The feed item's own getter for its post, read off the merge as the patches read it: a
     * no-argument invoke-virtual answering the post's model, on a receiver the merge last wrote by a
     * cast to the getter's own class.
     */
    static MethodReference featureStockMedia(Map<String, List<Method>> clean) {
        String post = featurePost().type();
        List<Instruction> body = instructions(featureMerge(clean));
        Map<String, MethodReference> getters = new TreeMap<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            if ((i.getOpcode() != Opcode.INVOKE_VIRTUAL && i.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference m)
                    || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals(post) || m.getDefiningClass().equals(post)) continue;
            int receiver = invokeRegisters(i)[0];
            Instruction last = null;
            for (int n = k - 1; n >= 0 && last == null; n--) {
                Instruction w = body.get(n);
                if (w.getOpcode().setsRegister() && (registerA(w) == receiver || w.getOpcode().setsWideRegister() && registerA(w) == receiver - 1)) last = w;
            }
            if (last != null && last.getOpcode() == Opcode.CHECK_CAST && reference(last).equals(m.getDefiningClass())) getters.put(featureSig(m), m);
        }
        return featureOne(new ArrayList<>(getters.values()), "stock feed-item post getter");
    }

    static MethodReference featureFeedPage(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method merge = featureMerge(clean);
        int parameter = merge.getImplementation().getRegisterCount() - merge.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        for (int n = 0; n < 4; n++) parameter += slots(merge.getParameterTypes().get(n).toString());
        Method actual = featureMethod(patched, featureSig(merge));
        featureCall(instructions(actual), 0, FILTER_PAGE, parameter, parameter);
        featureBody(merge, actual, 2, Map.of(), FILTER_PAGE);
        featureHostCalls(patched, FILTER_PAGE, Map.of(featureSig(merge), 1));

        Method getter = featureMethod(patched, ADS + "itemMedia(Ljava/lang/Object;)Ljava/lang/Object;");
        List<Instruction> g = instructions(getter);
        requireFeature(g.size() == 8 && g.get(0).getOpcode() == Opcode.INSTANCE_OF
                && g.get(1).getOpcode() == Opcode.IF_EQZ && g.get(2).getOpcode() == Opcode.CHECK_CAST
                && g.get(3).getOpcode() == Opcode.INVOKE_VIRTUAL
                && g.get(4).getOpcode() == Opcode.MOVE_RESULT_OBJECT && g.get(5).getOpcode() == Opcode.RETURN_OBJECT
                && g.get(6).getOpcode() == Opcode.CONST_4 && g.get(7).getOpcode() == Opcode.RETURN_OBJECT,
                "itemMedia is still a stub or has a different typed-accessor shape");
        MethodReference mediaGetter = (MethodReference) ((ReferenceInstruction) g.get(3)).getReference();
        String owner = mediaGetter.getDefiningClass(), post = featurePost().type();
        requireFeature(mediaGetter.getParameterTypes().isEmpty() && mediaGetter.getReturnType().equals(post)
                && !owner.equals(post) && reference(g.get(0)).equals(owner) && reference(g.get(2)).equals(owner)
                && callSites(merge, featureSig(mediaGetter)).size() > 0,
                "itemMedia does not call the feed item's stock post getter");
        Method declared = featureMethod(clean, featureSig(mediaGetter));
        requireFeature(!AccessFlags.STATIC.isSet(declared.getAccessFlags()), "itemMedia's getter is not an instance method");
        featureBody(declared, featureMethod(patched, featureSig(declared)), 0, Map.of(), "");
        int input = getter.getImplementation().getRegisterCount() - 1;
        requireFeature(((TwoRegisterInstruction) g.get(0)).getRegisterA() == 0
                && ((TwoRegisterInstruction) g.get(0)).getRegisterB() == input
                && ((OneRegisterInstruction) g.get(1)).getRegisterA() == 0
                && ((OneRegisterInstruction) g.get(2)).getRegisterA() == input
                && Arrays.equals(invokeRegisters(g.get(3)), new int[]{input})
                && ((OneRegisterInstruction) g.get(4)).getRegisterA() == 0
                && ((OneRegisterInstruction) g.get(5)).getRegisterA() == 0
                && ((WideLiteralInstruction) g.get(6)).getWideLiteral() == 0
                && ((OneRegisterInstruction) g.get(6)).getRegisterA() == 0
                && ((OneRegisterInstruction) g.get(7)).getRegisterA() == 0, "itemMedia uses the wrong registers");
        Layout getterLayout = new Layout(getter.getImplementation());
        requireFeature(getterLayout.addresses.get(1) + ((OffsetInstruction) g.get(1)).getCodeOffset()
                == getterLayout.addresses.get(6), "itemMedia's non-item branch does not return null");
        requireFeature(AccessFlags.STATIC.isSet(getter.getAccessFlags())
                && getter.getImplementation().getTryBlocks().isEmpty(), "itemMedia is not an unprotected static accessor");
        return mediaGetter;
    }

    static void featureFeed(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureFeedPage(clean, patched);
        String post = featurePost().type();
        Method ad = featureMethod(patched, ADS + "isAd(Ljava/lang/Object;)Z");
        List<Instruction> a = instructions(ad);
        requireFeature(a.size() == 4 && a.get(0).getOpcode() == Opcode.CHECK_CAST && reference(a.get(0)).equals(post)
                && a.get(1).getOpcode() == Opcode.INVOKE_VIRTUAL && a.get(2).getOpcode() == Opcode.MOVE_RESULT
                && a.get(3).getOpcode() == Opcode.RETURN, "isAd is still a stub or lacks the post check");
        MethodReference adCall = (MethodReference) ((ReferenceInstruction) a.get(1)).getReference();
        Method adMethod = featureMethod(clean, featureSig(adCall));
        requireFeature(adCall.getDefiningClass().equals(post) && adCall.getParameterTypes().isEmpty()
                && adCall.getReturnType().equals("Z") && !AccessFlags.STATIC.isSet(adMethod.getAccessFlags()),
                "isAd calls a different post method");
        Method injected = featureTarget(clean, m -> AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("Z") && m.getParameterTypes().size() == 1
                && instructions(m).stream().anyMatch(i -> i instanceof WideLiteralInstruction
                        && (int) ((WideLiteralInstruction) i).getWideLiteral() == 0x8669a9b0)
                && instructions(m).stream().anyMatch(i -> i instanceof WideLiteralInstruction
                        && (int) ((WideLiteralInstruction) i).getWideLiteral() == "injected".hashCode()), "injected ad check");
        List<Instruction> predicate = instructions(adMethod);
        List<Integer> checks = callSites(predicate, featureSig(injected));
        requireFeature(checks.size() == 1 && checks.get(0) == predicate.size() - 3
                && isStaticInvoke(predicate.get(predicate.size() - 3).getOpcode())
                && predicate.get(predicate.size() - 2).getOpcode() == Opcode.MOVE_RESULT
                && predicate.get(predicate.size() - 1).getOpcode() == Opcode.RETURN
                && ((OneRegisterInstruction) predicate.get(predicate.size() - 2)).getRegisterA()
                        == ((OneRegisterInstruction) predicate.get(predicate.size() - 1)).getRegisterA()
                && adMethod.getImplementation().getTryBlocks().isEmpty()
                && predicate.subList(0, predicate.size() - 1).stream().allMatch(i -> i.getOpcode().canContinue()
                        && !(i instanceof OffsetInstruction)), "isAd does not directly return the injected ad result");
        featureBody(adMethod, featureMethod(patched, featureSig(adMethod)), 0, Map.of(), "");
        featureBody(injected, featureMethod(patched, featureSig(injected)), 0, Map.of(), "");
        int adInput = ad.getImplementation().getRegisterCount() - 1;
        requireFeature(((OneRegisterInstruction) a.get(0)).getRegisterA() == adInput
                && Arrays.equals(invokeRegisters(a.get(1)), new int[]{adInput})
                && ((OneRegisterInstruction) a.get(2)).getRegisterA() == ((OneRegisterInstruction) a.get(3)).getRegisterA(),
                "isAd uses the wrong receiver or result");
        // A build whose extension can't take an opened post's ads out predates that hook.
        if (patched.containsKey(PERMALINK_ADS)) featurePermalinkAds(clean, patched);
    }

    static void featureLiveChats(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureUnitTypeRead(clean, patched, "LIVE_CHAT_IN_FEED_UNIT", "text_app_live_chat_in_feed_unit");
    }

    /**
     * The feed page filter, and itemUnitType reading the feed item's own unit type field: the one its
     * feedItemType getter answers, of the enum that names every one of [kinds].
     */
    static void featureUnitTypeRead(Map<String, List<Method>> clean, Map<String, List<Method>> patched, String... kinds) {
        MethodReference mediaGetter = featureFeedPage(clean, patched);
        String owner = mediaGetter.getDefiningClass();
        Method unitType = featureMethod(patched, ADS + "itemUnitType(Ljava/lang/Object;)Ljava/lang/Object;");
        List<Instruction> u = instructions(unitType);
        requireFeature(u.size() == 7 && u.get(0).getOpcode() == Opcode.INSTANCE_OF
                && u.get(1).getOpcode() == Opcode.IF_EQZ && u.get(2).getOpcode() == Opcode.CHECK_CAST
                && u.get(3).getOpcode() == Opcode.IGET_OBJECT && u.get(4).getOpcode() == Opcode.RETURN_OBJECT
                && u.get(5).getOpcode() == Opcode.CONST_4 && u.get(6).getOpcode() == Opcode.RETURN_OBJECT,
                "itemUnitType is still a stub or has a different typed-accessor shape");
        FieldReference field = (FieldReference) ((ReferenceInstruction) u.get(3)).getReference();
        requireFeature(reference(u.get(0)).equals(owner) && reference(u.get(2)).equals(owner)
                && field.getDefiningClass().equals(owner),
                "itemUnitType does not read the feed item's unit type field");
        int input = unitType.getImplementation().getRegisterCount() - 1;
        requireFeature(((TwoRegisterInstruction) u.get(0)).getRegisterA() == 0
                && ((TwoRegisterInstruction) u.get(0)).getRegisterB() == input
                && ((OneRegisterInstruction) u.get(1)).getRegisterA() == 0
                && ((OneRegisterInstruction) u.get(2)).getRegisterA() == input
                && ((TwoRegisterInstruction) u.get(3)).getRegisterA() == 0
                && ((TwoRegisterInstruction) u.get(3)).getRegisterB() == input
                && ((OneRegisterInstruction) u.get(4)).getRegisterA() == 0
                && ((WideLiteralInstruction) u.get(5)).getWideLiteral() == 0
                && ((OneRegisterInstruction) u.get(5)).getRegisterA() == 0
                && ((OneRegisterInstruction) u.get(6)).getRegisterA() == 0,
                "itemUnitType uses the wrong registers");
        Layout unitLayout = new Layout(unitType.getImplementation());
        requireFeature(unitLayout.addresses.get(1) + ((OffsetInstruction) u.get(1)).getCodeOffset()
                == unitLayout.addresses.get(5), "itemUnitType's non-item branch does not return null");
        requireFeature(AccessFlags.STATIC.isSet(unitType.getAccessFlags())
                && unitType.getImplementation().getTryBlocks().isEmpty(),
                "itemUnitType is not an unprotected static accessor");
        Method enumInit = featureTarget(clean, m -> m.getDefiningClass().equals(field.getType())
                && m.getName().equals("<clinit>"), "feed unit type enum initializer");
        requireFeature(holds(enumInit, kinds),
                "feed unit type enum " + field.getType() + " doesn't name all of " + String.join(", ", kinds));
    }

    /**
     * An opened post's ads: the fetcher builds its one result from the list it read the ads into,
     * and that list goes through the extension right before the result is made. A branch into the
     * new-instance would skip the hook, so featureBody wants every way in to land on the hook.
     */
    static void featurePermalinkAds(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method fetch = featureTarget(clean, m -> m.getDefiningClass().equals(PERMALINK_ADS_SOURCE)
                && holds(m, "text_feed/threads_permalink_ads/"), "opened post ad fetcher");
        List<Instruction> body = instructions(fetch);
        List<Integer> sites = new ArrayList<>();
        for (int k = 1; k + 1 < body.size(); k++) {
            Instruction made = body.get(k - 1), init = body.get(k), back = body.get(k + 1);
            if (init.getOpcode() != Opcode.INVOKE_DIRECT || !(((ReferenceInstruction) init).getReference() instanceof MethodReference)) continue;
            MethodReference ctor = (MethodReference) ((ReferenceInstruction) init).getReference();
            int[] args = invokeRegisters(init);
            if (ctor.getName().equals("<init>") && String.join("", ctor.getParameterTypes()).equals("Ljava/util/List;I")
                    && made.getOpcode() == Opcode.NEW_INSTANCE && reference(made).equals(ctor.getDefiningClass())
                    && ((OneRegisterInstruction) made).getRegisterA() == args[0]
                    && back.getOpcode() == Opcode.RETURN_OBJECT && ((OneRegisterInstruction) back).getRegisterA() == args[0]) sites.add(k - 1);
        }
        requireFeature(sites.size() == 1, "opened post ad fetcher builds " + sites.size() + " results from a List");
        int made = sites.get(0);
        int[] args = invokeRegisters(body.get(made + 1));
        requireFeature(args[1] != args[0], "opened post ad fetcher builds its result from itself");
        featureBody(fetch, featureMethod(patched, featureSig(fetch)), 0, Map.of(made, args[1]), PERMALINK_ADS);
        featureHostCalls(patched, PERMALINK_ADS, Map.of(featureSig(fetch), 1));
    }
}
