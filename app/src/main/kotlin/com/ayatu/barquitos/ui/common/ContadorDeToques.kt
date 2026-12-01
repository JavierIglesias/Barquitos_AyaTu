package com.ayatu.barquitos.ui.common

/**
 * Los toques seguidos sobre la versión que abren «Registro e historial». Son **siete** en todas
 * las apps de AyaTu, para no tener que acordarse de un gesto distinto en cada una.
 */
const val TOQUES_PARA_ABRIR = 7

/** Si pasa más de esto entre dos toques, la cuenta vuelve a empezar. */
private const val HUECO_MAXIMO_MS = 2_000L

/**
 * Cuenta los toques seguidos sobre el texto de la versión, como las opciones de desarrollador de
 * Android. Está aparte de la pantalla para poder **probarlo en la JVM**, sin emulador.
 *
 * [toca] devuelve:
 * - **0** cuando se llega a [necesarios] (y la cuenta se reinicia, así que hacen falta otros tantos),
 * - **los que faltan** cuando ya conviene avisar,
 * - **-1** mientras no haya que decir nada (los dos primeros toques no avisan: quien toca la
 *   versión sin querer no se entera de que hay nada escondido).
 */
class ContadorDeToques(
    private val necesarios: Int = TOQUES_PARA_ABRIR,
    private val huecoMs: Long = HUECO_MAXIMO_MS,
) {

    private var cuenta = 0
    private var ultimo = 0L

    /** Apunta un toque hecho en el instante [ahora] (en milisegundos). */
    fun toca(ahora: Long): Int {
        // El hueco se mide entre un toque y el siguiente, no desde el primero: así se puede tocar
        // despacio, siempre que no se pare.
        cuenta = if (cuenta > 0 && ahora - ultimo <= huecoMs) cuenta + 1 else 1
        ultimo = ahora
        val faltan = necesarios - cuenta
        if (faltan <= 0) {
            cuenta = 0
            return 0
        }
        return if (cuenta >= PRIMER_AVISO) faltan else -1
    }

    private companion object {
        /** A partir de este toque se dice cuántos faltan. */
        const val PRIMER_AVISO = 3
    }
}
