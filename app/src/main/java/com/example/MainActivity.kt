package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextWhite
import com.example.ui.theme.VeryExpensiveRed
import com.example.ui.theme.ExpensiveOrange
import com.example.ui.theme.AverageYellow
import com.example.ui.theme.GoodGreen
import com.example.ui.theme.ExcellentGreen
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.statusBars
                ) { innerPadding ->
                    LoanCalculatorScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Slate900)
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

private val currencyFormatter = DecimalFormat("##,##,##,###.##")

private fun formatCurrency(value: Double): String {
    return "₹${currencyFormatter.format(value)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanCalculatorScreen(
    modifier: Modifier = Modifier,
    viewModel: LoanViewModel = viewModel()
) {
    val inputs = viewModel.inputs.collectAsState().value
    val errors = viewModel.errors.collectAsState().value
    val result = viewModel.result.collectAsState().value

    var showHelpDialog by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = modifier) {
        // High fidelity custom header app bar
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "₹",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 20.sp
                        )
                    }
                    Column {
                        Text(
                            text = "Loan Health",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SlateTextWhite,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Text(
                            text = "Instantly audit charges & EMI",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SlateTextMuted,
                                fontWeight = FontWeight.Normal
                            )
                        )
                    }
                }
            },
            actions = {
                IconButton(onClick = { showHelpDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Analysis Help guide",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Slate900,
                titleContentColor = SlateTextWhite
            )
        )

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Slate700)
        )

        // Responsive grid Layout helper (Columns vs Row)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 720.dp
            val scrollState = rememberScrollState()

            if (isWideScreen) {
                // Side-by-Side layout for tablets/foldables or landscape orientation
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Column: Inputs Form
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(title = "Loan Configurations")
                        
                        LoanInputsForm(
                            inputs = inputs,
                            errors = errors,
                            viewModel = viewModel,
                            onCalculate = {
                                keyboardController?.hide()
                                viewModel.calculate()
                            }
                        )

                        ActionButtonsRow(
                            onReset = {
                                keyboardController?.hide()
                                viewModel.reset()
                            },
                            onCalculate = {
                                keyboardController?.hide()
                                viewModel.calculate()
                            }
                        )
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .background(Slate700)
                    )

                    // Right Column: Result Card / Analysis report
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 4.dp)
                    ) {
                        if (result != null) {
                            SectionHeader(title = "Evaluation Report")
                            Spacer(modifier = Modifier.height(8.dp))
                            LoanResultDashboard(result = result!!)
                        } else {
                            LoanEmptyState()
                        }
                    }
                }
            } else {
                // Vertical Stack layout for mobile phones
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LoanInputsForm(
                        inputs = inputs,
                        errors = errors,
                        viewModel = viewModel,
                        onCalculate = {
                            keyboardController?.hide()
                            viewModel.calculate()
                        }
                    )

                    ActionButtonsRow(
                        onReset = {
                            keyboardController?.hide()
                            viewModel.reset()
                        },
                        onCalculate = {
                            keyboardController?.hide()
                            viewModel.calculate()
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (result != null) {
                        LoanResultDashboard(result = result!!)
                    } else {
                        LoanEmptyState()
                    }
                }
            }
        }
    }

    // Interactive educational Dialog to explain metrics and safety categories
    if (showHelpDialog) {
        Dialog(onDismissRequest = { showHelpDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, Slate700, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Help icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Calculation Rules",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SlateTextWhite
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Slate700)
                    )

                    Text(
                        text = "This calculator acts as an educational cost-audit utility for flat and upfront micro-loans.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SlateTextMuted)
                    )

                    MetricRowHeader(title = "Verdict Health Scale:")
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        VerdictLegendItem(color = LoanVerdict.EXCELLENT.color, range = "Below 5%", label = "Excellent Rate")
                        VerdictLegendItem(color = LoanVerdict.GOOD.color, range = "5% to 10%", label = "Good Rate")
                        VerdictLegendItem(color = LoanVerdict.AVERAGE.color, range = "10% to 15%", label = "Average Cost")
                        VerdictLegendItem(color = LoanVerdict.EXPENSIVE.color, range = "15% to 20%", label = "Expensive Option")
                        VerdictLegendItem(color = LoanVerdict.VERY_EXPENSIVE.color, range = "Above 20%", label = "Very Expensive Option")
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "Total Cost % = (Interest + Fees) / Loan Amount * 100",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Slate900, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = { showHelpDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.align(Alignment.End),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Dismiss", color = Slate900, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        ),
        modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
    )
}

@Composable
fun VerdictLegendItem(color: Color, range: String, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall.copy(
                color = SlateTextWhite,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = range,
            style = MaterialTheme.typography.bodySmall.copy(color = SlateTextMuted)
        )
    }
}

@Composable
fun MetricRowHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.bodySmall.copy(
            color = SlateTextWhite,
            fontWeight = FontWeight.Bold
        )
    )
}

@Composable
fun LoanInputsForm(
    inputs: LoanInputs,
    errors: InputErrors,
    viewModel: LoanViewModel,
    onCalculate: () -> Unit
) {
    val inputModifier = Modifier.fillMaxWidth()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Loan Amount Feld
        OutlinedInputRow(
            value = inputs.loanAmount,
            onValueChange = { viewModel.updateLoanAmount(it) },
            label = "Loan Amount (₹)",
            placeholder = "e.g. 1000",
            errorMessage = errors.loanAmount,
            leadingSymbol = "₹",
            testTag = "loan_amount_input",
            imeAction = ImeAction.Next,
            onAction = {}
        )

        // Interest Amount Feld (Flat Rupee value requested)
        OutlinedInputRow(
            value = inputs.interestAmount,
            onValueChange = { viewModel.updateInterestAmount(it) },
            label = "Interest Amount (₹)",
            placeholder = "e.g. 92",
            errorMessage = errors.interestAmount,
            leadingSymbol = "₹",
            testTag = "interest_amount_input",
            imeAction = ImeAction.Next,
            onAction = {}
        )

        // Processing Fee Feld
        OutlinedInputRow(
            value = inputs.processingFee,
            onValueChange = { viewModel.updateProcessingFee(it) },
            label = "Processing Fee (₹)",
            placeholder = "e.g. 50",
            errorMessage = errors.processingFee,
            leadingSymbol = "₹",
            testTag = "processing_fee_input",
            imeAction = ImeAction.Next,
            onAction = {}
        )

        // Other Charges Feld
        OutlinedInputRow(
            value = inputs.otherCharges,
            onValueChange = { viewModel.updateOtherCharges(it) },
            label = "Other Charges (₹)",
            placeholder = "e.g. 27",
            errorMessage = errors.otherCharges,
            leadingSymbol = "₹",
            testTag = "other_charges_input",
            imeAction = ImeAction.Next,
            onAction = {}
        )

        // Loan Tenure Feld
        OutlinedInputRow(
            value = inputs.loanTenure,
            onValueChange = { viewModel.updateLoanTenure(it) },
            label = "Loan Tenure (Months)",
            placeholder = "e.g. 4",
            errorMessage = errors.loanTenure,
            leadingSymbol = "󰔛", // custom months icon fallback
            isNumericNoDecimal = true,
            testTag = "loan_tenure_input",
            imeAction = ImeAction.Done,
            onAction = onCalculate
        )
    }
}

@Composable
fun OutlinedInputRow(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    errorMessage: String? = null,
    leadingSymbol: String = "₹",
    isNumericNoDecimal: Boolean = false,
    testTag: String,
    imeAction: ImeAction,
    onAction: () -> Unit
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
            placeholder = { Text(placeholder, color = SlateTextMuted) },
            leadingIcon = {
                Text(
                    text = leadingSymbol,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                )
            },
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear field values",
                            tint = SlateTextMuted
                        )
                    }
                }
            },
            isError = errorMessage != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isNumericNoDecimal) KeyboardType.Number else KeyboardType.Decimal,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onAction() },
                onNext = { onAction() }
            ),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Slate800,
                unfocusedContainerColor = Slate800,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Slate700,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = SlateTextWhite,
                focusedTextColor = SlateTextWhite,
                unfocusedTextColor = SlateTextWhite,
                errorLabelColor = VeryExpensiveRed,
                errorBorderColor = VeryExpensiveRed,
                errorSupportingTextColor = VeryExpensiveRed
            ),
            shape = RoundedCornerShape(12.dp)
        )
        
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (errorMessage != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Validation Warning",
                        tint = VeryExpensiveRed,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.labelSmall.copy(color = VeryExpensiveRed)
                    )
                }
            }
        }
    }
}

@Composable
fun ActionButtonsRow(
    onReset: () -> Unit,
    onCalculate: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onReset,
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .testTag("reset_button"),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = SlateTextWhite
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset Calculations Icon",
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "Reset",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Button(
            onClick = onCalculate,
            modifier = Modifier
                .weight(1.5f)
                .height(50.dp)
                .testTag("calculate_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Slate900
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "Calculate",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun LoanEmptyState() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Slate800),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 30.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Slate900),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "󰓗", // currency wallet glyph symbol
                    fontSize = 32.sp,
                    color = SlateTextMuted
                )
            }
            Text(
                text = "No Loan Computed",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SlateTextWhite
                )
            )
            Text(
                text = "Enter valid amount, interest, charges and tenure above to generate a complete evaluation report offline.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SlateTextMuted,
                    lineHeight = 18.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LoanResultDashboard(result: LoanResult) {
    val verdictColorAnimated by animateColorAsState(
        targetValue = result.verdict.color,
        animationSpec = tween(durationMillis = 600)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Core Score & Main Stats Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate800),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, verdictColorAnimated.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
              ) {
                // Circular scoring gauge
                ScoreCircularGauge(
                    score = result.loanScore,
                    color = verdictColorAnimated
                )

                // Large Health Verdict pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(verdictColorAnimated.copy(alpha = 0.15f))
                        .border(1.dp, verdictColorAnimated, RoundedCornerShape(30.dp))
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = result.verdict.displayName,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = verdictColorAnimated,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                // Summary stats divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Slate700)
                )

                // Detailed metrics grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        MetricBlock(
                            title = "Amount Received",
                            value = formatCurrency(result.actualAmountReceived),
                            description = "In hand after upfront fees",
                            modifier = Modifier.weight(1f)
                        )
                        Box(modifier = Modifier.width(1.dp).height(44.dp).background(Slate700).align(Alignment.CenterVertically))
                        MetricBlock(
                            title = "Total Repayment",
                            value = formatCurrency(result.totalRepayment),
                            description = "Principal + interest fees",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Slate750Color())
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        MetricBlock(
                            title = "Monthly EMI",
                            value = formatCurrency(result.monthlyEmi),
                            description = "Equal monthly payments",
                            modifier = Modifier.weight(1f),
                            valueColor = MaterialTheme.colorScheme.secondary
                        )
                        Box(modifier = Modifier.width(1.dp).height(44.dp).background(Slate700).align(Alignment.CenterVertically))
                        MetricBlock(
                            title = "Loan Duration",
                            value = "${result.tenureMonths} Months",
                            description = "Total tenure duration",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Educational Breakdown details Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate800),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "COST BREAKDOWN DETAILS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SlateTextMuted,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Slate700)
                )

                BreakdownRow(
                    label = "Requested Loan Principal",
                    value = formatCurrency(result.loanAmount),
                    detail = "100%"
                )
                BreakdownRow(
                    label = "Interest Charges Paid",
                    value = formatCurrency(result.interestAmount),
                    detail = String.format("%.1f%%", result.interestPercentage)
                )
                BreakdownRow(
                    label = "Processing Fee",
                    value = formatCurrency(result.processingFee),
                    detail = "Upfront"
                )
                BreakdownRow(
                    label = "Other Extra Charges",
                    value = formatCurrency(result.otherCharges),
                    detail = "Upfront"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Slate700)
                )

                BreakdownRow(
                    label = "Total Extra Cost (Sum of all charges)",
                    value = formatCurrency(result.totalExtraCost),
                    detail = String.format("%.1f%% of Principal", result.totalCostPercentage),
                    highlightColor = verdictColorAnimated
                )

                BreakdownRow(
                    label = "Effective Cost % (on Cash Handed)",
                    value = String.format("%.2f%%", result.effectiveCostOnReceived),
                    detail = "Real burden weight",
                    highlightColor = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        // Explanatory Assessment Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = verdictColorAnimated.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, verdictColorAnimated.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(verdictColorAnimated.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Verdict analysis icon",
                        tint = verdictColorAnimated,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Why the loan is graded this way:",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SlateTextWhite
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.explanation,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SlateTextWhite.copy(alpha = 0.9f),
                            lineHeight = 18.sp
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "• Total extra amount paid: ${formatCurrency(result.totalExtraCost)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = SlateTextWhite, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "• Effective cost percentage: ${String.format("%.2f%%", result.totalCostPercentage)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = SlateTextWhite, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun Slate750Color() = Color(0xFF263249)

@Composable
fun MetricBlock(
    title: String,
    value: String,
    description: String,
    modifier: Modifier = Modifier,
    valueColor: Color = SlateTextWhite
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(color = SlateTextMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = valueColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall.copy(
                color = SlateTextMuted,
                fontSize = 10.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun BreakdownRow(
    label: String,
    value: String,
    detail: String,
    highlightColor: Color = SlateTextWhite
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(color = SlateTextWhite)
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall.copy(color = SlateTextMuted, fontSize = 10.sp)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                color = highlightColor
            )
        )
    }
}

@Composable
fun ScoreCircularGauge(score: Int, color: Color, modifier: Modifier = Modifier) {
    val animatedScore = animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "scoreAnimation"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(130.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val canvasSize = size
            val center = Offset(canvasSize.width / 2, canvasSize.height / 2)
            val radius = (canvasSize.width - strokeWidth) / 2

            // Draw dark background track
            drawCircle(
                color = color.copy(alpha = 0.15f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            // Draw active arc sweep
            val sweepAngle = (animatedScore.value / 100f) * 360f
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${score}/100",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
            )
            Text(
                text = "Loan Score",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = SlateTextMuted,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
