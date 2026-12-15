.class public final Lpqb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public b:Lpqa;

.field public final c:Lton;

.field public d:Lucg;

.field private e:Z


# direct methods
.method public constructor <init>(Lton;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpqb;->c:Lton;

    .line 5
    .line 6
    return-void
.end method

.method private final c(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpqb;->c:Lton;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lton;->e(I)Lozm;

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method private final d()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpqb;->b:Lpqa;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lpqa;->k()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Lqey;I)Z
    .locals 8

    .line 1
    iget-object v0, p0, Lpqb;->c:Lton;

    .line 2
    .line 3
    invoke-interface {v0}, Lton;->gK()Lozm;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v0}, Lton;->a()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x0

    .line 12
    if-eqz v2, :cond_e

    .line 13
    .line 14
    iget v4, p1, Lqey;->c:I

    .line 15
    .line 16
    sget-object v5, Lqfa;->a:Lqez;

    .line 17
    .line 18
    invoke-static {v4}, Lqez;->d(I)Z

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    if-nez v5, :cond_e

    .line 23
    .line 24
    invoke-static {p2}, Landroid/view/KeyEvent;->metaStateHasNoModifiers(I)Z

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    if-nez p2, :cond_0

    .line 29
    .line 30
    invoke-direct {p0}, Lpqb;->d()Z

    .line 31
    .line 32
    .line 33
    goto/16 :goto_1

    .line 34
    .line 35
    :cond_0
    invoke-interface {v0}, Lton;->c()I

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    const/4 v5, 0x4

    .line 40
    if-eq v4, v5, :cond_d

    .line 41
    .line 42
    const/16 v5, 0x42

    .line 43
    .line 44
    const/4 v6, -0x1

    .line 45
    const/4 v7, 0x1

    .line 46
    if-eq v4, v5, :cond_a

    .line 47
    .line 48
    const/16 v5, 0x6f

    .line 49
    .line 50
    if-eq v4, v5, :cond_9

    .line 51
    .line 52
    const/16 v5, 0x3d

    .line 53
    .line 54
    if-eq v4, v5, :cond_7

    .line 55
    .line 56
    const/16 v5, 0x3e

    .line 57
    .line 58
    if-eq v4, v5, :cond_a

    .line 59
    .line 60
    packed-switch v4, :pswitch_data_0

    .line 61
    .line 62
    .line 63
    iget-boolean p2, p0, Lpqb;->a:Z

    .line 64
    .line 65
    if-nez p2, :cond_1

    .line 66
    .line 67
    invoke-direct {p0}, Lpqb;->d()Z

    .line 68
    .line 69
    .line 70
    goto/16 :goto_1

    .line 71
    .line 72
    :cond_1
    iget-object p2, p0, Lpqb;->d:Lucg;

    .line 73
    .line 74
    if-eqz p2, :cond_2

    .line 75
    .line 76
    invoke-virtual {p2, p1}, Lucg;->h(Lqey;)I

    .line 77
    .line 78
    .line 79
    move-result v6

    .line 80
    :cond_2
    if-ltz v6, :cond_4

    .line 81
    .line 82
    invoke-interface {v0}, Lton;->a()I

    .line 83
    .line 84
    .line 85
    move-result p1

    .line 86
    if-ge v6, p1, :cond_4

    .line 87
    .line 88
    invoke-interface {v0, v6}, Lton;->e(I)Lozm;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    iget-object p2, p0, Lpqb;->b:Lpqa;

    .line 93
    .line 94
    if-eqz p2, :cond_3

    .line 95
    .line 96
    if-eqz p1, :cond_3

    .line 97
    .line 98
    invoke-interface {p2, p1, v4}, Lpqa;->n(Lozm;I)V

    .line 99
    .line 100
    .line 101
    :cond_3
    if-eqz p1, :cond_e

    .line 102
    .line 103
    goto/16 :goto_0

    .line 104
    .line 105
    :cond_4
    invoke-direct {p0}, Lpqb;->d()Z

    .line 106
    .line 107
    .line 108
    goto/16 :goto_1

    .line 109
    .line 110
    :pswitch_0
    if-eq p2, v6, :cond_e

    .line 111
    .line 112
    add-int/2addr v2, v6

    .line 113
    if-ge p2, v2, :cond_b

    .line 114
    .line 115
    add-int/2addr p2, v7

    .line 116
    invoke-direct {p0, p2}, Lpqb;->c(I)V

    .line 117
    .line 118
    .line 119
    goto :goto_0

    .line 120
    :pswitch_1
    if-eq p2, v6, :cond_e

    .line 121
    .line 122
    if-lez p2, :cond_b

    .line 123
    .line 124
    add-int/2addr p2, v6

    .line 125
    invoke-direct {p0, p2}, Lpqb;->c(I)V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :pswitch_2
    iget-boolean p1, p0, Lpqb;->e:Z

    .line 130
    .line 131
    if-eqz p1, :cond_e

    .line 132
    .line 133
    iget-object p1, p0, Lpqb;->b:Lpqa;

    .line 134
    .line 135
    if-eqz p1, :cond_e

    .line 136
    .line 137
    invoke-interface {p1}, Lpqa;->l()Z

    .line 138
    .line 139
    .line 140
    move-result p1

    .line 141
    if-eqz p1, :cond_5

    .line 142
    .line 143
    if-ne p2, v6, :cond_b

    .line 144
    .line 145
    invoke-direct {p0, v3}, Lpqb;->c(I)V

    .line 146
    .line 147
    .line 148
    goto :goto_0

    .line 149
    :cond_5
    iget-object p1, p0, Lpqb;->b:Lpqa;

    .line 150
    .line 151
    invoke-interface {p1}, Lpqa;->k()Z

    .line 152
    .line 153
    .line 154
    move-result v3

    .line 155
    goto :goto_1

    .line 156
    :pswitch_3
    iget-boolean p1, p0, Lpqb;->e:Z

    .line 157
    .line 158
    if-eqz p1, :cond_e

    .line 159
    .line 160
    iget-object p1, p0, Lpqb;->b:Lpqa;

    .line 161
    .line 162
    if-eqz p1, :cond_e

    .line 163
    .line 164
    invoke-interface {p1}, Lpqa;->l()Z

    .line 165
    .line 166
    .line 167
    move-result p1

    .line 168
    if-eqz p1, :cond_6

    .line 169
    .line 170
    iget-object p1, p0, Lpqb;->b:Lpqa;

    .line 171
    .line 172
    invoke-interface {p1}, Lpqa;->k()Z

    .line 173
    .line 174
    .line 175
    move-result v3

    .line 176
    goto :goto_1

    .line 177
    :cond_6
    if-ne p2, v6, :cond_b

    .line 178
    .line 179
    invoke-direct {p0, v3}, Lpqb;->c(I)V

    .line 180
    .line 181
    .line 182
    goto :goto_0

    .line 183
    :cond_7
    if-ne p2, v6, :cond_8

    .line 184
    .line 185
    invoke-direct {p0, v3}, Lpqb;->c(I)V

    .line 186
    .line 187
    .line 188
    goto :goto_0

    .line 189
    :cond_8
    add-int/2addr p2, v7

    .line 190
    rem-int/2addr p2, v2

    .line 191
    invoke-direct {p0, p2}, Lpqb;->c(I)V

    .line 192
    .line 193
    .line 194
    goto :goto_0

    .line 195
    :cond_9
    invoke-direct {p0}, Lpqb;->d()Z

    .line 196
    .line 197
    .line 198
    move-result v3

    .line 199
    goto :goto_1

    .line 200
    :cond_a
    iget-object p1, p0, Lpqb;->b:Lpqa;

    .line 201
    .line 202
    if-eqz p1, :cond_e

    .line 203
    .line 204
    if-eq p2, v6, :cond_c

    .line 205
    .line 206
    invoke-interface {v0}, Lton;->gK()Lozm;

    .line 207
    .line 208
    .line 209
    move-result-object p2

    .line 210
    invoke-interface {p1, p2, v4}, Lpqa;->n(Lozm;I)V

    .line 211
    .line 212
    .line 213
    :cond_b
    :goto_0
    move v3, v7

    .line 214
    goto :goto_1

    .line 215
    :cond_c
    invoke-direct {p0}, Lpqb;->d()Z

    .line 216
    .line 217
    .line 218
    goto :goto_1

    .line 219
    :cond_d
    invoke-direct {p0}, Lpqb;->d()Z

    .line 220
    .line 221
    .line 222
    :cond_e
    :goto_1
    invoke-interface {v0}, Lton;->gK()Lozm;

    .line 223
    .line 224
    .line 225
    move-result-object p1

    .line 226
    iget-object p2, p0, Lpqb;->b:Lpqa;

    .line 227
    .line 228
    if-eqz p2, :cond_f

    .line 229
    .line 230
    if-eqz p1, :cond_f

    .line 231
    .line 232
    invoke-virtual {p1, v1}, Lozm;->equals(Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    move-result p1

    .line 236
    if-nez p1, :cond_f

    .line 237
    .line 238
    iget-object p0, p0, Lpqb;->b:Lpqa;

    .line 239
    .line 240
    invoke-interface {p0}, Lpqa;->t()V

    .line 241
    .line 242
    .line 243
    :cond_f
    return v3

    .line 244
    nop

    .line 245
    :pswitch_data_0
    .packed-switch 0x13
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpqb;->e:Z

    .line 3
    .line 4
    return-void
.end method
