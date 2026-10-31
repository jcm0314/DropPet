package com.waterspirit.core.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.waterspirit.core.domain.model.IntakeLogItem

@Entity(
    tableName = "intake_logs",
    indices = [Index(value = ["epochDay"])]
)
data class IntakeLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val epochDay: Long,
    val timestampMillis: Long,
    val presetId: String,
    val drinkNameKo: String,
    val grossVolumeMl: Int,
    val effectiveVolumeMl: Int,
    val hydrationFactor: Double
) {
    fun toDomain(): IntakeLogItem = IntakeLogItem(
        id = id,
        epochDay = epochDay,
        timestampMillis = timestampMillis,
        presetId = presetId,
        drinkNameKo = drinkNameKo,
        grossVolumeMl = grossVolumeMl,
        effectiveVolumeMl = effectiveVolumeMl,
        hydrationFactor = hydrationFactor
    )
}

