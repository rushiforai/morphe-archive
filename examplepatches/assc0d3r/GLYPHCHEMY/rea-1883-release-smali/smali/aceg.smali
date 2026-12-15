.class public final Laceg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacku;


# instance fields
.field public a:Landroid/content/Context;

.field public b:Lacls;

.field public c:Lacls;

.field public d:Lacec;

.field final e:Lacdy;

.field public f:Lacdz;

.field public g:Lzws;

.field final h:Lzws;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lzws;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lzws;-><init>([B)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Laceg;->g:Lzws;

    .line 11
    .line 12
    sget-object v0, Lacjc;->n:Lacny;

    .line 13
    .line 14
    new-instance v1, Lacoa;

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-direct {v1, v0, v2}, Lacoa;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Laceg;->c:Lacls;

    .line 21
    .line 22
    sget v0, Laceb;->a:I

    .line 23
    .line 24
    new-instance v0, Lacea;

    .line 25
    .line 26
    invoke-direct {v0}, Lacea;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Laceg;->d:Lacec;

    .line 30
    .line 31
    sget-object v0, Lacdy;->a:Lacdy;

    .line 32
    .line 33
    iput-object v0, p0, Laceg;->e:Lacdy;

    .line 34
    .line 35
    sget-object v0, Lacdz;->a:Lacdz;

    .line 36
    .line 37
    iput-object v0, p0, Laceg;->f:Lacdz;

    .line 38
    .line 39
    sget-object v0, Lacfc;->c:Lzws;

    .line 40
    .line 41
    iput-object v0, p0, Laceg;->h:Lzws;

    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final synthetic a()Lachh;
    .locals 1

    .line 1
    new-instance v0, Laceh;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Laceh;-><init>(Laceg;)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method
