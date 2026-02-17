package com.kanvatask.app.domain.model

data class DrawStroke(
    val points: List<DrawPoint>,
    val color: Long,
    val strokeWidth: Float
)
