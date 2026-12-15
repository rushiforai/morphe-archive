.class public final Laawi;
.super Laawj;
.source "PG"


# instance fields
.field public final a:Ljava/io/InputStream;

.field public final b:[B

.field public c:I

.field public d:I

.field public e:I

.field public f:I

.field private m:I

.field private n:I


# direct methods
.method public constructor <init>(Ljava/io/InputStream;I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Laawj;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7fffffff

    .line 5
    .line 6
    .line 7
    iput v0, p0, Laawi;->f:I

    .line 8
    .line 9
    iput-object p1, p0, Laawi;->a:Ljava/io/InputStream;

    .line 10
    .line 11
    const/16 p1, 0x8

    .line 12
    .line 13
    if-ge p2, p1, :cond_0

    .line 14
    .line 15
    move p2, p1

    .line 16
    :cond_0
    new-array p1, p2, [B

    .line 17
    .line 18
    iput-object p1, p0, Laawi;->b:[B

    .line 19
    .line 20
    const/4 p1, 0x0

    .line 21
    iput p1, p0, Laawi;->c:I

    .line 22
    .line 23
    iput p1, p0, Laawi;->d:I

    .line 24
    .line 25
    iput p1, p0, Laawi;->e:I

    .line 26
    .line 27
    return-void
.end method

.method private final P(I)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    :goto_0
    if-lez p1, :cond_2

    .line 7
    .line 8
    const/16 v1, 0x1000

    .line 9
    .line 10
    invoke-static {p1, v1}, Ljava/lang/Math;->min(II)I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    new-array v2, v1, [B

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    :goto_1
    if-ge v3, v1, :cond_1

    .line 18
    .line 19
    iget-object v4, p0, Laawi;->a:Ljava/io/InputStream;

    .line 20
    .line 21
    sub-int v5, v1, v3

    .line 22
    .line 23
    invoke-static {v4, v2, v3, v5}, Laawi;->j(Ljava/io/InputStream;[BII)I

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    const/4 v5, -0x1

    .line 28
    if-eq v4, v5, :cond_0

    .line 29
    .line 30
    iget v5, p0, Laawi;->e:I

    .line 31
    .line 32
    add-int/2addr v5, v4

    .line 33
    iput v5, p0, Laawi;->e:I

    .line 34
    .line 35
    add-int/2addr v3, v4

    .line 36
    goto :goto_1

    .line 37
    :cond_0
    new-instance p0, Laaya;

    .line 38
    .line 39
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 40
    .line 41
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    throw p0

    .line 45
    :cond_1
    sub-int/2addr p1, v1

    .line 46
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_2
    return-object v0
.end method

.method private final Q()V
    .locals 3

    .line 1
    iget v0, p0, Laawi;->c:I

    .line 2
    .line 3
    iget v1, p0, Laawi;->m:I

    .line 4
    .line 5
    add-int/2addr v0, v1

    .line 6
    iput v0, p0, Laawi;->c:I

    .line 7
    .line 8
    iget v1, p0, Laawi;->e:I

    .line 9
    .line 10
    add-int/2addr v1, v0

    .line 11
    iget v2, p0, Laawi;->f:I

    .line 12
    .line 13
    if-le v1, v2, :cond_0

    .line 14
    .line 15
    sub-int/2addr v1, v2

    .line 16
    iput v1, p0, Laawi;->m:I

    .line 17
    .line 18
    sub-int/2addr v0, v1

    .line 19
    iput v0, p0, Laawi;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 v0, 0x0

    .line 23
    iput v0, p0, Laawi;->m:I

    .line 24
    .line 25
    :goto_0
    return-void
.end method

.method private final R(I)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Laawi;->T(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget v0, p0, Laawi;->e:I

    .line 8
    .line 9
    iget v1, p0, Laawi;->d:I

    .line 10
    .line 11
    add-int/2addr v0, v1

    .line 12
    iget p0, p0, Laawi;->j:I

    .line 13
    .line 14
    invoke-static {v0, p1, p0}, Laawi;->S(III)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    new-instance p0, Laaya;

    .line 21
    .line 22
    const-string p1, "Protocol message was too large.  May be malicious.  Use CodedInputStream.setSizeLimit() to increase the size limit. If reading multiple messages, consider resetting the counter between each message using CodedInputStream.resetSizeCounter()."

    .line 23
    .line 24
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :cond_0
    new-instance p0, Laaya;

    .line 29
    .line 30
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 31
    .line 32
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    throw p0

    .line 36
    :cond_1
    return-void
.end method

.method private static S(III)Z
    .locals 0

    .line 1
    if-lt p2, p0, :cond_0

    .line 2
    .line 3
    sub-int/2addr p2, p0

    .line 4
    if-gt p1, p2, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x1

    .line 9
    :goto_0
    return p0
.end method

.method private final T(I)Z
    .locals 6

    .line 1
    iget v0, p0, Laawi;->d:I

    .line 2
    .line 3
    add-int v1, v0, p1

    .line 4
    .line 5
    iget v2, p0, Laawi;->c:I

    .line 6
    .line 7
    if-le v1, v2, :cond_5

    .line 8
    .line 9
    iget v1, p0, Laawi;->e:I

    .line 10
    .line 11
    add-int/2addr v1, v0

    .line 12
    iget v3, p0, Laawi;->j:I

    .line 13
    .line 14
    invoke-static {v1, p1, v3}, Laawi;->S(III)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    const/4 v4, 0x0

    .line 19
    if-nez v3, :cond_4

    .line 20
    .line 21
    iget v3, p0, Laawi;->f:I

    .line 22
    .line 23
    invoke-static {v1, p1, v3}, Laawi;->S(III)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-nez v1, :cond_4

    .line 28
    .line 29
    if-lez v0, :cond_1

    .line 30
    .line 31
    if-le v2, v0, :cond_0

    .line 32
    .line 33
    iget-object v1, p0, Laawi;->b:[B

    .line 34
    .line 35
    sub-int/2addr v2, v0

    .line 36
    invoke-static {v1, v0, v1, v4, v2}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 37
    .line 38
    .line 39
    :cond_0
    iget v1, p0, Laawi;->e:I

    .line 40
    .line 41
    add-int/2addr v1, v0

    .line 42
    iput v1, p0, Laawi;->e:I

    .line 43
    .line 44
    iget v1, p0, Laawi;->c:I

    .line 45
    .line 46
    sub-int/2addr v1, v0

    .line 47
    iput v1, p0, Laawi;->c:I

    .line 48
    .line 49
    iput v4, p0, Laawi;->d:I

    .line 50
    .line 51
    :cond_1
    :goto_0
    iget v0, p0, Laawi;->c:I

    .line 52
    .line 53
    if-ge v0, p1, :cond_3

    .line 54
    .line 55
    iget v1, p0, Laawi;->j:I

    .line 56
    .line 57
    iget v2, p0, Laawi;->e:I

    .line 58
    .line 59
    sub-int/2addr v1, v2

    .line 60
    sub-int/2addr v1, v0

    .line 61
    if-lez v1, :cond_4

    .line 62
    .line 63
    iget-object v2, p0, Laawi;->b:[B

    .line 64
    .line 65
    array-length v3, v2

    .line 66
    sub-int v0, v3, v0

    .line 67
    .line 68
    iget-object v5, p0, Laawi;->a:Ljava/io/InputStream;

    .line 69
    .line 70
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    iget v1, p0, Laawi;->c:I

    .line 75
    .line 76
    :try_start_0
    invoke-virtual {v5, v2, v1, v0}, Ljava/io/InputStream;->read([BII)I

    .line 77
    .line 78
    .line 79
    move-result v0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 80
    if-eqz v0, :cond_2

    .line 81
    .line 82
    const/4 v1, -0x1

    .line 83
    if-lt v0, v1, :cond_2

    .line 84
    .line 85
    if-gt v0, v3, :cond_2

    .line 86
    .line 87
    if-lez v0, :cond_4

    .line 88
    .line 89
    iget v1, p0, Laawi;->c:I

    .line 90
    .line 91
    add-int/2addr v1, v0

    .line 92
    iput v1, p0, Laawi;->c:I

    .line 93
    .line 94
    invoke-direct {p0}, Laawi;->Q()V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_2
    iget-object p0, p0, Laawi;->a:Ljava/io/InputStream;

    .line 99
    .line 100
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 101
    .line 102
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    new-instance v1, Ljava/lang/StringBuilder;

    .line 111
    .line 112
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    const-string p0, "#read(byte[]) returned invalid result: "

    .line 119
    .line 120
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    const-string p0, "\nThe InputStream implementation is buggy."

    .line 127
    .line 128
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    throw p1

    .line 139
    :catch_0
    move-exception p0

    .line 140
    invoke-virtual {p0}, Laaya;->a()V

    .line 141
    .line 142
    .line 143
    throw p0

    .line 144
    :cond_3
    const/4 v4, 0x1

    .line 145
    :cond_4
    return v4

    .line 146
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 147
    .line 148
    const-string v0, "refillBuffer() called when "

    .line 149
    .line 150
    const-string v1, " bytes were already available in buffer"

    .line 151
    .line 152
    invoke-static {p1, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object p1

    .line 156
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    throw p0
.end method

.method private final U(I)[B
    .locals 6

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Laaxv;->a:[B

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    if-ltz p1, :cond_7

    .line 7
    .line 8
    iget v0, p0, Laawi;->e:I

    .line 9
    .line 10
    iget v1, p0, Laawi;->d:I

    .line 11
    .line 12
    add-int/2addr v0, v1

    .line 13
    iget v2, p0, Laawi;->j:I

    .line 14
    .line 15
    invoke-static {v0, p1, v2}, Laawi;->S(III)Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-nez v2, :cond_6

    .line 20
    .line 21
    iget v2, p0, Laawi;->f:I

    .line 22
    .line 23
    invoke-static {v0, p1, v2}, Laawi;->S(III)Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    const-string v4, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 28
    .line 29
    if-eqz v3, :cond_2

    .line 30
    .line 31
    if-lt v2, v0, :cond_1

    .line 32
    .line 33
    sub-int/2addr v2, v0

    .line 34
    invoke-virtual {p0, v2}, Laawi;->B(I)V

    .line 35
    .line 36
    .line 37
    :cond_1
    new-instance p0, Laaya;

    .line 38
    .line 39
    invoke-direct {p0, v4}, Laaya;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_2
    iget v0, p0, Laawi;->c:I

    .line 44
    .line 45
    sub-int/2addr v0, v1

    .line 46
    sub-int v1, p1, v0

    .line 47
    .line 48
    const/16 v2, 0x1000

    .line 49
    .line 50
    if-lt v1, v2, :cond_3

    .line 51
    .line 52
    iget-object v2, p0, Laawi;->a:Ljava/io/InputStream;

    .line 53
    .line 54
    :try_start_0
    invoke-virtual {v2}, Ljava/io/InputStream;->available()I

    .line 55
    .line 56
    .line 57
    move-result v2
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 58
    if-le v1, v2, :cond_3

    .line 59
    .line 60
    const/4 p0, 0x0

    .line 61
    return-object p0

    .line 62
    :catch_0
    move-exception p0

    .line 63
    invoke-virtual {p0}, Laaya;->a()V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :cond_3
    new-array v1, p1, [B

    .line 68
    .line 69
    iget-object v2, p0, Laawi;->b:[B

    .line 70
    .line 71
    iget v3, p0, Laawi;->d:I

    .line 72
    .line 73
    const/4 v5, 0x0

    .line 74
    invoke-static {v2, v3, v1, v5, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 75
    .line 76
    .line 77
    iget v2, p0, Laawi;->e:I

    .line 78
    .line 79
    iget v3, p0, Laawi;->c:I

    .line 80
    .line 81
    add-int/2addr v2, v3

    .line 82
    iput v2, p0, Laawi;->e:I

    .line 83
    .line 84
    iput v5, p0, Laawi;->d:I

    .line 85
    .line 86
    iput v5, p0, Laawi;->c:I

    .line 87
    .line 88
    :goto_0
    if-ge v0, p1, :cond_5

    .line 89
    .line 90
    iget-object v2, p0, Laawi;->a:Ljava/io/InputStream;

    .line 91
    .line 92
    sub-int v3, p1, v0

    .line 93
    .line 94
    :try_start_1
    invoke-virtual {v2, v1, v0, v3}, Ljava/io/InputStream;->read([BII)I

    .line 95
    .line 96
    .line 97
    move-result v2
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1

    .line 98
    const/4 v3, -0x1

    .line 99
    if-eq v2, v3, :cond_4

    .line 100
    .line 101
    iget v3, p0, Laawi;->e:I

    .line 102
    .line 103
    add-int/2addr v3, v2

    .line 104
    iput v3, p0, Laawi;->e:I

    .line 105
    .line 106
    add-int/2addr v0, v2

    .line 107
    goto :goto_0

    .line 108
    :cond_4
    new-instance p0, Laaya;

    .line 109
    .line 110
    invoke-direct {p0, v4}, Laaya;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw p0

    .line 114
    :catch_1
    move-exception p0

    .line 115
    invoke-virtual {p0}, Laaya;->a()V

    .line 116
    .line 117
    .line 118
    throw p0

    .line 119
    :cond_5
    return-object v1

    .line 120
    :cond_6
    new-instance p0, Laaya;

    .line 121
    .line 122
    const-string p1, "Protocol message was too large.  May be malicious.  Use CodedInputStream.setSizeLimit() to increase the size limit. If reading multiple messages, consider resetting the counter between each message using CodedInputStream.resetSizeCounter()."

    .line 123
    .line 124
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    throw p0

    .line 128
    :cond_7
    new-instance p0, Laaya;

    .line 129
    .line 130
    const-string p1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 131
    .line 132
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    throw p0
.end method

.method public static j(Ljava/io/InputStream;[BII)I
    .locals 0

    .line 1
    :try_start_0
    invoke-virtual {p0, p1, p2, p3}, Ljava/io/InputStream;->read([BII)I

    .line 2
    .line 3
    .line 4
    move-result p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    return p0

    .line 6
    :catch_0
    move-exception p0

    .line 7
    invoke-virtual {p0}, Laaya;->a()V

    .line 8
    .line 9
    .line 10
    throw p0
.end method


# virtual methods
.method public final A(I)V
    .locals 0

    .line 1
    iput p1, p0, Laawi;->f:I

    .line 2
    .line 3
    invoke-direct {p0}, Laawi;->Q()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final B(I)V
    .locals 8

    .line 1
    iget v0, p0, Laawi;->c:I

    .line 2
    .line 3
    iget v1, p0, Laawi;->d:I

    .line 4
    .line 5
    sub-int/2addr v0, v1

    .line 6
    if-gt p1, v0, :cond_0

    .line 7
    .line 8
    if-ltz p1, :cond_0

    .line 9
    .line 10
    add-int/2addr v1, p1

    .line 11
    iput v1, p0, Laawi;->d:I

    .line 12
    .line 13
    return-void

    .line 14
    :cond_0
    if-ltz p1, :cond_8

    .line 15
    .line 16
    iget v2, p0, Laawi;->e:I

    .line 17
    .line 18
    add-int/2addr v2, v1

    .line 19
    iget v1, p0, Laawi;->j:I

    .line 20
    .line 21
    invoke-static {v2, p1, v1}, Laawi;->S(III)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_7

    .line 26
    .line 27
    iget v1, p0, Laawi;->f:I

    .line 28
    .line 29
    invoke-static {v2, p1, v1}, Laawi;->S(III)Z

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-eqz v3, :cond_2

    .line 34
    .line 35
    if-lt v1, v2, :cond_1

    .line 36
    .line 37
    sub-int/2addr v1, v2

    .line 38
    invoke-virtual {p0, v1}, Laawi;->B(I)V

    .line 39
    .line 40
    .line 41
    :cond_1
    new-instance p0, Laaya;

    .line 42
    .line 43
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 44
    .line 45
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_2
    iput v2, p0, Laawi;->e:I

    .line 50
    .line 51
    const/4 v1, 0x0

    .line 52
    iput v1, p0, Laawi;->c:I

    .line 53
    .line 54
    iput v1, p0, Laawi;->d:I

    .line 55
    .line 56
    :goto_0
    if-ge v0, p1, :cond_4

    .line 57
    .line 58
    :try_start_0
    iget-object v1, p0, Laawi;->a:Ljava/io/InputStream;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 59
    .line 60
    sub-int v2, p1, v0

    .line 61
    .line 62
    int-to-long v2, v2

    .line 63
    :try_start_1
    invoke-virtual {v1, v2, v3}, Ljava/io/InputStream;->skip(J)J

    .line 64
    .line 65
    .line 66
    move-result-wide v4
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 67
    const-wide/16 v6, 0x0

    .line 68
    .line 69
    cmp-long v1, v4, v6

    .line 70
    .line 71
    if-ltz v1, :cond_3

    .line 72
    .line 73
    cmp-long v2, v4, v2

    .line 74
    .line 75
    if-gtz v2, :cond_3

    .line 76
    .line 77
    if-eqz v1, :cond_4

    .line 78
    .line 79
    long-to-int v1, v4

    .line 80
    add-int/2addr v0, v1

    .line 81
    goto :goto_0

    .line 82
    :cond_3
    :try_start_2
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 83
    .line 84
    iget-object v1, p0, Laawi;->a:Ljava/io/InputStream;

    .line 85
    .line 86
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    new-instance v2, Ljava/lang/StringBuilder;

    .line 95
    .line 96
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const-string v1, "#skip returned invalid result: "

    .line 103
    .line 104
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v2, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    const-string v1, "\nThe InputStream implementation is buggy."

    .line 111
    .line 112
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    invoke-direct {p1, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    throw p1

    .line 123
    :catch_0
    move-exception p1

    .line 124
    invoke-virtual {p1}, Laaya;->a()V

    .line 125
    .line 126
    .line 127
    throw p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 128
    :catchall_0
    move-exception p1

    .line 129
    iget v1, p0, Laawi;->e:I

    .line 130
    .line 131
    add-int/2addr v1, v0

    .line 132
    iput v1, p0, Laawi;->e:I

    .line 133
    .line 134
    invoke-direct {p0}, Laawi;->Q()V

    .line 135
    .line 136
    .line 137
    throw p1

    .line 138
    :cond_4
    iget v1, p0, Laawi;->e:I

    .line 139
    .line 140
    add-int/2addr v1, v0

    .line 141
    iput v1, p0, Laawi;->e:I

    .line 142
    .line 143
    invoke-direct {p0}, Laawi;->Q()V

    .line 144
    .line 145
    .line 146
    if-ge v0, p1, :cond_6

    .line 147
    .line 148
    iget v0, p0, Laawi;->c:I

    .line 149
    .line 150
    iget v1, p0, Laawi;->d:I

    .line 151
    .line 152
    sub-int v1, v0, v1

    .line 153
    .line 154
    iput v0, p0, Laawi;->d:I

    .line 155
    .line 156
    const/4 v0, 0x1

    .line 157
    invoke-direct {p0, v0}, Laawi;->R(I)V

    .line 158
    .line 159
    .line 160
    :goto_1
    sub-int v2, p1, v1

    .line 161
    .line 162
    iget v3, p0, Laawi;->c:I

    .line 163
    .line 164
    if-le v2, v3, :cond_5

    .line 165
    .line 166
    add-int/2addr v1, v3

    .line 167
    iput v3, p0, Laawi;->d:I

    .line 168
    .line 169
    invoke-direct {p0, v0}, Laawi;->R(I)V

    .line 170
    .line 171
    .line 172
    goto :goto_1

    .line 173
    :cond_5
    iput v2, p0, Laawi;->d:I

    .line 174
    .line 175
    :cond_6
    return-void

    .line 176
    :cond_7
    new-instance p0, Laaya;

    .line 177
    .line 178
    const-string p1, "Protocol message was too large.  May be malicious.  Use CodedInputStream.setSizeLimit() to increase the size limit. If reading multiple messages, consider resetting the counter between each message using CodedInputStream.resetSizeCounter()."

    .line 179
    .line 180
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    throw p0

    .line 184
    :cond_8
    new-instance p0, Laaya;

    .line 185
    .line 186
    const-string p1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 187
    .line 188
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    throw p0
.end method

.method public final C()Z
    .locals 2

    .line 1
    iget v0, p0, Laawi;->d:I

    .line 2
    .line 3
    iget v1, p0, Laawi;->c:I

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    invoke-direct {p0, v0}, Laawi;->T(I)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-eqz p0, :cond_1

    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :cond_1
    return v0
.end method

.method public final D()Z
    .locals 4

    .line 1
    invoke-virtual {p0}, Laawi;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    cmp-long p0, v0, v2

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final E(I)Z
    .locals 6

    .line 1
    and-int/lit8 v0, p1, 0x7

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    if-eq v0, v2, :cond_4

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_3

    .line 11
    .line 12
    const/4 v3, 0x4

    .line 13
    const/4 v4, 0x3

    .line 14
    if-eq v0, v4, :cond_2

    .line 15
    .line 16
    if-eq v0, v3, :cond_1

    .line 17
    .line 18
    const/4 p1, 0x5

    .line 19
    if-ne v0, p1, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0, v3}, Laawi;->B(I)V

    .line 22
    .line 23
    .line 24
    goto :goto_2

    .line 25
    :cond_0
    new-instance p0, Laaxz;

    .line 26
    .line 27
    invoke-direct {p0}, Laaxz;-><init>()V

    .line 28
    .line 29
    .line 30
    throw p0

    .line 31
    :cond_1
    invoke-virtual {p0}, Laawj;->N()V

    .line 32
    .line 33
    .line 34
    goto :goto_3

    .line 35
    :cond_2
    invoke-virtual {p0}, Laawj;->O()V

    .line 36
    .line 37
    .line 38
    ushr-int/2addr p1, v4

    .line 39
    shl-int/2addr p1, v4

    .line 40
    or-int/2addr p1, v3

    .line 41
    invoke-virtual {p0, p1}, Laawi;->z(I)V

    .line 42
    .line 43
    .line 44
    goto :goto_2

    .line 45
    :cond_3
    invoke-virtual {p0}, Laawi;->k()I

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    invoke-virtual {p0, p1}, Laawi;->B(I)V

    .line 50
    .line 51
    .line 52
    goto :goto_2

    .line 53
    :cond_4
    const/16 p1, 0x8

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Laawi;->B(I)V

    .line 56
    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_5
    iget p1, p0, Laawi;->c:I

    .line 60
    .line 61
    iget v0, p0, Laawi;->d:I

    .line 62
    .line 63
    sub-int/2addr p1, v0

    .line 64
    const-string v0, "CodedInputStream encountered a malformed varint."

    .line 65
    .line 66
    const/16 v3, 0xa

    .line 67
    .line 68
    if-lt p1, v3, :cond_7

    .line 69
    .line 70
    :goto_0
    if-ge v1, v3, :cond_6

    .line 71
    .line 72
    iget-object p1, p0, Laawi;->b:[B

    .line 73
    .line 74
    iget v4, p0, Laawi;->d:I

    .line 75
    .line 76
    add-int/lit8 v5, v4, 0x1

    .line 77
    .line 78
    iput v5, p0, Laawi;->d:I

    .line 79
    .line 80
    aget-byte p1, p1, v4

    .line 81
    .line 82
    if-gez p1, :cond_8

    .line 83
    .line 84
    add-int/lit8 v1, v1, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_6
    new-instance p0, Laaya;

    .line 88
    .line 89
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0

    .line 93
    :cond_7
    :goto_1
    if-ge v1, v3, :cond_9

    .line 94
    .line 95
    invoke-virtual {p0}, Laawi;->a()B

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    if-gez p1, :cond_8

    .line 100
    .line 101
    add-int/lit8 v1, v1, 0x1

    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_8
    :goto_2
    move v1, v2

    .line 105
    :goto_3
    return v1

    .line 106
    :cond_9
    new-instance p0, Laaya;

    .line 107
    .line 108
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0
.end method

.method public final F()V
    .locals 0

    .line 1
    return-void
.end method

.method public final G()J
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Laawi;->d:I

    .line 4
    .line 5
    iget v2, v0, Laawi;->c:I

    .line 6
    .line 7
    sub-int/2addr v2, v1

    .line 8
    const/16 v3, 0x8

    .line 9
    .line 10
    if-ge v2, v3, :cond_0

    .line 11
    .line 12
    invoke-direct {v0, v3}, Laawi;->R(I)V

    .line 13
    .line 14
    .line 15
    iget v1, v0, Laawi;->d:I

    .line 16
    .line 17
    :cond_0
    iget-object v2, v0, Laawi;->b:[B

    .line 18
    .line 19
    add-int/lit8 v4, v1, 0x8

    .line 20
    .line 21
    iput v4, v0, Laawi;->d:I

    .line 22
    .line 23
    aget-byte v0, v2, v1

    .line 24
    .line 25
    int-to-long v4, v0

    .line 26
    add-int/lit8 v0, v1, 0x1

    .line 27
    .line 28
    aget-byte v0, v2, v0

    .line 29
    .line 30
    int-to-long v6, v0

    .line 31
    const-wide/16 v8, 0xff

    .line 32
    .line 33
    and-long/2addr v6, v8

    .line 34
    and-long/2addr v4, v8

    .line 35
    shl-long/2addr v6, v3

    .line 36
    add-int/lit8 v0, v1, 0x2

    .line 37
    .line 38
    aget-byte v0, v2, v0

    .line 39
    .line 40
    int-to-long v10, v0

    .line 41
    add-int/lit8 v0, v1, 0x3

    .line 42
    .line 43
    aget-byte v0, v2, v0

    .line 44
    .line 45
    int-to-long v12, v0

    .line 46
    add-int/lit8 v0, v1, 0x4

    .line 47
    .line 48
    aget-byte v0, v2, v0

    .line 49
    .line 50
    int-to-long v14, v0

    .line 51
    add-int/lit8 v0, v1, 0x5

    .line 52
    .line 53
    aget-byte v0, v2, v0

    .line 54
    .line 55
    move-wide/from16 v16, v8

    .line 56
    .line 57
    int-to-long v8, v0

    .line 58
    add-int/lit8 v0, v1, 0x6

    .line 59
    .line 60
    aget-byte v0, v2, v0

    .line 61
    .line 62
    move v3, v1

    .line 63
    int-to-long v0, v0

    .line 64
    add-int/lit8 v3, v3, 0x7

    .line 65
    .line 66
    aget-byte v2, v2, v3

    .line 67
    .line 68
    int-to-long v2, v2

    .line 69
    and-long v10, v10, v16

    .line 70
    .line 71
    or-long/2addr v4, v6

    .line 72
    and-long v12, v12, v16

    .line 73
    .line 74
    const/16 v6, 0x10

    .line 75
    .line 76
    shl-long/2addr v10, v6

    .line 77
    or-long/2addr v4, v10

    .line 78
    and-long v14, v14, v16

    .line 79
    .line 80
    const/16 v6, 0x18

    .line 81
    .line 82
    shl-long/2addr v12, v6

    .line 83
    or-long/2addr v4, v12

    .line 84
    and-long v8, v8, v16

    .line 85
    .line 86
    const/16 v6, 0x20

    .line 87
    .line 88
    shl-long/2addr v14, v6

    .line 89
    or-long/2addr v4, v14

    .line 90
    and-long v0, v0, v16

    .line 91
    .line 92
    const/16 v6, 0x28

    .line 93
    .line 94
    shl-long/2addr v8, v6

    .line 95
    or-long/2addr v4, v8

    .line 96
    and-long v2, v2, v16

    .line 97
    .line 98
    const/16 v6, 0x30

    .line 99
    .line 100
    shl-long/2addr v0, v6

    .line 101
    or-long/2addr v4, v0

    .line 102
    const/16 v0, 0x38

    .line 103
    .line 104
    shl-long/2addr v2, v0

    .line 105
    or-long/2addr v4, v2

    .line 106
    return-wide v4
.end method

.method final H()J
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    const-wide/16 v1, 0x0

    .line 3
    .line 4
    :goto_0
    const/16 v3, 0x40

    .line 5
    .line 6
    if-ge v0, v3, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0}, Laawi;->a()B

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    and-int/lit8 v4, v3, 0x7f

    .line 13
    .line 14
    int-to-long v4, v4

    .line 15
    shl-long/2addr v4, v0

    .line 16
    or-long/2addr v1, v4

    .line 17
    and-int/lit16 v3, v3, 0x80

    .line 18
    .line 19
    if-nez v3, :cond_0

    .line 20
    .line 21
    return-wide v1

    .line 22
    :cond_0
    add-int/lit8 v0, v0, 0x7

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    new-instance p0, Laaya;

    .line 26
    .line 27
    const-string v0, "CodedInputStream encountered a malformed varint."

    .line 28
    .line 29
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw p0
.end method

.method public final I(I)[B
    .locals 4

    .line 1
    invoke-direct {p0, p1}, Laawi;->U(I)[B

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    return-object v0

    .line 8
    :cond_0
    iget v0, p0, Laawi;->d:I

    .line 9
    .line 10
    iget v1, p0, Laawi;->c:I

    .line 11
    .line 12
    sub-int v2, v1, v0

    .line 13
    .line 14
    iget v3, p0, Laawi;->e:I

    .line 15
    .line 16
    add-int/2addr v3, v1

    .line 17
    iput v3, p0, Laawi;->e:I

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    iput v1, p0, Laawi;->d:I

    .line 21
    .line 22
    iput v1, p0, Laawi;->c:I

    .line 23
    .line 24
    sub-int v3, p1, v2

    .line 25
    .line 26
    invoke-direct {p0, v3}, Laawi;->P(I)Ljava/util/List;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    new-array p1, p1, [B

    .line 31
    .line 32
    iget-object p0, p0, Laawi;->b:[B

    .line 33
    .line 34
    invoke-static {p0, v0, p1, v1, v2}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 35
    .line 36
    .line 37
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_1

    .line 46
    .line 47
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, [B

    .line 52
    .line 53
    array-length v3, v0

    .line 54
    invoke-static {v0, v1, p1, v2, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 55
    .line 56
    .line 57
    add-int/2addr v2, v3

    .line 58
    goto :goto_0

    .line 59
    :cond_1
    return-object p1
.end method

.method public final a()B
    .locals 3

    .line 1
    iget v0, p0, Laawi;->d:I

    .line 2
    .line 3
    iget v1, p0, Laawi;->c:I

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    invoke-direct {p0, v0}, Laawi;->R(I)V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Laawi;->b:[B

    .line 12
    .line 13
    iget v1, p0, Laawi;->d:I

    .line 14
    .line 15
    add-int/lit8 v2, v1, 0x1

    .line 16
    .line 17
    iput v2, p0, Laawi;->d:I

    .line 18
    .line 19
    aget-byte p0, v0, v1

    .line 20
    .line 21
    return p0
.end method

.method public final b()D
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawi;->G()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    invoke-static {v0, v1}, Ljava/lang/Double;->longBitsToDouble(J)D

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public final c()F
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawi;->r()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final d()I
    .locals 2

    .line 1
    iget v0, p0, Laawi;->f:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    const/4 p0, -0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget v1, p0, Laawi;->e:I

    .line 11
    .line 12
    iget p0, p0, Laawi;->d:I

    .line 13
    .line 14
    add-int/2addr v1, p0

    .line 15
    sub-int p0, v0, v1

    .line 16
    .line 17
    :goto_0
    return p0
.end method

.method public final e()I
    .locals 1

    .line 1
    iget v0, p0, Laawi;->e:I

    .line 2
    .line 3
    iget p0, p0, Laawi;->d:I

    .line 4
    .line 5
    add-int/2addr v0, p0

    .line 6
    return v0
.end method

.method public final f(I)I
    .locals 3

    .line 1
    if-ltz p1, :cond_2

    .line 2
    .line 3
    iget v0, p0, Laawi;->e:I

    .line 4
    .line 5
    iget v1, p0, Laawi;->d:I

    .line 6
    .line 7
    add-int/2addr v0, v1

    .line 8
    const v1, 0x7fffffff

    .line 9
    .line 10
    .line 11
    sub-int/2addr v1, v0

    .line 12
    if-gt p1, v1, :cond_1

    .line 13
    .line 14
    iget v1, p0, Laawi;->f:I

    .line 15
    .line 16
    invoke-static {v0, p1, v1}, Laawi;->S(III)Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-nez v2, :cond_0

    .line 21
    .line 22
    add-int/2addr v0, p1

    .line 23
    iput v0, p0, Laawi;->f:I

    .line 24
    .line 25
    invoke-direct {p0}, Laawi;->Q()V

    .line 26
    .line 27
    .line 28
    return v1

    .line 29
    :cond_0
    new-instance p0, Laaya;

    .line 30
    .line 31
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 32
    .line 33
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw p0

    .line 37
    :cond_1
    new-instance p0, Laaya;

    .line 38
    .line 39
    const-string p1, "Protocol message was too large.  May be malicious.  Use CodedInputStream.setSizeLimit() to increase the size limit. If reading multiple messages, consider resetting the counter between each message using CodedInputStream.resetSizeCounter()."

    .line 40
    .line 41
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    throw p0

    .line 45
    :cond_2
    new-instance p0, Laaya;

    .line 46
    .line 47
    const-string p1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 48
    .line 49
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0
.end method

.method public final g()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawi;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final h()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawi;->r()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final i()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawi;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final k()I
    .locals 6

    .line 1
    iget v0, p0, Laawi;->d:I

    .line 2
    .line 3
    iget v1, p0, Laawi;->c:I

    .line 4
    .line 5
    if-eq v1, v0, :cond_6

    .line 6
    .line 7
    iget-object v2, p0, Laawi;->b:[B

    .line 8
    .line 9
    add-int/lit8 v3, v0, 0x1

    .line 10
    .line 11
    aget-byte v4, v2, v0

    .line 12
    .line 13
    if-ltz v4, :cond_0

    .line 14
    .line 15
    iput v3, p0, Laawi;->d:I

    .line 16
    .line 17
    goto :goto_3

    .line 18
    :cond_0
    sub-int/2addr v1, v3

    .line 19
    const/16 v5, 0x9

    .line 20
    .line 21
    if-lt v1, v5, :cond_6

    .line 22
    .line 23
    add-int/lit8 v1, v0, 0x2

    .line 24
    .line 25
    aget-byte v3, v2, v3

    .line 26
    .line 27
    shl-int/lit8 v3, v3, 0x7

    .line 28
    .line 29
    xor-int/2addr v4, v3

    .line 30
    if-gez v4, :cond_1

    .line 31
    .line 32
    xor-int/lit8 v4, v4, -0x80

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_1
    add-int/lit8 v3, v0, 0x3

    .line 36
    .line 37
    aget-byte v1, v2, v1

    .line 38
    .line 39
    shl-int/lit8 v1, v1, 0xe

    .line 40
    .line 41
    xor-int/2addr v4, v1

    .line 42
    if-ltz v4, :cond_2

    .line 43
    .line 44
    xor-int/lit16 v4, v4, 0x3f80

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_2
    add-int/lit8 v1, v0, 0x4

    .line 48
    .line 49
    aget-byte v3, v2, v3

    .line 50
    .line 51
    shl-int/lit8 v3, v3, 0x15

    .line 52
    .line 53
    xor-int/2addr v4, v3

    .line 54
    if-gez v4, :cond_3

    .line 55
    .line 56
    const v0, -0x1fc080

    .line 57
    .line 58
    .line 59
    xor-int/2addr v4, v0

    .line 60
    goto :goto_1

    .line 61
    :cond_3
    add-int/lit8 v3, v0, 0x5

    .line 62
    .line 63
    aget-byte v1, v2, v1

    .line 64
    .line 65
    shl-int/lit8 v5, v1, 0x1c

    .line 66
    .line 67
    xor-int/2addr v4, v5

    .line 68
    const v5, 0xfe03f80

    .line 69
    .line 70
    .line 71
    xor-int/2addr v4, v5

    .line 72
    if-gez v1, :cond_4

    .line 73
    .line 74
    add-int/lit8 v1, v0, 0x6

    .line 75
    .line 76
    aget-byte v3, v2, v3

    .line 77
    .line 78
    if-gez v3, :cond_5

    .line 79
    .line 80
    add-int/lit8 v3, v0, 0x7

    .line 81
    .line 82
    aget-byte v1, v2, v1

    .line 83
    .line 84
    if-gez v1, :cond_4

    .line 85
    .line 86
    add-int/lit8 v1, v0, 0x8

    .line 87
    .line 88
    aget-byte v3, v2, v3

    .line 89
    .line 90
    if-gez v3, :cond_5

    .line 91
    .line 92
    add-int/lit8 v3, v0, 0x9

    .line 93
    .line 94
    aget-byte v1, v2, v1

    .line 95
    .line 96
    if-gez v1, :cond_4

    .line 97
    .line 98
    add-int/lit8 v1, v0, 0xa

    .line 99
    .line 100
    aget-byte v0, v2, v3

    .line 101
    .line 102
    if-gez v0, :cond_5

    .line 103
    .line 104
    goto :goto_2

    .line 105
    :cond_4
    :goto_0
    move v1, v3

    .line 106
    :cond_5
    :goto_1
    iput v1, p0, Laawi;->d:I

    .line 107
    .line 108
    goto :goto_3

    .line 109
    :cond_6
    :goto_2
    invoke-virtual {p0}, Laawi;->H()J

    .line 110
    .line 111
    .line 112
    move-result-wide v0

    .line 113
    long-to-int v4, v0

    .line 114
    :goto_3
    return v4
.end method

.method public final l()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawi;->r()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final m()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Laawi;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    ushr-int/lit8 v0, p0, 0x1

    .line 6
    .line 7
    and-int/lit8 p0, p0, 0x1

    .line 8
    .line 9
    neg-int p0, p0

    .line 10
    xor-int/2addr v0, p0

    .line 11
    return v0
.end method

.method public final n()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Laawi;->C()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput v0, p0, Laawi;->n:I

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Laawi;->k()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iput v0, p0, Laawi;->n:I

    .line 16
    .line 17
    ushr-int/lit8 p0, v0, 0x3

    .line 18
    .line 19
    if-eqz p0, :cond_1

    .line 20
    .line 21
    :goto_0
    return v0

    .line 22
    :cond_1
    new-instance p0, Laaya;

    .line 23
    .line 24
    const-string v0, "Protocol message contained an invalid tag (zero)."

    .line 25
    .line 26
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method public final o()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawi;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final p()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawi;->G()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final q()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawi;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final r()I
    .locals 4

    .line 1
    iget v0, p0, Laawi;->d:I

    .line 2
    .line 3
    iget v1, p0, Laawi;->c:I

    .line 4
    .line 5
    sub-int/2addr v1, v0

    .line 6
    const/4 v2, 0x4

    .line 7
    if-ge v1, v2, :cond_0

    .line 8
    .line 9
    invoke-direct {p0, v2}, Laawi;->R(I)V

    .line 10
    .line 11
    .line 12
    iget v0, p0, Laawi;->d:I

    .line 13
    .line 14
    :cond_0
    iget-object v1, p0, Laawi;->b:[B

    .line 15
    .line 16
    add-int/lit8 v2, v0, 0x4

    .line 17
    .line 18
    iput v2, p0, Laawi;->d:I

    .line 19
    .line 20
    aget-byte p0, v1, v0

    .line 21
    .line 22
    and-int/lit16 p0, p0, 0xff

    .line 23
    .line 24
    add-int/lit8 v2, v0, 0x1

    .line 25
    .line 26
    aget-byte v2, v1, v2

    .line 27
    .line 28
    and-int/lit16 v2, v2, 0xff

    .line 29
    .line 30
    add-int/lit8 v3, v0, 0x2

    .line 31
    .line 32
    aget-byte v3, v1, v3

    .line 33
    .line 34
    and-int/lit16 v3, v3, 0xff

    .line 35
    .line 36
    add-int/lit8 v0, v0, 0x3

    .line 37
    .line 38
    aget-byte v0, v1, v0

    .line 39
    .line 40
    and-int/lit16 v0, v0, 0xff

    .line 41
    .line 42
    shl-int/lit8 v2, v2, 0x8

    .line 43
    .line 44
    or-int/2addr p0, v2

    .line 45
    shl-int/lit8 v3, v3, 0x10

    .line 46
    .line 47
    or-int/2addr p0, v3

    .line 48
    shl-int/lit8 v0, v0, 0x18

    .line 49
    .line 50
    or-int/2addr p0, v0

    .line 51
    return p0
.end method

.method public final s()J
    .locals 13

    .line 1
    iget v0, p0, Laawi;->d:I

    .line 2
    .line 3
    iget v1, p0, Laawi;->c:I

    .line 4
    .line 5
    if-eq v1, v0, :cond_9

    .line 6
    .line 7
    iget-object v2, p0, Laawi;->b:[B

    .line 8
    .line 9
    add-int/lit8 v3, v0, 0x1

    .line 10
    .line 11
    aget-byte v4, v2, v0

    .line 12
    .line 13
    if-ltz v4, :cond_0

    .line 14
    .line 15
    iput v3, p0, Laawi;->d:I

    .line 16
    .line 17
    int-to-long v0, v4

    .line 18
    return-wide v0

    .line 19
    :cond_0
    sub-int/2addr v1, v3

    .line 20
    const/16 v5, 0x9

    .line 21
    .line 22
    if-lt v1, v5, :cond_9

    .line 23
    .line 24
    add-int/lit8 v1, v0, 0x2

    .line 25
    .line 26
    aget-byte v3, v2, v3

    .line 27
    .line 28
    shl-int/lit8 v3, v3, 0x7

    .line 29
    .line 30
    xor-int/2addr v4, v3

    .line 31
    if-gez v4, :cond_1

    .line 32
    .line 33
    xor-int/lit8 v4, v4, -0x80

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    add-int/lit8 v3, v0, 0x3

    .line 37
    .line 38
    aget-byte v1, v2, v1

    .line 39
    .line 40
    shl-int/lit8 v1, v1, 0xe

    .line 41
    .line 42
    xor-int/2addr v4, v1

    .line 43
    if-ltz v4, :cond_2

    .line 44
    .line 45
    xor-int/lit16 v4, v4, 0x3f80

    .line 46
    .line 47
    int-to-long v0, v4

    .line 48
    goto/16 :goto_4

    .line 49
    .line 50
    :cond_2
    add-int/lit8 v1, v0, 0x4

    .line 51
    .line 52
    aget-byte v3, v2, v3

    .line 53
    .line 54
    shl-int/lit8 v3, v3, 0x15

    .line 55
    .line 56
    xor-int/2addr v4, v3

    .line 57
    if-gez v4, :cond_3

    .line 58
    .line 59
    const v0, -0x1fc080

    .line 60
    .line 61
    .line 62
    xor-int/2addr v4, v0

    .line 63
    :goto_0
    int-to-long v2, v4

    .line 64
    move-wide v11, v2

    .line 65
    move v3, v1

    .line 66
    move-wide v0, v11

    .line 67
    goto/16 :goto_4

    .line 68
    .line 69
    :cond_3
    add-int/lit8 v3, v0, 0x5

    .line 70
    .line 71
    aget-byte v1, v2, v1

    .line 72
    .line 73
    int-to-long v5, v1

    .line 74
    int-to-long v7, v4

    .line 75
    const/16 v1, 0x1c

    .line 76
    .line 77
    shl-long/2addr v5, v1

    .line 78
    xor-long/2addr v7, v5

    .line 79
    const-wide/16 v4, 0x0

    .line 80
    .line 81
    cmp-long v1, v7, v4

    .line 82
    .line 83
    if-ltz v1, :cond_4

    .line 84
    .line 85
    const-wide/32 v0, 0xfe03f80

    .line 86
    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_4
    add-int/lit8 v1, v0, 0x6

    .line 90
    .line 91
    aget-byte v3, v2, v3

    .line 92
    .line 93
    int-to-long v9, v3

    .line 94
    const/16 v3, 0x23

    .line 95
    .line 96
    shl-long/2addr v9, v3

    .line 97
    xor-long/2addr v7, v9

    .line 98
    cmp-long v3, v7, v4

    .line 99
    .line 100
    if-gez v3, :cond_5

    .line 101
    .line 102
    const-wide v2, -0x7f01fc080L

    .line 103
    .line 104
    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_5
    add-int/lit8 v3, v0, 0x7

    .line 109
    .line 110
    aget-byte v1, v2, v1

    .line 111
    .line 112
    int-to-long v9, v1

    .line 113
    const/16 v1, 0x2a

    .line 114
    .line 115
    shl-long/2addr v9, v1

    .line 116
    xor-long/2addr v7, v9

    .line 117
    cmp-long v1, v7, v4

    .line 118
    .line 119
    if-ltz v1, :cond_6

    .line 120
    .line 121
    const-wide v0, 0x3f80fe03f80L

    .line 122
    .line 123
    .line 124
    .line 125
    .line 126
    goto :goto_2

    .line 127
    :cond_6
    add-int/lit8 v1, v0, 0x8

    .line 128
    .line 129
    aget-byte v3, v2, v3

    .line 130
    .line 131
    int-to-long v9, v3

    .line 132
    const/16 v3, 0x31

    .line 133
    .line 134
    shl-long/2addr v9, v3

    .line 135
    xor-long/2addr v7, v9

    .line 136
    cmp-long v3, v7, v4

    .line 137
    .line 138
    if-gez v3, :cond_7

    .line 139
    .line 140
    const-wide v2, -0x1fc07f01fc080L

    .line 141
    .line 142
    .line 143
    .line 144
    .line 145
    :goto_1
    xor-long/2addr v7, v2

    .line 146
    move v3, v1

    .line 147
    goto :goto_3

    .line 148
    :cond_7
    add-int/lit8 v3, v0, 0x9

    .line 149
    .line 150
    aget-byte v1, v2, v1

    .line 151
    .line 152
    int-to-long v9, v1

    .line 153
    const/16 v1, 0x38

    .line 154
    .line 155
    shl-long/2addr v9, v1

    .line 156
    xor-long/2addr v7, v9

    .line 157
    cmp-long v1, v7, v4

    .line 158
    .line 159
    if-ltz v1, :cond_8

    .line 160
    .line 161
    const-wide v0, 0xfe03f80fe03f80L

    .line 162
    .line 163
    .line 164
    .line 165
    .line 166
    :goto_2
    xor-long/2addr v7, v0

    .line 167
    goto :goto_3

    .line 168
    :cond_8
    aget-byte v1, v2, v3

    .line 169
    .line 170
    int-to-long v2, v1

    .line 171
    const/16 v6, 0x3f

    .line 172
    .line 173
    shl-long/2addr v2, v6

    .line 174
    xor-long/2addr v7, v2

    .line 175
    cmp-long v2, v7, v4

    .line 176
    .line 177
    if-ltz v2, :cond_9

    .line 178
    .line 179
    add-int/lit8 v0, v0, 0xa

    .line 180
    .line 181
    if-ltz v1, :cond_9

    .line 182
    .line 183
    const-wide v1, -0x7f01fc07f01fc080L    # -6.838959413692434E-304

    .line 184
    .line 185
    .line 186
    .line 187
    .line 188
    xor-long/2addr v7, v1

    .line 189
    move v3, v0

    .line 190
    :goto_3
    move-wide v0, v7

    .line 191
    :goto_4
    iput v3, p0, Laawi;->d:I

    .line 192
    .line 193
    goto :goto_5

    .line 194
    :cond_9
    invoke-virtual {p0}, Laawi;->H()J

    .line 195
    .line 196
    .line 197
    move-result-wide v0

    .line 198
    :goto_5
    return-wide v0
.end method

.method public final t()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawi;->G()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final u()J
    .locals 6

    .line 1
    invoke-virtual {p0}, Laawi;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const/4 p0, 0x1

    .line 6
    ushr-long v2, v0, p0

    .line 7
    .line 8
    const-wide/16 v4, 0x1

    .line 9
    .line 10
    and-long/2addr v0, v4

    .line 11
    neg-long v0, v0

    .line 12
    xor-long/2addr v2, v0

    .line 13
    return-wide v2
.end method

.method public final v()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawi;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final w()Laawg;
    .locals 5

    .line 1
    invoke-virtual {p0}, Laawi;->k()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget v1, p0, Laawi;->c:I

    .line 6
    .line 7
    iget v2, p0, Laawi;->d:I

    .line 8
    .line 9
    sub-int/2addr v1, v2

    .line 10
    if-gt v0, v1, :cond_0

    .line 11
    .line 12
    if-lez v0, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Laawi;->b:[B

    .line 15
    .line 16
    invoke-static {v1, v2, v0}, Laawg;->B([BII)Laawg;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iget v2, p0, Laawi;->d:I

    .line 21
    .line 22
    add-int/2addr v2, v0

    .line 23
    iput v2, p0, Laawi;->d:I

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_0
    if-nez v0, :cond_1

    .line 27
    .line 28
    sget-object v1, Laawg;->d:Laawg;

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_1
    if-ltz v0, :cond_4

    .line 32
    .line 33
    invoke-direct {p0, v0}, Laawi;->U(I)[B

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    if-eqz v1, :cond_2

    .line 38
    .line 39
    invoke-static {v1}, Laawg;->D([B)Laawg;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    goto :goto_1

    .line 44
    :cond_2
    iget v1, p0, Laawi;->d:I

    .line 45
    .line 46
    iget v2, p0, Laawi;->c:I

    .line 47
    .line 48
    sub-int v3, v2, v1

    .line 49
    .line 50
    iget v4, p0, Laawi;->e:I

    .line 51
    .line 52
    add-int/2addr v4, v2

    .line 53
    iput v4, p0, Laawi;->e:I

    .line 54
    .line 55
    const/4 v2, 0x0

    .line 56
    iput v2, p0, Laawi;->d:I

    .line 57
    .line 58
    iput v2, p0, Laawi;->c:I

    .line 59
    .line 60
    sub-int v4, v0, v3

    .line 61
    .line 62
    invoke-direct {p0, v4}, Laawi;->P(I)Ljava/util/List;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    new-array v0, v0, [B

    .line 67
    .line 68
    iget-object p0, p0, Laawi;->b:[B

    .line 69
    .line 70
    invoke-static {p0, v1, v0, v2, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 71
    .line 72
    .line 73
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    if-eqz v1, :cond_3

    .line 82
    .line 83
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    check-cast v1, [B

    .line 88
    .line 89
    array-length v4, v1

    .line 90
    invoke-static {v1, v2, v0, v3, v4}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 91
    .line 92
    .line 93
    add-int/2addr v3, v4

    .line 94
    goto :goto_0

    .line 95
    :cond_3
    invoke-static {v0}, Laawg;->v([B)Laawg;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    :goto_1
    return-object v1

    .line 100
    :cond_4
    new-instance p0, Laaya;

    .line 101
    .line 102
    const-string v0, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 103
    .line 104
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw p0
.end method

.method public final x()Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Laawi;->k()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    iget v1, p0, Laawi;->c:I

    .line 8
    .line 9
    iget v2, p0, Laawi;->d:I

    .line 10
    .line 11
    sub-int/2addr v1, v2

    .line 12
    if-gt v0, v1, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Laawi;->b:[B

    .line 15
    .line 16
    new-instance v3, Ljava/lang/String;

    .line 17
    .line 18
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 19
    .line 20
    invoke-direct {v3, v1, v2, v0, v4}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 21
    .line 22
    .line 23
    iget v1, p0, Laawi;->d:I

    .line 24
    .line 25
    add-int/2addr v1, v0

    .line 26
    iput v1, p0, Laawi;->d:I

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    if-nez v0, :cond_1

    .line 30
    .line 31
    const-string v3, ""

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    if-ltz v0, :cond_3

    .line 35
    .line 36
    iget v1, p0, Laawi;->c:I

    .line 37
    .line 38
    if-gt v0, v1, :cond_2

    .line 39
    .line 40
    invoke-direct {p0, v0}, Laawi;->R(I)V

    .line 41
    .line 42
    .line 43
    iget-object v1, p0, Laawi;->b:[B

    .line 44
    .line 45
    new-instance v3, Ljava/lang/String;

    .line 46
    .line 47
    iget v2, p0, Laawi;->d:I

    .line 48
    .line 49
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 50
    .line 51
    invoke-direct {v3, v1, v2, v0, v4}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 52
    .line 53
    .line 54
    iget v1, p0, Laawi;->d:I

    .line 55
    .line 56
    add-int/2addr v1, v0

    .line 57
    iput v1, p0, Laawi;->d:I

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_2
    new-instance v3, Ljava/lang/String;

    .line 61
    .line 62
    invoke-virtual {p0, v0}, Laawi;->I(I)[B

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 67
    .line 68
    invoke-direct {v3, p0, v0}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 69
    .line 70
    .line 71
    :goto_0
    return-object v3

    .line 72
    :cond_3
    new-instance p0, Laaya;

    .line 73
    .line 74
    const-string v0, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 75
    .line 76
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    throw p0
.end method

.method public final y()Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Laawi;->k()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget v1, p0, Laawi;->d:I

    .line 6
    .line 7
    iget v2, p0, Laawi;->c:I

    .line 8
    .line 9
    sub-int v3, v2, v1

    .line 10
    .line 11
    const-string v4, ""

    .line 12
    .line 13
    if-gt v0, v3, :cond_0

    .line 14
    .line 15
    if-lez v0, :cond_0

    .line 16
    .line 17
    iget-object v2, p0, Laawi;->b:[B

    .line 18
    .line 19
    add-int v3, v1, v0

    .line 20
    .line 21
    iput v3, p0, Laawi;->d:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    if-eqz v0, :cond_2

    .line 25
    .line 26
    if-ltz v0, :cond_3

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    if-gt v0, v2, :cond_1

    .line 30
    .line 31
    invoke-direct {p0, v0}, Laawi;->R(I)V

    .line 32
    .line 33
    .line 34
    iget-object v2, p0, Laawi;->b:[B

    .line 35
    .line 36
    iput v0, p0, Laawi;->d:I

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    invoke-virtual {p0, v0}, Laawi;->I(I)[B

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    :goto_0
    if-eqz v0, :cond_2

    .line 44
    .line 45
    invoke-static {v2, v1, v0}, Lzwz;->q([BII)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    :cond_2
    return-object v4

    .line 50
    :cond_3
    new-instance p0, Laaya;

    .line 51
    .line 52
    const-string v0, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 53
    .line 54
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0
.end method

.method public final z(I)V
    .locals 0

    .line 1
    iget p0, p0, Laawi;->n:I

    .line 2
    .line 3
    if-ne p0, p1, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Laaya;

    .line 7
    .line 8
    const-string p1, "Protocol message end-group tag did not match expected tag."

    .line 9
    .line 10
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method
