.class public final Lhip;
.super Lhix;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private b:Lhje;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingOfflineSuperpacks"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhip;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfza;Ljava/util/concurrent/ExecutorService;Lhin;)V
    .locals 1

    .line 1
    const-string v0, "handwriting_recognition_offline"

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, p3, v0}, Lhix;-><init>(Lfza;Ljava/util/concurrent/ExecutorService;Lhin;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lhix;->m()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final b()Lhiv;
    .locals 0

    .line 1
    sget-object p0, Lhiv;->b:Lhiv;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "local://handwriting.superpack_manifest.local.json"

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lhix;->o()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lhip;->b:Lhje;

    .line 8
    .line 9
    invoke-virtual {v0}, Lhje;->e()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    sget-object p0, Lhip;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const/16 v0, 0x50

    .line 24
    .line 25
    const-string v1, "HandwritingOfflineSuperpacks.java"

    .line 26
    .line 27
    const-string v2, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingOfflineSuperpacks"

    .line 28
    .line 29
    const-string v3, "syncInternal"

    .line 30
    .line 31
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const-string v0, "no bundled lm for handwriting."

    .line 38
    .line 39
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-virtual {p0}, Lhix;->j()Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    new-instance v1, Lhio;

    .line 48
    .line 49
    const/4 v2, 0x0

    .line 50
    const/4 v3, 0x2

    .line 51
    invoke-direct {v1, p0, v3, v2}, Lhio;-><init>(Lhip;I[B)V

    .line 52
    .line 53
    .line 54
    iget-object v2, p0, Lhip;->h:Ljava/util/concurrent/ExecutorService;

    .line 55
    .line 56
    invoke-static {v0, v1, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    new-instance v1, Lhio;

    .line 65
    .line 66
    const/4 v4, 0x0

    .line 67
    invoke-direct {v1, p0, v4}, Lhio;-><init>(Lhip;I)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    new-instance v1, Lhaq;

    .line 75
    .line 76
    invoke-direct {v1, p0, v3}, Lhaq;-><init>(Lhip;I)V

    .line 77
    .line 78
    .line 79
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 80
    .line 81
    .line 82
    :cond_1
    :goto_0
    return-void
.end method

.method public final e()Lfzt;
    .locals 4

    .line 1
    new-instance v0, Lhje;

    .line 2
    .line 3
    sget-object v1, Lskp;->b:Lskp;

    .line 4
    .line 5
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    iget-object v2, v2, Lnqa;->b:Lycf;

    .line 10
    .line 11
    iget-object v3, p0, Lhix;->j:Ljava/lang/String;

    .line 12
    .line 13
    invoke-direct {v0, v1, v3, v2}, Lhje;-><init>(Lskp;Ljava/lang/String;Lyce;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lhip;->b:Lhje;

    .line 17
    .line 18
    new-instance v0, Lfzs;

    .line 19
    .line 20
    invoke-direct {v0, v3}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Lhip;->b:Lhje;

    .line 24
    .line 25
    invoke-virtual {v0, p0}, Lfzs;->a(Lulk;)V

    .line 26
    .line 27
    .line 28
    const/16 p0, 0x1f4

    .line 29
    .line 30
    iput p0, v0, Lfzs;->e:I

    .line 31
    .line 32
    iput p0, v0, Lfzs;->f:I

    .line 33
    .line 34
    new-instance p0, Lfzt;

    .line 35
    .line 36
    invoke-direct {p0, v0}, Lfzt;-><init>(Lfzs;)V

    .line 37
    .line 38
    .line 39
    return-object p0
.end method
