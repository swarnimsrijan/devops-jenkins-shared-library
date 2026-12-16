/**
 * Runs Maven goals with the project's wrapper and publishes unit and integration test results.
 *
 *   maven_build(dir: 'user-service', goals: 'verify')
 *
 * Options:
 *   dir          project directory containing mvnw (default '.')
 *   goals        Maven goals/phases (default 'verify')
 *   args         extra Maven arguments (default '-B -ntp')
 *   env          list of 'KEY=value' environment entries for the build (default none)
 *   junit        publish surefire and failsafe reports (default true)
 *   archive      Ant glob of artifacts to archive, relative to dir (default none)
 */
def call(Map config = [:]) {
    def projectDir = config.dir ?: '.'
    def goals = config.goals ?: 'verify'
    def args = config.args ?: '-B -ntp'
    def buildEnv = config.env ?: []
    def publishJunit = config.containsKey('junit') ? config.junit : true

    dir(projectDir) {
        withEnv(buildEnv) {
            try {
                sh "chmod +x mvnw && ./mvnw ${args} ${goals}"
            } finally {
                if (publishJunit) {
                    junit testResults: 'target/surefire-reports/*.xml, target/failsafe-reports/*.xml',
                          allowEmptyResults: true
                }
            }
        }
        if (config.archive) {
            archiveArtifacts artifacts: config.archive, fingerprint: true
        }
    }
}
