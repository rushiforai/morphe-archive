.class public final Lfbe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# instance fields
.field private a:Lwyx;

.field private final b:Lqhs;

.field private final c:Lqhw;


# direct methods
.method public constructor <init>(Lqhs;Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfbe;->b:Lqhs;

    .line 5
    .line 6
    iput-object p2, p0, Lfbe;->c:Lqhw;

    .line 7
    .line 8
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
    .locals 3

    .line 1
    const-string p2, "LatinMetricsFactoryModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    new-instance p2, Lwys;

    .line 7
    .line 8
    const/4 v0, 0x4

    .line 9
    invoke-direct {p2, v0}, Lwym;-><init>(I)V

    .line 10
    .line 11
    .line 12
    new-instance v0, Lfbh;

    .line 13
    .line 14
    iget-object v1, p0, Lfbe;->b:Lqhs;

    .line 15
    .line 16
    invoke-direct {v0, p1, v1}, Lfbh;-><init>(Landroid/content/Context;Lqhs;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    new-instance v0, Lijr;

    .line 23
    .line 24
    new-instance v2, Ljcv;

    .line 25
    .line 26
    invoke-direct {v2, p1}, Ljcv;-><init>(Landroid/content/Context;)V

    .line 27
    .line 28
    .line 29
    invoke-direct {v0, p1, v1, v2}, Lijr;-><init>(Landroid/content/Context;Lqhs;Ljcv;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    new-instance v0, Lfbc;

    .line 36
    .line 37
    invoke-direct {v0, v1}, Lfbc;-><init>(Lqhs;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    new-instance v0, Lijo;

    .line 44
    .line 45
    invoke-direct {v0, p1, v1}, Lijo;-><init>(Landroid/content/Context;Lqhs;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    new-instance v0, Lgzb;

    .line 52
    .line 53
    invoke-direct {v0, v1}, Lgzb;-><init>(Lqhs;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    new-instance v0, Lgyu;

    .line 60
    .line 61
    invoke-direct {v0, v1}, Lgyu;-><init>(Lqhs;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    new-instance v0, Lnwa;

    .line 68
    .line 69
    invoke-direct {v0, p1, v1}, Lnwa;-><init>(Landroid/content/Context;Lqhs;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    new-instance v0, Lnsj;

    .line 76
    .line 77
    invoke-direct {v0, p1, v1}, Lnsj;-><init>(Landroid/content/Context;Lqhs;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    new-instance v0, Lntt;

    .line 84
    .line 85
    invoke-direct {v0, p1, v1}, Lntt;-><init>(Landroid/content/Context;Lqhs;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    new-instance p1, Lnye;

    .line 92
    .line 93
    invoke-direct {p1, v1}, Lnye;-><init>(Lqhs;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p2, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    new-instance p1, Lfbj;

    .line 100
    .line 101
    invoke-direct {p1, v1}, Lfbj;-><init>(Lqhs;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p2, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    new-instance p1, Lgzd;

    .line 108
    .line 109
    invoke-direct {p1, v1}, Lgzd;-><init>(Lqhs;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p2, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    invoke-static {}, Lttq;->e()Z

    .line 116
    .line 117
    .line 118
    move-result p1

    .line 119
    if-eqz p1, :cond_0

    .line 120
    .line 121
    new-instance p1, Ltts;

    .line 122
    .line 123
    invoke-direct {p1, v1}, Ltts;-><init>(Lqhs;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p2, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    :cond_0
    new-instance p1, Lqqd;

    .line 130
    .line 131
    invoke-direct {p1, v1}, Lqqd;-><init>(Lqhs;)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p2, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {p2}, Lwys;->g()Lwyx;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    iput-object p1, p0, Lfbe;->a:Lwyx;

    .line 142
    .line 143
    move-object p2, p1

    .line 144
    check-cast p2, Lxed;

    .line 145
    .line 146
    iget p2, p2, Lxed;->d:I

    .line 147
    .line 148
    const/4 v0, 0x0

    .line 149
    :goto_0
    if-ge v0, p2, :cond_1

    .line 150
    .line 151
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v1

    .line 155
    check-cast v1, Lqhv;

    .line 156
    .line 157
    iget-object v2, p0, Lfbe;->c:Lqhw;

    .line 158
    .line 159
    invoke-interface {v2, v1}, Lqhw;->a(Lqhv;)Lqhw;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 160
    .line 161
    .line 162
    add-int/lit8 v0, v0, 0x1

    .line 163
    .line 164
    goto :goto_0

    .line 165
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 166
    .line 167
    .line 168
    return-void

    .line 169
    :catchall_0
    move-exception p0

    .line 170
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 171
    .line 172
    .line 173
    throw p0
.end method

.method public final gc()V
    .locals 4

    .line 1
    const-string v0, "LatinMetricsFactoryModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lfbe;->a:Lwyx;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lfbe;->c:Lqhw;

    .line 11
    .line 12
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    new-instance v2, Leqt;

    .line 17
    .line 18
    const/16 v3, 0x11

    .line 19
    .line 20
    invoke-direct {v2, v3}, Leqt;-><init>(I)V

    .line 21
    .line 22
    .line 23
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 28
    .line 29
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Ljava/util/Collection;

    .line 34
    .line 35
    invoke-interface {v1, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 36
    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    iput-object v0, p0, Lfbe;->a:Lwyx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :catchall_0
    move-exception p0

    .line 46
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 47
    .line 48
    .line 49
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

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
