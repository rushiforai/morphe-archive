.class public final Labqk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:Ljava/lang/Object;

.field private c:I

.field private d:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object p0, Lbov;->a:Lbov;

    .line 5
    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    new-instance p0, Lbov;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object p0, Lbov;->a:Lbov;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method static synthetic o(Labrf;Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-virtual {p0}, Labrf;->n()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Labre;->d()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance v1, Ljava/lang/StringBuilder;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    invoke-static {v0}, La;->aV(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    const-string p1, " at path "

    .line 25
    .line 26
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method


# virtual methods
.method public final a()Labrn;
    .locals 1

    .line 1
    iget-object p0, p0, Labqk;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    check-cast p0, Labrn;

    .line 7
    .line 8
    iget-object v0, p0, Labrn;->a:Labrn;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    return-object p0

    .line 13
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 14
    .line 15
    const-string v0, "Check failed."

    .line 16
    .line 17
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    throw p0
.end method

.method public final b(Labrn;)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p1, Labrn;->c:Labrn;

    .line 3
    .line 4
    iput-object v0, p1, Labrn;->b:Labrn;

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    iput v0, p1, Labrn;->h:I

    .line 8
    .line 9
    iget v1, p0, Labqk;->c:I

    .line 10
    .line 11
    if-lez v1, :cond_0

    .line 12
    .line 13
    iget v2, p0, Labqk;->d:I

    .line 14
    .line 15
    and-int/lit8 v3, v2, 0x1

    .line 16
    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    add-int/2addr v2, v0

    .line 20
    iput v2, p0, Labqk;->d:I

    .line 21
    .line 22
    add-int/lit8 v1, v1, -0x1

    .line 23
    .line 24
    iput v1, p0, Labqk;->c:I

    .line 25
    .line 26
    iget v2, p0, Labqk;->a:I

    .line 27
    .line 28
    add-int/2addr v2, v0

    .line 29
    iput v2, p0, Labqk;->a:I

    .line 30
    .line 31
    :cond_0
    iget-object v2, p0, Labqk;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v2, Labrn;

    .line 34
    .line 35
    iput-object v2, p1, Labrn;->a:Labrn;

    .line 36
    .line 37
    iput-object p1, p0, Labqk;->b:Ljava/lang/Object;

    .line 38
    .line 39
    iget p1, p0, Labqk;->d:I

    .line 40
    .line 41
    add-int/lit8 v2, p1, 0x1

    .line 42
    .line 43
    iput v2, p0, Labqk;->d:I

    .line 44
    .line 45
    const/4 v3, 0x2

    .line 46
    const/4 v4, 0x4

    .line 47
    if-lez v1, :cond_1

    .line 48
    .line 49
    and-int/2addr v2, v0

    .line 50
    if-nez v2, :cond_1

    .line 51
    .line 52
    add-int/2addr p1, v3

    .line 53
    iput p1, p0, Labqk;->d:I

    .line 54
    .line 55
    add-int/lit8 v1, v1, -0x1

    .line 56
    .line 57
    iput v1, p0, Labqk;->c:I

    .line 58
    .line 59
    iget p1, p0, Labqk;->a:I

    .line 60
    .line 61
    add-int/2addr p1, v0

    .line 62
    iput p1, p0, Labqk;->a:I

    .line 63
    .line 64
    :cond_1
    :goto_0
    iget p1, p0, Labqk;->d:I

    .line 65
    .line 66
    add-int/lit8 v1, v4, -0x1

    .line 67
    .line 68
    and-int/2addr p1, v1

    .line 69
    if-ne p1, v1, :cond_5

    .line 70
    .line 71
    iget p1, p0, Labqk;->a:I

    .line 72
    .line 73
    if-eqz p1, :cond_3

    .line 74
    .line 75
    const/4 v1, 0x0

    .line 76
    if-eq p1, v0, :cond_2

    .line 77
    .line 78
    if-ne p1, v3, :cond_4

    .line 79
    .line 80
    iput v1, p0, Labqk;->a:I

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_2
    iget-object p1, p0, Labqk;->b:Ljava/lang/Object;

    .line 84
    .line 85
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    check-cast p1, Labrn;

    .line 89
    .line 90
    iget-object v2, p1, Labrn;->a:Labrn;

    .line 91
    .line 92
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    iput-object v2, p0, Labqk;->b:Ljava/lang/Object;

    .line 96
    .line 97
    iput-object p1, v2, Labrn;->c:Labrn;

    .line 98
    .line 99
    iget v5, p1, Labrn;->h:I

    .line 100
    .line 101
    add-int/2addr v5, v0

    .line 102
    iput v5, v2, Labrn;->h:I

    .line 103
    .line 104
    iput-object v2, p1, Labrn;->a:Labrn;

    .line 105
    .line 106
    iput v1, p0, Labqk;->a:I

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_3
    iget-object p1, p0, Labqk;->b:Ljava/lang/Object;

    .line 110
    .line 111
    invoke-static {p1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    check-cast p1, Labrn;

    .line 115
    .line 116
    iget-object v1, p1, Labrn;->a:Labrn;

    .line 117
    .line 118
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    iget-object v2, v1, Labrn;->a:Labrn;

    .line 122
    .line 123
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    iget-object v5, v2, Labrn;->a:Labrn;

    .line 127
    .line 128
    iput-object v5, v1, Labrn;->a:Labrn;

    .line 129
    .line 130
    iput-object v1, p0, Labqk;->b:Ljava/lang/Object;

    .line 131
    .line 132
    iput-object v2, v1, Labrn;->b:Labrn;

    .line 133
    .line 134
    iput-object p1, v1, Labrn;->c:Labrn;

    .line 135
    .line 136
    iget v5, p1, Labrn;->h:I

    .line 137
    .line 138
    add-int/2addr v5, v0

    .line 139
    iput v5, v1, Labrn;->h:I

    .line 140
    .line 141
    iput-object v1, v2, Labrn;->a:Labrn;

    .line 142
    .line 143
    iput-object v1, p1, Labrn;->a:Labrn;

    .line 144
    .line 145
    :cond_4
    :goto_1
    shl-int/lit8 v4, v4, 0x1

    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_5
    return-void
.end method

.method public final c(I)V
    .locals 1

    .line 1
    invoke-static {p1}, Ljava/lang/Integer;->highestOneBit(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    shl-int/lit8 v0, v0, 0x1

    .line 6
    .line 7
    add-int/lit8 v0, v0, -0x1

    .line 8
    .line 9
    sub-int/2addr v0, p1

    .line 10
    iput v0, p0, Labqk;->c:I

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    iput p1, p0, Labqk;->d:I

    .line 14
    .line 15
    iput p1, p0, Labqk;->a:I

    .line 16
    .line 17
    const/4 p1, 0x0

    .line 18
    iput-object p1, p0, Labqk;->b:Ljava/lang/Object;

    .line 19
    .line 20
    return-void
.end method

.method public final d(I)I
    .locals 1

    .line 1
    iget v0, p0, Labqk;->c:I

    .line 2
    .line 3
    if-ge p1, v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Labqk;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iget p0, p0, Labqk;->d:I

    .line 8
    .line 9
    add-int/2addr p0, p1

    .line 10
    check-cast v0, Ljava/nio/ByteBuffer;

    .line 11
    .line 12
    invoke-virtual {v0, p0}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method protected final e(I)I
    .locals 1

    .line 1
    iget v0, p0, Labqk;->a:I

    .line 2
    .line 3
    add-int/2addr p1, v0

    .line 4
    iget-object p0, p0, Labqk;->b:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast p0, Ljava/nio/ByteBuffer;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    add-int/2addr p1, p0

    .line 13
    add-int/lit8 p1, p1, 0x4

    .line 14
    .line 15
    return p1
.end method

.method protected final f(I)I
    .locals 1

    .line 1
    iget v0, p0, Labqk;->a:I

    .line 2
    .line 3
    add-int/2addr p1, v0

    .line 4
    iget-object v0, p0, Labqk;->b:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast v0, Ljava/nio/ByteBuffer;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    add-int/2addr p1, v0

    .line 13
    iget-object p0, p0, Labqk;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Ljava/nio/ByteBuffer;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    return p0
.end method

.method public final g(ILjava/nio/ByteBuffer;)V
    .locals 1

    .line 1
    iput-object p2, p0, Labqk;->b:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    iput p1, p0, Labqk;->a:I

    .line 6
    .line 7
    move-object v0, p2

    .line 8
    check-cast v0, Ljava/nio/ByteBuffer;

    .line 9
    .line 10
    invoke-virtual {p2, p1}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    sub-int/2addr p1, p2

    .line 15
    iput p1, p0, Labqk;->d:I

    .line 16
    .line 17
    iget-object p2, p0, Labqk;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p2, Ljava/nio/ByteBuffer;

    .line 20
    .line 21
    invoke-virtual {p2, p1}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 p1, 0x0

    .line 27
    iput p1, p0, Labqk;->a:I

    .line 28
    .line 29
    iput p1, p0, Labqk;->d:I

    .line 30
    .line 31
    :goto_0
    iput p1, p0, Labqk;->c:I

    .line 32
    .line 33
    return-void
.end method

.method public final h(I)I
    .locals 2

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Labqk;->d(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Labqk;->b:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Labqk;->e(I)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    shl-int/lit8 p1, p1, 0x2

    .line 16
    .line 17
    add-int/2addr p0, p1

    .line 18
    check-cast v1, Ljava/nio/ByteBuffer;

    .line 19
    .line 20
    invoke-virtual {v1, p0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final i()I
    .locals 1

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Labqk;->d(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Labqk;->f(I)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method

.method public final j()I
    .locals 2

    .line 1
    const/4 v0, 0x4

    .line 2
    invoke-virtual {p0, v0}, Labqk;->d(I)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Labqk;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iget p0, p0, Labqk;->a:I

    .line 11
    .line 12
    add-int/2addr v0, p0

    .line 13
    check-cast v1, Ljava/nio/ByteBuffer;

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final k()S
    .locals 2

    .line 1
    const/16 v0, 0xa

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Labqk;->d(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Labqk;->b:Ljava/lang/Object;

    .line 10
    .line 11
    iget p0, p0, Labqk;->a:I

    .line 12
    .line 13
    add-int/2addr v0, p0

    .line 14
    check-cast v1, Ljava/nio/ByteBuffer;

    .line 15
    .line 16
    invoke-virtual {v1, v0}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final l()Z
    .locals 2

    .line 1
    const/4 v0, 0x6

    .line 2
    invoke-virtual {p0, v0}, Labqk;->d(I)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Labqk;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iget p0, p0, Labqk;->a:I

    .line 11
    .line 12
    add-int/2addr v0, p0

    .line 13
    check-cast v1, Ljava/nio/ByteBuffer;

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Ljava/nio/ByteBuffer;->get(I)B

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method

.method public final m()I
    .locals 1

    .line 1
    const/4 v0, 0x6

    .line 2
    invoke-virtual {p0, v0}, Labqk;->d(I)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Labqk;->f(I)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final n(Labqk;I)V
    .locals 1

    .line 1
    const/4 v0, 0x6

    .line 2
    invoke-virtual {p0, v0}, Labqk;->d(I)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Labqk;->e(I)I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    shl-int/lit8 p2, p2, 0x2

    .line 13
    .line 14
    add-int/2addr v0, p2

    .line 15
    iget-object p2, p0, Labqk;->b:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p2, Ljava/nio/ByteBuffer;

    .line 18
    .line 19
    invoke-virtual {p2, v0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 20
    .line 21
    .line 22
    move-result p2

    .line 23
    add-int/2addr v0, p2

    .line 24
    iget-object p0, p0, Labqk;->b:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Ljava/nio/ByteBuffer;

    .line 27
    .line 28
    invoke-virtual {p1, v0, p0}, Labqk;->g(ILjava/nio/ByteBuffer;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method
