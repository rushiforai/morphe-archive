.class final Lqdc;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field final synthetic a:Lqdd;

.field final synthetic b:J


# direct methods
.method public constructor <init>(Lqdd;JLacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqdc;->a:Lqdd;

    .line 2
    .line 3
    iput-wide p2, p0, Lqdc;->b:J

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lqdc;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lqdc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    iget-object v1, v0, Lqdc;->a:Lqdd;

    .line 7
    .line 8
    iget-object v2, v1, Lqdd;->n:Lqcw;

    .line 9
    .line 10
    if-eqz v2, :cond_3

    .line 11
    .line 12
    iget-object v3, v1, Lqdd;->j:Lqdb;

    .line 13
    .line 14
    iget-wide v4, v1, Lqdd;->k:J

    .line 15
    .line 16
    invoke-interface {v2}, Lqcw;->a()J

    .line 17
    .line 18
    .line 19
    move-result-wide v6

    .line 20
    if-eqz v3, :cond_3

    .line 21
    .line 22
    const-wide/16 v8, 0x0

    .line 23
    .line 24
    cmp-long v2, v4, v8

    .line 25
    .line 26
    if-lez v2, :cond_3

    .line 27
    .line 28
    cmp-long v2, v6, v8

    .line 29
    .line 30
    if-ltz v2, :cond_3

    .line 31
    .line 32
    iget-wide v8, v0, Lqdc;->b:J

    .line 33
    .line 34
    const/16 v0, 0x14

    .line 35
    .line 36
    shr-long/2addr v4, v0

    .line 37
    const-wide/32 v10, 0x100000

    .line 38
    .line 39
    .line 40
    div-long v10, v8, v10

    .line 41
    .line 42
    cmp-long v2, v10, v4

    .line 43
    .line 44
    if-nez v2, :cond_3

    .line 45
    .line 46
    const-wide/16 v10, 0x64

    .line 47
    .line 48
    mul-long/2addr v10, v6

    .line 49
    const-wide/16 v12, 0x5a

    .line 50
    .line 51
    mul-long/2addr v8, v12

    .line 52
    cmp-long v2, v10, v8

    .line 53
    .line 54
    if-ltz v2, :cond_3

    .line 55
    .line 56
    shr-long/2addr v6, v0

    .line 57
    sget-object v0, Lrxm;->a:Ljava/lang/ThreadLocal;

    .line 58
    .line 59
    long-to-int v0, v6

    .line 60
    const-string v2, "MemoryBudget.overBudgetUsageMb"

    .line 61
    .line 62
    invoke-static {v2, v0}, Lcii;->x(Ljava/lang/String;I)V

    .line 63
    .line 64
    .line 65
    iget-object v9, v3, Lqdb;->a:Lqcr;

    .line 66
    .line 67
    invoke-static {v9}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    const-string v3, "MemoryBudget.exceeded."

    .line 75
    .line 76
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-static {v2}, Lqua;->i(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    iget-object v2, v1, Lqdd;->m:Ljava/util/EnumMap;

    .line 84
    .line 85
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 86
    .line 87
    .line 88
    move-result-wide v6

    .line 89
    invoke-interface {v2, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    if-nez v3, :cond_0

    .line 94
    .line 95
    new-instance v3, Lquc;

    .line 96
    .line 97
    const/4 v8, 0x0

    .line 98
    invoke-direct {v3, v8}, Lquc;-><init>([B)V

    .line 99
    .line 100
    .line 101
    invoke-interface {v2, v9, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    :cond_0
    check-cast v3, Lquc;

    .line 105
    .line 106
    iget-object v2, v3, Lquc;->b:Ljava/lang/Object;

    .line 107
    .line 108
    const/4 v15, 0x1

    .line 109
    if-eqz v2, :cond_1

    .line 110
    .line 111
    move-object v8, v2

    .line 112
    check-cast v8, Ljava/lang/Long;

    .line 113
    .line 114
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 115
    .line 116
    .line 117
    move-result-wide v10

    .line 118
    sub-long v10, v6, v10

    .line 119
    .line 120
    sget-object v8, Lqcs;->c:Lomh;

    .line 121
    .line 122
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v8

    .line 126
    check-cast v8, Ljava/lang/Number;

    .line 127
    .line 128
    invoke-virtual {v8}, Ljava/lang/Number;->longValue()J

    .line 129
    .line 130
    .line 131
    move-result-wide v12

    .line 132
    cmp-long v8, v10, v12

    .line 133
    .line 134
    if-gez v8, :cond_1

    .line 135
    .line 136
    iget v0, v3, Lquc;->a:I

    .line 137
    .line 138
    add-int/2addr v0, v15

    .line 139
    iput v0, v3, Lquc;->a:I

    .line 140
    .line 141
    goto :goto_1

    .line 142
    :cond_1
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 143
    .line 144
    .line 145
    move-result-object v8

    .line 146
    iput-object v8, v3, Lquc;->b:Ljava/lang/Object;

    .line 147
    .line 148
    const/4 v8, 0x0

    .line 149
    if-nez v2, :cond_2

    .line 150
    .line 151
    move v2, v15

    .line 152
    goto :goto_0

    .line 153
    :cond_2
    move v2, v8

    .line 154
    :goto_0
    iget v10, v3, Lquc;->a:I

    .line 155
    .line 156
    add-int/2addr v10, v15

    .line 157
    iput v8, v3, Lquc;->a:I

    .line 158
    .line 159
    iget-wide v11, v1, Lqdd;->l:J

    .line 160
    .line 161
    sub-long/2addr v6, v11

    .line 162
    sget-object v3, Lqdd;->a:Lxhg;

    .line 163
    .line 164
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    const/16 v11, 0x169

    .line 169
    .line 170
    const-string v12, "MemoryBudgetModule.kt"

    .line 171
    .line 172
    const-string v13, "com/google/android/libraries/inputmethod/memory/budget/MemoryBudgetModule"

    .line 173
    .line 174
    const-string v14, "onOverBudget"

    .line 175
    .line 176
    invoke-interface {v3, v13, v14, v11, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 177
    .line 178
    .line 179
    move-result-object v3

    .line 180
    check-cast v3, Lxhd;

    .line 181
    .line 182
    iget-boolean v11, v1, Lqdd;->e:Z

    .line 183
    .line 184
    long-to-int v4, v4

    .line 185
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 186
    .line 187
    .line 188
    move-result-object v5

    .line 189
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 190
    .line 191
    .line 192
    move-result-object v4

    .line 193
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 194
    .line 195
    .line 196
    move-result-object v11

    .line 197
    iget-object v14, v1, Lqdd;->h:Ljava/util/EnumMap;

    .line 198
    .line 199
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 200
    .line 201
    .line 202
    move-result-object v12

    .line 203
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 204
    .line 205
    .line 206
    move-result-object v13

    .line 207
    const-string v7, "Process exceeded memory budget: isTrain=%b, feature=%s, budgetMb=%d, usageMb=%d, budgetAgeMs=%d, callbackCount=%d, activeFeatureCounts=%s"

    .line 208
    .line 209
    move-object v6, v3

    .line 210
    move-object v10, v4

    .line 211
    move v0, v8

    .line 212
    move-object v8, v5

    .line 213
    invoke-interface/range {v6 .. v14}, Lxhd;->S(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    const/4 v3, 0x6

    .line 217
    new-array v3, v3, [Ljava/lang/Object;

    .line 218
    .line 219
    aput-object v10, v3, v15

    .line 220
    .line 221
    const/4 v4, 0x2

    .line 222
    aput-object v11, v3, v4

    .line 223
    .line 224
    const/4 v4, 0x3

    .line 225
    aput-object v12, v3, v4

    .line 226
    .line 227
    const/4 v4, 0x4

    .line 228
    aput-object v13, v3, v4

    .line 229
    .line 230
    iget-object v1, v1, Lqdd;->b:Lqhw;

    .line 231
    .line 232
    sget-object v4, Lqcz;->b:Lqcz;

    .line 233
    .line 234
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 235
    .line 236
    .line 237
    move-result-object v2

    .line 238
    aput-object v9, v3, v0

    .line 239
    .line 240
    const/4 v0, 0x5

    .line 241
    aput-object v2, v3, v0

    .line 242
    .line 243
    invoke-interface {v1, v4, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 244
    .line 245
    .line 246
    :cond_3
    :goto_1
    sget-object v0, Lactx;->a:Lactx;

    .line 247
    .line 248
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance p1, Lqdc;

    .line 2
    .line 3
    iget-object v0, p0, Lqdc;->a:Lqdd;

    .line 4
    .line 5
    iget-wide v1, p0, Lqdc;->b:J

    .line 6
    .line 7
    invoke-direct {p1, v0, v1, v2, p2}, Lqdc;-><init>(Lqdd;JLacvx;)V

    .line 8
    .line 9
    .line 10
    return-object p1
.end method
