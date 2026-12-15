.class public Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpch;
.implements Lpcg;
.implements Lpcf;
.implements Lpci;


# static fields
.field private static final b:Lbmt;


# instance fields
.field public a:Lpcj;

.field private c:Lpab;

.field private d:Lozz;

.field private e:Lpad;

.field private f:Lpcn;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lbmt;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-direct {v0, v1, v1}, Lbmt;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->b:Lbmt;

    .line 12
    .line 13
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
.method public final a(Lozz;)V
    .locals 1

    .line 1
    new-instance v0, Lpca;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Lpca;-><init>(Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;Lozz;)V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->d:Lozz;

    .line 7
    .line 8
    return-void
.end method

.method public final ad(Lojj;)Z
    .locals 1

    .line 1
    iget-object p0, p1, Lojj;->b:[Lqey;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    aget-object p0, p0, p1

    .line 5
    .line 6
    iget p0, p0, Lqey;->c:I

    .line 7
    .line 8
    const/16 v0, -0x274d

    .line 9
    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/16 v0, -0x2745

    .line 13
    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    const/16 v0, -0x2746

    .line 17
    .line 18
    if-eq p0, v0, :cond_0

    .line 19
    .line 20
    const/16 v0, -0x274e

    .line 21
    .line 22
    if-ne p0, v0, :cond_1

    .line 23
    .line 24
    :cond_0
    const/4 p1, 0x1

    .line 25
    :cond_1
    return p1
.end method

.method public final af(Landroid/content/Context;Lpcj;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->a:Lpcj;

    .line 2
    .line 3
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final er(Lpab;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->c:Lpab;

    .line 2
    .line 3
    return-void
.end method

.method public final es(Lpad;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->e:Lpad;

    .line 2
    .line 3
    return-void
.end method

.method public final eu(Lqjx;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final ev(Lpck;)Z
    .locals 5

    .line 1
    iget v0, p1, Lpck;->B:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne v0, v1, :cond_4

    .line 6
    .line 7
    iget-object p1, p1, Lpck;->i:Lojj;

    .line 8
    .line 9
    if-eqz p1, :cond_4

    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->f:Lpcn;

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->c:Lpab;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->d:Lozz;

    .line 20
    .line 21
    if-eqz v3, :cond_0

    .line 22
    .line 23
    iget-object v4, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->e:Lpad;

    .line 24
    .line 25
    if-eqz v4, :cond_0

    .line 26
    .line 27
    new-instance v0, Lpcn;

    .line 28
    .line 29
    invoke-direct {v0, v1, v3, v4, v2}, Lpcn;-><init>(Lpab;Lozz;Lpad;Z)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->f:Lpcn;

    .line 33
    .line 34
    :cond_0
    if-eqz v0, :cond_4

    .line 35
    .line 36
    iget-object p0, p1, Lojj;->b:[Lqey;

    .line 37
    .line 38
    aget-object p0, p0, v2

    .line 39
    .line 40
    iget p0, p0, Lqey;->c:I

    .line 41
    .line 42
    const/16 v1, -0x274e

    .line 43
    .line 44
    const/4 v3, 0x1

    .line 45
    if-eq p0, v1, :cond_3

    .line 46
    .line 47
    const/16 v1, -0x274d

    .line 48
    .line 49
    if-eq p0, v1, :cond_2

    .line 50
    .line 51
    const/16 v1, -0x2746

    .line 52
    .line 53
    if-eq p0, v1, :cond_1

    .line 54
    .line 55
    const/16 v1, -0x2745

    .line 56
    .line 57
    if-ne p0, v1, :cond_4

    .line 58
    .line 59
    invoke-static {p1}, La;->aj(Lojj;)I

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    invoke-virtual {v0, p0}, Lpcn;->h(I)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_1
    invoke-static {p1}, La;->aj(Lojj;)I

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    invoke-virtual {v0, p0}, Lpcn;->c(I)V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_2
    sget-object p0, Lcom/google/android/libraries/inputmethod/ime/processor/ScrubMoveProcessor;->b:Lbmt;

    .line 76
    .line 77
    invoke-virtual {v0, p0}, Lpcn;->b(Lbmt;)V

    .line 78
    .line 79
    .line 80
    invoke-static {p1}, La;->aj(Lojj;)I

    .line 81
    .line 82
    .line 83
    move-result p0

    .line 84
    invoke-virtual {v0, p0}, Lpcn;->h(I)V

    .line 85
    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_3
    invoke-virtual {v0}, Lpcn;->a()V

    .line 89
    .line 90
    .line 91
    :goto_0
    move v2, v3

    .line 92
    :cond_4
    return v2
.end method
