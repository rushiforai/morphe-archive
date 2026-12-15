.class final Lglb;
.super Lqco;
.source "PG"


# instance fields
.field final synthetic a:Lglf;


# direct methods
.method public constructor <init>(Lglf;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lglb;->a:Lglf;

    .line 5
    .line 6
    invoke-direct {p0}, Lqco;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lglb;->a:Lglf;

    .line 2
    .line 3
    iget-object p0, p0, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    sget-object p1, Lglf;->b:Lgld;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method
