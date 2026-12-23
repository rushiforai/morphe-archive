package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Prints.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Open links externally. */
final class Browser {
    /**
     * Open links in browser: Threads' browser launcher asks the extension first. Its first seven
     * instructions copy this into a local, read the context and the link from the launcher's fields,
     * call the extension, and return when the link went out. A kept link falls through to the stock
     * launcher, unchanged. 458 moves the launcher's work into a static method that takes the
     * launcher first, and the hook goes in the one instance method of its class that runs it; the
     * fields are still read off the work.
     */
    static void featureBrowser(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        // 456 on, the launcher takes a boolean, so this sits below the parameters' words.
        Method work = featureTarget(clean, m -> m.getReturnType().equals("V") && holds(m, LAUNCHER_MESSAGE)
                && (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || browserTakesItself(m)), "browser launcher");
        Method stock = browserEntry(clean, work);
        int locals = featureThis(stock);
        String linkField = featureLauncherLink(work);
        String contextField = featureOne(instructions(work).stream().filter(i -> i instanceof ReferenceInstruction r
                && r.getReference() instanceof FieldReference f && f.getType().equals("Landroid/content/Context;")).map(Support::reference).distinct().toList(),
                "browser launcher's context field");
        Method actual = featureMethod(patched, featureSig(stock));
        List<Instruction> body = instructions(actual);
        requireFeature(body.size() >= 7 && body.subList(0, 7).stream().map(Instruction::getOpcode).toList().equals(List.of(
                Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID))
                && reference(body.get(3)).equals(OPEN_LINK), "browser launcher hook is missing");
        TwoRegisterInstruction self = (TwoRegisterInstruction) body.get(0), context = (TwoRegisterInstruction) body.get(1), url = (TwoRegisterInstruction) body.get(2);
        int result = registerA(body.get(4));
        requireFeature(self.getRegisterB() == locals && self.getRegisterA() < locals
                && context.getRegisterB() == self.getRegisterA() && url.getRegisterB() == self.getRegisterA()
                && reference(body.get(1)).equals(contextField) && reference(body.get(2)).equals(linkField)
                && Arrays.equals(invokeRegisters(body.get(3)), new int[]{context.getRegisterA(), url.getRegisterA()})
                && context.getRegisterA() != url.getRegisterA() && context.getRegisterA() < locals && url.getRegisterA() < locals
                && result < locals && registerA(body.get(5)) == result,
                "browser launcher hook passes the wrong context or link");
        Layout layout = new Layout(actual.getImplementation());
        requireFeature(browserDestination(layout, 5) == 7, "a link that stays doesn't fall through to the launcher");
        featureBody(stock, actual, 7, Map.of(), OPEN_LINK);
        if (work != stock) featureBody(work, featureMethod(patched, featureSig(work)), 0, Map.of(), "");
        Map<String, Integer> expected = new HashMap<>(Map.of(featureSig(stock), 1));
        BrowserSites direct = featureBrowserSites(clean, work);
        for (BrowserSite site : direct.hooks()) {
            Method changed = featureMethod(patched, featureSig(site.stock()));
            int size = featureBrowserGuard(site, changed, instructions(changed));
            if (site.at() == 0) featureBody(site.stock(), changed, size, Map.of(), OPEN_LINK);
            else featureBody(site.stock(), changed, 0, Map.of(), OPEN_LINK, null, Map.of(site.at(), (b, n) -> size));
            expected.put(featureSig(site.stock()), 1);
        }
        for (Method kept : direct.kept()) featureBody(kept, featureMethod(patched, featureSig(kept)), 0, Map.of(), "");
        featureHostCalls(patched, OPEN_LINK, expected);
    }

    /** 458's launcher work: a static method that takes its own class first. */
    static boolean browserTakesItself(Method m) {
        return AccessFlags.STATIC.isSet(m.getAccessFlags()) && !m.getParameterTypes().isEmpty()
                && m.getParameterTypes().get(0).toString().equals(m.getDefiningClass());
    }

    /** Where the launcher's callers go in: the launcher, or for 458's static work, the one instance method of its class that runs it. */
    static Method browserEntry(Map<String, List<Method>> clean, Method work) {
        if (!browserTakesItself(work)) return work;
        String sig = featureSig(work);
        return featureOne(clean.values().stream().flatMap(List::stream).filter(m -> m.getDefiningClass().equals(work.getDefiningClass())
                && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("V")
                && !callSites(m, sig).isEmpty()).toList(), "browser launcher's own method that runs its work");
    }

    /**
     * A place that makes the browser's Intent without the launcher asking first. [field] names the
     * String field a site reads its link from, at the start of a method that answers true when the
     * link went out; such a site has no [url] or [done], -1 for both. Any other site has its link in
     * [url] and goes on to [done], its own ending for an opened browser.
     */
    record BrowserSite(Method stock, int at, int done, int context, int url, String field) {}
    record BrowserSites(List<BrowserSite> hooks, List<Method> kept) {}
    static final String BROWSER_FACTORY_NOTE = "BrowserLiteIntent.OPEN_WITH_URL";
    static final String BROWSER_AD_NOTE = "AdClickHandler.openWebLink missing webUri for AD_DESTINATION_WEB";
    static final String BROWSER_IMMERSIVE_NOTE = "com.instagram.barcelona.inappbrowser.compose.ImmersiveBrowserScreen (";
    /** How the immersive browser screen names its browser's fragment, which 456 on finds it by. */
    static final String BROWSER_IMMERSIVE_FRAGMENT = "immersive_browser_fragment_";
    /** The module the two callers new in 460 open Threads' own help pages from. They stay Threads'. */
    static final String BROWSER_HELP_MODULE = "cip_native_help";
    /** The card view mode the browser an ad embeds in a card reads. A kept name. */
    static final String BROWSER_CARD_MODE = "Lcom/facebook/browser/common/viewmode/IABViewModeLaunchConfig$Card;";
    static final String BROWSER_STATE = "Landroidx/compose/runtime/MutableState;";

    /** Independently identify the current direct callers and their success exits from the clean APK. */
    static BrowserSites featureBrowserSites(Map<String, List<Method>> clean, Method launcher) {
        Method factory = featureTarget(clean, m -> AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("Landroid/content/Intent;")
                && m.getParameterTypes().size() == 10 && holds(m, "TrackingInfo.ARG_MODULE_NAME", BROWSER_FACTORY_NOTE), "browser Intent factory");
        String target = featureSig(factory);
        FeatureFlow factoryFlow = new FeatureFlow(factory);
        List<Instruction> made = instructions(factory);
        int parser = featureOne(java.util.stream.IntStream.range(0, made.size()).boxed().filter(n -> {
            if (!isStaticInvoke(made.get(n).getOpcode()) || !(((ReferenceInstruction) made.get(n)).getReference() instanceof MethodReference p)) return false;
            return p.getReturnType().equals("Landroid/net/Uri;") && p.getParameterTypes().equals(List.of("Ljava/lang/String;"));
        }).toList(), "browser factory URI parser");
        requireFeature(factoryFlow.parameterOnEveryPath(parser, invokeRegisters(made.get(parser))[0], browserParameter(factory, 5)), "browser factory parses the wrong URL parameter");
        List<Method> everything = clean.values().stream().flatMap(List::stream).toList();
        List<Method> everyCaller = everything.stream().filter(m -> !callSites(m, target).isEmpty()).toList();
        // Redex can fold one into a lambda and take the module's name from its pool of strings, as it does
        // on ARMv7, but the lambda still reads the help class's own field on its way there.
        Set<String> helpTypes = new HashSet<>();
        for (Method m : everyCaller) if (holds(m, BROWSER_HELP_MODULE)) helpTypes.add(m.getDefiningClass());
        List<Method> help = everyCaller.stream().filter(m -> helpTypes.contains(m.getDefiningClass())
                || instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET_OBJECT
                        && ((ReferenceInstruction) i).getReference() instanceof FieldReference f && helpTypes.contains(f.getDefiningClass()))).toList();
        requireFeature(help.size() <= 2 && help.stream().allMatch(m -> callSites(m, target).size() == 1),
                "browser factory has " + help.size() + " help page callers");
        List<Method> callers = everyCaller.stream().filter(m -> !help.contains(m)).toList();
        String launcherClass = launcher.getDefiningClass();
        Method helper = featureOne(callers.stream().filter(m -> m.getDefiningClass().equals(launcherClass)).toList(), "launcher's browser Intent helper");
        Method builder = featureOne(callers.stream().filter(m -> m != helper && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("Landroid/content/Intent;")).toList(), "ad browser Intent builder");
        Method media = featureOne(callers.stream().filter(m -> m.getName().equals("invokeSuspend") && m.getReturnType().equals("Ljava/lang/Object;")
                && holds(m, "AD_DESTINATION_WEB")).toList(), "media ad browser");
        // Up to 455 the immersive screen held its Compose note; from 456 it's the one naming its browser's fragment.
        Method immersive = featureOne(callers.stream().filter(m -> holdsNote(m, BROWSER_IMMERSIVE_NOTE)
                || holds(m, BROWSER_IMMERSIVE_FRAGMENT)).toList(), "immersive browser");
        // 456 adds a fifth: the browser an ad embeds in a card, which reads the card view mode and starts no Activity.
        List<Method> cards = callers.stream().filter(m -> m != helper && m != builder && m != media && m != immersive
                && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET_OBJECT
                        && ((ReferenceInstruction) i).getReference() instanceof FieldReference f && f.getDefiningClass().equals(BROWSER_CARD_MODE))).toList();
        requireFeature(cards.size() <= 1, "browser factory has " + cards.size() + " card browser callers");
        Set<Method> known = new HashSet<>(List.of(helper, builder, media, immersive));
        known.addAll(cards);
        // 454 sends the lead form's link helper through the launcher, so four places call the factory, five from 456,
        // besides 460's two for its help pages.
        requireFeature(new HashSet<>(callers).equals(known), "unexpected direct browser caller");
        requireFeature(callers.size() == known.size() && callers.stream().mapToInt(m -> callSites(m, target).size()).sum() == known.size(),
                "browser factory caller census changed");

        // The web link an ad request gives the launcher, by the constructor argument the link field gets.
        Method request = featureTarget(clean, m -> holds(m, BROWSER_AD_NOTE), "ad web request");
        List<Instruction> requested = instructions(request);
        Method constructor = featureOne(everything.stream().filter(m -> m.getDefiningClass().equals(launcherClass) && m.getName().equals("<init>")).toList(),
                "browser launcher's constructor");
        featureOne(callSites(requested, featureSig(browserEntry(clean, launcher))), "ad web launcher request");
        int requestAt = featureOne(callSites(requested, featureSig(constructor)), "ad web launcher construction");
        List<Instruction> building = instructions(constructor);
        String linkField = featureLauncherLink(launcher);
        int stored = featureOne(java.util.stream.IntStream.range(0, building.size()).boxed().filter(n -> building.get(n).getOpcode() == Opcode.IPUT_OBJECT
                && reference(building.get(n)).equals(linkField)).toList(), "browser launcher's link store");
        int requestUrl = invokeRegisters(requested.get(requestAt))[registerA(building.get(stored)) - browserParameter(constructor, 0) + 1];
        int webRead = browserOrigin(new FeatureFlow(request), requestAt, requestUrl);
        requireFeature(webRead >= 0 && requested.get(webRead).getOpcode() == Opcode.IGET_OBJECT, "ad web request no longer reads a CTA field");
        String webField = reference(requested.get(webRead));

        List<BrowserSite> hooks = new ArrayList<>();
        hooks.add(featureBrowserAd(everything, builder, target));
        hooks.add(featureBrowserMedia(media, target, webField));
        List<Method> kept = new ArrayList<>(List.of(factory, immersive, request, helper, builder));
        kept.addAll(cards);
        kept.addAll(help);
        return new BrowserSites(hooks, kept);
    }

    /**
     * The ad browser: [builder] makes the Intent from its class's own String field, and the method
     * of that class taking the Activity and calling the builder opens it, so the hook goes first
     * thing in there.
     */
    static BrowserSite featureBrowserAd(List<Method> everything, Method builder, String target) {
        List<Instruction> body = instructions(builder);
        int at = featureOne(callSites(body, target), "ad browser factory call");
        int url = browserOrigin(new FeatureFlow(builder), at, invokeRegisters(body.get(at))[5]);
        requireFeature(url >= 0 && body.get(url).getOpcode() == Opcode.IGET_OBJECT, "ad browser gets a link other than a field");
        FieldReference field = (FieldReference) ((ReferenceInstruction) body.get(url)).getReference();
        requireFeature(field.getType().equals("Ljava/lang/String;") && field.getDefiningClass().equals(builder.getDefiningClass()), "ad browser gets a link other than its own String field");
        Method opener = featureOne(everything.stream().filter(m -> m != builder && m.getDefiningClass().equals(builder.getDefiningClass()) && m.getReturnType().equals("Z")
                && !m.getParameterTypes().isEmpty() && m.getParameterTypes().get(0).equals(ANDROID_ACTIVITY)
                && !callSites(m, featureSig(builder)).isEmpty()).toList(), "ad browser's opener");
        requireFeature(opener.getImplementation().getTryBlocks().stream().noneMatch(t -> t.getStartCodeAddress() == 0), "ad browser's opener starts inside a try block");
        return new BrowserSite(opener, 0, -1, browserParameter(opener, 0), -1, reference(body.get(url)));
    }

    /**
     * The media viewer's swipe up on an ad, a coroutine reading its context and state from its own
     * fields. It opens the web link of a call to action past the check that its destination is the
     * web, then loads true with a const/4 right before its state setter (458 loads the state between
     * the two). An ad with no web link jumps past the const, so the setter runs with the flag the
     * viewer computed earlier.
     */
    static BrowserSite featureBrowserMedia(Method media, String target, String webField) {
        List<Instruction> body = instructions(media);
        FeatureFlow flow = new FeatureFlow(media);
        int at = featureOne(callSites(body, target), "CTA factory call");
        int[] args = invokeRegisters(body.get(at));
        int url = browserOrigin(flow, at, args[5]);
        requireFeature(url >= 0 && body.get(url).getOpcode() == Opcode.IGET_OBJECT && reference(body.get(url)).equals(webField), "browser CTA uses the wrong web field");
        FieldReference field = (FieldReference) ((ReferenceInstruction) body.get(url)).getReference();
        requireFeature(field.getType().equals("Ljava/lang/String;"), "browser CTA URL is not a string");
        // The destination check reads the same call to action the link comes from.
        int cta = browserOrigin(flow, url, ((TwoRegisterInstruction) body.get(url)).getRegisterB());
        int guard = featureOne(java.util.stream.IntStream.range(3, at).boxed().filter(n -> body.get(n).getOpcode() == Opcode.IF_NE
                && body.get(n - 1).getOpcode() == Opcode.SGET_OBJECT && body.get(n - 2).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                && body.get(n - 3) instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference getter
                && getter.getDefiningClass().equals(field.getDefiningClass()) && getter.getParameterTypes().isEmpty()
                && ((FieldReference) ((ReferenceInstruction) body.get(n - 1)).getReference()).getType().equals(getter.getReturnType())
                && browserOrigin(flow, n - 3, invokeRegisters(body.get(n - 3))[0]) == cta).toList(), "browser web CTA guard");
        requireFeature(browserDominates(flow, guard, at), "browser skips the web CTA guard");
        int failed = browserDestination(flow.layout, guard);
        int self = browserParameter(media, 0) - 1;
        int context = browserOrigin(flow, at, args[0]);
        requireFeature(context >= 0 && body.get(context).getOpcode() == Opcode.IGET_OBJECT
                && ((FieldReference) ((ReferenceInstruction) body.get(context)).getReference()).getType().equals("Landroid/content/Context;")
                && flow.parameterOnEveryPath(context, ((TwoRegisterInstruction) body.get(context)).getRegisterB(), self), "media browser uses the wrong Context");
        // 458 loads the state into the setter's register between the const and the setter.
        int setter = featureOne(java.util.stream.IntStream.range(2, body.size() - 2).boxed().filter(n -> body.get(n) instanceof ReferenceInstruction r
                && r.getReference() instanceof MethodReference set
                && set.getParameterTypes().equals(List.of(BROWSER_STATE, "Z"))
                && body.get(n + 1).getOpcode() == Opcode.SGET_OBJECT && body.get(n + 2).getOpcode() == Opcode.RETURN_OBJECT
                && (body.get(n - 1).getOpcode() == Opcode.CONST_4 || browserStateLoad(body, n) && body.get(n - 2).getOpcode() == Opcode.CONST_4)).toList(),
                "media opened state completion");
        int done = body.get(setter - 1).getOpcode() == Opcode.CONST_4 ? setter - 1 : setter - 2;
        int[] set = invokeRegisters(body.get(setter));
        int held = done == setter - 1 ? set[0] : ((TwoRegisterInstruction) body.get(setter - 1)).getRegisterB();
        requireFeature(((WideLiteralInstruction) body.get(done)).getWideLiteral() == 1 && registerA(body.get(done)) == set[1] && held != set[1],
                "media opened state completion doesn't set true");
        int state = browserOrigin(flow, at, held);
        requireFeature(state >= 0 && state == browserOrigin(flow, done, held)
                && body.get(state).getOpcode() == Opcode.IGET_OBJECT
                && ((FieldReference) ((ReferenceInstruction) body.get(state)).getReference()).getType().equals(BROWSER_STATE)
                && flow.parameterOnEveryPath(state, ((TwoRegisterInstruction) body.get(state)).getRegisterB(), self), "media completion state is not initialized before the handoff");
        requireFeature(failed == done + 1, "media no-open tail changed");
        return new BrowserSite(media, at, done, args[0], args[5], null);
    }

    /** Whether the instruction before the setter at [setter] moves an object into the setter's state register. */
    static boolean browserStateLoad(List<Instruction> body, int setter) {
        Opcode opcode = body.get(setter - 1).getOpcode();
        return (opcode == Opcode.MOVE_OBJECT || opcode == Opcode.MOVE_OBJECT_FROM16 || opcode == Opcode.MOVE_OBJECT_16)
                && registerA(body.get(setter - 1)) == invokeRegisters(body.get(setter))[0];
    }

    /** Checks the hook in front of [site]'s stock instruction and answers how many instructions it takes. */
    static int featureBrowserGuard(BrowserSite site, Method changed, List<Instruction> body) {
        int at = site.at();
        boolean reads = site.field() != null;
        List<Opcode> shape = reads
                ? List.of(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN)
                : List.of(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.GOTO_16);
        int size = shape.size(), load = reads ? 2 : 1;
        requireFeature(body.size() > at + size && body.subList(at, at + size).stream().map(Instruction::getOpcode).toList().equals(shape), "direct browser hook is missing");
        TwoRegisterInstruction link = (TwoRegisterInstruction) body.get(at), context = (TwoRegisterInstruction) body.get(at + load);
        Instruction call = body.get(at + load + 1);
        int result = registerA(body.get(at + load + 2));
        requireFeature(context.getRegisterB() == site.context() && context.getRegisterA() != link.getRegisterA() && result == context.getRegisterA()
                && registerA(body.get(at + load + 3)) == result && reference(call).equals(OPEN_LINK)
                && Arrays.equals(invokeRegisters(call), new int[]{context.getRegisterA(), link.getRegisterA()}), "direct browser arguments or answer are wrong");
        if (reads) {
            TwoRegisterInstruction read = (TwoRegisterInstruction) body.get(at + 1);
            requireFeature(link.getRegisterB() == browserParameter(site.stock(), 0) - 1 && read.getRegisterA() == link.getRegisterA()
                    && read.getRegisterB() == link.getRegisterA() && reference(body.get(at + 1)).equals(site.field()), "direct browser arguments or answer are wrong");
            requireFeature(((WideLiteralInstruction) body.get(at + 6)).getWideLiteral() == 1 && registerA(body.get(at + 6)) == result
                    && registerA(body.get(at + 7)) == result, "direct browser hook doesn't answer true for a link that went out");
        } else {
            requireFeature(link.getRegisterB() == site.url(), "direct browser arguments or answer are wrong");
        }
        FeatureFlow old = new FeatureFlow(site.stock());
        int locals = browserParameter(site.stock(), 0) - (AccessFlags.STATIC.isSet(site.stock().getAccessFlags()) ? 0 : 1);
        String clobbers = "direct browser hook clobbers a live local";
        for (int scratch : new int[]{context.getRegisterA(), link.getRegisterA()}) {
            requireFeature(scratch < locals, clobbers + ": past the method's locals");
            requireFeature(old.readsFrom(at, scratch).isEmpty(), clobbers + ": read at the hook site");
            if (site.done() >= 0) requireFeature(old.readsFrom(site.done(), scratch).isEmpty(), clobbers + ": read where it succeeds");
        }
        Layout layout = new Layout(changed.getImplementation());
        requireFeature(browserDestination(layout, at + load + 3) == at + size, "declined browser handoff bypasses stock code");
        if (site.done() >= 0) requireFeature(browserDestination(layout, at + load + 4) == (site.done() < at ? site.done() : site.done() + size),
                "successful browser handoff opens twice or uses the wrong completion");
        return size;
    }

    static int browserParameter(Method method, int parameter) {
        int first = method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        return first + method.getParameterTypes().subList(0, parameter).stream().mapToInt(Registers::slots).sum();
    }

    static int browserDestination(Layout layout, int at) {
        Instruction instruction = layout.instructions.get(at);
        requireFeature(instruction instanceof OffsetInstruction, "browser completion is not a branch");
        int target = layout.addresses.indexOf(layout.addresses.get(at) + ((OffsetInstruction) instruction).getCodeOffset());
        requireFeature(target >= 0, "browser branch misses an instruction");
        return target;
    }

    static int browserOrigin(FeatureFlow flow, int at, int register) {
        Set<Integer> sources = browserOrigins(flow, at, register, new HashSet<>());
        requireFeature(sources.size() == 1, "browser value has disagreeing origins");
        return sources.iterator().next();
    }

    static Set<Integer> browserOrigins(FeatureFlow flow, int at, int register, Set<List<Integer>> seen) {
        requireFeature(seen.add(List.of(at, register)), "cyclic browser value");
        Set<Integer> result = new HashSet<>();
        for (int n : flow.reaching(at, register)) {
            if (n < 0) { result.add(-1); continue; }
            Instruction i = flow.layout.instructions.get(n);
            requireFeature(registerA(i) == register, "browser value has a wide-half clobber");
            if (i.getOpcode() == Opcode.CHECK_CAST || i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16 || i.getOpcode() == Opcode.MOVE_OBJECT_16)
                result.addAll(browserOrigins(flow, n, i instanceof TwoRegisterInstruction move ? move.getRegisterB() : register, new HashSet<>(seen)));
            else result.add(n);
        }
        return result;
    }

    static boolean browserDominates(FeatureFlow flow, int guard, int target) {
        Set<Integer> seen = new HashSet<>();
        Deque<Integer> work = new ArrayDeque<>(List.of(0));
        while (!work.isEmpty()) {
            int at = work.removeFirst();
            if (at == guard || !seen.add(at)) continue;
            if (at == target) return false;
            work.addAll(flow.normal.get(at)); work.addAll(flow.exceptional.get(at));
        }
        return true;
    }

    /**
     * The String field of its own class the launcher parses with java.net.URI, followed back along
     * every path to the parse through the moves on it. 456 runs an offer of Meta's browser between
     * the entry and the parse and jumps over it, so the instructions right in front of the parse
     * aren't the ones that ran before it.
     */
    static String featureLauncherLink(Method stock) {
        List<Instruction> body = instructions(stock);
        int parse = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.INVOKE_DIRECT
                        && reference(body.get(k)).equals("Ljava/net/URI;-><init>(Ljava/lang/String;)V")).toList(), "launcher URI parse");
        FeatureFlow flow = new FeatureFlow(stock);
        Set<String> fields = new TreeSet<>();
        Set<Integer> seen = new HashSet<>();
        Deque<int[]> work = new ArrayDeque<>(List.<int[]>of(new int[]{parse, invokeRegisters(body.get(parse))[1]}));
        while (!work.isEmpty()) {
            int[] read = work.removeFirst();
            for (int write : flow.reaching(read[0], read[1])) {
                requireFeature(write >= 0, "browser launcher parses a String that isn't one of its fields");
                if (!seen.add(write)) continue;
                Instruction i = body.get(write);
                if (i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16 || i.getOpcode() == Opcode.MOVE_OBJECT_16) {
                    work.add(new int[]{write, ((TwoRegisterInstruction) i).getRegisterB()});
                } else {
                    requireFeature(i.getOpcode() == Opcode.IGET_OBJECT, "browser launcher runs " + i.getOpcode().name + " at " + write + " before it parses the link");
                    FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
                    requireFeature(field.getType().equals("Ljava/lang/String;") && field.getDefiningClass().equals(stock.getDefiningClass()),
                            "browser launcher parses a field other than its own String");
                    fields.add(reference(i));
                }
            }
        }
        return featureOne(new ArrayList<>(fields), "field the browser launcher parses as its link");
    }
}
