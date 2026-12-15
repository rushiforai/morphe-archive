.class public final synthetic Lj$/util/stream/z1;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/util/function/Supplier;


# instance fields
.field public final synthetic a:B

.field public final synthetic b:Lj$/util/stream/f2;


# direct methods
.method public synthetic constructor <init>(Lj$/util/stream/f2;B)V
    .locals 0

    .line 1
    iput-byte p2, p0, Lj$/util/stream/z1;->a:B

    .line 2
    .line 3
    iput-object p1, p0, Lj$/util/stream/z1;->b:Lj$/util/stream/f2;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/util/stream/z1;->a:B

    .line 2
    .line 3
    iget-object p0, p0, Lj$/util/stream/z1;->b:Lj$/util/stream/f2;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lj$/util/stream/d2;

    .line 8
    .line 9
    invoke-direct {v0, p0}, Lj$/util/stream/e2;-><init>(Lj$/util/stream/f2;)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    new-instance v0, Lj$/util/stream/c2;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lj$/util/stream/e2;-><init>(Lj$/util/stream/f2;)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-object v0
.end method
