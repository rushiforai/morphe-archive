.class public final Ladfj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacwa;
.implements Lacwb;


# static fields
.field public static final a:Ladfj;

.field public static final b:Ladfj;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ladfj;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Ladfj;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ladfj;->b:Ladfj;

    .line 8
    .line 9
    new-instance v0, Ladfj;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, v1}, Ladfj;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Ladfj;->a:Ladfj;

    .line 16
    .line 17
    return-void
.end method

.method private constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ladfj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Ladfj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {p2, p1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-interface {p2, p1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final get(Lacwb;)Lacwa;
    .locals 1

    .line 1
    iget v0, p0, Ladfj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lzws;->E(Lacwa;Lacwb;)Lacwa;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0, p1}, Lzws;->E(Lacwa;Lacwb;)Lacwa;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final getKey()Lacwb;
    .locals 1

    .line 1
    iget v0, p0, Ladfj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Ladfj;->b:Ladfj;

    .line 6
    .line 7
    :cond_0
    return-object p0
.end method

.method public final minusKey(Lacwb;)Lacwc;
    .locals 1

    .line 1
    iget v0, p0, Ladfj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lzws;->F(Lacwa;Lacwb;)Lacwc;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0, p1}, Lzws;->F(Lacwa;Lacwb;)Lacwc;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final plus(Lacwc;)Lacwc;
    .locals 1

    .line 1
    iget v0, p0, Ladfj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0, p1}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method
