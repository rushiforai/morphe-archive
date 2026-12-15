.class public final Llrc;
.super Llna;
.source "PG"


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/os/Looper;Llkr;Llls;)V
    .locals 10

    .line 1
    new-instance v0, Lljm;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lljm;-><init>(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lmfw;->b:Lmfw;

    .line 7
    .line 8
    iget-object v3, v0, Lljm;->e:Ljava/util/Map;

    .line 9
    .line 10
    sget-object v4, Lmfv;->e:Lrig;

    .line 11
    .line 12
    invoke-interface {v3, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    iget-object v1, v0, Lljm;->e:Ljava/util/Map;

    .line 19
    .line 20
    invoke-interface {v1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Lmfw;

    .line 25
    .line 26
    :cond_0
    move-object v9, v1

    .line 27
    new-instance v3, Llmn;

    .line 28
    .line 29
    iget-object v5, v0, Lljm;->a:Ljava/util/Set;

    .line 30
    .line 31
    iget-object v6, v0, Lljm;->d:Ljava/util/Map;

    .line 32
    .line 33
    iget-object v7, v0, Lljm;->b:Ljava/lang/String;

    .line 34
    .line 35
    iget-object v8, v0, Lljm;->c:Ljava/lang/String;

    .line 36
    .line 37
    const/4 v4, 0x0

    .line 38
    invoke-direct/range {v3 .. v9}, Llmn;-><init>(Landroid/accounts/Account;Ljava/util/Set;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;Lmfw;)V

    .line 39
    .line 40
    .line 41
    const/16 v4, 0x19

    .line 42
    .line 43
    move-object v1, p0

    .line 44
    move-object v2, p1

    .line 45
    move-object v6, p3

    .line 46
    move-object v7, p4

    .line 47
    move-object v5, v3

    .line 48
    move-object v3, p2

    .line 49
    invoke-direct/range {v1 .. v7}, Llna;-><init>(Landroid/content/Context;Landroid/os/Looper;ILlmn;Llkr;Llls;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const p0, 0xc35000

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final synthetic b(Landroid/os/IBinder;)Landroid/os/IInterface;
    .locals 1

    .line 1
    const-string p0, "com.google.android.gms.droidguard.internal.IDroidGuardService"

    .line 2
    .line 3
    invoke-interface {p1, p0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    instance-of v0, p0, Llql;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p0, Llql;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance p0, Llql;

    .line 15
    .line 16
    invoke-direct {p0, p1}, Llql;-><init>(Landroid/os/IBinder;)V

    .line 17
    .line 18
    .line 19
    :goto_0
    return-object p0
.end method

.method protected final c()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "com.google.android.gms.droidguard.internal.IDroidGuardService"

    .line 2
    .line 3
    return-object p0
.end method

.method protected final d()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "com.google.android.gms.droidguard.service.START"

    .line 2
    .line 3
    return-object p0
.end method
