package com.nurshield.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nurshield.app.R

/**
 * الخطوط لازم تتحمّل يدوي من Google Fonts وتتحط في res/font/ باسم lowercase_with_underscores:
 *   https://fonts.google.com/specimen/Tajawal  -> tajawal_bold.ttf, tajawal_black.ttf
 *   https://fonts.google.com/specimen/Cairo    -> cairo_regular.ttf, cairo_medium.ttf
 *
 * (تعمّدنا نستخدم ملفات محلية بدل Downloadable Fonts API عشان منعتمدش على
 * شهادات Google Play Services اللي لازم تتنسخ حرفياً وأي غلطة فيها بتبوّظ
 * الخط بصمت من غير أي error واضح.)
 */
val TajawalFamily = FontFamily(
    Font(R.font.tajawal_bold, FontWeight.Bold),
    Font(R.font.tajawal_black, FontWeight.Black)
)

val CairoFamily = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium)
)

val NurTypography = Typography(
    headlineLarge = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Black, fontSize = 26.sp),
    headlineMedium = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Normal, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelSmall = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)
