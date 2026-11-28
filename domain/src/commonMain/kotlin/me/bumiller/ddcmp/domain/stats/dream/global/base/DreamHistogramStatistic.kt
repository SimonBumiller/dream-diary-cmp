package me.bumiller.ddcmp.domain.stats.dream.global.base

import kotlinx.datetime.LocalDate
import me.bumiller.ddcmp.domain.model.dream.Dream
import me.bumiller.ddcmp.domain.model.stats.Histogram
import me.bumiller.ddcmp.domain.usecase.dream.AllDreamUseCase

/**
 * Base for a class that maps each dream to a certain bucket, and then creates a histogram from it.
 */
public abstract class DreamHistogramStatistic<I, Bucket, BucketSize, BucketValue : Number>(
    getDreams: AllDreamUseCase,
    forceEnd: Boolean = false
) : DreamListBasedStatistic<I, Histogram<Bucket, BucketSize, BucketValue>>(
    getDreams = getDreams,
    forceEnd = forceEnd
) {

    /**
     * Create the buckets the histogram will consist of.
     */
    protected abstract suspend fun createMetadata(
        input: I,
        actualRange: ClosedRange<LocalDate>,
        dreams: List<AllDreamUseCase.O>
    ): Pair<List<Bucket>, BucketSize>?

    /**
     * The minimum bucket count. If [createMetadata] creates fewer buckets, the statistic can't be calculated.
     */
    protected open val minBucketCount: Int = 1

    /**
     * Finds the bucket for a specific dream.
     *
     * @param dream The dream for which the bucket should be determined.
     * @return The bucket of the dream, or null if the dream doesn't belong in any bucket.
     */
    protected abstract suspend fun findBucketFor(
        dream: AllDreamUseCase.O,
        buckets: List<Bucket>,
        input: I
    ): Bucket?

    /**
     * Finds the value of the dream.
     *
     * @param dream The dream
     * @return The value of the dream.
     */
    protected abstract fun getDreamValue(dream: Dream, bucket: Bucket): BucketValue

    /**
     * Combine several bucket values into one.
     *
     * @param values The bucket values
     * @return The aggregated value
     */
    protected abstract fun combineValues(values: List<BucketValue>): BucketValue

    override suspend fun invoke(
        input: I,
        dreams: List<AllDreamUseCase.O>,
        actualRange: ClosedRange<LocalDate>
    ): Histogram<Bucket, BucketSize, BucketValue>? {
        val (buckets, bucketSize) = createMetadata(input, actualRange, dreams) ?: return null

        if (buckets.size < minBucketCount) return null

        val dreamsWithBuckets = dreams.mapNotNull {
            val bucket = findBucketFor(it, buckets, input)
            if (bucket == null) null
            else it to (bucket as Bucket)
        }
            .toMap()
            .apply {
                values.forEach { bucket ->
                    require(bucket in buckets) { "Dream was assigned a bucket that it does not belong to." }
                }
            }

        val bucketsWithDreams = buckets.associateWith { bucket ->
            dreamsWithBuckets
                .filter { it.value == bucket }
                .keys
                .toList()
        }

        val bucketsWithValues = bucketsWithDreams.map { (bucket, dreams) ->
            val values = dreams.map { getDreamValue(it.dream, bucket) }
            val value = combineValues(values)

            bucket to value
        }.toMap()

        return Histogram(
            dataMap = bucketsWithValues,
            bucketSize = bucketSize
        )
    }

}