package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tictachabitss.data.Habit
import com.example.tictachabitss.data.HabitCategory
import com.example.tictachabitss.data.Priority
import com.example.tictachabitss.repository.HabitsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.max

class HabitViewModel(
    private val repository: HabitsRepository = HabitsRepository()
) : ViewModel() {

    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var seeded = false

    init {
        observeHabits()
    }

    private fun observeHabits() {
        viewModelScope.launch {
            repository.getHabits().collectLatest { list ->
                _habits.value = list
                // Crea datos de ejemplo solo una vez y solo si está vacío
                if (!seeded && list.isEmpty()) {
                    seeded = true
                    repository.createSampleHabits()
                }
            }
        }
    }

    fun toggleHabit(habitId: String) {
        viewModelScope.launch {
            val habit = _habits.value.find { it.id == habitId } ?: return@launch
            val newDone = !habit.done
            val newStreak = if (newDone) habit.streak + 1 else max(0, habit.streak - 1)

            val result = repository.toggleHabitDone(habitId, newDone, newStreak)
            if (result.isFailure) _error.value = "Error al actualizar hábito"
        }
    }

    fun addHabit(name: String, icon: String, category: HabitCategory, priority: Priority) {
        viewModelScope.launch {
            _isLoading.value = true
            val newHabit = Habit(
                // el repo debería asignar id
                name = name,
                icon = icon,
                category = category,
                priority = priority
            )
            val result = repository.addHabit(newHabit)
            _isLoading.value = false
            if (result.isFailure) _error.value = "Error al agregar hábito"
        }
    }

    fun editHabit(habitId: String, name: String, icon: String, category: HabitCategory, priority: Priority) {
        viewModelScope.launch {
            val current = _habits.value.find { it.id == habitId } ?: return@launch
            val updated = current.copy(name = name, icon = icon, category = category, priority = priority)
            val result = repository.updateHabit(updated)
            if (result.isFailure) _error.value = "Error al editar hábito"
        }
    }

    fun removeHabit(habitId: String) {
        viewModelScope.launch {
            val result = repository.deleteHabit(habitId)
            if (result.isFailure) _error.value = "Error al eliminar hábito"
        }
    }

    fun getHabitById(habitId: String): Habit? = _habits.value.find { it.id == habitId }

    fun getCompletedHabitsCount(): Int = _habits.value.count { it.done }

    fun getTotalHabitsCount(): Int = _habits.value.size

    fun getCompletionPercentage(): Float {
        val total = getTotalHabitsCount()
        return if (total == 0) 0f else getCompletedHabitsCount().toFloat() / total
    }

    fun clearError() { _error.value = null }
}
