package cz.digitalhygiene.helper

import android.app.Application
import cz.digitalhygiene.helper.data.AppDatabase

class DigitalHygieneApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
}
