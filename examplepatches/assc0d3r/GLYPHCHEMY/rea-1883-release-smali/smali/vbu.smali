.class public abstract Lvbu;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Z

.field protected final b:Ladql;


# direct methods
.method public constructor <init>(ZLadql;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-boolean p1, p0, Lvbu;->a:Z

    .line 5
    .line 6
    iput-object p2, p0, Lvbu;->b:Ladql;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public a(Ljava/lang/String;)Lvbs;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lvbu;->d(Ljava/lang/String;)Lvbs;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public abstract b(Lvbs;)Ladql;
.end method

.method public d(Ljava/lang/String;)Lvbs;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lvbu;->a(Ljava/lang/String;)Lvbs;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final e()Ladql;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lvbu;->f(Lvbs;)Ladql;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    invoke-virtual {p0}, Laaxe;->q()Laawz;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    sget-object v0, Lvbs;->b:Lvbs;

    .line 11
    .line 12
    iget v0, v0, Lvbs;->c:I

    .line 13
    .line 14
    invoke-virtual {p0}, Laawz;->O()V

    .line 15
    .line 16
    .line 17
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 18
    .line 19
    check-cast v1, Ladql;

    .line 20
    .line 21
    const/4 v2, 0x2

    .line 22
    iput v2, v1, Ladql;->c:I

    .line 23
    .line 24
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    iput-object v0, v1, Ladql;->d:Ljava/lang/Object;

    .line 29
    .line 30
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Ladql;

    .line 35
    .line 36
    return-object p0
.end method

.method public f(Lvbs;)Ladql;
    .locals 2

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p0, Lvbu;->b:Ladql;

    .line 4
    .line 5
    invoke-static {v0}, Lvbs;->b(Ladql;)Lvbs;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {p1, v1}, Lvbs;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_1

    .line 14
    .line 15
    sget-object p0, Ladql;->a:Ladql;

    .line 16
    .line 17
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    iget v0, v0, Ladql;->e:I

    .line 22
    .line 23
    invoke-static {v0}, La;->az(I)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_0

    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    :cond_0
    invoke-virtual {p0}, Laawz;->O()V

    .line 31
    .line 32
    .line 33
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 34
    .line 35
    check-cast v1, Ladql;

    .line 36
    .line 37
    add-int/lit8 v0, v0, -0x1

    .line 38
    .line 39
    iput v0, v1, Ladql;->e:I

    .line 40
    .line 41
    iget v0, v1, Ladql;->b:I

    .line 42
    .line 43
    or-int/lit8 v0, v0, 0x2

    .line 44
    .line 45
    iput v0, v1, Ladql;->b:I

    .line 46
    .line 47
    invoke-virtual {p1, p0}, Lvbs;->g(Laawz;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Ladql;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    iget-object p0, p0, Lvbu;->b:Ladql;

    .line 58
    .line 59
    :goto_0
    return-object p0
.end method
