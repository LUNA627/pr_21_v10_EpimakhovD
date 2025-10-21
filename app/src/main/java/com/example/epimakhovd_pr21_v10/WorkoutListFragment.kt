package com.example.epimakhovd_pr21_v10

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.Button
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton

class WorkoutListFragment : Fragment() {

    private lateinit var workoutsContainer: LinearLayout
    private lateinit var backButton: Button
    private lateinit var pref: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.workout_list_fragment, container, false)

        workoutsContainer = view.findViewById(R.id.workouts_container)
        backButton = view.findViewById(R.id.btn_back)
        pref = requireContext().getSharedPreferences("Workouts", Context.MODE_PRIVATE)

        loadAndShowWorkouts()

        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        return view
    }

    private fun loadAndShowWorkouts() {
        // Загружаем список
        val savedJson = pref.getString("workouts", null)
        val workouts = if (savedJson != null) {
            Gson().fromJson(savedJson, Array<Workout>::class.java).toList()
        } else {
            emptyList()
        }

        // Очищаем контейнер
        workoutsContainer.removeAllViews()

        if (workouts.isEmpty()) {
            val emptyText = TextView(requireContext()).apply {
                text = "Нет тренировок"
                textSize = 16f
                setTextColor(Color.GRAY)
            }
            workoutsContainer.addView(emptyText)
            return
        }

        // Добавляем каждую тренировку
        for ((index, workout) in workouts.withIndex()) {
            addWorkoutCard(workout, index, workouts)
        }
    }

    private fun addWorkoutCard(workout: Workout, index: Int, allWorkouts: List<Workout>) {
        val card = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            background = ContextCompat.getDrawable(context, R.drawable.card_background)
            setPadding(16, 12, 16, 12)

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also {
                it.setMargins(0, 0, 0, 8)
            }
        }

        // Текст тренировки
        val textLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val titleView = TextView(requireContext()).apply {
            text = "📌 ${workout.titleWorkout}"
            textSize = 16f
            setTextColor(Color.WHITE)
            maxLines = 1
        }

        val descView = TextView(requireContext()).apply {
            text = workout.description
            textSize = 14f
            setTextColor(Color.LTGRAY)
            maxLines = 2
        }

        textLayout.addView(titleView)
        textLayout.addView(descView)

        // Кнопка "Удалить"
        val deleteButton = Button(requireContext()).apply {
            text = "Удалить"
            setBackgroundColor(Color.RED)
            setTextColor(Color.WHITE)
            textSize = 12f
            minWidth = 100
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { params ->
                params.marginStart = 16
            }

            setOnClickListener {
                // Удаляем из списка
                val updatedList = allWorkouts.toMutableList()
                updatedList.removeAt(index)

                // Сохраняем обратно
                val json = Gson().toJson(updatedList)
                pref.edit().putString("workouts", json).apply()

                // Обновляем UI
                loadAndShowWorkouts()
            }
        }

        card.addView(textLayout)
        card.addView(deleteButton)
        workoutsContainer.addView(card)
    }
}