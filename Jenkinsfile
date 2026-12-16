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

                    currentBuild.displayName = "#${env.BUILD_NUMBER} ${env.TARGET_ENV}"
                    currentBuild.description = "Environment: ${env.TARGET_ENV}"
                }
            }
        }
        stage('Deploy') {          // literal name (required)
            steps {
                script {
                    stage("Deploy to ${env.TARGET_ENV}") {   // dynamic name allowed here
                        deploy(env.TARGET_ENV, environments[env.TARGET_ENV])
                    }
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