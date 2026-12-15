.class public final Lilf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Comparable;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/String;

.field public final c:Ljava/lang/String;

.field public final d:Ljava/lang/String;


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lilf;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lilf;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lilf;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Lilf;->d:Ljava/lang/String;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final bridge synthetic compareTo(Ljava/lang/Object;)I
    .locals 3

    .line 1
    check-cast p1, Lilf;

    .line 2
    .line 3
    sget-object v0, Lwwy;->b:Lwwy;

    .line 4
    .line 5
    iget-object v1, p1, Lilf;->a:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v2, p0, Lilf;->a:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0, v2, v1}, Lwwy;->c(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lwwy;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v1, p1, Lilf;->b:Ljava/lang/String;

    .line 14
    .line 15
    iget-object v2, p0, Lilf;->b:Ljava/lang/String;

    .line 16
    .line 17
    invoke-virtual {v0, v2, v1}, Lwwy;->c(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lwwy;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iget-object v1, p1, Lilf;->c:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v2, p0, Lilf;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v0, v2, v1}, Lwwy;->c(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lwwy;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    iget-object p1, p1, Lilf;->d:Ljava/lang/String;

    .line 30
    .line 31
    iget-object p0, p0, Lilf;->d:Ljava/lang/String;

    .line 32
    .line 33
    invoke-virtual {v0, p0, p1}, Lwwy;->c(Ljava/lang/Comparable;Ljava/lang/Comparable;)Lwwy;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {p0}, Lwwy;->a()I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    if-ne v2, v3, :cond_0

    .line 16
    .line 17
    check-cast p1, Lilf;

    .line 18
    .line 19
    iget-object v2, p0, Lilf;->a:Ljava/lang/String;

    .line 20
    .line 21
    iget-object v3, p1, Lilf;->a:Ljava/lang/String;

    .line 22
    .line 23
    invoke-static {v2, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_0

    .line 28
    .line 29
    iget-object v2, p0, Lilf;->b:Ljava/lang/String;

    .line 30
    .line 31
    iget-object v3, p1, Lilf;->b:Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {v2, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_0

    .line 38
    .line 39
    iget-object v2, p0, Lilf;->c:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v3, p1, Lilf;->c:Ljava/lang/String;

    .line 42
    .line 43
    invoke-static {v2, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    if-eqz v2, :cond_0

    .line 48
    .line 49
    iget-object p0, p0, Lilf;->d:Ljava/lang/String;

    .line 50
    .line 51
    iget-object p1, p1, Lilf;->d:Ljava/lang/String;

    .line 52
    .line 53
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    if-nez p0, :cond_1

    .line 58
    .line 59
    :cond_0
    move v0, v1

    .line 60
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-object v0, p0, Lilf;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Lilf;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p0, Lilf;->c:Ljava/lang/String;

    .line 6
    .line 7
    iget-object p0, p0, Lilf;->d:Ljava/lang/String;

    .line 8
    .line 9
    const/4 v3, 0x4

    .line 10
    new-array v3, v3, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v4, 0x0

    .line 13
    aput-object v0, v3, v4

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    aput-object v1, v3, v0

    .line 17
    .line 18
    const/4 v0, 0x2

    .line 19
    aput-object v2, v3, v0

    .line 20
    .line 21
    const/4 v0, 0x3

    .line 22
    aput-object p0, v3, v0

    .line 23
    .line 24
    invoke-static {v3}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    return p0
.end method
