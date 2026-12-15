.class public final Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpch;


# static fields
.field private static final c:Lxaf;


# instance fields
.field a:Lozr;

.field public b:Ljava/lang/String;

.field private d:Lpcj;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const/16 v0, -0x279d

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v1, -0x27bd

    .line 8
    .line 9
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->c:Lxaf;

    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final ad(Lojj;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lozr;->ic(Lojj;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final af(Landroid/content/Context;Lpcj;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->d:Lpcj;

    .line 2
    .line 3
    new-instance p1, Lpbv;

    .line 4
    .line 5
    const/4 p3, 0x0

    .line 6
    invoke-direct {p1, p0, p2, p3}, Lpbv;-><init>(Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;Lpcj;I)V

    .line 7
    .line 8
    .line 9
    new-instance p2, Lozr;

    .line 10
    .line 11
    invoke-direct {p2, p1}, Lozr;-><init>(Lozo;)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 15
    .line 16
    new-instance p0, Lnpp;

    .line 17
    .line 18
    invoke-direct {p0}, Lnpp;-><init>()V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p2, p0}, Lozr;->j(Ljava/util/concurrent/Executor;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lpjh;->cn(Lqlj;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final ev(Lpck;)Z
    .locals 3

    .line 1
    iget v0, p1, Lpck;->B:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    const/4 v2, 0x0

    .line 9
    if-eq v1, v0, :cond_1

    .line 10
    .line 11
    const/16 v0, 0x13

    .line 12
    .line 13
    if-eq v1, v0, :cond_0

    .line 14
    .line 15
    const/16 v0, 0x19

    .line 16
    .line 17
    if-eq v1, v0, :cond_0

    .line 18
    .line 19
    const/16 v0, 0x1f

    .line 20
    .line 21
    if-ne v1, v0, :cond_3

    .line 22
    .line 23
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->b:Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-nez v0, :cond_3

    .line 30
    .line 31
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->d:Lpcj;

    .line 32
    .line 33
    if-eqz v0, :cond_3

    .line 34
    .line 35
    iget-boolean p1, p1, Lpck;->z:Z

    .line 36
    .line 37
    if-eqz p1, :cond_3

    .line 38
    .line 39
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->b:Ljava/lang/String;

    .line 40
    .line 41
    invoke-static {p1, p0}, Lpck;->j(Ljava/lang/CharSequence;Ljava/lang/Object;)Lpck;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {v0, p0}, Lpcj;->a(Lpck;)Z

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 50
    .line 51
    if-eqz p0, :cond_3

    .line 52
    .line 53
    invoke-virtual {p0}, Lozr;->hY()V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    iget-object v0, p1, Lpck;->i:Lojj;

    .line 58
    .line 59
    if-eqz v0, :cond_3

    .line 60
    .line 61
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 62
    .line 63
    if-eqz v1, :cond_3

    .line 64
    .line 65
    sget-object v1, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->c:Lxaf;

    .line 66
    .line 67
    invoke-virtual {v0}, Lojj;->a()I

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-virtual {v1, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 80
    .line 81
    if-eqz v0, :cond_2

    .line 82
    .line 83
    invoke-virtual {v1}, Lozr;->a()V

    .line 84
    .line 85
    .line 86
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ComposingTextProcessor;->a:Lozr;

    .line 87
    .line 88
    invoke-virtual {p0}, Lozr;->hY()V

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_2
    iget-object p0, p1, Lpck;->i:Lojj;

    .line 93
    .line 94
    invoke-virtual {v1, p0}, Lozr;->ia(Lojj;)Z

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    :cond_3
    :goto_0
    return v2

    .line 99
    :cond_4
    const/4 p0, 0x0

    .line 100
    throw p0
.end method
