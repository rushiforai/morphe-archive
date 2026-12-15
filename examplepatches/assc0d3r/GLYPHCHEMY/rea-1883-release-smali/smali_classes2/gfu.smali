.class public final Lgfu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field public static final b:Lj$/time/Duration;


# instance fields
.field public final c:Lwyx;

.field public final d:Landroid/content/res/ColorStateList;

.field public final e:Landroid/graphics/Rect;

.field public final f:Lrbl;

.field public g:Ljava/lang/Runnable;

.field public h:Z

.field public i:Lwyx;

.field public j:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x96

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgfu;->a:Lj$/time/Duration;

    .line 8
    .line 9
    const-wide/16 v0, 0x32

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lgfu;->b:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lwyx;Landroid/content/res/ColorStateList;Landroid/graphics/Rect;Lrbl;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    .line 5
    .line 6
    iput-object v0, p0, Lgfu;->i:Lwyx;

    .line 7
    .line 8
    iput-object v0, p0, Lgfu;->j:Lwyx;

    .line 9
    .line 10
    iput-object p1, p0, Lgfu;->c:Lwyx;

    .line 11
    .line 12
    iput-object p2, p0, Lgfu;->d:Landroid/content/res/ColorStateList;

    .line 13
    .line 14
    iput-object p3, p0, Lgfu;->e:Landroid/graphics/Rect;

    .line 15
    .line 16
    iput-object p4, p0, Lgfu;->f:Lrbl;

    .line 17
    .line 18
    return-void
.end method
