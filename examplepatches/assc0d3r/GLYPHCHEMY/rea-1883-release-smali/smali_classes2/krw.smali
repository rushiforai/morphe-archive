.class public final Lkrw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lktf;


# instance fields
.field public final synthetic a:Lkrx;


# direct methods
.method public constructor <init>(Lkrx;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkrw;->a:Lkrx;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 5

    .line 1
    const-string v0, "onListening"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lkrw;->l(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 10
    .line 11
    iget-object v1, p0, Lkrx;->j:Lksl;

    .line 12
    .line 13
    invoke-virtual {v1}, Lksl;->g()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-nez v2, :cond_0

    .line 18
    .line 19
    sget-object p0, Lkrx;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const/16 v2, 0x504

    .line 28
    .line 29
    const-string v3, "VoiceInputManager.java"

    .line 30
    .line 31
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 32
    .line 33
    invoke-interface {p0, v4, v0, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string v0, "onListening() : Cannot run with %s"

    .line 40
    .line 41
    invoke-interface {p0, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    iget-object p0, p0, Lkrx;->g:Lksf;

    .line 46
    .line 47
    invoke-virtual {p0}, Lksf;->e()V

    .line 48
    .line 49
    .line 50
    :cond_1
    :goto_0
    return-void
.end method

.method public final b(Lkte;)V
    .locals 5

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x547

    .line 10
    .line 11
    const-string v2, "VoiceInputManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 14
    .line 15
    const-string v4, "onRecognitionError"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onRecognitionError()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lkru;

    .line 29
    .line 30
    const/4 v1, 0x4

    .line 31
    invoke-direct {v0, p0, p1, v1}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 35
    .line 36
    iget-object p0, p0, Lkrx;->c:Lycf;

    .line 37
    .line 38
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    const-string v0, "onRecognitionPaused"

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lkrw;->l(Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final d()V
    .locals 6

    .line 1
    const-string v0, "onRecognizing"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lkrw;->l(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_2

    .line 8
    .line 9
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 10
    .line 11
    iget-object v1, p0, Lkrx;->j:Lksl;

    .line 12
    .line 13
    invoke-virtual {v1}, Lksl;->g()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-nez v2, :cond_1

    .line 18
    .line 19
    iget-boolean v2, p0, Lkrx;->E:Z

    .line 20
    .line 21
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 22
    .line 23
    const-string v4, "VoiceInputManager.java"

    .line 24
    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    invoke-virtual {v1}, Lksl;->f()Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-eqz v2, :cond_0

    .line 32
    .line 33
    sget-object v2, Lndf;->L:Lomh;

    .line 34
    .line 35
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Ljava/lang/Boolean;

    .line 40
    .line 41
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-eqz v2, :cond_0

    .line 46
    .line 47
    sget-object v2, Lkrx;->a:Lxhg;

    .line 48
    .line 49
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    check-cast v2, Lxhd;

    .line 54
    .line 55
    const/16 v5, 0x51c

    .line 56
    .line 57
    invoke-interface {v2, v3, v0, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Lxhd;

    .line 62
    .line 63
    const-string v2, "onRecognizing() : Reporting a start-of-speech received after the mic was closed."

    .line 64
    .line 65
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_0
    sget-object p0, Lkrx;->a:Lxhg;

    .line 70
    .line 71
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    check-cast p0, Lxhd;

    .line 76
    .line 77
    const/16 v2, 0x519

    .line 78
    .line 79
    invoke-interface {p0, v3, v0, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Lxhd;

    .line 84
    .line 85
    const-string v0, "onRecognizing() : Cannot run with %s"

    .line 86
    .line 87
    invoke-interface {p0, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_1
    :goto_0
    iget-object p0, p0, Lkrx;->g:Lksf;

    .line 92
    .line 93
    invoke-virtual {p0}, Lksf;->f()V

    .line 94
    .line 95
    .line 96
    const/4 p0, 0x1

    .line 97
    invoke-virtual {v1, p0}, Lksl;->d(Z)V

    .line 98
    .line 99
    .line 100
    :cond_2
    :goto_1
    return-void
.end method

.method public final e(I)V
    .locals 2

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    const-string v0, "onSpeechLevelUpdate"

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lkrw;->l(Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 12
    .line 13
    iget-object v0, p0, Lkrx;->j:Lksl;

    .line 14
    .line 15
    invoke-virtual {v0}, Lksl;->g()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Lkrx;->g:Lksf;

    .line 22
    .line 23
    new-instance v0, Lagi;

    .line 24
    .line 25
    const/16 v1, 0x11

    .line 26
    .line 27
    invoke-direct {v0, p0, p1, v1}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 31
    .line 32
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 5

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x4c9

    .line 10
    .line 11
    const-string v2, "VoiceInputManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 14
    .line 15
    const-string v4, "onStartFailure"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onStartFailure()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0, v4}, Lkrw;->l(Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_0

    .line 33
    .line 34
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 35
    .line 36
    sget-object v0, Lsna;->i:Lsna;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lkrx;->r(Lsna;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 8

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    const-string v0, "onStartSuccess"

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lkrw;->l(Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    iget-object v0, p0, Lkrw;->a:Lkrx;

    .line 12
    .line 13
    iget-boolean v1, v0, Lkrx;->F:Z

    .line 14
    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    iget-object v1, v0, Lkrx;->m:Lkto;

    .line 18
    .line 19
    invoke-virtual {v1}, Lkto;->b()V

    .line 20
    .line 21
    .line 22
    iget-boolean v1, v0, Lkrx;->E:Z

    .line 23
    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    invoke-virtual {v0}, Lkrx;->e()V

    .line 27
    .line 28
    .line 29
    sget-object v1, Lndf;->ag:Lomh;

    .line 30
    .line 31
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    check-cast v1, Ljava/lang/Long;

    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 38
    .line 39
    .line 40
    move-result-wide v1

    .line 41
    sget-object v3, Lndf;->ah:Lomh;

    .line 42
    .line 43
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Ljava/lang/Long;

    .line 48
    .line 49
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 50
    .line 51
    .line 52
    move-result-wide v3

    .line 53
    sub-long/2addr v1, v3

    .line 54
    const-wide/16 v5, 0x0

    .line 55
    .line 56
    cmp-long v5, v1, v5

    .line 57
    .line 58
    if-lez v5, :cond_0

    .line 59
    .line 60
    iget-object v5, v0, Lkrx;->c:Lycf;

    .line 61
    .line 62
    new-instance v6, Leqf;

    .line 63
    .line 64
    const/4 v7, 0x4

    .line 65
    invoke-direct {v6, v0, v3, v4, v7}, Leqf;-><init>(Ljava/lang/Object;JI)V

    .line 66
    .line 67
    .line 68
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 69
    .line 70
    invoke-interface {v5, v6, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    iput-object v1, v0, Lkrx;->n:Lycd;

    .line 75
    .line 76
    :cond_0
    iget-object v0, v0, Lkrx;->c:Lycf;

    .line 77
    .line 78
    new-instance v1, Lkpi;

    .line 79
    .line 80
    const/16 v2, 0x14

    .line 81
    .line 82
    invoke-direct {v1, p0, v2}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 83
    .line 84
    .line 85
    invoke-interface {v0, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 86
    .line 87
    .line 88
    :cond_1
    return-void
.end method

.method public final h()V
    .locals 5

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x526

    .line 10
    .line 11
    const-string v2, "VoiceInputManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 14
    .line 15
    const-string v4, "onStopListening"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onStopListening()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0, v4}, Lkrw;->l(Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_0

    .line 33
    .line 34
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 35
    .line 36
    sget-object v0, Lsna;->Q:Lsna;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lkrx;->q(Lsna;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method

.method public final i(Lsna;)V
    .locals 5

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x52f

    .line 10
    .line 11
    const-string v2, "VoiceInputManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 14
    .line 15
    const-string v4, "onStopListening"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onStopListening(%s)"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lkru;

    .line 29
    .line 30
    const/4 v1, 0x3

    .line 31
    invoke-direct {v0, p0, p1, v1}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 35
    .line 36
    iget-object p0, p0, Lkrx;->c:Lycf;

    .line 37
    .line 38
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final j()V
    .locals 5

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x53b

    .line 10
    .line 11
    const-string v2, "VoiceInputManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 14
    .line 15
    const-string v4, "onStopRecognition"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "onStopRecognition()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0, v4}, Lkrw;->l(Ljava/lang/String;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-nez v0, :cond_0

    .line 33
    .line 34
    iget-object p0, p0, Lkrw;->a:Lkrx;

    .line 35
    .line 36
    sget-object v0, Lsna;->R:Lsna;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lkrx;->r(Lsna;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method

.method public final k(Labhx;)V
    .locals 4

    .line 1
    sget-object v0, Lkrx;->a:Lxhg;

    .line 2
    .line 3
    iget-object v0, p1, Labhx;->b:Laaxu;

    .line 4
    .line 5
    invoke-interface {v0}, Laaxu;->size()I

    .line 6
    .line 7
    .line 8
    const-string v0, "onTranscriptionUpdate"

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lkrw;->l(Ljava/lang/String;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_4

    .line 15
    .line 16
    iget-object v0, p0, Lkrw;->a:Lkrx;

    .line 17
    .line 18
    iget-boolean v1, v0, Lkrx;->E:Z

    .line 19
    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    iget-object v1, v0, Lkrx;->m:Lkto;

    .line 23
    .line 24
    invoke-virtual {v1}, Lkto;->a()V

    .line 25
    .line 26
    .line 27
    :cond_0
    iget-object v1, v0, Lkrx;->v:Lkrd;

    .line 28
    .line 29
    if-eqz v1, :cond_1

    .line 30
    .line 31
    invoke-virtual {v1}, Lkrd;->j()V

    .line 32
    .line 33
    .line 34
    :cond_1
    iget-object v1, v0, Lkrx;->c:Lycf;

    .line 35
    .line 36
    new-instance v2, Lkru;

    .line 37
    .line 38
    const/4 v3, 0x2

    .line 39
    invoke-direct {v2, p0, p1, v3}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p1, Labhx;->b:Laaxu;

    .line 46
    .line 47
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    if-nez p1, :cond_2

    .line 52
    .line 53
    iget-object p1, v0, Lkrx;->j:Lksl;

    .line 54
    .line 55
    invoke-virtual {p1}, Lksl;->g()Z

    .line 56
    .line 57
    .line 58
    move-result p1

    .line 59
    if-eqz p1, :cond_2

    .line 60
    .line 61
    iget-object p1, v0, Lkrx;->g:Lksf;

    .line 62
    .line 63
    const/4 v1, 0x0

    .line 64
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Labib;

    .line 69
    .line 70
    iget-object p0, p0, Labib;->f:Ljava/lang/String;

    .line 71
    .line 72
    new-instance v1, Lbwq;

    .line 73
    .line 74
    const/16 v2, 0x13

    .line 75
    .line 76
    invoke-direct {v1, p1, p0, v2}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    iget-object p0, p1, Lksf;->b:Ljava/util/concurrent/Executor;

    .line 80
    .line 81
    invoke-interface {p0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 82
    .line 83
    .line 84
    :cond_2
    iget-object p0, v0, Lkrx;->p:Lqzm;

    .line 85
    .line 86
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    sget-object v0, Lmsa;->c:Lmsa;

    .line 91
    .line 92
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 97
    .line 98
    .line 99
    move-result-wide v1

    .line 100
    if-ne p1, v0, :cond_3

    .line 101
    .line 102
    const p1, 0x7f140a19

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_3
    const p1, 0x7f140a18

    .line 107
    .line 108
    .line 109
    :goto_0
    invoke-virtual {p0, p1, v1, v2}, Lcgm;->s(IJ)V

    .line 110
    .line 111
    .line 112
    :cond_4
    return-void
.end method

.method public final l(Ljava/lang/String;)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lkrw;->a:Lkrx;

    .line 2
    .line 3
    iget-object v0, v0, Lkrx;->i:Lkrw;

    .line 4
    .line 5
    sget-object v1, Lsms;->g:Lomh;

    .line 6
    .line 7
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {v0, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_0

    .line 26
    .line 27
    sget-object p0, Lkrx;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const/16 v0, 0x4ae

    .line 36
    .line 37
    const-string v1, "VoiceInputManager.java"

    .line 38
    .line 39
    const-string v2, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManager$RecognizerCallback"

    .line 40
    .line 41
    const-string v3, "ignoreIfStale"

    .line 42
    .line 43
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    const-string v0, "%s() of an older session ignored"

    .line 50
    .line 51
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    const/4 p0, 0x1

    .line 55
    goto :goto_0

    .line 56
    :cond_0
    const/4 p0, 0x0

    .line 57
    :goto_0
    return p0
.end method
