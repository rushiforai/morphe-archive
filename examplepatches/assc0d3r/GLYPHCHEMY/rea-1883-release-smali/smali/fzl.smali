.class final Lfzl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field final synthetic a:Ljava/lang/String;

.field final synthetic b:Lukc;

.field final synthetic c:Lfzq;


# direct methods
.method public constructor <init>(Lfzq;Ljava/lang/String;Lukc;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfzl;->a:Ljava/lang/String;

    .line 2
    .line 3
    iput-object p3, p0, Lfzl;->b:Lukc;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lfzl;->c:Lfzq;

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
    iget-object p1, p0, Lfzl;->c:Lfzq;

    .line 4
    .line 5
    iget-object v0, p1, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Luin;

    .line 12
    .line 13
    iget-object v1, p0, Lfzl;->a:Ljava/lang/String;

    .line 14
    .line 15
    iget-object p0, p0, Lfzl;->b:Lukc;

    .line 16
    .line 17
    invoke-virtual {v0, v1, p0}, Luin;->f(Ljava/lang/String;Lukc;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {p1, p0, v1}, Lfzq;->x(Lycb;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    return-object p0
.end method
