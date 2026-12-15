.class final Livo;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Livr;


# direct methods
.method public constructor <init>(Livr;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Livo;->a:Livr;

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
    iget-object p0, p0, Livo;->a:Livr;

    .line 2
    .line 3
    iget-boolean p1, p0, Livr;->c:Z

    .line 4
    .line 5
    const/4 p2, 0x0

    .line 6
    iput-boolean p2, p0, Livr;->c:Z

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Livr;->c(Z)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
