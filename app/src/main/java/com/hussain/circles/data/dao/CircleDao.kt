package com.hussain.circles.data.dao

import androidx.room.*
import com.hussain.circles.data.entity.Circle
import com.hussain.circles.data.entity.CircleMember
import kotlinx.coroutines.flow.Flow

@Dao
interface CircleDao {
    @Query("SELECT * FROM circles ORDER BY createdAt DESC")
    fun getAllCircles(): Flow<List<Circle>>

    @Query("SELECT * FROM circles WHERE id = :id")
    fun getCircleById(id: Long): Flow<Circle?>

    @Query("SELECT * FROM circle_members ORDER BY contactName ASC")
    fun getAllMembers(): Flow<List<CircleMember>>

    @Query("SELECT * FROM circle_members WHERE circleId = :circleId ORDER BY contactName ASC")
    fun getMembersForCircle(circleId: Long): Flow<List<CircleMember>>

    @Insert
    suspend fun insertCircle(circle: Circle): Long

    @Update
    suspend fun updateCircle(circle: Circle)

    @Delete
    suspend fun deleteCircle(circle: Circle)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: CircleMember)

    @Delete
    suspend fun deleteMember(member: CircleMember)

    @Query("DELETE FROM circle_members WHERE circleId = :circleId")
    suspend fun deleteAllMembersForCircle(circleId: Long)
}
