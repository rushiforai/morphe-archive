.class public final Lfni;
.super Lfmo;
.source "PG"


# static fields
.field public static final j:Lxhg;

.field public static final k:Lj$/time/Duration;


# instance fields
.field public l:Lycb;

.field public m:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

.field public n:Lycb;

.field public o:Lfnc;

.field public p:Ljava/lang/Runnable;

.field private final q:Lqxf;

.field private final r:Lpfg;

.field private s:Landroid/view/View;

.field private t:Ljava/util/concurrent/ScheduledFuture;

.field private final u:Lfnd;

.field private v:I

.field private w:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiAlToolbarController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfni;->j:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x4

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfni;->k:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpvz;Lqxf;Ljava/lang/Runnable;Ljava/util/function/Consumer;Lpfg;)V
    .locals 6

    .line 1
    sget-object v3, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    move-object v1, p1

    .line 5
    move-object v2, p2

    .line 6
    move-object v4, p4

    .line 7
    move-object v5, p5

    .line 8
    invoke-direct/range {v0 .. v5}, Lfmo;-><init>(Landroid/content/Context;Lpvz;Lqgi;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V

    .line 9
    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    iput p0, v0, Lfni;->w:I

    .line 13
    .line 14
    iput-object p3, v0, Lfni;->q:Lqxf;

    .line 15
    .line 16
    iput-object p6, v0, Lfni;->r:Lpfg;

    .line 17
    .line 18
    sget-object p0, Lndf;->ay:Lomh;

    .line 19
    .line 20
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    new-instance p0, Lfnd;

    .line 33
    .line 34
    invoke-direct {p0, v2, p3}, Lfnd;-><init>(Lpvz;Lqxf;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 p0, 0x0

    .line 39
    :goto_0
    iput-object p0, v0, Lfni;->u:Lfnd;

    .line 40
    .line 41
    return-void
.end method

.method public static ai()I
    .locals 1

    .line 1
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lpfx;->a()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, -0x1

    .line 13
    :goto_0
    return v0
.end method

.method public static aj(Landroid/view/View;)V
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    const/16 v0, 0x8

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {}, Lmtq;->g()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public static synthetic al(Landroid/view/View;)V
    .locals 8

    .line 1
    new-instance v0, Landroid/content/Intent;

    .line 2
    .line 3
    sget-object v1, Lndf;->as:Lomh;

    .line 4
    .line 5
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {v1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const-string v2, "android.intent.action.VIEW"

    .line 16
    .line 17
    invoke-direct {v0, v2, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 18
    .line 19
    .line 20
    const/high16 v1, 0x10000000

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    :try_start_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-virtual {p0, v2}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Landroid/content/ActivityNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :catch_0
    move-exception v0

    .line 35
    move-object p0, v0

    .line 36
    move-object v7, p0

    .line 37
    sget-object p0, Lfni;->j:Lxhg;

    .line 38
    .line 39
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const/16 v5, 0x16c

    .line 44
    .line 45
    const-string v6, "RamblerUiAlToolbarController.java"

    .line 46
    .line 47
    const-string v1, "Activity was not found for intent, %s"

    .line 48
    .line 49
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiAlToolbarController"

    .line 50
    .line 51
    const-string v4, "showSafetyBlockageErrorText"

    .line 52
    .line 53
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 54
    .line 55
    .line 56
    :goto_0
    return-void
.end method

.method private final ao(Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;)V
    .locals 7

    .line 1
    iget-object v4, p1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->f:Landroid/graphics/Rect;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->setAlpha(F)V

    .line 5
    .line 6
    .line 7
    sget-object v6, Lnqi;->b:Lnqi;

    .line 8
    .line 9
    new-instance v0, Lgit;

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    move-object v1, p0

    .line 13
    move-object v3, p1

    .line 14
    move-object v2, p2

    .line 15
    invoke-direct/range {v0 .. v5}, Lgit;-><init>(Lfni;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;Landroid/graphics/Rect;I)V

    .line 16
    .line 17
    .line 18
    const-wide/16 p0, 0xc8

    .line 19
    .line 20
    sget-object p2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 21
    .line 22
    invoke-interface {v6, v0, p0, p1, p2}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    iput-object p0, v1, Lfni;->n:Lycb;

    .line 27
    .line 28
    new-instance p1, Lfdy;

    .line 29
    .line 30
    const/16 p2, 0x8

    .line 31
    .line 32
    invoke-direct {p1, v1, v3, p2}, Lfdy;-><init>(Lfni;Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;I)V

    .line 33
    .line 34
    .line 35
    sget-object p2, Lyav;->a:Lyav;

    .line 36
    .line 37
    invoke-static {p0, p1, p2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method private final ap()V
    .locals 3

    .line 1
    iget-object v0, p0, Lfni;->t:Ljava/util/concurrent/ScheduledFuture;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-interface {v0, v2}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 8
    .line 9
    .line 10
    iput-object v1, p0, Lfni;->t:Ljava/util/concurrent/ScheduledFuture;

    .line 11
    .line 12
    :cond_0
    const-string v0, "rambler_al_in_situ_edu_tooltip"

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    invoke-static {v0, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 16
    .line 17
    .line 18
    iput v2, p0, Lfni;->w:I

    .line 19
    .line 20
    iput-object v1, p0, Lfni;->p:Ljava/lang/Runnable;

    .line 21
    .line 22
    return-void
.end method

.method private final aq(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;ZZ)V
    .locals 7

    .line 1
    iget-object v0, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_6

    .line 10
    .line 11
    invoke-virtual {p0}, Lfmo;->Q()V

    .line 12
    .line 13
    .line 14
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    iget-object v2, p0, Lfni;->q:Lqxf;

    .line 19
    .line 20
    invoke-virtual {p0}, Lfmo;->B()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    const v4, 0x7f0e0651

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const v4, 0x7f0e0650

    .line 31
    .line 32
    .line 33
    :goto_0
    invoke-interface {v2, v3, v4}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    const/4 v4, 0x1

    .line 38
    invoke-virtual {v3, v4}, Landroid/view/View;->setEnabled(Z)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v3, v4}, Landroid/view/View;->setClickable(Z)V

    .line 42
    .line 43
    .line 44
    const v5, 0x7f0b05e9

    .line 45
    .line 46
    .line 47
    invoke-virtual {v3, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    instance-of v6, v5, Landroid/widget/TextView;

    .line 52
    .line 53
    if-eqz v6, :cond_1

    .line 54
    .line 55
    check-cast v5, Landroid/widget/TextView;

    .line 56
    .line 57
    invoke-static {v5}, Ltrg;->a(Landroid/widget/TextView;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0}, Lfmo;->ah()Z

    .line 61
    .line 62
    .line 63
    move-result v6

    .line 64
    invoke-virtual {v5, v6}, Landroid/widget/TextView;->setAccessibilityLiveRegion(I)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v5, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 68
    .line 69
    .line 70
    :cond_1
    if-nez v1, :cond_2

    .line 71
    .line 72
    const v1, 0x7f0b014d

    .line 73
    .line 74
    .line 75
    invoke-virtual {v3, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    instance-of v5, v1, Landroid/widget/TextView;

    .line 80
    .line 81
    if-eqz v5, :cond_2

    .line 82
    .line 83
    check-cast v1, Landroid/widget/TextView;

    .line 84
    .line 85
    invoke-virtual {v1, p2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v1, p3}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 89
    .line 90
    .line 91
    :cond_2
    iput-object v3, p0, Lfni;->s:Landroid/view/View;

    .line 92
    .line 93
    iget-object p2, p0, Lfni;->l:Lycb;

    .line 94
    .line 95
    const/4 p3, 0x0

    .line 96
    if-eqz p2, :cond_3

    .line 97
    .line 98
    invoke-interface {p2, p3}, Lycb;->cancel(Z)Z

    .line 99
    .line 100
    .line 101
    const/4 p2, 0x0

    .line 102
    iput-object p2, p0, Lfni;->l:Lycb;

    .line 103
    .line 104
    :cond_3
    invoke-virtual {p0}, Lfmo;->B()Landroid/content/Context;

    .line 105
    .line 106
    .line 107
    move-result-object p2

    .line 108
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    const v5, 0x7f070853

    .line 113
    .line 114
    .line 115
    invoke-virtual {v1, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 120
    .line 121
    .line 122
    move-result-object p2

    .line 123
    const v5, 0x7f070854

    .line 124
    .line 125
    .line 126
    invoke-virtual {p2, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 127
    .line 128
    .line 129
    move-result p2

    .line 130
    invoke-virtual {p0}, Lfmo;->ah()Z

    .line 131
    .line 132
    .line 133
    move-result v5

    .line 134
    invoke-static {}, Lqyi;->v()Lqye;

    .line 135
    .line 136
    .line 137
    move-result-object v6

    .line 138
    invoke-virtual {v6, v0}, Lqye;->e(Landroid/view/View;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v6, v3}, Lqye;->F(Landroid/view/View;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v6}, Lqye;->U()V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v6}, Lqye;->R()V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v6, v4}, Lqye;->B(Z)V

    .line 151
    .line 152
    .line 153
    invoke-virtual {v6, v4}, Lqye;->o(Z)V

    .line 154
    .line 155
    .line 156
    invoke-virtual {v6, v4}, Lqye;->z(Z)V

    .line 157
    .line 158
    .line 159
    invoke-virtual {v6, v1}, Lqye;->K(I)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v6, p2}, Lqye;->L(I)V

    .line 163
    .line 164
    .line 165
    new-instance p2, Lqyh;

    .line 166
    .line 167
    const/high16 v0, 0x3f800000    # 1.0f

    .line 168
    .line 169
    const/4 v1, 0x0

    .line 170
    invoke-direct {p2, p3, v0, v1, v1}, Lqyh;-><init>(IFFF)V

    .line 171
    .line 172
    .line 173
    invoke-static {p2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 174
    .line 175
    .line 176
    move-result-object p2

    .line 177
    invoke-virtual {v6, p2}, Lqye;->n(Lwyx;)V

    .line 178
    .line 179
    .line 180
    new-instance p2, Lfnh;

    .line 181
    .line 182
    invoke-direct {p2, p0, v5, p1}, Lfnh;-><init>(Lfni;ZLjava/lang/CharSequence;)V

    .line 183
    .line 184
    .line 185
    iput-object p2, v6, Lqye;->d:Lqxc;

    .line 186
    .line 187
    invoke-virtual {v6}, Lqye;->c()Lqyi;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    invoke-interface {v2, p1}, Lqxf;->v(Lqyi;)V

    .line 192
    .line 193
    .line 194
    if-eqz p5, :cond_4

    .line 195
    .line 196
    sget-object p1, Lnqi;->b:Lnqi;

    .line 197
    .line 198
    new-instance p2, Ldef;

    .line 199
    .line 200
    const/4 p3, 0x6

    .line 201
    invoke-direct {p2, p0, p3}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 202
    .line 203
    .line 204
    const-wide/16 v4, 0x5

    .line 205
    .line 206
    sget-object p3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 207
    .line 208
    invoke-interface {p1, p2, v4, v5, p3}, Lycf;->b(Ljava/util/concurrent/Callable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 209
    .line 210
    .line 211
    move-result-object p1

    .line 212
    iput-object p1, p0, Lfni;->l:Lycb;

    .line 213
    .line 214
    :cond_4
    if-eqz p4, :cond_5

    .line 215
    .line 216
    invoke-virtual {v3, v1}, Landroid/view/View;->setAlpha(F)V

    .line 217
    .line 218
    .line 219
    invoke-virtual {v3}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    invoke-virtual {p0, v0}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    const-wide/16 p1, 0x1f4

    .line 228
    .line 229
    invoke-virtual {p0, p1, p2}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    invoke-virtual {p0}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 234
    .line 235
    .line 236
    goto :goto_1

    .line 237
    :cond_5
    invoke-virtual {v3}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    invoke-virtual {p0}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v3, v0}, Landroid/view/View;->setAlpha(F)V

    .line 245
    .line 246
    .line 247
    :cond_6
    :goto_1
    return-void
.end method


# virtual methods
.method protected final A()I
    .locals 0

    .line 1
    const p0, 0x7f0b2a71

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final C(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 0

    .line 1
    const p0, 0x7f0b0747

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method protected final G(Ljava/lang/String;IZ)Lmuy;
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lfmo;->G(Ljava/lang/String;IZ)Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p1, 0x0

    .line 6
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const-string p2, "layout"

    .line 11
    .line 12
    invoke-virtual {p0, p2, p1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    sget-object p1, Lmsa;->d:Lmsa;

    .line 16
    .line 17
    new-instance p2, Lxev;

    .line 18
    .line 19
    invoke-direct {p2, p1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    const-string p1, "widget_modes"

    .line 23
    .line 24
    invoke-virtual {p0, p1, p2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    return-object p0
.end method

.method protected final I()Lmvd;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lfmo;->w()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0, v0}, Lfmo;->J(I)Lmvd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method protected final O(Lfmg;Landroid/view/View;Landroid/view/View;)V
    .locals 10

    .line 1
    invoke-direct {p0}, Lfni;->ap()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-static {v0}, Lmtu;->a(Lmto;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 9
    .line 10
    const/4 v2, -0x1

    .line 11
    if-eqz v1, :cond_9

    .line 12
    .line 13
    invoke-virtual {v1}, Landroid/view/View;->clearFocus()V

    .line 14
    .line 15
    .line 16
    iget-object v3, p0, Lfmo;->a:Lpvz;

    .line 17
    .line 18
    sget-object v4, Lqgi;->d:Lqgi;

    .line 19
    .line 20
    invoke-interface {v3, v4}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    invoke-virtual {v1, v5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    if-eqz v5, :cond_9

    .line 29
    .line 30
    const v5, 0x7f0b0748

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    if-eqz v1, :cond_0

    .line 38
    .line 39
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-nez v1, :cond_0

    .line 44
    .line 45
    sget-object v7, Lpvy;->a:Lpvy;

    .line 46
    .line 47
    const/4 v8, 0x1

    .line 48
    const/4 v9, 0x0

    .line 49
    const v5, 0x7f0b0748

    .line 50
    .line 51
    .line 52
    const/4 v6, 0x0

    .line 53
    invoke-interface/range {v3 .. v9}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 54
    .line 55
    .line 56
    :cond_0
    sget-object v1, Lmsb;->r:Lomh;

    .line 57
    .line 58
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    check-cast v1, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_5

    .line 69
    .line 70
    sget-object v1, Lmsb;->p:Lomh;

    .line 71
    .line 72
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    check-cast v1, Ljava/lang/Boolean;

    .line 77
    .line 78
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    if-eqz v1, :cond_5

    .line 83
    .line 84
    new-instance v3, Lew;

    .line 85
    .line 86
    const/16 v8, 0x10

    .line 87
    .line 88
    move-object v4, p0

    .line 89
    move-object v5, p1

    .line 90
    move-object v6, p2

    .line 91
    move-object v7, p3

    .line 92
    invoke-direct/range {v3 .. v8}, Lew;-><init>(Lfni;Lfmg;Landroid/view/View;Landroid/view/View;I)V

    .line 93
    .line 94
    .line 95
    move-object p0, v5

    .line 96
    iget-object p1, v4, Lfmo;->c:Landroid/view/ViewGroup;

    .line 97
    .line 98
    instance-of p2, p1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 99
    .line 100
    if-eqz p2, :cond_1

    .line 101
    .line 102
    check-cast p1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 103
    .line 104
    move-object v5, p1

    .line 105
    goto :goto_0

    .line 106
    :cond_1
    move-object v5, v0

    .line 107
    :goto_0
    iget-object v6, v4, Lfni;->m:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 108
    .line 109
    if-eqz v5, :cond_4

    .line 110
    .line 111
    if-eqz v6, :cond_4

    .line 112
    .line 113
    invoke-static {}, Lskm;->h()Z

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    if-eqz p1, :cond_3

    .line 118
    .line 119
    iget-object p1, v5, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->f:Landroid/graphics/Rect;

    .line 120
    .line 121
    iget p2, v4, Lfni;->v:I

    .line 122
    .line 123
    move-object v7, v5

    .line 124
    move-object v5, v3

    .line 125
    new-instance v3, Lew;

    .line 126
    .line 127
    const/16 v8, 0xe

    .line 128
    .line 129
    const/4 v9, 0x0

    .line 130
    invoke-direct/range {v3 .. v9}, Lew;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 131
    .line 132
    .line 133
    move-object p3, v3

    .line 134
    sget-object v1, Lfmg;->d:Lfmg;

    .line 135
    .line 136
    if-ne p0, v1, :cond_2

    .line 137
    .line 138
    if-ltz p2, :cond_2

    .line 139
    .line 140
    new-instance v0, Lfne;

    .line 141
    .line 142
    invoke-direct {v0, p2}, Lfne;-><init>(I)V

    .line 143
    .line 144
    .line 145
    :cond_2
    new-instance v3, Lew;

    .line 146
    .line 147
    const/16 v8, 0xf

    .line 148
    .line 149
    move-object v5, v7

    .line 150
    move-object v7, p1

    .line 151
    invoke-direct/range {v3 .. v8}, Lew;-><init>(Ljava/lang/Object;Ljava/lang/Object;Landroid/view/ViewGroup;Ljava/lang/Object;I)V

    .line 152
    .line 153
    .line 154
    move-object v7, v5

    .line 155
    invoke-virtual {v7, p3, v0, v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->i(Ljava/lang/Runnable;Ljava/util/function/Supplier;Ljava/lang/Runnable;)V

    .line 156
    .line 157
    .line 158
    goto :goto_1

    .line 159
    :cond_3
    move-object v7, v5

    .line 160
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 161
    .line 162
    .line 163
    invoke-direct {v4, v7, v6}, Lfni;->ao(Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;)V

    .line 164
    .line 165
    .line 166
    goto :goto_1

    .line 167
    :cond_4
    move-object v7, v5

    .line 168
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 169
    .line 170
    .line 171
    sget-object p0, Lmsb;->q:Lomh;

    .line 172
    .line 173
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    check-cast p0, Ljava/lang/Boolean;

    .line 178
    .line 179
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 180
    .line 181
    .line 182
    move-result p0

    .line 183
    if-eqz p0, :cond_8

    .line 184
    .line 185
    invoke-static {v7}, Lfni;->aj(Landroid/view/View;)V

    .line 186
    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_5
    move-object v4, p0

    .line 190
    move-object p0, p1

    .line 191
    move-object v6, p2

    .line 192
    move-object v7, p3

    .line 193
    invoke-super {v4, p0, v6, v7}, Lfmo;->O(Lfmg;Landroid/view/View;Landroid/view/View;)V

    .line 194
    .line 195
    .line 196
    sget-object p1, Lfmg;->d:Lfmg;

    .line 197
    .line 198
    iget-object p2, v4, Lfmo;->c:Landroid/view/ViewGroup;

    .line 199
    .line 200
    instance-of p3, p2, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 201
    .line 202
    if-eqz p3, :cond_6

    .line 203
    .line 204
    move-object v0, p2

    .line 205
    check-cast v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 206
    .line 207
    :cond_6
    if-eqz v0, :cond_7

    .line 208
    .line 209
    iget-object p2, v4, Lfni;->m:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 210
    .line 211
    if-eqz p2, :cond_7

    .line 212
    .line 213
    if-ne p0, p1, :cond_7

    .line 214
    .line 215
    invoke-direct {v4, v0, p2}, Lfni;->ao(Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;)V

    .line 216
    .line 217
    .line 218
    goto :goto_1

    .line 219
    :cond_7
    sget-object p0, Lmsb;->q:Lomh;

    .line 220
    .line 221
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    check-cast p0, Ljava/lang/Boolean;

    .line 226
    .line 227
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 228
    .line 229
    .line 230
    move-result p0

    .line 231
    if-eqz p0, :cond_8

    .line 232
    .line 233
    invoke-static {v0}, Lfni;->aj(Landroid/view/View;)V

    .line 234
    .line 235
    .line 236
    :cond_8
    :goto_1
    iput v2, v4, Lfni;->v:I

    .line 237
    .line 238
    goto :goto_2

    .line 239
    :cond_9
    move-object v4, p0

    .line 240
    move-object p0, p1

    .line 241
    move-object v6, p2

    .line 242
    move-object v7, p3

    .line 243
    iput v2, v4, Lfni;->v:I

    .line 244
    .line 245
    invoke-super {v4, p0, v6, v7}, Lfmo;->O(Lfmg;Landroid/view/View;Landroid/view/View;)V

    .line 246
    .line 247
    .line 248
    :goto_2
    return-void
.end method

.method public final Q()V
    .locals 4

    .line 1
    invoke-super {p0}, Lfmo;->Q()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfni;->l:Lycb;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 11
    .line 12
    .line 13
    iput-object v2, p0, Lfni;->l:Lycb;

    .line 14
    .line 15
    :cond_0
    iget-object v0, p0, Lfni;->s:Landroid/view/View;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget-object v3, p0, Lfni;->q:Lqxf;

    .line 20
    .line 21
    invoke-interface {v3, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    iget-object v0, p0, Lfni;->s:Landroid/view/View;

    .line 28
    .line 29
    invoke-interface {v3, v0, v2, v1}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 30
    .line 31
    .line 32
    :cond_1
    iput-object v2, p0, Lfni;->s:Landroid/view/View;

    .line 33
    .line 34
    return-void
.end method

.method protected final S(Landroid/view/ViewGroup;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 2
    .line 3
    sget-object v1, Lqgi;->d:Lqgi;

    .line 4
    .line 5
    const/4 v4, 0x1

    .line 6
    const/4 v5, 0x1

    .line 7
    const v2, 0x7f0b0748

    .line 8
    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method protected final V(Landroid/view/ViewGroup;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lfni;->m:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;->b()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-super {p0, p1}, Lfmo;->V(Landroid/view/ViewGroup;)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    if-eqz p1, :cond_1

    .line 13
    .line 14
    const v1, 0x7f0b2a6e

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1, v1}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move-object p1, v0

    .line 23
    :goto_0
    instance-of v1, p1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 24
    .line 25
    if-eqz v1, :cond_2

    .line 26
    .line 27
    move-object v0, p1

    .line 28
    check-cast v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 29
    .line 30
    :cond_2
    iput-object v0, p0, Lfni;->m:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 31
    .line 32
    if-eqz v0, :cond_3

    .line 33
    .line 34
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;->b()V

    .line 35
    .line 36
    .line 37
    :cond_3
    return-void
.end method

.method protected final Z(Landroid/content/Context;)V
    .locals 6

    .line 1
    invoke-super {p0, p1}, Lfmo;->Z(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f140576

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1, v0}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const-string v0, "retry"

    .line 12
    .line 13
    filled-new-array {v0}, [Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-static {p1, v0}, Lfni;->F(Ljava/lang/CharSequence;[Ljava/lang/String;)Lfmm;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iget-object v0, p1, Lfmm;->a:Ljava/lang/CharSequence;

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iget-object v1, p1, Lfmm;->c:Ljava/lang/CharSequence;

    .line 32
    .line 33
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-nez v2, :cond_1

    .line 46
    .line 47
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-nez v2, :cond_0

    .line 52
    .line 53
    const/16 v2, 0x20

    .line 54
    .line 55
    invoke-static {v1, v2, v0}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    :cond_0
    move-object v1, v0

    .line 60
    :cond_1
    iget-object v2, p1, Lfmm;->b:Ljava/lang/CharSequence;

    .line 61
    .line 62
    new-instance v3, Lfnf;

    .line 63
    .line 64
    const/4 p1, 0x0

    .line 65
    invoke-direct {v3, p0, p1}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    const/4 v4, 0x0

    .line 69
    const/4 v5, 0x0

    .line 70
    move-object v0, p0

    .line 71
    invoke-direct/range {v0 .. v5}, Lfni;->aq(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;ZZ)V

    .line 72
    .line 73
    .line 74
    return-void
.end method

.method public final a()V
    .locals 3

    .line 1
    iget-object p0, p0, Lfni;->u:Lfnd;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lfnd;->a:Lpvz;

    .line 6
    .line 7
    sget-object v1, Lqgi;->d:Lqgi;

    .line 8
    .line 9
    check-cast v0, Lpwo;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-virtual {v0, v2, v1, p0}, Lpwo;->C(Lqge;Lqgi;Lpvx;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lfnd;->h()V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method protected final ab(Landroid/content/Context;)V
    .locals 6

    .line 1
    const v0, 0x7f140574

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    const v0, 0x7f140573

    .line 9
    .line 10
    .line 11
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    new-instance v3, Lfep;

    .line 16
    .line 17
    const/4 p1, 0x3

    .line 18
    invoke-direct {v3, p1}, Lfep;-><init>(I)V

    .line 19
    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    const/4 v5, 0x1

    .line 23
    move-object v0, p0

    .line 24
    invoke-direct/range {v0 .. v5}, Lfni;->aq(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;ZZ)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final ac(Ljava/lang/CharSequence;Z)V
    .locals 6

    .line 1
    const/4 v3, 0x0

    .line 2
    const/4 v5, 0x1

    .line 3
    const/4 v2, 0x0

    .line 4
    move-object v0, p0

    .line 5
    move-object v1, p1

    .line 6
    move v4, p2

    .line 7
    invoke-direct/range {v0 .. v5}, Lfni;->aq(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;ZZ)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method protected final af()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic ak(Lfmg;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lfmo;->O(Lfmg;Landroid/view/View;Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final am(Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;Landroid/graphics/Rect;Landroid/graphics/Rect;)V
    .locals 10

    .line 1
    sget-object v0, Lndf;->ay:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_4

    .line 14
    .line 15
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;->isShown()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_4

    .line 20
    .line 21
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;->c()Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-nez v0, :cond_4

    .line 26
    .line 27
    if-eqz p3, :cond_4

    .line 28
    .line 29
    invoke-static {p3, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result p2

    .line 33
    if-nez p2, :cond_4

    .line 34
    .line 35
    iget-object p2, p0, Lfni;->q:Lqxf;

    .line 36
    .line 37
    new-instance v0, Lfnc;

    .line 38
    .line 39
    invoke-static {}, Lqht;->b()Lqhw;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    new-instance v2, Lfll;

    .line 44
    .line 45
    const/16 v3, 0xa

    .line 46
    .line 47
    invoke-direct {v2, p0, v3}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 48
    .line 49
    .line 50
    invoke-direct {v0, p2, v1, v2}, Lfnc;-><init>(Lqxf;Lqhw;Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    iput-object v0, p0, Lfni;->o:Lfnc;

    .line 54
    .line 55
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 56
    .line 57
    .line 58
    move-result p2

    .line 59
    if-eqz p2, :cond_2

    .line 60
    .line 61
    iget-object p2, v0, Lfnc;->b:Lqxf;

    .line 62
    .line 63
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    const v2, 0x7f0e067d

    .line 68
    .line 69
    .line 70
    invoke-interface {p2, v1, v2}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    new-instance p2, Landroid/graphics/Rect;

    .line 75
    .line 76
    invoke-direct {p2}, Landroid/graphics/Rect;-><init>()V

    .line 77
    .line 78
    .line 79
    invoke-static {p2}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 80
    .line 81
    .line 82
    invoke-static {v2, p2}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    new-instance v3, Landroid/graphics/Rect;

    .line 87
    .line 88
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 89
    .line 90
    .line 91
    invoke-static {p1, v3}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    const v5, 0x7f070080

    .line 103
    .line 104
    .line 105
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 106
    .line 107
    .line 108
    move-result v4

    .line 109
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 110
    .line 111
    .line 112
    move-result-object v5

    .line 113
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 114
    .line 115
    .line 116
    move-result-object v5

    .line 117
    const v6, 0x7f070081

    .line 118
    .line 119
    .line 120
    invoke-virtual {v5, v6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    iget p3, p3, Landroid/graphics/Rect;->top:I

    .line 125
    .line 126
    iget v6, v3, Landroid/graphics/Rect;->bottom:I

    .line 127
    .line 128
    const-string v7, "show"

    .line 129
    .line 130
    const-string v8, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerAlToolbarFeedbackHandler"

    .line 131
    .line 132
    const-string v9, "RamblerAlToolbarFeedbackHandler.java"

    .line 133
    .line 134
    if-lt p3, v6, :cond_1

    .line 135
    .line 136
    iget p3, v3, Landroid/graphics/Rect;->top:I

    .line 137
    .line 138
    invoke-virtual {v1}, Landroid/util/Size;->getHeight()I

    .line 139
    .line 140
    .line 141
    move-result v1

    .line 142
    sub-int/2addr p3, v1

    .line 143
    sub-int/2addr p3, v5

    .line 144
    iget p2, p2, Landroid/graphics/Rect;->top:I

    .line 145
    .line 146
    if-ge p3, p2, :cond_0

    .line 147
    .line 148
    sget-object p1, Lfnc;->a:Lxhg;

    .line 149
    .line 150
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Lxhd;

    .line 155
    .line 156
    const/16 p2, 0x4e

    .line 157
    .line 158
    invoke-interface {p1, v8, v7, p2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    check-cast p1, Lxhd;

    .line 163
    .line 164
    const-string p2, "No space to show on top of widget view"

    .line 165
    .line 166
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    goto :goto_0

    .line 170
    :cond_0
    move v3, v4

    .line 171
    move v4, v5

    .line 172
    const/4 v5, 0x1

    .line 173
    move-object v1, p1

    .line 174
    invoke-virtual/range {v0 .. v5}, Lfnc;->b(Landroid/view/View;Landroid/view/View;IIZ)V

    .line 175
    .line 176
    .line 177
    goto :goto_1

    .line 178
    :cond_1
    move-object p3, v1

    .line 179
    move-object v1, p1

    .line 180
    move-object p1, p3

    .line 181
    move-object p3, v3

    .line 182
    move v3, v4

    .line 183
    move v4, v5

    .line 184
    iget p3, p3, Landroid/graphics/Rect;->bottom:I

    .line 185
    .line 186
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    add-int/2addr p3, p1

    .line 191
    add-int/2addr p3, v4

    .line 192
    iget p1, p2, Landroid/graphics/Rect;->bottom:I

    .line 193
    .line 194
    if-le p3, p1, :cond_3

    .line 195
    .line 196
    sget-object p1, Lfnc;->a:Lxhg;

    .line 197
    .line 198
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    check-cast p1, Lxhd;

    .line 203
    .line 204
    const/16 p2, 0x55

    .line 205
    .line 206
    invoke-interface {p1, v8, v7, p2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object p1

    .line 210
    check-cast p1, Lxhd;

    .line 211
    .line 212
    const-string p2, "No space to show on bottom of widget view"

    .line 213
    .line 214
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    :cond_2
    :goto_0
    const/4 p1, 0x0

    .line 218
    iput-object p1, p0, Lfni;->o:Lfnc;

    .line 219
    .line 220
    goto :goto_1

    .line 221
    :cond_3
    const/4 v5, 0x0

    .line 222
    invoke-virtual/range {v0 .. v5}, Lfnc;->b(Landroid/view/View;Landroid/view/View;IIZ)V

    .line 223
    .line 224
    .line 225
    :cond_4
    :goto_1
    return-void
.end method

.method public final an(Landroid/view/View;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;)V
    .locals 4

    .line 1
    sget-object v0, Lmsb;->q:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Lfeu;

    .line 16
    .line 17
    const/4 v1, 0x7

    .line 18
    invoke-direct {v0, p0, p2, p1, v1}, Lfeu;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    sget-object p0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const/16 p1, 0x41

    .line 30
    .line 31
    const-string v1, "WidgetInnerHolderForAlRambler.java"

    .line 32
    .line 33
    const-string v2, "com/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler"

    .line 34
    .line 35
    const-string v3, "startAllChildrenHiddenMonitor"

    .line 36
    .line 37
    invoke-interface {p0, v2, v3, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxhd;

    .line 42
    .line 43
    const-string p1, "start monitor all child hidden state"

    .line 44
    .line 45
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    iput-object v0, p2, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;->b:Ljava/lang/Runnable;

    .line 49
    .line 50
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 6

    .line 1
    const/4 v0, -0x1

    .line 2
    iput v0, p0, Lfni;->v:I

    .line 3
    .line 4
    invoke-super {p0}, Lfmo;->c()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Lfni;->ap()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 11
    .line 12
    sget-object v1, Lqgi;->d:Lqgi;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    const/4 v5, 0x1

    .line 16
    const v2, 0x7f0b0748

    .line 17
    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final g()V
    .locals 7

    .line 1
    invoke-super {p0}, Lfmo;->g()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lfni;->ai()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    iput v0, p0, Lfni;->v:I

    .line 9
    .line 10
    invoke-direct {p0}, Lfni;->ap()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 14
    .line 15
    sget-object v1, Lqgi;->d:Lqgi;

    .line 16
    .line 17
    sget-object v4, Lpvy;->d:Lpvy;

    .line 18
    .line 19
    const/4 v5, 0x1

    .line 20
    const/4 v6, 0x0

    .line 21
    const v2, 0x7f0b0748

    .line 22
    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    invoke-interface/range {v0 .. v6}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final h()V
    .locals 5

    .line 1
    const/4 v0, -0x1

    .line 2
    iput v0, p0, Lfni;->v:I

    .line 3
    .line 4
    sget-object v0, Lndf;->ax:Lomh;

    .line 5
    .line 6
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Lfni;->r:Lpfg;

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    invoke-interface {v0}, Lpfg;->v()V

    .line 23
    .line 24
    .line 25
    :cond_0
    iget v0, p0, Lfni;->w:I

    .line 26
    .line 27
    const/4 v1, 0x1

    .line 28
    if-eq v0, v1, :cond_2

    .line 29
    .line 30
    iput v1, p0, Lfni;->w:I

    .line 31
    .line 32
    iget-object v1, p0, Lfni;->t:Ljava/util/concurrent/ScheduledFuture;

    .line 33
    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    const/4 v2, 0x0

    .line 37
    invoke-interface {v1, v2}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 38
    .line 39
    .line 40
    :cond_1
    sget-object v1, Lnqi;->b:Lnqi;

    .line 41
    .line 42
    new-instance v2, Lagi;

    .line 43
    .line 44
    const/4 v3, 0x7

    .line 45
    invoke-direct {v2, p0, v0, v3}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 46
    .line 47
    .line 48
    const-wide/16 v3, 0x1b1

    .line 49
    .line 50
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 51
    .line 52
    invoke-interface {v1, v2, v3, v4, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    iput-object v0, p0, Lfni;->t:Ljava/util/concurrent/ScheduledFuture;

    .line 57
    .line 58
    :cond_2
    invoke-super {p0}, Lfmo;->h()V

    .line 59
    .line 60
    .line 61
    return-void
.end method

.method public final j(ZZ)V
    .locals 1

    .line 1
    if-nez p2, :cond_1

    .line 2
    .line 3
    iget-object p2, p0, Lfni;->f:Lfmg;

    .line 4
    .line 5
    sget-object v0, Lfmg;->c:Lfmg;

    .line 6
    .line 7
    if-eq p2, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lfmg;->b:Lfmg;

    .line 10
    .line 11
    if-ne p2, v0, :cond_1

    .line 12
    .line 13
    :cond_0
    sget-object p2, Lndf;->au:Lomh;

    .line 14
    .line 15
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    check-cast p2, Ljava/lang/Boolean;

    .line 20
    .line 21
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    if-eqz p2, :cond_2

    .line 26
    .line 27
    if-nez p1, :cond_2

    .line 28
    .line 29
    :cond_1
    invoke-virtual {p0}, Lfmo;->M()V

    .line 30
    .line 31
    .line 32
    invoke-static {}, Lmtq;->g()V

    .line 33
    .line 34
    .line 35
    :cond_2
    return-void
.end method

.method public final k(Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lfmo;->k(Z)V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfni;->ap()V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lfni;->u:Lfnd;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Lfnd;->i()Z

    .line 12
    .line 13
    .line 14
    :cond_0
    const/4 p1, 0x0

    .line 15
    iput-object p1, p0, Lfni;->m:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetInnerHolderForAlRambler;

    .line 16
    .line 17
    return-void
.end method

.method public final l(Lfmg;)V
    .locals 2

    .line 1
    sget-object v0, Lfmg;->a:Lfmg;

    .line 2
    .line 3
    if-eq p1, v0, :cond_4

    .line 4
    .line 5
    invoke-virtual {p0}, Lfmo;->o()V

    .line 6
    .line 7
    .line 8
    sget-object v0, Lfmg;->g:Lfmg;

    .line 9
    .line 10
    if-eq p1, v0, :cond_0

    .line 11
    .line 12
    const v0, 0x7f0b2a71

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lfni;->I()Lmvd;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-static {v0, v1}, Lmvp;->a(ILmvd;)V

    .line 20
    .line 21
    .line 22
    const v0, 0x7f0b2a81

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Lfmo;->L()Lmvd;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-static {v0, v1}, Lmvp;->a(ILmvd;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    invoke-virtual {p1}, Lfmg;->ordinal()I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    const/4 v0, 0x1

    .line 37
    if-eq p1, v0, :cond_3

    .line 38
    .line 39
    const/4 v0, 0x2

    .line 40
    if-eq p1, v0, :cond_2

    .line 41
    .line 42
    const/4 v0, 0x3

    .line 43
    if-eq p1, v0, :cond_1

    .line 44
    .line 45
    const/4 v0, 0x4

    .line 46
    if-eq p1, v0, :cond_1

    .line 47
    .line 48
    const/4 v0, 0x6

    .line 49
    if-ne p1, v0, :cond_4

    .line 50
    .line 51
    invoke-virtual {p0}, Lfmo;->c()V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    invoke-virtual {p0}, Lfmo;->g()V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_2
    invoke-virtual {p0}, Lfmo;->e()V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_3
    invoke-virtual {p0}, Lfmo;->h()V

    .line 64
    .line 65
    .line 66
    :cond_4
    :goto_0
    return-void
.end method

.method public final n(Landroid/content/Context;Lsna;Lflr;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lfmo;->n(Landroid/content/Context;Lsna;Lflr;)V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfni;->ap()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final o()V
    .locals 7

    .line 1
    iget-object v0, p0, Lfni;->n:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-interface {v0, v2}, Lycb;->cancel(Z)Z

    .line 8
    .line 9
    .line 10
    iput-object v1, p0, Lfni;->n:Lycb;

    .line 11
    .line 12
    :cond_0
    invoke-super {p0}, Lfmo;->o()V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lfni;->o:Lfnc;

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {v0}, Lfnc;->a()V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Lfni;->o:Lfnc;

    .line 23
    .line 24
    :cond_1
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 25
    .line 26
    sget-object v1, Lqgi;->d:Lqgi;

    .line 27
    .line 28
    sget-object v4, Lpvy;->d:Lpvy;

    .line 29
    .line 30
    const/4 v5, 0x1

    .line 31
    const/4 v6, 0x0

    .line 32
    const v2, 0x7f0b0748

    .line 33
    .line 34
    .line 35
    const/4 v3, 0x0

    .line 36
    invoke-interface/range {v0 .. v6}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method public final s()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lfni;->u:Lfnd;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lfnd;->i()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final t()Z
    .locals 3

    .line 1
    invoke-static {}, Lmtq;->u()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-static {}, Lmtu;->e()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    if-nez p0, :cond_0

    .line 13
    .line 14
    new-instance p0, Lmtu;

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-direct {p0, v1, v0, v2, v2}, Lmtu;-><init>(ZZLmtn;Lmto;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p0}, Lmtu;->c(Lmtu;)V

    .line 22
    .line 23
    .line 24
    move v0, v1

    .line 25
    :cond_0
    return v0
.end method

.method public final u(ILjava/lang/Runnable;)V
    .locals 0

    .line 1
    iput p1, p0, Lfni;->w:I

    .line 2
    .line 3
    iput-object p2, p0, Lfni;->p:Ljava/lang/Runnable;

    .line 4
    .line 5
    return-void
.end method

.method protected final v(Landroid/content/Context;)F
    .locals 0

    .line 1
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const p1, 0x7f070a13

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    int-to-float p0, p0

    .line 13
    const/high16 p1, 0x40000000    # 2.0f

    .line 14
    .line 15
    div-float/2addr p0, p1

    .line 16
    return p0
.end method

.method protected final x()I
    .locals 0

    .line 1
    const/16 p0, 0x8

    .line 2
    .line 3
    return p0
.end method

.method protected final y()I
    .locals 0

    .line 1
    const p0, 0x7f0b2a81

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final z()I
    .locals 0

    .line 1
    const/16 p0, 0x8

    .line 2
    .line 3
    return p0
.end method
