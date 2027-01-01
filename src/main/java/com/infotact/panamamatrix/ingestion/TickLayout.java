package com.infotact.panamamatrix.ingestion;

import java.lang.foreign.ValueLayout;

/**
 * Fixed 64-byte (single cache line) off-heap binary layout for a market tick.
 */
public final class TickLayout {

    public static final long SLOT_SIZE_BYTES = 64L;

    // 8-byte fields first (natural 8-byte alignment, no inner gaps)
    public static final long SEQUENCE_OFFSET = 0L;   // bytes 0..7   (stamp = seq + 1; 0 = unwritten)
    public static final long TIMESTAMP_OFFSET = 8L;  // bytes 8..15
    public static final long VOLUME_OFFSET = 16L;    // bytes 16..23
    public static final long PRICE_OFFSET = 24L;     // bytes 24..31
    public static final long BID_OFFSET = 32L;       // bytes 32..39
    public static final long ASK_OFFSET = 40L;       // bytes 40..47

    // 4-byte field last (bytes 48..51; bytes 52..63 = 12 bytes padding)
    public static final long SYMBOL_ID_OFFSET = 48L;

    public static final ValueLayout.OfLong SEQUENCE_LAYOUT = ValueLayout.JAVA_LONG;
    public static final ValueLayout.OfLong TIMESTAMP_LAYOUT = ValueLayout.JAVA_LONG;
    public static final ValueLayout.OfLong VOLUME_LAYOUT = ValueLayout.JAVA_LONG;
    public static final ValueLayout.OfDouble PRICE_LAYOUT = ValueLayout.JAVA_DOUBLE;
    public static final ValueLayout.OfDouble BID_LAYOUT = ValueLayout.JAVA_DOUBLE;
    public static final ValueLayout.OfDouble ASK_LAYOUT = ValueLayout.JAVA_DOUBLE;
    public static final ValueLayout.OfInt SYMBOL_ID_LAYOUT = ValueLayout.JAVA_INT;

    private TickLayout() {
    }
}