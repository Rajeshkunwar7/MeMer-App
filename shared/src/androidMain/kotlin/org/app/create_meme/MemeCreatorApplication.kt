package org.app.create_meme

import android.app.Application
import org.app.create_meme.di.initKoin
import org.koin.android.ext.koin.androidContext

class MemeCreatorApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        initKoin{
            androidContext(this@MemeCreatorApplication)
        }

    }

}