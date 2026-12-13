package com.apep.todone.util

import com.apep.todone.data.repository.RoomTaskRepository
import com.apep.todone.data.repository.TaskRepository

/** A real [RoomTaskRepository] over an in-memory [FakeTaskDao], for ViewModel tests. */
fun fakeTaskRepository(): TaskRepository = RoomTaskRepository(FakeTaskDao())
