.class public final Llsm;
.super Llog;
.source "PG"


# static fields
.field public static final CREATOR:Landroid/os/Parcelable$Creator;


# instance fields
.field public a:Ljava/lang/String;

.field public b:Landroid/os/Bundle;

.field public c:Ljava/lang/String;

.field public final d:Landroid/app/ApplicationErrorReport;

.field public e:Ljava/lang/String;

.field public f:Lcom/google/android/gms/common/data/BitmapTeleporter;

.field public final g:Ljava/lang/String;

.field public h:Ljava/util/List;

.field public i:Z

.field public j:Llsu;

.field public k:Llsp;

.field public l:Z

.field public m:Landroid/graphics/Bitmap;

.field public n:Ljava/lang/String;

.field public o:Z

.field p:J

.field public q:Z

.field public r:Ljava/lang/String;

.field public s:Llse;

.field public t:Ljava/lang/String;

.field public u:Lppj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Llsn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Llsm;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Landroid/os/Bundle;Ljava/lang/String;Landroid/app/ApplicationErrorReport;Ljava/lang/String;Lcom/google/android/gms/common/data/BitmapTeleporter;Ljava/lang/String;Ljava/util/List;ZLlsu;Llsp;ZLandroid/graphics/Bitmap;Ljava/lang/String;ZJZLjava/lang/String;Llse;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Llog;-><init>()V

    iput-object p1, p0, Llsm;->a:Ljava/lang/String;

    if-nez p2, :cond_0

    new-instance p2, Landroid/os/Bundle;

    invoke-direct {p2}, Landroid/os/Bundle;-><init>()V

    :cond_0
    iput-object p2, p0, Llsm;->b:Landroid/os/Bundle;

    iput-object p3, p0, Llsm;->c:Ljava/lang/String;

    if-nez p4, :cond_1

    .line 2
    new-instance p4, Landroid/app/ApplicationErrorReport;

    invoke-direct {p4}, Landroid/app/ApplicationErrorReport;-><init>()V

    :cond_1
    iput-object p4, p0, Llsm;->d:Landroid/app/ApplicationErrorReport;

    iput-object p5, p0, Llsm;->e:Ljava/lang/String;

    iput-object p6, p0, Llsm;->f:Lcom/google/android/gms/common/data/BitmapTeleporter;

    iput-object p7, p0, Llsm;->g:Ljava/lang/String;

    if-nez p8, :cond_2

    new-instance p8, Ljava/util/ArrayList;

    .line 3
    invoke-direct {p8}, Ljava/util/ArrayList;-><init>()V

    :cond_2
    iput-object p8, p0, Llsm;->h:Ljava/util/List;

    iput-boolean p9, p0, Llsm;->i:Z

    iput-object p10, p0, Llsm;->j:Llsu;

    iput-object p11, p0, Llsm;->k:Llsp;

    iput-boolean p12, p0, Llsm;->l:Z

    iput-object p13, p0, Llsm;->m:Landroid/graphics/Bitmap;

    iput-object p14, p0, Llsm;->n:Ljava/lang/String;

    iput-boolean p15, p0, Llsm;->o:Z

    move-wide/from16 p1, p16

    iput-wide p1, p0, Llsm;->p:J

    move/from16 p1, p18

    iput-boolean p1, p0, Llsm;->q:Z

    move-object/from16 p1, p19

    iput-object p1, p0, Llsm;->r:Ljava/lang/String;

    move-object/from16 p1, p20

    iput-object p1, p0, Llsm;->s:Llse;

    move-object/from16 p1, p21

    iput-object p1, p0, Llsm;->t:Ljava/lang/String;

    return-void
.end method

.method public static a(Ljava/util/List;)Llsm;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v1, Llsm;

    .line 4
    .line 5
    new-instance v5, Landroid/app/ApplicationErrorReport;

    .line 6
    .line 7
    invoke-direct {v5}, Landroid/app/ApplicationErrorReport;-><init>()V

    .line 8
    .line 9
    .line 10
    const/16 v21, 0x0

    .line 11
    .line 12
    const/16 v22, 0x0

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    const/4 v3, 0x0

    .line 16
    const/4 v4, 0x0

    .line 17
    const/4 v6, 0x0

    .line 18
    const/4 v7, 0x0

    .line 19
    const/4 v8, 0x0

    .line 20
    const/4 v9, 0x0

    .line 21
    const/4 v10, 0x1

    .line 22
    const/4 v11, 0x0

    .line 23
    const/4 v12, 0x0

    .line 24
    const/4 v13, 0x0

    .line 25
    const/4 v14, 0x0

    .line 26
    const/4 v15, 0x0

    .line 27
    const/16 v16, 0x0

    .line 28
    .line 29
    const-wide/16 v17, 0x0

    .line 30
    .line 31
    const/16 v19, 0x0

    .line 32
    .line 33
    const/16 v20, 0x0

    .line 34
    .line 35
    invoke-direct/range {v1 .. v22}, Llsm;-><init>(Ljava/lang/String;Landroid/os/Bundle;Ljava/lang/String;Landroid/app/ApplicationErrorReport;Ljava/lang/String;Lcom/google/android/gms/common/data/BitmapTeleporter;Ljava/lang/String;Ljava/util/List;ZLlsu;Llsp;ZLandroid/graphics/Bitmap;Ljava/lang/String;ZJZLjava/lang/String;Llse;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    if-eqz v0, :cond_0

    .line 39
    .line 40
    iput-object v0, v1, Llsm;->h:Ljava/util/List;

    .line 41
    .line 42
    :cond_0
    return-object v1
.end method


# virtual methods
.method public final writeToParcel(Landroid/os/Parcel;I)V
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Llsn;->a(Llsm;Landroid/os/Parcel;I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
