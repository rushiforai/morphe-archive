.class final Lwuo;
.super Lwvv;
.source "PG"


# instance fields
.field final synthetic a:Lwup;


# direct methods
.method public constructor <init>(Lwup;Lwus;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwuo;->a:Lwup;

    .line 5
    .line 6
    invoke-direct {p0, p2}, Lwvv;-><init>(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lwuo;->a:Lwup;

    .line 2
    .line 3
    invoke-interface {p1}, Lwus;->g()Lwus;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iget-object p0, p0, Lwup;->a:Lwus;

    .line 8
    .line 9
    if-ne p1, p0, :cond_0

    .line 10
    .line 11
    const/4 p1, 0x0

    .line 12
    :cond_0
    return-object p1
.end method
