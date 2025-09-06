pipeline {
    agent any
    
    tools {
        maven 'Maven 3.8.6'
        jdk 'JDK 11'
    }
    
    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'qa', 'prod'], description: 'Select the environment to run tests against')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Select the browser to run tests on')
        booleanParam(name: 'HEADLESS', defaultValue: true, description: 'Run tests in headless mode')
        string(name: 'CUCUMBER_TAGS', defaultValue: 'not @ignore', description: 'Cucumber tags to include/exclude')
        booleanParam(name: 'PARALLEL', defaultValue: false, description: 'Run tests in parallel')
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        
        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }
        
        stage('Test') {
            steps {
                script {
                    def testRunner = params.PARALLEL ? 'ParallelTestRunner' : 'TestRunner'
                    def mvnCommand = "mvn test -Denv=${params.ENVIRONMENT} -Dbrowser.type=${params.BROWSER} -Dbrowser.headless=${params.HEADLESS} -Dcucumber.filter.tags=\"${params.CUCUMBER_TAGS}\""
                    
                    if (params.PARALLEL) {
                        mvnCommand += " -Dtest=${testRunner}"
                    }
                    
                    sh mvnCommand
                }
            }
            post {
                always {
                    junit '**/target/cucumber-reports/CucumberTestReport.xml'
                }
                failure {
                    archiveArtifacts artifacts: 'target/screenshots/**/*.png', allowEmptyArchive: true
                }
            }
        }
        
        stage('Generate Allure Report') {
            steps {
                sh 'mvn allure:report'
            }
            post {
                always {
                    allure([
                        includeProperties: false,
                        jdk: '',
                        properties: [],
                        reportBuildPolicy: 'ALWAYS',
                        results: [[path: 'target/allure-results']]
                    ])
                }
            }
        }
    }
    
    post {
        always {
            // Clean up workspace
            cleanWs()
        }
        success {
            echo 'Tests completed successfully!'
        }
        failure {
            echo 'Tests failed!'
        }
    }
}