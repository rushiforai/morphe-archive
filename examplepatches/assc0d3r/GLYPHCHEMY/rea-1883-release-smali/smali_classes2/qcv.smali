.class public final Lqcv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqcw;


# instance fields
.field public final a:Landroid/app/MemoryBudgetManager;

.field public b:Landroid/app/MemoryBudgetManager$OnOverBudgetListener;


# direct methods
.method public constructor <init>(Landroid/app/MemoryBudgetManager;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqcv;->a:Landroid/app/MemoryBudgetManager;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()J
    .locals 4

    .line 1
    :try_start_0
    iget-object p0, p0, Lqcv;->a:Landroid/app/MemoryBudgetManager;

    .line 2
    .line 3
    invoke-static {p0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/MemoryBudgetManager;)J

    .line 4
    .line 5
    .line 6
    move-result-wide v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 7
    goto :goto_0

    .line 8
    :catch_0
    move-exception p0

    .line 9
    sget-object v0, Lqct;->b:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const/16 v0, 0x76

    .line 22
    .line 23
    const-string v1, "MemoryBudgetManagerWrapper.kt"

    .line 24
    .line 25
    const-string v2, "com/google/android/libraries/inputmethod/memory/budget/MemoryBudgetManagerWrapper$MemoryBudgetManagerWrapperImpl"

    .line 26
    .line 27
    const-string v3, "getProcessCurrentUsageBytes"

    .line 28
    .line 29
    invoke-interface {p0, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const-string v0, "Failed to get process memory usage"

    .line 36
    .line 37
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const-wide/16 v0, -0x1

    .line 41
    .line 42
    :goto_0
    return-wide v0
.end method

.method public final b()V
    .locals 4

    .line 1
    :try_start_0
    iget-object p0, p0, Lqcv;->a:Landroid/app/MemoryBudgetManager;

    .line 2
    .line 3
    invoke-static {p0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/MemoryBudgetManager;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :catch_0
    move-exception p0

    .line 8
    sget-object v0, Lqct;->b:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lxhd;

    .line 15
    .line 16
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const/16 v0, 0x6c

    .line 21
    .line 22
    const-string v1, "MemoryBudgetManagerWrapper.kt"

    .line 23
    .line 24
    const-string v2, "com/google/android/libraries/inputmethod/memory/budget/MemoryBudgetManagerWrapper$MemoryBudgetManagerWrapperImpl"

    .line 25
    .line 26
    const-string v3, "clearProcessBudget"

    .line 27
    .line 28
    invoke-interface {p0, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v0, "Failed to clear process memory budget"

    .line 35
    .line 36
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    :goto_0
    return-void
.end method

.method public final c()V
    .locals 4

    .line 1
    iget-object v0, p0, Lqcv;->b:Landroid/app/MemoryBudgetManager$OnOverBudgetListener;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lqcv;->b:Landroid/app/MemoryBudgetManager$OnOverBudgetListener;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Lqcv;->a:Landroid/app/MemoryBudgetManager;

    .line 9
    .line 10
    invoke-static {p0, v0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/MemoryBudgetManager;Landroid/app/MemoryBudgetManager$OnOverBudgetListener;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception p0

    .line 15
    sget-object v0, Lqct;->b:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const/16 v0, 0x8b

    .line 28
    .line 29
    const-string v1, "MemoryBudgetManagerWrapper.kt"

    .line 30
    .line 31
    const-string v2, "com/google/android/libraries/inputmethod/memory/budget/MemoryBudgetManagerWrapper$MemoryBudgetManagerWrapperImpl"

    .line 32
    .line 33
    const-string v3, "unregisterOverBudgetListener"

    .line 34
    .line 35
    invoke-interface {p0, v2, v3, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Lxhd;

    .line 40
    .line 41
    const-string v0, "Failed to unregister over-budget listener"

    .line 42
    .line 43
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    :cond_0
    :goto_0
    return-void
.end method
