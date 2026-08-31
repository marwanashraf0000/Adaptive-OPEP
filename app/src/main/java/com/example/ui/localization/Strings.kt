package com.example.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage {
    ENGLISH,
    ARABIC
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

object AppStrings {
    fun appTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "AEROPIK"
        AppLanguage.ARABIC -> "إيروبيك (AEROPIK)"
    }

    fun appSubtitle(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Intelligent Respiratory Monitoring Platform"
        AppLanguage.ARABIC -> "منصة المراقبة التنفسية الذكية"
    }

    fun userMode(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "User Mode"
        AppLanguage.ARABIC -> "وضع المستخدم"
    }

    fun researcherMode(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Researcher Mode"
        AppLanguage.ARABIC -> "وضع البحث والتطوير"
    }

    fun expiratoryPressure(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Expiratory Pressure"
        AppLanguage.ARABIC -> "ضغط الزفير"
    }

    fun estimatedFlow(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Estimated Flow"
        AppLanguage.ARABIC -> "تدفق الهواء المُقدّر"
    }

    fun valvePosition(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Valve Position"
        AppLanguage.ARABIC -> "موضع الصمام"
    }

    fun adaptationTime(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Adaptation Time"
        AppLanguage.ARABIC -> "زمن التكيف"
    }

    fun oscillationFrequency(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Oscillation Frequency"
        AppLanguage.ARABIC -> "تردد التذبذب"
    }

    fun oscillationAmplitude(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Oscillation Amplitude"
        AppLanguage.ARABIC -> "سعة التذبذب"
    }

    fun oscillationStability(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Oscillation Stability"
        AppLanguage.ARABIC -> "استقرار التذبذب"
    }

    fun respiratoryMuscleTraining(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Respiratory Muscle Training"
        AppLanguage.ARABIC -> "تدريب عضلات التنفس"
    }

    fun fixedResistance(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Fixed Resistance"
        AppLanguage.ARABIC -> "مقاومة ثابتة"
    }

    fun adaptiveResistance(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Adaptive Resistance"
        AppLanguage.ARABIC -> "مقاومة متكيفة"
    }

    fun belowTarget(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "BELOW TARGET"
        AppLanguage.ARABIC -> "أقل من الهدف"
    }

    fun withinTarget(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "WITHIN TARGET RANGE"
        AppLanguage.ARABIC -> "ضمن النطاق المستهدف"
    }

    fun aboveTarget(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "ABOVE TARGET"
        AppLanguage.ARABIC -> "أعلى من الهدف"
    }

    fun startSession(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Start Session"
        AppLanguage.ARABIC -> "بدء الجلسة"
    }

    fun pauseSession(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Pause"
        AppLanguage.ARABIC -> "إيقاف مؤقت"
    }

    fun stopSession(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Stop & Save"
        AppLanguage.ARABIC -> "إنهاء وحفظ"
    }

    fun breathCount(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Breath Count"
        AppLanguage.ARABIC -> "عدد الأنفاس"
    }

    fun expiratoryVolume(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Expiratory Volume"
        AppLanguage.ARABIC -> "حجم الزفير"
    }

    fun battery(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Battery"
        AppLanguage.ARABIC -> "البطارية"
    }

    fun deviceStatus(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Device Connected"
        AppLanguage.ARABIC -> "الجهاز متصل"
    }

    fun navHome(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Dashboard"
        AppLanguage.ARABIC -> "الرئيسية"
    }

    fun navLive(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Live OPEP"
        AppLanguage.ARABIC -> "الجلسة المباشرة"
    }

    fun navAnalysis(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Breaths"
        AppLanguage.ARABIC -> "تحليل الأنفاس"
    }

    fun navCad(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "3D CAD"
        AppLanguage.ARABIC -> "المجسم الهندسي"
    }

    fun navResearch(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Research"
        AppLanguage.ARABIC -> "الأبحاث والمقارنات"
    }

    fun navRmt(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Training"
        AppLanguage.ARABIC -> "تمارين التنفس"
    }

    fun medicalDisclaimerTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Experimental & Safety Notice"
        AppLanguage.ARABIC -> "إشعار الأمان والأبحاث التجريبية"
    }

    fun medicalDisclaimerText(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "This application is designed for respiratory monitoring, research, visualization, education, and adherence support. It does not provide medical diagnosis or individualized treatment recommendations and does not replace advice from a qualified healthcare professional. Experimental target ranges and device parameters are research or clinician-defined parameters and are not automatically medical prescriptions."
        AppLanguage.ARABIC -> "هذا التطبيق مصمم لأغراض المراقبة التنفسية، والأبحاث الهندسية، والتصور البياني، والتعليم، ومتابعة الالتزام. لا يقدم التطبيق تشخيصاً طبياً أو توصيات علاجية فردية، ولا يحل بأي شكل محل استشارة الطبيب المختص. النطاقات المستهدفة وإعدادات الجهاز هي معايير بحثية أو يحددها الطبيب وليست وصفات طبية تلقائية."
    }

    fun consentButton(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "I Understand & Consent"
        AppLanguage.ARABIC -> "أوافق وأتعهد بالفهم"
    }

    fun conditionA(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Condition A: Fixed OPEP"
        AppLanguage.ARABIC -> "الحالة أ: مقاومة ثابتة"
    }

    fun conditionB(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Condition B: Adaptive OPEP"
        AppLanguage.ARABIC -> "الحالة ب: مقاومة متكيفة ذكية"
    }

    fun pressureError(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Pressure Error"
        AppLanguage.ARABIC -> "خطأ الضغط"
    }

    fun overshoot(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Overshoot"
        AppLanguage.ARABIC -> "التجاوز الأقصى"
    }

    fun settlingTime(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Settling Time"
        AppLanguage.ARABIC -> "زمن الاستقرار"
    }

    fun breathPerformanceChange(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Respiratory Performance Change (First 5 vs Last 5 Breaths)"
        AppLanguage.ARABIC -> "تغير الأداء التنفسي (أول 5 أنفاس مقابل آخر 5 أنفاس)"
    }
}
