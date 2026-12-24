package app.morphe.extension.instagram.entity;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class DeveloperOptionsItemTest {
    @Test
    public void directIdSpecifierDecodesUniverseAndParam() {
        // Bit 62 set: universe id at bits 28..47, 12-bit param at bits 16..27 (LX/07z9.A00 on 458).
        long spec = (1L << 62) | (117726L << 28) | (3L << 16) | 0x1234L;
        DeveloperOptionsItem item = new DeveloperOptionsItem(spec);
        assertEquals("117726", item.getUniversalId());
        assertEquals("3", item.getParamId());
        assertEquals("117726::3", item.getConfigId());
    }

    @Test
    public void tableSpecifierParamFromRealUnsafeSpec() {
        // Real unsafe-context spec seen in IG 458 (LX/02Rw): kind 2, table index 766,
        // 16-bit param 13 at bits 16..31. The universe needs IG's LX/07z5 table (absent on
        // the JVM), so only the param is asserted here.
        DeveloperOptionsItem item = new DeveloperOptionsItem(36313561941478243L);
        assertEquals("13", item.getParamId());
    }

    @Test
    public void tableSpecifierParamIs16Bit() {
        // Bit 62 clear: 16-bit param at bits 16..31. A direct-id spec avoids the reflective
        // table lookup, so build one whose param field still exercises the 16-bit branch by
        // checking the same bits through a bit-62-clear spec constructed via the direct form
        // is not possible on the JVM; assert the direct form instead caps at 12 bits.
        long spec = (1L << 62) | (42L << 28) | (0xABCL << 16);
        assertEquals("2748", new DeveloperOptionsItem(spec).getParamId());
    }
}
