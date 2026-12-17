package com.fatima.fitcheck.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.ui.components.GlowBackground
import com.fatima.fitcheck.ui.theme.DarkInk
import com.fatima.fitcheck.ui.theme.FitCheckTheme

data class Question(val label: String, val title: String, val options: List<String>)

val onboardingQuestions = listOf(
    Question(
        "Gender", "What is your gender?",
        listOf("Female", "Male", "Non-binary", "Rather Not Say")
    ),
    Question(
        "Age group", "What is your age group?",
        listOf("Under 18", "18 - 24", "25 - 34", "35+")
    ),
    Question(
        "Style", "What is your style?",
        listOf("Casual", "Formal", "Street", "Ethnic")
    )
)



@Composable
fun OnboardingFlow(
    onFinish: (Map<Int, String>) -> Unit = {},
    onExit: () -> Unit = {}
) {
    var step by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateMapOf<Int, String>() }
    val question = onboardingQuestions[step]

    val goNext = {
        if (step < onboardingQuestions.lastIndex) step++
        else onFinish(answers.toMap())
    }

    QuestionScreen(
        title = question.title,
        options = question.options,
        step = step + 1,
        totalSteps = onboardingQuestions.size,
        selected = answers[step],
        onSelect = {
            answers[step] = it
            goNext()
        },
        onBack = { if (step > 0) step-- else onExit() },
        onSkip = { goNext() }
    )
}

@Composable
fun QuestionScreen(
    title: String,
    options: List<String>,
    step: Int,
    totalSteps: Int,
    selected: String?,
    onSelect: (String) -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    GlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = DarkInk)
                }
                TextButton(onClick = onSkip) {
                    Text("Skip", color = DarkInk.copy(alpha = 0.6f), fontSize = 16.sp)
                }
            }

            LinearProgressIndicator(
                progress = { step / totalSteps.toFloat() },
                color = DarkInk,
                trackColor = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DarkInk
            )

            Spacer(Modifier.height(24.dp))

            options.forEach { option ->
                OptionRow(
                    label = option,
                    isSelected = option == selected,
                    onClick = { onSelect(option) }
                )
            }
        }
    }
}

@Composable
private fun OptionRow(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 20.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 17.sp,
            color = DarkInk,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        if (isSelected) {
            Icon(Icons.Filled.Check, "Selected", tint = DarkInk)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun OnboardingFlowPreview() {
    FitCheckTheme { OnboardingFlow() }
}