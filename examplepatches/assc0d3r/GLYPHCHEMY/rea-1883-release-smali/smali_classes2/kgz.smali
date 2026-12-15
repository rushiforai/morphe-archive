.class public final synthetic Lkgz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbnw;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lkgz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;Lbqj;)Lbqj;
    .locals 6

    .line 1
    iget p0, p0, Lkgz;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x207

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz p0, :cond_9

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-eq p0, v2, :cond_7

    .line 10
    .line 11
    const/4 v2, 0x2

    .line 12
    if-eq p0, v2, :cond_0

    .line 13
    .line 14
    invoke-static {p1, p2}, Loku;->a(Landroid/view/View;Lbqj;)V

    .line 15
    .line 16
    .line 17
    return-object p2

    .line 18
    :cond_0
    const-string p0, "view"

    .line 19
    .line 20
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p2, v0}, Lbqj;->f(I)Lbkz;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    iget v2, p0, Lbkz;->b:I

    .line 28
    .line 29
    iget v3, p0, Lbkz;->d:I

    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/view/View;->getPaddingTop()I

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    invoke-virtual {p1}, Landroid/view/View;->getPaddingBottom()I

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    invoke-virtual {p1, v2, v4, v3, v5}, Landroid/view/View;->setPadding(IIII)V

    .line 40
    .line 41
    .line 42
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 43
    .line 44
    const/16 v2, 0x24

    .line 45
    .line 46
    if-lt p1, v2, :cond_1

    .line 47
    .line 48
    new-instance p1, Lbpw;

    .line 49
    .line 50
    invoke-direct {p1, p2}, Lbpw;-><init>(Lbqj;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 55
    .line 56
    const/16 v2, 0x23

    .line 57
    .line 58
    if-lt p1, v2, :cond_2

    .line 59
    .line 60
    new-instance p1, Lbpv;

    .line 61
    .line 62
    invoke-direct {p1, p2}, Lbpv;-><init>(Lbqj;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 67
    .line 68
    const/16 v2, 0x22

    .line 69
    .line 70
    if-lt p1, v2, :cond_3

    .line 71
    .line 72
    new-instance p1, Lbpu;

    .line 73
    .line 74
    invoke-direct {p1, p2}, Lbpu;-><init>(Lbqj;)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_3
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 79
    .line 80
    const/16 v2, 0x1f

    .line 81
    .line 82
    if-lt p1, v2, :cond_4

    .line 83
    .line 84
    new-instance p1, Lbpt;

    .line 85
    .line 86
    invoke-direct {p1, p2}, Lbpt;-><init>(Lbqj;)V

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_4
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 91
    .line 92
    const/16 v2, 0x1e

    .line 93
    .line 94
    if-lt p1, v2, :cond_5

    .line 95
    .line 96
    new-instance p1, Lbps;

    .line 97
    .line 98
    invoke-direct {p1, p2}, Lbps;-><init>(Lbqj;)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_5
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 103
    .line 104
    const/16 v2, 0x1d

    .line 105
    .line 106
    if-lt p1, v2, :cond_6

    .line 107
    .line 108
    new-instance p1, Lbpr;

    .line 109
    .line 110
    invoke-direct {p1, p2}, Lbpr;-><init>(Lbqj;)V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_6
    new-instance p1, Lbpq;

    .line 115
    .line 116
    invoke-direct {p1, p2}, Lbpq;-><init>(Lbqj;)V

    .line 117
    .line 118
    .line 119
    :goto_0
    iget p2, p0, Lbkz;->c:I

    .line 120
    .line 121
    iget p0, p0, Lbkz;->e:I

    .line 122
    .line 123
    invoke-static {v1, p2, v1, p0}, Lbkz;->e(IIII)Lbkz;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    invoke-virtual {p1, v0, p0}, Lbpx;->g(ILbkz;)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p1}, Lbpx;->a()Lbqj;

    .line 131
    .line 132
    .line 133
    move-result-object p2

    .line 134
    goto :goto_1

    .line 135
    :cond_7
    const/16 p0, 0x8

    .line 136
    .line 137
    invoke-virtual {p2, p0}, Lbqj;->f(I)Lbkz;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    iget p0, p0, Lbkz;->e:I

    .line 142
    .line 143
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    int-to-float v0, v0

    .line 148
    int-to-float v2, p0

    .line 149
    const v3, 0x3e19999a    # 0.15f

    .line 150
    .line 151
    .line 152
    mul-float/2addr v0, v3

    .line 153
    cmpl-float v0, v2, v0

    .line 154
    .line 155
    if-gtz v0, :cond_8

    .line 156
    .line 157
    move p0, v1

    .line 158
    :cond_8
    invoke-virtual {p1}, Landroid/view/View;->getPaddingBottom()I

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    if-eq v0, p0, :cond_a

    .line 163
    .line 164
    invoke-virtual {p1, v1, v1, v1, p0}, Landroid/view/View;->setPadding(IIII)V

    .line 165
    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_9
    invoke-virtual {p2, v0}, Lbqj;->f(I)Lbkz;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    const/16 v0, 0x80

    .line 173
    .line 174
    invoke-virtual {p2, v0}, Lbqj;->f(I)Lbkz;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    iget v2, v0, Lbkz;->b:I

    .line 179
    .line 180
    iget v3, p0, Lbkz;->b:I

    .line 181
    .line 182
    iget v0, v0, Lbkz;->d:I

    .line 183
    .line 184
    iget p0, p0, Lbkz;->d:I

    .line 185
    .line 186
    sub-int/2addr v0, p0

    .line 187
    sub-int/2addr v2, v3

    .line 188
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 189
    .line 190
    .line 191
    move-result p0

    .line 192
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    invoke-virtual {p1}, Landroid/view/View;->getPaddingTop()I

    .line 197
    .line 198
    .line 199
    move-result v1

    .line 200
    invoke-virtual {p1}, Landroid/view/View;->getPaddingBottom()I

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    invoke-virtual {p1, p0, v1, v0, v2}, Landroid/view/View;->setPadding(IIII)V

    .line 205
    .line 206
    .line 207
    :cond_a
    :goto_1
    return-object p2
.end method
