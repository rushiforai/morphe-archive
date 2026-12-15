.class public final Lpqd;
.super Landroid/widget/LinearLayout;
.source "PG"


# instance fields
.field public final a:I

.field public final b:I

.field public final c:I

.field public d:I

.field public e:Z

.field public f:I

.field public g:Lpqf;

.field private final h:Z

.field private final i:Z

.field private final j:Z

.field private final k:Landroid/content/Context;

.field private l:Z

.field private m:I

.field private final n:Z

.field private final o:I

.field private final p:Lpqe;


# direct methods
.method public constructor <init>(Landroid/content/Context;IIZZIIZZZLpqe;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpqd;->k:Landroid/content/Context;

    .line 5
    .line 6
    iput p2, p0, Lpqd;->a:I

    .line 7
    .line 8
    iput p3, p0, Lpqd;->o:I

    .line 9
    .line 10
    iput-boolean p4, p0, Lpqd;->h:Z

    .line 11
    .line 12
    iput-boolean p5, p0, Lpqd;->i:Z

    .line 13
    .line 14
    iput p6, p0, Lpqd;->c:I

    .line 15
    .line 16
    iput p7, p0, Lpqd;->b:I

    .line 17
    .line 18
    iput-boolean p8, p0, Lpqd;->l:Z

    .line 19
    .line 20
    iput-boolean p9, p0, Lpqd;->j:Z

    .line 21
    .line 22
    iput-boolean p10, p0, Lpqd;->n:Z

    .line 23
    .line 24
    iput-object p11, p0, Lpqd;->p:Lpqe;

    .line 25
    .line 26
    return-void
.end method

.method private final m(II)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lpqd;->o:I

    .line 4
    .line 5
    const v2, 0x7fffffff

    .line 6
    .line 7
    .line 8
    const/4 v3, -0x1

    .line 9
    if-eq v1, v2, :cond_0

    .line 10
    .line 11
    add-int/2addr v1, v3

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move/from16 v1, p1

    .line 14
    .line 15
    :goto_0
    invoke-virtual {v0}, Lpqd;->getChildCount()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    :goto_1
    const/4 v4, 0x1

    .line 20
    if-gt v2, v1, :cond_4

    .line 21
    .line 22
    iget-object v5, v0, Lpqd;->p:Lpqe;

    .line 23
    .line 24
    iget-boolean v6, v0, Lpqd;->i:Z

    .line 25
    .line 26
    const/4 v7, 0x0

    .line 27
    if-eqz v6, :cond_2

    .line 28
    .line 29
    if-nez v2, :cond_2

    .line 30
    .line 31
    if-nez p2, :cond_1

    .line 32
    .line 33
    move v13, v4

    .line 34
    move v12, v7

    .line 35
    goto :goto_2

    .line 36
    :cond_1
    move v12, v7

    .line 37
    move v13, v12

    .line 38
    goto :goto_2

    .line 39
    :cond_2
    move v12, v2

    .line 40
    move v13, v7

    .line 41
    :goto_2
    iget-boolean v2, v0, Lpqd;->l:Z

    .line 42
    .line 43
    xor-int/lit8 v14, v2, 0x1

    .line 44
    .line 45
    iget-boolean v15, v0, Lpqd;->n:Z

    .line 46
    .line 47
    new-instance v6, Lpqf;

    .line 48
    .line 49
    iget-object v7, v5, Lpqe;->a:Landroid/content/Context;

    .line 50
    .line 51
    iget-object v8, v5, Lpqe;->b:Ltol;

    .line 52
    .line 53
    iget-object v9, v5, Lpqe;->c:Lpqu;

    .line 54
    .line 55
    iget v10, v5, Lpqe;->d:I

    .line 56
    .line 57
    iget v11, v5, Lpqe;->e:I

    .line 58
    .line 59
    invoke-direct/range {v6 .. v15}, Lpqf;-><init>(Landroid/content/Context;Ltol;Lpqu;IIIZZZ)V

    .line 60
    .line 61
    .line 62
    iget-boolean v2, v0, Lpqd;->h:Z

    .line 63
    .line 64
    if-eqz v2, :cond_3

    .line 65
    .line 66
    new-instance v2, Landroid/widget/LinearLayout$LayoutParams;

    .line 67
    .line 68
    const/4 v4, -0x2

    .line 69
    const/high16 v5, 0x3f800000    # 1.0f

    .line 70
    .line 71
    invoke-direct {v2, v3, v4, v5}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v6, v2}, Lpqd;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 75
    .line 76
    .line 77
    goto :goto_3

    .line 78
    :cond_3
    iget-object v2, v0, Lpqd;->k:Landroid/content/Context;

    .line 79
    .line 80
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    const v4, 0x7f0700ad

    .line 85
    .line 86
    .line 87
    invoke-virtual {v2, v4}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;

    .line 92
    .line 93
    invoke-direct {v4, v3, v2}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0, v6, v4}, Lpqd;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V

    .line 97
    .line 98
    .line 99
    :goto_3
    iget v2, v0, Lpqd;->f:I

    .line 100
    .line 101
    iget v4, v0, Lpqd;->b:I

    .line 102
    .line 103
    iget v5, v0, Lpqd;->c:I

    .line 104
    .line 105
    iput v2, v6, Lpqf;->e:I

    .line 106
    .line 107
    iput v4, v6, Lpqf;->g:I

    .line 108
    .line 109
    iget-object v7, v6, Lpqf;->a:Lpqg;

    .line 110
    .line 111
    iget v6, v6, Lpqf;->b:I

    .line 112
    .line 113
    invoke-virtual {v7, v2, v6, v4, v5}, Lpqg;->d(IIII)V

    .line 114
    .line 115
    .line 116
    add-int/lit8 v2, v12, 0x1

    .line 117
    .line 118
    goto :goto_1

    .line 119
    :cond_4
    iget-boolean v1, v0, Lpqd;->j:Z

    .line 120
    .line 121
    if-eqz v1, :cond_5

    .line 122
    .line 123
    iget-object v1, v0, Lpqd;->k:Landroid/content/Context;

    .line 124
    .line 125
    const v2, 0x7f08069f

    .line 126
    .line 127
    .line 128
    invoke-virtual {v1, v2}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    if-eqz v1, :cond_5

    .line 133
    .line 134
    invoke-virtual {v0, v1}, Lpqd;->setDividerDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 135
    .line 136
    .line 137
    const/4 v1, 0x2

    .line 138
    invoke-virtual {v0, v1}, Lpqd;->setShowDividers(I)V

    .line 139
    .line 140
    .line 141
    :cond_5
    iget-boolean v1, v0, Lpqd;->l:Z

    .line 142
    .line 143
    invoke-virtual {v0, v1, v4}, Lpqd;->l(ZZ)Z

    .line 144
    .line 145
    .line 146
    return-void
.end method


# virtual methods
.method public final a(I)Lozm;
    .locals 1

    .line 1
    iget-object p0, p0, Lpqd;->g:Lpqf;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_4

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lpqf;->getChildAt(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move-object p0, v0

    .line 18
    :goto_0
    if-eqz p0, :cond_1

    .line 19
    .line 20
    sget-object p1, Lqdz;->a:Lqdz;

    .line 21
    .line 22
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->b(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_1

    .line 27
    :cond_1
    move-object p0, v0

    .line 28
    :goto_1
    if-eqz p0, :cond_2

    .line 29
    .line 30
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_2

    .line 35
    :cond_2
    move-object p0, v0

    .line 36
    :goto_2
    if-eqz p0, :cond_3

    .line 37
    .line 38
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 39
    .line 40
    goto :goto_3

    .line 41
    :cond_3
    move-object p0, v0

    .line 42
    :goto_3
    instance-of p1, p0, Ltoi;

    .line 43
    .line 44
    if-eqz p1, :cond_4

    .line 45
    .line 46
    check-cast p0, Ltoi;

    .line 47
    .line 48
    iget-object v0, p0, Ltoi;->a:Lozm;

    .line 49
    .line 50
    :cond_4
    return-object v0
.end method

.method public final b()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 3

    .line 1
    iget-object v0, p0, Lpqd;->g:Lpqf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move v0, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget v0, v0, Lpqf;->f:I

    .line 9
    .line 10
    :goto_0
    invoke-virtual {p0}, Lpqd;->k()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_1

    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    invoke-virtual {p0, v0}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lpqf;

    .line 23
    .line 24
    invoke-virtual {p0, v1}, Lpqf;->getChildAt(I)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_1
    const/4 p0, 0x0

    .line 32
    :goto_1
    return-object p0
.end method

.method public final c()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    check-cast p0, Landroid/widget/LinearLayout;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/widget/LinearLayout;->getChildCount()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return-object p0
.end method

.method public final d()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 1

    .line 1
    iget-object v0, p0, Lpqd;->g:Lpqf;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget v0, v0, Lpqf;->f:I

    .line 8
    .line 9
    :goto_0
    if-lez v0, :cond_1

    .line 10
    .line 11
    add-int/lit8 v0, v0, -0x1

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lpqf;

    .line 18
    .line 19
    invoke-virtual {p0}, Lpqf;->b()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_1

    .line 24
    :cond_1
    const/4 p0, 0x0

    .line 25
    :goto_1
    return-object p0
.end method

.method public final e(Lozm;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    invoke-virtual {p0}, Lpqd;->getChildCount()I

    .line 4
    .line 5
    .line 6
    move-result v2

    .line 7
    const/4 v3, 0x0

    .line 8
    if-ge v1, v2, :cond_2

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lpqf;

    .line 15
    .line 16
    iget v4, v2, Lpqf;->e:I

    .line 17
    .line 18
    if-eqz v4, :cond_1

    .line 19
    .line 20
    move v4, v0

    .line 21
    :goto_1
    invoke-virtual {v2}, Lpqf;->getChildCount()I

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    if-ge v4, v5, :cond_1

    .line 26
    .line 27
    invoke-virtual {v2, v4}, Lpqf;->getChildAt(I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    check-cast v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 32
    .line 33
    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 34
    .line 35
    sget-object v7, Lqdz;->a:Lqdz;

    .line 36
    .line 37
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->b(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    if-eqz v6, :cond_0

    .line 42
    .line 43
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 44
    .line 45
    .line 46
    move-result-object v7

    .line 47
    iget-object v7, v7, Lqey;->e:Ljava/lang/Object;

    .line 48
    .line 49
    if-eqz v7, :cond_0

    .line 50
    .line 51
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    iget-object v6, v6, Lqey;->e:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast v6, Ltoi;

    .line 58
    .line 59
    iget-object v6, v6, Ltoi;->a:Lozm;

    .line 60
    .line 61
    invoke-virtual {v6, p1}, Lozm;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    if-eqz v6, :cond_0

    .line 66
    .line 67
    move-object v3, v5

    .line 68
    goto :goto_2

    .line 69
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_1
    :goto_2
    if-nez v3, :cond_2

    .line 73
    .line 74
    add-int/lit8 v1, v1, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_2
    return-object v3
.end method

.method public final f(Ljava/util/List;I)V
    .locals 11

    .line 1
    iget-boolean v0, p0, Lpqd;->e:Z

    .line 2
    .line 3
    if-nez v0, :cond_7

    .line 4
    .line 5
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_7

    .line 10
    .line 11
    iget v0, p0, Lpqd;->f:I

    .line 12
    .line 13
    if-eqz v0, :cond_7

    .line 14
    .line 15
    iget v0, p0, Lpqd;->m:I

    .line 16
    .line 17
    invoke-direct {p0, v0, p2}, Lpqd;->m(II)V

    .line 18
    .line 19
    .line 20
    iget v0, p0, Lpqd;->m:I

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lpqf;

    .line 27
    .line 28
    invoke-virtual {v0}, Lpqf;->getChildCount()I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    const/4 v2, 0x0

    .line 33
    const/4 v3, 0x1

    .line 34
    if-lez v1, :cond_0

    .line 35
    .line 36
    move v4, v3

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    move v4, v2

    .line 39
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 40
    .line 41
    .line 42
    move-result v5

    .line 43
    iget v6, p0, Lpqd;->d:I

    .line 44
    .line 45
    add-int/2addr v6, p2

    .line 46
    :goto_1
    if-ge v6, v5, :cond_6

    .line 47
    .line 48
    invoke-interface {p1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v7

    .line 52
    check-cast v7, Lozm;

    .line 53
    .line 54
    add-int/lit8 v8, v5, -0x1

    .line 55
    .line 56
    if-ne v6, v8, :cond_1

    .line 57
    .line 58
    move v8, v3

    .line 59
    goto :goto_2

    .line 60
    :cond_1
    move v8, v2

    .line 61
    :goto_2
    iget v9, p0, Lpqd;->d:I

    .line 62
    .line 63
    add-int/2addr v9, v3

    .line 64
    iput v9, p0, Lpqd;->d:I

    .line 65
    .line 66
    invoke-virtual {v0, v7, v8}, Lpqf;->a(Lozm;Z)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 67
    .line 68
    .line 69
    move-result-object v9

    .line 70
    if-nez v9, :cond_4

    .line 71
    .line 72
    iget v0, p0, Lpqd;->m:I

    .line 73
    .line 74
    add-int/lit8 v4, v0, 0x1

    .line 75
    .line 76
    iput v4, p0, Lpqd;->m:I

    .line 77
    .line 78
    iget v9, p0, Lpqd;->o:I

    .line 79
    .line 80
    const v10, 0x7fffffff

    .line 81
    .line 82
    .line 83
    if-ne v9, v10, :cond_2

    .line 84
    .line 85
    invoke-direct {p0, v4, p2}, Lpqd;->m(II)V

    .line 86
    .line 87
    .line 88
    goto :goto_3

    .line 89
    :cond_2
    if-lt v4, v9, :cond_3

    .line 90
    .line 91
    iget p1, p0, Lpqd;->d:I

    .line 92
    .line 93
    add-int/lit8 p1, p1, -0x1

    .line 94
    .line 95
    iput p1, p0, Lpqd;->d:I

    .line 96
    .line 97
    iput v0, p0, Lpqd;->m:I

    .line 98
    .line 99
    iput-boolean v3, p0, Lpqd;->e:Z

    .line 100
    .line 101
    goto :goto_5

    .line 102
    :cond_3
    :goto_3
    iget v0, p0, Lpqd;->m:I

    .line 103
    .line 104
    invoke-virtual {p0, v0}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    check-cast v0, Lpqf;

    .line 109
    .line 110
    invoke-virtual {v0, v7, v8}, Lpqf;->a(Lozm;Z)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 111
    .line 112
    .line 113
    goto :goto_4

    .line 114
    :cond_4
    if-eqz v4, :cond_5

    .line 115
    .line 116
    add-int/lit8 v4, v1, -0x1

    .line 117
    .line 118
    if-ltz v4, :cond_5

    .line 119
    .line 120
    invoke-virtual {v0}, Lpqf;->getChildCount()I

    .line 121
    .line 122
    .line 123
    move-result v7

    .line 124
    if-lez v7, :cond_5

    .line 125
    .line 126
    invoke-virtual {v0, v4}, Lpqf;->getChildAt(I)Landroid/view/View;

    .line 127
    .line 128
    .line 129
    move-result-object v4

    .line 130
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 131
    .line 132
    invoke-virtual {v0, v4, v2, v2}, Lpqf;->d(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V

    .line 133
    .line 134
    .line 135
    :cond_5
    :goto_4
    add-int/lit8 v6, v6, 0x1

    .line 136
    .line 137
    move v4, v2

    .line 138
    goto :goto_1

    .line 139
    :cond_6
    invoke-virtual {v0}, Lpqf;->e()V

    .line 140
    .line 141
    .line 142
    :cond_7
    :goto_5
    return-void
.end method

.method public final g()V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    invoke-virtual {p0}, Lpqd;->getChildCount()I

    .line 4
    .line 5
    .line 6
    move-result v2

    .line 7
    if-ge v1, v2, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0, v1}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    check-cast v2, Lpqf;

    .line 14
    .line 15
    invoke-virtual {v2}, Lpqf;->getChildCount()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    move v4, v0

    .line 20
    :goto_1
    if-ge v4, v3, :cond_1

    .line 21
    .line 22
    invoke-virtual {v2, v4}, Lpqf;->getChildAt(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v5

    .line 26
    check-cast v5, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 27
    .line 28
    iget-object v6, v2, Lpqf;->h:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 29
    .line 30
    if-eq v5, v6, :cond_0

    .line 31
    .line 32
    iget-object v6, v2, Lpqf;->c:Ltol;

    .line 33
    .line 34
    invoke-virtual {v6, v5}, Ltol;->i(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    invoke-virtual {v2}, Lpqf;->removeAllViews()V

    .line 41
    .line 42
    .line 43
    add-int/lit8 v1, v1, 0x1

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_2
    iput-boolean v0, p0, Lpqd;->e:Z

    .line 47
    .line 48
    iput v0, p0, Lpqd;->m:I

    .line 49
    .line 50
    iput v0, p0, Lpqd;->d:I

    .line 51
    .line 52
    const/4 v0, 0x0

    .line 53
    iput-object v0, p0, Lpqd;->g:Lpqf;

    .line 54
    .line 55
    iget v0, p0, Lpqd;->o:I

    .line 56
    .line 57
    const v1, 0x7fffffff

    .line 58
    .line 59
    .line 60
    if-ne v0, v1, :cond_3

    .line 61
    .line 62
    invoke-virtual {p0}, Lpqd;->removeAllViews()V

    .line 63
    .line 64
    .line 65
    :cond_3
    return-void
.end method

.method public final h(I)V
    .locals 1

    .line 1
    if-lez p1, :cond_0

    .line 2
    .line 3
    iget v0, p0, Lpqd;->f:I

    .line 4
    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    iput p1, p0, Lpqd;->f:I

    .line 8
    .line 9
    invoke-virtual {p0}, Lpqd;->g()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final i(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpqd;->g:Lpqf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lpqf;->c(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final j()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpqd;->g:Lpqf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lpqf;->f:I

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public final k()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpqd;->g:Lpqf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lpqd;->m:I

    .line 6
    .line 7
    iget v0, v0, Lpqf;->f:I

    .line 8
    .line 9
    if-eq v0, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method public final l(ZZ)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p2, :cond_0

    .line 3
    .line 4
    iget-boolean p2, p0, Lpqd;->l:Z

    .line 5
    .line 6
    if-eq p2, p1, :cond_4

    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lpqd;->getChildCount()I

    .line 9
    .line 10
    .line 11
    move-result p2

    .line 12
    if-eqz p2, :cond_4

    .line 13
    .line 14
    const/4 p2, 0x1

    .line 15
    move v1, p2

    .line 16
    :goto_0
    invoke-virtual {p0}, Lpqd;->getChildCount()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-ge v1, v2, :cond_2

    .line 21
    .line 22
    invoke-virtual {p0, v1}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    if-eq p2, p1, :cond_1

    .line 27
    .line 28
    const/16 v3, 0x8

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_1
    move v3, v0

    .line 32
    :goto_1
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V

    .line 33
    .line 34
    .line 35
    add-int/lit8 v1, v1, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_2
    iget-boolean v1, p0, Lpqd;->l:Z

    .line 39
    .line 40
    if-eq v1, p1, :cond_3

    .line 41
    .line 42
    iput-boolean p1, p0, Lpqd;->l:Z

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Lpqd;->getChildAt(I)Landroid/view/View;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lpqf;

    .line 49
    .line 50
    xor-int/2addr p1, p2

    .line 51
    iget-object v0, p0, Lpqf;->h:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 52
    .line 53
    if-eqz v0, :cond_3

    .line 54
    .line 55
    iget-object p0, p0, Lpqf;->d:Lpqu;

    .line 56
    .line 57
    if-eqz p0, :cond_3

    .line 58
    .line 59
    invoke-virtual {p0, v0, p1}, Lpqu;->a(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Z)V

    .line 60
    .line 61
    .line 62
    :cond_3
    move v0, p2

    .line 63
    :cond_4
    return v0
.end method
