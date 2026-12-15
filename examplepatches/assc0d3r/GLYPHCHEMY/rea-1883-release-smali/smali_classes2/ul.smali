.class public final Lul;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field final synthetic a:Labf;

.field final synthetic b:J

.field final synthetic c:I

.field final synthetic d:I

.field final synthetic e:Lryf;


# direct methods
.method public constructor <init>(Lryf;Labf;JII)V
    .locals 0

    .line 1
    iput-object p1, p0, Lul;->e:Lryf;

    .line 2
    .line 3
    iput-object p2, p0, Lul;->a:Labf;

    .line 4
    .line 5
    iput-wide p3, p0, Lul;->b:J

    .line 6
    .line 7
    iput p5, p0, Lul;->c:I

    .line 8
    .line 9
    iput p6, p0, Lul;->d:I

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget-object v0, p0, Lul;->e:Lryf;

    .line 2
    .line 3
    iget-object v0, v0, Lryf;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v1, p0, Lul;->a:Labf;

    .line 6
    .line 7
    iget-wide v2, p0, Lul;->b:J

    .line 8
    .line 9
    iget v4, p0, Lul;->c:I

    .line 10
    .line 11
    iget v5, p0, Lul;->d:I

    .line 12
    .line 13
    invoke-interface/range {v0 .. v5}, Labc;->b(Labf;JII)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
