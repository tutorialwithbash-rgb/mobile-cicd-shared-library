import com.example.Expo

def call(Map config = [:]) {
    def expo = new Expo(this)
    expo.buildAndroidApk(config)
}