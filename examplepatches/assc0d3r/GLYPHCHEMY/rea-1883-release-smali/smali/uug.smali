.class public final Luug;
.super Luuj;
.source "PG"


# instance fields
.field public final a:Lwsj;

.field private final b:Lwsj;


# direct methods
.method public constructor <init>(J)V
    .locals 4

    .line 1
    invoke-direct {p0}, Luuj;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, -0x64

    .line 5
    .line 6
    cmp-long v0, p1, v0

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-lez v0, :cond_0

    .line 10
    .line 11
    const-wide/16 v2, 0x64

    .line 12
    .line 13
    cmp-long v0, p1, v2

    .line 14
    .line 15
    if-gez v0, :cond_0

    .line 16
    .line 17
    new-instance v0, Luue;

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    invoke-direct {v0, p1, p2, v2}, Luue;-><init>(JI)V

    .line 21
    .line 22
    .line 23
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iput-object v0, p0, Luug;->b:Lwsj;

    .line 28
    .line 29
    new-instance v0, Luue;

    .line 30
    .line 31
    invoke-direct {v0, p1, p2, v1}, Luue;-><init>(JI)V

    .line 32
    .line 33
    .line 34
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iput-object p1, p0, Luug;->a:Lwsj;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    new-instance v0, Luuf;

    .line 42
    .line 43
    invoke-direct {v0, p1, p2, v1}, Luuf;-><init>(JI)V

    .line 44
    .line 45
    .line 46
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    iput-object p1, p0, Luug;->a:Lwsj;

    .line 51
    .line 52
    new-instance p1, Lpvb;

    .line 53
    .line 54
    const/16 p2, 0x12

    .line 55
    .line 56
    invoke-direct {p1, p0, p2}, Lpvb;-><init>(Ljava/lang/Object;I)V

    .line 57
    .line 58
    .line 59
    invoke-static {p1}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    iput-object p1, p0, Luug;->b:Lwsj;

    .line 64
    .line 65
    :goto_0
    return-void
.end method


# virtual methods
.method public final bridge synthetic a()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Luug;->b:Lwsj;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Long;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Luug;->a:Lwsj;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/String;

    .line 8
    .line 9
    return-object p0
.end method
