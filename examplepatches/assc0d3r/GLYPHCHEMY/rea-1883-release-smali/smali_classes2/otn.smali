.class public final Lotn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lovi;
.implements Lomf;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lotn;

.field static final f:Lotv;


# instance fields
.field public c:Landroid/content/Context;

.field public d:Ljava/lang/String;

.field public final e:Ljava/util/Map;

.field public final g:Lotv;

.field private volatile h:Z

.field private i:Lovj;

.field private j:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/genai/PromptTemplateManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lotn;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lotv;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lotn;->f:Lotv;

    .line 15
    .line 16
    new-instance v0, Lotn;

    .line 17
    .line 18
    invoke-direct {v0}, Lotn;-><init>()V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lotn;->b:Lotn;

    .line 22
    .line 23
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lotn;->h:Z

    .line 6
    .line 7
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iput-object v0, p0, Lotn;->j:Lorm;

    .line 20
    .line 21
    const-string v0, ""

    .line 22
    .line 23
    iput-object v0, p0, Lotn;->d:Ljava/lang/String;

    .line 24
    .line 25
    new-instance v0, Lj$/util/concurrent/ConcurrentHashMap;

    .line 26
    .line 27
    invoke-direct {v0}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lotn;->e:Ljava/util/Map;

    .line 31
    .line 32
    sget-object v0, Lotn;->f:Lotv;

    .line 33
    .line 34
    iput-object v0, p0, Lotn;->g:Lotv;

    .line 35
    .line 36
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Lorm;
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Losl;->i:Lomh;

    .line 3
    .line 4
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Ljava/lang/String;

    .line 9
    .line 10
    iget-object v1, p0, Lotn;->c:Landroid/content/Context;

    .line 11
    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lotn;->d()V

    .line 15
    .line 16
    .line 17
    const-string v0, ""

    .line 18
    .line 19
    iput-object v0, p0, Lotn;->d:Ljava/lang/String;

    .line 20
    .line 21
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 30
    .line 31
    .line 32
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    monitor-exit p0

    .line 34
    return-object v0

    .line 35
    :cond_0
    :try_start_1
    iget-object v1, p0, Lotn;->j:Lorm;

    .line 36
    .line 37
    invoke-virtual {v1}, Lybk;->isDone()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-nez v1, :cond_1

    .line 42
    .line 43
    sget-object v0, Lotn;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    const-string v1, "com/google/android/libraries/inputmethod/genai/PromptTemplateManager"

    .line 52
    .line 53
    const-string v2, "reloadTemplates"

    .line 54
    .line 55
    const-string v3, "PromptTemplateManager.java"

    .line 56
    .line 57
    const/16 v4, 0xa6

    .line 58
    .line 59
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    check-cast v0, Lxhd;

    .line 64
    .line 65
    const-string v1, "Reload in progress, chaining follow-up."

    .line 66
    .line 67
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    iget-object v0, p0, Lotn;->j:Lorm;

    .line 71
    .line 72
    new-instance v1, Lkpu;

    .line 73
    .line 74
    const/16 v2, 0xc

    .line 75
    .line 76
    invoke-direct {v1, p0, v2}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 84
    .line 85
    invoke-virtual {v0, v1, v2}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 86
    .line 87
    .line 88
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 89
    monitor-exit p0

    .line 90
    goto :goto_0

    .line 91
    :cond_1
    :try_start_2
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    if-eqz v1, :cond_2

    .line 96
    .line 97
    invoke-virtual {p0}, Lotn;->d()V

    .line 98
    .line 99
    .line 100
    const-string v0, ""

    .line 101
    .line 102
    iput-object v0, p0, Lotn;->d:Ljava/lang/String;

    .line 103
    .line 104
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 113
    .line 114
    .line 115
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 116
    monitor-exit p0

    .line 117
    goto :goto_0

    .line 118
    :cond_2
    :try_start_3
    invoke-virtual {p0}, Lotn;->c()Lj$/util/Optional;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    invoke-virtual {v1}, Lj$/util/Optional;->isEmpty()Z

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    if-eqz v2, :cond_3

    .line 127
    .line 128
    invoke-virtual {p0}, Lotn;->d()V

    .line 129
    .line 130
    .line 131
    const-string v0, ""

    .line 132
    .line 133
    iput-object v0, p0, Lotn;->d:Ljava/lang/String;

    .line 134
    .line 135
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 144
    .line 145
    .line 146
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 147
    monitor-exit p0

    .line 148
    goto :goto_0

    .line 149
    :cond_3
    :try_start_4
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    sget-object v2, Louq;->b:Louq;

    .line 154
    .line 155
    sget-object v3, Loto;->a:Loto;

    .line 156
    .line 157
    const-class v3, Loto;

    .line 158
    .line 159
    invoke-static {v3}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 160
    .line 161
    .line 162
    move-result-object v3

    .line 163
    invoke-interface {v1, v2, v0, v3}, Lovj;->c(Louq;Ljava/lang/String;Laayo;)Lycb;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 168
    .line 169
    .line 170
    move-result-object v1

    .line 171
    new-instance v2, Lnvh;

    .line 172
    .line 173
    const/4 v3, 0x6

    .line 174
    const/4 v4, 0x0

    .line 175
    invoke-direct {v2, p0, v0, v3, v4}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 176
    .line 177
    .line 178
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 183
    .line 184
    invoke-virtual {v1, v2, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    new-instance v1, Locl;

    .line 189
    .line 190
    const/16 v2, 0x8

    .line 191
    .line 192
    invoke-direct {v1, p0, v2}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 193
    .line 194
    .line 195
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 196
    .line 197
    .line 198
    move-result-object v2

    .line 199
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 200
    .line 201
    const-class v3, Ljava/lang/Throwable;

    .line 202
    .line 203
    invoke-virtual {v0, v3, v1, v2}, Lorm;->c(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    iput-object v0, p0, Lotn;->j:Lorm;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 208
    .line 209
    monitor-exit p0

    .line 210
    :goto_0
    return-object v0

    .line 211
    :goto_1
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 212
    throw v0

    .line 213
    :catchall_0
    move-exception v0

    .line 214
    goto :goto_1
.end method

.method public final b(Loti;)Lotm;
    .locals 1

    .line 1
    sget-object v0, Lovu;->a:Lovu;

    .line 2
    .line 3
    invoke-virtual {p1}, Loti;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 11
    .line 12
    const-string p1, "Not supported yet."

    .line 13
    .line 14
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    throw p0

    .line 18
    :pswitch_0
    sget-object v0, Losc;->i:Lotm;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_1
    sget-object v0, Losc;->h:Lotm;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_2
    sget-object v0, Losc;->g:Lotm;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_3
    sget-object v0, Losc;->f:Lotm;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_4
    sget-object v0, Losc;->e:Lotm;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_5
    sget-object v0, Losc;->d:Lotm;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_6
    sget-object v0, Losc;->c:Lotm;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_7
    sget-object v0, Losc;->b:Lotm;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_8
    sget-object v0, Losc;->a:Lotm;

    .line 43
    .line 44
    :goto_0
    iget-object p0, p0, Lotn;->e:Ljava/util/Map;

    .line 45
    .line 46
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lotm;

    .line 51
    .line 52
    if-eqz p0, :cond_0

    .line 53
    .line 54
    move-object v0, p0

    .line 55
    :cond_0
    return-object v0

    .line 56
    nop

    .line 57
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final c()Lj$/util/Optional;
    .locals 2

    .line 1
    sget-object v0, Loum;->X:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v0, p0, Lotn;->i:Lovj;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    iget-object v0, p0, Lotn;->c:Landroid/content/Context;

    .line 30
    .line 31
    if-nez v0, :cond_2

    .line 32
    .line 33
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_2
    const-class v1, Lovk;

    .line 39
    .line 40
    invoke-static {v0, v1}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lovk;

    .line 45
    .line 46
    invoke-interface {v0}, Lovk;->aU()Lj$/util/Optional;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 51
    .line 52
    .line 53
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    iput-object v1, p0, Lotn;->i:Lovj;

    .line 58
    .line 59
    move-object p0, v0

    .line 60
    :goto_0
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Lotn;->e:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/Map;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e(Landroid/content/Context;)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lotn;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    :try_start_0
    iget-boolean v0, p0, Lotn;->h:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lotn;->c:Landroid/content/Context;

    .line 17
    .line 18
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 23
    .line 24
    new-instance v0, Lnme;

    .line 25
    .line 26
    const/16 v1, 0x11

    .line 27
    .line 28
    invoke-direct {v0, p0, v1}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 32
    .line 33
    .line 34
    const/4 p1, 0x1

    .line 35
    iput-boolean p1, p0, Lotn;->h:Z

    .line 36
    .line 37
    monitor-exit p0

    .line 38
    :cond_1
    :goto_0
    return-void

    .line 39
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    throw p1

    .line 41
    :catchall_0
    move-exception p1

    .line 42
    goto :goto_1
.end method

.method public final f()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lotn;->a()Lorm;

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final flagUpdated(Lomh;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lotn;->a()Lorm;

    .line 2
    .line 3
    .line 4
    return-void
.end method
