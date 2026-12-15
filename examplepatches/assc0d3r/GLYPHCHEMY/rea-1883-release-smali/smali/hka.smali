.class public final Lhka;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Lpho;

.field public final c:Loya;

.field public final d:Lhkc;

.field public final e:Ljava/util/Map;

.field public f:Ljava/util/function/Consumer;

.field public final g:Ljava/util/Set;

.field public final h:Lpjq;

.field public final i:Loki;

.field private final j:Lmtp;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/hint/TooltipManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhka;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loki;Loya;Lhkc;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhka;->g:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Lhjx;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lhjx;-><init>(Lhka;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lhka;->j:Lmtp;

    .line 17
    .line 18
    new-instance v1, Lpjr;

    .line 19
    .line 20
    invoke-direct {v1}, Lpjq;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v1, p0, Lhka;->h:Lpjq;

    .line 24
    .line 25
    iput-object p1, p0, Lhka;->i:Loki;

    .line 26
    .line 27
    new-instance p1, Ljava/util/HashMap;

    .line 28
    .line 29
    invoke-direct {p1}, Ljava/util/HashMap;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Lhka;->e:Ljava/util/Map;

    .line 33
    .line 34
    iput-object p2, p0, Lhka;->c:Loya;

    .line 35
    .line 36
    iput-object p3, p0, Lhka;->d:Lhkc;

    .line 37
    .line 38
    sget-object p0, Lnqi;->a:Lnqi;

    .line 39
    .line 40
    invoke-virtual {v0, p0}, Lmtp;->c(Ljava/util/concurrent/Executor;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public static a(ILoys;Landroid/view/View;)Landroid/animation/Animator;
    .locals 1

    .line 1
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0, p0}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    invoke-interface {p1, p0, p2}, Loys;->a(Landroid/animation/Animator;Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    invoke-virtual {p0, p2}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    return-object p0
.end method

.method public static h(Loyz;Landroid/view/View;)V
    .locals 0

    .line 1
    iget-object p0, p0, Loyz;->f:Loyy;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Loyy;->a(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public static i(Loyz;Loyr;)V
    .locals 0

    .line 1
    iget-object p0, p0, Loyz;->B:Ljava/util/function/Consumer;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public static j(Loyz;)V
    .locals 0

    .line 1
    iget-object p0, p0, Loyz;->C:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method private static l(Lqxf;Landroid/view/View;Landroid/view/View;Landroid/animation/Animator;Z)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p3, p4}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 2
    .line 3
    .line 4
    if-eqz p2, :cond_0

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    const/4 p3, 0x1

    .line 8
    invoke-interface {p0, p2, p1, p3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/String;)Loyz;
    .locals 0

    .line 1
    iget-object p0, p0, Lhka;->e:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lhjz;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object p0, p0, Lhjz;->a:Loyz;

    .line 14
    .line 15
    :goto_0
    return-object p0
.end method

.method public final c(Loyz;Landroid/view/View;ZZLoyr;Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lhka;->c:Loya;

    .line 2
    .line 3
    iget-object v0, p1, Loyz;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Loya;->c(Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lhka;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxhd;

    .line 18
    .line 19
    const/16 p1, 0x308

    .line 20
    .line 21
    const-string p2, "TooltipManager.java"

    .line 22
    .line 23
    const-string p3, "com/google/android/apps/inputmethod/libs/hint/TooltipManager"

    .line 24
    .line 25
    const-string p4, "dismissBanner"

    .line 26
    .line 27
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p1, "dismissBanner(): tooltip %s not displaying."

    .line 34
    .line 35
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    invoke-static {p6}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const/4 v1, 0x0

    .line 43
    if-eqz p4, :cond_1

    .line 44
    .line 45
    iget p4, p1, Loyz;->m:I

    .line 46
    .line 47
    if-eqz p4, :cond_1

    .line 48
    .line 49
    iget-object v1, p1, Loyz;->n:Loys;

    .line 50
    .line 51
    invoke-static {p4, v1, p2}, Lhka;->a(ILoys;Landroid/view/View;)Landroid/animation/Animator;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    :cond_1
    invoke-virtual {p0, v0, v1, p3, p6}, Loya;->b(Ljava/lang/String;Landroid/animation/Animator;ZLjava/lang/Runnable;)V

    .line 56
    .line 57
    .line 58
    invoke-static {p1, p5}, Lhka;->i(Loyz;Loyr;)V

    .line 59
    .line 60
    .line 61
    :goto_0
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhka;->j:Lmtp;

    .line 2
    .line 3
    invoke-virtual {v0}, Lmtp;->g()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhka;->c:Loya;

    .line 7
    .line 8
    invoke-virtual {p0}, Loya;->close()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final d(Ljava/lang/String;ZZLoyr;Ljava/lang/Runnable;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lhka;->e:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lhjz;

    .line 8
    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    invoke-static {p5}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    iget-object v2, p1, Lhjz;->b:Landroid/view/View;

    .line 16
    .line 17
    const-string v0, "TooltipManager.java"

    .line 18
    .line 19
    const-string v1, "com/google/android/apps/inputmethod/libs/hint/TooltipManager"

    .line 20
    .line 21
    if-nez v2, :cond_1

    .line 22
    .line 23
    sget-object p0, Lhka;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lxhd;

    .line 30
    .line 31
    const-string p1, "dismissTooltip"

    .line 32
    .line 33
    const/16 p2, 0x125

    .line 34
    .line 35
    invoke-interface {p0, v1, p1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const-string p1, "dismissPopupTooltip(): tooltipView not inflated."

    .line 42
    .line 43
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    invoke-static {p5}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :cond_1
    iget-object v3, p1, Lhjz;->c:Landroid/view/View;

    .line 51
    .line 52
    const/4 v4, 0x0

    .line 53
    invoke-virtual {v2, v4}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 54
    .line 55
    .line 56
    invoke-static {v2, v4}, Lboz;->s(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 57
    .line 58
    .line 59
    const/4 v5, 0x2

    .line 60
    invoke-virtual {v2, v5}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 61
    .line 62
    .line 63
    iget-object p1, p1, Lhjz;->a:Loyz;

    .line 64
    .line 65
    iget-object v6, p1, Loyz;->b:Loyw;

    .line 66
    .line 67
    invoke-virtual {v6}, Loyw;->ordinal()I

    .line 68
    .line 69
    .line 70
    move-result v6

    .line 71
    const/4 v7, 0x1

    .line 72
    if-eqz v6, :cond_b

    .line 73
    .line 74
    if-eq v6, v7, :cond_a

    .line 75
    .line 76
    if-eq v6, v5, :cond_2

    .line 77
    .line 78
    const/4 v5, 0x3

    .line 79
    if-eq v6, v5, :cond_b

    .line 80
    .line 81
    const/4 v5, 0x4

    .line 82
    if-eq v6, v5, :cond_b

    .line 83
    .line 84
    return-void

    .line 85
    :cond_2
    iget-object p0, p0, Lhka;->d:Lhkc;

    .line 86
    .line 87
    iget-object v3, p1, Loyz;->a:Ljava/lang/String;

    .line 88
    .line 89
    iget-object v5, p0, Lhkc;->d:Ljava/lang/String;

    .line 90
    .line 91
    invoke-static {v5, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 92
    .line 93
    .line 94
    move-result v5

    .line 95
    const-string v6, "dismissNotice"

    .line 96
    .line 97
    if-nez v5, :cond_3

    .line 98
    .line 99
    sget-object p0, Lhka;->a:Lxhg;

    .line 100
    .line 101
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Lxhd;

    .line 106
    .line 107
    const/16 p1, 0x2a7

    .line 108
    .line 109
    invoke-interface {p0, v1, v6, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    check-cast p0, Lxhd;

    .line 114
    .line 115
    const-string p1, "Tooltip %s is not displaying."

    .line 116
    .line 117
    invoke-interface {p0, p1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 118
    .line 119
    .line 120
    invoke-static {p5}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :cond_3
    if-eqz p3, :cond_4

    .line 125
    .line 126
    iget p3, p1, Loyz;->m:I

    .line 127
    .line 128
    if-eqz p3, :cond_4

    .line 129
    .line 130
    iget-object v0, p1, Loyz;->n:Loys;

    .line 131
    .line 132
    invoke-static {p3, v0, v2}, Lhka;->a(ILoys;Landroid/view/View;)Landroid/animation/Animator;

    .line 133
    .line 134
    .line 135
    move-result-object p3

    .line 136
    goto :goto_0

    .line 137
    :cond_4
    move-object p3, v4

    .line 138
    :goto_0
    iget-object v0, p0, Lhkc;->d:Ljava/lang/String;

    .line 139
    .line 140
    invoke-static {v3, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    const-string v1, "com/google/android/apps/inputmethod/libs/hint/notice/NoticeController"

    .line 145
    .line 146
    const-string v2, "NoticeController.java"

    .line 147
    .line 148
    if-nez v0, :cond_5

    .line 149
    .line 150
    sget-object p2, Lhkc;->a:Lxhg;

    .line 151
    .line 152
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object p2

    .line 156
    check-cast p2, Lxhd;

    .line 157
    .line 158
    const/16 p3, 0x5a

    .line 159
    .line 160
    invoke-interface {p2, v1, v6, p3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object p2

    .line 164
    check-cast p2, Lxhd;

    .line 165
    .line 166
    iget-object p0, p0, Lhkc;->d:Ljava/lang/String;

    .line 167
    .line 168
    const-string p3, "id [%s] doesn\'t match displaying notice id [%s]"

    .line 169
    .line 170
    invoke-interface {p2, p3, v3, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    invoke-static {p5}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 174
    .line 175
    .line 176
    goto :goto_2

    .line 177
    :cond_5
    invoke-virtual {p0}, Lhkc;->a()Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    if-nez v0, :cond_6

    .line 182
    .line 183
    sget-object p0, Lhkc;->a:Lxhg;

    .line 184
    .line 185
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Lxhd;

    .line 190
    .line 191
    const/16 p2, 0x61

    .line 192
    .line 193
    invoke-interface {p0, v1, v6, p2, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    check-cast p0, Lxhd;

    .line 198
    .line 199
    const-string p2, "Failed to get noticeHolderView"

    .line 200
    .line 201
    invoke-interface {p0, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    invoke-static {p5}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 205
    .line 206
    .line 207
    goto :goto_2

    .line 208
    :cond_6
    if-eqz p2, :cond_7

    .line 209
    .line 210
    iget-object p2, p0, Lhkc;->c:Landroid/animation/Animator;

    .line 211
    .line 212
    if-eqz p2, :cond_7

    .line 213
    .line 214
    invoke-virtual {p2}, Landroid/animation/Animator;->isRunning()Z

    .line 215
    .line 216
    .line 217
    move-result p2

    .line 218
    if-eqz p2, :cond_7

    .line 219
    .line 220
    iget-object p2, p0, Lhkc;->c:Landroid/animation/Animator;

    .line 221
    .line 222
    invoke-virtual {p2}, Landroid/animation/Animator;->cancel()V

    .line 223
    .line 224
    .line 225
    :cond_7
    iget-object p2, p0, Lhkc;->b:Landroid/view/View;

    .line 226
    .line 227
    if-eqz p2, :cond_9

    .line 228
    .line 229
    if-eqz p3, :cond_8

    .line 230
    .line 231
    new-instance v1, Lhkb;

    .line 232
    .line 233
    invoke-direct {v1, p0, v0, p2, p5}, Lhkb;-><init>(Lhkc;Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;Landroid/view/View;Ljava/lang/Runnable;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {p3, v1}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 237
    .line 238
    .line 239
    invoke-virtual {p3}, Landroid/animation/Animator;->start()V

    .line 240
    .line 241
    .line 242
    goto :goto_1

    .line 243
    :cond_8
    invoke-virtual {p0, v0, p2}, Lhkc;->b(Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;Landroid/view/View;)V

    .line 244
    .line 245
    .line 246
    invoke-static {p5}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 247
    .line 248
    .line 249
    goto :goto_1

    .line 250
    :cond_9
    invoke-static {p5}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 251
    .line 252
    .line 253
    :goto_1
    iput-object v4, p0, Lhkc;->c:Landroid/animation/Animator;

    .line 254
    .line 255
    iput-object v4, p0, Lhkc;->d:Ljava/lang/String;

    .line 256
    .line 257
    iput-object v4, p0, Lhkc;->b:Landroid/view/View;

    .line 258
    .line 259
    :goto_2
    invoke-static {p1, p4}, Lhka;->i(Loyz;Loyr;)V

    .line 260
    .line 261
    .line 262
    goto :goto_3

    .line 263
    :cond_a
    move-object v0, p0

    .line 264
    move-object v1, p1

    .line 265
    move v3, p2

    .line 266
    move v4, p3

    .line 267
    move-object v5, p4

    .line 268
    move-object v6, p5

    .line 269
    invoke-virtual/range {v0 .. v6}, Lhka;->c(Loyz;Landroid/view/View;ZZLoyr;Ljava/lang/Runnable;)V

    .line 270
    .line 271
    .line 272
    goto :goto_3

    .line 273
    :cond_b
    move v5, p3

    .line 274
    move-object p3, p1

    .line 275
    move p1, p2

    .line 276
    move p2, v5

    .line 277
    move-object v5, p4

    .line 278
    move-object v6, p5

    .line 279
    iget-object p0, p0, Lhka;->i:Loki;

    .line 280
    .line 281
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 282
    .line 283
    .line 284
    move-result-object p0

    .line 285
    invoke-interface {p0, v2}, Lqxf;->A(Landroid/view/View;)Z

    .line 286
    .line 287
    .line 288
    move-result p4

    .line 289
    if-nez p4, :cond_c

    .line 290
    .line 291
    invoke-static {p0, v2, v3, v4, v7}, Lhka;->l(Lqxf;Landroid/view/View;Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 292
    .line 293
    .line 294
    sget-object p0, Lhka;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    check-cast p0, Lxhd;

    .line 301
    .line 302
    const-string p1, "dismissPopupTooltip"

    .line 303
    .line 304
    const/16 p2, 0x260

    .line 305
    .line 306
    invoke-interface {p0, v1, p1, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    check-cast p0, Lxhd;

    .line 311
    .line 312
    iget-object p1, p3, Loyz;->a:Ljava/lang/String;

    .line 313
    .line 314
    const-string p2, "dismissPopupTooltip(): tooltip %s not displaying."

    .line 315
    .line 316
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 317
    .line 318
    .line 319
    invoke-static {v6}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 320
    .line 321
    .line 322
    goto :goto_3

    .line 323
    :cond_c
    if-eqz p2, :cond_d

    .line 324
    .line 325
    iget p2, p3, Loyz;->m:I

    .line 326
    .line 327
    if-eqz p2, :cond_d

    .line 328
    .line 329
    iget-object p4, p3, Loyz;->n:Loys;

    .line 330
    .line 331
    invoke-static {p2, p4, v2}, Lhka;->a(ILoys;Landroid/view/View;)Landroid/animation/Animator;

    .line 332
    .line 333
    .line 334
    move-result-object v4

    .line 335
    :cond_d
    invoke-static {p0, v2, v3, v4, p1}, Lhka;->l(Lqxf;Landroid/view/View;Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 336
    .line 337
    .line 338
    invoke-static {p3, v5}, Lhka;->i(Loyz;Loyr;)V

    .line 339
    .line 340
    .line 341
    invoke-static {v6}, Lslw;->x(Ljava/lang/Runnable;)V

    .line 342
    .line 343
    .line 344
    :goto_3
    return-void
.end method

.method public final e(Loyz;I)V
    .locals 0

    .line 1
    iget-object p0, p1, Loyz;->E:Loyt;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p2}, Loyt;->a(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final f(Ljava/lang/String;I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhka;->e:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lhjz;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lhjz;->a:Loyz;

    .line 12
    .line 13
    iget-object p0, p0, Loyz;->E:Loyt;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-interface {p0, p2}, Loyt;->a(I)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final g(Ljava/lang/String;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhka;->e:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lhjz;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lhjz;->b:Landroid/view/View;

    .line 12
    .line 13
    invoke-static {v0, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p2

    .line 17
    if-eqz p2, :cond_1

    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Lhka;->g:Ljava/util/Set;

    .line 20
    .line 21
    invoke-interface {p0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public final k(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhka;->g:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhka;->e:Ljava/util/Map;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    return-void
.end method
