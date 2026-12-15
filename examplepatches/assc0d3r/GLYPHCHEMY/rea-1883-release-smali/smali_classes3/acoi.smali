.class public final Lacoi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Ljava/util/logging/Logger;

.field private static final b:[B


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-class v0, Lacoi;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/util/logging/Logger;->getLogger(Ljava/lang/String;)Ljava/util/logging/Logger;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lacoi;->a:Ljava/util/logging/Logger;

    .line 12
    .line 13
    const-string v0, "-bin"

    .line 14
    .line 15
    sget-object v1, Ljava/nio/charset/StandardCharsets;->US_ASCII:Ljava/nio/charset/Charset;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    sput-object v0, Lacoi;->b:[B

    .line 22
    .line 23
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(Lacca;)[[B
    .locals 10

    .line 1
    sget-object v0, Lacam;->a:Ljava/nio/charset/Charset;

    .line 2
    .line 3
    invoke-virtual {p0}, Lacca;->a()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    new-array v1, v0, [[B

    .line 8
    .line 9
    iget-object v2, p0, Lacca;->e:[Ljava/lang/Object;

    .line 10
    .line 11
    instance-of v3, v2, [[B

    .line 12
    .line 13
    const/4 v4, 0x0

    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lacca;->a()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    invoke-static {v2, v4, v1, v4, p0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_0
    move v2, v4

    .line 25
    :goto_0
    iget v3, p0, Lacca;->f:I

    .line 26
    .line 27
    if-ge v2, v3, :cond_1

    .line 28
    .line 29
    invoke-virtual {p0, v2}, Lacca;->g(I)[B

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    shl-int/lit8 v5, v2, 0x1

    .line 34
    .line 35
    aput-object v3, v1, v5

    .line 36
    .line 37
    add-int/lit8 v5, v5, 0x1

    .line 38
    .line 39
    invoke-virtual {p0, v2}, Lacca;->i(I)[B

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    aput-object v3, v1, v5

    .line 44
    .line 45
    add-int/lit8 v2, v2, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    :goto_1
    move p0, v4

    .line 49
    move v2, p0

    .line 50
    :goto_2
    if-ge p0, v0, :cond_5

    .line 51
    .line 52
    aget-object v3, v1, p0

    .line 53
    .line 54
    add-int/lit8 v5, p0, 0x1

    .line 55
    .line 56
    aget-object v5, v1, v5

    .line 57
    .line 58
    sget-object v6, Lacoi;->b:[B

    .line 59
    .line 60
    invoke-static {v3, v6}, Lacoi;->c([B[B)Z

    .line 61
    .line 62
    .line 63
    move-result v6

    .line 64
    if-eqz v6, :cond_2

    .line 65
    .line 66
    add-int/lit8 v6, v2, 0x2

    .line 67
    .line 68
    add-int/lit8 v7, v2, 0x1

    .line 69
    .line 70
    aput-object v3, v1, v2

    .line 71
    .line 72
    sget-object v2, Lacam;->b:Lxnn;

    .line 73
    .line 74
    invoke-virtual {v2, v5}, Lxnn;->j([B)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    sget-object v3, Ljava/nio/charset/StandardCharsets;->US_ASCII:Ljava/nio/charset/Charset;

    .line 79
    .line 80
    invoke-virtual {v2, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    aput-object v2, v1, v7

    .line 85
    .line 86
    goto :goto_4

    .line 87
    :cond_2
    array-length v6, v5

    .line 88
    move v7, v4

    .line 89
    :goto_3
    if-ge v7, v6, :cond_4

    .line 90
    .line 91
    aget-byte v8, v5, v7

    .line 92
    .line 93
    const/16 v9, 0x20

    .line 94
    .line 95
    if-lt v8, v9, :cond_3

    .line 96
    .line 97
    const/16 v9, 0x7e

    .line 98
    .line 99
    if-gt v8, v9, :cond_3

    .line 100
    .line 101
    add-int/lit8 v7, v7, 0x1

    .line 102
    .line 103
    goto :goto_3

    .line 104
    :cond_3
    new-instance v6, Ljava/lang/String;

    .line 105
    .line 106
    sget-object v7, Ljava/nio/charset/StandardCharsets;->US_ASCII:Ljava/nio/charset/Charset;

    .line 107
    .line 108
    invoke-direct {v6, v3, v7}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 109
    .line 110
    .line 111
    sget-object v3, Lacoi;->a:Ljava/util/logging/Logger;

    .line 112
    .line 113
    sget-object v7, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 114
    .line 115
    invoke-static {v5}, Ljava/util/Arrays;->toString([B)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    new-instance v8, Ljava/lang/StringBuilder;

    .line 120
    .line 121
    const-string v9, "Metadata key="

    .line 122
    .line 123
    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    const-string v6, ", value="

    .line 130
    .line 131
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    const-string v5, " contains invalid ASCII characters"

    .line 138
    .line 139
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v5

    .line 146
    const-string v6, "io.grpc.internal.TransportFrameUtil"

    .line 147
    .line 148
    const-string v8, "toHttp2Headers"

    .line 149
    .line 150
    invoke-virtual {v3, v7, v6, v8, v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    goto :goto_5

    .line 154
    :cond_4
    add-int/lit8 v6, v2, 0x2

    .line 155
    .line 156
    add-int/lit8 v7, v2, 0x1

    .line 157
    .line 158
    aput-object v3, v1, v2

    .line 159
    .line 160
    aput-object v5, v1, v7

    .line 161
    .line 162
    :goto_4
    move v2, v6

    .line 163
    :goto_5
    add-int/lit8 p0, p0, 0x2

    .line 164
    .line 165
    goto :goto_2

    .line 166
    :cond_5
    if-ne v2, v0, :cond_6

    .line 167
    .line 168
    return-object v1

    .line 169
    :cond_6
    invoke-static {v1, v4, v2}, Ljava/util/Arrays;->copyOfRange([Ljava/lang/Object;II)[Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    check-cast p0, [[B

    .line 174
    .line 175
    return-object p0
.end method

.method public static b([[B)[[B
    .locals 14

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    array-length v2, p0

    .line 4
    if-ge v1, v2, :cond_9

    .line 5
    .line 6
    aget-object v3, p0, v1

    .line 7
    .line 8
    add-int/lit8 v4, v1, 0x1

    .line 9
    .line 10
    aget-object v5, p0, v4

    .line 11
    .line 12
    sget-object v6, Lacoi;->b:[B

    .line 13
    .line 14
    invoke-static {v3, v6}, Lacoi;->c([B[B)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-eqz v3, :cond_8

    .line 19
    .line 20
    move v3, v0

    .line 21
    :goto_1
    array-length v7, v5

    .line 22
    if-ge v3, v7, :cond_7

    .line 23
    .line 24
    aget-byte v7, v5, v3

    .line 25
    .line 26
    const/16 v8, 0x2c

    .line 27
    .line 28
    if-ne v7, v8, :cond_6

    .line 29
    .line 30
    new-instance v3, Ljava/util/ArrayList;

    .line 31
    .line 32
    add-int/lit8 v4, v2, 0xa

    .line 33
    .line 34
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(I)V

    .line 35
    .line 36
    .line 37
    move v4, v0

    .line 38
    :goto_2
    if-ge v4, v1, :cond_0

    .line 39
    .line 40
    aget-object v5, p0, v4

    .line 41
    .line 42
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    add-int/lit8 v4, v4, 0x1

    .line 46
    .line 47
    goto :goto_2

    .line 48
    :cond_0
    :goto_3
    if-ge v1, v2, :cond_5

    .line 49
    .line 50
    aget-object v4, p0, v1

    .line 51
    .line 52
    add-int/lit8 v5, v1, 0x1

    .line 53
    .line 54
    aget-object v5, p0, v5

    .line 55
    .line 56
    invoke-static {v4, v6}, Lacoi;->c([B[B)Z

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    if-nez v7, :cond_1

    .line 61
    .line 62
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    goto :goto_5

    .line 69
    :cond_1
    move v7, v0

    .line 70
    move v9, v7

    .line 71
    :goto_4
    array-length v10, v5

    .line 72
    if-gt v7, v10, :cond_4

    .line 73
    .line 74
    if-eq v7, v10, :cond_2

    .line 75
    .line 76
    aget-byte v10, v5, v7

    .line 77
    .line 78
    if-ne v10, v8, :cond_3

    .line 79
    .line 80
    :cond_2
    sub-int v10, v7, v9

    .line 81
    .line 82
    sget-object v11, Lxnn;->d:Lxnn;

    .line 83
    .line 84
    new-instance v12, Ljava/lang/String;

    .line 85
    .line 86
    sget-object v13, Ljava/nio/charset/StandardCharsets;->US_ASCII:Ljava/nio/charset/Charset;

    .line 87
    .line 88
    invoke-direct {v12, v5, v9, v10, v13}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v11, v12}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 92
    .line 93
    .line 94
    move-result-object v9

    .line 95
    add-int/lit8 v10, v7, 0x1

    .line 96
    .line 97
    invoke-interface {v3, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    invoke-interface {v3, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move v9, v10

    .line 104
    :cond_3
    add-int/lit8 v7, v7, 0x1

    .line 105
    .line 106
    goto :goto_4

    .line 107
    :cond_4
    :goto_5
    add-int/lit8 v1, v1, 0x2

    .line 108
    .line 109
    goto :goto_3

    .line 110
    :cond_5
    new-array p0, v0, [[B

    .line 111
    .line 112
    invoke-interface {v3, p0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    check-cast p0, [[B

    .line 117
    .line 118
    return-object p0

    .line 119
    :cond_6
    add-int/lit8 v3, v3, 0x1

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_7
    sget-object v2, Lxnn;->d:Lxnn;

    .line 123
    .line 124
    new-instance v3, Ljava/lang/String;

    .line 125
    .line 126
    sget-object v6, Ljava/nio/charset/StandardCharsets;->US_ASCII:Ljava/nio/charset/Charset;

    .line 127
    .line 128
    invoke-direct {v3, v5, v6}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v2, v3}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    aput-object v2, p0, v4

    .line 136
    .line 137
    :cond_8
    add-int/lit8 v1, v1, 0x2

    .line 138
    .line 139
    goto/16 :goto_0

    .line 140
    .line 141
    :cond_9
    return-object p0
.end method

.method private static c([B[B)Z
    .locals 6

    .line 1
    array-length v0, p0

    .line 2
    array-length v1, p1

    .line 3
    sub-int v1, v0, v1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ltz v1, :cond_1

    .line 7
    .line 8
    move v3, v1

    .line 9
    :goto_0
    if-ge v3, v0, :cond_0

    .line 10
    .line 11
    aget-byte v4, p0, v3

    .line 12
    .line 13
    sub-int v5, v3, v1

    .line 14
    .line 15
    aget-byte v5, p1, v5

    .line 16
    .line 17
    if-ne v4, v5, :cond_1

    .line 18
    .line 19
    add-int/lit8 v3, v3, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 v2, 0x1

    .line 23
    :cond_1
    return v2
.end method
