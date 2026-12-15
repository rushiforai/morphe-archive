.class public final synthetic Lmud;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lgba;ZLadxy;Lgct;I)V
    .locals 0

    .line 1
    iput p5, p0, Lmud;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmud;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Lmud;->a:Z

    .line 9
    .line 10
    iput-object p3, p0, Lmud;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lmud;->d:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lmuf;Lmvd;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZI)V
    .locals 0

    .line 15
    iput p5, p0, Lmud;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmud;->b:Ljava/lang/Object;

    iput-object p2, p0, Lmud;->c:Ljava/lang/Object;

    iput-object p3, p0, Lmud;->d:Ljava/lang/Object;

    iput-boolean p4, p0, Lmud;->a:Z

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget v0, p0, Lmud;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget-boolean v0, p0, Lmud;->a:Z

    .line 6
    .line 7
    iget-object v1, p0, Lmud;->b:Ljava/lang/Object;

    .line 8
    .line 9
    move-object v2, v1

    .line 10
    check-cast v2, Lgba;

    .line 11
    .line 12
    iget-object v2, v2, Lgba;->o:Ljava/lang/Object;

    .line 13
    .line 14
    monitor-enter v2

    .line 15
    const/4 v3, 0x1

    .line 16
    const/4 v4, 0x0

    .line 17
    if-nez v0, :cond_1

    .line 18
    .line 19
    :try_start_0
    move-object p0, v1

    .line 20
    check-cast p0, Lgba;

    .line 21
    .line 22
    iget-boolean p0, p0, Lgba;->p:Z

    .line 23
    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    move-object p0, v1

    .line 27
    check-cast p0, Lgba;

    .line 28
    .line 29
    iget-object p0, p0, Lgba;->h:Lqhw;

    .line 30
    .line 31
    sget-object v0, Lgbi;->D:Lgbi;

    .line 32
    .line 33
    new-array v3, v3, [Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v5, Lzib;->g:Lzib;

    .line 36
    .line 37
    aput-object v5, v3, v4

    .line 38
    .line 39
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    move-object p0, v1

    .line 43
    check-cast p0, Lgba;

    .line 44
    .line 45
    iput-boolean v4, p0, Lgba;->p:Z

    .line 46
    .line 47
    check-cast v1, Lgba;

    .line 48
    .line 49
    iget-object p0, v1, Lgba;->q:Ljava/util/List;

    .line 50
    .line 51
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 52
    .line 53
    .line 54
    monitor-exit v2

    .line 55
    return-void

    .line 56
    :cond_1
    move-object v0, v1

    .line 57
    check-cast v0, Lgba;

    .line 58
    .line 59
    iget-boolean v0, v0, Lgba;->p:Z

    .line 60
    .line 61
    if-nez v0, :cond_2

    .line 62
    .line 63
    monitor-exit v2

    .line 64
    return-void

    .line 65
    :cond_2
    move-object v0, v1

    .line 66
    check-cast v0, Lgba;

    .line 67
    .line 68
    iget-object v0, v0, Lgba;->h:Lqhw;

    .line 69
    .line 70
    sget-object v5, Lgbi;->D:Lgbi;

    .line 71
    .line 72
    new-array v3, v3, [Ljava/lang/Object;

    .line 73
    .line 74
    sget-object v6, Lzib;->k:Lzib;

    .line 75
    .line 76
    aput-object v6, v3, v4

    .line 77
    .line 78
    invoke-interface {v0, v5, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    move-object v0, v1

    .line 82
    check-cast v0, Lgba;

    .line 83
    .line 84
    iget-object v0, v0, Lgba;->i:Lgcs;

    .line 85
    .line 86
    move-object v3, v1

    .line 87
    check-cast v3, Lgba;

    .line 88
    .line 89
    iget-object v3, v3, Lgba;->q:Ljava/util/List;

    .line 90
    .line 91
    const-string v5, "LmManager.java"

    .line 92
    .line 93
    sget-object v6, Lgcs;->a:Lxhg;

    .line 94
    .line 95
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    check-cast v6, Lxhd;

    .line 100
    .line 101
    const-string v7, "com/google/android/apps/inputmethod/libs/delight5/LmManager"

    .line 102
    .line 103
    const-string v8, "deleteLanguageModel"

    .line 104
    .line 105
    const/16 v9, 0x6f

    .line 106
    .line 107
    invoke-interface {v6, v7, v8, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    check-cast v5, Lxhd;

    .line 112
    .line 113
    const-string v6, "deleteLanguageModel(): %s"

    .line 114
    .line 115
    invoke-interface {v5, v6, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    iget-object v0, v0, Lgcs;->c:Lqbo;

    .line 119
    .line 120
    invoke-virtual {v0}, Lqbo;->l()V

    .line 121
    .line 122
    .line 123
    check-cast v1, Lgba;

    .line 124
    .line 125
    iput-boolean v4, v1, Lgba;->p:Z

    .line 126
    .line 127
    new-instance v0, Ljava/util/ArrayList;

    .line 128
    .line 129
    invoke-direct {v0, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 130
    .line 131
    .line 132
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 133
    .line 134
    .line 135
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 136
    iget-object p0, p0, Lmud;->c:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p0, Ladxy;

    .line 139
    .line 140
    iget-object p0, p0, Ladxy;->a:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 143
    .line 144
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->s:Lwyx;

    .line 145
    .line 146
    invoke-interface {v0, v1}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    if-nez v1, :cond_3

    .line 151
    .line 152
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 153
    .line 154
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    check-cast v1, Lxhd;

    .line 159
    .line 160
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator$LanguageModelReloader"

    .line 161
    .line 162
    const-string v3, "reloadLanguageModels"

    .line 163
    .line 164
    const/16 v4, 0x64b

    .line 165
    .line 166
    const-string v5, "Delight5Facilitator.java"

    .line 167
    .line 168
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    check-cast v1, Lxhd;

    .line 173
    .line 174
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->s:Lwyx;

    .line 175
    .line 176
    const-string v2, "Skip reload because locales mismatch. Reload locales: %s, current locales: %s"

    .line 177
    .line 178
    invoke-interface {v1, v2, v0, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    goto :goto_1

    .line 182
    :cond_3
    invoke-virtual {p0, v0, v4, v4}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->j(Ljava/util/List;ZZ)Lorm;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->i(Lorm;)Lorm;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    const-string v0, "Delight5ReloadLanguageModels-initializeDecoderWhenDone"

    .line 191
    .line 192
    invoke-static {p0, v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->s(Lycb;Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    goto :goto_1

    .line 196
    :goto_0
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 197
    throw p0

    .line 198
    :catchall_0
    move-exception p0

    .line 199
    goto :goto_0

    .line 200
    :cond_4
    iget-object v0, p0, Lmud;->d:Ljava/lang/Object;

    .line 201
    .line 202
    iget-object v1, p0, Lmud;->c:Ljava/lang/Object;

    .line 203
    .line 204
    if-eqz v1, :cond_5

    .line 205
    .line 206
    iget-boolean v2, p0, Lmud;->a:Z

    .line 207
    .line 208
    check-cast v1, Lmvd;

    .line 209
    .line 210
    move-object v3, v0

    .line 211
    check-cast v3, Landroid/view/View;

    .line 212
    .line 213
    invoke-virtual {v1, v3, v2}, Lmvd;->k(Landroid/view/View;Z)V

    .line 214
    .line 215
    .line 216
    :cond_5
    iget-object p0, p0, Lmud;->b:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast p0, Lmuf;

    .line 219
    .line 220
    iget-object p0, p0, Lmuf;->f:Lmvd;

    .line 221
    .line 222
    if-nez p0, :cond_6

    .line 223
    .line 224
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 225
    .line 226
    const/4 p0, 0x0

    .line 227
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 228
    .line 229
    .line 230
    :cond_6
    :goto_1
    return-void
.end method
