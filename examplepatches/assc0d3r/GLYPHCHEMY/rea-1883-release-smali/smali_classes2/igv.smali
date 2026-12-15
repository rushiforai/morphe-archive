.class final Ligv;
.super Lphe;
.source "PG"


# instance fields
.field final synthetic a:Ligw;


# direct methods
.method public constructor <init>(Ligw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ligv;->a:Ligw;

    .line 5
    .line 6
    invoke-direct {p0}, Lphe;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final d(Lpho;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Ligv;->a:Ligw;

    .line 4
    .line 5
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iput-object p1, p0, Ligw;->e:Lskw;

    .line 10
    .line 11
    iget-object p1, p0, Ligw;->e:Lskw;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ligw;->b(Lskw;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method
