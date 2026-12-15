.class public final Lqtv;
.super Lnqz;
.source "PG"

# interfaces
.implements Lqpl;


# static fields
.field private static volatile c:Lqtv;


# instance fields
.field private volatile p:Z

.field private final q:Lpmi;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Lnqz;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    iput-boolean p1, p0, Lqtv;->p:Z

    .line 6
    .line 7
    new-instance p1, Lqtu;

    .line 8
    .line 9
    invoke-direct {p1, p0}, Lqtu;-><init>(Lqtv;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lqtv;->q:Lpmi;

    .line 13
    .line 14
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const-class v1, Lqts;

    .line 19
    .line 20
    sget-object v2, Lnqi;->b:Lnqi;

    .line 21
    .line 22
    invoke-virtual {v0, p0, v1, v2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 23
    .line 24
    .line 25
    invoke-virtual {p1, v2}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public static D(Landroid/content/Context;)Lqtv;
    .locals 2

    .line 1
    sget-object v0, Lqtv;->c:Lqtv;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lqtv;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lqtv;->c:Lqtv;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lqtv;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Lqtv;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Lnqt;->m()V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lqtv;->c:Lqtv;

    .line 25
    .line 26
    :cond_0
    monitor-exit v1

    .line 27
    goto :goto_1

    .line 28
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    throw p0

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    :goto_1
    return-object v0
.end method

.method private static F(Lqtn;Lskw;[Ljava/lang/String;)[Ljava/lang/Object;
    .locals 5

    .line 1
    array-length v0, p2

    .line 2
    new-array v1, v0, [Ljava/lang/Object;

    .line 3
    .line 4
    const/4 v2, 0x0

    .line 5
    :goto_0
    if-ge v2, v0, :cond_1

    .line 6
    .line 7
    aget-object v3, p2, v2

    .line 8
    .line 9
    invoke-virtual {v3}, Ljava/lang/String;->hashCode()I

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    sparse-switch v4, :sswitch_data_0

    .line 14
    .line 15
    .line 16
    goto :goto_1

    .line 17
    :sswitch_0
    const-string v4, "word"

    .line 18
    .line 19
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    iget-object v3, p0, Lqtn;->b:Ljava/lang/String;

    .line 26
    .line 27
    aput-object v3, v1, v2

    .line 28
    .line 29
    goto :goto_2

    .line 30
    :sswitch_1
    const-string v4, "frequency"

    .line 31
    .line 32
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-eqz v3, :cond_0

    .line 37
    .line 38
    const/16 v3, 0xff

    .line 39
    .line 40
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    aput-object v3, v1, v2

    .line 45
    .line 46
    goto :goto_2

    .line 47
    :sswitch_2
    const-string v4, "shortcut"

    .line 48
    .line 49
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    if-eqz v3, :cond_0

    .line 54
    .line 55
    iget-object v3, p0, Lqtn;->c:Ljava/lang/String;

    .line 56
    .line 57
    aput-object v3, v1, v2

    .line 58
    .line 59
    goto :goto_2

    .line 60
    :sswitch_3
    const-string v4, "pos_tag"

    .line 61
    .line 62
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    if-eqz v3, :cond_0

    .line 67
    .line 68
    iget-object v3, p0, Lqtn;->e:Ljava/lang/String;

    .line 69
    .line 70
    aput-object v3, v1, v2

    .line 71
    .line 72
    goto :goto_2

    .line 73
    :sswitch_4
    const-string v4, "locale"

    .line 74
    .line 75
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    if-eqz v3, :cond_0

    .line 80
    .line 81
    invoke-virtual {p1}, Lskw;->t()Ljava/util/Locale;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    invoke-virtual {v3}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v3

    .line 89
    aput-object v3, v1, v2

    .line 90
    .line 91
    goto :goto_2

    .line 92
    :cond_0
    :goto_1
    const/4 v3, 0x0

    .line 93
    aput-object v3, v1, v2

    .line 94
    .line 95
    :goto_2
    add-int/lit8 v2, v2, 0x1

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_1
    return-object v1

    .line 99
    :sswitch_data_0
    .sparse-switch
        -0x4169f1a6 -> :sswitch_4
        -0x175aa8d1 -> :sswitch_3
        -0x146a23ba -> :sswitch_2
        -0x42c7aa4 -> :sswitch_1
        0x37c70a -> :sswitch_0
    .end sparse-switch
.end method


# virtual methods
.method public final C()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lqtv;->p:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lnqz;->b:Z

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public final declared-synchronized E()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lnqt;->n()V

    .line 3
    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lqtv;->p:Z

    .line 7
    .line 8
    invoke-virtual {p0}, Lnqz;->B()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    monitor-exit p0

    .line 12
    return-void

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw v0

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    goto :goto_0
.end method

.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p0, "PersonalDictionaryDatabaseManager.onClear"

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

.method public final bridge synthetic ej(Lqph;)V
    .locals 1

    .line 1
    const-string v0, "PersonalDictionaryDatabaseManager.onReceive"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    check-cast p1, Lqts;

    .line 7
    .line 8
    invoke-virtual {p0}, Lqtv;->E()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method protected final declared-synchronized h(II)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-super {p0, p1, p2}, Lnqz;->h(II)V

    .line 3
    .line 4
    .line 5
    const/4 p2, 0x2

    .line 6
    if-ne p1, p2, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lnqt;->v()Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    iput-boolean p1, p0, Lqtv;->p:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    :cond_0
    monitor-exit p0

    .line 18
    return-void

    .line 19
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    throw p1

    .line 21
    :catchall_0
    move-exception p1

    .line 22
    goto :goto_0
.end method

.method public final l(Landroid/content/Context;Ljava/util/List;Lnpo;)Lnqs;
    .locals 12

    .line 1
    invoke-super {p0, p1, p2, p3}, Lnqz;->l(Landroid/content/Context;Ljava/util/List;Lnpo;)Lnqs;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget p3, p0, Lnqs;->a:I

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-ne p3, v0, :cond_6

    .line 9
    .line 10
    sget-object p3, Lnqz;->a:[Ljava/lang/String;

    .line 11
    .line 12
    const-string v1, "pos_tag"

    .line 13
    .line 14
    filled-new-array {v1}, [Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const-class v2, Ljava/lang/String;

    .line 19
    .line 20
    invoke-static {p3, v1, v2}, Lxku;->v([Ljava/lang/Object;[Ljava/lang/Object;Ljava/lang/Class;)[Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p3

    .line 24
    check-cast p3, [Ljava/lang/String;

    .line 25
    .line 26
    sget v1, Lqtt;->c:I

    .line 27
    .line 28
    new-instance v1, Lqtw;

    .line 29
    .line 30
    invoke-direct {v1, p1}, Lqtw;-><init>(Landroid/content/Context;)V

    .line 31
    .line 32
    .line 33
    :try_start_0
    invoke-virtual {v1}, Lqtt;->c()Lqtr;

    .line 34
    .line 35
    .line 36
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 37
    :try_start_1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    :goto_0
    invoke-virtual {p1}, Lqtk;->moveToNext()Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-eqz v3, :cond_5

    .line 46
    .line 47
    invoke-virtual {p1}, Lqtk;->b()Lqtn;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 56
    .line 57
    .line 58
    move-result v5

    .line 59
    if-eqz v5, :cond_4

    .line 60
    .line 61
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    check-cast v5, Lnqq;

    .line 66
    .line 67
    sget-object v6, Lskw;->d:Lskw;

    .line 68
    .line 69
    iget-object v7, v3, Lqtn;->d:Lskw;

    .line 70
    .line 71
    invoke-virtual {v6, v7}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v8

    .line 75
    if-eqz v8, :cond_0

    .line 76
    .line 77
    invoke-static {v3, v6, p3}, Lqtv;->F(Lqtn;Lskw;[Ljava/lang/String;)[Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v6

    .line 81
    invoke-interface {v5, v6}, Lnqq;->d([Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    goto :goto_3

    .line 85
    :cond_0
    const/4 v6, 0x0

    .line 86
    invoke-virtual {v2, v6}, Lwyx;->E(I)Lxfp;

    .line 87
    .line 88
    .line 89
    move-result-object v6

    .line 90
    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v8

    .line 94
    if-eqz v8, :cond_3

    .line 95
    .line 96
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    check-cast v8, Lpho;

    .line 101
    .line 102
    invoke-interface {v8}, Lpho;->i()Lskw;

    .line 103
    .line 104
    .line 105
    move-result-object v9

    .line 106
    if-eq v7, v9, :cond_1

    .line 107
    .line 108
    iget-object v10, v7, Lskw;->g:Ljava/lang/String;

    .line 109
    .line 110
    iget-object v11, v9, Lskw;->g:Ljava/lang/String;

    .line 111
    .line 112
    invoke-static {v10, v11}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v10

    .line 116
    if-eqz v10, :cond_2

    .line 117
    .line 118
    iget-object v10, v7, Lskw;->j:Ljava/lang/String;

    .line 119
    .line 120
    iget-object v9, v9, Lskw;->j:Ljava/lang/String;

    .line 121
    .line 122
    invoke-static {v10, v9}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result v9

    .line 126
    if-eqz v9, :cond_2

    .line 127
    .line 128
    :cond_1
    invoke-interface {v8}, Lpho;->h()Lskw;

    .line 129
    .line 130
    .line 131
    move-result-object v8

    .line 132
    invoke-static {v3, v8, p3}, Lqtv;->F(Lqtn;Lskw;[Ljava/lang/String;)[Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v8

    .line 136
    invoke-interface {v5, v8}, Lnqq;->d([Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    :cond_2
    goto :goto_2

    .line 140
    :cond_3
    :goto_3
    goto :goto_1

    .line 141
    :cond_4
    goto :goto_0

    .line 142
    :cond_5
    invoke-virtual {p1}, Lqtk;->getCount()I

    .line 143
    .line 144
    .line 145
    move-result p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 146
    :try_start_2
    invoke-virtual {p1}, Lqtk;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 147
    .line 148
    .line 149
    invoke-virtual {v1}, Lqtt;->close()V

    .line 150
    .line 151
    .line 152
    iget p0, p0, Lnqs;->b:I

    .line 153
    .line 154
    add-int/2addr p0, p2

    .line 155
    new-instance p1, Lnqs;

    .line 156
    .line 157
    invoke-direct {p1, v0, p0}, Lnqs;-><init>(II)V

    .line 158
    .line 159
    .line 160
    move-object p0, p1

    .line 161
    goto :goto_6

    .line 162
    :catchall_0
    move-exception p0

    .line 163
    :try_start_3
    invoke-virtual {p1}, Lqtk;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 164
    .line 165
    .line 166
    goto :goto_4

    .line 167
    :catchall_1
    move-exception p1

    .line 168
    :try_start_4
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 169
    .line 170
    .line 171
    :goto_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 172
    :catchall_2
    move-exception p0

    .line 173
    :try_start_5
    invoke-virtual {v1}, Lqtt;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 174
    .line 175
    .line 176
    goto :goto_5

    .line 177
    :catchall_3
    move-exception p1

    .line 178
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 179
    .line 180
    .line 181
    :goto_5
    throw p0

    .line 182
    :cond_6
    :goto_6
    return-object p0
.end method
