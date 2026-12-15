.class public final synthetic Lawa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lanp;


# instance fields
.field public final synthetic a:Lawg;

.field public final synthetic b:Lanq;


# direct methods
.method public synthetic constructor <init>(Lawg;Lanq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lawa;->a:Lawg;

    .line 5
    .line 6
    iput-object p2, p0, Lawa;->b:Lanq;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lano;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lawa;->b:Lanq;

    .line 2
    .line 3
    iget-object v0, v0, Lanq;->c:Lalf;

    .line 4
    .line 5
    sget-object v1, Laxd;->b:Laxd;

    .line 6
    .line 7
    invoke-virtual {v0}, Lalf;->a()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-boolean p1, p1, Lano;->d:Z

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    sget-object v1, Laxd;->c:Laxd;

    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Lawa;->a:Lawg;

    .line 20
    .line 21
    sget-object p1, Laxd;->c:Laxd;

    .line 22
    .line 23
    const/4 v0, 0x1

    .line 24
    if-ne v1, p1, :cond_1

    .line 25
    .line 26
    move p1, v0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    const/4 p1, 0x0

    .line 29
    :goto_0
    iput-boolean p1, p0, Lawg;->i:Z

    .line 30
    .line 31
    iget-object p0, p0, Lawg;->b:Lawi;

    .line 32
    .line 33
    iget-object p1, p0, Lawi;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 34
    .line 35
    invoke-static {p1, v0}, Laxg;->h(Ljava/util/concurrent/atomic/AtomicBoolean;Z)V

    .line 36
    .line 37
    .line 38
    iget-object p1, p0, Lawi;->c:Ljava/lang/Thread;

    .line 39
    .line 40
    invoke-static {p1}, Laxg;->g(Ljava/lang/Thread;)V

    .line 41
    .line 42
    .line 43
    iget-object p1, p0, Lawi;->l:Laxd;

    .line 44
    .line 45
    if-eq p1, v1, :cond_2

    .line 46
    .line 47
    iput-object v1, p0, Lawi;->l:Laxd;

    .line 48
    .line 49
    iget p1, p0, Lawi;->n:I

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Lawi;->i(I)V

    .line 52
    .line 53
    .line 54
    :cond_2
    return-void
.end method
