.class public Lacse;
.super Lacsd;
.source "PG"


# instance fields
.field final synthetic a:Lacsf;


# direct methods
.method protected constructor <init>(Lacsf;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacse;->a:Lacsf;

    .line 5
    .line 6
    invoke-direct {p0}, Lacsd;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public f(Labzl;Lacbb;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lacse;->a:Lacsf;

    .line 2
    .line 3
    iget-object v0, p0, Lacsf;->c:Labzl;

    .line 4
    .line 5
    sget-object v1, Labzl;->e:Labzl;

    .line 6
    .line 7
    if-eq v0, v1, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Lacsf;->c:Labzl;

    .line 10
    .line 11
    iput-object p2, p0, Lacsf;->d:Lacbb;

    .line 12
    .line 13
    iget-object p0, p0, Lacsf;->e:Lacsh;

    .line 14
    .line 15
    iget-boolean p1, p0, Lacsh;->i:Z

    .line 16
    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lacsh;->f()V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method protected final g()Lacav;
    .locals 0

    .line 1
    iget-object p0, p0, Lacse;->a:Lacsf;

    .line 2
    .line 3
    iget-object p0, p0, Lacsf;->e:Lacsh;

    .line 4
    .line 5
    iget-object p0, p0, Lacsh;->h:Lacav;

    .line 6
    .line 7
    return-object p0
.end method
