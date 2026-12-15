.class final Ltok;
.super Lqco;
.source "PG"


# instance fields
.field final synthetic a:Ltol;


# direct methods
.method public constructor <init>(Ltol;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltok;->a:Ltol;

    .line 5
    .line 6
    invoke-direct {p0}, Lqco;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 1

    .line 1
    const/16 v0, 0x28

    .line 2
    .line 3
    if-lt p1, v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ltok;->a:Ltol;

    .line 6
    .line 7
    invoke-virtual {p0}, Ltol;->g()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method
