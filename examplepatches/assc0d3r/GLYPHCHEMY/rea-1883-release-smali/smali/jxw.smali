.class public Ljxw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljxk;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Ljxu;

.field public final c:Landroid/content/Context;

.field public final d:Lqhw;

.field public final e:Lpjq;

.field private final f:Lpmi;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljxw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lpjr;

    .line 5
    .line 6
    invoke-direct {v0}, Lpjq;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ljxw;->e:Lpjq;

    .line 10
    .line 11
    new-instance v0, Ljxv;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Ljxv;-><init>(Ljxw;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ljxw;->f:Lpmi;

    .line 17
    .line 18
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Ljxw;->c:Landroid/content/Context;

    .line 23
    .line 24
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    iput-object p1, p0, Ljxw;->d:Lqhw;

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljxw;->b:Ljxu;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Ldc;->dismiss()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Ljxw;->b:Ljxu;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 7

    .line 1
    :try_start_0
    invoke-static {}, Lysr;->a()Lysr;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Landroid/content/Intent;

    .line 6
    .line 7
    invoke-direct {v1}, Landroid/content/Intent;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lysr;->c(Landroid/content/Intent;)Lmgt;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sget-object v1, Lnqi;->b:Lnqi;

    .line 15
    .line 16
    new-instance v2, Ljns;

    .line 17
    .line 18
    const/4 v3, 0x2

    .line 19
    invoke-direct {v2, p0, v3}, Ljns;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0, v1, v2}, Lmgt;->k(Ljava/util/concurrent/Executor;Lmgp;)V

    .line 23
    .line 24
    .line 25
    new-instance v2, Ljnt;

    .line 26
    .line 27
    invoke-direct {v2, p0, v3}, Ljnt;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Lmgt;->j(Ljava/util/concurrent/Executor;Lmgo;)V
    :try_end_0
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/IncompatibleClassChangeError; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :catch_0
    move-exception v0

    .line 35
    goto :goto_0

    .line 36
    :catch_1
    move-exception v0

    .line 37
    :goto_0
    move-object v6, v0

    .line 38
    sget-object v0, Ljxw;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/16 v4, 0x6c

    .line 45
    .line 46
    const-string v5, "SharingLinkReceiveModule.java"

    .line 47
    .line 48
    const-string v1, "Failed to handle Firebase related method"

    .line 49
    .line 50
    const-string v2, "com/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveModule"

    .line 51
    .line 52
    const-string v3, "getPendingDynamicLinkAndMaybeShowDialog"

    .line 53
    .line 54
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0}, Ljxw;->c()V

    .line 58
    .line 59
    .line 60
    :goto_1
    return-void
.end method

.method public final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Ljxw;->c:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const-string v2, "sharing_info"

    .line 8
    .line 9
    invoke-virtual {v1, v2}, Lqzm;->al(Ljava/lang/String;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lskh;->a()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Ljxw;->e:Lpjq;

    .line 22
    .line 23
    invoke-virtual {v1}, Lpjq;->b()Landroid/os/IBinder;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    new-instance v3, Ljxi;

    .line 30
    .line 31
    invoke-virtual {v1}, Lpjq;->ad()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    iget-object v4, p0, Ljxw;->d:Lqhw;

    .line 36
    .line 37
    invoke-direct {v3, v1, v4}, Ljxi;-><init>(Landroid/content/Context;Lqhw;)V

    .line 38
    .line 39
    .line 40
    invoke-static {v0}, Lrhc;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    invoke-virtual {v3, v0}, Loag;->j(Ljava/lang/String;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    new-instance v1, Lfir;

    .line 49
    .line 50
    const/16 v4, 0x10

    .line 51
    .line 52
    invoke-direct {v1, p0, v3, v2, v4}, Lfir;-><init>(Ljxw;Ljxi;Landroid/os/IBinder;I)V

    .line 53
    .line 54
    .line 55
    sget-object p0, Lnqi;->b:Lnqi;

    .line 56
    .line 57
    new-instance v2, Lybp;

    .line 58
    .line 59
    invoke-direct {v2, v0, v1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 60
    .line 61
    .line 62
    invoke-interface {v0, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 63
    .line 64
    .line 65
    :cond_0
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
    .locals 0

    .line 1
    const-string p1, "SharingLinkReceiveModule.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p0, p0, Ljxw;->f:Lpmi;

    .line 7
    .line 8
    sget-object p1, Lnqi;->b:Lnqi;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lpmi;->f(Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "SharingLinkReceiveModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Ljxw;->a()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Ljxw;->f:Lpmi;

    .line 10
    .line 11
    invoke-virtual {p0}, Lpmi;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    .line 14
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 20
    .line 21
    .line 22
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SharingReceiveModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
