.class public final synthetic Lcom/google/common/util/concurrent/AbstractFuture$UnsafeAtomicHelper$2;
.super Ljava/lang/Object;

.method public static synthetic m(Lsun/misc/Unsafe;Ljava/lang/Object;JLjava/lang/Object;Ljava/lang/Object;)Z
    .registers 7
    :retry
    invoke-virtual/range {p0 .. p5}, Lsun/misc/Unsafe;->compareAndSwapObject(Ljava/lang/Object;JLjava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :check_value
    const/4 p0, 0x1
    return p0
    :check_value
    invoke-virtual {p0, p1, p2, p3}, Lsun/misc/Unsafe;->getObject(Ljava/lang/Object;J)Ljava/lang/Object;
    move-result-object v0
    if-eq v0, p4, :retry
    const/4 p0, 0x0
    return p0
.end method
