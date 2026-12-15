.class public final Lizc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnzf;


# static fields
.field public static final a:Lxhg;

.field public static final k:Lkii;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqhw;

.field public final d:Ljava/util/EnumMap;

.field public final e:Ljava/util/EnumMap;

.field public final f:Ljava/util/EnumMap;

.field public final g:Lizb;

.field public final h:Liyz;

.field public final i:Liyy;

.field public final j:Loki;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkii;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lizc;->k:Lkii;

    .line 7
    .line 8
    const-string v0, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolderManager"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lizc;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Loki;)V
    .locals 3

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
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "metrics"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p3, :cond_2

    .line 16
    .line 17
    const-string v0, "delegate"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Lizc;->b:Landroid/content/Context;

    .line 26
    .line 27
    iput-object p2, p0, Lizc;->c:Lqhw;

    .line 28
    .line 29
    iput-object p3, p0, Lizc;->j:Loki;

    .line 30
    .line 31
    new-instance p1, Ljava/util/EnumMap;

    .line 32
    .line 33
    const-class p2, Lqgi;

    .line 34
    .line 35
    invoke-direct {p1, p2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 36
    .line 37
    .line 38
    iput-object p1, p0, Lizc;->d:Ljava/util/EnumMap;

    .line 39
    .line 40
    new-instance p1, Ljava/util/EnumMap;

    .line 41
    .line 42
    invoke-direct {p1, p2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 43
    .line 44
    .line 45
    iput-object p1, p0, Lizc;->e:Ljava/util/EnumMap;

    .line 46
    .line 47
    new-instance p1, Ljava/util/EnumMap;

    .line 48
    .line 49
    const-class p2, Lrbl;

    .line 50
    .line 51
    invoke-direct {p1, p2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 52
    .line 53
    .line 54
    iput-object p1, p0, Lizc;->f:Ljava/util/EnumMap;

    .line 55
    .line 56
    new-instance p1, Lizb;

    .line 57
    .line 58
    invoke-direct {p1, p0}, Lizb;-><init>(Lizc;)V

    .line 59
    .line 60
    .line 61
    iput-object p1, p0, Lizc;->g:Lizb;

    .line 62
    .line 63
    new-instance p2, Liyz;

    .line 64
    .line 65
    invoke-direct {p2, p0}, Liyz;-><init>(Lizc;)V

    .line 66
    .line 67
    .line 68
    iput-object p2, p0, Lizc;->h:Liyz;

    .line 69
    .line 70
    new-instance v0, Liyy;

    .line 71
    .line 72
    const/4 v1, 0x0

    .line 73
    invoke-direct {v0, p0, v1}, Liyy;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    iput-object v0, p0, Lizc;->i:Liyy;

    .line 77
    .line 78
    invoke-virtual {p3}, Loki;->A()Lpvz;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    sget-object p3, Lqgi;->a:Lqgi;

    .line 83
    .line 84
    invoke-interface {p0, p3, p1}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 85
    .line 86
    .line 87
    sget-object p3, Lqgi;->d:Lqgi;

    .line 88
    .line 89
    invoke-interface {p0, p3, p1}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 90
    .line 91
    .line 92
    sget-object p3, Lqgi;->c:Lqgi;

    .line 93
    .line 94
    invoke-interface {p0, p3, p1}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 95
    .line 96
    .line 97
    sget-object p0, Lnqi;->a:Lnqi;

    .line 98
    .line 99
    const-string p1, "getUiExecutor(...)"

    .line 100
    .line 101
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    const-string p3, "executor"

    .line 105
    .line 106
    if-nez p0, :cond_3

    .line 107
    .line 108
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    :cond_3
    const-class v1, Lrbg;

    .line 112
    .line 113
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    invoke-virtual {v2, p2, v1, p0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 118
    .line 119
    .line 120
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    if-nez p0, :cond_4

    .line 124
    .line 125
    invoke-static {p3}, Lacyo;->i(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    :cond_4
    const-class p1, Lrbf;

    .line 129
    .line 130
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 131
    .line 132
    .line 133
    move-result-object p2

    .line 134
    invoke-virtual {p2, v0, p1, p0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 135
    .line 136
    .line 137
    return-void
.end method


# virtual methods
.method public final a(Lqgi;)Liyx;
    .locals 1

    .line 1
    iget-object p0, p0, Lizc;->d:Ljava/util/EnumMap;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Liyx;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Liyx;->h:Liyr;

    .line 13
    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    :cond_0
    move-object p0, p1

    .line 17
    :cond_1
    return-object p0
.end method

.method public final b(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lizc;->a(Lqgi;)Liyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Liyx;->e:Landroid/view/View;

    .line 8
    .line 9
    if-ne p1, p2, :cond_0

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    iput-object p1, p0, Liyx;->h:Liyr;

    .line 13
    .line 14
    const/4 p2, 0x0

    .line 15
    iput p2, p0, Liyx;->i:I

    .line 16
    .line 17
    iput-object p1, p0, Liyx;->e:Landroid/view/View;

    .line 18
    .line 19
    iput-object p1, p0, Liyx;->f:Landroid/view/View;

    .line 20
    .line 21
    iput-boolean p2, p0, Liyx;->j:Z

    .line 22
    .line 23
    iget-object p2, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 24
    .line 25
    invoke-virtual {p2}, Ljava/util/EnumMap;->clear()V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Liyx;->g:Landroid/view/View;

    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final c(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lizc;->a(Lqgi;)Liyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p1, p0, Liyx;->e:Landroid/view/View;

    .line 8
    .line 9
    if-ne p1, p2, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Liyx;->b()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Liyx;->d()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final d(Lqgi;Landroid/view/View;Z)V
    .locals 7

    .line 1
    invoke-virtual {p0, p1}, Lizc;->a(Lqgi;)Liyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_8

    .line 6
    .line 7
    iget-object v1, v0, Liyx;->e:Landroid/view/View;

    .line 8
    .line 9
    if-ne v1, p2, :cond_8

    .line 10
    .line 11
    iget-object p2, v0, Liyx;->c:Lqgi;

    .line 12
    .line 13
    sget-object v1, Lqgi;->c:Lqgi;

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    if-eq p2, v1, :cond_0

    .line 17
    .line 18
    iput-boolean v2, v0, Liyx;->j:Z

    .line 19
    .line 20
    :cond_0
    iput-boolean v2, v0, Liyx;->k:Z

    .line 21
    .line 22
    const-string p2, "next(...)"

    .line 23
    .line 24
    if-nez p3, :cond_1

    .line 25
    .line 26
    invoke-virtual {v0}, Liyx;->d()V

    .line 27
    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_1
    iget-object p3, v0, Liyx;->m:Ljava/util/EnumMap;

    .line 31
    .line 32
    invoke-virtual {p3}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-eqz v2, :cond_2

    .line 45
    .line 46
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-static {v2, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    check-cast v2, Lizg;

    .line 54
    .line 55
    invoke-virtual {v2}, Lizg;->g()V

    .line 56
    .line 57
    .line 58
    const/4 v3, 0x1

    .line 59
    iput v3, v2, Lizg;->d:I

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_2
    iget-object v1, v0, Liyx;->n:Ljava/util/EnumMap;

    .line 63
    .line 64
    invoke-virtual {v1, p3}, Ljava/util/EnumMap;->putAll(Ljava/util/Map;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p3}, Ljava/util/EnumMap;->clear()V

    .line 68
    .line 69
    .line 70
    :goto_1
    sget-object p3, Lqgi;->d:Lqgi;

    .line 71
    .line 72
    if-ne p1, p3, :cond_8

    .line 73
    .line 74
    sget-object p1, Lqgi;->a:Lqgi;

    .line 75
    .line 76
    invoke-virtual {p0, p1}, Lizc;->a(Lqgi;)Liyx;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    if-eqz p1, :cond_8

    .line 81
    .line 82
    iget-boolean p3, p1, Liyx;->k:Z

    .line 83
    .line 84
    if-nez p3, :cond_3

    .line 85
    .line 86
    iget-boolean p3, p1, Liyx;->j:Z

    .line 87
    .line 88
    if-eqz p3, :cond_8

    .line 89
    .line 90
    :cond_3
    iget-object p3, p1, Liyx;->m:Ljava/util/EnumMap;

    .line 91
    .line 92
    invoke-virtual {p3}, Ljava/util/EnumMap;->isEmpty()Z

    .line 93
    .line 94
    .line 95
    move-result p3

    .line 96
    if-eqz p3, :cond_8

    .line 97
    .line 98
    iget-object p3, p1, Liyx;->n:Ljava/util/EnumMap;

    .line 99
    .line 100
    invoke-virtual {p3}, Ljava/util/EnumMap;->isEmpty()Z

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    if-eqz v1, :cond_8

    .line 105
    .line 106
    new-instance v1, Ljava/util/EnumMap;

    .line 107
    .line 108
    const-class v2, Lrbl;

    .line 109
    .line 110
    invoke-direct {v1, v2}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 111
    .line 112
    .line 113
    iget-object v0, v0, Liyx;->n:Ljava/util/EnumMap;

    .line 114
    .line 115
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 124
    .line 125
    .line 126
    move-result v3

    .line 127
    if-eqz v3, :cond_6

    .line 128
    .line 129
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    invoke-static {v3, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    check-cast v3, Lizg;

    .line 137
    .line 138
    invoke-virtual {v3}, Lizg;->a()Lrbl;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    invoke-static {v4}, Lrfl;->e(Lrbl;)Z

    .line 143
    .line 144
    .line 145
    move-result v4

    .line 146
    if-eqz v4, :cond_5

    .line 147
    .line 148
    iget-object v4, p0, Lizc;->b:Landroid/content/Context;

    .line 149
    .line 150
    invoke-virtual {v3}, Lizg;->a()Lrbl;

    .line 151
    .line 152
    .line 153
    move-result-object v5

    .line 154
    iget-object v6, p1, Liyx;->c:Lqgi;

    .line 155
    .line 156
    invoke-static {v4, v5, v6}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    if-eqz v4, :cond_5

    .line 161
    .line 162
    invoke-virtual {v3}, Lizg;->a()Lrbl;

    .line 163
    .line 164
    .line 165
    move-result-object v4

    .line 166
    iget-object v5, p0, Lizc;->e:Ljava/util/EnumMap;

    .line 167
    .line 168
    invoke-virtual {v5, v6}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v5

    .line 172
    check-cast v5, Ljava/util/EnumMap;

    .line 173
    .line 174
    if-eqz v5, :cond_4

    .line 175
    .line 176
    invoke-virtual {v3}, Lizg;->a()Lrbl;

    .line 177
    .line 178
    .line 179
    move-result-object v6

    .line 180
    invoke-virtual {v5, v6}, Ljava/util/EnumMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v5

    .line 184
    check-cast v5, Lizg;

    .line 185
    .line 186
    if-eqz v5, :cond_4

    .line 187
    .line 188
    move-object v3, v5

    .line 189
    :cond_4
    invoke-interface {v1, v4, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    :cond_5
    goto :goto_2

    .line 193
    :cond_6
    invoke-virtual {p3, v1}, Ljava/util/EnumMap;->putAll(Ljava/util/Map;)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {p1}, Liyx;->i()Z

    .line 197
    .line 198
    .line 199
    move-result p0

    .line 200
    if-eqz p0, :cond_7

    .line 201
    .line 202
    invoke-virtual {v0}, Ljava/util/EnumMap;->keySet()Ljava/util/Set;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    invoke-virtual {v1}, Ljava/util/EnumMap;->keySet()Ljava/util/Set;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    const-string p2, "<get-keys>(...)"

    .line 211
    .line 212
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    invoke-interface {p0, p1}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 216
    .line 217
    .line 218
    goto :goto_3

    .line 219
    :cond_7
    invoke-virtual {p3}, Ljava/util/EnumMap;->clear()V

    .line 220
    .line 221
    .line 222
    :cond_8
    :goto_3
    return-void
.end method

.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 3

    .line 1
    const-string v0, "cursorAnchorInfo"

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
    sget-object v1, Lqgi;->c:Lqgi;

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Lizc;->a(Lqgi;)Liyx;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    if-eqz v1, :cond_3

    .line 15
    .line 16
    iget-object p0, p0, Lizc;->b:Landroid/content/Context;

    .line 17
    .line 18
    if-nez p0, :cond_1

    .line 19
    .line 20
    const-string v2, "context"

    .line 21
    .line 22
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    :cond_1
    if-nez p1, :cond_2

    .line 26
    .line 27
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    :cond_2
    iget-object v0, v1, Liyx;->h:Liyr;

    .line 31
    .line 32
    if-eqz v0, :cond_3

    .line 33
    .line 34
    iget-boolean v0, v1, Liyx;->k:Z

    .line 35
    .line 36
    if-eqz v0, :cond_3

    .line 37
    .line 38
    invoke-static {p0, p1}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-eqz p0, :cond_3

    .line 43
    .line 44
    iput-object p1, v1, Liyx;->p:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 45
    .line 46
    :cond_3
    return-void
.end method
