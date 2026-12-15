.class public final Ladym;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:[C


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    new-array v0, v0, [C

    .line 4
    .line 5
    fill-array-data v0, :array_0

    .line 6
    .line 7
    .line 8
    sput-object v0, Ladym;->a:[C

    .line 9
    .line 10
    return-void

    .line 11
    :array_0
    .array-data 2
        0x30s
        0x31s
        0x32s
        0x33s
        0x34s
        0x35s
        0x36s
        0x37s
        0x38s
        0x39s
        0x41s
        0x42s
        0x43s
        0x44s
        0x45s
        0x46s
    .end array-data
.end method

.method public static final a(Ljava/lang/String;II)Z
    .locals 2

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    add-int/lit8 v0, p1, 0x2

    .line 7
    .line 8
    if-ge v0, p2, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    const/16 v1, 0x25

    .line 15
    .line 16
    if-ne p2, v1, :cond_0

    .line 17
    .line 18
    const/4 p2, 0x1

    .line 19
    add-int/2addr p1, p2

    .line 20
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    invoke-static {p1}, Ladto;->f(C)I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    const/4 v1, -0x1

    .line 29
    if-eq p1, v1, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    invoke-static {p0}, Ladto;->f(C)I

    .line 36
    .line 37
    .line 38
    move-result p0

    .line 39
    if-ne p0, v1, :cond_1

    .line 40
    .line 41
    :cond_0
    const/4 p2, 0x0

    .line 42
    :cond_1
    return p2
.end method

.method public static synthetic b(Ljava/lang/String;IILjava/lang/String;ZZZZI)Ljava/lang/String;
    .locals 17

    move-object/from16 v0, p0

    move-object/from16 v1, p3

    and-int/lit8 v2, p8, 0x2

    if-eqz v2, :cond_0

    .line 1
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    move-result v2

    goto :goto_0

    :cond_0
    move/from16 v2, p2

    :goto_0
    and-int/lit8 v3, p8, 0x8

    const/4 v4, 0x0

    const/4 v5, 0x1

    if-eqz v3, :cond_1

    move v3, v4

    goto :goto_1

    :cond_1
    move v3, v5

    :goto_1
    and-int v3, v3, p4

    and-int/lit8 v6, p8, 0x10

    if-eqz v6, :cond_2

    move v6, v4

    goto :goto_2

    :cond_2
    move v6, v5

    :goto_2
    and-int v6, v6, p5

    and-int/lit8 v7, p8, 0x20

    if-eqz v7, :cond_3

    move v7, v4

    goto :goto_3

    :cond_3
    move v7, v5

    :goto_3
    and-int v7, v7, p6

    and-int/lit8 v8, p8, 0x40

    if-eqz v8, :cond_4

    move v8, v4

    goto :goto_4

    :cond_4
    move v8, v5

    :goto_4
    and-int v8, v8, p7

    const-string v9, "<this>"

    if-nez v0, :cond_5

    .line 2
    invoke-static {v9}, Lacyo;->i(Ljava/lang/String;)V

    :cond_5
    and-int/lit8 v10, p8, 0x1

    if-ne v5, v10, :cond_6

    move v10, v4

    goto :goto_5

    :cond_6
    move/from16 v10, p1

    :goto_5
    if-nez v0, :cond_7

    .line 3
    invoke-static {v9}, Lacyo;->i(Ljava/lang/String;)V

    :cond_7
    move v9, v10

    :goto_6
    if-ge v9, v2, :cond_1a

    .line 4
    invoke-virtual {v0, v9}, Ljava/lang/String;->codePointAt(I)I

    move-result v11

    const/16 v12, 0x2b

    const/16 v13, 0x80

    const/16 v14, 0x7f

    const/16 v15, 0x25

    const/16 v5, 0x20

    if-lt v11, v5, :cond_b

    if-eq v11, v14, :cond_b

    if-lt v11, v13, :cond_8

    if-eqz v8, :cond_b

    :cond_8
    int-to-char v13, v11

    .line 5
    invoke-static {v1, v13, v4}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    move-result v13

    if-gez v13, :cond_b

    if-ne v11, v15, :cond_9

    if-eqz v3, :cond_b

    if-eqz v6, :cond_9

    .line 6
    invoke-static {v0, v9, v2}, Ladym;->a(Ljava/lang/String;II)Z

    move-result v13

    if-eqz v13, :cond_b

    :cond_9
    if-ne v11, v12, :cond_a

    if-eqz v7, :cond_a

    const/4 v7, 0x1

    goto :goto_7

    .line 7
    :cond_a
    invoke-static {v11}, Ljava/lang/Character;->charCount(I)I

    move-result v5

    add-int/2addr v9, v5

    goto :goto_6

    .line 8
    :cond_b
    :goto_7
    new-instance v11, Ladzg;

    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 9
    invoke-virtual {v11, v0, v10, v9}, Ladzg;->S(Ljava/lang/String;II)V

    const/4 v10, 0x0

    if-nez v0, :cond_c

    const-string v13, "input"

    .line 10
    invoke-static {v13}, Lacyo;->i(Ljava/lang/String;)V

    :cond_c
    :goto_8
    if-ge v9, v2, :cond_19

    .line 11
    invoke-virtual {v0, v9}, Ljava/lang/String;->codePointAt(I)I

    move-result v13

    if-eqz v3, :cond_d

    const/16 v15, 0x9

    if-eq v13, v15, :cond_18

    const/16 v15, 0xa

    if-eq v13, v15, :cond_18

    const/16 v15, 0xc

    if-eq v13, v15, :cond_18

    const/16 v15, 0xd

    if-eq v13, v15, :cond_15

    .line 12
    :cond_d
    const-string v15, "+"

    if-ne v13, v5, :cond_f

    const-string v4, " !\"#$&\'()+,/:;<=>?@[\\]^`{|}~"

    if-ne v1, v4, :cond_e

    .line 13
    invoke-virtual {v11, v15}, Ladzg;->W(Ljava/lang/String;)V

    goto/16 :goto_c

    :cond_e
    move v4, v5

    goto :goto_9

    :cond_f
    move v4, v13

    :goto_9
    if-ne v13, v12, :cond_11

    if-eqz v7, :cond_11

    const/4 v12, 0x1

    if-eq v12, v3, :cond_10

    const-string v15, "%2B"

    .line 14
    :cond_10
    invoke-virtual {v11, v15}, Ladzg;->W(Ljava/lang/String;)V

    move v13, v4

    goto :goto_c

    :cond_11
    if-lt v13, v5, :cond_16

    if-eq v13, v14, :cond_16

    const/16 v4, 0x80

    if-lt v13, v4, :cond_12

    if-eqz v8, :cond_16

    :cond_12
    int-to-char v15, v13

    const/4 v4, 0x0

    .line 15
    invoke-static {v1, v15, v4}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    move-result v15

    if-gez v15, :cond_16

    const/16 v15, 0x25

    if-ne v13, v15, :cond_14

    if-eqz v3, :cond_16

    if-eqz v6, :cond_13

    .line 16
    invoke-static {v0, v9, v2}, Ladym;->a(Ljava/lang/String;II)Z

    move-result v15

    if-eqz v15, :cond_16

    :cond_13
    const/16 v15, 0x25

    goto :goto_a

    :cond_14
    move v15, v13

    .line 17
    :goto_a
    invoke-virtual {v11, v13}, Ladzg;->T(I)V

    :cond_15
    move v13, v15

    goto :goto_c

    :cond_16
    if-nez v10, :cond_17

    .line 18
    new-instance v10, Ladzg;

    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 19
    :cond_17
    invoke-virtual {v10, v13}, Ladzg;->T(I)V

    :goto_b
    invoke-virtual {v10}, Ladzg;->C()Z

    move-result v15

    if-nez v15, :cond_18

    .line 20
    invoke-virtual {v10}, Ladzg;->d()B

    move-result v15

    and-int/lit16 v4, v15, 0xff

    const/16 v5, 0x25

    .line 21
    invoke-virtual {v11, v5}, Ladzg;->N(I)V

    sget-object v16, Ladym;->a:[C

    shr-int/lit8 v4, v4, 0x4

    aget-char v4, v16, v4

    .line 22
    invoke-virtual {v11, v4}, Ladzg;->N(I)V

    and-int/lit8 v15, v15, 0xf

    aget-char v4, v16, v15

    .line 23
    invoke-virtual {v11, v4}, Ladzg;->N(I)V

    goto :goto_b

    .line 24
    :cond_18
    :goto_c
    invoke-static {v13}, Ljava/lang/Character;->charCount(I)I

    move-result v4

    add-int/2addr v9, v4

    const/16 v5, 0x20

    const/16 v12, 0x2b

    goto/16 :goto_8

    .line 25
    :cond_19
    invoke-virtual {v11}, Ladzg;->p()Ljava/lang/String;

    move-result-object v0

    goto :goto_d

    .line 26
    :cond_1a
    invoke-virtual {v0, v10, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v0

    const-string v1, "substring(...)"

    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    :goto_d
    return-object v0
.end method

.method public static synthetic c(Ljava/lang/String;IIZI)Ljava/lang/String;
    .locals 5

    .line 1
    and-int/lit8 v0, p4, 0x2

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    :cond_0
    and-int/lit8 v0, p4, 0x1

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    const/4 v2, 0x1

    .line 13
    if-ne v2, v0, :cond_1

    .line 14
    .line 15
    move p1, v1

    .line 16
    :cond_1
    and-int/lit8 p4, p4, 0x4

    .line 17
    .line 18
    if-nez p4, :cond_2

    .line 19
    .line 20
    move v1, v2

    .line 21
    :cond_2
    and-int/2addr v1, p3

    .line 22
    if-nez p0, :cond_3

    .line 23
    .line 24
    const-string p3, "<this>"

    .line 25
    .line 26
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    :cond_3
    move p3, p1

    .line 30
    :goto_0
    if-ge p3, p2, :cond_d

    .line 31
    .line 32
    invoke-virtual {p0, p3}, Ljava/lang/String;->charAt(I)C

    .line 33
    .line 34
    .line 35
    move-result p4

    .line 36
    const/16 v0, 0x2b

    .line 37
    .line 38
    const/16 v3, 0x25

    .line 39
    .line 40
    if-eq p4, v3, :cond_5

    .line 41
    .line 42
    if-ne p4, v0, :cond_4

    .line 43
    .line 44
    if-nez v1, :cond_6

    .line 45
    .line 46
    :cond_4
    add-int/lit8 p3, p3, 0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_5
    move v2, v1

    .line 50
    :cond_6
    new-instance p4, Ladzg;

    .line 51
    .line 52
    invoke-direct {p4}, Ljava/lang/Object;-><init>()V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p4, p0, p1, p3}, Ladzg;->S(Ljava/lang/String;II)V

    .line 56
    .line 57
    .line 58
    if-nez p0, :cond_7

    .line 59
    .line 60
    const-string p1, "encoded"

    .line 61
    .line 62
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    :cond_7
    :goto_1
    if-ge p3, p2, :cond_c

    .line 66
    .line 67
    invoke-virtual {p0, p3}, Ljava/lang/String;->codePointAt(I)I

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    if-ne p1, v3, :cond_a

    .line 72
    .line 73
    add-int/lit8 p1, p3, 0x2

    .line 74
    .line 75
    if-ge p1, p2, :cond_9

    .line 76
    .line 77
    add-int/lit8 v1, p3, 0x1

    .line 78
    .line 79
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    invoke-static {v1}, Ladto;->f(C)I

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    invoke-static {p1}, Ladto;->f(C)I

    .line 92
    .line 93
    .line 94
    move-result p1

    .line 95
    const/4 v4, -0x1

    .line 96
    if-eq v1, v4, :cond_8

    .line 97
    .line 98
    if-eq p1, v4, :cond_8

    .line 99
    .line 100
    shl-int/lit8 v1, v1, 0x4

    .line 101
    .line 102
    add-int/2addr v1, p1

    .line 103
    invoke-virtual {p4, v1}, Ladzg;->N(I)V

    .line 104
    .line 105
    .line 106
    add-int/lit8 p3, p3, 0x3

    .line 107
    .line 108
    goto :goto_3

    .line 109
    :cond_8
    move p1, v3

    .line 110
    goto :goto_2

    .line 111
    :cond_9
    move p1, v3

    .line 112
    :cond_a
    if-ne p1, v0, :cond_b

    .line 113
    .line 114
    if-eqz v2, :cond_b

    .line 115
    .line 116
    const/16 p1, 0x20

    .line 117
    .line 118
    invoke-virtual {p4, p1}, Ladzg;->N(I)V

    .line 119
    .line 120
    .line 121
    add-int/lit8 p3, p3, 0x1

    .line 122
    .line 123
    goto :goto_3

    .line 124
    :cond_b
    :goto_2
    invoke-virtual {p4, p1}, Ladzg;->T(I)V

    .line 125
    .line 126
    .line 127
    invoke-static {p1}, Ljava/lang/Character;->charCount(I)I

    .line 128
    .line 129
    .line 130
    move-result p1

    .line 131
    add-int/2addr p3, p1

    .line 132
    :goto_3
    goto :goto_1

    .line 133
    :cond_c
    invoke-virtual {p4}, Ladzg;->p()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    goto :goto_4

    .line 138
    :cond_d
    invoke-virtual {p0, p1, p2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    const-string p1, "substring(...)"

    .line 143
    .line 144
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    :goto_4
    return-object p0
.end method
