package com.example.paraules.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paraules.data.MAX_SELECTED_WORDS
import com.example.paraules.data.WordCategory
import com.example.paraules.data.loadCategories
import com.example.paraules.ui.theme.AccessibilityFont
import com.example.paraules.ui.theme.ActionCoral
import com.example.paraules.ui.theme.ActionGreen
import com.example.paraules.ui.theme.Leaf
import com.example.paraules.ui.theme.PanelGreen
import com.example.paraules.ui.theme.ParaulesTheme
import com.example.paraules.ui.theme.ScreenBackground
import com.example.paraules.ui.theme.TitleGreen
import kotlinx.coroutines.launch

@Composable
fun ParaulesApp() {
    val context = LocalContext.current
    val categories = remember { loadCategories(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var openCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedWords by rememberSaveable { mutableStateOf(emptyList<String>()) }

    Scaffold(
        containerColor = ScreenBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { contentPadding ->
        MobileCommunicationLayout(
            categories = categories,
            openCategory = openCategory,
            selectedWords = selectedWords,
            onOpenCategory = { openCategory = it },
            onBackToCategories = { openCategory = null },
            onToggleWord = { word ->
                when {
                    word in selectedWords -> selectedWords = selectedWords - word
                    selectedWords.size < MAX_SELECTED_WORDS -> selectedWords = selectedWords + word
                    else -> scope.launch {
                        snackbarHostState.showSnackbar("Pots seleccionar un màxim de $MAX_SELECTED_WORDS paraules.")
                    }
                }
            },
            onClear = {
                selectedWords = emptyList()
                openCategory = null
            },
            modifier = Modifier.fillMaxSize().padding(contentPadding)
        )
    }
}

@Composable
private fun MobileCommunicationLayout(
    categories: List<WordCategory>,
    openCategory: String?,
    selectedWords: List<String>,
    onOpenCategory: (String) -> Unit,
    onBackToCategories: () -> Unit,
    onToggleWord: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LeftSelectionPanel(
                categories = categories,
                openCategory = openCategory,
                selectedWords = selectedWords,
                onOpenCategory = onOpenCategory,
                onBackToCategories = onBackToCategories,
                onToggleWord = onToggleWord,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            SelectedWordsPanel(
                selectedWords = selectedWords,
                onClear = onClear,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun LeftSelectionPanel(
    categories: List<WordCategory>,
    openCategory: String?,
    selectedWords: List<String>,
    onOpenCategory: (String) -> Unit,
    onBackToCategories: () -> Unit,
    onToggleWord: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PanelGreen,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            if (openCategory == null) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories, key = { it.name }) { category ->
                        Button(
                            onClick = { onOpenCategory(category.name) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Leaf
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = category.name,
                                modifier = Modifier.fillMaxWidth(),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = AccessibilityFont,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                val category = categories.firstOrNull { it.name == openCategory }
                val words = category?.words.orEmpty()
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(words, key = { it }) { word ->
                        val isSelected = word in selectedWords
                        Button(
                            onClick = { onToggleWord(word) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) ActionGreen else Color.White,
                                contentColor = if (isSelected) Color.White else Leaf
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = word,
                                modifier = Modifier.fillMaxWidth(),
                                fontSize = 17.sp,
                                fontFamily = AccessibilityFont,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onBackToCategories,
                        modifier = Modifier.size(52.dp).semantics {
                            contentDescription = "Torna a les categories"
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Leaf
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("←", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedWordsPanel(
    selectedWords: List<String>,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = PanelGreen,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            if (selectedWords.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Les paraules seleccionades apareixeran aquí",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = TitleGreen,
                        fontSize = 16.sp,
                        fontFamily = AccessibilityFont
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedWords, key = { it }) { word ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = word,
                                    color = Leaf,
                                    fontSize = 18.sp,
                                    fontFamily = AccessibilityFont,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onClear,
                    enabled = selectedWords.isNotEmpty(),
                    modifier = Modifier.size(52.dp).semantics {
                        contentDescription = "Neteja la selecció"
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ActionCoral,
                        contentColor = Color.White,
                        disabledContainerColor = ActionCoral.copy(alpha = 0.45f),
                        disabledContentColor = Color.White.copy(alpha = 0.75f)
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    TrashIcon(tint = Color.White)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${selectedWords.size}/$MAX_SELECTED_WORDS",
                    color = TitleGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = AccessibilityFont
                )
            }
        }
    }
}

@Composable
private fun TrashIcon(tint: Color) {
    Canvas(Modifier.size(26.dp)) {
        val strokeWidth = 2.dp.toPx()
        val left = size.width * 0.25f
        val right = size.width * 0.75f
        val top = size.height * 0.30f
        val bottom = size.height * 0.84f
        drawLine(tint, Offset(left, top), Offset(right, top), strokeWidth, cap = StrokeCap.Round)
        drawLine(
            tint,
            Offset(size.width * 0.40f, size.height * 0.18f),
            Offset(size.width * 0.60f, size.height * 0.18f),
            strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(tint, Offset(left + strokeWidth, top), Offset(left + strokeWidth * 1.8f, bottom), strokeWidth)
        drawLine(tint, Offset(right - strokeWidth, top), Offset(right - strokeWidth * 1.8f, bottom), strokeWidth)
        drawLine(
            tint,
            Offset(left + strokeWidth * 1.8f, bottom),
            Offset(right - strokeWidth * 1.8f, bottom),
            strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

private val PreviewCategories = listOf(
    WordCategory("Casa i objectes", listOf("taula", "cadira", "porta", "llibre")),
    WordCategory("Menjar i beure", listOf("aigua", "poma", "pa", "llet")),
    WordCategory("Persones i família", listOf("mare", "pare", "amic", "metge")),
    WordCategory("Sentiments i emocions", listOf("content", "trist", "tranquil", "cansat"))
)

@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
private fun CategoriesScreenPreview() {
    ParaulesTheme {
        MobileCommunicationLayout(
            categories = PreviewCategories,
            openCategory = null,
            selectedWords = emptyList(),
            onOpenCategory = {},
            onBackToCategories = {},
            onToggleWord = {},
            onClear = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
private fun WordsScreenPreview() {
    ParaulesTheme {
        MobileCommunicationLayout(
            categories = PreviewCategories,
            openCategory = "Menjar i beure",
            selectedWords = listOf("vull", "aigua"),
            onOpenCategory = {},
            onBackToCategories = {},
            onToggleWord = {},
            onClear = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
private fun SelectedWordsScreenPreview() {
    ParaulesTheme {
        MobileCommunicationLayout(
            categories = PreviewCategories,
            openCategory = null,
            selectedWords = listOf("vull", "beure", "aigua", "ara"),
            onOpenCategory = {},
            onBackToCategories = {},
            onToggleWord = {},
            onClear = {}
        )
    }
}

