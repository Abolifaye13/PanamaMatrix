package com.infotact.panamamatrix.ingestion;

@FunctionalInterface
public interface TickHandler {
    void onTick(
            long sequence,
            long timestampNanos,
            long volume,
            double price,
            double bid,
            double ask,
            int symbolId
    );
}
