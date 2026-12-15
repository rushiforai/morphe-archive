.class public Lmvp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqph;


# instance fields
.field public final a:[I

.field public final b:Lmvd;

.field public final c:Z


# direct methods
.method private constructor <init>([ILmvd;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmvp;->a:[I

    .line 5
    .line 6
    iput-object p2, p0, Lmvp;->b:Lmvd;

    .line 7
    .line 8
    iput-boolean p3, p0, Lmvp;->c:Z

    .line 9
    .line 10
    return-void
.end method

.method public static a(ILmvd;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    filled-new-array {p0}, [I

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-static {p1, v0, p0}, Lmvp;->c(Lmvd;Z[I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public static varargs c(Lmvd;Z[I)V
    .locals 2

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lmvp;

    .line 6
    .line 7
    invoke-direct {v1, p2, p0, p1}, Lmvp;-><init>([ILmvd;Z)V

    .line 8
    .line 9
    .line 10
    const-string p0, "AddAccessPointNotification.notifyInternal->NotificationCenter.notify"

    .line 11
    .line 12
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    throw p0
.end method

.method public static d(ILmvd;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    filled-new-array {p0}, [I

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-static {p1, v0, p0}, Lmvp;->c(Lmvd;Z[I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final synthetic b()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
