package com.example.istreamapp.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.istreamapp.R
import com.example.istreamapp.data.User
import com.example.istreamapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {

    private lateinit var vm: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        vm = ViewModelProvider(this)[AuthViewModel::class.java]

        val etName = findViewById<EditText>(R.id.etName)
        val etUser = findViewById<EditText>(R.id.etUser)
        val etPass = findViewById<EditText>(R.id.etPass)
        val etConfirmPass = findViewById<EditText>(R.id.etConfirmPass)
        val btnCreate = findViewById<Button>(R.id.btnCreate)

        btnCreate.setOnClickListener {
            val name = etName.text.toString()
            val userStr = etUser.text.toString()
            val pass = etPass.text.toString()
            val confirmPass = etConfirmPass.text.toString()

            if (name.isEmpty() || userStr.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existingUser = vm.checkUser(userStr)
                if (existingUser != null) {
                    Toast.makeText(this@SignupActivity, "Username already exists", Toast.LENGTH_SHORT).show()
                } else {
                    val newUser = User(
                        fullName = name,
                        username = userStr,
                        password = pass
                    )
                    vm.register(newUser)
                    Toast.makeText(this@SignupActivity, "Registration successful", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}