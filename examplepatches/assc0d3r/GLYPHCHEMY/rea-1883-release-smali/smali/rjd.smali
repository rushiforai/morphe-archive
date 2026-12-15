.class public final Lrjd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/hardware/display/DisplayManager$DisplayListener;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;

.field static final c:Lomh;


# instance fields
.field public final d:Lycf;

.field public final e:Landroid/content/BroadcastReceiver;

.field public final f:Lomf;

.field public final g:Landroid/content/Context;

.field public final h:Lwsj;

.field public final i:Lj$/util/concurrent/ConcurrentHashMap;

.field private j:Lomf;

.field private final k:Lwsj;

.field private final l:Lwsj;

.field private m:Ljava/lang/String;

.field private n:Ljava/lang/String;

.field private o:Lrjh;

.field private p:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrjd;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "device_country_for_testing"

    .line 10
    .line 11
    const-string v1, ""

    .line 12
    .line 13
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lrjd;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "ignore_restricted_networks_when_no_active_network"

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lrjd;->c:Lomh;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    new-instance v0, Lkrq;

    .line 2
    .line 3
    const/16 v1, 0x13

    .line 4
    .line 5
    invoke-direct {v0, p1, v1}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    new-instance v1, Lkrq;

    .line 13
    .line 14
    const/16 v2, 0x14

    .line 15
    .line 16
    invoke-direct {v1, p1, v2}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    invoke-static {v1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    new-instance v2, Lrsd;

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    invoke-direct {v2, p1, v3}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-static {v2}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    invoke-virtual {v3}, Lnqa;->f()Lycf;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    iput-object v3, p0, Lrjd;->d:Lycf;

    .line 45
    .line 46
    new-instance v3, Lrjc;

    .line 47
    .line 48
    invoke-direct {v3, p0}, Lrjc;-><init>(Lrjd;)V

    .line 49
    .line 50
    .line 51
    iput-object v3, p0, Lrjd;->e:Landroid/content/BroadcastReceiver;

    .line 52
    .line 53
    new-instance v3, Lqyw;

    .line 54
    .line 55
    const/4 v4, 0x3

    .line 56
    invoke-direct {v3, p0, v4}, Lqyw;-><init>(Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    iput-object v3, p0, Lrjd;->f:Lomf;

    .line 60
    .line 61
    sget-object v3, Lrjh;->a:Lrjh;

    .line 62
    .line 63
    iput-object v3, p0, Lrjd;->o:Lrjh;

    .line 64
    .line 65
    const/4 v3, 0x0

    .line 66
    iput-boolean v3, p0, Lrjd;->p:Z

    .line 67
    .line 68
    new-instance v3, Lj$/util/concurrent/ConcurrentHashMap;

    .line 69
    .line 70
    invoke-direct {v3}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 71
    .line 72
    .line 73
    iput-object v3, p0, Lrjd;->i:Lj$/util/concurrent/ConcurrentHashMap;

    .line 74
    .line 75
    iput-object p1, p0, Lrjd;->g:Landroid/content/Context;

    .line 76
    .line 77
    iput-object v0, p0, Lrjd;->k:Lwsj;

    .line 78
    .line 79
    iput-object v1, p0, Lrjd;->l:Lwsj;

    .line 80
    .line 81
    iput-object v2, p0, Lrjd;->h:Lwsj;

    .line 82
    .line 83
    return-void
.end method

.method public static f(Landroid/content/Context;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "airplane_mode_on"

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-static {p0, v0, v1}, Landroid/provider/Settings$Global;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;I)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    :cond_0
    return v1
.end method

.method private final h(Landroid/net/Network;Z)Lrjh;
    .locals 7

    .line 1
    const-string v5, "DeviceStatusMonitor.java"

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    sget-object p0, Lrjh;->b:Lrjh;

    .line 6
    .line 7
    return-object p0

    .line 8
    :cond_0
    :try_start_0
    iget-object v0, p0, Lrjd;->l:Lwsj;

    .line 9
    .line 10
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Landroid/net/ConnectivityManager;

    .line 15
    .line 16
    invoke-virtual {v0, p1}, Landroid/net/ConnectivityManager;->getNetworkCapabilities(Landroid/net/Network;)Landroid/net/NetworkCapabilities;

    .line 17
    .line 18
    .line 19
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    const-string v0, "getNetworkState"

    .line 21
    .line 22
    const-string v1, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 23
    .line 24
    if-nez p1, :cond_1

    .line 25
    .line 26
    :try_start_1
    sget-object p0, Lrjd;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const/16 p1, 0x168

    .line 35
    .line 36
    invoke-interface {p0, v1, v0, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Lxhd;

    .line 41
    .line 42
    const-string p1, "Network capabilities are unknown."

    .line 43
    .line 44
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    sget-object p0, Lrjh;->e:Lrjh;

    .line 48
    .line 49
    return-object p0

    .line 50
    :cond_1
    const/16 v2, 0xc

    .line 51
    .line 52
    invoke-virtual {p1, v2}, Landroid/net/NetworkCapabilities;->hasCapability(I)Z

    .line 53
    .line 54
    .line 55
    move-result v2

    .line 56
    if-nez v2, :cond_2

    .line 57
    .line 58
    sget-object p0, Lrjd;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const/16 p1, 0x16d

    .line 67
    .line 68
    invoke-interface {p0, v1, v0, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lxhd;

    .line 73
    .line 74
    const-string p1, "Network has no NET_CAPABILITY_INTERNET capability."

    .line 75
    .line 76
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    sget-object p0, Lrjh;->b:Lrjh;

    .line 80
    .line 81
    return-object p0

    .line 82
    :cond_2
    if-eqz p2, :cond_4

    .line 83
    .line 84
    const/16 p2, 0xd

    .line 85
    .line 86
    invoke-virtual {p1, p2}, Landroid/net/NetworkCapabilities;->hasCapability(I)Z

    .line 87
    .line 88
    .line 89
    move-result p2

    .line 90
    if-eqz p2, :cond_3

    .line 91
    .line 92
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 93
    .line 94
    const/16 v2, 0x24

    .line 95
    .line 96
    if-lt p2, v2, :cond_4

    .line 97
    .line 98
    const/16 p2, 0xa

    .line 99
    .line 100
    invoke-virtual {p1, p2}, Landroid/net/NetworkCapabilities;->hasTransport(I)Z

    .line 101
    .line 102
    .line 103
    move-result p2

    .line 104
    if-eqz p2, :cond_4

    .line 105
    .line 106
    const/16 p2, 0x25

    .line 107
    .line 108
    invoke-virtual {p1, p2}, Landroid/net/NetworkCapabilities;->hasCapability(I)Z

    .line 109
    .line 110
    .line 111
    move-result p2

    .line 112
    if-nez p2, :cond_4

    .line 113
    .line 114
    :cond_3
    sget-object p0, Lrjd;->a:Lxhg;

    .line 115
    .line 116
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p0, Lxhd;

    .line 121
    .line 122
    const/16 p1, 0x172

    .line 123
    .line 124
    invoke-interface {p0, v1, v0, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    check-cast p0, Lxhd;

    .line 129
    .line 130
    const-string p1, "Fallback network is restricted or bandwidth-constrained satellite."

    .line 131
    .line 132
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    sget-object p0, Lrjh;->b:Lrjh;

    .line 136
    .line 137
    goto :goto_0

    .line 138
    :cond_4
    const/4 p2, 0x2

    .line 139
    invoke-virtual {p1, p2}, Landroid/net/NetworkCapabilities;->hasTransport(I)Z

    .line 140
    .line 141
    .line 142
    move-result p2

    .line 143
    if-eqz p2, :cond_5

    .line 144
    .line 145
    sget-object p0, Lrjh;->f:Lrjh;

    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_5
    const/16 p2, 0xb

    .line 149
    .line 150
    invoke-virtual {p1, p2}, Landroid/net/NetworkCapabilities;->hasCapability(I)Z

    .line 151
    .line 152
    .line 153
    move-result p2

    .line 154
    if-eqz p2, :cond_6

    .line 155
    .line 156
    sget-object p0, Lrjh;->d:Lrjh;

    .line 157
    .line 158
    goto :goto_0

    .line 159
    :cond_6
    const/4 p2, 0x1

    .line 160
    invoke-virtual {p1, p2}, Landroid/net/NetworkCapabilities;->hasTransport(I)Z

    .line 161
    .line 162
    .line 163
    move-result p2

    .line 164
    if-eqz p2, :cond_8

    .line 165
    .line 166
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 167
    .line 168
    const/16 p1, 0x1c

    .line 169
    .line 170
    if-lt p0, p1, :cond_7

    .line 171
    .line 172
    sget-object p0, Lrjd;->a:Lxhg;

    .line 173
    .line 174
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    check-cast p0, Lxhd;

    .line 179
    .line 180
    const/16 p1, 0x183

    .line 181
    .line 182
    invoke-interface {p0, v1, v0, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    check-cast p0, Lxhd;

    .line 187
    .line 188
    const-string p1, "Network has WIFI transport but no NET_CAPABILITY_NOT_METERED capability."

    .line 189
    .line 190
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    sget-object p0, Lrjh;->c:Lrjh;

    .line 194
    .line 195
    goto :goto_0

    .line 196
    :cond_7
    sget-object p0, Lrjh;->d:Lrjh;

    .line 197
    .line 198
    goto :goto_0

    .line 199
    :cond_8
    const/4 p2, 0x0

    .line 200
    invoke-virtual {p1, p2}, Landroid/net/NetworkCapabilities;->hasTransport(I)Z

    .line 201
    .line 202
    .line 203
    move-result p1

    .line 204
    if-eqz p1, :cond_9

    .line 205
    .line 206
    sget-object p0, Lrjh;->c:Lrjh;

    .line 207
    .line 208
    goto :goto_0

    .line 209
    :cond_9
    iget-object p0, p0, Lrjd;->k:Lwsj;

    .line 210
    .line 211
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    check-cast p0, Landroid/telephony/TelephonyManager;

    .line 216
    .line 217
    if-eqz p0, :cond_a

    .line 218
    .line 219
    invoke-static {p0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/telephony/TelephonyManager;)Z

    .line 220
    .line 221
    .line 222
    move-result p0

    .line 223
    if-eqz p0, :cond_a

    .line 224
    .line 225
    sget-object p0, Lrjh;->c:Lrjh;

    .line 226
    .line 227
    goto :goto_0

    .line 228
    :cond_a
    sget-object p0, Lrjh;->e:Lrjh;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 229
    .line 230
    goto :goto_0

    .line 231
    :catch_0
    move-exception v0

    .line 232
    move-object p0, v0

    .line 233
    move-object v6, p0

    .line 234
    sget-object p0, Lrjd;->a:Lxhg;

    .line 235
    .line 236
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    const-string v3, "getNetworkState"

    .line 241
    .line 242
    const/16 v4, 0x195

    .line 243
    .line 244
    const-string v1, "Failed to get network state."

    .line 245
    .line 246
    const-string v2, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 247
    .line 248
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 249
    .line 250
    .line 251
    sget-object p0, Lrjh;->b:Lrjh;

    .line 252
    .line 253
    :goto_0
    return-object p0
.end method

.method private final i()Ljava/util/concurrent/Executor;
    .locals 1

    .line 1
    invoke-static {}, La;->ak()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lrjd;->d:Lycf;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Lyav;->a:Lyav;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method

.method private static j(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_2

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    if-nez p1, :cond_1

    .line 9
    .line 10
    :goto_0
    goto :goto_1

    .line 11
    :cond_1
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_2

    .line 16
    .line 17
    :goto_1
    move v0, v1

    .line 18
    :cond_2
    return v0
.end method


# virtual methods
.method public final a(Landroid/content/Intent;)Lrjh;
    .locals 12

    .line 1
    iget-object v0, p0, Lrjd;->l:Lwsj;

    .line 2
    .line 3
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Landroid/net/ConnectivityManager;

    .line 8
    .line 9
    const-string v1, "getCurrentNetworkState"

    .line 10
    .line 11
    const-string v2, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    const-string v9, "DeviceStatusMonitor.java"

    .line 15
    .line 16
    if-eqz v0, :cond_4

    .line 17
    .line 18
    :try_start_0
    invoke-virtual {v0}, Landroid/net/ConnectivityManager;->getAllNetworks()[Landroid/net/Network;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    array-length v5, v4

    .line 23
    if-gtz v5, :cond_0

    .line 24
    .line 25
    sget-object p0, Lrjd;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const/16 v0, 0x129

    .line 34
    .line 35
    invoke-interface {p0, v2, v1, v0, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const-string v0, "getCurrentNetworkState(): no networks"

    .line 42
    .line 43
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    sget-object p0, Lrjh;->b:Lrjh;

    .line 47
    .line 48
    return-object p0

    .line 49
    :cond_0
    invoke-virtual {v0}, Landroid/net/ConnectivityManager;->getActiveNetwork()Landroid/net/Network;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    invoke-direct {p0, v0, v3}, Lrjd;->h(Landroid/net/Network;Z)Lrjh;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    return-object p0

    .line 60
    :cond_1
    sget-object v0, Lrjd;->c:Lomh;

    .line 61
    .line 62
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    check-cast v0, Ljava/lang/Boolean;

    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    sget-object v6, Lrjh;->a:Lrjh;

    .line 73
    .line 74
    move v7, v3

    .line 75
    :goto_0
    if-ge v7, v5, :cond_3

    .line 76
    .line 77
    aget-object v8, v4, v7

    .line 78
    .line 79
    invoke-direct {p0, v8, v0}, Lrjd;->h(Landroid/net/Network;Z)Lrjh;

    .line 80
    .line 81
    .line 82
    move-result-object v8

    .line 83
    iget v10, v8, Lrjh;->g:I

    .line 84
    .line 85
    iget v11, v6, Lrjh;->g:I
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 86
    .line 87
    if-le v10, v11, :cond_2

    .line 88
    .line 89
    move-object v6, v8

    .line 90
    :cond_2
    add-int/lit8 v7, v7, 0x1

    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_3
    move-object p0, v6

    .line 94
    goto :goto_2

    .line 95
    :catch_0
    move-exception v0

    .line 96
    move-object p0, v0

    .line 97
    move-object v10, p0

    .line 98
    sget-object p0, Lrjd;->a:Lxhg;

    .line 99
    .line 100
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    const-string v7, "getCurrentNetworkState"

    .line 105
    .line 106
    const/16 v8, 0x13d

    .line 107
    .line 108
    const-string v5, "Failed to get active network state."

    .line 109
    .line 110
    const-string v6, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 111
    .line 112
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    :cond_4
    if-eqz p1, :cond_7

    .line 116
    .line 117
    const-string p0, "noConnectivity"

    .line 118
    .line 119
    invoke-virtual {p1, p0, v3}, Landroid/content/Intent;->getBooleanExtra(Ljava/lang/String;Z)Z

    .line 120
    .line 121
    .line 122
    move-result p0

    .line 123
    if-eqz p0, :cond_5

    .line 124
    .line 125
    sget-object p0, Lrjd;->a:Lxhg;

    .line 126
    .line 127
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    check-cast p0, Lxhd;

    .line 132
    .line 133
    const/16 p1, 0x145

    .line 134
    .line 135
    invoke-interface {p0, v2, v1, p1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    check-cast p0, Lxhd;

    .line 140
    .line 141
    const-string p1, "getCurrentNetworkState(): intent has EXTRA_NO_CONNECTIVITY"

    .line 142
    .line 143
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    sget-object p0, Lrjh;->b:Lrjh;

    .line 147
    .line 148
    goto :goto_2

    .line 149
    :cond_5
    sget-object p0, Lrjh;->e:Lrjh;

    .line 150
    .line 151
    invoke-virtual {p1}, Landroid/content/Intent;->getExtras()Landroid/os/Bundle;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    if-eqz p1, :cond_8

    .line 156
    .line 157
    const-string p0, "networkType"

    .line 158
    .line 159
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 160
    .line 161
    .line 162
    move-result p0

    .line 163
    const/4 p1, 0x1

    .line 164
    if-eq p0, p1, :cond_6

    .line 165
    .line 166
    const/16 p1, 0x9

    .line 167
    .line 168
    if-eq p0, p1, :cond_6

    .line 169
    .line 170
    sget-object p1, Lrjh;->c:Lrjh;

    .line 171
    .line 172
    goto :goto_1

    .line 173
    :cond_6
    sget-object p1, Lrjh;->d:Lrjh;

    .line 174
    .line 175
    :goto_1
    sget-object v0, Lrjd;->a:Lxhg;

    .line 176
    .line 177
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    check-cast v0, Lxhd;

    .line 182
    .line 183
    const/16 v3, 0x154

    .line 184
    .line 185
    invoke-interface {v0, v2, v1, v3, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    check-cast v0, Lxhd;

    .line 190
    .line 191
    const-string v1, "getCurrentNetworkState(): networkType = %s, newState = %s"

    .line 192
    .line 193
    invoke-interface {v0, v1, p0, p1}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    move-object p0, p1

    .line 197
    goto :goto_2

    .line 198
    :cond_7
    sget-object p0, Lrjh;->a:Lrjh;

    .line 199
    .line 200
    :cond_8
    :goto_2
    return-object p0
.end method

.method public final declared-synchronized b(Lrjh;ZZ)V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lrjd;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 11
    .line 12
    const-string v2, "notifyIfNetworkChanged"

    .line 13
    .line 14
    const-string v3, "DeviceStatusMonitor.java"

    .line 15
    .line 16
    const/16 v4, 0x119

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    const-string v3, "notifyIfNetworkChanged: newState = %s, airplaneModeOn = %s, notifyAnyway = %s"

    .line 33
    .line 34
    invoke-interface {v0, v3, p1, v1, v2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    if-nez p3, :cond_0

    .line 38
    .line 39
    iget-object p3, p0, Lrjd;->o:Lrjh;

    .line 40
    .line 41
    if-ne p1, p3, :cond_0

    .line 42
    .line 43
    iget-boolean p3, p0, Lrjd;->p:Z

    .line 44
    .line 45
    if-eq p3, p2, :cond_1

    .line 46
    .line 47
    :cond_0
    iput-object p1, p0, Lrjd;->o:Lrjh;

    .line 48
    .line 49
    iput-boolean p2, p0, Lrjd;->p:Z

    .line 50
    .line 51
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 52
    .line 53
    .line 54
    move-result-object p3

    .line 55
    new-instance v0, Lrji;

    .line 56
    .line 57
    invoke-direct {v0, p1, p2}, Lrji;-><init>(Lrjh;Z)V

    .line 58
    .line 59
    .line 60
    const-string p1, "NetworkInfoNotification.notifyNetworkInfoChanged->NotificationCenter.notify"

    .line 61
    .line 62
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 63
    .line 64
    .line 65
    :try_start_1
    invoke-virtual {p3, v0}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    .line 67
    .line 68
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 69
    .line 70
    .line 71
    :cond_1
    monitor-exit p0

    .line 72
    return-void

    .line 73
    :catchall_0
    move-exception p1

    .line 74
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 75
    .line 76
    .line 77
    throw p1

    .line 78
    :goto_0
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 79
    throw p1

    .line 80
    :catchall_1
    move-exception p1

    .line 81
    goto :goto_0
.end method

.method public final c()V
    .locals 3

    .line 1
    sget-boolean v0, Lskm;->b:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lrjd;->d:Lycf;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object v0, Lyav;->a:Lyav;

    .line 9
    .line 10
    :goto_0
    new-instance v1, Lqvl;

    .line 11
    .line 12
    const/4 v2, 0x6

    .line 13
    invoke-direct {v1, p0, v2}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final declared-synchronized d(Lomh;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrjd;->j:Lomf;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    :try_start_1
    new-instance v0, Lfga;

    .line 9
    .line 10
    const/16 v1, 0xd

    .line 11
    .line 12
    invoke-direct {v0, p0, v1}, Lfga;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lrjd;->j:Lomf;

    .line 16
    .line 17
    invoke-interface {p1, v0}, Lomh;->i(Lomf;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lrjd;->g(Lomh;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    .line 22
    .line 23
    monitor-exit p0

    .line 24
    :goto_0
    return-void

    .line 25
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 26
    throw p1

    .line 27
    :catchall_0
    move-exception p1

    .line 28
    goto :goto_1
.end method

.method public final declared-synchronized e(Z)V
    .locals 10

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lrjd;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 11
    .line 12
    const-string v2, "updateCountryInfo"

    .line 13
    .line 14
    const-string v8, "DeviceStatusMonitor.java"

    .line 15
    .line 16
    const/16 v3, 0xce

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "updateCountryInfo(), notifyAnyway = %s"

    .line 25
    .line 26
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    iget-object v1, p0, Lrjd;->m:Ljava/lang/String;

    .line 34
    .line 35
    iget-object v2, p0, Lrjd;->n:Ljava/lang/String;

    .line 36
    .line 37
    iget-object v0, p0, Lrjd;->k:Lwsj;

    .line 38
    .line 39
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Landroid/telephony/TelephonyManager;

    .line 44
    .line 45
    sget-object v3, Lrjd;->b:Lomh;

    .line 46
    .line 47
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    check-cast v3, Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 54
    .line 55
    .line 56
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 57
    if-nez v4, :cond_0

    .line 58
    .line 59
    move-object v1, v3

    .line 60
    move-object v2, v1

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    if-eqz v0, :cond_1

    .line 63
    .line 64
    :try_start_1
    invoke-virtual {v0}, Landroid/telephony/TelephonyManager;->getSimCountryIso()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    invoke-virtual {v0}, Landroid/telephony/TelephonyManager;->getNetworkCountryIso()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v2
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 72
    goto :goto_0

    .line 73
    :catch_0
    move-exception v0

    .line 74
    move-object v9, v0

    .line 75
    :try_start_2
    sget-object v0, Lrjd;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    const-string v4, "Failed to get sim / network country iso."

    .line 82
    .line 83
    const-string v5, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 84
    .line 85
    const-string v6, "updateCountryInfo"

    .line 86
    .line 87
    const/16 v7, 0xdf

    .line 88
    .line 89
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 90
    .line 91
    .line 92
    :cond_1
    :goto_0
    if-nez p1, :cond_2

    .line 93
    .line 94
    iget-object p1, p0, Lrjd;->m:Ljava/lang/String;

    .line 95
    .line 96
    invoke-static {v1, p1}, Lrjd;->j(Ljava/lang/String;Ljava/lang/String;)Z

    .line 97
    .line 98
    .line 99
    move-result p1

    .line 100
    if-nez p1, :cond_2

    .line 101
    .line 102
    iget-object p1, p0, Lrjd;->n:Ljava/lang/String;

    .line 103
    .line 104
    invoke-static {v2, p1}, Lrjd;->j(Ljava/lang/String;Ljava/lang/String;)Z

    .line 105
    .line 106
    .line 107
    move-result p1

    .line 108
    if-eqz p1, :cond_3

    .line 109
    .line 110
    :cond_2
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    new-instance v0, Lriy;

    .line 115
    .line 116
    invoke-direct {v0, v1, v2}, Lriy;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    const-string v3, "CountryInfoNotification.notifyCountryChanged->NotificationCenter.notify"

    .line 120
    .line 121
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 122
    .line 123
    .line 124
    :try_start_3
    invoke-virtual {p1, v0}, Lqpm;->k(Lqph;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 125
    .line 126
    .line 127
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 128
    .line 129
    .line 130
    :cond_3
    iput-object v1, p0, Lrjd;->m:Ljava/lang/String;

    .line 131
    .line 132
    iput-object v2, p0, Lrjd;->n:Ljava/lang/String;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 133
    .line 134
    monitor-exit p0

    .line 135
    return-void

    .line 136
    :catchall_0
    move-exception v0

    .line 137
    move-object p1, v0

    .line 138
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 139
    .line 140
    .line 141
    throw p1

    .line 142
    :goto_1
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 143
    throw p1

    .line 144
    :catchall_1
    move-exception v0

    .line 145
    move-object p1, v0

    .line 146
    goto :goto_1
.end method

.method public final declared-synchronized g(Lomh;)Z
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    check-cast v0, Ljava/lang/Boolean;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    sget-object v1, Lrjp;->a:Lrjp;

    .line 15
    .line 16
    invoke-static {v1}, Lqpg;->g(Lqpc;)Z

    .line 17
    .line 18
    .line 19
    iget-object v1, p0, Lrjd;->j:Lomf;

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-interface {p1, v1}, Lomh;->k(Lomf;)V

    .line 24
    .line 25
    .line 26
    const/4 p1, 0x0

    .line 27
    iput-object p1, p0, Lrjd;->j:Lomf;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    monitor-exit p0

    .line 30
    const/4 v0, 0x1

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    monitor-exit p0

    .line 33
    :goto_0
    return v0

    .line 34
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 35
    throw p1

    .line 36
    :catchall_0
    move-exception p1

    .line 37
    goto :goto_1
.end method

.method public final onDisplayAdded(I)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lrjd;->i()Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lncs;

    .line 6
    .line 7
    const/16 v2, 0xc

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, v2}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final onDisplayChanged(I)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lrjd;->i()Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lncs;

    .line 6
    .line 7
    const/16 v2, 0xa

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, v2}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final onDisplayRemoved(I)V
    .locals 3

    .line 1
    invoke-direct {p0}, Lrjd;->i()Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lncs;

    .line 6
    .line 7
    const/16 v2, 0xb

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, v2}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method
