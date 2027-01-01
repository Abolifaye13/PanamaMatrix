package com.infotact.panamamatrix.ingestion;

import com.infotact.panamamatrix.memory.OffHeapSlabAllocator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class MarketTickRingBufferTest {

    private OffHeapSlabAllocator allocator;

    @BeforeEach
    void setUp() {
        allocator = new OffHeapSlabAllocator(16L * 1024L);
    }

    @AfterEach
    void tearDown() {
        allocator.close();
    }

    @Test
    void testPublishReadAndWrapAround() {
        MarketTickRingBuffer buffer = new MarketTickRingBuffer(allocator, 4);
        assertTrue(buffer.isEmpty());

        for (int i = 0; i < 10; i++) {
            double price = 100.0 + i;
            assertTrue(buffer.tryPublish(i, i + 1L, price, price - 0.5, price + 0.5, i % 4));

            int expected = i;
            assertTrue(buffer.tryRead((seq, ts, vol, p, b, a, sym) -> {
                assertEquals(expected, seq);
                assertEquals(expected, ts);
                assertEquals(price, p);
                assertEquals(expected % 4, sym);
            }));
        }

        assertTrue(buffer.isEmpty());
    }

    @Test
    void testFullBufferRejectsNewTicks() {
        MarketTickRingBuffer buffer = new MarketTickRingBuffer(allocator, 4);

        for (int i = 0; i < 4; i++) {
            assertTrue(buffer.tryPublish(i, 10L, 100.0, 99.5, 100.5, i));
        }

        assertFalse(buffer.tryPublish(99L, 10L, 200.0, 199.5, 200.5, 1));
        assertEquals(4L, buffer.size());
    }

    @Test
    void testInvalidInputsThrowException() {
        // Capacity must be power of 2
        assertThrows(IllegalArgumentException.class, () -> new MarketTickRingBuffer(allocator, 3));

        MarketTickRingBuffer buffer = new MarketTickRingBuffer(allocator, 4);
        // Invalid price and crossed spread (bid > ask)
        assertThrows(IllegalArgumentException.class, () -> buffer.tryPublish(1L, 10L, 0.0, 99.5, 100.5, 0));
        assertThrows(IllegalArgumentException.class, () -> buffer.tryPublish(1L, 10L, 100.0, 101.0, 100.0, 0));
        assertThrows(NullPointerException.class, () -> buffer.tryRead(null));
    }

    @Test
    void testMockGeneratorBatch() {
        MarketTickRingBuffer buffer = new MarketTickRingBuffer(allocator, 4);
        MockMarketDataGenerator generator = new MockMarketDataGenerator(42L, 4, 100.0);

        // Buffer has 4 slots, so asking for 10 stops at 4
        assertEquals(4, generator.publishBatch(buffer, 10));
        assertEquals(4L, buffer.size());
    }

    @Test
    void testSingleProducerSingleConsumer() throws InterruptedException {
        int totalTicks = 20_000;
        MarketTickRingBuffer buffer = new MarketTickRingBuffer(allocator, 64);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < totalTicks && error.get() == null; i++) {
                    while (!buffer.tryPublish(i, 10L, 100.0, 99.5, 100.5, i % 4)) {
                        if (error.get() != null) return;
                        Thread.onSpinWait();
                    }
                }
            } catch (Throwable t) {
                error.compareAndSet(null, t);
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                long expected = 0;
                while (expected < totalTicks && error.get() == null) {
                    long current = expected;
                    boolean read = buffer.tryRead((seq, ts, vol, p, b, a, sym) -> {
                        assertEquals(current, seq);
                        assertEquals(current, ts);
                    });
                    if (read) expected++;
                    else Thread.onSpinWait();
                }
            } catch (Throwable t) {
                error.compareAndSet(null, t);
            }
        });

        producer.start();
        consumer.start();
        producer.join(5_000);
        consumer.join(5_000);

        assertFalse(producer.isAlive(), "Producer timed out");
        assertFalse(consumer.isAlive(), "Consumer timed out");
        assertNull(error.get());
        assertTrue(buffer.isEmpty());
    }
}