.class public final Lntg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lntb;


# instance fields
.field public final a:Lntb;

.field private final b:Lntb;

.field private final c:Lnte;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lntb;)V
    .locals 1

    .line 1
    new-instance v0, Lntd;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lntd;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lntg;->a:Lntb;

    .line 10
    .line 11
    iput-object p2, p0, Lntg;->b:Lntb;

    .line 12
    .line 13
    new-instance p1, Lnte;

    .line 14
    .line 15
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lntg;->c:Lnte;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()Lntb;
    .locals 1

    .line 1
    sget-object v0, Lntc;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lntg;->c:Lnte;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p0, p0, Lntg;->b:Lntb;

    .line 19
    .line 20
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/String;)Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lfxv;

    .line 6
    .line 7
    const/16 v1, 0x12

    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    sget-object p1, Lyav;->a:Lyav;

    .line 13
    .line 14
    invoke-virtual {p0, v0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lkpu;

    .line 6
    .line 7
    const/4 v1, 0x7

    .line 8
    invoke-direct {v0, p1, v1}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    sget-object p1, Lyav;->a:Lyav;

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Ljava/lang/String;)Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lkpu;

    .line 6
    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    sget-object p1, Lyav;->a:Lyav;

    .line 13
    .line 14
    invoke-virtual {p0, v0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final e(Lwyx;Ljava/lang/String;I)Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lgae;

    .line 6
    .line 7
    const/4 v1, 0x4

    .line 8
    invoke-direct {v0, p1, p2, p3, v1}, Lgae;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 9
    .line 10
    .line 11
    sget-object p1, Lyav;->a:Lyav;

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final f()Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Llax;

    .line 6
    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    invoke-direct {v0, v1}, Llax;-><init>(I)V

    .line 10
    .line 11
    .line 12
    sget-object v1, Lyav;->a:Lyav;

    .line 13
    .line 14
    invoke-virtual {p0, v0, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final g(I)Lorm;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lntf;

    .line 6
    .line 7
    invoke-direct {v0, p1}, Lntf;-><init>(I)V

    .line 8
    .line 9
    .line 10
    sget-object p1, Lyav;->a:Lyav;

    .line 11
    .line 12
    invoke-virtual {p0, v0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final h()Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Llax;

    .line 6
    .line 7
    const/16 v1, 0x9

    .line 8
    .line 9
    invoke-direct {v0, v1}, Llax;-><init>(I)V

    .line 10
    .line 11
    .line 12
    sget-object v1, Lyav;->a:Lyav;

    .line 13
    .line 14
    invoke-virtual {p0, v0, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final i()Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Llax;

    .line 6
    .line 7
    const/4 v1, 0x7

    .line 8
    invoke-direct {v0, v1}, Llax;-><init>(I)V

    .line 9
    .line 10
    .line 11
    sget-object v1, Lyav;->a:Lyav;

    .line 12
    .line 13
    invoke-virtual {p0, v0, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final j()Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lntg;->l()Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Llax;

    .line 6
    .line 7
    const/16 v1, 0xa

    .line 8
    .line 9
    invoke-direct {v0, v1}, Llax;-><init>(I)V

    .line 10
    .line 11
    .line 12
    sget-object v1, Lyav;->a:Lyav;

    .line 13
    .line 14
    invoke-virtual {p0, v0, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final k()Lorm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method final l()Lorm;
    .locals 4

    .line 1
    iget-object v0, p0, Lntg;->a:Lntb;

    .line 2
    .line 3
    check-cast v0, Lntd;

    .line 4
    .line 5
    invoke-virtual {v0}, Lntd;->a()Lntb;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 12
    .line 13
    const-string v1, "Module is not available."

    .line 14
    .line 15
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-interface {v0}, Lntb;->k()Lorm;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    :goto_0
    new-instance v1, Lgeg;

    .line 28
    .line 29
    const/16 v2, 0xb

    .line 30
    .line 31
    invoke-direct {v1, p0, v2}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    sget-object v2, Lyav;->a:Lyav;

    .line 35
    .line 36
    invoke-virtual {v0, v1, v2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    new-instance v1, Ljzj;

    .line 41
    .line 42
    const/16 v3, 0xd

    .line 43
    .line 44
    invoke-direct {v1, p0, v3}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    const-class p0, Ljava/lang/Throwable;

    .line 48
    .line 49
    invoke-virtual {v0, p0, v1, v2}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    return-object p0
.end method
