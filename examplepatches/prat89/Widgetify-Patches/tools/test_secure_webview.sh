#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" $(find tools/secure_webview_test -name '*.java') extensions/secure-webview/src/main/java/widgetify/extension/SecureWebView.java
java -cp "$out" widgetify.extension.TestSecurity
rm "$out/widgetify/extension/Diagnostics.class"
cat > "$out/NoDiagnostics.java" <<'JAVA'
import widgetify.extension.SecureWebView; import android.webkit.*;
public class NoDiagnostics { public static void main(String[] args) { SslErrorHandler h=new SslErrorHandler();SecureWebView.rejectSsl(null,h,null);if(h.cancelled!=1||h.proceeded!=0)throw new AssertionError();System.out.println("PASS independent of diagnostics"); } }
JAVA
javac -cp "$out" -d "$out" "$out/NoDiagnostics.java"
java -cp "$out" NoDiagnostics
