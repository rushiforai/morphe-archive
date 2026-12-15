.class public final Lfmv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lqhw;

.field public d:Z

.field public e:Z

.field public f:Landroid/view/View;

.field public g:Ljava/util/concurrent/ScheduledFuture;

.field public h:Z

.field public i:Lpfx;

.field public final j:Lfhx;

.field public final k:Lnrb;

.field private l:Lfly;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfmv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lfhx;Lnrb;)V
    .locals 2

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-boolean v1, p0, Lfmv;->d:Z

    .line 10
    .line 11
    iput-boolean v1, p0, Lfmv;->e:Z

    .line 12
    .line 13
    iput-boolean v1, p0, Lfmv;->h:Z

    .line 14
    .line 15
    iput-object p1, p0, Lfmv;->b:Landroid/content/Context;

    .line 16
    .line 17
    iput-object p2, p0, Lfmv;->j:Lfhx;

    .line 18
    .line 19
    iput-object p3, p0, Lfmv;->k:Lnrb;

    .line 20
    .line 21
    iput-object v0, p0, Lfmv;->c:Lqhw;

    .line 22
    .line 23
    return-void
.end method

.method public static a(Lpfx;)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-static {p0}, Lswq;->p(Ljava/lang/CharSequence;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method

.method public static j(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-static {p0}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lrrp;->z(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static k(Lrrp;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lrrp;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {p0}, Lrsp;->h(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method private static l(IF)Landroid/graphics/drawable/GradientDrawable;
    .locals 2

    .line 1
    new-instance v0, Landroid/graphics/drawable/GradientDrawable;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/drawable/GradientDrawable;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setShape(I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/GradientDrawable;->setGradientType(I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/GradientDrawable;->setGradientRadius(F)V

    .line 14
    .line 15
    .line 16
    const p1, 0xffffff

    .line 17
    .line 18
    .line 19
    and-int/2addr p1, p0

    .line 20
    filled-new-array {p1, p1, p0}, [I

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const/4 p1, 0x3

    .line 25
    new-array p1, p1, [F

    .line 26
    .line 27
    fill-array-data p1, :array_0

    .line 28
    .line 29
    .line 30
    invoke-static {v0, p0, p1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/drawable/GradientDrawable;[I[F)V

    .line 31
    .line 32
    .line 33
    return-object v0

    .line 34
    nop

    .line 35
    :array_0
    .array-data 4
        0x0
        0x3f733333    # 0.95f
        0x3f800000    # 1.0f
    .end array-data
.end method


# virtual methods
.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfmv;->g:Ljava/util/concurrent/ScheduledFuture;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lfmv;->g:Ljava/util/concurrent/ScheduledFuture;

    .line 11
    .line 12
    :cond_0
    iput-boolean v1, p0, Lfmv;->h:Z

    .line 13
    .line 14
    return-void
.end method

.method public final c()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lfmv;->b()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lfmv;->d:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lfmv;->d:Z

    .line 10
    .line 11
    sget-object v0, Lfmv;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lxhd;

    .line 18
    .line 19
    const/16 v1, 0x30e

    .line 20
    .line 21
    const-string v2, "DefaultAgenticDictationPromoManager.java"

    .line 22
    .line 23
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 24
    .line 25
    const-string v4, "maybeDismissBanner"

    .line 26
    .line 27
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    const-string v1, "Dismissing promo banner tooltip."

    .line 34
    .line 35
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Lfmv;->h()V

    .line 39
    .line 40
    .line 41
    const-string p0, "agentic_dictation_promo_banner"

    .line 42
    .line 43
    const/4 v0, 0x1

    .line 44
    invoke-static {p0, v0, v0}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 45
    .line 46
    .line 47
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lfmv;->d:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lfmv;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v1, 0x321

    .line 14
    .line 15
    const-string v2, "DefaultAgenticDictationPromoManager.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 18
    .line 19
    const-string v4, "onMicButtonClicked"

    .line 20
    .line 21
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    const-string v1, "Mic button clicked on promo banner."

    .line 28
    .line 29
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lfmv;->c:Lqhw;

    .line 33
    .line 34
    sget-object v1, Lfkv;->x:Lfkv;

    .line 35
    .line 36
    const/4 v2, 0x0

    .line 37
    new-array v3, v2, [Ljava/lang/Object;

    .line 38
    .line 39
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object v0, p0, Lfmv;->j:Lfhx;

    .line 43
    .line 44
    sget-object v1, Lndf;->k:Lomh;

    .line 45
    .line 46
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Ljava/lang/Long;

    .line 51
    .line 52
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    new-instance v3, Lfhu;

    .line 57
    .line 58
    const/4 v4, 0x1

    .line 59
    invoke-direct {v3, v1, v4}, Lfhu;-><init>(II)V

    .line 60
    .line 61
    .line 62
    iget-object v1, v0, Lfhx;->c:Lluk;

    .line 63
    .line 64
    invoke-virtual {v1, v3}, Lluk;->i(Lbms;)Lycb;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    new-instance v3, Lfch;

    .line 69
    .line 70
    const/4 v5, 0x6

    .line 71
    invoke-direct {v3, v5}, Lfch;-><init>(I)V

    .line 72
    .line 73
    .line 74
    iget-object v0, v0, Lfhx;->b:Ljava/util/concurrent/Executor;

    .line 75
    .line 76
    invoke-static {v1, v3, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 77
    .line 78
    .line 79
    invoke-virtual {p0}, Lfmv;->c()V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lfmv;->k:Lnrb;

    .line 83
    .line 84
    iget-object p0, p0, Lnrb;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Lfiu;

    .line 87
    .line 88
    iget-object v0, p0, Lfiu;->b:Landroid/content/Context;

    .line 89
    .line 90
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    const v1, 0x7f140979

    .line 95
    .line 96
    .line 97
    invoke-virtual {v0, v1, v4}, Lcgm;->q(IZ)V

    .line 98
    .line 99
    .line 100
    const v1, 0x7f140956

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, v1, v4}, Lcgm;->q(IZ)V

    .line 104
    .line 105
    .line 106
    const-string v1, "pref_key_switch_to_muse"

    .line 107
    .line 108
    invoke-virtual {v0, v1, v2}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {p0}, Lfiu;->C()Z

    .line 112
    .line 113
    .line 114
    :cond_0
    return-void
.end method

.method public final e(Landroid/view/View;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lfmv;->f:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0, p2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    if-eqz p2, :cond_1

    .line 10
    .line 11
    :cond_0
    const/4 p2, 0x0

    .line 12
    iput-object p2, p0, Lfmv;->f:Landroid/view/View;

    .line 13
    .line 14
    const/high16 p0, 0x3f800000    # 1.0f

    .line 15
    .line 16
    invoke-virtual {p1, p0}, Landroid/view/View;->setAlpha(F)V

    .line 17
    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    invoke-virtual {p1, p0}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 21
    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final f(Landroid/view/View;)V
    .locals 34

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    iget-boolean v0, v1, Lfmv;->d:Z

    .line 6
    .line 7
    if-eqz v0, :cond_f

    .line 8
    .line 9
    iget-object v0, v1, Lfmv;->f:Landroid/view/View;

    .line 10
    .line 11
    if-nez v0, :cond_f

    .line 12
    .line 13
    invoke-virtual {v2}, Landroid/view/View;->isAttachedToWindow()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    const-string v3, "showMicEffectsPopup"

    .line 18
    .line 19
    const-string v4, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 20
    .line 21
    const-string v10, "DefaultAgenticDictationPromoManager.java"

    .line 22
    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    sget-object v0, Lfmv;->a:Lxhg;

    .line 26
    .line 27
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    const/16 v1, 0x278

    .line 34
    .line 35
    invoke-interface {v0, v4, v3, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lxhd;

    .line 40
    .line 41
    const-string v1, "staticMicButton is not attached to window; skipping popup."

    .line 42
    .line 43
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :cond_0
    iget-object v0, v1, Lfmv;->k:Lnrb;

    .line 48
    .line 49
    invoke-virtual {v0}, Lnrb;->i()Lqxf;

    .line 50
    .line 51
    .line 52
    move-result-object v12

    .line 53
    const v0, 0x7f0e0041

    .line 54
    .line 55
    .line 56
    invoke-interface {v12, v0}, Lqxf;->c(I)Landroid/view/View;

    .line 57
    .line 58
    .line 59
    move-result-object v13

    .line 60
    if-nez v13, :cond_1

    .line 61
    .line 62
    sget-object v0, Lfmv;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Lxhd;

    .line 69
    .line 70
    const/16 v1, 0x283

    .line 71
    .line 72
    invoke-interface {v0, v4, v3, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lxhd;

    .line 77
    .line 78
    const-string v1, "Failed to inflate mic effects popup view."

    .line 79
    .line 80
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    return-void

    .line 84
    :cond_1
    const/4 v0, 0x0

    .line 85
    invoke-virtual {v13, v0}, Landroid/view/View;->setClickable(Z)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v13, v0}, Landroid/view/View;->setFocusable(Z)V

    .line 89
    .line 90
    .line 91
    const v3, 0x7f0b0736

    .line 92
    .line 93
    .line 94
    invoke-virtual {v13, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    check-cast v3, Landroid/widget/ImageView;

    .line 99
    .line 100
    const/16 v5, 0x14

    .line 101
    .line 102
    if-eqz v3, :cond_2

    .line 103
    .line 104
    new-instance v6, Lfft;

    .line 105
    .line 106
    invoke-direct {v6, v1, v5}, Lfft;-><init>(Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v3, v6}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 110
    .line 111
    .line 112
    const v6, 0x7f0b0739

    .line 113
    .line 114
    .line 115
    invoke-virtual {v3, v6}, Landroid/widget/ImageView;->setAccessibilityTraversalAfter(I)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v3}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    invoke-static {v6}, Lfmv;->j(Landroid/content/Context;)Z

    .line 123
    .line 124
    .line 125
    move-result v6

    .line 126
    if-nez v6, :cond_2

    .line 127
    .line 128
    invoke-virtual {v3}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    invoke-static {v6}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 133
    .line 134
    .line 135
    move-result-object v6

    .line 136
    const-string v7, ".label"

    .line 137
    .line 138
    invoke-interface {v6, v7}, Lnin;->d(Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 139
    .line 140
    .line 141
    move-result-object v6

    .line 142
    if-eqz v6, :cond_2

    .line 143
    .line 144
    invoke-virtual {v3, v6}, Landroid/widget/ImageView;->setImageTintList(Landroid/content/res/ColorStateList;)V

    .line 145
    .line 146
    .line 147
    :cond_2
    const v3, 0x7f0b0737

    .line 148
    .line 149
    .line 150
    invoke-virtual {v13, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    check-cast v3, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 155
    .line 156
    const-string v6, ".background-icon.for-action-key"

    .line 157
    .line 158
    const v7, 0x7f0404dc

    .line 159
    .line 160
    .line 161
    const/16 v8, 0x21

    .line 162
    .line 163
    if-eqz v3, :cond_b

    .line 164
    .line 165
    sget v11, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 166
    .line 167
    move/from16 v16, v5

    .line 168
    .line 169
    const-string v5, "applyInnerShadowToRings"

    .line 170
    .line 171
    const/16 v17, 0x1

    .line 172
    .line 173
    const-string v15, "DefaultAgenticDictationPromoManager.java"

    .line 174
    .line 175
    if-ge v11, v8, :cond_3

    .line 176
    .line 177
    sget-object v11, Lfmv;->a:Lxhg;

    .line 178
    .line 179
    invoke-virtual {v11}, Lxgw;->d()Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v11

    .line 183
    check-cast v11, Lxhd;

    .line 184
    .line 185
    const/16 v8, 0x219

    .line 186
    .line 187
    invoke-interface {v11, v4, v5, v8, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    check-cast v4, Lxhd;

    .line 192
    .line 193
    const-string v5, "SDK version below TIRAMISU; skipping inner shadow."

    .line 194
    .line 195
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    goto :goto_0

    .line 199
    :cond_3
    const v8, 0x7f0b0775

    .line 200
    .line 201
    .line 202
    invoke-virtual {v3, v8}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->findViewById(I)Landroid/view/View;

    .line 203
    .line 204
    .line 205
    move-result-object v8

    .line 206
    const v11, 0x7f0b0776

    .line 207
    .line 208
    .line 209
    invoke-virtual {v3, v11}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->findViewById(I)Landroid/view/View;

    .line 210
    .line 211
    .line 212
    move-result-object v11

    .line 213
    if-eqz v8, :cond_a

    .line 214
    .line 215
    if-eqz v11, :cond_a

    .line 216
    .line 217
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->getContext()Landroid/content/Context;

    .line 218
    .line 219
    .line 220
    move-result-object v14

    .line 221
    invoke-static {v14}, Lfmv;->j(Landroid/content/Context;)Z

    .line 222
    .line 223
    .line 224
    move-result v20

    .line 225
    if-nez v20, :cond_5

    .line 226
    .line 227
    invoke-static {v14}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 228
    .line 229
    .line 230
    move-result-object v9

    .line 231
    invoke-interface {v9, v6}, Lnin;->d(Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 232
    .line 233
    .line 234
    move-result-object v9

    .line 235
    if-nez v9, :cond_4

    .line 236
    .line 237
    sget-object v8, Lfmv;->a:Lxhg;

    .line 238
    .line 239
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 240
    .line 241
    .line 242
    move-result-object v8

    .line 243
    check-cast v8, Lxhd;

    .line 244
    .line 245
    const/16 v9, 0x22b

    .line 246
    .line 247
    invoke-interface {v8, v4, v5, v9, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object v4

    .line 251
    check-cast v4, Lxhd;

    .line 252
    .line 253
    const-string v5, "Failed to inflate action key tag; skipping inner shadow."

    .line 254
    .line 255
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    goto :goto_0

    .line 259
    :cond_4
    invoke-virtual {v8, v9}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v11, v9}, Landroid/view/View;->setBackgroundTintList(Landroid/content/res/ColorStateList;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v9}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 266
    .line 267
    .line 268
    move-result v4

    .line 269
    invoke-virtual {v9}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 270
    .line 271
    .line 272
    move-result v5

    .line 273
    move-object/from16 v22, v3

    .line 274
    .line 275
    move/from16 v9, v17

    .line 276
    .line 277
    goto/16 :goto_1

    .line 278
    .line 279
    :cond_5
    invoke-virtual {v14}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 280
    .line 281
    .line 282
    move-result-object v9

    .line 283
    invoke-static {v9, v0, v7}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 284
    .line 285
    .line 286
    move-result v9

    .line 287
    if-nez v9, :cond_6

    .line 288
    .line 289
    sget-object v8, Lfmv;->a:Lxhg;

    .line 290
    .line 291
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 292
    .line 293
    .line 294
    move-result-object v8

    .line 295
    check-cast v8, Lxhd;

    .line 296
    .line 297
    const/16 v9, 0x236

    .line 298
    .line 299
    invoke-interface {v8, v4, v5, v9, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 300
    .line 301
    .line 302
    move-result-object v4

    .line 303
    check-cast v4, Lxhd;

    .line 304
    .line 305
    const-string v5, "Failed to resolve colorSecondaryContainer; skipping inner shadow."

    .line 306
    .line 307
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    :goto_0
    move-object/from16 v22, v3

    .line 311
    .line 312
    goto/16 :goto_2

    .line 313
    .line 314
    :cond_6
    invoke-virtual {v14}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 315
    .line 316
    .line 317
    move-result-object v7

    .line 318
    move-object/from16 v22, v3

    .line 319
    .line 320
    const v3, 0x7f0404ab

    .line 321
    .line 322
    .line 323
    invoke-static {v7, v0, v3}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 324
    .line 325
    .line 326
    move-result v3

    .line 327
    if-nez v3, :cond_7

    .line 328
    .line 329
    sget-object v3, Lfmv;->a:Lxhg;

    .line 330
    .line 331
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 332
    .line 333
    .line 334
    move-result-object v3

    .line 335
    check-cast v3, Lxhd;

    .line 336
    .line 337
    const/16 v7, 0x23c

    .line 338
    .line 339
    invoke-interface {v3, v4, v5, v7, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 340
    .line 341
    .line 342
    move-result-object v3

    .line 343
    check-cast v3, Lxhd;

    .line 344
    .line 345
    const-string v4, "Failed to resolve colorOnPrimaryFixedVariant; skipping inner shadow."

    .line 346
    .line 347
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    goto/16 :goto_2

    .line 351
    .line 352
    :cond_7
    const/4 v7, 0x4

    .line 353
    invoke-static {v9, v14, v7}, Lowe;->a(ILandroid/content/Context;I)[I

    .line 354
    .line 355
    .line 356
    move-result-object v9

    .line 357
    array-length v7, v9

    .line 358
    move-object/from16 v23, v9

    .line 359
    .line 360
    const/4 v9, 0x2

    .line 361
    if-ge v7, v9, :cond_8

    .line 362
    .line 363
    sget-object v3, Lfmv;->a:Lxhg;

    .line 364
    .line 365
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object v3

    .line 369
    check-cast v3, Lxhd;

    .line 370
    .line 371
    const/16 v7, 0x243

    .line 372
    .line 373
    invoke-interface {v3, v4, v5, v7, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 374
    .line 375
    .line 376
    move-result-object v3

    .line 377
    check-cast v3, Lxhd;

    .line 378
    .line 379
    const-string v4, "outerEnergyColors length < 2; skipping inner shadow."

    .line 380
    .line 381
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 382
    .line 383
    .line 384
    goto :goto_2

    .line 385
    :cond_8
    aget v7, v23, v17

    .line 386
    .line 387
    move/from16 v9, v17

    .line 388
    .line 389
    invoke-static {v3, v14, v9}, Lowe;->a(ILandroid/content/Context;I)[I

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    array-length v9, v3

    .line 394
    move-object/from16 v23, v3

    .line 395
    .line 396
    const/4 v3, 0x2

    .line 397
    if-ge v9, v3, :cond_9

    .line 398
    .line 399
    sget-object v3, Lfmv;->a:Lxhg;

    .line 400
    .line 401
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 402
    .line 403
    .line 404
    move-result-object v3

    .line 405
    check-cast v3, Lxhd;

    .line 406
    .line 407
    const/16 v7, 0x24a

    .line 408
    .line 409
    invoke-interface {v3, v4, v5, v7, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 410
    .line 411
    .line 412
    move-result-object v3

    .line 413
    check-cast v3, Lxhd;

    .line 414
    .line 415
    const-string v4, "innerEnergyColors length < 2; skipping inner shadow."

    .line 416
    .line 417
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    goto :goto_2

    .line 421
    :cond_9
    const/4 v9, 0x1

    .line 422
    aget v5, v23, v9

    .line 423
    .line 424
    move v4, v7

    .line 425
    :goto_1
    invoke-virtual {v14}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 426
    .line 427
    .line 428
    move-result-object v3

    .line 429
    invoke-virtual {v3}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 430
    .line 431
    .line 432
    move-result-object v3

    .line 433
    const/high16 v7, 0x42160000    # 37.5f

    .line 434
    .line 435
    invoke-static {v9, v7, v3}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 436
    .line 437
    .line 438
    move-result v3

    .line 439
    invoke-static {v4, v3}, Lfmv;->l(IF)Landroid/graphics/drawable/GradientDrawable;

    .line 440
    .line 441
    .line 442
    move-result-object v4

    .line 443
    invoke-virtual {v8, v4}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 444
    .line 445
    .line 446
    invoke-static {v5, v3}, Lfmv;->l(IF)Landroid/graphics/drawable/GradientDrawable;

    .line 447
    .line 448
    .line 449
    move-result-object v3

    .line 450
    invoke-virtual {v11, v3}, Landroid/view/View;->setForeground(Landroid/graphics/drawable/Drawable;)V

    .line 451
    .line 452
    .line 453
    goto :goto_2

    .line 454
    :cond_a
    move-object/from16 v22, v3

    .line 455
    .line 456
    sget-object v3, Lfmv;->a:Lxhg;

    .line 457
    .line 458
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 459
    .line 460
    .line 461
    move-result-object v3

    .line 462
    check-cast v3, Lxhd;

    .line 463
    .line 464
    const/16 v7, 0x21f

    .line 465
    .line 466
    invoke-interface {v3, v4, v5, v7, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 467
    .line 468
    .line 469
    move-result-object v3

    .line 470
    check-cast v3, Lxhd;

    .line 471
    .line 472
    const-string v4, "Ring views not found; skipping inner shadow."

    .line 473
    .line 474
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 475
    .line 476
    .line 477
    :goto_2
    invoke-virtual/range {v22 .. v22}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->f()V

    .line 478
    .line 479
    .line 480
    goto :goto_3

    .line 481
    :cond_b
    move/from16 v16, v5

    .line 482
    .line 483
    :goto_3
    const v3, 0x7f0b0735

    .line 484
    .line 485
    .line 486
    invoke-virtual {v13, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 487
    .line 488
    .line 489
    move-result-object v3

    .line 490
    if-eqz v3, :cond_e

    .line 491
    .line 492
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 493
    .line 494
    const/16 v7, 0x21

    .line 495
    .line 496
    if-lt v5, v7, :cond_e

    .line 497
    .line 498
    :try_start_0
    new-instance v5, Lfly;

    .line 499
    .line 500
    invoke-direct {v5}, Lfly;-><init>()V

    .line 501
    .line 502
    .line 503
    invoke-virtual {v3}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 504
    .line 505
    .line 506
    move-result-object v7

    .line 507
    invoke-virtual {v7}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 508
    .line 509
    .line 510
    move-result-object v8

    .line 511
    invoke-virtual {v8}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 512
    .line 513
    .line 514
    move-result-object v8

    .line 515
    iget v8, v8, Landroid/util/DisplayMetrics;->density:F

    .line 516
    .line 517
    invoke-static {v7}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 518
    .line 519
    .line 520
    move-result-object v9

    .line 521
    invoke-virtual {v9, v7}, Lrrp;->z(Landroid/content/Context;)Z

    .line 522
    .line 523
    .line 524
    move-result v9

    .line 525
    if-nez v9, :cond_c

    .line 526
    .line 527
    invoke-static {v7}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 528
    .line 529
    .line 530
    move-result-object v9

    .line 531
    invoke-interface {v9, v6}, Lnin;->d(Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 532
    .line 533
    .line 534
    move-result-object v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 535
    if-eqz v6, :cond_c

    .line 536
    .line 537
    :try_start_1
    invoke-virtual {v6}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 538
    .line 539
    .line 540
    move-result v6

    .line 541
    goto :goto_4

    .line 542
    :cond_c
    move v6, v0

    .line 543
    :goto_4
    if-nez v6, :cond_d

    .line 544
    .line 545
    invoke-virtual {v7}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 546
    .line 547
    .line 548
    move-result-object v6

    .line 549
    const v9, 0x7f0404dc

    .line 550
    .line 551
    .line 552
    invoke-static {v6, v0, v9}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 553
    .line 554
    .line 555
    move-result v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 556
    goto :goto_5

    .line 557
    :catchall_0
    move-exception v0

    .line 558
    move-object v11, v0

    .line 559
    const/16 v18, 0x0

    .line 560
    .line 561
    goto/16 :goto_7

    .line 562
    .line 563
    :cond_d
    :goto_5
    const/4 v9, 0x4

    .line 564
    :try_start_2
    invoke-static {v6, v7, v9}, Lowe;->a(ILandroid/content/Context;I)[I

    .line 565
    .line 566
    .line 567
    move-result-object v7

    .line 568
    aget v7, v7, v0

    .line 569
    .line 570
    sget-object v9, Lwly;->a:Lwlp;

    .line 571
    .line 572
    iget-object v9, v5, Lfly;->a:Lowb;

    .line 573
    .line 574
    sget-object v21, Lwly;->l:Lwlk;

    .line 575
    .line 576
    int-to-long v14, v6

    .line 577
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 578
    .line 579
    .line 580
    move-result-object v22

    .line 581
    sget-object v23, Lwly;->K:Lwlk;

    .line 582
    .line 583
    int-to-long v6, v7

    .line 584
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 585
    .line 586
    .line 587
    move-result-object v24

    .line 588
    sget-object v25, Lwly;->X:Lwlk;

    .line 589
    .line 590
    sget-object v27, Lwly;->bg:Lwlk;

    .line 591
    .line 592
    const-wide/16 v6, -0x1

    .line 593
    .line 594
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 595
    .line 596
    .line 597
    move-result-object v28

    .line 598
    move-object/from16 v26, v24

    .line 599
    .line 600
    invoke-static/range {v21 .. v28}, Lwze;->n(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 601
    .line 602
    .line 603
    move-result-object v6

    .line 604
    invoke-virtual {v9, v6}, Lowb;->b(Ljava/util/Map;)V

    .line 605
    .line 606
    .line 607
    new-instance v6, Lylb;

    .line 608
    .line 609
    sget-object v7, Lowb;->b:Lwlp;

    .line 610
    .line 611
    const/high16 v11, 0x3f800000    # 1.0f

    .line 612
    .line 613
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 614
    .line 615
    .line 616
    move-result-object v11

    .line 617
    invoke-direct {v6, v7, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 618
    .line 619
    .line 620
    new-instance v7, Lylb;

    .line 621
    .line 622
    sget-object v14, Lowb;->c:Lwlp;

    .line 623
    .line 624
    invoke-direct {v7, v14, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 625
    .line 626
    .line 627
    new-instance v14, Lylb;

    .line 628
    .line 629
    sget-object v15, Lowb;->d:Lwlp;

    .line 630
    .line 631
    const/high16 v18, 0x3f000000    # 0.5f

    .line 632
    .line 633
    move/from16 v21, v0

    .line 634
    .line 635
    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    invoke-direct {v14, v15, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 640
    .line 641
    .line 642
    new-instance v15, Lylb;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 643
    .line 644
    const/16 v18, 0x0

    .line 645
    .line 646
    :try_start_3
    sget-object v4, Lowb;->e:Lwlp;

    .line 647
    .line 648
    invoke-direct {v15, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 649
    .line 650
    .line 651
    new-instance v4, Lylb;

    .line 652
    .line 653
    move-object/from16 v22, v6

    .line 654
    .line 655
    sget-object v6, Lwly;->g:Lwll;

    .line 656
    .line 657
    move-object/from16 v23, v7

    .line 658
    .line 659
    move/from16 v24, v8

    .line 660
    .line 661
    const/4 v7, 0x4

    .line 662
    new-array v8, v7, [F

    .line 663
    .line 664
    fill-array-data v8, :array_0

    .line 665
    .line 666
    .line 667
    invoke-direct {v4, v6, v8}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 668
    .line 669
    .line 670
    new-instance v6, Lylb;

    .line 671
    .line 672
    sget-object v7, Lwly;->i:Lwlp;

    .line 673
    .line 674
    invoke-direct {v6, v7, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 675
    .line 676
    .line 677
    new-instance v7, Lylb;

    .line 678
    .line 679
    sget-object v8, Lwly;->E:Lwlp;

    .line 680
    .line 681
    invoke-direct {v7, v8, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 682
    .line 683
    .line 684
    new-instance v8, Lylb;

    .line 685
    .line 686
    move-object/from16 v25, v4

    .line 687
    .line 688
    sget-object v4, Lwly;->J:Lwlm;

    .line 689
    .line 690
    add-float v26, v24, v24

    .line 691
    .line 692
    move-object/from16 v27, v6

    .line 693
    .line 694
    invoke-static/range {v26 .. v26}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 695
    .line 696
    .line 697
    move-result-object v6

    .line 698
    invoke-direct {v8, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 699
    .line 700
    .line 701
    new-instance v4, Lylb;

    .line 702
    .line 703
    sget-object v6, Lwly;->F:Lwlm;

    .line 704
    .line 705
    const/high16 v26, 0x40800000    # 4.0f

    .line 706
    .line 707
    mul-float v26, v26, v24

    .line 708
    .line 709
    move-object/from16 v28, v7

    .line 710
    .line 711
    invoke-static/range {v26 .. v26}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 712
    .line 713
    .line 714
    move-result-object v7

    .line 715
    invoke-direct {v4, v6, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 716
    .line 717
    .line 718
    new-instance v6, Lylb;

    .line 719
    .line 720
    move-object/from16 v29, v4

    .line 721
    .line 722
    sget-object v4, Lwly;->G:Lwlm;

    .line 723
    .line 724
    invoke-direct {v6, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 725
    .line 726
    .line 727
    new-instance v4, Lylb;

    .line 728
    .line 729
    sget-object v7, Lwly;->H:Lwlp;

    .line 730
    .line 731
    invoke-direct {v4, v7, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 732
    .line 733
    .line 734
    new-instance v7, Lylb;

    .line 735
    .line 736
    move-object/from16 v31, v4

    .line 737
    .line 738
    sget-object v4, Lwly;->I:Lwlp;

    .line 739
    .line 740
    invoke-direct {v7, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 741
    .line 742
    .line 743
    const/16 v0, 0x1c

    .line 744
    .line 745
    new-array v0, v0, [Lylb;

    .line 746
    .line 747
    new-instance v4, Lylb;

    .line 748
    .line 749
    move-object/from16 v33, v0

    .line 750
    .line 751
    sget-object v0, Lwly;->L:Lwlm;

    .line 752
    .line 753
    const/high16 v26, 0x41200000    # 10.0f

    .line 754
    .line 755
    mul-float v26, v26, v24

    .line 756
    .line 757
    move-object/from16 v30, v6

    .line 758
    .line 759
    invoke-static/range {v26 .. v26}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 760
    .line 761
    .line 762
    move-result-object v6

    .line 763
    invoke-direct {v4, v0, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 764
    .line 765
    .line 766
    aput-object v4, v33, v21

    .line 767
    .line 768
    new-instance v0, Lylb;

    .line 769
    .line 770
    sget-object v4, Lwly;->M:Lwlp;

    .line 771
    .line 772
    const v6, 0x3c23d70a    # 0.01f

    .line 773
    .line 774
    .line 775
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 776
    .line 777
    .line 778
    move-result-object v6

    .line 779
    invoke-direct {v0, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 780
    .line 781
    .line 782
    const/16 v17, 0x1

    .line 783
    .line 784
    aput-object v0, v33, v17

    .line 785
    .line 786
    new-instance v0, Lylb;

    .line 787
    .line 788
    sget-object v4, Lwly;->N:Lwlp;

    .line 789
    .line 790
    invoke-direct {v0, v4, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 791
    .line 792
    .line 793
    const/16 v19, 0x2

    .line 794
    .line 795
    aput-object v0, v33, v19

    .line 796
    .line 797
    new-instance v0, Lylb;

    .line 798
    .line 799
    sget-object v4, Lwly;->S:Lwlp;

    .line 800
    .line 801
    invoke-direct {v0, v4, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 802
    .line 803
    .line 804
    const/4 v4, 0x3

    .line 805
    aput-object v0, v33, v4

    .line 806
    .line 807
    new-instance v0, Lylb;

    .line 808
    .line 809
    sget-object v11, Lwly;->Y:Lwlm;

    .line 810
    .line 811
    const/high16 v21, 0x42340000    # 45.0f

    .line 812
    .line 813
    mul-float v21, v21, v24

    .line 814
    .line 815
    invoke-static/range {v21 .. v21}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 816
    .line 817
    .line 818
    move-result-object v4

    .line 819
    invoke-direct {v0, v11, v4}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 820
    .line 821
    .line 822
    const/16 v20, 0x4

    .line 823
    .line 824
    aput-object v0, v33, v20

    .line 825
    .line 826
    new-instance v0, Lylb;

    .line 827
    .line 828
    sget-object v4, Lwly;->U:Lwlp;

    .line 829
    .line 830
    const v11, 0x3ca3d70a    # 0.02f

    .line 831
    .line 832
    .line 833
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 834
    .line 835
    .line 836
    move-result-object v11

    .line 837
    invoke-direct {v0, v4, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 838
    .line 839
    .line 840
    const/4 v4, 0x5

    .line 841
    aput-object v0, v33, v4

    .line 842
    .line 843
    new-instance v0, Lylb;

    .line 844
    .line 845
    sget-object v4, Lwly;->T:Lwlp;

    .line 846
    .line 847
    const v20, 0x3e9eb852    # 0.31f

    .line 848
    .line 849
    .line 850
    move-object/from16 v32, v7

    .line 851
    .line 852
    invoke-static/range {v20 .. v20}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 853
    .line 854
    .line 855
    move-result-object v7

    .line 856
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 857
    .line 858
    .line 859
    const/4 v4, 0x6

    .line 860
    aput-object v0, v33, v4

    .line 861
    .line 862
    new-instance v0, Lylb;

    .line 863
    .line 864
    sget-object v4, Lwly;->V:Lwlm;

    .line 865
    .line 866
    const/high16 v20, 0x428e0000    # 71.0f

    .line 867
    .line 868
    mul-float v20, v20, v24

    .line 869
    .line 870
    move-object/from16 v21, v8

    .line 871
    .line 872
    invoke-static/range {v20 .. v20}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 873
    .line 874
    .line 875
    move-result-object v8

    .line 876
    invoke-direct {v0, v4, v8}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 877
    .line 878
    .line 879
    const/4 v4, 0x7

    .line 880
    aput-object v0, v33, v4

    .line 881
    .line 882
    new-instance v0, Lylb;

    .line 883
    .line 884
    sget-object v4, Lwly;->W:Lwlp;

    .line 885
    .line 886
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 887
    .line 888
    .line 889
    const/16 v4, 0x8

    .line 890
    .line 891
    aput-object v0, v33, v4

    .line 892
    .line 893
    new-instance v0, Lylb;

    .line 894
    .line 895
    sget-object v4, Lwly;->bf:Lwlp;

    .line 896
    .line 897
    const v8, 0x3f2b851f    # 0.67f

    .line 898
    .line 899
    .line 900
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 901
    .line 902
    .line 903
    move-result-object v8

    .line 904
    invoke-direct {v0, v4, v8}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 905
    .line 906
    .line 907
    const/16 v4, 0x9

    .line 908
    .line 909
    aput-object v0, v33, v4

    .line 910
    .line 911
    new-instance v0, Lylb;

    .line 912
    .line 913
    sget-object v4, Lwly;->bc:Lwlp;

    .line 914
    .line 915
    invoke-direct {v0, v4, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 916
    .line 917
    .line 918
    const/16 v4, 0xa

    .line 919
    .line 920
    aput-object v0, v33, v4

    .line 921
    .line 922
    new-instance v0, Lylb;

    .line 923
    .line 924
    sget-object v4, Lwly;->bd:Lwlm;

    .line 925
    .line 926
    const/high16 v8, 0x40a00000    # 5.0f

    .line 927
    .line 928
    mul-float v8, v8, v24

    .line 929
    .line 930
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 931
    .line 932
    .line 933
    move-result-object v8

    .line 934
    invoke-direct {v0, v4, v8}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 935
    .line 936
    .line 937
    const/16 v4, 0xb

    .line 938
    .line 939
    aput-object v0, v33, v4

    .line 940
    .line 941
    new-instance v0, Lylb;

    .line 942
    .line 943
    sget-object v4, Lwly;->be:Lwlp;

    .line 944
    .line 945
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 946
    .line 947
    .line 948
    const/16 v4, 0xc

    .line 949
    .line 950
    aput-object v0, v33, v4

    .line 951
    .line 952
    new-instance v0, Lylb;

    .line 953
    .line 954
    sget-object v4, Lwly;->ba:Lwlm;

    .line 955
    .line 956
    const/high16 v7, 0x426c0000    # 59.0f

    .line 957
    .line 958
    mul-float v8, v24, v7

    .line 959
    .line 960
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 961
    .line 962
    .line 963
    move-result-object v7

    .line 964
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 965
    .line 966
    .line 967
    const/16 v4, 0xd

    .line 968
    .line 969
    aput-object v0, v33, v4

    .line 970
    .line 971
    new-instance v0, Lylb;

    .line 972
    .line 973
    sget-object v4, Lwly;->bb:Lwlm;

    .line 974
    .line 975
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 976
    .line 977
    .line 978
    const/16 v4, 0xe

    .line 979
    .line 980
    aput-object v0, v33, v4

    .line 981
    .line 982
    new-instance v0, Lylb;

    .line 983
    .line 984
    sget-object v4, Lwly;->aP:Lwlo;

    .line 985
    .line 986
    const/4 v7, 0x2

    .line 987
    new-array v8, v7, [F

    .line 988
    .line 989
    fill-array-data v8, :array_1

    .line 990
    .line 991
    .line 992
    invoke-direct {v0, v4, v8}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 993
    .line 994
    .line 995
    const/16 v4, 0xf

    .line 996
    .line 997
    aput-object v0, v33, v4

    .line 998
    .line 999
    new-instance v0, Lylb;

    .line 1000
    .line 1001
    sget-object v4, Lwly;->aQ:Lwlo;

    .line 1002
    .line 1003
    const/4 v7, 0x3

    .line 1004
    new-array v7, v7, [F

    .line 1005
    .line 1006
    fill-array-data v7, :array_2

    .line 1007
    .line 1008
    .line 1009
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1010
    .line 1011
    .line 1012
    const/16 v4, 0x10

    .line 1013
    .line 1014
    aput-object v0, v33, v4

    .line 1015
    .line 1016
    new-instance v0, Lylb;

    .line 1017
    .line 1018
    sget-object v4, Lwly;->aR:Lwlo;

    .line 1019
    .line 1020
    const/4 v7, 0x2

    .line 1021
    new-array v8, v7, [F

    .line 1022
    .line 1023
    fill-array-data v8, :array_3

    .line 1024
    .line 1025
    .line 1026
    invoke-direct {v0, v4, v8}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1027
    .line 1028
    .line 1029
    const/16 v4, 0x11

    .line 1030
    .line 1031
    aput-object v0, v33, v4

    .line 1032
    .line 1033
    new-instance v0, Lylb;

    .line 1034
    .line 1035
    sget-object v4, Lwly;->aV:Lwlm;

    .line 1036
    .line 1037
    const v7, -0x42b33333    # -0.05f

    .line 1038
    .line 1039
    .line 1040
    mul-float v8, v24, v7

    .line 1041
    .line 1042
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v7

    .line 1046
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1047
    .line 1048
    .line 1049
    const/16 v4, 0x12

    .line 1050
    .line 1051
    aput-object v0, v33, v4

    .line 1052
    .line 1053
    new-instance v0, Lylb;

    .line 1054
    .line 1055
    sget-object v4, Lwly;->aU:Lwlm;

    .line 1056
    .line 1057
    const v7, 0x3e051eb8    # 0.13f

    .line 1058
    .line 1059
    .line 1060
    mul-float v8, v24, v7

    .line 1061
    .line 1062
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1063
    .line 1064
    .line 1065
    move-result-object v7

    .line 1066
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1067
    .line 1068
    .line 1069
    const/16 v4, 0x13

    .line 1070
    .line 1071
    aput-object v0, v33, v4

    .line 1072
    .line 1073
    new-instance v0, Lylb;

    .line 1074
    .line 1075
    sget-object v4, Lwly;->aX:Lwlm;

    .line 1076
    .line 1077
    const/high16 v7, 0x40700000    # 3.75f

    .line 1078
    .line 1079
    mul-float v8, v24, v7

    .line 1080
    .line 1081
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v7

    .line 1085
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1086
    .line 1087
    .line 1088
    aput-object v0, v33, v16

    .line 1089
    .line 1090
    new-instance v0, Lylb;

    .line 1091
    .line 1092
    sget-object v4, Lwly;->aZ:Lwlp;

    .line 1093
    .line 1094
    const v7, 0x3cf5c28f    # 0.03f

    .line 1095
    .line 1096
    .line 1097
    invoke-static {v7}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1098
    .line 1099
    .line 1100
    move-result-object v7

    .line 1101
    invoke-direct {v0, v4, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1102
    .line 1103
    .line 1104
    const/16 v4, 0x15

    .line 1105
    .line 1106
    aput-object v0, v33, v4

    .line 1107
    .line 1108
    new-instance v0, Lylb;

    .line 1109
    .line 1110
    sget-object v4, Lwly;->bj:Lwlm;

    .line 1111
    .line 1112
    invoke-direct {v0, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1113
    .line 1114
    .line 1115
    const/16 v4, 0x16

    .line 1116
    .line 1117
    aput-object v0, v33, v4

    .line 1118
    .line 1119
    new-instance v0, Lylb;

    .line 1120
    .line 1121
    sget-object v4, Lwly;->bk:Lwlp;

    .line 1122
    .line 1123
    const v6, 0x3eb33333    # 0.35f

    .line 1124
    .line 1125
    .line 1126
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v6

    .line 1130
    invoke-direct {v0, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1131
    .line 1132
    .line 1133
    const/16 v4, 0x17

    .line 1134
    .line 1135
    aput-object v0, v33, v4

    .line 1136
    .line 1137
    new-instance v0, Lylb;

    .line 1138
    .line 1139
    sget-object v4, Lwly;->aS:Lwlp;

    .line 1140
    .line 1141
    const v6, -0x40f851ec    # -0.53f

    .line 1142
    .line 1143
    .line 1144
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1145
    .line 1146
    .line 1147
    move-result-object v6

    .line 1148
    invoke-direct {v0, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1149
    .line 1150
    .line 1151
    const/16 v4, 0x18

    .line 1152
    .line 1153
    aput-object v0, v33, v4

    .line 1154
    .line 1155
    new-instance v0, Lylb;

    .line 1156
    .line 1157
    sget-object v4, Lwly;->aT:Lwlp;

    .line 1158
    .line 1159
    const v6, -0x41fae148    # -0.13f

    .line 1160
    .line 1161
    .line 1162
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1163
    .line 1164
    .line 1165
    move-result-object v6

    .line 1166
    invoke-direct {v0, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1167
    .line 1168
    .line 1169
    const/16 v4, 0x19

    .line 1170
    .line 1171
    aput-object v0, v33, v4

    .line 1172
    .line 1173
    new-instance v0, Lylb;

    .line 1174
    .line 1175
    sget-object v4, Lwly;->aY:Lwlp;

    .line 1176
    .line 1177
    const/high16 v6, 0x40000000    # 2.0f

    .line 1178
    .line 1179
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v6

    .line 1183
    invoke-direct {v0, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1184
    .line 1185
    .line 1186
    const/16 v4, 0x1a

    .line 1187
    .line 1188
    aput-object v0, v33, v4

    .line 1189
    .line 1190
    new-instance v0, Lylb;

    .line 1191
    .line 1192
    sget-object v4, Lwly;->bh:Lwlp;

    .line 1193
    .line 1194
    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1195
    .line 1196
    .line 1197
    move-result-object v6

    .line 1198
    invoke-direct {v0, v4, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1199
    .line 1200
    .line 1201
    const/16 v4, 0x1b

    .line 1202
    .line 1203
    aput-object v0, v33, v4

    .line 1204
    .line 1205
    move-object/from16 v24, v15

    .line 1206
    .line 1207
    move-object/from16 v26, v27

    .line 1208
    .line 1209
    move-object/from16 v27, v28

    .line 1210
    .line 1211
    move-object/from16 v28, v21

    .line 1212
    .line 1213
    move-object/from16 v21, v22

    .line 1214
    .line 1215
    move-object/from16 v22, v23

    .line 1216
    .line 1217
    move-object/from16 v23, v14

    .line 1218
    .line 1219
    invoke-static/range {v21 .. v33}, Lwyx;->B(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lwyx;

    .line 1220
    .line 1221
    .line 1222
    move-result-object v0

    .line 1223
    invoke-virtual {v9, v0}, Lowb;->c(Ljava/util/List;)V

    .line 1224
    .line 1225
    .line 1226
    invoke-virtual {v3, v5}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 1227
    .line 1228
    .line 1229
    invoke-virtual {v5}, Lfly;->b()V

    .line 1230
    .line 1231
    .line 1232
    iput-object v5, v1, Lfmv;->l:Lfly;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 1233
    .line 1234
    goto :goto_8

    .line 1235
    :catchall_1
    move-exception v0

    .line 1236
    goto :goto_6

    .line 1237
    :catchall_2
    move-exception v0

    .line 1238
    const/16 v18, 0x0

    .line 1239
    .line 1240
    :goto_6
    move-object v11, v0

    .line 1241
    :goto_7
    sget-object v0, Lfmv;->a:Lxhg;

    .line 1242
    .line 1243
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1244
    .line 1245
    .line 1246
    move-result-object v5

    .line 1247
    const-string v8, "showMicEffectsPopup"

    .line 1248
    .line 1249
    const/16 v9, 0x2a4

    .line 1250
    .line 1251
    const-string v6, "Failed to initialize CircularEnergyShaderDrawable"

    .line 1252
    .line 1253
    const-string v7, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 1254
    .line 1255
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1256
    .line 1257
    .line 1258
    goto :goto_8

    .line 1259
    :cond_e
    const/16 v18, 0x0

    .line 1260
    .line 1261
    :goto_8
    iput-object v13, v1, Lfmv;->f:Landroid/view/View;

    .line 1262
    .line 1263
    move/from16 v3, v18

    .line 1264
    .line 1265
    invoke-virtual {v2, v3}, Landroid/view/View;->setAlpha(F)V

    .line 1266
    .line 1267
    .line 1268
    const/4 v7, 0x2

    .line 1269
    invoke-virtual {v2, v7}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 1270
    .line 1271
    .line 1272
    invoke-static {}, Lqyi;->v()Lqye;

    .line 1273
    .line 1274
    .line 1275
    move-result-object v0

    .line 1276
    invoke-virtual {v0, v13}, Lqye;->F(Landroid/view/View;)V

    .line 1277
    .line 1278
    .line 1279
    invoke-virtual {v0, v2}, Lqye;->e(Landroid/view/View;)V

    .line 1280
    .line 1281
    .line 1282
    invoke-virtual {v0}, Lqye;->P()V

    .line 1283
    .line 1284
    .line 1285
    invoke-virtual {v0}, Lqye;->Q()V

    .line 1286
    .line 1287
    .line 1288
    const/4 v9, 0x1

    .line 1289
    invoke-virtual {v0, v9}, Lqye;->B(Z)V

    .line 1290
    .line 1291
    .line 1292
    invoke-virtual {v0, v9}, Lqye;->o(Z)V

    .line 1293
    .line 1294
    .line 1295
    sget-object v3, Lqyf;->a:Lqyf;

    .line 1296
    .line 1297
    iput-object v3, v0, Lqye;->i:Lqyf;

    .line 1298
    .line 1299
    new-instance v3, Lfmu;

    .line 1300
    .line 1301
    invoke-direct {v3, v1, v2}, Lfmu;-><init>(Lfmv;Landroid/view/View;)V

    .line 1302
    .line 1303
    .line 1304
    iput-object v3, v0, Lqye;->d:Lqxc;

    .line 1305
    .line 1306
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 1307
    .line 1308
    .line 1309
    move-result-object v0

    .line 1310
    invoke-interface {v12, v0}, Lqxf;->v(Lqyi;)V

    .line 1311
    .line 1312
    .line 1313
    :cond_f
    return-void

    .line 1314
    nop

    .line 1315
    :array_0
    .array-data 4
        0x0
        0x0
        0x0
        0x0
    .end array-data

    .line 1316
    .line 1317
    .line 1318
    .line 1319
    .line 1320
    .line 1321
    .line 1322
    .line 1323
    .line 1324
    .line 1325
    .line 1326
    .line 1327
    :array_1
    .array-data 4
        0x40000000    # 2.0f
        0x40000000    # 2.0f
    .end array-data

    .line 1328
    .line 1329
    .line 1330
    .line 1331
    .line 1332
    .line 1333
    .line 1334
    .line 1335
    :array_2
    .array-data 4
        0x3f19999a    # 0.6f
        0x3f666666    # 0.9f
        -0x401ae148    # -1.79f
    .end array-data

    .line 1336
    .line 1337
    .line 1338
    .line 1339
    .line 1340
    .line 1341
    .line 1342
    .line 1343
    .line 1344
    .line 1345
    :array_3
    .array-data 4
        0x40800000    # 4.0f
        0x40800000    # 4.0f
    .end array-data
.end method

.method public final g()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lfmv;->d:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lnrp;->I()Loyq;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-string v1, "agentic_dictation_promo_banner"

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Loyq;->s(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const v1, 0x7f0e0040

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, v1}, Loyq;->A(I)V

    .line 18
    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-virtual {v0, v1}, Loyq;->x(Z)V

    .line 22
    .line 23
    .line 24
    sget-object v2, Loyx;->a:Loyx;

    .line 25
    .line 26
    iput-object v2, v0, Loyq;->h:Loyx;

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Loyq;->l(Z)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v1}, Loyq;->m(Z)V

    .line 32
    .line 33
    .line 34
    new-instance v2, Lfms;

    .line 35
    .line 36
    invoke-direct {v2, p0}, Lfms;-><init>(Lfmv;)V

    .line 37
    .line 38
    .line 39
    iput-object v2, v0, Loyq;->b:Loyy;

    .line 40
    .line 41
    new-instance v2, Lfll;

    .line 42
    .line 43
    const/4 v3, 0x7

    .line 44
    invoke-direct {v2, p0, v3}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    iput-object v2, v0, Loyq;->k:Ljava/lang/Runnable;

    .line 48
    .line 49
    new-instance v2, Lfbg;

    .line 50
    .line 51
    const/16 v3, 0xe

    .line 52
    .line 53
    invoke-direct {v2, p0, v3}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    iput-object v2, v0, Loyq;->j:Ljava/util/function/Consumer;

    .line 57
    .line 58
    invoke-virtual {v0}, Loyq;->a()Loyz;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    iput-boolean v1, p0, Lfmv;->d:Z

    .line 63
    .line 64
    invoke-static {v0}, Loyi;->a(Loyz;)V

    .line 65
    .line 66
    .line 67
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 4

    .line 1
    iget-object v0, p0, Lfmv;->f:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iput-object v1, p0, Lfmv;->f:Landroid/view/View;

    .line 7
    .line 8
    iget-object v2, p0, Lfmv;->k:Lnrb;

    .line 9
    .line 10
    invoke-virtual {v2}, Lnrb;->i()Lqxf;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-interface {v2, v0, v1, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object v0, p0, Lfmv;->l:Lfly;

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 23
    .line 24
    const/16 v2, 0x21

    .line 25
    .line 26
    if-lt v0, v2, :cond_1

    .line 27
    .line 28
    iget-object v0, p0, Lfmv;->l:Lfly;

    .line 29
    .line 30
    invoke-virtual {v0}, Lfly;->c()V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lfmv;->l:Lfly;

    .line 34
    .line 35
    :cond_1
    return-void
.end method

.method public final i()V
    .locals 5

    .line 1
    sget-object v0, Lfmv;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xb5

    .line 10
    .line 11
    const-string v2, "DefaultAgenticDictationPromoManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 14
    .line 15
    const-string v4, "stopTracking"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    iget-boolean v1, p0, Lfmv;->h:Z

    .line 24
    .line 25
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    const-string v2, "stopTracking: cancelling pending tasks (sendTriggerPending=%s)"

    .line 30
    .line 31
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    iput-boolean v0, p0, Lfmv;->e:Z

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    iput-object v0, p0, Lfmv;->i:Lpfx;

    .line 39
    .line 40
    invoke-virtual {p0}, Lfmv;->b()V

    .line 41
    .line 42
    .line 43
    return-void
.end method
