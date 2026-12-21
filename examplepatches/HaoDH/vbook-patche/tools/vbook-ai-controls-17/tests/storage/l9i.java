public abstract class l9i {private final int arity;public l9i(int arity,Object continuation){this.arity=arity;}public int getArity(){return arity;}public abstract Object invokeSuspend(Object value);}
