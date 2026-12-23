package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;

import static dexdiff.Dex.*;

/** Home requests, seen pins, blurred pins, blocked people and pins saved elsewhere. */
abstract class FeedRules extends StartupRules {
    FeedRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /** Home's request, or nothing in a build without one. */
    List<Method> homeRequests() {
        List<Method> requests = new ArrayList<>();
        // 14.46.0 moved it out of com/pinterest/feature/home/model; the two strings still name it.
        for (Method m : clean.holding("android_hf_api_request_get_to_post"))
            if (clean.texts.get(m.toString()).contains("compressed_fields")) requests.add(m);
        return requests;
    }

    /**
     * Home's request hands the field list it has just read to the extension and keeps what comes
     * back. Hide pins you've already saved and Save pins you download share that one call, so both
     * of their rules claim it here. A build without the request has nothing to claim.
     */
    boolean homeFields() {
        String hook = BASE + "ads/SavedPins;->homeFields(Ljava/lang/String;)Ljava/lang/String;";
        List<Method> requests = homeRequests();
        if (requests.isEmpty()) return false;
        Method request = unique(requests, "Home's request");
        Method after = actual(request);
        String set = null;
        if (request != null) for (Instruction i : instructions(request))
            if (reference(i) instanceof FieldReference named && named.getName().equals("DYNAMIC_GRID_FEED_WITH_BOARD_FIELDS")) set = named.getType();
        List<Integer> sites = calls(after, hook, 1);
        if (after == null || set == null || sites.size() != 1) return false;
        List<Instruction> body = instructions(after);
        int at = sites.get(0);
        int kept = at > 1 && body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(body.get(at - 1)) : -1;
        boolean hooked = kept >= 0 && at + 1 < body.size()
                && reference(body.get(at - 2)) instanceof MethodReference list && list.getReturnType().equals("Ljava/lang/String;")
                && list.getParameterTypes().size() == 1 && list.getParameterTypes().get(0).toString().equals(set)
                && arguments(body.get(at)).equals(List.of(kept))
                && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == kept;
        if (hooked) remove(after, at, at + 2);
        else fail(hook + " doesn't get Home's field list as it's read");
        return hooked;
    }

    /**
     * Each page of Home goes through the extension as soon as the callback holds it as the feed's own
     * type, and a stub reads the page's items. A build without the callback has nothing to claim.
     * Home's callback hands the page to Home's own model; up to 14.42.0 it sat in that package, and
     * 14.43.0 merged it into a shared lambda class elsewhere, so the call picks it, not the package.
     */
    void homePage(Contract c) {
        String feed = c.strings.get(1);
        List<Method> callbacks = homeCallbacks(feed);
        if (callbacks.isEmpty() || homeRequests().isEmpty()) { capability(c.callee, false); return; }
        boolean asked = homeFields();
        Method after = actual(unique(callbacks, "Home's page callback"));
        List<Integer> sites = calls(after, c.strings.get(0), 1);
        boolean hooked = false;
        if (after != null && sites.size() == 1) {
            List<Instruction> body = instructions(after);
            int at = sites.get(0);
            hooked = at > 0 && body.get(at - 1).getOpcode() == Opcode.CHECK_CAST && feed.equals(String.valueOf(reference(body.get(at - 1))))
                    && arguments(body.get(at)).equals(List.of(firstRegister(body.get(at - 1))));
            if (hooked) remove(after, at, at + 1);
            else fail(c.strings.get(0) + " doesn't get Home's page right after its cast");
        }
        ClassDef page = clean.classes.get(feed);
        List<Method> lists = new ArrayList<>();
        if (page != null) for (Method m : page.getMethods()) if (m.getReturnType().equals("Ljava/util/List;") && m.getParameterTypes().isEmpty()
                && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && !AccessFlags.STATIC.isSet(m.getAccessFlags())) lists.add(m);
        Method items = unique(lists, "Home's page items");
        if (items == null) return;
        Method read = stub(BASE + "ads/SavedPins;->pageItems(Ljava/lang/Object;)Ljava/util/List;",
                List.of(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
                Arrays.asList(feed, items.toString(), null, null));
        capability(c.callee, asked && hooked && read != null);
    }

    /**
     * Home's page callbacks: an invoke that casts the page, hands it back and passes it to the class
     * holding Home's request (14.46.0: h5m.invoke calls j5m.e(DynamicFeed, Integer)). 14.46.0 moved
     * Home's model out of its package, so the request's class is the anchor, as in the patch.
     */
    List<Method> homeCallbacks(String feed) {
        List<Method> callbacks = new ArrayList<>();
        Set<String> home = new HashSet<>();
        for (Method request : homeRequests()) home.add(request.getDefiningClass());
        if (home.isEmpty()) return callbacks;
        for (ClassDef owner : clean.classes.values()) if (!owner.getType().startsWith(OWN))
            for (Method m : owner.getMethods()) if (m.getName().equals("invoke") && m.getImplementation() != null && handsBack(m, feed)
                    && instructions(m).stream().anyMatch(i -> reference(i) instanceof MethodReference call && home.contains(call.getDefiningClass())
                    && call.getParameterTypes().stream().anyMatch(p -> p.toString().equals(feed)))) callbacks.add(m);
        return callbacks;
    }

    /**
     * Hide pins you've already seen (#52): every pin grid cell, a class declaring its own getPin()
     * of a pin model and its own markImpressionStart() that isn't the Object bridge, hands itself to
     * the extension first thing there, and the stub reads the pin through each cell's getter, by
     * class name. It rides on Home's page hook, so a build without Home's callback and request, or
     * without such a cell, claims nothing. A cell that isn't public is skipped, as the patch skips it.
     */
    void seenPins(Contract c) {
        String hook = c.strings.get(0), pinOf = c.strings.get(1), feed = c.strings.get(2);
        TreeMap<String, Method[]> cells = new TreeMap<>();
        for (ClassDef owner : clean.classes.values()) {
            if (owner.getType().startsWith(OWN) || AccessFlags.INTERFACE.isSet(owner.getAccessFlags())) continue;
            List<Method> pins = new ArrayList<>(), starts = new ArrayList<>();
            for (Method m : owner.getMethods()) {
                if (m.getImplementation() == null || !m.getParameterTypes().isEmpty() || AccessFlags.STATIC.isSet(m.getAccessFlags())
                        || AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) continue;
                if (m.getName().equals("getPin") && appClass(m.getReturnType())) pins.add(m);
                if (m.getName().equals("markImpressionStart") && !m.getReturnType().equals("Ljava/lang/Object;")) starts.add(m);
            }
            if (pins.size() != 1 || starts.size() != 1) continue;
            if (!AccessFlags.PUBLIC.isSet(owner.getAccessFlags()) || !AccessFlags.PUBLIC.isSet(pins.get(0).getAccessFlags())) continue;
            cells.put(owner.getType(), new Method[]{pins.get(0), starts.get(0)});
        }
        if (cells.isEmpty() || homeCallbacks(feed).isEmpty() || homeRequests().isEmpty()) { capability(c.callee, false); return; }
        boolean hooked = true;
        List<Opcode> opcodes = new ArrayList<>();
        List<String> references = new ArrayList<>();
        for (Method[] cell : cells.values()) {
            Method after = actual(cell[1]);
            List<Integer> sites = calls(after, hook, 1);
            if (after == null || sites.size() != 1) { hooked = false; continue; }
            int at = sites.get(0);
            if (at != 0 || !arguments(instructions(after).get(at)).equals(List.of(parameter(after, -1)))) {
                fail(hook + " isn't the first thing " + cell[1] + " does, with the cell");
                hooked = false;
                continue;
            }
            remove(after, at, at + 1);
            opcodes.addAll(List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL,
                    Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT));
            references.addAll(Arrays.asList(cell[0].getDefiningClass(), null, cell[0].getDefiningClass(), cell[0].toString(), null, null));
        }
        opcodes.addAll(List.of(Opcode.CONST_4, Opcode.RETURN_OBJECT));
        references.addAll(Arrays.asList(null, null));
        Method read = hooked ? stub(pinOf, opcodes, references) : null;
        capability(c.callee, hooked && read != null);
    }

    /**
     * Blur AI pins: every public pin grid cell, a class declaring its own public getPin() of a pin
     * model, markImpressionStart() that isn't the Object bridge, and public onDraw(Canvas),
     * dispatchTouchEvent(MotionEvent) and performClick(), asks the extension first thing in the last
     * three, handing over itself and the canvas or event. On yes the method ends there, drawing
     * nothing more or answering true; on no it runs its own first instruction. The stubs read the
     * pin through each cell's getter and draw it through each cell's own onDraw, by class name. A
     * build without such a cell, or where a branch lands on the first instruction of one of those
     * methods or one has no local register, claims nothing, as the patch leaves the blur out.
     */
    void blurredPins(Contract c) {
        String draw = c.strings.get(0), touch = c.strings.get(1), click = c.strings.get(2), pinOf = c.strings.get(3), drawPin = c.strings.get(4);
        TreeMap<String, Method[]> cells = new TreeMap<>();
        boolean fits = true;
        for (ClassDef owner : clean.classes.values()) {
            if (owner.getType().startsWith(OWN) || !AccessFlags.PUBLIC.isSet(owner.getAccessFlags())
                    || AccessFlags.INTERFACE.isSet(owner.getAccessFlags())) continue;
            Method pin = ownMethod(owner, "getPin", List.of(), m -> appClass(m.getReturnType()));
            Method start = ownMethod(owner, "markImpressionStart", List.of(), m -> !m.getReturnType().equals("Ljava/lang/Object;"));
            Method onDraw = ownMethod(owner, "onDraw", List.of("Landroid/graphics/Canvas;"), m -> m.getReturnType().equals("V"));
            Method onTouch = ownMethod(owner, "dispatchTouchEvent", List.of("Landroid/view/MotionEvent;"), m -> m.getReturnType().equals("Z"));
            Method onClick = ownMethod(owner, "performClick", List.of(), m -> m.getReturnType().equals("Z"));
            if (pin == null || start == null || onDraw == null || onTouch == null || onClick == null) continue;
            for (Method m : List.of(onDraw, onTouch, onClick)) {
                FeatureFlow graph = new FeatureFlow(m);
                for (int k = 0; k < graph.normal.size(); k++) if (graph.normal.get(k).contains(0) || graph.handlers.get(k).contains(0)) fits = false;
                if (parameter(m, -1) < 1) fits = false;
            }
            cells.put(owner.getType(), new Method[]{pin, onDraw, onTouch, onClick});
        }
        if (cells.isEmpty() || !fits) { capability(c.callee, false); return; }
        boolean hooked = true;
        List<Opcode> reads = new ArrayList<>(), draws = new ArrayList<>();
        List<String> readNames = new ArrayList<>(), drawNames = new ArrayList<>();
        for (Method[] cell : cells.values()) {
            Method onDraw = actual(cell[1]), onTouch = actual(cell[2]), onClick = actual(cell[3]);
            hooked &= onDraw != null && firstGuard(onDraw, draw, List.of(parameter(onDraw, -1), parameter(onDraw, 0)), false);
            hooked &= onTouch != null && firstGuard(onTouch, touch, List.of(parameter(onTouch, -1), parameter(onTouch, 0)), true);
            hooked &= onClick != null && firstGuard(onClick, click, List.of(parameter(onClick, -1)), true);
            String type = cell[0].getDefiningClass();
            reads.addAll(List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL,
                    Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT));
            readNames.addAll(Arrays.asList(type, null, type, cell[0].toString(), null, null));
            draws.addAll(List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID));
            drawNames.addAll(Arrays.asList(type, null, type, cell[1].toString(), null));
        }
        reads.addAll(List.of(Opcode.CONST_4, Opcode.RETURN_OBJECT));
        readNames.addAll(Arrays.asList(null, null));
        draws.add(Opcode.RETURN_VOID);
        drawNames.add(null);
        Method read = hooked ? stub(pinOf, reads, readNames) : null;
        Method drawn = hooked ? stub(drawPin, draws, drawNames) : null;
        capability(c.callee, hooked && read != null && drawn != null);
    }

    /** [owner]'s one public instance method [name] with a body, taking [parameters] and passing [fits], or null. */
    static Method ownMethod(ClassDef owner, String name, List<String> parameters, Predicate<Method> fits) {
        Method found = null;
        for (Method m : owner.getMethods()) {
            if (!m.getName().equals(name) || m.getImplementation() == null || !AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                    || AccessFlags.STATIC.isSet(m.getAccessFlags()) || AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) continue;
            List<String> types = new ArrayList<>();
            for (CharSequence p : m.getParameterTypes()) types.add(p.toString());
            if (!types.equals(parameters) || !fits.test(m)) continue;
            if (found != null) return null;
            found = m;
        }
        return found;
    }

    /**
     * [hook] is the first thing [m] does, with [arguments]. Its answer goes to a local register the
     * if-eqz right after tests: no lands on [m]'s own first instruction, and yes ends [m] there with
     * return-void or, when [answers], a true from that register.
     */
    boolean firstGuard(Method m, String hook, List<Integer> arguments, boolean answers) {
        List<Integer> sites = calls(m, hook, 1);
        if (sites.size() != 1) return false;
        List<Instruction> body = instructions(m);
        int resume = answers ? 5 : 4;
        if (sites.get(0) != 0 || body.size() <= resume || !arguments(body.get(0)).equals(arguments)) {
            fail(hook + " isn't the first thing " + m + " does, with " + arguments); return false;
        }
        int answer = firstRegister(body.get(1));
        boolean ok = body.get(1).getOpcode() == Opcode.MOVE_RESULT && answer < parameter(m, -1)
                && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == answer
                && branchTarget(new Layout(m.getImplementation()), 2) == resume
                && (answers
                    ? body.get(3).getOpcode() == Opcode.CONST_4 && firstRegister(body.get(3)) == answer
                        && ((NarrowLiteralInstruction) body.get(3)).getNarrowLiteral() == 1
                        && body.get(4).getOpcode() == Opcode.RETURN && firstRegister(body.get(4)) == answer
                    : body.get(3).getOpcode() == Opcode.RETURN_VOID)
                && onlyFrom(m, 1, 0) && onlyFrom(m, 2, 1) && onlyFrom(m, 3, 2) && (!answers || onlyFrom(m, 4, 3));
        if (!ok) { fail(hook + " doesn't end " + m + " on yes and run its own code on no"); return false; }
        remove(m, 0, resume);
        return true;
    }

    static final List<String> BLOCK_RESULT = List.of("Success(uid=", ", blocked=", ", user="),
            BLOCK_REQUEST = List.of("BlockReportedUserRequest(creatorId=");
    static final String BLOCKED_LIST = "users/blocked/", NETWORK_RESPONSE = "Lcom/pinterest/api/adapter/coroutine/NetworkResponse;";

    /**
     * Hide pins from people you've blocked (#65). The block result, the class whose toString() says
     * Success(uid=, , blocked= and , user=, hands its user, id and new state to the extension first
     * thing in its constructor (an app class, a String and a boolean, in that order). Each read of
     * the report menu's block request's one boolean, outside the request, hands the request over
     * right before it. The one call of the interface method whose path is users/blocked/ hands its
     * answer over right after the cast to NetworkResponse. The stub reads the creator id, the first
     * text field the request's toString() reads. Found the way the patch finds them, and a build
     * missing any of it claims nothing and keeps the flag off.
     */
    void blockedPeople(Contract c) {
        String changed = c.strings.get(0), reported = c.strings.get(1), listed = c.strings.get(2), creatorOf = c.strings.get(3);
        Set<String> results = new TreeSet<>(), requests = new TreeSet<>();
        for (Method m : clean.holding(BLOCK_RESULT.get(0))) if (m.getName().equals("toString") && m.getParameterTypes().isEmpty()
                && clean.texts.get(m.toString()).containsAll(BLOCK_RESULT)) results.add(m.getDefiningClass());
        for (Method m : clean.holding(BLOCK_REQUEST.get(0))) if (m.getName().equals("toString") && m.getParameterTypes().isEmpty())
            requests.add(m.getDefiningClass());
        List<Method> constructors = new ArrayList<>();
        if (results.size() == 1) for (Method m : clean.classes.get(results.iterator().next()).getMethods()) {
            List<String> types = new ArrayList<>();
            for (CharSequence p : m.getParameterTypes()) types.add(p.toString());
            if (m.getName().equals("<init>") && m.getImplementation() != null && types.size() == 3 && appClass(types.get(0))
                    && types.get(1).equals("Ljava/lang/String;") && types.get(2).equals("Z")) constructors.add(m);
        }
        ClassDef request = requests.size() == 1 ? clean.classes.get(requests.iterator().next()) : null;
        FieldReference creator = null;
        List<Field> toasts = new ArrayList<>();
        if (request != null) {
            for (Method m : request.getMethods()) if (m.getName().equals("toString") && m.getParameterTypes().isEmpty() && creator == null)
                for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.IGET_OBJECT && reference(i) instanceof FieldReference read
                        && read.getDefiningClass().equals(request.getType()) && read.getType().equals("Ljava/lang/String;")) { creator = read; break; }
            for (Field f : request.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals("Z")) toasts.add(f);
        }
        List<Method> lists = new ArrayList<>();
        for (ClassDef owner : clean.classes.values()) {
            if (owner.getType().startsWith(OWN) || !AccessFlags.INTERFACE.isSet(owner.getAccessFlags())) continue;
            for (Method m : owner.getMethods()) if (m.getAnnotations().stream().anyMatch(a -> a.getElements().stream()
                    .anyMatch(e -> e.getValue() instanceof StringEncodedValue s && s.getValue().equals(BLOCKED_LIST)))) lists.add(m);
        }
        // Like the patch, a build without every piece leaves the switch out.
        if (constructors.size() != 1 || creator == null || toasts.size() != 1 || lists.size() != 1) { capability(c.callee, false); return; }
        Field toast = toasts.get(0);
        Method list = lists.get(0);
        Map<Method, List<Integer>> reads = new LinkedHashMap<>();
        Map<Method, List<Integer>> casts = new LinkedHashMap<>();
        for (ClassDef owner : clean.classes.values()) {
            if (owner.getType().startsWith(OWN) || owner.getType().equals(request.getType())) continue;
            for (Method m : owner.getMethods()) {
                if (m.getImplementation() == null) continue;
                List<Instruction> body = instructions(m);
                for (int at = 0; at < body.size(); at++) {
                    Reference r = reference(body.get(at));
                    if (body.get(at).getOpcode() == Opcode.IGET_BOOLEAN && r instanceof FieldReference read && read.getDefiningClass().equals(request.getType())
                            && read.getName().equals(toast.getName()) && read.getType().equals("Z")) reads.computeIfAbsent(m, k -> new ArrayList<>()).add(at);
                    if (r instanceof MethodReference call && call.getDefiningClass().equals(list.getDefiningClass()) && call.getName().equals(list.getName())
                            && call.getParameterTypes().stream().map(CharSequence::toString).toList()
                                    .equals(list.getParameterTypes().stream().map(CharSequence::toString).toList()))
                        for (int next = at + 1; next < Math.min(body.size(), at + 8); next++)
                            if (body.get(next).getOpcode() == Opcode.CHECK_CAST && NETWORK_RESPONSE.equals(String.valueOf(reference(body.get(next))))) {
                                casts.computeIfAbsent(m, k -> new ArrayList<>()).add(next);
                                break;
                            }
                }
            }
        }
        if (reads.isEmpty() || casts.size() != 1 || casts.values().iterator().next().size() != 1) { capability(c.callee, false); return; }
        boolean hooked = true;
        Method built = actual(constructors.get(0));
        List<Integer> first = calls(built, changed, 1);
        if (built != null && first.size() == 1) {
            if (first.get(0) != 0 || !arguments(instructions(built).get(0)).equals(List.of(parameter(built, 0), parameter(built, 1), parameter(built, 2)))) {
                fail(changed + " isn't the first thing " + built + " does, with its user, id and state");
                hooked = false;
            } else remove(built, 0, 1);
        } else hooked = false;
        for (Map.Entry<Method, List<Integer>> e : reads.entrySet()) {
            Method m = actual(e.getKey());
            List<Integer> sites = calls(m, reported, e.getValue().size());
            if (m == null || sites.size() != e.getValue().size()) { hooked = false; continue; }
            List<Instruction> body = instructions(m);
            for (int at : sites) {
                Instruction next = at + 1 < body.size() ? body.get(at + 1) : null;
                if (next == null || next.getOpcode() != Opcode.IGET_BOOLEAN || !String.valueOf(reference(next)).equals(String.valueOf(toast))
                        || !arguments(body.get(at)).equals(List.of(((TwoRegisterInstruction) next).getRegisterB()))) {
                    fail(reported + " doesn't hand over the block request right before " + m + " reads " + toast);
                    hooked = false;
                } else remove(m, at, at + 1);
            }
        }
        Map.Entry<Method, List<Integer>> cast = casts.entrySet().iterator().next();
        Method page = actual(cast.getKey());
        List<Integer> pageSites = calls(page, listed, 1);
        if (page != null && pageSites.size() == 1) {
            List<Instruction> body = instructions(page);
            int at = pageSites.get(0);
            if (at == 0 || body.get(at - 1).getOpcode() != Opcode.CHECK_CAST || !NETWORK_RESPONSE.equals(String.valueOf(reference(body.get(at - 1))))
                    || !arguments(body.get(at)).equals(List.of(firstRegister(body.get(at - 1))))) {
                fail(listed + " doesn't get the Blocked accounts page right after its cast in " + page);
                hooked = false;
            } else remove(page, at, at + 1);
        } else hooked = false;
        Method read = hooked ? stub(creatorOf,
                List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT),
                Arrays.asList(request.getType(), null, request.getType(), creator.toString(), null, null, null)) : null;
        capability(c.callee, hooked && read != null);
    }

    static final String SEARCH_FIELD_SET = "SEARCH_PIN_FEED", RELATED_FIELD_SET = "RELATED_PIN_FIELDS",
            RELATED_FILTER = "Lcom/pinterest/feature/pin/closeup/datasource/RelatedModulesModelFilter;";

    /**
     * Hide saved pins in search and More to explore (#34): every search and More to explore request
     * hands the field list it has just read to the extension and keeps what comes back, search's
     * results list hands each page through first thing, and More to explore's item filter lets the
     * extension drop a saved pin before it judges the item. Found the way the patch finds them, and
     * a half the build lacks claims nothing and keeps its capability off.
     */
    void savedElsewhere(Contract c) {
        String fieldsHook = c.strings.get(0), pageHook = c.strings.get(1), dropHook = c.strings.get(2);
        // The enum of field sets: the class naming SEARCH_PIN_FEED as a static field of its own type.
        Set<String> sets = new TreeSet<>();
        for (Method m : clean.holding(SEARCH_FIELD_SET)) {
            ClassDef owner = clean.classes.get(m.getDefiningClass());
            if (owner != null) for (Field f : owner.getStaticFields())
                if (f.getName().equals(SEARCH_FIELD_SET) && f.getType().equals(owner.getType())) sets.add(owner.getType());
        }
        if (sets.size() > 1) fail("the request field sets have " + sets.size() + " clean classes, expected 1");
        if (sets.size() != 1) { capability("feedSavedSearch", false); capability("feedSavedRelated", false); return; }
        String set = sets.iterator().next();
        Set<String> both = Set.of(SEARCH_FIELD_SET, RELATED_FIELD_SET);
        List<Method> searchReaders = new ArrayList<>(), relatedReaders = new ArrayList<>();
        for (ClassDef owner : clean.classes.values()) {
            if (owner.getType().equals(set)) continue;
            for (Method m : owner.getMethods()) {
                if (m.getImplementation() == null) continue;
                Set<String> read = new HashSet<>();
                for (Instruction i : instructions(m)) if (reference(i) instanceof FieldReference f && f.getDefiningClass().equals(set)
                        && f.getType().equals(set)) read.add(f.getName());
                if (read.isEmpty() || fieldListReads(instructions(m), set, both).isEmpty()) continue;
                if (read.contains(SEARCH_FIELD_SET)) searchReaders.add(m);
                if (read.contains(RELATED_FIELD_SET)) relatedReaders.add(m);
            }
        }
        List<ClassDef> lists = new ArrayList<>();
        for (Method m : searchReaders) {
            ClassDef owner = clean.classes.get(m.getDefiningClass());
            if (owner == null || lists.contains(owner)) continue;
            for (Method page : owner.getMethods()) if (takesPage(page)) { lists.add(owner); break; }
        }
        ClassDef search = lists.isEmpty() ? null : uniqueClass(lists, "search's results list");
        List<Method> pages = new ArrayList<>();
        if (search != null) for (Method m : search.getMethods()) if (takesPage(m)) pages.add(m);
        ClassDef filterClass = clean.classes.get(RELATED_FILTER);
        List<Method> filters = new ArrayList<>();
        if (filterClass != null) for (Method m : filterClass.getMethods()) if (m.getImplementation() != null && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("Z") && m.getParameterTypes().size() == 1 && !m.getParameterTypes().get(0).toString().equals("Ljava/lang/String;")) filters.add(m);
        Method filter = filterClass == null ? null : unique(filters, "More to explore's item filter");

        // Which field sets each request's reads were hooked for: search's own requests on the search
        // half, every More to explore request on the related half.
        Map<Method, Set<String>> wanted = new LinkedHashMap<>();
        boolean searchHalf = false, relatedHalf = false;
        if (search != null && !pages.isEmpty()) for (Method m : searchReaders) if (m.getDefiningClass().equals(search.getType())
                && !fieldListReads(instructions(m), set, Set.of(SEARCH_FIELD_SET)).isEmpty()) {
            wanted.computeIfAbsent(m, k -> new HashSet<>()).add(SEARCH_FIELD_SET);
            searchHalf = true;
        }
        if (filter != null) for (Method m : relatedReaders) if (!fieldListReads(instructions(m), set, Set.of(RELATED_FIELD_SET)).isEmpty()) {
            wanted.computeIfAbsent(m, k -> new HashSet<>()).add(RELATED_FIELD_SET);
            relatedHalf = true;
        }
        boolean searchOk = searchHalf, relatedOk = relatedHalf;
        for (Map.Entry<Method, Set<String>> entry : wanted.entrySet()) {
            Method original = entry.getKey(), after = actual(original);
            int count = fieldListReads(instructions(original), set, entry.getValue()).size();
            List<Integer> sites = calls(after, fieldsHook, count);
            boolean hooked = after != null && sites.size() == count;
            if (hooked) {
                List<Instruction> body = instructions(after);
                List<int[]> reads = fieldListReads(body, set, entry.getValue());
                List<Integer> places = new ArrayList<>();
                for (int[] read : reads) places.add(read[0]);
                hooked = places.equals(sites);
                for (int n = 0; hooked && n < reads.size(); n++) {
                    int at = reads.get(n)[0], kept = reads.get(n)[1];
                    hooked = arguments(body.get(at)).equals(List.of(kept)) && at + 1 < body.size()
                            && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == kept;
                }
                if (hooked) for (int at : sites) remove(after, at, at + 2);
                else fail(fieldsHook + " doesn't get each field list right as it's read in " + after);
            }
            if (!hooked) {
                if (entry.getValue().contains(SEARCH_FIELD_SET)) searchOk = false;
                if (entry.getValue().contains(RELATED_FIELD_SET)) relatedOk = false;
            }
        }
        if (searchHalf) for (Method page : pages) {
            Method after = actual(page);
            int before = findings.size();
            if (after != null) prefix(after, pageHook, List.of(parameter(after, 0)), true);
            if (after == null || findings.size() != before) searchOk = false;
        }
        if (relatedHalf) {
            Method after = actual(filter);
            List<Integer> sites = calls(after, dropHook, 1);
            boolean dropped = after != null && sites.size() == 1 && sites.get(0) == 0;
            if (dropped) {
                List<Instruction> body = instructions(after);
                Layout layout = new Layout(after.getImplementation());
                int answer = body.size() > 4 ? firstRegister(body.get(1)) : -1;
                dropped = answer >= 0 && arguments(body.get(0)).equals(List.of(parameter(after, 0)))
                        && body.get(1).getOpcode() == Opcode.MOVE_RESULT && body.get(2).getOpcode() == Opcode.IF_EQZ
                        && firstRegister(body.get(2)) == answer && body.get(3).getOpcode() == Opcode.RETURN && firstRegister(body.get(3)) == answer
                        && layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() == layout.addresses.get(4)
                        // The answer borrows a register the filter's own body never reads before writing.
                        && unread(new FeatureFlow(filter), instructions(filter), 0, answer);
                if (dropped) remove(after, 0, 4);
            }
            if (!dropped) { fail(dropHook + " doesn't drop a saved pin ahead of More to explore's own filter in " + after); relatedOk = false; }
        }
        capability("feedSavedSearch", searchOk);
        capability("feedSavedRelated", relatedOk);
    }

    /**
     * Each static call in [body] asking for the list one of the [wanted] fields of [set] spells out,
     * as {where its kept answer is next used, the register it's kept in}. The set handed over is the
     * one last loaded into the call's register, so search's board and people requests stay out.
     */
    static List<int[]> fieldListReads(List<Instruction> body, String set, Set<String> wanted) {
        List<int[]> out = new ArrayList<>();
        for (int at = 0; at + 1 < body.size(); at++) {
            Instruction i = body.get(at);
            if (i.getOpcode() != Opcode.INVOKE_STATIC && i.getOpcode() != Opcode.INVOKE_STATIC_RANGE) continue;
            if (!(reference(i) instanceof MethodReference called) || !called.getReturnType().equals("Ljava/lang/String;")
                    || called.getParameterTypes().size() != 1 || !called.getParameterTypes().get(0).toString().equals(set)) continue;
            int handed = arguments(i).isEmpty() ? -1 : arguments(i).get(0);
            Instruction loaded = null;
            for (int k = at - 1; k >= 0 && loaded == null; k--) {
                Instruction before = body.get(k);
                if (before.getOpcode().setsRegister() && before instanceof OneRegisterInstruction one && one.getRegisterA() == handed) loaded = before;
            }
            if (loaded == null || loaded.getOpcode() != Opcode.SGET_OBJECT || !(reference(loaded) instanceof FieldReference named)
                    || !named.getDefiningClass().equals(set) || !wanted.contains(named.getName())) continue;
            if (body.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
            out.add(new int[] {at + 2, firstRegister(body.get(at + 1))});
        }
        return out;
    }

    /** A results list's page method: (List, boolean), handing the page on to its parent's own. */
    boolean takesPage(Method m) {
        if (m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !descriptor(m).equals("(Ljava/util/List;Z)V")) return false;
        boolean handsOn = false, parent = false;
        for (Instruction i : instructions(m)) {
            if (reference(i) instanceof MethodReference call && call.getName().equals(m.getName()) && descriptor(call).equals("(Ljava/util/List;Z)V")) handsOn = true;
            if (i.getOpcode() == Opcode.INVOKE_SUPER || i.getOpcode() == Opcode.INVOKE_SUPER_RANGE) parent = true;
        }
        return handsOn && parent;
    }

    /**
     * Back leaves Home right away (#36): Home's Back handler asks the extension where its jump to
     * the top starts, and on a yes goes to the target of its own branch, the false it answers for a
     * feed near the top. The answer borrows a register neither path reads before writing. A build
     * whose handler isn't the shape the patch looks for keeps the jump and claims nothing.
     */
    void homeBack(Contract c) {
        String hook = c.strings.get(0);
        ClassDef home = clean.classes.get(HOME_FEED_FRAGMENT);
        List<Method> handlers = new ArrayList<>();
        if (home != null) for (Method m : home.getMethods()) if (m.getImplementation() != null && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && descriptor(m).equals("()Z") && !homeRefreshCalls(m).isEmpty() && instructions(m).stream().anyMatch(i ->
                reference(i) instanceof MethodReference r && r.getName().equals("computeVerticalScrollOffset"))) handlers.add(m);
        Method handler = handlers.size() == 1 ? handlers.get(0) : null;
        int branch = -1, leave = -1;
        FeatureFlow graph = handler == null ? null : new FeatureFlow(handler);
        List<Instruction> body = handler == null ? List.of() : instructions(handler);
        if (handler != null) {
            int offset = -1;
            for (int at = 0; at < body.size() && offset < 0; at++)
                if (reference(body.get(at)) instanceof MethodReference r && r.getName().equals("computeVerticalScrollOffset")) offset = at;
            List<Integer> branches = new ArrayList<>();
            for (int at = offset + 1; at < body.size(); at++) if (body.get(at).getOpcode() == Opcode.IF_LE) branches.add(at);
            if (branches.size() == 1) {
                branch = branches.get(0);
                for (int next : graph.normal.get(branch)) if (next != branch + 1) leave = next;
            }
        }
        // The patch's own rules: a refresh after the fall-through, which only the branch reaches,
        // and a target that runs straight to returning the false loaded before the branch.
        boolean shaped = leave >= 0 && onlyFrom(graph, branch + 1, branch)
                && body.subList(branch + 1, body.size()).stream().anyMatch(i -> (i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE)
                && reference(i) instanceof MethodReference r && descriptor(r).equals("(" + r.getDefiningClass() + "Ljava/util/HashMap;I)V"));
        if (shaped) {
            int returned = -1;
            for (int at = leave; at < body.size() && returned < 0; at++) if (body.get(at).getOpcode() == Opcode.RETURN) returned = at;
            int answer = returned < 0 ? -1 : firstRegister(body.get(returned));
            for (int at = leave; shaped && returned >= 0 && at < returned; at++)
                shaped = graph.normal.get(at).equals(List.of(at + 1)) && !writes(body.get(at), answer);
            Instruction loaded = null;
            for (int at = branch - 1; at >= 0 && loaded == null && answer >= 0; at--) if (writes(body.get(at), answer)) loaded = body.get(at);
            shaped &= returned >= 0 && loaded != null && loaded.getOpcode() == Opcode.CONST_4 && ((NarrowLiteralInstruction) loaded).getNarrowLiteral() == 0;
        }
        if (!shaped) { capability(c.callee, false); return; }
        Method after = actual(handler);
        List<Integer> sites = calls(after, hook, 1);
        boolean hooked = after != null && sites.size() == 1;
        if (hooked) {
            List<Instruction> patchedBody = instructions(after);
            Layout layout = new Layout(after.getImplementation());
            int at = sites.get(0), target = leave > branch ? leave + 3 : leave;
            int answer = at + 2 < patchedBody.size() ? firstRegister(patchedBody.get(at + 1)) : -1;
            hooked = at == branch + 1 && arguments(patchedBody.get(at)).isEmpty() && answer >= 0
                    && patchedBody.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && patchedBody.get(at + 2).getOpcode() == Opcode.IF_NEZ
                    && firstRegister(patchedBody.get(at + 2)) == answer
                    && layout.addresses.get(at + 2) + ((OffsetInstruction) patchedBody.get(at + 2)).getCodeOffset() == layout.addresses.get(target)
                    && unread(graph, body, branch + 1, answer) && unread(graph, body, leave, answer);
            if (hooked) remove(after, at, at + 3);
            else fail(hook + " doesn't let Back go on from the start of Home's jump to the top in " + after);
        }
        capability(c.callee, hooked);
    }

    /** Whether [m] casts something to [type] and returns that register, unlike a callback that only logs it. */
    private boolean handsBack(Method m, String type) {
        // Handed the page as its one argument, cast in that register and returned. 14.46.0's merged
        // dxg.invoke() also casts a page and returns, but reads it from its own field.
        if (m.getImplementation() == null || m.getParameterTypes().size() != 1 || !m.getParameterTypes().get(0).toString().startsWith("L")) return false;
        int argument = m.getImplementation().getRegisterCount() - 1;
        Set<Integer> returned = new HashSet<>();
        for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.RETURN_OBJECT) returned.add(firstRegister(i));
        if (!returned.contains(argument)) return false;
        for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.CHECK_CAST && type.equals(String.valueOf(reference(i))) && firstRegister(i) == argument) return true;
        return false;
    }

    /** The pin's own static accessor that a pin writer reads right after naming [label]. */
    String pinAccessor(Method writer, String label, String pin) {
        if (writer == null) return null;
        boolean named = false;
        for (Instruction i : instructions(writer)) {
            if (!named) { named = reference(i) instanceof StringReference text && text.getString().equals(label); continue; }
            if (i.getOpcode() == Opcode.INVOKE_STATIC && reference(i) instanceof MethodReference accessor && accessor.getDefiningClass().equals(pin)
                    && accessor.getParameterTypes().size() == 1 && accessor.getParameterTypes().get(0).toString().equals(pin)) return accessor.toString();
        }
        fail("the pin writer has no accessor for " + label);
        return null;
    }
}
