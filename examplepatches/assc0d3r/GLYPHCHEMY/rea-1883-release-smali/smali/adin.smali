.class public final Ladin;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladjb;
.implements Ladhd;
.implements Ladkb;


# instance fields
.field private final synthetic a:Ladjb;

.field private final job:Ladds;


# direct methods
.method public constructor <init>(Ladjb;Ladds;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladin;->a:Ladjb;

    .line 5
    .line 6
    iput-object p2, p0, Ladin;->job:Ladds;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final c()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladin;->a:Ladjb;

    .line 2
    .line 3
    invoke-interface {p0}, Ladjb;->c()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final jR(Lacwc;II)Ladhd;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2, p3}, Ladje;->b(Ladjb;Lacwc;II)Ladhd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final jS(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladin;->a:Ladjb;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Ladjb;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
