.class final Lm;
.super Ll;
.source "PG"


# instance fields
.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbq;ZZ)V
    .locals 5

    .line 1
    const-string v0, "operation"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p1}, Ll;-><init>(Lbq;)V

    .line 7
    .line 8
    .line 9
    iget v0, p1, Lbq;->i:I

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    const/4 v2, 0x0

    .line 13
    const/4 v3, 0x0

    .line 14
    const/4 v4, 0x2

    .line 15
    if-ne v0, v4, :cond_0

    .line 16
    .line 17
    if-eqz p2, :cond_1

    .line 18
    .line 19
    iget-object p2, p1, Lbq;->a:Lac;

    .line 20
    .line 21
    iget-object p2, p2, Lac;->U:Lz;

    .line 22
    .line 23
    if-eqz p2, :cond_2

    .line 24
    .line 25
    iget-object p2, p2, Lz;->j:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v2, Lac;->g:Ljava/lang/Object;

    .line 28
    .line 29
    if-ne p2, v2, :cond_3

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    if-eqz p2, :cond_1

    .line 33
    .line 34
    iget-object p2, p1, Lbq;->a:Lac;

    .line 35
    .line 36
    iget-object p2, p2, Lac;->U:Lz;

    .line 37
    .line 38
    if-eqz p2, :cond_2

    .line 39
    .line 40
    iget-object p2, p2, Lz;->i:Ljava/lang/Object;

    .line 41
    .line 42
    sget-object v2, Lac;->g:Ljava/lang/Object;

    .line 43
    .line 44
    if-ne p2, v2, :cond_3

    .line 45
    .line 46
    :goto_0
    goto :goto_1

    .line 47
    :cond_1
    iget-object p2, p1, Lbq;->a:Lac;

    .line 48
    .line 49
    move v1, v2

    .line 50
    :cond_2
    :goto_1
    move-object p2, v3

    .line 51
    :cond_3
    iput-object p2, p0, Lm;->b:Ljava/lang/Object;

    .line 52
    .line 53
    if-ne v0, v4, :cond_4

    .line 54
    .line 55
    iget-object p2, p1, Lbq;->a:Lac;

    .line 56
    .line 57
    iget-object p2, p2, Lac;->U:Lz;

    .line 58
    .line 59
    :cond_4
    if-eqz p3, :cond_5

    .line 60
    .line 61
    iget-object p1, p1, Lbq;->a:Lac;

    .line 62
    .line 63
    if-eqz v1, :cond_5

    .line 64
    .line 65
    iget-object p1, p1, Lac;->U:Lz;

    .line 66
    .line 67
    if-eqz p1, :cond_5

    .line 68
    .line 69
    iget-object p1, p1, Lz;->k:Ljava/lang/Object;

    .line 70
    .line 71
    sget-object p2, Lac;->g:Ljava/lang/Object;

    .line 72
    .line 73
    if-eq p1, p2, :cond_5

    .line 74
    .line 75
    move-object v3, p1

    .line 76
    :cond_5
    iput-object v3, p0, Lm;->c:Ljava/lang/Object;

    .line 77
    .line 78
    return-void
.end method

.method private final c(Ljava/lang/Object;)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    sget v0, Lbk;->a:I

    .line 5
    .line 6
    iget-object p0, p0, Ll;->a:Lbq;

    .line 7
    .line 8
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    new-instance v1, Ljava/lang/StringBuilder;

    .line 11
    .line 12
    const-string v2, "Transition "

    .line 13
    .line 14
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    const-string p1, " for fragment "

    .line 21
    .line 22
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Lbq;->a:Lac;

    .line 26
    .line 27
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    const-string p0, " is not a valid framework Transition or AndroidX Transition"

    .line 31
    .line 32
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw v0
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Lm;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {p0, v0}, Lm;->c(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lm;->c:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0, v0}, Lm;->c(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
