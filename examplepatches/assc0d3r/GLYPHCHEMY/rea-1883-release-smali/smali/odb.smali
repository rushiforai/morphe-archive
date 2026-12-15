.class public final Lodb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkk;


# static fields
.field public static final a:Lxhg;

.field private static final m:Lskw;


# instance fields
.field public final b:Lphq;

.field public c:Lqpd;

.field public d:Lomf;

.field public final e:Lqhw;

.field public f:Lycb;

.field public g:Lpix;

.field public h:Locz;

.field public i:Landroid/view/inputmethod/EditorInfo;

.field public j:Ljava/lang/String;

.field public k:Lj$/time/Instant;

.field public l:Z

.field private final n:Landroid/content/Context;

.field private o:Lpmi;

.field private p:Lomf;

.field private q:Lnxz;

.field private final r:Lwsj;

.field private final s:Lobw;

.field private final t:Lrfe;

.field private u:Lplm;

.field private v:Locn;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lodb;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "zz"

    .line 10
    .line 11
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lodb;->m:Lskw;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 5

    .line 1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    sget-object v1, Lrfk;->a:Lrfk;

    .line 13
    .line 14
    new-instance v2, Lrfe;

    .line 15
    .line 16
    sget-object v3, Lwpr;->a:Lwpr;

    .line 17
    .line 18
    const/4 v4, 0x3

    .line 19
    invoke-direct {v2, v3, v1, v4}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 20
    .line 21
    .line 22
    const-string v1, ""

    .line 23
    .line 24
    invoke-virtual {v2, v1}, Lrfh;->i(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iput-object v2, p0, Lodb;->t:Lrfe;

    .line 28
    .line 29
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    iput-object v1, p0, Lodb;->n:Landroid/content/Context;

    .line 34
    .line 35
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    iput-object p1, p0, Lodb;->e:Lqhw;

    .line 40
    .line 41
    iput-object v0, p0, Lodb;->b:Lphq;

    .line 42
    .line 43
    new-instance p1, Lkrq;

    .line 44
    .line 45
    invoke-direct {p1, v1, v4}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-static {p1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iput-object p1, p0, Lodb;->r:Lwsj;

    .line 53
    .line 54
    sget-object p1, Lobw;->b:Lobw;

    .line 55
    .line 56
    iput-object p1, p0, Lodb;->s:Lobw;

    .line 57
    .line 58
    return-void
.end method

.method static bridge synthetic k(Lodb;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lodb;->l:Z

    .line 3
    .line 4
    return-void
.end method

.method static bridge synthetic l(Lodb;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lodb;->f:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method private final m()V
    .locals 3

    .line 1
    iget-object v0, p0, Lodb;->q:Lnxz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-class v1, Lnya;

    .line 6
    .line 7
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lodb;->q:Lnxz;

    .line 16
    .line 17
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/inputmethod/EditorInfo;)Lxaf;
    .locals 9

    .line 1
    iget-object p0, p0, Lodb;->r:Lwsj;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/LocaleManager;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lxej;->a:Lxej;

    .line 14
    .line 15
    goto :goto_2

    .line 16
    :cond_0
    new-instance v1, Lxad;

    .line 17
    .line 18
    invoke-direct {v1}, Lxad;-><init>()V

    .line 19
    .line 20
    .line 21
    iget-object p1, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 22
    .line 23
    :try_start_0
    invoke-static {p0, p1}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/LocaleManager;Ljava/lang/String;)Landroid/os/LocaleList;

    .line 24
    .line 25
    .line 26
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception v0

    .line 29
    move-object v8, v0

    .line 30
    sget-object p0, Lodb;->a:Lxhg;

    .line 31
    .line 32
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    const/16 v6, 0x2a7

    .line 37
    .line 38
    const-string v7, "DynamicLanguageSetterModule.java"

    .line 39
    .line 40
    const-string v3, "Failed to get the application locales"

    .line 41
    .line 42
    const-string v4, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule"

    .line 43
    .line 44
    const-string v5, "getApplicationLocales"

    .line 45
    .line 46
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 47
    .line 48
    .line 49
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/os/LocaleList;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    :goto_0
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;)I

    .line 54
    .line 55
    .line 56
    move-result p1

    .line 57
    const/4 v0, 0x0

    .line 58
    :goto_1
    if-ge v0, p1, :cond_2

    .line 59
    .line 60
    invoke-static {p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    sget-object v3, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 65
    .line 66
    invoke-virtual {v2, v3}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    if-nez v3, :cond_1

    .line 71
    .line 72
    invoke-static {v2}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-virtual {v1, v2}, Lxad;->h(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    :cond_1
    add-int/lit8 v0, v0, 0x1

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_2
    invoke-virtual {v1}, Lxad;->g()Lxaf;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    :goto_2
    return-object p0
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lodb;->f:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lodb;->f:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    sget-object v0, Loco;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    iget-object v1, p0, Lodb;->t:Lrfe;

    .line 10
    .line 11
    invoke-virtual {v1, v0}, Lrfh;->i(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1}, Lrfh;->h()Lrfg;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iget-boolean v0, v0, Lrfg;->d:Z

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object p0, p0, Lodb;->v:Locn;

    .line 23
    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    new-instance v0, Lluw;

    .line 27
    .line 28
    const/16 v1, 0x12

    .line 29
    .line 30
    invoke-direct {v0, v1}, Lluw;-><init>(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, v0}, Locn;->b(Lwqz;)Lycb;

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final d(Lxaf;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lpix;)V
    .locals 8

    .line 1
    iget-object v3, p0, Lodb;->v:Locn;

    .line 2
    .line 3
    if-eqz v3, :cond_5

    .line 4
    .line 5
    iget-object v0, p0, Lodb;->i:Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    if-ne v0, p2, :cond_5

    .line 8
    .line 9
    invoke-static {p2}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {p2}, Lodi;->F(Landroid/view/inputmethod/EditorInfo;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    new-instance v0, Lxad;

    .line 22
    .line 23
    invoke-direct {v0}, Lxad;-><init>()V

    .line 24
    .line 25
    .line 26
    sget-object v1, Lodb;->m:Lskw;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, p1}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move-object v0, p1

    .line 40
    :goto_0
    const/4 v1, 0x0

    .line 41
    iput-object v1, p0, Lodb;->g:Lpix;

    .line 42
    .line 43
    iput-object v1, p0, Lodb;->h:Locz;

    .line 44
    .line 45
    if-nez p4, :cond_1

    .line 46
    .line 47
    iget-object v2, p0, Lodb;->t:Lrfe;

    .line 48
    .line 49
    iget-object v4, p2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 50
    .line 51
    invoke-virtual {v2, v4}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    if-nez v2, :cond_1

    .line 56
    .line 57
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eqz v2, :cond_1

    .line 62
    .line 63
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    if-eqz v2, :cond_1

    .line 68
    .line 69
    iget-object p0, p0, Lodb;->b:Lphq;

    .line 70
    .line 71
    invoke-interface {p0}, Lphq;->j()V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :cond_1
    if-nez p4, :cond_2

    .line 76
    .line 77
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    if-nez v2, :cond_2

    .line 82
    .line 83
    invoke-virtual {p1}, Lxaf;->isEmpty()Z

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    if-eqz v2, :cond_2

    .line 88
    .line 89
    invoke-static {p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    if-eqz v2, :cond_2

    .line 94
    .line 95
    sget-object p1, Lodb;->a:Lxhg;

    .line 96
    .line 97
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lxhd;

    .line 102
    .line 103
    const/16 p2, 0x1c9

    .line 104
    .line 105
    const-string p3, "DynamicLanguageSetterModule.java"

    .line 106
    .line 107
    const-string p4, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule"

    .line 108
    .line 109
    const-string v2, "handleAppSpecificLanguages"

    .line 110
    .line 111
    invoke-interface {p1, p4, v2, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    check-cast p1, Lxhd;

    .line 116
    .line 117
    const-string p2, "Only enable the ascii capable keyboard"

    .line 118
    .line 119
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    iget-object p0, p0, Lodb;->b:Lphq;

    .line 123
    .line 124
    new-instance p1, Lnta;

    .line 125
    .line 126
    const/16 p2, 0x12

    .line 127
    .line 128
    invoke-direct {p1, p2}, Lnta;-><init>(I)V

    .line 129
    .line 130
    .line 131
    new-instance p2, Lwwi;

    .line 132
    .line 133
    invoke-direct {p2, v0, p1}, Lwwi;-><init>(Ljava/util/Collection;Lwqz;)V

    .line 134
    .line 135
    .line 136
    invoke-static {p2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    invoke-interface {p0, p1, v1}, Lphq;->d(Lxaf;Lpix;)Lycb;

    .line 141
    .line 142
    .line 143
    goto :goto_2

    .line 144
    :cond_2
    new-instance v4, Locz;

    .line 145
    .line 146
    iget-object p2, p2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 147
    .line 148
    invoke-direct {v4, p2, p1, p3}, Locz;-><init>(Ljava/lang/String;Lxaf;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    iput-object v4, p0, Lodb;->h:Locz;

    .line 152
    .line 153
    if-eqz p4, :cond_3

    .line 154
    .line 155
    new-instance p1, Lybx;

    .line 156
    .line 157
    invoke-direct {p1, p4}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    goto :goto_1

    .line 161
    :cond_3
    iget-object p1, v3, Locn;->d:Lycb;

    .line 162
    .line 163
    if-nez p1, :cond_4

    .line 164
    .line 165
    iget-object p1, v3, Locn;->e:Lluk;

    .line 166
    .line 167
    invoke-virtual {p1}, Lluk;->h()Lycb;

    .line 168
    .line 169
    .line 170
    move-result-object p1

    .line 171
    :cond_4
    new-instance p2, Locl;

    .line 172
    .line 173
    const/4 v1, 0x0

    .line 174
    invoke-direct {p2, v4, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 175
    .line 176
    .line 177
    sget-object v1, Lyav;->a:Lyav;

    .line 178
    .line 179
    sget v2, Lyab;->c:I

    .line 180
    .line 181
    new-instance v2, Lyaa;

    .line 182
    .line 183
    invoke-direct {v2, p1, p2}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 184
    .line 185
    .line 186
    invoke-static {v1, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 187
    .line 188
    .line 189
    move-result-object p2

    .line 190
    invoke-interface {p1, v2, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 191
    .line 192
    .line 193
    move-object p1, v2

    .line 194
    :goto_1
    new-instance p2, Loct;

    .line 195
    .line 196
    invoke-direct {p2, p0, v0, v4}, Loct;-><init>(Lodb;Lxaf;Locz;)V

    .line 197
    .line 198
    .line 199
    sget-object v7, Lnqi;->a:Lnqi;

    .line 200
    .line 201
    sget v0, Lyab;->c:I

    .line 202
    .line 203
    new-instance v2, Lxzz;

    .line 204
    .line 205
    invoke-direct {v2, p1, p2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 206
    .line 207
    .line 208
    invoke-static {v7, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 209
    .line 210
    .line 211
    move-result-object p2

    .line 212
    invoke-interface {p1, v2, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 213
    .line 214
    .line 215
    iput-object v2, p0, Lodb;->f:Lycb;

    .line 216
    .line 217
    new-instance v0, Locx;

    .line 218
    .line 219
    move-object v1, p0

    .line 220
    move-object v6, p3

    .line 221
    move-object v5, p4

    .line 222
    invoke-direct/range {v0 .. v6}, Locx;-><init>(Lodb;Lycb;Locn;Locz;Lpix;Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    new-instance p0, Lybp;

    .line 226
    .line 227
    invoke-direct {p0, v2, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 228
    .line 229
    .line 230
    invoke-interface {v2, p0, v7}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 231
    .line 232
    .line 233
    :cond_5
    :goto_2
    return-void
.end method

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

.method public final e()V
    .locals 7

    .line 1
    iget-object v0, p0, Lodb;->h:Locz;

    .line 2
    .line 3
    iget-object v1, p0, Lodb;->g:Lpix;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lodb;->b:Lphq;

    .line 10
    .line 11
    invoke-interface {v1}, Lphq;->b()Lpix;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v2, p0, Lodb;->g:Lpix;

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-nez v2, :cond_0

    .line 24
    .line 25
    iget-object v2, p0, Lodb;->v:Locn;

    .line 26
    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    invoke-virtual {v2, v0, v1}, Locn;->d(Locz;Lpix;)V

    .line 30
    .line 31
    .line 32
    sget-object v2, Lodb;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    check-cast v2, Lxhd;

    .line 39
    .line 40
    const/16 v3, 0x279

    .line 41
    .line 42
    const-string v4, "DynamicLanguageSetterModule.java"

    .line 43
    .line 44
    const-string v5, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule"

    .line 45
    .line 46
    const-string v6, "maybeStoreCurrentDynamicLanguage"

    .line 47
    .line 48
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    check-cast v2, Lxhd;

    .line 53
    .line 54
    const-string v3, "Store dynamic language for %s: %s"

    .line 55
    .line 56
    invoke-interface {v2, v3, v0, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    :cond_0
    const/4 v0, 0x0

    .line 60
    iput-object v0, p0, Lodb;->g:Lpix;

    .line 61
    .line 62
    return-void
.end method

.method public final g()V
    .locals 3

    .line 1
    sget-object v0, Loco;->a:Lomh;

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
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, p0, Lodb;->q:Lnxz;

    .line 16
    .line 17
    if-nez v0, :cond_1

    .line 18
    .line 19
    new-instance v0, Locv;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Locv;-><init>(Lodb;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lodb;->q:Lnxz;

    .line 25
    .line 26
    const-class p0, Lnya;

    .line 27
    .line 28
    sget-object v1, Lnqi;->b:Lnqi;

    .line 29
    .line 30
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-virtual {v2, v0, p0, v1}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-direct {p0}, Lodb;->m()V

    .line 39
    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    invoke-virtual {p0, v0}, Lodb;->h(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    :cond_1
    :goto_0
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p2, "DynamicLanguageSetterModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p2, "Must be created on the UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {p2}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p2, Locn;

    .line 12
    .line 13
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 18
    .line 19
    invoke-direct {p2, p1, v0}, Locn;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 20
    .line 21
    .line 22
    iput-object p2, p0, Lodb;->v:Locn;

    .line 23
    .line 24
    iget-object v0, p0, Lodb;->s:Lobw;

    .line 25
    .line 26
    invoke-virtual {v0, p2}, Lobw;->a(Lobz;)V

    .line 27
    .line 28
    .line 29
    iget-object p2, p0, Lodb;->v:Locn;

    .line 30
    .line 31
    invoke-virtual {p2}, Locn;->a()Lycb;

    .line 32
    .line 33
    .line 34
    sget p2, Lcom/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule$CleanupDynamicLanguagesPeriodicWorker;->e:I

    .line 35
    .line 36
    invoke-static {p1}, Ltsp;->g(Landroid/content/Context;)Ltsi;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    const-string p2, "cleanup_dynamic_languages_periodic_work"

    .line 41
    .line 42
    sget-object v0, Lcom/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule$CleanupDynamicLanguagesPeriodicWorker;->d:Lluk;

    .line 43
    .line 44
    invoke-interface {p1, p2, v0}, Ltsi;->f(Ljava/lang/String;Lluk;)Lycb;

    .line 45
    .line 46
    .line 47
    invoke-static {}, Lphf;->c()Lpib;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    sget-object p2, Lpib;->b:Lpib;

    .line 52
    .line 53
    const/4 v0, 0x1

    .line 54
    if-ne p1, p2, :cond_0

    .line 55
    .line 56
    iput-boolean v0, p0, Lodb;->l:Z

    .line 57
    .line 58
    :cond_0
    new-instance p1, Locp;

    .line 59
    .line 60
    invoke-direct {p1, p0}, Locp;-><init>(Lodb;)V

    .line 61
    .line 62
    .line 63
    iput-object p1, p0, Lodb;->p:Lomf;

    .line 64
    .line 65
    sget-object p1, Loco;->a:Lomh;

    .line 66
    .line 67
    iget-object p2, p0, Lodb;->p:Lomf;

    .line 68
    .line 69
    invoke-interface {p1, p2}, Lomh;->i(Lomf;)V

    .line 70
    .line 71
    .line 72
    new-instance p1, Locq;

    .line 73
    .line 74
    invoke-direct {p1, p0}, Locq;-><init>(Lodb;)V

    .line 75
    .line 76
    .line 77
    sget-object p2, Lskh;->b:Lqpc;

    .line 78
    .line 79
    sget-object v1, Lqpg;->a:Ljava/util/Map;

    .line 80
    .line 81
    new-instance v1, Lqpf;

    .line 82
    .line 83
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    const/4 v2, 0x0

    .line 88
    invoke-direct {v1, v0, p1, v2, p2}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 89
    .line 90
    .line 91
    iput-object v1, p0, Lodb;->c:Lqpd;

    .line 92
    .line 93
    sget-object p1, Lnqi;->a:Lnqi;

    .line 94
    .line 95
    invoke-virtual {v1, p1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 96
    .line 97
    .line 98
    new-instance p1, Locu;

    .line 99
    .line 100
    invoke-direct {p1, p0}, Locu;-><init>(Lodb;)V

    .line 101
    .line 102
    .line 103
    iput-object p1, p0, Lodb;->o:Lpmi;

    .line 104
    .line 105
    sget-object p2, Lyav;->a:Lyav;

    .line 106
    .line 107
    invoke-virtual {p1, p2}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 108
    .line 109
    .line 110
    iget-object p1, p0, Lodb;->u:Lplm;

    .line 111
    .line 112
    if-nez p1, :cond_1

    .line 113
    .line 114
    new-instance p1, Locy;

    .line 115
    .line 116
    invoke-direct {p1, p0}, Locy;-><init>(Lodb;)V

    .line 117
    .line 118
    .line 119
    iput-object p1, p0, Lodb;->u:Lplm;

    .line 120
    .line 121
    invoke-virtual {p1, p2}, Lplm;->c(Ljava/util/concurrent/Executor;)V

    .line 122
    .line 123
    .line 124
    :cond_1
    invoke-virtual {p0}, Lodb;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 125
    .line 126
    .line 127
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :catchall_0
    move-exception p0

    .line 132
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 133
    .line 134
    .line 135
    throw p0
.end method

.method public final gc()V
    .locals 3

    .line 1
    const-string v0, "DynamicLanguageSetterModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "Must be destroyed on the UI thread"

    .line 7
    .line 8
    :try_start_0
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lodb;->u:Lplm;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Lplm;->d()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lodb;->u:Lplm;

    .line 20
    .line 21
    :cond_0
    invoke-virtual {p0}, Lodb;->e()V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Lodb;->n:Landroid/content/Context;

    .line 25
    .line 26
    sget v2, Lcom/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule$CleanupDynamicLanguagesPeriodicWorker;->e:I

    .line 27
    .line 28
    invoke-static {v0}, Ltsp;->g(Landroid/content/Context;)Ltsi;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const-string v2, "cleanup_dynamic_languages_periodic_work"

    .line 33
    .line 34
    invoke-interface {v0, v2}, Ltsi;->a(Ljava/lang/String;)Lycb;

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lodb;->p:Lomf;

    .line 38
    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    sget-object v0, Loco;->a:Lomh;

    .line 42
    .line 43
    iget-object v2, p0, Lodb;->p:Lomf;

    .line 44
    .line 45
    invoke-interface {v0, v2}, Lomh;->k(Lomf;)V

    .line 46
    .line 47
    .line 48
    iput-object v1, p0, Lodb;->p:Lomf;

    .line 49
    .line 50
    :cond_1
    iget-object v0, p0, Lodb;->d:Lomf;

    .line 51
    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    sget-object v0, Loco;->c:Lomh;

    .line 55
    .line 56
    iget-object v2, p0, Lodb;->d:Lomf;

    .line 57
    .line 58
    invoke-interface {v0, v2}, Lomh;->k(Lomf;)V

    .line 59
    .line 60
    .line 61
    iput-object v1, p0, Lodb;->d:Lomf;

    .line 62
    .line 63
    :cond_2
    iget-object v0, p0, Lodb;->o:Lpmi;

    .line 64
    .line 65
    if-eqz v0, :cond_3

    .line 66
    .line 67
    invoke-virtual {v0}, Lpmi;->g()V

    .line 68
    .line 69
    .line 70
    iput-object v1, p0, Lodb;->o:Lpmi;

    .line 71
    .line 72
    :cond_3
    iget-object v0, p0, Lodb;->c:Lqpd;

    .line 73
    .line 74
    if-eqz v0, :cond_4

    .line 75
    .line 76
    invoke-virtual {v0}, Lqpd;->g()V

    .line 77
    .line 78
    .line 79
    iput-object v1, p0, Lodb;->c:Lqpd;

    .line 80
    .line 81
    :cond_4
    invoke-virtual {p0}, Lodb;->b()V

    .line 82
    .line 83
    .line 84
    invoke-direct {p0}, Lodb;->m()V

    .line 85
    .line 86
    .line 87
    iput-object v1, p0, Lodb;->h:Locz;

    .line 88
    .line 89
    iput-object v1, p0, Lodb;->i:Landroid/view/inputmethod/EditorInfo;

    .line 90
    .line 91
    iput-object v1, p0, Lodb;->j:Ljava/lang/String;

    .line 92
    .line 93
    iput-object v1, p0, Lodb;->k:Lj$/time/Instant;

    .line 94
    .line 95
    iget-object v0, p0, Lodb;->b:Lphq;

    .line 96
    .line 97
    invoke-interface {v0}, Lphq;->j()V

    .line 98
    .line 99
    .line 100
    iget-object v0, p0, Lodb;->v:Locn;

    .line 101
    .line 102
    if-eqz v0, :cond_5

    .line 103
    .line 104
    iget-object v2, p0, Lodb;->s:Lobw;

    .line 105
    .line 106
    invoke-virtual {v2, v0}, Lobw;->c(Lobz;)V

    .line 107
    .line 108
    .line 109
    iput-object v1, p0, Lodb;->v:Locn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 110
    .line 111
    :cond_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 112
    .line 113
    .line 114
    return-void

    .line 115
    :catchall_0
    move-exception p0

    .line 116
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 117
    .line 118
    .line 119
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

.method public final h(Ljava/lang/String;)V
    .locals 9

    .line 1
    iget-object v0, p0, Lodb;->j:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_4

    .line 8
    .line 9
    iput-object p1, p0, Lodb;->j:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v0, p0, Lodb;->i:Landroid/view/inputmethod/EditorInfo;

    .line 12
    .line 13
    if-eqz v0, :cond_4

    .line 14
    .line 15
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    const-string v2, "updateConversationId"

    .line 20
    .line 21
    const-string v3, "com/google/android/libraries/inputmethod/dynamiclanguagesetter/DynamicLanguageSetterModule"

    .line 22
    .line 23
    const-string v4, "DynamicLanguageSetterModule.java"

    .line 24
    .line 25
    if-nez v1, :cond_3

    .line 26
    .line 27
    iget-object v1, p0, Lodb;->k:Lj$/time/Instant;

    .line 28
    .line 29
    if-eqz v1, :cond_2

    .line 30
    .line 31
    sget-object v1, Loco;->b:Lomh;

    .line 32
    .line 33
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    check-cast v5, Ljava/lang/Long;

    .line 38
    .line 39
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 40
    .line 41
    .line 42
    move-result-wide v5

    .line 43
    const-wide/16 v7, 0x0

    .line 44
    .line 45
    cmp-long v5, v5, v7

    .line 46
    .line 47
    if-lez v5, :cond_0

    .line 48
    .line 49
    iget-object v5, p0, Lodb;->k:Lj$/time/Instant;

    .line 50
    .line 51
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Ljava/lang/Long;

    .line 56
    .line 57
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 58
    .line 59
    .line 60
    move-result-wide v6

    .line 61
    invoke-virtual {v5, v6, v7}, Lj$/time/Instant;->plusMillis(J)Lj$/time/Instant;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    invoke-virtual {v1, v5}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    if-nez v1, :cond_2

    .line 74
    .line 75
    :cond_0
    sget-object v1, Lodb;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    check-cast v1, Lxhd;

    .line 82
    .line 83
    const/16 v5, 0x15e

    .line 84
    .line 85
    invoke-interface {v1, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    check-cast v1, Lxhd;

    .line 90
    .line 91
    const-string v2, "Receiving conversation id after the valid window"

    .line 92
    .line 93
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    iget-object v1, p0, Lodb;->h:Locz;

    .line 97
    .line 98
    if-eqz v1, :cond_1

    .line 99
    .line 100
    iget-object v0, v1, Locz;->b:Lxaf;

    .line 101
    .line 102
    iget-object v1, v1, Locz;->a:Ljava/lang/String;

    .line 103
    .line 104
    new-instance v2, Locz;

    .line 105
    .line 106
    invoke-direct {v2, v1, v0, p1}, Locz;-><init>(Ljava/lang/String;Lxaf;Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    iput-object v2, p0, Lodb;->h:Locz;

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_1
    new-instance v1, Locz;

    .line 113
    .line 114
    iget-object v0, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 115
    .line 116
    sget-object v2, Lxej;->a:Lxej;

    .line 117
    .line 118
    invoke-direct {v1, v0, v2, p1}, Locz;-><init>(Ljava/lang/String;Lxaf;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    iput-object v1, p0, Lodb;->h:Locz;

    .line 122
    .line 123
    iget-object p1, p0, Lodb;->b:Lphq;

    .line 124
    .line 125
    invoke-interface {p1}, Lphq;->b()Lpix;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    iput-object p1, p0, Lodb;->g:Lpix;

    .line 130
    .line 131
    goto :goto_0

    .line 132
    :cond_2
    sget-object v1, Lodb;->a:Lxhg;

    .line 133
    .line 134
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    check-cast v1, Lxhd;

    .line 139
    .line 140
    const/16 v5, 0x158

    .line 141
    .line 142
    invoke-interface {v1, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object v1

    .line 146
    check-cast v1, Lxhd;

    .line 147
    .line 148
    const-string v2, "Receiving conversation id in the valid window"

    .line 149
    .line 150
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    const/4 v1, 0x0

    .line 154
    invoke-virtual {p0, v0, p1, v1}, Lodb;->j(Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lpix;)V

    .line 155
    .line 156
    .line 157
    goto :goto_0

    .line 158
    :cond_3
    sget-object p1, Lodb;->a:Lxhg;

    .line 159
    .line 160
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    check-cast p1, Lxhd;

    .line 165
    .line 166
    const/16 v0, 0x153

    .line 167
    .line 168
    invoke-interface {p1, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object p1

    .line 172
    check-cast p1, Lxhd;

    .line 173
    .line 174
    const-string v0, "Receive exit conversation notification before finish input"

    .line 175
    .line 176
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {p0}, Lodb;->e()V

    .line 180
    .line 181
    .line 182
    :cond_4
    :goto_0
    return-void
.end method

.method public final j(Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lpix;)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lodb;->b()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lodb;->v:Locn;

    .line 5
    .line 6
    if-eqz v0, :cond_6

    .line 7
    .line 8
    new-instance v2, Lxad;

    .line 9
    .line 10
    invoke-direct {v2}, Lxad;-><init>()V

    .line 11
    .line 12
    .line 13
    invoke-static {p1}, Lodi;->d(Landroid/view/inputmethod/EditorInfo;)Lwyx;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    move-object v1, v0

    .line 18
    check-cast v1, Lxed;

    .line 19
    .line 20
    iget v1, v1, Lxed;->d:I

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    :goto_0
    if-ge v3, v1, :cond_1

    .line 24
    .line 25
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    check-cast v4, Ljava/util/Locale;

    .line 30
    .line 31
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 32
    .line 33
    invoke-virtual {v4, v5}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    if-nez v5, :cond_0

    .line 38
    .line 39
    invoke-static {v4}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-virtual {v2, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 50
    .line 51
    const/16 v1, 0x22

    .line 52
    .line 53
    if-ge v0, v1, :cond_3

    .line 54
    .line 55
    sget-object v0, Lxej;->a:Lxej;

    .line 56
    .line 57
    if-nez v0, :cond_2

    .line 58
    .line 59
    sget-object v0, Lybx;->a:Lycb;

    .line 60
    .line 61
    goto :goto_2

    .line 62
    :cond_2
    new-instance v1, Lybx;

    .line 63
    .line 64
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_3
    sget-boolean v0, Lskm;->b:Z

    .line 69
    .line 70
    if-eqz v0, :cond_5

    .line 71
    .line 72
    invoke-virtual {p0, p1}, Lodb;->a(Landroid/view/inputmethod/EditorInfo;)Lxaf;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    if-nez v0, :cond_4

    .line 77
    .line 78
    sget-object v0, Lybx;->a:Lycb;

    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_4
    new-instance v1, Lybx;

    .line 82
    .line 83
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    :goto_1
    move-object v6, v1

    .line 87
    goto :goto_3

    .line 88
    :cond_5
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    const/4 v1, 0x2

    .line 93
    invoke-virtual {v0, v1}, Lnqa;->b(I)Lycf;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    new-instance v1, Locs;

    .line 98
    .line 99
    invoke-direct {v1, p0, p1}, Locs;-><init>(Lodb;Landroid/view/inputmethod/EditorInfo;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {v0, v1}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    :goto_2
    move-object v6, v0

    .line 107
    :goto_3
    new-instance v0, Locw;

    .line 108
    .line 109
    move-object v1, p0

    .line 110
    move-object v3, p1

    .line 111
    move-object v4, p2

    .line 112
    move-object v5, p3

    .line 113
    invoke-direct/range {v0 .. v5}, Locw;-><init>(Lodb;Lxad;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lpix;)V

    .line 114
    .line 115
    .line 116
    sget-object p0, Lnqi;->a:Lnqi;

    .line 117
    .line 118
    new-instance p1, Lybp;

    .line 119
    .line 120
    invoke-direct {p1, v6, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 121
    .line 122
    .line 123
    invoke-interface {v6, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 124
    .line 125
    .line 126
    :cond_6
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
