.class public final Lrfi;
.super Lrfh;
.source "PG"


# direct methods
.method public constructor <init>(Lwrk;Lrfk;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, p1, p2, v0}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public static a(Lomh;)Lrfi;
    .locals 3

    .line 1
    sget-object v0, Lrfk;->a:Lrfk;

    .line 2
    .line 3
    new-instance v1, Lrfi;

    .line 4
    .line 5
    new-instance v2, Lwrt;

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    invoke-direct {v2, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    invoke-direct {v1, v2, v0}, Lrfi;-><init>(Lwrk;Lrfk;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1}, Lrfh;->j()V

    .line 17
    .line 18
    .line 19
    return-object v1
.end method


# virtual methods
.method public final bridge synthetic b(Ljava/lang/String;)Ljava/lang/Object;
    .locals 0

    .line 1
    return-object p1
.end method

.method public final bridge synthetic c(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Laakf;->k(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final synthetic d(Ljava/lang/Object;Lxaf;)Z
    .locals 0

    .line 1
    check-cast p1, Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p2, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
