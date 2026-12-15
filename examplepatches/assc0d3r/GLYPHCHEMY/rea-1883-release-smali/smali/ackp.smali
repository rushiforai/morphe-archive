.class public final Lackp;
.super Labza;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicReference;

.field public final b:Ljava/lang/String;

.field public final synthetic c:Lacks;

.field private final d:Labza;


# direct methods
.method public constructor <init>(Lacks;Ljava/lang/String;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lackp;->c:Lacks;

    .line 5
    .line 6
    invoke-direct {p0}, Labza;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    sget-object v0, Lacks;->f:Lacah;

    .line 12
    .line 13
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lackp;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 17
    .line 18
    new-instance p1, Lackm;

    .line 19
    .line 20
    invoke-direct {p1, p0}, Lackm;-><init>(Lackp;)V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Lackp;->d:Labza;

    .line 24
    .line 25
    if-eqz p2, :cond_0

    .line 26
    .line 27
    iput-object p2, p0, Lackp;->b:Ljava/lang/String;

    .line 28
    .line 29
    return-void

    .line 30
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 31
    .line 32
    const-string p1, "authority"

    .line 33
    .line 34
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    throw p0
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lackp;->b:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lacce;Labyz;)Lzwz;
    .locals 5

    .line 1
    iget-object v0, p0, Lackp;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    sget-object v2, Lacks;->f:Lacah;

    .line 8
    .line 9
    if-eq v1, v2, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1, p2}, Lackp;->d(Lacce;Labyz;)Lzwz;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object v1, p0, Lackp;->c:Lacks;

    .line 17
    .line 18
    new-instance v3, Lybo;

    .line 19
    .line 20
    const/16 v4, 0x10

    .line 21
    .line 22
    invoke-direct {v3, p0, v4}, Lybo;-><init>(Lackp;I)V

    .line 23
    .line 24
    .line 25
    iget-object v4, v1, Lacks;->n:Lacdm;

    .line 26
    .line 27
    invoke-virtual {v4, v3}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    if-eq v0, v2, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0, p1, p2}, Lackp;->d(Lacce;Labyz;)Lzwz;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    iget-object v0, v1, Lacks;->B:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_2

    .line 48
    .line 49
    new-instance p1, Lackn;

    .line 50
    .line 51
    invoke-direct {p1, p0}, Lackn;-><init>(Lackp;)V

    .line 52
    .line 53
    .line 54
    move-object p0, p1

    .line 55
    goto :goto_0

    .line 56
    :cond_2
    sget-object v0, Labzq;->b:Labzq;

    .line 57
    .line 58
    sget-object v0, Labzo;->a:Labzp;

    .line 59
    .line 60
    invoke-virtual {v0}, Labzp;->a()Labzq;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    if-nez v0, :cond_3

    .line 65
    .line 66
    sget-object v0, Labzq;->b:Labzq;

    .line 67
    .line 68
    :cond_3
    new-instance v1, Lacko;

    .line 69
    .line 70
    invoke-direct {v1, p0, v0, p1, p2}, Lacko;-><init>(Lackp;Labzq;Lacce;Labyz;)V

    .line 71
    .line 72
    .line 73
    new-instance p1, Lachu;

    .line 74
    .line 75
    const/16 p2, 0xe

    .line 76
    .line 77
    invoke-direct {p1, p0, v1, p2}, Lachu;-><init>(Lackp;Lacko;I)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v4, p1}, Lacdm;->execute(Ljava/lang/Runnable;)V

    .line 81
    .line 82
    .line 83
    move-object p0, v1

    .line 84
    :goto_0
    return-object p0
.end method

.method final c(Lacah;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lackp;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lacah;

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    sget-object v0, Lacks;->f:Lacah;

    .line 13
    .line 14
    if-ne v1, v0, :cond_0

    .line 15
    .line 16
    if-eq p1, v0, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Lackp;->c:Lacks;

    .line 19
    .line 20
    iget-object p0, p0, Lacks;->x:Ljava/util/Collection;

    .line 21
    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_0

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lacko;

    .line 39
    .line 40
    invoke-virtual {p1}, Lacko;->C()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    return-void
.end method

.method public final d(Lacce;Labyz;)Lzwz;
    .locals 6

    .line 1
    iget-object v0, p0, Lackp;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Lacah;

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lackp;->d:Labza;

    .line 13
    .line 14
    invoke-virtual {p0, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    instance-of v0, v1, Lacld;

    .line 20
    .line 21
    if-eqz v0, :cond_2

    .line 22
    .line 23
    check-cast v1, Lacld;

    .line 24
    .line 25
    iget-object v0, v1, Lacld;->b:Lacle;

    .line 26
    .line 27
    invoke-virtual {v0, p1}, Lacle;->b(Lacce;)Laclc;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    sget-object v1, Laclc;->a:Labyy;

    .line 34
    .line 35
    invoke-virtual {p2, v1, v0}, Labyz;->e(Labyy;Ljava/lang/Object;)Labyz;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    :cond_1
    iget-object p0, p0, Lackp;->d:Labza;

    .line 40
    .line 41
    invoke-virtual {p0, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :cond_2
    iget-object v2, p0, Lackp;->d:Labza;

    .line 47
    .line 48
    iget-object p0, p0, Lackp;->c:Lacks;

    .line 49
    .line 50
    new-instance v0, Lackg;

    .line 51
    .line 52
    iget-object v3, p0, Lacks;->l:Ljava/util/concurrent/Executor;

    .line 53
    .line 54
    move-object v4, p1

    .line 55
    move-object v5, p2

    .line 56
    invoke-direct/range {v0 .. v5}, Lackg;-><init>(Lacah;Labza;Ljava/util/concurrent/Executor;Lacce;Labyz;)V

    .line 57
    .line 58
    .line 59
    move-object p0, v0

    .line 60
    :goto_0
    return-object p0
.end method
