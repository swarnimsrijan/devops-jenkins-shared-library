# A centralised repository for doing all jenkins automations

## Use this jenkinsfile in your application(consisting DOCKERFILE or DOCKER-COMPOSE-FILE)
```
@Library('jenkins-shared-library') _
dockerBuildAndPush()

```
