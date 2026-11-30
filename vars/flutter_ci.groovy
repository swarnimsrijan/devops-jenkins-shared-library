/**
 * Flutter checks and builds. Run it on an agent that has Flutter, e.g.
 *   agent { docker { image 'ghcr.io/cirruslabs/flutter:stable' } }
 *
 *   flutter_ci(dir: 'app', builds: ['web', 'apk'],
 *              dartDefines: [API_BASE_URL: 'https://miser.example.com'])
 *
 * Options:
 *   dir          Flutter project directory (default '.')
 *   analyze      run `flutter analyze` (default true)
 *   test         run `flutter test` (default true)
 *   builds       list of build targets: web, apk, appbundle, ios (default ['web'])
 *   dartDefines  map passed as --dart-define=KEY=VALUE (avoid secrets: they end up in the app)
 *   archive      archive build outputs (default true)
 */
def call(Map config = [:]) {
    def projectDir = config.dir ?: '.'
    def builds = config.builds ?: ['web']
    def defines = (config.dartDefines ?: [:]).collect { k, v -> "--dart-define=${k}=${v}" }.join(' ')
    def outputs = [
        web      : 'build/web/**',
        apk      : 'build/app/outputs/flutter-apk/*.apk',
        appbundle: 'build/app/outputs/bundle/release/*.aab',
        ios      : 'build/ios/iphoneos/**',
    ]

    dir(projectDir) {
        sh 'flutter --version && flutter pub get'
        if (config.containsKey('analyze') ? config.analyze : true) {
            sh 'flutter analyze'
        }
        if (config.containsKey('test') ? config.test : true) {
            sh 'flutter test'
        }
        builds.each { target ->
            def extra = target == 'ios' ? '--no-codesign' : ''
            sh "flutter build ${target} --release ${extra} ${defines}"
        }
        if (config.containsKey('archive') ? config.archive : true) {
            def globs = builds.collect { outputs[it] }.findAll { it }.join(',')
            if (globs) archiveArtifacts artifacts: globs, fingerprint: true, allowEmptyArchive: true
        }
    }
}
