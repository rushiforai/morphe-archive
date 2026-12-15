.class public final Lhoi;
.super Ljx;
.source "PG"

# interfaces
.implements Ltod;


# static fields
.field private static final i:Lxhg;


# instance fields
.field public final a:Ltol;

.field public d:I

.field public e:I

.field public f:Z

.field public g:Z

.field public h:Lacjv;

.field private final j:Landroid/content/Context;

.field private final k:Ljava/util/List;

.field private final l:Lpnq;

.field private final m:Landroid/view/LayoutInflater;

.field private final n:Ljava/lang/Runnable;

.field private o:I

.field private p:Lhoh;

.field private q:Lwyx;

.field private r:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesHolderViewAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhoi;->i:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;ILtol;Ljava/lang/Runnable;)V
    .locals 3

    .line 1
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljx;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v1, Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Lhoi;->k:Ljava/util/List;

    .line 14
    .line 15
    const/4 v1, -0x1

    .line 16
    iput v1, p0, Lhoi;->o:I

    .line 17
    .line 18
    iput v1, p0, Lhoi;->e:I

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    iput-boolean v2, p0, Lhoi;->f:Z

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    iput-object v2, p0, Lhoi;->p:Lhoh;

    .line 25
    .line 26
    sget-object v2, Lxed;->a:Lwyx;

    .line 27
    .line 28
    iput-object v2, p0, Lhoi;->q:Lwyx;

    .line 29
    .line 30
    iput v1, p0, Lhoi;->r:I

    .line 31
    .line 32
    iput-object p1, p0, Lhoi;->j:Landroid/content/Context;

    .line 33
    .line 34
    iput-object p2, p0, Lhoi;->l:Lpnq;

    .line 35
    .line 36
    iput p3, p0, Lhoi;->d:I

    .line 37
    .line 38
    iput-object p4, p0, Lhoi;->a:Ltol;

    .line 39
    .line 40
    iput-object p5, p0, Lhoi;->n:Ljava/lang/Runnable;

    .line 41
    .line 42
    iput-object v0, p0, Lhoi;->m:Landroid/view/LayoutInflater;

    .line 43
    .line 44
    return-void
.end method

.method private final A()I
    .locals 4

    .line 1
    iget v0, p0, Lhoi;->r:I

    .line 2
    .line 3
    if-gtz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lhoi;->m:Landroid/view/LayoutInflater;

    .line 6
    .line 7
    const v1, 0x7f0e018a

    .line 8
    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-virtual {v0, v1, v2, v3}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Landroid/widget/FrameLayout;

    .line 17
    .line 18
    const/high16 v1, 0x40000000    # 2.0f

    .line 19
    .line 20
    invoke-virtual {v0, v3, v1}, Landroid/widget/FrameLayout;->measure(II)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0}, Landroid/widget/FrameLayout;->getMeasuredWidth()I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    iput v0, p0, Lhoi;->r:I

    .line 28
    .line 29
    :cond_0
    return v0
.end method

.method private final B(I)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, -0x1

    .line 3
    if-ne p1, v1, :cond_0

    .line 4
    .line 5
    sget-object p0, Lhoi;->i:Lxhg;

    .line 6
    .line 7
    sget-object p1, Lood;->a:Lood;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/16 p1, 0x14f

    .line 14
    .line 15
    const-string v2, "FloatingMonolithicCandidatesHolderViewAdapter.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesHolderViewAdapter"

    .line 18
    .line 19
    const-string v4, "selectCandidateByIndex"

    .line 20
    .line 21
    invoke-interface {p0, v3, v4, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "Cannot select candidate index [%d]"

    .line 28
    .line 29
    invoke-interface {p0, p1, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget v1, p0, Lhoi;->o:I

    .line 34
    .line 35
    iput p1, p0, Lhoi;->e:I

    .line 36
    .line 37
    iget v2, p0, Lhoi;->d:I

    .line 38
    .line 39
    div-int/2addr p1, v2

    .line 40
    iput p1, p0, Lhoi;->o:I

    .line 41
    .line 42
    if-eq p1, v1, :cond_1

    .line 43
    .line 44
    invoke-virtual {p0, v0, v2}, Ljx;->gT(II)V

    .line 45
    .line 46
    .line 47
    :cond_1
    const/4 v0, 0x1

    .line 48
    :goto_0
    return v0
.end method

.method private final z(I)I
    .locals 4

    .line 1
    if-gez p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Lhoi;->i:Lxhg;

    .line 4
    .line 5
    sget-object v0, Lood;->a:Lood;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const/16 v0, 0x162

    .line 12
    .line 13
    const-string v1, "FloatingMonolithicCandidatesHolderViewAdapter.java"

    .line 14
    .line 15
    const-string v2, "com/google/android/apps/inputmethod/libs/japanese/keyboard/widget/FloatingMonolithicCandidatesHolderViewAdapter"

    .line 16
    .line 17
    const-string v3, "getFirstCandidateIndexOnPageIndex"

    .line 18
    .line 19
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string v0, "Cannot get the first candidate index on page index [%d] < 0"

    .line 26
    .line 27
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 28
    .line 29
    .line 30
    const/4 p0, -0x1

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget p0, p0, Lhoi;->d:I

    .line 33
    .line 34
    mul-int/2addr p0, p1

    .line 35
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhoi;->k:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget p0, p0, Lhoi;->e:I

    .line 2
    .line 3
    return p0
.end method

.method public final bridge synthetic d(Landroid/view/ViewGroup;I)Lku;
    .locals 2

    .line 1
    new-instance p1, Landroid/widget/FrameLayout;

    .line 2
    .line 3
    iget-object p2, p0, Lhoi;->j:Landroid/content/Context;

    .line 4
    .line 5
    invoke-direct {p1, p2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    new-instance p2, Landroid/view/ViewGroup$LayoutParams;

    .line 9
    .line 10
    const/4 v0, -0x1

    .line 11
    const/4 v1, -0x2

    .line 12
    invoke-direct {p2, v0, v1}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1, p2}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lhoi;->l:Lpnq;

    .line 19
    .line 20
    new-instance p2, Lonl;

    .line 21
    .line 22
    invoke-direct {p2, p1, p0}, Lonl;-><init>(Landroid/widget/FrameLayout;Lpnq;)V

    .line 23
    .line 24
    .line 25
    return-object p2
.end method

.method public final synthetic e(I)Lozm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final f(Lqey;)Lozm;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final g()Lozm;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lhoi;->gJ()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lhoi;->o:I

    .line 8
    .line 9
    invoke-direct {p0, v0}, Lhoi;->z(I)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-direct {p0, v0}, Lhoi;->B(I)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    iget-object p0, p0, Lhoi;->k:Ljava/util/List;

    .line 20
    .line 21
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lozm;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 p0, 0x0

    .line 29
    :goto_0
    return-object p0
.end method

.method public final gJ()I
    .locals 4

    .line 1
    iget-object v0, p0, Lhoi;->k:Ljava/util/List;

    .line 2
    .line 3
    iget v1, p0, Lhoi;->o:I

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    iget v3, p0, Lhoi;->d:I

    .line 10
    .line 11
    div-int/2addr v2, v3

    .line 12
    if-ne v1, v2, :cond_0

    .line 13
    .line 14
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    iget p0, p0, Lhoi;->d:I

    .line 19
    .line 20
    rem-int/2addr v0, p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    iget p0, p0, Lhoi;->d:I

    .line 27
    .line 28
    invoke-static {v0, p0}, Ljava/lang/Math;->min(II)I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    :goto_0
    return v0
.end method

.method public final gK()Lozm;
    .locals 2

    .line 1
    iget v0, p0, Lhoi;->e:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Lhoi;->k:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lozm;

    .line 15
    .line 16
    :goto_0
    return-object p0
.end method

.method public final gL([I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhoi;->a:Ltol;

    .line 2
    .line 3
    iput-object p1, p0, Ltol;->j:[I

    .line 4
    .line 5
    return-void
.end method

.method public final gM(F)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h()Lozm;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhoi;->gJ()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v0, p0, Lhoi;->o:I

    .line 8
    .line 9
    invoke-direct {p0, v0}, Lhoi;->z(I)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, -0x1

    .line 14
    if-eq v0, v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Lhoi;->gJ()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    add-int/2addr v0, v2

    .line 21
    add-int/2addr v0, v1

    .line 22
    invoke-direct {p0, v0}, Lhoi;->B(I)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    iget-object p0, p0, Lhoi;->k:Ljava/util/List;

    .line 29
    .line 30
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lozm;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const/4 p0, 0x0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final i()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final j(Ljava/util/List;)Ljava/util/List;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final k(Ljava/util/List;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lhoi;->k:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 12
    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    invoke-virtual {p0}, Lhoi;->gJ()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    invoke-virtual {p0, p1, v0}, Ljx;->gT(II)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final l()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhoi;->k:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 4
    .line 5
    .line 6
    const/4 v0, -0x1

    .line 7
    iput v0, p0, Lhoi;->e:I

    .line 8
    .line 9
    iput v0, p0, Lhoi;->o:I

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lhoi;->f:Z

    .line 13
    .line 14
    invoke-virtual {p0}, Lhoi;->gJ()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    invoke-virtual {p0, v0, v1}, Ljx;->gW(II)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final m(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lhoi;->f:Z

    .line 2
    .line 3
    iget-object p0, p0, Lhoi;->h:Lacjv;

    .line 4
    .line 5
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lhnu;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    invoke-virtual {p0, p1}, Lhnu;->l(I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final bridge synthetic p(Lku;I)V
    .locals 0

    .line 1
    check-cast p1, Lonl;

    .line 2
    .line 3
    return-void
.end method

.method public final bridge synthetic q(Lku;ILjava/util/List;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    check-cast v2, Lonl;

    .line 8
    .line 9
    iget v3, v0, Lhoi;->e:I

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    const/4 v5, -0x1

    .line 13
    if-ne v3, v5, :cond_0

    .line 14
    .line 15
    iput v4, v0, Lhoi;->o:I

    .line 16
    .line 17
    :cond_0
    iget-object v3, v0, Lhoi;->k:Ljava/util/List;

    .line 18
    .line 19
    iget v6, v0, Lhoi;->o:I

    .line 20
    .line 21
    iget v7, v0, Lhoi;->d:I

    .line 22
    .line 23
    mul-int v8, v6, v7

    .line 24
    .line 25
    const/4 v9, 0x1

    .line 26
    add-int/2addr v6, v9

    .line 27
    mul-int/2addr v6, v7

    .line 28
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 29
    .line 30
    .line 31
    move-result v7

    .line 32
    invoke-static {v6, v7}, Ljava/lang/Math;->min(II)I

    .line 33
    .line 34
    .line 35
    move-result v6

    .line 36
    invoke-interface {v3, v8, v6}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    invoke-static {v6}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 41
    .line 42
    .line 43
    move-result-object v6

    .line 44
    iget-object v7, v0, Lhoi;->p:Lhoh;

    .line 45
    .line 46
    const v10, 0x7f0b05e9

    .line 47
    .line 48
    .line 49
    if-eqz v7, :cond_1

    .line 50
    .line 51
    iget-object v7, v0, Lhoi;->q:Lwyx;

    .line 52
    .line 53
    invoke-static {v7, v6}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v7

    .line 57
    if-eqz v7, :cond_1

    .line 58
    .line 59
    iget-object v6, v0, Lhoi;->p:Lhoh;

    .line 60
    .line 61
    goto/16 :goto_1

    .line 62
    .line 63
    :cond_1
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 64
    .line 65
    .line 66
    move-result v7

    .line 67
    move v11, v4

    .line 68
    move v13, v11

    .line 69
    move v14, v13

    .line 70
    move v15, v14

    .line 71
    :goto_0
    const/high16 v12, 0x40000000    # 2.0f

    .line 72
    .line 73
    if-ge v11, v7, :cond_4

    .line 74
    .line 75
    invoke-interface {v6, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v16

    .line 79
    move-object/from16 v9, v16

    .line 80
    .line 81
    check-cast v9, Lozm;

    .line 82
    .line 83
    invoke-static {v9}, Lonl;->K(Lozm;)Z

    .line 84
    .line 85
    .line 86
    move-result v16

    .line 87
    or-int v13, v13, v16

    .line 88
    .line 89
    iget-object v5, v0, Lhoi;->a:Ltol;

    .line 90
    .line 91
    invoke-virtual {v5, v4, v9}, Ltol;->k(ILozm;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 92
    .line 93
    .line 94
    move-result-object v9

    .line 95
    invoke-virtual {v9, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 96
    .line 97
    .line 98
    move-result-object v8

    .line 99
    if-eqz v8, :cond_2

    .line 100
    .line 101
    invoke-virtual {v8, v4, v12}, Landroid/view/View;->measure(II)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v8}, Landroid/view/View;->getMeasuredWidth()I

    .line 105
    .line 106
    .line 107
    move-result v8

    .line 108
    invoke-static {v14, v8}, Ljava/lang/Math;->max(II)I

    .line 109
    .line 110
    .line 111
    move-result v14

    .line 112
    :cond_2
    const v8, 0x7f0b05eb

    .line 113
    .line 114
    .line 115
    invoke-virtual {v9, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 116
    .line 117
    .line 118
    move-result-object v16

    .line 119
    move-object/from16 v8, v16

    .line 120
    .line 121
    check-cast v8, Landroid/widget/TextView;

    .line 122
    .line 123
    if-eqz v8, :cond_3

    .line 124
    .line 125
    invoke-virtual {v8}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 126
    .line 127
    .line 128
    move-result-object v16

    .line 129
    invoke-static/range {v16 .. v16}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 130
    .line 131
    .line 132
    move-result v16

    .line 133
    if-nez v16, :cond_3

    .line 134
    .line 135
    invoke-virtual {v8, v4, v12}, Landroid/widget/TextView;->measure(II)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v8}, Landroid/widget/TextView;->getMeasuredWidth()I

    .line 139
    .line 140
    .line 141
    move-result v8

    .line 142
    invoke-static {v15, v8}, Ljava/lang/Math;->max(II)I

    .line 143
    .line 144
    .line 145
    move-result v15

    .line 146
    :cond_3
    invoke-virtual {v5, v9}, Ltol;->i(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 147
    .line 148
    .line 149
    add-int/lit8 v11, v11, 0x1

    .line 150
    .line 151
    goto :goto_0

    .line 152
    :cond_4
    new-instance v5, Lhoh;

    .line 153
    .line 154
    new-instance v7, Lozj;

    .line 155
    .line 156
    invoke-direct {v7}, Lozj;-><init>()V

    .line 157
    .line 158
    .line 159
    const-string v8, "a"

    .line 160
    .line 161
    iput-object v8, v7, Lozj;->a:Ljava/lang/CharSequence;

    .line 162
    .line 163
    iput-object v8, v7, Lozj;->d:Ljava/lang/CharSequence;

    .line 164
    .line 165
    invoke-virtual {v7}, Lozj;->a()Lozm;

    .line 166
    .line 167
    .line 168
    move-result-object v7

    .line 169
    iget-object v8, v0, Lhoi;->a:Ltol;

    .line 170
    .line 171
    invoke-virtual {v8, v4, v7}, Ltol;->k(ILozm;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 172
    .line 173
    .line 174
    move-result-object v7

    .line 175
    new-instance v9, Landroid/widget/FrameLayout$LayoutParams;

    .line 176
    .line 177
    const/4 v11, -0x1

    .line 178
    invoke-direct {v9, v11, v11}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v7, v9}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v7, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 185
    .line 186
    .line 187
    move-result-object v9

    .line 188
    invoke-static {v9, v14}, Lonl;->I(Landroid/view/View;I)V

    .line 189
    .line 190
    .line 191
    const v9, 0x7f0b05eb

    .line 192
    .line 193
    .line 194
    invoke-virtual {v7, v9}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 195
    .line 196
    .line 197
    move-result-object v11

    .line 198
    invoke-static {v11, v15}, Lonl;->I(Landroid/view/View;I)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v7, v4, v12}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->measure(II)V

    .line 202
    .line 203
    .line 204
    invoke-direct {v0}, Lhoi;->A()I

    .line 205
    .line 206
    .line 207
    move-result v9

    .line 208
    iget-object v11, v0, Lhoi;->j:Landroid/content/Context;

    .line 209
    .line 210
    invoke-virtual {v11}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 211
    .line 212
    .line 213
    move-result-object v11

    .line 214
    const v12, 0x7f07037d

    .line 215
    .line 216
    .line 217
    invoke-virtual {v11, v12}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 218
    .line 219
    .line 220
    move-result v11

    .line 221
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getMeasuredWidth()I

    .line 222
    .line 223
    .line 224
    move-result v12

    .line 225
    invoke-virtual {v8, v7}, Ltol;->i(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 226
    .line 227
    .line 228
    add-int/2addr v12, v9

    .line 229
    invoke-static {v11, v12}, Ljava/lang/Math;->max(II)I

    .line 230
    .line 231
    .line 232
    move-result v16

    .line 233
    invoke-direct {v0}, Lhoi;->A()I

    .line 234
    .line 235
    .line 236
    move-result v17

    .line 237
    move-object v12, v5

    .line 238
    invoke-direct/range {v12 .. v17}, Lhoh;-><init>(ZIIII)V

    .line 239
    .line 240
    .line 241
    iput-object v12, v0, Lhoi;->p:Lhoh;

    .line 242
    .line 243
    iput-object v6, v0, Lhoi;->q:Lwyx;

    .line 244
    .line 245
    move-object v6, v12

    .line 246
    :goto_1
    iget v5, v0, Lhoi;->o:I

    .line 247
    .line 248
    iget v7, v0, Lhoi;->d:I

    .line 249
    .line 250
    mul-int/2addr v5, v7

    .line 251
    add-int/2addr v5, v1

    .line 252
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v3

    .line 256
    check-cast v3, Lozm;

    .line 257
    .line 258
    iget-object v7, v0, Lhoi;->a:Ltol;

    .line 259
    .line 260
    iget-boolean v8, v0, Lhoi;->f:Z

    .line 261
    .line 262
    iget v9, v0, Lhoi;->e:I

    .line 263
    .line 264
    if-ne v9, v5, :cond_5

    .line 265
    .line 266
    const/4 v5, 0x1

    .line 267
    goto :goto_2

    .line 268
    :cond_5
    move v5, v4

    .line 269
    :goto_2
    invoke-interface/range {p3 .. p3}, Ljava/util/List;->isEmpty()Z

    .line 270
    .line 271
    .line 272
    move-result v9

    .line 273
    if-nez v9, :cond_6

    .line 274
    .line 275
    invoke-static/range {p3 .. p3}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v9

    .line 279
    sget-object v11, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 280
    .line 281
    invoke-static {v9, v11}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 282
    .line 283
    .line 284
    move-result v9

    .line 285
    if-nez v9, :cond_7

    .line 286
    .line 287
    :cond_6
    iget-boolean v9, v0, Lhoi;->g:Z

    .line 288
    .line 289
    if-eqz v9, :cond_8

    .line 290
    .line 291
    :cond_7
    const/4 v9, 0x1

    .line 292
    goto :goto_3

    .line 293
    :cond_8
    move v9, v4

    .line 294
    :goto_3
    iget-object v0, v0, Lhoi;->n:Ljava/lang/Runnable;

    .line 295
    .line 296
    invoke-virtual {v2, v7}, Lonl;->H(Ltol;)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v7, v1, v3}, Ltol;->k(ILozm;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 300
    .line 301
    .line 302
    move-result-object v1

    .line 303
    invoke-virtual {v7, v1, v8, v4}, Ltol;->j(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;ZZ)V

    .line 304
    .line 305
    .line 306
    const v7, 0x7f0b05ed

    .line 307
    .line 308
    .line 309
    invoke-virtual {v1, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 310
    .line 311
    .line 312
    move-result-object v7

    .line 313
    check-cast v7, Landroid/widget/TextView;

    .line 314
    .line 315
    const/4 v11, 0x1

    .line 316
    if-eq v11, v8, :cond_9

    .line 317
    .line 318
    const/4 v8, 0x4

    .line 319
    goto :goto_4

    .line 320
    :cond_9
    move v8, v4

    .line 321
    :goto_4
    invoke-virtual {v7, v8}, Landroid/widget/TextView;->setVisibility(I)V

    .line 322
    .line 323
    .line 324
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 325
    .line 326
    .line 327
    move-result-object v7

    .line 328
    const/4 v11, -0x1

    .line 329
    iput v11, v7, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 330
    .line 331
    invoke-virtual {v1, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {v1, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 335
    .line 336
    .line 337
    move-result-object v7

    .line 338
    iget v8, v6, Lhoh;->b:I

    .line 339
    .line 340
    invoke-static {v7, v8}, Lonl;->I(Landroid/view/View;I)V

    .line 341
    .line 342
    .line 343
    const v8, 0x7f0b05eb

    .line 344
    .line 345
    .line 346
    invoke-virtual {v1, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->findViewById(I)Landroid/view/View;

    .line 347
    .line 348
    .line 349
    move-result-object v7

    .line 350
    iget v8, v6, Lhoh;->c:I

    .line 351
    .line 352
    invoke-static {v7, v8}, Lonl;->I(Landroid/view/View;I)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v1, v4}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getChildAt(I)Landroid/view/View;

    .line 356
    .line 357
    .line 358
    move-result-object v7

    .line 359
    iget-boolean v8, v6, Lhoh;->a:Z

    .line 360
    .line 361
    if-nez v8, :cond_a

    .line 362
    .line 363
    iget-object v8, v2, Lonl;->s:Ljava/lang/Object;

    .line 364
    .line 365
    check-cast v8, Landroid/content/Context;

    .line 366
    .line 367
    invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 368
    .line 369
    .line 370
    move-result-object v8

    .line 371
    const v10, 0x7f070377

    .line 372
    .line 373
    .line 374
    invoke-virtual {v8, v10}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 375
    .line 376
    .line 377
    move-result v8

    .line 378
    invoke-static {v7, v8}, Lonl;->J(Landroid/view/View;I)V

    .line 379
    .line 380
    .line 381
    goto :goto_5

    .line 382
    :cond_a
    invoke-static {v7, v4}, Lonl;->J(Landroid/view/View;I)V

    .line 383
    .line 384
    .line 385
    :goto_5
    invoke-virtual {v2}, Lonl;->G()Landroid/widget/FrameLayout;

    .line 386
    .line 387
    .line 388
    move-result-object v7

    .line 389
    invoke-virtual {v7, v1}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 390
    .line 391
    .line 392
    const/4 v11, 0x1

    .line 393
    if-eqz v5, :cond_b

    .line 394
    .line 395
    invoke-virtual {v1, v11}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 396
    .line 397
    .line 398
    :cond_b
    invoke-static {v3}, Lonl;->K(Lozm;)Z

    .line 399
    .line 400
    .line 401
    move-result v7

    .line 402
    if-eqz v7, :cond_e

    .line 403
    .line 404
    iget-object v7, v2, Lonl;->t:Ljava/lang/Object;

    .line 405
    .line 406
    check-cast v7, Landroid/view/LayoutInflater;

    .line 407
    .line 408
    const v8, 0x7f0e018a

    .line 409
    .line 410
    .line 411
    const/4 v10, 0x0

    .line 412
    invoke-virtual {v7, v8, v10, v4}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 413
    .line 414
    .line 415
    move-result-object v7

    .line 416
    check-cast v7, Landroid/widget/FrameLayout;

    .line 417
    .line 418
    if-eqz v5, :cond_c

    .line 419
    .line 420
    if-eqz v9, :cond_c

    .line 421
    .line 422
    move v4, v11

    .line 423
    :cond_c
    invoke-virtual {v7, v4}, Landroid/widget/FrameLayout;->setSelected(Z)V

    .line 424
    .line 425
    .line 426
    invoke-virtual {v2}, Lonl;->G()Landroid/widget/FrameLayout;

    .line 427
    .line 428
    .line 429
    move-result-object v4

    .line 430
    invoke-virtual {v4, v7}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 431
    .line 432
    .line 433
    invoke-virtual {v7}, Landroid/widget/FrameLayout;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 434
    .line 435
    .line 436
    move-result-object v4

    .line 437
    check-cast v4, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 438
    .line 439
    if-eqz v4, :cond_d

    .line 440
    .line 441
    iget v5, v6, Lhoh;->d:I

    .line 442
    .line 443
    iget v8, v6, Lhoh;->e:I

    .line 444
    .line 445
    sub-int/2addr v5, v8

    .line 446
    invoke-virtual {v4, v5}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginStart(I)V

    .line 447
    .line 448
    .line 449
    invoke-virtual {v7, v4}, Landroid/widget/FrameLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 450
    .line 451
    .line 452
    :cond_d
    new-instance v4, Lfqt;

    .line 453
    .line 454
    const/16 v5, 0x9

    .line 455
    .line 456
    invoke-direct {v4, v2, v3, v0, v5}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 457
    .line 458
    .line 459
    invoke-virtual {v7, v4}, Landroid/widget/FrameLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 460
    .line 461
    .line 462
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    if-eqz v0, :cond_e

    .line 467
    .line 468
    iget v2, v6, Lhoh;->d:I

    .line 469
    .line 470
    iput v2, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 471
    .line 472
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 473
    .line 474
    .line 475
    :cond_e
    return-void
.end method

.method public final s(Ltoc;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final bridge synthetic u(Lku;)V
    .locals 0

    .line 1
    check-cast p1, Lonl;

    .line 2
    .line 3
    iget-object p0, p0, Lhoi;->a:Ltol;

    .line 4
    .line 5
    invoke-virtual {p1, p0}, Lonl;->H(Ltol;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final v()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final w()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final x(Lozm;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lhoi;->k:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    invoke-direct {p0, p1}, Lhoi;->B(I)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final y(I)V
    .locals 1

    .line 1
    iget v0, p0, Lhoi;->d:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lhoi;->d:I

    .line 6
    .line 7
    :cond_0
    return-void
.end method
