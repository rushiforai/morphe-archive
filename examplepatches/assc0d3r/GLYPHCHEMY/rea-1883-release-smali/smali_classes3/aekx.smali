.class public final Laekx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laeky;


# static fields
.field private static final a:[I


# instance fields
.field private b:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/16 v0, 0x20

    .line 2
    .line 3
    new-array v0, v0, [I

    .line 4
    .line 5
    fill-array-data v0, :array_0

    .line 6
    .line 7
    .line 8
    sput-object v0, Laekx;->a:[I

    .line 9
    .line 10
    return-void

    .line 11
    :array_0
    .array-data 4
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x0
        0x4
        0x4
        0x6
        0x6
        0x0
        0x0
        0x7
        0x7
        0x4
        0x4
        0x0
        0x0
        0x4
        0x4
        0x0
        0x0
    .end array-data
.end method

.method public constructor <init>(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Laekx;->b:I

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a([BII)I
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    :goto_0
    add-int v2, p2, p3

    .line 6
    .line 7
    add-int/lit8 v2, v2, -0x10

    .line 8
    .line 9
    if-gt v1, v2, :cond_4

    .line 10
    .line 11
    aget-byte v2, p1, v1

    .line 12
    .line 13
    and-int/lit8 v2, v2, 0x1f

    .line 14
    .line 15
    sget-object v3, Laekx;->a:[I

    .line 16
    .line 17
    aget v2, v3, v2

    .line 18
    .line 19
    const/4 v4, 0x5

    .line 20
    const/4 v5, 0x0

    .line 21
    :goto_1
    const/4 v6, 0x3

    .line 22
    if-ge v5, v6, :cond_3

    .line 23
    .line 24
    ushr-int v6, v2, v5

    .line 25
    .line 26
    and-int/lit8 v6, v6, 0x1

    .line 27
    .line 28
    if-eqz v6, :cond_1

    .line 29
    .line 30
    ushr-int/lit8 v6, v4, 0x3

    .line 31
    .line 32
    and-int/lit8 v7, v4, 0x7

    .line 33
    .line 34
    const-wide/16 v8, 0x0

    .line 35
    .line 36
    move-wide v11, v8

    .line 37
    const/4 v10, 0x0

    .line 38
    :goto_2
    const/4 v13, 0x6

    .line 39
    if-ge v10, v13, :cond_0

    .line 40
    .line 41
    add-int v13, v1, v6

    .line 42
    .line 43
    add-int/2addr v13, v10

    .line 44
    aget-byte v13, p1, v13

    .line 45
    .line 46
    int-to-long v13, v13

    .line 47
    const-wide/16 v15, 0xff

    .line 48
    .line 49
    and-long/2addr v13, v15

    .line 50
    shl-int/lit8 v15, v10, 0x3

    .line 51
    .line 52
    shl-long/2addr v13, v15

    .line 53
    or-long/2addr v11, v13

    .line 54
    add-int/lit8 v10, v10, 0x1

    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_0
    ushr-long v14, v11, v7

    .line 58
    .line 59
    const/16 v10, 0x25

    .line 60
    .line 61
    ushr-long v16, v14, v10

    .line 62
    .line 63
    const-wide/16 v18, 0xf

    .line 64
    .line 65
    and-long v16, v16, v18

    .line 66
    .line 67
    const-wide/16 v18, 0x5

    .line 68
    .line 69
    cmp-long v10, v16, v18

    .line 70
    .line 71
    if-nez v10, :cond_1

    .line 72
    .line 73
    const/16 v10, 0x9

    .line 74
    .line 75
    ushr-long v16, v14, v10

    .line 76
    .line 77
    const-wide/16 v18, 0x7

    .line 78
    .line 79
    and-long v16, v16, v18

    .line 80
    .line 81
    cmp-long v8, v16, v8

    .line 82
    .line 83
    if-nez v8, :cond_1

    .line 84
    .line 85
    const/16 v8, 0xd

    .line 86
    .line 87
    ushr-long v9, v14, v8

    .line 88
    .line 89
    const/16 v16, 0x24

    .line 90
    .line 91
    move/from16 v18, v4

    .line 92
    .line 93
    ushr-long v3, v14, v16

    .line 94
    .line 95
    long-to-int v3, v3

    .line 96
    and-int/lit8 v3, v3, 0x1

    .line 97
    .line 98
    iget v4, v0, Laekx;->b:I

    .line 99
    .line 100
    add-int/2addr v4, v1

    .line 101
    const-wide/32 v19, 0xfffff

    .line 102
    .line 103
    .line 104
    and-long v9, v9, v19

    .line 105
    .line 106
    long-to-int v9, v9

    .line 107
    shl-int/lit8 v3, v3, 0x14

    .line 108
    .line 109
    or-int/2addr v9, v3

    .line 110
    shl-int/lit8 v9, v9, 0x4

    .line 111
    .line 112
    sub-int v4, v4, p2

    .line 113
    .line 114
    const-wide v21, -0x11ffffe001L

    .line 115
    .line 116
    .line 117
    .line 118
    .line 119
    and-long v14, v14, v21

    .line 120
    .line 121
    sub-int/2addr v9, v4

    .line 122
    ushr-int/lit8 v9, v9, 0x4

    .line 123
    .line 124
    int-to-long v3, v9

    .line 125
    const-wide/32 v9, 0x100000

    .line 126
    .line 127
    .line 128
    and-long/2addr v9, v3

    .line 129
    const/16 v16, 0x10

    .line 130
    .line 131
    shl-long v9, v9, v16

    .line 132
    .line 133
    const-wide/16 v21, 0x1

    .line 134
    .line 135
    shl-long v21, v21, v7

    .line 136
    .line 137
    const-wide/16 v23, -0x1

    .line 138
    .line 139
    add-long v21, v21, v23

    .line 140
    .line 141
    and-long v11, v11, v21

    .line 142
    .line 143
    and-long v3, v3, v19

    .line 144
    .line 145
    shl-long/2addr v3, v8

    .line 146
    or-long/2addr v14, v3

    .line 147
    or-long/2addr v14, v9

    .line 148
    shl-long/2addr v14, v7

    .line 149
    const/4 v3, 0x0

    .line 150
    :goto_3
    if-ge v3, v13, :cond_2

    .line 151
    .line 152
    add-int v4, v1, v6

    .line 153
    .line 154
    or-long v7, v11, v14

    .line 155
    .line 156
    shl-int/lit8 v9, v3, 0x3

    .line 157
    .line 158
    add-int/2addr v4, v3

    .line 159
    ushr-long/2addr v7, v9

    .line 160
    long-to-int v7, v7

    .line 161
    int-to-byte v7, v7

    .line 162
    aput-byte v7, p1, v4

    .line 163
    .line 164
    add-int/lit8 v3, v3, 0x1

    .line 165
    .line 166
    goto :goto_3

    .line 167
    :cond_1
    move/from16 v18, v4

    .line 168
    .line 169
    :cond_2
    add-int/lit8 v5, v5, 0x1

    .line 170
    .line 171
    add-int/lit8 v4, v18, 0x29

    .line 172
    .line 173
    goto/16 :goto_1

    .line 174
    .line 175
    :cond_3
    add-int/lit8 v1, v1, 0x10

    .line 176
    .line 177
    goto/16 :goto_0

    .line 178
    .line 179
    :cond_4
    sub-int v1, v1, p2

    .line 180
    .line 181
    iget v2, v0, Laekx;->b:I

    .line 182
    .line 183
    add-int/2addr v2, v1

    .line 184
    iput v2, v0, Laekx;->b:I

    .line 185
    .line 186
    return v1
.end method
