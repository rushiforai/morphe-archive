.class public final Laekz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laeky;


# static fields
.field private static final a:[Z

.field private static final b:[I


# instance fields
.field private c:I

.field private d:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    new-array v1, v0, [Z

    .line 4
    .line 5
    fill-array-data v1, :array_0

    .line 6
    .line 7
    .line 8
    sput-object v1, Laekz;->a:[Z

    .line 9
    .line 10
    new-array v0, v0, [I

    .line 11
    .line 12
    fill-array-data v0, :array_1

    .line 13
    .line 14
    .line 15
    sput-object v0, Laekz;->b:[I

    .line 16
    .line 17
    return-void

    .line 18
    nop

    .line 19
    :array_0
    .array-data 1
        0x1t
        0x1t
        0x1t
        0x0t
        0x1t
        0x0t
        0x0t
        0x0t
    .end array-data

    .line 20
    .line 21
    .line 22
    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    :array_1
    .array-data 4
        0x0
        0x1
        0x2
        0x2
        0x3
        0x3
        0x3
        0x3
    .end array-data
.end method

.method public constructor <init>(I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Laekz;->d:I

    .line 6
    .line 7
    add-int/lit8 p1, p1, 0x5

    .line 8
    .line 9
    iput p1, p0, Laekz;->c:I

    .line 10
    .line 11
    return-void
.end method

.method private static b(B)Z
    .locals 1

    .line 1
    const/16 v0, 0xff

    .line 2
    .line 3
    and-int/2addr p0, v0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x1

    .line 11
    :goto_0
    return p0
.end method


# virtual methods
.method public final a([BII)I
    .locals 8

    .line 1
    add-int/lit8 v0, p2, -0x1

    .line 2
    .line 3
    move v1, p2

    .line 4
    :goto_0
    add-int v2, p2, p3

    .line 5
    .line 6
    add-int/lit8 v2, v2, -0x5

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    if-gt v1, v2, :cond_6

    .line 10
    .line 11
    aget-byte v2, p1, v1

    .line 12
    .line 13
    and-int/lit16 v2, v2, 0xfe

    .line 14
    .line 15
    const/16 v4, 0xe8

    .line 16
    .line 17
    const/4 v5, 0x1

    .line 18
    if-ne v2, v4, :cond_5

    .line 19
    .line 20
    sub-int v0, v1, v0

    .line 21
    .line 22
    and-int/lit8 v2, v0, -0x4

    .line 23
    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    iput v3, p0, Laekz;->d:I

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_0
    iget v2, p0, Laekz;->d:I

    .line 30
    .line 31
    add-int/lit8 v0, v0, -0x1

    .line 32
    .line 33
    shl-int/2addr v2, v0

    .line 34
    and-int/lit8 v3, v2, 0x7

    .line 35
    .line 36
    iput v3, p0, Laekz;->d:I

    .line 37
    .line 38
    if-eqz v3, :cond_2

    .line 39
    .line 40
    sget-object v0, Laekz;->a:[Z

    .line 41
    .line 42
    aget-boolean v0, v0, v3

    .line 43
    .line 44
    if-eqz v0, :cond_1

    .line 45
    .line 46
    add-int/lit8 v0, v1, 0x4

    .line 47
    .line 48
    sget-object v2, Laekz;->b:[I

    .line 49
    .line 50
    aget v2, v2, v3

    .line 51
    .line 52
    sub-int/2addr v0, v2

    .line 53
    aget-byte v0, p1, v0

    .line 54
    .line 55
    invoke-static {v0}, Laekz;->b(B)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_2

    .line 60
    .line 61
    :cond_1
    shl-int/lit8 v3, v3, 0x1

    .line 62
    .line 63
    or-int/2addr v3, v5

    .line 64
    iput v3, p0, Laekz;->d:I

    .line 65
    .line 66
    goto :goto_3

    .line 67
    :cond_2
    :goto_1
    add-int/lit8 v0, v1, 0x4

    .line 68
    .line 69
    aget-byte v2, p1, v0

    .line 70
    .line 71
    invoke-static {v2}, Laekz;->b(B)Z

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    if-eqz v2, :cond_4

    .line 76
    .line 77
    add-int/lit8 v2, v1, 0x1

    .line 78
    .line 79
    invoke-static {p1, v2}, Laajx;->d([BI)I

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    :goto_2
    iget v4, p0, Laekz;->c:I

    .line 84
    .line 85
    add-int/2addr v4, v1

    .line 86
    sub-int/2addr v4, p2

    .line 87
    iget v6, p0, Laekz;->d:I

    .line 88
    .line 89
    sub-int/2addr v3, v4

    .line 90
    if-eqz v6, :cond_3

    .line 91
    .line 92
    sget-object v4, Laekz;->b:[I

    .line 93
    .line 94
    aget v4, v4, v6

    .line 95
    .line 96
    shl-int/lit8 v4, v4, 0x3

    .line 97
    .line 98
    rsub-int/lit8 v6, v4, 0x18

    .line 99
    .line 100
    ushr-int v6, v3, v6

    .line 101
    .line 102
    int-to-byte v6, v6

    .line 103
    invoke-static {v6}, Laekz;->b(B)Z

    .line 104
    .line 105
    .line 106
    move-result v6

    .line 107
    if-eqz v6, :cond_3

    .line 108
    .line 109
    rsub-int/lit8 v4, v4, 0x20

    .line 110
    .line 111
    shl-int v4, v5, v4

    .line 112
    .line 113
    add-int/lit8 v4, v4, -0x1

    .line 114
    .line 115
    xor-int/2addr v3, v4

    .line 116
    goto :goto_2

    .line 117
    :cond_3
    shl-int/lit8 v3, v3, 0x7

    .line 118
    .line 119
    shr-int/lit8 v3, v3, 0x7

    .line 120
    .line 121
    invoke-static {p1, v2, v3}, Laajx;->f([BII)V

    .line 122
    .line 123
    .line 124
    move v7, v1

    .line 125
    move v1, v0

    .line 126
    move v0, v7

    .line 127
    goto :goto_4

    .line 128
    :cond_4
    shl-int/2addr v3, v5

    .line 129
    or-int/2addr v3, v5

    .line 130
    iput v3, p0, Laekz;->d:I

    .line 131
    .line 132
    :goto_3
    move v0, v1

    .line 133
    :cond_5
    :goto_4
    add-int/2addr v1, v5

    .line 134
    goto/16 :goto_0

    .line 135
    .line 136
    :cond_6
    sub-int p1, v1, v0

    .line 137
    .line 138
    and-int/lit8 p3, p1, -0x4

    .line 139
    .line 140
    if-nez p3, :cond_7

    .line 141
    .line 142
    iget p3, p0, Laekz;->d:I

    .line 143
    .line 144
    add-int/lit8 p1, p1, -0x1

    .line 145
    .line 146
    shl-int v3, p3, p1

    .line 147
    .line 148
    :cond_7
    iput v3, p0, Laekz;->d:I

    .line 149
    .line 150
    sub-int/2addr v1, p2

    .line 151
    iget p1, p0, Laekz;->c:I

    .line 152
    .line 153
    add-int/2addr p1, v1

    .line 154
    iput p1, p0, Laekz;->c:I

    .line 155
    .line 156
    return v1
.end method
