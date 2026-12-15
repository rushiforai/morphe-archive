.class public abstract Lacop;
.super Lacrs;
.source "PG"


# direct methods
.method public constructor <init>(Labza;Labyz;)V
    .locals 1

    .line 1
    const-string v0, "channel"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "callOptions"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p1, p2}, Lacrs;-><init>(Labza;Labyz;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
