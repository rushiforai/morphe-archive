.class public final Lqjp;
.super Lqip;
.source "PG"


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 4

    .line 1
    new-instance v0, Llgb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "LATIN_IME"

    .line 5
    .line 6
    invoke-direct {v0, p1, v2, v1}, Llgb;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    new-instance v1, Llgt;

    .line 10
    .line 11
    const/16 v2, 0x400

    .line 12
    .line 13
    const-string v3, "GOOGLE_KEYBOARD_COUNTERS"

    .line 14
    .line 15
    invoke-direct {v1, v0, v3, v2}, Llgt;-><init>(Llgb;Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    invoke-direct {p0, p1, v0, v1}, Lqip;-><init>(Landroid/content/Context;Llgb;Llgt;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final f(Lxqz;IJJ)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p1, v0}, Laavp;->g(Laayx;)I

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    iget-object p1, p0, Lqjp;->c:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {p1}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iget-object p1, p1, Lqjq;->a:Lxtr;

    .line 15
    .line 16
    sget-object v0, Lxqz;->a:Lxqz;

    .line 17
    .line 18
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v1, Lxqz;

    .line 28
    .line 29
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iput-object p1, v1, Lxqz;->E:Lxtr;

    .line 33
    .line 34
    iget p1, v1, Lxqz;->b:I

    .line 35
    .line 36
    const/high16 v2, 0x40000000    # 2.0f

    .line 37
    .line 38
    or-int/2addr p1, v2

    .line 39
    iput p1, v1, Lxqz;->b:I

    .line 40
    .line 41
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Lxqz;

    .line 46
    .line 47
    :cond_0
    invoke-super/range {p0 .. p6}, Lqip;->f(Lxqz;IJJ)V

    .line 48
    .line 49
    .line 50
    return-void
.end method

.method protected final j()Lqjs;
    .locals 1

    .line 1
    iget-object p0, p0, Lqjp;->c:Landroid/content/Context;

    .line 2
    .line 3
    new-instance v0, Lqjs;

    .line 4
    .line 5
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-direct {v0, p0}, Lqjs;-><init>(Lqzm;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
