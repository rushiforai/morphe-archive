.class public final Lvqz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lvlt;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Lvqz;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lvqz;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lvqz;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lvrb;Lvqp;I)V
    .locals 0

    .line 14
    iput p3, p0, Lvqz;->$cid:I

    iput-object p2, p0, Lvqz;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lvqz;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    iget v0, p0, Lvqz;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    instance-of v0, p1, Ljava/util/concurrent/CancellationException;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    const-string v0, "ExpressiveStickerClient"

    .line 10
    .line 11
    const-string v1, "ListStickerPacks failed."

    .line 12
    .line 13
    invoke-static {v0, v1, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 14
    .line 15
    .line 16
    iget-object p1, p0, Lvqz;->a:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object p0, p0, Lvqz;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p1, Lvlt;

    .line 21
    .line 22
    iget-object p1, p1, Lvlt;->e:Lvlw;

    .line 23
    .line 24
    iput-object p0, p1, Lvlw;->c:Ljava/lang/Object;

    .line 25
    .line 26
    const/4 p0, 0x5

    .line 27
    invoke-virtual {p1, p0}, Lvlw;->a(I)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const-string v0, "NetworkCallerGrpc"

    .line 32
    .line 33
    const-string v1, "Failed to get survey startup config."

    .line 34
    .line 35
    invoke-static {v0, v1, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 36
    .line 37
    .line 38
    sget-object p1, Lvqo;->a:Lvqo;

    .line 39
    .line 40
    const/4 v0, 0x0

    .line 41
    iput-boolean v0, p1, Lvqo;->b:Z

    .line 42
    .line 43
    iget-object p1, p0, Lvqz;->b:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p1, Lvrb;

    .line 46
    .line 47
    invoke-virtual {p1}, Lvrb;->e()V

    .line 48
    .line 49
    .line 50
    iget-object p0, p0, Lvqz;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lvqp;

    .line 53
    .line 54
    invoke-virtual {p1, p0}, Lvrb;->h(Lvqp;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    :goto_0
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget v0, p0, Lvqz;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lzvq;

    .line 6
    .line 7
    const-string p1, "ExpressiveStickerClient"

    .line 8
    .line 9
    const-string v0, "ListStickerPacks succeeded."

    .line 10
    .line 11
    invoke-static {p1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Lvqz;->b:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object p0, p0, Lvqz;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lvlt;

    .line 19
    .line 20
    iget-object p0, p0, Lvlt;->e:Lvlw;

    .line 21
    .line 22
    iput-object p1, p0, Lvlw;->c:Ljava/lang/Object;

    .line 23
    .line 24
    const/4 p1, 0x4

    .line 25
    invoke-virtual {p0, p1}, Lvlw;->a(I)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    check-cast p1, Labuq;

    .line 30
    .line 31
    sget-object v0, Lvqo;->a:Lvqo;

    .line 32
    .line 33
    iget-object p1, p1, Labuq;->b:Labuv;

    .line 34
    .line 35
    if-nez p1, :cond_1

    .line 36
    .line 37
    sget-object p1, Labuv;->a:Labuv;

    .line 38
    .line 39
    :cond_1
    iget-boolean p1, p1, Labuv;->b:Z

    .line 40
    .line 41
    iput-boolean p1, v0, Lvqo;->b:Z

    .line 42
    .line 43
    iget-object p1, p0, Lvqz;->b:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p1, Lvrb;

    .line 46
    .line 47
    invoke-virtual {p1}, Lvrb;->e()V

    .line 48
    .line 49
    .line 50
    iget-object p0, p0, Lvqz;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Lvqp;

    .line 53
    .line 54
    invoke-virtual {p1, p0}, Lvrb;->h(Lvqp;)V

    .line 55
    .line 56
    .line 57
    :goto_0
    return-void
.end method
