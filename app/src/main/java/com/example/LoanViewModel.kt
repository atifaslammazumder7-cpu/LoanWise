package com.example

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoanViewModel : ViewModel() {

    // Initial default calculations (matching the prompt's exact example)
    private val defaultInputs = LoanInputs(
        loanAmount = "1000",
        interestAmount = "92",
        processingFee = "50",
        otherCharges = "27",
        loanTenure = "4"
    )

    private val _inputs = MutableStateFlow(defaultInputs)
    val inputs: StateFlow<LoanInputs> = _inputs.asStateFlow()

    private val _errors = MutableStateFlow(InputErrors())
    val errors: StateFlow<InputErrors> = _errors.asStateFlow()

    private val _result = MutableStateFlow<LoanResult?>(null)
    val result: StateFlow<LoanResult?> = _result.asStateFlow()

    init {
        // Compute initially for default state demonstration
        calculate(silent = true)
    }

    fun updateLoanAmount(value: String) {
        // Strip out any non-digit chars (just in case) or handle decimal validation
        val filtered = value.filter { it.isDigit() || it == '.' }
        _inputs.update { it.copy(loanAmount = filtered) }
        validateLoanAmount(filtered)
        calculateSilentlyIfValid()
    }

    fun updateInterestAmount(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        _inputs.update { it.copy(interestAmount = filtered) }
        validateInterestAmount(filtered)
        calculateSilentlyIfValid()
    }

    fun updateProcessingFee(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        _inputs.update { it.copy(processingFee = filtered) }
        validateProcessingFee(filtered)
        calculateSilentlyIfValid()
    }

    fun updateOtherCharges(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        _inputs.update { it.copy(otherCharges = filtered) }
        validateOtherCharges(filtered)
        calculateSilentlyIfValid()
    }

    fun updateLoanTenure(value: String) {
        val filtered = value.filter { it.isDigit() }
        _inputs.update { it.copy(loanTenure = filtered) }
        validateLoanTenure(filtered)
        calculateSilentlyIfValid()
    }

    private fun validateLoanAmount(value: String): Boolean {
        val num = value.toDoubleOrNull()
        val err = when {
            value.isEmpty() -> "Loan Amount is required"
            num == null || num <= 0 -> "Loan Amount must be greater than ₹0"
            else -> null
        }
        _errors.update { it.copy(loanAmount = err) }
        return err == null
    }

    private fun validateInterestAmount(value: String): Boolean {
        val num = value.toDoubleOrNull()
        val err = when {
            value.isNotEmpty() && (num == null || num < 0) -> "Interest must be a non-negative number"
            else -> null
        }
        _errors.update { it.copy(interestAmount = err) }
        return err == null
    }

    private fun validateProcessingFee(value: String): Boolean {
        val num = value.toDoubleOrNull()
        val err = when {
            value.isNotEmpty() && (num == null || num < 0) -> "Fee must be a non-negative number"
            else -> null
        }
        _errors.update { it.copy(processingFee = err) }
        return err == null
    }

    private fun validateOtherCharges(value: String): Boolean {
        val num = value.toDoubleOrNull()
        val err = when {
            value.isNotEmpty() && (num == null || num < 0) -> "Charges must be a non-negative number"
            else -> null
        }
        _errors.update { it.copy(otherCharges = err) }
        return err == null
    }

    private fun validateLoanTenure(value: String): Boolean {
        val num = value.toIntOrNull()
        val err = when {
            value.isEmpty() -> "Duration is required"
            num == null || num <= 0 -> "Tenure must be 1 month or more"
            else -> null
        }
        _errors.update { it.copy(loanTenure = err) }
        return err == null
    }

    fun validateAll(): Boolean {
        val current = _inputs.value
        val v1 = validateLoanAmount(current.loanAmount)
        val v2 = validateInterestAmount(current.interestAmount)
        val v3 = validateProcessingFee(current.processingFee)
        val v4 = validateOtherCharges(current.otherCharges)
        val v5 = validateLoanTenure(current.loanTenure)
        return v1 && v2 && v3 && v4 && v5
    }

    fun calculate(silent: Boolean = false) {
        if (!validateAll()) {
            if (!silent) {
                // If not silent, we keep results null to indicate errors block the computation
                _result.value = null
            }
            return
        }

        val current = _inputs.value
        val amt = current.loanAmount.toDoubleOrNull() ?: 0.0
        val interest = current.interestAmount.toDoubleOrNull() ?: 0.0
        val processing = current.processingFee.toDoubleOrNull() ?: 0.0
        val others = current.otherCharges.toDoubleOrNull() ?: 0.0
        val tenure = current.loanTenure.toIntOrNull() ?: 1

        val calculated = LoanResult.compute(
            amount = amt,
            interest = interest,
            processing = processing,
            others = others,
            tenure = tenure
        )
        
        _result.value = calculated
    }

    private fun calculateSilentlyIfValid() {
        val current = _inputs.value
        val amt = current.loanAmount.toDoubleOrNull() ?: 0.0
        val tenure = current.loanTenure.toIntOrNull() ?: 1
        
        // If mandatory inputs are valid, we calculate automatically in the background
        if (amt > 0 && tenure > 0 && 
            _errors.value.loanAmount == null && 
            _errors.value.loanTenure == null &&
            _errors.value.interestAmount == null &&
            _errors.value.processingFee == null &&
            _errors.value.otherCharges == null
        ) {
            val interest = current.interestAmount.toDoubleOrNull() ?: 0.0
            val processing = current.processingFee.toDoubleOrNull() ?: 0.0
            val others = current.otherCharges.toDoubleOrNull() ?: 0.0
            
            _result.value = LoanResult.compute(
                amount = amt,
                interest = interest,
                processing = processing,
                others = others,
                tenure = tenure
            )
        } else {
            // Keep previous valid results or set to null if completely scrambled
            if (current.loanAmount.isEmpty()) {
                _result.value = null
            }
        }
    }

    fun reset() {
        _inputs.value = LoanInputs() // empty all fields
        _errors.value = InputErrors() // clear all errors
        _result.value = null // remove outputs to reset view elegantly
    }
}
