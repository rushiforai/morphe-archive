.class public final Lilb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;
.implements Lqzl;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lwsj;

.field public final c:Lwsj;

.field public final d:Lwsj;

.field public final e:Lqzm;

.field public f:Z

.field public final g:Lphm;

.field public volatile h:Z

.field public final i:Lilw;

.field public final j:Lilx;

.field private final k:Landroid/content/Context;

.field private final l:Ljava/util/concurrent/Executor;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/ime/MozcInputMethodEntryActivationContentObserver"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lilb;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lila;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lila;-><init>(Lilb;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lilb;->g:Lphm;

    .line 10
    .line 11
    iput-object p1, p0, Lilb;->k:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lilb;->l:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    new-instance v1, Lfdr;

    .line 16
    .line 17
    const/16 v2, 0x12

    .line 18
    .line 19
    invoke-direct {v1, p1, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Lilb;->b:Lwsj;

    .line 23
    .line 24
    new-instance v1, Lfdr;

    .line 25
    .line 26
    const/16 v2, 0x13

    .line 27
    .line 28
    invoke-direct {v1, p1, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    iput-object v1, p0, Lilb;->c:Lwsj;

    .line 32
    .line 33
    new-instance v1, Lfdr;

    .line 34
    .line 35
    const/16 v2, 0x14

    .line 36
    .line 37
    invoke-direct {v1, p1, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lilb;->d:Lwsj;

    .line 41
    .line 42
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    iput-object v1, p0, Lilb;->e:Lqzm;

    .line 47
    .line 48
    const-class v1, Lnyx;

    .line 49
    .line 50
    invoke-static {p1, v1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Lnyx;

    .line 55
    .line 56
    invoke-interface {v1}, Lnyx;->aY()Lacwc;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    new-instance v2, Lilw;

    .line 61
    .line 62
    new-instance v3, Lglp;

    .line 63
    .line 64
    const/4 v4, 0x3

    .line 65
    invoke-direct {v3, v4}, Lglp;-><init>(I)V

    .line 66
    .line 67
    .line 68
    invoke-direct {v2, p1, v1, v3}, Lilw;-><init>(Landroid/content/Context;Lacwc;Ljava/util/function/Consumer;)V

    .line 69
    .line 70
    .line 71
    iput-object v2, p0, Lilb;->i:Lilw;

    .line 72
    .line 73
    new-instance v2, Lilx;

    .line 74
    .line 75
    new-instance v3, Lglp;

    .line 76
    .line 77
    const/4 v4, 0x4

    .line 78
    invoke-direct {v3, v4}, Lglp;-><init>(I)V

    .line 79
    .line 80
    .line 81
    invoke-direct {v2, p1, v1, v3}, Lilx;-><init>(Landroid/content/Context;Lacwc;Ljava/util/function/Consumer;)V

    .line 82
    .line 83
    .line 84
    iput-object v2, p0, Lilb;->j:Lilx;

    .line 85
    .line 86
    invoke-virtual {v0, p2}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 87
    .line 88
    .line 89
    return-void
.end method


# virtual methods
.method public final a(Lqzm;)V
    .locals 2

    .line 1
    const v0, 0x7f1409a2

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    invoke-virtual {p1, v0, v1}, Lcgm;->x(IZ)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    iget-object v0, p0, Lilb;->l:Ljava/util/concurrent/Executor;

    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    new-instance p1, Lhzy;

    .line 14
    .line 15
    const/16 v1, 0x12

    .line 16
    .line 17
    invoke-direct {p1, p0, v1}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    invoke-interface {v0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance p1, Lhzy;

    .line 25
    .line 26
    const/16 v1, 0x13

    .line 27
    .line 28
    invoke-direct {p1, p0, v1}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-interface {v0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lilb;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lilb;->c:Lwsj;

    .line 6
    .line 7
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    move-object v1, v0

    .line 12
    check-cast v1, Liky;

    .line 13
    .line 14
    iget-object v1, v1, Liky;->c:Lnqu;

    .line 15
    .line 16
    invoke-virtual {v1, v0}, Lnqt;->r(Lnqq;)V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-boolean v0, p0, Lilb;->f:Z

    .line 21
    .line 22
    iget-object v0, p0, Lilb;->e:Lqzm;

    .line 23
    .line 24
    const v1, 0x7f1409a2

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, p0, v1}, Lqzm;->ah(Lqzl;I)V

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    iget-boolean p0, p0, Lilb;->h:Z

    .line 2
    .line 3
    new-instance p2, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    const-string v0, "isJapaneseEnabled: "

    .line 6
    .line 7
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 21
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final gp(Lqzm;Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lilb;->k:Landroid/content/Context;

    .line 2
    .line 3
    const v1, 0x7f1409a2

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lilb;->a(Lqzm;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
