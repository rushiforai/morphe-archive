.class public final Lgrr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/ViewGroup$OnHierarchyChangeListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/view/ViewGroup;I)V
    .locals 0

    .line 12
    iput p2, p0, Lgrr;->$cid:I

    iput-object p1, p0, Lgrr;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lgrs;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgrr;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgrr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lprf;I)V
    .locals 0

    .line 13
    iput p2, p0, Lgrr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgrr;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lpup;I)V
    .locals 0

    .line 14
    iput p2, p0, Lgrr;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lgrr;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final onChildViewAdded(Landroid/view/View;Landroid/view/View;)V
    .locals 3

    .line 1
    iget v0, p0, Lgrr;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_3

    .line 5
    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    iget-object p0, p0, Lgrr;->a:Ljava/lang/Object;

    .line 12
    .line 13
    const/4 p1, 0x3

    .line 14
    if-eq v0, p1, :cond_0

    .line 15
    .line 16
    check-cast p0, Lpup;

    .line 17
    .line 18
    invoke-virtual {p0}, Lpup;->f()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p0, Lprf;

    .line 23
    .line 24
    iget p1, p0, Lprf;->g:I

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lprf;->d(I)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const-string p0, "parent"

    .line 31
    .line 32
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    const-string p0, "child"

    .line 36
    .line 37
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    iget-object p0, p0, Lgrr;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;

    .line 44
    .line 45
    iget-object p0, p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->g:Landroid/view/ViewGroup$OnHierarchyChangeListener;

    .line 46
    .line 47
    if-eqz p0, :cond_6

    .line 48
    .line 49
    invoke-interface {p0, p1, p2}, Landroid/view/ViewGroup$OnHierarchyChangeListener;->onChildViewAdded(Landroid/view/View;Landroid/view/View;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_3
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 54
    .line 55
    if-eqz v0, :cond_6

    .line 56
    .line 57
    check-cast p1, Landroid/view/ViewGroup;

    .line 58
    .line 59
    invoke-virtual {p1, p2}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    iget-object p0, p0, Lgrr;->a:Ljava/lang/Object;

    .line 64
    .line 65
    new-instance v0, Lgrp;

    .line 66
    .line 67
    sget-object v2, Lgro;->c:Lgro;

    .line 68
    .line 69
    invoke-direct {v0, v2, p1}, Lgrp;-><init>(Lgro;I)V

    .line 70
    .line 71
    .line 72
    check-cast p0, Lgrs;

    .line 73
    .line 74
    iget-object v2, p0, Lgrs;->c:Lgrx;

    .line 75
    .line 76
    invoke-interface {v2, v0}, Lgrx;->a(Lgrp;)Lgrj;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    if-nez v0, :cond_4

    .line 81
    .line 82
    sget-object p0, Lgrs;->a:Lxhg;

    .line 83
    .line 84
    sget-object p1, Lood;->a:Lood;

    .line 85
    .line 86
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    const/16 p1, 0x32

    .line 91
    .line 92
    const-string p2, "EndAdapter.java"

    .line 93
    .line 94
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/header/EndAdapter$1"

    .line 95
    .line 96
    const-string v1, "onChildViewAdded"

    .line 97
    .line 98
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    check-cast p0, Lxhd;

    .line 103
    .line 104
    const-string p1, "Element is null"

    .line 105
    .line 106
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_4
    iget v2, p0, Lgrs;->b:I

    .line 111
    .line 112
    if-eq p1, v2, :cond_5

    .line 113
    .line 114
    const/4 v1, 0x0

    .line 115
    :cond_5
    invoke-static {p2, v0, v1}, Lgrs;->b(Landroid/view/View;Lgrj;Z)V

    .line 116
    .line 117
    .line 118
    iget-object p0, p0, Lgrs;->f:Landroid/view/View$OnClickListener;

    .line 119
    .line 120
    invoke-virtual {p2, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 121
    .line 122
    .line 123
    :cond_6
    :goto_0
    return-void
.end method

.method public final onChildViewRemoved(Landroid/view/View;Landroid/view/View;)V
    .locals 3

    .line 1
    iget v0, p0, Lgrr;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x2

    .line 7
    if-eq v0, v1, :cond_2

    .line 8
    .line 9
    if-eq v0, v2, :cond_1

    .line 10
    .line 11
    iget-object p0, p0, Lgrr;->a:Ljava/lang/Object;

    .line 12
    .line 13
    const/4 p1, 0x3

    .line 14
    if-eq v0, p1, :cond_0

    .line 15
    .line 16
    check-cast p0, Lpup;

    .line 17
    .line 18
    invoke-virtual {p0}, Lpup;->f()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p0, Lprf;

    .line 23
    .line 24
    iget p1, p0, Lprf;->g:I

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lprf;->d(I)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const-string v0, "parent"

    .line 31
    .line 32
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    const-string p1, "child"

    .line 36
    .line 37
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-static {p2}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_3

    .line 45
    .line 46
    iget-object p0, p0, Lgrr;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 49
    .line 50
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->b:Lazq;

    .line 51
    .line 52
    invoke-virtual {p0, p2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_2
    iget-object p0, p0, Lgrr;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;

    .line 59
    .line 60
    invoke-virtual {p0, v2}, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->j(I)V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Landroidx/coordinatorlayout/widget/CoordinatorLayout;->g:Landroid/view/ViewGroup$OnHierarchyChangeListener;

    .line 64
    .line 65
    if-eqz p0, :cond_3

    .line 66
    .line 67
    invoke-interface {p0, p1, p2}, Landroid/view/ViewGroup$OnHierarchyChangeListener;->onChildViewRemoved(Landroid/view/View;Landroid/view/View;)V

    .line 68
    .line 69
    .line 70
    :cond_3
    :goto_0
    return-void
.end method
