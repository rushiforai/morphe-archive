public abstract class eai {private final int arity;public eai(int arity,Object continuation){this.arity=arity;}public int getArity(){return arity;}public abstract Object invokeSuspend(Object value);}
