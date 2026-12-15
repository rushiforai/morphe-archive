.class final Lphz;
.super Lrjg;
.source "PG"


# instance fields
.field final synthetic a:Lpia;


# direct methods
.method public constructor <init>(Lpia;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lphz;->a:Lpia;

    .line 5
    .line 6
    invoke-direct {p0}, Lrjg;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c(Lrjh;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lphz;->a:Lpia;

    .line 2
    .line 3
    iget-object p1, p0, Lpia;->b:Lphm;

    .line 4
    .line 5
    iget-object p0, p0, Lpia;->a:Ljava/util/concurrent/Executor;

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final d()V
    .locals 0

    .line 1
    iget-object p0, p0, Lphz;->a:Lpia;

    .line 2
    .line 3
    iget-object p0, p0, Lpia;->b:Lphm;

    .line 4
    .line 5
    invoke-virtual {p0}, Lphm;->f()V

    .line 6
    .line 7
    .line 8
    return-void
.end method
