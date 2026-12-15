.class public final Llel;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Llhz;

.field public static final b:Llhz;

.field public static final c:Llhz;

.field public static final d:Llhz;

.field public static final e:Llhz;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Llhz;

    .line 2
    .line 3
    const-wide/16 v3, 0x1

    .line 4
    .line 5
    const/4 v5, 0x1

    .line 6
    const-string v1, "remove_account_api"

    .line 7
    .line 8
    const/4 v2, -0x1

    .line 9
    invoke-direct/range {v0 .. v5}, Llhz;-><init>(Ljava/lang/String;IJZ)V

    .line 10
    .line 11
    .line 12
    sput-object v0, Llel;->a:Llhz;

    .line 13
    .line 14
    new-instance v0, Llhz;

    .line 15
    .line 16
    const-string v1, "commit_transient_account_api"

    .line 17
    .line 18
    invoke-direct/range {v0 .. v5}, Llhz;-><init>(Ljava/lang/String;IJZ)V

    .line 19
    .line 20
    .line 21
    sput-object v0, Llel;->b:Llhz;

    .line 22
    .line 23
    new-instance v0, Llhz;

    .line 24
    .line 25
    const-string v1, "google_auth_api"

    .line 26
    .line 27
    invoke-direct/range {v0 .. v5}, Llhz;-><init>(Ljava/lang/String;IJZ)V

    .line 28
    .line 29
    .line 30
    sput-object v0, Llel;->c:Llhz;

    .line 31
    .line 32
    new-instance v0, Llhz;

    .line 33
    .line 34
    const-string v1, "sync_account_state_api"

    .line 35
    .line 36
    invoke-direct/range {v0 .. v5}, Llhz;-><init>(Ljava/lang/String;IJZ)V

    .line 37
    .line 38
    .line 39
    sput-object v0, Llel;->d:Llhz;

    .line 40
    .line 41
    new-instance v0, Llhz;

    .line 42
    .line 43
    const-string v1, "embedded_reauth"

    .line 44
    .line 45
    invoke-direct/range {v0 .. v5}, Llhz;-><init>(Ljava/lang/String;IJZ)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Llel;->e:Llhz;

    .line 49
    .line 50
    return-void
.end method
