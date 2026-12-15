.class public final Ldhu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldho;


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ldhb;

.field public final c:Ldhl;

.field public final d:Ldhb;

.field public final e:Ldhb;

.field public final f:Ldhb;

.field public final g:Ldhb;

.field public final h:Ldhb;

.field public final i:Z

.field public final j:Z

.field public final k:I


# direct methods
.method public constructor <init>(Ljava/lang/String;ILdhb;Ldhl;Ldhb;Ldhb;Ldhb;Ldhb;Ldhb;ZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ldhu;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput p2, p0, Ldhu;->k:I

    .line 7
    .line 8
    iput-object p3, p0, Ldhu;->b:Ldhb;

    .line 9
    .line 10
    iput-object p4, p0, Ldhu;->c:Ldhl;

    .line 11
    .line 12
    iput-object p5, p0, Ldhu;->d:Ldhb;

    .line 13
    .line 14
    iput-object p6, p0, Ldhu;->e:Ldhb;

    .line 15
    .line 16
    iput-object p7, p0, Ldhu;->f:Ldhb;

    .line 17
    .line 18
    iput-object p8, p0, Ldhu;->g:Ldhb;

    .line 19
    .line 20
    iput-object p9, p0, Ldhu;->h:Ldhb;

    .line 21
    .line 22
    iput-boolean p10, p0, Ldhu;->i:Z

    .line 23
    .line 24
    iput-boolean p11, p0, Ldhu;->j:Z

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a(Lden;Ldec;Ldif;)Ldfb;
    .locals 0

    .line 1
    new-instance p2, Ldfm;

    .line 2
    .line 3
    invoke-direct {p2, p1, p3, p0}, Ldfm;-><init>(Lden;Ldif;Ldhu;)V

    .line 4
    .line 5
    .line 6
    return-object p2
.end method
