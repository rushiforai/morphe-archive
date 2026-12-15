.class public final synthetic Lszq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Lkxd;

.field public final synthetic c:Ljava/util/Locale;

.field public final synthetic d:Z

.field public final synthetic e:Ljava/util/concurrent/atomic/AtomicReference;

.field public final synthetic f:Laalr;


# direct methods
.method public synthetic constructor <init>(Laalr;Ljava/lang/String;Lkxd;Ljava/util/Locale;ZLjava/util/concurrent/atomic/AtomicReference;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lszq;->f:Laalr;

    .line 5
    .line 6
    iput-object p2, p0, Lszq;->a:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lszq;->b:Lkxd;

    .line 9
    .line 10
    iput-object p4, p0, Lszq;->c:Ljava/util/Locale;

    .line 11
    .line 12
    iput-boolean p5, p0, Lszq;->d:Z

    .line 13
    .line 14
    iput-object p6, p0, Lszq;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    move-object v2, p1

    .line 2
    check-cast v2, Lwyx;

    .line 3
    .line 4
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    iget-object v0, p0, Lszq;->f:Laalr;

    .line 9
    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    iget-object p1, v0, Laalr;->d:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Lszv;

    .line 19
    .line 20
    invoke-interface {p1, v2}, Lszv;->n(Lwyx;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    iget-object p1, p0, Lszq;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 24
    .line 25
    iget-boolean v5, p0, Lszq;->d:Z

    .line 26
    .line 27
    iget-object v4, p0, Lszq;->c:Ljava/util/Locale;

    .line 28
    .line 29
    iget-object v3, p0, Lszq;->b:Lkxd;

    .line 30
    .line 31
    iget-object v1, p0, Lszq;->a:Ljava/lang/String;

    .line 32
    .line 33
    iget-object v0, v0, Laalr;->c:Ljava/lang/Object;

    .line 34
    .line 35
    new-instance p0, Ltbq;

    .line 36
    .line 37
    invoke-interface/range {v0 .. v5}, Ltaa;->p(Ljava/lang/String;Lwyx;Lkxd;Ljava/util/Locale;Z)Letb;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Ljava/util/List;

    .line 46
    .line 47
    invoke-direct {p0, v0, p1}, Ltbq;-><init>(Letb;Ljava/util/List;)V

    .line 48
    .line 49
    .line 50
    return-object p0
.end method
