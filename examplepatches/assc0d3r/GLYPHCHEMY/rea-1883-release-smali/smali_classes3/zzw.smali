.class public final Lzzw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Laamd;

.field public final b:Ljava/lang/Boolean;

.field public final c:Laapg;

.field private final d:Ljava/lang/Boolean;

.field private final e:Laalm;


# direct methods
.method public constructor <init>(Laavh;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Laavh;->a:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast v0, Laamd;

    .line 7
    .line 8
    iput-object v0, p0, Lzzw;->a:Laamd;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lzzw;->d:Ljava/lang/Boolean;

    .line 12
    .line 13
    iget-object v1, p1, Laavh;->c:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v1, Ljava/lang/Boolean;

    .line 16
    .line 17
    iput-object v1, p0, Lzzw;->b:Ljava/lang/Boolean;

    .line 18
    .line 19
    iput-object v0, p0, Lzzw;->e:Laalm;

    .line 20
    .line 21
    iget-object p1, p1, Laavh;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p1, Laapg;

    .line 24
    .line 25
    iput-object p1, p0, Lzzw;->c:Laapg;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lzzw;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lzzw;

    .line 10
    .line 11
    iget-object v1, p0, Lzzw;->a:Laamd;

    .line 12
    .line 13
    iget-object v3, p1, Lzzw;->a:Laamd;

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
    iget-object v1, p1, Lzzw;->d:Ljava/lang/Boolean;

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-static {v1, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v3, :cond_0

    .line 29
    .line 30
    iget-object v3, p0, Lzzw;->b:Ljava/lang/Boolean;

    .line 31
    .line 32
    iget-object v4, p1, Lzzw;->b:Ljava/lang/Boolean;

    .line 33
    .line 34
    invoke-static {v3, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-eqz v3, :cond_0

    .line 39
    .line 40
    iget-object v3, p1, Lzzw;->e:Laalm;

    .line 41
    .line 42
    invoke-static {v1, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    iget-object p0, p0, Lzzw;->c:Laapg;

    .line 49
    .line 50
    iget-object p1, p1, Lzzw;->c:Laapg;

    .line 51
    .line 52
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    if-nez p0, :cond_1

    .line 57
    .line 58
    :cond_0
    move v0, v2

    .line 59
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    iget-object v0, p0, Lzzw;->a:Laamd;

    .line 2
    .line 3
    iget-object v1, p0, Lzzw;->b:Ljava/lang/Boolean;

    .line 4
    .line 5
    iget-object p0, p0, Lzzw;->c:Laapg;

    .line 6
    .line 7
    const/4 v2, 0x5

    .line 8
    new-array v2, v2, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    aput-object v0, v2, v3

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    const/4 v3, 0x0

    .line 15
    aput-object v3, v2, v0

    .line 16
    .line 17
    const/4 v0, 0x2

    .line 18
    aput-object v1, v2, v0

    .line 19
    .line 20
    const/4 v0, 0x3

    .line 21
    aput-object v3, v2, v0

    .line 22
    .line 23
    const/4 v0, 0x4

    .line 24
    aput-object p0, v2, v0

    .line 25
    .line 26
    invoke-static {v2}, Ljava/util/Arrays;->hashCode([Ljava/lang/Object;)I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    return p0
.end method
