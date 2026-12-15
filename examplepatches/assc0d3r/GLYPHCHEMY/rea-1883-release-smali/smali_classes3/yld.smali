.class public final synthetic Lyld;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 13
    iput-object p1, p0, Lyld;->b:Ljava/lang/Object;

    iput-object p2, p0, Lyld;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;[B)V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lyld;->a:Ljava/lang/Object;

    iput-object p2, p0, Lyld;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lnwi;Lnst;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lyld;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lyld;->b:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public static final d(Ljava/lang/String;Lvqk;)V
    .locals 5

    .line 1
    sget-object v0, Lrnx;->a:Lxhg;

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
    const/16 v1, 0x54

    .line 10
    .line 11
    const-string v2, "SurveyManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/survey/SurveyManager$1"

    .line 14
    .line 15
    const-string v4, "onRequestFailed"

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
    const-string v1, "Failed to fetch survey (trigger id: %s, error: %s.)"

    .line 24
    .line 25
    invoke-interface {v0, v1, p0, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    invoke-static {}, Lrnx;->c()V

    .line 29
    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method public final a(Lydn;)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-virtual {p1}, Lydn;->a()Lydf;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lyld;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v2, Lylk;

    .line 12
    .line 13
    check-cast v1, Laaqe;

    .line 14
    .line 15
    iget-object v1, v1, Laaqe;->b:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v1, Ljava/lang/Class;

    .line 18
    .line 19
    invoke-direct {v2, v0, v1}, Lylk;-><init>(Ljava/lang/Class;Ljava/lang/Class;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lyld;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lyle;

    .line 25
    .line 26
    iget-object p0, p0, Lyle;->b:Ljava/util/Map;

    .line 27
    .line 28
    invoke-interface {p0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lykz;

    .line 33
    .line 34
    if-eqz p0, :cond_0

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Lykz;->a(Lydf;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0

    .line 41
    :cond_0
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 46
    .line 47
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    new-instance v1, Ljava/lang/StringBuilder;

    .line 56
    .line 57
    const-string v2, "No PrimitiveConstructor registered for key class "

    .line 58
    .line 59
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    const-string p0, " and primitive "

    .line 66
    .line 67
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    throw p1
.end method

.method public final b(Ltfx;Ltfw;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lyld;->b:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v1, Lhpa;

    .line 4
    .line 5
    check-cast v0, Ltjy;

    .line 6
    .line 7
    iget-object v5, v0, Ltjy;->g:Lkyd;

    .line 8
    .line 9
    iget-object p0, p0, Lyld;->a:Ljava/lang/Object;

    .line 10
    .line 11
    move-object v2, p0

    .line 12
    check-cast v2, Ltgb;

    .line 13
    .line 14
    const/16 v6, 0xe

    .line 15
    .line 16
    move-object v3, p1

    .line 17
    move-object v4, p2

    .line 18
    invoke-direct/range {v1 .. v6}, Lhpa;-><init>(Ltgb;Ltfx;Ltfw;Lkyd;I)V

    .line 19
    .line 20
    .line 21
    iget-object p0, v2, Ltgb;->b:Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    invoke-interface {p0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final c(Lvqv;)V
    .locals 5

    .line 1
    sget-object v0, Lrnx;->a:Lxhg;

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
    const/16 v1, 0x4d

    .line 10
    .line 11
    const-string v2, "SurveyManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/survey/SurveyManager$1"

    .line 14
    .line 15
    const-string v4, "onRequestSuccess"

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
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    new-instance v0, Lyld;

    .line 27
    .line 28
    iget-object v1, p0, Lyld;->a:Ljava/lang/Object;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    invoke-direct {v0, v1, p1, v2}, Lyld;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 32
    .line 33
    .line 34
    sget-object p1, Lrob;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 35
    .line 36
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    iget-object p0, p0, Lyld;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Lroa;

    .line 43
    .line 44
    iget v1, p0, Lroa;->a:I

    .line 45
    .line 46
    if-ne v1, p1, :cond_0

    .line 47
    .line 48
    invoke-static {}, Lrjb;->d()Z

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    if-eqz p1, :cond_0

    .line 53
    .line 54
    iget-object p1, p0, Lroa;->c:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object p0, p0, Lroa;->b:Ljava/lang/Object;

    .line 57
    .line 58
    move-object v1, p0

    .line 59
    check-cast v1, Landroid/content/Context;

    .line 60
    .line 61
    move-object v2, p1

    .line 62
    check-cast v2, Ljava/lang/String;

    .line 63
    .line 64
    invoke-static {v1, v2}, Lrob;->b(Landroid/content/Context;Ljava/lang/String;)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-nez v1, :cond_0

    .line 69
    .line 70
    invoke-static {}, Lnrp;->I()Loyq;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    const-string v2, "SURVEY_ONBOARDING_BANNER"

    .line 75
    .line 76
    invoke-virtual {v1, v2}, Loyq;->s(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    const/4 v2, 0x1

    .line 80
    invoke-virtual {v1, v2}, Loyq;->l(Z)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v1, v2}, Loyq;->m(Z)V

    .line 84
    .line 85
    .line 86
    new-instance v2, Lkrb;

    .line 87
    .line 88
    const/16 v3, 0xc

    .line 89
    .line 90
    invoke-direct {v2, v0, v3}, Lkrb;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    iput-object v2, v1, Loyq;->b:Loyy;

    .line 94
    .line 95
    new-instance v0, Lqqo;

    .line 96
    .line 97
    const/16 v2, 0x11

    .line 98
    .line 99
    invoke-direct {v0, p0, p1, v2}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 100
    .line 101
    .line 102
    iput-object v0, v1, Loyq;->k:Ljava/lang/Runnable;

    .line 103
    .line 104
    const p0, 0x7f14006e

    .line 105
    .line 106
    .line 107
    invoke-virtual {v1, p0}, Loyq;->i(I)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v1}, Loyq;->a()Loyz;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 115
    .line 116
    .line 117
    :cond_0
    return-void
.end method
