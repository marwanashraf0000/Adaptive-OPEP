package com.example.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

object PhysicsEngine {
    // Air density at standard ambient temp & pressure (kg/m^3)
    const val RHO_AIR = 1.204f

    // Nominal device geometry (default parameters)
    const val DEFAULT_DIAMETER_Y_MM = 22.0f // mm
    const val DEFAULT_DIAMETER_X_MM = 12.0f // mm

    fun calculateAreaMm2(diameterMm: Float): Float {
        val radius = diameterMm / 2f
        return (Math.PI * radius * radius).toFloat()
    }

    /**
     * Physics-based airflow estimation using differential pressure (Bernoulli + Continuity)
     * with empirical discharge coefficient Cd.
     *
     * deltaP: pressure difference P1 - P2 in cmH2O (1 cmH2O = 98.0665 Pa)
     * areaY_mm2: wider cross-sectional area A1
     * areaX_mm2: narrower cross-sectional area A2
     * dischargeCoeffCd: empirical calibration correction factor (~0.85 - 0.98)
     *
     * Returns: Volumetric flow rate in Liters / second (L/s)
     */
    fun estimateAirflow(
        deltaPCmH2O: Float,
        areaY_mm2: Float = 380.13f,
        areaX_mm2: Float = 113.10f,
        dischargeCoeffCd: Float = 0.92f,
        modelType: String = "BERNOULLI_EMPIRICAL",
        coeffA: Float = 1.0f,
        coeffB: Float = 0.5f,
        coeffC: Float = 0.0f
    ): Float {
        if (deltaPCmH2O <= 0.01f) return 0f

        val deltaP_Pa = deltaPCmH2O * 98.0665f // convert cmH2O to Pa

        when (modelType) {
            "POLYNOMIAL" -> {
                // Empirical polynomial model: Q = a * (ΔP)^2 + b * ΔP + c
                val q = (coeffA * deltaPCmH2O.pow(2) + coeffB * deltaPCmH2O + coeffC)
                return max(0f, q)
            }
            "POWER" -> {
                // Empirical power law: Q = a * (ΔP)^b
                val q = coeffA * deltaPCmH2O.pow(coeffB)
                return max(0f, q)
            }
            else -> {
                // Standard Bernoulli-Venturi with Discharge Coefficient Cd
                val areaY_m2 = areaY_mm2 * 1e-6f
                val areaX_m2 = areaX_mm2 * 1e-6f

                val areaRatio = areaX_m2 / areaY_m2
                val denominator = 1.0f - (areaRatio * areaRatio)

                if (denominator <= 0.001f) return 0f

                val velocityX = sqrt((2.0f * deltaP_Pa) / (RHO_AIR * denominator))
                val flowM3PerSec = dischargeCoeffCd * areaX_m2 * velocityX

                // Convert m^3/s to Liters/second (1 m^3/s = 1000 L/s)
                val flowLitersPerSec = flowM3PerSec * 1000.0f
                return max(0f, flowLitersPerSec)
            }
        }
    }

    /**
     * Expiratory Resistance R_exp = Pressure (cmH2O) / Flow (L/s)
     * Returns: cmH2O / (L/s)
     */
    fun calculateResistance(pressureCmH2O: Float, flowLps: Float): Float {
        if (flowLps < 0.05f) return 0f
        return pressureCmH2O / flowLps
    }
}
