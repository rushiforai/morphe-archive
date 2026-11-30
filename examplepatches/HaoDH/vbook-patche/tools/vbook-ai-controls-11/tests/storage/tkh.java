public abstract class tkh {private final int arity;public tkh(int arity,Object continuation){this.arity=arity;}public int getArity(){return arity;}public abstract Object invokeSuspend(Object value);}
