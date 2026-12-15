.class public final Lhzw;
.super Lqxi;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lhyv;

.field public final c:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNoticePopup"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhzw;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;Lmrd;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lqxi;-><init>(Landroid/content/Context;Lqxf;Lmrd;)V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 5
    .line 6
    .line 7
    move-result-object p2

    .line 8
    iget-object p2, p2, Lnqa;->c:Lycf;

    .line 9
    .line 10
    invoke-static {p1, p2}, Lhyu;->a(Landroid/content/Context;Ljava/util/concurrent/Executor;)Lhyv;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, p0, Lhzw;->b:Lhyv;

    .line 15
    .line 16
    sget-object p1, Loum;->z:Lomh;

    .line 17
    .line 18
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Ljava/lang/Long;

    .line 23
    .line 24
    invoke-virtual {p1}, Ljava/lang/Long;->intValue()I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    iput p1, p0, Lhzw;->c:I

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const p0, 0x7f140555

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final b(Landroid/view/View;)Landroid/view/View;
    .locals 3

    .line 1
    iget-object p1, p0, Lhzw;->r:Lqxf;

    .line 2
    .line 3
    iget-object v0, p0, Lhzw;->p:Landroid/content/Context;

    .line 4
    .line 5
    const v1, 0x7f0e01a6

    .line 6
    .line 7
    .line 8
    invoke-interface {p1, v0, v1}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    new-instance v0, Lfmp;

    .line 13
    .line 14
    const/4 v1, 0x5

    .line 15
    invoke-direct {v0, p0, v1}, Lfmp;-><init>(Lhzw;I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lqxi;->v:Lqxg;

    .line 19
    .line 20
    const v0, 0x7f0b039b

    .line 21
    .line 22
    .line 23
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    new-instance v1, Lhrb;

    .line 30
    .line 31
    const/16 v2, 0xa

    .line 32
    .line 33
    invoke-direct {v1, p0, p1, v2}, Lhrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    return-object p1
.end method

.method public final synthetic c(Landroid/view/View;Ljava/lang/Boolean;)Ljava/lang/Boolean;
    .locals 0

    .line 1
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0, p1}, Lqxi;->f(Landroid/view/View;)V

    .line 11
    .line 12
    .line 13
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 14
    .line 15
    :goto_0
    return-object p0
.end method

.method protected final g(Landroid/view/View;Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-static {}, Lqyi;->v()Lqye;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Lqye;->F(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, p2}, Lqye;->e(Landroid/view/View;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Lqye;->a()Lqye;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-virtual {p1}, Lqye;->b()Lqye;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const/4 v0, 0x1

    .line 20
    invoke-virtual {p1, v0}, Lqye;->B(Z)V

    .line 21
    .line 22
    .line 23
    sget-object v1, Lqyf;->a:Lqyf;

    .line 24
    .line 25
    iput-object v1, p1, Lqye;->i:Lqyf;

    .line 26
    .line 27
    iput-object v1, p1, Lqye;->j:Lqyf;

    .line 28
    .line 29
    invoke-virtual {p1, v0}, Lqye;->o(Z)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lhzw;->v:Lqxg;

    .line 33
    .line 34
    iput-object v0, p1, Lqye;->h:Lqxg;

    .line 35
    .line 36
    new-instance v0, Lhzv;

    .line 37
    .line 38
    invoke-direct {v0, p0, p2}, Lhzv;-><init>(Lhzw;Landroid/view/View;)V

    .line 39
    .line 40
    .line 41
    iput-object v0, p1, Lqye;->d:Lqxc;

    .line 42
    .line 43
    invoke-virtual {p1}, Lqye;->c()Lqyi;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    iget-object p0, p0, Lhzw;->r:Lqxf;

    .line 48
    .line 49
    invoke-interface {p0, p1}, Lqxf;->v(Lqyi;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method
