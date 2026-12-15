.class final Lfzn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field final synthetic a:Ljava/lang/String;

.field final synthetic b:I

.field final synthetic c:Lfzq;


# direct methods
.method public constructor <init>(Lfzq;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfzn;->a:Ljava/lang/String;

    .line 2
    .line 3
    iput p3, p0, Lfzn;->b:I

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lfzn;->c:Lfzq;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Lycb;
    .locals 2

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Lfzn;->c:Lfzq;

    .line 4
    .line 5
    iget-object p1, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Luin;

    .line 12
    .line 13
    invoke-virtual {p1}, Luin;->i()V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lfzn;->a:Ljava/lang/String;

    .line 17
    .line 18
    iget p0, p0, Lfzn;->b:I

    .line 19
    .line 20
    const-string v1, "getSuperpackManifest"

    .line 21
    .line 22
    invoke-virtual {p1, v0, p0, v1}, Luin;->a(Ljava/lang/String;ILjava/lang/String;)Luhz;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    sget-object p0, Lybx;->a:Lycb;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    new-instance p1, Lybx;

    .line 32
    .line 33
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    move-object p0, p1

    .line 37
    :goto_0
    return-object p0
.end method
