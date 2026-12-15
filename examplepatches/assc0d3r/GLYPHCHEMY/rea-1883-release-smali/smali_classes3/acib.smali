.class public final Lacib;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:I

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lachy;II)V
    .locals 0

    .line 1
    iput p3, p0, Lacib;->$cid:I

    .line 2
    .line 3
    iput p2, p0, Lacib;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lacib;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lacid;II)V
    .locals 0

    .line 15
    iput p3, p0, Lacib;->$cid:I

    iput p2, p0, Lacib;->a:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lacib;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lacid;II[B)V
    .locals 0

    .line 16
    iput p3, p0, Lacib;->$cid:I

    iput p2, p0, Lacib;->a:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lacib;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Laefe;II)V
    .locals 0

    .line 14
    iput p3, p0, Lacib;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lacib;->b:Ljava/lang/Object;

    iput p2, p0, Lacib;->a:I

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 3

    .line 1
    iget v0, p0, Lacib;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    iget v1, p0, Lacib;->a:I

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-eq v0, v2, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lacib;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Laefe;

    .line 16
    .line 17
    invoke-virtual {p0, v1}, Laefe;->onStatus(I)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object p0, p0, Lacib;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lacid;

    .line 24
    .line 25
    iget-object p0, p0, Lacid;->f:Lachb;

    .line 26
    .line 27
    invoke-interface {p0, v1}, Lachb;->l(I)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_1
    iget v0, p0, Lacib;->a:I

    .line 32
    .line 33
    iget-object p0, p0, Lacib;->b:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Lachy;

    .line 36
    .line 37
    iget-object p0, p0, Lachy;->g:Lzwz;

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Lzwz;->f(I)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    iget v0, p0, Lacib;->a:I

    .line 44
    .line 45
    iget-object p0, p0, Lacib;->b:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lacid;

    .line 48
    .line 49
    iget-object p0, p0, Lacid;->f:Lachb;

    .line 50
    .line 51
    invoke-interface {p0, v0}, Lachb;->k(I)V

    .line 52
    .line 53
    .line 54
    :goto_0
    return-void
.end method
