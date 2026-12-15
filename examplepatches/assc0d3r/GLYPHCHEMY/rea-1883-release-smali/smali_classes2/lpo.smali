.class final Llpo;
.super Llpg;
.source "PG"


# instance fields
.field final synthetic a:Ljava/util/concurrent/atomic/AtomicReference;

.field final synthetic b:Llox;

.field final synthetic c:Llpq;

.field final synthetic d:Llhc;


# direct methods
.method public constructor <init>(Llpq;Ljava/util/concurrent/atomic/AtomicReference;Llhc;Llox;)V
    .locals 0

    .line 1
    iput-object p2, p0, Llpo;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    iput-object p3, p0, Llpo;->d:Llhc;

    .line 4
    .line 5
    iput-object p4, p0, Llpo;->b:Llox;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Llpo;->c:Llpq;

    .line 11
    .line 12
    invoke-direct {p0}, Llpg;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final b(Lcom/google/android/gms/common/api/Status;Llpb;)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Llpo;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0, p2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iget-object v1, p0, Llpo;->d:Llhc;

    .line 10
    .line 11
    invoke-static {p1, v0, v1}, Llqe;->aD(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1}, Lcom/google/android/gms/common/api/Status;->b()Z

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_1

    .line 19
    .line 20
    if-eqz p2, :cond_2

    .line 21
    .line 22
    iget-boolean p1, p2, Llpb;->b:Z

    .line 23
    .line 24
    if-eqz p1, :cond_2

    .line 25
    .line 26
    :cond_1
    iget-object p1, p0, Llpo;->c:Llpq;

    .line 27
    .line 28
    iget-object p0, p0, Llpo;->b:Llox;

    .line 29
    .line 30
    invoke-virtual {p1, p0}, Llpq;->b(Llox;)V

    .line 31
    .line 32
    .line 33
    :cond_2
    return-void
.end method
