.class public final Libk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/concurrent/Executor;

.field public final c:Lluk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptStateProtoStore"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Libk;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    sget-object v0, Louo;->a:Louo;

    .line 9
    .line 10
    sget-object v1, Lnzx;->a:Lxhg;

    .line 11
    .line 12
    new-instance v1, Lnzv;

    .line 13
    .line 14
    const-string v2, "protodatastore"

    .line 15
    .line 16
    const-string v3, "shared/JarvisPromptState.pb"

    .line 17
    .line 18
    invoke-direct {v1, p1, v2, v3, v0}, Lnzv;-><init>(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Laayi;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v1}, Lnzv;->c()Lluk;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iput-object p1, p0, Libk;->c:Lluk;

    .line 26
    .line 27
    iput-object p2, p0, Libk;->b:Ljava/util/concurrent/Executor;

    .line 28
    .line 29
    return-void
.end method
