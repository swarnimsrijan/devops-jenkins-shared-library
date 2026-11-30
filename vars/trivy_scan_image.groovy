/**
 * Scans a container image (or a directory with type: 'fs') with Trivy, saves a
 * report, and fails the build on findings at or above failOn.
 *
 *   trivy_scan_image(image: 'me/app:1.2.3')
 *   trivy_scan_image(type: 'fs', target: 'moneyTracker', failOn: 'CRITICAL')
 *
 * Options:
 *   image / target  what to scan (image name for type 'image', path for 'fs')
 *   type            'image' (default) or 'fs'
 *   failOn          severities that fail the build (default 'CRITICAL')
 *   report          severities listed in the archived report (default 'HIGH,CRITICAL')
 *   ignoreUnfixed   skip vulnerabilities without a fix (default true)
 */
def call(Map config = [:]) {
    def type = config.type ?: 'image'
    def target = config.image ?: config.target ?: error('trivy_scan_image: image or target is required')
    def failOn = config.failOn ?: 'CRITICAL'
    def reportSeverity = config.report ?: 'HIGH,CRITICAL'
    def unfixed = (config.containsKey('ignoreUnfixed') ? config.ignoreUnfixed : true) ? '--ignore-unfixed' : ''
    def name = target.replaceAll('[^A-Za-z0-9._-]', '_')

    sh "mkdir -p reports"
    sh "trivy ${type} --no-progress ${unfixed} --severity ${reportSeverity} --format table --output reports/trivy-${name}.txt ${target}"
    archiveArtifacts artifacts: "reports/trivy-${name}.txt", allowEmptyArchive: true
    sh "trivy ${type} --no-progress ${unfixed} --severity ${failOn} --exit-code 1 ${target}"
}
