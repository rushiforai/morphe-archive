.class public final Ljzx;
.super Lojv;
.source "PG"

# interfaces
.implements Ljzs;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Ljava/lang/Runnable;

.field public c:Lkaa;

.field public final d:Lqhw;

.field private e:Ljzv;

.field private f:Lpvx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/splitprompt/SplitPromptModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljzx;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljzx;->d:Lqhw;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lqge;->b:Lqge;

    .line 10
    .line 11
    sget-object v2, Lqgi;->b:Lqgi;

    .line 12
    .line 13
    iget-object p0, p0, Ljzx;->f:Lpvx;

    .line 14
    .line 15
    check-cast v0, Lpwo;

    .line 16
    .line 17
    invoke-virtual {v0, v1, v2, p0}, Lpwo;->C(Lqge;Lqgi;Lpvx;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 6

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p1}, Ljzy;->c(Landroid/content/Context;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    const/4 p2, 0x1

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    new-instance p1, Ljzv;

    .line 16
    .line 17
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object p3

    .line 21
    iget-object p4, p0, Ljzx;->d:Lqhw;

    .line 22
    .line 23
    invoke-direct {p1, p3, p4}, Ljzv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Ljzx;->e:Ljzv;

    .line 27
    .line 28
    iget-object p0, p1, Ljzv;->b:Landroid/content/Context;

    .line 29
    .line 30
    const p3, 0x7f140d93

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    const p3, 0x7f140d92

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    const p3, 0x7f140506

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    new-instance v4, Ljxe;

    .line 52
    .line 53
    const/16 p3, 0xa

    .line 54
    .line 55
    invoke-direct {v4, p1, p3}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    const-string v0, "split_prompt_confirmation_toast"

    .line 59
    .line 60
    const/4 v5, 0x0

    .line 61
    invoke-static/range {v0 .. v5}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 62
    .line 63
    .line 64
    move-result-object p3

    .line 65
    new-instance p4, Ljnk;

    .line 66
    .line 67
    const/16 p5, 0x13

    .line 68
    .line 69
    invoke-direct {p4, p1, p5}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 70
    .line 71
    .line 72
    iput-object p4, p3, Loyq;->k:Ljava/lang/Runnable;

    .line 73
    .line 74
    new-instance p4, Lkak;

    .line 75
    .line 76
    invoke-direct {p4, p1, p2}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    iput-object p4, p3, Loyq;->j:Ljava/util/function/Consumer;

    .line 80
    .line 81
    const/4 p1, 0x0

    .line 82
    invoke-virtual {p3, p1}, Loyq;->m(Z)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p3}, Loyq;->a()Loyz;

    .line 86
    .line 87
    .line 88
    move-result-object p3

    .line 89
    invoke-static {p3}, Loyi;->a(Loyz;)V

    .line 90
    .line 91
    .line 92
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    const-string p3, "show_split_confirmation_toast"

    .line 97
    .line 98
    invoke-virtual {p0, p3, p1}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 99
    .line 100
    .line 101
    :cond_0
    return p2
.end method

.method public final gy(Lqge;)V
    .locals 1

    .line 1
    sget-object v0, Lqge;->b:Lqge;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ljzx;->c:Lkaa;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    invoke-virtual {p0, p1}, Lkaa;->b(Ljzw;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hp()V
    .locals 4

    .line 1
    iget-object v0, p0, Ljzx;->b:Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Ljzx;->b:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Ljzx;->e:Ljzv;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    const/4 v2, 0x1

    .line 17
    const-string v3, "split_prompt_confirmation_toast"

    .line 18
    .line 19
    invoke-static {v3, v0, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 20
    .line 21
    .line 22
    iput-object v1, p0, Ljzx;->e:Ljzv;

    .line 23
    .line 24
    :cond_1
    iput-object v1, p0, Ljzx;->c:Lkaa;

    .line 25
    .line 26
    invoke-super {p0}, Lojv;->hp()V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final if()V
    .locals 3

    .line 1
    new-instance v0, Lnpf;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lnpf;-><init>(Ljzx;I)V

    .line 5
    .line 6
    .line 7
    iput-object v0, p0, Ljzx;->f:Lpvx;

    .line 8
    .line 9
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sget-object v1, Lqge;->b:Lqge;

    .line 18
    .line 19
    sget-object v2, Lqgi;->b:Lqgi;

    .line 20
    .line 21
    iget-object p0, p0, Ljzx;->f:Lpvx;

    .line 22
    .line 23
    invoke-interface {v0, v1, v2, p0}, Lpvz;->m(Lqge;Lqgi;Lpvx;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 2

    .line 1
    iget p1, p1, Lojj;->w:I

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    if-eq p1, v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x5

    .line 7
    if-ne p1, v0, :cond_1

    .line 8
    .line 9
    :cond_0
    iget-object p0, p0, Ljzx;->b:Ljava/lang/Runnable;

    .line 10
    .line 11
    if-eqz p0, :cond_1

    .line 12
    .line 13
    const-wide/16 v0, 0x2710

    .line 14
    .line 15
    invoke-static {p0, v0, v1}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 16
    .line 17
    .line 18
    :cond_1
    const/4 p0, 0x0

    .line 19
    return p0
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
