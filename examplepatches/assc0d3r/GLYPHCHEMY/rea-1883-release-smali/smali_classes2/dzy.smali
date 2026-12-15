.class final Ldzy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwk;


# instance fields
.field private final a:[B

.field private final b:Ldzx;


# direct methods
.method public constructor <init>([BLdzx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldzy;->a:[B

    .line 5
    .line 6
    iput-object p2, p0, Ldzy;->b:Ldzx;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 0

    .line 1
    iget-object p0, p0, Ldzy;->b:Ldzx;

    .line 2
    .line 3
    invoke-interface {p0}, Ldzx;->a()Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final d()V
    .locals 0

    .line 1
    return-void
.end method

.method public final eo()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lduk;Ldwj;)V
    .locals 0

    .line 1
    iget-object p1, p0, Ldzy;->b:Ldzx;

    .line 2
    .line 3
    iget-object p0, p0, Ldzy;->a:[B

    .line 4
    .line 5
    invoke-interface {p1, p0}, Ldzx;->b([B)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p2, p0}, Ldwj;->b(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
