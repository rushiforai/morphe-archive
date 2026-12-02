package arpit.morphe.patches.zombiesrun.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches the `LoadQueueableEpisodeEffect` coroutine — `Lu36;` in 12.5.4 (`classes.dex`),
 * the class that decides whether the upcoming run gets a pre-roll advert.
 *
 * The class name is obfuscated, so the class is located through its constructor, which
 * builds a coroutine scope from the constant log tag `"LoadQueueableEpisodeEffect"`
 * (`smali/classes/u36.smali:52`). That literal only occurs in this class across the whole
 * 12.5.4 smali tree, and `u36` has exactly one `<init>`, so the anchor is unambiguous.
 */
object LoadQueueableEpisodeEffectClassFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("LoadQueueableEpisodeEffect"),
)

/**
 * Matches `Lu36;->b(Lu36;Lbd7;Lrp3;Lwo6;Lxb2;)Ljava/lang/Object;` — the advert loader
 * (`smali/classes/u36.smali:149`).
 *
 * It is the single decision point for pre-roll adverts: the run-queue builder (`Ls36;`)
 * calls it once per queued episode and passes the result straight into
 * `Lwr8;` (`QueueableEpisode(… advert …)`), and `Ler3;` builds an `Advert` run block only
 * when that field is non-null. The method already returns `null` on every "no advert" guard
 * (a `Lzb2` start condition, a `Lxe7` state, `Lbd7;->C` = `dontPlayAds`, the `marvel` brand,
 * and an episode brand that matches none of the cached adverts), so a `null` result is a
 * fully supported state.
 *
 * Filters, verified against the smali body:
 * - class pinned by [LoadQueueableEpisodeEffectClassFingerprint];
 * - `public static final` + `Ljava/lang/Object;` + five object parameters: the class has
 *   no other `Ljava/lang/Object;` method (the other two are `a()Lf34;` and `k()Llq5;`);
 * - an ordered filter on the app literal `"Requested documents not of type: "` (the
 *   trailing space is part of the literal, see `smali/classes/u36.smali:458`), which is the
 *   final error branch of this method. The same sentence exists in other NCS document
 *   readers, so it is only meaningful *inside* the class anchor.
 */
object AdvertLoaderFingerprint : Fingerprint(
    classFingerprint = LoadQueueableEpisodeEffectClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L", "L", "L", "L", "L"),
    filters = listOf(
        string("Requested documents not of type: "),
    ),
)
