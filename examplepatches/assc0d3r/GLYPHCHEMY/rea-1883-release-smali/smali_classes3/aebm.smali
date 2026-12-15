.class public final Laebm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Laebo;

.field static final b:Laebo;

.field private static final c:Ljava/math/BigInteger;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, -0x1

    .line 2
    .line 3
    invoke-static {v0, v1}, Ljava/math/BigInteger;->valueOf(J)Ljava/math/BigInteger;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Laebm;->c:Ljava/math/BigInteger;

    .line 8
    .line 9
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Laebp;->a(Ljava/nio/charset/Charset;)Laebo;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Laebm;->a:Laebo;

    .line 18
    .line 19
    new-instance v0, Laebl;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    sput-object v0, Laebm;->b:Laebo;

    .line 25
    .line 26
    return-void
.end method

.method public static a([BII)J
    .locals 7

    .line 1
    aget-byte v0, p0, p1

    .line 2
    .line 3
    const-wide/16 v1, 0x0

    .line 4
    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    move v0, p1

    .line 8
    :goto_0
    add-int v3, p1, p2

    .line 9
    .line 10
    const/16 v4, 0x20

    .line 11
    .line 12
    if-ge v0, v3, :cond_0

    .line 13
    .line 14
    aget-byte v5, p0, v0

    .line 15
    .line 16
    if-ne v5, v4, :cond_0

    .line 17
    .line 18
    add-int/lit8 v0, v0, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    add-int/lit8 v5, v3, -0x1

    .line 22
    .line 23
    aget-byte v5, p0, v5

    .line 24
    .line 25
    :goto_1
    if-ge v0, v3, :cond_2

    .line 26
    .line 27
    if-eqz v5, :cond_1

    .line 28
    .line 29
    if-ne v5, v4, :cond_2

    .line 30
    .line 31
    :cond_1
    add-int/lit8 v5, v3, -0x1

    .line 32
    .line 33
    add-int/lit8 v3, v3, -0x2

    .line 34
    .line 35
    aget-byte v3, p0, v3

    .line 36
    .line 37
    move v6, v5

    .line 38
    move v5, v3

    .line 39
    move v3, v6

    .line 40
    goto :goto_1

    .line 41
    :cond_2
    :goto_2
    if-ge v0, v3, :cond_4

    .line 42
    .line 43
    aget-byte v4, p0, v0

    .line 44
    .line 45
    const/16 v5, 0x30

    .line 46
    .line 47
    if-lt v4, v5, :cond_3

    .line 48
    .line 49
    const/16 v5, 0x37

    .line 50
    .line 51
    if-gt v4, v5, :cond_3

    .line 52
    .line 53
    const/4 v5, 0x3

    .line 54
    shl-long/2addr v1, v5

    .line 55
    add-int/lit8 v4, v4, -0x30

    .line 56
    .line 57
    int-to-long v4, v4

    .line 58
    add-long/2addr v1, v4

    .line 59
    add-int/lit8 v0, v0, 0x1

    .line 60
    .line 61
    goto :goto_2

    .line 62
    :cond_3
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 63
    .line 64
    new-instance v2, Ljava/lang/String;

    .line 65
    .line 66
    invoke-static {}, Ljava/nio/charset/Charset;->defaultCharset()Ljava/nio/charset/Charset;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    invoke-direct {v2, p0, p1, p2, v3}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 71
    .line 72
    .line 73
    sub-int/2addr v0, p1

    .line 74
    const-string p0, "\u0000"

    .line 75
    .line 76
    const-string p1, "{NUL}"

    .line 77
    .line 78
    invoke-virtual {v2, p0, p1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    new-instance p1, Ljava/lang/StringBuilder;

    .line 83
    .line 84
    const-string v2, "Invalid byte "

    .line 85
    .line 86
    invoke-direct {p1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p1, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    const-string v2, " at offset "

    .line 93
    .line 94
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    const-string v0, " in \'"

    .line 101
    .line 102
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    const-string p0, "\' len="

    .line 109
    .line 110
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-direct {v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw v1

    .line 124
    :cond_4
    return-wide v1
.end method

.method public static b([BII)J
    .locals 9

    .line 1
    aget-byte v0, p0, p1

    .line 2
    .line 3
    and-int/lit16 v1, v0, 0x80

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    invoke-static {p0, p1, p2}, Laebm;->a([BII)J

    .line 8
    .line 9
    .line 10
    move-result-wide p0

    .line 11
    goto :goto_2

    .line 12
    :cond_0
    const/16 v1, 0x9

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    const/4 v3, -0x1

    .line 16
    const/4 v4, 0x1

    .line 17
    if-ge p2, v1, :cond_3

    .line 18
    .line 19
    const-wide/16 v5, 0x0

    .line 20
    .line 21
    move p2, v4

    .line 22
    :goto_0
    const/16 v1, 0x8

    .line 23
    .line 24
    if-ge p2, v1, :cond_1

    .line 25
    .line 26
    shl-long/2addr v5, v1

    .line 27
    add-int v1, p1, p2

    .line 28
    .line 29
    aget-byte v1, p0, v1

    .line 30
    .line 31
    and-int/lit16 v1, v1, 0xff

    .line 32
    .line 33
    int-to-long v7, v1

    .line 34
    add-long/2addr v5, v7

    .line 35
    add-int/lit8 p2, p2, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    if-ne v0, v3, :cond_2

    .line 39
    .line 40
    const-wide/16 p0, -0x1

    .line 41
    .line 42
    add-long/2addr v5, p0

    .line 43
    const-wide p0, 0xffffffffffffffL

    .line 44
    .line 45
    .line 46
    .line 47
    .line 48
    xor-long/2addr v5, p0

    .line 49
    move v2, v4

    .line 50
    :cond_2
    move-wide p0, v5

    .line 51
    if-eqz v2, :cond_5

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_3
    add-int/lit8 v1, p1, 0x1

    .line 55
    .line 56
    add-int/lit8 v5, p2, -0x1

    .line 57
    .line 58
    new-array v6, v5, [B

    .line 59
    .line 60
    invoke-static {p0, v1, v6, v2, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 61
    .line 62
    .line 63
    new-instance p0, Ljava/math/BigInteger;

    .line 64
    .line 65
    invoke-direct {p0, v6}, Ljava/math/BigInteger;-><init>([B)V

    .line 66
    .line 67
    .line 68
    if-ne v0, v3, :cond_4

    .line 69
    .line 70
    sget-object v0, Laebm;->c:Ljava/math/BigInteger;

    .line 71
    .line 72
    invoke-virtual {p0, v0}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-virtual {p0}, Ljava/math/BigInteger;->not()Ljava/math/BigInteger;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    move v2, v4

    .line 81
    :cond_4
    invoke-virtual {p0}, Ljava/math/BigInteger;->bitLength()I

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    const/16 v1, 0x3f

    .line 86
    .line 87
    if-gt v0, v1, :cond_6

    .line 88
    .line 89
    invoke-virtual {p0}, Ljava/math/BigInteger;->longValue()J

    .line 90
    .line 91
    .line 92
    move-result-wide p0

    .line 93
    if-eqz v2, :cond_5

    .line 94
    .line 95
    :goto_1
    neg-long p0, p0

    .line 96
    :cond_5
    :goto_2
    return-wide p0

    .line 97
    :cond_6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 98
    .line 99
    const-string v0, "At offset "

    .line 100
    .line 101
    const-string v1, ", "

    .line 102
    .line 103
    const-string v2, " byte binary number exceeds maximum signed long value"

    .line 104
    .line 105
    invoke-static {p2, p1, v0, v1, v2}, La;->cv(IILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0
.end method

.method public static c([BIILaebo;)Ljava/lang/String;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    move v2, p1

    .line 3
    move v1, v0

    .line 4
    :goto_0
    if-ge v1, p2, :cond_0

    .line 5
    .line 6
    aget-byte v3, p0, v2

    .line 7
    .line 8
    if-eqz v3, :cond_0

    .line 9
    .line 10
    add-int/lit8 v1, v1, 0x1

    .line 11
    .line 12
    add-int/lit8 v2, v2, 0x1

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    if-lez v1, :cond_1

    .line 16
    .line 17
    new-array p2, v1, [B

    .line 18
    .line 19
    invoke-static {p0, p1, p2, v0, v1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 20
    .line 21
    .line 22
    invoke-interface {p3, p2}, Laebo;->a([B)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_1

    .line 27
    :cond_1
    const-string p0, ""

    .line 28
    .line 29
    :goto_1
    return-object p0
.end method

.method static d([BII)Ljava/util/List;
    .locals 7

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
    if-ge v1, p2, :cond_0

    .line 8
    .line 9
    mul-int/lit8 v2, v1, 0x18

    .line 10
    .line 11
    add-int/2addr v2, p1

    .line 12
    const/16 v3, 0xc

    .line 13
    .line 14
    :try_start_0
    invoke-static {p0, v2, v3}, Laebm;->b([BII)J

    .line 15
    .line 16
    .line 17
    move-result-wide v4

    .line 18
    add-int/lit8 v2, v2, 0xc

    .line 19
    .line 20
    invoke-static {p0, v2, v3}, Laebm;->b([BII)J

    .line 21
    .line 22
    .line 23
    move-result-wide v2

    .line 24
    new-instance v6, Laebk;

    .line 25
    .line 26
    invoke-direct {v6, v4, v5, v2, v3}, Laebk;-><init>(JJ)V

    .line 27
    .line 28
    .line 29
    invoke-interface {v0, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 30
    .line 31
    .line 32
    add-int/lit8 v1, v1, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :catch_0
    move-exception p0

    .line 36
    new-instance p1, Ljava/io/IOException;

    .line 37
    .line 38
    const-string p2, "Corrupted TAR archive, sparse entry is invalid"

    .line 39
    .line 40
    invoke-direct {p1, p2, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    throw p1

    .line 44
    :cond_0
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    return-object p0
.end method

.method protected static e(Ljava/io/InputStream;Ljava/util/List;Ljava/util/Map;J)Ljava/util/Map;
    .locals 23

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    new-instance v1, Ljava/util/HashMap;

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    invoke-direct {v1, v2}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 8
    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    move v4, v2

    .line 12
    const/4 v5, 0x0

    .line 13
    :goto_0
    move v6, v2

    .line 14
    move v7, v6

    .line 15
    :goto_1
    invoke-virtual/range {p0 .. p0}, Ljava/io/InputStream;->read()I

    .line 16
    .line 17
    .line 18
    move-result v8

    .line 19
    const/4 v9, -0x1

    .line 20
    const-wide/16 v10, 0x0

    .line 21
    .line 22
    if-eq v8, v9, :cond_18

    .line 23
    .line 24
    const/4 v12, 0x1

    .line 25
    add-int/2addr v6, v12

    .line 26
    add-int/lit8 v4, v4, 0x1

    .line 27
    .line 28
    const/16 v13, 0xa

    .line 29
    .line 30
    if-ne v8, v13, :cond_0

    .line 31
    .line 32
    move v11, v2

    .line 33
    move v2, v9

    .line 34
    goto/16 :goto_a

    .line 35
    .line 36
    :cond_0
    const/16 v14, 0x20

    .line 37
    .line 38
    if-ne v8, v14, :cond_16

    .line 39
    .line 40
    new-instance v8, Laecc;

    .line 41
    .line 42
    invoke-direct {v8}, Laecc;-><init>()V

    .line 43
    .line 44
    .line 45
    :goto_2
    invoke-virtual/range {p0 .. p0}, Ljava/io/InputStream;->read()I

    .line 46
    .line 47
    .line 48
    move-result v14

    .line 49
    if-eq v14, v9, :cond_14

    .line 50
    .line 51
    add-int/2addr v6, v12

    .line 52
    add-int/lit8 v4, v4, 0x1

    .line 53
    .line 54
    if-ltz v4, :cond_13

    .line 55
    .line 56
    cmp-long v15, p3, v10

    .line 57
    .line 58
    if-ltz v15, :cond_1

    .line 59
    .line 60
    int-to-long v10, v4

    .line 61
    cmp-long v10, v10, p3

    .line 62
    .line 63
    if-gez v10, :cond_13

    .line 64
    .line 65
    :cond_1
    const/16 v10, 0x3d

    .line 66
    .line 67
    if-ne v14, v10, :cond_12

    .line 68
    .line 69
    sget-object v10, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 70
    .line 71
    new-instance v11, Ljava/lang/String;

    .line 72
    .line 73
    invoke-virtual {v8}, Laecc;->b()[B

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    invoke-direct {v11, v8, v10}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 78
    .line 79
    .line 80
    sub-int/2addr v7, v6

    .line 81
    if-gt v7, v12, :cond_2

    .line 82
    .line 83
    invoke-interface {v1, v11}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    goto/16 :goto_7

    .line 87
    .line 88
    :cond_2
    move/from16 p2, v12

    .line 89
    .line 90
    int-to-long v12, v7

    .line 91
    if-ltz v15, :cond_3

    .line 92
    .line 93
    move-object v15, v11

    .line 94
    int-to-long v10, v4

    .line 95
    sub-long v10, p3, v10

    .line 96
    .line 97
    cmp-long v8, v12, v10

    .line 98
    .line 99
    if-lez v8, :cond_4

    .line 100
    .line 101
    new-instance v0, Ljava/io/IOException;

    .line 102
    .line 103
    const-string v1, "Paxheader value size "

    .line 104
    .line 105
    const-string v2, " exceeds size of header record"

    .line 106
    .line 107
    invoke-static {v7, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw v0

    .line 115
    :cond_3
    move-object v15, v11

    .line 116
    :cond_4
    new-instance v8, Ljava/io/ByteArrayOutputStream;

    .line 117
    .line 118
    invoke-direct {v8}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 119
    .line 120
    .line 121
    sget-object v10, Laebt;->a:[B

    .line 122
    .line 123
    sget-object v10, Laebs;->a:Ljava/lang/ThreadLocal;

    .line 124
    .line 125
    invoke-virtual {v10}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v11

    .line 129
    check-cast v11, [Ljava/lang/Object;

    .line 130
    .line 131
    aget-object v18, v11, v2

    .line 132
    .line 133
    check-cast v18, Ljava/lang/Boolean;

    .line 134
    .line 135
    invoke-virtual/range {v18 .. v18}, Ljava/lang/Boolean;->booleanValue()Z

    .line 136
    .line 137
    .line 138
    move-result v18

    .line 139
    if-eqz v18, :cond_5

    .line 140
    .line 141
    new-instance v11, Laebs;

    .line 142
    .line 143
    const/16 v3, 0x2000

    .line 144
    .line 145
    new-array v3, v3, [B

    .line 146
    .line 147
    invoke-direct {v11, v3}, Laebs;-><init>([B)V

    .line 148
    .line 149
    .line 150
    goto :goto_3

    .line 151
    :cond_5
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 152
    .line 153
    aput-object v3, v11, v2

    .line 154
    .line 155
    sget-object v11, Laebs;->b:Laebs;

    .line 156
    .line 157
    :goto_3
    :try_start_0
    iget-object v3, v11, Laebs;->c:[B

    .line 158
    .line 159
    if-nez v3, :cond_6

    .line 160
    .line 161
    invoke-virtual {v10}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    check-cast v3, [Ljava/lang/Object;

    .line 166
    .line 167
    aget-object v3, v3, p2

    .line 168
    .line 169
    check-cast v3, [B

    .line 170
    .line 171
    :cond_6
    array-length v10, v3

    .line 172
    move/from16 v19, v7

    .line 173
    .line 174
    int-to-long v6, v10

    .line 175
    cmp-long v20, v12, v6

    .line 176
    .line 177
    if-gez v20, :cond_7

    .line 178
    .line 179
    long-to-int v10, v12

    .line 180
    :cond_7
    const-wide/16 v20, 0x0

    .line 181
    .line 182
    :goto_4
    if-lez v10, :cond_8

    .line 183
    .line 184
    move-object/from16 v9, p0

    .line 185
    .line 186
    invoke-virtual {v9, v3, v2, v10}, Ljava/io/InputStream;->read([BII)I

    .line 187
    .line 188
    .line 189
    move-result v10

    .line 190
    move/from16 v22, v4

    .line 191
    .line 192
    const/4 v4, -0x1

    .line 193
    if-eq v10, v4, :cond_9

    .line 194
    .line 195
    invoke-virtual {v8, v3, v2, v10}, Ljava/io/OutputStream;->write([BII)V

    .line 196
    .line 197
    .line 198
    move-object v4, v3

    .line 199
    int-to-long v2, v10

    .line 200
    add-long v20, v20, v2

    .line 201
    .line 202
    sub-long v2, v12, v20

    .line 203
    .line 204
    invoke-static {v2, v3, v6, v7}, Ljava/lang/Math;->min(JJ)J

    .line 205
    .line 206
    .line 207
    move-result-wide v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 208
    long-to-int v10, v2

    .line 209
    move-object v3, v4

    .line 210
    move/from16 v4, v22

    .line 211
    .line 212
    const/4 v2, 0x0

    .line 213
    goto :goto_4

    .line 214
    :cond_8
    move/from16 v22, v4

    .line 215
    .line 216
    :cond_9
    if-eqz v11, :cond_a

    .line 217
    .line 218
    invoke-virtual {v11}, Laebs;->close()V

    .line 219
    .line 220
    .line 221
    :cond_a
    invoke-virtual {v8}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    array-length v3, v2

    .line 226
    move/from16 v7, v19

    .line 227
    .line 228
    if-ne v3, v7, :cond_10

    .line 229
    .line 230
    add-int v4, v22, v7

    .line 231
    .line 232
    add-int/lit8 v7, v7, -0x1

    .line 233
    .line 234
    aget-byte v3, v2, v7

    .line 235
    .line 236
    const/16 v10, 0xa

    .line 237
    .line 238
    if-ne v3, v10, :cond_f

    .line 239
    .line 240
    new-instance v3, Ljava/lang/String;

    .line 241
    .line 242
    sget-object v6, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 243
    .line 244
    const/4 v11, 0x0

    .line 245
    invoke-direct {v3, v2, v11, v7, v6}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 246
    .line 247
    .line 248
    invoke-interface {v1, v15, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    const-string v2, "GNU.sparse.offset"

    .line 252
    .line 253
    invoke-virtual {v15, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 254
    .line 255
    .line 256
    move-result v2

    .line 257
    if-eqz v2, :cond_c

    .line 258
    .line 259
    if-eqz v5, :cond_b

    .line 260
    .line 261
    new-instance v2, Laebk;

    .line 262
    .line 263
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 264
    .line 265
    .line 266
    move-result-wide v5

    .line 267
    const-wide/16 v7, 0x0

    .line 268
    .line 269
    invoke-direct {v2, v5, v6, v7, v8}, Laebk;-><init>(JJ)V

    .line 270
    .line 271
    .line 272
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 273
    .line 274
    .line 275
    goto :goto_5

    .line 276
    :cond_b
    const-wide/16 v7, 0x0

    .line 277
    .line 278
    :goto_5
    :try_start_1
    invoke-static {v3}, Ljava/lang/Long;->valueOf(Ljava/lang/String;)Ljava/lang/Long;

    .line 279
    .line 280
    .line 281
    move-result-object v5
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0

    .line 282
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 283
    .line 284
    .line 285
    move-result-wide v12

    .line 286
    cmp-long v2, v12, v7

    .line 287
    .line 288
    if-gez v2, :cond_c

    .line 289
    .line 290
    new-instance v0, Ljava/io/IOException;

    .line 291
    .line 292
    const-string v1, "Failed to read Paxheader.GNU.sparse.offset contains negative value"

    .line 293
    .line 294
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    throw v0

    .line 298
    :catch_0
    new-instance v0, Ljava/io/IOException;

    .line 299
    .line 300
    const-string v1, "Failed to read Paxheader.GNU.sparse.offset contains a non-numeric value"

    .line 301
    .line 302
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    throw v0

    .line 306
    :cond_c
    const-string v2, "GNU.sparse.numbytes"

    .line 307
    .line 308
    invoke-virtual {v15, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    move-result v2

    .line 312
    if-eqz v2, :cond_15

    .line 313
    .line 314
    if-eqz v5, :cond_e

    .line 315
    .line 316
    invoke-static {v3}, Lzzv;->Y(Ljava/lang/String;)J

    .line 317
    .line 318
    .line 319
    move-result-wide v2

    .line 320
    const-wide/16 v16, 0x0

    .line 321
    .line 322
    cmp-long v6, v2, v16

    .line 323
    .line 324
    if-ltz v6, :cond_d

    .line 325
    .line 326
    new-instance v6, Laebk;

    .line 327
    .line 328
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 329
    .line 330
    .line 331
    move-result-wide v7

    .line 332
    invoke-direct {v6, v7, v8, v2, v3}, Laebk;-><init>(JJ)V

    .line 333
    .line 334
    .line 335
    invoke-interface {v0, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 336
    .line 337
    .line 338
    const/4 v5, 0x0

    .line 339
    goto :goto_8

    .line 340
    :cond_d
    new-instance v0, Ljava/io/IOException;

    .line 341
    .line 342
    const-string v1, "Failed to read Paxheader.GNU.sparse.numbytes contains negative value"

    .line 343
    .line 344
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    throw v0

    .line 348
    :cond_e
    new-instance v0, Ljava/io/IOException;

    .line 349
    .line 350
    const-string v1, "Failed to read Paxheader.GNU.sparse.offset is expected before GNU.sparse.numbytes shows up."

    .line 351
    .line 352
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 353
    .line 354
    .line 355
    throw v0

    .line 356
    :cond_f
    new-instance v0, Ljava/io/IOException;

    .line 357
    .line 358
    const-string v1, "Failed to read Paxheader.Value should end with a newline"

    .line 359
    .line 360
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    throw v0

    .line 364
    :cond_10
    new-instance v0, Ljava/io/IOException;

    .line 365
    .line 366
    const-string v1, "Failed to read Paxheader. Expected "

    .line 367
    .line 368
    const-string v2, " bytes, read "

    .line 369
    .line 370
    invoke-static {v3, v7, v1, v2}, La;->cc(IILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 371
    .line 372
    .line 373
    move-result-object v1

    .line 374
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    throw v0

    .line 378
    :catchall_0
    move-exception v0

    .line 379
    move-object v1, v0

    .line 380
    if-eqz v11, :cond_11

    .line 381
    .line 382
    :try_start_2
    invoke-virtual {v11}, Laebs;->close()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 383
    .line 384
    .line 385
    goto :goto_6

    .line 386
    :catchall_1
    move-exception v0

    .line 387
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 388
    .line 389
    .line 390
    :cond_11
    :goto_6
    throw v1

    .line 391
    :cond_12
    move v11, v2

    .line 392
    int-to-byte v2, v14

    .line 393
    invoke-virtual {v8, v2}, Laecc;->write(I)V

    .line 394
    .line 395
    .line 396
    move v2, v11

    .line 397
    const/4 v9, -0x1

    .line 398
    const-wide/16 v10, 0x0

    .line 399
    .line 400
    goto/16 :goto_2

    .line 401
    .line 402
    :cond_13
    :goto_7
    move v11, v2

    .line 403
    move/from16 v22, v4

    .line 404
    .line 405
    move v8, v14

    .line 406
    move/from16 v4, v22

    .line 407
    .line 408
    goto :goto_9

    .line 409
    :cond_14
    move v11, v2

    .line 410
    :cond_15
    :goto_8
    move v8, v14

    .line 411
    goto :goto_9

    .line 412
    :cond_16
    move v11, v2

    .line 413
    const/16 v2, 0x30

    .line 414
    .line 415
    if-lt v8, v2, :cond_17

    .line 416
    .line 417
    const/16 v2, 0x39

    .line 418
    .line 419
    if-gt v8, v2, :cond_17

    .line 420
    .line 421
    mul-int/lit8 v7, v7, 0xa

    .line 422
    .line 423
    add-int/lit8 v8, v8, -0x30

    .line 424
    .line 425
    add-int/2addr v7, v8

    .line 426
    move v2, v11

    .line 427
    goto/16 :goto_1

    .line 428
    .line 429
    :cond_17
    new-instance v0, Ljava/io/IOException;

    .line 430
    .line 431
    const-string v1, "Failed to read Paxheader. Encountered a non-number while reading length"

    .line 432
    .line 433
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 434
    .line 435
    .line 436
    throw v0

    .line 437
    :cond_18
    move v11, v2

    .line 438
    :goto_9
    const/4 v2, -0x1

    .line 439
    :goto_a
    if-ne v8, v2, :cond_1a

    .line 440
    .line 441
    if-eqz v5, :cond_19

    .line 442
    .line 443
    new-instance v2, Laebk;

    .line 444
    .line 445
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 446
    .line 447
    .line 448
    move-result-wide v3

    .line 449
    const-wide/16 v7, 0x0

    .line 450
    .line 451
    invoke-direct {v2, v3, v4, v7, v8}, Laebk;-><init>(JJ)V

    .line 452
    .line 453
    .line 454
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 455
    .line 456
    .line 457
    :cond_19
    return-object v1

    .line 458
    :cond_1a
    move v2, v11

    .line 459
    goto/16 :goto_0
.end method

.method public static f([BI)Z
    .locals 0

    .line 1
    aget-byte p0, p0, p1

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    if-eq p0, p1, :cond_0

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    :cond_0
    return p1
.end method

.method public static g(Ljava/io/InputStream;)[J
    .locals 7

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    move-wide v2, v0

    .line 4
    :goto_0
    invoke-virtual {p0}, Ljava/io/InputStream;->read()I

    .line 5
    .line 6
    .line 7
    move-result v4

    .line 8
    const-wide/16 v5, 0x1

    .line 9
    .line 10
    add-long/2addr v0, v5

    .line 11
    const/16 v5, 0xa

    .line 12
    .line 13
    if-eq v4, v5, :cond_2

    .line 14
    .line 15
    const/4 v5, -0x1

    .line 16
    if-eq v4, v5, :cond_1

    .line 17
    .line 18
    const/16 v5, 0x30

    .line 19
    .line 20
    if-lt v4, v5, :cond_0

    .line 21
    .line 22
    const/16 v5, 0x39

    .line 23
    .line 24
    if-gt v4, v5, :cond_0

    .line 25
    .line 26
    const-wide/16 v5, 0xa

    .line 27
    .line 28
    mul-long/2addr v2, v5

    .line 29
    add-int/lit8 v4, v4, -0x30

    .line 30
    .line 31
    int-to-long v4, v4

    .line 32
    add-long/2addr v2, v4

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    new-instance p0, Ljava/io/IOException;

    .line 35
    .line 36
    const-string v0, "Corrupted TAR archive. Non-numeric value in sparse headers block"

    .line 37
    .line 38
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    throw p0

    .line 42
    :cond_1
    new-instance p0, Ljava/io/IOException;

    .line 43
    .line 44
    const-string v0, "Unexpected EOF when reading parse information of 1.X PAX format"

    .line 45
    .line 46
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    const/4 p0, 0x2

    .line 51
    new-array p0, p0, [J

    .line 52
    .line 53
    const/4 v4, 0x0

    .line 54
    aput-wide v2, p0, v4

    .line 55
    .line 56
    const/4 v2, 0x1

    .line 57
    aput-wide v0, p0, v2

    .line 58
    .line 59
    return-object p0
.end method

.method public static h([BII)V
    .locals 1

    .line 1
    :try_start_0
    sget-object v0, Laebm;->a:Laebo;

    .line 2
    .line 3
    invoke-static {p0, p1, p2, v0}, Laebm;->c([BIILaebo;)Ljava/lang/String;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :catch_0
    :try_start_1
    sget-object v0, Laebm;->b:Laebo;

    .line 8
    .line 9
    invoke-static {p0, p1, p2, v0}, Laebm;->c([BIILaebo;)Ljava/lang/String;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void

    .line 13
    :catch_1
    move-exception p0

    .line 14
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 15
    .line 16
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 17
    .line 18
    .line 19
    throw p1
.end method
