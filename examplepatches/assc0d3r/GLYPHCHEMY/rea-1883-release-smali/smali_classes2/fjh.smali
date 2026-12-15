.class public final Lfjh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Landroid/content/Context;

.field public final c:Lsmo;

.field public final d:Lycf;

.field public volatile e:Lkrm;

.field public f:Landroid/view/inputmethod/EditorInfo;

.field public g:Z

.field public h:Lqge;

.field public final i:Lqhw;

.field public final j:Loki;

.field private final k:Lsmh;

.field private l:Lqpd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticVoiceInputHandlerWrapper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfjh;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Loki;Lsmh;Lsmo;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfjh;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lfjh;->i:Lqhw;

    .line 7
    .line 8
    iput-object p3, p0, Lfjh;->j:Loki;

    .line 9
    .line 10
    iput-object p4, p0, Lfjh;->k:Lsmh;

    .line 11
    .line 12
    iput-object p5, p0, Lfjh;->c:Lsmo;

    .line 13
    .line 14
    sget-object p1, Lnqi;->a:Lnqi;

    .line 15
    .line 16
    iput-object p1, p0, Lfjh;->d:Lycf;

    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    iput-object p1, p0, Lfjh;->e:Lkrm;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a()Lktg;
    .locals 0

    .line 1
    iget-object p0, p0, Lfjh;->e:Lkrm;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 6
    .line 7
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lkrx;->x:Lktg;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfjh;->f:Landroid/view/inputmethod/EditorInfo;

    .line 3
    .line 4
    iput-object v0, p0, Lfjh;->h:Lqge;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lfjh;->g:Z

    .line 8
    .line 9
    return-void
.end method

.method public final c()V
    .locals 7

    .line 1
    iget-object v0, p0, Lfjh;->j:Loki;

    .line 2
    .line 3
    invoke-virtual {v0}, Loki;->dB()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lkrm;

    .line 8
    .line 9
    iget-object v2, p0, Lfjh;->b:Landroid/content/Context;

    .line 10
    .line 11
    new-instance v3, Lfjg;

    .line 12
    .line 13
    invoke-direct {v3, p0, v0}, Lfjg;-><init>(Lfjh;Lmrd;)V

    .line 14
    .line 15
    .line 16
    new-instance v6, Lfbg;

    .line 17
    .line 18
    const/16 v0, 0xc

    .line 19
    .line 20
    invoke-direct {v6, p0, v0}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iget-object v4, p0, Lfjh;->k:Lsmh;

    .line 24
    .line 25
    iget-object v5, p0, Lfjh;->c:Lsmo;

    .line 26
    .line 27
    invoke-direct/range {v1 .. v6}, Lkrm;-><init>(Landroid/content/Context;Lsmi;Lsmh;Lsmo;Ljava/util/function/Consumer;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lfjh;->f:Landroid/view/inputmethod/EditorInfo;

    .line 31
    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    iget-boolean v2, p0, Lfjh;->g:Z

    .line 35
    .line 36
    invoke-virtual {v1, v0, v2}, Lkrm;->a(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 37
    .line 38
    .line 39
    :cond_0
    iget-object v0, p0, Lfjh;->h:Lqge;

    .line 40
    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    invoke-virtual {v1, v0}, Lkrm;->d(Lqge;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    iput-object v1, p0, Lfjh;->e:Lkrm;

    .line 47
    .line 48
    return-void
.end method

.method public final d(Lojj;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lfjh;->e:Lkrm;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0, p1}, Lkrm;->g(Lojj;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    :goto_0
    return p0
.end method

.method public final e()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lfjh;->e:Lkrm;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lkrm;->h()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final f(Lsme;)[B
    .locals 6

    .line 1
    iget-object p0, p0, Lfjh;->e:Lkrm;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_4

    .line 5
    .line 6
    sget-object v1, Lkrz;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Lxhd;

    .line 13
    .line 14
    const/16 v2, 0x103

    .line 15
    .line 16
    const-string v3, "VoiceInputManagerWrapper.java"

    .line 17
    .line 18
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/VoiceInputManagerWrapper"

    .line 19
    .line 20
    const-string v5, "getCachedData"

    .line 21
    .line 22
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lxhd;

    .line 27
    .line 28
    const-string v2, "getCachedData() [Lite] type: %s"

    .line 29
    .line 30
    invoke-interface {v1, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Lkrm;->e:Lkrz;

    .line 34
    .line 35
    invoke-virtual {p0}, Lkrz;->b()Lkrx;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    if-eqz p0, :cond_4

    .line 40
    .line 41
    iget-object p0, p0, Lkrx;->h:Lkqt;

    .line 42
    .line 43
    sget-object v1, Lsme;->a:Lsme;

    .line 44
    .line 45
    if-ne p1, v1, :cond_0

    .line 46
    .line 47
    invoke-virtual {p0}, Lkqt;->g()[B

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0

    .line 52
    :cond_0
    iget-object v1, p0, Lkqt;->g:Lkth;

    .line 53
    .line 54
    if-eqz v1, :cond_1

    .line 55
    .line 56
    invoke-interface {v1, p1}, Lkth;->m(Lsme;)[B

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    :cond_1
    sget-object v1, Lsme;->b:Lsme;

    .line 61
    .line 62
    if-ne p1, v1, :cond_3

    .line 63
    .line 64
    if-eqz v0, :cond_2

    .line 65
    .line 66
    array-length p1, v0

    .line 67
    if-lez p1, :cond_2

    .line 68
    .line 69
    iput-object v0, p0, Lkqt;->j:[B

    .line 70
    .line 71
    :cond_2
    iget-object p0, p0, Lkqt;->j:[B

    .line 72
    .line 73
    return-object p0

    .line 74
    :cond_3
    return-object v0

    .line 75
    :cond_4
    return-object v0
.end method

.method public final g(Lojj;)V
    .locals 4

    .line 1
    invoke-static {}, La;->ak()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lfjh;->d(Lojj;)Z

    .line 8
    .line 9
    .line 10
    goto :goto_1

    .line 11
    :cond_0
    iget-object v0, p0, Lfjh;->d:Lycf;

    .line 12
    .line 13
    new-instance v1, Lffi;

    .line 14
    .line 15
    const/4 v2, 0x3

    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-direct {v1, p0, p1, v2, v3}, Lffi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 18
    .line 19
    .line 20
    invoke-interface {v0, v1}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :goto_0
    :try_start_0
    invoke-interface {p0}, Lycb;->get()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Ljava/lang/Boolean;

    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    .line 32
    .line 33
    :catch_0
    :goto_1
    return-void

    .line 34
    :catch_1
    goto :goto_0
.end method
