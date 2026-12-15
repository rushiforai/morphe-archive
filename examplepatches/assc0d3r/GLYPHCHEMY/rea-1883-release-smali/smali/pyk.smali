.class public Lpyk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# instance fields
.field public a:Lphq;

.field public b:Lpmi;

.field private c:Lpjh;

.field private d:Lpjh;

.field private e:Lpjh;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object p0, p0, Lpyk;->a:Lphq;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    sget-object v1, Lpib;->e:Lpib;

    .line 5
    .line 6
    invoke-interface {p0, v0, v1}, Lphq;->u(ZLpib;)Z

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 4

    .line 1
    const-string p2, "SwitchLanguageShortcutRegisterModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lpyk;->a:Lphq;

    .line 11
    .line 12
    new-instance p1, Lcyj;

    .line 13
    .line 14
    const/16 p2, 0x10

    .line 15
    .line 16
    invoke-direct {p1, p0, p2}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    const/16 p2, 0xcc

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    filled-new-array {p2, v0}, [I

    .line 23
    .line 24
    .line 25
    move-result-object p2

    .line 26
    invoke-static {v0, p1, v0, v0, p2}, Lrhg;->c(ILjava/util/concurrent/Callable;II[I)Lpjh;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iput-object p1, p0, Lpyk;->c:Lpjh;

    .line 31
    .line 32
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 33
    .line 34
    const/16 p2, 0x22

    .line 35
    .line 36
    if-ge p1, p2, :cond_0

    .line 37
    .line 38
    new-instance p1, Lcyj;

    .line 39
    .line 40
    const/16 p2, 0x11

    .line 41
    .line 42
    invoke-direct {p1, p0, p2}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    const/16 p2, 0x3b

    .line 46
    .line 47
    const/16 v1, 0x3e

    .line 48
    .line 49
    filled-new-array {p2, v0, v1, v0}, [I

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    const v2, 0x7f140cff

    .line 54
    .line 55
    .line 56
    const/4 v3, 0x1

    .line 57
    invoke-static {v2, p1, v0, v3, p2}, Lrhg;->c(ILjava/util/concurrent/Callable;II[I)Lpjh;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    iput-object p2, p0, Lpyk;->d:Lpjh;

    .line 62
    .line 63
    const/16 p2, 0x3c

    .line 64
    .line 65
    filled-new-array {p2, v0, v1, v0}, [I

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    invoke-static {v0, p1, v0, v3, p2}, Lrhg;->c(ILjava/util/concurrent/Callable;II[I)Lpjh;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    iput-object p1, p0, Lpyk;->e:Lpjh;

    .line 74
    .line 75
    new-instance p1, Lpyj;

    .line 76
    .line 77
    invoke-direct {p1, p0}, Lpyj;-><init>(Lpyk;)V

    .line 78
    .line 79
    .line 80
    sget-object p2, Lnqi;->a:Lnqi;

    .line 81
    .line 82
    invoke-virtual {p1, p2}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 83
    .line 84
    .line 85
    iput-object p1, p0, Lpyk;->b:Lpmi;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 86
    .line 87
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :catchall_0
    move-exception p0

    .line 92
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 93
    .line 94
    .line 95
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "SwitchLanguageShortcutRegisterModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lpyk;->b:Lpmi;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Lpmi;->g()V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lpyk;->c:Lpjh;

    .line 14
    .line 15
    invoke-static {v0}, Lrhg;->d(Lpjh;)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lpyk;->d:Lpjh;

    .line 19
    .line 20
    invoke-static {v0}, Lrhg;->d(Lpjh;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lpyk;->e:Lpjh;

    .line 24
    .line 25
    invoke-static {v0}, Lrhg;->d(Lpjh;)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput-object v0, p0, Lpyk;->c:Lpjh;

    .line 30
    .line 31
    iput-object v0, p0, Lpyk;->d:Lpjh;

    .line 32
    .line 33
    iput-object v0, p0, Lpyk;->e:Lpjh;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    throw p0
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

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
