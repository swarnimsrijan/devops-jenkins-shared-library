def call(Map config = [:]) {
    def imageName = config.imageName ?: error("Image name is required")
    def imageTag = config.imageTag ?: 'latest'
    def dockerfile = config.dockerfile ?: 'Dockerfile'
    def context = config.context ?: '.'
    // Optional, non-secret build args: [APP_DOMAIN: 'example.com']
    def buildArgs = (config.buildArgs ?: [:]).collect { k, v -> "--build-arg ${k}='${v}'" }.join(' ')
    
    echo "Building Docker image: ${imageName}:${imageTag} using ${dockerfile}"
    
    sh """
        docker build ${buildArgs} -t ${imageName}:${imageTag} -t ${imageName}:latest -f ${dockerfile} ${context}
    """
}