.class public final Lflf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lflg;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/ZoneId;


# instance fields
.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Lluk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/quota/AgenticDictationQuotaProtoStore"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lflf;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lxze;->a:Lj$/time/ZoneId;

    .line 10
    .line 11
    sput-object v0, Lflf;->b:Lj$/time/ZoneId;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;)V
    .locals 2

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
    const-string v0, "AgenticDictationQuotaState.pb"

    .line 9
    .line 10
    sget-object v1, Lndh;->a:Lndh;

    .line 11
    .line 12
    invoke-static {p1, v0, v1, p2}, Lnzx;->b(Landroid/content/Context;Ljava/lang/String;Laayi;Ljava/util/concurrent/Executor;)Lluk;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lflf;->d:Lluk;

    .line 17
    .line 18
    iput-object p2, p0, Lflf;->c:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    return-void
.end method
