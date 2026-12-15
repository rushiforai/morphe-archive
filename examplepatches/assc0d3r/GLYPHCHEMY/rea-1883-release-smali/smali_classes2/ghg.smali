.class public abstract Lghg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpfg;


# instance fields
.field final a:Lpfg;

.field private final b:Lpgc;

.field private final d:Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;


# direct methods
.method public constructor <init>(Lpgc;Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;Lpfg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lghg;->b:Lpgc;

    .line 5
    .line 6
    iput-object p2, p0, Lghg;->d:Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 7
    .line 8
    iput-object p3, p0, Lghg;->a:Lpfg;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-interface {p0, p1, v0}, Lpfg;->r(Ljava/lang/CharSequence;I)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final b()V
    .locals 3

    .line 1
    iget-object v0, p0, Lghg;->d:Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->b:Lghd;

    .line 4
    .line 5
    invoke-virtual {v0}, Lghd;->B()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lghg;->b:Lpgc;

    .line 12
    .line 13
    iget-object v1, v1, Lpgc;->i:Lpgb;

    .line 14
    .line 15
    sget-object v2, Lpgb;->h:Lpgb;

    .line 16
    .line 17
    if-ne v1, v2, :cond_0

    .line 18
    .line 19
    invoke-virtual {v0}, Lghd;->w()V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-object p0, p0, Lghg;->a:Lpfg;

    .line 23
    .line 24
    invoke-interface {p0}, Lpfg;->b()V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public synthetic c(Landroid/graphics/RectF;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final synthetic d(Ljava/lang/CharSequence;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-interface {p0, p1, v0}, Lpfg;->e(Ljava/lang/CharSequence;I)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final synthetic e(Ljava/lang/CharSequence;I)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-interface {p0, p1, p2, v0}, Lpfg;->E(Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final f()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lghg;->d:Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->b:Lghd;

    .line 4
    .line 5
    invoke-virtual {v0}, Lghd;->B()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object p0, p0, Lghg;->a:Lpfg;

    .line 14
    .line 15
    invoke-interface {p0}, Lpfg;->f()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    return p0
.end method

.method public final g(IILjava/lang/CharSequence;ZZ)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lghg;->d:Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->b:Lghd;

    .line 4
    .line 5
    invoke-virtual {v0}, Lghd;->B()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lghg;->b:Lpgc;

    .line 12
    .line 13
    iget-object v1, v1, Lpgc;->i:Lpgb;

    .line 14
    .line 15
    sget-object v2, Lpgb;->h:Lpgb;

    .line 16
    .line 17
    if-ne v1, v2, :cond_0

    .line 18
    .line 19
    iget-object v1, v0, Lghd;->d:Lghl;

    .line 20
    .line 21
    iget-object v2, v1, Lghl;->c:Lghk;

    .line 22
    .line 23
    iget v3, v2, Lghk;->a:I

    .line 24
    .line 25
    sub-int/2addr v3, p1

    .line 26
    iget v2, v2, Lghk;->b:I

    .line 27
    .line 28
    add-int/2addr v2, p2

    .line 29
    if-lez v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {v1}, Lghl;->a()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-ge v3, v1, :cond_0

    .line 36
    .line 37
    invoke-virtual {v0}, Lghd;->w()V

    .line 38
    .line 39
    .line 40
    :cond_0
    iget-object p0, p0, Lghg;->a:Lpfg;

    .line 41
    .line 42
    invoke-interface/range {p0 .. p5}, Lpfg;->g(IILjava/lang/CharSequence;ZZ)Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    return p0
.end method

.method public final h(IILjava/lang/CharSequence;)Z
    .locals 5

    .line 1
    iget-object v0, p0, Lghg;->d:Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 2
    .line 3
    iget-object v1, p0, Lghg;->b:Lpgc;

    .line 4
    .line 5
    iget-boolean v2, v0, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->c:Z

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    const-string v2, "user_history_update_instruction"

    .line 11
    .line 12
    const-class v4, Lqhg;

    .line 13
    .line 14
    invoke-virtual {v1, v2, v4}, Lpgc;->e(Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lqhg;

    .line 19
    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    iget v2, v2, Lqhg;->c:I

    .line 23
    .line 24
    const/4 v4, 0x3

    .line 25
    if-ne v2, v4, :cond_0

    .line 26
    .line 27
    iput-boolean v3, v0, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->d:Z

    .line 28
    .line 29
    :cond_0
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->b:Lghd;

    .line 30
    .line 31
    invoke-virtual {v0, v1, p1, p2, p3}, Lghd;->A(Lpgc;IILjava/lang/CharSequence;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-nez v0, :cond_1

    .line 36
    .line 37
    iget-object p0, p0, Lghg;->a:Lpfg;

    .line 38
    .line 39
    invoke-interface {p0, p1, p2, p3}, Lpfg;->h(IILjava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    :cond_1
    return v3
.end method

.method public final i(IILjava/lang/CharSequence;)Z
    .locals 6

    .line 1
    const/4 v4, 0x0

    .line 2
    const/4 v5, 0x0

    .line 3
    move-object v0, p0

    .line 4
    move v1, p1

    .line 5
    move v2, p2

    .line 6
    move-object v3, p3

    .line 7
    invoke-virtual/range {v0 .. v5}, Lghg;->g(IILjava/lang/CharSequence;ZZ)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final j(Landroid/content/Context;Lcdy;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lghg;->d:Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/edittracker/EditTrackingImeWrapper;->b:Lghd;

    .line 4
    .line 5
    invoke-virtual {v0}, Lghd;->B()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lghd;->q()V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object p0, p0, Lghg;->a:Lpfg;

    .line 15
    .line 16
    invoke-interface {p0, p1, p2}, Lpfg;->j(Landroid/content/Context;Lcdy;)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    return p0
.end method
