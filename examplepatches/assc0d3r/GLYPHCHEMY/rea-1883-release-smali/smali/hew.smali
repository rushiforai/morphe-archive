.class public final Lhew;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic b:I

.field private static final c:Lxhg;

.field private static final d:Ljava/util/regex/Pattern;

.field private static final e:Ljava/util/regex/Pattern;

.field private static final f:Ljava/util/regex/Pattern;

.field private static final g:Ljava/util/regex/Pattern;

.field private static final h:Ljava/util/regex/Pattern;

.field private static final i:Ljava/util/regex/Pattern;

.field private static final j:Ljava/util/regex/Pattern;


# instance fields
.field public a:Lhet;

.field private final k:Ljava/util/List;

.field private final l:I

.field private final m:Ljava/lang/String;

.field private n:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/genaivoice/ModelessCommandDetector"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhew;->c:Lxhg;

    .line 8
    .line 9
    const-string v0, "(\\S+\\s*)"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lhew;->d:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "([\\p{InHiragana}\\p{InKatakana}\\p{InCJK_Unified_Ideographs}]\\p{InCJK_Symbols_And_Punctuation}?|\\S+\\s*)"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lhew;->e:Ljava/util/regex/Pattern;

    .line 24
    .line 25
    const-string v0, "\\p{Punct}"

    .line 26
    .line 27
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lhew;->f:Ljava/util/regex/Pattern;

    .line 32
    .line 33
    const-string v0, "[\\p{Punct}\\p{InCJK_Symbols_And_Punctuation}]"

    .line 34
    .line 35
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lhew;->g:Ljava/util/regex/Pattern;

    .line 40
    .line 41
    const-string v0, ".*?([\\p{Punct}]\\s*|\\s+)$"

    .line 42
    .line 43
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lhew;->h:Ljava/util/regex/Pattern;

    .line 48
    .line 49
    const-string v0, ".*?([\\p{Punct}\\p{InCJK_Symbols_And_Punctuation}]\\s*|\\s+)$"

    .line 50
    .line 51
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    sput-object v0, Lhew;->i:Ljava/util/regex/Pattern;

    .line 56
    .line 57
    const-string v0, "\\s+$"

    .line 58
    .line 59
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sput-object v0, Lhew;->j:Ljava/util/regex/Pattern;

    .line 64
    .line 65
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhew;->k:Ljava/util/List;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-object v0, p0, Lhew;->a:Lhet;

    .line 13
    .line 14
    const-string v0, ""

    .line 15
    .line 16
    iput-object v0, p0, Lhew;->n:Ljava/lang/String;

    .line 17
    .line 18
    sget-object v0, Lovx;->z:Lomh;

    .line 19
    .line 20
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/lang/Long;

    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 27
    .line 28
    .line 29
    move-result-wide v0

    .line 30
    sget-object v2, Lovy;->a:Lovy;

    .line 31
    .line 32
    invoke-virtual {v2}, Lovy;->a()I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    int-to-long v2, v2

    .line 37
    cmp-long v0, v0, v2

    .line 38
    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    sget-object v0, Lovx;->A:Lomh;

    .line 42
    .line 43
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Ljava/lang/Long;

    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 50
    .line 51
    .line 52
    move-result-wide v0

    .line 53
    long-to-int v0, v0

    .line 54
    iput v0, p0, Lhew;->l:I

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    const/4 v0, 0x1

    .line 58
    iput v0, p0, Lhew;->l:I

    .line 59
    .line 60
    :goto_0
    iput-object p1, p0, Lhew;->m:Ljava/lang/String;

    .line 61
    .line 62
    sget-object p0, Lhew;->c:Lxhg;

    .line 63
    .line 64
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    const/16 v0, 0x56

    .line 71
    .line 72
    const-string v1, "ModelessCommandDetector.java"

    .line 73
    .line 74
    const-string v2, "com/google/android/apps/inputmethod/libs/genaivoice/ModelessCommandDetector"

    .line 75
    .line 76
    const-string v3, "<init>"

    .line 77
    .line 78
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lxhd;

    .line 83
    .line 84
    const-string v0, "Created modeless command detector with language code %s [SDG]"

    .line 85
    .line 86
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    return-void
.end method

.method private final d(Ljava/lang/String;)Lwrl;
    .locals 2

    .line 1
    invoke-direct {p0}, Lhew;->f()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lhew;->i:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Lhew;->h:Ljava/util/regex/Pattern;

    .line 11
    .line 12
    :goto_0
    invoke-virtual {p0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-lez v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->matches()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    if-eqz p0, :cond_2

    .line 34
    .line 35
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    sub-int/2addr v0, v1

    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-virtual {p1, v1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    goto :goto_1

    .line 50
    :cond_1
    const-string p0, ""

    .line 51
    .line 52
    :cond_2
    :goto_1
    new-instance v0, Lwrl;

    .line 53
    .line 54
    invoke-direct {v0, p1, p0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    return-object v0
.end method

.method private static e(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lhew;->j:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const-string v0, ""

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    :cond_0
    return-object p0
.end method

.method private final f()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lhew;->m:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "ja"

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method


# virtual methods
.method final a(Ljava/lang/String;)Ljava/util/List;
    .locals 1

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Lhew;->f()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    sget-object p0, Lhew;->e:Ljava/util/regex/Pattern;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object p0, Lhew;->d:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    :goto_0
    invoke-virtual {p0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_1
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->group()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_1
    return-object v0
.end method

.method public final b(Lkxw;)V
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v1, Lkxw;->d:Laaxu;

    .line 6
    .line 7
    invoke-interface {v2}, Laaxu;->size()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-eqz v2, :cond_49

    .line 12
    .line 13
    iget-object v2, v1, Lkxw;->d:Laaxu;

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-interface {v2, v3}, Laaxu;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Ljava/lang/String;

    .line 21
    .line 22
    sget-object v4, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 23
    .line 24
    invoke-virtual {v2, v4}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    iget-object v4, v1, Lkxw;->c:Laaxu;

    .line 33
    .line 34
    invoke-static {v4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    new-instance v5, Lhfo;

    .line 39
    .line 40
    const/4 v6, 0x1

    .line 41
    invoke-direct {v5, v6}, Lhfo;-><init>(I)V

    .line 42
    .line 43
    .line 44
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    invoke-static {}, Lj$/util/stream/Collectors;->joining()Lj$/util/stream/Collector;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    check-cast v4, Ljava/lang/String;

    .line 57
    .line 58
    iget-object v5, v0, Lhew;->n:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    const-string v7, " "

    .line 65
    .line 66
    const-string v9, ""

    .line 67
    .line 68
    if-nez v5, :cond_12

    .line 69
    .line 70
    iget-object v5, v0, Lhew;->n:Ljava/lang/String;

    .line 71
    .line 72
    iget-object v11, v1, Lkxw;->c:Laaxu;

    .line 73
    .line 74
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v12

    .line 82
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 83
    .line 84
    .line 85
    move-result v13

    .line 86
    if-nez v13, :cond_11

    .line 87
    .line 88
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 89
    .line 90
    .line 91
    move-result v13

    .line 92
    if-nez v13, :cond_11

    .line 93
    .line 94
    invoke-virtual {v0, v5}, Lhew;->a(Ljava/lang/String;)Ljava/util/List;

    .line 95
    .line 96
    .line 97
    move-result-object v5

    .line 98
    invoke-virtual {v0, v12}, Lhew;->a(Ljava/lang/String;)Ljava/util/List;

    .line 99
    .line 100
    .line 101
    move-result-object v13

    .line 102
    move v14, v3

    .line 103
    move/from16 v16, v14

    .line 104
    .line 105
    move-object v15, v9

    .line 106
    const/16 v17, -0x1

    .line 107
    .line 108
    :goto_0
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 109
    .line 110
    .line 111
    move-result v10

    .line 112
    if-ge v14, v10, :cond_5

    .line 113
    .line 114
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 115
    .line 116
    .line 117
    move-result v10

    .line 118
    invoke-interface {v5, v14, v10}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 119
    .line 120
    .line 121
    move-result-object v10

    .line 122
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 123
    .line 124
    .line 125
    move-result v15

    .line 126
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 127
    .line 128
    .line 129
    move-result v8

    .line 130
    if-ge v15, v8, :cond_0

    .line 131
    .line 132
    new-instance v8, Lheu;

    .line 133
    .line 134
    invoke-direct {v8, v3, v9, v3}, Lheu;-><init>(ZLjava/lang/String;I)V

    .line 135
    .line 136
    .line 137
    move-object/from16 v21, v4

    .line 138
    .line 139
    goto/16 :goto_2

    .line 140
    .line 141
    :cond_0
    move v6, v3

    .line 142
    move v8, v6

    .line 143
    move-object v15, v9

    .line 144
    :goto_1
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    if-ge v8, v3, :cond_4

    .line 149
    .line 150
    invoke-interface {v13, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    check-cast v3, Ljava/lang/String;

    .line 155
    .line 156
    move-object/from16 v21, v4

    .line 157
    .line 158
    sget-object v4, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 159
    .line 160
    invoke-virtual {v3, v4}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v3

    .line 164
    invoke-interface {v10, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v4

    .line 168
    check-cast v4, Ljava/lang/String;

    .line 169
    .line 170
    move-object/from16 v16, v10

    .line 171
    .line 172
    sget-object v10, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 173
    .line 174
    invoke-virtual {v4, v10}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v4

    .line 178
    invoke-direct {v0, v3}, Lhew;->d(Ljava/lang/String;)Lwrl;

    .line 179
    .line 180
    .line 181
    move-result-object v3

    .line 182
    iget-object v10, v3, Lwrl;->a:Ljava/lang/Object;

    .line 183
    .line 184
    iget-object v3, v3, Lwrl;->b:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v10, Ljava/lang/String;

    .line 187
    .line 188
    check-cast v3, Ljava/lang/String;

    .line 189
    .line 190
    invoke-direct {v0, v4}, Lhew;->d(Ljava/lang/String;)Lwrl;

    .line 191
    .line 192
    .line 193
    move-result-object v4

    .line 194
    move-object/from16 v22, v3

    .line 195
    .line 196
    iget-object v3, v4, Lwrl;->a:Ljava/lang/Object;

    .line 197
    .line 198
    iget-object v4, v4, Lwrl;->b:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast v3, Ljava/lang/String;

    .line 201
    .line 202
    check-cast v4, Ljava/lang/String;

    .line 203
    .line 204
    invoke-virtual {v10, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result v3

    .line 208
    if-nez v3, :cond_1

    .line 209
    .line 210
    new-instance v8, Lheu;

    .line 211
    .line 212
    const/4 v3, 0x0

    .line 213
    invoke-direct {v8, v3, v15, v3}, Lheu;-><init>(ZLjava/lang/String;I)V

    .line 214
    .line 215
    .line 216
    goto :goto_2

    .line 217
    :cond_1
    if-eqz v22, :cond_2

    .line 218
    .line 219
    if-eqz v4, :cond_2

    .line 220
    .line 221
    invoke-static {v4}, Lhew;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object v3

    .line 225
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 226
    .line 227
    .line 228
    move-result v3

    .line 229
    invoke-static/range {v22 .. v22}, Lhew;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v10

    .line 233
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 234
    .line 235
    .line 236
    move-result v10

    .line 237
    sub-int/2addr v3, v10

    .line 238
    add-int/2addr v6, v3

    .line 239
    :cond_2
    invoke-interface/range {v16 .. v16}, Ljava/util/List;->size()I

    .line 240
    .line 241
    .line 242
    move-result v3

    .line 243
    add-int/lit8 v3, v3, -0x1

    .line 244
    .line 245
    if-ne v8, v3, :cond_3

    .line 246
    .line 247
    if-eqz v22, :cond_3

    .line 248
    .line 249
    if-eqz v4, :cond_3

    .line 250
    .line 251
    invoke-static/range {v22 .. v22}, Lhew;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object v3

    .line 255
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 256
    .line 257
    .line 258
    move-result v3

    .line 259
    if-nez v3, :cond_3

    .line 260
    .line 261
    invoke-static {v4}, Lhew;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object v3

    .line 265
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 266
    .line 267
    .line 268
    move-result v3

    .line 269
    if-eqz v3, :cond_3

    .line 270
    .line 271
    invoke-static/range {v22 .. v22}, Lhew;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v15

    .line 275
    :cond_3
    add-int/lit8 v8, v8, 0x1

    .line 276
    .line 277
    move-object/from16 v10, v16

    .line 278
    .line 279
    move-object/from16 v4, v21

    .line 280
    .line 281
    goto/16 :goto_1

    .line 282
    .line 283
    :cond_4
    move-object/from16 v21, v4

    .line 284
    .line 285
    new-instance v8, Lheu;

    .line 286
    .line 287
    const/4 v3, 0x1

    .line 288
    invoke-direct {v8, v3, v15, v6}, Lheu;-><init>(ZLjava/lang/String;I)V

    .line 289
    .line 290
    .line 291
    :goto_2
    iget v3, v8, Lheu;->c:I

    .line 292
    .line 293
    iget-object v15, v8, Lheu;->b:Ljava/lang/String;

    .line 294
    .line 295
    iget-boolean v4, v8, Lheu;->a:Z

    .line 296
    .line 297
    if-nez v4, :cond_6

    .line 298
    .line 299
    add-int/lit8 v14, v14, 0x1

    .line 300
    .line 301
    move/from16 v16, v3

    .line 302
    .line 303
    move-object/from16 v4, v21

    .line 304
    .line 305
    const/4 v3, 0x0

    .line 306
    goto/16 :goto_0

    .line 307
    .line 308
    :cond_5
    move-object/from16 v21, v4

    .line 309
    .line 310
    move/from16 v3, v16

    .line 311
    .line 312
    :cond_6
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 313
    .line 314
    .line 315
    move-result v4

    .line 316
    if-ne v14, v4, :cond_7

    .line 317
    .line 318
    new-instance v3, Lhev;

    .line 319
    .line 320
    const/4 v4, 0x0

    .line 321
    invoke-direct {v3, v12, v9, v4}, Lhev;-><init>(Ljava/lang/String;Ljava/lang/String;I)V

    .line 322
    .line 323
    .line 324
    goto/16 :goto_7

    .line 325
    .line 326
    :cond_7
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 327
    .line 328
    .line 329
    move-result v4

    .line 330
    sub-int/2addr v4, v14

    .line 331
    new-instance v6, Lwrg;

    .line 332
    .line 333
    invoke-direct {v6, v9}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 337
    .line 338
    .line 339
    move-result v8

    .line 340
    invoke-interface {v5, v14, v8}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 341
    .line 342
    .line 343
    move-result-object v8

    .line 344
    invoke-virtual {v6, v8}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v6

    .line 348
    invoke-virtual {v15}, Ljava/lang/String;->isEmpty()Z

    .line 349
    .line 350
    .line 351
    move-result v8

    .line 352
    if-nez v8, :cond_b

    .line 353
    .line 354
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 355
    .line 356
    .line 357
    move-result v8

    .line 358
    if-nez v8, :cond_b

    .line 359
    .line 360
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 361
    .line 362
    .line 363
    move-result v8

    .line 364
    const/4 v10, 0x0

    .line 365
    invoke-interface {v11, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object v12

    .line 369
    check-cast v12, Labib;

    .line 370
    .line 371
    iget-object v10, v12, Labib;->c:Ljava/lang/String;

    .line 372
    .line 373
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 374
    .line 375
    .line 376
    move-result v10

    .line 377
    add-int/lit8 v10, v10, -0x1

    .line 378
    .line 379
    const/4 v12, 0x0

    .line 380
    :goto_3
    if-ge v10, v8, :cond_8

    .line 381
    .line 382
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 383
    .line 384
    .line 385
    move-result v16

    .line 386
    move/from16 v22, v4

    .line 387
    .line 388
    add-int/lit8 v4, v16, -0x1

    .line 389
    .line 390
    if-ge v12, v4, :cond_9

    .line 391
    .line 392
    add-int/lit8 v12, v12, 0x1

    .line 393
    .line 394
    invoke-interface {v11, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 395
    .line 396
    .line 397
    move-result-object v4

    .line 398
    check-cast v4, Labib;

    .line 399
    .line 400
    iget-object v4, v4, Labib;->c:Ljava/lang/String;

    .line 401
    .line 402
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 403
    .line 404
    .line 405
    move-result v4

    .line 406
    add-int/2addr v10, v4

    .line 407
    move/from16 v4, v22

    .line 408
    .line 409
    goto :goto_3

    .line 410
    :cond_8
    move/from16 v22, v4

    .line 411
    .line 412
    :cond_9
    invoke-interface {v11, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v4

    .line 416
    check-cast v4, Labib;

    .line 417
    .line 418
    iget-object v4, v4, Labib;->c:Ljava/lang/String;

    .line 419
    .line 420
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 421
    .line 422
    .line 423
    move-result v4

    .line 424
    add-int/lit8 v4, v4, -0x1

    .line 425
    .line 426
    invoke-interface {v11, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 427
    .line 428
    .line 429
    move-result-object v11

    .line 430
    check-cast v11, Labib;

    .line 431
    .line 432
    iget-object v11, v11, Labib;->h:Laaxu;

    .line 433
    .line 434
    invoke-static {v11}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 435
    .line 436
    .line 437
    move-result-object v11

    .line 438
    sub-int/2addr v10, v8

    .line 439
    new-instance v8, Lfjn;

    .line 440
    .line 441
    sub-int/2addr v4, v10

    .line 442
    const/4 v10, 0x2

    .line 443
    invoke-direct {v8, v4, v10}, Lfjn;-><init>(II)V

    .line 444
    .line 445
    .line 446
    invoke-interface {v11, v8}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 447
    .line 448
    .line 449
    move-result-object v4

    .line 450
    invoke-interface {v4}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 451
    .line 452
    .line 453
    move-result-object v4

    .line 454
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 455
    .line 456
    .line 457
    move-result v8

    .line 458
    if-eqz v8, :cond_c

    .line 459
    .line 460
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 461
    .line 462
    .line 463
    move-result-object v4

    .line 464
    check-cast v4, Labhz;

    .line 465
    .line 466
    iget v4, v4, Labhz;->e:I

    .line 467
    .line 468
    invoke-static {v4}, Labhy;->b(I)Labhy;

    .line 469
    .line 470
    .line 471
    move-result-object v4

    .line 472
    if-nez v4, :cond_a

    .line 473
    .line 474
    sget-object v4, Labhy;->a:Labhy;

    .line 475
    .line 476
    :cond_a
    sget-object v8, Labhy;->b:Labhy;

    .line 477
    .line 478
    invoke-virtual {v4, v8}, Labhy;->equals(Ljava/lang/Object;)Z

    .line 479
    .line 480
    .line 481
    move-result v4

    .line 482
    if-eqz v4, :cond_c

    .line 483
    .line 484
    move-object v15, v9

    .line 485
    goto :goto_4

    .line 486
    :cond_b
    move/from16 v22, v4

    .line 487
    .line 488
    :cond_c
    :goto_4
    invoke-static {v15}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v4

    .line 492
    invoke-virtual {v4, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v4

    .line 496
    if-lez v22, :cond_10

    .line 497
    .line 498
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 499
    .line 500
    .line 501
    move-result v8

    .line 502
    sub-int/2addr v8, v14

    .line 503
    invoke-static {v5}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 504
    .line 505
    .line 506
    move-result-object v5

    .line 507
    check-cast v5, Ljava/lang/String;

    .line 508
    .line 509
    invoke-direct {v0}, Lhew;->f()Z

    .line 510
    .line 511
    .line 512
    move-result v10

    .line 513
    if-eqz v10, :cond_d

    .line 514
    .line 515
    sget-object v10, Lhew;->g:Ljava/util/regex/Pattern;

    .line 516
    .line 517
    goto :goto_5

    .line 518
    :cond_d
    sget-object v10, Lhew;->f:Ljava/util/regex/Pattern;

    .line 519
    .line 520
    :goto_5
    sget-object v11, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 521
    .line 522
    invoke-virtual {v5, v11}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 523
    .line 524
    .line 525
    move-result-object v11

    .line 526
    add-int/lit8 v12, v8, -0x1

    .line 527
    .line 528
    invoke-interface {v13, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 529
    .line 530
    .line 531
    move-result-object v12

    .line 532
    check-cast v12, Ljava/lang/String;

    .line 533
    .line 534
    sget-object v14, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 535
    .line 536
    invoke-virtual {v12, v14}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 537
    .line 538
    .line 539
    move-result-object v12

    .line 540
    invoke-virtual {v11, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 541
    .line 542
    .line 543
    move-result v11

    .line 544
    if-nez v11, :cond_e

    .line 545
    .line 546
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 547
    .line 548
    .line 549
    move-result v11

    .line 550
    add-int/lit8 v11, v11, -0x1

    .line 551
    .line 552
    invoke-virtual {v5, v11}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 553
    .line 554
    .line 555
    move-result-object v5

    .line 556
    invoke-virtual {v10, v5}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 557
    .line 558
    .line 559
    move-result-object v5

    .line 560
    invoke-virtual {v5}, Ljava/util/regex/Matcher;->matches()Z

    .line 561
    .line 562
    .line 563
    move-result v5

    .line 564
    if-nez v5, :cond_f

    .line 565
    .line 566
    :cond_e
    move-object v6, v9

    .line 567
    :cond_f
    new-instance v5, Lwrg;

    .line 568
    .line 569
    invoke-direct {v5, v9}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 570
    .line 571
    .line 572
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 573
    .line 574
    .line 575
    move-result v10

    .line 576
    invoke-interface {v13, v8, v10}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 577
    .line 578
    .line 579
    move-result-object v8

    .line 580
    invoke-virtual {v5, v8}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 581
    .line 582
    .line 583
    move-result-object v5

    .line 584
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 585
    .line 586
    .line 587
    move-result-object v4

    .line 588
    goto :goto_6

    .line 589
    :cond_10
    new-instance v5, Lwrg;

    .line 590
    .line 591
    invoke-direct {v5, v9}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 592
    .line 593
    .line 594
    invoke-virtual {v5, v13}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 595
    .line 596
    .line 597
    move-result-object v5

    .line 598
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 599
    .line 600
    .line 601
    move-result-object v4

    .line 602
    move-object v6, v9

    .line 603
    :goto_6
    neg-int v3, v3

    .line 604
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 605
    .line 606
    .line 607
    move-result-object v4

    .line 608
    new-instance v5, Lhev;

    .line 609
    .line 610
    invoke-direct {v5, v4, v6, v3}, Lhev;-><init>(Ljava/lang/String;Ljava/lang/String;I)V

    .line 611
    .line 612
    .line 613
    move-object v3, v5

    .line 614
    goto :goto_7

    .line 615
    :cond_11
    move-object/from16 v21, v4

    .line 616
    .line 617
    const/16 v17, -0x1

    .line 618
    .line 619
    new-instance v3, Lhev;

    .line 620
    .line 621
    const/4 v4, 0x0

    .line 622
    invoke-direct {v3, v12, v9, v4}, Lhev;-><init>(Ljava/lang/String;Ljava/lang/String;I)V

    .line 623
    .line 624
    .line 625
    :goto_7
    iget-object v4, v3, Lhev;->a:Ljava/lang/String;

    .line 626
    .line 627
    iget-object v5, v3, Lhev;->b:Ljava/lang/String;

    .line 628
    .line 629
    iget v3, v3, Lhev;->c:I

    .line 630
    .line 631
    goto :goto_8

    .line 632
    :cond_12
    move-object/from16 v21, v4

    .line 633
    .line 634
    const/16 v17, -0x1

    .line 635
    .line 636
    move-object v5, v9

    .line 637
    const/4 v3, 0x0

    .line 638
    :goto_8
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 639
    .line 640
    .line 641
    move-result v6

    .line 642
    if-nez v6, :cond_49

    .line 643
    .line 644
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 645
    .line 646
    .line 647
    move-result v4

    .line 648
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 649
    .line 650
    .line 651
    move-result v6

    .line 652
    if-nez v6, :cond_48

    .line 653
    .line 654
    iget-object v6, v0, Lhew;->a:Lhet;

    .line 655
    .line 656
    if-eqz v6, :cond_48

    .line 657
    .line 658
    sget-object v6, Lher;->a:Lher;

    .line 659
    .line 660
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 661
    .line 662
    .line 663
    move-result-object v6

    .line 664
    invoke-virtual {v6}, Laawz;->O()V

    .line 665
    .line 666
    .line 667
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 668
    .line 669
    check-cast v8, Lher;

    .line 670
    .line 671
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 672
    .line 673
    .line 674
    iget v10, v8, Lher;->b:I

    .line 675
    .line 676
    const/16 v19, 0x1

    .line 677
    .line 678
    or-int/lit8 v10, v10, 0x1

    .line 679
    .line 680
    iput v10, v8, Lher;->b:I

    .line 681
    .line 682
    iput-object v2, v8, Lher;->c:Ljava/lang/String;

    .line 683
    .line 684
    invoke-virtual {v6}, Laawz;->O()V

    .line 685
    .line 686
    .line 687
    iget-object v2, v6, Laawz;->b:Laaxe;

    .line 688
    .line 689
    check-cast v2, Lher;

    .line 690
    .line 691
    iget v8, v2, Lher;->b:I

    .line 692
    .line 693
    const/16 v18, 0x2

    .line 694
    .line 695
    or-int/lit8 v8, v8, 0x2

    .line 696
    .line 697
    iput v8, v2, Lher;->b:I

    .line 698
    .line 699
    iput v4, v2, Lher;->e:I

    .line 700
    .line 701
    invoke-virtual {v6}, Laawz;->O()V

    .line 702
    .line 703
    .line 704
    iget-object v2, v6, Laawz;->b:Laaxe;

    .line 705
    .line 706
    check-cast v2, Lher;

    .line 707
    .line 708
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 709
    .line 710
    .line 711
    iget v4, v2, Lher;->b:I

    .line 712
    .line 713
    const/4 v8, 0x4

    .line 714
    or-int/2addr v4, v8

    .line 715
    iput v4, v2, Lher;->b:I

    .line 716
    .line 717
    iput-object v5, v2, Lher;->f:Ljava/lang/String;

    .line 718
    .line 719
    const/4 v2, 0x1

    .line 720
    :goto_9
    iget v4, v0, Lhew;->l:I

    .line 721
    .line 722
    if-ge v2, v4, :cond_14

    .line 723
    .line 724
    iget-object v4, v1, Lkxw;->d:Laaxu;

    .line 725
    .line 726
    invoke-interface {v4}, Laaxu;->size()I

    .line 727
    .line 728
    .line 729
    move-result v4

    .line 730
    if-ge v2, v4, :cond_14

    .line 731
    .line 732
    iget-object v4, v1, Lkxw;->d:Laaxu;

    .line 733
    .line 734
    invoke-interface {v4, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 735
    .line 736
    .line 737
    move-result-object v4

    .line 738
    check-cast v4, Ljava/lang/String;

    .line 739
    .line 740
    sget-object v5, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 741
    .line 742
    invoke-virtual {v4, v5}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 743
    .line 744
    .line 745
    move-result-object v4

    .line 746
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 747
    .line 748
    .line 749
    move-result-object v4

    .line 750
    invoke-virtual {v6}, Laawz;->O()V

    .line 751
    .line 752
    .line 753
    iget-object v5, v6, Laawz;->b:Laaxe;

    .line 754
    .line 755
    check-cast v5, Lher;

    .line 756
    .line 757
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 758
    .line 759
    .line 760
    iget-object v10, v5, Lher;->d:Laaxu;

    .line 761
    .line 762
    invoke-interface {v10}, Laaxu;->c()Z

    .line 763
    .line 764
    .line 765
    move-result v11

    .line 766
    if-nez v11, :cond_13

    .line 767
    .line 768
    invoke-static {v10}, Laaxe;->E(Laaxu;)Laaxu;

    .line 769
    .line 770
    .line 771
    move-result-object v10

    .line 772
    iput-object v10, v5, Lher;->d:Laaxu;

    .line 773
    .line 774
    :cond_13
    iget-object v5, v5, Lher;->d:Laaxu;

    .line 775
    .line 776
    invoke-interface {v5, v4}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 777
    .line 778
    .line 779
    add-int/lit8 v2, v2, 0x1

    .line 780
    .line 781
    goto :goto_9

    .line 782
    :cond_14
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 783
    .line 784
    .line 785
    move-result-object v1

    .line 786
    check-cast v1, Lher;

    .line 787
    .line 788
    new-instance v2, Ljava/util/ArrayList;

    .line 789
    .line 790
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 791
    .line 792
    .line 793
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 794
    .line 795
    .line 796
    move-object v5, v1

    .line 797
    const/4 v4, 0x0

    .line 798
    :goto_a
    if-gtz v4, :cond_16

    .line 799
    .line 800
    iget-object v4, v0, Lhew;->k:Ljava/util/List;

    .line 801
    .line 802
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 803
    .line 804
    .line 805
    move-result v6

    .line 806
    if-lez v6, :cond_16

    .line 807
    .line 808
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 809
    .line 810
    .line 811
    move-result v6

    .line 812
    add-int/lit8 v6, v6, -0x1

    .line 813
    .line 814
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 815
    .line 816
    .line 817
    move-result-object v4

    .line 818
    check-cast v4, Lher;

    .line 819
    .line 820
    invoke-direct {v0}, Lhew;->f()Z

    .line 821
    .line 822
    .line 823
    move-result v6

    .line 824
    const/4 v10, 0x1

    .line 825
    if-eq v10, v6, :cond_15

    .line 826
    .line 827
    move-object v6, v7

    .line 828
    goto :goto_b

    .line 829
    :cond_15
    move-object v6, v9

    .line 830
    :goto_b
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 831
    .line 832
    .line 833
    move-result-object v10

    .line 834
    invoke-virtual {v10}, Laawz;->O()V

    .line 835
    .line 836
    .line 837
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 838
    .line 839
    check-cast v11, Lher;

    .line 840
    .line 841
    sget-object v12, Laayr;->a:Laayr;

    .line 842
    .line 843
    iput-object v12, v11, Lher;->d:Laaxu;

    .line 844
    .line 845
    iget-object v11, v4, Lher;->c:Ljava/lang/String;

    .line 846
    .line 847
    iget-object v12, v5, Lher;->c:Ljava/lang/String;

    .line 848
    .line 849
    new-instance v13, Ljava/lang/StringBuilder;

    .line 850
    .line 851
    invoke-direct {v13}, Ljava/lang/StringBuilder;-><init>()V

    .line 852
    .line 853
    .line 854
    invoke-virtual {v13, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 855
    .line 856
    .line 857
    invoke-virtual {v13, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 858
    .line 859
    .line 860
    invoke-virtual {v13, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 861
    .line 862
    .line 863
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 864
    .line 865
    .line 866
    move-result-object v11

    .line 867
    invoke-virtual {v10}, Laawz;->O()V

    .line 868
    .line 869
    .line 870
    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 871
    .line 872
    check-cast v12, Lher;

    .line 873
    .line 874
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 875
    .line 876
    .line 877
    iget v13, v12, Lher;->b:I

    .line 878
    .line 879
    const/16 v19, 0x1

    .line 880
    .line 881
    or-int/lit8 v13, v13, 0x1

    .line 882
    .line 883
    iput v13, v12, Lher;->b:I

    .line 884
    .line 885
    iput-object v11, v12, Lher;->c:Ljava/lang/String;

    .line 886
    .line 887
    iget v11, v4, Lher;->e:I

    .line 888
    .line 889
    iget v5, v5, Lher;->e:I

    .line 890
    .line 891
    add-int/2addr v11, v5

    .line 892
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 893
    .line 894
    .line 895
    move-result v5

    .line 896
    add-int/2addr v11, v5

    .line 897
    add-int/2addr v11, v3

    .line 898
    invoke-virtual {v10}, Laawz;->O()V

    .line 899
    .line 900
    .line 901
    iget-object v5, v10, Laawz;->b:Laaxe;

    .line 902
    .line 903
    check-cast v5, Lher;

    .line 904
    .line 905
    iget v6, v5, Lher;->b:I

    .line 906
    .line 907
    const/16 v18, 0x2

    .line 908
    .line 909
    or-int/lit8 v6, v6, 0x2

    .line 910
    .line 911
    iput v6, v5, Lher;->b:I

    .line 912
    .line 913
    iput v11, v5, Lher;->e:I

    .line 914
    .line 915
    iget-object v4, v4, Lher;->f:Ljava/lang/String;

    .line 916
    .line 917
    invoke-virtual {v10}, Laawz;->O()V

    .line 918
    .line 919
    .line 920
    iget-object v5, v10, Laawz;->b:Laaxe;

    .line 921
    .line 922
    check-cast v5, Lher;

    .line 923
    .line 924
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 925
    .line 926
    .line 927
    iget v6, v5, Lher;->b:I

    .line 928
    .line 929
    or-int/2addr v6, v8

    .line 930
    iput v6, v5, Lher;->b:I

    .line 931
    .line 932
    iput-object v4, v5, Lher;->f:Ljava/lang/String;

    .line 933
    .line 934
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 935
    .line 936
    .line 937
    move-result-object v4

    .line 938
    move-object v5, v4

    .line 939
    check-cast v5, Lher;

    .line 940
    .line 941
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 942
    .line 943
    .line 944
    const/4 v4, 0x1

    .line 945
    goto/16 :goto_a

    .line 946
    .line 947
    :cond_16
    iget-object v3, v0, Lhew;->a:Lhet;

    .line 948
    .line 949
    if-eqz v3, :cond_46

    .line 950
    .line 951
    check-cast v3, Lhez;

    .line 952
    .line 953
    invoke-virtual {v3}, Lhez;->d()V

    .line 954
    .line 955
    .line 956
    const/4 v10, 0x1

    .line 957
    invoke-virtual {v3, v10}, Lhez;->e(Z)V

    .line 958
    .line 959
    .line 960
    iget-object v4, v3, Lhez;->e:Lsmi;

    .line 961
    .line 962
    invoke-interface {v4}, Lsmi;->c()Lpfg;

    .line 963
    .line 964
    .line 965
    move-result-object v4

    .line 966
    const/16 v5, 0x3e8

    .line 967
    .line 968
    const/4 v10, 0x0

    .line 969
    invoke-interface {v4, v5, v5, v10}, Lpfg;->m(III)Lpgo;

    .line 970
    .line 971
    .line 972
    move-result-object v4

    .line 973
    if-eqz v4, :cond_2c

    .line 974
    .line 975
    iget-object v6, v4, Lpgo;->b:Ljava/lang/CharSequence;

    .line 976
    .line 977
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 978
    .line 979
    .line 980
    move-result v10

    .line 981
    if-nez v10, :cond_2c

    .line 982
    .line 983
    iget v10, v4, Lpgo;->c:I

    .line 984
    .line 985
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 986
    .line 987
    .line 988
    move-result-object v6

    .line 989
    sget-object v11, Lovx;->y:Lomh;

    .line 990
    .line 991
    invoke-interface {v11}, Lomh;->g()Ljava/lang/Object;

    .line 992
    .line 993
    .line 994
    move-result-object v11

    .line 995
    check-cast v11, Ljava/lang/Long;

    .line 996
    .line 997
    invoke-virtual {v11}, Ljava/lang/Long;->intValue()I

    .line 998
    .line 999
    .line 1000
    move-result v11

    .line 1001
    sget-object v12, Lhes;->a:Lxhg;

    .line 1002
    .line 1003
    sget-object v12, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 1004
    .line 1005
    invoke-static {v12}, La$$ExternalSyntheticApiModelOutline1;->m$1(Ljava/util/Locale;)Landroid/icu/text/BreakIterator;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v12

    .line 1009
    invoke-static {v12, v6}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 1010
    .line 1011
    .line 1012
    invoke-static {v12}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 1013
    .line 1014
    .line 1015
    move-result v13

    .line 1016
    invoke-static {v12}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 1017
    .line 1018
    .line 1019
    move-result v14

    .line 1020
    new-instance v15, Ljava/util/ArrayList;

    .line 1021
    .line 1022
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 1023
    .line 1024
    .line 1025
    move v5, v14

    .line 1026
    move v14, v13

    .line 1027
    move v13, v5

    .line 1028
    move/from16 v5, v17

    .line 1029
    .line 1030
    :goto_c
    if-eq v13, v5, :cond_17

    .line 1031
    .line 1032
    invoke-virtual {v6, v14, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1033
    .line 1034
    .line 1035
    move-result-object v5

    .line 1036
    new-instance v8, Lni;

    .line 1037
    .line 1038
    invoke-direct {v8, v5, v14, v13}, Lni;-><init>(Ljava/lang/String;II)V

    .line 1039
    .line 1040
    .line 1041
    invoke-interface {v15, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1042
    .line 1043
    .line 1044
    invoke-static {v12}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 1045
    .line 1046
    .line 1047
    move-result v5

    .line 1048
    move v14, v13

    .line 1049
    move v13, v5

    .line 1050
    const/4 v5, -0x1

    .line 1051
    goto :goto_c

    .line 1052
    :cond_17
    const/4 v5, 0x0

    .line 1053
    const/4 v8, 0x0

    .line 1054
    :goto_d
    invoke-interface {v15}, Ljava/util/List;->size()I

    .line 1055
    .line 1056
    .line 1057
    move-result v12

    .line 1058
    if-ge v5, v12, :cond_23

    .line 1059
    .line 1060
    invoke-interface {v15, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1061
    .line 1062
    .line 1063
    move-result-object v8

    .line 1064
    check-cast v8, Lni;

    .line 1065
    .line 1066
    iget v12, v8, Lni;->a:I

    .line 1067
    .line 1068
    if-lt v10, v12, :cond_22

    .line 1069
    .line 1070
    iget v13, v8, Lni;->b:I

    .line 1071
    .line 1072
    if-gt v10, v13, :cond_22

    .line 1073
    .line 1074
    iget-object v13, v8, Lni;->c:Ljava/lang/Object;

    .line 1075
    .line 1076
    check-cast v13, Ljava/lang/String;

    .line 1077
    .line 1078
    invoke-static {v13}, Lhes;->a(Ljava/lang/String;)I

    .line 1079
    .line 1080
    .line 1081
    move-result v14

    .line 1082
    if-le v14, v11, :cond_23

    .line 1083
    .line 1084
    sget-object v5, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 1085
    .line 1086
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/Locale;)Landroid/icu/text/BreakIterator;

    .line 1087
    .line 1088
    .line 1089
    move-result-object v5

    .line 1090
    invoke-static {v5, v13}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 1091
    .line 1092
    .line 1093
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m$3(Landroid/icu/text/BreakIterator;)I

    .line 1094
    .line 1095
    .line 1096
    move-result v8

    .line 1097
    invoke-static {v5}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 1098
    .line 1099
    .line 1100
    move-result v14

    .line 1101
    new-instance v15, Ljava/util/ArrayList;

    .line 1102
    .line 1103
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 1104
    .line 1105
    .line 1106
    move/from16 v22, v14

    .line 1107
    .line 1108
    move v14, v8

    .line 1109
    move/from16 v8, v22

    .line 1110
    .line 1111
    move-object/from16 v22, v5

    .line 1112
    .line 1113
    const/4 v5, -0x1

    .line 1114
    :goto_e
    if-eq v8, v5, :cond_18

    .line 1115
    .line 1116
    invoke-virtual {v13, v14, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v5

    .line 1120
    add-int/2addr v14, v12

    .line 1121
    move/from16 v23, v8

    .line 1122
    .line 1123
    add-int v8, v12, v23

    .line 1124
    .line 1125
    move-object/from16 v24, v9

    .line 1126
    .line 1127
    new-instance v9, Lni;

    .line 1128
    .line 1129
    invoke-direct {v9, v5, v14, v8}, Lni;-><init>(Ljava/lang/String;II)V

    .line 1130
    .line 1131
    .line 1132
    invoke-interface {v15, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1133
    .line 1134
    .line 1135
    invoke-static/range {v22 .. v22}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 1136
    .line 1137
    .line 1138
    move-result v5

    .line 1139
    move v8, v5

    .line 1140
    move/from16 v14, v23

    .line 1141
    .line 1142
    move-object/from16 v9, v24

    .line 1143
    .line 1144
    const/4 v5, -0x1

    .line 1145
    goto :goto_e

    .line 1146
    :cond_18
    move-object/from16 v24, v9

    .line 1147
    .line 1148
    invoke-interface {v15}, Ljava/util/List;->size()I

    .line 1149
    .line 1150
    .line 1151
    move-result v5

    .line 1152
    const/4 v8, 0x0

    .line 1153
    :goto_f
    if-ge v8, v5, :cond_21

    .line 1154
    .line 1155
    invoke-interface {v15, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1156
    .line 1157
    .line 1158
    move-result-object v9

    .line 1159
    check-cast v9, Lni;

    .line 1160
    .line 1161
    iget v14, v9, Lni;->a:I

    .line 1162
    .line 1163
    if-lt v10, v14, :cond_20

    .line 1164
    .line 1165
    iget v9, v9, Lni;->b:I

    .line 1166
    .line 1167
    if-gt v10, v9, :cond_20

    .line 1168
    .line 1169
    move v9, v8

    .line 1170
    const/4 v14, 0x0

    .line 1171
    :goto_10
    if-gez v8, :cond_19

    .line 1172
    .line 1173
    if-ge v9, v5, :cond_1e

    .line 1174
    .line 1175
    :cond_19
    if-ge v14, v11, :cond_1e

    .line 1176
    .line 1177
    if-ltz v8, :cond_1a

    .line 1178
    .line 1179
    invoke-interface {v15, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v22

    .line 1183
    move/from16 v23, v10

    .line 1184
    .line 1185
    move-object/from16 v10, v22

    .line 1186
    .line 1187
    check-cast v10, Lni;

    .line 1188
    .line 1189
    iget-object v10, v10, Lni;->c:Ljava/lang/Object;

    .line 1190
    .line 1191
    check-cast v10, Ljava/lang/String;

    .line 1192
    .line 1193
    move/from16 v22, v12

    .line 1194
    .line 1195
    const/4 v12, 0x0

    .line 1196
    invoke-virtual {v10, v12}, Ljava/lang/String;->codePointAt(I)I

    .line 1197
    .line 1198
    .line 1199
    move-result v10

    .line 1200
    invoke-static {v10}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 1201
    .line 1202
    .line 1203
    move-result v10

    .line 1204
    if-eqz v10, :cond_1b

    .line 1205
    .line 1206
    add-int/lit8 v14, v14, 0x1

    .line 1207
    .line 1208
    goto :goto_11

    .line 1209
    :cond_1a
    move/from16 v23, v10

    .line 1210
    .line 1211
    move/from16 v22, v12

    .line 1212
    .line 1213
    :cond_1b
    :goto_11
    if-ge v14, v11, :cond_1d

    .line 1214
    .line 1215
    if-ge v9, v5, :cond_1d

    .line 1216
    .line 1217
    invoke-interface {v15, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1218
    .line 1219
    .line 1220
    move-result-object v10

    .line 1221
    check-cast v10, Lni;

    .line 1222
    .line 1223
    iget-object v10, v10, Lni;->c:Ljava/lang/Object;

    .line 1224
    .line 1225
    check-cast v10, Ljava/lang/String;

    .line 1226
    .line 1227
    const/4 v12, 0x0

    .line 1228
    invoke-virtual {v10, v12}, Ljava/lang/String;->codePointAt(I)I

    .line 1229
    .line 1230
    .line 1231
    move-result v10

    .line 1232
    invoke-static {v10}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 1233
    .line 1234
    .line 1235
    move-result v10

    .line 1236
    if-eqz v10, :cond_1c

    .line 1237
    .line 1238
    if-eq v9, v8, :cond_1c

    .line 1239
    .line 1240
    add-int/lit8 v14, v14, 0x1

    .line 1241
    .line 1242
    :cond_1c
    add-int/lit8 v9, v9, 0x1

    .line 1243
    .line 1244
    :cond_1d
    add-int/lit8 v8, v8, -0x1

    .line 1245
    .line 1246
    move/from16 v12, v22

    .line 1247
    .line 1248
    move/from16 v10, v23

    .line 1249
    .line 1250
    goto :goto_10

    .line 1251
    :cond_1e
    move/from16 v23, v10

    .line 1252
    .line 1253
    move/from16 v22, v12

    .line 1254
    .line 1255
    if-lez v9, :cond_1f

    .line 1256
    .line 1257
    add-int/lit8 v9, v9, -0x1

    .line 1258
    .line 1259
    :cond_1f
    const/4 v10, 0x0

    .line 1260
    invoke-static {v10, v8}, Ljava/lang/Math;->max(II)I

    .line 1261
    .line 1262
    .line 1263
    move-result v8

    .line 1264
    const/16 v17, -0x1

    .line 1265
    .line 1266
    add-int/lit8 v5, v5, -0x1

    .line 1267
    .line 1268
    invoke-static {v5, v9}, Ljava/lang/Math;->min(II)I

    .line 1269
    .line 1270
    .line 1271
    move-result v5

    .line 1272
    invoke-interface {v15, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1273
    .line 1274
    .line 1275
    move-result-object v8

    .line 1276
    check-cast v8, Lni;

    .line 1277
    .line 1278
    invoke-interface {v15, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1279
    .line 1280
    .line 1281
    move-result-object v5

    .line 1282
    check-cast v5, Lni;

    .line 1283
    .line 1284
    iget v8, v8, Lni;->a:I

    .line 1285
    .line 1286
    sub-int v9, v8, v22

    .line 1287
    .line 1288
    iget v5, v5, Lni;->b:I

    .line 1289
    .line 1290
    sub-int v10, v5, v22

    .line 1291
    .line 1292
    invoke-virtual {v13, v9, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1293
    .line 1294
    .line 1295
    move-result-object v9

    .line 1296
    new-instance v10, Lni;

    .line 1297
    .line 1298
    invoke-direct {v10, v9, v8, v5}, Lni;-><init>(Ljava/lang/String;II)V

    .line 1299
    .line 1300
    .line 1301
    goto/16 :goto_15

    .line 1302
    .line 1303
    :cond_20
    move/from16 v23, v10

    .line 1304
    .line 1305
    move/from16 v22, v12

    .line 1306
    .line 1307
    add-int/lit8 v8, v8, 0x1

    .line 1308
    .line 1309
    move/from16 v12, v22

    .line 1310
    .line 1311
    move/from16 v10, v23

    .line 1312
    .line 1313
    goto/16 :goto_f

    .line 1314
    .line 1315
    :cond_21
    move/from16 v23, v10

    .line 1316
    .line 1317
    goto/16 :goto_14

    .line 1318
    .line 1319
    :cond_22
    move-object/from16 v24, v9

    .line 1320
    .line 1321
    move/from16 v23, v10

    .line 1322
    .line 1323
    add-int/lit8 v5, v5, 0x1

    .line 1324
    .line 1325
    move/from16 v10, v23

    .line 1326
    .line 1327
    move-object/from16 v9, v24

    .line 1328
    .line 1329
    goto/16 :goto_d

    .line 1330
    .line 1331
    :cond_23
    move-object/from16 v24, v9

    .line 1332
    .line 1333
    move/from16 v23, v10

    .line 1334
    .line 1335
    invoke-interface {v15}, Ljava/util/List;->size()I

    .line 1336
    .line 1337
    .line 1338
    move-result v9

    .line 1339
    if-ge v5, v9, :cond_27

    .line 1340
    .line 1341
    if-eqz v8, :cond_27

    .line 1342
    .line 1343
    move-object v10, v8

    .line 1344
    const/4 v9, 0x0

    .line 1345
    :goto_12
    if-ltz v5, :cond_28

    .line 1346
    .line 1347
    if-ge v9, v11, :cond_28

    .line 1348
    .line 1349
    invoke-interface {v15, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1350
    .line 1351
    .line 1352
    move-result-object v12

    .line 1353
    check-cast v12, Lni;

    .line 1354
    .line 1355
    iget-object v13, v12, Lni;->c:Ljava/lang/Object;

    .line 1356
    .line 1357
    check-cast v13, Ljava/lang/String;

    .line 1358
    .line 1359
    invoke-static {v13}, Lhes;->a(Ljava/lang/String;)I

    .line 1360
    .line 1361
    .line 1362
    move-result v13

    .line 1363
    add-int/2addr v9, v13

    .line 1364
    if-gt v9, v11, :cond_26

    .line 1365
    .line 1366
    add-int/lit8 v10, v5, -0x1

    .line 1367
    .line 1368
    iget v13, v8, Lni;->b:I

    .line 1369
    .line 1370
    iget v12, v12, Lni;->a:I

    .line 1371
    .line 1372
    invoke-virtual {v6, v12, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1373
    .line 1374
    .line 1375
    move-result-object v14

    .line 1376
    move-object/from16 v22, v8

    .line 1377
    .line 1378
    new-instance v8, Lni;

    .line 1379
    .line 1380
    invoke-direct {v8, v14, v12, v13}, Lni;-><init>(Ljava/lang/String;II)V

    .line 1381
    .line 1382
    .line 1383
    if-lez v5, :cond_25

    .line 1384
    .line 1385
    invoke-interface {v15}, Ljava/util/List;->size()I

    .line 1386
    .line 1387
    .line 1388
    move-result v12

    .line 1389
    const/16 v17, -0x1

    .line 1390
    .line 1391
    add-int/lit8 v12, v12, -0x1

    .line 1392
    .line 1393
    if-ge v5, v12, :cond_25

    .line 1394
    .line 1395
    invoke-interface {v15, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1396
    .line 1397
    .line 1398
    move-result-object v12

    .line 1399
    check-cast v12, Lni;

    .line 1400
    .line 1401
    iget-object v12, v12, Lni;->c:Ljava/lang/Object;

    .line 1402
    .line 1403
    check-cast v12, Ljava/lang/String;

    .line 1404
    .line 1405
    const-string v13, "\n"

    .line 1406
    .line 1407
    invoke-virtual {v12, v13}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1408
    .line 1409
    .line 1410
    move-result v13

    .line 1411
    if-nez v13, :cond_24

    .line 1412
    .line 1413
    const-string v13, "\r"

    .line 1414
    .line 1415
    invoke-virtual {v12, v13}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1416
    .line 1417
    .line 1418
    move-result v12

    .line 1419
    if-eqz v12, :cond_25

    .line 1420
    .line 1421
    :cond_24
    sget-object v9, Lhes;->a:Lxhg;

    .line 1422
    .line 1423
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 1424
    .line 1425
    .line 1426
    move-result-object v9

    .line 1427
    check-cast v9, Lxhd;

    .line 1428
    .line 1429
    const/16 v10, 0x119

    .line 1430
    .line 1431
    const-string v11, "GenAiVoiceUtils.java"

    .line 1432
    .line 1433
    const-string v12, "com/google/android/apps/inputmethod/libs/genaivoice/GenAiVoiceUtils"

    .line 1434
    .line 1435
    const-string v13, "getSmartEditTextSpan"

    .line 1436
    .line 1437
    invoke-interface {v9, v12, v13, v10, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1438
    .line 1439
    .line 1440
    move-result-object v9

    .line 1441
    check-cast v9, Lxhd;

    .line 1442
    .line 1443
    const-string v10, "Breaking at newline character: i=%d [SDG]"

    .line 1444
    .line 1445
    invoke-interface {v9, v10, v5}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1446
    .line 1447
    .line 1448
    move-object v10, v8

    .line 1449
    goto :goto_15

    .line 1450
    :cond_25
    move v5, v10

    .line 1451
    move-object v10, v8

    .line 1452
    goto :goto_13

    .line 1453
    :cond_26
    move-object/from16 v22, v8

    .line 1454
    .line 1455
    :goto_13
    move-object/from16 v8, v22

    .line 1456
    .line 1457
    goto :goto_12

    .line 1458
    :cond_27
    :goto_14
    const/4 v10, 0x0

    .line 1459
    :cond_28
    :goto_15
    const/4 v5, 0x2

    .line 1460
    if-nez v10, :cond_29

    .line 1461
    .line 1462
    new-array v8, v5, [I

    .line 1463
    .line 1464
    const/16 v17, -0x1

    .line 1465
    .line 1466
    const/16 v20, 0x0

    .line 1467
    .line 1468
    aput v17, v8, v20

    .line 1469
    .line 1470
    const/16 v19, 0x1

    .line 1471
    .line 1472
    aput v17, v8, v19

    .line 1473
    .line 1474
    goto :goto_18

    .line 1475
    :cond_29
    const/16 v19, 0x1

    .line 1476
    .line 1477
    const/16 v20, 0x0

    .line 1478
    .line 1479
    new-array v8, v5, [I

    .line 1480
    .line 1481
    iget v5, v10, Lni;->a:I

    .line 1482
    .line 1483
    aput v5, v8, v20

    .line 1484
    .line 1485
    iget v5, v10, Lni;->b:I

    .line 1486
    .line 1487
    aput v5, v8, v19

    .line 1488
    .line 1489
    :goto_16
    aget v5, v8, v19

    .line 1490
    .line 1491
    aget v9, v8, v20

    .line 1492
    .line 1493
    if-le v5, v9, :cond_2a

    .line 1494
    .line 1495
    add-int/lit8 v5, v5, -0x1

    .line 1496
    .line 1497
    invoke-virtual {v6, v5}, Ljava/lang/String;->charAt(I)C

    .line 1498
    .line 1499
    .line 1500
    move-result v5

    .line 1501
    invoke-static {v5}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 1502
    .line 1503
    .line 1504
    move-result v5

    .line 1505
    if-eqz v5, :cond_2a

    .line 1506
    .line 1507
    aget v5, v8, v19

    .line 1508
    .line 1509
    const/16 v17, -0x1

    .line 1510
    .line 1511
    add-int/lit8 v5, v5, -0x1

    .line 1512
    .line 1513
    aput v5, v8, v19

    .line 1514
    .line 1515
    const/16 v20, 0x0

    .line 1516
    .line 1517
    goto :goto_16

    .line 1518
    :cond_2a
    :goto_17
    aget v5, v8, v19

    .line 1519
    .line 1520
    const/16 v20, 0x0

    .line 1521
    .line 1522
    aget v9, v8, v20

    .line 1523
    .line 1524
    if-le v5, v9, :cond_2b

    .line 1525
    .line 1526
    invoke-virtual {v6, v9}, Ljava/lang/String;->charAt(I)C

    .line 1527
    .line 1528
    .line 1529
    move-result v5

    .line 1530
    invoke-static {v5}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 1531
    .line 1532
    .line 1533
    move-result v5

    .line 1534
    if-eqz v5, :cond_2b

    .line 1535
    .line 1536
    aget v5, v8, v20

    .line 1537
    .line 1538
    add-int/lit8 v5, v5, 0x1

    .line 1539
    .line 1540
    aput v5, v8, v20

    .line 1541
    .line 1542
    goto :goto_17

    .line 1543
    :cond_2b
    :goto_18
    aget v5, v8, v20

    .line 1544
    .line 1545
    const/4 v9, -0x1

    .line 1546
    if-eq v5, v9, :cond_2d

    .line 1547
    .line 1548
    aget v10, v8, v19

    .line 1549
    .line 1550
    if-eq v10, v9, :cond_2d

    .line 1551
    .line 1552
    invoke-virtual {v6, v5, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1553
    .line 1554
    .line 1555
    move-result-object v9

    .line 1556
    aget v5, v8, v20

    .line 1557
    .line 1558
    sub-int v10, v23, v5

    .line 1559
    .line 1560
    iget v6, v4, Lpgo;->d:I

    .line 1561
    .line 1562
    sub-int v11, v6, v5

    .line 1563
    .line 1564
    iget v12, v4, Lpgo;->e:I

    .line 1565
    .line 1566
    const/4 v13, 0x0

    .line 1567
    const/4 v14, 0x0

    .line 1568
    invoke-static/range {v9 .. v14}, Lpgo;->h(Ljava/lang/CharSequence;IIIZZ)Lpgo;

    .line 1569
    .line 1570
    .line 1571
    move-result-object v4

    .line 1572
    goto :goto_19

    .line 1573
    :cond_2c
    move-object/from16 v24, v9

    .line 1574
    .line 1575
    :cond_2d
    const/4 v4, 0x0

    .line 1576
    :goto_19
    if-nez v4, :cond_2e

    .line 1577
    .line 1578
    const/4 v10, 0x0

    .line 1579
    invoke-virtual {v3, v10}, Lhez;->e(Z)V

    .line 1580
    .line 1581
    .line 1582
    goto/16 :goto_27

    .line 1583
    .line 1584
    :cond_2e
    new-instance v5, Ljava/util/ArrayList;

    .line 1585
    .line 1586
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 1587
    .line 1588
    .line 1589
    const/4 v6, 0x0

    .line 1590
    :goto_1a
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 1591
    .line 1592
    .line 1593
    move-result v8

    .line 1594
    if-ge v6, v8, :cond_44

    .line 1595
    .line 1596
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1597
    .line 1598
    .line 1599
    move-result-object v8

    .line 1600
    check-cast v8, Lher;

    .line 1601
    .line 1602
    iget-object v9, v4, Lpgo;->b:Ljava/lang/CharSequence;

    .line 1603
    .line 1604
    invoke-interface {v9}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 1605
    .line 1606
    .line 1607
    move-result-object v9

    .line 1608
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 1609
    .line 1610
    .line 1611
    move-result v10

    .line 1612
    iget v11, v8, Lher;->e:I

    .line 1613
    .line 1614
    if-gt v10, v11, :cond_2f

    .line 1615
    .line 1616
    sget-object v8, Lxed;->a:Lwyx;

    .line 1617
    .line 1618
    move-object/from16 v23, v2

    .line 1619
    .line 1620
    move-object/from16 v26, v4

    .line 1621
    .line 1622
    goto/16 :goto_20

    .line 1623
    .line 1624
    :cond_2f
    iget v10, v4, Lpgo;->c:I

    .line 1625
    .line 1626
    iget-object v12, v8, Lher;->c:Ljava/lang/String;

    .line 1627
    .line 1628
    invoke-virtual {v12}, Ljava/lang/String;->isEmpty()Z

    .line 1629
    .line 1630
    .line 1631
    move-result v13

    .line 1632
    if-nez v13, :cond_30

    .line 1633
    .line 1634
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 1635
    .line 1636
    .line 1637
    move-result v13

    .line 1638
    const/16 v17, -0x1

    .line 1639
    .line 1640
    add-int/lit8 v13, v13, -0x1

    .line 1641
    .line 1642
    invoke-virtual {v12, v13}, Ljava/lang/String;->charAt(I)C

    .line 1643
    .line 1644
    .line 1645
    move-result v13

    .line 1646
    invoke-static {v13}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 1647
    .line 1648
    .line 1649
    move-result v13

    .line 1650
    if-nez v13, :cond_30

    .line 1651
    .line 1652
    move v13, v10

    .line 1653
    :goto_1b
    if-lez v13, :cond_30

    .line 1654
    .line 1655
    add-int/lit8 v13, v13, -0x1

    .line 1656
    .line 1657
    invoke-virtual {v9, v13}, Ljava/lang/String;->charAt(I)C

    .line 1658
    .line 1659
    .line 1660
    move-result v14

    .line 1661
    invoke-static {v14}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 1662
    .line 1663
    .line 1664
    move-result v14

    .line 1665
    if-eqz v14, :cond_30

    .line 1666
    .line 1667
    add-int/lit8 v11, v11, 0x1

    .line 1668
    .line 1669
    goto :goto_1b

    .line 1670
    :cond_30
    sub-int v11, v10, v11

    .line 1671
    .line 1672
    if-ltz v11, :cond_38

    .line 1673
    .line 1674
    if-ltz v10, :cond_38

    .line 1675
    .line 1676
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 1677
    .line 1678
    .line 1679
    move-result v13

    .line 1680
    if-gt v11, v13, :cond_38

    .line 1681
    .line 1682
    invoke-virtual {v9}, Ljava/lang/String;->length()I

    .line 1683
    .line 1684
    .line 1685
    move-result v13

    .line 1686
    if-gt v10, v13, :cond_38

    .line 1687
    .line 1688
    const/4 v13, 0x0

    .line 1689
    invoke-virtual {v9, v13, v11}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1690
    .line 1691
    .line 1692
    move-result-object v14

    .line 1693
    invoke-virtual {v9, v10}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 1694
    .line 1695
    .line 1696
    move-result-object v13

    .line 1697
    invoke-virtual {v9, v11, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1698
    .line 1699
    .line 1700
    move-result-object v9

    .line 1701
    iget-object v10, v8, Lher;->f:Ljava/lang/String;

    .line 1702
    .line 1703
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 1704
    .line 1705
    .line 1706
    move-result v11

    .line 1707
    if-eqz v11, :cond_31

    .line 1708
    .line 1709
    move-object/from16 v23, v2

    .line 1710
    .line 1711
    move-object/from16 v26, v4

    .line 1712
    .line 1713
    goto :goto_1c

    .line 1714
    :cond_31
    invoke-virtual {v10}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 1715
    .line 1716
    .line 1717
    move-result-object v10

    .line 1718
    invoke-virtual {v14}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 1719
    .line 1720
    .line 1721
    move-result-object v11

    .line 1722
    sget-object v15, Lhez;->c:Ljava/util/regex/Pattern;

    .line 1723
    .line 1724
    invoke-virtual {v15, v10}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1725
    .line 1726
    .line 1727
    move-result-object v22

    .line 1728
    invoke-virtual/range {v22 .. v22}, Ljava/util/regex/Matcher;->matches()Z

    .line 1729
    .line 1730
    .line 1731
    move-result v22

    .line 1732
    if-eqz v22, :cond_34

    .line 1733
    .line 1734
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 1735
    .line 1736
    .line 1737
    move-result v22

    .line 1738
    move-object/from16 v23, v2

    .line 1739
    .line 1740
    const/16 v17, -0x1

    .line 1741
    .line 1742
    add-int/lit8 v2, v22, -0x1

    .line 1743
    .line 1744
    invoke-virtual {v10, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 1745
    .line 1746
    .line 1747
    move-result-object v2

    .line 1748
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 1749
    .line 1750
    .line 1751
    move-result v22

    .line 1752
    move-object/from16 v25, v2

    .line 1753
    .line 1754
    add-int/lit8 v2, v22, -0x1

    .line 1755
    .line 1756
    move-object/from16 v26, v4

    .line 1757
    .line 1758
    const/4 v4, 0x0

    .line 1759
    invoke-virtual {v10, v4, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1760
    .line 1761
    .line 1762
    move-result-object v2

    .line 1763
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 1764
    .line 1765
    .line 1766
    move-result-object v2

    .line 1767
    invoke-virtual {v15, v11}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1768
    .line 1769
    .line 1770
    move-result-object v10

    .line 1771
    invoke-virtual {v10}, Ljava/util/regex/Matcher;->matches()Z

    .line 1772
    .line 1773
    .line 1774
    move-result v10

    .line 1775
    if-eqz v10, :cond_32

    .line 1776
    .line 1777
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 1778
    .line 1779
    .line 1780
    move-result v10

    .line 1781
    add-int/lit8 v10, v10, -0x1

    .line 1782
    .line 1783
    invoke-virtual {v11, v4, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1784
    .line 1785
    .line 1786
    move-result-object v10

    .line 1787
    invoke-virtual {v10}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 1788
    .line 1789
    .line 1790
    move-result-object v11

    .line 1791
    :cond_32
    invoke-virtual {v11, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1792
    .line 1793
    .line 1794
    move-result v2

    .line 1795
    if-eqz v2, :cond_33

    .line 1796
    .line 1797
    invoke-static {v11}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1798
    .line 1799
    .line 1800
    move-result-object v2

    .line 1801
    invoke-static/range {v25 .. v25}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1802
    .line 1803
    .line 1804
    move-result-object v4

    .line 1805
    invoke-virtual {v2, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1806
    .line 1807
    .line 1808
    move-result-object v11

    .line 1809
    goto :goto_1d

    .line 1810
    :cond_33
    :goto_1c
    move-object v11, v14

    .line 1811
    goto :goto_1d

    .line 1812
    :cond_34
    move-object/from16 v23, v2

    .line 1813
    .line 1814
    move-object/from16 v26, v4

    .line 1815
    .line 1816
    :goto_1d
    invoke-virtual {v11}, Ljava/lang/String;->isEmpty()Z

    .line 1817
    .line 1818
    .line 1819
    move-result v2

    .line 1820
    if-nez v2, :cond_37

    .line 1821
    .line 1822
    invoke-virtual {v13}, Ljava/lang/String;->isEmpty()Z

    .line 1823
    .line 1824
    .line 1825
    move-result v2

    .line 1826
    if-nez v2, :cond_37

    .line 1827
    .line 1828
    iget-object v2, v3, Lhez;->o:Ljava/lang/String;

    .line 1829
    .line 1830
    const-string v4, "ja"

    .line 1831
    .line 1832
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1833
    .line 1834
    .line 1835
    move-result v2

    .line 1836
    if-nez v2, :cond_37

    .line 1837
    .line 1838
    invoke-virtual {v11, v7}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1839
    .line 1840
    .line 1841
    move-result v2

    .line 1842
    if-eqz v2, :cond_35

    .line 1843
    .line 1844
    invoke-virtual {v13, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 1845
    .line 1846
    .line 1847
    move-result v2

    .line 1848
    if-eqz v2, :cond_35

    .line 1849
    .line 1850
    const/4 v10, 0x1

    .line 1851
    invoke-virtual {v13, v10}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 1852
    .line 1853
    .line 1854
    move-result-object v2

    .line 1855
    invoke-static {v11}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1856
    .line 1857
    .line 1858
    move-result-object v4

    .line 1859
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1860
    .line 1861
    .line 1862
    move-result-object v2

    .line 1863
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1864
    .line 1865
    .line 1866
    move-result-object v2

    .line 1867
    goto :goto_1e

    .line 1868
    :cond_35
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 1869
    .line 1870
    .line 1871
    move-result v2

    .line 1872
    const/16 v17, -0x1

    .line 1873
    .line 1874
    add-int/lit8 v2, v2, -0x1

    .line 1875
    .line 1876
    invoke-virtual {v11, v2}, Ljava/lang/String;->charAt(I)C

    .line 1877
    .line 1878
    .line 1879
    move-result v2

    .line 1880
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 1881
    .line 1882
    .line 1883
    move-result v2

    .line 1884
    if-nez v2, :cond_36

    .line 1885
    .line 1886
    const/4 v10, 0x0

    .line 1887
    invoke-virtual {v13, v10}, Ljava/lang/String;->charAt(I)C

    .line 1888
    .line 1889
    .line 1890
    move-result v2

    .line 1891
    invoke-static {v2}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 1892
    .line 1893
    .line 1894
    move-result v2

    .line 1895
    if-nez v2, :cond_36

    .line 1896
    .line 1897
    const/16 v2, 0x20

    .line 1898
    .line 1899
    invoke-static {v13, v2, v11}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 1900
    .line 1901
    .line 1902
    move-result-object v2

    .line 1903
    goto :goto_1e

    .line 1904
    :cond_36
    invoke-static {v11}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1905
    .line 1906
    .line 1907
    move-result-object v2

    .line 1908
    invoke-static {v13}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1909
    .line 1910
    .line 1911
    move-result-object v4

    .line 1912
    invoke-virtual {v2, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1913
    .line 1914
    .line 1915
    move-result-object v2

    .line 1916
    goto :goto_1e

    .line 1917
    :cond_37
    invoke-static {v11}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1918
    .line 1919
    .line 1920
    move-result-object v2

    .line 1921
    invoke-static {v13}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1922
    .line 1923
    .line 1924
    move-result-object v4

    .line 1925
    invoke-virtual {v2, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1926
    .line 1927
    .line 1928
    move-result-object v2

    .line 1929
    :goto_1e
    move-object/from16 v27, v2

    .line 1930
    .line 1931
    move-object/from16 v31, v9

    .line 1932
    .line 1933
    move-object/from16 v29, v13

    .line 1934
    .line 1935
    move-object/from16 v28, v14

    .line 1936
    .line 1937
    goto :goto_1f

    .line 1938
    :cond_38
    move-object/from16 v23, v2

    .line 1939
    .line 1940
    move-object/from16 v26, v4

    .line 1941
    .line 1942
    move-object/from16 v27, v24

    .line 1943
    .line 1944
    move-object/from16 v28, v27

    .line 1945
    .line 1946
    move-object/from16 v29, v28

    .line 1947
    .line 1948
    move-object/from16 v31, v29

    .line 1949
    .line 1950
    :goto_1f
    invoke-virtual/range {v27 .. v27}, Ljava/lang/String;->isEmpty()Z

    .line 1951
    .line 1952
    .line 1953
    move-result v2

    .line 1954
    if-eqz v2, :cond_39

    .line 1955
    .line 1956
    sget-object v8, Lxed;->a:Lwyx;

    .line 1957
    .line 1958
    :goto_20
    move/from16 v32, v6

    .line 1959
    .line 1960
    goto/16 :goto_26

    .line 1961
    .line 1962
    :cond_39
    new-instance v2, Lwys;

    .line 1963
    .line 1964
    const/4 v4, 0x4

    .line 1965
    invoke-direct {v2, v4}, Lwym;-><init>(I)V

    .line 1966
    .line 1967
    .line 1968
    invoke-virtual {v3, v12}, Lhez;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 1969
    .line 1970
    .line 1971
    move-result-object v30

    .line 1972
    new-instance v25, Lhgl;

    .line 1973
    .line 1974
    const/16 v33, 0x0

    .line 1975
    .line 1976
    move/from16 v32, v6

    .line 1977
    .line 1978
    invoke-direct/range {v25 .. v33}, Lhgl;-><init>(Lpgo;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)V

    .line 1979
    .line 1980
    .line 1981
    move-object/from16 v9, v25

    .line 1982
    .line 1983
    move-object/from16 v6, v30

    .line 1984
    .line 1985
    invoke-virtual {v2, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 1986
    .line 1987
    .line 1988
    sget-object v9, Lovx;->z:Lomh;

    .line 1989
    .line 1990
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 1991
    .line 1992
    .line 1993
    move-result-object v9

    .line 1994
    check-cast v9, Ljava/lang/Long;

    .line 1995
    .line 1996
    invoke-virtual {v9}, Ljava/lang/Long;->intValue()I

    .line 1997
    .line 1998
    .line 1999
    move-result v9

    .line 2000
    const/4 v10, 0x3

    .line 2001
    if-eqz v9, :cond_3d

    .line 2002
    .line 2003
    const/4 v11, 0x1

    .line 2004
    if-eq v9, v11, :cond_3c

    .line 2005
    .line 2006
    const/4 v11, 0x2

    .line 2007
    if-eq v9, v11, :cond_3b

    .line 2008
    .line 2009
    if-eq v9, v10, :cond_3a

    .line 2010
    .line 2011
    const/4 v9, 0x0

    .line 2012
    goto :goto_21

    .line 2013
    :cond_3a
    sget-object v9, Lovy;->d:Lovy;

    .line 2014
    .line 2015
    goto :goto_21

    .line 2016
    :cond_3b
    sget-object v9, Lovy;->c:Lovy;

    .line 2017
    .line 2018
    goto :goto_21

    .line 2019
    :cond_3c
    sget-object v9, Lovy;->b:Lovy;

    .line 2020
    .line 2021
    goto :goto_21

    .line 2022
    :cond_3d
    sget-object v9, Lovy;->a:Lovy;

    .line 2023
    .line 2024
    :goto_21
    const-string v11, "getSmartEditCommands"

    .line 2025
    .line 2026
    const-string v12, "com/google/android/apps/inputmethod/libs/genaivoice/SmartEdit"

    .line 2027
    .line 2028
    const-string v13, "SmartEdit.java"

    .line 2029
    .line 2030
    if-nez v9, :cond_3e

    .line 2031
    .line 2032
    sget-object v6, Lhez;->a:Lxhg;

    .line 2033
    .line 2034
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 2035
    .line 2036
    .line 2037
    move-result-object v6

    .line 2038
    check-cast v6, Lxhd;

    .line 2039
    .line 2040
    const/16 v8, 0x1d0

    .line 2041
    .line 2042
    invoke-interface {v6, v12, v11, v8, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2043
    .line 2044
    .line 2045
    move-result-object v6

    .line 2046
    check-cast v6, Lxhd;

    .line 2047
    .line 2048
    const-string v8, "Invalid multi-hypotheses mode; returning top-1 only."

    .line 2049
    .line 2050
    invoke-interface {v6, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 2051
    .line 2052
    .line 2053
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 2054
    .line 2055
    .line 2056
    move-result-object v8

    .line 2057
    goto/16 :goto_26

    .line 2058
    .line 2059
    :cond_3e
    invoke-virtual {v9}, Lovy;->ordinal()I

    .line 2060
    .line 2061
    .line 2062
    move-result v14

    .line 2063
    const/4 v15, 0x1

    .line 2064
    if-eq v14, v15, :cond_3f

    .line 2065
    .line 2066
    const/4 v15, 0x2

    .line 2067
    if-eq v14, v15, :cond_3f

    .line 2068
    .line 2069
    if-ne v14, v10, :cond_43

    .line 2070
    .line 2071
    sget-object v6, Lhez;->a:Lxhg;

    .line 2072
    .line 2073
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 2074
    .line 2075
    .line 2076
    move-result-object v6

    .line 2077
    check-cast v6, Lxhd;

    .line 2078
    .line 2079
    const/16 v8, 0x1d6

    .line 2080
    .line 2081
    invoke-interface {v6, v12, v11, v8, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2082
    .line 2083
    .line 2084
    move-result-object v6

    .line 2085
    check-cast v6, Lxhd;

    .line 2086
    .line 2087
    const-string v8, "Unsupported multi-hypotheses mode; returning top-1 only."

    .line 2088
    .line 2089
    invoke-interface {v6, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 2090
    .line 2091
    .line 2092
    goto :goto_25

    .line 2093
    :cond_3f
    const/4 v10, 0x0

    .line 2094
    const/4 v14, 0x0

    .line 2095
    :goto_22
    iget-object v4, v8, Lher;->d:Laaxu;

    .line 2096
    .line 2097
    invoke-interface {v4}, Laaxu;->size()I

    .line 2098
    .line 2099
    .line 2100
    move-result v4

    .line 2101
    if-ge v10, v4, :cond_42

    .line 2102
    .line 2103
    add-int/lit8 v33, v10, 0x1

    .line 2104
    .line 2105
    iget-object v4, v8, Lher;->d:Laaxu;

    .line 2106
    .line 2107
    invoke-interface {v4, v10}, Laaxu;->get(I)Ljava/lang/Object;

    .line 2108
    .line 2109
    .line 2110
    move-result-object v4

    .line 2111
    check-cast v4, Ljava/lang/String;

    .line 2112
    .line 2113
    invoke-virtual {v3, v4}, Lhez;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 2114
    .line 2115
    .line 2116
    move-result-object v4

    .line 2117
    invoke-virtual {v4, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 2118
    .line 2119
    .line 2120
    move-result v10

    .line 2121
    if-eqz v10, :cond_40

    .line 2122
    .line 2123
    sget-object v4, Lhez;->a:Lxhg;

    .line 2124
    .line 2125
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 2126
    .line 2127
    .line 2128
    move-result-object v4

    .line 2129
    check-cast v4, Lxhd;

    .line 2130
    .line 2131
    const/16 v10, 0x1dd

    .line 2132
    .line 2133
    invoke-interface {v4, v12, v11, v10, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2134
    .line 2135
    .line 2136
    move-result-object v4

    .line 2137
    check-cast v4, Lxhd;

    .line 2138
    .line 2139
    const-string v10, "SmartEdit: top-1 and top-N are the same after formatting: Skipping [SDG]"

    .line 2140
    .line 2141
    invoke-interface {v4, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 2142
    .line 2143
    .line 2144
    goto :goto_24

    .line 2145
    :cond_40
    sget-object v10, Lovy;->b:Lovy;

    .line 2146
    .line 2147
    invoke-virtual {v9, v10}, Lovy;->equals(Ljava/lang/Object;)Z

    .line 2148
    .line 2149
    .line 2150
    move-result v10

    .line 2151
    const/4 v15, 0x1

    .line 2152
    if-ne v15, v10, :cond_41

    .line 2153
    .line 2154
    move-object/from16 v30, v6

    .line 2155
    .line 2156
    goto :goto_23

    .line 2157
    :cond_41
    move-object/from16 v30, v4

    .line 2158
    .line 2159
    :goto_23
    new-instance v25, Lhgl;

    .line 2160
    .line 2161
    invoke-direct/range {v25 .. v33}, Lhgl;-><init>(Lpgo;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;II)V

    .line 2162
    .line 2163
    .line 2164
    move-object/from16 v4, v25

    .line 2165
    .line 2166
    invoke-virtual {v2, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 2167
    .line 2168
    .line 2169
    add-int/lit8 v14, v14, 0x1

    .line 2170
    .line 2171
    :goto_24
    move/from16 v10, v33

    .line 2172
    .line 2173
    goto :goto_22

    .line 2174
    :cond_42
    if-lez v14, :cond_43

    .line 2175
    .line 2176
    sget-object v4, Lhez;->a:Lxhg;

    .line 2177
    .line 2178
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 2179
    .line 2180
    .line 2181
    move-result-object v4

    .line 2182
    check-cast v4, Lxhd;

    .line 2183
    .line 2184
    const/16 v6, 0x1f0

    .line 2185
    .line 2186
    invoke-interface {v4, v12, v11, v6, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2187
    .line 2188
    .line 2189
    move-result-object v4

    .line 2190
    check-cast v4, Lxhd;

    .line 2191
    .line 2192
    const-string v6, "Added %d hypotheses to command candidates (mode=%s) [SDG]"

    .line 2193
    .line 2194
    invoke-interface {v4, v6, v14, v9}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 2195
    .line 2196
    .line 2197
    :cond_43
    :goto_25
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 2198
    .line 2199
    .line 2200
    move-result-object v8

    .line 2201
    :goto_26
    invoke-interface {v5, v8}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 2202
    .line 2203
    .line 2204
    add-int/lit8 v6, v32, 0x1

    .line 2205
    .line 2206
    move-object/from16 v2, v23

    .line 2207
    .line 2208
    move-object/from16 v4, v26

    .line 2209
    .line 2210
    goto/16 :goto_1a

    .line 2211
    .line 2212
    :cond_44
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 2213
    .line 2214
    .line 2215
    move-result v2

    .line 2216
    const/4 v10, 0x0

    .line 2217
    if-eqz v2, :cond_45

    .line 2218
    .line 2219
    invoke-virtual {v3, v10}, Lhez;->e(Z)V

    .line 2220
    .line 2221
    .line 2222
    goto :goto_27

    .line 2223
    :cond_45
    iget-object v2, v3, Lhez;->i:Ljava/util/concurrent/Executor;

    .line 2224
    .line 2225
    new-instance v4, Lhey;

    .line 2226
    .line 2227
    invoke-direct {v4, v3, v5}, Lhey;-><init>(Lhez;Ljava/util/List;)V

    .line 2228
    .line 2229
    .line 2230
    invoke-interface {v2, v4}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 2231
    .line 2232
    .line 2233
    goto :goto_27

    .line 2234
    :cond_46
    const/4 v10, 0x0

    .line 2235
    :goto_27
    iget-object v2, v0, Lhew;->k:Ljava/util/List;

    .line 2236
    .line 2237
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 2238
    .line 2239
    .line 2240
    move-result v3

    .line 2241
    if-lez v3, :cond_47

    .line 2242
    .line 2243
    invoke-interface {v2, v10}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 2244
    .line 2245
    .line 2246
    :cond_47
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 2247
    .line 2248
    .line 2249
    :cond_48
    move-object/from16 v4, v21

    .line 2250
    .line 2251
    iput-object v4, v0, Lhew;->n:Ljava/lang/String;

    .line 2252
    .line 2253
    :cond_49
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    iput-object v0, p0, Lhew;->n:Ljava/lang/String;

    .line 4
    .line 5
    iget-object p0, p0, Lhew;->k:Ljava/util/List;

    .line 6
    .line 7
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 8
    .line 9
    .line 10
    return-void
.end method
