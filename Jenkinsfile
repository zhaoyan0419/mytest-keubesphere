// 所有的脚本命令都放在当前的pipeline中
pipeline {
	// 指定任务在哪个集群节点中执行
	agent any 
	
	environment {
		// key = 'value' 声明全局变量，方便后面使用
        harborUser = 'admin'
        harborPasswd = 'Zhaoyan321'
        harborAddress = 'harbor.zhaoyan.site'
        harborRepo = 'test'
        IMAGE_TAG = "${params.tag}"
	}
    stages {
        stage('拉取git仓库代码') {
            steps {
                checkout scmGit(branches: [[name: '${tag}']], extensions: [], userRemoteConfigs: [[url: 'ssh://git@192.168.1.10:2224/root/mytest.git']])
            }
        }

         stage('通过maven构建项目') {
            steps {
                sh '/var/jenkins_home/maven/bin/mvn clean package -DskitTests'
            }
        }

        stage('通过sonarQube做代码质量检测') {
            steps {
                sh '/var/jenkins_home/sonar-scanner/bin/sonar-scanner -Dsonar.source=./ -Dsonar.projectname=${JOB_NAME} -Dsonar.projectKey=${JOB_NAME} -Dsonar.java.binaries=./target/ -Dsonar.login=9215ff4f9064bb5648f48b9f66c5e50def3a179f'
            }
        }

        stage('通过Docker制作自定义镜像') {
        	steps {
                sh '''mv ./target/*.jar docker/
docker build -t ${JOB_NAME}:${tag} ./docker/'''
            }
        }

        stage('将自定义镜像推送到Harbor') {
        	steps {
                sh '''docker tag ${JOB_NAME}:${tag} ${harborAddress}/${harborRepo}/${JOB_NAME}:${tag}
docker push ${harborAddress}/${harborRepo}/${JOB_NAME}:${tag}'''
            }
        }
/*
        stage('通过Publish Over SSH通知目标服务器') {
        	steps {
                script {
                    // 检查文件是否存在
                     if (!fileExists('pipeline.yml')) {
                        error("❌ pipeline.yml 文件不存在！请检查工作空间。")
                     }
            
                     echo "✅ 找到 pipeline.yml 文件，开始传输..."
                 }   
                sshPublisher(publishers: [sshPublisherDesc(configName: 'test', transfers: [sshTransfer(cleanRemote: false, excludes: '', execCommand: "deploy.sh $harborAddress $harborRepo $JOB_NAME $tag $port", execTimeout: 120000, flatten: false, makeEmptyDirs: false, noDefaultExcludes: false, patternSeparator: '[, ]+', remoteDirectory: '', remoteDirectorySDF: false, removePrefix: '', sourceFiles: '')], usePromotionTimestamp: false, useWorkspaceInPromotion: false, verbose: false)])
            }
        }
*/
        stage('将pipeline.yml文件传入master上') {
        	steps {
                script {
                    // 检查文件是否存在
                     if (!fileExists('pipeline.yml')) {
                         FAIL_STAGE = '将pipeline.yml文件传入master上'
                         FAIL_REASON = '❌ pipeline.yml 文件不存在！请检查工作空间。'
                        error("❌ pipeline.yml 文件不存在！请检查工作空间。")
                     }
                } 
                sh '''
                    envsubst < pipeline.yml > pipeline-rendered.yml
                '''
                sshPublisher(publishers: [sshPublisherDesc(configName: 'k8s-master1', transfers: [sshTransfer(cleanRemote: false, excludes: '', execCommand: '', execTimeout: 120000, flatten: false, makeEmptyDirs: false, noDefaultExcludes: false, patternSeparator: '[, ]+', remoteDirectory: '', remoteDirectorySDF: false, removePrefix: '', sourceFiles: 'pipeline-rendered.yml')], usePromotionTimestamp: false, useWorkspaceInPromotion: false, verbose: false)])
            }
        }
        stage('k8s集群部署') {
            steps {
                sshPublisher(publishers: [sshPublisherDesc(configName: 'k8s-master1', transfers: [sshTransfer(cleanRemote: false, excludes: '', execCommand: 'kubectl apply -f /root/cicd/pipeline-rendered.yml', execTimeout: 120000, flatten: false, makeEmptyDirs: false, noDefaultExcludes: false, patternSeparator: '[, ]+', remoteDirectory: '', remoteDirectorySDF: false, removePrefix: '', sourceFiles: '')], usePromotionTimestamp: false, useWorkspaceInPromotion: false, verbose: false)])
            }
        }

    }
	post {
        success {
            dingtalk(
                robot: 'jenkins-Dingding',
                type: 'MARKDOWN',
                title: "success ${JOB_NAME}",
                text: ["- 成功构建: ${JOB_NAME}! \n- 版本: ${tag} \n- 持续时间: ${currentBuild.durationString}"]
            )
        }
        failure {
            dingtalk(
                robot: 'jenkins-Dingding',
                type: 'MARKDOWN',
                title: "FAILURE ${JOB_NAME}",
                text: ["- 构建失败: ${JOB_NAME}! \n- 版本: ${tag} \n- 持续时间: ${currentBuild.durationString} \n- 失败阶段: ${FAIL_STAGE} \n- 失败原因: ${FAIL_REASON}"]
            )
        }
    }
}