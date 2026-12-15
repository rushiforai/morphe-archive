.class final Lguf;
.super Lacwo;
.source "PG"


# instance fields
.field synthetic a:Ljava/lang/Object;

.field b:I

.field c:Lgve;

.field d:Lguw;

.field final synthetic e:Lguw;


# direct methods
.method public constructor <init>(Lgug;Lacvx;)V
    .locals 0

    .line 1
    check-cast p1, Lguw;

    .line 2
    .line 3
    iput-object p1, p0, Lguf;->e:Lguw;

    .line 4
    .line 5
    invoke-direct {p0, p2}, Lacwo;-><init>(Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iput-object p1, p0, Lguf;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget p1, p0, Lguf;->b:I

    .line 4
    .line 5
    const/high16 v0, -0x80000000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Lguf;->b:I

    .line 9
    .line 10
    iget-object p1, p0, Lguf;->e:Lguw;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    invoke-static {p1, v0, p0}, Lgug;->f(Lgug;Lgxd;Lacvx;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
