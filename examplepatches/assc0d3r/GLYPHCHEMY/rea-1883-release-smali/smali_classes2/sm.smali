.class public final Lsm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labug;


# instance fields
.field private final a:Laxn;


# direct methods
.method public constructor <init>(Laxn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsm;->a:Laxn;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lsm;->a:Laxn;

    .line 2
    .line 3
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Lagb;

    .line 6
    .line 7
    iget-object p0, p0, Lagb;->c:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v0, Lrt;

    .line 10
    .line 11
    check-cast p0, Lalb;

    .line 12
    .line 13
    invoke-virtual {p0}, Lalb;->a()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-direct {v0, p0}, Lrt;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-object v0
.end method
