.class public final Lfdz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcgj;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lndy;

.field public c:Landroid/content/Context;

.field public d:I

.field public e:Landroidx/preference/Preference;

.field public f:Z

.field public g:Ljava/lang/String;

.field public h:Ljava/lang/CharSequence;

.field public i:Lsgs;

.field public j:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/dictionary/LatinSyncDictionarySettings"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfdz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lfdx;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lfdx;-><init>(Lfdz;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfdz;->b:Lndy;

    .line 10
    .line 11
    const-string v0, ""

    .line 12
    .line 13
    iput-object v0, p0, Lfdz;->g:Ljava/lang/String;

    .line 14
    .line 15
    iput-object v0, p0, Lfdz;->h:Ljava/lang/CharSequence;

    .line 16
    .line 17
    return-void
.end method

.method public static a()I
    .locals 2

    .line 1
    invoke-static {}, Lj$/util/concurrent/ThreadLocalRandom;->current()Lj$/util/concurrent/ThreadLocalRandom;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/16 v1, 0x2710

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lj$/util/concurrent/ThreadLocalRandom;->nextInt(I)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    return v0
.end method


# virtual methods
.method public final b(Landroidx/preference/Preference;)Z
    .locals 1

    .line 1
    sget-object p1, Lnds;->a:Lndt;

    .line 2
    .line 3
    iget-object p0, p0, Lfdz;->c:Landroid/content/Context;

    .line 4
    .line 5
    const-string v0, "ClearDictionary"

    .line 6
    .line 7
    invoke-interface {p1, p0, v0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    return p0
.end method

.method public final c(Z)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lfdz;->f:Z

    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    if-eq v0, p1, :cond_0

    .line 6
    .line 7
    const p1, 0x7f140b62

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const p1, 0x7f140b64

    .line 12
    .line 13
    .line 14
    :goto_0
    iget-object v0, p0, Lfdz;->c:Landroid/content/Context;

    .line 15
    .line 16
    invoke-virtual {v0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Lfdz;->g:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {p0}, Lfdz;->d()V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lfdz;->j:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lfdz;->e:Landroidx/preference/Preference;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lfdz;->g:Ljava/lang/String;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Lfdz;->g:Ljava/lang/String;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v1, p0, Lfdz;->h:Ljava/lang/CharSequence;

    .line 21
    .line 22
    :goto_0
    invoke-virtual {v0, v1}, Landroidx/preference/Preference;->n(Ljava/lang/CharSequence;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lfdz;->e:Landroidx/preference/Preference;

    .line 26
    .line 27
    iget-boolean p0, p0, Lfdz;->f:Z

    .line 28
    .line 29
    xor-int/lit8 p0, p0, 0x1

    .line 30
    .line 31
    invoke-virtual {v0, p0}, Landroidx/preference/Preference;->L(Z)V

    .line 32
    .line 33
    .line 34
    :cond_1
    return-void
.end method
