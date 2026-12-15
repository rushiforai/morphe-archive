.class public final Lisw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lisw;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Lisw;->b:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lisv;
    .locals 3

    .line 1
    iget-object v0, p0, Lisw;->a:Labug;

    .line 2
    .line 3
    check-cast v0, Luch;

    .line 4
    .line 5
    invoke-virtual {v0}, Luch;->a()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget v1, Lqht;->a:I

    .line 10
    .line 11
    sget-object v1, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lqhw;

    .line 18
    .line 19
    const-string v2, "get(...)"

    .line 20
    .line 21
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    if-eqz v1, :cond_0

    .line 25
    .line 26
    iget-object p0, p0, Lisw;->b:Labug;

    .line 27
    .line 28
    check-cast p0, Lsxk;

    .line 29
    .line 30
    invoke-virtual {p0}, Lsxk;->a()Lsxj;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    new-instance v2, Lisv;

    .line 35
    .line 36
    invoke-direct {v2, v0, v1, p0}, Lisv;-><init>(Landroid/content/Context;Lqhw;Lsxj;)V

    .line 37
    .line 38
    .line 39
    return-object v2

    .line 40
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 41
    .line 42
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 43
    .line 44
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lisw;->a()Lisv;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
