.class public final Ljhd;
.super Lizj;
.source "PG"

# interfaces
.implements Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiKitchenBrowseExtension;
.implements Lpns;


# static fields
.field private static final p:Lxhg;


# instance fields
.field private final q:Lrfj;

.field private r:Ljwu;

.field private s:Lpoa;

.field private t:Lgmu;

.field private u:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljhd;->p:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lizj;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Ljhn;->b:Lomh;

    .line 5
    .line 6
    invoke-static {v0}, Lrfj;->a(Lomh;)Lrfj;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Ljhd;->q:Lrfj;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Ljhd;->u:Z

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final synthetic G()Lxaf;
    .locals 0

    .line 1
    invoke-static {}, Lgqi;->s()Lxaf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic H(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ljhd;->s:Lpoa;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    invoke-interface {p7, p4, p0, p0}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 11
    .line 12
    .line 13
    :goto_0
    return-void
.end method

.method public final synthetic K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    return-void
.end method

.method protected final ag()Ljwu;
    .locals 5

    .line 1
    iget-object v0, p0, Ljhd;->r:Ljwu;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljwu;

    .line 6
    .line 7
    iget-object v1, p0, Ljhd;->c:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    const/4 v3, 0x3

    .line 14
    const-string v4, "emoji_kitchen_browse_recent_queries_%s"

    .line 15
    .line 16
    invoke-direct {v0, v1, v4, v2, v3}, Ljwu;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/util/Locale;I)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Ljhd;->r:Ljwu;

    .line 20
    .line 21
    :cond_0
    return-object v0
.end method

.method protected final ai()Lqge;
    .locals 0

    .line 1
    iget-boolean p0, p0, Ljhd;->u:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lqge;->e:Lqge;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Lhab;->f:Lqge;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method protected final aj(Ljava/lang/String;Lxqk;)Lwze;
    .locals 8

    .line 1
    sget-object v3, Lojw;->c:Lojw;

    .line 2
    .line 3
    sget-object v7, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 4
    .line 5
    const-string v4, "search_query_type"

    .line 6
    .line 7
    const-string v0, "query"

    .line 8
    .line 9
    const-string v2, "activation_source"

    .line 10
    .line 11
    const-string v6, "active_emoji_kitchen_browse"

    .line 12
    .line 13
    move-object v1, p1

    .line 14
    move-object v5, p2

    .line 15
    invoke-static/range {v0 .. v7}, Lwze;->n(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method protected final aq()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method protected final b()I
    .locals 0

    .line 1
    const p0, 0x7f17004a

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final declared-synchronized fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ljhd;->q:Lrfj;

    .line 3
    .line 4
    invoke-virtual {v0}, Lrfj;->m()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x1

    .line 9
    const v2, 0x7f14030e

    .line 10
    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    if-eqz v0, :cond_3

    .line 14
    .line 15
    sget-object v0, Lgmj;->a:Lgmj;

    .line 16
    .line 17
    iget-object v4, p0, Ljhd;->t:Lgmu;

    .line 18
    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {v4, v0}, Lgmu;->a(Ljava/util/Locale;)Lgmj;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :cond_0
    invoke-virtual {v0}, Lgmj;->ordinal()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_3

    .line 34
    .line 35
    if-eq v0, v1, :cond_2

    .line 36
    .line 37
    const/4 v4, 0x2

    .line 38
    if-eq v0, v4, :cond_1

    .line 39
    .line 40
    const/4 v4, 0x3

    .line 41
    if-eq v0, v4, :cond_1

    .line 42
    .line 43
    const/4 v4, 0x4

    .line 44
    if-eq v0, v4, :cond_3

    .line 45
    .line 46
    const/4 v4, 0x5

    .line 47
    if-eq v0, v4, :cond_3

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    const v2, 0x7f14030c

    .line 51
    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_2
    :goto_0
    move v2, v3

    .line 55
    :cond_3
    :goto_1
    if-eqz v2, :cond_4

    .line 56
    .line 57
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    sget-object p2, Lnqi;->b:Lnqi;

    .line 62
    .line 63
    new-instance p3, Lagi;

    .line 64
    .line 65
    const/16 p4, 0xc

    .line 66
    .line 67
    invoke-direct {p3, p1, v2, p4}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 68
    .line 69
    .line 70
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 71
    .line 72
    const-wide/16 p4, 0xc8

    .line 73
    .line 74
    invoke-interface {p2, p3, p4, p5, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 75
    .line 76
    .line 77
    sget-object p1, Ljhd;->p:Lxhg;

    .line 78
    .line 79
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    check-cast p1, Lxhd;

    .line 84
    .line 85
    const-string p2, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseExtension"

    .line 86
    .line 87
    const-string p3, "onActivate"

    .line 88
    .line 89
    const-string p4, "EmojiKitchenBrowseExtension.java"

    .line 90
    .line 91
    const/16 p5, 0x5c

    .line 92
    .line 93
    invoke-interface {p1, p2, p3, p5, p4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    check-cast p1, Lxhd;

    .line 98
    .line 99
    const-string p2, "Failed to start search for unsupported languages."

    .line 100
    .line 101
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 102
    .line 103
    .line 104
    monitor-exit p0

    .line 105
    move v1, v3

    .line 106
    goto :goto_2

    .line 107
    :cond_4
    :try_start_1
    invoke-static {p4}, Lfhf;->aW(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    iput-boolean v0, p0, Ljhd;->u:Z

    .line 112
    .line 113
    invoke-super/range {p0 .. p5}, Lizj;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 114
    .line 115
    .line 116
    monitor-exit p0

    .line 117
    :goto_2
    return v1

    .line 118
    :goto_3
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 119
    throw p1

    .line 120
    :catchall_0
    move-exception v0

    .line 121
    move-object p1, v0

    .line 122
    goto :goto_3
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string v0, "EmojiKitchenBrowseExtension.onCreate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-super {p0, p1, p2}, Lizj;->gb(Landroid/content/Context;Lqkv;)V

    .line 7
    .line 8
    .line 9
    new-instance p2, Lpoa;

    .line 10
    .line 11
    const v0, 0x7f170049

    .line 12
    .line 13
    .line 14
    invoke-direct {p2, p0, p1, v0}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 15
    .line 16
    .line 17
    iput-object p2, p0, Ljhd;->s:Lpoa;

    .line 18
    .line 19
    invoke-static {p1}, Lgmu;->b(Landroid/content/Context;)Lgmu;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    iput-object p1, p0, Ljhd;->t:Lgmu;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "EmojiKitchenBrowsingExtension"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic hi(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final m(Lojj;)Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhec;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-super {p0, p1}, Lizj;->m(Lojj;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    :goto_0
    return p0
.end method

.method protected final bridge synthetic t()Ljava/lang/CharSequence;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const v0, 0x7f140502

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method protected final v()V
    .locals 1

    .line 1
    invoke-super {p0}, Lizj;->v()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Ljhd;->r:Ljwu;

    .line 6
    .line 7
    return-void
.end method

.method protected final w()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
