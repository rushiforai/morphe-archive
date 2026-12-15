.class public final Labvp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lvfc;

.field private static final b:Ljava/util/concurrent/atomic/AtomicReferenceArray;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Labvn;->b:Luci;

    .line 2
    .line 3
    new-instance v1, Lvfc;

    .line 4
    .line 5
    const/4 v2, 0x5

    .line 6
    invoke-direct {v1, v0, v2}, Lvfc;-><init>(Luci;I)V

    .line 7
    .line 8
    .line 9
    sput-object v1, Labvp;->a:Lvfc;

    .line 10
    .line 11
    iget-object v0, v1, Lvfc;->a:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 12
    .line 13
    sput-object v0, Labvp;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 14
    .line 15
    return-void
.end method

.method public static final a(Landroid/content/Context;)Z
    .locals 4

    .line 1
    sget-object v0, Labvp;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Labvp;->a:Lvfc;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    const-string v3, "45877368"

    .line 14
    .line 15
    invoke-virtual {v0, v1, v3, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    :cond_0
    check-cast v0, Lveg;

    .line 20
    .line 21
    invoke-virtual {v0, p0}, Lveg;->k(Landroid/content/Context;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    return p0
.end method
