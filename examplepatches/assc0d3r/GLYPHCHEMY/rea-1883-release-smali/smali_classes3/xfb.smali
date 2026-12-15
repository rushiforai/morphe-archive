.class public final Lxfb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:Ljava/util/Comparator;

.field public final c:[Ljava/lang/Object;

.field public d:I

.field public e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/util/Comparator;I)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, "comparator"

    .line 5
    .line 6
    invoke-static {p1, v0}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lxfb;->b:Ljava/util/Comparator;

    .line 10
    .line 11
    iput p2, p0, Lxfb;->a:I

    .line 12
    .line 13
    not-int p1, p2

    .line 14
    ushr-int/lit8 p1, p1, 0x1f

    .line 15
    .line 16
    const-string v0, "k (%s) must be >= 0"

    .line 17
    .line 18
    invoke-static {p1, v0, p2}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 19
    .line 20
    .line 21
    const p1, 0x3fffffff    # 1.9999999f

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    const/4 v1, 0x0

    .line 26
    if-gt p2, p1, :cond_0

    .line 27
    .line 28
    move p1, v0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move p1, v1

    .line 31
    :goto_0
    const-string v2, "k (%s) must be <= Integer.MAX_VALUE / 2"

    .line 32
    .line 33
    invoke-static {p1, v2, p2}, Lwcs;->bk(ZLjava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    int-to-long p1, p2

    .line 37
    shl-long/2addr p1, v0

    .line 38
    long-to-int v0, p1

    .line 39
    int-to-long v2, v0

    .line 40
    cmp-long p1, p1, v2

    .line 41
    .line 42
    if-nez p1, :cond_1

    .line 43
    .line 44
    new-array p1, v0, [Ljava/lang/Object;

    .line 45
    .line 46
    iput-object p1, p0, Lxfb;->c:[Ljava/lang/Object;

    .line 47
    .line 48
    iput v1, p0, Lxfb;->d:I

    .line 49
    .line 50
    const/4 p1, 0x0

    .line 51
    iput-object p1, p0, Lxfb;->e:Ljava/lang/Object;

    .line 52
    .line 53
    return-void

    .line 54
    :cond_1
    new-instance p0, Ljava/lang/ArithmeticException;

    .line 55
    .line 56
    invoke-direct {p0}, Ljava/lang/ArithmeticException;-><init>()V

    .line 57
    .line 58
    .line 59
    throw p0
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)V
    .locals 13

    .line 1
    iget v0, p0, Lxfb;->a:I

    .line 2
    .line 3
    if-eqz v0, :cond_8

    .line 4
    .line 5
    iget v1, p0, Lxfb;->d:I

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lxfb;->c:[Ljava/lang/Object;

    .line 12
    .line 13
    aput-object p1, v0, v2

    .line 14
    .line 15
    iput-object p1, p0, Lxfb;->e:Ljava/lang/Object;

    .line 16
    .line 17
    iput v3, p0, Lxfb;->d:I

    .line 18
    .line 19
    return-void

    .line 20
    :cond_0
    if-ge v1, v0, :cond_1

    .line 21
    .line 22
    iget-object v0, p0, Lxfb;->c:[Ljava/lang/Object;

    .line 23
    .line 24
    add-int/lit8 v2, v1, 0x1

    .line 25
    .line 26
    iput v2, p0, Lxfb;->d:I

    .line 27
    .line 28
    aput-object p1, v0, v1

    .line 29
    .line 30
    iget-object v0, p0, Lxfb;->b:Ljava/util/Comparator;

    .line 31
    .line 32
    iget-object v1, p0, Lxfb;->e:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-interface {v0, p1, v1}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-lez v0, :cond_8

    .line 39
    .line 40
    iput-object p1, p0, Lxfb;->e:Ljava/lang/Object;

    .line 41
    .line 42
    return-void

    .line 43
    :cond_1
    iget-object v1, p0, Lxfb;->b:Ljava/util/Comparator;

    .line 44
    .line 45
    iget-object v4, p0, Lxfb;->e:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {v1, p1, v4}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    if-gez v4, :cond_8

    .line 52
    .line 53
    iget-object v4, p0, Lxfb;->c:[Ljava/lang/Object;

    .line 54
    .line 55
    iget v5, p0, Lxfb;->d:I

    .line 56
    .line 57
    add-int/lit8 v6, v5, 0x1

    .line 58
    .line 59
    iput v6, p0, Lxfb;->d:I

    .line 60
    .line 61
    aput-object p1, v4, v5

    .line 62
    .line 63
    shl-int/lit8 p1, v0, 0x1

    .line 64
    .line 65
    if-ne v6, p1, :cond_8

    .line 66
    .line 67
    add-int/lit8 p1, p1, -0x1

    .line 68
    .line 69
    sget-object v5, Ljava/math/RoundingMode;->CEILING:Ljava/math/RoundingMode;

    .line 70
    .line 71
    invoke-static {p1, v5}, Lxku;->C(ILjava/math/RoundingMode;)I

    .line 72
    .line 73
    .line 74
    move-result v5

    .line 75
    mul-int/lit8 v5, v5, 0x3

    .line 76
    .line 77
    move v6, v2

    .line 78
    move v7, v6

    .line 79
    :goto_0
    if-ge v2, p1, :cond_6

    .line 80
    .line 81
    add-int v8, v2, p1

    .line 82
    .line 83
    add-int/2addr v8, v3

    .line 84
    ushr-int/2addr v8, v3

    .line 85
    aget-object v9, v4, v8

    .line 86
    .line 87
    aget-object v10, v4, p1

    .line 88
    .line 89
    aput-object v10, v4, v8

    .line 90
    .line 91
    move v8, v2

    .line 92
    move v10, v8

    .line 93
    :goto_1
    if-ge v8, p1, :cond_3

    .line 94
    .line 95
    aget-object v11, v4, v8

    .line 96
    .line 97
    invoke-interface {v1, v11, v9}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 98
    .line 99
    .line 100
    move-result v11

    .line 101
    if-gez v11, :cond_2

    .line 102
    .line 103
    aget-object v11, v4, v10

    .line 104
    .line 105
    aget-object v12, v4, v8

    .line 106
    .line 107
    aput-object v12, v4, v10

    .line 108
    .line 109
    aput-object v11, v4, v8

    .line 110
    .line 111
    add-int/lit8 v10, v10, 0x1

    .line 112
    .line 113
    :cond_2
    add-int/lit8 v8, v8, 0x1

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_3
    aget-object v8, v4, v10

    .line 117
    .line 118
    aput-object v8, v4, p1

    .line 119
    .line 120
    aput-object v9, v4, v10

    .line 121
    .line 122
    if-le v10, v0, :cond_4

    .line 123
    .line 124
    add-int/lit8 v10, v10, -0x1

    .line 125
    .line 126
    move p1, v10

    .line 127
    goto :goto_2

    .line 128
    :cond_4
    if-ge v10, v0, :cond_6

    .line 129
    .line 130
    add-int/lit8 v2, v2, 0x1

    .line 131
    .line 132
    invoke-static {v10, v2}, Ljava/lang/Math;->max(II)I

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    move v7, v10

    .line 137
    :goto_2
    add-int/2addr v6, v3

    .line 138
    if-lt v6, v5, :cond_5

    .line 139
    .line 140
    add-int/2addr p1, v3

    .line 141
    invoke-static {v4, v2, p1, v1}, Ljava/util/Arrays;->sort([Ljava/lang/Object;IILjava/util/Comparator;)V

    .line 142
    .line 143
    .line 144
    goto :goto_3

    .line 145
    :cond_5
    goto :goto_0

    .line 146
    :cond_6
    :goto_3
    iput v0, p0, Lxfb;->d:I

    .line 147
    .line 148
    aget-object p1, v4, v7

    .line 149
    .line 150
    iput-object p1, p0, Lxfb;->e:Ljava/lang/Object;

    .line 151
    .line 152
    add-int/2addr v7, v3

    .line 153
    :goto_4
    if-ge v7, v0, :cond_8

    .line 154
    .line 155
    aget-object p1, v4, v7

    .line 156
    .line 157
    iget-object v2, p0, Lxfb;->e:Ljava/lang/Object;

    .line 158
    .line 159
    invoke-interface {v1, p1, v2}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    if-lez p1, :cond_7

    .line 164
    .line 165
    aget-object p1, v4, v7

    .line 166
    .line 167
    iput-object p1, p0, Lxfb;->e:Ljava/lang/Object;

    .line 168
    .line 169
    :cond_7
    add-int/lit8 v7, v7, 0x1

    .line 170
    .line 171
    goto :goto_4

    .line 172
    :cond_8
    return-void
.end method
