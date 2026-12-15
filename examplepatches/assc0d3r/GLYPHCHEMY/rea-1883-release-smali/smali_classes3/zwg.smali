.class final Lzwg;
.super Lzwj;
.source "PG"


# instance fields
.field final synthetic a:Lzwh;


# direct methods
.method public constructor <init>(Lzwh;III)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lzwg;->a:Lzwh;

    .line 5
    .line 6
    invoke-direct {p0, p2, p3, p4}, Lzwj;-><init>(III)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final release()V
    .locals 1

    .line 1
    invoke-super {p0}, Lzwj;->release()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lzwg;->a:Lzwh;

    .line 5
    .line 6
    invoke-virtual {v0, p0}, Lzwh;->b(Lzwg;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final release(Lcom/google/mediapipe/framework/GlSyncToken;)V
    .locals 0

    .line 10
    invoke-super {p0, p1}, Lzwj;->release(Lcom/google/mediapipe/framework/GlSyncToken;)V

    iget-object p1, p0, Lzwg;->a:Lzwh;

    .line 11
    invoke-virtual {p1, p0}, Lzwh;->b(Lzwg;)V

    return-void
.end method
