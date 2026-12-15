.class public final Lowe;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "disable_gm3_energy_colors_in_legacy_themes"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-static {v0}, Lply;->c(Lomh;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lowe;->a:Lomh;

    .line 12
    .line 13
    return-void
.end method

.method public static a(ILandroid/content/Context;I)[I
    .locals 13

    .line 1
    invoke-static {p1}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 2
    .line 3
    .line 4
    move-result-object v1

    .line 5
    invoke-virtual {v1, p1}, Lrrp;->z(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x1

    .line 10
    if-nez v2, :cond_5

    .line 11
    .line 12
    sget-object v2, Lowe;->a:Lomh;

    .line 13
    .line 14
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_5

    .line 25
    .line 26
    sget-object v2, Lrrh;->j:Lomh;

    .line 27
    .line 28
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Ljava/lang/Boolean;

    .line 33
    .line 34
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-eqz v2, :cond_0

    .line 39
    .line 40
    move-object v1, p1

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-object v1, v1, Lrrp;->a:Ljava/lang/String;

    .line 43
    .line 44
    invoke-static {p1, v1}, Lrwe;->a(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    :goto_0
    invoke-virtual {v1}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    const/4 v2, 0x0

    .line 53
    const v4, 0x7f0404c8

    .line 54
    .line 55
    .line 56
    invoke-static {v1, v2, v4}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    const v7, 0x7f0404db

    .line 61
    .line 62
    .line 63
    invoke-static {v1, v2, v7}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 64
    .line 65
    .line 66
    move-result v8

    .line 67
    const v9, 0x7f0404ef

    .line 68
    .line 69
    .line 70
    invoke-static {v1, v2, v9}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 71
    .line 72
    .line 73
    move-result v10

    .line 74
    const v11, 0x7f0404e4

    .line 75
    .line 76
    .line 77
    invoke-static {v1, v2, v11}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    if-eqz v6, :cond_1

    .line 82
    .line 83
    if-eqz v8, :cond_1

    .line 84
    .line 85
    if-eqz v10, :cond_1

    .line 86
    .line 87
    if-nez v1, :cond_2

    .line 88
    .line 89
    :cond_1
    sget-object v1, Lrwe;->g:Lrwc;

    .line 90
    .line 91
    sget-object v6, Lowx;->a:Lomh;

    .line 92
    .line 93
    invoke-interface {v6}, Lomh;->g()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v6

    .line 97
    check-cast v6, Ljava/lang/Boolean;

    .line 98
    .line 99
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    invoke-virtual {v1, p1, v6}, Lrwc;->a(Landroid/content/Context;Z)Landroid/content/Context;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-static {v0, v2, v4}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 112
    .line 113
    .line 114
    move-result v6

    .line 115
    invoke-static {v0, v2, v7}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 116
    .line 117
    .line 118
    move-result v8

    .line 119
    invoke-static {v0, v2, v9}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 120
    .line 121
    .line 122
    move-result v10

    .line 123
    invoke-static {v0, v2, v11}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    :cond_2
    const-wide/high16 v11, 0x4049000000000000L    # 50.0

    .line 128
    .line 129
    invoke-static {v6, v11, v12}, Lowe;->b(ID)I

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    invoke-static {v8, v11, v12}, Lowe;->b(ID)I

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    invoke-static {v10, v11, v12}, Lowe;->b(ID)I

    .line 138
    .line 139
    .line 140
    move-result v4

    .line 141
    const-wide v6, 0x4058c00000000000L    # 99.0

    .line 142
    .line 143
    .line 144
    .line 145
    .line 146
    invoke-static {v1, v6, v7}, Lowe;->b(ID)I

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    invoke-static {p0}, Landroid/graphics/Color;->alpha(I)I

    .line 151
    .line 152
    .line 153
    move-result v6

    .line 154
    move v5, p2

    .line 155
    if-nez v6, :cond_4

    .line 156
    .line 157
    if-ne p2, v3, :cond_3

    .line 158
    .line 159
    move v3, v4

    .line 160
    move v4, v1

    .line 161
    move v1, v0

    .line 162
    goto :goto_1

    .line 163
    :cond_3
    move v3, v4

    .line 164
    move v4, v1

    .line 165
    move v1, v0

    .line 166
    move v0, v4

    .line 167
    goto :goto_1

    .line 168
    :cond_4
    move v3, v4

    .line 169
    move v4, v1

    .line 170
    move v1, v0

    .line 171
    move v0, p0

    .line 172
    :goto_1
    invoke-static/range {v0 .. v5}, Lppj;->p(IIIIII)[I

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    return-object v0

    .line 177
    :cond_5
    const v1, 0x106003e

    .line 178
    .line 179
    .line 180
    invoke-virtual {p1, v1}, Landroid/content/Context;->getColor(I)I

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    const v2, 0x106004b

    .line 185
    .line 186
    .line 187
    invoke-virtual {p1, v2}, Landroid/content/Context;->getColor(I)I

    .line 188
    .line 189
    .line 190
    move-result v2

    .line 191
    const v4, 0x1060058

    .line 192
    .line 193
    .line 194
    invoke-virtual {p1, v4}, Landroid/content/Context;->getColor(I)I

    .line 195
    .line 196
    .line 197
    move-result v4

    .line 198
    const v6, 0x106001e

    .line 199
    .line 200
    .line 201
    invoke-virtual {p1, v6}, Landroid/content/Context;->getColor(I)I

    .line 202
    .line 203
    .line 204
    move-result v0

    .line 205
    invoke-static {p0}, Landroid/graphics/Color;->alpha(I)I

    .line 206
    .line 207
    .line 208
    move-result v6

    .line 209
    move v5, p2

    .line 210
    if-nez v6, :cond_7

    .line 211
    .line 212
    if-ne p2, v3, :cond_6

    .line 213
    .line 214
    move v3, v4

    .line 215
    move v4, v0

    .line 216
    move v0, v1

    .line 217
    goto :goto_2

    .line 218
    :cond_6
    move v3, v4

    .line 219
    move v4, v0

    .line 220
    goto :goto_2

    .line 221
    :cond_7
    move v3, v4

    .line 222
    move v4, v0

    .line 223
    move v0, p0

    .line 224
    :goto_2
    invoke-static/range {v0 .. v5}, Lppj;->p(IIIIII)[I

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    return-object v0
.end method

.method private static b(ID)I
    .locals 7

    .line 1
    new-instance v0, Labpj;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Labpj;-><init>(I)V

    .line 4
    .line 5
    .line 6
    iget-wide v1, v0, Labpj;->a:D

    .line 7
    .line 8
    iget-wide v3, v0, Labpj;->b:D

    .line 9
    .line 10
    move-wide v5, p1

    .line 11
    invoke-static/range {v1 .. v6}, Labpj;->a(DDD)Labpj;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    iget p0, p0, Labpj;->d:I

    .line 16
    .line 17
    return p0
.end method
