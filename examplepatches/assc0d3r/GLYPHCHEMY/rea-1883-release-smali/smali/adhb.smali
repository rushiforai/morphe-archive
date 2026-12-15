.class final Ladhb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhd;


# instance fields
.field public final a:Lacxs;

.field public final b:Lacxw;

.field private final c:Ladhd;


# direct methods
.method public constructor <init>(Ladhd;Lacxs;Lacxw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladhb;->c:Ladhd;

    .line 5
    .line 6
    iput-object p2, p0, Ladhb;->a:Lacxs;

    .line 7
    .line 8
    iput-object p3, p0, Ladhb;->b:Lacxw;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lacyx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Ladke;->a:Ladme;

    .line 7
    .line 8
    iput-object v1, v0, Lacyx;->a:Ljava/lang/Object;

    .line 9
    .line 10
    new-instance v1, Ladha;

    .line 11
    .line 12
    invoke-direct {v1, p0, v0, p1}, Ladha;-><init>(Ladhb;Lacyx;Ladhe;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Ladhb;->c:Ladhd;

    .line 16
    .line 17
    invoke-interface {p0, v1, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    sget-object p1, Lacwf;->a:Lacwf;

    .line 22
    .line 23
    if-eq p0, p1, :cond_0

    .line 24
    .line 25
    sget-object p0, Lactx;->a:Lactx;

    .line 26
    .line 27
    :cond_0
    return-object p0
.end method
