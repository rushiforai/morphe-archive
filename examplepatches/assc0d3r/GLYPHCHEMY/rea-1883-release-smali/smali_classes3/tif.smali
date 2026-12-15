.class public final synthetic Ltif;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Ltif;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltif;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Ltif;->a:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget v0, p0, Ltif;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Lsl;

    .line 9
    .line 10
    iget-object v0, p0, Ltif;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Ltil;

    .line 13
    .line 14
    iget-object v0, v0, Ltil;->L:Labkn;

    .line 15
    .line 16
    invoke-virtual {v0}, Labkn;->name()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-boolean p0, p0, Ltif;->a:Z

    .line 21
    .line 22
    invoke-virtual {p1, p0, v0}, Lsl;->e(ZLjava/lang/String;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    check-cast p1, Lgqs;

    .line 27
    .line 28
    iget-object v0, p0, Ltif;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v0, Ljmo;

    .line 31
    .line 32
    iget-object v2, v0, Ljmo;->o:Lwyx;

    .line 33
    .line 34
    invoke-virtual {v2, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    const/4 v3, -0x1

    .line 39
    if-eq v2, v3, :cond_2

    .line 40
    .line 41
    iget-object v3, v0, Ljmo;->i:Lgor;

    .line 42
    .line 43
    iget v4, v3, Lgor;->c:I

    .line 44
    .line 45
    if-eq v2, v4, :cond_2

    .line 46
    .line 47
    iget-boolean p0, p0, Ltif;->a:Z

    .line 48
    .line 49
    invoke-virtual {v3, v2}, Lgor;->e(I)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0, p1, v1}, Ljmo;->f(Lgqs;Z)V

    .line 53
    .line 54
    .line 55
    if-eqz p0, :cond_2

    .line 56
    .line 57
    const/4 p0, 0x5

    .line 58
    invoke-virtual {v0, p1, v2, p0}, Ljmo;->B(Lgqs;II)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_1
    check-cast p1, Lsl;

    .line 63
    .line 64
    iget-object v0, p0, Ltif;->b:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v0, Ltil;

    .line 67
    .line 68
    iget-object v0, v0, Ltil;->L:Labkn;

    .line 69
    .line 70
    invoke-virtual {v0}, Labkn;->name()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    iget-boolean p0, p0, Ltif;->a:Z

    .line 75
    .line 76
    invoke-virtual {p1, p0, v0}, Lsl;->h(ZLjava/lang/String;)V

    .line 77
    .line 78
    .line 79
    :cond_2
    :goto_0
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Ltif;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method
