public abstract class t4i {private final int arity;public t4i(int arity,Object continuation){this.arity=arity;}public int getArity(){return arity;}public abstract Object invokeSuspend(Object value);}
