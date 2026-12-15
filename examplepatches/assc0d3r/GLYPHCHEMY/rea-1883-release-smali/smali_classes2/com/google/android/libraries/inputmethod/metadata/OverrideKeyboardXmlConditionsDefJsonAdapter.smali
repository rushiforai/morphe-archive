.class public final Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDefJsonAdapter;
.super Labqz;
.source "PG"


# instance fields
.field private final a:Labqz;

.field private final b:Laaqh;


# direct methods
.method public constructor <init>(Labrt;)V
    .locals 4

    .line 1
    const-string v0, "moshi"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Labqz;-><init>()V

    .line 7
    .line 8
    .line 9
    const-string v0, "conditions"

    .line 10
    .line 11
    filled-new-array {v0}, [Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {v1}, Laaab;->a([Ljava/lang/String;)Laaqh;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDefJsonAdapter;->b:Laaqh;

    .line 20
    .line 21
    const-class v1, Ltuh;

    .line 22
    .line 23
    const/4 v2, 0x1

    .line 24
    new-array v2, v2, [Ljava/lang/reflect/Type;

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    aput-object v1, v2, v3

    .line 28
    .line 29
    const-class v1, Lwyx;

    .line 30
    .line 31
    invoke-static {v1, v2}, Laajw;->c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    sget-object v2, Lacuq;->a:Lacuq;

    .line 36
    .line 37
    invoke-virtual {p1, v1, v2, v0}, Labrt;->d(Ljava/lang/reflect/Type;Ljava/util/Set;Ljava/lang/String;)Labqz;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDefJsonAdapter;->a:Labqz;

    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Labre;)Ljava/lang/Object;
    .locals 4

    .line 1
    invoke-virtual {p1}, Labre;->g()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    :goto_0
    invoke-virtual {p1}, Labre;->m()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const-string v2, "conditions"

    .line 10
    .line 11
    if-eqz v1, :cond_2

    .line 12
    .line 13
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDefJsonAdapter;->b:Laaqh;

    .line 14
    .line 15
    invoke-virtual {p1, v1}, Labre;->p(Laaqh;)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    const/4 v3, -0x1

    .line 20
    if-eq v1, v3, :cond_0

    .line 21
    .line 22
    if-nez v1, :cond_1

    .line 23
    .line 24
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDefJsonAdapter;->a:Labqz;

    .line 25
    .line 26
    invoke-virtual {v0, p1}, Labqz;->a(Labre;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lwyx;

    .line 31
    .line 32
    if-nez v0, :cond_1

    .line 33
    .line 34
    invoke-static {v2, v2, p1}, Labsj;->c(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    throw p0

    .line 39
    :cond_0
    invoke-virtual {p1}, Labre;->k()V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1}, Labre;->l()V

    .line 43
    .line 44
    .line 45
    :cond_1
    goto :goto_0

    .line 46
    :cond_2
    invoke-virtual {p1}, Labre;->i()V

    .line 47
    .line 48
    .line 49
    new-instance p0, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 50
    .line 51
    if-eqz v0, :cond_3

    .line 52
    .line 53
    invoke-direct {p0, v0}, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;-><init>(Ljava/util/List;)V

    .line 54
    .line 55
    .line 56
    return-object p0

    .line 57
    :cond_3
    invoke-static {v2, v2, p1}, Labsj;->b(Ljava/lang/String;Ljava/lang/String;Labre;)Labrb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    throw p0
.end method

.method public final bridge synthetic b(Labrh;Ljava/lang/Object;)V
    .locals 1

    .line 1
    check-cast p2, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Labrh;->d()V

    .line 6
    .line 7
    .line 8
    const-string v0, "conditions"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Labrh;->i(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDefJsonAdapter;->a:Labqz;

    .line 14
    .line 15
    iget-object p2, p2, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;->a:Lwyx;

    .line 16
    .line 17
    invoke-virtual {p0, p1, p2}, Labqz;->b(Labrh;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p1}, Labrh;->e()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 25
    .line 26
    const-string p1, "value was null! Wrap in .nullSafe() to write nullable values."

    .line 27
    .line 28
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "GeneratedJsonAdapter(OverrideKeyboardXmlConditionsDef)"

    .line 2
    .line 3
    return-object p0
.end method
