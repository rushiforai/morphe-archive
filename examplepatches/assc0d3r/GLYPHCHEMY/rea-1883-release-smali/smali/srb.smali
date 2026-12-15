.class public final Lsrb;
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
    iput-object p1, p0, Lsrb;->a:Labug;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lsra;
    .locals 2

    .line 1
    iget-object p0, p0, Lsrb;->a:Labug;

    .line 2
    .line 3
    invoke-static {}, Lnqj;->c()Lycf;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast p0, Labue;

    .line 8
    .line 9
    invoke-virtual {p0}, Labue;->a()Ljava/util/Map;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    new-instance v1, Lsra;

    .line 14
    .line 15
    invoke-direct {v1, v0, p0}, Lsra;-><init>(Ljava/util/concurrent/Executor;Ljava/util/Map;)V

    .line 16
    .line 17
    .line 18
    return-object v1
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lsrb;->a()Lsra;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
