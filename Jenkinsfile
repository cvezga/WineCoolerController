def environments = [
    DEV: [
        SERVER: 'vultr'
    ],
    QA: [
        SERVER: 'vultr'
    ],
    PROD: [
        SERVER: 'vultr'
    ],

]

// Reusable function
def deploy(environmentName) {
    def config = environments[environmentName]

    echo "Deploying to ${environmentName}"
    echo "Server: ${config.server}"
    echo "Registry: ${config.dockerRegistry}"

    sh """
        echo Deploying to ${config.server}
        docker pull ${config.dockerRegistry}:latest
    """
}


pipeline {
    agent any

    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['DEV', 'QA', 'UAT'],
            description: 'Deployment environment'
        )
    }

    stages {
        stage('Deploy to environment') {
            steps {
                script {
                    deploy(params.ENVIRONMENT)
                }
            }
        }

        stage('Checkout') {
            steps {
                echo 'Checking out source code'
            }
        }

        stage('Build') {
            steps {
                echo 'Building application'
            }
        }

        stage('Test') {
            steps {
                echo 'Running tests'
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploying application'
            }
        }
    }
}