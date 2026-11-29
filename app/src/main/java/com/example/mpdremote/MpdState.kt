package com.example.mpdremote

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object MpdState {

    private val _state = MutableStateFlow("unknown")

    val state = _state.asStateFlow()

    fun update(value: String) {
        _state.value = value
    }
}