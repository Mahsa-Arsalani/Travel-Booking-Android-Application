package com.example.travelbuddies.model.entities

import java.util.UUID

data class Notification(
    val id: String,
    val tag: String,
    val message: String,
    val travelProposalId: String,
    val viewed: Boolean
) {
    constructor(tag: String, message:String, travelProposalId:String) : this(
        id = UUID.randomUUID().toString(),
        tag = tag,
        message = message,
        travelProposalId = travelProposalId,
        viewed = false
    )

    constructor(tag: String, message:String, travelProposalId:String, viewed: Boolean) : this(
        id = UUID.randomUUID().toString(),
        tag = tag,
        message = message,
        travelProposalId = travelProposalId,
        viewed = viewed
    )
}