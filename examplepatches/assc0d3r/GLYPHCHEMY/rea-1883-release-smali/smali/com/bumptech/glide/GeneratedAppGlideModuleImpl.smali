.class public final Lcom/bumptech/glide/GeneratedAppGlideModuleImpl;
.super Lcom/bumptech/glide/GeneratedAppGlideModule;
.source "PG"


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/bumptech/glide/GeneratedAppGlideModule;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-wide p0, Lcom/google/android/apps/inputmethod/latin/GlideLoaderModule;->a:J

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a()Lefd;
    .locals 1

    .line 1
    new-instance p0, Lefc;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-direct {p0, v0}, Lefc;-><init>(I)V

    .line 5
    .line 6
    .line 7
    return-object p0
.end method

.method public final b()Ljava/util/Set;
    .locals 0

    .line 1
    sget-object p0, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Landroid/content/Context;Ldug;)V
    .locals 4

    .line 1
    invoke-static {}, Ldzu;->b()Ldzq;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-wide v0, Lcom/google/android/apps/inputmethod/latin/GlideLoaderModule;->a:J

    .line 6
    .line 7
    iput-wide v0, p0, Ldzq;->b:J

    .line 8
    .line 9
    invoke-virtual {p0}, Ldzq;->a()Ldzu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    iput-object p0, p2, Ldug;->i:Ldzu;

    .line 14
    .line 15
    invoke-static {}, Ldzu;->c()Ldzq;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    iput-wide v0, p0, Ldzq;->b:J

    .line 20
    .line 21
    invoke-virtual {p0}, Ldzq;->a()Ldzu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    iput-object p0, p2, Ldug;->e:Ldzu;

    .line 26
    .line 27
    invoke-static {}, Ldzu;->d()Ldzq;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    iput-wide v0, p0, Ldzq;->b:J

    .line 32
    .line 33
    invoke-virtual {p0}, Ldzq;->a()Ldzu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    iput-object p0, p2, Ldug;->d:Ldzu;

    .line 38
    .line 39
    new-instance p0, Ldzm;

    .line 40
    .line 41
    invoke-direct {p0, p1}, Ldzm;-><init>(Landroid/content/Context;)V

    .line 42
    .line 43
    .line 44
    sget-object p1, Lcom/google/android/apps/inputmethod/latin/GlideLoaderModule;->b:Lomh;

    .line 45
    .line 46
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    check-cast p1, Ljava/lang/Double;

    .line 51
    .line 52
    invoke-virtual {p1}, Ljava/lang/Double;->floatValue()F

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    const/4 v0, 0x0

    .line 57
    cmpl-float v1, p1, v0

    .line 58
    .line 59
    const/high16 v2, 0x3f800000    # 1.0f

    .line 60
    .line 61
    if-ltz v1, :cond_1

    .line 62
    .line 63
    cmpg-float v3, p1, v2

    .line 64
    .line 65
    if-gtz v3, :cond_1

    .line 66
    .line 67
    if-ltz v1, :cond_0

    .line 68
    .line 69
    if-gtz v3, :cond_0

    .line 70
    .line 71
    iput p1, p0, Ldzm;->d:F

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 75
    .line 76
    const-string p1, "Size multiplier must be between 0 and 1"

    .line 77
    .line 78
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0

    .line 82
    :cond_1
    :goto_0
    sget-object p1, Lcom/google/android/apps/inputmethod/latin/GlideLoaderModule;->c:Lomh;

    .line 83
    .line 84
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    check-cast p1, Ljava/lang/Double;

    .line 89
    .line 90
    invoke-virtual {p1}, Ljava/lang/Double;->floatValue()F

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    cmpl-float v1, p1, v0

    .line 95
    .line 96
    if-ltz v1, :cond_3

    .line 97
    .line 98
    cmpg-float v2, p1, v2

    .line 99
    .line 100
    if-gtz v2, :cond_3

    .line 101
    .line 102
    if-ltz v1, :cond_2

    .line 103
    .line 104
    if-gtz v2, :cond_2

    .line 105
    .line 106
    iput p1, p0, Ldzm;->e:F

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 110
    .line 111
    const-string p1, "Low memory max size multiplier must be between 0 and 1"

    .line 112
    .line 113
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    throw p0

    .line 117
    :cond_3
    :goto_1
    sget-object p1, Lcom/google/android/apps/inputmethod/latin/GlideLoaderModule;->e:Lomh;

    .line 118
    .line 119
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    check-cast p1, Ljava/lang/Double;

    .line 124
    .line 125
    invoke-virtual {p1}, Ljava/lang/Double;->floatValue()F

    .line 126
    .line 127
    .line 128
    move-result p1

    .line 129
    cmpl-float v1, p1, v0

    .line 130
    .line 131
    if-ltz v1, :cond_5

    .line 132
    .line 133
    if-ltz v1, :cond_4

    .line 134
    .line 135
    iput p1, p0, Ldzm;->b:F

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 139
    .line 140
    const-string p1, "Memory cache screens must be greater than or equal to 0"

    .line 141
    .line 142
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    throw p0

    .line 146
    :cond_5
    :goto_2
    sget-object p1, Lcom/google/android/apps/inputmethod/latin/GlideLoaderModule;->d:Lomh;

    .line 147
    .line 148
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    check-cast p1, Ljava/lang/Double;

    .line 153
    .line 154
    invoke-virtual {p1}, Ljava/lang/Double;->floatValue()F

    .line 155
    .line 156
    .line 157
    move-result p1

    .line 158
    cmpl-float v0, p1, v0

    .line 159
    .line 160
    if-ltz v0, :cond_7

    .line 161
    .line 162
    if-ltz v0, :cond_6

    .line 163
    .line 164
    iput p1, p0, Ldzm;->c:F

    .line 165
    .line 166
    goto :goto_3

    .line 167
    :cond_6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 168
    .line 169
    const-string p1, "Bitmap pool screens must be greater than or equal to 0"

    .line 170
    .line 171
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    throw p0

    .line 175
    :cond_7
    :goto_3
    sget-object p1, Lcom/google/android/apps/inputmethod/latin/GlideLoaderModule;->f:Lomh;

    .line 176
    .line 177
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object p1

    .line 181
    check-cast p1, Ljava/lang/Long;

    .line 182
    .line 183
    invoke-virtual {p1}, Ljava/lang/Long;->intValue()I

    .line 184
    .line 185
    .line 186
    move-result p1

    .line 187
    if-ltz p1, :cond_8

    .line 188
    .line 189
    iput p1, p0, Ldzm;->f:I

    .line 190
    .line 191
    :cond_8
    new-instance p1, Ldzn;

    .line 192
    .line 193
    invoke-direct {p1, p0}, Ldzn;-><init>(Ldzm;)V

    .line 194
    .line 195
    .line 196
    iput-object p1, p2, Ldug;->g:Ldzn;

    .line 197
    .line 198
    iget p0, p1, Ldzn;->a:I

    .line 199
    .line 200
    sget p1, Lowi;->a:I

    .line 201
    .line 202
    if-lez p0, :cond_9

    .line 203
    .line 204
    new-instance p1, Lowk;

    .line 205
    .line 206
    invoke-direct {p1, p0}, Lowk;-><init>(I)V

    .line 207
    .line 208
    .line 209
    goto :goto_4

    .line 210
    :cond_9
    new-instance p1, Ldyt;

    .line 211
    .line 212
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 213
    .line 214
    .line 215
    :goto_4
    iput-object p1, p2, Ldug;->b:Ldys;

    .line 216
    .line 217
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final e(Landroid/content/Context;Lduq;)V
    .locals 4

    .line 1
    new-instance p0, Lhal;

    .line 2
    .line 3
    invoke-direct {p0, p1}, Lhal;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    const-class v0, Landroid/net/Uri;

    .line 7
    .line 8
    const-class v1, Ljava/nio/ByteBuffer;

    .line 9
    .line 10
    invoke-virtual {p2, v0, v1, p0}, Lduq;->h(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 11
    .line 12
    .line 13
    new-instance p0, Lhai;

    .line 14
    .line 15
    invoke-direct {p0, p1}, Lhai;-><init>(Landroid/content/Context;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p2, v0, v1, p0}, Lduq;->h(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 19
    .line 20
    .line 21
    new-instance p0, Lowu;

    .line 22
    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    iget-object v2, p2, Lduq;->e:Ldir;

    .line 27
    .line 28
    invoke-virtual {v2, v1, p0}, Ldir;->s(Ljava/lang/Class;Ldvn;)V

    .line 29
    .line 30
    .line 31
    new-instance p0, Lebc;

    .line 32
    .line 33
    const/4 v2, 0x7

    .line 34
    invoke-direct {p0, p1, v2}, Lebc;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    const-class v2, Lean;

    .line 38
    .line 39
    invoke-virtual {p2, v2, v1, p0}, Lduq;->m(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 40
    .line 41
    .line 42
    new-instance p0, Lebc;

    .line 43
    .line 44
    const/16 v3, 0x8

    .line 45
    .line 46
    invoke-direct {p0, p1, v3}, Lebc;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    const-class v3, Ljava/io/InputStream;

    .line 50
    .line 51
    invoke-virtual {p2, v2, v3, p0}, Lduq;->m(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 52
    .line 53
    .line 54
    new-instance p0, Lebi;

    .line 55
    .line 56
    const/4 v2, 0x6

    .line 57
    invoke-direct {p0, v2}, Lebi;-><init>(I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p2, v0, v1, p0}, Lduq;->h(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 61
    .line 62
    .line 63
    new-instance p0, Lebi;

    .line 64
    .line 65
    const/4 v0, 0x5

    .line 66
    invoke-direct {p0, v0}, Lebi;-><init>(I)V

    .line 67
    .line 68
    .line 69
    const-class v0, Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {p2, v0, v1, p0}, Lduq;->h(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 72
    .line 73
    .line 74
    new-instance p0, Lebc;

    .line 75
    .line 76
    const/16 v0, 0x9

    .line 77
    .line 78
    invoke-direct {p0, p1, v0}, Lebc;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    const-class p1, Lowh;

    .line 82
    .line 83
    invoke-virtual {p2, p1, v1, p0}, Lduq;->h(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 84
    .line 85
    .line 86
    new-instance p0, Lebi;

    .line 87
    .line 88
    const/4 p1, 0x4

    .line 89
    invoke-direct {p0, p1}, Lebi;-><init>(I)V

    .line 90
    .line 91
    .line 92
    const-class p1, Laawg;

    .line 93
    .line 94
    invoke-virtual {p2, p1, v3, p0}, Lduq;->h(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 95
    .line 96
    .line 97
    new-instance p0, Lebi;

    .line 98
    .line 99
    const/4 v0, 0x3

    .line 100
    invoke-direct {p0, v0}, Lebi;-><init>(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p2, p1, v1, p0}, Lduq;->h(Ljava/lang/Class;Ljava/lang/Class;Leax;)V

    .line 104
    .line 105
    .line 106
    return-void
.end method
