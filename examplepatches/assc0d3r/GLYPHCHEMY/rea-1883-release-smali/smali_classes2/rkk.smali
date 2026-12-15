.class public final synthetic Lrkk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Liaq;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Lrkk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrkk;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Lrkk;->a:Z

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(ZLjava/lang/Runnable;I)V
    .locals 0

    .line 11
    iput p3, p0, Lrkk;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-boolean p1, p0, Lrkk;->a:Z

    iput-object p2, p0, Lrkk;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 9

    .line 1
    iget p1, p0, Lrkk;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_a

    .line 4
    .line 5
    iget-object p1, p0, Lrkk;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iget-boolean p0, p0, Lrkk;->a:Z

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    if-eqz p0, :cond_2

    .line 11
    .line 12
    check-cast p1, Liaq;

    .line 13
    .line 14
    invoke-virtual {p1}, Liaq;->a()Liay;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    iget-boolean v0, p0, Liay;->d:Z

    .line 21
    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    sget-object v0, Lian;->e:Lian;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object v0, Lian;->f:Lian;

    .line 28
    .line 29
    :goto_0
    iget-boolean v1, p0, Liay;->e:Z

    .line 30
    .line 31
    iget-object p0, p0, Liay;->g:Lxtv;

    .line 32
    .line 33
    invoke-virtual {p1, v0, v1, p0}, Liaq;->D(Lian;ZLxtv;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_1
    sget-object p0, Lian;->e:Lian;

    .line 38
    .line 39
    sget-object v1, Lxtv;->b:Lxtv;

    .line 40
    .line 41
    invoke-virtual {p1, p0, v0, v1}, Liaq;->D(Lian;ZLxtv;)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :cond_2
    check-cast p1, Liaq;

    .line 46
    .line 47
    iget-object p0, p1, Liaq;->r:Lpgo;

    .line 48
    .line 49
    const/4 v1, 0x1

    .line 50
    if-eqz p0, :cond_3

    .line 51
    .line 52
    iget-object p0, p0, Lpgo;->b:Ljava/lang/CharSequence;

    .line 53
    .line 54
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-nez p0, :cond_3

    .line 59
    .line 60
    move p0, v1

    .line 61
    goto :goto_1

    .line 62
    :cond_3
    move p0, v0

    .line 63
    :goto_1
    iget-boolean v2, p1, Liaq;->L:Z

    .line 64
    .line 65
    if-eqz v2, :cond_4

    .line 66
    .line 67
    iget-object v2, p1, Liaq;->ac:Lhzh;

    .line 68
    .line 69
    if-eqz v2, :cond_4

    .line 70
    .line 71
    iget-object v2, v2, Lhzh;->o:Lxrt;

    .line 72
    .line 73
    sget-object v3, Lxrt;->b:Lxrt;

    .line 74
    .line 75
    if-ne v2, v3, :cond_4

    .line 76
    .line 77
    move v2, v1

    .line 78
    goto :goto_2

    .line 79
    :cond_4
    move v2, v0

    .line 80
    :goto_2
    if-nez p0, :cond_9

    .line 81
    .line 82
    if-nez v2, :cond_9

    .line 83
    .line 84
    iget-object p0, p1, Liaq;->D:Lian;

    .line 85
    .line 86
    sget-object v2, Lian;->b:Lian;

    .line 87
    .line 88
    if-eq p0, v2, :cond_5

    .line 89
    .line 90
    sget-object v2, Lian;->e:Lian;

    .line 91
    .line 92
    if-eq p0, v2, :cond_5

    .line 93
    .line 94
    sget-object v2, Lian;->f:Lian;

    .line 95
    .line 96
    if-eq p0, v2, :cond_5

    .line 97
    .line 98
    iget-object p0, p1, Liaq;->W:Lycb;

    .line 99
    .line 100
    if-eqz p0, :cond_8

    .line 101
    .line 102
    :cond_5
    iget-boolean p0, p1, Liaq;->E:Z

    .line 103
    .line 104
    if-eqz p0, :cond_8

    .line 105
    .line 106
    iget-object p0, p1, Liaq;->W:Lycb;

    .line 107
    .line 108
    invoke-static {p0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 109
    .line 110
    .line 111
    const/4 p0, 0x0

    .line 112
    iput-object p0, p1, Liaq;->W:Lycb;

    .line 113
    .line 114
    iget-object v2, p1, Liaq;->X:Lycb;

    .line 115
    .line 116
    invoke-static {v2}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 117
    .line 118
    .line 119
    iput-object p0, p1, Liaq;->X:Lycb;

    .line 120
    .line 121
    iget-object v2, p1, Liaq;->w:Libd;

    .line 122
    .line 123
    if-eqz v2, :cond_6

    .line 124
    .line 125
    invoke-virtual {v2}, Libd;->A()V

    .line 126
    .line 127
    .line 128
    :cond_6
    iput-object p0, p1, Liaq;->H:Ljava/lang/Integer;

    .line 129
    .line 130
    invoke-virtual {p1}, Liaq;->j()V

    .line 131
    .line 132
    .line 133
    sget-object v2, Lian;->d:Lian;

    .line 134
    .line 135
    invoke-virtual {p1, v2, v0, p0}, Liaq;->D(Lian;ZLxtv;)V

    .line 136
    .line 137
    .line 138
    iget-object v2, p1, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 139
    .line 140
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->o()V

    .line 141
    .line 142
    .line 143
    iget-object v2, p1, Liaq;->G:Lwyx;

    .line 144
    .line 145
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 146
    .line 147
    .line 148
    move-result v2

    .line 149
    if-nez v2, :cond_7

    .line 150
    .line 151
    iget-object v2, p1, Liaq;->G:Lwyx;

    .line 152
    .line 153
    invoke-virtual {v2, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    check-cast v2, Lovd;

    .line 158
    .line 159
    iget-boolean v2, v2, Lovd;->d:Z

    .line 160
    .line 161
    if-eqz v2, :cond_7

    .line 162
    .line 163
    move v2, v1

    .line 164
    goto :goto_3

    .line 165
    :cond_7
    move v2, v0

    .line 166
    :goto_3
    iget-object v3, p1, Liaq;->f:Lqhw;

    .line 167
    .line 168
    sget-object v4, Louz;->k:Louz;

    .line 169
    .line 170
    iget-object v5, p1, Liaq;->G:Lwyx;

    .line 171
    .line 172
    invoke-virtual {p1}, Liaq;->b()Lrmc;

    .line 173
    .line 174
    .line 175
    move-result-object v6

    .line 176
    const/4 v7, 0x6

    .line 177
    new-array v7, v7, [Ljava/lang/Object;

    .line 178
    .line 179
    aput-object v6, v7, v1

    .line 180
    .line 181
    invoke-virtual {p1}, Liaq;->L()Z

    .line 182
    .line 183
    .line 184
    move-result v6

    .line 185
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 186
    .line 187
    .line 188
    move-result-object v6

    .line 189
    const/4 v8, 0x2

    .line 190
    aput-object v6, v7, v8

    .line 191
    .line 192
    invoke-virtual {p1}, Liaq;->K()Z

    .line 193
    .line 194
    .line 195
    move-result v6

    .line 196
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 197
    .line 198
    .line 199
    move-result-object v6

    .line 200
    const/4 v8, 0x3

    .line 201
    aput-object v6, v7, v8

    .line 202
    .line 203
    invoke-virtual {p1}, Liaq;->e()Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v6

    .line 207
    const/4 v8, 0x4

    .line 208
    aput-object v6, v7, v8

    .line 209
    .line 210
    invoke-virtual {p1, v2, v1}, Liaq;->h(ZZ)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v1

    .line 214
    aput-object v5, v7, v0

    .line 215
    .line 216
    const/4 v0, 0x5

    .line 217
    aput-object v1, v7, v0

    .line 218
    .line 219
    invoke-interface {v3, v4, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 220
    .line 221
    .line 222
    iget-object v0, p1, Liaq;->ac:Lhzh;

    .line 223
    .line 224
    sget-object v1, Lxrt;->a:Lxrt;

    .line 225
    .line 226
    iput-object v1, v0, Lhzh;->o:Lxrt;

    .line 227
    .line 228
    iput-object p0, p1, Liaq;->F:Louk;

    .line 229
    .line 230
    goto :goto_4

    .line 231
    :cond_8
    invoke-virtual {p1, v0}, Liaq;->k(Z)V

    .line 232
    .line 233
    .line 234
    goto :goto_4

    .line 235
    :cond_9
    invoke-virtual {p1, v1}, Liaq;->k(Z)V

    .line 236
    .line 237
    .line 238
    goto :goto_4

    .line 239
    :cond_a
    iget-boolean p1, p0, Lrkk;->a:Z

    .line 240
    .line 241
    if-eqz p1, :cond_b

    .line 242
    .line 243
    iget-object p0, p0, Lrkk;->b:Ljava/lang/Object;

    .line 244
    .line 245
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 246
    .line 247
    .line 248
    :cond_b
    :goto_4
    return-void
.end method
