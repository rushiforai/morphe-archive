.class public final Lvat;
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
    iput-object p1, p0, Lvat;->a:Labug;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lwob;
    .locals 0

    .line 1
    iget-object p0, p0, Lvat;->a:Labug;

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
    new-instance p0, Lwob;

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    return-object p0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lvat;->a()Lwob;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
