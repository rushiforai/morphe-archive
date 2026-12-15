.class public final Lhte;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lote;


# instance fields
.field public final a:Ljava/lang/StringBuilder;

.field public b:Z

.field final synthetic c:Lhtf;

.field final synthetic d:I

.field final synthetic e:Ljava/util/concurrent/atomic/AtomicBoolean;

.field final synthetic f:Lovu;


# direct methods
.method public constructor <init>(Lhtf;ILjava/util/concurrent/atomic/AtomicBoolean;Lovu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhte;->c:Lhtf;

    .line 2
    .line 3
    iput p2, p0, Lhte;->d:I

    .line 4
    .line 5
    iput-object p3, p0, Lhte;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 6
    .line 7
    iput-object p4, p0, Lhte;->f:Lovu;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    new-instance p1, Ljava/lang/StringBuilder;

    .line 13
    .line 14
    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Lhte;->a:Ljava/lang/StringBuilder;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 7

    .line 1
    const-string v0, "text"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v1, p0, Lhte;->c:Lhtf;

    .line 13
    .line 14
    iget v2, p0, Lhte;->d:I

    .line 15
    .line 16
    iget-object v0, v1, Lhtf;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-ne v0, v2, :cond_0

    .line 23
    .line 24
    iget-object v0, p0, Lhte;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 25
    .line 26
    const/4 v3, 0x1

    .line 27
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 28
    .line 29
    .line 30
    iget-object v3, p0, Lhte;->f:Lovu;

    .line 31
    .line 32
    sget-object v6, Lnqi;->b:Lnqi;

    .line 33
    .line 34
    new-instance v0, Lhtd;

    .line 35
    .line 36
    move-object v4, p0

    .line 37
    move-object v5, p1

    .line 38
    invoke-direct/range {v0 .. v5}, Lhtd;-><init>(Lhtf;ILovu;Lhte;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-interface {v6, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 42
    .line 43
    .line 44
    :cond_0
    return-void
.end method
