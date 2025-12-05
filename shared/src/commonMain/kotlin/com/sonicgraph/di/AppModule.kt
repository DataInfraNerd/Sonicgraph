package com.sonicgraph.di

import com.sonicgraph.features.composer.domain.AudioUseCase
import com.sonicgraph.features.composer.domain.EquationParser
import com.sonicgraph.features.composer.domain.Oscillator
import com.sonicgraph.features.composer.presentation.ComposerViewModel
import com.sonicgraph.shared.audio.createAudioPlayer
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { createAudioPlayer() }
    factoryOf(::Oscillator)
    factoryOf(::EquationParser)
    factoryOf(::AudioUseCase)
    viewModelOf(::ComposerViewModel)
}
