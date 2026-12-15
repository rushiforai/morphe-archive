.class final Lgdb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgdc;


# instance fields
.field final synthetic a:Lzeg;

.field final synthetic b:I

.field final synthetic c:I


# direct methods
.method public constructor <init>(Lzeg;II)V
    .locals 0

    .line 1
    iput-object p1, p0, Lgdb;->a:Lzeg;

    .line 2
    .line 3
    iput p2, p0, Lgdb;->c:I

    .line 4
    .line 5
    iput p3, p0, Lgdb;->b:I

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    invoke-static {p0}, Lgda;->a(Lgdc;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget p0, p0, Lgdb;->b:I

    .line 2
    .line 3
    return p0
.end method

.method public final c()Lzeg;
    .locals 0

    .line 1
    iget-object p0, p0, Lgdb;->a:Lzeg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d()I
    .locals 0

    .line 1
    iget p0, p0, Lgdb;->c:I

    .line 2
    .line 3
    return p0
.end method
