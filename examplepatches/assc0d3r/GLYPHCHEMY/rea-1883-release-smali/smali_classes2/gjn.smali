.class public final Lgjn;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lwrk;

.field public b:Lwrk;

.field public c:Lwrk;

.field public d:Z

.field public e:B


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lwpr;->a:Lwpr;

    .line 5
    .line 6
    iput-object v0, p0, Lgjn;->a:Lwrk;

    .line 7
    .line 8
    iput-object v0, p0, Lgjn;->b:Lwrk;

    .line 9
    .line 10
    iput-object v0, p0, Lgjn;->c:Lwrk;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lgjn;->d:Z

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    iput-byte p1, p0, Lgjn;->e:B

    .line 5
    .line 6
    return-void
.end method
