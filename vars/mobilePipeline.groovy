
import com.example.Expo

def call(Map config = [:]) {

    def expo = new Expo(this)

    def platform = config.get('platform', 'android')
    def buildApk = config.get('buildApk', false)
    def buildAab = config.get('buildAab', false)
    def buildIpa = config.get('buildIpa', false)
    def download = config.get('download', true)
    def submit = config.get('submit', false)

    def apkProfile = config.get('apkProfile', 'preview')
    def aabProfile = config.get('aabProfile', 'production')
    def playTrack = config.get('track', 'internal')

    if (!(platform in ['android', 'ios', 'all'])) {
        error "Unsupported platform: ${platform}"
    }

    stage('Expo Authentication') {
        expo.expoLogin()
    }

    if (platform in ['android', 'all']) {

        if (buildApk) {
            stage('Build Android APK') {
                expo.buildAndroidApk(profile: apkProfile)
            }

            if (download) {
                stage('Download Android APK') {
                    expo.downloadBuild(
                        platform: 'android',
                        output: 'artifacts/android/app.apk'
                    )
                }
            }
        }

        if (buildAab) {
            stage('Build Android AAB') {
                expo.buildAndroidAab(profile: aabProfile)
            }

            if (download) {
                stage('Download Android AAB') {
                    expo.downloadBuild(
                        platform: 'android',
                        output: 'artifacts/android/app.aab'
                    )
                }
            }

            if (submit) {
                stage('Submit to Google Play') {
                    expo.submitToPlayStore(
                        bundle: 'artifacts/android/app.aab',
                        track: playTrack
                    )
                }
            }
        }
    }

    if (platform in ['ios', 'all'] && buildIpa) {
        stage('Build iOS IPA') {
            expo.buildIosIpa(
                profile: config.get('iosProfile', 'production')
            )
        }

        if (download) {
            stage('Download iOS IPA') {
                expo.downloadBuild(
                    platform: 'ios',
                    output: 'artifacts/ios/app.ipa'
                )
            }
        }
    }

    if (download) {
        stage('Archive Artifacts') {
            archiveArtifacts(
                artifacts: 'artifacts/**/*',
                allowEmptyArchive: true,
                fingerprint: true
            )
        }
    }

    echo 'Mobile CI/CD pipeline completed.'
}
