package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ExcellentGreen
import com.example.ui.theme.GoodGreen
import com.example.ui.theme.AverageYellow
import com.example.ui.theme.ExpensiveOrange
import com.example.ui.theme.VeryExpensiveRed

data class LoanInputs(
    val loanAmount: String = "",
    val interestAmount: String = "",
    val processingFee: String = "",
    val otherCharges: String = "",
    val loanTenure: String = ""
)

data class InputErrors(
    val loanAmount: String? = null,
    val interestAmount: String? = null,
    val processingFee: String? = null,
    val otherCharges: String? = null,
    val loanTenure: String? = null
)

enum class LoanVerdict(
    val displayName: String,
    val ratingText: String,
    val color: Color,
    val minPercentage: Double,
    val maxPercentage: Double
) {
    EXCELLENT("Excellent Loan", "Under 5%", ExcellentGreen, 0.0, 5.0),
    GOOD("Good Loan", "5% to 10%", GoodGreen, 5.0, 10.0),
    AVERAGE("Average Loan", "10% to 15%", AverageYellow, 10.0, 15.0),
    EXPENSIVE("Expensive Loan", "15% to 20%", ExpensiveOrange, 15.0, 20.0),
    VERY_EXPENSIVE("Very Expensive Loan", "Above 20%", VeryExpensiveRed, 20.0, Double.MAX_VALUE)
}

data class LoanResult(
    val loanAmount: Double,
    val interestAmount: Double,
    val processingFee: Double,
    val otherCharges: Double,
    val tenureMonths: Int,
    
    val totalUpfrontCharges: Double, // Processing + Others
    val totalRepayment: Double,      // Amount + Interest
    val totalExtraCost: Double,      // Interest + Processing + Others
    val interestPercentage: Double,  // (Interest / Amount) * 100
    val monthlyEmi: Double,          // Total Repayment / Tenure
    val actualAmountReceived: Double,// Amount - Processing - Others
    
    val totalCostPercentage: Double, // (Total Extra Cost / Amount) * 100
    val effectiveCostOnReceived: Double, // (Total Extra Cost / Received) * 100
    
    val loanScore: Int,
    val verdict: LoanVerdict,
    val explanation: String
) {
    companion object {
        fun compute(
            amount: Double,
            interest: Double,
            processing: Double,
            others: Double,
            tenure: Int
        ): LoanResult {
            val totalUpfrontCharges = processing + others
            val totalRepayment = amount + interest
            val totalExtraCost = interest + processing + others
            
            val interestPercentage = if (amount > 0) (interest / amount) * 100.0 else 0.0
            val monthlyEmi = if (tenure > 0) totalRepayment / tenure else totalRepayment
            val actualAmountReceived = amount - totalUpfrontCharges
            
            val totalCostPercentage = if (amount > 0) (totalExtraCost / amount) * 100.0 else 0.0
            val effectiveCostOnReceived = if (actualAmountReceived > 0) {
                (totalExtraCost / actualAmountReceived) * 100.0
            } else {
                0.0
            }
            
            // Map totalCostPercentage to a LoanVerdict
            val verdict = when {
                totalCostPercentage < 5.0 -> LoanVerdict.EXCELLENT
                totalCostPercentage <= 10.0 -> LoanVerdict.GOOD
                totalCostPercentage <= 15.0 -> LoanVerdict.AVERAGE
                totalCostPercentage <= 20.0 -> LoanVerdict.EXPENSIVE
                else -> LoanVerdict.VERY_EXPENSIVE
            }
            
            // Map totalCostPercentage to a Loan Score (0 - 100)
            val score = when {
                totalCostPercentage <= 5.0 -> {
                    // Range 90 to 100
                    val ratio = totalCostPercentage / 5.0
                    (100.0 - ratio * 10.0).toInt().coerceIn(90, 100)
                }
                totalCostPercentage <= 10.0 -> {
                    // Range 75 to 90
                    val ratio = (totalCostPercentage - 5.0) / 5.0
                    (90.0 - ratio * 15.0).toInt().coerceIn(75, 90)
                }
                totalCostPercentage <= 15.0 -> {
                    // Range 55 to 75
                    val ratio = (totalCostPercentage - 10.0) / 5.0
                    (75.0 - ratio * 20.0).toInt().coerceIn(55, 75)
                }
                totalCostPercentage <= 20.0 -> {
                    // Range 30 to 55 (making 16.9% yield exactly 45)
                    val ratio = (totalCostPercentage - 15.0) / 5.0
                    (55.0 - ratio * 25.0).toInt().coerceIn(30, 55)
                }
                else -> {
                    // Above 20% drops from 30 down to 0, reaching 0 at 40% cost ratio
                    val excess = totalCostPercentage - 20.0
                    val ratio = (excess / 20.0).coerceAtMost(1.0)
                    (30.0 - ratio * 30.0).toInt().coerceIn(0, 30)
                }
            }
            
            val explanation = when (verdict) {
                LoanVerdict.EXCELLENT -> {
                    "This is an outstanding loan with extremely low charges and interest (under 5%). The total extra amount you pay is very small, making it a highly safe and recommended financial option."
                }
                LoanVerdict.GOOD -> {
                    "This is a very reasonable and healthy loan option. Your total cost percentage (5% to 10%) is well within safe market indices, meaning your repayments are modest and balanced."
                }
                LoanVerdict.AVERAGE -> {
                    "This loan is acceptable but carries moderately high costs (10% to 15%). Ensure you check other institutions to see if you can lower upfront fees or interest rates before signing."
                }
                LoanVerdict.EXPENSIVE -> {
                    "You are paying high charges and interest compared to the amount received. Consider alternative loan options if available."
                }
                LoanVerdict.VERY_EXPENSIVE -> {
                    "Crucial Warning: This is an extremely expensive loan with over 20% extra costs. The heavy burden of upfront charges and high interest rates poses a significant financial risk. Look for other options."
                }
            }
            
            return LoanResult(
                loanAmount = amount,
                interestAmount = interest,
                processingFee = processing,
                otherCharges = others,
                tenureMonths = tenure,
                totalUpfrontCharges = totalUpfrontCharges,
                totalRepayment = totalRepayment,
                totalExtraCost = totalExtraCost,
                interestPercentage = interestPercentage,
                monthlyEmi = monthlyEmi,
                actualAmountReceived = actualAmountReceived,
                totalCostPercentage = totalCostPercentage,
                effectiveCostOnReceived = effectiveCostOnReceived,
                loanScore = score,
                verdict = verdict,
                explanation = explanation
            )
        }
    }
}
