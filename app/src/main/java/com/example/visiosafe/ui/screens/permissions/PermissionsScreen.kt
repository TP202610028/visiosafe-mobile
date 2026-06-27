package com.example.visiosafe.ui.screens.permissions

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.compose.foundation.border
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Notifications
import androidx.navigation.compose.rememberNavController

@Composable
fun PermissionsScreen(
    onContinue: () -> Unit
){
    var cameraGranted by remember {
        mutableStateOf(false)
    }
    var notificationsGranted by remember {
        mutableStateOf(false)
    }
    val cameraLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ){ granted ->
            cameraGranted = granted
        }
    val notificationLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ){ granted ->
            notificationsGranted = granted
        }

    Box(
        modifier=Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors=listOf(
                        Color(0xFF010B1F),
                        Color.Black
                    )
                )
            )
            .safeDrawingPadding()
    ){
        Column(
            modifier=Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement=
                Arrangement.SpaceBetween
        ){
            Column{
                Text(
                    "PERMISOS REQUERIDOS",
                    color=Color.Cyan,
                    fontWeight=FontWeight.Bold
                )

                Spacer(
                    Modifier.height(12.dp)
                )

                Text(
                    "Acceso necesario",
                    fontSize=28.sp,
                    color=Color.White,
                    fontWeight=FontWeight.Bold
                )

                Spacer(
                    Modifier.height(12.dp)
                )

                Text(
                    "VisioSafe necesita permisos para funcionar. No almacenamos fotos ni videos.",
                    color=Color.Gray
                )

                Spacer(
                    Modifier.height(25.dp)
                )

                PermissionCard(
                    title="Cámara frontal",
                    description="Necesaria para detectar tu rostro y analizar tu estado de conducción.",
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFF00C8FF),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .background(
                                    Color(0xFF00C8FF).copy(alpha = 0.08f),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ){
                            Icon(
                                imageVector =
                                    Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                tint = Color(0xFF00C8FF),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    granted=cameraGranted
                ){
                    cameraLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                }

                Spacer(
                    Modifier.height(25.dp)
                )

                PermissionCard(
                    title="Notificaciones",
                    description="Para alertas incluso en segundo plano.",
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFF00E676),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .background(
                                    Color(0xFF00E676).copy(alpha = 0.08f),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ){
                            Icon(
                                imageVector =
                                    Icons.Outlined.Notifications,
                                contentDescription = null,
                                tint = Color(0xFF00E676),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    granted=notificationsGranted
                ){
                    if(
                        Build.VERSION.SDK_INT>=33
                    ){
                        notificationLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }else{

                        notificationsGranted=true
                    }
                }
            }

            Button(
                modifier=Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                enabled= cameraGranted,
                shape= RoundedCornerShape(20.dp),
                colors= ButtonDefaults.buttonColors(
                    containerColor= Color(0xFF00C8FF)
                ),
                onClick = {
                    onContinue()
                }
            ){
                Text(
                    "Continuar",
                    fontWeight=FontWeight.Bold
                )
            }
        }
    }

}

@Composable
fun PermissionCard(
    title:String,
    description:String,
    granted:Boolean,
    icon: @Composable () -> Unit,
    onClick:()->Unit
){
    Card(
        modifier=Modifier.fillMaxWidth(),
        colors=
            CardDefaults.cardColors(
                containerColor=
                    Color(0xFF07152E)
            )
    ){
        Column(
            modifier=Modifier.padding(20.dp)
        ){
            Row{
                icon()
                Spacer(
                    Modifier.width(16.dp)
                )
                Column{
                    Text(
                        title,
                        color=Color.White,
                        fontWeight=FontWeight.Bold
                    )
                    Spacer(
                        Modifier.height(8.dp)
                    )
                    Text(
                        description,
                        color=Color.Gray
                    )
                }
            }

            Spacer(
                Modifier.height(18.dp)
            )

            Button(
                modifier=Modifier.fillMaxWidth(),
                onClick=onClick,
                colors=
                    ButtonDefaults.buttonColors(
                        containerColor=
                            if(granted)
                                Color(0xFF12492D)
                            else
                                Color(0xFF063B50),
                        contentColor=
                            if(granted)
                                Color(0xFF00E676)
                            else
                                Color(0xFF00C8FF),
                    ),
            ){
                Icon(
                    imageVector =
                        if(granted)
                            Icons.Default.CheckCircle
                        else
                            Icons.Default.Cancel,
                    tint=
                        if(granted)
                            Color(0xFF00E676)
                        else
                            Color(0xFF00C8FF),
                    contentDescription = null,
                    modifier=Modifier.size(16.dp)
                )
                Spacer(
                    Modifier.width(8.dp)
                )

                Text(
                    if(granted)
                        "Permiso concedido"
                    else
                        "Conceder permiso"
                )

            }

        }

    }
}