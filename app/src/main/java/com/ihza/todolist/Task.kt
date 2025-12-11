package com.ihza.todolist

data class Task(
    val id: String = "",
    val title: String = "",
    val desc: String = "",
    val deadline: String = "",
    var isDone: Boolean = false
)

