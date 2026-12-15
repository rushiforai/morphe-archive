.class public final Lwmb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Z

.field public final c:Z

.field public final d:Z


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 18
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lwmb;-><init>([B)V

    return-void
.end method

.method public synthetic constructor <init>([B)V
    .locals 0

    .line 1
    sget-object p1, Lwkc;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p1, "\n                    float sdRoundedBox(in vec2 p, in vec2 b, in vec4 r) {\n                        r.xy = (p.x > 0.0) ? r.xy : r.zw;\n                        r.x = (p.y > 0.0) ? r.x : r.y;\n                        vec2 q = abs(p) - b + r.x;\n                        return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;\n                    }\n                "

    .line 7
    .line 8
    iput-object p1, p0, Lwmb;->a:Ljava/lang/String;

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    iput-boolean p1, p0, Lwmb;->b:Z

    .line 12
    .line 13
    iput-boolean p1, p0, Lwmb;->c:Z

    .line 14
    .line 15
    iput-boolean p1, p0, Lwmb;->d:Z

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lwmb;->a:Ljava/lang/String;

    .line 2
    .line 3
    sget-object v0, Lwkc;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x1

    .line 14
    :goto_0
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Lwmb;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lwmb;

    .line 10
    .line 11
    iget-object p0, p0, Lwmb;->a:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v1, p1, Lwmb;->a:Ljava/lang/String;

    .line 14
    .line 15
    sget-object v3, Lwkc;->a:Ljava/lang/String;

    .line 16
    .line 17
    invoke-static {p0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-nez p0, :cond_1

    .line 22
    .line 23
    :cond_0
    move v0, v2

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    iget-boolean p0, p1, Lwmb;->b:Z

    .line 26
    .line 27
    iget-boolean p0, p1, Lwmb;->c:Z

    .line 28
    .line 29
    iget-boolean p0, p1, Lwmb;->d:Z

    .line 30
    .line 31
    :cond_2
    :goto_0
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    sget-object v0, Lwkc;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object p0, p0, Lwmb;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    mul-int/lit8 p0, p0, 0x1f

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-static {v0}, La;->i(Z)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    add-int/2addr p0, v1

    .line 17
    mul-int/lit8 p0, p0, 0x1f

    .line 18
    .line 19
    invoke-static {v0}, La;->i(Z)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    add-int/2addr p0, v1

    .line 24
    mul-int/lit8 p0, p0, 0x1f

    .line 25
    .line 26
    invoke-static {v0}, La;->i(Z)I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    add-int/2addr p0, v0

    .line 31
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Lwmb;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {p0}, Lwkc;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "VariantSelection(loaderBoxVariant="

    .line 8
    .line 9
    const-string v1, ", useSmoothForPanel=false, useSmoothForBorderLight=false, useSmoothForBorderLight2=false)"

    .line 10
    .line 11
    invoke-static {p0, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method
