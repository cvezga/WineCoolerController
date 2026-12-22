def environments = [
    DEV : [server: 'vultr', registry: 'my-registry'],
    QA  : [server: 'vultr', registry: 'my-registry'],
    PROD: [server: 'vultr', registry: 'my-registry']
]

def deploy(String environmentName, Map config) {
    echo "Deploying to ${environmentName}"
    echo "Server: ${config.server}"
    echo "Registry: ${config.registry}"
    sh "echo Deploying application to ${config.server}"
}

def target

stage('Select environment') {
    timeout(time: 10, unit: 'MINUTES') {
        target = input(
            message: 'Select the target environment',
            ok: 'Continue',
            parameters: [
                choice(name: 'ENVIRONMENT', choices: environments.keySet().join('\n'), description: 'Environment')
            ]
        )
    }
    currentBuild.displayName = "#${env.BUILD_NUMBER} ${target}"
}

node {
    stage('Checkout') {
        checkout scm
    }

    stage('Build') {
        echo 'Building application'
    }

    stage('Test') {
        echo 'Running tests'
    }

    stage("Deploy to ${target}") {
        deploy(target, environments[target])
    }
}