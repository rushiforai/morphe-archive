.class final Lnep;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnel;


# instance fields
.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Lner;


# direct methods
.method public constructor <init>(Lner;Ljava/lang/Object;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lnep;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnep;->b:Lner;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lnep;->b:Lner;

    .line 2
    .line 3
    iget-object p0, p0, Lnep;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lner;->L(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final b(Lozf;I)V
    .locals 0

    .line 1
    iget-object p1, p0, Lnep;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object p0, p0, Lnep;->b:Lner;

    .line 4
    .line 5
    invoke-virtual {p0, p2, p1}, Lner;->J(ILjava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
