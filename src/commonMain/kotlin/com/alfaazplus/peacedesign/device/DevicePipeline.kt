package com.alfaazplus.peacedesign.device

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

val DeviceProfile.localIoParallelism: Int
    get() = when (tier) {
        DeviceTier.LOW -> 1
        DeviceTier.MEDIUM -> (cpuCores / 2).coerceIn(2, 3)
        DeviceTier.HIGH -> (cpuCores / 2).coerceIn(3, 6)
    }

val DeviceProfile.imageMemoryCachePercent: Double
    get() = when (tier) {
        DeviceTier.LOW -> 0.10
        DeviceTier.MEDIUM -> 0.15
        DeviceTier.HIGH -> 0.25
    }

suspend inline fun <T> List<T>.forEachBatch(
    batchSize: Int,
    action: (List<T>) -> Unit,
) {
    if (isEmpty()) return

    if (size <= batchSize) {
        action(this)
        return
    }

    // Reuse one buffer instead of slicing the list into copies.
    val batch = ArrayList<T>(batchSize)

    for (item in this) {
        batch.add(item)

        if (batch.size >= batchSize) {
            action(batch)
            batch.clear()
        }
    }

    if (batch.isNotEmpty()) {
        action(batch)
    }
}

suspend inline fun <T, E> insertBatched(
    rows: List<T>,
    batchSize: Int,
    insert: (List<E>) -> Unit,
    map: (T) -> E?,
) {
    if (rows.isEmpty()) return

    val batch = ArrayList<E>(minOf(rows.size, batchSize))

    for (row in rows) {
        // Skip unknown IDs from newer payloads instead of failing the insert.
        val entity = map(row) ?: continue
        batch.add(entity)

        if (batch.size >= batchSize) {
            insert(batch)
            batch.clear()
        }
    }

    if (batch.isNotEmpty()) {
        insert(batch)
    }
}

suspend fun <T> runBoundedPipeline(
    capacity: Int,
    produce: suspend (emit: suspend (T) -> Unit) -> Unit,
    consume: suspend (T) -> Unit,
) {
    // LOW tier stays sequential; a channel would only add overhead.
    if (capacity <= 0) {
        produce(consume)
        return
    }

    coroutineScope {
        val channel = Channel<T>(capacity = capacity)

        val producer = launch(Dispatchers.Default) {
            try {
                produce { item -> channel.send(item) }
                channel.close()
            } catch (t: Throwable) {
                channel.close(t)
                throw t
            }
        }

        try {
            for (item in channel) {
                consume(item)
            }
        } finally {
            producer.cancel()
        }
    }
}
