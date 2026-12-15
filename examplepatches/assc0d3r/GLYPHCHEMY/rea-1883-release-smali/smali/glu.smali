.class public final synthetic Lglu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;

.field public final synthetic b:Lwyz;

.field public final synthetic c:Lxaf;

.field public final synthetic d:Ljava/util/Map;

.field public final synthetic e:Z

.field public final synthetic f:Lwyz;

.field public final synthetic g:Lwze;

.field public final synthetic h:I


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;Lwyz;Lxaf;Ljava/util/Map;ZLwyz;Lwze;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lglu;->a:Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;

    .line 5
    .line 6
    iput-object p2, p0, Lglu;->b:Lwyz;

    .line 7
    .line 8
    iput-object p3, p0, Lglu;->c:Lxaf;

    .line 9
    .line 10
    iput-object p4, p0, Lglu;->d:Ljava/util/Map;

    .line 11
    .line 12
    iput-boolean p5, p0, Lglu;->e:Z

    .line 13
    .line 14
    iput-object p6, p0, Lglu;->f:Lwyz;

    .line 15
    .line 16
    iput-object p7, p0, Lglu;->g:Lwze;

    .line 17
    .line 18
    iput p8, p0, Lglu;->h:I

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 8

    .line 1
    iget-object v0, p0, Lglu;->a:Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;

    .line 2
    .line 3
    iget-object v1, p0, Lglu;->b:Lwyz;

    .line 4
    .line 5
    iget-object v2, p0, Lglu;->c:Lxaf;

    .line 6
    .line 7
    iget-object v3, p0, Lglu;->d:Ljava/util/Map;

    .line 8
    .line 9
    iget-boolean v4, p0, Lglu;->e:Z

    .line 10
    .line 11
    iget-object v5, p0, Lglu;->f:Lwyz;

    .line 12
    .line 13
    iget-object v6, p0, Lglu;->g:Lwze;

    .line 14
    .line 15
    iget v7, p0, Lglu;->h:I

    .line 16
    .line 17
    invoke-virtual/range {v0 .. v7}, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->n(Lwyz;Lxaf;Ljava/util/Map;ZLwyz;Lwze;I)Lbou;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method
