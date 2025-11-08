package com.example.pagamentos

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.asaas.sdk.Asaas
import com.asaas.sdk.enums.Environment
import com.asaas.sdk.models.CreditCard
import com.asaas.sdk.models.Payment
import com.asaas.sdk.models.enums.BillingType
import com.asaas.sdk.models.holder.CreditCardHolder
import java.math.BigDecimal
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private var customerId: String? = null

    private val customerFormLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val receivedCustomerId = result.data?.getStringExtra(CustomerFormActivity.EXTRA_CUSTOMER_ID)
            if (!receivedCustomerId.isNullOrEmpty()) {
                this.customerId = receivedCustomerId
                Toast.makeText(this, "ID do Cliente recebido: $customerId", Toast.LENGTH_LONG).show()
                // You could pre-fill a field or update the UI here if needed
            }
        }
    }

    private fun getExpiryMonth(date: String): Int? = date.split("/").getOrNull(0)?.toIntOrNull()
    private fun getExpiryYear(date: String): Int? = date.split("/").getOrNull(1)?.let { "20$it".toIntOrNull() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Asaas.init("aact_hmlg_000MzkwODA2MWY2OGM3MWRlMDU2NWM3MzJlNzZmNGZhZGY6OmZlODVhNTQ1LWQ3MTctNGI4ZC1hMWQ0LWJhNjMwNWM0MjU0MDo6JGFhY2hfODdkNjBjZGYtMjE2YS00ZDY2LTg5YmUtOGJhZWE1NGUyOWM4", Environment.SANDBOX)

        val registerCustomerButton = findViewById<Button>(R.id.register_customer_button)
        val cardNumberInput = findViewById<TextInputEditText>(R.id.card_number_input)
        val cardHolderNameInput = findViewById<TextInputEditText>(R.id.card_holder_name_input)
        val expiryDateInput = findViewById<TextInputEditText>(R.id.expiry_date_input)
        val cvvInput = findViewById<TextInputEditText>(R.id.cvv_input)
        val payButton = findViewById<Button>(R.id.pay_button)

        registerCustomerButton.setOnClickListener {
            val intent = Intent(this, CustomerFormActivity::class.java)
            customerFormLauncher.launch(intent)
        }

        payButton.setOnClickListener {
            if (customerId.isNullOrEmpty()) {
                Toast.makeText(this, "Por favor, cadastre um cliente primeiro.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val cardNumber = cardNumberInput.text.toString()
            val cardHolderName = cardHolderNameInput.text.toString()
            val expiryDate = expiryDateInput.text.toString()
            val cvv = cvvInput.text.toString()

            if (cardNumber.isEmpty() || cardHolderName.isEmpty() || expiryDate.isEmpty() || cvv.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos do cartão", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val expiryMonth = getExpiryMonth(expiryDate)
            val expiryYear = getExpiryYear(expiryDate)

            if (expiryMonth == null || expiryYear == null) {
                Toast.makeText(this, "Data de validade inválida", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            thread {
                try {
                    val creditCard = CreditCard(
                        holderName = cardHolderName,
                        number = cardNumber,
                        expiryMonth = expiryMonth.toString(),
                        expiryYear = expiryYear.toString(),
                        ccv = cvv
                    )

                    val payment = Payment(
                        customer = customerId!!,
                        billingType = BillingType.CREDIT_CARD,
                        value = BigDecimal("99.90"),
                        dueDate = "2024-12-31",
                        description = "Pedido #1234",
                        creditCard = creditCard,
                        creditCardHolderInfo = CreditCardHolder(
                            name = cardHolderName,
                            email = "cliente@email.com",
                            cpfCnpj = "12345678901",
                            postalCode = "12345-678",
                            addressNumber = "123",
                            phone = "11987654321"
                        )
                    )

                    val createdPayment = Asaas.payment().create(payment)

                    runOnUiThread {
                        Log.d("AsaasPayment", "Payment successful: ${createdPayment.id}")
                        Toast.makeText(this, "Pagamento realizado com sucesso!", Toast.LENGTH_LONG).show()
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        Log.e("AsaasPayment", "Payment failed", e)
                        Toast.makeText(this, "Falha no pagamento: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}