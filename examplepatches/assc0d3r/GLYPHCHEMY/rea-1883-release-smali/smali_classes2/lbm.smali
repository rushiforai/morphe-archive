.class final Llbm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llbr;


# instance fields
.field final synthetic a:Llbo;

.field private final b:Ljava/lang/String;

.field private final c:Lwzp;

.field private d:I


# direct methods
.method public constructor <init>(Llbo;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llbm;->a:Llbo;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance p1, Lwzp;

    .line 10
    .line 11
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Llbm;->c:Lwzp;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput p1, p0, Llbm;->d:I

    .line 18
    .line 19
    iput-object p2, p0, Llbm;->b:Ljava/lang/String;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final a()Llbs;
    .locals 4

    .line 1
    new-instance v0, Llbl;

    .line 2
    .line 3
    iget-object v1, p0, Llbm;->c:Lwzp;

    .line 4
    .line 5
    iget-object v2, p0, Llbm;->a:Llbo;

    .line 6
    .line 7
    iget-object v3, p0, Llbm;->b:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v1}, Lwzp;->e()Lwzu;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget p0, p0, Llbm;->d:I

    .line 14
    .line 15
    invoke-direct {v0, v2, v3, v1, p0}, Llbl;-><init>(Llbo;Ljava/lang/String;Lwzu;I)V

    .line 16
    .line 17
    .line 18
    return-object v0
.end method

.method public final b(Ljava/lang/String;Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Llbm;->c:Lwzp;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lwzp;->g(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(I)V
    .locals 0

    .line 1
    iput p1, p0, Llbm;->d:I

    .line 2
    .line 3
    return-void
.end method
