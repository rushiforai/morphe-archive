.class public final Lcmy;
.super Ljava/lang/Object;
.source "PG"


# annotations
.annotation runtime Ljava/lang/Deprecated;
.end annotation


# instance fields
.field public final a:Lcmp;

.field public final b:I

.field public final c:I


# direct methods
.method public constructor <init>(IILjava/util/Map;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-interface {p3}, Ljava/util/Map;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x1

    .line 9
    xor-int/2addr v0, v1

    .line 10
    invoke-static {v0}, Lbou;->g(Z)V

    .line 11
    .line 12
    .line 13
    if-le p1, p2, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    :cond_0
    invoke-static {v1}, Lbou;->g(Z)V

    .line 17
    .line 18
    .line 19
    iput p1, p0, Lcmy;->b:I

    .line 20
    .line 21
    iput p2, p0, Lcmy;->c:I

    .line 22
    .line 23
    new-instance p1, Lcmp;

    .line 24
    .line 25
    invoke-direct {p1, p3}, Lcmp;-><init>(Ljava/util/Map;)V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Lcmy;->a:Lcmp;

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 2
    .line 3
    iget v1, p0, Lcmy;->b:I

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x3

    .line 10
    new-array v2, v2, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput-object v1, v2, v3

    .line 14
    .line 15
    iget v1, p0, Lcmy;->c:I

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const/4 v3, 0x1

    .line 22
    aput-object v1, v2, v3

    .line 23
    .line 24
    iget-object p0, p0, Lcmy;->a:Lcmp;

    .line 25
    .line 26
    const/4 v1, 0x2

    .line 27
    aput-object p0, v2, v1

    .line 28
    .line 29
    const-string p0, "TextLink{start=%s, end=%s, entityScores=%s}"

    .line 30
    .line 31
    invoke-static {v0, p0, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method
