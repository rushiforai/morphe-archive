.class final Ljoi;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Ljok;


# direct methods
.method public constructor <init>(Ljok;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljoi;->a:Ljok;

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
    if-eqz p3, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Ljoi;->a:Ljok;

    .line 4
    .line 5
    invoke-static {p0}, Ljok;->k(Ljok;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method
