.class public final Lphl;
.super Lphm;
.source "PG"


# instance fields
.field private final a:Ljava/util/function/Function;

.field private final b:Ljava/util/function/Consumer;

.field private c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/util/function/Function;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lphm;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lphl;->a:Ljava/util/function/Function;

    .line 5
    .line 6
    iput-object p2, p0, Lphl;->b:Ljava/util/function/Consumer;

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-object p1, p0, Lphl;->c:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lwyx;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lphl;->a:Ljava/util/function/Function;

    .line 8
    .line 9
    invoke-static {v0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iget-object v0, p0, Lphl;->c:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-static {p1, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    iput-object p1, p0, Lphl;->c:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object p0, p0, Lphl;->b:Ljava/util/function/Consumer;

    .line 24
    .line 25
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method protected final c()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lphl;->c:Ljava/lang/Object;

    .line 3
    .line 4
    return-void
.end method
