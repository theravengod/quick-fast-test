package quick.fast.test

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import quick.fast.test.net.NetManager
import quick.fast.test.ui.MainViewModel

val appModule = module {
    single { NetManager() }
    viewModel { MainViewModel(get()) }
}
