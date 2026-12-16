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
def deploy(String environmentName, Map config) {

    echo "Deploying to ${environmentName}"
    echo "Server: ${config.server}"
    echo "Registry: ${config.registry}"

    sh """
        echo Deploying application to ${config.server}
    """
}


pipeline {
    agent any

    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['DEV', 'QA', 'UAT'],
            description: 'Select deployment environment'
        )
    }

    stages {
        stage('Select environment') {
            steps {
                script {
                    timeout(time: 10, unit: 'MINUTES') {
                        env.TARGET_ENV = input(
                            message: 'Select the target environment',
                            ok: 'Continue',
                            parameters: [
                                choice(name: 'ENVIRONMENT', choices: ['DEV', 'QA', 'PROD'], description: 'Environment')
                            ]
                        )
                    }
                }
            }
        }
        stage('Deploy to environment') {
            steps {
                script {
                    def selectedEnvironment = params.ENVIRONMENT

                    deploy(
                        selectedEnvironment,
                        environments[selectedEnvironment]
                    )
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