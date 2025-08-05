package org.hyperskill.simplebankmanager

import android.icu.text.DecimalFormat
import android.os.Build
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
internal fun makeDoubleFormat(balance: Double): String = DecimalFormat("0.00").format(balance)