.class public final Lpbl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Handler$Callback;
.implements Ljava/lang/AutoCloseable;
.implements Lpac;


# instance fields
.field private a:J

.field private b:J

.field private final c:Landroid/os/HandlerThread;

.field private final d:Landroid/os/Handler;

.field private final e:Lqhw;

.field private f:Lozy;

.field private final g:Lpac;

.field private h:I

.field private i:I

.field private j:I

.field private k:Lpbd;

.field private l:Landroid/os/Message;

.field private m:Z

.field private final n:Lpau;


# direct methods
.method public constructor <init>(Lpau;Lqhw;Lpac;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/HandlerThread;

    .line 5
    .line 6
    const-string v1, "AsyncIme"

    .line 7
    .line 8
    invoke-direct {v0, v1}, Landroid/os/HandlerThread;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lpbl;->c:Landroid/os/HandlerThread;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/os/HandlerThread;->start()V

    .line 14
    .line 15
    .line 16
    new-instance v1, Landroid/os/Handler;

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-direct {v1, v0, p0}, Landroid/os/Handler;-><init>(Landroid/os/Looper;Landroid/os/Handler$Callback;)V

    .line 23
    .line 24
    .line 25
    iput-object v1, p0, Lpbl;->d:Landroid/os/Handler;

    .line 26
    .line 27
    iput-object p1, p0, Lpbl;->n:Lpau;

    .line 28
    .line 29
    iput-object p2, p0, Lpbl;->e:Lqhw;

    .line 30
    .line 31
    iput-object p3, p0, Lpbl;->g:Lpac;

    .line 32
    .line 33
    const/4 p1, 0x0

    .line 34
    const/4 p2, 0x0

    .line 35
    const/4 p3, 0x1

    .line 36
    invoke-virtual {p0, p3, p1, p2}, Lpbl;->w(IILjava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method

.method private final A()V
    .locals 5

    .line 1
    iget-object v0, p0, Lpbl;->k:Lpbd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lpbd;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lpbl;->n:Lpau;

    .line 12
    .line 13
    iget v1, p0, Lpbl;->h:I

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    iget-object v3, p0, Lpbl;->k:Lpbd;

    .line 17
    .line 18
    const/16 v4, 0x64

    .line 19
    .line 20
    invoke-virtual {v0, v4, v1, v2, v3}, Lpau;->b(IIILjava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    const/4 v0, 0x0

    .line 24
    iput-object v0, p0, Lpbl;->k:Lpbd;

    .line 25
    .line 26
    return-void
.end method

.method static p(Landroid/os/Message;)V
    .locals 1

    .line 1
    iget-object p0, p0, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 2
    .line 3
    instance-of v0, p0, Lnil;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lnil;

    .line 8
    .line 9
    invoke-interface {p0}, Lnil;->e()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final y(IIILjava/lang/Object;)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpbl;->m:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lpbl;->n:Lpau;

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2, p3, p4}, Lpau;->b(IIILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    goto :goto_2

    .line 11
    :cond_0
    iget-object v0, p0, Lpbl;->k:Lpbd;

    .line 12
    .line 13
    if-nez v0, :cond_2

    .line 14
    .line 15
    sget-object v0, Lpbd;->a:Lbmv;

    .line 16
    .line 17
    invoke-interface {v0}, Lbmv;->a()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lpbd;

    .line 22
    .line 23
    if-nez v0, :cond_1

    .line 24
    .line 25
    new-instance v0, Lpbd;

    .line 26
    .line 27
    invoke-direct {v0}, Lpbd;-><init>()V

    .line 28
    .line 29
    .line 30
    :cond_1
    iput-object v0, p0, Lpbl;->k:Lpbd;

    .line 31
    .line 32
    :cond_2
    const/16 v1, 0x66

    .line 33
    .line 34
    if-eq p1, v1, :cond_3

    .line 35
    .line 36
    const/16 v1, 0x68

    .line 37
    .line 38
    if-ne p1, v1, :cond_5

    .line 39
    .line 40
    move p1, v1

    .line 41
    :cond_3
    invoke-virtual {v0}, Lpbd;->size()I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    const/4 v2, 0x0

    .line 46
    :goto_0
    if-ge v2, v1, :cond_5

    .line 47
    .line 48
    invoke-virtual {v0, v2}, Lpbd;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    check-cast v3, Landroid/os/Message;

    .line 53
    .line 54
    iget v4, v3, Landroid/os/Message;->what:I

    .line 55
    .line 56
    if-ne v4, p1, :cond_4

    .line 57
    .line 58
    invoke-virtual {v0, v2}, Lpbd;->remove(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v3}, Landroid/os/Message;->recycle()V

    .line 62
    .line 63
    .line 64
    add-int/lit8 v1, v1, -0x1

    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_4
    add-int/lit8 v2, v2, 0x1

    .line 68
    .line 69
    :goto_1
    goto :goto_0

    .line 70
    :cond_5
    iget-object p0, p0, Lpbl;->k:Lpbd;

    .line 71
    .line 72
    const/4 v0, 0x0

    .line 73
    invoke-static {v0, p1, p2, p3, p4}, Landroid/os/Message;->obtain(Landroid/os/Handler;IIILjava/lang/Object;)Landroid/os/Message;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    invoke-virtual {p0, p1}, Lpbd;->add(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    :goto_2
    return-void
.end method


# virtual methods
.method public final synthetic G(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic H(Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-interface {p0, p1, v0}, Lozz;->e(Ljava/lang/CharSequence;I)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final I()V
    .locals 4

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/16 v3, 0x74

    .line 6
    .line 7
    invoke-direct {p0, v3, v0, v1, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final J()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpbl;->g:Lpac;

    .line 2
    .line 3
    invoke-interface {p0}, Lpac;->J()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic K(IILjava/lang/CharSequence;Z)V
    .locals 6

    .line 1
    const/4 v5, 0x0

    .line 2
    move-object v0, p0

    .line 3
    move v1, p1

    .line 4
    move v2, p2

    .line 5
    move-object v3, p3

    .line 6
    move v4, p4

    .line 7
    invoke-interface/range {v0 .. v5}, Lozz;->r(IILjava/lang/CharSequence;ZZ)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final L(Ljava/lang/String;)V
    .locals 3

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0x76

    .line 5
    .line 6
    invoke-direct {p0, v2, v0, v1, p1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic M(Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-interface {p0, p1, v0}, Lozz;->u(Ljava/lang/CharSequence;I)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final N(Ljava/util/List;)V
    .locals 3

    .line 1
    iget v0, p0, Lpbl;->j:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lpbl;->j:I

    .line 6
    .line 7
    const/16 v1, 0x68

    .line 8
    .line 9
    iget v2, p0, Lpbl;->h:I

    .line 10
    .line 11
    invoke-direct {p0, v1, v2, v0, p1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final O(Lqgf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpbl;->g:Lpac;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lpac;->O(Lqgf;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final P(Lpgc;)Lpfg;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final Q()Lxaf;
    .locals 0

    .line 1
    iget-object p0, p0, Lpbl;->g:Lpac;

    .line 2
    .line 3
    invoke-interface {p0}, Lpac;->Q()Lxaf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final R()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lpbl;->e:Lqhw;

    .line 2
    .line 3
    return-object p0
.end method

.method public final a(Ljava/util/List;Lozm;Z)V
    .locals 3

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    iget v1, p0, Lpbl;->i:I

    .line 4
    .line 5
    sget-object v2, Lpax;->a:Lbmv;

    .line 6
    .line 7
    invoke-interface {v2}, Lbmv;->a()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lpax;

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    new-instance v2, Lpax;

    .line 16
    .line 17
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    :cond_0
    iput-object p1, v2, Lpax;->b:Ljava/util/List;

    .line 21
    .line 22
    iput-object p2, v2, Lpax;->c:Lozm;

    .line 23
    .line 24
    iput-boolean p3, v2, Lpax;->d:Z

    .line 25
    .line 26
    const/16 p1, 0x67

    .line 27
    .line 28
    invoke-direct {p0, p1, v0, v1, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/16 v3, 0x70

    .line 6
    .line 7
    invoke-direct {p0, v3, v0, v1, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final close()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpbl;->s()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x2

    .line 7
    invoke-virtual {p0, v2, v0, v1}, Lpbl;->w(IILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final d(Ljava/lang/CharSequence;I)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {p1, p2}, Lpaz;->a(Ljava/lang/CharSequence;I)Lpaz;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    const/16 p2, 0x7a

    .line 9
    .line 10
    invoke-direct {p0, p2, v0, v1, p1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final dB()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lpbl;->g:Lpac;

    .line 2
    .line 3
    invoke-interface {p0}, Lpac;->dB()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e(Ljava/lang/CharSequence;I)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {p1, p2}, Lpaz;->a(Ljava/lang/CharSequence;I)Lpaz;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    const/16 p2, 0x6a

    .line 9
    .line 10
    invoke-direct {p0, p2, v0, v1, p1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final f()V
    .locals 4

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/16 v3, 0x78

    .line 6
    .line 7
    invoke-direct {p0, v3, v0, v1, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final g(II)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    const/16 v1, 0x77

    .line 8
    .line 9
    invoke-direct {p0, v1, v0, p1, p2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final gq(III)Lpgo;
    .locals 7

    .line 1
    iget v3, p0, Lpbl;->h:I

    .line 2
    .line 3
    new-instance v0, Lpat;

    .line 4
    .line 5
    iget-object v1, p0, Lpbl;->n:Lpau;

    .line 6
    .line 7
    iget-object p0, v1, Lpau;->a:Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;

    .line 8
    .line 9
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;->b:Lpav;

    .line 10
    .line 11
    move v4, p1

    .line 12
    move v5, p2

    .line 13
    move v6, p3

    .line 14
    invoke-direct/range {v0 .. v6}, Lpat;-><init>(Lpau;Landroid/os/Handler;IIII)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lnqe;->a()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lpgo;

    .line 22
    .line 23
    invoke-static {p0}, Lpgo;->j(Lpgo;)Lpgo;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final gr(JZ)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    sget-object v1, Lpay;->a:Lbmv;

    .line 4
    .line 5
    invoke-interface {v1}, Lbmv;->a()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lpay;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    new-instance v1, Lpay;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iput-wide p1, v1, Lpay;->b:J

    .line 19
    .line 20
    iput-boolean p3, v1, Lpay;->c:Z

    .line 21
    .line 22
    const/16 p1, 0x6c

    .line 23
    .line 24
    const/4 p2, 0x0

    .line 25
    invoke-direct {p0, p1, v0, p2, v1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final gs(Landroid/view/inputmethod/CompletionInfo;)V
    .locals 3

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0x75

    .line 5
    .line 6
    invoke-direct {p0, v2, v0, v1, p1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic gt(Lozm;Z)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final gu(I)Ljava/lang/CharSequence;
    .locals 3

    .line 1
    invoke-direct {p0}, Lpbl;->A()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lpbl;->h:I

    .line 5
    .line 6
    new-instance v1, Lpar;

    .line 7
    .line 8
    iget-object p0, p0, Lpbl;->n:Lpau;

    .line 9
    .line 10
    iget-object v2, p0, Lpau;->a:Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;

    .line 11
    .line 12
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;->b:Lpav;

    .line 13
    .line 14
    invoke-direct {v1, p0, v2, v0, p1}, Lpar;-><init>(Lpau;Landroid/os/Handler;II)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1}, Lnqe;->a()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Ljava/lang/CharSequence;

    .line 22
    .line 23
    if-nez p0, :cond_0

    .line 24
    .line 25
    const-string p0, ""

    .line 26
    .line 27
    :cond_0
    return-object p0
.end method

.method public final gv(I)Ljava/lang/CharSequence;
    .locals 3

    .line 1
    invoke-direct {p0}, Lpbl;->A()V

    .line 2
    .line 3
    .line 4
    iget v0, p0, Lpbl;->h:I

    .line 5
    .line 6
    new-instance v1, Lpas;

    .line 7
    .line 8
    iget-object p0, p0, Lpbl;->n:Lpau;

    .line 9
    .line 10
    iget-object v2, p0, Lpau;->a:Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;

    .line 11
    .line 12
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;->b:Lpav;

    .line 13
    .line 14
    invoke-direct {v1, p0, v2, v0, p1}, Lpas;-><init>(Lpau;Landroid/os/Handler;II)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1}, Lnqe;->a()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Ljava/lang/CharSequence;

    .line 22
    .line 23
    if-nez p0, :cond_0

    .line 24
    .line 25
    const-string p0, ""

    .line 26
    .line 27
    :cond_0
    return-object p0
.end method

.method public final h(Lojj;)V
    .locals 3

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0x69

    .line 5
    .line 6
    invoke-direct {p0, v2, v0, v1, p1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final handleMessage(Landroid/os/Message;)Z
    .locals 10

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lpbl;->l:Landroid/os/Message;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-ne v0, p1, :cond_0

    .line 6
    .line 7
    iput-object v1, p0, Lpbl;->l:Landroid/os/Message;

    .line 8
    .line 9
    :cond_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 10
    iget v0, p1, Landroid/os/Message;->what:I

    .line 11
    .line 12
    const/4 v2, -0x1

    .line 13
    const/4 v3, 0x0

    .line 14
    if-eq v0, v2, :cond_1

    .line 15
    .line 16
    iget v0, p1, Landroid/os/Message;->what:I

    .line 17
    .line 18
    const/4 v2, -0x2

    .line 19
    if-ne v0, v2, :cond_5

    .line 20
    .line 21
    :cond_1
    const/4 v0, 0x1

    .line 22
    iput-boolean v0, p0, Lpbl;->m:Z

    .line 23
    .line 24
    iget v2, p1, Landroid/os/Message;->arg2:I

    .line 25
    .line 26
    iput v2, p0, Lpbl;->h:I

    .line 27
    .line 28
    const-wide/16 v4, 0x0

    .line 29
    .line 30
    iput-wide v4, p0, Lpbl;->a:J

    .line 31
    .line 32
    iget v2, p1, Landroid/os/Message;->arg1:I

    .line 33
    .line 34
    const/16 v4, 0x79

    .line 35
    .line 36
    if-eq v2, v4, :cond_2

    .line 37
    .line 38
    packed-switch v2, :pswitch_data_0

    .line 39
    .line 40
    .line 41
    goto/16 :goto_0

    .line 42
    .line 43
    :pswitch_0
    iget-object v2, p0, Lpbl;->f:Lozy;

    .line 44
    .line 45
    if-eqz v2, :cond_3

    .line 46
    .line 47
    iget-object v4, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v4, Ljava/lang/Boolean;

    .line 50
    .line 51
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    invoke-interface {v2, v4}, Lozy;->fP(Z)V

    .line 56
    .line 57
    .line 58
    goto/16 :goto_0

    .line 59
    .line 60
    :pswitch_1
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v2, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 69
    .line 70
    if-eqz v4, :cond_3

    .line 71
    .line 72
    invoke-interface {v4, v2}, Lozy;->fM(Z)V

    .line 73
    .line 74
    .line 75
    goto/16 :goto_0

    .line 76
    .line 77
    :pswitch_2
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 78
    .line 79
    check-cast v2, Lqec;

    .line 80
    .line 81
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 82
    .line 83
    if-eqz v4, :cond_3

    .line 84
    .line 85
    invoke-interface {v4, v2}, Lozy;->fL(Lqec;)V

    .line 86
    .line 87
    .line 88
    goto/16 :goto_0

    .line 89
    .line 90
    :pswitch_3
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v2, [Landroid/view/inputmethod/CompletionInfo;

    .line 93
    .line 94
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 95
    .line 96
    if-eqz v4, :cond_3

    .line 97
    .line 98
    invoke-interface {v4, v2}, Lozy;->fO([Landroid/view/inputmethod/CompletionInfo;)V

    .line 99
    .line 100
    .line 101
    goto/16 :goto_0

    .line 102
    .line 103
    :pswitch_4
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 104
    .line 105
    check-cast v2, Lqge;

    .line 106
    .line 107
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 108
    .line 109
    if-eqz v4, :cond_3

    .line 110
    .line 111
    invoke-interface {v4, v2}, Lozy;->fQ(Lqge;)V

    .line 112
    .line 113
    .line 114
    goto/16 :goto_0

    .line 115
    .line 116
    :pswitch_5
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast v2, Lozm;

    .line 119
    .line 120
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 121
    .line 122
    if-eqz v4, :cond_3

    .line 123
    .line 124
    invoke-interface {v4, v2}, Lozy;->fJ(Lozm;)V

    .line 125
    .line 126
    .line 127
    goto/16 :goto_0

    .line 128
    .line 129
    :pswitch_6
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast v2, Lpbc;

    .line 132
    .line 133
    iget-wide v4, v2, Lpbc;->b:J

    .line 134
    .line 135
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast v2, Lpbc;

    .line 138
    .line 139
    iget-wide v6, v2, Lpbc;->c:J

    .line 140
    .line 141
    iget-object v2, p0, Lpbl;->f:Lozy;

    .line 142
    .line 143
    if-eqz v2, :cond_3

    .line 144
    .line 145
    invoke-interface {v2, v4, v5, v6, v7}, Lozy;->fR(JJ)V

    .line 146
    .line 147
    .line 148
    goto/16 :goto_0

    .line 149
    .line 150
    :pswitch_7
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast v2, Lpbh;

    .line 153
    .line 154
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 155
    .line 156
    if-eqz v4, :cond_3

    .line 157
    .line 158
    iget-object v5, v2, Lpbh;->b:Lpgc;

    .line 159
    .line 160
    iget v6, v2, Lpbh;->c:I

    .line 161
    .line 162
    iget v7, v2, Lpbh;->d:I

    .line 163
    .line 164
    iget v8, v2, Lpbh;->e:I

    .line 165
    .line 166
    const/4 v9, 0x0

    .line 167
    invoke-interface/range {v4 .. v9}, Lozy;->fS(Lpgc;IIII)V

    .line 168
    .line 169
    .line 170
    goto/16 :goto_0

    .line 171
    .line 172
    :pswitch_8
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast v2, Lpbg;

    .line 175
    .line 176
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 177
    .line 178
    if-eqz v4, :cond_3

    .line 179
    .line 180
    iget v5, v2, Lpbg;->b:I

    .line 181
    .line 182
    iget v6, p0, Lpbl;->i:I

    .line 183
    .line 184
    if-ne v5, v6, :cond_3

    .line 185
    .line 186
    iget-object v5, v2, Lpbg;->a:Lozm;

    .line 187
    .line 188
    iget-boolean v2, v2, Lpbg;->c:Z

    .line 189
    .line 190
    invoke-interface {v4, v5, v2}, Lozy;->t(Lozm;Z)V

    .line 191
    .line 192
    .line 193
    goto/16 :goto_0

    .line 194
    .line 195
    :pswitch_9
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v2, Lpbg;

    .line 198
    .line 199
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 200
    .line 201
    if-eqz v4, :cond_3

    .line 202
    .line 203
    iget v5, v2, Lpbg;->b:I

    .line 204
    .line 205
    iget v6, p0, Lpbl;->j:I

    .line 206
    .line 207
    if-ne v5, v6, :cond_3

    .line 208
    .line 209
    iget-object v5, v2, Lpbg;->a:Lozm;

    .line 210
    .line 211
    iget-boolean v2, v2, Lpbg;->c:Z

    .line 212
    .line 213
    invoke-interface {v4, v5, v2}, Lozy;->s(Lozm;Z)V

    .line 214
    .line 215
    .line 216
    goto/16 :goto_0

    .line 217
    .line 218
    :pswitch_a
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v2, Lpba;

    .line 221
    .line 222
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 223
    .line 224
    if-eqz v4, :cond_3

    .line 225
    .line 226
    iget v5, v2, Lpba;->c:I

    .line 227
    .line 228
    iget v6, p0, Lpbl;->i:I

    .line 229
    .line 230
    if-ne v5, v6, :cond_3

    .line 231
    .line 232
    iget v2, v2, Lpba;->b:I

    .line 233
    .line 234
    invoke-interface {v4, v2, v3}, Lozy;->l(IZ)V

    .line 235
    .line 236
    .line 237
    goto/16 :goto_0

    .line 238
    .line 239
    :pswitch_b
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 240
    .line 241
    check-cast v2, Lpbb;

    .line 242
    .line 243
    iget-object v4, v2, Lpbb;->a:Lojj;

    .line 244
    .line 245
    iget-wide v5, v4, Lojj;->j:J

    .line 246
    .line 247
    iput-wide v5, p0, Lpbl;->a:J

    .line 248
    .line 249
    iget-wide v5, v2, Lpbb;->b:J

    .line 250
    .line 251
    iput-wide v5, p0, Lpbl;->b:J

    .line 252
    .line 253
    iget-object v2, p0, Lpbl;->f:Lozy;

    .line 254
    .line 255
    if-eqz v2, :cond_3

    .line 256
    .line 257
    invoke-interface {v2, v4}, Lozy;->p(Lojj;)Z

    .line 258
    .line 259
    .line 260
    move-result v2

    .line 261
    if-nez v2, :cond_3

    .line 262
    .line 263
    const/16 v2, -0x27b9

    .line 264
    .line 265
    invoke-static {v2, v4}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 266
    .line 267
    .line 268
    move-result-object v2

    .line 269
    invoke-virtual {p0, v2}, Lpbl;->h(Lojj;)V

    .line 270
    .line 271
    .line 272
    goto :goto_0

    .line 273
    :pswitch_c
    iget-object v2, p0, Lpbl;->f:Lozy;

    .line 274
    .line 275
    if-eqz v2, :cond_3

    .line 276
    .line 277
    invoke-interface {v2}, Lozy;->a()V

    .line 278
    .line 279
    .line 280
    goto :goto_0

    .line 281
    :pswitch_d
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 282
    .line 283
    check-cast v2, Lojj;

    .line 284
    .line 285
    iget-object v4, p0, Lpbl;->f:Lozy;

    .line 286
    .line 287
    if-eqz v4, :cond_3

    .line 288
    .line 289
    invoke-interface {v4, v2}, Lozy;->b(Lojj;)V

    .line 290
    .line 291
    .line 292
    goto :goto_0

    .line 293
    :pswitch_e
    iget-object v2, p0, Lpbl;->f:Lozy;

    .line 294
    .line 295
    if-eqz v2, :cond_3

    .line 296
    .line 297
    invoke-interface {v2}, Lozy;->fN()V

    .line 298
    .line 299
    .line 300
    goto :goto_0

    .line 301
    :pswitch_f
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast v2, Lpaw;

    .line 304
    .line 305
    iget-object v4, v2, Lpaw;->a:Landroid/view/inputmethod/EditorInfo;

    .line 306
    .line 307
    iget-boolean v5, v2, Lpaw;->b:Z

    .line 308
    .line 309
    iget-object v2, v2, Lpaw;->c:Lqge;

    .line 310
    .line 311
    iget-object v6, p0, Lpbl;->f:Lozy;

    .line 312
    .line 313
    if-eqz v6, :cond_3

    .line 314
    .line 315
    invoke-interface {v6, v4, v5, v2}, Lozy;->fK(Landroid/view/inputmethod/EditorInfo;ZLqge;)V

    .line 316
    .line 317
    .line 318
    goto :goto_0

    .line 319
    :pswitch_10
    :try_start_1
    iget-object p1, p0, Lpbl;->f:Lozy;

    .line 320
    .line 321
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 322
    .line 323
    .line 324
    iget-object p1, p0, Lpbl;->n:Lpau;

    .line 325
    .line 326
    iget-object p1, p1, Lpau;->a:Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;

    .line 327
    .line 328
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;->z()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 329
    .line 330
    .line 331
    :try_start_2
    iput-object v1, p0, Lpbl;->f:Lozy;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 332
    .line 333
    iget-object p0, p0, Lpbl;->c:Landroid/os/HandlerThread;

    .line 334
    .line 335
    invoke-virtual {p0}, Landroid/os/HandlerThread;->quit()Z

    .line 336
    .line 337
    .line 338
    goto :goto_2

    .line 339
    :catchall_0
    move-exception v0

    .line 340
    move-object p1, v0

    .line 341
    :try_start_3
    iput-object v1, p0, Lpbl;->f:Lozy;

    .line 342
    .line 343
    throw p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 344
    :catchall_1
    move-exception v0

    .line 345
    move-object p1, v0

    .line 346
    iget-object p0, p0, Lpbl;->c:Landroid/os/HandlerThread;

    .line 347
    .line 348
    invoke-virtual {p0}, Landroid/os/HandlerThread;->quit()Z

    .line 349
    .line 350
    .line 351
    throw p1

    .line 352
    :pswitch_11
    iget-object v2, p0, Lpbl;->n:Lpau;

    .line 353
    .line 354
    invoke-virtual {v2, p0}, Lpau;->a(Lpac;)Lozy;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    iput-object v2, p0, Lpbl;->f:Lozy;

    .line 359
    .line 360
    goto :goto_0

    .line 361
    :cond_2
    iget-object v2, p1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 362
    .line 363
    check-cast v2, Ljava/lang/Runnable;

    .line 364
    .line 365
    iget v5, p0, Lpbl;->h:I

    .line 366
    .line 367
    invoke-direct {p0, v4, v5, v3, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 368
    .line 369
    .line 370
    :cond_3
    :goto_0
    invoke-static {p1}, Lpbl;->p(Landroid/os/Message;)V

    .line 371
    .line 372
    .line 373
    iget-object p1, p0, Lpbl;->k:Lpbd;

    .line 374
    .line 375
    const/16 v2, 0x6d

    .line 376
    .line 377
    if-eqz p1, :cond_4

    .line 378
    .line 379
    invoke-virtual {p1}, Lpbd;->isEmpty()Z

    .line 380
    .line 381
    .line 382
    move-result p1

    .line 383
    if-nez p1, :cond_4

    .line 384
    .line 385
    iget p1, p0, Lpbl;->h:I

    .line 386
    .line 387
    invoke-direct {p0, v2, p1, v3, v1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    invoke-direct {p0}, Lpbl;->A()V

    .line 391
    .line 392
    .line 393
    goto :goto_1

    .line 394
    :cond_4
    iget-object p1, p0, Lpbl;->n:Lpau;

    .line 395
    .line 396
    iget v4, p0, Lpbl;->h:I

    .line 397
    .line 398
    invoke-virtual {p1, v2, v4, v3, v1}, Lpau;->b(IIILjava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    :goto_1
    iput-boolean v3, p0, Lpbl;->m:Z

    .line 402
    .line 403
    :goto_2
    move v3, v0

    .line 404
    :cond_5
    return v3

    .line 405
    :goto_3
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 406
    throw p1

    .line 407
    :catchall_2
    move-exception v0

    .line 408
    move-object p1, v0

    .line 409
    goto :goto_3

    .line 410
    nop

    .line 411
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final i()V
    .locals 4

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/16 v3, 0x71

    .line 6
    .line 7
    invoke-direct {p0, v3, v0, v1, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final j()V
    .locals 4

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/16 v3, 0x6e

    .line 6
    .line 7
    invoke-direct {p0, v3, v0, v1, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final n(II)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    sget-object v1, Lpbe;->a:Lbmv;

    .line 4
    .line 5
    invoke-interface {v1}, Lbmv;->a()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lpbe;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    new-instance v1, Lpbe;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iput p1, v1, Lpbe;->b:I

    .line 19
    .line 20
    iput p2, v1, Lpbe;->c:I

    .line 21
    .line 22
    const/16 p1, 0x73

    .line 23
    .line 24
    const/4 p2, 0x0

    .line 25
    invoke-direct {p0, p1, v0, p2, v1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final r(IILjava/lang/CharSequence;ZZ)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    sget-object v1, Lpbf;->a:Lbmv;

    .line 4
    .line 5
    invoke-interface {v1}, Lbmv;->a()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lpbf;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    new-instance v1, Lpbf;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iput p1, v1, Lpbf;->b:I

    .line 19
    .line 20
    iput p2, v1, Lpbf;->c:I

    .line 21
    .line 22
    iput-object p3, v1, Lpbf;->d:Ljava/lang/CharSequence;

    .line 23
    .line 24
    iput-boolean p4, v1, Lpbf;->e:Z

    .line 25
    .line 26
    iput-boolean p5, v1, Lpbf;->f:Z

    .line 27
    .line 28
    const/16 p1, 0x6b

    .line 29
    .line 30
    const/4 p2, 0x0

    .line 31
    invoke-direct {p0, p1, v0, p2, v1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final declared-synchronized s()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Lpbl;->l:Landroid/os/Message;

    .line 4
    .line 5
    iget-object v0, p0, Lpbl;->d:Landroid/os/Handler;

    .line 6
    .line 7
    const/4 v1, -0x2

    .line 8
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeMessages(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    monitor-exit p0

    .line 12
    return-void

    .line 13
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    throw v0

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    goto :goto_0
.end method

.method public final t(IILjava/lang/CharSequence;)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    sget-object v1, Lpbi;->a:Lbmv;

    .line 4
    .line 5
    invoke-interface {v1}, Lbmv;->a()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lpbi;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    new-instance v1, Lpbi;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iput p1, v1, Lpbi;->b:I

    .line 19
    .line 20
    iput p2, v1, Lpbi;->c:I

    .line 21
    .line 22
    iput-object p3, v1, Lpbi;->d:Ljava/lang/CharSequence;

    .line 23
    .line 24
    const/16 p1, 0x6f

    .line 25
    .line 26
    const/4 p2, 0x0

    .line 27
    invoke-direct {p0, p1, v0, p2, v1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final u(Ljava/lang/CharSequence;I)V
    .locals 2

    .line 1
    const/16 v0, 0x65

    .line 2
    .line 3
    iget v1, p0, Lpbl;->h:I

    .line 4
    .line 5
    invoke-direct {p0, v0, v1, p2, p1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final synthetic v(Ljava/lang/CharSequence;ILjava/lang/Object;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2}, Lozz;->u(Ljava/lang/CharSequence;I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final declared-synchronized w(IILjava/lang/Object;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x7

    .line 3
    if-ne p1, v0, :cond_2

    .line 4
    .line 5
    :try_start_0
    iget-object p1, p0, Lpbl;->l:Landroid/os/Message;

    .line 6
    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    iget p1, p1, Landroid/os/Message;->arg1:I

    .line 10
    .line 11
    if-ne p1, v0, :cond_1

    .line 12
    .line 13
    instance-of p1, p3, Lpbb;

    .line 14
    .line 15
    if-eqz p1, :cond_1

    .line 16
    .line 17
    move-object p1, p3

    .line 18
    check-cast p1, Lpbb;

    .line 19
    .line 20
    iget-object v1, p0, Lpbl;->n:Lpau;

    .line 21
    .line 22
    iget-object v2, p1, Lpbb;->a:Lojj;

    .line 23
    .line 24
    iget-object v1, v1, Lpau;->a:Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;

    .line 25
    .line 26
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/ime/async/AbstractAsyncIme;->B()Lcom/google/android/libraries/inputmethod/ime/processor/ProcessorBasedIme;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    iget-object v1, v2, Lojj;->b:[Lqey;

    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    aget-object v1, v1, v2

    .line 36
    .line 37
    iget v1, v1, Lqey;->c:I

    .line 38
    .line 39
    const/16 v2, -0x272c

    .line 40
    .line 41
    if-ne v1, v2, :cond_1

    .line 42
    .line 43
    iget-object p3, p0, Lpbl;->l:Landroid/os/Message;

    .line 44
    .line 45
    iput p2, p3, Landroid/os/Message;->arg2:I

    .line 46
    .line 47
    iget-object p2, p0, Lpbl;->l:Landroid/os/Message;

    .line 48
    .line 49
    iget-object p2, p2, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p2, Lpbb;

    .line 52
    .line 53
    iget-wide v0, p2, Lpbb;->b:J

    .line 54
    .line 55
    const-wide/16 v2, 0x0

    .line 56
    .line 57
    cmp-long p3, v0, v2

    .line 58
    .line 59
    if-gtz p3, :cond_0

    .line 60
    .line 61
    iget-object p2, p2, Lpbb;->a:Lojj;

    .line 62
    .line 63
    iget-wide v0, p2, Lojj;->j:J

    .line 64
    .line 65
    :cond_0
    iput-wide v0, p1, Lpbb;->b:J

    .line 66
    .line 67
    iget-object p2, p0, Lpbl;->l:Landroid/os/Message;

    .line 68
    .line 69
    iput-object p1, p2, Landroid/os/Message;->obj:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 70
    .line 71
    monitor-exit p0

    .line 72
    goto :goto_1

    .line 73
    :cond_1
    move p1, v0

    .line 74
    :cond_2
    :try_start_1
    iget-object v0, p0, Lpbl;->d:Landroid/os/Handler;

    .line 75
    .line 76
    const/4 v1, 0x1

    .line 77
    if-eq p1, v1, :cond_3

    .line 78
    .line 79
    const/4 v1, 0x2

    .line 80
    if-eq p1, v1, :cond_3

    .line 81
    .line 82
    const/4 v1, 0x3

    .line 83
    if-eq p1, v1, :cond_3

    .line 84
    .line 85
    const/4 v1, 0x4

    .line 86
    if-eq p1, v1, :cond_3

    .line 87
    .line 88
    const/4 v1, -0x2

    .line 89
    goto :goto_0

    .line 90
    :cond_3
    const/4 v1, -0x1

    .line 91
    :goto_0
    invoke-virtual {v0, v1, p1, p2, p3}, Landroid/os/Handler;->obtainMessage(IIILjava/lang/Object;)Landroid/os/Message;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    iput-object p1, p0, Lpbl;->l:Landroid/os/Message;

    .line 96
    .line 97
    invoke-virtual {v0, p1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 98
    .line 99
    .line 100
    monitor-exit p0

    .line 101
    :goto_1
    return-void

    .line 102
    :goto_2
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 103
    throw p1

    .line 104
    :catchall_0
    move-exception p1

    .line 105
    goto :goto_2
.end method

.method public final x(Z)V
    .locals 8

    .line 1
    iget v0, p0, Lpbl;->i:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lpbl;->i:I

    .line 6
    .line 7
    iget v1, p0, Lpbl;->h:I

    .line 8
    .line 9
    new-instance v2, Lpbj;

    .line 10
    .line 11
    iget-wide v4, p0, Lpbl;->a:J

    .line 12
    .line 13
    iget-wide v6, p0, Lpbl;->b:J

    .line 14
    .line 15
    move v3, p1

    .line 16
    invoke-direct/range {v2 .. v7}, Lpbj;-><init>(ZJJ)V

    .line 17
    .line 18
    .line 19
    const/16 p1, 0x66

    .line 20
    .line 21
    invoke-direct {p0, p1, v1, v0, v2}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final z(IILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    .locals 2

    .line 1
    iget v0, p0, Lpbl;->h:I

    .line 2
    .line 3
    sget-object v1, Lpbk;->a:Lbmv;

    .line 4
    .line 5
    invoke-interface {v1}, Lbmv;->a()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lpbk;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    new-instance v1, Lpbk;

    .line 14
    .line 15
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    :cond_0
    iput p1, v1, Lpbk;->b:I

    .line 19
    .line 20
    iput p2, v1, Lpbk;->c:I

    .line 21
    .line 22
    iput-object p3, v1, Lpbk;->d:Ljava/lang/CharSequence;

    .line 23
    .line 24
    iput-object p4, v1, Lpbk;->e:Ljava/lang/CharSequence;

    .line 25
    .line 26
    iput-object p5, v1, Lpbk;->f:Ljava/lang/CharSequence;

    .line 27
    .line 28
    iput-object p6, v1, Lpbk;->g:Ljava/lang/CharSequence;

    .line 29
    .line 30
    iput-object p7, v1, Lpbk;->h:Ljava/lang/CharSequence;

    .line 31
    .line 32
    const/16 p1, 0x72

    .line 33
    .line 34
    const/4 p2, 0x0

    .line 35
    invoke-direct {p0, p1, v0, p2, v1}, Lpbl;->y(IIILjava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    return-void
.end method
