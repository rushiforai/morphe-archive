.class public final Lqlp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:F

.field public final b:F

.field public c:Z

.field public d:Z

.field public e:Z

.field public f:I

.field public g:F

.field public h:J


# direct methods
.method public constructor <init>(FJ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lqlp;->a:F

    .line 5
    .line 6
    long-to-float p1, p2

    .line 7
    iput p1, p0, Lqlp;->b:F

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lqlp;->c:Z

    .line 3
    .line 4
    return-void
.end method

.method public final b()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lqlp;->c:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Lqlp;->d:Z

    .line 5
    .line 6
    iput-boolean v0, p0, Lqlp;->e:Z

    .line 7
    .line 8
    const-wide/16 v1, 0x0

    .line 9
    .line 10
    iput-wide v1, p0, Lqlp;->h:J

    .line 11
    .line 12
    iput v0, p0, Lqlp;->f:I

    .line 13
    .line 14
    return-void
.end method
