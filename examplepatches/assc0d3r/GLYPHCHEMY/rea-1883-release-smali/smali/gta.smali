.class public final Lgta;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static volatile h:Lgta;


# instance fields
.field public final b:Landroid/app/backup/BackupManager;

.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Lgsv;

.field public final e:Lgsq;

.field public final f:Lgsj;

.field public final g:Lgse;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/history/ExpressionSharesHistoryStore"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgta;->a:Lxhg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    sput-object v0, Lgta;->h:Lgta;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Lrif;Lhac;Lmph;Landroid/app/backup/BackupManager;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p4, p0, Lgta;->b:Landroid/app/backup/BackupManager;

    .line 5
    .line 6
    iget-object p3, p1, Lrif;->b:Lycf;

    .line 7
    .line 8
    new-instance v0, Lycn;

    .line 9
    .line 10
    invoke-direct {v0, p3}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lgta;->c:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    new-instance p3, Lgsv;

    .line 16
    .line 17
    invoke-direct {p3, p1, p4}, Lgsv;-><init>(Lrif;Landroid/app/backup/BackupManager;)V

    .line 18
    .line 19
    .line 20
    iput-object p3, p0, Lgta;->d:Lgsv;

    .line 21
    .line 22
    new-instance p3, Lgsq;

    .line 23
    .line 24
    invoke-direct {p3, p1, p2, p4}, Lgsq;-><init>(Lrif;Lhac;Landroid/app/backup/BackupManager;)V

    .line 25
    .line 26
    .line 27
    iput-object p3, p0, Lgta;->e:Lgsq;

    .line 28
    .line 29
    new-instance p2, Lgse;

    .line 30
    .line 31
    invoke-direct {p2, p1, p4}, Lgse;-><init>(Lrif;Landroid/app/backup/BackupManager;)V

    .line 32
    .line 33
    .line 34
    iput-object p2, p0, Lgta;->g:Lgse;

    .line 35
    .line 36
    new-instance p2, Lgsj;

    .line 37
    .line 38
    invoke-direct {p2, p1, p4}, Lgsj;-><init>(Lrif;Landroid/app/backup/BackupManager;)V

    .line 39
    .line 40
    .line 41
    iput-object p2, p0, Lgta;->f:Lgsj;

    .line 42
    .line 43
    return-void
.end method

.method public static a(Landroid/content/Context;)Lgta;
    .locals 6

    .line 1
    sget-object v0, Lgta;->h:Lgta;

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    const-class v1, Lgta;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lgta;->h:Lgta;

    .line 9
    .line 10
    if-nez v0, :cond_3

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v0, Lvpq;

    .line 17
    .line 18
    invoke-direct {v0}, Lvpq;-><init>()V

    .line 19
    .line 20
    .line 21
    const-string v2, "CREATE TABLE IF NOT EXISTS emoticon_shares (emoticon TEXT NOT NULL, truncated_timestamp_millis INTEGER NOT NULL, last_event_millis INTEGER NOT NULL, shares INTEGER NOT NULL)"

    .line 22
    .line 23
    invoke-virtual {v0, v2}, Lvpq;->b(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-string v2, "CREATE TABLE IF NOT EXISTS emoji_shares (emoji TEXT NOT NULL, base_variant_emoji TEXT NOT NULL, truncated_timestamp_millis INTEGER NOT NULL, last_event_millis INTEGER NOT NULL, shares INTEGER NOT NULL)"

    .line 27
    .line 28
    invoke-virtual {v0, v2}, Lvpq;->b(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const-string v2, "CREATE TABLE IF NOT EXISTS animated_emoji_usage (animated_emoji TEXT NOT NULL, truncated_timestamp_millis INTEGER NOT NULL, last_event_millis INTEGER NOT NULL, usage INTEGER NOT NULL)"

    .line 32
    .line 33
    invoke-virtual {v0, v2}, Lvpq;->b(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    new-instance v2, Lgsk;

    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    invoke-direct {v2, p0, v3}, Lgsk;-><init>(Landroid/content/Context;Z)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v0, v2}, Lvpq;->a(Lvpt;)V

    .line 43
    .line 44
    .line 45
    new-instance v2, Lvps;

    .line 46
    .line 47
    const/4 v3, 0x1

    .line 48
    invoke-direct {v2, p0, v3}, Lvps;-><init>(Landroid/content/Context;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0, v2}, Lvpq;->a(Lvpt;)V

    .line 52
    .line 53
    .line 54
    new-instance v2, Lgsk;

    .line 55
    .line 56
    invoke-direct {v2, p0, v3}, Lgsk;-><init>(Landroid/content/Context;Z)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0, v2}, Lvpq;->a(Lvpt;)V

    .line 60
    .line 61
    .line 62
    const-string v2, "CREATE TABLE IF NOT EXISTS animated_emoji_usage (animated_emoji TEXT NOT NULL, truncated_timestamp_millis INTEGER NOT NULL, last_event_millis INTEGER NOT NULL, usage INTEGER NOT NULL)"

    .line 63
    .line 64
    invoke-virtual {v0, v2}, Lvpq;->b(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    const-string v2, "CREATE TABLE IF NOT EXISTS emoji_filters (emoji TEXT NOT NULL, last_event_millis INTEGER NOT NULL)"

    .line 68
    .line 69
    invoke-virtual {v0, v2}, Lvpq;->b(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object v2, v0, Lvpq;->c:Lvpr;

    .line 73
    .line 74
    if-nez v2, :cond_0

    .line 75
    .line 76
    new-instance v2, Lvpr;

    .line 77
    .line 78
    invoke-direct {v2}, Lvpr;-><init>()V

    .line 79
    .line 80
    .line 81
    iput-object v2, v0, Lvpq;->c:Lvpr;

    .line 82
    .line 83
    :cond_0
    new-instance v2, Lvpu;

    .line 84
    .line 85
    iget-object v3, v0, Lvpq;->d:Lwrk;

    .line 86
    .line 87
    iget-object v4, v0, Lvpq;->a:Lwys;

    .line 88
    .line 89
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    iget-object v5, v0, Lvpq;->b:Lwys;

    .line 94
    .line 95
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    iget-object v0, v0, Lvpq;->c:Lvpr;

    .line 100
    .line 101
    invoke-direct {v2, v3, v4, v5, v0}, Lvpu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    sget-object v0, Lrig;->a:Lrig;

    .line 105
    .line 106
    if-nez v0, :cond_2

    .line 107
    .line 108
    const-class v0, Lrig;

    .line 109
    .line 110
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 111
    :try_start_1
    sget-object v3, Lrig;->a:Lrig;

    .line 112
    .line 113
    if-nez v3, :cond_1

    .line 114
    .line 115
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 116
    .line 117
    .line 118
    move-result-object v3

    .line 119
    iget-object v3, v3, Lnqa;->c:Lycf;

    .line 120
    .line 121
    new-instance v4, Lrig;

    .line 122
    .line 123
    new-instance v5, Lrig;

    .line 124
    .line 125
    invoke-direct {v5, p0, v3}, Lrig;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    new-instance v3, Lvet;

    .line 129
    .line 130
    invoke-direct {v3, v5}, Lvet;-><init>(Lrig;)V

    .line 131
    .line 132
    .line 133
    invoke-direct {v4, v3}, Lrig;-><init>(Lvet;)V

    .line 134
    .line 135
    .line 136
    sput-object v4, Lrig;->a:Lrig;

    .line 137
    .line 138
    move-object v3, v4

    .line 139
    :cond_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 140
    move-object v0, v3

    .line 141
    :cond_2
    :try_start_2
    invoke-virtual {v0, v2}, Lrig;->a(Lvpu;)Lrif;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    invoke-static {p0}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    new-instance v3, Landroid/app/backup/BackupManager;

    .line 150
    .line 151
    invoke-direct {v3, p0}, Landroid/app/backup/BackupManager;-><init>(Landroid/content/Context;)V

    .line 152
    .line 153
    .line 154
    new-instance p0, Lgta;

    .line 155
    .line 156
    sget-object v4, Lnhz;->a:Lmph;

    .line 157
    .line 158
    invoke-direct {p0, v0, v2, v4, v3}, Lgta;-><init>(Lrif;Lhac;Lmph;Landroid/app/backup/BackupManager;)V

    .line 159
    .line 160
    .line 161
    sput-object p0, Lgta;->h:Lgta;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 162
    .line 163
    move-object v0, p0

    .line 164
    goto :goto_1

    .line 165
    :goto_0
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 166
    :try_start_4
    throw p0

    .line 167
    :catchall_0
    move-exception p0

    .line 168
    goto :goto_0

    .line 169
    :cond_3
    :goto_1
    monitor-exit v1

    .line 170
    goto :goto_3

    .line 171
    :goto_2
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 172
    throw p0

    .line 173
    :catchall_1
    move-exception p0

    .line 174
    goto :goto_2

    .line 175
    :cond_4
    :goto_3
    return-object v0
.end method
