.class public final Lqjb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lqic;

.field public final b:[Ljava/lang/Object;

.field public final c:Lqjc;

.field public final d:Lqhx;


# direct methods
.method public constructor <init>(Lqic;Lqii;JJ[Ljava/lang/Object;Lqhx;)V
    .locals 6

    .line 32
    new-instance v0, Lqjc;

    move-object v1, p2

    move-wide v2, p3

    move-wide v4, p5

    invoke-direct/range {v0 .. v5}, Lqjc;-><init>(Lqii;JJ)V

    invoke-direct {p0, p1, v0, p7, p8}, Lqjb;-><init>(Lqic;Lqjc;[Ljava/lang/Object;Lqhx;)V

    return-void
.end method

.method public constructor <init>(Lqic;Lqjc;[Ljava/lang/Object;Lqhx;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqjb;->a:Lqic;

    .line 5
    .line 6
    iput-object p2, p0, Lqjb;->c:Lqjc;

    .line 7
    .line 8
    iput-object p4, p0, Lqjb;->d:Lqhx;

    .line 9
    .line 10
    sget-object p1, Lqjf;->a:Lxhg;

    .line 11
    .line 12
    array-length p1, p3

    .line 13
    new-array p2, p1, [Ljava/lang/Object;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    :goto_0
    if-ge v0, p1, :cond_0

    .line 17
    .line 18
    aget-object v1, p3, v0

    .line 19
    .line 20
    invoke-interface {p4, v1}, Lqhx;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    aput-object v1, p2, v0

    .line 25
    .line 26
    add-int/lit8 v0, v0, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iput-object p2, p0, Lqjb;->b:[Ljava/lang/Object;

    .line 30
    .line 31
    return-void
.end method
