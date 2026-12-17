package app.zunop.manager.di

import app.zunop.manager.domain.manager.KeystoreManager
import app.zunop.manager.util.PM
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val managerModule = module {
    singleOf(::KeystoreManager)
    singleOf(::PM)
}