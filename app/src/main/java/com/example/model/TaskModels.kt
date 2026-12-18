package com.example.model

/**
 * Filter categories displayed in both the navigation sidebar and dashboard controls.
 */
enum class TaskFilter {
    ALL,
    ACTIVE,
    COMPLETED,
}

/**
 * Priority levels for organizing tasks cleanly.
 */
enum class TaskPriority(val sortOrder: Int) {
    LOW(0),
    MEDIUM(1),
    HIGH(2),
}

/**
 * Sort orders supported on the task list dashboard.
 */
enum class TaskSort {
    NEWEST,
    PRIORITY,
    DUE_DATE,
}
