.class public Lnjp;
.super Ljava/lang/ref/PhantomReference;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final a:Lxin;


# instance fields
.field private final b:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "AutoCloseableReference"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnjp;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/lang/AutoCloseable;Z)V
    .locals 2

    .line 1
    sget-object v0, Lnjr;->b:Lnjr;

    .line 2
    .line 3
    iget-object v1, v0, Lnjr;->c:Ljava/lang/ref/ReferenceQueue;

    .line 4
    .line 5
    invoke-direct {p0, p1, v1}, Ljava/lang/ref/PhantomReference;-><init>(Ljava/lang/Object;Ljava/lang/ref/ReferenceQueue;)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Lnjp;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 14
    .line 15
    new-instance v1, Lnjt;

    .line 16
    .line 17
    invoke-direct {v1, p2}, Lnjt;-><init>(Z)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    invoke-virtual {p2}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    iput-object p2, v1, Lnjt;->b:Ljava/lang/String;

    .line 29
    .line 30
    invoke-static {p1}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    iput p1, v1, Lnjt;->c:I

    .line 35
    .line 36
    iget-object p1, v0, Lnjr;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 37
    .line 38
    invoke-virtual {p1, p0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    if-eqz p0, :cond_0

    .line 43
    .line 44
    sget-object p0, Lnjr;->a:Lxin;

    .line 45
    .line 46
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lxij;

    .line 51
    .line 52
    const/16 p1, 0x5b

    .line 53
    .line 54
    const-string p2, "AutoCloseableTracker.java"

    .line 55
    .line 56
    const-string v0, "com/google/android/libraries/inputmethod/closeable/AutoCloseableTracker"

    .line 57
    .line 58
    const-string v1, "registerReference"

    .line 59
    .line 60
    invoke-interface {p0, v0, v1, p1, p2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxij;

    .line 65
    .line 66
    const-string p1, "Try to register existing reference"

    .line 67
    .line 68
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :cond_0
    return-void
.end method


# virtual methods
.method public a()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Lnjp;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v1, "closed="

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnjp;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public close()V
    .locals 4

    .line 1
    iget-object v0, p0, Lnjp;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    sget-object p0, Lnjp;->a:Lxin;

    .line 11
    .line 12
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lxij;

    .line 17
    .line 18
    const/16 v0, 0x49

    .line 19
    .line 20
    const-string v1, "AutoCloseablePhantomReference.java"

    .line 21
    .line 22
    const-string v2, "com/google/android/libraries/inputmethod/closeable/AutoCloseablePhantomReference"

    .line 23
    .line 24
    const-string v3, "close"

    .line 25
    .line 26
    invoke-interface {p0, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxij;

    .line 31
    .line 32
    const-string v0, "close() is invoked more than once"

    .line 33
    .line 34
    invoke-interface {p0, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget-object v0, Lnjr;->b:Lnjr;

    .line 39
    .line 40
    iget-object v0, v0, Lnjr;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 41
    .line 42
    invoke-virtual {v0, p0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object p0, p0, Lnjp;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lnjp;->a:Lxin;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxij;

    .line 16
    .line 17
    const/16 v0, 0x54

    .line 18
    .line 19
    const-string v1, "AutoCloseablePhantomReference.java"

    .line 20
    .line 21
    const-string v2, "com/google/android/libraries/inputmethod/closeable/AutoCloseablePhantomReference"

    .line 22
    .line 23
    const-string v3, "warnIfClosed"

    .line 24
    .line 25
    invoke-interface {p0, v2, v3, v0, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxij;

    .line 30
    .line 31
    const-string v0, "close() has been invoked"

    .line 32
    .line 33
    invoke-interface {p0, v0}, Lxij;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final e()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnjp;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
