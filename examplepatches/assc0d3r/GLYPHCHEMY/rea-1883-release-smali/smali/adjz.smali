.class public final Ladjz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacwc;


# instance fields
.field public final a:Ljava/lang/Throwable;

.field private final synthetic b:Lacwc;


# direct methods
.method public constructor <init>(Ljava/lang/Throwable;Lacwc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Ladjz;->b:Lacwc;

    .line 5
    .line 6
    iput-object p1, p0, Ladjz;->a:Ljava/lang/Throwable;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladjz;->b:Lacwc;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final get(Lacwb;)Lacwa;
    .locals 0

    .line 1
    iget-object p0, p0, Ladjz;->b:Lacwc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final minusKey(Lacwb;)Lacwc;
    .locals 0

    .line 1
    iget-object p0, p0, Ladjz;->b:Lacwc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lacwc;->minusKey(Lacwb;)Lacwc;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final plus(Lacwc;)Lacwc;
    .locals 0

    .line 1
    iget-object p0, p0, Ladjz;->b:Lacwc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
