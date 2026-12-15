/**
 * Node.js checks and builds (npm). Run it on an agent with Node, e.g.
 *   agent { docker { image 'node:24-alpine' } }
 *
 *   node_ci(dir: 'apps/web', scripts: ['lint', 'test:unit', 'build'],
 *           junit: 'reports/junit.xml', archive: 'dist/**')
 *
 * Options:
 *   dir       project directory containing package.json (default '.')
 *   install   install command (default 'npm ci', reproducible from package-lock.json)
 *   scripts   npm scripts to run in order (default ['lint', 'test', 'build'])
 *   junit     JUnit XML report path(s), relative to dir, to publish (default none)
 *   archive   Ant glob of outputs to archive, relative to dir (default none)
 *
 * CI=true is set so test runners (Vitest, Jest) run once instead of watching.
 */
def call(Map config = [:]) {
    def projectDir = config.dir ?: '.'
    def install = config.install ?: 'npm ci'
    def scripts = config.scripts ?: ['lint', 'test', 'build']

    dir(projectDir) {
        withEnv(['CI=true', 'NPM_CONFIG_AUDIT=false', 'NPM_CONFIG_FUND=false']) {
            sh 'node --version && npm --version'
            sh install
            try {
                scripts.each { script -> sh "npm run ${script}" }
            } finally {
                if (config.junit) {
                    junit testResults: config.junit, allowEmptyResults: true
                }
            }
        }
        if (config.archive) {
            archiveArtifacts artifacts: config.archive, fingerprint: true, allowEmptyArchive: true
        }
    }
}
