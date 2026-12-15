.class public final Ljyz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljyy;
.implements Lobz;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lqhw;

.field private c:Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

.field private final d:Lskw;

.field private final e:Landroid/util/LruCache;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/spellchecker/grammar/SentenceExplorerChecker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljyz;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "sentence_explorer_jni"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->c(Ljava/lang/String;Z)Z

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lqhw;Lskw;Ljava/lang/String;Landroid/content/Context;)V
    .locals 8

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-string v2, "translation_model.pb"

    .line 6
    .line 7
    invoke-virtual {p3, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x0

    .line 12
    if-nez v2, :cond_2

    .line 13
    .line 14
    invoke-static {p4}, Lfhf;->bd(Landroid/content/Context;)Ljava/io/File;

    .line 15
    .line 16
    .line 17
    move-result-object p4

    .line 18
    if-nez p4, :cond_0

    .line 19
    .line 20
    move-object v2, v3

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {p4}, Ljava/io/File;->exists()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-nez v2, :cond_1

    .line 27
    .line 28
    invoke-virtual {p4}, Ljava/io/File;->mkdirs()Z

    .line 29
    .line 30
    .line 31
    :cond_1
    new-instance v2, Ljava/io/File;

    .line 32
    .line 33
    const-string v4, "pcv2_cache.bin"

    .line 34
    .line 35
    invoke-direct {v2, p4, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :goto_0
    if-eqz v2, :cond_2

    .line 39
    .line 40
    invoke-virtual {v2}, Ljava/io/File;->getParent()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p4

    .line 44
    if-eqz p4, :cond_2

    .line 45
    .line 46
    new-instance v2, Ljava/io/File;

    .line 47
    .line 48
    const-string v4, "grammar_check_weight_cache.bin"

    .line 49
    .line 50
    invoke-direct {v2, p4, v4}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p4

    .line 57
    goto :goto_1

    .line 58
    :cond_2
    move-object p4, v3

    .line 59
    :goto_1
    const/4 v2, 0x2

    .line 60
    if-eqz p4, :cond_3

    .line 61
    .line 62
    sget-object v3, Lvig;->a:Lvig;

    .line 63
    .line 64
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-virtual {v3}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast v4, Lvig;

    .line 74
    .line 75
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    iget v5, v4, Lvig;->b:I

    .line 79
    .line 80
    or-int/2addr v5, v2

    .line 81
    iput v5, v4, Lvig;->b:I

    .line 82
    .line 83
    iput-object p4, v4, Lvig;->c:Ljava/lang/String;

    .line 84
    .line 85
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 86
    .line 87
    .line 88
    move-result-object p4

    .line 89
    move-object v3, p4

    .line 90
    check-cast v3, Lvig;

    .line 91
    .line 92
    :cond_3
    new-instance p4, Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

    .line 93
    .line 94
    invoke-direct {p4, p3, v3}, Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;-><init>(Ljava/lang/String;Lvig;)V

    .line 95
    .line 96
    .line 97
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 98
    .line 99
    .line 100
    move-result-wide v3

    .line 101
    invoke-virtual {p4}, Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;->a()Lvic;

    .line 102
    .line 103
    .line 104
    move-result-object p3

    .line 105
    sget-object v5, Ljyu;->g:Lomh;

    .line 106
    .line 107
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    check-cast v5, Ljava/lang/Boolean;

    .line 112
    .line 113
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 114
    .line 115
    .line 116
    move-result v5

    .line 117
    if-eqz v5, :cond_4

    .line 118
    .line 119
    sget-object v5, Lrhz;->c:Lrhz;

    .line 120
    .line 121
    iget-object v6, p3, Lvic;->c:Ljava/lang/String;

    .line 122
    .line 123
    iget p3, p3, Lvic;->b:I

    .line 124
    .line 125
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 126
    .line 127
    .line 128
    move-result-object p3

    .line 129
    const/4 v7, 0x4

    .line 130
    new-array v7, v7, [Ljava/lang/Object;

    .line 131
    .line 132
    aput-object p3, v7, v2

    .line 133
    .line 134
    sub-long/2addr v3, v0

    .line 135
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 136
    .line 137
    .line 138
    move-result-object p3

    .line 139
    const/4 v0, 0x0

    .line 140
    aput-object p2, v7, v0

    .line 141
    .line 142
    const/4 v0, 0x1

    .line 143
    aput-object v6, v7, v0

    .line 144
    .line 145
    const/4 v0, 0x3

    .line 146
    aput-object p3, v7, v0

    .line 147
    .line 148
    invoke-interface {p1, v5, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    :cond_4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 152
    .line 153
    .line 154
    new-instance p3, Landroid/util/LruCache;

    .line 155
    .line 156
    const/16 v0, 0x1e

    .line 157
    .line 158
    invoke-direct {p3, v0}, Landroid/util/LruCache;-><init>(I)V

    .line 159
    .line 160
    .line 161
    iput-object p3, p0, Ljyz;->e:Landroid/util/LruCache;

    .line 162
    .line 163
    iput-object p1, p0, Ljyz;->b:Lqhw;

    .line 164
    .line 165
    iput-object p2, p0, Ljyz;->d:Lskw;

    .line 166
    .line 167
    iput-object p4, p0, Ljyz;->c:Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

    .line 168
    .line 169
    sget-object p1, Lobw;->b:Lobw;

    .line 170
    .line 171
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 172
    .line 173
    .line 174
    return-void
.end method

.method private static c(Ljava/lang/String;Lpfx;)Ljava/lang/String;
    .locals 9

    .line 1
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m$2()Landroid/icu/text/BreakIterator;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :try_start_0
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-static {v0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1}, Lpfx;->e()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/icu/text/BreakIterator;I)I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    const/4 v3, -0x1

    .line 26
    if-eq p1, v3, :cond_0

    .line 27
    .line 28
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;I)I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eq v0, v3, :cond_0

    .line 33
    .line 34
    invoke-virtual {v2, p1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-le v0, v2, :cond_0

    .line 51
    .line 52
    invoke-virtual {p1, p0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 53
    .line 54
    .line 55
    move-result p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 56
    if-eqz p0, :cond_0

    .line 57
    .line 58
    move-object v1, p1

    .line 59
    goto :goto_1

    .line 60
    :catch_0
    move-exception v0

    .line 61
    goto :goto_0

    .line 62
    :catch_1
    move-exception v0

    .line 63
    :goto_0
    move-object p0, v0

    .line 64
    move-object v8, p0

    .line 65
    sget-object p0, Ljyz;->a:Lxhg;

    .line 66
    .line 67
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    const/16 v6, 0x1fb

    .line 72
    .line 73
    const-string v7, "SentenceExplorerChecker.java"

    .line 74
    .line 75
    const-string v3, "Extract sentence failed."

    .line 76
    .line 77
    const-string v4, "com/google/android/apps/inputmethod/libs/spellchecker/grammar/SentenceExplorerChecker"

    .line 78
    .line 79
    const-string v5, "extractFullSentence"

    .line 80
    .line 81
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 82
    .line 83
    .line 84
    :cond_0
    :goto_1
    return-object v1
.end method


# virtual methods
.method public final a(Lskw;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Ljyz;->c:Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ljyz;->d:Lskw;

    .line 6
    .line 7
    iget-object p0, p0, Lskw;->g:Ljava/lang/String;

    .line 8
    .line 9
    iget-object p1, p1, Lskw;->g:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0

    .line 16
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 17
    .line 18
    const-string p1, "Model is closed."

    .line 19
    .line 20
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method public final b(Ljava/lang/CharSequence;Z)Lwyx;
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Ljyz;->c:Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

    .line 4
    .line 5
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 6
    .line 7
    .line 8
    move-result-wide v2

    .line 9
    if-eqz v0, :cond_2e

    .line 10
    .line 11
    invoke-interface/range {p1 .. p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    const/4 v6, 0x1

    .line 20
    const/4 v7, 0x0

    .line 21
    if-eqz v5, :cond_4

    .line 22
    .line 23
    const/16 v5, 0x2f

    .line 24
    .line 25
    invoke-virtual {v4, v5}, Ljava/lang/String;->indexOf(I)I

    .line 26
    .line 27
    .line 28
    move-result v5

    .line 29
    if-ltz v5, :cond_0

    .line 30
    .line 31
    invoke-virtual {v4, v7, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    :cond_0
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    move v8, v7

    .line 40
    :goto_0
    if-lez v5, :cond_3

    .line 41
    .line 42
    invoke-virtual {v4, v5}, Ljava/lang/String;->codePointBefore(I)I

    .line 43
    .line 44
    .line 45
    move-result v9

    .line 46
    invoke-static {v9}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 47
    .line 48
    .line 49
    move-result v10

    .line 50
    if-nez v10, :cond_1

    .line 51
    .line 52
    const/16 v10, 0x200d

    .line 53
    .line 54
    if-eq v9, v10, :cond_2

    .line 55
    .line 56
    const v10, 0xfe0f

    .line 57
    .line 58
    .line 59
    if-eq v9, v10, :cond_2

    .line 60
    .line 61
    const/16 v10, 0x20e3

    .line 62
    .line 63
    if-eq v9, v10, :cond_2

    .line 64
    .line 65
    if-nez v8, :cond_1

    .line 66
    .line 67
    invoke-static {v9}, Ljava/lang/Character;->isSupplementaryCodePoint(I)Z

    .line 68
    .line 69
    .line 70
    move-result v8

    .line 71
    if-nez v8, :cond_1

    .line 72
    .line 73
    const/16 v8, 0x41

    .line 74
    .line 75
    invoke-static {v9, v8}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    .line 76
    .line 77
    .line 78
    move-result v8

    .line 79
    if-nez v8, :cond_1

    .line 80
    .line 81
    const/16 v8, 0x3c

    .line 82
    .line 83
    invoke-static {v9, v8}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    .line 84
    .line 85
    .line 86
    move-result v8

    .line 87
    if-nez v8, :cond_1

    .line 88
    .line 89
    invoke-virtual {v4, v7, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    goto :goto_2

    .line 94
    :cond_1
    move v8, v7

    .line 95
    goto :goto_1

    .line 96
    :cond_2
    move v8, v6

    .line 97
    :goto_1
    invoke-static {v9}, Ljava/lang/Character;->charCount(I)I

    .line 98
    .line 99
    .line 100
    move-result v9

    .line 101
    sub-int/2addr v5, v9

    .line 102
    goto :goto_0

    .line 103
    :cond_3
    const-string v4, ""

    .line 104
    .line 105
    :cond_4
    :goto_2
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 106
    .line 107
    .line 108
    move-result v5

    .line 109
    if-nez v5, :cond_2c

    .line 110
    .line 111
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 112
    .line 113
    .line 114
    move-result v5

    .line 115
    move v8, v7

    .line 116
    move v9, v8

    .line 117
    :goto_3
    if-ge v8, v5, :cond_6

    .line 118
    .line 119
    invoke-virtual {v4, v8}, Ljava/lang/String;->codePointAt(I)I

    .line 120
    .line 121
    .line 122
    move-result v10

    .line 123
    invoke-static {v10}, Ljava/lang/Character;->isLetter(I)Z

    .line 124
    .line 125
    .line 126
    move-result v11

    .line 127
    if-eqz v11, :cond_5

    .line 128
    .line 129
    add-int/lit8 v9, v9, 0x1

    .line 130
    .line 131
    :cond_5
    invoke-static {v10}, Ljava/lang/Character;->charCount(I)I

    .line 132
    .line 133
    .line 134
    move-result v10

    .line 135
    add-int/2addr v8, v10

    .line 136
    goto :goto_3

    .line 137
    :cond_6
    int-to-double v8, v9

    .line 138
    invoke-virtual {v4, v7, v5}, Ljava/lang/String;->codePointCount(II)I

    .line 139
    .line 140
    .line 141
    move-result v5

    .line 142
    int-to-double v10, v5

    .line 143
    const-wide v12, 0x3fd3333333333333L    # 0.3

    .line 144
    .line 145
    .line 146
    .line 147
    .line 148
    mul-double/2addr v10, v12

    .line 149
    cmpg-double v5, v8, v10

    .line 150
    .line 151
    if-ltz v5, :cond_2c

    .line 152
    .line 153
    iget-object v5, v1, Ljyz;->e:Landroid/util/LruCache;

    .line 154
    .line 155
    invoke-virtual {v5}, Landroid/util/LruCache;->snapshot()Ljava/util/Map;

    .line 156
    .line 157
    .line 158
    move-result-object v8

    .line 159
    invoke-interface {v8}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 160
    .line 161
    .line 162
    move-result-object v8

    .line 163
    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 164
    .line 165
    .line 166
    move-result-object v8

    .line 167
    :goto_4
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 168
    .line 169
    .line 170
    move-result v9

    .line 171
    const/4 v10, 0x4

    .line 172
    const/4 v11, 0x0

    .line 173
    if-eqz v9, :cond_c

    .line 174
    .line 175
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v9

    .line 179
    check-cast v9, Ljava/util/Map$Entry;

    .line 180
    .line 181
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v12

    .line 185
    check-cast v12, Ljava/lang/String;

    .line 186
    .line 187
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 188
    .line 189
    .line 190
    move-result v12

    .line 191
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 192
    .line 193
    .line 194
    move-result v13

    .line 195
    if-le v12, v13, :cond_b

    .line 196
    .line 197
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v9

    .line 201
    check-cast v9, Ljava/lang/String;

    .line 202
    .line 203
    invoke-virtual {v9, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 204
    .line 205
    .line 206
    move-result v9

    .line 207
    if-eqz v9, :cond_b

    .line 208
    .line 209
    invoke-static {}, Lpgm;->c()Lpfx;

    .line 210
    .line 211
    .line 212
    move-result-object v8

    .line 213
    if-eqz v8, :cond_7

    .line 214
    .line 215
    sget-object v9, Lpfx;->a:Lpfx;

    .line 216
    .line 217
    if-ne v8, v9, :cond_8

    .line 218
    .line 219
    :cond_7
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 220
    .line 221
    .line 222
    move-result-object v8

    .line 223
    :cond_8
    if-eqz v8, :cond_c

    .line 224
    .line 225
    sget-object v9, Lpfx;->a:Lpfx;

    .line 226
    .line 227
    if-eq v8, v9, :cond_c

    .line 228
    .line 229
    invoke-static {v4, v8}, Ljyz;->c(Ljava/lang/String;Lpfx;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v8

    .line 233
    if-eqz v8, :cond_c

    .line 234
    .line 235
    invoke-virtual {v5, v8}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v8

    .line 239
    check-cast v8, Lwyx;

    .line 240
    .line 241
    if-eqz v8, :cond_c

    .line 242
    .line 243
    new-instance v9, Lwys;

    .line 244
    .line 245
    invoke-direct {v9, v10}, Lwym;-><init>(I)V

    .line 246
    .line 247
    .line 248
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 249
    .line 250
    .line 251
    move-result v12

    .line 252
    move v13, v7

    .line 253
    :goto_5
    if-ge v13, v12, :cond_a

    .line 254
    .line 255
    invoke-interface {v8, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v14

    .line 259
    check-cast v14, Lni;

    .line 260
    .line 261
    iget v15, v14, Lni;->b:I

    .line 262
    .line 263
    move/from16 p1, v7

    .line 264
    .line 265
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 266
    .line 267
    .line 268
    move-result v7

    .line 269
    if-gt v15, v7, :cond_9

    .line 270
    .line 271
    invoke-virtual {v9, v14}, Lwys;->h(Ljava/lang/Object;)V

    .line 272
    .line 273
    .line 274
    :cond_9
    add-int/lit8 v13, v13, 0x1

    .line 275
    .line 276
    move/from16 v7, p1

    .line 277
    .line 278
    goto :goto_5

    .line 279
    :cond_a
    move/from16 p1, v7

    .line 280
    .line 281
    invoke-virtual {v9}, Lwys;->g()Lwyx;

    .line 282
    .line 283
    .line 284
    move-result-object v7

    .line 285
    goto :goto_6

    .line 286
    :cond_b
    move/from16 p1, v7

    .line 287
    .line 288
    move/from16 v7, p1

    .line 289
    .line 290
    goto :goto_4

    .line 291
    :cond_c
    move/from16 p1, v7

    .line 292
    .line 293
    move-object v7, v11

    .line 294
    :goto_6
    if-nez v7, :cond_13

    .line 295
    .line 296
    invoke-virtual {v5, v4}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object v7

    .line 300
    check-cast v7, Lwyx;

    .line 301
    .line 302
    if-nez v7, :cond_13

    .line 303
    .line 304
    if-eqz p2, :cond_12

    .line 305
    .line 306
    invoke-virtual {v5}, Landroid/util/LruCache;->snapshot()Ljava/util/Map;

    .line 307
    .line 308
    .line 309
    move-result-object v5

    .line 310
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 311
    .line 312
    .line 313
    move-result-object v5

    .line 314
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 315
    .line 316
    .line 317
    move-result-object v5

    .line 318
    :goto_7
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 319
    .line 320
    .line 321
    move-result v7

    .line 322
    if-eqz v7, :cond_12

    .line 323
    .line 324
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 325
    .line 326
    .line 327
    move-result-object v7

    .line 328
    check-cast v7, Ljava/util/Map$Entry;

    .line 329
    .line 330
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object v8

    .line 334
    check-cast v8, Ljava/lang/String;

    .line 335
    .line 336
    invoke-virtual {v8, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 337
    .line 338
    .line 339
    move-result v8

    .line 340
    if-eqz v8, :cond_11

    .line 341
    .line 342
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    move-result-object v5

    .line 346
    check-cast v5, Ljava/util/Collection;

    .line 347
    .line 348
    invoke-static {v5}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 349
    .line 350
    .line 351
    move-result v5

    .line 352
    if-eqz v5, :cond_d

    .line 353
    .line 354
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v5

    .line 358
    move-object v7, v5

    .line 359
    check-cast v7, Lwyx;

    .line 360
    .line 361
    goto :goto_a

    .line 362
    :cond_d
    new-instance v5, Lwys;

    .line 363
    .line 364
    invoke-direct {v5, v10}, Lwym;-><init>(I)V

    .line 365
    .line 366
    .line 367
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object v8

    .line 371
    check-cast v8, Ljava/lang/String;

    .line 372
    .line 373
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 374
    .line 375
    .line 376
    move-result v8

    .line 377
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 378
    .line 379
    .line 380
    move-result v9

    .line 381
    sub-int/2addr v8, v9

    .line 382
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    move-result-object v7

    .line 386
    check-cast v7, Lwyx;

    .line 387
    .line 388
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 389
    .line 390
    .line 391
    move-result v9

    .line 392
    move/from16 v12, p1

    .line 393
    .line 394
    :goto_8
    if-ge v12, v9, :cond_10

    .line 395
    .line 396
    invoke-interface {v7, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 397
    .line 398
    .line 399
    move-result-object v13

    .line 400
    check-cast v13, Lni;

    .line 401
    .line 402
    iget v14, v13, Lni;->b:I

    .line 403
    .line 404
    if-le v14, v8, :cond_f

    .line 405
    .line 406
    iget v14, v13, Lni;->a:I

    .line 407
    .line 408
    if-ge v14, v8, :cond_e

    .line 409
    .line 410
    new-instance v14, Ljyx;

    .line 411
    .line 412
    invoke-direct {v14}, Ljyx;-><init>()V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v14, v13}, Ljyx;->h(Lni;)V

    .line 416
    .line 417
    .line 418
    iput-object v11, v14, Ljyx;->c:Ljava/lang/Object;

    .line 419
    .line 420
    neg-int v13, v8

    .line 421
    invoke-virtual {v14, v13}, Ljyx;->a(I)V

    .line 422
    .line 423
    .line 424
    invoke-virtual {v14}, Ljyx;->g()Lni;

    .line 425
    .line 426
    .line 427
    move-result-object v13

    .line 428
    invoke-virtual {v5, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    goto :goto_9

    .line 432
    :cond_e
    new-instance v14, Ljyx;

    .line 433
    .line 434
    invoke-direct {v14}, Ljyx;-><init>()V

    .line 435
    .line 436
    .line 437
    invoke-virtual {v14, v13}, Ljyx;->h(Lni;)V

    .line 438
    .line 439
    .line 440
    neg-int v13, v8

    .line 441
    invoke-virtual {v14, v13}, Ljyx;->a(I)V

    .line 442
    .line 443
    .line 444
    invoke-virtual {v14}, Ljyx;->g()Lni;

    .line 445
    .line 446
    .line 447
    move-result-object v13

    .line 448
    invoke-virtual {v5, v13}, Lwys;->h(Ljava/lang/Object;)V

    .line 449
    .line 450
    .line 451
    :cond_f
    :goto_9
    add-int/lit8 v12, v12, 0x1

    .line 452
    .line 453
    goto :goto_8

    .line 454
    :cond_10
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 455
    .line 456
    .line 457
    move-result-object v7

    .line 458
    goto :goto_a

    .line 459
    :cond_11
    goto/16 :goto_7

    .line 460
    .line 461
    :cond_12
    move-object v7, v11

    .line 462
    :cond_13
    :goto_a
    const/4 v5, 0x3

    .line 463
    const/4 v8, 0x2

    .line 464
    if-eqz v7, :cond_14

    .line 465
    .line 466
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 467
    .line 468
    .line 469
    move-result-wide v11

    .line 470
    sget-object v0, Ljyu;->g:Lomh;

    .line 471
    .line 472
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    check-cast v0, Ljava/lang/Boolean;

    .line 477
    .line 478
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 479
    .line 480
    .line 481
    move-result v0

    .line 482
    if-eqz v0, :cond_2d

    .line 483
    .line 484
    iget-object v0, v1, Ljyz;->b:Lqhw;

    .line 485
    .line 486
    sget-object v1, Lrhz;->b:Lrhz;

    .line 487
    .line 488
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 489
    .line 490
    .line 491
    move-result v4

    .line 492
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 493
    .line 494
    .line 495
    move-result-object v4

    .line 496
    new-array v9, v10, [Ljava/lang/Object;

    .line 497
    .line 498
    aput-object v4, v9, v6

    .line 499
    .line 500
    invoke-static/range {p1 .. p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 501
    .line 502
    .line 503
    move-result-object v4

    .line 504
    aput-object v4, v9, v8

    .line 505
    .line 506
    sub-long/2addr v11, v2

    .line 507
    invoke-static {v11, v12}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 508
    .line 509
    .line 510
    move-result-object v2

    .line 511
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 512
    .line 513
    aput-object v3, v9, p1

    .line 514
    .line 515
    aput-object v2, v9, v5

    .line 516
    .line 517
    invoke-interface {v0, v1, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 518
    .line 519
    .line 520
    return-object v7

    .line 521
    :cond_14
    :try_start_0
    sget-object v7, Lvii;->a:Lvii;

    .line 522
    .line 523
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 524
    .line 525
    .line 526
    move-result-object v7

    .line 527
    invoke-virtual {v7}, Laawz;->O()V

    .line 528
    .line 529
    .line 530
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 531
    .line 532
    check-cast v9, Lvii;

    .line 533
    .line 534
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 535
    .line 536
    .line 537
    iget v12, v9, Lvii;->b:I

    .line 538
    .line 539
    or-int/2addr v12, v6

    .line 540
    iput v12, v9, Lvii;->b:I

    .line 541
    .line 542
    iput-object v4, v9, Lvii;->c:Ljava/lang/String;

    .line 543
    .line 544
    iget-object v9, v1, Ljyz;->d:Lskw;

    .line 545
    .line 546
    iget-object v9, v9, Lskw;->n:Ljava/lang/String;

    .line 547
    .line 548
    invoke-virtual {v7}, Laawz;->O()V

    .line 549
    .line 550
    .line 551
    iget-object v12, v7, Laawz;->b:Laaxe;

    .line 552
    .line 553
    check-cast v12, Lvii;

    .line 554
    .line 555
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 556
    .line 557
    .line 558
    iget v13, v12, Lvii;->b:I

    .line 559
    .line 560
    or-int/2addr v13, v8

    .line 561
    iput v13, v12, Lvii;->b:I

    .line 562
    .line 563
    iput-object v9, v12, Lvii;->d:Ljava/lang/String;

    .line 564
    .line 565
    sget-object v9, Lvif;->a:Lvif;

    .line 566
    .line 567
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 568
    .line 569
    .line 570
    move-result-object v9

    .line 571
    sget-object v12, Ljyu;->b:Lomh;

    .line 572
    .line 573
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 574
    .line 575
    .line 576
    move-result-object v12

    .line 577
    check-cast v12, Ljava/lang/Long;

    .line 578
    .line 579
    invoke-virtual {v12}, Ljava/lang/Long;->intValue()I

    .line 580
    .line 581
    .line 582
    move-result v12

    .line 583
    invoke-virtual {v9}, Laawz;->O()V

    .line 584
    .line 585
    .line 586
    iget-object v13, v9, Laawz;->b:Laaxe;

    .line 587
    .line 588
    check-cast v13, Lvif;

    .line 589
    .line 590
    iget v14, v13, Lvif;->b:I

    .line 591
    .line 592
    or-int/2addr v14, v8

    .line 593
    iput v14, v13, Lvif;->b:I

    .line 594
    .line 595
    iput v12, v13, Lvif;->c:I

    .line 596
    .line 597
    invoke-virtual {v9}, Laawz;->O()V

    .line 598
    .line 599
    .line 600
    iget-object v12, v9, Laawz;->b:Laaxe;

    .line 601
    .line 602
    check-cast v12, Lvif;

    .line 603
    .line 604
    iget v13, v12, Lvif;->b:I

    .line 605
    .line 606
    or-int/lit16 v13, v13, 0x100

    .line 607
    .line 608
    iput v13, v12, Lvif;->b:I

    .line 609
    .line 610
    iput-boolean v6, v12, Lvif;->d:Z

    .line 611
    .line 612
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 613
    .line 614
    .line 615
    move-result-object v9

    .line 616
    check-cast v9, Lvif;

    .line 617
    .line 618
    invoke-virtual {v7}, Laawz;->O()V

    .line 619
    .line 620
    .line 621
    iget-object v12, v7, Laawz;->b:Laaxe;

    .line 622
    .line 623
    check-cast v12, Lvii;

    .line 624
    .line 625
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 626
    .line 627
    .line 628
    iput-object v9, v12, Lvii;->e:Lvif;

    .line 629
    .line 630
    iget v9, v12, Lvii;->b:I

    .line 631
    .line 632
    or-int/2addr v9, v10

    .line 633
    iput v9, v12, Lvii;->b:I

    .line 634
    .line 635
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 636
    .line 637
    .line 638
    move-result-object v7

    .line 639
    check-cast v7, Lvii;

    .line 640
    .line 641
    invoke-virtual {v7}, Laavp;->j()[B

    .line 642
    .line 643
    .line 644
    move-result-object v7

    .line 645
    iget-wide v12, v0, Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;->a:J

    .line 646
    .line 647
    invoke-virtual {v0, v12, v13, v7}, Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;->nativeSuggestCorrections(J[B)[B

    .line 648
    .line 649
    .line 650
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_2

    .line 651
    :try_start_1
    sget-object v7, Lvij;->a:Lvij;

    .line 652
    .line 653
    invoke-static {v7, v0}, Laaxe;->u(Laaxe;[B)Laaxe;

    .line 654
    .line 655
    .line 656
    move-result-object v0

    .line 657
    move-object v7, v0

    .line 658
    check-cast v7, Lvij;
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_2

    .line 659
    .line 660
    :try_start_2
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 661
    .line 662
    .line 663
    move-result-wide v12

    .line 664
    sget-object v0, Ljyu;->g:Lomh;

    .line 665
    .line 666
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 667
    .line 668
    .line 669
    move-result-object v0

    .line 670
    check-cast v0, Ljava/lang/Boolean;

    .line 671
    .line 672
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 673
    .line 674
    .line 675
    move-result v0

    .line 676
    if-eqz v0, :cond_16

    .line 677
    .line 678
    iget-object v0, v1, Ljyz;->b:Lqhw;

    .line 679
    .line 680
    sget-object v9, Lrhz;->b:Lrhz;

    .line 681
    .line 682
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 683
    .line 684
    .line 685
    move-result v14

    .line 686
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 687
    .line 688
    .line 689
    move-result-object v14

    .line 690
    iget-object v15, v7, Lvij;->c:Lvik;

    .line 691
    .line 692
    if-nez v15, :cond_15

    .line 693
    .line 694
    sget-object v15, Lvik;->a:Lvik;

    .line 695
    .line 696
    :cond_15
    iget v15, v15, Lvik;->b:I

    .line 697
    .line 698
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 699
    .line 700
    .line 701
    move-result-object v15

    .line 702
    sub-long/2addr v12, v2

    .line 703
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 704
    .line 705
    .line 706
    move-result-object v2

    .line 707
    new-array v3, v10, [Ljava/lang/Object;

    .line 708
    .line 709
    sget-object v12, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 710
    .line 711
    aput-object v12, v3, p1

    .line 712
    .line 713
    aput-object v14, v3, v6

    .line 714
    .line 715
    aput-object v15, v3, v8

    .line 716
    .line 717
    aput-object v2, v3, v5

    .line 718
    .line 719
    invoke-interface {v0, v9, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 720
    .line 721
    .line 722
    goto :goto_c

    .line 723
    :catch_0
    move-exception v0

    .line 724
    goto :goto_b

    .line 725
    :catch_1
    move-exception v0

    .line 726
    :try_start_3
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 727
    .line 728
    const-string v3, "Failed to parse result from native code."

    .line 729
    .line 730
    invoke-direct {v2, v3, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 731
    .line 732
    .line 733
    throw v2
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_2

    .line 734
    :catch_2
    move-exception v0

    .line 735
    move-object v7, v11

    .line 736
    :goto_b
    move-object/from16 v18, v0

    .line 737
    .line 738
    sget-object v0, Ljyz;->a:Lxhg;

    .line 739
    .line 740
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 741
    .line 742
    .line 743
    move-result-object v12

    .line 744
    const/16 v16, 0xb1

    .line 745
    .line 746
    const-string v17, "SentenceExplorerChecker.java"

    .line 747
    .line 748
    const-string v13, "Failed to retrieve grammar suggestions."

    .line 749
    .line 750
    const-string v14, "com/google/android/apps/inputmethod/libs/spellchecker/grammar/SentenceExplorerChecker"

    .line 751
    .line 752
    const-string v15, "checkGrammar"

    .line 753
    .line 754
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 755
    .line 756
    .line 757
    :cond_16
    :goto_c
    if-eqz v7, :cond_2b

    .line 758
    .line 759
    iget-object v0, v7, Lvij;->b:Laaxu;

    .line 760
    .line 761
    invoke-interface {v0}, Laaxu;->size()I

    .line 762
    .line 763
    .line 764
    move-result v0

    .line 765
    if-eqz v0, :cond_2b

    .line 766
    .line 767
    new-instance v0, Lwys;

    .line 768
    .line 769
    invoke-direct {v0, v10}, Lwym;-><init>(I)V

    .line 770
    .line 771
    .line 772
    new-instance v2, Lwvx;

    .line 773
    .line 774
    invoke-direct {v2, v11}, Lwvx;-><init>([B)V

    .line 775
    .line 776
    .line 777
    iget-object v3, v7, Lvij;->b:Laaxu;

    .line 778
    .line 779
    move/from16 v5, p1

    .line 780
    .line 781
    invoke-interface {v3, v5}, Laaxu;->get(I)Ljava/lang/Object;

    .line 782
    .line 783
    .line 784
    move-result-object v3

    .line 785
    check-cast v3, Lvie;

    .line 786
    .line 787
    iget-object v3, v3, Lvie;->b:Laaxu;

    .line 788
    .line 789
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 790
    .line 791
    .line 792
    move-result-object v3

    .line 793
    :goto_d
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 794
    .line 795
    .line 796
    move-result v5

    .line 797
    if-eqz v5, :cond_18

    .line 798
    .line 799
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 800
    .line 801
    .line 802
    move-result-object v5

    .line 803
    check-cast v5, Lvid;

    .line 804
    .line 805
    iget-object v8, v5, Lvid;->b:Lvih;

    .line 806
    .line 807
    if-nez v8, :cond_17

    .line 808
    .line 809
    sget-object v8, Lvih;->a:Lvih;

    .line 810
    .line 811
    :cond_17
    iget v8, v8, Lvih;->b:I

    .line 812
    .line 813
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 814
    .line 815
    .line 816
    move-result-object v8

    .line 817
    invoke-interface {v2, v8, v5}, Lxbh;->l(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 818
    .line 819
    .line 820
    goto :goto_d

    .line 821
    :cond_18
    sget-object v3, Ljyu;->f:Lomh;

    .line 822
    .line 823
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 824
    .line 825
    .line 826
    move-result-object v5

    .line 827
    check-cast v5, Ljava/lang/Long;

    .line 828
    .line 829
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 830
    .line 831
    .line 832
    move-result-wide v8

    .line 833
    const-wide/16 v10, 0x1

    .line 834
    .line 835
    cmp-long v5, v8, v10

    .line 836
    .line 837
    if-lez v5, :cond_20

    .line 838
    .line 839
    move v5, v6

    .line 840
    move v8, v5

    .line 841
    :goto_e
    iget-object v9, v7, Lvij;->b:Laaxu;

    .line 842
    .line 843
    invoke-interface {v9}, Laaxu;->size()I

    .line 844
    .line 845
    .line 846
    move-result v9

    .line 847
    if-ge v5, v9, :cond_20

    .line 848
    .line 849
    int-to-long v9, v8

    .line 850
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 851
    .line 852
    .line 853
    move-result-object v11

    .line 854
    check-cast v11, Ljava/lang/Long;

    .line 855
    .line 856
    invoke-virtual {v11}, Ljava/lang/Long;->longValue()J

    .line 857
    .line 858
    .line 859
    move-result-wide v11

    .line 860
    cmp-long v9, v9, v11

    .line 861
    .line 862
    if-gez v9, :cond_20

    .line 863
    .line 864
    iget-object v9, v7, Lvij;->b:Laaxu;

    .line 865
    .line 866
    const/4 v10, 0x0

    .line 867
    invoke-interface {v9, v10}, Laaxu;->get(I)Ljava/lang/Object;

    .line 868
    .line 869
    .line 870
    move-result-object v9

    .line 871
    check-cast v9, Lvie;

    .line 872
    .line 873
    iget-object v11, v7, Lvij;->b:Laaxu;

    .line 874
    .line 875
    invoke-interface {v11, v5}, Laaxu;->get(I)Ljava/lang/Object;

    .line 876
    .line 877
    .line 878
    move-result-object v11

    .line 879
    check-cast v11, Lvie;

    .line 880
    .line 881
    iget-object v12, v9, Lvie;->b:Laaxu;

    .line 882
    .line 883
    invoke-interface {v12}, Laaxu;->size()I

    .line 884
    .line 885
    .line 886
    move-result v12

    .line 887
    iget-object v13, v11, Lvie;->b:Laaxu;

    .line 888
    .line 889
    invoke-interface {v13}, Laaxu;->size()I

    .line 890
    .line 891
    .line 892
    move-result v13

    .line 893
    if-eq v12, v13, :cond_19

    .line 894
    .line 895
    move/from16 p1, v6

    .line 896
    .line 897
    goto/16 :goto_11

    .line 898
    .line 899
    :cond_19
    move v13, v10

    .line 900
    :goto_f
    if-ge v13, v12, :cond_1c

    .line 901
    .line 902
    iget-object v14, v9, Lvie;->b:Laaxu;

    .line 903
    .line 904
    invoke-interface {v14, v13}, Laaxu;->get(I)Ljava/lang/Object;

    .line 905
    .line 906
    .line 907
    move-result-object v14

    .line 908
    check-cast v14, Lvid;

    .line 909
    .line 910
    iget-object v15, v11, Lvie;->b:Laaxu;

    .line 911
    .line 912
    invoke-interface {v15, v13}, Laaxu;->get(I)Ljava/lang/Object;

    .line 913
    .line 914
    .line 915
    move-result-object v15

    .line 916
    check-cast v15, Lvid;

    .line 917
    .line 918
    move/from16 p1, v6

    .line 919
    .line 920
    iget-object v6, v14, Lvid;->b:Lvih;

    .line 921
    .line 922
    if-nez v6, :cond_1a

    .line 923
    .line 924
    sget-object v6, Lvih;->a:Lvih;

    .line 925
    .line 926
    :cond_1a
    iget v6, v6, Lvih;->b:I

    .line 927
    .line 928
    iget-object v10, v15, Lvid;->b:Lvih;

    .line 929
    .line 930
    if-nez v10, :cond_1b

    .line 931
    .line 932
    sget-object v10, Lvih;->a:Lvih;

    .line 933
    .line 934
    :cond_1b
    iget v10, v10, Lvih;->b:I

    .line 935
    .line 936
    if-ne v6, v10, :cond_1f

    .line 937
    .line 938
    iget-object v6, v14, Lvid;->c:Ljava/lang/String;

    .line 939
    .line 940
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 941
    .line 942
    .line 943
    move-result v6

    .line 944
    iget-object v10, v15, Lvid;->c:Ljava/lang/String;

    .line 945
    .line 946
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 947
    .line 948
    .line 949
    move-result v10

    .line 950
    if-ne v6, v10, :cond_1f

    .line 951
    .line 952
    add-int/lit8 v13, v13, 0x1

    .line 953
    .line 954
    move/from16 v6, p1

    .line 955
    .line 956
    goto :goto_f

    .line 957
    :cond_1c
    move/from16 p1, v6

    .line 958
    .line 959
    iget-object v6, v7, Lvij;->b:Laaxu;

    .line 960
    .line 961
    invoke-interface {v6, v5}, Laaxu;->get(I)Ljava/lang/Object;

    .line 962
    .line 963
    .line 964
    move-result-object v6

    .line 965
    check-cast v6, Lvie;

    .line 966
    .line 967
    iget-object v6, v6, Lvie;->b:Laaxu;

    .line 968
    .line 969
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 970
    .line 971
    .line 972
    move-result-object v6

    .line 973
    :goto_10
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 974
    .line 975
    .line 976
    move-result v9

    .line 977
    if-eqz v9, :cond_1f

    .line 978
    .line 979
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 980
    .line 981
    .line 982
    move-result-object v9

    .line 983
    check-cast v9, Lvid;

    .line 984
    .line 985
    iget-object v10, v9, Lvid;->b:Lvih;

    .line 986
    .line 987
    if-nez v10, :cond_1d

    .line 988
    .line 989
    sget-object v10, Lvih;->a:Lvih;

    .line 990
    .line 991
    :cond_1d
    iget v10, v10, Lvih;->b:I

    .line 992
    .line 993
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 994
    .line 995
    .line 996
    move-result-object v10

    .line 997
    invoke-interface {v2, v10}, Lxbh;->d(Ljava/lang/Object;)Ljava/util/List;

    .line 998
    .line 999
    .line 1000
    move-result-object v10

    .line 1001
    invoke-interface {v10, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1002
    .line 1003
    .line 1004
    move-result v11

    .line 1005
    if-nez v11, :cond_1e

    .line 1006
    .line 1007
    invoke-interface {v10, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1008
    .line 1009
    .line 1010
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 1011
    .line 1012
    .line 1013
    move-result v9

    .line 1014
    invoke-static {v8, v9}, Ljava/lang/Math;->max(II)I

    .line 1015
    .line 1016
    .line 1017
    move-result v8

    .line 1018
    :cond_1e
    goto :goto_10

    .line 1019
    :cond_1f
    :goto_11
    add-int/lit8 v5, v5, 0x1

    .line 1020
    .line 1021
    move/from16 v6, p1

    .line 1022
    .line 1023
    goto/16 :goto_e

    .line 1024
    .line 1025
    :cond_20
    move/from16 p1, v6

    .line 1026
    .line 1027
    invoke-interface {v2}, Lxbh;->i()Ljava/util/Set;

    .line 1028
    .line 1029
    .line 1030
    move-result-object v3

    .line 1031
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1032
    .line 1033
    .line 1034
    move-result-object v3

    .line 1035
    :goto_12
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1036
    .line 1037
    .line 1038
    move-result v5

    .line 1039
    if-eqz v5, :cond_2a

    .line 1040
    .line 1041
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1042
    .line 1043
    .line 1044
    move-result-object v5

    .line 1045
    check-cast v5, Ljava/lang/Integer;

    .line 1046
    .line 1047
    invoke-interface {v2, v5}, Lxbh;->d(Ljava/lang/Object;)Ljava/util/List;

    .line 1048
    .line 1049
    .line 1050
    move-result-object v5

    .line 1051
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v6

    .line 1055
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1056
    .line 1057
    .line 1058
    move-result-object v6

    .line 1059
    check-cast v6, Lvid;

    .line 1060
    .line 1061
    iget-object v7, v6, Lvid;->b:Lvih;

    .line 1062
    .line 1063
    if-nez v7, :cond_21

    .line 1064
    .line 1065
    sget-object v7, Lvih;->a:Lvih;

    .line 1066
    .line 1067
    :cond_21
    iget v7, v7, Lvih;->b:I

    .line 1068
    .line 1069
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 1070
    .line 1071
    .line 1072
    move-result v8

    .line 1073
    const/4 v9, 0x0

    .line 1074
    const/4 v10, 0x0

    .line 1075
    const/4 v11, 0x0

    .line 1076
    :goto_13
    const/4 v12, -0x1

    .line 1077
    if-ge v9, v8, :cond_25

    .line 1078
    .line 1079
    if-eq v10, v7, :cond_27

    .line 1080
    .line 1081
    if-gt v10, v7, :cond_26

    .line 1082
    .line 1083
    invoke-virtual {v4, v9}, Ljava/lang/String;->charAt(I)C

    .line 1084
    .line 1085
    .line 1086
    move-result v12

    .line 1087
    const/16 v13, 0x7f

    .line 1088
    .line 1089
    if-gt v12, v13, :cond_22

    .line 1090
    .line 1091
    add-int/lit8 v10, v10, 0x1

    .line 1092
    .line 1093
    goto :goto_14

    .line 1094
    :cond_22
    const/16 v13, 0x7ff

    .line 1095
    .line 1096
    if-gt v12, v13, :cond_23

    .line 1097
    .line 1098
    add-int/lit8 v10, v10, 0x2

    .line 1099
    .line 1100
    goto :goto_14

    .line 1101
    :cond_23
    invoke-static {v12}, Ljava/lang/Character;->isHighSurrogate(C)Z

    .line 1102
    .line 1103
    .line 1104
    move-result v12

    .line 1105
    if-eqz v12, :cond_24

    .line 1106
    .line 1107
    add-int/lit8 v10, v10, 0x4

    .line 1108
    .line 1109
    add-int/lit8 v11, v11, 0x1

    .line 1110
    .line 1111
    add-int/lit8 v9, v9, 0x1

    .line 1112
    .line 1113
    goto :goto_14

    .line 1114
    :cond_24
    add-int/lit8 v10, v10, 0x3

    .line 1115
    .line 1116
    :goto_14
    add-int/lit8 v11, v11, 0x1

    .line 1117
    .line 1118
    add-int/lit8 v9, v9, 0x1

    .line 1119
    .line 1120
    goto :goto_13

    .line 1121
    :cond_25
    if-eq v10, v7, :cond_27

    .line 1122
    .line 1123
    :cond_26
    move v11, v12

    .line 1124
    :cond_27
    if-ltz v11, :cond_29

    .line 1125
    .line 1126
    new-instance v7, Ljava/util/ArrayList;

    .line 1127
    .line 1128
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 1129
    .line 1130
    .line 1131
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1132
    .line 1133
    .line 1134
    move-result-object v5

    .line 1135
    :goto_15
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 1136
    .line 1137
    .line 1138
    move-result v8

    .line 1139
    if-eqz v8, :cond_28

    .line 1140
    .line 1141
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1142
    .line 1143
    .line 1144
    move-result-object v8

    .line 1145
    check-cast v8, Lvid;

    .line 1146
    .line 1147
    iget-object v8, v8, Lvid;->d:Ljava/lang/String;

    .line 1148
    .line 1149
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1150
    .line 1151
    .line 1152
    goto :goto_15

    .line 1153
    :cond_28
    new-instance v5, Ljyx;

    .line 1154
    .line 1155
    invoke-direct {v5}, Ljyx;-><init>()V

    .line 1156
    .line 1157
    .line 1158
    iput-object v7, v5, Ljyx;->c:Ljava/lang/Object;

    .line 1159
    .line 1160
    iput v11, v5, Ljyx;->a:I

    .line 1161
    .line 1162
    iget-object v6, v6, Lvid;->c:Ljava/lang/String;

    .line 1163
    .line 1164
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 1165
    .line 1166
    .line 1167
    move-result v6

    .line 1168
    add-int/2addr v11, v6

    .line 1169
    iput v11, v5, Ljyx;->b:I

    .line 1170
    .line 1171
    invoke-virtual {v5}, Ljyx;->g()Lni;

    .line 1172
    .line 1173
    .line 1174
    move-result-object v5

    .line 1175
    invoke-virtual {v0, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 1176
    .line 1177
    .line 1178
    :cond_29
    goto/16 :goto_12

    .line 1179
    .line 1180
    :cond_2a
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 1181
    .line 1182
    .line 1183
    move-result-object v7

    .line 1184
    iget-object v0, v1, Ljyz;->e:Landroid/util/LruCache;

    .line 1185
    .line 1186
    invoke-virtual {v0, v4, v7}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1187
    .line 1188
    .line 1189
    goto :goto_16

    .line 1190
    :cond_2b
    iget-object v0, v1, Ljyz;->e:Landroid/util/LruCache;

    .line 1191
    .line 1192
    sget-object v7, Lxed;->a:Lwyx;

    .line 1193
    .line 1194
    invoke-virtual {v0, v4, v7}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1195
    .line 1196
    .line 1197
    goto :goto_16

    .line 1198
    :cond_2c
    sget-object v7, Lxed;->a:Lwyx;

    .line 1199
    .line 1200
    :cond_2d
    :goto_16
    return-object v7

    .line 1201
    :cond_2e
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1202
    .line 1203
    const-string v1, "Model is closed."

    .line 1204
    .line 1205
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1206
    .line 1207
    .line 1208
    throw v0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljyz;->c:Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;->close()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Ljyz;->c:Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

    .line 10
    .line 11
    sget-object v0, Lobw;->b:Lobw;

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Lobw;->c(Lobz;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Ljyz;->c:Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/libraries/sentenceexplorer/GrammarChecker;->a()Lvic;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget-object p2, p0, Lvic;->c:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    const-string v0, "model_name: "

    .line 16
    .line 17
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    iget p0, p0, Lvic;->b:I

    .line 25
    .line 26
    new-instance p2, Ljava/lang/StringBuilder;

    .line 27
    .line 28
    const-string v0, "model_version: "

    .line 29
    .line 30
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :cond_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 44
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SentenceExplorerChecker"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
