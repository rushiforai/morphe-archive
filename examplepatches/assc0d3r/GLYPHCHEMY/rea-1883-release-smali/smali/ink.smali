.class public final Link;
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
    iput-object p1, p0, Link;->a:Labug;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lyve;
    .locals 1

    .line 1
    new-instance v0, Lyuv;

    .line 2
    .line 3
    iget-object p0, p0, Link;->a:Labug;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lyuv;-><init>(Lactd;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Link;->a()Lyve;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
