.class public final synthetic Liwc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lzxw;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lote;


# direct methods
.method public synthetic constructor <init>(Lote;I)V
    .locals 0

    .line 1
    iput p2, p0, Liwc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liwc;->a:Lote;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 1

    .line 1
    iget v0, p0, Liwc;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Liwc;->a:Lote;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lote;->a(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-interface {p0, p1}, Lote;->a(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-void
.end method
