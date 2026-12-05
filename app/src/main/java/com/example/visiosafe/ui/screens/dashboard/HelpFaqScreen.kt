package com.example.visiosafe.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class FaqItem(
    val question: String,
    val answer: String
)

@Composable
fun HelpFaqScreen(
    onBack: () -> Unit
) {
    val faqItems = listOf(
        FaqItem(
            question = "¿VisioSafe necesita internet para funcionar?",
            answer = "No para el monitoreo principal. La detección de fatiga, distracción y alertas se procesa localmente en el dispositivo. El historial actual también se guarda en el teléfono."
        ),
        FaqItem(
            question = "¿La app guarda fotos o videos de mi rostro?",
            answer = "No. VisioSafe analiza los puntos faciales necesarios para el monitoreo, pero no guarda fotos ni videos del rostro. Solo registra métricas y eventos del turno, como alertas de fatiga o distracción."
        ),
        FaqItem(
            question = "¿Cómo debo posicionar el teléfono?",
            answer = "Instale el teléfono en su soporte definitivo antes de calibrar. La cámara debe poder ver claramente el rostro, ambos ojos y la boca, sin bloquear la visión de la vía."
        ),
        FaqItem(
            question = "¿Qué significa el indicador EAR?",
            answer = "EAR significa Eye Aspect Ratio. Es una medida de apertura relativa de los ojos. Cuando disminuye durante un periodo prolongado, puede indicar cierre ocular asociado a fatiga."
        ),
        FaqItem(
            question = "¿Qué significa el indicador MAR?",
            answer = "MAR significa Mouth Aspect Ratio. Es una medida de apertura relativa de la boca. Un incremento sostenido puede ayudar a detectar un posible bostezo."
        ),
        FaqItem(
            question = "¿Por qué la app no detecta mi rostro?",
            answer = "Revise la iluminación, confirme que la cámara tenga permiso, limpie el lente y asegúrese de que el soporte no oculte ojos o boca. Si cambió la posición del teléfono, recalibre desde Configuración."
        ),
        FaqItem(
            question = "¿Puedo usar VisioSafe de noche?",
            answer = "Sí, siempre que exista iluminación suficiente para que la cámara frontal detecte claramente el rostro. En condiciones muy oscuras, el seguimiento puede disminuir."
        ),
        FaqItem(
            question = "¿Cuánta batería consume?",
            answer = "El procesamiento de visión computacional consume energía. Para turnos largos, se recomienda conectar el teléfono al cargador del vehículo y evitar el sobrecalentamiento."
        )
    )

    var expandedIndex by rememberSaveable {
        mutableIntStateOf(-1)
    }

    Scaffold(
        containerColor = Color(0xFF070B14),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        horizontal = 18.dp,
                        vertical = 14.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }

                Spacer(Modifier.width(6.dp))

                Text(
                    text = "Ayuda y FAQ",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A0E18),
                            Color(0xFF060912)
                        )
                    )
                )
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                )
        ) {
            faqItems.forEachIndexed { index, item ->
                FaqCard(
                    item = item,
                    expanded = expandedIndex == index,
                    onClick = {
                        expandedIndex =
                            if (expandedIndex == index) -1 else index
                    }
                )

                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = Color(0xFF00C8FF).copy(alpha = 0.22f),
                        shape = RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF08202A)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "¿Necesitas más ayuda?",
                        color = Color(0xFF00C8FF),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "El soporte directo estará disponible próximamente.",
                        color = Color(0xFF7F8AA8),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FaqCard(
    item: FaqItem,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val accentColor =
        if (expanded) Color(0xFF00C8FF)
        else Color(0xFF253557)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = accentColor.copy(
                    alpha = if (expanded) 0.55f else 0.7f
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.question,
                    color = if (expanded) {
                        Color(0xFF00C8FF)
                    } else {
                        Color.White
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(12.dp))

                Icon(
                    imageVector =
                        if (expanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                    contentDescription = null,
                    tint = if (expanded) {
                        Color(0xFF00C8FF)
                    } else {
                        Color(0xFF7F8AA8)
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded
            ) {
                Column {
                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(
                        color = Color(0xFF253557)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = item.answer,
                        color = Color(0xFFB6BDD2),
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}