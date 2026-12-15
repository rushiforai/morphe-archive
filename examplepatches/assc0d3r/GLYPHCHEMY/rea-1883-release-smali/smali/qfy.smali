.class public final Lqfy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxhg;

.field public static final b:Locc;

.field public static final c:Lomh;

.field public static volatile d:Lqfy;

.field public static final g:Lqev;


# instance fields
.field public final e:Landroid/content/Context;

.field public final f:Lyce;

.field private final h:Lniu;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lqfy;->g:Lqev;

    .line 8
    .line 9
    const-string v0, "com/google/android/libraries/inputmethod/metadata/KeyboardDefManager"

    .line 10
    .line 11
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lqfy;->a:Lxhg;

    .line 16
    .line 17
    new-instance v0, Locc;

    .line 18
    .line 19
    const-string v1, "KeyboardDefManager"

    .line 20
    .line 21
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lqfy;->b:Locc;

    .line 25
    .line 26
    const-string v0, "keyboard_def_cache_size"

    .line 27
    .line 28
    const-wide/16 v1, 0x14

    .line 29
    .line 30
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Lqfy;->c:Lomh;

    .line 35
    .line 36
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lyce;Lyce;)V
    .locals 12

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "applicationContext"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lqfy;->e:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lqfy;->f:Lyce;

    .line 14
    .line 15
    sget-object p1, Lqfy;->c:Lomh;

    .line 16
    .line 17
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Ljava/lang/Number;

    .line 22
    .line 23
    invoke-virtual {p1}, Ljava/lang/Number;->longValue()J

    .line 24
    .line 25
    .line 26
    move-result-wide p1

    .line 27
    long-to-int p1, p1

    .line 28
    new-instance p2, Lnjk;

    .line 29
    .line 30
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 31
    .line 32
    invoke-direct {p2, v0}, Lnjk;-><init>(Landroid/os/Parcelable$Creator;)V

    .line 33
    .line 34
    .line 35
    new-instance v0, Lipx;

    .line 36
    .line 37
    const/16 v1, 0xe

    .line 38
    .line 39
    invoke-direct {v0, p0, v1}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    new-instance v1, Lnjh;

    .line 43
    .line 44
    invoke-direct {v1, v0, p2}, Lnjh;-><init>(Ljava/util/function/Supplier;Lnjb;)V

    .line 45
    .line 46
    .line 47
    const/4 p2, 0x6

    .line 48
    new-array v0, p2, [I

    .line 49
    .line 50
    fill-array-data v0, :array_0

    .line 51
    .line 52
    .line 53
    const/4 v2, 0x0

    .line 54
    move v3, v2

    .line 55
    :goto_0
    if-ge v3, p2, :cond_1

    .line 56
    .line 57
    aget v4, v0, v3

    .line 58
    .line 59
    iget-object v5, v1, Lnjh;->b:Ljava/util/Set;

    .line 60
    .line 61
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    invoke-interface {v5, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    add-int/lit8 v3, v3, 0x1

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    if-gtz p1, :cond_2

    .line 72
    .line 73
    const p1, 0x7fffffff

    .line 74
    .line 75
    .line 76
    :cond_2
    iput p1, v1, Lnjh;->g:I

    .line 77
    .line 78
    new-instance p1, Lqev;

    .line 79
    .line 80
    const/4 p2, 0x0

    .line 81
    invoke-direct {p1, p2}, Lqev;-><init>([B)V

    .line 82
    .line 83
    .line 84
    iput-object p1, v1, Lnjh;->h:Lqev;

    .line 85
    .line 86
    iget-object p1, p0, Lqfy;->f:Lyce;

    .line 87
    .line 88
    iput-object p1, v1, Lnjh;->e:Lyce;

    .line 89
    .line 90
    iput-object p3, v1, Lnjh;->f:Lyce;

    .line 91
    .line 92
    sget-object p1, Lnji;->a:Lnji;

    .line 93
    .line 94
    sget-object p2, Lqgl;->b:Lqgl;

    .line 95
    .line 96
    invoke-virtual {v1, p1, p2}, Lnjh;->a(Lnji;Lqif;)V

    .line 97
    .line 98
    .line 99
    sget-object p1, Lnji;->b:Lnji;

    .line 100
    .line 101
    sget-object p2, Lqgl;->c:Lqgl;

    .line 102
    .line 103
    invoke-virtual {v1, p1, p2}, Lnjh;->a(Lnji;Lqif;)V

    .line 104
    .line 105
    .line 106
    sget-object p1, Lnji;->c:Lnji;

    .line 107
    .line 108
    sget-object p2, Lqgl;->e:Lqgl;

    .line 109
    .line 110
    invoke-virtual {v1, p1, p2}, Lnjh;->a(Lnji;Lqif;)V

    .line 111
    .line 112
    .line 113
    sget-object p1, Lnji;->d:Lnji;

    .line 114
    .line 115
    sget-object p2, Lqgl;->a:Lqgl;

    .line 116
    .line 117
    invoke-virtual {v1, p1, p2}, Lnjh;->a(Lnji;Lqif;)V

    .line 118
    .line 119
    .line 120
    sget-object p1, Lnji;->e:Lnji;

    .line 121
    .line 122
    sget-object p2, Lqgl;->d:Lqgl;

    .line 123
    .line 124
    invoke-virtual {v1, p1, p2}, Lnjh;->a(Lnji;Lqif;)V

    .line 125
    .line 126
    .line 127
    sget-object p1, Lqgk;->a:Lqgk;

    .line 128
    .line 129
    iput-object p1, v1, Lnjh;->d:Lqic;

    .line 130
    .line 131
    sget p1, Lqht;->a:I

    .line 132
    .line 133
    sget-object p1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 134
    .line 135
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    move-object v4, p1

    .line 140
    check-cast v4, Lqhw;

    .line 141
    .line 142
    new-instance v7, Lnjg;

    .line 143
    .line 144
    iget p1, v1, Lnjh;->g:I

    .line 145
    .line 146
    invoke-direct {v7, v1, p1}, Lnjg;-><init>(Lnjh;I)V

    .line 147
    .line 148
    .line 149
    new-instance v3, Lnjj;

    .line 150
    .line 151
    iget-object v5, v1, Lnjh;->b:Ljava/util/Set;

    .line 152
    .line 153
    iget-object v6, v1, Lnjh;->a:Lnja;

    .line 154
    .line 155
    iget-object v8, v1, Lnjh;->e:Lyce;

    .line 156
    .line 157
    iget-object v9, v1, Lnjh;->f:Lyce;

    .line 158
    .line 159
    iget-object p1, v1, Lnjh;->c:Lwza;

    .line 160
    .line 161
    const/4 p2, 0x1

    .line 162
    invoke-virtual {p1, p2}, Lwza;->f(Z)Lwze;

    .line 163
    .line 164
    .line 165
    move-result-object v10

    .line 166
    iget-object v11, v1, Lnjh;->d:Lqic;

    .line 167
    .line 168
    invoke-direct/range {v3 .. v11}, Lnjj;-><init>(Lqhw;Ljava/util/Set;Lnja;Lbaj;Lyce;Lyce;Lwze;Lqic;)V

    .line 169
    .line 170
    .line 171
    sget-object p1, Lqfy;->g:Lqev;

    .line 172
    .line 173
    new-instance p2, Lqfv;

    .line 174
    .line 175
    invoke-direct {p2, p1, v2}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 176
    .line 177
    .line 178
    new-instance p1, Lniu;

    .line 179
    .line 180
    invoke-direct {p1, v3, p2}, Lniu;-><init>(Lnjj;Lwqz;)V

    .line 181
    .line 182
    .line 183
    iput-object p1, p0, Lqfy;->h:Lniu;

    .line 184
    .line 185
    sget-object p1, Lobw;->b:Lobw;

    .line 186
    .line 187
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 188
    .line 189
    .line 190
    return-void

    .line 191
    :array_0
    .array-data 4
        0x50
        0x3c
        0x28
        0xf
        0xa
        0x5
    .end array-data
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lqfy;->h:Lniu;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lniu;->a:Lnjj;

    .line 6
    .line 7
    invoke-virtual {p0}, Lnjj;->d()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final b(Landroid/content/Context;Lqfw;Ljava/lang/String;Lysr;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lqge;)V
    .locals 8

    .line 1
    const-string v0, "keyboardContext"

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p5, :cond_1

    .line 9
    .line 10
    const-string v1, "keyboardGroupDef"

    .line 11
    .line 12
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p6, :cond_2

    .line 16
    .line 17
    const-string v1, "type"

    .line 18
    .line 19
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    new-instance v1, Lqfx;

    .line 23
    .line 24
    move-object v2, p1

    .line 25
    move-object v5, p3

    .line 26
    move-object v6, p4

    .line 27
    move-object v3, p5

    .line 28
    move-object v4, p6

    .line 29
    invoke-direct/range {v1 .. v6}, Lqfx;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Lqge;Ljava/lang/String;Lysr;)V

    .line 30
    .line 31
    .line 32
    sget-object p1, Lqfy;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p3

    .line 38
    const/16 p4, 0x8f

    .line 39
    .line 40
    const-string p5, "com/google/android/libraries/inputmethod/metadata/KeyboardDefManager"

    .line 41
    .line 42
    const-string p6, "requestKeyboardDef"

    .line 43
    .line 44
    const-string v3, "KeyboardDefManager.kt"

    .line 45
    .line 46
    invoke-interface {p3, p5, p6, p4, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p3

    .line 50
    check-cast p3, Lxhd;

    .line 51
    .line 52
    const-string p4, "requestKeyboardDef(): type=%s, info=%s"

    .line 53
    .line 54
    invoke-interface {p3, p4, v4, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    sget-object p3, Lqfy;->b:Locc;

    .line 58
    .line 59
    invoke-virtual {p3, p4, v4, v1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 63
    .line 64
    .line 65
    move-result-object p4

    .line 66
    if-nez p4, :cond_3

    .line 67
    .line 68
    invoke-static {}, Lacyo;->g()V

    .line 69
    .line 70
    .line 71
    :cond_3
    invoke-virtual {v1, p4}, Lqfx;->b(Landroid/content/Context;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-static {v1}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    invoke-static {v4, v5}, Lrxk;->b(Ljava/lang/String;I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v1, p4}, Lqfx;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    invoke-static {v1}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 87
    .line 88
    .line 89
    move-result v5

    .line 90
    invoke-static {v4, v5}, Lrxk;->b(Ljava/lang/String;I)V

    .line 91
    .line 92
    .line 93
    if-nez v2, :cond_4

    .line 94
    .line 95
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    :cond_4
    iget-object v0, p0, Lqfy;->h:Lniu;

    .line 99
    .line 100
    if-eqz v0, :cond_8

    .line 101
    .line 102
    iget-boolean v4, v1, Lqfx;->e:Z

    .line 103
    .line 104
    if-eqz v4, :cond_8

    .line 105
    .line 106
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    const/16 v4, 0xe8

    .line 111
    .line 112
    invoke-interface {p1, p5, p6, v4, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    check-cast p1, Lxhd;

    .line 117
    .line 118
    const-string p5, "requestKeyboardDef(): getOrCreate from cache, info=%s"

    .line 119
    .line 120
    invoke-interface {p1, p5, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p3, p5, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    iget-object p1, v1, Lqfx;->d:Lwze;

    .line 127
    .line 128
    iget-object p3, v1, Lqfx;->b:Ljava/lang/String;

    .line 129
    .line 130
    new-instance p5, Lnit;

    .line 131
    .line 132
    const/4 p6, 0x3

    .line 133
    invoke-direct {p5, p0, v2, v1, p6}, Lnit;-><init>(Lqfy;Landroid/content/Context;Lqfx;I)V

    .line 134
    .line 135
    .line 136
    new-instance p0, Ljava/lang/StringBuilder;

    .line 137
    .line 138
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 139
    .line 140
    .line 141
    move-object p6, p1

    .line 142
    check-cast p6, Lxei;

    .line 143
    .line 144
    invoke-virtual {p6}, Lxei;->js()Lxaf;

    .line 145
    .line 146
    .line 147
    move-result-object p6

    .line 148
    check-cast p6, Lxef;

    .line 149
    .line 150
    invoke-virtual {p6}, Lxef;->k()Lxfo;

    .line 151
    .line 152
    .line 153
    move-result-object p6

    .line 154
    const/4 v2, 0x1

    .line 155
    :goto_0
    invoke-interface {p6}, Ljava/util/Iterator;->hasNext()Z

    .line 156
    .line 157
    .line 158
    move-result v3

    .line 159
    const/4 v4, 0x0

    .line 160
    if-eqz v3, :cond_6

    .line 161
    .line 162
    invoke-interface {p6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v3

    .line 166
    check-cast v3, Ljava/util/Map$Entry;

    .line 167
    .line 168
    if-nez v2, :cond_5

    .line 169
    .line 170
    const/16 v2, 0x2c

    .line 171
    .line 172
    invoke-virtual {p0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    :cond_5
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object v2

    .line 179
    invoke-virtual {p0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    const/16 v2, 0x3d

    .line 183
    .line 184
    invoke-virtual {p0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v2

    .line 191
    invoke-virtual {p0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    move v2, v4

    .line 195
    goto :goto_0

    .line 196
    :cond_6
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    invoke-static {p0}, Lslv;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    new-instance p6, Lnit;

    .line 205
    .line 206
    invoke-direct {p6, v0, p3, p1, v4}, Lnit;-><init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V

    .line 207
    .line 208
    .line 209
    iget-object p1, v0, Lniu;->a:Lnjj;

    .line 210
    .line 211
    invoke-virtual {p1, p0, p6}, Lnjj;->c(Ljava/lang/String;Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object p6

    .line 215
    if-eqz p6, :cond_7

    .line 216
    .line 217
    new-instance p0, Lybx;

    .line 218
    .line 219
    invoke-direct {p0, p6}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 220
    .line 221
    .line 222
    goto :goto_1

    .line 223
    :cond_7
    invoke-virtual {p1, p0, p5}, Lnjj;->a(Ljava/lang/String;Ljava/util/function/Supplier;)Lycb;

    .line 224
    .line 225
    .line 226
    move-result-object p1

    .line 227
    new-instance p5, Lnis;

    .line 228
    .line 229
    invoke-direct {p5, v0, p3, p0, v4}, Lnis;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 230
    .line 231
    .line 232
    sget-object p0, Lyav;->a:Lyav;

    .line 233
    .line 234
    sget p3, Lyab;->c:I

    .line 235
    .line 236
    new-instance p3, Lyaa;

    .line 237
    .line 238
    invoke-direct {p3, p1, p5}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 239
    .line 240
    .line 241
    invoke-static {p0, p3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    invoke-interface {p1, p3, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 246
    .line 247
    .line 248
    move-object p0, p3

    .line 249
    :goto_1
    invoke-static {p0}, Lxku;->aj(Lycb;)Lycb;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    const-string p1, "nonCancellationPropagating(...)"

    .line 254
    .line 255
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    goto :goto_2

    .line 259
    :cond_8
    iget-object p1, p0, Lqfy;->f:Lyce;

    .line 260
    .line 261
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 262
    .line 263
    .line 264
    move-result-wide v5

    .line 265
    move-object v4, v1

    .line 266
    new-instance v1, Lsbj;

    .line 267
    .line 268
    const/4 v7, 0x1

    .line 269
    move-object v3, v2

    .line 270
    move-object v2, p0

    .line 271
    invoke-direct/range {v1 .. v7}, Lsbj;-><init>(Lqfy;Landroid/content/Context;Lqfx;JI)V

    .line 272
    .line 273
    .line 274
    move-object p0, v1

    .line 275
    move-object v1, v4

    .line 276
    invoke-interface {p1, p0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    const-string p1, "submit(...)"

    .line 281
    .line 282
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    :goto_2
    new-instance p1, Lmgh;

    .line 286
    .line 287
    const/16 p3, 0x13

    .line 288
    .line 289
    const/4 p5, 0x0

    .line 290
    invoke-direct {p1, v1, p4, p3, p5}, Lmgh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 291
    .line 292
    .line 293
    sget-object p3, Lyav;->a:Lyav;

    .line 294
    .line 295
    invoke-interface {p0, p1, p3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 296
    .line 297
    .line 298
    if-nez p4, :cond_9

    .line 299
    .line 300
    invoke-static {}, Lacyo;->g()V

    .line 301
    .line 302
    .line 303
    const-string p1, "applicationContext"

    .line 304
    .line 305
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    :cond_9
    if-nez p0, :cond_a

    .line 309
    .line 310
    const-string p1, "future"

    .line 311
    .line 312
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 313
    .line 314
    .line 315
    :cond_a
    new-instance p1, Lphu;

    .line 316
    .line 317
    const/4 p3, 0x4

    .line 318
    invoke-direct {p1, v1, p4, p2, p3}, Lphu;-><init>(Lqfx;Landroid/content/Context;Lqfw;I)V

    .line 319
    .line 320
    .line 321
    sget-object p2, Lnqi;->a:Lnqi;

    .line 322
    .line 323
    new-instance p3, Lybp;

    .line 324
    .line 325
    invoke-direct {p3, p0, p1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 326
    .line 327
    .line 328
    invoke-interface {p0, p3, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 329
    .line 330
    .line 331
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    const-string v0, "printer"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "syncRequest = false"

    .line 7
    .line 8
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "skipCacheForTesting = false"

    .line 12
    .line 13
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "KeyboardDef cache:"

    .line 17
    .line 18
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lqfy;->h:Lniu;

    .line 22
    .line 23
    if-eqz p0, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0, p1, p2}, Lniu;->dump(Landroid/util/Printer;Z)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const-string p0, "  disabled"

    .line 30
    .line 31
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :goto_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 35
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "KeyboardDefManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
