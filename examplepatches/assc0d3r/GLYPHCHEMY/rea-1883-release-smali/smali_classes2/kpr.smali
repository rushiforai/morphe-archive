.class public final Lkpr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/utils/UiUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkpr;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/content/Context;)V
    .locals 3

    .line 1
    sget-object v0, Lndf;->a:Lomh;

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
    const/4 v1, 0x1

    .line 14
    if-eq v1, v0, :cond_0

    .line 15
    .line 16
    const v0, 0x7f140a79

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const v0, 0x7f140a77

    .line 21
    .line 22
    .line 23
    :goto_0
    new-instance v1, Lrfu;

    .line 24
    .line 25
    const/16 v2, 0x11

    .line 26
    .line 27
    invoke-direct {v1, v2}, Lrfu;-><init>(I)V

    .line 28
    .line 29
    .line 30
    const v2, 0x7f14093c

    .line 31
    .line 32
    .line 33
    filled-new-array {v0, v2}, [I

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-virtual {v1, p0, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 38
    .line 39
    .line 40
    invoke-static {p0, v1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public static b(Z)V
    .locals 5

    .line 1
    new-instance v0, Lpjr;

    .line 2
    .line 3
    invoke-direct {v0}, Lpjq;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "UiUtils.java"

    .line 7
    .line 8
    :try_start_0
    invoke-virtual {v0}, Lpjq;->f()Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-nez v2, :cond_0

    .line 13
    .line 14
    sget-object p0, Lkpr;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lxhd;

    .line 21
    .line 22
    const-string v2, "com/google/android/apps/inputmethod/libs/universaldictation/utils/UiUtils"

    .line 23
    .line 24
    const-string v3, "setScreenWakeLock"

    .line 25
    .line 26
    const/16 v4, 0x45

    .line 27
    .line 28
    invoke-interface {p0, v2, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v1, "ServiceLifecycleNotification does not have a GoogleInputMethodService instance. There is no way to get a Window instance to toggle FLAG_KEEP_SCREEN_ON. [UD]"

    .line 35
    .line 36
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_0
    if-eqz p0, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0}, Lpjq;->g()V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    invoke-virtual {v0}, Lpjq;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 47
    .line 48
    .line 49
    :goto_0
    invoke-virtual {v0}, Lpjq;->close()V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :catchall_0
    move-exception p0

    .line 54
    :try_start_1
    invoke-virtual {v0}, Lpjq;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :catchall_1
    move-exception v0

    .line 59
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 60
    .line 61
    .line 62
    :goto_1
    throw p0
.end method
