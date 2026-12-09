package io.github.forsigh.waze.extension.audioapps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Base64;
import android.view.View;

/**
 * What this screen is called, what it looks like, and the icon it carries.
 *
 * <p>The panel is built inside Waze, so it should not look like a foreign window bolted on top of it.
 * The settings row reads the colours of the row it is cloned from - background, title, accent - and
 * hands them over as intent extras; every screen here paints itself from that palette. When the extras
 * are missing (a screen opened some other way) the palette falls back to the host's night mode and
 * neutral greys, so nothing ever renders white text on white.
 *
 * <p>The icon is the GitHub avatar, embedded as a PNG because an extension carries no resources.
 */
public final class Brand {

    public static final String NAME = "Forsigh Patches";

    /** Palance keys shared between every screen we open from inside Waze. */
    public static final String EXTRA_BG = "host_bg";
    public static final String EXTRA_TEXT = "host_text";
    public static final String EXTRA_BAR = "host_bar";
    public static final String EXTRA_ACCENT = "host_accent";
    public static final String EXTRA_NIGHT = "host_night";

    private static final String AVATAR_B64 =
 "iVBORw0KGgoAAAANSUhEUgAAAIQAAACECAMAAABmmnOVAAAC/VBMVEUUGxwMWCsKXDAYo1QHWSpr3Z0enlaO06Pn0JMPIR4ZHxwYmVYFCmmRYC"
            + "ULWi+kp2kfpzQKJxUUpldkm2Yg6XNH3XFkoYVrXjPdxWHOnimbj4nV8dYfclBxcRYSoRYWZkZo9KldalpSmGoayDhSs5pz9nkpy21a0IxMz25i"
            + "aFUWeVDRs4kAAP+n3crWn1ZfYFEf5TmRb0FwZ1RdGQAZOEQEhjkvyWUq4GMz/5wLaUSZ/8z/f38z/8xmmlu8wXevpZKgmYaJgnVJNCFpPSiQeW"
            + "xp8YrM//9VSTRL3X8AAAAFBggVGyUNFhUTJCgJRy8JNysKVjMLJRYIZjUPh0kOeEUQl0wxNi4JdjcRp08PaENVV08VtleqqIyxtpIpKCcGNxZL"
            + "SUgr1nCLiHArx2lpZ1RKRjcERhiRl3cIhjgvRDN2d2cmJhknllYvuGcuZkuXmYQrdk6NpHgPWEJydVgaxmMpp1WTpYYx5XgjGxZlW05FOzAnt1"
            + "coiFCStY1zhmwoVjhqZmZQVDkBOjkuV0gyqGiFe2sKljkiGyhL9Ix0mHIvmWOlm4dN6IxXZE/PqE+3tqQAfwACVxnrx210pXaopHNJt3POtmpS"
            + "yIwVxFu1xZe0x6dJqnAHZhqTaDAEBgfot1RruYpQuoYBVVMEBQg3RkTKyKZL2IiMeFAEKCcqxldHyHYZvWKuiVD///8Af39Qd2QFBgfVtFY59I"
            + "cAVQAFNioZ1GsAOQQmaDjkuWoHNC7HmE4uNhsDMytnWDQ1iWRNmXDGuZVG1nmomnNQhmpzxY20hTNYWmPUqWvNmjUA/wADfzwFNCxD53nSpDJU"
            + "elm2llYGNC052oM654Q8fzwIKSgJKysCAgUA//8pdzlpOQos2E4KdBdIh1oGBwnP1LBNNxVu6Kc/Pz8THCQIBw1wqIQnhzjxwlQ2vHaLhFYHRS"
            + "lVVVVJKBF4Rg2kdjI5OUIMTUB/f38PDSBYY2NVQxvCu6UDLSsXFBoCOhM/vz+GVSUUtVFCPUMELSoQFBgAqlUDHOY0AAAA/3RSTlMZGF2ipfgd"
            + "//9g2VwD/9H//6PQ+wjx////////5gMNng3nGv8RCGFumg4P/wH//2UE/5IE/5Cd/xZnBQIFk/+zTlCf/3OTBW9iAP7+/v7+/v7+/v7+/v7+/v"
            + "7+/v7//v7+//7+/v7+/v7//v7+/v///v7////+///+//7//v///v7+B//+/v7////+/v////8C//////7//v/////+/5L///8Dz/////8N//79"
            + "/wIC/yr//wOz/wb+/yn//1L///////////////8BBJD/////0///BHeRUwH//////7b///8El3D///8J/5QD//////4C/////8eqJQT/Kf5RTg"
            + "MooH9/AAAgSUlEQVR42rWcB3wc1bXw173gBoQSCOntJXnve71//b3v+2b2zuyU3ZnVaJu2d8laS1bvki3Zkizbcm+494bjbuMC2KaHQOi9BEIg"
            + "hSSEkOT3nXPvzO7IlgETcrG2zs79zznnnnvuuWdwcNfSLi1a9D187tju+P3jTxx69NeC2R599NATj//esf0w92ma4xqO3fgNeNi+/djJB6Bzlw"
            + "v/YcMn+g6ef/3EyWMd2/9sEBsPX+K4L/5u7PW/dplNKL4ovqLt0QdOOpCjY+NnC/G9jg54nPj/xvXEg/aumSCKHwgu6/2hKccQoeMzhDgMJ9t+"
            + "8nr3hAefDVoCMLsTRm34xRMn4VcdHZ8RxF1jOO7Y44dcLrEpywRhGoLgJITg32gNvr7+8WMA/5lA/JDjxrw1wyVCr8FgUQkC7YnniROa4KSNmJ"
            + "/xgMA4pj7wiTA+BuISILz/1qOiWDIC+kC7cl7eCPuIMcIBcPCjTxz7eNP4GIhF3J6xM0RkEM1BiBCIMBqEjYYdIciA8fifJomNT3JjZ8QlCmEz"
            + "R9YDdFVUxGWyYAdAkynzr38Pp/r0kjj8lkibZINgcjDFYIdAO+DhE97WzKHyQMenlsTekzIKQXRJ1S5LFmYfZFQdgBwEng8E7BQyG9InPyVExw"
            + "MuUQxSDNGCsMyBXIXByQsh45ehkjRky60/MIb74zVCLIJvwDMERSkOGJIFYTJcTRBgJe8a9xlGmxEiNlEwnRx6n7tr0bVALFrE/R5+F4xXrVaC"
            + "YlByMdMEBjKSQbBZJHwrhH5p0NZmWDohRccujuUW7f3kED9Z1DEFfyorylPuuCh1MgjBujrn5RBUPYTX7jMZsAUugxClI2MP7934SSF++xPuAf"
            + "qzYJXu1gFCQjdRlINdEOi7mSYEnoTaaO/RdEtLur9IUYSIH5GuH7Ox45NB/Jj7zlvsd0E9u1qS0CSYHMjVRie4aT5gIEN/OlxZWVtbmQCMyyAU"
            + "RQx+afto7vNKiPu598eb3iko6XpckfJSUKRyIHZlCCNsktfa2u4DIQDA7ESiMlFZ27tPYxCmScR1SXZJh46NQnEFxI8XfXmG5SJFSR+KS1IZQu"
            + "BcYFeGqQnK4DQZ0iCE2cBA/3pr0/QHlp8ry6ro9R59/0qKyyF+uIf7tqcE4ZYAgvptpgmbIIoU6CCAoa0tepuvMmFBLOl9rTaFP7Eg3MmmOLre"
            + "Q9OuoLgM4i7u/4xvTMaRAR0V9h+X8jg4mI8aIQiEYHapwaBsa+tP+yoXLPBVViaQY0nvhtMUgulDUvTX4+j+xfF/Dd18BARMmuOf3akjBE4ZcU"
            + "mBRwXdhMzihOLIsEGAIEL9sXRlf9Tn8y04B+ZQSyGWbFgt2yCyXWBfaGg1/3jpc4s+AuLH3LdqanZKotniyhBI8Ai+l11OE4K5bAuCUgQMQ4sO"
            + "FtoTC3w+0EQCjBPakg0bhKI6xLieHEItB/VI41iw/qtCdHBTqoYndBUZssNZsAgFIYIWhCmMoiQQJARuOlobjSZ82Gp7ExSid8kGF4PA2UfyZI"
            + "dQDkOeSE385EizGCmJY1T6YjWdtERpWK/RFalJwiuQLZvgR6gDhgYfCN2nkXCictCPrbm5eQll6L375hJEXM/mUBnxNY07knHXsatKYm/HIbj8"
            + "OJUCQMTdSX1YUZQq0YLgS1FdaWyAIEIab0D3leloob8wu7mZKqO3dwmzCRkNTMr2eCQwj/izjV497jrk2Hs1STzA7JGFc2K8Kbszp7hVxYJAn0"
            + "T4KybPd0MhXhv0FzQ2ilt7m2tBGEtqa5tvFuG9HKSDvS+XFF1/74rP2lGDHviB0SWxkTvJGFwmxNCaZI2uq1m0CZcom9q4YhYnm0OEVA6GrNmN"
            + "9AMDttrmCafhF3KQnlFRhxBi6OwEnXqhk7aIrwhxaWNHEYENj6FkLjukKE0K2EhQtNRxOQQMjQCfHkwXwxiSaqltaXltUovWumFCCkXBBrxEpy"
            + "BluMmMjxwQwV4Gcel+bryLCcEaHFIul9MVFSB+JgZTMo/jgjlMwTZ5gFnyGV9JEDzRWloefrj3YaBWJuyjEOx0lIWh0JViaYQ4ih5iLA5Ksaqq"
            + "OEDdOb1GkRQFfye2ojkIdghmmFQ82uCgVoIw0unaBD2e3N2JlgknqxYtcy+F7tdxvx0Jsejwnhl0RCAE00a8qUbtktjroFKNyyqnzSSEIgTPG4"
            + "O3FQMpEkiHw34fWALMXecFE0JylSBcLEQSZ3z5/kUjICZy39Kpn25yi6xjSdRzy7Pmm6Bbgjl5sz2oYq6KddztH4yZDIFMCGYx/2C6FzTRmedN"
            + "CNEuCSYMURrLjbFD/PDJb9yk0K6rFNYveMo1WZXqAniCqsTLm68YoGbcW+/zDXab83zG8A0mfIPRVAvYREooQUiSaM5Iokspw5dVM77DHbZBfJ"
            + "n7zxy9ZAXcoyTRaEpSa9Bf0p/HPSIvuXhiHxvUXWoho76bOutwLEMyKaOlEl7728AcYXB2klEhRBA3LGbKlC+ZcwiF+Bw35qasBWEiiFKNJ0dF"
            + "IUnxuCfuSpERIS5iQEhnhAcpgw8cZrhycJXfl/D5wzyvAYTWjz+RSxDWsOtSwC1LivsL7zOFIMSl33LfPmtqw42BFG1KNlmTVBmE4lFaZfRVIx"
            + "efvGaEomGK4PMlKv21YfrGp4Eg8jKfyhMa3jEGqUji7pJwboALfIsNU4T4LTdxQpfEjFEvQrizNVldpS8h4K0KEmLXBg4TIoRCIZAFlYPPVxlt"
            + "P9EOz/52VELv3WL+vA0CFCvFh5g2qiiDW5FmTMT0B4UYw41VKCn0rEhlJkRZX1dS0al2gmqWjvtSoE1TIET7cB7JBGLRcKWvEoQQjqYKW0AZzE"
            + "Us73vt7iCNMZkgwLKGdHdRKKIbZiWdDRCA2MuNGW8KCny0CVFdDfGYoruRJhj0VMksvrQWO7imIQGYPfHTALgnI2T0hysLUb/PH4OFGJH7urJ9"
            + "d1ahF6cQ1SAJpXFhTVEpcL1wjeO/Ct0jRAc4y5+x76r6wFwYBFqF7kYISRazcRbuAwT1UTwu+mBofBjSAuAr6wIBeLc51t8CYY0/zWstfHD18l"
            + "zXnTiLdlo2MVTTeDYpWVOT1Kcn1yRBFB0IsYi7/61qJjApX1U0CQrRRyHiVZJtxYG6QBpY7mAgEbrPWiS/a4TSlSAJfyLRfOTI8uXLJ9BAt9Xs"
            + "VNIbeyJ6CcKtrgGI8R0A4IAZdQwjBWutrmaqqGaSUJrcENQE83lzAWjlQqhtmJGWhsu9kAGvgCns88MI9S+dec+dd0oShhMliKFkY+PONRIIna"
            + "kEzqxGPNIYCL0d8DcWex7KdpnXL5ksZW6wCnSZVS4bA9oDIdasAV23GR+G2nAS1dowyFy61O9rnrnhnipr0dgpUqcrSTnvjpo10s+qmUkoilvP"
            + "9mSVsRSC2zgeDxnq6mIqUJgsyuAoNwhCCuYpAzEhWJ7QWVyhB+oN4ysIgbNnZXgpQMyeueTGCa3WjNbpYl5X2dkI2jAvECF0vaYnK43/DtjEIm"
            + "4ME8BO9AkgoWEYINVlZWVKGUKUwSnsi1DUBPURpZnbaEtTSciwII9CwO+b7Z9046QqOwR2qy7cCoIwIaiyk94aiObHcItAElQbkroTRaB4vDBh"
            + "KMiAgoCRInay/CgwzKO6YEk7K4AhpL6+O92GK3ASikaNaAEcRmLJ6nvuJiUI1qknawrZZFCgM10CfQBEx3j6YVcNHqJHPB4dD7AgMLgsLYTRR9"
            + "mShBBeBgL13ZXRNEZ3mhYzouGEr9ZfC4G2pQ6+U4BVBCpZYTAlCLXR++wa5R/+HWxizAz6yZ10stIjuZIkVHeVKAt8MU8FCLIsE1uiUgA30VYZ"
            + "jkYrYd40YiHAgLyA379y0p3BIgQsQ5WurCixyVAyGaCDXE1jco3nhh8DxES1DDGzOr18T3kSukcIXUVBuKz+qC3IQCE4f1GyCIhi0gvC0VPdv+"
            + "qOGaHuaNoIp9sLLc33vCbbIZIgd1MSCmOBJz3n8Sa95eW/A4ixqgozhkJ1IKk5gHAXIVxBFmSbiVpBTrmoPkp5Sk1LL1gQ3gZjs7KyuzscDiei"
            + "uBi+W+TtEJ4es29qCub4V2u85T3l5eXXcY6vj1N1NEBmB9manFfJqgCBY0OS5VKmDD21+Jpo1wbRNC3QEA1DPsAH/5BhQTgBC8F7nithplwSjE"
            + "XWebVCGzoJt653dSWTXq/3H+5yTBznUXWqAHANcHS5B+ZtQMB/sjwim0/k11fLgm14BgyYO0Aa9bchgy98LhFO1PpnN98z6eESBASTXbB0KGON"
            + "Op8yRNApD0yl48c4Jqoej+qmGihTkrlIY1LH1244UGJJQ2KF9yRYo0PIbVMGCQSQApzlAj8LsBJ+/2z/hg0pGwTYm6ooFoUbO3PrqodBoFjGOM"
            + "a4VWxuPEjXeyIeXdWZMtxiSrRnDAU5OBwn9gw64esgrKHRfgOE+RjQ4MiYVHQSdASh87VB0KbntnbpqH/8aIxjLAoIKcrKVN0TKU/qTDtoEmKV"
            + "bE9ly001slxy2DBvQWswjNBmdOtRDK8QYuXM4dU2CDmfxzmIdudGY0B78Hg9O90WxL84/gUsQdfdSKF6crlITkV9UVwlWCWVBqhAgsNPyXV2QU"
            + "ByBPRhGJtpn1q371dnUBgwOEZAlCm6KQg3NQk4P9gj2gkju87xJQrBegUXVuFRPW4QBX6gxpWmYJFCINKwJM+z+QjEaIjBCNE2B9g0Ujk4+CuQ"
            + "x6SbbQcRhNBR3dQH02sEiEgj2h5+pI9zfAnIwFXDYWXuZK4iAupQk1lqPaoez7qL5wK7FGWAsO+pQIBnGJ2poksjodpJ0P7yPD8CQtebVPQ+aJ"
            + "QAARjgHzx4nTqOk3GOL7j1ZI03ibLQk96cN6vqSc9OOmBUT1Dq6yy6PvCXhNggZI1osVjs4d6bz8tFQ5Glqr7h07Idojqv630qFa6KeocLTnoj"
            + "3qTKTFRXb6AQXm8PxVKToIw+sM9cEmykqszdKuZTpROiTQqlbZ1AFFWR2tf82r59Lv6qDUaH29NHFQ4nVcErQY85CDdVRqEChOpJJnu8PUl8n6"
            + "Quo0/NeZO47MH1q/2a+F8ASGBe8W0GIeTUw3k5Ra4OIVaXweBjDNCwB13NeSImxGl4dHg8WRBATzJJ5e/Bbzw5DzLkXcTaXLA1p22HK6BljFQw"
            + "HvwIBNBPGapAtRiwB72mMdeIbkGlxqc6PKimJFw56Eo1GxyoxPPyqCclAbNLCPO1WHt7b29vvvPqFJCmob27bRBw0RGwCeaesDm6PG5qrRFQi5"
            + "ceQn8DmWUij3puwTRCsElN6y80N284n7qya2LJATJm7IyqDaKnHAxAZXJACE+uq0sFaz2bTHp2eRmEEoxLrS75KteHWQlSVwc5mVgq079kST5/"
            + "xYGtT7HnYB6iVndRwGD2FKIn0hjxUvNgEnLoah8kyMp3NPZAgIEQCuZT8ykrxB5FIbAIra+H0BbiqPaUKMlXHEaeijM5VEm6pyhd1csg4L9Iec"
            + "Rb/FjVHYgDKqpo9Hi8uS6whaCrs5NusZCradoJPqou0BCIQUx5/rnz4D7qRh4QfJ3+VG6FcKbLY4nBwyQBj95IeXkPg6MPDnydLN9RAfbggQRA"
            + "UOyknuGjDJ7OYXVajKSi6eZJvakAWOuIA448ReMQ0EUWRhqVhcfeyiMVJgR963Xc4AGLAAgPJCzjwWDKNWJuGF0cMH/IAT7QEIsVantb6U5swH"
            + "7cw6gNoQoYsh4v7acGnrxeC8IbmVNuvfGW77oBIdTGirMRVYU8iEwuE8KIdY7NKoCBj9UbJzKpVo3E2kIkE7IdBqsRXshD1FzsdWsOu6MYMIGW"
            + "V6yA1+wNBJk3OCC6AzJYbjSN9I68ud4zN5hGfgWRfwCsAhZ+/QbkyyB91qDZNYIMZbp16V5PbqsXO8c/bBWRihX4JRIAzTiAgNbjBXu4XAJWwp"
            + "Q+XkYhCCB/zYjWVsaoz87EGmBWj2WKEfAvxbKS/L2Rih4UQA6vv9y76wflFfgqh+8BY5zjOnacelq8Qg7FvU9aw3PFMCUkljLSKeZOSCjWkIkZ"
            + "5srMtU+Uq7LswvHsWyMAUR75QTm99FxFRQU8N5ZTpvI53yxCNMmjQNizliVRM1G0+KIZzegvaGxsBPi6t430LzUWTEmwzWFRoPzxkleUV5SzNq"
            + "diTvkcBgQQK65zTKTmYdOGNSJsu9GlLDZv7VU7Bc23xRe+MdrSD4uTUFpLReujlf0GzfZ35uEcrqC7z6Qob8SHFRGEmLNiBTzughe7TCTvRBPC"
            + "m82X1ntXVIugOgQzR4Fum+Yq5FRh6cqVK/1Rwmdw+2tV2EgRHDV8ap/Mw4IRMuJ9Wap0RrJiLkDMAYgVkcicyJxdFkT5RMf946gk+lpLcZzzip"
            + "IVhKDbDHRZTLP9sPrKnGiHHGYh1h4Nt/jx2bSIvIjjB/c5qvq80C2T+5wVj1WU74jMmfP9ighrjWAWIJZxE2EZmKXqEK3p0WlmIegrwZ5EpnJw"
            + "4lqUrtA1sAatvhD2r/KHa8MwMKJs0wNXK4Qunl3yka7yXRGEaGycM/cxmLciFWZjHEA4Z9wfHdy3lnd11XizQczJM0ELtDKFxfk2wyDUVeISTM"
            + "A0hcCDAYDzDuOaxwdZEnIqgyZKNLpdBst3zCMoufIIFcWuOXMrVuyosLc52HbNgQUx93VI9uUae+RgK7M5p7X3TK9aKO7ymPrgWT7X6YQhGm2A"
            + "DRdc8Phr0UNEMyQGbgqT4NA/hZBlPRdBmZdjh6YYtv7gscd+gI2KYxemBr4+YfnyHbNmPZuMF7c9BboZzVJDpr9i+sBiDczl4jaQIEe7Y9FCIY"
            + "EQvvZArL4d0hP4vYxysGQhZ3O7KMP3v08J5lZs3QqXfSdrw7kIS5KMy+3c8bWv7SiPW4Jwmskxnsm+uOlFAWgBF4pCI4UzkOLfQiUBKvnVguig"
            + "X8NjXJhLkbGqiCmEip0xzK2oWJhTTufFzs5W+AcZNXXcv3KOS9x1OIy+9syOJAasv7A5KBmXGiUINBOBkQg0eUUaYnXRQvtShEi0hOsLzDIBgg"
            + "rBhJDA+sACGcPcxxYOi/mbO4uVm0HlOkic7eV+h6O4Z1bjrCGZmmWxGECWWnE8kgC8Bzhc9wjMKigFW/lpfGELOAnwFg1hYtWvQJkZUsCDS26K"
            + "4Jj8PkUAhq2ScF+AbfVT91M2kdvreJL73D/C5L4GmhRkZmml8oOr8zRV5QygZ3DOgzkLv6NpdoSAZHIGpq7w5DP+LbDZc2obDcJhq0fGHUdZZn"
            + "U5qxEA/yjDwrtl4ReEmP2AJMZ/mXvSwX2R++aKGh0uWg7SoE6QWUYEBLlaZPkygY0MqgqsZWJFqcagr7IdJvLYmwDh07TELUTWWqI8CQZLELII"
            + "EHOZSSLEclF20p1Npg1Zuo6mlf8I+sgprSLbhCauVmoHaNzZpiAimxBo7RSCZlMRqHKLf6UftlpOhf2Tz4QLiTcTzatWhWXerCVGCFEGScydG0"
            + "GCB+ceXPjSeVRuCcKlTgQAB7f30hfH5aRWNonKpDVPIfg6OT6sy3SY4oXTQEa2XBWSwGQOO4EJGBWFcOFcOPzm0hdeWOVv0dAoSiXMMtgEk8KD"
            + "D/4TQORZ7o/Zg1NQxu2BXRdIK/81901IMRMzZMqDXgATYI+sjoNmeDsEsfJXIAmWGYHdp9i2M9v+5sX6c4VCAcwUoypWwMK2o2XpLDAcBIibDs"
            + "6fcGfQaZk2nsTV903cq3bghuQ/jz8iUnOHbEwe06VU/FXP4Uvql9BE4pDehcyAFW0Rje688hnC1585s/bFt9eeKpZ5jIAIgiTmHwRBzF84/yWR"
            + "FGvUYLQJ+XH//OQ32EbcYW4KDAxa2SvD9idYjuykq0gTwinMA0E0bQhiTtkqpYHtJkggEgIQ287s3v3IzAuPvLkN5lGY10wIs5xVrpmLEPOhvX"
            + "RaNstw4CAyTxC7vgUiYBD3c46pZhwjCFTkMpUKqSNUL+giYLxmIbol1vAWZE1ueQFyl9F60Me5ZcsWL142+dZlCa2ltp+NTbGaPQWzC+fOP3hw"
            + "4fz5EzbIVsxqJIzAPFJ10+f2WBDcy9wTxfy1YEE4hUDdPHTTCEFIfKcelJmVUlFAjBndMvmFF17YcurUMmA4MLD4wIGZy/6bf+WNODjFEoS+de"
            + "H8g6CLhS9VMQcMv5dbFtzWJld9mwqCQRzmHJsui6WszSb2AsiahoPUPdALATgiYrYomg6/ecuyAwPLLhw/vvvo4lsPLJtZ0MyCojJmGVL8LKpi"
            + "/sJJG4J0i4BWGxCje8HsG78IXspWxLHusmLPYhWRCSEPv46DhnkqgUJQfcF6cACEMPnc7gtPT558660zl53C7XGEcLvYvmxw+dybgOGl2/dZcz"
            + "L1e3Vh/3/lvjqypmbTyKCyCME8LJ/aoNBiWwbhpBCQqAGI95YdWHz0kelr1769+5HFiweWLc3gGEUIke7VS8owGMXCrbf/pWDtaVK/z8e+8tUn"
            + "7x8J8erIkoDivri5/5jKBxkELzC1EpYHIXXbFq9ffHT60x/s3v300++AaSyL0UIBG8RTCDHhdgMEF2B3INAQifwX7i8uqy66a5MNwgox6R4soT"
            + "okrOqYziEMAjJ3DQ31L25b/8Ybiyd/8DeTv3vh6Q8G1j80sC2qMQjJhBg6e3D+2Rt9lb5wfXc3LBsxwwIQU/c4fn55ndWPLpMETxVIawUEwhwt"
            + "m0NMiBQJ377l9snv3Tvw0PrFi9euvXD8g+l/dfShzz+0NJyiEE0SqyuqUiLzD259Lp1OF6KFRCIcLmzrxrOO5X5+ZcXZbz4Swgxu6OIL3YScyo"
            + "RXQUT13m7od+Do2p+uXTv9p9OPr3/o84/UM3U0KSaEXjP/4ITn0OlD8tWAup+Z0WiG/w0WoF4Bsb14bwQLrUkRwmkVDAhm6QCGTK6MYcRiDXW7"
            + "By5+/uLR6WsnTz4+/enpbzz0xm7caAGI0wgBr1pVfeuEe4rJtbpAfTjTncg4frLnyrK3u7gpJQga8bOkgNMsSGUuyhzI7BaOQCaT4bcNXLx48e"
            + "g7a49eOL72p/euv3fgFlpG4xL7FMLqiZqUG+95uFhnDBihWNr3P7ifjF4AeL21J2/eI8JiXhuEswgB/wLvauBJ+RePDlwceOfp6dM/QIa/ung8"
            + "RiUhin15whxFk3qktyWdhsVqxroVIPW3NoYRENMczxNbJuBqkjC9npPNmFrDI8cvrr/33rVrf/rOwPr1AwNLGwidwSQKQWv/mo70FwACttLDhX"
            + "qjAdJsz3M/33O1olAHrcmnnsCK/rG2ypzbnKXbbGh8Vwf7LOe+e+7UI/euf2PxOxfuPb74jc8fWLa0dh8NqqS+pwibTaXTX6BJjFB9fbQbx2kD"
            + "v784MkapVp5SqhwqQRCWkKCRHW+t0cAiwr5zZ7Zs+e7bt1w4fi+I4NYD6y8eWPamf1WtJlAIhQhMFNUilL6wdFKmPpr2LSi6qdHrth9HQc8zaz"
            + "RYmoht2AtMBXxpocinX4B6jUKs4e3/vfvC0fXrD9x6dGDpqUx7S0GjksgqRGYQsBqaF/pKNETTnVq78R/cHR9dwf6EQK2RGQWxQeDkObUIgVFN"
            + "ohbKzDQtWn/Li9seGVi8bPHupfVQ+AbWh7e3KFlFZhApukCYZ3TfVt+Aa9Z1H1PBPo2b9gqun8xxwG71YpkZnDynmgkrahMgYVgXpBqiC3zh91"
            + "58MfZebKbfB8pDCCz/9JTJbFLXiFlxEGhbkE7H1t3xcWX0Ds5xfatYrJkpQaAK5hXvNRPYRBSATEks4d+yMppqb89kZq9c2UIPoJJQ3WyYuDSh"
            + "eJtaLLrgv//dv738cTcUQIDzlbilD1JM2rHFKawMRaoa2cyyzquL+Vb6V7YEU/vSGn8CFh5QfRgIMYgyC0JzCT/7wr48kWOBzNS/GDEwrnJrBV"
            + "BcbyUuR0IIcrxmZxOFKGbXjAWwHduMlrgZPmn3N6+6uQUSBDKTBI/3bMlY+FZ9HmI7Ixq73jFKl6PcZPIy53jFHAilpB2TxLMVDyrMKOicEoil"
            + "/ZN9s1emUymZFZe3rIJFWG+KmJLg2WYlxAEuWMxp3d3/aw/38ie73aZjGlIwDz1CEsFZ//RM3ExrQWvHnABUE1WmDE0+cQIPTa3qbem9RcaqP8"
            + "mN6hDYkkrE/bRA/d9yozGMfuPRtGkvT3GSEeqgLjw+65kaUoQ4AUma2gTUd/VrsPIiJzDYI7W1MMmDxQiiWAajAxbygODqhNUMqYv+X+4bd3zy"
            + "W7CmTeOmEHNTwYIgoI1n5iql+hqj/8bZhYLPX5BhjKAzhBUN37Iqhnt1mMVECIJl9ESE9LfAZ/4nt+eOa7wjzvH8SAinHJz1zE3xUppRKxgnTh"
            + "jnfCmsJ6EmEdDkdn8vFB4ihCzl2RoKvAYmdp7fz/3dHdd8W55jHV+KAbDboa89M0suJVwzsPoNdCeiWmjz5gA7EGQSri0YBkIQsZOw/CvmNMkr"
            + "DvvkfQ13Sf6I52334ZHXn7lpzcisL2mrjGqpVMgIyBorAdL6YbrG8lgXcaVY+pX6til7P/1Nq+tIaf9DHr6psVTJQO0Wyps0QLjPgApRahdQ+9"
            + "bejsti4qIjg7Cd1Ff+tHuI/7CpBPHc63H7TkQGCrvCoRgUZWq47SOzvR+j3fTsvGDNuVP/wH1v2p92I/Orm6CmUjZrvWwQvAE3t8TqNCwNlVk+"
            + "Ge/waG9nd+UI1p7E1CmfxS3d+9fNeI4Vu9kgwCbqoulYXeDdkJGOxjIs1NNAPEZGYxBUF1Nf2f8Z3dz+1fFTIUdjryFBJFqO+iHcBxdOG6RYWd"
            + "JgYEoVQ1OA2LRuP/cZ3WEPxzim/GYkBIiCmoAGNbGJRKEYzfN1RoyYEL95df9ndXM73m8AxdXbp6yz7ZhaGV2AgH3JcLdm3z1jNrPuD44/x//6"
            + "wfHq83bDpA12Ihu0BhgeI3cLqRD+DP//CXrk/h+t21SCIB9C97GGhnZ4LMli07ofXculXaMkrNECICaEFsjgCjda30CKAPu5P+v/icP+s/1/eH"
            + "zd85s2wXioT4SjxtRNz6979dP0T9v/B7CgIxTgoWPcAAAAAElFTkSuQmCC";

    private static Bitmap avatar;
    private static Bitmap avatarSmall;

    private Brand() {
    }

    /** The GitHub avatar, decoded once. 132px is the size of a Waze settings icon on a 480dpi screen. */
    public static Bitmap avatar(Context context) {
        if (avatar == null) {
            try {
                byte[] png = Base64.decode(AVATAR_B64, Base64.DEFAULT);
                avatar = BitmapFactory.decodeByteArray(png, 0, png.length);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return avatar;
    }

    /** Same icon at header size, for the title bar of our own screens. */
    public static Bitmap avatarSmall(Context context) {
        if (avatarSmall == null && avatar(context) != null) {
            avatarSmall = Bitmap.createScaledBitmap(avatar, 72, 72, true);
        }
        return avatarSmall;
    }

    public static Drawable avatarDrawable(Context context) {
        Bitmap bitmap = avatar(context);
        return bitmap == null ? null : new BitmapDrawable(context.getResources(), bitmap);
    }

    /** Colours every screen in here paints itself with. */
    public static final class Palette {
        public final boolean night;
        public final int bg;
        public final int text;
        public final int muted;
        public final int divider;
        public final int bar;
        public final int accent;

        Palette(boolean night, int bg, int text, int bar, int accent) {
            this.night = night;
            this.bg = bg;
            this.text = text;
            // 0.58 read as pale grey on both panels; 0.7 keeps subtitle and section text legible.
            this.muted = blend(text, bg, 0.7f);
            this.divider = blend(text, bg, 0.12f);
            this.bar = bar;
            this.accent = accent;
        }
    }

    /**
     * Reads the palette handed over by the row that opened this screen, and fills whichever keys are
     * missing from the host's own theme.
     */
    public static Palette palette(Activity activity, Intent intent) {
        boolean night = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        if (intent != null && intent.hasExtra(EXTRA_NIGHT)) {
            night = intent.getBooleanExtra(EXTRA_NIGHT, night);
        }
        int fallbackBg = night ? Color.parseColor("#202124") : Color.WHITE;
        int fallbackText = night ? Color.WHITE : Color.parseColor("#202124");
        int bg = intent != null ? intent.getIntExtra(EXTRA_BG, fallbackBg) : fallbackBg;
        int text = intent != null ? intent.getIntExtra(EXTRA_TEXT, fallbackText) : fallbackText;
        int bar = intent != null ? intent.getIntExtra(EXTRA_BAR, blend(text, bg, 0.05f))
                : blend(text, bg, 0.05f);
        int accent = intent != null ? intent.getIntExtra(EXTRA_ACCENT, 0) : 0;
        if (accent == 0) {
            accent = hostAccent(activity);
        }
        return new Palette(night, bg, text, bar, accent);
    }

    /**
     * The palette of the row this screen is opened from: the row's own background, its title colour,
     * and the host's accent. This is what makes the panel look like part of Waze instead of a sheet
     * dropped on top of it.
     */
    public static Palette paletteFor(Activity activity, View list, View row,
                                     android.widget.TextView title) {
        boolean night = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int fallbackBg = night ? Color.parseColor("#202124") : Color.WHITE;
        int fallbackText = night ? Color.WHITE : Color.parseColor("#202124");
        // The row is the honest sample: it carries the exact colour Waze paints its own entries with.
        // The list container is second, the host theme third, our own neutral grey last.
        int bg = solidColor(row);
        if (bg == 0) {
            bg = solidColor(list);
        }
        if (bg == 0 && list instanceof android.view.ViewGroup && ((android.view.ViewGroup) list).getChildCount() > 0) {
            bg = solidColor(((android.view.ViewGroup) list).getChildAt(0));
        }
        if (bg == 0) {
            bg = themeBackground(activity, 0);
        }
        if (bg == 0) {
            bg = fallbackBg;
        }
        if (row != null && Color.alpha(bg) != 255) {
            bg = fallbackBg;
        }
        int text = title == null ? fallbackText : title.getCurrentTextColor();
        int bar = blend(text, bg, night ? 0.08f : 0.05f);
        return new Palette(night, bg, text, bar, hostAccent(activity));
    }

    /**
     * The host's accent.
     *
     * <p>Waze's theme sets colorAccent to a grey and keeps its brand blue further up the chain, so a
     * plain attribute read produced grey switches. Every candidate is scored for saturation and the
     * first coloured one wins; the last resort is Waze's own cyan, sampled from its settings screen.
     */
    private static int hostAccent(Context context) {
        int[] candidates = {themeColor(context, android.R.attr.colorAccent),
                themeColor(context, android.R.attr.colorPrimary),
                resourceColor(context, "waze_blue"),
                resourceColor(context, "colorPrimary"),
                resourceColor(context, "primary_color"),
                resourceColor(context, "accent")};
        // The most coloured candidate wins: Waze keeps several blues in its theme and the first one is
        // a pale wash that reads as grey next to its cyan.
        int best = 0;
        for (int color : candidates) {
            if (saturation(color) > saturation(best)) {
                best = color;
            }
        }
        // 90 rather than 60: Waze keeps a pale wash in colorAccent that reads as grey next to its cyan.
        return saturation(best) >= 90 ? best : Color.parseColor("#1DC4FF");
    }

    private static int themeColor(Context context, int attribute) {
        try {
            android.util.TypedValue value = new android.util.TypedValue();
            if (context.getTheme().resolveAttribute(attribute, value, true)
                    && value.type >= android.util.TypedValue.TYPE_FIRST_COLOR_INT
                    && value.type <= android.util.TypedValue.TYPE_LAST_COLOR_INT) {
                return value.data;
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static int resourceColor(Context context, String name) {
        try {
            int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
            if (id != 0) {
                return context.getResources().getColor(id);
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    /** How much colour a value carries: 0 for grey, high for a brand blue. */
    private static int saturation(int color) {
        if (Color.alpha(color) == 0) {
            return 0;
        }
        int max = Math.max(Color.red(color), Math.max(Color.green(color), Color.blue(color)));
        int min = Math.min(Color.red(color), Math.min(Color.green(color), Color.blue(color)));
        return max - min;
    }

    /** Copies the palette onto an intent, so a screen opened from a screen keeps the same colours. */
    public static Intent carry(Intent intent, Palette palette) {
        intent.putExtra(EXTRA_BG, palette.bg);
        intent.putExtra(EXTRA_TEXT, palette.text);
        intent.putExtra(EXTRA_BAR, palette.bar);
        intent.putExtra(EXTRA_ACCENT, palette.accent);
        intent.putExtra(EXTRA_NIGHT, palette.night);
        return intent;
    }

    /** An opaque colour carried by this view's own background, or 0. */
    private static int solidColor(View view) {
        try {
            return view == null ? 0 : colorOf(view.getBackground(), 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Digs the base colour out of whatever drawable the host used.
     *
     * <p>Waze row backgrounds are ripples over gradients and layer lists, not plain ColorDrawables.
     * Treating only ColorDrawable as a colour meant every sample failed and the panel fell back to the
     * window background - white rows in Waze, a grey panel on top of them.
     */
    private static int colorOf(Drawable drawable, int depth) {
        if (drawable == null || depth > 5) {
            return 0;
        }
        if (drawable instanceof ColorDrawable) {
            int color = ((ColorDrawable) drawable).getColor();
            return Color.alpha(color) == 255 ? color : 0;
        }
        if (drawable instanceof android.graphics.drawable.RippleDrawable) {
            return colorOf(((android.graphics.drawable.RippleDrawable) drawable).getDrawable(0), depth + 1);
        }
        if (drawable instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable layers =
                    (android.graphics.drawable.LayerDrawable) drawable;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                int color = colorOf(layers.getDrawable(i), depth + 1);
                if (color != 0) {
                    return color;
                }
            }
            return 0;
        }
        if (drawable instanceof android.graphics.drawable.InsetDrawable) {
            return colorOf(((android.graphics.drawable.InsetDrawable) drawable).getDrawable(), depth + 1);
        }
        if (drawable instanceof android.graphics.drawable.StateListDrawable) {
            return colorOf(drawable.getCurrent(), depth + 1);
        }
        if (drawable instanceof GradientDrawable) {
            // A gradient has no single colour; its first colour is close enough for a panel wash.
            try {
                android.content.res.ColorStateList colors =
                        ((GradientDrawable) drawable).getColor();
                if (colors != null && colors.getDefaultColor() != 0) {
                    int color = colors.getDefaultColor();
                    return Color.alpha(color) == 255 ? color : 0;
                }
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    /**
     * The background the host actually paints behind its rows.
     *
     * <p>Only a short climb: the row, its section, the list. Climbing further reaches window-level
     * backgrounds that are transparent or black, which is how a panel ended up pure black inside a
     * settings screen that was #202124 grey.
     */
    public static int backgroundColor(View view, int fallback) {
        View current = view;
        for (int depth = 0; current != null && depth < 4; depth++, current = parent(current)) {
            Drawable background = current.getBackground();
            if (background instanceof ColorDrawable) {
                int color = ((ColorDrawable) background).getColor();
                if (Color.alpha(color) == 255) {
                    return color;
                }
            }
        }
        return fallback;
    }

    /** Last resort before a hardcoded grey: the activity's own window background. */
    private static int themeBackground(Context context, int fallback) {
        try {
            android.util.TypedValue value = new android.util.TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.windowBackground, value, true)
                    && value.type == android.util.TypedValue.TYPE_REFERENCE) {
                return context.getResources().getColor(value.resourceId);
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static View parent(View view) {
        return view.getParent() instanceof View ? (View) view.getParent() : null;
    }

    /** Mixes [foreground] into [background] at [alpha]; keeps muted text readable on any panel. */
    public static int blend(int foreground, int background, float alpha) {
        float a = Math.max(0f, Math.min(1f, alpha));
        int r = Math.round(Color.red(foreground) * a + Color.red(background) * (1 - a));
        int g = Math.round(Color.green(foreground) * a + Color.green(background) * (1 - a));
        int b = Math.round(Color.blue(foreground) * a + Color.blue(background) * (1 - a));
        return Color.rgb(r, g, b);
    }
}
