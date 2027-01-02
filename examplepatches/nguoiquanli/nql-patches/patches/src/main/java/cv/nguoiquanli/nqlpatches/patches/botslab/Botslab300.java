// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab;

import java.io.*;
import java.security.*;
import java.util.Map;

/** Verified ARM64 snapshot only. Data references require the original Dart object numbering. */
public final class Botslab300 {
    private Botslab300() {}
    private static final String SHA256 = "c6a8585581bca3748348654a24eafa230df0188695ad5078792ee2cc5fbd2524";

    public static boolean matches(File file) throws IOException {
        if (file.length()!=82052000L) return false;
        try (InputStream in=new FileInputStream(file)) {
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            byte[] block=new byte[131072];
            for (int n;(n=in.read(block))!=-1;) digest.update(block,0,n);
            StringBuilder hex=new StringBuilder();
            for (byte value:digest.digest()) hex.append(Integer.toHexString(256+(value&255)).substring(1));
            return SHA256.contentEquals(hex);
        } catch (NoSuchAlgorithmException unavailable) { throw new IOException(unavailable); }
    }

    public static void extend(Map<String,String> plan) {

        // CameraControllerTabBarExtraWidget getters and the positioned live ad.
        // Use the existing empty SizedBox and keep both recording controls.
        plan.put("LIVE_OFFER",
                "425dd10 a9bf79fd f9633760\n" +
                "425dd14 aa0f03fd d65f03c0\n" +
                "446cce4 91420f60 f9633760\n" +
                "446cce8 f9476400 d503201f\n" +
                "4c00670 9142d360 f9633760\n" +
                "4c00674 f940e400 d503201f\n");

        // Take the existing no-strip branches before constructing the fixed-height
        // wrapper for portrait, secondary, ecology and AI camera layouts. Do not
        // remove any pages or change the controller index.
        plan.put("TABS_7",
                "42b7824 37200140 1400000a\n" +
                "44d5140 37200160 1400000b\n" +
                "44d6114 37200300 14000018\n" +
                "44d72c0 37200160 1400000b\n" +
                "44d363c a9bf79fd f9633760\n" +
                "44d3640 aa0f03fd d65f03c0\n" +
                "44d5188 a9bf79fd f9633760\n" +
                "44d518c aa0f03fd d65f03c0\n" +
                "44d6190 a9bf79fd f9633760\n" +
                "44d6194 aa0f03fd d65f03c0\n");
        for (int mask=1;mask<7;mask++) plan.put("TABS_"+mask, cameraTabs(mask));

        // Remove the divided camera and doorbell subscription rows, dedicated
        // service headings, activation rows and revamp header chips. Skip the inline
        // deviceCloudRecord builder without disabling playback or its settings.
        plan.put("DEVICE_OFFERS",
                "4413a2c a9bf79fd f9633760\n" +
                "4413a30 aa0f03fd d65f03c0\n" +
                "4413c4c a9bf79fd f9633760\n" +
                "4413c50 aa0f03fd d65f03c0\n" +
                "4420a4c 37200dc0 1400006e\n" +
                "4423684 a9bf79fd f9633760\n" +
                "4423688 aa0f03fd d65f03c0\n" +
                "44236e4 a9bf79fd f9633760\n" +
                "44236e8 aa0f03fd d65f03c0\n" +
                "442c540 372001e2 1400000f\n" +
                "4436574 37200401 14000020\n" +
                "44877a0 a9bf79fd f9633760\n" +
                "44877a4 aa0f03fd d65f03c0\n" +
                "4491100 a9bf79fd f9633760\n" +
                "4491104 aa0f03fd d65f03c0\n" +
                "457ab58 a9bf79fd f9633760\n" +
                "457ab5c aa0f03fd d65f03c0\n" +
                "457e9c4 a9bf79fd f9633760\n" +
                "457e9c8 aa0f03fd d65f03c0\n" +
                "4580f0c a9bf79fd f9633760\n" +
                "4580f10 aa0f03fd d65f03c0\n" +
                "4580f64 a9bf79fd f9633760\n" +
                "4580f68 aa0f03fd d65f03c0\n" +
                "46a3ec4 a9bf79fd f9633760\n" +
                "46a3ec8 aa0f03fd d65f03c0\n" +
                "46a3f28 a9bf79fd f9633760\n" +
                "46a3f2c aa0f03fd d65f03c0\n" +
                "4b6e5d0 a9bf79fd f9633760\n" +
                "4b6e5d4 aa0f03fd d65f03c0\n");

        // Skip operation and ad settings in both lists. Use a null default marker
        // only for ops.promotion and ops.recommend_ad. The two leaf paths in the
        // omitted operations row force the cached callback off and select false
        // after sync. Already opted-out users skip the setter. All other callers
        // of the shared preference helper retain the original read and write paths.
        // Also disable the local businessAdPromotion flag.
        plan.put("MARKETING",
                "22babc0 a9bf79fd 9100c2c0\n" +
                "22babc4 aa0f03fd d65f03c0\n" +
                "36e67ac 910082c1 aa1603e1\n" +
                "36e6974 6b16005f 14141ac4\n" +
                "36e69b8 f81d03a0 14141aa9\n" +
                "3bbbbd0 372007c1 1400003e\n" +
                "3bc7adc 37200904 14000048\n" +
                "3bc7f8c 37200904 14000048\n" +
                "3bed458 372008e1 14000047\n" +
                "3bed45c f85e83a2 f81d03a0\n" +
                "3bed460 f85c83a0 f85f03a5\n" +
                "3bed464 b8413041 6b1600bf\n" +
                "3bed468 8b1c8021 54000040\n" +
                "3bed46c 979bc64c 17ebe554\n" +
                "3bed470 b840b002 9100c2c5\n" +
                "3bed474 8b1c8042 6b05001f\n" +
                "3bed478 91437f61 54000040\n" +
                "3bed47c f9470021 f81d03b6\n" +
                "3bed480 91437f63 17ebe554\n" +
                "3bed484 f9470463 f85f03a5\n" +
                "3bed488 aa1603e5 6b1600bf\n" +
                "3bed48c 978cc544 54000041\n" +
                "3bed490 f81c03a0 9100c2c2\n" +
                "3bed494 978b550e 6b16005f\n" +
                "3bed498 aa0003e1 17ebe538\n" +
                "3f5fa18 910082c1 aa1603e1\n");

        // Reuse the two debug callbacks as platform messages. Their skipped prefixes
        // share a leaf loop for the classic and current list. Shift compressed references
        // backwards inside the same array with no allocation, then use the original
        // store and write barrier for the new first item before the General group.
        // Two debug-only Text records share the same 38 bytes after adding an inherited
        // bold TextStyle. Both localized titles use fixed-width UTF-16 debug captions.
        plan.put("SETTINGS",
                "17e664 0044005b 00f90054\n" +
                "17e668 00620065 00200079\n" +
                "17e66c 00670075 00680063\n" +
                "17e670 0020005d 006e1ec9\n" +
                "17e674 5f624eba 00200068\n" +
                "17e678 8e2a8ddf 1ea30062\n" +
                "17e67c 6846753b 0020006e\n" +
                "17e680 517376f8 00e10076\n" +
                "1a7eac 005b9d65 00509d65\n" +
                "1a7eb0 00650044 00740061\n" +
                "1a7eb4 00750062 00680063\n" +
                "1a7eb8 005d0067 00730020\n" +
                "1a7ebc 6d4b0020 00740065\n" +
                "1a7ec0 6a218bd5 00690074\n" +
                "1a7ec4 5f005f0f 0067006e\n" +
                "1a7ec8 41ac5173 41ac0073\n" +
                "12e153c 34128181 af5f8181\n" +
                "12e1540 818181e6 b90d2b81\n" +
                "12e1550 ea2a0181 cf618181\n" +
                "3bc84e0 37200700 d503201f\n" +
                "3bc8598 8b020839 94000765\n" +
                "3bc859c 91003f39 d503201f\n" +
                "3bca328 f85f03a0 14000017\n" +
                "3bca32c b840f003 8b020839\n" +
                "3bca330 8b1c8063 91003f39\n" +
                "3bca334 f81e83a3 91003c30\n" +
                "3bca338 91487b61 eb10033f\n" +
                "3bca33c f9443821 540000a0\n" +
                "3bca340 aa1603e2 b85fc331\n" +
                "3bca344 94498654 b9000331\n" +
                "3bca348 f9405f61 d1001339\n" +
                "3bca34c f81f03a0 17fffffb\n" +
                "3bca350 978f5a68 d65f03c0\n" +
                "3bca354 aa0003e3 d503201f\n" +
                "3bca358 f85f03a0 d503201f\n" +
                "3bca35c f81e03a3 d503201f\n" +
                "3bca360 b809f060 d503201f\n" +
                "3bca364 910082c0 d503201f\n" +
                "3bca368 b80a7060 d503201f\n" +
                "3bca36c 9100c2c1 d503201f\n" +
                "3bca370 b808f061 d503201f\n" +
                "3bca374 b8093060 d503201f\n" +
                "3bca378 b8097061 d503201f\n" +
                "3bca37c aa0303e1 d503201f\n" +
                "3bca380 aa1603e2 d503201f\n" +
                "3bca384 f945e764 f81e83b6\n" +
                "3bca388 978b9ed6 f9405f70\n" +
                "3bca38c f9405f70 f9428b7e\n" +
                "3bca390 f85e83be a90141fe\n" +
                "3bca394 a900c1fe 91437f70\n" +
                "3bca398 f85e03b0 f9475e10\n" +
                "3bca39c f90001f0 a90041f6\n" +
                "3bca3a0 f9402f64 f9429364\n" +
                "3bca3a4 9798fc6a 944677d6\n" +
                "3bca40c f85f03a0 14000017\n" +
                "3bca410 b8413003 d503201f\n" +
                "3bca414 8b1c8063 d503201f\n" +
                "3bca418 f81e83a3 d503201f\n" +
                "3bca41c 91437f61 d503201f\n" +
                "3bca420 f9476021 d503201f\n" +
                "3bca424 aa1603e2 d503201f\n" +
                "3bca428 9449861b d503201f\n" +
                "3bca42c f9405f61 d503201f\n" +
                "3bca430 f81f03a0 d503201f\n" +
                "3bca434 978f5a2f d503201f\n" +
                "3bca438 aa0003e3 d503201f\n" +
                "3bca43c f85f03a0 d503201f\n" +
                "3bca440 f81e03a3 d503201f\n" +
                "3bca444 b809f060 d503201f\n" +
                "3bca448 910082c0 d503201f\n" +
                "3bca44c b80a7060 d503201f\n" +
                "3bca450 9100c2c1 d503201f\n" +
                "3bca454 b808f061 d503201f\n" +
                "3bca458 b8093060 d503201f\n" +
                "3bca45c b8097061 d503201f\n" +
                "3bca460 aa0303e1 d503201f\n" +
                "3bca464 aa1603e2 d503201f\n" +
                "3bca468 f945e764 f81e83b6\n" +
                "3bca46c 978b9e9d f9405f70\n" +
                "3bca470 f9405f70 f9428b7e\n" +
                "3bca474 f85e83be a90141fe\n" +
                "3bca478 a900c1fe 91437f70\n" +
                "3bca47c f85e03b0 f9475e10\n" +
                "3bca480 f90001f0 a90041f6\n" +
                "3bca484 f9402f64 f9429364\n" +
                "3bca488 9798fc31 9446779d\n" +
                "3bee584 54000621 d503201f\n" +
                "3bee61c 8b020839 97ff6f44\n" +
                "3bee620 91003f39 d503201f\n");

        // Switch only the Text data reference, after applying SETTINGS.
        plan.put("VI",
                "12e153c af5f8181 d03e8181\n");

        // Three IotThemeOptions2 palettes and six CameraTheme palettes. Redirect
        // semantic color references and the foreground of their shared TextStyles,
        // then select dark Material brightness, theme provider and launch surface.
        // The two themes are alternatives applied to a private copy at startup.
        plan.put("BLACK",
                "12ccc94 442b9b45 432b9b45\n" +
                "12ccc98 ef432b8e c6442b95\n" +
                "12ccc9c 2bee452b 2ba4442b\n" +
                "12ccca0 452b9b45 432b9b45\n" +
                "12ccca4 fc432bed ef432bc2\n" +
                "12ccca8 2bf5432b 2bbf432b\n" +
                "12cccac 442bfb43 432b8d44\n" +
                "12cccb0 bf482b8d c6442bfb\n" +
                "12ccce8 432b8e44 442b9543\n" +
                "12cccec ee452bef a4442bc6\n" +
                "12cccf4 432bed45 432bc243\n" +
                "12cccf8 f5432bfc bf432bef\n" +
                "12cccfc 2bfb432b 2b8d442b\n" +
                "12ccd00 442b8d44 442bfb43\n" +
                "12ccd04 ef432b8e ef432bc6\n" +
                "12ccd38 2b8e442b 2b95432b\n" +
                "12ccd3c 452bef43 442bc644\n" +
                "12ccd40 9b452bee 9b452ba4\n" +
                "12ccd44 2bed452b 2bc2432b\n" +
                "12ccd48 432bfc43 432bef43\n" +
                "12ccd4c fb432bf5 8d442bbf\n" +
                "12ccd50 2b8d442b 2bfb432b\n" +
                "12ccd54 432b8e44 432bc644\n" +
                "12ccd8c eb452b95 c6442b95\n" +
                "12ccd90 2bea452b 2ba4442b\n" +
                "12ccd9c 2bf5432b 2bbf432b\n" +
                "12ccda0 442bea45 432b8d44\n" +
                "12ccda4 b8432b8d c6442bfb\n" +
                "12ccdd4 8e442b9b 95432b9b\n" +
                "12ccdd8 2bef432b 2bc6442b\n" +
                "12ccddc 452bee45 452ba444\n" +
                "12ccde0 ed452b9b c2432b9b\n" +
                "12ccde4 2bfc432b 2bef432b\n" +
                "12ccde8 432bf543 442bbf43\n" +
                "12ccdec 8d442bfb fb432b8d\n" +
                "12ccdf0 2b8e442b 2bc6442b\n" +
                "12cce20 2beb452b 2b95432b\n" +
                "12cce24 452b9543 442bc644\n" +
                "12cce28 e9452bea e9452ba4\n" +
                "12cce30 452bef43 432bef43\n" +
                "12cce34 ea452bf0 8d442bbf\n" +
                "12cce38 2b8d442b 2bfb432b\n" +
                "12cce3c 432bb843 432bc644\n" +
                "12cce6c 432b8e44 442b9543\n" +
                "12cce70 ee452bef a4442bc6\n" +
                "12cce7c f5432bfc bf432bef\n" +
                "12cce80 2bfb432b 2b8d442b\n" +
                "12cce84 432b8d44 442bfb43\n" +
                "12cce88 95432bef 95432bc6\n" +
                "12cceb4 492b9b45 432b9b45\n" +
                "12cceb8 9d492b9d c6442b95\n" +
                "12ccebc 2bea452b 2ba4442b\n" +
                "12ccec8 2bf5432b 2bbf432b\n" +
                "12ccecc 442bea45 432b8d44\n" +
                "12cced0 b8432b8d c6442bfb\n" +
                "12ccf00 9d492b9b 95432b9b\n" +
                "12ccf04 2b9d492b 2bc6442b\n" +
                "12ccf08 452bea45 452ba444\n" +
                "12ccf14 452bfb43 442bbf43\n" +
                "12ccf18 8d442bea fb432b8d\n" +
                "12ccf1c 2bb8432b 2bc6442b\n" +
                "12da9a8 818181f5 818181bf\n" +
                "12daa00 432b8a81 442b8a81\n" +
                "12daa04 818181fb 8181818d\n" +
                "12daa40 81fc432b 81c2432b\n" +
                "12dac50 818181fc 818181c2\n" +
                "12dadd8 81fb432b 818d442b\n" +
                "12dae38 818181fc 818181c2\n" +
                "12dafec 81fb432b 818d442b\n" +
                "12db02c 81fc432b 81c2432b\n" +
                "3d65968 f9418210 f9429e10\n" +
                "495cb9c f9415021 f9414c21\n" +
                "495e5e4 91415b60 91406360\n" +
                "495e5e8 f943f000 f9412800\n");

        // Same semantic slots as BLACK, with distinct charcoal background and cards.
        plan.put("GRAY",
                "12ccc98 ef432b8e b8432bc6\n" +
                "12ccc9c 2bee452b 2bd9442b\n" +
                "12ccca0 452b9b45 432b9b45\n" +
                "12ccca4 fc432bed ef432bc2\n" +
                "12ccca8 2bf5432b 2bbf432b\n" +
                "12cccac 442bfb43 432b8d44\n" +
                "12cccb0 bf482b8d b8432bfb\n" +
                "12ccce8 432b8e44 432bc644\n" +
                "12cccec ee452bef d9442bb8\n" +
                "12cccf4 432bed45 432bc243\n" +
                "12cccf8 f5432bfc bf432bef\n" +
                "12cccfc 2bfb432b 2b8d442b\n" +
                "12ccd00 442b8d44 432bfb43\n" +
                "12ccd04 ef432b8e ef432bb8\n" +
                "12ccd38 2b8e442b 2bc6442b\n" +
                "12ccd3c 452bef43 442bb843\n" +
                "12ccd40 9b452bee 9b452bd9\n" +
                "12ccd44 2bed452b 2bc2432b\n" +
                "12ccd48 432bfc43 432bef43\n" +
                "12ccd4c fb432bf5 8d442bbf\n" +
                "12ccd50 2b8d442b 2bfb432b\n" +
                "12ccd54 432b8e44 432bb843\n" +
                "12ccd88 432b9b45 442b9b45\n" +
                "12ccd8c eb452b95 b8432bc6\n" +
                "12ccd90 2bea452b 2bd9442b\n" +
                "12ccd9c 2bf5432b 2bbf432b\n" +
                "12ccda0 442bea45 432b8d44\n" +
                "12ccda4 b8432b8d b8432bfb\n" +
                "12ccdd4 8e442b9b c6442b9b\n" +
                "12ccdd8 2bef432b 2bb8432b\n" +
                "12ccddc 452bee45 452bd944\n" +
                "12ccde0 ed452b9b c2432b9b\n" +
                "12ccde4 2bfc432b 2bef432b\n" +
                "12ccde8 432bf543 442bbf43\n" +
                "12ccdec 8d442bfb fb432b8d\n" +
                "12ccdf0 2b8e442b 2bb8432b\n" +
                "12cce20 2beb452b 2bc6442b\n" +
                "12cce24 452b9543 442bb843\n" +
                "12cce28 e9452bea e9452bd9\n" +
                "12cce30 452bef43 432bef43\n" +
                "12cce34 ea452bf0 8d442bbf\n" +
                "12cce38 2b8d442b 2bfb432b\n" +
                "12cce6c 432b8e44 432bc644\n" +
                "12cce70 ee452bef d9442bb8\n" +
                "12cce7c f5432bfc bf432bef\n" +
                "12cce80 2bfb432b 2b8d442b\n" +
                "12cce84 432b8d44 432bfb43\n" +
                "12cce88 95432bef 95432bb8\n" +
                "12cceb4 492b9b45 442b9b45\n" +
                "12cceb8 9d492b9d b8432bc6\n" +
                "12ccebc 2bea452b 2bd9442b\n" +
                "12ccec8 2bf5432b 2bbf432b\n" +
                "12ccecc 442bea45 432b8d44\n" +
                "12cced0 b8432b8d b8432bfb\n" +
                "12ccf00 9d492b9b c6442b9b\n" +
                "12ccf04 2b9d492b 2bb8432b\n" +
                "12ccf08 452bea45 452bd944\n" +
                "12ccf14 452bfb43 442bbf43\n" +
                "12ccf18 8d442bea fb432b8d\n" +
                "12da9a8 818181f5 818181bf\n" +
                "12daa00 432b8a81 442b8a81\n" +
                "12daa04 818181fb 8181818d\n" +
                "12daa40 81fc432b 81c2432b\n" +
                "12dac50 818181fc 818181c2\n" +
                "12dadd8 81fb432b 818d442b\n" +
                "12dae38 818181fc 818181c2\n" +
                "12dafec 81fb432b 818d442b\n" +
                "12db02c 81fc432b 81c2432b\n" +
                "3d65968 f9418210 f9429e10\n" +
                "495cb9c f9415021 f9414c21\n" +
                "495e5e4 91415b60 91483760\n" +
                "495e5e8 f943f000 f945e400\n");
        plan.put("BLACK",plan.get("BLACK")+surfaces(0x18250,0x20dbc8));
        plan.put("GRAY",plan.get("GRAY")+surfaces(0x20dbc8,0x1f1280));
    }

    private static final int NOP=0xd503201f;

    private static void edit(StringBuilder out,int pc,int oldWord,int newWord) {
        if (oldWord!=newWord) out.append(Integer.toHexString(pc)).append(' ')
                .append(Integer.toHexString(oldWord)).append(' ').append(Integer.toHexString(newWord)).append('\n');
    }

    // Flutter AOT object pool loads use PP (x27) and an aligned byte offset.
    private static int page(int reg,int offset) {
        return 0x91400360 | ((offset>>>12)<<10) | reg;
    }
    private static int load(int reg,int offset) {
        return 0xf9400000 | ((offset&4095)<<7) | reg<<5 | reg;
    }

    // Both controllers publish a fresh growable list AFTER device capability checks.
    // Compact that list before projecting tabs and pages. Keep x1 (model), x3 (list)
    // and x4 (named arguments) intact. No allocations or calls while moving compressed
    // references within the same backing array. The two regions are skipped by
    // SETTINGS callbacks even when no tab filter is installed.
    private static String cameraTabs(int mask) {
        boolean exclude=Integer.bitCount(mask)==1;
        int type=exclude?mask:7^mask;
        int player=type==1?0x23c70:type==2?0x17d40:0x137c8; // Live, cloud, card
        StringBuilder out=new StringBuilder();
        int entry=0x3bca354;
        for (int pc:new int[]{0x446c5ac,0x4be5348})
            edit(out,pc,0xaa0303e0,0x94000000|(((entry-pc)>>2)&0x3ffffff));
        int[] prefix={
            0xaa0303e0, 0xb840b065, 0x34000845, // original mov x0,x3; return on zero length
            0xb840f066, 0x8b1c80c6,             // x6 = decompressed backing array
            0xd2800007, 0xd2800008, 0xd280000d, // kept, scanned (tagged), selected
            page(12,player), load(12,player),
            0x8b0804c9, 0x14000024              // x9 = data + scanned*2; continue in second region
        };
        int[] filter={
            0xb840f12a, 0x8b1c814b, 0xb840716b, // config, config.playerType
            0x6b0c017f, exclude?0x540000c0:0x540000c1,
            0x8b0704c9, 0xb800f12a, 0x910008e7, // copy retained reference, increment kept
            0x6b02017f, 0x9a8d004d,             // remember retained requested type
            0x91000908, 0x6b05011f, 0x54fff9eb, // advance, loop to 0x3bca37c
            0x35000047, 0xd2800047, 0xb800b067, // keep first if no requested page is supported
            0xb50000ad,                         // requested selection still available
            0xb840f0ca, 0x8b1c814a, 0xb8407142, 0x8b1c8042, // select first retained type
            0xd65f03c0
        };
        for (int i=0;i<prefix.length;i++) edit(out,entry+4*i,NOP,prefix[i]);
        for (int i=0;i<filter.length;i++) edit(out,0x3bca410+4*i,NOP,filter[i]);
        return out.toString();
    }

    private static void color(StringBuilder out,int pc,int reg,int oldOffset,int offset) {
        replaceLoad(out,pc,reg,page(reg,oldOffset),load(reg,oldOffset),offset);
    }

    private static void replaceLoad(StringBuilder out,int pc,int reg,int first,int second,int offset) {
        edit(out,pc,first,page(reg,offset));
        edit(out,pc+4,second,load(reg,offset));
    }

    // The palette records alone do not reach per-widget colors. Target the individual
    // consumers, never the shared Color constants used by imagery, switches or alerts.
    private static String surfaces(int background,int card) {
        StringBuilder out=new StringBuilder();
        final int white=0x18308, secondary=0x879b8, darkInk=0x55100, muted=0x55d58;
        final int divider=background==0x18250?0x20e0c0:0x2099a8;
        final int knob=background==0x18250?0x106b58:0x26fd40;
        // Home also paints two WebPs over its gradient. Omit just the decorative
        // top layer and use the space to tint the opaque lower Image.color (field
        // 35) before returning. Keep its size, fit and the shortcut stack intact.
        edit(out,0x3b41fbc,0xfc5b03a0,0x14000036);
        edit(out,0x4798df0,0xaa1d03ef,0x17cea474);
        replaceLoad(out,0x3b41fc0,1,0xd2800042,0xa9450740,background);
        edit(out,0x3b41fc8,0x91004000,0xb8023001);
        edit(out,0x3b41fcc,0xeb00003f,0xaa1d03ef);
        edit(out,0x3b41fd0,0x540021c9,0x14315b89);

        // Home gradient stops, drawer backdrop, label and its dedicated chevron.
        color(out,0x49fb21c,1,0x253ca0,background==0x18250?background:card);
        color(out,0x49fb224,2,0x6da80,background);
        color(out,0x47de97c,16,0x6da80,background);
        color(out,0x47dd424,30,0x567e0,card);
        color(out,0x47dfbe8,30,darkInk,white);
        edit(out,0x12e2f5c,0x8181a047,0x8181bf43); // Icon 707889: 30% black -> light gray

        // Drop the light-only foreground border, keeping the rounded drawer card.
        edit(out,0x47e0c18,0xb8013001,0xb8013016);

        // Power shortcuts use a white gradient and white border. Keep the radius,
        // stack spill, glyphs and handlers. Fill BoxDecoration.color instead.
        for (int pc:new int[]{0x3c435b0,0x3c44300}) {
            edit(out,pc,0xf85f03a0,page(16,card));
            edit(out,pc+8,0xb800f020,load(16,card));
            edit(out,pc+24,0xf85e03a0,0xb8007030);
            edit(out,pc+28,0xb801b020,NOP);
        }
        // Preserve active Do Not Disturb accent and only replace its inactive fill.
        edit(out,0x3c44f40,0x37200060,0x37200040);
        edit(out,0x3c44f44,0xaa0103e2,0x14000003);
        replaceLoad(out,0x3c44f48,1,0x14000002,0xaa1603e2,card);
        edit(out,0x3c44f50,0xf81f03a2,0xf81f03a1);
        edit(out,0x3c450bc,0xf85d03a0,NOP);
        edit(out,0x3c450c0,0xb800f020,NOP);
        edit(out,0x3c450d0,0xf85c83a0,NOP);
        edit(out,0x3c450d4,0xb801b020,NOP);
        color(out,0x3c4368c,2,muted,white);
        color(out,0x3c443dc,2,muted,white);
        color(out,0x3c451a0,4,muted,white);

        for (int pc:new int[]{0x3bc85fc,0x42ca064}) {
            // Settings and multi-preview have identical Scaffold tails. Populate
            // backgroundColor, then rejoin the common flag stores and return.
            replaceLoad(out,pc,1,0x910082c1,0xb8053001,background);
            edit(out,pc+8,0xf9657f62,0xb8043001);
            edit(out,pc+12,0xb8057002,0x910082c1);
            edit(out,pc+16,0x9100c2c2,0x14000000|(((0x3bee6a4-pc-16)>>2)&0x3ffffff));
        }
        replaceLoad(out,0x3bed130,2,0xb8413002,0x8b1c8042,background);
        color(out,0x3402dfc,1,0xb92a8,background);
        color(out,0x44e8270,0,0x567e0,card);
        color(out,0x44e8808,16,white,card);
        color(out,0x44f2080,1,0x567e0,background);
        color(out,0x44f1960,0,0x567e0,background);

        // Online and previous devices, language picker rows and account details
        // have dedicated surfaces outside the app's general settings palette.
        color(out,0x3bc617c,2,darkInk,white);
        color(out,0x3bc619c,2,muted,secondary);
        color(out,0x3bc61c4,16,white,card);
        color(out,0x3bd23b8,3,0x1f3ec8,background);
        color(out,0x3bd2800,0,0x1f3ec8,background);
        color(out,0x3bd2618,0,white,card);
        edit(out,0x12dc3cc,0x8181482b,0x81ef432b); // language name, TextStyle 706190
        edit(out,0x12dc3ac,0x8180482b,0x81bf432b); // local name, TextStyle 706189
        color(out,0x47e58bc,16,darkInk,white);
        color(out,0x47e5934,3,0x567e0,background);
        color(out,0x47e5a58,16,0x317d8,secondary);
        color(out,0x47e5cfc,1,0x567e0,background);

        // Device name input, rounded device cards and their secondary labels.
        color(out,0x44e9e60,1,white,card);
        color(out,0x44ef8d8,0,white,card);
        color(out,0x44f23c0,0,white,card);
        color(out,0x44ed1ac,16,darkInk,secondary);

        // Flutter also wraps the help document in a white title bar and body.
        color(out,0x38c110c,3,white,card);
        color(out,0x38c1788,0,white,background);
        color(out,0x4403b88,16,white,background);
        // Remove-device footers keep their original red foreground.
        for (int pc:new int[]{0x437dfc8,0x4513304,0x4514574,0x4575fdc,0x4972ad0}) color(out,pc,30,white,card);
        color(out,0x44147bc,1,0x567e0,background);
        color(out,0x44147f8,0,0x567e0,background);

        // Multi-camera toolbar, grid, device selection and landscape gutters.
        color(out,0x49f961c,30,white,card);
        color(out,0x49f9748,16,white,card);
        color(out,0x49fa304,16,white,background);
        color(out,0x3719c48,16,white,background);
        color(out,0x42c9b30,16,0x567e0,background);
        color(out,0x42c35f0,1,0x9ec20,divider);
        color(out,0x42c3840,16,white,card);
        // Two const Icon.color references, including one spanning two words.
        edit(out,0x12e3048,0x462b8181,0x432b8181);
        edit(out,0x12e304c,0x81818186,0x818181bf);
        edit(out,0x12e305c,0x86462b81,0xbf432b81);

        // All three tab builders take Container.color from widget field 27.
        // Match their SafeArea and Scaffold, leaving the player texture alone.
        replaceLoad(out,0x44d3710,3,0xb841b043,0x8b1c8063,card);
        for (int pc:new int[]{0x44d5260,0x44d6268})
            replaceLoad(out,pc,4,0xb841b064,0x8b1c8084,card);
        edit(out,0x44d4018,0x54000281,0x14000014);
        color(out,0x44d4068,0,white,background);
        color(out,0x44d6a14,16,white,background);
        color(out,0x44d4300,0,0x18250,background);
        color(out,0x44d6b80,0,0x18250,background);
        // Mute, idle recording and screenshot. The recording state stays red.
        for (int pc:new int[]{0x445bbfc,0x445e178,0x4461c24})
            replaceLoad(out,pc,1,0xb843b001,0x8b1c8021,white);
        // The collapsible and secondary bars pass their own dark icon override.
        // Take the existing white fallback only on the idle paths.
        edit(out,0x4263524,0x54000061,NOP);
        edit(out,0x426b21c,0x54000061,NOP);
        edit(out,0x426d500,0x54000081,NOP);
        replaceLoad(out,0x45ce9e8,3,0xb842b003,0x8b1c8063,white);
        for (int pc:new int[]{0x45d02a4,0x45d0df8})
            replaceLoad(out,pc,1,0xb842b001,0x8b1c8021,white);
        color(out,0x462dd64,1,darkInk,white);
        // PTZ center, directional pad and playback speed selector.
        for (int pc:new int[]{0x4268e98,0x426904c}) {
            edit(out,pc-4,0x54000081,NOP);
            color(out,pc,7,white,knob);
        }
        color(out,0x4268e60,4,0x317d8,secondary);
        color(out,0x445db64,4,white,card);
        color(out,0x445db4c,1,0x317d8,secondary);
        edit(out,0x445dc58,0xb8023001,0xb8023002); // center uses pad fill, arrows stay white
        color(out,0x445dc4c,2,0x113fc8,card);
        color(out,0x44590b4,16,0x567e0,background);
        color(out,0x445949c,3,white,card);
        color(out,0x44595e4,3,darkInk,white);
        color(out,0x44595f0,3,0x317d8,secondary);
        return out.toString();
    }
}
