package com.example.travelbuddies.model.dtos

import com.example.travelbuddies.model.entities.Notification

data class NotificationDTO(
    val id: String = "",
    val tag: String = "",
    val message: String = "",
    val travelProposalId: String = "",
    val viewed: Boolean = false
) {
    companion object {
        fun fromDomain(notification: Notification): NotificationDTO {
            return NotificationDTO(
                id = notification.id,
                tag = notification.tag,
                message = notification.message,
                travelProposalId = notification.travelProposalId,
                viewed = notification.viewed
            )
        }
    }

    fun toDomain(): Notification {
        return Notification(
            id = id,
            tag = tag,
            message = message,
            travelProposalId = travelProposalId,
            viewed = viewed
        )
    }
} 