.class final Lxga;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field final synthetic a:Lxgb;


# direct methods
.method public constructor <init>(Lxgb;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lxga;->a:Lxgb;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 3

    .line 1
    iget-object p0, p0, Lxga;->a:Lxgb;

    .line 2
    .line 3
    iget-object v0, p0, Lxgb;->b:Lxyw;

    .line 4
    .line 5
    iget v1, v0, Lxyw;->d:I

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    sget-object p0, Lxft;->a:Lxft;

    .line 10
    .line 11
    goto :goto_1

    .line 12
    :cond_0
    iget p0, p0, Lxgb;->c:I

    .line 13
    .line 14
    const/16 v2, 0x20

    .line 15
    .line 16
    if-gt v1, v2, :cond_1

    .line 17
    .line 18
    new-instance v1, Lxgs;

    .line 19
    .line 20
    invoke-direct {v1, v0, p0}, Lxgs;-><init>(Lxyw;I)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const/16 v2, 0x40

    .line 25
    .line 26
    if-gt v1, v2, :cond_2

    .line 27
    .line 28
    new-instance v1, Lxgt;

    .line 29
    .line 30
    invoke-direct {v1, v0, p0}, Lxgt;-><init>(Lxyw;I)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_2
    new-instance v1, Lxgr;

    .line 35
    .line 36
    invoke-direct {v1, v0, p0}, Lxgr;-><init>(Lxyw;I)V

    .line 37
    .line 38
    .line 39
    :goto_0
    move-object p0, v1

    .line 40
    :goto_1
    return-object p0
.end method
