.class public final Luzd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final a:Labug;

.field private final b:Labug;


# direct methods
.method public constructor <init>(Labug;Labug;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luzd;->a:Labug;

    .line 5
    .line 6
    iput-object p2, p0, Luzd;->b:Labug;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Luci;
    .locals 2

    .line 1
    new-instance v0, Labuh;

    .line 2
    .line 3
    iget-object v1, p0, Luzd;->a:Labug;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, v1}, Labuh;-><init>(Labug;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Luzd;->b:Labug;

    .line 12
    .line 13
    new-instance v1, Luci;

    .line 14
    .line 15
    invoke-direct {v1, v0, p0}, Luci;-><init>(Lactd;Lactd;)V

    .line 16
    .line 17
    .line 18
    return-object v1
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Luzd;->a()Luci;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
