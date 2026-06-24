package com.hussain.circles.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hussain.circles.CirclesApp
import com.hussain.circles.data.entity.Circle
import com.hussain.circles.data.entity.CircleMember
import com.hussain.circles.data.repository.CircleRepository
import com.hussain.circles.model.ContactModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CircleViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = CircleRepository((application as CirclesApp).database.circleDao())

    val circles: StateFlow<List<Circle>> = repo.getAllCircles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memberCounts: StateFlow<Map<Long, Int>> = repo.getAllMembers()
        .map { members -> members.groupBy { it.circleId }.mapValues { it.value.size } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun getMembersForCircle(circleId: Long): Flow<List<CircleMember>> =
        repo.getMembersForCircle(circleId)

    fun getCircleById(circleId: Long): Flow<Circle?> =
        repo.getCircleById(circleId)

    fun createCircle(name: String, description: String, colorIndex: Int, contacts: List<ContactModel>) {
        viewModelScope.launch {
            val circle = Circle(name = name, description = description, colorIndex = colorIndex)
            val members = contacts.map {
                CircleMember(
                    circleId = 0,
                    contactId = it.id,
                    contactName = it.name,
                    contactPhone = it.phone,
                    contactPhotoUri = it.photoUri
                )
            }
            repo.createCircle(circle, members)
        }
    }

    fun deleteCircle(circle: Circle) {
        viewModelScope.launch { repo.deleteCircle(circle) }
    }

    fun addMember(circleId: Long, contact: ContactModel) {
        viewModelScope.launch {
            repo.addMember(
                CircleMember(
                    circleId = circleId,
                    contactId = contact.id,
                    contactName = contact.name,
                    contactPhone = contact.phone,
                    contactPhotoUri = contact.photoUri
                )
            )
        }
    }

    fun removeMember(member: CircleMember) {
        viewModelScope.launch { repo.removeMember(member) }
    }
}
