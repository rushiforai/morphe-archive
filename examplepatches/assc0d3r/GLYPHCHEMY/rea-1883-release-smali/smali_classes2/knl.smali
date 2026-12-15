.class public final synthetic Lknl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmvc;


# instance fields
.field public final synthetic a:Landroid/content/Context;

.field public final synthetic b:Z

.field public final synthetic c:Lnok;


# direct methods
.method public synthetic constructor <init>(Lnok;Landroid/content/Context;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lknl;->c:Lnok;

    .line 5
    .line 6
    iput-object p2, p0, Lknl;->a:Landroid/content/Context;

    .line 7
    .line 8
    iput-boolean p3, p0, Lknl;->b:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lmvg;Landroid/view/View;)V
    .locals 8

    .line 1
    iget-object p1, p0, Lknl;->c:Lnok;

    .line 2
    .line 3
    const v0, 0x7f0b01c2

    .line 4
    .line 5
    .line 6
    invoke-virtual {p2, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    if-eqz v2, :cond_4

    .line 11
    .line 12
    sget-object v0, Lsms;->b:Lomh;

    .line 13
    .line 14
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_4

    .line 25
    .line 26
    iget-object v0, p0, Lknl;->a:Landroid/content/Context;

    .line 27
    .line 28
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    const-string v3, "voice_collapse_button_click_count"

    .line 33
    .line 34
    const-wide/16 v4, 0x0

    .line 35
    .line 36
    invoke-virtual {v1, v3, v4, v5}, Lcgm;->c(Ljava/lang/String;J)J

    .line 37
    .line 38
    .line 39
    move-result-wide v3

    .line 40
    const-wide/16 v5, 0x1

    .line 41
    .line 42
    cmp-long v1, v3, v5

    .line 43
    .line 44
    if-gez v1, :cond_4

    .line 45
    .line 46
    iget-object v1, p1, Lnok;->b:Ljava/lang/Object;

    .line 47
    .line 48
    if-nez v1, :cond_3

    .line 49
    .line 50
    const v1, 0x7f04009e

    .line 51
    .line 52
    .line 53
    const/4 v3, 0x0

    .line 54
    invoke-static {v0, v1, v3}, Lslw;->b(Landroid/content/Context;IF)F

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    new-instance v0, Loxa;

    .line 59
    .line 60
    const-wide/16 v3, 0x7

    .line 61
    .line 62
    invoke-static {v3, v4}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    const v4, 0x7f0b01c4

    .line 67
    .line 68
    .line 69
    invoke-virtual {p2, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    check-cast v4, Landroid/widget/ImageView;

    .line 74
    .line 75
    const v5, 0x7f0b01c5

    .line 76
    .line 77
    .line 78
    invoke-virtual {p2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 79
    .line 80
    .line 81
    move-result-object v5

    .line 82
    check-cast v5, Landroid/widget/ImageView;

    .line 83
    .line 84
    const v6, 0x7f0b01c3

    .line 85
    .line 86
    .line 87
    invoke-virtual {p2, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    check-cast v6, Landroid/widget/ImageView;

    .line 92
    .line 93
    invoke-virtual {v4}, Landroid/widget/ImageView;->getImageTintList()Landroid/content/res/ColorStateList;

    .line 94
    .line 95
    .line 96
    move-result-object v4

    .line 97
    invoke-virtual {v5}, Landroid/widget/ImageView;->getImageTintList()Landroid/content/res/ColorStateList;

    .line 98
    .line 99
    .line 100
    move-result-object v5

    .line 101
    invoke-virtual {v6}, Landroid/widget/ImageView;->getImageTintList()Landroid/content/res/ColorStateList;

    .line 102
    .line 103
    .line 104
    move-result-object v6

    .line 105
    const/high16 v7, -0x1000000

    .line 106
    .line 107
    if-eqz v4, :cond_0

    .line 108
    .line 109
    invoke-virtual {v4}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    goto :goto_0

    .line 114
    :cond_0
    move v4, v7

    .line 115
    :goto_0
    if-eqz v5, :cond_1

    .line 116
    .line 117
    invoke-virtual {v5}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 118
    .line 119
    .line 120
    move-result v5

    .line 121
    goto :goto_1

    .line 122
    :cond_1
    move v5, v7

    .line 123
    :goto_1
    if-eqz v6, :cond_2

    .line 124
    .line 125
    invoke-virtual {v6}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 126
    .line 127
    .line 128
    move-result v7

    .line 129
    :cond_2
    filled-new-array {v4, v5, v7}, [I

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    const/4 v5, 0x0

    .line 134
    invoke-direct/range {v0 .. v5}, Loxa;-><init>(FLandroid/view/View;Lj$/time/Duration;[ILjava/lang/Runnable;)V

    .line 135
    .line 136
    .line 137
    iput-object v0, p1, Lnok;->b:Ljava/lang/Object;

    .line 138
    .line 139
    :cond_3
    iget-object v0, p1, Lnok;->b:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast v0, Loxa;

    .line 142
    .line 143
    invoke-virtual {v0}, Loxa;->d()Z

    .line 144
    .line 145
    .line 146
    :cond_4
    iget-boolean p0, p0, Lknl;->b:Z

    .line 147
    .line 148
    if-eqz p0, :cond_7

    .line 149
    .line 150
    iget-object p0, p1, Lnok;->a:Ljava/lang/Object;

    .line 151
    .line 152
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 153
    .line 154
    .line 155
    move-result-object p1

    .line 156
    invoke-static {p1}, Lrrg;->u(Landroid/content/Context;)Z

    .line 157
    .line 158
    .line 159
    move-result v0

    .line 160
    if-eqz v0, :cond_7

    .line 161
    .line 162
    invoke-virtual {p2}, Landroid/view/View;->isShown()Z

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    if-eqz v0, :cond_7

    .line 167
    .line 168
    invoke-virtual {p2}, Landroid/view/View;->getLayoutDirection()I

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-nez v0, :cond_5

    .line 173
    .line 174
    const/4 v0, 0x1

    .line 175
    goto :goto_2

    .line 176
    :cond_5
    const/4 v0, 0x0

    .line 177
    :goto_2
    const v1, 0x7f0b2a2e

    .line 178
    .line 179
    .line 180
    invoke-virtual {p2, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    invoke-static {}, Loyz;->a()Loyq;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    const-string v3, "VOICE_MINIMIZE_TOOLTIP"

    .line 189
    .line 190
    invoke-virtual {v2, v3}, Loyq;->s(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    sget-object v3, Loyw;->a:Loyw;

    .line 194
    .line 195
    iput-object v3, v2, Loyq;->a:Loyw;

    .line 196
    .line 197
    if-nez v1, :cond_6

    .line 198
    .line 199
    move-object v1, p2

    .line 200
    :cond_6
    iput-object v1, v2, Loyq;->d:Landroid/view/View;

    .line 201
    .line 202
    new-instance v1, Lkak;

    .line 203
    .line 204
    const/16 v3, 0xf

    .line 205
    .line 206
    invoke-direct {v1, p0, v3}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 207
    .line 208
    .line 209
    iput-object v1, v2, Loyq;->j:Ljava/util/function/Consumer;

    .line 210
    .line 211
    const v1, 0x7f0e0819

    .line 212
    .line 213
    .line 214
    invoke-virtual {v2, v1}, Loyq;->A(I)V

    .line 215
    .line 216
    .line 217
    new-instance v1, Lkog;

    .line 218
    .line 219
    invoke-direct {v1, p2, v0}, Lkog;-><init>(Landroid/view/View;Z)V

    .line 220
    .line 221
    .line 222
    iput-object v1, v2, Loyq;->b:Loyy;

    .line 223
    .line 224
    const p2, 0x7f1416bd

    .line 225
    .line 226
    .line 227
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object p2

    .line 231
    invoke-virtual {v2, p2}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 232
    .line 233
    .line 234
    sget-object p2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 235
    .line 236
    invoke-virtual {v2, p2}, Loyq;->p(Lj$/time/Duration;)V

    .line 237
    .line 238
    .line 239
    sget-object p2, Loyx;->c:Loyx;

    .line 240
    .line 241
    iput-object p2, v2, Loyq;->h:Loyx;

    .line 242
    .line 243
    new-instance p2, Lggy;

    .line 244
    .line 245
    const/4 v0, 0x7

    .line 246
    invoke-direct {p2, v0}, Lggy;-><init>(I)V

    .line 247
    .line 248
    .line 249
    iput-object p2, v2, Loyq;->e:Loyv;

    .line 250
    .line 251
    new-instance p2, Ljxh;

    .line 252
    .line 253
    const/16 v0, 0xe

    .line 254
    .line 255
    const/4 v1, 0x0

    .line 256
    invoke-direct {p2, p0, p1, v0, v1}, Ljxh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 257
    .line 258
    .line 259
    iput-object p2, v2, Loyq;->k:Ljava/lang/Runnable;

    .line 260
    .line 261
    invoke-virtual {v2}, Loyq;->a()Loyz;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 266
    .line 267
    .line 268
    :cond_7
    return-void
.end method
