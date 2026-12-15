.class public final Lpgg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpgf;


# instance fields
.field final a:Lpgf;

.field public b:Z


# direct methods
.method public constructor <init>(Lpgf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpgg;->a:Lpgf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(III)Lpgo;
    .locals 9

    .line 1
    const/4 v0, 0x1

    .line 2
    iget-boolean v1, p0, Lpgg;->b:Z

    .line 3
    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    const/4 p2, 0x0

    .line 7
    :cond_0
    move v4, p2

    .line 8
    iget-object p0, p0, Lpgg;->a:Lpgf;

    .line 9
    .line 10
    check-cast p0, Lpfv;

    .line 11
    .line 12
    iget-object p0, p0, Lpfv;->a:Lpfw;

    .line 13
    .line 14
    iget-object p2, p0, Lpfw;->j:Lpfe;

    .line 15
    .line 16
    if-nez p2, :cond_1

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    goto :goto_1

    .line 20
    :cond_1
    sget-object v6, Lnhz;->a:Lmph;

    .line 21
    .line 22
    invoke-interface {v6}, Lmph;->d()Lj$/time/Duration;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 27
    .line 28
    .line 29
    move-result-wide v7

    .line 30
    move-object v1, p2

    .line 31
    check-cast v1, Lpfp;

    .line 32
    .line 33
    invoke-virtual {v1}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    if-nez v2, :cond_2

    .line 38
    .line 39
    sget-object p1, Lybx;->a:Lycb;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_2
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 43
    .line 44
    const/16 v0, 0x1f

    .line 45
    .line 46
    if-lt p2, v0, :cond_3

    .line 47
    .line 48
    new-instance p2, Lpfi;

    .line 49
    .line 50
    invoke-direct {p2, v2, p1, v4, p3}, Lpfi;-><init>(Landroid/view/inputmethod/InputConnection;III)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1, p2}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    goto :goto_0

    .line 58
    :cond_3
    new-instance v0, Lpfj;

    .line 59
    .line 60
    move v3, p1

    .line 61
    move v5, p3

    .line 62
    invoke-direct/range {v0 .. v5}, Lpfj;-><init>(Lpfp;Landroid/view/inputmethod/InputConnection;III)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v1, v0}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    :goto_0
    iget-object p2, p0, Lpfw;->k:Lqhw;

    .line 70
    .line 71
    const/4 p3, 0x6

    .line 72
    invoke-virtual {p0, p1, p2, p3}, Lpfw;->u(Lycb;Lqhw;I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lpgo;

    .line 77
    .line 78
    sget-object p1, Lpft;->e:Lpft;

    .line 79
    .line 80
    invoke-interface {v6}, Lmph;->d()Lj$/time/Duration;

    .line 81
    .line 82
    .line 83
    move-result-object p3

    .line 84
    invoke-virtual {p3}, Lj$/time/Duration;->toMillis()J

    .line 85
    .line 86
    .line 87
    move-result-wide v0

    .line 88
    sub-long/2addr v0, v7

    .line 89
    invoke-static {p2, p1, v0, v1}, Lpfw;->k(Lqhw;Lqif;J)V

    .line 90
    .line 91
    .line 92
    :goto_1
    return-object p0
.end method

.method public final b(II)Ljava/lang/CharSequence;
    .locals 7

    .line 1
    iget-boolean v0, p0, Lpgg;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-string p0, ""

    .line 6
    .line 7
    goto :goto_2

    .line 8
    :cond_0
    iget-object p0, p0, Lpgg;->a:Lpgf;

    .line 9
    .line 10
    const-string v0, "InputConnectionWrapper.getTextAfterCursorFromInputConnection"

    .line 11
    .line 12
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    check-cast p0, Lpfv;

    .line 16
    .line 17
    iget-object p0, p0, Lpfv;->a:Lpfw;

    .line 18
    .line 19
    :try_start_0
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    move-object p0, v1

    .line 25
    goto :goto_1

    .line 26
    :cond_1
    sget-object v2, Lnhz;->a:Lmph;

    .line 27
    .line 28
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    .line 33
    .line 34
    .line 35
    move-result-wide v3

    .line 36
    move-object v5, v0

    .line 37
    check-cast v5, Lpfp;

    .line 38
    .line 39
    invoke-virtual {v5}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    if-nez v5, :cond_2

    .line 44
    .line 45
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    goto :goto_0

    .line 50
    :cond_2
    new-instance v1, Lpfo;

    .line 51
    .line 52
    const/4 v6, 0x1

    .line 53
    invoke-direct {v1, v5, p1, p2, v6}, Lpfo;-><init>(Landroid/view/inputmethod/InputConnection;III)V

    .line 54
    .line 55
    .line 56
    check-cast v0, Lpfp;

    .line 57
    .line 58
    invoke-virtual {v0, v1}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    :goto_0
    iget-object p2, p0, Lpfw;->k:Lqhw;

    .line 63
    .line 64
    const/4 v0, 0x3

    .line 65
    invoke-virtual {p0, p1, p2, v0}, Lpfw;->u(Lycb;Lqhw;I)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Ljava/lang/CharSequence;

    .line 70
    .line 71
    sget-object p1, Lpft;->f:Lpft;

    .line 72
    .line 73
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 78
    .line 79
    .line 80
    move-result-wide v0

    .line 81
    sub-long/2addr v0, v3

    .line 82
    invoke-static {p2, p1, v0, v1}, Lpfw;->k(Lqhw;Lqif;J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 83
    .line 84
    .line 85
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 86
    .line 87
    .line 88
    :goto_2
    return-object p0

    .line 89
    :catchall_0
    move-exception p0

    .line 90
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 91
    .line 92
    .line 93
    throw p0
.end method

.method public final c(I)Ljava/lang/CharSequence;
    .locals 4

    .line 1
    const-string v0, "InputConnectionWrapper.getSelectedTextFromInputConnection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpgg;->a:Lpgf;

    .line 7
    .line 8
    check-cast p0, Lpfv;

    .line 9
    .line 10
    iget-object p0, p0, Lpfv;->a:Lpfw;

    .line 11
    .line 12
    :try_start_0
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    move-object v2, v0

    .line 18
    check-cast v2, Lpfp;

    .line 19
    .line 20
    invoke-virtual {v2}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const/4 v3, 0x4

    .line 25
    if-nez v2, :cond_0

    .line 26
    .line 27
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    new-instance v1, Lhok;

    .line 33
    .line 34
    invoke-direct {v1, v2, p1, v3}, Lhok;-><init>(Ljava/lang/Object;II)V

    .line 35
    .line 36
    .line 37
    check-cast v0, Lpfp;

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    :goto_0
    iget-object v0, p0, Lpfw;->k:Lqhw;

    .line 44
    .line 45
    invoke-virtual {p0, p1, v0, v3}, Lpfw;->u(Lycb;Lqhw;I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    move-object v1, p0

    .line 50
    check-cast v1, Ljava/lang/CharSequence;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    .line 52
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 53
    .line 54
    .line 55
    return-object v1

    .line 56
    :catchall_0
    move-exception p0

    .line 57
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 58
    .line 59
    .line 60
    throw p0
.end method

.method public final d(II)Ljava/lang/CharSequence;
    .locals 7

    .line 1
    const-string v0, "InputConnectionWrapper.getTextBeforeCursorFromInputConnection"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lpgg;->a:Lpgf;

    .line 7
    .line 8
    check-cast p0, Lpfv;

    .line 9
    .line 10
    iget-object p0, p0, Lpfv;->a:Lpfw;

    .line 11
    .line 12
    :try_start_0
    iget-object v0, p0, Lpfw;->j:Lpfe;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    sget-object v2, Lnhz;->a:Lmph;

    .line 18
    .line 19
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    .line 24
    .line 25
    .line 26
    move-result-wide v3

    .line 27
    move-object v5, v0

    .line 28
    check-cast v5, Lpfp;

    .line 29
    .line 30
    invoke-virtual {v5}, Lpfp;->n()Landroid/view/inputmethod/InputConnection;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    if-nez v5, :cond_0

    .line 35
    .line 36
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    new-instance v1, Lpfo;

    .line 42
    .line 43
    const/4 v6, 0x0

    .line 44
    invoke-direct {v1, v5, p1, p2, v6}, Lpfo;-><init>(Landroid/view/inputmethod/InputConnection;III)V

    .line 45
    .line 46
    .line 47
    check-cast v0, Lpfp;

    .line 48
    .line 49
    invoke-virtual {v0, v1}, Lpfp;->o(Ljava/util/concurrent/Callable;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    :goto_0
    iget-object p2, p0, Lpfw;->k:Lqhw;

    .line 54
    .line 55
    const/4 v0, 0x1

    .line 56
    invoke-virtual {p0, p1, p2, v0}, Lpfw;->u(Lycb;Lqhw;I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    move-object v1, p0

    .line 61
    check-cast v1, Ljava/lang/CharSequence;

    .line 62
    .line 63
    sget-object p0, Lpft;->g:Lpft;

    .line 64
    .line 65
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-virtual {p1}, Lj$/time/Duration;->toMillis()J

    .line 70
    .line 71
    .line 72
    move-result-wide v5

    .line 73
    sub-long/2addr v5, v3

    .line 74
    invoke-static {p2, p0, v5, v6}, Lpfw;->k(Lqhw;Lqif;J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 75
    .line 76
    .line 77
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 78
    .line 79
    .line 80
    return-object v1

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 83
    .line 84
    .line 85
    throw p0
.end method
