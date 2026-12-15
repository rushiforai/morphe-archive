.class public final Ldad;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "NetworkStateTracker"

    .line 2
    .line 3
    invoke-static {v0}, Lcvy;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ldad;->a:Ljava/lang/String;

    .line 8
    .line 9
    return-void
.end method

.method public static final a(Landroid/net/ConnectivityManager;Z)Lczd;
    .locals 10

    .line 1
    const-string v0, "connectivityManager"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Landroid/net/ConnectivityManager;->getActiveNetworkInfo()Landroid/net/NetworkInfo;

    .line 7
    .line 8
    .line 9
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_3

    .line 10
    const/4 v2, 0x1

    .line 11
    const/4 v3, 0x0

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    :try_start_1
    invoke-virtual {v1}, Landroid/net/NetworkInfo;->isConnected()Z

    .line 15
    .line 16
    .line 17
    move-result v0
    :try_end_1
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_1

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    move v5, v2

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move v5, v3

    .line 23
    :goto_0
    :try_start_2
    const-string v0, "<this>"

    .line 24
    .line 25
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/lang/SecurityException; {:try_start_2 .. :try_end_2} :catch_3

    .line 26
    .line 27
    .line 28
    :try_start_3
    invoke-virtual {p0}, Landroid/net/ConnectivityManager;->getActiveNetwork()Landroid/net/Network;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-virtual {p0, v0}, Landroid/net/ConnectivityManager;->getNetworkCapabilities(Landroid/net/Network;)Landroid/net/NetworkCapabilities;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    const/16 v4, 0x10

    .line 39
    .line 40
    invoke-virtual {v0, v4}, Landroid/net/NetworkCapabilities;->hasCapability(I)Z

    .line 41
    .line 42
    .line 43
    move-result v0
    :try_end_3
    .catch Ljava/lang/SecurityException; {:try_start_3 .. :try_end_3} :catch_0

    .line 44
    move v6, v0

    .line 45
    goto :goto_1

    .line 46
    :catch_0
    move-exception v0

    .line 47
    :try_start_4
    invoke-static {}, Lcvy;->b()V

    .line 48
    .line 49
    .line 50
    sget-object v4, Ldad;->a:Ljava/lang/String;

    .line 51
    .line 52
    const-string v6, "Unable to validate active network"

    .line 53
    .line 54
    invoke-static {v4, v6, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 55
    .line 56
    .line 57
    :cond_1
    move v6, v3

    .line 58
    :goto_1
    invoke-virtual {p0}, Landroid/net/ConnectivityManager;->isActiveNetworkMetered()Z

    .line 59
    .line 60
    .line 61
    move-result v7
    :try_end_4
    .catch Ljava/lang/SecurityException; {:try_start_4 .. :try_end_4} :catch_3

    .line 62
    if-eqz v1, :cond_2

    .line 63
    .line 64
    :try_start_5
    invoke-virtual {v1}, Landroid/net/NetworkInfo;->isRoaming()Z

    .line 65
    .line 66
    .line 67
    move-result p0
    :try_end_5
    .catch Ljava/lang/SecurityException; {:try_start_5 .. :try_end_5} :catch_1

    .line 68
    if-nez p0, :cond_2

    .line 69
    .line 70
    move v8, v2

    .line 71
    goto :goto_2

    .line 72
    :catch_1
    move-exception v0

    .line 73
    move-object p0, v0

    .line 74
    move v5, p1

    .line 75
    goto :goto_4

    .line 76
    :cond_2
    move v8, v3

    .line 77
    :goto_2
    :try_start_6
    new-instance v4, Lczd;
    :try_end_6
    .catch Ljava/lang/SecurityException; {:try_start_6 .. :try_end_6} :catch_3

    .line 78
    .line 79
    move v9, p1

    .line 80
    :try_start_7
    invoke-direct/range {v4 .. v9}, Lczd;-><init>(ZZZZZ)V
    :try_end_7
    .catch Ljava/lang/SecurityException; {:try_start_7 .. :try_end_7} :catch_2

    .line 81
    .line 82
    .line 83
    goto :goto_5

    .line 84
    :catch_2
    move-exception v0

    .line 85
    move v5, v9

    .line 86
    goto :goto_3

    .line 87
    :catch_3
    move-exception v0

    .line 88
    move v5, p1

    .line 89
    :goto_3
    move-object p0, v0

    .line 90
    :goto_4
    invoke-static {}, Lcvy;->b()V

    .line 91
    .line 92
    .line 93
    sget-object p1, Ldad;->a:Ljava/lang/String;

    .line 94
    .line 95
    const-string v0, "Unable to get active network state"

    .line 96
    .line 97
    invoke-static {p1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 98
    .line 99
    .line 100
    new-instance v0, Lczd;

    .line 101
    .line 102
    const/4 v3, 0x0

    .line 103
    const/4 v4, 0x1

    .line 104
    const/4 v1, 0x0

    .line 105
    const/4 v2, 0x0

    .line 106
    invoke-direct/range {v0 .. v5}, Lczd;-><init>(ZZZZZ)V

    .line 107
    .line 108
    .line 109
    move-object v4, v0

    .line 110
    :goto_5
    return-object v4
.end method
