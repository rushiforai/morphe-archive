.class public final Lmiy;
.super Lmjd;
.source "PG"


# instance fields
.field final synthetic a:Lmja;

.field final synthetic b:Lmjj;


# direct methods
.method public constructor <init>(Lmja;Llhc;Lmjj;)V
    .locals 0

    .line 1
    iput-object p3, p0, Lmiy;->b:Lmjj;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmiy;->a:Lmja;

    .line 7
    .line 8
    invoke-direct {p0, p2}, Lmjd;-><init>(Llhc;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic c(Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lmiy;->a:Lmja;

    .line 2
    .line 3
    iget-object p1, p1, Lljl;->e:Lljd;

    .line 4
    .line 5
    check-cast p1, Lmje;

    .line 6
    .line 7
    iget-object v0, p0, Lmiy;->b:Lmjj;

    .line 8
    .line 9
    iput-object v0, p1, Lmje;->b:Lmjj;

    .line 10
    .line 11
    iget-object p0, p0, Lmiy;->c:Llhc;

    .line 12
    .line 13
    const/4 p1, 0x0

    .line 14
    invoke-virtual {p0, p1}, Llhc;->l(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method
