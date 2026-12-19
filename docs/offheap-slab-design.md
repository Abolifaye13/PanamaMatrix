# Off-Heap Slab Allocator — Design & Research Notes

## Goal
Reduce GC pauses during heavy pricing and matrix computations by allocating
a contiguous native memory block upfront using Java 21's Foreign Function &
Memory (FFM) API (`Arena` and `MemorySegment`).

## Key Design Decisions

### 1. `Arena.ofShared()` vs `Arena.ofConfined()`
- `Arena.ofConfined()` restricts access to a single thread, which blocks parallel
  simulation workers from sharing slices of the same slab.
- `Arena.ofAuto()` relies on GC for cleanup, so release timing is not deterministic.
- `Arena.ofShared()` allows multi-threaded access while keeping explicit lifecycle
  control via `AutoCloseable.close()`.

### 2. Lock-Free Bump-Pointer Allocation
- Calling OS-level allocation for every small buffer adds syscall and fragmentation
  overhead.
- A single pre-allocated slab (default 2 GB) with an `AtomicLong` offset lets
  threads claim non-overlapping slices via CAS (`compareAndSet`) without locks.
- `reset()` moves the offset back to `0` to reuse the slab between batches.

### 3. 64-Byte Alignment
- Slices default to 64-byte boundaries to stay friendly with CPU cache lines and
  SIMD / Vector API loads (`jdk.incubator.vector`).
- Example: after a `100`-byte allocation, the next aligned offset is `128`
  (`28` bytes of padding).

### 4. Error Handling & Metrics
- Uses `OffHeapMemoryException` with structured `ErrorCode` values
  (`INVALID_ARGUMENT`, `ALLOCATION_FAILED`, `ARENA_CLOSED`) instead of logging on
  the hot path.
- Exposes point-in-time usage through `MemoryMetrics` (`totalBytes`, `usedBytes`,
  `freeBytes`, `closed`).

## Planned Verification Scope
- Alignment boundary and padding checks
- Slab exhaustion and `long` overflow safety
- Idempotent `close()` and post-close access guards
- Multi-threaded concurrent allocation stress test (pending)
- JMH benchmark comparing slab reuse vs heap allocation (pending)