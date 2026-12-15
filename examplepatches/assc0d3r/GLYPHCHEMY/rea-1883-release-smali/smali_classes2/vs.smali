.class public final Lvs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Latj;


# instance fields
.field private final a:Lth;

.field private final b:Lva;


# direct methods
.method public constructor <init>(Lth;Lva;)V
    .locals 1

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lvs;->a:Lth;

    .line 10
    .line 11
    iput-object p2, p0, Lvs;->b:Lva;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a()Lvu;
    .locals 3

    .line 1
    new-instance v0, Lvu;

    .line 2
    .line 3
    new-instance v1, Lvt;

    .line 4
    .line 5
    invoke-direct {v1}, Lvt;-><init>()V

    .line 6
    .line 7
    .line 8
    iget-object v2, p0, Lvs;->a:Lth;

    .line 9
    .line 10
    iget-object p0, p0, Lvs;->b:Lva;

    .line 11
    .line 12
    invoke-direct {v0, v2, v1, p0}, Lvu;-><init>(Lth;Lvt;Lva;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public final synthetic b()Latk;
    .locals 0

    .line 1
    new-instance p0, Lvt;

    .line 2
    .line 3
    invoke-direct {p0}, Lvt;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final bridge synthetic d()Larz;
    .locals 0

    .line 1
    invoke-static {}, Larz;->a()Larz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
