.class public final Lqc;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lqb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lqb;

    .line 2
    .line 3
    invoke-direct {v0}, Lqb;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lqc;->b:Lqb;

    .line 7
    .line 8
    return-void
.end method

.method public static final a(Laae;)Lapp;
    .locals 2

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lqe;

    .line 7
    .line 8
    sget-object v1, Lqc;->b:Lqb;

    .line 9
    .line 10
    invoke-interface {p0}, Laae;->a()J

    .line 11
    .line 12
    .line 13
    invoke-direct {v0, v1, p0}, Lqe;-><init>(Labf;Laae;)V

    .line 14
    .line 15
    .line 16
    return-object v0
.end method
