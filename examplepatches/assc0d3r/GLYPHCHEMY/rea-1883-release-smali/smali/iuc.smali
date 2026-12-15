.class public final Liuc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lqzm;

.field public final c:Lkot;

.field public final d:Lknn;

.field public e:Z

.field public final f:Liqf;

.field public final g:Loki;

.field private final h:Lxyt;

.field private final i:Llhc;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/ui/UniversalDictationUiProxy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liuc;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loki;Lqzm;Liqf;)V
    .locals 1

    .line 1
    new-instance v0, Llhc;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Llhc;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Liuc;->g:Loki;

    .line 10
    .line 11
    iput-object p2, p0, Liuc;->b:Lqzm;

    .line 12
    .line 13
    iput-object p3, p0, Liuc;->f:Liqf;

    .line 14
    .line 15
    iput-object v0, p0, Liuc;->i:Llhc;

    .line 16
    .line 17
    new-instance p2, Lxyt;

    .line 18
    .line 19
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object p2, p0, Liuc;->h:Lxyt;

    .line 23
    .line 24
    new-instance p2, Lkot;

    .line 25
    .line 26
    invoke-direct {p2, p1}, Lkot;-><init>(Loki;)V

    .line 27
    .line 28
    .line 29
    iput-object p2, p0, Liuc;->c:Lkot;

    .line 30
    .line 31
    new-instance p1, Lknn;

    .line 32
    .line 33
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Liuc;->d:Lknn;

    .line 37
    .line 38
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Liuc;->c:Lkot;

    .line 2
    .line 3
    invoke-virtual {p0}, Lkot;->g()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Liuc;->h:Lxyt;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxyt;->e()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lkyk;)V
    .locals 2

    .line 1
    sget-object v0, Lkyk;->a:Lkyk;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lkyk;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Liuc;->f:Liqf;

    .line 10
    .line 11
    new-instance v0, List;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, p1, v1}, List;-><init>(Ljava/lang/Enum;I)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Liqf;->h:Litc;

    .line 18
    .line 19
    check-cast p0, Lisv;

    .line 20
    .line 21
    const-string p1, "sending keyboard tip event"

    .line 22
    .line 23
    invoke-virtual {p0, p1, v0}, Lisv;->d(Ljava/lang/String;Lisu;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final d(ZZ)V
    .locals 0

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    invoke-static {}, Lmvm;->c()Z

    .line 4
    .line 5
    .line 6
    move-result p2

    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Liuc;->f:Liqf;

    .line 10
    .line 11
    sget-object p2, Lqgi;->b:Lqgi;

    .line 12
    .line 13
    iget-object p0, p0, Liqf;->D:Loki;

    .line 14
    .line 15
    invoke-virtual {p0, p1, p2}, Loki;->ai(ZLqgi;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method final e(Landroid/content/Context;Lkyt;ILjava/util/function/BiFunction;)V
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    new-instance v1, Ldis;

    .line 5
    .line 6
    invoke-direct {v1, p1, v0}, Ldis;-><init>(Ljava/lang/Object;[B)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v1}, Ldis;->j()Lkyt;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {v1, p2}, Ldis;->i(Lkyt;Lkyt;)Lkyt;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    :cond_0
    invoke-static {}, Lmtq;->y()Z

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    xor-int/lit8 v2, v1, 0x1

    .line 22
    .line 23
    iget-object v3, p0, Liuc;->i:Llhc;

    .line 24
    .line 25
    if-nez v1, :cond_2

    .line 26
    .line 27
    iget-object v1, v3, Llhc;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v1, Loki;

    .line 30
    .line 31
    invoke-virtual {v1}, Loki;->A()Lpvz;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    sget-object v4, Lqgi;->d:Lqgi;

    .line 36
    .line 37
    invoke-interface {v3, v4}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    if-nez v3, :cond_1

    .line 42
    .line 43
    sget-object v1, Lkpm;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Lxhd;

    .line 50
    .line 51
    const/16 v3, 0x21

    .line 52
    .line 53
    const-string v4, "WidgetPopupMenuViewContainer.java"

    .line 54
    .line 55
    const-string v5, "com/google/android/apps/inputmethod/libs/universaldictation/ui/viewcontainer/WidgetPopupMenuViewContainer"

    .line 56
    .line 57
    const-string v6, "create"

    .line 58
    .line 59
    invoke-interface {v1, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    check-cast v1, Lxhd;

    .line 64
    .line 65
    const-string v3, "widgetKeyboardView is null [SDG]"

    .line 66
    .line 67
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_1
    new-instance v0, Lkpm;

    .line 72
    .line 73
    invoke-virtual {v1}, Loki;->j()Landroid/content/Context;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    invoke-virtual {v1}, Loki;->E()Lqxf;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-direct {v0, v4, v1, v3}, Lkpm;-><init>(Landroid/content/Context;Lqxf;Landroid/view/View;)V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_2
    iget-object v0, v3, Llhc;->a:Ljava/lang/Object;

    .line 86
    .line 87
    new-instance v1, Lkpf;

    .line 88
    .line 89
    check-cast v0, Loki;

    .line 90
    .line 91
    invoke-direct {v1, v0}, Lkpf;-><init>(Loki;)V

    .line 92
    .line 93
    .line 94
    move-object v0, v1

    .line 95
    :goto_0
    iget-object v1, p2, Lkyt;->c:Laaxu;

    .line 96
    .line 97
    invoke-interface {v1}, Laaxu;->size()I

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    invoke-static {v1}, Lwze;->g(I)Lwza;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    iget-object v3, p2, Lkyt;->c:Laaxu;

    .line 106
    .line 107
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 112
    .line 113
    .line 114
    move-result v4

    .line 115
    const/4 v5, 0x1

    .line 116
    if-eqz v4, :cond_3

    .line 117
    .line 118
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    check-cast v4, Lkys;

    .line 123
    .line 124
    iget-object v6, v4, Lkys;->c:Laaxu;

    .line 125
    .line 126
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 127
    .line 128
    .line 129
    move-result-object v6

    .line 130
    new-instance v7, Livj;

    .line 131
    .line 132
    invoke-direct {v7, p0, v5}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 133
    .line 134
    .line 135
    invoke-interface {v6, v7}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 136
    .line 137
    .line 138
    move-result-object v5

    .line 139
    sget-object v6, Lwwd;->a:Lj$/util/stream/Collector;

    .line 140
    .line 141
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v5

    .line 145
    check-cast v5, Lwyx;

    .line 146
    .line 147
    iget-object v4, v4, Lkys;->b:Ljava/lang/String;

    .line 148
    .line 149
    invoke-virtual {v1, v4, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_3
    iget-object v3, p0, Liuc;->c:Lkot;

    .line 154
    .line 155
    iget-object p2, p2, Lkyt;->b:Ljava/lang/String;

    .line 156
    .line 157
    invoke-virtual {v1, v5}, Lwza;->f(Z)Lwze;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    new-instance v4, Litz;

    .line 162
    .line 163
    invoke-direct {v4, p0, v2, p4}, Litz;-><init>(Liuc;ZLjava/util/function/BiFunction;)V

    .line 164
    .line 165
    .line 166
    new-instance v5, Liua;

    .line 167
    .line 168
    invoke-direct {v5, p0, p4, v2}, Liua;-><init>(Liuc;Ljava/util/function/BiFunction;Z)V

    .line 169
    .line 170
    .line 171
    iput-object p1, v3, Lkot;->c:Landroid/content/Context;

    .line 172
    .line 173
    iput-object p2, v3, Lkot;->f:Ljava/lang/String;

    .line 174
    .line 175
    iput-object v1, v3, Lkot;->g:Lwze;

    .line 176
    .line 177
    iput p3, v3, Lkot;->h:I

    .line 178
    .line 179
    iput-boolean v2, v3, Lkot;->e:Z

    .line 180
    .line 181
    invoke-virtual {v3}, Lkot;->g()V

    .line 182
    .line 183
    .line 184
    if-nez v0, :cond_4

    .line 185
    .line 186
    sget-object p0, Lkot;->a:Lxhg;

    .line 187
    .line 188
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    check-cast p0, Lxhd;

    .line 193
    .line 194
    const/16 p1, 0xc9

    .line 195
    .line 196
    const-string p2, "LearningCenterController.java"

    .line 197
    .line 198
    const-string p3, "com/google/android/apps/inputmethod/libs/universaldictation/ui/learningcenter/LearningCenterController"

    .line 199
    .line 200
    const-string p4, "showOverlayLearningCenter"

    .line 201
    .line 202
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    check-cast p0, Lxhd;

    .line 207
    .line 208
    const-string p1, "Container is null [SDG] [UD]"

    .line 209
    .line 210
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    goto :goto_2

    .line 214
    :cond_4
    iput-object v4, v3, Lkot;->i:Ljava/lang/Runnable;

    .line 215
    .line 216
    iput-object v5, v3, Lkot;->j:Ljava/lang/Runnable;

    .line 217
    .line 218
    new-instance p0, Lkfa;

    .line 219
    .line 220
    const/16 p1, 0x13

    .line 221
    .line 222
    invoke-direct {p0, v3, p1}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 223
    .line 224
    .line 225
    invoke-interface {v0, v3, p0}, Lkpl;->j(Lkpk;Ljava/lang/Runnable;)Z

    .line 226
    .line 227
    .line 228
    move-result p0

    .line 229
    if-eqz p0, :cond_5

    .line 230
    .line 231
    iput-object v0, v3, Lkot;->d:Lkpl;

    .line 232
    .line 233
    :cond_5
    :goto_2
    return-void
.end method

.method public final f(Landroid/content/Context;Letf;Lkyk;Lkyk;)V
    .locals 7

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Liuc;->i:Llhc;

    .line 4
    .line 5
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    new-instance v2, Lkpg;

    .line 8
    .line 9
    check-cast v0, Loki;

    .line 10
    .line 11
    invoke-direct {v2, p1, v0}, Lkpg;-><init>(Landroid/content/Context;Loki;)V

    .line 12
    .line 13
    .line 14
    const v6, 0x7f0e0822

    .line 15
    .line 16
    .line 17
    move-object v1, p0

    .line 18
    move-object v3, p2

    .line 19
    move-object v4, p3

    .line 20
    move-object v5, p4

    .line 21
    invoke-virtual/range {v1 .. v6}, Liuc;->g(Lkpl;Letf;Lkyk;Lkyk;I)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method final g(Lkpl;Letf;Lkyk;Lkyk;I)V
    .locals 7

    .line 1
    iget-object v2, p2, Letf;->c:Ljava/lang/String;

    .line 2
    .line 3
    iget v0, p2, Letf;->b:I

    .line 4
    .line 5
    and-int/lit8 v0, v0, 0x1

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p2, Letf;->e:Laawq;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Laawq;->a:Laawq;

    .line 14
    .line 15
    :cond_0
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    :goto_0
    move-object v3, v0

    .line 25
    iget-boolean p2, p2, Letf;->d:Z

    .line 26
    .line 27
    const/4 v6, 0x0

    .line 28
    if-eqz p2, :cond_2

    .line 29
    .line 30
    new-instance p2, Liov;

    .line 31
    .line 32
    const/16 v0, 0x12

    .line 33
    .line 34
    invoke-direct {p2, p0, p3, v0}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    move-object v4, p2

    .line 38
    goto :goto_1

    .line 39
    :cond_2
    move-object v4, v6

    .line 40
    :goto_1
    iget-object p2, p0, Liuc;->h:Lxyt;

    .line 41
    .line 42
    new-instance v5, Liov;

    .line 43
    .line 44
    const/16 p3, 0x13

    .line 45
    .line 46
    invoke-direct {v5, p0, p4, p3}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p2}, Lxyt;->e()V

    .line 50
    .line 51
    .line 52
    iput-object p1, p2, Lxyt;->a:Ljava/lang/Object;

    .line 53
    .line 54
    new-instance v0, Lknu;

    .line 55
    .line 56
    move v1, p5

    .line 57
    invoke-direct/range {v0 .. v5}, Lknu;-><init>(ILjava/lang/String;Lj$/util/Optional;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 58
    .line 59
    .line 60
    invoke-interface {p1, v0, v6}, Lkpl;->j(Lkpk;Ljava/lang/Runnable;)Z

    .line 61
    .line 62
    .line 63
    return-void
.end method
