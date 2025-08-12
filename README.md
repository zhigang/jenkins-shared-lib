# Jenkins 共享库

这是一个用于 Jenkins Pipeline 的共享库，提供了一系列实用的工具函数和类，用于标准化和简化 CI/CD 流水线的配置。

## 功能特点

- 文件处理工具
- Docker 镜像构建与推送
- 环境和工具检查
- 代码提交规范验证
- 版本号格式验证

## 快速开始

1. 在 Jenkins 系统配置中添加此共享库：
   - 名称：`jenkins-shared-lib`
   - 默认分支：`main`
   - 源码地址：`https://your-git-repo/jenkins-shared-lib.git`

2. 在 Jenkinsfile 中引用：

   ```groovy
   @Library('jenkins-shared-lib') _
   ```

## 可用工具

### 全局函数

#### pushDockerImage

构建并推送 Docker 镜像的函数。

```groovy
pushDockerImage([
    baseImage: 'my-app',
    targetImage: 'docker-registry.example.com/my-app',
    imageVerion: '1.0.0',
    dockerArgs: '-H tcp://192.168.1.200:2375',
    credentialsID: 'docker-credentials',
    pushLatest: false
])
```

#### fileReplaceAll

替换文件中的指定内容。

```groovy
fileReplaceAll('path/to/file.txt', 'oldValue', 'newValue')
```

#### checkExists

检查数组中是否存在指定值。

```groovy
checkExists('git,docker,java', 'docker') // 返回 true
```

### 工具类

#### ValidationUtils

提供各种验证功能的工具类。

```groovy
import com.example.ValidationUtils

// 验证语义化版本号
ValidationUtils.isValidSemanticVersion('1.0.0') // 返回 true

// 验证提交信息格式
ValidationUtils.isValidCommitMessage('feat: 添加新功能') // 返回 true

// 验证 Docker 镜像名称
ValidationUtils.isValidDockerImageName('registry/image:tag') // 返回 true
```

## 资源文件

### Dockerfile 模板

位置：`resources/docker/Dockerfile.template`

用于生成标准化的 Docker 镜像。支持以下变量替换：

- `${APP_NAME}`: 应用名称
- `${APP_VERSION}`: 应用版本

## 示例

### 基本 Pipeline 示例

```groovy
@Library('jenkins-shared-lib') _
import com.example.ValidationUtils

pipeline {
    agent any
    
    environment {
        APP_NAME = 'my-java-app'
        VERSION = "1.0.${BUILD_NUMBER}"
    }
    
    stages {
        stage('验证配置') {
            steps {
                script {
                    if (!ValidationUtils.isValidSemanticVersion(env.VERSION)) {
                        error "版本号格式无效: ${env.VERSION}"
                    }
                }
            }
        }
        
        stage('构建镜像') {
            steps {
                script {
                    pushDockerImage([
                        baseImage: env.APP_NAME,
                        targetImage: "registry/${env.APP_NAME}",
                        imageVerion: env.VERSION,
                        pushLatest: true
                    ])
                }
            }
        }
    }
}
```

更多示例请参考 `Jenkinsfile.example`。

## 注意事项

1. 所有的工具函数都包含详细的注释和参数说明
2. Docker 相关操作支持远程 Docker 主机
3. 提交信息必须遵循 Conventional Commits 规范
4. 版本号必须遵循语义化版本规范
