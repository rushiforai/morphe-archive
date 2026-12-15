.class public final Lbxf;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public volatile a:Lbxl;

.field public volatile b:Lbxt;

.field public final c:Lbxj;

.field public final d:Z

.field private final e:Z


# direct methods
.method public constructor <init>(Lbxj;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lbxf;->c:Lbxj;

    .line 5
    .line 6
    iget-boolean p1, p1, Lbxj;->g:Z

    .line 7
    .line 8
    iput-boolean p1, p0, Lbxf;->e:Z

    .line 9
    .line 10
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 11
    .line 12
    const/16 v1, 0x23

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    if-lt v0, v1, :cond_0

    .line 16
    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    :cond_0
    iput-boolean v2, p0, Lbxf;->d:Z

    .line 21
    .line 22
    return-void
.end method
