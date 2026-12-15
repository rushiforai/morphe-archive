.class public final Lkqu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxin;

.field public static volatile b:Lktc;

.field public static volatile c:Lktd;

.field public static volatile d:Lktc;

.field private static volatile f:Lktd;

.field private static volatile g:Lktd;


# instance fields
.field public final e:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "SpeechFactory"

    .line 2
    .line 3
    invoke-static {v0}, Lxin;->i(Ljava/lang/String;)Lxin;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkqu;->a:Lxin;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkqu;->e:Landroid/content/Context;

    .line 5
    .line 6
    sget-object p1, Lobw;->b:Lobw;

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public static a(Landroid/content/Context;Lktt;)Lktg;
    .locals 6

    .line 1
    iget-boolean v0, p1, Lktt;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget-object v0, p1, Lktt;->k:Lkts;

    .line 6
    .line 7
    sget-object v1, Lkts;->a:Lkts;

    .line 8
    .line 9
    const-string v2, "[Jetson] Using JETSON_LITE for offline fallback."

    .line 10
    .line 11
    const-string v3, "getSpeechRecognizerType"

    .line 12
    .line 13
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/SpeechRecognitionFactory"

    .line 14
    .line 15
    const-string v5, "SpeechRecognitionFactory.java"

    .line 16
    .line 17
    if-eq v0, v1, :cond_1

    .line 18
    .line 19
    invoke-static {p0, p1}, Lkqu;->m(Landroid/content/Context;Lktt;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    sget-object p1, Lkqu;->a:Lxin;

    .line 24
    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxij;

    .line 32
    .line 33
    const/16 p1, 0x67

    .line 34
    .line 35
    invoke-interface {p0, v4, v3, p1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxij;

    .line 40
    .line 41
    invoke-interface {p0, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Lktg;->c:Lktg;

    .line 45
    .line 46
    return-object p0

    .line 47
    :cond_0
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Lxij;

    .line 52
    .line 53
    const/16 p1, 0x6a

    .line 54
    .line 55
    invoke-interface {p0, v4, v3, p1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Lxij;

    .line 60
    .line 61
    const-string p1, "On-device fallback requested but JETSON_LITE is unavailable."

    .line 62
    .line 63
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_1
    invoke-static {p0, p1}, Lkqu;->n(Landroid/content/Context;Lktt;)Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-eqz v0, :cond_2

    .line 72
    .line 73
    sget-object p0, Lkqu;->a:Lxin;

    .line 74
    .line 75
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lxij;

    .line 80
    .line 81
    const/16 p1, 0x6e

    .line 82
    .line 83
    invoke-interface {p0, v4, v3, p1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Lxij;

    .line 88
    .line 89
    const-string p1, "[Jetson] Using NEW_S3 with Jetson S3 routing key."

    .line 90
    .line 91
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    sget-object p0, Lktg;->d:Lktg;

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_2
    invoke-static {p0, p1}, Lkqu;->m(Landroid/content/Context;Lktt;)Z

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    if-eqz p0, :cond_3

    .line 102
    .line 103
    sget-object p0, Lkqu;->a:Lxin;

    .line 104
    .line 105
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Lxij;

    .line 110
    .line 111
    const/16 p1, 0x72

    .line 112
    .line 113
    invoke-interface {p0, v4, v3, p1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    check-cast p0, Lxij;

    .line 118
    .line 119
    invoke-interface {p0, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    sget-object p0, Lktg;->c:Lktg;

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_3
    :goto_0
    sget-object p0, Lkqu;->a:Lxin;

    .line 126
    .line 127
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    check-cast p0, Lxij;

    .line 132
    .line 133
    const/16 p1, 0x76

    .line 134
    .line 135
    invoke-interface {p0, v4, v3, p1, v5}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    check-cast p0, Lxij;

    .line 140
    .line 141
    const-string p1, "[Jetson] Neither S3 nor Lite model is available. Falling back to Voice IME."

    .line 142
    .line 143
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    sget-object p0, Lktg;->g:Lktg;

    .line 147
    .line 148
    goto :goto_1

    .line 149
    :cond_4
    invoke-static {p0, p1}, Lkqu;->n(Landroid/content/Context;Lktt;)Z

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    if-eqz v0, :cond_5

    .line 154
    .line 155
    sget-object p0, Lktg;->d:Lktg;

    .line 156
    .line 157
    goto :goto_1

    .line 158
    :cond_5
    invoke-static {p0, p1}, Lkqu;->o(Landroid/content/Context;Lktt;)Z

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    if-eqz v0, :cond_6

    .line 163
    .line 164
    sget-object p0, Lktg;->f:Lktg;

    .line 165
    .line 166
    goto :goto_1

    .line 167
    :cond_6
    invoke-static {p0, p1}, Lkqu;->l(Landroid/content/Context;Lktt;)Z

    .line 168
    .line 169
    .line 170
    move-result p0

    .line 171
    if-eqz p0, :cond_7

    .line 172
    .line 173
    sget-object p0, Lktg;->b:Lktg;

    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_7
    sget-object p0, Lktg;->g:Lktg;

    .line 177
    .line 178
    :goto_1
    return-object p0
.end method

.method public static e()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "Primary"

    .line 7
    .line 8
    sget-object v2, Lkqu;->b:Lktc;

    .line 9
    .line 10
    invoke-static {v2, v0, v1}, Lkqu;->q(Lktc;Ljava/lang/StringBuilder;Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const-string v1, "Fallback"

    .line 14
    .line 15
    sget-object v2, Lkqu;->d:Lktc;

    .line 16
    .line 17
    invoke-static {v2, v0, v1}, Lkqu;->q(Lktc;Ljava/lang/StringBuilder;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    return-object v0
.end method

.method public static f(Lskw;)Ljava/lang/String;
    .locals 3

    .line 1
    sget-object v0, Lkqu;->b:Lktc;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast v0, Lksv;

    .line 7
    .line 8
    iget-object v0, v0, Lksv;->a:Lksp;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Lksp;->i(Lskw;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v0, v0, Lksp;->f:Lfyv;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {v0}, Lfyv;->g()Ljava/util/Collection;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-static {v0, p0}, Lksr;->b(Ljava/util/Collection;Lskw;)Lulo;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_0

    .line 29
    .line 30
    invoke-virtual {p0}, Lulo;->i()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    :cond_0
    return-object v1
.end method

.method public static declared-synchronized g(Lktc;)V
    .locals 1

    .line 1
    const-class v0, Lkqu;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sput-object p0, Lkqu;->d:Lktc;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    throw p0

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    goto :goto_0
.end method

.method public static declared-synchronized h(Lktd;)V
    .locals 1

    .line 1
    const-class v0, Lkqu;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sput-object p0, Lkqu;->g:Lktd;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    throw p0

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    goto :goto_0
.end method

.method public static declared-synchronized i(Lktd;)V
    .locals 1

    .line 1
    const-class v0, Lkqu;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sput-object p0, Lkqu;->f:Lktd;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    throw p0

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    goto :goto_0
.end method

.method public static declared-synchronized j(Lktc;)V
    .locals 6

    .line 1
    const-class v0, Lkqu;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lkqu;->b:Lktc;

    .line 5
    .line 6
    sput-object p0, Lkqu;->b:Lktc;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    if-nez p0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lksp;->a:Lxhg;

    .line 13
    .line 14
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lxhd;

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager"

    .line 21
    .line 22
    const-string v3, "cancelDownloadsAndDeletePacks"

    .line 23
    .line 24
    const-string v4, "SpeechPackManager.java"

    .line 25
    .line 26
    const/16 v5, 0x15b

    .line 27
    .line 28
    invoke-interface {p0, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v2, "cancelDownloadsAndDeletePacks()"

    .line 35
    .line 36
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    move-object p0, v1

    .line 40
    check-cast p0, Lksv;

    .line 41
    .line 42
    iget-object p0, p0, Lksv;->a:Lksp;

    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    invoke-virtual {p0, v2}, Lksp;->f(Lfyv;)V

    .line 46
    .line 47
    .line 48
    iget-object v2, p0, Lksp;->e:Ljava/lang/String;

    .line 49
    .line 50
    iget-object v3, p0, Lksp;->c:Lfza;

    .line 51
    .line 52
    invoke-interface {v3, v2}, Lfza;->j(Ljava/lang/String;)Lycb;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    new-instance v3, Ljap;

    .line 57
    .line 58
    const/16 v4, 0xe

    .line 59
    .line 60
    invoke-direct {v3, p0, v4}, Ljap;-><init>(Lksp;I)V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Lksp;->d:Ljava/util/concurrent/Executor;

    .line 64
    .line 65
    new-instance v4, Lybp;

    .line 66
    .line 67
    invoke-direct {v4, v2, v3}, Lybp;-><init>(Lycb;Lybn;)V

    .line 68
    .line 69
    .line 70
    invoke-interface {v2, v4, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 71
    .line 72
    .line 73
    move-object p0, v1

    .line 74
    check-cast p0, Lksv;

    .line 75
    .line 76
    iget-object p0, p0, Lksv;->b:Lqzm;

    .line 77
    .line 78
    const-string v2, "ondevice_pack_auto_download_started"

    .line 79
    .line 80
    const/4 v3, 0x0

    .line 81
    invoke-virtual {p0, v2, v3}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 82
    .line 83
    .line 84
    const v2, 0x7f140a3a

    .line 85
    .line 86
    .line 87
    invoke-virtual {p0, v2, v3}, Lcgm;->x(IZ)Z

    .line 88
    .line 89
    .line 90
    move-result v4

    .line 91
    if-eqz v4, :cond_0

    .line 92
    .line 93
    invoke-virtual {p0, v2, v3}, Lcgm;->q(IZ)V

    .line 94
    .line 95
    .line 96
    check-cast v1, Lksv;

    .line 97
    .line 98
    iget-object p0, v1, Lksv;->c:Lqhw;

    .line 99
    .line 100
    sget-object v1, Lsmt;->o:Lsmt;

    .line 101
    .line 102
    new-array v2, v3, [Ljava/lang/Object;

    .line 103
    .line 104
    invoke-interface {p0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 105
    .line 106
    .line 107
    :cond_0
    monitor-exit v0

    .line 108
    return-void

    .line 109
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 110
    throw p0

    .line 111
    :catchall_0
    move-exception p0

    .line 112
    goto :goto_0
.end method

.method public static declared-synchronized k(Lktd;)V
    .locals 1

    .line 1
    const-class v0, Lkqu;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sput-object p0, Lkqu;->c:Lktd;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    throw p0

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    goto :goto_0
.end method

.method public static l(Landroid/content/Context;Lktt;)Z
    .locals 1

    .line 1
    iget-boolean v0, p1, Lktt;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lkqu;->m(Landroid/content/Context;Lktt;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object v0, Lkqu;->d:Lktc;

    .line 11
    .line 12
    invoke-static {v0, p0, p1}, Lkqu;->r(Lktd;Landroid/content/Context;Lktt;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    return p0
.end method

.method public static m(Landroid/content/Context;Lktt;)Z
    .locals 1

    .line 1
    sget-object v0, Lkqu;->g:Lktd;

    .line 2
    .line 3
    invoke-static {v0, p0, p1}, Lkqu;->r(Lktd;Landroid/content/Context;Lktt;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public static n(Landroid/content/Context;Lktt;)Z
    .locals 1

    .line 1
    sget-object v0, Lkqu;->f:Lktd;

    .line 2
    .line 3
    invoke-static {v0, p0, p1}, Lkqu;->r(Lktd;Landroid/content/Context;Lktt;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public static o(Landroid/content/Context;Lktt;)Z
    .locals 1

    .line 1
    sget-object v0, Lkqu;->b:Lktc;

    .line 2
    .line 3
    invoke-static {v0, p0, p1}, Lkqu;->r(Lktd;Landroid/content/Context;Lktt;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method private final p(Lktd;Lktt;Lsmi;)Lkth;
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    iget-object p0, p0, Lkqu;->e:Landroid/content/Context;

    .line 6
    .line 7
    invoke-interface {p1, p0, p2, p3}, Lktd;->b(Landroid/content/Context;Lktt;Lsmi;)Lkth;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    return-object p0
.end method

.method private static q(Lktc;Ljava/lang/StringBuilder;Ljava/lang/String;)V
    .locals 2

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0}, Lktc;->d()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x2

    .line 8
    new-array v0, v0, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    aput-object p2, v0, v1

    .line 12
    .line 13
    const/4 p2, 0x1

    .line 14
    aput-object p0, v0, p2

    .line 15
    .line 16
    const-string p0, "%s on-device:\n%s"

    .line 17
    .line 18
    invoke-static {p0, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method private static r(Lktd;Landroid/content/Context;Lktt;)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lktd;->c(Landroid/content/Context;Lktt;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method


# virtual methods
.method final b(Lktt;Lsmi;)Lkth;
    .locals 3

    .line 1
    iget-object v0, p0, Lkqu;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lkqu;->m(Landroid/content/Context;Lktt;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    sget-object v0, Lkqu;->g:Lktd;

    .line 10
    .line 11
    invoke-direct {p0, v0, p1, p2}, Lkqu;->p(Lktd;Lktt;Lsmi;)Lkth;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object p1, Lkqu;->a:Lxin;

    .line 16
    .line 17
    const-string p2, "getJetsonLiteSpeechRecognizer"

    .line 18
    .line 19
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/SpeechRecognitionFactory"

    .line 20
    .line 21
    const-string v1, "SpeechRecognitionFactory.java"

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lxij;

    .line 30
    .line 31
    const/16 v2, 0xba

    .line 32
    .line 33
    invoke-interface {p1, v0, p2, v2, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxij;

    .line 38
    .line 39
    const-string p2, "[RD] Using JetsonLite recognizer."

    .line 40
    .line 41
    invoke-interface {p1, p2}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lxij;

    .line 50
    .line 51
    const/16 p1, 0xbd

    .line 52
    .line 53
    invoke-interface {p0, v0, p2, p1, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxij;

    .line 58
    .line 59
    const-string p1, "Failed to initialize JetsonLite recognizer."

    .line 60
    .line 61
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :cond_1
    const/4 p0, 0x0

    .line 65
    :goto_0
    return-object p0
.end method

.method final c(Lktt;Lsmi;)Lkth;
    .locals 3

    .line 1
    iget-object v0, p0, Lkqu;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lkqu;->n(Landroid/content/Context;Lktt;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    sget-object v0, Lkqu;->f:Lktd;

    .line 10
    .line 11
    invoke-direct {p0, v0, p1, p2}, Lkqu;->p(Lktd;Lktt;Lsmi;)Lkth;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object p1, Lkqu;->a:Lxin;

    .line 16
    .line 17
    const-string p2, "getNewS3SpeechRecognizer"

    .line 18
    .line 19
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/SpeechRecognitionFactory"

    .line 20
    .line 21
    const-string v1, "SpeechRecognitionFactory.java"

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lxij;

    .line 30
    .line 31
    const/16 v2, 0xaa

    .line 32
    .line 33
    invoke-interface {p1, v0, p2, v2, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lxij;

    .line 38
    .line 39
    const-string p2, "[RD] Using the new S3 recognizer. [news3]"

    .line 40
    .line 41
    invoke-interface {p1, p2}, Lxij;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lxij;

    .line 50
    .line 51
    const/16 p1, 0xad

    .line 52
    .line 53
    invoke-interface {p0, v0, p2, p1, v1}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxij;

    .line 58
    .line 59
    const-string p1, "[RD] Failed to initialize the new S3 recognizer. Falling back!! [news3]"

    .line 60
    .line 61
    invoke-interface {p0, p1}, Lxij;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :cond_1
    const/4 p0, 0x0

    .line 65
    :goto_0
    return-object p0
.end method

.method public final d(Lktd;Lktt;)Lkth;
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    iget-object p0, p0, Lkqu;->e:Landroid/content/Context;

    .line 6
    .line 7
    invoke-interface {p1, p0, p2}, Lktd;->a(Landroid/content/Context;Lktt;)Lkth;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    new-instance p2, Lkrl;

    .line 2
    .line 3
    iget-object p0, p0, Lkqu;->e:Landroid/content/Context;

    .line 4
    .line 5
    invoke-direct {p2, p0}, Lkrl;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p2}, Lkrl;->a()Lktt;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    invoke-static {p0, p2}, Lkqu;->a(Landroid/content/Context;Lktt;)Lktg;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const-string p2, "Recognizer type used: "

    .line 21
    .line 22
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    const-string p0, "Language model summary:\n"

    .line 30
    .line 31
    invoke-static {}, Lkqu;->e()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    invoke-virtual {p0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 43
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SpeechFactory"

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
