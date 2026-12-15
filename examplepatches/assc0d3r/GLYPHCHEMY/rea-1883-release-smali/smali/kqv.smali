.class public final Lkqv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmo;


# instance fields
.field private final a:Loki;


# direct methods
.method public constructor <init>(Loki;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkqv;->a:Loki;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a()Lsmn;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final hv(Landroid/content/Context;Z)Lsmm;
    .locals 2

    .line 1
    new-instance v0, Lkof;

    .line 2
    .line 3
    new-instance v1, Lkny;

    .line 4
    .line 5
    iget-object p0, p0, Lkqv;->a:Loki;

    .line 6
    .line 7
    invoke-direct {v1, p0}, Lkny;-><init>(Loki;)V

    .line 8
    .line 9
    .line 10
    invoke-direct {v0, p1, v1, p2}, Lkof;-><init>(Landroid/content/Context;Lkny;Z)V

    .line 11
    .line 12
    .line 13
    return-object v0
.end method
