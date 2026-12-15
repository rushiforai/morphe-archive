.class public Lqxo;
.super Lqxa;
.source "PG"


# instance fields
.field public final g:Lqxn;

.field public final h:Ljava/util/LinkedHashSet;

.field public final i:Ljava/util/List;

.field public final j:Ljava/util/ArrayList;

.field public k:Z

.field private final l:[I

.field private final m:[I

.field private final n:Ljava/util/Map;

.field private o:I

.field private p:Landroid/view/View;

.field private q:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqxp;)V
    .locals 1

    .line 1
    invoke-direct {p0, p2}, Lqxa;-><init>(Lqxp;)V

    .line 2
    .line 3
    .line 4
    new-instance p2, Ljava/util/LinkedHashSet;

    .line 5
    .line 6
    invoke-direct {p2}, Ljava/util/LinkedHashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 10
    .line 11
    const/4 p2, 0x2

    .line 12
    new-array v0, p2, [I

    .line 13
    .line 14
    iput-object v0, p0, Lqxo;->l:[I

    .line 15
    .line 16
    new-array p2, p2, [I

    .line 17
    .line 18
    iput-object p2, p0, Lqxo;->m:[I

    .line 19
    .line 20
    new-instance p2, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 21
    .line 22
    invoke-direct {p2}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p2, p0, Lqxo;->i:Ljava/util/List;

    .line 26
    .line 27
    new-instance p2, Ljava/util/ArrayList;

    .line 28
    .line 29
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object p2, p0, Lqxo;->j:Ljava/util/ArrayList;

    .line 33
    .line 34
    new-instance p2, Ljava/util/HashMap;

    .line 35
    .line 36
    invoke-direct {p2}, Ljava/util/HashMap;-><init>()V

    .line 37
    .line 38
    .line 39
    iput-object p2, p0, Lqxo;->n:Ljava/util/Map;

    .line 40
    .line 41
    const/4 p2, 0x0

    .line 42
    iput p2, p0, Lqxo;->o:I

    .line 43
    .line 44
    iput p2, p0, Lqxo;->q:I

    .line 45
    .line 46
    new-instance v0, Lqxn;

    .line 47
    .line 48
    invoke-direct {v0, p0, p1}, Lqxn;-><init>(Lqxo;Landroid/content/Context;)V

    .line 49
    .line 50
    .line 51
    iput-object v0, p0, Lqxo;->g:Lqxn;

    .line 52
    .line 53
    invoke-static {v0}, Lqxo;->R(Landroid/widget/FrameLayout;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v0, p2}, Lqxn;->setLayoutDirection(I)V

    .line 57
    .line 58
    .line 59
    return-void
.end method

.method public static W(IIII)I
    .locals 2

    .line 1
    const/4 v0, -0x2

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    const/high16 p0, -0x80000000

    .line 5
    .line 6
    invoke-static {p3, p0}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-static {p0}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, -0x1

    .line 16
    if-ne p1, v1, :cond_2

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-static {p0}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    invoke-static {p0, p3}, Ljava/lang/Math;->min(II)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    invoke-static {p0, v0}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    :cond_1
    move p1, v1

    .line 33
    :cond_2
    invoke-static {p0, p2, p1}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    :goto_0
    return p0
.end method


# virtual methods
.method public final C(Lkar;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqxo;->i:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final D(Lkar;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqxo;->i:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final I()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method protected final K(Landroid/view/View;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lqxm;

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/view/View;->clearFocus()V

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lqxo;->n:Ljava/util/Map;

    .line 19
    .line 20
    invoke-interface {v1, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    iget-object p1, p0, Lqxo;->j:Ljava/util/ArrayList;

    .line 24
    .line 25
    invoke-virtual {p1}, Ljava/util/ArrayList;->clear()V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Lqxm;->removeAllViews()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lqxa;->N()V

    .line 32
    .line 33
    .line 34
    iget-object p1, p0, Lqxo;->g:Lqxn;

    .line 35
    .line 36
    new-instance v1, Lqqo;

    .line 37
    .line 38
    const/4 v2, 0x5

    .line 39
    const/4 v3, 0x0

    .line 40
    invoke-direct {v1, p0, v0, v2, v3}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, v1}, Lqxn;->post(Ljava/lang/Runnable;)Z

    .line 44
    .line 45
    .line 46
    :cond_0
    return-void
.end method

.method protected final N()V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lqxo;->Y()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lqxo;->j:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    add-int/lit8 v1, v1, -0x1

    .line 11
    .line 12
    :goto_0
    const/4 v2, 0x0

    .line 13
    const/4 v3, 0x0

    .line 14
    if-ltz v1, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    check-cast v4, Landroid/view/View;

    .line 21
    .line 22
    instance-of v5, v4, Landroid/view/ViewGroup;

    .line 23
    .line 24
    if-eqz v5, :cond_0

    .line 25
    .line 26
    move-object v5, v4

    .line 27
    check-cast v5, Landroid/view/ViewGroup;

    .line 28
    .line 29
    invoke-virtual {v5, v3}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    if-eqz v5, :cond_0

    .line 34
    .line 35
    invoke-virtual {p0, v5}, Lqxa;->A(Landroid/view/View;)Z

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    if-eqz v6, :cond_0

    .line 40
    .line 41
    invoke-virtual {p0, v5}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    if-eqz v5, :cond_0

    .line 46
    .line 47
    iget-boolean v5, v5, Lqyi;->Q:Z

    .line 48
    .line 49
    if-nez v5, :cond_2

    .line 50
    .line 51
    :cond_0
    add-int/lit8 v1, v1, -0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    move-object v4, v2

    .line 55
    :cond_2
    if-eqz v4, :cond_8

    .line 56
    .line 57
    iget-object v0, p0, Lqxa;->e:Landroid/view/View;

    .line 58
    .line 59
    iget-object v1, p0, Lqxo;->p:Landroid/view/View;

    .line 60
    .line 61
    if-eq v1, v0, :cond_4

    .line 62
    .line 63
    if-eqz v1, :cond_3

    .line 64
    .line 65
    iget v2, p0, Lqxo;->q:I

    .line 66
    .line 67
    invoke-virtual {v1, v2}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 68
    .line 69
    .line 70
    :cond_3
    iput-object v0, p0, Lqxo;->p:Landroid/view/View;

    .line 71
    .line 72
    if-eqz v0, :cond_4

    .line 73
    .line 74
    invoke-virtual {v0}, Landroid/view/View;->getImportantForAccessibility()I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    iput v1, p0, Lqxo;->q:I

    .line 79
    .line 80
    :cond_4
    const/4 v1, 0x4

    .line 81
    if-eqz v0, :cond_5

    .line 82
    .line 83
    invoke-virtual {v0, v1}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 84
    .line 85
    .line 86
    :cond_5
    iget-object p0, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 87
    .line 88
    invoke-virtual {p0}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    if-eqz v0, :cond_b

    .line 97
    .line 98
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Landroid/view/View;

    .line 103
    .line 104
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    instance-of v2, v0, Lqxm;

    .line 109
    .line 110
    if-eqz v2, :cond_7

    .line 111
    .line 112
    check-cast v0, Lqxm;

    .line 113
    .line 114
    if-ne v0, v4, :cond_6

    .line 115
    .line 116
    move v2, v3

    .line 117
    goto :goto_2

    .line 118
    :cond_6
    move v2, v1

    .line 119
    :goto_2
    invoke-virtual {v0, v2}, Lqxm;->setImportantForAccessibility(I)V

    .line 120
    .line 121
    .line 122
    :cond_7
    goto :goto_1

    .line 123
    :cond_8
    iget-object v0, p0, Lqxo;->p:Landroid/view/View;

    .line 124
    .line 125
    if-eqz v0, :cond_9

    .line 126
    .line 127
    iget v1, p0, Lqxo;->q:I

    .line 128
    .line 129
    invoke-virtual {v0, v1}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 130
    .line 131
    .line 132
    iput-object v2, p0, Lqxo;->p:Landroid/view/View;

    .line 133
    .line 134
    :cond_9
    iget-object p0, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 135
    .line 136
    invoke-virtual {p0}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    if-eqz v0, :cond_b

    .line 145
    .line 146
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    check-cast v0, Landroid/view/View;

    .line 151
    .line 152
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    instance-of v1, v0, Lqxm;

    .line 157
    .line 158
    if-eqz v1, :cond_a

    .line 159
    .line 160
    check-cast v0, Lqxm;

    .line 161
    .line 162
    invoke-virtual {v0, v3}, Lqxm;->setImportantForAccessibility(I)V

    .line 163
    .line 164
    .line 165
    :cond_a
    goto :goto_3

    .line 166
    :cond_b
    return-void
.end method

.method protected final O()Z
    .locals 5

    .line 1
    iget-object v0, p0, Lqxo;->g:Lqxn;

    .line 2
    .line 3
    iget-object v1, p0, Lqxo;->m:[I

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lqxn;->getLocationOnScreen([I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lqxo;->l:[I

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    aget v2, p0, v0

    .line 12
    .line 13
    aget v3, v1, v0

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    if-ne v2, v3, :cond_0

    .line 17
    .line 18
    aget p0, p0, v4

    .line 19
    .line 20
    aget v1, v1, v4

    .line 21
    .line 22
    if-eq p0, v1, :cond_1

    .line 23
    .line 24
    :cond_0
    move v0, v4

    .line 25
    :cond_1
    return v0
.end method

.method protected final Q(Landroid/view/View;Landroid/view/View;Lqyi;)Z
    .locals 3

    .line 1
    invoke-super {p0, p1, p2, p3}, Lqxa;->Q(Landroid/view/View;Landroid/view/View;Lqyi;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 p3, 0x0

    .line 6
    if-eqz p1, :cond_2

    .line 7
    .line 8
    iget-object p1, p0, Lqxa;->e:Landroid/view/View;

    .line 9
    .line 10
    if-eqz p1, :cond_2

    .line 11
    .line 12
    invoke-virtual {p1}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    iget-object v0, p0, Lqxo;->g:Lqxn;

    .line 19
    .line 20
    invoke-virtual {v0}, Lqxn;->getWindowToken()Landroid/os/IBinder;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-virtual {p1}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    if-eq v1, v2, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    const v1, 0x1020002

    .line 35
    .line 36
    .line 37
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    instance-of v1, p1, Landroid/widget/FrameLayout;

    .line 42
    .line 43
    if-eqz v1, :cond_2

    .line 44
    .line 45
    invoke-virtual {p0, v0, p1}, Lqxo;->V(Lqxn;Landroid/view/View;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-object p0, p0, Lqxa;->f:Landroid/view/View;

    .line 49
    .line 50
    const/4 p1, 0x1

    .line 51
    if-eq p2, p0, :cond_1

    .line 52
    .line 53
    invoke-virtual {p2}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-virtual {v0}, Lqxn;->getWindowToken()Landroid/os/IBinder;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    if-ne p0, p2, :cond_2

    .line 62
    .line 63
    :cond_1
    move p3, p1

    .line 64
    :cond_2
    return p3
.end method

.method protected final S(Landroid/view/View;[FLqyi;Z)V
    .locals 5

    .line 1
    iget-object v0, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/util/LinkedHashSet;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0, p1}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object p4, p0, Lqxo;->d:Lqxp;

    .line 14
    .line 15
    new-instance v1, Lqxm;

    .line 16
    .line 17
    invoke-interface {p4}, Lqxp;->T()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object p4

    .line 21
    invoke-direct {v1, p0, p4}, Lqxm;-><init>(Lqxo;Landroid/content/Context;)V

    .line 22
    .line 23
    .line 24
    invoke-static {p1}, Lqxo;->L(Landroid/view/View;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, p1}, Lqxm;->addView(Landroid/view/View;)V

    .line 28
    .line 29
    .line 30
    iget-object p4, p0, Lqxo;->g:Lqxn;

    .line 31
    .line 32
    invoke-virtual {p4, v1}, Lqxn;->addView(Landroid/view/View;)V

    .line 33
    .line 34
    .line 35
    iget-object p4, p0, Lqxo;->n:Ljava/util/Map;

    .line 36
    .line 37
    iget v2, p0, Lqxo;->o:I

    .line 38
    .line 39
    add-int/lit8 v3, v2, 0x1

    .line 40
    .line 41
    iput v3, p0, Lqxo;->o:I

    .line 42
    .line 43
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    invoke-interface {p4, p1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move p4, v0

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    invoke-virtual {p1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    check-cast v1, Lqxm;

    .line 57
    .line 58
    if-eqz p4, :cond_1

    .line 59
    .line 60
    iget-object v2, p0, Lqxo;->n:Ljava/util/Map;

    .line 61
    .line 62
    iget v3, p0, Lqxo;->o:I

    .line 63
    .line 64
    add-int/lit8 v4, v3, 0x1

    .line 65
    .line 66
    iput v4, p0, Lqxo;->o:I

    .line 67
    .line 68
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    invoke-interface {v2, p1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    :cond_1
    :goto_0
    if-eqz p4, :cond_2

    .line 76
    .line 77
    iget-object p4, p0, Lqxo;->j:Ljava/util/ArrayList;

    .line 78
    .line 79
    invoke-virtual {p4}, Ljava/util/ArrayList;->clear()V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p0}, Lqxo;->Y()V

    .line 83
    .line 84
    .line 85
    iget-object p4, p0, Lqxo;->g:Lqxn;

    .line 86
    .line 87
    invoke-virtual {p4}, Lqxn;->invalidate()V

    .line 88
    .line 89
    .line 90
    invoke-virtual {p4}, Lqxn;->requestLayout()V

    .line 91
    .line 92
    .line 93
    :cond_2
    iget-object p4, p3, Lqyi;->C:Lqyf;

    .line 94
    .line 95
    sget-object v2, Lqyf;->a:Lqyf;

    .line 96
    .line 97
    const/4 v3, 0x0

    .line 98
    if-eq p4, v2, :cond_3

    .line 99
    .line 100
    move p4, v0

    .line 101
    goto :goto_1

    .line 102
    :cond_3
    move p4, v3

    .line 103
    :goto_1
    iput-boolean p4, v1, Lqxm;->a:Z

    .line 104
    .line 105
    iget-object p3, p3, Lqyi;->D:Lqyf;

    .line 106
    .line 107
    if-eq p3, v2, :cond_4

    .line 108
    .line 109
    move p3, v0

    .line 110
    goto :goto_2

    .line 111
    :cond_4
    move p3, v3

    .line 112
    :goto_2
    iput-boolean p3, v1, Lqxm;->b:Z

    .line 113
    .line 114
    instance-of p3, p1, Landroid/view/ViewGroup;

    .line 115
    .line 116
    if-eqz p3, :cond_5

    .line 117
    .line 118
    move-object p3, p1

    .line 119
    check-cast p3, Landroid/view/ViewGroup;

    .line 120
    .line 121
    invoke-virtual {p3}, Landroid/view/ViewGroup;->getClipChildren()Z

    .line 122
    .line 123
    .line 124
    move-result p4

    .line 125
    invoke-virtual {v1, p4}, Lqxm;->setClipChildren(Z)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p3}, Landroid/view/ViewGroup;->getClipToPadding()Z

    .line 129
    .line 130
    .line 131
    move-result p3

    .line 132
    invoke-virtual {v1, p3}, Lqxm;->setClipToPadding(Z)V

    .line 133
    .line 134
    .line 135
    :cond_5
    invoke-virtual {p1}, Landroid/view/View;->isEnabled()Z

    .line 136
    .line 137
    .line 138
    move-result p1

    .line 139
    invoke-virtual {v1, p1}, Lqxm;->setEnabled(Z)V

    .line 140
    .line 141
    .line 142
    iget-object p1, p0, Lqxo;->g:Lqxn;

    .line 143
    .line 144
    iget-object p3, p0, Lqxo;->l:[I

    .line 145
    .line 146
    invoke-virtual {p1, p3}, Lqxn;->getLocationOnScreen([I)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {p1, v3}, Lqxn;->setClipChildren(Z)V

    .line 150
    .line 151
    .line 152
    aget p1, p2, v3

    .line 153
    .line 154
    aget p4, p3, v3

    .line 155
    .line 156
    int-to-float p4, p4

    .line 157
    sub-float/2addr p1, p4

    .line 158
    invoke-virtual {v1, p1}, Lqxm;->setX(F)V

    .line 159
    .line 160
    .line 161
    aget p1, p2, v0

    .line 162
    .line 163
    aget p2, p3, v0

    .line 164
    .line 165
    int-to-float p2, p2

    .line 166
    sub-float/2addr p1, p2

    .line 167
    invoke-virtual {v1, p1}, Lqxm;->setY(F)V

    .line 168
    .line 169
    .line 170
    invoke-virtual {p0}, Lqxa;->N()V

    .line 171
    .line 172
    .line 173
    return-void
.end method

.method protected V(Lqxn;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lqxo;->L(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    check-cast p2, Landroid/widget/FrameLayout;

    .line 5
    .line 6
    const/4 p0, -0x1

    .line 7
    invoke-virtual {p2, p1, p0, p0}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;II)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final X(Landroid/graphics/Region;)V
    .locals 7

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Region;->setEmpty()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lqxo;->g:Lqxn;

    .line 5
    .line 6
    invoke-virtual {v0}, Lqxn;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {v1}, Lskm;->g(Landroid/content/Context;)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    sget-object v1, Lqxq;->b:Lomh;

    .line 18
    .line 19
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Ljava/lang/Boolean;

    .line 24
    .line 25
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    :cond_0
    new-instance v1, Landroid/graphics/Rect;

    .line 33
    .line 34
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 35
    .line 36
    .line 37
    iget-object v3, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 38
    .line 39
    invoke-virtual {v3}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    if-eqz v4, :cond_5

    .line 48
    .line 49
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    check-cast v4, Landroid/view/View;

    .line 54
    .line 55
    invoke-virtual {v4}, Landroid/view/View;->isEnabled()Z

    .line 56
    .line 57
    .line 58
    move-result v5

    .line 59
    if-eqz v5, :cond_4

    .line 60
    .line 61
    invoke-virtual {v4}, Landroid/view/View;->getVisibility()I

    .line 62
    .line 63
    .line 64
    move-result v5

    .line 65
    if-nez v5, :cond_4

    .line 66
    .line 67
    invoke-virtual {p0, v4}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    if-eqz v5, :cond_4

    .line 72
    .line 73
    if-eqz v2, :cond_2

    .line 74
    .line 75
    iget-object v6, v5, Lqyi;->y:Lqxh;

    .line 76
    .line 77
    if-nez v6, :cond_1

    .line 78
    .line 79
    iget-boolean v6, v5, Lqyi;->K:Z

    .line 80
    .line 81
    if-eqz v6, :cond_2

    .line 82
    .line 83
    :cond_1
    invoke-virtual {v0, v1}, Lqxn;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 84
    .line 85
    .line 86
    invoke-virtual {p1, v1}, Landroid/graphics/Region;->union(Landroid/graphics/Rect;)Z

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :cond_2
    iget-object v5, v5, Lqyi;->v:Landroid/view/View;

    .line 91
    .line 92
    if-eqz v5, :cond_3

    .line 93
    .line 94
    move-object v4, v5

    .line 95
    :cond_3
    invoke-virtual {v4, v1}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 96
    .line 97
    .line 98
    move-result v4

    .line 99
    if-eqz v4, :cond_4

    .line 100
    .line 101
    invoke-virtual {p1, v1}, Landroid/graphics/Region;->union(Landroid/graphics/Rect;)Z

    .line 102
    .line 103
    .line 104
    :cond_4
    goto :goto_0

    .line 105
    :cond_5
    :goto_1
    return-void
.end method

.method public final Y()V
    .locals 6

    .line 1
    iget-object v0, p0, Lqxo;->g:Lqxn;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqxn;->getChildCount()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iget-object v2, p0, Lqxo;->j:Ljava/util/ArrayList;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 12
    .line 13
    .line 14
    goto :goto_1

    .line 15
    :cond_0
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-eq v3, v1, :cond_2

    .line 20
    .line 21
    new-instance v3, Ljava/util/ArrayList;

    .line 22
    .line 23
    invoke-direct {v3, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 24
    .line 25
    .line 26
    const/4 v4, 0x0

    .line 27
    :goto_0
    if-ge v4, v1, :cond_1

    .line 28
    .line 29
    invoke-virtual {v0, v4}, Lqxn;->getChildAt(I)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    add-int/lit8 v4, v4, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    new-instance v0, Ljava/util/HashMap;

    .line 40
    .line 41
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 42
    .line 43
    .line 44
    new-instance v1, Lqxl;

    .line 45
    .line 46
    invoke-direct {v1, p0, v0}, Lqxl;-><init>(Lqxo;Ljava/util/Map;)V

    .line 47
    .line 48
    .line 49
    invoke-static {v3, v1}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 56
    .line 57
    .line 58
    :cond_2
    :goto_1
    return-void
.end method

.method public final Z(Landroid/view/View;Ljava/util/Map;)[J
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    sget-object v3, Lnih;->d:[J

    .line 8
    .line 9
    invoke-static {v2, v1, v3}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    check-cast v4, [J

    .line 14
    .line 15
    if-eq v4, v3, :cond_0

    .line 16
    .line 17
    return-object v4

    .line 18
    :cond_0
    instance-of v3, v1, Landroid/view/ViewGroup;

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    const/4 v5, 0x0

    .line 22
    if-eqz v3, :cond_1

    .line 23
    .line 24
    move-object v3, v1

    .line 25
    check-cast v3, Landroid/view/ViewGroup;

    .line 26
    .line 27
    invoke-virtual {v3, v5}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    move-object v3, v4

    .line 33
    :goto_0
    const-wide/16 v6, 0x0

    .line 34
    .line 35
    const/4 v8, 0x1

    .line 36
    if-nez v3, :cond_2

    .line 37
    .line 38
    new-array v0, v8, [J

    .line 39
    .line 40
    aput-wide v6, v0, v5

    .line 41
    .line 42
    invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    return-object v0

    .line 46
    :cond_2
    invoke-virtual {v0, v3}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 47
    .line 48
    .line 49
    move-result-object v9

    .line 50
    if-nez v9, :cond_3

    .line 51
    .line 52
    new-array v0, v8, [J

    .line 53
    .line 54
    aput-wide v6, v0, v5

    .line 55
    .line 56
    invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    return-object v0

    .line 60
    :cond_3
    new-array v10, v8, [J

    .line 61
    .line 62
    aput-wide v6, v10, v5

    .line 63
    .line 64
    invoke-interface {v2, v1, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    iget-object v6, v0, Lqxo;->n:Ljava/util/Map;

    .line 68
    .line 69
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 70
    .line 71
    .line 72
    move-result-object v7

    .line 73
    invoke-static {v6, v3, v7}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    check-cast v3, Ljava/lang/Integer;

    .line 78
    .line 79
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    int-to-long v6, v3

    .line 84
    iget-object v3, v9, Lqyi;->H:Lqyd;

    .line 85
    .line 86
    sget-object v10, Lqyd;->b:Lqyd;

    .line 87
    .line 88
    const-wide v11, 0xffffffffL

    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    if-eq v3, v10, :cond_4

    .line 94
    .line 95
    sget-object v10, Lqyd;->c:Lqyd;

    .line 96
    .line 97
    if-eq v3, v10, :cond_4

    .line 98
    .line 99
    sget-object v10, Lqyd;->e:Lqyd;

    .line 100
    .line 101
    if-ne v3, v10, :cond_5

    .line 102
    .line 103
    :cond_4
    sub-long v6, v11, v6

    .line 104
    .line 105
    :cond_5
    sget-object v10, Lqyd;->c:Lqyd;

    .line 106
    .line 107
    const/16 v13, 0x20

    .line 108
    .line 109
    const-wide/32 v14, 0x8000000

    .line 110
    .line 111
    .line 112
    if-ne v3, v10, :cond_8

    .line 113
    .line 114
    iget-object v10, v9, Lqyi;->c:Landroid/view/View;

    .line 115
    .line 116
    :goto_1
    if-eqz v10, :cond_8

    .line 117
    .line 118
    invoke-virtual {v0, v10}, Lqxa;->y(Landroid/view/View;)Z

    .line 119
    .line 120
    .line 121
    move-result v16

    .line 122
    if-nez v16, :cond_7

    .line 123
    .line 124
    invoke-virtual {v10}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 125
    .line 126
    .line 127
    move-result-object v10

    .line 128
    move/from16 v16, v5

    .line 129
    .line 130
    instance-of v5, v10, Landroid/view/View;

    .line 131
    .line 132
    if-eqz v5, :cond_6

    .line 133
    .line 134
    check-cast v10, Landroid/view/View;

    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_6
    move-object v10, v4

    .line 138
    :goto_2
    move/from16 v5, v16

    .line 139
    .line 140
    goto :goto_1

    .line 141
    :cond_7
    move/from16 v16, v5

    .line 142
    .line 143
    invoke-virtual {v10}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 144
    .line 145
    .line 146
    move-result-object v5

    .line 147
    instance-of v10, v5, Lqxm;

    .line 148
    .line 149
    if-eqz v10, :cond_9

    .line 150
    .line 151
    check-cast v5, Lqxm;

    .line 152
    .line 153
    invoke-virtual {v5}, Lqxm;->getParent()Landroid/view/ViewParent;

    .line 154
    .line 155
    .line 156
    move-result-object v10

    .line 157
    move-wide/from16 v17, v11

    .line 158
    .line 159
    iget-object v11, v0, Lqxo;->g:Lqxn;

    .line 160
    .line 161
    if-ne v10, v11, :cond_a

    .line 162
    .line 163
    and-long v6, v6, v17

    .line 164
    .line 165
    invoke-virtual {v0, v5, v2}, Lqxo;->Z(Landroid/view/View;Ljava/util/Map;)[J

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    array-length v3, v0

    .line 170
    add-int/lit8 v4, v3, 0x1

    .line 171
    .line 172
    invoke-static {v0, v4}, Ljava/util/Arrays;->copyOf([JI)[J

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    iget v4, v9, Lqyi;->d:I

    .line 177
    .line 178
    int-to-long v4, v4

    .line 179
    add-long/2addr v4, v14

    .line 180
    shl-long/2addr v4, v13

    .line 181
    or-long/2addr v4, v6

    .line 182
    aput-wide v4, v0, v3

    .line 183
    .line 184
    invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    return-object v0

    .line 188
    :cond_8
    move/from16 v16, v5

    .line 189
    .line 190
    :cond_9
    move-wide/from16 v17, v11

    .line 191
    .line 192
    :cond_a
    invoke-virtual {v3}, Lqyd;->ordinal()I

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    const/4 v3, 0x3

    .line 197
    if-eqz v0, :cond_e

    .line 198
    .line 199
    if-eq v0, v8, :cond_d

    .line 200
    .line 201
    const/4 v5, 0x2

    .line 202
    if-eq v0, v5, :cond_c

    .line 203
    .line 204
    const/4 v5, 0x4

    .line 205
    if-eq v0, v3, :cond_c

    .line 206
    .line 207
    if-ne v0, v5, :cond_b

    .line 208
    .line 209
    move/from16 v3, v16

    .line 210
    .line 211
    goto :goto_3

    .line 212
    :cond_b
    new-instance v0, Ljava/lang/RuntimeException;

    .line 213
    .line 214
    invoke-direct {v0, v4, v4}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 215
    .line 216
    .line 217
    throw v0

    .line 218
    :cond_c
    move v3, v5

    .line 219
    goto :goto_3

    .line 220
    :cond_d
    move v3, v8

    .line 221
    :cond_e
    :goto_3
    and-long v6, v6, v17

    .line 222
    .line 223
    iget v0, v9, Lqyi;->d:I

    .line 224
    .line 225
    int-to-long v4, v0

    .line 226
    add-long/2addr v4, v14

    .line 227
    int-to-long v9, v3

    .line 228
    const/16 v0, 0x3c

    .line 229
    .line 230
    shl-long/2addr v9, v0

    .line 231
    shl-long/2addr v4, v13

    .line 232
    or-long/2addr v9, v4

    .line 233
    or-long/2addr v9, v6

    .line 234
    new-array v0, v8, [J

    .line 235
    .line 236
    aput-wide v9, v0, v16

    .line 237
    .line 238
    invoke-interface {v2, v1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    return-object v0
.end method

.method public final a()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lqxo;->g:Lqxn;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g()V
    .locals 3

    .line 1
    iget-object v0, p0, Lqxo;->g:Lqxn;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqxn;->removeAllViews()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lqxo;->j:Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lqxo;->n:Ljava/util/Map;

    .line 12
    .line 13
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 14
    .line 15
    .line 16
    invoke-static {v0}, Lqxo;->L(Landroid/view/View;)V

    .line 17
    .line 18
    .line 19
    invoke-super {p0}, Lqxa;->g()V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    check-cast v2, Landroid/view/View;

    .line 39
    .line 40
    invoke-static {v2}, Lqxo;->L(Landroid/view/View;)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    invoke-virtual {v0}, Ljava/util/LinkedHashSet;->clear()V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Lqxa;->N()V

    .line 48
    .line 49
    .line 50
    return-void
.end method

.method public final bridge synthetic onAnimationCancel(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic onAnimationRepeat(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final bridge synthetic onAnimationStart(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final y(Landroid/view/View;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqxo;->h:Ljava/util/LinkedHashSet;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/LinkedHashSet;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
