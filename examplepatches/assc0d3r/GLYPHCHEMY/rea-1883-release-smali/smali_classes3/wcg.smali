.class final Lwcg;
.super Lbku;
.source "PG"


# instance fields
.field final synthetic a:Lwcj;

.field final synthetic b:Lwci;


# direct methods
.method public constructor <init>(Lwci;Lwcj;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lwcg;->a:Lwcj;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lwcg;->b:Lwci;

    .line 7
    .line 8
    invoke-direct {p0}, Lbku;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lwcg;->b:Lwci;

    .line 2
    .line 3
    invoke-static {v0}, Lwci;->f(Lwci;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lwcg;->a:Lwcj;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lwcj;->a(I)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final b(Landroid/graphics/Typeface;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lwcg;->b:Lwci;

    .line 2
    .line 3
    iget v1, v0, Lwci;->d:I

    .line 4
    .line 5
    invoke-static {p1, v1}, Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iput-object p1, v0, Lwci;->m:Landroid/graphics/Typeface;

    .line 10
    .line 11
    invoke-static {v0}, Lwci;->f(Lwci;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lwcg;->a:Lwcj;

    .line 15
    .line 16
    iget-object p1, v0, Lwci;->m:Landroid/graphics/Typeface;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    invoke-virtual {p0, p1, v0}, Lwcj;->b(Landroid/graphics/Typeface;Z)V

    .line 20
    .line 21
    .line 22
    return-void
.end method
