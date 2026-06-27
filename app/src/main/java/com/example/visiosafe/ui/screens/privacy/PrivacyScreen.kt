package com.example.visiosafe.ui.screens.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrivacyScreen(
    onContinue: () -> Unit
){
    var accepted by remember {
        mutableStateOf(false)
    }
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF010B1F),
                        Color.Black
                    )
                )
            )
            .safeDrawingPadding()
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ){

            Row(
                verticalAlignment = Alignment.CenterVertically
            ){

                Icon(
                    Icons.Outlined.Description,
                    null,
                    tint=Color(0xFF00C8FF)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    "Política de Privacidad",
                    color=Color.White,
                    fontWeight=FontWeight.Bold,
                    fontSize=28.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            Card(
                modifier=Modifier
                    .weight(1f),
                colors=CardDefaults.cardColors(
                    containerColor=
                        Color(0xFF09162F)
                ),
                shape=RoundedCornerShape(24.dp)
            ){

                Column(
                    modifier=Modifier
                        .padding(18.dp)
                        .verticalScroll(
                            rememberScrollState()
                        ),
                ){
                    PrivacySection(
                        "1. Datos que NO recopilamos",
                        "VisioSafe NO almacena fotografías, videos, grabaciones de voz ni imágenes faciales. Todo el procesamiento ocurre exclusivamente en tu dispositivo."
                    )
                    PrivacySection(
                        "2. Procesamiento local",
                        "Los algoritmos de detección de fatiga y distracción se ejecutan completamente on-device usando modelos de inteligencia artificial locales. No se realizan conexiones a servidores externos."
                    )
                    PrivacySection(
                        "3. Datos de sesión",
                        "Se almacena localmente en tu dispositivo: duración del turno, cantidad de alertas emitidas y puntuación de seguridad. Estos datos no se comparten con terceros."
                    )
                    PrivacySection(
                        "4. Sin internet requerido",
                        "La aplicación funciona completamente offline. No requiere conexión a internet para ninguna funcionalidad principal."
                    )
                    PrivacySection(
                        "5. Tus derechos",
                        "Puedes eliminar todos los datos almacenados en cualquier momento desde Configuración -> Borrar historial- Al desinstalar la aplicación, todos los datos son eliminados automáticamente."
                    )
                    PrivacySection(
                        "6. Seguridad",
                        "Los datos de sesión se almacenan de forma encriptada en el almacenamiento local del dispositivo, accesible únicamente por VisioSafe."
                    )
                    PrivacySection(
                        "7. Menores de edad",
                        "VisioSafe está destinada exclusivamente a conductores profesionales mayores de 18 años."
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                verticalAlignment=Alignment.CenterVertically
            ){
                Checkbox(
                    checked=accepted,
                    onCheckedChange={
                        accepted=it
                    }
                )
                Text(
                    "He leído y acepto la Política de Privacidad",
                    color=Color.White,
                    fontSize=14.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                enabled=accepted,
                modifier=Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape=RoundedCornerShape(18.dp),
                colors=ButtonDefaults.buttonColors(
                    containerColor=
                        Color(0xFF00C8FF),

                    contentColor=
                        Color.Black
                ),
                onClick={
                    onContinue()
                }
            ){
                Text(
                    "Acepto y continúo",
                    fontWeight=FontWeight.Bold,
                    fontSize=16.sp
                )
            }
        }
    }
}

@Composable
fun PrivacySection(
    title:String,
    body:String
){
    Column{
        Text(
            title,
            color=Color.White,
            fontWeight=FontWeight.Bold,
            fontSize=16.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            body,
            color=Color.Gray,
            lineHeight=16.sp,
            fontSize=12.sp
        )

        Spacer(Modifier.height(20.dp))
    }
}