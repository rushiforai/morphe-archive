.class final Loxq;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Loxu;


# direct methods
.method public constructor <init>(Loxu;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loxq;->a:Loxu;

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
    .locals 3

    .line 1
    new-instance v0, Loxp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Loxp;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sget-object v1, Loyr;->e:Loyr;

    .line 8
    .line 9
    iget-object p0, p0, Loxq;->a:Loxu;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    invoke-virtual {p0, v0, v1, v2}, Loxu;->b(Lwqz;Loyr;Z)V

    .line 13
    .line 14
    .line 15
    return-void
.end method
