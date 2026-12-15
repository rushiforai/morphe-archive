.class public final synthetic Lwis;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lwis;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lwis;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lwis;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lvlt;Ljava/util/List;I)V
    .locals 0

    .line 11
    iput p3, p0, Lwis;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwis;->b:Ljava/lang/Object;

    iput-object p2, p0, Lwis;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Lwis;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    sget-object v0, Laasm;->b:Ljava/util/Map;

    .line 9
    .line 10
    invoke-static {}, Laatn;->a()V

    .line 11
    .line 12
    .line 13
    sget-object v0, Laatm;->a:Ljava/util/Map;

    .line 14
    .line 15
    invoke-static {}, Laatn;->a()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lwis;->b:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object p0, p0, Lwis;->a:Ljava/lang/Object;

    .line 21
    .line 22
    sget-object v1, Laasl;->a:Laasl;

    .line 23
    .line 24
    invoke-virtual {v1}, Laasm;->c()V

    .line 25
    .line 26
    .line 27
    :try_start_0
    check-cast p0, Lcom/google/mlkit/vision/common/internal/MobileVisionBase;

    .line 28
    .line 29
    iget-object p0, p0, Lcom/google/mlkit/vision/common/internal/MobileVisionBase;->a:Lzxd;

    .line 30
    .line 31
    check-cast p0, Laaus;

    .line 32
    .line 33
    check-cast v0, Laatp;

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Laaus;->d(Laatp;)Laaqf;

    .line 36
    .line 37
    .line 38
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    invoke-virtual {v1}, Laasm;->close()V

    .line 40
    .line 41
    .line 42
    goto :goto_3

    .line 43
    :catchall_0
    move-exception v0

    .line 44
    move-object p0, v0

    .line 45
    :try_start_1
    invoke-virtual {v1}, Laasm;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :catchall_1
    move-exception v0

    .line 50
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    throw p0

    .line 54
    :cond_0
    iget-object v0, p0, Lwis;->a:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    :goto_1
    iget-object v2, p0, Lwis;->b:Ljava/lang/Object;

    .line 61
    .line 62
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    if-eqz v3, :cond_1

    .line 67
    .line 68
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    check-cast v3, Ljava/lang/String;

    .line 73
    .line 74
    check-cast v2, Lvlt;

    .line 75
    .line 76
    iget-object v2, v2, Lvlt;->h:Limy;

    .line 77
    .line 78
    const/4 v4, 0x0

    .line 79
    invoke-virtual {v2, v3, v1, v4}, Limy;->g(Ljava/lang/String;ZZ)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_1
    check-cast v2, Lvlt;

    .line 84
    .line 85
    iget-object p0, v2, Lvlt;->h:Limy;

    .line 86
    .line 87
    iget-object v2, p0, Limy;->c:Ljava/lang/Object;

    .line 88
    .line 89
    monitor-enter v2

    .line 90
    :try_start_2
    move-object p0, v2

    .line 91
    check-cast p0, Lvlv;

    .line 92
    .line 93
    invoke-virtual {p0, v1}, Lvlv;->c(Z)V

    .line 94
    .line 95
    .line 96
    monitor-exit v2

    .line 97
    const/4 p0, 0x0

    .line 98
    goto :goto_3

    .line 99
    :goto_2
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 100
    throw p0

    .line 101
    :catchall_2
    move-exception v0

    .line 102
    move-object p0, v0

    .line 103
    goto :goto_2

    .line 104
    :cond_2
    iget-object v0, p0, Lwis;->a:Ljava/lang/Object;

    .line 105
    .line 106
    sget-wide v2, Lwiy;->a:J

    .line 107
    .line 108
    if-eqz v0, :cond_3

    .line 109
    .line 110
    move-object v2, v0

    .line 111
    check-cast v2, Lwim;

    .line 112
    .line 113
    iget v2, v2, Lwim;->b:I

    .line 114
    .line 115
    if-eqz v2, :cond_3

    .line 116
    .line 117
    const/4 v3, 0x5

    .line 118
    if-eq v2, v3, :cond_3

    .line 119
    .line 120
    const/4 v3, 0x6

    .line 121
    if-eq v2, v3, :cond_3

    .line 122
    .line 123
    const/4 v3, 0x7

    .line 124
    if-eq v2, v3, :cond_3

    .line 125
    .line 126
    new-instance p0, Lwhz;

    .line 127
    .line 128
    const/4 v0, -0x1

    .line 129
    invoke-direct {p0, v0}, Lwhz;-><init>(I)V

    .line 130
    .line 131
    .line 132
    throw p0

    .line 133
    :cond_3
    if-eqz v0, :cond_4

    .line 134
    .line 135
    check-cast v0, Lwim;

    .line 136
    .line 137
    iget v0, v0, Lwim;->a:I

    .line 138
    .line 139
    add-int/2addr v1, v0

    .line 140
    :cond_4
    iget-object p0, p0, Lwis;->b:Ljava/lang/Object;

    .line 141
    .line 142
    new-instance v9, Ljava/util/ArrayList;

    .line 143
    .line 144
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 145
    .line 146
    .line 147
    new-instance v0, Lwim;

    .line 148
    .line 149
    check-cast p0, Lwig;

    .line 150
    .line 151
    iget-object v8, p0, Lwig;->a:Ljava/util/List;

    .line 152
    .line 153
    const/4 v10, 0x0

    .line 154
    const/4 v11, 0x0

    .line 155
    const/4 v2, 0x1

    .line 156
    const/4 v3, 0x0

    .line 157
    const-wide/16 v4, 0x0

    .line 158
    .line 159
    const-wide/16 v6, 0x0

    .line 160
    .line 161
    invoke-direct/range {v0 .. v11}, Lwim;-><init>(IIIJJLjava/util/List;Ljava/util/List;Landroid/app/PendingIntent;Ljava/util/List;)V

    .line 162
    .line 163
    .line 164
    move-object p0, v0

    .line 165
    :goto_3
    return-object p0
.end method
