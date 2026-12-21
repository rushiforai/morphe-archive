public abstract class igj {private final int arity;public igj(int arity,Object continuation){this.arity=arity;}public int getArity(){return arity;}public abstract Object invokeSuspend(Object value);}
