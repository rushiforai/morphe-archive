.class final Lqdg;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lqdh;


# direct methods
.method public constructor <init>(Lqdh;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqdg;->a:Lqdh;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 1

    .line 1
    iget-object p0, p0, Lqdg;->a:Lqdh;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-boolean v0, p0, Lqdh;->e:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lqdh;->c()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqdg;->a:Lqdh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lqdh;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
