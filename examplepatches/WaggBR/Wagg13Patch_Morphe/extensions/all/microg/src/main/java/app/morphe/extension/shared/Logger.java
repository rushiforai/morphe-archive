package app.morphe.extension.shared;

import java.util.function.Supplier;

/**
 * Stub mínimo da classe Logger para permitir compilação do módulo microg.
 * Implementações reais devem ser providas pelo módulo extensions/openprime/shared.
 */
public final class Logger {
    private Logger() {
    }

    public static void printInfo(Supplier<String> message) {
        // no-op stub
    }

    public static void printInfo(Supplier<String> message, Throwable throwable) {
        // no-op stub
    }

    public static void printDebug(Supplier<String> message) {
        // no-op stub
    }

    public static void printException(Supplier<String> message, Throwable throwable) {
        // no-op stub
    }
}
