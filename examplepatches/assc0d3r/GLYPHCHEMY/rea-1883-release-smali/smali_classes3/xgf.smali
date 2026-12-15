.class final Lxgf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lxgu;


# instance fields
.field a:I

.field final synthetic b:Lxdn;


# direct methods
.method public constructor <init>(Lxdn;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxgf;->b:Lxdn;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput p1, p0, Lxgf;->a:I

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lxgf;->b:Lxdn;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lxdn;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    iget v1, p0, Lxgf;->a:I

    .line 10
    .line 11
    add-int/lit8 v1, v1, 0x1

    .line 12
    .line 13
    iput v1, p0, Lxgf;->a:I

    .line 14
    .line 15
    const-string p0, "count"

    .line 16
    .line 17
    invoke-static {v1, p0}, Lwcs;->aY(ILjava/lang/String;)V

    .line 18
    .line 19
    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    move-object p0, v0

    .line 23
    check-cast p0, Lwvp;

    .line 24
    .line 25
    iget-object p0, p0, Lwvp;->a:Lxdw;

    .line 26
    .line 27
    invoke-static {p1}, Lwcs;->aO(Ljava/lang/Object;)I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    invoke-virtual {p0, p1, v2}, Lxdw;->f(Ljava/lang/Object;I)I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    move-object p0, v0

    .line 37
    check-cast p0, Lwvp;

    .line 38
    .line 39
    iget-object p0, p0, Lwvp;->a:Lxdw;

    .line 40
    .line 41
    invoke-virtual {p0, p1, v1}, Lxdw;->e(Ljava/lang/Object;I)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    :goto_0
    check-cast v0, Lwvp;

    .line 46
    .line 47
    iget-wide v2, v0, Lwvp;->b:J

    .line 48
    .line 49
    sub-int/2addr v1, p0

    .line 50
    int-to-long p0, v1

    .line 51
    add-long/2addr v2, p0

    .line 52
    iput-wide v2, v0, Lwvp;->b:J

    .line 53
    .line 54
    :cond_1
    return-void
.end method
