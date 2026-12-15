.class public final Ligo;
.super Ljx;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final d:Landroid/content/Context;

.field public e:Ljava/util/List;

.field public f:Ljava/util/List;

.field public final g:Landroid/util/SparseArray;

.field public final h:Ljava/util/Map;

.field public final i:Lmrb;

.field public j:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/languageselection/LanguageLayoutPreviewAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ligo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljx;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ligo;->g:Landroid/util/SparseArray;

    .line 10
    .line 11
    new-instance v0, Lazo;

    .line 12
    .line 13
    invoke-direct {v0}, Lazo;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Ligo;->h:Ljava/util/Map;

    .line 17
    .line 18
    iput-object p1, p0, Ligo;->d:Landroid/content/Context;

    .line 19
    .line 20
    invoke-static {p1}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    iput-object p1, p0, Ligo;->i:Lmrb;

    .line 25
    .line 26
    return-void
.end method

.method public static y(Lpho;)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-interface {p0}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 6
    .line 7
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 8
    .line 9
    return-object p0
.end method


# virtual methods
.method public final A(Ljava/util/List;Ljava/util/List;)V
    .locals 1

    .line 1
    iget-object v0, p0, Ligo;->g:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/util/SparseArray;->clear()V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Ligo;->e:Ljava/util/List;

    .line 12
    .line 13
    new-instance p1, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {p1, p2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Ligo;->f:Ljava/util/List;

    .line 19
    .line 20
    invoke-virtual {p0}, Ljx;->gO()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final close()V
    .locals 6

    .line 1
    iget-object v0, p0, Ligo;->h:Ljava/util/Map;

    .line 2
    .line 3
    new-instance v1, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v3, 0x0

    .line 17
    move v4, v3

    .line 18
    :goto_0
    if-ge v4, v2, :cond_0

    .line 19
    .line 20
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v5

    .line 24
    check-cast v5, Lycb;

    .line 25
    .line 26
    invoke-interface {v5, v3}, Lycb;->cancel(Z)Z

    .line 27
    .line 28
    .line 29
    add-int/lit8 v4, v4, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Ligo;->g:Landroid/util/SparseArray;

    .line 36
    .line 37
    invoke-virtual {v0}, Landroid/util/SparseArray;->clear()V

    .line 38
    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    iput-object v0, p0, Ligo;->j:Lcom/google/android/apps/inputmethod/libs/languageselection/preference/KeyboardLayoutListPreference;

    .line 42
    .line 43
    return-void
.end method

.method public final bridge synthetic d(Landroid/view/ViewGroup;I)Lku;
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const p2, 0x7f0e069a

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    invoke-virtual {p0, p2, p1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    new-instance p1, Lonl;

    .line 18
    .line 19
    const/4 p2, 0x0

    .line 20
    invoke-direct {p1, p0, p2}, Lonl;-><init>(Landroid/view/View;[B)V

    .line 21
    .line 22
    .line 23
    return-object p1
.end method

.method public final gJ()I
    .locals 0

    .line 1
    iget-object p0, p0, Ligo;->e:Ljava/util/List;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    :goto_0
    return p0
.end method

.method public final bridge synthetic p(Lku;I)V
    .locals 10

    .line 1
    move-object v2, p1

    .line 2
    check-cast v2, Lonl;

    .line 3
    .line 4
    iget-object p1, p0, Ligo;->g:Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-virtual {p1, p2, v2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Ligo;->e:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {p1, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    move-object v3, p1

    .line 16
    check-cast v3, Lpho;

    .line 17
    .line 18
    if-eqz v3, :cond_0

    .line 19
    .line 20
    iget-object p1, v2, Lonl;->a:Landroid/view/View;

    .line 21
    .line 22
    new-instance v0, Lfqt;

    .line 23
    .line 24
    const/16 v4, 0x10

    .line 25
    .line 26
    const/4 v5, 0x0

    .line 27
    move-object v1, p0

    .line 28
    invoke-direct/range {v0 .. v5}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 32
    .line 33
    .line 34
    iget-object p0, v1, Ligo;->f:Ljava/util/List;

    .line 35
    .line 36
    invoke-interface {p0, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    iget-object p2, v1, Ligo;->d:Landroid/content/Context;

    .line 41
    .line 42
    invoke-virtual {v2, p0, p2}, Lonl;->F(ZLandroid/content/Context;)V

    .line 43
    .line 44
    .line 45
    invoke-interface {v3}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 46
    .line 47
    .line 48
    move-result-object v6

    .line 49
    invoke-static {p2, v6}, Lfhf;->bm(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)I

    .line 50
    .line 51
    .line 52
    move-result v8

    .line 53
    iget-object p0, v6, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 54
    .line 55
    iget p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 56
    .line 57
    invoke-static {p2}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const v4, 0x3ec28f5c    # 0.38f

    .line 62
    .line 63
    .line 64
    invoke-static {p2, v0, v8, v4, p0}, Lfhf;->bp(Landroid/content/Context;Lrrp;IFI)Lieb;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    invoke-virtual {v7}, Lieb;->a()Landroid/graphics/drawable/Drawable;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    iget-object v0, v2, Lonl;->t:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v0, Landroid/widget/ImageView;

    .line 75
    .line 76
    invoke-virtual {v0, p0}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 77
    .line 78
    .line 79
    iget-object p0, v2, Lonl;->u:Ljava/lang/Object;

    .line 80
    .line 81
    const/4 v0, 0x2

    .line 82
    invoke-interface {v3, v0}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    check-cast p0, Landroid/widget/TextView;

    .line 87
    .line 88
    invoke-virtual {p0, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 89
    .line 90
    .line 91
    new-instance p0, Lign;

    .line 92
    .line 93
    invoke-direct {p0, v1}, Lign;-><init>(Ligo;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p1, p0}, Landroid/view/View;->setAccessibilityDelegate(Landroid/view/View$AccessibilityDelegate;)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v3, v0}, Lpho;->n(I)Ljava/lang/CharSequence;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    invoke-virtual {p1, p0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 104
    .line 105
    .line 106
    iget-object p0, v2, Lonl;->s:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast p0, Landroid/widget/FrameLayout;

    .line 109
    .line 110
    const/4 p1, 0x0

    .line 111
    invoke-virtual {p0, p1}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 112
    .line 113
    .line 114
    iget-object p0, v1, Ligo;->h:Ljava/util/Map;

    .line 115
    .line 116
    invoke-static {v3}, Ligo;->y(Lpho;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-interface {p0, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    if-nez p0, :cond_0

    .line 125
    .line 126
    invoke-static {p2}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 131
    .line 132
    .line 133
    move-result-object p2

    .line 134
    invoke-interface {v3}, Lpho;->q()Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    const/4 v2, 0x1

    .line 139
    new-array v2, v2, [Ltuh;

    .line 140
    .line 141
    invoke-static {v8}, Ltuq;->g(I)Ltuh;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    aput-object v4, v2, p1

    .line 146
    .line 147
    invoke-virtual {p0, p2, v0, v2}, Lpiq;->i(Lskw;Ljava/lang/String;[Ltuh;)Lycb;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    move-object v5, v3

    .line 152
    new-instance v3, Liuq;

    .line 153
    .line 154
    const/4 v9, 0x1

    .line 155
    move-object v4, v1

    .line 156
    invoke-direct/range {v3 .. v9}, Liuq;-><init>(Ligo;Lpho;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lieb;II)V

    .line 157
    .line 158
    .line 159
    sget-object p1, Lnqi;->a:Lnqi;

    .line 160
    .line 161
    invoke-static {p0, v3, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 162
    .line 163
    .line 164
    :cond_0
    return-void
.end method

.method public final r(Landroid/support/v7/widget/RecyclerView;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Ligo;->close()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final bridge synthetic u(Lku;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ligo;->g:Landroid/util/SparseArray;

    .line 2
    .line 3
    check-cast p1, Lonl;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->indexOfValue(Ljava/lang/Object;)I

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-ltz p1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->removeAt(I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final z(Lieb;Lpho;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;I)V
    .locals 3

    .line 1
    iget-object v0, p0, Ligo;->h:Ljava/util/Map;

    .line 2
    .line 3
    invoke-static {p2}, Ligo;->y(Lpho;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    sget-object v2, Lqge;->b:Lqge;

    .line 14
    .line 15
    invoke-virtual {p1, p3, p2, v2, p4}, Lieb;->b(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpho;Lqge;I)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {v0, v1, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    new-instance p2, Lfir;

    .line 23
    .line 24
    const/4 p3, 0x5

    .line 25
    invoke-direct {p2, p0, v1, p1, p3}, Lfir;-><init>(Ligo;Ljava/lang/String;Lycb;I)V

    .line 26
    .line 27
    .line 28
    sget-object p0, Lnqi;->a:Lnqi;

    .line 29
    .line 30
    invoke-static {p1, p2, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    return-void
.end method
