.class final Lwvm;
.super Lwvo;
.source "PG"


# instance fields
.field final synthetic a:Lwvp;


# direct methods
.method public constructor <init>(Lwvp;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwvm;->a:Lwvp;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Lwvo;-><init>(Lwvp;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(I)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lwvm;->a:Lwvp;

    .line 2
    .line 3
    iget-object p0, p0, Lwvp;->a:Lxdw;

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lxdw;->h(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
