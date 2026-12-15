.class final Lncl;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Z

.field private c:Z

.field private final d:Lnck;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/actionkey/ActionKeyExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lncl;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lnck;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lnck;-><init>(Lncl;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lncl;->d:Lnck;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final c()V
    .locals 1

    .line 1
    iget-object v0, p0, Lncl;->d:Lnck;

    .line 2
    .line 3
    invoke-virtual {v0}, Lplm;->d()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lncl;->b:Z

    .line 8
    .line 9
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lncl;->b:Z

    .line 2
    .line 3
    const/16 v1, -0x272a

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean v0, p0, Lncl;->c:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/16 v1, -0x2729

    .line 12
    .line 13
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-wide/high16 v2, 0x8000000000000L

    .line 18
    .line 19
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    iput-boolean p3, p0, Lncl;->c:Z

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    return p0
.end method

.method public final gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 0

    .line 1
    iget-boolean p1, p0, Lncl;->b:Z

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-boolean p0, p0, Lncl;->c:Z

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const-wide/high16 p0, 0x8000000000000L

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const-wide/16 p0, 0x0

    .line 13
    .line 14
    :goto_0
    return-wide p0
.end method

.method public final hp()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lncl;->b:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lncl;->e()V

    .line 5
    .line 6
    .line 7
    invoke-super {p0}, Lojv;->hp()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method protected final if()V
    .locals 1

    .line 1
    iget-object p0, p0, Lncl;->d:Lnck;

    .line 2
    .line 3
    sget-object v0, Lyav;->a:Lyav;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lplm;->c(Ljava/util/concurrent/Executor;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iput-boolean p2, p0, Lncl;->c:Z

    .line 4
    .line 5
    invoke-virtual {p0}, Lncl;->e()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
