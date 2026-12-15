.class public final Lfax;
.super Lfau;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final l:[I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/keyboard/widget/LatinMorseCandidateViewBuilder"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfax;->a:Lxhg;

    .line 8
    .line 9
    const v0, 0x7f080304

    .line 10
    .line 11
    .line 12
    const v1, 0x7f0802ff

    .line 13
    .line 14
    .line 15
    const v2, 0x7f0802fe

    .line 16
    .line 17
    .line 18
    const v3, 0x7f080301

    .line 19
    .line 20
    .line 21
    filled-new-array {v2, v3, v0, v1}, [I

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lfax;->l:[I

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lfav;)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    invoke-direct {p0, p1, p2, v0, v1}, Lfau;-><init>(Landroid/content/Context;Lfav;ZI)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method protected final c(Lqgs;Lqea;ILozm;ZI)V
    .locals 0

    .line 1
    invoke-super/range {p0 .. p6}, Lfau;->c(Lqgs;Lqea;ILozm;ZI)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p4, Lozm;->e:Lozl;

    .line 5
    .line 6
    sget-object p2, Lozl;->k:Lozl;

    .line 7
    .line 8
    if-eq p0, p2, :cond_1

    .line 9
    .line 10
    const/4 p0, 0x4

    .line 11
    if-ge p3, p0, :cond_0

    .line 12
    .line 13
    const p0, 0x7f0b0158

    .line 14
    .line 15
    .line 16
    filled-new-array {p0}, [I

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    sget-object p2, Lfax;->l:[I

    .line 21
    .line 22
    aget p2, p2, p3

    .line 23
    .line 24
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    const/4 p3, 0x1

    .line 29
    new-array p3, p3, [Ljava/lang/Integer;

    .line 30
    .line 31
    const/4 p4, 0x0

    .line 32
    aput-object p2, p3, p4

    .line 33
    .line 34
    invoke-virtual {p1, p0, p3}, Lqgs;->x([I[Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget-object p1, Lfax;->a:Lxhg;

    .line 39
    .line 40
    sget-object p2, Lood;->a:Lood;

    .line 41
    .line 42
    invoke-virtual {p1, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const/16 p2, 0x3b

    .line 47
    .line 48
    const-string p3, "LatinMorseCandidateViewBuilder.java"

    .line 49
    .line 50
    const-string p4, "com/google/android/apps/inputmethod/latin/keyboard/widget/LatinMorseCandidateViewBuilder"

    .line 51
    .line 52
    const-string p5, "fillInSoftKeyDefBuilderForCandidate"

    .line 53
    .line 54
    invoke-interface {p1, p4, p5, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Lxhd;

    .line 59
    .line 60
    const-string p2, "Morse candidate count should not exceed hint count:%d."

    .line 61
    .line 62
    invoke-interface {p1, p2, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 63
    .line 64
    .line 65
    :cond_1
    :goto_0
    return-void
.end method
