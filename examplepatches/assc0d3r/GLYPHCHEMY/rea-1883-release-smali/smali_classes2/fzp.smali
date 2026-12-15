.class final Lfzp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field final synthetic a:Lfzt;

.field final synthetic b:Ljava/lang/String;

.field final synthetic c:Luhx;

.field final synthetic d:I

.field final synthetic e:Ljava/util/List;

.field final synthetic f:Lfzq;


# direct methods
.method public constructor <init>(Lfzq;Lfzt;Ljava/lang/String;Luhx;ILjava/util/List;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfzp;->a:Lfzt;

    .line 2
    .line 3
    iput-object p3, p0, Lfzp;->b:Ljava/lang/String;

    .line 4
    .line 5
    iput-object p4, p0, Lfzp;->c:Luhx;

    .line 6
    .line 7
    iput p5, p0, Lfzp;->d:I

    .line 8
    .line 9
    iput-object p6, p0, Lfzp;->e:Ljava/util/List;

    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lfzp;->f:Lfzq;

    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Lycb;
    .locals 7

    .line 1
    check-cast p1, Ljava/lang/Void;

    .line 2
    .line 3
    iget-object p1, p0, Lfzp;->f:Lfzq;

    .line 4
    .line 5
    iget-object v0, p0, Lfzp;->a:Lfzt;

    .line 6
    .line 7
    invoke-virtual {p1, v0}, Lfzq;->n(Lfzt;)V

    .line 8
    .line 9
    .line 10
    iget-object v2, p0, Lfzp;->b:Ljava/lang/String;

    .line 11
    .line 12
    iget-object v3, p0, Lfzp;->c:Luhx;

    .line 13
    .line 14
    iget v4, p0, Lfzp;->d:I

    .line 15
    .line 16
    invoke-virtual {p1, v2}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object v6

    .line 20
    new-instance v0, Lfzo;

    .line 21
    .line 22
    iget-object v5, p0, Lfzp;->e:Ljava/util/List;

    .line 23
    .line 24
    move-object v1, p0

    .line 25
    invoke-direct/range {v0 .. v5}, Lfzo;-><init>(Lfzp;Ljava/lang/String;Luhx;ILjava/util/List;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p1, Lfzq;->i:Lyce;

    .line 29
    .line 30
    invoke-static {v6, v0, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method
