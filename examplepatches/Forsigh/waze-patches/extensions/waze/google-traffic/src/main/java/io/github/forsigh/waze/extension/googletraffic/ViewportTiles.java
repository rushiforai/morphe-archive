/*
 * Ported from ShindouAris/morphe-patches (GPLv3), dev v1.18.0-dev.4 (4f2513c), and the
 * Waze Mod upstream traffic sync commit 3fb2764. Modified for Forsigh Patches' 5.30 port.
 */
package io.github.forsigh.waze.extension.googletraffic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Converts a geographic viewport to a bounded set of Web Mercator tiles. */
public final class ViewportTiles {
    private static final double MAX_LATITUDE = 85.0511287798066;
    static final int MAX_ZOOM = 19;
    static final int DEFAULT_DETAIL_ZOOM = 17;
    static final int MIN_ZOOM = 10;
    private static final int MIN_TRAFFIC_TILE_ZOOM = 13;

    private ViewportTiles() {}

    static double displayZoom(double widthDp, double span) {
        return widthDp > 0 && span > 0 ? Math.log(widthDp / (256 * span)) / Math.log(2) : Double.NaN;
    }

    private static int detailBudget(int maxTiles) {
        return maxTiles < 8 ? 0 : Math.min(maxTiles - 1, maxTiles * 70 / 100);
    }

    public static final class Tile {
        public final int zoom;
        public final int x;
        public final int y;

        Tile(int zoom, int x, int y) {
            this.zoom = zoom;
            this.x = x;
            this.y = y;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Tile)) return false;
            Tile tile = (Tile) other;
            return zoom == tile.zoom && x == tile.x && y == tile.y;
        }

        @Override public int hashCode() {
            return (zoom * 31 + x) * 31 + y;
        }

        Tile ancestorAt(int level) {
            int shift = zoom - level;
            return new Tile(level, x >> shift, y >> shift);
        }
    }

    public static List<Tile> select(double south, double west, double north, double east,
                                    int zoom, int limit) {
        if (!Double.isFinite(south) || !Double.isFinite(north)
                || !Double.isFinite(west) || !Double.isFinite(east)
                || south > north || south < -90 || north > 90
                || west < -180 || west > 180 || east < -180 || east > 180
                || zoom < 0 || zoom > 22 || limit < 1 || limit > 4096) {
            throw new IllegalArgumentException("Invalid viewport or tile limit");
        }
        int size = 1 << zoom;
        int top = tileY(north, size);
        int bottom = tileY(south, size);
        int left = tileX(west, size);
        int right = tileX(east, size);
        boolean wraps = west > east;
        long columns = wraps ? (long) size - left + right + 1 : (long) right - left + 1;
        long count = columns * ((long) bottom - top + 1);
        if (count > limit) throw new IllegalArgumentException("Viewport exceeds tile limit");

        List<Tile> result = new ArrayList<>((int) count);
        for (int y = top; y <= bottom; y++) {
            for (long column = 0; column < columns; column++) {
                result.add(new Tile(zoom, (int) ((left + column) % size), y));
            }
        }
        return Collections.unmodifiableList(result);
    }

    static List<Tile> withMargin(double south, double west, double north, double east,
                                 List<Tile> previous, int detailZoom, int maxTiles, TrafficHeading.Position focus) {
        int previousZoom = previous.isEmpty() ? -1 : previous.get(0).zoom;
        double horizontalMargin = (east - west) * 0.12;
        double verticalMargin = (north - south) * 0.12;
        double paddedSouth = Math.max(-90, south - verticalMargin);
        double paddedNorth = Math.min(90, north + verticalMargin);
        double paddedWest = west - horizontalMargin;
        double paddedEast = east + horizontalMargin;
        int baseBudget = Math.max(Math.min(4, maxTiles), maxTiles - detailBudget(maxTiles));
        int zoomInLimit = Math.max(1, maxTiles * 3 / 4);
        for (int zoom = detailZoom; zoom >= MIN_TRAFFIC_TILE_ZOOM; zoom--) {
            List<Tile> visible;
            int budget = zoom < DEFAULT_DETAIL_ZOOM && zoom > MIN_TRAFFIC_TILE_ZOOM ? baseBudget : maxTiles;
            try {
                int limit = zoom > previousZoom && previousZoom >= 0 ? Math.min(budget, zoomInLimit) : budget;
                visible = select(south, wrapLongitude(west), north, wrapLongitude(east), zoom, limit);
            } catch (IllegalArgumentException tooManyTiles) {
                continue;
            }
            int marginBudget = zoom < detailZoom && visible.size() <= baseBudget ? baseBudget : budget;
            if (zoom == previousZoom && previous.size() <= marginBudget && previous.containsAll(visible)) {
                return previous;
            }
            try {
                return select(paddedSouth, wrapLongitude(paddedWest), paddedNorth, wrapLongitude(paddedEast), zoom, marginBudget);
            } catch (IllegalArgumentException noRoomForMargin) {
                return visible;
            }
        }
        return Collections.emptyList();
    }

    static List<Tile> withDetail(List<Tile> base, TrafficHeading.Position focus, int detailZoom, int maxTiles) {
        if (base.isEmpty()) return base;
        int zoom = base.get(0).zoom;
        List<Tile> ordered = new ArrayList<>(base);
        prioritize(ordered, focus);
        int detailBudget = Math.min(detailBudget(maxTiles), maxTiles - base.size());
        if (zoom >= detailZoom || detailBudget < 4) {
            return Collections.unmodifiableList(ordered);
        }
        int width = 1 << (detailZoom - zoom);
        if (width * width > detailBudget) {
            Tile parent = ordered.get(0);
            List<Tile> detail = new ArrayList<>();
            int reachableZoom = Math.min(detailZoom, zoom + (detailBudget - 1) / 3);
            while (parent.zoom < reachableZoom) {
                List<Tile> children = childrenOf(parent);
                prioritize(children, focus);
                parent = children.get(0);
                if (parent.zoom == reachableZoom) detail.addAll(0, children);
                else detail.addAll(0, children.subList(1, children.size()));
            }
            List<Tile> result = new ArrayList<>(detail);
            result.add(4, ordered.get(0));
            result.addAll(ordered.subList(1, ordered.size()));
            return Collections.unmodifiableList(result);
        }

        int parents = Math.min(ordered.size(), detailBudget / (width * width));
        List<Tile> result = new ArrayList<>(base.size() + parents * width * width);
        for (Tile tile : ordered.subList(0, parents)) {
            List<Tile> groups = new ArrayList<>();
            int groupWidth = width / 2;
            for (int dy = 0; dy < groupWidth; dy++) {
                for (int dx = 0; dx < groupWidth; dx++) {
                    groups.add(new Tile(detailZoom - 1, groupWidth * tile.x + dx, groupWidth * tile.y + dy));
                }
            }
            prioritize(groups, focus);
            for (Tile group : groups) {
                result.addAll(childrenOf(group));
            }
        }
        if (parents > 0) {
            result.add(4, ordered.get(0));
            result.addAll(ordered.subList(1, ordered.size()));
        } else {
            result.addAll(ordered);
        }
        return Collections.unmodifiableList(result);
    }

    private static List<Tile> childrenOf(Tile tile) {
        List<Tile> children = new ArrayList<>(4);
        for (int dy = 0; dy < 2; dy++) {
            for (int dx = 0; dx < 2; dx++) children.add(new Tile(tile.zoom + 1, 2 * tile.x + dx, 2 * tile.y + dy));
        }
        return children;
    }

    private static void prioritize(List<Tile> tiles, TrafficHeading.Position focus) {
        tiles.sort((a, b) -> {
            int containing = Boolean.compare(contains(b, focus.lat, focus.lon), contains(a, focus.lat, focus.lon));
            if (containing != 0) return containing;
            return Double.compare(distanceFrom(a, focus), distanceFrom(b, focus));
        });
    }

    static int baseZoom(List<Tile> tiles) {
        int zoom = Integer.MAX_VALUE;
        for (Tile tile : tiles) zoom = Math.min(zoom, tile.zoom);
        return zoom;
    }

    static double wrapLongitude(double lon) {
        if (lon < -180) return lon + 360;
        if (lon > 180) return lon - 360;
        return lon;
    }

    static boolean overlaps(List<Tile> first, List<Tile> second) {
        for (Tile a : first) {
            if (overlaps(a, second)) return true;
        }
        return false;
    }

    static boolean overlaps(Tile tile, List<Tile> viewport) {
        for (Tile other : viewport) {
            int commonZoom = Math.min(tile.zoom, other.zoom);
            int shift = tile.zoom - commonZoom;
            int otherShift = other.zoom - commonZoom;
            if ((tile.x >> shift) == (other.x >> otherShift)
                    && (tile.y >> shift) == (other.y >> otherShift)) return true;
        }
        return false;
    }

    private static double distanceFrom(Tile tile, TrafficHeading.Position focus) {
        int size = 1 << tile.zoom;
        double dx = wrapLongitude((tile.x + .5) / size * 360 - 180 - focus.lon) / 360;
        double dy = mercatorY(focus.lat) - (tile.y + .5) / size;
        return dx * dx + dy * dy;
    }

    static boolean contains(Tile tile, double lat, double lon) {
        int size = 1 << tile.zoom;
        return tile.x == tileX(wrapLongitude(lon), size) && tile.y == tileY(lat, size);
    }

    private static int tileX(double lon, int size) {
        return Math.min(size - 1, Math.max(0, (int) Math.floor((lon + 180) / 360 * size)));
    }

    private static int tileY(double lat, int size) {
        double y = mercatorY(lat);
        return Math.min(size - 1, Math.max(0, (int) Math.floor(y * size)));
    }

    static double mercatorSpan(double lat1, double lon1, double lat2, double lon2) {
        return Math.hypot(wrapLongitude(lon2 - lon1) / 360, mercatorY(lat2) - mercatorY(lat1));
    }

    private static double mercatorY(double lat) {
        double radians = Math.toRadians(Math.max(-MAX_LATITUDE, Math.min(MAX_LATITUDE, lat)));
        double mercator = Math.log(Math.tan(Math.PI / 4 + radians / 2));
        return (1 - mercator / Math.PI) / 2;
    }
}

