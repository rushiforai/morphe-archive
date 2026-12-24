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
import com.android.tools.smali.dexlib2.iface.instruction.PayloadInstruction;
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
import static compat.Inbox.*;
import static compat.MessageLog.*;
import static compat.Tabs.*;
import static compat.Menus.*;
import static compat.Chats.*;
import static compat.Looks.*;
import static compat.Extras.*;
import static compat.TopBar.*;
import static compat.Controls.*;
import static compat.Drawer.*;

/** Media and calls: screenshot-blocking viewers, camera and gallery routes, presence, menu blur, chat heads, call buttons, Instants and fonts. */
final class Media {

    static final String EPHEMERAL_VIEWER = "Lcom/facebook/messaging/media/ephemeralmedia/viewer/EphemeralMediaViewerFragment;";
    static final String QUICKSNAP_VIEWER = "Lcom/facebook/messaging/quicksnap/consumption/viewer/MsgrQuicksnapViewerFragment;";
    static final String WINDOW = "Landroid/view/Window;";
    static final String SET_FLAGS = WINDOW + "->setFlags(II)V", ADD_FLAGS = WINDOW + "->addFlags(I)V";
    // "Generate AI stickers" as 591 numbers it, as in NativeMediaControls.kt
    static final int GENERATE_AI_LABEL = 0x7f14054d;
    // "Generate": the same cell's label when its tap opens the custom, AI and music sticker menu
    static final int GENERATE_MENU_LABEL = 0x7f141cc8;
    // The same string in 591's armeabi-v7a packs
    static final int GENERATE_MENU_LABEL_V7A = 0x7f141cca;
    // The cell constructor's parameter count and label field, as in NativeMediaControls.kt
    static final int AI_CELL_PARAMETERS = 13;
    static final String AI_CELL_LABEL_FIELD = "A01";
    // The Quicksnap viewer's onCreateView frame: 40 registers in 591
    static final Set<Integer> QUICKSNAP_FRAMES = Set.of(40);

    static int mediaTarget(List<Instruction> code, int at) {
        if (!(code.get(at) instanceof OffsetInstruction jump)) return -1;
        int offset = 0;
        for (int i = 0; i < at; i++) offset += code.get(i).getCodeUnits();
        int target = offset + jump.getCodeOffset(); offset = 0;
        for (int i = 0; i < code.size(); i++) { if (offset == target) return i; offset += code.get(i).getCodeUnits(); }
        return -1;
    }
    static Set<Integer> mediaTargets(Method method) { return mediaTargets(method, true); }
    /** With branches false, only the switch cases and catch handlers, as ControlHooks.kt's jumpTargets(branches = false). */
    static Set<Integer> mediaTargets(Method method, boolean branches) {
        var code = instructions(method); var offsets = new HashMap<Integer, Integer>(); int offset = 0;
        for (int i = 0; i < code.size(); i++) { offsets.put(offset, i); offset += code.get(i).getCodeUnits(); }
        var targets = new HashSet<Integer>(); offset = 0;
        for (var i : code) {
            if (i instanceof OffsetInstruction jump) {
                Integer landing = offsets.get(offset + jump.getCodeOffset());
                if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                    if (landing != null && code.get(landing) instanceof SwitchPayload payload)
                        for (var e : payload.getSwitchElements()) targets.add(offsets.getOrDefault(offset + e.getOffset(), -1));
                } else if (branches && landing != null) targets.add(landing);
            }
            offset += i.getCodeUnits();
        }
        if (method.getImplementation() != null) for (var b : method.getImplementation().getTryBlocks())
            for (var h : b.getExceptionHandlers()) targets.add(offsets.getOrDefault(h.getHandlerCodeAddress(), -1));
        return targets;
    }
    static final String SEND_CLICKED = "ComposeFragment.onSendClicked";
    static final String CAPTION_MAP = "Lcom/google/common/collect/ImmutableMap;";
    static final String CAPTION_STRING = "Ljava/lang/String;";

    /** The compose fragment's own text send, as MediaCaption.kt reads it: static, returns nothing, takes a list last. */
    static List<String> mediaCaptionSends(Method method) {
        var sends = new ArrayList<String>();
        for (var i : instructions(method)) {
            if (i.getOpcode() != Opcode.INVOKE_STATIC && i.getOpcode() != Opcode.INVOKE_STATIC_RANGE) continue;
            if (!(i instanceof ReferenceInstruction r) || !(r.getReference() instanceof MethodReference m)) continue;
            var params = m.getParameterTypes().stream().map(Object::toString).toList();
            if (!m.getDefiningClass().equals(method.getDefiningClass()) || !"V".equals(m.getReturnType())) continue;
            if (!params.equals(List.of(method.getDefiningClass(), IMMUTABLE_LIST, CAPTION_MAP, CAPTION_STRING, "Ljava/util/List;"))) continue;
            var id = m.getName() + "(" + String.join("", params) + ")";
            if (!sends.contains(id)) sends.add(id);
        }
        return sends;
    }

    static MethodReference captionCall(Instruction i) {
        return i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference m ? m : null;
    }

    static List<Integer> captionRegisters(Instruction i) {
        var out = new ArrayList<Integer>();
        if (i instanceof FiveRegisterInstruction f) {
            int[] all = {f.getRegisterC(), f.getRegisterD(), f.getRegisterE(), f.getRegisterF(), f.getRegisterG()};
            for (int k = 0; k < f.getRegisterCount(); k++) out.add(all[k]);
        } else if (i instanceof RegisterRangeInstruction r) {
            for (int k = 0; k < r.getRegisterCount(); k++) out.add(r.getStartRegister() + k);
        }
        return out;
    }

    static boolean captionWrites(Instruction i, int reg) {
        return writes(i, reg);
    }

    /** The last instruction in front of before, after after, that writes reg. */
    static Instruction lastCaptionWrite(List<Instruction> code, int reg, int after, int before) {
        for (int i = before - 1; i > after; i--) if (captionWrites(code.get(i), reg)) return code.get(i);
        return null;
    }

    /**
     * Whether the composer's send ends the way MediaCaption.kt needs: one stock text send with the fragment, null
     * mentions and text, the empty map and a fresh list, right after the anything-to-send question; one flag branch
     * onto that question with a goto after it; the plain media send right before the flag, taking the fragment and
     * ending with a list; one branch past it; nothing branching onto its first instruction or writing the flag or the
     * fragment inside it; and one direct reader of the typed text. Mirrors MediaCaption.kt.
     */
    static String mediaCaptionPlainSend(Method method) {
        var code = instructions(method);
        String host = method.getDefiningClass();
        boolean marked = false;
        for (var i : code)
            if ((i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) &&
                i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s && SEND_CLICKED.equals(s.getString())) marked = true;
        var sends = mediaCaptionSends(method);
        if (!marked || sends.size() != 1) return null;
        int sendAt = -1;
        for (int i = 0; i < code.size(); i++) {
            var m = captionCall(code.get(i));
            if (m == null || !m.getDefiningClass().equals(host) || !"V".equals(m.getReturnType())) continue;
            var id = m.getName() + "(" + String.join("", m.getParameterTypes().stream().map(Object::toString).toList()) + ")";
            if (!id.equals(sends.get(0))) continue;
            if (sendAt >= 0) return null;
            sendAt = i;
        }
        if (sendAt < 0 || code.get(sendAt).getOpcode() != Opcode.INVOKE_STATIC) return null;
        if (!(code.get(sendAt) instanceof FiveRegisterInstruction call) || call.getRegisterCount() != 5) return null;
        int fragment = call.getRegisterC();
        int check = -1;
        for (int at = sendAt - 3; at >= 0 && check < 0; at--) {
            var asked = captionCall(code.get(at));
            if (code.get(at).getOpcode() == Opcode.INVOKE_VIRTUAL && asked != null && asked.getDefiningClass().equals(host) &&
                asked.getParameterTypes().isEmpty() && "Z".equals(asked.getReturnType()) && captionRegisters(code.get(at)).equals(List.of(fragment))) check = at;
        }
        if (check < 0) return null;
        var answer = code.get(check + 1);
        var skip = code.get(check + 2);
        if (answer.getOpcode() != Opcode.MOVE_RESULT || skip.getOpcode() != Opcode.IF_NEZ || register(answer) != register(skip)) return null;
        for (int i = check + 3; i < sendAt; i++) if (code.get(i) instanceof OffsetInstruction) return null;
        if (call.getRegisterD() != call.getRegisterF()) return null;
        var nothing = lastCaptionWrite(code, call.getRegisterD(), check + 2, sendAt);
        if (nothing == null || nothing.getOpcode() != Opcode.CONST_4 || ((NarrowLiteralInstruction) nothing).getNarrowLiteral() != 0) return null;
        var map = lastCaptionWrite(code, call.getRegisterE(), check + 2, sendAt);
        if (map == null || map.getOpcode() != Opcode.SGET_OBJECT || !(map instanceof ReferenceInstruction mr) ||
            !(mr.getReference() instanceof FieldReference field) || !CAPTION_MAP.equals(field.getType())) return null;
        var list = lastCaptionWrite(code, call.getRegisterG(), check + 2, sendAt);
        if (list == null || list.getOpcode() != Opcode.MOVE_RESULT_OBJECT) return null;
        int flagAt = -1;
        for (int i = 0; i < code.size(); i++)
            if (code.get(i).getOpcode() == Opcode.IF_EQZ && mediaTarget(code, i) == check) { if (flagAt >= 0) return null; flagAt = i; }
        if (flagAt < 1 || flagAt + 1 >= code.size()) return null;
        var jump = code.get(flagAt + 1).getOpcode();
        if (jump != Opcode.GOTO && jump != Opcode.GOTO_16 && jump != Opcode.GOTO_32) return null;
        int sent = register(code.get(flagAt));
        var media = code.get(flagAt - 1);
        var mediaSend = captionCall(media);
        if (mediaSend == null || (media.getOpcode() != Opcode.INVOKE_STATIC && media.getOpcode() != Opcode.INVOKE_STATIC_RANGE)) return null;
        var mediaParams = mediaSend.getParameterTypes();
        if (!mediaSend.getDefiningClass().equals(host) || !"V".equals(mediaSend.getReturnType()) || mediaParams.isEmpty() ||
            !"Ljava/util/List;".equals(mediaParams.get(mediaParams.size() - 1).toString())) return null;
        if (!captionRegisters(media).contains(fragment)) return null;
        int guard = -1;
        for (int i = 0; i < code.size(); i++)
            if (code.get(i).getOpcode() == Opcode.IF_NEZ && mediaTarget(code, i) == flagAt) { if (guard >= 0) return null; guard = i; }
        if (guard < 0) return null;
        int at = guard + 1;
        if (at > flagAt - 1) return null;
        for (int i = at; i < flagAt; i++)
            if (code.get(i) instanceof OffsetInstruction || captionWrites(code.get(i), sent) || captionWrites(code.get(i), fragment)) return null;
        if (mediaTargets(method).contains(at) || fragment > 15 || sent > 15) return null;
        var readers = new HashSet<String>();
        for (var i : code) {
            var m = captionCall(i);
            if (i.getOpcode() == Opcode.INVOKE_DIRECT && m != null && m.getDefiningClass().equals(host) &&
                m.getParameterTypes().isEmpty() && CAPTION_STRING.equals(m.getReturnType())) readers.add(m.getName());
        }
        if (readers.size() != 1) return null;
        return mediaSend.getName() + "(" + String.join("", mediaParams.stream().map(Object::toString).toList()) + ")";
    }

    /** Whether mediaCaptionPlainSend finds the composer's send in [method]. */
    static boolean mediaCaptionSite(Method method) {
        return mediaCaptionPlainSend(method) != null;
    }

    /** media_caption: the one send whose words go out after its plain media send. Mirrors MediaCaption.kt. */
    static List<Method> mediaCaption(List<ClassDef> classes) {
        var found = new ArrayList<Method>();
        for (var cls : classes) for (var method : cls.getMethods()) if (mediaCaptionSite(method)) found.add(method);
        return found;
    }

    static final String EDITOR_SEND_MARK = "Unknown media resource type being sent from Camera";
    static final String EDITOR_MESSAGE = "Lcom/facebook/messaging/model/messages/Message;";

    /** The composer send's one direct reader of the typed text, by name, or null. Mirrors MediaCaption.kt. */
    static String captionReader(Method send) {
        var readers = new HashSet<String>();
        for (var i : instructions(send)) {
            var m = captionCall(i);
            if (i.getOpcode() == Opcode.INVOKE_DIRECT && m != null && m.getDefiningClass().equals(send.getDefiningClass()) &&
                m.getParameterTypes().isEmpty() && CAPTION_STRING.equals(m.getReturnType())) readers.add(m.getName());
        }
        return readers.size() == 1 ? readers.iterator().next() : null;
    }

    /**
     * Whether the reader of the typed text reads the composer view first and refuses when it's gone: iget-object on p0
     * of its own class, then an if-eqz on it within the next three. Mirrors MediaCaption.kt's composerViewField.
     */
    static boolean captionComposerView(Method reader) {
        if (AccessFlags.STATIC.isSet(reader.getAccessFlags()) || !reader.getParameterTypes().isEmpty() || reader.getImplementation() == null) return false;
        var code = instructions(reader);
        int self = reader.getImplementation().getRegisterCount() - 1;
        if (code.isEmpty() || code.get(0).getOpcode() != Opcode.IGET_OBJECT) return false;
        if (!(code.get(0) instanceof ReferenceInstruction r) || !(r.getReference() instanceof FieldReference field)) return false;
        if (!(code.get(0) instanceof TwoRegisterInstruction read) || read.getRegisterB() != self || !field.getDefiningClass().equals(reader.getDefiningClass())) return false;
        int view = read.getRegisterA();
        int check = -1;
        for (int i = 1; i < Math.min(code.size(), 4) && check < 0; i++)
            if (code.get(i).getOpcode() == Opcode.IF_EQZ && register(code.get(i)) == view) check = i;
        if (check < 0) return false;
        for (int i = 1; i < check; i++) if (captionWrites(code.get(i), view) || code.get(i) instanceof OffsetInstruction) return false;
        return true;
    }

    /**
     * The editor's send: an instance method taking a Message that loads EDITOR_SEND_MARK and ends with one static media
     * send of its own class (a list last), handed one fragment that is p0 or a copy of it in the straight run up to the
     * send, and one kind string, both in four-bit registers, with nothing branching onto the send. Answers the media
     * send's name and parameters, or null. Mirrors MediaCaption.kt's mediaCaptionEditorSite.
     */
    static String captionEditorSend(Method method) {
        String host = method.getDefiningClass();
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType()) || method.getImplementation() == null) return null;
        if (!method.getParameterTypes().stream().map(Object::toString).toList().equals(List.of(EDITOR_MESSAGE))) return null;
        var code = instructions(method);
        boolean marked = false;
        for (var i : code)
            if ((i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) &&
                i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s && EDITOR_SEND_MARK.equals(s.getString())) marked = true;
        if (!marked) return null;
        int at = -1;
        for (int i = 0; i < code.size(); i++) {
            var op = code.get(i).getOpcode();
            var m = captionCall(code.get(i));
            if ((op != Opcode.INVOKE_STATIC && op != Opcode.INVOKE_STATIC_RANGE) || m == null || !m.getDefiningClass().equals(host) ||
                !"V".equals(m.getReturnType())) continue;
            var params = m.getParameterTypes();
            if (params.isEmpty() || !"Ljava/util/List;".equals(params.get(params.size() - 1).toString())) continue;
            if (at >= 0) return null;
            at = i;
        }
        if (at < 0) return null;
        var send = captionCall(code.get(at));
        var shape = send.getParameterTypes().stream().map(Object::toString).toList();
        if (Collections.frequency(shape, host) != 1 || Collections.frequency(shape, CAPTION_STRING) != 1 || shape.contains("J") || shape.contains("D")) return null;
        var registers = captionRegisters(code.get(at));
        if (registers.size() != shape.size()) return null;
        int fragment = registers.get(shape.indexOf(host));
        int kind = registers.get(shape.indexOf(CAPTION_STRING));
        int self = method.getImplementation().getRegisterCount() - 2;
        var targets = mediaTargets(method);
        if (fragment != self) {
            int copyAt = -1;
            for (int i = at - 1; i >= 0 && copyAt < 0; i--) if (captionWrites(code.get(i), fragment)) copyAt = i;
            if (copyAt < 0) return null;
            var copy = code.get(copyAt);
            if (copy.getOpcode() != Opcode.MOVE_OBJECT && copy.getOpcode() != Opcode.MOVE_OBJECT_FROM16) return null;
            if (((TwoRegisterInstruction) copy).getRegisterB() != self) return null;
            for (int i = copyAt + 1; i <= at; i++) if (targets.contains(i)) return null;
        }
        for (int i = 0; i < at; i++) if (captionWrites(code.get(i), self)) return null;
        if (at + 1 >= code.size() || code.get(at + 1).getOpcode() != Opcode.RETURN_VOID) return null;
        if (targets.contains(at) || fragment > 15 || kind > 15) return null;
        return send.getName() + "(" + String.join("", shape) + ")";
    }

    /**
     * media_caption_editor: the editor's send in each compose fragment media_caption found, calling the composer send's
     * plain media send, in a fragment whose reader of the typed text checks the composer view. Mirrors MediaCaption.kt.
     */
    static List<Method> mediaCaptionEditor(List<ClassDef> classes, List<Method> sends) {
        var found = new ArrayList<Method>();
        for (var cls : classes) {
            String plain = null;
            String reader = null;
            for (var send : sends)
                if (send.getDefiningClass().equals(cls.getType())) { plain = mediaCaptionPlainSend(send); reader = captionReader(send); }
            if (plain == null || reader == null) continue;
            var readers = new ArrayList<Method>();
            for (var m : cls.getMethods())
                if (m.getName().equals(reader) && m.getParameterTypes().isEmpty() && CAPTION_STRING.equals(m.getReturnType())) readers.add(m);
            if (readers.size() != 1 || !captionComposerView(readers.get(0))) continue;
            for (var m : cls.getMethods()) if (plain.equals(captionEditorSend(m))) found.add(m);
        }
        return found;
    }

    static final String CAPTION_DIRECT_PLACE = "thread_view";
    static final int CAPTION_OWN_TASK = 0x14000000;
    static final Set<Opcode> CAPTION_RUN_ENDS = Set.of(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32, Opcode.RETURN_VOID, Opcode.RETURN,
        Opcode.RETURN_OBJECT, Opcode.RETURN_WIDE, Opcode.THROW, Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH);

    /**
     * The chat fragment's opening of the editor: an instance method taking one thread key, one editor parameter builder
     * and one trigger, which writes a boolean of the builder. Mirrors MediaCaption.kt's mediaCaptionChatSite.
     */
    static boolean captionChatOpening(Method method) {
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType()) || method.getImplementation() == null) return false;
        var shape = method.getParameterTypes().stream().map(Object::toString).toList();
        for (var type : List.of(THREAD_KEY, EDITOR_BUILDER, NAVIGATION_TRIGGER)) if (Collections.frequency(shape, type) != 1) return false;
        for (var i : instructions(method))
            if (i.getOpcode() == Opcode.IPUT_BOOLEAN && i instanceof ReferenceInstruction r && r.getReference() instanceof FieldReference f &&
                EDITOR_BUILDER.equals(f.getDefiningClass())) return true;
        return false;
    }

    /** media_caption_chat: the opening of the editor in each class holding a compose fragment media_caption_editor found. */
    static List<Method> mediaCaptionChat(List<ClassDef> classes, List<Method> editors) {
        var composers = new HashSet<String>();
        for (var m : editors) composers.add(m.getDefiningClass());
        var found = new ArrayList<Method>();
        if (composers.isEmpty()) return found;
        for (var cls : classes) {
            boolean holds = false;
            for (var f : cls.getInstanceFields()) holds |= composers.contains(f.getType());
            if (!holds) continue;
            for (var m : cls.getMethods()) if (captionChatOpening(m)) found.add(m);
        }
        return found;
    }

    /**
     * The editor's own send to the chat: one "thread_view" string handed last to the virtual send right after it, which
     * takes a message and a trigger; back from there, past only branches out, an editor parameter boolean checked by
     * if-eqz; nothing landing from that branch to the send; one null-checked read of the send's message's media list
     * with the message unchanged after; four-bit registers. Answers the flag's field id, or null. 589's send helper,
     * an instance (session, message) method that starts the block itself, answers "" (its flag is its caller's, read
     * by captionHelperGuard). Mirrors MediaCaption.kt's mediaCaptionDirectSite.
     */
    static String captionDirectFlag(Method method, Map<String, Map<Integer, String>> tables) {
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType()) || method.getImplementation() == null) return null;
        var shape = method.getParameterTypes().stream().map(Object::toString).toList();
        boolean helper = shape.equals(List.of(CAPTION_SESSION, EDITOR_MESSAGE));
        if (!helper && !shape.equals(List.of("Landroid/os/Bundle;", EDITOR_MESSAGE, NAVIGATION_TRIGGER))) return null;
        var code = instructions(method);
        var loads = stringLoads(code, CAPTION_DIRECT_PLACE, tables);
        if (loads.size() != 1) return null;
        int at = loads.get(0)[0], end = loads.get(0)[1];
        if (end + 1 >= code.size()) return null;
        var call = code.get(end + 1);
        var sent = captionCall(call);
        if (sent == null || (call.getOpcode() != Opcode.INVOKE_VIRTUAL && call.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE)) return null;
        var sentShape = sent.getParameterTypes().stream().map(Object::toString).toList();
        if (sentShape.size() != 4 || !EDITOR_MESSAGE.equals(sentShape.get(1)) || !NAVIGATION_TRIGGER.equals(sentShape.get(2)) || !CAPTION_STRING.equals(sentShape.get(3))) return null;
        var registers = captionRegisters(call);
        int media = register(code.get(end));
        if (registers.size() != 5 || registers.get(4) != media) return null;
        int message = registers.get(2);
        int guard = -1;
        String flag = "";
        if (helper) {
            for (int i = 0; i < at; i++) if (CAPTION_RUN_ENDS.contains(code.get(i).getOpcode())) return null;
        } else {
            for (int i = at - 1; i >= 1 && guard < 0; i--) {
                if (CAPTION_RUN_ENDS.contains(code.get(i).getOpcode())) return null;
                var read = code.get(i - 1);
                if (code.get(i).getOpcode() == Opcode.IF_EQZ && read.getOpcode() == Opcode.IGET_BOOLEAN && read instanceof ReferenceInstruction r &&
                    r.getReference() instanceof FieldReference f && MONTAGE_PARAMS.equals(f.getDefiningClass()) && register(read) == register(code.get(i))) guard = i;
            }
            if (guard < 0) return null;
            flag = fieldId((FieldReference) ((ReferenceInstruction) code.get(guard - 1)).getReference());
        }
        var targets = mediaTargets(method);
        for (int i = Math.max(guard + 1, 1); i <= end + 1; i++) if (targets.contains(i)) return null;
        int read = -1;
        for (int i = guard + 1; i < at; i++) {
            if (code.get(i).getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) code.get(i)).getRegisterB() == message &&
                code.get(i) instanceof ReferenceInstruction r && r.getReference() instanceof FieldReference f &&
                EDITOR_MESSAGE.equals(f.getDefiningClass()) && IMMUTABLE_LIST.equals(f.getType())) {
                if (read >= 0) return null;
                read = i;
            }
        }
        if (read < 0) return null;
        var check = code.get(read + 1);
        if (check.getOpcode() != Opcode.IF_EQZ || register(check) != register(code.get(read))) return null;
        for (int i = read + 1; i < at; i++) if (captionWrites(code.get(i), message)) return null;
        if (media > 15 || message > 15 || media == message) return null;
        return flag;
    }

    /**
     * The flag MontageComposerActivity's static (Context, parameters, trigger) intent builder reads before it gives the
     * editor a task of its own: its one editor parameter boolean, with the own-task flags loaded. Mirrors
     * MediaCaption.kt's editorOwnTaskFlag.
     */
    static String captionOwnTaskFlag(List<ClassDef> classes) {
        ClassDef activity = null;
        for (var cls : classes) if (cls.getType().equals(MONTAGE_ACTIVITY)) { activity = cls; break; }
        if (activity == null) return null;
        Method builder = null;
        for (var m : activity.getMethods()) {
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"Landroid/content/Intent;".equals(m.getReturnType())) continue;
            if (!m.getParameterTypes().stream().map(Object::toString).toList().equals(List.of("Landroid/content/Context;", MONTAGE_PARAMS, NAVIGATION_TRIGGER))) continue;
            if (builder != null) return null;
            builder = m;
        }
        if (builder == null) return null;
        var code = instructions(builder);
        boolean ownTask = false;
        var flags = new LinkedHashSet<String>();
        for (var i : code) {
            ownTask |= i instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == CAPTION_OWN_TASK;
            if (i.getOpcode() == Opcode.IGET_BOOLEAN && i instanceof ReferenceInstruction r && r.getReference() instanceof FieldReference f &&
                MONTAGE_PARAMS.equals(f.getDefiningClass())) flags.add(fieldId(f));
        }
        return ownTask && flags.size() == 1 ? flags.iterator().next() : null;
    }

    static final String CAPTION_SESSION = "Lcom/facebook/auth/usersession/FbUserSession;";

    /**
     * The flag behind which an instance (Bundle, Message, trigger) method calls 589's send helper once: back from the
     * call past only branches out, an editor parameter boolean checked by if-eqz, nothing landing after it. Mirrors
     * MediaCaption.kt's captionHelperGuard.
     */
    static String captionHelperGuard(Method method, String helper) {
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType()) || method.getImplementation() == null) return null;
        if (!method.getParameterTypes().stream().map(Object::toString).toList().equals(List.of("Landroid/os/Bundle;", EDITOR_MESSAGE, NAVIGATION_TRIGGER))) return null;
        var code = instructions(method);
        int call = -1;
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i) instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference m && helper.equals(m.toString())) {
                if (call >= 0) return null;
                call = i;
            }
        }
        if (call < 0) return null;
        int guard = -1;
        for (int i = call - 1; i >= 1 && guard < 0; i--) {
            if (CAPTION_RUN_ENDS.contains(code.get(i).getOpcode())) return null;
            var read = code.get(i - 1);
            if (code.get(i).getOpcode() == Opcode.IF_EQZ && read.getOpcode() == Opcode.IGET_BOOLEAN && read instanceof ReferenceInstruction r &&
                r.getReference() instanceof FieldReference f && MONTAGE_PARAMS.equals(f.getDefiningClass()) && register(read) == register(code.get(i))) guard = i;
        }
        if (guard < 0) return null;
        var targets = mediaTargets(method);
        for (int i = guard + 1; i <= call; i++) if (targets.contains(i)) return null;
        return fieldId((FieldReference) ((ReferenceInstruction) code.get(guard - 1)).getReference());
    }

    /** media_caption_direct: the editor's own send to the chat behind the own-task flag, in place or in 589's helper. Mirrors MediaCaption.kt. */
    static List<Method> mediaCaptionDirect(List<ClassDef> classes, Map<String, Map<Integer, String>> tables) {
        var found = new ArrayList<Method>();
        String flag = captionOwnTaskFlag(classes);
        if (flag == null) return found;
        var helpers = new ArrayList<Method>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            String own = captionDirectFlag(m, tables);
            if (flag.equals(own)) found.add(m);
            else if ("".equals(own)) helpers.add(m);
        }
        for (var send : helpers) {
            String id = hookId(send);
            int guarded = 0;
            for (var cls : classes) for (var m : cls.getMethods()) {
                if (m.getImplementation() == null) continue;
                boolean calls = false;
                for (var i : m.getImplementation().getInstructions())
                    calls |= i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference ref && id.equals(ref.toString());
                if (calls && flag.equals(captionHelperGuard(m, id))) guarded++;
            }
            if (guarded == 1) found.add(send);
        }
        return found;
    }

    static final String RESULT_MESSAGE_EXTRA = "extra_message";
    static final String PARCELABLE_EXTRA = "Landroid/content/Intent;->getParcelableExtra(Ljava/lang/String;)Landroid/os/Parcelable;";

    /**
     * The compose fragment's activity result for the editor: an instance onActivityResult(int, int, Intent) with one
     * "extra_message" string, read by the very next getParcelableExtra into a register that's null-checked, cast to
     * Message, and then handed with a static enum read to one virtual send of the fragment's own class taking (that
     * enum's type, Message), right before a return-void; nothing landing from the read to the return, no try over it,
     * and the fragment and the enum read's register in four-bit registers. Mirrors MediaCaption.kt's
     * mediaCaptionResultSite together with validateMediaCaptionResult.
     */
    static boolean captionResultSend(Method method, Map<String, Map<Integer, String>> tables) {
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"onActivityResult".equals(method.getName()) ||
            !"V".equals(method.getReturnType()) || method.getImplementation() == null) return false;
        if (!method.getParameterTypes().stream().map(Object::toString).toList().equals(List.of("I", "I", "Landroid/content/Intent;"))) return false;
        var code = instructions(method);
        var loads = stringLoads(code, RESULT_MESSAGE_EXTRA, tables);
        if (loads.size() != 1) return false;
        int start = loads.get(0)[0], key = loads.get(0)[1];
        if (key + 7 >= code.size()) return false;
        var read = code.get(key + 1);
        var parcel = captionCall(read);
        if ((read.getOpcode() != Opcode.INVOKE_VIRTUAL && read.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE) || parcel == null) return false;
        String parcelId = parcel.getDefiningClass() + "->" + parcel.getName() + "(" +
            parcel.getParameterTypes().stream().map(Object::toString).collect(Collectors.joining()) + ")" + parcel.getReturnType();
        if (!PARCELABLE_EXTRA.equals(parcelId)) return false;
        var readRegisters = captionRegisters(read);
        if (readRegisters.size() < 2 || readRegisters.get(1) != register(code.get(key))) return false;
        if (code.get(key + 2).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return false;
        int message = register(code.get(key + 2));
        if (code.get(key + 3).getOpcode() != Opcode.IF_EQZ || register(code.get(key + 3)) != message) return false;
        var cast = code.get(key + 4);
        if (cast.getOpcode() != Opcode.CHECK_CAST || register(cast) != message || !EDITOR_MESSAGE.equals(ref(cast))) return false;
        int at = key + 5;
        if (code.get(at).getOpcode() != Opcode.SGET_OBJECT || !(code.get(at) instanceof ReferenceInstruction kr) ||
            !(kr.getReference() instanceof FieldReference kind)) return false;
        int scratch = register(code.get(at));
        var call = code.get(at + 1);
        var sent = captionCall(call);
        if (sent == null || (call.getOpcode() != Opcode.INVOKE_VIRTUAL && call.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE)) return false;
        if (!sent.getDefiningClass().equals(method.getDefiningClass()) || !"V".equals(sent.getReturnType()) ||
            !sent.getParameterTypes().stream().map(Object::toString).toList().equals(List.of(kind.getType(), EDITOR_MESSAGE))) return false;
        var registers = captionRegisters(call);
        if (registers.size() != 3 || registers.get(1) != scratch || registers.get(2) != message || new HashSet<>(registers).size() != 3) return false;
        if (code.get(at + 2).getOpcode() != Opcode.RETURN_VOID) return false;
        var targets = mediaTargets(method);
        for (int i = start + 1; i <= at + 2; i++) if (targets.contains(i)) return false;
        var addresses = new int[code.size() + 1];
        for (int i = 0; i < code.size(); i++) addresses[i + 1] = addresses[i] + code.get(i).getCodeUnits();
        for (var block : method.getImplementation().getTryBlocks())
            for (int i = start; i <= at + 2; i++)
                if (addresses[i] >= block.getStartCodeAddress() && addresses[i] < block.getStartCodeAddress() + block.getCodeUnitCount()) return false;
        return registers.get(0) <= 15 && scratch <= 15;
    }

    /** media_caption_result: the editor result's send in each compose fragment media_caption_editor found. Mirrors MediaCaption.kt. */
    static List<Method> mediaCaptionResult(List<ClassDef> classes, List<Method> editors, Map<String, Map<Integer, String>> tables) {
        var composers = new HashSet<String>();
        for (var m : editors) composers.add(m.getDefiningClass());
        var found = new ArrayList<Method>();
        for (var cls : classes) if (composers.contains(cls.getType())) for (var m : cls.getMethods()) if (captionResultSend(m, tables)) found.add(m);
        return found;
    }

    static final String COMPOSER_CAPABILITIES = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;";
    static final String EDIT_ATTACHMENT_EVENT = "Lcom/facebook/xapp/messaging/composer/attachmentpreview/events/EditAttachmentEvent;";
    static final String REMOVE_ATTACHMENT_EVENT = "Lcom/facebook/xapp/messaging/composer/attachmentpreview/events/RemoveAttachmentEvent;";
    static final String SEND_TEXT_EVENT = "Lcom/facebook/xapp/messaging/composer/text/event/SendTextEvent;";
    static final String SEND_TEXT_EVENT_INIT = SEND_TEXT_EVENT + "-><init>(Ljava/lang/CharSequence;Ljava/lang/String;Ljava/util/List;Ljava/util/Map;IJ)V";

    static List<String> captionShape(MethodReference m) { return m.getParameterTypes().stream().map(Object::toString).toList(); }

    static String captionId(MethodReference m) {
        return m.getDefiningClass() + "->" + m.getName() + "(" + String.join("", captionShape(m)) + ")" + m.getReturnType();
    }

    static boolean captionStaticCall(Instruction i) { return i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE; }

    /** Whether the class is an interface declaring getText() returning a CharSequence. */
    static boolean declaresTypedText(ClassDef cls) {
        if (cls == null || !AccessFlags.INTERFACE.isSet(cls.getAccessFlags())) return false;
        for (var m : cls.getMethods())
            if ("getText".equals(m.getName()) && m.getParameterTypes().isEmpty() && "Ljava/lang/CharSequence;".equals(m.getReturnType())) return true;
        return false;
    }

    /** Whether the class has exactly one instance field whose type declaresTypedText. */
    static boolean holdsTypedText(ClassDef cls, Map<String, ClassDef> byType) {
        int holders = 0;
        for (var f : cls.getInstanceFields()) if (declaresTypedText(byType.get(f.getType()))) holders++;
        return holders == 1;
    }

    /**
     * The attachment preview plugin's handler: an instance void method taking (Capabilities, state, bus, ComposerEvent)
     * that checks for an EditAttachmentEvent, with one distinct static call taking that event and the bus, and nothing
     * branching onto its first instruction. Answers the bus's type, or null. Mirrors MediaCaption.kt's mediaCaptionChipSite.
     */
    static String captionChipBus(Method method) {
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType()) || method.getImplementation() == null) return null;
        var shape = method.getParameterTypes().stream().map(Object::toString).toList();
        if (shape.size() != 4 || !COMPOSER_CAPABILITIES.equals(shape.get(0)) || !COMPOSER_EVENT.equals(shape.get(3))) return null;
        String bus = shape.get(2);
        var code = instructions(method);
        boolean checks = false;
        var opens = new HashSet<String>();
        for (var i : code) {
            if (i.getOpcode() == Opcode.INSTANCE_OF && EDIT_ATTACHMENT_EVENT.equals(ref(i))) checks = true;
            var called = captionCall(i);
            if (captionStaticCall(i) && called != null && captionShape(called).contains(EDIT_ATTACHMENT_EVENT) && captionShape(called).contains(bus))
                opens.add(captionId(called));
        }
        if (!checks || opens.size() != 1 || mediaTargets(method).contains(0)) return null;
        return bus;
    }

    /** media_caption_chip: the handler in each class holding the composer's typed text. Mirrors MediaCaption.kt. */
    static List<Method> mediaCaptionChip(List<ClassDef> classes) {
        var byType = new HashMap<String, ClassDef>();
        for (var cls : classes) byType.put(cls.getType(), cls);
        var found = new ArrayList<Method>();
        for (var cls : classes) {
            if (!holdsTypedText(cls, byType)) continue;
            for (var m : cls.getMethods()) if (captionChipBus(m) != null) found.add(m);
        }
        return found;
    }

    /**
     * The batch send of the editor's result: an instance invoke() returning Object that makes a RemoveAttachmentEvent,
     * posts through one distinct static void (bus, ComposerEvent), hands the media to one distinct static void taking the
     * bus, two lists and a map, reads exactly one field of its own class of the bus's type and one of type List, and has
     * nothing branching onto its first instruction. Answers the bus's type, or null. Mirrors MediaCaption.kt's
     * mediaCaptionChipSendSite.
     */
    static String captionChipSendBus(Method method) {
        if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"invoke".equals(method.getName()) || !method.getParameterTypes().isEmpty() ||
            !"Ljava/lang/Object;".equals(method.getReturnType()) || method.getImplementation() == null) return null;
        var code = instructions(method);
        boolean removes = false;
        var posts = new LinkedHashMap<String, MethodReference>();
        for (var i : code) {
            if (i.getOpcode() == Opcode.NEW_INSTANCE && REMOVE_ATTACHMENT_EVENT.equals(ref(i))) removes = true;
            var called = captionCall(i);
            if (captionStaticCall(i) && called != null && "V".equals(called.getReturnType()) && captionShape(called).size() == 2 &&
                COMPOSER_EVENT.equals(captionShape(called).get(1))) posts.put(captionId(called), called);
        }
        if (!removes || posts.size() != 1) return null;
        String bus = captionShape(posts.values().iterator().next()).get(0);
        var sends = new HashSet<String>();
        var busFields = new HashSet<String>();
        var mediaFields = new HashSet<String>();
        for (var i : code) {
            var called = captionCall(i);
            if (captionStaticCall(i) && called != null && "V".equals(called.getReturnType())) {
                var shape = captionShape(called);
                if (shape.contains(bus) && shape.contains("Ljava/util/Map;") && shape.stream().filter("Ljava/util/List;"::equals).count() >= 2)
                    sends.add(captionId(called));
            }
            if (i.getOpcode() == Opcode.IGET_OBJECT && i instanceof ReferenceInstruction r && r.getReference() instanceof FieldReference f &&
                f.getDefiningClass().equals(method.getDefiningClass())) {
                String id = f.getDefiningClass() + "->" + f.getName() + ":" + f.getType();
                if (f.getType().equals(bus)) busFields.add(id);
                if (f.getType().equals("Ljava/util/List;")) mediaFields.add(id);
            }
        }
        if (sends.size() != 1 || busFields.size() != 1 || mediaFields.size() != 1 || mediaTargets(method).contains(0)) return null;
        return bus;
    }

    /**
     * media_caption_chip_send: the batch send on the bus of a handler media_caption_chip found, in a build whose
     * SendTextEvent has the constructor the helper calls. Mirrors MediaCaption.kt.
     */
    static List<Method> mediaCaptionChipSend(List<ClassDef> classes, List<Method> chips) {
        var buses = new HashSet<String>();
        for (var m : chips) { String bus = captionChipBus(m); if (bus != null) buses.add(bus); }
        var found = new ArrayList<Method>();
        if (buses.isEmpty()) return found;
        boolean constructor = false;
        for (var cls : classes) {
            if (!cls.getType().equals(SEND_TEXT_EVENT)) continue;
            for (var m : cls.getMethods()) if ((SEND_TEXT_EVENT + "->" + m.getName() + "(" + m.getParameterTypes().stream().map(Object::toString)
                .collect(Collectors.joining()) + ")" + m.getReturnType()).equals(SEND_TEXT_EVENT_INIT)) constructor = true;
        }
        if (!constructor) return found;
        for (var cls : classes) for (var m : cls.getMethods())
            if ("invoke".equals(m.getName()) && buses.contains(captionChipSendBus(m))) found.add(m);
        return found;
    }

    static boolean mediaWrites(Instruction i, int r) {
        return writes(i, r);
    }
    static boolean mediaOp(List<Instruction> c, int at, Opcode op) { return at < c.size() && c.get(at).getOpcode() == op; }
    static boolean mediaCall(List<Instruction> c, int at, String id, Integer... args) {
        return mediaOp(c, at, Opcode.INVOKE_VIRTUAL) && id.equals(ref(c.get(at))) && bubbleArgs(c.get(at)).equals(List.of(args));
    }
    static boolean mediaLiteral(List<Instruction> c, int at, int r) {
        return mediaOp(c, at, Opcode.CONST_16) && register(c.get(at)) == r && c.get(at) instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == 0x2000;
    }
    static boolean mediaNull(List<Instruction> c, int at, int r, int target) {
        return mediaOp(c, at, Opcode.IF_EQZ) && register(c.get(at)) == r && mediaTarget(c, at) == target;
    }
    static boolean mediaResult(List<Instruction> c, int at, String type, int r) {
        return at > 0 && mediaOp(c, at, Opcode.MOVE_RESULT_OBJECT) && register(c.get(at)) == r &&
            c.get(at - 1).getOpcode().name().startsWith("INVOKE") && c.get(at - 1) instanceof ReferenceInstruction ri &&
            ri.getReference() instanceof MethodReference mr && mr.getReturnType().equals(type);
    }
    static boolean mediaWindow(List<Instruction> c, int at, String owner, int source, int result, int target) {
        return mediaCall(c, at, owner + "->getWindow()" + WINDOW, source) && mediaOp(c, at + 1, Opcode.MOVE_RESULT_OBJECT) &&
            register(c.get(at + 1)) == result && mediaNull(c, at + 2, result, target);
    }
    /** The viewer's onCreateDialog override by its signature, as in NativeMediaControls.kt: each 591 build group names it its own way. */
    static boolean ephemeralDialog(Method m) {
        return EPHEMERAL_VIEWER.equals(m.getDefiningClass()) && bubbleParameters(m).equals(List.of("Landroid/os/Bundle;")) && "Landroid/app/Dialog;".equals(m.getReturnType());
    }

    /**
     * Mirrors NativeMediaControls.kt. No lifecycle body is eligible for an entry return, and no try block may cover a
     * guarded prefix: the Ephemeral viewer's bodies have none, and the Quicksnap viewer's all start past its site.
     */
    static List<Integer> screenshotViewerSites(Method method) {
        if (!Set.of(EPHEMERAL_VIEWER, QUICKSNAP_VIEWER).contains(method.getDefiningClass())) return quicksnapHelperSites(method);
        var impl = method.getImplementation(); var c = instructions(method); var p = bubbleParameters(method);
        if (impl == null || AccessFlags.STATIC.isSet(method.getAccessFlags())) return List.of();
        List<Integer> sites; boolean valid, resume = false, hoisted = false; int reentry = -1, reentrySource = -1;
        if (ephemeralDialog(method)) {
            sites = List.of(9);
            valid = impl.getTryBlocks().isEmpty() && impl.getRegisterCount() == 5 && c.size() == 15 && mediaResult(c, 4, "Landroid/app/Dialog;", 2) &&
                mediaWindow(c, 5, "Landroid/app/Dialog;", 2, 1, 10) && mediaLiteral(c, 8, 0) && mediaCall(c, 9, SET_FLAGS, 1, 0, 0);
        } else if (method.getDefiningClass().equals(EPHEMERAL_VIEWER) && method.getName().equals("onResume") && p.isEmpty() && method.getReturnType().equals("V")) {
            // 591's tail also names the screenshot observer: 52 instructions in 6 registers (590 had 47 in 5).
            sites = List.of(15, 22); resume = true;
            valid = impl.getTryBlocks().isEmpty() && impl.getRegisterCount() == 6 && c.size() == 52 && mediaResult(c, 9, "Landroid/app/Activity;", 0) && mediaLiteral(c, 10, 1) &&
                mediaNull(c, 11, 0, 16) && mediaWindow(c, 12, "Landroid/app/Activity;", 0, 0, 16) && mediaCall(c, 15, SET_FLAGS, 0, 1, 1) &&
                mediaOp(c, 16, Opcode.INVOKE_VIRTUAL) && bubbleArgs(c.get(16)).equals(List.of(5)) &&
                c.get(16) instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference mr && mr.getReturnType().equals("Landroid/app/Dialog;") &&
                mediaOp(c, 17, Opcode.MOVE_RESULT_OBJECT) && register(c.get(17)) == 0 && mediaNull(c, 18, 0, 23) &&
                mediaWindow(c, 19, "Landroid/app/Dialog;", 0, 0, 23) && mediaCall(c, 22, SET_FLAGS, 0, 1, 1);
            if (valid) for (int i = 11; i <= 22; i++) if (mediaWrites(c.get(i), 1)) valid = false;
        } else if (method.getDefiningClass().equals(QUICKSNAP_VIEWER) && method.getName().equals("onCreateView") &&
                p.equals(List.of("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;")) && method.getReturnType().equals("Landroid/view/View;")) {
            // The one addFlags call is the site, as in NativeMediaControls.kt. 586's body has try blocks, all past it.
            var adds = new ArrayList<Integer>();
            for (int i = 0; i < c.size(); i++) if (ADD_FLAGS.equals(ref(c.get(i)))) adds.add(i);
            if (adds.size() != 1 || adds.getFirst() < 6) return List.of();
            int site = adds.getFirst();
            sites = List.of(site);
            int prefixEnd = 0;
            for (int i = 0; i <= site; i++) prefixEnd += c.get(i).getCodeUnits();
            boolean covered = false;
            for (var block : impl.getTryBlocks()) if (block.getStartCodeAddress() < prefixEnd) covered = true;
            // 587's session check between the window and its null check, with a missing dialog's tail jumping back to it
            int tail = site >= 9 ? mediaTarget(c, site - 8) : -1;
            hoisted = site >= 9 && tail > site && tail + 1 < c.size() && mediaResult(c, site - 9, "Landroid/app/Dialog;", 0) && mediaNull(c, site - 8, 0, tail) &&
                mediaCall(c, site - 7, "Landroid/app/Dialog;->getWindow()" + WINDOW, 0) && mediaResult(c, site - 6, WINDOW, 1) &&
                mediaNull(c, site - 2, 1, site + 1) && mediaOp(c, tail, Opcode.CONST_4) && register(c.get(tail)) == 1 &&
                c.get(tail) instanceof NarrowLiteralInstruction zero && zero.getNarrowLiteral() == 0 &&
                Set.of(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32).contains(c.get(tail + 1).getOpcode()) && mediaTarget(c, tail + 1) == site - 5;
            if (hoisted) for (int i = site - 5; i <= site - 3; i++) {
                var op = c.get(i).getOpcode();
                if (mediaWrites(c.get(i), 1) || c.get(i) instanceof OffsetInstruction || op == Opcode.THROW || op.name().startsWith("RETURN")) hoisted = false;
            }
            if (hoisted) { reentry = site - 5; reentrySource = tail + 1; }
            valid = !covered && QUICKSNAP_FRAMES.contains(impl.getRegisterCount()) && (hoisted || mediaResult(c, site - 6, "Landroid/app/Dialog;", 0) &&
                mediaNull(c, site - 5, 0, site + 1) && mediaWindow(c, site - 4, "Landroid/app/Dialog;", 0, 1, site + 1)) &&
                mediaLiteral(c, site - 1, 0) && mediaCall(c, site, ADD_FLAGS, 1, 0);
        } else return List.of();
        var setters = new ArrayList<Integer>();
        for (int i = 0; i < c.size(); i++) if (ref(c.get(i)) != null && Set.of(SET_FLAGS, ADD_FLAGS, WINDOW + "->clearFlags(I)V").contains(ref(c.get(i)))) setters.add(i);
        if (!valid || !setters.equals(sites)) return List.of();
        if (resume && c.stream().anyMatch(i -> i.getOpcode().name().contains("SWITCH") || i.getOpcode().name().contains("PAYLOAD"))) return List.of();
        if (hoisted && c.stream().anyMatch(i -> i.getOpcode().name().contains("SWITCH") || i.getOpcode().name().contains("PAYLOAD"))) return List.of();
        if (hoisted && mediaTargets(method, false).contains(reentry)) return List.of();
        for (int t : mediaTargets(method)) if (t >= 1 && t <= sites.getLast() && (!resume || t != 16) && t != reentry) return List.of();
        if (resume) for (int i = 0; i < c.size(); i++) if (i != 11 && i != 14 && c.get(i) instanceof OffsetInstruction && mediaTarget(c, i) == 16) return List.of();
        if (hoisted) for (int i = 0; i < c.size(); i++) if (i != reentrySource && c.get(i) instanceof OffsetInstruction && mediaTarget(c, i) == reentry) return List.of();
        return sites;
    }

    static final String CLEAR_FLAGS = WINDOW + "->clearFlags(I)V";
    static final List<String> QUICKSNAP_SECURE_PARAMS = List.of(WINDOW, "Lcom/facebook/auth/usersession/FbUserSession;", "Z");

    /**
     * The Quicksnap viewer hands its dialog's window to a helper with yes, and has no window flag call of its own: the
     * helper's id, when the viewer makes that one call on the window Dialog.getWindow() gave it and a yes every path
     * sets, or null. Mirrors quicksnapSecureHelper in NativeMediaControls.kt.
     */
    static String quicksnapSecureHelper(Method viewer) {
        var c = instructions(viewer);
        int call = -1;
        for (int i = 0; i < c.size(); i++) {
            var r = ref(c.get(i));
            if (r != null && Set.of(SET_FLAGS, ADD_FLAGS, CLEAR_FLAGS).contains(r)) return null;
            if (c.get(i) instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference m && "V".equals(m.getReturnType()) &&
                refParams(m).equals(QUICKSNAP_SECURE_PARAMS)) {
                if (call >= 0) return null;
                call = i;
            }
        }
        if (call < 0 || c.get(call).getOpcode() != Opcode.INVOKE_VIRTUAL) return null;
        var args = bubbleArgs(c.get(call));
        if (args.size() != 4) return null;
        var windows = definitionsAt(viewer, call, args.get(1));
        var yeses = definitionsAt(viewer, call, args.get(3));
        if (windows == null || yeses == null || windows.isEmpty() || yeses.isEmpty()) return null;
        // A missing dialog's tail hands the helper a null window, which the helper checks first.
        boolean fromDialog = false;
        for (int w : windows) {
            boolean dialog = w >= 1 && c.get(w).getOpcode() == Opcode.MOVE_RESULT_OBJECT && ("Landroid/app/Dialog;->getWindow()" + WINDOW).equals(ref(c.get(w - 1)));
            // armeabi-v7a asks a static helper given the viewer for it (Sqw.A0C: the dialog's window, or null without a dialog).
            boolean helper = w >= 1 && c.get(w).getOpcode() == Opcode.MOVE_RESULT_OBJECT && c.get(w - 1).getOpcode() == Opcode.INVOKE_STATIC &&
                c.get(w - 1) instanceof ReferenceInstruction hr && hr.getReference() instanceof MethodReference hm && WINDOW.equals(hm.getReturnType()) &&
                hm.getParameterTypes().size() == 1 && bubbleArgs(c.get(w - 1)).size() == 1 && holdsViewer(viewer, c, w - 1, bubbleArgs(c.get(w - 1)).get(0));
            boolean none = w >= 0 && c.get(w).getOpcode() == Opcode.CONST_4 && ((NarrowLiteralInstruction) c.get(w)).getNarrowLiteral() == 0;
            if (!dialog && !helper && !none) return null;
            fromDialog |= dialog || helper;
        }
        if (!fromDialog) return null;
        for (int y : yeses)
            if (y < 0 || c.get(y).getOpcode() != Opcode.CONST_4 || ((NarrowLiteralInstruction) c.get(y)).getNarrowLiteral() != 1) return null;
        return ref(c.get(call));
    }

    /** Mirrors holdsViewer in NativeMediaControls.kt: this, read where the call is or through the one copy the body made of it. */
    static boolean holdsViewer(Method viewer, List<Instruction> c, int at, int register) {
        int self = parameterRegister(viewer, 0);
        var defs = definitionsAt(viewer, at, register);
        if (defs == null) return false;
        if (register == self) return defs.equals(Set.of(-1));
        if (defs.size() != 1 || defs.iterator().next() < 0) return false;
        int copy = defs.iterator().next();
        return Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16).contains(c.get(copy).getOpcode()) &&
            ((TwoRegisterInstruction) c.get(copy)).getRegisterB() == self && Set.of(-1).equals(definitionsAt(viewer, copy, self));
    }

    /** The helper's addFlags site, the one between its flag constant and its clearFlags for no, or none. */
    static List<Integer> quicksnapHelperSites(Method m) {
        var impl = m.getImplementation();
        if (impl == null || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"V".equals(m.getReturnType()) ||
            !bubbleParameters(m).equals(QUICKSNAP_SECURE_PARAMS) || !impl.getTryBlocks().isEmpty()) return List.of();
        var c = instructions(m);
        int window = parameterRegister(m, 1), yes = parameterRegister(m, 3), site = -1;
        var setters = new ArrayList<Integer>();
        for (int i = 0; i < c.size(); i++) {
            var r = ref(c.get(i));
            if (r != null && Set.of(SET_FLAGS, ADD_FLAGS, CLEAR_FLAGS).contains(r)) setters.add(i);
            if (ADD_FLAGS.equals(r)) { if (site >= 0) return List.of(); site = i; }
            if (mediaWrites(c.get(i), window)) return List.of();
        }
        if (site < 2 || site + 4 != c.size() || !setters.equals(List.of(site, site + 2))) return List.of();
        int flag = register(c.get(site - 2));
        if (!mediaLiteral(c, site - 2, flag) || !mediaNull(c, site - 1, yes, site + 2) || !mediaCall(c, site, ADD_FLAGS, window, flag) ||
            !mediaOp(c, site + 1, Opcode.RETURN_VOID) || !mediaCall(c, site + 2, CLEAR_FLAGS, window, flag) || !mediaOp(c, site + 3, Opcode.RETURN_VOID)) return List.of();
        for (int t : mediaTargets(m)) if (t >= 1 && t <= site) return List.of();
        return List.of(site);
    }

    /**
     * Every upload entry point. Analytics2UploadService inherits its two from an obfuscated job service base, which
     * counts only while it's abstract, extends JobService directly and has no other subclass.
     */
    static final String MONTAGE_PARAMS = "Lcom/facebook/messaging/montage/composer/model/MontageComposerFragmentParams;";
    static final String NAVIGATION_TRIGGER = "Lcom/facebook/messaging/send/trigger/NavigationTrigger;";
    static final String MONTAGE_ACTIVITY = "Lcom/facebook/messaging/montage/composer/MontageComposerActivity;";

    static boolean hasLiteral(Method m, int value) {
        for (var i : m.getImplementation().getInstructions())
            if (i instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == value) return true;
        return false;
    }

    static boolean isFragmentStart(MethodReference mr) {
        return "Z".equals(mr.getReturnType()) && List.of("Landroid/content/Intent;", "Landroidx/fragment/app/Fragment;", "I")
            .equals(mr.getParameterTypes().stream().map(Object::toString).toList());
    }

    static Set<String> stringsOf(Method m) {
        var strings = new HashSet<String>();
        for (var i : m.getImplementation().getInstructions())
            if (i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference sr) strings.add(sr.getString());
        return strings;
    }

    static boolean isCameraClass(Instruction i) {
        return i.getOpcode() == Opcode.CONST_CLASS && ((ReferenceInstruction) i).getReference() instanceof TypeReference t &&
            MONTAGE_ACTIVITY.equals(t.getType());
    }

    /** The static factory Messenger 583's chat screen gets its camera launcher from. Mirrors SystemCamera.kt. */
    static boolean isChatCameraFactory(Method m) {
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getParameterTypes().isEmpty() ||
            !"Landroid/content/Context;".equals(m.getParameterTypes().get(0).toString())) return false;
        var strings = stringsOf(m);
        boolean cameraClass = false;
        for (var i : m.getImplementation().getInstructions()) if (isCameraClass(i)) cameraClass = true;
        return strings.contains("fragment_params") && strings.contains("trigger2") && hasLiteral(m, 7376) && cameraClass;
    }

    /** What the factory's builder returns right after it's handed the camera screen's class. */
    static String chatCameraLauncherType(Method factory) {
        var code = new ArrayList<Instruction>();
        factory.getImplementation().getInstructions().forEach(code::add);
        int at = -1;
        for (int i = 0; i < code.size(); i++) if (isCameraClass(code.get(i))) { at = i; break; }
        if (at < 0 || at + 1 >= code.size() || code.get(at + 1).getOpcode() != Opcode.IPUT_OBJECT) return null;
        var builder = ((FieldReference) ((ReferenceInstruction) code.get(at + 1)).getReference()).getDefiningClass();
        for (int i = at + 2; i < code.size(); i++)
            if (code.get(i).getOpcode() == Opcode.INVOKE_VIRTUAL && ((ReferenceInstruction) code.get(i)).getReference() instanceof MethodReference mr &&
                builder.equals(mr.getDefiningClass())) return mr.getReturnType();
        return null;
    }

    /**
     * The check Messenger 583's chat runs on where a picked photo comes from, answering Boolean, or 587's callee that
     * holds its body and answers the reverse as Z. Mirrors SystemCamera.kt.
     */
    static boolean isThirdPartyUriCheck(Method m) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !Set.of("Ljava/lang/Boolean;", "Z").contains(m.getReturnType()) ||
            !List.of("Landroid/content/Context;", "Landroid/net/Uri;").equals(m.getParameterTypes().stream().map(Object::toString).toList())) return false;
        var strings = stringsOf(m);
        return strings.contains("Unable to get providerInfo for authority ") && strings.contains("content");
    }

    /** The open that refuses a picked photo whose file Messenger itself owns. Mirrors SystemCamera.kt. */
    static boolean isInternalFileOpen(Method m) {
        return AccessFlags.STATIC.isSet(m.getAccessFlags()) && "Landroid/content/res/AssetFileDescriptor;".equals(m.getReturnType()) &&
            List.of("Landroid/content/Context;", "Landroid/net/Uri;").equals(m.getParameterTypes().stream().map(Object::toString).toList()) &&
            stringsOf(m).contains("Attempted to retrieve internal file.");
    }

    static boolean isLauncherStart(Method m) {
        if (!"Z".equals(m.getReturnType()) || AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getParameterTypes().size() != 2 ||
            !"Landroid/os/Bundle;".equals(m.getParameterTypes().get(0).toString()) ||
            !m.getParameterTypes().get(1).toString().startsWith("L") || !stringsOf(m).contains("ActivityLauncher")) return false;
        for (var i : m.getImplementation().getInstructions())
            if (i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference mr && isFragmentStart(mr)) return true;
        return false;
    }

    static boolean isLauncherCall(MethodReference mr) {
        return "Z".equals(mr.getReturnType()) && mr.getParameterTypes().size() == 2 &&
            "Landroid/os/Bundle;".equals(mr.getParameterTypes().get(0).toString()) && mr.getParameterTypes().get(1).toString().startsWith("L");
    }

    /**
     * The launcher interface a capture handler starts the camera through, or null. An instance method that casts its event to
     * ActivateCameraEvent, or (as in 586) the static helper both dispatchers hand the cast event to, that makes exactly one
     * launcher call. Mirrors SystemCamera.kt captureLauncherType.
     */
    static String captureLauncherType(Method m) {
        if (!"V".equals(m.getReturnType())) return null;
        // The helper takes the event first (586), or second right after the capabilities (590).
        var types = m.getParameterTypes().stream().map(Object::toString).toList();
        String event = "Lcom/facebook/xapp/messaging/composer/camera/event/ActivateCameraEvent;";
        boolean casts = AccessFlags.STATIC.isSet(m.getAccessFlags()) && !types.isEmpty() && (event.equals(types.get(0)) ||
            (types.size() > 1 && COMPOSER_CAPABILITIES.equals(types.get(0)) && event.equals(types.get(1))));
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && !casts) return null;
        var calls = new ArrayList<MethodReference>();
        for (var i : m.getImplementation().getInstructions()) {
            if (i.getOpcode() == Opcode.CHECK_CAST && ((ReferenceInstruction) i).getReference() instanceof TypeReference t &&
                "Lcom/facebook/xapp/messaging/composer/camera/event/ActivateCameraEvent;".equals(t.getType())) casts = true;
            if (i.getOpcode() == Opcode.INVOKE_INTERFACE && ((ReferenceInstruction) i).getReference() instanceof MethodReference mr && isLauncherCall(mr)) calls.add(mr);
        }
        return casts && calls.size() == 1 ? calls.get(0).getDefiningClass() : null;
    }

    /**
     * system_camera: the chat composer's camera listener, which builds MontageComposerActivity's intent and starts it
     * with request code 7377. Counted only while exactly one chat fragment also reads a photo picked in another app
     * (request code 1112), the path the switch hands the phone camera's photo to. While that reader also reads 7376, the
     * code Messenger 583's chat screen starts its camera with, the chat camera's factory, its launcher's start and the
     * chat's checks on where a picked photo comes from and who owns its file count too.
     */
    static List<Method> systemCameraLaunches(List<ClassDef> classes) {
        var launches = new ArrayList<Method>();
        var factories = new ArrayList<Method>();
        var captures = new ArrayList<Method>();
        var starts = new ArrayList<Method>();
        var checks = new ArrayList<Method>();
        int readers = 0;
        boolean readsChatCamera = false;
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (m.getImplementation() == null) continue;
            var params = new ArrayList<String>();
            for (var t : m.getParameterTypes()) params.add(t.toString());
            var strings = new HashSet<String>();
            boolean buildsIntent = false;
            for (var i : m.getImplementation().getInstructions()) {
                if (!(i instanceof ReferenceInstruction r)) continue;
                if (r.getReference() instanceof StringReference sr) strings.add(sr.getString());
                if (r.getReference() instanceof MethodReference mr && MONTAGE_ACTIVITY.equals(mr.getDefiningClass()) &&
                    "Landroid/content/Intent;".equals(mr.getReturnType()) &&
                    List.of("Landroid/content/Context;", MONTAGE_PARAMS, NAVIGATION_TRIGGER).equals(mr.getParameterTypes().stream().map(Object::toString).toList()))
                    buildsIntent = true;
            }
            if ("onActivityResult".equals(m.getName()) && "V".equals(m.getReturnType()) && params.equals(List.of("I", "I", "Landroid/content/Intent;")) &&
                hasLiteral(m, 7377) && hasLiteral(m, 1112) && strings.contains("ComposeFragment:externalMediaGalleryActivityResultNullData") &&
                strings.contains("ComposeFragment:montageMessageActivityResultNullData")) {
                readers++;
                readsChatCamera = hasLiteral(m, 7376);
            }
            if ("V".equals(m.getReturnType()) && params.equals(List.of(MONTAGE_PARAMS, NAVIGATION_TRIGGER)) &&
                !AccessFlags.STATIC.isSet(m.getAccessFlags()) && buildsIntent && hasLiteral(m, 7377)) launches.add(m);
            if (isChatCameraFactory(m)) factories.add(m);
            if (captureLauncherType(m) != null) captures.add(m);
            if (isLauncherStart(m)) starts.add(m);
            if (isThirdPartyUriCheck(m) || isInternalFileOpen(m)) checks.add(m);
        }
        if (readers != 1) return List.of();
        if (!readsChatCamera) return launches;
        launches.addAll(factories);
        var launcherInterface = factories.size() == 1 ? factories.get(0).getReturnType() : null;
        for (var m : captures) if (captureLauncherType(m).equals(launcherInterface)) launches.add(m);
        var launcher = factories.size() == 1 ? chatCameraLauncherType(factories.get(0)) : null;
        for (var m : starts) if (m.getDefiningClass().equals(launcher)) launches.add(m);
        launches.addAll(checks);
        return launches;
    }

    static final String ACTIVATE_GALLERY = "Lcom/facebook/xapp/messaging/composer/gallery/event/ActivateGalleryEvent;";
    static final String EDIT_GALLERY_ITEM = "Lcom/facebook/xapp/messaging/composer/gallery/event/EditGalleryItemEvent;";

    static String dotted(String type) {
        return type.substring(1, type.length() - 1).replace('/', '.');
    }

    static String packageOf(String type) {
        int slash = type.lastIndexOf('/');
        return slash < 0 ? "" : type.substring(0, slash);
    }

    static boolean isComposerResult(Method m) {
        if (!"onActivityResult".equals(m.getName()) || !"V".equals(m.getReturnType()) ||
            !List.of("I", "I", "Landroid/content/Intent;").equals(m.getParameterTypes().stream().map(Object::toString).toList())) return false;
        var strings = stringsOf(m);
        return hasLiteral(m, 7377) && hasLiteral(m, 1112) && strings.contains("ComposeFragment:externalMediaGalleryActivityResultNullData") &&
            strings.contains("ComposeFragment:montageMessageActivityResultNullData");
    }

    static final String COMPOSER_EVENT = "Lcom/facebook/xapp/messaging/composer/event/ComposerEvent;";

    /** The older handler given the composer, the event and its class name, or the composer plugin given the event. Mirrors galleryHandlerKind. */
    static String galleryHandlerKind(Method m) {
        var params = m.getParameterTypes().stream().map(Object::toString).toList();
        if (params.size() == 3 && "Ljava/lang/String;".equals(params.get(2))) return "by name";
        if (params.size() == 4 && COMPOSER_EVENT.equals(params.get(3))) return "plugin";
        return null;
    }

    static boolean typeIs(Instruction i, Opcode opcode, String type) {
        return i.getOpcode() == opcode && i instanceof ReferenceInstruction r && r.getReference() instanceof TypeReference t && type.equals(t.getType());
    }

    /** A chat composer event handler, opening Messenger's gallery and its editor by event name or class. Mirrors ExternalGallery.kt. */
    static boolean isGalleryHandler(Method m, Map<String, Map<Integer, String>> tables) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"V".equals(m.getReturnType())) return false;
        var kind = galleryHandlerKind(m);
        if ("by name".equals(kind)) {
            var strings = new HashSet<>(stringsOf(m));
            strings.addAll(tableStrings(instructions(m), tables));
            if (!strings.contains(dotted(ACTIVATE_GALLERY)) || !strings.contains(dotted(EDIT_GALLERY_ITEM))) return false;
        } else if ("plugin".equals(kind)) {
            for (var event : List.of(ACTIVATE_GALLERY, EDIT_GALLERY_ITEM)) {
                boolean checked = false;
                for (var i : m.getImplementation().getInstructions()) if (typeIs(i, Opcode.INSTANCE_OF, event)) checked = true;
                if (!checked) return false;
            }
        } else return false;
        int casts = 0;
        for (var i : m.getImplementation().getInstructions()) if (typeIs(i, Opcode.CHECK_CAST, ACTIVATE_GALLERY)) casts++;
        return casts == 1;
    }

    static boolean implementsThrough(ClassDef cls, String iface, Map<String, ClassDef> byType) {
        for (int depth = 0; cls != null && depth < 16; depth++, cls = cls.getSuperclass() == null ? null : byType.get(cls.getSuperclass()))
            if (cls.getInterfaces().contains(iface)) return true;
        return false;
    }

    /** A class and the classes above it, as far as the dex has them. */
    static List<ClassDef> lineage(ClassDef cls, Map<String, ClassDef> byType) {
        var up = new ArrayList<ClassDef>();
        for (int depth = 0; cls != null && depth < 16; depth++, cls = cls.getSuperclass() == null ? null : byType.get(cls.getSuperclass())) up.add(cls);
        return up;
    }

    static boolean declaresStart(ClassDef cls, Method start) {
        var signature = start.getParameterTypes().stream().map(CharSequence::toString).toList();
        for (var m : cls.getMethods())
            if (m.getName().equals(start.getName()) && m.getReturnType().equals(start.getReturnType()) &&
                m.getParameterTypes().stream().map(CharSequence::toString).toList().equals(signature)) return true;
        return false;
    }

    /** The one concrete class that runs the launcher's own start, with nothing below it bringing another. Mirrors galleryTarget. */
    static ClassDef galleryTarget(List<ClassDef> classes, ClassDef launcher, Method start, Map<String, ClassDef> byType) {
        var below = new ArrayList<ClassDef>();
        for (var cls : classes)
            if (!cls.getType().equals(launcher.getType()) && lineage(cls, byType).stream().anyMatch(up -> up.getType().equals(launcher.getType()))) below.add(cls);
        // 584's launcher is abstract with two final subclasses that both inherit its start, so every object of it runs this start.
        if (below.stream().noneMatch(other -> declaresStart(other, start))) return launcher;
        var candidates = new ArrayList<ClassDef>(below);
        candidates.add(0, launcher);
        ClassDef target = null;
        for (var cls : candidates) {
            if (AccessFlags.ABSTRACT.isSet(cls.getAccessFlags())) continue;
            boolean runs = true;
            for (var up : lineage(cls, byType)) {
                if (up.getType().equals(launcher.getType())) break;
                if (declaresStart(up, start)) runs = false;
            }
            if (!runs) continue;
            boolean replaced = false;
            for (var other : below)
                if (declaresStart(other, start) && lineage(other, byType).stream().anyMatch(up -> up.getType().equals(cls.getType()))) replaced = true;
            if (replaced) continue;
            if (target != null) return null;
            target = cls;
        }
        return target;
    }

    /** The editor gets the launcher from its last parameter and starts it straight away. Mirrors startsFromProvider. */
    static boolean startsFromProvider(Method editor, String providerType, String start) {
        var code = instructions(editor);
        var params = editor.getParameterTypes();
        if (params.isEmpty() || !providerType.equals(params.get(params.size() - 1).toString())) return false;
        int provider = editor.getImplementation().getRegisterCount() - 1;
        int get = -1;
        for (int i = 0; i < code.size(); i++) {
            if (writesRegister(code.get(i), provider)) return false;
            if (code.get(i).getOpcode() == Opcode.INVOKE_INTERFACE && callArgs(code.get(i)).equals(List.of(provider)) &&
                (providerType + "->get()Ljava/lang/Object;").equals(ref(code.get(i)))) {
                if (get >= 0) return false;
                get = i;
            }
        }
        if (get < 0 || get + 2 >= code.size() || code.get(get + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return false;
        int launcher = ((OneRegisterInstruction) code.get(get + 1)).getRegisterA();
        var cast = code.get(get + 2);
        if (cast.getOpcode() != Opcode.CHECK_CAST || ((OneRegisterInstruction) cast).getRegisterA() != launcher ||
            !(((ReferenceInstruction) cast).getReference() instanceof TypeReference t) || !start.startsWith(t.getType() + "->")) return false;
        for (int i = get + 3; i < code.size(); i++) {
            var instruction = code.get(i);
            if (instruction.getOpcode() == Opcode.INVOKE_INTERFACE && start.equals(ref(instruction)))
                return !callArgs(instruction).isEmpty() && callArgs(instruction).get(0) == launcher;
            if (writesRegister(instruction, launcher) || instruction instanceof OffsetInstruction) return false;
        }
        return false;
    }

    /** The handler's field its Edit branch hands the editor, the chat camera launcher's provider. Mirrors galleryProvider. */
    static FieldReference galleryProvider(Method handler, String iface, Method start, Map<String, ClassDef> byType) {
        var code = instructions(handler);
        int e = -1;
        for (int i = 0; i < code.size(); i++)
            if ((code.get(i).getOpcode() == Opcode.INVOKE_STATIC || code.get(i).getOpcode() == Opcode.INVOKE_STATIC_RANGE) &&
                code.get(i) instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference mr && refParams(mr).contains(EDIT_GALLERY_ITEM)) {
                if (e >= 0) return null;
                e = i;
            }
        if (e < 0) return null;
        var edit = (MethodReference) ((ReferenceInstruction) code.get(e)).getReference();
        var editParams = refParams(edit);
        var args = callArgs(code.get(e));
        if (editParams.isEmpty() || args.isEmpty()) return null;
        String providerType = editParams.get(editParams.size() - 1);
        int provider = args.get(args.size() - 1);
        int load = -1;
        for (int i = e - 1; i >= 0 && load < 0; i--) if (writesRegister(code.get(i), provider)) load = i;
        // 586 reads the field into another register and moves it into the call's range, so plain moves are followed.
        for (int hops = 0; load >= 0 && hops < 4 && Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
            .contains(code.get(load).getOpcode()); hops++) {
            int from = ((TwoRegisterInstruction) code.get(load)).getRegisterB(), at = load;
            load = -1;
            for (int i = at - 1; i >= 0 && load < 0; i--) if (writesRegister(code.get(i), from)) load = i;
        }
        if (load < 0 || code.get(load).getOpcode() != Opcode.IGET_OBJECT ||
            !(((ReferenceInstruction) code.get(load)).getReference() instanceof FieldReference field)) return null;
        if (!field.getDefiningClass().equals(handler.getDefiningClass()) || !field.getType().equals(providerType)) return null;
        var edges = edges(handler);
        if (edges == null) return null;
        // Branches may run between the read and the call, but only the read leads in: no catch, no switch case, and no
        // branch from outside lands there.
        for (var edge : edges) {
            if (edge[1] <= load || edge[1] > e) continue;
            var from = edge[0] < 0 ? null : code.get(edge[0]).getOpcode();
            if (from == null || from == Opcode.PACKED_SWITCH || from == Opcode.SPARSE_SWITCH || edge[0] < load || edge[0] >= e) return null;
        }
        var home = byType.get(handler.getDefiningClass());
        if (home == null) return null;
        int fields = 0;
        for (var f : home.getFields())
            if (f.getName().equals(field.getName()) && f.getType().equals(field.getType()) && !AccessFlags.STATIC.isSet(f.getAccessFlags())) fields++;
        if (fields != 1) return null;
        var editorClass = byType.get(edit.getDefiningClass());
        if (editorClass == null) return null;
        Method editor = null;
        for (var m : editorClass.getMethods()) if (hookId(m).equals(edit.toString())) {
            if (editor != null) return null;
            editor = m;
        }
        if (editor == null || editor.getImplementation() == null) return null;
        var startParams = new StringBuilder();
        for (var type : start.getParameterTypes()) startParams.append(type);
        return startsFromProvider(editor, providerType, iface + "->" + start.getName() + "(" + startParams + ")Z") ? field : null;
    }

    static final String ACTIVITY_RESULT_EVENT = "Lcom/facebook/xapp/messaging/composer/activity/event/ActivityResultEvent;";

    /** The p-number of the method's one parameter of this type, or -1 when it has none or several. */
    static int onlyParameter(Method m, String type) {
        int at = -1, found = 0, words = AccessFlags.STATIC.isSet(m.getAccessFlags()) ? 0 : 1;
        for (var param : m.getParameterTypes()) {
            if (type.contentEquals(param)) { found++; at = words; }
            words += "J".contentEquals(param) || "D".contentEquals(param) ? 2 : 1;
        }
        return found == 1 ? at : -1;
    }

    /**
     * The chat's static handler for a photo picked in another app: handed one thread and one result event, it checks for
     * 1112 and reads the event's one intent field from that parameter, before anything writes over it. Mirrors
     * galleryItemsIntent in ExternalGallery.kt.
     */
    static boolean isGalleryItemsHandler(Method m, Map<String, ClassDef> byType) {
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"V".equals(m.getReturnType()) || m.getImplementation() == null ||
            onlyParameter(m, THREAD_KEY) < 0 || onlyParameter(m, ACTIVITY_RESULT_EVENT) < 0 || !hasLiteral(m, 1112)) return false;
        int event = galleryItemsRegister(m, ACTIVITY_RESULT_EVENT);
        var code = instructions(m);
        // 586's armv7 handler reuses the event's register for the coroutine's last argument once it's done with the event.
        // The hooks run before any of it, so that's fine while nothing from the reuse on branches or catches, and only
        // reads ahead of it count.
        int reused = code.size();
        for (int at = code.size() - 1; at >= 0; at--) if (writesRegister(code.get(at), event)) reused = at;
        if (reused < code.size() && (!m.getImplementation().getTryBlocks().isEmpty() ||
            code.subList(reused, code.size()).stream().anyMatch(i -> i instanceof OffsetInstruction))) return false;
        var intents = new LinkedHashMap<String, FieldReference>();
        for (int at = 0; at < code.size(); at++) {
            var i = code.get(at);
            if (i.getOpcode() != Opcode.IGET_OBJECT || ((TwoRegisterInstruction) i).getRegisterB() != event) continue;
            if (at > reused) return false;
            if (((ReferenceInstruction) i).getReference() instanceof FieldReference f && ACTIVITY_RESULT_EVENT.equals(f.getDefiningClass()) &&
                "Landroid/content/Intent;".equals(f.getType())) intents.put(f.toString(), f);
        }
        if (intents.size() != 1) return false;
        var intent = intents.values().iterator().next();
        var eventClass = byType.get(ACTIVITY_RESULT_EVENT);
        if (eventClass == null) return false;
        int fields = 0;
        for (var field : eventClass.getFields())
            if (field.getName().equals(intent.getName()) && field.getType().equals(intent.getType()) && !AccessFlags.STATIC.isSet(field.getAccessFlags())) fields++;
        return fields == 1;
    }

    /** The register that holds the static method's one parameter of this type. */
    static int galleryItemsRegister(Method m, String type) {
        int words = 0;
        for (var param : m.getParameterTypes()) words += "J".contentEquals(param) || "D".contentEquals(param) ? 2 : 1;
        return m.getImplementation().getRegisterCount() - words + onlyParameter(m, type);
    }

    /**
     * external_gallery: the chat's gallery event handlers (at most one of each kind, every one routing), the chat camera
     * launcher's start (the one way each handler's Edit branch reaches that launcher), the chat's result reader and its
     * one handler for a photo from another app, counted only while the reader is an instance method that reads the chat
     * camera's request code and the launcher is the camera switch's own. Mirrors findExternalGallery in ExternalGallery.kt.
     * Each gallery handler needs three locals for its scratch registers, and the photo handler's hook reaches its thread
     * and event with plain instructions, so both sit below v16.
     */
    static List<Method> externalGalleryHooks(List<ClassDef> classes, Map<String, Map<Integer, String>> tables) {
        var readers = new ArrayList<Method>();
        var factories = new ArrayList<Method>();
        var handlers = new ArrayList<Method>();
        var items = new ArrayList<Method>();
        var byType = new HashMap<String, ClassDef>();
        for (var cls : classes) byType.put(cls.getType(), cls);
        for (var cls : classes) {
            for (var m : cls.getMethods()) {
                if (m.getImplementation() == null) continue;
                if (isComposerResult(m)) readers.add(m);
                if (isChatCameraFactory(m)) factories.add(m);
                if (isGalleryHandler(m, tables)) handlers.add(m);
                if (isGalleryItemsHandler(m, byType)) items.add(m);
            }
        }
        if (readers.size() != 1 || !hasLiteral(readers.get(0), 7376) || AccessFlags.STATIC.isSet(readers.get(0).getAccessFlags()) ||
            factories.size() != 1 || handlers.isEmpty() || items.size() != 1) return List.of();
        if (galleryItemsRegister(items.get(0), THREAD_KEY) > 15 || galleryItemsRegister(items.get(0), ACTIVITY_RESULT_EVENT) > 15) return List.of();
        var kinds = new HashSet<String>();
        for (var handler : handlers) if (!kinds.add(galleryHandlerKind(handler))) return List.of();
        var factory = factories.get(0);
        String launcher = chatCameraLauncherType(factory);
        var launcherClass = launcher == null ? null : byType.get(launcher);
        if (launcherClass == null || !implementsThrough(launcherClass, factory.getReturnType(), byType)) return List.of();
        Method start = null;
        for (var m : launcherClass.getMethods()) if (m.getImplementation() != null && isLauncherStart(m)) {
            if (start != null) return List.of();
            start = m;
        }
        if (start == null) return List.of();
        // The hook has no host to hand the start, so it passes null, which only works while the start never reads it.
        for (var i : instructions(start)) if (mayRead(i, start.getImplementation().getRegisterCount() - 1)) return List.of();
        var target = galleryTarget(classes, launcherClass, start, byType);
        if (target == null) return List.of();
        for (var handler : handlers) {
            var provider = galleryProvider(handler, factory.getReturnType(), start, byType);
            var providerClass = provider == null ? null : byType.get(provider.getType());
            if (providerClass == null || !AccessFlags.INTERFACE.isSet(providerClass.getAccessFlags())) return List.of();
            String home = packageOf(handler.getDefiningClass());
            for (var cls : List.of(providerClass, launcherClass, target))
                if (!AccessFlags.PUBLIC.isSet(cls.getAccessFlags()) && !packageOf(cls.getType()).equals(home)) return List.of();
            if (AccessFlags.PRIVATE.isSet(start.getAccessFlags()) ||
                (!AccessFlags.PUBLIC.isSet(start.getAccessFlags()) && !packageOf(launcher).equals(home))) return List.of();
            int words = 1;
            for (var type : handler.getParameterTypes()) words += "J".contentEquals(type) || "D".contentEquals(type) ? 2 : 1;
            if (handler.getImplementation().getRegisterCount() - words < 3) return List.of();
        }
        var hooks = new ArrayList<Method>(handlers);
        hooks.add(start);
        hooks.add(readers.get(0));
        hooks.add(items.get(0));
        return hooks;
    }

    static final String MONTAGE_MODEL = "Lcom/facebook/messaging/montage/composer/model/";
    static final String EDITOR_BUILDER = MONTAGE_MODEL + "MontageComposerFragmentParams$Builder;";
    static final String EDITOR_PARAMS = MONTAGE_MODEL + "MontageComposerFragmentParams;";
    static final String CHAT_MEDIA = "Lcom/facebook/ui/media/attachments/model/MediaResource;";
    static final String INSERT_PREVIEW = "Lcom/facebook/xapp/messaging/composer/attachmentpreview/events/InsertAttachmentPreviewEvent;";
    static final String INSERT_PREVIEW_INIT = INSERT_PREVIEW + "-><init>(" + CHAT_MEDIA + "Ljava/util/List;)V";
    static final String ITEM_TYPE_CALL = "Landroid/content/Intent;->getType()Ljava/lang/String;";
    static final String INVOKE_SUSPEND = "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;";
    static final Set<Opcode> CHAT_RUN_ENDS = Set.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW);

    static boolean endsChatRun(Instruction i) {
        return i instanceof OffsetInstruction || CHAT_RUN_ENDS.contains(i.getOpcode());
    }

    static String typeOf(Instruction i) {
        return i instanceof ReferenceInstruction r && r.getReference() instanceof TypeReference t ? t.getType() : null;
    }

    /** The register that holds parameter p[n], counting this as p0 on an instance method. */
    static int parameterRegister(Method m, int n) {
        int words = AccessFlags.STATIC.isSet(m.getAccessFlags()) ? 0 : 1;
        for (var p : m.getParameterTypes()) words += "J".contentEquals(p) || "D".contentEquals(p) ? 2 : 1;
        return m.getImplementation().getRegisterCount() - words + n;
    }

    /** Where the gallery coroutine opens the editor with the item it copied, and the registers the hook there uses. */
    record GalleryChatSite(int at, int intent, int media, int chat, int params, String chatType, String unit) {}

    /**
     * The coroutine copies the picked item into a MediaResource (see copiedMedia) and builds the editor's params with it
     * right after, then opens the editor and returns Unit. The run into the copy, with no branch out and none landing inside, reads the
     * intent's type and casts the chat to one of the given types, and neither register changes after. All four registers
     * are locals below v16 and no try covers the builder. Mirrors galleryChatSite in GalleryToChat.kt.
     */
    static boolean opensEditor(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_STATIC || !(i instanceof ReferenceInstruction r) || !(r.getReference() instanceof MethodReference mr) ||
            !"V".equals(mr.getReturnType())) return false;
        var types = refParams(mr);
        return types.size() == 4 && EDITOR_PARAMS.equals(types.get(1)) && NAVIGATION_TRIGGER.equals(types.get(2)) && "I".equals(types.get(3));
    }

    static GalleryChatSite galleryChatSite(Method m, Set<String> chats) {
        if (m.getImplementation() == null) return null;
        var code = instructions(m);
        int at = -1;
        for (int i = 0; i < code.size(); i++)
            if (code.get(i).getOpcode() == Opcode.NEW_INSTANCE && EDITOR_BUILDER.equals(typeOf(code.get(i)))) {
                if (at >= 0) return null;
                at = i;
            }
        if (at < 0) return null;
        // 588 copies inside a try and its goto takes the copy on to the builder; the hook goes past the method's end there.
        int jump = -1;
        if (copiedMedia(code, at) < 0) {
            for (int i = 0; i < code.size(); i++)
                if (TRAY_GOTOS.contains(code.get(i).getOpcode()) && mediaTarget(code, i) == at && copiedMedia(code, i) >= 0) {
                    if (jump >= 0) return null;
                    jump = i;
                }
            if (jump < 0) return null;
            var last = code.get(code.size() - 1);
            if (!(last instanceof PayloadInstruction) && !CHAT_RUN_ENDS.contains(last.getOpcode()) && !TRAY_GOTOS.contains(last.getOpcode())) return null;
        }
        int copied = jump >= 0 ? jump : at;
        int media = copiedMedia(code, copied), params = register(code.get(at));
        if (media < 0) return null;
        // 590 forks on a flag between the builder and the editor and reaches the return through a goto. Mirrors galleryChatSite.
        int open = -1, straight = -1;
        for (int k = at + 1; k < code.size(); k++) {
            if (opensEditor(code.get(k))) { straight = k; break; }
            if (endsChatRun(code.get(k))) break;
        }
        if (straight >= 0) open = straight;
        else for (int k = at + 1; k < code.size(); k++) if (opensEditor(code.get(k))) {
            if (open >= 0) return null;
            open = k;
        }
        if (open < 0) return null;
        int back;
        if (straight >= 0) back = open + 1;
        else if (open + 1 < code.size() && TRAY_GOTOS.contains(code.get(open + 1).getOpcode())) back = mediaTarget(code, open + 1);
        else return null;
        if (back <= open || back + 1 >= code.size() || code.get(back).getOpcode() != Opcode.SGET_OBJECT || code.get(back + 1).getOpcode() != Opcode.RETURN_OBJECT ||
            register(code.get(back)) != register(code.get(back + 1))) return null;
        if (!(((ReferenceInstruction) code.get(back)).getReference() instanceof FieldReference unit) || !unit.getType().equals(unit.getDefiningClass())) return null;
        boolean stored = false;
        for (int i = at + 1; i < open; i++)
            if (code.get(i).getOpcode() == Opcode.IPUT_OBJECT && code.get(i) instanceof TwoRegisterInstruction put && put.getRegisterA() == media &&
                put.getRegisterB() == params && ((ReferenceInstruction) code.get(i)).getReference() instanceof FieldReference f &&
                EDITOR_BUILDER.equals(f.getDefiningClass()) && CHAT_MEDIA.equals(f.getType())) stored = true;
        if (!stored) return null;
        int start = copied - 2;
        while (start > 0 && !endsChatRun(code.get(start - 1))) start--;
        var landings = mediaTargets(m);
        for (int i = start + 1; i < copied; i++) if (landings.contains(i)) return null;
        if (jump >= 0 && landings.contains(jump)) return null;
        int typed = -1, cast = -1;
        for (int i = start; i < copied; i++) {
            if (code.get(i).getOpcode() == Opcode.INVOKE_VIRTUAL && ITEM_TYPE_CALL.equals(ref(code.get(i)))) {
                if (typed >= 0) return null;
                typed = i;
            }
            if (code.get(i).getOpcode() == Opcode.CHECK_CAST && chats.contains(typeOf(code.get(i)))) {
                if (cast >= 0) return null;
                cast = i;
            }
        }
        if (typed < 0 || cast < 0) return null;
        int intent = ((FiveRegisterInstruction) code.get(typed)).getRegisterC(), chat = register(code.get(cast));
        for (int i = typed + 1; i < copied; i++) if (writesRegister(code.get(i), intent)) return null;
        boolean reused = false;
        for (int i = cast + 1; i < copied; i++) if (writesRegister(code.get(i), chat)) reused = true;
        if (reused) {
            // 590 reuses the chat's register; the hook reads the chat again from the coroutine's field. Mirrors galleryChatSite.
            if (cast - 1 < start || code.get(cast - 1).getOpcode() != Opcode.IGET_OBJECT || !(code.get(cast - 1) instanceof TwoRegisterInstruction read) ||
                read.getRegisterA() != chat || !(((ReferenceInstruction) read).getReference() instanceof FieldReference field) ||
                !field.getDefiningClass().equals(m.getDefiningClass())) return null;
            int self = read.getRegisterB();
            for (int i = cast + 1; i < copied; i++) if (writesRegister(code.get(i), self)) return null;
            for (int i = cast; i < copied; i++)
                if (code.get(i).getOpcode() == Opcode.IPUT_OBJECT && ((ReferenceInstruction) code.get(i)).getReference() instanceof FieldReference f &&
                    f.toString().equals(field.toString())) return null;
            chat = self;
        }
        var registers = List.of(intent, media, chat, params);
        int locals = parameterRegister(m, 0);
        if (new HashSet<>(registers).size() != 4 || registers.stream().anyMatch(r -> r > 15) || List.of(intent, media, params).stream().anyMatch(r -> r >= locals)) return null;
        int address = 0;
        for (int i = 0; i < at; i++) address += code.get(i).getCodeUnits();
        for (var block : m.getImplementation().getTryBlocks())
            if (jump < 0 && address >= block.getStartCodeAddress() && address < block.getStartCodeAddress() + block.getCodeUnitCount()) return null;
        return new GalleryChatSite(at, intent, media, chat, params, typeOf(code.get(cast)), unit.toString());
    }

    /**
     * The register holding the item's MediaResource copy right before the builder at {@code at}, or -1: either a static
     * copy with one parameter and its move-result (586 arm64), or the copy's constructor inlined as new-instance,
     * invoke-direct with one argument and a move-object out of the new register (586 armv7).
     */
    static int copiedMedia(List<Instruction> code, int at) {
        if (at < 2) return -1;
        var copy = code.get(at - 2);
        if (code.get(at - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT)
            return (copy.getOpcode() == Opcode.INVOKE_STATIC || copy.getOpcode() == Opcode.INVOKE_STATIC_RANGE) &&
                copy instanceof ReferenceInstruction cr && cr.getReference() instanceof MethodReference copied &&
                copied.getParameterTypes().size() == 1 && CHAT_MEDIA.equals(copied.getReturnType()) ? register(code.get(at - 1)) : -1;
        if (at < 3 || code.get(at - 1).getOpcode() != Opcode.MOVE_OBJECT || code.get(at - 3).getOpcode() != Opcode.NEW_INSTANCE ||
            !CHAT_MEDIA.equals(typeOf(code.get(at - 3))) || copy.getOpcode() != Opcode.INVOKE_DIRECT ||
            !(copy instanceof FiveRegisterInstruction made) || made.getRegisterCount() != 2 ||
            !(((ReferenceInstruction) copy).getReference() instanceof MethodReference init) || !"<init>".equals(init.getName()) ||
            !CHAT_MEDIA.equals(init.getDefiningClass()) || init.getParameterTypes().size() != 1) return -1;
        var moved = (TwoRegisterInstruction) code.get(at - 1);
        int built = register(code.get(at - 3));
        return made.getRegisterC() == built && moved.getRegisterB() == built ? moved.getRegisterA() : -1;
    }

    static boolean publicStaticCall(String id, Map<String, ClassDef> byType) {
        var owner = byType.get(id.substring(0, id.indexOf("->")));
        if (owner == null) return false;
        Method found = null;
        for (var m : owner.getMethods()) if (hookId(m).equals(id)) {
            if (found != null) return false;
            found = m;
        }
        return found != null && AccessFlags.PUBLIC.isSet(owner.getAccessFlags()) && AccessFlags.PUBLIC.isSet(found.getAccessFlags()) &&
            AccessFlags.STATIC.isSet(found.getAccessFlags());
    }

    /** The chat's event dispatchers by the chat type they take, each the public static call right after a new tray insert. Mirrors chatDispatchers. */
    static Map<String, Set<String>> chatDispatchers(List<ClassDef> classes, Map<String, ClassDef> byType) {
        var found = new LinkedHashMap<String, Set<String>>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (m.getImplementation() == null) continue;
            var code = instructions(m);
            for (int i = 0; i + 1 < code.size(); i++) {
                if (code.get(i).getOpcode() != Opcode.INVOKE_DIRECT || !INSERT_PREVIEW_INIT.equals(ref(code.get(i)))) continue;
                var call = code.get(i + 1);
                if (call.getOpcode() != Opcode.INVOKE_STATIC || !(((ReferenceInstruction) call).getReference() instanceof MethodReference mr)) continue;
                var types = refParams(mr);
                if (!"V".equals(mr.getReturnType()) || types.size() != 2 || !COMPOSER_EVENT.equals(types.get(1)) ||
                    ((FiveRegisterInstruction) call).getRegisterD() != ((FiveRegisterInstruction) code.get(i)).getRegisterC()) continue;
                found.computeIfAbsent(types.get(0), k -> new LinkedHashSet<>()).add(mr.toString());
            }
        }
        found.values().removeIf(ids -> !ids.stream().allMatch(id -> publicStaticCall(id, byType)));
        return found;
    }

    static final String COMPOSER_FACTORY = "Lcom/facebook/messaging/msys/thread/composer/configuration/xapp/BaseXappComposerConfigurationFactory;";
    static final Set<Opcode> TRAY_NULLS = Set.of(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST);
    static final Set<Opcode> TRAY_GOTOS = Set.of(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32);
    static final Set<Opcode> TRAY_COPIES = Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    static boolean trayZero(Instruction i) {
        return TRAY_NULLS.contains(i.getOpcode()) && ((NarrowLiteralInstruction) i).getNarrowLiteral() == 0;
    }

    /** The return of the tray gate's answer for this factory, when no branch lands on it and its register is below v16. Mirrors traySite. */
    static int traySite(Method m, String factory) {
        if (!m.getParameterTypes().isEmpty() || !"Z".equals(m.getReturnType()) || m.getImplementation() == null) return -1;
        var code = instructions(m);
        int at = -1, ends = 0;
        for (int i = 0; i < code.size(); i++)
            if (CHAT_RUN_ENDS.contains(code.get(i).getOpcode())) {
                ends++;
                at = i;
            }
        if (ends != 1) at = trayDispatches(m).getOrDefault(factory, -1);
        if (at < 0 || code.get(at).getOpcode() != Opcode.RETURN || register(code.get(at)) > 15 || mediaTargets(m).contains(at)) return -1;
        return at;
    }

    /**
     * The base tray gate, which answers for one factory after another behind instance-of on this (588 had one in there, 591
     * two) and false for every other: each factory with the index of its branch's return, or empty. Mirrors
     * trayDispatches in GalleryToChat.kt.
     */
    static Map<String, Integer> trayDispatches(Method m) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null) return Map.of();
        var code = instructions(m);
        int self = parameterRegister(m, 0), at = 0;
        var answers = new LinkedHashMap<String, Integer>();
        while (at + 1 < code.size() && code.get(at).getOpcode() == Opcode.INSTANCE_OF) {
            var test = (TwoRegisterInstruction) code.get(at);
            if (test.getRegisterB() != self || test.getRegisterA() == self || code.get(at + 1).getOpcode() != Opcode.IF_EQZ ||
                register(code.get(at + 1)) != test.getRegisterA()) return Map.of();
            int next = mediaTarget(code, at + 1);
            if (next < at + 3 || code.get(next - 1).getOpcode() != Opcode.RETURN) return Map.of();
            for (int i = at + 2; i < next - 1; i++)
                if (code.get(i) instanceof OffsetInstruction || CHAT_RUN_ENDS.contains(code.get(i).getOpcode())) return Map.of();
            if (answers.put(typeOf(code.get(at)), next - 1) != null) return Map.of();
            at = next;
        }
        if (answers.isEmpty() || at + 2 != code.size() || code.get(at).getOpcode() != Opcode.CONST_4 ||
            ((NarrowLiteralInstruction) code.get(at)).getNarrowLiteral() != 0 || code.get(at + 1).getOpcode() != Opcode.RETURN ||
            register(code.get(at)) != register(code.get(at + 1))) return Map.of();
        return answers;
    }

    /**
     * The composer factory's override of the base call it asks before building the tray plugin, the one whose event set
     * takes the tray insert. A false answer jumps to a zero for the plugin (on 588 a copy of a register only zeros reach)
     * and a goto past where it's built. Only a factory that overrides its gate counts, or on 588 and 591 the base gate that
     * answers for that factory behind an instance-of. Mirrors trayGate in GalleryToChat.kt.
     */
    static Method trayGate(List<ClassDef> classes) {
        var trays = new HashSet<String>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (!m.getParameterTypes().isEmpty() || !"Ljava/util/Set;".equals(m.getReturnType()) || m.getImplementation() == null) continue;
            for (var i : instructions(m)) if (i.getOpcode() == Opcode.CONST_CLASS && INSERT_PREVIEW.equals(typeOf(i))) trays.add(cls.getType());
        }
        var gates = new LinkedHashSet<List<String>>();
        ClassDef base = null;
        for (var cls : classes) if (COMPOSER_FACTORY.equals(cls.getType())) base = cls;
        for (var factory : classes) {
            if (!COMPOSER_FACTORY.equals(factory.getSuperclass())) continue;
            for (var m : factory.getMethods()) {
                if (m.getImplementation() == null) continue;
                var code = instructions(m);
                for (int built = 0; built < code.size(); built++) {
                    if (code.get(built).getOpcode() != Opcode.NEW_INSTANCE || !trays.contains(typeOf(code.get(built)))) continue;
                    int plugin = register(code.get(built));
                    for (int none = 0; none + 1 < code.size(); none++) {
                        var zero = code.get(none);
                        if (!(zero instanceof OneRegisterInstruction) || register(zero) != plugin ||
                            !TRAY_GOTOS.contains(code.get(none + 1).getOpcode()) || mediaTarget(code, none + 1) <= built) continue;
                        if (!trayZero(zero)) {
                            // 588: a copy of a register every path reaches set to zero.
                            if (!TRAY_COPIES.contains(zero.getOpcode())) continue;
                            var defs = definitionsAt(m, none, ((TwoRegisterInstruction) zero).getRegisterB());
                            if (defs == null || defs.isEmpty() || defs.contains(-1)) continue;
                            boolean zeros = true;
                            for (int d : defs) zeros &= trayZero(code.get(d));
                            if (!zeros) continue;
                        }
                        for (int guard = 2; guard < code.size(); guard++) {
                            if (code.get(guard).getOpcode() != Opcode.IF_EQZ || mediaTarget(code, guard) != none) continue;
                            // 591 saves another register between the answer and its test.
                            var answers = definitionsAt(m, guard, register(code.get(guard)));
                            if (answers == null || answers.size() != 1) continue;
                            int answer = answers.iterator().next();
                            if (answer < 1) continue;
                            var call = code.get(answer - 1);
                            if (code.get(answer).getOpcode() != Opcode.MOVE_RESULT ||
                                (call.getOpcode() != Opcode.INVOKE_VIRTUAL && call.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE) ||
                                !(((ReferenceInstruction) call).getReference() instanceof MethodReference asked) ||
                                !COMPOSER_FACTORY.equals(asked.getDefiningClass()) || !asked.getParameterTypes().isEmpty() || !"Z".equals(asked.getReturnType())) continue;
                            boolean overridden = false;
                            for (var own : factory.getMethods())
                                overridden |= own.getName().equals(asked.getName()) && own.getParameterTypes().isEmpty() && "Z".equals(own.getReturnType());
                            if (overridden) gates.add(List.of(factory.getType() + "->" + asked.getName() + "()Z", factory.getType()));
                            else if (base != null) {
                                Method folded = null; int same = 0;
                                for (var own : base.getMethods())
                                    if (own.getName().equals(asked.getName()) && own.getParameterTypes().isEmpty() && "Z".equals(own.getReturnType())) { same++; folded = own; }
                                if (same == 1 && trayDispatches(folded).containsKey(factory.getType()))
                                    gates.add(List.of(COMPOSER_FACTORY + "->" + asked.getName() + "()Z", factory.getType()));
                            }
                        }
                    }
                }
            }
        }
        if (gates.size() != 1) return null;
        var found = gates.iterator().next();
        Method gate = null;
        for (var cls : classes) for (var m : cls.getMethods()) if (hookId(m).equals(found.get(0))) {
            if (gate != null) return null;
            gate = m;
        }
        return gate != null && traySite(gate, found.get(1)) >= 0 ? gate : null;
    }

    /**
     * gallery_temp_file: Messenger's copy of an item it's handed, an instance method with no parameters that names one temp
     * file "inbound" through a plain call and opens it for writing, and its check of a temp folder. Both or neither. Mirrors
     * findGalleryTempFile in ExternalGallery.kt.
     */
    static List<Method> galleryTempFileHooks(List<ClassDef> classes) {
        var copies = new ArrayList<Method>();
        var checks = new ArrayList<Method>();
        for (var c : classes) for (var m : c.getMethods()) {
            if (m.getImplementation() == null) continue;
            if (isTempFolderCheck(m)) checks.add(m);
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getParameterTypes().isEmpty() || !"V".equals(m.getReturnType())) continue;
            var code = instructions(m);
            if (code.stream().noneMatch(i -> i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference s && "inbound".equals(s.getString()))) continue;
            if (code.stream().noneMatch(i -> i.getOpcode() == Opcode.INVOKE_DIRECT && "Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V".equals(ref(i)))) continue;
            var calls = code.stream().filter(i -> "Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Ljava/io/File;".equals(ref(i))).toList();
            if (calls.size() == 1 && calls.get(0).getOpcode() == Opcode.INVOKE_STATIC) copies.add(m);
        }
        return copies.size() == 1 && checks.size() == 1 ? List.of(checks.get(0), copies.get(0)) : List.of();
    }

    /** Messenger's check of a temp folder, which throws on one that's there but can't be used. Mirrors tempFolderCheck in ExternalGallery.kt. */
    static boolean isTempFolderCheck(Method m) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getParameterTypes().isEmpty() || !"Ljava/io/File;".equals(m.getReturnType())) return false;
        if (!stringsOf(m).containsAll(List.of("No write permissions for temporary directory ", " is not a directory."))) return false;
        var code = instructions(m);
        if (code.size() < 3 || code.get(0).getOpcode() != Opcode.IGET_OBJECT || code.get(1).getOpcode() != Opcode.INVOKE_VIRTUAL ||
            code.get(2).getOpcode() != Opcode.MOVE_RESULT) return false;
        if (!(((ReferenceInstruction) code.get(0)).getReference() instanceof FieldReference field) || !field.getDefiningClass().equals(m.getDefiningClass()) ||
            !"Ljava/io/File;".equals(field.getType())) return false;
        int folder = ((TwoRegisterInstruction) code.get(0)).getRegisterA();
        return "Ljava/io/File;->exists()Z".equals(ref(code.get(1))) && ((FiveRegisterInstruction) code.get(1)).getRegisterC() == folder && folder <= 15 &&
            ((OneRegisterInstruction) code.get(2)).getRegisterA() != folder;
    }

    /**
     * gallery_to_chat: Open your gallery app's handler for a photo from another app and the one coroutine it starts, while
     * the handler has four locals and its event below v16, the event's intent field is public and writable, the coroutine
     * has the editor site, and the chat type it casts to has one public dispatcher, plus the composer's tray gate. Mirrors
     * findGalleryToChat in GalleryToChat.kt.
     */
    static List<Method> galleryToChatHooks(List<ClassDef> classes) {
        var byType = new HashMap<String, ClassDef>();
        for (var cls : classes) byType.put(cls.getType(), cls);
        Method items = null;
        for (var cls : classes) for (var m : cls.getMethods())
            if (m.getImplementation() != null && isGalleryItemsHandler(m, byType)) {
                if (items != null) return List.of();
                items = m;
            }
        if (items == null) return List.of();
        int event = galleryItemsRegister(items, ACTIVITY_RESULT_EVENT);
        if (parameterRegister(items, 0) < 4 || event > 15) return List.of();
        FieldReference intent = null;
        for (var i : instructions(items))
            if (i.getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) i).getRegisterB() == event &&
                ((ReferenceInstruction) i).getReference() instanceof FieldReference f && ACTIVITY_RESULT_EVENT.equals(f.getDefiningClass()) &&
                "Landroid/content/Intent;".equals(f.getType())) intent = f;
        boolean writable = false;
        for (var f : byType.get(ACTIVITY_RESULT_EVENT).getFields())
            if (f.getName().equals(intent.getName()) && f.getType().equals(intent.getType()) && !AccessFlags.STATIC.isSet(f.getAccessFlags()))
                writable = AccessFlags.PUBLIC.isSet(f.getAccessFlags()) && !AccessFlags.FINAL.isSet(f.getAccessFlags());
        if (!writable) return List.of();
        var startedTypes = new LinkedHashSet<String>();
        for (var i : instructions(items)) if (i.getOpcode() == Opcode.NEW_INSTANCE && typeOf(i) != null) startedTypes.add(typeOf(i));
        var started = new ArrayList<Method>();
        for (var type : startedTypes) {
            var cls = byType.get(type);
            if (cls == null) continue;
            var suspends = new ArrayList<Method>();
            for (var m : cls.getMethods()) if (hookId(m).substring(hookId(m).indexOf("->") + 2).equals(INVOKE_SUSPEND)) suspends.add(m);
            if (suspends.size() == 1) started.add(suspends.get(0));
        }
        if (started.size() != 1) return List.of();
        var resume = started.get(0);
        var insert = byType.get(INSERT_PREVIEW);
        if (insert == null || !AccessFlags.PUBLIC.isSet(insert.getAccessFlags())) return List.of();
        boolean insertable = false;
        for (var m : insert.getMethods()) if (hookId(m).equals(INSERT_PREVIEW_INIT) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())) insertable = true;
        if (!insertable) return List.of();
        var dispatchers = chatDispatchers(classes, byType);
        dispatchers.values().removeIf(ids -> ids.size() != 1);
        var editors = new ArrayList<Method>();
        for (var step : coroutineSteps(resume, byType)) if (galleryChatSite(step, dispatchers.keySet()) != null) editors.add(step);
        if (editors.size() != 1) return List.of();
        var tray = trayGate(classes);
        return tray == null ? List.of() : List.of(items, editors.get(0), tray);
    }

    static final String TEXT_INPUT_VIEW = "Lcom/facebook/primitive/textinput/TextInputView;";
    static final String PASTE_INPUT_CONNECTION =
        TEXT_INPUT_VIEW + "->onCreateInputConnection(Landroid/view/inputmethod/EditorInfo;)Landroid/view/inputmethod/InputConnection;";
    static final String CONTENT_INFO = "Landroid/view/ContentInfo;";
    static final String PASTE_CLIP = "Landroid/content/ClipData;";
    static final String PASTE_CHAT_RESULT = "onActivityResult(IILandroid/content/Intent;)V";
    static final String WEAK_REFERENCE = "Ljava/lang/ref/WeakReference;";
    static final String REDEX_NAME = "__redex_internal_original_name";
    static final String CHAT_FRAGMENT_NAME = "MsysThreadViewFragment";
    static final Set<Opcode> PASTE_ENDS =
        Set.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW);
    static final Set<Opcode> PASTE_GOTOS = Set.of(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32);

    /** What can run right after [at]: none after a return or throw, null after a switch. Mirrors galleryNext in ExternalGallery.kt. */
    static List<Integer> pasteNext(List<Instruction> code, int at) {
        var i = code.get(at);
        if (PASTE_ENDS.contains(i.getOpcode())) return List.of();
        if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) return null;
        if (i instanceof OffsetInstruction) {
            int target = mediaTarget(code, at);
            if (target < 0) return null;
            return PASTE_GOTOS.contains(i.getOpcode()) ? List.of(target) : List.of(at + 1, target);
        }
        return List.of(at + 1);
    }

    /** Every instruction the code can run from [start] on, or null when that takes a switch or runs off the end. Mirrors galleryReach. */
    static Set<Integer> pasteReach(List<Instruction> code, int start) {
        var reach = new LinkedHashSet<Integer>();
        var pending = new ArrayDeque<Integer>();
        pending.add(start);
        while (!pending.isEmpty()) {
            int i = pending.removeFirst();
            if (i < 0 || i >= code.size()) return null;
            if (!reach.add(i)) continue;
            var next = pasteNext(code, i);
            if (next == null) return null;
            pending.addAll(next);
        }
        return reach;
    }

    /** Whether this writes [register], whole or as half of a wide pair. Mirrors galleryWrites. */
    static boolean pasteWrites(Instruction i, int register) {
        if (!i.getOpcode().setsRegister() || !(i instanceof OneRegisterInstruction one)) return false;
        return one.getRegisterA() == register || (i.getOpcode().setsWideRegister() && one.getRegisterA() + 1 == register);
    }

    /** Every register this may read, erring toward more. Mirrors galleryReads. */
    static Set<Integer> pasteReads(Instruction i) {
        String op = i.getOpcode().name();
        boolean onlyWrites = i.getOpcode().setsRegister() && i.getOpcode() != Opcode.CHECK_CAST && !op.endsWith("_2ADDR");
        var read = new ArrayList<Integer>();
        if (i instanceof FiveRegisterInstruction || i instanceof RegisterRangeInstruction) read.addAll(bubbleArgs(i));
        else if (i instanceof ThreeRegisterInstruction three) {
            if (!onlyWrites) read.add(three.getRegisterA());
            read.add(three.getRegisterB());
            read.add(three.getRegisterC());
        } else if (i instanceof TwoRegisterInstruction two) {
            if (!onlyWrites) read.add(two.getRegisterA());
            read.add(two.getRegisterB());
        } else if (i instanceof OneRegisterInstruction one) {
            if (!onlyWrites) read.add(one.getRegisterA());
        }
        boolean wide = op.contains("WIDE") || op.contains("LONG") || op.contains("DOUBLE");
        var out = new HashSet<Integer>();
        for (int r : read) { out.add(r); if (wide) out.add(r + 1); }
        return out;
    }

    /** Whether every way on from [start] writes [register] before it reads it, or ends without touching it. Mirrors galleryFree. */
    static boolean pasteFree(List<Instruction> code, int start, int register) {
        var seen = new HashSet<Integer>();
        var pending = new ArrayDeque<Integer>();
        pending.add(start);
        while (!pending.isEmpty()) {
            int i = pending.removeFirst();
            if (!seen.add(i)) continue;
            if (pasteReads(code.get(i)).contains(register)) return false;
            if (!pasteWrites(code.get(i), register)) pending.addAll(pasteNext(code, i));
        }
        return true;
    }

    /** The listener's own method: one non-static (View, payload) -> payload with a body. Mirrors pasteListener in PastePhoto.kt. */
    static Method pasteListener(ClassDef cls) {
        Method only = null;
        for (var m : cls.getMethods()) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || "<init>".equals(m.getName()) || m.getImplementation() == null) continue;
            var params = new ArrayList<String>();
            for (var p : m.getParameterTypes()) params.add(p.toString());
            if (params.size() != 2 || !"Landroid/view/View;".equals(params.get(0)) || !params.get(1).equals(m.getReturnType())) continue;
            if (only != null) return null;
            only = m;
        }
        return only;
    }

    /** The payload androidx wraps pasted content in, matched by shape. Mirrors isPastePayload in PastePhoto.kt. */
    static boolean pastePayload(ClassDef cls) {
        boolean maker = false;
        boolean unwrap = false;
        for (var m : cls.getMethods()) {
            var params = new ArrayList<String>();
            for (var p : m.getParameterTypes()) params.add(p.toString());
            boolean isStatic = AccessFlags.STATIC.isSet(m.getAccessFlags());
            if (isStatic && cls.getType().equals(m.getReturnType()) && params.equals(List.of(CONTENT_INFO))) maker = true;
            if (!isStatic && CONTENT_INFO.equals(m.getReturnType()) && params.isEmpty()) unwrap = true;
        }
        return maker && unwrap;
    }

    /** The clip read the listener opens with: the payload's own field, read off the parameter. Mirrors pasteClipRead. */
    static FieldReference pasteClipField(Method listener, String payload) {
        var code = instructions(listener);
        if (listener.getImplementation() == null) return null;
        int register = parameterRegister(listener, 2);
        for (int i = 0; i < code.size() - 1; i++) {
            if (code.get(i).getOpcode() != Opcode.IGET_OBJECT || ((TwoRegisterInstruction) code.get(i)).getRegisterB() != register) continue;
            if (!(((ReferenceInstruction) code.get(i)).getReference() instanceof FieldReference field)) continue;
            if (!payload.equals(field.getDefiningClass())) continue;
            int got = ((TwoRegisterInstruction) code.get(i)).getRegisterA();
            var call = code.get(i + 1);
            if (call.getOpcode() != Opcode.INVOKE_INTERFACE || !(call instanceof ReferenceInstruction ri) ||
                !(ri.getReference() instanceof MethodReference getter)) continue;
            if (((FiveRegisterInstruction) call).getRegisterCount() != 1 || ((FiveRegisterInstruction) call).getRegisterC() != got) continue;
            if (!getter.getDefiningClass().equals(field.getType()) || !getter.getParameterTypes().isEmpty() ||
                !PASTE_CLIP.equals(getter.getReturnType())) continue;
            return field;
        }
        return null;
    }

    /** The listener's hook fits when it has a local for the clip and nothing reads that local first. Mirrors pasteHooked. */
    static boolean pasteHooked(Method listener) {
        if (listener.getImplementation() == null) return false;
        var code = instructions(listener);
        return parameterRegister(listener, 0) >= 1 && parameterRegister(listener, 2) <= 15 &&
            pasteReach(code, 0) != null && pasteFree(code, 0, 0);
    }

    /** The chat fragment's own result handler, the one that makes the composer's activity result event. Mirrors pasteResult. */
    static boolean pasteResultMaker(Method method) {
        if (!hookId(method).equals(method.getDefiningClass() + "->" + PASTE_CHAT_RESULT)) return false;
        for (var i : instructions(method)) {
            if (i.getOpcode() != Opcode.INVOKE_STATIC || !(i instanceof ReferenceInstruction ri) ||
                !(ri.getReference() instanceof MethodReference maker)) continue;
            if (!ACTIVITY_RESULT_EVENT.equals(maker.getReturnType())) continue;
            var params = new ArrayList<String>();
            for (var p : maker.getParameterTypes()) params.add(p.toString());
            if (params.equals(List.of("Landroid/content/Intent;", "I", "I"))) return true;
        }
        return false;
    }

    /** The chat fragment's own onViewCreated, where the chat first has a view. Mirrors isChatJumpView in ChatJump.kt. */
    static boolean chatJumpView(Method method) {
        var params = new ArrayList<String>();
        for (var p : method.getParameterTypes()) params.add(p.toString());
        return !AccessFlags.STATIC.isSet(method.getAccessFlags()) && "onViewCreated".equals(method.getName()) &&
            "V".equals(method.getReturnType()) && params.equals(List.of("Landroid/view/View;", "Landroid/os/Bundle;")) &&
            method.getImplementation() != null;
    }

    /**
     * paste_photo: the listener the chat's text input hands pasted content to, and the chat fragment's view handover. The
     * text input builds the listener itself, so it's whichever class it makes that the content route's shape fits: a weak
     * reference to its view, and one method taking a view and androidx's payload whose body reads the clip off it. The
     * chat fragment also has to carry the result handler the extension hands the photo to. Mirrors findPastePhoto in
     * PastePhoto.kt.
     */
    static List<Method> pastePhotoHooks(List<ClassDef> classes) {
        var byType = new HashMap<String, ClassDef>();
        for (var cls : classes) byType.put(cls.getType(), cls);
        var input = byType.get(TEXT_INPUT_VIEW);
        if (input == null) return List.of();
        Method create = null;
        for (var m : input.getMethods()) {
            if (!PASTE_INPUT_CONNECTION.equals(hookId(m))) continue;
            if (create != null) return List.of();
            create = m;
        }
        if (create == null) return List.of();
        var built = new LinkedHashSet<String>();
        for (var i : instructions(create)) if (i.getOpcode() == Opcode.NEW_INSTANCE && typeOf(i) != null) built.add(typeOf(i));
        var listeners = new ArrayList<Method>();
        for (var type : built) {
            var cls = byType.get(type);
            if (cls == null || cls.getInterfaces().size() != 1) continue;
            Field field = null;
            int fields = 0;
            for (var f : cls.getFields()) { field = f; fields++; }
            if (fields != 1 || !WEAK_REFERENCE.equals(field.getType())) continue;
            boolean ctor = false;
            for (var m : cls.getMethods()) {
                var params = new ArrayList<String>();
                for (var p : m.getParameterTypes()) params.add(p.toString());
                if ("<init>".equals(m.getName()) && params.equals(List.of(WEAK_REFERENCE))) ctor = true;
            }
            if (!ctor) continue;
            var listener = pasteListener(cls);
            if (listener == null) continue;
            var payload = byType.get(listener.getReturnType());
            if (payload == null || !pastePayload(payload)) continue;
            if (pasteClipField(listener, payload.getType()) == null) continue;
            if (!pasteHooked(listener)) continue;
            listeners.add(listener);
        }
        if (listeners.size() != 1) return List.of();
        ClassDef chat = null;
        for (var cls : classes) {
            String original = null;
            for (var f : cls.getFields()) if (REDEX_NAME.equals(f.getName())) {
                original = f.getInitialValue() instanceof StringEncodedValue s ? s.getValue() : null;
                break;
            }
            if (!CHAT_FRAGMENT_NAME.equals(original)) continue;
            if (chat != null) return List.of();
            chat = cls;
        }
        if (chat == null) return List.of();
        Method view = null;
        Method result = null;
        for (var m : chat.getMethods()) {
            if (chatJumpView(m)) { if (view != null) return List.of(); view = m; }
            if (pasteResultMaker(m)) { if (result != null) return List.of(); result = m; }
        }
        if (view == null || result == null) return List.of();
        return List.of(listeners.get(0), view);
    }

    static final String COMMIT_LISTENER = "Landroidx/core/view/inputmethod/InputConnectionCompat$OnCommitContentListener;";
    static final String COMMIT_INFO = "Landroidx/core/view/inputmethod/InputContentInfoCompat;";
    static final String STICKER_MAKER_EVENT = "Lcom/facebook/xapp/messaging/composer/sticker/maker/event/StickerMakerMaybeConvertAndSendEvent;";
    static final String COMMIT_CONTENT_EVENT = "Lcom/facebook/xapp/messaging/composer/inputconnection/event/CommitContentComposerEvent;";

    /**
     * paste_photo_keyboard: the msys composer's OnCommitContentListener whose onCommitContent creates
     * StickerMakerMaybeConvertAndSendEvent or CommitContentComposerEvent and leaves v0 free at entry.
     * Mirrors findPastePhotoKeyboard in PastePhoto.kt.
     */
    static List<Method> pastePhotoKeyboardHooks(List<ClassDef> classes) {
        var found = new ArrayList<Method>();
        for (var cls : classes) {
            boolean listens = false;
            for (var iface : cls.getInterfaces()) if (COMMIT_LISTENER.equals(iface.toString())) { listens = true; break; }
            if (!listens) continue;
            for (var m : cls.getMethods()) {
                if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"onCommitContent".equals(m.getName()) || !"Z".equals(m.getReturnType())) continue;
                var params = new ArrayList<String>();
                for (var p : m.getParameterTypes()) params.add(p.toString());
                if (!params.equals(List.of(COMMIT_INFO, "I", "Landroid/os/Bundle;")) || m.getImplementation() == null) continue;
                var code = instructions(m);
                boolean posts = false;
                for (var i : code) {
                    if (i.getOpcode() == Opcode.NEW_INSTANCE) {
                        var t = typeOf(i);
                        if (STICKER_MAKER_EVENT.equals(t) || COMMIT_CONTENT_EVENT.equals(t)) { posts = true; break; }
                    }
                }
                if (!posts || mediaTargets(m).contains(0)) continue;
                if (parameterRegister(m, 0) >= 1 && parameterRegister(m, 2) <= 15 && pasteReach(code, 0) != null && pasteFree(code, 0, 0)) found.add(m);
            }
        }
        return found;
    }

    static final String PRESENCE_ITEM = "Lcom/facebook/presence/model/PresenceItem;";
    static final Set<String> PRESENCE_MANAGERS = Set.of("Lcom/facebook/presence/DefaultPresenceManager;", "Lcom/facebook/presence/PresenceManagerV2;");
    static final List<String> PRESENCE_ITEM_PARAMS = List.of("Lcom/facebook/user/model/UserKey;", "Ljava/lang/Long;", "Ljava/lang/Long;", "Ljava/lang/String;",
        "Ljava/lang/String;", "I", "J", "Z");
    static final String PRESENCE_INT_EXTRA = "Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I";

    static final String ANDROIDX_FRAGMENT = "Landroidx/fragment/app/Fragment;";
    static final Set<String> DIALOG_FRAGMENT_LISTENERS =
        Set.of("Landroid/content/DialogInterface$OnDismissListener;", "Landroid/content/DialogInterface$OnCancelListener;");

    /** androidx's DialogFragment: a Fragment that listens for both dismiss and cancel and keeps its dialog in mDialog. */
    static boolean dialogFragment(ClassDef cls) {
        if (!ANDROIDX_FRAGMENT.equals(cls.getSuperclass())) return false;
        var listeners = new HashSet<String>();
        for (var i : cls.getInterfaces()) listeners.add(i.toString());
        if (!listeners.equals(DIALOG_FRAGMENT_LISTENERS)) return false;
        for (Field f : cls.getFields())
            if (f.getName().equals("mDialog") && f.getType().equals("Landroid/app/Dialog;") && !AccessFlags.STATIC.isSet(f.getAccessFlags())) return true;
        return false;
    }

    /** Right after onStart's one Dialog.show(), on what it last read from its own mDialog, or -1. Mirrors MenuBlur.kt's menuBlurSite. */
    static int menuBlurSite(Method method) {
        if (!method.getName().equals("onStart") || !"V".equals(method.getReturnType()) || method.getParameterTypes().size() != 0
            || AccessFlags.STATIC.isSet(method.getAccessFlags())) return -1;
        var code = instructions(method);
        int at = -1;
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i).getOpcode() != Opcode.INVOKE_VIRTUAL || !"Landroid/app/Dialog;->show()V".equals(ref(code.get(i)))) continue;
            if (at >= 0) return -1;
            at = i;
        }
        if (at < 0 || at + 1 >= code.size() || mediaTargets(method).contains(at + 1)) return -1;
        int dialog = ((FiveRegisterInstruction) code.get(at)).getRegisterC();
        int read = -1;
        for (int i = at - 1; i >= 0; i--) if (mediaWrites(code.get(i), dialog)) { read = i; break; }
        if (read < 0 || code.get(read).getOpcode() != Opcode.IGET_OBJECT) return -1;
        int self = parameterRegister(method, 0);
        if (!(code.get(read) instanceof TwoRegisterInstruction get) || get.getRegisterB() != self) return -1;
        if (!(((ReferenceInstruction) code.get(read)).getReference() instanceof FieldReference field)
            || !field.getDefiningClass().equals(method.getDefiningClass()) || !field.getName().equals("mDialog")
            || !field.getType().equals("Landroid/app/Dialog;")) return -1;
        for (int i = 0; i < read; i++) if (mediaWrites(code.get(i), self)) return -1;
        return at + 1;
    }

    static final Set<Opcode> CHAT_HEAD_MOVES = EnumSet.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    /**
     * The video player's TextureView boolean: the only boolean its (Context, view, config) constructor reads from the
     * config, tested by the next instruction, read from the parameter or its one copy. Mirrors ChatHeadVideo.kt.
     */
    static FieldReference chatHeadVideoFlag(Method method) {
        if (!"<init>".equals(method.getName()) || !"V".equals(method.getReturnType()) ||
            AccessFlags.STATIC.isSet(method.getAccessFlags()) || method.getImplementation() == null) return null;
        var params = method.getParameterTypes().stream().map(CharSequence::toString).toList();
        if (params.size() != 3 || !"Landroid/content/Context;".equals(params.get(0)) || !params.get(2).startsWith("L") ||
            params.get(2).startsWith("Ljava/")) return null;
        if (method.getImplementation().getRegisterCount() - 4 < 3) return null;
        var code = instructions(method);
        // The video library's shared default settings, a class Redex leaves unrenamed.
        String settings = "Lcom/facebook/video/heroplayer/setting/HeroPlayerSetting;";
        boolean player = false;
        for (var i : code) {
            if (i.getOpcode() == Opcode.SGET_OBJECT && i instanceof ReferenceInstruction r && r.getReference() instanceof FieldReference f &&
                settings.equals(f.getDefiningClass()) && settings.equals(f.getType())) player = true;
        }
        if (!player) return null;
        int read = -1;
        for (int k = 0; k < code.size(); k++) {
            if (code.get(k).getOpcode() == Opcode.IGET_BOOLEAN && code.get(k) instanceof ReferenceInstruction r &&
                r.getReference() instanceof FieldReference f && params.get(2).equals(f.getDefiningClass())) {
                if (read >= 0) return null;
                read = k;
            }
        }
        if (read < 0 || read + 1 >= code.size()) return null;
        var get = (TwoRegisterInstruction) code.get(read);
        var test = code.get(read + 1);
        if (test.getOpcode() != Opcode.IF_EQZ || register(test) != get.getRegisterA()) return null;
        int config = parameterRegister(method, 3), holder = get.getRegisterB();
        if (!chatHeadWrites(code, read, config).isEmpty()) return null;
        if (holder != config) {
            var copies = chatHeadWrites(code, read, holder);
            if (copies.size() != 1) return null;
            var copy = code.get(copies.get(0));
            if (!CHAT_HEAD_MOVES.contains(copy.getOpcode()) || ((TwoRegisterInstruction) copy).getRegisterB() != config) return null;
        }
        return (FieldReference) ((ReferenceInstruction) get).getReference();
    }

    static List<Integer> chatHeadWrites(List<Instruction> code, int before, int register) {
        var at = new ArrayList<Integer>();
        for (int k = 0; k < before; k++) if (writes(code.get(k), register)) at.add(k);
        return at;
    }

    /** chat_head_video: the player's constructor, while exactly one has the shape and the config's boolean is writable. */
    static List<Method> chatHeadVideo(List<ClassDef> classes) {
        var players = new ArrayList<Method>();
        for (var cls : classes) for (var m : cls.getMethods()) if ("<init>".equals(m.getName()) && chatHeadVideoFlag(m) != null) players.add(m);
        if (players.size() != 1) return List.of();
        var flag = chatHeadVideoFlag(players.get(0));
        ClassDef config = null;
        for (var cls : classes) if (cls.getType().equals(flag.getDefiningClass())) { config = cls; break; }
        if (config == null) return List.of();
        var fields = new ArrayList<Field>();
        for (var f : config.getFields()) if (f.getName().equals(flag.getName()) && "Z".equals(f.getType())) fields.add(f);
        if (fields.size() != 1) return List.of();
        int locked = AccessFlags.STATIC.getValue() | AccessFlags.FINAL.getValue() | AccessFlags.PRIVATE.getValue();
        return (fields.get(0).getAccessFlags() & locked) != 0 ? List.of() : players;
    }

    /** The class's static (VideoPlayerParams, the class itself, a config) methods with code. Mirrors ChatHeadVideo.kt. */
    static List<Method> grootMakers(ClassDef cls) {
        var makers = new ArrayList<Method>();
        for (var m : cls.getMethods()) {
            var params = m.getParameterTypes().stream().map(CharSequence::toString).toList();
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null && params.size() == 3 &&
                "Lcom/facebook/video/engine/api/VideoPlayerParams;".equals(params.get(0)) && cls.getType().equals(params.get(1)) &&
                params.get(2).startsWith("L") && !params.get(2).startsWith("Ljava/")) makers.add(m);
        }
        return makers;
    }

    /** The other maker with the same parameters and a different return type, while there's exactly one. */
    static Method grootTextureSibling(ClassDef cls, Method surface) {
        var params = surface.getParameterTypes().stream().map(CharSequence::toString).toList();
        var found = new ArrayList<Method>();
        for (var m : grootMakers(cls)) {
            if (!m.getName().equals(surface.getName()) && params.equals(m.getParameterTypes().stream().map(CharSequence::toString).toList()) &&
                !m.getReturnType().equals(surface.getReturnType())) found.add(m);
        }
        return found.size() == 1 ? found.get(0) : null;
    }

    /**
     * groot_texture_view: the newer player's SurfaceView maker, while exactly one class has it beside a sibling whose
     * class implements the maker's interface and holds a TextureView. Mirrors ChatHeadVideo.kt.
     */
    static List<Method> grootTexture(List<ClassDef> classes) {
        var types = new HashMap<String, ClassDef>();
        var owners = new ArrayList<ClassDef>();
        for (var cls : classes) {
            types.put(cls.getType(), cls);
            if (grootMakers(cls).size() >= 2) owners.add(cls);
        }
        var found = new ArrayList<Method>();
        for (var owner : owners) for (var surface : grootMakers(owner)) {
            var texture = grootTextureSibling(owner, surface);
            if (texture == null) continue;
            var face = types.get(surface.getReturnType());
            var made = types.get(texture.getReturnType());
            if (face == null || made == null || !AccessFlags.INTERFACE.isSet(face.getAccessFlags())) continue;
            if (!made.getInterfaces().contains(surface.getReturnType())) continue;
            boolean holds = false;
            for (var f : made.getFields()) if ("Landroid/view/TextureView;".equals(f.getType()) && !AccessFlags.STATIC.isSet(f.getAccessFlags())) holds = true;
            if (holds && surface.getImplementation().getRegisterCount() > 3) found.add(surface);
        }
        return found.size() == 1 ? found : List.of();
    }

    /**
     * The register a call button builder returns its wrapper in: its only return, of a new instance of the declared
     * return type made right before it, which nothing jumps to. -1 for any other method. Mirrors CallButtonBuilt.kt.
     */
    static int callButtonReturn(Method m) {
        String wrapper = m.getReturnType();
        if (!wrapper.startsWith("L") || wrapper.startsWith("Ljava/") || wrapper.startsWith("Landroid/") || m.getImplementation() == null) return -1;
        var code = instructions(m);
        int at = -1;
        for (int k = 0; k < code.size(); k++) if (code.get(k).getOpcode() == Opcode.RETURN_OBJECT) {
            if (at >= 0) return -1;
            at = k;
        }
        if (at < 2) return -1;
        int returned = register(code.get(at));
        var made = code.get(at - 2);
        var init = code.get(at - 1);
        if (made.getOpcode() != Opcode.NEW_INSTANCE || register(made) != returned ||
            !(made instanceof ReferenceInstruction mr) || !(mr.getReference() instanceof TypeReference type) || !wrapper.equals(type.getType())) return -1;
        if (init.getOpcode() != Opcode.INVOKE_DIRECT || !(init instanceof FiveRegisterInstruction call) || call.getRegisterC() != returned ||
            !(init instanceof ReferenceInstruction ir) || !(ir.getReference() instanceof MethodReference constructor) ||
            !wrapper.equals(constructor.getDefiningClass()) || !"<init>".equals(constructor.getName()) || constructor.getParameterTypes().isEmpty()) return -1;
        return mediaTargets(m).contains(at) ? -1 : returned;
    }

    /** The one everyday call tag a builder gives its button, as a literal or through a string table, else null. */
    static String callButtonTag(Method m, Map<String, Map<Integer, String>> tables) {
        var code = instructions(m);
        var named = new HashSet<String>();
        for (var i : code) if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof StringReference s) named.add(s.getString());
        named.addAll(tableStrings(code, tables));
        String tag = null;
        for (var t : CALL_TAGS) if (named.contains(t)) {
            if (tag != null) return null;
            tag = t;
        }
        return tag;
    }

    /** The base type a builder's wrapper constructor takes the button as. */
    static String callButtonBase(Method m) {
        var code = instructions(m);
        int at = 0;
        while (code.get(at).getOpcode() != Opcode.RETURN_OBJECT) at++;
        return ((MethodReference) ((ReferenceInstruction) code.get(at - 1)).getReference()).getParameterTypes().get(0).toString();
    }

    /**
     * call_button_built: the audio and video call button builders, taking a thread key and a Mig scheme, exactly one of
     * each, returning the same wrapper, which extends the abstract base its constructor takes first. Mirrors CallButtonBuilt.kt.
     */
    static List<Method> callButtonBuilt(List<ClassDef> classes, Map<String, Map<Integer, String>> tables) {
        var builders = new HashMap<String, List<Method>>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            var params = m.getParameterTypes().stream().map(CharSequence::toString).toList();
            if (!params.contains(THREAD_KEY) || !params.contains(MIG_SCHEME) || callButtonReturn(m) < 0) continue;
            String tag = callButtonTag(m, tables);
            if (tag != null) builders.computeIfAbsent(tag, k -> new ArrayList<>()).add(m);
        }
        var audio = builders.getOrDefault("audio_call_button", List.of());
        var video = builders.getOrDefault("video_call_button", List.of());
        if (audio.size() != 1 || video.size() != 1) return List.of();
        Method a = audio.get(0), v = video.get(0);
        String base = callButtonBase(a);
        if (!a.getReturnType().equals(v.getReturnType()) || !base.equals(callButtonBase(v))) return List.of();
        ClassDef wrapperClass = null, baseClass = null;
        for (var cls : classes) {
            if (wrapperClass == null && cls.getType().equals(a.getReturnType())) wrapperClass = cls;
            if (baseClass == null && cls.getType().equals(base)) baseClass = cls;
        }
        if (wrapperClass == null || baseClass == null || !base.equals(wrapperClass.getSuperclass()) ||
            !AccessFlags.ABSTRACT.isSet(baseClass.getAccessFlags()) || AccessFlags.INTERFACE.isSet(baseClass.getAccessFlags())) return List.of();
        return List.of(a, v);
    }

    static final String CALL_LIST_COPY = IMMUTABLE_LIST + "->copyOf(Ljava/util/Collection;)" + IMMUTABLE_LIST;

    /** The register a method returns its ImmutableList in: its only return, which nothing jumps to. -1 otherwise. Mirrors CallButtonLists.kt. */
    static int callListReturn(Method m) {
        if (!IMMUTABLE_LIST.equals(m.getReturnType()) || m.getImplementation() == null) return -1;
        var code = instructions(m);
        int at = -1;
        for (int k = 0; k < code.size(); k++) if (code.get(k).getOpcode() == Opcode.RETURN_OBJECT) {
            if (at >= 0) return -1;
            at = k;
        }
        if (at < 0 || mediaTargets(m).contains(at)) return -1;
        int returned = register(code.get(at));
        return returned <= 255 ? returned : -1;
    }

    /**
     * The move-result that takes the List a filled array of element (any object type when null) goes straight into, through
     * a static call taking an Object array. -1 unless there's exactly one such site and nothing jumps into it or onto the
     * instruction after it. Mirrors CallButtonLists.kt.
     */
    static int callListArray(Method m, String element) {
        if (m.getImplementation() == null) return -1;
        var code = instructions(m);
        int site = -1;
        for (int i = 0; i + 3 < code.size(); i++) {
            var fill = code.get(i);
            if (fill.getOpcode() != Opcode.FILLED_NEW_ARRAY && fill.getOpcode() != Opcode.FILLED_NEW_ARRAY_RANGE) continue;
            if (!(fill instanceof ReferenceInstruction fr) || !(fr.getReference() instanceof TypeReference filled)) continue;
            String type = filled.getType();
            if (!type.startsWith("[L") || (element != null && !type.equals("[" + element))) continue;
            var array = code.get(i + 1);
            var call = code.get(i + 2);
            var list = code.get(i + 3);
            if (array.getOpcode() != Opcode.MOVE_RESULT_OBJECT || list.getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
            if (call.getOpcode() != Opcode.INVOKE_STATIC && call.getOpcode() != Opcode.INVOKE_STATIC_RANGE) continue;
            if (!(call instanceof ReferenceInstruction cr) || !(cr.getReference() instanceof MethodReference made)) continue;
            if (!made.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("[Ljava/lang/Object;")) ||
                !"Ljava/util/List;".equals(made.getReturnType()) || !callArgs(call).equals(List.of(register(array)))) continue;
            if (site >= 0) return -1;
            site = i + 3;
        }
        if (site < 0 || site + 1 >= code.size()) return -1;
        var targets = mediaTargets(m);
        for (int k = site - 2; k <= site + 1; k++) if (targets.contains(k)) return -1;
        return site;
    }

    /**
     * hide_call_lists: the business chat's call bar and the New message screen, the methods that call both call button
     * builders and either return an ImmutableList or pack the buttons' base type into an array for a List, exactly one of
     * each, while Messenger's ImmutableList can copy a collection. Mirrors CallButtonLists.kt.
     */
    static List<Method> callButtonLists(List<ClassDef> classes, List<Method> builders) {
        if (builders.size() != 2) return List.of();
        var ids = new HashSet<String>();
        for (var b : builders) ids.add(hookId(b));
        String base = callButtonBase(builders.get(0));
        var lists = new ArrayList<Method>();
        var arrays = new ArrayList<Method>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (m.getImplementation() == null) continue;
            var called = new HashSet<String>();
            for (var i : instructions(m)) if (i instanceof ReferenceInstruction ri && ri.getReference() instanceof MethodReference r) {
                String id = methodId(r);
                if (ids.contains(id)) called.add(id);
            }
            if (!called.equals(ids)) continue;
            if (callListReturn(m) >= 0) lists.add(m);
            if (callListArray(m, base) >= 0) arrays.add(m);
        }
        if (lists.size() != 1 || arrays.size() != 1 || lists.get(0) == arrays.get(0)) return List.of();
        ClassDef immutable = null;
        for (var cls : classes) if (cls.getType().equals(IMMUTABLE_LIST)) { immutable = cls; break; }
        if (immutable == null) return List.of();
        boolean copies = false;
        for (var m : immutable.getMethods()) if (hookId(m).equals(CALL_LIST_COPY) &&
            AccessFlags.STATIC.isSet(m.getAccessFlags()) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())) copies = true;
        return copies ? List.of(lists.get(0), arrays.get(0)) : List.of();
    }

    static final String VIEW_ONCE_PROP = "showViewOnceToggle";
    static final String VIEW_ONCE_STRING_ARRAY = "[Ljava/lang/String;";
    static final String VIEW_ONCE_BIT_SET = "Ljava/util/BitSet;";
    static final String VIEW_ONCE_BIT_SET_SET = "Ljava/util/BitSet;->set(I)V";
    static final String VIEW_ONCE_CAPABILITIES = "Lcom/facebook/xapp/messaging/capability/vector/Capabilities;";

    /** The builder that counts the View once prop, the component it builds and the prop's index. Mirrors ViewOnceGate. */
    record ViewOnceGate(String builder, String component, int prop) {}

    static FieldReference viewOnceField(Instruction i) {
        return i instanceof ReferenceInstruction r && r.getReference() instanceof FieldReference f ? f : null;
    }

    /**
     * The required prop names a generated Litho builder packs into one string array, in the order the array takes them
     * rather than the order Redex loaded them. Null when it packs none, or packs a register it didn't load itself.
     * Mirrors requiredProps in ViewOnceAnywhere.kt.
     */
    static List<String> viewOnceRequiredProps(Method m) {
        if (m.getImplementation() == null) return null;
        var loaded = new HashMap<Integer, String>();
        for (var i : instructions(m)) {
            if (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) {
                if (!(i instanceof ReferenceInstruction r) || !(r.getReference() instanceof StringReference s)) return null;
                loaded.put(register(i), s.getString());
                continue;
            }
            if (i.getOpcode() != Opcode.FILLED_NEW_ARRAY && i.getOpcode() != Opcode.FILLED_NEW_ARRAY_RANGE) continue;
            if (!(i instanceof ReferenceInstruction r) || !(r.getReference() instanceof TypeReference t) ||
                !VIEW_ONCE_STRING_ARRAY.equals(t.getType())) continue;
            var props = new ArrayList<String>();
            for (var packed : callArgs(i)) {
                var name = loaded.get(packed);
                if (name == null) return null;
                props.add(name);
            }
            return props;
        }
        return null;
    }

    /** A builder constructor that keeps what it counted, each in a field of its own class. Mirrors keepsProps. */
    static boolean viewOnceKeepsProps(Method m) {
        if (m.getImplementation() == null) return false;
        boolean names = false, bits = false;
        for (var i : instructions(m)) {
            if (i.getOpcode() != Opcode.IPUT_OBJECT) continue;
            var field = viewOnceField(i);
            if (field == null || !field.getDefiningClass().equals(m.getDefiningClass())) continue;
            if (VIEW_ONCE_STRING_ARRAY.equals(field.getType())) names = true;
            if (VIEW_ONCE_BIT_SET.equals(field.getType())) bits = true;
        }
        return names && bits;
    }

    /** The one generated builder in the app that counts the View once prop. Mirrors viewOncePropOf. */
    static ViewOnceGate viewOncePropOf(List<ClassDef> classes) {
        var gates = new ArrayList<ViewOnceGate>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (!"<init>".equals(m.getName()) || m.getParameterTypes().size() != 2) continue;
            String component = m.getParameterTypes().get(1).toString();
            if (!component.startsWith("L")) continue;
            var props = viewOnceRequiredProps(m);
            if (props == null || new HashSet<>(props).size() != props.size()) continue;
            int prop = props.indexOf(VIEW_ONCE_PROP);
            if (prop < 0 || !viewOnceKeepsProps(m)) continue;
            var gate = new ViewOnceGate(m.getDefiningClass(), component, prop);
            if (!gates.contains(gate)) gates.add(gate);
        }
        return gates.size() == 1 ? gates.get(0) : null;
    }

    /**
     * Where a method writes the gallery's View once prop, which is the only place its answer can still be changed: the
     * boolean write into the component, then the constant and the BitSet.set that name the prop. -1 unless there is
     * exactly one such write and its value is a local the hook can hand on and take back. Mirrors viewOnceSite.
     */
    static int viewOnceSite(Method m, ViewOnceGate gate) {
        if (m.getImplementation() == null) return -1;
        var code = instructions(m);
        int local = parameterRegister(m, 0);
        int site = -1;
        for (int i = 0; i + 2 < code.size(); i++) {
            if (code.get(i).getOpcode() != Opcode.IPUT_BOOLEAN) continue;
            var field = viewOnceField(code.get(i));
            if (field == null || !gate.component().equals(field.getDefiningClass()) || !"Z".equals(field.getType())) continue;
            var index = code.get(i + 1);
            var set = code.get(i + 2);
            if (index.getOpcode() != Opcode.CONST_4 && index.getOpcode() != Opcode.CONST_16 && index.getOpcode() != Opcode.CONST) continue;
            if (!(index instanceof NarrowLiteralInstruction lit) || lit.getNarrowLiteral() != gate.prop()) continue;
            if (set.getOpcode() != Opcode.INVOKE_VIRTUAL && set.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE) continue;
            if (!VIEW_ONCE_BIT_SET_SET.equals(ref(set))) continue;
            var args = callArgs(set);
            if (args.size() < 2 || args.get(1) != register(index)) continue;
            int value = ((TwoRegisterInstruction) code.get(i)).getRegisterA();
            if (value > 15 || value >= local) continue;
            if (site >= 0) return -1;
            site = i;
        }
        return site;
    }

    /**
     * view_once_anywhere: the chat composer's gallery plugin, the one method that takes the capability vector, makes the
     * gallery component's builder and writes the View once prop once. The other two gallery surfaces write the prop from
     * a plain answer of their own, so they're left alone. Mirrors findViewOnceAnywhere in ViewOnceAnywhere.kt.
     */
    static List<Method> viewOnceAnywhere(List<ClassDef> classes) {
        var gate = viewOncePropOf(classes);
        if (gate == null) return List.of();
        boolean built = false;
        for (var cls : classes) if (gate.component().equals(cls.getType())) built = true;
        if (!built) return List.of();
        var hosts = new ArrayList<Method>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            boolean vector = false;
            for (var p : m.getParameterTypes()) if (VIEW_ONCE_CAPABILITIES.contentEquals(p)) vector = true;
            if (!vector || viewOnceSite(m, gate) < 0) continue;
            boolean makes = false;
            for (var i : instructions(m)) if (i.getOpcode() == Opcode.NEW_INSTANCE && gate.builder().equals(typeOf(i))) makes = true;
            if (makes) hosts.add(m);
        }
        return hosts.size() == 1 ? hosts : List.of();
    }

    /** The menu a long press on a message opens on 587, which Messenger draws inside the chat with no dialog. */
    static final String REACTIONS_BAR = "Lcom/facebook/xapp/messaging/reactions/sendbar/fragment/ReactionsBarFragment;";

    /**
     * menu_blur: DialogFragment's onStart, while exactly one class has the DialogFragment shape, and ReactionsBarFragment's
     * onViewCreated(View, Bundle) when there's exactly one. Mirrors MenuBlur.kt's findMenuBlur.
     */
    static List<Method> menuBlur(List<ClassDef> classes) {
        var fragments = new ArrayList<ClassDef>();
        for (var cls : classes) if (dialogFragment(cls)) fragments.add(cls);
        if (fragments.size() != 1) return List.of();
        var sites = new ArrayList<Method>();
        for (var method : fragments.get(0).getMethods()) if (menuBlurSite(method) >= 0) sites.add(method);
        var found = new ArrayList<Method>(sites.size() == 1 ? sites : List.of());
        var inChat = new ArrayList<Method>();
        for (var cls : classes) {
            if (!REACTIONS_BAR.equals(cls.getType())) continue;
            for (var method : cls.getMethods()) if (reactionsBarView(method)) inChat.add(method);
        }
        if (inChat.size() == 1) found.addAll(inChat);
        return found;
    }

    /** ReactionsBarFragment's own onViewCreated(View, Bundle), with a body. Mirrors MenuBlur.kt's isReactionsBarView. */
    static boolean reactionsBarView(Method method) {
        return REACTIONS_BAR.equals(method.getDefiningClass()) && "onViewCreated".equals(method.getName())
            && "V".equals(method.getReturnType())
            && List.of("Landroid/view/View;", "Landroid/os/Bundle;").equals(method.getParameterTypes().stream().map(CharSequence::toString).toList())
            && !AccessFlags.STATIC.isSet(method.getAccessFlags()) && method.getImplementation() != null;
    }

    /**
     * Special contacts: PresenceItem's constructor, when it's plain (no try, no landing, one return-void last, no
     * parameter written), and each presence manager's typing handler, at least one, one per manager, none landing on its
     * first instruction. Mirrors findSpecialContacts in SpecialContacts.kt.
     */
    static List<Method> specialContacts(List<ClassDef> classes) {
        var presence = new ArrayList<Method>();
        var typing = new ArrayList<Method>();
        for (var cls : classes) {
            if (!PRESENCE_ITEM.equals(cls.getType()) && !PRESENCE_MANAGERS.contains(cls.getType())) continue;
            for (var m : cls.getMethods()) {
                if (isPresenceItemInit(m)) presence.add(m);
                if (isTypingHandler(m)) typing.add(m);
            }
        }
        if (presence.size() != 1 || presenceReturn(presence.get(0)) < 0 || typing.isEmpty()) return List.of();
        var managers = new HashSet<String>();
        for (var m : typing) if (!managers.add(m.getDefiningClass()) || mediaTargets(m).contains(0)) return List.of();
        var out = new ArrayList<Method>(presence);
        out.addAll(typing);
        return out;
    }

    static boolean isPresenceItemInit(Method m) {
        if (!PRESENCE_ITEM.equals(m.getDefiningClass()) || !"<init>".equals(m.getName()) || !"V".equals(m.getReturnType()) ||
            m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags())) return false;
        var params = new ArrayList<String>();
        for (var p : m.getParameterTypes()) params.add(p.toString());
        return params.equals(PRESENCE_ITEM_PARAMS);
    }

    /** The index of the constructor's one return-void when it's the last instruction and the code is plain, else -1. */
    static int presenceReturn(Method m) {
        var code = instructions(m);
        if (code.isEmpty() || !m.getImplementation().getTryBlocks().isEmpty() || !mediaTargets(m).isEmpty()) return -1;
        int last = code.size() - 1;
        if (code.get(last).getOpcode() != Opcode.RETURN_VOID) return -1;
        for (var i : code) if (i != code.get(last) && i.getOpcode() == Opcode.RETURN_VOID) return -1;
        int first = parameterRegister(m, 1);
        for (var i : code) for (int r = first; r < first + 9; r++) if (mediaWrites(i, r)) return -1;
        return last;
    }

    static boolean isTypingHandler(Method m) {
        if (!PRESENCE_MANAGERS.contains(m.getDefiningClass()) || !AccessFlags.STATIC.isSet(m.getAccessFlags()) ||
            !"V".equals(m.getReturnType()) || m.getImplementation() == null) return false;
        var params = new ArrayList<String>();
        for (var p : m.getParameterTypes()) params.add(p.toString());
        if (!params.equals(List.of("Landroid/content/Intent;", m.getDefiningClass()))) return false;
        boolean state = false, user = false;
        for (var i : instructions(m)) {
            if (!(i instanceof ReferenceInstruction r)) continue;
            if (i.getOpcode() == Opcode.INVOKE_VIRTUAL && PRESENCE_INT_EXTRA.equals(r.getReference().toString())) state = true;
            if (i.getOpcode() == Opcode.CHECK_CAST && HIDDEN_USER_KEY.equals(r.getReference().toString())) user = true;
        }
        return state && user;
    }

    /** What the Instants capture helper logs when copying the photo runs out of memory. */
    static final String INSTANT_PHOTO_COPY = "photo_copy";

    /**
     * The Instants capture callbacks and the frame builder their helpers call, when every one proves where Send Instants
     * from your gallery hooks it: the callback with three locals for the entry check and nothing landing on its first
     * instruction, the builder with 1 to 4 photo reads, none a landing. Nothing when a builder isn't in the dex. Mirrors
     * findInstantGallery and validateInstantGallery in InstantGallery.kt.
     */
    static List<Method> instantGallery(List<ClassDef> classes) {
        var captures = new ArrayList<Method>();
        var builders = new ArrayList<String>();
        for (var cls : classes) for (var m : cls.getMethods()) {
            var helper = instantHelperCall(m);
            if (helper == null) continue;
            for (var h : cls.getMethods()) {
                if (!hookId(h).equals(helper)) continue;
                var builder = instantBuilderCall(h);
                if (builder == null) continue;
                captures.add(m);
                if (!builders.contains(builder)) builders.add(builder);
                break;
            }
        }
        if (captures.isEmpty()) return List.of();
        var found = new ArrayList<Method>(captures);
        int resolved = 0;
        for (var cls : classes) {
            boolean owner = false;
            for (var id : builders) if (id.startsWith(cls.getType() + "->")) owner = true;
            if (!owner) continue;
            for (var m : cls.getMethods()) if (builders.contains(hookId(m))) { found.add(m); resolved++; }
        }
        if (resolved != builders.size()) return List.of();
        for (var m : found) if (!instantProved(m)) return List.of();
        return found;
    }

    static List<String> instantParams(Method m) {
        var out = new ArrayList<String>();
        for (var p : m.getParameterTypes()) out.add(p.toString());
        return out;
    }

    static final Set<Opcode> INSTANT_STATIC_CALLS = EnumSet.of(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE);
    static final Set<Opcode> INSTANT_MOVES = EnumSet.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    /** The one static (result, own class, Z) helper of its own class an instance void (result) callback hands {p1, p0} first. */
    static String instantHelperCall(Method m) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !"V".equals(m.getReturnType()) || m.getParameterTypes().size() != 1 ||
            m.getImplementation() == null) return null;
        String resultType = m.getParameterTypes().get(0).toString();
        if (!resultType.startsWith("L")) return null;
        var handed = List.of(parameterRegister(m, 1), parameterRegister(m, 0));
        var found = new LinkedHashSet<String>();
        for (var call : m.getImplementation().getInstructions()) {
            if (!INSTANT_STATIC_CALLS.contains(call.getOpcode()) || !(call instanceof ReferenceInstruction r) ||
                !(r.getReference() instanceof MethodReference mr)) continue;
            // 590 drops the trailing boolean. Mirrors instantHelperCall.
            if (!m.getDefiningClass().equals(mr.getDefiningClass()) || !(refParams(mr).equals(List.of(resultType, m.getDefiningClass(), "Z")) ||
                refParams(mr).equals(List.of(resultType, m.getDefiningClass())))) continue;
            var args = instantArguments(call);
            if (args.size() >= 2 && args.subList(0, 2).equals(handed)) found.add(mr.toString());
        }
        return found.size() == 1 ? found.iterator().next() : null;
    }

    /** The helper's one call handing the result first to a static builder returning an object, inside a try that catches Exception. */
    static String instantBuilderCall(Method m) {
        var params = instantParams(m);
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || params.size() < 2 || params.size() > 3 || !m.getDefiningClass().equals(params.get(1)) ||
            (params.size() == 3 && !"Z".equals(params.get(2))) || m.getImplementation() == null) return null;
        var code = instructions(m);
        boolean copy = false;
        for (var i : code) if (i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s &&
            INSTANT_PHOTO_COPY.equals(s.getString())) copy = true;
        if (!copy) return null;
        int result = parameterRegister(m, 0);
        int[] addresses = new int[code.size() + 1];
        for (int i = 0; i < code.size(); i++) addresses[i + 1] = addresses[i] + code.get(i).getCodeUnits();
        var found = new LinkedHashSet<String>();
        for (int at = 0; at < code.size(); at++) {
            var call = code.get(at);
            if (!INSTANT_STATIC_CALLS.contains(call.getOpcode()) || !(call instanceof ReferenceInstruction r) ||
                !(r.getReference() instanceof MethodReference mr) || !mr.getReturnType().startsWith("L") ||
                mr.getParameterTypes().isEmpty() || !params.get(0).equals(mr.getParameterTypes().get(0).toString())) continue;
            var args = instantArguments(call);
            if (args.isEmpty()) continue;
            int first = args.get(0);
            var previous = at > 0 ? code.get(at - 1) : null;
            boolean handed = first == result || (previous != null && INSTANT_MOVES.contains(previous.getOpcode()) &&
                ((TwoRegisterInstruction) previous).getRegisterA() == first && ((TwoRegisterInstruction) previous).getRegisterB() == result);
            boolean caught = false;
            for (var block : m.getImplementation().getTryBlocks()) {
                int start = block.getStartCodeAddress();
                if (addresses[at] >= start && addresses[at] < start + block.getCodeUnitCount() && block.getExceptionHandlers().stream()
                    .anyMatch(h -> h.getExceptionType() == null || "Ljava/lang/Exception;".equals(h.getExceptionType()))) caught = true;
            }
            if (handed && caught) found.add(mr.toString());
        }
        return found.size() == 1 ? found.iterator().next() : null;
    }

    static List<Integer> instantArguments(Instruction i) {
        var out = new ArrayList<Integer>();
        if (i instanceof RegisterRangeInstruction range)
            for (int r = range.getStartRegister(); r < range.getStartRegister() + range.getRegisterCount(); r++) out.add(r);
        else if (i instanceof FiveRegisterInstruction five) {
            int[] all = {five.getRegisterC(), five.getRegisterD(), five.getRegisterE(), five.getRegisterF(), five.getRegisterG()};
            for (int k = 0; k < five.getRegisterCount(); k++) out.add(all[k]);
        }
        return out;
    }

    /**
     * Where each of the static frame builder's photo reads ends: the result's own no-argument Object getter cast to a
     * Bitmap in the register it moved into (every 589 build), or a static getter handed only the result that returns a
     * Bitmap (588's arm64 builds).
     */
    static List<Integer> instantFrameReads(Method m) {
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null || !m.getReturnType().startsWith("L") ||
            m.getParameterTypes().isEmpty() || !m.getParameterTypes().get(0).toString().startsWith("L")) return List.of();
        var code = instructions(m);
        int result = parameterRegister(m, 0);
        String resultType = m.getParameterTypes().get(0).toString();
        var reads = new ArrayList<Integer>();
        for (int i = 0; i + 1 < code.size(); i++) {
            var call = code.get(i);
            if (!(call instanceof ReferenceInstruction r) || !(r.getReference() instanceof MethodReference mr)) continue;
            if (!instantArguments(call).equals(List.of(result)) || code.get(i + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
            int moved = register(code.get(i + 1));
            var op = call.getOpcode();
            if ((op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE) && "Landroid/graphics/Bitmap;".equals(mr.getReturnType()) &&
                refParams(mr).equals(List.of(resultType))) {
                reads.add(i + 2);
                continue;
            }
            boolean instance = op == Opcode.INVOKE_VIRTUAL || op == Opcode.INVOKE_VIRTUAL_RANGE || op == Opcode.INVOKE_INTERFACE ||
                op == Opcode.INVOKE_INTERFACE_RANGE;
            if (!instance || !resultType.equals(mr.getDefiningClass()) || !mr.getParameterTypes().isEmpty() ||
                !"Ljava/lang/Object;".equals(mr.getReturnType())) continue;
            if (i + 2 < code.size() && code.get(i + 2).getOpcode() == Opcode.CHECK_CAST && register(code.get(i + 2)) == moved &&
                "Landroid/graphics/Bitmap;".equals(typeOf(code.get(i + 2)))) reads.add(i + 3);
        }
        return reads;
    }

    static boolean instantProved(Method m) {
        var landings = mediaTargets(m);
        if (AccessFlags.STATIC.isSet(m.getAccessFlags())) {
            var reads = instantFrameReads(m);
            if (reads.isEmpty() || reads.size() > 4) return false;
            int size = instructions(m).size();
            for (int at : reads) if (landings.contains(at) || at >= size) return false;
            return true;
        }
        return instantHelperCall(m) != null && m.getImplementation().getRegisterCount() - 2 >= 3 && !landings.contains(0);
    }

    static final String COROUTINE_STEP = "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;";

    /**
     * The coroutine's resume and the static helpers of its own class it hands {this, result} to. 587's armv7 build merges
     * coroutines into one class whose resume switches to each one's helper; 589's armv7 builds copy the result into a low
     * register first and hand that on. Mirrors coroutineSteps in GalleryToChat.kt.
     */
    static List<Method> coroutineSteps(Method resume, Map<String, ClassDef> byType) {
        var steps = new ArrayList<Method>(List.of(resume));
        int self = parameterRegister(resume, 0), result = parameterRegister(resume, 1);
        var handed = new HashSet<String>();
        var code = instructions(resume);
        for (int at = 0; at < code.size(); at++)
            if (code.get(at).getOpcode() == Opcode.INVOKE_STATIC && code.get(at) instanceof FiveRegisterInstruction call && call.getRegisterCount() == 2 &&
                holdsParameter(resume, code, at, call.getRegisterC(), self) && holdsParameter(resume, code, at, call.getRegisterD(), result))
                handed.add(ref(code.get(at)));
        for (var m : byType.get(resume.getDefiningClass()).getMethods())
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && hookId(m).endsWith(COROUTINE_STEP) && handed.contains(hookId(m))) steps.add(m);
        return steps;
    }

    static final Set<Opcode> PARAMETER_COPIES = Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    /**
     * Whether the register holds the parameter at {@code at}: the parameter's own register, never written before, or the
     * one move-object copy of it that reaches there, made while the parameter was still untouched. Mirrors holdsParameter.
     */
    static boolean holdsParameter(Method m, List<Instruction> code, int at, int register, int param) {
        var definitions = definitionsAt(m, at, register);
        if (definitions == null) return false;
        if (register == param) return definitions.equals(Set.of(-1));
        if (definitions.size() != 1 || definitions.contains(-1)) return false;
        int copy = definitions.iterator().next();
        var before = definitionsAt(m, copy, param);
        return PARAMETER_COPIES.contains(code.get(copy).getOpcode()) && ((TwoRegisterInstruction) code.get(copy)).getRegisterB() == param &&
            before != null && before.equals(Set.of(-1));
    }

    static final String FONT_LAYOUT_ANCHOR = "Hit OEM font NPE in Paint.setTypeface, keeping previous typeface";
    static final String FONT_REPOSITORY_ANCHOR = "The requested font, %s, does not have a backing source. " +
        "You need to provide either a systemFontName, assetFontName, or a fileDescriptor.";
    static final String FONT_ROBOTO_ANCHOR = "Unable to create roboto typeface: %s";
    static final String TYPEFACE = "Landroid/graphics/Typeface;";
    static final String FONT_COLORS = "Landroid/content/res/ColorStateList;";

    /** CustomFont.kt isFontRobotoCopy: an instance (Context)Typeface copy that logs under the builder's class. */
    static boolean robotoCopy(Method m, String builder) {
        return !AccessFlags.STATIC.isSet(m.getAccessFlags()) && TYPEFACE.equals(m.getReturnType()) &&
            fontParameters(m).equals(List.of("Landroid/content/Context;")) && !builder.equals(m.getDefiningClass()) &&
            instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.CONST_CLASS && builder.equals(ref(i)));
    }

    /**
     * CustomFont.kt isFontRobotoEntry: 591's per-weight instance ()Typeface getter whose one typeface call is
     * create(String, int) on a "sans-serif" name, returned as is at its one return.
     */
    static boolean robotoEntry(Method m) {
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !TYPEFACE.equals(m.getReturnType()) || !m.getParameterTypes().isEmpty() ||
            m.getImplementation() == null) return false;
        var code = instructions(m);
        int at = -1;
        for (int i = 0; i < code.size(); i++)
            if (code.get(i) instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference mr && TYPEFACE.equals(mr.getReturnType())) {
                if (at >= 0) return false;
                at = i;
            }
        if (at < 0 || !(TYPEFACE + "->create(Ljava/lang/String;I)" + TYPEFACE).equals(ref(code.get(at))) ||
            code.get(at).getOpcode() != Opcode.INVOKE_STATIC || at + 1 >= code.size() || code.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return false;
        int name = ((FiveRegisterInstruction) code.get(at)).getRegisterC();
        var named = new ArrayList<Instruction>();
        for (int i = 0; i < at; i++) if (writes(code.get(i), name)) named.add(code.get(i));
        if (named.size() != 1 || !(named.get(0) instanceof ReferenceInstruction r) || !(r.getReference() instanceof StringReference s) ||
            !s.getString().startsWith("sans-serif")) return false;
        int result = ((OneRegisterInstruction) code.get(at + 1)).getRegisterA();
        int returns = 0;
        for (int i = 0; i < code.size(); i++) {
            if (code.get(i).getOpcode() == Opcode.RETURN_OBJECT && (returns++ > 0 || ((OneRegisterInstruction) code.get(i)).getRegisterA() != result)) return false;
            if (i > at + 1 && writes(code.get(i), result)) return false;
        }
        return returns == 1;
    }

    static List<String> fontParameters(Method m) {
        return m.getParameterTypes().stream().map(Object::toString).toList();
    }

    static Set<String> fontCalls(Method m) {
        var calls = new HashSet<String>();
        for (var i : instructions(m)) if (i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference) calls.add(ref(i));
        return calls;
    }

    /**
     * custom_font: Litho's text layout setTypeface, Messenger's typeface repository and its Roboto builder, each the one
     * holder of its string, the by-name lookup that asks that repository, and every Litho text input that hands its
     * EditText a typeface. Mirrors CustomFont.kt.
     */
    static Map<String, List<Method>> customFontHooks(List<ClassDef> classes) {
        var holders = new LinkedHashMap<String, Set<Method>>();
        for (var anchor : List.of(FONT_LAYOUT_ANCHOR, FONT_REPOSITORY_ANCHOR, FONT_ROBOTO_ANCHOR)) holders.put(anchor, new LinkedHashSet<>());
        var byName = new ArrayList<Method>();
        var inputs = new ArrayList<Method>();
        var entries = new ArrayList<Method>();
        var entryClasses = new LinkedHashMap<String, String>();
        boolean entryTwice = false;
        for (var cls : classes) for (var m : cls.getMethods()) {
            if (m.getImplementation() == null) continue;
            for (var i : m.getImplementation().getInstructions())
                if (i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference sr && holders.containsKey(sr.getString()))
                    holders.get(sr.getString()).add(m);
            if (robotoEntry(m)) {
                entries.add(m);
                if (entryClasses.put(cls.getType(), cls.getSuperclass()) != null) entryTwice = true;
            }
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags())) continue;
            var params = fontParameters(m);
            if (TYPEFACE.equals(m.getReturnType()) && params.equals(List.of("Landroid/content/Context;", "Ljava/lang/String;", "I"))) {
                var calls = fontCalls(m);
                if (calls.contains(TYPEFACE + "->create(Ljava/lang/String;I)" + TYPEFACE) && calls.contains(TYPEFACE + "->create(" + TYPEFACE + "I)" + TYPEFACE))
                    byName.add(m);
            }
            if ("V".equals(m.getReturnType()) && params.size() >= 3 && params.subList(0, 3).equals(List.of(FONT_COLORS, FONT_COLORS, TYPEFACE)) &&
                params.contains("Landroid/widget/EditText;") && fontCalls(m).contains("Landroid/widget/TextView;->setTypeface(" + TYPEFACE + "I)V"))
                inputs.add(m);
        }
        var layout = holders.get(FONT_LAYOUT_ANCHOR).size() == 1 ? holders.get(FONT_LAYOUT_ANCHOR).iterator().next() : null;
        if (layout != null && (AccessFlags.STATIC.isSet(layout.getAccessFlags()) || !"V".equals(layout.getReturnType()) ||
            !fontParameters(layout).equals(List.of(TYPEFACE)))) layout = null;
        var repository = holders.get(FONT_REPOSITORY_ANCHOR).size() == 1 ? holders.get(FONT_REPOSITORY_ANCHOR).iterator().next() : null;
        if (repository != null) {
            var params = fontParameters(repository);
            if (!AccessFlags.STATIC.isSet(repository.getAccessFlags()) || !TYPEFACE.equals(repository.getReturnType()) || params.size() != 4 ||
                !params.get(0).startsWith("L") || !params.get(1).equals(repository.getDefiningClass()) || !"I".equals(params.get(3)) ||
                !fontCalls(repository).contains("Ljava/lang/Enum;->name()Ljava/lang/String;")) repository = null;
        }
        // The builder, plus family B's per-weight copies of it (CustomFont.kt robotoBuilders). Nothing if any other holder.
        var robotos = new ArrayList<Method>();
        var builders = holders.get(FONT_ROBOTO_ANCHOR).stream().filter(m -> AccessFlags.STATIC.isSet(m.getAccessFlags()) &&
            TYPEFACE.equals(m.getReturnType()) && (fontParameters(m).equals(List.of("Landroid/content/Context;", "Ljava/lang/Integer;")) ||
            // 590 dropped the builder's unused Context.
            fontParameters(m).equals(List.of("Ljava/lang/Integer;")))).toList();
        if (!entries.isEmpty()) {
            // 591's per-weight entries (CustomFont.kt robotoEntries): one each on an enum and its direct subclasses, and
            // only when no builder holds the log string.
            var bases = new HashSet<String>();
            entryClasses.forEach((type, parent) -> bases.add("Ljava/lang/Enum;".equals(parent) ? type : parent));
            String base = bases.size() == 1 ? bases.iterator().next() : null;
            String baseSuper = base == null ? null : entryClasses.containsKey(base) ? entryClasses.get(base) :
                classes.stream().filter(c -> c.getType().equals(base)).map(ClassDef::getSuperclass).findFirst().orElse(null);
            if (holders.get(FONT_ROBOTO_ANCHOR).isEmpty() && !entryTwice && "Ljava/lang/Enum;".equals(baseSuper)) robotos.addAll(entries);
        } else if (builders.size() == 1) {
            var builder = builders.get(0);
            robotos.add(builder);
            for (var m : holders.get(FONT_ROBOTO_ANCHOR)) if (m != builder) {
                if (robotoCopy(m, builder.getDefiningClass())) robotos.add(m);
                else { robotos.clear(); break; }
            }
        }
        var asked = new ArrayList<Method>();
        if (repository != null) for (var m : byName) {
            boolean asks = false;
            for (var i : instructions(m))
                if (i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference mr &&
                    mr.getDefiningClass().equals(repository.getDefiningClass()) && TYPEFACE.equals(mr.getReturnType()) &&
                    List.of(fontParameters(repository).get(0)).equals(mr.getParameterTypes().stream().map(Object::toString).toList())) asks = true;
            if (asks) asked.add(m);
        }
        var found = new LinkedHashMap<String, List<Method>>();
        found.put("font_layout", layout == null ? List.of() : List.of(layout));
        found.put("font_repository", repository == null ? List.of() : List.of(repository));
        found.put("font_roboto", robotos);
        found.put("font_by_name", asked);
        found.put("font_input", inputs);
        return found;
    }

    static final String STRANGER_THREAD_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;";
    static final String STRANGER_USER = "Lcom/facebook/user/model/User;";
    static final String STRANGER_MESSAGES = "Lcom/facebook/messaging/model/messages/MessagesCollection;";

    /**
     * The compose fragment's send and the type of the field its thread key comes from, or null. Mirrors
     * ConfirmStrangers.kt's confirmStrangersSite: static, void, handed its own class, the trace mark first with nothing
     * branching onto it in a register of four bits that isn't the fragment's, and one field read off the fragment that
     * the thread key is read from within the next two.
     */
    static String strangerParams(Method method) {
        if (!AccessFlags.STATIC.isSet(method.getAccessFlags()) || !"V".equals(method.getReturnType())) return null;
        var types = method.getParameterTypes();
        if (types.size() != 1 || !types.get(0).toString().equals(method.getDefiningClass()) || method.getImplementation() == null) return null;
        var code = instructions(method);
        if (code.isEmpty() || code.get(0).getOpcode() != Opcode.CONST_STRING) return null;
        if (!(((ReferenceInstruction) code.get(0)).getReference() instanceof StringReference mark) || !SEND_CLICKED.equals(mark.getString())) return null;
        int fragment = method.getImplementation().getRegisterCount() - 1;
        int scratch = ((OneRegisterInstruction) code.get(0)).getRegisterA();
        if (scratch > 15 || scratch == fragment || mediaTargets(method).contains(0)) return null;
        var params = new HashSet<String>();
        String type = null;
        for (int at = 0; at < code.size(); at++) {
            var read = code.get(at);
            if (read.getOpcode() != Opcode.IGET_OBJECT || !(((ReferenceInstruction) read).getReference() instanceof FieldReference field)) continue;
            if (!field.getDefiningClass().equals(method.getDefiningClass()) || !field.getType().startsWith("L")) continue;
            if (((TwoRegisterInstruction) read).getRegisterB() != fragment) continue;
            int holder = ((TwoRegisterInstruction) read).getRegisterA();
            for (int next = at + 1; next <= Math.min(at + 2, code.size() - 1); next++) {
                var keyRead = code.get(next);
                if (keyRead.getOpcode() != Opcode.IGET_OBJECT || !(((ReferenceInstruction) keyRead).getReference() instanceof FieldReference key)) continue;
                if (!STRANGER_THREAD_KEY.equals(key.getType()) || !key.getDefiningClass().equals(field.getType()) || ((TwoRegisterInstruction) keyRead).getRegisterB() != holder) continue;
                params.add(field.getDefiningClass() + "->" + field.getName() + ":" + field.getType());
                type = field.getType();
                break;
            }
        }
        return params.size() == 1 ? type : null;
    }

    /** confirm_strangers: the methods the control hooks. Mirrors findConfirmStrangers in ConfirmStrangers.kt. */
    static List<Method> confirmStrangers(List<ClassDef> classes) {
        var sends = new LinkedHashMap<Method, String>();
        for (var cls : classes) for (var method : cls.getMethods()) {
            String params = strangerParams(method);
            if (params != null) sends.put(method, params);
        }
        var known = new HashSet<String>();
        if (!sends.isEmpty()) for (var cls : classes) {
            if (!sends.containsValue(cls.getType())) continue;
            int keys = 0, users = 0, messages = 0;
            for (Field field : cls.getFields()) {
                if (AccessFlags.STATIC.isSet(field.getAccessFlags())) continue;
                if (STRANGER_THREAD_KEY.equals(field.getType())) keys++;
                if (STRANGER_USER.equals(field.getType())) users++;
                if (STRANGER_MESSAGES.equals(field.getType())) messages++;
            }
            if (keys == 1 && users == 1 && messages == 1) known.add(cls.getType());
        }
        var found = new ArrayList<Method>();
        for (var send : sends.entrySet()) if (known.contains(send.getValue())) found.add(send.getKey());
        return found;
    }

    static final String SCREEN_RECORD_OBSERVER = "Lcom/facebook/screenshot/ScreenRecordContentObserver;";
    static final String CHAT_HEAD_SERVICE = "Lcom/facebook/messaging/chatheads/service/ChatHeadService;";
    static final String INSTANTS_FILTER_SHEET = "Lcom/facebook/messaging/quicksnap/consumption/viewer/uicomponents/MsgrInstantsFilterDetailsSheet;";
    static final String ADD_SCREEN_RECORDING_CALLBACK =
        "Landroid/view/WindowManager;->addScreenRecordingCallback(Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)I";

    /**
     * allow_screenshot's recording sites (#262): the media store recording observer's instance onChange(boolean, Uri), the
     * chat head service's instance (Intent) step that loads EXTRA_SCREENSHOT_BLOCKED and calls getBooleanExtra, the Instants
     * filter details sheet's instance no-argument step that loads FLAG_SECURE and calls Window.addFlags, all void, and
     * Android 15's recording Consumer: of the classes implementing Consumer whose only instance field has the type of the
     * one class calling addScreenRecordingCallback, the single one with one instance void accept(Object) and no switch in
     * it. Mirrors ScreenRecording.kt.
     */
    static List<Method> screenRecordingSites(List<ClassDef> classes) {
        var sites = new ArrayList<Method>();
        var detectors = new LinkedHashSet<String>();
        var named = Set.of(SCREEN_RECORD_OBSERVER, CHAT_HEAD_SERVICE, INSTANTS_FILTER_SHEET);
        for (var cls : classes) for (var method : cls.getMethods()) {
            var impl = method.getImplementation();
            if (impl == null) continue;
            String type = cls.getType();
            boolean site = named.contains(type);
            boolean secure = false, addFlags = false, booleanExtra = false, extra = false;
            for (var i : impl.getInstructions()) {
                if (site && i instanceof NarrowLiteralInstruction lit && lit.getNarrowLiteral() == 0x2000) secure = true;
                if (!(i instanceof ReferenceInstruction ri)) continue;
                if (ri.getReference() instanceof MethodReference mr) {
                    if ("addScreenRecordingCallback".equals(mr.getName()) && ADD_SCREEN_RECORDING_CALLBACK.equals(mr.toString())) detectors.add(type);
                    if (site && "Landroid/view/Window;->addFlags(I)V".equals(mr.toString())) addFlags = true;
                    if (site && "Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z".equals(mr.toString())) booleanExtra = true;
                } else if (site && ri.getReference() instanceof StringReference sr &&
                    "com.facebook.orca.chatheads.EXTRA_SCREENSHOT_BLOCKED".equals(sr.getString())) extra = true;
            }
            if (!site || !"V".equals(method.getReturnType()) || AccessFlags.STATIC.isSet(method.getAccessFlags())) continue;
            var params = new ArrayList<String>();
            for (var t : method.getParameterTypes()) params.add(t.toString());
            if ((type.equals(SCREEN_RECORD_OBSERVER) && "onChange".equals(method.getName()) && params.equals(List.of("Z", "Landroid/net/Uri;"))) ||
                (type.equals(CHAT_HEAD_SERVICE) && params.equals(List.of("Landroid/content/Intent;")) && extra && booleanExtra) ||
                (type.equals(INSTANTS_FILTER_SHEET) && params.isEmpty() && secure && addFlags)) sites.add(method);
        }
        if (detectors.size() != 1) return sites;
        String detector = detectors.iterator().next();
        var consumers = new ArrayList<Method>();
        for (var cls : classes) {
            if (!cls.getInterfaces().contains("Ljava/util/function/Consumer;")) continue;
            var fields = new ArrayList<String>();
            for (Field field : cls.getFields()) if (!AccessFlags.STATIC.isSet(field.getAccessFlags())) fields.add(field.getName() + ":" + field.getType());
            boolean plain = fields.size() == 1 && fields.get(0).endsWith(":" + detector);
            boolean merged = fields.size() == 2 && fields.contains("$t:I") && fields.stream().filter(f -> f.endsWith(":Ljava/lang/Object;")).count() == 1;
            if (!plain && !merged) continue;
            Method accept = null;
            int accepts = 0;
            for (var m : cls.getMethods()) {
                if (m.getImplementation() == null || !"accept".equals(m.getName()) || !"V".equals(m.getReturnType()) ||
                    AccessFlags.STATIC.isSet(m.getAccessFlags())) continue;
                var params = new ArrayList<String>();
                for (var t : m.getParameterTypes()) params.add(t.toString());
                if (!params.equals(List.of("Ljava/lang/Object;"))) continue;
                accept = m;
                accepts++;
            }
            if (accepts != 1) continue;
            boolean switches = false;
            for (var i : accept.getImplementation().getInstructions())
                if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) switches = true;
            if (switches) continue;
            boolean caseRead = mergedCaseRead(accept) >= 0;
            if (plain && !caseRead) consumers.add(accept);
            else if (merged && detector.equals(recordingDetectorCase(accept))) consumers.add(accept);
        }
        if (consumers.size() == 1) sites.add(consumers.get(0));
        return sites;
    }

    /** The register a merged lambda's accept reads `$t` off this into as its first instruction, or -1. Mirrors mergedCaseRead. */
    static int mergedCaseRead(Method m) {
        var code = instructions(m);
        if (code.isEmpty() || code.get(0).getOpcode() != Opcode.IGET || !(code.get(0) instanceof ReferenceInstruction r) ||
            !(r.getReference() instanceof FieldReference f) || !f.getDefiningClass().equals(m.getDefiningClass()) || !"$t".equals(f.getName()) ||
            !"I".equals(f.getType()) || ((TwoRegisterInstruction) code.get(0)).getRegisterB() != m.getImplementation().getRegisterCount() - 2) return -1;
        return ((TwoRegisterInstruction) code.get(0)).getRegisterA();
    }

    /**
     * The class the zero case of a merged recording accept casts its held Object to, or null. Mirrors recordingDetectorEntry:
     * `$t` read first, an if-eqz or if-nez on it second, every cast of the Object field inside the zero case, one cast type,
     * and only the selecting branch landing where that case starts.
     */
    static String recordingDetectorCase(Method m) {
        int selector = mergedCaseRead(m);
        var code = instructions(m);
        if (selector < 0 || code.size() < 3) return null;
        var branch = code.get(1);
        if ((branch.getOpcode() != Opcode.IF_EQZ && branch.getOpcode() != Opcode.IF_NEZ) || ((OneRegisterInstruction) branch).getRegisterA() != selector) return null;
        int[] addresses = new int[code.size() + 1];
        for (int i = 0; i < code.size(); i++) addresses[i + 1] = addresses[i] + code.get(i).getCodeUnits();
        int jump = -1;
        for (int i = 0; i < code.size(); i++) if (addresses[i] == addresses[1] + ((OffsetInstruction) branch).getCodeOffset()) jump = i;
        if (jump <= 2) return null;
        int entry = branch.getOpcode() == Opcode.IF_EQZ ? jump : 2;
        int from = entry == jump ? jump : 2, to = entry == jump ? code.size() : jump;
        int self = m.getImplementation().getRegisterCount() - 2;
        var types = new HashSet<String>();
        for (int at = 0; at + 1 < code.size(); at++) {
            if (code.get(at).getOpcode() != Opcode.IGET_OBJECT || !(((ReferenceInstruction) code.get(at)).getReference() instanceof FieldReference held) ||
                !held.getDefiningClass().equals(m.getDefiningClass()) || !"Ljava/lang/Object;".equals(held.getType()) ||
                ((TwoRegisterInstruction) code.get(at)).getRegisterB() != self || code.get(at + 1).getOpcode() != Opcode.CHECK_CAST ||
                ((OneRegisterInstruction) code.get(at + 1)).getRegisterA() != ((TwoRegisterInstruction) code.get(at)).getRegisterA()) continue;
            if (at < from || at >= to) return null;
            types.add(((ReferenceInstruction) code.get(at + 1)).getReference().toString());
        }
        if (types.size() != 1) return null;
        int landings = 0;
        for (int i = 0; i < code.size(); i++) if (code.get(i) instanceof OffsetInstruction o &&
            code.get(i).getOpcode() != Opcode.PACKED_SWITCH && code.get(i).getOpcode() != Opcode.SPARSE_SWITCH &&
            addresses[i] + o.getCodeOffset() == addresses[entry]) landings++;
        if (landings != (entry == jump ? 1 : 0)) return null;
        return types.iterator().next();
    }
}
