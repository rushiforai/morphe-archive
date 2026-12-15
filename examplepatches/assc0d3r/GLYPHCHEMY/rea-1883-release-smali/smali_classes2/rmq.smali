.class public final Lrmq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lrmf;

.field public final b:I

.field public final c:Lacwc;

.field public volatile d:Z

.field public final e:Laddu;


# direct methods
.method public constructor <init>(Lrmf;ILacwc;Laddu;)V
    .locals 1

    .line 1
    const-string v0, "callbackContext"

    .line 2
    .line 3
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lrmq;->a:Lrmf;

    .line 10
    .line 11
    iput p2, p0, Lrmq;->b:I

    .line 12
    .line 13
    iput-object p3, p0, Lrmq;->c:Lacwc;

    .line 14
    .line 15
    iput-object p4, p0, Lrmq;->e:Laddu;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const/4 v0, 0x0

    .line 3
    :try_start_0
    iput-object v0, p0, Lrmq;->a:Lrmf;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 4
    .line 5
    monitor-exit p0

    .line 6
    iget-object p0, p0, Lrmq;->e:Laddu;

    .line 7
    .line 8
    invoke-virtual {p0}, Laddu;->b()V

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    monitor-exit p0

    .line 14
    throw v0
.end method
