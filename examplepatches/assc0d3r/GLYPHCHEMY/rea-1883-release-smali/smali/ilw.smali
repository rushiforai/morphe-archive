.class public final Lilw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/regex/Pattern;

.field public static final e:Lkii;

.field private static final f:Lxhg;


# instance fields
.field public final b:Lqbu;

.field public final c:Lqbo;

.field public final d:Ljava/util/concurrent/atomic/AtomicReference;

.field private final g:Ljava/util/function/Consumer;

.field private final h:Lacwc;

.field private final i:Ljava/io/File;

.field private final j:Lacxs;

.field private k:Lils;

.field private l:Ladci;

.field private final m:Ladno;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lkii;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lilw;->e:Lkii;

    .line 7
    .line 8
    const-string v0, "/mozcdata.*\\.data"

    .line 9
    .line 10
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-string v1, "compile(...)"

    .line 15
    .line 16
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    sput-object v0, Lilw;->a:Ljava/util/regex/Pattern;

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/languagemodel/MainLmFacilitator"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lilw;->f:Lxhg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lacwc;Ljava/util/function/Consumer;)V
    .locals 7

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "applicationContext"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string v0, "coroutineContext"

    .line 9
    .line 10
    if-nez p2, :cond_1

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    invoke-static {p1}, Lqbu;->a(Landroid/content/Context;)Lqbu;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-static {p1}, Lqbo;->a(Landroid/content/Context;)Lqbo;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    new-instance v3, Ladch;

    .line 24
    .line 25
    const-string v4, "MozcMainLmFacilitator"

    .line 26
    .line 27
    invoke-direct {v3, v4}, Ladch;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-interface {p2, v3}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 31
    .line 32
    .line 33
    move-result-object p2

    .line 34
    invoke-static {p1}, Lniy;->g(Landroid/content/Context;)V

    .line 35
    .line 36
    .line 37
    sget v3, Lslw;->a:I

    .line 38
    .line 39
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_2

    .line 44
    .line 45
    move-object v3, p1

    .line 46
    goto :goto_0

    .line 47
    :cond_2
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    :goto_0
    if-nez v3, :cond_3

    .line 52
    .line 53
    move-object v3, p1

    .line 54
    :cond_3
    sget-object v4, Lniy;->a:Lnik;

    .line 55
    .line 56
    new-instance v5, Lkrq;

    .line 57
    .line 58
    const/4 v6, 0x2

    .line 59
    invoke-direct {v5, p1, v6}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v4, v5}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    check-cast v4, Lniw;

    .line 67
    .line 68
    new-instance v5, Lniv;

    .line 69
    .line 70
    const-string v6, "mozc_data_file"

    .line 71
    .line 72
    invoke-direct {v5, v3, v6, v4}, Lniv;-><init>(Landroid/content/Context;Ljava/lang/String;Lniw;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v5}, Lniv;->b()V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v5}, Lniv;->d()V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v5}, Lniv;->a()Lniy;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    iget-object v3, v3, Lniy;->b:Ljava/io/File;

    .line 86
    .line 87
    const-string v4, "toFile(...)"

    .line 88
    .line 89
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    new-instance v4, Lilt;

    .line 93
    .line 94
    const/4 v5, 0x0

    .line 95
    invoke-direct {v4, p1, v5}, Lilt;-><init>(Landroid/content/Context;Lacvx;)V

    .line 96
    .line 97
    .line 98
    if-nez p2, :cond_4

    .line 99
    .line 100
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    :cond_4
    if-nez v3, :cond_5

    .line 104
    .line 105
    const-string p1, "perAppVersionDataFileDirectory"

    .line 106
    .line 107
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    :cond_5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 111
    .line 112
    .line 113
    iput-object p3, p0, Lilw;->g:Ljava/util/function/Consumer;

    .line 114
    .line 115
    iput-object v1, p0, Lilw;->b:Lqbu;

    .line 116
    .line 117
    iput-object v2, p0, Lilw;->c:Lqbo;

    .line 118
    .line 119
    iput-object p2, p0, Lilw;->h:Lacwc;

    .line 120
    .line 121
    iput-object v3, p0, Lilw;->i:Ljava/io/File;

    .line 122
    .line 123
    iput-object v4, p0, Lilw;->j:Lacxs;

    .line 124
    .line 125
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 126
    .line 127
    new-instance p2, Lilu;

    .line 128
    .line 129
    invoke-direct {p2, v5, v5, v5, v5}, Lilu;-><init>(Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;)V

    .line 130
    .line 131
    .line 132
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    iput-object p1, p0, Lilw;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 136
    .line 137
    new-instance p1, Ladno;

    .line 138
    .line 139
    invoke-direct {p1}, Ladno;-><init>()V

    .line 140
    .line 141
    .line 142
    iput-object p1, p0, Lilw;->m:Ladno;

    .line 143
    .line 144
    return-void
.end method


# virtual methods
.method public final a(Ladci;Lacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    instance-of v0, p2, Lilv;

    .line 2
    .line 3
    const-string v1, "MainLmFacilitator.kt"

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    move-object v0, p2

    .line 8
    check-cast v0, Lilv;

    .line 9
    .line 10
    iget v2, v0, Lilv;->e:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v0, Lilv;->e:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v0, Lilv;

    .line 23
    .line 24
    invoke-direct {v0, p0, p2}, Lilv;-><init>(Lilw;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    iget-object p2, v0, Lilv;->c:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v2, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    iget v3, v0, Lilv;->e:I

    .line 32
    .line 33
    const/4 v4, 0x2

    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v3, :cond_3

    .line 36
    .line 37
    if-eq v3, v5, :cond_2

    .line 38
    .line 39
    if-ne v3, v4, :cond_1

    .line 40
    .line 41
    iget-object p1, v0, Lilv;->f:Lskp;

    .line 42
    .line 43
    iget-object v2, v0, Lilv;->b:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object v3, v0, Lilv;->a:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v4, v0, Lilv;->h:Ladno;

    .line 48
    .line 49
    iget-object v0, v0, Lilv;->g:Ladlb;

    .line 50
    .line 51
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 52
    .line 53
    .line 54
    goto :goto_2

    .line 55
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 56
    .line 57
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 58
    .line 59
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw p0

    .line 63
    :cond_2
    iget-object p1, v0, Lilv;->h:Ladno;

    .line 64
    .line 65
    iget-object v3, v0, Lilv;->g:Ladlb;

    .line 66
    .line 67
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    move-object p2, p1

    .line 71
    move-object p1, v3

    .line 72
    goto :goto_1

    .line 73
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    iget-object p2, p0, Lilw;->m:Ladno;

    .line 77
    .line 78
    move-object v3, p1

    .line 79
    check-cast v3, Ladlb;

    .line 80
    .line 81
    iput-object v3, v0, Lilv;->g:Ladlb;

    .line 82
    .line 83
    iput-object p2, v0, Lilv;->h:Ladno;

    .line 84
    .line 85
    iput v5, v0, Lilv;->e:I

    .line 86
    .line 87
    invoke-virtual {p2, v0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    if-eq v3, v2, :cond_7

    .line 92
    .line 93
    :goto_1
    :try_start_1
    new-instance v3, Ljava/io/File;

    .line 94
    .line 95
    iget-object v5, p0, Lilw;->i:Ljava/io/File;

    .line 96
    .line 97
    const-string v6, "mozc.data"

    .line 98
    .line 99
    invoke-direct {v3, v5, v6}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v3}, Ljava/io/File;->isFile()Z

    .line 103
    .line 104
    .line 105
    move-result v6

    .line 106
    if-nez v6, :cond_5

    .line 107
    .line 108
    const-string v6, "unzipping.mozc.data"

    .line 109
    .line 110
    const-string v7, ".tmp"

    .line 111
    .line 112
    invoke-static {v6, v7, v5}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Ljava/io/File;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    const-string v6, "createTempFile(...)"

    .line 117
    .line 118
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    sget-object v6, Lskp;->b:Lskp;

    .line 122
    .line 123
    iget-object v7, p0, Lilw;->j:Lacxs;

    .line 124
    .line 125
    move-object v8, p1

    .line 126
    check-cast v8, Ladlb;

    .line 127
    .line 128
    iput-object v8, v0, Lilv;->g:Ladlb;

    .line 129
    .line 130
    iput-object p2, v0, Lilv;->h:Ladno;

    .line 131
    .line 132
    iput-object v3, v0, Lilv;->a:Ljava/lang/Object;

    .line 133
    .line 134
    iput-object v5, v0, Lilv;->b:Ljava/lang/Object;

    .line 135
    .line 136
    iput-object v6, v0, Lilv;->f:Lskp;

    .line 137
    .line 138
    iput v4, v0, Lilv;->e:I

    .line 139
    .line 140
    invoke-interface {v7, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v0
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 144
    if-eq v0, v2, :cond_7

    .line 145
    .line 146
    move-object v4, p2

    .line 147
    move-object p2, v0

    .line 148
    move-object v2, v5

    .line 149
    move-object v0, p1

    .line 150
    move-object p1, v6

    .line 151
    :goto_2
    :try_start_2
    check-cast p2, Ljava/io/InputStream;

    .line 152
    .line 153
    move-object v5, v2

    .line 154
    check-cast v5, Ljava/io/File;

    .line 155
    .line 156
    invoke-virtual {p1, p2, v5}, Lskp;->c(Ljava/io/InputStream;Ljava/io/File;)Z

    .line 157
    .line 158
    .line 159
    invoke-static {v0}, Ladcl;->l(Ladci;)Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    if-nez p1, :cond_4

    .line 164
    .line 165
    sget-object p0, Lactx;->a:Lactx;

    .line 166
    .line 167
    goto :goto_5

    .line 168
    :cond_4
    move-object p1, v3

    .line 169
    check-cast p1, Ljava/io/File;

    .line 170
    .line 171
    check-cast v2, Ljava/io/File;

    .line 172
    .line 173
    invoke-virtual {v2, p1}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 174
    .line 175
    .line 176
    move-object p1, v0

    .line 177
    goto :goto_3

    .line 178
    :cond_5
    move-object v4, p2

    .line 179
    :goto_3
    invoke-static {p1}, Ladcl;->l(Ladci;)Z

    .line 180
    .line 181
    .line 182
    move-result p1

    .line 183
    if-nez p1, :cond_6

    .line 184
    .line 185
    sget-object p0, Lactx;->a:Lactx;

    .line 186
    .line 187
    goto :goto_5

    .line 188
    :cond_6
    iget-object p1, p0, Lilw;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 189
    .line 190
    new-instance p2, Liat;

    .line 191
    .line 192
    const/4 v0, 0x3

    .line 193
    invoke-direct {p2, v3, v0}, Liat;-><init>(Ljava/lang/Object;I)V

    .line 194
    .line 195
    .line 196
    invoke-static {p1, p2}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->getAndUpdate(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    invoke-virtual {p0}, Lilw;->d()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 200
    .line 201
    .line 202
    goto :goto_4

    .line 203
    :catchall_0
    move-exception p0

    .line 204
    move-object v4, p2

    .line 205
    goto :goto_6

    .line 206
    :catch_0
    move-object v4, p2

    .line 207
    :catch_1
    :try_start_3
    sget-object p0, Lilw;->f:Lxhg;

    .line 208
    .line 209
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    const-string p1, "com/google/android/apps/inputmethod/libs/mozc/languagemodel/MainLmFacilitator"

    .line 214
    .line 215
    const-string p2, "prepareAssetLm$<anonymous>"

    .line 216
    .line 217
    const/16 v0, 0xe1

    .line 218
    .line 219
    invoke-interface {p0, p1, p2, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    check-cast p0, Lxhd;

    .line 224
    .line 225
    const-string p1, "Asset LM preparation failed (expected on some products)"

    .line 226
    .line 227
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    :goto_4
    sget-object p0, Lactx;->a:Lactx;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 231
    .line 232
    :goto_5
    move-object v2, p0

    .line 233
    invoke-virtual {v4}, Ladno;->d()V

    .line 234
    .line 235
    .line 236
    goto :goto_7

    .line 237
    :catchall_1
    move-exception p0

    .line 238
    :goto_6
    invoke-virtual {v4}, Ladno;->d()V

    .line 239
    .line 240
    .line 241
    throw p0

    .line 242
    :cond_7
    :goto_7
    return-object v2
.end method

.method public final declared-synchronized b()V
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lilw;->l:Ladci;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lilw;->h:Lacwc;

    .line 7
    .line 8
    new-instance v1, Laddu;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-direct {v1, v2}, Laddu;-><init>(Ladds;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {v0, v1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 19
    .line 20
    .line 21
    move-result-object v5

    .line 22
    iput-object v5, p0, Lilw;->l:Ladci;

    .line 23
    .line 24
    new-instance v0, Lqk;

    .line 25
    .line 26
    const/16 v1, 0xa

    .line 27
    .line 28
    invoke-direct {v0, p0, v5, v2, v1}, Lqk;-><init>(Lilw;Ladci;Lacvx;I)V

    .line 29
    .line 30
    .line 31
    const/4 v9, 0x3

    .line 32
    const/4 v10, 0x0

    .line 33
    invoke-static {v5, v2, v10, v0, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 34
    .line 35
    .line 36
    new-instance v0, Lwi;

    .line 37
    .line 38
    invoke-direct {v0, p0, v5, v2, v1}, Lwi;-><init>(Lilw;Ladci;Lacvx;I)V

    .line 39
    .line 40
    .line 41
    invoke-static {v5, v2, v10, v0, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 42
    .line 43
    .line 44
    new-instance v3, Lqk;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    const/16 v7, 0xb

    .line 47
    .line 48
    const/4 v8, 0x0

    .line 49
    const/4 v6, 0x0

    .line 50
    move-object v4, p0

    .line 51
    :try_start_1
    invoke-direct/range {v3 .. v8}, Lqk;-><init>(Lilw;Ladci;Lacvx;I[B)V

    .line 52
    .line 53
    .line 54
    invoke-static {v5, v2, v10, v3, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 55
    .line 56
    .line 57
    monitor-exit v4

    .line 58
    return-void

    .line 59
    :cond_0
    move-object v4, p0

    .line 60
    :try_start_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 61
    .line 62
    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :catchall_0
    move-exception v0

    .line 67
    move-object v4, p0

    .line 68
    move-object p0, v0

    .line 69
    :goto_0
    monitor-exit v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 70
    throw p0

    .line 71
    :catchall_1
    move-exception v0

    .line 72
    move-object p0, v0

    .line 73
    goto :goto_0
.end method

.method public final declared-synchronized c()V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lilw;->l:Ladci;

    .line 3
    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Lilw;->b:Lqbu;

    .line 7
    .line 8
    const-string v1, "__MOZCPACK_mozcmain_ja_JP"

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lqbu;->f(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lilw;->l:Ladci;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-static {v0, v1}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iput-object v1, p0, Lilw;->l:Ladci;

    .line 22
    .line 23
    iput-object v1, p0, Lilw;->k:Lils;

    .line 24
    .line 25
    iget-object v0, p0, Lilw;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 26
    .line 27
    new-instance v2, Lilu;

    .line 28
    .line 29
    invoke-direct {v2, v1, v1, v1, v1}, Lilu;-><init>(Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    .line 35
    monitor-exit p0

    .line 36
    return-void

    .line 37
    :cond_1
    :try_start_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 38
    .line 39
    invoke-direct {v0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 40
    .line 41
    .line 42
    throw v0

    .line 43
    :goto_0
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 44
    throw v0

    .line 45
    :catchall_0
    move-exception v0

    .line 46
    goto :goto_0
.end method

.method public final declared-synchronized d()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lilw;->l:Ladci;

    .line 3
    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    iget-object v0, p0, Lilw;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lilu;

    .line 13
    .line 14
    iget-object v1, v0, Lilu;->a:Ljava/io/File;

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    new-instance v2, Lils;

    .line 19
    .line 20
    const/16 v3, 0xa

    .line 21
    .line 22
    invoke-direct {v2, v1, v3}, Lils;-><init>(Ljava/io/File;I)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object v1, v0, Lilu;->b:Ljava/io/File;

    .line 27
    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    new-instance v2, Lils;

    .line 31
    .line 32
    const/16 v3, 0x1e

    .line 33
    .line 34
    invoke-direct {v2, v1, v3}, Lils;-><init>(Ljava/io/File;I)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    iget-object v1, v0, Lilu;->c:Ljava/io/File;

    .line 39
    .line 40
    if-eqz v1, :cond_2

    .line 41
    .line 42
    new-instance v2, Lils;

    .line 43
    .line 44
    const/16 v3, 0x28

    .line 45
    .line 46
    invoke-direct {v2, v1, v3}, Lils;-><init>(Ljava/io/File;I)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_2
    iget-object v1, v0, Lilu;->d:Ljava/io/File;

    .line 51
    .line 52
    if-eqz v1, :cond_3

    .line 53
    .line 54
    new-instance v2, Lils;

    .line 55
    .line 56
    const/16 v3, 0x32

    .line 57
    .line 58
    invoke-direct {v2, v1, v3}, Lils;-><init>(Ljava/io/File;I)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_3
    const/4 v2, 0x0

    .line 63
    :goto_0
    if-eqz v2, :cond_4

    .line 64
    .line 65
    iget-object v1, p0, Lilw;->k:Lils;

    .line 66
    .line 67
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-nez v1, :cond_4

    .line 72
    .line 73
    sget-object v1, Lilw;->f:Lxhg;

    .line 74
    .line 75
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    const-string v3, "com/google/android/apps/inputmethod/libs/mozc/languagemodel/MainLmFacilitator"

    .line 80
    .line 81
    const-string v4, "notifyLmFile$<anonymous>"

    .line 82
    .line 83
    const-string v5, "MainLmFacilitator.kt"

    .line 84
    .line 85
    const/16 v6, 0xfe

    .line 86
    .line 87
    invoke-interface {v1, v3, v4, v6, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    check-cast v1, Lxhd;

    .line 92
    .line 93
    const-string v3, "Notifying %s, Available Mozc LMs: %s"

    .line 94
    .line 95
    invoke-interface {v1, v3, v2, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    iget-object v0, p0, Lilw;->g:Ljava/util/function/Consumer;

    .line 99
    .line 100
    invoke-static {v0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    iput-object v2, p0, Lilw;->k:Lils;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 104
    .line 105
    monitor-exit p0

    .line 106
    goto :goto_1

    .line 107
    :cond_4
    monitor-exit p0

    .line 108
    :goto_1
    return-void

    .line 109
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 110
    throw v0

    .line 111
    :catchall_0
    move-exception v0

    .line 112
    goto :goto_2
.end method
