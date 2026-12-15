.class public final Lgzr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field public static final b:Lj$/time/Duration;

.field public static final c:Lojj;

.field public static final d:Lojj;


# instance fields
.field public e:Landroid/view/View;

.field public final f:Lycf;

.field public final g:Lpnq;

.field public h:Lycb;

.field public final i:Ljava/lang/Runnable;

.field private final j:Lorg;

.field private final k:Lpgl;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Lski;->b:Lj$/time/Duration;

    .line 2
    .line 3
    sput-object v0, Lgzr;->a:Lj$/time/Duration;

    .line 4
    .line 5
    sget-object v0, Lski;->a:Lj$/time/Duration;

    .line 6
    .line 7
    sput-object v0, Lgzr;->b:Lj$/time/Duration;

    .line 8
    .line 9
    const-wide/16 v0, 0x1

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    new-instance v0, Lqey;

    .line 15
    .line 16
    const/16 v1, 0x43

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    const v3, 0x7fffffff

    .line 20
    .line 21
    .line 22
    invoke-direct {v0, v1, v2, v2, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lgzr;->c:Lojj;

    .line 30
    .line 31
    new-instance v0, Lqey;

    .line 32
    .line 33
    const/16 v1, -0x2747

    .line 34
    .line 35
    invoke-direct {v0, v1, v2, v2, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Lgzr;->d:Lojj;

    .line 43
    .line 44
    return-void
.end method

.method public constructor <init>(Lpnq;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lnqi;->b:Lnqi;

    .line 5
    .line 6
    iput-object v0, p0, Lgzr;->f:Lycf;

    .line 7
    .line 8
    sget-object v1, Lybx;->a:Lycb;

    .line 9
    .line 10
    iput-object v1, p0, Lgzr;->h:Lycb;

    .line 11
    .line 12
    new-instance v1, Lghc;

    .line 13
    .line 14
    const/16 v2, 0x10

    .line 15
    .line 16
    invoke-direct {v1, p0, v2}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lgzr;->i:Ljava/lang/Runnable;

    .line 20
    .line 21
    new-instance v1, Lorg;

    .line 22
    .line 23
    new-instance v2, Lghc;

    .line 24
    .line 25
    const/16 v3, 0x11

    .line 26
    .line 27
    invoke-direct {v2, p0, v3}, Lghc;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-direct {v1, v2, v0}, Lorg;-><init>(Ljava/lang/Runnable;Lycf;)V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lgzr;->j:Lorg;

    .line 34
    .line 35
    new-instance v0, Lgzq;

    .line 36
    .line 37
    invoke-direct {v0, p0}, Lgzq;-><init>(Lgzr;)V

    .line 38
    .line 39
    .line 40
    iput-object v0, p0, Lgzr;->k:Lpgl;

    .line 41
    .line 42
    iput-object p1, p0, Lgzr;->g:Lpnq;

    .line 43
    .line 44
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object p0, p0, Lgzr;->h:Lycb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lgzr;->a()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lgzr;->e:Landroid/view/View;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lgzr;->e:Landroid/view/View;

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lgzr;->e:Landroid/view/View;

    .line 18
    .line 19
    :cond_0
    iget-object p0, p0, Lgzr;->k:Lpgl;

    .line 20
    .line 21
    invoke-virtual {p0}, Lpgl;->j()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final c(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lgzr;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq v0, p1, :cond_0

    .line 7
    .line 8
    const/16 p1, 0x8

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p1, 0x0

    .line 12
    :goto_0
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 13
    .line 14
    .line 15
    :cond_1
    return-void
.end method

.method public final d(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 2

    .line 1
    const v0, 0x7f0b02c5

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lgzr;->e:Landroid/view/View;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    const v0, 0x7f0b0699

    .line 13
    .line 14
    .line 15
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {p1, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x1

    .line 21
    invoke-virtual {p0, v0}, Lgzr;->c(Z)V

    .line 22
    .line 23
    .line 24
    new-instance v0, Leyp;

    .line 25
    .line 26
    const/4 v1, 0x5

    .line 27
    invoke-direct {v0, p0, v1}, Leyp;-><init>(Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 31
    .line 32
    .line 33
    new-instance v0, Lgzg;

    .line 34
    .line 35
    const/4 v1, 0x2

    .line 36
    invoke-direct {v0, p0, v1}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method
