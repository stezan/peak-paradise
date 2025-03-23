import data.LanguageManagerImpl
import domain.LanguageManager
import org.kodein.di.DI
import org.kodein.di.bindSingleton

val appModule = DI {
    bindSingleton<LanguageManager> { LanguageManagerImpl() }
}