.class public final Lhaodh/AiSingleFlight;
.super Ljava/lang/Object;
.source "AiSingleFlight.java"


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lhaodh/AiSingleFlight$Entry;,
        Lhaodh/AiSingleFlight$Lease;
    }
.end annotation


# static fields
.field private static final ENGINES:[Ljava/lang/String;

.field private static final KEYS:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lhaodh/AiSingleFlight$Entry;",
            ">;"
        }
    .end annotation
.end field

.field private static final MAX_KEYS:I = 0x400

.field private static final TOKENS:Ljava/util/Map;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Map<",
            "Ljava/lang/String;",
            "Lhaodh/AiSingleFlight$Lease;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 12
    const-string v0, "197de470c37763badfff4eac96dd2e1b"

    const-string v1, "6910cba463b7d84ec5281da0045facb2"

    filled-new-array {v0, v1}, [Ljava/lang/String;

    move-result-object v0

    sput-object v0, Lhaodh/AiSingleFlight;->ENGINES:[Ljava/lang/String;

    .line 13
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    sput-object v0, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    .line 14
    new-instance v0, Ljava/util/HashMap;

    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    sput-object v0, Lhaodh/AiSingleFlight;->TOKENS:Ljava/util/Map;

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method static acquire(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 54
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "\u0000"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    const-string v0, "\u0000"

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    .line 56
    sget-object p2, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    monitor-enter p2

    .line 57
    :try_start_0
    sget-object v0, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Lhaodh/AiSingleFlight$Entry;

    .line 58
    if-nez v0, :cond_1

    sget-object v0, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    invoke-interface {v0}, Ljava/util/Map;->size()I

    move-result v0

    const/16 v1, 0x400

    if-ge v0, v1, :cond_0

    new-instance v0, Lhaodh/AiSingleFlight$Entry;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Lhaodh/AiSingleFlight$Entry;-><init>(Lhaodh/AiSingleFlight$1;)V

    sget-object v1, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    invoke-interface {v1, p1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    goto :goto_0

    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "Too many active AI requests"

    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 59
    :cond_1
    :goto_0
    iget v1, v0, Lhaodh/AiSingleFlight$Entry;->refs:I

    const/4 v2, 0x1

    add-int/2addr v1, v2

    iput v1, v0, Lhaodh/AiSingleFlight$Entry;->refs:I

    .line 60
    monitor-exit p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 61
    nop

    .line 63
    const/4 p2, 0x0

    :try_start_1
    iget-object v1, v0, Lhaodh/AiSingleFlight$Entry;->gate:Ljava/util/concurrent/Semaphore;

    invoke-virtual {v1}, Ljava/util/concurrent/Semaphore;->acquire()V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 64
    :try_start_2
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    move-result-object p2

    invoke-virtual {p2}, Ljava/util/UUID;->toString()Ljava/lang/String;

    move-result-object p2

    .line 65
    sget-object v1, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    monitor-enter v1
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    :try_start_3
    sget-object v3, Lhaodh/AiSingleFlight;->TOKENS:Ljava/util/Map;

    new-instance v4, Lhaodh/AiSingleFlight$Lease;

    invoke-direct {v4, p0, p1, v0}, Lhaodh/AiSingleFlight$Lease;-><init>(Ljava/lang/String;Ljava/lang/String;Lhaodh/AiSingleFlight$Entry;)V

    invoke-interface {v3, p2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    monitor-exit v1

    .line 66
    nop

    .line 70
    nop

    .line 66
    return-object p2

    .line 65
    :goto_1
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    :try_start_4
    throw p0
    :try_end_4
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    :catchall_0
    move-exception p0

    goto :goto_1

    .line 70
    :catchall_1
    move-exception p0

    move p2, v2

    goto :goto_3

    .line 67
    :catch_0
    move-exception p0

    move p2, v2

    goto :goto_2

    :catch_1
    move-exception p0

    .line 68
    :goto_2
    :try_start_5
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/Thread;->interrupt()V

    new-instance v1, Ljava/lang/IllegalStateException;

    const-string v3, "AI request interrupted"

    invoke-direct {v1, v3, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 70
    :catchall_2
    move-exception p0

    :goto_3
    if-nez p2, :cond_3

    sget-object p2, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    monitor-enter p2

    :try_start_6
    iget v1, v0, Lhaodh/AiSingleFlight$Entry;->refs:I

    sub-int/2addr v1, v2

    iput v1, v0, Lhaodh/AiSingleFlight$Entry;->refs:I

    if-nez v1, :cond_2

    sget-object v0, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    :cond_2
    monitor-exit p2

    goto :goto_5

    :goto_4
    monitor-exit p2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    throw p0

    :catchall_3
    move-exception p0

    goto :goto_4

    .line 71
    :cond_3
    :goto_5
    throw p0

    .line 60
    :goto_6
    :try_start_7
    monitor-exit p2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    throw p0

    :catchall_4
    move-exception p0

    goto :goto_6
.end method

.method static activeKeys()I
    .locals 2

    .line 83
    sget-object v0, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    monitor-enter v0

    :try_start_0
    sget-object v1, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    invoke-interface {v1}, Ljava/util/Map;->size()I

    move-result v1

    monitor-exit v0

    return v1

    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    throw v1

    :catchall_0
    move-exception v1

    goto :goto_0
.end method

.method private static argument([Ljava/lang/Object;II)Ljava/lang/String;
    .locals 2

    .line 36
    const-string v0, "Invalid AI lock argument"

    if-eqz p0, :cond_1

    array-length v1, p0

    if-le v1, p1, :cond_1

    aget-object v1, p0, p1

    instance-of v1, v1, Ljava/lang/String;

    if-eqz v1, :cond_1

    .line 37
    aget-object p0, p0, p1

    check-cast p0, Ljava/lang/String;

    .line 38
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result p1

    if-eqz p1, :cond_0

    invoke-virtual {p0}, Ljava/lang/String;->length()I

    move-result p1

    if-gt p1, p2, :cond_0

    const/4 p1, 0x0

    invoke-virtual {p0, p1}, Ljava/lang/String;->indexOf(I)I

    move-result p1

    if-gez p1, :cond_0

    .line 39
    return-object p0

    .line 38
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 36
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public static dispatch(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 42
    invoke-static {p0}, Lhaodh/AiSingleFlight;->engine(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object p0

    .line 43
    const-string v0, "HaoDH_AI_capabilities"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    return-object p0

    .line 44
    :cond_0
    const-string v0, "HaoDH_AI_lock"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_3

    .line 45
    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object p1

    if-eqz p1, :cond_1

    invoke-static {}, Landroid/os/Looper;->myLooper()Landroid/os/Looper;

    move-result-object p1

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v0

    if-ne p1, v0, :cond_1

    new-instance p0, Ljava/lang/IllegalStateException;

    const-string p1, "AI acquisition cannot block the UI"

    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 46
    :cond_1
    const/16 p1, 0x200

    invoke-static {p2, v1, p1}, Lhaodh/AiSingleFlight;->argument([Ljava/lang/Object;II)Ljava/lang/String;

    move-result-object p1

    const/4 v0, 0x1

    const/16 v1, 0x40

    invoke-static {p2, v0, v1}, Lhaodh/AiSingleFlight;->argument([Ljava/lang/Object;II)Ljava/lang/String;

    move-result-object p2

    .line 47
    const-string v0, "[0-9a-f]{1,8}-[0-9a-f]{1,8}"

    invoke-virtual {p2, v0}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_2

    .line 48
    invoke-static {p0, p1, p2}, Lhaodh/AiSingleFlight;->acquire(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0

    .line 47
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string p1, "Invalid AI cache key"

    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 50
    :cond_3
    const-string v0, "HaoDH_AI_unlock"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_4

    const/16 p1, 0x24

    invoke-static {p2, v1, p1}, Lhaodh/AiSingleFlight;->argument([Ljava/lang/Object;II)Ljava/lang/String;

    move-result-object p1

    invoke-static {p0, p1}, Lhaodh/AiSingleFlight;->release(Ljava/lang/String;Ljava/lang/String;)Z

    move-result p0

    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object p0

    return-object p0

    .line 51
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string p1, "Unknown AI command"

    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method private static engine(Ljava/lang/Object;)Ljava/lang/String;
    .locals 5

    .line 30
    :try_start_0
    const-string v0, "c"

    invoke-static {p0, v0}, Lhaodh/AiSingleFlight;->field(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    const-string v0, "a"

    invoke-static {p0, v0}, Lhaodh/AiSingleFlight;->field(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    move-result-object p0

    .line 31
    sget-object v0, Lhaodh/AiSingleFlight;->ENGINES:[Ljava/lang/String;

    array-length v1, v0

    const/4 v2, 0x0

    :goto_0
    if-ge v2, v1, :cond_1

    aget-object v3, v0, v2

    invoke-virtual {v3, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v4
    :try_end_0
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_0 .. :try_end_0} :catch_0

    if-eqz v4, :cond_0

    return-object v3

    :cond_0
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 32
    :cond_1
    nop

    .line 33
    new-instance p0, Ljava/lang/SecurityException;

    const-string v0, "AI extension not permitted"

    invoke-direct {p0, v0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    throw p0

    .line 32
    :catch_0
    move-exception p0

    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "AI bridge context unavailable"

    invoke-direct {v0, v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw v0
.end method

.method private static field(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;
    .locals 1
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/ReflectiveOperationException;
        }
    .end annotation

    .line 26
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    move-result-object v0

    invoke-virtual {v0, p1}, Ljava/lang/Class;->getDeclaredField(Ljava/lang/String;)Ljava/lang/reflect/Field;

    move-result-object p1

    const/4 v0, 0x1

    invoke-virtual {p1, v0}, Ljava/lang/reflect/Field;->setAccessible(Z)V

    invoke-virtual {p1, p0}, Ljava/lang/reflect/Field;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    return-object p0
.end method

.method public static handles(Ljava/lang/String;)Z
    .locals 1

    .line 23
    const-string v0, "HaoDH_AI_capabilities"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "HaoDH_AI_lock"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_0

    const-string v0, "HaoDH_AI_unlock"

    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-nez p0, :cond_0

    const/4 p0, 0x0

    goto :goto_0

    :cond_0
    const/4 p0, 0x1

    :goto_0
    return p0
.end method

.method static release(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 3

    .line 74
    sget-object v0, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    monitor-enter v0

    .line 75
    :try_start_0
    sget-object v1, Lhaodh/AiSingleFlight;->TOKENS:Ljava/util/Map;

    invoke-interface {v1, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Lhaodh/AiSingleFlight$Lease;

    .line 76
    if-eqz v1, :cond_1

    iget-object v2, v1, Lhaodh/AiSingleFlight$Lease;->engine:Ljava/lang/String;

    invoke-virtual {v2, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_1

    .line 77
    sget-object p0, Lhaodh/AiSingleFlight;->TOKENS:Ljava/util/Map;

    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    iget-object p0, v1, Lhaodh/AiSingleFlight$Lease;->entry:Lhaodh/AiSingleFlight$Entry;

    iget-object p0, p0, Lhaodh/AiSingleFlight$Entry;->gate:Ljava/util/concurrent/Semaphore;

    invoke-virtual {p0}, Ljava/util/concurrent/Semaphore;->release()V

    .line 79
    iget-object p0, v1, Lhaodh/AiSingleFlight$Lease;->entry:Lhaodh/AiSingleFlight$Entry;

    iget p1, p0, Lhaodh/AiSingleFlight$Entry;->refs:I

    const/4 v2, 0x1

    sub-int/2addr p1, v2

    iput p1, p0, Lhaodh/AiSingleFlight$Entry;->refs:I

    if-nez p1, :cond_0

    sget-object p0, Lhaodh/AiSingleFlight;->KEYS:Ljava/util/Map;

    iget-object p1, v1, Lhaodh/AiSingleFlight$Lease;->key:Ljava/lang/String;

    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    :cond_0
    monitor-exit v0

    return v2

    .line 76
    :cond_1
    monitor-exit v0

    const/4 p0, 0x0

    return p0

    .line 81
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    throw p0

    :catchall_0
    move-exception p0

    goto :goto_0
.end method
