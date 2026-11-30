/**
 * Deploys a Docker Compose stack on a remote host over SSH (needs the SSH Agent
 * plugin). Updates the checkout to the given ref, pulls images, restarts.
 * Credentials never leave Jenkins: only the SSH key is used, through ssh-agent.
 *
 *   compose_deploy(host: 'deploy@1.2.3.4', sshCredentials: 'miser-deploy-ssh',
 *                  repoDir: '/opt/miser', ref: 'main',
 *                  composeArgs: '--env-file .env.prod -f compose.prod.yaml', workdir: 'deploy',
 *                  env: [BACKEND_IMAGE: 'me/miser-backend:abc123'])
 *
 * Options:
 *   host            user@host (required)
 *   sshCredentials  Jenkins SSH private key credential id (required)
 *   repoDir         git checkout of the project on the host (required)
 *   ref             branch/tag/commit to deploy (default 'main')
 *   workdir         directory inside repoDir holding the compose file (default '.')
 *   composeArgs     arguments placed before the compose subcommand (default '')
 *   env             map of non-secret variables exported for compose (e.g. image tags);
 *                   values are restricted to [A-Za-z0-9._:/@-]
 *   build           build images on the host instead of pulling (default false)
 *   knownHosts      if set, ssh StrictHostKeyChecking=yes with this known_hosts credential (file)
 */
def call(Map config = [:]) {
    def host = config.host ?: error('compose_deploy: host is required')
    def creds = config.sshCredentials ?: error('compose_deploy: sshCredentials is required')
    def repoDir = config.repoDir ?: error('compose_deploy: repoDir is required')
    def ref = config.ref ?: 'main'
    def workdir = config.workdir ?: '.'
    def composeArgs = config.composeArgs ?: ''
    def vars = config.env ?: [:]
    vars.each { k, v ->
        if (!(k ==~ /[A-Z_][A-Z0-9_]*/) || !(v.toString() ==~ /[A-Za-z0-9._:\/@-]+/)) {
            error("compose_deploy: invalid env entry ${k}")
        }
    }
    def exports = vars.collect { k, v -> "export ${k}='${v}'" }.join('; ')
    if (!(ref ==~ /[A-Za-z0-9._\/-]+/)) error("compose_deploy: invalid ref '${ref}'")
    def build = config.containsKey('build') ? config.build : false
    def upCommand = build
        ? "docker compose ${composeArgs} up -d --build --remove-orphans"
        : "docker compose ${composeArgs} pull && docker compose ${composeArgs} up -d --no-build --remove-orphans"

    def remote = """
        set -eu
        cd '${repoDir}'
        git fetch --quiet --tags origin
        # Deploy exactly the remote ref (branch tip, tag or commit); fail if it doesn't exist.
        git checkout --quiet --detach "origin/${ref}" 2>/dev/null || git checkout --quiet --detach '${ref}'
        echo "Deploying \$(git rev-parse --short HEAD)"
        cd '${workdir}'
        ${exports}
        ${upCommand}
        docker compose ${composeArgs} ps
    """.stripIndent()

    sshagent(credentials: [creds]) {
        if (config.knownHosts) {
            withCredentials([file(credentialsId: config.knownHosts, variable: 'KNOWN_HOSTS')]) {
                sh "ssh -o StrictHostKeyChecking=yes -o UserKnownHostsFile=\$KNOWN_HOSTS ${host} 'bash -s' <<'REMOTE'\n${remote}\nREMOTE"
            }
        } else {
            sh "ssh -o StrictHostKeyChecking=accept-new ${host} 'bash -s' <<'REMOTE'\n${remote}\nREMOTE"
        }
    }
}
