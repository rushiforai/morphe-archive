.class public final Ljvq;
.super Lrek;
.source "PG"


# static fields
.field public static final synthetic u:I


# instance fields
.field public final s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

.field public final t:Ljvv;

.field private final v:Landroid/widget/ImageView;

.field private final w:Lhac;

.field private final x:Loee;


# direct methods
.method public constructor <init>(Landroid/view/View;Ljvv;Lhac;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0b05e9

    .line 5
    .line 6
    .line 7
    invoke-static {p1, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 12
    .line 13
    iput-object v0, p0, Ljvq;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 14
    .line 15
    const v0, 0x7f0b2a1c

    .line 16
    .line 17
    .line 18
    invoke-static {p1, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Landroid/widget/ImageView;

    .line 23
    .line 24
    iput-object p1, p0, Ljvq;->v:Landroid/widget/ImageView;

    .line 25
    .line 26
    iput-object p2, p0, Ljvq;->t:Ljvv;

    .line 27
    .line 28
    iput-object p3, p0, Ljvq;->w:Lhac;

    .line 29
    .line 30
    invoke-virtual {p3}, Lhac;->d()Loee;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    iput-object p1, p0, Ljvq;->x:Loee;

    .line 35
    .line 36
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 4

    .line 1
    check-cast p1, Ljvs;

    .line 2
    .line 3
    invoke-static {}, Loip;->a()Loio;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p1}, Ljvs;->a()Ljvo;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v2, v1, Ljvo;->a:Ljava/lang/String;

    .line 12
    .line 13
    iget-boolean v1, v1, Ljvo;->b:Z

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Ljvq;->w:Lhac;

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Lhac;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-nez v3, :cond_0

    .line 28
    .line 29
    move-object v2, v1

    .line 30
    :cond_0
    iget-object v1, p0, Ljvq;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 31
    .line 32
    invoke-virtual {v0, v2}, Loio;->d(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, p2}, Loio;->h(I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Loio;->a()Loip;

    .line 39
    .line 40
    .line 41
    move-result-object p2

    .line 42
    invoke-virtual {v1, p2}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->e(Loip;)V

    .line 43
    .line 44
    .line 45
    sget-object p2, Lxed;->a:Lwyx;

    .line 46
    .line 47
    iput-object p2, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b:Lwyx;

    .line 48
    .line 49
    iget-object p2, p0, Ljvq;->x:Loee;

    .line 50
    .line 51
    invoke-virtual {p1}, Ljvs;->a()Ljvo;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    iget-object p1, p1, Ljvo;->a:Ljava/lang/String;

    .line 56
    .line 57
    invoke-virtual {p2, p1}, Loee;->h(Ljava/lang/String;)Lwyx;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-virtual {p1}, Lwyx;->size()I

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    const/4 v0, 0x1

    .line 66
    if-le p2, v0, :cond_1

    .line 67
    .line 68
    iput-object p1, v1, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b:Lwyx;

    .line 69
    .line 70
    iget-object p1, p0, Ljvq;->v:Landroid/widget/ImageView;

    .line 71
    .line 72
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getContext()Landroid/content/Context;

    .line 73
    .line 74
    .line 75
    move-result-object p2

    .line 76
    const v2, 0x7f0400ec

    .line 77
    .line 78
    .line 79
    invoke-static {p2, v2}, Lslw;->k(Landroid/content/Context;I)I

    .line 80
    .line 81
    .line 82
    move-result p2

    .line 83
    invoke-virtual {p1, p2}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 84
    .line 85
    .line 86
    const/4 p2, 0x0

    .line 87
    invoke-virtual {p1, p2}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_1
    iget-object p1, p0, Ljvq;->v:Landroid/widget/ImageView;

    .line 92
    .line 93
    const/4 p2, 0x0

    .line 94
    invoke-virtual {p1, p2}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 95
    .line 96
    .line 97
    const/16 p2, 0x8

    .line 98
    .line 99
    invoke-virtual {p1, p2}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 100
    .line 101
    .line 102
    :goto_0
    new-instance p1, Lofo;

    .line 103
    .line 104
    invoke-direct {p1, p0, v0}, Lofo;-><init>(Ljvq;I)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v1, p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->f(Loiq;)V

    .line 108
    .line 109
    .line 110
    new-instance p1, Ljvp;

    .line 111
    .line 112
    invoke-direct {p1, p0}, Ljvp;-><init>(Ljvq;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v1, p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setOnContextClickListener(Landroid/view/View$OnContextClickListener;)V

    .line 116
    .line 117
    .line 118
    return-void
.end method

.method public final I()V
    .locals 1

    .line 1
    iget-object p0, p0, Ljvq;->s:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->f(Loiq;)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->setOnContextClickListener(Landroid/view/View$OnContextClickListener;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final J(Landroid/view/View;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_2

    .line 7
    .line 8
    move-object v4, v0

    .line 9
    check-cast v4, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 10
    .line 11
    iget-object v6, v4, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->b:Lwyx;

    .line 12
    .line 13
    invoke-virtual {v6}, Lwyx;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_2

    .line 18
    .line 19
    move-object/from16 v0, p0

    .line 20
    .line 21
    iget-object v0, v0, Ljvq;->t:Ljvv;

    .line 22
    .line 23
    iget-object v1, v0, Ljvv;->b:Lkbf;

    .line 24
    .line 25
    invoke-interface {v1}, Lkbf;->E()Lpnq;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    iget-object v5, v0, Ljvv;->e:Lngt;

    .line 30
    .line 31
    invoke-interface {v3, v5}, Lpnq;->eh(Lngt;)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v1}, Lkbf;->E()Lpnq;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-interface {v3}, Lpnq;->dB()Lmrd;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    const v5, 0x7f140859

    .line 43
    .line 44
    .line 45
    invoke-interface {v3, v5}, Lmrd;->f(I)V

    .line 46
    .line 47
    .line 48
    iget-object v3, v0, Ljvv;->g:Logv;

    .line 49
    .line 50
    move-object v5, v3

    .line 51
    check-cast v5, Lhaf;

    .line 52
    .line 53
    invoke-virtual {v5}, Lhaf;->c()V

    .line 54
    .line 55
    .line 56
    const/4 v5, 0x2

    .line 57
    new-array v7, v5, [I

    .line 58
    .line 59
    invoke-interface {v1}, Lkbf;->c()Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object v8

    .line 63
    const/16 v16, 0x1

    .line 64
    .line 65
    if-eqz v8, :cond_0

    .line 66
    .line 67
    invoke-virtual {v8, v7}, Landroid/view/View;->getLocationInWindow([I)V

    .line 68
    .line 69
    .line 70
    aget v9, v7, v2

    .line 71
    .line 72
    invoke-virtual {v8}, Landroid/view/View;->getWidth()I

    .line 73
    .line 74
    .line 75
    move-result v8

    .line 76
    add-int/2addr v9, v8

    .line 77
    aput v9, v7, v16

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_0
    aput v2, v7, v2

    .line 81
    .line 82
    iget-object v8, v0, Ljvv;->a:Landroid/content/Context;

    .line 83
    .line 84
    invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 85
    .line 86
    .line 87
    move-result-object v8

    .line 88
    invoke-virtual {v8}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 89
    .line 90
    .line 91
    move-result-object v8

    .line 92
    iget v8, v8, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 93
    .line 94
    aput v8, v7, v16

    .line 95
    .line 96
    :goto_0
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getWidth()I

    .line 97
    .line 98
    .line 99
    move-result v9

    .line 100
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getHeight()I

    .line 101
    .line 102
    .line 103
    move-result v10

    .line 104
    iget v11, v4, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->a:F

    .line 105
    .line 106
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->getParent()Landroid/view/ViewParent;

    .line 107
    .line 108
    .line 109
    move-result-object v8

    .line 110
    check-cast v8, Landroid/view/View;

    .line 111
    .line 112
    move-object v12, v7

    .line 113
    new-instance v7, Ljkq;

    .line 114
    .line 115
    invoke-direct {v7, v0, v5}, Ljkq;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    invoke-interface {v1}, Lkbf;->c()Landroid/view/View;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    const/high16 v1, 0x3f800000    # 1.0f

    .line 123
    .line 124
    if-eqz v0, :cond_1

    .line 125
    .line 126
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 127
    .line 128
    .line 129
    move-result-object v5

    .line 130
    if-eqz v5, :cond_1

    .line 131
    .line 132
    iget v13, v5, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 133
    .line 134
    if-lez v13, :cond_1

    .line 135
    .line 136
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    int-to-float v0, v0

    .line 141
    iget v1, v5, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 142
    .line 143
    int-to-float v1, v1

    .line 144
    div-float v1, v0, v1

    .line 145
    .line 146
    :cond_1
    move-object v0, v12

    .line 147
    aget v12, v0, v2

    .line 148
    .line 149
    aget v13, v0, v16

    .line 150
    .line 151
    iget-object v14, v4, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 152
    .line 153
    const/4 v15, 0x0

    .line 154
    move-object v5, v8

    .line 155
    move v8, v1

    .line 156
    invoke-virtual/range {v3 .. v15}, Logv;->f(Landroid/view/View;Landroid/view/View;Lwyx;Landroid/widget/PopupWindow$OnDismissListener;FIIFIILoip;Ljava/lang/CharSequence;)V

    .line 157
    .line 158
    .line 159
    move/from16 v2, v16

    .line 160
    .line 161
    :cond_2
    return v2
.end method
