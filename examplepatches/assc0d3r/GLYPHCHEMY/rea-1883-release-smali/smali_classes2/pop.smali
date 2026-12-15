.class public final Lpop;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnzf;


# instance fields
.field public final a:Lpnq;

.field public final b:Lqxf;

.field public final c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

.field public final d:Ltqo;

.field public e:I

.field public f:I

.field public g:I

.field public h:Landroid/graphics/Rect;

.field public final i:Lpou;

.field public j:Z

.field public k:I

.field public l:I

.field public final m:Landroid/view/View$OnLayoutChangeListener;

.field private final n:Lpoo;

.field private o:Z

.field private p:I


# direct methods
.method private constructor <init>(Landroid/content/Context;Lpoo;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpnq;Lpnp;ZZ)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    iput v0, p0, Lpop;->p:I

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput v0, p0, Lpop;->f:I

    .line 9
    .line 10
    iput v0, p0, Lpop;->g:I

    .line 11
    .line 12
    new-instance v1, Landroid/graphics/Rect;

    .line 13
    .line 14
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lpop;->h:Landroid/graphics/Rect;

    .line 18
    .line 19
    iput-boolean v0, p0, Lpop;->o:Z

    .line 20
    .line 21
    const/4 v1, -0x1

    .line 22
    iput v1, p0, Lpop;->k:I

    .line 23
    .line 24
    iput v1, p0, Lpop;->l:I

    .line 25
    .line 26
    new-instance v1, Lprt;

    .line 27
    .line 28
    const/4 v2, 0x1

    .line 29
    invoke-direct {v1, p0, v2}, Lprt;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    iput-object v1, p0, Lpop;->m:Landroid/view/View$OnLayoutChangeListener;

    .line 33
    .line 34
    iput-object p2, p0, Lpop;->n:Lpoo;

    .line 35
    .line 36
    iput-object p5, p0, Lpop;->a:Lpnq;

    .line 37
    .line 38
    new-instance v1, Lpou;

    .line 39
    .line 40
    new-instance v3, Lpon;

    .line 41
    .line 42
    invoke-direct {v3, p0, p2, p5, p6}, Lpon;-><init>(Lpop;Lpoo;Lpnq;Lpnp;)V

    .line 43
    .line 44
    .line 45
    move-object p2, p1

    .line 46
    new-instance p1, Lppe;

    .line 47
    .line 48
    move-object v4, p4

    .line 49
    move-object p4, p3

    .line 50
    move-object p3, p5

    .line 51
    move-object p5, v4

    .line 52
    invoke-direct/range {p1 .. p6}, Lppe;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpnp;)V

    .line 53
    .line 54
    .line 55
    invoke-direct {v1, v3, p5, p1}, Lpou;-><init>(Lpot;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lppe;)V

    .line 56
    .line 57
    .line 58
    iput-object v1, p0, Lpop;->i:Lpou;

    .line 59
    .line 60
    invoke-interface {p3}, Lpnq;->E()Lqxf;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    iput-object p1, p0, Lpop;->b:Lqxf;

    .line 65
    .line 66
    new-instance p4, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 67
    .line 68
    invoke-direct {p4, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;-><init>(Landroid/content/Context;)V

    .line 69
    .line 70
    .line 71
    iput-object p4, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 72
    .line 73
    invoke-virtual {p4, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setClipChildren(Z)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p4, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setClipToPadding(Z)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {p4, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->i(Z)V

    .line 80
    .line 81
    .line 82
    invoke-interface {p3}, Lpnq;->A()Lpvz;

    .line 83
    .line 84
    .line 85
    move-result-object p2

    .line 86
    new-instance p3, Lpph;

    .line 87
    .line 88
    invoke-direct {p3, p0, p2, v2}, Lpph;-><init>(Lpop;Lpvz;I)V

    .line 89
    .line 90
    .line 91
    iput-object p3, p4, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->h:Lpox;

    .line 92
    .line 93
    new-instance p2, Landroid/view/ViewGroup$LayoutParams;

    .line 94
    .line 95
    const/4 p3, -0x2

    .line 96
    invoke-direct {p2, p3, p3}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p4, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 100
    .line 101
    .line 102
    const p2, 0x7f0b0692

    .line 103
    .line 104
    .line 105
    sget-object p3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 106
    .line 107
    invoke-virtual {p4, p2, p3}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setTag(ILjava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v1, p4}, Lpou;->c(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 111
    .line 112
    .line 113
    new-instance p2, Ltqo;

    .line 114
    .line 115
    invoke-direct {p2, p1, p7, p8}, Ltqo;-><init>(Lqxf;ZZ)V

    .line 116
    .line 117
    .line 118
    iput-object p2, p0, Lpop;->d:Ltqo;

    .line 119
    .line 120
    return-void
.end method

.method public static b(Landroid/content/Context;Lpoo;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lpnq;Lpnp;ZZ)Lpop;
    .locals 9

    .line 1
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->p:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move-object v4, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-static {v0}, Lj$/util/DesugarArrays;->stream([Ljava/lang/Object;)Lj$/util/stream/Stream;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    new-instance v2, Lnuz;

    .line 13
    .line 14
    const/16 v4, 0x11

    .line 15
    .line 16
    invoke-direct {v2, v4}, Lnuz;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-interface {v0}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {v0, v1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 32
    .line 33
    move-object v4, v0

    .line 34
    :goto_0
    if-eqz v4, :cond_1

    .line 35
    .line 36
    new-instance v0, Lpop;

    .line 37
    .line 38
    move-object v1, p0

    .line 39
    move-object v2, p1

    .line 40
    move-object v3, p2

    .line 41
    move-object v5, p3

    .line 42
    move-object v6, p4

    .line 43
    move v8, p5

    .line 44
    move v7, p6

    .line 45
    invoke-direct/range {v0 .. v8}, Lpop;-><init>(Landroid/content/Context;Lpoo;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpnq;Lpnp;ZZ)V

    .line 46
    .line 47
    .line 48
    move-object v1, v0

    .line 49
    :cond_1
    return-object v1
.end method


# virtual methods
.method public final a()Landroid/view/View;
    .locals 1

    .line 1
    iget-object v0, p0, Lpop;->i:Lpou;

    .line 2
    .line 3
    iget-object p0, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lpou;->c(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final c()V
    .locals 2

    .line 1
    iget v0, p0, Lpop;->e:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x3

    .line 9
    if-ne v0, v1, :cond_1

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lpop;->b:Lqxf;

    .line 12
    .line 13
    iget-object v1, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 14
    .line 15
    invoke-interface {v0, v1}, Lqxf;->h(Landroid/view/View;)V

    .line 16
    .line 17
    .line 18
    :cond_1
    iget-object v0, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 19
    .line 20
    iget-object v1, p0, Lpop;->m:Landroid/view/View$OnLayoutChangeListener;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lpop;->a:Lpnq;

    .line 26
    .line 27
    invoke-interface {v0, p0}, Lpnq;->d(Lnzf;)V

    .line 28
    .line 29
    .line 30
    const/4 v0, -0x1

    .line 31
    iput v0, p0, Lpop;->k:I

    .line 32
    .line 33
    iput v0, p0, Lpop;->l:I

    .line 34
    .line 35
    iget-object v0, p0, Lpop;->i:Lpou;

    .line 36
    .line 37
    invoke-virtual {v0}, Lpou;->e()V

    .line 38
    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    iput v0, p0, Lpop;->e:I

    .line 42
    .line 43
    :cond_2
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpop;->i:Lpou;

    .line 2
    .line 3
    iget-object p0, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 4
    .line 5
    sget-object v1, Lqge;->j:Lqge;

    .line 6
    .line 7
    sget-object v2, Lqgi;->c:Lqgi;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lpou;->c(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-virtual {p0, v1, v2, v0, v3}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->j(Lqge;Lqgi;Landroid/view/View;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lpop;->c()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 5
    .line 6
    sget-object v1, Lqge;->j:Lqge;

    .line 7
    .line 8
    sget-object v2, Lqgi;->c:Lqgi;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    invoke-virtual {v0, v1, v2, v3, v3}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->j(Lqge;Lqgi;Landroid/view/View;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput v0, p0, Lpop;->f:I

    .line 16
    .line 17
    iput v0, p0, Lpop;->g:I

    .line 18
    .line 19
    iget-object p0, p0, Lpop;->d:Ltqo;

    .line 20
    .line 21
    invoke-virtual {p0}, Ltqo;->a()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final f(J)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpop;->i:Lpou;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lpou;->i(J)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(Landroid/view/inputmethod/CursorAnchorInfo;Z)V
    .locals 11

    .line 1
    iget-object v2, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 2
    .line 3
    iget-object v0, v2, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->b:Landroid/view/View;

    .line 4
    .line 5
    if-eqz v0, :cond_8

    .line 6
    .line 7
    iget v0, p0, Lpop;->e:I

    .line 8
    .line 9
    const/4 v1, 0x3

    .line 10
    const/4 v8, 0x0

    .line 11
    const/4 v9, 0x2

    .line 12
    const/4 v10, 0x1

    .line 13
    if-ne v0, v9, :cond_0

    .line 14
    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Lpop;->b:Lqxf;

    .line 18
    .line 19
    invoke-interface {v0, v2, v8, v10}, Lqxf;->l(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 20
    .line 21
    .line 22
    iput v1, p0, Lpop;->e:I

    .line 23
    .line 24
    :cond_0
    if-nez p1, :cond_1

    .line 25
    .line 26
    iget-object p1, p0, Lpop;->d:Ltqo;

    .line 27
    .line 28
    iget-object p1, p1, Ltqo;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 29
    .line 30
    :cond_1
    if-eqz p1, :cond_4

    .line 31
    .line 32
    if-eq v10, p2, :cond_2

    .line 33
    .line 34
    move v1, v10

    .line 35
    :cond_2
    invoke-static {p1, v1}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lpop;->n:Lpoo;

    .line 39
    .line 40
    invoke-interface {v0}, Lpoo;->r()V

    .line 41
    .line 42
    .line 43
    new-instance v0, Landroid/graphics/Rect;

    .line 44
    .line 45
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 46
    .line 47
    .line 48
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 49
    .line 50
    .line 51
    invoke-static {v2, v0}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-eqz v1, :cond_3

    .line 60
    .line 61
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-nez v0, :cond_4

    .line 66
    .line 67
    :cond_3
    iget v0, p0, Lpop;->e:I

    .line 68
    .line 69
    if-eq v0, v9, :cond_8

    .line 70
    .line 71
    :cond_4
    iget-boolean v0, p0, Lpop;->j:Z

    .line 72
    .line 73
    move v1, v0

    .line 74
    iget-object v0, p0, Lpop;->d:Ltqo;

    .line 75
    .line 76
    if-eqz v1, :cond_5

    .line 77
    .line 78
    iget v3, p0, Lpop;->p:I

    .line 79
    .line 80
    iget v4, p0, Lpop;->f:I

    .line 81
    .line 82
    iget-object v5, p0, Lpop;->h:Landroid/graphics/Rect;

    .line 83
    .line 84
    iget-boolean v6, p0, Lpop;->o:Z

    .line 85
    .line 86
    move-object v1, p1

    .line 87
    invoke-virtual/range {v0 .. v6}, Ltqo;->c(Landroid/view/inputmethod/CursorAnchorInfo;Landroid/view/View;IILandroid/graphics/Rect;Z)Z

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    goto :goto_0

    .line 92
    :cond_5
    move-object v1, p1

    .line 93
    iget v3, p0, Lpop;->p:I

    .line 94
    .line 95
    iget v4, p0, Lpop;->f:I

    .line 96
    .line 97
    iget-object v5, p0, Lpop;->h:Landroid/graphics/Rect;

    .line 98
    .line 99
    iget-boolean v6, p0, Lpop;->o:Z

    .line 100
    .line 101
    iget v7, p0, Lpop;->g:I

    .line 102
    .line 103
    invoke-virtual/range {v0 .. v7}, Ltqo;->b(Landroid/view/inputmethod/CursorAnchorInfo;Landroid/view/View;IILandroid/graphics/Rect;ZI)Z

    .line 104
    .line 105
    .line 106
    move-result p1

    .line 107
    :goto_0
    if-eqz p1, :cond_8

    .line 108
    .line 109
    if-eqz p2, :cond_6

    .line 110
    .line 111
    iget-object p1, p0, Lpop;->a:Lpnq;

    .line 112
    .line 113
    const/16 p2, -0x27e4

    .line 114
    .line 115
    invoke-static {p2, v8}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 116
    .line 117
    .line 118
    move-result-object p2

    .line 119
    invoke-interface {p1, p2}, Lpnq;->O(Lojj;)V

    .line 120
    .line 121
    .line 122
    :cond_6
    iget p1, p0, Lpop;->e:I

    .line 123
    .line 124
    if-ne p1, v10, :cond_7

    .line 125
    .line 126
    iget-object p1, p0, Lpop;->i:Lpou;

    .line 127
    .line 128
    invoke-virtual {p1}, Lpou;->d()V

    .line 129
    .line 130
    .line 131
    :cond_7
    iput v9, p0, Lpop;->e:I

    .line 132
    .line 133
    :cond_8
    return-void
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpop;->d:Ltqo;

    .line 2
    .line 3
    iget-boolean p0, p0, Ltqo;->b:Z

    .line 4
    .line 5
    return p0
.end method

.method public final i(IZ)V
    .locals 2

    .line 1
    iget v0, p0, Lpop;->e:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x3

    .line 6
    if-ne v0, v1, :cond_1

    .line 7
    .line 8
    :cond_0
    iput-boolean p2, p0, Lpop;->j:Z

    .line 9
    .line 10
    iput p1, p0, Lpop;->p:I

    .line 11
    .line 12
    iget-object p1, p0, Lpop;->i:Lpou;

    .line 13
    .line 14
    invoke-virtual {p1}, Lpou;->d()V

    .line 15
    .line 16
    .line 17
    const/4 p1, 0x1

    .line 18
    iput p1, p0, Lpop;->e:I

    .line 19
    .line 20
    iget-object p2, p0, Lpop;->a:Lpnq;

    .line 21
    .line 22
    invoke-interface {p2, p0}, Lpnq;->b(Lnzf;)V

    .line 23
    .line 24
    .line 25
    iget-object p2, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 26
    .line 27
    iget-object v0, p0, Lpop;->m:Landroid/view/View$OnLayoutChangeListener;

    .line 28
    .line 29
    invoke-virtual {p2, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 30
    .line 31
    .line 32
    iget p2, p0, Lpop;->e:I

    .line 33
    .line 34
    if-ne p2, p1, :cond_1

    .line 35
    .line 36
    const/4 p1, 0x0

    .line 37
    iget-boolean p2, p0, Lpop;->j:Z

    .line 38
    .line 39
    invoke-virtual {p0, p1, p2}, Lpop;->g(Landroid/view/inputmethod/CursorAnchorInfo;Z)V

    .line 40
    .line 41
    .line 42
    :cond_1
    return-void
.end method

.method public final j()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpop;->o:Z

    .line 3
    .line 4
    return-void
.end method

.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 4

    .line 1
    iget v0, p0, Lpop;->e:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lpop;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 6
    .line 7
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0, p1}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_3

    .line 16
    .line 17
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionStart()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getSelectionEnd()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    iget v2, p0, Lpop;->k:I

    .line 26
    .line 27
    if-lez v2, :cond_0

    .line 28
    .line 29
    if-ne v0, v2, :cond_1

    .line 30
    .line 31
    :cond_0
    iget v2, p0, Lpop;->l:I

    .line 32
    .line 33
    if-lez v2, :cond_2

    .line 34
    .line 35
    if-eq v1, v2, :cond_2

    .line 36
    .line 37
    :cond_1
    iput v0, p0, Lpop;->k:I

    .line 38
    .line 39
    iput v1, p0, Lpop;->l:I

    .line 40
    .line 41
    iget v2, p0, Lpop;->e:I

    .line 42
    .line 43
    const/4 v3, 0x2

    .line 44
    if-ne v2, v3, :cond_2

    .line 45
    .line 46
    iget-boolean v2, p0, Lpop;->j:Z

    .line 47
    .line 48
    if-nez v2, :cond_3

    .line 49
    .line 50
    :cond_2
    iput v0, p0, Lpop;->k:I

    .line 51
    .line 52
    iput v1, p0, Lpop;->l:I

    .line 53
    .line 54
    iget-boolean v0, p0, Lpop;->j:Z

    .line 55
    .line 56
    invoke-virtual {p0, p1, v0}, Lpop;->g(Landroid/view/inputmethod/CursorAnchorInfo;Z)V

    .line 57
    .line 58
    .line 59
    iget-object p0, p0, Lpop;->d:Ltqo;

    .line 60
    .line 61
    iput-object p1, p0, Ltqo;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 62
    .line 63
    :cond_3
    return-void
.end method
