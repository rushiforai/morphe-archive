.class public final Lmmf;
.super Lmmg;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field private final d:Lacth;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/abuse/hades/common/encryption/AndroidTinkEncryptionHelper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmmf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lmmg;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lmmf;->b:Landroid/content/Context;

    .line 5
    .line 6
    new-instance p1, Lkmv;

    .line 7
    .line 8
    const/4 v0, 0x3

    .line 9
    invoke-direct {p1, p0, v0}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    new-instance v0, Lacto;

    .line 13
    .line 14
    invoke-direct {v0, p1}, Lacto;-><init>(Lacxh;)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lmmf;->d:Lacth;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method protected final a()Lydo;
    .locals 1

    .line 1
    iget-object p0, p0, Lmmf;->d:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "getValue(...)"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast p0, Lydo;

    .line 13
    .line 14
    return-object p0
.end method

.method public final b()Lyjs;
    .locals 2

    .line 1
    new-instance v0, Lyjr;

    .line 2
    .line 3
    invoke-direct {v0}, Lyjr;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lmmf;->b:Landroid/content/Context;

    .line 7
    .line 8
    iput-object v1, v0, Lyjr;->b:Ljava/lang/Object;

    .line 9
    .line 10
    const-string v1, "moirai_keyset"

    .line 11
    .line 12
    iput-object v1, v0, Lyjr;->a:Ljava/lang/String;

    .line 13
    .line 14
    const-string v1, "moirai_pref"

    .line 15
    .line 16
    iput-object v1, v0, Lyjr;->c:Ljava/lang/Object;

    .line 17
    .line 18
    const-string v1, "android-keystore://hades_moirai"

    .line 19
    .line 20
    iput-object v1, v0, Lyjr;->d:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object p0, p0, Lmmg;->c:Lwin;

    .line 23
    .line 24
    iput-object p0, v0, Lyjr;->h:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-virtual {v0}, Lyjr;->a()Lyjs;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    return-object p0
.end method
