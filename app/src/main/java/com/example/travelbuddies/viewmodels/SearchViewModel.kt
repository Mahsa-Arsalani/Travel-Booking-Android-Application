package com.example.travelbuddies.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.travelbuddies.model.entities.TravelProposal
import com.example.travelbuddies.model.repo.TravelProposalModel
import com.example.travelbuddies.ui.Filters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SearchViewModel(travelProposalModel: TravelProposalModel) : ViewModel() {
    val travelProposals = travelProposalModel.travelProposals

    val travelChips = travelProposalModel.travelChips
    private val _filteredProposals = MutableStateFlow<List<TravelProposal>>(emptyList())
    val filteredProposals: StateFlow<List<TravelProposal>> = _filteredProposals
    val priceRange = MutableStateFlow(0f..20000f)
    private var initialPriceInput by mutableStateOf("")
    private var finalPriceInput by mutableStateOf("")
    var groupSizeInput by mutableStateOf("")
    var filterState by mutableStateOf(Filters())
        private set
    val selectedTags = mutableListOf<String>()
    var dateRange by mutableStateOf(Pair(0L, 0L))

    init {
        updatePriceRange(travelProposals.value)
        recalculateFilteredList(travelProposals.value, filterState)
    }

    private fun updatePriceRange(proposals: List<TravelProposal>) {
        if (proposals.isEmpty()) {
            priceRange.value = 0f..20000f
            return
        }

        val minPrice = proposals.minOf { it.initialPrice }.toFloat()
        val maxPrice = proposals.maxOf { it.finalPrice }.toFloat()
        priceRange.value = minPrice..maxPrice
    }

    fun recalculateFilteredList(proposals: List<TravelProposal>, filters: Filters? = null) {
        val filtered = proposals.filter { proposal ->
            val (startMillis, endMillis) = filters?.dateRange ?: Pair(0L, 0L)
            val dateInRange = if (startMillis == 0L && endMillis == 0L) {
                true
            } else {
                val proposalStart = proposal.date.startDate
                val proposalEnd = proposal.date.endDate
                proposalStart!! >= startMillis && proposalEnd!! <= endMillis
            }

            val priceInRange =
                (filters?.initialPrice == null || proposal.initialPrice >= filters.initialPrice) &&
                        (filters?.finalPrice == null || proposal.finalPrice <= filters.finalPrice)

            val groupSizeMatch =
                filters?.groupSize == null || proposal.maxParticipantsNumber <= filters.groupSize

            val tagsMatch = filters?.selectedTags.isNullOrEmpty() ||
                    filters?.selectedTags?.all { tag -> proposal.tags.contains(tag) } == true

            dateInRange && priceInRange && groupSizeMatch && tagsMatch
        }
        _filteredProposals.value = filtered
    }

    fun dataRangeInputChange(date: Pair<Long, Long>) {
        dateRange = date
        updateDate(date)
    }

    fun initialPriceInputChange(input: String) {
        initialPriceInput = input
        updateInitialPrice(input.toIntOrNull())
    }

    fun finalPriceInputChange(input: String) {
        finalPriceInput = input
        updateFinalPrice(input.toIntOrNull())
    }

    fun groupSizeInputChange(input: String) {
        groupSizeInput = input
        updateGroupSize(input.toIntOrNull())
    }

    private fun updateDate(date: Pair<Long, Long>) {
        filterState = filterState.copy(dateRange = date)
    }

    private fun updateInitialPrice(price: Int?) {
        val updated = price ?: 0
        filterState = filterState.copy(initialPrice = updated)
    }

    private fun updateFinalPrice(price: Int?) {
        val updated = price ?: 0
        filterState = filterState.copy(finalPrice = updated)
    }

    private fun updateGroupSize(size: Int?) {
        val updated = size ?: 0
        filterState = filterState.copy(groupSize = updated)
    }

    fun toggleTag(tag: String) {
        if (selectedTags.contains(tag)) {
            selectedTags.remove(tag)
        } else {
            selectedTags.add(tag)
        }
        filterState = filterState.copy(selectedTags = selectedTags.toMutableList())
    }

    fun clearFilters() {
        initialPriceInput = ""
        finalPriceInput = ""
        groupSizeInput = ""
        dateRange = Pair(0L, 0L)
        selectedTags.clear()
        filterState = Filters()

        // reinitialize price range with actual min and max from all proposals
        updatePriceRange(travelProposals.value)
        initializePriceRange(
            priceRange.value.start.toInt(),
            priceRange.value.endInclusive.toInt()
        )
    }

    private fun initializePriceRange(minPrice: Int, maxPrice: Int) {
        filterState = filterState.copy(
            initialPrice = minPrice,
            finalPrice = maxPrice
        )
        initialPriceInput = minPrice.toString()
        finalPriceInput = maxPrice.toString()
    }
}