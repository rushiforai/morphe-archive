package app.voidhack.extension.applemusic.sing;

import java.io.File;

final class SingModelFiles {
    static final String MODEL_NAME = "UVR_MDXNET_1_9703.onnx";
    static final long MODEL_BYTES = 29_704_436L;

    private SingModelFiles() {}

    static File directory(File base) {
        return base == null ? null : new File(base, "voidhack-sing");
    }

    static boolean hasInstalledModel(File base) {
        File directory = directory(base);
        return directory != null && hasExpectedSize(new File(directory, MODEL_NAME));
    }

    static boolean hasExpectedSize(File model) {
        return model.isFile() && model.length() == MODEL_BYTES;
    }
}
