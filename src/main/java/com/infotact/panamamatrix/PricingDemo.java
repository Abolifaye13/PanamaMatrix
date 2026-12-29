
package com.infotact.panamamatrix;

import com.infotact.panamamatrix.pricing.OffHeapPricingProcessor;
import com.infotact.panamamatrix.pricing.PricingEngine;
import com.infotact.panamamatrix.pricing.PricingRecord;
import com.infotact.panamamatrix.pricing.PricingResult;

import java.math.BigDecimal;
import java.util.List;

public class PricingDemo {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println(" PANAMAMATRIX - PRICING ENGINE DEMO");
        System.out.println("==========================================");

        PricingRecord record = new PricingRecord(
                new BigDecimal("500.00"),
                new BigDecimal("2"),
                new BigDecimal("100.00")
        );

        PricingEngine engine = new PricingEngine();

        PricingResult normalResult = engine.calculate(record);

        System.out.println("\n1. CORE PRICING ENGINE");
        System.out.println("------------------------------------------");
        System.out.println("Unit Price   : " + record.unitPrice());
        System.out.println("Quantity     : " + record.quantity());
        System.out.println("Gross Amount : " + normalResult.grossAmount());
        System.out.println("Discount     : " + normalResult.discount());
        System.out.println("Net Amount   : " + normalResult.netAmount());

        System.out.println("\n2. OFF-HEAP PRICING PROCESSOR");
        System.out.println("------------------------------------------");

        try (OffHeapPricingProcessor processor =
                     new OffHeapPricingProcessor(1024 * 1024)) {

            BigDecimal offHeapResult =
                    processor.processBatch(List.of(record));

            System.out.println("Off-Heap Net Amount : " + offHeapResult);
            System.out.println("Results Match       : "
                    + normalResult.netAmount().equals(offHeapResult));

            var metrics = processor.getMemoryMetrics();

            System.out.println("\n3. OFF-HEAP MEMORY METRICS");
            System.out.println("------------------------------------------");

            System.out.println("Total Memory          : "
                    + metrics.totalBytes() + " bytes");

            System.out.println("Used Memory           : "
                    + metrics.usedBytes() + " bytes");

            System.out.println("Free Memory           : "
                    + metrics.freeBytes() + " bytes");

            System.out.println("Memory Utilization    : "
                    + String.format("%.2f%%",
                    metrics.utilizationPercent()));

            System.out.println("Successful Allocations: "
                    + metrics.allocationCount());

            System.out.println("Alignment Padding     : "
                    + metrics.paddingBytes() + " bytes");

            System.out.println("Peak Memory Usage     : "
                    + metrics.peakUsedBytes() + " bytes");

            System.out.println("Failed Allocations    : "
                    + metrics.failedAllocations());

            System.out.println("Closed                : "
                    + metrics.closed());
        }

        System.out.println("\n==========================================");
        System.out.println(" DEMO COMPLETED SUCCESSFULLY");
        System.out.println("==========================================");
    }
}
