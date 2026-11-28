
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        COMPOSE_PROJECT_NAME = 'banking-automation'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Verify Environment'){
            steps {
                sh '''
                   echo "Environment: $ENV"
                   echo "Browser: $BROWSER"
                   echo "Headless: $HEADLESS"

                   echo "Java version:"
                   java -version
                   '''
            }
        }

        stage('Build') {
            steps {
                sh 'chmod +x gradlew'
                sh './gradlew clean compileTestJava'
            }
        }

        stage('Verify Browser Installation') {
            steps {
                sh '''
                    echo "Checking browser installation..."

                    which google-chrome || true
                    which chromium || true
                    which chromium-browser || true

                    google-chrome --version || true
                    chromium --version || true

                    echo "Checking architecture..."
                    uname -m
                '''
            }
        }

        stage('E2E Automation') {
            steps {
                sh './gradlew e2eTest'
            }
        }
    }

    post {
        always {
            // Publish Extent HTML Report
            echo 'Publishing Extent Report..........'

            publishHTML(target: [
                reportDir: 'test-output/reports/test',
                reportFiles: 'ExtentReports.html',
                reportName: 'Parabank Automation Extent Report',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])

            // Preserve reports and execution artifacts
            archiveArtifacts(
                artifacts: 'test-output/reports/test/**/*',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'Parabank automation pipeline passed!'
        }

        failure {
            echo 'Parabank automation pipeline failed!'
        }
    }
}
