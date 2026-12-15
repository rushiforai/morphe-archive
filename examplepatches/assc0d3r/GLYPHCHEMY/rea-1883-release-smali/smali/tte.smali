.class public final Ltte;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/SharedPreferences$Editor;


# instance fields
.field public final a:Lucg;

.field private final b:Ltsx;

.field private final c:Ltst;

.field private final d:Landroid/content/SharedPreferences;

.field private final e:Landroid/content/SharedPreferences$Editor;

.field private final f:Ldtk;


# direct methods
.method public constructor <init>(Ltsx;Landroid/content/SharedPreferences;Ltst;Ldtk;Lucg;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltte;->b:Ltsx;

    .line 5
    .line 6
    iput-object p2, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 7
    .line 8
    if-eqz p6, :cond_0

    .line 9
    .line 10
    instance-of p1, p2, Lqyu;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    check-cast p2, Lqyu;

    .line 15
    .line 16
    invoke-interface {p2, p6}, Lqyu;->a(I)Landroid/content/SharedPreferences$Editor;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-interface {p2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    iput-object p1, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 28
    .line 29
    :goto_0
    iput-object p5, p0, Ltte;->a:Lucg;

    .line 30
    .line 31
    iput-object p3, p0, Ltte;->c:Ltst;

    .line 32
    .line 33
    iput-object p4, p0, Ltte;->f:Ldtk;

    .line 34
    .line 35
    return-void
.end method

.method private final a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ltte;->b:Ltsx;

    .line 2
    .line 3
    invoke-virtual {v0}, Ltsx;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Ltte;->c:Ltst;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Ltst;->b(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_1

    .line 16
    .line 17
    new-instance p0, Lttb;

    .line 18
    .line 19
    invoke-direct {p0, p3, p2, p1}, Lttb;-><init>(Ljava/util/function/Supplier;Lttt;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-boolean p1, v0, Ltsx;->i:Z

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    iget-boolean p1, v0, Ltsx;->h:Z

    .line 27
    .line 28
    if-nez p1, :cond_0

    .line 29
    .line 30
    sget-object p1, Ltsx;->a:Lxhg;

    .line 31
    .line 32
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Lxhd;

    .line 37
    .line 38
    const/16 p2, 0xda

    .line 39
    .line 40
    const-string p3, "CrossProfileSharedPreferences.java"

    .line 41
    .line 42
    const-string v1, "com/google/android/libraries/inputmethod/workprofile/CrossProfileSharedPreferences"

    .line 43
    .line 44
    const-string v2, "maybeRunSyncTaskAfterFullSyncComplete"

    .line 45
    .line 46
    invoke-interface {p1, v1, v2, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    check-cast p1, Lxhd;

    .line 51
    .line 52
    const-string p2, "Full sync is not complete when incremental sync is called, trigger full sync"

    .line 53
    .line 54
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v0}, Ltsx;->d()Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    new-instance p2, Lrxx;

    .line 62
    .line 63
    const/16 p3, 0xa

    .line 64
    .line 65
    invoke-direct {p2, v0, p0, p3}, Lrxx;-><init>(Ltsx;Ljava/lang/Runnable;I)V

    .line 66
    .line 67
    .line 68
    iget-object p0, v0, Ltsx;->e:Ljava/util/concurrent/Executor;

    .line 69
    .line 70
    new-instance p3, Lybp;

    .line 71
    .line 72
    invoke-direct {p3, p1, p2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 73
    .line 74
    .line 75
    invoke-interface {p1, p3, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_0
    iget-object p1, v0, Ltsx;->e:Ljava/util/concurrent/Executor;

    .line 80
    .line 81
    invoke-interface {p1, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 82
    .line 83
    .line 84
    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final apply()V
    .locals 0

    .line 1
    iget-object p0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 2
    .line 3
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final clear()Landroid/content/SharedPreferences$Editor;
    .locals 0

    .line 1
    iget-object p0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 2
    .line 3
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->clear()Landroid/content/SharedPreferences$Editor;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final commit()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 2
    .line 3
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;
    .locals 2

    .line 1
    :try_start_0
    iget-object v0, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    .line 11
    .line 12
    .line 13
    move-result v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    if-eq p2, v0, :cond_1

    .line 15
    .line 16
    :catch_0
    :cond_0
    iget-object v0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 17
    .line 18
    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    .line 19
    .line 20
    .line 21
    sget-object v0, Lttt;->k:Lttt;

    .line 22
    .line 23
    new-instance v1, Ltta;

    .line 24
    .line 25
    invoke-direct {v1, p0, p1, p2}, Ltta;-><init>(Ltte;Ljava/lang/String;Z)V

    .line 26
    .line 27
    .line 28
    invoke-direct {p0, p1, v0, v1}, Ltte;->a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    return-object p0
.end method

.method public final putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;
    .locals 2

    .line 1
    :try_start_0
    iget-object v0, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const v1, 0x7f7fffff    # Float.MAX_VALUE

    .line 10
    .line 11
    .line 12
    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    .line 13
    .line 14
    .line 15
    move-result v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    cmpl-float v0, p2, v0

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    :catch_0
    :cond_0
    iget-object v0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 21
    .line 22
    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    .line 23
    .line 24
    .line 25
    sget-object v0, Lttt;->j:Lttt;

    .line 26
    .line 27
    new-instance v1, Ltsz;

    .line 28
    .line 29
    invoke-direct {v1, p0, p1, p2}, Ltsz;-><init>(Ltte;Ljava/lang/String;F)V

    .line 30
    .line 31
    .line 32
    invoke-direct {p0, p1, v0, v1}, Ltte;->a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-object p0
.end method

.method public final putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;
    .locals 2

    .line 1
    :try_start_0
    iget-object v0, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const v1, 0x7fffffff

    .line 10
    .line 11
    .line 12
    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    .line 13
    .line 14
    .line 15
    move-result v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    if-eq p2, v0, :cond_1

    .line 17
    .line 18
    :catch_0
    :cond_0
    iget-object v0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 19
    .line 20
    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    .line 21
    .line 22
    .line 23
    sget-object v0, Lttt;->h:Lttt;

    .line 24
    .line 25
    new-instance v1, Lttd;

    .line 26
    .line 27
    invoke-direct {v1, p0, p1, p2}, Lttd;-><init>(Ltte;Ljava/lang/String;I)V

    .line 28
    .line 29
    .line 30
    invoke-direct {p0, p1, v0, v1}, Ltte;->a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V

    .line 31
    .line 32
    .line 33
    :cond_1
    return-object p0
.end method

.method public final putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;
    .locals 3

    .line 1
    :try_start_0
    iget-object v0, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    const-wide v1, 0x7fffffffffffffffL

    .line 10
    .line 11
    .line 12
    .line 13
    .line 14
    invoke-interface {v0, p1, v1, v2}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    .line 15
    .line 16
    .line 17
    move-result-wide v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    cmp-long v0, p2, v0

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    :catch_0
    :cond_0
    iget-object v0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 23
    .line 24
    invoke-interface {v0, p1, p2, p3}, Landroid/content/SharedPreferences$Editor;->putLong(Ljava/lang/String;J)Landroid/content/SharedPreferences$Editor;

    .line 25
    .line 26
    .line 27
    sget-object v0, Lttt;->i:Lttt;

    .line 28
    .line 29
    new-instance v1, Ltsy;

    .line 30
    .line 31
    invoke-direct {v1, p0, p1, p2, p3}, Ltsy;-><init>(Ltte;Ljava/lang/String;J)V

    .line 32
    .line 33
    .line 34
    invoke-direct {p0, p1, v0, v1}, Ltte;->a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-object p0
.end method

.method public final putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;
    .locals 3

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ltte;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    :try_start_0
    iget-object v0, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    :catch_0
    iget-object v0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 21
    .line 22
    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 23
    .line 24
    .line 25
    sget-object v0, Lttt;->f:Lttt;

    .line 26
    .line 27
    new-instance v1, Lnit;

    .line 28
    .line 29
    const/4 v2, 0x4

    .line 30
    invoke-direct {v1, p0, p1, p2, v2}, Lnit;-><init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-direct {p0, p1, v0, v1}, Ltte;->a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    :goto_0
    return-object p0
.end method

.method public final putStringSet(Ljava/lang/String;Ljava/util/Set;)Landroid/content/SharedPreferences$Editor;
    .locals 3

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ltte;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    :try_start_0
    iget-object v0, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-interface {v0, p1, v1}, Landroid/content/SharedPreferences;->getStringSet(Ljava/lang/String;Ljava/util/Set;)Ljava/util/Set;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-interface {p2, v0}, Ljava/util/Set;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    :catch_0
    iget-object v0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 21
    .line 22
    invoke-interface {v0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putStringSet(Ljava/lang/String;Ljava/util/Set;)Landroid/content/SharedPreferences$Editor;

    .line 23
    .line 24
    .line 25
    sget-object v0, Lttt;->g:Lttt;

    .line 26
    .line 27
    new-instance v1, Lttc;

    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    invoke-direct {v1, p0, p1, p2, v2}, Lttc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-direct {p0, p1, v0, v1}, Ltte;->a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V

    .line 34
    .line 35
    .line 36
    :cond_1
    :goto_0
    return-object p0
.end method

.method public final remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;
    .locals 3

    .line 1
    iget-object v0, p0, Ltte;->d:Landroid/content/SharedPreferences;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Landroid/content/SharedPreferences;->contains(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Ltte;->e:Landroid/content/SharedPreferences$Editor;

    .line 10
    .line 11
    invoke-interface {v0, p1}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 12
    .line 13
    .line 14
    sget-object v0, Lttt;->l:Lttt;

    .line 15
    .line 16
    new-instance v1, Lssj;

    .line 17
    .line 18
    const/4 v2, 0x2

    .line 19
    invoke-direct {v1, p0, p1, v2}, Lssj;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    .line 20
    .line 21
    .line 22
    invoke-direct {p0, p1, v0, v1}, Ltte;->a(Ljava/lang/String;Lttt;Ljava/util/function/Supplier;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-object p0
.end method
