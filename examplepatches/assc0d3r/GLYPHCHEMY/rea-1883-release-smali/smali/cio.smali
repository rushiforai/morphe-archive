.class public final Lcio;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacwa;


# static fields
.field public static final a:Lcin;


# instance fields
.field public final b:Lacvy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lcin;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lcio;->a:Lcin;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lacvy;)V
    .locals 1

    .line 1
    const-string v0, "transactionDispatcher"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lcio;->b:Lacvy;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-interface {p2, p1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final get(Lacwb;)Lacwa;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lzws;->E(Lacwa;Lacwb;)Lacwa;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final getKey()Lacwb;
    .locals 0

    .line 1
    sget-object p0, Lcio;->a:Lcin;

    .line 2
    .line 3
    return-object p0
.end method

.method public final minusKey(Lacwb;)Lacwc;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lzws;->F(Lacwa;Lacwb;)Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final plus(Lacwc;)Lacwc;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
