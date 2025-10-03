package com.example.travelbuddies.model.repo

import android.util.Log
import com.example.travelbuddies.model.entities.TravelProposal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

object LastMinuteReminder {

    private val _reminderEvents = MutableSharedFlow<TravelProposal>(extraBufferCapacity = 1)
    val reminderEvents: SharedFlow<TravelProposal> = _reminderEvents

    fun sendReminderEvent(travelProposal: TravelProposal) {
        Log.d("LastMinuteReminder", "Sending reminder event for trip: ${travelProposal.title}")
        CoroutineScope(Dispatchers.Main).launch {
            try {
                _reminderEvents.emit(travelProposal)
                Log.d("LastMinuteReminder", _reminderEvents.toString())
                Log.d("LastMinuteReminder", "Successfully emitted reminder event")
            } catch (e: Exception) {
                Log.e("LastMinuteReminder", "Error emitting reminder event", e)
            }
        }
    }
}
