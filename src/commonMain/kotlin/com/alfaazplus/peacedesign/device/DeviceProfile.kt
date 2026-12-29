package com.alfaazplus.peacedesign.device

enum class DeviceTier {
    LOW,
    MEDIUM,
    HIGH,
}

data class PagingProfile(
    val listPageSize: Int,
    val listPrefetchDistance: Int,
    val searchPageSize: Int,
    val searchPrefetchDistance: Int,
)

data class BackupProfile(
    val maxCompressedBytes: Int,
    val maxPlainBytes: Int,
)

data class DeviceProfile(
    val tier: DeviceTier,
    val totalRamMb: Int,
    val memoryClassMb: Int,
    val cpuCores: Int,
    val isLowRamDevice: Boolean,
    val ioBufferBytes: Int,
    val decompressBufferBytes: Int,
    val importPipelineCapacity: Int,
    val maxConcurrentDownloads: Int,
    val readerBeyondViewportPages: Int,
    val dbInsertBatchSize: Int,
    val paging: PagingProfile,
    val backup: BackupProfile,
) {
    companion object {
        const val BYTES_PER_MB = 1024L * 1024L
        const val LOW_RAM_THRESHOLD_MB = 3072
        // Account for kernel/GPU-reserved RAM so nominal 6 GB phones classify as HIGH.
        const val HIGH_RAM_THRESHOLD_MB = 5120
        const val LOW_MEMORY_CLASS_MB = 192
        const val HIGH_MEMORY_CLASS_MB = 256
        const val HIGH_CPU_CORES = 6

        const val DEFAULT_IO_BUFFER_BYTES = 32 * 1024

        val DEFAULT_PAGING = PagingProfile(
            listPageSize = 20,
            listPrefetchDistance = 3,
            searchPageSize = 12,
            searchPrefetchDistance = 3,
        )

        val DEFAULT_BACKUP = BackupProfile(
            maxCompressedBytes = 4 * 1024 * 1024,
            maxPlainBytes = 16 * 1024 * 1024,
        )

        val SCALED_BACKUP = BackupProfile(
            maxCompressedBytes = 8 * 1024 * 1024,
            maxPlainBytes = 32 * 1024 * 1024,
        )

        fun resolveTier(
            totalRamMb: Int,
            memoryClassMb: Int,
            cpuCores: Int,
            isLowRamDevice: Boolean,
        ): DeviceTier {
            return when {
                isLowRamDevice || totalRamMb <= LOW_RAM_THRESHOLD_MB || memoryClassMb < LOW_MEMORY_CLASS_MB -> {
                    DeviceTier.LOW
                }

                totalRamMb >= HIGH_RAM_THRESHOLD_MB && memoryClassMb >= HIGH_MEMORY_CLASS_MB && cpuCores >= HIGH_CPU_CORES -> {
                    DeviceTier.HIGH
                }

                else -> {
                    DeviceTier.MEDIUM
                }
            }
        }

        fun forTier(
            tier: DeviceTier,
            totalRamMb: Int,
            memoryClassMb: Int,
            cpuCores: Int,
            isLowRamDevice: Boolean,
        ): DeviceProfile {
            return when (tier) {
                DeviceTier.LOW -> DeviceProfile(
                    tier = tier,
                    totalRamMb = totalRamMb,
                    memoryClassMb = memoryClassMb,
                    cpuCores = cpuCores,
                    isLowRamDevice = isLowRamDevice,
                    ioBufferBytes = 32 * 1024,
                    decompressBufferBytes = 32 * 1024,
                    importPipelineCapacity = 0,
                    maxConcurrentDownloads = 1,
                    readerBeyondViewportPages = 1,
                    dbInsertBatchSize = 200,
                    paging = DEFAULT_PAGING,
                    backup = DEFAULT_BACKUP,
                )

                DeviceTier.MEDIUM -> DeviceProfile(
                    tier = tier,
                    totalRamMb = totalRamMb,
                    memoryClassMb = memoryClassMb,
                    cpuCores = cpuCores,
                    isLowRamDevice = isLowRamDevice,
                    ioBufferBytes = 64 * 1024,
                    decompressBufferBytes = 64 * 1024,
                    importPipelineCapacity = 2,
                    maxConcurrentDownloads = 2,
                    readerBeyondViewportPages = 1,
                    dbInsertBatchSize = 400,
                    paging = PagingProfile(
                        listPageSize = 25,
                        listPrefetchDistance = 5,
                        searchPageSize = 15,
                        searchPrefetchDistance = 4,
                    ),
                    backup = SCALED_BACKUP,
                )

                DeviceTier.HIGH -> DeviceProfile(
                    tier = tier,
                    totalRamMb = totalRamMb,
                    memoryClassMb = memoryClassMb,
                    cpuCores = cpuCores,
                    isLowRamDevice = isLowRamDevice,
                    ioBufferBytes = 128 * 1024,
                    decompressBufferBytes = 128 * 1024,
                    importPipelineCapacity = 4,
                    maxConcurrentDownloads = 3,
                    readerBeyondViewportPages = 2,
                    dbInsertBatchSize = 750,
                    paging = PagingProfile(
                        listPageSize = 30,
                        listPrefetchDistance = 8,
                        searchPageSize = 20,
                        searchPrefetchDistance = 6,
                    ),
                    backup = SCALED_BACKUP,
                )
            }
        }
    }
}
