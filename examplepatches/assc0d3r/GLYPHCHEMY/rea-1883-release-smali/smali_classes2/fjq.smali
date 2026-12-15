.class final Lfjq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/SafetyHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfjq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Labib;)Z
    .locals 8

    .line 1
    const-string v5, "SafetyHelper.java"

    .line 2
    .line 3
    iget-boolean v0, p0, Labib;->k:Z

    .line 4
    .line 5
    const/4 v7, 0x1

    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    sget-object v0, Lndf;->ar:Lomh;

    .line 9
    .line 10
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljava/lang/String;

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    :try_start_0
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 23
    .line 24
    .line 25
    move-result-object v0
    :try_end_0
    .catch Ljava/util/regex/PatternSyntaxException; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    goto :goto_0

    .line 27
    :catch_0
    move-exception v0

    .line 28
    move-object v6, v0

    .line 29
    sget-object v0, Lfjq;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const-string v3, "isSafetyBlocked"

    .line 36
    .line 37
    const/16 v4, 0x21

    .line 38
    .line 39
    const-string v1, "Failed to parse hardcoded safety block pattern"

    .line 40
    .line 41
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/SafetyHelper"

    .line 42
    .line 43
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 44
    .line 45
    .line 46
    const/4 v0, 0x0

    .line 47
    :goto_0
    if-eqz v0, :cond_0

    .line 48
    .line 49
    iget-object p0, p0, Labib;->c:Ljava/lang/String;

    .line 50
    .line 51
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_0

    .line 60
    .line 61
    sget-object p0, Lfjq;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    check-cast p0, Lxhd;

    .line 68
    .line 69
    const-string v0, "isSafetyBlocked"

    .line 70
    .line 71
    const/16 v1, 0x2b

    .line 72
    .line 73
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/SafetyHelper"

    .line 74
    .line 75
    invoke-interface {p0, v2, v0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lxhd;

    .line 80
    .line 81
    const-string v0, "Hypothesis is safety blocked due to hardcoded safety block pattern"

    .line 82
    .line 83
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_0
    const/4 v7, 0x0

    .line 88
    :cond_1
    :goto_1
    return v7
.end method
