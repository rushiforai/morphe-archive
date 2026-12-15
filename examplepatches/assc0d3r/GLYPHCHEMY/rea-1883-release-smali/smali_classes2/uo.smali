.class public final Luo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field final synthetic a:Labf;

.field final synthetic b:J

.field final synthetic c:J

.field final synthetic d:Lryf;


# direct methods
.method public constructor <init>(Lryf;Labf;JJ)V
    .locals 0

    .line 1
    iput-object p1, p0, Luo;->d:Lryf;

    .line 2
    .line 3
    iput-object p2, p0, Luo;->a:Labf;

    .line 4
    .line 5
    iput-wide p3, p0, Luo;->b:J

    .line 6
    .line 7
    iput-wide p5, p0, Luo;->c:J

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget-object v0, p0, Luo;->d:Lryf;

    .line 2
    .line 3
    iget-object v0, v0, Lryf;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v1, p0, Luo;->a:Labf;

    .line 6
    .line 7
    iget-wide v2, p0, Luo;->b:J

    .line 8
    .line 9
    iget-wide v4, p0, Luo;->c:J

    .line 10
    .line 11
    invoke-interface/range {v0 .. v5}, Labc;->l(Labf;JJ)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
