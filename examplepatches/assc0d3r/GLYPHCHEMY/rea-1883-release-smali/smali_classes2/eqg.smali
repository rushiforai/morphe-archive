.class public final Leqg;
.super Lenf;
.source "PG"


# instance fields
.field public final a:Lepi;

.field public final b:Lepj;

.field private final c:Ljava/util/concurrent/Executor;

.field private final d:Lbdi;

.field private final e:Ljava/lang/Runnable;


# direct methods
.method public constructor <init>(Lepi;Lepj;Ljava/util/concurrent/Executor;Lbdi;Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lenf;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leqg;->a:Lepi;

    .line 5
    .line 6
    iput-object p2, p0, Leqg;->b:Lepj;

    .line 7
    .line 8
    iput-object p3, p0, Leqg;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iput-object p4, p0, Leqg;->d:Lbdi;

    .line 11
    .line 12
    iput-object p5, p0, Leqg;->e:Ljava/lang/Runnable;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object p1, p0, Leqg;->e:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    new-instance p1, Ldsw;

    .line 7
    .line 8
    const/4 v0, 0x7

    .line 9
    invoke-direct {p1, p0, v0}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Leqg;->c:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-interface {v0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Leqg;->d:Lbdi;

    .line 18
    .line 19
    const/4 p1, 0x0

    .line 20
    invoke-virtual {p0, p1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final c(Ljava/lang/String;ILjava/lang/String;)V
    .locals 10

    .line 1
    iget-object v0, p0, Leqg;->e:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 7
    .line 8
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const/4 v2, 0x3

    .line 13
    new-array v2, v2, [Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    aput-object p1, v2, v3

    .line 17
    .line 18
    const/4 p1, 0x1

    .line 19
    aput-object v1, v2, p1

    .line 20
    .line 21
    const/4 v1, 0x2

    .line 22
    aput-object p3, v2, v1

    .line 23
    .line 24
    const-string p3, "Feature %s failed with failure status %d and error %s."

    .line 25
    .line 26
    invoke-static {v0, p3, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v7

    .line 30
    if-ne p2, p1, :cond_0

    .line 31
    .line 32
    const/16 v3, 0x1f5

    .line 33
    .line 34
    :cond_0
    move v6, v3

    .line 35
    new-instance v4, Lepg;

    .line 36
    .line 37
    const/4 v8, 0x0

    .line 38
    const/4 v9, 0x0

    .line 39
    const/4 v5, 0x1

    .line 40
    invoke-direct/range {v4 .. v9}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 41
    .line 42
    .line 43
    new-instance p1, Lmp;

    .line 44
    .line 45
    const/16 p3, 0x9

    .line 46
    .line 47
    invoke-direct {p1, p0, p2, v4, p3}, Lmp;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    iget-object p2, p0, Leqg;->c:Ljava/util/concurrent/Executor;

    .line 51
    .line 52
    invoke-interface {p2, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 53
    .line 54
    .line 55
    iget-object p0, p0, Leqg;->d:Lbdi;

    .line 56
    .line 57
    invoke-virtual {p0, v4}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 58
    .line 59
    .line 60
    return-void
.end method

.method public final d(Ljava/lang/String;J)V
    .locals 1

    .line 1
    iget-object p1, p0, Leqg;->e:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    new-instance p1, Leqf;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-direct {p1, p0, p2, p3, v0}, Leqf;-><init>(Ljava/lang/Object;JI)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Leqg;->c:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final e(Ljava/lang/String;J)V
    .locals 1

    .line 1
    iget-object p1, p0, Leqg;->e:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    new-instance p1, Leqf;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-direct {p1, p0, p2, p3, v0}, Leqf;-><init>(Ljava/lang/Object;JI)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Leqg;->c:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method
