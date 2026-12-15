.class public final Lttq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field static volatile b:Ljava/lang/Boolean;

.field static volatile c:Lya;

.field private static volatile d:Llbv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/workprofile/WorkProfileFeature"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lttq;->a:Lxhg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    sput-object v0, Lttq;->b:Ljava/lang/Boolean;

    .line 11
    .line 12
    sput-object v0, Lttq;->c:Lya;

    .line 13
    .line 14
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/lang/String;Z)Lycb;
    .locals 8

    .line 1
    invoke-static {p0}, Lttq;->k(Landroid/content/Context;)Lya;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lya;->w()Lya;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object v0, Ltsv;->a:Ltsv;

    .line 10
    .line 11
    const-class v0, Llcs;

    .line 12
    .line 13
    new-instance v5, Landroid/os/Bundle;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-direct {v5, v0}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 20
    .line 21
    .line 22
    sget-object v0, Ltsv;->b:Llcs;

    .line 23
    .line 24
    const-string v1, "java.lang.String"

    .line 25
    .line 26
    invoke-static {v1}, Llct;->a(Ljava/lang/String;)Llct;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    const-string v2, "path"

    .line 31
    .line 32
    invoke-interface {v0, v5, v2, p1, v1}, Llcs;->c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 33
    .line 34
    .line 35
    const-string v1, "boolean"

    .line 36
    .line 37
    invoke-static {v1}, Llct;->a(Ljava/lang/String;)Llct;

    .line 38
    .line 39
    .line 40
    const-string v1, "deleteFile"

    .line 41
    .line 42
    invoke-virtual {v5, v1, p2}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 43
    .line 44
    .line 45
    const-string p2, "com.google.android.libraries.inputmethod.workprofile.FileContent"

    .line 46
    .line 47
    invoke-static {p2}, Llct;->a(Ljava/lang/String;)Llct;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    new-instance v6, Llce;

    .line 52
    .line 53
    invoke-direct {v6, v0, p2}, Llce;-><init>(Llcs;Llct;)V

    .line 54
    .line 55
    .line 56
    iget-object p0, p0, Lya;->a:Ljava/lang/Object;

    .line 57
    .line 58
    iget-object v7, v6, Llce;->c:Lyco;

    .line 59
    .line 60
    check-cast p0, Llbv;

    .line 61
    .line 62
    invoke-virtual {p0}, Llbv;->a()Llcd;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    const-wide v2, 0x22a4074086092da0L    # 8.21214771559004E-142

    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    const/4 v4, 0x2

    .line 72
    invoke-virtual/range {v1 .. v7}, Llcd;->p(JILandroid/os/Bundle;Llce;Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    sget-object p0, Lttt;->c:Lttt;

    .line 76
    .line 77
    invoke-static {v7, p0, p1}, Ltts;->e(Lycb;Lttt;Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    new-instance p0, Lspc;

    .line 81
    .line 82
    const/16 p1, 0xf

    .line 83
    .line 84
    invoke-direct {p0, p1}, Lspc;-><init>(I)V

    .line 85
    .line 86
    .line 87
    sget-object p1, Lyav;->a:Lyav;

    .line 88
    .line 89
    invoke-static {v7, p0, p1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    return-object p0
.end method

.method public static b(Landroid/content/Context;Ljava/lang/String;)V
    .locals 8

    .line 1
    invoke-static {p0}, Lttq;->c(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lttq;->k(Landroid/content/Context;)Lya;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Lya;->w()Lya;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object v0, Ltsv;->a:Ltsv;

    .line 16
    .line 17
    const-class v0, Llcs;

    .line 18
    .line 19
    new-instance v5, Landroid/os/Bundle;

    .line 20
    .line 21
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-direct {v5, v0}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Ltsv;->b:Llcs;

    .line 29
    .line 30
    const-string v1, "java.lang.String"

    .line 31
    .line 32
    invoke-static {v1}, Llct;->a(Ljava/lang/String;)Llct;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    const-string v2, "path"

    .line 37
    .line 38
    invoke-interface {v0, v5, v2, p1, v1}, Llcs;->c(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V

    .line 39
    .line 40
    .line 41
    const-string v1, "java.lang.Void"

    .line 42
    .line 43
    invoke-static {v1}, Llct;->a(Ljava/lang/String;)Llct;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    new-instance v6, Llce;

    .line 48
    .line 49
    invoke-direct {v6, v0, v1}, Llce;-><init>(Llcs;Llct;)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lya;->a:Ljava/lang/Object;

    .line 53
    .line 54
    iget-object v7, v6, Llce;->c:Lyco;

    .line 55
    .line 56
    check-cast p0, Llbv;

    .line 57
    .line 58
    invoke-virtual {p0}, Llbv;->a()Llcd;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    const-wide v2, 0x22a4074086092da0L    # 8.21214771559004E-142

    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    const/4 v4, 0x1

    .line 68
    invoke-virtual/range {v1 .. v7}, Llcd;->p(JILandroid/os/Bundle;Llce;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    sget-object p0, Lttt;->b:Lttt;

    .line 72
    .line 73
    invoke-static {v7, p0, p1}, Ltts;->e(Lycb;Lttt;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :cond_0
    return-void
.end method

.method public static c(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-static {}, Lttq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lttq;->i(Landroid/content/Context;)Llbv;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Lttq;->j(Llbv;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public static d(Landroid/content/Context;)Z
    .locals 9

    .line 1
    invoke-static {}, Lfe$$ExternalSyntheticApiModelOutline0;->m()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/content/pm/CrossProfileApps;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    :try_start_0
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/CrossProfileApps;)Ljava/util/List;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 21
    .line 22
    .line 23
    move-result p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 24
    if-nez p0, :cond_0

    .line 25
    .line 26
    const/4 v1, 0x1

    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception v0

    .line 29
    move-object p0, v0

    .line 30
    move-object v8, p0

    .line 31
    sget-object p0, Lttq;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    const/16 v6, 0x84

    .line 38
    .line 39
    const-string v7, "WorkProfileFeature.java"

    .line 40
    .line 41
    const-string v3, "fail to query target user profiles"

    .line 42
    .line 43
    const-string v4, "com/google/android/libraries/inputmethod/workprofile/WorkProfileFeature"

    .line 44
    .line 45
    const-string v5, "hasWorkProfile"

    .line 46
    .line 47
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    :goto_0
    return v1
.end method

.method public static e()Z
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 v0, 0x0

    .line 10
    :goto_0
    return v0
.end method

.method public static f(Landroid/content/Context;)Z
    .locals 9

    .line 1
    invoke-static {}, Lttq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    :try_start_0
    invoke-static {p0}, Lttq;->i(Landroid/content/Context;)Llbv;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0}, Llbv;->g()Llhc;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p0}, Llhc;->c()Z

    .line 17
    .line 18
    .line 19
    move-result v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    goto :goto_0

    .line 21
    :catch_0
    move-exception v0

    .line 22
    move-object p0, v0

    .line 23
    move-object v8, p0

    .line 24
    sget-object p0, Lttq;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    const/16 v6, 0x54

    .line 31
    .line 32
    const-string v7, "WorkProfileFeature.java"

    .line 33
    .line 34
    const-string v3, "fail to query running on work"

    .line 35
    .line 36
    const-string v4, "com/google/android/libraries/inputmethod/workprofile/WorkProfileFeature"

    .line 37
    .line 38
    const-string v5, "isRunningOnWorkProfile"

    .line 39
    .line 40
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    :cond_0
    :goto_0
    return v1
.end method

.method public static g(Landroid/content/Context;)Z
    .locals 9

    .line 1
    invoke-static {}, Lttq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    :try_start_0
    invoke-static {p0}, Lttq;->i(Landroid/content/Context;)Llbv;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0}, Llbv;->f()Z

    .line 13
    .line 14
    .line 15
    move-result v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    goto :goto_0

    .line 17
    :catch_0
    move-exception v0

    .line 18
    move-object p0, v0

    .line 19
    move-object v8, p0

    .line 20
    sget-object p0, Lttq;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    const/16 v6, 0x75

    .line 27
    .line 28
    const-string v7, "WorkProfileFeature.java"

    .line 29
    .line 30
    const-string v3, "fail to query work profile availability"

    .line 31
    .line 32
    const-string v4, "com/google/android/libraries/inputmethod/workprofile/WorkProfileFeature"

    .line 33
    .line 34
    const-string v5, "isWorkProfileEnabled"

    .line 35
    .line 36
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    :goto_0
    return v1
.end method

.method public static h(Landroid/content/Context;Landroid/content/Intent;Landroid/app/Activity;)V
    .locals 7

    .line 1
    invoke-static {}, Lfe$$ExternalSyntheticApiModelOutline0;->m()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/content/pm/CrossProfileApps;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    :try_start_0
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/CrossProfileApps;)Ljava/util/List;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/4 v3, 0x1

    .line 24
    if-ne v2, v3, :cond_0

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Landroid/os/UserHandle;

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-static {p0, v2}, Lpjh;->aM(Landroid/content/Context;Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-static {v0, p1, v1, p2, p0}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/CrossProfileApps;Landroid/content/Intent;Landroid/os/UserHandle;Landroid/app/Activity;Landroid/os/Bundle;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :catch_0
    move-exception v0

    .line 43
    move-object p0, v0

    .line 44
    move-object v6, p0

    .line 45
    sget-object p0, Lttq;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/16 v4, 0xba

    .line 52
    .line 53
    const-string v5, "WorkProfileFeature.java"

    .line 54
    .line 55
    const-string v1, "fail to start activity on other profile"

    .line 56
    .line 57
    const-string v2, "com/google/android/libraries/inputmethod/workprofile/WorkProfileFeature"

    .line 58
    .line 59
    const-string v3, "startActivityOnOtherProfile"

    .line 60
    .line 61
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 62
    .line 63
    .line 64
    :cond_0
    :goto_0
    return-void
.end method

.method public static i(Landroid/content/Context;)Llbv;
    .locals 3

    .line 1
    sget-object v0, Lttq;->d:Llbv;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v0, Lttq;

    .line 6
    .line 7
    monitor-enter v0

    .line 8
    :try_start_0
    sget-object v1, Lttq;->d:Llbv;

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v1, Lycq;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    invoke-direct {v1, v2}, Lycq;-><init>([B)V

    .line 20
    .line 21
    .line 22
    const-string v2, "com.google.android.enterprise.connectedapps.CrossProfileConnector_Service"

    .line 23
    .line 24
    iput-object v2, v1, Lycq;->a:Ljava/lang/Object;

    .line 25
    .line 26
    sget-object v2, Llcm;->a:Llcm;

    .line 27
    .line 28
    iput-object v2, v1, Lycq;->b:Ljava/lang/Object;

    .line 29
    .line 30
    iput-object p0, v1, Lycq;->c:Ljava/lang/Object;

    .line 31
    .line 32
    new-instance p0, Llbv;

    .line 33
    .line 34
    invoke-direct {p0, v1}, Llbv;-><init>(Lycq;)V

    .line 35
    .line 36
    .line 37
    sput-object p0, Lttq;->d:Llbv;

    .line 38
    .line 39
    :cond_0
    monitor-exit v0

    .line 40
    goto :goto_1

    .line 41
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    throw p0

    .line 43
    :catchall_0
    move-exception p0

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    :goto_1
    sget-object p0, Lttq;->d:Llbv;

    .line 46
    .line 47
    return-object p0
.end method

.method public static j(Llbv;)Z
    .locals 7

    .line 1
    :try_start_0
    iget-object v0, p0, Llbv;->a:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Llbv;->b:Llbu;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Llbu;->a(Landroid/content/Context;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    throw p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    :catch_0
    move-exception v0

    .line 17
    move-object p0, v0

    .line 18
    move-object v6, p0

    .line 19
    sget-object p0, Lttq;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    const/16 v4, 0x46

    .line 26
    .line 27
    const-string v5, "WorkProfileFeature.java"

    .line 28
    .line 29
    const-string v1, "fail to query cross profile permission"

    .line 30
    .line 31
    const-string v2, "com/google/android/libraries/inputmethod/workprofile/WorkProfileFeature"

    .line 32
    .line 33
    const-string v3, "canMakeCrossProfileCalls"

    .line 34
    .line 35
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 36
    .line 37
    .line 38
    const/4 p0, 0x0

    .line 39
    :goto_0
    return p0
.end method

.method public static k(Landroid/content/Context;)Lya;
    .locals 1

    .line 1
    invoke-static {p0}, Lttq;->i(Landroid/content/Context;)Llbv;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lya;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lya;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method
