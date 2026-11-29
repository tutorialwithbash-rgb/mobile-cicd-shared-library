# Mobile CI/CD Shared Library

Reusable Jenkins pipeline steps for building, downloading, and publishing Android and Expo mobile applications.

## Milestones

- [x] Set up Jenkins shared-library structure
- [x] Add project validation
- [x] Add dependency installation for npm, Yarn, pnpm, or bun
- [x] Add Android AAB builds
- [x] Add Android APK builds
- [ ] Expose and validate standalone Android signing
- [x] Download and archive build artifacts in Jenkins
- [ ] Upload artifacts to external storage
- [x] Submit builds to Google Play through the Expo workflow
- [ ] Add build notifications
- [x] Add the `mobilePipeline` workflow
- [ ] Add unit and Jenkins pipeline tests
- [x] Document setup and usage
- [ ] Add a sample project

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
                    buildApk: false,
                    buildAab: true,
                    aabProfile: 'production',
                    download: true,
                    submit: false
                )
            }
        }
    }
}
```

Steps can also be used separately:

```groovy
validateMobileProject()
installDependencies()
buildAndroidApk(profile: 'preview')
```

`mobilePipeline` supports Android AAB and APK builds, optional iOS IPA builds,
artifact downloads, and optional Google Play submission. Standalone signing,
external artifact uploads, and notification steps are not yet exposed as
working Jenkins steps.

## Expo development builds

For an Expo development build, configure a `development` profile in the app's
`eas.json`, install the EAS CLI on the Jenkins agent, and add an Expo token as a
Jenkins Secret text credential named `expo-token`. Then run:

```sh
eas build --profile development --platform all
```

This submits builds for both iOS and Android to EAS. The profile should be
configured for development-client builds and internal distribution; iOS and
Android signing or provisioning may also need to be configured in EAS.

## Shared Steps

| Step | Description |
| --- | --- |
| `mobilePipeline` | Runs the complete mobile release workflow |
| `validateMobileProject` | Checks the project structure and build configuration |
| `installDependencies` | Installs project dependencies |
| `buildAndroidApk` | Starts an Expo/EAS Android APK build |

## Repository Structure

```text
vars/                  # Jenkins pipeline steps
src/com/example/       # Shared Groovy classes
```

## Credentials

Store secrets in Jenkins credentials, not in the repository. Typical credentials include:

- Android keystore and passwords (`android-release-keystore`,
  `android-keystore-password`, `android-key-password`, and `android-key-alias`)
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
