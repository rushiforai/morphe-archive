.class public Liuh;
.super Lojv;
.source "PG"

# interfaces
.implements Liue;


# instance fields
.field public a:Lium;

.field private b:Lphq;

.field private final c:Lpmi;

.field private final d:Lmtp;

.field private final e:Lqhw;


# direct methods
.method public constructor <init>(Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Liuf;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Liuf;-><init>(Liuh;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Liuh;->c:Lpmi;

    .line 10
    .line 11
    new-instance v0, Liug;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Liug;-><init>(Liuh;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Liuh;->d:Lmtp;

    .line 17
    .line 18
    iput-object p1, p0, Liuh;->e:Lqhw;

    .line 19
    .line 20
    return-void
.end method

.method private final u()V
    .locals 1

    .line 1
    iget-object v0, p0, Liuh;->a:Lium;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lqxi;->l()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Liuh;->a:Lium;

    .line 10
    .line 11
    :cond_0
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Liuh;->c:Lpmi;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpmi;->g()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Liuh;->d:Lmtp;

    .line 7
    .line 8
    invoke-virtual {v0}, Lmtp;->g()V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Liuh;->u()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Liuh;->a:Lium;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lqxi;->t:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const-string v1, "should_show_ja_setup_flow_again"

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    invoke-virtual {v0, v1, v2}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 21
    .line 22
    .line 23
    :cond_0
    invoke-direct {p0}, Liuh;->u()V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final if()V
    .locals 2

    .line 1
    iget-object v0, p0, Liuh;->c:Lpmi;

    .line 2
    .line 3
    sget-object v1, Lnqi;->b:Lnqi;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Liuh;->d:Lmtp;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lmtp;->c(Ljava/util/concurrent/Executor;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {v0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iput-object v0, p0, Liuh;->b:Lphq;

    .line 22
    .line 23
    return-void
.end method

.method final t()V
    .locals 8

    .line 1
    invoke-static {}, Lpmj;->d()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Lodi;->R(Landroid/view/inputmethod/EditorInfo;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_4

    .line 16
    .line 17
    invoke-static {}, Lmtq;->y()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_4

    .line 22
    .line 23
    iget-object v0, p0, Liuh;->b:Lphq;

    .line 24
    .line 25
    check-cast v0, Lpiq;

    .line 26
    .line 27
    iget-boolean v0, v0, Lpiq;->y:Z

    .line 28
    .line 29
    if-eqz v0, :cond_4

    .line 30
    .line 31
    invoke-static {}, Laakf;->l()Lpho;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    if-eqz v0, :cond_4

    .line 36
    .line 37
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    iget-object v1, v1, Lskw;->n:Ljava/lang/String;

    .line 42
    .line 43
    const-string v2, "ja-JP"

    .line 44
    .line 45
    invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_4

    .line 50
    .line 51
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    invoke-static {v1, v0}, Lpjh;->b(Landroid/content/Context;Lpho;)I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    const/4 v2, 0x1

    .line 60
    if-eq v0, v2, :cond_0

    .line 61
    .line 62
    if-nez v0, :cond_4

    .line 63
    .line 64
    :cond_0
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    const v1, 0x7f1409a9

    .line 69
    .line 70
    .line 71
    invoke-virtual {v0, v1}, Lqzm;->ak(I)Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    const-string v3, "japanese_first_time_user"

    .line 76
    .line 77
    if-nez v1, :cond_1

    .line 78
    .line 79
    invoke-virtual {v0, v3}, Lqzm;->al(Ljava/lang/String;)Z

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    if-nez v1, :cond_1

    .line 84
    .line 85
    invoke-virtual {v0, v3, v2}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 86
    .line 87
    .line 88
    :cond_1
    const/4 v1, 0x0

    .line 89
    invoke-virtual {v0, v3, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    if-nez v3, :cond_2

    .line 94
    .line 95
    const-string v3, "should_show_ja_setup_flow_again"

    .line 96
    .line 97
    invoke-virtual {v0, v3, v1, v1}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    if-eqz v0, :cond_4

    .line 102
    .line 103
    :cond_2
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-virtual {v0}, Loki;->k()Landroid/view/View;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    if-eqz v0, :cond_4

    .line 112
    .line 113
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    invoke-virtual {v3}, Loki;->f()I

    .line 118
    .line 119
    .line 120
    move-result v3

    .line 121
    invoke-static {v3}, Lpvr;->u(I)Z

    .line 122
    .line 123
    .line 124
    move-result v3

    .line 125
    if-eqz v3, :cond_3

    .line 126
    .line 127
    const v3, 0x7f0b05e0

    .line 128
    .line 129
    .line 130
    invoke-virtual {v0, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    :cond_3
    invoke-direct {p0}, Liuh;->u()V

    .line 135
    .line 136
    .line 137
    new-instance v3, Lium;

    .line 138
    .line 139
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    iget-object v5, p0, Liuh;->e:Lqhw;

    .line 144
    .line 145
    invoke-direct {v3, v4, v5}, Lium;-><init>(Loki;Lqhw;)V

    .line 146
    .line 147
    .line 148
    iput-object v3, p0, Liuh;->a:Lium;

    .line 149
    .line 150
    invoke-virtual {v3, v0}, Lqxi;->k(Landroid/view/View;)V

    .line 151
    .line 152
    .line 153
    iget-object v3, p0, Liuh;->a:Lium;

    .line 154
    .line 155
    invoke-virtual {v3, v0}, Lqxi;->f(Landroid/view/View;)V

    .line 156
    .line 157
    .line 158
    new-instance v0, Landroid/os/Handler;

    .line 159
    .line 160
    invoke-direct {v0}, Landroid/os/Handler;-><init>()V

    .line 161
    .line 162
    .line 163
    new-instance v3, Lilk;

    .line 164
    .line 165
    const/16 v4, 0x13

    .line 166
    .line 167
    invoke-direct {v3, p0, v4}, Lilk;-><init>(Ljava/lang/Object;I)V

    .line 168
    .line 169
    .line 170
    const-wide/16 v6, 0x7d0

    .line 171
    .line 172
    invoke-virtual {v0, v3, v6, v7}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 173
    .line 174
    .line 175
    sget-object p0, Liun;->a:Liun;

    .line 176
    .line 177
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    new-array v2, v2, [Ljava/lang/Object;

    .line 182
    .line 183
    aput-object v0, v2, v1

    .line 184
    .line 185
    invoke-interface {v5, p0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    :cond_4
    return-void
.end method
