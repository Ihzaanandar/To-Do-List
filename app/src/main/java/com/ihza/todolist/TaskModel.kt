package com.ihza.todolist

data class TaskModel(
    val title: String,
    val desc: String,
    val deadline: String,
    val done: Boolean
)
