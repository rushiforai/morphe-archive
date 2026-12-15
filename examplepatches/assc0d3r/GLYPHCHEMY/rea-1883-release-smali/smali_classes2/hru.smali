.class public final Lhru;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lote;


# instance fields
.field public final a:Ljava/lang/StringBuilder;

.field public final b:Lovu;

.field final synthetic c:Lovu;

.field public final synthetic d:Lhsa;


# direct methods
.method public constructor <init>(Lhsa;Lovu;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhru;->c:Lovu;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhru;->d:Lhsa;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    new-instance p1, Ljava/lang/StringBuilder;

    .line 12
    .line 13
    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lhru;->a:Ljava/lang/StringBuilder;

    .line 17
    .line 18
    iput-object p2, p0, Lhru;->b:Lovu;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lhru;->d:Lhsa;

    .line 8
    .line 9
    iget-object v1, v0, Lhsa;->n:Lhrz;

    .line 10
    .line 11
    sget-object v2, Lhrz;->b:Lhrz;

    .line 12
    .line 13
    if-ne v1, v2, :cond_1

    .line 14
    .line 15
    iget-object v1, v0, Lhsa;->b:Lhwf;

    .line 16
    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-virtual {v0}, Lhsa;->b()Lovu;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    iget-object v2, p0, Lhru;->b:Lovu;

    .line 24
    .line 25
    if-ne v1, v2, :cond_1

    .line 26
    .line 27
    iget-object v0, v0, Lhsa;->F:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 31
    .line 32
    .line 33
    iget-object v0, p0, Lhru;->a:Ljava/lang/StringBuilder;

    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->length()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-eqz v2, :cond_0

    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    :cond_0
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    sget-object p1, Lnqi;->b:Lnqi;

    .line 46
    .line 47
    new-instance v0, Lefj;

    .line 48
    .line 49
    const/4 v2, 0x5

    .line 50
    invoke-direct {v0, p0, v1, v2}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 51
    .line 52
    .line 53
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 54
    .line 55
    .line 56
    :cond_1
    return-void
.end method
