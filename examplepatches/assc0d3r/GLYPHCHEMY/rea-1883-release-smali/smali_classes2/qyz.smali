.class public final Lqyz;
.super Leml;
.source "PG"

# interfaces
.implements Lqza;


# instance fields
.field private final a:Ljava/lang/ref/WeakReference;


# direct methods
.method public constructor <init>(Lqym;)V
    .locals 1

    .line 1
    const-string v0, "com.google.android.libraries.inputmethod.preferences.ICrossProcessPreferenceClient"

    .line 2
    .line 3
    invoke-direct {p0, v0}, Leml;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/lang/ref/WeakReference;

    .line 7
    .line 8
    invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lqyz;->a:Ljava/lang/ref/WeakReference;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 0

    .line 1
    const/4 p3, 0x2

    .line 2
    if-eq p1, p3, :cond_1

    .line 3
    .line 4
    const/4 p2, 0x3

    .line 5
    if-eq p1, p2, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_1

    .line 9
    :cond_0
    invoke-virtual {p0}, Lqyz;->f()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_1
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lqyz;->e([B)V

    .line 21
    .line 22
    .line 23
    :goto_0
    const/4 p0, 0x1

    .line 24
    :goto_1
    return p0
.end method

.method public final e([B)V
    .locals 8

    .line 1
    iget-object p0, p0, Lqyz;->a:Ljava/lang/ref/WeakReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lqym;

    .line 8
    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sget-object v1, Lqzg;->a:Lqzg;

    .line 16
    .line 17
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lqzg;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 22
    .line 23
    monitor-enter p0

    .line 24
    :try_start_1
    iget p1, v0, Lqzg;->c:I

    .line 25
    .line 26
    invoke-static {p1}, Lrfl;->h(I)I

    .line 27
    .line 28
    .line 29
    move-result p1

    .line 30
    const/4 v1, 0x7

    .line 31
    if-ne p1, v1, :cond_0

    .line 32
    .line 33
    iget-object p1, p0, Lqym;->c:Ljava/util/Map;

    .line 34
    .line 35
    iget-object v1, v0, Lqzg;->e:Ljava/lang/String;

    .line 36
    .line 37
    invoke-interface {p1, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-object p1, p0, Lqym;->c:Ljava/util/Map;

    .line 42
    .line 43
    iget-object v1, v0, Lqzg;->e:Ljava/lang/String;

    .line 44
    .line 45
    invoke-static {v0}, Lqzm;->L(Lqzg;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    invoke-interface {p1, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    :goto_0
    iget-object p1, p0, Lqym;->d:Ljava/util/Set;

    .line 53
    .line 54
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 59
    iget-object v0, v0, Lqzg;->e:Ljava/lang/String;

    .line 60
    .line 61
    new-instance v1, Lxev;

    .line 62
    .line 63
    invoke-direct {v1, v0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0, p1, v1}, Lqym;->d(Ljava/util/Set;Ljava/util/Set;)V

    .line 67
    .line 68
    .line 69
    goto :goto_2

    .line 70
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 71
    throw p1

    .line 72
    :catchall_0
    move-exception v0

    .line 73
    move-object p1, v0

    .line 74
    goto :goto_1

    .line 75
    :catch_0
    move-exception v0

    .line 76
    move-object p0, v0

    .line 77
    move-object v7, p0

    .line 78
    sget-object p0, Lqym;->a:Lxhg;

    .line 79
    .line 80
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    const-string v3, "com/google/android/libraries/inputmethod/preferences/CrossProcessSharedPreferences$CrossProcessPreferencesClient"

    .line 85
    .line 86
    const-string v4, "onPreferenceChange"

    .line 87
    .line 88
    const-string v1, "Failed to decode %s to PreferenceElem"

    .line 89
    .line 90
    const/16 v5, 0x214

    .line 91
    .line 92
    const-string v6, "CrossProcessSharedPreferences.java"

    .line 93
    .line 94
    move-object v2, p1

    .line 95
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 96
    .line 97
    .line 98
    :cond_1
    :goto_2
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    iget-object p0, p0, Lqyz;->a:Ljava/lang/ref/WeakReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lqym;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lqym;->b()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method
