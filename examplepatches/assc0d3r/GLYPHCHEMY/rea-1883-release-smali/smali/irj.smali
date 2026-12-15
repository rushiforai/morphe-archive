.class public final Lirj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqlj;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lsmi;

.field public final d:Litc;

.field public final e:Lwsj;

.field public final f:Lkrl;

.field public g:Lkqn;

.field public volatile h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

.field public i:Liqr;

.field public j:Landroid/view/inputmethod/EditorInfo;

.field public k:Z

.field public final l:Lqkr;

.field public m:Lvon;

.field public final n:Llut;

.field private final o:Lsmh;

.field private final p:Lkpa;

.field private final q:Lirw;

.field private r:Lskw;

.field private s:Ljava/lang/String;

.field private t:Ljava/util/concurrent/ScheduledFuture;

.field private final u:Lqkx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lirj;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsmi;Lkrl;Llut;Litc;Lwsj;Lsmh;Lkpa;Lirw;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Liqn;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-direct {v0, p0, v1}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 8
    .line 9
    .line 10
    new-instance v1, Lqkr;

    .line 11
    .line 12
    const-class v2, Lhwe;

    .line 13
    .line 14
    invoke-direct {v1, v2, v0}, Lqkr;-><init>(Ljava/lang/Class;Ljava/util/function/BiConsumer;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lirj;->l:Lqkr;

    .line 18
    .line 19
    new-instance v0, Liqn;

    .line 20
    .line 21
    const/4 v1, 0x3

    .line 22
    invoke-direct {v0, p0, v1}, Liqn;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    new-instance v1, Lqkx;

    .line 26
    .line 27
    new-instance v3, Lqkw;

    .line 28
    .line 29
    invoke-direct {v3, v0}, Lqkw;-><init>(Ljava/util/function/BiConsumer;)V

    .line 30
    .line 31
    .line 32
    invoke-direct {v1, v2, v3}, Lqkx;-><init>(Ljava/lang/Class;Lqkw;)V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lirj;->u:Lqkx;

    .line 36
    .line 37
    iput-object p1, p0, Lirj;->b:Landroid/content/Context;

    .line 38
    .line 39
    iput-object p2, p0, Lirj;->c:Lsmi;

    .line 40
    .line 41
    iput-object p4, p0, Lirj;->n:Llut;

    .line 42
    .line 43
    iput-object p5, p0, Lirj;->d:Litc;

    .line 44
    .line 45
    iput-object p6, p0, Lirj;->e:Lwsj;

    .line 46
    .line 47
    iput-object p7, p0, Lirj;->o:Lsmh;

    .line 48
    .line 49
    iput-object p3, p0, Lirj;->f:Lkrl;

    .line 50
    .line 51
    const/4 p1, 0x0

    .line 52
    iput-object p1, p0, Lirj;->g:Lkqn;

    .line 53
    .line 54
    iput-object p8, p0, Lirj;->p:Lkpa;

    .line 55
    .line 56
    iput-object p9, p0, Lirj;->q:Lirw;

    .line 57
    .line 58
    return-void
.end method

.method private final m()V
    .locals 2

    .line 1
    iget-object v0, p0, Lirj;->t:Ljava/util/concurrent/ScheduledFuture;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lirj;->t:Ljava/util/concurrent/ScheduledFuture;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final n()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lirj;->j:Landroid/view/inputmethod/EditorInfo;

    .line 3
    .line 4
    iput-object v0, p0, Lirj;->r:Lskw;

    .line 5
    .line 6
    iput-object v0, p0, Lirj;->s:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lirj;->u:Lqkx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqkx;->c()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lirj;->j()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lirj;->i:Liqr;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    move-object v2, v0

    .line 15
    check-cast v2, Liqx;

    .line 16
    .line 17
    invoke-virtual {v2}, Liqx;->n()V

    .line 18
    .line 19
    .line 20
    iget-object v2, v2, Liqx;->e:Lhwf;

    .line 21
    .line 22
    invoke-interface {v2, v0}, Lhwf;->T(Lhwd;)V

    .line 23
    .line 24
    .line 25
    iput-object v1, p0, Lirj;->i:Liqr;

    .line 26
    .line 27
    :cond_0
    invoke-virtual {p1, v1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->n(Liqr;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lirj;->d()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lirj;->b:Landroid/content/Context;

    .line 5
    .line 6
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const-class v1, Lhwe;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lhwf;

    .line 17
    .line 18
    iget-object v1, p0, Lirj;->i:Liqr;

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    invoke-interface {v0, v1}, Lhwf;->I(Lhwd;)V

    .line 25
    .line 26
    .line 27
    iget-object v1, p0, Lirj;->i:Liqr;

    .line 28
    .line 29
    iget-object v2, p0, Lirj;->j:Landroid/view/inputmethod/EditorInfo;

    .line 30
    .line 31
    invoke-virtual {p0}, Lirj;->l()Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    invoke-interface {v1, v0, v2, v3}, Liqr;->k(Lhwf;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lirj;->i:Liqr;

    .line 39
    .line 40
    invoke-virtual {p0}, Lirj;->l()Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    invoke-interface {v0, p0}, Liqr;->p(Z)V

    .line 45
    .line 46
    .line 47
    :cond_0
    return-void
.end method

.method public final c(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;Lhwf;)V
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lirj;->a(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lirj;->e:Lwsj;

    .line 5
    .line 6
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Lipm;

    .line 11
    .line 12
    iget-object v0, v0, Lipm;->j:Lkyd;

    .line 13
    .line 14
    invoke-static {v0}, Lvki;->bf(Lkyd;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object p0, Lirj;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const/16 p2, 0x12f

    .line 29
    .line 30
    const-string v0, "NgaVoiceInputHandler.java"

    .line 31
    .line 32
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 33
    .line 34
    const-string v2, "mayInitGenAiVoiceEditManager"

    .line 35
    .line 36
    invoke-interface {p0, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Lxhd;

    .line 41
    .line 42
    const-string p2, "GenAI voice edit is not supported. [SDG]"

    .line 43
    .line 44
    invoke-interface {p0, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    const/4 p0, 0x0

    .line 48
    invoke-virtual {p1, p0}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->n(Liqr;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    iget-object v0, p0, Lirj;->b:Landroid/content/Context;

    .line 53
    .line 54
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    const-class v2, Liqq;

    .line 59
    .line 60
    invoke-static {v1, v2}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    check-cast v1, Liqq;

    .line 65
    .line 66
    invoke-interface {v1}, Liqq;->bj()V

    .line 67
    .line 68
    .line 69
    iget-object v1, p0, Lirj;->d:Litc;

    .line 70
    .line 71
    iget-object v2, p0, Lirj;->c:Lsmi;

    .line 72
    .line 73
    invoke-interface {v2}, Lsmi;->e()Lqhw;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    new-instance v3, Liqx;

    .line 78
    .line 79
    invoke-direct {v3, v0, p2, v1, v2}, Liqx;-><init>(Landroid/content/Context;Lhwf;Litc;Lqhw;)V

    .line 80
    .line 81
    .line 82
    iput-object v3, p0, Lirj;->i:Liqr;

    .line 83
    .line 84
    invoke-interface {p2, v3}, Lhwf;->I(Lhwd;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, v3}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->n(Liqr;)V

    .line 88
    .line 89
    .line 90
    iget-object p1, p0, Lirj;->j:Landroid/view/inputmethod/EditorInfo;

    .line 91
    .line 92
    invoke-virtual {p0}, Lirj;->l()Z

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    invoke-interface {v3, p2, p1, v0}, Liqr;->k(Lhwf;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0}, Lirj;->l()Z

    .line 100
    .line 101
    .line 102
    move-result p1

    .line 103
    invoke-interface {v3, p1}, Liqr;->p(Z)V

    .line 104
    .line 105
    .line 106
    iget-object p0, p0, Lirj;->u:Lqkx;

    .line 107
    .line 108
    sget-object p1, Lnqi;->a:Lnqi;

    .line 109
    .line 110
    invoke-virtual {p0, p1}, Lqkx;->d(Ljava/util/concurrent/Executor;)V

    .line 111
    .line 112
    .line 113
    :goto_0
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d()V
    .locals 13

    .line 1
    iget-object v7, p0, Lirj;->j:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz v7, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 6
    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    sget-object v0, Lirj;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    const/16 v1, 0x10c

    .line 18
    .line 19
    const-string v2, "NgaVoiceInputHandler.java"

    .line 20
    .line 21
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 22
    .line 23
    const-string v4, "maybeCreateInputManager"

    .line 24
    .line 25
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v1, "VoiceInputHandler:activating [SDG]"

    .line 32
    .line 33
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    new-instance v5, Lirn;

    .line 37
    .line 38
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    iget-object v1, p0, Lirj;->b:Landroid/content/Context;

    .line 42
    .line 43
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    const-class v2, Liri;

    .line 48
    .line 49
    invoke-static {v0, v2}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Liri;

    .line 54
    .line 55
    invoke-interface {v0}, Liri;->aF()Ltjc;

    .line 56
    .line 57
    .line 58
    move-result-object v12

    .line 59
    iget-object v2, p0, Lirj;->c:Lsmi;

    .line 60
    .line 61
    iget-object v3, p0, Lirj;->q:Lirw;

    .line 62
    .line 63
    iget-object v4, p0, Lirj;->n:Llut;

    .line 64
    .line 65
    iget-object v6, p0, Lirj;->o:Lsmh;

    .line 66
    .line 67
    iget-object v8, p0, Lirj;->d:Litc;

    .line 68
    .line 69
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 70
    .line 71
    new-instance v9, Lirm;

    .line 72
    .line 73
    invoke-direct {v9}, Lirm;-><init>()V

    .line 74
    .line 75
    .line 76
    iget-object v10, p0, Lirj;->p:Lkpa;

    .line 77
    .line 78
    iget-object v11, p0, Lirj;->e:Lwsj;

    .line 79
    .line 80
    invoke-direct/range {v0 .. v12}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;-><init>(Landroid/content/Context;Lsmi;Lirw;Llut;Lirn;Lsmh;Landroid/view/inputmethod/EditorInfo;Litc;Lirm;Lkpa;Lwsj;Ltjc;)V

    .line 81
    .line 82
    .line 83
    iput-object v0, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 84
    .line 85
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    const-class v2, Lhwe;

    .line 90
    .line 91
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, Lhwf;

    .line 96
    .line 97
    if-eqz v1, :cond_0

    .line 98
    .line 99
    invoke-virtual {p0, v0, v1}, Lirj;->c(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;Lhwf;)V

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_0
    iget-object v1, p0, Lirj;->l:Lqkr;

    .line 104
    .line 105
    sget-object v2, Lnqi;->a:Lnqi;

    .line 106
    .line 107
    invoke-virtual {v1, v2}, Lqkr;->d(Ljava/util/concurrent/Executor;)V

    .line 108
    .line 109
    .line 110
    :goto_0
    invoke-virtual {p0}, Lirj;->l()Z

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    if-eqz p0, :cond_1

    .line 115
    .line 116
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->o()V

    .line 117
    .line 118
    .line 119
    :cond_1
    iget-object p0, v0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->j:Lj$/util/Optional;

    .line 120
    .line 121
    new-instance v1, Liqz;

    .line 122
    .line 123
    const/4 v2, 0x2

    .line 124
    invoke-direct {v1, v0, v2}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 125
    .line 126
    .line 127
    const/4 v0, 0x1

    .line 128
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 129
    .line 130
    .line 131
    move-result v3

    .line 132
    if-ne v0, v3, :cond_2

    .line 133
    .line 134
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    iget-object v0, v1, Liqz;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Lhez;

    .line 141
    .line 142
    invoke-virtual {p0, v2}, Lhez;->h(I)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {p0, v0}, Lhez;->f(Lhgm;)V

    .line 146
    .line 147
    .line 148
    :cond_2
    return-void
.end method

.method public final e(Landroid/view/inputmethod/EditorInfo;)V
    .locals 5

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lphf;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lphf;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object v0, v0, Lphf;->a:Lpho;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move-object v0, v1

    .line 20
    :goto_0
    sget-object v2, Lipj;->x:Lomh;

    .line 21
    .line 22
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_4

    .line 33
    .line 34
    invoke-direct {p0}, Lirj;->m()V

    .line 35
    .line 36
    .line 37
    iget-object v2, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 38
    .line 39
    if-eqz v2, :cond_4

    .line 40
    .line 41
    iget-object v2, p0, Lirj;->j:Landroid/view/inputmethod/EditorInfo;

    .line 42
    .line 43
    const/4 v3, 0x0

    .line 44
    invoke-static {v2, p1, v3}, Lodi;->ag(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    if-eqz v2, :cond_3

    .line 49
    .line 50
    if-eqz v0, :cond_1

    .line 51
    .line 52
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    goto :goto_1

    .line 57
    :cond_1
    move-object v0, v1

    .line 58
    move-object v2, v0

    .line 59
    :goto_1
    if-eqz v0, :cond_2

    .line 60
    .line 61
    invoke-interface {v0}, Lpho;->q()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    goto :goto_2

    .line 66
    :cond_2
    move-object v3, v1

    .line 67
    :goto_2
    iget-object v4, p0, Lirj;->r:Lskw;

    .line 68
    .line 69
    invoke-static {v4, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v2

    .line 73
    if-eqz v2, :cond_3

    .line 74
    .line 75
    iget-object v2, p0, Lirj;->s:Ljava/lang/String;

    .line 76
    .line 77
    invoke-static {v2, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v2

    .line 81
    if-nez v2, :cond_4

    .line 82
    .line 83
    :cond_3
    sget-object v2, Lsna;->L:Lsna;

    .line 84
    .line 85
    invoke-virtual {p0, v2}, Lirj;->h(Lsna;)V

    .line 86
    .line 87
    .line 88
    :cond_4
    iput-object p1, p0, Lirj;->j:Landroid/view/inputmethod/EditorInfo;

    .line 89
    .line 90
    if-eqz v0, :cond_5

    .line 91
    .line 92
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    iput-object p1, p0, Lirj;->r:Lskw;

    .line 97
    .line 98
    invoke-interface {v0}, Lpho;->q()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    iput-object p1, p0, Lirj;->s:Ljava/lang/String;

    .line 103
    .line 104
    goto :goto_3

    .line 105
    :cond_5
    iput-object v1, p0, Lirj;->r:Lskw;

    .line 106
    .line 107
    iput-object v1, p0, Lirj;->s:Ljava/lang/String;

    .line 108
    .line 109
    :goto_3
    return-void
.end method

.method public final f(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lirj;->e(Landroid/view/inputmethod/EditorInfo;)V

    .line 2
    .line 3
    .line 4
    iput-boolean p2, p0, Lirj;->k:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lirj;->d()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final g(Lsna;)V
    .locals 6

    .line 1
    sget-object v0, Lipj;->x:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_1

    .line 15
    .line 16
    iget-object v0, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->d(Z)V

    .line 21
    .line 22
    .line 23
    :cond_0
    invoke-direct {p0}, Lirj;->m()V

    .line 24
    .line 25
    .line 26
    sget-object v0, Lnqi;->a:Lnqi;

    .line 27
    .line 28
    new-instance v1, Liov;

    .line 29
    .line 30
    const/4 v2, 0x6

    .line 31
    invoke-direct {v1, p0, p1, v2}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    const-wide/16 v2, 0x4e20

    .line 35
    .line 36
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 37
    .line 38
    invoke-interface {v0, v1, v2, v3, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iput-object p1, p0, Lirj;->t:Ljava/util/concurrent/ScheduledFuture;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    sget-object v0, Lirj;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxhd;

    .line 52
    .line 53
    const/16 v2, 0x165

    .line 54
    .line 55
    const-string v3, "NgaVoiceInputHandler.java"

    .line 56
    .line 57
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 58
    .line 59
    const-string v5, "shutdownInternalLegacy"

    .line 60
    .line 61
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lxhd;

    .line 66
    .line 67
    const-string v2, "VoiceInputHandler:deactivating with reason: %s [SDG]"

    .line 68
    .line 69
    invoke-interface {v0, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    iget-object p1, p0, Lirj;->d:Litc;

    .line 73
    .line 74
    invoke-interface {p1}, Litc;->b()V

    .line 75
    .line 76
    .line 77
    iget-object p1, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 78
    .line 79
    if-eqz p1, :cond_2

    .line 80
    .line 81
    invoke-virtual {p0, p1}, Lirj;->a(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->c()V

    .line 85
    .line 86
    .line 87
    :cond_2
    const/4 p1, 0x0

    .line 88
    iput-object p1, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 89
    .line 90
    invoke-direct {p0}, Lirj;->n()V

    .line 91
    .line 92
    .line 93
    iput-boolean v1, p0, Lirj;->k:Z

    .line 94
    .line 95
    :goto_0
    return-void
.end method

.method public final h(Lsna;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v1, Lirj;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Lxhd;

    .line 12
    .line 13
    const/16 v2, 0x174

    .line 14
    .line 15
    const-string v3, "NgaVoiceInputHandler.java"

    .line 16
    .line 17
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 18
    .line 19
    const-string v5, "shutdownInternal"

    .line 20
    .line 21
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lxhd;

    .line 26
    .line 27
    const-string v2, "VoiceInputHandler:deactivating with reason: %s [SDG]"

    .line 28
    .line 29
    invoke-interface {v1, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lirj;->d:Litc;

    .line 33
    .line 34
    invoke-interface {p1}, Litc;->b()V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0, v0}, Lirj;->a(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->c()V

    .line 41
    .line 42
    .line 43
    const/4 p1, 0x0

    .line 44
    iput-object p1, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 45
    .line 46
    :cond_0
    invoke-direct {p0}, Lirj;->n()V

    .line 47
    .line 48
    .line 49
    const/4 p1, 0x0

    .line 50
    iput-boolean p1, p0, Lirj;->k:Z

    .line 51
    .line 52
    return-void
.end method

.method public final i(Lsmj;)V
    .locals 8

    .line 1
    sget-object v0, Lirj;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x29e

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 12
    .line 13
    const-string v4, "stopVoiceInput"

    .line 14
    .line 15
    const-string v5, "NgaVoiceInputHandler.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "StopVoiceInput: %s [SDG]"

    .line 24
    .line 25
    invoke-interface {v1, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 29
    .line 30
    if-eqz v1, :cond_4

    .line 31
    .line 32
    invoke-virtual {p1}, Lsmj;->ordinal()I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    if-eqz p1, :cond_2

    .line 37
    .line 38
    const/4 v0, 0x3

    .line 39
    if-eq p1, v0, :cond_1

    .line 40
    .line 41
    const/4 v0, 0x4

    .line 42
    if-eq p1, v0, :cond_0

    .line 43
    .line 44
    const/4 v0, 0x5

    .line 45
    if-eq p1, v0, :cond_1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->i()V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lirj;->d:Litc;

    .line 52
    .line 53
    sget-object p1, Lkyp;->e:Lkyp;

    .line 54
    .line 55
    invoke-interface {p0, p1}, Litc;->i(Lkyp;)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    const/4 p1, 0x0

    .line 60
    invoke-virtual {v1, p1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->d(Z)V

    .line 61
    .line 62
    .line 63
    iget-object p0, p0, Lirj;->d:Litc;

    .line 64
    .line 65
    invoke-interface {p0}, Litc;->a()V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_2
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->i()V

    .line 70
    .line 71
    .line 72
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->r:Lj$/time/Instant;

    .line 77
    .line 78
    const-wide/16 v6, 0x2

    .line 79
    .line 80
    invoke-static {v6, v7}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    invoke-virtual {v1, v2}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    invoke-virtual {p1, v1}, Lj$/time/Instant;->isBefore(Lj$/time/Instant;)Z

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    if-nez p1, :cond_3

    .line 93
    .line 94
    iget-object p0, p0, Lirj;->d:Litc;

    .line 95
    .line 96
    sget-object p1, Lkyp;->c:Lkyp;

    .line 97
    .line 98
    invoke-interface {p0, p1}, Litc;->i(Lkyp;)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Lxhd;

    .line 107
    .line 108
    const/16 p1, 0x2ad

    .line 109
    .line 110
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Lxhd;

    .line 115
    .line 116
    const-string p1, "Ignoring cursor change [SDG]"

    .line 117
    .line 118
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    :cond_4
    :goto_0
    return-void
.end method

.method public final j()V
    .locals 0

    .line 1
    iget-object p0, p0, Lirj;->l:Lqkr;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqkr;->c()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final k(Lipm;)Z
    .locals 7

    .line 1
    invoke-virtual {p1}, Lipm;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_d

    .line 7
    .line 8
    invoke-virtual {p1}, Lipm;->c()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v2, 0x0

    .line 13
    const-string v3, "canHandleLaunchVoice"

    .line 14
    .line 15
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 16
    .line 17
    const-string v5, "NgaVoiceInputHandler.java"

    .line 18
    .line 19
    if-nez v0, :cond_b

    .line 20
    .line 21
    iget-object v0, p1, Lipm;->i:Lkxf;

    .line 22
    .line 23
    iget-boolean v0, v0, Lkxf;->g:Z

    .line 24
    .line 25
    if-eqz v0, :cond_a

    .line 26
    .line 27
    iget-boolean v0, p1, Lipm;->b:Z

    .line 28
    .line 29
    if-eqz v0, :cond_9

    .line 30
    .line 31
    invoke-static {}, Laakf;->l()Lpho;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    sget-object p0, Lirj;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lxhd;

    .line 44
    .line 45
    const/16 p1, 0x1e3

    .line 46
    .line 47
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Lxhd;

    .line 52
    .line 53
    const-string p1, "handleLaunchVoice - primary locale is null. [SDG]"

    .line 54
    .line 55
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    goto/16 :goto_0

    .line 59
    .line 60
    :cond_0
    iget-object p1, p1, Lipm;->k:Lwze;

    .line 61
    .line 62
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    invoke-virtual {p1, v6}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    check-cast p1, Lkxh;

    .line 71
    .line 72
    if-nez p1, :cond_1

    .line 73
    .line 74
    sget-object p0, Lirj;->a:Lxhg;

    .line 75
    .line 76
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    check-cast p0, Lxhd;

    .line 81
    .line 82
    const/16 p1, 0x1ea

    .line 83
    .line 84
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    check-cast p0, Lxhd;

    .line 89
    .line 90
    const-string p1, "handleLaunchVoice - primary locale eligibility is nul. [SDG]"

    .line 91
    .line 92
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    goto/16 :goto_0

    .line 96
    .line 97
    :cond_1
    invoke-interface {v0}, Lpho;->q()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    const-string v6, "morse"

    .line 102
    .line 103
    invoke-virtual {v0, v6}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-eqz v0, :cond_2

    .line 108
    .line 109
    sget-object p0, Lirj;->a:Lxhg;

    .line 110
    .line 111
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    check-cast p0, Lxhd;

    .line 116
    .line 117
    const/16 p1, 0x1f0

    .line 118
    .line 119
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    check-cast p0, Lxhd;

    .line 124
    .line 125
    const-string p1, "handleLaunchVoice - primary locale variant is morse. [SDG]"

    .line 126
    .line 127
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    goto/16 :goto_0

    .line 131
    .line 132
    :cond_2
    sget-object v0, Lkxh;->b:Lkxh;

    .line 133
    .line 134
    if-eq p1, v0, :cond_3

    .line 135
    .line 136
    sget-object v0, Lkxh;->h:Lkxh;

    .line 137
    .line 138
    if-ne p1, v0, :cond_8

    .line 139
    .line 140
    iget-object v0, p0, Lirj;->n:Llut;

    .line 141
    .line 142
    invoke-virtual {v0}, Llut;->H()Z

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    if-nez v0, :cond_3

    .line 147
    .line 148
    sget-object v0, Lsnk;->Q:Lomh;

    .line 149
    .line 150
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    check-cast v0, Ljava/lang/Boolean;

    .line 155
    .line 156
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 157
    .line 158
    .line 159
    move-result v0

    .line 160
    if-eqz v0, :cond_8

    .line 161
    .line 162
    :cond_3
    iget-object p0, p0, Lirj;->b:Landroid/content/Context;

    .line 163
    .line 164
    new-instance p1, Lite;

    .line 165
    .line 166
    invoke-direct {p1, p0}, Lite;-><init>(Landroid/content/Context;)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {p1}, Lite;->a()Lesx;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    iget-boolean p1, p0, Lesx;->x:Z

    .line 174
    .line 175
    if-nez p1, :cond_7

    .line 176
    .line 177
    iget-boolean p1, p0, Lesx;->v:Z

    .line 178
    .line 179
    if-nez p1, :cond_6

    .line 180
    .line 181
    iget-boolean p1, p0, Lesx;->j:Z

    .line 182
    .line 183
    if-nez p1, :cond_5

    .line 184
    .line 185
    iget p0, p0, Lesx;->g:I

    .line 186
    .line 187
    sget-object p1, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 188
    .line 189
    sget-object p1, Lirj;->a:Lxhg;

    .line 190
    .line 191
    if-eqz p0, :cond_4

    .line 192
    .line 193
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object p1

    .line 197
    check-cast p1, Lxhd;

    .line 198
    .line 199
    const/16 v0, 0x21a

    .line 200
    .line 201
    invoke-interface {p1, v4, v3, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    check-cast p1, Lxhd;

    .line 206
    .line 207
    const-string v0, "handleLaunchVoice - field type=%s. [SDG]"

    .line 208
    .line 209
    invoke-interface {p1, v0, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 210
    .line 211
    .line 212
    invoke-static {p0}, Lodi;->B(I)Z

    .line 213
    .line 214
    .line 215
    move-result p1

    .line 216
    if-eqz p1, :cond_c

    .line 217
    .line 218
    invoke-static {p0}, Lodi;->W(I)Z

    .line 219
    .line 220
    .line 221
    move-result p0

    .line 222
    if-nez p0, :cond_c

    .line 223
    .line 224
    return v1

    .line 225
    :cond_4
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    check-cast p0, Lxhd;

    .line 230
    .line 231
    const/16 p1, 0x217

    .line 232
    .line 233
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    check-cast p0, Lxhd;

    .line 238
    .line 239
    const-string p1, "handleLaunchVoice - field type is TYPE_NULL. [SDG]"

    .line 240
    .line 241
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    goto/16 :goto_0

    .line 245
    .line 246
    :cond_5
    sget-object p0, Lirj;->a:Lxhg;

    .line 247
    .line 248
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    check-cast p0, Lxhd;

    .line 253
    .line 254
    const/16 p1, 0x212

    .line 255
    .line 256
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    check-cast p0, Lxhd;

    .line 261
    .line 262
    const-string p1, "handleLaunchVoice - field requests no mic. [SDG]"

    .line 263
    .line 264
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 265
    .line 266
    .line 267
    goto/16 :goto_0

    .line 268
    .line 269
    :cond_6
    sget-object p0, Lirj;->a:Lxhg;

    .line 270
    .line 271
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    check-cast p0, Lxhd;

    .line 276
    .line 277
    const/16 p1, 0x20e

    .line 278
    .line 279
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 280
    .line 281
    .line 282
    move-result-object p0

    .line 283
    check-cast p0, Lxhd;

    .line 284
    .line 285
    const-string p1, "handleLaunchVoice - incognito mode. [SDG]"

    .line 286
    .line 287
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    goto :goto_0

    .line 291
    :cond_7
    sget-object p0, Lirj;->a:Lxhg;

    .line 292
    .line 293
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    check-cast p0, Lxhd;

    .line 298
    .line 299
    const/16 p1, 0x20a

    .line 300
    .line 301
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    check-cast p0, Lxhd;

    .line 306
    .line 307
    const-string p1, "handleLaunchVoice - unsupported ime. [SDG]"

    .line 308
    .line 309
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 310
    .line 311
    .line 312
    goto :goto_0

    .line 313
    :cond_8
    sget-object p0, Lirj;->a:Lxhg;

    .line 314
    .line 315
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    check-cast p0, Lxhd;

    .line 320
    .line 321
    const/16 v0, 0x201

    .line 322
    .line 323
    invoke-interface {p0, v4, v3, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 324
    .line 325
    .line 326
    move-result-object p0

    .line 327
    check-cast p0, Lxhd;

    .line 328
    .line 329
    invoke-virtual {p1}, Lkxh;->a()I

    .line 330
    .line 331
    .line 332
    move-result p1

    .line 333
    const-string v0, "handleLaunchVoice - keyboard config not eligible. primaryLocaleEligibility=%s. [SDG]"

    .line 334
    .line 335
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 336
    .line 337
    .line 338
    goto :goto_0

    .line 339
    :cond_9
    sget-object p0, Lirj;->a:Lxhg;

    .line 340
    .line 341
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    check-cast p0, Lxhd;

    .line 346
    .line 347
    const/16 p1, 0x1dc

    .line 348
    .line 349
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    check-cast p0, Lxhd;

    .line 354
    .line 355
    const-string p1, "handleLaunchVoice - not connected. [SDG]"

    .line 356
    .line 357
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 358
    .line 359
    .line 360
    goto :goto_0

    .line 361
    :cond_a
    sget-object p0, Lirj;->a:Lxhg;

    .line 362
    .line 363
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    check-cast p0, Lxhd;

    .line 368
    .line 369
    const/16 p1, 0x1d8

    .line 370
    .line 371
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 372
    .line 373
    .line 374
    move-result-object p0

    .line 375
    check-cast p0, Lxhd;

    .line 376
    .line 377
    const-string p1, "handleLaunchVoice - optimistic eligibility check not enabled. [SDG]"

    .line 378
    .line 379
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 380
    .line 381
    .line 382
    goto :goto_0

    .line 383
    :cond_b
    sget-object p0, Lirj;->a:Lxhg;

    .line 384
    .line 385
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 386
    .line 387
    .line 388
    move-result-object p0

    .line 389
    check-cast p0, Lxhd;

    .line 390
    .line 391
    const/16 p1, 0x1d4

    .line 392
    .line 393
    invoke-interface {p0, v4, v3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 394
    .line 395
    .line 396
    move-result-object p0

    .line 397
    check-cast p0, Lxhd;

    .line 398
    .line 399
    const-string p1, "handleLaunchVoice - for sure not eligible. [SDG]"

    .line 400
    .line 401
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    :cond_c
    :goto_0
    move v1, v2

    .line 405
    :cond_d
    return v1
.end method

.method public final l()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lirj;->e:Lwsj;

    .line 2
    .line 3
    iget-object p0, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 4
    .line 5
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lipm;

    .line 10
    .line 11
    iget-boolean v0, v0, Lipm;->f:Z

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    iget-boolean p0, p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->n:Z

    .line 20
    .line 21
    if-nez p0, :cond_1

    .line 22
    .line 23
    :cond_0
    move v1, v0

    .line 24
    :cond_1
    return v1
.end method

.method public final onClosing()V
    .locals 5

    .line 1
    sget-object v0, Lirj;->a:Lxhg;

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
    const/16 v1, 0x2d5

    .line 10
    .line 11
    const-string v2, "NgaVoiceInputHandler.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaVoiceInputHandler"

    .line 14
    .line 15
    const-string v4, "onClosing"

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
    const-string v1, "close [SDG]"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lipj;->x:Lomh;

    .line 29
    .line 30
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    check-cast v0, Ljava/lang/Boolean;

    .line 35
    .line 36
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    invoke-direct {p0}, Lirj;->m()V

    .line 43
    .line 44
    .line 45
    sget-object v0, Lsna;->M:Lsna;

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Lirj;->h(Lsna;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    sget-object v0, Lsna;->K:Lsna;

    .line 52
    .line 53
    invoke-virtual {p0, v0}, Lirj;->g(Lsna;)V

    .line 54
    .line 55
    .line 56
    :goto_0
    iget-object p0, p0, Lirj;->f:Lkrl;

    .line 57
    .line 58
    invoke-virtual {p0}, Lkrl;->k()V

    .line 59
    .line 60
    .line 61
    return-void
.end method
