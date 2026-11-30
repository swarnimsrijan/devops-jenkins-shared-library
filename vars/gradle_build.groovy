/**
 * Runs Gradle tasks with the project's wrapper and publishes JUnit results.
 *
 *   gradle_build(dir: 'moneyTracker', tasks: 'test bootJar')
 *
 * Options:
 *   dir          project directory containing gradlew (default '.')
 *   tasks        Gradle tasks (default 'build')
 *   args         extra Gradle arguments (default '--no-daemon --stacktrace')
 *   junit        publish test reports (default true)
 *   archive      Ant glob of artifacts to archive, relative to dir (default none)
 */
def call(Map config = [:]) {
    def projectDir = config.dir ?: '.'
    def tasks = config.tasks ?: 'build'
    def args = config.args ?: '--no-daemon --stacktrace'
    def publishJunit = config.containsKey('junit') ? config.junit : true

    dir(projectDir) {
        try {
            sh "chmod +x gradlew && ./gradlew ${args} ${tasks}"
        } finally {
            if (publishJunit) {
                junit testResults: 'build/test-results/**/*.xml', allowEmptyResults: true
            }
        }
        if (config.archive) {
            archiveArtifacts artifacts: config.archive, fingerprint: true
        }
    }
}
