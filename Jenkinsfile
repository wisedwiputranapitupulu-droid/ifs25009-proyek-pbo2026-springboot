pipeline {
    agent any
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build & Test') {
            steps {
                sh 'chmod +x mvnw'
                sh '''
                    REPO="${MAVEN_LOCAL_REPO:-$WORKSPACE/.m2/repository}"
                    mkdir -p "$REPO"
                    ./mvnw -B clean verify -Pproduction -Dmaven.repo.local="$REPO"
                '''
            }
            post { always {
                junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                archiveArtifacts allowEmptyArchive: true, artifacts: 'target/site/jacoco/**'
            } }
        }
        stage('Trivy') { steps { sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 --skip-dirs .m2 .' } }
        stage('SonarQube Analysis') { steps { withSonarQubeEnv('SonarQube') { sh 'sonar-scanner' } } }
        stage('Quality Gate') {
            steps { timeout(time: 10, unit: 'MINUTES') { waitForQualityGate abortPipeline: true } }
        }
        stage('Package') {
            steps { sh 'cp target/*-1.0.0.jar app.jar && zip -j latest-app.zip app.jar' }
        }
        stage('Publish') {
            steps {
                archiveArtifacts artifacts: 'app.jar,latest-app.zip', fingerprint: true
                echo "ARTIFACT_URL=${env.ARTIFACT_URL}"
            }
        }
        stage('Deploy Delcom') {
            steps {
                withCredentials([string(credentialsId: 'delcom-deploy-url', variable: 'DEPLOY_URL'),
                                 string(credentialsId: 'delcom-deploy-token', variable: 'DEPLOY_TOKEN')]) {
                    sh 'curl --fail -H "Authorization: Bearer $DEPLOY_TOKEN" -F "file=@latest-app.zip" "$DEPLOY_URL"'
                }
            }
        }
    }
}
