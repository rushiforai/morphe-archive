.class public final Lthx;
.super Labzz;
.source "PG"


# instance fields
.field final synthetic a:Lacca;


# direct methods
.method public constructor <init>(Lacca;Lzwz;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lthx;->a:Lacca;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Labzz;-><init>(Lzwz;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final b(Lzwz;Lacca;)V
    .locals 1

    .line 1
    const-string v0, "responseListener"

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
    iget-object v0, p0, Lthx;->a:Lacca;

    .line 12
    .line 13
    invoke-virtual {p2, v0}, Lacca;->e(Lacca;)V

    .line 14
    .line 15
    .line 16
    invoke-super {p0, p1, p2}, Labzz;->b(Lzwz;Lacca;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
