.class public final Ljaq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnvt;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqnd;

.field public final c:Lycf;

.field public final d:Lycf;

.field public final e:Landroid/content/Context;

.field public final f:Lqhw;

.field public final g:Ljaf;

.field private final h:Lntb;

.field private final i:Lqnv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenServerSearchEngineImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljaq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lntb;)V
    .locals 5

    .line 1
    const/16 v0, 0x13

    .line 2
    .line 3
    invoke-static {p1, v0}, Lqnd;->a(Landroid/content/Context;I)Lqnd;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lqnv;

    .line 8
    .line 9
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 14
    .line 15
    invoke-direct {v1, p1, v2}, Lqnv;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 16
    .line 17
    .line 18
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iget-object v2, v2, Lnqa;->c:Lycf;

    .line 23
    .line 24
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    iget-object v3, v3, Lnqa;->b:Lycf;

    .line 29
    .line 30
    new-instance v4, Ljaf;

    .line 31
    .line 32
    invoke-direct {v4, p1, p3}, Ljaf;-><init>(Landroid/content/Context;Lntb;)V

    .line 33
    .line 34
    .line 35
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 36
    .line 37
    .line 38
    iput-object p1, p0, Ljaq;->e:Landroid/content/Context;

    .line 39
    .line 40
    iput-object p2, p0, Ljaq;->f:Lqhw;

    .line 41
    .line 42
    iput-object p3, p0, Ljaq;->h:Lntb;

    .line 43
    .line 44
    iput-object v0, p0, Ljaq;->b:Lqnd;

    .line 45
    .line 46
    iput-object v1, p0, Ljaq;->i:Lqnv;

    .line 47
    .line 48
    iput-object v2, p0, Ljaq;->c:Lycf;

    .line 49
    .line 50
    iput-object v3, p0, Ljaq;->d:Lycf;

    .line 51
    .line 52
    iput-object v4, p0, Ljaq;->g:Ljaf;

    .line 53
    .line 54
    return-void
.end method


# virtual methods
.method public final a()Lorm;
    .locals 6

    .line 1
    iget-object v0, p0, Ljaq;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-class v1, Ljeo;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljeo;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-interface {v0}, Ljeo;->h()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    sget-object p0, Ljaq;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const/16 v0, 0x6e

    .line 32
    .line 33
    const-string v1, "EmojiKitchenServerSearchEngineImpl.java"

    .line 34
    .line 35
    const-string v2, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenServerSearchEngineImpl"

    .line 36
    .line 37
    const-string v3, "isReady"

    .line 38
    .line 39
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lxhd;

    .line 44
    .line 45
    const-string v0, "The server blocklist is not ready yet"

    .line 46
    .line 47
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 51
    .line 52
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    goto :goto_1

    .line 57
    :cond_0
    iget-object v0, p0, Ljaq;->h:Lntb;

    .line 58
    .line 59
    invoke-interface {v0}, Lntb;->i()Lorm;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sget-object v1, Ljas;->u:Lomh;

    .line 64
    .line 65
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    check-cast v1, Ljava/lang/Boolean;

    .line 70
    .line 71
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_1

    .line 76
    .line 77
    iget-object v1, p0, Ljaq;->g:Ljaf;

    .line 78
    .line 79
    invoke-virtual {v1}, Ljaf;->a()Lorm;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    goto :goto_0

    .line 84
    :cond_1
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 85
    .line 86
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    :goto_0
    const/4 v2, 0x2

    .line 91
    new-array v2, v2, [Lycb;

    .line 92
    .line 93
    const/4 v3, 0x0

    .line 94
    aput-object v0, v2, v3

    .line 95
    .line 96
    const/4 v3, 0x1

    .line 97
    aput-object v1, v2, v3

    .line 98
    .line 99
    invoke-static {v2}, Lorm;->L([Lycb;)Llut;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    new-instance v3, Lffi;

    .line 104
    .line 105
    const/16 v4, 0x12

    .line 106
    .line 107
    const/4 v5, 0x0

    .line 108
    invoke-direct {v3, v0, v1, v4, v5}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 109
    .line 110
    .line 111
    iget-object p0, p0, Ljaq;->d:Lycf;

    .line 112
    .line 113
    invoke-virtual {v2, v3, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    :goto_1
    return-object p0
.end method

.method public final b(Ljava/lang/String;Lnvp;)Lorm;
    .locals 8

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v3

    .line 5
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lxed;->a:Lwyx;

    .line 12
    .line 13
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0

    .line 18
    :cond_0
    iget-object p1, p2, Lnvp;->d:Lnvs;

    .line 19
    .line 20
    iget-object v0, p0, Ljaq;->e:Landroid/content/Context;

    .line 21
    .line 22
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-static {p1}, Ljaj;->c(Lnvs;)Ljqu;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    invoke-static {v0, v2, v3, v5}, Ljwl;->h(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Ljqu;)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    const/4 v0, 0x1

    .line 35
    if-eqz p1, :cond_1

    .line 36
    .line 37
    iget-object p0, p0, Ljaq;->f:Lqhw;

    .line 38
    .line 39
    sget-object p1, Lgyq;->p:Lgyq;

    .line 40
    .line 41
    new-array p2, v0, [Ljava/lang/Object;

    .line 42
    .line 43
    sget-object v0, Lgyg;->a:Lgyg;

    .line 44
    .line 45
    const/4 v1, 0x0

    .line 46
    aput-object v0, p2, v1

    .line 47
    .line 48
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    sget-object p0, Lxed;->a:Lwyx;

    .line 52
    .line 53
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    return-object p0

    .line 58
    :cond_1
    invoke-virtual {v2}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    sget-object v1, Lywv;->a:Lywv;

    .line 63
    .line 64
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    sget-object v4, Lywu;->a:Lywu;

    .line 69
    .line 70
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    invoke-virtual {v4}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v6, Lywu;

    .line 80
    .line 81
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    iget v7, v6, Lywu;->b:I

    .line 85
    .line 86
    or-int/2addr v7, v0

    .line 87
    iput v7, v6, Lywu;->b:I

    .line 88
    .line 89
    iput-object v3, v6, Lywu;->c:Ljava/lang/String;

    .line 90
    .line 91
    invoke-virtual {v4}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 95
    .line 96
    check-cast v6, Lywu;

    .line 97
    .line 98
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    iget v7, v6, Lywu;->b:I

    .line 102
    .line 103
    or-int/lit8 v7, v7, 0x2

    .line 104
    .line 105
    iput v7, v6, Lywu;->b:I

    .line 106
    .line 107
    iput-object p1, v6, Lywu;->d:Ljava/lang/String;

    .line 108
    .line 109
    invoke-virtual {v1}, Laawz;->O()V

    .line 110
    .line 111
    .line 112
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 113
    .line 114
    check-cast p1, Lywv;

    .line 115
    .line 116
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    check-cast v4, Lywu;

    .line 121
    .line 122
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    iput-object v4, p1, Lywv;->c:Lywu;

    .line 126
    .line 127
    iget v4, p1, Lywv;->b:I

    .line 128
    .line 129
    or-int/2addr v4, v0

    .line 130
    iput v4, p1, Lywv;->b:I

    .line 131
    .line 132
    sget-object p1, Lyws;->b:Lyws;

    .line 133
    .line 134
    invoke-virtual {v1, p1}, Laawz;->bB(Lyws;)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    check-cast p1, Lywv;

    .line 142
    .line 143
    sget-object v0, Lgmg;->a:Lomh;

    .line 144
    .line 145
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Ljava/lang/Boolean;

    .line 150
    .line 151
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    if-eqz v0, :cond_2

    .line 156
    .line 157
    iget-object v0, p0, Ljaq;->i:Lqnv;

    .line 158
    .line 159
    invoke-virtual {v0}, Lqnv;->a()Lorm;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    goto :goto_0

    .line 164
    :cond_2
    sget-object v0, Lxei;->b:Lwze;

    .line 165
    .line 166
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    :goto_0
    new-instance v1, Lizo;

    .line 171
    .line 172
    const/4 v4, 0x3

    .line 173
    invoke-direct {v1, p0, p1, v4}, Lizo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 174
    .line 175
    .line 176
    iget-object p1, p0, Ljaq;->d:Lycf;

    .line 177
    .line 178
    invoke-virtual {v0, v1, p1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 179
    .line 180
    .line 181
    move-result-object v7

    .line 182
    new-instance v0, Lhzd;

    .line 183
    .line 184
    const/16 v6, 0x9

    .line 185
    .line 186
    move-object v1, p0

    .line 187
    move-object v4, p2

    .line 188
    invoke-direct/range {v0 .. v6}, Lhzd;-><init>(Ljaq;Ljava/util/Locale;Ljava/lang/String;Lnvp;Ljqu;I)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v7, v0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljaq;->g:Ljaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljaf;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    iget-object p0, p0, Ljaq;->g:Ljaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljaf;->d()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
