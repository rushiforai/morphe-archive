.class public final Lofs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Loen;

.field public final d:Landroid/support/v7/widget/RecyclerView;

.field public final e:Lofq;

.field public final f:Loft;

.field public g:F

.field public final h:Loew;

.field public final i:Logv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/picker/EmojiListController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lofs;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Loen;Loew;Lofq;Landroid/support/v7/widget/RecyclerView;Lofv;)V
    .locals 9

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v5, Landroid/view/ContextThemeWrapper;

    .line 5
    .line 6
    invoke-virtual {p4}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const v1, 0x7f150269

    .line 11
    .line 12
    .line 13
    invoke-direct {v5, v0, v1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 14
    .line 15
    .line 16
    iput-object v5, p0, Lofs;->b:Landroid/content/Context;

    .line 17
    .line 18
    iput-object p1, p0, Lofs;->c:Loen;

    .line 19
    .line 20
    iput-object p2, p0, Lofs;->h:Loew;

    .line 21
    .line 22
    iput-object p3, p0, Lofs;->e:Lofq;

    .line 23
    .line 24
    iget-object p2, p5, Lofv;->f:Logv;

    .line 25
    .line 26
    if-nez p2, :cond_0

    .line 27
    .line 28
    new-instance p2, Logv;

    .line 29
    .line 30
    invoke-direct {p2, v5}, Logv;-><init>(Landroid/content/Context;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    iput-object p2, p0, Lofs;->i:Logv;

    .line 34
    .line 35
    iget-boolean p3, p5, Lofv;->d:Z

    .line 36
    .line 37
    iput-boolean p3, p2, Logv;->d:Z

    .line 38
    .line 39
    new-instance p3, Lnwq;

    .line 40
    .line 41
    const/4 v0, 0x5

    .line 42
    invoke-direct {p3, p0, v0}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    iput-object p3, p2, Logv;->c:Landroid/view/View$OnClickListener;

    .line 46
    .line 47
    iget-boolean p2, p5, Lofv;->d:Z

    .line 48
    .line 49
    if-eqz p2, :cond_1

    .line 50
    .line 51
    iget-object p2, p5, Lofv;->e:Ljava/util/function/Supplier;

    .line 52
    .line 53
    iget p3, p5, Lofv;->a:I

    .line 54
    .line 55
    invoke-static {v5, p2, p3}, Lnrp;->n(Landroid/content/Context;Ljava/util/function/Supplier;I)F

    .line 56
    .line 57
    .line 58
    move-result p2

    .line 59
    iget-object p3, p5, Lofv;->e:Ljava/util/function/Supplier;

    .line 60
    .line 61
    iget v0, p5, Lofv;->a:I

    .line 62
    .line 63
    invoke-static {v5, p3, v0}, Lnrp;->o(Landroid/content/Context;Ljava/util/function/Supplier;I)I

    .line 64
    .line 65
    .line 66
    move-result p3

    .line 67
    iget v0, p5, Lofv;->b:I

    .line 68
    .line 69
    int-to-float v0, v0

    .line 70
    mul-float/2addr v0, p2

    .line 71
    iget p5, p5, Lofv;->c:F

    .line 72
    .line 73
    mul-float/2addr p5, p2

    .line 74
    float-to-int p2, v0

    .line 75
    goto :goto_0

    .line 76
    :cond_1
    iget p3, p5, Lofv;->a:I

    .line 77
    .line 78
    iget p2, p5, Lofv;->b:I

    .line 79
    .line 80
    iget p5, p5, Lofv;->c:F

    .line 81
    .line 82
    :goto_0
    move v2, p2

    .line 83
    move v1, p3

    .line 84
    move v8, p5

    .line 85
    new-instance v0, Loft;

    .line 86
    .line 87
    new-instance v4, Lofo;

    .line 88
    .line 89
    const/4 p2, 0x0

    .line 90
    invoke-direct {v4, p0, p2}, Lofo;-><init>(Lofs;I)V

    .line 91
    .line 92
    .line 93
    new-instance v6, Lnwq;

    .line 94
    .line 95
    const/4 p2, 0x6

    .line 96
    invoke-direct {v6, p0, p2}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    sget-object p2, Lohu;->instance:Lohu;

    .line 100
    .line 101
    iget-object v7, p2, Lohu;->i:Lohs;

    .line 102
    .line 103
    move-object v3, p1

    .line 104
    invoke-direct/range {v0 .. v8}, Loft;-><init>(IILoen;Loiq;Landroid/content/Context;Landroid/view/View$OnClickListener;Lohs;F)V

    .line 105
    .line 106
    .line 107
    iput-object v0, p0, Lofs;->f:Loft;

    .line 108
    .line 109
    invoke-virtual {p4, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 110
    .line 111
    .line 112
    new-instance p1, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;

    .line 113
    .line 114
    invoke-direct {p1, v1}, Lcom/google/android/libraries/inputmethod/emoji/picker/EmojiPickerLayoutManager;-><init>(I)V

    .line 115
    .line 116
    .line 117
    new-instance p2, Lofp;

    .line 118
    .line 119
    invoke-direct {p2, p0, v1}, Lofp;-><init>(Lofs;I)V

    .line 120
    .line 121
    .line 122
    iput-object p2, p1, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 123
    .line 124
    invoke-virtual {p4, p1}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 125
    .line 126
    .line 127
    new-instance p1, Lofr;

    .line 128
    .line 129
    invoke-direct {p1, p0, p4}, Lofr;-><init>(Lofs;Landroid/support/v7/widget/RecyclerView;)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {p4, p1}, Landroid/support/v7/widget/RecyclerView;->ae(Lkw;)V

    .line 133
    .line 134
    .line 135
    iput-object p4, p0, Lofs;->d:Landroid/support/v7/widget/RecyclerView;

    .line 136
    .line 137
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object p0, p0, Lofs;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lmrb;->b(Landroid/content/Context;)Lmrb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const v1, 0x7f1401ae

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0, p0, v1}, Lmrb;->e(Landroid/content/Context;I)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lofs;->i:Logv;

    .line 2
    .line 3
    invoke-virtual {v0}, Logv;->b()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lofs;->a()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final c(Lwyx;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lofs;->c:Loen;

    .line 2
    .line 3
    invoke-interface {v0}, Loen;->e()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Liwe;

    .line 8
    .line 9
    const/16 v2, 0xd

    .line 10
    .line 11
    invoke-direct {v1, p0, p1, v2}, Liwe;-><init>(Lofs;Lwyx;I)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lofs;->b:Landroid/content/Context;

    .line 15
    .line 16
    invoke-static {p0}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p0}, Llut;->r()Lycf;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lofs;->i:Logv;

    .line 2
    .line 3
    invoke-virtual {p0}, Logv;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lofs;->f:Loft;

    .line 2
    .line 3
    iput p1, p0, Loft;->a:I

    .line 4
    .line 5
    return-void
.end method
