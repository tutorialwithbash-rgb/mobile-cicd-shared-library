# Mobile CI/CD Shared Library

Reusable Jenkins pipeline steps for building, signing, uploading, and publishing Android and Expo mobile applications.

## Milestones

- [ ] Set up Jenkins shared-library structure
- [ ] Add project validation
- [ ] Add dependency installation for npm, Yarn, or pnpm
- [ ] Add Android APK builds
- [ ] Add Android AAB builds
- [ ] Add Android signing
- [ ] Download and upload build artifacts
- [ ] Submit builds to Google Play
- [ ] Add build notifications
- [ ] Add the complete `mobilePipeline` workflow
- [ ] Add unit and Jenkins pipeline tests
- [ ] Document setup and usage with a sample project

## Setup

1. Configure this repository as a Jenkins Shared Library.
2. Install Node.js and the required mobile build tools on Jenkins agents.
3. Configure Android SDK, signing, Expo/EAS, Google Play, storage, and notification credentials in Jenkins.
4. Load the library from the Jenkinsfile:

```groovy
@Library('mobile-cicd-shared-library') _
```

## Example

```groovy
pipeline {
    agent any

    stages {
        stage('Mobile Release') {
            steps {
                mobilePipeline(
                    platform: 'android',
                    buildType: 'aab',
                    profile: 'production'
                )
            }
        }
    }

    post {
        success { notifyBuild(status: 'success') }
        failure { notifyBuild(status: 'failure') }
    }
}
```

Steps can also be used separately:

```groovy
validateMobileProject()
installDependencies()
buildAndroidAab(profile: 'production')
signAndroid()
uploadArtifacts()
submitGooglePlay(track: 'internal')
```

## Shared Steps

| Step | Description |
| --- | --- |
| `mobilePipeline` | Runs the complete mobile release workflow |
| `validateMobileProject` | Checks the project structure and build configuration |
| `installDependencies` | Installs project dependencies |
| `buildAndroidApk` | Builds an Android APK |
| `buildAndroidAab` | Builds an Android App Bundle |
| `signAndroid` | Signs an Android artifact |
| `downloadBuild` | Downloads a build artifact |
| `uploadArtifacts` | Uploads build artifacts |
| `submitGooglePlay` | Submits a build to Google Play |
| `notifyBuild` | Sends build notifications |

## Repository Structure

```text
vars/                  # Jenkins pipeline steps
src/com/bash/mobile/   # Shared Groovy classes
resources/templates/   # Configuration templates
test/groovy/           # Tests
```

## Credentials

Store secrets in Jenkins credentials, not in the repository. Typical credentials include:

- Android keystore and passwords
- Google Play service-account JSON
- Expo/EAS authentication token
- Artifact storage credentials
- Notification webhook credentials

Never print secrets in pipeline logs.

## Development

- Add tests under `test/groovy`.
- Validate changes with a representative Jenkins pipeline.
- Keep environment-specific values in Jenkins configuration or credentials.
- Preserve backward compatibility when changing shared-step parameters.

## License

See `LICENSE` for license information.
