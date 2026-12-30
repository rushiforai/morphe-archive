package app.template.extension.scores365;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * A live view of one of the app's id maps that leaves hidden entries out of everything that lists it
 * (iteration, {@code values}, {@code size}), while looking an id up, adding and removing go to the
 * app's own map. The app uses the same map both ways: a match page asks for its match by id, new
 * matches are added to it, and once a day every followed match whose id is not in it is unfollowed.
 * What the app copies out of the view (a merge of two responses, say) is without the hidden entries.
 */
final class Listing extends AbstractMap<Object, Object> {
    interface Hidden {
        boolean test(Object key, Object value);
    }

    private final Map<Object, Object> source;
    private final Hidden hidden;

    Listing(Map<Object, Object> source, Hidden hidden) {
        this.source = source;
        this.hidden = hidden;
    }

    @Override
    public Object get(Object key) {
        return source.get(key);
    }

    @Override
    public boolean containsKey(Object key) {
        return source.containsKey(key);
    }

    @Override
    public Object put(Object key, Object value) {
        return source.put(key, value);
    }

    @Override
    public Object remove(Object key) {
        return source.remove(key);
    }

    @Override
    public void clear() {
        source.clear();
    }

    @Override
    public Set<Entry<Object, Object>> entrySet() {
        return new AbstractSet<Entry<Object, Object>>() {
            @Override
            public Iterator<Entry<Object, Object>> iterator() {
                return new Shown();
            }

            @Override
            public int size() {
                try {
                    int count = 0;
                    for (Iterator<?> all = iterator(); all.hasNext(); all.next()) count++;
                    return count;
                } catch (ConcurrentModificationException changing) {
                    // The stock size() never throws while another thread adds a match.
                    return source.size();
                }
            }

            @Override
            public boolean isEmpty() {
                return size() == 0;
            }
        };
    }

    /**
     * Looks one entry ahead, but only when asked, so that {@code remove} still removes the last one given.
     * A caller that takes the first entry without asking {@code hasNext} knows there is one: the app does
     * so with the response for one match, and gets that match even when it is hidden from lists.
     */
    private final class Shown implements Iterator<Entry<Object, Object>> {
        private final Iterator<Entry<Object, Object>> all = source.entrySet().iterator();
        private Entry<Object, Object> ahead;
        private Entry<Object, Object> last;
        private Entry<Object, Object> firstHidden;
        private boolean asked;

        private boolean advance() {
            while (ahead == null && all.hasNext()) {
                Entry<Object, Object> entry = all.next();
                if (!hidden.test(entry.getKey(), entry.getValue())) ahead = entry;
                else if (firstHidden == null) firstHidden = entry;
            }
            return ahead != null;
        }

        @Override
        public boolean hasNext() {
            asked = true;
            return advance();
        }

        @Override
        public Entry<Object, Object> next() {
            if (!advance()) {
                if (asked || firstHidden == null) throw new NoSuchElementException();
                asked = true;
                return firstHidden;
            }
            asked = true;
            Entry<Object, Object> entry = ahead;
            ahead = null;
            last = entry;
            return entry;
        }

        @Override
        public void remove() {
            if (last == null) throw new IllegalStateException();
            // The source's iterator can only remove the entry it stands on.
            if (ahead != null) throw new IllegalStateException("remove() after hasNext()");
            all.remove();
            last = null;
        }
    }

    /** The same view for a getter that promises a LinkedHashMap; the class's own table stays empty. */
    static final class Linked extends LinkedHashMap<Object, Object> {
        private final transient Listing view;

        Linked(Map<Object, Object> source, Hidden hidden) {
            super(1);
            view = new Listing(source, hidden);
        }

        @Override
        public Object get(Object key) {
            return view.get(key);
        }

        @Override
        public Object getOrDefault(Object key, Object fallback) {
            return view.containsKey(key) ? view.get(key) : fallback;
        }

        @Override
        public boolean containsKey(Object key) {
            return view.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return view.containsValue(value);
        }

        @Override
        public Object put(Object key, Object value) {
            return view.put(key, value);
        }

        @Override
        public void putAll(Map<?, ?> other) {
            view.putAll(other);
        }

        @Override
        public Object remove(Object key) {
            return view.remove(key);
        }

        @Override
        public void clear() {
            view.clear();
        }

        @Override
        public int size() {
            return view.size();
        }

        @Override
        public boolean isEmpty() {
            return view.isEmpty();
        }

        @Override
        public Set<Object> keySet() {
            return view.keySet();
        }

        @Override
        public Collection<Object> values() {
            return view.values();
        }

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            return view.entrySet();
        }

        /** LinkedHashMap walks its own table here, and the app does call it. */
        @Override
        public void forEach(BiConsumer<? super Object, ? super Object> action) {
            for (Entry<Object, Object> entry : entrySet()) action.accept(entry.getKey(), entry.getValue());
        }
    }
}
