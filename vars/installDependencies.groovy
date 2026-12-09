def call(Map config = [:]) {
    def manager = validateMobileProject(config)
    def projectDir = config.projectDir ?: '.'

    dir(projectDir) {
        switch (manager) {
            case 'npm':
                sh 'npm install --legacy-peer-deps'
                break
            case 'yarn':
                sh 'yarn install --frozen-lockfile'
                break
            case 'pnpm':
                sh 'pnpm install --frozen-lockfile'
                break
            case 'bun':
                sh 'bun install'
                break
            default:
                error("Unsupported package manager: ${manager}")
        }
    }
}