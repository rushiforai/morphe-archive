.class public final Lwd;
.super Lauh;
.source "PG"


# instance fields
.field final synthetic a:Lwk;


# direct methods
.method public constructor <init>(Lwk;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwd;->a:Lwk;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    invoke-direct {p0, p1}, Lauh;-><init>([B)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    iget-object p0, p0, Lwd;->a:Lwk;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    iput-boolean v0, p0, Lwk;->b:Z

    .line 5
    .line 6
    iget-wide v0, p0, Lwk;->a:J

    .line 7
    .line 8
    const-wide/16 v2, 0x1

    .line 9
    .line 10
    add-long/2addr v0, v2

    .line 11
    iput-wide v0, p0, Lwk;->a:J

    .line 12
    .line 13
    invoke-virtual {p0}, Lwk;->e()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object p0, p0, Lwd;->a:Lwk;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-boolean v0, p0, Lwk;->b:Z

    .line 5
    .line 6
    return-void
.end method
