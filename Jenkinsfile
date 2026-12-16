def environments = [
    DEV: [
        SERVER: 'vultr'
    ],
    QA: [
        SERVER: 'vultr'
    ],
    PRORD: [
        SERVER: 'vultr'
    ],

]
pipeline {
    agent any

    stages {
        stage('Hello') {
            steps {
                echo 'Hello from Jenkins running on my Mac!'
            }
        }

        stage('Java') {
            steps {
                sh 'java -version'
            }
        }
    }
}