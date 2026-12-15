.class final Laecv;
.super Lorg/chromium/net/ExperimentalBidirectionalStream;
.source "PG"


# instance fields
.field public volatile a:J

.field public volatile b:Lj$/time/Duration;

.field private final c:Landroid/net/http/BidirectionalStream;

.field private final d:Laecz;

.field private final e:Ljava/lang/String;

.field private final f:Ljava/util/Collection;


# direct methods
.method public constructor <init>(Landroid/net/http/BidirectionalStream;Laecz;Ljava/lang/String;Ljava/util/Collection;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lorg/chromium/net/ExperimentalBidirectionalStream;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 5
    .line 6
    iput-object p2, p0, Laecv;->d:Laecz;

    .line 7
    .line 8
    iput-object p3, p0, Laecv;->e:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Laecv;->f:Ljava/util/Collection;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method final a(ILaedl;Lorg/chromium/net/CronetException;)V
    .locals 9

    .line 1
    invoke-static {}, Laedd;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 8
    .line 9
    invoke-static {v0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/net/http/BidirectionalStream;)Landroid/net/http/FinishedRequestTimings;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    :goto_0
    move-object v7, v0

    .line 16
    iget-object v2, p0, Laecv;->f:Ljava/util/Collection;

    .line 17
    .line 18
    iget-object v1, p0, Laecv;->e:Ljava/lang/String;

    .line 19
    .line 20
    iget-object v0, p0, Laecv;->d:Laecz;

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    iget-object v8, p0, Laecv;->b:Lj$/time/Duration;

    .line 24
    .line 25
    move v4, p1

    .line 26
    move-object v5, p2

    .line 27
    move-object v6, p3

    .line 28
    invoke-static/range {v0 .. v8}, Laedd;->a(Laecz;Ljava/lang/String;Ljava/util/Collection;Laefb;ILorg/chromium/net/UrlResponseInfo;Lorg/chromium/net/CronetException;Landroid/net/http/FinishedRequestTimings;Lj$/time/Duration;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final cancel()V
    .locals 0

    .line 1
    iget-object p0, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 2
    .line 3
    invoke-static {p0}, Labq$$ExternalSyntheticApiModelOutline7;->m$1(Landroid/net/http/BidirectionalStream;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final flush()V
    .locals 0

    .line 1
    iget-object p0, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 2
    .line 3
    invoke-static {p0}, Labq$$ExternalSyntheticApiModelOutline7;->m(Landroid/net/http/BidirectionalStream;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final isDone()Z
    .locals 0

    .line 1
    iget-object p0, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 2
    .line 3
    invoke-static {p0}, Labq$$ExternalSyntheticApiModelOutline7;->m(Landroid/net/http/BidirectionalStream;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final read(Ljava/nio/ByteBuffer;)V
    .locals 0

    .line 1
    iget-object p0, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 2
    .line 3
    invoke-static {p0, p1}, Labq$$ExternalSyntheticApiModelOutline7;->m(Landroid/net/http/BidirectionalStream;Ljava/nio/ByteBuffer;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final start()V
    .locals 2

    .line 1
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    iput-wide v0, p0, Laecv;->a:J

    .line 6
    .line 7
    iget-object p0, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 8
    .line 9
    invoke-static {p0}, Labq$$ExternalSyntheticApiModelOutline7;->m$2(Landroid/net/http/BidirectionalStream;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final write(Ljava/nio/ByteBuffer;Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Laecv;->c:Landroid/net/http/BidirectionalStream;

    .line 2
    .line 3
    invoke-static {p0, p1, p2}, Labq$$ExternalSyntheticApiModelOutline7;->m(Landroid/net/http/BidirectionalStream;Ljava/nio/ByteBuffer;Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
