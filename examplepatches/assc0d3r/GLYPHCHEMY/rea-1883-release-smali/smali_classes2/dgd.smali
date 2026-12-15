.class public final Ldgd;
.super Ldgf;
.source "PG"


# instance fields
.field private final e:Ldhp;


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Ldgf;-><init>(Ljava/util/List;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    move v1, v0

    .line 6
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-ge v0, v2, :cond_1

    .line 11
    .line 12
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Ldko;

    .line 17
    .line 18
    iget-object v2, v2, Ldko;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v2, Ldhp;

    .line 21
    .line 22
    if-eqz v2, :cond_0

    .line 23
    .line 24
    iget-object v2, v2, Ldhp;->b:[I

    .line 25
    .line 26
    array-length v2, v2

    .line 27
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    new-instance p1, Ldhp;

    .line 35
    .line 36
    new-array v0, v1, [F

    .line 37
    .line 38
    new-array v1, v1, [I

    .line 39
    .line 40
    invoke-direct {p1, v0, v1}, Ldhp;-><init>([F[I)V

    .line 41
    .line 42
    .line 43
    iput-object p1, p0, Ldgd;->e:Ldhp;

    .line 44
    .line 45
    return-void
.end method


# virtual methods
.method public final bridge synthetic f(Ldko;F)Ljava/lang/Object;
    .locals 9

    .line 1
    iget-object v0, p1, Ldko;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ldhp;

    .line 4
    .line 5
    iget-object p1, p1, Ldko;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p1, Ldhp;

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Ldhp;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    iget-object p0, p0, Ldgd;->e:Ldhp;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Ldhp;->b(Ldhp;)V

    .line 18
    .line 19
    .line 20
    goto :goto_2

    .line 21
    :cond_0
    const/4 v1, 0x0

    .line 22
    cmpg-float v1, p2, v1

    .line 23
    .line 24
    if-gtz v1, :cond_1

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Ldhp;->b(Ldhp;)V

    .line 27
    .line 28
    .line 29
    goto :goto_2

    .line 30
    :cond_1
    const/high16 v1, 0x3f800000    # 1.0f

    .line 31
    .line 32
    cmpl-float v1, p2, v1

    .line 33
    .line 34
    if-ltz v1, :cond_2

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Ldhp;->b(Ldhp;)V

    .line 37
    .line 38
    .line 39
    goto :goto_2

    .line 40
    :cond_2
    iget-object v1, v0, Ldhp;->b:[I

    .line 41
    .line 42
    array-length v2, v1

    .line 43
    iget-object v3, p1, Ldhp;->b:[I

    .line 44
    .line 45
    array-length v4, v3

    .line 46
    if-ne v2, v4, :cond_5

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    :goto_0
    if-ge v4, v2, :cond_3

    .line 50
    .line 51
    iget-object v5, p0, Ldhp;->a:[F

    .line 52
    .line 53
    iget-object v6, v0, Ldhp;->a:[F

    .line 54
    .line 55
    aget v6, v6, v4

    .line 56
    .line 57
    iget-object v7, p1, Ldhp;->a:[F

    .line 58
    .line 59
    aget v7, v7, v4

    .line 60
    .line 61
    sget v8, Ldki;->a:I

    .line 62
    .line 63
    sub-float/2addr v7, v6

    .line 64
    mul-float/2addr v7, p2

    .line 65
    add-float/2addr v6, v7

    .line 66
    aput v6, v5, v4

    .line 67
    .line 68
    iget-object v5, p0, Ldhp;->b:[I

    .line 69
    .line 70
    aget v6, v1, v4

    .line 71
    .line 72
    aget v7, v3, v4

    .line 73
    .line 74
    invoke-static {p2, v6, v7}, Lfhf;->am(FII)I

    .line 75
    .line 76
    .line 77
    move-result v6

    .line 78
    aput v6, v5, v4

    .line 79
    .line 80
    add-int/lit8 v4, v4, 0x1

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_3
    move p1, v2

    .line 84
    :goto_1
    iget-object p2, p0, Ldhp;->a:[F

    .line 85
    .line 86
    array-length v0, p2

    .line 87
    if-ge p1, v0, :cond_4

    .line 88
    .line 89
    add-int/lit8 v0, v2, -0x1

    .line 90
    .line 91
    aget v1, p2, v0

    .line 92
    .line 93
    aput v1, p2, p1

    .line 94
    .line 95
    iget-object p2, p0, Ldhp;->b:[I

    .line 96
    .line 97
    aget v0, p2, v0

    .line 98
    .line 99
    aput v0, p2, p1

    .line 100
    .line 101
    add-int/lit8 p1, p1, 0x1

    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_4
    :goto_2
    return-object p0

    .line 105
    :cond_5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 106
    .line 107
    new-instance p1, Ljava/lang/StringBuilder;

    .line 108
    .line 109
    const-string p2, "Cannot interpolate between gradients. Lengths vary ("

    .line 110
    .line 111
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    const-string p2, " vs "

    .line 118
    .line 119
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    invoke-virtual {p1, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    const/16 p2, 0x29

    .line 126
    .line 127
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    throw p0
.end method
