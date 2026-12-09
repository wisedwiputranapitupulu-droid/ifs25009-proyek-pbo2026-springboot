pipeline {
    agent any
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build & Test') {
            steps { sh './mvnw -B clean verify' }
            post { always { junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml' } }
        }
        stage('Trivy') { steps { sh 'trivy fs --exit-code 1 --severity HIGH,CRITICAL .' } }
        stage('SonarQube Analysis') {
            steps { withSonarQubeEnv('SonarQube') { sh 'sonar-scanner' } }
        }
        stage('Quality Gate') {
            steps { timeout(time: 10, unit: 'MINUTES') { waitForQualityGate abortPipeline: true } }
        }
        stage('Package') {
            steps {
                sh '''
                    ./mvnw -B -Pproduction package -DskipTests
                    cp target/*-1.0.0.jar app.jar
                    zip -j latest-app.zip app.jar
                '''
            }
        }
        stage('Publish') { steps { archiveArtifacts artifacts: 'app.jar,latest-app.zip', fingerprint: true } }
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
