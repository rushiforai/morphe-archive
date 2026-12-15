.class public final Lrzx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lscx;


# instance fields
.field private a:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lrzx;->a:I

    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final hasNext()Z
    .locals 0

    .line 1
    iget p0, p0, Lrzx;->a:I

    .line 2
    .line 3
    if-gtz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final bridge synthetic next()Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lrzx;->a:I

    .line 2
    .line 3
    add-int/lit8 v0, v0, 0x1

    .line 4
    .line 5
    iput v0, p0, Lrzx;->a:I

    .line 6
    .line 7
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 8
    .line 9
    sget-object v4, Lzli;->a:Lzli;

    .line 10
    .line 11
    invoke-virtual {v4}, Laavp;->j()[B

    .line 12
    .line 13
    .line 14
    move-result-object v5

    .line 15
    const-class v3, Lzli;

    .line 16
    .line 17
    const/4 v6, 0x0

    .line 18
    const/4 v7, 0x0

    .line 19
    const-wide/16 v1, 0x0

    .line 20
    .line 21
    invoke-static/range {v0 .. v7}, Lscw;->a(Lj$/time/Instant;JLjava/lang/Class;Laayi;[BLrdp;Ljava/lang/String;)Lscw;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method
