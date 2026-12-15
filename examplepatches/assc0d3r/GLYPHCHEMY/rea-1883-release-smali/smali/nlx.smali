.class final Lnlx;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lnlz;


# direct methods
.method public constructor <init>(Lnlz;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnlx;->a:Lnlz;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final d(Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lnlx;->a:Lnlz;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    iput-object p1, p0, Lnlz;->n:Landroid/graphics/Point;

    .line 5
    .line 6
    return-void
.end method
