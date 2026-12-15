.class public final Ldhw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldho;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ldhb;

.field public final c:Ldhb;

.field public final d:Ldhk;

.field public final e:Z


# direct methods
.method public constructor <init>(Ljava/lang/String;Ldhb;Ldhb;Ldhk;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldhw;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Ldhw;->b:Ldhb;

    .line 7
    .line 8
    iput-object p3, p0, Ldhw;->c:Ldhb;

    .line 9
    .line 10
    iput-object p4, p0, Ldhw;->d:Ldhk;

    .line 11
    .line 12
    iput-boolean p5, p0, Ldhw;->e:Z

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Lden;Ldec;Ldif;)Ldfb;
    .locals 0

    .line 1
    new-instance p2, Ldfo;

    .line 2
    .line 3
    invoke-direct {p2, p1, p3, p0}, Ldfo;-><init>(Lden;Ldif;Ldhw;)V

    .line 4
    .line 5
    .line 6
    return-object p2
.end method
