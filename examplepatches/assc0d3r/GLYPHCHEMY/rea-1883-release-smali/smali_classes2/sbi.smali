.class public final synthetic Lsbi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;Lqhw;JI)V
    .locals 0

    .line 1
    iput p5, p0, Lsbi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsbi;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lsbi;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-wide p3, p0, Lsbi;->a:J

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;JI)V
    .locals 0

    .line 13
    iput p5, p0, Lsbi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsbi;->b:Ljava/lang/Object;

    iput-object p2, p0, Lsbi;->c:Ljava/lang/Object;

    iput-wide p3, p0, Lsbi;->a:J

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Lsbi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ljava/lang/Void;

    .line 10
    .line 11
    sget-object p1, Lsbq;->d:Lsbq;

    .line 12
    .line 13
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 18
    .line 19
    .line 20
    move-result-wide v0

    .line 21
    iget-wide v2, p0, Lsbi;->a:J

    .line 22
    .line 23
    sub-long/2addr v0, v2

    .line 24
    iget-object p0, p0, Lsbi;->b:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-interface {p0, p1, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 27
    .line 28
    .line 29
    new-instance p0, Lcvw;

    .line 30
    .line 31
    invoke-direct {p0}, Lcvw;-><init>()V

    .line 32
    .line 33
    .line 34
    return-object p0

    .line 35
    :cond_0
    check-cast p1, Lesc;

    .line 36
    .line 37
    invoke-virtual {p1}, Lesc;->a()Lwyx;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    new-instance v0, Lfoh;

    .line 46
    .line 47
    invoke-direct {v0, v2}, Lfoh;-><init>(I)V

    .line 48
    .line 49
    .line 50
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 55
    .line 56
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Lwyx;

    .line 61
    .line 62
    iget-object v0, p0, Lsbi;->b:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v0, Lfol;

    .line 65
    .line 66
    iget-object v1, v0, Lfol;->e:Ljava/util/Map;

    .line 67
    .line 68
    iget-object v2, p0, Lsbi;->c:Ljava/lang/Object;

    .line 69
    .line 70
    invoke-interface {v1, v2, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    iget-object v0, v0, Lfol;->b:Lmph;

    .line 74
    .line 75
    iget-wide v1, p0, Lsbi;->a:J

    .line 76
    .line 77
    new-instance p0, Lfod;

    .line 78
    .line 79
    invoke-static {v1, v2}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    invoke-static {v1, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    invoke-direct {p0, p1, v0}, Lfod;-><init>(Lwyx;Lj$/time/Duration;)V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_1
    check-cast p1, Ljava/lang/Void;

    .line 96
    .line 97
    sget-object p1, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->d:Lxhg;

    .line 98
    .line 99
    iget-object p1, p0, Lsbi;->b:Ljava/lang/Object;

    .line 100
    .line 101
    check-cast p1, Landroid/content/Context;

    .line 102
    .line 103
    const/4 v0, 0x0

    .line 104
    invoke-static {p1, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    const-string v3, "pref_training_cache_maintenance_task_last_run"

    .line 109
    .line 110
    const-wide/16 v4, 0x0

    .line 111
    .line 112
    invoke-virtual {p1, v3, v4, v5}, Lcgm;->c(Ljava/lang/String;J)J

    .line 113
    .line 114
    .line 115
    move-result-wide v6

    .line 116
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 117
    .line 118
    .line 119
    move-result-object v8

    .line 120
    invoke-virtual {v8}, Lj$/time/Instant;->toEpochMilli()J

    .line 121
    .line 122
    .line 123
    move-result-wide v8

    .line 124
    iget-object v10, p0, Lsbi;->c:Ljava/lang/Object;

    .line 125
    .line 126
    cmp-long v4, v6, v4

    .line 127
    .line 128
    if-nez v4, :cond_2

    .line 129
    .line 130
    sget-object v4, Lsbl;->p:Lsbl;

    .line 131
    .line 132
    const-wide/16 v5, -0x1

    .line 133
    .line 134
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 135
    .line 136
    .line 137
    move-result-object v5

    .line 138
    new-array v6, v1, [Ljava/lang/Object;

    .line 139
    .line 140
    aput-object v5, v6, v2

    .line 141
    .line 142
    invoke-interface {v10, v4, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_2
    sub-long v4, v8, v6

    .line 147
    .line 148
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 149
    .line 150
    const-wide/32 v6, 0x36ee80

    .line 151
    .line 152
    .line 153
    div-long/2addr v4, v6

    .line 154
    sget-object v6, Lsbl;->p:Lsbl;

    .line 155
    .line 156
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    new-array v5, v1, [Ljava/lang/Object;

    .line 161
    .line 162
    aput-object v4, v5, v2

    .line 163
    .line 164
    invoke-interface {v10, v6, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    :goto_0
    iget-wide v4, p0, Lsbi;->a:J

    .line 168
    .line 169
    invoke-virtual {p1, v3, v8, v9}, Lcgm;->h(Ljava/lang/String;J)V

    .line 170
    .line 171
    .line 172
    sget-object p0, Lsbl;->q:Lsbl;

    .line 173
    .line 174
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 175
    .line 176
    .line 177
    move-result-object p1

    .line 178
    new-array v1, v1, [Ljava/lang/Object;

    .line 179
    .line 180
    aput-object p1, v1, v2

    .line 181
    .line 182
    invoke-interface {v10, p0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    sget-object p0, Lsbq;->e:Lsbq;

    .line 186
    .line 187
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 192
    .line 193
    .line 194
    move-result-wide v1

    .line 195
    sub-long/2addr v1, v4

    .line 196
    invoke-interface {v10, p0, v1, v2}, Lqhw;->p(Lqif;J)V

    .line 197
    .line 198
    .line 199
    move-object p0, v0

    .line 200
    :goto_1
    return-object p0
.end method
