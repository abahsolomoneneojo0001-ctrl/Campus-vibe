package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for UserProfileEntity operations.
 */
@Dao
interface UserProfileDao {

  @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
  fun getUserProfileFlow(userId: String): Flow<UserProfileEntity?>

  @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
  suspend fun getUserProfile(userId: String): UserProfileEntity?

  @Query("SELECT * FROM user_profiles")
  fun getAllUserProfilesFlow(): Flow<List<UserProfileEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

  @Query("DELETE FROM user_profiles WHERE id = :userId")
  suspend fun deleteUserProfile(userId: String)

  @Query("DELETE FROM user_profiles")
  suspend fun clearAllProfiles()
}
