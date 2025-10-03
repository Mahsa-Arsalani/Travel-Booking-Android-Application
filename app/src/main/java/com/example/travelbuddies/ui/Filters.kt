package com.example.travelbuddies.ui

data class Filters(
    val dateRange: Pair<Long, Long>,
    val initialPrice: Int,
    val finalPrice: Int,
    val groupSize: Int,
    val selectedTags: MutableList<String>
) {
    constructor() : this(
        dateRange = Pair(0L,0L),
        initialPrice = 0,
        finalPrice = 20000,
        groupSize = Int.MAX_VALUE,
        selectedTags = mutableListOf<String>()
    )
}