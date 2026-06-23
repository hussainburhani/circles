package com.hussain.circles.data.repository

import com.hussain.circles.data.dao.CircleDao
import com.hussain.circles.data.entity.Circle
import com.hussain.circles.data.entity.CircleMember
import kotlinx.coroutines.flow.Flow

class CircleRepository(private val dao: CircleDao) {
    fun getAllCircles(): Flow<List<Circle>> = dao.getAllCircles()
    fun getCircleById(id: Long): Flow<Circle?> = dao.getCircleById(id)
    fun getAllMembers(): Flow<List<CircleMember>> = dao.getAllMembers()
    fun getMembersForCircle(id: Long): Flow<List<CircleMember>> = dao.getMembersForCircle(id)

    suspend fun createCircle(circle: Circle, members: List<CircleMember>): Long {
        val id = dao.insertCircle(circle)
        members.forEach { dao.insertMember(it.copy(circleId = id)) }
        return id
    }

    suspend fun updateCircle(circle: Circle) = dao.updateCircle(circle)
    suspend fun deleteCircle(circle: Circle) = dao.deleteCircle(circle)
    suspend fun addMember(member: CircleMember) = dao.insertMember(member)
    suspend fun removeMember(member: CircleMember) = dao.deleteMember(member)
}
