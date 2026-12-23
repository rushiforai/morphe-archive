package dexdiff;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static dexdiff.FeedPage.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Hide the trends ticker and promo cards. */
final class Trends {
    static final String TRENDS = "Lapp/morphe/extension/hushthreads/ads/FeedTrends;->";
    static final String TRENDS_TICKER = TRENDS + "ticker(I)Z";
    static final String TRENDS_WELCOME = TRENDS + "welcomeCard()Z";
    static final String TICKER_REPOSITORY = "Lcom/instagram/barcelona/feed/trends/CommunityTrendsTickerRepository;";
    static final String TICKER_FETCH = "Lcom/instagram/barcelona/feed/trends/CommunityTrendsTickerRepository$fetch$1;";
    static final String WELCOME_USE_CASE = "Lcom/instagram/barcelona/feed/viewmodel/WelcomeCardUseCase;";
    static final String WELCOME_REPOSITORY = "Lcom/instagram/barcelona/feed/welcomecard/WelcomeCardNuxRepository;";
    /** Threads' interface for asking a server switch. */
    static final String SERVER_SWITCH = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;";

    /**
     * The ticker's fetch, its branch on its server switch and the register holding the answer; the
     * welcome card use case, its call for the card and the Unit it answers after.
     */
    record TrendSites(Method fetch, int branch, int answer, Method useCase, int call, int done) {}

    /**
     * Read off the clean build as the patch reads them: the ticker repository's one method making its
     * fetch coroutine, whose one boolean interface question taking a long is kept and branched on at
     * once, and the welcome card use case's one call into the welcome card repository, followed by
     * a read of Unit it returns.
     */
    static TrendSites featureTrendSites(Map<String, List<Method>> clean) {
        Method fetch = featureTarget(clean, m -> m.getDefiningClass().equals(TICKER_REPOSITORY) && instructions(m).stream()
                .anyMatch(i -> i.getOpcode() == Opcode.NEW_INSTANCE && reference(i).equals(TICKER_FETCH)), "trends ticker fetch");
        List<Instruction> f = instructions(fetch);
        int ask = featureOne(java.util.stream.IntStream.range(0, f.size()).boxed().filter(k -> f.get(k).getOpcode() == Opcode.INVOKE_INTERFACE
                && ((ReferenceInstruction) f.get(k)).getReference() instanceof MethodReference m && m.getDefiningClass().equals(SERVER_SWITCH)
                && m.getReturnType().equals("Z") && String.join("", m.getParameterTypes()).equals("J")).toList(),
                "the ticker fetch's server switch question");
        requireFeature(ask + 2 < f.size() && f.get(ask + 1).getOpcode() == Opcode.MOVE_RESULT
                && (f.get(ask + 2).getOpcode() == Opcode.IF_EQZ || f.get(ask + 2).getOpcode() == Opcode.IF_NEZ)
                && registerA(f.get(ask + 2)) == registerA(f.get(ask + 1)),
                featureSig(fetch) + " doesn't branch on its server switch right after asking");
        Method useCase = featureTarget(clean, m -> m.getDefiningClass().equals(WELCOME_USE_CASE) && instructions(m).stream()
                .anyMatch(i -> i.getOpcode() == Opcode.INVOKE_VIRTUAL && reference(i).startsWith(WELCOME_REPOSITORY + "->")), "welcome card use case");
        List<Instruction> u = instructions(useCase);
        int call = featureOne(java.util.stream.IntStream.range(0, u.size()).boxed().filter(k -> u.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL
                && reference(u.get(k)).startsWith(WELCOME_REPOSITORY + "->")).toList(), "the welcome card use case's call for the card");
        int done = -1;
        for (int k = call + 1; k + 1 < u.size() && done < 0; k++) {
            if (u.get(k).getOpcode() == Opcode.SGET_OBJECT && reference(u.get(k)).equals("Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;")
                    && u.get(k + 1).getOpcode() == Opcode.RETURN_OBJECT) done = k;
        }
        requireFeature(done > 0, featureSig(useCase) + " doesn't answer Unit after its call for the card");
        return new TrendSites(fetch, ask + 2, registerA(f.get(ask + 1)), useCase, call, done);
    }

    /**
     * Hide trends and promo cards: the ticker's fetch hands its server switch's answer to the
     * extension where it branches on it, the welcome card use case asks the extension before its
     * call for the card and goes to its Unit answer on a no, in a register that call doesn't read,
     * and the trending topic cards ride the feed page filter through itemUnitType. Nothing else in
     * Threads asks either question.
     */
    static void featureTrends(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        TrendSites sites = featureTrendSites(clean);
        String fetch = featureSig(sites.fetch()), useCase = featureSig(sites.useCase());
        System.out.println("[diff] threads-feature hideTrends: the ticker's fetch is " + fetch + ", the welcome card's use case " + useCase);
        featureBody(sites.fetch(), featureMethod(patched, fetch), 0, Map.of(sites.branch(), sites.answer()), TRENDS_TICKER);
        int[] read = invokeRegisters(instructions(sites.useCase()).get(sites.call()));
        FeatureInsert ask = (now, at) -> {
            int unit = at + 3 + sites.done() - sites.call();
            requireFeature(unit < now.size() && isStaticInvoke(now.get(at).getOpcode()) && reference(now.get(at)).equals(TRENDS_WELCOME)
                    && invokeRegisters(now.get(at)).length == 0 && now.get(at + 1).getOpcode() == Opcode.MOVE_RESULT,
                    useCase + " doesn't ask " + TRENDS_WELCOME + " before its call for the card");
            int answer = registerA(now.get(at + 1));
            requireFeature(Arrays.stream(read).noneMatch(r -> r == answer),
                    useCase + " keeps " + TRENDS_WELCOME + "'s answer in v" + answer + ", which its call for the card reads");
            requireFeature(featureBranch(now.get(at + 2), Opcode.IF_EQZ, answer, featureUnits(now, at + 2, unit)),
                    useCase + " doesn't go to its Unit answer on " + TRENDS_WELCOME + "'s no");
            return 3;
        };
        featureBody(sites.useCase(), featureMethod(patched, useCase), 0, Map.of(), TRENDS_WELCOME, null, Map.of(sites.call(), ask));
        featureHostCalls(patched, TRENDS_TICKER, Map.of(fetch, 1));
        featureHostCalls(patched, TRENDS_WELCOME, Map.of(useCase, 1));
        featureUnitTypeRead(clean, patched, "TRENDING_TOPICS", "TRENDING_TOPICS_INSPIRATION");
    }

    /** Left out, the ticker's fetch and the welcome card use case are as Threads shipped them, and nothing asks the extension. */
    static void featureOmittedTrends(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, TRENDS_TICKER, Map.of());
        featureHostCalls(patched, TRENDS_WELCOME, Map.of());
        TrendSites sites = featureTrendSites(clean);
        featureShipped(patched, sites.fetch());
        featureShipped(patched, sites.useCase());
    }
}
