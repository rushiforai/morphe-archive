/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared;

import androidx.annotation.Nullable;

import app.hushgram.extension.shared.diagnostics.DiagnosticCategory;

/** Hands the ported features' log lines to Vetra's logger. */
public final class Logger {
    @FunctionalInterface
    public interface LogMessage {
        String buildMessageString();
    }

    private Logger() {
    }

    public static void printDebug(LogMessage message) {
        app.morphe.extension.shared.Logger.printDebug(message::buildMessageString);
    }

    public static void printInfo(LogMessage message) {
        app.morphe.extension.shared.Logger.printInfo(message::buildMessageString);
    }

    public static void printInfo(LogMessage message, @Nullable Exception failure) {
        app.morphe.extension.shared.Logger.printInfo(message::buildMessageString, failure);
    }

    public static void printException(LogMessage message) {
        printException(message, null);
    }

    public static void printException(LogMessage message, @Nullable Throwable failure) {
        app.morphe.extension.shared.Logger.printException(message::buildMessageString, failure);
    }

    public static void diagnosticDebug(DiagnosticCategory category, String source, LogMessage message) {
        printDebug(() -> source + ": " + message.buildMessageString());
    }
}
