package com.example.uni_find.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uni_find.ui.theme.BrandCoral
import com.example.uni_find.ui.theme.BrandDarkBlue
import com.example.uni_find.ui.theme.BrandGreenAccent
import com.example.uni_find.ui.theme.BrandOrange
import com.example.uni_find.ui.theme.BrandYellowAccent
import com.example.uni_find.ui.theme.CardSurfaceColor

@Composable
fun StartUpScreen(onSignUp: () -> Unit, onLogIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BrandOrange, BrandCoral))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome to", fontSize = 20.sp, color = BrandDarkBlue, fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(12.dp))

        Surface(color = BrandDarkBlue, shape = RoundedCornerShape(16.dp)) {
            Text(
                text = "Uni Find",
                color = BrandYellowAccent,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 36.dp, vertical = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(100.dp))

        Button(
            onClick = onSignUp,
            colors = ButtonDefaults.buttonColors(containerColor = CardSurfaceColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(50.dp)
        ) {
            Text("Sign Up", color = BrandDarkBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Already have an Account?", color = BrandDarkBlue, fontSize = 14.sp)

        TextButton(onClick = onLogIn) {
            Text("Log In", color = BrandGreenAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}