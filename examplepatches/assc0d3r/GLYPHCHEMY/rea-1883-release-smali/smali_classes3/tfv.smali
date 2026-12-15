.class public final Ltfv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lspw;


# instance fields
.field public final synthetic a:Ltfx;


# direct methods
.method public constructor <init>(Ltfx;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltfv;->a:Ltfx;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 2
    .line 3
    iget-object p0, p0, Ltfx;->q:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final b(Ljava/util/Locale;)V
    .locals 5

    .line 1
    sget-object v0, Ltfx;->a:Lxhg;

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
    const/16 v1, 0x284

    .line 10
    .line 11
    const-string v2, "Oration.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration$OrationAsrEventProcessor"

    .line 14
    .line 15
    const-string v4, "handleCurrentLanguageConfirmed"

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
    const-string v1, "handleCurrentLanguageConfirmed %s [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Ltft;

    .line 29
    .line 30
    const/4 v1, 0x2

    .line 31
    invoke-direct {v0, p0, p1, v1}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 35
    .line 36
    const-string p1, "Handling current language confirmed"

    .line 37
    .line 38
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final c(Ljava/util/Locale;)V
    .locals 5

    .line 1
    sget-object v0, Ltfx;->a:Lxhg;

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
    const/16 v1, 0x275

    .line 10
    .line 11
    const-string v2, "Oration.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration$OrationAsrEventProcessor"

    .line 14
    .line 15
    const-string v4, "handleLanguageSwitch"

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
    const-string v1, "handleLanguageSwitch %s [SD]"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Ltft;

    .line 29
    .line 30
    const/4 v1, 0x4

    .line 31
    invoke-direct {v0, p0, p1, v1}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 35
    .line 36
    const-string p1, "Handling language switch"

    .line 37
    .line 38
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final d(Lkyz;)V
    .locals 3

    .line 1
    new-instance v0, Ltft;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, p0, p1, v1, v2}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 9
    .line 10
    const-string p1, "Handling latency event"

    .line 11
    .line 12
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    new-instance v0, Ltfh;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p0, v1}, Ltfh;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 8
    .line 9
    const-string v1, "Handling recognizer ready"

    .line 10
    .line 11
    invoke-virtual {p0, v1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final f(ZLj$/util/Optional;)V
    .locals 6

    .line 1
    sget-object v0, Ltfx;->a:Lxhg;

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
    const/16 v1, 0x294

    .line 10
    .line 11
    const-string v2, "Oration.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/Oration$OrationAsrEventProcessor"

    .line 14
    .line 15
    const-string v4, "handleSetIsLangIdThinking"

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
    const-string v1, "handleSetIsLangIdThinking %s [SD]"

    .line 24
    .line 25
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    new-instance v0, Lfjf;

    .line 33
    .line 34
    const/16 v4, 0xe

    .line 35
    .line 36
    const/4 v5, 0x0

    .line 37
    move-object v1, p0

    .line 38
    move v2, p1

    .line 39
    move-object v3, p2

    .line 40
    invoke-direct/range {v0 .. v5}, Lfjf;-><init>(Ljava/lang/Object;ZLjava/lang/Object;I[B)V

    .line 41
    .line 42
    .line 43
    iget-object p0, v1, Ltfv;->a:Ltfx;

    .line 44
    .line 45
    const-string p1, "Handling setting thinking state"

    .line 46
    .line 47
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 48
    .line 49
    .line 50
    return-void
.end method

.method public final g(Lspv;)V
    .locals 3

    .line 1
    new-instance v0, Ltft;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, p0, p1, v1, v2}, Ltft;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 9
    .line 10
    const-string p1, "Handling transcription"

    .line 11
    .line 12
    invoke-virtual {p0, p1, v0}, Ltfx;->a(Ljava/lang/String;Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final h(Lspt;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Lspt;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x0

    .line 6
    packed-switch p1, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_0
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 11
    .line 12
    sget-object p1, Ltfw;->h:Ltfw;

    .line 13
    .line 14
    invoke-virtual {p0, p1, v0}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_1
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 19
    .line 20
    sget-object p1, Ltfw;->g:Ltfw;

    .line 21
    .line 22
    invoke-virtual {p0, p1, v0}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :pswitch_2
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 27
    .line 28
    sget-object p1, Ltfw;->f:Ltfw;

    .line 29
    .line 30
    invoke-virtual {p0, p1, v0}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :pswitch_3
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 35
    .line 36
    sget-object p1, Ltfw;->e:Ltfw;

    .line 37
    .line 38
    invoke-virtual {p0, p1, v0}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_4
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 43
    .line 44
    sget-object p1, Ltfw;->d:Ltfw;

    .line 45
    .line 46
    invoke-virtual {p0, p1, v0}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :pswitch_5
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 51
    .line 52
    sget-object p1, Ltfw;->c:Ltfw;

    .line 53
    .line 54
    invoke-virtual {p0, p1, v0}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :pswitch_6
    iget-object p0, p0, Ltfv;->a:Ltfx;

    .line 59
    .line 60
    sget-object p1, Ltfw;->a:Ltfw;

    .line 61
    .line 62
    invoke-virtual {p0, p1, v0}, Ltfx;->b(Ltfw;Ljava/lang/Throwable;)V

    .line 63
    .line 64
    .line 65
    :goto_0
    return-void

    .line 66
    nop

    .line 67
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
