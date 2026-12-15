.class final Lfjg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsmi;


# instance fields
.field final synthetic a:Lmrd;

.field final synthetic b:Lfjh;


# direct methods
.method public constructor <init>(Lfjh;Lmrd;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfjg;->a:Lmrd;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfjg;->b:Lfjh;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Landroid/view/inputmethod/EditorInfo;
    .locals 0

    .line 1
    iget-object p0, p0, Lfjg;->b:Lfjh;

    .line 2
    .line 3
    iget-object p0, p0, Lfjh;->j:Loki;

    .line 4
    .line 5
    invoke-virtual {p0}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final b()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lfjg;->a:Lmrd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()Lpfg;
    .locals 1

    .line 1
    sget-object v0, Lpgb;->b:Lpgb;

    .line 2
    .line 3
    invoke-static {v0}, Lpgc;->a(Lpgb;)Lpgc;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lfjg;->b:Lfjh;

    .line 8
    .line 9
    iget-object p0, p0, Lfjh;->j:Loki;

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Loki;->x(Lpgc;)Lpfg;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final d()Lpvz;
    .locals 0

    .line 1
    iget-object p0, p0, Lfjg;->b:Lfjh;

    .line 2
    .line 3
    iget-object p0, p0, Lfjh;->j:Loki;

    .line 4
    .line 5
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final e()Lqhw;
    .locals 0

    .line 1
    iget-object p0, p0, Lfjg;->b:Lfjh;

    .line 2
    .line 3
    iget-object p0, p0, Lfjh;->i:Lqhw;

    .line 4
    .line 5
    return-object p0
.end method

.method public final f(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lfjg;->b:Lfjh;

    .line 2
    .line 3
    iget-object p0, p0, Lfjh;->j:Loki;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
