package app.morphe.extension.chmate;

import java.io.IOException;
import java.util.*;
import java.util.regex.*;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/** Read additional list pages without following links outside the selected board. */
final class BakusaiCatalogue {
    private static final Pattern PAGE=Pattern.compile("/thr_tl/(acode=[0-9]{1,3}/ctgid=[0-9]{1,6}/bid=[0-9]{1,8}/)p=([1-9][0-9]{0,2})/(?:tp=[0-9]{1,3}/)?");
    static final class Page {
        final List<SiteBoardProtocol.Topic> topics;
        final String next;
        final int number;

        Page(List<SiteBoardProtocol.Topic> topics, String next, int number) {
            this.topics = topics;
            this.next = next;
            this.number = number;
        }
    }

    static Page read(SiteBoardProtocol.Board board, Document document, Page previous, int limit)
            throws IOException {
        int number = previous == null ? 1 : previous.number + 1;
        limit = Math.max(1, Math.min(500, limit));
        LinkedHashMap<String, SiteBoardProtocol.Topic> topics = new LinkedHashMap<>();
        if (previous != null) for (SiteBoardProtocol.Topic topic : previous.topics)
            topics.put(topic.id, topic);
        int before = topics.size();
        for (SiteBoardProtocol.Topic topic : SiteBoardProtocol.topics(board, document)) {
            if (topics.size() >= limit) break;
            topics.putIfAbsent(topic.id, topic);
        }
        String next = null;
        if (number < 100 && topics.size() < limit && topics.size() > before) {
            for (Element anchor : document.select("a[href*=/thr_tl/][href*=p=]")) {
                String url = anchor.absUrl("href");
                try {
                    Matcher match = PAGE.matcher(java.net.URI.create(url).getPath());
                    if (match.matches() && Integer.parseInt(match.group(2)) == number + 1
                            && SiteBoardProtocol.sameBoard(board, SiteBoardProtocol.address(url))) {
                        next = url;
                        break;
                    }
                } catch (IOException | IllegalArgumentException invalid) {
                    // Ignore unrelated and malformed pagination links.
                }
            }
        }
        return new Page(new ArrayList<>(topics.values()), next, number);
    }

    private BakusaiCatalogue(){}
}
