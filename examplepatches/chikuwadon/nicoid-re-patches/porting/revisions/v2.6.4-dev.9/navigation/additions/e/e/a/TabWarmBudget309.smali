.class final Le/e/a/TabWarmBudget309;
.super Ljava/lang/Object;


# static fields
.field static final MIB:J = 0x100000L


# direct methods
.method constructor <init>()V
    .registers 1

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static limit(Landroid/app/Activity;)I
    .registers 8

    const/4 v0, 0x2

    :try_start_1
    const-string v1, "activity"

    invoke-virtual {p0, v1}, Landroid/app/Activity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Landroid/app/ActivityManager;

    if-nez p0, :cond_c

    return v0

    :cond_c
    new-instance v1, Landroid/app/ActivityManager$MemoryInfo;

    invoke-direct {v1}, Landroid/app/ActivityManager$MemoryInfo;-><init>()V

    invoke-virtual {p0, v1}, Landroid/app/ActivityManager;->getMemoryInfo(Landroid/app/ActivityManager$MemoryInfo;)V

    invoke-static {}, Ljava/lang/Runtime;->getRuntime()Ljava/lang/Runtime;

    move-result-object v2

    invoke-virtual {p0}, Landroid/app/ActivityManager;->isLowRamDevice()Z

    move-result p0

    iget-boolean v1, v1, Landroid/app/ActivityManager$MemoryInfo;->lowMemory:Z

    invoke-virtual {v2}, Ljava/lang/Runtime;->maxMemory()J

    move-result-wide v3

    invoke-virtual {v2}, Ljava/lang/Runtime;->totalMemory()J

    move-result-wide v5

    sub-long/2addr v3, v5

    invoke-virtual {v2}, Ljava/lang/Runtime;->freeMemory()J

    move-result-wide v5

    add-long/2addr v3, v5

    invoke-static {p0, v1, v3, v4}, Le/e/a/TabWarmBudget309;->limit(ZZJ)I

    move-result p0
    :try_end_30
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_30} :catch_31

    return p0

    :catch_31
    return v0
.end method

.method static limit(ZZJ)I
    .registers 5

    if-nez p0, :cond_1f

    if-nez p1, :cond_1f

    const-wide/32 p0, 0x1800000

    cmp-long v0, p2, p0

    if-ltz v0, :cond_1f

    const-wide/32 p0, 0x3000000

    cmp-long v0, p2, p0

    if-gez v0, :cond_14

    const/4 p0, 0x3

    return p0

    :cond_14
    const-wide/32 p0, 0x5000000

    cmp-long v0, p2, p0

    if-gez v0, :cond_1d

    const/4 p0, 0x4

    return p0

    :cond_1d
    const/4 p0, 0x6

    return p0

    :cond_1f
    const/4 p0, 0x2

    return p0
.end method

.method static player(Le/e/a/SavedTabs227$Tab;)Z
    .registers 3

    const/4 v0, 0x0

    if-eqz p0, :cond_15

    iget-object v1, p0, Le/e/a/SavedTabs227$Tab;->videoHistory248:Le/e/a/VideoTabHistory248;

    if-eqz v1, :cond_15

    iget-object p0, p0, Le/e/a/SavedTabs227$Tab;->videoHistory248:Le/e/a/VideoTabHistory248;

    invoke-virtual {p0}, Le/e/a/VideoTabHistory248;->current()Le/e/a/VideoTabHistory248$Entry;

    move-result-object p0

    if-eqz p0, :cond_15

    iget p0, p0, Le/e/a/VideoTabHistory248$Entry;->page:I

    if-nez p0, :cond_15

    const/4 p0, 0x1

    return p0

    :cond_15
    return v0
.end method

.method static victim(Ljava/util/LinkedHashMap;Le/e/a/SavedTabs227$Tab;ILandroid/app/Activity;)Ljava/lang/String;
    .registers 6
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/LinkedHashMap<",
            "Ljava/lang/String;",
            "Le/e/a/VideoTabInlineController248$Parked;",
            ">;",
            "Le/e/a/SavedTabs227$Tab;",
            "I",
            "Landroid/app/Activity;",
            ")",
            "Ljava/lang/String;"
        }
    .end annotation

    sget-object v0, Le/e/a/TabKeepD7;->h:Le/e/a/TabKeepD7$Held;

    invoke-static {v0}, Le/e/a/TabKeepD7;->live(Le/e/a/TabKeepD7$Held;)Z

    move-result v1

    if-eqz v1, :cond_19

    iget-object v1, v0, Le/e/a/TabKeepD7$Held;->tab:Ljava/lang/ref/WeakReference;

    if-eqz v1, :cond_19

    iget-object v0, v0, Le/e/a/TabKeepD7$Held;->tab:Ljava/lang/ref/WeakReference;

    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Le/e/a/SavedTabs227$Tab;

    if-eqz v0, :cond_19

    iget-object v0, v0, Le/e/a/SavedTabs227$Tab;->id:Ljava/lang/String;

    goto :goto_1a

    :cond_19
    const/4 v0, 0x0

    :goto_1a
    invoke-static {p3}, Le/e/a/TabWarmBudget309;->limit(Landroid/app/Activity;)I

    move-result p3

    invoke-static {p0, p1, p2, p3, v0}, Le/e/a/TabWarmBudget309;->victimAt(Ljava/util/LinkedHashMap;Le/e/a/SavedTabs227$Tab;IILjava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method static victimAt(Ljava/util/LinkedHashMap;Le/e/a/SavedTabs227$Tab;IILjava/lang/String;)Ljava/lang/String;
    .registers 9
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/LinkedHashMap<",
            "Ljava/lang/String;",
            "Le/e/a/VideoTabInlineController248$Parked;",
            ">;",
            "Le/e/a/SavedTabs227$Tab;",
            "II",
            "Ljava/lang/String;",
            ")",
            "Ljava/lang/String;"
        }
    .end annotation

    invoke-static {p1}, Le/e/a/TabWarmBudget309;->player(Le/e/a/SavedTabs227$Tab;)Z

    move-result v0

    invoke-virtual {p0}, Ljava/util/LinkedHashMap;->values()Ljava/util/Collection;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :cond_c
    :goto_c
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-nez v2, :cond_6e

    const/4 v1, 0x0

    if-nez p2, :cond_1a

    const/4 p2, 0x2

    if-lt v0, p2, :cond_1a

    const/4 p2, 0x1

    goto :goto_1b

    :cond_1a
    const/4 p2, 0x0

    :goto_1b
    invoke-virtual {p0}, Ljava/util/LinkedHashMap;->size()I

    move-result v0

    if-nez p1, :cond_23

    const/4 p1, 0x0

    goto :goto_24

    :cond_23
    const/4 p1, 0x1

    :goto_24
    add-int/2addr v0, p1

    if-lt v0, p3, :cond_28

    const/4 v1, 0x1

    :cond_28
    const/4 p1, 0x0

    if-nez p2, :cond_2e

    if-nez v1, :cond_2e

    return-object p1

    :cond_2e
    invoke-virtual {p0}, Ljava/util/LinkedHashMap;->entrySet()Ljava/util/Set;

    move-result-object p0

    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_36
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result p3

    if-nez p3, :cond_3d

    return-object p1

    :cond_3d
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object p3

    check-cast p3, Ljava/util/Map$Entry;

    invoke-interface {p3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Ljava/lang/String;

    invoke-virtual {v0, p4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_36

    if-eqz p2, :cond_67

    invoke-interface {p3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Le/e/a/VideoTabInlineController248$Parked;

    iget-object v0, v0, Le/e/a/VideoTabInlineController248$Parked;->entry:Le/e/a/VideoTabHistory248$Entry;

    if-eqz v0, :cond_36

    invoke-interface {p3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Le/e/a/VideoTabInlineController248$Parked;

    iget-object v0, v0, Le/e/a/VideoTabInlineController248$Parked;->entry:Le/e/a/VideoTabHistory248$Entry;

    iget v0, v0, Le/e/a/VideoTabHistory248$Entry;->page:I

    if-nez v0, :cond_36

    :cond_67
    invoke-interface {p3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object p0

    check-cast p0, Ljava/lang/String;

    return-object p0

    :cond_6e
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Le/e/a/VideoTabInlineController248$Parked;

    iget-object v3, v2, Le/e/a/VideoTabInlineController248$Parked;->entry:Le/e/a/VideoTabHistory248$Entry;

    if-eqz v3, :cond_c

    iget-object v2, v2, Le/e/a/VideoTabInlineController248$Parked;->entry:Le/e/a/VideoTabHistory248$Entry;

    iget v2, v2, Le/e/a/VideoTabHistory248$Entry;->page:I

    if-nez v2, :cond_c

    add-int/lit8 v0, v0, 0x1

    goto :goto_c
.end method
