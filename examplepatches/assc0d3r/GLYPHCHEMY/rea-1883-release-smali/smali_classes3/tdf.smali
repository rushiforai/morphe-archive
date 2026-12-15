.class public final Ltdf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:Lj$/time/Duration;

.field private static final l:Lswy;


# instance fields
.field private final c:Landroid/content/Context;

.field private final d:Ltds;

.field private final e:Ljava/util/Set;

.field private final f:Ltit;

.field private final g:Ltjc;

.field private final h:Ladci;

.field private final i:Ladci;

.field private final j:Lacwc;

.field private final k:Landroid/net/ConnectivityManager;

.field private final m:Lya;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lswy;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltdf;->l:Lswy;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadManager"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ltdf;->a:Lxhg;

    .line 15
    .line 16
    const-wide/16 v0, 0x1e

    .line 17
    .line 18
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const-string v1, "ofMinutes(...)"

    .line 23
    .line 24
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Ltdf;->b:Lj$/time/Duration;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lya;Ltds;Ljava/util/Set;Ltit;Ltjc;Ladci;Ladci;Lacwc;)V
    .locals 1

    .line 1
    const-string v0, "languageDownloadListeners"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "asrProviderChoice"

    .line 7
    .line 8
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "lightweightScope"

    .line 12
    .line 13
    invoke-static {p7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "backgroundScope"

    .line 17
    .line 18
    invoke-static {p8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v0, "backgroundContext"

    .line 22
    .line 23
    invoke-static {p9, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Ltdf;->c:Landroid/content/Context;

    .line 30
    .line 31
    iput-object p2, p0, Ltdf;->m:Lya;

    .line 32
    .line 33
    iput-object p3, p0, Ltdf;->d:Ltds;

    .line 34
    .line 35
    iput-object p4, p0, Ltdf;->e:Ljava/util/Set;

    .line 36
    .line 37
    iput-object p5, p0, Ltdf;->f:Ltit;

    .line 38
    .line 39
    iput-object p6, p0, Ltdf;->g:Ltjc;

    .line 40
    .line 41
    iput-object p7, p0, Ltdf;->h:Ladci;

    .line 42
    .line 43
    iput-object p8, p0, Ltdf;->i:Ladci;

    .line 44
    .line 45
    iput-object p9, p0, Ltdf;->j:Lacwc;

    .line 46
    .line 47
    const-string p2, "connectivity"

    .line 48
    .line 49
    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    const-string p2, "null cannot be cast to non-null type android.net.ConnectivityManager"

    .line 54
    .line 55
    invoke-static {p1, p2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    check-cast p1, Landroid/net/ConnectivityManager;

    .line 59
    .line 60
    iput-object p1, p0, Ltdf;->k:Landroid/net/ConnectivityManager;

    .line 61
    .line 62
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ltee;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p3, Ltdb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Ltdb;

    .line 7
    .line 8
    iget v1, v0, Ltdb;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltdb;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltdb;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Ltdb;-><init>(Ltdf;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Ltdb;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltdb;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    sget-object p3, Ltdf;->a:Lxhg;

    .line 52
    .line 53
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p3

    .line 57
    const/16 v2, 0xa6

    .line 58
    .line 59
    const-string v4, "LanguageDownloadManager.kt"

    .line 60
    .line 61
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadManager"

    .line 62
    .line 63
    const-string v6, "handleLanguageAlreadyInstalled"

    .line 64
    .line 65
    invoke-interface {p3, v5, v6, v2, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object p3

    .line 69
    check-cast p3, Lxhd;

    .line 70
    .line 71
    const-string v2, "Triggered language download for %s but language was already installed. [SD]"

    .line 72
    .line 73
    invoke-interface {p3, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    iget-object p3, p0, Ltdf;->m:Lya;

    .line 77
    .line 78
    sget-object v2, Lkyw;->e:Lkyw;

    .line 79
    .line 80
    invoke-virtual {p3, p1, v2, p2}, Lya;->u(Ljava/lang/String;Lkyw;Ltee;)V

    .line 81
    .line 82
    .line 83
    iget-object p0, p0, Ltdf;->d:Ltds;

    .line 84
    .line 85
    iput v3, v0, Ltdb;->c:I

    .line 86
    .line 87
    invoke-virtual {p0, p1, v0}, Ltds;->e(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    if-eq p0, v1, :cond_3

    .line 92
    .line 93
    :goto_1
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 94
    .line 95
    :cond_3
    return-object v1
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Ltdc;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ltdc;

    .line 7
    .line 8
    iget v1, v0, Ltdc;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltdc;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltdc;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Ltdc;-><init>(Ltdf;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Ltdc;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltdc;->d:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p0, v0, Ltdc;->a:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Ltdf;->e:Ljava/util/Set;

    .line 54
    .line 55
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_5

    .line 64
    .line 65
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    check-cast p1, Lsl;

    .line 70
    .line 71
    iput-object p0, v0, Ltdc;->a:Ljava/lang/Object;

    .line 72
    .line 73
    iput v3, v0, Ltdc;->d:I

    .line 74
    .line 75
    iget-object p1, p1, Lsl;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p1, Lsxq;

    .line 78
    .line 79
    invoke-virtual {p1}, Lsxq;->a()Lsxo;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    if-eqz p1, :cond_3

    .line 84
    .line 85
    invoke-virtual {p1, v0}, Lsxo;->a(Lacvx;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    if-eq p1, v1, :cond_4

    .line 90
    .line 91
    :cond_3
    sget-object p1, Lactx;->a:Lactx;

    .line 92
    .line 93
    :cond_4
    if-eq p1, v1, :cond_6

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_5
    sget-object v1, Lactx;->a:Lactx;

    .line 97
    .line 98
    :cond_6
    return-object v1
.end method

.method public final c(Ljava/lang/String;Ltee;ZLacvx;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p4

    .line 8
    .line 9
    instance-of v4, v3, Ltdd;

    .line 10
    .line 11
    if-eqz v4, :cond_0

    .line 12
    .line 13
    move-object v4, v3

    .line 14
    check-cast v4, Ltdd;

    .line 15
    .line 16
    iget v5, v4, Ltdd;->d:I

    .line 17
    .line 18
    const/high16 v6, -0x80000000

    .line 19
    .line 20
    and-int v7, v5, v6

    .line 21
    .line 22
    if-eqz v7, :cond_0

    .line 23
    .line 24
    sub-int/2addr v5, v6

    .line 25
    iput v5, v4, Ltdd;->d:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v4, Ltdd;

    .line 29
    .line 30
    invoke-direct {v4, v0, v3}, Ltdd;-><init>(Ltdf;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    move-object v5, v4

    .line 34
    iget-object v3, v5, Ltdd;->b:Ljava/lang/Object;

    .line 35
    .line 36
    sget-object v6, Lacwf;->a:Lacwf;

    .line 37
    .line 38
    iget v4, v5, Ltdd;->d:I

    .line 39
    .line 40
    const/4 v7, 0x5

    .line 41
    const/4 v8, 0x4

    .line 42
    const/4 v9, 0x2

    .line 43
    const-string v10, "LanguageDownloadManager.kt"

    .line 44
    .line 45
    const-string v11, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadManager"

    .line 46
    .line 47
    const/4 v12, 0x3

    .line 48
    const/4 v13, 0x1

    .line 49
    const/4 v14, 0x0

    .line 50
    const/4 v15, 0x0

    .line 51
    if-eqz v4, :cond_4

    .line 52
    .line 53
    if-eq v4, v13, :cond_3

    .line 54
    .line 55
    if-eq v4, v9, :cond_2

    .line 56
    .line 57
    if-eq v4, v12, :cond_1

    .line 58
    .line 59
    if-eq v4, v8, :cond_1

    .line 60
    .line 61
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 62
    .line 63
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 64
    .line 65
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw v0

    .line 69
    :cond_1
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    return-object v3

    .line 73
    :cond_2
    iget-boolean v1, v5, Ltdd;->a:Z

    .line 74
    .line 75
    iget-object v2, v5, Ltdd;->f:Ltee;

    .line 76
    .line 77
    iget-object v4, v5, Ltdd;->e:Ljava/lang/String;

    .line 78
    .line 79
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    move-object/from16 v16, v4

    .line 83
    .line 84
    move v4, v1

    .line 85
    move-object v1, v3

    .line 86
    move-object v3, v2

    .line 87
    move-object/from16 v2, v16

    .line 88
    .line 89
    goto/16 :goto_3

    .line 90
    .line 91
    :cond_3
    iget-boolean v1, v5, Ltdd;->a:Z

    .line 92
    .line 93
    iget-object v2, v5, Ltdd;->f:Ltee;

    .line 94
    .line 95
    iget-object v4, v5, Ltdd;->e:Ljava/lang/String;

    .line 96
    .line 97
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    move-object/from16 v16, v4

    .line 101
    .line 102
    move v4, v1

    .line 103
    move-object/from16 v1, v16

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_4
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    sget-object v3, Ltdf;->a:Lxhg;

    .line 110
    .line 111
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    const-string v4, "requestLanguageDownload"

    .line 116
    .line 117
    const/16 v8, 0x4e

    .line 118
    .line 119
    invoke-interface {v3, v11, v4, v8, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    check-cast v3, Lxhd;

    .line 124
    .line 125
    const-string v4, "Requesting language download for %s from %s. [SD]"

    .line 126
    .line 127
    invoke-interface {v3, v4, v1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    iget-object v3, v0, Ltdf;->m:Lya;

    .line 131
    .line 132
    const-string v4, "languageTag"

    .line 133
    .line 134
    invoke-static {v1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    const-string v4, "source"

    .line 138
    .line 139
    invoke-static {v2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    sget-object v4, Lsni;->aq:Lsni;

    .line 143
    .line 144
    invoke-static {v2}, Lya;->v(Ltee;)Lxst;

    .line 145
    .line 146
    .line 147
    move-result-object v8

    .line 148
    new-array v12, v9, [Ljava/lang/Object;

    .line 149
    .line 150
    aput-object v1, v12, v14

    .line 151
    .line 152
    aput-object v8, v12, v13

    .line 153
    .line 154
    iget-object v3, v3, Lya;->a:Ljava/lang/Object;

    .line 155
    .line 156
    invoke-interface {v3, v4, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    iget-object v3, v0, Ltdf;->d:Ltds;

    .line 160
    .line 161
    iput-object v1, v5, Ltdd;->e:Ljava/lang/String;

    .line 162
    .line 163
    iput-object v2, v5, Ltdd;->f:Ltee;

    .line 164
    .line 165
    move/from16 v4, p3

    .line 166
    .line 167
    iput-boolean v4, v5, Ltdd;->a:Z

    .line 168
    .line 169
    iput v13, v5, Ltdd;->d:I

    .line 170
    .line 171
    invoke-virtual {v3, v1, v5}, Ltds;->d(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v3

    .line 175
    if-eq v3, v6, :cond_a

    .line 176
    .line 177
    :goto_1
    iput-object v1, v5, Ltdd;->e:Ljava/lang/String;

    .line 178
    .line 179
    iput-object v2, v5, Ltdd;->f:Ltee;

    .line 180
    .line 181
    iput-boolean v4, v5, Ltdd;->a:Z

    .line 182
    .line 183
    iput v9, v5, Ltdd;->d:I

    .line 184
    .line 185
    iget-object v3, v0, Ltdf;->g:Ltjc;

    .line 186
    .line 187
    invoke-virtual {v3}, Ltjc;->d()Lkxe;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    invoke-virtual {v3}, Lkxe;->ordinal()I

    .line 192
    .line 193
    .line 194
    move-result v3

    .line 195
    if-eq v3, v7, :cond_5

    .line 196
    .line 197
    move-object v3, v15

    .line 198
    goto :goto_2

    .line 199
    :cond_5
    iget-object v3, v0, Ltdf;->f:Ltit;

    .line 200
    .line 201
    sget-object v8, Ltit;->a:Lxhg;

    .line 202
    .line 203
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object v8

    .line 207
    check-cast v8, Lxhd;

    .line 208
    .line 209
    const/16 v9, 0x2f

    .line 210
    .line 211
    const-string v12, "SbgLanguagePackManager.java"

    .line 212
    .line 213
    const-string v13, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgLanguagePackManager"

    .line 214
    .line 215
    const-string v7, "requestLanguagePackDownload"

    .line 216
    .line 217
    invoke-interface {v8, v13, v7, v9, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 218
    .line 219
    .line 220
    move-result-object v7

    .line 221
    check-cast v7, Lxhd;

    .line 222
    .line 223
    const-string v8, "requestLanguagePackDownload(): locale %s [SD]"

    .line 224
    .line 225
    invoke-interface {v7, v8, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 226
    .line 227
    .line 228
    new-instance v7, Lpx;

    .line 229
    .line 230
    const/16 v8, 0x11

    .line 231
    .line 232
    invoke-direct {v7, v3, v1, v8, v15}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 233
    .line 234
    .line 235
    invoke-static {v7}, Lbou;->C(Lbdk;)Lycb;

    .line 236
    .line 237
    .line 238
    move-result-object v7

    .line 239
    new-instance v8, Ltir;

    .line 240
    .line 241
    invoke-direct {v8, v14}, Ltir;-><init>(I)V

    .line 242
    .line 243
    .line 244
    const-class v9, Ljava/lang/Throwable;

    .line 245
    .line 246
    iget-object v3, v3, Ltit;->c:Ljava/util/concurrent/Executor;

    .line 247
    .line 248
    invoke-static {v7, v9, v8, v3}, Lxzi;->g(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 249
    .line 250
    .line 251
    move-result-object v3

    .line 252
    invoke-static {v3, v5}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v3

    .line 256
    if-eq v3, v6, :cond_6

    .line 257
    .line 258
    check-cast v3, Laekn;

    .line 259
    .line 260
    :cond_6
    :goto_2
    if-eq v3, v6, :cond_a

    .line 261
    .line 262
    move-object/from16 v16, v2

    .line 263
    .line 264
    move-object v2, v1

    .line 265
    move-object v1, v3

    .line 266
    move-object/from16 v3, v16

    .line 267
    .line 268
    :goto_3
    iget-object v7, v0, Ltdf;->h:Ladci;

    .line 269
    .line 270
    check-cast v1, Laekn;

    .line 271
    .line 272
    new-instance v8, Lsfz;

    .line 273
    .line 274
    const/4 v9, 0x5

    .line 275
    invoke-direct {v8, v0, v15, v9}, Lsfz;-><init>(Ltdf;Lacvx;I)V

    .line 276
    .line 277
    .line 278
    const/4 v9, 0x3

    .line 279
    invoke-static {v7, v15, v14, v8, v9}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 280
    .line 281
    .line 282
    if-eqz v1, :cond_7

    .line 283
    .line 284
    iget v7, v1, Laekn;->a:I

    .line 285
    .line 286
    goto :goto_4

    .line 287
    :cond_7
    move v7, v14

    .line 288
    :goto_4
    if-nez v7, :cond_8

    .line 289
    .line 290
    sget-object v1, Ltdf;->a:Lxhg;

    .line 291
    .line 292
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 293
    .line 294
    .line 295
    move-result-object v1

    .line 296
    const-string v4, "handleInitialInstallStateNull"

    .line 297
    .line 298
    const/16 v5, 0x74

    .line 299
    .line 300
    invoke-interface {v1, v11, v4, v5, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    check-cast v1, Lxhd;

    .line 305
    .line 306
    const-string v4, "Failed to trigger language download for %s. [SD]"

    .line 307
    .line 308
    invoke-interface {v1, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 309
    .line 310
    .line 311
    iget-object v0, v0, Ltdf;->m:Lya;

    .line 312
    .line 313
    sget-object v1, Lkyw;->g:Lkyw;

    .line 314
    .line 315
    invoke-virtual {v0, v2, v1, v3}, Lya;->u(Ljava/lang/String;Lkyw;Ltee;)V

    .line 316
    .line 317
    .line 318
    goto :goto_6

    .line 319
    :cond_8
    add-int/lit8 v7, v7, -0x1

    .line 320
    .line 321
    if-eqz v7, :cond_c

    .line 322
    .line 323
    const/4 v8, 0x1

    .line 324
    if-eq v7, v8, :cond_b

    .line 325
    .line 326
    const/4 v9, 0x3

    .line 327
    if-eq v7, v9, :cond_9

    .line 328
    .line 329
    iput-object v15, v5, Ltdd;->e:Ljava/lang/String;

    .line 330
    .line 331
    iput-object v15, v5, Ltdd;->f:Ltee;

    .line 332
    .line 333
    const/4 v7, 0x4

    .line 334
    iput v7, v5, Ltdd;->d:I

    .line 335
    .line 336
    invoke-virtual/range {v0 .. v5}, Ltdf;->d(Laekn;Ljava/lang/String;Ltee;ZLacvx;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    if-ne v3, v6, :cond_d

    .line 341
    .line 342
    goto :goto_5

    .line 343
    :cond_9
    iput-object v15, v5, Ltdd;->e:Ljava/lang/String;

    .line 344
    .line 345
    iput-object v15, v5, Ltdd;->f:Ltee;

    .line 346
    .line 347
    iput v9, v5, Ltdd;->d:I

    .line 348
    .line 349
    invoke-virtual {v0, v2, v3, v5}, Ltdf;->a(Ljava/lang/String;Ltee;Lacvx;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v3

    .line 353
    if-ne v3, v6, :cond_d

    .line 354
    .line 355
    :cond_a
    :goto_5
    move-object v3, v6

    .line 356
    goto :goto_8

    .line 357
    :cond_b
    sget-object v1, Ltdf;->a:Lxhg;

    .line 358
    .line 359
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 360
    .line 361
    .line 362
    move-result-object v1

    .line 363
    const-string v4, "handleLanguageStillAvailableNotPendingOrInstalled"

    .line 364
    .line 365
    const/16 v5, 0x94

    .line 366
    .line 367
    invoke-interface {v1, v11, v4, v5, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 368
    .line 369
    .line 370
    move-result-object v1

    .line 371
    check-cast v1, Lxhd;

    .line 372
    .line 373
    const-string v4, "Triggered language download for %s but user didn\'t confirm. [SD]"

    .line 374
    .line 375
    invoke-interface {v1, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 376
    .line 377
    .line 378
    iget-object v0, v0, Ltdf;->m:Lya;

    .line 379
    .line 380
    sget-object v1, Lkyw;->d:Lkyw;

    .line 381
    .line 382
    invoke-virtual {v0, v2, v1, v3}, Lya;->u(Ljava/lang/String;Lkyw;Ltee;)V

    .line 383
    .line 384
    .line 385
    move v13, v8

    .line 386
    goto :goto_7

    .line 387
    :cond_c
    sget-object v1, Ltdf;->a:Lxhg;

    .line 388
    .line 389
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 390
    .line 391
    .line 392
    move-result-object v1

    .line 393
    const-string v4, "handleLanguageUnsupported"

    .line 394
    .line 395
    const/16 v5, 0x82

    .line 396
    .line 397
    invoke-interface {v1, v11, v4, v5, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 398
    .line 399
    .line 400
    move-result-object v1

    .line 401
    check-cast v1, Lxhd;

    .line 402
    .line 403
    const-string v4, "Tried to trigger language download for unsupported language %s. [SD]"

    .line 404
    .line 405
    invoke-interface {v1, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    iget-object v0, v0, Ltdf;->m:Lya;

    .line 409
    .line 410
    sget-object v1, Lkyw;->f:Lkyw;

    .line 411
    .line 412
    invoke-virtual {v0, v2, v1, v3}, Lya;->u(Ljava/lang/String;Lkyw;Ltee;)V

    .line 413
    .line 414
    .line 415
    :goto_6
    move v13, v14

    .line 416
    :goto_7
    invoke-static {v13}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 417
    .line 418
    .line 419
    move-result-object v3

    .line 420
    :cond_d
    :goto_8
    return-object v3
.end method

.method public final d(Laekn;Ljava/lang/String;Ltee;ZLacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    move-object/from16 v0, p5

    .line 2
    .line 3
    instance-of v2, v0, Ltda;

    .line 4
    .line 5
    if-eqz v2, :cond_0

    .line 6
    .line 7
    move-object v2, v0

    .line 8
    check-cast v2, Ltda;

    .line 9
    .line 10
    iget v4, v2, Ltda;->c:I

    .line 11
    .line 12
    const/high16 v5, -0x80000000

    .line 13
    .line 14
    and-int v6, v4, v5

    .line 15
    .line 16
    if-eqz v6, :cond_0

    .line 17
    .line 18
    sub-int/2addr v4, v5

    .line 19
    iput v4, v2, Ltda;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v2, Ltda;

    .line 23
    .line 24
    invoke-direct {v2, p0, v0}, Ltda;-><init>(Ltdf;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    move-object v7, v2

    .line 28
    iget-object v0, v7, Ltda;->a:Ljava/lang/Object;

    .line 29
    .line 30
    sget-object v8, Lacwf;->a:Lacwf;

    .line 31
    .line 32
    iget v2, v7, Ltda;->c:I

    .line 33
    .line 34
    const/4 v9, 0x1

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    if-ne v2, v9, :cond_1

    .line 38
    .line 39
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_1

    .line 43
    .line 44
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 47
    .line 48
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw v0

    .line 52
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    sget-object v0, Ltdf;->a:Lxhg;

    .line 56
    .line 57
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const/16 v2, 0xc1

    .line 62
    .line 63
    const-string v4, "LanguageDownloadManager.kt"

    .line 64
    .line 65
    const-string v5, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadManager"

    .line 66
    .line 67
    const-string v6, "handleDownloadStarted"

    .line 68
    .line 69
    invoke-interface {v0, v5, v6, v2, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Lxhd;

    .line 74
    .line 75
    const-string v2, "Language download for %s has started. [SD]"

    .line 76
    .line 77
    invoke-interface {v0, v2, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    iget-object v0, p0, Ltdf;->m:Lya;

    .line 81
    .line 82
    const-string v2, "languageTag"

    .line 83
    .line 84
    invoke-static {p2, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    const-string v2, "source"

    .line 88
    .line 89
    invoke-static {p3, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    sget-object v2, Lsni;->ar:Lsni;

    .line 93
    .line 94
    invoke-static {p3}, Lya;->v(Ltee;)Lxst;

    .line 95
    .line 96
    .line 97
    move-result-object v5

    .line 98
    const/4 v6, 0x2

    .line 99
    new-array v6, v6, [Ljava/lang/Object;

    .line 100
    .line 101
    const/4 v10, 0x0

    .line 102
    aput-object p2, v6, v10

    .line 103
    .line 104
    aput-object v5, v6, v9

    .line 105
    .line 106
    iget-object v0, v0, Lya;->a:Ljava/lang/Object;

    .line 107
    .line 108
    invoke-interface {v0, v2, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    if-eqz p4, :cond_3

    .line 112
    .line 113
    iget-object v10, p0, Ltdf;->j:Lacwc;

    .line 114
    .line 115
    new-instance v0, Ldcs;

    .line 116
    .line 117
    const/4 v5, 0x0

    .line 118
    const/4 v6, 0x7

    .line 119
    move-object v1, p0

    .line 120
    move-object v2, p1

    .line 121
    move-object v3, p2

    .line 122
    move-object v4, p3

    .line 123
    invoke-direct/range {v0 .. v6}, Ldcs;-><init>(Ltdf;Laekn;Ljava/lang/String;Ltee;Lacvx;I)V

    .line 124
    .line 125
    .line 126
    iput v9, v7, Ltda;->c:I

    .line 127
    .line 128
    invoke-static {v10, v0, v7}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    if-ne v0, v8, :cond_4

    .line 133
    .line 134
    goto :goto_2

    .line 135
    :cond_3
    iget-object v8, p0, Ltdf;->i:Ladci;

    .line 136
    .line 137
    new-instance v0, Ldcs;

    .line 138
    .line 139
    const/16 v6, 0x8

    .line 140
    .line 141
    const/4 v7, 0x0

    .line 142
    const/4 v5, 0x0

    .line 143
    move-object v1, p0

    .line 144
    move-object v2, p1

    .line 145
    move-object v3, p2

    .line 146
    move-object v4, p3

    .line 147
    invoke-direct/range {v0 .. v7}, Ldcs;-><init>(Ltdf;Laekn;Ljava/lang/String;Ltee;Lacvx;I[B)V

    .line 148
    .line 149
    .line 150
    const/4 v1, 0x3

    .line 151
    const/4 v2, 0x0

    .line 152
    invoke-static {v8, v2, v10, v0, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 153
    .line 154
    .line 155
    :cond_4
    :goto_1
    sget-object v8, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 156
    .line 157
    :goto_2
    return-object v8
.end method

.method public final e(Laekn;Ljava/lang/String;Ltee;Lacvx;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p4

    .line 4
    .line 5
    instance-of v2, v0, Ltde;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v0

    .line 10
    check-cast v2, Ltde;

    .line 11
    .line 12
    iget v3, v2, Ltde;->d:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Ltde;->d:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Ltde;

    .line 25
    .line 26
    invoke-direct {v2, v1, v0}, Ltde;-><init>(Ltdf;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    iget-object v0, v2, Ltde;->b:Ljava/lang/Object;

    .line 30
    .line 31
    sget-object v3, Lacwf;->a:Lacwf;

    .line 32
    .line 33
    iget v4, v2, Ltde;->d:I

    .line 34
    .line 35
    const-string v5, "waitForDownloadCompletion"

    .line 36
    .line 37
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadManager"

    .line 38
    .line 39
    const/4 v8, 0x3

    .line 40
    const/4 v9, 0x2

    .line 41
    const/4 v10, 0x1

    .line 42
    const/4 v11, 0x0

    .line 43
    const-string v12, "LanguageDownloadManager.kt"

    .line 44
    .line 45
    if-eqz v4, :cond_4

    .line 46
    .line 47
    if-eq v4, v10, :cond_3

    .line 48
    .line 49
    if-eq v4, v9, :cond_2

    .line 50
    .line 51
    if-ne v4, v8, :cond_1

    .line 52
    .line 53
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    goto/16 :goto_6

    .line 57
    .line 58
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 59
    .line 60
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 61
    .line 62
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw v0

    .line 66
    :cond_2
    iget-object v4, v2, Ltde;->f:Ltee;

    .line 67
    .line 68
    iget-object v5, v2, Ltde;->e:Ljava/lang/String;

    .line 69
    .line 70
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    const/16 p4, 0x0

    .line 74
    .line 75
    goto/16 :goto_4

    .line 76
    .line 77
    :cond_3
    iget v4, v2, Ltde;->a:I

    .line 78
    .line 79
    iget-object v13, v2, Ltde;->g:Ltcz;

    .line 80
    .line 81
    iget-object v14, v2, Ltde;->f:Ltee;

    .line 82
    .line 83
    iget-object v15, v2, Ltde;->e:Ljava/lang/String;

    .line 84
    .line 85
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 86
    .line 87
    .line 88
    const/16 p4, 0x0

    .line 89
    .line 90
    goto :goto_2

    .line 91
    :cond_4
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    new-instance v13, Ltcz;

    .line 95
    .line 96
    invoke-direct {v13}, Landroid/net/ConnectivityManager$NetworkCallback;-><init>()V

    .line 97
    .line 98
    .line 99
    :try_start_1
    iget-object v0, v1, Ltdf;->k:Landroid/net/ConnectivityManager;

    .line 100
    .line 101
    invoke-static {v0, v13}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/net/ConnectivityManager;Landroid/net/ConnectivityManager$NetworkCallback;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 102
    .line 103
    .line 104
    move v4, v10

    .line 105
    goto :goto_1

    .line 106
    :catch_0
    move-exception v0

    .line 107
    sget-object v4, Ltdf;->a:Lxhg;

    .line 108
    .line 109
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v4

    .line 113
    check-cast v4, Lxhd;

    .line 114
    .line 115
    invoke-interface {v4, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    const/16 v4, 0xe2

    .line 120
    .line 121
    invoke-interface {v0, v6, v5, v4, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    check-cast v0, Lxhd;

    .line 126
    .line 127
    const-string v4, "Failed to register network callback for language download manager. [SD]"

    .line 128
    .line 129
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    const/4 v4, 0x0

    .line 133
    :goto_1
    :try_start_2
    sget-object v0, Ltdf;->b:Lj$/time/Duration;

    .line 134
    .line 135
    invoke-virtual {v0}, Lj$/time/Duration;->getSeconds()J

    .line 136
    .line 137
    .line 138
    move-result-wide v14

    .line 139
    const/16 p4, 0x0

    .line 140
    .line 141
    sget-object v7, Ladbc;->d:Ladbc;

    .line 142
    .line 143
    invoke-static {v14, v15, v7}, Lacyo;->N(JLadbc;)J

    .line 144
    .line 145
    .line 146
    move-result-wide v14

    .line 147
    invoke-virtual {v0}, Lj$/time/Duration;->getNano()I

    .line 148
    .line 149
    .line 150
    move-result v0

    .line 151
    sget-object v7, Ladbc;->a:Ladbc;

    .line 152
    .line 153
    invoke-static {v0, v7}, Lacyo;->M(ILadbc;)J

    .line 154
    .line 155
    .line 156
    move-result-wide v8

    .line 157
    invoke-static {v14, v15, v8, v9}, Ladba;->g(JJ)J

    .line 158
    .line 159
    .line 160
    move-result-wide v7

    .line 161
    new-instance v0, Lsfz;

    .line 162
    .line 163
    const/4 v9, 0x6

    .line 164
    move-object/from16 v14, p1

    .line 165
    .line 166
    invoke-direct {v0, v14, v11, v9}, Lsfz;-><init>(Laekn;Lacvx;I)V

    .line 167
    .line 168
    .line 169
    move-object/from16 v9, p2

    .line 170
    .line 171
    iput-object v9, v2, Ltde;->e:Ljava/lang/String;

    .line 172
    .line 173
    move-object/from16 v14, p3

    .line 174
    .line 175
    iput-object v14, v2, Ltde;->f:Ltee;

    .line 176
    .line 177
    iput-object v13, v2, Ltde;->g:Ltcz;

    .line 178
    .line 179
    iput v4, v2, Ltde;->a:I

    .line 180
    .line 181
    iput v10, v2, Ltde;->d:I

    .line 182
    .line 183
    invoke-static {v7, v8, v0, v2}, Lzyx;->h(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    if-eq v0, v3, :cond_9

    .line 188
    .line 189
    move-object v15, v9

    .line 190
    :goto_2
    check-cast v0, Ljava/lang/Boolean;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 191
    .line 192
    if-eqz v4, :cond_5

    .line 193
    .line 194
    iget-object v4, v1, Ltdf;->k:Landroid/net/ConnectivityManager;

    .line 195
    .line 196
    invoke-virtual {v4, v13}, Landroid/net/ConnectivityManager;->unregisterNetworkCallback(Landroid/net/ConnectivityManager$NetworkCallback;)V

    .line 197
    .line 198
    .line 199
    :cond_5
    sget-object v4, Ltdf;->a:Lxhg;

    .line 200
    .line 201
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object v4

    .line 205
    const/16 v7, 0xf2

    .line 206
    .line 207
    invoke-interface {v4, v6, v5, v7, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object v4

    .line 211
    check-cast v4, Lxhd;

    .line 212
    .line 213
    if-eqz v0, :cond_6

    .line 214
    .line 215
    sget-object v5, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 216
    .line 217
    invoke-static {v0, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 218
    .line 219
    .line 220
    move-result v5

    .line 221
    new-instance v6, Luuh;

    .line 222
    .line 223
    invoke-direct {v6, v5}, Luuh;-><init>(Z)V

    .line 224
    .line 225
    .line 226
    goto :goto_3

    .line 227
    :cond_6
    new-instance v6, Luuk;

    .line 228
    .line 229
    const-string v5, "null"

    .line 230
    .line 231
    invoke-direct {v6, v5}, Luuk;-><init>(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    :goto_3
    const-string v5, "Language download for %s has finished with success=%s. [SD]"

    .line 235
    .line 236
    invoke-interface {v4, v5, v15, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 240
    .line 241
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    move-result v0

    .line 245
    if-eqz v0, :cond_7

    .line 246
    .line 247
    iget-object v0, v1, Ltdf;->d:Ltds;

    .line 248
    .line 249
    iput-object v15, v2, Ltde;->e:Ljava/lang/String;

    .line 250
    .line 251
    iput-object v14, v2, Ltde;->f:Ltee;

    .line 252
    .line 253
    iput-object v11, v2, Ltde;->g:Ltcz;

    .line 254
    .line 255
    const/4 v4, 0x2

    .line 256
    iput v4, v2, Ltde;->d:I

    .line 257
    .line 258
    invoke-virtual {v0, v15, v2}, Ltds;->e(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    if-eq v0, v3, :cond_9

    .line 263
    .line 264
    move-object v4, v14

    .line 265
    move-object v5, v15

    .line 266
    :goto_4
    sget-object v0, Lkyw;->b:Lkyw;

    .line 267
    .line 268
    move-object v14, v4

    .line 269
    move-object v15, v5

    .line 270
    goto :goto_5

    .line 271
    :cond_7
    iget-boolean v0, v13, Ltcz;->a:Z

    .line 272
    .line 273
    if-eqz v0, :cond_8

    .line 274
    .line 275
    sget-object v0, Lkyw;->h:Lkyw;

    .line 276
    .line 277
    goto :goto_5

    .line 278
    :cond_8
    sget-object v0, Lkyw;->c:Lkyw;

    .line 279
    .line 280
    :goto_5
    iget-object v4, v1, Ltdf;->m:Lya;

    .line 281
    .line 282
    const-string v5, "languageTag"

    .line 283
    .line 284
    invoke-static {v15, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    const-string v5, "source"

    .line 288
    .line 289
    invoke-static {v14, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    sget-object v5, Lsni;->at:Lsni;

    .line 293
    .line 294
    invoke-static {v14}, Lya;->v(Ltee;)Lxst;

    .line 295
    .line 296
    .line 297
    move-result-object v6

    .line 298
    const/4 v7, 0x3

    .line 299
    new-array v8, v7, [Ljava/lang/Object;

    .line 300
    .line 301
    aput-object v15, v8, p4

    .line 302
    .line 303
    aput-object v0, v8, v10

    .line 304
    .line 305
    const/16 v16, 0x2

    .line 306
    .line 307
    aput-object v6, v8, v16

    .line 308
    .line 309
    iget-object v0, v4, Lya;->a:Ljava/lang/Object;

    .line 310
    .line 311
    invoke-interface {v0, v5, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 312
    .line 313
    .line 314
    iput-object v11, v2, Ltde;->e:Ljava/lang/String;

    .line 315
    .line 316
    iput-object v11, v2, Ltde;->f:Ltee;

    .line 317
    .line 318
    iput-object v11, v2, Ltde;->g:Ltcz;

    .line 319
    .line 320
    iput v7, v2, Ltde;->d:I

    .line 321
    .line 322
    invoke-virtual {v1, v2}, Ltdf;->b(Lacvx;)Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    if-eq v0, v3, :cond_9

    .line 327
    .line 328
    :goto_6
    sget-object v3, Lactx;->a:Lactx;

    .line 329
    .line 330
    :cond_9
    return-object v3

    .line 331
    :catchall_0
    move-exception v0

    .line 332
    if-eqz v4, :cond_a

    .line 333
    .line 334
    iget-object v1, v1, Ltdf;->k:Landroid/net/ConnectivityManager;

    .line 335
    .line 336
    invoke-virtual {v1, v13}, Landroid/net/ConnectivityManager;->unregisterNetworkCallback(Landroid/net/ConnectivityManager$NetworkCallback;)V

    .line 337
    .line 338
    .line 339
    :cond_a
    throw v0
.end method
