package org.chordsoft.chezmoi.data.model

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

data class SelectItem(
    val name: String,
    val icon: Int,
    val get: Flow<Boolean> = flowOf(false),
    val set: () -> Unit = {},
    val type: Type = Type.None,
    val childItems: List<SelectItem> = emptyList(),
    var expanded: MutableState<Boolean> = mutableStateOf(false),
) {
    enum class Type {
        None,
        Check,
        Radio
    }
}
