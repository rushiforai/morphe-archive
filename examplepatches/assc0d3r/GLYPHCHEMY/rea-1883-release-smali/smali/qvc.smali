.class public final Lqvc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;
.implements Lqzl;


# static fields
.field public static final synthetic a:I

.field private static final b:Lj$/time/Duration;


# instance fields
.field private final c:Landroid/content/Context;

.field private final d:Ljava/util/function/Supplier;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x5

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqvc;->b:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    new-instance v0, Lnsf;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p1, v1}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lqvc;->c:Landroid/content/Context;

    .line 11
    .line 12
    iput-object v0, p0, Lqvc;->d:Ljava/util/function/Supplier;

    .line 13
    .line 14
    return-void
.end method

.method private final declared-synchronized a()V
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqvc;->d:Ljava/util/function/Supplier;

    .line 3
    .line 4
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lacbh;

    .line 9
    .line 10
    invoke-static {v0}, Lkwf;->a(Labza;)Lkwe;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    sget-object v2, Lqvc;->b:Lj$/time/Duration;

    .line 15
    .line 16
    invoke-virtual {v1, v2}, Lacrs;->e(Lj$/time/Duration;)Lacrs;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lkwe;

    .line 21
    .line 22
    iget-object v2, p0, Lqvc;->c:Landroid/content/Context;

    .line 23
    .line 24
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    const-string v4, ""

    .line 29
    .line 30
    const v5, 0x7f1409ff

    .line 31
    .line 32
    .line 33
    invoke-virtual {v3, v5, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    const v3, 0x7f1408cf

    .line 48
    .line 49
    .line 50
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    :cond_0
    sget-object v2, Lkwi;->a:Lkwi;

    .line 55
    .line 56
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    invoke-virtual {v4}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast v5, Lkwi;

    .line 66
    .line 67
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    iget v6, v5, Lkwi;->b:I

    .line 71
    .line 72
    or-int/lit8 v6, v6, 0x1

    .line 73
    .line 74
    iput v6, v5, Lkwi;->b:I

    .line 75
    .line 76
    iput-object v3, v5, Lkwi;->c:Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    check-cast v3, Lkwi;

    .line 83
    .line 84
    iget-object v4, v1, Lacrs;->a:Labza;

    .line 85
    .line 86
    sget-object v5, Lkwf;->b:Lacce;

    .line 87
    .line 88
    if-nez v5, :cond_2

    .line 89
    .line 90
    const-class v5, Lkwf;

    .line 91
    .line 92
    monitor-enter v5
    :try_end_0
    .catch Lacdj; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 93
    :try_start_1
    sget-object v6, Lkwf;->b:Lacce;

    .line 94
    .line 95
    if-nez v6, :cond_1

    .line 96
    .line 97
    invoke-static {}, Lacce;->c()Laccb;

    .line 98
    .line 99
    .line 100
    move-result-object v6

    .line 101
    sget-object v7, Laccd;->a:Laccd;

    .line 102
    .line 103
    iput-object v7, v6, Laccb;->c:Laccd;

    .line 104
    .line 105
    const-string v7, "com.google.android.apps.pixel.customizationbundle.tiktok.dataseed.proto.DataSeedService"

    .line 106
    .line 107
    const-string v8, "NotifyGboardThemeChange"

    .line 108
    .line 109
    invoke-static {v7, v8}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    iput-object v7, v6, Laccb;->d:Ljava/lang/String;

    .line 114
    .line 115
    invoke-virtual {v6}, Laccb;->b()V

    .line 116
    .line 117
    .line 118
    sget-object v7, Lacro;->a:Laawt;

    .line 119
    .line 120
    new-instance v7, Lacrm;

    .line 121
    .line 122
    invoke-direct {v7, v2}, Lacrm;-><init>(Laayi;)V

    .line 123
    .line 124
    .line 125
    iput-object v7, v6, Laccb;->a:Laccc;

    .line 126
    .line 127
    sget-object v2, Laawr;->a:Laawr;

    .line 128
    .line 129
    new-instance v7, Lacrm;

    .line 130
    .line 131
    invoke-direct {v7, v2}, Lacrm;-><init>(Laayi;)V

    .line 132
    .line 133
    .line 134
    iput-object v7, v6, Laccb;->b:Laccc;

    .line 135
    .line 136
    invoke-virtual {v6}, Laccb;->a()Lacce;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    sput-object v2, Lkwf;->b:Lacce;

    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_1
    move-object v2, v6

    .line 144
    :goto_0
    monitor-exit v5

    .line 145
    move-object v5, v2

    .line 146
    goto :goto_2

    .line 147
    :goto_1
    monitor-exit v5
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 148
    :try_start_2
    throw v0

    .line 149
    :catchall_0
    move-exception v0

    .line 150
    goto :goto_1

    .line 151
    :cond_2
    :goto_2
    iget-object v1, v1, Lacrs;->b:Labyz;

    .line 152
    .line 153
    invoke-virtual {v4, v5, v1}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    invoke-static {v1, v3}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    new-instance v2, Lqsb;

    .line 165
    .line 166
    const/4 v3, 0x4

    .line 167
    invoke-direct {v2, v0, v3}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 168
    .line 169
    .line 170
    sget-object v0, Lyav;->a:Lyav;

    .line 171
    .line 172
    invoke-interface {v1, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_2
    .catch Lacdj; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 173
    .line 174
    .line 175
    goto :goto_4

    .line 176
    :goto_3
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 177
    throw v0

    .line 178
    :catchall_1
    move-exception v0

    .line 179
    goto :goto_3

    .line 180
    :catch_0
    :goto_4
    monitor-exit p0

    .line 181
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
    .locals 0

    .line 1
    const-string p1, "PixelBundleModule.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p1, p0, Lqvc;->c:Landroid/content/Context;

    .line 7
    .line 8
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const p2, 0x7f1409ff

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1, p0, p2}, Lqzm;->Z(Lqzl;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "PixelBundleModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lqvc;->c:Landroid/content/Context;

    .line 7
    .line 8
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const v1, 0x7f1409ff

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, p0, v1}, Lqzm;->ah(Lqzl;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    throw p0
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

.method public final gp(Lqzm;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqvc;->a()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
