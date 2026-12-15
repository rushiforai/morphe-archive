.class public final Ldug;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/Map;

.field public b:Ldys;

.field public c:Ldzl;

.field public d:Ldzu;

.field public e:Ldzu;

.field public f:Ldzu;

.field public g:Ldzn;

.field public h:Lefd;

.field public i:Ldzu;

.field public j:Ljava/util/List;

.field public k:Ldyz;

.field public l:Ldtk;

.field public m:Luww;

.field public final n:Ldtk;

.field public o:Llhc;

.field public final p:Llhc;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazo;

    .line 5
    .line 6
    invoke-direct {v0}, Lazo;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ldug;->a:Ljava/util/Map;

    .line 10
    .line 11
    new-instance v0, Llhc;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1, v1}, Llhc;-><init>([C[B)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Ldug;->p:Llhc;

    .line 18
    .line 19
    new-instance v0, Ldtk;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Ldtk;-><init>(Ldug;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Ldug;->n:Ldtk;

    .line 25
    .line 26
    return-void
.end method
