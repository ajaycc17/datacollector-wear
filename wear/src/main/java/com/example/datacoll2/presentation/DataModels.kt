package com.example.datacoll2.presentation

// This data class can be in a shared module for consistency,
// but for simplicity, you can replicate it in both app and wear modules.
data class HeartRateData(
    val timestamp: Long,
    val heartRate: Float
)
