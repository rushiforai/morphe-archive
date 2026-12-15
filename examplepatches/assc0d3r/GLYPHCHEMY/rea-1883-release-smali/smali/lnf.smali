.class public final Llnf;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/String;

.field public final c:Landroid/content/ComponentName;

.field public final d:I

.field public final e:Z

.field public final f:Landroid/os/UserHandle;


# direct methods
.method public constructor <init>(Landroid/content/ComponentName;)V
    .locals 1

    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput-object v0, p0, Llnf;->a:Ljava/lang/String;

    iput-object v0, p0, Llnf;->b:Ljava/lang/String;

    invoke-static {p1}, Llqe;->av(Ljava/lang/Object;)V

    iput-object p1, p0, Llnf;->c:Landroid/content/ComponentName;

    const/16 p1, 0x1081

    iput p1, p0, Llnf;->d:I

    const/4 p1, 0x0

    iput-boolean p1, p0, Llnf;->e:Z

    iput-object v0, p0, Llnf;->f:Landroid/os/UserHandle;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Z)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Llqe;->as(Ljava/lang/String;)V

    .line 5
    .line 6
    .line 7
    iput-object p1, p0, Llnf;->a:Ljava/lang/String;

    .line 8
    .line 9
    const-string p1, "com.google.android.gms"

    .line 10
    .line 11
    invoke-static {p1}, Llqe;->as(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Llnf;->b:Ljava/lang/String;

    .line 15
    .line 16
    const/4 p1, 0x0

    .line 17
    iput-object p1, p0, Llnf;->c:Landroid/content/ComponentName;

    .line 18
    .line 19
    const/16 v0, 0x1081

    .line 20
    .line 21
    iput v0, p0, Llnf;->d:I

    .line 22
    .line 23
    iput-boolean p2, p0, Llnf;->e:Z

    .line 24
    .line 25
    iput-object p1, p0, Llnf;->f:Landroid/os/UserHandle;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Llnf;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Llnf;

    .line 10
    .line 11
    iget-object v1, p0, Llnf;->a:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v3, p1, Llnf;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Llnf;->b:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v3, p1, Llnf;->b:Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Llnf;->c:Landroid/content/ComponentName;

    .line 32
    .line 33
    iget-object v3, p1, Llnf;->c:Landroid/content/ComponentName;

    .line 34
    .line 35
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget v1, p1, Llnf;->d:I

    .line 42
    .line 43
    iget-boolean p0, p0, Llnf;->e:Z

    .line 44
    .line 45
    iget-boolean v1, p1, Llnf;->e:Z

    .line 46
    .line 47
    if-ne p0, v1, :cond_0

    .line 48
    .line 49
    iget-object p0, p1, Llnf;->f:Landroid/os/UserHandle;

    .line 50
    .line 51
    const/4 p0, 0x0

    .line 52
    invoke-static {p0, p0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    if-nez p0, :cond_1

    .line 57
    .line 58
    :cond_0
    move v0, v2

    .line 59
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    iget-object v0, p0, Llnf;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Llnf;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p0, Llnf;->c:Landroid/content/ComponentName;

    .line 6
    .line 7
    const/16 v3, 0x1081

    .line 8
    .line 9
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const/4 v4, 0x6

    .line 14
    new-array v4, v4, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v5, 0x3

    .line 17
    aput-object v3, v4, v5

    .line 18
    .line 19
    iget-boolean p0, p0, Llnf;->e:Z

    .line 20
    .line 21
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const/4 v3, 0x4

    .line 26
    aput-object p0, v4, v3

    .line 27
    .line 28
    const/4 p0, 0x0

    .line 29
    aput-object v0, v4, p0

    .line 30
    .line 31
    const/4 p0, 0x1

    .line 32
    aput-object v1, v4, p0

    .line 33
    .line 34
    const/4 p0, 0x2

    .line 35
    aput-object v2, v4, p0

    .line 36
    .line 37
    const/4 p0, 0x0

    .line 38
    const/4 v0, 0x5

    .line 39
    aput-object p0, v4, v0

    .line 40
    .line 41
    invoke-static {v4}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object v0, p0, Llnf;->a:Ljava/lang/String;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Llnf;->c:Landroid/content/ComponentName;

    .line 6
    .line 7
    invoke-static {p0}, Llqe;->av(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/content/ComponentName;->flattenToString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    :cond_0
    return-object v0
.end method
