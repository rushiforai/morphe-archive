.class public final synthetic Lrof;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(ILrom;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p4, p0, Lrof;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Lrof;->a:I

    .line 7
    .line 8
    iput-object p2, p0, Lrof;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lrof;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ladwx;ILjava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lrof;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrof;->c:Ljava/lang/Object;

    iput p2, p0, Lrof;->a:I

    iput-object p3, p0, Lrof;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Landroid/view/ViewGroup;ILacxs;I)V
    .locals 0

    .line 14
    iput p4, p0, Lrof;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrof;->b:Ljava/lang/Object;

    iput p2, p0, Lrof;->a:I

    iput-object p3, p0, Lrof;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lrmq;Ljava/lang/ref/WeakReference;II)V
    .locals 0

    .line 15
    iput p4, p0, Lrof;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrof;->b:Ljava/lang/Object;

    iput-object p2, p0, Lrof;->c:Ljava/lang/Object;

    iput p3, p0, Lrof;->a:I

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lrof;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_9

    .line 5
    .line 6
    if-eq v0, v1, :cond_7

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_2

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    iget-object v1, p0, Lrof;->b:Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v2, 0x4

    .line 17
    if-eq v0, v2, :cond_0

    .line 18
    .line 19
    iget v0, p0, Lrof;->a:I

    .line 20
    .line 21
    iget-object p0, p0, Lrof;->c:Ljava/lang/Object;

    .line 22
    .line 23
    :try_start_0
    move-object v2, p0

    .line 24
    check-cast v2, Ladwx;

    .line 25
    .line 26
    check-cast v1, Ladwh;

    .line 27
    .line 28
    invoke-virtual {v2, v0, v1}, Ladwx;->j(ILadwh;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :catch_0
    move-exception v0

    .line 33
    check-cast p0, Ladwx;

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Ladwx;->d(Ljava/io/IOException;)V

    .line 36
    .line 37
    .line 38
    :goto_0
    sget-object p0, Lactx;->a:Lactx;

    .line 39
    .line 40
    return-object p0

    .line 41
    :cond_0
    const-string v0, "responseHeaders"

    .line 42
    .line 43
    invoke-static {v1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iget-object v0, p0, Lrof;->c:Ljava/lang/Object;

    .line 47
    .line 48
    iget p0, p0, Lrof;->a:I

    .line 49
    .line 50
    :try_start_1
    move-object v1, v0

    .line 51
    check-cast v1, Ladwx;

    .line 52
    .line 53
    iget-object v1, v1, Ladwx;->u:Ladxf;

    .line 54
    .line 55
    sget-object v2, Ladwh;->i:Ladwh;

    .line 56
    .line 57
    invoke-virtual {v1, p0, v2}, Ladxf;->d(ILadwh;)V

    .line 58
    .line 59
    .line 60
    monitor-enter v0
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 61
    :try_start_2
    move-object v1, v0

    .line 62
    check-cast v1, Ladwx;

    .line 63
    .line 64
    iget-object v1, v1, Ladwx;->w:Ljava/util/Set;

    .line 65
    .line 66
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-interface {v1, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 71
    .line 72
    .line 73
    :try_start_3
    monitor-exit v0

    .line 74
    goto :goto_1

    .line 75
    :catchall_0
    move-exception p0

    .line 76
    monitor-exit v0

    .line 77
    throw p0
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1

    .line 78
    :catch_1
    :goto_1
    sget-object p0, Lactx;->a:Lactx;

    .line 79
    .line 80
    return-object p0

    .line 81
    :cond_1
    iget-object v0, p0, Lrof;->b:Ljava/lang/Object;

    .line 82
    .line 83
    const-string v1, "requestHeaders"

    .line 84
    .line 85
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    iget-object v0, p0, Lrof;->c:Ljava/lang/Object;

    .line 89
    .line 90
    iget p0, p0, Lrof;->a:I

    .line 91
    .line 92
    :try_start_4
    move-object v1, v0

    .line 93
    check-cast v1, Ladwx;

    .line 94
    .line 95
    iget-object v1, v1, Ladwx;->u:Ladxf;

    .line 96
    .line 97
    sget-object v2, Ladwh;->i:Ladwh;

    .line 98
    .line 99
    invoke-virtual {v1, p0, v2}, Ladxf;->d(ILadwh;)V

    .line 100
    .line 101
    .line 102
    monitor-enter v0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2

    .line 103
    :try_start_5
    move-object v1, v0

    .line 104
    check-cast v1, Ladwx;

    .line 105
    .line 106
    iget-object v1, v1, Ladwx;->w:Ljava/util/Set;

    .line 107
    .line 108
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    invoke-interface {v1, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 113
    .line 114
    .line 115
    :try_start_6
    monitor-exit v0

    .line 116
    goto :goto_2

    .line 117
    :catchall_1
    move-exception p0

    .line 118
    monitor-exit v0

    .line 119
    throw p0
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_2

    .line 120
    :catch_2
    :goto_2
    sget-object p0, Lactx;->a:Lactx;

    .line 121
    .line 122
    return-object p0

    .line 123
    :cond_2
    iget v0, p0, Lrof;->a:I

    .line 124
    .line 125
    iget-object v1, p0, Lrof;->b:Ljava/lang/Object;

    .line 126
    .line 127
    instance-of v2, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 128
    .line 129
    const/4 v3, 0x0

    .line 130
    if-eqz v2, :cond_3

    .line 131
    .line 132
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 133
    .line 134
    const/4 v2, 0x0

    .line 135
    invoke-virtual {v1, v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B(IZ)Landroid/view/View;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    goto :goto_4

    .line 140
    :cond_3
    check-cast v1, Landroid/view/ViewGroup;

    .line 141
    .line 142
    invoke-virtual {v1, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    instance-of v4, v2, Landroid/view/ViewStub;

    .line 147
    .line 148
    if-eqz v4, :cond_4

    .line 149
    .line 150
    check-cast v2, Landroid/view/ViewStub;

    .line 151
    .line 152
    goto :goto_3

    .line 153
    :cond_4
    move-object v2, v3

    .line 154
    :goto_3
    if-eqz v2, :cond_5

    .line 155
    .line 156
    invoke-virtual {v2}, Landroid/view/ViewStub;->inflate()Landroid/view/View;

    .line 157
    .line 158
    .line 159
    :cond_5
    invoke-virtual {v1, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    :goto_4
    if-eqz v0, :cond_6

    .line 164
    .line 165
    iget-object p0, p0, Lrof;->c:Ljava/lang/Object;

    .line 166
    .line 167
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    goto :goto_5

    .line 172
    :cond_6
    move-object p0, v3

    .line 173
    goto :goto_5

    .line 174
    :cond_7
    sget-object v0, Lrnh;->a:Lxhg;

    .line 175
    .line 176
    iget-object v0, p0, Lrof;->b:Ljava/lang/Object;

    .line 177
    .line 178
    if-eqz v0, :cond_8

    .line 179
    .line 180
    iget-object v1, p0, Lrof;->c:Ljava/lang/Object;

    .line 181
    .line 182
    move-object v2, v0

    .line 183
    check-cast v2, Lrmq;

    .line 184
    .line 185
    invoke-virtual {v2}, Lrmq;->a()V

    .line 186
    .line 187
    .line 188
    check-cast v1, Ljava/lang/ref/WeakReference;

    .line 189
    .line 190
    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    check-cast v1, Lrnh;

    .line 195
    .line 196
    if-eqz v1, :cond_8

    .line 197
    .line 198
    iget p0, p0, Lrof;->a:I

    .line 199
    .line 200
    iget-object v1, v1, Lrnh;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 201
    .line 202
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    invoke-virtual {v1, p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 207
    .line 208
    .line 209
    :cond_8
    sget-object p0, Lactx;->a:Lactx;

    .line 210
    .line 211
    goto :goto_5

    .line 212
    :cond_9
    iget v0, p0, Lrof;->a:I

    .line 213
    .line 214
    iget-object v2, p0, Lrof;->c:Ljava/lang/Object;

    .line 215
    .line 216
    iget-object p0, p0, Lrof;->b:Ljava/lang/Object;

    .line 217
    .line 218
    add-int/lit8 v0, v0, -0x1

    .line 219
    .line 220
    if-eqz v0, :cond_b

    .line 221
    .line 222
    if-eq v0, v1, :cond_a

    .line 223
    .line 224
    check-cast p0, Lrom;

    .line 225
    .line 226
    iget-object p0, p0, Lrom;->c:Landroid/content/ContentResolver;

    .line 227
    .line 228
    check-cast v2, Ljava/lang/String;

    .line 229
    .line 230
    invoke-static {p0, v2}, Landroid/provider/Settings$Global;->getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    goto :goto_5

    .line 235
    :cond_a
    check-cast p0, Lrom;

    .line 236
    .line 237
    iget-object p0, p0, Lrom;->c:Landroid/content/ContentResolver;

    .line 238
    .line 239
    check-cast v2, Ljava/lang/String;

    .line 240
    .line 241
    invoke-static {p0, v2}, Landroid/provider/Settings$Secure;->getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    goto :goto_5

    .line 246
    :cond_b
    check-cast p0, Lrom;

    .line 247
    .line 248
    iget-object p0, p0, Lrom;->c:Landroid/content/ContentResolver;

    .line 249
    .line 250
    check-cast v2, Ljava/lang/String;

    .line 251
    .line 252
    invoke-static {p0, v2}, Landroid/provider/Settings$System;->getString(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    move-result-object p0

    .line 256
    :goto_5
    return-object p0
.end method
