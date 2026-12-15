.class public final Lodt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomg;


# static fields
.field public static final a:Lxhg;

.field public static volatile b:Lodt;

.field private static final e:[I

.field private static final f:[I


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lnja;

.field private final g:Ljava/util/Map;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/data/BundledEmojiListLoader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lodt;->a:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0xa

    .line 10
    .line 11
    new-array v1, v0, [I

    .line 12
    .line 13
    fill-array-data v1, :array_0

    .line 14
    .line 15
    .line 16
    sput-object v1, Lodt;->e:[I

    .line 17
    .line 18
    new-array v0, v0, [I

    .line 19
    .line 20
    fill-array-data v0, :array_1

    .line 21
    .line 22
    .line 23
    sput-object v0, Lodt;->f:[I

    .line 24
    .line 25
    return-void

    .line 26
    nop

    .line 27
    :array_0
    .array-data 4
        0x7f1402e8
        0x7f1402d9
        0x7f1402e5
        0x7f1402d6
        0x7f1402df
        0x7f1402ee
        0x7f1402d3
        0x7f1402e2
        0x7f1402eb
        0x7f1402dc
    .end array-data

    .line 28
    .line 29
    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    .line 47
    .line 48
    .line 49
    .line 50
    .line 51
    :array_1
    .array-data 4
        0x7f1402e9
        0x7f1402db
        0x7f1402e7
        0x7f1402d8
        0x7f1402e1
        0x7f1402f0
        0x7f1402d5
        0x7f1402e4
        0x7f1402ed
        0x7f1402de
    .end array-data
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazo;

    .line 5
    .line 6
    invoke-direct {v0}, Lazo;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lodt;->g:Ljava/util/Map;

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lodt;->c:Landroid/content/Context;

    .line 16
    .line 17
    new-instance v0, Lnja;

    .line 18
    .line 19
    invoke-static {p1}, Lniy;->g(Landroid/content/Context;)V

    .line 20
    .line 21
    .line 22
    sget v1, Lslw;->a:I

    .line 23
    .line 24
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    move-object v1, p1

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    :goto_0
    if-nez v1, :cond_1

    .line 37
    .line 38
    move-object v1, p1

    .line 39
    :cond_1
    sget-object v2, Lniy;->a:Lnik;

    .line 40
    .line 41
    new-instance v3, Lkrq;

    .line 42
    .line 43
    const/4 v4, 0x2

    .line 44
    invoke-direct {v3, p1, v4}, Lkrq;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Lniw;

    .line 52
    .line 53
    new-instance v2, Lniv;

    .line 54
    .line 55
    const-string v3, "BundledEmojiListLoader"

    .line 56
    .line 57
    invoke-direct {v2, v1, v3, p1}, Lniv;-><init>(Landroid/content/Context;Ljava/lang/String;Lniw;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2}, Lniv;->c()V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v2}, Lniv;->b()V

    .line 64
    .line 65
    .line 66
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    new-instance p1, Lipx;

    .line 70
    .line 71
    const/16 v1, 0xb

    .line 72
    .line 73
    invoke-direct {p1, v2, v1}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    new-instance v1, Lods;

    .line 77
    .line 78
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 79
    .line 80
    .line 81
    invoke-direct {v0, p1, v1}, Lnja;-><init>(Ljava/util/function/Supplier;Lnjb;)V

    .line 82
    .line 83
    .line 84
    iput-object v0, p0, Lodt;->d:Lnja;

    .line 85
    .line 86
    return-void
.end method

.method public static a(Z)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    const p0, 0x7f1402e9

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const p0, 0x7f1402e8

    .line 8
    .line 9
    .line 10
    :goto_0
    return p0
.end method

.method public static b(Landroid/content/Context;)Lodt;
    .locals 2

    .line 1
    sget-object v0, Lodt;->b:Lodt;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lodt;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lodt;->b:Lodt;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lodt;

    .line 13
    .line 14
    invoke-direct {v0, p0}, Lodt;-><init>(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    sget-object p0, Lohu;->c:Lomh;

    .line 18
    .line 19
    invoke-interface {p0, v0}, Lomh;->i(Lomf;)V

    .line 20
    .line 21
    .line 22
    sput-object v0, Lodt;->b:Lodt;

    .line 23
    .line 24
    :cond_0
    monitor-exit v1

    .line 25
    goto :goto_1

    .line 26
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    throw p0

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    :goto_1
    return-object v0
.end method

.method static c(Ljava/io/InputStream;)Lwyx;
    .locals 7

    .line 1
    new-instance v0, Ljava/io/BufferedReader;

    .line 2
    .line 3
    new-instance v1, Ljava/io/InputStreamReader;

    .line 4
    .line 5
    sget-object v2, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 6
    .line 7
    invoke-direct {v1, p0, v2}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;Ljava/nio/charset/Charset;)V

    .line 8
    .line 9
    .line 10
    invoke-direct {v0, v1}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V

    .line 11
    .line 12
    .line 13
    :try_start_0
    new-instance p0, Lwqb;

    .line 14
    .line 15
    const/16 v1, 0x2c

    .line 16
    .line 17
    invoke-direct {p0, v1}, Lwqb;-><init>(C)V

    .line 18
    .line 19
    .line 20
    new-instance v1, Lwsg;

    .line 21
    .line 22
    new-instance v2, Lwsa;

    .line 23
    .line 24
    const/4 v3, 0x1

    .line 25
    invoke-direct {v2, p0, v3}, Lwsa;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    invoke-direct {v1, v2}, Lwsg;-><init>(Lwsf;)V

    .line 29
    .line 30
    .line 31
    new-instance p0, Lwys;

    .line 32
    .line 33
    const/4 v2, 0x4

    .line 34
    invoke-direct {p0, v2}, Lwym;-><init>(I)V

    .line 35
    .line 36
    .line 37
    :goto_0
    invoke-virtual {v0}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    if-eqz v2, :cond_3

    .line 42
    .line 43
    invoke-virtual {v1, v2}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    const/4 v5, 0x0

    .line 52
    if-eqz v4, :cond_1

    .line 53
    .line 54
    const/4 v6, 0x0

    .line 55
    if-eq v4, v3, :cond_0

    .line 56
    .line 57
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    check-cast v4, Ljava/lang/String;

    .line 62
    .line 63
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 64
    .line 65
    .line 66
    move-result v5

    .line 67
    invoke-interface {v2, v3, v5}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    new-instance v5, Loea;

    .line 76
    .line 77
    invoke-direct {v5, v4, v2}, Loea;-><init>(Ljava/lang/String;Lwyx;)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_0
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    check-cast v2, Ljava/lang/String;

    .line 86
    .line 87
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 88
    .line 89
    .line 90
    move-result v4

    .line 91
    if-nez v4, :cond_1

    .line 92
    .line 93
    new-instance v5, Loea;

    .line 94
    .line 95
    sget-object v4, Lxed;->a:Lwyx;

    .line 96
    .line 97
    invoke-direct {v5, v2, v4}, Loea;-><init>(Ljava/lang/String;Lwyx;)V

    .line 98
    .line 99
    .line 100
    :cond_1
    :goto_1
    if-eqz v5, :cond_2

    .line 101
    .line 102
    invoke-virtual {p0, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    :cond_2
    goto :goto_0

    .line 106
    :cond_3
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 107
    .line 108
    .line 109
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 110
    invoke-virtual {v0}, Ljava/io/BufferedReader;->close()V

    .line 111
    .line 112
    .line 113
    return-object p0

    .line 114
    :catchall_0
    move-exception p0

    .line 115
    :try_start_1
    invoke-virtual {v0}, Ljava/io/BufferedReader;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 116
    .line 117
    .line 118
    goto :goto_2

    .line 119
    :catchall_1
    move-exception v0

    .line 120
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 121
    .line 122
    .line 123
    :goto_2
    throw p0
.end method

.method public static e(Z)[I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    sget-object p0, Lodt;->f:[I

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    sget-object p0, Lodt;->e:[I

    .line 7
    .line 8
    return-object p0
.end method


# virtual methods
.method public final declared-synchronized d(Lyce;Lohs;)Lycb;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v5, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    monitor-enter p0

    .line 8
    :try_start_0
    iget-object v0, v1, Lodt;->g:Ljava/util/Map;

    .line 9
    .line 10
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lycb;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Lycb;->isCancelled()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-eqz v2, :cond_3

    .line 23
    .line 24
    :cond_0
    const-string v0, "BundledEmojiListLoader.load"

    .line 25
    .line 26
    invoke-static {v0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 31
    .line 32
    .line 33
    :try_start_1
    new-instance v6, Lwys;

    .line 34
    .line 35
    const/4 v7, 0x4

    .line 36
    invoke-direct {v6, v7}, Lwym;-><init>(I)V

    .line 37
    .line 38
    .line 39
    iget-object v0, v1, Lodt;->c:Landroid/content/Context;

    .line 40
    .line 41
    invoke-static {}, Lodx;->a()I

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    invoke-static {v0, v2}, Lodx;->c(Landroid/content/Context;I)Ljava/util/List;

    .line 46
    .line 47
    .line 48
    move-result-object v8

    .line 49
    sget-object v0, Lxed;->a:Lwyx;

    .line 50
    .line 51
    if-nez v0, :cond_1

    .line 52
    .line 53
    sget-object v0, Lybx;->a:Lycb;

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    new-instance v2, Lybx;

    .line 57
    .line 58
    invoke-direct {v2, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    move-object v0, v2

    .line 62
    :goto_0
    invoke-virtual {v6, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    const/4 v10, 0x0

    .line 66
    :goto_1
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    const/4 v2, 0x1

    .line 71
    if-ge v10, v0, :cond_2

    .line 72
    .line 73
    invoke-interface {v8, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    check-cast v0, Ljava/lang/Integer;

    .line 78
    .line 79
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    const-string v4, "BundledEmojiListLoader.loadFromFile"

    .line 84
    .line 85
    invoke-static {v4}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v4

    .line 89
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 90
    .line 91
    .line 92
    :try_start_2
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 93
    .line 94
    const-string v11, "emoji.v2.%d.%s.%d.%d"

    .line 95
    .line 96
    sget-object v12, Lohu;->c:Lomh;

    .line 97
    .line 98
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v12

    .line 102
    check-cast v12, Ljava/lang/String;

    .line 103
    .line 104
    invoke-virtual {v12}, Ljava/lang/String;->hashCode()I

    .line 105
    .line 106
    .line 107
    move-result v12

    .line 108
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object v12

    .line 112
    invoke-virtual {v3}, Lohs;->hashCode()I

    .line 113
    .line 114
    .line 115
    move-result v13

    .line 116
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object v13

    .line 120
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 121
    .line 122
    .line 123
    move-result-object v14

    .line 124
    invoke-static {}, Loia;->a()Loia;

    .line 125
    .line 126
    .line 127
    const-string v15, "\ud83e\udd71"

    .line 128
    .line 129
    sget-object v16, Loia;->d:Ljava/lang/ThreadLocal;

    .line 130
    .line 131
    invoke-virtual/range {v16 .. v16}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v16

    .line 135
    const/16 v17, 0x0

    .line 136
    .line 137
    move-object/from16 v9, v16

    .line 138
    .line 139
    check-cast v9, Lohx;

    .line 140
    .line 141
    invoke-static {v9, v15, v3}, Loia;->b(Lohx;Ljava/lang/String;Lohs;)Z

    .line 142
    .line 143
    .line 144
    move-result v9

    .line 145
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 146
    .line 147
    .line 148
    move-result-object v9

    .line 149
    new-array v15, v7, [Ljava/lang/Object;

    .line 150
    .line 151
    aput-object v12, v15, v17

    .line 152
    .line 153
    aput-object v13, v15, v2

    .line 154
    .line 155
    const/4 v2, 0x2

    .line 156
    aput-object v14, v15, v2

    .line 157
    .line 158
    const/4 v2, 0x3

    .line 159
    aput-object v9, v15, v2

    .line 160
    .line 161
    invoke-static {v4, v11, v15}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    iget-object v2, v1, Lodt;->d:Lnja;

    .line 166
    .line 167
    invoke-virtual {v2, v4, v5}, Lnja;->b(Ljava/lang/String;Lyce;)Lycb;

    .line 168
    .line 169
    .line 170
    move-result-object v9

    .line 171
    move v2, v0

    .line 172
    new-instance v0, Lodr;

    .line 173
    .line 174
    invoke-direct/range {v0 .. v5}, Lodr;-><init>(Lodt;ILohs;Ljava/lang/String;Lyce;)V

    .line 175
    .line 176
    .line 177
    sget v2, Lyab;->c:I

    .line 178
    .line 179
    new-instance v2, Lyaa;

    .line 180
    .line 181
    invoke-direct {v2, v9, v0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 182
    .line 183
    .line 184
    invoke-static {v5, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    invoke-interface {v9, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 189
    .line 190
    .line 191
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 192
    .line 193
    .line 194
    invoke-virtual {v6, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 195
    .line 196
    .line 197
    add-int/lit8 v10, v10, 0x1

    .line 198
    .line 199
    goto/16 :goto_1

    .line 200
    .line 201
    :catchall_0
    move-exception v0

    .line 202
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 203
    .line 204
    .line 205
    throw v0

    .line 206
    :cond_2
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    new-instance v4, Lyaq;

    .line 211
    .line 212
    invoke-static {v0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    invoke-direct {v4, v0, v2}, Lyaq;-><init>(Lwyn;Z)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 217
    .line 218
    .line 219
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 220
    .line 221
    .line 222
    iget-object v0, v1, Lodt;->g:Ljava/util/Map;

    .line 223
    .line 224
    invoke-interface {v0, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-object v0, v4

    .line 228
    :cond_3
    invoke-static {v0}, Lxku;->aj(Lycb;)Lycb;

    .line 229
    .line 230
    .line 231
    move-result-object v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 232
    monitor-exit p0

    .line 233
    return-object v0

    .line 234
    :catchall_1
    move-exception v0

    .line 235
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 236
    .line 237
    .line 238
    throw v0

    .line 239
    :goto_2
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 240
    throw v0

    .line 241
    :catchall_2
    move-exception v0

    .line 242
    goto :goto_2
.end method

.method public final declared-synchronized flagUpdated(Lomh;)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object p1, p0, Lodt;->g:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {p1}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw p1

    .line 11
    :catchall_0
    move-exception p1

    .line 12
    goto :goto_0
.end method
