package com.example

/**
 * 工具类，用于验证版本号、提交信息和Docker镜像名称
 */
class ValidationUtils {

    // 验证版本号格式是否符合语义化版本规范
    static boolean isValidSemanticVersion(String version) {
        if (!version) {
            return false
        }
        // 简单的语义化版本验证正则 (major.minor.patch)
        def pattern = ~/^\d+\.\d+\.\d+(-[0-9A-Za-z-]+(\.[0-9A-Za-z-]+)*)?(\+[0-9A-Za-z-]+)?$/
        return version ==~ pattern
    }
    // 验证提交信息是否符合规范
    static boolean isValidCommitMessage(String message) {
        if (!message || message.length() < 10) {
            return false
        }
        // 检查提交信息是否包含类型前缀（如feat:, fix:, docs:等）
        def pattern = ~/^(feat|fix|docs|style|refactor|test|chore|perf): .+/
        return message ==~ pattern
    }
    // 验证Docker镜像名称格式
    static boolean isValidDockerImageName(String imageName) {
        if (!imageName) {
            return false
        }
        // 简单的镜像名称验证
        def pattern = ~/^[a-zA-Z0-9_-]+(\/[a-zA-Z0-9_-]+)*(:[a-zA-Z0-9._-]+)?$/
        return imageName ==~ pattern
    }

}
