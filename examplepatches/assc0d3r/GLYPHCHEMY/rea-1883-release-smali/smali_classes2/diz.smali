.class public final Ldiz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldjx;


# static fields
.field public static final a:Ldiz;

.field private static final b:Lgna;


# direct methods
.method static constructor <clinit>()V
    .locals 13

    .line 1
    new-instance v0, Ldiz;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ldiz;->a:Ldiz;

    .line 7
    .line 8
    const-string v11, "ps"

    .line 9
    .line 10
    const-string v12, "sz"

    .line 11
    .line 12
    const-string v0, "t"

    .line 13
    .line 14
    const-string v1, "f"

    .line 15
    .line 16
    const-string v2, "s"

    .line 17
    .line 18
    const-string v3, "j"

    .line 19
    .line 20
    const-string v4, "tr"

    .line 21
    .line 22
    const-string v5, "lh"

    .line 23
    .line 24
    const-string v6, "ls"

    .line 25
    .line 26
    const-string v7, "fc"

    .line 27
    .line 28
    const-string v8, "sc"

    .line 29
    .line 30
    const-string v9, "sw"

    .line 31
    .line 32
    const-string v10, "of"

    .line 33
    .line 34
    filled-new-array/range {v0 .. v12}, [Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Ldiz;->b:Lgna;

    .line 43
    .line 44
    return-void
.end method


# virtual methods
.method public final synthetic a(Ldka;F)Ljava/lang/Object;
    .locals 19

    .line 1
    invoke-virtual/range {p1 .. p1}, Ldka;->h()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x0

    .line 8
    move-object v6, v0

    .line 9
    move-object v7, v6

    .line 10
    move-object/from16 v17, v7

    .line 11
    .line 12
    move-object/from16 v18, v17

    .line 13
    .line 14
    move/from16 v16, v1

    .line 15
    .line 16
    move v8, v2

    .line 17
    move v11, v8

    .line 18
    move v12, v11

    .line 19
    move v15, v12

    .line 20
    move v10, v3

    .line 21
    move v13, v10

    .line 22
    move v14, v13

    .line 23
    const/4 v9, 0x3

    .line 24
    :goto_0
    invoke-virtual/range {p1 .. p1}, Ldka;->n()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    sget-object v0, Ldiz;->b:Lgna;

    .line 31
    .line 32
    move-object/from16 v1, p1

    .line 33
    .line 34
    invoke-virtual {v1, v0}, Ldka;->q(Lgna;)I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    packed-switch v0, :pswitch_data_0

    .line 39
    .line 40
    .line 41
    invoke-virtual {v1}, Ldka;->l()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v1}, Ldka;->m()V

    .line 45
    .line 46
    .line 47
    goto/16 :goto_1

    .line 48
    .line 49
    :pswitch_0
    invoke-virtual {v1}, Ldka;->g()V

    .line 50
    .line 51
    .line 52
    new-instance v0, Landroid/graphics/PointF;

    .line 53
    .line 54
    invoke-virtual {v1}, Ldka;->a()D

    .line 55
    .line 56
    .line 57
    move-result-wide v2

    .line 58
    double-to-float v2, v2

    .line 59
    mul-float v2, v2, p2

    .line 60
    .line 61
    invoke-virtual {v1}, Ldka;->a()D

    .line 62
    .line 63
    .line 64
    move-result-wide v4

    .line 65
    double-to-float v3, v4

    .line 66
    mul-float v3, v3, p2

    .line 67
    .line 68
    invoke-direct {v0, v2, v3}, Landroid/graphics/PointF;-><init>(FF)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v1}, Ldka;->i()V

    .line 72
    .line 73
    .line 74
    move-object/from16 v18, v0

    .line 75
    .line 76
    goto/16 :goto_1

    .line 77
    .line 78
    :pswitch_1
    invoke-virtual {v1}, Ldka;->g()V

    .line 79
    .line 80
    .line 81
    new-instance v0, Landroid/graphics/PointF;

    .line 82
    .line 83
    invoke-virtual {v1}, Ldka;->a()D

    .line 84
    .line 85
    .line 86
    move-result-wide v2

    .line 87
    double-to-float v2, v2

    .line 88
    mul-float v2, v2, p2

    .line 89
    .line 90
    invoke-virtual {v1}, Ldka;->a()D

    .line 91
    .line 92
    .line 93
    move-result-wide v3

    .line 94
    double-to-float v3, v3

    .line 95
    mul-float v3, v3, p2

    .line 96
    .line 97
    invoke-direct {v0, v2, v3}, Landroid/graphics/PointF;-><init>(FF)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v1}, Ldka;->i()V

    .line 101
    .line 102
    .line 103
    move-object/from16 v17, v0

    .line 104
    .line 105
    goto/16 :goto_1

    .line 106
    .line 107
    :pswitch_2
    invoke-virtual {v1}, Ldka;->o()Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    move/from16 v16, v0

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :pswitch_3
    invoke-virtual {v1}, Ldka;->a()D

    .line 115
    .line 116
    .line 117
    move-result-wide v2

    .line 118
    double-to-float v0, v2

    .line 119
    move v15, v0

    .line 120
    goto :goto_1

    .line 121
    :pswitch_4
    invoke-static {v1}, Ldjh;->b(Ldka;)I

    .line 122
    .line 123
    .line 124
    move-result v0

    .line 125
    move v14, v0

    .line 126
    goto :goto_1

    .line 127
    :pswitch_5
    invoke-static {v1}, Ldjh;->b(Ldka;)I

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    move v13, v0

    .line 132
    goto :goto_1

    .line 133
    :pswitch_6
    invoke-virtual {v1}, Ldka;->a()D

    .line 134
    .line 135
    .line 136
    move-result-wide v2

    .line 137
    double-to-float v0, v2

    .line 138
    move v12, v0

    .line 139
    goto :goto_1

    .line 140
    :pswitch_7
    invoke-virtual {v1}, Ldka;->a()D

    .line 141
    .line 142
    .line 143
    move-result-wide v2

    .line 144
    double-to-float v0, v2

    .line 145
    move v11, v0

    .line 146
    goto :goto_1

    .line 147
    :pswitch_8
    invoke-virtual {v1}, Ldka;->b()I

    .line 148
    .line 149
    .line 150
    move-result v0

    .line 151
    move v10, v0

    .line 152
    goto :goto_1

    .line 153
    :pswitch_9
    invoke-virtual {v1}, Ldka;->b()I

    .line 154
    .line 155
    .line 156
    move-result v0

    .line 157
    const/4 v2, 0x2

    .line 158
    if-gt v0, v2, :cond_0

    .line 159
    .line 160
    if-ltz v0, :cond_0

    .line 161
    .line 162
    invoke-static {}, Laakf;->o()[I

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    aget v9, v2, v0

    .line 167
    .line 168
    goto :goto_1

    .line 169
    :cond_0
    const/4 v9, 0x3

    .line 170
    goto :goto_1

    .line 171
    :pswitch_a
    invoke-virtual {v1}, Ldka;->a()D

    .line 172
    .line 173
    .line 174
    move-result-wide v2

    .line 175
    double-to-float v0, v2

    .line 176
    move v8, v0

    .line 177
    goto :goto_1

    .line 178
    :pswitch_b
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    move-object v7, v0

    .line 183
    goto :goto_1

    .line 184
    :pswitch_c
    invoke-virtual {v1}, Ldka;->f()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    move-object v6, v0

    .line 189
    :goto_1
    goto/16 :goto_0

    .line 190
    .line 191
    :cond_1
    move-object/from16 v1, p1

    .line 192
    .line 193
    invoke-virtual {v1}, Ldka;->j()V

    .line 194
    .line 195
    .line 196
    new-instance v5, Ldgt;

    .line 197
    .line 198
    invoke-direct/range {v5 .. v18}, Ldgt;-><init>(Ljava/lang/String;Ljava/lang/String;FIIFFIIFZLandroid/graphics/PointF;Landroid/graphics/PointF;)V

    .line 199
    .line 200
    .line 201
    return-object v5

    .line 202
    nop

    .line 203
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
