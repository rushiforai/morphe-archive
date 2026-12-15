.class public final Liuq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;

.field final synthetic e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ligo;Lpho;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lieb;II)V
    .locals 0

    .line 1
    iput p6, p0, Liuq;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Liuq;->d:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Liuq;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p4, p0, Liuq;->e:Ljava/lang/Object;

    .line 8
    .line 9
    iput p5, p0, Liuq;->a:I

    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Liuq;->c:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>(Liur;Ljava/lang/String;Lovu;Lrmc;II)V
    .locals 0

    .line 20
    iput p6, p0, Liuq;->$cid:I

    iput-object p2, p0, Liuq;->b:Ljava/lang/Object;

    iput-object p3, p0, Liuq;->c:Ljava/lang/Object;

    iput-object p4, p0, Liuq;->d:Ljava/lang/Object;

    iput p5, p0, Liuq;->a:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liuq;->e:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Liur;Ljava/lang/String;Lzpg;Ljava/io/File;II)V
    .locals 0

    .line 21
    iput p6, p0, Liuq;->$cid:I

    iput-object p2, p0, Liuq;->b:Ljava/lang/Object;

    iput-object p3, p0, Liuq;->c:Ljava/lang/Object;

    iput-object p4, p0, Liuq;->d:Ljava/lang/Object;

    iput p5, p0, Liuq;->a:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liuq;->e:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lkhk;Lkhj;Ljava/lang/String;ILkih;I)V
    .locals 0

    .line 22
    iput p6, p0, Liuq;->$cid:I

    iput-object p2, p0, Liuq;->e:Ljava/lang/Object;

    iput-object p3, p0, Liuq;->b:Ljava/lang/Object;

    iput p4, p0, Liuq;->a:I

    iput-object p5, p0, Liuq;->d:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liuq;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget v0, p0, Liuq;->$cid:I

    .line 2
    .line 3
    const-string v1, "OnDeviceProofread.GenerateResponse"

    .line 4
    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_2

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-eq v0, v2, :cond_1

    .line 12
    .line 13
    iget-object v0, p0, Liuq;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Lkhk;

    .line 16
    .line 17
    iget-boolean v1, v0, Lkhk;->k:Z

    .line 18
    .line 19
    if-nez v1, :cond_0

    .line 20
    .line 21
    iget-object v1, v0, Lkhk;->r:Lkhj;

    .line 22
    .line 23
    iget-object p0, p0, Liuq;->e:Ljava/lang/Object;

    .line 24
    .line 25
    if-ne v1, p0, :cond_0

    .line 26
    .line 27
    invoke-static {v0}, Lkhk;->p(Lkhk;)V

    .line 28
    .line 29
    .line 30
    check-cast p0, Lkhj;

    .line 31
    .line 32
    invoke-virtual {p0}, Lkhj;->a()V

    .line 33
    .line 34
    .line 35
    :cond_0
    instance-of p0, p1, Ljava/util/concurrent/CancellationException;

    .line 36
    .line 37
    if-nez p0, :cond_4

    .line 38
    .line 39
    sget-object p0, Lkhk;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    const/16 v4, 0x24d

    .line 46
    .line 47
    const-string v5, "ThemeListingFragmentPeer.java"

    .line 48
    .line 49
    const-string v1, "Failed to render keyboard preview."

    .line 50
    .line 51
    const-string v2, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeListingFragmentPeer$2"

    .line 52
    .line 53
    const-string v3, "onFailure"

    .line 54
    .line 55
    move-object v6, p1

    .line 56
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    iget p0, p0, Liuq;->a:I

    .line 61
    .line 62
    invoke-static {v1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    iget p1, p0, Liuq;->a:I

    .line 67
    .line 68
    iget-object v0, p0, Liuq;->b:Ljava/lang/Object;

    .line 69
    .line 70
    iget-object v1, p0, Liuq;->d:Ljava/lang/Object;

    .line 71
    .line 72
    iget-object v2, p0, Liuq;->e:Ljava/lang/Object;

    .line 73
    .line 74
    iget-object p0, p0, Liuq;->c:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast p0, Ligo;

    .line 77
    .line 78
    check-cast v2, Lieb;

    .line 79
    .line 80
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 81
    .line 82
    invoke-virtual {p0, v2, v1, v0, p1}, Ligo;->z(Lieb;Lpho;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;I)V

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_3
    iget p0, p0, Liuq;->a:I

    .line 87
    .line 88
    invoke-static {v1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 89
    .line 90
    .line 91
    :cond_4
    :goto_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget v0, p0, Liuq;->$cid:I

    .line 2
    .line 3
    const-string v1, "OnDeviceProofread.GenerateResponse"

    .line 4
    .line 5
    if-eqz v0, :cond_6

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_2

    .line 9
    .line 10
    const/4 v3, 0x2

    .line 11
    if-eq v0, v3, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Liuq;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p1, Landroid/graphics/drawable/Drawable;

    .line 16
    .line 17
    check-cast v0, Lkhk;

    .line 18
    .line 19
    iget-boolean v1, v0, Lkhk;->k:Z

    .line 20
    .line 21
    if-nez v1, :cond_7

    .line 22
    .line 23
    iget-object v1, v0, Lkhk;->r:Lkhj;

    .line 24
    .line 25
    iget-object v3, p0, Liuq;->e:Ljava/lang/Object;

    .line 26
    .line 27
    if-ne v1, v3, :cond_7

    .line 28
    .line 29
    invoke-static {v0}, Lkhk;->p(Lkhk;)V

    .line 30
    .line 31
    .line 32
    check-cast v3, Lkhj;

    .line 33
    .line 34
    invoke-virtual {v3}, Lkhj;->a()V

    .line 35
    .line 36
    .line 37
    iget-object v1, p0, Liuq;->b:Ljava/lang/Object;

    .line 38
    .line 39
    iget v3, p0, Liuq;->a:I

    .line 40
    .line 41
    iget-object p0, p0, Liuq;->d:Ljava/lang/Object;

    .line 42
    .line 43
    iget-boolean v4, v0, Lkhk;->l:Z

    .line 44
    .line 45
    if-nez v4, :cond_7

    .line 46
    .line 47
    new-instance v4, Lkgy;

    .line 48
    .line 49
    invoke-direct {v4}, Lkgy;-><init>()V

    .line 50
    .line 51
    .line 52
    iput-object p1, v4, Lkgy;->ai:Landroid/graphics/drawable/Drawable;

    .line 53
    .line 54
    iput-boolean v2, v0, Lkhk;->l:Z

    .line 55
    .line 56
    new-instance p1, Landroid/os/Bundle;

    .line 57
    .line 58
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 59
    .line 60
    .line 61
    const-string v5, "arg_title"

    .line 62
    .line 63
    check-cast v1, Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {p1, v5, v1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    const-string v1, "arg_category_type"

    .line 69
    .line 70
    invoke-virtual {p1, v1, v3}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 71
    .line 72
    .line 73
    check-cast p0, Lkih;

    .line 74
    .line 75
    invoke-virtual {p0, p1}, Lkih;->m(Landroid/os/Bundle;)V

    .line 76
    .line 77
    .line 78
    iget-object p0, v0, Lkhk;->t:Lnyp;

    .line 79
    .line 80
    invoke-virtual {v4, p1}, Lac;->ag(Landroid/os/Bundle;)V

    .line 81
    .line 82
    .line 83
    iget-object p1, p0, Lnyp;->b:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast p1, Lac;

    .line 86
    .line 87
    const/4 v0, 0x0

    .line 88
    invoke-virtual {v4, p1, v0}, Lac;->am(Lac;I)V

    .line 89
    .line 90
    .line 91
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 92
    .line 93
    check-cast p0, Laf;

    .line 94
    .line 95
    invoke-virtual {p0}, Laf;->fw()Laz;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    new-instance p1, Lc;

    .line 100
    .line 101
    invoke-direct {p1, p0}, Lc;-><init>(Laz;)V

    .line 102
    .line 103
    .line 104
    const-string p0, "PreferencePageNavigator_Dialog"

    .line 105
    .line 106
    invoke-virtual {p1, v0, v4, p0, v2}, Lbj;->e(ILac;Ljava/lang/String;I)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p1, v2, v2}, Lc;->h(ZZ)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_0
    check-cast p1, Lwyx;

    .line 114
    .line 115
    invoke-static {p1}, Livf;->g(Lwyx;)Z

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-eqz v0, :cond_1

    .line 120
    .line 121
    iget-object v0, p0, Liuq;->d:Ljava/lang/Object;

    .line 122
    .line 123
    iget-object v2, p0, Liuq;->c:Ljava/lang/Object;

    .line 124
    .line 125
    iget-object v3, p0, Liuq;->b:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast v3, Ljava/lang/String;

    .line 128
    .line 129
    check-cast v2, Lzpg;

    .line 130
    .line 131
    check-cast v0, Ljava/io/File;

    .line 132
    .line 133
    invoke-static {v3, v2, v0}, Livf;->c(Ljava/lang/String;Lzpg;Ljava/io/File;)Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 138
    .line 139
    .line 140
    move-result v2

    .line 141
    if-nez v2, :cond_1

    .line 142
    .line 143
    iget-object v2, p0, Liuq;->e:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast v2, Liur;

    .line 146
    .line 147
    iget-object v2, v2, Liur;->g:Livf;

    .line 148
    .line 149
    iget-object v2, v2, Livf;->a:Landroid/util/LruCache;

    .line 150
    .line 151
    invoke-virtual {v2, v0, p1}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    :cond_1
    iget p0, p0, Liuq;->a:I

    .line 155
    .line 156
    invoke-static {v1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 157
    .line 158
    .line 159
    goto :goto_1

    .line 160
    :cond_2
    check-cast p1, Lpho;

    .line 161
    .line 162
    if-eqz p1, :cond_3

    .line 163
    .line 164
    invoke-interface {p1}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    goto :goto_0

    .line 169
    :cond_3
    const/4 v0, 0x0

    .line 170
    :goto_0
    if-eqz p1, :cond_4

    .line 171
    .line 172
    if-nez v0, :cond_5

    .line 173
    .line 174
    :cond_4
    iget-object p1, p0, Liuq;->d:Ljava/lang/Object;

    .line 175
    .line 176
    iget-object v0, p0, Liuq;->b:Ljava/lang/Object;

    .line 177
    .line 178
    :cond_5
    iget-object v1, p0, Liuq;->c:Ljava/lang/Object;

    .line 179
    .line 180
    iget-object v2, p0, Liuq;->e:Ljava/lang/Object;

    .line 181
    .line 182
    iget p0, p0, Liuq;->a:I

    .line 183
    .line 184
    check-cast v2, Lieb;

    .line 185
    .line 186
    check-cast v1, Ligo;

    .line 187
    .line 188
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 189
    .line 190
    invoke-virtual {v1, v2, p1, v0, p0}, Ligo;->z(Lieb;Lpho;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;I)V

    .line 191
    .line 192
    .line 193
    goto :goto_1

    .line 194
    :cond_6
    iget-object v0, p0, Liuq;->d:Ljava/lang/Object;

    .line 195
    .line 196
    iget-object v2, p0, Liuq;->c:Ljava/lang/Object;

    .line 197
    .line 198
    iget-object v3, p0, Liuq;->b:Ljava/lang/Object;

    .line 199
    .line 200
    iget-object v4, p0, Liuq;->e:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast v4, Liur;

    .line 203
    .line 204
    iget-object v4, v4, Liur;->g:Livf;

    .line 205
    .line 206
    check-cast p1, Lwyx;

    .line 207
    .line 208
    check-cast v3, Ljava/lang/String;

    .line 209
    .line 210
    check-cast v2, Lovu;

    .line 211
    .line 212
    check-cast v0, Lrmc;

    .line 213
    .line 214
    invoke-virtual {v4, v3, v2, v0, p1}, Livf;->d(Ljava/lang/String;Lovu;Lrmc;Lwyx;)V

    .line 215
    .line 216
    .line 217
    iget p0, p0, Liuq;->a:I

    .line 218
    .line 219
    invoke-static {v1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 220
    .line 221
    .line 222
    :cond_7
    :goto_1
    return-void
.end method
