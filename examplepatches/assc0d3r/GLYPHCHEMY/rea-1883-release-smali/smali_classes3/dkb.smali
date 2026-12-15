.class public final Ldkb;
.super Ldka;
.source "PG"


# static fields
.field private static final f:Ladzj;

.field private static final g:Ladzj;

.field private static final h:Ladzj;

.field private static final i:Ladzj;

.field private static final j:Ladzj;


# instance fields
.field private final k:Ladzi;

.field private final l:Ladzg;

.field private m:I

.field private n:J

.field private o:I

.field private p:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Ladzj;->a:Ladzj;

    .line 2
    .line 3
    const-string v0, "\'\\"

    .line 4
    .line 5
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Ldkb;->f:Ladzj;

    .line 10
    .line 11
    const-string v0, "\"\\"

    .line 12
    .line 13
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Ldkb;->g:Ladzj;

    .line 18
    .line 19
    const-string v0, "{}[]:, \n\t\r\u000c/\\;#="

    .line 20
    .line 21
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Ldkb;->h:Ladzj;

    .line 26
    .line 27
    const-string v0, "\n\r"

    .line 28
    .line 29
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Ldkb;->i:Ladzj;

    .line 34
    .line 35
    const-string v0, "*/"

    .line 36
    .line 37
    invoke-static {v0}, Ladzx;->f(Ljava/lang/String;)Ladzj;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sput-object v0, Ldkb;->j:Ladzj;

    .line 42
    .line 43
    return-void
.end method

.method public constructor <init>(Ladzi;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ldka;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Ldkb;->m:I

    .line 6
    .line 7
    iput-object p1, p0, Ldkb;->k:Ladzi;

    .line 8
    .line 9
    check-cast p1, Laeai;

    .line 10
    .line 11
    iget-object p1, p1, Laeai;->b:Ladzg;

    .line 12
    .line 13
    iput-object p1, p0, Ldkb;->l:Ladzg;

    .line 14
    .line 15
    const/4 p1, 0x6

    .line 16
    invoke-virtual {p0, p1}, Ldka;->k(I)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method private final A(I)Z
    .locals 1

    .line 1
    const/16 v0, 0x9

    .line 2
    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    const/16 v0, 0xa

    .line 6
    .line 7
    if-eq p1, v0, :cond_1

    .line 8
    .line 9
    const/16 v0, 0xc

    .line 10
    .line 11
    if-eq p1, v0, :cond_1

    .line 12
    .line 13
    const/16 v0, 0xd

    .line 14
    .line 15
    if-eq p1, v0, :cond_1

    .line 16
    .line 17
    const/16 v0, 0x20

    .line 18
    .line 19
    if-eq p1, v0, :cond_1

    .line 20
    .line 21
    const/16 v0, 0x23

    .line 22
    .line 23
    if-eq p1, v0, :cond_0

    .line 24
    .line 25
    const/16 v0, 0x2c

    .line 26
    .line 27
    if-eq p1, v0, :cond_1

    .line 28
    .line 29
    const/16 v0, 0x2f

    .line 30
    .line 31
    if-eq p1, v0, :cond_0

    .line 32
    .line 33
    const/16 v0, 0x3d

    .line 34
    .line 35
    if-eq p1, v0, :cond_0

    .line 36
    .line 37
    const/16 v0, 0x7b

    .line 38
    .line 39
    if-eq p1, v0, :cond_1

    .line 40
    .line 41
    const/16 v0, 0x7d

    .line 42
    .line 43
    if-eq p1, v0, :cond_1

    .line 44
    .line 45
    const/16 v0, 0x3a

    .line 46
    .line 47
    if-eq p1, v0, :cond_1

    .line 48
    .line 49
    const/16 v0, 0x3b

    .line 50
    .line 51
    if-eq p1, v0, :cond_0

    .line 52
    .line 53
    packed-switch p1, :pswitch_data_0

    .line 54
    .line 55
    .line 56
    const/4 p0, 0x1

    .line 57
    goto :goto_0

    .line 58
    :cond_0
    :pswitch_0
    invoke-direct {p0}, Ldkb;->w()V

    .line 59
    .line 60
    .line 61
    :cond_1
    :pswitch_1
    const/4 p0, 0x0

    .line 62
    :goto_0
    return p0

    .line 63
    :pswitch_data_0
    .packed-switch 0x5b
        :pswitch_1
        :pswitch_0
        :pswitch_1
    .end packed-switch
.end method

.method private final B(Ljava/lang/String;Lgna;)I
    .locals 5

    .line 1
    iget-object p2, p2, Lgna;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p2, [Ljava/lang/String;

    .line 4
    .line 5
    array-length v0, p2

    .line 6
    const/4 v1, 0x0

    .line 7
    move v2, v1

    .line 8
    :goto_0
    const/4 v3, -0x1

    .line 9
    if-ge v2, v0, :cond_1

    .line 10
    .line 11
    aget-object v4, p2, v2

    .line 12
    .line 13
    invoke-virtual {p1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    if-eqz v4, :cond_0

    .line 18
    .line 19
    iput v1, p0, Ldkb;->m:I

    .line 20
    .line 21
    iget-object p2, p0, Ldkb;->d:[Ljava/lang/String;

    .line 22
    .line 23
    iget p0, p0, Ldkb;->b:I

    .line 24
    .line 25
    add-int/2addr p0, v3

    .line 26
    aput-object p1, p2, p0

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    move v2, v3

    .line 33
    :goto_1
    return v2
.end method

.method private final r()C
    .locals 8

    .line 1
    iget-object v0, p0, Ldkb;->k:Ladzi;

    .line 2
    .line 3
    const-wide/16 v1, 0x1

    .line 4
    .line 5
    invoke-interface {v0, v1, v2}, Ladzi;->D(J)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_c

    .line 10
    .line 11
    iget-object v1, p0, Ldkb;->l:Ladzg;

    .line 12
    .line 13
    invoke-virtual {v1}, Ladzg;->d()B

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/16 v3, 0xa

    .line 18
    .line 19
    if-eq v2, v3, :cond_a

    .line 20
    .line 21
    const/16 v4, 0x22

    .line 22
    .line 23
    if-eq v2, v4, :cond_a

    .line 24
    .line 25
    const/16 v4, 0x27

    .line 26
    .line 27
    if-eq v2, v4, :cond_a

    .line 28
    .line 29
    const/16 v4, 0x2f

    .line 30
    .line 31
    if-eq v2, v4, :cond_a

    .line 32
    .line 33
    const/16 v4, 0x5c

    .line 34
    .line 35
    if-eq v2, v4, :cond_a

    .line 36
    .line 37
    const/16 v4, 0x62

    .line 38
    .line 39
    if-eq v2, v4, :cond_9

    .line 40
    .line 41
    const/16 v4, 0x66

    .line 42
    .line 43
    if-eq v2, v4, :cond_8

    .line 44
    .line 45
    const/16 v5, 0x6e

    .line 46
    .line 47
    if-eq v2, v5, :cond_b

    .line 48
    .line 49
    const/16 v3, 0x72

    .line 50
    .line 51
    if-eq v2, v3, :cond_7

    .line 52
    .line 53
    const/16 v3, 0x74

    .line 54
    .line 55
    if-eq v2, v3, :cond_6

    .line 56
    .line 57
    const/16 v3, 0x75

    .line 58
    .line 59
    if-ne v2, v3, :cond_5

    .line 60
    .line 61
    const-wide/16 v2, 0x4

    .line 62
    .line 63
    invoke-interface {v0, v2, v3}, Ladzi;->D(J)Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-eqz v0, :cond_4

    .line 68
    .line 69
    const/4 v0, 0x0

    .line 70
    move v5, v0

    .line 71
    :goto_0
    const/4 v6, 0x4

    .line 72
    if-ge v0, v6, :cond_3

    .line 73
    .line 74
    shl-int/lit8 v5, v5, 0x4

    .line 75
    .line 76
    int-to-long v6, v0

    .line 77
    invoke-virtual {v1, v6, v7}, Ladzg;->c(J)B

    .line 78
    .line 79
    .line 80
    move-result v6

    .line 81
    int-to-char v5, v5

    .line 82
    const/16 v7, 0x30

    .line 83
    .line 84
    if-lt v6, v7, :cond_0

    .line 85
    .line 86
    const/16 v7, 0x39

    .line 87
    .line 88
    if-gt v6, v7, :cond_0

    .line 89
    .line 90
    add-int/lit8 v6, v6, -0x30

    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_0
    const/16 v7, 0x61

    .line 94
    .line 95
    if-lt v6, v7, :cond_1

    .line 96
    .line 97
    if-gt v6, v4, :cond_1

    .line 98
    .line 99
    add-int/lit8 v6, v6, -0x57

    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_1
    const/16 v7, 0x41

    .line 103
    .line 104
    if-lt v6, v7, :cond_2

    .line 105
    .line 106
    const/16 v7, 0x46

    .line 107
    .line 108
    if-gt v6, v7, :cond_2

    .line 109
    .line 110
    add-int/lit8 v6, v6, -0x37

    .line 111
    .line 112
    :goto_1
    add-int/2addr v5, v6

    .line 113
    int-to-char v5, v5

    .line 114
    add-int/lit8 v0, v0, 0x1

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_2
    invoke-virtual {v1, v2, v3}, Ladzg;->q(J)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    const-string v1, "\\u"

    .line 122
    .line 123
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-virtual {p0, v0}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    throw p0

    .line 132
    :cond_3
    invoke-virtual {v1, v2, v3}, Ladzg;->B(J)V

    .line 133
    .line 134
    .line 135
    move v3, v5

    .line 136
    goto :goto_2

    .line 137
    :cond_4
    new-instance v0, Ljava/io/EOFException;

    .line 138
    .line 139
    invoke-virtual {p0}, Ldka;->d()Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    const-string v1, "Unterminated escape sequence at path "

    .line 144
    .line 145
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    invoke-direct {v0, p0}, Ljava/io/EOFException;-><init>(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    throw v0

    .line 153
    :cond_5
    int-to-char v0, v2

    .line 154
    new-instance v1, Ljava/lang/StringBuilder;

    .line 155
    .line 156
    const-string v2, "Invalid escape sequence: \\"

    .line 157
    .line 158
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    invoke-virtual {p0, v0}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    throw p0

    .line 173
    :cond_6
    const/16 v3, 0x9

    .line 174
    .line 175
    goto :goto_2

    .line 176
    :cond_7
    const/16 v3, 0xd

    .line 177
    .line 178
    goto :goto_2

    .line 179
    :cond_8
    const/16 v3, 0xc

    .line 180
    .line 181
    goto :goto_2

    .line 182
    :cond_9
    const/16 v3, 0x8

    .line 183
    .line 184
    goto :goto_2

    .line 185
    :cond_a
    int-to-char v3, v2

    .line 186
    :cond_b
    :goto_2
    return v3

    .line 187
    :cond_c
    const-string v0, "Unterminated escape sequence"

    .line 188
    .line 189
    invoke-virtual {p0, v0}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    throw p0
.end method

.method private final s()I
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Ldkb;->c:[I

    .line 4
    .line 5
    iget v2, v0, Ldkb;->b:I

    .line 6
    .line 7
    const/4 v3, -0x1

    .line 8
    add-int/2addr v2, v3

    .line 9
    aget v4, v1, v2

    .line 10
    .line 11
    const/16 v7, 0x5d

    .line 12
    .line 13
    const/16 v9, 0x3b

    .line 14
    .line 15
    const/16 v10, 0x2c

    .line 16
    .line 17
    const/4 v11, 0x6

    .line 18
    const/4 v12, 0x3

    .line 19
    const-wide/16 v13, 0x0

    .line 20
    .line 21
    const/4 v15, 0x7

    .line 22
    const/4 v5, 0x4

    .line 23
    const/4 v6, 0x5

    .line 24
    const/4 v8, 0x2

    .line 25
    const/4 v3, 0x1

    .line 26
    if-ne v4, v3, :cond_0

    .line 27
    .line 28
    aput v8, v1, v2

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    if-ne v4, v8, :cond_3

    .line 32
    .line 33
    invoke-direct {v0, v3}, Ldkb;->t(Z)I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    iget-object v2, v0, Ldkb;->l:Ladzg;

    .line 38
    .line 39
    invoke-virtual {v2}, Ladzg;->d()B

    .line 40
    .line 41
    .line 42
    if-eq v1, v10, :cond_6

    .line 43
    .line 44
    if-eq v1, v9, :cond_2

    .line 45
    .line 46
    if-ne v1, v7, :cond_1

    .line 47
    .line 48
    move v8, v5

    .line 49
    goto/16 :goto_f

    .line 50
    .line 51
    :cond_1
    const-string v1, "Unterminated array"

    .line 52
    .line 53
    invoke-virtual {v0, v1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    throw v0

    .line 58
    :cond_2
    invoke-direct {v0}, Ldkb;->w()V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_3
    if-eq v4, v12, :cond_31

    .line 63
    .line 64
    if-eq v4, v6, :cond_31

    .line 65
    .line 66
    if-ne v4, v5, :cond_5

    .line 67
    .line 68
    aput v6, v1, v2

    .line 69
    .line 70
    invoke-direct {v0, v3}, Ldkb;->t(Z)I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    iget-object v2, v0, Ldkb;->l:Ladzg;

    .line 75
    .line 76
    invoke-virtual {v2}, Ladzg;->d()B

    .line 77
    .line 78
    .line 79
    const/16 v5, 0x3a

    .line 80
    .line 81
    if-eq v1, v5, :cond_6

    .line 82
    .line 83
    const/16 v5, 0x3d

    .line 84
    .line 85
    if-ne v1, v5, :cond_4

    .line 86
    .line 87
    invoke-direct {v0}, Ldkb;->w()V

    .line 88
    .line 89
    .line 90
    iget-object v1, v0, Ldkb;->k:Ladzi;

    .line 91
    .line 92
    const-wide/16 v6, 0x1

    .line 93
    .line 94
    invoke-interface {v1, v6, v7}, Ladzi;->D(J)Z

    .line 95
    .line 96
    .line 97
    move-result v1

    .line 98
    if-eqz v1, :cond_6

    .line 99
    .line 100
    invoke-virtual {v2, v13, v14}, Ladzg;->c(J)B

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    const/16 v6, 0x3e

    .line 105
    .line 106
    if-ne v1, v6, :cond_6

    .line 107
    .line 108
    invoke-virtual {v2}, Ladzg;->d()B

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_4
    const-string v1, "Expected \':\'"

    .line 113
    .line 114
    invoke-virtual {v0, v1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    throw v0

    .line 119
    :cond_5
    if-ne v4, v11, :cond_7

    .line 120
    .line 121
    aput v15, v1, v2

    .line 122
    .line 123
    :cond_6
    :goto_0
    const/4 v1, 0x0

    .line 124
    goto :goto_1

    .line 125
    :cond_7
    const/4 v1, 0x0

    .line 126
    if-ne v4, v15, :cond_9

    .line 127
    .line 128
    invoke-direct {v0, v1}, Ldkb;->t(Z)I

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    const/4 v6, -0x1

    .line 133
    if-ne v2, v6, :cond_8

    .line 134
    .line 135
    const/16 v1, 0x12

    .line 136
    .line 137
    goto/16 :goto_e

    .line 138
    .line 139
    :cond_8
    invoke-direct {v0}, Ldkb;->w()V

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_9
    const/16 v2, 0x8

    .line 144
    .line 145
    if-eq v4, v2, :cond_30

    .line 146
    .line 147
    :goto_1
    invoke-direct {v0, v3}, Ldkb;->t(Z)I

    .line 148
    .line 149
    .line 150
    move-result v2

    .line 151
    const/16 v6, 0x22

    .line 152
    .line 153
    if-eq v2, v6, :cond_2f

    .line 154
    .line 155
    const/16 v6, 0x27

    .line 156
    .line 157
    if-eq v2, v6, :cond_2e

    .line 158
    .line 159
    if-eq v2, v10, :cond_2c

    .line 160
    .line 161
    if-eq v2, v9, :cond_2c

    .line 162
    .line 163
    const/16 v6, 0x5b

    .line 164
    .line 165
    if-eq v2, v6, :cond_2b

    .line 166
    .line 167
    const/16 v5, 0x5d

    .line 168
    .line 169
    if-eq v2, v5, :cond_2a

    .line 170
    .line 171
    iget-object v4, v0, Ldkb;->l:Ladzg;

    .line 172
    .line 173
    const/16 v5, 0x7b

    .line 174
    .line 175
    if-eq v2, v5, :cond_29

    .line 176
    .line 177
    invoke-virtual {v4, v13, v14}, Ladzg;->c(J)B

    .line 178
    .line 179
    .line 180
    move-result v2

    .line 181
    const/16 v5, 0x74

    .line 182
    .line 183
    if-eq v2, v5, :cond_c

    .line 184
    .line 185
    const/16 v5, 0x54

    .line 186
    .line 187
    if-eq v2, v5, :cond_c

    .line 188
    .line 189
    const/16 v5, 0x66

    .line 190
    .line 191
    if-eq v2, v5, :cond_b

    .line 192
    .line 193
    const/16 v5, 0x46

    .line 194
    .line 195
    if-eq v2, v5, :cond_b

    .line 196
    .line 197
    const/16 v5, 0x6e

    .line 198
    .line 199
    if-eq v2, v5, :cond_a

    .line 200
    .line 201
    const/16 v5, 0x4e

    .line 202
    .line 203
    if-eq v2, v5, :cond_a

    .line 204
    .line 205
    move-wide/from16 v16, v13

    .line 206
    .line 207
    goto :goto_4

    .line 208
    :cond_a
    const-string v2, "NULL"

    .line 209
    .line 210
    const-string v5, "null"

    .line 211
    .line 212
    move v6, v15

    .line 213
    goto :goto_2

    .line 214
    :cond_b
    const-string v2, "FALSE"

    .line 215
    .line 216
    const-string v5, "false"

    .line 217
    .line 218
    move v6, v11

    .line 219
    goto :goto_2

    .line 220
    :cond_c
    const-string v2, "TRUE"

    .line 221
    .line 222
    const-string v5, "true"

    .line 223
    .line 224
    const/4 v6, 0x5

    .line 225
    :goto_2
    move v7, v3

    .line 226
    :goto_3
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 227
    .line 228
    .line 229
    move-result v9

    .line 230
    iget-object v10, v0, Ldkb;->k:Ladzi;

    .line 231
    .line 232
    if-ge v7, v9, :cond_e

    .line 233
    .line 234
    add-int/lit8 v9, v7, 0x1

    .line 235
    .line 236
    move-wide/from16 v16, v13

    .line 237
    .line 238
    int-to-long v13, v9

    .line 239
    invoke-interface {v10, v13, v14}, Ladzi;->D(J)Z

    .line 240
    .line 241
    .line 242
    move-result v10

    .line 243
    if-eqz v10, :cond_10

    .line 244
    .line 245
    int-to-long v13, v7

    .line 246
    invoke-virtual {v4, v13, v14}, Ladzg;->c(J)B

    .line 247
    .line 248
    .line 249
    move-result v10

    .line 250
    invoke-virtual {v5, v7}, Ljava/lang/String;->charAt(I)C

    .line 251
    .line 252
    .line 253
    move-result v13

    .line 254
    if-eq v10, v13, :cond_d

    .line 255
    .line 256
    invoke-virtual {v2, v7}, Ljava/lang/String;->charAt(I)C

    .line 257
    .line 258
    .line 259
    move-result v7

    .line 260
    if-ne v10, v7, :cond_10

    .line 261
    .line 262
    :cond_d
    move v7, v9

    .line 263
    move-wide/from16 v13, v16

    .line 264
    .line 265
    goto :goto_3

    .line 266
    :cond_e
    move-wide/from16 v16, v13

    .line 267
    .line 268
    add-int/lit8 v2, v9, 0x1

    .line 269
    .line 270
    int-to-long v13, v9

    .line 271
    int-to-long v1, v2

    .line 272
    invoke-interface {v10, v1, v2}, Ladzi;->D(J)Z

    .line 273
    .line 274
    .line 275
    move-result v1

    .line 276
    if-eqz v1, :cond_f

    .line 277
    .line 278
    invoke-virtual {v4, v13, v14}, Ladzg;->c(J)B

    .line 279
    .line 280
    .line 281
    move-result v1

    .line 282
    invoke-direct {v0, v1}, Ldkb;->A(I)Z

    .line 283
    .line 284
    .line 285
    move-result v1

    .line 286
    if-eqz v1, :cond_f

    .line 287
    .line 288
    const/4 v1, 0x0

    .line 289
    goto :goto_4

    .line 290
    :cond_f
    invoke-virtual {v4, v13, v14}, Ladzg;->B(J)V

    .line 291
    .line 292
    .line 293
    iput v6, v0, Ldkb;->m:I

    .line 294
    .line 295
    move v1, v6

    .line 296
    :cond_10
    :goto_4
    if-nez v1, :cond_28

    .line 297
    .line 298
    move v9, v3

    .line 299
    move-wide/from16 v5, v16

    .line 300
    .line 301
    const/4 v1, 0x0

    .line 302
    const/4 v2, 0x0

    .line 303
    const/4 v7, 0x0

    .line 304
    :goto_5
    iget-object v10, v0, Ldkb;->k:Ladzi;

    .line 305
    .line 306
    add-int/lit8 v13, v2, 0x1

    .line 307
    .line 308
    int-to-long v11, v13

    .line 309
    invoke-interface {v10, v11, v12}, Ladzi;->D(J)Z

    .line 310
    .line 311
    .line 312
    move-result v10

    .line 313
    if-eqz v10, :cond_18

    .line 314
    .line 315
    int-to-long v10, v2

    .line 316
    invoke-virtual {v4, v10, v11}, Ladzg;->c(J)B

    .line 317
    .line 318
    .line 319
    move-result v10

    .line 320
    const/16 v11, 0x2b

    .line 321
    .line 322
    if-eq v10, v11, :cond_24

    .line 323
    .line 324
    const/16 v11, 0x45

    .line 325
    .line 326
    if-eq v10, v11, :cond_22

    .line 327
    .line 328
    const/16 v11, 0x65

    .line 329
    .line 330
    if-eq v10, v11, :cond_22

    .line 331
    .line 332
    const/16 v11, 0x2d

    .line 333
    .line 334
    if-eq v10, v11, :cond_20

    .line 335
    .line 336
    const/16 v11, 0x2e

    .line 337
    .line 338
    if-eq v10, v11, :cond_1f

    .line 339
    .line 340
    const/16 v11, 0x30

    .line 341
    .line 342
    if-lt v10, v11, :cond_17

    .line 343
    .line 344
    const/16 v11, 0x39

    .line 345
    .line 346
    if-gt v10, v11, :cond_17

    .line 347
    .line 348
    if-eq v1, v3, :cond_16

    .line 349
    .line 350
    if-eqz v1, :cond_16

    .line 351
    .line 352
    if-ne v1, v8, :cond_13

    .line 353
    .line 354
    cmp-long v2, v5, v16

    .line 355
    .line 356
    if-eqz v2, :cond_26

    .line 357
    .line 358
    add-int/lit8 v10, v10, -0x30

    .line 359
    .line 360
    const-wide/16 v11, 0xa

    .line 361
    .line 362
    mul-long/2addr v11, v5

    .line 363
    const-wide v19, -0xcccccccccccccccL

    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    cmp-long v2, v5, v19

    .line 369
    .line 370
    int-to-long v14, v10

    .line 371
    sub-long/2addr v11, v14

    .line 372
    if-gtz v2, :cond_12

    .line 373
    .line 374
    if-nez v2, :cond_11

    .line 375
    .line 376
    cmp-long v2, v11, v5

    .line 377
    .line 378
    if-ltz v2, :cond_12

    .line 379
    .line 380
    :cond_11
    const/4 v2, 0x0

    .line 381
    goto :goto_6

    .line 382
    :cond_12
    move v2, v3

    .line 383
    :goto_6
    and-int/2addr v9, v2

    .line 384
    move-wide v5, v11

    .line 385
    goto/16 :goto_a

    .line 386
    .line 387
    :cond_13
    const/4 v2, 0x3

    .line 388
    if-ne v1, v2, :cond_14

    .line 389
    .line 390
    const/4 v1, 0x4

    .line 391
    goto/16 :goto_a

    .line 392
    .line 393
    :cond_14
    const/4 v2, 0x5

    .line 394
    if-eq v1, v2, :cond_15

    .line 395
    .line 396
    const/4 v14, 0x6

    .line 397
    if-ne v1, v14, :cond_25

    .line 398
    .line 399
    :cond_15
    const/4 v1, 0x7

    .line 400
    goto/16 :goto_a

    .line 401
    .line 402
    :cond_16
    add-int/lit8 v10, v10, -0x30

    .line 403
    .line 404
    neg-int v1, v10

    .line 405
    int-to-long v5, v1

    .line 406
    move v1, v8

    .line 407
    goto/16 :goto_a

    .line 408
    .line 409
    :cond_17
    invoke-direct {v0, v10}, Ldkb;->A(I)Z

    .line 410
    .line 411
    .line 412
    move-result v10

    .line 413
    if-nez v10, :cond_26

    .line 414
    .line 415
    :cond_18
    if-ne v1, v8, :cond_1d

    .line 416
    .line 417
    if-eqz v9, :cond_1c

    .line 418
    .line 419
    const-wide/high16 v9, -0x8000000000000000L

    .line 420
    .line 421
    cmp-long v1, v5, v9

    .line 422
    .line 423
    if-nez v1, :cond_19

    .line 424
    .line 425
    if-eqz v7, :cond_1c

    .line 426
    .line 427
    goto :goto_7

    .line 428
    :cond_19
    move v3, v7

    .line 429
    :goto_7
    cmp-long v1, v5, v16

    .line 430
    .line 431
    if-nez v1, :cond_1a

    .line 432
    .line 433
    if-nez v3, :cond_1c

    .line 434
    .line 435
    const/4 v3, 0x0

    .line 436
    :cond_1a
    int-to-long v1, v2

    .line 437
    if-nez v3, :cond_1b

    .line 438
    .line 439
    neg-long v5, v5

    .line 440
    :cond_1b
    iput-wide v5, v0, Ldkb;->n:J

    .line 441
    .line 442
    invoke-virtual {v4, v1, v2}, Ladzg;->B(J)V

    .line 443
    .line 444
    .line 445
    const/16 v1, 0x10

    .line 446
    .line 447
    iput v1, v0, Ldkb;->m:I

    .line 448
    .line 449
    goto :goto_8

    .line 450
    :cond_1c
    move v1, v8

    .line 451
    :cond_1d
    if-eq v1, v8, :cond_1e

    .line 452
    .line 453
    const/4 v3, 0x4

    .line 454
    if-eq v1, v3, :cond_1e

    .line 455
    .line 456
    const/4 v3, 0x7

    .line 457
    if-ne v1, v3, :cond_26

    .line 458
    .line 459
    :cond_1e
    iput v2, v0, Ldkb;->o:I

    .line 460
    .line 461
    const/16 v1, 0x11

    .line 462
    .line 463
    iput v1, v0, Ldkb;->m:I

    .line 464
    .line 465
    :goto_8
    move v8, v1

    .line 466
    goto :goto_b

    .line 467
    :cond_1f
    if-ne v1, v8, :cond_26

    .line 468
    .line 469
    const/4 v1, 0x3

    .line 470
    goto :goto_a

    .line 471
    :cond_20
    const/4 v14, 0x6

    .line 472
    if-nez v1, :cond_21

    .line 473
    .line 474
    move v1, v3

    .line 475
    move v7, v1

    .line 476
    goto :goto_a

    .line 477
    :cond_21
    const/4 v2, 0x5

    .line 478
    if-ne v1, v2, :cond_26

    .line 479
    .line 480
    goto :goto_9

    .line 481
    :cond_22
    const/4 v2, 0x5

    .line 482
    if-eq v1, v8, :cond_23

    .line 483
    .line 484
    const/4 v10, 0x4

    .line 485
    if-ne v1, v10, :cond_26

    .line 486
    .line 487
    :cond_23
    move v1, v2

    .line 488
    goto :goto_a

    .line 489
    :cond_24
    const/4 v2, 0x5

    .line 490
    const/4 v14, 0x6

    .line 491
    if-ne v1, v2, :cond_26

    .line 492
    .line 493
    :goto_9
    move v1, v14

    .line 494
    :cond_25
    :goto_a
    move v2, v13

    .line 495
    goto/16 :goto_5

    .line 496
    .line 497
    :cond_26
    const/4 v8, 0x0

    .line 498
    :goto_b
    if-nez v8, :cond_3a

    .line 499
    .line 500
    move-wide/from16 v1, v16

    .line 501
    .line 502
    invoke-virtual {v4, v1, v2}, Ladzg;->c(J)B

    .line 503
    .line 504
    .line 505
    move-result v1

    .line 506
    invoke-direct {v0, v1}, Ldkb;->A(I)Z

    .line 507
    .line 508
    .line 509
    move-result v1

    .line 510
    if-eqz v1, :cond_27

    .line 511
    .line 512
    invoke-direct {v0}, Ldkb;->w()V

    .line 513
    .line 514
    .line 515
    const/16 v1, 0xa

    .line 516
    .line 517
    iput v1, v0, Ldkb;->m:I

    .line 518
    .line 519
    const/16 v8, 0xa

    .line 520
    .line 521
    return v8

    .line 522
    :cond_27
    const-string v1, "Expected value"

    .line 523
    .line 524
    invoke-virtual {v0, v1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 525
    .line 526
    .line 527
    move-result-object v0

    .line 528
    throw v0

    .line 529
    :cond_28
    move v8, v1

    .line 530
    return v8

    .line 531
    :cond_29
    invoke-virtual {v4}, Ladzg;->d()B

    .line 532
    .line 533
    .line 534
    iput v3, v0, Ldkb;->m:I

    .line 535
    .line 536
    goto :goto_c

    .line 537
    :cond_2a
    if-ne v4, v3, :cond_2c

    .line 538
    .line 539
    iget-object v1, v0, Ldkb;->l:Ladzg;

    .line 540
    .line 541
    invoke-virtual {v1}, Ladzg;->d()B

    .line 542
    .line 543
    .line 544
    const/4 v3, 0x4

    .line 545
    iput v3, v0, Ldkb;->m:I

    .line 546
    .line 547
    const/4 v8, 0x4

    .line 548
    return v8

    .line 549
    :cond_2b
    iget-object v1, v0, Ldkb;->l:Ladzg;

    .line 550
    .line 551
    invoke-virtual {v1}, Ladzg;->d()B

    .line 552
    .line 553
    .line 554
    const/4 v2, 0x3

    .line 555
    iput v2, v0, Ldkb;->m:I

    .line 556
    .line 557
    goto :goto_d

    .line 558
    :cond_2c
    if-eq v4, v3, :cond_2d

    .line 559
    .line 560
    if-eq v4, v8, :cond_2d

    .line 561
    .line 562
    const-string v1, "Unexpected value"

    .line 563
    .line 564
    invoke-virtual {v0, v1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 565
    .line 566
    .line 567
    move-result-object v0

    .line 568
    throw v0

    .line 569
    :cond_2d
    invoke-direct {v0}, Ldkb;->w()V

    .line 570
    .line 571
    .line 572
    const/4 v3, 0x7

    .line 573
    iput v3, v0, Ldkb;->m:I

    .line 574
    .line 575
    :goto_c
    move v8, v3

    .line 576
    return v8

    .line 577
    :cond_2e
    invoke-direct {v0}, Ldkb;->w()V

    .line 578
    .line 579
    .line 580
    iget-object v1, v0, Ldkb;->l:Ladzg;

    .line 581
    .line 582
    invoke-virtual {v1}, Ladzg;->d()B

    .line 583
    .line 584
    .line 585
    const/16 v2, 0x8

    .line 586
    .line 587
    iput v2, v0, Ldkb;->m:I

    .line 588
    .line 589
    :goto_d
    move v8, v2

    .line 590
    return v8

    .line 591
    :cond_2f
    iget-object v1, v0, Ldkb;->l:Ladzg;

    .line 592
    .line 593
    invoke-virtual {v1}, Ladzg;->d()B

    .line 594
    .line 595
    .line 596
    const/16 v8, 0x9

    .line 597
    .line 598
    iput v8, v0, Ldkb;->m:I

    .line 599
    .line 600
    goto :goto_10

    .line 601
    :cond_30
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 602
    .line 603
    const-string v1, "JsonReader is closed"

    .line 604
    .line 605
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 606
    .line 607
    .line 608
    throw v0

    .line 609
    :cond_31
    move/from16 v18, v5

    .line 610
    .line 611
    aput v18, v1, v2

    .line 612
    .line 613
    const/16 v1, 0x7d

    .line 614
    .line 615
    const/4 v2, 0x5

    .line 616
    if-ne v4, v2, :cond_33

    .line 617
    .line 618
    invoke-direct {v0, v3}, Ldkb;->t(Z)I

    .line 619
    .line 620
    .line 621
    move-result v2

    .line 622
    iget-object v5, v0, Ldkb;->l:Ladzg;

    .line 623
    .line 624
    invoke-virtual {v5}, Ladzg;->d()B

    .line 625
    .line 626
    .line 627
    if-eq v2, v10, :cond_33

    .line 628
    .line 629
    if-eq v2, v9, :cond_32

    .line 630
    .line 631
    if-eq v2, v1, :cond_34

    .line 632
    .line 633
    const-string v1, "Unterminated object"

    .line 634
    .line 635
    invoke-virtual {v0, v1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    throw v0

    .line 640
    :cond_32
    invoke-direct {v0}, Ldkb;->w()V

    .line 641
    .line 642
    .line 643
    :cond_33
    invoke-direct {v0, v3}, Ldkb;->t(Z)I

    .line 644
    .line 645
    .line 646
    move-result v2

    .line 647
    const/16 v6, 0x22

    .line 648
    .line 649
    if-eq v2, v6, :cond_39

    .line 650
    .line 651
    const/16 v6, 0x27

    .line 652
    .line 653
    if-eq v2, v6, :cond_38

    .line 654
    .line 655
    const-string v3, "Expected name"

    .line 656
    .line 657
    if-eq v2, v1, :cond_36

    .line 658
    .line 659
    invoke-direct {v0}, Ldkb;->w()V

    .line 660
    .line 661
    .line 662
    int-to-char v1, v2

    .line 663
    invoke-direct {v0, v1}, Ldkb;->A(I)Z

    .line 664
    .line 665
    .line 666
    move-result v1

    .line 667
    if-eqz v1, :cond_35

    .line 668
    .line 669
    const/16 v1, 0xe

    .line 670
    .line 671
    :goto_e
    move v8, v1

    .line 672
    :cond_34
    :goto_f
    iput v8, v0, Ldkb;->m:I

    .line 673
    .line 674
    goto :goto_10

    .line 675
    :cond_35
    invoke-virtual {v0, v3}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 676
    .line 677
    .line 678
    move-result-object v0

    .line 679
    throw v0

    .line 680
    :cond_36
    const/4 v2, 0x5

    .line 681
    if-eq v4, v2, :cond_37

    .line 682
    .line 683
    iget-object v1, v0, Ldkb;->l:Ladzg;

    .line 684
    .line 685
    invoke-virtual {v1}, Ladzg;->d()B

    .line 686
    .line 687
    .line 688
    iput v8, v0, Ldkb;->m:I

    .line 689
    .line 690
    goto :goto_10

    .line 691
    :cond_37
    invoke-virtual {v0, v3}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    throw v0

    .line 696
    :cond_38
    iget-object v1, v0, Ldkb;->l:Ladzg;

    .line 697
    .line 698
    invoke-virtual {v1}, Ladzg;->d()B

    .line 699
    .line 700
    .line 701
    invoke-direct {v0}, Ldkb;->w()V

    .line 702
    .line 703
    .line 704
    const/16 v8, 0xc

    .line 705
    .line 706
    iput v8, v0, Ldkb;->m:I

    .line 707
    .line 708
    goto :goto_10

    .line 709
    :cond_39
    iget-object v1, v0, Ldkb;->l:Ladzg;

    .line 710
    .line 711
    invoke-virtual {v1}, Ladzg;->d()B

    .line 712
    .line 713
    .line 714
    const/16 v8, 0xd

    .line 715
    .line 716
    iput v8, v0, Ldkb;->m:I

    .line 717
    .line 718
    :cond_3a
    :goto_10
    return v8
.end method

.method private final t(Z)I
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v2, 0x0

    .line 4
    :goto_0
    iget-object v3, v0, Ldkb;->k:Ladzi;

    .line 5
    .line 6
    add-int/lit8 v4, v2, 0x1

    .line 7
    .line 8
    int-to-long v5, v4

    .line 9
    invoke-interface {v3, v5, v6}, Ladzi;->D(J)Z

    .line 10
    .line 11
    .line 12
    move-result v5

    .line 13
    if-eqz v5, :cond_10

    .line 14
    .line 15
    iget-object v5, v0, Ldkb;->l:Ladzg;

    .line 16
    .line 17
    int-to-long v7, v2

    .line 18
    invoke-virtual {v5, v7, v8}, Ladzg;->c(J)B

    .line 19
    .line 20
    .line 21
    move-result v7

    .line 22
    const/16 v8, 0xa

    .line 23
    .line 24
    if-eq v7, v8, :cond_f

    .line 25
    .line 26
    const/16 v8, 0x20

    .line 27
    .line 28
    if-eq v7, v8, :cond_f

    .line 29
    .line 30
    const/16 v8, 0xd

    .line 31
    .line 32
    if-eq v7, v8, :cond_f

    .line 33
    .line 34
    const/16 v8, 0x9

    .line 35
    .line 36
    if-eq v7, v8, :cond_f

    .line 37
    .line 38
    int-to-long v8, v2

    .line 39
    invoke-virtual {v5, v8, v9}, Ladzg;->B(J)V

    .line 40
    .line 41
    .line 42
    const/16 v2, 0x2f

    .line 43
    .line 44
    if-ne v7, v2, :cond_c

    .line 45
    .line 46
    const-wide/16 v7, 0x2

    .line 47
    .line 48
    invoke-interface {v3, v7, v8}, Ladzi;->D(J)Z

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    if-eqz v4, :cond_0

    .line 53
    .line 54
    invoke-direct {v0}, Ldkb;->w()V

    .line 55
    .line 56
    .line 57
    const-wide/16 v7, 0x1

    .line 58
    .line 59
    invoke-virtual {v5, v7, v8}, Ladzg;->c(J)B

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    const/16 v9, 0x2a

    .line 64
    .line 65
    if-eq v4, v9, :cond_2

    .line 66
    .line 67
    if-eq v4, v2, :cond_1

    .line 68
    .line 69
    :cond_0
    move v6, v2

    .line 70
    return v6

    .line 71
    :cond_1
    invoke-virtual {v5}, Ladzg;->d()B

    .line 72
    .line 73
    .line 74
    invoke-virtual {v5}, Ladzg;->d()B

    .line 75
    .line 76
    .line 77
    invoke-direct {v0}, Ldkb;->y()V

    .line 78
    .line 79
    .line 80
    goto/16 :goto_5

    .line 81
    .line 82
    :cond_2
    invoke-virtual {v5}, Ladzg;->d()B

    .line 83
    .line 84
    .line 85
    invoke-virtual {v5}, Ladzg;->d()B

    .line 86
    .line 87
    .line 88
    sget-object v10, Ldkb;->j:Ladzj;

    .line 89
    .line 90
    const-string v2, "bytes"

    .line 91
    .line 92
    if-nez v10, :cond_3

    .line 93
    .line 94
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    :cond_3
    invoke-virtual {v10}, Ladzj;->c()I

    .line 104
    .line 105
    .line 106
    move-result v15

    .line 107
    if-nez v10, :cond_4

    .line 108
    .line 109
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    :cond_4
    invoke-virtual {v10}, Ladzj;->c()I

    .line 113
    .line 114
    .line 115
    move-result v2

    .line 116
    int-to-long v11, v2

    .line 117
    int-to-long v13, v15

    .line 118
    const-wide/16 v18, 0x0

    .line 119
    .line 120
    move-wide/from16 v16, v11

    .line 121
    .line 122
    move-wide/from16 v20, v13

    .line 123
    .line 124
    invoke-static/range {v16 .. v21}, Ladzx;->k(JJJ)V

    .line 125
    .line 126
    .line 127
    check-cast v3, Laeai;

    .line 128
    .line 129
    iget-boolean v2, v3, Laeai;->c:Z

    .line 130
    .line 131
    if-nez v2, :cond_b

    .line 132
    .line 133
    const-wide/16 v11, 0x0

    .line 134
    .line 135
    :goto_1
    iget-object v9, v3, Laeai;->b:Ladzg;

    .line 136
    .line 137
    const-wide v13, 0x7fffffffffffffffL

    .line 138
    .line 139
    .line 140
    .line 141
    .line 142
    move-wide/from16 v1, v20

    .line 143
    .line 144
    invoke-static/range {v9 .. v15}, Laeas;->c(Ladzg;Ladzj;JJI)J

    .line 145
    .line 146
    .line 147
    move-result-wide v13

    .line 148
    const-wide/16 v17, -0x1

    .line 149
    .line 150
    cmp-long v4, v13, v17

    .line 151
    .line 152
    const/16 v19, -0x1

    .line 153
    .line 154
    const/4 v6, 0x1

    .line 155
    if-nez v4, :cond_8

    .line 156
    .line 157
    iget-wide v13, v9, Ladzg;->b:J

    .line 158
    .line 159
    sub-long v20, v13, v1

    .line 160
    .line 161
    move-wide/from16 v22, v7

    .line 162
    .line 163
    add-long v7, v20, v22

    .line 164
    .line 165
    const-wide v20, 0x7fffffffffffffffL

    .line 166
    .line 167
    .line 168
    .line 169
    .line 170
    cmp-long v4, v7, v20

    .line 171
    .line 172
    if-gez v4, :cond_7

    .line 173
    .line 174
    cmp-long v4, v13, v20

    .line 175
    .line 176
    if-gez v4, :cond_5

    .line 177
    .line 178
    move-wide/from16 v24, v7

    .line 179
    .line 180
    goto :goto_3

    .line 181
    :cond_5
    iget-wide v13, v9, Ladzg;->b:J

    .line 182
    .line 183
    sub-long/2addr v13, v11

    .line 184
    add-long v13, v13, v22

    .line 185
    .line 186
    invoke-static {v1, v2, v13, v14}, Ljava/lang/Math;->min(JJ)J

    .line 187
    .line 188
    .line 189
    move-result-wide v13

    .line 190
    long-to-int v4, v13

    .line 191
    add-int/lit8 v4, v4, -0x1

    .line 192
    .line 193
    if-gt v6, v4, :cond_7

    .line 194
    .line 195
    :goto_2
    iget-wide v13, v9, Ladzg;->b:J

    .line 196
    .line 197
    move-wide/from16 v24, v7

    .line 198
    .line 199
    int-to-long v6, v4

    .line 200
    sub-long/2addr v13, v6

    .line 201
    invoke-virtual {v9, v13, v14, v10, v4}, Ladzg;->I(JLadzj;I)Z

    .line 202
    .line 203
    .line 204
    move-result v6

    .line 205
    if-nez v6, :cond_6

    .line 206
    .line 207
    const/4 v6, 0x1

    .line 208
    if-eq v4, v6, :cond_7

    .line 209
    .line 210
    add-int/lit8 v4, v4, -0x1

    .line 211
    .line 212
    move-wide/from16 v7, v24

    .line 213
    .line 214
    goto :goto_2

    .line 215
    :cond_6
    const/4 v6, 0x1

    .line 216
    :goto_3
    iget-object v4, v3, Laeai;->a:Laeao;

    .line 217
    .line 218
    const-wide/16 v7, 0x2000

    .line 219
    .line 220
    invoke-interface {v4, v9, v7, v8}, Laeao;->b(Ladzg;J)J

    .line 221
    .line 222
    .line 223
    move-result-wide v7

    .line 224
    cmp-long v4, v7, v17

    .line 225
    .line 226
    if-eqz v4, :cond_7

    .line 227
    .line 228
    move-wide/from16 v7, v24

    .line 229
    .line 230
    invoke-static {v11, v12, v7, v8}, Ljava/lang/Math;->max(JJ)J

    .line 231
    .line 232
    .line 233
    move-result-wide v11

    .line 234
    move-wide/from16 v20, v1

    .line 235
    .line 236
    move-wide/from16 v7, v22

    .line 237
    .line 238
    goto :goto_1

    .line 239
    :cond_7
    move-wide/from16 v13, v17

    .line 240
    .line 241
    :cond_8
    cmp-long v1, v13, v17

    .line 242
    .line 243
    if-nez v1, :cond_9

    .line 244
    .line 245
    const/4 v6, 0x0

    .line 246
    :cond_9
    if-eqz v6, :cond_a

    .line 247
    .line 248
    invoke-virtual {v10}, Ladzj;->c()I

    .line 249
    .line 250
    .line 251
    move-result v1

    .line 252
    int-to-long v1, v1

    .line 253
    add-long/2addr v13, v1

    .line 254
    goto :goto_4

    .line 255
    :cond_a
    iget-wide v13, v5, Ladzg;->b:J

    .line 256
    .line 257
    :goto_4
    invoke-virtual {v5, v13, v14}, Ladzg;->B(J)V

    .line 258
    .line 259
    .line 260
    if-nez v6, :cond_d

    .line 261
    .line 262
    const-string v1, "Unterminated comment"

    .line 263
    .line 264
    invoke-virtual {v0, v1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    throw v0

    .line 269
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 270
    .line 271
    const-string v1, "closed"

    .line 272
    .line 273
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    throw v0

    .line 277
    :cond_c
    const/16 v1, 0x23

    .line 278
    .line 279
    if-ne v7, v1, :cond_e

    .line 280
    .line 281
    invoke-direct {v0}, Ldkb;->w()V

    .line 282
    .line 283
    .line 284
    invoke-direct {v0}, Ldkb;->y()V

    .line 285
    .line 286
    .line 287
    :cond_d
    :goto_5
    const/4 v2, 0x0

    .line 288
    goto :goto_6

    .line 289
    :cond_e
    move v6, v7

    .line 290
    goto :goto_7

    .line 291
    :cond_f
    move v2, v4

    .line 292
    :goto_6
    goto/16 :goto_0

    .line 293
    .line 294
    :cond_10
    const/16 v19, -0x1

    .line 295
    .line 296
    if-nez p1, :cond_11

    .line 297
    .line 298
    move/from16 v6, v19

    .line 299
    .line 300
    :goto_7
    return v6

    .line 301
    :cond_11
    new-instance v0, Ljava/io/EOFException;

    .line 302
    .line 303
    const-string v1, "End of input"

    .line 304
    .line 305
    invoke-direct {v0, v1}, Ljava/io/EOFException;-><init>(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    throw v0
.end method

.method private final u(Ladzj;)Ljava/lang/String;
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Ldkb;->k:Ladzi;

    .line 3
    .line 4
    invoke-interface {v1, p1}, Ladzi;->k(Ladzj;)J

    .line 5
    .line 6
    .line 7
    move-result-wide v1

    .line 8
    const-wide/16 v3, -0x1

    .line 9
    .line 10
    cmp-long v3, v1, v3

    .line 11
    .line 12
    if-eqz v3, :cond_3

    .line 13
    .line 14
    iget-object v3, p0, Ldkb;->l:Ladzg;

    .line 15
    .line 16
    invoke-virtual {v3, v1, v2}, Ladzg;->c(J)B

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    const/16 v5, 0x5c

    .line 21
    .line 22
    if-ne v4, v5, :cond_1

    .line 23
    .line 24
    if-nez v0, :cond_0

    .line 25
    .line 26
    new-instance v0, Ljava/lang/StringBuilder;

    .line 27
    .line 28
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 29
    .line 30
    .line 31
    :cond_0
    invoke-virtual {v3, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v3}, Ladzg;->d()B

    .line 39
    .line 40
    .line 41
    invoke-direct {p0}, Ldkb;->r()C

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    if-nez v0, :cond_2

    .line 50
    .line 51
    invoke-virtual {v3, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-virtual {v3}, Ladzg;->d()B

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_2
    invoke-virtual {v3, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 64
    .line 65
    .line 66
    invoke-virtual {v3}, Ladzg;->d()B

    .line 67
    .line 68
    .line 69
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    :goto_1
    return-object p0

    .line 74
    :cond_3
    const-string p1, "Unterminated string"

    .line 75
    .line 76
    invoke-virtual {p0, p1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    throw p0
.end method

.method private final v()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Ldkb;->k:Ladzi;

    .line 2
    .line 3
    sget-object v1, Ldkb;->h:Ladzj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ladzi;->k(Ladzj;)J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const-wide/16 v2, -0x1

    .line 10
    .line 11
    cmp-long v2, v0, v2

    .line 12
    .line 13
    iget-object p0, p0, Ldkb;->l:Ladzg;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, v0, v1}, Ladzg;->q(J)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {p0}, Ladzg;->p()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    return-object p0
.end method

.method private final w()V
    .locals 1

    .line 1
    const-string v0, "Use JsonReader.setLenient(true) to accept malformed JSON"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    throw p0
.end method

.method private final x(Ladzj;)V
    .locals 5

    .line 1
    :goto_0
    iget-object v0, p0, Ldkb;->k:Ladzi;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ladzi;->k(Ladzj;)J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    const-wide/16 v2, -0x1

    .line 8
    .line 9
    cmp-long v2, v0, v2

    .line 10
    .line 11
    if-eqz v2, :cond_1

    .line 12
    .line 13
    const-wide/16 v2, 0x1

    .line 14
    .line 15
    add-long/2addr v2, v0

    .line 16
    iget-object v4, p0, Ldkb;->l:Ladzg;

    .line 17
    .line 18
    invoke-virtual {v4, v0, v1}, Ladzg;->c(J)B

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    const/16 v1, 0x5c

    .line 23
    .line 24
    if-ne v0, v1, :cond_0

    .line 25
    .line 26
    invoke-virtual {v4, v2, v3}, Ladzg;->B(J)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p0}, Ldkb;->r()C

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {v4, v2, v3}, Ladzg;->B(J)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_1
    const-string p1, "Unterminated string"

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Ldka;->c(Ljava/lang/String;)Ldjz;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    throw p0
.end method

.method private final y()V
    .locals 4

    .line 1
    iget-object v0, p0, Ldkb;->k:Ladzi;

    .line 2
    .line 3
    sget-object v1, Ldkb;->i:Ladzj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ladzi;->k(Ladzj;)J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const-wide/16 v2, -0x1

    .line 10
    .line 11
    cmp-long v2, v0, v2

    .line 12
    .line 13
    iget-object p0, p0, Ldkb;->l:Ladzg;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    const-wide/16 v2, 0x1

    .line 18
    .line 19
    add-long/2addr v0, v2

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-wide v0, p0, Ladzg;->b:J

    .line 22
    .line 23
    :goto_0
    invoke-virtual {p0, v0, v1}, Ladzg;->B(J)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method private final z()V
    .locals 4

    .line 1
    iget-object v0, p0, Ldkb;->k:Ladzi;

    .line 2
    .line 3
    sget-object v1, Ldkb;->h:Ladzj;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ladzi;->k(Ladzj;)J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    const-wide/16 v2, -0x1

    .line 10
    .line 11
    cmp-long v2, v0, v2

    .line 12
    .line 13
    iget-object p0, p0, Ldkb;->l:Ladzg;

    .line 14
    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    iget-wide v0, p0, Ladzg;->b:J

    .line 18
    .line 19
    :cond_0
    invoke-virtual {p0, v0, v1}, Ladzg;->B(J)V

    .line 20
    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a()D
    .locals 8

    .line 1
    const-string v0, " at path "

    .line 2
    .line 3
    iget v1, p0, Ldkb;->m:I

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Ldkb;->s()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    :cond_0
    const/16 v2, 0x10

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    if-ne v1, v2, :cond_1

    .line 15
    .line 16
    iput v3, p0, Ldkb;->m:I

    .line 17
    .line 18
    iget-object v0, p0, Ldkb;->e:[I

    .line 19
    .line 20
    iget v1, p0, Ldkb;->b:I

    .line 21
    .line 22
    add-int/lit8 v1, v1, -0x1

    .line 23
    .line 24
    aget v2, v0, v1

    .line 25
    .line 26
    add-int/lit8 v2, v2, 0x1

    .line 27
    .line 28
    aput v2, v0, v1

    .line 29
    .line 30
    iget-wide v0, p0, Ldkb;->n:J

    .line 31
    .line 32
    long-to-double v0, v0

    .line 33
    goto :goto_1

    .line 34
    :cond_1
    const/16 v2, 0x11

    .line 35
    .line 36
    const-string v4, "Expected a double but was "

    .line 37
    .line 38
    const/16 v5, 0xb

    .line 39
    .line 40
    if-ne v1, v2, :cond_2

    .line 41
    .line 42
    iget-object v1, p0, Ldkb;->l:Ladzg;

    .line 43
    .line 44
    iget v2, p0, Ldkb;->o:I

    .line 45
    .line 46
    int-to-long v6, v2

    .line 47
    invoke-virtual {v1, v6, v7}, Ladzg;->q(J)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    iput-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_2
    const/16 v2, 0x9

    .line 55
    .line 56
    if-ne v1, v2, :cond_3

    .line 57
    .line 58
    sget-object v1, Ldkb;->g:Ladzj;

    .line 59
    .line 60
    invoke-direct {p0, v1}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    iput-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_3
    const/16 v2, 0x8

    .line 68
    .line 69
    if-ne v1, v2, :cond_4

    .line 70
    .line 71
    sget-object v1, Ldkb;->f:Ladzj;

    .line 72
    .line 73
    invoke-direct {p0, v1}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    iput-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_4
    const/16 v2, 0xa

    .line 81
    .line 82
    if-ne v1, v2, :cond_5

    .line 83
    .line 84
    invoke-direct {p0}, Ldkb;->v()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    iput-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_5
    if-ne v1, v5, :cond_7

    .line 92
    .line 93
    :goto_0
    iput v5, p0, Ldkb;->m:I

    .line 94
    .line 95
    :try_start_0
    iget-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 96
    .line 97
    invoke-static {v1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 98
    .line 99
    .line 100
    move-result-wide v1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 101
    invoke-static {v1, v2}, Ljava/lang/Double;->isNaN(D)Z

    .line 102
    .line 103
    .line 104
    move-result v4

    .line 105
    if-nez v4, :cond_6

    .line 106
    .line 107
    invoke-static {v1, v2}, Ljava/lang/Double;->isInfinite(D)Z

    .line 108
    .line 109
    .line 110
    move-result v4

    .line 111
    if-nez v4, :cond_6

    .line 112
    .line 113
    const/4 v0, 0x0

    .line 114
    iput-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 115
    .line 116
    iput v3, p0, Ldkb;->m:I

    .line 117
    .line 118
    iget-object v0, p0, Ldkb;->e:[I

    .line 119
    .line 120
    iget p0, p0, Ldkb;->b:I

    .line 121
    .line 122
    add-int/lit8 p0, p0, -0x1

    .line 123
    .line 124
    aget v3, v0, p0

    .line 125
    .line 126
    add-int/lit8 v3, v3, 0x1

    .line 127
    .line 128
    aput v3, v0, p0

    .line 129
    .line 130
    move-wide v0, v1

    .line 131
    :goto_1
    return-wide v0

    .line 132
    :cond_6
    new-instance v3, Ldjz;

    .line 133
    .line 134
    invoke-virtual {p0}, Ldka;->d()Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    new-instance v4, Ljava/lang/StringBuilder;

    .line 139
    .line 140
    const-string v5, "JSON forbids NaN and infinities: "

    .line 141
    .line 142
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {v4, v1, v2}, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    invoke-direct {v3, p0}, Ldjz;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    throw v3

    .line 162
    :catch_0
    new-instance v1, Ldjy;

    .line 163
    .line 164
    iget-object v2, p0, Ldkb;->p:Ljava/lang/String;

    .line 165
    .line 166
    invoke-virtual {p0}, Ldka;->d()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    new-instance v3, Ljava/lang/StringBuilder;

    .line 171
    .line 172
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 179
    .line 180
    .line 181
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    invoke-direct {v1, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    throw v1

    .line 192
    :cond_7
    new-instance v0, Ldjy;

    .line 193
    .line 194
    invoke-static {p0, v4}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    throw v0
.end method

.method public final b()I
    .locals 8

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0x10

    .line 10
    .line 11
    const-string v2, " at path "

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    const-string v4, "Expected an int but was "

    .line 15
    .line 16
    if-ne v0, v1, :cond_2

    .line 17
    .line 18
    iget-wide v0, p0, Ldkb;->n:J

    .line 19
    .line 20
    long-to-int v5, v0

    .line 21
    int-to-long v6, v5

    .line 22
    cmp-long v6, v0, v6

    .line 23
    .line 24
    if-nez v6, :cond_1

    .line 25
    .line 26
    iput v3, p0, Ldkb;->m:I

    .line 27
    .line 28
    iget-object v0, p0, Ldkb;->e:[I

    .line 29
    .line 30
    iget p0, p0, Ldkb;->b:I

    .line 31
    .line 32
    add-int/lit8 p0, p0, -0x1

    .line 33
    .line 34
    aget v1, v0, p0

    .line 35
    .line 36
    add-int/lit8 v1, v1, 0x1

    .line 37
    .line 38
    aput v1, v0, p0

    .line 39
    .line 40
    return v5

    .line 41
    :cond_1
    new-instance v3, Ldjy;

    .line 42
    .line 43
    invoke-virtual {p0}, Ldka;->d()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    new-instance v5, Ljava/lang/StringBuilder;

    .line 48
    .line 49
    invoke-direct {v5, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v5, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    invoke-virtual {v5, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-direct {v3, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw v3

    .line 69
    :cond_2
    const/16 v1, 0x11

    .line 70
    .line 71
    const/16 v5, 0xb

    .line 72
    .line 73
    if-ne v0, v1, :cond_3

    .line 74
    .line 75
    iget-object v0, p0, Ldkb;->l:Ladzg;

    .line 76
    .line 77
    iget v1, p0, Ldkb;->o:I

    .line 78
    .line 79
    int-to-long v6, v1

    .line 80
    invoke-virtual {v0, v6, v7}, Ladzg;->q(J)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    iput-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_3
    const/16 v1, 0x9

    .line 88
    .line 89
    if-eq v0, v1, :cond_5

    .line 90
    .line 91
    const/16 v1, 0x8

    .line 92
    .line 93
    if-ne v0, v1, :cond_4

    .line 94
    .line 95
    sget-object v0, Ldkb;->f:Ladzj;

    .line 96
    .line 97
    invoke-direct {p0, v0}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    goto :goto_0

    .line 102
    :cond_4
    if-eq v0, v5, :cond_6

    .line 103
    .line 104
    new-instance v0, Ldjy;

    .line 105
    .line 106
    invoke-static {p0, v4}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw v0

    .line 114
    :cond_5
    sget-object v0, Ldkb;->g:Ladzj;

    .line 115
    .line 116
    invoke-direct {p0, v0}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    :goto_0
    iput-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 121
    .line 122
    :try_start_0
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 123
    .line 124
    .line 125
    move-result v0

    .line 126
    iput v3, p0, Ldkb;->m:I

    .line 127
    .line 128
    iget-object v1, p0, Ldkb;->e:[I

    .line 129
    .line 130
    iget v6, p0, Ldkb;->b:I

    .line 131
    .line 132
    add-int/lit8 v6, v6, -0x1

    .line 133
    .line 134
    aget v7, v1, v6

    .line 135
    .line 136
    add-int/lit8 v7, v7, 0x1

    .line 137
    .line 138
    aput v7, v1, v6
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 139
    .line 140
    move v5, v0

    .line 141
    goto :goto_2

    .line 142
    :catch_0
    :cond_6
    :goto_1
    iput v5, p0, Ldkb;->m:I

    .line 143
    .line 144
    :try_start_1
    iget-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 145
    .line 146
    invoke-static {v0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 147
    .line 148
    .line 149
    move-result-wide v0
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_1

    .line 150
    double-to-int v5, v0

    .line 151
    int-to-double v6, v5

    .line 152
    cmpl-double v0, v6, v0

    .line 153
    .line 154
    if-nez v0, :cond_7

    .line 155
    .line 156
    const/4 v0, 0x0

    .line 157
    iput-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 158
    .line 159
    iput v3, p0, Ldkb;->m:I

    .line 160
    .line 161
    iget-object v0, p0, Ldkb;->e:[I

    .line 162
    .line 163
    iget p0, p0, Ldkb;->b:I

    .line 164
    .line 165
    add-int/lit8 p0, p0, -0x1

    .line 166
    .line 167
    aget v1, v0, p0

    .line 168
    .line 169
    add-int/lit8 v1, v1, 0x1

    .line 170
    .line 171
    aput v1, v0, p0

    .line 172
    .line 173
    :goto_2
    return v5

    .line 174
    :cond_7
    new-instance v0, Ldjy;

    .line 175
    .line 176
    iget-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 177
    .line 178
    invoke-virtual {p0}, Ldka;->d()Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    new-instance v3, Ljava/lang/StringBuilder;

    .line 183
    .line 184
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 188
    .line 189
    .line 190
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 191
    .line 192
    .line 193
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 194
    .line 195
    .line 196
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    throw v0

    .line 204
    :catch_1
    new-instance v0, Ldjy;

    .line 205
    .line 206
    iget-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 207
    .line 208
    invoke-virtual {p0}, Ldka;->d()Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    new-instance v3, Ljava/lang/StringBuilder;

    .line 213
    .line 214
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 218
    .line 219
    .line 220
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 221
    .line 222
    .line 223
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 224
    .line 225
    .line 226
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    throw v0
.end method

.method public final close()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput v0, p0, Ldkb;->m:I

    .line 3
    .line 4
    iget-object v1, p0, Ldkb;->c:[I

    .line 5
    .line 6
    const/16 v2, 0x8

    .line 7
    .line 8
    aput v2, v1, v0

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    iput v0, p0, Ldkb;->b:I

    .line 12
    .line 13
    iget-object v0, p0, Ldkb;->l:Ladzg;

    .line 14
    .line 15
    invoke-virtual {v0}, Ladzg;->z()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Ldkb;->k:Ladzi;

    .line 19
    .line 20
    invoke-interface {p0}, Ladzi;->close()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final e()Ljava/lang/String;
    .locals 2

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0xe

    .line 10
    .line 11
    if-ne v0, v1, :cond_1

    .line 12
    .line 13
    invoke-direct {p0}, Ldkb;->v()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const/16 v1, 0xd

    .line 19
    .line 20
    if-ne v0, v1, :cond_2

    .line 21
    .line 22
    sget-object v0, Ldkb;->g:Ladzj;

    .line 23
    .line 24
    invoke-direct {p0, v0}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    const/16 v1, 0xc

    .line 30
    .line 31
    if-ne v0, v1, :cond_3

    .line 32
    .line 33
    sget-object v0, Ldkb;->f:Ladzj;

    .line 34
    .line 35
    invoke-direct {p0, v0}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    goto :goto_0

    .line 40
    :cond_3
    const/16 v1, 0xf

    .line 41
    .line 42
    if-ne v0, v1, :cond_4

    .line 43
    .line 44
    iget-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 45
    .line 46
    :goto_0
    const/4 v1, 0x0

    .line 47
    iput v1, p0, Ldkb;->m:I

    .line 48
    .line 49
    iget-object v1, p0, Ldkb;->d:[Ljava/lang/String;

    .line 50
    .line 51
    iget p0, p0, Ldkb;->b:I

    .line 52
    .line 53
    add-int/lit8 p0, p0, -0x1

    .line 54
    .line 55
    aput-object v0, v1, p0

    .line 56
    .line 57
    return-object v0

    .line 58
    :cond_4
    new-instance v0, Ldjy;

    .line 59
    .line 60
    const-string v1, "Expected a name but was "

    .line 61
    .line 62
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw v0
.end method

.method public final f()Ljava/lang/String;
    .locals 3

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0xa

    .line 10
    .line 11
    if-ne v0, v1, :cond_1

    .line 12
    .line 13
    invoke-direct {p0}, Ldkb;->v()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const/16 v1, 0x9

    .line 19
    .line 20
    if-ne v0, v1, :cond_2

    .line 21
    .line 22
    sget-object v0, Ldkb;->g:Ladzj;

    .line 23
    .line 24
    invoke-direct {p0, v0}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    const/16 v1, 0x8

    .line 30
    .line 31
    if-ne v0, v1, :cond_3

    .line 32
    .line 33
    sget-object v0, Ldkb;->f:Ladzj;

    .line 34
    .line 35
    invoke-direct {p0, v0}, Ldkb;->u(Ladzj;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    goto :goto_0

    .line 40
    :cond_3
    const/16 v1, 0xb

    .line 41
    .line 42
    if-ne v0, v1, :cond_4

    .line 43
    .line 44
    iget-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 45
    .line 46
    const/4 v1, 0x0

    .line 47
    iput-object v1, p0, Ldkb;->p:Ljava/lang/String;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_4
    const/16 v1, 0x10

    .line 51
    .line 52
    if-ne v0, v1, :cond_5

    .line 53
    .line 54
    iget-wide v0, p0, Ldkb;->n:J

    .line 55
    .line 56
    invoke-static {v0, v1}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    goto :goto_0

    .line 61
    :cond_5
    const/16 v1, 0x11

    .line 62
    .line 63
    if-ne v0, v1, :cond_6

    .line 64
    .line 65
    iget-object v0, p0, Ldkb;->l:Ladzg;

    .line 66
    .line 67
    iget v1, p0, Ldkb;->o:I

    .line 68
    .line 69
    int-to-long v1, v1

    .line 70
    invoke-virtual {v0, v1, v2}, Ladzg;->q(J)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    :goto_0
    const/4 v1, 0x0

    .line 75
    iput v1, p0, Ldkb;->m:I

    .line 76
    .line 77
    iget-object v1, p0, Ldkb;->e:[I

    .line 78
    .line 79
    iget p0, p0, Ldkb;->b:I

    .line 80
    .line 81
    add-int/lit8 p0, p0, -0x1

    .line 82
    .line 83
    aget v2, v1, p0

    .line 84
    .line 85
    add-int/lit8 v2, v2, 0x1

    .line 86
    .line 87
    aput v2, v1, p0

    .line 88
    .line 89
    return-object v0

    .line 90
    :cond_6
    new-instance v0, Ldjy;

    .line 91
    .line 92
    const-string v1, "Expected a string but was "

    .line 93
    .line 94
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    throw v0
.end method

.method public final g()V
    .locals 3

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x3

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    invoke-virtual {p0, v0}, Ldka;->k(I)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Ldkb;->e:[I

    .line 17
    .line 18
    iget v1, p0, Ldkb;->b:I

    .line 19
    .line 20
    add-int/lit8 v1, v1, -0x1

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    aput v2, v0, v1

    .line 24
    .line 25
    iput v2, p0, Ldkb;->m:I

    .line 26
    .line 27
    return-void

    .line 28
    :cond_1
    new-instance v0, Ldjy;

    .line 29
    .line 30
    const-string v1, "Expected BEGIN_ARRAY but was "

    .line 31
    .line 32
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw v0
.end method

.method public final h()V
    .locals 2

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x1

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x3

    .line 13
    invoke-virtual {p0, v0}, Ldka;->k(I)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput v0, p0, Ldkb;->m:I

    .line 18
    .line 19
    return-void

    .line 20
    :cond_1
    new-instance v0, Ldjy;

    .line 21
    .line 22
    const-string v1, "Expected BEGIN_OBJECT but was "

    .line 23
    .line 24
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw v0
.end method

.method public final i()V
    .locals 3

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x4

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    iget v0, p0, Ldkb;->b:I

    .line 13
    .line 14
    add-int/lit8 v1, v0, -0x1

    .line 15
    .line 16
    iput v1, p0, Ldkb;->b:I

    .line 17
    .line 18
    iget-object v1, p0, Ldkb;->e:[I

    .line 19
    .line 20
    add-int/lit8 v0, v0, -0x2

    .line 21
    .line 22
    aget v2, v1, v0

    .line 23
    .line 24
    add-int/lit8 v2, v2, 0x1

    .line 25
    .line 26
    aput v2, v1, v0

    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    iput v0, p0, Ldkb;->m:I

    .line 30
    .line 31
    return-void

    .line 32
    :cond_1
    new-instance v0, Ldjy;

    .line 33
    .line 34
    const-string v1, "Expected END_ARRAY but was "

    .line 35
    .line 36
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw v0
.end method

.method public final j()V
    .locals 4

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x2

    .line 10
    if-ne v0, v1, :cond_1

    .line 11
    .line 12
    iget v0, p0, Ldkb;->b:I

    .line 13
    .line 14
    add-int/lit8 v1, v0, -0x1

    .line 15
    .line 16
    iput v1, p0, Ldkb;->b:I

    .line 17
    .line 18
    iget-object v2, p0, Ldkb;->d:[Ljava/lang/String;

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    aput-object v3, v2, v1

    .line 22
    .line 23
    iget-object v1, p0, Ldkb;->e:[I

    .line 24
    .line 25
    add-int/lit8 v0, v0, -0x2

    .line 26
    .line 27
    aget v2, v1, v0

    .line 28
    .line 29
    add-int/lit8 v2, v2, 0x1

    .line 30
    .line 31
    aput v2, v1, v0

    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    iput v0, p0, Ldkb;->m:I

    .line 35
    .line 36
    return-void

    .line 37
    :cond_1
    new-instance v0, Ldjy;

    .line 38
    .line 39
    const-string v1, "Expected END_OBJECT but was "

    .line 40
    .line 41
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw v0
.end method

.method public final l()V
    .locals 2

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0xe

    .line 10
    .line 11
    if-ne v0, v1, :cond_1

    .line 12
    .line 13
    invoke-direct {p0}, Ldkb;->z()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    const/16 v1, 0xd

    .line 18
    .line 19
    if-ne v0, v1, :cond_2

    .line 20
    .line 21
    sget-object v0, Ldkb;->g:Ladzj;

    .line 22
    .line 23
    invoke-direct {p0, v0}, Ldkb;->x(Ladzj;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_2
    const/16 v1, 0xc

    .line 28
    .line 29
    if-ne v0, v1, :cond_3

    .line 30
    .line 31
    sget-object v0, Ldkb;->f:Ladzj;

    .line 32
    .line 33
    invoke-direct {p0, v0}, Ldkb;->x(Ladzj;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_3
    const/16 v1, 0xf

    .line 38
    .line 39
    if-ne v0, v1, :cond_4

    .line 40
    .line 41
    :goto_0
    const/4 v0, 0x0

    .line 42
    iput v0, p0, Ldkb;->m:I

    .line 43
    .line 44
    iget-object v0, p0, Ldkb;->d:[Ljava/lang/String;

    .line 45
    .line 46
    iget p0, p0, Ldkb;->b:I

    .line 47
    .line 48
    add-int/lit8 p0, p0, -0x1

    .line 49
    .line 50
    const-string v1, "null"

    .line 51
    .line 52
    aput-object v1, v0, p0

    .line 53
    .line 54
    return-void

    .line 55
    :cond_4
    new-instance v0, Ldjy;

    .line 56
    .line 57
    const-string v1, "Expected a name but was "

    .line 58
    .line 59
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw v0
.end method

.method public final m()V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget v2, p0, Ldkb;->m:I

    .line 4
    .line 5
    if-nez v2, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Ldkb;->s()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    :cond_0
    const/4 v3, 0x3

    .line 12
    const/4 v4, 0x1

    .line 13
    if-ne v2, v3, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0, v4}, Ldka;->k(I)V

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_1
    if-ne v2, v4, :cond_2

    .line 20
    .line 21
    invoke-virtual {p0, v3}, Ldka;->k(I)V

    .line 22
    .line 23
    .line 24
    :goto_1
    add-int/lit8 v1, v1, 0x1

    .line 25
    .line 26
    goto/16 :goto_2

    .line 27
    .line 28
    :cond_2
    const/4 v3, 0x4

    .line 29
    const-string v5, "Expected a value but was "

    .line 30
    .line 31
    if-ne v2, v3, :cond_4

    .line 32
    .line 33
    add-int/lit8 v1, v1, -0x1

    .line 34
    .line 35
    if-ltz v1, :cond_3

    .line 36
    .line 37
    iget v2, p0, Ldkb;->b:I

    .line 38
    .line 39
    add-int/lit8 v2, v2, -0x1

    .line 40
    .line 41
    iput v2, p0, Ldkb;->b:I

    .line 42
    .line 43
    goto :goto_2

    .line 44
    :cond_3
    new-instance v0, Ldjy;

    .line 45
    .line 46
    invoke-static {p0, v5}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw v0

    .line 54
    :cond_4
    const/4 v3, 0x2

    .line 55
    if-ne v2, v3, :cond_6

    .line 56
    .line 57
    add-int/lit8 v1, v1, -0x1

    .line 58
    .line 59
    if-ltz v1, :cond_5

    .line 60
    .line 61
    iget v2, p0, Ldkb;->b:I

    .line 62
    .line 63
    add-int/lit8 v2, v2, -0x1

    .line 64
    .line 65
    iput v2, p0, Ldkb;->b:I

    .line 66
    .line 67
    goto :goto_2

    .line 68
    :cond_5
    new-instance v0, Ldjy;

    .line 69
    .line 70
    invoke-static {p0, v5}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw v0

    .line 78
    :cond_6
    const/16 v3, 0xe

    .line 79
    .line 80
    if-eq v2, v3, :cond_a

    .line 81
    .line 82
    const/16 v3, 0xa

    .line 83
    .line 84
    if-eq v2, v3, :cond_a

    .line 85
    .line 86
    const/16 v3, 0x9

    .line 87
    .line 88
    if-eq v2, v3, :cond_9

    .line 89
    .line 90
    const/16 v3, 0xd

    .line 91
    .line 92
    if-eq v2, v3, :cond_9

    .line 93
    .line 94
    const/16 v3, 0x8

    .line 95
    .line 96
    if-eq v2, v3, :cond_8

    .line 97
    .line 98
    const/16 v3, 0xc

    .line 99
    .line 100
    if-eq v2, v3, :cond_8

    .line 101
    .line 102
    const/16 v3, 0x11

    .line 103
    .line 104
    if-ne v2, v3, :cond_7

    .line 105
    .line 106
    iget-object v2, p0, Ldkb;->l:Ladzg;

    .line 107
    .line 108
    iget v3, p0, Ldkb;->o:I

    .line 109
    .line 110
    int-to-long v5, v3

    .line 111
    invoke-virtual {v2, v5, v6}, Ladzg;->B(J)V

    .line 112
    .line 113
    .line 114
    goto :goto_2

    .line 115
    :cond_7
    const/16 v3, 0x12

    .line 116
    .line 117
    if-ne v2, v3, :cond_b

    .line 118
    .line 119
    new-instance v0, Ldjy;

    .line 120
    .line 121
    invoke-static {p0, v5}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    throw v0

    .line 129
    :cond_8
    sget-object v2, Ldkb;->f:Ladzj;

    .line 130
    .line 131
    invoke-direct {p0, v2}, Ldkb;->x(Ladzj;)V

    .line 132
    .line 133
    .line 134
    goto :goto_2

    .line 135
    :cond_9
    sget-object v2, Ldkb;->g:Ladzj;

    .line 136
    .line 137
    invoke-direct {p0, v2}, Ldkb;->x(Ladzj;)V

    .line 138
    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_a
    invoke-direct {p0}, Ldkb;->z()V

    .line 142
    .line 143
    .line 144
    :cond_b
    :goto_2
    iput v0, p0, Ldkb;->m:I

    .line 145
    .line 146
    if-nez v1, :cond_c

    .line 147
    .line 148
    iget-object v0, p0, Ldkb;->e:[I

    .line 149
    .line 150
    iget v1, p0, Ldkb;->b:I

    .line 151
    .line 152
    add-int/lit8 v1, v1, -0x1

    .line 153
    .line 154
    aget v2, v0, v1

    .line 155
    .line 156
    add-int/2addr v2, v4

    .line 157
    aput v2, v0, v1

    .line 158
    .line 159
    iget-object p0, p0, Ldkb;->d:[Ljava/lang/String;

    .line 160
    .line 161
    const-string v0, "null"

    .line 162
    .line 163
    aput-object v0, p0, v1

    .line 164
    .line 165
    return-void

    .line 166
    :cond_c
    goto/16 :goto_0
.end method

.method public final n()Z
    .locals 1

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 p0, 0x2

    .line 10
    if-eq v0, p0, :cond_1

    .line 11
    .line 12
    const/4 p0, 0x4

    .line 13
    if-eq v0, p0, :cond_1

    .line 14
    .line 15
    const/16 p0, 0x12

    .line 16
    .line 17
    if-eq v0, p0, :cond_1

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final o()Z
    .locals 4

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/4 v1, 0x5

    .line 10
    const/4 v2, 0x1

    .line 11
    const/4 v3, 0x0

    .line 12
    if-ne v0, v1, :cond_1

    .line 13
    .line 14
    iput v3, p0, Ldkb;->m:I

    .line 15
    .line 16
    iget-object v0, p0, Ldkb;->e:[I

    .line 17
    .line 18
    iget p0, p0, Ldkb;->b:I

    .line 19
    .line 20
    add-int/lit8 p0, p0, -0x1

    .line 21
    .line 22
    aget v1, v0, p0

    .line 23
    .line 24
    add-int/2addr v1, v2

    .line 25
    aput v1, v0, p0

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    const/4 v1, 0x6

    .line 29
    if-ne v0, v1, :cond_2

    .line 30
    .line 31
    iput v3, p0, Ldkb;->m:I

    .line 32
    .line 33
    iget-object v0, p0, Ldkb;->e:[I

    .line 34
    .line 35
    iget p0, p0, Ldkb;->b:I

    .line 36
    .line 37
    add-int/lit8 p0, p0, -0x1

    .line 38
    .line 39
    aget v1, v0, p0

    .line 40
    .line 41
    add-int/2addr v1, v2

    .line 42
    aput v1, v0, p0

    .line 43
    .line 44
    move v2, v3

    .line 45
    :goto_0
    return v2

    .line 46
    :cond_2
    new-instance v0, Ldjy;

    .line 47
    .line 48
    const-string v1, "Expected a boolean but was "

    .line 49
    .line 50
    invoke-static {p0, v1}, Ldkc;->a(Ldkb;Ljava/lang/String;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    invoke-direct {v0, p0}, Ldjy;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw v0
.end method

.method public final p()I
    .locals 1

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    const/16 p0, 0xa

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :pswitch_0
    const/4 p0, 0x7

    .line 16
    goto :goto_0

    .line 17
    :pswitch_1
    const/4 p0, 0x5

    .line 18
    goto :goto_0

    .line 19
    :pswitch_2
    const/4 p0, 0x6

    .line 20
    goto :goto_0

    .line 21
    :pswitch_3
    const/16 p0, 0x9

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_4
    const/16 p0, 0x8

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_5
    const/4 p0, 0x2

    .line 28
    goto :goto_0

    .line 29
    :pswitch_6
    const/4 p0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :pswitch_7
    const/4 p0, 0x4

    .line 32
    goto :goto_0

    .line 33
    :pswitch_8
    const/4 p0, 0x3

    .line 34
    :goto_0
    return p0

    .line 35
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final q(Lgna;)I
    .locals 9

    .line 1
    iget v0, p0, Ldkb;->m:I

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Ldkb;->s()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    :cond_0
    const/16 v1, 0xc

    .line 10
    .line 11
    const/4 v2, -0x1

    .line 12
    if-lt v0, v1, :cond_8

    .line 13
    .line 14
    const/16 v1, 0xf

    .line 15
    .line 16
    if-gt v0, v1, :cond_8

    .line 17
    .line 18
    if-ne v0, v1, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Ldkb;->p:Ljava/lang/String;

    .line 21
    .line 22
    invoke-direct {p0, v0, p1}, Ldkb;->B(Ljava/lang/String;Lgna;)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    goto :goto_2

    .line 27
    :cond_1
    iget-object v0, p0, Ldkb;->k:Ladzi;

    .line 28
    .line 29
    iget-object v3, p1, Lgna;->b:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v0, Laeai;

    .line 32
    .line 33
    iget-boolean v4, v0, Laeai;->c:Z

    .line 34
    .line 35
    if-nez v4, :cond_7

    .line 36
    .line 37
    :goto_0
    iget-object v4, v0, Laeai;->b:Ladzg;

    .line 38
    .line 39
    move-object v5, v3

    .line 40
    check-cast v5, Ladzy;

    .line 41
    .line 42
    const/4 v6, 0x1

    .line 43
    invoke-static {v4, v5, v6}, Laeas;->a(Ladzg;Ladzy;Z)I

    .line 44
    .line 45
    .line 46
    move-result v6

    .line 47
    const/4 v7, -0x2

    .line 48
    if-eq v6, v7, :cond_2

    .line 49
    .line 50
    if-eq v6, v2, :cond_3

    .line 51
    .line 52
    iget-object v0, v5, Ladzy;->a:[Ladzj;

    .line 53
    .line 54
    aget-object v0, v0, v6

    .line 55
    .line 56
    invoke-virtual {v0}, Ladzj;->c()I

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    int-to-long v7, v0

    .line 61
    invoke-virtual {v4, v7, v8}, Ladzg;->B(J)V

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_2
    iget-object v5, v0, Laeai;->a:Laeao;

    .line 66
    .line 67
    const-wide/16 v6, 0x2000

    .line 68
    .line 69
    invoke-interface {v5, v4, v6, v7}, Laeao;->b(Ladzg;J)J

    .line 70
    .line 71
    .line 72
    move-result-wide v4

    .line 73
    const-wide/16 v6, -0x1

    .line 74
    .line 75
    cmp-long v4, v4, v6

    .line 76
    .line 77
    if-nez v4, :cond_6

    .line 78
    .line 79
    :cond_3
    move v6, v2

    .line 80
    :goto_1
    if-eq v6, v2, :cond_4

    .line 81
    .line 82
    const/4 v0, 0x0

    .line 83
    iput v0, p0, Ldkb;->m:I

    .line 84
    .line 85
    iget-object v0, p0, Ldkb;->d:[Ljava/lang/String;

    .line 86
    .line 87
    iget p0, p0, Ldkb;->b:I

    .line 88
    .line 89
    add-int/2addr p0, v2

    .line 90
    iget-object p1, p1, Lgna;->a:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast p1, [Ljava/lang/String;

    .line 93
    .line 94
    aget-object p1, p1, v6

    .line 95
    .line 96
    aput-object p1, v0, p0

    .line 97
    .line 98
    move v2, v6

    .line 99
    goto :goto_2

    .line 100
    :cond_4
    iget-object v0, p0, Ldkb;->d:[Ljava/lang/String;

    .line 101
    .line 102
    iget v3, p0, Ldkb;->b:I

    .line 103
    .line 104
    add-int/2addr v3, v2

    .line 105
    aget-object v0, v0, v3

    .line 106
    .line 107
    invoke-virtual {p0}, Ldkb;->e()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    invoke-direct {p0, v3, p1}, Ldkb;->B(Ljava/lang/String;Lgna;)I

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    if-ne p1, v2, :cond_5

    .line 116
    .line 117
    iput v1, p0, Ldkb;->m:I

    .line 118
    .line 119
    iput-object v3, p0, Ldkb;->p:Ljava/lang/String;

    .line 120
    .line 121
    iget-object p1, p0, Ldkb;->d:[Ljava/lang/String;

    .line 122
    .line 123
    iget p0, p0, Ldkb;->b:I

    .line 124
    .line 125
    add-int/2addr p0, v2

    .line 126
    aput-object v0, p1, p0

    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_5
    move v2, p1

    .line 130
    goto :goto_2

    .line 131
    :cond_6
    goto :goto_0

    .line 132
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 133
    .line 134
    const-string p1, "closed"

    .line 135
    .line 136
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    throw p0

    .line 140
    :cond_8
    :goto_2
    return v2
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Ldkb;->k:Ladzi;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v1, "JsonReader("

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 p0, 0x29

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method
