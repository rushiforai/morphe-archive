.class public final Lmub;
.super Lbwb;
.source "PG"


# instance fields
.field final synthetic a:I

.field final synthetic b:Lmuc;


# direct methods
.method public constructor <init>(Lmuc;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmub;->a:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmub;->b:Lmuc;

    .line 7
    .line 8
    invoke-direct {p0}, Lbwb;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)F
    .locals 0

    .line 1
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;

    .line 2
    .line 3
    iget p1, p1, Ltob;->m:F

    .line 4
    .line 5
    iget p0, p0, Lmub;->a:I

    .line 6
    .line 7
    int-to-float p0, p0

    .line 8
    mul-float/2addr p1, p0

    .line 9
    return p1
.end method

.method public final bridge synthetic b(Ljava/lang/Object;F)V
    .locals 0

    .line 1
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/ScaledXViewHolder;

    .line 2
    .line 3
    iget-object p1, p0, Lmub;->b:Lmuc;

    .line 4
    .line 5
    iget p0, p0, Lmub;->a:I

    .line 6
    .line 7
    int-to-float p0, p0

    .line 8
    div-float/2addr p2, p0

    .line 9
    invoke-virtual {p1, p2}, Lmuc;->a(F)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
