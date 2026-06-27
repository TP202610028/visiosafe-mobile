package com.example.visiosafe.ui.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.ArrowForwardIos

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit
){
    var currentPage by remember {
        mutableStateOf(0)
    }
    val slide = slides[currentPage]
    Box(
        modifier=Modifier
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
            modifier=Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement=Arrangement.SpaceBetween
        ){
            Column{
                Spacer(Modifier.height(30.dp))
                Box(
                    modifier=Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .border(
                            width = 1.dp,
                            color = slide.color,
                            shape = RoundedCornerShape(30.dp)
                        )
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF07192B),
                                    Color.Black
                                )
                            ),
                            RoundedCornerShape(30.dp)
                        ),
                    contentAlignment=Alignment.Center
                ){
                    Icon(
                        slide.icon,
                        contentDescription=null,
                        tint=slide.color,
                        modifier=Modifier.size(90.dp)
                    )
                }

                Spacer(Modifier.height(30.dp))

                Text(
                    slide.titleSmall,
                    color=slide.color,
                    fontSize=12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    slide.title,
                    color=Color.White,
                    fontSize=28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(15.dp))

                Text(
                    slide.description,
                    color=Color.Gray,
                    fontSize=18.sp
                )

                Spacer(Modifier.height(25.dp))

                Surface(
                    shape=RoundedCornerShape(30.dp),
                    color=slide.color.copy(.15f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = slide.color
                    )
                ){

                    Text(
                        slide.badge,
                        color=slide.color,
                        fontSize=14.sp,
                        modifier=Modifier.padding(
                            horizontal=16.dp,
                            vertical=12.dp
                        )
                    )

                }

            }

            Column{
                Row(
                    horizontalArrangement=Arrangement.Center,
                    modifier=Modifier.fillMaxWidth()
                ){

                    repeat(3){

                        Box(
                            modifier=Modifier
                                .padding(5.dp)
                                .size(
                                    10.dp
                                )
                                .background(
                                    if(it==currentPage)
                                        Color.Cyan
                                    else
                                        Color.DarkGray,

                                    CircleShape
                                )
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))

                Button(
                    modifier=Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = slide.color,
                        contentColor = Color.Black
                    ),
                    onClick={
                        if(currentPage<2)
                            currentPage++
                        else
                            onFinish()
                    }
                ){
                    Text(
                        if(currentPage==2)
                            "Comenzar"
                        else
                            "Siguiente"
                    )
                    Spacer(Modifier.width(10.dp))
                    Icon(
                        Icons.Default.ArrowForwardIos,
                        contentDescription = null,
                        modifier=Modifier.size(16.dp)
                    )
                }

            }

        }

    }

}