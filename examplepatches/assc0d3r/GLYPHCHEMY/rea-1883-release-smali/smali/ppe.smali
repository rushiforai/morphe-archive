.class public final Lppe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Ltpf;


# static fields
.field private static final q:Lxhg;

.field private static final r:Locc;

.field private static final s:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lpnq;

.field public final c:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

.field public final d:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

.field public final e:Lpnp;

.field public f:Landroid/view/inputmethod/EditorInfo;

.field public final g:[Lqmk;

.field public final h:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

.field public final i:Lqzl;

.field public j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public k:Lqmk;

.field public l:Z

.field public m:Z

.field public n:Landroid/view/MotionEvent;

.field public o:J

.field public p:Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinMotionEventHandler;

.field private final t:[Z

.field private u:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/impl/MotionEventHandlerManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lppe;->q:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "MotionEventHandlerManager"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lppe;->r:Locc;

    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    new-array v0, v0, [Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 20
    .line 21
    const-class v1, Lcom/google/android/libraries/inputmethod/motioneventhandler/BasicMotionEventHandler;

    .line 22
    .line 23
    new-instance v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 24
    .line 25
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    const/4 v3, 0x0

    .line 30
    const/4 v4, 0x0

    .line 31
    invoke-direct {v2, v1, v3, v4}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;-><init>(Ljava/lang/String;Ljava/lang/String;Z)V

    .line 32
    .line 33
    .line 34
    aput-object v2, v0, v4

    .line 35
    .line 36
    sput-object v0, Lppe;->s:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 37
    .line 38
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;Lpnp;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lppe;->u:I

    .line 6
    .line 7
    iput-object p1, p0, Lppe;->a:Landroid/content/Context;

    .line 8
    .line 9
    iput-object p2, p0, Lppe;->b:Lpnq;

    .line 10
    .line 11
    iput-object p3, p0, Lppe;->c:Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;

    .line 12
    .line 13
    iput-object p4, p0, Lppe;->d:Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;

    .line 14
    .line 15
    iput-object p5, p0, Lppe;->e:Lpnp;

    .line 16
    .line 17
    iget-object p1, p4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->i:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    array-length p2, p1

    .line 22
    if-gtz p2, :cond_1

    .line 23
    .line 24
    :cond_0
    sget-object p1, Lppe;->s:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 25
    .line 26
    :cond_1
    iput-object p1, p0, Lppe;->h:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 27
    .line 28
    new-instance p2, Lfhm;

    .line 29
    .line 30
    const/16 p3, 0xc

    .line 31
    .line 32
    invoke-direct {p2, p0, p3}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    iput-object p2, p0, Lppe;->i:Lqzl;

    .line 36
    .line 37
    array-length p1, p1

    .line 38
    new-array p2, p1, [Lqmk;

    .line 39
    .line 40
    iput-object p2, p0, Lppe;->g:[Lqmk;

    .line 41
    .line 42
    new-array p1, p1, [Z

    .line 43
    .line 44
    iput-object p1, p0, Lppe;->t:[Z

    .line 45
    .line 46
    return-void
.end method

.method private final o(Landroid/view/MotionEvent;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x3

    .line 9
    if-eq p1, v0, :cond_0

    .line 10
    .line 11
    const/16 v0, 0xa

    .line 12
    .line 13
    if-ne p1, v0, :cond_1

    .line 14
    .line 15
    :cond_0
    const/4 p1, 0x0

    .line 16
    iput-object p1, p0, Lppe;->k:Lqmk;

    .line 17
    .line 18
    const/4 p1, 0x0

    .line 19
    iput-boolean p1, p0, Lppe;->l:Z

    .line 20
    .line 21
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/MotionEvent;)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lppe;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    sget-object v1, Lppe;->r:Locc;

    .line 10
    .line 11
    const-string v2, "MotionEventHandlerHandler Handle Event: "

    .line 12
    .line 13
    invoke-static {v0, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v1, v2}, Locc;->e(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    const/16 v2, 0x9

    .line 24
    .line 25
    if-eq v0, v2, :cond_1

    .line 26
    .line 27
    if-eq v0, v1, :cond_0

    .line 28
    .line 29
    const/4 v1, 0x6

    .line 30
    if-ne v0, v1, :cond_2

    .line 31
    .line 32
    :cond_0
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 33
    .line 34
    .line 35
    move-result-wide v0

    .line 36
    iput-wide v0, p0, Lppe;->o:J

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    iput-boolean v1, p0, Lppe;->l:Z

    .line 40
    .line 41
    :cond_2
    :goto_0
    iget-boolean v0, p0, Lppe;->l:Z

    .line 42
    .line 43
    if-eqz v0, :cond_6

    .line 44
    .line 45
    const/4 v0, 0x0

    .line 46
    :goto_1
    iget-object v1, p0, Lppe;->g:[Lqmk;

    .line 47
    .line 48
    array-length v1, v1

    .line 49
    if-ge v0, v1, :cond_5

    .line 50
    .line 51
    invoke-virtual {p0, v0}, Lppe;->i(I)Lqmk;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    if-eqz v1, :cond_4

    .line 56
    .line 57
    iget-object v2, p0, Lppe;->k:Lqmk;

    .line 58
    .line 59
    if-eqz v2, :cond_3

    .line 60
    .line 61
    if-eq v2, v1, :cond_3

    .line 62
    .line 63
    invoke-interface {v1}, Lqmk;->gH()Z

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    if-eqz v2, :cond_4

    .line 68
    .line 69
    :cond_3
    invoke-interface {v1, p1}, Lqmk;->g(Landroid/view/MotionEvent;)V

    .line 70
    .line 71
    .line 72
    iget-boolean v1, p0, Lppe;->m:Z

    .line 73
    .line 74
    if-eqz v1, :cond_5

    .line 75
    .line 76
    :cond_4
    add-int/lit8 v0, v0, 0x1

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_5
    invoke-direct {p0, p1}, Lppe;->o(Landroid/view/MotionEvent;)V

    .line 80
    .line 81
    .line 82
    :cond_6
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput v0, p0, Lppe;->u:I

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    :goto_0
    iget-object v1, p0, Lppe;->g:[Lqmk;

    .line 6
    .line 7
    array-length v1, v1

    .line 8
    if-ge v0, v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lppe;->i(I)Lqmk;

    .line 11
    .line 12
    .line 13
    add-int/lit8 v0, v0, 0x1

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    iput v0, p0, Lppe;->u:I

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    :goto_0
    iget-object v1, p0, Lppe;->g:[Lqmk;

    .line 6
    .line 7
    array-length v1, v1

    .line 8
    if-ge v0, v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lppe;->i(I)Lqmk;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {v1}, Lqmk;->j()V

    .line 17
    .line 18
    .line 19
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    return-void
.end method

.method public final close()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lppe;->m()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lppe;->k()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lppe;->j()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    :goto_0
    iget-object v1, p0, Lppe;->g:[Lqmk;

    .line 12
    .line 13
    array-length v2, v1

    .line 14
    if-ge v0, v2, :cond_0

    .line 15
    .line 16
    aget-object v2, v1, v0

    .line 17
    .line 18
    invoke-static {v2}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 19
    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    aput-object v2, v1, v0

    .line 23
    .line 24
    add-int/lit8 v0, v0, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lppe;->g:[Lqmk;

    .line 3
    .line 4
    array-length v1, v1

    .line 5
    if-ge v0, v1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lppe;->i(I)Lqmk;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-interface {v1}, Lqmk;->A()V

    .line 14
    .line 15
    .line 16
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    return-void
.end method

.method public final dB()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lppe;->b:Lpnq;

    .line 2
    .line 3
    invoke-interface {p0}, Lpnq;->dB()Lmrd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lmrd;->c:Lmrd;

    .line 10
    .line 11
    :cond_0
    return-object p0
.end method

.method public final e(ZIIII)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lppe;->g:[Lqmk;

    .line 3
    .line 4
    array-length v1, v1

    .line 5
    if-ge v0, v1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lppe;->i(I)Lqmk;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    move v2, p1

    .line 12
    move v3, p2

    .line 13
    move v4, p3

    .line 14
    move v5, p4

    .line 15
    move v6, p5

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface/range {v1 .. v6}, Lqmk;->k(ZIIII)V

    .line 19
    .line 20
    .line 21
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 22
    .line 23
    move p1, v2

    .line 24
    move p2, v3

    .line 25
    move p3, v4

    .line 26
    move p4, v5

    .line 27
    move p5, v6

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    return-void
.end method

.method public final f(Landroid/view/MotionEvent;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lppe;->j()V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lppe;->n:Landroid/view/MotionEvent;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final h(Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    iget-object v0, p0, Lppe;->k:Lqmk;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lqmk;->B(Landroid/view/MotionEvent;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-direct {p0, p1}, Lppe;->o(Landroid/view/MotionEvent;)V

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public final i(I)Lqmk;
    .locals 13

    .line 1
    iget-object v0, p0, Lppe;->t:[Z

    .line 2
    .line 3
    aget-boolean v0, v0, p1

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    iget-object v0, p0, Lppe;->g:[Lqmk;

    .line 9
    .line 10
    aget-object v0, v0, p1

    .line 11
    .line 12
    if-nez v0, :cond_3

    .line 13
    .line 14
    iget-object v0, p0, Lppe;->h:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 15
    .line 16
    aget-object v0, v0, p1

    .line 17
    .line 18
    new-instance v2, Lppd;

    .line 19
    .line 20
    invoke-direct {v2, p0}, Lppd;-><init>(Lppe;)V

    .line 21
    .line 22
    .line 23
    iget-object v3, p0, Lppe;->a:Landroid/content/Context;

    .line 24
    .line 25
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->a:Ljava/lang/String;

    .line 26
    .line 27
    :try_start_0
    const-class v5, Lqmi;

    .line 28
    .line 29
    invoke-static {v3, v5}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    check-cast v5, Lqmi;

    .line 34
    .line 35
    invoke-interface {v5}, Lqmi;->bo()Llut;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    iget-object v5, v5, Llut;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v5, Lwze;

    .line 42
    .line 43
    invoke-virtual {v5, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    check-cast v4, Lactd;

    .line 48
    .line 49
    if-eqz v4, :cond_0

    .line 50
    .line 51
    invoke-interface {v4}, Lactd;->get()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    check-cast v4, Lqmj;

    .line 56
    .line 57
    invoke-interface {v4, v3, v2}, Lqmj;->a(Landroid/content/Context;Lqml;)Lqmk;

    .line 58
    .line 59
    .line 60
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 61
    :catch_0
    :cond_0
    const-string v3, "newHandlerInstance"

    .line 62
    .line 63
    const-string v4, "com/google/android/libraries/inputmethod/keyboard/impl/MotionEventHandlerManager"

    .line 64
    .line 65
    const-string v5, "MotionEventHandlerManager.java"

    .line 66
    .line 67
    if-eqz v1, :cond_1

    .line 68
    .line 69
    sget-object v6, Lppe;->q:Lxhg;

    .line 70
    .line 71
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    check-cast v7, Lxhd;

    .line 76
    .line 77
    const/16 v8, 0x23e

    .line 78
    .line 79
    invoke-interface {v7, v4, v3, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    check-cast v7, Lxhd;

    .line 84
    .line 85
    iget-object v8, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->a:Ljava/lang/String;

    .line 86
    .line 87
    const-string v9, "Created handler instance from HiltMotionEventHandlerFactory %s"

    .line 88
    .line 89
    invoke-interface {v7, v9, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_1
    iget-object v1, p0, Lppe;->a:Landroid/content/Context;

    .line 94
    .line 95
    invoke-virtual {v1}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    iget-object v7, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->a:Ljava/lang/String;

    .line 100
    .line 101
    const/4 v8, 0x2

    .line 102
    new-array v9, v8, [Ljava/lang/Class;

    .line 103
    .line 104
    const-class v10, Landroid/content/Context;

    .line 105
    .line 106
    const/4 v11, 0x0

    .line 107
    aput-object v10, v9, v11

    .line 108
    .line 109
    const-class v10, Lqml;

    .line 110
    .line 111
    const/4 v12, 0x1

    .line 112
    aput-object v10, v9, v12

    .line 113
    .line 114
    new-array v8, v8, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object v1, v8, v11

    .line 117
    .line 118
    aput-object v2, v8, v12

    .line 119
    .line 120
    const-class v1, Lqmk;

    .line 121
    .line 122
    invoke-static {v6, v1, v7, v9, v8}, Lslw;->D(Ljava/lang/ClassLoader;Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    check-cast v1, Lqmk;

    .line 127
    .line 128
    sget-object v6, Lppe;->q:Lxhg;

    .line 129
    .line 130
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 131
    .line 132
    .line 133
    move-result-object v8

    .line 134
    check-cast v8, Lxhd;

    .line 135
    .line 136
    const/16 v9, 0x24a

    .line 137
    .line 138
    invoke-interface {v8, v4, v3, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object v8

    .line 142
    check-cast v8, Lxhd;

    .line 143
    .line 144
    const-string v9, "Created handler instance from reflection %s: %s"

    .line 145
    .line 146
    invoke-interface {v8, v9, v7, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    :goto_0
    if-eqz v1, :cond_2

    .line 150
    .line 151
    iput-object v1, v2, Lppd;->a:Lqmk;

    .line 152
    .line 153
    goto :goto_1

    .line 154
    :cond_2
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    check-cast v2, Lxhd;

    .line 159
    .line 160
    const/16 v6, 0x250

    .line 161
    .line 162
    invoke-interface {v2, v4, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    check-cast v2, Lxhd;

    .line 167
    .line 168
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->a:Ljava/lang/String;

    .line 169
    .line 170
    const-string v3, "Failed to load class %s"

    .line 171
    .line 172
    invoke-interface {v2, v3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    :goto_1
    iget-object p0, p0, Lppe;->g:[Lqmk;

    .line 176
    .line 177
    aput-object v1, p0, p1

    .line 178
    .line 179
    goto :goto_2

    .line 180
    :cond_3
    move-object v1, v0

    .line 181
    :cond_4
    :goto_2
    return-object v1
.end method

.method public final j()V
    .locals 1

    .line 1
    iget-object v0, p0, Lppe;->n:Landroid/view/MotionEvent;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/MotionEvent;->recycle()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lppe;->n:Landroid/view/MotionEvent;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final k()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lppe;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    invoke-virtual {p0}, Lppe;->m()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Lppe;->m:Z

    .line 10
    .line 11
    move v1, v0

    .line 12
    :goto_0
    iget-object v2, p0, Lppe;->g:[Lqmk;

    .line 13
    .line 14
    array-length v2, v2

    .line 15
    if-ge v1, v2, :cond_1

    .line 16
    .line 17
    invoke-virtual {p0, v1}, Lppe;->i(I)Lqmk;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-interface {v2}, Lqmk;->f()V

    .line 24
    .line 25
    .line 26
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    invoke-virtual {p0}, Lppe;->j()V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Lppe;->a:Landroid/content/Context;

    .line 33
    .line 34
    iget-object v2, p0, Lppe;->h:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 35
    .line 36
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    array-length v3, v2

    .line 41
    :goto_1
    if-ge v0, v3, :cond_3

    .line 42
    .line 43
    aget-object v4, v2, v0

    .line 44
    .line 45
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->b:Ljava/lang/String;

    .line 46
    .line 47
    if-eqz v4, :cond_2

    .line 48
    .line 49
    iget-object v5, p0, Lppe;->i:Lqzl;

    .line 50
    .line 51
    invoke-virtual {v1, v5, v4}, Lqzm;->ai(Lqzl;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    add-int/lit8 v0, v0, 0x1

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_3
    return-void
.end method

.method public final l(Lqzm;IZ)V
    .locals 9

    .line 1
    iget-object v0, p0, Lppe;->h:[Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;

    .line 2
    .line 3
    aget-object v0, v0, p2

    .line 4
    .line 5
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->b:Ljava/lang/String;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    move p1, v2

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v3, 0x0

    .line 13
    invoke-virtual {p1, v1, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef$MotionEventHandlerInfo;->c:Z

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    xor-int/lit8 p1, p1, 0x1

    .line 22
    .line 23
    :cond_1
    :goto_0
    iget-object v0, p0, Lppe;->t:[Z

    .line 24
    .line 25
    aget-boolean v1, v0, p2

    .line 26
    .line 27
    if-eq v1, p1, :cond_8

    .line 28
    .line 29
    if-eqz p3, :cond_2

    .line 30
    .line 31
    invoke-virtual {p0}, Lppe;->m()V

    .line 32
    .line 33
    .line 34
    :cond_2
    aput-boolean p1, v0, p2

    .line 35
    .line 36
    if-nez p1, :cond_4

    .line 37
    .line 38
    iget-object p1, p0, Lppe;->g:[Lqmk;

    .line 39
    .line 40
    aget-object p3, p1, p2

    .line 41
    .line 42
    if-eqz p3, :cond_8

    .line 43
    .line 44
    invoke-static {p3}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 45
    .line 46
    .line 47
    iget-object p3, p0, Lppe;->p:Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinMotionEventHandler;

    .line 48
    .line 49
    aget-object v0, p1, p2

    .line 50
    .line 51
    const/4 v1, 0x0

    .line 52
    if-ne p3, v0, :cond_3

    .line 53
    .line 54
    iput-object v1, p0, Lppe;->p:Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinMotionEventHandler;

    .line 55
    .line 56
    :cond_3
    aput-object v1, p1, p2

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_4
    invoke-virtual {p0, p2}, Lppe;->i(I)Lqmk;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    if-eqz v3, :cond_8

    .line 64
    .line 65
    iget-object p1, p0, Lppe;->j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 66
    .line 67
    invoke-interface {v3, p1}, Lqmk;->o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 68
    .line 69
    .line 70
    iget-object p1, p0, Lppe;->p:Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinMotionEventHandler;

    .line 71
    .line 72
    if-nez p1, :cond_5

    .line 73
    .line 74
    instance-of p1, v3, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinMotionEventHandler;

    .line 75
    .line 76
    if-eqz p1, :cond_5

    .line 77
    .line 78
    move-object p1, v3

    .line 79
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinMotionEventHandler;

    .line 80
    .line 81
    iput-object p1, p0, Lppe;->p:Lcom/google/android/apps/inputmethod/libs/latin5/handler/LatinMotionEventHandler;

    .line 82
    .line 83
    :cond_5
    iget-boolean p1, p0, Lppe;->m:Z

    .line 84
    .line 85
    if-eqz p1, :cond_6

    .line 86
    .line 87
    invoke-interface {v3}, Lqmk;->d()V

    .line 88
    .line 89
    .line 90
    :cond_6
    iget p1, p0, Lppe;->u:I

    .line 91
    .line 92
    if-ne p1, v2, :cond_7

    .line 93
    .line 94
    iget-object p0, p0, Lppe;->j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 95
    .line 96
    invoke-virtual {p0}, Landroid/view/View;->getLeft()I

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    invoke-virtual {p0}, Landroid/view/View;->getTop()I

    .line 101
    .line 102
    .line 103
    move-result v6

    .line 104
    invoke-virtual {p0}, Landroid/view/View;->getRight()I

    .line 105
    .line 106
    .line 107
    move-result v7

    .line 108
    invoke-virtual {p0}, Landroid/view/View;->getBottom()I

    .line 109
    .line 110
    .line 111
    move-result v8

    .line 112
    const/4 v4, 0x1

    .line 113
    invoke-interface/range {v3 .. v8}, Lqmk;->k(ZIIII)V

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_7
    const/4 p0, 0x2

    .line 118
    if-ne p1, p0, :cond_8

    .line 119
    .line 120
    invoke-interface {v3}, Lqmk;->j()V

    .line 121
    .line 122
    .line 123
    :cond_8
    :goto_1
    return-void
.end method

.method public final m()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Lppe;->g:[Lqmk;

    .line 4
    .line 5
    array-length v2, v2

    .line 6
    if-ge v1, v2, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, v1}, Lppe;->i(I)Lqmk;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    invoke-interface {v2}, Lqmk;->n()V

    .line 15
    .line 16
    .line 17
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    iput-boolean v0, p0, Lppe;->l:Z

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    iput-object v1, p0, Lppe;->k:Lqmk;

    .line 24
    .line 25
    iput v0, p0, Lppe;->u:I

    .line 26
    .line 27
    return-void
.end method

.method public final n(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lppe;->j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lppe;->m()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iput-object p1, p0, Lppe;->j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    :goto_0
    iget-object v0, p0, Lppe;->g:[Lqmk;

    .line 14
    .line 15
    array-length v0, v0

    .line 16
    if-ge p1, v0, :cond_2

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lppe;->i(I)Lqmk;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    iget-object v1, p0, Lppe;->j:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 25
    .line 26
    invoke-interface {v0, v1}, Lqmk;->o(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    add-int/lit8 p1, p1, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_2
    return-void
.end method
