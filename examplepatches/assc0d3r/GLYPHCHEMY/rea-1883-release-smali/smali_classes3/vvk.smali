.class public final Lvvk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/material/bottomsheet/BottomSheetBehavior;Z)V
    .locals 0

    .line 1
    iput-boolean p2, p0, Lvvk;->a:Z

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvvk;->b:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Lpki;Z)V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvvk;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Lvvk;->a:Z

    return-void
.end method


# virtual methods
.method public final a(Lpgc;ZIIIIII)V
    .locals 11

    move/from16 v0, p5

    move/from16 v1, p6

    iget-object v2, p0, Lvvk;->b:Ljava/lang/Object;

    iget-boolean p0, p0, Lvvk;->a:Z

    if-eqz p0, :cond_0

    move-object p0, v2

    check-cast p0, Lpki;

    iget-object p0, p0, Lpki;->t:Lpfw;

    goto :goto_0

    .line 1
    :cond_0
    move-object p0, v2

    check-cast p0, Lpki;

    iget-object p0, p0, Lpki;->v:Lpfw;

    .line 2
    :goto_0
    check-cast v2, Lpki;

    .line 3
    iget-object v3, v2, Lpki;->x:Lpfw;

    invoke-static {p0, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_b

    .line 4
    invoke-virtual {v2}, Lpki;->aB()Z

    move-result p0

    if-eqz p0, :cond_b

    .line 5
    invoke-virtual {v2}, Lpki;->ah()Lpea;

    move-result-object p0

    if-eqz p0, :cond_b

    iget-object v2, p0, Lpea;->s:Lpdy;

    sget-object v3, Lpdy;->b:Lpdy;

    if-ne v2, v3, :cond_b

    sub-int v6, v1, v0

    if-ltz p7, :cond_1

    sub-int v4, v0, p7

    goto :goto_1

    :cond_1
    neg-int v4, v6

    :goto_1
    move v7, v4

    const/4 v10, 0x0

    if-ltz p8, :cond_2

    sub-int v4, p8, v1

    move v8, v4

    goto :goto_2

    :cond_2
    move v8, v10

    :goto_2
    sub-int v9, v0, p3

    if-ne v2, v3, :cond_9

    invoke-static {p1}, Lpgc;->c(Lpgc;)Z

    move-result v2

    if-nez v2, :cond_5

    add-int v2, v7, v6

    add-int/2addr v2, v8

    const/4 v3, 0x2

    if-nez v2, :cond_3

    iget v2, p0, Lpea;->y:I

    if-ne v2, v3, :cond_5

    .line 6
    invoke-virtual {p0}, Lpea;->q()V

    goto :goto_3

    :cond_3
    if-lez v2, :cond_5

    .line 7
    iget v2, p0, Lpea;->y:I

    if-eq v2, v3, :cond_5

    iget-boolean v2, p0, Lpea;->p:Z

    if-eqz v2, :cond_4

    iget-object v2, p0, Lpea;->r:Lozy;

    instance-of v2, v2, Lcom/google/android/libraries/inputmethod/ime/processor/AsyncProcessorBasedIme;

    if-eqz v2, :cond_4

    .line 8
    invoke-virtual {p0}, Lpea;->f()Lpfg;

    move-result-object v2

    const-string v3, ""

    invoke-interface {v2, v3}, Lpfg;->d(Ljava/lang/CharSequence;)V

    goto :goto_3

    .line 9
    :cond_4
    invoke-virtual {p0, v3}, Lpea;->Q(I)V

    .line 10
    :cond_5
    :goto_3
    invoke-virtual {p0}, Lpea;->c()Lozy;

    move-result-object v4

    move-object v5, p1

    .line 11
    invoke-interface/range {v4 .. v9}, Lozy;->fS(Lpgc;IIII)V

    .line 12
    invoke-virtual {p0}, Lpea;->n()Lqhw;

    move-result-object v2

    sget-object v3, Lpee;->d:Lpee;

    const/4 v4, 0x1

    new-array v4, v4, [Ljava/lang/Object;

    aput-object p1, v4, v10

    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    iget-object v2, p0, Lpea;->m:Lpdq;

    iget-object v3, v2, Lpdq;->d:Lpea;

    .line 13
    invoke-virtual {v3}, Lpea;->c()Lozy;

    move-result-object v3

    invoke-interface {v3}, Lozy;->v()Z

    move-result v3

    if-nez v3, :cond_8

    .line 14
    iget v3, v2, Lpdq;->b:I

    invoke-static {p1}, Lpgc;->c(Lpgc;)Z

    move-result v4

    if-eqz v4, :cond_6

    iget-boolean v4, v2, Lpdq;->c:Z

    if-eqz v4, :cond_7

    goto :goto_4

    .line 15
    :cond_6
    iget-object v4, v2, Lpdq;->e:Lpds;

    .line 16
    invoke-interface {v4}, Lpds;->f()Z

    move-result v4

    if-nez v4, :cond_7

    .line 17
    :goto_4
    invoke-virtual {v2}, Lpdq;->e()V

    :cond_7
    iget v4, v2, Lpdq;->b:I

    if-eq v3, v4, :cond_8

    .line 18
    invoke-virtual {v2}, Lpdq;->b()V

    .line 19
    :cond_8
    iget-object v2, p0, Lpea;->k:Lpep;

    .line 20
    invoke-virtual {v2, p2}, Lpep;->o(Z)V

    :cond_9
    invoke-static {p1}, Lpgc;->c(Lpgc;)Z

    move-result p1

    if-eqz p1, :cond_a

    iget-object p1, p0, Lpea;->r:Lozy;

    instance-of p1, p1, Lcom/google/android/libraries/inputmethod/ime/processor/AsyncProcessorBasedIme;

    if-eqz p1, :cond_a

    iget-boolean p1, p0, Lpea;->p:Z

    if-nez p1, :cond_b

    :cond_a
    iget-object p0, p0, Lpea;->k:Lpep;

    .line 21
    invoke-virtual {p0}, Lpep;->p()Z

    move-result p1

    if-eqz p1, :cond_b

    iget-object p0, p0, Lpep;->d:Lpnp;

    move p1, p4

    .line 22
    invoke-interface {p0, p3, p4, v0, v1}, Lpnp;->go(IIII)V

    :cond_b
    return-void
.end method
