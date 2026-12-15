.class public final Lknj;
.super Lojv;
.source "PG"

# interfaces
.implements Lkni;
.implements Lsmh;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Lqhw;

.field private d:Lkrr;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/universaldictation/UniversalDictationExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lknj;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lknj;->b:Landroid/content/Context;

    .line 9
    .line 10
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Lknj;->c:Lqhw;

    .line 15
    .line 16
    return-void
.end method

.method private final u(Lsmk;Landroid/view/inputmethod/EditorInfo;)V
    .locals 1

    .line 1
    invoke-static {}, Lpmj;->f()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-interface {p1, p2, v0}, Lsmk;->a(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0}, Loki;->B()Lqge;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    invoke-interface {p1, p0}, Lsmk;->d(Lqge;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method private final v()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lojv;->O:Lpho;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-interface {v0}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :goto_0
    iget-object p0, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 16
    .line 17
    invoke-static {v1, v0}, Lpjh;->l(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    return p0
.end method


# virtual methods
.method public final c()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->hp()V

    .line 8
    .line 9
    .line 10
    :cond_0
    sget-object v0, Lknj;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lxhd;

    .line 17
    .line 18
    const/16 v1, 0x88

    .line 19
    .line 20
    const-string v2, "UniversalDictationExtension.java"

    .line 21
    .line 22
    const-string v3, "com/google/android/apps/inputmethod/libs/universaldictation/UniversalDictationExtension"

    .line 23
    .line 24
    const-string v4, "onDestroyExtension"

    .line 25
    .line 26
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const-string v1, "onDestroy [UD]"

    .line 33
    .line 34
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lknj;->d:Lkrr;

    .line 38
    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    new-instance v1, Lkpi;

    .line 42
    .line 43
    const/16 v2, 0x10

    .line 44
    .line 45
    invoke-direct {v1, v0, v2}, Lkpi;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iget-object v2, v0, Lkrr;->b:Lycf;

    .line 49
    .line 50
    invoke-interface {v2, v1}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 51
    .line 52
    .line 53
    iget-object v0, v0, Lkrr;->i:Lqbq;

    .line 54
    .line 55
    const-class v1, Lsmu;

    .line 56
    .line 57
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 62
    .line 63
    .line 64
    const/4 v0, 0x0

    .line 65
    iput-object v0, p0, Lknj;->d:Lkrr;

    .line 66
    .line 67
    :cond_1
    return-void
.end method

.method public final synthetic d(Lsna;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final e()V
    .locals 1

    .line 1
    const/16 v0, -0x27bf

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lknj;->t(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final f(Lzhb;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lknj;->d:Lkrr;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lkrr;->j()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    new-instance v1, Lqey;

    .line 20
    .line 21
    new-instance v2, Lwza;

    .line 22
    .line 23
    const/4 v3, 0x4

    .line 24
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 25
    .line 26
    .line 27
    const-string v3, "ime"

    .line 28
    .line 29
    invoke-virtual {v2, v3, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    const-string v0, "reconversion_chips"

    .line 37
    .line 38
    invoke-virtual {v2, v0, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    const/4 p1, 0x1

    .line 42
    invoke-virtual {v2, p1}, Lwza;->f(Z)Lwze;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const v0, 0x7fffffff

    .line 47
    .line 48
    .line 49
    const/16 v2, -0x27bd

    .line 50
    .line 51
    const/4 v3, 0x0

    .line 52
    invoke-direct {v1, v2, v3, p1, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 60
    .line 61
    .line 62
    :cond_0
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 7

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iget-object p3, p0, Lknj;->d:Lkrr;

    .line 9
    .line 10
    const/4 p4, 0x1

    .line 11
    if-nez p3, :cond_4

    .line 12
    .line 13
    iget-object p3, p0, Lknj;->c:Lqhw;

    .line 14
    .line 15
    new-instance p5, Lkrr;

    .line 16
    .line 17
    sget-object v0, Lknv;->b:Lomh;

    .line 18
    .line 19
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Ljava/lang/Boolean;

    .line 24
    .line 25
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    const/4 v1, 0x0

    .line 30
    if-eqz v0, :cond_3

    .line 31
    .line 32
    iget-object v0, p0, Lknj;->b:Landroid/content/Context;

    .line 33
    .line 34
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const-class v2, Lsmo;

    .line 39
    .line 40
    invoke-virtual {v0, v2, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-virtual {v2}, Lxaf;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    const-string v4, "getVoiceUiProvider"

    .line 49
    .line 50
    const-string v5, "com/google/android/apps/inputmethod/libs/universaldictation/UniversalDictationExtension"

    .line 51
    .line 52
    const-string v6, "UniversalDictationExtension.java"

    .line 53
    .line 54
    if-eqz v3, :cond_0

    .line 55
    .line 56
    sget-object v0, Lknj;->a:Lxhg;

    .line 57
    .line 58
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Lxhd;

    .line 63
    .line 64
    const/16 v2, 0x65

    .line 65
    .line 66
    invoke-interface {v0, v5, v4, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    check-cast v0, Lxhd;

    .line 71
    .line 72
    const-string v2, "No voice UI provider found. [UD]"

    .line 73
    .line 74
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_0
    invoke-virtual {v2}, Lxaf;->size()I

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    if-le v3, p4, :cond_1

    .line 83
    .line 84
    sget-object v0, Lknj;->a:Lxhg;

    .line 85
    .line 86
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    check-cast v0, Lxhd;

    .line 91
    .line 92
    const/16 v2, 0x69

    .line 93
    .line 94
    invoke-interface {v0, v5, v4, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lxhd;

    .line 99
    .line 100
    const-string v2, "Multiple voice UI providers found. [UD]"

    .line 101
    .line 102
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_1
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    invoke-virtual {v2}, Lxfo;->next()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v2

    .line 114
    check-cast v2, Ljava/lang/Class;

    .line 115
    .line 116
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    check-cast v0, Lsmo;

    .line 121
    .line 122
    if-nez v0, :cond_2

    .line 123
    .line 124
    sget-object v0, Lknj;->a:Lxhg;

    .line 125
    .line 126
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    check-cast v0, Lxhd;

    .line 131
    .line 132
    const/16 v2, 0x6f

    .line 133
    .line 134
    invoke-interface {v0, v5, v4, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    check-cast v0, Lxhd;

    .line 139
    .line 140
    const-string v2, "Failed to load voice UI provider. [UD]"

    .line 141
    .line 142
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_2
    move-object v1, v0

    .line 147
    :cond_3
    :goto_0
    invoke-direct {p5, p1, p3, p0, v1}, Lkrr;-><init>(Landroid/content/Context;Lqhw;Lsmh;Lsmo;)V

    .line 148
    .line 149
    .line 150
    iput-object p5, p0, Lknj;->d:Lkrr;

    .line 151
    .line 152
    goto :goto_1

    .line 153
    :cond_4
    iget-object p5, p3, Lkrr;->a:Landroid/content/Context;

    .line 154
    .line 155
    invoke-virtual {p1, p5}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result p5

    .line 159
    if-nez p5, :cond_5

    .line 160
    .line 161
    iput-object p1, p3, Lkrr;->a:Landroid/content/Context;

    .line 162
    .line 163
    invoke-virtual {p3}, Lkrr;->n()V

    .line 164
    .line 165
    .line 166
    :cond_5
    :goto_1
    iget-object p1, p0, Lknj;->d:Lkrr;

    .line 167
    .line 168
    invoke-direct {p0, p1, p2}, Lknj;->u(Lsmk;Landroid/view/inputmethod/EditorInfo;)V

    .line 169
    .line 170
    .line 171
    return p4
.end method

.method public final fW()V
    .locals 1

    .line 1
    const/16 v0, -0x27be

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lknj;->t(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final fX()V
    .locals 1

    .line 1
    const/16 v0, -0x27c0

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lknj;->t(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final synthetic fY(Labhx;)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lvki;->bi(Lsmh;Labhx;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic fZ(Lj$/time/Duration;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final gy(Lqge;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lknj;->d:Lkrr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lkrr;->d(Lqge;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final hp()V
    .locals 2

    .line 1
    iget-object v0, p0, Lknj;->d:Lkrr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v1, Lsna;->D:Lsna;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lkrr;->c(Lsna;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-super {p0}, Lojv;->hp()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final synthetic i(Labhx;Lsmg;)V
    .locals 1

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    invoke-interface {p0, p1, p2, v0}, Lsmh;->j(Labhx;Lsmg;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final if()V
    .locals 4

    .line 1
    sget-object p0, Lknj;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x40

    .line 10
    .line 11
    const-string v1, "UniversalDictationExtension.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/universaldictation/UniversalDictationExtension"

    .line 14
    .line 15
    const-string v3, "onCreateExtension"

    .line 16
    .line 17
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const-string v0, "onCreate [UD]"

    .line 24
    .line 25
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final j(Labhx;Lsmg;Ljava/lang/String;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance v0, Lqey;

    .line 12
    .line 13
    new-instance v1, Lwza;

    .line 14
    .line 15
    const/4 v2, 0x4

    .line 16
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 17
    .line 18
    .line 19
    const-string v2, "input_context"

    .line 20
    .line 21
    invoke-virtual {v1, v2, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    const-string p1, "mode"

    .line 25
    .line 26
    invoke-virtual {v1, p1, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    const-string p1, "asr_session_id"

    .line 30
    .line 31
    invoke-virtual {v1, p1, p3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    const/4 p1, 0x1

    .line 35
    invoke-virtual {v1, p1}, Lwza;->f(Z)Lwze;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    const p2, 0x7fffffff

    .line 40
    .line 41
    .line 42
    const/16 p3, -0x27c2

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-direct {v0, p3, v1, p1, p2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 53
    .line 54
    .line 55
    :cond_0
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iget-object p2, p0, Lknj;->d:Lkrr;

    .line 4
    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    sget-object v0, Lsna;->D:Lsna;

    .line 8
    .line 9
    invoke-virtual {p2, v0}, Lkrr;->c(Lsna;)V

    .line 10
    .line 11
    .line 12
    iget-object p2, p0, Lknj;->d:Lkrr;

    .line 13
    .line 14
    invoke-direct {p0, p2, p1}, Lknj;->u(Lsmk;Landroid/view/inputmethod/EditorInfo;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 6

    .line 1
    iget-object v0, p1, Lojj;->b:[Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget-object v0, v0, v1

    .line 5
    .line 6
    iget v2, v0, Lqey;->c:I

    .line 7
    .line 8
    const v3, -0x9c47

    .line 9
    .line 10
    .line 11
    if-eq v2, v3, :cond_8

    .line 12
    .line 13
    const v3, -0x9c42

    .line 14
    .line 15
    .line 16
    if-eq v2, v3, :cond_8

    .line 17
    .line 18
    const/16 v3, -0x27c5

    .line 19
    .line 20
    const/4 v4, 0x1

    .line 21
    if-eq v2, v3, :cond_6

    .line 22
    .line 23
    const/16 v3, -0x27c3

    .line 24
    .line 25
    if-eq v2, v3, :cond_5

    .line 26
    .line 27
    const/16 v3, -0x273a

    .line 28
    .line 29
    const/16 v5, -0x2714

    .line 30
    .line 31
    if-eq v2, v3, :cond_1

    .line 32
    .line 33
    if-eq v2, v5, :cond_0

    .line 34
    .line 35
    const/16 v0, 0x18

    .line 36
    .line 37
    if-eq v2, v0, :cond_8

    .line 38
    .line 39
    const/16 v0, 0x19

    .line 40
    .line 41
    if-eq v2, v0, :cond_8

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_0
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 45
    .line 46
    sget-object v0, Lqge;->a:Lxhg;

    .line 47
    .line 48
    invoke-static {p1}, Lqev;->q(Ljava/lang/Object;)Lqge;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    sget-object v0, Lqge;->j:Lqge;

    .line 53
    .line 54
    if-eq p1, v0, :cond_8

    .line 55
    .line 56
    invoke-direct {p0}, Lknj;->v()Z

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    if-nez p1, :cond_8

    .line 61
    .line 62
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    sget-object p1, Lkrl;->c:Lqey;

    .line 67
    .line 68
    new-instance v0, Lojj;

    .line 69
    .line 70
    invoke-direct {v0}, Lojj;-><init>()V

    .line 71
    .line 72
    .line 73
    sget-object v2, Lqdz;->a:Lqdz;

    .line 74
    .line 75
    iput-object v2, v0, Lojj;->a:Lqdz;

    .line 76
    .line 77
    invoke-virtual {v0}, Lojj;->r()V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v0, p1}, Lojj;->o(Lqey;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 84
    .line 85
    .line 86
    return v1

    .line 87
    :cond_1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    const-class v2, Lmtq;

    .line 92
    .line 93
    invoke-virtual {v0, v2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    check-cast v0, Lmtq;

    .line 98
    .line 99
    if-nez v0, :cond_2

    .line 100
    .line 101
    const/4 v0, 0x0

    .line 102
    goto :goto_0

    .line 103
    :cond_2
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    :goto_0
    if-nez v0, :cond_4

    .line 108
    .line 109
    invoke-direct {p0}, Lknj;->v()Z

    .line 110
    .line 111
    .line 112
    move-result v0

    .line 113
    if-eqz v0, :cond_7

    .line 114
    .line 115
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    sget-object v2, Lqgi;->a:Lqgi;

    .line 124
    .line 125
    invoke-interface {v0, v2}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    if-eqz v0, :cond_3

    .line 130
    .line 131
    const v2, 0x7f0b04ff

    .line 132
    .line 133
    .line 134
    invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    if-nez v0, :cond_4

    .line 139
    .line 140
    :cond_3
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    sget-object v2, Lqge;->b:Lqge;

    .line 145
    .line 146
    invoke-static {v5, v2}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    invoke-virtual {v0, v2}, Loki;->O(Lojj;)V

    .line 151
    .line 152
    .line 153
    :cond_4
    :goto_1
    iget v0, p1, Lojj;->h:I

    .line 154
    .line 155
    and-int/lit8 v2, v0, 0x2

    .line 156
    .line 157
    if-nez v2, :cond_8

    .line 158
    .line 159
    and-int/lit16 v0, v0, 0x1000

    .line 160
    .line 161
    if-nez v0, :cond_8

    .line 162
    .line 163
    iget-object v0, p1, Lojj;->a:Lqdz;

    .line 164
    .line 165
    sget-object v2, Lqdz;->i:Lqdz;

    .line 166
    .line 167
    if-eq v0, v2, :cond_8

    .line 168
    .line 169
    iget-object p0, p0, Lknj;->d:Lkrr;

    .line 170
    .line 171
    if-eqz p0, :cond_8

    .line 172
    .line 173
    invoke-virtual {p0, p1}, Lkrr;->g(Lojj;)Z

    .line 174
    .line 175
    .line 176
    move-result p0

    .line 177
    if-eqz p0, :cond_8

    .line 178
    .line 179
    goto :goto_2

    .line 180
    :cond_5
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 181
    .line 182
    instance-of v0, p1, Lsmj;

    .line 183
    .line 184
    if-eqz v0, :cond_8

    .line 185
    .line 186
    iget-object p0, p0, Lknj;->d:Lkrr;

    .line 187
    .line 188
    if-eqz p0, :cond_8

    .line 189
    .line 190
    check-cast p1, Lsmj;

    .line 191
    .line 192
    invoke-virtual {p0, p1}, Lkrr;->f(Lsmj;)V

    .line 193
    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_6
    iget-object p1, v0, Lqey;->e:Ljava/lang/Object;

    .line 197
    .line 198
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 199
    .line 200
    if-eqz v0, :cond_7

    .line 201
    .line 202
    iget-object p0, p0, Lknj;->d:Lkrr;

    .line 203
    .line 204
    if-eqz p0, :cond_7

    .line 205
    .line 206
    check-cast p1, Ljava/lang/Boolean;

    .line 207
    .line 208
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 209
    .line 210
    .line 211
    move-result p1

    .line 212
    invoke-virtual {p0, p1}, Lkrr;->e(Z)V

    .line 213
    .line 214
    .line 215
    :cond_7
    :goto_2
    move v1, v4

    .line 216
    :cond_8
    return v1
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic r()V
    .locals 0

    .line 1
    return-void
.end method

.method public final t(I)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance v0, Lqey;

    .line 12
    .line 13
    const v1, 0x7fffffff

    .line 14
    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-direct {v0, p1, v2, v2, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    return-void
.end method
