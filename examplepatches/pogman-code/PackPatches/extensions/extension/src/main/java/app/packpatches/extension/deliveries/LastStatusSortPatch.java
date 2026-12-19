package app.packpatches.extension.deliveries;

@SuppressWarnings("unused")
public final class LastStatusSortPatch {
    private LastStatusSortPatch() {
    }

    // The earliest estimated date of the partial deliveries, else the delivery's own, past ones included.
    // The app's minEstimated join only keeps upcoming dates, hence the subquery.
    private static final String ESTIMATED_DATE = "COALESCE((SELECT MIN(NULLIF(deliverychild.estimateddate, ''))"
            + " FROM deliverychild WHERE deliverychild.delivery = delivery._id),"
            + " NULLIF(delivery.estimateddate, ''))";

    /**
     * Deliveries with a status by their last status date, then those with an estimated date, nearest first
     * in descending order, then the others (the app then orders ties by creation).
     * The app appends the sort direction to the returned field, so it ends with the last status date.
     */
    static String orderExpression(boolean ascending) {
        return "CASE WHEN latestStatus.maxDate IS NOT NULL THEN 0 WHEN " + ESTIMATED_DATE
                + " IS NOT NULL THEN 1 ELSE 2 END ASC, "
                + "CASE WHEN latestStatus.maxDate IS NULL THEN " + ESTIMATED_DATE + " END "
                + (ascending ? "DESC" : "ASC") + ", "
                + "latestStatus.maxDate";
    }

    /**
     * Returns the app's query builder field for the expression: a field without table (J5.y) is written as is.
     */
    public static Object orderField(Object original, boolean ascending) {
        try {
            return Class.forName("J5.y")
                    .getConstructor(Class.forName("J5.H"), String.class)
                    .newInstance(null, orderExpression(ascending));
        } catch (ReflectiveOperationException e) {
            return original;
        }
    }
}
