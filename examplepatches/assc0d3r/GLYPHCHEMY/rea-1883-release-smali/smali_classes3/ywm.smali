.class public final Lywm;
.super Lzwz;
.source "PG"


# instance fields
.field private final a:Lacdg;


# direct methods
.method public constructor <init>(Lacdg;)V
    .locals 1

    .line 1
    const-string v0, "error"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-direct {p0, v0}, Lzwz;-><init>([B)V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lywm;->a:Lacdg;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final b(Lzwz;Lacca;)V
    .locals 1

    .line 1
    const-string v0, "listener"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "headers"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p2, Lacca;

    .line 12
    .line 13
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lywm;->a:Lacdg;

    .line 17
    .line 18
    invoke-virtual {p1, p0, p2}, Lzwz;->a(Lacdg;Lacca;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method
