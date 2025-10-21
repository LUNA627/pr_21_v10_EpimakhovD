package com.example.epimakhovd_pr21_v10

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ComponentActivity
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import java.util.Date

class WorkoutFragment: Fragment() {

    private lateinit var helloUser: TextView

    private lateinit var titleInput: EditText
    private lateinit var descInput: EditText
    private lateinit var btnSave: Button
    private lateinit var btnList: Button
    private lateinit var pref: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.workout_fragment, container, false)

        titleInput = view.findViewById(R.id.edit_text_name_workout_id)
        descInput = view.findViewById(R.id.edit_text_description_workout_id)
        btnSave = view.findViewById(R.id.button_add_workout_id)
        btnList = view.findViewById(R.id.button_add_check_workout_id)
        helloUser = view.findViewById(R.id.text_view_welcome_user_id)

        pref = requireContext().getSharedPreferences("Workouts", Context.MODE_PRIVATE)

        btnSave.setOnClickListener { onSaveClick() }
        btnList.setOnClickListener { onListClick() }

        val userName = arguments?.getString("name", "Пользователь")
        helloUser.text = "Добро пожаловать, $userName"



        return view
    }

    private fun onSaveClick() {
        val title = titleInput.text.toString().trim()
        val desc = descInput.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(context, "Введите название", Toast.LENGTH_SHORT).show()
            return
        }

        val savedJson = pref.getString("workouts", null)
        val savedList = if (savedJson != null) {
            Gson().fromJson(savedJson, Array<Workout>::class.java).toMutableList()
        } else {
            mutableListOf()
        }

        // Проверяем дубликат
        if (savedList.any { it.titleWorkout == title }) {
            Toast.makeText(context, "Такая тренировка уже есть", Toast.LENGTH_SHORT).show()
            return
        }

        savedList.add(Workout(title, desc))
        val json = Gson().toJson(savedList)
        pref.edit().putString("workouts", json).apply()

        Toast.makeText(context, "Сохранено!", Toast.LENGTH_SHORT).show()

        titleInput.text.clear()
        descInput.text.clear()
    }

    private fun onListClick() {
        parentFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, WorkoutListFragment())
            .addToBackStack(null)
            .commit()
    }
}