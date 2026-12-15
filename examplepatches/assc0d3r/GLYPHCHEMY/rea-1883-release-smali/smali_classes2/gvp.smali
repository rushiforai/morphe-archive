.class final Lgvp;
.super Lacwo;
.source "PG"


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field synthetic e:Ljava/lang/Object;

.field final synthetic f:Lgvq;

.field g:I

.field h:Lgwo;

.field i:Lgvr;

.field j:Lxnu;


# direct methods
.method public constructor <init>(Lgvq;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lgvp;->f:Lgvq;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Lacwo;-><init>(Lacvx;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iput-object p1, p0, Lgvp;->e:Ljava/lang/Object;

    .line 2
    .line 3
    iget p1, p0, Lgvp;->g:I

    .line 4
    .line 5
    const/high16 v0, -0x80000000

    .line 6
    .line 7
    or-int/2addr p1, v0

    .line 8
    iput p1, p0, Lgvp;->g:I

    .line 9
    .line 10
    iget-object p1, p0, Lgvp;->f:Lgvq;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    invoke-virtual {p1, v0, v0, p0}, Lgvq;->c(Lgwo;Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method
