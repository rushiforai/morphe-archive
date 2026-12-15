.class public final Lpnb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field static final a:Lj$/time/Duration;

.field private static final b:Lxhg;


# instance fields
.field private final c:Landroid/content/Context;

.field private final d:Lqzm;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/iosswitcher/IosSwitcherDetectorModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpnb;->b:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lpnb;->a:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpnb;->c:Landroid/content/Context;

    .line 5
    .line 6
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lpnb;->d:Lqzm;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 10

    .line 1
    const-string p1, "IosSwitcherDetectorModule.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "IosSwitcherDetectorModule.java"

    .line 7
    .line 8
    :try_start_0
    iget-object p2, p0, Lpnb;->d:Lqzm;

    .line 9
    .line 10
    const v1, 0x7f1409a4

    .line 11
    .line 12
    .line 13
    invoke-virtual {p2, v1}, Lqzm;->ak(I)Z

    .line 14
    .line 15
    .line 16
    move-result p2

    .line 17
    if-nez p2, :cond_4

    .line 18
    .line 19
    invoke-static {}, Lnfp;->a()I

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    const/4 v2, 0x0

    .line 24
    if-lez p2, :cond_0

    .line 25
    .line 26
    const/4 v0, 0x3

    .line 27
    if-le p2, v0, :cond_1

    .line 28
    .line 29
    :cond_0
    invoke-static {}, Lpjh;->be()J

    .line 30
    .line 31
    .line 32
    move-result-wide v3

    .line 33
    const-wide/16 v5, 0x0

    .line 34
    .line 35
    cmp-long p2, v3, v5

    .line 36
    .line 37
    if-lez p2, :cond_3

    .line 38
    .line 39
    invoke-static {v3, v4}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {p2, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    invoke-virtual {p2}, Lj$/time/Duration;->isNegative()Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-nez v0, :cond_3

    .line 56
    .line 57
    sget-object v0, Lpnb;->a:Lj$/time/Duration;

    .line 58
    .line 59
    invoke-virtual {p2, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    if-gtz p2, :cond_3

    .line 64
    .line 65
    :cond_1
    const-string v8, "IosSwitcherDetectorModule.java"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 66
    .line 67
    :try_start_1
    iget-object p2, p0, Lpnb;->c:Landroid/content/Context;

    .line 68
    .line 69
    const-string v0, "source_device"

    .line 70
    .line 71
    invoke-static {p2, v0}, Lwji;->a(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const-string v3, "ios"

    .line 76
    .line 77
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    const/4 v3, 0x1

    .line 82
    if-nez v0, :cond_2

    .line 83
    .line 84
    const-string v0, "qs_restore_type"

    .line 85
    .line 86
    invoke-static {p2, v0}, Lwji;->a(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    const-string v0, "ios_usb"

    .line 91
    .line 92
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    if-nez v0, :cond_2

    .line 97
    .line 98
    const-string v0, "ios_wifi"

    .line 99
    .line 100
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-nez v0, :cond_2

    .line 105
    .line 106
    const-string v0, "ios_switch"

    .line 107
    .line 108
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result p2
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 112
    if-eqz p2, :cond_3

    .line 113
    .line 114
    :cond_2
    move v2, v3

    .line 115
    goto :goto_0

    .line 116
    :catch_0
    move-exception v0

    .line 117
    move-object p2, v0

    .line 118
    move-object v9, p2

    .line 119
    :try_start_2
    sget-object p2, Lpnb;->b:Lxhg;

    .line 120
    .line 121
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 122
    .line 123
    .line 124
    move-result-object v3

    .line 125
    const-string v5, "com/google/android/libraries/inputmethod/iosswitcher/IosSwitcherDetectorModule"

    .line 126
    .line 127
    const-string v6, "detectIosSwitcher"

    .line 128
    .line 129
    const-string v4, "Failed to detect iOS switcher."

    .line 130
    .line 131
    const/16 v7, 0x59

    .line 132
    .line 133
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 134
    .line 135
    .line 136
    :cond_3
    :goto_0
    iget-object p0, p0, Lpnb;->d:Lqzm;

    .line 137
    .line 138
    invoke-virtual {p0, v1, v2}, Lcgm;->q(IZ)V

    .line 139
    .line 140
    .line 141
    if-eqz v2, :cond_4

    .line 142
    .line 143
    sget-object p0, Lpnb;->b:Lxhg;

    .line 144
    .line 145
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    check-cast p0, Lxhd;

    .line 150
    .line 151
    const-string p2, "com/google/android/libraries/inputmethod/iosswitcher/IosSwitcherDetectorModule"

    .line 152
    .line 153
    const-string v0, "onCreate"

    .line 154
    .line 155
    const/16 v1, 0x33

    .line 156
    .line 157
    invoke-interface {p0, p2, v0, v1, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    check-cast p0, Lxhd;

    .line 162
    .line 163
    const-string p1, "iOS switcher detected."

    .line 164
    .line 165
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 166
    .line 167
    .line 168
    :cond_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 169
    .line 170
    .line 171
    return-void

    .line 172
    :catchall_0
    move-exception v0

    .line 173
    move-object p0, v0

    .line 174
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 175
    .line 176
    .line 177
    throw p0
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "IosSwitcherDetectorModule.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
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
