import SwiftUI
import ComposeApp

@main
struct iOSApp: App {

    init(){
        AppModulekt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}