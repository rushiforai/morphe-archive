package compat;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;

import java.io.*;
import java.nio.file.*;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.cert.Certificate;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import static compat.CompatReport.*;
import static compat.Bubbles.*;
import static compat.Coexist.*;
import static compat.Media.*;
import static compat.Inbox.*;
import static compat.MessageLog.*;
import static compat.Tabs.*;
import static compat.Chats.*;
import static compat.Looks.*;
import static compat.Extras.*;
import static compat.TopBar.*;
import static compat.Controls.*;
import static compat.Drawer.*;

/** Message menus: save voice, message actions, seen and reply-read reports, ads, MQTT telemetry, text style and pinned chats. */
final class Menus {

    static final String MENU_PARAMS = "Lcom/facebook/messaging/dialog/MenuDialogParams;";
    static final String MENU_ITEM = "Lcom/facebook/messaging/dialog/MenuDialogItem;";
    static final String MENU_MESSAGE = "Lcom/facebook/messaging/model/messages/Message;";
    static final String MENU_AUDIO_DATA = "Lcom/facebook/messaging/attachments/AudioAttachmentData;";
    static final String MENU_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;";
    static final String MENU_COPY_OF = "Lcom/google/common/collect/ImmutableList;->copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;";
    static final String MENU_FRAGMENT = "Lcom/facebook/messaging/dialog/MenuDialogFragment;";
    static final String MORE_SHEET_TAG = "MORE_ACTION_DRAWER_MENU_DIALOG_TAG";
    static final String AUDIO_MESSAGE_CAST = "null cannot be cast to non-null type com.facebook.xapp.messaging.threadview.model.audio.AudioMessage";

    static String menuString(Instruction i) {
        return i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference s ? s.getString() : null;
    }

    static FieldReference menuField(Instruction i) {
        return i instanceof ReferenceInstruction ri && ri.getReference() instanceof FieldReference f ? f : null;
    }

    static MethodReference menuCall(Instruction i) {
        return i instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference m ? m : null;
    }

    static boolean menuOpenClass(Map<String, ClassDef> byType, String type) {
        var cls = byType.get(type);
        return cls != null && AccessFlags.PUBLIC.isSet(cls.getAccessFlags());
    }

    static boolean menuOpenField(Map<String, ClassDef> byType, FieldReference field, boolean write) {
        if (!menuOpenClass(byType, field.getDefiningClass())) return false;
        for (var f : byType.get(field.getDefiningClass()).getFields())
            if (f.getName().equals(field.getName()) && f.getType().equals(field.getType()) && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) &&
                (!write || !AccessFlags.FINAL.isSet(f.getAccessFlags()))) return true;
        return false;
    }

    static boolean menuOpenMethod(Map<String, ClassDef> byType, MethodReference call, boolean isStatic) {
        if (!menuOpenClass(byType, call.getDefiningClass())) return false;
        for (var m : byType.get(call.getDefiningClass()).getMethods())
            if (m.getName().equals(call.getName()) && m.getReturnType().equals(call.getReturnType()) && params(m).equals(refParams(call)) &&
                AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && AccessFlags.STATIC.isSet(m.getAccessFlags()) == isStatic) return true;
        return false;
    }

    static boolean menuOpenConstructor(Map<String, ClassDef> byType, String type, List<String> wanted) {
        if (!menuOpenClass(byType, type)) return false;
        for (var m : byType.get(type).getMethods())
            if (m.getName().equals("<init>") && params(m).equals(wanted) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())) return true;
        return false;
    }

    /** MenuDialogParams' constructor from its builder, reading the row list straight into its one ImmutableList copy. */
    static boolean menuRowsSite(Method method) {
        var params = params(method);
        if (!MENU_PARAMS.equals(method.getDefiningClass()) || !"<init>".equals(method.getName()) || params.size() != 1 || params.get(0).startsWith("Landroid")) return false;
        var code = instructions(method);
        int copy = -1;
        for (int i = 0; i < code.size(); i++) if (MENU_COPY_OF.equals(ref(code.get(i)))) {
            if (copy >= 0) return false;
            copy = i;
        }
        if (copy <= 0 || copy + 1 >= code.size()) return false;
        var read = code.get(copy - 1);
        var rows = menuField(read);
        if (rows == null || read.getOpcode() != Opcode.IGET_OBJECT || !rows.getDefiningClass().equals(params.get(0)) || !"Ljava/util/List;".equals(rows.getType())) return false;
        int list = ((TwoRegisterInstruction) read).getRegisterA(), source = ((TwoRegisterInstruction) read).getRegisterB();
        if (!callArgs(code.get(copy)).equals(List.of(list)) || code.get(copy + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return false;
        int scratch = register(code.get(copy + 1));
        if (scratch == list || scratch == source || scratch > 15) return false;
        var extras = new HashSet<String>();
        for (var i : code) {
            var f = menuField(i);
            if (f != null && i.getOpcode() == Opcode.IGET_OBJECT && f.getDefiningClass().equals(params.get(0)) && "Ljava/lang/Object;".equals(f.getType()) &&
                ((TwoRegisterInstruction) i).getRegisterB() == source) extras.add(f.toString());
        }
        return extras.size() == 1;
    }

    static final String MENU_BUNDLE_READ = "Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;";

    /**
     * What the Bundle key read at {@code at} says when it's a Redex string pool's answer, as 586's family B taps read it: a
     * constant key, the pool's static (I)String lookup, its answer, then getParcelable by it cast straight to a Message.
     * Null for anything else. Mirrors SaveVoiceMenu.kt's pooledMessageKey and the pool check in resolveSaveVoiceMenu.
     */
    static String menuPooledMessageKey(Map<String, ClassDef> byType, List<Instruction> code, int at) {
        if (at < 2 || at + 3 >= code.size() || code.get(at).getOpcode() != Opcode.MOVE_RESULT_OBJECT || code.get(at - 1).getOpcode() != Opcode.INVOKE_STATIC ||
            !(code.get(at - 1) instanceof FiveRegisterInstruction lookup) || lookup.getRegisterCount() != 1) return null;
        var pool = menuCall(lookup);
        if (pool == null || !"Ljava/lang/String;".equals(pool.getReturnType()) || !refParams(pool).equals(List.of("I"))) return null;
        var key = code.get(at - 2);
        if (!Set.of(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16).contains(key.getOpcode()) || register(key) != lookup.getRegisterC()) return null;
        var read = code.get(at + 1);
        var args = callArgs(read);
        if (read.getOpcode() != Opcode.INVOKE_VIRTUAL || !MENU_BUNDLE_READ.equals(ref(read)) || args.size() < 2 || args.get(1) != register(code.get(at))) return null;
        var message = code.get(at + 2);
        var cast = code.get(at + 3);
        if (message.getOpcode() != Opcode.MOVE_RESULT_OBJECT || cast.getOpcode() != Opcode.CHECK_CAST || !MENU_MESSAGE.equals(ref(cast)) || register(cast) != register(message)) return null;
        var owner = byType.get(pool.getDefiningClass());
        if (owner == null) return null;
        var pools = new ArrayList<Method>();
        for (var m : owner.getMethods()) if (hookId(m).equals(pool.toString())) pools.add(m);
        return pools.size() == 1 ? poolString(pools.get(0), ((NarrowLiteralInstruction) key).getNarrowLiteral()) : null;
    }

    /** The chat menu's tap method: returns the handler field and its type, or null for anything else. */
    static String[] menuTapSite(Method method, Map<String, ClassDef> byType) {
        if (!"Z".equals(method.getReturnType()) || AccessFlags.STATIC.isSet(method.getAccessFlags()) || !params(method).equals(List.of(MENU_ITEM, "Ljava/lang/Object;"))) return null;
        var code = instructions(method);
        int start = -1;
        boolean row = false;
        for (int i = 0; i < code.size(); i++) {
            if ("ThreadItemContextMenuHandler".equals(menuString(code.get(i)))) {
                if (start >= 0) return null;
                start = i;
            }
            if ("rowMessage".equals(menuString(code.get(i)))) row = true;
        }
        // Family B builds read the Bundle's key from a string pool instead.
        for (int i = 0; i < code.size() && !row; i++) if ("rowMessage".equals(menuPooledMessageKey(byType, code, i))) row = true;
        if (start < 0 || !row) return null;
        int scratch = register(code.get(start));
        int first = method.getImplementation().getRegisterCount() - 3;
        if (scratch < 0 || first < 0 || scratch >= first || scratch > 15) return null;
        for (int i = 0; i < start; i++) {
            for (int r = first; r <= first + 2; r++) if (writes(code.get(i), r)) return null;
        }
        // The handler sits in a field of its own type, or (588's merged taps) in an Object field cast straight after the read.
        for (int i = start; i < code.size(); i++) {
            var f = menuField(code.get(i));
            if (f == null || code.get(i).getOpcode() != Opcode.IGET_OBJECT || !f.getDefiningClass().equals(method.getDefiningClass())) continue;
            String type = f.getType();
            if ("Ljava/lang/Object;".equals(type)) {
                if (i + 1 >= code.size() || code.get(i + 1).getOpcode() != Opcode.CHECK_CAST || register(code.get(i + 1)) != register(code.get(i))) return null;
                type = ref(code.get(i + 1));
            }
            if (type == null || !type.startsWith("L") || "Ljava/lang/Object;".equals(type)) return null;
            return new String[] {f.toString(), type};
        }
        return null;
    }

    /** The fetcher's prefetch step: the lazy holder off this, the reader out of it, the voice data, then the data's Uri. */
    static boolean menuAudioPrefetch(Method method) {
        if (!"V".equals(method.getReturnType()) || !params(method).equals(List.of(MENU_SESSION, MENU_MESSAGE))) return false;
        var code = instructions(method);
        if (code.size() < 9) return false;
        var wanted = List.of(Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.CONST_4, Opcode.INVOKE_VIRTUAL,
            Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT);
        for (int i = 0; i < wanted.size(); i++) if (code.get(i).getOpcode() != wanted.get(i)) return false;
        var holder = menuField(code.get(0));
        var get = menuCall(code.get(1));
        var read = menuCall(code.get(5));
        var uri = menuField(code.get(8));
        if (holder == null || get == null || read == null || uri == null) return false;
        // 590 gets the reader through a shared static that takes the lazy's interface. Mirrors isAudioPrefetch.
        return refParams(get).size() == 1 && (!get.getDefiningClass().equals(holder.getType()) || refParams(get).equals(List.of(holder.getType()))) &&
            "Ljava/lang/Object;".equals(get.getReturnType()) &&
            read.getDefiningClass().equals(ref(code.get(3))) && MENU_AUDIO_DATA.equals(read.getReturnType()) && refParams(read).equals(List.of(MENU_MESSAGE, "Ljava/lang/String;")) &&
            MENU_AUDIO_DATA.equals(uri.getDefiningClass()) && "Landroid/net/Uri;".equals(uri.getType());
    }

    /** The held message's More sheet, with the held row's copy still in its register after the builder's made: returns the builder's type, or null. */
    /** The More sheet's own shape: instance, void, five parameters with a HeterogeneousMap fourth (589; 588 took four). Mirrors isMoreSheetShape. */
    static boolean moreSheetShape(Method method) {
        if (!"V".equals(method.getReturnType()) || AccessFlags.STATIC.isSet(method.getAccessFlags())) return false;
        var types = params(method);
        return types.size() == 5 && "Lcom/facebook/xapp/messaging/map/HeterogeneousMap;".equals(types.get(3));
    }

    static String moreSheetBuilder(Method method) {
        if (!moreSheetShape(method)) return null;
        var code = instructions(method);
        boolean tagged = false;
        MethodReference made = null, fragment = null;
        int fragments = 0;
        for (var i : code) {
            if (MORE_SHEET_TAG.equals(menuString(i))) tagged = true;
            var call = menuCall(i);
            if (call != null && i.getOpcode() == Opcode.INVOKE_DIRECT && MENU_PARAMS.equals(call.getDefiningClass()) && "<init>".equals(call.getName())) {
                if (made != null) return null;
                made = call;
            }
            // 590 hands the builder to one static that makes the MenuDialogFragment. Mirrors moreSheetSite.
            if (call != null && i.getOpcode() == Opcode.INVOKE_STATIC && MENU_FRAGMENT.equals(call.getReturnType()) && refParams(call).size() == 1) {
                fragment = call;
                fragments++;
            }
        }
        if (made == null && fragments == 1) made = fragment;
        if (!tagged || made == null || refParams(made).size() != 1) return null;
        String builderType = refParams(made).get(0);
        int at = -1;
        for (int i = 0; i < code.size(); i++) if (code.get(i).getOpcode() == Opcode.NEW_INSTANCE && builderType.equals(ref(code.get(i)))) {
            if (at >= 0) return null;
            at = i;
        }
        if (at < 0 || at + 2 >= code.size()) return null;
        int builder = register(code.get(at));
        var start = code.get(at + 1);
        if (start.getOpcode() != Opcode.INVOKE_DIRECT || !(builderType + "-><init>()V").equals(ref(start)) || !callArgs(start).equals(List.of(builder))) return null;
        int last = method.getImplementation().getRegisterCount() - 1, copy = -1;
        for (int i = 0; i < code.size() && copy < 0; i++)
            if (code.get(i).getOpcode() == Opcode.MOVE_OBJECT_FROM16 && ((TwoRegisterInstruction) code.get(i)).getRegisterB() == last) copy = i;
        if (copy < 0 || copy >= at) return null;
        int hold = register(code.get(copy));
        if (hold == builder || hold > 15 || builder > 15) return null;
        for (int i = copy + 1; i < at; i++) {
            int a = register(code.get(i));
            var op = code.get(i).getOpcode();
            if (a >= 0 && (op.setsRegister() && a == hold || op.setsWideRegister() && a + 1 == hold)) return null;
        }
        return builderType;
    }

    /** A More sheet's tap: reads the row's id, hands the tap to the sheet's five-parameter listener (map fourth), and has a local to spare. */
    static boolean menuSheetTap(Method method) {
        if (!"Z".equals(method.getReturnType()) || AccessFlags.STATIC.isSet(method.getAccessFlags()) || !params(method).equals(List.of(MENU_ITEM, "Ljava/lang/Object;")) ||
            method.getImplementation() == null || method.getImplementation().getRegisterCount() - 3 < 1) return false;
        boolean readsId = false, handsOn = false;
        for (var i : instructions(method)) {
            var f = menuField(i);
            if (i.getOpcode() == Opcode.IGET && f != null && MENU_ITEM.equals(f.getDefiningClass()) && "I".equals(f.getType())) readsId = true;
            var call = menuCall(i);
            if ((i.getOpcode() == Opcode.INVOKE_INTERFACE || i.getOpcode() == Opcode.INVOKE_INTERFACE_RANGE) && call != null && "V".equals(call.getReturnType()) &&
                refParams(call).size() == 5 && "Lcom/facebook/xapp/messaging/map/HeterogeneousMap;".equals(refParams(call).get(3))) handsOn = true;
        }
        return readsId && handsOn;
    }

    /** The one field of the tap's class it reads straight into a cast to this type, or null. */
    static FieldReference menuTapFieldCastTo(List<Instruction> code, String owner, String type) {
        FieldReference found = null;
        for (int i = 0; i + 1 < code.size(); i++) {
            var f = menuField(code.get(i));
            var cast = code.get(i + 1);
            if (f == null || code.get(i).getOpcode() != Opcode.IGET_OBJECT || !owner.equals(f.getDefiningClass()) || cast.getOpcode() != Opcode.CHECK_CAST ||
                !type.equals(ref(cast)) || register(cast) != register(code.get(i))) continue;
            if (found != null && !found.toString().equals(f.toString())) return null;
            found = f;
        }
        return found;
    }

    /** The held message's own interface getter, asked for the row model right before the cast. 586 read a field of the row type. */
    static MethodReference menuAudioRowModel(List<Instruction> code, Map<String, Map<Integer, String>> tables) {
        var loads = stringLoads(code, AUDIO_MESSAGE_CAST, tables);
        if (loads.isEmpty() || loads.get(0)[0] < 2) return null;
        int at = loads.get(0)[0];
        var ask = code.get(at - 2);
        if (code.get(at - 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT ||
            (ask.getOpcode() != Opcode.INVOKE_INTERFACE && ask.getOpcode() != Opcode.INVOKE_INTERFACE_RANGE)) return null;
        var call = menuCall(ask);
        return call != null && refParams(call).isEmpty() && call.getReturnType().startsWith("L") ? call : null;
    }

    /**
     * The merged callback body one 591 armeabi-v7a build also names the cast in: a static (itself, which one) that reads a
     * model it was handed earlier back out of its own Object field. Mirrors SaveVoiceMenu.kt.
     */
    static boolean menuMergedAudioTake(Method m, String model, Map<String, Map<Integer, String>> tables) {
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || !params(m).equals(List.of(m.getDefiningClass(), "I"))) return false;
        var code = instructions(m);
        var loads = stringLoads(code, AUDIO_MESSAGE_CAST, tables);
        if (loads.size() != 1 || loads.get(0)[0] < 2) return false;
        var read = code.get(loads.get(0)[0] - 2);
        var cast = code.get(loads.get(0)[0] - 1);
        var field = menuField(read);
        return cast.getOpcode() == Opcode.CHECK_CAST && model.equals(ref(cast)) && read.getOpcode() == Opcode.IGET_OBJECT && field != null &&
            m.getDefiningClass().equals(field.getDefiningClass()) && "Ljava/lang/Object;".equals(field.getType()) && register(read) == register(cast);
    }

    /** The sheet and its tap, taken only when every piece their stubs are written from reads as expected and is public. */
    static List<Method> saveVoiceSheet(List<ClassDef> classes, Map<String, ClassDef> byType, Map<String, Map<Integer, String>> tables) {
        Method sheet = null;
        String builderType = null;
        for (var c : classes) for (var m : c.getMethods()) {
            String built = moreSheetBuilder(m);
            if (built == null) continue;
            if (sheet != null) return List.of();
            sheet = m;
            builderType = built;
        }
        if (sheet == null) return List.of();
        var sheetClass = byType.get(sheet.getDefiningClass());
        var builderClass = byType.get(builderType);
        if (sheetClass == null || builderClass == null) return List.of();
        int sessions = 0;
        boolean openSession = false;
        for (var f : sheetClass.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && MENU_SESSION.equals(f.getType())) {
            sessions++;
            openSession = AccessFlags.PUBLIC.isSet(f.getAccessFlags());
        }
        int adds = 0;
        for (var m : builderClass.getMethods())
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && "V".equals(m.getReturnType()) && params(m).equals(List.of(MENU_ITEM))) adds++;
        if (sessions != 1 || !openSession || adds != 1 || !AccessFlags.PUBLIC.isSet(sheetClass.getAccessFlags()) || !menuOpenClass(byType, builderType)) return List.of();

        var sheetCode = instructions(sheet);
        var tapTypes = new LinkedHashSet<String>();
        for (int at = 0; at < sheetCode.size(); at++) {
            var f = menuField(sheetCode.get(at));
            if (sheetCode.get(at).getOpcode() != Opcode.IPUT_OBJECT || f == null || !MENU_FRAGMENT.equals(f.getDefiningClass())) continue;
            for (int i = at - 1; i >= 0; i--) if (sheetCode.get(i).getOpcode() == Opcode.NEW_INSTANCE && register(sheetCode.get(i)) == register(sheetCode.get(at))) {
                tapTypes.add(ref(sheetCode.get(i)));
                break;
            }
        }
        String tapClass = null;
        Method tap = null;
        for (var type : tapTypes) {
            var owner = byType.get(type);
            if (owner == null) continue;
            var taps = new ArrayList<Method>();
            for (var m : owner.getMethods())
                if ("Z".equals(m.getReturnType()) && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && params(m).equals(List.of(MENU_ITEM, "Ljava/lang/Object;"))) taps.add(m);
            if (taps.isEmpty()) continue;
            if (tapClass != null || taps.size() != 1) return List.of();
            tapClass = type;
            tap = taps.get(0);
        }
        if (tap == null || !menuSheetTap(tap) || !menuOpenClass(byType, tapClass)) return List.of();
        var tapCode = instructions(tap);
        var sheetField = menuTapFieldCastTo(tapCode, tapClass, sheet.getDefiningClass());
        var heldField = menuTapFieldCastTo(tapCode, tapClass, params(sheet).get(params(sheet).size() - 1));
        if (sheetField == null || heldField == null || !menuOpenField(byType, sheetField, false) || !menuOpenField(byType, heldField, false)) return List.of();

        // 591 looks the cast's message up in a string table.
        var casters = new ArrayList<Method>();
        for (var c : classes) for (var m : c.getMethods())
            if ("V".equals(m.getReturnType()) && !stringLoads(instructions(m), AUDIO_MESSAGE_CAST, tables).isEmpty()) casters.add(m);
        // One of them asks the held message for its model. Any other has to be a merged callback body, or none is trusted.
        Method asks = null;
        MethodReference modelGetter = null;
        for (var m : casters) {
            var getter = menuAudioRowModel(instructions(m), tables);
            if (getter == null) continue;
            if (asks != null) return List.of();
            asks = m;
            modelGetter = getter;
        }
        if (asks == null) return List.of();
        for (var m : casters) if (m != asks && !menuMergedAudioTake(m, modelGetter.getReturnType(), tables)) return List.of();
        var caster = instructions(asks);
        var named = stringLoads(caster, AUDIO_MESSAGE_CAST, tables).get(0);
        String rowModel = modelGetter.toString();
        boolean sheetReads = false;
        for (var i : sheetCode)
            if ((i.getOpcode() == Opcode.INVOKE_INTERFACE || i.getOpcode() == Opcode.INVOKE_INTERFACE_RANGE) && rowModel.equals(ref(i))) sheetReads = true;
        if (!sheetReads) return List.of();
        String audioMessage = null;
        for (int i = named[1] + 1; i < Math.min(named[1] + 5, caster.size()) && audioMessage == null; i++)
            if (caster.get(i).getOpcode() == Opcode.CHECK_CAST) audioMessage = ref(caster.get(i));
        if (audioMessage == null || !byType.containsKey(audioMessage)) return List.of();
        int uris = 0;
        boolean openUri = false;
        for (var f : byType.get(audioMessage).getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && "Landroid/net/Uri;".equals(f.getType())) {
            uris++;
            openUri = AccessFlags.PUBLIC.isSet(f.getAccessFlags());
        }
        boolean modelOpen = menuOpenMethod(byType, modelGetter, false);
        if (uris != 1 || !openUri || !modelOpen || !menuOpenClass(byType, audioMessage)) return List.of();
        return List.of(sheet, tap);
    }

    /**
     * save_voice_menu: MenuDialogParams' constructor, the chat menu's tap method, the More sheet and its tap, taken only when
     * every piece the extension's stubs are written from reads as expected and is public. Mirrors SaveVoiceMenu.kt.
     */
    static List<Method> saveVoiceMenu(List<ClassDef> classes) {
        var byType = new HashMap<String, ClassDef>();
        for (var c : classes) byType.put(c.getType(), c);
        var paramsClass = byType.get(MENU_PARAMS);
        if (paramsClass == null) return List.of();
        Method rows = null;
        for (var m : paramsClass.getMethods()) if (menuRowsSite(m)) {
            if (rows != null) return List.of();
            rows = m;
        }
        if (rows == null) return List.of();
        Method tap = null;
        String[] tapSite = null;
        for (var cls : classes) for (var m : cls.getMethods()) {
            var site = menuTapSite(m, byType);
            if (site == null) continue;
            if (tap != null) return List.of();
            tap = m;
            tapSite = site;
        }
        if (tap == null) return List.of();

        // The handler keeps the account the tap's download runs for.
        var handler = byType.get(tapSite[1]);
        if (handler == null) return List.of();
        Field session = null;
        for (var f : handler.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && MENU_SESSION.equals(f.getType())) {
            if (session != null) return List.of();
            session = f;
        }
        if (session == null || !AccessFlags.PUBLIC.isSet(handler.getAccessFlags()) || !AccessFlags.PUBLIC.isSet(session.getAccessFlags()) || !menuOpenClass(byType, tap.getDefiningClass())) return List.of();
        FieldReference tapField = null;
        for (var i : instructions(tap)) {
            var f = menuField(i);
            if (f != null && f.toString().equals(tapSite[0])) { tapField = f; break; }
        }
        if (tapField == null || !menuOpenField(byType, tapField, false)) return List.of();

        // MenuDialogItem's constructor reads its builder in a fixed order: title resource, id, icon, then two more ints.
        var itemClass = byType.get(MENU_ITEM);
        if (itemClass == null) return List.of();
        Method item = null;
        for (var m : itemClass.getMethods()) {
            var p = params(m);
            if ("<init>".equals(m.getName()) && p.size() == 1 && !p.get(0).startsWith("Landroid")) {
                if (item != null) return List.of();
                item = m;
            }
        }
        if (item == null) return List.of();
        var builder = params(item).get(0);
        if (!AccessFlags.PUBLIC.isSet(item.getAccessFlags()) || !AccessFlags.PUBLIC.isSet(itemClass.getAccessFlags()) || !menuOpenConstructor(byType, builder, List.of())) return List.of();
        var itemCode = instructions(item);
        var ints = new ArrayList<Integer>();
        FieldReference builderTitle = null, builderTag = null;
        int titles = 0, tags = 0;
        for (int i = 0; i < itemCode.size(); i++) {
            var f = menuField(itemCode.get(i));
            if (f == null || !f.getDefiningClass().equals(builder)) continue;
            if (itemCode.get(i).getOpcode() == Opcode.IGET) ints.add(i);
            if (itemCode.get(i).getOpcode() == Opcode.IGET_OBJECT && "Ljava/lang/CharSequence;".equals(f.getType())) { builderTitle = f; titles++; }
            if (itemCode.get(i).getOpcode() == Opcode.IGET_OBJECT && "Ljava/lang/String;".equals(f.getType())) { builderTag = f; tags++; }
        }
        if (ints.size() != 5 || ints.get(1) + 1 >= itemCode.size()) return List.of();
        var idStore = itemCode.get(ints.get(1) + 1);
        var itemId = menuField(idStore);
        if (itemId == null || idStore.getOpcode() != Opcode.IPUT || !MENU_ITEM.equals(itemId.getDefiningClass()) || !"I".equals(itemId.getType())) return List.of();
        var builderId = menuField(itemCode.get(ints.get(1)));
        var builderIcon = menuField(itemCode.get(ints.get(2)));
        if (titles != 1 || tags != 1) return List.of();
        for (var f : List.of(builderId, builderIcon, builderTitle, builderTag)) if (!menuOpenField(byType, f, true)) return List.of();
        if (!menuOpenField(byType, itemId, false)) return List.of();

        // The icon is the constant Save video's row stores in the builder's icon field.
        // 590 looks the tag up in a string table. Mirrors indexOfAnchor.
        Method saveRow = null;
        var tables = stringTables(classes);
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (!MENU_ITEM.equals(m.getReturnType())) continue;
            boolean names = false;
            for (var i : instructions(m)) if ("save_video".equals(menuString(i))) names = true;
            if (!names) names = tableStrings(instructions(m), tables).contains("save_video");
            if (!names) continue;
            if (saveRow != null) return List.of();
            saveRow = m;
        }
        if (saveRow == null) return List.of();
        var saveCode = instructions(saveRow);
        int iconStore = -1;
        for (int i = 0; i < saveCode.size(); i++) if (saveCode.get(i).getOpcode() == Opcode.IPUT && builderIcon.toString().equals(ref(saveCode.get(i)))) { iconStore = i; break; }
        if (iconStore < 1) return List.of();
        var iconLoad = saveCode.get(iconStore - 1);
        if ((iconLoad.getOpcode() != Opcode.CONST && iconLoad.getOpcode() != Opcode.CONST_HIGH16) ||
            register(iconLoad) != ((TwoRegisterInstruction) saveCode.get(iconStore)).getRegisterA()) return List.of();

        // The download, the class that holds it, and the one field of that class whose type reads voice messages for the prefetch.
        var downloads = voiceDownloads(classes);
        if (downloads.size() != 1) return List.of();
        var download = downloads.get(0);
        var fetcher = byType.get(download.getDefiningClass());
        if (fetcher == null) return List.of();
        var request = params(download).get(2);
        if (!menuOpenConstructor(byType, fetcher.getType(), List.of()) || !menuOpenConstructor(byType, request, List.of("Z", "Landroid/net/Uri;")) ||
            !AccessFlags.PUBLIC.isSet(download.getAccessFlags()) || !AccessFlags.PUBLIC.isSet(fetcher.getAccessFlags())) return List.of();
        Field prefetcherField = null;
        Method prefetch = null;
        for (var f : fetcher.getFields()) {
            if (AccessFlags.STATIC.isSet(f.getAccessFlags()) || byType.get(f.getType()) == null) continue;
            Method matched = null;
            int matches = 0;
            for (var m : byType.get(f.getType()).getMethods()) if (menuAudioPrefetch(m)) { matched = m; matches++; }
            if (matches != 1) continue;
            if (prefetcherField != null) return List.of();
            prefetcherField = f;
            prefetch = matched;
        }
        if (prefetcherField == null || !AccessFlags.PUBLIC.isSet(prefetcherField.getAccessFlags()) || !menuOpenClass(byType, prefetcherField.getType())) return List.of();
        var prefetchCode = instructions(prefetch);
        var holderField = menuField(prefetchCode.get(0));
        var holderGet = menuCall(prefetchCode.get(1));
        var reader = ref(prefetchCode.get(3));
        var readAudio = menuCall(prefetchCode.get(5));
        var audioUri = menuField(prefetchCode.get(8));
        if (!menuOpenField(byType, holderField, false) || !menuOpenMethod(byType, holderGet, true) || !menuOpenMethod(byType, readAudio, false) ||
            !menuOpenClass(byType, MENU_AUDIO_DATA) || !menuOpenField(byType, audioUri, false)) return List.of();

        // The reader starts by asking its classifier the message's kind, and goes on only for the one kind that's audio.
        if (byType.get(reader) == null) return List.of();
        Method readMethod = null;
        for (var m : byType.get(reader).getMethods()) if (m.getName().equals(readAudio.getName()) && params(m).equals(refParams(readAudio))) {
            if (readMethod != null) return List.of();
            readMethod = m;
        }
        if (readMethod == null) return List.of();
        var readCode = instructions(readMethod);
        FieldReference classifierField = null;
        for (var i : readCode) {
            var f = menuField(i);
            if (f != null && i.getOpcode() == Opcode.IGET_OBJECT && f.getDefiningClass().equals(reader)) { classifierField = f; break; }
        }
        if (classifierField == null) return List.of();
        // 586's reader asks the classifier's session-free static step itself, the step a row added with no account at hand asks too.
        var classifier = byType.get(classifierField.getType());
        if (classifier == null) return List.of();
        int ask = -1;
        for (int i = 0; i < readCode.size(); i++) {
            var call = menuCall(readCode.get(i));
            if (call != null && readCode.get(i).getOpcode() == Opcode.INVOKE_STATIC && call.getDefiningClass().equals(classifier.getType()) &&
                refParams(call).equals(List.of(classifier.getType(), MENU_MESSAGE))) { ask = i; break; }
        }
        if (ask < 0 || ask + 2 >= readCode.size()) return List.of();
        var asked = menuCall(readCode.get(ask));
        var kind = asked.getReturnType();
        if (readCode.get(ask + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT || readCode.get(ask + 2).getOpcode() != Opcode.SGET_OBJECT) return List.of();
        var audioKind = menuField(readCode.get(ask + 2));
        if (audioKind == null || !audioKind.getType().equals(kind)) return List.of();
        Method classify = null;
        for (var m : classifier.getMethods())
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals(kind) && params(m).equals(List.of(classifier.getType(), MENU_MESSAGE))) {
                if (classify != null) return List.of();
                classify = m;
            }
        if (classify == null || !classify.getName().equals(asked.getName()) || !menuOpenField(byType, classifierField, false) || !AccessFlags.PUBLIC.isSet(classifier.getAccessFlags()) || !AccessFlags.PUBLIC.isSet(classify.getAccessFlags()) ||
            !menuOpenField(byType, audioKind, false) || !menuOpenClass(byType, MENU_MESSAGE) || !menuOpenClass(byType, kind)) return List.of();
        var sheet = saveVoiceSheet(classes, byType, tables);
        return sheet.isEmpty() ? List.of() : List.of(rows, tap, sheet.get(0), sheet.get(1));
    }

    static final String ACTIONS_COPY = "Lcom/google/common/collect/ImmutableList;->copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;";
    static final String ACTIONS_LIST = "Lcom/google/common/collect/ImmutableList;";
    static final String ACTIONS_LIST_BUILDER = "Lcom/google/common/collect/ImmutableList$Builder;";
    /** What the sorted list's static build takes, armeabi-v7a's with the last items. Mirrors MessageActions.kt. */
    static final Set<List<String>> ACTIONS_LIST_BUILDS = Set.of(List.of(ACTIONS_LIST_BUILDER), List.of(ACTIONS_LIST_BUILDER, "Ljava/lang/Iterable;"));
    static final Set<Opcode> ACTIONS_MOVES = EnumSet.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);
    /** Where a straight path ends: nothing falls through past these. */
    static final Set<Opcode> ACTIONS_PATH_ENDS = EnumSet.of(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.RETURN, Opcode.RETURN_VOID,
        Opcode.RETURN_OBJECT, Opcode.RETURN_WIDE, Opcode.THROW);

    static Integer actionMoveSource(Instruction i) {
        return ACTIONS_MOVES.contains(i.getOpcode()) ? ((TwoRegisterInstruction) i).getRegisterB() : null;
    }

    /** Whether any try block covers the instruction at index. */
    static boolean actionCovered(Method m, List<Instruction> code, int index) {
        int address = 0;
        for (int k = 0; k < index; k++) address += code.get(k).getCodeUnits();
        for (var b : m.getImplementation().getTryBlocks())
            if (address >= b.getStartCodeAddress() && address < b.getStartCodeAddress() + b.getCodeUnitCount()) return true;
        return false;
    }

    /** The held message itself, or a copy of it made straight from its parameter or from one earlier copy of it. */
    static boolean actionHoldsHeld(List<Instruction> code, int register, int at, int held, int hops) {
        if (register == held) return true;
        for (int k = 0; k < code.size(); k++) if (writes(code.get(k), register)) {
            Integer from = actionMoveSource(code.get(k));
            return k < at && hops > 0 && from != null && actionHoldsHeld(code, from, k, held, hops - 1);
        }
        return false;
    }

    /**
     * message_actions: the method that builds a held message's actions, an instance method of (held message, EnumMap) that
     * names "menuItems", whose only copy measured right away is the full list before the cut, with the message's own sent
     * flag read off it. Mirrors MessageActions.kt's actionsBarSite.
     */
    static boolean messageActionsSite(Method m) {
        var p = params(m);
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getReturnType().startsWith("L") || p.size() != 2 || !"Ljava/util/EnumMap;".equals(p.get(1))) return false;
        var code = instructions(m);
        boolean marked = false;
        for (var i : code) if ("menuItems".equals(menuString(i))) marked = true;
        if (!marked) return false;
        int copy = -1;
        for (int i = 0; i + 2 < code.size(); i++) {
            if (!ACTIONS_COPY.equals(ref(code.get(i))) || code.get(i + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
            var c = menuCall(code.get(i + 2));
            if (c == null || !"size".equals(c.getName()) || !"I".equals(c.getReturnType()) || !c.getParameterTypes().isEmpty()) continue;
            if (copy != -1) return false;
            copy = i;
        }
        if (copy == -1) return false;
        int list = register(code.get(copy + 1)), at = copy + 2;
        var size = code.get(at);
        if (size.getOpcode() != Opcode.INVOKE_VIRTUAL && size.getOpcode() != Opcode.INVOKE_INTERFACE || !callArgs(size).equals(List.of(list))) return false;
        if (at + 2 >= code.size() || code.get(at + 1).getOpcode() != Opcode.MOVE_RESULT) return false;
        int scratch = register(code.get(at + 1));
        if (code.get(at + 2).getOpcode() != Opcode.IF_LE || ((TwoRegisterInstruction) code.get(at + 2)).getRegisterA() != scratch) return false;
        if (list > 15 || scratch > 15 || list == scratch || actionCovered(m, code, at)) return false;
        int held = parameterRegister(m, 1);
        for (var i : code) if (writes(i, held)) return false;
        // The sent flag: held.row().call(), the row getter declared on the held message's own type (586 cast and read a field).
        // 588 asks for the row once and asks it for the flag further down the straight path, before the register is reused.
        var sent = new HashSet<List<String>>();
        for (int j = 0; j + 1 < code.size(); j++) {
            if (code.get(j).getOpcode() != Opcode.INVOKE_INTERFACE) continue;
            var row = menuCall(code.get(j));
            var args = callArgs(code.get(j));
            if (row == null || !row.getDefiningClass().equals(p.get(0)) || !row.getParameterTypes().isEmpty() || !row.getReturnType().startsWith("L")) continue;
            if (args.size() != 1 || !actionHoldsHeld(code, args.get(0), j, held, 2) || code.get(j + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
            int model = register(code.get(j + 1));
            for (int k = j + 2; k + 1 < code.size(); k++) {
                var call = menuCall(code.get(k));
                if (code.get(k).getOpcode() == Opcode.INVOKE_INTERFACE && callArgs(code.get(k)).equals(List.of(model)) && call != null &&
                    call.getDefiningClass().equals(row.getReturnType()) && "Z".equals(call.getReturnType()) && call.getParameterTypes().isEmpty()) {
                    if (code.get(k + 1).getOpcode() == Opcode.MOVE_RESULT) sent.add(List.of(ref(code.get(j)), ref(code.get(k))));
                    break;
                }
                if (writes(code.get(k), model) || ACTIONS_PATH_ENDS.contains(code.get(k).getOpcode())) break;
            }
        }
        return sent.size() == 1;
    }

    /**
     * message_actions_more: the held message's More sheet, the one method that names MORE_SHEET_TAG, where the sorted list
     * and the skip past the sort meet at the new row builder. Mirrors MessageActions.kt's actionsMoreSite.
     */
    static boolean messageActionsMoreSite(Method m) {
        if (!moreSheetShape(m)) return false;
        var code = instructions(m);
        boolean tagged = false;
        for (var i : code) if (MORE_SHEET_TAG.equals(menuString(i))) tagged = true;
        if (!tagged) return false;
        // Every read of the handed list goes through one field, and the sorted one comes out of a static build(builder),
        // or build(builder, rest) on armeabi-v7a.
        int read = -1;
        String field = null;
        for (int k = 0; k < code.size(); k++) {
            var f = menuField(code.get(k));
            if (code.get(k).getOpcode() != Opcode.IGET_OBJECT || f == null || !f.getDefiningClass().equals(m.getDefiningClass()) || !ACTIONS_LIST.equals(f.getType())) continue;
            if (field != null && !field.equals(f.toString())) return false;
            if (read == -1) read = k;
            field = f.toString();
        }
        if (read == -1 || read + 1 >= code.size()) return false;
        int list = ((TwoRegisterInstruction) code.get(read)).getRegisterA();
        int sheet = ((TwoRegisterInstruction) code.get(read)).getRegisterB();
        var test = code.get(read + 1).getOpcode();
        if (test != Opcode.IF_EQZ && test != Opcode.IF_NEZ) return false;
        int at = mediaTarget(code, read + 1);
        if (at < read + 4 || code.get(at).getOpcode() != Opcode.NEW_INSTANCE) return false;
        int scratch = register(code.get(at));
        if (code.get(at - 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT || register(code.get(at - 1)) != list) return false;
        var built = menuCall(code.get(at - 2));
        if (code.get(at - 2).getOpcode() != Opcode.INVOKE_STATIC || built == null || !ACTIONS_LIST.equals(built.getReturnType()) ||
            !ACTIONS_LIST_BUILDS.contains(refParams(built))) return false;
        if (list > 15 || scratch > 15 || sheet > 15 || list == scratch || list == sheet || scratch == sheet) return false;
        for (int k = read + 1; k < at; k++) if (writes(code.get(k), sheet)) return false;
        int landings = 0;
        for (int k = 0; k < code.size(); k++) {
            var op = code.get(k).getOpcode();
            if (code.get(k) instanceof OffsetInstruction && op != Opcode.PACKED_SWITCH && op != Opcode.SPARSE_SWITCH && mediaTarget(code, k) == at) landings++;
        }
        return landings == 1 && !mediaTargets(m, false).contains(at) && !actionCovered(m, code, at);
    }

    static List<Method> messageActions(List<ClassDef> classes) {
        Method found = null;
        for (var c : classes) for (var m : c.getMethods()) if (messageActionsSite(m)) {
            if (found != null) return List.of();
            found = m;
        }
        return found == null ? List.of() : List.of(found);
    }

    static List<Method> messageActionsMore(List<ClassDef> classes) {
        Method found = null;
        for (var c : classes) for (var m : c.getMethods()) if (messageActionsMoreSite(m)) {
            if (found != null) return List.of();
            found = m;
        }
        return found == null ? List.of() : List.of(found);
    }

    static final String SEND_MESSAGE_EVENT = "Lcom/facebook/xapp/messaging/composer/send/event/SendMessageEvent;";

    /**
     * hide_read_receipts: the open chat's seen handler, a static (FbUserSession, own class, String)V that names
     * MARK_THREAD_AS_SEEN_JOB and broadcast_message_seen_internal. reply_read: the common typed composer
     * dispatcher. Mirrors ReadReceipts.kt.
     */
    static List<Method> chatSeenBroadcasts(List<ClassDef> classes) {
        var seen = new ArrayList<Method>();
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null || !AccessFlags.STATIC.isSet(method.getAccessFlags()) ||
                !"V".equals(method.getReturnType())) continue;
            var params = new ArrayList<String>();
            for (var t : method.getParameterTypes()) params.add(t.toString());
            if (!params.equals(List.of("Lcom/facebook/auth/usersession/FbUserSession;", cls.getType(), "Ljava/lang/String;"))) continue;
            var strings = new HashSet<String>();
            for (var i : method.getImplementation().getInstructions())
                if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr) strings.add(sr.getString());
            if (strings.contains("MARK_THREAD_AS_SEEN_JOB") && strings.contains("broadcast_message_seen_internal") && seenThreadStore(cls))
                seen.add(method);
        }
        return seen;
    }

    static final String THREAD_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;";

    /**
     * The seen hook reads the chat from the handler's own ThreadKey field, which ReadReceipts.kt's
     * resolveReadReceiptThreadFields takes as the class's one public final ThreadKey field, stored once by its
     * (FbUserSession, ThreadKey, ...) constructor straight from that parameter into this. Mirrored so a changed field or
     * constructor shows up here instead of at patch time.
     */
    static boolean seenThreadStore(ClassDef owner) {
        Field field = null;
        for (var f : owner.getFields()) {
            if (!THREAD_KEY.equals(f.getType()) || !AccessFlags.PUBLIC.isSet(f.getAccessFlags()) || !AccessFlags.FINAL.isSet(f.getAccessFlags())) continue;
            if (field != null) return false;
            field = f;
        }
        if (field == null) return false;
        Method ctor = null;
        for (var m : owner.getMethods()) {
            var p = m.getParameterTypes();
            if (!"<init>".equals(m.getName()) || m.getImplementation() == null || p.size() < 2 ||
                    !"Lcom/facebook/auth/usersession/FbUserSession;".contentEquals(p.get(0)) || !THREAD_KEY.contentEquals(p.get(1))) continue;
            if (ctor != null) return false;
            ctor = m;
        }
        if (ctor == null) return false;
        int parameterRegisters = 1;
        for (var t : ctor.getParameterTypes()) parameterRegisters += t.charAt(0) == 'J' || t.charAt(0) == 'D' ? 2 : 1;
        int self = ctor.getImplementation().getRegisterCount() - parameterRegisters;
        int stores = 0;
        boolean direct = false;
        for (var i : ctor.getImplementation().getInstructions()) {
            // Like the patch, a constructor that reuses this or the ThreadKey's register before the store doesn't count.
            if (stores == 0 && i.getOpcode().setsRegister() && i instanceof OneRegisterInstruction written) {
                int low = written.getRegisterA(), high = low + (i.getOpcode().setsWideRegister() ? 1 : 0);
                if (low <= self && self <= high || low <= self + 2 && self + 2 <= high) return false;
            }
            if (i.getOpcode() != Opcode.IPUT_OBJECT || !(((ReferenceInstruction) i).getReference() instanceof FieldReference ref) ||
                    !owner.getType().equals(ref.getDefiningClass()) || !field.getName().equals(ref.getName()) || !field.getType().equals(ref.getType()))
                continue;
            stores++;
            var registers = (TwoRegisterInstruction) i;
            direct = registers.getRegisterA() == self + 2 && registers.getRegisterB() == self;
        }
        return stores == 1 && direct;
    }

    /**
     * delivery_receipt: the batch manager that publishes Delivered, an instance (FbUserSession, payload, Optional,
     * String)V naming its op, its own tag and its topic. The patch proves the batch has left its holder; this is the
     * outline, so a moved sender shows up here. Mirrors ReadReceipts.kt.
     */
    static List<Method> deliveryReceiptSends(List<ClassDef> classes) {
        var sends = new ArrayList<Method>();
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null || AccessFlags.STATIC.isSet(method.getAccessFlags()) ||
                !"V".equals(method.getReturnType()) || method.getParameterTypes().size() != 4 ||
                !"Lcom/facebook/auth/usersession/FbUserSession;".contentEquals(method.getParameterTypes().get(0))) continue;
            var strings = new HashSet<String>();
            for (var i : method.getImplementation().getInstructions())
                if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr) strings.add(sr.getString());
            if (strings.contains("send_delivery_receipt_batch") && strings.contains("DefaultSendDeliveryReceiptManager") &&
                strings.contains("/t_dr_batch")) sends.add(method);
        }
        return sends;
    }

    static final Set<String> REACTION_MUTATIONS = Set.of("react_to_message", "react_to_message_v2");

    /**
     * reaction_read: the two reaction sends, instance (ThreadKey, ...)V methods of one class that each name one of the
     * reaction mutations, as a literal or by number in a string table. Mirrors ReactionRead.kt.
     */
    static List<Method> reactionSends(List<ClassDef> classes, Map<String, Map<Integer, String>> tables) {
        var sends = new ArrayList<Method>();
        var mutations = new ArrayList<String>();
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null || AccessFlags.STATIC.isSet(method.getAccessFlags()) ||
                AccessFlags.ABSTRACT.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType()) ||
                method.getParameterTypes().isEmpty() || !THREAD_KEY.contentEquals(method.getParameterTypes().get(0))) continue;
            var code = instructions(method);
            var named = new HashSet<String>(tableStrings(code, tables));
            for (var i : code)
                if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference s) named.add(s.getString());
            named.retainAll(REACTION_MUTATIONS);
            if (named.size() != 1) continue;
            sends.add(method);
            mutations.add(named.iterator().next());
        }
        var owners = new HashSet<String>();
        for (var send : sends) owners.add(send.getDefiningClass());
        Collections.sort(mutations);
        return owners.size() == 1 && mutations.equals(List.of("react_to_message", "react_to_message_v2")) ? sends : List.of();
    }

    static List<Method> replyReadDispatches(List<ClassDef> classes) {
        var events = new ArrayList<Method>();
        for (var cls : classes) {
            for (var method : cls.getMethods()) {
                var params = method.getParameterTypes();
                if (!AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType()) || params.size() != 15 ||
                        !"Lcom/facebook/auth/usersession/FbUserSession;".contentEquals(params.get(0)) || !SEND_MESSAGE_EVENT.contentEquals(params.get(11)) ||
                        method.getImplementation() == null) continue;
                var strings = new HashSet<String>();
                for (var i : method.getImplementation().getInstructions())
                    if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr) strings.add(sr.getString());
                if (strings.contains("AdapterSender") && strings.contains("meta_ai_invocation") && replyReadShape(method)) events.add(method);
            }
        }
        return events;
    }

    /**
     * Where ReadReceipts.kt's REPLY_READ_SHAPE puts the pieces: the event copy and its register, the composer copy and its
     * register, the account copy and its register, the thread's null default and its register, the thread's register,
     * the null path's copy, the dispatch, the dispatch's first register, how far before the dispatch the composer is
     * staged, the register the dispatch's first String comes from, and the frame size.
     */
    static final int[] REPLY_READ_SHAPE = {4, 3, 10, 25, 20, 6, 26, 18, 8, 109, 237, 12, 5, 22, 41};

    /** Each shape by its body size: 399 instructions on 591. */
    static final Map<Integer, int[]> REPLY_READ_SHAPES = Map.of(399, REPLY_READ_SHAPE);

    /**
     * reply_read injects at a fixed index, so ReadReceipts.kt's validateReplyRead pins the method's shape. The same
     * outline is checked here, so a changed body shows up as unresolved instead of passing until patch time: the frame,
     * the copies out of p11, p4 and p0, the typed ThreadKey getter on p7's type two after the null default, the null
     * path's copy into the thread's register, p7's register left alone after its getter (the hook parks the thread
     * there), the composer and account staged into the dispatch's first two registers,
     * and the five-argument dispatch on p4's type that starts with the FbUserSession and ends with two Strings. The
     * dataflow proof stays in the patch.
     */
    static boolean replyReadShape(Method method) {
        var impl = method.getImplementation();
        if (impl == null) return false;
        var code = new ArrayList<Instruction>();
        impl.getInstructions().forEach(code::add);
        int[] shape = REPLY_READ_SHAPES.get(code.size());
        if (shape == null || impl.getRegisterCount() != shape[14]) return false;
        int event = shape[0], eventReg = shape[1], composer = shape[2], composerReg = shape[3], session = shape[4], account = shape[5];
        int n = shape[6], nullReg = shape[7], thread = shape[8], absent = shape[9], d = shape[10], first = shape[11], staged = d - shape[12];
        if (account > 15 || thread == account) return false;
        var params = method.getParameterTypes();
        int[] p = new int[params.size()];
        int next = impl.getRegisterCount() - params.stream().mapToInt(t -> t.charAt(0) == 'J' || t.charAt(0) == 'D' ? 2 : 1).sum();
        for (int at = 0; at < p.length; at++) { p[at] = next; next += params.get(at).charAt(0) == 'J' || params.get(at).charAt(0) == 'D' ? 2 : 1; }
        if (code.get(n + 2).getOpcode() != Opcode.INVOKE_INTERFACE_RANGE || !(code.get(n + 2) instanceof ReferenceInstruction g) ||
                !(g.getReference() instanceof MethodReference getter) || !params.get(7).toString().equals(getter.getDefiningClass()) ||
                !getter.getParameterTypes().isEmpty() || !"Lcom/facebook/messaging/model/threadkey/ThreadKey;".equals(getter.getReturnType()))
            return false;
        var getterArgs = (RegisterRangeInstruction) code.get(n + 2);
        if (getterArgs.getStartRegister() != p[7] || getterArgs.getRegisterCount() != 1) return false;
        if (code.get(n + 3).getOpcode() != Opcode.MOVE_RESULT_OBJECT || register(code.get(n + 3)) != thread) return false;
        if (!copies(code.get(event), eventReg, p[11]) || !copies(code.get(composer), composerReg, p[4]) || !copies(code.get(session), account, p[0]) ||
            !copies(code.get(absent), thread, nullReg) || !copies(code.get(staged), first, composerReg) || !copies(code.get(staged + 1), first + 1, account))
            return false;
        int stringMoves = 0;
        for (int at = d - 6; at < d; at++) if (copies(code.get(at), first + 4, shape[13])) stringMoves++;
        if (stringMoves != 1) return false;
        // The thread is parked in the provider's register after its getter, so nothing else may read or write that register.
        if (thread == p[7]) return false;
        for (int at = n + 3; at < code.size(); at++) if (flowReads(code.get(at), p[7]) || writes(code.get(at), p[7])) return false;
        var zero = code.get(n).getOpcode();
        if (zero != Opcode.CONST_4 && zero != Opcode.CONST_16 || register(code.get(n)) != nullReg ||
            ((NarrowLiteralInstruction) code.get(n)).getNarrowLiteral() != 0 || code.get(n + 1).getOpcode() != Opcode.IF_EQZ ||
            register(code.get(n + 1)) != p[7] || !jumpsTo(code, n + 1, absent)) return false;
        if (code.get(d).getOpcode() != Opcode.INVOKE_INTERFACE_RANGE || !(code.get(d) instanceof ReferenceInstruction di) ||
                !(di.getReference() instanceof MethodReference dispatch) || !params.get(4).toString().equals(dispatch.getDefiningClass()) ||
                !"V".equals(dispatch.getReturnType())) return false;
        var types = dispatch.getParameterTypes();
        if (types.size() != 5 || !"Lcom/facebook/auth/usersession/FbUserSession;".contentEquals(types.get(0)) ||
            !"Ljava/lang/String;".contentEquals(types.get(3)) || !"Ljava/lang/String;".contentEquals(types.get(4)) ||
            ((RegisterRangeInstruction) code.get(d)).getStartRegister() != first || ((RegisterRangeInstruction) code.get(d)).getRegisterCount() != 6)
            return false;
        // The branches validateReplyRead proves its dataflow on.
        int[] address = new int[code.size() + 1];
        var index = new HashMap<Integer, Integer>();
        for (int at = 0; at < code.size(); at++) { index.put(address[at], at); address[at + 1] = address[at] + code.get(at).getCodeUnits(); }
        var targets = new HashSet<Integer>();
        for (int at = 0; at < code.size(); at++) {
            if (!(code.get(at) instanceof OffsetInstruction jump)) continue;
            Integer landed = index.get(address[at] + jump.getCodeOffset());
            if (landed == null) return false;
            if (code.get(landed) instanceof SwitchPayload payload) {
                for (var element : payload.getSwitchElements()) targets.add(index.get(address[at] + element.getOffset()));
            } else targets.add(landed);
        }
        for (var block : impl.getTryBlocks()) {
            for (var handler : block.getExceptionHandlers()) targets.add(index.get(handler.getHandlerCodeAddress()));
            // Code inserted after the dispatch would land inside a try that covers the seam.
            for (int at = staged - 3; at <= d + 1; at++)
                if (address[at] >= block.getStartCodeAddress() && address[at] < block.getStartCodeAddress() + block.getCodeUnitCount()) return false;
        }
        // Messenger's own branches may land on the composer's staging, never past it.
        for (int at = staged + 1; at <= d + 1; at++) if (targets.contains(at)) return false;
        for (int at : new int[] {n, n + 1, n + 2, n + 3}) if (targets.contains(at)) return false;
        return true;
    }

    /** A copy of one object register into another, at whatever width the two registers need. */
    static boolean copies(Instruction instruction, int to, int from) {
        var op = instruction.getOpcode();
        return (op == Opcode.MOVE_OBJECT || op == Opcode.MOVE_OBJECT_FROM16 || op == Opcode.MOVE_OBJECT_16) &&
            instruction instanceof TwoRegisterInstruction move && move.getRegisterA() == to && move.getRegisterB() == from;
    }

    /**
     * attribution_uploads: the one void worker that takes the session and names both the AttributionIdUpdate failure
     * text and the IAdvertisingIdService Binder fallback. In 586 it sits on an obfuscated class, not LatStatusJob.
     * Mirrors AttributionUploads.kt.
     */
    static List<Method> attributionUploads(List<ClassDef> classes) {
        var uploads = new ArrayList<Method>();
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null || !"V".equals(method.getReturnType()) ||
                method.getParameterTypes().stream().noneMatch(t -> "Lcom/facebook/auth/usersession/FbUserSession;".equals(t.toString()))) continue;
            var strings = new HashSet<String>();
            for (var i : method.getImplementation().getInstructions())
                if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr) strings.add(sr.getString());
            if (strings.contains("Failure while creating and sending attribution state through AttributionIdUpdate.") &&
                strings.contains("com.google.android.gms.ads.identifier.internal.IAdvertisingIdService")) uploads.add(method);
        }
        return uploads.size() == 1 ? uploads : List.of();
    }

    /**
     * ad_events: the static (context, FbUserSession, four Strings)V click-to-message entry event that reads ad_id and
     * page_id, and the inbox tracker's non-static (rows, Z)V callback that names InboxCustomizedImpressionTracker and
     * inbox2_vr. Mirrors AdEvents.kt.
     */
    static List<Method> adEvents(List<ClassDef> classes) {
        var events = new ArrayList<Method>();
        var string = "Ljava/lang/String;";
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null || !"V".equals(method.getReturnType())) continue;
            var params = new ArrayList<String>();
            for (var t : method.getParameterTypes()) params.add(t.toString());
            var isStatic = AccessFlags.STATIC.isSet(method.getAccessFlags());
            var entry = isStatic && params.size() == 6 && params.get(1).equals("Lcom/facebook/auth/usersession/FbUserSession;") &&
                params.subList(2, 6).equals(List.of(string, string, string, string));
            var visibility = !isStatic && params.size() == 2 && params.get(1).equals("Z");
            if (!entry && !visibility) continue;
            var strings = new HashSet<String>();
            for (var i : method.getImplementation().getInstructions())
                if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr) strings.add(sr.getString());
            // 588 moves page_id into a static helper and names the impression's client token in the event instead.
            if (entry && strings.contains("ad_id") && (strings.contains("page_id") || strings.contains("ad_impression_client_token")) ||
                visibility && strings.contains("inbox2_vr") && strings.contains("InboxCustomizedImpressionTracker")) events.add(method);
        }
        return events;
    }

    /**
     * dwell_tracking: the dwell session manager's own end-of-session method, static (manager, session id, time)V, named
     * by the two reports it files, fb_ads_fine_grained_dwell and fine_grained_dwell_timestamps. Mirrors DwellTracking.kt.
     */
    static List<Method> dwellTracking(List<ClassDef> classes) {
        var reports = new ArrayList<Method>();
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null || !"V".equals(method.getReturnType())) continue;
            if (!AccessFlags.STATIC.isSet(method.getAccessFlags())) continue;
            var params = new ArrayList<String>();
            for (var t : method.getParameterTypes()) params.add(t.toString());
            if (!params.equals(List.of(method.getDefiningClass(), "Ljava/lang/String;", "J"))) continue;
            var strings = literals(method);
            if (strings.contains("fb_ads_fine_grained_dwell") && strings.contains("fine_grained_dwell_timestamps")) reports.add(method);
        }
        return reports;
    }

    static Set<String> literals(Method method) {
        var strings = new HashSet<String>();
        for (var i : instructions(method))
            if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr) strings.add(sr.getString());
        return strings;
    }

    /** The publish's not-connected answer: the first sget-object after "not_connected", returned at once, of its own class. */
    static boolean hasNotSentAnswer(List<Instruction> code) {
        int logged = -1;
        for (int i = 0; i < code.size(); i++) {
            if (!(code.get(i) instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr &&
                "not_connected".equals(sr.getString()))) continue;
            if (logged >= 0) return false;
            logged = i;
        }
        if (logged < 0) return false;
        for (int i = logged + 1; i < code.size() - 1; i++) {
            if (code.get(i).getOpcode() != Opcode.SGET_OBJECT) continue;
            if (!(((ReferenceInstruction) code.get(i)).getReference() instanceof FieldReference field)) return false;
            return code.get(i + 1).getOpcode() == Opcode.RETURN_OBJECT && register(code.get(i + 1)) == register(code.get(i)) &&
                field.getType().equals(field.getDefiningClass());
        }
        return false;
    }

    /** One iget-boolean tested by the next if-eqz whose false branch is the plain ping, a static (own class, X)V call. */
    static boolean hasHealthKeepaliveFlag(Method method) {
        var code = instructions(method);
        int topic = -1;
        for (int i = 0; i < code.size() && topic < 0; i++)
            if (code.get(i) instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference sr &&
                "/mqtt_health_stats".equals(sr.getString())) topic = i;
        int sites = 0;
        for (int at = 0; at < topic; at++) {
            if (code.get(at).getOpcode() != Opcode.IGET_BOOLEAN || code.get(at + 1).getOpcode() != Opcode.IF_EQZ ||
                ((TwoRegisterInstruction) code.get(at)).getRegisterA() != register(code.get(at + 1))) continue;
            for (int target = 0; target < code.size(); target++) {
                if (!jumpsTo(code, at + 1, target)) continue;
                if (code.get(target).getOpcode() == Opcode.INVOKE_STATIC &&
                    ((ReferenceInstruction) code.get(target)).getReference() instanceof MethodReference ping &&
                    ping.getDefiningClass().equals(method.getDefiningClass()) && "V".equals(ping.getReturnType()) &&
                    ping.getParameterTypes().size() == 2 && ping.getParameterTypes().get(0).toString().equals(method.getDefiningClass())) sites++;
                break;
            }
        }
        return sites == 1;
    }

    /**
     * mqtt_telemetry: the MQTT client's instance publish (two callbacks, Integer, String, String, [B, I, J) that names
     * exception/publish, not_connected and /mqtt_health_stats and returns a singleton when not connected, and the same
     * class's instance (String)V keepalive that names exception/send_keepalive and /mqtt_health_stats and picks the plain
     * ping on one config flag. Both or neither. Mirrors MqttTelemetry.kt.
     */
    static List<Method> mqttTelemetry(List<ClassDef> classes) {
        var publish = new ArrayList<Method>();
        var keepalive = new ArrayList<Method>();
        var tail = List.of("Ljava/lang/Integer;", "Ljava/lang/String;", "Ljava/lang/String;", "[B", "I", "J");
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null || AccessFlags.STATIC.isSet(method.getAccessFlags())) continue;
            var params = new ArrayList<String>();
            for (var t : method.getParameterTypes()) params.add(t.toString());
            var strings = literals(method);
            if (params.size() == 8 && method.getReturnType().startsWith("L") && params.get(0).startsWith("L") &&
                params.get(1).startsWith("L") && params.subList(2, 8).equals(tail) &&
                strings.containsAll(List.of("exception/publish", "not_connected", "/mqtt_health_stats")) &&
                hasNotSentAnswer(instructions(method))) publish.add(method);
            if (params.equals(List.of("Ljava/lang/String;")) && "V".equals(method.getReturnType()) &&
                strings.containsAll(List.of("exception/send_keepalive", "/mqtt_health_stats")) &&
                hasHealthKeepaliveFlag(method)) keepalive.add(method);
        }
        if (publish.size() != 1 || keepalive.size() != 1 ||
            !publish.get(0).getDefiningClass().equals(keepalive.get(0).getDefiningClass())) return List.of();
        return List.of(publish.get(0), keepalive.get(0));
    }

    /** The selection change's one invoke-super of Android's onSelectionChanged, made on this. */
    static boolean hasSelectionSuperCall(Method method) {
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || method.getImplementation() == null ||
            !"onSelectionChanged".equals(method.getName()) || !"V".equals(method.getReturnType())) return false;
        var params = new ArrayList<String>();
        for (var t : method.getParameterTypes()) params.add(t.toString());
        if (!params.equals(List.of("I", "I"))) return false;
        int self = method.getImplementation().getRegisterCount() - 3;
        int calls = 0;
        for (var i : instructions(method)) {
            if (i.getOpcode() != Opcode.INVOKE_SUPER && i.getOpcode() != Opcode.INVOKE_SUPER_RANGE) continue;
            if (!(((ReferenceInstruction) i).getReference() instanceof MethodReference call)) continue;
            int receiver = i instanceof FiveRegisterInstruction f ? f.getRegisterC() : ((RegisterRangeInstruction) i).getStartRegister();
            var types = new ArrayList<String>();
            for (var t : call.getParameterTypes()) types.add(t.toString());
            if (Set.of("Landroid/widget/TextView;", "Landroid/widget/EditText;").contains(call.getDefiningClass()) &&
                "onSelectionChanged".equals(call.getName()) && "V".equals(call.getReturnType()) && types.equals(params) &&
                receiver == self) calls++;
        }
        return calls == 1;
    }

    /**
     * text_style: the one method of an EditText subclass that names updateState:TextInputComponent.remeasureForUpdatedText
     * has to be its instance onTextChanged(CharSequence, III)V, and the hook is the same class's
     * onSelectionChanged(II)V that calls Android's own on this. Mirrors TextStyle.kt.
     */
    static List<Method> textStyleField(List<ClassDef> classes) {
        ClassDef field = null;
        Method anchor = null;
        int anchors = 0;
        for (var cls : classes) {
            if (!"Landroid/widget/EditText;".equals(cls.getSuperclass())) continue;
            for (var method : cls.getMethods()) {
                if (!literals(method).contains("updateState:TextInputComponent.remeasureForUpdatedText")) continue;
                anchors++;
                field = cls;
                anchor = method;
            }
        }
        // Family B: no EditText names it, its onTextChanged calls a static helper that does.
        if (anchors == 0) {
            var helpers = new HashSet<String>();
            for (var cls : classes) for (var method : cls.getMethods())
                if (AccessFlags.STATIC.isSet(method.getAccessFlags()) &&
                    literals(method).contains("updateState:TextInputComponent.remeasureForUpdatedText")) helpers.add(hookId(method));
            for (var cls : classes) {
                if (!"Landroid/widget/EditText;".equals(cls.getSuperclass())) continue;
                for (var method : cls.getMethods()) {
                    if (instructions(method).stream().noneMatch(i -> (i.getOpcode() == Opcode.INVOKE_STATIC ||
                        i.getOpcode() == Opcode.INVOKE_STATIC_RANGE) && helpers.contains(ref(i)))) continue;
                    anchors++;
                    field = cls;
                    anchor = method;
                }
            }
        }
        if (anchors != 1 || AccessFlags.STATIC.isSet(anchor.getAccessFlags()) ||
            !hookId(anchor).endsWith(";->onTextChanged(Ljava/lang/CharSequence;III)V")) return List.of();
        var selection = new ArrayList<Method>();
        for (var method : field.getMethods()) if (hasSelectionSuperCall(method)) selection.add(method);
        return selection.size() == 1 ? selection : List.of();
    }

    static final long PINNED_CHAT_LIMIT_CONFIG = 0x82057b00020f23L;

    /**
     * pinned_chats: every method that reads the pinned chat limit's config id, which 586 reads in place. Each one
     * loads the id once, hands that register pair straight to a static (Object, J)I config read and takes its answer
     * with the next instruction. Counted only when every reader looks like that. Mirrors PinnedChats.kt.
     */
    static List<Method> pinLimitReaders(List<ClassDef> classes) {
        var found = new ArrayList<Method>();
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null) continue;
            var code = instructions(method);
            var loads = new ArrayList<Integer>();
            for (int at = 0; at < code.size(); at++)
                if (code.get(at).getOpcode() == Opcode.CONST_WIDE && ((WideLiteralInstruction) code.get(at)).getWideLiteral() == PINNED_CHAT_LIMIT_CONFIG) loads.add(at);
            if (loads.isEmpty()) continue;
            if (loads.size() != 1) return List.of();
            int at = loads.get(0), id = register(code.get(at));
            if (at + 2 >= code.size() || !(code.get(at + 1) instanceof FiveRegisterInstruction read) || read.getOpcode() != Opcode.INVOKE_STATIC ||
                !(((ReferenceInstruction) read).getReference() instanceof MethodReference target) || !"I".equals(target.getReturnType()) ||
                !target.getParameterTypes().stream().map(Object::toString).toList().equals(List.of("Ljava/lang/Object;", "J")) ||
                read.getRegisterCount() != 3 || read.getRegisterD() != id || read.getRegisterE() != id + 1 ||
                code.get(at + 2).getOpcode() != Opcode.MOVE_RESULT) return List.of();
            found.add(method);
        }
        // Family B reads it in static getters that return the answer as it is, and their callers read it in their place.
        var getters = new HashSet<String>();
        for (var method : found) {
            var code = instructions(method);
            int at = 0;
            while (code.get(at).getOpcode() != Opcode.CONST_WIDE || ((WideLiteralInstruction) code.get(at)).getWideLiteral() != PINNED_CHAT_LIMIT_CONFIG) at++;
            if (AccessFlags.STATIC.isSet(method.getAccessFlags()) && "I".equals(method.getReturnType()) && at + 3 < code.size() &&
                code.get(at + 3).getOpcode() == Opcode.RETURN && register(code.get(at + 3)) == register(code.get(at + 2))) getters.add(hookId(method));
        }
        if (found.isEmpty() || getters.isEmpty()) return found;
        var readers = new ArrayList<Method>();
        for (var method : found) if (!getters.contains(hookId(method))) readers.add(method);
        for (var cls : classes) for (var method : cls.getMethods()) {
            if (method.getImplementation() == null) continue;
            var code = instructions(method);
            var calls = new ArrayList<Integer>();
            for (int at = 0; at < code.size(); at++)
                if (code.get(at) instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference ref && getters.contains(ref.toString())) calls.add(at);
            if (calls.isEmpty()) continue;
            if (calls.size() != 1 || calls.get(0) + 1 >= code.size() || code.get(calls.get(0) + 1).getOpcode() != Opcode.MOVE_RESULT) return List.of();
            readers.add(method);
        }
        return readers;
    }

    static final String PIN_MENU_ITEM = "Lcom/facebook/messaging/threadlist/threaditemmenu/plugins/core/pinmenuitem/PinMenuItemImplementation;";
    static final String UNPIN_MENU_ITEM = "Lcom/facebook/messaging/threadlist/threaditemmenu/plugins/core/unpinmenuitem/UnpinMenuItemImplementation;";

    /** Every hook of Pin more chats but the chat list read. Mirrors findPinnedChats in PinnedChats.kt. */
    static Map<String, List<Method>> pinnedChats(List<ClassDef> classes) {
        var readers = pinLimitReaders(classes);
        var asks = readers.stream().filter(m -> params(m).contains(THREAD_KEY)).toList();
        Method ask = asks.size() == 1 ? asks.get(0) : null;
        var hooks = new HashMap<String, List<Method>>();
        hooks.put("pinned_chats", readers.stream().filter(m -> !params(m).contains(THREAD_KEY)).toList());
        hooks.put("pin_ask", ask != null && pinStepKey(ask) >= 0 ? List.of(ask) : List.of());
        hooks.put("pin_drop", List.of());
        hooks.put("pin_full", List.of());
        if (ask != null) {
            var owner = pinClass(classes, ask.getDefiningClass());
            if (owner != null) {
                var drops = new ArrayList<Method>();
                for (var m : owner.getMethods()) if (isPinDrop(m)) drops.add(m);
                if (drops.size() == 1 && pinStepKey(drops.get(0)) >= 0) hooks.put("pin_drop", drops);
            }
            var built = instructions(ask).stream().filter(i -> i.getOpcode() == Opcode.NEW_INSTANCE).findFirst();
            var lambda = built.isEmpty() ? null : pinClass(classes, ((TypeReference) ((ReferenceInstruction) built.get()).getReference()).getType());
            if (lambda != null) {
                var sites = new ArrayList<Method>();
                for (var m : lambda.getMethods()) if (ask.getDefiningClass().equals(pinFullOwner(m))) sites.add(m);
                if (sites.size() == 1) hooks.put("pin_full", sites);
            }
        }
        var rows = new ArrayList<Method>();
        for (var type : List.of(PIN_MENU_ITEM, UNPIN_MENU_ITEM)) {
            var cls = pinClass(classes, type);
            if (cls == null) continue;
            var checks = new ArrayList<Method>();
            for (var m : cls.getMethods()) if (isPinRow(m)) checks.add(m);
            if (checks.size() == 1 && pinRowProved(checks.get(0))) rows.add(checks.get(0));
        }
        hooks.put("pin_rows", rows.size() == 2 ? rows : List.of());
        return hooks;
    }

    static ClassDef pinClass(List<ClassDef> classes, String type) {
        for (var cls : classes) if (cls.getType().equals(type)) return cls;
        return null;
    }

    static int pinWords(List<String> types) {
        int words = 0;
        for (var type : types) words += type.equals("J") || type.equals("D") ? 2 : 1;
        return words;
    }

    /** The ThreadKey's register in the pin or unpin call, or -1 without a scratch local or with a jump to its start. */
    static int pinStepKey(Method m) {
        var impl = m.getImplementation();
        if (impl == null || !AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"V".equals(m.getReturnType())) return -1;
        var types = params(m);
        int index = types.indexOf(THREAD_KEY), words = pinWords(types);
        if (impl.getRegisterCount() <= words || mediaTargets(m).contains(0) || index < 0) return -1;
        return impl.getRegisterCount() - words + pinWords(types.subList(0, index));
    }

    static boolean isPinDrop(Method m) {
        var types = params(m);
        return AccessFlags.STATIC.isSet(m.getAccessFlags()) && "V".equals(m.getReturnType()) && types.size() == 5 && types.get(0).equals(THREAD_KEY) &&
            types.get(1).equals(m.getDefiningClass()) && types.get(3).equals("Ljava/lang/Long;") && types.get(4).equals("Z");
    }

    static boolean isPinRow(Method m) {
        var types = params(m);
        return AccessFlags.STATIC.isSet(m.getAccessFlags()) && "Z".equals(m.getReturnType()) && types.size() == 3 && types.get(0).equals(BUBBLE_SESSION) &&
            types.get(1).equals(THREAD_SUMMARY_TYPE) && pinWords(types.subList(2, 3)) == 1;
    }

    /** A row's check reads the chat key and both pinned flags, and its summary and answers fit a plain call at each return. */
    static boolean pinRowProved(Method m) {
        var impl = m.getImplementation();
        if (impl == null) return false;
        var code = instructions(m);
        var flags = new HashSet<String>();
        var helpers = new HashSet<String>();
        boolean key = false;
        for (var i : code) {
            // 590 hands the key test to one static (ThreadSummary)Z helper before either flag is read; the ones the Pin row
            // asks after the flags don't count. Mirrors pinFields.
            if (flags.isEmpty() && i.getOpcode() == Opcode.INVOKE_STATIC && i instanceof ReferenceInstruction ci && ci.getReference() instanceof MethodReference helper &&
                "Z".equals(helper.getReturnType()) && refParams(helper).equals(List.of(THREAD_SUMMARY_TYPE))) helpers.add(helper.toString());
            if (!(i instanceof ReferenceInstruction ri) || !(ri.getReference() instanceof FieldReference f) || !THREAD_SUMMARY_TYPE.equals(f.getDefiningClass())) continue;
            if (i.getOpcode() == Opcode.IGET_OBJECT && THREAD_KEY.equals(f.getType())) key = true;
            if (i.getOpcode() == Opcode.IGET_BOOLEAN) flags.add(f.toString());
        }
        if (helpers.size() == 1) key = true;
        int summary = impl.getRegisterCount() - 2;
        if (!key || flags.size() < 2 || summary < 0 || summary > 15) return false;
        boolean returned = false;
        for (var i : code) {
            if (writes(i, summary)) return false;
            if (i.getOpcode() != Opcode.RETURN) continue;
            if (register(i) > 15) return false;
            returned = true;
        }
        return returned;
    }

    /** The controller the pin count's answer belongs to, in the lambda the controller's pin builds, or null. */
    static String pinFullOwner(Method m) {
        if (m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"invoke".equals(m.getName()) ||
            !"Ljava/lang/Object;".equals(m.getReturnType()) || !params(m).equals(List.of("Ljava/lang/Object;"))) return null;
        var code = instructions(m);
        String owner = null;
        for (int at = 0; at < code.size(); at++) {
            var here = pinFullOwnerAt(code, at);
            if (here == null) continue;
            if (owner != null) return null;
            owner = here;
        }
        return owner;
    }

    static String pinFullOwnerAt(List<Instruction> code, int at) {
        if (at + 5 >= code.size() || !(code.get(at) instanceof FiveRegisterInstruction ask) || ask.getOpcode() != Opcode.INVOKE_STATIC ||
            !(((ReferenceInstruction) ask).getReference() instanceof MethodReference asked) || !"Z".equals(asked.getReturnType()) ||
            !inboxParams(asked).equals(List.of("Ljava/lang/Object;"))) return null;
        var taken = code.get(at + 1); var controller = code.get(at + 2); var cast = code.get(at + 3); var early = code.get(at + 4);
        // 587 reads the Context and casts it between the controller's cast and the branch.
        int gap = early.getOpcode() == Opcode.IGET_OBJECT && code.get(at + 5).getOpcode() == Opcode.CHECK_CAST && register(code.get(at + 5)) == register(early) ? 2 : 0;
        if (at + 5 + gap >= code.size()) return null;
        var branch = code.get(at + 4 + gap); var first = code.get(at + 5 + gap);
        if (taken.getOpcode() != Opcode.MOVE_RESULT || controller.getOpcode() != Opcode.IGET_OBJECT || cast.getOpcode() != Opcode.CHECK_CAST ||
            branch.getOpcode() != Opcode.IF_EQZ || register(branch) != register(taken) || first.getOpcode() != Opcode.IGET_OBJECT) return null;
        int self = ((TwoRegisterInstruction) first).getRegisterB();
        if (register(first) == self || ((TwoRegisterInstruction) controller).getRegisterB() != self) return null;
        if (gap > 0 && (((TwoRegisterInstruction) early).getRegisterB() != self || register(early) == register(taken))) return null;
        var owner = ((TypeReference) ((ReferenceInstruction) cast).getReference()).getType();
        boolean key = false;
        int end = Math.min(at + 40, code.size() - 1);
        // 590 reads the chat key after the dialog, so the whole window counts. Mirrors pinFullSiteAt.
        for (int i = at + 5 + gap; i < end; i++) {
            var step = code.get(i);
            if (step.getOpcode() == Opcode.CHECK_CAST && THREAD_KEY.equals(((TypeReference) ((ReferenceInstruction) step).getReference()).getType()) &&
                code.get(i - 1).getOpcode() == Opcode.IGET_OBJECT) key = true;
        }
        for (int i = at + 5 + gap; i < end; i++) {
            var step = code.get(i);
            if (!(step instanceof ReferenceInstruction ri) || !(ri.getReference() instanceof MethodReference dialog)) continue;
            if ((step.getOpcode() != Opcode.INVOKE_STATIC && step.getOpcode() != Opcode.INVOKE_STATIC_RANGE) || !owner.equals(dialog.getDefiningClass()) ||
                !"V".equals(dialog.getReturnType()) || !inboxParams(dialog).equals(List.of("Landroid/app/Activity;", "Landroid/content/Context;",
                    "Landroid/content/DialogInterface$OnClickListener;", owner, "I", "I"))) continue;
            // 590 runs a callback with no result after the dialog, then goes to the way out.
            int leave = code.get(i + 1).getOpcode() == Opcode.INVOKE_VIRTUAL && i + 2 < code.size() && TRAY_GOTOS.contains(code.get(i + 2).getOpcode()) ? i + 2 : i + 1;
            if (code.get(leave).getOpcode() != Opcode.IF_EQZ && !TRAY_GOTOS.contains(code.get(leave).getOpcode())) return null;
            int done = mediaTarget(code, leave);
            if (done < 0 || done + 1 >= code.size() || code.get(done).getOpcode() != Opcode.SGET_OBJECT ||
                code.get(done + 1).getOpcode() != Opcode.RETURN_OBJECT || register(code.get(done)) != register(code.get(done + 1))) return null;
            return key ? owner : null;
        }
        return null;
    }

    /** The items read can take a call right after its trace and reads the supplier's own list of rows. */
    static boolean pinListSite(Method items) {
        var code = instructions(items);
        var targets = mediaTargets(items);
        if (code.size() < 2 || targets.contains(0) || targets.contains(1)) return false;
        for (var i : code)
            if (i.getOpcode() == Opcode.IGET_OBJECT && ((ReferenceInstruction) i).getReference() instanceof FieldReference f &&
                INBOX_SUPPLIER.equals(f.getDefiningClass()) && IMMUTABLE_LIST.equals(f.getType())) return true;
        return false;
    }

    /** What the profile menu's builder shows. Mirrors ProfileMenuSite in ProfileMenuItems.kt. */
    record ProfileMenuSite(String rows, String message, int at, int popup) { }

    private static final String PROFILE_MENU_VIEW = "Landroid/view/View;";
    private static final String PROFILE_MENU_CONTEXT = "Landroid/content/Context;";
    private static final String PROFILE_MENU_TILE = "sender_tile";
    private static final int PROFILE_CALL_LOCALS = 5;

    private static List<String> profileMenuTypes(List<? extends CharSequence> types) {
        return types.stream().map(CharSequence::toString).toList();
    }

    private static MethodReference profileMenuCall(Instruction i) {
        return i instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference m ? m : null;
    }

    /** The builder's shape, or null for any other method. Mirrors profileMenuSite in ProfileMenuItems.kt. */
    static ProfileMenuSite profileMenuSite(Method m) {
        if (!"V".equals(m.getReturnType()) || m.getImplementation() == null) return null;
        var types = profileMenuTypes(m.getParameterTypes());
        if (types.size() != 4 || !PROFILE_MENU_VIEW.equals(types.get(0)) || !MIG_SCHEME.equals(types.get(1)) ||
            !IMMUTABLE_LIST.equals(types.get(3))) return null;
        String message = types.get(2);
        var code = instructions(m);
        var asked = new ArrayList<MethodReference>();
        int added = -1;
        for (int k = 0; k < code.size(); k++) {
            var op = code.get(k).getOpcode();
            var call = profileMenuCall(code.get(k));
            if (call == null) continue;
            if (op == Opcode.INVOKE_INTERFACE || op == Opcode.INVOKE_INTERFACE_RANGE) asked.add(call);
            if ((op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE) && "add".equals(call.getName()) &&
                "Landroid/view/MenuItem;".equals(call.getReturnType()) &&
                profileMenuTypes(call.getParameterTypes()).equals(List.of("I", "I", "I", "Ljava/lang/CharSequence;"))) added = k;
        }
        String rows = null;
        for (var call : asked) {
            if ("Ljava/lang/String;".equals(call.getReturnType()) &&
                profileMenuTypes(call.getParameterTypes()).equals(List.of(PROFILE_MENU_CONTEXT, message))) {
                rows = call.getDefiningClass();
                break;
            }
        }
        if (rows == null || added < 0) return null;
        boolean tapped = false;
        for (var call : asked) {
            tapped |= rows.equals(call.getDefiningClass()) && "Z".equals(call.getReturnType()) &&
                profileMenuTypes(call.getParameterTypes()).equals(List.of(PROFILE_MENU_CONTEXT, PROFILE_MENU_VIEW, message));
        }
        if (!tapped) return null;
        int made = -1;
        for (int k = added + 1; k < code.size() && made < 0; k++) if (code.get(k).getOpcode() == Opcode.NEW_INSTANCE) made = k;
        if (made < 0) return null;
        int listener = register(code.get(made)), at = -1;
        for (int k = made + 1; k < code.size() && at < 0; k++) {
            if (code.get(k).getOpcode() == Opcode.IPUT_OBJECT && code.get(k) instanceof TwoRegisterInstruction put &&
                put.getRegisterA() == listener && put.getRegisterB() != listener) at = k;
        }
        if (at < 0 || mediaTargets(m).contains(at)) return null;
        return new ProfileMenuSite(rows, message, at, ((TwoRegisterInstruction) code.get(at)).getRegisterB());
    }

    /** Whether a row's tap places a video call, or null when that can't be read. Mirrors profileCallVideo in ProfileMenuItems.kt. */
    static Boolean profileCallVideo(Method m) {
        var code = instructions(m);
        int placed = -1;
        for (int k = 0; k < code.size(); k++) {
            var op = code.get(k).getOpcode();
            var call = profileMenuCall(code.get(k));
            if (call == null || !"V".equals(call.getReturnType())) continue;
            if (op != Opcode.INVOKE_STATIC_RANGE && !(op == Opcode.INVOKE_DIRECT_RANGE && "<init>".equals(call.getName()))) continue;
            var types = profileMenuTypes(call.getParameterTypes());
            if (types.isEmpty() || !PROFILE_MENU_CONTEXT.equals(types.get(0)) || !"Z".equals(types.get(types.size() - 1))) continue;
            if (placed >= 0) return null;
            placed = k;
        }
        if (placed < 0) return null;
        var range = (RegisterRangeInstruction) code.get(placed);
        int wanted = range.getStartRegister() + range.getRegisterCount() - 1;
        for (int k = placed - 1; k >= 0; k--) {
            var step = code.get(k);
            var op = step.getOpcode();
            int written = register(step);
            if (op == Opcode.MOVE || op == Opcode.MOVE_FROM16 || op == Opcode.MOVE_16) {
                if (written == wanted) wanted = ((TwoRegisterInstruction) step).getRegisterB();
            } else if (op == Opcode.CONST_4 || op == Opcode.CONST_16 || op == Opcode.CONST) {
                if (written == wanted) return ((NarrowLiteralInstruction) step).getNarrowLiteral() != 0;
            } else if (op == Opcode.MOVE_RESULT) {
                if (written == wanted) return true;
            } else {
                if (op.setsRegister() && written == wanted) return null;
                if (op.setsWideRegister() && written >= 0 && written + 1 == wanted) return null;
            }
        }
        return null;
    }

    private static boolean isProfileCallRow(Method m) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"Z".equals(m.getReturnType()) || m.getImplementation() == null) return false;
        var types = profileMenuTypes(m.getParameterTypes());
        if (types.size() != 3 || !PROFILE_MENU_CONTEXT.equals(types.get(0)) || !PROFILE_MENU_VIEW.equals(types.get(1)) ||
            !types.get(2).startsWith("L")) return false;
        return m.getImplementation().getRegisterCount() - types.size() - 1 >= PROFILE_CALL_LOCALS && profileCallVideo(m) != null;
    }

    /** profile_menu_items: the menu's builder, only while exactly one method has its shape. Mirrors findProfileMenuItems. */
    static List<Method> profileMenuItems(List<ClassDef> classes) {
        var builders = new ArrayList<Method>();
        for (var cls : classes) for (var m : cls.getMethods()) if (profileMenuSite(m) != null) builders.add(m);
        return builders.size() == 1 ? builders : List.of();
    }

    /** profile_menu_call: the taps of the menu's audio and video rows, in that order. Mirrors findProfileMenuCalls. */
    static List<Method> profileMenuCalls(List<ClassDef> classes, List<Method> builders, Map<String, Map<Integer, String>> tables) {
        if (builders.size() != 1) return List.of();
        var site = profileMenuSite(builders.get(0));
        if (site == null) return List.of();
        var audio = new ArrayList<Method>();
        var video = new ArrayList<Method>();
        for (var cls : classes) {
            if (!cls.getInterfaces().contains(site.rows())) continue;
            for (var m : cls.getMethods()) {
                if (!isProfileCallRow(m) || !site.message().equals(m.getParameterTypes().get(2).toString())) continue;
                var code = instructions(m);
                var named = new HashSet<String>(tableStrings(code, tables));
                for (var i : code) if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference s) named.add(s.getString());
                if (named.contains(PROFILE_MENU_TILE)) (profileCallVideo(m) ? video : audio).add(m);
            }
        }
        return audio.size() == 1 && video.size() == 1 ? List.of(audio.get(0), video.get(0)) : List.of();
    }

    static final String CONTACT_ROWS_NAME = "getContactMenuItem";
    static final String CONTACT_TAP_NAME = "onContactMenuItemSelected";
    static final String CONTACT_HIDE_ROW = "messaging.graph.contactinfomenu.hidecontactmenuitem.HideContactMenuItemImplementation";
    static final String CONTACT_BLOCK_ROW = "messaging.graph.contactinfomenu.blockcontactmenuitem.BlockContactMenuItemImplementation";
    static final String CONTACT_DELETE_MISSING = "Unable to fetch contact for deletion.";
    static final String CONTACT_DELETE_PARAMS = "Lcom/facebook/contacts/server/DeleteContactParams;";
    static final String CONTACT_SINGLE_SET = "Lcom/google/common/collect/SingletonImmutableSet;";
    static final String CONTACT_FUNCTION = "Lcom/google/common/base/Function;";
    static final String CONTACT_FUTURE = "Lcom/google/common/util/concurrent/ListenableFuture;";
    static final String CONTACT_OBJECT = "Ljava/lang/Object;";
    static final Set<Opcode> CONTACT_SWITCHES = EnumSet.of(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH);
    static final Set<Opcode> CONTACT_EXITS = EnumSet.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_OBJECT, Opcode.RETURN_WIDE, Opcode.THROW,
        Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH);

    static boolean contactLoads(Method m, String value) {
        for (var i : instructions(m)) if (value.equals(menuString(i))) return true;
        return false;
    }

    static boolean contactRows(Method m) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"Ljava/util/ArrayList;".equals(m.getReturnType()) || !m.getParameterTypes().isEmpty()) return false;
        return contactLoads(m, CONTACT_ROWS_NAME) && (contactLoads(m, CONTACT_HIDE_ROW) || contactLoads(m, CONTACT_BLOCK_ROW));
    }

    static boolean contactTap(Method m) {
        return !AccessFlags.STATIC.isSet(m.getAccessFlags()) && "V".equals(m.getReturnType()) && params(m).equals(List.of("I")) && contactLoads(m, CONTACT_TAP_NAME);
    }

    static int[] contactAddresses(List<Instruction> code) {
        var addresses = new int[code.size() + 1];
        for (int k = 0; k < code.size(); k++) addresses[k + 1] = addresses[k] + code.get(k).getCodeUnits();
        return addresses;
    }

    /** ControlHooks.kt's jumpTargets: indexes a branch, a switch case or a catch handler lands on. */
    static Set<Integer> contactJumpTargets(Method m) {
        var code = instructions(m);
        var addresses = contactAddresses(code);
        var indexAt = new HashMap<Integer, Integer>();
        for (int k = 0; k < code.size(); k++) indexAt.put(addresses[k], k);
        var targets = new HashSet<Integer>();
        for (int k = 0; k < code.size(); k++) {
            if (!(code.get(k) instanceof OffsetInstruction o)) continue;
            int landing = addresses[k] + o.getCodeOffset();
            if (CONTACT_SWITCHES.contains(code.get(k).getOpcode())) {
                var at = indexAt.get(landing);
                if (at != null && code.get(at) instanceof SwitchPayload payload)
                    for (var e : payload.getSwitchElements()) { var t = indexAt.get(addresses[k] + e.getOffset()); if (t != null) targets.add(t); }
            } else if (indexAt.get(landing) != null) targets.add(indexAt.get(landing));
        }
        for (var block : m.getImplementation().getTryBlocks())
            for (var handler : block.getExceptionHandlers()) { var t = indexAt.get(handler.getHandlerCodeAddress()); if (t != null) targets.add(t); }
        return targets;
    }

    /** RemoveContact.kt's contactRowsSite: one return-object nothing jumps onto or covers, and p0 never written. */
    static boolean contactRowsSite(Method m) {
        if (!contactRows(m) || m.getImplementation() == null) return false;
        var code = instructions(m);
        int at = -1;
        for (int k = 0; k < code.size(); k++) if (code.get(k).getOpcode() == Opcode.RETURN_OBJECT) {
            if (at >= 0) return false;
            at = k;
        }
        if (at < 0) return false;
        int list = register(code.get(at)), self = m.getImplementation().getRegisterCount() - 1;
        if (self > 15 || list > 15 || list == self) return false;
        for (var i : code) if (writes(i, self)) return false;
        if (contactJumpTargets(m).contains(at)) return false;
        int address = contactAddresses(code)[at];
        for (var block : m.getImplementation().getTryBlocks())
            if (address >= block.getStartCodeAddress() && address < block.getStartCodeAddress() + block.getCodeUnitCount()) return false;
        return true;
    }

    /** RemoveContact.kt's contactTapFirst: a local, nothing jumping onto the start, and no merged dispatch. */
    static boolean contactTapSite(Method m) {
        if (!contactTap(m) || m.getImplementation() == null) return false;
        if (m.getImplementation().getRegisterCount() - 2 < 1 || contactJumpTargets(m).contains(0)) return false;
        var code = instructions(m);
        for (int k = 0; k < code.size(); k++) {
            if (!CONTACT_SWITCHES.contains(code.get(k).getOpcode())) continue;
            int on = register(code.get(k));
            for (int j = 0; j < k; j++) {
                var f = menuField(code.get(j));
                if (code.get(j).getOpcode() == Opcode.IGET && f != null && f.getDefiningClass().equals(m.getDefiningClass()) && writes(code.get(j), on)) return false;
            }
        }
        return true;
    }

    static int contactWriter(List<Instruction> code, int at, int register) {
        for (int k = at - 1; k >= 0; k--) if (writes(code.get(k), register)) return k;
        return -1;
    }

    /** contactWriter followed back through plain register copies to the instruction that made the value, or -1. */
    static int contactMaker(List<Instruction> code, int at, int register) {
        int made = contactWriter(code, at, register);
        while (made >= 0 && Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16).contains(code.get(made).getOpcode()))
            made = contactWriter(code, made, ((TwoRegisterInstruction) code.get(made)).getRegisterB());
        return made;
    }

    static Integer contactLiteral(Instruction i) {
        var op = i.getOpcode();
        return op == Opcode.CONST_4 || op == Opcode.CONST_16 || op == Opcode.CONST ? ((NarrowLiteralInstruction) i).getNarrowLiteral() : null;
    }

    static String contactType(Instruction i) {
        return i instanceof ReferenceInstruction ri && ri.getReference() instanceof TypeReference t ? t.getType() : null;
    }

    /** RemoveContact.kt's deletesContactIn: the case's block makes DeleteContactParams before anything leaves it. */
    static boolean contactDeletes(Method callback, int which) {
        var code = instructions(callback);
        var addresses = contactAddresses(code);
        var indexAt = new HashMap<Integer, Integer>();
        for (int k = 0; k < code.size(); k++) indexAt.put(addresses[k], k);
        int sw = -1;
        for (int k = 0; k < code.size() && sw < 0; k++) if (CONTACT_SWITCHES.contains(code.get(k).getOpcode())) sw = k;
        if (sw < 0) return false;
        int read = contactWriter(code, sw, register(code.get(sw)));
        if (read < 0 || code.get(read).getOpcode() != Opcode.IGET || !callback.getDefiningClass().equals(menuField(code.get(read)).getDefiningClass())) return false;
        var payloadAt = indexAt.get(addresses[sw] + ((OffsetInstruction) code.get(sw)).getCodeOffset());
        if (payloadAt == null || !(code.get(payloadAt) instanceof SwitchPayload payload)) return false;
        int start = sw + 1;
        for (var e : payload.getSwitchElements()) if (e.getKey() == which) {
            var t = indexAt.get(addresses[sw] + e.getOffset());
            if (t == null) return false;
            start = t;
        }
        for (int k = start; k < code.size(); k++) {
            if (code.get(k).getOpcode() == Opcode.NEW_INSTANCE && CONTACT_DELETE_PARAMS.equals(contactType(code.get(k)))) return true;
            if (CONTACT_EXITS.contains(code.get(k).getOpcode())) return false;
        }
        return false;
    }

    static boolean contactOpenStaticField(Map<String, ClassDef> byType, FieldReference field, boolean isStatic) {
        if (!menuOpenClass(byType, field.getDefiningClass())) return false;
        for (var f : byType.get(field.getDefiningClass()).getFields())
            if (f.getName().equals(field.getName()) && f.getType().equals(field.getType()) && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) &&
                AccessFlags.STATIC.isSet(f.getAccessFlags()) == isStatic) return true;
        return false;
    }

    /**
     * RemoveContact.kt's removalStart plus its access checks: the one branch-free method that makes the delete callback
     * with its case and four kept values, read by which instruction last wrote each register. Its case and whether every
     * piece the extension's stub names is public (1) or not (0), or null.
     */
    static int[] contactRemovalStart(Method m, String callbackType, String callbackInit, Map<String, ClassDef> byType) {
        if (m.getImplementation() == null || !m.getImplementation().getTryBlocks().isEmpty()) return null;
        var code = instructions(m);
        for (var i : code) if (i instanceof OffsetInstruction) return null;
        int made = -1;
        for (int k = 0; k < code.size(); k++) if (code.get(k).getOpcode() == Opcode.INVOKE_DIRECT_RANGE && callbackInit.equals(ref(code.get(k)))) {
            if (made >= 0) return null;
            made = k;
        }
        if (made < 0) return null;
        var args = callArgs(code.get(made));
        if (args.size() != 6) return null;
        int callbackMade = contactWriter(code, made, args.get(0));
        if (callbackMade < 0 || code.get(callbackMade).getOpcode() != Opcode.NEW_INSTANCE || !callbackType.equals(contactType(code.get(callbackMade)))) return null;
        int caseAt = contactWriter(code, made, args.get(1));
        Integer which = caseAt < 0 ? null : contactLiteral(code.get(caseAt));
        if (which == null) return null;

        String helper = null;
        int helperWrite = -1, settableAt = -1;
        var roles = new HashSet<String>();
        for (int s = 2; s < 6; s++) {
            int at = contactMaker(code, made, args.get(s));
            if (at < 0) return null;
            var wrote = code.get(at);
            var f = menuField(wrote);
            String role;
            if (wrote.getOpcode() == Opcode.IGET_OBJECT && f != null && "Landroid/content/Context;".equals(f.getType())) role = "context";
            else if (wrote.getOpcode() == Opcode.IGET_OBJECT && f != null && MENU_SESSION.equals(f.getType())) role = "session";
            else if (wrote.getOpcode() == Opcode.CHECK_CAST) { role = "helper"; helper = contactType(wrote); helperWrite = at; }
            else if (wrote.getOpcode() == Opcode.MOVE_RESULT_OBJECT && at > 0 && code.get(at - 1).getOpcode() == Opcode.INVOKE_STATIC && menuCall(code.get(at - 1)) != null &&
                "Lcom/google/common/util/concurrent/SettableFuture;".equals(menuCall(code.get(at - 1)).getReturnType()) && menuCall(code.get(at - 1)).getParameterTypes().isEmpty()) {
                role = "settable";
                settableAt = at - 1;
            } else return null;
            roles.add(role);
        }
        if (roles.size() != 4 || helper == null || settableAt < 0) return null;

        int keyCall = -1;
        for (int k = 0; k < code.size(); k++) {
            var c = menuCall(code.get(k));
            if (code.get(k).getOpcode() == Opcode.INVOKE_STATIC && c != null && "Lcom/facebook/user/model/UserKey;".equals(c.getReturnType()) && refParams(c).equals(List.of("Ljava/lang/String;"))) {
                if (keyCall >= 0) return null;
                keyCall = k;
            }
        }
        if (keyCall < 0 || keyCall + 1 >= code.size() || code.get(keyCall + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return null;
        int setInit = -1;
        for (int k = 0; k < code.size(); k++) if (code.get(k).getOpcode() == Opcode.INVOKE_DIRECT &&
            (CONTACT_SINGLE_SET + "-><init>(" + CONTACT_OBJECT + ")V").equals(ref(code.get(k)))) {
            if (setInit >= 0) return null;
            setInit = k;
        }
        if (setInit < 0) return null;
        var setArgs = callArgs(code.get(setInit));
        if (setArgs.size() != 2 || contactWriter(code, setInit, setArgs.get(1)) != keyCall + 1) return null;
        int setMade = contactWriter(code, setInit, setArgs.get(0));
        if (setMade < 0 || !CONTACT_SINGLE_SET.equals(contactType(code.get(setMade)))) return null;

        int fetchAt = -1;
        for (int k = 0; k < code.size(); k++) {
            var c = menuCall(code.get(k));
            if (code.get(k).getOpcode() != Opcode.INVOKE_STATIC || c == null) continue;
            var p = refParams(c);
            if (p.size() == 5 && "Lcom/facebook/common/callercontext/CallerContext;".equals(p.get(0)) && "Lcom/google/common/collect/ImmutableSet;".equals(p.get(3)) && "Z".equals(p.get(4))) {
                if (fetchAt >= 0) return null;
                fetchAt = k;
            }
        }
        if (fetchAt < 0) return null;
        var fetch = menuCall(code.get(fetchAt));
        var fetchArgs = callArgs(code.get(fetchAt));
        int callerAt = contactWriter(code, fetchAt, fetchArgs.get(0)), fetcherAt = contactWriter(code, fetchAt, fetchArgs.get(1));
        int modeAt = contactWriter(code, fetchAt, fetchArgs.get(2)), flagAt = contactWriter(code, fetchAt, fetchArgs.get(4));
        if (callerAt < 0 || fetcherAt < 0 || modeAt < 0 || flagAt < 0 || contactLiteral(code.get(flagAt)) == null) return null;
        var callerField = menuField(code.get(callerAt));
        var fetcherField = menuField(code.get(fetcherAt));
        var modeField = menuField(code.get(modeAt));
        if (code.get(callerAt).getOpcode() != Opcode.SGET_OBJECT || callerField == null || !"Lcom/facebook/common/callercontext/CallerContext;".equals(callerField.getType())) return null;
        if (code.get(fetcherAt).getOpcode() != Opcode.IGET_OBJECT || fetcherField == null || !helper.equals(fetcherField.getDefiningClass()) ||
            !refParams(fetch).get(1).equals(fetcherField.getType()) || contactWriter(code, fetcherAt, ((TwoRegisterInstruction) code.get(fetcherAt)).getRegisterB()) != helperWrite) return null;
        if (code.get(modeAt).getOpcode() != Opcode.SGET_OBJECT || modeField == null || !refParams(fetch).get(2).equals(modeField.getType())) return null;
        if (contactWriter(code, fetchAt, fetchArgs.get(3)) != setMade) return null;
        if (fetchAt + 1 >= code.size() || code.get(fetchAt + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return null;

        int transformAt = -1;
        for (int k = 0; k < code.size(); k++) {
            var c = menuCall(code.get(k));
            if (code.get(k).getOpcode() == Opcode.INVOKE_DIRECT && c != null && c.getName().equals("<init>") && refParams(c).equals(List.of(CONTACT_FUNCTION, CONTACT_FUTURE))) {
                if (transformAt >= 0) return null;
                transformAt = k;
            }
        }
        if (transformAt < 0) return null;
        var transformArgs = callArgs(code.get(transformAt));
        var transform = menuCall(code.get(transformAt)).getDefiningClass();
        int transformMade = contactWriter(code, transformAt, transformArgs.get(0)), functionAt = contactWriter(code, transformAt, transformArgs.get(1));
        if (transformMade < 0 || functionAt < 0 || contactWriter(code, transformAt, transformArgs.get(2)) != fetchAt + 1 ||
            code.get(transformMade).getOpcode() != Opcode.NEW_INSTANCE || !transform.equals(contactType(code.get(transformMade))) ||
            code.get(functionAt).getOpcode() != Opcode.SGET_OBJECT) return null;

        int registerAt = -1;
        for (int k = 0; k < code.size(); k++) {
            var c = menuCall(code.get(k));
            if (code.get(k).getOpcode() != Opcode.INVOKE_STATIC || c == null || callArgs(code.get(k)).size() != 3 || !"V".equals(c.getReturnType())) continue;
            var p = refParams(c);
            if (p.subList(1, p.size()).equals(List.of(CONTACT_FUTURE, "Ljava/util/concurrent/Executor;")) && contactWriter(code, k, callArgs(code.get(k)).get(0)) == callbackMade) {
                if (registerAt >= 0) return null;
                registerAt = k;
            }
        }
        if (registerAt < 0 || registerAt < made) return null;
        var registerArgs = callArgs(code.get(registerAt));
        if (contactWriter(code, registerAt, registerArgs.get(0)) != callbackMade || contactWriter(code, registerAt, registerArgs.get(1)) != transformMade) return null;
        int executorAt = contactWriter(code, registerAt, registerArgs.get(2));
        if (executorAt < 0) return null;
        var executorField = menuField(code.get(executorAt));
        if (code.get(executorAt).getOpcode() != Opcode.IGET_OBJECT || executorField == null || !helper.equals(executorField.getDefiningClass()) ||
            !Set.of("Ljava/util/concurrent/Executor;", "Ljava/util/concurrent/ExecutorService;").contains(executorField.getType()) ||
            contactWriter(code, executorAt, ((TwoRegisterInstruction) code.get(executorAt)).getRegisterB()) != helperWrite) return null;

        // Everything the stub names, reachable from the extension. Checked after the start is known to be the only one.
        boolean open = menuOpenConstructor(byType, helper, List.of()) && menuOpenConstructor(byType, transform, List.of(CONTACT_FUNCTION, CONTACT_FUTURE)) &&
            menuOpenConstructor(byType, CONTACT_SINGLE_SET, List.of(CONTACT_OBJECT));
        for (var at : List.of(settableAt, keyCall, fetchAt, registerAt)) open &= menuOpenMethod(byType, menuCall(code.get(at)), true);
        open &= contactOpenStaticField(byType, fetcherField, false) && contactOpenStaticField(byType, executorField, false) &&
            contactOpenStaticField(byType, modeField, true) && contactOpenStaticField(byType, callerField, true) &&
            contactOpenStaticField(byType, menuField(code.get(functionAt)), true);
        return new int[] {which, open ? 1 : 0};
    }

    /**
     * remove_contact: each contact menu socket's rows and tap methods, taken only when every socket reads as one and
     * Messenger's removal start resolves with every piece the extension's stub names public. Mirrors RemoveContact.kt.
     */
    static List<Method> removeContact(List<ClassDef> classes) {
        var byType = new HashMap<String, ClassDef>();
        for (var c : classes) byType.put(c.getType(), c);
        var sites = new ArrayList<Method>();
        for (var cls : classes) {
            boolean socket = false;
            for (var m : cls.getMethods()) socket |= contactRows(m);
            if (!socket) continue;
            if (cls.getInterfaces().size() != 1) return List.of();
            Method rows = null, tap = null;
            int rowsCount = 0, tapCount = 0;
            for (var m : cls.getMethods()) {
                if (contactRows(m)) { rows = m; rowsCount++; }
                if (contactTap(m)) { tap = m; tapCount++; }
            }
            if (rowsCount != 1 || tapCount != 1) return List.of();
            for (var type : List.of("Lcom/facebook/user/model/User;", "Landroid/content/Context;", MENU_SESSION)) {
                int held = 0;
                for (var f : cls.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && type.equals(f.getType())) held++;
                if (held != 1) return List.of();
            }
            if (!contactRowsSite(rows) || !contactTapSite(tap)) return List.of();
            sites.add(rows);
            sites.add(tap);
        }
        if (sites.isEmpty()) return List.of();

        Method callback = null;
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (!m.getName().equals("onSuccess") || !params(m).equals(List.of(CONTACT_OBJECT)) || !contactLoads(m, CONTACT_DELETE_MISSING)) continue;
            if (callback != null) return List.of();
            callback = m;
        }
        if (callback == null) return List.of();
        var callbackType = callback.getDefiningClass();
        var callbackInit = callbackType + "-><init>(I" + CONTACT_OBJECT.repeat(4) + ")V";
        if (!menuOpenConstructor(byType, callbackType, List.of("I", CONTACT_OBJECT, CONTACT_OBJECT, CONTACT_OBJECT, CONTACT_OBJECT))) return List.of();
        int[] start = null;
        for (var cls : classes) for (var m : cls.getMethods()) {
            var found = contactRemovalStart(m, callbackType, callbackInit, byType);
            if (found == null || !contactDeletes(callback, found[0])) continue;
            if (start != null) return List.of();
            start = found;
        }
        return start != null && start[1] == 1 ? sites : List.of();
    }

    // unsend_more: Unsend several messages. Mirrors UnsendMore.kt.
    static final String UM_DIALOG = "Lcom/facebook/messaging/deletemessage/ui/UnsendMessageDialogFragment;";
    static final String UM_CONFIRM = "Lcom/facebook/messaging/dialog/ConfirmActionDialogFragment;";
    static final String UM_PARAMS = "Lcom/facebook/messaging/dialog/ConfirmActionParams;";
    static final String UM_FAILURE = "UnsendMessageUIController::unsendMessage::onFailure";
    static final String UM_CUTOVER = "isCutoverThread";
    static final String UM_MESSAGE = "Lcom/facebook/messaging/model/messages/Message;";
    static final String UM_ALLOWED = "can_unsend";
    static final String UM_SERVER_ID = "mid.";
    static final String UM_STRING = "Ljava/lang/String;";
    static final String UM_BUNDLE = "Landroid/os/Bundle;";
    static final String UM_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;";
    static final String UM_THREAD_SUMMARY = "Lcom/facebook/messaging/model/threads/ThreadSummary;";
    static final String UM_PARTICIPANT = "Lcom/facebook/messaging/model/messages/ParticipantInfo;";
    static final String UM_USER_KEY = "Lcom/facebook/user/model/UserKey;";
    static final String UM_GET_BOOLEAN = "Landroid/os/BaseBundle;->getBoolean(Ljava/lang/String;Z)Z";
    /** The params' constructor: two button kinds of any type, five strings and the flag. The middle label is the fifth. */
    static final List<String> UM_TAKES = Arrays.asList(null, null, UM_STRING, UM_STRING, UM_STRING, UM_STRING, UM_STRING, "Z");
    static final int UM_MIDDLE_LABEL = 5;
    /** The most a sender id helper holds: a null check, the two reads, the return and its null return. */
    static final int UM_ID_HELPER_SIZE = 6;

    static FieldReference umField(Instruction i) {
        return i instanceof ReferenceInstruction r && r.getReference() instanceof FieldReference f ? f : null;
    }

    static MethodReference umCall(Instruction i) {
        return i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference m ? m : null;
    }

    static String umString(Instruction i) {
        return i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s ? s.getString() : null;
    }

    static List<String> umParams(MethodReference m) {
        var out = new ArrayList<String>();
        for (var t : m.getParameterTypes()) out.add(t.toString());
        return out;
    }

    static List<Integer> umArgs(Instruction i) {
        var out = new ArrayList<Integer>();
        if (i instanceof FiveRegisterInstruction f) {
            int[] all = {f.getRegisterC(), f.getRegisterD(), f.getRegisterE(), f.getRegisterF(), f.getRegisterG()};
            for (int k = 0; k < f.getRegisterCount(); k++) out.add(all[k]);
        } else if (i instanceof RegisterRangeInstruction r) {
            for (int k = 0; k < r.getRegisterCount(); k++) out.add(r.getStartRegister() + k);
        }
        return out;
    }

    /** The last instruction before at that writes the register, or -1. */
    static int umWriter(List<Instruction> code, int at, int register) {
        for (int k = at - 1; k >= 0; k--) if (writes(code.get(k), register)) return k;
        return -1;
    }

    static Integer umLiteral(Instruction i) {
        var op = i.getOpcode();
        return (op == Opcode.CONST_4 || op == Opcode.CONST_16 || op == Opcode.CONST) ? ((NarrowLiteralInstruction) i).getNarrowLiteral() : null;
    }

    static int umLocals(Method m) {
        int words = AccessFlags.STATIC.isSet(m.getAccessFlags()) ? 0 : 1;
        for (var p : m.getParameterTypes()) words += "J".contentEquals(p) || "D".contentEquals(p) ? 2 : 1;
        return (m.getImplementation() == null ? 0 : m.getImplementation().getRegisterCount()) - words;
    }

    static boolean umInstance(Method m) {
        return !AccessFlags.STATIC.isSet(m.getAccessFlags()) && !AccessFlags.ABSTRACT.isSet(m.getAccessFlags()) && m.getImplementation() != null;
    }

    static boolean umTakes(List<String> types) {
        if (types.size() != UM_TAKES.size()) return false;
        for (int k = 0; k < types.size(); k++) if (UM_TAKES.get(k) != null && !UM_TAKES.get(k).equals(types.get(k))) return false;
        return true;
    }

    /** The dialog's onCreate: one range call makes the params, its sixth register is below v256 and nothing jumps onto it. */
    static boolean umLabelSite(Method m) {
        if (!UM_DIALOG.equals(m.getDefiningClass()) || !"onCreate".equals(m.getName()) || !params(m).equals(List.of(UM_BUNDLE)) ||
            !"V".equals(m.getReturnType()) || !umInstance(m)) return false;
        var code = instructions(m);
        int at = -1, calls = 0;
        for (int k = 0; k < code.size(); k++) {
            var c = umCall(code.get(k));
            if (c != null && UM_PARAMS.equals(c.getDefiningClass()) && "<init>".equals(c.getName())) { at = k; calls++; }
        }
        if (calls != 1) return false;
        var call = code.get(at);
        if (call.getOpcode() != Opcode.INVOKE_DIRECT_RANGE || !umTakes(umParams(umCall(call)))) return false;
        int label = umArgs(call).get(UM_MIDDLE_LABEL);
        return label <= 255 && !mediaTargets(m, true).contains(at);
    }

    /**
     * Mirrors isUnsendPick in UnsendMore.kt: the confirm dialog's own handler does nothing on 591's arm64 builds, and
     * asks which of its subclasses it is first on the armeabi-v7a ones.
     */
    static boolean umPick(Method m) {
        var body = instructions(m);
        return UM_CONFIRM.equals(m.getDefiningClass()) && !"<init>".equals(m.getName()) && "V".equals(m.getReturnType()) &&
            m.getParameterTypes().isEmpty() && umInstance(m) && !body.isEmpty() &&
            (body.size() == 1 && body.get(0).getOpcode() == Opcode.RETURN_VOID ||
                body.get(0).getOpcode() == Opcode.INSTANCE_OF && ((TwoRegisterInstruction) body.get(0)).getRegisterB() == parameterRegister(m, 0) &&
                umLocals(m) >= 1 && body.stream().noneMatch(i -> UM_DIALOG.equals(ref(i))));
    }

    static boolean umSuccess(Method m) {
        return "onSuccess".equals(m.getName()) && "V".equals(m.getReturnType()) && m.getParameterTypes().isEmpty() && umInstance(m) && umLocals(m) >= 2;
    }

    static boolean umFailure(Method m) {
        return "V".equals(m.getReturnType()) && params(m).equals(List.of(UM_STRING, "Z")) && umInstance(m) && umLocals(m) >= 2 &&
            stringsOf(m).contains(UM_FAILURE);
    }

    /** Messenger's own unsend: a range call of an instance (Context, account, Message, Z, Z)V. */
    static boolean umUnsendCall(Instruction i) {
        var c = umCall(i);
        return i.getOpcode() == Opcode.INVOKE_VIRTUAL_RANGE && c != null && "V".equals(c.getReturnType()) &&
            umParams(c).equals(List.of("Landroid/content/Context;", UM_SESSION, UM_MESSAGE, "Z", "Z"));
    }

    /**
     * The listener type and case a button call's listener register holds, as unsendListenerCase in UnsendMore.kt: made in
     * place by new-instance and its (Object, I) constructor, or by the listener's own static (Object, I) factory.
     */
    static Map.Entry<String, Integer> umListenerCase(List<Instruction> code, int button, int listener, Map<String, ClassDef> byType) {
        int madeAt = umWriter(code, button, listener);
        if (madeAt < 0) return null;
        var made = code.get(madeAt);
        if (made.getOpcode() == Opcode.NEW_INSTANCE) {
            String type = typeOf(made);
            if (type == null) return null;
            int init = -1, inits = 0;
            for (int k = madeAt + 1; k < button; k++) {
                var c = umCall(code.get(k));
                if (code.get(k).getOpcode() == Opcode.INVOKE_DIRECT && c != null && (type + "-><init>(Ljava/lang/Object;I)V").equals(c.toString()) &&
                    umArgs(code.get(k)).get(0) == listener) { init = k; inits++; }
            }
            if (inits != 1) return null;
            int caseAt = umWriter(code, init, umArgs(code.get(init)).get(2));
            Integer which = caseAt < 0 ? null : umLiteral(code.get(caseAt));
            return which == null ? null : Map.entry(type, which);
        }
        if (made.getOpcode() != Opcode.MOVE_RESULT_OBJECT || madeAt == 0) return null;
        var factoryCall = code.get(madeAt - 1);
        var call = umCall(factoryCall);
        if (factoryCall.getOpcode() != Opcode.INVOKE_STATIC || call == null || !call.getDefiningClass().equals(call.getReturnType()) ||
            !umParams(call).equals(List.of("Ljava/lang/Object;", "I"))) return null;
        var owner = byType.get(call.getDefiningClass());
        if (owner == null) return null;
        Method factory = null;
        int factories = 0;
        for (var m : owner.getMethods()) if (hookId(m).equals(call.toString())) { factory = m; factories++; }
        if (factories != 1 || !umListenerFactory(factory)) return null;
        int caseAt = umWriter(code, madeAt - 1, umArgs(factoryCall).get(1));
        Integer which = caseAt < 0 ? null : umLiteral(code.get(caseAt));
        return which == null ? null : Map.entry(call.getDefiningClass(), which);
    }

    /** A static (Object, I) factory whose whole body makes its own class with both arguments and returns it. */
    static boolean umListenerFactory(Method m) {
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null) return false;
        var code = instructions(m);
        String type = m.getDefiningClass();
        if (code.size() != 3 || code.get(0).getOpcode() != Opcode.NEW_INSTANCE || !type.equals(typeOf(code.get(0)))) return false;
        int made = register(code.get(0));
        int first = parameterRegister(m, 0);
        var init = umCall(code.get(1));
        return code.get(1).getOpcode() == Opcode.INVOKE_DIRECT && init != null && (type + "-><init>(Ljava/lang/Object;I)V").equals(init.toString()) &&
            umArgs(code.get(1)).equals(List.of(made, first, first + 1)) &&
            code.get(2).getOpcode() == Opcode.RETURN_OBJECT && register(code.get(2)) == made;
    }

    /** The confirm dialog ()V method the listener's onClick calls for the case, as unsendCaseCall in UnsendMore.kt. */
    static String umCaseCall(Method m, int key) {
        var code = instructions(m);
        var addresses = new int[code.size() + 1];
        for (int k = 0; k < code.size(); k++) addresses[k + 1] = addresses[k] + code.get(k).getCodeUnits();
        var indexAt = new HashMap<Integer, Integer>();
        for (int k = 0; k < code.size(); k++) indexAt.put(addresses[k], k);
        int sw = -1, switches = 0;
        for (int k = 0; k < code.size(); k++)
            if (code.get(k).getOpcode() == Opcode.PACKED_SWITCH || code.get(k).getOpcode() == Opcode.SPARSE_SWITCH) { sw = k; switches++; }
        if (switches != 1) return null;
        int readAt = umWriter(code, sw, register(code.get(sw)));
        if (readAt < 0) return null;
        var read = code.get(readAt);
        var readField = umField(read);
        if (read.getOpcode() != Opcode.IGET || readField == null || !m.getDefiningClass().equals(readField.getDefiningClass())) return null;
        Integer payloadAt = indexAt.get(addresses[sw] + ((OffsetInstruction) code.get(sw)).getCodeOffset());
        if (payloadAt == null || !(code.get(payloadAt) instanceof SwitchPayload payload)) return null;
        Integer start = null;
        for (var e : payload.getSwitchElements()) if (e.getKey() == key) { start = indexAt.get(addresses[sw] + e.getOffset()); break; }
        if (start == null) return null;
        for (int k = start; k < Math.min(code.size(), start + 4); k++) {
            if (code.get(k).getOpcode() == Opcode.CHECK_CAST && UM_CONFIRM.equals(typeOf(code.get(k)))) {
                if (k + 1 >= code.size() || code.get(k + 1).getOpcode() != Opcode.INVOKE_VIRTUAL) return null;
                var call = umCall(code.get(k + 1));
                if (call == null || !UM_CONFIRM.equals(call.getDefiningClass()) || !call.getParameterTypes().isEmpty() || !"V".equals(call.getReturnType()))
                    return null;
                return call.getName();
            }
            if (!code.get(k).getOpcode().canContinue() || code.get(k) instanceof OffsetInstruction) return null;
        }
        return null;
    }

    /**
     * What Messenger's can-unsend check reads off the message: the refusing (Message)Z call, the String compared with
     * can_unsend, the id checked for mid., the preferred and fallback ParticipantInfo, its UserKey and that one's id.
     */
    static List<String> umSenderRead(Method m, Map<String, ClassDef> byType) {
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"Z".equals(m.getReturnType()) || m.getImplementation() == null) return null;
        var takes = params(m);
        if (takes.size() != 4 || !UM_SESSION.equals(takes.get(0)) || !UM_MESSAGE.equals(takes.get(2)) || !UM_THREAD_SUMMARY.equals(takes.get(3))) return null;
        var code = instructions(m);
        int message = parameterRegister(m, 2);
        java.util.function.BiPredicate<Instruction, String> readsMessage = (i, type) -> {
            var f = umField(i);
            return i.getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) i).getRegisterB() == message && f != null &&
                UM_MESSAGE.equals(f.getDefiningClass()) && type.equals(f.getType());
        };
        java.util.function.Function<String, String> readBefore = constant -> {
            int at = -1, loads = 0;
            for (int k = 0; k < code.size(); k++) if (constant.equals(umString(code.get(k)))) { at = k; loads++; }
            if (loads != 1) return null;
            for (int k = at - 1; k >= 0; k--) if (readsMessage.test(code.get(k), UM_STRING)) return fieldId(umField(code.get(k)));
            return null;
        };
        var refused = new LinkedHashSet<String>();
        for (var i : code) {
            var c = umCall(i);
            if (i.getOpcode() == Opcode.INVOKE_STATIC && umArgs(i).equals(List.of(message)) && c != null && "Z".equals(c.getReturnType()) &&
                umParams(c).equals(List.of(UM_MESSAGE))) refused.add(c.toString());
        }
        if (refused.size() != 1) return null;
        String allowed = readBefore.apply(UM_ALLOWED), serverId = readBefore.apply(UM_SERVER_ID);
        if (allowed == null || serverId == null || allowed.equals(serverId)) return null;
        var senders = new ArrayList<Integer>();
        for (int k = 0; k < code.size(); k++) if (readsMessage.test(code.get(k), UM_PARTICIPANT)) senders.add(k);
        if (senders.size() != 2) return null;
        var first = code.get(senders.get(0));
        var skip = senders.get(0) + 1 < code.size() ? code.get(senders.get(0) + 1) : null;
        if (skip == null || skip.getOpcode() != Opcode.IF_NEZ || register(skip) != register(first)) return null;
        String preferred = fieldId(umField(first)), fallback = fieldId(umField(code.get(senders.get(1))));
        if (preferred.equals(fallback)) return null;
        var readCode = new ArrayList<Instruction>(code);
        boolean ownKey = false;
        for (var i : code) {
            var f = umField(i);
            ownKey |= i.getOpcode() == Opcode.IGET_OBJECT && f != null && UM_PARTICIPANT.equals(f.getDefiningClass()) && UM_USER_KEY.equals(f.getType());
        }
        if (!ownKey) {
            // 497's builds read the sender's id in a static (ParticipantInfo)String helper called on the sender.
            int sender = register(first);
            var helpers = new LinkedHashSet<String>();
            for (var i : code) {
                var c = umCall(i);
                if (i.getOpcode() == Opcode.INVOKE_STATIC && umArgs(i).equals(List.of(sender)) && c != null && UM_STRING.equals(c.getReturnType()) &&
                    umParams(c).equals(List.of(UM_PARTICIPANT))) helpers.add(c.toString());
            }
            if (helpers.size() != 1) return null;
            String helperId = helpers.iterator().next();
            var owner = byType.get(helperId.substring(0, helperId.indexOf("->")));
            if (owner == null) return null;
            Method helper = null;
            int found = 0;
            for (var h : owner.getMethods()) if (hookId(h).equals(helperId)) { helper = h; found++; }
            if (found != 1 || !AccessFlags.STATIC.isSet(helper.getAccessFlags()) || helper.getImplementation() == null) return null;
            var helperCode = instructions(helper);
            if (helperCode.isEmpty() || helperCode.size() > UM_ID_HELPER_SIZE) return null;
            readCode.addAll(helperCode);
        }
        var userKeys = new LinkedHashSet<String>();
        var userIds = new LinkedHashSet<String>();
        for (var i : readCode) {
            var f = umField(i);
            if (i.getOpcode() != Opcode.IGET_OBJECT || f == null) continue;
            if (UM_PARTICIPANT.equals(f.getDefiningClass()) && UM_USER_KEY.equals(f.getType())) userKeys.add(fieldId(f));
            if (UM_USER_KEY.equals(f.getDefiningClass()) && UM_STRING.equals(f.getType())) userIds.add(fieldId(f));
        }
        if (userKeys.size() != 1 || userIds.size() != 1) return null;
        return List.of(refused.iterator().next(), allowed, serverId, preferred, fallback, userKeys.iterator().next(), userIds.iterator().next());
    }

    /** The message log's text fields, when its whole contract resolves as resolveMessageLogContract has it: body, then secret. */
    static List<String> umTextFields(List<ClassDef> classes) {
        if (messageIdField(classes) == null || hiddenTextField(classes) == null) return null;
        ClassDef message = null, secret = null, notification = null;
        for (var cls : classes) {
            if (message == null && UM_MESSAGE.equals(cls.getType())) message = cls;
            if (secret == null && SECRET_STRING.equals(cls.getType())) secret = cls;
            if (notification == null && NEW_MESSAGE_NOTIFICATION.equals(cls.getType())) notification = cls;
        }
        if (message == null || secret == null || notification == null) return null;
        var ctors = new ArrayList<Method>();
        for (var m : notification.getMethods()) {
            var p = m.getParameterTypes();
            if ("<init>".equals(m.getName()) && "V".equals(m.getReturnType()) && p.size() >= 3 && MESSENGER_ACCOUNT_TYPE.contentEquals(p.get(0)) &&
                UM_MESSAGE.contentEquals(p.get(1)) && UM_THREAD_SUMMARY.contentEquals(p.get(2)) && m.getImplementation() != null) ctors.add(m);
        }
        if (ctors.size() != 1 || !messageLogContract(classes, ctors.get(0))) return null;
        var bodies = new LinkedHashSet<String>();
        for (var m : message.getMethods())
            if (SECRET_STRING.equals(m.getReturnType()) && m.getImplementation() != null && stringsOf(m).contains("text"))
                bodies.addAll(objectReads(m, UM_MESSAGE, SECRET_STRING));
        String text = secretTextField(secret);
        return bodies.size() == 1 && text != null ? List.of(bodies.iterator().next(), text) : null;
    }

    /**
     * unsend_more: the dialog's onCreate, the confirm dialog's middle button handler and the unsend callback's success and
     * failure methods, taken only when the whole recipe resolves with every piece the extension's stubs name public.
     * Mirrors resolveUnsendMore in UnsendMore.kt.
     */
    static List<Method> unsendMore(List<ClassDef> classes) {
        var byType = new HashMap<String, ClassDef>();
        for (var c : classes) byType.put(c.getType(), c);
        var dialog = byType.get(UM_DIALOG);
        var confirm = byType.get(UM_CONFIRM);
        var paramsClass = byType.get(UM_PARAMS);
        if (dialog == null || !UM_CONFIRM.equals(dialog.getSuperclass()) || confirm == null || paramsClass == null) return List.of();

        // The params' constructor keeps its fifth string in the middle label's field.
        Method made = null;
        int madeCount = 0;
        for (var m : paramsClass.getMethods()) if ("<init>".equals(m.getName()) && m.getParameterTypes().size() == UM_TAKES.size()) { made = m; madeCount++; }
        if (madeCount != 1 || !umTakes(params(made)) || made.getImplementation() == null) return List.of();
        int labelRegister = parameterRegister(made, UM_MIDDLE_LABEL);
        var labelFields = new ArrayList<String>();
        for (var i : instructions(made)) {
            var f = umField(i);
            if (i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == labelRegister && f != null &&
                UM_PARAMS.equals(f.getDefiningClass())) labelFields.add(fieldId(f));
        }
        if (labelFields.size() != 1) return List.of();
        String labelField = labelFields.get(0);

        // The dialog builder hands that label to a button call with a listener made for one case.
        Method builder = null;
        int builders = 0;
        for (var m : confirm.getMethods())
            if ("Landroid/app/Dialog;".equals(m.getReturnType()) && params(m).equals(List.of(UM_BUNDLE)) && umInstance(m)) { builder = m; builders++; }
        if (builders != 1) return List.of();
        var code = instructions(builder);
        int read = -1, reads = 0;
        for (int k = 0; k < code.size(); k++) {
            var f = umField(code.get(k));
            if (code.get(k).getOpcode() == Opcode.IGET_OBJECT && f != null && labelField.equals(fieldId(f))) { read = k; reads++; }
        }
        if (reads != 1) return List.of();
        int text = register(code.get(read));
        int button = -1, buttons = 0;
        for (int k = read + 1; k < code.size(); k++) {
            var c = umCall(code.get(k));
            var args = umArgs(code.get(k));
            if (c != null && "V".equals(c.getReturnType()) && umParams(c).equals(List.of("Landroid/content/DialogInterface$OnClickListener;", "Ljava/lang/CharSequence;")) &&
                args.size() > 2 && args.get(2) == text && umWriter(code, k, text) == read) { button = k; buttons++; }
        }
        if (buttons != 1) return List.of();
        var listenerCase = umListenerCase(code, button, umArgs(code.get(button)).get(1), byType);
        if (listenerCase == null) return List.of();
        String listenerType = listenerCase.getKey();
        int which = listenerCase.getValue();
        if (byType.get(listenerType) == null) return List.of();
        Method onClick = null;
        int clicks = 0;
        for (var m : byType.get(listenerType).getMethods())
            if ("onClick".equals(m.getName()) && params(m).equals(List.of("Landroid/content/DialogInterface;", "I"))) { onClick = m; clicks++; }
        if (clicks != 1) return List.of();
        String handlerName = umCaseCall(onClick, which);
        if (handlerName == null) return List.of();
        Method pick = null;
        int picks = 0;
        for (var m : confirm.getMethods())
            if (handlerName.equals(m.getName()) && m.getParameterTypes().isEmpty() && "V".equals(m.getReturnType())) { pick = m; picks++; }
        if (picks != 1 || !umPick(pick)) return List.of();
        for (var m : dialog.getMethods()) if (handlerName.equals(m.getName()) && m.getParameterTypes().isEmpty()) return List.of();

        Method label = null;
        int labels = 0;
        for (var m : dialog.getMethods()) if (umLabelSite(m)) { label = m; labels++; }
        if (labels != 1) return List.of();

        // The dialog's confirm: Messenger's unsend with the context, account, message and two flags it reads off the dialog.
        Method confirmMethod = null;
        int unsendAt = -1, confirms = 0;
        for (var m : dialog.getMethods()) {
            var body = instructions(m);
            int at = -1, calls = 0;
            for (int k = 0; k < body.size(); k++) if (umUnsendCall(body.get(k))) { at = k; calls++; }
            if (calls == 1) { confirmMethod = m; unsendAt = at; confirms++; }
        }
        if (confirms != 1) return List.of();
        var confirmCode = instructions(confirmMethod);
        var unsend = umCall(confirmCode.get(unsendAt));
        var unsendArgs = umArgs(confirmCode.get(unsendAt));
        String controller = unsend.getDefiningClass();
        int controllerAt = umWriter(confirmCode, unsendAt, unsendArgs.get(0));
        if (controllerAt < 0 || confirmCode.get(controllerAt).getOpcode() != Opcode.IGET_OBJECT) return List.of();
        var controllerField = umField(confirmCode.get(controllerAt));
        if (controllerField == null || !controller.equals(controllerField.getType())) return List.of();
        var holders = new LinkedHashSet<String>();
        var sessions = new LinkedHashSet<String>();
        var arguments = new LinkedHashSet<FieldReference>();
        for (var i : confirmCode) {
            var f = umField(i);
            if (i.getOpcode() != Opcode.IGET_OBJECT || f == null) continue;
            if (UM_DIALOG.equals(f.getDefiningClass()) && controllerField.getDefiningClass().equals(f.getType())) holders.add(fieldId(f));
            if (UM_DIALOG.equals(f.getDefiningClass()) && UM_SESSION.equals(f.getType())) sessions.add(fieldId(f));
            if (UM_BUNDLE.equals(f.getType())) arguments.add(f);
        }
        if (holders.size() != 1 || sessions.size() != 1) return List.of();
        int flagAt = umWriter(confirmCode, unsendAt, unsendArgs.get(5));
        if (flagAt < 0 || confirmCode.get(flagAt).getOpcode() != Opcode.IGET_BOOLEAN) return List.of();
        var flagField = umField(confirmCode.get(flagAt));
        if (flagField == null || !UM_DIALOG.equals(flagField.getDefiningClass())) return List.of();
        var argumentIds = new LinkedHashSet<String>();
        for (var f : arguments) argumentIds.add(fieldId(f));
        if (argumentIds.size() != 1 || !arguments.iterator().next().getDefiningClass().equals("Landroidx/fragment/app/Fragment;")) return List.of();
        boolean cutover = false, getBoolean = false;
        for (var i : confirmCode) {
            cutover |= UM_CUTOVER.equals(umString(i));
            var c = umCall(i);
            getBoolean |= c != null && UM_GET_BOOLEAN.equals(c.toString());
        }
        // 590 looks the key up in a string table. Mirrors indexOfAnchor.
        if (!cutover) cutover = tableStrings(confirmCode, stringTables(classes)).contains(UM_CUTOVER);
        if (!cutover || !getBoolean) return List.of();

        // The unsend reads the message's id first, off the message it's handed.
        var controllerClass = byType.get(controller);
        if (controllerClass == null) return List.of();
        Method unsendMethod = null;
        int unsends = 0;
        for (var m : controllerClass.getMethods()) if (hookId(m).equals(unsend.toString())) { unsendMethod = m; unsends++; }
        if (unsends != 1 || unsendMethod.getImplementation() == null) return List.of();
        int messageRegister = parameterRegister(unsendMethod, 3);
        String idField = null;
        for (var i : instructions(unsendMethod)) {
            var f = umField(i);
            if (i.getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) i).getRegisterB() == messageRegister && f != null &&
                UM_MESSAGE.equals(f.getDefiningClass())) {
                idField = UM_STRING.equals(f.getType()) ? fieldId(f) : null;
                break;
            }
        }
        if (idField == null) return List.of();

        // The callback the unsend hands its answer to: the class whose failure method logs the controller's failure.
        Method failure = null;
        int failures = 0;
        for (var cls : classes) for (var m : cls.getMethods())
            if (m.getImplementation() != null && umFailure(m)) { failure = m; failures++; }
        if (failures != 1) return List.of();
        var callback = byType.get(failure.getDefiningClass());
        if (callback == null) return List.of();
        Method success = null;
        int successes = 0;
        for (var m : callback.getMethods()) if (umSuccess(m)) { success = m; successes++; }
        if (successes != 1) return List.of();
        boolean madeCallback = false;
        for (var i : instructions(unsendMethod)) madeCallback |= i.getOpcode() == Opcode.NEW_INSTANCE && callback.getType().equals(typeOf(i));
        if (!madeCallback) return List.of();

        var textFields = umTextFields(classes);
        if (textFields == null) return List.of();
        List<String> sender = null;
        int checks = 0;
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (m.getImplementation() == null || !stringsOf(m).contains(UM_ALLOWED)) continue;
            var readOff = umSenderRead(m, byType);
            if (readOff != null) { sender = readOff; checks++; }
        }
        if (checks != 1) return List.of();

        // Everything the stubs name, reachable from the extension.
        java.util.function.Predicate<String> openClass = type -> byType.get(type) != null && AccessFlags.PUBLIC.isSet(byType.get(type).getAccessFlags());
        java.util.function.Predicate<String> openField = id -> {
            String owner = id.substring(0, id.indexOf("->"));
            String rest = id.substring(id.indexOf("->") + 2);
            String name = rest.substring(0, rest.indexOf(':')), type = rest.substring(rest.indexOf(':') + 1);
            if (!openClass.test(owner)) return false;
            for (var f : byType.get(owner).getFields())
                if (name.equals(f.getName()) && type.equals(f.getType()) && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) &&
                    !AccessFlags.STATIC.isSet(f.getAccessFlags())) return true;
            return false;
        };
        String refused = sender.get(0);
        String refusedOwner = refused.substring(0, refused.indexOf("->"));
        boolean refusedOpen = false;
        if (openClass.test(refusedOwner))
            for (var m : byType.get(refusedOwner).getMethods())
                refusedOpen |= hookId(m).equals(refused) && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && AccessFlags.STATIC.isSet(m.getAccessFlags());
        if (!openClass.test(UM_DIALOG) || !openClass.test(UM_MESSAGE) || !openClass.test(controller) ||
            !AccessFlags.PUBLIC.isSet(unsendMethod.getAccessFlags()) || !refusedOpen) return List.of();
        var fields = new ArrayList<String>(List.of(holders.iterator().next(), fieldId(controllerField), sessions.iterator().next(), fieldId(flagField),
            argumentIds.iterator().next(), idField));
        fields.addAll(textFields);
        fields.addAll(sender.subList(1, sender.size()));
        for (var id : fields) if (!openField.test(id)) return List.of();
        return List.of(label, pick, success, failure);
    }
}
