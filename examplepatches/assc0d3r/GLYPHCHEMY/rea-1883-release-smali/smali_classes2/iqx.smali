.class public final Liqx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Liqr;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field public static final c:I

.field public static final d:I

.field private static final w:Lj$/time/Duration;


# instance fields
.field private A:Lycb;

.field private final B:Lhwq;

.field private C:Z

.field private final D:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final e:Lhwf;

.field public final f:Lhem;

.field public final g:Lijb;

.field public final h:Landroid/content/Context;

.field public final i:Lqhw;

.field public final j:Lhqh;

.field public final k:Ljava/lang/String;

.field public final l:Lycf;

.field public final m:Lycf;

.field public n:Lycb;

.field public o:Lycb;

.field public p:Lycb;

.field public q:Lhgl;

.field r:Lrco;

.field public s:Ljava/lang/String;

.field public t:Z

.field public u:Z

.field final v:Lrfe;

.field private final x:Litc;

.field private final y:Lwyx;

.field private z:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Liqx;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lovx;->l:Lomh;

    .line 10
    .line 11
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Ljava/lang/Long;

    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 18
    .line 19
    .line 20
    move-result-wide v0

    .line 21
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Liqx;->b:Lj$/time/Duration;

    .line 26
    .line 27
    const v0, -0xa69512

    .line 28
    .line 29
    .line 30
    sput v0, Liqx;->c:I

    .line 31
    .line 32
    const v0, -0x678417

    .line 33
    .line 34
    .line 35
    sput v0, Liqx;->d:I

    .line 36
    .line 37
    const-wide/16 v0, 0x3

    .line 38
    .line 39
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    sput-object v0, Liqx;->w:Lj$/time/Duration;

    .line 44
    .line 45
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lhwf;Litc;Lqhw;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lybx;->a:Lycb;

    .line 5
    .line 6
    iput-object v0, p0, Liqx;->n:Lycb;

    .line 7
    .line 8
    iput-object v0, p0, Liqx;->z:Lycb;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-boolean v0, p0, Liqx;->C:Z

    .line 12
    .line 13
    sget-object v1, Lhwk;->d:Lomh;

    .line 14
    .line 15
    const/4 v2, 0x2

    .line 16
    invoke-static {v1, v2}, Lrfe;->e(Lomh;I)Lrfe;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iput-object v1, p0, Liqx;->v:Lrfe;

    .line 21
    .line 22
    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 23
    .line 24
    invoke-direct {v1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 25
    .line 26
    .line 27
    iput-object v1, p0, Liqx;->D:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 28
    .line 29
    iput-object p1, p0, Liqx;->h:Landroid/content/Context;

    .line 30
    .line 31
    iput-object p2, p0, Liqx;->e:Lhwf;

    .line 32
    .line 33
    iput-object p3, p0, Liqx;->x:Litc;

    .line 34
    .line 35
    iput-object p4, p0, Liqx;->i:Lqhw;

    .line 36
    .line 37
    new-instance p2, Lhqi;

    .line 38
    .line 39
    invoke-direct {p2, p4}, Lhqh;-><init>(Lqhw;)V

    .line 40
    .line 41
    .line 42
    iput-object p2, p0, Liqx;->j:Lhqh;

    .line 43
    .line 44
    sget-object p2, Lnqi;->b:Lnqi;

    .line 45
    .line 46
    iput-object p2, p0, Liqx;->l:Lycf;

    .line 47
    .line 48
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 49
    .line 50
    .line 51
    move-result-object p2

    .line 52
    iget-object p2, p2, Lnqa;->c:Lycf;

    .line 53
    .line 54
    iput-object p2, p0, Liqx;->m:Lycf;

    .line 55
    .line 56
    new-instance p2, Lijd;

    .line 57
    .line 58
    invoke-direct {p2, p1}, Lijd;-><init>(Landroid/content/Context;)V

    .line 59
    .line 60
    .line 61
    iput-object p2, p0, Liqx;->g:Lijb;

    .line 62
    .line 63
    sget-object p2, Lovx;->s:Lomh;

    .line 64
    .line 65
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    check-cast p2, Ljava/lang/String;

    .line 70
    .line 71
    iput-object p2, p0, Liqx;->k:Ljava/lang/String;

    .line 72
    .line 73
    sget-object p3, Lovx;->a:Lomh;

    .line 74
    .line 75
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p3

    .line 79
    check-cast p3, Ljava/lang/Boolean;

    .line 80
    .line 81
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 82
    .line 83
    .line 84
    move-result p3

    .line 85
    if-eqz p3, :cond_0

    .line 86
    .line 87
    sget-object p3, Liqx;->a:Lxhg;

    .line 88
    .line 89
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object p3

    .line 93
    check-cast p3, Lxhd;

    .line 94
    .line 95
    const/16 v0, 0xc9

    .line 96
    .line 97
    const-string v1, "GenAiVoiceEditManagerImpl.java"

    .line 98
    .line 99
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 100
    .line 101
    const-string v3, "<init>"

    .line 102
    .line 103
    invoke-interface {p3, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object p3

    .line 107
    check-cast p3, Lxhd;

    .line 108
    .line 109
    const-string v0, "SmartEdit fulfillment model version is: %s [SDG]"

    .line 110
    .line 111
    invoke-interface {p3, v0, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    :cond_0
    invoke-static {}, Lrfl;->P()Lwyx;

    .line 115
    .line 116
    .line 117
    move-result-object p2

    .line 118
    iput-object p2, p0, Liqx;->y:Lwyx;

    .line 119
    .line 120
    invoke-static {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    const-class p2, Lhem;

    .line 125
    .line 126
    invoke-virtual {p1, p2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, Lhem;

    .line 131
    .line 132
    iput-object p1, p0, Liqx;->f:Lhem;

    .line 133
    .line 134
    new-instance p1, Lhwq;

    .line 135
    .line 136
    invoke-direct {p1, p4}, Lhwq;-><init>(Lqhw;)V

    .line 137
    .line 138
    .line 139
    iput-object p1, p0, Liqx;->B:Lhwq;

    .line 140
    .line 141
    return-void
.end method

.method public static E(Lipr;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lipr;->a()Lipu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-boolean v0, p0, Lipu;->e:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lipu;->c:Lipt;

    .line 10
    .line 11
    sget-object v0, Lipt;->d:Lipt;

    .line 12
    .line 13
    if-ne p0, v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public static F(Lipr;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lipr;->a()Lipu;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object p0, p0, Lipu;->b:Lips;

    .line 6
    .line 7
    sget-object v0, Lips;->h:Lips;

    .line 8
    .line 9
    if-ne p0, v0, :cond_0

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

.method public static G(Lovu;)Z
    .locals 9

    .line 1
    sget-object v0, Lovx;->d:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x3

    .line 14
    const/4 v2, 0x2

    .line 15
    const/4 v3, 0x1

    .line 16
    if-eqz v0, :cond_3

    .line 17
    .line 18
    if-eq v0, v3, :cond_2

    .line 19
    .line 20
    if-eq v0, v2, :cond_1

    .line 21
    .line 22
    if-eq v0, v1, :cond_0

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget-object v0, Lovz;->d:Lovz;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    sget-object v0, Lovz;->c:Lovz;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_2
    sget-object v0, Lovz;->b:Lovz;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_3
    sget-object v0, Lovz;->a:Lovz;

    .line 36
    .line 37
    :goto_0
    sget-object v4, Liqx;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    check-cast v4, Lxhd;

    .line 44
    .line 45
    const/16 v5, 0x269

    .line 46
    .line 47
    const-string v6, "GenAiVoiceEditManagerImpl.java"

    .line 48
    .line 49
    const-string v7, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 50
    .line 51
    const-string v8, "shouldShowDraftInLine"

    .line 52
    .line 53
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    check-cast v4, Lxhd;

    .line 58
    .line 59
    const-string v5, "Style rewrite drafting mode: %s [SDG]"

    .line 60
    .line 61
    invoke-interface {v4, v5, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    if-nez v0, :cond_4

    .line 65
    .line 66
    sget-object v0, Lovz;->a:Lovz;

    .line 67
    .line 68
    :cond_4
    sget-object v4, Lacdd;->a:Lacdd;

    .line 69
    .line 70
    invoke-virtual {v0}, Lovz;->ordinal()I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    const/4 v4, 0x0

    .line 75
    if-eq v0, v3, :cond_6

    .line 76
    .line 77
    if-eq v0, v2, :cond_7

    .line 78
    .line 79
    if-eq v0, v1, :cond_5

    .line 80
    .line 81
    sget-object v0, Lovu;->e:Lovu;

    .line 82
    .line 83
    if-eq p0, v0, :cond_7

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_5
    sget-object v0, Lovu;->e:Lovu;

    .line 87
    .line 88
    if-eq p0, v0, :cond_7

    .line 89
    .line 90
    sget-object v0, Lovu;->f:Lovu;

    .line 91
    .line 92
    if-eq p0, v0, :cond_7

    .line 93
    .line 94
    :cond_6
    :goto_1
    move v3, v4

    .line 95
    :cond_7
    return v3
.end method

.method public static bridge synthetic H(Liqx;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Liqx;->p:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method public static bridge synthetic I(Liqx;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Liqx;->o:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method public static final J(I)V
    .locals 2

    .line 1
    new-instance v0, Liqu;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-gt p0, v1, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    :cond_0
    invoke-direct {v0, v1, p0}, Liqu;-><init>(ZI)V

    .line 8
    .line 9
    .line 10
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private final K()V
    .locals 4

    .line 1
    iget-object v0, p0, Liqx;->A:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Liqx;->A:Lycb;

    .line 11
    .line 12
    invoke-virtual {p0}, Liqx;->C()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, v1}, Liqx;->f(Z)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Liqx;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    const/16 v0, 0x151

    .line 27
    .line 28
    const-string v1, "GenAiVoiceEditManagerImpl.java"

    .line 29
    .line 30
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 31
    .line 32
    const-string v3, "maybeCancelCommandRemoval"

    .line 33
    .line 34
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    const-string v0, "Cancelled a command-text removal future [SDG]"

    .line 41
    .line 42
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    return-void
.end method

.method private final L(Lrbq;J)V
    .locals 3

    .line 1
    iget-object v0, p0, Liqx;->z:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    sget-object v0, Lnqi;->b:Lnqi;

    .line 8
    .line 9
    new-instance v1, Liov;

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    invoke-direct {v1, p0, p1, v2}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 16
    .line 17
    invoke-interface {v0, v1, p2, p3, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Liqx;->z:Lycb;

    .line 22
    .line 23
    return-void
.end method

.method private final M(Ljava/lang/Runnable;)Z
    .locals 9

    .line 1
    sget-object v0, Lrcj;->g:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x1

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Liqx;->h:Landroid/content/Context;

    .line 12
    .line 13
    const v0, 0x7f141716

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_1

    .line 21
    :cond_0
    invoke-static {}, Lrji;->a()Lrjh;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sget-object v3, Lrjh;->d:Lrjh;

    .line 26
    .line 27
    if-ne v0, v3, :cond_1

    .line 28
    .line 29
    move v0, v2

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    move v0, v1

    .line 32
    :goto_0
    invoke-static {v0}, Lfhf;->bI(Z)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-nez v0, :cond_2

    .line 37
    .line 38
    iget-object p0, p0, Liqx;->h:Landroid/content/Context;

    .line 39
    .line 40
    const v0, 0x7f140157

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_1

    .line 48
    :cond_2
    invoke-static {}, Lfhf;->bH()Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-nez v0, :cond_3

    .line 53
    .line 54
    iget-object p0, p0, Liqx;->h:Landroid/content/Context;

    .line 55
    .line 56
    sget-object v0, Lhwk;->t:Lomh;

    .line 57
    .line 58
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    invoke-static {p0, v0}, Lfhf;->bB(Landroid/content/Context;Z)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    goto :goto_1

    .line 73
    :cond_3
    invoke-static {}, Lmtq;->y()Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    const/4 v3, 0x0

    .line 78
    if-nez v0, :cond_4

    .line 79
    .line 80
    sget-object v0, Lhwk;->t:Lomh;

    .line 81
    .line 82
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    check-cast v0, Ljava/lang/Boolean;

    .line 87
    .line 88
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-nez v0, :cond_4

    .line 93
    .line 94
    iget-object p0, p0, Liqx;->h:Landroid/content/Context;

    .line 95
    .line 96
    const v0, 0x7f140ad2

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :goto_1
    move-object v4, p0

    .line 104
    goto :goto_2

    .line 105
    :cond_4
    move-object v4, v3

    .line 106
    :goto_2
    if-eqz v4, :cond_6

    .line 107
    .line 108
    const/4 v7, 0x0

    .line 109
    const/4 v8, 0x0

    .line 110
    const-string v3, "aicore_not_working_toast"

    .line 111
    .line 112
    const/4 v6, 0x0

    .line 113
    move-object v5, v4

    .line 114
    invoke-static/range {v3 .. v8}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    sget-object v0, Liqx;->w:Lj$/time/Duration;

    .line 119
    .line 120
    invoke-virtual {p0, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p0, v2}, Loyq;->r(Z)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 131
    .line 132
    .line 133
    if-eqz p1, :cond_5

    .line 134
    .line 135
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 136
    .line 137
    .line 138
    :cond_5
    move v1, v2

    .line 139
    :cond_6
    return v1
.end method

.method private final N()I
    .locals 0

    .line 1
    iget-object p0, p0, Liqx;->e:Lhwf;

    .line 2
    .line 3
    invoke-interface {p0}, Lhwf;->Y()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    invoke-static {p0}, Lhwk;->a(Z)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x5

    .line 14
    invoke-static {p0}, La;->aq(I)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    sget-object p0, Lovx;->e:Lomh;

    .line 20
    .line 21
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Ljava/lang/Long;

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/lang/Long;->intValue()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    :goto_0
    invoke-static {p0}, La;->aD(I)I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-nez p0, :cond_1

    .line 36
    .line 37
    const/4 p0, 0x2

    .line 38
    :cond_1
    return p0
.end method


# virtual methods
.method public final A(Lovu;Ljava/lang/Runnable;)V
    .locals 6

    .line 1
    iget-object v0, p0, Liqx;->e:Lhwf;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-interface {v0, v1}, Lhwf;->x(Z)Lpgo;

    .line 5
    .line 6
    .line 7
    move-result-object v2

    .line 8
    invoke-virtual {v2}, Lpgo;->q()Z

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    const/4 v4, 0x0

    .line 13
    if-eqz v3, :cond_1

    .line 14
    .line 15
    iget-object p0, p0, Liqx;->h:Landroid/content/Context;

    .line 16
    .line 17
    sget-object p2, Lovu;->e:Lovu;

    .line 18
    .line 19
    if-ne p1, p2, :cond_0

    .line 20
    .line 21
    const p1, 0x7f140835

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const p1, 0x7f140836

    .line 26
    .line 27
    .line 28
    :goto_0
    const-string p2, "jarvis_error_toast"

    .line 29
    .line 30
    const/4 v0, -0x1

    .line 31
    invoke-static {p0, p2, p1, v0, v4}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 32
    .line 33
    .line 34
    new-instance p0, Liqs;

    .line 35
    .line 36
    invoke-direct {p0, v1}, Liqs;-><init>(I)V

    .line 37
    .line 38
    .line 39
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 40
    .line 41
    .line 42
    goto :goto_3

    .line 43
    :cond_1
    invoke-direct {p0, p2}, Liqx;->M(Ljava/lang/Runnable;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-nez v1, :cond_5

    .line 48
    .line 49
    sget-object v1, Lovu;->e:Lovu;

    .line 50
    .line 51
    if-ne p1, v1, :cond_2

    .line 52
    .line 53
    sget-object v1, Lxtw;->k:Lxtw;

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_2
    sget-object v1, Lxtw;->q:Lxtw;

    .line 57
    .line 58
    :goto_1
    invoke-static {v1, v2}, Lrco;->s(Lxtw;Lpgo;)Lrcm;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-virtual {v1}, Lrcm;->a()Lrco;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    invoke-virtual {p0}, Liqx;->D()Z

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    const/4 v3, 0x7

    .line 71
    if-nez v2, :cond_3

    .line 72
    .line 73
    sget-object p1, Lxed;->a:Lwyx;

    .line 74
    .line 75
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    goto :goto_2

    .line 80
    :cond_3
    iput-object v1, p0, Liqx;->r:Lrco;

    .line 81
    .line 82
    new-instance v2, Labs;

    .line 83
    .line 84
    const/16 v5, 0x13

    .line 85
    .line 86
    invoke-direct {v2, p1, v5}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 87
    .line 88
    .line 89
    invoke-static {v2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 90
    .line 91
    .line 92
    iget-object v2, p0, Liqx;->o:Lycb;

    .line 93
    .line 94
    if-eqz v2, :cond_4

    .line 95
    .line 96
    const/4 v5, 0x0

    .line 97
    invoke-interface {v2, v5}, Lycb;->cancel(Z)Z

    .line 98
    .line 99
    .line 100
    :cond_4
    invoke-interface {v0, p1, v1, v4}, Lhwf;->D(Lovu;Lrco;Lote;)Lycb;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    iput-object p1, p0, Liqx;->o:Lycb;

    .line 105
    .line 106
    new-instance v0, Lfir;

    .line 107
    .line 108
    invoke-direct {v0, p0, p1, v1, v3}, Lfir;-><init>(Liqx;Lycb;Lrco;I)V

    .line 109
    .line 110
    .line 111
    iget-object v1, p0, Liqx;->l:Lycf;

    .line 112
    .line 113
    invoke-static {p1, v0, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 114
    .line 115
    .line 116
    :goto_2
    new-instance v0, Lilk;

    .line 117
    .line 118
    invoke-direct {v0, p2, v3}, Lilk;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    iget-object p0, p0, Liqx;->l:Lycf;

    .line 122
    .line 123
    invoke-interface {p1, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 124
    .line 125
    .line 126
    :cond_5
    :goto_3
    return-void
.end method

.method public final B()V
    .locals 2

    .line 1
    iget-object v0, p0, Liqx;->q:Lhgl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, v0, Lhgl;->b:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v0, v0, Lhgl;->a:Lpgo;

    .line 8
    .line 9
    invoke-virtual {p0, v0, v1}, Liqx;->y(Lpgo;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Liqx;->q:Lhgl;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final C()V
    .locals 6

    .line 1
    invoke-direct {p0}, Liqx;->N()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v1, p0, Liqx;->q:Lhgl;

    .line 6
    .line 7
    if-eqz v1, :cond_2

    .line 8
    .line 9
    sget-object v1, Lacdd;->a:Lacdd;

    .line 10
    .line 11
    add-int/lit8 v1, v0, -0x2

    .line 12
    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    const/4 v2, 0x2

    .line 16
    if-eq v1, v2, :cond_0

    .line 17
    .line 18
    sget-object v1, Liqx;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Lxhd;

    .line 25
    .line 26
    const/16 v2, 0x28e

    .line 27
    .line 28
    const-string v3, "GenAiVoiceEditManagerImpl.java"

    .line 29
    .line 30
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 31
    .line 32
    const-string v5, "tryRemoveOrUnhighlightCommand"

    .line 33
    .line 34
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Lxhd;

    .line 39
    .line 40
    invoke-static {v0}, La;->aq(I)I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    const-string v2, "Taking noop under unsupported style UI mode: %d [SDG]"

    .line 45
    .line 46
    invoke-interface {v1, v2, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    iget-object v0, p0, Liqx;->q:Lhgl;

    .line 51
    .line 52
    iget-object v1, v0, Lhgl;->a:Lpgo;

    .line 53
    .line 54
    iget-object v2, v0, Lhgl;->b:Ljava/lang/String;

    .line 55
    .line 56
    iget-object v0, v0, Lhgl;->d:Ljava/lang/String;

    .line 57
    .line 58
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    invoke-virtual {p0, v1, v0}, Liqx;->y(Lpgo;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    iget-object v0, p0, Liqx;->q:Lhgl;

    .line 71
    .line 72
    iget-object v1, v0, Lhgl;->a:Lpgo;

    .line 73
    .line 74
    iget-object v0, v0, Lhgl;->b:Ljava/lang/String;

    .line 75
    .line 76
    invoke-virtual {p0, v1, v0}, Liqx;->y(Lpgo;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    :goto_0
    const/4 v0, 0x0

    .line 80
    iput-object v0, p0, Liqx;->q:Lhgl;

    .line 81
    .line 82
    :cond_2
    return-void
.end method

.method public final D()Z
    .locals 0

    .line 1
    iget-object p0, p0, Liqx;->D:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final a(Lhfz;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Lhfz;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    packed-switch p1, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    sget-object p1, Lkxr;->a:Lkxr;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    sget-object p1, Lkxr;->z:Lkxr;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :pswitch_1
    sget-object p1, Lkxr;->E:Lkxr;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :pswitch_2
    sget-object p1, Lkxr;->A:Lkxr;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :pswitch_3
    sget-object p1, Lkxr;->C:Lkxr;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :pswitch_4
    sget-object p1, Lkxr;->B:Lkxr;

    .line 24
    .line 25
    :goto_0
    sget-object v0, Lest;->a:Lest;

    .line 26
    .line 27
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sget-object v1, Lete;->a:Lete;

    .line 32
    .line 33
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {v1}, Laawz;->O()V

    .line 38
    .line 39
    .line 40
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 41
    .line 42
    check-cast v2, Lete;

    .line 43
    .line 44
    invoke-virtual {p1}, Lkxr;->a()I

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    iput p1, v2, Lete;->b:I

    .line 49
    .line 50
    const-string p1, "java.com.google.android.apps.gsa.nga.api.proto.OverlayLearningCenterButtonPayload"

    .line 51
    .line 52
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    invoke-static {p1, v1}, Ltjb;->b(Ljava/lang/String;Laayi;)Laavs;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    invoke-virtual {v0}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast v1, Lest;

    .line 66
    .line 67
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    iput-object p1, v1, Lest;->g:Laavs;

    .line 71
    .line 72
    iget p1, v1, Lest;->b:I

    .line 73
    .line 74
    or-int/lit8 p1, p1, 0x2

    .line 75
    .line 76
    iput p1, v1, Lest;->b:I

    .line 77
    .line 78
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lest;

    .line 83
    .line 84
    iget-object p0, p0, Liqx;->x:Litc;

    .line 85
    .line 86
    invoke-interface {p0, p1}, Litc;->e(Lest;)V

    .line 87
    .line 88
    .line 89
    return-void

    .line 90
    nop

    .line 91
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method public final b(Ljava/lang/Runnable;Lhfd;Lsmi;)Lovu;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v2, Lhfd;->b:Lhfl;

    .line 8
    .line 9
    iget-object v4, v3, Lhfl;->g:Labbe;

    .line 10
    .line 11
    invoke-virtual {v4}, Labbe;->ordinal()I

    .line 12
    .line 13
    .line 14
    move-result v5

    .line 15
    const/4 v6, 0x0

    .line 16
    packed-switch v5, :pswitch_data_0

    .line 17
    .line 18
    .line 19
    move-object v5, v6

    .line 20
    goto :goto_0

    .line 21
    :pswitch_0
    sget-object v5, Lovu;->j:Lovu;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :pswitch_1
    sget-object v5, Lovu;->k:Lovu;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_2
    sget-object v5, Lovu;->h:Lovu;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_3
    sget-object v5, Lovu;->g:Lovu;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_4
    sget-object v5, Lovu;->i:Lovu;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    sget-object v5, Lovu;->f:Lovu;

    .line 37
    .line 38
    :goto_0
    iget-object v7, v0, Liqx;->i:Lqhw;

    .line 39
    .line 40
    iget-boolean v3, v3, Lhfl;->f:Z

    .line 41
    .line 42
    sget-object v8, Lisb;->a:Lisb;

    .line 43
    .line 44
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    const/4 v9, 0x5

    .line 49
    new-array v10, v9, [Ljava/lang/Object;

    .line 50
    .line 51
    const/4 v11, 0x0

    .line 52
    aput-object v3, v10, v11

    .line 53
    .line 54
    invoke-static {}, Lhes;->c()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    const/4 v11, 0x1

    .line 59
    aput-object v3, v10, v11

    .line 60
    .line 61
    iget-object v3, v2, Lhfd;->a:Lhgl;

    .line 62
    .line 63
    iget-object v12, v3, Lhgl;->d:Ljava/lang/String;

    .line 64
    .line 65
    invoke-virtual {v12}, Ljava/lang/String;->length()I

    .line 66
    .line 67
    .line 68
    move-result v13

    .line 69
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 70
    .line 71
    .line 72
    move-result-object v13

    .line 73
    const/4 v14, 0x3

    .line 74
    aput-object v13, v10, v14

    .line 75
    .line 76
    iget v13, v3, Lhgl;->f:I

    .line 77
    .line 78
    invoke-static {v13}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 79
    .line 80
    .line 81
    move-result-object v13

    .line 82
    const/4 v14, 0x2

    .line 83
    aput-object v4, v10, v14

    .line 84
    .line 85
    const/4 v4, 0x4

    .line 86
    aput-object v13, v10, v4

    .line 87
    .line 88
    invoke-interface {v7, v8, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    if-nez v5, :cond_3

    .line 92
    .line 93
    sget-object v5, Liqx;->a:Lxhg;

    .line 94
    .line 95
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object v7

    .line 99
    check-cast v7, Lxhd;

    .line 100
    .line 101
    const/16 v8, 0x190

    .line 102
    .line 103
    const-string v10, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 104
    .line 105
    const-string v13, "triggerStyleRewrite"

    .line 106
    .line 107
    const-string v15, "GenAiVoiceEditManagerImpl.java"

    .line 108
    .line 109
    invoke-interface {v7, v10, v13, v8, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    check-cast v7, Lxhd;

    .line 114
    .line 115
    const-string v8, "Unsupported rewrite type [SDG]"

    .line 116
    .line 117
    invoke-interface {v7, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    invoke-direct {v0}, Liqx;->N()I

    .line 121
    .line 122
    .line 123
    move-result v7

    .line 124
    sget-object v8, Lacdd;->a:Lacdd;

    .line 125
    .line 126
    add-int/lit8 v8, v7, -0x2

    .line 127
    .line 128
    if-eqz v8, :cond_2

    .line 129
    .line 130
    if-eq v8, v11, :cond_1

    .line 131
    .line 132
    if-eq v8, v14, :cond_2

    .line 133
    .line 134
    if-eq v8, v4, :cond_0

    .line 135
    .line 136
    sget-object v4, Lovu;->a:Lovu;

    .line 137
    .line 138
    move-object v6, v4

    .line 139
    goto :goto_1

    .line 140
    :cond_0
    iget-object v2, v0, Liqx;->h:Landroid/content/Context;

    .line 141
    .line 142
    invoke-static {v2, v0, v7}, Lhfb;->a(Landroid/content/Context;Lhfm;I)V

    .line 143
    .line 144
    .line 145
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 146
    .line 147
    .line 148
    goto :goto_2

    .line 149
    :cond_1
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Lxhd;

    .line 157
    .line 158
    const/16 v1, 0x1b1

    .line 159
    .line 160
    invoke-interface {v0, v10, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    check-cast v0, Lxhd;

    .line 165
    .line 166
    const-string v1, "Taking noop for unsupported rewrite type according to flag value [SDG]"

    .line 167
    .line 168
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_2
    iget-object v2, v0, Liqx;->h:Landroid/content/Context;

    .line 173
    .line 174
    invoke-static {v2, v0, v7}, Lhfb;->a(Landroid/content/Context;Lhfm;I)V

    .line 175
    .line 176
    .line 177
    sget v2, Lhfb;->a:I

    .line 178
    .line 179
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 180
    .line 181
    .line 182
    move-result-object v2

    .line 183
    invoke-static {v2}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 184
    .line 185
    .line 186
    move-result-object v2

    .line 187
    invoke-virtual {v0, v12, v2}, Liqx;->t(Ljava/lang/String;Lwrk;)V

    .line 188
    .line 189
    .line 190
    iput-object v3, v0, Liqx;->q:Lhgl;

    .line 191
    .line 192
    iget-object v2, v0, Liqx;->l:Lycf;

    .line 193
    .line 194
    new-instance v3, Liov;

    .line 195
    .line 196
    invoke-direct {v3, v0, v1, v9}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 197
    .line 198
    .line 199
    const-wide/16 v4, 0x7d0

    .line 200
    .line 201
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 202
    .line 203
    invoke-interface {v2, v3, v4, v5, v1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    iput-object v1, v0, Liqx;->A:Lycb;

    .line 208
    .line 209
    goto :goto_2

    .line 210
    :cond_3
    move-object v6, v5

    .line 211
    :goto_1
    invoke-static {}, Losq;->c()Losq;

    .line 212
    .line 213
    .line 214
    move-result-object v4

    .line 215
    invoke-virtual {v4}, Losq;->h()V

    .line 216
    .line 217
    .line 218
    invoke-static {v6}, Liqx;->G(Lovu;)Z

    .line 219
    .line 220
    .line 221
    move-result v4

    .line 222
    if-eqz v4, :cond_4

    .line 223
    .line 224
    iput-object v3, v0, Liqx;->q:Lhgl;

    .line 225
    .line 226
    invoke-virtual {v0}, Liqx;->B()V

    .line 227
    .line 228
    .line 229
    invoke-virtual {v0, v6, v1}, Liqx;->A(Lovu;Ljava/lang/Runnable;)V

    .line 230
    .line 231
    .line 232
    goto :goto_2

    .line 233
    :cond_4
    move-object/from16 v3, p3

    .line 234
    .line 235
    invoke-virtual {v0, v6, v1, v2, v3}, Liqx;->z(Lovu;Ljava/lang/Runnable;Lhfd;Lsmi;)V

    .line 236
    .line 237
    .line 238
    :goto_2
    return-object v6

    .line 239
    :pswitch_data_0
    .packed-switch 0x2
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final c()Lrco;
    .locals 0

    .line 1
    iget-object p0, p0, Liqx;->r:Lrco;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d(Ljava/lang/String;Lhfd;)V
    .locals 13

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Liqx;->s(Z)V

    .line 3
    .line 4
    .line 5
    new-instance v1, Liqs;

    .line 6
    .line 7
    const/4 v2, 0x6

    .line 8
    invoke-direct {v1, v2}, Liqs;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {v1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 12
    .line 13
    .line 14
    iget-object v1, p2, Lhfd;->a:Lhgl;

    .line 15
    .line 16
    iget-object v3, v1, Lhgl;->d:Ljava/lang/String;

    .line 17
    .line 18
    sget v4, Liqx;->d:I

    .line 19
    .line 20
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    invoke-static {v4}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    if-nez v5, :cond_4

    .line 33
    .line 34
    iget-object v5, p0, Liqx;->f:Lhem;

    .line 35
    .line 36
    const/4 v6, 0x0

    .line 37
    if-eqz v5, :cond_0

    .line 38
    .line 39
    invoke-interface {v5, v6}, Lhem;->u(Lqhg;)Lpfg;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    move-object v5, v6

    .line 45
    :goto_0
    if-eqz v5, :cond_4

    .line 46
    .line 47
    new-instance v7, Landroid/text/SpannableStringBuilder;

    .line 48
    .line 49
    invoke-direct {v7}, Landroid/text/SpannableStringBuilder;-><init>()V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 53
    .line 54
    .line 55
    move-result v8

    .line 56
    if-nez v8, :cond_3

    .line 57
    .line 58
    invoke-virtual {p1, v3}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I

    .line 59
    .line 60
    .line 61
    move-result v8

    .line 62
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 63
    .line 64
    .line 65
    move-result v9

    .line 66
    add-int/2addr v9, v8

    .line 67
    const/4 v10, -0x1

    .line 68
    if-ne v8, v10, :cond_1

    .line 69
    .line 70
    invoke-virtual {v3, p1}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 71
    .line 72
    .line 73
    move-result v8

    .line 74
    if-eq v8, v10, :cond_3

    .line 75
    .line 76
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 77
    .line 78
    .line 79
    move-result v9

    .line 80
    move-object v6, p1

    .line 81
    move v8, v0

    .line 82
    goto :goto_1

    .line 83
    :cond_1
    move-object v6, v3

    .line 84
    :goto_1
    invoke-virtual {p1, v0, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v8

    .line 88
    invoke-virtual {p1, v9}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object p1

    .line 92
    invoke-virtual {v7, v8}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v7, v6}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 96
    .line 97
    .line 98
    check-cast v4, Lwrt;

    .line 99
    .line 100
    iget-object v4, v4, Lwrt;->a:Ljava/lang/Object;

    .line 101
    .line 102
    new-instance v9, Landroid/text/style/ForegroundColorSpan;

    .line 103
    .line 104
    check-cast v4, Ljava/lang/Integer;

    .line 105
    .line 106
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 107
    .line 108
    .line 109
    move-result v4

    .line 110
    invoke-direct {v9, v4}, Landroid/text/style/ForegroundColorSpan;-><init>(I)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 114
    .line 115
    .line 116
    move-result v4

    .line 117
    invoke-virtual {v8}, Ljava/lang/String;->length()I

    .line 118
    .line 119
    .line 120
    move-result v8

    .line 121
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 122
    .line 123
    .line 124
    move-result v6

    .line 125
    add-int/2addr v8, v6

    .line 126
    const/16 v6, 0x21

    .line 127
    .line 128
    invoke-virtual {v7, v9, v4, v8, v6}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 132
    .line 133
    .line 134
    move-result v4

    .line 135
    if-nez v4, :cond_2

    .line 136
    .line 137
    invoke-virtual {v7, p1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 138
    .line 139
    .line 140
    :cond_2
    move-object v6, v7

    .line 141
    :cond_3
    if-eqz v6, :cond_4

    .line 142
    .line 143
    invoke-interface {v5, v6}, Lpfg;->d(Ljava/lang/CharSequence;)V

    .line 144
    .line 145
    .line 146
    :cond_4
    iget-object p1, p2, Lhfd;->b:Lhfl;

    .line 147
    .line 148
    iget-object v4, p1, Lhfl;->a:Labbf;

    .line 149
    .line 150
    sget-object v5, Labbf;->e:Labbf;

    .line 151
    .line 152
    const/4 v6, 0x4

    .line 153
    const/4 v7, 0x2

    .line 154
    const/4 v8, 0x3

    .line 155
    const/4 v9, 0x1

    .line 156
    const/4 v10, 0x5

    .line 157
    if-eq v4, v5, :cond_5

    .line 158
    .line 159
    iget-boolean v5, p1, Lhfl;->f:Z

    .line 160
    .line 161
    if-nez v5, :cond_5

    .line 162
    .line 163
    invoke-virtual {p0, v4}, Liqx;->r(Labbf;)Z

    .line 164
    .line 165
    .line 166
    move-result v3

    .line 167
    if-nez v3, :cond_6

    .line 168
    .line 169
    iget-object p0, p0, Liqx;->i:Lqhw;

    .line 170
    .line 171
    iget-object v3, p1, Lhfl;->b:Ljava/lang/String;

    .line 172
    .line 173
    sget-object v5, Lisg;->i:Lisg;

    .line 174
    .line 175
    iget-boolean v11, p1, Lhfl;->c:Z

    .line 176
    .line 177
    invoke-static {v11}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 178
    .line 179
    .line 180
    move-result-object v11

    .line 181
    const/16 v12, 0x8

    .line 182
    .line 183
    new-array v12, v12, [Ljava/lang/Object;

    .line 184
    .line 185
    aput-object v11, v12, v9

    .line 186
    .line 187
    invoke-static {}, Lhes;->c()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v9

    .line 191
    aput-object v9, v12, v7

    .line 192
    .line 193
    iget p1, p1, Lhfl;->h:F

    .line 194
    .line 195
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    aput-object p1, v12, v6

    .line 200
    .line 201
    iget p1, v1, Lhgl;->e:I

    .line 202
    .line 203
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 204
    .line 205
    .line 206
    move-result-object p1

    .line 207
    aput-object p1, v12, v10

    .line 208
    .line 209
    iget p1, v1, Lhgl;->f:I

    .line 210
    .line 211
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 212
    .line 213
    .line 214
    move-result-object p1

    .line 215
    aput-object p1, v12, v2

    .line 216
    .line 217
    iget-object p1, p2, Lhfd;->c:Lheq;

    .line 218
    .line 219
    aput-object v3, v12, v0

    .line 220
    .line 221
    aput-object v4, v12, v8

    .line 222
    .line 223
    const/4 p2, 0x7

    .line 224
    aput-object p1, v12, p2

    .line 225
    .line 226
    invoke-interface {p0, v5, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 227
    .line 228
    .line 229
    goto :goto_2

    .line 230
    :cond_5
    iget-object p0, p0, Liqx;->i:Lqhw;

    .line 231
    .line 232
    sget-object p2, Lisb;->b:Lisb;

    .line 233
    .line 234
    iget-boolean v2, p1, Lhfl;->f:Z

    .line 235
    .line 236
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 237
    .line 238
    .line 239
    move-result-object v2

    .line 240
    new-array v4, v10, [Ljava/lang/Object;

    .line 241
    .line 242
    aput-object v2, v4, v0

    .line 243
    .line 244
    invoke-static {}, Lhes;->c()Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    aput-object v0, v4, v9

    .line 249
    .line 250
    iget-object p1, p1, Lhfl;->g:Labbe;

    .line 251
    .line 252
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    aput-object v0, v4, v8

    .line 261
    .line 262
    iget v0, v1, Lhgl;->f:I

    .line 263
    .line 264
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 265
    .line 266
    .line 267
    move-result-object v0

    .line 268
    aput-object p1, v4, v7

    .line 269
    .line 270
    aput-object v0, v4, v6

    .line 271
    .line 272
    invoke-interface {p0, p2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    :cond_6
    :goto_2
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 80
    return-void
.end method

.method public final dump(Loby;Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Liqx;->D()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    new-instance p3, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    const-string v0, "isActivated="

    .line 8
    .line 9
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-boolean p1, p0, Liqx;->t:Z

    .line 23
    .line 24
    new-instance p3, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    const-string v0, "activateSdAutoFixItChip="

    .line 27
    .line 28
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    iget-boolean p1, p0, Liqx;->u:Z

    .line 42
    .line 43
    new-instance p3, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    const-string v0, "activateConsumeSdCommand="

    .line 46
    .line 47
    invoke-direct {p3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    iget-object p0, p0, Liqx;->r:Lrco;

    .line 61
    .line 62
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    const-string p1, "currentTriggerInfo="

    .line 71
    .line 72
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-interface {p2, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    iget-object v0, p0, Liqx;->p:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Liqx;->p:Lycb;

    .line 11
    .line 12
    invoke-virtual {p0}, Liqx;->C()V

    .line 13
    .line 14
    .line 15
    sget-object p0, Liqx;->a:Lxhg;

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
    const/16 v0, 0x2ce

    .line 24
    .line 25
    const-string v1, "GenAiVoiceEditManagerImpl.java"

    .line 26
    .line 27
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 28
    .line 29
    const-string v3, "maybeCancelGenAiResponseForSmartEdit"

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
    const-string v0, "SmartEdit: Cancelled ongoing GenAI response [SDG]"

    .line 38
    .line 39
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Liqx;->e:Lhwf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lhwf;->aa(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(Ljava/lang/Runnable;Lhfd;Lsmi;)V
    .locals 2

    .line 1
    sget-object v0, Lovu;->a:Lovu;

    .line 2
    .line 3
    invoke-static {}, Losq;->c()Losq;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1}, Losq;->h()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v0, p1, p2, p3}, Liqx;->z(Lovu;Ljava/lang/Runnable;Lhfd;Lsmi;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GenAiVoiceEditManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h(Lsmi;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Liqx;->s(Z)V

    .line 3
    .line 4
    .line 5
    iget-object v0, p0, Liqx;->e:Lhwf;

    .line 6
    .line 7
    invoke-interface {v0}, Lhwf;->t()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    new-instance v2, Liov;

    .line 12
    .line 13
    const/4 v3, 0x4

    .line 14
    invoke-direct {v2, p0, p1, v3}, Liov;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1, v2}, Lhwf;->N(Landroid/content/Context;Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final i(Ljava/lang/Runnable;Lhfd;Ljava/util/function/Function;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Liqx;->s(Z)V

    .line 3
    .line 4
    .line 5
    iget-object v1, p0, Liqx;->e:Lhwf;

    .line 6
    .line 7
    invoke-interface {v1}, Lhwf;->t()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    new-instance v2, Liqt;

    .line 12
    .line 13
    invoke-direct {v2, p0, p2, p1, p3}, Liqt;-><init>(Liqx;Lhfd;Ljava/lang/Runnable;Ljava/util/function/Function;)V

    .line 14
    .line 15
    .line 16
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    const p3, 0x7f1409b0

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1, p3, v0}, Lcgm;->x(IZ)Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-eqz p1, :cond_0

    .line 28
    .line 29
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object p1, p2, Lhfd;->c:Lheq;

    .line 34
    .line 35
    iget-object p0, p0, Liqx;->B:Lhwq;

    .line 36
    .line 37
    iget-object p2, p0, Lhwq;->b:Ljava/lang/Runnable;

    .line 38
    .line 39
    iput-object v2, p0, Lhwq;->b:Ljava/lang/Runnable;

    .line 40
    .line 41
    iput-object p1, p0, Lhwq;->c:Lheq;

    .line 42
    .line 43
    if-nez p2, :cond_1

    .line 44
    .line 45
    const-string p0, "SmartEditConsent"

    .line 46
    .line 47
    sget-object p1, Lnds;->a:Lndt;

    .line 48
    .line 49
    invoke-interface {p1, v1, p0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    :goto_0
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    iget-object v0, p0, Liqx;->r:Lrco;

    .line 2
    .line 3
    invoke-static {v0}, Lrco;->w(Lrco;)Lxtw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Liqx;->e:Lhwf;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-interface {v1, v0, v2}, Lhwf;->ab(Lxtw;Lovu;)Z

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    invoke-virtual {p0, v0}, Liqx;->s(Z)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final k(Lhwf;Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    iget-object p1, p0, Liqx;->D:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, p2, p3}, Liqx;->l(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 8
    .line 9
    .line 10
    new-instance p1, Liqs;

    .line 11
    .line 12
    const/4 p2, 0x5

    .line 13
    invoke-direct {p1, p2}, Liqs;-><init>(I)V

    .line 14
    .line 15
    .line 16
    invoke-static {p1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Liqx;->j:Lhqh;

    .line 20
    .line 21
    invoke-virtual {p1}, Lhqh;->q()V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Liqx;->B:Lhwq;

    .line 25
    .line 26
    iget-object p1, p0, Lhwq;->a:Lndy;

    .line 27
    .line 28
    if-nez p1, :cond_0

    .line 29
    .line 30
    new-instance p1, Lhwp;

    .line 31
    .line 32
    invoke-direct {p1, p0}, Lhwp;-><init>(Lhwq;)V

    .line 33
    .line 34
    .line 35
    iput-object p1, p0, Lhwq;->a:Lndy;

    .line 36
    .line 37
    iget-object p0, p0, Lhwq;->a:Lndy;

    .line 38
    .line 39
    invoke-virtual {p0}, Lndy;->g()V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final l(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 4

    .line 1
    invoke-static {p1}, Lfhf;->bJ(Landroid/view/inputmethod/EditorInfo;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    sget-object p1, Liqx;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Lxhd;

    .line 15
    .line 16
    const/16 p2, 0x10f

    .line 17
    .line 18
    const-string v0, "GenAiVoiceEditManagerImpl.java"

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 21
    .line 22
    const-string v3, "onAppOrNetworkChangedInternal"

    .line 23
    .line 24
    invoke-interface {p1, v2, v3, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Lxhd;

    .line 29
    .line 30
    const-string p2, "Invalid or password app for voice proofread [SDG]"

    .line 31
    .line 32
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p0, Liqx;->D:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 36
    .line 37
    invoke-virtual {p1, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 38
    .line 39
    .line 40
    iput-boolean v1, p0, Liqx;->t:Z

    .line 41
    .line 42
    iput-boolean v1, p0, Liqx;->u:Z

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    iget-object v0, p0, Liqx;->D:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 46
    .line 47
    const/4 v2, 0x1

    .line 48
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 49
    .line 50
    .line 51
    iput-boolean v2, p0, Liqx;->u:Z

    .line 52
    .line 53
    if-eqz p2, :cond_1

    .line 54
    .line 55
    iget-object p2, p0, Liqx;->v:Lrfe;

    .line 56
    .line 57
    invoke-static {p1, p2}, Lhpo;->g(Landroid/view/inputmethod/EditorInfo;Lrfe;)Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-eqz p1, :cond_1

    .line 62
    .line 63
    move v1, v2

    .line 64
    :cond_1
    iput-boolean v1, p0, Liqx;->t:Z

    .line 65
    .line 66
    :goto_0
    new-instance p1, Labs;

    .line 67
    .line 68
    const/16 p2, 0x14

    .line 69
    .line 70
    invoke-direct {p1, p0, p2}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    invoke-static {p1}, Lipw;->d(Ljava/util/function/Function;)V

    .line 74
    .line 75
    .line 76
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Liqx;->D()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    iget-boolean v0, p0, Liqx;->C:Z

    .line 9
    .line 10
    if-eqz v0, :cond_3

    .line 11
    .line 12
    iget-object v0, p1, Lojj;->b:[Lqey;

    .line 13
    .line 14
    if-eqz v0, :cond_3

    .line 15
    .line 16
    array-length v2, v0

    .line 17
    if-lez v2, :cond_3

    .line 18
    .line 19
    invoke-virtual {p1}, Lojj;->a()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/16 v3, -0x27b8

    .line 24
    .line 25
    const/4 v4, 0x1

    .line 26
    if-ne v2, v3, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0}, Liqx;->j()V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const/16 v3, -0x27c7

    .line 33
    .line 34
    if-ne v2, v3, :cond_2

    .line 35
    .line 36
    aget-object p0, v0, v1

    .line 37
    .line 38
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 39
    .line 40
    instance-of p1, p0, Landroid/util/Pair;

    .line 41
    .line 42
    if-eqz p1, :cond_1

    .line 43
    .line 44
    check-cast p0, Landroid/util/Pair;

    .line 45
    .line 46
    iget-object p1, p0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object p0, p0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 49
    .line 50
    instance-of v0, p1, Ljava/lang/Integer;

    .line 51
    .line 52
    if-eqz v0, :cond_1

    .line 53
    .line 54
    instance-of p0, p0, Lrco;

    .line 55
    .line 56
    if-eqz p0, :cond_1

    .line 57
    .line 58
    check-cast p1, Ljava/lang/Integer;

    .line 59
    .line 60
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    invoke-static {p0}, Liqx;->J(I)V

    .line 65
    .line 66
    .line 67
    :cond_1
    :goto_0
    move v1, v4

    .line 68
    goto :goto_1

    .line 69
    :cond_2
    const v3, -0x9c42

    .line 70
    .line 71
    .line 72
    if-eq v2, v3, :cond_3

    .line 73
    .line 74
    aget-object v0, v0, v1

    .line 75
    .line 76
    invoke-static {p1, v0}, Lrfl;->c(Lojj;Lqey;)Z

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    if-eqz p1, :cond_3

    .line 81
    .line 82
    invoke-direct {p0}, Liqx;->K()V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0, v1}, Liqx;->f(Z)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0, v1}, Liqx;->s(Z)V

    .line 89
    .line 90
    .line 91
    :cond_3
    :goto_1
    return v1
.end method

.method public final n()V
    .locals 3

    .line 1
    iget-object v0, p0, Liqx;->D:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Liqx;->r:Lrco;

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Liqx;->s(Z)V

    .line 11
    .line 12
    .line 13
    iget-object v2, p0, Liqx;->o:Lycb;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v2, v1}, Lycb;->cancel(Z)Z

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Liqx;->o:Lycb;

    .line 21
    .line 22
    :cond_0
    iget-object v2, p0, Liqx;->p:Lycb;

    .line 23
    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    invoke-interface {v2, v1}, Lycb;->cancel(Z)Z

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Liqx;->p:Lycb;

    .line 30
    .line 31
    :cond_1
    invoke-direct {p0}, Liqx;->K()V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Liqx;->s:Ljava/lang/String;

    .line 35
    .line 36
    iget-object p0, p0, Liqx;->B:Lhwq;

    .line 37
    .line 38
    iget-object v1, p0, Lhwq;->a:Lndy;

    .line 39
    .line 40
    if-eqz v1, :cond_2

    .line 41
    .line 42
    invoke-virtual {v1}, Lndy;->h()V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lhwq;->a:Lndy;

    .line 46
    .line 47
    :cond_2
    iput-object v0, p0, Lhwq;->b:Ljava/lang/Runnable;

    .line 48
    .line 49
    new-instance p0, Liqs;

    .line 50
    .line 51
    const/16 v0, 0x9

    .line 52
    .line 53
    invoke-direct {p0, v0}, Liqs;-><init>(I)V

    .line 54
    .line 55
    .line 56
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 57
    .line 58
    .line 59
    return-void
.end method

.method public final o(Lpfx;Z)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Liqx;->D()Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-eqz p2, :cond_3

    .line 6
    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    iget-object p2, p1, Lpfx;->b:Lpgc;

    .line 10
    .line 11
    invoke-static {p2}, Lpgc;->d(Lpgc;)Z

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    if-nez p2, :cond_1

    .line 16
    .line 17
    invoke-virtual {p1}, Lpfx;->n()Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-nez p2, :cond_1

    .line 22
    .line 23
    invoke-direct {p0}, Liqx;->K()V

    .line 24
    .line 25
    .line 26
    iget-boolean p2, p0, Liqx;->C:Z

    .line 27
    .line 28
    if-eqz p2, :cond_3

    .line 29
    .line 30
    iget-object p2, p0, Liqx;->r:Lrco;

    .line 31
    .line 32
    if-eqz p2, :cond_0

    .line 33
    .line 34
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-virtual {p2, p1}, Lrco;->z(Ljava/lang/CharSequence;)Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    if-nez p1, :cond_3

    .line 43
    .line 44
    :cond_0
    sget-object p1, Lrbq;->i:Lrbq;

    .line 45
    .line 46
    const-wide/16 v0, 0x1f4

    .line 47
    .line 48
    invoke-direct {p0, p1, v0, v1}, Liqx;->L(Lrbq;J)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    const/4 p2, 0x0

    .line 53
    iput-object p2, p0, Liqx;->r:Lrco;

    .line 54
    .line 55
    const/4 p2, 0x0

    .line 56
    if-eqz p1, :cond_2

    .line 57
    .line 58
    invoke-virtual {p1}, Lpfx;->n()Z

    .line 59
    .line 60
    .line 61
    move-result p1

    .line 62
    if-eqz p1, :cond_2

    .line 63
    .line 64
    const/4 p2, 0x1

    .line 65
    :cond_2
    invoke-virtual {p0, p2}, Liqx;->s(Z)V

    .line 66
    .line 67
    .line 68
    :cond_3
    :goto_0
    return-void
.end method

.method public final p(Z)V
    .locals 3

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-boolean v0, p0, Liqx;->C:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lrbq;->h:Lrbq;

    .line 8
    .line 9
    const-wide/16 v1, 0xc8

    .line 10
    .line 11
    invoke-direct {p0, v0, v1, v2}, Liqx;->L(Lrbq;J)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iput-boolean p1, p0, Liqx;->C:Z

    .line 15
    .line 16
    return-void
.end method

.method public final synthetic q()V
    .locals 0

    .line 1
    return-void
.end method

.method public final r(Labbf;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Liqx;->y:Lwyx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final s(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Liqx;->z:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Liqx;->n:Lycb;

    .line 8
    .line 9
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 10
    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    iput-object p1, p0, Liqx;->s:Ljava/lang/String;

    .line 16
    .line 17
    new-instance p0, Liqs;

    .line 18
    .line 19
    const/4 p1, 0x2

    .line 20
    invoke-direct {p0, p1}, Liqs;-><init>(I)V

    .line 21
    .line 22
    .line 23
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance p0, Liqs;

    .line 28
    .line 29
    const/4 p1, 0x3

    .line 30
    invoke-direct {p0, p1}, Liqs;-><init>(I)V

    .line 31
    .line 32
    .line 33
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t(Ljava/lang/String;Lwrk;)V
    .locals 4

    .line 1
    new-instance v0, Landroid/text/SpannableStringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/text/SpannableStringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p1}, Landroid/text/SpannableStringBuilder;->append(Ljava/lang/CharSequence;)Landroid/text/SpannableStringBuilder;

    .line 7
    .line 8
    .line 9
    new-instance v1, Landroid/text/style/ForegroundColorSpan;

    .line 10
    .line 11
    check-cast p2, Lwrt;

    .line 12
    .line 13
    iget-object p2, p2, Lwrt;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p2, Ljava/lang/Integer;

    .line 16
    .line 17
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    invoke-direct {v1, p2}, Landroid/text/style/ForegroundColorSpan;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    const/16 v2, 0x21

    .line 29
    .line 30
    const/4 v3, 0x0

    .line 31
    invoke-virtual {v0, v1, v3, p2, v2}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Liqx;->f:Lhem;

    .line 35
    .line 36
    const/4 p2, 0x0

    .line 37
    if-eqz p0, :cond_0

    .line 38
    .line 39
    invoke-interface {p0, p2}, Lhem;->u(Lqhg;)Lpfg;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    :cond_0
    if-eqz p2, :cond_1

    .line 44
    .line 45
    invoke-interface {p2}, Lpfg;->f()Z

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    invoke-interface {p2, p0, v3, v0}, Lpfg;->h(IILjava/lang/CharSequence;)Z

    .line 53
    .line 54
    .line 55
    :cond_1
    return-void
.end method

.method public final u(Lovw;Lxtw;)V
    .locals 8

    .line 1
    iget-object v0, p0, Liqx;->r:Lrco;

    .line 2
    .line 3
    sget-object v1, Lxtw;->l:Lxtw;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ne p2, v1, :cond_1

    .line 7
    .line 8
    sget-object p2, Lacdd;->a:Lacdd;

    .line 9
    .line 10
    invoke-virtual {p1}, Lovw;->ordinal()I

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    const/4 v3, 0x2

    .line 15
    const v4, 0x7f14082d

    .line 16
    .line 17
    .line 18
    if-eq p2, v3, :cond_2

    .line 19
    .line 20
    const/4 v3, 0x3

    .line 21
    if-eq p2, v3, :cond_0

    .line 22
    .line 23
    const/4 v3, 0x4

    .line 24
    if-ne p2, v3, :cond_2

    .line 25
    .line 26
    const v4, 0x7f140227

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move v4, v2

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    const/4 p2, 0x1

    .line 33
    invoke-static {p1, p2}, Lhqd;->a(Lovw;Z)I

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    :cond_2
    :goto_0
    iget-object p2, p0, Liqx;->j:Lhqh;

    .line 38
    .line 39
    invoke-virtual {p2}, Lhqh;->k()V

    .line 40
    .line 41
    .line 42
    sget-object p2, Liqx;->a:Lxhg;

    .line 43
    .line 44
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    check-cast p2, Lxhd;

    .line 49
    .line 50
    const/16 v3, 0x601

    .line 51
    .line 52
    const-string v5, "GenAiVoiceEditManagerImpl.java"

    .line 53
    .line 54
    const-string v6, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 55
    .line 56
    const-string v7, "handleError"

    .line 57
    .line 58
    invoke-interface {p2, v6, v7, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    check-cast p2, Lxhd;

    .line 63
    .line 64
    const-string v3, "handleError: errorCode=%s [SDG]"

    .line 65
    .line 66
    invoke-interface {p2, v3, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0, v2}, Liqx;->s(Z)V

    .line 70
    .line 71
    .line 72
    if-eqz v4, :cond_4

    .line 73
    .line 74
    if-eqz v0, :cond_4

    .line 75
    .line 76
    invoke-static {v4}, Lhqd;->c(I)Z

    .line 77
    .line 78
    .line 79
    move-result p1

    .line 80
    const/4 p2, 0x0

    .line 81
    const-string v3, "jarvis_error_toast"

    .line 82
    .line 83
    if-eqz p1, :cond_3

    .line 84
    .line 85
    iget-object p1, v0, Lrco;->a:Lxtw;

    .line 86
    .line 87
    if-eq p1, v1, :cond_3

    .line 88
    .line 89
    iget-object p1, p0, Liqx;->h:Landroid/content/Context;

    .line 90
    .line 91
    new-instance v1, Lhrb;

    .line 92
    .line 93
    const/16 v5, 0x11

    .line 94
    .line 95
    invoke-direct {v1, p0, v0, v5, p2}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 96
    .line 97
    .line 98
    const p0, 0x7f140509

    .line 99
    .line 100
    .line 101
    invoke-static {p1, v3, v4, p0, v1}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 102
    .line 103
    .line 104
    goto :goto_1

    .line 105
    :cond_3
    iget-object p0, p0, Liqx;->h:Landroid/content/Context;

    .line 106
    .line 107
    const/4 p1, -0x1

    .line 108
    invoke-static {p0, v3, v4, p1, p2}, Lhqd;->b(Landroid/content/Context;Ljava/lang/String;IILandroid/view/View$OnClickListener;)V

    .line 109
    .line 110
    .line 111
    :cond_4
    :goto_1
    new-instance p0, Liqs;

    .line 112
    .line 113
    invoke-direct {p0, v2}, Liqs;-><init>(I)V

    .line 114
    .line 115
    .line 116
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 117
    .line 118
    .line 119
    return-void
.end method

.method public final v(Lrco;Z)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Liqx;->D()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object v0, p1, Lrco;->c:Lpgo;

    .line 9
    .line 10
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v2}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    iget-object v3, p0, Liqx;->s:Ljava/lang/String;

    .line 19
    .line 20
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    if-eqz p2, :cond_2

    .line 27
    .line 28
    :cond_0
    new-instance p2, Labs;

    .line 29
    .line 30
    const/16 v2, 0x12

    .line 31
    .line 32
    invoke-direct {p2, p0, v2}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    invoke-static {p2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 36
    .line 37
    .line 38
    iput-object v1, p0, Liqx;->r:Lrco;

    .line 39
    .line 40
    invoke-virtual {p0}, Liqx;->D()Z

    .line 41
    .line 42
    .line 43
    move-result p2

    .line 44
    if-eqz p2, :cond_2

    .line 45
    .line 46
    iput-object p1, p0, Liqx;->r:Lrco;

    .line 47
    .line 48
    invoke-virtual {v0}, Lpgo;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    iput-object p1, p0, Liqx;->s:Ljava/lang/String;

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    iput-object v1, p0, Liqx;->r:Lrco;

    .line 60
    .line 61
    :cond_2
    :goto_0
    return-void
.end method

.method public final synthetic w()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic x(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final y(Lpgo;Ljava/lang/String;)V
    .locals 3

    .line 1
    iget-object p0, p0, Liqx;->f:Lhem;

    .line 2
    .line 3
    const-string v0, "restoreText"

    .line 4
    .line 5
    const-string v1, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 6
    .line 7
    const-string v2, "GenAiVoiceEditManagerImpl.java"

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1, p2}, Lhem;->z(Lpgo;Ljava/lang/CharSequence;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_1

    .line 16
    .line 17
    sget-object p0, Liqx;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const/16 p1, 0x5e6

    .line 26
    .line 27
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p1, "Failed to revert smart edit state. [SDG]"

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    sget-object p0, Liqx;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lxhd;

    .line 46
    .line 47
    const/16 p1, 0x5e9

    .line 48
    .line 49
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const-string p1, "GenAiEdit is unavailable to revert smart edit state. [SDG]"

    .line 56
    .line 57
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    :cond_1
    :goto_0
    return-void
.end method

.method public final z(Lovu;Ljava/lang/Runnable;Lhfd;Lsmi;)V
    .locals 8

    .line 1
    invoke-direct {p0, p2}, Liqx;->M(Ljava/lang/Runnable;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    if-nez p3, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p1, p3, Lhfd;->a:Lhgl;

    .line 12
    .line 13
    :goto_0
    iput-object p1, p0, Liqx;->q:Lhgl;

    .line 14
    .line 15
    invoke-virtual {p0}, Liqx;->B()V

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_1
    sget-object v0, Lxtw;->q:Lxtw;

    .line 20
    .line 21
    invoke-static {v0}, Lrco;->t(Lxtw;)Lrco;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sget-object v1, Lovu;->a:Lovu;

    .line 26
    .line 27
    if-ne p1, v1, :cond_2

    .line 28
    .line 29
    if-eqz p3, :cond_2

    .line 30
    .line 31
    invoke-static {v0}, Lrco;->r(Lrco;)Lrcm;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iget-object v1, p3, Lhfd;->a:Lhgl;

    .line 36
    .line 37
    iget-object v1, v1, Lhgl;->c:Ljava/lang/String;

    .line 38
    .line 39
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-virtual {v0, v1}, Lrcm;->i(Lj$/util/Optional;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Lrcm;->a()Lrco;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    :cond_2
    sget-object v1, Lojw;->i:Lojw;

    .line 51
    .line 52
    new-instance v2, Liqw;

    .line 53
    .line 54
    const/4 v7, 0x0

    .line 55
    move-object v3, p0

    .line 56
    move-object v6, p2

    .line 57
    move-object v4, p3

    .line 58
    move-object v5, p4

    .line 59
    invoke-direct/range {v2 .. v7}, Liqw;-><init>(Liqx;Lhfd;Lsmi;Ljava/lang/Runnable;I)V

    .line 60
    .line 61
    .line 62
    const/4 p0, 0x0

    .line 63
    invoke-static {v1, v0, p0, p1, v2}, Lfhf;->bG(Lojw;Lrco;ZLovu;Ljava/util/function/Consumer;)V

    .line 64
    .line 65
    .line 66
    :goto_1
    return-void
.end method
