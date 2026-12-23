package app.ra1nify.f4t.extension.twitter;

/** One page-level top action rendered inline in the header or in the floating action menu. */
final class PageAction {

    final HarpyIcons.Icon icon;
    final HarpyIcons.Icon iconSelected;
    final CharSequence label;
    final boolean selected;
    final boolean alignEnd;
    final Runnable run;

    PageAction(HarpyIcons.Icon icon, CharSequence label, boolean selected,
               boolean alignEnd, Runnable run) {
        this(icon, null, label, selected, alignEnd, run);
    }

    PageAction(HarpyIcons.Icon icon, HarpyIcons.Icon iconSelected, CharSequence label,
               boolean selected, boolean alignEnd, Runnable run) {
        this.icon = icon;
        this.iconSelected = iconSelected;
        this.label = label;
        this.selected = selected;
        this.alignEnd = alignEnd;
        this.run = run;
    }

    HarpyIcons.Icon effectiveIcon() {
        return selected && iconSelected != null ? iconSelected : icon;
    }
}
