package com.example.travelbuddies.model.entities

data class User(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String = "",
    val rating: Double = 0.0,
    val email: String = "",
    val gender: String = "",
    val age: Int = 0,
    val bio: String = "",
    val instagramLink: String = "",
    val telegramLink: String = "",
    val mostDesiredDestinations: List<String> = emptyList(),
    val travelPreferences: List<String> = emptyList(),
    val profileImageBytes: ByteArray? = null,// if present, else null
    val buddyReviews: List<BuddyReview> = emptyList(),
    val favouriteProposalIds: List<String> = emptyList(),
    var bookedProposalIds: List<String>? = emptyList(),
    var notifications: List<Notification>? = emptyList()
) {
    val monogram: String
        get() {
            val i1 = firstName.firstOrNull()?.uppercaseChar() ?: '?'
            val i2 = lastName.firstOrNull()?.uppercaseChar() ?: '?'
            return "$i1$i2"
        }

    constructor() : this(
        id                      = "",
        firstName               = "",
        lastName                = "",
        nickname                = "",
        rating                  = 0.0,
        email                   = "",
        gender                  = "",
        age                     = 0,
        bio                     = "",
        instagramLink           = "",
        telegramLink            = "",
        mostDesiredDestinations = emptyList(),
        travelPreferences       = emptyList(),
        profileImageBytes       = null,
        buddyReviews            = emptyList(),
        favouriteProposalIds    = emptyList(),
        bookedProposalIds       = emptyList(),
        notifications           = emptyList()
    )
}

data class BuddyReview(
    val author: User,
    val title: String = "",
    val rating: Double = 0.0,
    val body: String = ""
) {
    constructor() : this(
        author = User(),
        title  = "",
        rating = 0.0,
        body   = ""
    )
}