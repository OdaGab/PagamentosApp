package com.example.pagamentos

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.asaas.sdk.Asaas
import com.asaas.sdk.models.Customer
import kotlin.concurrent.thread

class CustomerFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CUSTOMER_ID = "com.example.pagamentos.EXTRA_CUSTOMER_ID"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_form)

        val nameInput = findViewById<TextInputEditText>(R.id.name_input)
        val emailInput = findViewById<TextInputEditText>(R.id.email_input)
        val cpfCnpjInput = findViewById<TextInputEditText>(R.id.cpf_cnpj_input)
        val phoneInput = findViewById<TextInputEditText>(R.id.phone_input)
        val registerButton = findViewById<Button>(R.id.register_customer_button)
        val backButton = findViewById<Button>(R.id.back_button)

        backButton.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish() // Closes the current activity and returns to the previous one
        }

        registerButton.setOnClickListener {
            val name = nameInput.text.toString()
            val email = emailInput.text.toString()
            val cpfCnpj = cpfCnpjInput.text.toString()
            val phone = phoneInput.text.toString()

            if (name.isEmpty() || email.isEmpty() || cpfCnpj.isEmpty()) {
                Toast.makeText(this, "Preencha os campos obrigatórios (Nome, Email, CPF/CNPJ)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            thread {
                try {
                    val customer = Customer(
                        name = name,
                        email = email,
                        cpfCnpj = cpfCnpj,
                        mobilePhone = phone
                    )

                    val createdCustomer = Asaas.customer().create(customer)

                    runOnUiThread {
                        Log.d("AsaasCustomer", "Customer created successfully: ${createdCustomer.id}")
                        Toast.makeText(this, "Cliente cadastrado com sucesso! ID: ${createdCustomer.id}", Toast.LENGTH_LONG).show()
                        
                        val resultIntent = Intent()
                        resultIntent.putExtra(EXTRA_CUSTOMER_ID, createdCustomer.id)
                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        Log.e("AsaasCustomer", "Customer creation failed", e)
                        Toast.makeText(this, "Falha ao cadastrar cliente: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}