
package com.example

class Expo implements Serializable {

    private final def script

    Expo(script) {
        this.script = script
    }

    /**
     * Authenticate with Expo using an EAS access token.
     * Jenkins credential type: Secret text
     */
    def expoLogin(Map config = [:]) {
        def credentialsId = config.get('credentialsId', 'expo-token')

        script.withCredentials([
            script.string(
                credentialsId: credentialsId,
                variable: 'EXPO_TOKEN'
            )
        ]) {
            script.sh '''
                set -eu
                echo "Checking Expo authentication..."
                eas whoami
            '''
        }
    }

    /**
     * Create an Expo development build.
     */
    def createDevelopmentBuild(Map config = [:]) {
        def platform = config.get('platform', 'android')
        def profile = config.get('profile', 'development')

        script.withEnv([
            "EXPO_PROFILE=${profile}",
            "EXPO_PLATFORM=${platform}"
        ]) {
            script.sh '''
                set -eu
                echo "Creating Expo development build..."
                eas build \
                    --profile "$EXPO_PROFILE" \
                    --platform "$EXPO_PLATFORM" \
                    --non-interactive
            '''
        }
    }

    /**
     * Generate a signed Android APK through EAS.
     */
    def buildAndroidApk(Map config = [:]) {
        def profile = config.get('profile', 'preview')

        script.withEnv(["EXPO_PROFILE=${profile}"]) {
            script.sh '''
                set -eu
                echo "Building Android APK..."

                eas build \
                    --platform android \
                    --profile "$EXPO_PROFILE" \
                    --non-interactive
            '''
        }
    }

    /**
     * Generate a signed Android App Bundle.
     */
    def buildAndroidAab(Map config = [:]) {
        def profile = config.get('profile', 'production')

        script.withEnv(["EXPO_PROFILE=${profile}"]) {
            script.sh '''
                set -eu
                echo "Building Android AAB..."

                eas build \
                    --platform android \
                    --profile "$EXPO_PROFILE" \
                    --non-interactive
            '''
        }
    }

    /**
     * Generate an iOS IPA.
     */
    def buildIosIpa(Map config = [:]) {
        def profile = config.get('profile', 'production')

        script.withEnv(["EXPO_PROFILE=${profile}"]) {
            script.sh '''
                set -eu
                echo "Building iOS IPA..."

                eas build \
                    --platform ios \
                    --profile "$EXPO_PROFILE" \
                    --non-interactive
            '''
        }
    }

    /**
     * Generate a universal APK from an existing AAB.
     *
     * The keystore signs the generated APK.
     * It does not sign the original AAB.
     */
    def buildUniversalApk(Map config = [:]) {
        def bundle = config.get('bundle', 'app.aab')
        def output = config.get('output', 'app.apks')
        def bundletool = config.get('bundletool', 'bundletool.jar')

        script.withCredentials([
            script.file(
                credentialsId: 'android-release-keystore',
                variable: 'ANDROID_KEYSTORE'
            ),
            script.string(
                credentialsId: 'android-keystore-password',
                variable: 'KS_PASSWORD'
            ),
            script.string(
                credentialsId: 'android-key-password',
                variable: 'KEY_PASSWORD'
            ),
            script.string(
                credentialsId: 'android-key-alias',
                variable: 'KEY_ALIAS'
            )
        ]) {
            script.withEnv([
                "AAB_FILE=${bundle}",
                "APKS_FILE=${output}",
                "BUNDLETOOL=${bundletool}"
            ]) {
                script.sh '''
                    set -eu
                    set +x

                    echo "Generating universal APK..."

                    test -f "$AAB_FILE"
                    test -f "$BUNDLETOOL"

                    java -jar "$BUNDLETOOL" build-apks \
                        --bundle="$AAB_FILE" \
                        --output="$APKS_FILE" \
                        --ks="$ANDROID_KEYSTORE" \
                        --ks-key-alias="$KEY_ALIAS" \
                        --ks-pass=env:KS_PASSWORD \
                        --key-pass=env:KEY_PASSWORD \
                        --mode=universal

                    echo "Universal APK set generated."
                '''
            }
        }
    }

    /**
     * Submit an existing AAB to Google Play.
     */
    def submitToPlayStore(Map config = [:]) {
        def bundle = config.get('bundle', 'app.aab')
        def track = config.get('track', 'internal')

        script.withCredentials([
            script.string(
                credentialsId: 'expo-token',
                variable: 'EXPO_TOKEN'
            ),
            script.file(
                credentialsId: 'play-store-service-account',
                variable: 'PLAY_STORE_KEY'
            )
        ]) {
            script.withEnv([
                "AAB_FILE=${bundle}",
                "PLAY_TRACK=${track}"
            ]) {
                script.sh '''
                    set -eu
                    set +x

                    echo "Submitting Android build to Google Play..."

                    eas submit \
                        --platform android \
                        --path "$AAB_FILE" \
                        --key "$PLAY_STORE_KEY" \
                        --track "$PLAY_TRACK" \
                        --non-interactive
                '''
            }
        }
    }

    /**
     * Download the latest EAS Android build.
     */
    def downloadBuild(Map config = [:]) {
        def platform = config.get('platform', 'android')
        def output = config.get('output', 'mobile-build')

        script.withEnv([
            "BUILD_PLATFORM=${platform}",
            "BUILD_OUTPUT=${output}"
        ]) {
            script.sh '''
                set -eu

                mkdir -p "$(dirname "$BUILD_OUTPUT")"

                echo "Downloading latest EAS build..."

                eas build:download \
                    --latest \
                    --platform "$BUILD_PLATFORM" \
                    --output "$BUILD_OUTPUT"

                echo "Build downloaded: $BUILD_OUTPUT"
            '''
        }
    }

}
