.class public Lbxg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public b:Ljava/util/Set;

.field final c:Lbxh;

.field public d:Z

.field public final e:Lbxq;


# direct methods
.method protected constructor <init>(Lbxq;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbxe;

    .line 5
    .line 6
    invoke-direct {v0}, Lbxe;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbxg;->c:Lbxh;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lbxg;->d:Z

    .line 13
    .line 14
    iput-object p1, p0, Lbxg;->e:Lbxq;

    .line 15
    .line 16
    return-void
.end method
