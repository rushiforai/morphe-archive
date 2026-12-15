.class final Lacsi;
.super Lacse;
.source "PG"


# instance fields
.field final synthetic b:Lacsj;


# direct methods
.method public constructor <init>(Lacsj;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacsi;->b:Lacsj;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Lacse;-><init>(Lacsf;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final f(Labzl;Lacbb;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lacse;->f(Labzl;Lacbb;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lacsi;->b:Lacsj;

    .line 5
    .line 6
    iget-object p2, p0, Lacsj;->f:Lacsl;

    .line 7
    .line 8
    iget-boolean p2, p2, Lacsl;->i:Z

    .line 9
    .line 10
    if-nez p2, :cond_0

    .line 11
    .line 12
    sget-object p2, Labzl;->d:Labzl;

    .line 13
    .line 14
    if-ne p1, p2, :cond_0

    .line 15
    .line 16
    iget-object p0, p0, Lacsf;->b:Lacbd;

    .line 17
    .line 18
    invoke-virtual {p0}, Lacbd;->c()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method
