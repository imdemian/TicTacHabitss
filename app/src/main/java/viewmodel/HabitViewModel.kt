package viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.tictachabitss.data.Habit
import com.example.tictachabitss.data.HabitCategory
import com.example.tictachabitss.data.Priority
import com.example.tictachabitss.repository.HabitsRepository

class HabitViewModel : ViewModel() {

    private val repository = HabitsRepository()

    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        observeHabits()
        // Crear hábitos de ejemplo si la lista está vacía
        viewModelScope.launch {
            // Esperar un poco para que carguen los datos existentes
            kotlinx.coroutines.delay(2000)
            if (_habits.value.isEmpty()) {
                repository.createSampleHabits()
            }
        }
    }

    private fun observeHabits() {
        viewModelScope.launch {
            repository.getHabits().collect { habitsList ->
                _habits.value = habitsList
            }
        }
    }

    fun toggleHabit(habitId: String) {
        viewModelScope.launch {
            val habit = _habits.value.find { it.id == habitId } ?: return@launch
            val newDone = !habit.done
            val newStreak = if (newDone) habit.streak + 1 else maxOf(0, habit.streak - 1)

            val result = repository.toggleHabitDone(habitId, newDone, newStreak)
            if (result.isFailure) {
                _error.value = "Error al actualizar hábito"
            }
        }
    }

    fun addHabit(name: String, icon: String, category: HabitCategory, priority: Priority) {
        viewModelScope.launch {
            _isLoading.value = true
            val habit = Habit(
                name = name,
                icon = icon,
                category = category,
                priority = priority
            )

            val result = repository.addHabit(habit)
            _isLoading.value = false

            if (result.isFailure) {
                _error.value = "Error al agregar hábito"
            }
        }
    }

    fun editHabit(habitId: String, name: String, icon: String, category: HabitCategory, priority: Priority) {
        viewModelScope.launch {
            val currentHabit = _habits.value.find { it.id == habitId } ?: return@launch
            val updatedHabit = currentHabit.copy(
                name = name,
                icon = icon,
                category = category,
                priority = priority
            )

            val result = repository.updateHabit(updatedHabit)
            if (result.isFailure) {
                _error.value = "Error al editar hábito"
            }
        }
    }

    fun removeHabit(habitId: String) {
        viewModelScope.launch {
            val result = repository.deleteHabit(habitId)
            if (result.isFailure) {
                _error.value = "Error al eliminar hábito"
            }
        }
    }

    fun getHabitById(habitId: String): Habit? {
        return _habits.value.find { it.id == habitId }
    }

    fun getCompletedHabitsCount(): Int {
        return habits.value.count { it.done }
    }

    fun getTotalHabitsCount(): Int {
        return habits.value.size
    }

    fun getCompletionPercentage(): Float {
        val total = getTotalHabitsCount()
        return if (total > 0) getCompletedHabitsCount().toFloat() / total else 0f
    }

    fun clearError() {
        _error.value = null
    }
}