package xyz.russianmusicarchive.spotify;

import android.app.Activity;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** Знак архива перед исполнителем в плеере и в нижней полосе, пока играет запись из архива. */
final class Badge {
    private static final int EACH_MS = 1000;
    private static Activity screen;
    private static Drawable logo;

    private Badge() {}

    // Всё ниже — только в главном потоке.

    static void resumed(Activity a) {
        screen = a;
        update();
    }

    static void paused(Activity a) {
        if (screen == a) screen = null;
        Settings.MAIN.removeCallbacks(UPDATE);
    }

    static final Runnable UPDATE = Badge::update;

    // Spotify переиспользует и пересоздаёт строки при перелистывании, поэтому сверяем раз в секунду.
    private static void update() {
        Settings.MAIN.removeCallbacks(UPDATE);
        if (screen == null) return;
        try {
            Context c = screen;
            int title = id(c, "track_info_view_title"), subtitle = id(c, "track_info_view_subtitle");
            if (title == 0 || subtitle == 0) return;
            walk(screen.getWindow().getDecorView(), title, subtitle, null, Archive.playing);
            Settings.MAIN.postDelayed(UPDATE, EACH_MS);
        } catch (RuntimeException e) {
            Log.w(Archive.TAG, "знак", e);
        }
    }

    private static int id(Context c, String name) {
        return c.getResources().getIdentifier(name, "id", c.getPackageName());
    }

    /** Название идёт в дереве раньше исполнителя той же песни: отдаём его дальше. */
    private static CharSequence walk(View v, int title, int subtitle, CharSequence name, String playing) {
        if (v.getId() == title && v instanceof TextView) return ((TextView) v).getText();
        if (v.getId() == subtitle && v instanceof TextView) {
            mark((TextView) v, playing != null && name != null && playing.contentEquals(name));
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) name = walk(g.getChildAt(i), title, subtitle, name, playing);
        }
        return name;
    }

    private static void mark(TextView v, boolean on) {
        Drawable[] now = v.getCompoundDrawablesRelative();
        if (on == (now[0] == logo && logo != null)) return;
        if (on && logo == null) {
            byte[] png = Base64.decode(PNG, Base64.DEFAULT);
            logo = new BitmapDrawable(v.getResources(), BitmapFactory.decodeByteArray(png, 0, png.length));
            int size = Math.round(16 * v.getResources().getDisplayMetrics().density);
            logo.setBounds(0, 0, size, size);
        }
        v.setCompoundDrawablePadding(Math.round(6 * v.getResources().getDisplayMetrics().density));
        v.setCompoundDrawablesRelative(on ? logo : null, now[1], now[2], now[3]);
    }

    private static final String PNG = "iVBORw0KGgoAAAANSUhEUgAAAGAAAABgCAYAAADimHc4AAAbZElEQVR42u2dd5hU5dn/P89zppctsMtSZJe2sPSOShTFQNSY2BVLYmIQiaB01OR9rwRjQ1Fj15hiXhXFwi8mxhYrUTdS"
            + "LBRF6gKLrHR2ejvn/P4456wDO7NsmV3Z6LmuueDAntmZ7/d57n7fj1haqXOUSwF0QDPvBwNjgdOAPua9nW/nlQTWApuBt4FK8x5AAgJQG3oDcRQClLQ3mADMBU4FXHx3ZbpiwLvA3cCb"
            + "GTCsd8lsxJj/p5rAv2G+zjDB19Je3/YrHQuXiZGF1wQTQ2s3NIoAmSZyFqS9kWa+mW7+jGyAwG/TlY6FbmKkpS3cBea9ngkvmeFeAzoArwG/TQNemttJfId5dpFuYiTTiPitiWUH815m"
            + "I0CYLHU0HzjdVDIW8N9dTbssIpImlq+Z2Orpi1hmED1LgNHmg8e8daPrOrquH8sf0W5iOdrE9jBRJI/Q1AtM2ZVsL6alwyGw2wSqph3LRFgkTDAxVi2pItPAPwX4jfn3dgG+EDqbtmxj"
            + "/8FaCvMlDodA0zQ0TTtWSVBNjE+xSLCl/cBN7UnB6rqOlOD3efjnqy8BcPqEiZR2L0FVIRrTQdeRUh6Livom05+qc8ROMR0ItT0pXF3XcTgEqVSKJxYv5u1lbzNy+AjOPP0sBlb0QQei"
            + "UR0ESHHMrC0L41OBZcqkyQsk8EegVzZb9dgVQQJV1RFCYeyJw+hU3I2lL/6Nt955k+pdu8jPK6RblyIURZBIagjzmW963ZgYHwcsFksr9f7Ap6aMarc2vqZp+P2STZurue+hB9i8aQP5"
            + "hYUMGzKMc88+l/59exCLQSKloXzzYkk3lfIwZdLkBecD5x5pn7Y7D0gIYjGVTsUFnDDmRHbt3k119XZ21dRQ+WElhw6F6FFWRmGhm0RCr3vmGyTABqxRJk1e8GugfyYvrd3FBKQkmdTw"
            + "eJyMPf4EQqEoW7dtQVEU1q1fx/KVK3C6vJT37oGUgmRSQ0rxTcWPJJBUJk1e8L9ASZqGbjMFeqQjlYsVKYQglTKsnxOPH4aiOFm9bjUet4doNMp/PvwPO6p3Ut6nnOIiL/G49k3tBgGk"
            + "lEmTF9zX1jEeTTOsF7td4HIJbDYBCDTNIENHbxEgQgh0XSeR0Bk+rB8dCktYsWoFUko8Hg9bqrbw4YoV+Lz59C0vQ9ctZS7aEnyADsqkyQt+16Y2mKrh80m2V9fw0KOPsH3Hl6gpcDrd"
            + "5PmduF0CRQo0zVCszd0dQgiEEMTjGv0ryuhRWs6qj1YRi0fxef1EohEqP6xk/4Fahg4eiNNp+yZEkiKWVrad/66qGl6vpLq6hlsXLaSmZheKIlFsNgryC+jTq5z+FRX0K+9H1y7HkZ9v"
            + "Bx2SKUgmqfNwLXCb8nvz8iRr127m7gfuIRisxeXyoOsawWCQin4VXDt1Ot27lxAKaShK26nCNiNAVTV8XsnWbTu5fdFCDh46iNttgKDrOik1RSKRQNd0XC4XJZ1K6F8xgIryCnr17ElJ"
            + "SQluN6gqpFLGn0355NbO27hpG/fcfy/79u/F5XIDEI2Gyc8v5JdXTeX40UMJhbQ286DbhIA68KuquW3RHRyqPYjL5UbT1Hoiw7Lpk8kkyWQSIQU+r4+y0jL6V/Snf98BdO3aDZ/Xi3JY"
            + "JKXxJGzbXsPtdy3kwIH9OJ1OAJLJJLquc9WVUzh9wjhCIQ0hJK2tFlqdgHrgBw7ich4OfkMy3HgP1dgduk4qlaJXz97cOPd6OnToQCqlN1kc+XySLzZUsfDuO4hGI9htdnR0NF0nFo1y"
            + "2aTLuej8HxOJGNZia5Igj0XwLfPUimwKIfB6fSg2ha5dujFtylSKipoOPoCiSEIhjYp+PZlz3RwURSGlpgwwhMDj8bB4yVMsef5F3G4jQdiaYW55LIJfHzSFQKCW0uPK+M2v/4fy8p7E"
            + "4803Gw0SVIYN7cvUyb9EVVXQTd9EB6/Xy5Lnn2Hxkhdwu4w8VWtxoEyavGBBa5maOQFfKgRDAYYOGc782XMp6lhIJNJyS0VKSSym0r+iO1K4WfXxSpxOZ91qdzicrF7zKUI4GD6sP4mE"
            + "1ip+gmwt8Ldsrea2u1oGvpQKgWCAsSecxK/mzcfv8xGN5s5MVBSFYFDlvLPPZNxJpxAKhVAUpU4E+nxennluMS+98iZ+v0RtxndoUwIs8DdsrOLWO26jtvYQLqeryeBbCjgYDPCjM3/M"
            + "nBnXIYSNRKI1EiySRFJnypW/oLxPOdFo1Pwdhtjxer08sfivvPfBR/i9CqqqHZsEpIO/8K47CIaCOJ3OJqcHhTDSitFolMsv+QlTrvypaffrreKlWrEjn8/FlCunYnfY6z6zrht6RlEU"
            + "Hv3To2zcXI3HI9E0/dgi4EjwQ+FQs8FPpVKoqsqUX0zh0ovOJhLV0LTWDZZJKQmHNfr17c65Z51HJBKu22m6rmOz2YhGIzzwyP0cPBjEbidnlpE8VsC3HDCn08msa2dz1hmnEQiqpjPU"
            + "+vEZRZFEozpn/+gsKvoNIBaLIYSs+1xut5sd1Tv4818fR1GsEqpvmIBcgi+EIJFI8IsrruL7p47g0KEUUrZtelpVdTweG2f/8BxUVT3MAVNVFZ/PR+XyD3jjrWV4vTIn+kAeC+Bbl81m"
            + "4x8vv8jGzbvx+Ww5V3iNE0U6o0cNY+SIkUSikcOUvq4bcaqnn3uKqqqvcLlki0WRbG4yxe+XfLGxioV335kT8HVdx263U7W9ijvuvpOar/bi9cg2J0HXdRRFcP7ZF2K32w/7TpY+CAQD"
            + "LHlhCUKAThsTYAAlWPvZJhbds4hQM62dbDrA5/VR81UNt925kJ27dudsqzfNQdPp17cngwYMIhaLHbYLrM+4fOWHvPfBcnwe2aLvLpsuq0HXNZ5+9hn27N2Nx+MxXPlm2PmZlKuqqng8"
            + "Hr7aXcMtC29j586v8LUxCcYugO+fOiHjZ7R2wt//+TdC4SSKbL5SbsYOMDJq10y5mh5lvQiFQthsjQ8LSyFR1RSxeIJUKoUUMisJ+w7s5ZY7bmdrVXWb7gRjF8DQwUPoUdaDeDx+GBG6"
            + "ruN0OqnaVsXby5bh9ohm+wayOdZKMgnHdevMjfOup3NJFyLRSJ0Lf7TQQjQWpSC/kPmzZtKlc1ci0XDGZ1VVxe1ys//APm5eeCsbN1Xh97UdCYaRYWPokGFGXuKInWBU5Tl45fWX2bc/"
            + "jM3WPIUsm7dCBOGwRtfOxVw/Zx7FRZ2IRqMoDZiNUkri8RiFhR2YN2sup5w8mrkzZ9O1y3FEIpkJ1DQNl8tFKBxi4d13sH5DFb42JQGGDx2Ow+moJ+ctAmpqdrHqo49wu2g7AizHJRzR"
            + "KO3ehRvn3kBxUTGxeCxjrEZKSSKRwOfzccOc6+nTu5S9e1N061rCr+bfQOeSLlkJtJyzcDjE7XfdzrrPNhmBsVYmwfBLoKx7DzoVdSKVyrQLDNP5rXffIBRONStUIlvqPYbDGmWlXbh+"
            + "zg3k5xcQT8QPI8Eolkpit9uZO2MufctLCYU0HA4bkcjXu6hjx6KsBGqahsPhJBqNcufvF7F2XeuTYNSdauTl2anoW5FFDBmLY2vVVtZ/sRGXSzTZIpK5cOHDYY0eZV2Ye90c8vx5JEwS"
            + "rNiOEJLZ181h8KBygkEVRZHo+te7qKx7F2ZfO8t8NtEACQ5isbYjwbL6+pb3y2rjWN9x1ScraU6sUOYqjhKJaPTv34t5M+bh9+fVJbkRgtkzZjNm5CATfKV+dipipAjnzpyL2+1uOgmt"
            + "1JBhGRy9e/XG6/FmNLctXbBm3RoO1SawKU1TxjKXplsoZJIwcx4+r494PM6s6TMZO2YogQzgf531koTCGgP692b+rPm4XI0jYdHvF7F6zQZ8XtkqXTFCGCUwxUWd6NihIyk1ldEastvt"
            + "7Nmzm81bN+NwNk0Z5zQlKaVRida9WwdKu/dm5PBRnDx2BLUNgP+1f2A+272I8t4VLF+5nEQyYZae6BkdoXg8zvJVK+hR2puy0hLicTXHCRujxNHrVVj3+Rfs2LEdh8NRD2ApJdFojKKi"
            + "IoYPHUgi0fh8tWyNsG4wpDN4YAVjTxhJIKg3aJ7WezaoMnhQOXNmGBULqprM+GWsnZBIxLn3wXv5+JPP8Ptzn7GyWqG6denW4MpWFMnOnTtRU03LXcjW8SQF8YRONNr0WksrTztieH+u"
            + "/eW1aJpeV5qSiQS73U48EeeeB+7h/cqPTMWc+9xtl85dspYvGztSoearXUZoogn5AtmaZlxzxYFRhqJy8vdGct0115FKpY5KQjKZ5IGH7+e9D1aS51dySoKmQUFBoVHAlWEXGBadjdpA"
            + "LbW1h1Bk48smj9mGDEVRqK1VOeWkMUy7elqjSEDAg48+yLL3c0eC4Q9Ans+P05Et6qvXhU9i8XiTCv2P6Y4YRVEIBFW+P34s15gkWInyTCQoioIQggceuZ+33q0kLy9HO0EHl8uNYlOy"
            + "9rFYPQlHZtLaNQHpOmHC+LFcdeWUOv8iW5hYSomiKDz82MO89U5uSNB1cDgcKIpi/u52UhuaO6VukHDmD07hJ5dcQSwey9q0YZFgs9lyRoIOKDYFKWTO60Rl+2nAUwgGNc758Q+49KLL"
            + "CYfDWcVBJhLyW0CCAFLJFKqmNmxiiqaXz8j21gUZiWhcdP6PuPSiywiHw6Y4ODoJr7/1frNJEALiiXidEVB/Exjy36bYcLtc6Np/KQEGGAYJl1x8DpdedBmRSDirTLZIsNvtPPyHh3j1"
            + "X8vIz1OaXiopIRwOkUgkzBWu1yNINWuHfH4/6n8zARYJ4bBBwgXnXkw4HMrqc1gK2+Vy8eifHuWV15fh9zeeBCs/vP/AAeLxeJbfI9A0lTx/Pk6Hq0mVfO24Mdsg4aeXXcCPf3gOgUBt"
            + "1njTkSQsffEVfD6l0QE8IWBH9fasYQ4hQE2pdC4pweNpWk5Att/RBMbKi0Q0rrzics74wVnUNoIEj8fNE4ufYOmLr+D3S/SjCmzDEdu2fRtSEQ3ulM6dOtNU579djyYwFKIRRZ06+Uom"
            + "jJ9IIBBokAQAj8fDk08/wZLnX8LjyU6CVQO1e3ctW6o243Q4s5qhUpGUlpbRVCu13Y+dtEhIJnWmXX013x8/gUCwcSQ8/exTPPv83/F6M5NglJ/Aus/XcuDAAWw2WwYChFE36vHRo7Qn"
            + "qWMhGvpNkKBpkEoZJIw/+bSjkmA1Xzzz/NMsee5rEo7EV03BilXLs4JqZM0SdO3ajeLijiSTevshQMvhoL10Eq65egonjx1HMBhsIBGUmQSjK9IqSZes37CVNetW43K5MipXISCZTDF0"
            + "0FBTAevtQwRpmo7bJbHZRM46TiwShFC4ZspURg4fRTDUeBKeec5oTRXi68/z0qv/IJFMZDVzrd6BESNGkUwe456wNZpGVTU8bsH6DVvZu+8AHrfIWSbLEAlGnnbWtTMYMnBoI3aCflhr"
            + "qt0uyM+XvP3uByxf8SFejzfL6pfE43HK+/SlZ1n3JqUi25wAw1U3RtPk50s2bdnBzXf8joV330bN7r1mAa6as4xcMqnjcjmZP3sOgwcNPcpOoI6EF/72PE8+s4TtO/bw3NIlOOz2rGJS"
            + "CCMHMO5743A6adZObtVRBXVDmQCXQ3CwNkwyEWfvvj08+IeHqa09hKqqFBd3Yt7M2fTpXZqxdKWlc4lisRh33nM36z5fg8/nPyrRqqri9+cTDNZmsXzMnZZKUtSxmFsX3IrH7W7WzKFW"
            + "I0AIUBSjrMPrhWXvr+LxJ/6MpmnE4nF0TcVmsxuz3uIxvB4f06dO48QxQwmGjLaHXIyatEiIRCLctugONm764qgkGFmwFIpiy7r6FUWhNlDLFZf9nIsvOItgsHkTVmRrgZ9IJNmz9wCa"
            + "HueD/3zCw394kGAoaMRThMBm5lc1TcPldBGLRbnr3rtY8sJLOJ0Cp13kRCRJKUgkNLxeD/NnzaG0exnhSPio4qgh8I1BUHF6lPZg4mmnEYk0f2xCzneAphm9Yy/8v5d5dukSOnUq5uDB"
            + "Q6hqCpvNaPmRUtYbum2l9MKRCMePOp6f/+QKjjuuiHCYumdoYbm52y3Zu28/tyy8jZqvanC73c0q6JJSEgqHmDfzBk7+3ogWzReSuY/ZQySi8sGH76OqKfbu21+3oqx4ejQWNXOnop6+"
            + "yPP5WfnRCn5z82/5x8tvAqppn7fMbzDaUDWKizpy47zrKelUktYV39RGvjBjRh3PCWOGEw63bHHklIBUSsXvk7z97rtUbavC7fZgS5u9YG3dAf0GkpeXX6+SGkDVVLxeL6FwiD8+/hg3"
            + "3fY7Vq5ajRDg81l+g9YkMixRJwREoho9y0q45be30Lmkc8aq54ZN3CQFBQX8/CdXgi5aPOswZ6WJqqrh9yus37Cdh//4UD0FajRoxBk0cDAL/ufX9OpRzopVK4jHY3X64MhEitPpZM/e"
            + "3bxfWcln6z9DoJCfX0hBgQunQyAwHC9LnGV6CWGYvk6nwO0SSCnYuGkHb//7HbZtq8pag5q1ZyCZYPrU6xg8sBehSMun8NpyA75Knl9h85Zq7rp3EfF4HLvdcViAy5L7ef48AAb278MN"
            + "c27g7vutIXruw5SuBaDL6UZHZ8PGL1j/xecUFRUxcvhI+vcbQM+ynhQVFeFySbMarX41QzwOhw4F2L23hs1bNvPxp5+wZesWQuEQbpc7q5nZUI/bmrWfMmbUMOymF9+iEZstUcIWSHl5"
            + "kk/XbOC+B+/nUO2henETKSXxRIJwKMjgQUNZ8L8LjB4sj8LGzdv4/QP3sXvPV3i93qyWj7VKk8lkXdOc3++nc0lnCgsKKSwoxOPxYrfZEdKYtFIbCHDw0AF2795NIBQgHotjs9lwOp1I"
            + "qTRrhI4QgkAgwCnjxjNr2jRSqtHK1NxBIs0mQNM0bDaJwwGv/ustnnrmKVKpFA6H47DxkgDhcJh+5f047dRT6dO7L926djOHpRpjLHfV7OH3D9zP5i0b8fvzzLCE3qhZcslkElVVG7TX"
            + "7XZ7XdGW9dlbXrVXy7iTTmHW9OmomjWtV7QNAaqq4fVIAsEI/7f4Kd5+9y3cbjeKVNB07TCzMhaLcdaZP+KySZPweWzEE8YM0MMb8SThSIzH/vwn3qv8N16PFykbV/PfmBmirXHOjFG/"
            + "GuCEMScyc/p0bDYHyWTTSWgSAcZPGnb+Z59v5pE/PsaO6u34fL4jvqRACIjFYvzs8p9x3tmnE45AKmVUSx8JmKbp2GwCux3+8fKrLHl+CclkEo/Hk9OQdVNMzcbsFMsbHjViNPNmzsZu"
            + "t5tDpUTuCbBK8lwuwcuvvsHiZxeTTCZxu9315LbRLRPip5f9jEkX/JDawNHHzlgg+3yCtes28dQzi1m/YT0ul6tOUbY2EZahEI1GAXC5XHU7ueHSyQDDh41i7owZOJ2uJpHQKAKsJgWb"
            + "Inj8ySf556sv4fV6TEWmZSioDXD6hDOZdvWVhMNqk8bOqKqGxyNJJFReef01Xn7tZfYf2G8QoeSeCEuEWcALAWf+4Iccd1x3/vLEX1CERB6l78siYcigYcyfPQeXq/EkHNUPMFa+jt0m"
            + "uP+RR/jXm6+Tl5dXVw1WrxM+GqZ/xUBmXXsdqZQwxZFoYihZQwiFoYP7MnrECShSUv3llwSCAXSM9qSW2N9W74IRdFOJRCOgw7Ahw7jq55M58/SJDKjoQWFhSV06siFfwRhj46Z65w62"
            + "bK3i+NGjcTrtjZprKpZW6gkaOLZK0wxL5a9PPsvSvz9PQX5BRlPR+jIul4ubf3MzXTt3IhZv2Zw3ow1J4rBD9Zd7+M/yD1m+cjnbtm8zeo8dduw2e5PC16qmoqYM6wmgqGMRFf0qGD9u"
            + "PEOHDDRDKZppXiu89U4lDz/2MDabrU5ENbwTggwZNJT5s+fg8biONt80KZZW6mswzgSud4KGBf67//6Q+x66F6/XayYd9Cx1mxFmXzeXcSeNIhjMzXhJS+Q4HYbJG47orF23ljWfrWbj"
            + "po3UfFVDOBI2YkuIugJZ6++6dnii3ev1UlhQQI8evRg1fCQDKgZQXJwPGCcu6WlHX6mqSn6ewmtvvMcf/vIoDrujkTrBIGH61F9SUFCIqtZLVVpYr7UBm0wC9CNTdUbTXIKlf1+aNhFF"
            + "zzrZ9ryzL2TcSaNyOgLektGJpE7cHFs5etQQThgzhHBEZ8/ePXy5axc7v6xm3/59hMNhEskEmqqSMqeu+Lw+8vPy6VTciT69elNUVIzP50BRDE/ZmBFNnVg6skHk9IknE4lE+b+nH8ft"
            + "cjdIgqqq5OXl8fGnH7F67WecPvFkcxC4qN9SA5tswOvA+UdGlTRNx+sVfPTJOnZ+WZ01L6ooCqFwiOHDRnLZxRcSjbTOhNl0ez8dsG5dSygrLUGI4cY300DVMCsbwG7H6NmqCxgafkg0"
            + "poF+9F629LL4RDLB4iVP4vV6084+zRwvKi4uZsigISQSGRP11j+8bgPeAzLqASFg2/YqdC27lxmNRuncqTPTp05DSAU1pbf6KRTpgCUSOvG4Xg+EOiGb1DMQacR0GhvITC+L11SVZ154"
            + "Gq/Hm7EKzjLBTxo7js6d8wmHM+IhTMzfk8AG4N/Zzj93OBwZu1EURSEWi5Hnz2PerLl07JDXZCckl92Y6a/0iVyZ/q85IeT0svhLLjR6E47cOTbFRjQapaiomAvPOc8s0sp4kp4wMd9g"
            + "HeB8S+YhFDBsyHCcTifJVBJFUep6sELhEPn5Bfxq/o307tm9WT3BtNOy+EsvPocLzr2QYDCAlEpdI3ogGMDn9TFz+kxKOnXIJn6s6xZAUyZNXqAAVcB4oKd1erY10rdTcT4Ou4vVa1cT"
            + "jUZJJhPE4wnKe5czd8YsevcqJRRu23NXvukrmdQZOXwQtYEIa9atRlVV7HY7Y0aNYca0GfTpVUo0mlEaWOdILsM40FMRSyv19ONs3zF3hJKusB1OwebN21j18UfE4jF6lvXi+NFjcLkU"
            + "YjHtWDyxlLY4ydWmCJ56dgkul4vjR42mrLQbmgbxeFZMrKPhx5skKNZpqukHOv/2yAOdjSphgd1m6n0dorHWG6jdPkjAjI0ZefBUijpjIIvYsTC9ycRZAVSLgHQS3iDDqdqarh1mdX3b"
            + "Vn1D3nojwuIWlm8CE9OwPszz1UztfAmwMu0Y7rpUXLo18d319UI80oHLAv5KE1thYl2vKsI6TXU/cIbpoNnNH1a/g5rmHNysmRi+bmK6/0gPTmY55fOA+cBNaefOW0To32HbYFO9mmbI"
            + "SBPDM0xMZfrqz1YXZIkiaSqLiabskmmHfmppr2+9Gkh7iTTgLXm/wLwXmfCSDTBpsWi90UTgNSBmPif/W1qccjDuwXrFTIwmpi1cS3rozakLshwH3XyzN83I6VjgNKCPeW//loKfBNYC"
            + "m4G3gUrznrRV36D+/P9g4UC+/my+gAAAAABJRU5ErkJggg==";
}
