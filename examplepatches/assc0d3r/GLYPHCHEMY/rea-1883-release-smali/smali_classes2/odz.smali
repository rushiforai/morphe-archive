.class public final Lodz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static volatile b:Lodz;


# instance fields
.field public final c:Lorm;

.field private final d:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/data/EmojiSetSupplier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lodz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Llut;->p()Lycf;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    new-instance v1, Lycn;

    .line 17
    .line 18
    invoke-direct {v1, v0}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 19
    .line 20
    .line 21
    new-instance v0, Liuo;

    .line 22
    .line 23
    const/16 v2, 0xb

    .line 24
    .line 25
    invoke-direct {v0, p1, v2}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    invoke-static {v0, v1}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    iput-object v0, p0, Lodz;->c:Lorm;

    .line 37
    .line 38
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v2, Locl;

    .line 43
    .line 44
    const/4 v3, 0x4

    .line 45
    invoke-direct {v2, p1, v3}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0, v2, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    iput-object p1, p0, Lodz;->d:Lorm;

    .line 53
    .line 54
    return-void
.end method

.method public static a(Landroid/content/Context;)Lodz;
    .locals 2

    .line 1
    sget-object v0, Lodz;->b:Lodz;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lodz;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lodz;->b:Lodz;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lodz;

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Lodz;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lodz;->b:Lodz;

    .line 22
    .line 23
    :cond_0
    monitor-exit v1

    .line 24
    goto :goto_1

    .line 25
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final b()Lorm;
    .locals 0

    .line 1
    iget-object p0, p0, Lodz;->d:Lorm;

    .line 2
    .line 3
    invoke-virtual {p0}, Lorm;->m()Lorm;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
