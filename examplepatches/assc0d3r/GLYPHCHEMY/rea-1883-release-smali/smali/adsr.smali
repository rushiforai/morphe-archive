.class public final Ladsr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/String;

.field public e:I

.field public final f:Ljava/util/List;

.field public g:Ljava/util/List;

.field public h:Ljava/lang/String;


# direct methods
.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Ladsr;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object v0, p0, Ladsr;->c:Ljava/lang/String;

    .line 9
    .line 10
    const/4 v1, -0x1

    .line 11
    iput v1, p0, Ladsr;->e:I

    .line 12
    .line 13
    filled-new-array {v0}, [Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    new-instance v1, Ljava/util/ArrayList;

    .line 18
    .line 19
    new-instance v2, Lacuk;

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v2, v0, v3}, Lacuk;-><init>([Ljava/lang/Object;Z)V

    .line 23
    .line 24
    .line 25
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 26
    .line 27
    .line 28
    iput-object v1, p0, Ladsr;->f:Ljava/util/List;

    .line 29
    .line 30
    return-void
.end method

.method private final d()I
    .locals 2

    .line 1
    iget v0, p0, Ladsr;->e:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-ne v0, v1, :cond_1

    .line 5
    .line 6
    iget-object p0, p0, Ladsr;->a:Ljava/lang/String;

    .line 7
    .line 8
    if-nez p0, :cond_0

    .line 9
    .line 10
    invoke-static {}, Lacyo;->g()V

    .line 11
    .line 12
    .line 13
    :cond_0
    invoke-static {p0}, Laeib;->g(Ljava/lang/String;)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    :cond_1
    return v0
.end method

.method private static final e(Ljava/lang/String;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-gt v1, v2, :cond_2

    .line 12
    .line 13
    const/16 v2, 0x26

    .line 14
    .line 15
    invoke-static {p0, v2, v1}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    const/4 v3, -0x1

    .line 20
    if-ne v2, v3, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    :cond_0
    const/16 v4, 0x3d

    .line 27
    .line 28
    invoke-static {p0, v4, v1}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    const-string v5, "substring(...)"

    .line 33
    .line 34
    if-eq v4, v3, :cond_1

    .line 35
    .line 36
    if-gt v4, v2, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0, v1, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    add-int/lit8 v4, v4, 0x1

    .line 49
    .line 50
    invoke-virtual {p0, v4, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_1
    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    const/4 v1, 0x0

    .line 72
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    :goto_1
    add-int/lit8 v1, v2, 0x1

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_2
    return-object v0
.end method


# virtual methods
.method public final a()Ladss;
    .locals 13

    .line 1
    iget-object v1, p0, Ladsr;->a:Ljava/lang/String;

    .line 2
    .line 3
    if-eqz v1, :cond_6

    .line 4
    .line 5
    iget-object v0, p0, Ladsr;->b:Ljava/lang/String;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x7

    .line 9
    invoke-static {v0, v2, v2, v2, v3}, Ladym;->c(Ljava/lang/String;IIZI)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v4, p0, Ladsr;->c:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {v4, v2, v2, v2, v3}, Ladym;->c(Ljava/lang/String;IIZI)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v4

    .line 19
    move v5, v3

    .line 20
    move-object v3, v4

    .line 21
    iget-object v4, p0, Ladsr;->d:Ljava/lang/String;

    .line 22
    .line 23
    if-eqz v4, :cond_5

    .line 24
    .line 25
    move v6, v5

    .line 26
    invoke-direct {p0}, Ladsr;->d()I

    .line 27
    .line 28
    .line 29
    move-result v5

    .line 30
    iget-object v7, p0, Ladsr;->f:Ljava/util/List;

    .line 31
    .line 32
    new-instance v8, Ljava/util/ArrayList;

    .line 33
    .line 34
    invoke-interface {v7}, Ljava/util/Collection;->size()I

    .line 35
    .line 36
    .line 37
    move-result v9

    .line 38
    invoke-direct {v8, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 39
    .line 40
    .line 41
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    :goto_0
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v9

    .line 49
    if-eqz v9, :cond_0

    .line 50
    .line 51
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v9

    .line 55
    check-cast v9, Ljava/lang/String;

    .line 56
    .line 57
    invoke-static {v9, v2, v2, v2, v6}, Ladym;->c(Ljava/lang/String;IIZI)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v9

    .line 61
    invoke-interface {v8, v9}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_0
    iget-object v7, p0, Ladsr;->g:Ljava/util/List;

    .line 66
    .line 67
    const/4 v8, 0x0

    .line 68
    if-eqz v7, :cond_2

    .line 69
    .line 70
    new-instance v9, Ljava/util/ArrayList;

    .line 71
    .line 72
    invoke-interface {v7}, Ljava/util/Collection;->size()I

    .line 73
    .line 74
    .line 75
    move-result v10

    .line 76
    invoke-direct {v9, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 77
    .line 78
    .line 79
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v10

    .line 87
    if-eqz v10, :cond_3

    .line 88
    .line 89
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v10

    .line 93
    check-cast v10, Ljava/lang/String;

    .line 94
    .line 95
    if-eqz v10, :cond_1

    .line 96
    .line 97
    const/4 v11, 0x1

    .line 98
    const/4 v12, 0x3

    .line 99
    invoke-static {v10, v2, v2, v11, v12}, Ladym;->c(Ljava/lang/String;IIZI)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v10

    .line 103
    goto :goto_2

    .line 104
    :cond_1
    move-object v10, v8

    .line 105
    :goto_2
    invoke-interface {v9, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_2
    move-object v9, v8

    .line 110
    :cond_3
    iget-object v7, p0, Ladsr;->h:Ljava/lang/String;

    .line 111
    .line 112
    if-eqz v7, :cond_4

    .line 113
    .line 114
    invoke-static {v7, v2, v2, v2, v6}, Ladym;->c(Ljava/lang/String;IIZI)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v8

    .line 118
    :cond_4
    move-object v7, v8

    .line 119
    invoke-virtual {p0}, Ladsr;->toString()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    move-object v2, v0

    .line 124
    new-instance v0, Ladss;

    .line 125
    .line 126
    move-object v6, v9

    .line 127
    invoke-direct/range {v0 .. v8}, Ladss;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/lang/String;Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    return-object v0

    .line 131
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 132
    .line 133
    const-string v0, "host == null"

    .line 134
    .line 135
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    throw p0

    .line 139
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 140
    .line 141
    const-string v0, "scheme == null"

    .line 142
    .line 143
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    throw p0
.end method

.method public final b(Ljava/lang/String;)V
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    const/4 v8, 0x0

    .line 5
    const/16 v9, 0x53

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x0

    .line 9
    const-string v4, " \"\'<>#"

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v6, 0x0

    .line 13
    const/4 v7, 0x1

    .line 14
    move-object v1, p1

    .line 15
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    invoke-static {p1}, Ladsr;->e(Ljava/lang/String;)Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    :cond_0
    iput-object v0, p0, Ladsr;->g:Ljava/util/List;

    .line 26
    .line 27
    return-void
.end method

.method public final c(Ladss;Ljava/lang/String;)V
    .locals 24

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
    if-nez v2, :cond_0

    .line 8
    .line 9
    const-string v3, "input"

    .line 10
    .line 11
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    sget v3, Ladto;->a:I

    .line 15
    .line 16
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    const/4 v10, 0x0

    .line 21
    invoke-static {v2, v10, v3}, Ladto;->d(Ljava/lang/String;II)I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 26
    .line 27
    .line 28
    move-result v4

    .line 29
    invoke-static {v2, v3, v4}, Ladto;->e(Ljava/lang/String;II)I

    .line 30
    .line 31
    .line 32
    move-result v11

    .line 33
    sub-int v4, v11, v3

    .line 34
    .line 35
    const/16 v12, 0x5b

    .line 36
    .line 37
    const/4 v5, 0x2

    .line 38
    const/16 v13, 0x3a

    .line 39
    .line 40
    const/4 v14, -0x1

    .line 41
    if-lt v4, v5, :cond_7

    .line 42
    .line 43
    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    const/16 v6, 0x41

    .line 48
    .line 49
    const/16 v7, 0x61

    .line 50
    .line 51
    if-lt v4, v7, :cond_1

    .line 52
    .line 53
    const/16 v8, 0x7a

    .line 54
    .line 55
    if-le v4, v8, :cond_2

    .line 56
    .line 57
    :cond_1
    if-lt v4, v6, :cond_7

    .line 58
    .line 59
    const/16 v8, 0x5a

    .line 60
    .line 61
    if-gt v4, v8, :cond_7

    .line 62
    .line 63
    :cond_2
    add-int/lit8 v4, v3, 0x1

    .line 64
    .line 65
    :goto_0
    if-ge v4, v11, :cond_7

    .line 66
    .line 67
    invoke-virtual {v2, v4}, Ljava/lang/String;->charAt(I)C

    .line 68
    .line 69
    .line 70
    move-result v8

    .line 71
    if-lt v8, v7, :cond_3

    .line 72
    .line 73
    const/16 v9, 0x7b

    .line 74
    .line 75
    if-lt v8, v9, :cond_6

    .line 76
    .line 77
    :cond_3
    if-lt v8, v6, :cond_4

    .line 78
    .line 79
    if-lt v8, v12, :cond_6

    .line 80
    .line 81
    :cond_4
    const/16 v9, 0x30

    .line 82
    .line 83
    if-lt v8, v9, :cond_5

    .line 84
    .line 85
    if-lt v8, v13, :cond_6

    .line 86
    .line 87
    :cond_5
    const/16 v9, 0x2b

    .line 88
    .line 89
    if-eq v8, v9, :cond_6

    .line 90
    .line 91
    const/16 v9, 0x2d

    .line 92
    .line 93
    if-eq v8, v9, :cond_6

    .line 94
    .line 95
    const/16 v9, 0x2e

    .line 96
    .line 97
    if-eq v8, v9, :cond_6

    .line 98
    .line 99
    if-eq v8, v13, :cond_8

    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_6
    add-int/lit8 v4, v4, 0x1

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_7
    :goto_1
    move v4, v14

    .line 106
    :cond_8
    const-string v15, "substring(...)"

    .line 107
    .line 108
    const/4 v6, 0x1

    .line 109
    if-eq v4, v14, :cond_b

    .line 110
    .line 111
    const-string v7, "https:"

    .line 112
    .line 113
    invoke-static {v2, v7, v3, v6}, Lacyo;->Z(Ljava/lang/String;Ljava/lang/String;IZ)Z

    .line 114
    .line 115
    .line 116
    move-result v7

    .line 117
    if-eqz v7, :cond_9

    .line 118
    .line 119
    const-string v4, "https"

    .line 120
    .line 121
    iput-object v4, v0, Ladsr;->a:Ljava/lang/String;

    .line 122
    .line 123
    add-int/lit8 v3, v3, 0x6

    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_9
    const-string v7, "http:"

    .line 127
    .line 128
    invoke-static {v2, v7, v3, v6}, Lacyo;->Z(Ljava/lang/String;Ljava/lang/String;IZ)Z

    .line 129
    .line 130
    .line 131
    move-result v7

    .line 132
    if-eqz v7, :cond_a

    .line 133
    .line 134
    const-string v4, "http"

    .line 135
    .line 136
    iput-object v4, v0, Ladsr;->a:Ljava/lang/String;

    .line 137
    .line 138
    add-int/lit8 v3, v3, 0x5

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 142
    .line 143
    invoke-virtual {v2, v10, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    invoke-static {v1, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    new-instance v2, Ljava/lang/StringBuilder;

    .line 151
    .line 152
    const-string v3, "Expected URL scheme \'http\' or \'https\' but was \'"

    .line 153
    .line 154
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 158
    .line 159
    .line 160
    const/16 v1, 0x27

    .line 161
    .line 162
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 163
    .line 164
    .line 165
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v1

    .line 169
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    throw v0

    .line 173
    :cond_b
    if-eqz v1, :cond_28

    .line 174
    .line 175
    iget-object v4, v1, Ladss;->a:Ljava/lang/String;

    .line 176
    .line 177
    iput-object v4, v0, Ladsr;->a:Ljava/lang/String;

    .line 178
    .line 179
    :goto_2
    move v4, v3

    .line 180
    move v7, v10

    .line 181
    :goto_3
    const/16 v8, 0x5c

    .line 182
    .line 183
    const/16 v9, 0x2f

    .line 184
    .line 185
    if-ge v4, v11, :cond_d

    .line 186
    .line 187
    invoke-virtual {v2, v4}, Ljava/lang/String;->charAt(I)C

    .line 188
    .line 189
    .line 190
    move-result v6

    .line 191
    if-eq v6, v9, :cond_c

    .line 192
    .line 193
    if-ne v6, v8, :cond_d

    .line 194
    .line 195
    :cond_c
    add-int/lit8 v7, v7, 0x1

    .line 196
    .line 197
    add-int/lit8 v4, v4, 0x1

    .line 198
    .line 199
    goto :goto_3

    .line 200
    :cond_d
    const/16 v4, 0x3f

    .line 201
    .line 202
    const/16 v6, 0x23

    .line 203
    .line 204
    if-ge v7, v5, :cond_10

    .line 205
    .line 206
    if-eqz v1, :cond_10

    .line 207
    .line 208
    iget-object v5, v0, Ladsr;->a:Ljava/lang/String;

    .line 209
    .line 210
    iget-object v14, v1, Ladss;->a:Ljava/lang/String;

    .line 211
    .line 212
    invoke-static {v14, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    if-eqz v5, :cond_10

    .line 217
    .line 218
    invoke-virtual {v1}, Ladss;->d()Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v5

    .line 222
    iput-object v5, v0, Ladsr;->b:Ljava/lang/String;

    .line 223
    .line 224
    invoke-virtual {v1}, Ladss;->a()Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object v5

    .line 228
    iput-object v5, v0, Ladsr;->c:Ljava/lang/String;

    .line 229
    .line 230
    iget-object v5, v1, Ladss;->b:Ljava/lang/String;

    .line 231
    .line 232
    iput-object v5, v0, Ladsr;->d:Ljava/lang/String;

    .line 233
    .line 234
    iget v5, v1, Ladss;->c:I

    .line 235
    .line 236
    iput v5, v0, Ladsr;->e:I

    .line 237
    .line 238
    iget-object v5, v0, Ladsr;->f:Ljava/util/List;

    .line 239
    .line 240
    invoke-interface {v5}, Ljava/util/List;->clear()V

    .line 241
    .line 242
    .line 243
    invoke-virtual {v1}, Ladss;->h()Ljava/util/List;

    .line 244
    .line 245
    .line 246
    move-result-object v7

    .line 247
    invoke-interface {v5, v7}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 248
    .line 249
    .line 250
    if-eq v3, v11, :cond_e

    .line 251
    .line 252
    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    .line 253
    .line 254
    .line 255
    move-result v5

    .line 256
    if-ne v5, v6, :cond_f

    .line 257
    .line 258
    :cond_e
    invoke-virtual {v1}, Ladss;->c()Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v1

    .line 262
    invoke-virtual {v0, v1}, Ladsr;->b(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    :cond_f
    move-object v1, v2

    .line 266
    const/16 v16, 0x1

    .line 267
    .line 268
    goto/16 :goto_b

    .line 269
    .line 270
    :cond_10
    add-int/2addr v3, v7

    .line 271
    move v14, v10

    .line 272
    move/from16 v18, v14

    .line 273
    .line 274
    :goto_4
    const-string v1, "@/\\?#"

    .line 275
    .line 276
    invoke-static {v2, v1, v3, v11}, Ladto;->b(Ljava/lang/String;Ljava/lang/String;II)I

    .line 277
    .line 278
    .line 279
    move-result v1

    .line 280
    if-eq v1, v11, :cond_15

    .line 281
    .line 282
    invoke-virtual {v2, v1}, Ljava/lang/String;->charAt(I)C

    .line 283
    .line 284
    .line 285
    move-result v5

    .line 286
    if-eq v5, v6, :cond_15

    .line 287
    .line 288
    if-eq v5, v9, :cond_15

    .line 289
    .line 290
    if-eq v5, v8, :cond_15

    .line 291
    .line 292
    if-eq v5, v4, :cond_15

    .line 293
    .line 294
    const/16 v7, 0x40

    .line 295
    .line 296
    if-eq v5, v7, :cond_11

    .line 297
    .line 298
    move-object v1, v2

    .line 299
    goto/16 :goto_7

    .line 300
    .line 301
    :cond_11
    const-string v5, "%40"

    .line 302
    .line 303
    if-nez v14, :cond_14

    .line 304
    .line 305
    move v7, v3

    .line 306
    invoke-static {v2, v13, v7, v1}, Ladto;->a(Ljava/lang/String;CII)I

    .line 307
    .line 308
    .line 309
    move-result v3

    .line 310
    const/4 v8, 0x0

    .line 311
    const/16 v9, 0x70

    .line 312
    .line 313
    const-string v4, " \"\':;<=>@[]^`{}|/\\?#"

    .line 314
    .line 315
    move-object/from16 v22, v5

    .line 316
    .line 317
    const/4 v5, 0x1

    .line 318
    const/4 v6, 0x0

    .line 319
    move v2, v7

    .line 320
    const/4 v7, 0x0

    .line 321
    move v10, v1

    .line 322
    move-object/from16 v12, v22

    .line 323
    .line 324
    const/16 v16, 0x1

    .line 325
    .line 326
    move-object/from16 v1, p2

    .line 327
    .line 328
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 329
    .line 330
    .line 331
    move-result-object v2

    .line 332
    if-eqz v18, :cond_12

    .line 333
    .line 334
    iget-object v1, v0, Ladsr;->b:Ljava/lang/String;

    .line 335
    .line 336
    new-instance v4, Ljava/lang/StringBuilder;

    .line 337
    .line 338
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 339
    .line 340
    .line 341
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 342
    .line 343
    .line 344
    invoke-virtual {v4, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 345
    .line 346
    .line 347
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 348
    .line 349
    .line 350
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 351
    .line 352
    .line 353
    move-result-object v2

    .line 354
    :cond_12
    iput-object v2, v0, Ladsr;->b:Ljava/lang/String;

    .line 355
    .line 356
    if-eq v3, v10, :cond_13

    .line 357
    .line 358
    add-int/lit8 v2, v3, 0x1

    .line 359
    .line 360
    const/4 v8, 0x0

    .line 361
    const/16 v9, 0x70

    .line 362
    .line 363
    const-string v4, " \"\':;<=>@[]^`{}|/\\?#"

    .line 364
    .line 365
    const/4 v5, 0x1

    .line 366
    const/4 v6, 0x0

    .line 367
    const/4 v7, 0x0

    .line 368
    move-object/from16 v1, p2

    .line 369
    .line 370
    move v3, v10

    .line 371
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 372
    .line 373
    .line 374
    move-result-object v2

    .line 375
    iput-object v2, v0, Ladsr;->c:Ljava/lang/String;

    .line 376
    .line 377
    move/from16 v6, v16

    .line 378
    .line 379
    goto :goto_5

    .line 380
    :cond_13
    move v3, v10

    .line 381
    move v6, v14

    .line 382
    :goto_5
    move-object/from16 v1, p2

    .line 383
    .line 384
    move v14, v6

    .line 385
    move/from16 v6, v16

    .line 386
    .line 387
    goto :goto_6

    .line 388
    :cond_14
    move v2, v3

    .line 389
    move-object v12, v5

    .line 390
    move v3, v1

    .line 391
    iget-object v10, v0, Ladsr;->c:Ljava/lang/String;

    .line 392
    .line 393
    const/4 v8, 0x0

    .line 394
    const/16 v9, 0x70

    .line 395
    .line 396
    const-string v4, " \"\':;<=>@[]^`{}|/\\?#"

    .line 397
    .line 398
    const/4 v5, 0x1

    .line 399
    const/4 v6, 0x0

    .line 400
    const/4 v7, 0x0

    .line 401
    move-object/from16 v1, p2

    .line 402
    .line 403
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v2

    .line 407
    new-instance v4, Ljava/lang/StringBuilder;

    .line 408
    .line 409
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 410
    .line 411
    .line 412
    invoke-virtual {v4, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 413
    .line 414
    .line 415
    invoke-virtual {v4, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 416
    .line 417
    .line 418
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 419
    .line 420
    .line 421
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 422
    .line 423
    .line 424
    move-result-object v2

    .line 425
    iput-object v2, v0, Ladsr;->c:Ljava/lang/String;

    .line 426
    .line 427
    move/from16 v6, v18

    .line 428
    .line 429
    :goto_6
    add-int/lit8 v2, v3, 0x1

    .line 430
    .line 431
    move v3, v2

    .line 432
    move/from16 v18, v6

    .line 433
    .line 434
    :goto_7
    move-object v2, v1

    .line 435
    const/16 v4, 0x3f

    .line 436
    .line 437
    const/16 v6, 0x23

    .line 438
    .line 439
    const/16 v8, 0x5c

    .line 440
    .line 441
    const/16 v9, 0x2f

    .line 442
    .line 443
    goto/16 :goto_4

    .line 444
    .line 445
    :cond_15
    move v10, v3

    .line 446
    const/16 v16, 0x1

    .line 447
    .line 448
    move v3, v1

    .line 449
    move-object v1, v2

    .line 450
    move v2, v10

    .line 451
    :goto_8
    if-ge v2, v3, :cond_18

    .line 452
    .line 453
    invoke-virtual {v1, v2}, Ljava/lang/String;->charAt(I)C

    .line 454
    .line 455
    .line 456
    move-result v4

    .line 457
    if-eq v4, v13, :cond_17

    .line 458
    .line 459
    const/16 v5, 0x5b

    .line 460
    .line 461
    if-ne v4, v5, :cond_16

    .line 462
    .line 463
    :goto_9
    add-int/lit8 v2, v2, 0x1

    .line 464
    .line 465
    if-ge v2, v3, :cond_16

    .line 466
    .line 467
    invoke-virtual {v1, v2}, Ljava/lang/String;->charAt(I)C

    .line 468
    .line 469
    .line 470
    move-result v4

    .line 471
    const/16 v6, 0x5d

    .line 472
    .line 473
    if-eq v4, v6, :cond_16

    .line 474
    .line 475
    goto :goto_9

    .line 476
    :cond_16
    add-int/lit8 v2, v2, 0x1

    .line 477
    .line 478
    goto :goto_8

    .line 479
    :cond_17
    move v12, v2

    .line 480
    goto :goto_a

    .line 481
    :cond_18
    move v12, v3

    .line 482
    :goto_a
    add-int/lit8 v2, v12, 0x1

    .line 483
    .line 484
    const/16 v13, 0x22

    .line 485
    .line 486
    const/4 v4, 0x4

    .line 487
    const/4 v5, 0x0

    .line 488
    if-ge v2, v3, :cond_1b

    .line 489
    .line 490
    invoke-static {v1, v10, v12, v5, v4}, Ladym;->c(Ljava/lang/String;IIZI)Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object v4

    .line 494
    invoke-static {v4}, Ladtn;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object v4

    .line 498
    iput-object v4, v0, Ladsr;->d:Ljava/lang/String;

    .line 499
    .line 500
    :try_start_0
    const-string v4, ""

    .line 501
    .line 502
    const/4 v8, 0x0

    .line 503
    const/16 v9, 0x78

    .line 504
    .line 505
    const/4 v5, 0x0

    .line 506
    const/4 v6, 0x0

    .line 507
    const/4 v7, 0x0

    .line 508
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 509
    .line 510
    .line 511
    move-result-object v4

    .line 512
    invoke-static {v4}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 513
    .line 514
    .line 515
    move-result v4
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 516
    if-lez v4, :cond_19

    .line 517
    .line 518
    const/high16 v5, 0x10000

    .line 519
    .line 520
    if-lt v4, v5, :cond_1a

    .line 521
    .line 522
    :catch_0
    :cond_19
    const/4 v4, -0x1

    .line 523
    :cond_1a
    iput v4, v0, Ladsr;->e:I

    .line 524
    .line 525
    const/4 v5, -0x1

    .line 526
    if-ne v4, v5, :cond_1d

    .line 527
    .line 528
    invoke-virtual {v1, v2, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    invoke-static {v0, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    new-instance v1, Ljava/lang/StringBuilder;

    .line 536
    .line 537
    const-string v2, "Invalid URL port: \""

    .line 538
    .line 539
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 540
    .line 541
    .line 542
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 543
    .line 544
    .line 545
    invoke-virtual {v1, v13}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 546
    .line 547
    .line 548
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 549
    .line 550
    .line 551
    move-result-object v0

    .line 552
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 553
    .line 554
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 555
    .line 556
    .line 557
    throw v1

    .line 558
    :cond_1b
    invoke-static {v1, v10, v12, v5, v4}, Ladym;->c(Ljava/lang/String;IIZI)Ljava/lang/String;

    .line 559
    .line 560
    .line 561
    move-result-object v2

    .line 562
    invoke-static {v2}, Ladtn;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 563
    .line 564
    .line 565
    move-result-object v2

    .line 566
    iput-object v2, v0, Ladsr;->d:Ljava/lang/String;

    .line 567
    .line 568
    iget-object v2, v0, Ladsr;->a:Ljava/lang/String;

    .line 569
    .line 570
    if-nez v2, :cond_1c

    .line 571
    .line 572
    invoke-static {}, Lacyo;->g()V

    .line 573
    .line 574
    .line 575
    :cond_1c
    invoke-static {v2}, Laeib;->g(Ljava/lang/String;)I

    .line 576
    .line 577
    .line 578
    move-result v2

    .line 579
    iput v2, v0, Ladsr;->e:I

    .line 580
    .line 581
    :cond_1d
    iget-object v2, v0, Ladsr;->d:Ljava/lang/String;

    .line 582
    .line 583
    if-eqz v2, :cond_27

    .line 584
    .line 585
    :goto_b
    const-string v2, "?#"

    .line 586
    .line 587
    invoke-static {v1, v2, v3, v11}, Ladto;->b(Ljava/lang/String;Ljava/lang/String;II)I

    .line 588
    .line 589
    .line 590
    move-result v10

    .line 591
    if-eq v3, v10, :cond_24

    .line 592
    .line 593
    invoke-virtual {v1, v3}, Ljava/lang/String;->charAt(I)C

    .line 594
    .line 595
    .line 596
    move-result v2

    .line 597
    const-string v12, ""

    .line 598
    .line 599
    const/16 v4, 0x2f

    .line 600
    .line 601
    if-eq v2, v4, :cond_1e

    .line 602
    .line 603
    const/16 v4, 0x5c

    .line 604
    .line 605
    if-eq v2, v4, :cond_1e

    .line 606
    .line 607
    iget-object v2, v0, Ladsr;->f:Ljava/util/List;

    .line 608
    .line 609
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 610
    .line 611
    .line 612
    move-result v4

    .line 613
    const/16 v17, -0x1

    .line 614
    .line 615
    add-int/lit8 v4, v4, -0x1

    .line 616
    .line 617
    invoke-interface {v2, v4, v12}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 618
    .line 619
    .line 620
    goto :goto_c

    .line 621
    :cond_1e
    iget-object v2, v0, Ladsr;->f:Ljava/util/List;

    .line 622
    .line 623
    invoke-interface {v2}, Ljava/util/List;->clear()V

    .line 624
    .line 625
    .line 626
    invoke-interface {v2, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 627
    .line 628
    .line 629
    add-int/lit8 v3, v3, 0x1

    .line 630
    .line 631
    :goto_c
    move v2, v3

    .line 632
    :goto_d
    if-ge v2, v10, :cond_24

    .line 633
    .line 634
    const-string v3, "/\\"

    .line 635
    .line 636
    invoke-static {v1, v3, v2, v10}, Ladto;->b(Ljava/lang/String;Ljava/lang/String;II)I

    .line 637
    .line 638
    .line 639
    move-result v3

    .line 640
    const/4 v8, 0x0

    .line 641
    const/16 v9, 0x70

    .line 642
    .line 643
    const-string v4, " \"<>^`{}|/\\?#"

    .line 644
    .line 645
    const/4 v5, 0x1

    .line 646
    const/4 v6, 0x0

    .line 647
    const/4 v7, 0x0

    .line 648
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 649
    .line 650
    .line 651
    move-result-object v2

    .line 652
    const-string v4, "."

    .line 653
    .line 654
    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 655
    .line 656
    .line 657
    move-result v4

    .line 658
    if-nez v4, :cond_22

    .line 659
    .line 660
    const-string v4, "%2e"

    .line 661
    .line 662
    invoke-static {v2, v4}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 663
    .line 664
    .line 665
    move-result v4

    .line 666
    if-nez v4, :cond_22

    .line 667
    .line 668
    const-string v4, ".."

    .line 669
    .line 670
    invoke-static {v2, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 671
    .line 672
    .line 673
    move-result v4

    .line 674
    if-nez v4, :cond_20

    .line 675
    .line 676
    const-string v4, "%2e."

    .line 677
    .line 678
    invoke-static {v2, v4}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 679
    .line 680
    .line 681
    move-result v4

    .line 682
    if-nez v4, :cond_20

    .line 683
    .line 684
    const-string v4, ".%2e"

    .line 685
    .line 686
    invoke-static {v2, v4}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 687
    .line 688
    .line 689
    move-result v4

    .line 690
    if-nez v4, :cond_20

    .line 691
    .line 692
    const-string v4, "%2e%2e"

    .line 693
    .line 694
    invoke-static {v2, v4}, Lacyo;->aq(Ljava/lang/String;Ljava/lang/String;)Z

    .line 695
    .line 696
    .line 697
    move-result v4

    .line 698
    if-nez v4, :cond_20

    .line 699
    .line 700
    iget-object v4, v0, Ladsr;->f:Ljava/util/List;

    .line 701
    .line 702
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 703
    .line 704
    .line 705
    move-result v5

    .line 706
    const/16 v17, -0x1

    .line 707
    .line 708
    add-int/lit8 v5, v5, -0x1

    .line 709
    .line 710
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 711
    .line 712
    .line 713
    move-result-object v5

    .line 714
    check-cast v5, Ljava/lang/CharSequence;

    .line 715
    .line 716
    invoke-interface {v5}, Ljava/lang/CharSequence;->length()I

    .line 717
    .line 718
    .line 719
    move-result v5

    .line 720
    if-nez v5, :cond_1f

    .line 721
    .line 722
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 723
    .line 724
    .line 725
    move-result v5

    .line 726
    add-int/lit8 v5, v5, -0x1

    .line 727
    .line 728
    invoke-interface {v4, v5, v2}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 729
    .line 730
    .line 731
    goto :goto_e

    .line 732
    :cond_1f
    invoke-interface {v4, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 733
    .line 734
    .line 735
    :goto_e
    if-ge v3, v10, :cond_22

    .line 736
    .line 737
    invoke-interface {v4, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 738
    .line 739
    .line 740
    goto :goto_f

    .line 741
    :cond_20
    iget-object v2, v0, Ladsr;->f:Ljava/util/List;

    .line 742
    .line 743
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 744
    .line 745
    .line 746
    move-result v4

    .line 747
    const/16 v17, -0x1

    .line 748
    .line 749
    add-int/lit8 v4, v4, -0x1

    .line 750
    .line 751
    invoke-interface {v2, v4}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 752
    .line 753
    .line 754
    move-result-object v4

    .line 755
    check-cast v4, Ljava/lang/String;

    .line 756
    .line 757
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 758
    .line 759
    .line 760
    move-result v4

    .line 761
    if-nez v4, :cond_21

    .line 762
    .line 763
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 764
    .line 765
    .line 766
    move-result v4

    .line 767
    if-nez v4, :cond_21

    .line 768
    .line 769
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 770
    .line 771
    .line 772
    move-result v4

    .line 773
    add-int/lit8 v4, v4, -0x1

    .line 774
    .line 775
    invoke-interface {v2, v4, v12}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 776
    .line 777
    .line 778
    goto :goto_f

    .line 779
    :cond_21
    invoke-interface {v2, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 780
    .line 781
    .line 782
    :cond_22
    :goto_f
    if-ge v3, v10, :cond_23

    .line 783
    .line 784
    add-int/lit8 v3, v3, 0x1

    .line 785
    .line 786
    :cond_23
    move v2, v3

    .line 787
    goto/16 :goto_d

    .line 788
    .line 789
    :cond_24
    if-ge v10, v11, :cond_25

    .line 790
    .line 791
    invoke-virtual {v1, v10}, Ljava/lang/String;->charAt(I)C

    .line 792
    .line 793
    .line 794
    move-result v2

    .line 795
    const/16 v3, 0x3f

    .line 796
    .line 797
    if-ne v2, v3, :cond_25

    .line 798
    .line 799
    const/16 v12, 0x23

    .line 800
    .line 801
    invoke-static {v1, v12, v10, v11}, Ladto;->a(Ljava/lang/String;CII)I

    .line 802
    .line 803
    .line 804
    move-result v3

    .line 805
    add-int/lit8 v2, v10, 0x1

    .line 806
    .line 807
    const/4 v8, 0x0

    .line 808
    const/16 v9, 0x50

    .line 809
    .line 810
    const-string v4, " \"\'<>#"

    .line 811
    .line 812
    const/4 v5, 0x1

    .line 813
    const/4 v6, 0x0

    .line 814
    const/4 v7, 0x1

    .line 815
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 816
    .line 817
    .line 818
    move-result-object v2

    .line 819
    invoke-static {v2}, Ladsr;->e(Ljava/lang/String;)Ljava/util/List;

    .line 820
    .line 821
    .line 822
    move-result-object v2

    .line 823
    iput-object v2, v0, Ladsr;->g:Ljava/util/List;

    .line 824
    .line 825
    move v10, v3

    .line 826
    goto :goto_10

    .line 827
    :cond_25
    const/16 v12, 0x23

    .line 828
    .line 829
    :goto_10
    if-ge v10, v11, :cond_26

    .line 830
    .line 831
    invoke-virtual {v1, v10}, Ljava/lang/String;->charAt(I)C

    .line 832
    .line 833
    .line 834
    move-result v2

    .line 835
    if-ne v2, v12, :cond_26

    .line 836
    .line 837
    add-int/lit8 v2, v10, 0x1

    .line 838
    .line 839
    const/4 v8, 0x1

    .line 840
    const/16 v9, 0x30

    .line 841
    .line 842
    const-string v4, ""

    .line 843
    .line 844
    const/4 v5, 0x1

    .line 845
    const/4 v6, 0x0

    .line 846
    const/4 v7, 0x0

    .line 847
    move v3, v11

    .line 848
    invoke-static/range {v1 .. v9}, Ladym;->b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;

    .line 849
    .line 850
    .line 851
    move-result-object v1

    .line 852
    iput-object v1, v0, Ladsr;->h:Ljava/lang/String;

    .line 853
    .line 854
    :cond_26
    return-void

    .line 855
    :cond_27
    invoke-virtual {v1, v10, v12}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 856
    .line 857
    .line 858
    move-result-object v0

    .line 859
    invoke-static {v0, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 860
    .line 861
    .line 862
    new-instance v1, Ljava/lang/StringBuilder;

    .line 863
    .line 864
    const-string v2, "Invalid URL host: \""

    .line 865
    .line 866
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 867
    .line 868
    .line 869
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 870
    .line 871
    .line 872
    invoke-virtual {v1, v13}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 873
    .line 874
    .line 875
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 876
    .line 877
    .line 878
    move-result-object v0

    .line 879
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 880
    .line 881
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 882
    .line 883
    .line 884
    throw v1

    .line 885
    :cond_28
    move-object v1, v2

    .line 886
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 887
    .line 888
    .line 889
    move-result v0

    .line 890
    const/4 v2, 0x6

    .line 891
    if-le v0, v2, :cond_29

    .line 892
    .line 893
    invoke-static {v1, v2}, Lacyo;->aA(Ljava/lang/String;I)Ljava/lang/String;

    .line 894
    .line 895
    .line 896
    move-result-object v0

    .line 897
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 898
    .line 899
    .line 900
    move-result-object v0

    .line 901
    const-string v1, "..."

    .line 902
    .line 903
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 904
    .line 905
    .line 906
    move-result-object v0

    .line 907
    goto :goto_11

    .line 908
    :cond_29
    move-object v0, v1

    .line 909
    :goto_11
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 910
    .line 911
    .line 912
    move-result-object v0

    .line 913
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 914
    .line 915
    const-string v2, "Expected URL scheme \'http\' or \'https\' but no scheme was found for "

    .line 916
    .line 917
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 918
    .line 919
    .line 920
    move-result-object v0

    .line 921
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 922
    .line 923
    .line 924
    throw v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Ladsr;->a:Ljava/lang/String;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, "://"

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const-string v1, "//"

    .line 20
    .line 21
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    :goto_0
    iget-object v1, p0, Ladsr;->b:Ljava/lang/String;

    .line 25
    .line 26
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    const/16 v2, 0x3a

    .line 31
    .line 32
    if-gtz v1, :cond_1

    .line 33
    .line 34
    iget-object v1, p0, Ladsr;->c:Ljava/lang/String;

    .line 35
    .line 36
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-lez v1, :cond_3

    .line 41
    .line 42
    :cond_1
    iget-object v1, p0, Ladsr;->b:Ljava/lang/String;

    .line 43
    .line 44
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    iget-object v1, p0, Ladsr;->c:Ljava/lang/String;

    .line 48
    .line 49
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-lez v1, :cond_2

    .line 54
    .line 55
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget-object v1, p0, Ladsr;->c:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    :cond_2
    const/16 v1, 0x40

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    :cond_3
    iget-object v1, p0, Ladsr;->d:Ljava/lang/String;

    .line 69
    .line 70
    const/4 v3, 0x0

    .line 71
    if-eqz v1, :cond_5

    .line 72
    .line 73
    invoke-static {v1, v2, v3}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-ltz v1, :cond_4

    .line 78
    .line 79
    const/16 v1, 0x5b

    .line 80
    .line 81
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    iget-object v1, p0, Ladsr;->d:Ljava/lang/String;

    .line 85
    .line 86
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    const/16 v1, 0x5d

    .line 90
    .line 91
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_4
    iget-object v1, p0, Ladsr;->d:Ljava/lang/String;

    .line 96
    .line 97
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    :cond_5
    :goto_1
    iget v1, p0, Ladsr;->e:I

    .line 101
    .line 102
    const/4 v4, -0x1

    .line 103
    if-ne v1, v4, :cond_6

    .line 104
    .line 105
    iget-object v1, p0, Ladsr;->a:Ljava/lang/String;

    .line 106
    .line 107
    if-eqz v1, :cond_8

    .line 108
    .line 109
    :cond_6
    invoke-direct {p0}, Ladsr;->d()I

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    iget-object v4, p0, Ladsr;->a:Ljava/lang/String;

    .line 114
    .line 115
    if-eqz v4, :cond_7

    .line 116
    .line 117
    invoke-static {v4}, Laeib;->g(Ljava/lang/String;)I

    .line 118
    .line 119
    .line 120
    move-result v4

    .line 121
    if-eq v1, v4, :cond_8

    .line 122
    .line 123
    :cond_7
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    :cond_8
    iget-object v1, p0, Ladsr;->f:Ljava/util/List;

    .line 130
    .line 131
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    :goto_2
    if-ge v3, v2, :cond_9

    .line 136
    .line 137
    const/16 v4, 0x2f

    .line 138
    .line 139
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v4

    .line 146
    check-cast v4, Ljava/lang/String;

    .line 147
    .line 148
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    add-int/lit8 v3, v3, 0x1

    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_9
    iget-object v1, p0, Ladsr;->g:Ljava/util/List;

    .line 155
    .line 156
    if-eqz v1, :cond_b

    .line 157
    .line 158
    const/16 v1, 0x3f

    .line 159
    .line 160
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    iget-object v1, p0, Ladsr;->g:Ljava/util/List;

    .line 164
    .line 165
    if-nez v1, :cond_a

    .line 166
    .line 167
    invoke-static {}, Lacyo;->g()V

    .line 168
    .line 169
    .line 170
    :cond_a
    invoke-static {v1, v0}, Laeib;->i(Ljava/util/List;Ljava/lang/StringBuilder;)V

    .line 171
    .line 172
    .line 173
    :cond_b
    iget-object v1, p0, Ladsr;->h:Ljava/lang/String;

    .line 174
    .line 175
    if-eqz v1, :cond_c

    .line 176
    .line 177
    const/16 v1, 0x23

    .line 178
    .line 179
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    iget-object p0, p0, Ladsr;->h:Ljava/lang/String;

    .line 183
    .line 184
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    :cond_c
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    return-object p0
.end method
