.class public final Lcsn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lcsn;

.field public static final b:Lcsn;

.field public static final c:Lcsn;

.field public static final d:Lcsn;


# instance fields
.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lcsn;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lcsn;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lcsn;->a:Lcsn;

    .line 8
    .line 9
    new-instance v0, Lcsn;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v0, v1}, Lcsn;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lcsn;->b:Lcsn;

    .line 16
    .line 17
    new-instance v0, Lcsn;

    .line 18
    .line 19
    const/4 v1, 0x2

    .line 20
    invoke-direct {v0, v1}, Lcsn;-><init>(I)V

    .line 21
    .line 22
    .line 23
    sput-object v0, Lcsn;->c:Lcsn;

    .line 24
    .line 25
    new-instance v0, Lcsn;

    .line 26
    .line 27
    const/4 v1, 0x3

    .line 28
    invoke-direct {v0, v1}, Lcsn;-><init>(I)V

    .line 29
    .line 30
    .line 31
    sput-object v0, Lcsn;->d:Lcsn;

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lcsn;->e:I

    .line 5
    .line 6
    if-ltz p1, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x4

    .line 9
    if-ge p1, p0, :cond_0

    .line 10
    .line 11
    return-void

    .line 12
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 13
    .line 14
    const-string p1, "Failed requirement."

    .line 15
    .line 16
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lcsn;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lcsn;->e:I

    .line 10
    .line 11
    check-cast p1, Lcsn;

    .line 12
    .line 13
    iget p1, p1, Lcsn;->e:I

    .line 14
    .line 15
    if-eq p0, p1, :cond_1

    .line 16
    .line 17
    :cond_0
    move v0, v2

    .line 18
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget p0, p0, Lcsn;->e:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    iget p0, p0, Lcsn;->e:I

    .line 2
    .line 3
    if-eqz p0, :cond_3

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_2

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_1

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p0, v0, :cond_0

    .line 13
    .line 14
    const-string v0, "unknown position:"

    .line 15
    .line 16
    invoke-static {p0, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const-string p0, "bottom"

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const-string p0, "right"

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_2
    const-string p0, "top"

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_3
    const-string p0, "left"

    .line 31
    .line 32
    :goto_0
    return-object p0
.end method
