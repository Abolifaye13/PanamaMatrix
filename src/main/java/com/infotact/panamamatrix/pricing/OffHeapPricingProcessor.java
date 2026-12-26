package com.infotact.panamamatrix.pricing;

import com.infotact.panamamatrix.memory.OffHeapSlabAllocator;

import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.nio.charset.StandardCharsets;

/**
 * Processes pricing records through off-heap memory.
 * Decimal values are stored as UTF-8 strings to preserve precision.
 */
public final class OffHeapPricingProcessor implements AutoCloseable {

    private final OffHeapSlabAllocator allocator;
    private final PricingEngine pricingEngine;

    public OffHeapPricingProcessor(long capacityBytes) {
        this.allocator = new OffHeapSlabAllocator(capacityBytes);
        this.pricingEngine = new PricingEngine();
    }

    public synchronized BigDecimal processBatch(List<PricingRecord> records) {
        Objects.requireNonNull(records, "Pricing records cannot be null");

        if (allocator.isClosed()) {
            throw new IllegalStateException("Processor is already closed");
        }

        if (records.isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }

        List<byte[][]> encodedRecords = new ArrayList<>();
        long requiredBytes = 0;

        for (PricingRecord record : records) {
            Objects.requireNonNull(record, "Pricing record cannot be null");

            byte[][] encoded = {
                    record.unitPrice().toPlainString()
                            .getBytes(StandardCharsets.UTF_8),
                    record.quantity().toPlainString()
                            .getBytes(StandardCharsets.UTF_8),
                    record.discount().toPlainString()
                            .getBytes(StandardCharsets.UTF_8)
            };

            for (byte[] value : encoded) {
                requiredBytes = Math.addExact(
                        requiredBytes,
                        Integer.BYTES + value.length
                );
            }

            encodedRecords.add(encoded);
        }

        allocator.reset();

        MemorySegment segment = allocator.allocate(requiredBytes);
        long offset = 0;

        for (byte[][] record : encodedRecords) {
            for (byte[] value : record) {
                segment.set(ValueLayout.JAVA_INT_UNALIGNED, offset, value.length);
                offset += Integer.BYTES;

                for (byte currentByte : value) {
                    segment.set(ValueLayout.JAVA_BYTE, offset++, currentByte);
                }
            }
        }

        List<PricingRecord> decodedRecords = new ArrayList<>();
        offset = 0;

        for (int i = 0; i < records.size(); i++) {
            BigDecimal[] values = new BigDecimal[3];

            for (int field = 0; field < 3; field++) {
                int length = segment.get(ValueLayout.JAVA_INT_UNALIGNED, offset);
                offset += Integer.BYTES;

                byte[] bytes = new byte[length];

                for (int j = 0; j < length; j++) {
                    bytes[j] = segment.get(ValueLayout.JAVA_BYTE, offset++);
                }

                values[field] = new BigDecimal(
                        new String(bytes, StandardCharsets.UTF_8)
                );
            }

            decodedRecords.add(
                    new PricingRecord(values[0], values[1], values[2])
            );
        }

        return pricingEngine.calculateBatch(decodedRecords);
    }

    public com.infotact.panamamatrix.memory.MemoryMetrics getMemoryMetrics() {
        return allocator.getMetrics();
    }

    @Override
    public void close() {
        allocator.close();
    }
}
