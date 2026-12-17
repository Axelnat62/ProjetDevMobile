package com.example.projetdevmobile.data

import android.content.Context
import com.example.projetdevmobile.data.local.ColocDatabase

object FournisseurRepository {
    const val UTILISER_FIREBASE = true

    @Volatile
    private var instance: ColocRepository? = null

    fun obtenir(context: Context): ColocRepository =
        instance ?: synchronized(this) {
            instance ?: creer(context.applicationContext).also { instance = it }
        }

    private fun creer(context: Context): ColocRepository =
        if (UTILISER_FIREBASE) {
            FirestoreColocRepository()
        } else {
            RoomColocRepository(ColocDatabase.getInstance(context))
        }
}
