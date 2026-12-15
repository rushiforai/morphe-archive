.class final Llht;
.super Llhk;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final b:Ljava/util/concurrent/atomic/AtomicReference;

.field public final c:Ljava/lang/String;

.field public final d:Llhi;

.field public final e:Landroid/os/Handler;

.field final synthetic f:Llhu;


# direct methods
.method public constructor <init>(Llhu;Ljava/lang/String;Llhi;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llht;->f:Llhu;

    .line 5
    .line 6
    invoke-direct {p0}, Llhk;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Llht;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 16
    .line 17
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 18
    .line 19
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Llht;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 23
    .line 24
    iput-object p2, p0, Llht;->c:Ljava/lang/String;

    .line 25
    .line 26
    iput-object p3, p0, Llht;->d:Llhi;

    .line 27
    .line 28
    invoke-virtual {p1, p3}, Llhu;->a(Llhi;)Landroid/os/Handler;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    iput-object p1, p0, Llht;->e:Landroid/os/Handler;

    .line 33
    .line 34
    return-void
.end method


# virtual methods
.method public final d()V
    .locals 6

    .line 1
    iget-object v0, p0, Llht;->f:Llhu;

    .line 2
    .line 3
    iget-object v1, p0, Llht;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    iget-object v2, p0, Llht;->e:Landroid/os/Handler;

    .line 6
    .line 7
    iget-object v3, p0, Llht;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    iget-object v4, p0, Llht;->c:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v5, p0, Llht;->d:Llhi;

    .line 12
    .line 13
    invoke-virtual/range {v0 .. v5}, Llhu;->b(Ljava/util/concurrent/atomic/AtomicBoolean;Landroid/os/Handler;Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/String;Llhi;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
