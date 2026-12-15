.class public final Leeg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwf;


# instance fields
.field private final b:Ldwf;


# direct methods
.method public constructor <init>(Ldwf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leeg;->b:Ldwf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/security/MessageDigest;)V
    .locals 0

    .line 1
    iget-object p0, p0, Leeg;->b:Ldwf;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ldwf;->a(Ljava/security/MessageDigest;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Landroid/content/Context;Ldyk;II)Ldyk;
    .locals 5

    .line 1
    invoke-interface {p2}, Ldyk;->c()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Leed;

    .line 6
    .line 7
    invoke-static {p1}, Ldtn;->b(Landroid/content/Context;)Ldtn;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    iget-object v1, v1, Ldtn;->a:Ldys;

    .line 12
    .line 13
    invoke-virtual {v0}, Leed;->a()Landroid/graphics/Bitmap;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    new-instance v3, Ledc;

    .line 18
    .line 19
    const/4 v4, 0x1

    .line 20
    invoke-direct {v3, v2, v1, v4}, Ledc;-><init>(Landroid/graphics/Bitmap;Ldys;I)V

    .line 21
    .line 22
    .line 23
    iget-object p0, p0, Leeg;->b:Ldwf;

    .line 24
    .line 25
    invoke-interface {p0, p1, v3, p3, p4}, Ldwf;->b(Landroid/content/Context;Ldyk;II)Ldyk;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    invoke-virtual {v3, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result p3

    .line 33
    if-nez p3, :cond_0

    .line 34
    .line 35
    invoke-interface {v3}, Ldyk;->e()V

    .line 36
    .line 37
    .line 38
    :cond_0
    invoke-interface {p1}, Ldyk;->c()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Landroid/graphics/Bitmap;

    .line 43
    .line 44
    iget-object p3, v0, Leed;->a:Leec;

    .line 45
    .line 46
    iget-object p3, p3, Leec;->a:Leei;

    .line 47
    .line 48
    invoke-virtual {p3, p0, p1}, Leei;->e(Ldwf;Landroid/graphics/Bitmap;)V

    .line 49
    .line 50
    .line 51
    return-object p2
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Leeg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Leeg;

    .line 6
    .line 7
    iget-object p0, p0, Leeg;->b:Ldwf;

    .line 8
    .line 9
    iget-object p1, p1, Leeg;->b:Ldwf;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Leeg;->b:Ldwf;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
