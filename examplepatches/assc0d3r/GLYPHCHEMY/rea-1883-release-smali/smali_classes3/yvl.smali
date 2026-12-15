.class public final Lyvl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Labyy;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lyvk;->a:Lyvk;

    .line 2
    .line 3
    new-instance v1, Labyy;

    .line 4
    .line 5
    const-string v2, "com.google.frameworks.client.data.android.experiments.ExperimentCallOptions"

    .line 6
    .line 7
    invoke-direct {v1, v2, v0}, Labyy;-><init>(Ljava/lang/String;Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    sput-object v1, Lyvl;->a:Labyy;

    .line 11
    .line 12
    return-void
.end method
