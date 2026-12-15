.class public final Lpsz;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field a:Z

.field b:I

.field c:I

.field d:I

.field e:I

.field f:I

.field g:Z

.field h:I

.field i:I

.field j:I

.field k:Landroid/graphics/Rect;

.field l:Lpnt;

.field m:Landroid/view/View;

.field n:Lpsx;

.field o:Lqxf;

.field p:Landroid/content/Context;

.field q:Lqhw;

.field r:Lptd;

.field s:Lwsj;

.field t:Z

.field u:I

.field v:Z


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lpse;

    .line 5
    .line 6
    const/4 v1, 0x7

    .line 7
    invoke-direct {v0, v1}, Lpse;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lpsz;->s:Lwsj;

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    iput-boolean v0, p0, Lpsz;->t:Z

    .line 14
    .line 15
    return-void
.end method
