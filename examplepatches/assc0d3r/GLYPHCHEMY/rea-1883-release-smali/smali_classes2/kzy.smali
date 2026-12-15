.class public final Lkzy;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lj$/time/Duration;

.field public final b:Ljava/util/Map;

.field public final c:Ljava/util/Map;

.field public final d:Lacxs;

.field public e:Lkzz;

.field public f:F

.field public g:F

.field public h:Landroid/animation/ValueAnimator;

.field public i:Landroid/animation/ValueAnimator;


# direct methods
.method public constructor <init>(Lj$/time/Duration;Ljava/util/Map;Ljava/util/Map;Lacxs;)V
    .locals 1

    .line 1
    const-string v0, "animationDuration"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lkzy;->a:Lj$/time/Duration;

    .line 10
    .line 11
    iput-object p2, p0, Lkzy;->b:Ljava/util/Map;

    .line 12
    .line 13
    iput-object p3, p0, Lkzy;->c:Ljava/util/Map;

    .line 14
    .line 15
    iput-object p4, p0, Lkzy;->d:Lacxs;

    .line 16
    .line 17
    sget-object p1, Lkzz;->a:Lkzz;

    .line 18
    .line 19
    iput-object p1, p0, Lkzy;->e:Lkzz;

    .line 20
    .line 21
    return-void
.end method
