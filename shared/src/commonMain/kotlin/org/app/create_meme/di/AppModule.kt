package org.app.create_meme.di

import org.app.create_meme.core.presentation.MemeTemplate
import org.app.create_meme.meme_editor.presentation.MemeEditorViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module


fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(appModule)
    }
}


expect val platformAppModule: Module

val appModule = module {
    // MemeTemplate is passed per navigation entry via parametersOf(...).
    viewModel { (memeTemplate: MemeTemplate) ->
        MemeEditorViewModel(
            memeTemplate = memeTemplate,
            memeExporter = get(),
            memeImageResolver = get(),
            storageStrategy = get(),
            shareSheet = get(),
            platformToast = get(),
        )
    }
    includes(platformAppModule)
}
