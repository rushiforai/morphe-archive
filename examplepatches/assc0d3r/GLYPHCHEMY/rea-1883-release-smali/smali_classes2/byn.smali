.class public final Lbyn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:I

.field public final c:J

.field public final d:[B


# direct methods
.method public constructor <init>(IIJ[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lbyn;->a:I

    .line 5
    .line 6
    iput p2, p0, Lbyn;->b:I

    .line 7
    .line 8
    iput-wide p3, p0, Lbyn;->c:J

    .line 9
    .line 10
    iput-object p5, p0, Lbyn;->d:[B

    .line 11
    .line 12
    return-void
.end method

.method public static c(Ljava/lang/String;)Lbyn;
    .locals 7

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/16 v3, 0x30

    .line 14
    .line 15
    if-lt v2, v3, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/16 v3, 0x31

    .line 22
    .line 23
    if-gt v2, v3, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    add-int/lit8 p0, p0, -0x30

    .line 30
    .line 31
    int-to-byte p0, p0

    .line 32
    new-array v6, v1, [B

    .line 33
    .line 34
    aput-byte p0, v6, v0

    .line 35
    .line 36
    new-instance v1, Lbyn;

    .line 37
    .line 38
    const/4 v3, 0x1

    .line 39
    const-wide/16 v4, -0x1

    .line 40
    .line 41
    const/4 v2, 0x1

    .line 42
    invoke-direct/range {v1 .. v6}, Lbyn;-><init>(IIJ[B)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    sget-object v0, Lbyp;->i:Ljava/nio/charset/Charset;

    .line 47
    .line 48
    invoke-virtual {p0, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    new-instance v0, Lbyn;

    .line 53
    .line 54
    array-length v2, v5

    .line 55
    const-wide/16 v3, -0x1

    .line 56
    .line 57
    const/4 v1, 0x1

    .line 58
    invoke-direct/range {v0 .. v5}, Lbyn;-><init>(IIJ[B)V

    .line 59
    .line 60
    .line 61
    move-object v1, v0

    .line 62
    :goto_0
    return-object v1
.end method

.method public static d(Ljava/lang/String;)Lbyn;
    .locals 6

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 7
    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    sget-object v0, Lbyp;->i:Ljava/nio/charset/Charset;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 20
    .line 21
    .line 22
    move-result-object v5

    .line 23
    new-instance v0, Lbyn;

    .line 24
    .line 25
    array-length v2, v5

    .line 26
    const-wide/16 v3, -0x1

    .line 27
    .line 28
    const/4 v1, 0x2

    .line 29
    invoke-direct/range {v0 .. v5}, Lbyn;-><init>(IIJ[B)V

    .line 30
    .line 31
    .line 32
    return-object v0
.end method

.method public static e(JLjava/nio/ByteOrder;)Lbyn;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [J

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    aput-wide p0, v0, v1

    .line 6
    .line 7
    invoke-static {v0, p2}, Lbyn;->f([JLjava/nio/ByteOrder;)Lbyn;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static f([JLjava/nio/ByteOrder;)Lbyn;
    .locals 7

    .line 1
    sget-object v0, Lbyp;->g:[I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    aget v0, v0, v1

    .line 5
    .line 6
    array-length v3, p0

    .line 7
    mul-int/2addr v0, v3

    .line 8
    new-array v0, v0, [B

    .line 9
    .line 10
    invoke-static {v0}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v0, p1}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    :goto_0
    if-ge p1, v3, :cond_0

    .line 19
    .line 20
    aget-wide v1, p0, p1

    .line 21
    .line 22
    long-to-int v1, v1

    .line 23
    invoke-virtual {v0, v1}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 24
    .line 25
    .line 26
    add-int/lit8 p1, p1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    new-instance v1, Lbyn;

    .line 30
    .line 31
    const-wide/16 v4, -0x1

    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->array()[B

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    const/4 v2, 0x4

    .line 38
    invoke-direct/range {v1 .. v6}, Lbyn;-><init>(IIJ[B)V

    .line 39
    .line 40
    .line 41
    return-object v1
.end method

.method public static g(Lbyo;Ljava/nio/ByteOrder;)Lbyn;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [Lbyo;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    aput-object p0, v0, v1

    .line 6
    .line 7
    invoke-static {v0, p1}, Lbyn;->h([Lbyo;Ljava/nio/ByteOrder;)Lbyn;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public static h([Lbyo;Ljava/nio/ByteOrder;)Lbyn;
    .locals 7

    .line 1
    sget-object v0, Lbyp;->g:[I

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    aget v0, v0, v1

    .line 5
    .line 6
    array-length v3, p0

    .line 7
    mul-int/2addr v0, v3

    .line 8
    new-array v0, v0, [B

    .line 9
    .line 10
    invoke-static {v0}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v0, p1}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    :goto_0
    if-ge p1, v3, :cond_0

    .line 19
    .line 20
    aget-object v1, p0, p1

    .line 21
    .line 22
    iget-wide v4, v1, Lbyo;->a:J

    .line 23
    .line 24
    long-to-int v2, v4

    .line 25
    invoke-virtual {v0, v2}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 26
    .line 27
    .line 28
    iget-wide v1, v1, Lbyo;->b:J

    .line 29
    .line 30
    long-to-int v1, v1

    .line 31
    invoke-virtual {v0, v1}, Ljava/nio/ByteBuffer;->putInt(I)Ljava/nio/ByteBuffer;

    .line 32
    .line 33
    .line 34
    add-int/lit8 p1, p1, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    new-instance v1, Lbyn;

    .line 38
    .line 39
    const-wide/16 v4, -0x1

    .line 40
    .line 41
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->array()[B

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    const/4 v2, 0x5

    .line 46
    invoke-direct/range {v1 .. v6}, Lbyn;-><init>(IIJ[B)V

    .line 47
    .line 48
    .line 49
    return-object v1
.end method

.method public static i(ILjava/nio/ByteOrder;)Lbyn;
    .locals 0

    .line 1
    filled-new-array {p0}, [I

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0, p1}, Lbyn;->j([ILjava/nio/ByteOrder;)Lbyn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static j([ILjava/nio/ByteOrder;)Lbyn;
    .locals 7

    .line 1
    sget-object v0, Lbyp;->g:[I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    aget v0, v0, v1

    .line 5
    .line 6
    array-length v3, p0

    .line 7
    mul-int/2addr v0, v3

    .line 8
    new-array v0, v0, [B

    .line 9
    .line 10
    invoke-static {v0}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {v0, p1}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    :goto_0
    if-ge p1, v3, :cond_0

    .line 19
    .line 20
    aget v1, p0, p1

    .line 21
    .line 22
    int-to-short v1, v1

    .line 23
    invoke-virtual {v0, v1}, Ljava/nio/ByteBuffer;->putShort(S)Ljava/nio/ByteBuffer;

    .line 24
    .line 25
    .line 26
    add-int/lit8 p1, p1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    new-instance v1, Lbyn;

    .line 30
    .line 31
    const-wide/16 v4, -0x1

    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->array()[B

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    const/4 v2, 0x3

    .line 38
    invoke-direct/range {v1 .. v6}, Lbyn;-><init>(IIJ[B)V

    .line 39
    .line 40
    .line 41
    return-object v1
.end method


# virtual methods
.method public final a(Ljava/nio/ByteOrder;)D
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_9

    .line 6
    .line 7
    instance-of p1, p0, Ljava/lang/String;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    check-cast p0, Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 14
    .line 15
    .line 16
    move-result-wide p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    instance-of p1, p0, [J

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    const-string v1, "There are more than one component"

    .line 22
    .line 23
    const/4 v2, 0x1

    .line 24
    if-eqz p1, :cond_2

    .line 25
    .line 26
    check-cast p0, [J

    .line 27
    .line 28
    array-length p1, p0

    .line 29
    if-ne p1, v2, :cond_1

    .line 30
    .line 31
    aget-wide v0, p0, v0

    .line 32
    .line 33
    long-to-double p0, v0

    .line 34
    goto :goto_0

    .line 35
    :cond_1
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 36
    .line 37
    invoke-direct {p0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_2
    instance-of p1, p0, [I

    .line 42
    .line 43
    if-eqz p1, :cond_4

    .line 44
    .line 45
    check-cast p0, [I

    .line 46
    .line 47
    array-length p1, p0

    .line 48
    if-ne p1, v2, :cond_3

    .line 49
    .line 50
    aget p0, p0, v0

    .line 51
    .line 52
    int-to-double p0, p0

    .line 53
    goto :goto_0

    .line 54
    :cond_3
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 55
    .line 56
    invoke-direct {p0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0

    .line 60
    :cond_4
    instance-of p1, p0, [D

    .line 61
    .line 62
    if-eqz p1, :cond_6

    .line 63
    .line 64
    check-cast p0, [D

    .line 65
    .line 66
    array-length p1, p0

    .line 67
    if-ne p1, v2, :cond_5

    .line 68
    .line 69
    aget-wide v0, p0, v0

    .line 70
    .line 71
    move-wide p0, v0

    .line 72
    goto :goto_0

    .line 73
    :cond_5
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 74
    .line 75
    invoke-direct {p0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw p0

    .line 79
    :cond_6
    instance-of p1, p0, [Lbyo;

    .line 80
    .line 81
    if-eqz p1, :cond_8

    .line 82
    .line 83
    check-cast p0, [Lbyo;

    .line 84
    .line 85
    array-length p1, p0

    .line 86
    if-ne p1, v2, :cond_7

    .line 87
    .line 88
    aget-object p0, p0, v0

    .line 89
    .line 90
    iget-wide v0, p0, Lbyo;->a:J

    .line 91
    .line 92
    long-to-double v0, v0

    .line 93
    iget-wide p0, p0, Lbyo;->b:J

    .line 94
    .line 95
    long-to-double p0, p0

    .line 96
    div-double p0, v0, p0

    .line 97
    .line 98
    :goto_0
    return-wide p0

    .line 99
    :cond_7
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 100
    .line 101
    invoke-direct {p0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    throw p0

    .line 105
    :cond_8
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 106
    .line 107
    const-string p1, "Couldn\'t find a double value"

    .line 108
    .line 109
    invoke-direct {p0, p1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0

    .line 113
    :cond_9
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 114
    .line 115
    const-string p1, "NULL can\'t be converted to a double value"

    .line 116
    .line 117
    invoke-direct {p0, p1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    throw p0
.end method

.method public final b(Ljava/nio/ByteOrder;)I
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_5

    .line 6
    .line 7
    instance-of p1, p0, Ljava/lang/String;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    check-cast p0, Ljava/lang/String;

    .line 12
    .line 13
    invoke-static {p0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    instance-of p1, p0, [J

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    const-string v1, "There are more than one component"

    .line 22
    .line 23
    const/4 v2, 0x1

    .line 24
    if-eqz p1, :cond_2

    .line 25
    .line 26
    check-cast p0, [J

    .line 27
    .line 28
    array-length p1, p0

    .line 29
    if-ne p1, v2, :cond_1

    .line 30
    .line 31
    aget-wide v0, p0, v0

    .line 32
    .line 33
    long-to-int p0, v0

    .line 34
    goto :goto_0

    .line 35
    :cond_1
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 36
    .line 37
    invoke-direct {p0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_2
    instance-of p1, p0, [I

    .line 42
    .line 43
    if-eqz p1, :cond_4

    .line 44
    .line 45
    check-cast p0, [I

    .line 46
    .line 47
    array-length p1, p0

    .line 48
    if-ne p1, v2, :cond_3

    .line 49
    .line 50
    aget p0, p0, v0

    .line 51
    .line 52
    :goto_0
    return p0

    .line 53
    :cond_3
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 54
    .line 55
    invoke-direct {p0, v1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    throw p0

    .line 59
    :cond_4
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 60
    .line 61
    const-string p1, "Couldn\'t find a integer value"

    .line 62
    .line 63
    invoke-direct {p0, p1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :cond_5
    new-instance p0, Ljava/lang/NumberFormatException;

    .line 68
    .line 69
    const-string p1, "NULL can\'t be converted to a integer value"

    .line 70
    .line 71
    invoke-direct {p0, p1}, Ljava/lang/NumberFormatException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p0
.end method

.method final k(Ljava/nio/ByteOrder;)Ljava/lang/Object;
    .locals 10

    .line 1
    const-string v0, "IOException occurred while closing InputStream"

    .line 2
    .line 3
    const-string v1, "ExifInterface"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    :try_start_0
    new-instance v3, Lbym;

    .line 7
    .line 8
    iget-object v4, p0, Lbyn;->d:[B

    .line 9
    .line 10
    invoke-direct {v3, v4}, Lbym;-><init>([B)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_3
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    .line 13
    :try_start_1
    iput-object p1, v3, Lbym;->c:Ljava/nio/ByteOrder;

    .line 14
    .line 15
    iget p1, p0, Lbyn;->a:I

    .line 16
    .line 17
    const/4 v4, 0x0

    .line 18
    packed-switch p1, :pswitch_data_0

    .line 19
    .line 20
    .line 21
    goto/16 :goto_e

    .line 22
    .line 23
    :pswitch_0
    iget p0, p0, Lbyn;->b:I

    .line 24
    .line 25
    new-array p1, p0, [D

    .line 26
    .line 27
    :goto_0
    if-ge v4, p0, :cond_5

    .line 28
    .line 29
    invoke-virtual {v3}, Lbym;->readDouble()D

    .line 30
    .line 31
    .line 32
    move-result-wide v5

    .line 33
    aput-wide v5, p1, v4

    .line 34
    .line 35
    add-int/lit8 v4, v4, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_1
    iget p0, p0, Lbyn;->b:I

    .line 39
    .line 40
    new-array p1, p0, [D

    .line 41
    .line 42
    :goto_1
    if-ge v4, p0, :cond_5

    .line 43
    .line 44
    invoke-virtual {v3}, Lbym;->readFloat()F

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    float-to-double v5, v5

    .line 49
    aput-wide v5, p1, v4

    .line 50
    .line 51
    add-int/lit8 v4, v4, 0x1

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :pswitch_2
    iget p0, p0, Lbyn;->b:I

    .line 55
    .line 56
    new-array p1, p0, [Lbyo;

    .line 57
    .line 58
    :goto_2
    if-ge v4, p0, :cond_5

    .line 59
    .line 60
    invoke-virtual {v3}, Lbym;->readInt()I

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    int-to-long v5, v5

    .line 65
    invoke-virtual {v3}, Lbym;->readInt()I

    .line 66
    .line 67
    .line 68
    move-result v7

    .line 69
    int-to-long v7, v7

    .line 70
    new-instance v9, Lbyo;

    .line 71
    .line 72
    invoke-direct {v9, v5, v6, v7, v8}, Lbyo;-><init>(JJ)V

    .line 73
    .line 74
    .line 75
    aput-object v9, p1, v4

    .line 76
    .line 77
    add-int/lit8 v4, v4, 0x1

    .line 78
    .line 79
    goto :goto_2

    .line 80
    :pswitch_3
    iget p0, p0, Lbyn;->b:I

    .line 81
    .line 82
    new-array p1, p0, [I

    .line 83
    .line 84
    :goto_3
    if-ge v4, p0, :cond_5

    .line 85
    .line 86
    invoke-virtual {v3}, Lbym;->readInt()I

    .line 87
    .line 88
    .line 89
    move-result v5

    .line 90
    aput v5, p1, v4

    .line 91
    .line 92
    add-int/lit8 v4, v4, 0x1

    .line 93
    .line 94
    goto :goto_3

    .line 95
    :pswitch_4
    iget p0, p0, Lbyn;->b:I

    .line 96
    .line 97
    new-array p1, p0, [I

    .line 98
    .line 99
    :goto_4
    if-ge v4, p0, :cond_5

    .line 100
    .line 101
    invoke-virtual {v3}, Lbym;->readShort()S

    .line 102
    .line 103
    .line 104
    move-result v5

    .line 105
    aput v5, p1, v4

    .line 106
    .line 107
    add-int/lit8 v4, v4, 0x1

    .line 108
    .line 109
    goto :goto_4

    .line 110
    :pswitch_5
    iget p0, p0, Lbyn;->b:I

    .line 111
    .line 112
    new-array p1, p0, [Lbyo;

    .line 113
    .line 114
    :goto_5
    if-ge v4, p0, :cond_5

    .line 115
    .line 116
    invoke-virtual {v3}, Lbym;->a()J

    .line 117
    .line 118
    .line 119
    move-result-wide v5

    .line 120
    invoke-virtual {v3}, Lbym;->a()J

    .line 121
    .line 122
    .line 123
    move-result-wide v7

    .line 124
    new-instance v9, Lbyo;

    .line 125
    .line 126
    invoke-direct {v9, v5, v6, v7, v8}, Lbyo;-><init>(JJ)V

    .line 127
    .line 128
    .line 129
    aput-object v9, p1, v4

    .line 130
    .line 131
    add-int/lit8 v4, v4, 0x1

    .line 132
    .line 133
    goto :goto_5

    .line 134
    :pswitch_6
    iget p0, p0, Lbyn;->b:I

    .line 135
    .line 136
    new-array p1, p0, [J

    .line 137
    .line 138
    :goto_6
    if-ge v4, p0, :cond_5

    .line 139
    .line 140
    invoke-virtual {v3}, Lbym;->a()J

    .line 141
    .line 142
    .line 143
    move-result-wide v5

    .line 144
    aput-wide v5, p1, v4

    .line 145
    .line 146
    add-int/lit8 v4, v4, 0x1

    .line 147
    .line 148
    goto :goto_6

    .line 149
    :pswitch_7
    iget p0, p0, Lbyn;->b:I

    .line 150
    .line 151
    new-array p1, p0, [I

    .line 152
    .line 153
    :goto_7
    if-ge v4, p0, :cond_5

    .line 154
    .line 155
    invoke-virtual {v3}, Lbym;->readUnsignedShort()I

    .line 156
    .line 157
    .line 158
    move-result v5

    .line 159
    aput v5, p1, v4

    .line 160
    .line 161
    add-int/lit8 v4, v4, 0x1

    .line 162
    .line 163
    goto :goto_7

    .line 164
    :pswitch_8
    iget p1, p0, Lbyn;->b:I

    .line 165
    .line 166
    sget-object v5, Lbyp;->h:[B

    .line 167
    .line 168
    array-length v6, v5

    .line 169
    const/16 v6, 0x8

    .line 170
    .line 171
    if-lt p1, v6, :cond_1

    .line 172
    .line 173
    move v7, v4

    .line 174
    :goto_8
    array-length v8, v5

    .line 175
    if-ge v7, v6, :cond_0

    .line 176
    .line 177
    iget-object v8, p0, Lbyn;->d:[B

    .line 178
    .line 179
    aget-byte v8, v8, v7

    .line 180
    .line 181
    aget-byte v9, v5, v7

    .line 182
    .line 183
    if-ne v8, v9, :cond_1

    .line 184
    .line 185
    add-int/lit8 v7, v7, 0x1

    .line 186
    .line 187
    goto :goto_8

    .line 188
    :cond_0
    move v4, v6

    .line 189
    :cond_1
    new-instance v5, Ljava/lang/StringBuilder;

    .line 190
    .line 191
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 192
    .line 193
    .line 194
    :goto_9
    if-ge v4, p1, :cond_3

    .line 195
    .line 196
    iget-object v6, p0, Lbyn;->d:[B

    .line 197
    .line 198
    aget-byte v6, v6, v4

    .line 199
    .line 200
    if-eqz v6, :cond_3

    .line 201
    .line 202
    const/16 v7, 0x20

    .line 203
    .line 204
    if-lt v6, v7, :cond_2

    .line 205
    .line 206
    int-to-char v6, v6

    .line 207
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 208
    .line 209
    .line 210
    goto :goto_a

    .line 211
    :cond_2
    const/16 v6, 0x3f

    .line 212
    .line 213
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    :goto_a
    add-int/lit8 v4, v4, 0x1

    .line 217
    .line 218
    goto :goto_9

    .line 219
    :cond_3
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    goto :goto_e

    .line 224
    :pswitch_9
    iget-object p1, p0, Lbyn;->d:[B

    .line 225
    .line 226
    array-length v5, p1

    .line 227
    const/4 v6, 0x1

    .line 228
    if-ne v5, v6, :cond_4

    .line 229
    .line 230
    aget-byte p1, p1, v4

    .line 231
    .line 232
    if-ltz p1, :cond_4

    .line 233
    .line 234
    if-gt p1, v6, :cond_4

    .line 235
    .line 236
    new-instance p0, Ljava/lang/String;

    .line 237
    .line 238
    add-int/lit8 p1, p1, 0x30

    .line 239
    .line 240
    int-to-char p1, p1

    .line 241
    new-array v5, v6, [C

    .line 242
    .line 243
    aput-char p1, v5, v4

    .line 244
    .line 245
    invoke-direct {p0, v5}, Ljava/lang/String;-><init>([C)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_2
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 246
    .line 247
    .line 248
    :try_start_2
    invoke-virtual {v3}, Lbym;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 249
    .line 250
    .line 251
    goto :goto_b

    .line 252
    :catch_0
    move-exception p1

    .line 253
    invoke-static {v1, v0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 254
    .line 255
    .line 256
    :goto_b
    move-object v2, p0

    .line 257
    goto :goto_f

    .line 258
    :cond_4
    :try_start_3
    new-instance p1, Ljava/lang/String;

    .line 259
    .line 260
    iget-object p0, p0, Lbyn;->d:[B

    .line 261
    .line 262
    sget-object v4, Lbyp;->i:Ljava/nio/charset/Charset;

    .line 263
    .line 264
    invoke-direct {p1, p0, v4}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 265
    .line 266
    .line 267
    :cond_5
    :try_start_4
    invoke-virtual {v3}, Lbym;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1

    .line 268
    .line 269
    .line 270
    goto :goto_c

    .line 271
    :catch_1
    move-exception p0

    .line 272
    invoke-static {v1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 273
    .line 274
    .line 275
    :goto_c
    move-object v2, p1

    .line 276
    goto :goto_f

    .line 277
    :catch_2
    move-exception p0

    .line 278
    goto :goto_d

    .line 279
    :catchall_0
    move-exception p0

    .line 280
    goto :goto_10

    .line 281
    :catch_3
    move-exception p0

    .line 282
    move-object v3, v2

    .line 283
    :goto_d
    :try_start_5
    const-string p1, "IOException occurred during reading a value"

    .line 284
    .line 285
    invoke-static {v1, p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 286
    .line 287
    .line 288
    if-eqz v3, :cond_6

    .line 289
    .line 290
    :goto_e
    :try_start_6
    invoke-virtual {v3}, Lbym;->close()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_4

    .line 291
    .line 292
    .line 293
    goto :goto_f

    .line 294
    :catch_4
    move-exception p0

    .line 295
    invoke-static {v1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 296
    .line 297
    .line 298
    :cond_6
    :goto_f
    return-object v2

    .line 299
    :catchall_1
    move-exception p0

    .line 300
    move-object v2, v3

    .line 301
    :goto_10
    if-eqz v2, :cond_7

    .line 302
    .line 303
    :try_start_7
    invoke-virtual {v2}, Lbym;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_5

    .line 304
    .line 305
    .line 306
    goto :goto_11

    .line 307
    :catch_5
    move-exception p1

    .line 308
    invoke-static {v1, v0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 309
    .line 310
    .line 311
    :cond_7
    :goto_11
    throw p0

    .line 312
    nop

    .line 313
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_9
        :pswitch_8
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final l(Ljava/nio/ByteOrder;)Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0, p1}, Lbyn;->k(Ljava/nio/ByteOrder;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_9

    .line 6
    .line 7
    instance-of p1, p0, Ljava/lang/String;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    check-cast p0, Ljava/lang/String;

    .line 12
    .line 13
    goto :goto_4

    .line 14
    :cond_0
    new-instance p1, Ljava/lang/StringBuilder;

    .line 15
    .line 16
    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    .line 17
    .line 18
    .line 19
    instance-of v0, p0, [J

    .line 20
    .line 21
    const/16 v1, 0x2c

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    check-cast p0, [J

    .line 27
    .line 28
    :goto_0
    array-length v0, p0

    .line 29
    if-ge v2, v0, :cond_8

    .line 30
    .line 31
    aget-wide v3, p0, v2

    .line 32
    .line 33
    invoke-virtual {p1, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    add-int/lit8 v2, v2, 0x1

    .line 37
    .line 38
    if-eq v2, v0, :cond_1

    .line 39
    .line 40
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    :cond_1
    goto :goto_0

    .line 44
    :cond_2
    instance-of v0, p0, [I

    .line 45
    .line 46
    if-eqz v0, :cond_4

    .line 47
    .line 48
    check-cast p0, [I

    .line 49
    .line 50
    :goto_1
    array-length v0, p0

    .line 51
    if-ge v2, v0, :cond_8

    .line 52
    .line 53
    aget v3, p0, v2

    .line 54
    .line 55
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    add-int/lit8 v2, v2, 0x1

    .line 59
    .line 60
    if-eq v2, v0, :cond_3

    .line 61
    .line 62
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    :cond_3
    goto :goto_1

    .line 66
    :cond_4
    instance-of v0, p0, [D

    .line 67
    .line 68
    if-eqz v0, :cond_6

    .line 69
    .line 70
    check-cast p0, [D

    .line 71
    .line 72
    :goto_2
    array-length v0, p0

    .line 73
    if-ge v2, v0, :cond_8

    .line 74
    .line 75
    aget-wide v3, p0, v2

    .line 76
    .line 77
    invoke-virtual {p1, v3, v4}, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    add-int/lit8 v2, v2, 0x1

    .line 81
    .line 82
    if-eq v2, v0, :cond_5

    .line 83
    .line 84
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    :cond_5
    goto :goto_2

    .line 88
    :cond_6
    instance-of v0, p0, [Lbyo;

    .line 89
    .line 90
    if-eqz v0, :cond_9

    .line 91
    .line 92
    check-cast p0, [Lbyo;

    .line 93
    .line 94
    :goto_3
    array-length v0, p0

    .line 95
    if-ge v2, v0, :cond_8

    .line 96
    .line 97
    aget-object v3, p0, v2

    .line 98
    .line 99
    iget-wide v3, v3, Lbyo;->a:J

    .line 100
    .line 101
    invoke-virtual {p1, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    const/16 v3, 0x2f

    .line 105
    .line 106
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    aget-object v3, p0, v2

    .line 110
    .line 111
    iget-wide v3, v3, Lbyo;->b:J

    .line 112
    .line 113
    invoke-virtual {p1, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    add-int/lit8 v2, v2, 0x1

    .line 117
    .line 118
    if-eq v2, v0, :cond_7

    .line 119
    .line 120
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    :cond_7
    goto :goto_3

    .line 124
    :cond_8
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    goto :goto_4

    .line 129
    :cond_9
    const/4 p0, 0x0

    .line 130
    :goto_4
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "("

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lbyp;->f:[Ljava/lang/String;

    .line 9
    .line 10
    iget v2, p0, Lbyn;->a:I

    .line 11
    .line 12
    aget-object v1, v1, v2

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const-string v1, ", data length:"

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lbyn;->d:[B

    .line 23
    .line 24
    array-length p0, p0

    .line 25
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    const/16 p0, 0x29

    .line 29
    .line 30
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method
