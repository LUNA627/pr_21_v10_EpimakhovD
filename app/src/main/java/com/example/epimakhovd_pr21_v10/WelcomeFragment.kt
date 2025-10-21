package com.example.epimakhovd_pr21_v10

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.gson.Gson

class WelcomeFragment: Fragment() {

    private lateinit var nameUser: EditText
    private lateinit var passwordUser: EditText
    private lateinit var buttonEnter: Button
    private lateinit var buttonReg: Button

    private lateinit var pref: SharedPreferences


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.welcome_fragment, container, false)

        nameUser = view.findViewById(R.id.edit_text_name_id)
        passwordUser = view.findViewById(R.id.edit_text_password_id)
        buttonEnter = view.findViewById(R.id.button_enter_id)
        buttonReg = view.findViewById(R.id.button_reg_id)

        pref = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        ClickListeners()

        return view
    }


    private fun showAlertDialog(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }


    private fun ClickListeners() {
        buttonEnter.setOnClickListener { onLoginClick()  }
        buttonReg.setOnClickListener { OnRegClick() }
    }


    private fun onLoginClick() {
        val login = nameUser.text.toString().trim()
        val password = passwordUser.text.toString().trim()

        if (login.isEmpty() || password.isEmpty()){
            Toast.makeText(context, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
            return
        }

        val savedUserJson = pref.getString("user_$login", null)
        if (savedUserJson == null) {
            Toast.makeText(context, "Пользователь не найден", Toast.LENGTH_SHORT).show()
            return
        }

        val savedUser = Gson().fromJson(savedUserJson, User::class.java)
        if (savedUser.password == password) {
            val editor = pref.edit()
            editor.putString("USER_NAME", login)
            editor.apply()

            val bundle = Bundle()
            bundle.putString("name", login)

            val workoutFragment = WorkoutFragment()
            workoutFragment.arguments = bundle

            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, workoutFragment)
                .addToBackStack(null)
                .commit()
        }
        else {
            Toast.makeText(context, "Неверный пароль", Toast.LENGTH_SHORT).show()
            return
        }
    }

    private fun OnRegClick() {
        val login = nameUser.text.toString().trim()
        val password = passwordUser.text.toString().trim()

        if (login.isEmpty() || password.isEmpty()){
            Toast.makeText(context, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
            return
        }

        val existingUserJson = pref.getString("user_$login", null)

        if (existingUserJson != null) {
            Toast.makeText(context, "Пользователь уже зарегистрирован", Toast.LENGTH_SHORT).show()
            return
        }


        val user = User(login, password)
        val json = Gson().toJson(user)

        val editor = pref.edit()
        editor.putString("user_$login", json)
        editor.apply()

        Toast.makeText(context, "Пользователь ${login} зарегистрирован", Toast.LENGTH_SHORT).show()
    }


    private fun replaceFragment(fragment: Fragment) {
        parentFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
