.class public final Lqym;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/SharedPreferences;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqyl;

.field public final c:Ljava/util/Map;

.field public final d:Ljava/util/Set;

.field public e:Lqzd;

.field private final f:Landroid/content/Context;

.field private final g:Ljava/lang/String;

.field private final h:Lqza;

.field private final i:Landroid/os/IBinder$DeathRecipient;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqym;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqym;->c:Ljava/util/Map;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashSet;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lqym;->d:Ljava/util/Set;

    .line 17
    .line 18
    new-instance v0, Lwgp;

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-direct {v0, p0, v1}, Lwgp;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lqym;->i:Landroid/os/IBinder$DeathRecipient;

    .line 25
    .line 26
    iput-object p1, p0, Lqym;->f:Landroid/content/Context;

    .line 27
    .line 28
    const-string v0, ".wdb"

    .line 29
    .line 30
    invoke-static {p1, v0}, Lslw;->u(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iput-object v0, p0, Lqym;->g:Ljava/lang/String;

    .line 35
    .line 36
    new-instance v1, Lqyl;

    .line 37
    .line 38
    invoke-direct {v1, p1, v0}, Lqyl;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iput-object v1, p0, Lqym;->b:Lqyl;

    .line 42
    .line 43
    new-instance p1, Lqyz;

    .line 44
    .line 45
    invoke-direct {p1, p0}, Lqyz;-><init>(Lqym;)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p0, Lqym;->h:Lqza;

    .line 49
    .line 50
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/lang/String;Ltmb;)Ltmd;
    .locals 8

    .line 1
    const-string v5, "CrossProcessSharedPreferences.java"

    .line 2
    .line 3
    const/4 v7, 0x0

    .line 4
    :try_start_0
    invoke-static {p0, p1, p2}, Ltoa;->b(Landroid/content/Context;Ljava/lang/String;Ltmb;)Landroid/os/Bundle;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p0}, Ltoa;->a(Landroid/os/Bundle;)Ltmd;

    .line 9
    .line 10
    .line 11
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    iget p1, p0, Ltmd;->d:I

    .line 15
    .line 16
    invoke-static {p1}, Lswn;->d(I)I

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    const/16 p2, 0xc9

    .line 23
    .line 24
    if-ne p1, p2, :cond_0

    .line 25
    .line 26
    move-object v7, p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    sget-object p0, Lqym;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lxhd;

    .line 35
    .line 36
    const-string p1, "sendRequest"

    .line 37
    .line 38
    const/16 p2, 0x155

    .line 39
    .line 40
    const-string v0, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 41
    .line 42
    invoke-interface {p0, v0, p1, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    const-string p1, "The response of the request is invalid"

    .line 49
    .line 50
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :catch_0
    move-exception v0

    .line 55
    move-object p0, v0

    .line 56
    move-object v6, p0

    .line 57
    sget-object p0, Lqym;->a:Lxhg;

    .line 58
    .line 59
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    const-string v3, "sendRequest"

    .line 64
    .line 65
    const/16 v4, 0x14e

    .line 66
    .line 67
    const-string v1, "Fail to send WDB request"

    .line 68
    .line 69
    const-string v2, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 70
    .line 71
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    :goto_0
    return-object v7
.end method

.method private final e(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqym;->c:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    invoke-virtual {p2, p1}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p2, p1}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p3

    .line 19
    :cond_0
    return-object p3

    .line 20
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    throw p1

    .line 22
    :catchall_0
    move-exception p1

    .line 23
    goto :goto_0
.end method

.method private final declared-synchronized f(Landroid/os/IBinder;)Z
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "com.google.android.libraries.inputmethod.preferences.ICrossProcessPreferenceServer"

    .line 3
    .line 4
    invoke-interface {p1, v0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    instance-of v1, v0, Lqzd;

    .line 9
    .line 10
    const-string v7, "CrossProcessSharedPreferences.java"

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    check-cast v0, Lqzd;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v0, Lqzb;

    .line 18
    .line 19
    invoke-direct {v0, p1}, Lqzb;-><init>(Landroid/os/IBinder;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    :goto_0
    const/4 v1, 0x0

    .line 23
    :try_start_1
    iget-object v2, p0, Lqym;->h:Lqza;

    .line 24
    .line 25
    invoke-interface {v0, v2}, Lqzd;->e(Lqza;)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-nez v2, :cond_1

    .line 30
    .line 31
    sget-object p1, Lqym;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxhd;

    .line 38
    .line 39
    const-string v0, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 40
    .line 41
    const-string v2, "connectServer"

    .line 42
    .line 43
    const/16 v3, 0xff

    .line 44
    .line 45
    invoke-interface {p1, v0, v2, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Lxhd;

    .line 50
    .line 51
    const-string v0, "Failed to register to the server."

    .line 52
    .line 53
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    .line 55
    .line 56
    monitor-exit p0

    .line 57
    goto :goto_2

    .line 58
    :cond_1
    :try_start_2
    iput-object v0, p0, Lqym;->e:Lqzd;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 59
    .line 60
    :try_start_3
    iget-object v0, p0, Lqym;->i:Landroid/os/IBinder$DeathRecipient;

    .line 61
    .line 62
    invoke-interface {p1, v0, v1}, Landroid/os/IBinder;->linkToDeath(Landroid/os/IBinder$DeathRecipient;I)V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 63
    .line 64
    .line 65
    goto :goto_1

    .line 66
    :catch_0
    move-exception v0

    .line 67
    move-object p1, v0

    .line 68
    move-object v8, p1

    .line 69
    :try_start_4
    sget-object p1, Lqym;->a:Lxhg;

    .line 70
    .line 71
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    const-string v3, "Failed to add deathRecipient."

    .line 76
    .line 77
    const-string v4, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 78
    .line 79
    const-string v5, "connectServer"

    .line 80
    .line 81
    const/16 v6, 0x10c

    .line 82
    .line 83
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 84
    .line 85
    .line 86
    :goto_1
    monitor-exit p0

    .line 87
    const/4 v1, 0x1

    .line 88
    goto :goto_2

    .line 89
    :catch_1
    move-exception v0

    .line 90
    move-object p1, v0

    .line 91
    move-object v8, p1

    .line 92
    :try_start_5
    sget-object p1, Lqym;->a:Lxhg;

    .line 93
    .line 94
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    const-string v3, "Failed to register to the server."

    .line 99
    .line 100
    const-string v4, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 101
    .line 102
    const-string v5, "connectServer"

    .line 103
    .line 104
    const/16 v6, 0x103

    .line 105
    .line 106
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 107
    .line 108
    .line 109
    monitor-exit p0

    .line 110
    :goto_2
    return v1

    .line 111
    :goto_3
    :try_start_6
    monitor-exit p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 112
    throw p1

    .line 113
    :catchall_0
    move-exception v0

    .line 114
    move-object p1, v0

    .line 115
    goto :goto_3
.end method


# virtual methods
.method final declared-synchronized b()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v5, "CrossProcessSharedPreferences.java"

    .line 3
    .line 4
    iget-object v1, p0, Lqym;->e:Lqzd;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    monitor-exit p0

    .line 9
    goto :goto_1

    .line 10
    :cond_0
    const/4 v2, 0x0

    .line 11
    :try_start_1
    iget-object v0, p0, Lqym;->h:Lqza;

    .line 12
    .line 13
    invoke-interface {v1, v0}, Lqzd;->f(Lqza;)Z
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catch_0
    move-exception v0

    .line 18
    :try_start_2
    sget-object v3, Lqym;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Lxhd;

    .line 25
    .line 26
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const-string v3, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 33
    .line 34
    const-string v4, "disconnectServer"

    .line 35
    .line 36
    const/16 v6, 0x11a

    .line 37
    .line 38
    invoke-interface {v0, v3, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lxhd;

    .line 43
    .line 44
    const-string v3, "Failed to unregister from the server."

    .line 45
    .line 46
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 47
    .line 48
    .line 49
    :goto_0
    :try_start_3
    iput-object v2, p0, Lqym;->e:Lqzd;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 50
    .line 51
    :try_start_4
    invoke-interface {v1}, Lqzd;->asBinder()Landroid/os/IBinder;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    iget-object v1, p0, Lqym;->i:Landroid/os/IBinder$DeathRecipient;

    .line 56
    .line 57
    const/4 v2, 0x0

    .line 58
    invoke-interface {v0, v1, v2}, Landroid/os/IBinder;->unlinkToDeath(Landroid/os/IBinder$DeathRecipient;I)Z
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 59
    .line 60
    .line 61
    monitor-exit p0

    .line 62
    goto :goto_1

    .line 63
    :catch_1
    move-exception v0

    .line 64
    move-object v6, v0

    .line 65
    :try_start_5
    sget-object v0, Lqym;->a:Lxhg;

    .line 66
    .line 67
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    const-string v1, "Failed to remove death recipient."

    .line 72
    .line 73
    const-string v2, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 74
    .line 75
    const-string v3, "disconnectServer"

    .line 76
    .line 77
    const/16 v4, 0x123

    .line 78
    .line 79
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 80
    .line 81
    .line 82
    monitor-exit p0

    .line 83
    :goto_1
    return-void

    .line 84
    :catchall_0
    move-exception v0

    .line 85
    :try_start_6
    iput-object v2, p0, Lqym;->e:Lqzd;

    .line 86
    .line 87
    throw v0

    .line 88
    :goto_2
    monitor-exit p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 89
    throw v0

    .line 90
    :catchall_1
    move-exception v0

    .line 91
    goto :goto_2
.end method

.method final c()V
    .locals 12

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqym;->e:Lqzd;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    return-void

    .line 8
    :cond_0
    new-instance v1, Lwza;

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    invoke-direct {v1, v0}, Lwza;-><init>(I)V

    .line 12
    .line 13
    .line 14
    const-string v7, "CrossProcessSharedPreferences.java"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    const/4 v9, 0x2

    .line 17
    const/4 v10, 0x1

    .line 18
    const/4 v11, 0x0

    .line 19
    :try_start_1
    iget-object v0, p0, Lqym;->f:Landroid/content/Context;

    .line 20
    .line 21
    iget-object v2, p0, Lqym;->g:Ljava/lang/String;

    .line 22
    .line 23
    sget-object v3, Ltmb;->a:Ltmb;

    .line 24
    .line 25
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Laaxb;

    .line 30
    .line 31
    sget-object v4, Lnhz;->a:Lmph;

    .line 32
    .line 33
    invoke-interface {v4}, Lmph;->c()Lj$/time/Duration;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 38
    .line 39
    .line 40
    move-result-wide v4

    .line 41
    invoke-virtual {v3}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v6, v3, Laaxb;->b:Laaxe;

    .line 45
    .line 46
    check-cast v6, Ltmb;

    .line 47
    .line 48
    iget v8, v6, Ltmb;->b:I

    .line 49
    .line 50
    or-int/2addr v8, v10

    .line 51
    iput v8, v6, Ltmb;->b:I

    .line 52
    .line 53
    iput-wide v4, v6, Ltmb;->c:J

    .line 54
    .line 55
    sget-object v4, Ltny;->d:Laegx;

    .line 56
    .line 57
    sget-object v5, Ltny;->a:Ltny;

    .line 58
    .line 59
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    sget-object v6, Ltnv;->a:Ltnv;

    .line 64
    .line 65
    invoke-virtual {v5}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v8, Ltny;

    .line 71
    .line 72
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iput-object v6, v8, Ltny;->c:Ljava/lang/Object;

    .line 76
    .line 77
    iput v9, v8, Ltny;->b:I

    .line 78
    .line 79
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    check-cast v5, Ltny;

    .line 84
    .line 85
    invoke-virtual {v3, v4, v5}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    check-cast v3, Ltmb;

    .line 93
    .line 94
    invoke-static {v0, v2, v3}, Ltoa;->b(Landroid/content/Context;Ljava/lang/String;Ltmb;)Landroid/os/Bundle;

    .line 95
    .line 96
    .line 97
    move-result-object v0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 98
    goto :goto_0

    .line 99
    :catch_0
    move-exception v0

    .line 100
    move-object v8, v0

    .line 101
    :try_start_2
    sget-object v0, Lqym;->a:Lxhg;

    .line 102
    .line 103
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    const-string v4, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 108
    .line 109
    const-string v5, "fetchAllPreferences"

    .line 110
    .line 111
    const-string v3, "Failed to send FETCH_PREFERENCES request"

    .line 112
    .line 113
    const/16 v6, 0xd4

    .line 114
    .line 115
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 116
    .line 117
    .line 118
    move-object v0, v11

    .line 119
    :goto_0
    if-nez v0, :cond_1

    .line 120
    .line 121
    sget-object v0, Lqym;->a:Lxhg;

    .line 122
    .line 123
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    check-cast v0, Lxhd;

    .line 128
    .line 129
    const-string v2, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 130
    .line 131
    const-string v3, "fetchAllPreferences"

    .line 132
    .line 133
    const/16 v4, 0xd7

    .line 134
    .line 135
    invoke-interface {v0, v2, v3, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Lxhd;

    .line 140
    .line 141
    const-string v2, "The result bundle of FETCH_PREFERENCES is null."

    .line 142
    .line 143
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    goto/16 :goto_4

    .line 147
    .line 148
    :cond_1
    const-string v2, "binder"

    .line 149
    .line 150
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getBinder(Ljava/lang/String;)Landroid/os/IBinder;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    if-nez v2, :cond_2

    .line 155
    .line 156
    sget-object v0, Lqym;->a:Lxhg;

    .line 157
    .line 158
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    check-cast v0, Lxhd;

    .line 163
    .line 164
    const-string v2, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 165
    .line 166
    const-string v3, "fetchAllPreferences"

    .line 167
    .line 168
    const/16 v4, 0xde

    .line 169
    .line 170
    invoke-interface {v0, v2, v3, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    check-cast v0, Lxhd;

    .line 175
    .line 176
    const-string v2, "The result bundle doesn\'t contain a binder"

    .line 177
    .line 178
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    goto/16 :goto_4

    .line 182
    .line 183
    :cond_2
    invoke-static {v0}, Ltoa;->a(Landroid/os/Bundle;)Ltmd;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    if-eqz v0, :cond_6

    .line 188
    .line 189
    iget v3, v0, Ltmd;->d:I

    .line 190
    .line 191
    invoke-static {v3}, Lswn;->d(I)I

    .line 192
    .line 193
    .line 194
    move-result v3

    .line 195
    if-eqz v3, :cond_6

    .line 196
    .line 197
    const/16 v4, 0xc9

    .line 198
    .line 199
    if-ne v3, v4, :cond_6

    .line 200
    .line 201
    sget-object v3, Ltnz;->d:Laegx;

    .line 202
    .line 203
    invoke-virtual {v0, v3}, Laaxc;->d(Laegx;)V

    .line 204
    .line 205
    .line 206
    iget-object v0, v0, Laaxc;->w:Laawv;

    .line 207
    .line 208
    iget-object v4, v3, Laegx;->a:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast v4, Laaxd;

    .line 211
    .line 212
    invoke-virtual {v0, v4}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    if-nez v0, :cond_3

    .line 217
    .line 218
    iget-object v0, v3, Laegx;->d:Ljava/lang/Object;

    .line 219
    .line 220
    goto :goto_1

    .line 221
    :cond_3
    invoke-virtual {v3, v0}, Laegx;->b(Ljava/lang/Object;)V

    .line 222
    .line 223
    .line 224
    :goto_1
    check-cast v0, Ltnz;

    .line 225
    .line 226
    iget-object v0, v0, Ltnz;->c:Lqyk;

    .line 227
    .line 228
    if-nez v0, :cond_4

    .line 229
    .line 230
    sget-object v0, Lqyk;->a:Lqyk;

    .line 231
    .line 232
    :cond_4
    iget-object v0, v0, Lqyk;->b:Laaxu;

    .line 233
    .line 234
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 235
    .line 236
    .line 237
    move-result-object v3

    .line 238
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    if-eqz v0, :cond_5

    .line 243
    .line 244
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    move-object v4, v0

    .line 249
    check-cast v4, Lqzg;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 250
    .line 251
    :try_start_3
    iget-object v0, v4, Lqzg;->e:Ljava/lang/String;

    .line 252
    .line 253
    invoke-static {v4}, Lqzm;->L(Lqzg;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v5

    .line 257
    invoke-virtual {v1, v0, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_3
    .catch Ljava/lang/IllegalArgumentException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 258
    .line 259
    .line 260
    goto :goto_3

    .line 261
    :catch_1
    move-exception v0

    .line 262
    :try_start_4
    sget-object v5, Lqym;->a:Lxhg;

    .line 263
    .line 264
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object v5

    .line 268
    check-cast v5, Lxhd;

    .line 269
    .line 270
    invoke-interface {v5, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    check-cast v0, Lxhd;

    .line 275
    .line 276
    const-string v5, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 277
    .line 278
    const-string v6, "fetchAllPreferences"

    .line 279
    .line 280
    const/16 v8, 0xf1

    .line 281
    .line 282
    invoke-interface {v0, v5, v6, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    check-cast v0, Lxhd;

    .line 287
    .line 288
    const-string v5, "Failed to get preference elem value for %s"

    .line 289
    .line 290
    iget-object v4, v4, Lqzg;->e:Ljava/lang/String;

    .line 291
    .line 292
    invoke-interface {v0, v5, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 293
    .line 294
    .line 295
    :goto_3
    goto :goto_2

    .line 296
    :cond_5
    move-object v11, v2

    .line 297
    goto :goto_4

    .line 298
    :cond_6
    sget-object v0, Lqym;->a:Lxhg;

    .line 299
    .line 300
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    check-cast v0, Lxhd;

    .line 305
    .line 306
    const-string v2, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences"

    .line 307
    .line 308
    const-string v3, "fetchAllPreferences"

    .line 309
    .line 310
    const/16 v4, 0xe5

    .line 311
    .line 312
    invoke-interface {v0, v2, v3, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 313
    .line 314
    .line 315
    move-result-object v0

    .line 316
    check-cast v0, Lxhd;

    .line 317
    .line 318
    const-string v2, "The response of FETCH_PREFERENCES request is null."

    .line 319
    .line 320
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 321
    .line 322
    .line 323
    :goto_4
    if-nez v11, :cond_7

    .line 324
    .line 325
    monitor-exit p0

    .line 326
    goto :goto_6

    .line 327
    :cond_7
    invoke-direct {p0, v11}, Lqym;->f(Landroid/os/IBinder;)Z

    .line 328
    .line 329
    .line 330
    move-result v0

    .line 331
    if-nez v0, :cond_8

    .line 332
    .line 333
    monitor-exit p0

    .line 334
    goto :goto_6

    .line 335
    :cond_8
    const/4 v0, 0x0

    .line 336
    invoke-virtual {v1, v0}, Lwza;->f(Z)Lwze;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    iget-object v2, p0, Lqym;->c:Ljava/util/Map;

    .line 341
    .line 342
    invoke-static {v2}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 343
    .line 344
    .line 345
    move-result-object v3

    .line 346
    invoke-interface {v2}, Ljava/util/Map;->clear()V

    .line 347
    .line 348
    .line 349
    invoke-interface {v2, v1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 350
    .line 351
    .line 352
    iget-object v2, p0, Lqym;->d:Ljava/util/Set;

    .line 353
    .line 354
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 359
    new-instance v4, Lxad;

    .line 360
    .line 361
    invoke-direct {v4}, Lxad;-><init>()V

    .line 362
    .line 363
    .line 364
    new-array v5, v9, [Ljava/util/Set;

    .line 365
    .line 366
    invoke-virtual {v3}, Lwze;->f()Lxaf;

    .line 367
    .line 368
    .line 369
    move-result-object v6

    .line 370
    aput-object v6, v5, v0

    .line 371
    .line 372
    invoke-virtual {v1}, Lwze;->f()Lxaf;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    aput-object v0, v5, v10

    .line 377
    .line 378
    invoke-static {v5}, Lpjh;->aV([Ljava/util/Set;)Lxaf;

    .line 379
    .line 380
    .line 381
    move-result-object v0

    .line 382
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 387
    .line 388
    .line 389
    move-result v5

    .line 390
    if-eqz v5, :cond_b

    .line 391
    .line 392
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v5

    .line 396
    check-cast v5, Ljava/lang/String;

    .line 397
    .line 398
    invoke-virtual {v1, v5}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v6

    .line 402
    if-eqz v6, :cond_9

    .line 403
    .line 404
    invoke-virtual {v3, v5}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 405
    .line 406
    .line 407
    move-result-object v7

    .line 408
    invoke-virtual {v6, v7}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 409
    .line 410
    .line 411
    move-result v6

    .line 412
    if-nez v6, :cond_a

    .line 413
    .line 414
    :cond_9
    invoke-virtual {v4, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 415
    .line 416
    .line 417
    :cond_a
    goto :goto_5

    .line 418
    :cond_b
    invoke-virtual {v4}, Lxad;->g()Lxaf;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    invoke-virtual {p0, v2, v0}, Lqym;->d(Ljava/util/Set;Ljava/util/Set;)V

    .line 423
    .line 424
    .line 425
    :goto_6
    return-void

    .line 426
    :goto_7
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 427
    throw v0

    .line 428
    :catchall_0
    move-exception v0

    .line 429
    goto :goto_7
.end method

.method public final declared-synchronized contains(Ljava/lang/String;)Z
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqym;->c:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 5
    .line 6
    .line 7
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    monitor-exit p0

    .line 9
    return p1

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw p1

    .line 12
    :catchall_0
    move-exception p1

    .line 13
    goto :goto_0
.end method

.method public final d(Ljava/util/Set;Ljava/util/Set;)V
    .locals 3

    .line 1
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Ljava/lang/String;

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;

    .line 32
    .line 33
    invoke-interface {v2, p0, v0}, Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;->onSharedPreferenceChanged(Landroid/content/SharedPreferences;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_0
    goto :goto_0

    .line 38
    :cond_1
    return-void
.end method

.method public final synthetic edit()Landroid/content/SharedPreferences$Editor;
    .locals 0

    .line 1
    iget-object p0, p0, Lqym;->b:Lqyl;

    .line 2
    .line 3
    return-object p0
.end method

.method public final declared-synchronized getAll()Ljava/util/Map;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqym;->c:Ljava/util/Map;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-object v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final getBoolean(Ljava/lang/String;Z)Z
    .locals 1

    .line 1
    const-class v0, Ljava/lang/Boolean;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-direct {p0, p1, v0, p2}, Lqym;->e(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public final getFloat(Ljava/lang/String;F)F
    .locals 1

    .line 1
    const-class v0, Ljava/lang/Float;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-direct {p0, p1, v0, p2}, Lqym;->e(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/Float;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public final getInt(Ljava/lang/String;I)I
    .locals 1

    .line 1
    const-class v0, Ljava/lang/Integer;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-direct {p0, p1, v0, p2}, Lqym;->e(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/Integer;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public final getLong(Ljava/lang/String;J)J
    .locals 1

    .line 1
    const-class v0, Ljava/lang/Long;

    .line 2
    .line 3
    invoke-static {p2, p3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-direct {p0, p1, v0, p2}, Lqym;->e(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/Long;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 14
    .line 15
    .line 16
    move-result-wide p0

    .line 17
    return-wide p0
.end method

.method public final getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    const-class v0, Ljava/lang/String;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0, p2}, Lqym;->e(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/String;

    .line 8
    .line 9
    return-object p0
.end method

.method public final getStringSet(Ljava/lang/String;Ljava/util/Set;)Ljava/util/Set;
    .locals 1

    .line 1
    const-class v0, Ljava/util/Set;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0, p2}, Lqym;->e(Ljava/lang/String;Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/util/Set;

    .line 8
    .line 9
    return-object p0
.end method

.method public final declared-synchronized registerOnSharedPreferenceChangeListener(Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqym;->d:Ljava/util/Set;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method

.method public final declared-synchronized unregisterOnSharedPreferenceChangeListener(Landroid/content/SharedPreferences$OnSharedPreferenceChangeListener;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqym;->d:Ljava/util/Set;

    .line 3
    .line 4
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method
