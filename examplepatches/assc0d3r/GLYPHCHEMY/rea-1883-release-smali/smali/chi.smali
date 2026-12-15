.class public final Lchi;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Ljava/lang/String;

.field public final c:Lclc;

.field public final d:Ljava/util/List;

.field public final e:Z

.field public final f:Lcic;

.field public final g:Ljava/util/concurrent/Executor;

.field public final h:Ljava/util/concurrent/Executor;

.field public final i:Z

.field public final j:Z

.field public final k:Ljava/util/Set;

.field public final l:Ljava/io/File;

.field public final m:Ljava/util/concurrent/Callable;

.field public final n:Lcid;

.field public final o:Ljava/util/List;

.field public final p:Ljava/util/List;

.field public final q:Z

.field public final r:Lacwc;

.field public final s:Z

.field public t:Z

.field public u:I

.field public final v:Llut;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;Lclc;Llut;Ljava/util/List;ZLcic;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;ZZLjava/util/Set;Ljava/io/File;Ljava/util/concurrent/Callable;Lcid;Ljava/util/List;Ljava/util/List;ZLacwc;)V
    .locals 1

    if-nez p1, :cond_0

    .line 1
    const-string v0, "context"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    if-nez p7, :cond_1

    const-string v0, "journalMode"

    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    :cond_1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lchi;->a:Landroid/content/Context;

    iput-object p2, p0, Lchi;->b:Ljava/lang/String;

    iput-object p3, p0, Lchi;->c:Lclc;

    iput-object p4, p0, Lchi;->v:Llut;

    iput-object p5, p0, Lchi;->d:Ljava/util/List;

    iput-boolean p6, p0, Lchi;->e:Z

    iput-object p7, p0, Lchi;->f:Lcic;

    iput-object p8, p0, Lchi;->g:Ljava/util/concurrent/Executor;

    iput-object p9, p0, Lchi;->h:Ljava/util/concurrent/Executor;

    iput-boolean p10, p0, Lchi;->i:Z

    iput-boolean p11, p0, Lchi;->j:Z

    iput-object p12, p0, Lchi;->k:Ljava/util/Set;

    iput-object p13, p0, Lchi;->l:Ljava/io/File;

    iput-object p14, p0, Lchi;->m:Ljava/util/concurrent/Callable;

    move-object/from16 p1, p15

    iput-object p1, p0, Lchi;->n:Lcid;

    move-object/from16 p1, p16

    iput-object p1, p0, Lchi;->o:Ljava/util/List;

    move-object/from16 p1, p17

    iput-object p1, p0, Lchi;->p:Ljava/util/List;

    move/from16 p1, p18

    iput-boolean p1, p0, Lchi;->q:Z

    move-object/from16 p1, p19

    iput-object p1, p0, Lchi;->r:Lacwc;

    const/4 p1, 0x0

    iput-boolean p1, p0, Lchi;->s:Z

    const/4 p1, 0x1

    iput-boolean p1, p0, Lchi;->t:Z

    const/16 p1, 0x19

    iput p1, p0, Lchi;->u:I

    return-void
.end method
