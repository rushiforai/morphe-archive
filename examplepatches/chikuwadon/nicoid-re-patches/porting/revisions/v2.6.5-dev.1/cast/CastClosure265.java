package app.nicoid.patches;

import app.morphe.patcher.patch.BytecodePatchContext;
import com.android.tools.smali.dexlib2.ValueType;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.debug.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.iface.value.*;
import java.util.*;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;

/** Read-only per-invocation closure. Only definitions surviving the planned replacement matter. */
final class CastClosure265 implements Function1<ClassDef,Unit> {
    final Set<String> discarded, dead, dotted; String owner; final CastMembers265 members;
    CastClosure265(Set<String> discarded,Set<String> payload,CastMembers265 members) {
        this.members=members;
        this.discarded=discarded;dead=new HashSet<String>(discarded);dead.removeAll(payload);
        dotted=new HashSet<String>();for(String t:dead)dotted.add(t.substring(1,t.length()-1).replace('/','.'));
    }
    private void fail(String s){throw new IllegalStateException("Cast migration: reference to removed "+s+" in "+owner);}
    void type(String s) {
        if(s==null||s.isEmpty())return;
        int i=0;while(i<s.length()&&s.charAt(i)=='[')i++;
        if(i!=0)s=s.substring(i);
        if(dead.contains(s))fail(s);
    }
    private void signature(String s) {
        if(s==null)return;
        for(int i=s.indexOf('L');i>=0;i=s.indexOf('L',i+1)){
            int e=i+1;while(e<s.length() && ";<>:".indexOf(s.charAt(e))<0)e++;
            if(e<s.length() && dead.contains(s.substring(i,e)+";"))fail(s);
        }
    }
    void text(String s) {
        if(s!=null && (dead.contains(s)||dotted.contains(s)))fail(s);
        if(s!=null && (s.startsWith("[")||s.startsWith("L")||s.startsWith("(")))signature(s);
    }
    private void annotation(BasicAnnotation a){type(a.getType());for(AnnotationElement e:a.getElements())encoded(e.getValue());}
    private void anns(Iterable<? extends Annotation> a){for(Annotation q:a)annotation(q);}
    private void encoded(EncodedValue v){
        if(v==null)return;
        switch(v.getValueType()){
        case ValueType.ARRAY: for(EncodedValue e:((ArrayEncodedValue)v).getValue())encoded(e); return;
        case ValueType.ANNOTATION: annotation((AnnotationEncodedValue)v); return;
        case ValueType.TYPE:type(((TypeEncodedValue)v).getValue());return;
        case ValueType.STRING:text(((StringEncodedValue)v).getValue());return;
        case ValueType.FIELD:ref(((FieldEncodedValue)v).getValue());return;
        case ValueType.ENUM:ref(((EnumEncodedValue)v).getValue());return;
        case ValueType.METHOD:ref(((MethodEncodedValue)v).getValue());return;
        case ValueType.METHOD_HANDLE:ref(((MethodHandleEncodedValue)v).getValue());return;
        case ValueType.METHOD_TYPE:ref(((MethodTypeEncodedValue)v).getValue());return;
        case ValueType.BYTE:case ValueType.SHORT:case ValueType.CHAR:case ValueType.INT:case ValueType.LONG:case ValueType.FLOAT:case ValueType.DOUBLE:case ValueType.NULL:case ValueType.BOOLEAN:return;
        default:throw new IllegalStateException("Cast migration: unrecognized encoded value");
        }
    }
    private void methodTypes(String r,Iterable<? extends CharSequence> a){type(r);for(CharSequence p:a)type(p.toString());}
    private void ref(Reference r){ref(r,0);}
    private void insn(ReferenceInstruction x){
        Reference r=x.getReference();int kind=0;
        if((r instanceof MethodReference||r instanceof FieldReference)&&members.replaced(r)){
            String op=x.getOpcode().name();
            if(op.startsWith("INVOKE_STATIC")||op.startsWith("SGET")||op.startsWith("SPUT"))kind=1;
            else if(op.startsWith("INVOKE_INTERFACE"))kind=3;
            else if(op.startsWith("INVOKE_VIRTUAL"))kind=4;
            else if(op.startsWith("INVOKE_DIRECT"))kind=5;
            else kind=2;
        }
        ref(r,kind);
    }
    private void ref(Reference r,int kind){
        if(r instanceof MethodReference){MethodReference m=(MethodReference)r;members.check(m,owner,kind);type(m.getDefiningClass());methodTypes(m.getReturnType(),m.getParameterTypes());}
        else if(r instanceof FieldReference){FieldReference f=(FieldReference)r;members.check(f,owner,kind);type(f.getDefiningClass());type(f.getType());}
        else if(r instanceof TypeReference)type(((TypeReference)r).getType());
        else if(r instanceof StringReference)text(((StringReference)r).getString());
        else if(r instanceof MethodProtoReference){MethodProtoReference p=(MethodProtoReference)r;methodTypes(p.getReturnType(),p.getParameterTypes());}
        else if(r instanceof MethodHandleReference){
            MethodHandleReference h=(MethodHandleReference)r;int t=h.getMethodHandleType();
            // DEX method-handle kinds 0/1/4 static; 2/3 instance field; 5 virtual, 6/7 direct, 8 interface.
            if(t<0||t>8)throw new IllegalStateException("Cast migration: unknown method-handle kind");
            ref(h.getMemberReference(),t==0||t==1||t==4?1:t==8?3:t==5?4:t==6||t==7?5:2);
        }
        else if(r instanceof CallSiteReference){CallSiteReference c=(CallSiteReference)r;ref(c.getMethodHandle());ref(c.getMethodProto());for(EncodedValue e:c.getExtraArguments())encoded(e);}
        else throw new IllegalStateException("Cast migration: unrecognized reference");
    }
    public Unit invoke(ClassDef c){
        if(discarded.contains(c.getType()))return Unit.INSTANCE;
        owner=c.getType();type(c.getSuperclass());for(String i:c.getInterfaces())type(i);anns(c.getAnnotations());
        for(Field f:c.getFields()){type(f.getType());anns(f.getAnnotations());encoded(f.getInitialValue());}
        for(Method m:c.getMethods()){
            type(m.getReturnType());anns(m.getAnnotations());
            for(MethodParameter p:m.getParameters()){type(p.getType());anns(p.getAnnotations());signature(p.getSignature());}
            MethodImplementation impl=m.getImplementation();if(impl==null)continue;
            Set<Integer> observer=CastObserver265.guarded(m);int pos=0;
            for(Instruction x:impl.getInstructions()){
                if(x instanceof ReferenceInstruction && (observer.isEmpty()||!observer.contains(pos)))insn((ReferenceInstruction)x);
                if(x instanceof DualReferenceInstruction)ref(((DualReferenceInstruction)x).getReference2());
                pos+=x.getCodeUnits();
            }
            for(TryBlock<? extends ExceptionHandler> t:impl.getTryBlocks())for(ExceptionHandler h:t.getExceptionHandlers())type(h.getExceptionType());
            for(DebugItem x:impl.getDebugItems())if(x instanceof LocalInfo){LocalInfo l=(LocalInfo)x;type(l.getType());signature(l.getSignature());}
        }
        return Unit.INSTANCE;
    }
}
