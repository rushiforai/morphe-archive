.class public final Lcom/google/android/libraries/inputmethod/keyevent/interpreters/EnglishIndiaKeyEventInterpreter;
.super Lpwz;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lpwz;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final c()Lpwr;
    .locals 0

    .line 1
    sget-object p0, Lpwr;->q:Lpwr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()Lwze;
    .locals 6

    .line 1
    new-instance p0, Lwza;

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    invoke-direct {p0, v0}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const/16 v0, 0x28

    .line 8
    .line 9
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Lpwy;

    .line 14
    .line 15
    sget-object v2, Lcom/google/android/libraries/inputmethod/keyevent/interpreters/EnglishIndiaKeyEventInterpreter;->d:Ljava/util/function/Predicate;

    .line 16
    .line 17
    const-string v3, "l\u0325"

    .line 18
    .line 19
    invoke-direct {v1, v2, v3}, Lpwy;-><init>(Ljava/util/function/Predicate;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    new-instance v3, Lpwy;

    .line 23
    .line 24
    sget-object v4, Lcom/google/android/libraries/inputmethod/keyevent/interpreters/EnglishIndiaKeyEventInterpreter;->e:Ljava/util/function/Predicate;

    .line 25
    .line 26
    const-string v5, "L\u0325"

    .line 27
    .line 28
    invoke-direct {v3, v4, v5}, Lpwy;-><init>(Ljava/util/function/Predicate;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {v1, v3}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {p0, v0, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    const/16 v0, 0x2e

    .line 39
    .line 40
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    new-instance v1, Lpwy;

    .line 45
    .line 46
    const-string v3, "r\u0325"

    .line 47
    .line 48
    invoke-direct {v1, v2, v3}, Lpwy;-><init>(Ljava/util/function/Predicate;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    new-instance v2, Lpwy;

    .line 52
    .line 53
    const-string v3, "R\u0325"

    .line 54
    .line 55
    invoke-direct {v2, v4, v3}, Lpwy;-><init>(Ljava/util/function/Predicate;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-static {v1, v2}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-virtual {p0, v0, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    const/4 v0, 0x1

    .line 66
    invoke-virtual {p0, v0}, Lwza;->f(Z)Lwze;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0
.end method
