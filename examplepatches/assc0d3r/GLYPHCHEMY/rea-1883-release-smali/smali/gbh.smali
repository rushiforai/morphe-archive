.class public final Lgbh;
.super Lnqf;
.source "PG"


# instance fields
.field final synthetic a:Z

.field final synthetic b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;


# direct methods
.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Z)V
    .locals 0

    .line 1
    iput-boolean p2, p0, Lgbh;->a:Z

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgbh;->b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 7
    .line 8
    const-string p1, "check-main-lm"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Lnqf;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    new-instance v3, Ladxy;

    .line 2
    .line 3
    iget-object v0, p0, Lgbh;->b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 4
    .line 5
    invoke-direct {v3, v0}, Ladxy;-><init>(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 9
    .line 10
    iget-object v4, v1, Lgba;->g:Lgct;

    .line 11
    .line 12
    iget-boolean v2, p0, Lgbh;->a:Z

    .line 13
    .line 14
    new-instance v0, Lmud;

    .line 15
    .line 16
    const/4 v5, 0x1

    .line 17
    invoke-direct/range {v0 .. v5}, Lmud;-><init>(Lgba;ZLadxy;Lgct;I)V

    .line 18
    .line 19
    .line 20
    iget-object p0, v1, Lgba;->j:Lyce;

    .line 21
    .line 22
    invoke-interface {p0, v0}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method
