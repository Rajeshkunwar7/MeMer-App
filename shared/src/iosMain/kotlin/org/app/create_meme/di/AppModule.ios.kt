package org.app.create_meme.di

import org.app.create_meme.meme_editor.data.CacheStorageStrategy
import org.app.create_meme.meme_editor.data.LocalImageFileReader
import org.app.create_meme.meme_editor.data.LocalImageStore
import org.app.create_meme.meme_editor.data.MemeImageResolver
import org.app.create_meme.meme_editor.data.PlatformMemeExporter
import org.app.create_meme.meme_editor.domain.MemeExporter
import org.app.create_meme.meme_editor.domain.SaveToStorageStrategy
import org.app.create_meme.meme_editor.presentation.utils.PlatformShareSheet
import org.app.create_meme.meme_editor.presentation.utils.PlatformToast
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module


actual val platformAppModule = module {
    factoryOf(::PlatformMemeExporter) bind MemeExporter::class
    factoryOf(::CacheStorageStrategy) bind SaveToStorageStrategy::class
    factoryOf(::LocalImageStore)
    factoryOf(::LocalImageFileReader)
    factoryOf(::MemeImageResolver)
    factoryOf(::PlatformShareSheet)
    factoryOf(::PlatformToast)
}
