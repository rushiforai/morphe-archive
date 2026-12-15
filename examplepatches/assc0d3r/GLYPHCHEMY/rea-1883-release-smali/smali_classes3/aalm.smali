.class public final Laalm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Laall;

.field public final b:Ljava/lang/Integer;

.field private final c:Ljava/lang/Integer;

.field private final d:Ljava/lang/Boolean;


# direct methods
.method public constructor <init>(Laaqm;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Laaqm;->a:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast v0, Laall;

    .line 7
    .line 8
    iput-object v0, p0, Laalm;->a:Laall;

    .line 9
    .line 10
    iget-object p1, p1, Laaqm;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, Ljava/lang/Integer;

    .line 13
    .line 14
    iput-object p1, p0, Laalm;->b:Ljava/lang/Integer;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput-object p1, p0, Laalm;->c:Ljava/lang/Integer;

    .line 18
    .line 19
    iput-object p1, p0, Laalm;->d:Ljava/lang/Boolean;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Laalm;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Laalm;

    .line 10
    .line 11
    iget-object v1, p0, Laalm;->a:Laall;

    .line 12
    .line 13
    iget-object v3, p1, Laalm;->a:Laall;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Laalm;->b:Ljava/lang/Integer;

    .line 22
    .line 23
    iget-object v1, p1, Laalm;->b:Ljava/lang/Integer;

    .line 24
    .line 25
    invoke-static {p0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-eqz p0, :cond_0

    .line 30
    .line 31
    iget-object p0, p1, Laalm;->c:Ljava/lang/Integer;

    .line 32
    .line 33
    const/4 p0, 0x0

    .line 34
    invoke-static {p0, p0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_0

    .line 39
    .line 40
    iget-object p1, p1, Laalm;->d:Ljava/lang/Boolean;

    .line 41
    .line 42
    invoke-static {p0, p0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-nez p0, :cond_1

    .line 47
    .line 48
    :cond_0
    move v0, v2

    .line 49
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Laalm;->a:Laall;

    .line 2
    .line 3
    iget-object p0, p0, Laalm;->b:Ljava/lang/Integer;

    .line 4
    .line 5
    const/4 v1, 0x4

    .line 6
    new-array v1, v1, [Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    aput-object v0, v1, v2

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    aput-object p0, v1, v0

    .line 13
    .line 14
    const/4 p0, 0x2

    .line 15
    const/4 v0, 0x0

    .line 16
    aput-object v0, v1, p0

    .line 17
    .line 18
    const/4 p0, 0x3

    .line 19
    aput-object v0, v1, p0

    .line 20
    .line 21
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    return p0
.end method
