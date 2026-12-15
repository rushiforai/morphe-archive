.class public final Lnic;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Iterable;


# instance fields
.field final synthetic a:Lbar;


# direct methods
.method public constructor <init>(Lbar;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnic;->a:Lbar;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final iterator()Ljava/util/Iterator;
    .locals 2

    .line 1
    iget-object v0, p0, Lnic;->a:Lbar;

    .line 2
    .line 3
    new-instance v1, Lnib;

    .line 4
    .line 5
    invoke-direct {v1, p0, v0}, Lnib;-><init>(Lnic;Lbar;)V

    .line 6
    .line 7
    .line 8
    return-object v1
.end method
