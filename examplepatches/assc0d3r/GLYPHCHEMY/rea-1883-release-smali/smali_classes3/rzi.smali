.class public final synthetic Lrzi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrzc;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lrzi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lrdg;Lscn;Lryj;)Lryu;
    .locals 0

    .line 1
    iget p0, p0, Lrzi;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Lryk;

    .line 6
    .line 7
    invoke-direct {p0, p1, p2, p3}, Lryk;-><init>(Lrdg;Lscn;Lryj;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    new-instance p0, Lryk;

    .line 12
    .line 13
    invoke-direct {p0, p1, p2, p3}, Lryk;-><init>(Lrdg;Lscn;Lryj;)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-object p0
.end method
