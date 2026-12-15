.class public final Lckw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcko;
.implements Lckp;


# instance fields
.field public final a:Lacxs;

.field public b:Z

.field public c:Z

.field public final d:Lluk;


# direct methods
.method public constructor <init>(Lluk;Lacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lckw;->d:Lluk;

    .line 5
    .line 6
    iput-object p2, p0, Lckw;->a:Lacxs;

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    iput-boolean p1, p0, Lckw;->c:Z

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Landroid/os/Bundle;
    .locals 0

    .line 1
    iget-object p0, p0, Lckw;->d:Lluk;

    .line 2
    .line 3
    invoke-virtual {p0}, Lluk;->c()Landroid/os/Bundle;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Landroid/os/Bundle;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    iput-boolean v2, v0, Lckw;->b:Z

    .line 7
    .line 8
    iget-object v0, v0, Lckw;->d:Lluk;

    .line 9
    .line 10
    iget-object v2, v0, Lluk;->a:Ljava/lang/Object;

    .line 11
    .line 12
    monitor-enter v2

    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    :try_start_0
    invoke-static {v1}, Lckm;->b(Landroid/os/Bundle;)Ljava/util/Map;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-interface {v3}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-eqz v4, :cond_1

    .line 32
    .line 33
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    check-cast v4, Ljava/lang/String;

    .line 38
    .line 39
    invoke-static {v1, v4}, Lckm;->a(Landroid/os/Bundle;Ljava/lang/String;)Landroid/os/Bundle;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    if-eqz v5, :cond_0

    .line 44
    .line 45
    iget-object v6, v0, Lluk;->c:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast v6, Lbao;

    .line 48
    .line 49
    invoke-virtual {v6, v4, v5}, Lbao;->f(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    :cond_0
    goto :goto_0

    .line 53
    :cond_1
    iget-object v1, v0, Lluk;->b:Ljava/lang/Object;

    .line 54
    .line 55
    move-object v3, v1

    .line 56
    check-cast v3, Lbao;

    .line 57
    .line 58
    iget-object v3, v3, Lbao;->b:[Ljava/lang/Object;

    .line 59
    .line 60
    move-object v4, v1

    .line 61
    check-cast v4, Lbao;

    .line 62
    .line 63
    iget-object v4, v4, Lbao;->c:[Ljava/lang/Object;

    .line 64
    .line 65
    check-cast v1, Lbao;

    .line 66
    .line 67
    iget-object v1, v1, Lbao;->a:[J

    .line 68
    .line 69
    array-length v5, v1

    .line 70
    add-int/lit8 v5, v5, -0x2

    .line 71
    .line 72
    if-ltz v5, :cond_5

    .line 73
    .line 74
    const/4 v6, 0x0

    .line 75
    move v7, v6

    .line 76
    :goto_1
    aget-wide v8, v1, v7

    .line 77
    .line 78
    not-long v10, v8

    .line 79
    const/4 v12, 0x7

    .line 80
    shl-long/2addr v10, v12

    .line 81
    and-long/2addr v10, v8

    .line 82
    const-wide v12, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 83
    .line 84
    .line 85
    .line 86
    .line 87
    and-long/2addr v10, v12

    .line 88
    cmp-long v10, v10, v12

    .line 89
    .line 90
    if-eqz v10, :cond_4

    .line 91
    .line 92
    sub-int v10, v7, v5

    .line 93
    .line 94
    move v11, v6

    .line 95
    :goto_2
    not-int v12, v10

    .line 96
    ushr-int/lit8 v12, v12, 0x1f

    .line 97
    .line 98
    const/16 v13, 0x8

    .line 99
    .line 100
    rsub-int/lit8 v12, v12, 0x8

    .line 101
    .line 102
    if-ge v11, v12, :cond_3

    .line 103
    .line 104
    const-wide/16 v14, 0xff

    .line 105
    .line 106
    and-long/2addr v14, v8

    .line 107
    const-wide/16 v16, 0x80

    .line 108
    .line 109
    cmp-long v12, v14, v16

    .line 110
    .line 111
    if-gez v12, :cond_2

    .line 112
    .line 113
    shl-int/lit8 v12, v7, 0x3

    .line 114
    .line 115
    add-int/2addr v12, v11

    .line 116
    aget-object v14, v3, v12

    .line 117
    .line 118
    aget-object v12, v4, v12

    .line 119
    .line 120
    check-cast v12, Lcks;

    .line 121
    .line 122
    check-cast v14, Ljava/lang/String;

    .line 123
    .line 124
    iget-object v15, v0, Lluk;->c:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast v15, Lbao;

    .line 127
    .line 128
    invoke-virtual {v15, v14}, Lbao;->e(Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v14

    .line 132
    check-cast v14, Landroid/os/Bundle;

    .line 133
    .line 134
    invoke-interface {v12, v14}, Lcks;->c(Landroid/os/Bundle;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 135
    .line 136
    .line 137
    :cond_2
    shr-long/2addr v8, v13

    .line 138
    add-int/lit8 v11, v11, 0x1

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_3
    if-ne v12, v13, :cond_5

    .line 142
    .line 143
    :cond_4
    if-eq v7, v5, :cond_5

    .line 144
    .line 145
    add-int/lit8 v7, v7, 0x1

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_5
    monitor-exit v2

    .line 149
    return-void

    .line 150
    :catchall_0
    move-exception v0

    .line 151
    monitor-exit v2

    .line 152
    throw v0
.end method
