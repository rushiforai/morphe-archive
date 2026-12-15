.class public final Ldpc;
.super Ldop;
.source "PG"


# static fields
.field public static final b:Ldox;


# instance fields
.field private final c:Ldpb;

.field private final d:Ljava/lang/Integer;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ldox;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Ldox;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Ldpc;->b:Ldox;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ldpb;Ljava/lang/Integer;)V
    .locals 1

    .line 1
    sget-object v0, Ldoq;->t:Ldoq;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Ldop;-><init>(Ldoq;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldpc;->c:Ldpb;

    .line 7
    .line 8
    iput-object p2, p0, Ldpc;->d:Ljava/lang/Integer;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    const-string v0, "bundle"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ldpc;->c:Ldpb;

    .line 7
    .line 8
    const-string v1, "surface"

    .line 9
    .line 10
    iget-object v0, v0, Ldpb;->e:Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Ldpc;->d:Ljava/lang/Integer;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    const-string v0, "limit"

    .line 24
    .line 25
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Ldpc;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ldpc;

    .line 10
    .line 11
    iget-object v1, p0, Ldpc;->c:Ldpb;

    .line 12
    .line 13
    iget-object v3, p1, Ldpc;->c:Ldpb;

    .line 14
    .line 15
    if-ne v1, v3, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Ldpc;->d:Ljava/lang/Integer;

    .line 18
    .line 19
    iget-object p1, p1, Ldpc;->d:Ljava/lang/Integer;

    .line 20
    .line 21
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_1

    .line 26
    .line 27
    :cond_0
    move v0, v2

    .line 28
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 1

    .line 1
    iget-object v0, p0, Ldpc;->c:Ldpb;

    .line 2
    .line 3
    invoke-virtual {v0}, Ldpb;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object p0, p0, Ldpc;->d:Ljava/lang/Integer;

    .line 10
    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    :goto_0
    add-int/2addr v0, p0

    .line 20
    return v0
.end method
