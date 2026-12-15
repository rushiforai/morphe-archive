.class public final synthetic Lugb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyqk;


# instance fields
.field public final synthetic a:Lugi;

.field public final synthetic b:[B

.field public final synthetic c:[B


# direct methods
.method public synthetic constructor <init>(Lugi;[B[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lugb;->a:Lugi;

    .line 5
    .line 6
    iput-object p2, p0, Lugb;->b:[B

    .line 7
    .line 8
    iput-object p3, p0, Lugb;->c:[B

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 9

    .line 1
    iget-object v2, p0, Lugb;->b:[B

    .line 2
    .line 3
    iget-object v0, p0, Lugb;->a:Lugi;

    .line 4
    .line 5
    iget-object v8, v0, Lugi;->l:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v3, p0, Lugb;->c:[B

    .line 8
    .line 9
    monitor-enter v8

    .line 10
    :try_start_0
    iget-object v1, v0, Lugi;->i:Lufs;

    .line 11
    .line 12
    iget-object v7, v0, Lugi;->q:Lxxl;

    .line 13
    .line 14
    iget-wide v4, v0, Lugi;->k:J

    .line 15
    .line 16
    iget-object v6, v0, Lugi;->m:[B

    .line 17
    .line 18
    iget-object p0, v1, Lufs;->e:Lyum;

    .line 19
    .line 20
    new-instance v0, Lufq;

    .line 21
    .line 22
    invoke-direct/range {v0 .. v7}, Lufq;-><init>(Lufs;[B[BJ[BLxxl;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, v0}, Lyum;->d(Lyqk;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lcom/google/android/libraries/micore/learning/training/util/StatusOr;

    .line 30
    .line 31
    monitor-exit v8

    .line 32
    return-object p0

    .line 33
    :goto_0
    monitor-exit v8
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    throw p0

    .line 35
    :catchall_0
    move-exception v0

    .line 36
    move-object p0, v0

    .line 37
    goto :goto_0
.end method
