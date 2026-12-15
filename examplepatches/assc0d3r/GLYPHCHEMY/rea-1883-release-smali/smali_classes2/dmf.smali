.class public final Ldmf;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:J

.field public final b:Ldok;

.field public final c:Ljava/util/UUID;

.field public d:Landroid/content/Context;

.field public e:Landroid/service/personalcontext/embedded/InsightSurfaceClient;

.field public f:Landroid/service/personalcontext/embedded/InsightSurfaceSession;

.field public g:Ldlr;

.field public h:Ladby;


# direct methods
.method public constructor <init>(JLdok;Ljava/util/UUID;)V
    .locals 1

    .line 1
    const-string v0, "embeddedSessionUuid"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-wide p1, p0, Ldmf;->a:J

    .line 10
    .line 11
    iput-object p3, p0, Ldmf;->b:Ldok;

    .line 12
    .line 13
    iput-object p4, p0, Ldmf;->c:Ljava/util/UUID;

    .line 14
    .line 15
    return-void
.end method

.method public static final e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p2}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->hasUpdate(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-interface {p3}, Lacxh;->a()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-interface {p1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Ldlr;Lacvx;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v3, p0

    .line 2
    .line 3
    move-object/from16 v4, p1

    .line 4
    .line 5
    move-object/from16 v0, p2

    .line 6
    .line 7
    instance-of v1, v0, Ldlw;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    move-object v1, v0

    .line 12
    check-cast v1, Ldlw;

    .line 13
    .line 14
    iget v2, v1, Ldlw;->c:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v2, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v2, v5

    .line 23
    iput v2, v1, Ldlw;->c:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v1, Ldlw;

    .line 27
    .line 28
    invoke-direct {v1, v3, v0}, Ldlw;-><init>(Ldmf;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    move-object v7, v1

    .line 32
    iget-object v0, v7, Ldlw;->a:Ljava/lang/Object;

    .line 33
    .line 34
    sget-object v8, Lacwf;->a:Lacwf;

    .line 35
    .line 36
    iget v1, v7, Ldlw;->c:I

    .line 37
    .line 38
    const-string v10, "AceEmbeddedSessionImpl"

    .line 39
    .line 40
    const/4 v11, 0x1

    .line 41
    if-eqz v1, :cond_2

    .line 42
    .line 43
    if-ne v1, v11, :cond_1

    .line 44
    .line 45
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto/16 :goto_4

    .line 49
    .line 50
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 51
    .line 52
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 53
    .line 54
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw v0

    .line 58
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    const-string v0, "Client-lib update("

    .line 62
    .line 63
    const-string v1, ") [AceEmbeddedLifecycle]"

    .line 64
    .line 65
    invoke-static {v4, v0, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-static {v10, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 70
    .line 71
    .line 72
    invoke-virtual {v3}, Ldmf;->d()V

    .line 73
    .line 74
    .line 75
    iget-object v5, v3, Ldmf;->g:Ldlr;

    .line 76
    .line 77
    invoke-static {v4, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_3

    .line 82
    .line 83
    const-string v0, "Client-lib update skipped (no changes) [AceEmbeddedLifecycle]"

    .line 84
    .line 85
    invoke-static {v10, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 86
    .line 87
    .line 88
    sget-object v8, Lactx;->a:Lactx;

    .line 89
    .line 90
    return-object v8

    .line 91
    :cond_3
    iput-object v4, v3, Ldmf;->g:Ldlr;

    .line 92
    .line 93
    new-instance v0, Ladby;

    .line 94
    .line 95
    invoke-direct {v0}, Ladby;-><init>()V

    .line 96
    .line 97
    .line 98
    iput-object v0, v3, Ldmf;->h:Ladby;

    .line 99
    .line 100
    iget-object v0, v4, Ldlr;->a:Ljava/util/Set;

    .line 101
    .line 102
    if-eqz v5, :cond_4

    .line 103
    .line 104
    iget-object v1, v5, Ldlr;->a:Ljava/util/Set;

    .line 105
    .line 106
    goto :goto_1

    .line 107
    :cond_4
    const/4 v1, 0x0

    .line 108
    :goto_1
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    xor-int/lit8 v1, v0, 0x1

    .line 113
    .line 114
    if-eqz v5, :cond_6

    .line 115
    .line 116
    invoke-static {}, La;->ae()I

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    const v2, 0x387522

    .line 121
    .line 122
    .line 123
    if-lt v0, v2, :cond_5

    .line 124
    .line 125
    iget-object v0, v4, Ldlr;->i:Landroid/os/Bundle;

    .line 126
    .line 127
    goto :goto_2

    .line 128
    :cond_5
    iget-object v0, v5, Ldlr;->i:Landroid/os/Bundle;

    .line 129
    .line 130
    :goto_2
    iget-object v13, v5, Ldlr;->a:Ljava/util/Set;

    .line 131
    .line 132
    iget v14, v4, Ldlr;->b:I

    .line 133
    .line 134
    iget v15, v4, Ldlr;->c:I

    .line 135
    .line 136
    iget-object v2, v4, Ldlr;->d:Landroid/graphics/Color;

    .line 137
    .line 138
    iget v6, v4, Ldlr;->e:I

    .line 139
    .line 140
    iget-boolean v12, v4, Ldlr;->f:Z

    .line 141
    .line 142
    iget-boolean v9, v4, Ldlr;->g:Z

    .line 143
    .line 144
    iget v11, v4, Ldlr;->h:I

    .line 145
    .line 146
    move/from16 v23, v1

    .line 147
    .line 148
    iget-object v1, v4, Ldlr;->j:Landroid/content/res/Configuration;

    .line 149
    .line 150
    move-object/from16 v22, v1

    .line 151
    .line 152
    const-string v1, "hints"

    .line 153
    .line 154
    invoke-static {v13, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    const-string v1, "backgroundColor"

    .line 158
    .line 159
    invoke-static {v2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    const-string v1, "extras"

    .line 163
    .line 164
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    move/from16 v18, v12

    .line 168
    .line 169
    new-instance v12, Ldlr;

    .line 170
    .line 171
    move-object/from16 v21, v0

    .line 172
    .line 173
    move-object/from16 v16, v2

    .line 174
    .line 175
    move/from16 v17, v6

    .line 176
    .line 177
    move/from16 v19, v9

    .line 178
    .line 179
    move/from16 v20, v11

    .line 180
    .line 181
    invoke-direct/range {v12 .. v22}, Ldlr;-><init>(Ljava/util/Set;IILandroid/graphics/Color;IZZILandroid/os/Bundle;Landroid/content/res/Configuration;)V

    .line 182
    .line 183
    .line 184
    invoke-static {v12, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 185
    .line 186
    .line 187
    move-result v0

    .line 188
    if-eqz v0, :cond_7

    .line 189
    .line 190
    const/4 v0, 0x0

    .line 191
    move v2, v0

    .line 192
    goto :goto_3

    .line 193
    :cond_6
    move/from16 v23, v1

    .line 194
    .line 195
    :cond_7
    const/4 v2, 0x1

    .line 196
    :goto_3
    iget-wide v11, v3, Ldmf;->a:J

    .line 197
    .line 198
    new-instance v0, Ldlz;

    .line 199
    .line 200
    const/4 v6, 0x0

    .line 201
    move/from16 v1, v23

    .line 202
    .line 203
    invoke-direct/range {v0 .. v6}, Ldlz;-><init>(ZZLdmf;Ldlr;Ldlr;Lacvx;)V

    .line 204
    .line 205
    .line 206
    const/4 v1, 0x1

    .line 207
    iput v1, v7, Ldlw;->c:I

    .line 208
    .line 209
    invoke-static {v11, v12, v0, v7}, Lzyx;->h(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    if-eq v0, v8, :cond_9

    .line 214
    .line 215
    :goto_4
    check-cast v0, Lactx;

    .line 216
    .line 217
    if-eqz v0, :cond_8

    .line 218
    .line 219
    const-string v0, "Client-lib update() completed successfully [AceEmbeddedLifecycle]"

    .line 220
    .line 221
    invoke-static {v10, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 222
    .line 223
    .line 224
    goto :goto_5

    .line 225
    :cond_8
    const-string v0, "Client-lib update() timed out [AceEmbeddedLifecycle]"

    .line 226
    .line 227
    invoke-static {v10, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 228
    .line 229
    .line 230
    :goto_5
    const/4 v0, 0x0

    .line 231
    iput-object v0, v3, Ldmf;->h:Ladby;

    .line 232
    .line 233
    sget-object v8, Lactx;->a:Lactx;

    .line 234
    .line 235
    :cond_9
    return-object v8
.end method

.method public final b(Landroid/content/Context;Ldlr;Lacxs;Lacxs;Lacxx;Lacvx;)Ljava/lang/Object;
    .locals 12

    .line 1
    move-object/from16 v0, p6

    .line 2
    .line 3
    instance-of v1, v0, Ldmb;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v1, v0

    .line 8
    check-cast v1, Ldmb;

    .line 9
    .line 10
    iget v2, v1, Ldmb;->c:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v1, Ldmb;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v1, Ldmb;

    .line 23
    .line 24
    invoke-direct {v1, p0, v0}, Ldmb;-><init>(Ldmf;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    iget-object v0, v1, Ldmb;->a:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v10, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    iget v2, v1, Ldmb;->c:I

    .line 32
    .line 33
    const/4 v11, 0x1

    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    if-eq v2, v11, :cond_1

    .line 37
    .line 38
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 39
    .line 40
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 41
    .line 42
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw v0

    .line 46
    :cond_1
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    new-instance v2, Ldme;

    .line 54
    .line 55
    const/4 v9, 0x0

    .line 56
    move-object v4, p0

    .line 57
    move-object v5, p1

    .line 58
    move-object v3, p2

    .line 59
    move-object v8, p3

    .line 60
    move-object/from16 v7, p4

    .line 61
    .line 62
    move-object/from16 v6, p5

    .line 63
    .line 64
    invoke-direct/range {v2 .. v9}, Ldme;-><init>(Ldlr;Ldmf;Landroid/content/Context;Lacxx;Lacxs;Lacxs;Lacvx;)V

    .line 65
    .line 66
    .line 67
    iput v11, v1, Ldmb;->c:I

    .line 68
    .line 69
    invoke-static {v2, v1}, Ladcl;->f(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    if-ne v0, v10, :cond_3

    .line 74
    .line 75
    return-object v10

    .line 76
    :cond_3
    :goto_1
    new-instance v0, Lactg;

    .line 77
    .line 78
    invoke-direct {v0}, Lactg;-><init>()V

    .line 79
    .line 80
    .line 81
    throw v0
.end method

.method public final c(Ldlr;)Ljava/util/Set;
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p1, p1, Ldlr;->a:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    move-object v2, v1

    .line 23
    check-cast v2, Landroid/service/personalcontext/hint/ContextHint;

    .line 24
    .line 25
    invoke-static {v2}, Lfhf;->ae(Landroid/service/personalcontext/hint/ContextHint;)Ldop;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    instance-of v2, v2, Ldro;

    .line 30
    .line 31
    if-nez v2, :cond_0

    .line 32
    .line 33
    invoke-interface {v0, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    :cond_0
    goto :goto_0

    .line 37
    :cond_1
    invoke-static {v0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    iget-object p0, p0, Ldmf;->c:Ljava/util/UUID;

    .line 42
    .line 43
    new-instance v0, Ldro;

    .line 44
    .line 45
    invoke-direct {v0, p0}, Ldro;-><init>(Ljava/util/UUID;)V

    .line 46
    .line 47
    .line 48
    invoke-static {v0}, Lfhf;->ad(Ldop;)Landroid/service/personalcontext/hint/ContextHint;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-static {p1, p0}, Lzws;->X(Ljava/util/Set;Ljava/lang/Object;)Ljava/util/Set;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Ldmf;->d:Landroid/content/Context;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "_context"

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    invoke-static {v2}, Lacyo;->j(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    move-object v0, v1

    .line 12
    :cond_0
    const-class v3, Landroid/service/personalcontext/PersonalContextManager;

    .line 13
    .line 14
    invoke-virtual {v0, v3}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Landroid/service/personalcontext/PersonalContextManager;

    .line 19
    .line 20
    iget-object p0, p0, Ldmf;->d:Landroid/content/Context;

    .line 21
    .line 22
    if-nez p0, :cond_1

    .line 23
    .line 24
    invoke-static {v2}, Lacyo;->j(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    move-object v1, p0

    .line 29
    :goto_0
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-virtual {v0}, Landroid/service/personalcontext/PersonalContextManager;->isEnabled()Z

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    if-eqz v1, :cond_3

    .line 38
    .line 39
    invoke-virtual {v0, p0}, Landroid/service/personalcontext/PersonalContextManager;->isPersonalContextModeEnabled(Ljava/lang/String;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-eqz v0, :cond_2

    .line 44
    .line 45
    return-void

    .line 46
    :cond_2
    const-string v0, "PersonalContextManager.isPersonalContextModeEnabled("

    .line 47
    .line 48
    const-string v1, ") check failed"

    .line 49
    .line 50
    invoke-static {p0, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 55
    .line 56
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw v0

    .line 60
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 61
    .line 62
    const-string v0, "PersonalContextManager.isEnabled check failed"

    .line 63
    .line 64
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw p0
.end method
