.class public final Lvax;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;


# direct methods
.method public constructor <init>(Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvax;->a:Labug;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lwrk;
    .locals 2

    .line 1
    iget-object p0, p0, Lvax;->a:Labug;

    .line 2
    .line 3
    check-cast p0, Labuc;

    .line 4
    .line 5
    iget-object p0, p0, Labuc;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lwrk;

    .line 8
    .line 9
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    new-instance v0, Luwp;

    .line 19
    .line 20
    const/4 v1, 0x2

    .line 21
    invoke-direct {v0, p0, v1}, Luwp;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    sget-object p0, Lwpr;->a:Lwpr;

    .line 30
    .line 31
    :goto_0
    return-object p0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lvax;->a()Lwrk;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
