package app.template.extension.zalo.labels;

/** One of Zalo's conversation labels (chat tags): its id, name and colour as the server has them. */
public final class LabelTag {
    public final int id;
    public final String name;
    /** "#rrggbb" (or "#aarrggbb"), already validated by Zalo; never null. */
    public final String color;

    public LabelTag(int id, String name, String color) {
        this.id = id;
        this.name = name == null ? "" : name;
        this.color = color == null ? "#B9BDC1" : color;
    }

    /** The tab id of this label in {@link LabelTabStore}. */
    public String tabId() {
        return LabelTabStore.tagTab(id);
    }
}
