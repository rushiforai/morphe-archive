.class public final Ladwr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Laduf;

.field public b:Ljava/lang/String;

.field public c:Ladwt;

.field public final d:Ladxj;

.field public e:Ladug;

.field public f:Ladwi;


# direct methods
.method public constructor <init>(Laduf;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "taskRunner"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Ladwr;->a:Laduf;

    .line 12
    .line 13
    sget-object p1, Ladwt;->p:Ladwt;

    .line 14
    .line 15
    iput-object p1, p0, Ladwr;->c:Ladwt;

    .line 16
    .line 17
    sget-object p1, Ladxj;->a:Ladxj;

    .line 18
    .line 19
    iput-object p1, p0, Ladwr;->d:Ladxj;

    .line 20
    .line 21
    sget-object p1, Ladwi;->a:Ladwi;

    .line 22
    .line 23
    iput-object p1, p0, Ladwr;->f:Ladwi;

    .line 24
    .line 25
    return-void
.end method
