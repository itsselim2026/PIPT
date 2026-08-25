package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun getUserProfile(id: String = "owner_default_id"): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getUserProfileDirect(id: String = "owner_default_id"): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfile)
}

@Dao
interface PartnerDao {
    @Query("SELECT * FROM partners ORDER BY isLifePartner DESC, createdAt ASC")
    fun getAllPartners(): Flow<List<Partner>>

    @Query("SELECT * FROM partners WHERE id = :id LIMIT 1")
    fun getPartnerById(id: String): Flow<Partner?>

    @Query("SELECT * FROM partners WHERE id = :id LIMIT 1")
    suspend fun getPartnerByIdDirect(id: String): Partner?

    @Query("SELECT * FROM partners WHERE isLifePartner = 1 LIMIT 1")
    suspend fun getLifePartnerDirect(): Partner?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(partner: Partner)

    @Delete
    suspend fun delete(partner: Partner)

    @Query("DELETE FROM partners WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface IntimacyLogDao {
    @Query("SELECT * FROM intimacy_logs ORDER BY createdAt DESC")
    fun getAllLogs(): Flow<List<IntimacyLog>>

    @Query("SELECT * FROM intimacy_logs WHERE partnerId = :partnerId ORDER BY createdAt DESC")
    fun getLogsForPartner(partnerId: String): Flow<List<IntimacyLog>>

    @Query("SELECT * FROM intimacy_logs WHERE id = :id LIMIT 1")
    suspend fun getLogById(id: String): IntimacyLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(log: IntimacyLog)

    @Delete
    suspend fun delete(log: IntimacyLog)

    @Query("DELETE FROM intimacy_logs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM intimacy_logs WHERE partnerId = :partnerId")
    suspend fun deleteForPartner(partnerId: String)
}

@Dao
interface SelfLogDao {
    @Query("SELECT * FROM self_logs ORDER BY createdAt DESC")
    fun getAllSelfLogs(): Flow<List<SelfLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(log: SelfLog)

    @Delete
    suspend fun delete(log: SelfLog)

    @Query("DELETE FROM self_logs WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface PeriodCycleDao {
    @Query("SELECT * FROM period_cycles ORDER BY createdAt DESC")
    fun getAllCycles(): Flow<List<PeriodCycle>>

    @Query("SELECT * FROM period_cycles WHERE partnerId = :partnerId ORDER BY createdAt DESC")
    fun getCyclesForPartner(partnerId: String): Flow<List<PeriodCycle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(cycle: PeriodCycle)

    @Delete
    suspend fun delete(cycle: PeriodCycle)

    @Query("DELETE FROM period_cycles WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY createdAt DESC")
    fun getAllMemories(): Flow<List<Memory>>

    @Query("SELECT * FROM memories WHERE partnerId = :partnerId ORDER BY createdAt DESC")
    fun getMemoriesForPartner(partnerId: String): Flow<List<Memory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(memory: Memory)

    @Delete
    suspend fun delete(memory: Memory)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomPlaceDao {
    @Query("SELECT * FROM custom_places ORDER BY name ASC")
    fun getAllPlaces(): Flow<List<CustomPlace>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(place: CustomPlace)

    @Query("DELETE FROM custom_places WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomActivityDao {
    @Query("SELECT * FROM custom_activities ORDER BY name ASC")
    fun getAllActivities(): Flow<List<CustomActivity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activity: CustomActivity)

    @Query("DELETE FROM custom_activities WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY title ASC")
    fun getAllReminders(): Flow<List<Reminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: String)
}
