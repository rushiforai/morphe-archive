.class public abstract Llna;
.super Llmj;
.source "PG"

# interfaces
.implements Llje;


# static fields
.field public static volatile s:Ljava/util/concurrent/Executor;


# instance fields
.field private final t:Ljava/util/Set;

.field private final u:Landroid/accounts/Account;


# direct methods
.method protected constructor <init>(Landroid/content/Context;Landroid/os/Looper;ILlmn;Llkr;Llls;)V
    .locals 9

    .line 1
    invoke-static {p1}, Llng;->b(Landroid/content/Context;)Llng;

    .line 2
    .line 3
    .line 4
    move-result-object v3

    .line 5
    sget-object v4, Llic;->a:Llic;

    .line 6
    .line 7
    new-instance v6, Ladxy;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-direct {v6, p5, v0}, Ladxy;-><init>(Ljava/lang/Object;[B)V

    .line 11
    .line 12
    .line 13
    new-instance v7, Ladxy;

    .line 14
    .line 15
    invoke-direct {v7, p6, v0}, Ladxy;-><init>(Ljava/lang/Object;[B)V

    .line 16
    .line 17
    .line 18
    iget-object v8, p4, Llmn;->e:Ljava/lang/String;

    .line 19
    .line 20
    move-object v0, p0

    .line 21
    move-object v1, p1

    .line 22
    move-object v2, p2

    .line 23
    move v5, p3

    .line 24
    invoke-direct/range {v0 .. v8}, Llmj;-><init>(Landroid/content/Context;Landroid/os/Looper;Llng;Llid;ILadxy;Ladxy;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p4, Llmn;->a:Landroid/accounts/Account;

    .line 28
    .line 29
    iput-object p0, v0, Llna;->u:Landroid/accounts/Account;

    .line 30
    .line 31
    iget-object p0, p4, Llmn;->c:Ljava/util/Set;

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result p2

    .line 41
    if-eqz p2, :cond_1

    .line 42
    .line 43
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    check-cast p2, Lcom/google/android/gms/common/api/Scope;

    .line 48
    .line 49
    invoke-interface {p0, p2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result p2

    .line 53
    if-eqz p2, :cond_0

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 57
    .line 58
    const-string p1, "Expanding scopes is not permitted, use implied scopes instead"

    .line 59
    .line 60
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw p0

    .line 64
    :cond_1
    iput-object p0, v0, Llna;->t:Ljava/util/Set;

    .line 65
    .line 66
    sget-object p0, Llna;->s:Ljava/util/concurrent/Executor;

    .line 67
    .line 68
    if-nez p0, :cond_3

    .line 69
    .line 70
    const-class p0, Llna;

    .line 71
    .line 72
    monitor-enter p0

    .line 73
    :try_start_0
    sget-object p1, Llna;->s:Ljava/util/concurrent/Executor;

    .line 74
    .line 75
    if-nez p1, :cond_2

    .line 76
    .line 77
    invoke-virtual {v1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    invoke-static {p1}, Llne;->a(Ljava/lang/String;)Z

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    if-eqz p1, :cond_2

    .line 86
    .line 87
    invoke-static {v1}, Llnc;->a(Landroid/content/Context;)Llnc;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    sput-object p1, Llna;->s:Ljava/util/concurrent/Executor;

    .line 92
    .line 93
    :cond_2
    monitor-exit p0

    .line 94
    goto :goto_2

    .line 95
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 96
    throw p1

    .line 97
    :catchall_0
    move-exception v0

    .line 98
    move-object p1, v0

    .line 99
    goto :goto_1

    .line 100
    :cond_3
    :goto_2
    return-void
.end method


# virtual methods
.method public final H()[Llhz;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    new-array p0, p0, [Llhz;

    .line 3
    .line 4
    return-object p0
.end method

.method public a()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final j()Ljava/util/Set;
    .locals 1

    .line 1
    invoke-virtual {p0}, Llmj;->o()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Llna;->t:Ljava/util/Set;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method

.method public final s()Landroid/accounts/Account;
    .locals 0

    .line 1
    iget-object p0, p0, Llna;->u:Landroid/accounts/Account;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final y()Ljava/util/Set;
    .locals 0

    .line 1
    iget-object p0, p0, Llna;->t:Ljava/util/Set;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final z()Ljava/util/concurrent/Executor;
    .locals 0

    .line 1
    sget-object p0, Llna;->s:Ljava/util/concurrent/Executor;

    .line 2
    .line 3
    return-object p0
.end method
