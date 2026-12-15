.class public Lozi;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final d:Lpac;

.field public final e:Landroid/os/Handler;

.field public final f:Ljava/lang/Runnable;

.field public g:Z

.field public h:Z

.field public i:Lozm;

.field public j:[Landroid/view/inputmethod/CompletionInfo;

.field public k:Lozh;

.field public l:J

.field public m:J

.field public n:I

.field public o:Z

.field public final p:Ladxy;


# direct methods
.method public constructor <init>(Ladxy;Lpac;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/Handler;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/os/Handler;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lozi;->e:Landroid/os/Handler;

    .line 10
    .line 11
    new-instance v0, Lnuc;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    invoke-direct {v0, p0, v1}, Lnuc;-><init>(Lozi;I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lozi;->f:Ljava/lang/Runnable;

    .line 18
    .line 19
    iput-object p1, p0, Lozi;->p:Ladxy;

    .line 20
    .line 21
    iput-object p2, p0, Lozi;->d:Lpac;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method protected b(Lozm;)V
    .locals 6

    .line 1
    iget-object v3, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 2
    .line 3
    iget-object v0, p0, Lozi;->d:Lpac;

    .line 4
    .line 5
    const/4 v4, 0x1

    .line 6
    const/4 v5, 0x0

    .line 7
    const v1, 0x7fffffff

    .line 8
    .line 9
    .line 10
    move v2, v1

    .line 11
    invoke-interface/range {v0 .. v5}, Lozz;->r(IILjava/lang/CharSequence;ZZ)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final f(Lozm;)V
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lozi;->b(Lozm;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lozi;->p:Ladxy;

    .line 5
    .line 6
    iget-object p0, p0, Ladxy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 9
    .line 10
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->G:Lpac;

    .line 11
    .line 12
    invoke-interface {p1}, Lpac;->b()V

    .line 13
    .line 14
    .line 15
    invoke-interface {p1}, Lpac;->j()V

    .line 16
    .line 17
    .line 18
    sget-object v0, Lgcb;->a:Lgcb;

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    const/4 v2, 0x2

    .line 22
    invoke-virtual {p0, v1, v0, v2}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->C(ZLgcb;I)Lpgo;

    .line 23
    .line 24
    .line 25
    invoke-interface {p1}, Lpac;->i()V

    .line 26
    .line 27
    .line 28
    const/4 p1, 0x0

    .line 29
    const-wide/16 v0, 0x0

    .line 30
    .line 31
    invoke-virtual {p0, p1, v0, v1, p1}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->E(ZJZ)V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public final g()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lozi;->h:Z

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-object v1, p0, Lozi;->i:Lozm;

    .line 6
    .line 7
    iget-object v2, p0, Lozi;->e:Landroid/os/Handler;

    .line 8
    .line 9
    iget-object v3, p0, Lozi;->f:Ljava/lang/Runnable;

    .line 10
    .line 11
    invoke-virtual {v2, v3}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    iput-boolean v0, p0, Lozi;->g:Z

    .line 15
    .line 16
    iput-object v1, p0, Lozi;->k:Lozh;

    .line 17
    .line 18
    iput-object v1, p0, Lozi;->j:[Landroid/view/inputmethod/CompletionInfo;

    .line 19
    .line 20
    return-void
.end method

.method public final h(Lozh;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lozi;->k:Lozh;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lozi;->k:Lozh;

    .line 6
    .line 7
    iget-object p0, p0, Lozi;->d:Lpac;

    .line 8
    .line 9
    invoke-virtual {p1}, Lozh;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    invoke-interface {p0, p1}, Lpac;->x(Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final i()V
    .locals 3

    .line 1
    iget-object v0, p0, Lozi;->d:Lpac;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-interface {v0, v1, v1, v2}, Lpac;->gq(III)Lpgo;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lpgo;->e()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    move v1, v2

    .line 18
    :cond_0
    iput-boolean v1, p0, Lozi;->o:Z

    .line 19
    .line 20
    return-void
.end method

.method public final j()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lozi;->h:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lozi;->e:Landroid/os/Handler;

    .line 6
    .line 7
    iget-object v1, p0, Lozi;->f:Ljava/lang/Runnable;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    const-wide/16 v2, 0x3e8

    .line 13
    .line 14
    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 15
    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    iput-boolean v0, p0, Lozi;->g:Z

    .line 19
    .line 20
    :cond_0
    return-void
.end method
