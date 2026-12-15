.class public final Lkmq;
.super Lsej;
.source "PG"


# instance fields
.field final synthetic a:Lkmr;


# direct methods
.method public constructor <init>(Lkmr;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lkmq;->a:Lkmr;

    .line 2
    .line 3
    invoke-direct {p0}, Lsej;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lsei;Lsei;)V
    .locals 16

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    const-string v1, "ProactiveUndoTriggerExtension$undoRangeListener$1.onUndoRangeChanged"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v1, "oldRange"

    .line 9
    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    :try_start_0
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    const-string v1, "newRange"

    .line 16
    .line 17
    if-nez v0, :cond_1

    .line 18
    .line 19
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_1
    move-object/from16 v1, p0

    .line 23
    .line 24
    iget-object v1, v1, Lkmq;->a:Lkmr;

    .line 25
    .line 26
    iget-boolean v2, v1, Lkmr;->k:Z

    .line 27
    .line 28
    if-nez v2, :cond_f

    .line 29
    .line 30
    iput-object v0, v1, Lkmr;->l:Lsei;

    .line 31
    .line 32
    iget-object v2, v1, Lkmr;->f:Lsea;

    .line 33
    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    iget-object v3, v2, Lsea;->f:Ljava/lang/Integer;

    .line 37
    .line 38
    if-nez v3, :cond_3

    .line 39
    .line 40
    :cond_2
    iget-object v3, v1, Lkmr;->e:Ljava/lang/Integer;

    .line 41
    .line 42
    :cond_3
    const/4 v4, 0x0

    .line 43
    if-eqz v3, :cond_4

    .line 44
    .line 45
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    invoke-static {v0, v3}, Lktq;->a(Lsei;I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    goto :goto_0

    .line 54
    :cond_4
    move-object v3, v4

    .line 55
    :goto_0
    iget-boolean v5, v1, Lkmr;->g:Z

    .line 56
    .line 57
    if-eqz v5, :cond_f

    .line 58
    .line 59
    if-eqz v3, :cond_f

    .line 60
    .line 61
    iget v7, v0, Lsei;->d:I

    .line 62
    .line 63
    iget-object v0, v1, Lkmr;->i:Lxwj;

    .line 64
    .line 65
    invoke-virtual {v1}, Lojv;->aj()Loki;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    const/4 v5, 0x0

    .line 70
    if-eqz v0, :cond_e

    .line 71
    .line 72
    move v6, v5

    .line 73
    new-instance v5, Lsdy;

    .line 74
    .line 75
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    if-eqz v2, :cond_5

    .line 80
    .line 81
    iget-object v8, v2, Lsea;->a:Lxwj;

    .line 82
    .line 83
    if-nez v8, :cond_6

    .line 84
    .line 85
    :cond_5
    iget-object v8, v1, Lkmr;->i:Lxwj;

    .line 86
    .line 87
    :cond_6
    iget-boolean v9, v1, Lkmr;->j:Z

    .line 88
    .line 89
    if-eqz v2, :cond_7

    .line 90
    .line 91
    iget-object v10, v2, Lsea;->b:Ljava/lang/Integer;

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_7
    move-object v10, v4

    .line 95
    :goto_1
    if-eqz v2, :cond_8

    .line 96
    .line 97
    iget v11, v2, Lsea;->h:I

    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_8
    move v11, v6

    .line 101
    :goto_2
    if-eqz v2, :cond_9

    .line 102
    .line 103
    iget-object v12, v2, Lsea;->c:Lojj;

    .line 104
    .line 105
    goto :goto_3

    .line 106
    :cond_9
    move-object v12, v4

    .line 107
    :goto_3
    if-eqz v2, :cond_a

    .line 108
    .line 109
    iget-object v4, v2, Lsea;->d:Ljava/lang/Integer;

    .line 110
    .line 111
    :cond_a
    move-object v13, v4

    .line 112
    if-eqz v2, :cond_b

    .line 113
    .line 114
    iget-object v4, v2, Lsea;->e:Lsed;

    .line 115
    .line 116
    if-nez v4, :cond_c

    .line 117
    .line 118
    :cond_b
    sget-object v4, Lsed;->a:Lsed;

    .line 119
    .line 120
    :cond_c
    move-object v14, v4

    .line 121
    if-eqz v2, :cond_d

    .line 122
    .line 123
    iget-boolean v2, v2, Lsea;->g:Z

    .line 124
    .line 125
    goto :goto_4

    .line 126
    :cond_d
    const/4 v2, 0x1

    .line 127
    :goto_4
    move v15, v2

    .line 128
    move v2, v6

    .line 129
    move v6, v3

    .line 130
    invoke-direct/range {v5 .. v15}, Lsdy;-><init>(IILxwj;ZLjava/lang/Integer;ILojj;Ljava/lang/Integer;Lsed;Z)V

    .line 131
    .line 132
    .line 133
    const/16 v3, -0x27cd

    .line 134
    .line 135
    invoke-static {v3, v5}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    invoke-virtual {v0, v3}, Loki;->O(Lojj;)V

    .line 140
    .line 141
    .line 142
    goto :goto_5

    .line 143
    :cond_e
    move v2, v5

    .line 144
    :goto_5
    iput-boolean v2, v1, Lkmr;->g:Z

    .line 145
    .line 146
    iput-boolean v2, v1, Lkmr;->j:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 147
    .line 148
    :cond_f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 149
    .line 150
    .line 151
    return-void

    .line 152
    :catchall_0
    move-exception v0

    .line 153
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 154
    .line 155
    .line 156
    throw v0
.end method
