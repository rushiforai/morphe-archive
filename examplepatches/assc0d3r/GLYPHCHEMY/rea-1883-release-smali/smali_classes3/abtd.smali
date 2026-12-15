.class public final Labtd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labtv;


# instance fields
.field public final a:Lceo;

.field public final b:Landroid/content/Context;

.field private final c:Ljava/lang/Object;

.field private volatile d:Leun;


# direct methods
.method public constructor <init>(Lmr;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Labtd;->c:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p1, p0, Labtd;->a:Lceo;

    .line 12
    .line 13
    iput-object p1, p0, Labtd;->b:Landroid/content/Context;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Lceo;Landroid/content/Context;)Lcem;
    .locals 3

    .line 1
    new-instance v0, Lcem;

    .line 2
    .line 3
    new-instance v1, Labsz;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, p0, p2, v2}, Labsz;-><init>(Labtd;Landroid/content/Context;I)V

    .line 7
    .line 8
    .line 9
    invoke-direct {v0, p1, v1}, Lcem;-><init>(Lceo;Lcej;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final bridge synthetic b()Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object v0, p0, Labtd;->d:Leun;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Labtd;->c:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v0

    .line 8
    :try_start_0
    iget-object v1, p0, Labtd;->d:Leun;

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    iget-object v1, p0, Labtd;->a:Lceo;

    .line 13
    .line 14
    iget-object v2, p0, Labtd;->b:Landroid/content/Context;

    .line 15
    .line 16
    invoke-virtual {p0, v1, v2}, Labtd;->a(Lceo;Landroid/content/Context;)Lcem;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    const-class v2, Labtb;

    .line 21
    .line 22
    invoke-virtual {v1, v2}, Lcem;->a(Ljava/lang/Class;)Lceh;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Labtb;

    .line 27
    .line 28
    iget-object v1, v1, Labtb;->b:Leun;

    .line 29
    .line 30
    iput-object v1, p0, Labtd;->d:Leun;

    .line 31
    .line 32
    :cond_0
    monitor-exit v0

    .line 33
    goto :goto_1

    .line 34
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    throw p0

    .line 36
    :catchall_0
    move-exception p0

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    :goto_1
    iget-object p0, p0, Labtd;->d:Leun;

    .line 39
    .line 40
    return-object p0
.end method
