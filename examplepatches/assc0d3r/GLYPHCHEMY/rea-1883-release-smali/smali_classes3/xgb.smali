.class public final Lxgb;
.super Lxft;
.source "PG"


# instance fields
.field public final c:I

.field private final d:I

.field private final e:Lwsj;

.field private f:Lxft;


# direct methods
.method public constructor <init>(Lxyw;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lxft;-><init>(Lxyw;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Lxga;

    .line 5
    .line 6
    invoke-direct {p1, p0}, Lxga;-><init>(Lxgb;)V

    .line 7
    .line 8
    .line 9
    invoke-static {p1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iput-object p1, p0, Lxgb;->e:Lwsj;

    .line 14
    .line 15
    const/4 p1, 0x0

    .line 16
    iput-object p1, p0, Lxgb;->f:Lxft;

    .line 17
    .line 18
    iput p2, p0, Lxgb;->c:I

    .line 19
    .line 20
    iget-object p1, p0, Lxgb;->b:Lxyw;

    .line 21
    .line 22
    iget p1, p1, Lxyw;->d:I

    .line 23
    .line 24
    iput p1, p0, Lxgb;->d:I

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a(Lxyw;I)I
    .locals 2

    .line 1
    iget p2, p1, Lxyw;->d:I

    .line 2
    .line 3
    iget-object p2, p0, Lxgb;->f:Lxft;

    .line 4
    .line 5
    const v0, 0x7fffffff

    .line 6
    .line 7
    .line 8
    if-nez p2, :cond_0

    .line 9
    .line 10
    iget-object p2, p0, Lxgb;->b:Lxyw;

    .line 11
    .line 12
    new-instance v1, Lxgp;

    .line 13
    .line 14
    invoke-direct {v1, p2}, Lxgp;-><init>(Lxyw;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lxgb;->f:Lxft;

    .line 18
    .line 19
    invoke-virtual {v1, p1, v0}, Lxft;->a(Lxyw;I)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    iget-object p0, p0, Lxgb;->e:Lwsj;

    .line 25
    .line 26
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxft;

    .line 31
    .line 32
    invoke-virtual {p0, p1, v0}, Lxft;->a(Lxyw;I)I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    :goto_0
    return p0
.end method
