.class public final Ljeu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Ljas;->a:Lomh;

    .line 2
    .line 3
    sget-object v1, Ljet;->a:Lomh;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Ljeu;->a:Lwyx;

    .line 10
    .line 11
    return-void
.end method

.method public static a(Landroid/content/Context;FILpnq;)Logw;
    .locals 11

    .line 1
    sget-object v0, Ljet;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    int-to-float v1, v0

    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const v3, 0x7f0700f9

    .line 19
    .line 20
    .line 21
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getDimension(I)F

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    const/high16 v3, 0x41100000    # 9.0f

    .line 26
    .line 27
    div-float/2addr v3, v1

    .line 28
    mul-float/2addr v2, v3

    .line 29
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    const v4, 0x7f07014f

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    int-to-float v1, v1

    .line 41
    const v4, 0x7f0400c3

    .line 42
    .line 43
    .line 44
    invoke-static {p0, v4}, Lslw;->i(Landroid/content/Context;I)I

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    new-instance v5, Logw;

    .line 49
    .line 50
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 51
    .line 52
    .line 53
    const/4 v6, 0x1

    .line 54
    iput v6, v5, Logw;->f:I

    .line 55
    .line 56
    iget v7, v5, Logw;->e:I

    .line 57
    .line 58
    or-int/2addr v7, v6

    .line 59
    iput v7, v5, Logw;->e:I

    .line 60
    .line 61
    const/16 v7, 0x9

    .line 62
    .line 63
    invoke-virtual {v5, v7}, Logw;->c(I)V

    .line 64
    .line 65
    .line 66
    iget v7, v5, Logw;->e:I

    .line 67
    .line 68
    const/high16 v8, -0x40800000    # -1.0f

    .line 69
    .line 70
    iput v8, v5, Logw;->a:F

    .line 71
    .line 72
    or-int/lit16 v7, v7, 0x604

    .line 73
    .line 74
    iput v7, v5, Logw;->e:I

    .line 75
    .line 76
    const/4 v7, 0x0

    .line 77
    invoke-virtual {v5, v7}, Logw;->k(I)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v5, v7}, Logw;->i(I)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v5, v7}, Logw;->j(I)V

    .line 84
    .line 85
    .line 86
    iget v9, v5, Logw;->e:I

    .line 87
    .line 88
    or-int/lit16 v9, v9, 0x3000

    .line 89
    .line 90
    iput v9, v5, Logw;->e:I

    .line 91
    .line 92
    const/4 v9, -0x1

    .line 93
    invoke-virtual {v5, v9}, Logw;->b(I)V

    .line 94
    .line 95
    .line 96
    iget v9, v5, Logw;->e:I

    .line 97
    .line 98
    const/high16 v10, 0x10000

    .line 99
    .line 100
    or-int/2addr v9, v10

    .line 101
    iput v9, v5, Logw;->e:I

    .line 102
    .line 103
    invoke-virtual {v5, v7}, Logw;->g(Z)V

    .line 104
    .line 105
    .line 106
    iget v9, v5, Logw;->e:I

    .line 107
    .line 108
    or-int/lit16 v9, v9, 0x4000

    .line 109
    .line 110
    iput v9, v5, Logw;->e:I

    .line 111
    .line 112
    invoke-virtual {v5, v6}, Logw;->e(Z)V

    .line 113
    .line 114
    .line 115
    const/4 v9, 0x0

    .line 116
    iput-object v9, v5, Logw;->d:Ljava/lang/CharSequence;

    .line 117
    .line 118
    invoke-virtual {v5, v6}, Logw;->l(Z)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v5, v6}, Logw;->h(Z)V

    .line 122
    .line 123
    .line 124
    iput v6, v5, Logw;->g:I

    .line 125
    .line 126
    iput v6, v5, Logw;->h:I

    .line 127
    .line 128
    invoke-virtual {v5, v7}, Logw;->m(Z)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v5, v8}, Logw;->d(F)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v5, v7}, Logw;->f(Z)V

    .line 135
    .line 136
    .line 137
    iput-object v9, v5, Logw;->b:Ljava/util/function/Supplier;

    .line 138
    .line 139
    iput v6, v5, Logw;->c:I

    .line 140
    .line 141
    iget v7, v5, Logw;->e:I

    .line 142
    .line 143
    or-int/lit16 v7, v7, 0x100

    .line 144
    .line 145
    iput v7, v5, Logw;->e:I

    .line 146
    .line 147
    invoke-virtual {v5, v0}, Logw;->c(I)V

    .line 148
    .line 149
    .line 150
    float-to-int v2, v2

    .line 151
    invoke-virtual {v5, v2}, Logw;->k(I)V

    .line 152
    .line 153
    .line 154
    mul-float/2addr v1, v3

    .line 155
    invoke-virtual {v5, v1}, Logw;->d(F)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v5, v6}, Logw;->f(Z)V

    .line 159
    .line 160
    .line 161
    invoke-static {p0}, Loet;->b(Landroid/content/Context;)Ljava/util/function/Supplier;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    iput-object v1, v5, Logw;->b:Ljava/util/function/Supplier;

    .line 166
    .line 167
    mul-int/2addr v4, v0

    .line 168
    invoke-virtual {v5, v4}, Logw;->i(I)V

    .line 169
    .line 170
    .line 171
    int-to-float v1, v2

    .line 172
    div-float/2addr p1, v1

    .line 173
    float-to-double v1, p1

    .line 174
    invoke-static {v1, v2}, Ljava/lang/Math;->ceil(D)D

    .line 175
    .line 176
    .line 177
    move-result-wide v1

    .line 178
    double-to-int p1, v1

    .line 179
    mul-int/2addr v0, p1

    .line 180
    invoke-virtual {v5, v0}, Logw;->j(I)V

    .line 181
    .line 182
    .line 183
    new-instance p1, Lhaf;

    .line 184
    .line 185
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 186
    .line 187
    invoke-direct {v0, p0, p2}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 188
    .line 189
    .line 190
    invoke-direct {p1, v0, p3}, Lhaf;-><init>(Landroid/content/Context;Lpnq;)V

    .line 191
    .line 192
    .line 193
    iput-object p1, v5, Logw;->i:Logv;

    .line 194
    .line 195
    invoke-virtual {v5, v6}, Logw;->m(Z)V

    .line 196
    .line 197
    .line 198
    return-object v5
.end method

.method public static b(Landroid/content/Context;Lpnq;)Lofu;
    .locals 6

    .line 1
    sget-object v0, Ljet;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    int-to-float v1, v0

    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const v3, 0x7f0700f9

    .line 19
    .line 20
    .line 21
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getDimension(I)F

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    const/high16 v3, 0x41100000    # 9.0f

    .line 26
    .line 27
    div-float/2addr v3, v1

    .line 28
    mul-float/2addr v2, v3

    .line 29
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    const v4, 0x7f07014f

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1, v4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    int-to-float v1, v1

    .line 41
    new-instance v4, Lofu;

    .line 42
    .line 43
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 44
    .line 45
    .line 46
    iget-byte v5, v4, Lofu;->d:B

    .line 47
    .line 48
    or-int/lit8 v5, v5, 0x70

    .line 49
    .line 50
    int-to-byte v5, v5

    .line 51
    iput-byte v5, v4, Lofu;->d:B

    .line 52
    .line 53
    const/high16 v5, -0x40800000    # -1.0f

    .line 54
    .line 55
    invoke-virtual {v4, v5}, Lofu;->b(F)V

    .line 56
    .line 57
    .line 58
    const/4 v5, 0x0

    .line 59
    invoke-virtual {v4, v5}, Lofu;->c(Z)V

    .line 60
    .line 61
    .line 62
    const/4 v5, 0x0

    .line 63
    iput-object v5, v4, Lofu;->c:Ljava/util/function/Supplier;

    .line 64
    .line 65
    iput v0, v4, Lofu;->a:I

    .line 66
    .line 67
    iget-byte v0, v4, Lofu;->d:B

    .line 68
    .line 69
    float-to-int v2, v2

    .line 70
    iput v2, v4, Lofu;->b:I

    .line 71
    .line 72
    or-int/lit8 v0, v0, 0x3

    .line 73
    .line 74
    int-to-byte v0, v0

    .line 75
    iput-byte v0, v4, Lofu;->d:B

    .line 76
    .line 77
    mul-float/2addr v1, v3

    .line 78
    invoke-virtual {v4, v1}, Lofu;->b(F)V

    .line 79
    .line 80
    .line 81
    const/4 v0, 0x1

    .line 82
    invoke-virtual {v4, v0}, Lofu;->c(Z)V

    .line 83
    .line 84
    .line 85
    invoke-static {p0}, Loet;->b(Landroid/content/Context;)Ljava/util/function/Supplier;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    iput-object v0, v4, Lofu;->c:Ljava/util/function/Supplier;

    .line 90
    .line 91
    new-instance v0, Lhaf;

    .line 92
    .line 93
    new-instance v1, Landroid/view/ContextThemeWrapper;

    .line 94
    .line 95
    const v2, 0x7f150269

    .line 96
    .line 97
    .line 98
    invoke-direct {v1, p0, v2}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 99
    .line 100
    .line 101
    invoke-direct {v0, v1, p1}, Lhaf;-><init>(Landroid/content/Context;Lpnq;)V

    .line 102
    .line 103
    .line 104
    iput-object v0, v4, Lofu;->e:Logv;

    .line 105
    .line 106
    return-object v4
.end method
