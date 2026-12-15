# A centralised repository for doing all jenkins automations

## Use this jenkinsfile in your application(consisting DOCKERFILE or DOCKER-COMPOSE-FILE)
```
@Library('jenkins-shared-library') _
dockerBuildAndPush()

```

## Steps

| Step | Purpose |
|---|---|
| `clean_ws()` | Clean the workspace |
| `clone_specific_branch(url, branch)` | Clone one branch |
| `docker_build(imageName:, imageTag:, dockerfile:, context:, buildArgs:)` | Build and tag an image (also tags `latest`); optional non-secret build args |
| `docker_push(imageName:, imageTag:, credentials:)` | Log in with a username/password credential and push |
| `gradle_build(dir:, tasks:, args:, junit:, archive:)` | Run the Gradle wrapper and publish JUnit results |
| `maven_build(dir:, goals:, args:, env:, junit:, archive:)` | Run the Maven wrapper (default `verify`) and publish surefire and failsafe JUnit results |
| `node_ci(dir:, install:, scripts:, junit:, archive:)` | `npm ci` then npm scripts (lint, test, build) with `CI=true`; publishes JUnit and archives outputs |
| `flutter_ci(dir:, builds:, dartDefines:, analyze:, test:, archive:)` | `flutter analyze` / `test` / `build` for web, apk, appbundle, ios |
| `trivy_scan(...)` | `trivy fs .` (report only) |
| `trivy_scan_image(image:/target:, type:, failOn:, report:, ignoreUnfixed:)` | Trivy scan with an archived report; fails on `failOn` severities |
| `compose_deploy(host:, sshCredentials:, repoDir:, ref:, workdir:, composeArgs:, env:, build:, knownHosts:)` | Deploy a Docker Compose stack over SSH |
| `generate_reports(projectName:, imageName:, imageTag:)` | Archive a short build report |

### Example: Gradle service

```groovy
@Library('jenkins-shared-library') _
pipeline {
    agent any
    stages {
        stage('Build') { steps { gradle_build(dir: 'service', tasks: 'test bootJar') } }
        stage('Image') { steps { docker_build(imageName: 'me/service', imageTag: env.GIT_COMMIT.take(7), context: 'service') } }
        stage('Scan')  { steps { trivy_scan_image(image: "me/service:${env.GIT_COMMIT.take(7)}") } }
    }
}
```

Required Jenkins plugins: Pipeline, Git, Docker Pipeline, JUnit, Credentials Binding, SSH Agent, Workspace Cleanup.
