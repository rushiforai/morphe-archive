.class public Lpol;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnk;
.implements Lpqn;
.implements Lpvv;
.implements Lpoo;


# static fields
.field private static final l:Lxhg;


# instance fields
.field private A:Lozm;

.field private B:Lqgi;

.field private final C:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

.field private final D:Lqhw;

.field private E:Lqib;

.field private F:Z

.field private G:Z

.field private H:I

.field private I:I

.field private J:I

.field private K:Z

.field private L:Z

.field protected final a:Lpnj;

.field protected b:Landroid/view/View;

.field public c:Landroid/view/View;

.field public d:Landroid/view/View;

.field public e:Ltoe;

.field public f:Z

.field public g:Ljava/util/List;

.field public h:Lozm;

.field public i:Z

.field public final j:Lpop;

.field protected k:Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;

.field private final m:Z

.field private n:Landroid/view/View;

.field private o:Z

.field private p:Z

.field private q:Z

.field private r:Landroid/animation/AnimatorSet;

.field private s:Landroid/animation/AnimatorSet;

.field private t:Lpqo;

.field private u:Lton;

.field private v:I

.field private w:I

.field private x:Z

.field private y:Z

.field private z:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/impl/DualCandidatesViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpol;->l:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpnj;Lpnp;Lpnq;Z)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lpol;->K:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lpol;->L:Z

    .line 8
    .line 9
    iput-object p4, p0, Lpol;->a:Lpnj;

    .line 10
    .line 11
    iput-object p2, p0, Lpol;->C:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 12
    .line 13
    iput-boolean p7, p0, Lpol;->m:Z

    .line 14
    .line 15
    invoke-interface {p6}, Lpnq;->D()Lqhw;

    .line 16
    .line 17
    .line 18
    move-result-object p4

    .line 19
    iput-object p4, p0, Lpol;->D:Lqhw;

    .line 20
    .line 21
    iget-object p3, p3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 22
    .line 23
    const p4, 0x7f0b02e2

    .line 24
    .line 25
    .line 26
    invoke-virtual {p3, p4, v0}, Lqel;->d(IZ)Z

    .line 27
    .line 28
    .line 29
    move-result p3

    .line 30
    iput-boolean p3, p0, Lpol;->K:Z

    .line 31
    .line 32
    move-object p4, p5

    .line 33
    const/4 p5, 0x0

    .line 34
    move-object p3, p6

    .line 35
    const/4 p6, 0x1

    .line 36
    move-object v1, p1

    .line 37
    move-object p1, p0

    .line 38
    move-object p0, v1

    .line 39
    invoke-static/range {p0 .. p6}, Lpop;->b(Landroid/content/Context;Lpoo;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lpnq;Lpnp;ZZ)Lpop;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    iput-object p0, p1, Lpol;->j:Lpop;

    .line 44
    .line 45
    return-void
.end method

.method private final A(Lton;Z)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    invoke-interface {p1}, Lton;->g()Lozm;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-interface {p1}, Lton;->h()Lozm;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    :goto_0
    if-eqz p2, :cond_2

    .line 13
    .line 14
    iget-object v0, p0, Lpol;->u:Lton;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-interface {v0, v1}, Lton;->x(Lozm;)Z

    .line 20
    .line 21
    .line 22
    :cond_1
    const/4 v0, 0x1

    .line 23
    invoke-direct {p0, p2, p1, v0}, Lpol;->G(Lozm;Lton;Z)V

    .line 24
    .line 25
    .line 26
    :cond_2
    return-void
.end method

.method private final B()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpol;->e:Ltoe;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Ltoe;->l()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lpol;->t:Lpqo;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-interface {v0}, Lpqo;->l()V

    .line 13
    .line 14
    .line 15
    :cond_1
    iget-object v0, p0, Lpol;->u:Lton;

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    if-eqz v0, :cond_2

    .line 19
    .line 20
    invoke-interface {v0, v1}, Lton;->x(Lozm;)Z

    .line 21
    .line 22
    .line 23
    :cond_2
    iput-object v1, p0, Lpol;->u:Lton;

    .line 24
    .line 25
    return-void
.end method

.method private final C()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lpol;->B()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpol;->n()V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, v0, v0}, Lpol;->v(ZZ)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method private final D(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpol;->e:Ltoe;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Ltoe;->m(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lpol;->t:Lpqo;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    invoke-interface {p0, p1}, Lpqo;->m(Z)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method

.method private final E(Lqgi;Lpvy;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lpol;->b:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpol;->a:Lpnj;

    .line 6
    .line 7
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object p0, p0, Lpol;->b:Landroid/view/View;

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/view/View;->getId()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v5, 0x1

    .line 18
    const/4 v6, 0x0

    .line 19
    const/4 v3, 0x0

    .line 20
    move-object v1, p1

    .line 21
    move-object v4, p2

    .line 22
    invoke-interface/range {v0 .. v6}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method private final F()V
    .locals 10

    .line 1
    iget-boolean v0, p0, Lpol;->o:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    invoke-direct {p0}, Lpol;->z()Lqgi;

    .line 8
    .line 9
    .line 10
    move-result-object v4

    .line 11
    iget-object v0, p0, Lpol;->a:Lpnj;

    .line 12
    .line 13
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    iget v5, p0, Lpol;->H:I

    .line 18
    .line 19
    iget-boolean v0, p0, Lpol;->G:Z

    .line 20
    .line 21
    if-nez v0, :cond_0

    .line 22
    .line 23
    iget-boolean v0, p0, Lpol;->F:Z

    .line 24
    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    sget-object v0, Lpvy;->a:Lpvy;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    sget-object v0, Lpvy;->b:Lpvy;

    .line 31
    .line 32
    :goto_0
    move-object v7, v0

    .line 33
    const/4 v8, 0x1

    .line 34
    const/4 v9, 0x0

    .line 35
    const/4 v6, 0x0

    .line 36
    invoke-interface/range {v3 .. v9}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    iget-object v0, p0, Lpol;->D:Lqhw;

    .line 43
    .line 44
    sget-object v3, Lpee;->l:Lpee;

    .line 45
    .line 46
    invoke-static {v4}, Lpea;->d(Lqgi;)Lpdz;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    const/4 v5, 0x2

    .line 51
    new-array v5, v5, [Ljava/lang/Object;

    .line 52
    .line 53
    sget-object v6, Ltqk;->d:Ltqk;

    .line 54
    .line 55
    aput-object v6, v5, v2

    .line 56
    .line 57
    aput-object v4, v5, v1

    .line 58
    .line 59
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    iput-boolean v1, p0, Lpol;->o:Z

    .line 63
    .line 64
    :cond_1
    invoke-virtual {p0}, Lpol;->t()V

    .line 65
    .line 66
    .line 67
    :cond_2
    invoke-virtual {p0}, Lpol;->x()Z

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    if-eqz v0, :cond_3

    .line 72
    .line 73
    iget-boolean v0, p0, Lpol;->o:Z

    .line 74
    .line 75
    if-nez v0, :cond_4

    .line 76
    .line 77
    :cond_3
    move v1, v2

    .line 78
    :cond_4
    invoke-virtual {p0, v1}, Lpol;->w(Z)V

    .line 79
    .line 80
    .line 81
    iget-boolean v0, p0, Lpol;->o:Z

    .line 82
    .line 83
    if-eqz v0, :cond_5

    .line 84
    .line 85
    iget-object p0, p0, Lpol;->e:Ltoe;

    .line 86
    .line 87
    if-eqz p0, :cond_5

    .line 88
    .line 89
    invoke-interface {p0}, Ltoe;->H()V

    .line 90
    .line 91
    .line 92
    :cond_5
    return-void
.end method

.method private final G(Lozm;Lton;Z)V
    .locals 0

    .line 1
    iput-object p1, p0, Lpol;->A:Lozm;

    .line 2
    .line 3
    iput-object p2, p0, Lpol;->u:Lton;

    .line 4
    .line 5
    iget-object p0, p0, Lpol;->a:Lpnj;

    .line 6
    .line 7
    invoke-interface {p0, p1, p3}, Lpnj;->j(Lozm;Z)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method private final H()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpol;->x:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Lpol;->z:I

    .line 6
    .line 7
    if-gtz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method private final I(Z)Z
    .locals 6

    .line 1
    iget-object v0, p0, Lpol;->a:Lpnj;

    .line 2
    .line 3
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-direct {p0}, Lpol;->z()Lqgi;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget v2, p0, Lpol;->H:I

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    const/4 v4, 0x1

    .line 15
    move v5, p1

    .line 16
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    return p0
.end method

.method private final y(Lozm;Ltoh;)Lojj;
    .locals 4

    .line 1
    iget-object v0, p0, Lpol;->B:Lqgi;

    .line 2
    .line 3
    sget-object v1, Lqgi;->c:Lqgi;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    move-object v0, v1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v1, p0, Lpol;->u:Lton;

    .line 10
    .line 11
    iget-object v2, p0, Lpol;->e:Ltoe;

    .line 12
    .line 13
    if-eq v1, v2, :cond_1

    .line 14
    .line 15
    sget-object v0, Lqgi;->b:Lqgi;

    .line 16
    .line 17
    :cond_1
    :goto_0
    new-instance v1, Lqey;

    .line 18
    .line 19
    invoke-static {}, Ltoi;->a()Lwcx;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-virtual {v2, p1}, Lwcx;->c(Lozm;)V

    .line 24
    .line 25
    .line 26
    iput-object p2, v2, Lwcx;->a:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v2}, Lwcx;->b()Ltoi;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    const p2, 0x7fffffff

    .line 33
    .line 34
    .line 35
    const/16 v2, -0x2712

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    invoke-direct {v1, v2, v3, p1, p2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    iput-object p0, p1, Lojj;->l:Ljava/lang/Object;

    .line 46
    .line 47
    iput-object v0, p1, Lojj;->s:Lqgi;

    .line 48
    .line 49
    return-object p1
.end method

.method private final z()Lqgi;
    .locals 0

    .line 1
    iget-object p0, p0, Lpol;->B:Lqgi;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lqgi;->a:Lqgi;

    .line 6
    .line 7
    :cond_0
    return-object p0
.end method


# virtual methods
.method public final a(Z)I
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lpol;->D:Lqhw;

    .line 4
    .line 5
    sget-object v1, Lqik;->m:Lqik;

    .line 6
    .line 7
    invoke-interface {v0, v1}, Lqhw;->e(Lqif;)Lqib;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iput-object v0, p0, Lpol;->E:Lqib;

    .line 12
    .line 13
    :cond_0
    iput-boolean p1, p0, Lpol;->x:Z

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput v0, p0, Lpol;->z:I

    .line 17
    .line 18
    if-eqz p1, :cond_2

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    iput-boolean p1, p0, Lpol;->y:Z

    .line 22
    .line 23
    iget v0, p0, Lpol;->v:I

    .line 24
    .line 25
    iget-boolean v1, p0, Lpol;->p:Z

    .line 26
    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    iget v1, p0, Lpol;->w:I

    .line 30
    .line 31
    add-int/2addr v0, v1

    .line 32
    :cond_1
    add-int/2addr v0, p1

    .line 33
    invoke-virtual {p0, v0}, Lpol;->eQ(I)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_2
    invoke-direct {p0}, Lpol;->C()V

    .line 38
    .line 39
    .line 40
    :goto_0
    return v0
.end method

.method public b(Ljava/util/List;Lozm;Z)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpol;->m:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {p1}, Lppj;->d(Ljava/util/List;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lpol;->C()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    iget-boolean v0, p0, Lpol;->y:Z

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    if-eqz v0, :cond_2

    .line 19
    .line 20
    invoke-direct {p0}, Lpol;->B()V

    .line 21
    .line 22
    .line 23
    iget-boolean v0, p0, Lpol;->p:Z

    .line 24
    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0, v1}, Lpol;->w(Z)V

    .line 28
    .line 29
    .line 30
    :cond_1
    iput-boolean v1, p0, Lpol;->y:Z

    .line 31
    .line 32
    :cond_2
    iput-boolean p3, p0, Lpol;->x:Z

    .line 33
    .line 34
    if-eqz p1, :cond_10

    .line 35
    .line 36
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-nez v0, :cond_10

    .line 41
    .line 42
    iget-object v0, p0, Lpol;->e:Ltoe;

    .line 43
    .line 44
    const/4 v2, 0x1

    .line 45
    if-eqz v0, :cond_f

    .line 46
    .line 47
    iget-object v3, p0, Lpol;->B:Lqgi;

    .line 48
    .line 49
    sget-object v4, Lqgi;->a:Lqgi;

    .line 50
    .line 51
    if-ne v3, v4, :cond_3

    .line 52
    .line 53
    invoke-interface {v0}, Ltoe;->w()Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eqz v0, :cond_f

    .line 58
    .line 59
    :cond_3
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 60
    .line 61
    .line 62
    move-result-object p3

    .line 63
    new-instance v0, Lnuz;

    .line 64
    .line 65
    const/16 v3, 0x10

    .line 66
    .line 67
    invoke-direct {v0, v3}, Lnuz;-><init>(I)V

    .line 68
    .line 69
    .line 70
    invoke-interface {p3, v0}, Lj$/util/stream/Stream;->allMatch(Ljava/util/function/Predicate;)Z

    .line 71
    .line 72
    .line 73
    move-result p3

    .line 74
    iput-boolean p3, p0, Lpol;->L:Z

    .line 75
    .line 76
    iget p3, p0, Lpol;->z:I

    .line 77
    .line 78
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    sub-int/2addr p3, v0

    .line 83
    iput p3, p0, Lpol;->z:I

    .line 84
    .line 85
    iget-object p3, p0, Lpol;->e:Ltoe;

    .line 86
    .line 87
    invoke-interface {p3}, Ltoe;->v()Z

    .line 88
    .line 89
    .line 90
    move-result p3

    .line 91
    if-nez p3, :cond_7

    .line 92
    .line 93
    iget p3, p0, Lpol;->H:I

    .line 94
    .line 95
    const v0, 0x7f0b14cf

    .line 96
    .line 97
    .line 98
    if-eq p3, v0, :cond_4

    .line 99
    .line 100
    iget-object p3, p0, Lpol;->e:Ltoe;

    .line 101
    .line 102
    check-cast p3, Landroid/view/View;

    .line 103
    .line 104
    invoke-virtual {p3, v1}, Landroid/view/View;->setVisibility(I)V

    .line 105
    .line 106
    .line 107
    :cond_4
    iget-object p3, p0, Lpol;->e:Ltoe;

    .line 108
    .line 109
    invoke-interface {p3, p1}, Ltoe;->j(Ljava/util/List;)Ljava/util/List;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    iget-object p3, p0, Lpol;->E:Lqib;

    .line 114
    .line 115
    if-eqz p3, :cond_5

    .line 116
    .line 117
    iget-object p3, p0, Lpol;->e:Ltoe;

    .line 118
    .line 119
    invoke-interface {p3}, Ltoe;->i()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 120
    .line 121
    .line 122
    move-result-object p3

    .line 123
    if-eqz p3, :cond_5

    .line 124
    .line 125
    iget-object v0, p0, Lpol;->E:Lqib;

    .line 126
    .line 127
    new-instance v3, Lpoh;

    .line 128
    .line 129
    invoke-direct {v3, p0, v0, v1}, Lpoh;-><init>(Ljava/lang/Object;Lqib;I)V

    .line 130
    .line 131
    .line 132
    iput-object v3, p3, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->b:Ltqi;

    .line 133
    .line 134
    :cond_5
    iget-object p3, p0, Lpol;->e:Ltoe;

    .line 135
    .line 136
    invoke-interface {p3}, Ltoe;->v()Z

    .line 137
    .line 138
    .line 139
    move-result p3

    .line 140
    if-nez p3, :cond_7

    .line 141
    .line 142
    invoke-direct {p0}, Lpol;->H()Z

    .line 143
    .line 144
    .line 145
    move-result p1

    .line 146
    const/4 p3, 0x0

    .line 147
    if-eqz p1, :cond_6

    .line 148
    .line 149
    iget p1, p0, Lpol;->v:I

    .line 150
    .line 151
    iput p1, p0, Lpol;->z:I

    .line 152
    .line 153
    iget-object v0, p0, Lpol;->a:Lpnj;

    .line 154
    .line 155
    invoke-interface {v0, p1, v1}, Lpnj;->i(IZ)V

    .line 156
    .line 157
    .line 158
    :cond_6
    move-object p1, p3

    .line 159
    :cond_7
    if-eqz p1, :cond_8

    .line 160
    .line 161
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 162
    .line 163
    .line 164
    move-result p3

    .line 165
    if-nez p3, :cond_8

    .line 166
    .line 167
    iget-object p3, p0, Lpol;->t:Lpqo;

    .line 168
    .line 169
    if-eqz p3, :cond_9

    .line 170
    .line 171
    invoke-interface {p3, p1}, Lpqo;->k(Ljava/util/List;)V

    .line 172
    .line 173
    .line 174
    goto :goto_0

    .line 175
    :cond_8
    invoke-virtual {p0}, Lpol;->k()Z

    .line 176
    .line 177
    .line 178
    move-result p1

    .line 179
    if-nez p1, :cond_9

    .line 180
    .line 181
    invoke-virtual {p0, v1, v2}, Lpol;->v(ZZ)V

    .line 182
    .line 183
    .line 184
    :cond_9
    :goto_0
    iget-object p1, p0, Lpol;->e:Ltoe;

    .line 185
    .line 186
    if-nez p1, :cond_a

    .line 187
    .line 188
    invoke-virtual {p0, v2, v2}, Lpol;->v(ZZ)V

    .line 189
    .line 190
    .line 191
    :cond_a
    invoke-direct {p0}, Lpol;->F()V

    .line 192
    .line 193
    .line 194
    if-eqz p2, :cond_e

    .line 195
    .line 196
    iget-boolean p1, p0, Lpol;->L:Z

    .line 197
    .line 198
    if-nez p1, :cond_e

    .line 199
    .line 200
    iget-object p1, p0, Lpol;->e:Ltoe;

    .line 201
    .line 202
    invoke-interface {p1, p2}, Ltoe;->x(Lozm;)Z

    .line 203
    .line 204
    .line 205
    move-result p1

    .line 206
    if-eqz p1, :cond_b

    .line 207
    .line 208
    iget-object p1, p0, Lpol;->e:Ltoe;

    .line 209
    .line 210
    invoke-direct {p0, p2, p1, v1}, Lpol;->G(Lozm;Lton;Z)V

    .line 211
    .line 212
    .line 213
    goto :goto_1

    .line 214
    :cond_b
    iget-boolean p1, p0, Lpol;->p:Z

    .line 215
    .line 216
    if-nez p1, :cond_c

    .line 217
    .line 218
    iget-object p1, p0, Lpol;->e:Ltoe;

    .line 219
    .line 220
    invoke-interface {p1}, Ltoe;->g()Lozm;

    .line 221
    .line 222
    .line 223
    move-result-object p1

    .line 224
    if-eqz p1, :cond_e

    .line 225
    .line 226
    iget-object p2, p0, Lpol;->e:Ltoe;

    .line 227
    .line 228
    invoke-direct {p0, p1, p2, v1}, Lpol;->G(Lozm;Lton;Z)V

    .line 229
    .line 230
    .line 231
    goto :goto_1

    .line 232
    :cond_c
    iget-object p1, p0, Lpol;->t:Lpqo;

    .line 233
    .line 234
    invoke-interface {p1, p2}, Lpqo;->x(Lozm;)Z

    .line 235
    .line 236
    .line 237
    move-result p1

    .line 238
    if-eqz p1, :cond_d

    .line 239
    .line 240
    iget-object p1, p0, Lpol;->t:Lpqo;

    .line 241
    .line 242
    invoke-direct {p0, p2, p1, v1}, Lpol;->G(Lozm;Lton;Z)V

    .line 243
    .line 244
    .line 245
    goto :goto_1

    .line 246
    :cond_d
    sget-object p1, Lpol;->l:Lxhg;

    .line 247
    .line 248
    sget-object p2, Lood;->a:Lood;

    .line 249
    .line 250
    invoke-virtual {p1, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    const/16 p2, 0x332

    .line 255
    .line 256
    const-string p3, "DualCandidatesViewController.java"

    .line 257
    .line 258
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/impl/DualCandidatesViewController"

    .line 259
    .line 260
    const-string v1, "autoSelectTextCandidate"

    .line 261
    .line 262
    invoke-interface {p1, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object p1

    .line 266
    check-cast p1, Lxhd;

    .line 267
    .line 268
    const-string p2, "Invalid selected candidate"

    .line 269
    .line 270
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    :cond_e
    :goto_1
    iget-object p0, p0, Lpol;->E:Lqib;

    .line 274
    .line 275
    if-eqz p0, :cond_10

    .line 276
    .line 277
    sget-object p1, Lqik;->l:Lqik;

    .line 278
    .line 279
    invoke-interface {p0, p1}, Lqib;->c(Lqif;)V

    .line 280
    .line 281
    .line 282
    goto :goto_2

    .line 283
    :cond_f
    iput-boolean v2, p0, Lpol;->f:Z

    .line 284
    .line 285
    invoke-direct {p0}, Lpol;->F()V

    .line 286
    .line 287
    .line 288
    iput-object p1, p0, Lpol;->g:Ljava/util/List;

    .line 289
    .line 290
    iput-object p2, p0, Lpol;->h:Lozm;

    .line 291
    .line 292
    iput-boolean p3, p0, Lpol;->i:Z

    .line 293
    .line 294
    :cond_10
    :goto_2
    return-void
.end method

.method public c(Ljava/util/List;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpol;->k:Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;->i(Ljava/util/List;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(JJ)V
    .locals 3

    .line 1
    invoke-static {p1, p2}, Lqev;->w(J)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p3, p4}, Lqev;->w(J)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lpol;->d:Landroid/view/View;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    new-instance v1, Lpog;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-direct {v1, p0, v2}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 24
    .line 25
    .line 26
    :cond_0
    iget-object v0, p0, Lpol;->C:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 27
    .line 28
    iget-object v1, p0, Lpol;->a:Lpnj;

    .line 29
    .line 30
    invoke-interface {v1}, Lpnj;->ex()J

    .line 31
    .line 32
    .line 33
    move-result-wide v1

    .line 34
    invoke-static {v0, v1, v2}, Lppj;->e(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;J)Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    invoke-static {v0, p1, p2}, Lppj;->e(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;J)Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    if-eq v1, p1, :cond_1

    .line 43
    .line 44
    invoke-direct {p0, v1}, Lpol;->D(Z)V

    .line 45
    .line 46
    .line 47
    :cond_1
    iget-object p0, p0, Lpol;->j:Lpop;

    .line 48
    .line 49
    if-eqz p0, :cond_2

    .line 50
    .line 51
    invoke-virtual {p0, p3, p4}, Lpop;->f(J)V

    .line 52
    .line 53
    .line 54
    :cond_2
    return-void
.end method

.method public eP()V
    .locals 8

    .line 1
    iget-object v0, p0, Lpol;->r:Landroid/animation/AnimatorSet;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/animation/AnimatorSet;->cancel()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lpol;->s:Landroid/animation/AnimatorSet;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {v0}, Landroid/animation/AnimatorSet;->cancel()V

    .line 13
    .line 14
    .line 15
    :cond_1
    const/4 v0, 0x0

    .line 16
    iput-boolean v0, p0, Lpol;->f:Z

    .line 17
    .line 18
    iget-object v1, p0, Lpol;->B:Lqgi;

    .line 19
    .line 20
    if-eqz v1, :cond_4

    .line 21
    .line 22
    iget-object v1, p0, Lpol;->a:Lpnj;

    .line 23
    .line 24
    invoke-interface {v1}, Lpnj;->eO()Lpvz;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    sget-object v3, Lqge;->b:Lqge;

    .line 29
    .line 30
    iget-object v4, p0, Lpol;->B:Lqgi;

    .line 31
    .line 32
    iget v5, p0, Lpol;->H:I

    .line 33
    .line 34
    invoke-interface {v2, v3, v4, v5}, Lpvz;->j(Lqge;Lqgi;I)V

    .line 35
    .line 36
    .line 37
    iget-object v3, p0, Lpol;->B:Lqgi;

    .line 38
    .line 39
    iget-object v2, p0, Lpol;->b:Landroid/view/View;

    .line 40
    .line 41
    if-eqz v2, :cond_2

    .line 42
    .line 43
    invoke-interface {v1}, Lpnj;->eO()Lpvz;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    iget-object v1, p0, Lpol;->b:Landroid/view/View;

    .line 48
    .line 49
    invoke-virtual {v1}, Landroid/view/View;->getId()I

    .line 50
    .line 51
    .line 52
    move-result v4

    .line 53
    const/4 v6, 0x0

    .line 54
    const/4 v7, 0x0

    .line 55
    const/4 v5, 0x0

    .line 56
    invoke-interface/range {v2 .. v7}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 57
    .line 58
    .line 59
    :cond_2
    iget-boolean v1, p0, Lpol;->o:Z

    .line 60
    .line 61
    if-eqz v1, :cond_3

    .line 62
    .line 63
    invoke-direct {p0, v0}, Lpol;->I(Z)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_3

    .line 68
    .line 69
    iput-boolean v0, p0, Lpol;->o:Z

    .line 70
    .line 71
    :cond_3
    invoke-virtual {p0, v0}, Lpol;->w(Z)V

    .line 72
    .line 73
    .line 74
    :cond_4
    iget-object v0, p0, Lpol;->j:Lpop;

    .line 75
    .line 76
    if-eqz v0, :cond_5

    .line 77
    .line 78
    invoke-virtual {v0}, Lpop;->e()V

    .line 79
    .line 80
    .line 81
    :cond_5
    invoke-direct {p0}, Lpol;->B()V

    .line 82
    .line 83
    .line 84
    iget-object p0, p0, Lpol;->k:Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;

    .line 85
    .line 86
    if-eqz p0, :cond_6

    .line 87
    .line 88
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;->l()V

    .line 89
    .line 90
    .line 91
    :cond_6
    return-void
.end method

.method public final eQ(I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lpol;->H()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput p1, p0, Lpol;->z:I

    .line 8
    .line 9
    iget-object p0, p0, Lpol;->a:Lpnj;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-interface {p0, p1, v0}, Lpnj;->i(IZ)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final synthetic eR()V
    .locals 0

    .line 1
    return-void
.end method

.method public final eS(Lpqm;)V
    .locals 3

    .line 1
    invoke-interface {p1}, Lpqm;->E()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object p0, p0, Lpol;->a:Lpnj;

    .line 6
    .line 7
    const-wide/16 v1, 0x800

    .line 8
    .line 9
    invoke-interface {p0, v1, v2, v0}, Lpnj;->eE(JZ)V

    .line 10
    .line 11
    .line 12
    const-wide/16 v0, 0x1000

    .line 13
    .line 14
    invoke-interface {p1}, Lpqm;->F()Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    invoke-interface {p0, v0, v1, p1}, Lpnj;->eE(JZ)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final synthetic eT(Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(Landroid/view/View;Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 17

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
    iget-object v3, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 8
    .line 9
    sget-object v4, Lqgi;->a:Lqgi;

    .line 10
    .line 11
    if-eq v3, v4, :cond_0

    .line 12
    .line 13
    sget-object v4, Lqgi;->c:Lqgi;

    .line 14
    .line 15
    if-ne v3, v4, :cond_1

    .line 16
    .line 17
    :cond_0
    invoke-virtual {v0, v3, v1}, Lpol;->l(Lqgi;Landroid/view/View;)Z

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    if-eqz v4, :cond_1

    .line 22
    .line 23
    iget v4, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->d:I

    .line 24
    .line 25
    iput v4, v0, Lpol;->I:I

    .line 26
    .line 27
    :cond_1
    sget-object v4, Lqgi;->b:Lqgi;

    .line 28
    .line 29
    if-eq v3, v4, :cond_2

    .line 30
    .line 31
    sget-object v4, Lqgi;->c:Lqgi;

    .line 32
    .line 33
    if-ne v3, v4, :cond_6

    .line 34
    .line 35
    :cond_2
    instance-of v3, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 36
    .line 37
    const v4, 0x7f0b065a

    .line 38
    .line 39
    .line 40
    const/4 v5, 0x1

    .line 41
    if-eqz v3, :cond_3

    .line 42
    .line 43
    invoke-virtual {v1, v4, v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B(IZ)Landroid/view/View;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    goto :goto_0

    .line 48
    :cond_3
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    :goto_0
    if-eqz v3, :cond_5

    .line 53
    .line 54
    const v4, 0x7f0b14d0

    .line 55
    .line 56
    .line 57
    invoke-virtual {v3, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    if-eqz v6, :cond_5

    .line 62
    .line 63
    const v6, 0x7f0b03f7

    .line 64
    .line 65
    .line 66
    invoke-virtual {v1, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    iput-object v6, v0, Lpol;->c:Landroid/view/View;

    .line 71
    .line 72
    const v6, 0x7f0b0137

    .line 73
    .line 74
    .line 75
    invoke-virtual {v1, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 76
    .line 77
    .line 78
    move-result-object v6

    .line 79
    iput-object v6, v0, Lpol;->n:Landroid/view/View;

    .line 80
    .line 81
    iput-object v3, v0, Lpol;->d:Landroid/view/View;

    .line 82
    .line 83
    const/16 v6, 0x8

    .line 84
    .line 85
    invoke-virtual {v3, v6}, Landroid/view/View;->setVisibility(I)V

    .line 86
    .line 87
    .line 88
    const/4 v6, 0x0

    .line 89
    iput-boolean v6, v0, Lpol;->p:Z

    .line 90
    .line 91
    new-instance v7, Landroid/animation/AnimatorSet;

    .line 92
    .line 93
    invoke-direct {v7}, Landroid/animation/AnimatorSet;-><init>()V

    .line 94
    .line 95
    .line 96
    iput-object v7, v0, Lpol;->r:Landroid/animation/AnimatorSet;

    .line 97
    .line 98
    const/4 v8, 0x3

    .line 99
    new-array v9, v8, [Landroid/animation/Animator;

    .line 100
    .line 101
    iget-object v10, v0, Lpol;->d:Landroid/view/View;

    .line 102
    .line 103
    new-array v11, v5, [F

    .line 104
    .line 105
    const/4 v12, 0x0

    .line 106
    aput v12, v11, v6

    .line 107
    .line 108
    const-string v13, "translationY"

    .line 109
    .line 110
    invoke-static {v10, v13, v11}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 111
    .line 112
    .line 113
    move-result-object v10

    .line 114
    const-wide/16 v14, 0x50

    .line 115
    .line 116
    invoke-virtual {v10, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 117
    .line 118
    .line 119
    move-result-object v10

    .line 120
    aput-object v10, v9, v6

    .line 121
    .line 122
    iget-object v10, v0, Lpol;->d:Landroid/view/View;

    .line 123
    .line 124
    const/4 v11, 0x2

    .line 125
    move/from16 v16, v12

    .line 126
    .line 127
    new-array v12, v11, [F

    .line 128
    .line 129
    fill-array-data v12, :array_0

    .line 130
    .line 131
    .line 132
    const-string v4, "alpha"

    .line 133
    .line 134
    invoke-static {v10, v4, v12}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 135
    .line 136
    .line 137
    move-result-object v10

    .line 138
    invoke-virtual {v10, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 139
    .line 140
    .line 141
    move-result-object v10

    .line 142
    aput-object v10, v9, v5

    .line 143
    .line 144
    iget-object v10, v0, Lpol;->c:Landroid/view/View;

    .line 145
    .line 146
    new-array v12, v11, [F

    .line 147
    .line 148
    fill-array-data v12, :array_1

    .line 149
    .line 150
    .line 151
    invoke-static {v10, v4, v12}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 152
    .line 153
    .line 154
    move-result-object v10

    .line 155
    invoke-virtual {v10, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 156
    .line 157
    .line 158
    move-result-object v10

    .line 159
    aput-object v10, v9, v11

    .line 160
    .line 161
    invoke-virtual {v7, v9}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 162
    .line 163
    .line 164
    iget-object v7, v0, Lpol;->r:Landroid/animation/AnimatorSet;

    .line 165
    .line 166
    invoke-virtual {v7}, Landroid/animation/AnimatorSet;->getChildAnimations()Ljava/util/ArrayList;

    .line 167
    .line 168
    .line 169
    move-result-object v7

    .line 170
    invoke-virtual {v7, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v7

    .line 174
    check-cast v7, Landroid/animation/Animator;

    .line 175
    .line 176
    new-instance v9, Lpoj;

    .line 177
    .line 178
    invoke-direct {v9, v0}, Lpoj;-><init>(Lpol;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v7, v9}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 182
    .line 183
    .line 184
    new-instance v7, Landroid/animation/AnimatorSet;

    .line 185
    .line 186
    invoke-direct {v7}, Landroid/animation/AnimatorSet;-><init>()V

    .line 187
    .line 188
    .line 189
    iput-object v7, v0, Lpol;->s:Landroid/animation/AnimatorSet;

    .line 190
    .line 191
    new-array v8, v8, [Landroid/animation/Animator;

    .line 192
    .line 193
    iget-object v9, v0, Lpol;->d:Landroid/view/View;

    .line 194
    .line 195
    new-array v10, v5, [F

    .line 196
    .line 197
    aput v16, v10, v6

    .line 198
    .line 199
    invoke-static {v9, v13, v10}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 200
    .line 201
    .line 202
    move-result-object v9

    .line 203
    invoke-virtual {v9, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 204
    .line 205
    .line 206
    move-result-object v9

    .line 207
    aput-object v9, v8, v6

    .line 208
    .line 209
    iget-object v9, v0, Lpol;->d:Landroid/view/View;

    .line 210
    .line 211
    new-array v10, v11, [F

    .line 212
    .line 213
    fill-array-data v10, :array_2

    .line 214
    .line 215
    .line 216
    invoke-static {v9, v4, v10}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 217
    .line 218
    .line 219
    move-result-object v9

    .line 220
    invoke-virtual {v9, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 221
    .line 222
    .line 223
    move-result-object v9

    .line 224
    aput-object v9, v8, v5

    .line 225
    .line 226
    iget-object v5, v0, Lpol;->c:Landroid/view/View;

    .line 227
    .line 228
    new-array v9, v11, [F

    .line 229
    .line 230
    fill-array-data v9, :array_3

    .line 231
    .line 232
    .line 233
    invoke-static {v5, v4, v9}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;

    .line 234
    .line 235
    .line 236
    move-result-object v4

    .line 237
    invoke-virtual {v4, v14, v15}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;

    .line 238
    .line 239
    .line 240
    move-result-object v4

    .line 241
    aput-object v4, v8, v11

    .line 242
    .line 243
    invoke-virtual {v7, v8}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 244
    .line 245
    .line 246
    iget-object v4, v0, Lpol;->s:Landroid/animation/AnimatorSet;

    .line 247
    .line 248
    invoke-virtual {v4}, Landroid/animation/AnimatorSet;->getChildAnimations()Ljava/util/ArrayList;

    .line 249
    .line 250
    .line 251
    move-result-object v4

    .line 252
    invoke-virtual {v4, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v4

    .line 256
    check-cast v4, Landroid/animation/Animator;

    .line 257
    .line 258
    new-instance v5, Lpok;

    .line 259
    .line 260
    invoke-direct {v5, v0}, Lpok;-><init>(Lpol;)V

    .line 261
    .line 262
    .line 263
    invoke-virtual {v4, v5}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 264
    .line 265
    .line 266
    const v4, 0x7f0b14d0

    .line 267
    .line 268
    .line 269
    invoke-virtual {v3, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 270
    .line 271
    .line 272
    move-result-object v3

    .line 273
    check-cast v3, Lpqo;

    .line 274
    .line 275
    iput-object v3, v0, Lpol;->t:Lpqo;

    .line 276
    .line 277
    invoke-interface {v3}, Lpqo;->z()I

    .line 278
    .line 279
    .line 280
    move-result v3

    .line 281
    iput v3, v0, Lpol;->w:I

    .line 282
    .line 283
    iget-object v3, v0, Lpol;->t:Lpqo;

    .line 284
    .line 285
    iget-object v4, v0, Lpol;->C:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 286
    .line 287
    iget v5, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->h:F

    .line 288
    .line 289
    invoke-interface {v3, v5}, Lpqo;->gM(F)V

    .line 290
    .line 291
    .line 292
    iget-object v3, v0, Lpol;->t:Lpqo;

    .line 293
    .line 294
    invoke-interface {v3, v0}, Lpqo;->D(Lpqn;)V

    .line 295
    .line 296
    .line 297
    iget-object v3, v0, Lpol;->t:Lpqo;

    .line 298
    .line 299
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->q:[I

    .line 300
    .line 301
    invoke-interface {v3, v4}, Lpqo;->gL([I)V

    .line 302
    .line 303
    .line 304
    const v3, 0x7f0b14d1

    .line 305
    .line 306
    .line 307
    invoke-virtual {v1, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 308
    .line 309
    .line 310
    move-result-object v1

    .line 311
    check-cast v1, Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;

    .line 312
    .line 313
    iput-object v1, v0, Lpol;->k:Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;

    .line 314
    .line 315
    if-eqz v1, :cond_4

    .line 316
    .line 317
    const/4 v3, 0x0

    .line 318
    invoke-virtual {v1, v3}, Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;->i(Ljava/util/List;)V

    .line 319
    .line 320
    .line 321
    :cond_4
    iget v1, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->d:I

    .line 322
    .line 323
    iput v1, v0, Lpol;->J:I

    .line 324
    .line 325
    goto :goto_1

    .line 326
    :cond_5
    sget-object v0, Lpol;->l:Lxhg;

    .line 327
    .line 328
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    check-cast v0, Lxhd;

    .line 333
    .line 334
    const/16 v1, 0x154

    .line 335
    .line 336
    const-string v2, "DualCandidatesViewController.java"

    .line 337
    .line 338
    const-string v3, "com/google/android/libraries/inputmethod/keyboard/impl/DualCandidatesViewController"

    .line 339
    .line 340
    const-string v4, "initMoreCandidatesArea"

    .line 341
    .line 342
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    check-cast v0, Lxhd;

    .line 347
    .line 348
    const-string v1, "No softkey_holder_more_candidates"

    .line 349
    .line 350
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    :cond_6
    :goto_1
    return-void

    .line 354
    nop

    .line 355
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data

    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    :array_1
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data

    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    :array_2
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data

    .line 372
    .line 373
    .line 374
    .line 375
    .line 376
    .line 377
    .line 378
    .line 379
    :array_3
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method public fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 5

    .line 1
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v1, Lqgi;->a:Lqgi;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    sget-object v1, Lqgi;->c:Lqgi;

    .line 10
    .line 11
    if-ne v0, v1, :cond_2

    .line 12
    .line 13
    :cond_0
    iget v1, p0, Lpol;->I:I

    .line 14
    .line 15
    iget v4, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->d:I

    .line 16
    .line 17
    if-ne v1, v4, :cond_2

    .line 18
    .line 19
    iget-object v1, p0, Lpol;->e:Ltoe;

    .line 20
    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    invoke-interface {v1, v3}, Ltoe;->s(Ltoc;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    iput-object v3, p0, Lpol;->b:Landroid/view/View;

    .line 27
    .line 28
    iput-boolean v2, p0, Lpol;->o:Z

    .line 29
    .line 30
    iput-object v3, p0, Lpol;->e:Ltoe;

    .line 31
    .line 32
    iput-boolean v2, p0, Lpol;->q:Z

    .line 33
    .line 34
    iput v2, p0, Lpol;->I:I

    .line 35
    .line 36
    :cond_2
    sget-object v1, Lqgi;->b:Lqgi;

    .line 37
    .line 38
    if-eq v0, v1, :cond_3

    .line 39
    .line 40
    sget-object v1, Lqgi;->c:Lqgi;

    .line 41
    .line 42
    if-ne v0, v1, :cond_6

    .line 43
    .line 44
    :cond_3
    iget v0, p0, Lpol;->J:I

    .line 45
    .line 46
    iget p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->d:I

    .line 47
    .line 48
    if-ne v0, p1, :cond_6

    .line 49
    .line 50
    iget-object p1, p0, Lpol;->d:Landroid/view/View;

    .line 51
    .line 52
    const/high16 v0, 0x3f800000    # 1.0f

    .line 53
    .line 54
    if-eqz p1, :cond_4

    .line 55
    .line 56
    invoke-virtual {p1, v0}, Landroid/view/View;->setAlpha(F)V

    .line 57
    .line 58
    .line 59
    :cond_4
    iget-object p1, p0, Lpol;->c:Landroid/view/View;

    .line 60
    .line 61
    if-eqz p1, :cond_5

    .line 62
    .line 63
    invoke-virtual {p1, v0}, Landroid/view/View;->setAlpha(F)V

    .line 64
    .line 65
    .line 66
    :cond_5
    iput-object v3, p0, Lpol;->c:Landroid/view/View;

    .line 67
    .line 68
    iput-object v3, p0, Lpol;->n:Landroid/view/View;

    .line 69
    .line 70
    iput-object v3, p0, Lpol;->d:Landroid/view/View;

    .line 71
    .line 72
    iput-boolean v2, p0, Lpol;->p:Z

    .line 73
    .line 74
    iput-object v3, p0, Lpol;->t:Lpqo;

    .line 75
    .line 76
    iput-object v3, p0, Lpol;->r:Landroid/animation/AnimatorSet;

    .line 77
    .line 78
    iput-object v3, p0, Lpol;->s:Landroid/animation/AnimatorSet;

    .line 79
    .line 80
    iput-object v3, p0, Lpol;->k:Lcom/google/android/libraries/inputmethod/keyboard/widget/ReadingTextCandidateHolderView;

    .line 81
    .line 82
    iput v2, p0, Lpol;->J:I

    .line 83
    .line 84
    :cond_6
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-boolean p1, p0, Lpol;->o:Z

    .line 3
    .line 4
    invoke-virtual {p0, p1}, Lpol;->w(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final j(Lojj;)Z
    .locals 11

    .line 1
    iget-object v0, p1, Lojj;->l:Ljava/lang/Object;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eq v0, p0, :cond_1c

    .line 5
    .line 6
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 7
    .line 8
    sget-object v2, Lqdz;->i:Lqdz;

    .line 9
    .line 10
    if-eq v0, v2, :cond_1c

    .line 11
    .line 12
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    if-eqz v0, :cond_1c

    .line 17
    .line 18
    iget v2, v0, Lqey;->c:I

    .line 19
    .line 20
    const/16 v3, -0x27d4

    .line 21
    .line 22
    const/16 v4, 0x15

    .line 23
    .line 24
    const/16 v5, 0x16

    .line 25
    .line 26
    const/4 v6, 0x1

    .line 27
    if-eq v2, v3, :cond_13

    .line 28
    .line 29
    const/16 v3, -0x2720

    .line 30
    .line 31
    if-eq v2, v3, :cond_11

    .line 32
    .line 33
    const/16 v3, -0x2713

    .line 34
    .line 35
    if-eq v2, v3, :cond_f

    .line 36
    .line 37
    const/16 v3, -0x2712

    .line 38
    .line 39
    if-eq v2, v3, :cond_f

    .line 40
    .line 41
    const/16 v3, 0x5c

    .line 42
    .line 43
    if-eq v2, v3, :cond_e

    .line 44
    .line 45
    const/16 v3, 0x5d

    .line 46
    .line 47
    if-eq v2, v3, :cond_d

    .line 48
    .line 49
    packed-switch v2, :pswitch_data_0

    .line 50
    .line 51
    .line 52
    goto/16 :goto_4

    .line 53
    .line 54
    :pswitch_0
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    if-eqz v3, :cond_14

    .line 59
    .line 60
    iget-boolean v7, p0, Lpol;->o:Z

    .line 61
    .line 62
    if-nez v7, :cond_0

    .line 63
    .line 64
    iget-boolean v8, p0, Lpol;->p:Z

    .line 65
    .line 66
    if-eqz v8, :cond_14

    .line 67
    .line 68
    :cond_0
    iget-boolean v8, p0, Lpol;->L:Z

    .line 69
    .line 70
    if-nez v8, :cond_14

    .line 71
    .line 72
    iget-boolean v8, p0, Lpol;->K:Z

    .line 73
    .line 74
    if-nez v8, :cond_1

    .line 75
    .line 76
    iget v8, v3, Lqey;->c:I

    .line 77
    .line 78
    if-eq v8, v5, :cond_14

    .line 79
    .line 80
    if-eq v8, v4, :cond_14

    .line 81
    .line 82
    :cond_1
    iget v8, v3, Lqey;->c:I

    .line 83
    .line 84
    const/16 v9, 0x17

    .line 85
    .line 86
    if-ne v8, v9, :cond_3

    .line 87
    .line 88
    iget-object v3, p0, Lpol;->A:Lozm;

    .line 89
    .line 90
    if-eqz v3, :cond_14

    .line 91
    .line 92
    invoke-virtual {p1}, Lojj;->k()Z

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    if-eqz v3, :cond_2

    .line 97
    .line 98
    sget-object v3, Ltoh;->c:Ltoh;

    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_2
    sget-object v3, Ltoh;->a:Ltoh;

    .line 102
    .line 103
    :goto_0
    iget-object v7, p0, Lpol;->a:Lpnj;

    .line 104
    .line 105
    iget-object v8, p0, Lpol;->A:Lozm;

    .line 106
    .line 107
    invoke-direct {p0, v8, v3}, Lpol;->y(Lozm;Ltoh;)Lojj;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    invoke-interface {v7, v3}, Lpnj;->fa(Lojj;)V

    .line 112
    .line 113
    .line 114
    goto/16 :goto_3

    .line 115
    .line 116
    :cond_3
    iget-object v9, p0, Lpol;->u:Lton;

    .line 117
    .line 118
    if-nez v9, :cond_5

    .line 119
    .line 120
    if-eqz v7, :cond_4

    .line 121
    .line 122
    iget-object v3, p0, Lpol;->e:Ltoe;

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :cond_4
    iget-object v3, p0, Lpol;->t:Lpqo;

    .line 126
    .line 127
    :goto_1
    invoke-direct {p0, v3, v6}, Lpol;->A(Lton;Z)V

    .line 128
    .line 129
    .line 130
    goto/16 :goto_3

    .line 131
    .line 132
    :cond_5
    invoke-interface {v9, v3}, Lton;->f(Lqey;)Lozm;

    .line 133
    .line 134
    .line 135
    move-result-object v3

    .line 136
    if-eqz v3, :cond_6

    .line 137
    .line 138
    iget-object v7, p0, Lpol;->u:Lton;

    .line 139
    .line 140
    invoke-direct {p0, v3, v7, v6}, Lpol;->G(Lozm;Lton;Z)V

    .line 141
    .line 142
    .line 143
    goto/16 :goto_3

    .line 144
    .line 145
    :cond_6
    const/16 v3, 0x14

    .line 146
    .line 147
    if-eq v8, v3, :cond_7

    .line 148
    .line 149
    if-ne v8, v5, :cond_9

    .line 150
    .line 151
    move v8, v5

    .line 152
    :cond_7
    iget-object v3, p0, Lpol;->u:Lton;

    .line 153
    .line 154
    iget-object v7, p0, Lpol;->e:Ltoe;

    .line 155
    .line 156
    if-ne v3, v7, :cond_9

    .line 157
    .line 158
    iget-boolean v3, p0, Lpol;->q:Z

    .line 159
    .line 160
    if-eqz v3, :cond_9

    .line 161
    .line 162
    iget-boolean v3, p0, Lpol;->p:Z

    .line 163
    .line 164
    if-nez v3, :cond_8

    .line 165
    .line 166
    invoke-virtual {p0, v6, v6}, Lpol;->v(ZZ)V

    .line 167
    .line 168
    .line 169
    :cond_8
    iget-object v3, p0, Lpol;->t:Lpqo;

    .line 170
    .line 171
    invoke-direct {p0, v3, v6}, Lpol;->A(Lton;Z)V

    .line 172
    .line 173
    .line 174
    goto/16 :goto_3

    .line 175
    .line 176
    :cond_9
    const/16 v3, 0x13

    .line 177
    .line 178
    if-eq v8, v3, :cond_a

    .line 179
    .line 180
    if-ne v8, v4, :cond_12

    .line 181
    .line 182
    :cond_a
    iget-object v7, p0, Lpol;->u:Lton;

    .line 183
    .line 184
    iget-object v9, p0, Lpol;->t:Lpqo;

    .line 185
    .line 186
    iget-object v10, p0, Lpol;->e:Ltoe;

    .line 187
    .line 188
    if-ne v7, v9, :cond_c

    .line 189
    .line 190
    if-ne v8, v3, :cond_b

    .line 191
    .line 192
    move v3, v6

    .line 193
    goto :goto_2

    .line 194
    :cond_b
    move v3, v1

    .line 195
    :goto_2
    invoke-direct {p0, v10, v3}, Lpol;->A(Lton;Z)V

    .line 196
    .line 197
    .line 198
    goto :goto_3

    .line 199
    :cond_c
    if-ne v7, v10, :cond_12

    .line 200
    .line 201
    invoke-virtual {p0, v1, v6}, Lpol;->v(ZZ)V

    .line 202
    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_d
    iget-boolean v3, p0, Lpol;->p:Z

    .line 206
    .line 207
    if-eqz v3, :cond_14

    .line 208
    .line 209
    iget-object v3, p0, Lpol;->t:Lpqo;

    .line 210
    .line 211
    if-eqz v3, :cond_14

    .line 212
    .line 213
    invoke-interface {v3}, Lpqo;->G()V

    .line 214
    .line 215
    .line 216
    goto :goto_3

    .line 217
    :cond_e
    iget-boolean v3, p0, Lpol;->p:Z

    .line 218
    .line 219
    if-eqz v3, :cond_14

    .line 220
    .line 221
    iget-object v3, p0, Lpol;->t:Lpqo;

    .line 222
    .line 223
    if-eqz v3, :cond_14

    .line 224
    .line 225
    invoke-interface {v3}, Lpqo;->H()V

    .line 226
    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_f
    iget-object v3, v0, Lqey;->e:Ljava/lang/Object;

    .line 230
    .line 231
    instance-of v7, v3, Ltoi;

    .line 232
    .line 233
    if-eqz v7, :cond_14

    .line 234
    .line 235
    check-cast v3, Ltoi;

    .line 236
    .line 237
    iget-object v3, v3, Ltoi;->a:Lozm;

    .line 238
    .line 239
    iget v3, v3, Lozm;->l:I

    .line 240
    .line 241
    iget-object v7, p0, Lpol;->e:Ltoe;

    .line 242
    .line 243
    invoke-interface {v7}, Ltoe;->a()I

    .line 244
    .line 245
    .line 246
    move-result v7

    .line 247
    iget-object v8, p0, Lpol;->D:Lqhw;

    .line 248
    .line 249
    if-ge v3, v7, :cond_10

    .line 250
    .line 251
    sget-object v3, Lqit;->k:Lqit;

    .line 252
    .line 253
    new-array v7, v1, [Ljava/lang/Object;

    .line 254
    .line 255
    invoke-interface {v8, v3, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 256
    .line 257
    .line 258
    goto :goto_4

    .line 259
    :cond_10
    sget-object v3, Lqit;->l:Lqit;

    .line 260
    .line 261
    new-array v7, v1, [Ljava/lang/Object;

    .line 262
    .line 263
    invoke-interface {v8, v3, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    goto :goto_4

    .line 267
    :cond_11
    iget-boolean v3, p0, Lpol;->p:Z

    .line 268
    .line 269
    xor-int/2addr v3, v6

    .line 270
    invoke-virtual {p0, v3, v6}, Lpol;->v(ZZ)V

    .line 271
    .line 272
    .line 273
    invoke-virtual {p0}, Lpol;->x()Z

    .line 274
    .line 275
    .line 276
    move-result v3

    .line 277
    invoke-virtual {p0, v3}, Lpol;->w(Z)V

    .line 278
    .line 279
    .line 280
    iget-object v3, p0, Lpol;->D:Lqhw;

    .line 281
    .line 282
    sget-object v7, Lqit;->n:Lqit;

    .line 283
    .line 284
    iget-boolean v8, p0, Lpol;->p:Z

    .line 285
    .line 286
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 287
    .line 288
    .line 289
    move-result-object v8

    .line 290
    new-array v9, v6, [Ljava/lang/Object;

    .line 291
    .line 292
    aput-object v8, v9, v1

    .line 293
    .line 294
    invoke-interface {v3, v7, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 295
    .line 296
    .line 297
    :cond_12
    :goto_3
    move v3, v6

    .line 298
    goto :goto_5

    .line 299
    :cond_13
    iget-boolean v3, p0, Lpol;->p:Z

    .line 300
    .line 301
    if-eqz v3, :cond_14

    .line 302
    .line 303
    iget-object v3, p0, Lpol;->t:Lpqo;

    .line 304
    .line 305
    instance-of v7, v3, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;

    .line 306
    .line 307
    if-eqz v7, :cond_14

    .line 308
    .line 309
    check-cast v3, Lcom/google/android/libraries/inputmethod/keyboard/widget/PageableCandidatesHolderView;

    .line 310
    .line 311
    iget v7, v3, Lcqa;->c:I

    .line 312
    .line 313
    if-lez v7, :cond_14

    .line 314
    .line 315
    invoke-virtual {v3, v1, v1}, Lcqa;->fk(IZ)V

    .line 316
    .line 317
    .line 318
    :cond_14
    :goto_4
    move v3, v1

    .line 319
    :goto_5
    iget-boolean v7, p0, Lpol;->F:Z

    .line 320
    .line 321
    if-nez v7, :cond_16

    .line 322
    .line 323
    iget-object v0, v0, Lqey;->d:Lqex;

    .line 324
    .line 325
    sget-object v7, Lqex;->b:Lqex;

    .line 326
    .line 327
    if-eq v0, v7, :cond_15

    .line 328
    .line 329
    const/16 v0, 0x43

    .line 330
    .line 331
    if-ne v2, v0, :cond_16

    .line 332
    .line 333
    move v2, v0

    .line 334
    :cond_15
    iput-boolean v6, p0, Lpol;->F:Z

    .line 335
    .line 336
    :cond_16
    const/16 v0, -0x272c

    .line 337
    .line 338
    if-ne v2, v0, :cond_17

    .line 339
    .line 340
    iput-boolean v6, p0, Lpol;->G:Z

    .line 341
    .line 342
    goto :goto_6

    .line 343
    :cond_17
    const/16 v0, -0x272d

    .line 344
    .line 345
    if-ne v2, v0, :cond_18

    .line 346
    .line 347
    iput-boolean v1, p0, Lpol;->G:Z

    .line 348
    .line 349
    :cond_18
    :goto_6
    if-nez v3, :cond_1b

    .line 350
    .line 351
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    if-eqz v0, :cond_1c

    .line 356
    .line 357
    iget-boolean v2, p0, Lpol;->K:Z

    .line 358
    .line 359
    if-nez v2, :cond_19

    .line 360
    .line 361
    iget v2, v0, Lqey;->c:I

    .line 362
    .line 363
    if-eq v2, v5, :cond_1c

    .line 364
    .line 365
    if-eq v2, v4, :cond_1c

    .line 366
    .line 367
    :cond_19
    iget-object v2, p0, Lpol;->C:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 368
    .line 369
    iget-object v3, p0, Lpol;->a:Lpnj;

    .line 370
    .line 371
    invoke-interface {v3}, Lpnj;->ex()J

    .line 372
    .line 373
    .line 374
    move-result-wide v4

    .line 375
    invoke-static {v2, v4, v5}, Lppj;->e(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;J)Z

    .line 376
    .line 377
    .line 378
    move-result v2

    .line 379
    if-eqz v2, :cond_1c

    .line 380
    .line 381
    iget-object v2, p0, Lpol;->u:Lton;

    .line 382
    .line 383
    if-eqz v2, :cond_1c

    .line 384
    .line 385
    invoke-interface {v2, v0}, Lton;->f(Lqey;)Lozm;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    if-eqz v0, :cond_1c

    .line 390
    .line 391
    invoke-virtual {p1}, Lojj;->k()Z

    .line 392
    .line 393
    .line 394
    move-result p1

    .line 395
    if-eqz p1, :cond_1a

    .line 396
    .line 397
    sget-object p1, Ltoh;->e:Ltoh;

    .line 398
    .line 399
    goto :goto_7

    .line 400
    :cond_1a
    sget-object p1, Ltoh;->d:Ltoh;

    .line 401
    .line 402
    :goto_7
    invoke-direct {p0, v0, p1}, Lpol;->y(Lozm;Ltoh;)Lojj;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    invoke-interface {v3, p0}, Lpnj;->fa(Lojj;)V

    .line 407
    .line 408
    .line 409
    :cond_1b
    move v1, v6

    .line 410
    :cond_1c
    return v1

    .line 411
    :pswitch_data_0
    .packed-switch 0x13
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method protected k()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected l(Lqgi;Landroid/view/View;)Z
    .locals 5

    .line 1
    const v0, 0x7f0b14cf

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lpol;->l:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxhd;

    .line 18
    .line 19
    const/16 p1, 0x101

    .line 20
    .line 21
    const-string p2, "DualCandidatesViewController.java"

    .line 22
    .line 23
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/impl/DualCandidatesViewController"

    .line 24
    .line 25
    const-string v1, "initTopCandidatesArea"

    .line 26
    .line 27
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p1, "No top candidates holder in the view."

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_0
    const v3, 0x7f0b03af

    .line 40
    .line 41
    .line 42
    invoke-virtual {p2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    iput-object v3, p0, Lpol;->b:Landroid/view/View;

    .line 47
    .line 48
    iput-object p1, p0, Lpol;->B:Lqgi;

    .line 49
    .line 50
    move-object p1, v1

    .line 51
    check-cast p1, Ltoe;

    .line 52
    .line 53
    iput-object p1, p0, Lpol;->e:Ltoe;

    .line 54
    .line 55
    iget-object v3, p0, Lpol;->C:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 56
    .line 57
    iget v4, v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->h:F

    .line 58
    .line 59
    invoke-interface {p1, v4}, Ltoe;->gM(F)V

    .line 60
    .line 61
    .line 62
    iget-object p1, p0, Lpol;->e:Ltoe;

    .line 63
    .line 64
    invoke-interface {p1}, Ltoe;->b()I

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    iput p1, p0, Lpol;->v:I

    .line 69
    .line 70
    iget-object p1, p0, Lpol;->e:Ltoe;

    .line 71
    .line 72
    iget-object v3, v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;->q:[I

    .line 73
    .line 74
    invoke-interface {p1, v3}, Ltoe;->gL([I)V

    .line 75
    .line 76
    .line 77
    const p1, 0x7f0b05aa

    .line 78
    .line 79
    .line 80
    invoke-virtual {p2, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 85
    .line 86
    const/4 v3, 0x1

    .line 87
    if-eqz p1, :cond_1

    .line 88
    .line 89
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 90
    .line 91
    .line 92
    move-result v4

    .line 93
    if-nez v4, :cond_1

    .line 94
    .line 95
    move v4, v3

    .line 96
    goto :goto_0

    .line 97
    :cond_1
    move v4, v2

    .line 98
    :goto_0
    iput-boolean v4, p0, Lpol;->q:Z

    .line 99
    .line 100
    iget-object v4, p0, Lpol;->e:Ltoe;

    .line 101
    .line 102
    invoke-interface {v4, p1}, Ltoe;->K(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 103
    .line 104
    .line 105
    iget-object p1, p0, Lpol;->e:Ltoe;

    .line 106
    .line 107
    new-instance v4, Lpoi;

    .line 108
    .line 109
    invoke-direct {v4, p0, p2}, Lpoi;-><init>(Lpol;Landroid/view/View;)V

    .line 110
    .line 111
    .line 112
    invoke-interface {p1, v4}, Ltoe;->s(Ltoc;)V

    .line 113
    .line 114
    .line 115
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;->g(Landroid/view/View;)Z

    .line 116
    .line 117
    .line 118
    move-result p1

    .line 119
    if-eq v3, p1, :cond_2

    .line 120
    .line 121
    const v0, 0x7f0b03b5

    .line 122
    .line 123
    .line 124
    :cond_2
    iput v0, p0, Lpol;->H:I

    .line 125
    .line 126
    invoke-virtual {p2, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    if-nez p1, :cond_3

    .line 135
    .line 136
    move v2, v3

    .line 137
    :cond_3
    iput-boolean v2, p0, Lpol;->o:Z

    .line 138
    .line 139
    move v2, v3

    .line 140
    :goto_1
    return v2
.end method

.method public final m(Lqgi;)Z
    .locals 4

    .line 1
    sget-object v0, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    sget-object v3, Lqgi;->c:Lqgi;

    .line 8
    .line 9
    if-eq p1, v3, :cond_0

    .line 10
    .line 11
    sget-object v3, Lqgi;->b:Lqgi;

    .line 12
    .line 13
    if-ne p1, v3, :cond_1

    .line 14
    .line 15
    iget-boolean p1, p0, Lpol;->p:Z

    .line 16
    .line 17
    if-eqz p1, :cond_1

    .line 18
    .line 19
    iget-object p0, p0, Lpol;->B:Lqgi;

    .line 20
    .line 21
    if-ne p0, v0, :cond_1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-boolean v0, p0, Lpol;->o:Z

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    iget-object p0, p0, Lpol;->B:Lqgi;

    .line 29
    .line 30
    if-eq p0, p1, :cond_2

    .line 31
    .line 32
    :cond_1
    move v1, v2

    .line 33
    :cond_2
    :goto_0
    return v1
.end method

.method public final n()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lpol;->o:Z

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-direct {p0}, Lpol;->z()Lqgi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-direct {p0, v1}, Lpol;->I(Z)Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    sget-object v3, Lpvy;->a:Lpvy;

    .line 18
    .line 19
    invoke-direct {p0, v0, v3}, Lpol;->E(Lqgi;Lpvy;)V

    .line 20
    .line 21
    .line 22
    iput-boolean v2, p0, Lpol;->o:Z

    .line 23
    .line 24
    :cond_0
    invoke-virtual {p0}, Lpol;->t()V

    .line 25
    .line 26
    .line 27
    :cond_1
    invoke-virtual {p0}, Lpol;->x()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    iget-boolean v0, p0, Lpol;->o:Z

    .line 34
    .line 35
    if-nez v0, :cond_3

    .line 36
    .line 37
    :cond_2
    move v1, v2

    .line 38
    :cond_3
    invoke-virtual {p0, v1}, Lpol;->w(Z)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final synthetic o()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic p()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final q()V
    .locals 5

    .line 1
    iget-object v0, p0, Lpol;->a:Lpnj;

    .line 2
    .line 3
    iget-object v1, p0, Lpol;->C:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 4
    .line 5
    invoke-interface {v0}, Lpnj;->ex()J

    .line 6
    .line 7
    .line 8
    move-result-wide v2

    .line 9
    invoke-static {v1, v2, v3}, Lppj;->e(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;J)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    invoke-direct {p0, v1}, Lpol;->D(Z)V

    .line 14
    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-virtual {p0, v1}, Lpol;->w(Z)V

    .line 18
    .line 19
    .line 20
    iget-object v2, p0, Lpol;->B:Lqgi;

    .line 21
    .line 22
    if-eqz v2, :cond_0

    .line 23
    .line 24
    sget-object v3, Lpvy;->a:Lpvy;

    .line 25
    .line 26
    invoke-direct {p0, v2, v3}, Lpol;->E(Lqgi;Lpvy;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sget-object v2, Lqge;->b:Lqge;

    .line 34
    .line 35
    iget-object v3, p0, Lpol;->B:Lqgi;

    .line 36
    .line 37
    iget v4, p0, Lpol;->H:I

    .line 38
    .line 39
    invoke-interface {v0, v2, v3, v4, p0}, Lpvz;->o(Lqge;Lqgi;ILpvv;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    iput-boolean v1, p0, Lpol;->F:Z

    .line 43
    .line 44
    iget-object p0, p0, Lpol;->j:Lpop;

    .line 45
    .line 46
    if-eqz p0, :cond_1

    .line 47
    .line 48
    invoke-virtual {p0}, Lpop;->d()V

    .line 49
    .line 50
    .line 51
    :cond_1
    return-void
.end method

.method public final synthetic r()V
    .locals 0

    .line 1
    return-void
.end method

.method public final s()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpol;->e:Ltoe;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Ltoe;->a()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-lez v0, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lpol;->F()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final t()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpol;->B:Lqgi;

    .line 2
    .line 3
    sget-object v1, Lqgi;->c:Lqgi;

    .line 4
    .line 5
    if-ne v0, v1, :cond_1

    .line 6
    .line 7
    iget-object v1, p0, Lpol;->j:Lpop;

    .line 8
    .line 9
    if-eqz v1, :cond_1

    .line 10
    .line 11
    iget-boolean p0, p0, Lpol;->o:Z

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x2

    .line 16
    const/4 v0, 0x0

    .line 17
    invoke-virtual {v1, p0, v0}, Lpop;->i(IZ)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {v1}, Lpop;->c()V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    if-eqz v0, :cond_2

    .line 26
    .line 27
    iget-object p0, p0, Lpol;->a:Lpnj;

    .line 28
    .line 29
    invoke-interface {p0, v0}, Lpnj;->gm(Lqgi;)V

    .line 30
    .line 31
    .line 32
    :cond_2
    :goto_0
    return-void
.end method

.method public final u(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpol;->c:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lpol;->n:Landroid/view/View;

    .line 9
    .line 10
    if-eqz p0, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method

.method public final v(ZZ)V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lpol;->p:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_b

    .line 4
    .line 5
    iget-object v0, p0, Lpol;->d:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_b

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object v1, p0, Lpol;->D:Lqhw;

    .line 13
    .line 14
    sget-object v2, Lqit;->m:Lqit;

    .line 15
    .line 16
    new-array v3, v0, [Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iput-boolean p1, p0, Lpol;->p:Z

    .line 22
    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    iget-object v1, p0, Lpol;->s:Landroid/animation/AnimatorSet;

    .line 26
    .line 27
    iget-object v2, p0, Lpol;->r:Landroid/animation/AnimatorSet;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_1
    iget-object v1, p0, Lpol;->r:Landroid/animation/AnimatorSet;

    .line 31
    .line 32
    iget-object v2, p0, Lpol;->s:Landroid/animation/AnimatorSet;

    .line 33
    .line 34
    :goto_0
    if-eqz v1, :cond_2

    .line 35
    .line 36
    invoke-virtual {v1}, Landroid/animation/AnimatorSet;->cancel()V

    .line 37
    .line 38
    .line 39
    :cond_2
    const/4 v1, 0x1

    .line 40
    if-eqz v2, :cond_6

    .line 41
    .line 42
    if-eqz p2, :cond_6

    .line 43
    .line 44
    invoke-static {}, Lskm;->h()Z

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    if-eqz p2, :cond_6

    .line 49
    .line 50
    iget-object p2, p0, Lpol;->d:Landroid/view/View;

    .line 51
    .line 52
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    if-gtz p2, :cond_3

    .line 57
    .line 58
    iget-object v3, p0, Lpol;->d:Landroid/view/View;

    .line 59
    .line 60
    invoke-virtual {v3}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    if-eqz v3, :cond_3

    .line 65
    .line 66
    iget-object p2, p0, Lpol;->d:Landroid/view/View;

    .line 67
    .line 68
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 69
    .line 70
    .line 71
    move-result-object p2

    .line 72
    check-cast p2, Landroid/view/ViewGroup;

    .line 73
    .line 74
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getHeight()I

    .line 75
    .line 76
    .line 77
    move-result p2

    .line 78
    :cond_3
    const/4 v3, 0x0

    .line 79
    const/4 v4, 0x2

    .line 80
    if-eqz p1, :cond_4

    .line 81
    .line 82
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->getChildAnimations()Ljava/util/ArrayList;

    .line 83
    .line 84
    .line 85
    move-result-object v5

    .line 86
    invoke-virtual {v5, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    check-cast v5, Landroid/animation/Animator;

    .line 91
    .line 92
    instance-of v6, v5, Landroid/animation/ObjectAnimator;

    .line 93
    .line 94
    if-eqz v6, :cond_5

    .line 95
    .line 96
    neg-int p2, p2

    .line 97
    check-cast v5, Landroid/animation/ObjectAnimator;

    .line 98
    .line 99
    int-to-float p2, p2

    .line 100
    new-array v4, v4, [F

    .line 101
    .line 102
    aput p2, v4, v0

    .line 103
    .line 104
    aput v3, v4, v1

    .line 105
    .line 106
    invoke-virtual {v5, v4}, Landroid/animation/ObjectAnimator;->setFloatValues([F)V

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_4
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->getChildAnimations()Ljava/util/ArrayList;

    .line 111
    .line 112
    .line 113
    move-result-object v5

    .line 114
    invoke-virtual {v5, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    check-cast v5, Landroid/animation/Animator;

    .line 119
    .line 120
    instance-of v6, v5, Landroid/animation/ObjectAnimator;

    .line 121
    .line 122
    if-eqz v6, :cond_5

    .line 123
    .line 124
    neg-int p2, p2

    .line 125
    check-cast v5, Landroid/animation/ObjectAnimator;

    .line 126
    .line 127
    int-to-float p2, p2

    .line 128
    new-array v4, v4, [F

    .line 129
    .line 130
    aput v3, v4, v0

    .line 131
    .line 132
    aput p2, v4, v1

    .line 133
    .line 134
    invoke-virtual {v5, v4}, Landroid/animation/ObjectAnimator;->setFloatValues([F)V

    .line 135
    .line 136
    .line 137
    :cond_5
    :goto_1
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->start()V

    .line 138
    .line 139
    .line 140
    goto :goto_3

    .line 141
    :cond_6
    iget-object p2, p0, Lpol;->d:Landroid/view/View;

    .line 142
    .line 143
    if-eq v1, p1, :cond_7

    .line 144
    .line 145
    const/16 v2, 0x8

    .line 146
    .line 147
    goto :goto_2

    .line 148
    :cond_7
    move v2, v0

    .line 149
    :goto_2
    invoke-virtual {p2, v2}, Landroid/view/View;->setVisibility(I)V

    .line 150
    .line 151
    .line 152
    if-ne v1, p1, :cond_8

    .line 153
    .line 154
    const/4 v0, 0x4

    .line 155
    :cond_8
    invoke-virtual {p0, v0}, Lpol;->u(I)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {p0}, Lpol;->t()V

    .line 159
    .line 160
    .line 161
    :goto_3
    iget-object p2, p0, Lpol;->B:Lqgi;

    .line 162
    .line 163
    sget-object v0, Lqgi;->a:Lqgi;

    .line 164
    .line 165
    if-ne p2, v0, :cond_9

    .line 166
    .line 167
    iget-object p2, p0, Lpol;->a:Lpnj;

    .line 168
    .line 169
    sget-object v0, Lqgi;->b:Lqgi;

    .line 170
    .line 171
    invoke-interface {p2, v0}, Lpnj;->gm(Lqgi;)V

    .line 172
    .line 173
    .line 174
    :cond_9
    if-nez p1, :cond_a

    .line 175
    .line 176
    iget-object p2, p0, Lpol;->u:Lton;

    .line 177
    .line 178
    iget-object v0, p0, Lpol;->t:Lpqo;

    .line 179
    .line 180
    if-ne p2, v0, :cond_a

    .line 181
    .line 182
    iget-object p2, p0, Lpol;->e:Ltoe;

    .line 183
    .line 184
    invoke-direct {p0, p2, v1}, Lpol;->A(Lton;Z)V

    .line 185
    .line 186
    .line 187
    :cond_a
    iget-object p0, p0, Lpol;->a:Lpnj;

    .line 188
    .line 189
    const-wide/16 v0, 0x200

    .line 190
    .line 191
    invoke-interface {p0, v0, v1, p1}, Lpnj;->eE(JZ)V

    .line 192
    .line 193
    .line 194
    :cond_b
    return-void
.end method

.method protected final w(Z)V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lpol;->q:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lpol;->B:Lqgi;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lqgi;->a:Lqgi;

    .line 10
    .line 11
    :cond_0
    move-object v1, v0

    .line 12
    iget-object v0, p0, Lpol;->a:Lpnj;

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sget-object v4, Lpvy;->a:Lpvy;

    .line 21
    .line 22
    const/4 v5, 0x0

    .line 23
    const/4 v6, 0x0

    .line 24
    const v2, 0x7f0b05aa

    .line 25
    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    invoke-interface/range {v0 .. v6}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_2

    .line 33
    .line 34
    const/4 p1, 0x1

    .line 35
    iput-boolean p1, p0, Lpol;->q:Z

    .line 36
    .line 37
    iget-boolean p1, p0, Lpol;->o:Z

    .line 38
    .line 39
    if-eqz p1, :cond_2

    .line 40
    .line 41
    iget-object p0, p0, Lpol;->e:Ltoe;

    .line 42
    .line 43
    if-eqz p0, :cond_2

    .line 44
    .line 45
    invoke-interface {p0}, Ltoe;->H()V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    invoke-interface {v0}, Lpnj;->eO()Lpvz;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    const/4 v4, 0x1

    .line 54
    const/4 v5, 0x0

    .line 55
    const v2, 0x7f0b05aa

    .line 56
    .line 57
    .line 58
    const/4 v3, 0x0

    .line 59
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_2

    .line 64
    .line 65
    const/4 p1, 0x0

    .line 66
    invoke-virtual {p0, p1, p1}, Lpol;->v(ZZ)V

    .line 67
    .line 68
    .line 69
    iput-boolean p1, p0, Lpol;->q:Z

    .line 70
    .line 71
    :cond_2
    :goto_0
    return-void
.end method

.method protected final x()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpol;->t:Lpqo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lpqo;->a()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-gtz v0, :cond_1

    .line 10
    .line 11
    :cond_0
    iget-boolean v0, p0, Lpol;->p:Z

    .line 12
    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Lpol;->k()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_1

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method
