.class public Lcom/google/android/libraries/assistant/soda/Soda;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final w:Lkpp;


# instance fields
.field public final b:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final c:Ljava/util/concurrent/locks/Lock;

.field public d:J

.field public e:Lmox;

.field public f:Lyco;

.field public g:Z

.field public h:J

.field public i:I

.field public volatile j:I

.field public volatile k:I

.field private final l:I

.field private final m:Ljava/lang/Object;

.field private final n:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

.field private final o:Ljava/util/concurrent/locks/Lock;

.field private p:J

.field private q:Lycd;

.field private r:Z

.field private s:Lycf;

.field private final t:Ljava/lang/String;

.field private final u:Ljava/lang/String;

.field private v:Lksz;

.field private final x:Labql;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/assistant/soda/Soda"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lkpp;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, v1}, Lkpp;-><init>([B)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->w:Lkpp;

    .line 16
    .line 17
    return-void
.end method

.method private constructor <init>()V
    .locals 4

    .line 142
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->w:Lkpp;

    .line 143
    invoke-virtual {v0}, Lkpp;->f()I

    move-result v0

    iput v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->l:I

    new-instance v2, Ljava/lang/Object;

    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->m:Ljava/lang/Object;

    new-instance v2, Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 144
    invoke-direct {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;-><init>()V

    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->n:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 145
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    move-result-object v3

    iput-object v3, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 146
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    move-result-object v2

    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    iput-boolean v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->g:Z

    const-wide/16 v2, 0x0

    iput-wide v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    iput v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->i:I

    new-instance v2, Labql;

    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->x:Labql;

    iput v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->j:I

    iput v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->k:I

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "addAudioBytes_id"

    .line 147
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    iput-object v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->t:Ljava/lang/String;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "addTimestampedAudioBytes_id"

    .line 148
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    iput-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->u:Ljava/lang/String;

    .line 149
    invoke-direct {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->l()V

    return-void
.end method

.method public constructor <init>(Lksz;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->w:Lkpp;

    .line 13
    .line 14
    invoke-virtual {v0}, Lkpp;->f()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    iput v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->l:I

    .line 19
    .line 20
    new-instance v2, Ljava/lang/Object;

    .line 21
    .line 22
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->m:Ljava/lang/Object;

    .line 26
    .line 27
    new-instance v2, Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 28
    .line 29
    invoke-direct {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->n:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 33
    .line 34
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    iput-object v3, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 39
    .line 40
    invoke-virtual {v2}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 45
    .line 46
    iput-boolean v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->g:Z

    .line 47
    .line 48
    const-wide/16 v2, 0x0

    .line 49
    .line 50
    iput-wide v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    .line 51
    .line 52
    iput v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->i:I

    .line 53
    .line 54
    new-instance v2, Labql;

    .line 55
    .line 56
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    iput-object v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->x:Labql;

    .line 60
    .line 61
    iput v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->j:I

    .line 62
    .line 63
    iput v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->k:I

    .line 64
    .line 65
    new-instance v1, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    const-string v2, "addAudioBytes_id"

    .line 68
    .line 69
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    iput-object v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->t:Ljava/lang/String;

    .line 80
    .line 81
    new-instance v1, Ljava/lang/StringBuilder;

    .line 82
    .line 83
    const-string v2, "addTimestampedAudioBytes_id"

    .line 84
    .line 85
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    iput-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->u:Ljava/lang/String;

    .line 96
    .line 97
    invoke-static {}, Lmoz;->a()Z

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    if-nez v0, :cond_0

    .line 102
    .line 103
    invoke-static {}, Lmoz;->b()Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    if-nez v0, :cond_0

    .line 108
    .line 109
    sget-object v0, Lmoz;->a:Lxhg;

    .line 110
    .line 111
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    check-cast v0, Lxhd;

    .line 116
    .line 117
    const/16 v1, 0x66

    .line 118
    .line 119
    const-string v2, "SodaJniLoader.java"

    .line 120
    .line 121
    const-string v3, "com/google/android/libraries/assistant/soda/SodaJniLoader"

    .line 122
    .line 123
    const-string v4, "loadNativeLibrary"

    .line 124
    .line 125
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    check-cast v0, Lxhd;

    .line 130
    .line 131
    const-string v1, "Unable to load any SODA native library"

    .line 132
    .line 133
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    :cond_0
    invoke-direct {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->l()V

    .line 137
    .line 138
    .line 139
    iput-object p1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->v:Lksz;

    .line 140
    .line 141
    return-void
.end method

.method public static c(Ljava/lang/String;I)Lycf;
    .locals 3

    .line 1
    new-instance v0, Lycq;

    .line 2
    .line 3
    invoke-direct {v0}, Lycq;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p0}, Lycq;->c(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    const-string p0, "Thread priority (%s) must be >= %s"

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-static {v1, p0, p1, v1}, Lwcs;->bn(ZLjava/lang/String;II)V

    .line 13
    .line 14
    .line 15
    const-string p0, "Thread priority (%s) must be <= %s"

    .line 16
    .line 17
    const/16 v2, 0xa

    .line 18
    .line 19
    invoke-static {v1, p0, p1, v2}, Lwcs;->bn(ZLjava/lang/String;II)V

    .line 20
    .line 21
    .line 22
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    iput-object p0, v0, Lycq;->c:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-static {v0}, Lycq;->a(Lycq;)Ljava/util/concurrent/ThreadFactory;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-static {p0}, Ljava/util/concurrent/Executors;->newSingleThreadScheduledExecutor(Ljava/util/concurrent/ThreadFactory;)Ljava/util/concurrent/ScheduledExecutorService;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-static {p0}, Lxku;->aa(Ljava/util/concurrent/ScheduledExecutorService;)Lycf;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method

.method private final l()V
    .locals 6

    .line 1
    iget-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    const-string v1, "createNativeSoda"

    .line 8
    .line 9
    const-string v2, "com/google/android/libraries/assistant/soda/Soda"

    .line 10
    .line 11
    const-string v3, "Soda.java"

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    invoke-static {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeCreateSharedResources(Ljava/lang/Object;)J

    .line 16
    .line 17
    .line 18
    move-result-wide v4

    .line 19
    iput-wide v4, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 20
    .line 21
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const/16 v4, 0x615

    .line 30
    .line 31
    invoke-interface {v0, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const-string v1, "Creating new SodaSharedResources"

    .line 38
    .line 39
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    const/16 v4, 0x617

    .line 52
    .line 53
    invoke-interface {v0, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lxhd;

    .line 58
    .line 59
    const-string v1, "Reusing cached SodaSharedResources"

    .line 60
    .line 61
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :goto_0
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 65
    .line 66
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 67
    .line 68
    .line 69
    :try_start_0
    iget-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 70
    .line 71
    invoke-virtual {p0, v0, v1}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeConstruct(J)J

    .line 72
    .line 73
    .line 74
    move-result-wide v0

    .line 75
    iput-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 76
    .line 77
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 78
    .line 79
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :catchall_0
    move-exception v0

    .line 84
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 85
    .line 86
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 87
    .line 88
    .line 89
    throw v0
.end method

.method private final declared-synchronized m()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->lock()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    :try_start_1
    iget-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 8
    .line 9
    const-wide/16 v2, 0x0

    .line 10
    .line 11
    cmp-long v4, v0, v2

    .line 12
    .line 13
    if-eqz v4, :cond_1

    .line 14
    .line 15
    invoke-direct {p0, v0, v1}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeDelete(J)V

    .line 16
    .line 17
    .line 18
    iput-wide v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 19
    .line 20
    iget-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 21
    .line 22
    invoke-direct {p0, v0, v1}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeDeleteSharedResourcesIfDiarizationProcessorAbsent(J)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    iput-wide v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 29
    .line 30
    :cond_0
    iget-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 31
    .line 32
    cmp-long v0, v0, v2

    .line 33
    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->a()J

    .line 37
    .line 38
    .line 39
    move-result-wide v0

    .line 40
    cmp-long v0, v0, v2

    .line 41
    .line 42
    if-gtz v0, :cond_1

    .line 43
    .line 44
    sget-object v0, Laawq;->a:Laawq;

    .line 45
    .line 46
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {v0}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast v1, Laawq;

    .line 56
    .line 57
    const-wide/16 v2, 0xe10

    .line 58
    .line 59
    iput-wide v2, v1, Laawq;->b:J

    .line 60
    .line 61
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Laawq;

    .line 66
    .line 67
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/assistant/soda/Soda;->j(Laawq;)V

    .line 68
    .line 69
    .line 70
    :cond_1
    const/4 v0, 0x0

    .line 71
    iput-boolean v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->r:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 72
    .line 73
    :try_start_2
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 74
    .line 75
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->unlock()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 76
    .line 77
    .line 78
    monitor-exit p0

    .line 79
    return-void

    .line 80
    :catchall_0
    move-exception v0

    .line 81
    :try_start_3
    iget-object v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 82
    .line 83
    invoke-interface {v1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 84
    .line 85
    .line 86
    throw v0

    .line 87
    :goto_0
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 88
    throw v0

    .line 89
    :catchall_1
    move-exception v0

    .line 90
    goto :goto_0
.end method

.method private native nativeAddAudio(JLjava/nio/ByteBuffer;J)Z
.end method

.method private native nativeAddTimestampedAudio(JLjava/nio/ByteBuffer;JLjava/nio/ByteBuffer;J)Z
.end method

.method private native nativeAddTimestampedLoopbackAudio(JLjava/nio/ByteBuffer;JLjava/nio/ByteBuffer;J)V
.end method

.method private native nativeCancelAsr(J)V
.end method

.method private native nativeCollectDebugInfo(JZ)V
.end method

.method public static native nativeCreateSharedResources(Ljava/lang/Object;)J
.end method

.method private native nativeDelete(J)V
.end method

.method private native nativeDeleteDiarizationProcessor(J)Z
.end method

.method public static native nativeDeleteSharedResources(Ljava/lang/Object;J)Z
.end method

.method private native nativeDeleteSharedResourcesIfDiarizationProcessorAbsent(J)Z
.end method

.method private native nativeDoGrecoTurn(JZ)V
.end method

.method private native nativeEnrollForVoiceMatch(J[B)[B
.end method

.method private native nativeExecuteTasks(J[B)V
.end method

.method private native nativeGetSpeakerIdEnrollmentInfo(J)[B
.end method

.method private native nativeHasPendingGrecoTurn(J)Z
.end method

.method private native nativeInit(J[B)[B
.end method

.method private native nativeLogEvents(J[B)V
.end method

.method private native nativePushAudio(JIILjava/nio/ByteBuffer;JI)[B
.end method

.method private native nativeRequiresReinitialization(J[B)Z
.end method

.method private native nativeSetApaLogger(JLcom/google/android/libraries/assistant/soda/SodaApaAppFlow;)V
.end method

.method private native nativeSetDataProvider(JLcom/google/android/libraries/assistant/soda/data/SodaDataProviderJni;)V
.end method

.method private native nativeSetTransportFactory(JLcom/google/android/libraries/assistant/soda/s3client/SodaTransportFactory;)V
.end method

.method private native nativeStartAsr(JI)V
.end method

.method private native nativeStopCapture(J)V
.end method

.method private native nativeUpdateContext(J[B)V
.end method

.method private native nativeUpdateRecognitionContext(J[B)V
.end method

.method private native nativeUpdateRuntime(J[B)V
.end method


# virtual methods
.method public final declared-synchronized a()J
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->q:Lycd;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    sget-object v1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 7
    .line 8
    invoke-interface {v0, v1}, Lycd;->getDelay(Ljava/util/concurrent/TimeUnit;)J

    .line 9
    .line 10
    .line 11
    move-result-wide v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    monitor-exit p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    monitor-exit p0

    .line 15
    const-wide/16 v0, -0x1

    .line 16
    .line 17
    :goto_0
    return-wide v0

    .line 18
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 19
    throw v0

    .line 20
    :catchall_0
    move-exception v0

    .line 21
    goto :goto_1
.end method

.method public final declared-synchronized b()J
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->q:Lycd;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 7
    .line 8
    invoke-interface {v0, v1}, Lycd;->getDelay(Ljava/util/concurrent/TimeUnit;)J

    .line 9
    .line 10
    .line 11
    move-result-wide v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    const-wide/32 v2, 0x36ee80

    .line 13
    .line 14
    .line 15
    sub-long/2addr v2, v0

    .line 16
    monitor-exit p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    monitor-exit p0

    .line 19
    const-wide/16 v2, -0x1

    .line 20
    .line 21
    :goto_0
    return-wide v2

    .line 22
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 23
    throw v0

    .line 24
    :catchall_0
    move-exception v0

    .line 25
    goto :goto_1
.end method

.method public final declared-synchronized d(Labkj;)Lablj;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lwpr;->a:Lwpr;

    .line 3
    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    new-instance v1, Lmoy;

    .line 7
    .line 8
    invoke-direct {v1, p1, v0, v0, v0}, Lmoy;-><init>(Labkj;Lwrk;Lwrk;Lwrk;)V

    .line 9
    .line 10
    .line 11
    iget-object p1, v1, Lmoy;->a:Labkj;

    .line 12
    .line 13
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/assistant/soda/Soda;->e(Lmoy;)Lablj;

    .line 17
    .line 18
    .line 19
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    monitor-exit p0

    .line 21
    return-object p1

    .line 22
    :cond_0
    :try_start_1
    new-instance p1, Ljava/lang/NullPointerException;

    .line 23
    .line 24
    const-string v0, "Null sodaCoreConfig"

    .line 25
    .line 26
    invoke-direct {p1, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p1

    .line 30
    :goto_0
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 31
    throw p1

    .line 32
    :catchall_0
    move-exception p1

    .line 33
    goto :goto_0
.end method

.method public final declared-synchronized e(Lmoy;)Lablj;
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->r:Z

    .line 3
    .line 4
    const/4 v1, 0x2

    .line 5
    const/4 v2, 0x1

    .line 6
    if-nez v0, :cond_9

    .line 7
    .line 8
    iget-object p1, p1, Lmoy;->a:Labkj;

    .line 9
    .line 10
    sget-object v0, Lwpr;->a:Lwpr;

    .line 11
    .line 12
    iget-object v3, p1, Labkj;->d:Labki;

    .line 13
    .line 14
    if-nez v3, :cond_0

    .line 15
    .line 16
    sget-object v3, Labki;->a:Labki;

    .line 17
    .line 18
    :cond_0
    iget-object v3, v3, Labki;->e:Labkg;

    .line 19
    .line 20
    if-nez v3, :cond_1

    .line 21
    .line 22
    sget-object v3, Labkg;->a:Labkg;

    .line 23
    .line 24
    :cond_1
    sget-object v4, Labke;->c:Laegx;

    .line 25
    .line 26
    invoke-virtual {v3, v4}, Laaxc;->d(Laegx;)V

    .line 27
    .line 28
    .line 29
    iget-object v3, v3, Laaxc;->w:Laawv;

    .line 30
    .line 31
    iget-object v5, v4, Laegx;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v5, Laaxd;

    .line 34
    .line 35
    invoke-virtual {v3, v5}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    if-nez v3, :cond_2

    .line 40
    .line 41
    iget-object v3, v4, Laegx;->d:Ljava/lang/Object;

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_2
    invoke-virtual {v4, v3}, Laegx;->b(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    check-cast v3, Labke;

    .line 48
    .line 49
    iget v3, v3, Labke;->b:I

    .line 50
    .line 51
    invoke-static {v3}, La;->at(I)I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    if-nez v3, :cond_3

    .line 56
    .line 57
    move v3, v2

    .line 58
    :cond_3
    const-string v4, "Soda.java"

    .line 59
    .line 60
    const/4 v5, 0x3

    .line 61
    if-ne v3, v5, :cond_4

    .line 62
    .line 63
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 64
    .line 65
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lxhd;

    .line 70
    .line 71
    const-string v3, "com/google/android/libraries/assistant/soda/Soda"

    .line 72
    .line 73
    const-string v5, "initSodaWithParams"

    .line 74
    .line 75
    const/16 v6, 0x160

    .line 76
    .line 77
    invoke-interface {v0, v3, v5, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    check-cast v0, Lxhd;

    .line 82
    .line 83
    const-string v3, "Diarization session is being resumed - cancelling timeout."

    .line 84
    .line 85
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->b()J

    .line 89
    .line 90
    .line 91
    move-result-wide v5

    .line 92
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    sget-object v3, Laawq;->a:Laawq;

    .line 101
    .line 102
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    invoke-virtual {v3}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast v5, Laawq;

    .line 112
    .line 113
    const-wide/16 v6, -0x1

    .line 114
    .line 115
    iput-wide v6, v5, Laawq;->b:J

    .line 116
    .line 117
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 118
    .line 119
    .line 120
    move-result-object v3

    .line 121
    check-cast v3, Laawq;

    .line 122
    .line 123
    invoke-virtual {p0, v3}, Lcom/google/android/libraries/assistant/soda/Soda;->j(Laawq;)V

    .line 124
    .line 125
    .line 126
    :cond_4
    iget-object v3, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 127
    .line 128
    invoke-interface {v3}, Ljava/util/concurrent/locks/Lock;->lock()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 129
    .line 130
    .line 131
    :try_start_1
    iget-wide v5, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 132
    .line 133
    const-wide/16 v7, 0x0

    .line 134
    .line 135
    cmp-long v3, v5, v7

    .line 136
    .line 137
    if-nez v3, :cond_5

    .line 138
    .line 139
    invoke-direct {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->l()V

    .line 140
    .line 141
    .line 142
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->k()V

    .line 143
    .line 144
    .line 145
    iget-wide v5, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 146
    .line 147
    invoke-virtual {p1}, Laavp;->j()[B

    .line 148
    .line 149
    .line 150
    move-result-object p1

    .line 151
    invoke-direct {p0, v5, v6, p1}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeInit(J[B)[B

    .line 152
    .line 153
    .line 154
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 155
    :try_start_2
    iget-object v3, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 156
    .line 157
    invoke-interface {v3}, Ljava/util/concurrent/locks/Lock;->unlock()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 158
    .line 159
    .line 160
    const/4 v3, 0x6

    .line 161
    if-eqz p1, :cond_8

    .line 162
    .line 163
    :try_start_3
    sget-object v5, Lablj;->a:Lablj;

    .line 164
    .line 165
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 166
    .line 167
    .line 168
    move-result-object v5

    .line 169
    invoke-static {}, Laawt;->a()Laawt;

    .line 170
    .line 171
    .line 172
    move-result-object v6

    .line 173
    invoke-virtual {v5, p1, v6}, Laavo;->z([BLaawt;)Laavo;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    check-cast p1, Laawz;

    .line 178
    .line 179
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    check-cast p1, Lablj;
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 184
    .line 185
    :try_start_4
    iget v1, p1, Lablj;->c:I

    .line 186
    .line 187
    invoke-static {v1}, Laakf;->c(I)I

    .line 188
    .line 189
    .line 190
    move-result v1

    .line 191
    if-eqz v1, :cond_6

    .line 192
    .line 193
    if-eq v1, v2, :cond_6

    .line 194
    .line 195
    const/4 v2, 0x0

    .line 196
    :cond_6
    iput-boolean v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->r:Z

    .line 197
    .line 198
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 199
    .line 200
    .line 201
    move-result v0

    .line 202
    if-eqz v0, :cond_7

    .line 203
    .line 204
    if-nez v2, :cond_7

    .line 205
    .line 206
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 207
    .line 208
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    check-cast v0, Lxhd;

    .line 213
    .line 214
    const-string v1, "com/google/android/libraries/assistant/soda/Soda"

    .line 215
    .line 216
    const-string v2, "initSodaWithParams"

    .line 217
    .line 218
    const/16 v3, 0x1e4

    .line 219
    .line 220
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    check-cast v0, Lxhd;

    .line 225
    .line 226
    const-string v1, "Resume failed. Deleting soda to ensure processor cached."

    .line 227
    .line 228
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    invoke-direct {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->m()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 232
    .line 233
    .line 234
    :cond_7
    monitor-exit p0

    .line 235
    return-object p1

    .line 236
    :catch_0
    :try_start_5
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->h()V

    .line 237
    .line 238
    .line 239
    sget-object p1, Lablj;->a:Lablj;

    .line 240
    .line 241
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 242
    .line 243
    .line 244
    move-result-object p1

    .line 245
    invoke-virtual {p1}, Laawz;->O()V

    .line 246
    .line 247
    .line 248
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 249
    .line 250
    check-cast v0, Lablj;

    .line 251
    .line 252
    iput v3, v0, Lablj;->c:I

    .line 253
    .line 254
    iget v3, v0, Lablj;->b:I

    .line 255
    .line 256
    or-int/2addr v3, v2

    .line 257
    iput v3, v0, Lablj;->b:I

    .line 258
    .line 259
    invoke-virtual {p1}, Laawz;->O()V

    .line 260
    .line 261
    .line 262
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 263
    .line 264
    check-cast v0, Lablj;

    .line 265
    .line 266
    const-string v2, "Unable to parse ConfigResult: InvalidProtocolBufferException"

    .line 267
    .line 268
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    iget v3, v0, Lablj;->b:I

    .line 272
    .line 273
    or-int/2addr v3, v1

    .line 274
    iput v3, v0, Lablj;->b:I

    .line 275
    .line 276
    iput-object v2, v0, Lablj;->d:Ljava/lang/String;

    .line 277
    .line 278
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 279
    .line 280
    .line 281
    move-result-object p1

    .line 282
    check-cast p1, Lablj;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 283
    .line 284
    monitor-exit p0

    .line 285
    goto :goto_1

    .line 286
    :cond_8
    :try_start_6
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->h()V

    .line 287
    .line 288
    .line 289
    sget-object p1, Lablj;->a:Lablj;

    .line 290
    .line 291
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    invoke-virtual {p1}, Laawz;->O()V

    .line 296
    .line 297
    .line 298
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 299
    .line 300
    check-cast v0, Lablj;

    .line 301
    .line 302
    iput v3, v0, Lablj;->c:I

    .line 303
    .line 304
    iget v3, v0, Lablj;->b:I

    .line 305
    .line 306
    or-int/2addr v3, v2

    .line 307
    iput v3, v0, Lablj;->b:I

    .line 308
    .line 309
    invoke-virtual {p1}, Laawz;->O()V

    .line 310
    .line 311
    .line 312
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 313
    .line 314
    check-cast v0, Lablj;

    .line 315
    .line 316
    const-string v2, "Unable to parse ConfigResult:  Serialized ConfigResult is null."

    .line 317
    .line 318
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    iget v3, v0, Lablj;->b:I

    .line 322
    .line 323
    or-int/2addr v3, v1

    .line 324
    iput v3, v0, Lablj;->b:I

    .line 325
    .line 326
    iput-object v2, v0, Lablj;->d:Ljava/lang/String;

    .line 327
    .line 328
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 329
    .line 330
    .line 331
    move-result-object p1

    .line 332
    check-cast p1, Lablj;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 333
    .line 334
    monitor-exit p0

    .line 335
    goto :goto_1

    .line 336
    :catchall_0
    move-exception p1

    .line 337
    :try_start_7
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->o:Ljava/util/concurrent/locks/Lock;

    .line 338
    .line 339
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 340
    .line 341
    .line 342
    throw p1

    .line 343
    :cond_9
    sget-object p1, Lablj;->a:Lablj;

    .line 344
    .line 345
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    invoke-virtual {p1}, Laawz;->O()V

    .line 350
    .line 351
    .line 352
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 353
    .line 354
    check-cast v0, Lablj;

    .line 355
    .line 356
    iput v1, v0, Lablj;->c:I

    .line 357
    .line 358
    iget v3, v0, Lablj;->b:I

    .line 359
    .line 360
    or-int/2addr v3, v2

    .line 361
    iput v3, v0, Lablj;->b:I

    .line 362
    .line 363
    invoke-virtual {p1}, Laawz;->O()V

    .line 364
    .line 365
    .line 366
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 367
    .line 368
    check-cast v0, Lablj;

    .line 369
    .line 370
    const-string v2, "SODA cannot be initialized more than once."

    .line 371
    .line 372
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    iget v3, v0, Lablj;->b:I

    .line 376
    .line 377
    or-int/2addr v3, v1

    .line 378
    iput v3, v0, Lablj;->b:I

    .line 379
    .line 380
    iput-object v2, v0, Lablj;->d:Ljava/lang/String;

    .line 381
    .line 382
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 383
    .line 384
    .line 385
    move-result-object p1

    .line 386
    check-cast p1, Lablj;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 387
    .line 388
    monitor-exit p0

    .line 389
    :goto_1
    return-object p1

    .line 390
    :goto_2
    :try_start_8
    monitor-exit p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 391
    throw p1

    .line 392
    :catchall_1
    move-exception p1

    .line 393
    goto :goto_2
.end method

.method public final f(Ljava/nio/ByteBuffer;I)V
    .locals 12

    .line 1
    iget-boolean v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->g:Z

    .line 2
    .line 3
    const/16 v1, 0x1d

    .line 4
    .line 5
    const-string v2, "addAudio"

    .line 6
    .line 7
    const-string v3, "com/google/android/libraries/assistant/soda/Soda"

    .line 8
    .line 9
    const-string v4, "Soda.java"

    .line 10
    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lxhd;

    .line 20
    .line 21
    const/16 v5, 0x1e

    .line 22
    .line 23
    sget-object v6, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 24
    .line 25
    invoke-interface {v0, v5, v6}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const/16 v5, 0x3eb

    .line 32
    .line 33
    invoke-interface {v0, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const-string v2, "Client explicitly committed to provide timestamps, but called addAudio instead of addTimestampedAudio. Proceeding with fake timestamps."

    .line 40
    .line 41
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->x:Labql;

    .line 45
    .line 46
    iget-object v2, v0, Labql;->a:Ljava/lang/Object;

    .line 47
    .line 48
    const/16 v3, 0x10

    .line 49
    .line 50
    if-eqz v2, :cond_0

    .line 51
    .line 52
    check-cast v2, Ljava/nio/ByteBuffer;

    .line 53
    .line 54
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-lt v2, v3, :cond_0

    .line 59
    .line 60
    iget-object v2, v0, Labql;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v2, Ljava/nio/ByteBuffer;

    .line 63
    .line 64
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->clear()Ljava/nio/Buffer;

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    invoke-static {v3}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    iput-object v2, v0, Labql;->a:Ljava/lang/Object;

    .line 73
    .line 74
    :goto_0
    iget-object v0, v0, Labql;->a:Ljava/lang/Object;

    .line 75
    .line 76
    iget-wide v2, p0, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    .line 77
    .line 78
    invoke-static {v2, v3}, Ljava/lang/Long;->reverseBytes(J)J

    .line 79
    .line 80
    .line 81
    move-result-wide v2

    .line 82
    move-object v4, v0

    .line 83
    check-cast v4, Ljava/nio/ByteBuffer;

    .line 84
    .line 85
    invoke-virtual {v4, v2, v3}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 86
    .line 87
    .line 88
    const-wide/16 v2, 0x0

    .line 89
    .line 90
    invoke-virtual {v4, v2, v3}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 91
    .line 92
    .line 93
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->capacity()I

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    iget-object v3, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 98
    .line 99
    invoke-interface {v3}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 100
    .line 101
    .line 102
    :try_start_0
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->k()V

    .line 103
    .line 104
    .line 105
    iget-wide v3, p0, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    .line 106
    .line 107
    iget v5, p0, Lcom/google/android/libraries/assistant/soda/Soda;->i:I

    .line 108
    .line 109
    div-int v5, p2, v5

    .line 110
    .line 111
    int-to-long v5, v5

    .line 112
    add-long/2addr v3, v5

    .line 113
    iput-wide v3, p0, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    .line 114
    .line 115
    iget-wide v4, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 116
    .line 117
    int-to-long v7, p2

    .line 118
    int-to-long v10, v2

    .line 119
    move-object v9, v0

    .line 120
    check-cast v9, Ljava/nio/ByteBuffer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 121
    .line 122
    move-object v3, p0

    .line 123
    move-object v6, p1

    .line 124
    :try_start_1
    invoke-direct/range {v3 .. v11}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeAddTimestampedAudio(JLjava/nio/ByteBuffer;JLjava/nio/ByteBuffer;J)Z

    .line 125
    .line 126
    .line 127
    move-result p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 128
    move-object v5, v3

    .line 129
    if-eqz p0, :cond_1

    .line 130
    .line 131
    :try_start_2
    iget p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->k:I

    .line 132
    .line 133
    add-int/2addr p0, p2

    .line 134
    iput p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->k:I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 135
    .line 136
    goto :goto_1

    .line 137
    :catchall_0
    move-exception v0

    .line 138
    goto :goto_2

    .line 139
    :cond_1
    :goto_1
    iget-object p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 140
    .line 141
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 142
    .line 143
    .line 144
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 145
    .line 146
    if-lt p0, v1, :cond_2

    .line 147
    .line 148
    invoke-static {}, Lcii;->y()Z

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    if-eqz p0, :cond_2

    .line 153
    .line 154
    iget-object p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->u:Ljava/lang/String;

    .line 155
    .line 156
    iget p1, v5, Lcom/google/android/libraries/assistant/soda/Soda;->k:I

    .line 157
    .line 158
    invoke-static {p0, p1}, Lcii;->x(Ljava/lang/String;I)V

    .line 159
    .line 160
    .line 161
    :cond_2
    iget-wide p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    .line 162
    .line 163
    iget v0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->i:I

    .line 164
    .line 165
    div-int/2addr p2, v0

    .line 166
    int-to-long v0, p2

    .line 167
    add-long/2addr p0, v0

    .line 168
    iput-wide p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->h:J

    .line 169
    .line 170
    goto :goto_4

    .line 171
    :catchall_1
    move-exception v0

    .line 172
    move-object v5, v3

    .line 173
    goto :goto_2

    .line 174
    :catchall_2
    move-exception v0

    .line 175
    move-object v5, p0

    .line 176
    :goto_2
    move-object p0, v0

    .line 177
    iget-object p1, v5, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 178
    .line 179
    invoke-interface {p1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 180
    .line 181
    .line 182
    throw p0

    .line 183
    :cond_3
    move-object v5, p0

    .line 184
    move-object v6, p1

    .line 185
    iget-object p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 186
    .line 187
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 188
    .line 189
    .line 190
    :try_start_3
    invoke-virtual {v5}, Lcom/google/android/libraries/assistant/soda/Soda;->k()V

    .line 191
    .line 192
    .line 193
    move-object v8, v6

    .line 194
    iget-wide v6, v5, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 195
    .line 196
    int-to-long v9, p2

    .line 197
    invoke-direct/range {v5 .. v10}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeAddAudio(JLjava/nio/ByteBuffer;J)Z

    .line 198
    .line 199
    .line 200
    move-result p0

    .line 201
    if-eqz p0, :cond_4

    .line 202
    .line 203
    iget p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->j:I

    .line 204
    .line 205
    add-int/2addr p0, p2

    .line 206
    iput p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->j:I

    .line 207
    .line 208
    goto :goto_3

    .line 209
    :cond_4
    sget-object p0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 210
    .line 211
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    check-cast p0, Lxhd;

    .line 216
    .line 217
    sget-object p1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 218
    .line 219
    const/4 p2, 0x1

    .line 220
    invoke-interface {p0, p2, p1}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    check-cast p0, Lxhd;

    .line 225
    .line 226
    const/16 p1, 0x3fd

    .line 227
    .line 228
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 229
    .line 230
    .line 231
    move-result-object p0

    .line 232
    check-cast p0, Lxhd;

    .line 233
    .line 234
    const-string p1, "Failed to add audio to SODA."

    .line 235
    .line 236
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 237
    .line 238
    .line 239
    :goto_3
    iget-object p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 240
    .line 241
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 242
    .line 243
    .line 244
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 245
    .line 246
    if-lt p0, v1, :cond_5

    .line 247
    .line 248
    invoke-static {}, Lcii;->y()Z

    .line 249
    .line 250
    .line 251
    move-result p0

    .line 252
    if-eqz p0, :cond_5

    .line 253
    .line 254
    iget-object p0, v5, Lcom/google/android/libraries/assistant/soda/Soda;->t:Ljava/lang/String;

    .line 255
    .line 256
    iget p1, v5, Lcom/google/android/libraries/assistant/soda/Soda;->j:I

    .line 257
    .line 258
    invoke-static {p0, p1}, Lcii;->x(Ljava/lang/String;I)V

    .line 259
    .line 260
    .line 261
    :cond_5
    :goto_4
    return-void

    .line 262
    :catchall_3
    move-exception v0

    .line 263
    move-object p0, v0

    .line 264
    iget-object p1, v5, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 265
    .line 266
    invoke-interface {p1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 267
    .line 268
    .line 269
    throw p0
.end method

.method protected final finalize()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->h()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final declared-synchronized g(Lablk;)V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    check-cast v1, Lxhd;

    .line 9
    .line 10
    const-string v2, "com/google/android/libraries/assistant/soda/Soda"

    .line 11
    .line 12
    const-string v3, "clearDiarizationCache"

    .line 13
    .line 14
    const-string v4, "Soda.java"

    .line 15
    .line 16
    const/16 v5, 0x53a

    .line 17
    .line 18
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lxhd;

    .line 23
    .line 24
    const-string v2, "#clearDiarizationCache: %s"

    .line 25
    .line 26
    invoke-interface {v1, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-wide v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 30
    .line 31
    const-wide/16 v5, 0x0

    .line 32
    .line 33
    cmp-long p1, v1, v5

    .line 34
    .line 35
    if-nez p1, :cond_0

    .line 36
    .line 37
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxhd;

    .line 42
    .line 43
    const-string v0, "com/google/android/libraries/assistant/soda/Soda"

    .line 44
    .line 45
    const-string v1, "clearDiarizationCache"

    .line 46
    .line 47
    const/16 v2, 0x53d

    .line 48
    .line 49
    invoke-interface {p1, v0, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lxhd;

    .line 54
    .line 55
    const-string v0, "SodaSharedResources is already NULL_PTR, nothing to delete."

    .line 56
    .line 57
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 58
    .line 59
    .line 60
    monitor-exit p0

    .line 61
    goto :goto_1

    .line 62
    :cond_0
    :try_start_1
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->b()J

    .line 63
    .line 64
    .line 65
    sget-object p1, Laawq;->a:Laawq;

    .line 66
    .line 67
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-virtual {p1}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast v1, Laawq;

    .line 77
    .line 78
    const-wide/16 v2, -0x1

    .line 79
    .line 80
    iput-wide v2, v1, Laawq;->b:J

    .line 81
    .line 82
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Laawq;

    .line 87
    .line 88
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/assistant/soda/Soda;->j(Laawq;)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 92
    .line 93
    invoke-interface {p1}, Ljava/util/concurrent/locks/Lock;->lock()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 94
    .line 95
    .line 96
    :try_start_2
    iget-wide v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 97
    .line 98
    cmp-long p1, v1, v5

    .line 99
    .line 100
    iget-wide v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 101
    .line 102
    if-eqz p1, :cond_1

    .line 103
    .line 104
    invoke-direct {p0, v1, v2}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeDeleteDiarizationProcessor(J)Z

    .line 105
    .line 106
    .line 107
    move-result p1

    .line 108
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    check-cast v0, Lxhd;

    .line 113
    .line 114
    const-string v1, "com/google/android/libraries/assistant/soda/Soda"

    .line 115
    .line 116
    const-string v2, "clearDiarizationCache"

    .line 117
    .line 118
    const/16 v3, 0x55f

    .line 119
    .line 120
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Lxhd;

    .line 125
    .line 126
    const-string v1, "DiarizationProcessor deleted from SodaSharedResources: %b"

    .line 127
    .line 128
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    goto :goto_0

    .line 136
    :cond_1
    invoke-static {p0, v1, v2}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeDeleteSharedResources(Ljava/lang/Object;J)Z

    .line 137
    .line 138
    .line 139
    move-result p1

    .line 140
    iput-wide v5, p0, Lcom/google/android/libraries/assistant/soda/Soda;->p:J

    .line 141
    .line 142
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast v0, Lxhd;

    .line 147
    .line 148
    const-string v1, "com/google/android/libraries/assistant/soda/Soda"

    .line 149
    .line 150
    const-string v2, "clearDiarizationCache"

    .line 151
    .line 152
    const/16 v3, 0x566

    .line 153
    .line 154
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    check-cast v0, Lxhd;

    .line 159
    .line 160
    const-string v1, "Deleted SodaSharedResources. Diarization processor present: %b"

    .line 161
    .line 162
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 167
    .line 168
    .line 169
    :goto_0
    :try_start_3
    iget-object p1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 170
    .line 171
    invoke-interface {p1}, Ljava/util/concurrent/locks/Lock;->unlock()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 172
    .line 173
    .line 174
    monitor-exit p0

    .line 175
    :goto_1
    return-void

    .line 176
    :catchall_0
    move-exception p1

    .line 177
    :try_start_4
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 178
    .line 179
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 180
    .line 181
    .line 182
    throw p1

    .line 183
    :goto_2
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 184
    throw p1

    .line 185
    :catchall_1
    move-exception p1

    .line 186
    goto :goto_2
.end method

.method public final declared-synchronized h()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-direct {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->m()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    .line 5
    monitor-exit p0

    .line 6
    return-void

    .line 7
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 8
    throw v0

    .line 9
    :catchall_0
    move-exception v0

    .line 10
    goto :goto_0
.end method

.method protected handleShutdown()V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->m:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method protected handleSodaEvent([B)V
    .locals 13

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->m:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lablc;->a:Lablc;

    .line 5
    .line 6
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Laaxb;

    .line 11
    .line 12
    invoke-static {}, Laawt;->a()Laawt;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    invoke-virtual {v1, p1, v2}, Laavo;->z([BLaawt;)Laavo;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Laaxb;

    .line 21
    .line 22
    iget-object v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->v:Lksz;

    .line 23
    .line 24
    if-eqz v1, :cond_18

    .line 25
    .line 26
    iget-object v1, p1, Laaxb;->b:Laaxe;

    .line 27
    .line 28
    check-cast v1, Lablc;

    .line 29
    .line 30
    iget-object v1, v1, Lablc;->d:Lablb;

    .line 31
    .line 32
    if-nez v1, :cond_0

    .line 33
    .line 34
    sget-object v1, Lablb;->a:Lablb;

    .line 35
    .line 36
    :cond_0
    iget v1, v1, Lablb;->d:I

    .line 37
    .line 38
    invoke-static {v1}, Lzzr;->a(I)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    const/16 v2, 0x8

    .line 43
    .line 44
    const/4 v3, 0x2

    .line 45
    const/4 v4, 0x4

    .line 46
    const/4 v5, 0x1

    .line 47
    if-eqz v1, :cond_f

    .line 48
    .line 49
    if-ne v1, v4, :cond_f

    .line 50
    .line 51
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->v:Lksz;

    .line 52
    .line 53
    iget-object v1, p1, Laaxb;->b:Laaxe;

    .line 54
    .line 55
    check-cast v1, Lablc;

    .line 56
    .line 57
    iget-object v1, v1, Lablc;->d:Lablb;

    .line 58
    .line 59
    if-nez v1, :cond_1

    .line 60
    .line 61
    sget-object v1, Lablb;->a:Lablb;

    .line 62
    .line 63
    :cond_1
    sget-object v6, Labkb;->a:Labkb;

    .line 64
    .line 65
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 66
    .line 67
    .line 68
    move-result-object v6

    .line 69
    iget v7, v1, Lablb;->b:I

    .line 70
    .line 71
    const/4 v8, 0x0

    .line 72
    if-ne v7, v5, :cond_4

    .line 73
    .line 74
    iget-object v7, v1, Lablb;->c:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v7, Labkt;

    .line 77
    .line 78
    iget-object v9, v7, Labkt;->c:Laaxu;

    .line 79
    .line 80
    invoke-interface {v9}, Laaxu;->size()I

    .line 81
    .line 82
    .line 83
    move-result v9

    .line 84
    if-lez v9, :cond_2

    .line 85
    .line 86
    iget-object v9, v7, Labkt;->c:Laaxu;

    .line 87
    .line 88
    invoke-interface {v9, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v8

    .line 92
    check-cast v8, Ljava/lang/String;

    .line 93
    .line 94
    invoke-virtual {v6}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast v9, Labkb;

    .line 100
    .line 101
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    iget v10, v9, Labkb;->b:I

    .line 105
    .line 106
    or-int/2addr v10, v3

    .line 107
    iput v10, v9, Labkb;->b:I

    .line 108
    .line 109
    iput-object v8, v9, Labkb;->e:Ljava/lang/String;

    .line 110
    .line 111
    :cond_2
    iget v8, v7, Labkt;->b:I

    .line 112
    .line 113
    and-int/lit8 v8, v8, 0x20

    .line 114
    .line 115
    const/4 v9, 0x3

    .line 116
    if-eqz v8, :cond_9

    .line 117
    .line 118
    iget-object v7, v7, Labkt;->d:Labld;

    .line 119
    .line 120
    if-nez v7, :cond_3

    .line 121
    .line 122
    sget-object v7, Labld;->a:Labld;

    .line 123
    .line 124
    :cond_3
    iget-object v7, v7, Labld;->b:Ljava/lang/String;

    .line 125
    .line 126
    invoke-virtual {v6}, Laawz;->O()V

    .line 127
    .line 128
    .line 129
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 130
    .line 131
    check-cast v8, Labkb;

    .line 132
    .line 133
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    iget v10, v8, Labkb;->b:I

    .line 137
    .line 138
    or-int/2addr v10, v4

    .line 139
    iput v10, v8, Labkb;->b:I

    .line 140
    .line 141
    iput-object v7, v8, Labkb;->f:Ljava/lang/String;

    .line 142
    .line 143
    goto :goto_0

    .line 144
    :cond_4
    if-ne v7, v4, :cond_8

    .line 145
    .line 146
    iget-object v7, v1, Lablb;->c:Ljava/lang/Object;

    .line 147
    .line 148
    check-cast v7, Labla;

    .line 149
    .line 150
    iget-object v9, v7, Labla;->c:Laaxu;

    .line 151
    .line 152
    invoke-interface {v9}, Laaxu;->size()I

    .line 153
    .line 154
    .line 155
    move-result v9

    .line 156
    if-lez v9, :cond_5

    .line 157
    .line 158
    iget-object v9, v7, Labla;->c:Laaxu;

    .line 159
    .line 160
    invoke-interface {v9, v8}, Laaxu;->get(I)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v8

    .line 164
    check-cast v8, Ljava/lang/String;

    .line 165
    .line 166
    invoke-virtual {v6}, Laawz;->O()V

    .line 167
    .line 168
    .line 169
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast v9, Labkb;

    .line 172
    .line 173
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    iget v10, v9, Labkb;->b:I

    .line 177
    .line 178
    or-int/2addr v10, v3

    .line 179
    iput v10, v9, Labkb;->b:I

    .line 180
    .line 181
    iput-object v8, v9, Labkb;->e:Ljava/lang/String;

    .line 182
    .line 183
    :cond_5
    iget v8, v7, Labla;->b:I

    .line 184
    .line 185
    and-int/lit8 v8, v8, 0x10

    .line 186
    .line 187
    if-eqz v8, :cond_7

    .line 188
    .line 189
    iget-object v7, v7, Labla;->d:Labld;

    .line 190
    .line 191
    if-nez v7, :cond_6

    .line 192
    .line 193
    sget-object v7, Labld;->a:Labld;

    .line 194
    .line 195
    :cond_6
    iget-object v7, v7, Labld;->b:Ljava/lang/String;

    .line 196
    .line 197
    invoke-virtual {v6}, Laawz;->O()V

    .line 198
    .line 199
    .line 200
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 201
    .line 202
    check-cast v8, Labkb;

    .line 203
    .line 204
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    iget v9, v8, Labkb;->b:I

    .line 208
    .line 209
    or-int/2addr v9, v4

    .line 210
    iput v9, v8, Labkb;->b:I

    .line 211
    .line 212
    iput-object v7, v8, Labkb;->f:Ljava/lang/String;

    .line 213
    .line 214
    :cond_7
    move v9, v3

    .line 215
    goto :goto_0

    .line 216
    :cond_8
    move v9, v5

    .line 217
    :cond_9
    :goto_0
    iget-object v1, v1, Lablb;->e:Laaxu;

    .line 218
    .line 219
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 224
    .line 225
    .line 226
    move-result v7

    .line 227
    if-eqz v7, :cond_e

    .line 228
    .line 229
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v7

    .line 233
    check-cast v7, Labkx;

    .line 234
    .line 235
    sget-object v8, Labll;->a:Labll;

    .line 236
    .line 237
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 238
    .line 239
    .line 240
    move-result-object v8

    .line 241
    invoke-virtual {v8}, Laawz;->O()V

    .line 242
    .line 243
    .line 244
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 245
    .line 246
    check-cast v10, Labll;

    .line 247
    .line 248
    add-int/lit8 v11, v9, -0x1

    .line 249
    .line 250
    iput v11, v10, Labll;->c:I

    .line 251
    .line 252
    iget v11, v10, Labll;->b:I

    .line 253
    .line 254
    or-int/2addr v11, v5

    .line 255
    iput v11, v10, Labll;->b:I

    .line 256
    .line 257
    iget-object v7, v7, Labkx;->b:Labjz;

    .line 258
    .line 259
    if-nez v7, :cond_a

    .line 260
    .line 261
    sget-object v7, Labjz;->a:Labjz;

    .line 262
    .line 263
    :cond_a
    sget-object v10, Labkc;->a:Labkc;

    .line 264
    .line 265
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 266
    .line 267
    .line 268
    move-result-object v10

    .line 269
    iget v11, v7, Labjz;->b:I

    .line 270
    .line 271
    const/16 v12, 0x9

    .line 272
    .line 273
    if-ne v11, v12, :cond_c

    .line 274
    .line 275
    iget-object v7, v7, Labjz;->c:Ljava/lang/Object;

    .line 276
    .line 277
    check-cast v7, Ljava/lang/Integer;

    .line 278
    .line 279
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 280
    .line 281
    .line 282
    move-result v7

    .line 283
    invoke-static {v7}, Labkd;->b(I)Labkd;

    .line 284
    .line 285
    .line 286
    move-result-object v7

    .line 287
    if-nez v7, :cond_b

    .line 288
    .line 289
    sget-object v7, Labkd;->a:Labkd;

    .line 290
    .line 291
    :cond_b
    invoke-virtual {v10}, Laawz;->O()V

    .line 292
    .line 293
    .line 294
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 295
    .line 296
    check-cast v11, Labkc;

    .line 297
    .line 298
    iget v7, v7, Labkd;->p:I

    .line 299
    .line 300
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 301
    .line 302
    .line 303
    move-result-object v7

    .line 304
    iput-object v7, v11, Labkc;->c:Ljava/lang/Object;

    .line 305
    .line 306
    iput v5, v11, Labkc;->b:I

    .line 307
    .line 308
    goto :goto_2

    .line 309
    :cond_c
    if-ne v11, v2, :cond_d

    .line 310
    .line 311
    iget-object v7, v7, Labjz;->c:Ljava/lang/Object;

    .line 312
    .line 313
    check-cast v7, Ljava/lang/String;

    .line 314
    .line 315
    invoke-virtual {v10}, Laawz;->O()V

    .line 316
    .line 317
    .line 318
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 319
    .line 320
    check-cast v11, Labkc;

    .line 321
    .line 322
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    iput v3, v11, Labkc;->b:I

    .line 326
    .line 327
    iput-object v7, v11, Labkc;->c:Ljava/lang/Object;

    .line 328
    .line 329
    :cond_d
    :goto_2
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 330
    .line 331
    .line 332
    move-result-object v7

    .line 333
    check-cast v7, Labkc;

    .line 334
    .line 335
    invoke-virtual {v8}, Laawz;->O()V

    .line 336
    .line 337
    .line 338
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 339
    .line 340
    check-cast v10, Labll;

    .line 341
    .line 342
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    iput-object v7, v10, Labll;->d:Labkc;

    .line 346
    .line 347
    iget v7, v10, Labll;->b:I

    .line 348
    .line 349
    or-int/2addr v7, v4

    .line 350
    iput v7, v10, Labll;->b:I

    .line 351
    .line 352
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 353
    .line 354
    .line 355
    move-result-object v7

    .line 356
    check-cast v7, Labll;

    .line 357
    .line 358
    invoke-virtual {v6, v7}, Laawz;->cQ(Labll;)V

    .line 359
    .line 360
    .line 361
    goto/16 :goto_1

    .line 362
    .line 363
    :cond_e
    iget-object v1, p1, Laaxb;->b:Laaxe;

    .line 364
    .line 365
    check-cast v1, Lablc;

    .line 366
    .line 367
    iget-object v1, v1, Lablc;->g:Ljava/lang/String;

    .line 368
    .line 369
    invoke-virtual {v6}, Laawz;->O()V

    .line 370
    .line 371
    .line 372
    iget-object v2, v6, Laawz;->b:Laaxe;

    .line 373
    .line 374
    check-cast v2, Labkb;

    .line 375
    .line 376
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    iget v3, v2, Labkb;->b:I

    .line 380
    .line 381
    or-int/2addr v3, v5

    .line 382
    iput v3, v2, Labkb;->b:I

    .line 383
    .line 384
    iput-object v1, v2, Labkb;->c:Ljava/lang/String;

    .line 385
    .line 386
    sget-object v1, Labkb;->h:Laegx;

    .line 387
    .line 388
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 389
    .line 390
    .line 391
    move-result-object v2

    .line 392
    check-cast v2, Labkb;

    .line 393
    .line 394
    invoke-virtual {p1, v1, v2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 395
    .line 396
    .line 397
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 398
    .line 399
    .line 400
    move-result-object p1

    .line 401
    check-cast p1, Lablc;

    .line 402
    .line 403
    invoke-virtual {p0, p1}, Lksz;->a(Lablc;)V

    .line 404
    .line 405
    .line 406
    goto/16 :goto_4

    .line 407
    .line 408
    :cond_f
    iget-object v1, p1, Laaxb;->b:Laaxe;

    .line 409
    .line 410
    check-cast v1, Lablc;

    .line 411
    .line 412
    iget v6, v1, Lablc;->b:I

    .line 413
    .line 414
    and-int/2addr v6, v5

    .line 415
    if-eqz v6, :cond_17

    .line 416
    .line 417
    iget-object v1, v1, Lablc;->c:Labkw;

    .line 418
    .line 419
    if-nez v1, :cond_10

    .line 420
    .line 421
    sget-object v1, Labkw;->b:Labkw;

    .line 422
    .line 423
    :cond_10
    iget-object v1, v1, Labkw;->f:Laaxl;

    .line 424
    .line 425
    invoke-interface {v1}, Laaxl;->size()I

    .line 426
    .line 427
    .line 428
    move-result v1

    .line 429
    if-lez v1, :cond_17

    .line 430
    .line 431
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->v:Lksz;

    .line 432
    .line 433
    sget-object v1, Labkb;->a:Labkb;

    .line 434
    .line 435
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 436
    .line 437
    .line 438
    move-result-object v1

    .line 439
    iget-object v6, p1, Laaxb;->b:Laaxe;

    .line 440
    .line 441
    check-cast v6, Lablc;

    .line 442
    .line 443
    iget-object v6, v6, Lablc;->c:Labkw;

    .line 444
    .line 445
    if-nez v6, :cond_11

    .line 446
    .line 447
    sget-object v6, Labkw;->b:Labkw;

    .line 448
    .line 449
    :cond_11
    iget v7, v6, Labkw;->c:I

    .line 450
    .line 451
    and-int/2addr v7, v5

    .line 452
    if-eqz v7, :cond_13

    .line 453
    .line 454
    iget-object v7, v6, Labkw;->d:Labkv;

    .line 455
    .line 456
    if-nez v7, :cond_12

    .line 457
    .line 458
    sget-object v7, Labkv;->a:Labkv;

    .line 459
    .line 460
    :cond_12
    iget-object v7, v7, Labkv;->b:Ljava/lang/String;

    .line 461
    .line 462
    invoke-virtual {v1}, Laawz;->O()V

    .line 463
    .line 464
    .line 465
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 466
    .line 467
    check-cast v8, Labkb;

    .line 468
    .line 469
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    iget v9, v8, Labkb;->b:I

    .line 473
    .line 474
    or-int/2addr v9, v3

    .line 475
    iput v9, v8, Labkb;->b:I

    .line 476
    .line 477
    iput-object v7, v8, Labkb;->e:Ljava/lang/String;

    .line 478
    .line 479
    :cond_13
    iget v7, v6, Labkw;->c:I

    .line 480
    .line 481
    and-int/2addr v7, v4

    .line 482
    if-eqz v7, :cond_15

    .line 483
    .line 484
    iget-object v7, v6, Labkw;->e:Labld;

    .line 485
    .line 486
    if-nez v7, :cond_14

    .line 487
    .line 488
    sget-object v7, Labld;->a:Labld;

    .line 489
    .line 490
    :cond_14
    iget-object v7, v7, Labld;->b:Ljava/lang/String;

    .line 491
    .line 492
    invoke-virtual {v1}, Laawz;->O()V

    .line 493
    .line 494
    .line 495
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 496
    .line 497
    check-cast v8, Labkb;

    .line 498
    .line 499
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 500
    .line 501
    .line 502
    iget v9, v8, Labkb;->b:I

    .line 503
    .line 504
    or-int/2addr v9, v4

    .line 505
    iput v9, v8, Labkb;->b:I

    .line 506
    .line 507
    iput-object v7, v8, Labkb;->f:Ljava/lang/String;

    .line 508
    .line 509
    :cond_15
    new-instance v7, Laaxn;

    .line 510
    .line 511
    iget-object v6, v6, Labkw;->f:Laaxl;

    .line 512
    .line 513
    sget-object v8, Labkw;->a:Laaxm;

    .line 514
    .line 515
    invoke-direct {v7, v6, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 516
    .line 517
    .line 518
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 519
    .line 520
    .line 521
    move-result-object v6

    .line 522
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 523
    .line 524
    .line 525
    move-result v7

    .line 526
    if-eqz v7, :cond_16

    .line 527
    .line 528
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 529
    .line 530
    .line 531
    move-result-object v7

    .line 532
    check-cast v7, Labkd;

    .line 533
    .line 534
    sget-object v8, Labll;->a:Labll;

    .line 535
    .line 536
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 537
    .line 538
    .line 539
    move-result-object v8

    .line 540
    invoke-virtual {v8}, Laawz;->O()V

    .line 541
    .line 542
    .line 543
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 544
    .line 545
    check-cast v9, Labll;

    .line 546
    .line 547
    iput v3, v9, Labll;->c:I

    .line 548
    .line 549
    iget v10, v9, Labll;->b:I

    .line 550
    .line 551
    or-int/2addr v10, v5

    .line 552
    iput v10, v9, Labll;->b:I

    .line 553
    .line 554
    sget-object v9, Labkc;->a:Labkc;

    .line 555
    .line 556
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 557
    .line 558
    .line 559
    move-result-object v9

    .line 560
    invoke-virtual {v9}, Laawz;->O()V

    .line 561
    .line 562
    .line 563
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 564
    .line 565
    check-cast v10, Labkc;

    .line 566
    .line 567
    iget v7, v7, Labkd;->p:I

    .line 568
    .line 569
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 570
    .line 571
    .line 572
    move-result-object v7

    .line 573
    iput-object v7, v10, Labkc;->c:Ljava/lang/Object;

    .line 574
    .line 575
    iput v5, v10, Labkc;->b:I

    .line 576
    .line 577
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 578
    .line 579
    .line 580
    move-result-object v7

    .line 581
    check-cast v7, Labkc;

    .line 582
    .line 583
    invoke-virtual {v8}, Laawz;->O()V

    .line 584
    .line 585
    .line 586
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 587
    .line 588
    check-cast v9, Labll;

    .line 589
    .line 590
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 591
    .line 592
    .line 593
    iput-object v7, v9, Labll;->d:Labkc;

    .line 594
    .line 595
    iget v7, v9, Labll;->b:I

    .line 596
    .line 597
    or-int/2addr v7, v4

    .line 598
    iput v7, v9, Labll;->b:I

    .line 599
    .line 600
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 601
    .line 602
    .line 603
    move-result-object v7

    .line 604
    check-cast v7, Labll;

    .line 605
    .line 606
    invoke-virtual {v1, v7}, Laawz;->cQ(Labll;)V

    .line 607
    .line 608
    .line 609
    goto :goto_3

    .line 610
    :cond_16
    invoke-virtual {v1}, Laawz;->O()V

    .line 611
    .line 612
    .line 613
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 614
    .line 615
    check-cast v3, Labkb;

    .line 616
    .line 617
    iget v4, v3, Labkb;->b:I

    .line 618
    .line 619
    or-int/2addr v4, v2

    .line 620
    iput v4, v3, Labkb;->b:I

    .line 621
    .line 622
    iput-boolean v5, v3, Labkb;->g:Z

    .line 623
    .line 624
    sget-object v2, Labkb;->h:Laegx;

    .line 625
    .line 626
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 627
    .line 628
    .line 629
    move-result-object v1

    .line 630
    check-cast v1, Labkb;

    .line 631
    .line 632
    invoke-virtual {p1, v2, v1}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 633
    .line 634
    .line 635
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 636
    .line 637
    .line 638
    move-result-object p1

    .line 639
    check-cast p1, Lablc;

    .line 640
    .line 641
    invoke-virtual {p0, p1}, Lksz;->a(Lablc;)V

    .line 642
    .line 643
    .line 644
    goto :goto_4

    .line 645
    :cond_17
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->v:Lksz;

    .line 646
    .line 647
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 648
    .line 649
    .line 650
    move-result-object p1

    .line 651
    check-cast p1, Lablc;

    .line 652
    .line 653
    invoke-virtual {p0, p1}, Lksz;->a(Lablc;)V

    .line 654
    .line 655
    .line 656
    :cond_18
    :goto_4
    monitor-exit v0

    .line 657
    return-void

    .line 658
    :goto_5
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 659
    throw p0

    .line 660
    :catchall_0
    move-exception p0

    .line 661
    goto :goto_5
.end method

.method protected handleStart()V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->m:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method protected handleStop(I)V
    .locals 1

    .line 1
    iget-object p1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->m:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter p1

    .line 10
    :try_start_0
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->f:Lyco;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    invoke-virtual {p0, p1}, Lyco;->n(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void

    .line 20
    :goto_0
    :try_start_1
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    throw p0

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    goto :goto_0
.end method

.method public final i()V
    .locals 7

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Lcom/google/android/libraries/assistant/soda/Soda;->k()V

    .line 7
    .line 8
    .line 9
    iget-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 10
    .line 11
    invoke-direct {p0, v0, v1}, Lcom/google/android/libraries/assistant/soda/Soda;->nativeStopCapture(J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 15
    .line 16
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->e:Lmox;

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    iget-object v1, p0, Lmox;->g:Ljava/lang/Object;

    .line 24
    .line 25
    monitor-enter v1

    .line 26
    :try_start_1
    iget-object v0, p0, Lmox;->f:Lyco;

    .line 27
    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    iget-object v0, p0, Lmox;->h:Lycb;

    .line 31
    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-nez v0, :cond_0

    .line 39
    .line 40
    iget-object v0, p0, Lmox;->f:Lyco;

    .line 41
    .line 42
    invoke-virtual {v0}, Lyco;->isDone()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-nez v0, :cond_0

    .line 47
    .line 48
    iget-object v0, p0, Lmox;->f:Lyco;

    .line 49
    .line 50
    const/4 v2, 0x1

    .line 51
    invoke-virtual {v0, v2}, Lyco;->cancel(Z)Z

    .line 52
    .line 53
    .line 54
    new-instance v0, Lyco;

    .line 55
    .line 56
    invoke-direct {v0}, Lyco;-><init>()V

    .line 57
    .line 58
    .line 59
    iput-object v0, p0, Lmox;->i:Lyco;

    .line 60
    .line 61
    :cond_0
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 62
    iget-object p0, p0, Lmox;->i:Lyco;

    .line 63
    .line 64
    if-eqz p0, :cond_1

    .line 65
    .line 66
    :try_start_2
    invoke-virtual {p0}, Lxzq;->r()Ljava/lang/Object;
    :try_end_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0

    .line 67
    .line 68
    .line 69
    goto :goto_2

    .line 70
    :catch_0
    move-exception v0

    .line 71
    goto :goto_0

    .line 72
    :catch_1
    move-exception v0

    .line 73
    :goto_0
    move-object p0, v0

    .line 74
    move-object v6, p0

    .line 75
    sget-object p0, Lmox;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    const-string v1, "Exception occurred when trying to stop pushing SODA audio."

    .line 82
    .line 83
    const-string v2, "com/google/android/libraries/assistant/soda/SodaAudioPusher"

    .line 84
    .line 85
    const-string v3, "stopRunner"

    .line 86
    .line 87
    const/16 v4, 0xfd

    .line 88
    .line 89
    const-string v5, "SodaAudioPusher.java"

    .line 90
    .line 91
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 92
    .line 93
    .line 94
    goto :goto_2

    .line 95
    :goto_1
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 96
    throw p0

    .line 97
    :catchall_0
    move-exception v0

    .line 98
    move-object p0, v0

    .line 99
    goto :goto_1

    .line 100
    :cond_1
    :goto_2
    return-void

    .line 101
    :catchall_1
    move-exception v0

    .line 102
    iget-object p0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->c:Ljava/util/concurrent/locks/Lock;

    .line 103
    .line 104
    invoke-interface {p0}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 105
    .line 106
    .line 107
    throw v0
.end method

.method public final declared-synchronized j(Laawq;)V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-wide v0, p1, Laawq;->b:J

    .line 3
    .line 4
    const-wide/16 v2, -0x1

    .line 5
    .line 6
    cmp-long v0, v0, v2

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    iget-object p1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->q:Lycd;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->q:Lycd;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->s:Lycf;

    .line 17
    .line 18
    if-nez v0, :cond_1

    .line 19
    .line 20
    const-string v0, "soda-lightweight-%d"

    .line 21
    .line 22
    const/4 v1, 0x5

    .line 23
    invoke-static {v0, v1}, Lcom/google/android/libraries/assistant/soda/Soda;->c(Ljava/lang/String;I)Lycf;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iput-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->s:Lycf;

    .line 28
    .line 29
    :cond_1
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const-string v1, "com/google/android/libraries/assistant/soda/Soda"

    .line 38
    .line 39
    const-string v2, "updateSharedResourcesTimeout"

    .line 40
    .line 41
    const-string v3, "Soda.java"

    .line 42
    .line 43
    const/16 v4, 0x50d

    .line 44
    .line 45
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    iget-wide v1, p1, Laawq;->b:J

    .line 52
    .line 53
    const-string v3, "Starting new shared resources timeout future for %d seconds."

    .line 54
    .line 55
    invoke-interface {v0, v3, v1, v2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 56
    .line 57
    .line 58
    iget-object v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->q:Lycd;

    .line 59
    .line 60
    iget-object v1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->s:Lycf;

    .line 61
    .line 62
    new-instance v2, Llxj;

    .line 63
    .line 64
    const/16 v3, 0xa

    .line 65
    .line 66
    invoke-direct {v2, p0, p1, v3}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 67
    .line 68
    .line 69
    iget-wide v3, p1, Laawq;->b:J

    .line 70
    .line 71
    sget-object p1, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 72
    .line 73
    invoke-interface {v1, v2, v3, v4, p1}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    iput-object p1, p0, Lcom/google/android/libraries/assistant/soda/Soda;->q:Lycd;

    .line 78
    .line 79
    move-object p1, v0

    .line 80
    :goto_0
    if-eqz p1, :cond_2

    .line 81
    .line 82
    const/4 v0, 0x0

    .line 83
    invoke-interface {p1, v0}, Lycd;->cancel(Z)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 84
    .line 85
    .line 86
    :cond_2
    monitor-exit p0

    .line 87
    return-void

    .line 88
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 89
    throw p1

    .line 90
    :catchall_0
    move-exception p1

    .line 91
    goto :goto_1
.end method

.method public final k()V
    .locals 4

    .line 1
    iget-wide v0, p0, Lcom/google/android/libraries/assistant/soda/Soda;->d:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long p0, v0, v2

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    return-void

    .line 10
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 11
    .line 12
    const-string v0, "SODA Android is not initialized"

    .line 13
    .line 14
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    throw p0
.end method

.method public native nativeConstruct(J)J
.end method

.method public native nativeStartCapture(J[B)[B
.end method
