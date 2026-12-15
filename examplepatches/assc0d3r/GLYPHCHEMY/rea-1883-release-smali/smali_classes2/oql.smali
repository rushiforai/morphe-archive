.class final Loql;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/text/StaticLayout;

.field public final b:I

.field public final c:F

.field public final d:Landroid/text/TextDirectionHeuristic;


# direct methods
.method public constructor <init>(Landroid/text/StaticLayout;IFLandroid/text/TextDirectionHeuristic;)V
    .locals 1

    .line 1
    const-string v0, "layout"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "textDirection"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Loql;->a:Landroid/text/StaticLayout;

    .line 15
    .line 16
    iput p2, p0, Loql;->b:I

    .line 17
    .line 18
    iput p3, p0, Loql;->c:F

    .line 19
    .line 20
    iput-object p4, p0, Loql;->d:Landroid/text/TextDirectionHeuristic;

    .line 21
    .line 22
    return-void
.end method
