.class public final Laaqj;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laaqm;)V
    .locals 1

    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object v0, p1, Laaqm;->a:Ljava/lang/Object;

    iput-object v0, p0, Laaqj;->a:Ljava/lang/Object;

    iget-object p1, p1, Laaqm;->b:Ljava/lang/Object;

    iput-object p1, p0, Laaqj;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/Map;Leuh;)V
    .locals 0

    .line 20
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laaqj;->a:Ljava/lang/Object;

    iput-object p2, p0, Laaqj;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([Ladco;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laaqj;->a:Ljava/lang/Object;

    .line 5
    .line 6
    move-object v0, p1

    .line 7
    check-cast v0, [Ladco;

    .line 8
    .line 9
    array-length p1, p1

    .line 10
    sget-object v0, Ladbh;->a:Ladbh;

    .line 11
    .line 12
    new-instance v1, Ladbe;

    .line 13
    .line 14
    invoke-direct {v1, p1, v0}, Ladbe;-><init>(ILacyz;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Laaqj;->b:Ljava/lang/Object;

    .line 18
    .line 19
    return-void
.end method
