package app.nicoid.patches;

import app.morphe.patcher.patch.PatchFunctionsKt;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.util.*;

/** Prove surviving callers resolve across same-named class replacements, not just owner type survival. */
final class CastMembers265 {
    private final Map<String,ClassDef> next;
    private final Set<String> removed;
    CastMembers265(Set<String> removed,Map<String,ClassDef> next){this.removed=removed;this.next=next;}
    boolean replaced(Reference r){
        String o=r instanceof MethodReference?((MethodReference)r).getDefiningClass():((FieldReference)r).getDefiningClass();
        return next.containsKey(o)&&removed.contains(o);
    }
    void check(Reference r){check(r,null,0);}
    // kind: no call instruction, static, instance, invoke-interface, invoke-virtual, invoke-direct.
    void check(Reference r,String caller,int kind){
        String owner=r instanceof MethodReference?((MethodReference)r).getDefiningClass():((FieldReference)r).getDefiningClass();
        if(!removed.contains(owner)||!next.containsKey(owner))return;
        ClassDef declared=next.get(owner);
        if(caller!=null && (declared.getAccessFlags()&1)==0 && !samePackage(owner,caller))
            throw new IllegalStateException("Cast migration: inaccessible replacement owner "+owner);
        if((kind==3&&(declared.getAccessFlags()&0x200)==0)||(kind==4&&(declared.getAccessFlags()&0x200)!=0))
            throw new IllegalStateException("Cast migration: incompatible invoke owner "+r);
        if(resolve(owner,r,new HashSet<String>(),caller,kind)!=1)throw new IllegalStateException("Cast migration: unresolved replacement member "+r);
    }
    private static boolean samePackage(String a,String b){
        int slash=a.lastIndexOf('/');return slash==b.lastIndexOf('/')&&a.regionMatches(0,b,0,slash+1);
    }
    private boolean compatible(ClassDef defining,int flags,String caller,int kind) {
        if(kind!=0 && ((flags&8)!=0)!=(kind==1))return false;
        if(kind==3||kind==4)if((flags&2)!=0)return false;
        if(caller==null||(flags&1)!=0||defining.getType().equals(caller))return true;
        if((flags&2)!=0)return false;
        String t=defining.getType();
        if(samePackage(t,caller))return true;
        if((flags&4)==0)return false;
        // Protected cross-package access requires a provable caller subclass.
        Set<String> seen=new HashSet<String>();
        for(String c=caller;c!=null&&seen.add(c);){
            if(c.equals(t))return true;
            ClassDef d=next.get(c);
            if(d==null)d=PatchFunctionsKt.classDefByOrNull(c);
            if(d==null)return false;
            c=d.getSuperclass();
        }return false;
    }
    // -1 = matching member with incompatible access/kind; never fall through to another parent.
    private int resolve(String type,Reference r,Set<String> seen,String caller,int kind) {
        if(type==null||!seen.add(type))return 0;
        ClassDef d=next.get(type);
        if(d==null){if(removed.contains(type))return 0;d=PatchFunctionsKt.classDefByOrNull(type);}
        if(d==null)return 0; // no unverified inheritance through an absent platform type
        if(r instanceof MethodReference){
            MethodReference want=(MethodReference)r;
            for(Method m:d.getMethods()) if(want.getName().equals(m.getName())&&want.getReturnType().equals(m.getReturnType())&&
                    want.getParameterTypes().equals(m.getParameterTypes())){
                String name=m.getName();
                if(kind!=0 && ("<clinit>".equals(name) || (name.equals("<init>")&&kind!=5)
                        || (kind==5&&!name.equals("<init>")&&(m.getAccessFlags()&2)==0)))return -1;
                return compatible(d,m.getAccessFlags(),caller,kind)?1:-1;
            }
            if(want.getName().startsWith("<")||kind==5)return 0;
        }else{
            FieldReference want=(FieldReference)r;
            for(Field f:d.getFields())if(want.getName().equals(f.getName())&&want.getType().equals(f.getType()))return compatible(d,f.getAccessFlags(),caller,kind)?1:-1;
        }
        int found;
        if(r instanceof MethodReference){
            found=resolve(d.getSuperclass(),r,seen,caller,kind);if(found!=0)return found;
        }
        for(String i:d.getInterfaces()){
            found=resolve(i,r,seen,caller,kind);if(found!=0)return found;
        }
        if(r instanceof FieldReference)return resolve(d.getSuperclass(),r,seen,caller,kind);
        return 0;
    }
}
