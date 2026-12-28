package app.nicoid.patches;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.util.*;
/** The old diagnostics-only observer tries three now-absent class names. Only exempt those exact
 * guarded string loads; a real type reference, another caller, or an unguarded lookup must fail. */
final class CastObserver265 {
    static Set<Integer> guarded(Method m) {
        if(!m.getDefiningClass().equals("Le/e/a/CastDiagnostics;")||!m.getName().equals("sent")||
            !m.getParameterTypes().equals(Collections.singletonList("Ljava/lang/Object;"))||!m.getReturnType().equals("V"))
            return Collections.emptySet();
        MethodImplementation code=m.getImplementation();
        if(code==null || code.getTryBlocks().size()!=1)return Collections.emptySet();
        TryBlock<? extends ExceptionHandler> t=code.getTryBlocks().get(0);
        if(t.getExceptionHandlers().size()!=1)return Collections.emptySet();
        ExceptionHandler h=t.getExceptionHandlers().get(0);
        if(!"Ljava/lang/ReflectiveOperationException;".equals(h.getExceptionType()))return Collections.emptySet();
        List<Instruction> ins=new ArrayList<Instruction>();List<Integer> off=new ArrayList<Integer>();int p=0;
        for(Instruction i:code.getInstructions()){ins.add(i);off.add(p);p+=i.getCodeUnits();}
        int handler=off.indexOf(h.getHandlerCodeAddress());
        // Catch path has no jumps, throws, mutations or callbacks other than diagnostic string building + logging.
        if(handler<0)return Collections.emptySet();
        String[] ops={"MOVE_EXCEPTION","NEW_INSTANCE","INVOKE_DIRECT","CONST_STRING","INVOKE_VIRTUAL","MOVE_RESULT_OBJECT",
            "INVOKE_VIRTUAL","MOVE_RESULT_OBJECT","INVOKE_VIRTUAL","MOVE_RESULT_OBJECT","INVOKE_VIRTUAL","MOVE_RESULT_OBJECT",
            "INVOKE_VIRTUAL","MOVE_RESULT_OBJECT","INVOKE_STATIC","RETURN_VOID"};
        if(ins.size()-handler!=ops.length)return Collections.emptySet();
        String[] refs={"Ljava/lang/StringBuilder;","Ljava/lang/StringBuilder;-><init>()V","Cast: send observer unavailable: ",
            "Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;","Ljava/lang/Object;->getClass()Ljava/lang/Class;",
            "Ljava/lang/Class;->getSimpleName()Ljava/lang/String;","Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;",
            "Ljava/lang/StringBuilder;->toString()Ljava/lang/String;","Le/e/a/CastDiagnostics;->record(Ljava/lang/String;)V"};
        int r=0;
        for(int j=0;j<ops.length;j++){
            Instruction i=ins.get(handler+j);
            if(!i.getOpcode().name().equals(ops[j]))return Collections.emptySet();
            if(i instanceof ReferenceInstruction){
                Reference ref=((ReferenceInstruction)i).getReference();
                String s=ref instanceof StringReference?((StringReference)ref).getString():ref.toString();
                if(r>=refs.length||!refs[r++].equals(s))return Collections.emptySet();
            }
        }
        if(r!=refs.length)return Collections.emptySet();
        Set<Integer> ok=new HashSet<Integer>();Set<String> names=new HashSet<String>(Arrays.asList("e.d.b.b.e.k.k","e.d.b.b.e.k.j","e.d.b.b.e.k.g"));
        for(int j=0;j+1<ins.size();j++){
            Instruction a=ins.get(j),b=ins.get(j+1);int codeOffset=off.get(j);
            if(codeOffset<t.getStartCodeAddress()||off.get(j+1)+b.getCodeUnits()>t.getStartCodeAddress()+t.getCodeUnitCount())continue;
            if(a.getOpcode()!=Opcode.CONST_STRING&&a.getOpcode()!=Opcode.CONST_STRING_JUMBO)continue;
            String s=((StringReference)((ReferenceInstruction)a).getReference()).getString();
            if(!names.contains(s)||b.getOpcode()!=Opcode.INVOKE_STATIC)continue;
            FiveRegisterInstruction call=(FiveRegisterInstruction)b;
            if(call.getRegisterCount()!=1||call.getRegisterC()!=((OneRegisterInstruction)a).getRegisterA())continue;
            if(!((ReferenceInstruction)b).getReference().toString().equals("Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;"))continue;
            names.remove(s);ok.add(codeOffset);
        }
        return names.isEmpty()?ok:Collections.<Integer>emptySet();
    }
}
