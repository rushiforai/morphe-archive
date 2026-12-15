.class public final Lpjw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputservice/SystemAuxiliaryImeLauncher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpjw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Lskr;Ljava/lang/String;Ljava/lang/String;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    invoke-static {p0, p1, p2, v0}, Lpjw;->e(Lskr;Ljava/lang/String;Ljava/lang/String;Lwcx;)Z

    .line 3
    .line 4
    .line 5
    move-result p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    goto :goto_0

    .line 7
    :catch_0
    move-exception p0

    .line 8
    sget-object v0, Lpjw;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lxhd;

    .line 15
    .line 16
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lxhd;

    .line 21
    .line 22
    const/16 v0, 0x58

    .line 23
    .line 24
    const-string v1, "SystemAuxiliaryImeLauncher.java"

    .line 25
    .line 26
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/SystemAuxiliaryImeLauncher"

    .line 27
    .line 28
    const-string v3, "isAuxiliaryImeAvailable"

    .line 29
    .line 30
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lxhd;

    .line 35
    .line 36
    const-string v0, "Failed to gather AuxiliaryImeInfo with packagePrefix: %s, subtypeMode: %s"

    .line 37
    .line 38
    invoke-interface {p0, v0, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    const/4 p0, 0x0

    .line 42
    :goto_0
    return p0
.end method

.method public static b(Landroid/content/Context;)Z
    .locals 2

    .line 1
    new-instance v0, Lskr;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lskr;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "com.google.android"

    .line 7
    .line 8
    const-string v1, "voice"

    .line 9
    .line 10
    invoke-static {v0, p0, v1}, Lpjw;->a(Lskr;Ljava/lang/String;Ljava/lang/String;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public static c(Lskr;Ljava/lang/String;Ljava/lang/String;)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    new-instance v1, Lwcx;

    .line 3
    .line 4
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 5
    .line 6
    .line 7
    invoke-static {p0, p1, p2, v1}, Lpjw;->e(Lskr;Ljava/lang/String;Ljava/lang/String;Lwcx;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_1

    .line 12
    .line 13
    new-instance v2, Lpjr;

    .line 14
    .line 15
    invoke-direct {v2}, Lpjq;-><init>()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    .line 18
    :try_start_1
    invoke-virtual {v2}, Lpjq;->a()Landroid/os/IBinder;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    if-eqz v3, :cond_0

    .line 23
    .line 24
    iget-object v4, v1, Lwcx;->a:Ljava/lang/Object;

    .line 25
    .line 26
    iget-object v1, v1, Lwcx;->b:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast v1, Landroid/view/inputmethod/InputMethodSubtype;

    .line 29
    .line 30
    check-cast v4, Landroid/view/inputmethod/InputMethodInfo;

    .line 31
    .line 32
    invoke-virtual {p0, v4, v3, v1}, Lskr;->k(Landroid/view/inputmethod/InputMethodInfo;Landroid/os/IBinder;Landroid/view/inputmethod/InputMethodSubtype;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    .line 34
    .line 35
    :cond_0
    :try_start_2
    invoke-virtual {v2}, Lpjq;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 36
    .line 37
    .line 38
    const/4 v0, 0x1

    .line 39
    goto :goto_1

    .line 40
    :catchall_0
    move-exception p0

    .line 41
    :try_start_3
    invoke-virtual {v2}, Lpjq;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :catchall_1
    move-exception v1

    .line 46
    :try_start_4
    invoke-virtual {p0, v1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 47
    .line 48
    .line 49
    :goto_0
    throw p0
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 50
    :catch_0
    move-exception p0

    .line 51
    sget-object v1, Lpjw;->a:Lxhg;

    .line 52
    .line 53
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    check-cast v1, Lxhd;

    .line 58
    .line 59
    invoke-interface {v1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Lxhd;

    .line 64
    .line 65
    const/16 v1, 0x3b

    .line 66
    .line 67
    const-string v2, "SystemAuxiliaryImeLauncher.java"

    .line 68
    .line 69
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/SystemAuxiliaryImeLauncher"

    .line 70
    .line 71
    const-string v4, "launchAuxiliaryIme"

    .line 72
    .line 73
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxhd;

    .line 78
    .line 79
    const-string v1, "Failed to launch the auxiliary IME with packagePrefix: %s, subtypeMode: %s"

    .line 80
    .line 81
    invoke-interface {p0, v1, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    :cond_1
    :goto_1
    return v0
.end method

.method public static d(Landroid/content/Context;)Z
    .locals 2

    .line 1
    new-instance v0, Lskr;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lskr;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    const-string p0, "com.google.android"

    .line 7
    .line 8
    const-string v1, "voice"

    .line 9
    .line 10
    invoke-static {v0, p0, v1}, Lpjw;->c(Lskr;Ljava/lang/String;Ljava/lang/String;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method private static e(Lskr;Ljava/lang/String;Ljava/lang/String;Lwcx;)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lskr;->h()Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_3

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Landroid/view/inputmethod/InputMethodInfo;

    .line 20
    .line 21
    invoke-virtual {v1}, Landroid/view/inputmethod/InputMethodInfo;->getComponent()Landroid/content/ComponentName;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v2}, Landroid/content/ComponentName;->getPackageName()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-virtual {v2, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    invoke-virtual {p0, v1}, Lskr;->r(Landroid/view/inputmethod/InputMethodInfo;)Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    if-eqz v3, :cond_2

    .line 48
    .line 49
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    check-cast v3, Landroid/view/inputmethod/InputMethodSubtype;

    .line 54
    .line 55
    invoke-virtual {p2}, Ljava/lang/String;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    if-nez v4, :cond_0

    .line 60
    .line 61
    invoke-virtual {v3}, Landroid/view/inputmethod/InputMethodSubtype;->getMode()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    invoke-virtual {p2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v4

    .line 69
    if-nez v4, :cond_0

    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_0
    if-eqz p3, :cond_1

    .line 73
    .line 74
    iput-object v1, p3, Lwcx;->a:Ljava/lang/Object;

    .line 75
    .line 76
    iput-object v3, p3, Lwcx;->b:Ljava/lang/Object;

    .line 77
    .line 78
    :cond_1
    const/4 p0, 0x1

    .line 79
    goto :goto_2

    .line 80
    :cond_2
    goto :goto_0

    .line 81
    :cond_3
    const/4 p0, 0x0

    .line 82
    :goto_2
    return p0
.end method
