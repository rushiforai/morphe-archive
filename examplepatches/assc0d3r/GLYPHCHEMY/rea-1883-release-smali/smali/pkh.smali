.class final Lpkh;
.super Landroid/inputmethodservice/InputMethodService$InputMethodImpl;
.source "PG"


# instance fields
.field final synthetic a:Lpki;

.field private b:Z


# direct methods
.method public constructor <init>(Lpki;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpkh;->a:Lpki;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Landroid/inputmethodservice/InputMethodService$InputMethodImpl;-><init>(Landroid/inputmethodservice/InputMethodService;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final attachToken(Landroid/os/IBinder;)V
    .locals 11

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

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
    const/16 v1, 0xca7

    .line 10
    .line 11
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$GoogleInputMethodImpl"

    .line 12
    .line 13
    const-string v3, "attachToken"

    .line 14
    .line 15
    const-string v9, "GoogleInputMethodService.java"

    .line 16
    .line 17
    invoke-interface {v0, v2, v3, v1, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lpkh;->a:Lpki;

    .line 27
    .line 28
    iget-boolean v0, v0, Lpki;->E:Z

    .line 29
    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    :try_start_0
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService$InputMethodImpl;->attachToken(Landroid/os/IBinder;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :catch_0
    move-exception v0

    .line 37
    move-object v10, v0

    .line 38
    sget-object v0, Lpki;->d:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    const-string v7, "attachToken"

    .line 45
    .line 46
    const/16 v8, 0xcaf

    .line 47
    .line 48
    const-string v5, "Failed to show window in attachToken()"

    .line 49
    .line 50
    const-string v6, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$GoogleInputMethodImpl"

    .line 51
    .line 52
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 53
    .line 54
    .line 55
    instance-of v0, v10, Landroid/view/WindowManager$InvalidDisplayException;

    .line 56
    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    :goto_0
    const/4 v0, 0x1

    .line 60
    iput-boolean v0, p0, Lpkh;->b:Z

    .line 61
    .line 62
    iget-object p0, p0, Lpkh;->a:Lpki;

    .line 63
    .line 64
    iget-object v0, p0, Lpki;->m:Lpiq;

    .line 65
    .line 66
    invoke-virtual {v0, p1}, Lpiq;->ae(Landroid/os/IBinder;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0}, Lpki;->aj()Lpkk;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    new-instance v0, Lpjv;

    .line 78
    .line 79
    const/4 v1, 0x2

    .line 80
    invoke-direct {v0, v1, p0}, Lpjv;-><init>(ILpjg;)V

    .line 81
    .line 82
    .line 83
    const-string p0, "ServiceLifecycleNotification.notifyBound->NotificationCenter.notify"

    .line 84
    .line 85
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    :try_start_1
    invoke-virtual {p1, v0}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 89
    .line 90
    .line 91
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 92
    .line 93
    .line 94
    :cond_0
    return-void

    .line 95
    :catchall_0
    move-exception v0

    .line 96
    move-object p0, v0

    .line 97
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 98
    .line 99
    .line 100
    throw p0

    .line 101
    :cond_1
    const/4 p1, 0x0

    .line 102
    iput-boolean p1, p0, Lpkh;->b:Z

    .line 103
    .line 104
    throw v10
.end method

.method public final bindInput(Landroid/view/inputmethod/InputBinding;)V
    .locals 6

    .line 1
    :try_start_0
    invoke-super {p0, p1}, Landroid/inputmethodservice/InputMethodService$InputMethodImpl;->bindInput(Landroid/view/inputmethod/InputBinding;)V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catch_0
    move-exception v0

    .line 6
    move-object v5, v0

    .line 7
    sget-object p0, Lpki;->d:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/16 v3, 0xcc3

    .line 14
    .line 15
    const-string v4, "GoogleInputMethodService.java"

    .line 16
    .line 17
    const-string v1, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$GoogleInputMethodImpl"

    .line 18
    .line 19
    const-string v2, "bindInput"

    .line 20
    .line 21
    invoke-static/range {v0 .. v5}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-void
.end method

.method public final hideSoftInput(ILandroid/os/ResultReceiver;)V
    .locals 7

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

    .line 2
    .line 3
    sget-object v0, Lpki;->e:Locc;

    .line 4
    .line 5
    const-string v1, "InputMethod.hideSoftInput(%d, <resultReceiver>)"

    .line 6
    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v0, v1, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lpkh;->a:Lpki;

    .line 15
    .line 16
    iget-boolean v0, v0, Lpki;->E:Z

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    :try_start_0
    invoke-super {p0, p1, p2}, Landroid/inputmethodservice/InputMethodService$InputMethodImpl;->hideSoftInput(ILandroid/os/ResultReceiver;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :catch_0
    move-exception v0

    .line 25
    move-object v6, v0

    .line 26
    sget-object p0, Lpki;->d:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const/16 v4, 0xce8

    .line 33
    .line 34
    const-string v5, "GoogleInputMethodService.java"

    .line 35
    .line 36
    const-string v1, "Fail to hideSoftInput"

    .line 37
    .line 38
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$GoogleInputMethodImpl"

    .line 39
    .line 40
    const-string v3, "hideSoftInput"

    .line 41
    .line 42
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    :goto_0
    return-void
.end method

.method public final showSoftInput(ILandroid/os/ResultReceiver;)V
    .locals 3

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

    .line 2
    .line 3
    sget-object v0, Lpki;->e:Locc;

    .line 4
    .line 5
    const-string v1, "InputMethod.showSoftInput(%d, <resultReceiver>)"

    .line 6
    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v0, v1, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lpkh;->a:Lpki;

    .line 15
    .line 16
    iget-boolean v1, v0, Lpki;->E:Z

    .line 17
    .line 18
    if-nez v1, :cond_2

    .line 19
    .line 20
    iget-boolean v1, p0, Lpkh;->b:Z

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    iget-object v0, v0, Lpki;->W:Lpmf;

    .line 25
    .line 26
    and-int/lit8 v1, p1, 0x1

    .line 27
    .line 28
    const/4 v2, 0x1

    .line 29
    if-ne v1, v2, :cond_0

    .line 30
    .line 31
    iget v1, v0, Lpmf;->d:I

    .line 32
    .line 33
    add-int/2addr v1, v2

    .line 34
    iput v1, v0, Lpmf;->d:I

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    iget v1, v0, Lpmf;->e:I

    .line 38
    .line 39
    add-int/2addr v1, v2

    .line 40
    iput v1, v0, Lpmf;->e:I

    .line 41
    .line 42
    :goto_0
    invoke-super {p0, p1, p2}, Landroid/inputmethodservice/InputMethodService$InputMethodImpl;->showSoftInput(ILandroid/os/ResultReceiver;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    sget-object p0, Lpki;->d:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const/16 p1, 0xcd7

    .line 55
    .line 56
    const-string p2, "GoogleInputMethodService.java"

    .line 57
    .line 58
    const-string v0, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService$GoogleInputMethodImpl"

    .line 59
    .line 60
    const-string v1, "showSoftInput"

    .line 61
    .line 62
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Lxhd;

    .line 67
    .line 68
    const-string p1, "showSoftInput() is called before attachToken()"

    .line 69
    .line 70
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :cond_2
    :goto_1
    return-void
.end method
