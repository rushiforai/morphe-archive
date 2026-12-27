package app.morphe.extension.chmate;

/** Protect a terminal URL from the 242 native DAT parser's trailing-s marker. */
public final class DatTerminalUrl {
    public static char[] protect(char[] line, int start, int end, int mode) {
        if (line == null || start < 0 || end > line.length || start >= end) return line;
        // Ordinary DAT: name, mail, date, body. Numbered DAT adds a leading number.
        int bodyColumn = mode == 0 ? 3 : 4;
        int bodyStart = start;
        int column = 0;
        for (int i = start; i + 1 < end; i++) {
            if (line[i] != '<' || line[i + 1] != '>') continue;
            if (column++ == bodyColumn) {
                if (i <= bodyStart || line[i - 1] != 's') return line;
                // Only touch a literal HTTP URL at the end of the raw body.
                int token = i - 1;
                while (token > bodyStart && !Character.isWhitespace(line[token - 1])
                        && line[token - 1] != '>' && line[token - 1] != '<') token--;
                String url = new String(line, token, i - token);
                if (!url.startsWith("https://") && !url.startsWith("http://")) return line;
                char[] padded = new char[end - start + 1];
                int prefix = i - start;
                System.arraycopy(line, start, padded, 0, prefix);
                padded[prefix] = ' ';
                System.arraycopy(line, i, padded, prefix + 1, end - i);
                return padded;
            }
            bodyStart = ++i + 1;
        }
        return line;
    }

    private DatTerminalUrl() {}
}
