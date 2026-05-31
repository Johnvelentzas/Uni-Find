package com.example.uni_find.data.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalTime
import java.util.Date


object UserSession {
    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var birthday by mutableStateOf("")
    var university by mutableStateOf("")
    var course by mutableStateOf("")
    var year by mutableStateOf("")
    val Interests = mutableStateListOf<String>()
    val Friends = mutableStateListOf<String>()
    val Groups = mutableStateListOf<Group>()
    val Events = mutableStateListOf<Event>()

    fun clear() {
        username = ""; email = ""; birthday = ""; university = ""; course = ""; year = ""
        Interests.clear(); Friends.clear(); Groups.clear(); Events.clear()
    }
}

data class Event(val id: String, val title: String, val description: String, val groupId: String, val date: Date, val time: LocalTime)
data class Group(val id: String, val name: String, val memberIds: List<String>, val description: String)
data class Message(val id: String, val sender: String, val preview: String, var isUnread: Boolean)