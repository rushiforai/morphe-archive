.class final Lxhz;
.super Lxic;
.source "PG"


# instance fields
.field final synthetic a:Lxic;

.field final synthetic b:Lxic;


# direct methods
.method public constructor <init>(Lxic;Lxic;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxhz;->a:Lxic;

    .line 2
    .line 3
    iput-object p2, p0, Lxhz;->b:Lxic;

    .line 4
    .line 5
    invoke-direct {p0}, Lxic;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    :try_start_0
    iget-object v0, p0, Lxhz;->a:Lxic;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxic;->a()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lxhz;->b:Lxic;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxic;->a()V

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    iget-object p0, p0, Lxhz;->b:Lxic;

    .line 14
    .line 15
    invoke-virtual {p0}, Lxic;->a()V

    .line 16
    .line 17
    .line 18
    throw v0
.end method
