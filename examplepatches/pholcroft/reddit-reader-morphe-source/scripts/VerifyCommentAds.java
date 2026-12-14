import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import java.io.File;
import java.util.*;
import static com.android.tools.smali.dexlib2.Opcode.*;

/** Exercise both sides of the hidden-ads branch in the final Reddit 2640091 DEX. */
class VerifyCommentAds {
    static final String VM = "Lcom/reddit/comments/presentation/CommentsViewModel;";
    static final String LOADER = "Lcom/reddit/ads/impl/postdetail/b;";
    static final String EMPTY = "Lcom/reddit/ads/impl/postdetail/RedditPostDetailAdLoader$loadPostDetailAds$2;";
    static final String HIDE = "Lapp/morphe/extension/reddit/patches/HideAdsPatch;->hideCommentAds()Z";
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    static String ref(Instruction i) {
        return i instanceof ReferenceInstruction r ? r.getReference().toString() : "";
    }
    static int target(List<Instruction> ins, int index) {
        int remaining = ((OffsetInstruction) ins.get(index)).getCodeOffset();
        check(remaining > 0, "Expected forward jump");
        while (remaining > 0) remaining -= ins.get(index++).getCodeUnits();
        check(remaining == 0, "Jump inside instruction");
        return index;
    }
    static void checkLoader(List<Instruction> ins) {
        check(ref(ins.get(0)).equals(HIDE), "Missing comment ad preference at loader");
        check(ins.get(1).getOpcode() == MOVE_RESULT && ins.get(2).getOpcode() == IF_EQZ
                && ((OneRegisterInstruction) ins.get(1)).getRegisterA() == ((OneRegisterInstruction) ins.get(2)).getRegisterA(),
                "Preference should branch on false");
        int stock = target(ins, 2);
        check(ref(ins.get(stock)).equals("Lyg20;->a:Ljava/lang/String;"), "Off must reach original ad logic");
        check(ins.get(3).getOpcode() == CONST_4 && ((NarrowLiteralInstruction) ins.get(3)).getNarrowLiteral() == 0,
                "Missing null continuation");
        check(ins.get(4).getOpcode() == GOTO, "On must jump directly over the network path");
        int empty = target(ins, 4);
        check(ins.get(empty).getOpcode() == NEW_INSTANCE && ref(ins.get(empty)).equals(EMPTY)
                && ref(ins.get(empty+1)).equals(EMPTY+"-><init>(Lurc;)V")
                && ((FiveRegisterInstruction) ins.get(empty+1)).getRegisterD() == ((OneRegisterInstruction) ins.get(3)).getRegisterA()
                && ref(ins.get(empty+2)).equals("Lneb0;") && ins.get(empty+4).getOpcode() == RETURN_OBJECT,
                "On must return Reddit's empty result flow");
    }
    public static void main(String[] args) throws Exception {
        var apk = DexFileFactory.loadDexContainer(new File(args[0]), null);
        Set<String> expected = Set.of(VM, LOADER, EMPTY);
        Set<String> found = new HashSet<>();
        for (var name : apk.getDexEntryNames()) {
            for (var cls : apk.getEntry(name).getDexFile().getClasses()) {
                String owner = cls.getType();
                if (!expected.contains(owner)) continue;
                for (var m : cls.getMethods()) {
                    if (m.getImplementation() == null) continue;
                    List<Instruction> ins = new ArrayList<>();
                    m.getImplementation().getInstructions().forEach(ins::add);
                    if (owner.equals(VM) && m.getName().equals("K") && m.getParameterTypes().equals(List.of("Z","Li7c;","I"))) {
                        check(ins.stream().noneMatch(i -> ref(i).equals(HIDE))
                                && ins.stream().anyMatch(i -> ref(i).contains("LoadAdsCombinedCall")),
                                "Hidden ads still skip the comment loader");
                    } else if (owner.equals(LOADER) && m.getName().equals("b") && m.getParameterTypes().equals(List.of("Lyg20;"))) {
                        checkLoader(ins);
                    } else if (owner.equals(EMPTY) && m.getName().equals("invokeSuspend")) {
                        int ctor = 0;
                        while (ctor < ins.size() && !ref(ins.get(ctor)).startsWith("Lzg20;-><init>(")) ctor++;
                        check(ctor >= 4 && ctor < ins.size(), "Missing native ad result");
                        int start = ((RegisterRangeInstruction) ins.get(ctor)).getStartRegister();
                        for (int j = 0; j < 4; j++) {
                            var value = ins.get(ctor - 4 + j);
                            check(value.getOpcode() == CONST_4 && ((NarrowLiteralInstruction) value).getNarrowLiteral() == 0
                                    && ((OneRegisterInstruction) value).getRegisterA() == start + 1 + j,
                                    "Expected empty links and ad views");
                        }
                        check(ins.stream().anyMatch(i -> ref(i).startsWith("Lltj;->emit(")
                                && ((FiveRegisterInstruction) i).getRegisterD() == start), "No native empty emission");
                    } else continue;
                    found.add(owner);
                }
            }
        }
        check(found.equals(expected), "Missing method " + found);
        System.out.println("Verified comment loader, native empty flow and original ads-on route.");
    }
}
