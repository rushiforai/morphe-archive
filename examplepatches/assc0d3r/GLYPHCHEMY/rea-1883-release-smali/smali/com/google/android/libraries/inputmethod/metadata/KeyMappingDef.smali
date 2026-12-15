.class public final Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;
.super Ljava/lang/Object;
.source "PG"


# annotations
.annotation runtime Labra;
    a = true
.end annotation


# static fields
.field public static final a:Lxhg;

.field public static final e:Lqev;


# instance fields
.field public final b:Landroid/util/SparseArray;

.field public final c:Landroid/util/SparseArray;

.field public final d:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->e:Lqev;

    .line 8
    .line 9
    const-string v0, "com/google/android/libraries/inputmethod/metadata/KeyMappingDef"

    .line 10
    .line 11
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->a:Lxhg;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Landroid/util/SparseArray;Landroid/util/SparseArray;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 5
    .line 6
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->c:Landroid/util/SparseArray;

    .line 7
    .line 8
    invoke-static {p1}, Lqev;->h(Landroid/util/SparseArray;)J

    .line 9
    .line 10
    .line 11
    move-result-wide v0

    .line 12
    invoke-static {p2}, Lqev;->h(Landroid/util/SparseArray;)J

    .line 13
    .line 14
    .line 15
    move-result-wide p1

    .line 16
    or-long/2addr v0, p1

    .line 17
    iput-wide v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->d:J

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-wide v3, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->d:J

    .line 10
    .line 11
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;

    .line 12
    .line 13
    iget-wide v5, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->d:J

    .line 14
    .line 15
    cmp-long v1, v3, v5

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 20
    .line 21
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 22
    .line 23
    invoke-static {v1, v3}, Lqev;->j(Landroid/util/SparseArray;Landroid/util/SparseArray;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->c:Landroid/util/SparseArray;

    .line 30
    .line 31
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->c:Landroid/util/SparseArray;

    .line 32
    .line 33
    invoke-static {p0, p1}, Lqev;->j(Landroid/util/SparseArray;Landroid/util/SparseArray;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-nez p0, :cond_1

    .line 38
    .line 39
    :cond_0
    move v0, v2

    .line 40
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->d:J

    .line 2
    .line 3
    invoke-static {v0, v1}, La;->j(J)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 10
    .line 11
    invoke-static {v1}, Lqev;->k(Landroid/util/SparseArray;)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->c:Landroid/util/SparseArray;

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-static {p0}, Lqev;->k(Landroid/util/SparseArray;)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    add-int/2addr v0, p0

    .line 25
    return v0
.end method
