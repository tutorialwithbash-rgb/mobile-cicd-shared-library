def call(Map config = [:]) {
    def projectDir = config.projectDir ?: '.'

    dir(projectDir) {
        if (!fileExists('package.json')) {
            error("Mobile project validation failed: package.json not found in ${projectDir}")
        }

        def lockfiles = [
            npm : ['package-lock.json', 'npm-shrinkwrap.json'],
            yarn: ['yarn.lock'],
            pnpm: ['pnpm-lock.yaml'],
            bun : ['bun.lockb']
        ]

        def detected = lockfiles.findAll { manager, files ->
            files.any { fileExists(it) }
        }.keySet().toList()

        if (detected.size() != 1) {
            error('Expected exactly one supported lockfile: package-lock.json, yarn.lock, pnpm-lock.yaml, or bun.lockb')
        }

        def manager = config.packageManager?.toString()?.toLowerCase() ?: detected[0]
        if (!lockfiles.containsKey(manager) || manager != detected[0]) {
            error("Configured package manager '${manager}' does not match the project lockfile")
        }

        echo "Validated project; detected ${manager}"
        return manager
    }
}