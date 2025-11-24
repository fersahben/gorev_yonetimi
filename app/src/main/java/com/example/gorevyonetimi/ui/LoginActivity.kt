package com.example.gorevyonetimi.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.gorevyonetimi.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val PREFS_NAME = "GorevYonetimiPrefs"
    private val KEY_PASSWORD = "app_password"
    private val KEY_SECURITY_QUESTION = "security_question"
    private val KEY_SECURITY_ANSWER = "security_answer"
    private val KEY_IS_LOGGED_IN = "is_logged_in"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        // Check if already logged in
        if (prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            startMainActivity()
            return
        }

        val savedPassword = prefs.getString(KEY_PASSWORD, null)

        if (savedPassword == null) {
            setupFirstTimeLogin()
        } else {
            setupNormalLogin(savedPassword)
        }

        binding.tvForgotPassword.setOnClickListener {
            showPasswordResetDialog()
        }
    }

    private fun setupFirstTimeLogin() {
        binding.tvTitle.text = "Şifre ve Güvenlik Sorusu Belirle"
        binding.etConfirmPasswordLayout.visibility = View.VISIBLE
        binding.btnLogin.text = "Kaydet ve Giriş Yap"

        binding.btnLogin.setOnClickListener {
            val pass = binding.etPassword.text.toString()
            val confirmPass = binding.etConfirmPassword.text.toString()

            if (pass.isEmpty()) {
                Toast.makeText(this, "Şifre boş olamaz!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirmPass) {
                Toast.makeText(this, "Şifreler eşleşmiyor", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showSecurityQuestionSetup(pass)
        }
    }

    private fun showSecurityQuestionSetup(password: String) {
        val dialogView = layoutInflater.inflate(android.R.layout.simple_list_item_2, null)
        val etQuestion = EditText(this).apply {
            hint = "Güvenlik Sorusu (örn: İlk evcil hayvanınızın adı?)"
            setPadding(50, 30, 50, 10)
        }
        val etAnswer = EditText(this).apply {
            hint = "Cevap"
            setPadding(50, 10, 50, 30)
        }

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(etQuestion)
            addView(etAnswer)
        }

        AlertDialog.Builder(this)
            .setTitle("Güvenlik Sorusu Belirle")
            .setMessage("Şifrenizi unutursanız bu soruyu kullanarak sıfırlayabilirsiniz.")
            .setView(layout)
            .setPositiveButton("Kaydet") { _, _ ->
                val question = etQuestion.text.toString()
                val answer = etAnswer.text.toString()

                if (question.isEmpty() || answer.isEmpty()) {
                    Toast.makeText(this, "Soru ve cevap boş olamaz", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_PASSWORD, password)
                    .putString(KEY_SECURITY_QUESTION, question)
                    .putString(KEY_SECURITY_ANSWER, answer.lowercase())
                    .putBoolean(KEY_IS_LOGGED_IN, true)
                    .apply()

                startMainActivity()
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun setupNormalLogin(savedPassword: String) {
        binding.tvTitle.text = "Hoş Geldiniz"
        binding.etConfirmPasswordLayout.visibility = View.GONE
        binding.btnLogin.text = "Giriş Yap"

        binding.btnLogin.setOnClickListener {
            val pass = binding.etPassword.text.toString()
            if (pass == savedPassword) {
                getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_IS_LOGGED_IN, true)
                    .apply()
                startMainActivity()
            } else {
                Toast.makeText(this, "Hatalı Şifre", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showPasswordResetDialog() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val securityQuestion = prefs.getString(KEY_SECURITY_QUESTION, null)
        val securityAnswer = prefs.getString(KEY_SECURITY_ANSWER, null)

        if (securityQuestion == null || securityAnswer == null) {
            Toast.makeText(this, "Güvenlik sorusu ayarlanmamış", Toast.LENGTH_SHORT).show()
            return
        }

        val etAnswer = EditText(this).apply {
            hint = "Cevabınız"
            setPadding(50, 30, 50, 30)
        }

        AlertDialog.Builder(this)
            .setTitle("Şifre Sıfırlama")
            .setMessage(securityQuestion)
            .setView(etAnswer)
            .setPositiveButton("Doğrula") { _, _ ->
                val answer = etAnswer.text.toString().lowercase()
                if (answer == securityAnswer) {
                    showNewPasswordDialog()
                } else {
                    Toast.makeText(this, "Hatalı cevap", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun showNewPasswordDialog() {
        val etNewPassword = EditText(this).apply {
            hint = "Yeni Şifre"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(50, 30, 50, 10)
        }
        val etConfirmPassword = EditText(this).apply {
            hint = "Yeni Şifre (Tekrar)"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(50, 10, 50, 30)
        }

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(etNewPassword)
            addView(etConfirmPassword)
        }

        AlertDialog.Builder(this)
            .setTitle("Yeni Şifre Belirle")
            .setView(layout)
            .setPositiveButton("Kaydet") { _, _ ->
                val newPass = etNewPassword.text.toString()
                val confirmPass = etConfirmPassword.text.toString()

                if (newPass.isEmpty()) {
                    Toast.makeText(this, "Şifre boş olamaz", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (newPass != confirmPass) {
                    Toast.makeText(this, "Şifreler eşleşmiyor", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_PASSWORD, newPass)
                    .commit() // Use commit() instead of apply() for immediate save

                Toast.makeText(this, "Şifre başarıyla değiştirildi. Lütfen yeni şifrenizle giriş yapın.", Toast.LENGTH_LONG).show()
                
                // Recreate activity to reload the saved password
                recreate()
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun startMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
