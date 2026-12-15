.class public final synthetic Lqet;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcom/google/android/libraries/inputmethod/metadata/ResourceName;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lqet;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic annotationType()Ljava/lang/Class;
    .locals 1

    .line 1
    iget p0, p0, Lqet;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p0, v0, :cond_0

    .line 13
    .line 14
    const/4 v0, 0x4

    .line 15
    :cond_0
    const-class p0, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 16
    .line 17
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    iget p0, p0, Lqet;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz p0, :cond_4

    .line 6
    .line 7
    if-eq p0, v1, :cond_3

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq p0, v2, :cond_2

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq p0, v2, :cond_1

    .line 14
    .line 15
    const/4 v2, 0x4

    .line 16
    if-eq p0, v2, :cond_0

    .line 17
    .line 18
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 19
    .line 20
    if-eqz p0, :cond_5

    .line 21
    .line 22
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 26
    .line 27
    if-eqz p0, :cond_5

    .line 28
    .line 29
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 33
    .line 34
    if-eqz p0, :cond_5

    .line 35
    .line 36
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_2
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 40
    .line 41
    if-eqz p0, :cond_5

    .line 42
    .line 43
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_3
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 47
    .line 48
    if-eqz p0, :cond_5

    .line 49
    .line 50
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_4
    instance-of p0, p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 54
    .line 55
    if-eqz p0, :cond_5

    .line 56
    .line 57
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/ResourceName;

    .line 58
    .line 59
    :goto_0
    move v0, v1

    .line 60
    :cond_5
    return v0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "@com.google.android.libraries.inputmethod.metadata.ResourceName()"

    .line 2
    .line 3
    return-object p0
.end method
