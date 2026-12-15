.class public final Lfjz;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final synthetic a:Ljava/util/concurrent/atomic/AtomicReference;

.field final synthetic b:Lbdi;

.field final synthetic c:Z

.field final synthetic d:Z

.field final synthetic e:Lpgo;

.field final synthetic f:Landroid/view/inputmethod/EditorInfo;

.field final synthetic g:Landroid/content/Context;

.field public final synthetic h:Lfkc;

.field public final synthetic i:Lfkd;


# direct methods
.method public constructor <init>(Lfkd;Ljava/util/concurrent/atomic/AtomicReference;Lbdi;ZZLpgo;Landroid/view/inputmethod/EditorInfo;Landroid/content/Context;Lfkc;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lfjz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    iput-object p3, p0, Lfjz;->b:Lbdi;

    .line 4
    .line 5
    iput-boolean p4, p0, Lfjz;->c:Z

    .line 6
    .line 7
    iput-boolean p5, p0, Lfjz;->d:Z

    .line 8
    .line 9
    iput-object p6, p0, Lfjz;->e:Lpgo;

    .line 10
    .line 11
    iput-object p7, p0, Lfjz;->f:Landroid/view/inputmethod/EditorInfo;

    .line 12
    .line 13
    iput-object p8, p0, Lfjz;->g:Landroid/content/Context;

    .line 14
    .line 15
    iput-object p9, p0, Lfjz;->h:Lfkc;

    .line 16
    .line 17
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    iput-object p1, p0, Lfjz;->i:Lfkd;

    .line 21
    .line 22
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object v0, Lfkd;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x204

    .line 8
    .line 9
    const-string v5, "JetsonLiteHandler.java"

    .line 10
    .line 11
    const-string v1, "[Lite] ASR error"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteHandler$3"

    .line 14
    .line 15
    const-string v3, "onError"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lfjz;->b:Lbdi;

    .line 22
    .line 23
    invoke-virtual {p0, v6}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 24
    .line 25
    .line 26
    return-void
.end method
