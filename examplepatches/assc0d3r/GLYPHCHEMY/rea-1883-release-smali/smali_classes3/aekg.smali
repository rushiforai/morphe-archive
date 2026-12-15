.class public final Laekg;
.super Ljava/io/InputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;


# instance fields
.field private final a:Laeji;

.field private final b:I

.field private c:Ljava/io/InputStream;

.field private d:Laekb;

.field private final e:Z

.field private f:Z

.field private g:Ljava/io/IOException;

.field private final h:[B


# direct methods
.method public constructor <init>(Ljava/io/InputStream;)V
    .locals 6

    .line 1
    sget-object v5, Laeji;->a:Laeji;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Laekg;->f:Z

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Laekg;->g:Ljava/io/IOException;

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    new-array v1, v0, [B

    .line 14
    .line 15
    iput-object v1, p0, Laekg;->h:[B

    .line 16
    .line 17
    iput-object v5, p0, Laekg;->a:Laeji;

    .line 18
    .line 19
    iput-object p1, p0, Laekg;->c:Ljava/io/InputStream;

    .line 20
    .line 21
    const/4 v1, -0x1

    .line 22
    iput v1, p0, Laekg;->b:I

    .line 23
    .line 24
    iput-boolean v0, p0, Laekg;->e:Z

    .line 25
    .line 26
    new-instance v0, Laekb;

    .line 27
    .line 28
    const/16 v1, 0xc

    .line 29
    .line 30
    new-array v4, v1, [B

    .line 31
    .line 32
    new-instance v1, Ljava/io/DataInputStream;

    .line 33
    .line 34
    invoke-direct {v1, p1}, Ljava/io/DataInputStream;-><init>(Ljava/io/InputStream;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1, v4}, Ljava/io/DataInputStream;->readFully([B)V

    .line 38
    .line 39
    .line 40
    const/4 v2, -0x1

    .line 41
    const/4 v3, 0x1

    .line 42
    move-object v1, p1

    .line 43
    invoke-direct/range {v0 .. v5}, Laekb;-><init>(Ljava/io/InputStream;IZ[BLaeji;)V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Laekg;->d:Laekb;

    .line 47
    .line 48
    return-void
.end method


# virtual methods
.method public final available()I
    .locals 1

    .line 1
    iget-object v0, p0, Laekg;->c:Ljava/io/InputStream;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Laekg;->g:Ljava/io/IOException;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Laekg;->d:Laekb;

    .line 10
    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-virtual {p0}, Laekb;->available()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0

    .line 20
    :cond_1
    throw v0

    .line 21
    :cond_2
    new-instance p0, Laekf;

    .line 22
    .line 23
    const-string v0, "Stream closed"

    .line 24
    .line 25
    invoke-direct {p0, v0}, Laekf;-><init>(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method public final close()V
    .locals 3

    .line 1
    iget-object v0, p0, Laekg;->c:Ljava/io/InputStream;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Laekg;->d:Laekb;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-virtual {v0, v2}, Laekb;->a(Z)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Laekg;->d:Laekb;

    .line 15
    .line 16
    :cond_0
    :try_start_0
    iget-object v0, p0, Laekg;->c:Ljava/io/InputStream;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Laekg;->c:Ljava/io/InputStream;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :catchall_0
    move-exception v0

    .line 25
    iput-object v1, p0, Laekg;->c:Ljava/io/InputStream;

    .line 26
    .line 27
    throw v0

    .line 28
    :cond_1
    :goto_0
    return-void
.end method

.method public final read()I
    .locals 3

    .line 158
    iget-object v0, p0, Laekg;->h:[B

    const/4 v1, 0x1

    const/4 v2, 0x0

    invoke-virtual {p0, v0, v2, v1}, Laekg;->read([BII)I

    move-result p0

    const/4 v1, -0x1

    if-eq p0, v1, :cond_0

    aget-byte p0, v0, v2

    and-int/lit16 v1, p0, 0xff

    :cond_0
    return v1
.end method

.method public final read([BII)I
    .locals 10

    .line 1
    if-ltz p2, :cond_a

    .line 2
    .line 3
    if-ltz p3, :cond_a

    .line 4
    .line 5
    add-int v0, p2, p3

    .line 6
    .line 7
    if-ltz v0, :cond_a

    .line 8
    .line 9
    array-length v1, p1

    .line 10
    if-gt v0, v1, :cond_a

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    if-eqz p3, :cond_7

    .line 14
    .line 15
    iget-object v1, p0, Laekg;->c:Ljava/io/InputStream;

    .line 16
    .line 17
    if-eqz v1, :cond_9

    .line 18
    .line 19
    iget-object v1, p0, Laekg;->g:Ljava/io/IOException;

    .line 20
    .line 21
    if-nez v1, :cond_8

    .line 22
    .line 23
    iget-boolean v1, p0, Laekg;->f:Z

    .line 24
    .line 25
    const/4 v2, -0x1

    .line 26
    if-nez v1, :cond_6

    .line 27
    .line 28
    move v1, v0

    .line 29
    :goto_0
    if-lez p3, :cond_5

    .line 30
    .line 31
    :try_start_0
    iget-object v3, p0, Laekg;->d:Laekb;

    .line 32
    .line 33
    if-nez v3, :cond_2

    .line 34
    .line 35
    new-instance v3, Ljava/io/DataInputStream;

    .line 36
    .line 37
    iget-object v4, p0, Laekg;->c:Ljava/io/InputStream;

    .line 38
    .line 39
    invoke-direct {v3, v4}, Ljava/io/DataInputStream;-><init>(Ljava/io/InputStream;)V

    .line 40
    .line 41
    .line 42
    const/16 v4, 0xc

    .line 43
    .line 44
    new-array v8, v4, [B

    .line 45
    .line 46
    :goto_1
    const/4 v4, 0x1

    .line 47
    invoke-virtual {v3, v8, v0, v4}, Ljava/io/DataInputStream;->read([BII)I

    .line 48
    .line 49
    .line 50
    move-result v5

    .line 51
    if-ne v5, v2, :cond_0

    .line 52
    .line 53
    iput-boolean v4, p0, Laekg;->f:Z

    .line 54
    .line 55
    goto :goto_2

    .line 56
    :cond_0
    const/4 v5, 0x3

    .line 57
    invoke-virtual {v3, v8, v4, v5}, Ljava/io/DataInputStream;->readFully([BII)V

    .line 58
    .line 59
    .line 60
    aget-byte v6, v8, v0

    .line 61
    .line 62
    if-nez v6, :cond_1

    .line 63
    .line 64
    aget-byte v4, v8, v4

    .line 65
    .line 66
    if-nez v4, :cond_1

    .line 67
    .line 68
    const/4 v4, 0x2

    .line 69
    aget-byte v4, v8, v4

    .line 70
    .line 71
    if-nez v4, :cond_1

    .line 72
    .line 73
    aget-byte v4, v8, v5

    .line 74
    .line 75
    if-nez v4, :cond_1

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_1
    const/4 v4, 0x4

    .line 79
    const/16 v5, 0x8

    .line 80
    .line 81
    invoke-virtual {v3, v8, v4, v5}, Ljava/io/DataInputStream;->readFully([BII)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 82
    .line 83
    .line 84
    :try_start_1
    new-instance v4, Laekb;

    .line 85
    .line 86
    iget-object v5, p0, Laekg;->c:Ljava/io/InputStream;

    .line 87
    .line 88
    iget v6, p0, Laekg;->b:I

    .line 89
    .line 90
    iget-boolean v7, p0, Laekg;->e:Z

    .line 91
    .line 92
    iget-object v9, p0, Laekg;->a:Laeji;

    .line 93
    .line 94
    invoke-direct/range {v4 .. v9}, Laekb;-><init>(Ljava/io/InputStream;IZ[BLaeji;)V

    .line 95
    .line 96
    .line 97
    iput-object v4, p0, Laekg;->d:Laekb;
    :try_end_1
    .catch Laeke; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 98
    .line 99
    :goto_2
    :try_start_2
    iget-boolean v3, p0, Laekg;->f:Z

    .line 100
    .line 101
    if-eqz v3, :cond_2

    .line 102
    .line 103
    if-nez v1, :cond_5

    .line 104
    .line 105
    goto :goto_4

    .line 106
    :catch_0
    new-instance p1, Laejq;

    .line 107
    .line 108
    const-string p2, "Garbage after a valid XZ Stream"

    .line 109
    .line 110
    invoke-direct {p1, p2}, Laejq;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw p1

    .line 114
    :cond_2
    iget-object v3, p0, Laekg;->d:Laekb;

    .line 115
    .line 116
    invoke-virtual {v3, p1, p2, p3}, Laekb;->read([BII)I

    .line 117
    .line 118
    .line 119
    move-result v3

    .line 120
    if-lez v3, :cond_3

    .line 121
    .line 122
    add-int/2addr v1, v3

    .line 123
    add-int/2addr p2, v3

    .line 124
    sub-int/2addr p3, v3

    .line 125
    goto :goto_3

    .line 126
    :cond_3
    if-ne v3, v2, :cond_4

    .line 127
    .line 128
    const/4 v3, 0x0

    .line 129
    iput-object v3, p0, Laekg;->d:Laekb;
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 130
    .line 131
    :cond_4
    :goto_3
    goto :goto_0

    .line 132
    :catch_1
    move-exception v0

    .line 133
    move-object p1, v0

    .line 134
    iput-object p1, p0, Laekg;->g:Ljava/io/IOException;

    .line 135
    .line 136
    if-nez v1, :cond_5

    .line 137
    .line 138
    throw p1

    .line 139
    :cond_5
    move v0, v1

    .line 140
    goto :goto_5

    .line 141
    :cond_6
    :goto_4
    move v0, v2

    .line 142
    :cond_7
    :goto_5
    return v0

    .line 143
    :cond_8
    throw v1

    .line 144
    :cond_9
    new-instance p0, Laekf;

    .line 145
    .line 146
    const-string p1, "Stream closed"

    .line 147
    .line 148
    invoke-direct {p0, p1}, Laekf;-><init>(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    throw p0

    .line 152
    :cond_a
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 153
    .line 154
    invoke-direct {p0}, Ljava/lang/IndexOutOfBoundsException;-><init>()V

    .line 155
    .line 156
    .line 157
    throw p0
.end method

.method public final synthetic transferTo(Ljava/io/OutputStream;)J
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/io/DesugarInputStream;->transferTo(Ljava/io/InputStream;Ljava/io/OutputStream;)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    return-wide p0
.end method
