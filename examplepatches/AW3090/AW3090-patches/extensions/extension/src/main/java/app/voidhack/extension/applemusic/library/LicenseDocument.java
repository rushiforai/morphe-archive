package app.voidhack.extension.applemusic.library;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

final class LicenseDocument {
    final String component;
    final String titleKey;
    final String asset;

    private LicenseDocument(String component, String titleKey, String path) {
        this.component = component;
        this.titleKey = titleKey;
        this.asset = "voidhack/" + path;
    }

    /** Spotify Canvas bundles no third-party code, only a notice about where its data comes from. */
    static LicenseDocument spotifyCanvas() {
        return new LicenseDocument("Spotify Canvas", "license_notice", "canvas/NOTICE-SpotifyCanvas.txt");
    }

    /** The reverb is ported from apple-music-rust; speed control is this project's own code. */
    static LicenseDocument musicEffect() {
        return new LicenseDocument("apple-music-rust (Reverb)", "license_mit",
                "effects/LICENSE-apple-music-rust.txt");
    }

    static List<LicenseDocument> forPatches(boolean pronunciation, boolean usbDac, boolean sing) {
        List<LicenseDocument> documents = new ArrayList<>();
        if (pronunciation) {
            String name = "Kuromoji / IPADIC";
            documents.add(new LicenseDocument(name, "license_apache", "lyrics/kuromoji/LICENSE.md"));
            documents.add(new LicenseDocument(name, "license_notice", "lyrics/kuromoji/NOTICE.md"));
            documents.add(new LicenseDocument(name, "license_contributors", "lyrics/kuromoji/CONTRIBUTORS.md"));
        }
        if (usbDac) {
            documents.add(new LicenseDocument("Decent USB Audio", "license_mit", "quality/LICENSE-DecentUsbAudio.txt"));
        }
        if (sing) {
            documents.add(new LicenseDocument("ONNX Runtime", "license_mit", "sing/LICENSE-ONNXRuntime.txt"));
            documents.add(new LicenseDocument("ONNX Runtime", "license_third_party", "sing/ThirdPartyNotices-ONNXRuntime.txt"));
            documents.add(new LicenseDocument("UVR-MDX-NET 3", "license_model", "sing/NOTICE-UVR-MDX-NET.txt"));
        }
        return documents;
    }

    // ONNX Runtime's notices span thousands of lines. Lay out only the visible blocks.
    static List<String> readBlocks(InputStream input) throws IOException {
        List<String> blocks = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            StringBuilder block = new StringBuilder();
            int lines = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                if (lines > 0) block.append('\n');
                block.append(line);
                if (++lines >= 12 || block.length() >= 1000) {
                    blocks.add(block.toString());
                    block.setLength(0);
                    lines = 0;
                }
            }
            if (lines > 0) blocks.add(block.toString());
        }
        return blocks;
    }
}
