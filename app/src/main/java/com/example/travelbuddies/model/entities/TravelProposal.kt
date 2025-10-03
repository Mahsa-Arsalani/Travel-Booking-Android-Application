package com.example.travelbuddies.model.entities

data class TravelProposal(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val date: DateRange = DateRange(),
    val initialPrice: Int = 0,
    val finalPrice: Int = 0,
    val itinerary: List<ItineraryItem> = emptyList(),
    val tags: List<String> = emptyList(),
    val owner: User = User(),
    val approvedParticipants: List<User> = emptyList(),
    val rejectedParticipants: List<User> = emptyList(),
    val pendingParticipants: List<List<User>> = emptyList(),
    val maxParticipantsNumber: Int = 0,
    val photosBytes: List<ByteArray> = emptyList(),
    val travelReviews: List<TravelReview> = emptyList()
) {
    constructor() : this(
        id = "",
        title = "",
        description = "",
        date = DateRange(),
        initialPrice = 0,
        finalPrice = 0,
        itinerary = emptyList(),
        tags = emptyList(),
        owner = User(),
        approvedParticipants = emptyList(),
        rejectedParticipants = emptyList(),
        pendingParticipants = emptyList(),
        maxParticipantsNumber = 0,
        photosBytes = emptyList(),
        travelReviews = emptyList()
    )
}

data class TravelReview(
    val author: User,
    val title: String = "",
    val itineraryRating: Double = 0.0,
    val priceRating: Double = 0.0,
    val locationRating: Double = 0.0,
    val foodRating: Double = 0.0,
    val body: String = "",
    val photosBytes: List<ByteArray> = emptyList(),
) {
    constructor() : this(
        author = User(),
        title = "",
        itineraryRating = 0.0,
        priceRating = 0.0,
        locationRating = 0.0,
        foodRating = 0.0,
        body = "",
        photosBytes = emptyList(),
    )
}

data class DateRange(
    val startDate: Long? = 0L,
    val endDate: Long? = 0L
) {
    constructor() : this(0L, 0L)
}

data class ItineraryItem(
    val location: String = "",
    val description: String = "",
    val isGroupActivity: Boolean = false
)