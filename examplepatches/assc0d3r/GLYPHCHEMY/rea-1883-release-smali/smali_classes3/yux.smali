.class public final Lyux;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyuz;


# instance fields
.field private final b:Lusg;


# direct methods
.method public constructor <init>(Lusg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lyux;->b:Lusg;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lusg;
    .locals 0

    .line 1
    iget-object p0, p0, Lyux;->b:Lusg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lyux;->b:Lusg;

    .line 2
    .line 3
    iget-object p0, p0, Lusg;->a:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method
