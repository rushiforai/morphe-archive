.class final Lhmu;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lhmw;


# direct methods
.method public constructor <init>(Lhmw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhmu;->a:Lhmw;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhmu;->a:Lhmw;

    .line 2
    .line 3
    iget-boolean p1, p0, Lhmw;->c:Z

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-boolean p1, p0, Lhmw;->c:Z

    .line 9
    .line 10
    invoke-virtual {p0}, Lhmw;->e()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0}, Lhmw;->c()V

    .line 15
    .line 16
    .line 17
    :goto_0
    return-void
.end method
