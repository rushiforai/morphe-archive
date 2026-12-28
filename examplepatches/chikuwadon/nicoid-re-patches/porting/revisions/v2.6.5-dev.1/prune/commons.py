"""Transform the verified previous Commons scanner; preserve every semantic guard on the old host."""
from pathlib import Path
from hashlib import sha256
def make(output):
    path=Path(__file__).resolve().parents[2]/'v2.6.3-dev.8/stock/LegacyCommonsClosure8.java'
    data=path.read_bytes()
    if sha256(data).hexdigest()!='c0f49f67d35e9a7f9495e2b1b151b7482ba70fcbc30a2f1c10c9ad7110ed766f':raise ValueError('wrong Commons review source')
    s=data.decode()
    def replace(old,new):
        nonlocal s
        if s.count(old)!=1:raise ValueError('Commons source drift: '+old[:50])
        s=s.replace(old,new)
    # Produce the same owner, declaration, 19-caller, closure and delegation proofs without
    # allocating a formatted signature for each unrelated invocation in the entire target.
    # Do not build an error-only diagnostic string for millions of successful scalar checks.
    replace('require(!mentions(s),"external legacy Commons reference "+who);','if(mentions(s))throw new IllegalStateException("external legacy Commons reference "+who);')
    replace('private static void reference(Reference r,String caller,String opcode,Set<String> hits){','''private static void reference(Reference r,String caller,com.android.tools.smali.dexlib2.iface.Method enclosing,String opcode,Set<String> hits){''')
    replace('String s=FMT.getMethodDescriptor((MethodReference)r);if(s.equals(ROOT+"->"+SIG))','''MethodReference mr=(MethodReference)r;
   if(ROOT.equals(mr.getDefiningClass())&&FMT.getMethodDescriptor(mr).equals(ROOT+"->"+SIG))''')
    replace('hits.add(caller);return;}forbid(s,caller);','''hits.add(FMT.getMethodDescriptor(enclosing));return;}
   forbid(mr.getDefiningClass(),caller);forbid(mr.getName(),caller);forbid(mr.getReturnType(),caller);for(CharSequence p:mr.getParameterTypes())forbid(p.toString(),caller);''')
    replace('else if(r instanceof FieldReference)forbid(FMT.getFieldDescriptor((FieldReference)r),caller);','''else if(r instanceof FieldReference){FieldReference f=(FieldReference)r;forbid(f.getDefiningClass(),caller);forbid(f.getName(),caller);forbid(f.getType(),caller);}''')
    replace('else if(r!=null)forbid(r.toString(),caller);','else if(r!=null)forbid(FMT.getReference(r),caller);')
    replace('forbid(v.toString(),who);','forbid(FMT.getEncodedValue(v),who);')
    replace('String caller=FMT.getMethodDescriptor(m);','String caller=t;')
    replace('getReference(),caller,op.getOpcode().name,hits)','getReference(),caller,m,op.getOpcode().name,hits)')
    replace('getReference2(),caller,op.getOpcode().name,hits)','getReference2(),caller,m,op.getOpcode().name,hits)')
    # Both public and legacy run identical prepare logic. Public applies it to LOCAL slots
    # only and commits *after* the exception/rollback scope of the optional preparation.
    o=s.index(' @SuppressWarnings("unchecked") public static void apply(Object context){')
    s=s[:o]+s[o:].replace(' @SuppressWarnings("unchecked") public static void apply(Object context){',''' public static void apply(Object context){
  if(!CastRoute265.publicRoute()){applyMap(context,null);return;}
  try {
   PublicPrune265.Host host=new PublicPrune265.Host(context);
   Map<String,Object> before=host.snapshot(),plan=new LinkedHashMap<String,Object>();
   for(Map.Entry<String,Object> e:before.entrySet())
     plan.put(e.getKey(),new PublicPrune265.Slot(((PublicPrune265.Slot)e.getValue()).before));
   if(!applyMap(null,plan))return; // all operations so far on detached slots
   host.commit(before,plan); // never swallow mutations or retry against the legacy backend
  }catch(Exception|LinkageError err){throw new IllegalStateException("Public Commons commit failed; do not emit APK",err);}
 }
 @SuppressWarnings("unchecked") private static boolean applyMap(Object context,Map<String,Object> shadow){''',1)
    replace('Object pc=LegacyOkHttpPrune262.patcherMethod','if(shadow!=null)map=shadow;else {Object pc=LegacyOkHttpPrune262.patcherMethod')
    replace('.invoke(pc);\n   Set<String> old=', '.invoke(pc);}\n   Set<String> old=')
    replace('19 external callers).");','19 external callers).");return true;')
    replace('compatibility closure: "+error.getMessage());','compatibility closure: "+error.getMessage());return false;')
    output.write_text(s)
