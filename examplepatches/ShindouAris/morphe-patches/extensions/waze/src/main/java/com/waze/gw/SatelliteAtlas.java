package com.waze.gw;

import java.util.function.IntConsumer;
import com.waze.gw.ViewportTiles.Tile;

/** Tracks the tiles already uploaded to the wrapping GL texture. GL thread only. */
final class SatelliteAtlas {
    private final Tile[] tiles=new Tile[SatelliteGrid.SLOTS];
    private final long[] expires=new long[SatelliteGrid.SLOTS];
    private final String[] attribution=new String[SatelliteGrid.SLOTS];
    private final java.util.BitSet transientSlots=new java.util.BitSet(SatelliteGrid.SLOTS);

    String credits(SatelliteGrid grid) {
        java.util.LinkedHashSet<String> sources=new java.util.LinkedHashSet<>();
        for (Tile tile:grid.tiles) {
            String value=attribution[SatelliteGrid.slot(tile)];
            if (value!=null && contains(tile)) sources.add(value);
        }
        return String.join("\n",sources);
    }

    boolean contains(Tile tile) {
        return tile.equals(tiles[SatelliteGrid.slot(tile)]);
    }

    void put(Tile tile,long now) {
        put(tile,now,3600000L,null);
    }

    void put(Tile tile,long now,long lifetime,String credits) {
        int slot=SatelliteGrid.slot(tile);
        tiles[slot]=tile;
        attribution[slot]=credits;
        transientSlots.set(slot,lifetime==0);
        expires[slot]=lifetime==0?Long.MAX_VALUE:now+lifetime;
    }

    // Offscreen slots cost no additional GPU memory. Only erase a slot if the shader
    // would sample an expired tile or the wrong coordinates / zoom in this view.
    int prepare(SatelliteGrid grid,long now,IntConsumer erase) {
        // Responses without a reuse allowance live only while actually displayed.
        discardTransient(grid,erase);
        int count=0;
        for (Tile tile:grid.tiles) {
            int slot=SatelliteGrid.slot(tile);
            if (tiles[slot]==null) continue;
            if (contains(tile) && now<expires[slot]) count++;
            else remove(slot,erase);
        }
        return count;
    }

    void discardTransient(SatelliteGrid grid,IntConsumer erase) {
        for (int i=transientSlots.nextSetBit(0);i>=0;i=transientSlots.nextSetBit(i+1))
            if (grid==null || !grid.tiles.contains(tiles[i])) remove(i,erase);
    }

    private void remove(int slot,IntConsumer erase) {
        erase.accept(slot);
        tiles[slot]=null;
        attribution[slot]=null;
        transientSlots.clear(slot);
    }

    void clear(IntConsumer erase) {
        for (int i=0;i<tiles.length;i++) if (tiles[i]!=null) remove(i,erase);
    }
}
